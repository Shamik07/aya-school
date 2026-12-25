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
        $today = (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format('Y-m-d');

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

        if ($targetStudentId !== null) {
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
        }
        $attCounts = $attStmt->fetch(PDO::FETCH_ASSOC) ?: ['total' => 0, 'present_count' => 0];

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

        $assignSql = 'SELECT assignment_id, COALESCE(title, "") AS title, school_div_id, expiry_date
                      FROM assignments
                      WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL) AND (is_closed = 0 OR is_closed IS NULL)';
        $assignParams = [':school_id' => $schoolId];
        if ($targetDivId !== null) {
            $assignSql .= ' AND school_div_id = :div_id';
            $assignParams[':div_id'] = $targetDivId;
        }
        $assignSql .= ' ORDER BY assignment_id DESC LIMIT 5';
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

        $ttSql = 'SELECT COUNT(*) FROM timetable_daily td
                  INNER JOIN timetable t ON t.timetable_id = td.timetable_id
                  WHERE td.school_id = :school_id AND t.timetable_date = :today AND (td.is_deleted = 0 OR td.is_deleted IS NULL)';
        $ttParams = [':school_id' => $schoolId, ':today' => $today];
        if ($targetDivId !== null) {
            $ttSql .= ' AND t.school_div_id = :div_id';
            $ttParams[':div_id'] = $targetDivId;
        }
        $ttStmt = $this->pdo->prepare($ttSql);
        $ttStmt->execute($ttParams);
        $periodsToday = (int) $ttStmt->fetchColumn();

        $periodsToday = max(
            $periodsToday,
            $this->countTemplatePeriodsFallback($schoolId, $targetDivId, $today)
        );

        return [
            'school_id' => $schoolId,
            'school_name' => is_array($schoolRow) ? (string) $schoolRow['school_name'] : ('School #' . $schoolId),
            'school_abb' => is_array($schoolRow) ? (string) $schoolRow['school_abb'] : '',
            'role' => $role,
            'sub_role' => $session->activeSubRole,
            'department_scope' => $session->departmentScope,
            'active_student_id' => $targetStudentId,
            'date' => $today,
            'kpis' => [
                'students_total' => $studentsTotal,
                'attendance_today_present' => (int) ($attCounts['present_count'] ?? 0),
                'attendance_today_total' => (int) ($attCounts['total'] ?? 0),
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
        ];
    }

    private function countTemplatePeriodsFallback(int $schoolId, ?int $targetDivId, string $today): int
    {
        $dt = DateTimeImmutable::createFromFormat('!Y-m-d', $today, new DateTimeZone('UTC'));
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
