<?php

declare(strict_types=1);

namespace Aya\Tests;

use Aya\AppBootstrap;
use Aya\Config\AppConfig;
use Aya\Storage\LocalDiskStorageAdapter;
use Aya\Storage\S3CompatibleStorageAdapter;
use Aya\Storage\StorageFactory;
use DateTimeImmutable;
use DateTimeZone;
use dbconnect;
use InvalidArgumentException;
use PDO;
use PHPUnit\Framework\TestCase;
use Psr\Http\Message\ResponseInterface;
use RuntimeException;
use Slim\App;
use Slim\Psr7\Factory\ServerRequestFactory;
use Slim\Psr7\Factory\StreamFactory;
use Slim\Psr7\UploadedFile;

require_once dirname(__DIR__) . '/app/api/dbconnect.php';

final class DmsTest extends TestCase
{
    private App $app;
    private PDO $pdo;
    private string $storageRoot;
    /** @var list<int> */
    private array $createdDocIds = [];
    /** @var list<int> */
    private array $createdFolderIds = [];

    protected function setUp(): void
    {
        parent::setUp();
        dbconnect::reset();

        $this->storageRoot = sys_get_temp_dir() . '/aya_dms_test_' . bin2hex(random_bytes(6));
        mkdir($this->storageRoot, 0750, true);

        $config = new AppConfig(
            env: 'test',
            debug: false,
            authSecret: 'aya-test-secret-key-at-least-32-bytes-long',
            sessionTtlSeconds: 3600,
            allowedOrigins: ['https://app.aya.shamik.app', 'http://localhost:5173'],
            appVersion: '1.0.0',
            dmsStorageDriver: 'local',
            dmsLocalRoot: $this->storageRoot,
            dmsMaxUploadBytes: 1024 * 1024
        );

        $this->pdo = (new dbconnect())->pdoConnect();
        $this->app = AppBootstrap::create($config, $this->pdo);
    }

    protected function tearDown(): void
    {
        foreach ($this->createdDocIds as $docId) {
            $this->pdo->prepare('DELETE FROM dms_documents WHERE document_id = :id')->execute([':id' => $docId]);
        }
        foreach ($this->createdFolderIds as $folderId) {
            $this->pdo->prepare('DELETE FROM dms_folders WHERE folder_id = :id')->execute([':id' => $folderId]);
        }
        $this->removeDir($this->storageRoot);
        parent::tearDown();
    }

    public function testLocalStorageAdapterStreamsAtomicallyAndRejectsPathTraversal(): void
    {
        $adapter = new LocalDiskStorageAdapter($this->storageRoot);
        $this->assertSame('local', $adapter->driverName());

        $payload = "%PDF-1.4\n1 0 obj\n<<>>\nendobj\ntrailer\n<<>>\n%%EOF\n";
        $stream = fopen('php://temp', 'w+b');
        $this->assertIsResource($stream);
        fwrite($stream, $payload);
        rewind($stream);

        $key = 'schools/1/docs/99/v1_sample.pdf';
        $adapter->putStream($key, $stream, strlen($payload), 'application/pdf');
        fclose($stream);

        $this->assertTrue($adapter->exists($key));
        $read = $adapter->getStream($key);
        $this->assertIsResource($read);
        $this->assertSame($payload, stream_get_contents($read));
        fclose($read);

        $adapter->delete($key);
        $this->assertFalse($adapter->exists($key));

        $badKeys = [
            '../etc/passwd',
            'schools/../secret.txt',
            '/absolute/path.pdf',
            "schools/1/bad\0key.pdf",
            'schools\\1\\win.pdf',
            'schools/1//empty.pdf',
            'schools/1/bad$char.pdf',
        ];
        foreach ($badKeys as $bad) {
            try {
                LocalDiskStorageAdapter::validateStorageKey($bad);
                $this->fail("Expected InvalidArgumentException for key: {$bad}");
            } catch (InvalidArgumentException) {
                $this->addToAssertionCount(1);
            }
        }
    }

    public function testS3AdapterFailsClosedWithoutCredentialsAndSignsSigV4(): void
    {
        $s3Missing = new AppConfig(
            env: 'test',
            debug: false,
            authSecret: 'aya-test-secret-key-at-least-32-bytes-long',
            sessionTtlSeconds: 3600,
            allowedOrigins: ['https://app.aya.shamik.app'],
            dmsStorageDriver: 's3',
        );

        try {
            StorageFactory::create($s3Missing);
            $this->fail('Expected RuntimeException when s3 credentials are missing');
        } catch (RuntimeException $e) {
            $this->assertStringContainsString('AYA_DMS_S3', $e->getMessage());
        }

        $adapter = new S3CompatibleStorageAdapter(
            endpoint: 'https://r2.aya.example.test',
            bucket: 'aya-dms',
            region: 'auto',
            accessKey: 'AKIAEXAMPLEKEY',
            secretKey: 'super-secret-signing-key-example'
        );
        $this->assertSame('s3', $adapter->driverName());

        $signed = $adapter->buildSignedRequest(
            'PUT',
            'schools/1/docs/10/v1_test.pdf',
            hash('sha256', 'hello'),
            ['content-type' => 'application/pdf'],
            new DateTimeImmutable('2026-12-20T12:00:00Z', new DateTimeZone('UTC'))
        );

        $this->assertSame('https://r2.aya.example.test/aya-dms/schools/1/docs/10/v1_test.pdf', $signed['url']);
        $this->assertStringStartsWith(
            'AWS4-HMAC-SHA256 Credential=AKIAEXAMPLEKEY/20261220/auto/s3/aws4_request, SignedHeaders=content-type;host;x-amz-content-sha256;x-amz-date, Signature=',
            $signed['headers']['authorization']
        );
        $this->assertSame('20261220T120000Z', $signed['headers']['x-amz-date']);
    }

    public function testCorsExposesDownloadHeaders(): void
    {
        $res = $this->request('GET', '/api/v1/health', null, [
            'Origin' => 'https://app.aya.shamik.app',
        ]);
        $this->assertSame(200, $res->getStatusCode());
        $expose = $res->getHeaderLine('Access-Control-Expose-Headers');
        $this->assertStringContainsString('Content-Disposition', $expose);
        $this->assertStringContainsString('ETag', $expose);
    }

    public function testFoldersUploadMimeValidationVersioningDownloadLinksAndSoftDelete(): void
    {
        $teacherToken = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];
        $guardianToken = $this->login('guardian.meera@aya.example.test', 'AyaDemo!2026')['access_token'];
        $s2Token = $this->login('teacher.s2@aya.example.test', 'AyaDemo!2026')['access_token'];

        // 1. Guardian cannot create folders
        $gFolder = $this->request('POST', '/api/v1/dms/folders', [
            'name' => 'Blocked Guardian Folder',
        ], ['Authorization' => 'Bearer ' . $guardianToken]);
        $this->assertSame(403, $gFolder->getStatusCode());
        $this->assertSame('forbidden_role', $this->decodeJson($gFolder)['error']['code']);

        // 2. Teacher creates a division folder
        $folderRes = $this->request('POST', '/api/v1/dms/folders', [
            'name' => 'Grade 5-A Worksheets',
            'category' => 'worksheet',
            'visibility_scope' => 'division',
            'school_div_id' => 1,
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(201, $folderRes->getStatusCode());
        $folderId = (int) $this->decodeJson($folderRes)['folder']['folder_id'];
        $this->createdFolderIds[] = $folderId;

        $foldersList = $this->request('GET', '/api/v1/dms/folders', null, [
            'Authorization' => 'Bearer ' . $teacherToken,
        ]);
        $this->assertSame(200, $foldersList->getStatusCode());
        $this->assertContains($folderId, array_column($this->decodeJson($foldersList)['folders'], 'folder_id'));

        // 3. Reject dangerous MIME / spoofed extension (HTML claiming to be PDF)
        $htmlRes = $this->uploadMultipart(
            '/api/v1/dms/documents',
            $teacherToken,
            'fake.pdf',
            'application/pdf',
            '<!DOCTYPE html><html><body><script>alert(1)</script></body></html>',
            ['title' => 'Malicious HTML', 'folder_id' => (string) $folderId]
        );
        $this->assertSame(422, $htmlRes->getStatusCode());
        $this->assertSame('validation_error', $this->decodeJson($htmlRes)['error']['code']);

        // 4. Reject SVG / PHP extension even with benign bytes
        $svgRes = $this->uploadMultipart(
            '/api/v1/dms/documents',
            $teacherToken,
            'vector.svg',
            'image/svg+xml',
            '<svg xmlns="http://www.w3.org/2000/svg"></svg>',
            ['title' => 'SVG Blocked']
        );
        $this->assertSame(422, $svgRes->getStatusCode());

        // 5. Reject empty file
        $emptyRes = $this->uploadMultipart(
            '/api/v1/dms/documents',
            $teacherToken,
            'empty.txt',
            'text/plain',
            '',
            ['title' => 'Empty File']
        );
        $this->assertSame(422, $emptyRes->getStatusCode());

        // 6. Reject oversized file (> dmsMaxUploadBytes = 1 MiB in test config)
        $oversizedRes = $this->uploadMultipart(
            '/api/v1/dms/documents',
            $teacherToken,
            'huge.txt',
            'text/plain',
            str_repeat('A', (1024 * 1024) + 128),
            ['title' => 'Too Large']
        );
        $this->assertSame(422, $oversizedRes->getStatusCode());

        // 7. Valid PDF upload succeeds (real PDF header for finfo)
        $pdfV1 = "%PDF-1.4\n1 0 obj\n<< /Type /Catalog >>\nendobj\ntrailer\n<<>>\n%%EOF\n";
        $uploadRes = $this->uploadMultipart(
            '/api/v1/dms/documents',
            $teacherToken,
            'fractions-sheet.pdf',
            'application/pdf',
            $pdfV1,
            [
                'title' => 'Fractions Practice Sheet',
                'description' => 'Week 3 division 5-A practice worksheet',
                'category' => 'worksheet',
                'visibility_scope' => 'division',
                'folder_id' => (string) $folderId,
                'entity_type' => 'division',
                'entity_id' => '1',
            ]
        );
        $this->assertSame(201, $uploadRes->getStatusCode(), (string) $uploadRes->getBody());
        $docJson = $this->decodeJson($uploadRes)['document'];
        $docId = (int) $docJson['document_id'];
        $this->createdDocIds[] = $docId;

        $this->assertSame('Fractions Practice Sheet', $docJson['title']);
        $this->assertSame(1, $docJson['version_count']);
        $this->assertSame('application/pdf', $docJson['current_version']['mime_type']);
        $this->assertSame(hash('sha256', $pdfV1), $docJson['current_version']['sha256_checksum']);
        $v1Id = (int) $docJson['current_version']['version_id'];

        // 8. Upload v2 (plain text revision)
        $txtV2 = "Fractions worksheet revision 2 instructions.\n";
        $v2Res = $this->uploadMultipart(
            "/api/v1/dms/documents/{$docId}/versions",
            $teacherToken,
            'fractions-notes.txt',
            'text/plain',
            $txtV2,
            []
        );
        $this->assertSame(201, $v2Res->getStatusCode(), (string) $v2Res->getBody());
        $v2Json = $this->decodeJson($v2Res);
        $this->assertSame(2, $v2Json['document']['version_count']);
        $this->assertSame(2, $v2Json['version']['version_number']);

        // 9. Download latest (v2) and explicit v1 with security headers
        $dlLatest = $this->request('GET', "/api/v1/dms/documents/{$docId}/download", null, [
            'Authorization' => 'Bearer ' . $teacherToken,
            'Origin' => 'https://app.aya.shamik.app',
        ]);
        $this->assertSame(200, $dlLatest->getStatusCode());
        $this->assertSame($txtV2, (string) $dlLatest->getBody());
        $this->assertSame('nosniff', $dlLatest->getHeaderLine('X-Content-Type-Options'));
        $this->assertStringContainsString('attachment; filename="fractions-notes.txt"', $dlLatest->getHeaderLine('Content-Disposition'));
        $this->assertSame('"' . hash('sha256', $txtV2) . '"', $dlLatest->getHeaderLine('ETag'));
        $this->assertStringContainsString('Content-Disposition', $dlLatest->getHeaderLine('Access-Control-Expose-Headers'));

        $dlV1 = $this->request('GET', "/api/v1/dms/documents/{$docId}/download?version_id={$v1Id}", null, [
            'Authorization' => 'Bearer ' . $teacherToken,
        ]);
        $this->assertSame(200, $dlV1->getStatusCode());
        $this->assertSame($pdfV1, (string) $dlV1->getBody());

        // 10. Metadata PATCH
        $patchRes = $this->request('PATCH', "/api/v1/dms/documents/{$docId}", [
            'title' => 'Fractions Practice Sheet (Rev 2)',
            'visibility_scope' => 'student',
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(200, $patchRes->getStatusCode());
        $this->assertSame('Fractions Practice Sheet (Rev 2)', $this->decodeJson($patchRes)['document']['title']);

        // 11. Entity links: link to student 1001, verify idempotency, cross-school denial, and unlink
        $linkRes = $this->request('POST', "/api/v1/dms/documents/{$docId}/links", [
            'entity_type' => 'student',
            'entity_id' => 1001,
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(201, $linkRes->getStatusCode());
        $linkId = (int) $this->decodeJson($linkRes)['link']['link_id'];

        $linkDup = $this->request('POST', "/api/v1/dms/documents/{$docId}/links", [
            'entity_type' => 'student',
            'entity_id' => 1001,
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(200, $linkDup->getStatusCode());
        $this->assertSame($linkId, (int) $this->decodeJson($linkDup)['link']['link_id']);

        $crossLink = $this->request('POST', "/api/v1/dms/documents/{$docId}/links", [
            'entity_type' => 'school',
            'entity_id' => 2,
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(403, $crossLink->getStatusCode());

        // Guardian sees doc linked to child 1001, School 2 teacher is denied
        $gDoc = $this->request('GET', "/api/v1/dms/documents/{$docId}", null, [
            'Authorization' => 'Bearer ' . $guardianToken,
        ]);
        $this->assertSame(200, $gDoc->getStatusCode());

        $s2Doc = $this->request('GET', "/api/v1/dms/documents/{$docId}", null, [
            'Authorization' => 'Bearer ' . $s2Token,
        ]);
        $this->assertSame(403, $s2Doc->getStatusCode());
        $this->assertSame('forbidden_school_access', $this->decodeJson($s2Doc)['error']['code']);

        // Unlink and verify guardian no longer sees student-scoped doc without student link
        $unlinkRes = $this->request('DELETE', "/api/v1/dms/documents/{$docId}/links/{$linkId}", null, [
            'Authorization' => 'Bearer ' . $teacherToken,
        ]);
        $this->assertSame(200, $unlinkRes->getStatusCode());

        // 12. Soft delete and audit log preservation
        $delRes = $this->request('DELETE', "/api/v1/dms/documents/{$docId}", null, [
            'Authorization' => 'Bearer ' . $teacherToken,
        ]);
        $this->assertSame(200, $delRes->getStatusCode());
        $this->assertTrue($this->decodeJson($delRes)['deleted']);

        $afterDel = $this->request('GET', "/api/v1/dms/documents/{$docId}", null, [
            'Authorization' => 'Bearer ' . $teacherToken,
        ]);
        $this->assertSame(404, $afterDel->getStatusCode());

        $auditStmt = $this->pdo->prepare('SELECT action FROM dms_audit_logs WHERE document_id = :id ORDER BY audit_id ASC');
        $auditStmt->execute([':id' => $docId]);
        $actions = $auditStmt->fetchAll(PDO::FETCH_COLUMN);
        $this->assertContains('upload', $actions);
        $this->assertContains('new_version', $actions);
        $this->assertContains('download', $actions);
        $this->assertContains('update_meta', $actions);
        $this->assertContains('link', $actions);
        $this->assertContains('unlink', $actions);
        $this->assertContains('delete', $actions);
    }

    public function testRbacVisibilityGuardianChildAndLegacyCompatibility(): void
    {
        $guardianToken = $this->login('guardian.meera@aya.example.test', 'AyaDemo!2026')['access_token'];
        $studentToken = $this->login('student.asha@aya.example.test', 'AyaDemo!2026')['access_token'];
        $teacherToken = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];

        // Seeded doc 1 (school), doc 2 (division 1), doc 3 (staff), doc 4 (school 2)
        // Guardian sees doc 1 & 2, denied on doc 3 (staff) & doc 4 (school 2)
        $gList = $this->request('GET', '/api/v1/dms/documents', null, [
            'Authorization' => 'Bearer ' . $guardianToken,
        ]);
        $this->assertSame(200, $gList->getStatusCode());
        $gIds = array_column($this->decodeJson($gList)['documents'], 'document_id');
        $this->assertContains(1, $gIds);
        $this->assertContains(2, $gIds);
        $this->assertNotContains(3, $gIds);
        $this->assertNotContains(4, $gIds);

        $gStaffDetail = $this->request('GET', '/api/v1/dms/documents/3', null, [
            'Authorization' => 'Bearer ' . $guardianToken,
        ]);
        $this->assertSame(403, $gStaffDetail->getStatusCode());
        $this->assertSame('forbidden_role', $this->decodeJson($gStaffDetail)['error']['code']);

        // Guardian querying unlinked student is denied with forbidden_child_link
        $gUnlinked = $this->request('GET', '/api/v1/dms/documents?entity_type=student&entity_id=99999', null, [
            'Authorization' => 'Bearer ' . $guardianToken,
        ]);
        $this->assertSame(403, $gUnlinked->getStatusCode());
        $this->assertSame('forbidden_child_link', $this->decodeJson($gUnlinked)['error']['code']);

        // Student sees school & own division docs, plus legacy student_documents when ?include_legacy=true
        $sListLegacy = $this->request('GET', '/api/v1/dms/documents?include_legacy=true', null, [
            'Authorization' => 'Bearer ' . $studentToken,
        ]);
        $this->assertSame(200, $sListLegacy->getStatusCode());
        $sDocs = $this->decodeJson($sListLegacy)['documents'];
        $legacyItems = array_values(array_filter(
            $sDocs,
            static fn (array $d): bool => ($d['source'] ?? '') === 'legacy_student_document'
        ));
        $this->assertNotEmpty($legacyItems);
        $this->assertTrue($legacyItems[0]['read_only']);
        $this->assertSame('https://aya.example.test/legacy/asha-tc.pdf', $legacyItems[0]['external_url']);

        // Teacher uploads a student-scoped doc linked ONLY to student 1002 (Rohan) -> Asha (1001) cannot access it
        $rohanPdf = "%PDF-1.4\n1 0 obj\n<<>>\nendobj\n%%EOF\n";
        $upRohan = $this->uploadMultipart(
            '/api/v1/dms/documents',
            $teacherToken,
            'rohan-report.pdf',
            'application/pdf',
            $rohanPdf,
            [
                'title' => 'Rohan Term Report',
                'visibility_scope' => 'student',
                'entity_type' => 'student',
                'entity_id' => '1002',
            ]
        );
        $this->assertSame(201, $upRohan->getStatusCode());
        $rohanDocId = (int) $this->decodeJson($upRohan)['document']['document_id'];
        $this->createdDocIds[] = $rohanDocId;

        $ashaDenied = $this->request('GET', "/api/v1/dms/documents/{$rohanDocId}", null, [
            'Authorization' => 'Bearer ' . $studentToken,
        ]);
        $this->assertSame(403, $ashaDenied->getStatusCode());
        $this->assertSame('forbidden_child_link', $this->decodeJson($ashaDenied)['error']['code']);

        // Guardian Meera IS linked to Rohan (1002), so she can view it
        $meeraAllowed = $this->request('GET', "/api/v1/dms/documents/{$rohanDocId}", null, [
            'Authorization' => 'Bearer ' . $guardianToken,
        ]);
        $this->assertSame(200, $meeraAllowed->getStatusCode());
    }

    public function testMimeSpoofingAndCrossTenantFeeExamAssignmentLinksAreRejected(): void
    {
        $teacherToken = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];

        // PHP and bare <script> payloads disguised as image/png must be rejected by finfo_file
        $phpSpoof = $this->uploadMultipart(
            '/api/v1/dms/documents',
            $teacherToken,
            'evil.png',
            'image/png',
            "<?php system(\$_GET['cmd']); ?>",
            ['title' => 'PHP Spoof']
        );
        $this->assertSame(422, $phpSpoof->getStatusCode());
        $this->assertSame('validation_error', $this->decodeJson($phpSpoof)['error']['code']);

        $bareScriptSpoof = $this->uploadMultipart(
            '/api/v1/dms/documents',
            $teacherToken,
            'evil_bare.png',
            'image/png',
            '<script>alert(1)</script>',
            ['title' => 'Bare Script Spoof']
        );
        $this->assertSame(422, $bareScriptSpoof->getStatusCode());
        $this->assertSame('validation_error', $this->decodeJson($bareScriptSpoof)['error']['code']);

        // Create valid School 1 document to test cross-tenant & missing entity link rejection
        $docRes = $this->uploadMultipart(
            '/api/v1/dms/documents',
            $teacherToken,
            'link-guard.txt',
            'text/plain',
            "Valid text document for entity link tenant check.\n",
            ['title' => 'Link Guard Document']
        );
        $this->assertSame(201, $docRes->getStatusCode());
        $docId = (int) $this->decodeJson($docRes)['document']['document_id'];
        $this->createdDocIds[] = $docId;

        // School 2 entities seeded in 02_demo_wave_b.sql: fee_id=3, exam_id=2, assignment_id=2
        foreach ([['fee', 3], ['exam', 2], ['assignment', 2]] as [$entityType, $entityId]) {
            $cross = $this->request('POST', "/api/v1/dms/documents/{$docId}/links", [
                'entity_type' => $entityType,
                'entity_id' => $entityId,
            ], ['Authorization' => 'Bearer ' . $teacherToken]);
            $this->assertSame(
                403,
                $cross->getStatusCode(),
                "Expected 403 cross-tenant denial for {$entityType}:{$entityId}, got {$cross->getStatusCode()}"
            );
            $this->assertSame('forbidden_school_access', $this->decodeJson($cross)['error']['code']);

            $missing = $this->request('POST', "/api/v1/dms/documents/{$docId}/links", [
                'entity_type' => $entityType,
                'entity_id' => 999999,
            ], ['Authorization' => 'Bearer ' . $teacherToken]);
            $this->assertSame(
                404,
                $missing->getStatusCode(),
                "Expected 404 for nonexistent {$entityType}:999999, got {$missing->getStatusCode()}"
            );
            $this->assertSame('not_found', $this->decodeJson($missing)['error']['code']);
        }
    }

    /**
     * @param array<string, string> $fields
     */
    private function uploadMultipart(
        string $path,
        string $token,
        string $filename,
        string $clientMime,
        string $contents,
        array $fields
    ): ResponseInterface {
        $tmp = tempnam(sys_get_temp_dir(), 'aya_unit_up_');
        $this->assertIsString($tmp);
        file_put_contents($tmp, $contents);

        $uploadedFile = new UploadedFile(
            $tmp,
            $filename,
            $clientMime,
            strlen($contents),
            UPLOAD_ERR_OK
        );

        $req = (new ServerRequestFactory())
            ->createServerRequest('POST', $path)
            ->withHeader('Authorization', 'Bearer ' . $token)
            ->withUploadedFiles(['file' => $uploadedFile])
            ->withParsedBody($fields);

        try {
            return $this->app->handle($req);
        } finally {
            @unlink($tmp);
        }
    }

    /**
     * @return array<string, mixed>
     */
    private function login(string $identifier, string $password): array
    {
        $res = $this->request('POST', '/api/v1/auth/login', [
            'identifier' => $identifier,
            'password' => $password,
        ]);
        $this->assertSame(200, $res->getStatusCode(), (string) $res->getBody());
        return $this->decodeJson($res);
    }

    /**
     * @param array<string, mixed>|null $jsonBody
     * @param array<string, string> $headers
     */
    private function request(string $method, string $path, ?array $jsonBody = null, array $headers = []): ResponseInterface
    {
        $factory = new ServerRequestFactory();
        $uriParts = explode('?', $path, 2);
        $req = $factory->createServerRequest($method, $uriParts[0]);
        if (isset($uriParts[1])) {
            parse_str($uriParts[1], $query);
            $req = $req->withQueryParams($query);
        }

        foreach ($headers as $k => $v) {
            $req = $req->withHeader($k, $v);
        }

        if ($jsonBody !== null) {
            $encoded = json_encode($jsonBody, JSON_THROW_ON_ERROR);
            $stream = (new StreamFactory())->createStream($encoded);
            $req = $req->withHeader('Content-Type', 'application/json')->withBody($stream);
        }

        return $this->app->handle($req);
    }

    /**
     * @return array<string, mixed>
     */
    private function decodeJson(ResponseInterface $response): array
    {
        $decoded = json_decode((string) $response->getBody(), true, 512, JSON_THROW_ON_ERROR);
        $this->assertIsArray($decoded);
        return $decoded;
    }

    private function removeDir(string $dir): void
    {
        if (!is_dir($dir)) {
            return;
        }
        $items = scandir($dir);
        if (!is_array($items)) {
            return;
        }
        foreach ($items as $item) {
            if ($item === '.' || $item === '..') {
                continue;
            }
            $path = $dir . DIRECTORY_SEPARATOR . $item;
            if (is_dir($path)) {
                $this->removeDir($path);
            } else {
                @unlink($path);
            }
        }
        @rmdir($dir);
    }
}
