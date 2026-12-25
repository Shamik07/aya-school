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

final class Stage3FinanceWorkflowsHiringTest extends TestCase
{
    private const WEBHOOK_SECRET = 'stage3-phpunit-webhook-hmac-secret-2026';

    private App $appNoWebhook;
    private App $appWithWebhook;
    private PDO $pdo;
    private string $storageRoot;
    /** @var list<int> */
    private array $createdDocIds = [];
    /** @var list<int> */
    private array $createdFeeIds = [];
    /** @var list<int> */
    private array $createdSalaryMonthIds = [];
    /** @var list<int> */
    private array $createdSubBillIds = [];
    /** @var list<int> */
    private array $createdSubPlanIds = [];
    /** @var list<int> */
    private array $createdAlumniAppIds = [];
    /** @var list<int> */
    private array $createdExStudentIds = [];
    /** @var list<int> */
    private array $createdBatchIds = [];

    protected function setUp(): void
    {
        parent::setUp();
        dbconnect::reset();

        $this->storageRoot = sys_get_temp_dir() . '/aya_stage3_test_' . bin2hex(random_bytes(6));
        mkdir($this->storageRoot, 0750, true);

        $baseArgs = [
            'env' => 'test',
            'debug' => false,
            'authSecret' => 'aya-test-secret-key-at-least-32-bytes-long',
            'sessionTtlSeconds' => 3600,
            'allowedOrigins' => ['https://aya.shamik.app', 'https://app.aya.shamik.app'],
            'appVersion' => '1.0.0',
            'dmsStorageDriver' => 'local',
            'dmsLocalRoot' => $this->storageRoot,
            'dmsMaxUploadBytes' => 2 * 1024 * 1024,
            'googleOidcClientId' => '',
            'publicBaseUrl' => 'https://aya.shamik.app',
            'livekitUrl' => 'wss://livekit.aya.example.test',
            'livekitApiKey' => 'APIKeyStage3Test123',
            'livekitApiSecret' => 'APISecretStage3TestKeyMustBe32BytesMin!',
        ];

        $this->pdo = (new dbconnect())->pdoConnect();
        $this->appNoWebhook = AppBootstrap::create(
            new AppConfig(...array_merge($baseArgs, ['paymentWebhookSecret' => ''])),
            $this->pdo
        );
        $this->appWithWebhook = AppBootstrap::create(
            new AppConfig(...array_merge($baseArgs, ['paymentWebhookSecret' => self::WEBHOOK_SECRET])),
            $this->pdo
        );
    }

    protected function tearDown(): void
    {
        foreach ($this->createdFeeIds as $feeId) {
            $fsStmt = $this->pdo->prepare('SELECT fee_student_id, receipt_document_id FROM fee_students WHERE fee_id = :fid');
            $fsStmt->execute([':fid' => $feeId]);
            foreach ($fsStmt->fetchAll(PDO::FETCH_ASSOC) as $fs) {
                $fsId = (int) $fs['fee_student_id'];
                if ($fs['receipt_document_id'] !== null) {
                    $this->createdDocIds[] = (int) $fs['receipt_document_id'];
                }
                $this->pdo->prepare('DELETE FROM aya_payment_webhook_events WHERE target_type = "fee_student" AND target_id = :id')
                    ->execute([':id' => $fsId]);
                $cfStmt = $this->pdo->prepare('SELECT cash_flow_id FROM cash_flow_fees WHERE fee_student_id = :id');
                $cfStmt->execute([':id' => $fsId]);
                foreach ($cfStmt->fetchAll(PDO::FETCH_COLUMN) as $cfId) {
                    $this->pdo->prepare('DELETE FROM cash_flow_fees WHERE cash_flow_id = :cfid')->execute([':cfid' => (int) $cfId]);
                    $this->pdo->prepare('DELETE FROM cash_flow WHERE cash_flow_id = :cfid')->execute([':cfid' => (int) $cfId]);
                }
            }
            $this->pdo->prepare('DELETE FROM fee_students WHERE fee_id = :fid')->execute([':fid' => $feeId]);
            $this->pdo->prepare('DELETE FROM fee_division WHERE fee_id = :fid')->execute([':fid' => $feeId]);
            $this->pdo->prepare('DELETE FROM fee_class WHERE fee_id = :fid')->execute([':fid' => $feeId]);
            $this->pdo->prepare('DELETE FROM fee_school WHERE fee_id = :fid')->execute([':fid' => $feeId]);
            $this->pdo->prepare('DELETE FROM fees WHERE fee_id = :fid')->execute([':fid' => $feeId]);
        }

        foreach ($this->createdSalaryMonthIds as $smId) {
            $sStmt = $this->pdo->prepare('SELECT salary_id, receipt_document_id FROM salary WHERE salary_month_id = :smid');
            $sStmt->execute([':smid' => $smId]);
            foreach ($sStmt->fetchAll(PDO::FETCH_ASSOC) as $sal) {
                $salId = (int) $sal['salary_id'];
                if ($sal['receipt_document_id'] !== null) {
                    $this->createdDocIds[] = (int) $sal['receipt_document_id'];
                }
                $cfStmt = $this->pdo->prepare('SELECT cash_flow_id FROM cash_flow_salaries WHERE salary_id = :sid');
                $cfStmt->execute([':sid' => $salId]);
                foreach ($cfStmt->fetchAll(PDO::FETCH_COLUMN) as $cfId) {
                    $this->pdo->prepare('DELETE FROM cash_flow_salaries WHERE cash_flow_id = :cfid')->execute([':cfid' => (int) $cfId]);
                    $this->pdo->prepare('DELETE FROM cash_flow WHERE cash_flow_id = :cfid')->execute([':cfid' => (int) $cfId]);
                }
                $this->pdo->prepare('DELETE FROM salary_earnings WHERE salary_id = :sid')->execute([':sid' => $salId]);
                $this->pdo->prepare('DELETE FROM salary_deductions WHERE salary_id = :sid')->execute([':sid' => $salId]);
            }
            $this->pdo->prepare('DELETE FROM salary WHERE salary_month_id = :smid')->execute([':smid' => $smId]);
            $this->pdo->prepare('DELETE FROM salary_month WHERE salary_month_id = :smid')->execute([':smid' => $smId]);
        }

        foreach ($this->createdSubBillIds as $bId) {
            $bStmt = $this->pdo->prepare('SELECT receipt_document_id FROM subscription_bills WHERE subscription_bill_id = :id');
            $bStmt->execute([':id' => $bId]);
            $bDoc = $bStmt->fetchColumn();
            if ($bDoc !== false && $bDoc !== null) {
                $this->createdDocIds[] = (int) $bDoc;
            }
            $this->pdo->prepare('UPDATE subscription_clients SET current_subscription_plan_id = 1, running_subscription_bill_id = 1 WHERE school_id = 1 AND running_subscription_bill_id = :bid')
                ->execute([':bid' => $bId]);
            $this->pdo->prepare('DELETE FROM subscription_bill_paid WHERE subscription_bill_id = :id')->execute([':id' => $bId]);
            $this->pdo->prepare('DELETE FROM subscription_bills WHERE subscription_bill_id = :id')->execute([':id' => $bId]);
        }
        foreach ($this->createdSubPlanIds as $plId) {
            $this->pdo->prepare('DELETE FROM subscription_plans WHERE subscription_plan_id = :id')->execute([':id' => $plId]);
        }

        foreach ($this->createdAlumniAppIds as $appId) {
            $this->pdo->prepare('DELETE FROM ex_student_application_approved WHERE ex_student_application_id = :id')->execute([':id' => $appId]);
            $this->pdo->prepare('DELETE FROM ex_student_application WHERE ex_student_application_id = :id')->execute([':id' => $appId]);
        }
        foreach ($this->createdExStudentIds as $exId) {
            $this->pdo->prepare('DELETE FROM prime_ex_students WHERE ex_student_id = :id')->execute([':id' => $exId]);
        }
        if ($this->createdBatchIds !== [] || $this->createdExStudentIds !== []) {
            $this->pdo->exec('UPDATE users SET user_is = "guest" WHERE user_id = 119');
            $this->pdo->prepare('DELETE FROM prime_users WHERE user_id = 119 AND school_id = 1')->execute();
        }
        foreach ($this->createdBatchIds as $batchId) {
            $this->pdo->prepare('DELETE FROM ex_student_division WHERE ex_student_class_id = :id')->execute([':id' => $batchId]);
            $this->pdo->prepare('DELETE FROM ex_student_class WHERE ex_student_class_id = :id')->execute([':id' => $batchId]);
        }

        foreach (array_values(array_unique($this->createdDocIds)) as $docId) {
            $this->pdo->prepare('DELETE FROM dms_generated_records WHERE document_id = :id')->execute([':id' => $docId]);
            $this->pdo->prepare('DELETE FROM dms_entity_links WHERE document_id = :id')->execute([':id' => $docId]);
            $this->pdo->prepare('DELETE FROM dms_audit_logs WHERE document_id = :id')->execute([':id' => $docId]);
            $this->pdo->prepare('UPDATE dms_documents SET current_version_id = NULL WHERE document_id = :id')->execute([':id' => $docId]);
            $this->pdo->prepare('DELETE FROM dms_document_versions WHERE document_id = :id')->execute([':id' => $docId]);
            $this->pdo->prepare('DELETE FROM dms_documents WHERE document_id = :id')->execute([':id' => $docId]);
        }

        $this->removeDir($this->storageRoot);
        parent::tearDown();
    }

    public function testS31SixTabFeesDirectUpiIntentUtrReconciliationDmsPdfAndHmacWebhook(): void
    {
        $accountsToken = $this->login('staff.accounts@aya.example.test', 'AyaDemo!2026')['access_token'];
        $guardianToken = $this->login('guardian.meera@aya.example.test', 'AyaDemo!2026')['access_token'];
        $studentToken = $this->login('student.asha@aya.example.test', 'AyaDemo!2026')['access_token'];
        $guestToken = $this->login('guest.visitor@aya.example.test', 'AyaDemo!2026')['access_token'];

        // 1. School UPI & GST settings GET + PATCH by StaffTypeC (Accounts)
        $setRes = $this->request('PATCH', '/api/v1/fees/settings', [
            'receiver_upi_id' => 'ayacampus@sbi',
            'merchant_name' => 'Aya Demo High School Trust',
            'gstin' => '27AAACA2026H1Z9',
            'late_fee_grace_days' => 7,
            'late_fee_flat_amount' => 250,
        ], ['Authorization' => "Bearer {$accountsToken}"]);
        $this->assertSame(200, $setRes->getStatusCode(), (string) $setRes->getBody());
        $settings = $this->decodeJson($setRes)['settings'];
        $this->assertSame('ayacampus@sbi', $settings['receiver_upi_id']);
        $this->assertSame('27AAACA2026H1Z9', $settings['gstin']);

        // 2. Fee Plan CRUD
        $planCreate = $this->request('POST', '/api/v1/fees/plans', [
            'plan_title' => 'Stage 3 STEM Enrichment Plan',
            'plan_description' => 'Quarterly STEM & Robotics installment plan',
            'has_installments' => true,
            'number_of_installments' => 4,
            'total_pre_tax_cost' => 10000,
            'tax_rate' => 18,
            'tax_title' => 'GST 18%',
            'late_fee_amount' => 300,
        ], ['Authorization' => "Bearer {$accountsToken}"]);
        $this->assertSame(201, $planCreate->getStatusCode(), (string) $planCreate->getBody());
        $planId = (int) $this->decodeJson($planCreate)['fee_plan']['fee_plan_id'];

        $planPatch = $this->request('PATCH', "/api/v1/fees/plans/{$planId}", [
            'plan_title' => 'Stage 3 STEM Enrichment Plan (Updated)',
            'total_pre_tax_cost' => 12000,
        ], ['Authorization' => "Bearer {$accountsToken}"]);
        $this->assertSame(200, $planPatch->getStatusCode());
        $this->assertEquals(14160.0, (float) $this->decodeJson($planPatch)['fee_plan']['total_post_tax']);

        // 3. Create Fee Structure with line items, 18% GST, overdue late fee, assigned to students 1001 & 1002
        $feeCreate = $this->request('POST', '/api/v1/fees', [
            'fee_plan_id' => $planId,
            'fee_type' => 'division',
            'school_div_id' => 1,
            'title' => 'Stage 3 PHPUnit Robotics Workshop Fee',
            'line_items' => [
                ['title' => 'Kit & Sensors', 'amount' => 2000],
                ['title' => 'Lab Mentorship', 'amount' => 500],
            ],
            'tax_rate' => 18,
            'tax_title' => 'GST 18%',
            'has_late_fee' => true,
            'late_fee' => 200,
            'is_over_due' => true,
            'date_expiry' => '2026-11-01',
            'student_ids' => [1001, 1002],
        ], ['Authorization' => "Bearer {$accountsToken}"]);
        $this->assertSame(201, $feeCreate->getStatusCode(), (string) $feeCreate->getBody());
        $feeCreatedBody = $this->decodeJson($feeCreate);
        $feeId = (int) $feeCreatedBody['fee']['fee_id'];
        $this->createdFeeIds[] = $feeId;
        $this->assertSame(2, $feeCreatedBody['assigned_student_count']);

        // Locate created fee_student_ids for Asha (1001) and Rohan (1002)
        $duesRes = $this->request('GET', '/api/v1/fees/students?status=pending', null, [
            'Authorization' => "Bearer {$accountsToken}",
        ]);
        $this->assertSame(200, $duesRes->getStatusCode());
        $allPending = $this->decodeJson($duesRes)['fee_students'];
        $fsAsha = null;
        $fsRohan = null;
        foreach ($allPending as $row) {
            if ((int) $row['fee_id'] === $feeId && (int) $row['student_id'] === 1001) {
                $fsAsha = (int) $row['fee_student_id'];
            }
            if ((int) $row['fee_id'] === $feeId && (int) $row['student_id'] === 1002) {
                $fsRohan = (int) $row['fee_student_id'];
            }
        }
        $this->assertNotNull($fsAsha);
        $this->assertNotNull($fsRohan);

        // 4. Direct School UPI Payment Intent (`upi://pay?...`)
        // Base 2500 + 18% GST (450) + Late fee (200) = 3150.00
        $intentRes = $this->request('POST', "/api/v1/fees/students/{$fsAsha}/upi-intent", null, [
            'Authorization' => "Bearer {$guardianToken}",
        ]);
        $this->assertSame(200, $intentRes->getStatusCode(), (string) $intentRes->getBody());
        $intent = $this->decodeJson($intentRes);
        $this->assertEquals(2500.0, (float) $intent['base_amount']);
        $this->assertEquals(18.0, (float) $intent['tax_rate']);
        $this->assertEquals(450.0, (float) $intent['tax_amount']);
        $this->assertTrue($intent['late_fee_applied']);
        $this->assertEquals(3150.0, (float) $intent['total_payable']);
        $this->assertStringStartsWith('upi://pay?pa=ayacampus@sbi&pn=', (string) $intent['upi_uri']);
        $this->assertStringContainsString('&am=3150.00&cu=INR&tn=', (string) $intent['upi_uri']);
        $this->assertStringContainsString('&tr=AYA-FEE-1-', (string) $intent['upi_uri']);

        // 5. 12-Digit UTR Submission + Validation + Duplicate UTR Rejection (409)
        $badUtr = $this->request('POST', "/api/v1/fees/students/{$fsAsha}/submit-utr", [
            'utr_number' => '12345ABC',
        ], ['Authorization' => "Bearer {$guardianToken}"]);
        $this->assertSame(422, $badUtr->getStatusCode());

        $utr1 = '719283746510';
        $subUtr = $this->request('POST', "/api/v1/fees/students/{$fsAsha}/submit-utr", [
            'utr_number' => $utr1,
        ], ['Authorization' => "Bearer {$guardianToken}"]);
        $this->assertSame(200, $subUtr->getStatusCode(), (string) $subUtr->getBody());
        $subUtrBody = $this->decodeJson($subUtr);
        $this->assertFalse($subUtrBody['idempotent_replay']);
        $this->assertSame('pending_verification', $subUtrBody['fee_student']['payment_status']);
        $this->assertSame($utr1, $subUtrBody['fee_student']['utr_number']);

        // Idempotent replay on same bill + same UTR
        $subUtrReplay = $this->request('POST', "/api/v1/fees/students/{$fsAsha}/submit-utr", [
            'utr_number' => $utr1,
        ], ['Authorization' => "Bearer {$guardianToken}"]);
        $this->assertSame(200, $subUtrReplay->getStatusCode());
        $this->assertTrue($this->decodeJson($subUtrReplay)['idempotent_replay']);

        // Duplicate UTR across a DIFFERENT bill MUST fail with 409 duplicate_utr
        $dupUtr = $this->request('POST', "/api/v1/fees/students/{$fsRohan}/submit-utr", [
            'utr_number' => $utr1,
        ], ['Authorization' => "Bearer {$guardianToken}"]);
        $this->assertSame(409, $dupUtr->getStatusCode(), (string) $dupUtr->getBody());
        $this->assertSame('duplicate_utr', $this->decodeJson($dupUtr)['error']['code']);

        // 6. Idempotent 1-Click Accounts UTR Reconciliation -> DMS `%PDF-1.4` Fee Receipt + Single Cashflow Row
        $rec1 = $this->request('POST', "/api/v1/fees/students/{$fsAsha}/reconcile", [
            'decision' => 'approve',
            'note' => 'Verified SBI merchant credit statement',
        ], ['Authorization' => "Bearer {$accountsToken}"]);
        $this->assertSame(200, $rec1->getStatusCode(), (string) $rec1->getBody());
        $rec1Body = $this->decodeJson($rec1);
        $this->assertFalse($rec1Body['idempotent_replay']);
        $this->assertSame('paid', $rec1Body['fee_student']['payment_status']);
        $receiptDocId = (int) $rec1Body['receipt_document_id'];
        $cashFlowId = (int) $rec1Body['cash_flow_id'];
        $this->assertGreaterThan(0, $receiptDocId);
        $this->assertGreaterThan(0, $cashFlowId);
        $this->createdDocIds[] = $receiptDocId;

        // Retry reconciliation -> strictly idempotent, no duplicate cash_flow row!
        $rec2 = $this->request('POST', "/api/v1/fees/students/{$fsAsha}/reconcile", [
            'decision' => 'approve',
        ], ['Authorization' => "Bearer {$accountsToken}"]);
        $this->assertSame(200, $rec2->getStatusCode());
        $rec2Body = $this->decodeJson($rec2);
        $this->assertTrue($rec2Body['idempotent_replay']);
        $this->assertSame($receiptDocId, (int) $rec2Body['receipt_document_id']);
        $this->assertSame($cashFlowId, (int) $rec2Body['cash_flow_id']);

        $cfCntStmt = $this->pdo->prepare('SELECT COUNT(*) FROM cash_flow_fees WHERE fee_student_id = :id');
        $cfCntStmt->execute([':id' => $fsAsha]);
        $this->assertSame(1, (int) $cfCntStmt->fetchColumn());

        // Verify DMS `%PDF-1.4` bytes accessible to Accounts, linked Guardian, and Student, but 403 to Guest
        foreach ([$accountsToken, $guardianToken, $studentToken] as $tok) {
            $pdfRes = $this->request('GET', "/api/v1/dms/documents/{$receiptDocId}/preview", null, [
                'Authorization' => "Bearer {$tok}",
            ]);
            $this->assertSame(200, $pdfRes->getStatusCode());
            $this->assertStringStartsWith('%PDF-1.4', (string) $pdfRes->getBody());
        }
        $guestPdf = $this->request('GET', "/api/v1/dms/documents/{$receiptDocId}/preview", null, [
            'Authorization' => "Bearer {$guestToken}",
        ]);
        $this->assertSame(403, $guestPdf->getStatusCode());

        // 7. Public HMAC-SHA256 Payment Gateway Webhook (fail-closed 503 -> invalid sig 401 -> valid 200 -> replay 200)
        $webhookPayload = [
            'event_id' => 'evt_stage3_phpunit_' . bin2hex(random_bytes(4)),
            'fee_student_id' => $fsRohan,
            'utr_number' => '819283746511',
            'amount' => 3150.00,
        ];
        $rawWebhookJson = json_encode($webhookPayload, JSON_THROW_ON_ERROR);
        $validSig = hash_hmac('sha256', $rawWebhookJson, self::WEBHOOK_SECRET);

        $unconfiguredRes = $this->rawWebhookRequest($this->appNoWebhook, $rawWebhookJson, $validSig);
        $this->assertSame(503, $unconfiguredRes->getStatusCode());
        $this->assertSame('webhook_not_configured', $this->decodeJson($unconfiguredRes)['error']['code']);

        $badSigRes = $this->rawWebhookRequest($this->appWithWebhook, $rawWebhookJson, 'sha256=0000deadbeef');
        $this->assertSame(401, $badSigRes->getStatusCode());
        $this->assertSame('invalid_webhook_signature', $this->decodeJson($badSigRes)['error']['code']);

        $okWebhookRes = $this->rawWebhookRequest($this->appWithWebhook, $rawWebhookJson, "sha256={$validSig}");
        $this->assertSame(200, $okWebhookRes->getStatusCode(), (string) $okWebhookRes->getBody());
        $okWebhook = $this->decodeJson($okWebhookRes);
        $this->assertTrue($okWebhook['verified']);
        $this->assertFalse($okWebhook['idempotent_replay']);
        $rohanReceiptId = (int) $okWebhook['receipt_document_id'];
        $this->assertGreaterThan(0, $rohanReceiptId);
        $this->createdDocIds[] = $rohanReceiptId;

        $replayWebhookRes = $this->rawWebhookRequest($this->appWithWebhook, $rawWebhookJson, $validSig);
        $this->assertSame(200, $replayWebhookRes->getStatusCode());
        $this->assertTrue($this->decodeJson($replayWebhookRes)['idempotent_replay']);

        $cfCntStmt->execute([':id' => $fsRohan]);
        $this->assertSame(1, (int) $cfCntStmt->fetchColumn());

        // Cleanup fee plan
        $this->assertSame(200, $this->request('DELETE', "/api/v1/fees/plans/{$planId}", null, [
            'Authorization' => "Bearer {$accountsToken}",
        ])->getStatusCode());
    }

    public function testS32MonthlyCashflowCrudAndFourTabStaffPayrollWithConfidentialPayslipRbac(): void
    {
        $accountsToken = $this->login('staff.accounts@aya.example.test', 'AyaDemo!2026')['access_token'];
        $trusteeToken = $this->login('trustee.kulkarni@aya.example.test', 'AyaDemo!2026')['access_token'];
        $teacherSubjectToken = $this->login('teacher.subject@aya.example.test', 'AyaDemo!2026')['access_token'];
        $teacherKabirToken = $this->login('teacher.kabir@aya.example.test', 'AyaDemo!2026')['access_token'];

        // 1. Monthly CashFlow CRUD + Trustee Read-Audit vs Write Forbidden
        $cfCreate = $this->request('POST', '/api/v1/finances/cashflow', [
            'month' => '2026-12',
            'is_income' => false,
            'title' => 'Physics Lab Oscilloscopes Invoice',
            'type' => 'vendor_invoice',
            'vendor_name' => 'Konkan Scientific Instruments',
            'amount' => 24800,
            'document_id' => 30,
        ], ['Authorization' => "Bearer {$accountsToken}"]);
        $this->assertSame(201, $cfCreate->getStatusCode(), (string) $cfCreate->getBody());
        $cfId = (int) $this->decodeJson($cfCreate)['entry']['cash_flow_id'];

        $cfPatch = $this->request('PATCH', "/api/v1/finances/cashflow/{$cfId}", [
            'amount' => 25500,
            'notes' => 'Includes calibration certificate',
        ], ['Authorization' => "Bearer {$accountsToken}"]);
        $this->assertSame(200, $cfPatch->getStatusCode());
        $this->assertEquals(25500.0, (float) $this->decodeJson($cfPatch)['entry']['amount']);

        // Trustee read-audit = 200, write = 403
        $this->assertSame(200, $this->request('GET', '/api/v1/finances/cashflow?month=2026-12', null, [
            'Authorization' => "Bearer {$trusteeToken}",
        ])->getStatusCode());
        $this->assertSame(403, $this->request('POST', '/api/v1/finances/cashflow', [
            'month' => '2026-12',
            'is_income' => false,
            'title' => 'Unauthorized Trustee Write',
            'type' => 'petty_cash',
            'amount' => 100,
        ], ['Authorization' => "Bearer {$trusteeToken}"])->getStatusCode());

        $this->assertSame(200, $this->request('DELETE', "/api/v1/finances/cashflow/{$cfId}", null, [
            'Authorization' => "Bearer {$accountsToken}",
        ])->getStatusCode());

        // 2. 4-Tab Staff Payroll: Package CRUD -> Idempotent Run -> Salary Payout -> My Payslips RBAC
        $pkgRes = $this->request('POST', '/api/v1/salaries/packages', [
            'title' => 'Stage 3 Senior Lab Coordinator Band',
            'role_band' => 'teacher',
            'base_salary' => 42000,
            'earnings' => [
                ['code' => 'HRA', 'label' => 'House Rent Allowance', 'amount' => 8000],
                ['code' => 'DA', 'label' => 'Dearness Allowance', 'amount' => 4000],
                ['code' => 'TRN', 'label' => 'Transport Allowance', 'amount' => 2000],
            ],
            'deductions' => [
                ['code' => 'PF', 'label' => 'Provident Fund', 'amount' => 1800],
                ['code' => 'TDS', 'label' => 'Income Tax TDS', 'amount' => 1500],
                ['code' => 'PT', 'label' => 'Professional Tax', 'amount' => 200],
            ],
        ], ['Authorization' => "Bearer {$accountsToken}"]);
        $this->assertSame(201, $pkgRes->getStatusCode(), (string) $pkgRes->getBody());
        $pkg = $this->decodeJson($pkgRes)['package'];
        $pkgId = (int) $pkg['package_id'];
        $this->assertEquals(56000.0, (float) $pkg['gross_earnings']);
        $this->assertEquals(3500.0, (float) $pkg['total_deductions']);
        $this->assertEquals(52500.0, (float) $pkg['net_salary']);

        // Idempotent payroll run for 2027-02 (cleaned up in tearDown)
        $run1 = $this->request('POST', '/api/v1/salaries/runs', [
            'month' => '2027-02',
        ], ['Authorization' => "Bearer {$accountsToken}"]);
        $this->assertSame(201, $run1->getStatusCode(), (string) $run1->getBody());
        $run1Body = $this->decodeJson($run1);
        $smId = (int) $run1Body['run']['salary_month_id'];
        $this->createdSalaryMonthIds[] = $smId;
        $this->assertGreaterThan(0, (int) $run1Body['generated_count']);

        $run2 = $this->request('POST', '/api/v1/salaries/runs', [
            'month' => '2027-02',
        ], ['Authorization' => "Bearer {$accountsToken}"]);
        $this->assertSame(201, $run2->getStatusCode());
        $this->assertSame(0, (int) $this->decodeJson($run2)['generated_count']);

        // Fetch employee salaries for 2027-02 & pay Meenakshi (teacher.subject, prime_id=111)
        $empSalRes = $this->request('GET', '/api/v1/salaries/employees?month=2027-02', null, [
            'Authorization' => "Bearer {$accountsToken}",
        ]);
        $this->assertSame(200, $empSalRes->getStatusCode());
        $empSalaries = $this->decodeJson($empSalRes)['employee_salaries'];
        $meenakshiSal = array_values(array_filter(
            $empSalaries,
            static fn (array $s): bool => (int) ($s['employee_prime_id'] ?? 0) === 111
        ));
        $this->assertNotEmpty($meenakshiSal);
        $targetSalId = (int) $meenakshiSal[0]['employee_salary_id'];

        $payRes = $this->request('POST', "/api/v1/salaries/employees/{$targetSalId}/pay", [
            'payment_mode' => 'bank_transfer',
            'utr_or_ref' => 'NEFT202702111001',
        ], ['Authorization' => "Bearer {$accountsToken}"]);
        $this->assertSame(200, $payRes->getStatusCode(), (string) $payRes->getBody());
        $payBody = $this->decodeJson($payRes);
        $payslipDocId = (int) $payBody['receipt_document_id'];
        $this->assertGreaterThan(0, $payslipDocId);
        $this->assertGreaterThan(0, (int) $payBody['cash_flow_id']);
        $this->createdDocIds[] = $payslipDocId;

        // Replay payout -> idempotent
        $payReplay = $this->request('POST', "/api/v1/salaries/employees/{$targetSalId}/pay", [
            'payment_mode' => 'bank_transfer',
        ], ['Authorization' => "Bearer {$accountsToken}"]);
        $this->assertSame(200, $payReplay->getStatusCode());
        $this->assertTrue($this->decodeJson($payReplay)['idempotent_replay']);

        // RBAC Isolation: Teacher gets 403 on full employee payroll, sees ONLY own payslips on /my-payslips
        $this->assertSame(403, $this->request('GET', '/api/v1/salaries/employees?month=2027-02', null, [
            'Authorization' => "Bearer {$teacherSubjectToken}",
        ])->getStatusCode());

        $mySlipsRes = $this->request('GET', '/api/v1/salaries/my-payslips', null, [
            'Authorization' => "Bearer {$teacherSubjectToken}",
        ]);
        $this->assertSame(200, $mySlipsRes->getStatusCode());
        $mySlips = $this->decodeJson($mySlipsRes)['payslips'];
        $this->assertNotEmpty($mySlips);
        foreach ($mySlips as $slip) {
            $this->assertSame(111, (int) $slip['employee_prime_id']);
        }

        // Meenakshi can preview her own `hr_confidential` `%PDF-1.4` payslip, while Kabir gets 403!
        $ownSlipPdf = $this->request('GET', "/api/v1/dms/documents/{$payslipDocId}/preview", null, [
            'Authorization' => "Bearer {$teacherSubjectToken}",
        ]);
        $this->assertSame(200, $ownSlipPdf->getStatusCode());
        $this->assertStringStartsWith('%PDF-1.4', (string) $ownSlipPdf->getBody());

        $otherTeacherPdf = $this->request('GET', "/api/v1/dms/documents/{$payslipDocId}/preview", null, [
            'Authorization' => "Bearer {$teacherKabirToken}",
        ]);
        $this->assertSame(403, $otherTeacherPdf->getStatusCode());

        $this->assertSame(200, $this->request('DELETE', "/api/v1/salaries/packages/{$pkgId}", null, [
            'Authorization' => "Bearer {$accountsToken}",
        ])->getStatusCode());
    }

    public function testS33SaasSubscriptionsBillUpiPayAndMainAdminPlansClientNotes(): void
    {
        $rawAdminToken = $this->login('admin.dev@aya.example.test', 'AyaDemo!2026')['access_token'];
        $switchRes = $this->request('POST', '/api/v1/context/switch', [
            'school_id' => 1,
            'role' => 'school_admin',
        ], ['Authorization' => "Bearer {$rawAdminToken}"]);
        $this->assertSame(200, $switchRes->getStatusCode(), (string) $switchRes->getBody());
        $schoolAdminToken = (string) ($this->decodeJson($switchRes)['access_token'] ?? $rawAdminToken);

        $mainAdminToken = $this->login('founder.main@aya.example.test', 'AyaDemo!2026')['access_token'];

        // 1. Expanded GET /api/v1/subscription
        $subRes = $this->request('GET', '/api/v1/subscription', null, [
            'Authorization' => "Bearer {$schoolAdminToken}",
        ]);
        $this->assertSame(200, $subRes->getStatusCode(), (string) $subRes->getBody());
        $sub = $this->decodeJson($subRes);
        $this->assertSame('ayaplatform@icici', $sub['platform_upi_id']);
        $this->assertNotEmpty($sub['platform_gstin']);
        $this->assertArrayHasKey('current_plan', $sub);
        $this->assertArrayHasKey('usage_counters', $sub);
        $this->assertGreaterThan(0, (int) $sub['usage_counters']['active_students']);

        // School admin cannot access Main Super-Admin SaaS endpoints
        $this->assertSame(403, $this->request('GET', '/api/v1/admin/subscription-plans', null, [
            'Authorization' => "Bearer {$schoolAdminToken}",
        ])->getStatusCode());

        // 2. Main Super-Admin creates SaaS plan + generates fresh school invoice for School #1
        $createPlanRes = $this->request('POST', '/api/v1/admin/subscription-plans', [
            'plan_title' => 'Aya Enterprise Campus 2027',
            'plan_abb' => 'ENT27',
            'number_of_days' => 365,
            'charge_per_student' => 120,
            'tax_rate' => 18,
            'generate_for_school_id' => 1,
            'student_count' => 50,
            'bill_title' => 'Stage 3 PHPUnit SaaS Renewal Invoice',
        ], ['Authorization' => "Bearer {$mainAdminToken}"]);
        $this->assertSame(201, $createPlanRes->getStatusCode(), (string) $createPlanRes->getBody());
        $createdPlanBody = $this->decodeJson($createPlanRes);
        $newPlanId = (int) $createdPlanBody['plan']['subscription_plan_id'];
        $generatedBillId = (int) $createdPlanBody['generated_bill']['subscription_bill_id'];
        $this->createdSubPlanIds[] = $newPlanId;
        $this->createdSubBillIds[] = $generatedBillId;

        // 3. School Admin fetches UPI intent & pays SaaS bill via 12-digit UTR -> DMS `%PDF-1.4` SaaS Invoice Receipt
        $upiRes = $this->request('POST', "/api/v1/subscription/bills/{$generatedBillId}/upi-intent", null, [
            'Authorization' => "Bearer {$schoolAdminToken}",
        ]);
        $this->assertSame(200, $upiRes->getStatusCode());
        $this->assertStringStartsWith('upi://pay?pa=ayaplatform@icici&pn=', (string) $this->decodeJson($upiRes)['upi_uri']);

        $payBillRes = $this->request('POST', "/api/v1/subscription/bills/{$generatedBillId}/pay", [
            'payment_method' => 'upi_utr',
            'utr_number' => '918273645512',
            'notes' => 'Paid from school trust current account',
        ], ['Authorization' => "Bearer {$schoolAdminToken}"]);
        $this->assertSame(200, $payBillRes->getStatusCode(), (string) $payBillRes->getBody());
        $pendingBill = $this->decodeJson($payBillRes);
        $this->assertSame('pending_verification', $pendingBill['status']);
        $this->assertFalse($pendingBill['bill']['is_paid']);
        $this->assertNull($pendingBill['receipt_document_id']);

        // Main Super-Admin verifies & settles the SaaS bill -> DMS `%PDF-1.4` SaaS Invoice Receipt
        $settleRes = $this->request('POST', "/api/v1/subscription/bills/{$generatedBillId}/pay", [
            'payment_method' => 'manual',
            'notes' => 'UTR 918273645512 reconciled in bank statement',
        ], ['Authorization' => "Bearer {$mainAdminToken}"]);
        $this->assertSame(200, $settleRes->getStatusCode(), (string) $settleRes->getBody());
        $paidBill = $this->decodeJson($settleRes);
        $saasDocId = (int) $paidBill['receipt_document_id'];
        $this->assertGreaterThan(0, $saasDocId);
        $this->assertTrue($paidBill['bill']['is_paid']);
        $this->createdDocIds[] = $saasDocId;

        $saasPdf = $this->request('GET', "/api/v1/dms/documents/{$saasDocId}/preview", null, [
            'Authorization' => "Bearer {$schoolAdminToken}",
        ]);
        $this->assertSame(200, $saasPdf->getStatusCode());
        $this->assertStringStartsWith('%PDF-1.4', (string) $saasPdf->getBody());

        // 4. Main Super-Admin Client Notes CRUD
        $noteCreate = $this->request('POST', '/api/v1/admin/client-notes', [
            'school_id' => 1,
            'title' => 'Q1 2027 Parent App Training Call',
            'description' => 'Schedule onboarding walkthrough with Principal Nair.',
            'reminder_date' => '2027-01-18T10:00:00Z',
            'follow_up_status' => 'open',
        ], ['Authorization' => "Bearer {$mainAdminToken}"]);
        $this->assertSame(201, $noteCreate->getStatusCode(), (string) $noteCreate->getBody());
        $noteId = (int) $this->decodeJson($noteCreate)['client_note']['client_note_id'];

        $notePatch = $this->request('PATCH', "/api/v1/admin/client-notes/{$noteId}", [
            'follow_up_status' => 'completed',
        ], ['Authorization' => "Bearer {$mainAdminToken}"]);
        $this->assertSame(200, $notePatch->getStatusCode());
        $this->assertSame('completed', $this->decodeJson($notePatch)['client_note']['follow_up_status']);

        $this->assertSame(200, $this->request('DELETE', "/api/v1/admin/client-notes/{$noteId}", null, [
            'Authorization' => "Bearer {$mainAdminToken}",
        ])->getStatusCode());
    }

    public function testS34ToS36WorkflowsVacanciesCandidatePortalAndAlumniManagement(): void
    {
        $principalToken = $this->login('principal.nair@aya.example.test', 'AyaDemo!2026')['access_token'];
        $registrarToken = $this->login('staff.registrar@aya.example.test', 'AyaDemo!2026')['access_token'];
        $hrToken = $this->login('staff.hr@aya.example.test', 'AyaDemo!2026')['access_token'];
        $applicantRiyaToken = $this->login('applicant.riya@aya.example.test', 'AyaDemo!2026')['access_token'];

        // S3.4 — Staff Assign & Plan Multi-Step Progress % + Unassigned Staff Roster
        $workloadBefore = $this->request('GET', '/api/v1/workflows/staff-workload', null, [
            'Authorization' => "Bearer {$principalToken}",
        ]);
        $this->assertSame(200, $workloadBefore->getStatusCode());
        $unassignedBefore = $this->decodeJson($workloadBefore)['unassigned_staff'];
        $transportUnassigned = array_values(array_filter(
            $unassignedBefore,
            static fn (array $e): bool => (int) ($e['prime_id'] ?? 0) === 115
        ));
        $this->assertNotEmpty($transportUnassigned);
        $this->assertSame(0, (int) $transportUnassigned[0]['active_tasks']);

        $asgCreate = $this->request('POST', '/api/v1/workflows/assignments', [
            'title' => 'Stage 3 Science Exhibition Setup',
            'description' => 'Prepare auditorium tables and safety signage',
            'priority' => 'high',
            'due_date' => '2027-01-25',
            'assignee_prime_ids' => [112],
            'steps' => ['Arrange 20 display booths', 'Verify fire extinguisher stations'],
        ], ['Authorization' => "Bearer {$principalToken}"]);
        $this->assertSame(201, $asgCreate->getStatusCode(), (string) $asgCreate->getBody());
        $asg = $this->decodeJson($asgCreate)['assignment'];
        $taskId = (int) $asg['task_id'];
        $this->assertSame(0, (int) $asg['progress_percent']);
        $step1Id = (int) $asg['steps'][0]['step_id'];

        $toggleStep = $this->request('PATCH', "/api/v1/workflows/assignments/{$taskId}/steps/{$step1Id}", [
            'is_completed' => true,
        ], ['Authorization' => "Bearer {$registrarToken}"]);
        $this->assertSame(200, $toggleStep->getStatusCode());
        $this->assertSame(50, (int) $this->decodeJson($toggleStep)['progress_percent']);

        $planCreate = $this->request('POST', '/api/v1/workflows/plans', [
            'title' => 'Stage 3 Annual Sports Meet Plan',
            'priority' => 'medium',
            'assignee_prime_ids' => [104, 113],
            'steps' => ['Book municipal athletics track', 'Order house medals'],
        ], ['Authorization' => "Bearer {$principalToken}"]);
        $this->assertSame(201, $planCreate->getStatusCode());
        $plan = $this->decodeJson($planCreate)['plan'];
        $wPlanId = (int) $plan['plan_id'];
        $pStep1Id = (int) $plan['steps'][0]['step_id'];

        $togglePlanStep = $this->request('PATCH', "/api/v1/workflows/plans/{$wPlanId}/steps/{$pStep1Id}", [
            'is_completed' => true,
        ], ['Authorization' => "Bearer {$hrToken}"]);
        $this->assertSame(200, $togglePlanStep->getStatusCode());
        $this->assertSame(50, (int) $this->decodeJson($togglePlanStep)['progress_percent']);

        $this->assertSame(200, $this->request('DELETE', "/api/v1/workflows/assignments/{$taskId}", null, [
            'Authorization' => "Bearer {$principalToken}",
        ])->getStatusCode());
        $this->assertSame(200, $this->request('DELETE', "/api/v1/workflows/plans/{$wPlanId}", null, [
            'Authorization' => "Bearer {$principalToken}",
        ])->getStatusCode());

        // S3.5 — 6-Tab Vacancies + 5-Tab Candidate Application Profile + Shortlist + Message + Review
        $vacCreate = $this->request('POST', '/api/v1/vacancies', [
            'title' => 'Stage 3 Physics Lab Instructor',
            'role_type' => 'teacher',
            'subject_id' => 2,
            'employment_type' => 'full_time',
            'experience_years' => 2,
            'salary_range' => 'INR 40,000 - 52,000 / month',
            'description' => 'Hands-on middle & high school physics lab instructor.',
            'is_open' => true,
        ], ['Authorization' => "Bearer {$hrToken}"]);
        $this->assertSame(201, $vacCreate->getStatusCode(), (string) $vacCreate->getBody());
        $vacId = (int) $this->decodeJson($vacCreate)['vacancy']['vacancy_id'];

        // Guard: attaching someone else's HR payslip (doc #31) as a resume must be rejected with 403
        $idorRes = $this->request('PUT', '/api/v1/applications/profile', [
            'bio' => 'IDOR probe',
            'resume_document_id' => 31,
        ], ['Authorization' => "Bearer {$applicantRiyaToken}"]);
        $this->assertSame(403, $idorRes->getStatusCode(), (string) $idorRes->getBody());

        // Seed a confidential resume owned by applicant Riya (user 132) and clean up in tearDown
        $this->pdo->prepare(
            'INSERT INTO dms_documents
                (school_id, title, category, visibility_scope, owner_entity_type, owner_entity_id,
                 verification_status, created_by_user_id, created_by_prime_id, created_by_role, is_deleted, created_at, updated_at)
             VALUES
                (1, "Candidate Resume - Riya Desai", "resume", "hr_confidential", "application", 132,
                 "not_required", 132, 101, "guest", 0, NOW(6), NOW(6))'
        )->execute();
        $riyaResumeId = (int) $this->pdo->lastInsertId();
        $this->createdDocIds[] = $riyaResumeId;

        $profUpsert = $this->request('PUT', '/api/v1/applications/profile', [
            'bio' => 'Physics & Robotics educator with 3 years stem lab experience.',
            'highest_qualification' => 'M.Sc. Physics',
            'experience_years' => 3,
            'preferred_role_type' => 'teacher',
            'resume_document_id' => $riyaResumeId,
            'subject_ids' => [1, 2],
        ], ['Authorization' => "Bearer {$applicantRiyaToken}"]);
        $this->assertSame(200, $profUpsert->getStatusCode(), (string) $profUpsert->getBody());
        $prof = $this->decodeJson($profUpsert)['profile'];
        $this->assertSame($riyaResumeId, (int) $prof['resume_document_id']);
        $this->assertSame([1, 2], $prof['subject_ids']);

        $applyRes = $this->request('POST', "/api/v1/vacancies/{$vacId}/apply", [
            'cover_note' => 'Excited to lead Aya Demo High School physics lab sessions.',
            'resume_document_id' => $riyaResumeId,
        ], ['Authorization' => "Bearer {$applicantRiyaToken}"]);
        $this->assertSame(201, $applyRes->getStatusCode(), (string) $applyRes->getBody());
        $replyId = (int) $this->decodeJson($applyRes)['reply']['vacancy_reply_id'];

        $shortlistRes = $this->request('POST', "/api/v1/vacancies/replies/{$replyId}/shortlist", [
            'status' => 'shortlisted',
            'interview_date' => '2027-01-22',
            'interview_notes' => 'Strong lab background — schedule demo class.',
        ], ['Authorization' => "Bearer {$hrToken}"]);
        $this->assertSame(200, $shortlistRes->getStatusCode());
        $this->assertSame('shortlisted', $this->decodeJson($shortlistRes)['reply']['status']);

        $msgRes = $this->request('POST', "/api/v1/vacancies/{$vacId}/messages", [
            'message' => 'Please bring your lab lesson plan portfolio on Jan 22.',
            'vacancy_reply_id' => $replyId,
        ], ['Authorization' => "Bearer {$hrToken}"]);
        $this->assertSame(201, $msgRes->getStatusCode());

        $revRes = $this->request('POST', '/api/v1/vacancies/reviews', [
            'vacancy_id' => $vacId,
            'candidate_user_id' => 132,
            'subject_id' => 2,
            'rating' => 5,
            'title' => 'Engaging Optics Demo',
            'description' => 'Clear demonstration of refraction experiments.',
        ], ['Authorization' => "Bearer {$principalToken}"]);
        $this->assertSame(201, $revRes->getStatusCode());
        $revId = (int) $this->decodeJson($revRes)['review']['review_id'];

        // Candidate 5-tab profile reflects applied post status & review
        $candProfGet = $this->request('GET', '/api/v1/applications/profile', null, [
            'Authorization' => "Bearer {$applicantRiyaToken}",
        ]);
        $this->assertSame(200, $candProfGet->getStatusCode());
        $candProf = $this->decodeJson($candProfGet);
        $this->assertNotEmpty($candProf['applied_posts']);
        $this->assertNotEmpty($candProf['reviews']);

        $this->assertSame(200, $this->request('DELETE', "/api/v1/vacancies/{$vacId}", null, [
            'Authorization' => "Bearer {$hrToken}",
        ])->getStatusCode());
        $this->pdo->prepare('DELETE FROM guest_teacher_reviews WHERE guest_teacher_review_id = :id')->execute([':id' => $revId]);

        // S3.6 — Alumni Batches + Ex-Student Application Approval + Directory Search
        $batchRes = $this->request('POST', '/api/v1/alumni/batches', [
            'graduation_year' => 2023,
            'class_name' => 'Class 10 SSC Batch 2023',
            'description' => 'Stage 3 PHPUnit Alumni Cohort',
            'divisions' => [['division_name' => 'Batch 2023 - Division A', 'division_abb' => '23A']],
        ], ['Authorization' => "Bearer {$registrarToken}"]);
        $this->assertSame(201, $batchRes->getStatusCode(), (string) $batchRes->getBody());
        $batchId = (int) $this->decodeJson($batchRes)['batch']['batch_id'];
        $this->createdBatchIds[] = $batchId;

        $guestToken = $this->login('guest.visitor@aya.example.test', 'AyaDemo!2026')['access_token'];
        $alumAppRes = $this->request('POST', '/api/v1/alumni/applications', [
            'school_id' => 1,
            'graduation_year' => 2023,
            'ex_student_class_id' => $batchId,
            'note' => 'Graduated SSC March 2023, Roll No 18.',
            'current_occupation' => 'Aerospace Systems Intern',
        ], ['Authorization' => "Bearer {$guestToken}"]);
        $this->assertSame(201, $alumAppRes->getStatusCode(), (string) $alumAppRes->getBody());
        $alumAppId = (int) $this->decodeJson($alumAppRes)['application']['application_id'];
        $this->createdAlumniAppIds[] = $alumAppId;

        $decideRes = $this->request('POST', "/api/v1/alumni/applications/{$alumAppId}/decide", [
            'decision' => 'approve',
            'higher_education' => 'B.Tech Aerospace Engineering',
        ], ['Authorization' => "Bearer {$registrarToken}"]);
        $this->assertSame(200, $decideRes->getStatusCode(), (string) $decideRes->getBody());
        $exStuId = (int) $this->decodeJson($decideRes)['ex_student_id'];
        $this->assertGreaterThan(0, $exStuId);
        $this->createdExStudentIds[] = $exStuId;

        // Restore guest.visitor user_is='guest' after verifying directory so other tests keep guest status
        $dirRes = $this->request('GET', '/api/v1/alumni/directory?graduation_year=2023&q=Aerospace', null, [
            'Authorization' => "Bearer {$registrarToken}",
        ]);
        $this->assertSame(200, $dirRes->getStatusCode());
        $dirAlumni = $this->decodeJson($dirRes)['alumni'];
        $this->assertNotEmpty($dirAlumni);
        $this->assertSame('Aerospace Systems Intern', $dirAlumni[0]['current_occupation']);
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

        return $this->appNoWebhook->handle($req);
    }

    private function rawWebhookRequest(App $app, string $rawJson, string $signature): ResponseInterface
    {
        $factory = new ServerRequestFactory();
        $req = $factory->createServerRequest('POST', '/api/v1/webhooks/payments')
            ->withHeader('Content-Type', 'application/json')
            ->withHeader('X-Aya-Webhook-Signature', $signature)
            ->withBody((new StreamFactory())->createStream($rawJson));

        return $app->handle($req);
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
