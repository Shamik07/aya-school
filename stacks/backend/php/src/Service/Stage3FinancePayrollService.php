<?php

declare(strict_types=1);

namespace Aya\Service;

use Aya\Config\AppConfig;
use Aya\Exception\ConflictException;
use Aya\Exception\ForbiddenException;
use Aya\Exception\NotFoundException;
use Aya\Exception\ServiceUnavailableException;
use Aya\Exception\UnauthorizedException;
use Aya\Exception\ValidationException;
use Aya\Security\AuthContextService;
use Aya\Security\AuthenticatedSession;
use Aya\Storage\StorageAdapterInterface;
use DateTimeImmutable;
use DateTimeZone;
use PDO;
use Psr\Http\Message\UploadedFileInterface;
use RuntimeException;
use Throwable;

final class Stage3FinancePayrollService
{
    private const VALID_FEE_TYPES = ['school', 'class', 'division', 'plan'];
    private const VALID_COLLECT_METHODS = ['cash', 'upi', 'card', 'bank_transfer', 'cheque'];
    private const VALID_CASHFLOW_TYPES = [
        'vendor_invoice',
        'utilities',
        'tuition_fee',
        'student_fee',
        'payroll',
        'salary',
        'petty_cash',
        'general',
    ];
    private const VALID_SALARY_MODES = ['bank_transfer', 'upi', 'cash', 'cheque'];

    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService,
        private readonly StorageAdapterInterface $storage,
        private readonly AppConfig $config
    ) {
    }

    // =========================================================================
    // S3.1 — SCHOOL UPI & GST SETTINGS + 6-TAB FEES CRUD + UPI/UTR + RECEIPTS
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function getFeeSettings(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();
        $session->requireRole();
        $upiStmt = $this->pdo->prepare(
            'SELECT COALESCE(SUM(amount_paid), 0)
             FROM fee_students
             WHERE school_id = :sid AND is_paid = 1 AND collected_method = "upi" AND (is_deleted = 0 OR is_deleted IS NULL)'
        );
        $upiStmt->execute([':sid' => $schoolId]);
        $upiTotal = (float) $upiStmt->fetchColumn();
        $settings = $this->loadOrDefaultSchoolFinanceSettings($schoolId);
        $settings['direct_upi_collected_inr'] = round($upiTotal, 2);
        $settings['mdr_saved_inr'] = round($upiTotal * 0.02, 2);

        return [
            'school_id' => $schoolId,
            'settings' => $settings,
        ];
    }

    /**
     * Internal read-only helper for zero-login `/p/{token}` checkout page.
     *
     * @return array<string, mixed>
     */
    public function loadSchoolFinanceSettingsPublic(int $schoolId): array
    {
        return $this->loadOrDefaultSchoolFinanceSettings($schoolId);
    }

    /**
     * Settle a student fee from a verified BYO Payment Gateway order (joins outer transaction when manageTransaction=false).
     *
     * @return array<string, mixed>
     */
    public function settleFeeFromGatewayOrder(
        int $schoolId,
        int $feeStudentId,
        float $quotedAmountInr,
        string $provider,
        string $providerPaymentId,
        ?string $utrNumber,
        bool $manageTransaction = false
    ): array {
        [$sysUserId, $sysPrimeId] = $this->resolveSchoolSystemActor($schoolId);
        if ($utrNumber !== null) {
            $this->assertUtrNotDuplicate($utrNumber, $feeStudentId, null);
        }

        return $this->executeIdempotentFeeSettlement(
            schoolId: $schoolId,
            feeStudentId: $feeStudentId,
            method: 'online_gateway',
            overrideAmount: $quotedAmountInr,
            utrNumber: $utrNumber,
            details: 'Gateway ' . strtoupper($provider) . ' (' . $providerPaymentId . ')',
            actorUserId: $sysUserId,
            actorPrimeId: $sysPrimeId,
            actorRole: 'school_admin',
            actorEntityId: null,
            manageTransaction: $manageTransaction,
            trustLockedQuote: true
        );
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateFeeSettings(AuthenticatedSession $session, array $body): array
    {
        $this->requireAccountsOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $current = $this->loadOrDefaultSchoolFinanceSettings($schoolId);

        $upiId = array_key_exists('receiver_upi_id', $body)
            ? (is_string($body['receiver_upi_id']) ? trim($body['receiver_upi_id']) : '')
            : (string) $current['receiver_upi_id'];
        $merchantName = array_key_exists('merchant_name', $body)
            ? (is_string($body['merchant_name']) ? trim($body['merchant_name']) : '')
            : (string) $current['merchant_name'];
        $gstin = array_key_exists('gstin', $body)
            ? (is_string($body['gstin']) && trim($body['gstin']) !== '' ? strtoupper(trim($body['gstin'])) : null)
            : (is_string($current['gstin']) ? $current['gstin'] : null);
        $taxRate = array_key_exists('default_tax_rate', $body)
            ? $this->toNonNegativeFloat($body['default_tax_rate'])
            : (float) $current['default_tax_rate'];
        $taxTitle = array_key_exists('default_tax_title', $body) && is_string($body['default_tax_title']) && trim($body['default_tax_title']) !== ''
            ? trim($body['default_tax_title'])
            : (string) $current['default_tax_title'];
        $graceDays = array_key_exists('late_fee_grace_days', $body)
            ? $this->toNonNegativeInt($body['late_fee_grace_days'])
            : (int) $current['late_fee_grace_days'];
        $flatLateFee = array_key_exists('late_fee_flat_amount', $body)
            ? $this->toNonNegativeFloat($body['late_fee_flat_amount'])
            : (float) $current['late_fee_flat_amount'];
        $lateFeeRules = array_key_exists('late_fee_rules', $body) && is_array($body['late_fee_rules'])
            ? $body['late_fee_rules']
            : (is_array($current['late_fee_rules']) ? $current['late_fee_rules'] : [
                'mode' => 'flat_after_expiry',
                'grace_days' => $graceDays ?? 0,
                'flat_amount' => $flatLateFee ?? 0.0,
                'currency' => 'INR',
            ]);

        $errors = [];
        if ($upiId === '' || strlen($upiId) > 160 || preg_match('/^[A-Za-z0-9._-]+@[A-Za-z0-9.-]+$/', $upiId) !== 1) {
            $errors['receiver_upi_id'] = 'receiver_upi_id must be a valid VPA handle (e.g. schoolname@sbi)';
        }
        if ($merchantName === '' || strlen($merchantName) > 160) {
            $errors['merchant_name'] = 'merchant_name must be 1..160 characters';
        }
        if ($gstin !== null && strlen($gstin) > 32) {
            $errors['gstin'] = 'gstin must be at most 32 characters';
        }
        if ($taxRate === null || $taxRate > 100.0) {
            $errors['default_tax_rate'] = 'default_tax_rate must be between 0 and 100';
        }
        if ($graceDays === null || $graceDays > 365) {
            $errors['late_fee_grace_days'] = 'late_fee_grace_days must be between 0 and 365';
        }
        if ($flatLateFee === null) {
            $errors['late_fee_flat_amount'] = 'late_fee_flat_amount must be >= 0';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var float $taxRate */
        /** @var int $graceDays */
        /** @var float $flatLateFee */
        $stmt = $this->pdo->prepare(
            'INSERT INTO aya_school_finance_settings
                (school_id, receiver_upi_id, merchant_name, gstin, default_tax_rate, default_tax_title,
                 late_fee_grace_days, late_fee_flat_amount, late_fee_rules_json, updated_by_prime_id, created_at, updated_at)
             VALUES
                (:sid, :upi, :mname, :gstin, :trate, :ttitle, :gdays, :lflat, :rules, :pid, NOW(6), NOW(6))
             ON DUPLICATE KEY UPDATE
                receiver_upi_id = VALUES(receiver_upi_id),
                merchant_name = VALUES(merchant_name),
                gstin = VALUES(gstin),
                default_tax_rate = VALUES(default_tax_rate),
                default_tax_title = VALUES(default_tax_title),
                late_fee_grace_days = VALUES(late_fee_grace_days),
                late_fee_flat_amount = VALUES(late_fee_flat_amount),
                late_fee_rules_json = VALUES(late_fee_rules_json),
                updated_by_prime_id = VALUES(updated_by_prime_id),
                updated_at = NOW(6)'
        );
        $stmt->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $stmt->bindValue(':upi', $upiId, PDO::PARAM_STR);
        $stmt->bindValue(':mname', $merchantName, PDO::PARAM_STR);
        $stmt->bindValue(':gstin', $gstin, $gstin === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $stmt->bindValue(':trate', round($taxRate, 2));
        $stmt->bindValue(':ttitle', substr($taxTitle, 0, 100), PDO::PARAM_STR);
        $stmt->bindValue(':gdays', $graceDays, PDO::PARAM_INT);
        $stmt->bindValue(':lflat', round($flatLateFee, 2));
        $stmt->bindValue(':rules', json_encode($lateFeeRules, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR), PDO::PARAM_STR);
        $stmt->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $stmt->execute();

        return [
            'school_id' => $schoolId,
            'settings' => $this->loadOrDefaultSchoolFinanceSettings($schoolId),
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listFeePlans(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();
        $session->requireRole();

        $stmt = $this->pdo->prepare(
            'SELECT p.*, cy.course_year_title, sc.class_name
             FROM prime_school_fee_plans p
             LEFT JOIN course_year cy ON cy.course_year_id = p.course_year_id
             LEFT JOIN school_class sc ON sc.school_class_id = p.school_class_id
             WHERE p.school_id = :sid AND (p.is_deleted = 0 OR p.is_deleted IS NULL)
             ORDER BY p.prime_school_fee_plan_id DESC'
        );
        $stmt->execute([':sid' => $schoolId]);

        $plans = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $plans[] = $this->mapFeePlanRow($r);
        }

        return [
            'school_id' => $schoolId,
            'fee_plans' => $plans,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createFeePlan(AuthenticatedSession $session, array $body): array
    {
        $role = $this->requireAccountsOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $title = is_string($body['plan_title'] ?? ($body['title'] ?? null))
            ? trim((string) ($body['plan_title'] ?? $body['title']))
            : '';
        $desc = is_string($body['plan_description'] ?? ($body['description'] ?? null))
            ? trim((string) ($body['plan_description'] ?? $body['description']))
            : '';
        $preTax = $this->toNonNegativeFloat($body['total_pre_tax_cost'] ?? ($body['base_amount'] ?? null));
        $taxRate = array_key_exists('tax_rate', $body)
            ? $this->toNonNegativeFloat($body['tax_rate'])
            : 0.0;
        $taxTitle = is_string($body['tax_title'] ?? null) && trim($body['tax_title']) !== ''
            ? trim($body['tax_title'])
            : ($taxRate !== null && $taxRate > 0 ? 'GST' : 'Education Exempt');
        $hasInstallments = !empty($body['has_installments']);
        $numInstallments = array_key_exists('number_of_installments', $body)
            ? $this->toPositiveInt($body['number_of_installments'])
            : ($hasInstallments ? 2 : 1);
        $daysBetween = array_key_exists('number_of_days_between_installments', $body)
            ? $this->toNonNegativeInt($body['number_of_days_between_installments'])
            : ($hasInstallments ? 90 : 0);
        $lateFeeAmt = array_key_exists('late_fee_amount', $body)
            ? $this->toNonNegativeFloat($body['late_fee_amount'])
            : 0.0;
        $isPublic = array_key_exists('is_public', $body) ? (!empty($body['is_public']) ? 1 : 0) : 1;
        $courseYearId = $this->toPositiveInt($body['course_year_id'] ?? null);
        $schoolClassId = $this->toPositiveInt($body['school_class_id'] ?? null);

        $errors = [];
        if ($title === '' || strlen($title) > 150) {
            $errors['plan_title'] = 'plan_title must be 1..150 characters';
        }
        if ($preTax === null || $preTax <= 0.0) {
            $errors['total_pre_tax_cost'] = 'total_pre_tax_cost must be greater than 0';
        }
        if ($taxRate === null || $taxRate > 100.0) {
            $errors['tax_rate'] = 'tax_rate must be between 0 and 100';
        }
        if ($numInstallments === null || $numInstallments < 1 || $numInstallments > 24) {
            $errors['number_of_installments'] = 'number_of_installments must be between 1 and 24';
        }
        if ($daysBetween === null || $daysBetween > 365) {
            $errors['number_of_days_between_installments'] = 'number_of_days_between_installments must be between 0 and 365';
        }
        if ($lateFeeAmt === null) {
            $errors['late_fee_amount'] = 'late_fee_amount must be >= 0';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var float $preTax */
        /** @var float $taxRate */
        /** @var int $numInstallments */
        /** @var int $daysBetween */
        /** @var float $lateFeeAmt */
        $taxCost = round($preTax * ($taxRate / 100.0), 2);
        $postTax = round($preTax + $taxCost, 2);
        $primeSchoolFeeId = $this->resolveOrCreatePrimeSchoolFeeId($schoolId, $courseYearId);

        $ins = $this->pdo->prepare(
            'INSERT INTO prime_school_fee_plans
                (school_id, prime_school_fee_id, course_year_id, school_class_id, is_public,
                 plan_title, plan_description, has_installments, number_of_installments, number_of_days_between_installments,
                 total_pre_tax_cost, tax_rate, tax_title, tax_cost, total_post_tax, late_fee_amount,
                 is_deleted, date_created, date_modified,
                 created_by_user_prime_id, created_by_user_account_id, created_by_user_account_type)
             VALUES
                (:sid, :psfid, :cyid, :scid, :pub, :title, :desc, :has_inst, :n_inst, :days_inst,
                 :pre, :trate, :ttitle, :tcost, :post, :late,
                 0, NOW(6), NOW(6), :pid, :aid, :role)'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':psfid', $primeSchoolFeeId, PDO::PARAM_INT);
        $ins->bindValue(':cyid', $courseYearId, $courseYearId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':scid', $schoolClassId, $schoolClassId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':pub', $isPublic, PDO::PARAM_INT);
        $ins->bindValue(':title', $title, PDO::PARAM_STR);
        $ins->bindValue(':desc', substr($desc, 0, 500), PDO::PARAM_STR);
        $ins->bindValue(':has_inst', $hasInstallments ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':n_inst', $numInstallments, PDO::PARAM_INT);
        $ins->bindValue(':days_inst', $daysBetween, PDO::PARAM_INT);
        $ins->bindValue(':pre', round($preTax, 2));
        $ins->bindValue(':trate', round($taxRate, 2));
        $ins->bindValue(':ttitle', substr($taxTitle, 0, 50), PDO::PARAM_STR);
        $ins->bindValue(':tcost', $taxCost);
        $ins->bindValue(':post', $postTax);
        $ins->bindValue(':late', round($lateFeeAmt, 2));
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':role', $role, PDO::PARAM_STR);
        $ins->execute();

        $planId = (int) $this->pdo->lastInsertId();
        return ['fee_plan' => $this->mapFeePlanRow($this->fetchFeePlanOrFail($planId, $schoolId))];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateFeePlan(AuthenticatedSession $session, int $planId, array $body): array
    {
        $this->requireAccountsOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $existing = $this->fetchFeePlanOrFail($planId, $schoolId);

        $title = array_key_exists('plan_title', $body) || array_key_exists('title', $body)
            ? trim((string) ($body['plan_title'] ?? $body['title'] ?? ''))
            : (string) $existing['plan_title'];
        if ($title === '' || strlen($title) > 150) {
            throw new ValidationException(['plan_title' => 'plan_title must be 1..150 characters']);
        }
        $desc = array_key_exists('plan_description', $body) || array_key_exists('description', $body)
            ? trim((string) ($body['plan_description'] ?? $body['description'] ?? ''))
            : (string) ($existing['plan_description'] ?? '');
        $preTax = array_key_exists('total_pre_tax_cost', $body)
            ? $this->toNonNegativeFloat($body['total_pre_tax_cost'])
            : (float) $existing['total_pre_tax_cost'];
        if ($preTax === null || $preTax <= 0.0) {
            throw new ValidationException(['total_pre_tax_cost' => 'total_pre_tax_cost must be greater than 0']);
        }
        $taxRate = array_key_exists('tax_rate', $body)
            ? $this->toNonNegativeFloat($body['tax_rate'])
            : (float) ($existing['tax_rate'] ?? 0.0);
        if ($taxRate === null || $taxRate > 100.0) {
            throw new ValidationException(['tax_rate' => 'tax_rate must be between 0 and 100']);
        }
        $lateFeeAmt = array_key_exists('late_fee_amount', $body)
            ? $this->toNonNegativeFloat($body['late_fee_amount'])
            : (float) ($existing['late_fee_amount'] ?? 0.0);
        if ($lateFeeAmt === null) {
            throw new ValidationException(['late_fee_amount' => 'late_fee_amount must be >= 0']);
        }
        $numInst = array_key_exists('number_of_installments', $body)
            ? $this->toPositiveInt($body['number_of_installments'])
            : (int) ($existing['number_of_installments'] ?? 1);
        if ($numInst === null || $numInst < 1 || $numInst > 24) {
            throw new ValidationException(['number_of_installments' => 'number_of_installments must be between 1 and 24']);
        }
        $hasInst = array_key_exists('has_installments', $body)
            ? (!empty($body['has_installments']) ? 1 : 0)
            : (int) ($existing['has_installments'] ?? 0);

        $taxCost = round($preTax * ($taxRate / 100.0), 2);
        $postTax = round($preTax + $taxCost, 2);

        $this->pdo->prepare(
            'UPDATE prime_school_fee_plans
             SET plan_title = :title,
                 plan_description = :desc,
                 has_installments = :has_inst,
                 number_of_installments = :n_inst,
                 total_pre_tax_cost = :pre,
                 tax_rate = :trate,
                 tax_cost = :tcost,
                 total_post_tax = :post,
                 late_fee_amount = :late,
                 date_modified = NOW(6)
             WHERE prime_school_fee_plan_id = :id AND school_id = :sid'
        )->execute([
            ':title' => $title,
            ':desc' => substr($desc, 0, 500),
            ':has_inst' => $hasInst,
            ':n_inst' => $numInst,
            ':pre' => round($preTax, 2),
            ':trate' => round($taxRate, 2),
            ':tcost' => $taxCost,
            ':post' => $postTax,
            ':late' => round($lateFeeAmt, 2),
            ':id' => $planId,
            ':sid' => $schoolId,
        ]);

        return ['fee_plan' => $this->mapFeePlanRow($this->fetchFeePlanOrFail($planId, $schoolId))];
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteFeePlan(AuthenticatedSession $session, int $planId): array
    {
        $this->requireAccountsOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $this->fetchFeePlanOrFail($planId, $schoolId);

        $this->pdo->prepare(
            'UPDATE prime_school_fee_plans SET is_deleted = 1, date_modified = NOW(6)
             WHERE prime_school_fee_plan_id = :id AND school_id = :sid'
        )->execute([':id' => $planId, ':sid' => $schoolId]);

        return ['deleted' => true, 'fee_plan_id' => $planId];
    }

    /**
     * @return array<string, mixed>
     */
    public function listFees(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();
        $session->requireRole();

        $stmt = $this->pdo->prepare(
            'SELECT fee_id, school_id, fee_plan_id, course_year_id, school_class_id, school_div_id,
                    COALESCE(fee_type, "school") AS fee_type,
                    COALESCE(title, "") AS title, COALESCE(description, "") AS description,
                    line_items_json,
                    COALESCE(has_late_fee, 0) AS has_late_fee, COALESCE(late_fee, 0) AS late_fee,
                    COALESCE(total_pre_tax, 0) AS total_pre_tax, COALESCE(tax_rate, 0) AS tax_rate,
                    COALESCE(tax_title, "Education Exempt") AS tax_title,
                    COALESCE(tax_amount, 0) AS tax_amount, COALESCE(total_post_tax, 0) AS total_post_tax,
                    COALESCE(is_live, 0) AS is_live, COALESCE(is_over_due, 0) AS is_over_due,
                    COALESCE(is_compulsory, 1) AS is_compulsory, date_expiry
             FROM fees
             WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY fee_id DESC'
        );
        $stmt->execute([':school_id' => $schoolId]);

        $fees = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $fees[] = $this->mapFeeRow($r);
        }

        return [
            'school_id' => $schoolId,
            'settings' => $this->loadOrDefaultSchoolFinanceSettings($schoolId),
            'fees' => $fees,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createFee(AuthenticatedSession $session, array $body): array
    {
        $role = $this->requireAccountsOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';
        $feeType = is_string($body['fee_type'] ?? null) ? strtolower(trim($body['fee_type'])) : 'school';
        $feePlanId = $this->toPositiveInt($body['fee_plan_id'] ?? null);
        $courseYearId = $this->toPositiveInt($body['course_year_id'] ?? null);
        $schoolClassId = $this->toPositiveInt($body['school_class_id'] ?? null);
        $schoolDivId = $this->toPositiveInt($body['school_div_id'] ?? null);

        [$lineItems, $itemsSum] = $this->normalizeFeeLineItems($body['line_items'] ?? null);
        $preTax = array_key_exists('total_pre_tax', $body)
            ? $this->toNonNegativeFloat($body['total_pre_tax'])
            : ($itemsSum > 0.0 ? $itemsSum : null);

        $settings = $this->loadOrDefaultSchoolFinanceSettings($schoolId);
        $taxRate = array_key_exists('tax_rate', $body)
            ? ($this->toNonNegativeFloat($body['tax_rate']) ?? 0.0)
            : (float) $settings['default_tax_rate'];
        $taxTitle = is_string($body['tax_title'] ?? null) && trim($body['tax_title']) !== ''
            ? trim($body['tax_title'])
            : (string) $settings['default_tax_title'];
        $hasLateFee = array_key_exists('has_late_fee', $body) ? !empty($body['has_late_fee']) : ((float) ($body['late_fee'] ?? 0) > 0);
        $lateFee = $hasLateFee ? ($this->toNonNegativeFloat($body['late_fee'] ?? $settings['late_fee_flat_amount']) ?? 0.0) : 0.0;
        $isCompulsory = array_key_exists('is_compulsory', $body) ? !empty($body['is_compulsory']) : true;
        $isLive = array_key_exists('is_live', $body) ? !empty($body['is_live']) : true;
        $isOverDue = !empty($body['is_over_due']);
        $expiryDt = $this->parseDateTime($body['date_expiry'] ?? null)
            ?? new DateTimeImmutable('+30 days', new DateTimeZone('UTC'));

        $errors = [];
        if ($title === '' || strlen($title) > 150) {
            $errors['title'] = 'title must be 1..150 characters';
        }
        if (!in_array($feeType, self::VALID_FEE_TYPES, true)) {
            $errors['fee_type'] = 'fee_type must be school, class, division, or plan';
        }
        if ($preTax === null || $preTax <= 0.0) {
            $errors['total_pre_tax'] = 'total_pre_tax (or positive line_items) must be greater than 0';
        }
        if ($taxRate > 100.0) {
            $errors['tax_rate'] = 'tax_rate cannot exceed 100';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        if ($schoolDivId !== null) {
            $div = $this->authService->assertDivisionInSchool($schoolDivId, $schoolId);
            $schoolClassId ??= (int) $div['school_class_id'];
        }

        /** @var float $preTax */
        $taxAmount = round($preTax * ($taxRate / 100.0), 2);
        $postTax = round($preTax + $taxAmount, 2);

        if ($lineItems === []) {
            $lineItems = [['title' => $title, 'amount' => round($preTax, 2)]];
        }

        $this->pdo->beginTransaction();
        try {
            $ins = $this->pdo->prepare(
                'INSERT INTO fees
                    (school_id, fee_plan_id, course_year_id, school_class_id, school_div_id,
                     fee_type, title, description, line_items_json,
                     has_late_fee, late_fee, total_pre_tax, tax_rate, tax_title, tax_amount, total_post_tax,
                     is_live, is_over_due, is_deleted, is_closed, is_compulsory,
                     date_expiry, date_live, date_created, date_modified,
                     created_by_user_prime_id, created_by_user_account_id, created_by_user_account_type)
                 VALUES
                    (:sid, :fpid, :cyid, :scid, :sdid,
                     :ftype, :title, :desc, :items,
                     :has_late, :late, :pre, :trate, :ttitle, :tamt, :post,
                     :live, :overdue, 0, 0, :comp,
                     :exp, NOW(6), NOW(6), NOW(6),
                     :pid, :aid, :role)'
            );
            $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $ins->bindValue(':fpid', $feePlanId, $feePlanId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':cyid', $courseYearId, $courseYearId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':scid', $schoolClassId, $schoolClassId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':sdid', $schoolDivId, $schoolDivId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':ftype', $feeType, PDO::PARAM_STR);
            $ins->bindValue(':title', $title, PDO::PARAM_STR);
            $ins->bindValue(':desc', substr($description, 0, 500), PDO::PARAM_STR);
            $ins->bindValue(':items', json_encode($lineItems, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR), PDO::PARAM_STR);
            $ins->bindValue(':has_late', $hasLateFee ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':late', round($lateFee, 2));
            $ins->bindValue(':pre', round($preTax, 2));
            $ins->bindValue(':trate', round($taxRate, 2));
            $ins->bindValue(':ttitle', substr($taxTitle, 0, 150), PDO::PARAM_STR);
            $ins->bindValue(':tamt', $taxAmount);
            $ins->bindValue(':post', $postTax);
            $ins->bindValue(':live', $isLive ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':overdue', $isOverDue ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':comp', $isCompulsory ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':exp', $expiryDt->format('Y-m-d H:i:s.u'), PDO::PARAM_STR);
            $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $ins->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':role', $role, PDO::PARAM_STR);
            $ins->execute();

            $feeId = (int) $this->pdo->lastInsertId();

            if ($feeType === 'division' && $schoolDivId !== null) {
                $this->pdo->prepare('INSERT INTO fee_division (fee_id, school_div_id) VALUES (:fid, :did)')
                    ->execute([':fid' => $feeId, ':did' => $schoolDivId]);
            } elseif ($feeType === 'class' && $schoolClassId !== null) {
                $this->pdo->prepare('INSERT INTO fee_class (fee_id, school_class_id) VALUES (:fid, :cid)')
                    ->execute([':fid' => $feeId, ':cid' => $schoolClassId]);
            } else {
                $this->pdo->prepare('INSERT INTO fee_school (fee_id, school_id) VALUES (:fid, :sid)')
                    ->execute([':fid' => $feeId, ':sid' => $schoolId]);
            }

            $assignToStudents = !empty($body['assign_to_students']) || (isset($body['student_ids']) && is_array($body['student_ids']));
            $assignedCount = 0;
            if ($assignToStudents) {
                $targetStudentIds = [];
                if (isset($body['student_ids']) && is_array($body['student_ids'])) {
                    foreach ($body['student_ids'] as $rawSid) {
                        $sidInt = $this->toPositiveInt($rawSid);
                        if ($sidInt !== null) {
                            $this->authService->assertStudentInSchool($sidInt, $schoolId);
                            $targetStudentIds[] = $sidInt;
                        }
                    }
                } else {
                    $stuSql = 'SELECT student_id FROM prime_students WHERE school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)';
                    $stuParams = [':sid' => $schoolId];
                    if ($schoolDivId !== null) {
                        $stuSql .= ' AND school_div_id = :did';
                        $stuParams[':did'] = $schoolDivId;
                    } elseif ($schoolClassId !== null) {
                        $stuSql .= ' AND school_class_id = :cid';
                        $stuParams[':cid'] = $schoolClassId;
                    }
                    $stuStmt = $this->pdo->prepare($stuSql);
                    $stuStmt->execute($stuParams);
                    $targetStudentIds = array_map('intval', $stuStmt->fetchAll(PDO::FETCH_COLUMN));
                }

                $insFs = $this->pdo->prepare(
                    'INSERT INTO fee_students
                        (fee_id, school_id, student_id, is_deleted, is_paid, payment_status, amount_paid, late_fee_applied, date_created, date_modified)
                     VALUES
                        (:fid, :sid, :stuid, 0, 0, "pending", 0.00, 0, NOW(6), NOW(6))'
                );
                foreach (array_values(array_unique($targetStudentIds)) as $stuid) {
                    $insFs->execute([':fid' => $feeId, ':sid' => $schoolId, ':stuid' => $stuid]);
                    $assignedCount++;
                }
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'fee' => $this->mapFeeRow($this->fetchFeeOrFail($feeId, $schoolId)),
            'assigned_student_count' => $assignedCount,
            'assigned_students_count' => $assignedCount,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateFee(AuthenticatedSession $session, int $feeId, array $body): array
    {
        $this->requireAccountsOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $existing = $this->fetchFeeOrFail($feeId, $schoolId);

        $title = array_key_exists('title', $body) && is_string($body['title']) ? trim($body['title']) : (string) $existing['title'];
        if ($title === '' || strlen($title) > 150) {
            throw new ValidationException(['title' => 'title must be 1..150 characters']);
        }
        $desc = array_key_exists('description', $body) && is_string($body['description'])
            ? trim($body['description'])
            : (string) ($existing['description'] ?? '');

        $lineItemsJson = $existing['line_items_json'] ?? null;
        $preTax = (float) ($existing['total_pre_tax'] ?? 0);
        if (array_key_exists('line_items', $body)) {
            [$items, $itemsSum] = $this->normalizeFeeLineItems($body['line_items']);
            $lineItemsJson = json_encode($items, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR);
            if (!array_key_exists('total_pre_tax', $body) && $itemsSum > 0.0) {
                $preTax = $itemsSum;
            }
        }
        if (array_key_exists('total_pre_tax', $body)) {
            $parsedPre = $this->toNonNegativeFloat($body['total_pre_tax']);
            if ($parsedPre === null || $parsedPre <= 0.0) {
                throw new ValidationException(['total_pre_tax' => 'total_pre_tax must be greater than 0']);
            }
            $preTax = $parsedPre;
        }
        $taxRate = array_key_exists('tax_rate', $body)
            ? ($this->toNonNegativeFloat($body['tax_rate']) ?? 0.0)
            : (float) ($existing['tax_rate'] ?? 0.0);
        $hasLate = array_key_exists('has_late_fee', $body)
            ? (!empty($body['has_late_fee']) ? 1 : 0)
            : (int) ($existing['has_late_fee'] ?? 0);
        $lateFee = array_key_exists('late_fee', $body)
            ? ($this->toNonNegativeFloat($body['late_fee']) ?? 0.0)
            : (float) ($existing['late_fee'] ?? 0.0);
        $isLive = array_key_exists('is_live', $body)
            ? (!empty($body['is_live']) ? 1 : 0)
            : (int) ($existing['is_live'] ?? 1);
        $isOverDue = array_key_exists('is_over_due', $body)
            ? (!empty($body['is_over_due']) ? 1 : 0)
            : (int) ($existing['is_over_due'] ?? 0);
        $expirySql = is_string($existing['date_expiry'] ?? null) ? $existing['date_expiry'] : null;
        if (array_key_exists('date_expiry', $body)) {
            $dt = $this->parseDateTime($body['date_expiry']);
            if ($dt !== null) {
                $expirySql = $dt->format('Y-m-d H:i:s.u');
            }
        }

        $taxAmt = round($preTax * ($taxRate / 100.0), 2);
        $postTax = round($preTax + $taxAmt, 2);

        $upd = $this->pdo->prepare(
            'UPDATE fees
             SET title = :title,
                 description = :desc,
                 line_items_json = :items,
                 has_late_fee = :has_late,
                 late_fee = :late,
                 total_pre_tax = :pre,
                 tax_rate = :trate,
                 tax_amount = :tamt,
                 total_post_tax = :post,
                 is_live = :live,
                 is_over_due = :overdue,
                 date_expiry = :exp,
                 date_modified = NOW(6)
             WHERE fee_id = :id AND school_id = :sid'
        );
        $upd->bindValue(':title', $title, PDO::PARAM_STR);
        $upd->bindValue(':desc', substr($desc, 0, 500), PDO::PARAM_STR);
        $upd->bindValue(':items', is_string($lineItemsJson) ? $lineItemsJson : null, is_string($lineItemsJson) ? PDO::PARAM_STR : PDO::PARAM_NULL);
        $upd->bindValue(':has_late', $hasLate, PDO::PARAM_INT);
        $upd->bindValue(':late', round($lateFee, 2));
        $upd->bindValue(':pre', round($preTax, 2));
        $upd->bindValue(':trate', round($taxRate, 2));
        $upd->bindValue(':tamt', $taxAmt);
        $upd->bindValue(':post', $postTax);
        $upd->bindValue(':live', $isLive, PDO::PARAM_INT);
        $upd->bindValue(':overdue', $isOverDue, PDO::PARAM_INT);
        $upd->bindValue(':exp', $expirySql, $expirySql === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $upd->bindValue(':id', $feeId, PDO::PARAM_INT);
        $upd->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $upd->execute();

        return ['fee' => $this->mapFeeRow($this->fetchFeeOrFail($feeId, $schoolId))];
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteFee(AuthenticatedSession $session, int $feeId): array
    {
        $this->requireAccountsOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $this->fetchFeeOrFail($feeId, $schoolId);

        $this->pdo->prepare('UPDATE fees SET is_deleted = 1, date_modified = NOW(6) WHERE fee_id = :id AND school_id = :sid')
            ->execute([':id' => $feeId, ':sid' => $schoolId]);

        return ['deleted' => true, 'fee_id' => $feeId];
    }

    /**
     * @return array<string, mixed>
     */
    public function listStudentFees(AuthenticatedSession $session, ?int $studentId, ?string $statusFilter = null): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $normStatus = $statusFilter !== null && trim($statusFilter) !== '' ? strtolower(trim($statusFilter)) : null;
        if ($normStatus !== null && !in_array($normStatus, ['pending', 'pending_verification', 'paid', 'rejected'], true)) {
            throw new ValidationException(['status' => 'status must be pending, pending_verification, paid, or rejected']);
        }

        $filterStudentId = $this->resolveScopedStudentId($role, $primeId, $schoolId, $session->activeStudentId, $studentId, $session->activeSubRole);

        $sql = 'SELECT fs.*,
                       COALESCE(f.title, "") AS fee_title,
                       COALESCE(f.total_pre_tax, f.total_post_tax, 0) AS base_amount,
                       COALESCE(f.tax_rate, 0) AS tax_rate,
                       COALESCE(f.tax_amount, 0) AS tax_amount,
                       COALESCE(f.total_post_tax, 0) AS total_due,
                       COALESCE(f.has_late_fee, 0) AS has_late_fee,
                       COALESCE(f.late_fee, 0) AS fee_late_fee,
                       COALESCE(f.is_over_due, 0) AS fee_is_over_due,
                       f.date_expiry,
                       ps.roll_number,
                       TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
                FROM fee_students fs
                INNER JOIN fees f ON f.fee_id = fs.fee_id
                INNER JOIN prime_students ps ON ps.student_id = fs.student_id
                WHERE fs.school_id = :school_id
                  AND (fs.is_deleted = 0 OR fs.is_deleted IS NULL)
                  AND (f.is_deleted = 0 OR f.is_deleted IS NULL)';
        $params = [':school_id' => $schoolId];
        if ($filterStudentId !== null) {
            $sql .= ' AND fs.student_id = :student_id';
            $params[':student_id'] = $filterStudentId;
        }
        $sql .= ' ORDER BY fs.fee_student_id ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $items = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $mapped = $this->mapFeeStudentRow($r);
            if ($normStatus !== null && $mapped['payment_status'] !== $normStatus) {
                continue;
            }
            $items[] = $mapped;
        }

        return [
            'school_id' => $schoolId,
            'fee_students' => $items,
        ];
    }

    /**
     * Direct School UPI Payment Intent (`POST /api/v1/fees/students/{fee_student_id}/upi-intent`).
     *
     * @return array<string, mixed>
     */
    public function createFeeUpiIntent(AuthenticatedSession $session, int $feeStudentId): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $row = $this->fetchFeeStudentFullOrFail($feeStudentId, $schoolId);
        $this->assertCanPayOrViewFeeStudent($role, $primeId, $schoolId, (int) $row['student_id'], $session->activeSubRole, forWrite: true);

        $breakdown = $this->computeFeeStudentPayable($row);
        $settings = $this->loadOrDefaultSchoolFinanceSettings($schoolId);

        $existingRef = is_string($row['upi_txn_ref'] ?? null) && trim($row['upi_txn_ref']) !== ''
            ? trim($row['upi_txn_ref'])
            : sprintf('AYA-FEE-%d-%d-%s', $schoolId, $feeStudentId, strtoupper(bin2hex(random_bytes(3))));

        $this->pdo->prepare('UPDATE fee_students SET upi_txn_ref = :tref, date_modified = NOW(6) WHERE fee_student_id = :id AND school_id = :sid')
            ->execute([':tref' => $existingRef, ':id' => $feeStudentId, ':sid' => $schoolId]);

        $receiverUpi = (string) $settings['receiver_upi_id'];
        $merchantName = (string) $settings['merchant_name'];
        $note = substr(trim((string) $row['fee_title']) . ' - ' . trim((string) $row['student_name']) . " (#{$feeStudentId})", 0, 80);
        $amountFormatted = number_format($breakdown['total_payable'], 2, '.', '');

        $upiUri = sprintf(
            'upi://pay?pa=%s&pn=%s&am=%s&cu=INR&tn=%s&tr=%s',
            $receiverUpi,
            rawurlencode($merchantName),
            $amountFormatted,
            rawurlencode($note),
            rawurlencode($existingRef)
        );

        return [
            'fee_student_id' => $feeStudentId,
            'fee_id' => (int) $row['fee_id'],
            'student_id' => (int) $row['student_id'],
            'student_name' => trim((string) ($row['student_name'] ?? '')),
            'fee_title' => (string) $row['fee_title'],
            'receiver_upi_id' => $receiverUpi,
            'merchant_name' => $merchantName,
            'gstin' => $settings['gstin'],
            'currency' => 'INR',
            'base_amount' => $breakdown['base_amount'],
            'tax_rate' => $breakdown['tax_rate'],
            'tax_amount' => $breakdown['tax_amount'],
            'late_fee_applied' => $breakdown['late_fee_applied'],
            'late_fee_amount' => $breakdown['late_fee_amount'],
            'total_payable' => $breakdown['total_payable'],
            'txn_ref' => $existingRef,
            'transaction_note' => $note,
            'upi_uri' => $upiUri,
        ];
    }

    /**
     * Student/Guardian 12-Digit UTR Submission (`POST /api/v1/fees/students/{fee_student_id}/submit-utr`).
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function submitFeeUtr(AuthenticatedSession $session, int $feeStudentId, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $utr = is_string($body['utr_number'] ?? null) ? trim($body['utr_number']) : '';
        if (preg_match('/^\d{12}$/', $utr) !== 1) {
            throw new ValidationException(['utr_number' => 'utr_number must be an exact 12-digit numeric NPCI UTR']);
        }

        $row = $this->fetchFeeStudentFullOrFail($feeStudentId, $schoolId);
        $this->assertCanPayOrViewFeeStudent($role, $primeId, $schoolId, (int) $row['student_id'], $session->activeSubRole, forWrite: true);

        // Idempotent replay check on the same fee_student_id + same UTR
        $currentStatus = $this->effectiveFeePaymentStatus($row);
        if (
            is_string($row['utr_number'] ?? null)
            && $row['utr_number'] === $utr
            && in_array($currentStatus, ['pending_verification', 'paid'], true)
        ) {
            return [
                'idempotent_replay' => true,
                'fee_student' => $this->mapFeeStudentRow($row),
            ];
        }

        if ((int) ($row['is_paid'] ?? 0) === 1) {
            throw new ConflictException('fee_already_paid', 'This fee bill has already been reconciled as paid');
        }

        $this->assertUtrNotDuplicate($utr, $feeStudentId, null);

        $this->pdo->prepare(
            'UPDATE fee_students
             SET payment_status = "pending_verification",
                 collected_method = "upi",
                 utr_number = :utr,
                 utr_submitted_at = NOW(6),
                 submitted_by_prime_id = :pid,
                 collected_method_details = :details,
                 date_modified = NOW(6)
             WHERE fee_student_id = :id AND school_id = :sid'
        )->execute([
            ':utr' => $utr,
            ':pid' => $primeId,
            ':details' => "UPI UTR {$utr} submitted for verification",
            ':id' => $feeStudentId,
            ':sid' => $schoolId,
        ]);

        $updated = $this->fetchFeeStudentFullOrFail($feeStudentId, $schoolId);
        return [
            'idempotent_replay' => false,
            'fee_student' => $this->mapFeeStudentRow($updated),
        ];
    }

    /**
     * Counter Collection (`POST /api/v1/fees/collect`) — idempotent + auto-archived `%PDF-1.4` DMS Fee Receipt!
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function collectFee(AuthenticatedSession $session, array $body): array
    {
        $role = $this->requireAccountsOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $feeStudentId = $this->toPositiveInt($body['fee_student_id'] ?? null);
        $method = is_string($body['collected_method'] ?? null) ? strtolower(trim($body['collected_method'])) : '';
        $amountRaw = $body['amount_paid'] ?? null;
        $amount = is_int($amountRaw) || is_float($amountRaw) || (is_string($amountRaw) && is_numeric($amountRaw))
            ? (float) $amountRaw
            : 0.0;
        $details = is_string($body['details'] ?? null) && trim($body['details']) !== '' ? trim($body['details']) : null;
        $utrNumber = is_string($body['utr_number'] ?? null) && trim($body['utr_number']) !== '' ? trim($body['utr_number']) : null;

        $errors = [];
        if ($feeStudentId === null) {
            $errors['fee_student_id'] = 'fee_student_id must be a positive integer';
        }
        if (!in_array($method, self::VALID_COLLECT_METHODS, true)) {
            $errors['collected_method'] = 'collected_method must be cash, upi, card, bank_transfer, or cheque';
        }
        if ($amount <= 0.0) {
            $errors['amount_paid'] = 'amount_paid must be greater than 0';
        }
        if ($utrNumber !== null && preg_match('/^\d{12}$/', $utrNumber) !== 1) {
            $errors['utr_number'] = 'utr_number must be an exact 12-digit numeric NPCI UTR';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $feeStudentId */
        if ($utrNumber !== null) {
            $this->assertUtrNotDuplicate($utrNumber, $feeStudentId, null);
        }

        return $this->executeIdempotentFeeSettlement(
            schoolId: $schoolId,
            feeStudentId: $feeStudentId,
            method: $method,
            overrideAmount: $amount,
            utrNumber: $utrNumber,
            details: $details,
            actorUserId: $session->userId,
            actorPrimeId: $primeId,
            actorRole: $role,
            actorEntityId: $actorEntityId
        );
    }

    /**
     * 1-Click Admin/Accounts UTR Reconciliation (`POST /api/v1/fees/students/{fee_student_id}/reconcile`).
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function reconcileFeeUtr(AuthenticatedSession $session, int $feeStudentId, array $body): array
    {
        $role = $this->requireAccountsOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $decision = is_string($body['decision'] ?? null) ? strtolower(trim($body['decision'])) : '';
        $note = is_string($body['note'] ?? ($body['reason'] ?? null)) && trim((string) ($body['note'] ?? $body['reason'])) !== ''
            ? trim((string) ($body['note'] ?? $body['reason']))
            : null;

        if (!in_array($decision, ['approve', 'reject'], true)) {
            throw new ValidationException(['decision' => 'decision must be approve or reject']);
        }

        $row = $this->fetchFeeStudentFullOrFail($feeStudentId, $schoolId);

        if ($decision === 'reject') {
            if ((int) ($row['is_paid'] ?? 0) === 1) {
                throw new ConflictException('fee_already_paid', 'Cannot reject an already reconciled paid fee record');
            }
            $prevUtr = is_string($row['utr_number'] ?? null) ? $row['utr_number'] : '';
            $rejNote = $note ?? ($prevUtr !== '' ? "Rejected UTR {$prevUtr}" : 'UTR rejected during verification');
            if ($prevUtr !== '' && !str_contains($rejNote, $prevUtr)) {
                $rejNote .= " (UTR: {$prevUtr})";
            }

            $this->pdo->prepare(
                'UPDATE fee_students
                 SET is_paid = 0,
                     payment_status = "rejected",
                     utr_number = NULL,
                     reconciled_by_prime_id = :pid,
                     reconciled_at = NOW(6),
                     reconciliation_note = :note,
                     date_modified = NOW(6)
                 WHERE fee_student_id = :id AND school_id = :sid'
            )->execute([
                ':pid' => $primeId,
                ':note' => substr($rejNote, 0, 500),
                ':id' => $feeStudentId,
                ':sid' => $schoolId,
            ]);

            $updated = $this->fetchFeeStudentFullOrFail($feeStudentId, $schoolId);
            return [
                'decision' => 'reject',
                'idempotent_replay' => false,
                'receipt_document_id' => null,
                'fee_student' => $this->mapFeeStudentRow($updated),
            ];
        }

        if ((int) ($row['is_paid'] ?? 0) !== 1) {
            $status = strtolower((string) ($row['payment_status'] ?? 'pending'));
            $submittedUtr = is_string($row['utr_number'] ?? null) ? trim($row['utr_number']) : '';
            if ($status !== 'pending_verification' || $submittedUtr === '') {
                throw new ValidationException(['decision' => 'Only bills with a pending verification payment reference can be approved']);
            }
            $submittedBy = isset($row['submitted_by_prime_id'])
                ? (int) $row['submitted_by_prime_id']
                : null;
            if ($role === 'staff' && $submittedBy !== null && $submittedBy === $primeId) {
                throw new ForbiddenException('forbidden_self_approval', 'The staff member who submitted a payment reference cannot also approve it');
            }
        }

        $overrideAmt = null;
        if (isset($body['amount_paid'])) {
            $overrideAmt = $this->toNonNegativeFloat($body['amount_paid']);
            if ($overrideAmt === null || $overrideAmt <= 0.0) {
                throw new ValidationException(['amount_paid' => 'amount_paid must be a finite positive number']);
            }
        }
        $utr = is_string($row['utr_number'] ?? null) && $row['utr_number'] !== '' ? $row['utr_number'] : null;

        $result = $this->executeIdempotentFeeSettlement(
            schoolId: $schoolId,
            feeStudentId: $feeStudentId,
            method: is_string($row['collected_method'] ?? null) && $row['collected_method'] !== '' ? $row['collected_method'] : 'upi',
            overrideAmount: $overrideAmt,
            utrNumber: $utr,
            details: $note ?? ($utr !== null ? "Verified UPI UTR {$utr}" : 'Verified via Accounts Reconciliation'),
            actorUserId: $session->userId,
            actorPrimeId: $primeId,
            actorRole: $role,
            actorEntityId: $actorEntityId
        );
        $result['decision'] = 'approve';
        return $result;
    }

    /**
     * Bank Statement CSV Auto-Matcher (`POST /api/v1/fees/bank-statement/reconcile`).
     * Supports multipart `.csv` upload or JSON `csv_text` with safe `dry_run` preview (default `true`).
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function reconcileBankStatementCsv(
        AuthenticatedSession $session,
        array $body,
        ?UploadedFileInterface $file = null
    ): array {
        $role = $this->requireAccountsOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $dryRun = true;
        if (array_key_exists('dry_run', $body)) {
            $rawDry = $body['dry_run'];
            if (is_bool($rawDry)) {
                $dryRun = $rawDry;
            } elseif (is_string($rawDry)) {
                $dryRun = !in_array(strtolower(trim($rawDry)), ['0', 'false', 'no', 'off'], true);
            } else {
                $dryRun = (bool) $rawDry;
            }
        }

        $maxBytes = 2 * 1024 * 1024;
        $filename = is_string($body['filename'] ?? null) && trim($body['filename']) !== ''
            ? basename(trim($body['filename']))
            : 'bank-statement.csv';
        $csvContent = '';

        if ($file !== null && $file->getError() === UPLOAD_ERR_OK) {
            $size = $file->getSize();
            if ($size !== null && $size > $maxBytes) {
                throw new ValidationException(['file' => 'CSV file exceeds maximum allowed size of 2 MB']);
            }
            $stream = $file->getStream();
            if ($stream->isSeekable()) {
                $stream->rewind();
            }
            $csvContent = (string) $stream->getContents();
            $clientName = $file->getClientFilename();
            if (is_string($clientName) && trim($clientName) !== '') {
                $filename = basename(trim($clientName));
            }
        } elseif (is_string($body['csv_text'] ?? null)) {
            $csvContent = $body['csv_text'];
        }

        if (strlen($csvContent) > $maxBytes) {
            throw new ValidationException(['csv_text' => 'CSV content exceeds maximum allowed size of 2 MB']);
        }
        $csvContent = ltrim($csvContent, "\xEF\xBB\xBF");
        if (trim($csvContent) === '') {
            throw new ValidationException(['csv_text' => 'Provide a non-empty CSV file or csv_text payload']);
        }

        $handle = fopen('php://temp', 'r+b');
        if (!is_resource($handle)) {
            throw new RuntimeException('Failed to open temporary CSV stream');
        }
        fwrite($handle, $csvContent);
        rewind($handle);

        $header = null;
        $bankFormat = 'generic';
        $descCols = [];
        $creditCols = [];
        $dateCols = [];
        $utrCols = [];
        $parsedRows = [];

        try {
            while (($cols = fgetcsv($handle, 0, ',', '"', '')) !== false) {
                if ($cols === [null] || count(array_filter($cols, static fn ($c): bool => trim((string) $c) !== '')) === 0) {
                    continue;
                }
                if ($header === null) {
                    $normalized = array_map(
                        static fn ($h): string => strtolower((string) preg_replace('/[^a-z0-9]+/i', '_', trim((string) $h))),
                        $cols
                    );
                    $header = array_map(static fn (string $h): string => trim($h, '_'), $normalized);
                    $headerJoined = implode(' ', $header);
                    if (str_contains($headerJoined, 'narration') && str_contains($headerJoined, 'chq')) {
                        $bankFormat = 'hdfc';
                    } elseif (str_contains($headerJoined, 'transaction_remarks')) {
                        $bankFormat = 'icici';
                    } elseif (str_contains($headerJoined, 'txn_date') && str_contains($headerJoined, 'description')) {
                        $bankFormat = 'sbi';
                    } elseif (str_contains($headerJoined, 'particulars') && str_contains($headerJoined, 'cr')) {
                        $bankFormat = 'axis';
                    }

                    foreach ($header as $idx => $name) {
                        if ($name === '') {
                            continue;
                        }
                        if (in_array($name, ['utr', 'utr_no', 'utr_number', 'ref', 'ref_no', 'reference', 'reference_no', 'chq_ref_no'], true)) {
                            $utrCols[] = $idx;
                        }
                        if (preg_match('/(description|narration|particulars|remarks|details|utr|ref)/', $name) === 1) {
                            $descCols[] = $idx;
                        }
                        if (preg_match('/(credit|deposit|cr_amount|cr_amt|^cr$|^amount$)/', $name) === 1 && !str_contains($name, 'debit')) {
                            $creditCols[] = $idx;
                        }
                        if (preg_match('/(value_date|txn_date|transaction_date|^date$)/', $name) === 1) {
                            $dateCols[] = $idx;
                        }
                    }
                    if ($creditCols === [] || $descCols === []) {
                        throw new ValidationException([
                            'csv_text' => 'CSV header must include description/narration/utr and credit/deposit/amount columns',
                        ]);
                    }
                    continue;
                }

                $creditAmount = 0.0;
                foreach ($creditCols as $cIdx) {
                    $raw = isset($cols[$cIdx]) ? (string) $cols[$cIdx] : '';
                    $cleanNum = (string) preg_replace('/[^0-9.\-]/', '', $raw);
                    if ($cleanNum !== '' && is_numeric($cleanNum) && (float) $cleanNum > 0.0) {
                        $creditAmount = round((float) $cleanNum, 2);
                        break;
                    }
                }
                if ($creditAmount <= 0.0) {
                    continue;
                }

                $descParts = [];
                foreach ($descCols as $dIdx) {
                    if (isset($cols[$dIdx]) && trim((string) $cols[$dIdx]) !== '') {
                        $descParts[] = trim((string) $cols[$dIdx]);
                    }
                }
                $narration = implode(' | ', $descParts);
                $utrHaystack = $narration;
                foreach ($utrCols as $uIdx) {
                    if (isset($cols[$uIdx]) && trim((string) $cols[$uIdx]) !== '') {
                        $utrHaystack = trim((string) $cols[$uIdx]) . ' ' . $utrHaystack;
                    }
                }

                $txnDate = null;
                foreach ($dateCols as $dtIdx) {
                    if (isset($cols[$dtIdx]) && trim((string) $cols[$dtIdx]) !== '') {
                        $txnDate = trim((string) $cols[$dtIdx]);
                        break;
                    }
                }

                $utr = null;
                if (preg_match('/\b(\d{12})\b/', $utrHaystack, $m) === 1) {
                    $utr = $m[1];
                }
                $billRefId = null;
                if (preg_match('/\bAYA-B(\d+)\b/i', $narration, $bm) === 1) {
                    $billRefId = (int) $bm[1];
                }

                $parsedRows[] = [
                    'row_number' => count($parsedRows) + 1,
                    'date' => $txnDate,
                    'narration' => substr($narration, 0, 250),
                    'utr_number' => $utr,
                    'bill_ref' => $billRefId !== null ? "AYA-B{$billRefId}" : null,
                    'bill_ref_id' => $billRefId,
                    'credit_amount' => $creditAmount,
                ];
            }
        } finally {
            fclose($handle);
        }

        if ($parsedRows === []) {
            throw new ValidationException(['csv_text' => 'No credit rows (> 0) found in bank statement CSV']);
        }

        $matchedCount = 0;
        $reconciledCount = 0;
        $mismatchCount = 0;
        $unmatchedCount = 0;
        $alreadyPaidCount = 0;
        $tax80cDocIds = [];
        $resultRows = [];

        $byUtrStmt = $this->pdo->prepare(
            'SELECT fs.fee_student_id FROM fee_students fs
             WHERE fs.school_id = :sid AND fs.utr_number = :utr AND (fs.is_deleted = 0 OR fs.is_deleted IS NULL)
             LIMIT 1'
        );
        $byIdStmt = $this->pdo->prepare(
            'SELECT fs.fee_student_id FROM fee_students fs
             WHERE fs.school_id = :sid AND fs.fee_student_id = :id AND (fs.is_deleted = 0 OR fs.is_deleted IS NULL)
             LIMIT 1'
        );

        foreach ($parsedRows as $item) {
            $feeStudentId = null;
            $matchedBy = null;

            if ($item['utr_number'] !== null) {
                $byUtrStmt->execute([':sid' => $schoolId, ':utr' => $item['utr_number']]);
                $val = $byUtrStmt->fetchColumn();
                if ($val !== false) {
                    $feeStudentId = (int) $val;
                    $matchedBy = 'utr_number';
                }
            }
            if ($feeStudentId === null && $item['bill_ref_id'] !== null && $item['bill_ref_id'] > 0) {
                $byIdStmt->execute([':sid' => $schoolId, ':id' => $item['bill_ref_id']]);
                $val = $byIdStmt->fetchColumn();
                if ($val !== false) {
                    $feeStudentId = (int) $val;
                    $matchedBy = 'bill_ref';
                }
            }

            if ($feeStudentId === null) {
                $unmatchedCount++;
                $resultRows[] = [
                    'row_number' => $item['row_number'],
                    'date' => $item['date'],
                    'narration' => $item['narration'],
                    'utr_number' => $item['utr_number'],
                    'bill_ref' => $item['bill_ref'],
                    'credit_amount' => $item['credit_amount'],
                    'status' => 'unmatched',
                    'matched_by' => null,
                    'fee_student_id' => null,
                    'student_name' => null,
                    'payable_amount' => null,
                    'receipt_document_id' => null,
                    'tax_80c_document_id' => null,
                ];
                continue;
            }

            $fsRow = $this->fetchFeeStudentFullOrFail($feeStudentId, $schoolId);
            $breakdown = $this->computeFeeStudentPayable($fsRow);
            $payableAmount = $breakdown['total_payable'];
            $studentName = trim((string) ($fsRow['student_name'] ?? '')) ?: ('Student #' . (int) $fsRow['student_id']);

            if ((int) ($fsRow['is_paid'] ?? 0) === 1) {
                $alreadyPaidCount++;
                $resultRows[] = [
                    'row_number' => $item['row_number'],
                    'date' => $item['date'],
                    'narration' => $item['narration'],
                    'utr_number' => $item['utr_number'],
                    'bill_ref' => $item['bill_ref'],
                    'credit_amount' => $item['credit_amount'],
                    'status' => 'already_paid',
                    'matched_by' => $matchedBy,
                    'fee_student_id' => $feeStudentId,
                    'student_name' => $studentName,
                    'payable_amount' => $payableAmount,
                    'receipt_document_id' => $fsRow['receipt_document_id'] !== null ? (int) $fsRow['receipt_document_id'] : null,
                    'tax_80c_document_id' => null,
                ];
                continue;
            }

            if ($item['credit_amount'] + 0.01 < $payableAmount) {
                $mismatchCount++;
                $resultRows[] = [
                    'row_number' => $item['row_number'],
                    'date' => $item['date'],
                    'narration' => $item['narration'],
                    'utr_number' => $item['utr_number'],
                    'bill_ref' => $item['bill_ref'],
                    'credit_amount' => $item['credit_amount'],
                    'status' => 'amount_mismatch',
                    'matched_by' => $matchedBy,
                    'fee_student_id' => $feeStudentId,
                    'student_name' => $studentName,
                    'payable_amount' => $payableAmount,
                    'receipt_document_id' => null,
                    'tax_80c_document_id' => null,
                ];
                continue;
            }

            $matchedCount++;
            $receiptDocId = null;
            $tax80cDocId = null;
            if (!$dryRun) {
                $settled = $this->executeIdempotentFeeSettlement(
                    schoolId: $schoolId,
                    feeStudentId: $feeStudentId,
                    method: 'upi',
                    overrideAmount: $item['credit_amount'],
                    utrNumber: $item['utr_number'],
                    details: 'Auto-reconciled via Bank Statement CSV' . ($item['utr_number'] !== null ? " (UTR {$item['utr_number']})" : ''),
                    actorUserId: $session->userId,
                    actorPrimeId: $primeId,
                    actorRole: $role,
                    actorEntityId: $actorEntityId
                );
                $receiptDocId = (int) ($settled['receipt_document_id'] ?? 0) ?: null;
                if (!empty($settled['tax_80c_auto_filed']) && !empty($settled['tax_80c_document_id'])) {
                    $tax80cDocId = (int) $settled['tax_80c_document_id'];
                    $tax80cDocIds[] = $tax80cDocId;
                }
                $reconciledCount++;
            }

            $resultRows[] = [
                'row_number' => $item['row_number'],
                'date' => $item['date'],
                'narration' => $item['narration'],
                'utr_number' => $item['utr_number'],
                'bill_ref' => $item['bill_ref'],
                'credit_amount' => $item['credit_amount'],
                'status' => $dryRun ? 'matched' : 'reconciled',
                'matched_by' => $matchedBy,
                'fee_student_id' => $feeStudentId,
                'student_name' => $studentName,
                'payable_amount' => $payableAmount,
                'receipt_document_id' => $receiptDocId,
                'tax_80c_document_id' => $tax80cDocId,
            ];
        }

        $tax80cDocIds = array_values(array_unique($tax80cDocIds));
        $batchId = null;
        if (!$dryRun) {
            $insBatch = $this->pdo->prepare(
                'INSERT INTO bank_reconciliation_batches
                    (school_id, source_filename, bank_format, rows_parsed, matched_count,
                     reconciled_count, mismatch_count, unmatched_count, tax_80c_generated_count,
                     created_by_prime_id, date_created)
                 VALUES
                    (:sid, :fname, :fmt, :parsed, :matched, :reconciled, :mismatch, :unmatched, :tax80c, :pid, NOW(6))'
            );
            $insBatch->execute([
                ':sid' => $schoolId,
                ':fname' => substr($filename, 0, 255),
                ':fmt' => $bankFormat,
                ':parsed' => count($parsedRows),
                ':matched' => $matchedCount,
                ':reconciled' => $reconciledCount,
                ':mismatch' => $mismatchCount,
                ':unmatched' => $unmatchedCount,
                ':tax80c' => count($tax80cDocIds),
                ':pid' => $primeId,
            ]);
            $batchId = (int) $this->pdo->lastInsertId();
        }

        return [
            'dry_run' => $dryRun,
            'batch_id' => $batchId,
            'filename' => $filename,
            'bank_format' => $bankFormat,
            'rows_parsed' => count($parsedRows),
            'matched_count' => $matchedCount,
            'reconciled_count' => $reconciledCount,
            'mismatch_count' => $mismatchCount,
            'unmatched_count' => $unmatchedCount,
            'already_paid_count' => $alreadyPaidCount,
            'tax_80c_generated_count' => count($tax80cDocIds),
            'tax_80c_document_ids' => $tax80cDocIds,
            'rows' => $resultRows,
        ];
    }

    /**
     * Pluggable Payment Gateway Webhook (`POST /api/v1/webhooks/payments` — public with HMAC-SHA256).
     *
     * @return array<string, mixed>
     */
    public function handlePaymentWebhook(string $rawBody, string $signatureHeader): array
    {
        $secret = trim($this->config->paymentWebhookSecret);
        if ($secret === '') {
            throw new ServiceUnavailableException(
                'webhook_not_configured',
                'Payment gateway webhook verification secret is not configured on this server'
            );
        }

        $providedSig = trim($signatureHeader);
        if (str_starts_with(strtolower($providedSig), 'sha256=')) {
            $providedSig = substr($providedSig, 7);
        }
        $expectedSig = hash_hmac('sha256', $rawBody, $secret);
        if ($providedSig === '' || !hash_equals($expectedSig, strtolower($providedSig))) {
            throw new UnauthorizedException('invalid_webhook_signature', 'Invalid HMAC-SHA256 payment webhook signature');
        }

        $payload = json_decode($rawBody, true);
        if (!is_array($payload)) {
            throw new ValidationException(['payload' => 'Webhook payload must be a valid JSON object']);
        }

        $eventId = is_string($payload['event_id'] ?? null) ? trim($payload['event_id']) : '';
        $feeStudentId = $this->toPositiveInt($payload['fee_student_id'] ?? null);
        $subBillId = $this->toPositiveInt($payload['subscription_bill_id'] ?? null);
        $utrOrRef = is_string($payload['utr_number'] ?? ($payload['gateway_ref'] ?? null))
            ? trim((string) ($payload['utr_number'] ?? $payload['gateway_ref']))
            : null;
        if ($utrOrRef === '') {
            $utrOrRef = null;
        }
        $amountOverride = isset($payload['amount']) ? $this->toNonNegativeFloat($payload['amount']) : null;

        $errors = [];
        if ($eventId === '' || strlen($eventId) > 128) {
            $errors['event_id'] = 'event_id is required (1..128 chars)';
        }
        if ($feeStudentId === null && $subBillId === null) {
            $errors['target'] = 'Either fee_student_id or subscription_bill_id is required';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        // Check event_id idempotency table (scoped to legacy generic webhook)
        $evChk = $this->pdo->prepare(
            'SELECT target_type, target_id, receipt_document_id FROM aya_payment_webhook_events WHERE school_id = 0 AND provider = "generic" AND event_id = :eid LIMIT 1'
        );
        $evChk->execute([':eid' => $eventId]);
        $existingEv = $evChk->fetch(PDO::FETCH_ASSOC);
        if (is_array($existingEv)) {
            return [
                'verified' => true,
                'idempotent_replay' => true,
                'event_id' => $eventId,
                'target_type' => (string) $existingEv['target_type'],
                'target_id' => (int) $existingEv['target_id'],
                'receipt_document_id' => $existingEv['receipt_document_id'] !== null ? (int) $existingEv['receipt_document_id'] : null,
            ];
        }

        if ($feeStudentId !== null) {
            $fsStmt = $this->pdo->prepare('SELECT school_id FROM fee_students WHERE fee_student_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
            $fsStmt->execute([':id' => $feeStudentId]);
            $schoolIdVal = $fsStmt->fetchColumn();
            if ($schoolIdVal === false) {
                throw new NotFoundException('Fee student record not found');
            }
            $schoolId = (int) $schoolIdVal;
            [$sysUserId, $sysPrimeId] = $this->resolveSchoolSystemActor($schoolId);

            $utr12 = ($utrOrRef !== null && preg_match('/^\d{12}$/', $utrOrRef) === 1) ? $utrOrRef : null;
            if ($utr12 !== null) {
                $this->assertUtrNotDuplicate($utr12, $feeStudentId, null);
            }

            $settled = $this->executeIdempotentFeeSettlement(
                schoolId: $schoolId,
                feeStudentId: $feeStudentId,
                method: 'upi',
                overrideAmount: ($amountOverride !== null && $amountOverride > 0.0) ? $amountOverride : null,
                utrNumber: $utr12,
                details: 'Gateway Webhook ' . $eventId . ($utrOrRef !== null ? " ({$utrOrRef})" : ''),
                actorUserId: $sysUserId,
                actorPrimeId: $sysPrimeId,
                actorRole: 'school_admin',
                actorEntityId: null
            );

            $receiptDocId = isset($settled['receipt_document_id']) ? (int) $settled['receipt_document_id'] : null;
            $paidAmt = (float) ($settled['fee_student']['amount_paid'] ?? 0.0);

            $this->recordWebhookEvent($eventId, 'fee_student', $feeStudentId, $paidAmt, $utrOrRef, $receiptDocId, $payload);

            return [
                'verified' => true,
                'idempotent_replay' => (bool) ($settled['idempotent_replay'] ?? false),
                'event_id' => $eventId,
                'target_type' => 'fee_student',
                'target_id' => $feeStudentId,
                'receipt_document_id' => $receiptDocId,
                'cash_flow_id' => $settled['cash_flow_id'] ?? null,
            ];
        }

        /** @var int $subBillId */
        $billRow = $this->fetchSubscriptionBillFullOrFail($subBillId);
        $schoolId = (int) $billRow['school_id'];
        [$sysUserId, $sysPrimeId] = $this->resolveSchoolSystemActor($schoolId);

        $utr12 = ($utrOrRef !== null && preg_match('/^\d{12}$/', $utrOrRef) === 1) ? $utrOrRef : null;
        if ($utr12 !== null) {
            $this->assertUtrNotDuplicate($utr12, null, $subBillId);
        }

        $settledBill = $this->executeIdempotentSubscriptionBillSettlement(
            billRow: $billRow,
            paymentMethod: 'upi_utr',
            utrNumber: $utr12,
            notes: 'Gateway Webhook ' . $eventId,
            actorUserId: $sysUserId,
            actorPrimeId: $sysPrimeId,
            actorRole: 'school_admin',
            actorEntityId: null
        );
        $receiptDocId = isset($settledBill['receipt_document_id']) ? (int) $settledBill['receipt_document_id'] : null;
        $paidAmt = (float) ($settledBill['bill']['total_bill_post_tax'] ?? 0.0);

        $this->recordWebhookEvent($eventId, 'subscription_bill', $subBillId, $paidAmt, $utrOrRef, $receiptDocId, $payload);

        return [
            'verified' => true,
            'idempotent_replay' => (bool) ($settledBill['idempotent_replay'] ?? false),
            'event_id' => $eventId,
            'target_type' => 'subscription_bill',
            'target_id' => $subBillId,
            'receipt_document_id' => $receiptDocId,
        ];
    }

    // =========================================================================
    // S3.2 — MONTHLY CASHFLOW CRUD & 4-TAB STAFF PAYROLL CRUD (`Salaries`)
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function getCashflow(AuthenticatedSession $session, ?string $month): array
    {
        $this->requireAccountsOrAdmin($session, allowReadOversight: true);
        $schoolId = $session->requireSchoolId();

        if ($month !== null && $month !== '' && preg_match('/^\d{4}-\d{2}$/', $month) !== 1) {
            throw new ValidationException(['month' => 'month must be YYYY-MM']);
        }

        $mSql = 'SELECT cash_flow_monthly_id, school_id, for_the_month_of
                 FROM cash_flow_monthly
                 WHERE school_id = :school_id';
        $mParams = [':school_id' => $schoolId];
        if ($month !== null && $month !== '') {
            $mSql .= ' AND for_the_month_of = :month_date';
            $mParams[':month_date'] = $month . '-01';
        }
        $mSql .= ' ORDER BY for_the_month_of DESC';

        $mStmt = $this->pdo->prepare($mSql);
        $mStmt->execute($mParams);
        $monthRows = $mStmt->fetchAll(PDO::FETCH_ASSOC);

        $months = [];
        $entries = [];
        $totalIncome = 0.0;
        $totalExpense = 0.0;

        foreach ($monthRows as $mr) {
            $mid = (int) $mr['cash_flow_monthly_id'];
            $eStmt = $this->pdo->prepare(
                'SELECT cash_flow_id, is_income, title, type, vendor_name, amount, document_id, notes, date_created
                 FROM cash_flow
                 WHERE cash_flow_monthly_id = :mid AND is_deleted = 0
                 ORDER BY date_created DESC, cash_flow_id DESC'
            );
            $eStmt->execute([':mid' => $mid]);

            $mIncome = 0.0;
            $mExpense = 0.0;
            foreach ($eStmt->fetchAll(PDO::FETCH_ASSOC) as $er) {
                $amt = round((float) $er['amount'], 2);
                $isInc = (int) $er['is_income'] === 1;
                if ($isInc) {
                    $mIncome += $amt;
                    $totalIncome += $amt;
                } else {
                    $mExpense += $amt;
                    $totalExpense += $amt;
                }
                $docId = $er['document_id'] !== null ? (int) $er['document_id'] : null;
                $entries[] = [
                    'cash_flow_id' => (int) $er['cash_flow_id'],
                    'cash_flow_monthly_id' => $mid,
                    'month' => substr((string) $mr['for_the_month_of'], 0, 7),
                    'is_income' => $isInc,
                    'title' => (string) $er['title'],
                    'type' => (string) $er['type'],
                    'vendor_name' => is_string($er['vendor_name'] ?? null) ? $er['vendor_name'] : null,
                    'amount' => $amt,
                    'document_id' => $docId,
                    'voucher_preview_url' => $docId !== null ? "/api/v1/dms/documents/{$docId}/preview" : null,
                    'notes' => is_string($er['notes'] ?? null) ? $er['notes'] : null,
                    'created_at' => $this->formatIsoUtc(is_string($er['date_created'] ?? null) ? $er['date_created'] : null),
                ];
            }

            $months[] = [
                'cash_flow_monthly_id' => $mid,
                'month' => substr((string) $mr['for_the_month_of'], 0, 7),
                'income' => round($mIncome, 2),
                'expense' => round($mExpense, 2),
                'net' => round($mIncome - $mExpense, 2),
            ];
        }

        return [
            'school_id' => $schoolId,
            'summary' => [
                'total_income' => round($totalIncome, 2),
                'total_expense' => round($totalExpense, 2),
                'net' => round($totalIncome - $totalExpense, 2),
            ],
            'months' => $months,
            'entries' => $entries,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createCashflowEntry(AuthenticatedSession $session, array $body): array
    {
        $role = $this->requireAccountsOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $month = is_string($body['month'] ?? null) && trim($body['month']) !== ''
            ? trim($body['month'])
            : (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format('Y-m');
        $isIncome = $body['is_income'] ?? null;
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $type = is_string($body['type'] ?? null) && trim($body['type']) !== ''
            ? strtolower(trim($body['type']))
            : 'vendor_invoice';
        $amount = $this->toNonNegativeFloat($body['amount'] ?? null);
        $vendorName = is_string($body['vendor_name'] ?? null) && trim($body['vendor_name']) !== ''
            ? trim($body['vendor_name'])
            : null;
        $documentId = $this->toPositiveInt($body['document_id'] ?? null);
        $notes = is_string($body['notes'] ?? null) && trim($body['notes']) !== '' ? trim($body['notes']) : null;

        $errors = [];
        if (preg_match('/^\d{4}-\d{2}$/', $month) !== 1) {
            $errors['month'] = 'month must be YYYY-MM';
        }
        if (!is_bool($isIncome)) {
            $errors['is_income'] = 'is_income (boolean) is required';
        }
        if ($title === '' || strlen($title) > 255) {
            $errors['title'] = 'title must be 1..255 characters';
        }
        if (!in_array($type, self::VALID_CASHFLOW_TYPES, true)) {
            $errors['type'] = 'type must be one of: ' . implode(', ', self::VALID_CASHFLOW_TYPES);
        }
        if ($amount === null || $amount <= 0.0) {
            $errors['amount'] = 'amount must be greater than 0';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        if ($documentId !== null) {
            $this->assertDmsDocumentInSchool($documentId, $schoolId);
        }

        /** @var bool $isIncome */
        /** @var float $amount */
        $monthlyId = $this->ensureCashflowMonthlyId($schoolId, $month . '-01');

        $ins = $this->pdo->prepare(
            'INSERT INTO cash_flow
                (cash_flow_monthly_id, school_id, is_income, title, type, vendor_name, amount, document_id, notes,
                 is_deleted, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                 date_created, date_modified)
             VALUES
                (:mid, :sid, :inc, :title, :type, :vendor, :amt, :doc, :notes,
                 0, :pid, :aid, :sub, NOW(6), NOW(6))'
        );
        $ins->bindValue(':mid', $monthlyId, PDO::PARAM_INT);
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':inc', $isIncome ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':title', $title, PDO::PARAM_STR);
        $ins->bindValue(':type', $type, PDO::PARAM_STR);
        $ins->bindValue(':vendor', $vendorName !== null ? substr($vendorName, 0, 160) : null, $vendorName === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':amt', round($amount, 2));
        $ins->bindValue(':doc', $documentId, $documentId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':notes', $notes !== null ? substr($notes, 0, 500) : null, $notes === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':sub', $session->activeSubRole ?? $role, PDO::PARAM_STR);
        $ins->execute();
        $cfId = (int) $this->pdo->lastInsertId();

        if ($documentId !== null) {
            $this->linkDmsEntity($schoolId, $documentId, 'cash_flow', $cfId, $primeId);
        }

        return ['entry' => $this->fetchCashflowEntryOrFail($cfId, $schoolId)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateCashflowEntry(AuthenticatedSession $session, int $cashFlowId, array $body): array
    {
        $this->requireAccountsOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $existing = $this->fetchCashflowEntryOrFail($cashFlowId, $schoolId);
        $this->assertManualCashflowEntry($cashFlowId, (string) ($existing['type'] ?? ''));

        $title = array_key_exists('title', $body) && is_string($body['title']) ? trim($body['title']) : (string) $existing['title'];
        if ($title === '' || strlen($title) > 255) {
            throw new ValidationException(['title' => 'title must be 1..255 characters']);
        }
        $type = array_key_exists('type', $body) && is_string($body['type'])
            ? strtolower(trim($body['type']))
            : (string) $existing['type'];
        if (!in_array($type, self::VALID_CASHFLOW_TYPES, true)) {
            throw new ValidationException(['type' => 'type must be one of: ' . implode(', ', self::VALID_CASHFLOW_TYPES)]);
        }
        $isIncome = array_key_exists('is_income', $body)
            ? (bool) $body['is_income']
            : (bool) $existing['is_income'];
        $amount = array_key_exists('amount', $body)
            ? $this->toNonNegativeFloat($body['amount'])
            : (float) $existing['amount'];
        if ($amount === null || $amount <= 0.0) {
            throw new ValidationException(['amount' => 'amount must be greater than 0']);
        }
        $vendorName = array_key_exists('vendor_name', $body)
            ? (is_string($body['vendor_name']) && trim($body['vendor_name']) !== '' ? trim($body['vendor_name']) : null)
            : (is_string($existing['vendor_name']) ? $existing['vendor_name'] : null);
        $notes = array_key_exists('notes', $body)
            ? (is_string($body['notes']) && trim($body['notes']) !== '' ? trim($body['notes']) : null)
            : (is_string($existing['notes']) ? $existing['notes'] : null);
        $docId = array_key_exists('document_id', $body)
            ? ($body['document_id'] === null ? null : $this->toPositiveInt($body['document_id']))
            : (is_int($existing['document_id']) ? $existing['document_id'] : null);
        if ($docId !== null) {
            $this->assertDmsDocumentInSchool($docId, $schoolId);
        }

        $upd = $this->pdo->prepare(
            'UPDATE cash_flow
             SET is_income = :inc,
                 title = :title,
                 type = :type,
                 vendor_name = :vendor,
                 amount = :amt,
                 document_id = :doc,
                 notes = :notes,
                 date_modified = NOW(6)
             WHERE cash_flow_id = :id AND school_id = :sid'
        );
        $upd->bindValue(':inc', $isIncome ? 1 : 0, PDO::PARAM_INT);
        $upd->bindValue(':title', $title, PDO::PARAM_STR);
        $upd->bindValue(':type', $type, PDO::PARAM_STR);
        $upd->bindValue(':vendor', $vendorName !== null ? substr($vendorName, 0, 160) : null, $vendorName === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $upd->bindValue(':amt', round($amount, 2));
        $upd->bindValue(':doc', $docId, $docId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $upd->bindValue(':notes', $notes !== null ? substr($notes, 0, 500) : null, $notes === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $upd->bindValue(':id', $cashFlowId, PDO::PARAM_INT);
        $upd->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $upd->execute();

        if ($docId !== null) {
            $this->linkDmsEntity($schoolId, $docId, 'cash_flow', $cashFlowId, $primeId);
        }

        return ['entry' => $this->fetchCashflowEntryOrFail($cashFlowId, $schoolId)];
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteCashflowEntry(AuthenticatedSession $session, int $cashFlowId): array
    {
        $this->requireAccountsOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $existing = $this->fetchCashflowEntryOrFail($cashFlowId, $schoolId);
        $this->assertManualCashflowEntry($cashFlowId, (string) ($existing['type'] ?? ''));

        $this->pdo->prepare('UPDATE cash_flow SET is_deleted = 1, date_modified = NOW(6) WHERE cash_flow_id = :id AND school_id = :sid')
            ->execute([':id' => $cashFlowId, ':sid' => $schoolId]);

        return ['deleted' => true, 'cash_flow_id' => $cashFlowId];
    }

    // -------------------------------------------------------------------------
    // 4-Tab Staff Payroll (`/api/v1/salaries/packages`, `/runs`, `/employees`, `/my-payslips`)
    // -------------------------------------------------------------------------

    /**
     * @return array<string, mixed>
     */
    public function listSalaryPackages(AuthenticatedSession $session): array
    {
        $this->requirePayrollOrHrOrAdmin($session, allowReadOversight: true);
        $schoolId = $session->requireSchoolId();

        $stmt = $this->pdo->prepare(
            'SELECT sp.*, e.employee_reg_id,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS employee_name
             FROM aya_salary_packages sp
             LEFT JOIN employees e ON e.employee_id = sp.employee_id
             LEFT JOIN prime_users pu ON pu.user_prime_id = e.user_prime_id
             WHERE sp.school_id = :sid AND sp.is_deleted = 0
             ORDER BY sp.package_id DESC'
        );
        $stmt->execute([':sid' => $schoolId]);

        $packages = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $packages[] = $this->mapSalaryPackageRow($r);
        }

        return [
            'school_id' => $schoolId,
            'packages' => $packages,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createSalaryPackage(AuthenticatedSession $session, array $body): array
    {
        $this->requirePayrollOrHrOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $roleBand = is_string($body['role_band'] ?? null) && trim($body['role_band']) !== ''
            ? strtolower(trim($body['role_band']))
            : 'teacher';
        $employeeId = $this->toPositiveInt($body['employee_id'] ?? null);
        $baseSalary = $this->toNonNegativeFloat($body['base_salary'] ?? null);
        [$earningsList, $earningsSum] = $this->normalizePayrollComponents($body['earnings'] ?? []);
        [$deductionsList, $deductionsSum] = $this->normalizePayrollComponents($body['deductions'] ?? []);

        $errors = [];
        if ($title === '' || strlen($title) > 160) {
            $errors['title'] = 'title must be 1..160 characters';
        }
        if ($baseSalary === null || $baseSalary <= 0.0) {
            $errors['base_salary'] = 'base_salary must be greater than 0';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        if ($employeeId !== null) {
            $this->assertEmployeeInSchool($employeeId, $schoolId);
        }

        /** @var float $baseSalary */
        $gross = round($baseSalary + $earningsSum, 2);
        $totalDed = round($deductionsSum, 2);
        if ($totalDed > $gross) {
            throw new ValidationException(['deductions' => 'Total deductions cannot exceed gross earnings']);
        }
        $net = round($gross - $totalDed, 2);

        $ins = $this->pdo->prepare(
            'INSERT INTO aya_salary_packages
                (school_id, employee_id, title, role_band, base_salary, earnings_json, deductions_json,
                 gross_earnings, total_deductions, net_salary, is_active, is_deleted, created_by_prime_id, created_at, updated_at)
             VALUES
                (:sid, :eid, :title, :rband, :base, :earn, :ded, :gross, :tded, :net, 1, 0, :pid, NOW(6), NOW(6))'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':eid', $employeeId, $employeeId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':title', $title, PDO::PARAM_STR);
        $ins->bindValue(':rband', substr($roleBand, 0, 64), PDO::PARAM_STR);
        $ins->bindValue(':base', round($baseSalary, 2));
        $ins->bindValue(':earn', json_encode($earningsList, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR), PDO::PARAM_STR);
        $ins->bindValue(':ded', json_encode($deductionsList, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR), PDO::PARAM_STR);
        $ins->bindValue(':gross', $gross);
        $ins->bindValue(':tded', $totalDed);
        $ins->bindValue(':net', $net);
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->execute();
        $pkgId = (int) $this->pdo->lastInsertId();

        if ($employeeId !== null) {
            $this->pdo->prepare('UPDATE employees SET salary_package_id = :pid, date_modified = NOW(6) WHERE employee_id = :eid AND school_id = :sid')
                ->execute([':pid' => $pkgId, ':eid' => $employeeId, ':sid' => $schoolId]);
        }

        return ['package' => $this->mapSalaryPackageRow($this->fetchSalaryPackageOrFail($pkgId, $schoolId))];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateSalaryPackage(AuthenticatedSession $session, int $packageId, array $body): array
    {
        $this->requirePayrollOrHrOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $existing = $this->fetchSalaryPackageOrFail($packageId, $schoolId);

        $title = array_key_exists('title', $body) && is_string($body['title']) ? trim($body['title']) : (string) $existing['title'];
        if ($title === '' || strlen($title) > 160) {
            throw new ValidationException(['title' => 'title must be 1..160 characters']);
        }
        $baseSalary = array_key_exists('base_salary', $body)
            ? $this->toNonNegativeFloat($body['base_salary'])
            : (float) $existing['base_salary'];
        if ($baseSalary === null || $baseSalary <= 0.0) {
            throw new ValidationException(['base_salary' => 'base_salary must be greater than 0']);
        }

        $existingEarnings = json_decode((string) ($existing['earnings_json'] ?? '[]'), true);
        $existingDeds = json_decode((string) ($existing['deductions_json'] ?? '[]'), true);

        [$earningsList, $earningsSum] = array_key_exists('earnings', $body)
            ? $this->normalizePayrollComponents($body['earnings'])
            : $this->normalizePayrollComponents(is_array($existingEarnings) ? $existingEarnings : []);
        [$deductionsList, $deductionsSum] = array_key_exists('deductions', $body)
            ? $this->normalizePayrollComponents($body['deductions'])
            : $this->normalizePayrollComponents(is_array($existingDeds) ? $existingDeds : []);

        $employeeId = array_key_exists('employee_id', $body)
            ? ($body['employee_id'] === null ? null : $this->toPositiveInt($body['employee_id']))
            : ($existing['employee_id'] !== null ? (int) $existing['employee_id'] : null);
        if ($employeeId !== null) {
            $this->assertEmployeeInSchool($employeeId, $schoolId);
        }

        $gross = round($baseSalary + $earningsSum, 2);
        $totalDed = round($deductionsSum, 2);
        if ($totalDed > $gross) {
            throw new ValidationException(['deductions' => 'Total deductions cannot exceed gross earnings']);
        }
        $net = round($gross - $totalDed, 2);

        $upd = $this->pdo->prepare(
            'UPDATE aya_salary_packages
             SET employee_id = :eid,
                 title = :title,
                 base_salary = :base,
                 earnings_json = :earn,
                 deductions_json = :ded,
                 gross_earnings = :gross,
                 total_deductions = :tded,
                 net_salary = :net,
                 updated_at = NOW(6)
             WHERE package_id = :id AND school_id = :sid'
        );
        $upd->bindValue(':eid', $employeeId, $employeeId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $upd->bindValue(':title', $title, PDO::PARAM_STR);
        $upd->bindValue(':base', round($baseSalary, 2));
        $upd->bindValue(':earn', json_encode($earningsList, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR), PDO::PARAM_STR);
        $upd->bindValue(':ded', json_encode($deductionsList, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR), PDO::PARAM_STR);
        $upd->bindValue(':gross', $gross);
        $upd->bindValue(':tded', $totalDed);
        $upd->bindValue(':net', $net);
        $upd->bindValue(':id', $packageId, PDO::PARAM_INT);
        $upd->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $upd->execute();

        if ($employeeId !== null) {
            $this->pdo->prepare('UPDATE employees SET salary_package_id = :pid, date_modified = NOW(6) WHERE employee_id = :eid AND school_id = :sid')
                ->execute([':pid' => $packageId, ':eid' => $employeeId, ':sid' => $schoolId]);
        }

        return ['package' => $this->mapSalaryPackageRow($this->fetchSalaryPackageOrFail($packageId, $schoolId))];
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteSalaryPackage(AuthenticatedSession $session, int $packageId): array
    {
        $this->requirePayrollOrHrOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $this->fetchSalaryPackageOrFail($packageId, $schoolId);

        $this->pdo->prepare('UPDATE aya_salary_packages SET is_deleted = 1, updated_at = NOW(6) WHERE package_id = :id AND school_id = :sid')
            ->execute([':id' => $packageId, ':sid' => $schoolId]);

        return ['deleted' => true, 'package_id' => $packageId];
    }

    /**
     * @return array<string, mixed>
     */
    public function listPayrollRuns(AuthenticatedSession $session): array
    {
        $this->requirePayrollOrHrOrAdmin($session, allowReadOversight: true);
        $schoolId = $session->requireSchoolId();

        $stmt = $this->pdo->prepare(
            'SELECT sm.salary_month_id, sm.school_id,
                    COALESCE(sm.month_code, DATE_FORMAT(sm.for_the_month_of, "%Y-%m")) AS month_code,
                    sm.is_uploaded, sm.is_released, sm.date_salary_released, sm.date_created,
                    COUNT(s.salary_id) AS employee_count,
                    COALESCE(SUM(s.earnings), 0) AS total_gross,
                    COALESCE(SUM(s.deducations), 0) AS total_deductions,
                    COALESCE(SUM(s.total_salary), 0) AS total_net,
                    COALESCE(SUM(CASE WHEN s.payment_status = "paid" THEN 1 ELSE 0 END), 0) AS paid_count,
                    COALESCE(SUM(CASE WHEN s.payment_status != "paid" THEN 1 ELSE 0 END), 0) AS pending_count
             FROM salary_month sm
             LEFT JOIN salary s ON s.salary_month_id = sm.salary_month_id
             WHERE sm.school_id = :sid
             GROUP BY sm.salary_month_id
             ORDER BY month_code DESC, sm.salary_month_id DESC'
        );
        $stmt->execute([':sid' => $schoolId]);

        $runs = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $runs[] = [
                'salary_month_id' => (int) $r['salary_month_id'],
                'school_id' => (int) $r['school_id'],
                'month' => (string) $r['month_code'],
                'employee_count' => (int) $r['employee_count'],
                'total_gross' => round((float) $r['total_gross'], 2),
                'total_deductions' => round((float) $r['total_deductions'], 2),
                'total_net' => round((float) $r['total_net'], 2),
                'paid_count' => (int) $r['paid_count'],
                'pending_count' => (int) $r['pending_count'],
                'is_released' => (int) ($r['is_released'] ?? 0) === 1,
                'created_at' => $this->formatIsoUtc(is_string($r['date_created'] ?? null) ? $r['date_created'] : null),
            ];
        }

        return [
            'school_id' => $schoolId,
            'runs' => $runs,
        ];
    }

    /**
     * Idempotent Monthly Payroll Run generator (`POST /api/v1/salaries/runs`).
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createPayrollRun(AuthenticatedSession $session, array $body): array
    {
        $role = $this->requirePayrollOrHrOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $month = is_string($body['month'] ?? null) ? trim($body['month']) : '';
        if (preg_match('/^\d{4}-\d{2}$/', $month) !== 1) {
            throw new ValidationException(['month' => 'month must be YYYY-MM (e.g. 2027-01)']);
        }

        $this->pdo->beginTransaction();
        try {
            $smChk = $this->pdo->prepare(
                'SELECT salary_month_id FROM salary_month
                 WHERE school_id = :sid AND (month_code = :mcode OR DATE_FORMAT(for_the_month_of, "%Y-%m") = :mcode2)
                 ORDER BY salary_month_id ASC LIMIT 1 FOR UPDATE'
            );
            $smChk->execute([':sid' => $schoolId, ':mcode' => $month, ':mcode2' => $month]);
            $foundSmId = $smChk->fetchColumn();

            if ($foundSmId !== false) {
                $salaryMonthId = (int) $foundSmId;
                $this->pdo->prepare('UPDATE salary_month SET month_code = :mc, date_modified = NOW(6) WHERE salary_month_id = :id')
                    ->execute([':mc' => $month, ':id' => $salaryMonthId]);
            } else {
                $insSm = $this->pdo->prepare(
                    'INSERT INTO salary_month
                        (school_id, month_code, for_the_month_of, is_uploaded, is_released,
                         created_by_user_account_id, created_by_user_account_type, created_by_prime_id,
                         date_created, date_modified)
                     VALUES
                        (:sid, :mc, :mdt, 1, 0, :aid, :role, :pid, NOW(6), NOW(6))'
                );
                $insSm->bindValue(':sid', $schoolId, PDO::PARAM_INT);
                $insSm->bindValue(':mc', $month, PDO::PARAM_STR);
                $insSm->bindValue(':mdt', $month . '-01 00:00:00.000000', PDO::PARAM_STR);
                $insSm->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $insSm->bindValue(':role', $role, PDO::PARAM_STR);
                $insSm->bindValue(':pid', $primeId, PDO::PARAM_INT);
                $insSm->execute();
                $salaryMonthId = (int) $this->pdo->lastInsertId();
            }

            // Load active employees & packages for school
            $empStmt = $this->pdo->prepare(
                'SELECT e.employee_id, e.user_prime_id, e.user_sub_account_type, e.salary_package_id
                 FROM employees e
                 WHERE e.school_id = :sid AND (e.is_deleted = 0 OR e.is_deleted IS NULL)
                 ORDER BY e.employee_id ASC'
            );
            $empStmt->execute([':sid' => $schoolId]);
            $employees = $empStmt->fetchAll(PDO::FETCH_ASSOC);

            $pkgStmt = $this->pdo->prepare(
                'SELECT * FROM aya_salary_packages WHERE school_id = :sid AND is_deleted = 0 AND is_active = 1 ORDER BY package_id ASC'
            );
            $pkgStmt->execute([':sid' => $schoolId]);
            $packagesById = [];
            $packagesByEmp = [];
            $packagesByBand = [];
            foreach ($pkgStmt->fetchAll(PDO::FETCH_ASSOC) as $pkg) {
                $pid = (int) $pkg['package_id'];
                $packagesById[$pid] = $pkg;
                if ($pkg['employee_id'] !== null) {
                    $packagesByEmp[(int) $pkg['employee_id']] = $pkg;
                }
                $packagesByBand[(string) $pkg['role_band']] ??= $pkg;
            }

            $generatedCount = 0;
            $existingCount = 0;

            foreach ($employees as $emp) {
                $empId = (int) $emp['employee_id'];
                $salChk = $this->pdo->prepare(
                    'SELECT salary_id, payment_status FROM salary WHERE salary_month_id = :smid AND employee_id = :eid LIMIT 1'
                );
                $salChk->execute([':smid' => $salaryMonthId, ':eid' => $empId]);
                $existingSal = $salChk->fetch(PDO::FETCH_ASSOC);

                if (is_array($existingSal)) {
                    $existingCount++;
                    continue;
                }

                $subType = strtolower((string) ($emp['user_sub_account_type'] ?? 'staff'));
                $band = str_starts_with($subType, 'teacher') ? 'teacher' : ($subType === 'principal' ? 'principal' : 'staff');
                $pkg = ($emp['salary_package_id'] !== null && isset($packagesById[(int) $emp['salary_package_id']]))
                    ? $packagesById[(int) $emp['salary_package_id']]
                    : ($packagesByEmp[$empId] ?? ($packagesByBand[$band] ?? null));

                $pkgId = $pkg !== null ? (int) $pkg['package_id'] : null;
                $base = $pkg !== null ? round((float) $pkg['base_salary'], 2) : 30000.00;
                $gross = $pkg !== null ? round((float) $pkg['gross_earnings'], 2) : 30000.00;
                $ded = $pkg !== null ? round((float) $pkg['total_deductions'], 2) : 1500.00;
                $net = $pkg !== null ? round((float) $pkg['net_salary'], 2) : 28500.00;
                $earnJson = $pkg !== null ? (string) $pkg['earnings_json'] : '[]';
                $dedJson = $pkg !== null ? (string) $pkg['deductions_json'] : '[]';

                $insSal = $this->pdo->prepare(
                    'INSERT INTO salary
                        (salary_month_id, employee_id, package_id, base_salary, earnings, earnings_breakdown_json,
                         deducations, deductions_breakdown_json, total_salary, salary_released, payment_status,
                         date_created, date_modified)
                     VALUES
                        (:smid, :eid, :pkg, :base, :gross, :ej, :ded, :dj, :net, 0, "pending", NOW(6), NOW(6))'
                );
                $insSal->bindValue(':smid', $salaryMonthId, PDO::PARAM_INT);
                $insSal->bindValue(':eid', $empId, PDO::PARAM_INT);
                $insSal->bindValue(':pkg', $pkgId, $pkgId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $insSal->bindValue(':base', $base);
                $insSal->bindValue(':gross', $gross);
                $insSal->bindValue(':ej', $earnJson, PDO::PARAM_STR);
                $insSal->bindValue(':ded', $ded);
                $insSal->bindValue(':dj', $dedJson, PDO::PARAM_STR);
                $insSal->bindValue(':net', $net);
                $insSal->execute();
                $newSalId = (int) $this->pdo->lastInsertId();

                $earnArr = json_decode($earnJson, true);
                $dedArr = json_decode($dedJson, true);
                $this->pdo->prepare(
                    'INSERT INTO salary_earnings (salary_id, number_of_earnings_components, date_created) VALUES (:sid, :cnt, NOW(6))'
                )->execute([':sid' => $newSalId, ':cnt' => is_array($earnArr) ? count($earnArr) : 0]);
                $this->pdo->prepare(
                    'INSERT INTO salary_deductions (salary_id, number_of_deductions_components, date_created) VALUES (:sid, :cnt, NOW(6))'
                )->execute([':sid' => $newSalId, ':cnt' => is_array($dedArr) ? count($dedArr) : 0]);

                $generatedCount++;
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        $runs = $this->listPayrollRuns($session)['runs'];
        $matchedRun = null;
        foreach ($runs as $run) {
            if ((int) $run['salary_month_id'] === $salaryMonthId) {
                $matchedRun = $run;
                break;
            }
        }

        return [
            'run' => $matchedRun,
            'generated_count' => $generatedCount,
            'existing_count' => $existingCount,
        ];
    }

    /**
     * Employee Salaries Ledger (`GET /api/v1/salaries/employees?month=YYYY-MM`).
     * Strictly Accounts/HR/Admin/Trustee — returns 403 for teachers or unrelated roles!
     *
     * @return array<string, mixed>
     */
    public function listEmployeeSalaries(AuthenticatedSession $session, ?string $month, ?string $statusFilter = null): array
    {
        $this->requirePayrollOrHrOrAdmin($session, allowReadOversight: true);
        $schoolId = $session->requireSchoolId();

        if ($month !== null && $month !== '' && preg_match('/^\d{4}-\d{2}$/', $month) !== 1) {
            throw new ValidationException(['month' => 'month must be YYYY-MM']);
        }
        if ($statusFilter !== null && $statusFilter !== '' && !in_array($statusFilter, ['pending', 'paid'], true)) {
            throw new ValidationException(['payment_status' => 'payment_status must be pending or paid']);
        }

        $sql = 'SELECT s.*,
                       COALESCE(sm.month_code, DATE_FORMAT(sm.for_the_month_of, "%Y-%m")) AS month_code,
                       e.employee_reg_id, e.user_prime_id, e.user_sub_account_type,
                       TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS employee_name
                FROM salary s
                INNER JOIN salary_month sm ON sm.salary_month_id = s.salary_month_id
                INNER JOIN employees e ON e.employee_id = s.employee_id
                INNER JOIN prime_users pu ON pu.user_prime_id = e.user_prime_id
                WHERE sm.school_id = :sid AND e.school_id = :sid2
                  AND (e.is_deleted = 0 OR e.is_deleted IS NULL)';
        $params = [':sid' => $schoolId, ':sid2' => $schoolId];
        if ($month !== null && $month !== '') {
            $sql .= ' AND COALESCE(sm.month_code, DATE_FORMAT(sm.for_the_month_of, "%Y-%m")) = :mc';
            $params[':mc'] = $month;
        }
        if ($statusFilter !== null && $statusFilter !== '') {
            $sql .= ' AND s.payment_status = :pst';
            $params[':pst'] = $statusFilter;
        }
        $sql .= ' ORDER BY month_code DESC, s.salary_id ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $items = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $items[] = $this->mapEmployeeSalaryRow($r);
        }

        return [
            'school_id' => $schoolId,
            'employee_salaries' => $items,
        ];
    }

    /**
     * Pay Employee Salary (`POST /api/v1/salaries/employees/{employee_salary_id}/pay`):
     * Idempotently marks paid, posts expense to `cash_flow` (`cash_flow_salaries`),
     * and auto-generates an official `%PDF-1.4` Payslip into `hr_confidential` DMS!
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function payEmployeeSalary(AuthenticatedSession $session, int $salaryId, array $body): array
    {
        $role = $this->requireAccountsOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $paymentMode = is_string($body['payment_mode'] ?? null) && trim($body['payment_mode']) !== ''
            ? strtolower(trim($body['payment_mode']))
            : 'bank_transfer';
        $utrOrRef = is_string($body['utr_or_ref'] ?? null) && trim($body['utr_or_ref']) !== ''
            ? trim($body['utr_or_ref'])
            : sprintf('PAY-%d-%d', $schoolId, $salaryId);

        if (!in_array($paymentMode, self::VALID_SALARY_MODES, true)) {
            throw new ValidationException(['payment_mode' => 'payment_mode must be bank_transfer, upi, cash, or cheque']);
        }

        $storedKeys = [];
        $this->pdo->beginTransaction();
        try {
            $stmt = $this->pdo->prepare(
                'SELECT s.*,
                        COALESCE(sm.month_code, DATE_FORMAT(sm.for_the_month_of, "%Y-%m")) AS month_code,
                        sm.school_id,
                        e.employee_reg_id, e.user_prime_id, e.user_sub_account_type,
                        TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS employee_name
                 FROM salary s
                 INNER JOIN salary_month sm ON sm.salary_month_id = s.salary_month_id
                 INNER JOIN employees e ON e.employee_id = s.employee_id
                 INNER JOIN prime_users pu ON pu.user_prime_id = e.user_prime_id
                 WHERE s.salary_id = :id
                 LIMIT 1
                 FOR UPDATE'
            );
            $stmt->execute([':id' => $salaryId]);
            $row = $stmt->fetch(PDO::FETCH_ASSOC);

            if (!is_array($row)) {
                throw new NotFoundException('Employee salary record not found');
            }
            if ((int) $row['school_id'] !== $schoolId) {
                throw new ForbiddenException('forbidden_school_access', 'Employee salary belongs to another school');
            }
            if ((int) ($row['user_prime_id'] ?? 0) === $primeId) {
                throw new ForbiddenException('forbidden_self_action', 'You cannot disburse your own salary; another authorized approver is required');
            }

            $existingDocId = $row['receipt_document_id'] !== null ? (int) $row['receipt_document_id'] : null;
            $cfChk = $this->pdo->prepare('SELECT cash_flow_id FROM cash_flow_salaries WHERE salary_id = :sid LIMIT 1');
            $cfChk->execute([':sid' => $salaryId]);
            $existingCfVal = $cfChk->fetchColumn();
            $existingCfId = $existingCfVal !== false ? (int) $existingCfVal : null;

            if ((string) $row['payment_status'] === 'paid' && $existingDocId !== null && $existingCfId !== null) {
                $this->pdo->commit();
                return [
                    'idempotent_replay' => true,
                    'receipt_document_id' => $existingDocId,
                    'cash_flow_id' => $existingCfId,
                    'employee_salary' => $this->mapEmployeeSalaryRow($row),
                ];
            }

            $monthCode = (string) $row['month_code'];
            $netSalary = round((float) $row['total_salary'], 2);
            $empName = trim((string) ($row['employee_name'] ?? '')) ?: ('Employee #' . (int) $row['employee_id']);
            $empPrimeId = (int) $row['user_prime_id'];

            // 1. Idempotently post expense row into cash_flow + cash_flow_salaries
            if ($existingCfId === null) {
                $monthlyId = $this->ensureCashflowMonthlyId($schoolId, $monthCode . '-01');
                $cfTitle = "Payroll ({$monthCode}) - {$empName} ({$row['employee_reg_id']})";
                $insCf = $this->pdo->prepare(
                    'INSERT INTO cash_flow
                        (cash_flow_monthly_id, school_id, is_income, title, type, vendor_name, amount, notes,
                         is_deleted, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                         date_created, date_modified)
                     VALUES
                        (:mid, :sid, 0, :title, "payroll", :emp, :amt, :notes,
                         0, :pid, :aid, :sub, NOW(6), NOW(6))'
                );
                $insCf->bindValue(':mid', $monthlyId, PDO::PARAM_INT);
                $insCf->bindValue(':sid', $schoolId, PDO::PARAM_INT);
                $insCf->bindValue(':title', substr($cfTitle, 0, 255), PDO::PARAM_STR);
                $insCf->bindValue(':emp', substr($empName, 0, 160), PDO::PARAM_STR);
                $insCf->bindValue(':amt', $netSalary);
                $insCf->bindValue(':notes', "Mode: {$paymentMode} | Ref: {$utrOrRef}", PDO::PARAM_STR);
                $insCf->bindValue(':pid', $primeId, PDO::PARAM_INT);
                $insCf->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $insCf->bindValue(':sub', $session->activeSubRole ?? $role, PDO::PARAM_STR);
                $insCf->execute();
                $cashFlowId = (int) $this->pdo->lastInsertId();

                $this->pdo->prepare('INSERT INTO cash_flow_salaries (cash_flow_id, salary_id) VALUES (:cfid, :sid)')
                    ->execute([':cfid' => $cashFlowId, ':sid' => $salaryId]);
            } else {
                $cashFlowId = $existingCfId;
            }

            // 2. Generate official `%PDF-1.4` Payslip into `hr_confidential` DMS if not already generated
            if ($existingDocId === null) {
                $serialCode = sprintf('AYA-S%d-PAYSLIP-%s-%04d', $schoolId, str_replace('-', '', $monthCode), $salaryId);
                $earnArr = json_decode((string) ($row['earnings_breakdown_json'] ?? '[]'), true);
                $dedArr = json_decode((string) ($row['deductions_breakdown_json'] ?? '[]'), true);

                $lines = [
                    "Employee Name: {$empName}   |   Employee ID: {$row['employee_reg_id']}",
                    "Payroll Period: {$monthCode}   |   Designation: " . ucfirst(str_replace('_', ' ', (string) ($row['user_sub_account_type'] ?? 'Staff'))),
                    "Disbursement Mode: " . strtoupper($paymentMode) . "   |   Reference / UTR: {$utrOrRef}",
                    '',
                    'EARNINGS BREAKDOWN:',
                    sprintf('  Base Salary: INR %s', number_format((float) $row['base_salary'], 2)),
                ];
                if (is_array($earnArr)) {
                    foreach ($earnArr as $c) {
                        if (is_array($c)) {
                            $lines[] = sprintf('  %s (%s): INR %s', (string) ($c['label'] ?? 'Allowance'), (string) ($c['code'] ?? 'ALW'), number_format((float) ($c['amount'] ?? 0), 2));
                        }
                    }
                }
                $lines[] = sprintf('  Gross Earnings: INR %s', number_format((float) $row['earnings'], 2));
                $lines[] = '';
                $lines[] = 'DEDUCTIONS BREAKDOWN:';
                if (is_array($dedArr) && $dedArr !== []) {
                    foreach ($dedArr as $c) {
                        if (is_array($c)) {
                            $lines[] = sprintf('  %s (%s): INR %s', (string) ($c['label'] ?? 'Deduction'), (string) ($c['code'] ?? 'DED'), number_format((float) ($c['amount'] ?? 0), 2));
                        }
                    }
                } else {
                    $lines[] = sprintf('  Statutory Deductions: INR %s', number_format((float) $row['deducations'], 2));
                }
                $lines[] = sprintf('  Total Deductions: INR %s', number_format((float) $row['deducations'], 2));
                $lines[] = '';
                $lines[] = sprintf('NET SALARY DISBURSED: INR %s', number_format($netSalary, 2));

                [$receiptDocId, $sKey] = $this->createGeneratedDmsPdf(
                    schoolId: $schoolId,
                    folderId: $this->findDepartmentFolderId($schoolId, 'hr_confidential'),
                    schoolClassId: null,
                    schoolDivId: null,
                    docTitle: "Official Payslip - {$monthCode} - {$empName}",
                    pdfHeading: 'OFFICIAL STAFF SALARY PAYSLIP',
                    category: 'payslip',
                    visibilityScope: 'hr_confidential',
                    ownerEntityType: 'staff',
                    ownerEntityId: $empPrimeId,
                    serialCode: $serialCode,
                    bodyLines: $lines,
                    entityLinks: [
                        ['type' => 'staff', 'id' => $empPrimeId],
                        ['type' => 'cash_flow', 'id' => $cashFlowId],
                    ],
                    actorUserId: $session->userId,
                    actorPrimeId: $primeId,
                    actorRole: $role
                );
                $storedKeys[] = $sKey;
            } else {
                $receiptDocId = $existingDocId;
            }

            $this->pdo->prepare('UPDATE cash_flow SET document_id = :did WHERE cash_flow_id = :cfid AND document_id IS NULL')
                ->execute([':did' => $receiptDocId, ':cfid' => $cashFlowId]);

            $this->pdo->prepare(
                'UPDATE salary
                 SET salary_released = 1,
                     payment_status = "paid",
                     payment_mode = :pmode,
                     utr_or_ref = :ref,
                     paid_by_prime_id = :pid,
                     paid_at = COALESCE(paid_at, NOW(6)),
                     receipt_document_id = :did,
                     date_modified = NOW(6)
                 WHERE salary_id = :id'
            )->execute([
                ':pmode' => $paymentMode,
                ':ref' => substr($utrOrRef, 0, 128),
                ':pid' => $primeId,
                ':did' => $receiptDocId,
                ':id' => $salaryId,
            ]);

            // If all employees in this salary_month are paid, mark salary_month.is_released = 1
            $unpaidChk = $this->pdo->prepare(
                'SELECT COUNT(*) FROM salary WHERE salary_month_id = :smid AND payment_status != "paid"'
            );
            $unpaidChk->execute([':smid' => (int) $row['salary_month_id']]);
            if ((int) $unpaidChk->fetchColumn() === 0) {
                $this->pdo->prepare(
                    'UPDATE salary_month SET is_released = 1, date_salary_released = COALESCE(date_salary_released, NOW(6)), date_modified = NOW(6) WHERE salary_month_id = :smid'
                )->execute([':smid' => (int) $row['salary_month_id']]);
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            foreach ($storedKeys as $k) {
                try {
                    $this->storage->delete($k);
                } catch (Throwable) {
                }
            }
            throw $e;
        }

        $reloadedStmt = $this->pdo->prepare(
            'SELECT s.*,
                    COALESCE(sm.month_code, DATE_FORMAT(sm.for_the_month_of, "%Y-%m")) AS month_code,
                    e.employee_reg_id, e.user_prime_id, e.user_sub_account_type,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS employee_name
             FROM salary s
             INNER JOIN salary_month sm ON sm.salary_month_id = s.salary_month_id
             INNER JOIN employees e ON e.employee_id = s.employee_id
             INNER JOIN prime_users pu ON pu.user_prime_id = e.user_prime_id
             WHERE s.salary_id = :id LIMIT 1'
        );
        $reloadedStmt->execute([':id' => $salaryId]);
        $reloaded = $reloadedStmt->fetch(PDO::FETCH_ASSOC);

        return [
            'idempotent_replay' => false,
            'receipt_document_id' => $receiptDocId,
            'cash_flow_id' => $cashFlowId,
            'employee_salary' => is_array($reloaded) ? $this->mapEmployeeSalaryRow($reloaded) : null,
        ];
    }

    /**
     * My Payslips (`GET /api/v1/salaries/my-payslips`):
     * Strictly returns ONLY the authenticated employee's own payslips!
     *
     * @return array<string, mixed>
     */
    public function listMyPayslips(AuthenticatedSession $session): array
    {
        $role = $session->requireRole();
        if (!in_array($role, ['teacher', 'staff', 'principal', 'school_admin'], true)) {
            throw new ForbiddenException('forbidden_role', 'Only school employees may access My Payslips');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $stmt = $this->pdo->prepare(
            'SELECT s.*,
                    COALESCE(sm.month_code, DATE_FORMAT(sm.for_the_month_of, "%Y-%m")) AS month_code,
                    e.employee_reg_id, e.user_prime_id, e.user_sub_account_type,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS employee_name
             FROM salary s
             INNER JOIN salary_month sm ON sm.salary_month_id = s.salary_month_id
             INNER JOIN employees e ON e.employee_id = s.employee_id
             INNER JOIN prime_users pu ON pu.user_prime_id = e.user_prime_id
             WHERE sm.school_id = :sid
               AND e.school_id = :sid2
               AND e.user_prime_id = :pid
               AND (e.is_deleted = 0 OR e.is_deleted IS NULL)
             ORDER BY month_code DESC, s.salary_id DESC'
        );
        $stmt->execute([':sid' => $schoolId, ':sid2' => $schoolId, ':pid' => $primeId]);

        $payslips = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $payslips[] = $this->mapEmployeeSalaryRow($r);
        }

        return [
            'school_id' => $schoolId,
            'prime_id' => $primeId,
            'payslips' => $payslips,
        ];
    }

    // =========================================================================
    // S3.3 — SAAS SUBSCRIPTIONS, BILL UPI/UTR CHECKOUT & MAIN ADMIN CONSOLE
    // =========================================================================

    /**
     * Expanded `GET /api/v1/subscription` (preserves `subscription` & `bills`, adds `current_plan`, `usage_counters`, `platform_upi_id`, `platform_gstin`).
     *
     * @return array<string, mixed>
     */
    public function getSubscription(AuthenticatedSession $session): array
    {
        $role = $session->requireRole();
        $isAccountsStaff = ($role === 'staff' && $session->activeSubRole === 'staff_type_c');
        if (!in_array($role, ['principal', 'school_admin', 'main_admin', 'trustee'], true) && !$isAccountsStaff) {
            throw new ForbiddenException('forbidden_role', 'Only principal, school_admin, accounts, or trustee may view school subscription');
        }
        $schoolId = $session->requireSchoolId();

        $stmt = $this->pdo->prepare(
            'SELECT sc.subscription_client_id, sc.school_id, sc.is_active, sc.current_subscription_plan_id,
                    sc.running_subscription_bill_id, sc.reference_contact_name, sc.date_activated,
                    sp.plan_title, sp.plan_abb, sp.number_of_days, sp.number_of_grace_days,
                    sp.charge_per_student, sp.pre_paid_number_of_sms, sp.tax_title, sp.tax_rate
             FROM subscription_clients sc
             INNER JOIN subscription_plans sp ON sp.subscription_plan_id = sc.current_subscription_plan_id
             WHERE sc.school_id = :school_id
             LIMIT 1'
        );
        $stmt->execute([':school_id' => $schoolId]);
        $client = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($client)) {
            throw new NotFoundException('Subscription not configured for this school');
        }

        $clientId = (int) $client['subscription_client_id'];
        $bStmt = $this->pdo->prepare(
            'SELECT sb.*, sp.plan_title AS billed_plan_title, sp.tax_rate AS billed_tax_rate
             FROM subscription_bills sb
             LEFT JOIN subscription_plans sp ON sp.subscription_plan_id = sb.billed_subscription_plan_id
             WHERE sb.subscription_client_id = :cid AND (sb.is_deleted = 0 OR sb.is_deleted IS NULL)
             ORDER BY sb.subscription_bill_id DESC'
        );
        $bStmt->execute([':cid' => $clientId]);

        $bills = [];
        foreach ($bStmt->fetchAll(PDO::FETCH_ASSOC) as $b) {
            $bills[] = $this->mapSubscriptionBillRow($b);
        }

        [$platformUpiId, $platformGstin] = $this->loadPlatformBillingVars();
        $usage = $this->computeSchoolUsageCounters($schoolId, (int) ($client['pre_paid_number_of_sms'] ?? 5000));

        $currentPlan = [
            'subscription_plan_id' => (int) $client['current_subscription_plan_id'],
            'plan_title' => (string) ($client['plan_title'] ?? ''),
            'plan_abb' => (string) ($client['plan_abb'] ?? ''),
            'number_of_days' => (int) ($client['number_of_days'] ?? 365),
            'number_of_grace_days' => (int) ($client['number_of_grace_days'] ?? 14),
            'charge_per_student' => round((float) ($client['charge_per_student'] ?? 0), 2),
            'pre_paid_number_of_sms' => (int) ($client['pre_paid_number_of_sms'] ?? 5000),
            'tax_title' => (string) ($client['tax_title'] ?? 'GST'),
            'tax_rate' => round((float) ($client['tax_rate'] ?? 18.0), 2),
        ];

        return [
            'school_id' => $schoolId,
            'platform_upi_id' => $platformUpiId,
            'platform_merchant_name' => 'Aya Education Platform',
            'platform_gstin' => $platformGstin,
            'current_plan' => $currentPlan,
            'usage_counters' => $usage,
            'subscription' => [
                'subscription_client_id' => $clientId,
                'is_active' => (int) ($client['is_active'] ?? 0) === 1,
                'plan_id' => (int) $client['current_subscription_plan_id'],
                'plan_title' => $currentPlan['plan_title'],
                'plan_abb' => $currentPlan['plan_abb'],
                'number_of_days' => $currentPlan['number_of_days'],
                'charge_per_student' => $currentPlan['charge_per_student'],
                'tax_title' => $currentPlan['tax_title'],
                'tax_rate' => $currentPlan['tax_rate'],
                'date_activated' => $this->formatIsoUtc(is_string($client['date_activated'] ?? null) ? $client['date_activated'] : null),
            ],
            'bills' => $bills,
        ];
    }

    /**
     * `POST /api/v1/subscription/bills/{bill_id}/upi-intent`
     *
     * @return array<string, mixed>
     */
    public function createSubscriptionBillUpiIntent(AuthenticatedSession $session, int $billId): array
    {
        $role = $session->requireRole();
        $isAccountsStaff = ($role === 'staff' && $session->activeSubRole === 'staff_type_c');
        if (!in_array($role, ['principal', 'school_admin', 'main_admin'], true) && !$isAccountsStaff) {
            throw new ForbiddenException('forbidden_role', 'Only principal, school_admin, or accounts may initiate SaaS bill payment');
        }
        $schoolId = $session->requireSchoolId();

        $bill = $this->fetchSubscriptionBillFullOrFail($billId);
        if ($role !== 'main_admin' && (int) $bill['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Subscription bill belongs to another school');
        }

        [$platformUpiId, $platformGstin] = $this->loadPlatformBillingVars();
        $merchantName = 'Aya Education Platform';
        $txnRef = is_string($bill['upi_txn_ref'] ?? null) && trim($bill['upi_txn_ref']) !== ''
            ? trim($bill['upi_txn_ref'])
            : sprintf('AYA-SAAS-%d-%d-%s', (int) $bill['school_id'], $billId, strtoupper(bin2hex(random_bytes(3))));

        $this->pdo->prepare('UPDATE subscription_bills SET upi_txn_ref = :tref, date_modified = NOW(6) WHERE subscription_bill_id = :id')
            ->execute([':tref' => $txnRef, ':id' => $billId]);

        $preTax = round((float) ($bill['total_bill_pre_tax'] ?? 0), 2);
        $taxAmt = round((float) ($bill['taxed_amount'] ?? 0), 2);
        $totalPayable = round((float) ($bill['total_bill_post_tax'] ?? ($preTax + $taxAmt)), 2);
        $taxRate = round((float) ($bill['billed_tax_rate'] ?? 18.0), 2);
        $note = substr((string) ($bill['bill_title'] ?: "Aya SaaS Bill #{$billId}"), 0, 80);

        $upiUri = sprintf(
            'upi://pay?pa=%s&pn=%s&am=%s&cu=INR&tn=%s&tr=%s',
            $platformUpiId,
            rawurlencode($merchantName),
            number_format($totalPayable, 2, '.', ''),
            rawurlencode($note),
            rawurlencode($txnRef)
        );

        return [
            'subscription_bill_id' => $billId,
            'school_id' => (int) $bill['school_id'],
            'bill_title' => (string) ($bill['bill_title'] ?? ''),
            'platform_upi_id' => $platformUpiId,
            'platform_merchant_name' => $merchantName,
            'platform_gstin' => $platformGstin,
            'currency' => 'INR',
            'base_amount' => $preTax,
            'tax_rate' => $taxRate,
            'tax_amount' => $taxAmt,
            'total_payable' => $totalPayable,
            'txn_ref' => $txnRef,
            'upi_uri' => $upiUri,
        ];
    }

    /**
     * `POST /api/v1/subscription/bills/{bill_id}/pay`
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function paySubscriptionBill(AuthenticatedSession $session, int $billId, array $body): array
    {
        $role = $session->requireRole();
        $isAccountsStaff = ($role === 'staff' && $session->activeSubRole === 'staff_type_c');
        if (!in_array($role, ['principal', 'school_admin', 'main_admin'], true) && !$isAccountsStaff) {
            throw new ForbiddenException('forbidden_role', 'Only principal, school_admin, accounts, or main_admin may pay SaaS subscription bills');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $bill = $this->fetchSubscriptionBillFullOrFail($billId);
        if ($role !== 'main_admin' && (int) $bill['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Subscription bill belongs to another school');
        }

        $paymentMethod = is_string($body['payment_method'] ?? null) ? strtolower(trim($body['payment_method'])) : 'upi_utr';
        $utrNumber = is_string($body['utr_number'] ?? null) && trim($body['utr_number']) !== '' ? trim($body['utr_number']) : null;
        $notes = is_string($body['notes'] ?? null) && trim($body['notes']) !== '' ? trim($body['notes']) : null;

        $errors = [];
        if (!in_array($paymentMethod, ['upi_utr', 'manual'], true)) {
            $errors['payment_method'] = 'payment_method must be upi_utr or manual';
        }
        if ($paymentMethod === 'upi_utr' && ($utrNumber === null || preg_match('/^\d{12}$/', $utrNumber) !== 1)) {
            $errors['utr_number'] = 'utr_number must be a 12-digit numeric NPCI UTR when payment_method is upi_utr';
        }
        if ($paymentMethod === 'manual' && $role !== 'main_admin') {
            throw new ForbiddenException('forbidden_role', 'Manual SaaS invoice settlement requires main_admin privileges');
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        if ($utrNumber !== null) {
            $this->assertUtrNotDuplicate($utrNumber, null, $billId);
        }

        // Only main_admin may settle SaaS invoices or generate paid receipts.
        // School-submitted UTRs are stored as pending_verification to prevent self-settlement.
        if ($role !== 'main_admin') {
            $this->pdo->prepare(
                'UPDATE subscription_bills
                 SET payment_status = "pending_verification",
                     utr_number = :utr,
                     is_paid = 0,
                     date_modified = NOW(6)
                 WHERE subscription_bill_id = :id AND (is_paid = 0 OR is_paid IS NULL)'
            )->execute([
                ':utr' => $utrNumber,
                ':id' => $billId,
            ]);
            $reloaded = $this->fetchSubscriptionBillFullOrFail($billId);
            return [
                'idempotent_replay' => false,
                'status' => 'pending_verification',
                'receipt_document_id' => $reloaded['receipt_document_id'] !== null ? (int) $reloaded['receipt_document_id'] : null,
                'bill' => $this->mapSubscriptionBillRow($reloaded),
            ];
        }

        return $this->executeIdempotentSubscriptionBillSettlement(
            billRow: $bill,
            paymentMethod: $paymentMethod,
            utrNumber: $utrNumber,
            notes: $notes,
            actorUserId: $session->userId,
            actorPrimeId: $primeId,
            actorRole: $role,
            actorEntityId: $actorEntityId
        );
    }

    /**
     * `GET /api/v1/admin/subscription-plans` (`Main` Super-Admin only).
     *
     * @return array<string, mixed>
     */
    public function listAdminSubscriptionPlans(AuthenticatedSession $session): array
    {
        $this->requireMainSuperAdmin($session);

        $stmt = $this->pdo->query(
            'SELECT * FROM subscription_plans WHERE (is_deleted = 0 OR is_deleted IS NULL) ORDER BY subscription_plan_id DESC'
        );
        $plans = [];
        foreach ($stmt !== false ? $stmt->fetchAll(PDO::FETCH_ASSOC) : [] as $p) {
            $plans[] = $this->mapSubscriptionPlanRow($p);
        }

        $cStmt = $this->pdo->query(
            'SELECT sc.subscription_client_id, sc.school_id, sc.is_active, sc.current_subscription_plan_id,
                    COALESCE(gs.title, CONCAT("School #", sc.school_id)) AS school_title,
                    sp.plan_title
             FROM subscription_clients sc
             INNER JOIN prime_schools ps ON ps.school_id = sc.school_id
             LEFT JOIN guest_schools gs ON gs.guest_school_id = ps.guest_school_id
             LEFT JOIN subscription_plans sp ON sp.subscription_plan_id = sc.current_subscription_plan_id
             ORDER BY sc.school_id ASC'
        );
        $clients = [];
        foreach ($cStmt !== false ? $cStmt->fetchAll(PDO::FETCH_ASSOC) : [] as $c) {
            $clients[] = [
                'subscription_client_id' => (int) $c['subscription_client_id'],
                'school_id' => (int) $c['school_id'],
                'school_title' => (string) $c['school_title'],
                'is_active' => (int) ($c['is_active'] ?? 0) === 1,
                'current_subscription_plan_id' => (int) $c['current_subscription_plan_id'],
                'plan_title' => (string) ($c['plan_title'] ?? ''),
            ];
        }

        return [
            'plans' => $plans,
            'clients' => $clients,
        ];
    }

    /**
     * `POST /api/v1/admin/subscription-plans` (`Main` Super-Admin: create plan & optionally generate school invoice).
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createAdminSubscriptionPlan(AuthenticatedSession $session, array $body): array
    {
        $this->requireMainSuperAdmin($session);
        $primeId = $session->requirePrimeId();
        $mainId = $this->resolveMainIdForPrimeUser($primeId);

        // Support direct invoice generation when plan_id + generate_for_school_id passed
        if (isset($body['generate_invoice_only']) && !empty($body['generate_invoice_only'])) {
            $targetPlanId = $this->toPositiveInt($body['subscription_plan_id'] ?? null);
            $targetSchoolId = $this->toPositiveInt($body['school_id'] ?? ($body['generate_for_school_id'] ?? null));
            if ($targetPlanId === null || $targetSchoolId === null) {
                throw new ValidationException([
                    'subscription_plan_id' => 'subscription_plan_id and school_id are required to generate an invoice',
                ]);
            }
            $seats = $this->toPositiveInt($body['student_count'] ?? 100) ?? 100;
            $billTitle = is_string($body['bill_title'] ?? null) && trim($body['bill_title']) !== '' ? trim($body['bill_title']) : null;
            $bill = $this->generateSchoolSubscriptionInvoice($targetPlanId, $targetSchoolId, $seats, $billTitle, $mainId);
            return ['generated_bill' => $bill];
        }

        $title = is_string($body['plan_title'] ?? ($body['title'] ?? null))
            ? trim((string) ($body['plan_title'] ?? $body['title']))
            : '';
        $abb = is_string($body['plan_abb'] ?? null) && trim($body['plan_abb']) !== ''
            ? strtoupper(substr(trim($body['plan_abb']), 0, 12))
            : strtoupper(substr(preg_replace('/[^A-Za-z0-9]/', '', $title) ?: 'PLN', 0, 6));
        $days = $this->toPositiveInt($body['number_of_days'] ?? 365) ?? 365;
        $graceDays = $this->toNonNegativeInt($body['number_of_grace_days'] ?? 14) ?? 14;
        $chargePerStudent = $this->toNonNegativeFloat($body['charge_per_student'] ?? null);
        $smsQuota = $this->toNonNegativeInt($body['pre_paid_number_of_sms'] ?? 5000) ?? 5000;
        $taxTitle = is_string($body['tax_title'] ?? null) && trim($body['tax_title']) !== '' ? trim($body['tax_title']) : 'GST';
        $taxRate = $this->toNonNegativeFloat($body['tax_rate'] ?? 18.0) ?? 18.0;

        $errors = [];
        if ($title === '' || strlen($title) > 150) {
            $errors['plan_title'] = 'plan_title must be 1..150 characters';
        }
        if ($chargePerStudent === null || $chargePerStudent <= 0.0) {
            $errors['charge_per_student'] = 'charge_per_student must be greater than 0';
        }
        if ($taxRate > 100.0) {
            $errors['tax_rate'] = 'tax_rate cannot exceed 100';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var float $chargePerStudent */
        $ins = $this->pdo->prepare(
            'INSERT INTO subscription_plans
                (plan_title, plan_abb, plan_has_image, number_of_days, number_of_grace_days,
                 charge_per_student, is_sms_free, pre_paid_number_of_sms, charge_per_sms, is_prepaid,
                 tax_title, tax_rate, is_deleted, created_by_main_id, date_created, date_modified)
             VALUES
                (:title, :abb, 0, :days, :gdays, :cps, 1, :sms, 0.00, 1, :ttitle, :trate, 0, :mid, NOW(6), NOW(6))'
        );
        $ins->bindValue(':title', $title, PDO::PARAM_STR);
        $ins->bindValue(':abb', $abb, PDO::PARAM_STR);
        $ins->bindValue(':days', $days, PDO::PARAM_INT);
        $ins->bindValue(':gdays', $graceDays, PDO::PARAM_INT);
        $ins->bindValue(':cps', round($chargePerStudent, 2));
        $ins->bindValue(':sms', $smsQuota, PDO::PARAM_INT);
        $ins->bindValue(':ttitle', substr($taxTitle, 0, 150), PDO::PARAM_STR);
        $ins->bindValue(':trate', round($taxRate, 2));
        $ins->bindValue(':mid', $mainId, $mainId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->execute();
        $planId = (int) $this->pdo->lastInsertId();

        $generatedBill = null;
        $forSchoolId = $this->toPositiveInt($body['generate_for_school_id'] ?? null);
        if ($forSchoolId !== null) {
            $seats = $this->toPositiveInt($body['student_count'] ?? 100) ?? 100;
            $billTitle = is_string($body['bill_title'] ?? null) && trim($body['bill_title']) !== '' ? trim($body['bill_title']) : null;
            $generatedBill = $this->generateSchoolSubscriptionInvoice($planId, $forSchoolId, $seats, $billTitle, $mainId);
        }

        return [
            'plan' => $this->mapSubscriptionPlanRow($this->fetchSubscriptionPlanOrFail($planId)),
            'generated_bill' => $generatedBill,
        ];
    }

    /**
     * `PATCH /api/v1/admin/subscription-plans/{plan_id}` (`Main` Super-Admin).
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateAdminSubscriptionPlan(AuthenticatedSession $session, int $planId, array $body): array
    {
        $this->requireMainSuperAdmin($session);
        $primeId = $session->requirePrimeId();
        $mainId = $this->resolveMainIdForPrimeUser($primeId);
        $existing = $this->fetchSubscriptionPlanOrFail($planId);

        $title = array_key_exists('plan_title', $body) || array_key_exists('title', $body)
            ? trim((string) ($body['plan_title'] ?? $body['title'] ?? ''))
            : (string) $existing['plan_title'];
        if ($title === '' || strlen($title) > 150) {
            throw new ValidationException(['plan_title' => 'plan_title must be 1..150 characters']);
        }
        $cps = array_key_exists('charge_per_student', $body)
            ? $this->toNonNegativeFloat($body['charge_per_student'])
            : (float) $existing['charge_per_student'];
        if ($cps === null || $cps <= 0.0) {
            throw new ValidationException(['charge_per_student' => 'charge_per_student must be greater than 0']);
        }
        $days = array_key_exists('number_of_days', $body)
            ? ($this->toPositiveInt($body['number_of_days']) ?? 365)
            : (int) ($existing['number_of_days'] ?? 365);
        $taxRate = array_key_exists('tax_rate', $body)
            ? ($this->toNonNegativeFloat($body['tax_rate']) ?? 18.0)
            : (float) ($existing['tax_rate'] ?? 18.0);

        $this->pdo->prepare(
            'UPDATE subscription_plans
             SET plan_title = :title,
                 charge_per_student = :cps,
                 number_of_days = :days,
                 tax_rate = :trate,
                 date_modified = NOW(6)
             WHERE subscription_plan_id = :id'
        )->execute([
            ':title' => $title,
            ':cps' => round($cps, 2),
            ':days' => $days,
            ':trate' => round($taxRate, 2),
            ':id' => $planId,
        ]);

        $generatedBill = null;
        $forSchoolId = $this->toPositiveInt($body['generate_for_school_id'] ?? null);
        if ($forSchoolId !== null) {
            $seats = $this->toPositiveInt($body['student_count'] ?? 100) ?? 100;
            $billTitle = is_string($body['bill_title'] ?? null) && trim($body['bill_title']) !== '' ? trim($body['bill_title']) : null;
            $generatedBill = $this->generateSchoolSubscriptionInvoice($planId, $forSchoolId, $seats, $billTitle, $mainId);
        }

        return [
            'plan' => $this->mapSubscriptionPlanRow($this->fetchSubscriptionPlanOrFail($planId)),
            'generated_bill' => $generatedBill,
        ];
    }

    /**
     * `GET /api/v1/admin/client-notes` (`Main` Super-Admin).
     *
     * @return array<string, mixed>
     */
    public function listClientNotes(AuthenticatedSession $session, ?int $schoolId, ?int $guestSchoolId, ?string $followUpStatus): array
    {
        $this->requireMainSuperAdmin($session);

        if ($followUpStatus !== null && $followUpStatus !== '' && !in_array($followUpStatus, ['open', 'in_progress', 'completed', 'dismissed'], true)) {
            throw new ValidationException(['follow_up_status' => 'Invalid follow_up_status']);
        }

        $sql = 'SELECT cn.*, COALESCE(gs.title, "") AS school_title
                FROM client_notes cn
                LEFT JOIN guest_schools gs ON gs.guest_school_id = cn.guest_school_id
                WHERE (cn.is_deleted = 0 OR cn.is_deleted IS NULL)';
        $params = [];
        if ($schoolId !== null) {
            $sql .= ' AND cn.school_id = :sid';
            $params[':sid'] = $schoolId;
        }
        if ($guestSchoolId !== null) {
            $sql .= ' AND cn.guest_school_id = :gsid';
            $params[':gsid'] = $guestSchoolId;
        }
        if ($followUpStatus !== null && $followUpStatus !== '') {
            $sql .= ' AND cn.follow_up_status = :fst';
            $params[':fst'] = $followUpStatus;
        }
        $sql .= ' ORDER BY cn.client_note_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $notes = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $notes[] = $this->mapClientNoteRow($r);
        }

        return ['client_notes' => $notes];
    }

    /**
     * `POST /api/v1/admin/client-notes` (`Main` Super-Admin).
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createClientNote(AuthenticatedSession $session, array $body): array
    {
        $this->requireMainSuperAdmin($session);
        $primeId = $session->requirePrimeId();
        $mainId = $this->resolveMainIdForPrimeUser($primeId);

        $schoolId = $this->toPositiveInt($body['school_id'] ?? null);
        $guestSchoolId = $this->toPositiveInt($body['guest_school_id'] ?? null);
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';
        $followUpStatus = is_string($body['follow_up_status'] ?? null) && trim($body['follow_up_status']) !== ''
            ? strtolower(trim($body['follow_up_status']))
            : 'open';
        $reminderDt = $this->parseDateTime($body['reminder_date'] ?? null);
        $isReminder = array_key_exists('is_reminder', $body) ? !empty($body['is_reminder']) : ($reminderDt !== null);

        if ($guestSchoolId === null && $schoolId !== null) {
            $psStmt = $this->pdo->prepare('SELECT guest_school_id FROM prime_schools WHERE school_id = :sid LIMIT 1');
            $psStmt->execute([':sid' => $schoolId]);
            $gsVal = $psStmt->fetchColumn();
            if ($gsVal === false) {
                throw new NotFoundException('School not found');
            }
            $guestSchoolId = (int) $gsVal;
        } elseif ($guestSchoolId !== null && $schoolId === null) {
            $psStmt = $this->pdo->prepare('SELECT school_id FROM prime_schools WHERE guest_school_id = :gsid LIMIT 1');
            $psStmt->execute([':gsid' => $guestSchoolId]);
            $sVal = $psStmt->fetchColumn();
            if ($sVal !== false) {
                $schoolId = (int) $sVal;
            }
        }

        $errors = [];
        if ($guestSchoolId === null) {
            $errors['guest_school_id'] = 'Either guest_school_id or school_id is required';
        }
        if ($title === '' || strlen($title) > 255) {
            $errors['title'] = 'title must be 1..255 characters';
        }
        if (!in_array($followUpStatus, ['open', 'in_progress', 'completed', 'dismissed'], true)) {
            $errors['follow_up_status'] = 'follow_up_status must be open, in_progress, completed, or dismissed';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $guestSchoolId */
        $gsChk = $this->pdo->prepare('SELECT guest_school_id FROM guest_schools WHERE guest_school_id = :id LIMIT 1');
        $gsChk->execute([':id' => $guestSchoolId]);
        if ($gsChk->fetchColumn() === false) {
            throw new NotFoundException('Guest school not found');
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO client_notes
                (guest_school_id, school_id, title, description, is_reminder, reminder_date, reminder_sent,
                 follow_up_status, is_deleted, created_by_user_prime_id, created_by_user_account_id,
                 created_by_user_sub_account_type, date_created, date_modified)
             VALUES
                (:gsid, :sid, :title, :desc, :rem, :rdt, 0, :fst, 0, :pid, :mid, "main_admin", NOW(6), NOW(6))'
        );
        $ins->bindValue(':gsid', $guestSchoolId, PDO::PARAM_INT);
        $ins->bindValue(':sid', $schoolId, $schoolId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':title', $title, PDO::PARAM_STR);
        $ins->bindValue(':desc', $description, PDO::PARAM_STR);
        $ins->bindValue(':rem', $isReminder ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':rdt', $reminderDt?->format('Y-m-d H:i:s.u'), $reminderDt === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':fst', $followUpStatus, PDO::PARAM_STR);
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':mid', $mainId, $mainId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->execute();
        $noteId = (int) $this->pdo->lastInsertId();

        return ['client_note' => $this->mapClientNoteRow($this->fetchClientNoteOrFail($noteId))];
    }

    /**
     * `PATCH /api/v1/admin/client-notes/{note_id}` (`Main` Super-Admin).
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateClientNote(AuthenticatedSession $session, int $noteId, array $body): array
    {
        $this->requireMainSuperAdmin($session);
        $existing = $this->fetchClientNoteOrFail($noteId);

        $title = array_key_exists('title', $body) && is_string($body['title']) ? trim($body['title']) : (string) ($existing['title'] ?? '');
        if ($title === '' || strlen($title) > 255) {
            throw new ValidationException(['title' => 'title must be 1..255 characters']);
        }
        $desc = array_key_exists('description', $body) && is_string($body['description'])
            ? trim($body['description'])
            : (string) ($existing['description'] ?? '');
        $fst = array_key_exists('follow_up_status', $body) && is_string($body['follow_up_status'])
            ? strtolower(trim($body['follow_up_status']))
            : (string) ($existing['follow_up_status'] ?? 'open');
        if (!in_array($fst, ['open', 'in_progress', 'completed', 'dismissed'], true)) {
            throw new ValidationException(['follow_up_status' => 'Invalid follow_up_status']);
        }
        $remSql = is_string($existing['reminder_date'] ?? null) ? $existing['reminder_date'] : null;
        if (array_key_exists('reminder_date', $body)) {
            if ($body['reminder_date'] === null || $body['reminder_date'] === '') {
                $remSql = null;
            } else {
                $dt = $this->parseDateTime($body['reminder_date']);
                if ($dt === null) {
                    throw new ValidationException(['reminder_date' => 'Invalid reminder_date']);
                }
                $remSql = $dt->format('Y-m-d H:i:s.u');
            }
        }
        $isReminder = array_key_exists('is_reminder', $body) ? (!empty($body['is_reminder']) ? 1 : 0) : ($remSql !== null ? 1 : 0);

        $upd = $this->pdo->prepare(
            'UPDATE client_notes
             SET title = :title,
                 description = :desc,
                 is_reminder = :rem,
                 reminder_date = :rdt,
                 follow_up_status = :fst,
                 date_modified = NOW(6)
             WHERE client_note_id = :id'
        );
        $upd->bindValue(':title', $title, PDO::PARAM_STR);
        $upd->bindValue(':desc', $desc, PDO::PARAM_STR);
        $upd->bindValue(':rem', $isReminder, PDO::PARAM_INT);
        $upd->bindValue(':rdt', $remSql, $remSql === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $upd->bindValue(':fst', $fst, PDO::PARAM_STR);
        $upd->bindValue(':id', $noteId, PDO::PARAM_INT);
        $upd->execute();

        return ['client_note' => $this->mapClientNoteRow($this->fetchClientNoteOrFail($noteId))];
    }

    /**
     * `DELETE /api/v1/admin/client-notes/{note_id}` (`Main` Super-Admin).
     *
     * @return array<string, mixed>
     */
    public function deleteClientNote(AuthenticatedSession $session, int $noteId): array
    {
        $this->requireMainSuperAdmin($session);
        $this->fetchClientNoteOrFail($noteId);

        $this->pdo->prepare('UPDATE client_notes SET is_deleted = 1, date_modified = NOW(6) WHERE client_note_id = :id')
            ->execute([':id' => $noteId]);

        return ['deleted' => true, 'client_note_id' => $noteId];
    }

    // =========================================================================
    // INTERNAL TRANSACTIONAL HELPERS & DMS `%PDF-1.4` GENERATOR
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    private function executeIdempotentFeeSettlement(
        int $schoolId,
        int $feeStudentId,
        string $method,
        ?float $overrideAmount,
        ?string $utrNumber,
        ?string $details,
        int $actorUserId,
        int $actorPrimeId,
        string $actorRole,
        ?int $actorEntityId,
        bool $manageTransaction = true,
        bool $trustLockedQuote = false
    ): array {
        $storedKeys = [];
        $ownTx = $manageTransaction && !$this->pdo->inTransaction();
        if ($ownTx) {
            $this->pdo->beginTransaction();
        }
        try {
            $lockStmt = $this->pdo->prepare(
                'SELECT fs.*,
                        COALESCE(f.title, "Student Fee") AS fee_title,
                        COALESCE(f.total_pre_tax, f.total_post_tax, 0) AS base_amount,
                        COALESCE(f.tax_rate, 0) AS tax_rate,
                        COALESCE(f.tax_amount, 0) AS tax_amount,
                        COALESCE(f.total_post_tax, 0) AS total_due,
                        COALESCE(f.has_late_fee, 0) AS has_late_fee,
                        COALESCE(f.late_fee, 0) AS fee_late_fee,
                        COALESCE(f.is_over_due, 0) AS fee_is_over_due,
                        f.date_expiry,
                        ps.roll_number, ps.school_student_reg_id, ps.school_class_id, ps.school_div_id,
                        TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
                 FROM fee_students fs
                 INNER JOIN fees f ON f.fee_id = fs.fee_id
                 INNER JOIN prime_students ps ON ps.student_id = fs.student_id
                 WHERE fs.fee_student_id = :id
                 LIMIT 1
                 FOR UPDATE'
            );
            $lockStmt->execute([':id' => $feeStudentId]);
            $row = $lockStmt->fetch(PDO::FETCH_ASSOC);

            if (!is_array($row) || (int) ($row['is_deleted'] ?? 0) === 1) {
                throw new NotFoundException('Fee record not found');
            }
            if ((int) $row['school_id'] !== $schoolId) {
                throw new ForbiddenException('forbidden_school_access', 'Fee record belongs to another school');
            }

            $cfChk = $this->pdo->prepare('SELECT cash_flow_id FROM cash_flow_fees WHERE fee_student_id = :id LIMIT 1');
            $cfChk->execute([':id' => $feeStudentId]);
            $existingCfVal = $cfChk->fetchColumn();
            $existingCfId = $existingCfVal !== false ? (int) $existingCfVal : null;
            $existingDocId = $row['receipt_document_id'] !== null ? (int) $row['receipt_document_id'] : null;

            if ((int) ($row['is_paid'] ?? 0) === 1 && $existingCfId !== null && $existingDocId !== null) {
                if ($ownTx) {
                    $this->pdo->commit();
                }
                return [
                    'idempotent_replay' => true,
                    'receipt_document_id' => $existingDocId,
                    'cash_flow_id' => $existingCfId,
                    'tax_80c_document_id' => null,
                    'tax_80c_auto_filed' => false,
                    'fee_student' => $this->mapFeeStudentRow($row),
                ];
            }

            $breakdown = $this->computeFeeStudentPayable($row);
            $expectedPaise = (int) round($breakdown['total_payable'] * 100);
            if ($overrideAmount !== null && !$trustLockedQuote) {
                $suppliedPaise = (int) round($overrideAmount * 100);
                if ($suppliedPaise <= 0 || $suppliedPaise !== $expectedPaise) {
                    throw new ValidationException([
                        'amount_paid' => sprintf(
                            'Settlement must match the exact balance due of INR %.2f',
                            $breakdown['total_payable']
                        ),
                    ]);
                }
            }
            $finalAmount = ($trustLockedQuote && $overrideAmount !== null && $overrideAmount > 0.0)
                ? round($overrideAmount, 2)
                : $breakdown['total_payable'];
            if ($finalAmount <= 0.0) {
                $finalAmount = max(1.0, (float) $row['total_due']);
            }
            $effectiveUtr = $utrNumber ?? (is_string($row['utr_number'] ?? null) && $row['utr_number'] !== '' ? $row['utr_number'] : null);
            $studentId = (int) $row['student_id'];
            $feeId = (int) $row['fee_id'];
            $studentName = trim((string) ($row['student_name'] ?? '')) ?: "Student #{$studentId}";
            $feeTitle = trim((string) ($row['fee_title'] ?? '')) ?: "Fee #{$feeId}";

            // 1. Idempotently record single cash_flow + cash_flow_fees entry
            if ($existingCfId === null) {
                $monthDate = (new DateTimeImmutable('first day of this month', new DateTimeZone('UTC')))->format('Y-m-d');
                $monthlyId = $this->ensureCashflowMonthlyId($schoolId, $monthDate);
                $cfTitle = "{$feeTitle} - {$studentName}";

                $insCf = $this->pdo->prepare(
                    'INSERT INTO cash_flow
                        (cash_flow_monthly_id, school_id, is_income, title, type, amount, notes, is_deleted,
                         created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                         date_created, date_modified)
                     VALUES
                        (:mid, :sid, 1, :title, "student_fee", :amt, :notes, 0,
                         :pid, :aid, :role, NOW(6), NOW(6))'
                );
                $insCf->bindValue(':mid', $monthlyId, PDO::PARAM_INT);
                $insCf->bindValue(':sid', $schoolId, PDO::PARAM_INT);
                $insCf->bindValue(':title', substr($cfTitle, 0, 255), PDO::PARAM_STR);
                $insCf->bindValue(':amt', $finalAmount);
                $insCf->bindValue(':notes', $details, $details === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
                $insCf->bindValue(':pid', $actorPrimeId, PDO::PARAM_INT);
                $insCf->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $insCf->bindValue(':role', $actorRole, PDO::PARAM_STR);
                $insCf->execute();
                $cashFlowId = (int) $this->pdo->lastInsertId();

                $this->pdo->prepare('INSERT INTO cash_flow_fees (cash_flow_id, fee_student_id) VALUES (:cfid, :fsid)')
                    ->execute([':cfid' => $cashFlowId, ':fsid' => $feeStudentId]);
            } else {
                $cashFlowId = $existingCfId;
            }

            // 2. Auto-generate `%PDF-1.4` Fee Receipt into DMS 2.0 (`accounts_finance`, linked to `fee` & `student`)
            if ($existingDocId === null) {
                $settings = $this->loadOrDefaultSchoolFinanceSettings($schoolId);
                $serialCode = sprintf('AYA-S%d-FEEREC-%s-%05d', $schoolId, date('Y'), $feeStudentId);
                $lines = [
                    "Student Name: {$studentName}   |   Registration No: " . (string) ($row['school_student_reg_id'] ?? "S-{$studentId}"),
                    "Fee Head: {$feeTitle} (Fee Bill #{$feeStudentId})",
                    'Merchant / Trust: ' . (string) $settings['merchant_name']
                        . ($settings['gstin'] !== null ? "   |   GSTIN: {$settings['gstin']}" : ''),
                    'Payment Mode: ' . strtoupper($method)
                        . ($effectiveUtr !== null ? "   |   NPCI UTR: {$effectiveUtr}" : ''),
                    '',
                    sprintf('Base Fee Amount: INR %s', number_format($breakdown['base_amount'], 2)),
                    sprintf('Tax (%s%%): INR %s', number_format($breakdown['tax_rate'], 2), number_format($breakdown['tax_amount'], 2)),
                    sprintf('Late Fee Applied: INR %s', number_format($breakdown['late_fee_amount'], 2)),
                    sprintf('TOTAL AMOUNT RECEIVED: INR %s', number_format($finalAmount, 2)),
                ];
                if ($details !== null && $details !== '') {
                    $lines[] = '';
                    $lines[] = "Remarks: {$details}";
                }

                [$receiptDocId, $sKey] = $this->createGeneratedDmsPdf(
                    schoolId: $schoolId,
                    folderId: $this->findDepartmentFolderId($schoolId, 'accounts_finance'),
                    schoolClassId: $row['school_class_id'] !== null ? (int) $row['school_class_id'] : null,
                    schoolDivId: $row['school_div_id'] !== null ? (int) $row['school_div_id'] : null,
                    docTitle: "Official Fee Receipt - {$feeTitle} ({$studentName})",
                    pdfHeading: 'OFFICIAL SCHOOL FEE PAYMENT RECEIPT',
                    category: 'fee_receipt',
                    visibilityScope: 'accounts_finance',
                    ownerEntityType: 'student',
                    ownerEntityId: $studentId,
                    serialCode: $serialCode,
                    bodyLines: $lines,
                    entityLinks: [
                        ['type' => 'fee', 'id' => $feeId],
                        ['type' => 'student', 'id' => $studentId],
                        ['type' => 'cash_flow', 'id' => $cashFlowId],
                    ],
                    actorUserId: $actorUserId,
                    actorPrimeId: $actorPrimeId,
                    actorRole: $actorRole
                );
                $storedKeys[] = $sKey;
            } else {
                $receiptDocId = $existingDocId;
            }

            $this->pdo->prepare('UPDATE cash_flow SET document_id = :did WHERE cash_flow_id = :cfid AND document_id IS NULL')
                ->execute([':did' => $receiptDocId, ':cfid' => $cashFlowId]);

            $upd = $this->pdo->prepare(
                'UPDATE fee_students
                 SET is_paid = 1,
                     payment_status = "paid",
                     amount_paid = :amt,
                     late_fee_applied = :late_applied,
                     collected_method = :method,
                     collected_method_details = :details,
                     utr_number = :utr,
                     collected_by_user_account_id = :aid,
                     collected_by_user_account_type = :role,
                     collected_by_user_prime_id = :pid,
                     reconciled_by_prime_id = :rpid,
                     reconciled_at = COALESCE(reconciled_at, NOW(6)),
                     reconciliation_note = :rnote,
                     receipt_document_id = :did,
                     date_paid = COALESCE(date_paid, NOW(6)),
                     date_modified = NOW(6)
                 WHERE fee_student_id = :id AND school_id = :sid'
            );
            $upd->bindValue(':amt', $finalAmount);
            $upd->bindValue(':late_applied', $breakdown['late_fee_applied'] ? 1 : 0, PDO::PARAM_INT);
            $upd->bindValue(':method', $method, PDO::PARAM_STR);
            $upd->bindValue(':details', $details, $details === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $upd->bindValue(':utr', $effectiveUtr, $effectiveUtr === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $upd->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $upd->bindValue(':role', $actorRole, PDO::PARAM_STR);
            $upd->bindValue(':pid', $actorPrimeId, PDO::PARAM_INT);
            $upd->bindValue(':rpid', $actorPrimeId, PDO::PARAM_INT);
            $upd->bindValue(':rnote', $details, $details === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $upd->bindValue(':did', $receiptDocId, PDO::PARAM_INT);
            $upd->bindValue(':id', $feeStudentId, PDO::PARAM_INT);
            $upd->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $upd->execute();

            if ($ownTx) {
                $this->pdo->commit();
            }
        } catch (Throwable $e) {
            if ($ownTx) {
                $this->pdo->rollBack();
            }
            foreach ($storedKeys as $k) {
                try {
                    $this->storage->delete($k);
                } catch (Throwable) {
                }
            }
            throw $e;
        }

        $tax80cDocId = null;
        $tax80cAutoFiled = false;
        $tax80c = $this->maybeAutoFileTuitionTax80c(
            schoolId: $schoolId,
            studentId: $studentId,
            studentName: $studentName,
            studentRegId: (string) ($row['school_student_reg_id'] ?? "S-{$studentId}"),
            schoolClassId: $row['school_class_id'] !== null ? (int) $row['school_class_id'] : null,
            schoolDivId: $row['school_div_id'] !== null ? (int) $row['school_div_id'] : null,
            actorUserId: $actorUserId,
            actorPrimeId: $actorPrimeId,
            actorRole: $actorRole
        );
        if ($tax80c !== null) {
            $tax80cDocId = $tax80c['document_id'];
            $tax80cAutoFiled = $tax80c['auto_filed'];
        }

        $updated = $this->fetchFeeStudentFullOrFail($feeStudentId, $schoolId);
        return [
            'idempotent_replay' => false,
            'receipt_document_id' => $receiptDocId,
            'cash_flow_id' => $cashFlowId,
            'tax_80c_document_id' => $tax80cDocId,
            'tax_80c_auto_filed' => $tax80cAutoFiled,
            'fee_student' => $this->mapFeeStudentRow($updated),
        ];
    }

    /**
     * Auto-file Section 80C Annual Tuition Fee Certificate when all student dues reach zero.
     *
     * @return array{document_id: int, auto_filed: bool}|null
     */
    private function maybeAutoFileTuitionTax80c(
        int $schoolId,
        int $studentId,
        string $studentName,
        string $studentRegId,
        ?int $schoolClassId,
        ?int $schoolDivId,
        int $actorUserId,
        int $actorPrimeId,
        string $actorRole
    ): ?array {
        $unpaidStmt = $this->pdo->prepare(
            'SELECT COUNT(*) FROM fee_students
             WHERE school_id = :sid AND student_id = :stid
               AND (is_deleted = 0 OR is_deleted IS NULL)
               AND COALESCE(is_paid, 0) = 0'
        );
        $unpaidStmt->execute([':sid' => $schoolId, ':stid' => $studentId]);
        if ((int) $unpaidStmt->fetchColumn() > 0) {
            return null;
        }

        $existingStmt = $this->pdo->prepare(
            'SELECT document_id FROM dms_documents
             WHERE school_id = :sid
               AND owner_entity_type = "student"
               AND owner_entity_id = :stid
               AND category = "tuition_tax_80c"
               AND is_deleted = 0
             LIMIT 1'
        );
        $existingStmt->execute([':sid' => $schoolId, ':stid' => $studentId]);
        if ($existingStmt->fetchColumn() !== false) {
            return null;
        }

        $sumStmt = $this->pdo->prepare(
            'SELECT COALESCE(SUM(amount_paid), 0) AS total_paid, COUNT(*) AS paid_count
             FROM fee_students
             WHERE school_id = :sid AND student_id = :stid
               AND (is_deleted = 0 OR is_deleted IS NULL)
               AND COALESCE(is_paid, 0) = 1'
        );
        $sumStmt->execute([':sid' => $schoolId, ':stid' => $studentId]);
        $agg = $sumStmt->fetch(PDO::FETCH_ASSOC);
        $totalPaid = is_array($agg) ? round((float) ($agg['total_paid'] ?? 0.0), 2) : 0.0;
        $paidCount = is_array($agg) ? (int) ($agg['paid_count'] ?? 0) : 0;
        if ($totalPaid <= 0.0) {
            return null;
        }

        $academicYear = '2026-27';
        $settings = $this->loadOrDefaultSchoolFinanceSettings($schoolId);
        $serialCode = sprintf('AYA-S%d-80C-%s-%05d', $schoolId, date('Y'), $studentId);
        $lines = [
            "Academic Year: {$academicYear}   |   Status: ALL DUES CLEARED",
            "Student Name: {$studentName}   |   Registration ID: {$studentRegId}",
            'Institution / Trust: ' . (string) $settings['merchant_name']
                . ($settings['gstin'] !== null ? "   |   GSTIN: {$settings['gstin']}" : ''),
            '',
            "Verified Fee Bills Settled: {$paidCount}",
            sprintf('Total Verified Tuition Paid: INR %s', number_format($totalPaid, 2)),
            '',
            'Certified annual tuition fee statement auto-filed under Income Tax Section 80C',
            'for academic year ' . $academicYear . '. Accessible directly in the Guardian Documents Vault.',
        ];

        $this->pdo->beginTransaction();
        try {
            [$taxDocId] = $this->createGeneratedDmsPdf(
                schoolId: $schoolId,
                folderId: $this->findDepartmentFolderId($schoolId, 'accounts_finance'),
                schoolClassId: $schoolClassId,
                schoolDivId: $schoolDivId,
                docTitle: "Annual Tuition Fee Tax (Section 80C) Certificate - {$studentName} ({$academicYear})",
                pdfHeading: 'ANNUAL TUITION FEE TAX (SECTION 80C) CERTIFICATE',
                category: 'tuition_tax_80c',
                visibilityScope: 'student',
                ownerEntityType: 'student',
                ownerEntityId: $studentId,
                serialCode: $serialCode,
                bodyLines: $lines,
                entityLinks: [
                    ['type' => 'student', 'id' => $studentId],
                ],
                actorUserId: $actorUserId,
                actorPrimeId: $actorPrimeId,
                actorRole: $actorRole
            );

            $seqStmt = $this->pdo->prepare(
                'SELECT COALESCE(MAX(sequence_number), 0) + 1
                 FROM dms_dispatch_register
                 WHERE school_id = :sid AND direction = "outward" AND academic_year = :ay'
            );
            $seqStmt->execute([':sid' => $schoolId, ':ay' => $academicYear]);
            $nextSeq = (int) $seqStmt->fetchColumn();
            $dispatchSerial = sprintf('AYA-S%d-OUT-%s-%04d', $schoolId, $academicYear, $nextSeq);

            $this->pdo->prepare(
                'INSERT INTO dms_dispatch_register
                    (school_id, direction, academic_year, sequence_number, serial_code, category,
                     subject, counterparty_name, counterparty_ref, document_id, assigned_to_prime_id,
                     due_date, status, created_by_prime_id, created_at, updated_at)
                 VALUES
                    (:sid, "outward", :ay, :seq, :serial, "certificate_issued",
                     :subj, :cp, :cpref, :did, NULL, NULL, "dispatched", :pid, NOW(6), NOW(6))'
            )->execute([
                ':sid' => $schoolId,
                ':ay' => $academicYear,
                ':seq' => $nextSeq,
                ':serial' => $dispatchSerial,
                ':subj' => substr("Annual Tuition Fee Tax (Section 80C) Certificate - {$serialCode}", 0, 255),
                ':cp' => substr($studentName, 0, 200),
                ':cpref' => $serialCode,
                ':did' => $taxDocId,
                ':pid' => $actorPrimeId,
            ]);

            $this->pdo->commit();
            return ['document_id' => $taxDocId, 'auto_filed' => true];
        } catch (Throwable) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            return null;
        }
    }

    /**
     * @param array<string, mixed> $billRow
     * @return array<string, mixed>
     */
    private function executeIdempotentSubscriptionBillSettlement(
        array $billRow,
        string $paymentMethod,
        ?string $utrNumber,
        ?string $notes,
        int $actorUserId,
        int $actorPrimeId,
        string $actorRole,
        ?int $actorEntityId
    ): array {
        $billId = (int) $billRow['subscription_bill_id'];
        $schoolId = (int) $billRow['school_id'];
        $storedKeys = [];

        $this->pdo->beginTransaction();
        try {
            $lockStmt = $this->pdo->prepare(
                'SELECT sb.*, sc.school_id, sp.plan_title AS billed_plan_title, sp.tax_rate AS billed_tax_rate
                 FROM subscription_bills sb
                 INNER JOIN subscription_clients sc ON sc.subscription_client_id = sb.subscription_client_id
                 LEFT JOIN subscription_plans sp ON sp.subscription_plan_id = sb.billed_subscription_plan_id
                 WHERE sb.subscription_bill_id = :id
                 LIMIT 1
                 FOR UPDATE'
            );
            $lockStmt->execute([':id' => $billId]);
            $locked = $lockStmt->fetch(PDO::FETCH_ASSOC);
            if (!is_array($locked)) {
                throw new NotFoundException('Subscription bill not found');
            }

            $existingDocId = $locked['receipt_document_id'] !== null ? (int) $locked['receipt_document_id'] : null;
            if ((int) ($locked['is_paid'] ?? 0) === 1 && $existingDocId !== null) {
                $this->pdo->commit();
                return [
                    'idempotent_replay' => true,
                    'receipt_document_id' => $existingDocId,
                    'bill' => $this->mapSubscriptionBillRow($locked),
                ];
            }

            [$platformUpiId, $platformGstin] = $this->loadPlatformBillingVars();
            $preTax = round((float) ($locked['total_bill_pre_tax'] ?? 0), 2);
            $taxAmt = round((float) ($locked['taxed_amount'] ?? 0), 2);
            $postTax = round((float) ($locked['total_bill_post_tax'] ?? ($preTax + $taxAmt)), 2);
            $effectiveUtr = $utrNumber ?? (is_string($locked['utr_number'] ?? null) && $locked['utr_number'] !== '' ? $locked['utr_number'] : null);

            if ($existingDocId === null) {
                $serialCode = sprintf('AYA-SAAS-INV-%s-%04d', date('Y'), $billId);
                $lines = [
                    'Billed Institution: ' . $this->fetchSchoolTitle($schoolId) . " (School #{$schoolId})",
                    'SaaS Subscription Plan: ' . (string) ($locked['billed_plan_title'] ?? 'Aya Campus Plan'),
                    'Invoice Title: ' . (string) ($locked['bill_title'] ?? "SaaS Invoice #{$billId}"),
                    "Platform Merchant: Aya Education Platform   |   GSTIN: {$platformGstin}   |   UPI: {$platformUpiId}",
                    'Settlement Method: ' . strtoupper($paymentMethod)
                        . ($effectiveUtr !== null ? "   |   NPCI UTR: {$effectiveUtr}" : ''),
                    '',
                    sprintf('Active Student Seats Billed: %d', (int) ($locked['pre_paid_number_of_students'] ?? 0)),
                    sprintf('Taxable Subtotal: INR %s', number_format($preTax, 2)),
                    sprintf('GST (%s%%): INR %s', number_format((float) ($locked['billed_tax_rate'] ?? 18.0), 2), number_format($taxAmt, 2)),
                    sprintf('TOTAL INVOICE PAID: INR %s', number_format($postTax, 2)),
                ];
                if ($notes !== null) {
                    $lines[] = '';
                    $lines[] = "Notes: {$notes}";
                }

                [$receiptDocId, $sKey] = $this->createGeneratedDmsPdf(
                    schoolId: $schoolId,
                    folderId: $this->findDepartmentFolderId($schoolId, 'accounts_finance'),
                    schoolClassId: null,
                    schoolDivId: null,
                    docTitle: 'Aya SaaS Tax Invoice Receipt - ' . (string) ($locked['bill_title'] ?? "#{$billId}"),
                    pdfHeading: 'AYA PLATFORM SAAS TAX INVOICE & RECEIPT',
                    category: 'subscription_invoice',
                    visibilityScope: 'accounts_finance',
                    ownerEntityType: 'school',
                    ownerEntityId: $schoolId,
                    serialCode: $serialCode,
                    bodyLines: $lines,
                    entityLinks: [['type' => 'school', 'id' => $schoolId]],
                    actorUserId: $actorUserId,
                    actorPrimeId: $actorPrimeId,
                    actorRole: $actorRole
                );
                $storedKeys[] = $sKey;
            } else {
                $receiptDocId = $existingDocId;
            }

            $upd = $this->pdo->prepare(
                'UPDATE subscription_bills
                 SET is_paid = 1,
                     payment_status = "paid",
                     is_overdue = 0,
                     utr_number = :utr,
                     receipt_document_id = :did,
                     date_modified = NOW(6)
                 WHERE subscription_bill_id = :id'
            );
            $upd->bindValue(':utr', $effectiveUtr, $effectiveUtr === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $upd->bindValue(':did', $receiptDocId, PDO::PARAM_INT);
            $upd->bindValue(':id', $billId, PDO::PARAM_INT);
            $upd->execute();

            $paidChk = $this->pdo->prepare('SELECT subscription_bill_paid_id FROM subscription_bill_paid WHERE subscription_bill_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
            $paidChk->execute([':id' => $billId]);
            if ($paidChk->fetchColumn() === false) {
                $insPaid = $this->pdo->prepare(
                    'INSERT INTO subscription_bill_paid
                        (subscription_bill_id, collected_by_user_prime_id, collected_by_user_account_id,
                         collected_by_user_sub_account_type, collected_method, collected_method_details, is_deleted, date_paid)
                     VALUES
                        (:bid, :pid, :aid, :role, :method, :details, 0, NOW(6))'
                );
                $insPaid->bindValue(':bid', $billId, PDO::PARAM_INT);
                $insPaid->bindValue(':pid', $actorPrimeId, PDO::PARAM_INT);
                $insPaid->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $insPaid->bindValue(':role', $actorRole, PDO::PARAM_STR);
                $insPaid->bindValue(':method', $paymentMethod, PDO::PARAM_STR);
                $insPaid->bindValue(
                    ':details',
                    $notes ?? ($effectiveUtr !== null ? "UTR {$effectiveUtr}" : 'Manual SaaS Settlement'),
                    PDO::PARAM_STR
                );
                $insPaid->execute();
            }

            $this->pdo->prepare(
                'UPDATE subscription_clients
                 SET is_active = 1,
                     current_subscription_plan_id = :plid,
                     running_subscription_bill_id = :bid,
                     date_modified = NOW(6)
                 WHERE subscription_client_id = :cid'
            )->execute([
                ':plid' => (int) $locked['billed_subscription_plan_id'],
                ':bid' => $billId,
                ':cid' => (int) $locked['subscription_client_id'],
            ]);

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            foreach ($storedKeys as $k) {
                try {
                    $this->storage->delete($k);
                } catch (Throwable) {
                }
            }
            throw $e;
        }

        $reloaded = $this->fetchSubscriptionBillFullOrFail($billId);
        return [
            'idempotent_replay' => false,
            'receipt_document_id' => $receiptDocId,
            'bill' => $this->mapSubscriptionBillRow($reloaded),
        ];
    }

    /**
     * @param list<string> $bodyLines
     * @param list<array{type: string, id: int}> $entityLinks
     * @return array{0: int, 1: string}
     */
    private function createGeneratedDmsPdf(
        int $schoolId,
        ?int $folderId,
        ?int $schoolClassId,
        ?int $schoolDivId,
        string $docTitle,
        string $pdfHeading,
        string $category,
        string $visibilityScope,
        string $ownerEntityType,
        int $ownerEntityId,
        string $serialCode,
        array $bodyLines,
        array $entityLinks,
        int $actorUserId,
        int $actorPrimeId,
        string $actorRole
    ): array {
        $schoolStmt = $this->pdo->prepare(
            'SELECT COALESCE(gs.title, CONCAT("Aya School #", ps.school_id)) AS title,
                    COALESCE(gs.address, "Official Campus Record - Aya Unified DMS 2.0") AS address
             FROM prime_schools ps
             LEFT JOIN guest_schools gs ON gs.guest_school_id = ps.guest_school_id
             WHERE ps.school_id = :sid LIMIT 1'
        );
        $schoolStmt->execute([':sid' => $schoolId]);
        $sInfo = $schoolStmt->fetch(PDO::FETCH_ASSOC);
        $schoolName = is_array($sInfo) ? (string) $sInfo['title'] : "Aya School #{$schoolId}";
        $schoolAddr = is_array($sInfo) ? (string) $sInfo['address'] : 'Official Campus Record';

        $verificationToken = bin2hex(random_bytes(16));
        $verificationUrl = $this->config->publicBaseUrl . "/api/v1/dms/verify/{$verificationToken}";
        $issuedDisplay = (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format('Y-m-d H:i:s \U\T\C');

        $pdfBytes = PdfDocumentWriter::renderOfficialRecord(
            schoolName: $schoolName,
            schoolAddress: $schoolAddr,
            documentTitle: $pdfHeading,
            copyBadge: 'ORIGINAL',
            serialCode: $serialCode,
            issuedAtDisplay: $issuedDisplay,
            bodyLines: $bodyLines,
            verificationUrl: $verificationUrl,
            verificationToken: $verificationToken
        );
        $byteSize = strlen($pdfBytes);
        $sha256 = hash('sha256', $pdfBytes);

        $insDoc = $this->pdo->prepare(
            'INSERT INTO dms_documents
                (school_id, folder_id, school_class_id, school_div_id, title, description, category, visibility_scope,
                 owner_entity_type, owner_entity_id, verification_status, verified_by_prime_id, verified_at,
                 current_version_id, version_count, created_by_user_id, created_by_prime_id, created_by_role,
                 is_deleted, created_at, updated_at)
             VALUES
                (:sid, :fid, :cid, :did, :title, :desc, :cat, :vis,
                 :otype, :oid, "verified", :vby, NOW(6),
                 NULL, 1, :uid, :pid, :role,
                 0, NOW(6), NOW(6))'
        );
        $insDoc->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $insDoc->bindValue(':fid', $folderId, $folderId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $insDoc->bindValue(':cid', $schoolClassId, $schoolClassId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $insDoc->bindValue(':did', $schoolDivId, $schoolDivId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $insDoc->bindValue(':title', substr($docTitle, 0, 255), PDO::PARAM_STR);
        $insDoc->bindValue(':desc', "Auto-generated ORIGINAL ({$serialCode})", PDO::PARAM_STR);
        $insDoc->bindValue(':cat', $category, PDO::PARAM_STR);
        $insDoc->bindValue(':vis', $visibilityScope, PDO::PARAM_STR);
        $insDoc->bindValue(':otype', $ownerEntityType, PDO::PARAM_STR);
        $insDoc->bindValue(':oid', $ownerEntityId, PDO::PARAM_INT);
        $insDoc->bindValue(':vby', $actorPrimeId, PDO::PARAM_INT);
        $insDoc->bindValue(':uid', $actorUserId, PDO::PARAM_INT);
        $insDoc->bindValue(':pid', $actorPrimeId, PDO::PARAM_INT);
        $insDoc->bindValue(':role', $actorRole, PDO::PARAM_STR);
        $insDoc->execute();
        $documentId = (int) $this->pdo->lastInsertId();

        $storageKey = sprintf('schools/%d/docs/%d/v1_%s.pdf', $schoolId, $documentId, bin2hex(random_bytes(8)));
        $memStream = fopen('php://temp', 'w+b');
        if (!is_resource($memStream)) {
            throw new RuntimeException('Failed to allocate temporary PDF stream');
        }
        try {
            fwrite($memStream, $pdfBytes);
            rewind($memStream);
            $this->storage->putStream($storageKey, $memStream, $byteSize, 'application/pdf');
        } finally {
            fclose($memStream);
        }

        $origFilename = strtolower(preg_replace('/[^A-Za-z0-9-]+/', '-', $serialCode) ?: 'receipt') . '.pdf';
        $insVer = $this->pdo->prepare(
            'INSERT INTO dms_document_versions
                (document_id, school_id, version_number, storage_driver, storage_key, original_filename,
                 mime_type, byte_size, sha256_checksum, uploaded_by_user_id, uploaded_by_prime_id, created_at)
             VALUES
                (:did, :sid, 1, :drv, :skey, :fname, "application/pdf", :bsize, :sha, :uid, :pid, NOW(6))'
        );
        $insVer->execute([
            ':did' => $documentId,
            ':sid' => $schoolId,
            ':drv' => $this->storage->driverName(),
            ':skey' => $storageKey,
            ':fname' => $origFilename,
            ':bsize' => $byteSize,
            ':sha' => $sha256,
            ':uid' => $actorUserId,
            ':pid' => $actorPrimeId,
        ]);
        $versionId = (int) $this->pdo->lastInsertId();

        $this->pdo->prepare('UPDATE dms_documents SET current_version_id = :vid WHERE document_id = :did')
            ->execute([':vid' => $versionId, ':did' => $documentId]);

        foreach ($entityLinks as $lnk) {
            $this->linkDmsEntity($schoolId, $documentId, $lnk['type'], $lnk['id'], $actorPrimeId);
        }

        $uniqueSerial = $serialCode . '-' . strtoupper(bin2hex(random_bytes(2)));
        $this->pdo->prepare(
            'INSERT INTO dms_generated_records
                (school_id, template_type, target_entity_type, target_entity_id, issuance_number, is_duplicate_copy,
                 serial_code, verification_token, document_id, payload_json, generated_by_prime_id, created_at)
             VALUES
                (:sid, :tpl, :etype, :eid, 1, 0, :serial, :vtok, :did, :pjson, :pid, NOW(6))'
        )->execute([
            ':sid' => $schoolId,
            ':tpl' => $category,
            ':etype' => $ownerEntityType,
            ':eid' => $ownerEntityId,
            ':serial' => substr($uniqueSerial, 0, 64),
            ':vtok' => $verificationToken,
            ':did' => $documentId,
            ':pjson' => json_encode(['serial_code' => $uniqueSerial, 'title' => $docTitle], JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR),
            ':pid' => $actorPrimeId,
        ]);

        $this->pdo->prepare(
            'INSERT INTO dms_audit_logs
                (school_id, document_id, version_id, actor_user_id, actor_prime_id, actor_role, action, detail_json, created_at)
             VALUES
                (:sid, :did, :vid, :uid, :pid, :role, "generate_record", :djson, NOW(6))'
        )->execute([
            ':sid' => $schoolId,
            ':did' => $documentId,
            ':vid' => $versionId,
            ':uid' => $actorUserId,
            ':pid' => $actorPrimeId,
            ':role' => $actorRole,
            ':djson' => json_encode(['serial_code' => $serialCode, 'category' => $category], JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR),
        ]);

        return [$documentId, $storageKey];
    }

    /**
     * @return array<string, mixed>
     */
    private function generateSchoolSubscriptionInvoice(
        int $planId,
        int $schoolId,
        int $studentCount,
        ?string $customTitle,
        ?int $mainId
    ): array {
        $plan = $this->fetchSubscriptionPlanOrFail($planId);
        $schoolTitle = $this->fetchSchoolTitle($schoolId);

        $scStmt = $this->pdo->prepare('SELECT subscription_client_id FROM subscription_clients WHERE school_id = :sid LIMIT 1');
        $scStmt->execute([':sid' => $schoolId]);
        $scVal = $scStmt->fetchColumn();

        if ($scVal === false) {
            $admStmt = $this->pdo->prepare('SELECT school_admin_id FROM prime_school_admin WHERE school_id = :sid ORDER BY school_admin_id ASC LIMIT 1');
            $admStmt->execute([':sid' => $schoolId]);
            $admId = (int) ($admStmt->fetchColumn() ?: 5001);
            $effMainId = $mainId ?? 1;

            $this->pdo->prepare(
                'INSERT INTO subscription_clients
                    (school_id, is_active, current_subscription_plan_id, running_subscription_bill_id,
                     main_school_admin_id, handler_main_id, created_by_main_id, date_created, date_modified, date_activated)
                 VALUES
                    (:sid, 1, :plid, 0, :admid, :mid1, :mid2, NOW(6), NOW(6), NOW(6))'
            )->execute([
                ':sid' => $schoolId,
                ':plid' => $planId,
                ':admid' => $admId,
                ':mid1' => $effMainId,
                ':mid2' => $effMainId,
            ]);
            $clientId = (int) $this->pdo->lastInsertId();
        } else {
            $clientId = (int) $scVal;
        }

        $cps = (float) ($plan['charge_per_student'] ?? 15.0);
        $taxRate = (float) ($plan['tax_rate'] ?? 18.0);
        $days = (int) ($plan['number_of_days'] ?? 365);
        $grace = (int) ($plan['number_of_grace_days'] ?? 14);
        $preTax = round($cps * $studentCount, 2);
        $taxAmt = round($preTax * ($taxRate / 100.0), 2);
        $postTax = round($preTax + $taxAmt, 2);
        $billTitle = $customTitle ?? "{$schoolTitle} - {$plan['plan_title']} ({$studentCount} Seats)";

        $now = new DateTimeImmutable('now', new DateTimeZone('UTC'));
        $exp = $now->modify("+{$days} days");
        $gexp = $exp->modify("+{$grace} days");

        $ins = $this->pdo->prepare(
            'INSERT INTO subscription_bills
                (bill_title, billed_subscription_plan_id, subscription_client_id, pre_paid_number_of_students,
                 charge_for_active_students, charge_for_sms_sent, total_bill_pre_tax, taxed_amount, total_bill_post_tax,
                 number_of_plan_days_left, number_of_grace_days_left, is_paid, payment_status, is_active, is_overdue,
                 is_on_grace, is_bill_final, is_deleted, date_of_commencement, date_of_expiry, date_of_grace_expiry,
                 date_created, date_modified)
             VALUES
                (:title, :plid, :cid, :seats, :pre1, 0.00, :pre2, :tax, :post, :days, :grace, 0, "pending",
                 1, 0, 0, 1, 0, :cdate, :edate, :gdate, NOW(6), NOW(6))'
        );
        $ins->execute([
            ':title' => substr($billTitle, 0, 150),
            ':plid' => $planId,
            ':cid' => $clientId,
            ':seats' => $studentCount,
            ':pre1' => $preTax,
            ':pre2' => $preTax,
            ':tax' => $taxAmt,
            ':post' => $postTax,
            ':days' => $days,
            ':grace' => $grace,
            ':cdate' => $now->format('Y-m-d H:i:s.u'),
            ':edate' => $exp->format('Y-m-d H:i:s.u'),
            ':gdate' => $gexp->format('Y-m-d H:i:s.u'),
        ]);
        $billId = (int) $this->pdo->lastInsertId();

        return $this->mapSubscriptionBillRow($this->fetchSubscriptionBillFullOrFail($billId));
    }

    private function assertUtrNotDuplicate(string $utr, ?int $ignoreFeeStudentId, ?int $ignoreSubscriptionBillId): void
    {
        $fsSql = 'SELECT fee_student_id FROM fee_students WHERE utr_number = :utr';
        $fsParams = [':utr' => $utr];
        if ($ignoreFeeStudentId !== null) {
            $fsSql .= ' AND fee_student_id != :id';
            $fsParams[':id'] = $ignoreFeeStudentId;
        }
        $fsSql .= ' LIMIT 1';
        $fsStmt = $this->pdo->prepare($fsSql);
        $fsStmt->execute($fsParams);
        if ($fsStmt->fetchColumn() !== false) {
            throw new ConflictException('duplicate_utr', 'This 12-digit NPCI UTR has already been submitted on another fee bill');
        }

        $sbSql = 'SELECT subscription_bill_id FROM subscription_bills WHERE utr_number = :utr';
        $sbParams = [':utr' => $utr];
        if ($ignoreSubscriptionBillId !== null) {
            $sbSql .= ' AND subscription_bill_id != :id';
            $sbParams[':id'] = $ignoreSubscriptionBillId;
        }
        $sbSql .= ' LIMIT 1';
        $sbStmt = $this->pdo->prepare($sbSql);
        $sbStmt->execute($sbParams);
        if ($sbStmt->fetchColumn() !== false) {
            throw new ConflictException('duplicate_utr', 'This 12-digit NPCI UTR has already been submitted on another SaaS subscription bill');
        }
    }

    /**
     * @param array<string, mixed> $payload
     */
    private function recordWebhookEvent(
        string $eventId,
        string $targetType,
        int $targetId,
        float $amount,
        ?string $utrOrRef,
        ?int $receiptDocId,
        array $payload
    ): void {
        $ins = $this->pdo->prepare(
            'INSERT IGNORE INTO aya_payment_webhook_events
                (event_id, target_type, target_id, amount, utr_or_ref, receipt_document_id, payload_json, processed_at)
             VALUES
                (:eid, :ttype, :tid, :amt, :ref, :did, :pjson, NOW(6))'
        );
        $ins->bindValue(':eid', $eventId, PDO::PARAM_STR);
        $ins->bindValue(':ttype', $targetType, PDO::PARAM_STR);
        $ins->bindValue(':tid', $targetId, PDO::PARAM_INT);
        $ins->bindValue(':amt', round($amount, 2));
        $ins->bindValue(':ref', $utrOrRef, $utrOrRef === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':did', $receiptDocId, $receiptDocId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':pjson', json_encode($payload, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR), PDO::PARAM_STR);
        $ins->execute();
    }

    /**
     * @return array<string, mixed>
     */
    private function loadOrDefaultSchoolFinanceSettings(int $schoolId): array
    {
        $stmt = $this->pdo->prepare('SELECT * FROM aya_school_finance_settings WHERE school_id = :sid LIMIT 1');
        $stmt->execute([':sid' => $schoolId]);
        $r = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($r)) {
            $title = $this->fetchSchoolTitle($schoolId);
            return [
                'receiver_upi_id' => "school{$schoolId}@upi",
                'merchant_name' => $title,
                'gstin' => null,
                'default_tax_rate' => 0.0,
                'default_tax_title' => 'Education Exempt',
                'late_fee_grace_days' => 7,
                'late_fee_flat_amount' => 250.0,
                'late_fee_rules' => [
                    'mode' => 'flat_after_expiry',
                    'grace_days' => 7,
                    'flat_amount' => 250.0,
                    'currency' => 'INR',
                ],
            ];
        }

        $rules = is_string($r['late_fee_rules_json'] ?? null) ? json_decode($r['late_fee_rules_json'], true) : null;
        return [
            'receiver_upi_id' => (string) $r['receiver_upi_id'],
            'merchant_name' => (string) $r['merchant_name'],
            'gstin' => is_string($r['gstin'] ?? null) && $r['gstin'] !== '' ? $r['gstin'] : null,
            'default_tax_rate' => round((float) $r['default_tax_rate'], 2),
            'default_tax_title' => (string) $r['default_tax_title'],
            'late_fee_grace_days' => (int) $r['late_fee_grace_days'],
            'late_fee_flat_amount' => round((float) $r['late_fee_flat_amount'], 2),
            'late_fee_rules' => is_array($rules) ? $rules : [
                'mode' => 'flat_after_expiry',
                'grace_days' => (int) $r['late_fee_grace_days'],
                'flat_amount' => round((float) $r['late_fee_flat_amount'], 2),
                'currency' => 'INR',
            ],
        ];
    }

    /**
     * @param array<string, mixed> $row
     * @return array{base_amount: float, tax_rate: float, tax_amount: float, late_fee_applied: bool, late_fee_amount: float, total_payable: float}
     */
    private function computeFeeStudentPayable(array $row): array
    {
        $base = round((float) ($row['base_amount'] ?? ($row['total_due'] ?? 0)), 2);
        $taxRate = round((float) ($row['tax_rate'] ?? 0), 2);
        $taxAmount = round((float) ($row['tax_amount'] ?? 0), 2);
        if ($base <= 0.0 && (float) ($row['total_due'] ?? 0) > 0.0) {
            $base = round((float) $row['total_due'] - $taxAmount, 2);
        }
        if ($taxAmount <= 0.0 && $taxRate > 0.0) {
            $taxAmount = round($base * ($taxRate / 100.0), 2);
        }

        $hasLate = (int) ($row['has_late_fee'] ?? 0) === 1;
        $feeLateAmt = round((float) ($row['fee_late_fee'] ?? 0), 2);
        $isExpired = false;
        if (is_string($row['date_expiry'] ?? null) && $row['date_expiry'] !== '') {
            $expDt = $this->parseDateTime($row['date_expiry']);
            if ($expDt !== null && $expDt < new DateTimeImmutable('now', new DateTimeZone('UTC'))) {
                $isExpired = true;
            }
        }
        $lateApplied = (int) ($row['late_fee_applied'] ?? 0) === 1
            || ($hasLate && $feeLateAmt > 0.0 && ((int) ($row['fee_is_over_due'] ?? 0) === 1 || $isExpired));
        $lateFeeAmt = $lateApplied ? $feeLateAmt : 0.0;

        $totalPayable = round($base + $taxAmount + $lateFeeAmt, 2);
        return [
            'base_amount' => $base,
            'tax_rate' => $taxRate,
            'tax_amount' => $taxAmount,
            'late_fee_applied' => $lateApplied,
            'late_fee_amount' => $lateFeeAmt,
            'total_payable' => $totalPayable,
        ];
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function mapFeePlanRow(array $r): array
    {
        return [
            'fee_plan_id' => (int) $r['prime_school_fee_plan_id'],
            'prime_school_fee_plan_id' => (int) $r['prime_school_fee_plan_id'],
            'school_id' => (int) $r['school_id'],
            'course_year_id' => $r['course_year_id'] !== null ? (int) $r['course_year_id'] : null,
            'course_year_title' => is_string($r['course_year_title'] ?? null) ? $r['course_year_title'] : null,
            'school_class_id' => $r['school_class_id'] !== null ? (int) $r['school_class_id'] : null,
            'class_name' => is_string($r['class_name'] ?? null) ? $r['class_name'] : null,
            'plan_title' => (string) ($r['plan_title'] ?? ''),
            'plan_description' => (string) ($r['plan_description'] ?? ''),
            'is_public' => (int) ($r['is_public'] ?? 0) === 1,
            'has_installments' => (int) ($r['has_installments'] ?? 0) === 1,
            'number_of_installments' => (int) ($r['number_of_installments'] ?? 1),
            'number_of_days_between_installments' => (int) ($r['number_of_days_between_installments'] ?? 0),
            'total_pre_tax_cost' => round((float) ($r['total_pre_tax_cost'] ?? 0), 2),
            'tax_rate' => round((float) ($r['tax_rate'] ?? 0), 2),
            'tax_title' => (string) ($r['tax_title'] ?? 'Education Exempt'),
            'tax_cost' => round((float) ($r['tax_cost'] ?? 0), 2),
            'total_post_tax' => round((float) ($r['total_post_tax'] ?? 0), 2),
            'late_fee_amount' => round((float) ($r['late_fee_amount'] ?? 0), 2),
        ];
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function mapFeeRow(array $r): array
    {
        $items = is_string($r['line_items_json'] ?? null) ? json_decode($r['line_items_json'], true) : null;
        return [
            'fee_id' => (int) $r['fee_id'],
            'school_id' => (int) $r['school_id'],
            'fee_plan_id' => isset($r['fee_plan_id']) ? (int) $r['fee_plan_id'] : null,
            'course_year_id' => isset($r['course_year_id']) ? (int) $r['course_year_id'] : null,
            'school_class_id' => isset($r['school_class_id']) ? (int) $r['school_class_id'] : null,
            'school_div_id' => isset($r['school_div_id']) ? (int) $r['school_div_id'] : null,
            'fee_type' => (string) $r['fee_type'],
            'title' => (string) $r['title'],
            'description' => (string) $r['description'],
            'line_items' => is_array($items) ? $items : [],
            'has_late_fee' => (int) $r['has_late_fee'] === 1,
            'late_fee' => round((float) $r['late_fee'], 2),
            'total_pre_tax' => round((float) $r['total_pre_tax'], 2),
            'tax_rate' => round((float) $r['tax_rate'], 2),
            'tax_title' => (string) ($r['tax_title'] ?? 'Education Exempt'),
            'tax_amount' => round((float) $r['tax_amount'], 2),
            'total_post_tax' => round((float) $r['total_post_tax'], 2),
            'is_live' => (int) $r['is_live'] === 1,
            'is_over_due' => (int) $r['is_over_due'] === 1,
            'is_compulsory' => (int) $r['is_compulsory'] === 1,
            'date_expiry' => $this->formatIsoUtc(is_string($r['date_expiry'] ?? null) ? $r['date_expiry'] : null),
        ];
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function mapFeeStudentRow(array $r): array
    {
        $breakdown = $this->computeFeeStudentPayable($r);
        $status = $this->effectiveFeePaymentStatus($r);
        $receiptDocId = ($status === 'paid' && isset($r['receipt_document_id'])) ? (int) $r['receipt_document_id'] : null;

        return [
            'fee_student_id' => (int) $r['fee_student_id'],
            'fee_id' => (int) $r['fee_id'],
            'school_id' => (int) $r['school_id'],
            'student_id' => (int) $r['student_id'],
            'student_name' => trim((string) ($r['student_name'] ?? '')),
            'roll_number' => $r['roll_number'] !== null ? (int) $r['roll_number'] : null,
            'fee_title' => (string) $r['fee_title'],
            'base_amount' => $breakdown['base_amount'],
            'tax_rate' => $breakdown['tax_rate'],
            'tax_amount' => $breakdown['tax_amount'],
            'late_fee_applied' => $breakdown['late_fee_applied'],
            'late_fee_amount' => $breakdown['late_fee_amount'],
            'total_due' => round((float) $r['total_due'], 2),
            'total_payable' => $breakdown['total_payable'],
            'amount_paid' => round((float) ($r['amount_paid'] ?? 0), 2),
            'is_paid' => (int) ($r['is_paid'] ?? 0) === 1,
            'payment_status' => $status,
            'collected_method' => is_string($r['collected_method'] ?? null) ? $r['collected_method'] : null,
            'details' => is_string($r['collected_method_details'] ?? null) ? $r['collected_method_details'] : null,
            'utr_number' => is_string($r['utr_number'] ?? null) ? $r['utr_number'] : null,
            'upi_txn_ref' => is_string($r['upi_txn_ref'] ?? null) ? $r['upi_txn_ref'] : null,
            'utr_submitted_at' => $this->formatIsoUtc(is_string($r['utr_submitted_at'] ?? null) ? $r['utr_submitted_at'] : null),
            'reconciled_at' => $this->formatIsoUtc(is_string($r['reconciled_at'] ?? null) ? $r['reconciled_at'] : null),
            'reconciliation_note' => is_string($r['reconciliation_note'] ?? null) ? $r['reconciliation_note'] : null,
            'receipt_document_id' => $receiptDocId,
            'receipt_preview_url' => $receiptDocId !== null ? "/api/v1/dms/documents/{$receiptDocId}/preview" : null,
            'date_paid' => $this->formatIsoUtc(is_string($r['date_paid'] ?? null) ? $r['date_paid'] : null),
            'date_expiry' => $this->formatIsoUtc(is_string($r['date_expiry'] ?? null) ? $r['date_expiry'] : null),
        ];
    }

    /**
     * @param array<string, mixed> $r
     */
    private function effectiveFeePaymentStatus(array $r): string
    {
        if ((int) ($r['is_paid'] ?? 0) === 1) {
            return 'paid';
        }
        $st = is_string($r['payment_status'] ?? null) ? $r['payment_status'] : 'pending';
        return $st === 'paid' ? 'pending' : $st;
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function mapSalaryPackageRow(array $r): array
    {
        $earn = is_string($r['earnings_json'] ?? null) ? json_decode($r['earnings_json'], true) : [];
        $ded = is_string($r['deductions_json'] ?? null) ? json_decode($r['deductions_json'], true) : [];
        return [
            'package_id' => (int) $r['package_id'],
            'school_id' => (int) $r['school_id'],
            'employee_id' => $r['employee_id'] !== null ? (int) $r['employee_id'] : null,
            'employee_reg_id' => is_string($r['employee_reg_id'] ?? null) ? $r['employee_reg_id'] : null,
            'employee_name' => is_string($r['employee_name'] ?? null) && trim($r['employee_name']) !== '' ? trim($r['employee_name']) : null,
            'title' => (string) $r['title'],
            'role_band' => (string) $r['role_band'],
            'base_salary' => round((float) $r['base_salary'], 2),
            'earnings' => is_array($earn) ? $earn : [],
            'deductions' => is_array($ded) ? $ded : [],
            'gross_earnings' => round((float) $r['gross_earnings'], 2),
            'total_deductions' => round((float) $r['total_deductions'], 2),
            'net_salary' => round((float) $r['net_salary'], 2),
            'is_active' => (int) $r['is_active'] === 1,
        ];
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function mapEmployeeSalaryRow(array $r): array
    {
        $earn = is_string($r['earnings_breakdown_json'] ?? null) ? json_decode($r['earnings_breakdown_json'], true) : [];
        $ded = is_string($r['deductions_breakdown_json'] ?? null) ? json_decode($r['deductions_breakdown_json'], true) : [];
        $receiptId = $r['receipt_document_id'] !== null ? (int) $r['receipt_document_id'] : null;

        return [
            'employee_salary_id' => (int) $r['salary_id'],
            'salary_id' => (int) $r['salary_id'],
            'salary_month_id' => (int) $r['salary_month_id'],
            'month' => (string) $r['month_code'],
            'employee_id' => (int) $r['employee_id'],
            'employee_prime_id' => (int) $r['user_prime_id'],
            'employee_reg_id' => (string) $r['employee_reg_id'],
            'employee_name' => trim((string) ($r['employee_name'] ?? '')),
            'sub_role' => is_string($r['user_sub_account_type'] ?? null) ? $r['user_sub_account_type'] : null,
            'package_id' => $r['package_id'] !== null ? (int) $r['package_id'] : null,
            'base_salary' => round((float) ($r['base_salary'] ?? 0), 2),
            'earnings' => round((float) $r['earnings'], 2),
            'earnings_breakdown' => is_array($earn) ? $earn : [],
            'deductions' => round((float) $r['deducations'], 2),
            'deductions_breakdown' => is_array($ded) ? $ded : [],
            'total_salary' => round((float) $r['total_salary'], 2),
            'salary_released' => (int) $r['salary_released'] === 1,
            'payment_status' => (string) ($r['payment_status'] ?? ((int) $r['salary_released'] === 1 ? 'paid' : 'pending')),
            'payment_mode' => is_string($r['payment_mode'] ?? null) ? $r['payment_mode'] : null,
            'utr_or_ref' => is_string($r['utr_or_ref'] ?? null) ? $r['utr_or_ref'] : null,
            'paid_at' => $this->formatIsoUtc(is_string($r['paid_at'] ?? null) ? $r['paid_at'] : null),
            'receipt_document_id' => $receiptId,
            'payslip_preview_url' => $receiptId !== null ? "/api/v1/dms/documents/{$receiptId}/preview" : null,
        ];
    }

    /**
     * @param array<string, mixed> $b
     * @return array<string, mixed>
     */
    private function mapSubscriptionBillRow(array $b): array
    {
        $receiptId = isset($b['receipt_document_id']) ? (int) $b['receipt_document_id'] : null;
        return [
            'subscription_bill_id' => (int) $b['subscription_bill_id'],
            'billed_subscription_plan_id' => (int) $b['billed_subscription_plan_id'],
            'plan_title' => is_string($b['billed_plan_title'] ?? null) ? $b['billed_plan_title'] : null,
            'bill_title' => (string) ($b['bill_title'] ?? ''),
            'pre_paid_number_of_students' => (int) ($b['pre_paid_number_of_students'] ?? 0),
            'total_bill_pre_tax' => round((float) ($b['total_bill_pre_tax'] ?? 0), 2),
            'taxed_amount' => round((float) ($b['taxed_amount'] ?? 0), 2),
            'total_bill_post_tax' => round((float) ($b['total_bill_post_tax'] ?? 0), 2),
            'number_of_plan_days_left' => (int) ($b['number_of_plan_days_left'] ?? 0),
            'is_paid' => (int) ($b['is_paid'] ?? 0) === 1,
            'payment_status' => (string) ($b['payment_status'] ?? ((int) ($b['is_paid'] ?? 0) === 1 ? 'paid' : 'pending')),
            'utr_number' => is_string($b['utr_number'] ?? null) ? $b['utr_number'] : null,
            'receipt_document_id' => $receiptId,
            'receipt_preview_url' => $receiptId !== null ? "/api/v1/dms/documents/{$receiptId}/preview" : null,
            'is_active' => (int) ($b['is_active'] ?? 0) === 1,
            'is_overdue' => (int) ($b['is_overdue'] ?? 0) === 1,
            'date_of_commencement' => $this->formatIsoUtc(is_string($b['date_of_commencement'] ?? null) ? $b['date_of_commencement'] : null),
            'date_of_expiry' => $this->formatIsoUtc(is_string($b['date_of_expiry'] ?? null) ? $b['date_of_expiry'] : null),
        ];
    }

    /**
     * @param array<string, mixed> $p
     * @return array<string, mixed>
     */
    private function mapSubscriptionPlanRow(array $p): array
    {
        return [
            'subscription_plan_id' => (int) $p['subscription_plan_id'],
            'plan_title' => (string) ($p['plan_title'] ?? ''),
            'plan_abb' => (string) ($p['plan_abb'] ?? ''),
            'number_of_days' => (int) ($p['number_of_days'] ?? 365),
            'number_of_grace_days' => (int) ($p['number_of_grace_days'] ?? 14),
            'charge_per_student' => round((float) ($p['charge_per_student'] ?? 0), 2),
            'is_sms_free' => (int) ($p['is_sms_free'] ?? 1) === 1,
            'pre_paid_number_of_sms' => (int) ($p['pre_paid_number_of_sms'] ?? 5000),
            'tax_title' => (string) ($p['tax_title'] ?? 'GST'),
            'tax_rate' => round((float) ($p['tax_rate'] ?? 18.0), 2),
        ];
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function mapClientNoteRow(array $r): array
    {
        return [
            'client_note_id' => (int) $r['client_note_id'],
            'guest_school_id' => (int) $r['guest_school_id'],
            'school_id' => $r['school_id'] !== null ? (int) $r['school_id'] : null,
            'school_title' => (string) ($r['school_title'] ?? ''),
            'title' => (string) ($r['title'] ?? ''),
            'description' => (string) ($r['description'] ?? ''),
            'is_reminder' => (int) ($r['is_reminder'] ?? 0) === 1,
            'reminder_date' => $this->formatIsoUtc(is_string($r['reminder_date'] ?? null) ? $r['reminder_date'] : null),
            'follow_up_status' => (string) ($r['follow_up_status'] ?? 'open'),
            'created_by_prime_id' => $r['created_by_user_prime_id'] !== null ? (int) $r['created_by_user_prime_id'] : null,
            'created_at' => $this->formatIsoUtc(is_string($r['date_created'] ?? null) ? $r['date_created'] : null),
        ];
    }

    /**
     * @return array<string, int>
     */
    private function computeSchoolUsageCounters(int $schoolId, int $smsQuota): array
    {
        $cnt = function (string $sql) use ($schoolId): int {
            $s = $this->pdo->prepare($sql);
            $s->execute([':sid' => $schoolId]);
            return (int) $s->fetchColumn();
        };

        return [
            'active_students' => $cnt('SELECT COUNT(*) FROM prime_students WHERE school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)'),
            'active_teachers' => $cnt('SELECT COUNT(*) FROM prime_teachers WHERE school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)'),
            'active_staff' => $cnt('SELECT COUNT(*) FROM prime_staff WHERE school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)'),
            'dms_documents_count' => $cnt('SELECT COUNT(*) FROM dms_documents WHERE school_id = :sid AND is_deleted = 0'),
            'sms_quota' => $smsQuota,
        ];
    }

    /**
     * @return array{0: string, 1: string}
     */
    private function loadPlatformBillingVars(): array
    {
        $stmt = $this->pdo->query('SELECT upi_id, gstin FROM app_variables ORDER BY app_variable_id ASC LIMIT 1');
        $row = $stmt !== false ? $stmt->fetch(PDO::FETCH_ASSOC) : false;
        $upi = is_array($row) && is_string($row['upi_id'] ?? null) && trim($row['upi_id']) !== ''
            ? trim($row['upi_id'])
            : 'ayaplatform@icici';
        $gstin = is_array($row) && is_string($row['gstin'] ?? null) && trim($row['gstin']) !== ''
            ? trim($row['gstin'])
            : '27AABCA2026K1Z5';
        return [$upi, $gstin];
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchFeePlanOrFail(int $planId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT p.*, cy.course_year_title, sc.class_name
             FROM prime_school_fee_plans p
             LEFT JOIN course_year cy ON cy.course_year_id = p.course_year_id
             LEFT JOIN school_class sc ON sc.school_class_id = p.school_class_id
             WHERE p.prime_school_fee_plan_id = :id AND (p.is_deleted = 0 OR p.is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':id' => $planId]);
        $r = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($r)) {
            throw new NotFoundException('Fee plan not found');
        }
        if ((int) $r['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Fee plan belongs to another school');
        }
        return $r;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchFeeOrFail(int $feeId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT fee_id, school_id, fee_plan_id, course_year_id, school_class_id, school_div_id,
                    COALESCE(fee_type, "school") AS fee_type,
                    COALESCE(title, "") AS title, COALESCE(description, "") AS description,
                    line_items_json,
                    COALESCE(has_late_fee, 0) AS has_late_fee, COALESCE(late_fee, 0) AS late_fee,
                    COALESCE(total_pre_tax, 0) AS total_pre_tax, COALESCE(tax_rate, 0) AS tax_rate,
                    COALESCE(tax_title, "Education Exempt") AS tax_title,
                    COALESCE(tax_amount, 0) AS tax_amount, COALESCE(total_post_tax, 0) AS total_post_tax,
                    COALESCE(is_live, 0) AS is_live, COALESCE(is_over_due, 0) AS is_over_due,
                    COALESCE(is_compulsory, 1) AS is_compulsory, date_expiry, is_deleted
             FROM fees WHERE fee_id = :id LIMIT 1'
        );
        $stmt->execute([':id' => $feeId]);
        $r = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($r) || (int) ($r['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('Fee structure not found');
        }
        if ((int) $r['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Fee structure belongs to another school');
        }
        return $r;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchFeeStudentFullOrFail(int $feeStudentId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT fs.*,
                    COALESCE(f.title, "") AS fee_title,
                    COALESCE(f.total_pre_tax, f.total_post_tax, 0) AS base_amount,
                    COALESCE(f.tax_rate, 0) AS tax_rate,
                    COALESCE(f.tax_amount, 0) AS tax_amount,
                    COALESCE(f.total_post_tax, 0) AS total_due,
                    COALESCE(f.has_late_fee, 0) AS has_late_fee,
                    COALESCE(f.late_fee, 0) AS fee_late_fee,
                    COALESCE(f.is_over_due, 0) AS fee_is_over_due,
                    f.date_expiry,
                    ps.roll_number, ps.school_student_reg_id, ps.school_class_id, ps.school_div_id,
                    TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
             FROM fee_students fs
             INNER JOIN fees f ON f.fee_id = fs.fee_id
             INNER JOIN prime_students ps ON ps.student_id = fs.student_id
             WHERE fs.fee_student_id = :id
             LIMIT 1'
        );
        $stmt->execute([':id' => $feeStudentId]);
        $r = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($r) || (int) ($r['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('Fee bill not found');
        }
        if ((int) $r['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Fee bill belongs to another school');
        }
        return $r;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchCashflowEntryOrFail(int $cashFlowId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT cf.*, cfm.for_the_month_of
             FROM cash_flow cf
             INNER JOIN cash_flow_monthly cfm ON cfm.cash_flow_monthly_id = cf.cash_flow_monthly_id
             WHERE cf.cash_flow_id = :id AND cf.is_deleted = 0
             LIMIT 1'
        );
        $stmt->execute([':id' => $cashFlowId]);
        $er = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($er)) {
            throw new NotFoundException('Cashflow entry not found');
        }
        if ((int) ($er['school_id'] ?? 0) !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Cashflow entry belongs to another school');
        }
        $docId = $er['document_id'] !== null ? (int) $er['document_id'] : null;
        return [
            'cash_flow_id' => (int) $er['cash_flow_id'],
            'cash_flow_monthly_id' => (int) $er['cash_flow_monthly_id'],
            'month' => substr((string) $er['for_the_month_of'], 0, 7),
            'is_income' => (int) $er['is_income'] === 1,
            'title' => (string) $er['title'],
            'type' => (string) $er['type'],
            'vendor_name' => is_string($er['vendor_name'] ?? null) ? $er['vendor_name'] : null,
            'amount' => round((float) $er['amount'], 2),
            'document_id' => $docId,
            'voucher_preview_url' => $docId !== null ? "/api/v1/dms/documents/{$docId}/preview" : null,
            'notes' => is_string($er['notes'] ?? null) ? $er['notes'] : null,
            'created_at' => $this->formatIsoUtc(is_string($er['date_created'] ?? null) ? $er['date_created'] : null),
        ];
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchSalaryPackageOrFail(int $packageId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT sp.*, e.employee_reg_id,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS employee_name
             FROM aya_salary_packages sp
             LEFT JOIN employees e ON e.employee_id = sp.employee_id
             LEFT JOIN prime_users pu ON pu.user_prime_id = e.user_prime_id
             WHERE sp.package_id = :id AND sp.is_deleted = 0
             LIMIT 1'
        );
        $stmt->execute([':id' => $packageId]);
        $r = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($r)) {
            throw new NotFoundException('Salary package not found');
        }
        if ((int) $r['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Salary package belongs to another school');
        }
        return $r;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchSubscriptionBillFullOrFail(int $billId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT sb.*, sc.school_id, sp.plan_title AS billed_plan_title, sp.tax_rate AS billed_tax_rate
             FROM subscription_bills sb
             INNER JOIN subscription_clients sc ON sc.subscription_client_id = sb.subscription_client_id
             LEFT JOIN subscription_plans sp ON sp.subscription_plan_id = sb.billed_subscription_plan_id
             WHERE sb.subscription_bill_id = :id AND (sb.is_deleted = 0 OR sb.is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':id' => $billId]);
        $r = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($r)) {
            throw new NotFoundException('Subscription bill not found');
        }
        return $r;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchSubscriptionPlanOrFail(int $planId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT * FROM subscription_plans WHERE subscription_plan_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
        );
        $stmt->execute([':id' => $planId]);
        $r = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($r)) {
            throw new NotFoundException('Subscription plan not found');
        }
        return $r;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchClientNoteOrFail(int $noteId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT cn.*, COALESCE(gs.title, "") AS school_title
             FROM client_notes cn
             LEFT JOIN guest_schools gs ON gs.guest_school_id = cn.guest_school_id
             WHERE cn.client_note_id = :id AND (cn.is_deleted = 0 OR cn.is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':id' => $noteId]);
        $r = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($r)) {
            throw new NotFoundException('Client note not found');
        }
        return $r;
    }

    private function ensureCashflowMonthlyId(int $schoolId, string $monthFirstDay): int
    {
        $this->pdo->prepare(
            'INSERT IGNORE INTO cash_flow_monthly (school_id, for_the_month_of, date_created, date_modified)
             VALUES (:sid, :mdate, NOW(6), NOW(6))'
        )->execute([':sid' => $schoolId, ':mdate' => $monthFirstDay]);

        $stmt = $this->pdo->prepare(
            'SELECT cash_flow_monthly_id FROM cash_flow_monthly WHERE school_id = :sid AND for_the_month_of = :mdate LIMIT 1'
        );
        $stmt->execute([':sid' => $schoolId, ':mdate' => $monthFirstDay]);
        return (int) $stmt->fetchColumn();
    }

    private function resolveOrCreatePrimeSchoolFeeId(int $schoolId, ?int $courseYearId): int
    {
        $stmt = $this->pdo->prepare('SELECT prime_school_fee_id FROM prime_school_fees WHERE school_id = :sid ORDER BY prime_school_fee_id ASC LIMIT 1');
        $stmt->execute([':sid' => $schoolId]);
        $found = $stmt->fetchColumn();
        if ($found !== false) {
            return (int) $found;
        }
        $ins = $this->pdo->prepare(
            'INSERT INTO prime_school_fees (courses_offered_id, course_year_id, school_id) VALUES (NULL, :cyid, :sid)'
        );
        $ins->bindValue(':cyid', $courseYearId, $courseYearId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->execute();
        return (int) $this->pdo->lastInsertId();
    }

    private function findDepartmentFolderId(int $schoolId, string $visibilityScope): ?int
    {
        $stmt = $this->pdo->prepare(
            'SELECT folder_id FROM dms_folders WHERE school_id = :sid AND visibility_scope = :vis AND is_deleted = 0 ORDER BY folder_id ASC LIMIT 1'
        );
        $stmt->execute([':sid' => $schoolId, ':vis' => $visibilityScope]);
        $val = $stmt->fetchColumn();
        return $val !== false ? (int) $val : null;
    }

    private function assertDmsDocumentInSchool(int $documentId, int $schoolId): void
    {
        $stmt = $this->pdo->prepare('SELECT school_id FROM dms_documents WHERE document_id = :id AND is_deleted = 0 LIMIT 1');
        $stmt->execute([':id' => $documentId]);
        $found = $stmt->fetchColumn();
        if ($found === false) {
            throw new NotFoundException('Linked DMS document not found');
        }
        if ((int) $found !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Linked DMS document belongs to another school');
        }
    }

    private function assertEmployeeInSchool(int $employeeId, int $schoolId): void
    {
        $stmt = $this->pdo->prepare('SELECT school_id FROM employees WHERE employee_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
        $stmt->execute([':id' => $employeeId]);
        $found = $stmt->fetchColumn();
        if ($found === false) {
            throw new NotFoundException('Employee not found');
        }
        if ((int) $found !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Employee belongs to another school');
        }
    }

    private function linkDmsEntity(int $schoolId, int $documentId, string $entityType, int $entityId, int $primeId): void
    {
        $this->pdo->prepare(
            'INSERT IGNORE INTO dms_entity_links (school_id, document_id, entity_type, entity_id, created_by_prime_id, created_at)
             VALUES (:sid, :did, :etype, :eid, :pid, NOW(6))'
        )->execute([
            ':sid' => $schoolId,
            ':did' => $documentId,
            ':etype' => $entityType,
            ':eid' => $entityId,
            ':pid' => $primeId,
        ]);
    }

    /**
     * @return array{0: int, 1: int}
     */
    private function resolveSchoolSystemActor(int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT pu.user_id, pu.user_prime_id
             FROM prime_users pu
             WHERE pu.school_id = :sid AND (pu.is_deleted = 0 OR pu.is_deleted IS NULL)
             ORDER BY (pu.default_account_type = "school_admin") DESC, pu.user_prime_id ASC
             LIMIT 1'
        );
        $stmt->execute([':sid' => $schoolId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('No active administrator found for school');
        }
        return [(int) $row['user_id'], (int) $row['user_prime_id']];
    }

    private function resolveMainIdForPrimeUser(int $primeId): ?int
    {
        $stmt = $this->pdo->prepare('SELECT main_id FROM prime_main WHERE user_prime_id = :pid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
        $stmt->execute([':pid' => $primeId]);
        $val = $stmt->fetchColumn();
        if ($val !== false) {
            return (int) $val;
        }
        $fallback = $this->pdo->query('SELECT main_id FROM prime_main ORDER BY main_id ASC LIMIT 1');
        $fbVal = $fallback !== false ? $fallback->fetchColumn() : false;
        return $fbVal !== false ? (int) $fbVal : null;
    }

    private function fetchSchoolTitle(int $schoolId): string
    {
        $stmt = $this->pdo->prepare(
            'SELECT COALESCE(gs.title, CONCAT("Aya School #", ps.school_id))
             FROM prime_schools ps
             LEFT JOIN guest_schools gs ON gs.guest_school_id = ps.guest_school_id
             WHERE ps.school_id = :sid LIMIT 1'
        );
        $stmt->execute([':sid' => $schoolId]);
        $val = $stmt->fetchColumn();
        return is_string($val) && $val !== '' ? $val : "Aya School #{$schoolId}";
    }

    /**
     * @return array{0: list<array{title: string, amount: float}>, 1: float}
     */
    private function normalizeFeeLineItems(mixed $raw): array
    {
        if (!is_array($raw)) {
            return [[], 0.0];
        }
        $items = [];
        $sum = 0.0;
        foreach ($raw as $idx => $entry) {
            if (!is_array($entry)) {
                throw new ValidationException(["line_items.{$idx}" => 'Each line item must be an object']);
            }
            $t = is_string($entry['title'] ?? null) ? trim($entry['title']) : '';
            $a = $this->toNonNegativeFloat($entry['amount'] ?? null);
            if ($t === '' || $a === null || $a <= 0.0) {
                throw new ValidationException(["line_items.{$idx}" => 'Each line item requires title and positive amount']);
            }
            $rounded = round($a, 2);
            $items[] = ['title' => $t, 'amount' => $rounded];
            $sum += $rounded;
        }
        return [$items, round($sum, 2)];
    }

    /**
     * @return array{0: list<array{code: string, label: string, amount: float}>, 1: float}
     */
    private function normalizePayrollComponents(mixed $raw): array
    {
        if (!is_array($raw)) {
            throw new ValidationException(['components' => 'Payroll components must be an array']);
        }
        $items = [];
        $sum = 0.0;
        foreach ($raw as $idx => $entry) {
            if (!is_array($entry)) {
                throw new ValidationException(["components.{$idx}" => 'Each component must be an object']);
            }
            $label = is_string($entry['label'] ?? ($entry['title'] ?? null))
                ? trim((string) ($entry['label'] ?? $entry['title']))
                : '';
            $code = is_string($entry['code'] ?? null) && trim($entry['code']) !== ''
                ? strtoupper(trim($entry['code']))
                : strtoupper(substr(preg_replace('/[^A-Za-z0-9_]/', '', $label) ?: 'COMP', 0, 16));
            $amt = $this->toNonNegativeFloat($entry['amount'] ?? null);
            if ($label === '' || $amt === null) {
                throw new ValidationException(["components.{$idx}" => 'Each component requires label and non-negative amount']);
            }
            $rounded = round($amt, 2);
            $items[] = ['code' => $code, 'label' => $label, 'amount' => $rounded];
            $sum += $rounded;
        }
        return [$items, round($sum, 2)];
    }

    private function assertManualCashflowEntry(int $cashFlowId, string $type): void
    {
        if (in_array(strtolower($type), ['student_fee', 'salary'], true)) {
            throw new ConflictException('linked_ledger_entry', 'Generated fee and salary ledger entries cannot be edited or deleted directly; record a reversal entry instead.');
        }
        $feeLink = $this->pdo->prepare('SELECT 1 FROM cash_flow_fees WHERE cash_flow_id = :cfid LIMIT 1');
        $feeLink->execute([':cfid' => $cashFlowId]);
        if ($feeLink->fetchColumn() !== false) {
            throw new ConflictException('linked_ledger_entry', 'This entry is linked to a settled student fee receipt and cannot be modified directly.');
        }
        $salLink = $this->pdo->prepare('SELECT 1 FROM cash_flow_salaries WHERE salary_id IS NOT NULL AND cash_flow_id = :cfid LIMIT 1');
        $salLink->execute([':cfid' => $cashFlowId]);
        if ($salLink->fetchColumn() !== false) {
            throw new ConflictException('linked_ledger_entry', 'This entry is linked to a disbursed salary payslip and cannot be modified directly.');
        }
    }

    private function assertCanPayOrViewFeeStudent(string $role, int $primeId, int $schoolId, int $studentId, ?string $subRole, bool $forWrite = false): void
    {
        if (in_array($role, ['school_admin', 'main_admin'], true)) {
            return;
        }
        if (!$forWrite && in_array($role, ['principal', 'trustee'], true)) {
            return;
        }
        if ($role === 'staff' && $subRole === 'staff_type_c') {
            return;
        }
        if ($role === 'student') {
            $own = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($own === $studentId) {
                return;
            }
            throw new ForbiddenException('forbidden_child_link', 'Students may only pay or inspect their own fee bills');
        }
        if ($role === 'guardian') {
            $this->authService->assertGuardianChildLink($primeId, $schoolId, $studentId);
            return;
        }
        throw new ForbiddenException('forbidden_role', 'Insufficient privileges for this student fee bill');
    }

    private function resolveScopedStudentId(
        string $role,
        int $primeId,
        int $schoolId,
        ?int $activeStudentId,
        ?int $requestedStudentId,
        ?string $subRole = null
    ): ?int {
        if ($role === 'student' || $role === 'ex_student') {
            $ownId = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($ownId === null) {
                throw new ForbiddenException('forbidden_role', 'Student profile not found for active school');
            }
            if ($requestedStudentId !== null && $requestedStudentId !== $ownId) {
                throw new ForbiddenException('forbidden_child_link', 'Students may only access their own records');
            }
            return $ownId;
        }
        if ($role === 'guardian') {
            $target = $requestedStudentId ?? $activeStudentId;
            if ($target === null) {
                $children = $this->authService->getLinkedChildren($primeId, $schoolId);
                if ($children === []) {
                    throw new ForbiddenException('forbidden_child_link', 'No linked child in active school');
                }
                $target = (int) $children[0]['student_id'];
            }
            $this->authService->assertGuardianChildLink($primeId, $schoolId, $target);
            return $target;
        }
        if (
            in_array($role, ['school_admin', 'principal', 'trustee', 'main_admin'], true) ||
            ($role === 'staff' && $subRole === 'staff_type_c')
        ) {
            if ($requestedStudentId !== null) {
                $this->authService->assertStudentInSchool($requestedStudentId, $schoolId);
            }
            return $requestedStudentId;
        }
        throw new ForbiddenException('forbidden_role', 'You do not have permission to view student fee bills');
    }

    private function requireAccountsOrAdmin(AuthenticatedSession $session, bool $allowReadOversight = false): string
    {
        $role = $session->requireRole();
        if (in_array($role, ['school_admin', 'main_admin'], true)) {
            return $role;
        }
        if ($role === 'staff' && $session->activeSubRole === 'staff_type_c') {
            return $role;
        }
        if ($allowReadOversight && in_array($role, ['principal', 'trustee'], true)) {
            return $role;
        }
        throw new ForbiddenException('forbidden_role', 'This action requires school_admin or accounts (staff_type_c) privileges');
    }

    private function requirePayrollOrHrOrAdmin(AuthenticatedSession $session, bool $allowReadOversight = false): string
    {
        $role = $session->requireRole();
        if (in_array($role, ['school_admin', 'main_admin'], true)) {
            return $role;
        }
        if ($role === 'staff' && in_array($session->activeSubRole, ['staff_type_b', 'staff_type_c'], true)) {
            return $role;
        }
        if ($allowReadOversight && in_array($role, ['principal', 'trustee'], true)) {
            return $role;
        }
        throw new ForbiddenException('forbidden_role', 'This action requires HR (staff_type_b), Accounts (staff_type_c), or school_admin privileges');
    }

    private function requireMainSuperAdmin(AuthenticatedSession $session): void
    {
        $role = $session->requireRole();
        if ($role !== 'main_admin') {
            throw new ForbiddenException('forbidden_role', 'This endpoint is restricted to Main Super-Admin accounts');
        }
    }

    private function parseDateTime(mixed $raw): ?DateTimeImmutable
    {
        if (!is_string($raw) || trim($raw) === '') {
            return null;
        }
        $str = trim($raw);
        $tz = new DateTimeZone('UTC');
        if (preg_match('/^\d{4}-\d{2}-\d{2}$/', $str) === 1) {
            return DateTimeImmutable::createFromFormat('!Y-m-d', $str, $tz) ?: null;
        }
        $dt = DateTimeImmutable::createFromFormat('Y-m-d H:i:s.u', $str, $tz)
            ?: DateTimeImmutable::createFromFormat('Y-m-d H:i:s', $str, $tz);
        if ($dt instanceof DateTimeImmutable) {
            return $dt;
        }
        try {
            return (new DateTimeImmutable($str))->setTimezone($tz);
        } catch (Throwable) {
            return null;
        }
    }

    private function formatIsoUtc(?string $mysqlDatetime): ?string
    {
        if ($mysqlDatetime === null || $mysqlDatetime === '') {
            return null;
        }
        $tz = new DateTimeZone('UTC');
        $dt = DateTimeImmutable::createFromFormat('Y-m-d H:i:s.u', $mysqlDatetime, $tz)
            ?: DateTimeImmutable::createFromFormat('Y-m-d H:i:s', $mysqlDatetime, $tz);
        return $dt instanceof DateTimeImmutable ? $dt->format(DateTimeImmutable::ATOM) : null;
    }

    private function toPositiveInt(mixed $val): ?int
    {
        if (is_int($val) && $val > 0) {
            return $val;
        }
        if (is_string($val) && ctype_digit(trim($val)) && (int) trim($val) > 0) {
            return (int) trim($val);
        }
        return null;
    }

    private function toNonNegativeInt(mixed $val): ?int
    {
        if (is_int($val) && $val >= 0) {
            return $val;
        }
        if (is_string($val) && ctype_digit(trim($val))) {
            return (int) trim($val);
        }
        return null;
    }

    private function toNonNegativeFloat(mixed $val): ?float
    {
        if (is_int($val) || is_float($val)) {
            $f = (float) $val;
            return is_finite($f) && $f >= 0.0 && $f <= 99999999.99 ? round($f, 2) : null;
        }
        if (is_string($val) && is_numeric(trim($val))) {
            $f = (float) trim($val);
            return is_finite($f) && $f >= 0.0 && $f <= 99999999.99 ? round($f, 2) : null;
        }
        return null;
    }
}
