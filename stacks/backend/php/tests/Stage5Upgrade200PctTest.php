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

require_once dirname(__DIR__) . '/app/api/dbconnect.php';

final class Stage5Upgrade200PctTest extends TestCase
{
    private App $app;
    private PDO $pdo;
    private string $storageRoot;

    /** @var list<int> */
    private array $createdFeeIds = [];
    /** @var list<int> */
    private array $createdFeeStudentIds = [];
    /** @var list<int> */
    private array $createdDocIds = [];
    /** @var list<int> */
    private array $createdStudentIds = [];
    /** @var list<int> */
    private array $createdGuardianIds = [];
    /** @var list<int> */
    private array $createdPrimeUserIds = [];
    /** @var list<int> */
    private array $createdUserIds = [];
    /** @var list<int> */
    private array $createdDivIds = [];
    /** @var list<int> */
    private array $createdClassIds = [];
    /** @var list<int> */
    private array $createdBatchIds = [];
    /** @var list<int> */
    private array $createdUdiseBatchIds = [];
    /** @var list<int> */
    private array $createdReqIds = [];

    protected function setUp(): void
    {
        parent::setUp();
        dbconnect::reset();

        $this->storageRoot = sys_get_temp_dir() . '/aya_stage5_test_' . bin2hex(random_bytes(6));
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
            dmsMaxUploadBytes: 2 * 1024 * 1024
        );

        $this->pdo = (new dbconnect())->pdoConnect();
        $this->app = AppBootstrap::create($config, $this->pdo);
    }

    protected function tearDown(): void
    {
        foreach ($this->createdBatchIds as $bid) {
            $this->pdo->prepare('DELETE FROM bank_reconciliation_batches WHERE batch_id = :id')->execute([':id' => $bid]);
        }
        foreach ($this->createdUdiseBatchIds as $bid) {
            $this->pdo->prepare('DELETE FROM udise_import_batches WHERE batch_id = :id')->execute([':id' => $bid]);
        }
        foreach ($this->createdFeeStudentIds as $fsid) {
            $this->pdo->prepare('DELETE FROM cash_flow_fees WHERE fee_student_id = :id')->execute([':id' => $fsid]);
            $this->pdo->prepare('DELETE FROM fee_students WHERE fee_student_id = :id')->execute([':id' => $fsid]);
        }
        foreach ($this->createdFeeIds as $fid) {
            $this->pdo->prepare('DELETE FROM fee_school WHERE fee_id = :id')->execute([':id' => $fid]);
            $this->pdo->prepare('DELETE FROM fees WHERE fee_id = :id')->execute([':id' => $fid]);
        }
        foreach ($this->createdDocIds as $did) {
            $this->pdo->prepare('DELETE FROM dms_generated_records WHERE document_id = :id')->execute([':id' => $did]);
            $this->pdo->prepare('DELETE FROM dms_dispatch_register WHERE document_id = :id')->execute([':id' => $did]);
            $this->pdo->prepare('DELETE FROM dms_entity_links WHERE document_id = :id')->execute([':id' => $did]);
            $this->pdo->prepare('DELETE FROM dms_audit_logs WHERE document_id = :id')->execute([':id' => $did]);
            $this->pdo->prepare('DELETE FROM dms_documents WHERE document_id = :id')->execute([':id' => $did]);
        }
        foreach ($this->createdReqIds as $rid) {
            $this->pdo->prepare('DELETE FROM dms_requirements WHERE requirement_id = :id')->execute([':id' => $rid]);
        }
        foreach ($this->createdGuardianIds as $gid) {
            $this->pdo->prepare('DELETE FROM prime_guardians WHERE guardian_id = :id')->execute([':id' => $gid]);
        }
        foreach ($this->createdStudentIds as $stid) {
            $this->pdo->prepare('DELETE FROM prime_students WHERE student_id = :id')->execute([':id' => $stid]);
        }
        foreach ($this->createdPrimeUserIds as $pid) {
            $this->pdo->prepare('DELETE FROM prime_users WHERE user_prime_id = :id')->execute([':id' => $pid]);
        }
        foreach ($this->createdUserIds as $uid) {
            $this->pdo->prepare('DELETE FROM users WHERE user_id = :id')->execute([':id' => $uid]);
        }
        foreach ($this->createdDivIds as $did) {
            $this->pdo->prepare('DELETE FROM school_div WHERE school_div_id = :id')->execute([':id' => $did]);
        }
        foreach ($this->createdClassIds as $cid) {
            $this->pdo->prepare('DELETE FROM school_class WHERE school_class_id = :id')->execute([':id' => $cid]);
        }

        // Remove temp storage
        $it = new \RecursiveIteratorIterator(
            new \RecursiveDirectoryIterator($this->storageRoot, \FilesystemIterator::SKIP_DOTS),
            \RecursiveIteratorIterator::CHILD_FIRST
        );
        foreach ($it as $file) {
            $file->isDir() ? @rmdir($file->getPathname()) : @unlink($file->getPathname());
        }
        @rmdir($this->storageRoot);
        parent::tearDown();
    }

    public function testUpgradeABankStatementCsvMatcherAndAutoTax80cVault(): void
    {
        $accounts = $this->login('staff.accounts@aya.example.test', 'AyaDemo!2026');
        $guardian = $this->login('guardian.meera@aya.example.test', 'AyaDemo!2026');

        // Create a dedicated test student so 80C auto-filing is 100% deterministic
        $this->pdo->prepare(
            'INSERT INTO users (profile_id, email, name, phone, country_code, password_hash, user_blocked, user_is, otp_verified, date_created, date_modified)
             VALUES (:pid, :email, "Rhea Test80C", NULL, "+91", :pw, 0, "student", 1, NOW(6), NOW(6))'
        )->execute([
            ':pid' => 'aya-t80c-' . bin2hex(random_bytes(4)),
            ':email' => 'rhea80c.' . bin2hex(random_bytes(3)) . '@demo.aya.local',
            ':pw' => password_hash('AyaDemo2026!', PASSWORD_BCRYPT),
        ]);
        $uid = (int) $this->pdo->lastInsertId();
        $this->createdUserIds[] = $uid;

        $this->pdo->prepare(
            'INSERT INTO prime_users (school_id, user_id, primary_account_type, default_account_type, user_abb, first_name, middle_name, last_name, sex, date_of_birth, user_profile_pic_set, user_home_rectangle_image_set, user_home_rectangle_image, user_home_square_image, date_created, date_modified)
             VALUES (1, :uid, "student", "student", "RT", "Rhea", "", "Test80C", "Female", "2015-05-05", 0, 0, "", "", NOW(6), NOW(6))'
        )->execute([':uid' => $uid]);
        $pid = (int) $this->pdo->lastInsertId();
        $this->createdPrimeUserIds[] = $pid;

        $this->pdo->prepare(
            'INSERT INTO prime_students (roll_number, prime_id, user_sub_account_type, school_student_reg_id, school_id, school_div_id, school_class_id, student_lat, student_lan, location_tracking, student_sex, student_abb, student_first_name, student_middle_name, student_last_name, is_junior, is_deleted, created_by_user_prime_id, date_of_birth, date_created, date_modified)
             VALUES (99, :pid, "student", :reg, 1, 1, 1, 0, 0, 0, "Female", "RT", "Rhea", "", "Test80C", 0, 0, 1, "2015-05-05", NOW(6), NOW(6))'
        )->execute([':pid' => $pid, ':reg' => 'T80C-' . bin2hex(random_bytes(3))]);
        $studentId = (int) $this->pdo->lastInsertId();
        $this->createdStudentIds[] = $studentId;

        // Create two fee bills for this student: one to match cleanly, one to test short-payment mismatch
        $feeRes = $this->requestJson('POST', '/api/v1/fees', [
            'title' => 'Test Tuition Term 1',
            'fee_type' => 'school',
            'total_pre_tax' => 1500,
            'tax_rate' => 0,
            'assign_to_students' => true,
            'student_ids' => [$studentId],
        ], $accounts);
        self::assertSame(201, $feeRes['status']);
        $feeId1 = (int) $feeRes['body']['fee']['fee_id'];
        $this->createdFeeIds[] = $feeId1;

        $fsStmt = $this->pdo->prepare('SELECT fee_student_id FROM fee_students WHERE fee_id = :fid AND student_id = :stid LIMIT 1');
        $fsStmt->execute([':fid' => $feeId1, ':stid' => $studentId]);
        $fsId1 = (int) $fsStmt->fetchColumn();
        $this->createdFeeStudentIds[] = $fsId1;

        $utr1 = '412345678901';
        $csv = "Date,Narration,Credit Amount\n"
            . "2026-12-20,UPI/{$utr1}/AYA-B{$fsId1}/Rhea Test80C,1500.00\n"
            . "2026-12-20,UPI/999988887777/UNKNOWN PAYMENT,500.00\n";

        // Dry run must NOT modify DB or create a batch
        $dryRes = $this->requestJson('POST', '/api/v1/fees/bank-statement/reconcile', [
            'csv_text' => $csv,
            'filename' => 'hdfc-dec.csv',
            'dry_run' => true,
        ], $accounts);
        self::assertSame(200, $dryRes['status']);
        self::assertTrue($dryRes['body']['dry_run']);
        self::assertNull($dryRes['body']['batch_id']);
        self::assertSame(1, $dryRes['body']['matched_count']);
        self::assertSame(1, $dryRes['body']['unmatched_count']);
        self::assertSame(0, $dryRes['body']['reconciled_count']);

        // Short-payment mismatch must be flagged, NOT auto-approved
        $shortCsv = "Date,Description,Deposit\n"
            . "2026-12-20,UPI/{$utr1}/AYA-B{$fsId1}/Short Pay,1000.00\n";
        $shortRes = $this->requestJson('POST', '/api/v1/fees/bank-statement/reconcile', [
            'csv_text' => $shortCsv,
            'dry_run' => false,
        ], $accounts);
        self::assertSame(200, $shortRes['status']);
        self::assertSame(1, $shortRes['body']['mismatch_count']);
        self::assertSame(0, $shortRes['body']['reconciled_count']);
        $this->createdBatchIds[] = (int) $shortRes['body']['batch_id'];

        // Live full reconciliation settles the bill AND auto-files Section 80C PDF
        $liveRes = $this->requestJson('POST', '/api/v1/fees/bank-statement/reconcile', [
            'csv_text' => $csv,
            'filename' => 'hdfc-dec.csv',
            'dry_run' => false,
        ], $accounts);
        self::assertSame(200, $liveRes['status']);
        self::assertFalse($liveRes['body']['dry_run']);
        self::assertSame(1, $liveRes['body']['reconciled_count']);
        self::assertSame(1, $liveRes['body']['unmatched_count']);
        self::assertSame(1, $liveRes['body']['tax_80c_generated_count']);
        self::assertNotEmpty($liveRes['body']['tax_80c_document_ids']);
        $this->createdBatchIds[] = (int) $liveRes['body']['batch_id'];

        $receiptDocId = (int) ($liveRes['body']['rows'][0]['receipt_document_id'] ?? 0);
        $taxDocId = (int) ($liveRes['body']['tax_80c_document_ids'][0] ?? 0);
        self::assertGreaterThan(0, $receiptDocId);
        self::assertGreaterThan(0, $taxDocId);
        $this->createdDocIds[] = $receiptDocId;
        $this->createdDocIds[] = $taxDocId;

        // Replay must classify as already_paid and NOT duplicate 80C cert
        $replayRes = $this->requestJson('POST', '/api/v1/fees/bank-statement/reconcile', [
            'csv_text' => $csv,
            'dry_run' => false,
        ], $accounts);
        self::assertSame(200, $replayRes['status']);
        self::assertSame(1, $replayRes['body']['already_paid_count']);
        self::assertSame(0, $replayRes['body']['tax_80c_generated_count']);
        $this->createdBatchIds[] = (int) $replayRes['body']['batch_id'];

        // Guardian cannot call bank-statement reconciliation (403)
        $forbidden = $this->requestJson('POST', '/api/v1/fees/bank-statement/reconcile', [
            'csv_text' => $csv,
            'dry_run' => true,
        ], $guardian);
        self::assertSame(403, $forbidden['status']);
    }

    public function testUpgradeBNepHolisticProgressCardAndApaarExport(): void
    {
        $principal = $this->login('principal.nair@aya.example.test', 'AyaDemo!2026');
        $student = $this->login('student.asha@aya.example.test', 'AyaDemo!2026');

        // Generate NEP 2020 360° HPC PDF for Student 1001
        $hpcRes = $this->requestJson('POST', '/api/v1/dms/generate', [
            'template_type' => 'nep_holistic_progress_card',
            'target_entity_type' => 'student',
            'target_entity_id' => 1001,
            'academic_year' => '2026-27',
        ], $principal);
        self::assertSame(201, $hpcRes['status']);
        self::assertSame('nep_holistic_progress_card', $hpcRes['body']['generated_record']['template_type']);
        self::assertArrayHasKey('hpc_summary', $hpcRes['body']);
        self::assertArrayHasKey('identity', $hpcRes['body']['hpc_summary']);
        self::assertArrayHasKey('attendance', $hpcRes['body']['hpc_summary']);
        self::assertArrayHasKey('scholastic', $hpcRes['body']['hpc_summary']);
        self::assertArrayHasKey('holistic_evaluations', $hpcRes['body']['hpc_summary']);
        self::assertArrayHasKey('cocurricular', $hpcRes['body']['hpc_summary']);
        self::assertSame('910000001001', $hpcRes['body']['hpc_summary']['identity']['apaar_id']);
        self::assertSame('20260001001', $hpcRes['body']['hpc_summary']['identity']['udise_pen']);

        $docId = (int) $hpcRes['body']['document']['document_id'];
        $this->createdDocIds[] = $docId;

        // Download and verify %PDF-1.4 header
        $dl = $this->sendRaw('GET', "/api/v1/dms/documents/{$docId}/download", $principal);
        self::assertSame(200, $dl->getStatusCode());
        $pdfBytes = (string) $dl->getBody();
        self::assertStringStartsWith('%PDF-1.4', $pdfBytes);

        // Export APAAR CSV
        $expRes = $this->requestJson('GET', '/api/v1/schools/1/apaar-export', null, $principal);
        self::assertSame(200, $expRes['status']);
        self::assertGreaterThanOrEqual(3, $expRes['body']['apaar_populated_count']);
        self::assertStringContainsString('apaar_id,udise_pen', $expRes['body']['csv']);
        self::assertStringContainsString('910000001001', $expRes['body']['csv']);

        // Student cannot export APAAR CSV (403)
        $stuExp = $this->requestJson('GET', '/api/v1/schools/1/apaar-export', null, $student);
        self::assertSame(403, $stuExp['status']);
    }

    public function testUpgradeCUdiseImportAndCrossTenantIsolation(): void
    {
        $principal = $this->login('principal.nair@aya.example.test', 'AyaDemo!2026');
        $student = $this->login('student.asha@aya.example.test', 'AyaDemo!2026');

        $pen = '9900' . random_int(1000000, 9999999);
        $apaar = '8800' . random_int(10000000, 99999999);
        $csv = "Student Name,Class,Division,Roll No,DOB,Gender,UDISE PEN,APAAR ID,Parent Name,Mobile,Parent Email\n"
            . "Kabir UdiseTest,Grade 9Z,Omega,1,2012-08-15,Male,{$pen},{$apaar},Vikram UdiseTest,+919800001234,vikram.{$pen}@example.com\n";

        // Dry run preview
        $dryRes = $this->requestJson('POST', '/api/v1/schools/1/imports/udise', [
            'csv_text' => $csv,
            'filename' => 'udise-sample.csv',
            'dry_run' => true,
        ], $principal);
        self::assertSame(200, $dryRes['status']);
        self::assertTrue($dryRes['body']['dry_run']);
        self::assertSame(1, $dryRes['body']['classes_to_create']);
        self::assertSame(1, $dryRes['body']['divisions_to_create']);
        self::assertSame(1, $dryRes['body']['students_to_upsert']);
        self::assertSame(1, $dryRes['body']['guardians_to_upsert']);

        // Live import
        $liveRes = $this->requestJson('POST', '/api/v1/schools/1/imports/udise', [
            'csv_text' => $csv,
            'filename' => 'udise-sample.csv',
            'dry_run' => false,
        ], $principal);
        self::assertSame(200, $liveRes['status']);
        self::assertFalse($liveRes['body']['dry_run']);
        self::assertSame(1, $liveRes['body']['classes_created']);
        self::assertSame(1, $liveRes['body']['divisions_created']);
        self::assertSame(1, $liveRes['body']['students_upserted']);
        self::assertSame(1, $liveRes['body']['guardians_upserted']);
        $this->createdUdiseBatchIds[] = (int) $liveRes['body']['batch_id'];

        // Track created rows for cleanup
        $stStmt = $this->pdo->prepare('SELECT student_id, prime_id, school_class_id, school_div_id FROM prime_students WHERE school_id = 1 AND udise_pen = :pen LIMIT 1');
        $stStmt->execute([':pen' => $pen]);
        $stRow = $stStmt->fetch(PDO::FETCH_ASSOC);
        self::assertIsArray($stRow);
        $this->createdStudentIds[] = (int) $stRow['student_id'];
        $this->createdPrimeUserIds[] = (int) $stRow['prime_id'];
        $this->createdClassIds[] = (int) $stRow['school_class_id'];
        $this->createdDivIds[] = (int) $stRow['school_div_id'];

        $gStmt = $this->pdo->prepare('SELECT guardian_id, prime_id FROM prime_guardians WHERE school_id = 1 AND student_id = :stid LIMIT 1');
        $gStmt->execute([':stid' => (int) $stRow['student_id']]);
        $gRow = $gStmt->fetch(PDO::FETCH_ASSOC);
        if (is_array($gRow)) {
            $this->createdGuardianIds[] = (int) $gRow['guardian_id'];
            $this->createdPrimeUserIds[] = (int) $gRow['prime_id'];
        }

        // Capture any newly created user_ids for cleanup
        $uStmt = $this->pdo->prepare('SELECT user_id FROM prime_users WHERE user_prime_id IN (?, ?)');
        $uStmt->execute([(int) $stRow['prime_id'], is_array($gRow) ? (int) $gRow['prime_id'] : 0]);
        foreach ($uStmt->fetchAll(PDO::FETCH_COLUMN) as $uid) {
            $this->createdUserIds[] = (int) $uid;
        }

        // Capture newly created checklists
        if ((int) $liveRes['body']['checklists_created'] > 0) {
            $rStmt = $this->pdo->query(
                'SELECT requirement_id FROM dms_requirements WHERE school_id = 1 AND title IN ("Birth Certificate", "APAAR / Aadhaar Copy", "Previous School Transfer Certificate")'
            );
            foreach ($rStmt?->fetchAll(PDO::FETCH_COLUMN) ?: [] as $rid) {
                $this->createdReqIds[] = (int) $rid;
            }
        }

        // Idempotent re-import creates 0 new classes, divisions, or checklists
        $reRes = $this->requestJson('POST', '/api/v1/schools/1/imports/udise', [
            'csv_text' => $csv,
            'filename' => 'udise-sample.csv',
            'dry_run' => false,
        ], $principal);
        self::assertSame(200, $reRes['status']);
        self::assertSame(0, $reRes['body']['classes_created']);
        self::assertSame(0, $reRes['body']['divisions_created']);
        self::assertSame(0, $reRes['body']['checklists_created']);
        self::assertSame(1, $reRes['body']['students_upserted']);
        $this->createdUdiseBatchIds[] = (int) $reRes['body']['batch_id'];

        // Cross-tenant 403 isolation (school 1 principal -> school 2) & student 403
        $crossTenant = $this->requestJson('POST', '/api/v1/schools/2/imports/udise', [
            'csv_text' => $csv,
            'dry_run' => true,
        ], $principal);
        self::assertSame(403, $crossTenant['status']);

        $stuImp = $this->requestJson('POST', '/api/v1/schools/1/imports/udise', [
            'csv_text' => $csv,
            'dry_run' => true,
        ], $student);
        self::assertSame(403, $stuImp['status']);
    }

    private function login(string $identifier, string $password): string
    {
        $res = $this->requestJson('POST', '/api/v1/auth/login', [
            'identifier' => $identifier,
            'password' => $password,
        ]);
        self::assertSame(200, $res['status'], "Login failed for {$identifier}");
        return (string) $res['body']['access_token'];
    }

    /**
     * @param array<string, mixed>|null $payload
     * @return array{status: int, body: array<string, mixed>}
     */
    private function requestJson(string $method, string $path, ?array $payload = null, ?string $token = null): array
    {
        $res = $this->sendRaw($method, $path, $token, $payload);
        $decoded = json_decode((string) $res->getBody(), true);
        return [
            'status' => $res->getStatusCode(),
            'body' => is_array($decoded) ? $decoded : [],
        ];
    }

    /**
     * @param array<string, mixed>|null $payload
     */
    private function sendRaw(string $method, string $path, ?string $token = null, ?array $payload = null): ResponseInterface
    {
        $factory = new ServerRequestFactory();
        $streamFactory = new StreamFactory();
        $req = $factory->createServerRequest($method, $path);
        if ($token !== null) {
            $req = $req->withHeader('Authorization', 'Bearer ' . $token);
        }
        if ($payload !== null) {
            $req = $req
                ->withHeader('Content-Type', 'application/json')
                ->withBody($streamFactory->createStream(json_encode($payload, JSON_THROW_ON_ERROR)));
        }
        return $this->app->handle($req);
    }
}
