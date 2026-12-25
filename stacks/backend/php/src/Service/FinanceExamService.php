<?php

declare(strict_types=1);

namespace Aya\Service;

use Aya\Exception\ForbiddenException;
use Aya\Exception\NotFoundException;
use Aya\Exception\ValidationException;
use Aya\Security\AuthContextService;
use Aya\Security\AuthenticatedSession;
use DateTimeImmutable;
use DateTimeZone;
use PDO;
use Throwable;

final class FinanceExamService
{
    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService
    ) {
    }

    /**
     * Public non-PII aggregate results for a guest school.
     *
     * @return array<string, mixed>
     */
    public function getGuestSchoolResults(int $guestSchoolId): array
    {
        $gsStmt = $this->pdo->prepare(
            'SELECT guest_school_id, COALESCE(title, "") AS title, COALESCE(abb, "") AS abb
             FROM guest_schools
             WHERE guest_school_id = :id AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $gsStmt->execute([':id' => $guestSchoolId]);
        $school = $gsStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($school)) {
            throw new NotFoundException('Guest school not found');
        }

        $resStmt = $this->pdo->prepare(
            'SELECT gr.guest_result_id, COALESCE(gr.title, "") AS title, gr.date_conducted,
                    gro.overall_percentage_average, gro.overall_percentage_first,
                    gro.overall_percentage_second, gro.overall_percentage_third
             FROM guest_results gr
             LEFT JOIN guest_result_overall gro ON gro.guest_result_id = gr.guest_result_id
             WHERE gr.guest_school_id = :id
             ORDER BY gr.guest_result_id DESC'
        );
        $resStmt->execute([':id' => $guestSchoolId]);

        $results = [];
        foreach ($resStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $results[] = [
                'guest_result_id' => (int) $r['guest_result_id'],
                'title' => (string) $r['title'],
                'date_conducted' => $this->formatIsoUtc(is_string($r['date_conducted'] ?? null) ? $r['date_conducted'] : null),
                'overall_percentage_average' => $r['overall_percentage_average'] !== null ? (int) $r['overall_percentage_average'] : null,
                'overall_percentage_first' => $r['overall_percentage_first'] !== null ? (int) $r['overall_percentage_first'] : null,
                'overall_percentage_second' => $r['overall_percentage_second'] !== null ? (int) $r['overall_percentage_second'] : null,
                'overall_percentage_third' => $r['overall_percentage_third'] !== null ? (int) $r['overall_percentage_third'] : null,
            ];
        }

        return [
            'guest_school' => [
                'guest_school_id' => (int) $school['guest_school_id'],
                'title' => (string) $school['title'],
                'abb' => (string) $school['abb'],
            ],
            'results' => $results,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listFees(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();

        $stmt = $this->pdo->prepare(
            'SELECT fee_id, school_id, COALESCE(fee_type, "school") AS fee_type,
                    COALESCE(title, "") AS title, COALESCE(description, "") AS description,
                    COALESCE(has_late_fee, 0) AS has_late_fee, COALESCE(late_fee, 0) AS late_fee,
                    COALESCE(total_pre_tax, 0) AS total_pre_tax, COALESCE(tax_rate, 0) AS tax_rate,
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
            $fees[] = [
                'fee_id' => (int) $r['fee_id'],
                'school_id' => (int) $r['school_id'],
                'fee_type' => (string) $r['fee_type'],
                'title' => (string) $r['title'],
                'description' => (string) $r['description'],
                'has_late_fee' => (int) $r['has_late_fee'] === 1,
                'late_fee' => round((float) $r['late_fee'], 2),
                'total_pre_tax' => round((float) $r['total_pre_tax'], 2),
                'tax_rate' => round((float) $r['tax_rate'], 2),
                'tax_amount' => round((float) $r['tax_amount'], 2),
                'total_post_tax' => round((float) $r['total_post_tax'], 2),
                'is_live' => (int) $r['is_live'] === 1,
                'is_over_due' => (int) $r['is_over_due'] === 1,
                'is_compulsory' => (int) $r['is_compulsory'] === 1,
                'date_expiry' => $this->formatIsoUtc(is_string($r['date_expiry'] ?? null) ? $r['date_expiry'] : null),
            ];
        }

        return [
            'school_id' => $schoolId,
            'fees' => $fees,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listStudentFees(AuthenticatedSession $session, ?int $studentId): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $filterStudentId = $this->resolveScopedStudentId($role, $primeId, $schoolId, $session->activeStudentId, $studentId);

        $sql = 'SELECT fs.fee_student_id, fs.fee_id, fs.school_id, fs.student_id,
                       fs.collected_method, COALESCE(fs.is_paid, 0) AS is_paid,
                       COALESCE(fs.amount_paid, 0) AS amount_paid, fs.collected_method_details, fs.date_paid,
                       COALESCE(f.title, "") AS fee_title, COALESCE(f.total_post_tax, 0) AS total_due,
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
            $items[] = [
                'fee_student_id' => (int) $r['fee_student_id'],
                'fee_id' => (int) $r['fee_id'],
                'school_id' => (int) $r['school_id'],
                'student_id' => (int) $r['student_id'],
                'student_name' => trim((string) ($r['student_name'] ?? '')),
                'roll_number' => $r['roll_number'] !== null ? (int) $r['roll_number'] : null,
                'fee_title' => (string) $r['fee_title'],
                'total_due' => round((float) $r['total_due'], 2),
                'amount_paid' => round((float) $r['amount_paid'], 2),
                'is_paid' => (int) $r['is_paid'] === 1,
                'collected_method' => is_string($r['collected_method'] ?? null) ? $r['collected_method'] : null,
                'details' => is_string($r['collected_method_details'] ?? null) ? $r['collected_method_details'] : null,
                'date_paid' => $this->formatIsoUtc(is_string($r['date_paid'] ?? null) ? $r['date_paid'] : null),
                'date_expiry' => $this->formatIsoUtc(is_string($r['date_expiry'] ?? null) ? $r['date_expiry'] : null),
            ];
        }

        return [
            'school_id' => $schoolId,
            'fee_students' => $items,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function collectFee(AuthenticatedSession $session, array $body): array
    {
        $role = $this->requireAdminRole($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $feeStudentId = $this->toPositiveInt($body['fee_student_id'] ?? null);
        $method = is_string($body['collected_method'] ?? null) ? strtolower(trim($body['collected_method'])) : '';
        $amountRaw = $body['amount_paid'] ?? null;
        $amount = is_int($amountRaw) || is_float($amountRaw) || (is_string($amountRaw) && is_numeric($amountRaw))
            ? (float) $amountRaw
            : 0.0;
        $details = is_string($body['details'] ?? null) ? trim($body['details']) : null;

        $errors = [];
        if ($feeStudentId === null) {
            $errors['fee_student_id'] = 'fee_student_id must be a positive integer';
        }
        if (!in_array($method, ['cash', 'upi', 'card', 'bank_transfer'], true)) {
            $errors['collected_method'] = 'collected_method must be cash, upi, card, or bank_transfer';
        }
        if ($amount <= 0.0) {
            $errors['amount_paid'] = 'amount_paid must be greater than 0';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $feeStudentId */
        $stmt = $this->pdo->prepare(
            'SELECT fs.fee_student_id, fs.school_id, fs.student_id, fs.is_deleted, fs.is_paid,
                    COALESCE(f.title, "Student Fee") AS fee_title,
                    TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
             FROM fee_students fs
             INNER JOIN fees f ON f.fee_id = fs.fee_id
             INNER JOIN prime_students ps ON ps.student_id = fs.student_id
             WHERE fs.fee_student_id = :id
             LIMIT 1'
        );
        $stmt->execute([':id' => $feeStudentId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($row) || (int) ($row['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('Fee record not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Fee record belongs to another school');
        }

        $this->pdo->beginTransaction();
        try {
            $upd = $this->pdo->prepare(
                'UPDATE fee_students
                 SET is_paid = 1,
                     amount_paid = :amount,
                     collected_method = :method,
                     collected_method_details = :details,
                     collected_by_user_account_id = :account_id,
                     collected_by_user_account_type = :role,
                     collected_by_user_prime_id = :prime_id,
                     date_paid = NOW(6),
                     date_modified = NOW(6)
                 WHERE fee_student_id = :id AND school_id = :school_id'
            );
            $upd->bindValue(':amount', $amount);
            $upd->bindValue(':method', $method, PDO::PARAM_STR);
            $upd->bindValue(':details', $details, $details === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $upd->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $upd->bindValue(':role', $role, PDO::PARAM_STR);
            $upd->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
            $upd->bindValue(':id', $feeStudentId, PDO::PARAM_INT);
            $upd->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
            $upd->execute();

            // Idempotently record cash_flow + cash_flow_fees entry
            $chkCf = $this->pdo->prepare('SELECT cash_flow_id FROM cash_flow_fees WHERE fee_student_id = :id LIMIT 1');
            $chkCf->execute([':id' => $feeStudentId]);
            if ($chkCf->fetchColumn() === false) {
                $monthDate = (new DateTimeImmutable('first day of this month', new DateTimeZone('UTC')))->format('Y-m-d');
                $this->pdo->prepare(
                    'INSERT IGNORE INTO cash_flow_monthly (school_id, for_the_month_of, date_created, date_modified)
                     VALUES (:school_id, :month_date, NOW(6), NOW(6))'
                )->execute([':school_id' => $schoolId, ':month_date' => $monthDate]);

                $mStmt = $this->pdo->prepare(
                    'SELECT cash_flow_monthly_id FROM cash_flow_monthly WHERE school_id = :school_id AND for_the_month_of = :month_date LIMIT 1'
                );
                $mStmt->execute([':school_id' => $schoolId, ':month_date' => $monthDate]);
                $monthlyId = (int) $mStmt->fetchColumn();

                $cfTitle = trim((string) $row['fee_title']) . ' - ' . trim((string) $row['student_name']);
                $insCf = $this->pdo->prepare(
                    'INSERT INTO cash_flow
                        (cash_flow_monthly_id, school_id, is_income, title, type, amount, is_deleted,
                         created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                         date_created, date_modified)
                     VALUES
                        (:monthly_id, :school_id, 1, :title, "student_fee", :amount, 0,
                         :prime_id, :account_id, :role, NOW(6), NOW(6))'
                );
                $insCf->bindValue(':monthly_id', $monthlyId, PDO::PARAM_INT);
                $insCf->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
                $insCf->bindValue(':title', substr($cfTitle, 0, 255), PDO::PARAM_STR);
                $insCf->bindValue(':amount', $amount);
                $insCf->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
                $insCf->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $insCf->bindValue(':role', $role, PDO::PARAM_STR);
                $insCf->execute();
                $cashFlowId = (int) $this->pdo->lastInsertId();

                $this->pdo->prepare(
                    'INSERT INTO cash_flow_fees (cash_flow_id, fee_student_id) VALUES (:cf_id, :fs_id)'
                )->execute([':cf_id' => $cashFlowId, ':fs_id' => $feeStudentId]);
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        $reloaded = $this->listStudentFees($session, (int) $row['student_id']);
        $updatedItem = null;
        foreach ($reloaded['fee_students'] as $item) {
            if ((int) $item['fee_student_id'] === $feeStudentId) {
                $updatedItem = $item;
                break;
            }
        }

        return [
            'fee_student' => $updatedItem,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getCashflow(AuthenticatedSession $session, ?string $month): array
    {
        $this->requireAdminRole($session);
        $schoolId = $session->requireSchoolId();

        if ($month !== null && !preg_match('/^\d{4}-\d{2}$/', $month)) {
            throw new ValidationException(['month' => 'month must be YYYY-MM']);
        }

        $mSql = 'SELECT cash_flow_monthly_id, school_id, for_the_month_of
                 FROM cash_flow_monthly
                 WHERE school_id = :school_id';
        $mParams = [':school_id' => $schoolId];
        if ($month !== null) {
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
                'SELECT cash_flow_id, is_income, title, type, amount, date_created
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
                $entries[] = [
                    'cash_flow_id' => (int) $er['cash_flow_id'],
                    'cash_flow_monthly_id' => $mid,
                    'month' => substr((string) $mr['for_the_month_of'], 0, 7),
                    'is_income' => $isInc,
                    'title' => (string) $er['title'],
                    'type' => (string) $er['type'],
                    'amount' => $amt,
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
     * @return array<string, mixed>
     */
    public function listSalaries(AuthenticatedSession $session): array
    {
        $role = $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $sql = 'SELECT s.salary_id, s.salary_month_id, s.employee_id, s.earnings, s.deducations,
                       s.total_salary, s.salary_released,
                       sm.for_the_month_of, sm.is_released,
                       e.employee_reg_id, e.user_prime_id,
                       TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS employee_name
                FROM salary s
                INNER JOIN salary_month sm ON sm.salary_month_id = s.salary_month_id
                INNER JOIN employees e ON e.employee_id = s.employee_id
                INNER JOIN prime_users pu ON pu.user_prime_id = e.user_prime_id
                WHERE sm.school_id = :school_id
                  AND e.school_id = :school_id2
                  AND (e.is_deleted = 0 OR e.is_deleted IS NULL)';
        $params = [':school_id' => $schoolId, ':school_id2' => $schoolId];
        if ($role === 'teacher') {
            $sql .= ' AND e.user_prime_id = :prime_id';
            $params[':prime_id'] = $primeId;
        }
        $sql .= ' ORDER BY sm.for_the_month_of DESC, s.salary_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $salaries = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $salaries[] = [
                'salary_id' => (int) $r['salary_id'],
                'salary_month_id' => (int) $r['salary_month_id'],
                'month' => substr((string) ($r['for_the_month_of'] ?? ''), 0, 7),
                'employee_id' => (int) $r['employee_id'],
                'employee_reg_id' => (string) $r['employee_reg_id'],
                'employee_name' => trim((string) ($r['employee_name'] ?? '')),
                'earnings' => round((float) $r['earnings'], 2),
                'deductions' => round((float) $r['deducations'], 2),
                'total_salary' => round((float) $r['total_salary'], 2),
                'salary_released' => (int) $r['salary_released'] === 1,
            ];
        }

        return [
            'school_id' => $schoolId,
            'salaries' => $salaries,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listExams(AuthenticatedSession $session, ?string $tier = null): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $normTier = $tier !== null ? strtolower(trim($tier)) : null;
        if ($normTier !== null && $normTier !== '' && !in_array($normTier, ['unit', 'term', 'practice'], true)) {
            throw new ValidationException(['tier' => 'tier must be unit, term, or practice']);
        }
        if ($normTier === '') {
            $normTier = null;
        }

        $divFilter = null;
        $ownStudentId = null;
        if (in_array($role, ['student', 'junior_kids'], true)) {
            $ownStudentId = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($ownStudentId !== null) {
                $divFilter = $this->authService->assertStudentInSchool($ownStudentId, $schoolId)['school_div_id'];
            }
        } elseif ($role === 'guardian') {
            $sid = $session->activeStudentId ?? ($this->authService->getLinkedChildren($primeId, $schoolId)[0]['student_id'] ?? null);
            if ($sid !== null) {
                $this->authService->assertGuardianChildLink($primeId, $schoolId, (int) $sid);
                $ownStudentId = (int) $sid;
                $divFilter = $this->authService->assertStudentInSchool((int) $sid, $schoolId)['school_div_id'];
            }
        }

        $exams = [];
        if ($normTier === null || $normTier === 'unit') {
            $sql = 'SELECT e.exam_id, e.school_id, e.subject_id, e.school_div_id, e.teacher_id,
                           COALESCE(e.exam_type, "teacher") AS exam_type, e.max_score, e.passing_score,
                           e.exam_start_time, e.exam_end_time, COALESCE(e.exam_conducted, 0) AS exam_conducted,
                           COALESCE(e.exam_results_uploaded, 0) AS results_uploaded,
                           COALESCE(e.title, "") AS title, COALESCE(e.description, "") AS description,
                           e.question_paper_link,
                           COALESCE(s.subject_title, "") AS subject_title,
                           COALESCE(sd.div_name, "") AS div_name
                    FROM exam e
                    LEFT JOIN subjects s ON s.subject_id = e.subject_id
                    LEFT JOIN school_div sd ON sd.school_div_id = e.school_div_id
                    WHERE e.school_id = :school_id AND (e.is_deleted = 0 OR e.is_deleted IS NULL)';
            $params = [':school_id' => $schoolId];
            if ($divFilter !== null) {
                $sql .= ' AND e.school_div_id = :div_id';
                $params[':div_id'] = $divFilter;
            }
            $sql .= ' ORDER BY e.exam_id DESC';

            $stmt = $this->pdo->prepare($sql);
            $stmt->execute($params);

            foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $exams[] = [
                    'exam_id' => (int) $r['exam_id'],
                    'tier' => 'unit',
                    'school_id' => (int) $r['school_id'],
                    'subject_id' => (int) $r['subject_id'],
                    'subject_title' => (string) $r['subject_title'],
                    'school_div_id' => (int) $r['school_div_id'],
                    'div_name' => (string) $r['div_name'],
                    'exam_type' => (string) $r['exam_type'],
                    'title' => (string) $r['title'],
                    'description' => (string) $r['description'],
                    'max_score' => (int) $r['max_score'],
                    'passing_score' => (int) $r['passing_score'],
                    'exam_conducted' => (int) $r['exam_conducted'] === 1,
                    'results_uploaded' => (int) $r['results_uploaded'] === 1,
                    'question_paper_link' => is_string($r['question_paper_link'] ?? null) ? $r['question_paper_link'] : null,
                    'exam_start_time' => $this->formatIsoUtc(is_string($r['exam_start_time'] ?? null) ? $r['exam_start_time'] : null),
                    'exam_end_time' => $this->formatIsoUtc(is_string($r['exam_end_time'] ?? null) ? $r['exam_end_time'] : null),
                ];
            }
        }

        $examMains = [];
        if ($normTier === null || $normTier === 'term') {
            $mainSql = 'SELECT exam_main_id, school_div_id, max_score, passing_score, title, description,
                               conducted, exam_results_uploaded, exam_start_date, exam_end_date
                        FROM exam_main
                        WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)';
            $mainParams = [':school_id' => $schoolId];
            if ($divFilter !== null) {
                $mainSql .= ' AND school_div_id = :div_id';
                $mainParams[':div_id'] = $divFilter;
            }
            $mainSql .= ' ORDER BY exam_main_id DESC';
            $mainStmt = $this->pdo->prepare($mainSql);
            $mainStmt->execute($mainParams);

            $linkStmt = $this->pdo->prepare(
                'SELECT exam_id FROM exam_main_exam WHERE exam_main_id = :mid AND (is_deleted = 0 OR is_deleted IS NULL) ORDER BY exam_id ASC'
            );
            foreach ($mainStmt->fetchAll(PDO::FETCH_ASSOC) as $mr) {
                $mid = (int) $mr['exam_main_id'];
                $linkStmt->execute([':mid' => $mid]);
                $linkedIds = array_map('intval', $linkStmt->fetchAll(PDO::FETCH_COLUMN));

                $examMains[] = [
                    'exam_main_id' => $mid,
                    'tier' => 'term',
                    'school_div_id' => (int) $mr['school_div_id'],
                    'title' => (string) $mr['title'],
                    'description' => (string) $mr['description'],
                    'max_score' => (int) $mr['max_score'],
                    'passing_score' => (int) $mr['passing_score'],
                    'conducted' => (int) ($mr['conducted'] ?? 0) === 1,
                    'results_uploaded' => (int) ($mr['exam_results_uploaded'] ?? 0) === 1,
                    'linked_exam_ids' => $linkedIds,
                    'exam_start_date' => $this->formatIsoUtc(is_string($mr['exam_start_date'] ?? null) ? $mr['exam_start_date'] : null),
                    'exam_end_date' => $this->formatIsoUtc(is_string($mr['exam_end_date'] ?? null) ? $mr['exam_end_date'] : null),
                ];
            }
        }

        $examPractices = [];
        if ($normTier === null || $normTier === 'practice') {
            $pracSql = 'SELECT ep.*, COALESCE(s.subject_title, "") AS subject_title
                        FROM exam_practice ep
                        LEFT JOIN prime_users pu ON pu.user_prime_id = ep.created_by_user_prime_id
                        LEFT JOIN subjects s ON s.subject_id = ep.subject_id
                        WHERE COALESCE(ep.school_id, pu.school_id) = :school_id
                          AND (ep.is_deleted = 0 OR ep.is_deleted IS NULL)';
            $pracParams = [':school_id' => $schoolId];
            if ($divFilter !== null) {
                $pracSql .= ' AND (ep.school_div_id IS NULL OR ep.school_div_id = :div_id)';
                $pracParams[':div_id'] = $divFilter;
            }
            if ($ownStudentId !== null) {
                $pracSql .= ' AND (COALESCE(ep.is_private, 0) = 0 OR ep.created_by_student_id = :own_stu)';
                $pracParams[':own_stu'] = $ownStudentId;
            }
            $pracSql .= ' ORDER BY ep.exam_practice_id DESC';
            $pracStmt = $this->pdo->prepare($pracSql);
            $pracStmt->execute($pracParams);

            $chapStmt = $this->pdo->prepare(
                'SELECT chapter_id FROM exam_practice_chapters
                 WHERE exam_practice_id = :epid AND (is_deleted = 0 OR is_deleted IS NULL)
                 ORDER BY chapter_id ASC'
            );
            foreach ($pracStmt->fetchAll(PDO::FETCH_ASSOC) as $pr) {
                $epid = (int) $pr['exam_practice_id'];
                $chapStmt->execute([':epid' => $epid]);
                $chapterIds = array_map('intval', $chapStmt->fetchAll(PDO::FETCH_COLUMN));

                $examPractices[] = [
                    'exam_practice_id' => $epid,
                    'tier' => 'practice',
                    'school_id' => $schoolId,
                    'school_div_id' => $pr['school_div_id'] !== null ? (int) $pr['school_div_id'] : null,
                    'course_year_id' => (int) $pr['course_year_id'],
                    'subject_id' => (int) $pr['subject_id'],
                    'subject_title' => (string) $pr['subject_title'],
                    'title' => is_string($pr['title'] ?? null) && $pr['title'] !== ''
                        ? $pr['title']
                        : ((string) $pr['subject_title'] . ' Practice #' . $epid),
                    'description' => is_string($pr['description'] ?? null) ? $pr['description'] : '',
                    'max_marks' => (int) ($pr['max_marks'] ?? 50),
                    'passing_marks' => (int) ($pr['passing_marks'] ?? 20),
                    'is_live' => (int) ($pr['is_live'] ?? 0) === 1,
                    'is_private' => (int) ($pr['is_private'] ?? 0) === 1,
                    'chapter_ids' => $chapterIds,
                    'start_time' => $this->formatIsoUtc(is_string($pr['start_time'] ?? null) ? $pr['start_time'] : null),
                    'end_time' => $this->formatIsoUtc(is_string($pr['end_time'] ?? null) ? $pr['end_time'] : null),
                ];
            }
        }

        return [
            'school_id' => $schoolId,
            'tier_filter' => $normTier,
            'exams' => $exams,
            'exam_mains' => $examMains,
            'exam_practices' => $examPractices,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getExamResults(AuthenticatedSession $session, int $examId): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $examStmt = $this->pdo->prepare(
            'SELECT e.exam_id, e.school_id, e.subject_id, e.school_div_id, e.max_score, e.passing_score,
                    COALESCE(e.title, "") AS title, COALESCE(e.is_deleted, 0) AS is_deleted,
                    COALESCE(s.subject_title, "") AS subject_title
             FROM exam e
             LEFT JOIN subjects s ON s.subject_id = e.subject_id
             WHERE e.exam_id = :id LIMIT 1'
        );
        $examStmt->execute([':id' => $examId]);
        $exam = $examStmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($exam) || (int) $exam['is_deleted'] === 1) {
            throw new NotFoundException('Exam not found');
        }
        if ((int) $exam['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Exam belongs to another school');
        }

        $filterStudentId = $this->resolveScopedStudentId($role, $primeId, $schoolId, $session->activeStudentId, null);

        $sql = 'SELECT er.exam_result_id, er.student_id, er.rank, er.obtained_score,
                       er.teacher_comment_title, er.teacher_comment,
                       ps.roll_number,
                       TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
                FROM exam_results er
                INNER JOIN prime_students ps ON ps.student_id = er.student_id
                WHERE er.exam_id = :exam_id AND er.school_id = :school_id AND (er.is_deleted = 0 OR er.is_deleted IS NULL)';
        $params = [':exam_id' => $examId, ':school_id' => $schoolId];
        if ($filterStudentId !== null) {
            $sql .= ' AND er.student_id = :student_id';
            $params[':student_id'] = $filterStudentId;
        }
        $sql .= ' ORDER BY er.rank ASC, er.obtained_score DESC, er.student_id ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $results = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $results[] = [
                'exam_result_id' => (int) $r['exam_result_id'],
                'student_id' => (int) $r['student_id'],
                'student_name' => trim((string) ($r['student_name'] ?? '')),
                'roll_number' => $r['roll_number'] !== null ? (int) $r['roll_number'] : null,
                'rank' => $r['rank'] !== null ? (int) $r['rank'] : null,
                'obtained_score' => $r['obtained_score'] !== null ? (int) $r['obtained_score'] : null,
                'max_score' => (int) $exam['max_score'],
                'passing_score' => (int) $exam['passing_score'],
                'teacher_comment_title' => is_string($r['teacher_comment_title'] ?? null) ? $r['teacher_comment_title'] : null,
                'teacher_comment' => is_string($r['teacher_comment'] ?? null) ? $r['teacher_comment'] : null,
            ];
        }

        return [
            'exam' => [
                'exam_id' => (int) $exam['exam_id'],
                'school_id' => (int) $exam['school_id'],
                'subject_id' => (int) $exam['subject_id'],
                'subject_title' => (string) $exam['subject_title'],
                'title' => (string) $exam['title'],
                'max_score' => (int) $exam['max_score'],
                'passing_score' => (int) $exam['passing_score'],
            ],
            'results' => $results,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listExamCoachGoals(AuthenticatedSession $session, ?int $studentId): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $filterStudentId = $this->resolveScopedStudentId($role, $primeId, $schoolId, $session->activeStudentId, $studentId);

        $sql = 'SELECT sg.student_goal_id, sg.student_id, sg.subject_student_id, sg.target, sg.predicted, sg.date_goal,
                       ss.subject_id, COALESCE(s.subject_title, "") AS subject_title,
                       es.student_level, es.student_average,
                       TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
                FROM student_goals sg
                INNER JOIN subject_students ss ON ss.subject_student_id = sg.subject_student_id
                INNER JOIN prime_students ps ON ps.student_id = sg.student_id
                LEFT JOIN subjects s ON s.subject_id = ss.subject_id
                LEFT JOIN evaluate_student es ON es.student_id = sg.student_id AND es.subject_id = ss.subject_id
                WHERE ps.school_id = :school_id AND (sg.is_deleted = 0 OR sg.is_deleted IS NULL)';
        $params = [':school_id' => $schoolId];
        if ($filterStudentId !== null) {
            $sql .= ' AND sg.student_id = :student_id';
            $params[':student_id'] = $filterStudentId;
        }
        $sql .= ' ORDER BY sg.student_goal_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $goals = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $goals[] = [
                'student_goal_id' => (int) $r['student_goal_id'],
                'student_id' => (int) $r['student_id'],
                'student_name' => trim((string) ($r['student_name'] ?? '')),
                'subject_id' => (int) $r['subject_id'],
                'subject_title' => (string) $r['subject_title'],
                'target' => (int) $r['target'],
                'predicted' => (int) $r['predicted'],
                'student_level' => $r['student_level'] !== null ? (int) $r['student_level'] : null,
                'student_average' => $r['student_average'] !== null ? (int) $r['student_average'] : null,
                'date_goal' => $this->formatIsoUtc(is_string($r['date_goal'] ?? null) ? $r['date_goal'] : null),
            ];
        }

        return [
            'school_id' => $schoolId,
            'goals' => $goals,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function upsertExamCoachGoal(AuthenticatedSession $session, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $reqStudentId = $this->toPositiveInt($body['student_id'] ?? null);
        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $target = $this->toPositiveInt($body['target'] ?? null);
        $dateGoal = is_string($body['date_goal'] ?? null) && trim($body['date_goal']) !== ''
            ? trim($body['date_goal'])
            : (new DateTimeImmutable('+90 days', new DateTimeZone('UTC')))->format('Y-m-d');

        $errors = [];
        if ($subjectId === null) {
            $errors['subject_id'] = 'subject_id must be a positive integer';
        }
        if ($target === null || $target < 1 || $target > 100) {
            $errors['target'] = 'target must be between 1 and 100';
        }
        if (!preg_match('/^\d{4}-\d{2}-\d{2}$/', $dateGoal)) {
            $errors['date_goal'] = 'date_goal must be YYYY-MM-DD';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        $targetStudentId = $this->resolveScopedStudentId($role, $primeId, $schoolId, $session->activeStudentId, $reqStudentId);
        if ($targetStudentId === null) {
            throw new ValidationException(['student_id' => 'student_id is required']);
        }
        $studentInfo = $this->authService->assertStudentInSchool($targetStudentId, $schoolId);

        /** @var int $subjectId */
        /** @var int $target */
        $subjCheck = $this->pdo->prepare('SELECT subject_id FROM subjects WHERE subject_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
        $subjCheck->execute([':id' => $subjectId]);
        if ($subjCheck->fetchColumn() === false) {
            throw new NotFoundException('Subject not found');
        }

        // Resolve or create subject_students mapping
        $ssStmt = $this->pdo->prepare(
            'SELECT subject_student_id FROM subject_students
             WHERE school_id = :school_id AND student_id = :student_id AND subject_id = :subject_id
               AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $ssStmt->execute([':school_id' => $schoolId, ':student_id' => $targetStudentId, ':subject_id' => $subjectId]);
        $subjectStudentId = $ssStmt->fetchColumn();
        if ($subjectStudentId === false) {
            $insSs = $this->pdo->prepare(
                'INSERT INTO subject_students
                    (subject_id, school_id, school_div_id, school_class_id, student_id, is_deleted, is_deleted_by_student, date_created, date_modified)
                 VALUES
                    (:subject_id, :school_id, :div_id, :class_id, :student_id, 0, 0, NOW(6), NOW(6))'
            );
            $insSs->execute([
                ':subject_id' => $subjectId,
                ':school_id' => $schoolId,
                ':div_id' => $studentInfo['school_div_id'],
                ':class_id' => $studentInfo['school_class_id'],
                ':student_id' => $targetStudentId,
            ]);
            $subjectStudentId = (int) $this->pdo->lastInsertId();
        } else {
            $subjectStudentId = (int) $subjectStudentId;
        }

        $evalStmt = $this->pdo->prepare(
            'SELECT student_average FROM evaluate_student WHERE student_id = :student_id AND subject_id = :subject_id LIMIT 1'
        );
        $evalStmt->execute([':student_id' => $targetStudentId, ':subject_id' => $subjectId]);
        $avg = $evalStmt->fetchColumn();
        $predicted = $avg !== false ? (int) $avg : min(100, max(50, $target - 5));

        $goalCheck = $this->pdo->prepare(
            'SELECT student_goal_id FROM student_goals
             WHERE student_id = :student_id AND subject_student_id = :ss_id AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $goalCheck->execute([':student_id' => $targetStudentId, ':ss_id' => $subjectStudentId]);
        $existingGoalId = $goalCheck->fetchColumn();

        if ($existingGoalId !== false) {
            $goalId = (int) $existingGoalId;
            $this->pdo->prepare(
                'UPDATE student_goals SET target = :target, predicted = :predicted, date_goal = :date_goal, date_modified = NOW(6)
                 WHERE student_goal_id = :id'
            )->execute([
                ':target' => $target,
                ':predicted' => $predicted,
                ':date_goal' => $dateGoal . ' 00:00:00.000000',
                ':id' => $goalId,
            ]);
        } else {
            $this->pdo->prepare(
                'INSERT INTO student_goals (student_id, subject_student_id, target, predicted, is_deleted, date_goal, date_created, date_modified)
                 VALUES (:student_id, :ss_id, :target, :predicted, 0, :date_goal, NOW(6), NOW(6))'
            )->execute([
                ':student_id' => $targetStudentId,
                ':ss_id' => $subjectStudentId,
                ':target' => $target,
                ':predicted' => $predicted,
                ':date_goal' => $dateGoal . ' 00:00:00.000000',
            ]);
            $goalId = (int) $this->pdo->lastInsertId();
        }

        $reloaded = $this->listExamCoachGoals($session, $targetStudentId);
        $goalObj = null;
        foreach ($reloaded['goals'] as $g) {
            if ((int) $g['student_goal_id'] === $goalId) {
                $goalObj = $g;
                break;
            }
        }

        return ['goal' => $goalObj];
    }

    private function resolveScopedStudentId(
        string $role,
        int $primeId,
        int $schoolId,
        ?int $activeStudentId,
        ?int $requestedStudentId
    ): ?int {
        if (in_array($role, ['student', 'junior_kids'], true)) {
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
        if ($requestedStudentId !== null) {
            $this->authService->assertStudentInSchool($requestedStudentId, $schoolId);
        }
        return $requestedStudentId;
    }

    private function requireAdminRole(AuthenticatedSession $session): string
    {
        $role = $session->requireRole();
        if (!in_array($role, ['principal', 'school_admin'], true)) {
            throw new ForbiddenException('forbidden_role', 'This action requires principal or school_admin role');
        }
        return $role;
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
        if (is_string($val) && ctype_digit($val) && (int) $val > 0) {
            return (int) $val;
        }
        return null;
    }
}
