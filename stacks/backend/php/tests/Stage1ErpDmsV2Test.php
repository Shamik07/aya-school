<?php

declare(strict_types=1);

namespace Aya\Tests;

use Aya\AppBootstrap;
use Aya\Config\AppConfig;
use dbconnect;
use PDO;
use PHPUnit\Framework\TestCase;
use Psr\Http\Message\ResponseInterface;
use Slim\App;
use Slim\Psr7\Factory\ServerRequestFactory;
use Slim\Psr7\Factory\StreamFactory;
use Slim\Psr7\UploadedFile;

require_once dirname(__DIR__) . '/app/api/dbconnect.php';

final class Stage1ErpDmsV2Test extends TestCase
{
    private App $app;
    private PDO $pdo;
    private string $storageRoot;
    /** @var list<int> */
    private array $createdDocIds = [];
    /** @var list<int> */
    private array $createdFolderIds = [];
    /** @var list<int> */
    private array $createdUserIds = [];

    protected function setUp(): void
    {
        parent::setUp();
        dbconnect::reset();

        $this->storageRoot = sys_get_temp_dir() . '/aya_stage1_test_' . bin2hex(random_bytes(6));
        mkdir($this->storageRoot, 0750, true);

        $config = new AppConfig(
            env: 'test',
            debug: false,
            authSecret: 'aya-test-secret-key-at-least-32-bytes-long',
            sessionTtlSeconds: 3600,
            allowedOrigins: ['https://aya.shamik.app', 'https://app.aya.shamik.app'],
            appVersion: '1.0.0',
            dmsStorageDriver: 'local',
            dmsLocalRoot: $this->storageRoot,
            dmsMaxUploadBytes: 2 * 1024 * 1024,
            googleOidcClientId: '',
            publicBaseUrl: 'https://aya.shamik.app'
        );

        $this->pdo = (new dbconnect())->pdoConnect();
        $this->app = AppBootstrap::create($config, $this->pdo);
    }

    protected function tearDown(): void
    {
        foreach ($this->createdDocIds as $docId) {
            $this->pdo->prepare('DELETE FROM dms_generated_records WHERE document_id = :id')->execute([':id' => $docId]);
            $this->pdo->prepare('DELETE FROM dms_dispatch_register WHERE document_id = :id')->execute([':id' => $docId]);
            $this->pdo->prepare('DELETE FROM dms_physical_custody WHERE document_id = :id')->execute([':id' => $docId]);
            $this->pdo->prepare('DELETE FROM dms_documents WHERE document_id = :id')->execute([':id' => $docId]);
        }
        foreach ($this->createdFolderIds as $folderId) {
            $this->pdo->prepare('DELETE FROM dms_folders WHERE folder_id = :id')->execute([':id' => $folderId]);
        }
        foreach ($this->createdUserIds as $userId) {
            $this->pdo->prepare('DELETE FROM aya_otp_challenges WHERE user_id = :id')->execute([':id' => $userId]);
            $this->pdo->prepare('DELETE FROM aya_registration_requests WHERE user_id = :id')->execute([':id' => $userId]);
            $this->pdo->prepare('DELETE FROM prime_students WHERE prime_id IN (SELECT user_prime_id FROM prime_users WHERE user_id = :id)')->execute([':id' => $userId]);
            $this->pdo->prepare('DELETE FROM prime_guardians WHERE prime_id IN (SELECT user_prime_id FROM prime_users WHERE user_id = :id)')->execute([':id' => $userId]);
            $this->pdo->prepare('DELETE FROM prime_teachers WHERE prime_id IN (SELECT user_prime_id FROM prime_users WHERE user_id = :id)')->execute([':id' => $userId]);
            $this->pdo->prepare('DELETE FROM prime_staff WHERE prime_id IN (SELECT user_prime_id FROM prime_users WHERE user_id = :id)')->execute([':id' => $userId]);
            $this->pdo->prepare('DELETE FROM employees WHERE user_prime_id IN (SELECT user_prime_id FROM prime_users WHERE user_id = :id)')->execute([':id' => $userId]);
            $this->pdo->prepare('DELETE FROM prime_trustee WHERE user_prime_id IN (SELECT user_prime_id FROM prime_users WHERE user_id = :id)')->execute([':id' => $userId]);
            $this->pdo->prepare('DELETE FROM prime_ex_students WHERE user_prime_id IN (SELECT user_prime_id FROM prime_users WHERE user_id = :id)')->execute([':id' => $userId]);
            $this->pdo->prepare('DELETE FROM prime_users WHERE user_id = :id')->execute([':id' => $userId]);
            $this->pdo->prepare('DELETE FROM aya_sessions WHERE user_id = :id')->execute([':id' => $userId]);
            $this->pdo->prepare('DELETE FROM users WHERE user_id = :id')->execute([':id' => $userId]);
        }
        $this->removeDir($this->storageRoot);
        parent::tearDown();
    }

    public function testAllElevenRolesSubRolesDepartmentScopesAndOidcFailClosed(): void
    {
        $matrix = [
            ['junior.aarav@aya.example.test', 'junior_kids', 'junior_kids', null],
            ['student.asha@aya.example.test', 'student', 'student', null],
            ['guardian.meera@aya.example.test', 'guardian', 'guardian_type_a', null],
            ['teacher.kabir@aya.example.test', 'teacher', 'teacher_type_a', null],
            ['teacher.subject@aya.example.test', 'teacher', 'teacher_type_b', null],
            ['staff.registrar@aya.example.test', 'staff', 'staff_type_a', 'admissions_office'],
            ['staff.hr@aya.example.test', 'staff', 'staff_type_b', 'hr_confidential'],
            ['staff.accounts@aya.example.test', 'staff', 'staff_type_c', 'accounts_finance'],
            ['staff.transport@aya.example.test', 'staff', 'staff_type_d', 'operations_compliance'],
            ['principal.nair@aya.example.test', 'principal', 'principal', 'all'],
            ['trustee.kulkarni@aya.example.test', 'trustee', 'trustee', 'all'],
            ['alumni.sana@aya.example.test', 'ex_student', 'ex_student', null],
            ['guest.visitor@aya.example.test', 'guest', 'guest', null],
            ['founder.main@aya.example.test', 'main_admin', 'main_admin', 'all'],
        ];

        foreach ($matrix as [$email, $expectedRole, $expectedSubRole, $expectedDept]) {
            $login = $this->login($email, 'AyaDemo!2026');
            $ctx = $login['active_context'];
            $this->assertSame($expectedRole, $ctx['role'], "Role mismatch for {$email}");
            $this->assertSame($expectedSubRole, $ctx['sub_role'], "Sub-role mismatch for {$email}");
            $this->assertSame($expectedDept, $ctx['department_scope'], "Department scope mismatch for {$email}");

            $me = $this->request('GET', '/api/v1/auth/me', null, [
                'Authorization' => 'Bearer ' . $login['access_token'],
            ]);
            $this->assertSame(200, $me->getStatusCode());
            $this->assertSame($expectedRole, $this->decodeJson($me)['active_context']['role']);
        }

        // Multi-school school_admin starts unselected, then switches cleanly into school_admin context
        $adminLogin = $this->login('admin.dev@aya.example.test', 'AyaDemo!2026');
        $this->assertNull($adminLogin['active_context']['role']);
        $adminSw = $this->request('POST', '/api/v1/context/switch', [
            'school_id' => 1,
            'role' => 'school_admin',
        ], ['Authorization' => 'Bearer ' . $adminLogin['access_token']]);
        $this->assertSame(200, $adminSw->getStatusCode());
        $adminCtx = $this->decodeJson($adminSw)['active_context'];
        $this->assertSame('school_admin', $adminCtx['role']);
        $this->assertSame('school_admin', $adminCtx['sub_role']);
        $this->assertSame('all', $adminCtx['department_scope']);

        // Main admin can switch between School 1 and School 2 and access /api/v1/admin/schools
        $mainLogin = $this->login('founder.main@aya.example.test', 'AyaDemo!2026');
        $sw = $this->request('POST', '/api/v1/context/switch', [
            'school_id' => 2,
            'role' => 'main_admin',
        ], ['Authorization' => 'Bearer ' . $mainLogin['access_token']]);
        $this->assertSame(200, $sw->getStatusCode());
        $this->assertSame(2, $this->decodeJson($sw)['active_context']['school_id']);

        $adminSchools = $this->request('GET', '/api/v1/admin/schools', null, [
            'Authorization' => 'Bearer ' . $mainLogin['access_token'],
        ]);
        $this->assertSame(200, $adminSchools->getStatusCode());
        $this->assertGreaterThanOrEqual(2, count($this->decodeJson($adminSchools)['schools']));

        // OIDC synthetic token works in test mode
        $oidcOk = $this->request('POST', '/api/v1/auth/oidc', [
            'id_token' => 'aya_test_oidc:teacher.kabir@aya.example.test',
        ]);
        $this->assertSame(200, $oidcOk->getStatusCode());
        $this->assertSame('teacher', $this->decodeJson($oidcOk)['active_context']['role']);

        // OIDC fails closed with 503 in production when AYA_GOOGLE_OIDC_CLIENT_ID is unset
        $prodConfig = new AppConfig(
            env: 'production',
            debug: false,
            authSecret: 'aya-prod-secret-key-at-least-32-bytes-long',
            sessionTtlSeconds: 3600,
            allowedOrigins: ['https://aya.shamik.app'],
            googleOidcClientId: ''
        );
        $prodApp = AppBootstrap::create($prodConfig, $this->pdo);
        $factory = new ServerRequestFactory();
        $stream = (new StreamFactory())->createStream(json_encode(['id_token' => 'aya_test_oidc:teacher.kabir@aya.example.test'], JSON_THROW_ON_ERROR));
        $prodReq = $factory->createServerRequest('POST', '/api/v1/auth/oidc')
            ->withHeader('Content-Type', 'application/json')
            ->withBody($stream);
        $prodRes = $prodApp->handle($prodReq);
        $this->assertSame(503, $prodRes->getStatusCode());
        $this->assertSame('oidc_not_configured', $this->decodeJson($prodRes)['error']['code']);
    }

    public function testFourStageSelfRegistrationOtpAndAdminApprovalFlow(): void
    {
        $uniqueEmail = 'onboard.' . bin2hex(random_bytes(4)) . '@aya.example.test';

        // Stage 1: Register account + issue OTP
        $regRes = $this->request('POST', '/api/v1/auth/register', [
            'name' => 'Riya Kulkarni',
            'email' => $uniqueEmail,
            'password' => 'AyaDemo!2026',
        ]);
        $this->assertSame(201, $regRes->getStatusCode(), (string) $regRes->getBody());
        $regJson = $this->decodeJson($regRes);
        $registrationId = (int) $regJson['registration_id'];
        $challengeId = (int) $regJson['challenge_id'];
        $userId = (int) $regJson['user_id'];
        $this->createdUserIds[] = $userId;
        $this->assertSame('account_created', $regJson['stage']);

        // Wrong OTP rejected with 401
        $badOtp = $this->request('POST', '/api/v1/auth/otp/verify', [
            'registration_id' => $registrationId,
            'challenge_id' => $challengeId,
            'otp' => '000000',
        ]);
        $this->assertSame(401, $badOtp->getStatusCode());
        $this->assertSame('invalid_otp', $this->decodeJson($badOtp)['error']['code']);

        // Stage 2: Valid deterministic synthetic OTP 246810
        $otpRes = $this->request('POST', '/api/v1/auth/otp/verify', [
            'registration_id' => $registrationId,
            'challenge_id' => $challengeId,
            'otp' => '246810',
        ]);
        $this->assertSame(200, $otpRes->getStatusCode());
        $otpJson = $this->decodeJson($otpRes);
        $this->assertTrue($otpJson['verified']);
        $onboardingToken = (string) $otpJson['onboarding_token'];

        // Stage 3: Select school & role -> enters approval queue
        $completeRes = $this->request('POST', '/api/v1/auth/register/complete', [
            'registration_id' => $registrationId,
            'onboarding_token' => $onboardingToken,
            'school_id' => 1,
            'requested_role' => 'staff',
            'requested_sub_role' => 'staff_type_a',
            'metadata' => ['note' => 'Admissions desk assistant'],
        ]);
        $this->assertSame(200, $completeRes->getStatusCode());
        $this->assertSame('school_role_selected', $this->decodeJson($completeRes)['stage']);

        // Login before approval fails with 403 registration_pending_approval
        $pendingLogin = $this->request('POST', '/api/v1/auth/login', [
            'identifier' => $uniqueEmail,
            'password' => 'AyaDemo!2026',
        ]);
        $this->assertSame(403, $pendingLogin->getStatusCode());
        $this->assertSame('registration_pending_approval', $this->decodeJson($pendingLogin)['error']['code']);

        // Stage 4: School Admin lists queue and approves
        $adminToken = $this->loginSchool1Admin();
        $queueRes = $this->request('GET', '/api/v1/registrations?stage=school_role_selected', null, [
            'Authorization' => 'Bearer ' . $adminToken,
        ]);
        $this->assertSame(200, $queueRes->getStatusCode());
        $regIds = array_column($this->decodeJson($queueRes)['registrations'], 'registration_id');
        $this->assertContains($registrationId, $regIds);

        $decideRes = $this->request('POST', "/api/v1/registrations/{$registrationId}/decide", [
            'decision' => 'approve',
            'reviewer_notes' => 'Verified ID card at front office',
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(200, $decideRes->getStatusCode(), (string) $decideRes->getBody());
        $this->assertSame('approved', $this->decodeJson($decideRes)['registration']['stage']);

        // Approved user logs in cleanly with provisioned role & sub-role
        $finalLogin = $this->login($uniqueEmail, 'AyaDemo!2026');
        $this->assertSame('staff', $finalLogin['active_context']['role']);
        $this->assertSame('staff_type_a', $finalLogin['active_context']['sub_role']);
        $this->assertSame('admissions_office', $finalLogin['active_context']['department_scope']);
    }

    public function testDms2DepartmentRbacTrusteeAuditCustodyDispatchPdfGenerationAndExpiryRadar(): void
    {
        $staffAToken = $this->login('staff.registrar@aya.example.test', 'AyaDemo!2026')['access_token'];
        $staffBToken = $this->login('staff.hr@aya.example.test', 'AyaDemo!2026')['access_token'];
        $staffCToken = $this->login('staff.accounts@aya.example.test', 'AyaDemo!2026')['access_token'];
        $staffDToken = $this->login('staff.transport@aya.example.test', 'AyaDemo!2026')['access_token'];
        $trusteeToken = $this->login('trustee.kulkarni@aya.example.test', 'AyaDemo!2026')['access_token'];
        $principalToken = $this->login('principal.nair@aya.example.test', 'AyaDemo!2026')['access_token'];

        // 1. Department RBAC isolation on folder creation & document access
        $deniedHrByStaffA = $this->request('POST', '/api/v1/dms/folders', [
            'name' => 'Unauthorized HR Folder',
            'visibility_scope' => 'hr_confidential',
        ], ['Authorization' => 'Bearer ' . $staffAToken]);
        $this->assertSame(403, $deniedHrByStaffA->getStatusCode());
        $this->assertSame('forbidden_department_scope', $this->decodeJson($deniedHrByStaffA)['error']['code']);

        $deniedFinByStaffB = $this->request('POST', '/api/v1/dms/folders', [
            'name' => 'Unauthorized Finance Folder',
            'visibility_scope' => 'accounts_finance',
        ], ['Authorization' => 'Bearer ' . $staffBToken]);
        $this->assertSame(403, $deniedFinByStaffB->getStatusCode());
        $this->assertSame('forbidden_department_scope', $this->decodeJson($deniedFinByStaffB)['error']['code']);

        // Staff B uploads an HR confidential document; Staff A & Staff C are denied 403
        $pdfSample = "%PDF-1.4\n1 0 obj\n<< /Type /Catalog >>\nendobj\ntrailer\n<<>>\n%%EOF\n";
        $hrDocRes = $this->uploadMultipart(
            '/api/v1/dms/documents',
            $staffBToken,
            'hr-contract.pdf',
            'application/pdf',
            $pdfSample,
            [
                'title' => 'Confidential HR Appointment File',
                'category' => 'hr',
                'visibility_scope' => 'hr_confidential',
                'folder_id' => '12',
            ]
        );
        $this->assertSame(201, $hrDocRes->getStatusCode(), (string) $hrDocRes->getBody());
        $hrDocId = (int) $this->decodeJson($hrDocRes)['document']['document_id'];
        $this->createdDocIds[] = $hrDocId;

        $staffAReadHr = $this->request('GET', "/api/v1/dms/documents/{$hrDocId}", null, [
            'Authorization' => 'Bearer ' . $staffAToken,
        ]);
        $this->assertSame(403, $staffAReadHr->getStatusCode());
        $this->assertSame('forbidden_department_scope', $this->decodeJson($staffAReadHr)['error']['code']);

        $staffCReadHr = $this->request('GET', "/api/v1/dms/documents/{$hrDocId}", null, [
            'Authorization' => 'Bearer ' . $staffCToken,
        ]);
        $this->assertSame(403, $staffCReadHr->getStatusCode());

        // Trustee has read-audit access to HR confidential document, logged in dms_audit_logs, but denied DELETE
        $trusteeView = $this->request('GET', "/api/v1/dms/documents/{$hrDocId}", null, [
            'Authorization' => 'Bearer ' . $trusteeToken,
        ]);
        $this->assertSame(200, $trusteeView->getStatusCode());

        $auditStmt = $this->pdo->prepare(
            "SELECT COUNT(*) FROM dms_audit_logs WHERE document_id = :doc AND actor_role = 'trustee' AND action = 'view'"
        );
        $auditStmt->execute([':doc' => $hrDocId]);
        $this->assertGreaterThanOrEqual(1, (int) $auditStmt->fetchColumn());

        $trusteeDelete = $this->request('DELETE', "/api/v1/dms/documents/{$hrDocId}", null, [
            'Authorization' => 'Bearer ' . $trusteeToken,
        ]);
        $this->assertSame(403, $trusteeDelete->getStatusCode());

        // 2. Nested folders, move, batch multi-file upload, inline preview & presign
        $parentF = $this->request('POST', '/api/v1/dms/folders', [
            'name' => 'Admissions 2026',
            'visibility_scope' => 'admissions_office',
        ], ['Authorization' => 'Bearer ' . $staffAToken]);
        $this->assertSame(201, $parentF->getStatusCode());
        $parentFolderId = (int) $this->decodeJson($parentF)['folder']['folder_id'];
        $this->createdFolderIds[] = $parentFolderId;

        $childF = $this->request('POST', '/api/v1/dms/folders', [
            'name' => 'Grade 5 Dossiers',
            'parent_folder_id' => $parentFolderId,
            'visibility_scope' => 'admissions_office',
        ], ['Authorization' => 'Bearer ' . $staffAToken]);
        $this->assertSame(201, $childF->getStatusCode());
        $childFolder = $this->decodeJson($childF)['folder'];
        $childFolderId = (int) $childFolder['folder_id'];
        $this->createdFolderIds[] = $childFolderId;
        $this->assertSame(1, $childFolder['depth']);
        $this->assertSame('/Admissions 2026/Grade 5 Dossiers', $childFolder['path']);

        $renameChild = $this->request('PATCH', "/api/v1/dms/folders/{$childFolderId}", [
            'name' => 'Grade 5 Verified Dossiers',
        ], ['Authorization' => 'Bearer ' . $staffAToken]);
        $this->assertSame(200, $renameChild->getStatusCode());

        $batchRes = $this->uploadBatchMultipart(
            '/api/v1/dms/documents/batch',
            $staffAToken,
            [
                ['birth-cert.pdf', 'application/pdf', $pdfSample],
                ['address-proof.txt', 'text/plain', "Synthetic Residence Proof\n"],
            ],
            [
                'folder_id' => (string) $parentFolderId,
                'visibility_scope' => 'admissions_office',
                'requirement_id' => '1',
                'owner_entity_type' => 'student',
                'owner_entity_id' => '1002',
            ]
        );
        $this->assertSame(201, $batchRes->getStatusCode(), (string) $batchRes->getBody());
        $batchDocs = $this->decodeJson($batchRes)['documents'];
        $this->assertCount(2, $batchDocs);
        $batchDocIds = [];
        foreach ($batchDocs as $bd) {
            $batchDocIds[] = (int) $bd['document_id'];
            $this->createdDocIds[] = (int) $bd['document_id'];
            $this->assertSame('pending_review', $bd['verification_status']);
        }

        $moveRes = $this->request('POST', '/api/v1/dms/documents/batch-move', [
            'document_ids' => $batchDocIds,
            'target_folder_id' => $childFolderId,
        ], ['Authorization' => 'Bearer ' . $staffAToken]);
        $this->assertSame(200, $moveRes->getStatusCode());
        $this->assertSame(2, $this->decodeJson($moveRes)['moved_count']);

        // Presign + inline preview
        $presign = $this->request('GET', "/api/v1/dms/documents/{$batchDocIds[0]}/presign", null, [
            'Authorization' => 'Bearer ' . $staffAToken,
        ]);
        $this->assertSame(200, $presign->getStatusCode());
        $presignUrl = (string) $this->decodeJson($presign)['url'];
        $queryPart = parse_url($presignUrl, PHP_URL_QUERY);
        $this->assertIsString($queryPart);

        $inlinePreview = $this->request('GET', "/api/v1/dms/documents/{$batchDocIds[0]}/preview?{$queryPart}");
        $this->assertSame(200, $inlinePreview->getStatusCode());
        $this->assertStringStartsWith('inline;', $inlinePreview->getHeaderLine('Content-Disposition'));
        $this->assertStringStartsWith('%PDF-1.4', (string) $inlinePreview->getBody());

        // 3. Checklists, Verification Queue & Reject with auto-reminder Notice
        $queue = $this->request('GET', '/api/v1/dms/verification-queue', null, [
            'Authorization' => 'Bearer ' . $staffAToken,
        ]);
        $this->assertSame(200, $queue->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($queue)['pending_documents']);

        $rejectRes = $this->request('POST', "/api/v1/dms/documents/{$batchDocIds[1]}/verify", [
            'status' => 'rejected',
            'rejection_reason' => 'Scan edges cropped; please re-upload clear copy',
            'send_reminder_notice' => true,
        ], ['Authorization' => 'Bearer ' . $staffAToken]);
        $this->assertSame(200, $rejectRes->getStatusCode());
        $rejectJson = $this->decodeJson($rejectRes);
        $this->assertSame('rejected', $rejectJson['document']['verification_status']);
        $this->assertIsInt($rejectJson['reminder_notice_id']);
        $this->pdo->prepare('DELETE FROM notify_individual WHERE notify_id = :id')->execute([':id' => $rejectJson['reminder_notice_id']]);
        $this->pdo->prepare('DELETE FROM notify_guardians WHERE notify_id = :id')->execute([':id' => $rejectJson['reminder_notice_id']]);
        $this->pdo->prepare('DELETE FROM notify WHERE notify_id = :id')->execute([':id' => $rejectJson['reminder_notice_id']]);

        // 4. Physical Original Custody Register
        $custodyCreate = $this->request('POST', '/api/v1/dms/custody', [
            'owner_entity_type' => 'student',
            'owner_entity_id' => 1002,
            'document_id' => $batchDocIds[0],
            'item_title' => 'Original Birth Certificate Extract',
            'vault_rack_code' => 'ADM-R3-B1',
        ], ['Authorization' => 'Bearer ' . $staffAToken]);
        $this->assertSame(201, $custodyCreate->getStatusCode());
        $custodyId = (int) $this->decodeJson($custodyCreate)['custody']['custody_id'];

        $custodyReturn = $this->request('PATCH', "/api/v1/dms/custody/{$custodyId}", [
            'custody_status' => 'returned',
            'returned_to_name' => 'Meera Patel (Mother)',
        ], ['Authorization' => 'Bearer ' . $staffAToken]);
        $this->assertSame(200, $custodyReturn->getStatusCode());
        $this->assertSame('returned', $this->decodeJson($custodyReturn)['custody']['custody_status']);
        $this->pdo->prepare('DELETE FROM dms_physical_custody WHERE custody_id = :id')->execute([':id' => $custodyId]);

        // 5. Sequential Inward/Outward Dak Dispatch Register
        $inwardRes = $this->request('POST', '/api/v1/dms/dispatch', [
            'direction' => 'inward',
            'academic_year' => '2026-27',
            'category' => 'education_dept',
            'subject' => 'District Science Exhibition Circular',
            'counterparty_name' => 'District Education Officer',
        ], ['Authorization' => 'Bearer ' . $staffAToken]);
        $this->assertSame(201, $inwardRes->getStatusCode());
        $inwardDispatch = $this->decodeJson($inwardRes)['dispatch'];
        $this->assertStringStartsWith('AYA/2026-27/IN/', (string) $inwardDispatch['serial_code']);
        $this->pdo->prepare('DELETE FROM dms_dispatch_register WHERE dispatch_id = :id')->execute([':id' => $inwardDispatch['dispatch_id']]);

        // 6. 1-Click Official Transfer Certificate PDF Generator (ORIGINAL -> DUPLICATE COPY #2) + Public QR Verify
        $tc1Res = $this->request('POST', '/api/v1/dms/generate', [
            'template_type' => 'transfer_certificate',
            'target_entity_type' => 'student',
            'target_entity_id' => 1001,
            'academic_year' => '2026-27',
            'payload' => ['reason' => 'Parent Relocation'],
        ], ['Authorization' => 'Bearer ' . $principalToken]);
        $this->assertSame(201, $tc1Res->getStatusCode(), (string) $tc1Res->getBody());
        $tc1 = $this->decodeJson($tc1Res);
        $this->createdDocIds[] = (int) $tc1['document']['document_id'];
        $this->assertSame(1, $tc1['generated_record']['issuance_number']);
        $this->assertFalse($tc1['generated_record']['is_duplicate_copy']);
        $this->assertSame('ORIGINAL', $tc1['generated_record']['copy_label']);

        // Download generated TC #1 and verify real %PDF-1.4 bytes containing ORIGINAL
        $tc1Dl = $this->request('GET', '/api/v1/dms/documents/' . $tc1['document']['document_id'] . '/download', null, [
            'Authorization' => 'Bearer ' . $principalToken,
        ]);
        $this->assertSame(200, $tc1Dl->getStatusCode());
        $tc1Bytes = (string) $tc1Dl->getBody();
        $this->assertStringStartsWith('%PDF-1.4', $tc1Bytes);
        $this->assertStringContainsString('ORIGINAL', $tc1Bytes);

        // 2nd Transfer Certificate for same student automatically stamps DUPLICATE COPY #2
        $tc2Res = $this->request('POST', '/api/v1/dms/generate', [
            'template_type' => 'transfer_certificate',
            'target_entity_type' => 'student',
            'target_entity_id' => 1001,
            'academic_year' => '2026-27',
        ], ['Authorization' => 'Bearer ' . $principalToken]);
        $this->assertSame(201, $tc2Res->getStatusCode());
        $tc2 = $this->decodeJson($tc2Res);
        $this->createdDocIds[] = (int) $tc2['document']['document_id'];
        $this->assertSame(2, $tc2['generated_record']['issuance_number']);
        $this->assertTrue($tc2['generated_record']['is_duplicate_copy']);
        $this->assertSame('DUPLICATE COPY #2', $tc2['generated_record']['copy_label']);

        // Public QR verification endpoint returns non-PII validity & DUPLICATE COPY #2 status
        $token2 = (string) $tc2['generated_record']['verification_token'];
        $pubVerify = $this->request('GET', "/api/v1/dms/verify/{$token2}");
        $this->assertSame(200, $pubVerify->getStatusCode());
        $pubJson = $this->decodeJson($pubVerify);
        $this->assertTrue($pubJson['valid']);
        $this->assertSame('transfer_certificate', $pubJson['template_type']);
        $this->assertTrue($pubJson['is_duplicate_copy']);
        $this->assertSame('DUPLICATE COPY #2', $pubJson['copy_status']);

        // 7. Compliance & Expiry Radar (30/14/7d buckets + department scoping)
        $radarPrincipal = $this->request('GET', '/api/v1/dms/expiring?within_days=30', null, [
            'Authorization' => 'Bearer ' . $principalToken,
        ]);
        $this->assertSame(200, $radarPrincipal->getStatusCode());
        $radarJson = $this->decodeJson($radarPrincipal);
        $this->assertGreaterThanOrEqual(1, $radarJson['counts']['critical_7d']);
        $this->assertGreaterThanOrEqual(1, $radarJson['counts']['warning_14d']);
        $this->assertGreaterThanOrEqual(2, $radarJson['counts']['upcoming_30d']);

        // Transport staff_type_d sees operations_compliance expiring docs, NOT hr_confidential police verification
        $radarTransport = $this->request('GET', '/api/v1/dms/expiring?within_days=30', null, [
            'Authorization' => 'Bearer ' . $staffDToken,
        ]);
        $this->assertSame(200, $radarTransport->getStatusCode());
        $transportScopes = array_column($this->decodeJson($radarTransport)['documents'], 'visibility_scope');
        $this->assertContains('operations_compliance', $transportScopes);
        $this->assertNotContains('hr_confidential', $transportScopes);
    }

    public function testStage1CurriculumSchoolStructureUsersTimetableAndSixModeAttendance(): void
    {
        $adminToken = $this->loginSchool1Admin();
        $teacherToken = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];

        // 1. 7-Level Curriculum Tree & CRUD
        $treeRes = $this->request('GET', '/api/v1/curriculum/tree', null, ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(200, $treeRes->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($treeRes)['streams']);

        $chCreate = $this->request('POST', '/api/v1/curriculum/chapters', [
            'subject_id' => 1,
            'title' => 'Decimals and Percentages',
            'position' => 3,
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(201, $chCreate->getStatusCode());
        $chapterId = (int) $this->decodeJson($chCreate)['item']['id'];

        $chUpdate = $this->request('PATCH', "/api/v1/curriculum/chapters/{$chapterId}", [
            'title' => 'Decimals, Fractions & Percentages',
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(200, $chUpdate->getStatusCode());
        $this->assertSame('Decimals, Fractions & Percentages', $this->decodeJson($chUpdate)['item']['title']);

        $chDelete = $this->request('DELETE', "/api/v1/curriculum/chapters/{$chapterId}", null, [
            'Authorization' => 'Bearer ' . $adminToken,
        ]);
        $this->assertSame(200, $chDelete->getStatusCode());
        $this->assertTrue($this->decodeJson($chDelete)['deleted']);

        // 2. School Structure CRUD (class -> division -> monitor -> classroom -> allocation)
        $clsCreate = $this->request('POST', '/api/v1/schools/1/classes', [
            'course_year_id' => 1,
            'title' => 'Grade 7 Pilot',
            'abbreviation' => 'G7',
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(201, $clsCreate->getStatusCode(), (string) $clsCreate->getBody());
        $classId = (int) $this->decodeJson($clsCreate)['class']['school_class_id'];

        $divCreate = $this->request('POST', '/api/v1/schools/1/divisions', [
            'school_class_id' => $classId,
            'title' => '7-A',
            'abbreviation' => 'A',
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(201, $divCreate->getStatusCode());
        $divId = (int) $this->decodeJson($divCreate)['division']['school_div_id'];

        $monCreate = $this->request('POST', '/api/v1/schools/1/monitors', [
            'school_div_id' => 1,
            'student_id' => 1002,
            'title' => 'Library Monitor',
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(201, $monCreate->getStatusCode());
        $monitorId = (int) $this->decodeJson($monCreate)['monitor']['division_monitor_id'];

        $roomCreate = $this->request('POST', '/api/v1/schools/1/classrooms', [
            'title' => 'STEM Lab 302',
            'abbreviation' => 'L302',
            'school_div_id' => $divId,
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(201, $roomCreate->getStatusCode());
        $roomId = (int) $this->decodeJson($roomCreate)['classroom']['class_room_location_id'];

        $allocCreate = $this->request('POST', '/api/v1/schools/1/allocations', [
            'allocation_type' => 'subject',
            'teacher_id' => 3001,
            'subject_id' => 1,
            'school_div_id' => $divId,
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(201, $allocCreate->getStatusCode());
        $allocId = (int) $this->decodeJson($allocCreate)['allocation']['allocation_id'];

        // Clean soft-delete verification on structure items
        $this->assertSame(200, $this->request('DELETE', "/api/v1/schools/1/allocations/{$allocId}?allocation_type=subject", null, ['Authorization' => 'Bearer ' . $adminToken])->getStatusCode());
        $this->assertSame(200, $this->request('DELETE', "/api/v1/schools/1/monitors/{$monitorId}", null, ['Authorization' => 'Bearer ' . $adminToken])->getStatusCode());
        $this->assertSame(200, $this->request('DELETE', "/api/v1/schools/1/classrooms/{$roomId}", null, ['Authorization' => 'Bearer ' . $adminToken])->getStatusCode());
        $this->assertSame(200, $this->request('DELETE', "/api/v1/schools/1/divisions/{$divId}", null, ['Authorization' => 'Bearer ' . $adminToken])->getStatusCode());
        $this->assertSame(200, $this->request('DELETE', "/api/v1/schools/1/classes/{$classId}", null, ['Authorization' => 'Bearer ' . $adminToken])->getStatusCode());

        // 3. Manage Users CRUD + Block/Unblock + Guardian Link
        $uEmail = 'managed.' . bin2hex(random_bytes(3)) . '@aya.example.test';
        $uCreate = $this->request('POST', '/api/v1/schools/1/users', [
            'name' => 'Managed Test Student',
            'email' => $uEmail,
            'password' => 'AyaDemo!2026',
            'role' => 'student',
            'school_class_id' => 1,
            'school_div_id' => 1,
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(201, $uCreate->getStatusCode(), (string) $uCreate->getBody());
        $uJson = $this->decodeJson($uCreate)['user'];
        $this->createdUserIds[] = (int) $uJson['user_id'];
        $newPrimeId = (int) $uJson['prime_id'];
        $newStudentId = (int) $uJson['role_record_id'];

        $gLink = $this->request('POST', '/api/v1/schools/1/guardian-links', [
            'guardian_id' => 2001,
            'student_id' => $newStudentId,
            'relation_label' => 'Mother',
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(201, $gLink->getStatusCode());

        $uBlock = $this->request('PATCH', "/api/v1/schools/1/users/{$newPrimeId}", [
            'user_blocked' => true,
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(200, $uBlock->getStatusCode());
        $this->assertTrue($this->decodeJson($uBlock)['user']['user_blocked']);

        $blockedLogin = $this->request('POST', '/api/v1/auth/login', [
            'identifier' => $uEmail,
            'password' => 'AyaDemo!2026',
        ]);
        $this->assertSame(403, $blockedLogin->getStatusCode());

        // Remove temporary student so Division 1 student counts stay unchanged for downstream assertions
        $this->pdo->prepare('DELETE FROM prime_guardians WHERE student_id = :sid')->execute([':sid' => $newStudentId]);
        $this->pdo->prepare('DELETE FROM prime_students WHERE student_id = :sid')->execute([':sid' => $newStudentId]);

        // 4. Timetable Daily & Template CRUD
        $tplCreate = $this->request('POST', '/api/v1/timetable/templates', [
            'school_div_id' => 1,
            'day_number' => 5,
            'start_time' => '11:00:00',
            'end_time' => '11:45:00',
            'subject_id' => 1,
            'teacher_id' => 3001,
            'class_room_location_id' => 1,
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(201, $tplCreate->getStatusCode(), (string) $tplCreate->getBody());
        $tplId = (int) $this->decodeJson($tplCreate)['template']['timetable_template_id'];

        $tplPatch = $this->request('PATCH', "/api/v1/timetable/templates/{$tplId}", [
            'end_time' => '11:50:00',
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertSame(200, $tplPatch->getStatusCode());
        $this->assertSame(200, $this->request('DELETE', "/api/v1/timetable/templates/{$tplId}", null, ['Authorization' => 'Bearer ' . $adminToken])->getStatusCode());

        $dailyCreate = $this->request('POST', '/api/v1/timetable', [
            'school_div_id' => 1,
            'date' => '2026-12-28',
            'start_time' => '13:00:00',
            'end_time' => '13:45:00',
            'subject_id' => 1,
            'teacher_id' => 3001,
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertSame(201, $dailyCreate->getStatusCode());
        $dailyId = (int) $this->decodeJson($dailyCreate)['period']['timetable_daily_id'];
        $this->assertSame(200, $this->request('PATCH', "/api/v1/timetable/{$dailyId}", ['end_time' => '13:50:00'], ['Authorization' => 'Bearer ' . $teacherToken])->getStatusCode());
        $this->assertSame(200, $this->request('DELETE', "/api/v1/timetable/{$dailyId}", null, ['Authorization' => 'Bearer ' . $teacherToken])->getStatusCode());

        // 5. Extended 6-Mode Attendance (quick_fill wand, absentees, defaulters, hourly employee attendance)
        $wandDate = '2026-12-29';
        $wandRes = $this->request('POST', '/api/v1/attendance', [
            'mode' => 'daily',
            'date' => $wandDate,
            'school_div_id' => 1,
            'quick_fill' => 'all_present',
            'exception_student_ids' => [1002],
        ], ['Authorization' => 'Bearer ' . $teacherToken]);
        $this->assertContains($wandRes->getStatusCode(), [200, 201]);
        $wandJson = $this->decodeJson($wandRes);
        $this->assertSame(1, $wandJson['present']);
        $this->assertSame(1, $wandJson['absent']);

        $absentees = $this->request('GET', "/api/v1/attendance?mode=absentees&date={$wandDate}&school_div_id=1", null, [
            'Authorization' => 'Bearer ' . $teacherToken,
        ]);
        $this->assertSame(200, $absentees->getStatusCode());
        $absRecords = $this->decodeJson($absentees)['records'];
        $this->assertCount(1, $absRecords);
        $this->assertSame(1002, $absRecords[0]['student_id']);

        $defMode = $this->request('GET', '/api/v1/attendance?mode=defaulters&school_div_id=1', null, [
            'Authorization' => 'Bearer ' . $teacherToken,
        ]);
        $this->assertSame(200, $defMode->getStatusCode());

        // Clean up wand attendance session
        $this->pdo->prepare('DELETE FROM attendance_daily_student_list WHERE attendance_daily_id = :id')->execute([':id' => $wandJson['attendance_id']]);
        $this->pdo->prepare('DELETE FROM attendance_daily WHERE attendance_daily_id = :id')->execute([':id' => $wandJson['attendance_id']]);

        // Hourly employee attendance
        $hourlyWrite = $this->request('POST', '/api/v1/attendance/employees', [
            'mode' => 'hourly',
            'date' => $wandDate,
            'quick_fill' => 'all_present',
            'title' => 'Morning Biometric Punch',
        ], ['Authorization' => 'Bearer ' . $adminToken]);
        $this->assertContains($hourlyWrite->getStatusCode(), [200, 201]);
        $hourlyRecord = $this->decodeJson($hourlyWrite)['record'];
        $hourlyId = (int) $hourlyRecord['employee_attendance_hourly_id'];
        $empDailyId = (int) $hourlyRecord['employee_attendance_daily_id'];

        $hourlyList = $this->request('GET', "/api/v1/attendance/employees?mode=hourly&date={$wandDate}", null, [
            'Authorization' => 'Bearer ' . $adminToken,
        ]);
        $this->assertSame(200, $hourlyList->getStatusCode());
        $this->assertNotEmpty($this->decodeJson($hourlyList)['hourly_records']);

        $this->pdo->prepare('DELETE FROM employee_list_hourly_attendance WHERE employee_attendance_hourly_id = :id')->execute([':id' => $hourlyId]);
        $this->pdo->prepare('DELETE FROM employee_attendance_hourly WHERE employee_attendance_hourly_id = :id')->execute([':id' => $hourlyId]);
        $this->pdo->prepare('DELETE FROM employee_list_daily_attendance WHERE employee_attendance_daily_id = :id')->execute([':id' => $empDailyId]);
        $this->pdo->prepare('DELETE FROM employee_attendance_daily WHERE employee_attendance_daily_id = :id')->execute([':id' => $empDailyId]);
    }

    private function loginSchool1Admin(): string
    {
        $token = (string) $this->login('admin.dev@aya.example.test', 'AyaDemo!2026')['access_token'];
        $sw = $this->request('POST', '/api/v1/context/switch', [
            'school_id' => 1,
            'role' => 'school_admin',
        ], ['Authorization' => 'Bearer ' . $token]);
        $this->assertSame(200, $sw->getStatusCode());
        return $token;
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
        $tmp = tempnam(sys_get_temp_dir(), 'aya_s1_up_');
        $this->assertIsString($tmp);
        file_put_contents($tmp, $contents);

        $uploadedFile = new UploadedFile($tmp, $filename, $clientMime, strlen($contents), UPLOAD_ERR_OK);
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
     * @param list<array{0: string, 1: string, 2: string}> $filesSpec
     * @param array<string, string> $fields
     */
    private function uploadBatchMultipart(
        string $path,
        string $token,
        array $filesSpec,
        array $fields
    ): ResponseInterface {
        $tmps = [];
        $uploaded = [];
        foreach ($filesSpec as [$filename, $mime, $contents]) {
            $tmp = tempnam(sys_get_temp_dir(), 'aya_s1_bup_');
            $this->assertIsString($tmp);
            file_put_contents($tmp, $contents);
            $tmps[] = $tmp;
            $uploaded[] = new UploadedFile($tmp, $filename, $mime, strlen($contents), UPLOAD_ERR_OK);
        }

        $req = (new ServerRequestFactory())
            ->createServerRequest('POST', $path)
            ->withHeader('Authorization', 'Bearer ' . $token)
            ->withUploadedFiles(['files' => $uploaded])
            ->withParsedBody($fields);

        try {
            return $this->app->handle($req);
        } finally {
            foreach ($tmps as $t) {
                @unlink($t);
            }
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
