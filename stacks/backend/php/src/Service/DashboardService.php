<?php

declare(strict_types=1);

namespace Aya\Service;

use Aya\Exception\ForbiddenException;
use Aya\Security\AuthContextService;
use Aya\Security\AuthenticatedSession;
use DateTimeImmutable;
use DateTimeZone;
use PDO;

final class DashboardService
{
    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService
    ) {
    }

    /**
     * @return array<string, mixed>
     */
    public function getOverview(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();
        $today = (new DateTimeImmutable('now', new DateTimeZone('Asia/Kolkata')))->format('Y-m-d');

        $targetStudentId = null;
        $targetDivId = null;

        if (in_array($role, ['student', 'junior_kids'], true)) {
            $ownStudentId = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($ownStudentId === null) {
                throw new ForbiddenException('forbidden_role', 'Student profile not found for active school');
            }
            $studentInfo = $this->authService->assertStudentInSchool($ownStudentId, $schoolId);
            $targetStudentId = $ownStudentId;
            $targetDivId = $studentInfo['school_div_id'];
        } elseif ($role === 'guardian') {
            $targetStudentId = $session->activeStudentId;
            if ($targetStudentId === null) {
                $children = $this->authService->getLinkedChildren($primeId, $schoolId);
                if ($children !== []) {
                    $targetStudentId = (int) $children[0]['student_id'];
                }
            }
            if ($targetStudentId !== null) {
                $this->authService->assertGuardianChildLink($primeId, $schoolId, $targetStudentId);
                $studentInfo = $this->authService->assertStudentInSchool($targetStudentId, $schoolId);
                $targetDivId = $studentInfo['school_div_id'];
            }
        }

        $schoolStmt = $this->pdo->prepare(
            'SELECT COALESCE(gs.title, CONCAT("School #", ps.school_id)) AS school_name,
                    COALESCE(gs.abb, "") AS school_abb
             FROM prime_schools ps
             LEFT JOIN guest_schools gs ON gs.guest_school_id = ps.guest_school_id
             WHERE ps.school_id = :school_id
             LIMIT 1'
        );
        $schoolStmt->execute([':school_id' => $schoolId]);
        $schoolRow = $schoolStmt->fetch(PDO::FETCH_ASSOC);

        $studentsStmt = $this->pdo->prepare(
            'SELECT COUNT(*) FROM prime_students WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)'
        );
        $studentsStmt->execute([':school_id' => $schoolId]);
        $studentsTotal = (int) $studentsStmt->fetchColumn();

        $canSeeAttendanceToday = in_array($role, [
            'principal',
            'school_admin',
            'trustee',
            'main_admin',
            'teacher',
            'student',
            'junior_kids',
            'guardian',
        ], true);

        if (!$canSeeAttendanceToday) {
            $attCounts = ['total' => 0, 'present_count' => 0];
        } elseif ($targetStudentId !== null) {
            $attStmt = $this->pdo->prepare(
                'SELECT
                    COUNT(*) AS total,
                    COALESCE(SUM(CASE WHEN student_is_present = 1 THEN 1 ELSE 0 END), 0) AS present_count
                 FROM attendance_daily_student_list
                 WHERE school_id = :school_id AND student_id = :student_id AND date = :att_date
                   AND (is_deleted = 0 OR is_deleted IS NULL)'
            );
            $attStmt->execute([
                ':school_id' => $schoolId,
                ':student_id' => $targetStudentId,
                ':att_date' => $today,
            ]);
            $attCounts = $attStmt->fetch(PDO::FETCH_ASSOC) ?: ['total' => 0, 'present_count' => 0];
        } else {
            $attStmt = $this->pdo->prepare(
                'SELECT
                    COUNT(*) AS total,
                    COALESCE(SUM(CASE WHEN student_is_present = 1 THEN 1 ELSE 0 END), 0) AS present_count
                 FROM attendance_daily_student_list
                 WHERE school_id = :school_id AND date = :att_date
                   AND (is_deleted = 0 OR is_deleted IS NULL)'
            );
            $attStmt->execute([
                ':school_id' => $schoolId,
                ':att_date' => $today,
            ]);
            $attCounts = $attStmt->fetch(PDO::FETCH_ASSOC) ?: ['total' => 0, 'present_count' => 0];
        }
        $attTotal = (int) ($attCounts['total'] ?? 0);
        $attPresent = (int) ($attCounts['present_count'] ?? 0);
        if ($attTotal === 0) {
            $attendanceState = 'not_marked';
        } elseif ($attPresent >= $attTotal) {
            $attendanceState = 'all_present';
        } else {
            $attendanceState = 'marked';
        }

        $noticesStmt = $this->pdo->prepare(
            'SELECT notify_id, COALESCE(title, "") AS title, COALESCE(notify_type, "school") AS target_type, date_created
             FROM notify
             WHERE school_id = :school_id
               AND (is_deleted = 0 OR is_deleted IS NULL)
               AND (is_expired = 0 OR is_expired IS NULL)
               AND (notify_expiry_date IS NULL OR notify_expiry_date >= NOW(6))
             ORDER BY date_created DESC, notify_id DESC
             LIMIT 5'
        );
        $noticesStmt->execute([':school_id' => $schoolId]);
        $recentNotices = [];
        foreach ($noticesStmt->fetchAll(PDO::FETCH_ASSOC) as $nRow) {
            $recentNotices[] = [
                'notify_id' => (int) $nRow['notify_id'],
                'title' => (string) $nRow['title'],
                'target_type' => (string) $nRow['target_type'],
                'created_at' => $this->formatIsoUtc(is_string($nRow['date_created'] ?? null) ? $nRow['date_created'] : null),
            ];
        }

        $assignSql = 'SELECT a.assignment_id, COALESCE(a.title, "") AS title, a.school_div_id, a.expiry_date
                      FROM assignments a
                      WHERE a.school_id = :school_id AND (a.is_deleted = 0 OR a.is_deleted IS NULL) AND (a.is_closed = 0 OR a.is_closed IS NULL)';
        $assignParams = [':school_id' => $schoolId];
        if ($targetDivId !== null) {
            $assignSql .= ' AND a.school_div_id = :div_id';
            $assignParams[':div_id'] = $targetDivId;
        }
        if ($targetStudentId !== null) {
            $assignSql .= ' AND NOT EXISTS (
                SELECT 1 FROM assignment_results ar
                WHERE ar.assignment_id = a.assignment_id
                  AND ar.student_id = :student_id
                  AND ar.completed_by_student = 1
                  AND (ar.is_deleted = "0" OR ar.is_deleted IS NULL)
            )';
            $assignParams[':student_id'] = $targetStudentId;
        }
        $assignSql .= ' ORDER BY a.assignment_id DESC LIMIT 5';
        $assignStmt = $this->pdo->prepare($assignSql);
        $assignStmt->execute($assignParams);
        $recentAssignments = [];
        foreach ($assignStmt->fetchAll(PDO::FETCH_ASSOC) as $aRow) {
            $recentAssignments[] = [
                'assignment_id' => (int) $aRow['assignment_id'],
                'title' => (string) $aRow['title'],
                'school_div_id' => (int) $aRow['school_div_id'],
                'expiry_date' => $this->formatIsoUtc(is_string($aRow['expiry_date'] ?? null) ? $aRow['expiry_date'] : null),
            ];
        }

        $canSeeFinance = in_array($role, ['guardian', 'student', 'principal', 'school_admin', 'trustee', 'main_admin'], true)
            || ($role === 'staff' && $session->departmentScope === 'accounts_finance');

        if (!$canSeeFinance) {
            $feeRow = ['cnt' => 0, 'due' => 0.0];
        } elseif ($targetStudentId !== null) {
            $feeStmt = $this->pdo->prepare(
                'SELECT COUNT(*) AS cnt, COALESCE(SUM(COALESCE(f.total_post_tax, 0) - COALESCE(fs.amount_paid, 0)), 0) AS due
                 FROM fee_students fs
                 INNER JOIN fees f ON f.fee_id = fs.fee_id
                 WHERE fs.school_id = :school_id
                   AND fs.student_id = :student_id
                   AND (fs.is_deleted = 0 OR fs.is_deleted IS NULL)
                   AND (fs.is_paid = 0 OR fs.is_paid IS NULL)
                   AND (f.is_deleted = 0 OR f.is_deleted IS NULL)'
            );
            $feeStmt->execute([':school_id' => $schoolId, ':student_id' => $targetStudentId]);
            $feeRow = $feeStmt->fetch(PDO::FETCH_ASSOC) ?: ['cnt' => 0, 'due' => 0.0];
        } else {
            $feeStmt = $this->pdo->prepare(
                'SELECT COUNT(*) AS cnt, COALESCE(SUM(COALESCE(f.total_post_tax, 0) - COALESCE(fs.amount_paid, 0)), 0) AS due
                 FROM fee_students fs
                 INNER JOIN fees f ON f.fee_id = fs.fee_id
                 WHERE fs.school_id = :school_id
                   AND (fs.is_deleted = 0 OR fs.is_deleted IS NULL)
                   AND (fs.is_paid = 0 OR fs.is_paid IS NULL)
                   AND (f.is_deleted = 0 OR f.is_deleted IS NULL)'
            );
            $feeStmt->execute([':school_id' => $schoolId]);
            $feeRow = $feeStmt->fetch(PDO::FETCH_ASSOC) ?: ['cnt' => 0, 'due' => 0.0];
        }

        $reqSql = 'SELECT COUNT(*) FROM request_principal
                   WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL) AND (is_replied = 0 OR is_replied IS NULL)';
        $reqParams = [':school_id' => $schoolId];
        if (in_array($role, ['student', 'junior_kids', 'guardian'], true)) {
            $reqSql .= ' AND created_by_user_prime_id = :prime_id';
            $reqParams[':prime_id'] = $primeId;
        }
        $reqStmt = $this->pdo->prepare($reqSql);
        $reqStmt->execute($reqParams);
        $pendingRequests = (int) $reqStmt->fetchColumn();

        $holStmt = $this->pdo->prepare(
            'SELECT COUNT(*) FROM holidays
             WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL) AND holiday_to_date >= :today'
        );
        $holStmt->execute([':school_id' => $schoolId, ':today' => $today]);
        $upcomingHolidays = (int) $holStmt->fetchColumn();

        $holTodayStmt = $this->pdo->prepare(
            'SELECT holiday_title FROM holidays
             WHERE school_id = :school_id
               AND (is_deleted = 0 OR is_deleted IS NULL)
               AND holiday_from_date <= :today_start
               AND holiday_to_date >= :today_end
             ORDER BY holiday_from_date ASC, holiday_id ASC
             LIMIT 1'
        );
        $holTodayStmt->execute([
            ':school_id' => $schoolId,
            ':today_start' => $today,
            ':today_end' => $today,
        ]);
        $holidayTitleRaw = $holTodayStmt->fetchColumn();
        $isHolidayToday = $holidayTitleRaw !== false;
        $holidayTitle = $isHolidayToday ? (string) $holidayTitleRaw : null;

        $timetableService = new TimetableService($this->pdo, $this->authService);
        $todayPeriods = $timetableService->resolvePeriodsForDate($schoolId, $targetDivId, $today);
        $nonBreakPeriodsCount = count(array_filter(
            $todayPeriods,
            static fn (array $p): bool => empty($p['is_break'])
        ));
        $periodsToday = $nonBreakPeriodsCount > 0
            ? $nonBreakPeriodsCount
            : $this->countTemplatePeriodsFallback($schoolId, $targetDivId, $today);

        $showExecutivePulse = in_array($role, ['principal', 'school_admin', 'trustee'], true)
            || ($role === 'staff' && $session->activeSubRole === 'staff_type_c');
        $executivePulse = $showExecutivePulse ? $this->buildExecutivePulse($schoolId, $today) : null;

        $quickStudy = $role === 'student'
            ? $this->buildQuickStudy($schoolId, $targetDivId)
            : null;

        return [
            'school_id' => $schoolId,
            'school_name' => is_array($schoolRow) ? (string) $schoolRow['school_name'] : ('School #' . $schoolId),
            'school_abb' => is_array($schoolRow) ? (string) $schoolRow['school_abb'] : '',
            'role' => $role,
            'sub_role' => $session->activeSubRole,
            'department_scope' => $session->departmentScope,
            'active_student_id' => $targetStudentId,
            'date' => $today,
            'is_holiday_today' => $isHolidayToday,
            'holiday_title' => $holidayTitle,
            'attendance_state' => $attendanceState,
            'kpis' => [
                'students_total' => $studentsTotal,
                'attendance_today_present' => $attPresent,
                'attendance_today_total' => $attTotal,
                'active_notices' => count($recentNotices),
                'timetable_periods_today' => $periodsToday,
                'pending_assignments' => count($recentAssignments),
                'pending_fees_count' => (int) ($feeRow['cnt'] ?? 0),
                'pending_fees_amount' => round((float) ($feeRow['due'] ?? 0.0), 2),
                'pending_requests' => $pendingRequests,
                'upcoming_holidays' => $upcomingHolidays,
            ],
            'recent_notices' => $recentNotices,
            'recent_assignments' => $recentAssignments,
            'today_periods' => $todayPeriods,
            'executive_pulse' => $executivePulse,
            'quick_study' => $quickStudy,
        ];
    }

    /**
     * Additive compact pulse metrics for leadership & accounts (`principal`, `school_admin`, `trustee`, `staff_type_c`).
     *
     * @return array<string, mixed>
     */
    private function buildExecutivePulse(int $schoolId, string $today): array
    {
        $trendStmt = $this->pdo->prepare(
            'SELECT date AS att_date,
                    COUNT(*) AS total,
                    COALESCE(SUM(CASE WHEN student_is_present = 1 THEN 1 ELSE 0 END), 0) AS present_count
             FROM attendance_daily_student_list
             WHERE school_id = :school_id
               AND date <= :today
               AND (is_deleted = 0 OR is_deleted IS NULL)
             GROUP BY date
             ORDER BY date DESC
             LIMIT 7'
        );
        $trendStmt->execute([':school_id' => $schoolId, ':today' => $today]);
        $trendRows = array_reverse($trendStmt->fetchAll(PDO::FETCH_ASSOC));
        $attendanceTrend = [];
        foreach ($trendRows as $row) {
            $tot = (int) ($row['total'] ?? 0);
            $pres = (int) ($row['present_count'] ?? 0);
            $attendanceTrend[] = [
                'date' => (string) ($row['att_date'] ?? ''),
                'present' => $pres,
                'total' => $tot,
                'pct' => $tot > 0 ? round(($pres / $tot) * 100, 1) : 0.0,
            ];
        }

        $collStmt = $this->pdo->prepare(
            'SELECT
                COALESCE(SUM(COALESCE(fs.amount_paid, 0)), 0) AS collected_inr,
                COALESCE(SUM(COALESCE(f.total_post_tax, 0)), 0) AS target_inr
             FROM fee_students fs
             INNER JOIN fees f ON f.fee_id = fs.fee_id
             WHERE fs.school_id = :school_id
               AND (fs.is_deleted = 0 OR fs.is_deleted IS NULL)
               AND (f.is_deleted = 0 OR f.is_deleted IS NULL)'
        );
        $collStmt->execute([':school_id' => $schoolId]);
        $collRow = $collStmt->fetch(PDO::FETCH_ASSOC) ?: ['collected_inr' => 0.0, 'target_inr' => 0.0];
        $collected = round((float) ($collRow['collected_inr'] ?? 0.0), 2);
        $target = round((float) ($collRow['target_inr'] ?? 0.0), 2);
        $pending = round(max(0.0, $target - $collected), 2);
        $feePct = $target > 0 ? round(min(100.0, ($collected / $target) * 100), 1) : 0.0;

        $cashFlow3m = [];
        try {
            $cfStmt = $this->pdo->prepare(
                'SELECT DATE_FORMAT(cfm.for_the_month_of, "%Y-%m") AS month_key,
                        COALESCE(SUM(CASE WHEN cf.is_income = 1 THEN cf.amount ELSE 0 END), 0) AS income_inr,
                        COALESCE(SUM(CASE WHEN cf.is_income = 0 THEN cf.amount ELSE 0 END), 0) AS expense_inr
                 FROM cash_flow_monthly cfm
                 INNER JOIN cash_flow cf
                   ON cf.cash_flow_monthly_id = cfm.cash_flow_monthly_id
                  AND (cf.is_deleted = 0 OR cf.is_deleted IS NULL)
                 WHERE cfm.school_id = :school_id
                 GROUP BY cfm.for_the_month_of
                 ORDER BY cfm.for_the_month_of DESC
                 LIMIT 3'
            );
            $cfStmt->execute([':school_id' => $schoolId]);
            $cfRows = array_reverse($cfStmt->fetchAll(PDO::FETCH_ASSOC));
            foreach ($cfRows as $cfRow) {
                $cashFlow3m[] = [
                    'month' => (string) ($cfRow['month_key'] ?? ''),
                    'income_inr' => round((float) ($cfRow['income_inr'] ?? 0.0), 2),
                    'expense_inr' => round((float) ($cfRow['expense_inr'] ?? 0.0), 2),
                ];
            }
        } catch (\Throwable) {
            $cashFlow3m = [];
        }

        return [
            'attendance_trend_7d' => $attendanceTrend,
            'fee_collection' => [
                'collected_inr' => $collected,
                'pending_inr' => $pending,
                'target_inr' => $target,
                'pct' => $feePct,
            ],
            'cash_flow_3m' => $cashFlow3m,
        ];
    }

    /**
     * Additive compact study strip for students (`student` role only).
     *
     * @return array<string, mixed>
     */
    private function buildQuickStudy(int $schoolId, ?int $targetDivId): array
    {
        $nextQuizId = null;
        $nextQuizTitle = null;
        try {
            $qSql = 'SELECT quiz_id, COALESCE(title, "") AS title
                     FROM aya_quizzes
                     WHERE school_id = :school_id
                       AND is_published = 1
                       AND is_deleted = 0';
            $qParams = [':school_id' => $schoolId];
            if ($targetDivId !== null) {
                $qSql .= ' AND (school_div_id = :div_id OR school_div_id IS NULL)';
                $qParams[':div_id'] = $targetDivId;
            }
            $qSql .= ' ORDER BY quiz_id ASC LIMIT 1';
            $qStmt = $this->pdo->prepare($qSql);
            $qStmt->execute($qParams);
            $qRow = $qStmt->fetch(PDO::FETCH_ASSOC);
            if (is_array($qRow)) {
                $nextQuizId = (int) $qRow['quiz_id'];
                $nextQuizTitle = (string) $qRow['title'];
            }
        } catch (\Throwable) {
            // Minimal fixtures may omit Stage 2 quiz tables.
        }

        $videoId = null;
        $videoTitle = null;
        try {
            $vSql = 'SELECT video_lecture_id, COALESCE(title, "") AS title
                     FROM aya_video_lectures
                     WHERE school_id = :school_id
                       AND is_published = 1
                       AND is_deleted = 0';
            $vParams = [':school_id' => $schoolId];
            if ($targetDivId !== null) {
                $vSql .= ' AND (school_div_id = :div_id OR school_div_id IS NULL)';
                $vParams[':div_id'] = $targetDivId;
            }
            $vSql .= ' ORDER BY video_lecture_id ASC LIMIT 1';
            $vStmt = $this->pdo->prepare($vSql);
            $vStmt->execute($vParams);
            $vRow = $vStmt->fetch(PDO::FETCH_ASSOC);
            if (is_array($vRow)) {
                $videoId = (int) $vRow['video_lecture_id'];
                $videoTitle = (string) $vRow['title'];
            }
        } catch (\Throwable) {
            // Minimal fixtures may omit Stage 2 video tables.
        }

        return [
            'next_quiz_title' => $nextQuizTitle,
            'next_quiz_id' => $nextQuizId,
            'continue_video_title' => $videoTitle,
            'continue_video_id' => $videoId,
            'word_duel_label' => 'Word Duel',
        ];
    }

    private function countTemplatePeriodsFallback(int $schoolId, ?int $targetDivId, string $today): int
    {
        $dt = DateTimeImmutable::createFromFormat('!Y-m-d', $today, new DateTimeZone('Asia/Kolkata'));
        $dayNumber = $dt instanceof DateTimeImmutable ? (int) $dt->format('N') : 1;

        foreach (array_values(array_unique([$dayNumber, 1])) as $candidateDay) {
            $sql = 'SELECT COUNT(*) FROM timetable_template
                    WHERE school_id = :school_id
                      AND (is_deleted = 0 OR is_deleted IS NULL)
                      AND COALESCE(is_break, 0) = 0
                      AND day_number = :day_number';
            $params = [':school_id' => $schoolId, ':day_number' => $candidateDay];
            if ($targetDivId !== null) {
                $sql .= ' AND school_div_id = :div_id';
                $params[':div_id'] = $targetDivId;
            }
            $stmt = $this->pdo->prepare($sql);
            $stmt->execute($params);
            $cnt = (int) $stmt->fetchColumn();
            if ($cnt > 0) {
                return $cnt;
            }
        }

        if ($targetDivId !== null) {
            $divStmt = $this->pdo->prepare(
                'SELECT COUNT(*) FROM timetable_template
                 WHERE school_id = :school_id
                   AND school_div_id = :div_id
                   AND (is_deleted = 0 OR is_deleted IS NULL)
                   AND COALESCE(is_break, 0) = 0'
            );
            $divStmt->execute([':school_id' => $schoolId, ':div_id' => $targetDivId]);
            $divCnt = (int) $divStmt->fetchColumn();
            if ($divCnt > 0) {
                return $divCnt;
            }
        }

        $schoolStmt = $this->pdo->prepare(
            'SELECT COUNT(*) FROM timetable_template
             WHERE school_id = :school_id
               AND (is_deleted = 0 OR is_deleted IS NULL)
               AND COALESCE(is_break, 0) = 0'
        );
        $schoolStmt->execute([':school_id' => $schoolId]);
        return (int) $schoolStmt->fetchColumn();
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
}
