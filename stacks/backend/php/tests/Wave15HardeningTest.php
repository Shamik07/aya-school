<?php

declare(strict_types=1);

namespace Aya\Tests;

use Aya\AppBootstrap;
use Aya\Config\AppConfig;
use Aya\Http\PaginationHelper;
use Aya\Observability\JsonLogger;
use Aya\Observability\SentryReporter;
use dbconnect;
use PDO;
use PHPUnit\Framework\TestCase;
use Psr\Http\Message\ResponseInterface;
use RuntimeException;
use Slim\App;
use Slim\Psr7\Factory\ServerRequestFactory;
use Slim\Psr7\Factory\StreamFactory;
use Slim\Psr7\UploadedFile;

require_once dirname(__DIR__) . '/app/api/dbconnect.php';

final class Wave15HardeningTest extends TestCase
{
    private App $app;
    private PDO $pdo;
    private string $tempDmsRoot;

    protected function setUp(): void
    {
        parent::setUp();
        dbconnect::reset();

        $this->tempDmsRoot = sys_get_temp_dir() . '/aya_wave15_dms_' . bin2hex(random_bytes(4));
        mkdir($this->tempDmsRoot, 0750, true);

        $config = new AppConfig(
            env: 'test',
            debug: false,
            authSecret: 'aya-test-secret-key-at-least-32-bytes-long',
            sessionTtlSeconds: 3600,
            allowedOrigins: ['https://aya.shamik.app', 'http://localhost:5173'],
            dmsStorageDriver: 'local',
            dmsLocalRoot: $this->tempDmsRoot,
            dmsMaxUploadBytes: 1024 * 1024,
            dmsSchoolQuotaBytes: 500,
            dmsGlobalQuotaBytes: 1000,
        );

        $this->pdo = (new dbconnect())->pdoConnect();
        $this->app = AppBootstrap::create($config, $this->pdo);
    }

    protected function tearDown(): void
    {
        $this->pdo->exec("DELETE FROM master_values WHERE school_id = 1 AND code LIKE 'w15_%'");
        $this->pdo->exec("DELETE FROM master_values WHERE school_id = 1 AND category = 'leave_type' AND code = 'sick'");
        $this->pdo->exec("DELETE FROM academic_years WHERE school_id = 1 AND code = '2027-28'");
        $this->pdo->exec("DELETE FROM fee_heads WHERE school_id = 1 AND code = 'w15_sports'");
        $this->pdo->exec("DELETE FROM dms_document_versions WHERE document_id IN (SELECT document_id FROM dms_documents WHERE title LIKE 'W15Quota%')");
        $this->pdo->exec("DELETE FROM dms_entity_links WHERE document_id IN (SELECT document_id FROM dms_documents WHERE title LIKE 'W15Quota%')");
        $this->pdo->exec("DELETE FROM dms_documents WHERE title LIKE 'W15Quota%'");

        if (is_dir($this->tempDmsRoot)) {
            $files = new \RecursiveIteratorIterator(
                new \RecursiveDirectoryIterator($this->tempDmsRoot, \FilesystemIterator::SKIP_DOTS),
                \RecursiveIteratorIterator::CHILD_FIRST
            );
            foreach ($files as $file) {
                if ($file->isDir()) {
                    @rmdir($file->getPathname());
                } else {
                    @unlink($file->getPathname());
                }
            }
            @rmdir($this->tempDmsRoot);
        }
        parent::tearDown();
    }

    public function testJsonLoggerSanitizesSecretsAndPii(): void
    {
        $lines = [];
        $logger = new JsonLogger('test', function (string $line) use (&$lines): void {
            $lines[] = $line;
        });

        $logger->info('auth.login', [
            'req_id' => 'req-123456',
            'status' => 200,
            'email' => 'secret@aya.example.test',
            'password' => 'do-not-log',
            'authorization' => 'Bearer abc',
            'phone' => '9999999999',
        ]);

        $this->assertCount(1, $lines);
        /** @var array<string, mixed> $decoded */
        $decoded = json_decode($lines[0], true, 512, JSON_THROW_ON_ERROR);
        $this->assertSame('auth.login', $decoded['event']);
        $this->assertSame('req-123456', $decoded['req_id']);
        $this->assertArrayNotHasKey('email', $decoded);
        $this->assertArrayNotHasKey('password', $decoded);
        $this->assertArrayNotHasKey('authorization', $decoded);
        $this->assertArrayNotHasKey('phone', $decoded);
    }

    public function testSentryReporterParsesDsnAndScrubsPii(): void
    {
        $captured = null;
        $reporter = new SentryReporter(
            'https://pub123@o1.ingest.sentry.io/42',
            'production',
            '1.5.0',
            function (string $endpoint, array $headers, string $body) use (&$captured): bool {
                $captured = ['endpoint' => $endpoint, 'headers' => $headers, 'body' => $body];
                return true;
            }
        );

        $this->assertTrue($reporter->isEnabled());
        $ok = $reporter->captureException(
            new RuntimeException('Failed for alice@aya.example.test call +919876543210'),
            ['route' => '/api/v1/test', 'access_token' => 'secret'],
            'req-abc-123'
        );

        $this->assertTrue($ok);
        $this->assertNotNull($captured);
        $this->assertSame('https://o1.ingest.sentry.io/api/42/store/', $captured['endpoint']);
        $this->assertStringNotContainsString('alice@aya.example.test', $captured['body']);
        $this->assertStringContainsString('[redacted-email]', $captured['body']);
        $this->assertStringNotContainsString('access_token', $captured['body']);
    }

    public function testPaginationHelperSlicesDeterministically(): void
    {
        $items = [
            ['id' => 10],
            ['id' => 9],
            ['id' => 8],
            ['id' => 7],
            ['id' => 6],
        ];

        $page1 = PaginationHelper::slice($items, 2, null, static fn (array $r): int => $r['id']);
        $this->assertSame([['id' => 10], ['id' => 9]], $page1['items']);
        $this->assertTrue($page1['meta']['has_more']);
        $this->assertNotNull($page1['meta']['next_cursor']);

        $cursor1 = PaginationHelper::decodeCursor($page1['meta']['next_cursor']);
        $page2 = PaginationHelper::slice($items, 2, $cursor1, static fn (array $r): int => $r['id']);
        $this->assertSame([['id' => 8], ['id' => 7]], $page2['items']);
        $this->assertTrue($page2['meta']['has_more']);

        $cursor2 = PaginationHelper::decodeCursor((string) $page2['meta']['next_cursor']);
        $page3 = PaginationHelper::slice($items, 2, $cursor2, static fn (array $r): int => $r['id']);
        $this->assertSame([['id' => 6]], $page3['items']);
        $this->assertFalse($page3['meta']['has_more']);
        $this->assertNull($page3['meta']['next_cursor']);
    }

    public function testRequestIdPropagatedOnResponsesAndErrors(): void
    {
        $res = $this->request('GET', '/api/v1/health', null, ['X-Request-Id' => 'wave15-trace-001']);
        $this->assertSame(200, $res->getStatusCode());
        $this->assertSame('wave15-trace-001', $res->getHeaderLine('X-Request-Id'));

        $err = $this->request('GET', '/api/v1/does-not-exist', null, ['X-Request-Id' => 'wave15-err-002']);
        $this->assertSame(404, $err->getStatusCode());
        $this->assertSame('wave15-err-002', $err->getHeaderLine('X-Request-Id'));
        $errJson = $this->decodeJson($err);
        $this->assertSame('wave15-err-002', $errJson['error']['request_id']);
    }

    public function testMastersReadEtagOverrideRevertAcademicYearsAndFeeHeads(): void
    {
        $adminToken = $this->loginAdminSchool1();
        $teacherToken = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];

        $list = $this->request('GET', '/api/v1/masters?categories=leave_type,payment_mode', null, ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(200, $list->getStatusCode());
        $etag = $list->getHeaderLine('ETag');
        $this->assertNotEmpty($etag);

        $notMod = $this->request('GET', '/api/v1/masters?categories=leave_type,payment_mode', null, [
            'Authorization' => 'Bearer ' . $adminToken,
            'If-None-Match' => $etag,
        ]);
        $this->assertSame(304, $notMod->getStatusCode());

        // Teacher cannot mutate masters
        $denied = $this->request('POST', '/api/v1/masters/leave_type', ['code' => 'w15_custom', 'label' => 'Denied'], [
            'Authorization' => 'Bearer ' . $teacherToken,
        ]);
        $this->assertSame(403, $denied->getStatusCode());

        // Admin overrides global 'sick' leave type and reverts it
        $override = $this->request('POST', '/api/v1/masters/leave_type', ['code' => 'sick', 'label' => 'Medical Leave'], [
            'Authorization' => 'Bearer ' . $adminToken,
        ]);
        $this->assertSame(201, $override->getStatusCode());
        $overrideId = (int) $this->decodeJson($override)['master_value']['id'];

        $afterOverride = $this->decodeJson($this->request('GET', '/api/v1/masters?categories=leave_type', null, [
            'Authorization' => 'Bearer ' . $adminToken,
        ]));
        $sickItem = array_values(array_filter(
            $afterOverride['categories']['leave_type'],
            static fn (array $i): bool => $i['code'] === 'sick'
        ))[0];
        $this->assertSame('Medical Leave', $sickItem['label']);
        $this->assertTrue($sickItem['is_school_override']);

        $reverted = $this->request('DELETE', "/api/v1/masters/leave_type/{$overrideId}", null, [
            'Authorization' => 'Bearer ' . $adminToken,
        ]);
        $this->assertSame(200, $reverted->getStatusCode());
        $this->assertSame('reverted_to_global', $this->decodeJson($reverted)['action']);

        // Academic Year CRUD + Activate
        $createAy = $this->request('POST', '/api/v1/academic-years', [
            'code' => '2027-28',
            'label' => 'Academic Year 2027–28',
            'start_date' => '2027-06-01',
            'end_date' => '2028-04-30',
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(201, $createAy->getStatusCode());
        $ayId = (int) $this->decodeJson($createAy)['academic_year']['academic_year_id'];

        $activate = $this->request('POST', "/api/v1/academic-years/{$ayId}/activate", [], [
            'Authorization' => 'Bearer ' . $adminToken,
        ]);
        $this->assertSame(200, $activate->getStatusCode());
        $this->assertTrue($this->decodeJson($activate)['academic_year']['is_current']);

        // Restore 2026-27 as current if present
        $this->pdo->exec("UPDATE academic_years SET is_current = 0 WHERE school_id = 1 AND code = '2027-28'");
        $this->pdo->exec("UPDATE academic_years SET is_current = 1, status = 'active' WHERE school_id = 1 AND code = '2026-27'");

        // Fee Head CRUD
        $createFh = $this->request('POST', '/api/v1/fee-heads', [
            'code' => 'w15_sports',
            'name' => 'Sports & Club Fee',
            'default_amount' => 750.50,
            'frequency' => 'term',
            'is_optional' => true,
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(201, $createFh->getStatusCode());
        $fhId = (int) $this->decodeJson($createFh)['fee_head']['fee_head_id'];

        $updFh = $this->request('PATCH', "/api/v1/fee-heads/{$fhId}", ['default_amount' => 800.00], [
            'Authorization' => 'Bearer ' . $adminToken,
        ]);
        $this->assertSame(200, $updFh->getStatusCode());
        $this->assertEquals(800.0, $this->decodeJson($updFh)['fee_head']['default_amount']);
    }

    public function testDmsSchoolQuotaRejectsOversizedUpload(): void
    {
        $adminToken = $this->loginAdminSchool1();
        $bigPayload = str_repeat('A', 600);
        $tmpFile = tempnam(sys_get_temp_dir(), 'aya_q_');
        $this->assertIsString($tmpFile);
        file_put_contents($tmpFile, $bigPayload);

        $uploaded = new UploadedFile(
            $tmpFile,
            'quota-test.txt',
            'text/plain',
            strlen($bigPayload),
            UPLOAD_ERR_OK
        );

        $req = (new ServerRequestFactory())->createServerRequest('POST', '/api/v1/dms/documents')
            ->withHeader('Authorization', 'Bearer ' . $adminToken)
            ->withParsedBody([
                'title' => 'W15QuotaTooLarge',
                'category' => 'general',
                'visibility_scope' => 'school',
            ])
            ->withUploadedFiles(['file' => $uploaded]);

        $res = $this->app->handle($req);
        @unlink($tmpFile);

        $this->assertSame(422, $res->getStatusCode());
        $json = $this->decodeJson($res);
        $this->assertStringContainsString('quota exceeded', strtolower((string) ($json['error']['details']['fields']['file'] ?? '')));
    }

    public function testNoticesPaginationMeta(): void
    {
        $adminToken = $this->loginAdminSchool1();
        $res = $this->request('GET', '/api/v1/notices?limit=1', null, ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(200, $res->getStatusCode());
        $json = $this->decodeJson($res);
        $this->assertArrayHasKey('meta', $json);
        $this->assertSame(1, $json['meta']['limit']);
        $this->assertLessThanOrEqual(1, count($json['notices']));
    }

    /**
     * @return array<string, mixed>
     */
    private function login(string $identifier, string $password): array
    {
        $res = $this->request('POST', '/api/v1/auth/login', ['identifier' => $identifier, 'password' => $password]);
        $this->assertSame(200, $res->getStatusCode(), (string) $res->getBody());
        return $this->decodeJson($res);
    }

    private function loginAdminSchool1(): string
    {
        $login = $this->login('admin.dev@aya.example.test', 'AyaDemo!2026');
        $token = (string) $login['access_token'];
        $switched = $this->request('POST', '/api/v1/context/switch', [
            'school_id' => 1,
            'role' => 'school_admin',
        ], ['Authorization' => 'Bearer ' . $token]);
        $this->assertSame(200, $switched->getStatusCode());
        return $token;
    }

    /**
     * @param array<string, mixed>|null $jsonBody
     * @param array<string, string> $headers
     */
    private function request(string $method, string $path, ?array $jsonBody = null, array $headers = []): ResponseInterface
    {
        $req = (new ServerRequestFactory())->createServerRequest($method, $path);
        foreach ($headers as $name => $value) {
            $req = $req->withHeader($name, $value);
        }
        if ($jsonBody !== null) {
            $stream = (new StreamFactory())->createStream(json_encode($jsonBody, JSON_THROW_ON_ERROR));
            $req = $req->withHeader('Content-Type', 'application/json')->withBody($stream);
        }
        return $this->app->handle($req);
    }

    /**
     * @return array<string, mixed>
     */
    private function decodeJson(ResponseInterface $response): array
    {
        $response->getBody()->rewind();
        /** @var array<string, mixed> $decoded */
        $decoded = json_decode((string) $response->getBody(), true, 512, JSON_THROW_ON_ERROR);
        return $decoded;
    }
}
