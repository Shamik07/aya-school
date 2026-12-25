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

final class OpsService
{
    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService
    ) {
    }

    /**
     * Public non-PII guest schools summary.
     *
     * @return array<string, mixed>
     */
    public function listGuestSchools(): array
    {
        $stmt = $this->pdo->query(
            'SELECT
                gs.guest_school_id,
                COALESCE(gs.title, "") AS title,
                COALESCE(gs.description, "") AS description,
                COALESCE(gs.abb, "") AS abb,
                gs.website,
                COALESCE(gs.is_prime, 0) AS is_prime,
                ps.school_id
             FROM guest_schools gs
             LEFT JOIN prime_schools ps
               ON ps.guest_school_id = gs.guest_school_id
              AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)
             WHERE (gs.is_deleted = 0 OR gs.is_deleted IS NULL)
             ORDER BY gs.guest_school_id ASC'
        );

        $schools = [];
        if ($stmt !== false) {
            foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
                $schools[] = [
                    'guest_school_id' => (int) $row['guest_school_id'],
                    'school_id' => $row['school_id'] !== null ? (int) $row['school_id'] : null,
                    'title' => (string) $row['title'],
                    'description' => (string) $row['description'],
                    'abb' => (string) $row['abb'],
                    'website' => is_string($row['website'] ?? null) ? $row['website'] : null,
                    'is_prime' => (int) $row['is_prime'] === 1,
                ];
            }
        }

        return ['guest_schools' => $schools];
    }

    /**
     * @return array<string, mixed>
     */
    public function listAttendanceDefaulters(AuthenticatedSession $session, ?int $schoolClassId, ?int $studentId): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $filterStudentId = $studentId;
        if (in_array($role, ['student', 'junior_kids'], true)) {
            $ownId = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($ownId === null) {
                throw new ForbiddenException('forbidden_role', 'Student profile not found for active school');
            }
            if ($studentId !== null && $studentId !== $ownId) {
                throw new ForbiddenException('forbidden_child_link', 'Students may only view their own attendance status');
            }
            $filterStudentId = $ownId;
        } elseif ($role === 'guardian') {
            $target = $studentId ?? $session->activeStudentId;
            if ($target === null) {
                $children = $this->authService->getLinkedChildren($primeId, $schoolId);
                if ($children === []) {
                    throw new ForbiddenException('forbidden_child_link', 'No linked child in active school');
                }
                $target = (int) $children[0]['student_id'];
            }
            $this->authService->assertGuardianChildLink($primeId, $schoolId, $target);
            $filterStudentId = $target;
        } elseif ($studentId !== null) {
            $this->authService->assertStudentInSchool($studentId, $schoolId);
        }

        $sql = 'SELECT
                    dls.defaulters_list_student_id,
                    dls.defaulters_list_id,
                    dls.student_id,
                    dls.total_lectures,
                    dls.lectures_attended,
                    dl.school_class_id,
                    dl.is_subject,
                    dl.subject_id,
                    dl.is_final,
                    COALESCE(sc.class_name, "") AS class_name,
                    s.subject_title,
                    ps.roll_number,
                    TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
                FROM defaulters_list_students dls
                INNER JOIN defaulters_list dl ON dl.defaulters_list_id = dls.defaulters_list_id
                INNER JOIN prime_students ps ON ps.student_id = dls.student_id
                LEFT JOIN school_class sc ON sc.school_class_id = dl.school_class_id
                LEFT JOIN subjects s ON s.subject_id = dl.subject_id
                WHERE dls.school_id = :school_id
                  AND dl.school_id = :school_id2
                  AND (dls.is_deleted = 0 OR dls.is_deleted IS NULL)
                  AND (dl.is_deleted = 0 OR dl.is_deleted IS NULL)';
        $params = [
            ':school_id' => $schoolId,
            ':school_id2' => $schoolId,
        ];

        if ($schoolClassId !== null) {
            $sql .= ' AND dl.school_class_id = :class_id';
            $params[':class_id'] = $schoolClassId;
        }
        if ($filterStudentId !== null) {
            $sql .= ' AND dls.student_id = :student_id';
            $params[':student_id'] = $filterStudentId;
        }
        $sql .= ' ORDER BY dls.defaulters_list_student_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $defaulters = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $total = max(0, (int) $row['total_lectures']);
            $attended = max(0, (int) $row['lectures_attended']);
            $pct = $total > 0 ? round(($attended / $total) * 100.0, 1) : 0.0;
            $defaulters[] = [
                'defaulters_list_student_id' => (int) $row['defaulters_list_student_id'],
                'defaulters_list_id' => (int) $row['defaulters_list_id'],
                'student_id' => (int) $row['student_id'],
                'student_name' => trim((string) ($row['student_name'] ?? '')) !== ''
                    ? trim((string) $row['student_name'])
                    : ('Student #' . (int) $row['student_id']),
                'roll_number' => $row['roll_number'] !== null ? (int) $row['roll_number'] : null,
                'school_class_id' => (int) $row['school_class_id'],
                'class_name' => (string) $row['class_name'],
                'is_subject' => (int) $row['is_subject'] === 1,
                'subject_id' => $row['subject_id'] !== null ? (int) $row['subject_id'] : null,
                'subject_title' => is_string($row['subject_title'] ?? null) ? $row['subject_title'] : null,
                'total_lectures' => $total,
                'lectures_attended' => $attended,
                'attendance_percentage' => $pct,
                'is_final' => (int) $row['is_final'] === 1,
            ];
        }

        return [
            'school_id' => $schoolId,
            'defaulters' => $defaulters,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listEmployeeAttendance(AuthenticatedSession $session, ?string $date, string $mode = 'daily'): array
    {
        $role = $session->requireRole();
        if (!in_array($role, ['teacher', 'principal', 'school_admin', 'main_admin', 'staff', 'trustee'], true)) {
            throw new ForbiddenException('forbidden_role', 'This action requires staff, teacher, or administrator role');
        }
        $schoolId = $session->requireSchoolId();

        if (!in_array($mode, ['daily', 'hourly'], true)) {
            throw new ValidationException(['mode' => 'mode must be daily or hourly']);
        }
        if ($date !== null && !$this->isValidDate($date)) {
            throw new ValidationException(['date' => 'date must be YYYY-MM-DD']);
        }

        $sql = 'SELECT employee_attendance_daily_id, school_id, COALESCE(attendance_title, "") AS attendance_title,
                       attendance_total, attendance_present, attendance_absent, attendance_taken,
                       attendance_date, date_created, date_modified
                FROM employee_attendance_daily
                WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)';
        $params = [':school_id' => $schoolId];
        if ($date !== null) {
            $sql .= ' AND attendance_date = :att_date';
            $params[':att_date'] = $date;
        }
        $sql .= ' ORDER BY attendance_date DESC, employee_attendance_daily_id DESC LIMIT 30';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $records = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $records[] = [
                'employee_attendance_daily_id' => (int) $row['employee_attendance_daily_id'],
                'school_id' => (int) $row['school_id'],
                'title' => (string) $row['attendance_title'],
                'date' => (string) $row['attendance_date'],
                'total' => (int) ($row['attendance_total'] ?? 0),
                'present' => (int) ($row['attendance_present'] ?? 0),
                'absent' => (int) ($row['attendance_absent'] ?? 0),
                'attendance_taken' => (int) ($row['attendance_taken'] ?? 0) === 1,
            ];
        }

        $hourlyRecords = [];
        if ($mode === 'hourly') {
            $hSql = 'SELECT h.employee_attendance_hourly_id, h.employee_attendance_daily_id, h.school_id,
                            COALESCE(h.attendance_title, "") AS attendance_title, h.attendance_total,
                            h.attendance_present, h.attendance_absent, h.attendance_taken,
                            h.attendance_time_start, h.attendance_time_end, d.attendance_date
                     FROM employee_attendance_hourly h
                     INNER JOIN employee_attendance_daily d ON d.employee_attendance_daily_id = h.employee_attendance_daily_id
                     WHERE h.school_id = :school_id AND (h.is_deleted = 0 OR h.is_deleted IS NULL)';
            $hParams = [':school_id' => $schoolId];
            if ($date !== null) {
                $hSql .= ' AND d.attendance_date = :att_date';
                $hParams[':att_date'] = $date;
            }
            $hSql .= ' ORDER BY h.employee_attendance_hourly_id DESC LIMIT 48';
            $hStmt = $this->pdo->prepare($hSql);
            $hStmt->execute($hParams);
            foreach ($hStmt->fetchAll(PDO::FETCH_ASSOC) as $hr) {
                $hourlyRecords[] = [
                    'employee_attendance_hourly_id' => (int) $hr['employee_attendance_hourly_id'],
                    'employee_attendance_daily_id' => (int) $hr['employee_attendance_daily_id'],
                    'school_id' => (int) $hr['school_id'],
                    'title' => (string) $hr['attendance_title'],
                    'date' => (string) $hr['attendance_date'],
                    'time_start' => is_string($hr['attendance_time_start'] ?? null) ? $hr['attendance_time_start'] : null,
                    'time_end' => is_string($hr['attendance_time_end'] ?? null) ? $hr['attendance_time_end'] : null,
                    'total' => (int) ($hr['attendance_total'] ?? 0),
                    'present' => (int) ($hr['attendance_present'] ?? 0),
                    'absent' => (int) ($hr['attendance_absent'] ?? 0),
                    'attendance_taken' => (int) ($hr['attendance_taken'] ?? 0) === 1,
                ];
            }
        }

        $empStmt = $this->pdo->prepare(
            'SELECT e.employee_id, e.employee_reg_id, e.user_prime_id, e.user_sub_account_type,
                    e.shift_start_time, e.shift_end_time, COALESCE(e.has_hourly_attendance, 0) AS has_hourly_attendance,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS full_name
             FROM employees e
             INNER JOIN prime_users pu ON pu.user_prime_id = e.user_prime_id
             WHERE e.school_id = :school_id AND (e.is_deleted = 0 OR e.is_deleted IS NULL)
             ORDER BY e.employee_id ASC'
        );
        $empStmt->execute([':school_id' => $schoolId]);
        $employees = [];
        foreach ($empStmt->fetchAll(PDO::FETCH_ASSOC) as $emp) {
            $employees[] = [
                'employee_id' => (int) $emp['employee_id'],
                'employee_reg_id' => (string) $emp['employee_reg_id'],
                'prime_id' => (int) $emp['user_prime_id'],
                'role' => (string) ($emp['user_sub_account_type'] ?? 'staff'),
                'full_name' => trim((string) ($emp['full_name'] ?? '')) ?: ('Employee #' . (int) $emp['employee_id']),
                'shift_start_time' => is_string($emp['shift_start_time'] ?? null) ? $emp['shift_start_time'] : null,
                'shift_end_time' => is_string($emp['shift_end_time'] ?? null) ? $emp['shift_end_time'] : null,
                'has_hourly_attendance' => (int) $emp['has_hourly_attendance'] === 1,
            ];
        }

        return [
            'school_id' => $schoolId,
            'mode' => $mode,
            'records' => $records,
            'hourly_records' => $hourlyRecords,
            'employees' => $employees,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array{created: bool, payload: array<string, mixed>}
     */
    public function recordEmployeeAttendance(AuthenticatedSession $session, array $body): array
    {
        $role = $session->requireRole();
        if (!in_array($role, ['principal', 'school_admin', 'main_admin'], true) && !($role === 'staff' && $session->activeSubRole === 'staff_type_b')) {
            throw new ForbiddenException('forbidden_role', 'This action requires principal, school_admin, main_admin, or HR staff_type_b');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $rawMode = is_string($body['mode'] ?? null) ? strtolower(trim($body['mode'])) : 'daily';
        $rawQuickFill = $body['quick_fill_status'] ?? ($body['quick_fill'] ?? null);
        $isQuickFill = ($rawMode === 'quick_fill') || $rawQuickFill !== null;
        $mode = $rawMode === 'quick_fill'
            ? (is_string($body['target_mode'] ?? null) && in_array(strtolower(trim($body['target_mode'])), ['daily', 'hourly'], true) ? strtolower(trim($body['target_mode'])) : 'daily')
            : $rawMode;
        $quickFillStatus = null;
        if (is_string($rawQuickFill) && trim($rawQuickFill) !== '') {
            $quickFillStatus = match (strtolower(trim($rawQuickFill))) {
                'all_present', 'mark_all_present', 'present' => 'present',
                'all_absent', 'mark_all_absent', 'absent' => 'absent',
                'late', 'all_late' => 'late',
                default => strtolower(trim($rawQuickFill)),
            };
        } elseif ($rawQuickFill === true || $rawMode === 'quick_fill') {
            $quickFillStatus = 'present';
        }

        $date = is_string($body['date'] ?? null) ? trim($body['date']) : '';
        $hour = $this->toPositiveInt($body['hour'] ?? null) ?? 1;
        $present = $this->toNonNegativeInt($body['present'] ?? null);
        $absent = $this->toNonNegativeInt($body['absent'] ?? null);

        // Build per-employee map if entries or quick_fill provided
        $empEntries = [];
        if ($isQuickFill || isset($body['entries'])) {
            if ($quickFillStatus !== null && !in_array($quickFillStatus, ['present', 'absent', 'late'], true)) {
                throw new ValidationException(['quick_fill_status' => 'quick_fill_status must be present, absent, or late']);
            }
            if ($quickFillStatus !== null) {
                $empStmt = $this->pdo->prepare('SELECT employee_id FROM employees WHERE school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)');
                $empStmt->execute([':sid' => $schoolId]);
                foreach ($empStmt->fetchAll(PDO::FETCH_ASSOC) as $er) {
                    $empEntries[(int) $er['employee_id']] = $quickFillStatus;
                }
            }
            if (isset($body['entries']) && is_array($body['entries'])) {
                foreach ($body['entries'] as $idx => $entry) {
                    if (!is_array($entry)) {
                        throw new ValidationException(["entries.{$idx}" => 'Each entry must be an object']);
                    }
                    $eid = $this->toPositiveInt($entry['employee_id'] ?? null);
                    $st = is_string($entry['status'] ?? null) ? strtolower(trim($entry['status'])) : '';
                    if ($eid === null || !in_array($st, ['present', 'absent', 'late'], true)) {
                        throw new ValidationException(["entries.{$idx}" => 'Valid employee_id and status (present|absent|late) are required']);
                    }
                    $empEntries[$eid] = $st;
                }
            }
            if ($empEntries !== []) {
                $pCount = 0;
                $aCount = 0;
                foreach ($empEntries as $st) {
                    if ($st === 'absent') {
                        $aCount++;
                    } else {
                        $pCount++;
                    }
                }
                $present = $pCount;
                $absent = $aCount;
            }
        }

        $title = is_string($body['title'] ?? null) && trim($body['title']) !== ''
            ? trim($body['title'])
            : ($mode === 'hourly' ? "Staff Hourly Roll {$date} H{$hour}" : "Staff Daily Roll {$date}");

        $errors = [];
        if (!in_array($mode, ['daily', 'hourly'], true)) {
            $errors['mode'] = 'mode must be daily, hourly, or quick_fill';
        }
        if (!$this->isValidDate($date)) {
            $errors['date'] = 'date must be YYYY-MM-DD';
        }
        if ($present === null) {
            $errors['present'] = 'present must be a non-negative integer';
        }
        if ($absent === null) {
            $errors['absent'] = 'absent must be a non-negative integer';
        }
        if (strlen($title) > 255) {
            $errors['title'] = 'title must be at most 255 characters';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $present */
        /** @var int $absent */
        $total = $present + $absent;

        $this->pdo->beginTransaction();
        try {
            $lock = $this->pdo->prepare(
                'SELECT school_id FROM prime_schools WHERE school_id = :school_id FOR UPDATE'
            );
            $lock->execute([':school_id' => $schoolId]);
            if ($lock->fetchColumn() === false) {
                throw new NotFoundException('School not found');
            }

            $find = $this->pdo->prepare(
                'SELECT employee_attendance_daily_id FROM employee_attendance_daily
                 WHERE school_id = :school_id AND attendance_date = :att_date AND (is_deleted = 0 OR is_deleted IS NULL)
                 ORDER BY employee_attendance_daily_id ASC
                 LIMIT 1
                 FOR UPDATE'
            );
            $find->execute([':school_id' => $schoolId, ':att_date' => $date]);
            $existingId = $find->fetchColumn();

            if ($existingId === false) {
                $ins = $this->pdo->prepare(
                    'INSERT INTO employee_attendance_daily
                        (school_id, attendance_title, attendance_total, attendance_present, attendance_absent,
                         attendance_taken, attendance_date, attendance_notification_sent, is_deleted,
                         date_created, date_modified, attendance_taken_by_user_account_id,
                         attendance_taken_by_user_sub_account_type, attendance_taken_by_user_prime_id)
                     VALUES
                        (:school_id, :title, :total, :present, :absent,
                         1, :att_date, 0, 0,
                         NOW(6), NOW(6), :account_id, :role, :prime_id)'
                );
                $ins->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
                $ins->bindValue(':title', $title, PDO::PARAM_STR);
                $ins->bindValue(':total', $total, PDO::PARAM_INT);
                $ins->bindValue(':present', $present, PDO::PARAM_INT);
                $ins->bindValue(':absent', $absent, PDO::PARAM_INT);
                $ins->bindValue(':att_date', $date, PDO::PARAM_STR);
                $ins->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $ins->bindValue(':role', $role, PDO::PARAM_STR);
                $ins->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
                $ins->execute();
                $recordId = (int) $this->pdo->lastInsertId();
                $created = true;
            } else {
                $recordId = (int) $existingId;
                if ($mode === 'daily') {
                    $upd = $this->pdo->prepare(
                        'UPDATE employee_attendance_daily
                         SET attendance_title = :title,
                             attendance_total = :total,
                             attendance_present = :present,
                             attendance_absent = :absent,
                             attendance_taken = 1,
                             attendance_taken_by_user_account_id = :account_id,
                             attendance_taken_by_user_sub_account_type = :role,
                             attendance_taken_by_user_prime_id = :prime_id,
                             date_modified = NOW(6)
                         WHERE employee_attendance_daily_id = :id AND school_id = :school_id'
                    );
                    $upd->bindValue(':title', $title, PDO::PARAM_STR);
                    $upd->bindValue(':total', $total, PDO::PARAM_INT);
                    $upd->bindValue(':present', $present, PDO::PARAM_INT);
                    $upd->bindValue(':absent', $absent, PDO::PARAM_INT);
                    $upd->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                    $upd->bindValue(':role', $role, PDO::PARAM_STR);
                    $upd->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
                    $upd->bindValue(':id', $recordId, PDO::PARAM_INT);
                    $upd->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
                    $upd->execute();
                }
                $created = false;
            }

            $dailyRowIdByEmp = [];
            foreach ($empEntries as $empId => $empStatus) {
                $chkEmp = $this->pdo->prepare('SELECT employee_id FROM employees WHERE employee_id = :eid AND school_id = :sid LIMIT 1');
                $chkEmp->execute([':eid' => $empId, ':sid' => $schoolId]);
                if ($chkEmp->fetchColumn() === false) {
                    throw new ForbiddenException('forbidden_school_access', 'Employee does not belong to active school');
                }
                $isPres = $empStatus === 'absent' ? 0 : 1;
                $isLt = $empStatus === 'late' ? 1 : 0;
                $findRow = $this->pdo->prepare(
                    'SELECT employee_list_daily_attendance_id FROM employee_list_daily_attendance
                     WHERE employee_attendance_daily_id = :did AND employee_id = :eid LIMIT 1'
                );
                $findRow->execute([':did' => $recordId, ':eid' => $empId]);
                $eRowId = $findRow->fetchColumn();
                if ($eRowId !== false) {
                    $dailyRowIdByEmp[$empId] = (int) $eRowId;
                    $this->pdo->prepare(
                        'UPDATE employee_list_daily_attendance
                         SET is_present = :pres, is_late = :lt, manually_set = 1, attendance_taken_at = NOW(6), date_modified = NOW(6)
                         WHERE employee_list_daily_attendance_id = :id'
                    )->execute([':pres' => $isPres, ':lt' => $isLt, ':id' => (int) $eRowId]);
                } else {
                    $this->pdo->prepare(
                        'INSERT INTO employee_list_daily_attendance
                            (employee_attendance_daily_id, employee_id, attendance_for_date, attendance_taken_at,
                             is_present, is_late, is_expected, manually_set, shift_over_notification_sent, is_deleted, date_created, date_modified)
                         VALUES
                            (:did, :eid, :dt, NOW(6), :pres, :lt, 1, 1, 0, 0, NOW(6), NOW(6))'
                    )->execute([':did' => $recordId, ':eid' => $empId, ':dt' => $date, ':pres' => $isPres, ':lt' => $isLt]);
                    $dailyRowIdByEmp[$empId] = (int) $this->pdo->lastInsertId();
                }
            }

            $hourlyId = null;
            if ($mode === 'hourly') {
                $startDt = sprintf('%s %02d:00:00.000000', $date, min(23, max(0, $hour + 7)));
                $endDt = sprintf('%s %02d:00:00.000000', $date, min(23, max(0, $hour + 8)));
                $insH = $this->pdo->prepare(
                    'INSERT INTO employee_attendance_hourly
                        (employee_attendance_daily_id, school_id, attendance_title, attendance_total, attendance_present,
                         attendance_absent, attendance_taken, attendance_time_start, attendance_time_end,
                         attendance_notification_sent, is_deleted, date_created, date_modified,
                         attendance_taken_by_user_account_id, attendance_taken_by_user_sub_account_type, attendance_taken_by_user_prime_id)
                     VALUES
                        (:did, :sid, :title, :tot, :pres, :abs, 1, :st, :et, 0, 0, NOW(6), NOW(6), :acc, :role, :pid)'
                );
                $insH->bindValue(':did', $recordId, PDO::PARAM_INT);
                $insH->bindValue(':sid', $schoolId, PDO::PARAM_INT);
                $insH->bindValue(':title', $title, PDO::PARAM_STR);
                $insH->bindValue(':tot', $total, PDO::PARAM_INT);
                $insH->bindValue(':pres', $present, PDO::PARAM_INT);
                $insH->bindValue(':abs', $absent, PDO::PARAM_INT);
                $insH->bindValue(':st', $startDt, PDO::PARAM_STR);
                $insH->bindValue(':et', $endDt, PDO::PARAM_STR);
                $insH->bindValue(':acc', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $insH->bindValue(':role', $role, PDO::PARAM_STR);
                $insH->bindValue(':pid', $primeId, PDO::PARAM_INT);
                $insH->execute();
                $hourlyId = (int) $this->pdo->lastInsertId();
                $created = true;

                foreach ($empEntries as $empId => $empStatus) {
                    $dRowId = $dailyRowIdByEmp[$empId] ?? null;
                    if ($dRowId === null) {
                        continue;
                    }
                    $this->pdo->prepare(
                        'INSERT INTO employee_list_hourly_attendance
                            (employee_attendance_hourly_id, employee_list_daily_attendance_id, employee_id, attendance_hour,
                             attendance_taken_at, is_present, is_late, is_expected, manually_set, is_deleted, start_time, ending_time, date_created, date_modified)
                         VALUES
                            (:hid, :drid, :eid, :hr, NOW(6), :pres, :lt, 1, 1, 0, :st, :et, NOW(6), NOW(6))'
                    )->execute([
                        ':hid' => $hourlyId,
                        ':drid' => $dRowId,
                        ':eid' => $empId,
                        ':hr' => $hour,
                        ':pres' => $empStatus === 'absent' ? 0 : 1,
                        ':lt' => $empStatus === 'late' ? 1 : 0,
                        ':st' => $startDt,
                        ':et' => $endDt,
                    ]);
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
            'created' => $created,
            'payload' => [
                'record' => [
                    'employee_attendance_daily_id' => $recordId,
                    'employee_attendance_hourly_id' => $hourlyId,
                    'school_id' => $schoolId,
                    'mode' => $mode,
                    'hour' => $mode === 'hourly' ? $hour : null,
                    'title' => $title,
                    'date' => $date,
                    'total' => $total,
                    'present' => $present,
                    'absent' => $absent,
                    'attendance_taken' => true,
                ],
            ],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getSchoolStructure(AuthenticatedSession $session, int $schoolId): array
    {
        $this->authService->assertSchoolMember($session->userId, $schoolId);

        $classStmt = $this->pdo->prepare(
            'SELECT school_class_id, COALESCE(class_name, "") AS class_name, class_abb
             FROM school_class
             WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY school_class_id ASC'
        );
        $classStmt->execute([':school_id' => $schoolId]);

        $divStmt = $this->pdo->prepare(
            'SELECT sd.school_div_id, sd.school_class_id, COALESCE(sd.div_name, "") AS div_name, sd.div_abb,
                    ct.teacher_id AS class_teacher_id,
                    TRIM(CONCAT_WS(" ", pt.teacher_first_name, NULLIF(pt.teacher_middle_name, ""), pt.teacher_last_name)) AS class_teacher_name
             FROM school_div sd
             LEFT JOIN class_teacher ct
               ON ct.school_div_id = sd.school_div_id AND ct.school_id = sd.school_id AND (ct.is_deleted = 0 OR ct.is_deleted IS NULL)
             LEFT JOIN prime_teachers pt ON pt.teacher_id = ct.teacher_id
             WHERE sd.school_id = :school_id AND (sd.is_deleted = 0 OR sd.is_deleted IS NULL)
             ORDER BY sd.school_div_id ASC'
        );
        $divStmt->execute([':school_id' => $schoolId]);

        $subjTeacherStmt = $this->pdo->prepare(
            'SELECT sdt.school_div_id, sdt.subject_id, COALESCE(s.subject_title, "") AS subject_title,
                    sdt.teacher_id,
                    TRIM(CONCAT_WS(" ", pt.teacher_first_name, NULLIF(pt.teacher_middle_name, ""), pt.teacher_last_name)) AS teacher_name
             FROM school_div_teachers sdt
             INNER JOIN subjects s ON s.subject_id = sdt.subject_id
             INNER JOIN prime_teachers pt ON pt.teacher_id = sdt.teacher_id
             WHERE sdt.school_id = :school_id AND (sdt.is_deleted = 0 OR sdt.is_deleted IS NULL)
             ORDER BY sdt.school_div_teacher_id ASC'
        );
        $subjTeacherStmt->execute([':school_id' => $schoolId]);

        $subjectsByDiv = [];
        foreach ($subjTeacherStmt->fetchAll(PDO::FETCH_ASSOC) as $st) {
            $did = (int) $st['school_div_id'];
            $subjectsByDiv[$did][] = [
                'subject_id' => (int) $st['subject_id'],
                'subject_title' => (string) $st['subject_title'],
                'teacher_id' => (int) $st['teacher_id'],
                'teacher_name' => trim((string) ($st['teacher_name'] ?? '')),
            ];
        }

        $monStmt = $this->pdo->prepare(
            'SELECT dm.division_monitor_id, dm.school_div_id, dm.student_id,
                    TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
             FROM division_monitor dm
             INNER JOIN prime_students ps ON ps.student_id = dm.student_id
             WHERE dm.school_id = :school_id AND (dm.is_deleted = 0 OR dm.is_deleted IS NULL)
             ORDER BY dm.division_monitor_id ASC'
        );
        $monStmt->execute([':school_id' => $schoolId]);
        $monitorsByDiv = [];
        $monitors = [];
        foreach ($monStmt->fetchAll(PDO::FETCH_ASSOC) as $m) {
            $did = (int) $m['school_div_id'];
            $item = [
                'division_monitor_id' => (int) $m['division_monitor_id'],
                'school_div_id' => $did,
                'student_id' => (int) $m['student_id'],
                'student_name' => trim((string) ($m['student_name'] ?? '')),
            ];
            $monitorsByDiv[$did][] = $item;
            $monitors[] = $item;
        }

        $divsByClass = [];
        foreach ($divStmt->fetchAll(PDO::FETCH_ASSOC) as $div) {
            $cid = (int) $div['school_class_id'];
            $did = (int) $div['school_div_id'];
            $divsByClass[$cid][] = [
                'school_div_id' => $did,
                'div_name' => (string) $div['div_name'],
                'div_abb' => is_string($div['div_abb'] ?? null) ? $div['div_abb'] : null,
                'class_teacher_id' => $div['class_teacher_id'] !== null ? (int) $div['class_teacher_id'] : null,
                'class_teacher_name' => trim((string) ($div['class_teacher_name'] ?? '')) ?: null,
                'subject_teachers' => $subjectsByDiv[$did] ?? [],
                'monitors' => $monitorsByDiv[$did] ?? [],
            ];
        }

        $classes = [];
        foreach ($classStmt->fetchAll(PDO::FETCH_ASSOC) as $cls) {
            $cid = (int) $cls['school_class_id'];
            $classes[] = [
                'school_class_id' => $cid,
                'class_name' => (string) $cls['class_name'],
                'class_abb' => is_string($cls['class_abb'] ?? null) ? $cls['class_abb'] : null,
                'divisions' => $divsByClass[$cid] ?? [],
            ];
        }

        $roomStmt = $this->pdo->prepare(
            'SELECT class_room_location_id, class_room_title, class_room_description, floor, class_room_abb, is_occupied
             FROM classroom_location
             WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY class_room_location_id ASC'
        );
        $roomStmt->execute([':school_id' => $schoolId]);
        $classrooms = [];
        foreach ($roomStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $classrooms[] = [
                'class_room_location_id' => (int) $r['class_room_location_id'],
                'title' => (string) $r['class_room_title'],
                'description' => is_string($r['class_room_description'] ?? null) ? $r['class_room_description'] : null,
                'floor' => (string) $r['floor'],
                'abb' => is_string($r['class_room_abb'] ?? null) ? $r['class_room_abb'] : null,
                'is_occupied' => (int) ($r['is_occupied'] ?? 0) === 1,
            ];
        }

        return [
            'school_id' => $schoolId,
            'classes' => $classes,
            'classrooms' => $classrooms,
            'monitors' => $monitors,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getSchoolUsers(AuthenticatedSession $session, int $schoolId, ?string $roleFilter): array
    {
        $callerRole = $session->requireRole();
        if ($callerRole !== 'main_admin' && $session->activeSchoolId !== $schoolId) {
            throw new ForbiddenException('forbidden_school', 'Active school context does not match requested school');
        }
        $isStudentCaller = in_array($callerRole, ['student', 'junior_kids'], true);
        if (!$isStudentCaller && !in_array($callerRole, ['teacher', 'principal', 'school_admin', 'main_admin', 'staff', 'trustee'], true)) {
            throw new ForbiddenException('forbidden_role', 'This action requires student, staff, teacher, trustee, or administrator role');
        }
        $callerPrimeId = $this->authService->assertSchoolMember($session->userId, $schoolId);

        $validFilters = ['junior_kids', 'student', 'guardian', 'teacher', 'principal', 'school_admin', 'staff', 'trustee', 'ex_student'];
        if ($roleFilter !== null && !in_array($roleFilter, $validFilters, true)) {
            throw new ValidationException(['role' => 'Invalid role filter']);
        }

        $studentDivFilter = null;
        if ($isStudentCaller) {
            if (!in_array($roleFilter, ['teacher', 'student'], true)) {
                throw new ForbiddenException('forbidden_role', 'Students can only query teachers or classmates');
            }
            if ($roleFilter === 'student') {
                $ownStmt = $this->pdo->prepare(
                    'SELECT student_id, school_div_id, scrapbook_is_open
                     FROM prime_students
                     WHERE prime_id = :pid AND school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)
                     LIMIT 1'
                );
                $ownStmt->execute([':pid' => $callerPrimeId, ':sid' => $schoolId]);
                $ownRow = $ownStmt->fetch(PDO::FETCH_ASSOC);
                if (!is_array($ownRow)) {
                    throw new ForbiddenException('forbidden_role', 'Student profile not found in this school');
                }
                if ($ownRow['scrapbook_is_open'] !== null && (int) $ownRow['scrapbook_is_open'] === 0) {
                    throw new ForbiddenException('friends_disabled', 'Class friends directory is paused by your school');
                }
                $studentDivFilter = (int) $ownRow['school_div_id'];
                $chatStmt = $this->pdo->prepare(
                    'SELECT chat_active
                     FROM aya_context_threads
                     WHERE school_id = :sid
                       AND context_type = "direct_group"
                       AND context_id = :div_id
                       AND is_deleted = 0
                     LIMIT 1'
                );
                $chatStmt->execute([':sid' => $schoolId, ':div_id' => $studentDivFilter]);
                $chatActiveVal = $chatStmt->fetchColumn();
                if ($chatActiveVal !== false && (int) $chatActiveVal === 0) {
                    throw new ForbiddenException('friends_disabled', 'Class friends chat is paused by your school');
                }
            }
        }

        $canSeeStudentPii = in_array($callerRole, ['principal', 'school_admin', 'main_admin'], true)
            || ($callerRole === 'staff' && $session->activeSubRole === 'staff_type_a');

        $users = [];

        if ($roleFilter === null || $roleFilter === 'student' || $roleFilter === 'junior_kids') {
            $sql = 'SELECT ps.student_id AS account_id, ps.prime_id, ps.roll_number, ps.school_class_id, ps.school_div_id,
                        ps.apaar_id, ps.udise_pen,
                        COALESCE(ps.is_junior, 0) AS is_junior, COALESCE(ps.user_sub_account_type, "student") AS sub_role,
                        TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS full_name,
                        ps.student_abb AS abb, ps.student_email_address AS email, ps.student_phone_number AS phone,
                        COALESCE(u.user_blocked, 0) AS user_blocked
                 FROM prime_students ps
                 INNER JOIN prime_users pu ON pu.user_prime_id = ps.prime_id
                 INNER JOIN users u ON u.user_id = pu.user_id
                 WHERE ps.school_id = :school_id AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)';
            $params = [':school_id' => $schoolId];
            if ($studentDivFilter !== null) {
                $sql .= ' AND ps.school_div_id = :div_id';
                $params[':div_id'] = $studentDivFilter;
            }
            $sql .= ' ORDER BY ps.roll_number ASC, ps.student_id ASC';
            $st = $this->pdo->prepare($sql);
            $st->execute($params);
            foreach ($st->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $subCompact = preg_replace('/[\s_-]+/', '', strtolower(trim((string) $r['sub_role']))) ?? '';
                $isJr = ((int) $r['is_junior'] === 1 || in_array($subCompact, ['juniorkids', 'malestudentjr', 'femalestudentjr'], true));
                if ($roleFilter === 'junior_kids' && !$isJr) {
                    continue;
                }
                $roleOut = ($roleFilter === 'junior_kids' || $isJr) ? ($roleFilter === 'student' ? 'student' : 'junior_kids') : 'student';
                if ($isStudentCaller) {
                    $users[] = [
                        'prime_id' => (int) $r['prime_id'],
                        'account_id' => (int) $r['account_id'],
                        'full_name' => trim((string) ($r['full_name'] ?? '')),
                        'roll_number' => $r['roll_number'] !== null ? (int) $r['roll_number'] : null,
                        'role' => $roleOut,
                    ];
                } else {
                    $users[] = [
                        'prime_id' => (int) $r['prime_id'],
                        'account_id' => (int) $r['account_id'],
                        'role' => $roleOut,
                        'sub_role' => $isJr ? 'junior_kids' : 'student',
                        'full_name' => trim((string) ($r['full_name'] ?? '')),
                        'abb' => is_string($r['abb'] ?? null) ? $r['abb'] : null,
                        'email' => ($canSeeStudentPii && is_string($r['email'] ?? null)) ? $r['email'] : null,
                        'phone' => ($canSeeStudentPii && is_string($r['phone'] ?? null)) ? $r['phone'] : null,
                        'user_blocked' => (int) $r['user_blocked'] === 1,
                        'school_class_id' => (int) $r['school_class_id'],
                        'school_div_id' => (int) $r['school_div_id'],
                        'roll_number' => $r['roll_number'] !== null ? (int) $r['roll_number'] : null,
                        'apaar_id' => ($canSeeStudentPii && is_string($r['apaar_id'] ?? null) && $r['apaar_id'] !== '') ? $r['apaar_id'] : null,
                        'udise_pen' => ($canSeeStudentPii && is_string($r['udise_pen'] ?? null) && $r['udise_pen'] !== '') ? $r['udise_pen'] : null,
                    ];
                }
            }
        }

        if ($roleFilter === null || $roleFilter === 'guardian') {
            $st = $this->pdo->prepare(
                'SELECT guardian_id AS account_id, prime_id, student_id, COALESCE(user_sub_account_type, "guardian_type_a") AS sub_role,
                        TRIM(CONCAT_WS(" ", guardian_first_name, NULLIF(guardian_middle_name, ""), guardian_last_name)) AS full_name,
                        guardian_abb AS abb
                 FROM prime_guardians
                 WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)
                 ORDER BY guardian_id ASC'
            );
            $st->execute([':school_id' => $schoolId]);
            $guardiansByPrime = [];
            foreach ($st->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $gPrimeId = (int) $r['prime_id'];
                $gStudentId = (int) $r['student_id'];
                if (isset($guardiansByPrime[$gPrimeId])) {
                    $guardiansByPrime[$gPrimeId]['student_ids'][] = $gStudentId;
                    continue;
                }
                $sub = strtolower((string) $r['sub_role']);
                $guardiansByPrime[$gPrimeId] = [
                    'prime_id' => $gPrimeId,
                    'account_id' => (int) $r['account_id'],
                    'role' => 'guardian',
                    'sub_role' => in_array($sub, ['guardian_type_a', 'guardian_type_b', 'guardian_type_c'], true) ? $sub : 'guardian_type_a',
                    'full_name' => trim((string) ($r['full_name'] ?? '')),
                    'abb' => is_string($r['abb'] ?? null) ? $r['abb'] : null,
                    'student_id' => $gStudentId,
                    'student_ids' => [$gStudentId],
                ];
            }
            foreach ($guardiansByPrime as $guardianRow) {
                $users[] = $guardianRow;
            }
        }

        if ($roleFilter === null || $roleFilter === 'teacher') {
            $st = $this->pdo->prepare(
                'SELECT teacher_id AS account_id, prime_id, teacher_job_title AS job_title,
                        COALESCE(is_class_teacher, 0) AS is_ct, COALESCE(user_sub_account_type, "") AS sub_role,
                        TRIM(CONCAT_WS(" ", teacher_first_name, NULLIF(teacher_middle_name, ""), teacher_last_name)) AS full_name,
                        teacher_abb AS abb
                 FROM prime_teachers
                 WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)
                 ORDER BY teacher_id ASC'
            );
            $st->execute([':school_id' => $schoolId]);
            foreach ($st->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $rawSub = strtolower(trim((string) $r['sub_role']));
                $sub = in_array($rawSub, ['teacher_type_a', 'teacher_type_b'], true)
                    ? $rawSub
                    : ((int) $r['is_ct'] === 1 ? 'teacher_type_a' : 'teacher_type_b');
                $users[] = [
                    'prime_id' => (int) $r['prime_id'],
                    'account_id' => (int) $r['account_id'],
                    'role' => 'teacher',
                    'sub_role' => $sub,
                    'full_name' => trim((string) ($r['full_name'] ?? '')),
                    'abb' => is_string($r['abb'] ?? null) ? $r['abb'] : null,
                    'job_title' => is_string($r['job_title'] ?? null) ? $r['job_title'] : null,
                ];
            }
        }

        if ($roleFilter === null || $roleFilter === 'principal') {
            $st = $this->pdo->prepare(
                'SELECT principal_id AS account_id, prime_id, principal_title AS job_title,
                        TRIM(CONCAT_WS(" ", principal_first_name, NULLIF(principal_middle_name, ""), principal_last_name)) AS full_name,
                        principal_abb AS abb
                 FROM prime_principals
                 WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)
                 ORDER BY principal_id ASC'
            );
            $st->execute([':school_id' => $schoolId]);
            foreach ($st->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $users[] = [
                    'prime_id' => (int) $r['prime_id'],
                    'account_id' => (int) $r['account_id'],
                    'role' => 'principal',
                    'sub_role' => 'principal',
                    'full_name' => trim((string) ($r['full_name'] ?? '')),
                    'abb' => is_string($r['abb'] ?? null) ? $r['abb'] : null,
                    'job_title' => is_string($r['job_title'] ?? null) ? $r['job_title'] : null,
                ];
            }
        }

        if ($roleFilter === null || $roleFilter === 'school_admin') {
            $st = $this->pdo->prepare(
                'SELECT school_admin_id AS account_id, prime_id, school_admin_job_title AS job_title,
                        TRIM(CONCAT_WS(" ", school_admin_first_name, NULLIF(school_admin_middle_name, ""), school_admin_last_name)) AS full_name,
                        school_admin_abb AS abb
                 FROM prime_school_admin
                 WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)
                 ORDER BY school_admin_id ASC'
            );
            $st->execute([':school_id' => $schoolId]);
            foreach ($st->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $users[] = [
                    'prime_id' => (int) $r['prime_id'],
                    'account_id' => (int) $r['account_id'],
                    'role' => 'school_admin',
                    'sub_role' => 'school_admin',
                    'full_name' => trim((string) ($r['full_name'] ?? '')),
                    'abb' => is_string($r['abb'] ?? null) ? $r['abb'] : null,
                    'job_title' => is_string($r['job_title'] ?? null) ? $r['job_title'] : null,
                ];
            }
        }

        if ($roleFilter === null || $roleFilter === 'staff') {
            $st = $this->pdo->prepare(
                'SELECT staff_id AS account_id, prime_id, staff_job_title AS job_title,
                        LOWER(COALESCE(user_sub_account_type, "staff_type_a")) AS sub_role,
                        TRIM(CONCAT_WS(" ", staff_first_name, NULLIF(staff_middle_name, ""), staff_last_name)) AS full_name,
                        staff_abb AS abb
                 FROM prime_staff
                 WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)
                 ORDER BY staff_id ASC'
            );
            $st->execute([':school_id' => $schoolId]);
            foreach ($st->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $rawSub = trim((string) $r['sub_role']);
                $sub = in_array($rawSub, ['staff_type_a', 'staff_type_b', 'staff_type_c', 'staff_type_d'], true) ? $rawSub : 'staff_type_a';
                $users[] = [
                    'prime_id' => (int) $r['prime_id'],
                    'account_id' => (int) $r['account_id'],
                    'role' => 'staff',
                    'sub_role' => $sub,
                    'department_scope' => AuthContextService::resolveDepartmentScope('staff', $sub),
                    'full_name' => trim((string) ($r['full_name'] ?? '')),
                    'abb' => is_string($r['abb'] ?? null) ? $r['abb'] : null,
                    'job_title' => is_string($r['job_title'] ?? null) ? $r['job_title'] : null,
                ];
            }
        }

        if ($roleFilter === null || $roleFilter === 'trustee') {
            $st = $this->pdo->prepare(
                'SELECT trustee_id AS account_id, user_prime_id AS prime_id, trustee_job_title AS job_title,
                        TRIM(CONCAT_WS(" ", trustee_first_name, NULLIF(trustee_middle_name, ""), trustee_last_name)) AS full_name,
                        trustee_abb AS abb
                 FROM prime_trustee
                 WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)
                 ORDER BY trustee_id ASC'
            );
            $st->execute([':school_id' => $schoolId]);
            foreach ($st->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $users[] = [
                    'prime_id' => (int) $r['prime_id'],
                    'account_id' => (int) $r['account_id'],
                    'role' => 'trustee',
                    'sub_role' => 'trustee',
                    'full_name' => trim((string) ($r['full_name'] ?? '')),
                    'abb' => is_string($r['abb'] ?? null) ? $r['abb'] : null,
                    'job_title' => is_string($r['job_title'] ?? null) ? $r['job_title'] : null,
                ];
            }
        }

        if ($roleFilter === null || $roleFilter === 'ex_student') {
            $st = $this->pdo->prepare(
                'SELECT ex_student_id AS account_id, user_prime_id AS prime_id,
                        TRIM(CONCAT_WS(" ", ex_student_first_name, NULLIF(ex_student_middle_name, ""), ex_student_last_name)) AS full_name,
                        ex_student_abb AS abb
                 FROM prime_ex_students
                 WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)
                 ORDER BY ex_student_id ASC'
            );
            $st->execute([':school_id' => $schoolId]);
            foreach ($st->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $users[] = [
                    'prime_id' => (int) $r['prime_id'],
                    'account_id' => (int) $r['account_id'],
                    'role' => 'ex_student',
                    'sub_role' => 'ex_student',
                    'full_name' => trim((string) ($r['full_name'] ?? '')),
                    'abb' => is_string($r['abb'] ?? null) ? $r['abb'] : null,
                ];
            }
        }

        return [
            'school_id' => $schoolId,
            'users' => $users,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listHolidays(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();

        $stmt = $this->pdo->prepare(
            'SELECT h.holiday_id, h.school_id, h.holiday_title, h.holiday_description,
                    h.holiday_from_date, h.holiday_to_date, h.holiday_type, h.number_of_days,
                    hc.school_class_id
             FROM holidays h
             LEFT JOIN holiday_class hc ON hc.holiday_id = h.holiday_id
             WHERE h.school_id = :school_id AND (h.is_deleted = 0 OR h.is_deleted IS NULL)
             ORDER BY h.holiday_from_date ASC, h.holiday_id ASC'
        );
        $stmt->execute([':school_id' => $schoolId]);

        $holidays = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $holidays[] = [
                'holiday_id' => (int) $row['holiday_id'],
                'school_id' => (int) $row['school_id'],
                'title' => (string) $row['holiday_title'],
                'description' => is_string($row['holiday_description'] ?? null) ? $row['holiday_description'] : '',
                'from_date' => (string) $row['holiday_from_date'],
                'to_date' => (string) $row['holiday_to_date'],
                'holiday_type' => is_string($row['holiday_type'] ?? null) ? $row['holiday_type'] : 'school',
                'number_of_days' => (int) ($row['number_of_days'] ?? 1),
                'school_class_id' => $row['school_class_id'] !== null ? (int) $row['school_class_id'] : null,
            ];
        }

        return [
            'school_id' => $schoolId,
            'holidays' => $holidays,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createHoliday(AuthenticatedSession $session, array $body): array
    {
        $role = $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';
        $fromDate = is_string($body['from_date'] ?? null) ? trim($body['from_date']) : '';
        $toDate = is_string($body['to_date'] ?? null) && trim($body['to_date']) !== ''
            ? trim($body['to_date'])
            : $fromDate;
        $holidayType = is_string($body['holiday_type'] ?? null) && trim($body['holiday_type']) !== ''
            ? trim($body['holiday_type'])
            : 'school';
        $schoolClassId = $this->toPositiveInt($body['school_class_id'] ?? null);

        $errors = [];
        if ($title === '' || strlen($title) > 255) {
            $errors['title'] = 'title must be 1..255 characters';
        }
        if (!$this->isValidDate($fromDate)) {
            $errors['from_date'] = 'from_date must be YYYY-MM-DD';
        }
        if (!$this->isValidDate($toDate)) {
            $errors['to_date'] = 'to_date must be YYYY-MM-DD';
        }
        if ($this->isValidDate($fromDate) && $this->isValidDate($toDate) && $toDate < $fromDate) {
            $errors['to_date'] = 'to_date must be on or after from_date';
        }
        if (!in_array($holidayType, ['school', 'class', 'staff', 'all'], true)) {
            $errors['holiday_type'] = 'holiday_type must be school, class, staff, or all';
        }
        if ($holidayType === 'class' && $schoolClassId === null) {
            $errors['school_class_id'] = 'school_class_id is required for class holidays';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        if ($schoolClassId !== null) {
            $this->assertClassInSchool($schoolClassId, $schoolId);
        }

        $fromDt = new DateTimeImmutable($fromDate, new DateTimeZone('UTC'));
        $toDt = new DateTimeImmutable($toDate, new DateTimeZone('UTC'));
        $numDays = (int) $fromDt->diff($toDt)->days + 1;

        $this->pdo->beginTransaction();
        try {
            $ins = $this->pdo->prepare(
                'INSERT INTO holidays
                    (school_id, holiday_title, holiday_description, holiday_from_date, holiday_to_date,
                     holiday_has_image, holiday_image_link, notification_sent, holiday_done, holiday_type,
                     number_of_days, is_deleted, created_by_user_prime_id, created_by_user_account_id,
                     created_by_user_sub_account_type, date_created, date_modified)
                 VALUES
                    (:school_id, :title, :description, :from_date, :to_date,
                     0, NULL, 0, 0, :holiday_type,
                     :num_days, 0, :prime_id, :account_id, :role, NOW(6), NOW(6))'
            );
            $ins->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
            $ins->bindValue(':title', $title, PDO::PARAM_STR);
            $ins->bindValue(':description', $description, PDO::PARAM_STR);
            $ins->bindValue(':from_date', $fromDate, PDO::PARAM_STR);
            $ins->bindValue(':to_date', $toDate, PDO::PARAM_STR);
            $ins->bindValue(':holiday_type', $holidayType, PDO::PARAM_STR);
            $ins->bindValue(':num_days', $numDays, PDO::PARAM_INT);
            $ins->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
            $ins->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':role', $role, PDO::PARAM_STR);
            $ins->execute();
            $holidayId = (int) $this->pdo->lastInsertId();

            match ($holidayType) {
                'all' => $this->pdo->prepare('INSERT INTO holiday_all (holiday_id) VALUES (:id)')->execute([':id' => $holidayId]),
                'staff' => $this->pdo->prepare('INSERT INTO holiday_staff (holiday_id) VALUES (:id)')->execute([':id' => $holidayId]),
                'class' => $this->pdo->prepare('INSERT INTO holiday_class (holiday_id, school_class_id) VALUES (:id, :cid)')->execute([':id' => $holidayId, ':cid' => $schoolClassId]),
                default => $this->pdo->prepare('INSERT INTO holiday_school (holiday_id) VALUES (:id)')->execute([':id' => $holidayId]),
            };

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'holiday' => [
                'holiday_id' => $holidayId,
                'school_id' => $schoolId,
                'title' => $title,
                'description' => $description,
                'from_date' => $fromDate,
                'to_date' => $toDate,
                'holiday_type' => $holidayType,
                'number_of_days' => $numDays,
                'school_class_id' => $schoolClassId,
            ],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listRequests(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $sql = 'SELECT rp.request_principal_id, rp.school_id, rp.title, rp.description,
                       rp.is_replied, rp.is_approved, rp.reply_title, rp.reply_description,
                       rp.created_by_user_prime_id, rp.created_by_user_sub_account_type,
                       rp.date_replied, rp.date_created,
                       TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS requester_name
                FROM request_principal rp
                LEFT JOIN prime_users pu ON pu.user_prime_id = rp.created_by_user_prime_id
                WHERE rp.school_id = :school_id AND (rp.is_deleted = 0 OR rp.is_deleted IS NULL)';
        $params = [':school_id' => $schoolId];
        if (in_array($role, ['student', 'guardian'], true)) {
            $sql .= ' AND rp.created_by_user_prime_id = :prime_id';
            $params[':prime_id'] = $primeId;
        }
        $sql .= ' ORDER BY rp.request_principal_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $requests = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $requests[] = $this->mapRequestRow($row);
        }

        return [
            'school_id' => $schoolId,
            'requests' => $requests,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createRequest(AuthenticatedSession $session, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';

        $errors = [];
        if ($title === '' || strlen($title) > 150) {
            $errors['title'] = 'title must be 1..150 characters';
        }
        if ($description === '' || strlen($description) > 500) {
            $errors['description'] = 'description must be 1..500 characters';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO request_principal
                (school_id, title, description, is_replied, is_approved, is_deleted,
                 replied_by_principal_id, reply_title, reply_description,
                 created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                 date_replied, date_created, date_modified)
             VALUES
                (:school_id, :title, :description, 0, NULL, 0,
                 NULL, NULL, NULL,
                 :prime_id, :account_id, :role,
                 NULL, NOW(6), NOW(6))'
        );
        $ins->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':title', $title, PDO::PARAM_STR);
        $ins->bindValue(':description', $description, PDO::PARAM_STR);
        $ins->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':role', $role, PDO::PARAM_STR);
        $ins->execute();

        $id = (int) $this->pdo->lastInsertId();
        return ['request' => $this->fetchRequestOrFail($id, $schoolId)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function decideRequest(AuthenticatedSession $session, int $requestId, array $body): array
    {
        $role = $this->requireAdminRole($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $existing = $this->fetchRequestOrFail($requestId, $schoolId);

        if (!array_key_exists('approved', $body) || !is_bool($body['approved'])) {
            throw new ValidationException(['approved' => 'approved (boolean) is required']);
        }
        $approved = $body['approved'];
        $replyTitle = is_string($body['reply_title'] ?? null) && trim($body['reply_title']) !== ''
            ? trim($body['reply_title'])
            : ($approved ? 'Approved' : 'Declined');
        $replyDesc = is_string($body['reply_description'] ?? null) ? trim($body['reply_description']) : '';

        if (strlen($replyTitle) > 255) {
            throw new ValidationException(['reply_title' => 'reply_title must be at most 255 characters']);
        }

        $principalId = $this->authService->findRoleEntityId($primeId, $schoolId, 'principal');

        $upd = $this->pdo->prepare(
            'UPDATE request_principal
             SET is_replied = 1,
                 is_approved = :approved,
                 replied_by_principal_id = :principal_id,
                 reply_title = :reply_title,
                 reply_description = :reply_desc,
                 date_replied = NOW(6),
                 date_modified = NOW(6)
             WHERE request_principal_id = :id AND school_id = :school_id'
        );
        $upd->bindValue(':approved', $approved ? 1 : 0, PDO::PARAM_INT);
        $upd->bindValue(':principal_id', $principalId, $principalId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $upd->bindValue(':reply_title', $replyTitle, PDO::PARAM_STR);
        $upd->bindValue(':reply_desc', $replyDesc, PDO::PARAM_STR);
        $upd->bindValue(':id', (int) $existing['request_principal_id'], PDO::PARAM_INT);
        $upd->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
        $upd->execute();

        return ['request' => $this->fetchRequestOrFail($requestId, $schoolId)];
    }

    /**
     * @return array<string, mixed>
     */
    public function listLeaves(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $leaves = [];

        // Staff HR leaves
        if (in_array($role, ['teacher', 'principal', 'school_admin'], true)) {
            $hrSql = 'SELECT rhl.hr_request_leave_application_id AS id, rhl.title, rhl.description,
                             rhl.start_date, rhl.end_date, rhl.is_replied, rhl.is_approved,
                             rhl.reply_title, rhl.created_by_user_prime_id, rhl.created_by_user_sub_account_type,
                             rhl.date_created,
                             TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS requester_name
                      FROM request_hr_leave_application rhl
                      LEFT JOIN prime_users pu ON pu.user_prime_id = rhl.created_by_user_prime_id
                      WHERE rhl.school_id = :school_id AND (rhl.is_deleted = 0 OR rhl.is_deleted IS NULL)';
            $hrParams = [':school_id' => $schoolId];
            if ($role === 'teacher') {
                $hrSql .= ' AND rhl.created_by_user_prime_id = :prime_id';
                $hrParams[':prime_id'] = $primeId;
            }
            $hrSql .= ' ORDER BY rhl.hr_request_leave_application_id DESC';
            $hrStmt = $this->pdo->prepare($hrSql);
            $hrStmt->execute($hrParams);
            foreach ($hrStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $leaves[] = [
                    'leave_id' => (int) $r['id'],
                    'leave_kind' => 'staff',
                    'title' => (string) ($r['title'] ?? ''),
                    'description' => (string) ($r['description'] ?? ''),
                    'start_date' => (string) ($r['start_date'] ?? ''),
                    'end_date' => (string) ($r['end_date'] ?? ''),
                    'status' => $this->resolveApprovalStatus($r['is_replied'], $r['is_approved']),
                    'reply_title' => is_string($r['reply_title'] ?? null) ? $r['reply_title'] : null,
                    'requester_prime_id' => (int) $r['created_by_user_prime_id'],
                    'requester_name' => trim((string) ($r['requester_name'] ?? '')),
                    'requester_role' => (string) ($r['created_by_user_sub_account_type'] ?? ''),
                    'created_at' => $this->formatIsoUtc(is_string($r['date_created'] ?? null) ? $r['date_created'] : null),
                ];
            }
        }

        // Student/guardian leave requests
        $stSql = 'SELECT rct.request_class_teacher_id AS id, rct.title, rct.description,
                         rct.start_date, rct.end_date, rct.is_replied, rct.is_approved,
                         rct.reply_title, rct.created_by_user_prime_id, rct.created_by_user_sub_account_type,
                         rct.date_created,
                         TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS requester_name
                  FROM request_class_teacher rct
                  LEFT JOIN prime_users pu ON pu.user_prime_id = rct.created_by_user_prime_id
                  WHERE rct.school_id = :school_id
                    AND rct.is_leave_application = 1
                    AND (rct.is_deleted = 0 OR rct.is_deleted IS NULL)';
        $stParams = [':school_id' => $schoolId];
        if (in_array($role, ['student', 'guardian'], true)) {
            $stSql .= ' AND rct.created_by_user_prime_id = :prime_id';
            $stParams[':prime_id'] = $primeId;
        }
        $stSql .= ' ORDER BY rct.request_class_teacher_id DESC';
        $stStmt = $this->pdo->prepare($stSql);
        $stStmt->execute($stParams);
        foreach ($stStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $leaves[] = [
                'leave_id' => (int) $r['id'],
                'leave_kind' => 'student',
                'title' => (string) ($r['title'] ?? ''),
                'description' => (string) ($r['description'] ?? ''),
                'start_date' => (string) ($r['start_date'] ?? ''),
                'end_date' => (string) ($r['end_date'] ?? ''),
                'status' => $this->resolveApprovalStatus($r['is_replied'], $r['is_approved']),
                'reply_title' => is_string($r['reply_title'] ?? null) ? $r['reply_title'] : null,
                'requester_prime_id' => (int) $r['created_by_user_prime_id'],
                'requester_name' => trim((string) ($r['requester_name'] ?? '')),
                'requester_role' => (string) ($r['created_by_user_sub_account_type'] ?? ''),
                'created_at' => $this->formatIsoUtc(is_string($r['date_created'] ?? null) ? $r['date_created'] : null),
            ];
        }

        return [
            'school_id' => $schoolId,
            'leaves' => $leaves,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createLeave(AuthenticatedSession $session, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';
        $startDate = is_string($body['start_date'] ?? null) ? trim($body['start_date']) : '';
        $endDate = is_string($body['end_date'] ?? null) && trim($body['end_date']) !== ''
            ? trim($body['end_date'])
            : $startDate;

        $errors = [];
        if ($title === '' || strlen($title) > 150) {
            $errors['title'] = 'title must be 1..150 characters';
        }
        if ($description === '' || strlen($description) > 500) {
            $errors['description'] = 'description must be 1..500 characters';
        }
        if (!$this->isValidDate($startDate)) {
            $errors['start_date'] = 'start_date must be YYYY-MM-DD';
        }
        if (!$this->isValidDate($endDate)) {
            $errors['end_date'] = 'end_date must be YYYY-MM-DD';
        }
        if ($this->isValidDate($startDate) && $this->isValidDate($endDate) && $endDate < $startDate) {
            $errors['end_date'] = 'end_date must be on or after start_date';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        if (in_array($role, ['student', 'guardian'], true)) {
            $studentId = $role === 'student'
                ? $this->authService->findOwnStudentId($primeId, $schoolId)
                : ($session->activeStudentId ?? ($this->authService->getLinkedChildren($primeId, $schoolId)[0]['student_id'] ?? null));
            $classTeacherId = null;
            if ($studentId !== null) {
                if ($role === 'guardian') {
                    $this->authService->assertGuardianChildLink($primeId, $schoolId, (int) $studentId);
                }
                $info = $this->authService->assertStudentInSchool((int) $studentId, $schoolId);
                $ctStmt = $this->pdo->prepare(
                    'SELECT class_teacher_id FROM class_teacher
                     WHERE school_id = :school_id AND school_div_id = :div_id AND (is_deleted = 0 OR is_deleted IS NULL)
                     LIMIT 1'
                );
                $ctStmt->execute([':school_id' => $schoolId, ':div_id' => $info['school_div_id']]);
                $ct = $ctStmt->fetchColumn();
                if ($ct !== false) {
                    $classTeacherId = (int) $ct;
                }
            }

            $ins = $this->pdo->prepare(
                'INSERT INTO request_class_teacher
                    (school_id, class_teacher_id, title, description, is_replied, is_approved, is_deleted,
                     created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                     is_leave_application, start_date, end_date, date_created, date_modified)
                 VALUES
                    (:school_id, :ct_id, :title, :description, 0, NULL, 0,
                     :prime_id, :account_id, :role,
                     1, :start_date, :end_date, NOW(6), NOW(6))'
            );
            $ins->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
            $ins->bindValue(':ct_id', $classTeacherId, $classTeacherId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':title', $title, PDO::PARAM_STR);
            $ins->bindValue(':description', $description, PDO::PARAM_STR);
            $ins->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
            $ins->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':role', $role, PDO::PARAM_STR);
            $ins->bindValue(':start_date', $startDate, PDO::PARAM_STR);
            $ins->bindValue(':end_date', $endDate, PDO::PARAM_STR);
            $ins->execute();
            $leaveId = (int) $this->pdo->lastInsertId();
            $kind = 'student';
        } else {
            $ins = $this->pdo->prepare(
                'INSERT INTO request_hr_leave_application
                    (school_id, title, description, start_date, end_date, is_replied, is_approved, is_deleted,
                     created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                     date_created, date_modified)
                 VALUES
                    (:school_id, :title, :description, :start_date, :end_date, 0, NULL, 0,
                     :prime_id, :account_id, :role,
                     NOW(6), NOW(6))'
            );
            $ins->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
            $ins->bindValue(':title', $title, PDO::PARAM_STR);
            $ins->bindValue(':description', $description, PDO::PARAM_STR);
            $ins->bindValue(':start_date', $startDate, PDO::PARAM_STR);
            $ins->bindValue(':end_date', $endDate, PDO::PARAM_STR);
            $ins->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
            $ins->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':role', $role, PDO::PARAM_STR);
            $ins->execute();
            $leaveId = (int) $this->pdo->lastInsertId();
            $kind = 'staff';
        }

        return [
            'leave' => [
                'leave_id' => $leaveId,
                'leave_kind' => $kind,
                'title' => $title,
                'description' => $description,
                'start_date' => $startDate,
                'end_date' => $endDate,
                'status' => 'pending',
                'requester_prime_id' => $primeId,
                'requester_role' => $role,
            ],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listEnquiries(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $sql = 'SELECT DISTINCT e.enquiry_id, e.guest_school_id, COALESCE(e.enquiry_title, "") AS title,
                       COALESCE(e.enquiry_description, "") AS description,
                       COALESCE(e.enquiry_user_account_type, "") AS account_type,
                       e.enquiry_is_closed, e.last_message, e.total_message_count, e.date_created
                FROM enquiries e
                INNER JOIN prime_schools ps ON ps.guest_school_id = e.guest_school_id
                LEFT JOIN enquiries_prime_users epu ON epu.enquiry_id = e.enquiry_id
                WHERE ps.school_id = :school_id
                  AND (e.is_deleted = 0 OR e.is_deleted IS NULL)';
        $params = [':school_id' => $schoolId];
        if (in_array($role, ['student', 'guardian'], true)) {
            $sql .= ' AND epu.user_prime_id = :prime_id';
            $params[':prime_id'] = $primeId;
        }
        $sql .= ' ORDER BY e.enquiry_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $enquiries = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $enquiries[] = [
                'enquiry_id' => (int) $row['enquiry_id'],
                'school_id' => $schoolId,
                'title' => (string) $row['title'],
                'description' => (string) $row['description'],
                'account_type' => (string) $row['account_type'],
                'is_closed' => (int) ($row['enquiry_is_closed'] ?? 0) === 1,
                'last_message' => is_string($row['last_message'] ?? null) ? $row['last_message'] : null,
                'total_message_count' => (int) ($row['total_message_count'] ?? 0),
                'created_at' => $this->formatIsoUtc(is_string($row['date_created'] ?? null) ? $row['date_created'] : null),
            ];
        }

        return [
            'school_id' => $schoolId,
            'enquiries' => $enquiries,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createEnquiry(AuthenticatedSession $session, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';

        $errors = [];
        if ($title === '' || strlen($title) > 255) {
            $errors['title'] = 'title must be 1..255 characters';
        }
        if ($description === '' || strlen($description) > 1000) {
            $errors['description'] = 'description must be 1..1000 characters';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        $gsStmt = $this->pdo->prepare('SELECT guest_school_id FROM prime_schools WHERE school_id = :school_id LIMIT 1');
        $gsStmt->execute([':school_id' => $schoolId]);
        $guestSchoolId = (int) $gsStmt->fetchColumn();

        $this->pdo->beginTransaction();
        try {
            $ins = $this->pdo->prepare(
                'INSERT INTO enquiries
                    (guest_school_id, is_school_prime, enquiry_type, enquiry_user_account_type,
                     enquiry_title, enquiry_description, enquiry_has_image, enquiry_image_link,
                     enquiry_is_closed, enquiry_room, is_deleted, last_message, total_message_count,
                     created_by_enquiry_user_id, closed_by_enquiry_user_id, date_created, date_modified)
                 VALUES
                    (:gs_id, 1, 1, :role, :title, :description, 0, NULL,
                     0, :room, 0, :last_msg, 1, NULL, NULL, NOW(6), NOW(6))'
            );
            $ins->execute([
                ':gs_id' => $guestSchoolId,
                ':role' => $role,
                ':title' => $title,
                ':description' => $description,
                ':room' => 'enq-room-' . bin2hex(random_bytes(4)),
                ':last_msg' => $description,
            ]);
            $enquiryId = (int) $this->pdo->lastInsertId();

            $insUser = $this->pdo->prepare(
                'INSERT INTO enquiry_users
                    (enquiry_id, user_id, is_mute, is_prime, is_creator, message_read_count, date_created, date_modified)
                 VALUES
                    (:enq_id, :user_id, 0, 1, 1, 1, NOW(6), NOW(6))'
            );
            $insUser->execute([':enq_id' => $enquiryId, ':user_id' => $session->userId]);
            $enquiryUserId = (int) $this->pdo->lastInsertId();

            $this->pdo->prepare(
                'UPDATE enquiries SET created_by_enquiry_user_id = :eu_id WHERE enquiry_id = :enq_id'
            )->execute([':eu_id' => $enquiryUserId, ':enq_id' => $enquiryId]);

            $insPrime = $this->pdo->prepare(
                'INSERT INTO enquiries_prime_users
                    (enquiry_id, enquiry_user_id, user_prime_id, user_account_id, user_sub_account_type)
                 VALUES
                    (:enq_id, :eu_id, :prime_id, :account_id, :role)'
            );
            $insPrime->bindValue(':enq_id', $enquiryId, PDO::PARAM_INT);
            $insPrime->bindValue(':eu_id', $enquiryUserId, PDO::PARAM_INT);
            $insPrime->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
            $insPrime->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insPrime->bindValue(':role', $role, PDO::PARAM_STR);
            $insPrime->execute();

            $this->pdo->prepare(
                'INSERT INTO enquiry_chat_messages (enquiry_id, enquiry_user_id, message, message_type, date_created)
                 VALUES (:enq_id, :eu_id, :msg, "text", NOW(6))'
            )->execute([':enq_id' => $enquiryId, ':eu_id' => $enquiryUserId, ':msg' => $description]);

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'enquiry' => [
                'enquiry_id' => $enquiryId,
                'school_id' => $schoolId,
                'title' => $title,
                'description' => $description,
                'account_type' => $role,
                'is_closed' => false,
                'last_message' => $description,
                'total_message_count' => 1,
            ],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listMedicalEmergencies(AuthenticatedSession $session, ?int $studentId): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $filterStudentId = $studentId;
        if (in_array($role, ['student', 'junior_kids'], true)) {
            $ownId = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($ownId === null) {
                throw new ForbiddenException('forbidden_role', 'Student profile not found for active school');
            }
            if ($studentId !== null && $studentId !== $ownId) {
                throw new ForbiddenException('forbidden_child_link', 'Students may only view their own medical record');
            }
            $filterStudentId = $ownId;
        } elseif ($role === 'guardian') {
            $target = $studentId ?? $session->activeStudentId;
            if ($target === null) {
                $children = $this->authService->getLinkedChildren($primeId, $schoolId);
                if ($children === []) {
                    throw new ForbiddenException('forbidden_child_link', 'No linked child in active school');
                }
                $target = (int) $children[0]['student_id'];
            }
            $this->authService->assertGuardianChildLink($primeId, $schoolId, $target);
            $filterStudentId = $target;
        } elseif ($studentId !== null) {
            $this->authService->assertStudentInSchool($studentId, $schoolId);
        }

        $sql = 'SELECT mes.medical_emergency_student_id, mes.student_id, mes.family_doctor_name,
                       mes.family_doctor_phone_number, mes.blood_group, mes.allergies, mes.special_needs,
                       TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
                FROM medical_emergency_students mes
                INNER JOIN prime_students ps ON ps.student_id = mes.student_id
                WHERE ps.school_id = :school_id AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)';
        $params = [':school_id' => $schoolId];
        if ($filterStudentId !== null) {
            $sql .= ' AND mes.student_id = :student_id';
            $params[':student_id'] = $filterStudentId;
        }
        $sql .= ' ORDER BY mes.medical_emergency_student_id ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);
        $studentRecords = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $studentRecords[] = [
                'medical_emergency_student_id' => (int) $r['medical_emergency_student_id'],
                'student_id' => (int) $r['student_id'],
                'student_name' => trim((string) ($r['student_name'] ?? '')),
                'family_doctor_name' => is_string($r['family_doctor_name'] ?? null) ? $r['family_doctor_name'] : null,
                'family_doctor_phone_number' => is_string($r['family_doctor_phone_number'] ?? null) ? $r['family_doctor_phone_number'] : null,
                'blood_group' => is_string($r['blood_group'] ?? null) ? $r['blood_group'] : null,
                'allergies' => is_string($r['allergies'] ?? null) ? $r['allergies'] : null,
                'special_needs' => is_string($r['special_needs'] ?? null) ? $r['special_needs'] : null,
            ];
        }

        $employeeRecords = [];
        if (in_array($role, ['teacher', 'principal', 'school_admin'], true)) {
            $empStmt = $this->pdo->prepare(
                'SELECT mee.medical_emergency_employee_id, mee.employee_id, mee.family_doctor_name,
                        mee.family_doctor_phone_number, mee.blood_group, mee.allergies, mee.special_needs,
                        mee.emergency_contact_name, mee.emergency_contact_phone_number,
                        TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS employee_name
                 FROM medical_emergency_employees mee
                 INNER JOIN employees e ON e.employee_id = mee.employee_id
                 INNER JOIN prime_users pu ON pu.user_prime_id = e.user_prime_id
                 WHERE e.school_id = :school_id AND (e.is_deleted = 0 OR e.is_deleted IS NULL)
                 ORDER BY mee.medical_emergency_employee_id ASC'
            );
            $empStmt->execute([':school_id' => $schoolId]);
            foreach ($empStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $employeeRecords[] = [
                    'medical_emergency_employee_id' => (int) $r['medical_emergency_employee_id'],
                    'employee_id' => (int) $r['employee_id'],
                    'employee_name' => trim((string) ($r['employee_name'] ?? '')),
                    'blood_group' => is_string($r['blood_group'] ?? null) ? $r['blood_group'] : null,
                    'allergies' => is_string($r['allergies'] ?? null) ? $r['allergies'] : null,
                    'special_needs' => is_string($r['special_needs'] ?? null) ? $r['special_needs'] : null,
                    'emergency_contact_name' => is_string($r['emergency_contact_name'] ?? null) ? $r['emergency_contact_name'] : null,
                    'emergency_contact_phone_number' => is_string($r['emergency_contact_phone_number'] ?? null) ? $r['emergency_contact_phone_number'] : null,
                ];
            }
        }

        return [
            'school_id' => $schoolId,
            'student_records' => $studentRecords,
            'employee_records' => $employeeRecords,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listSupportTickets(AuthenticatedSession $session): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();

        $stmt = $this->pdo->prepare(
            'SELECT DISTINCT cs.client_support_id,
                    COALESCE(cs.client_support_title, "") AS title,
                    COALESCE(cs.client_support_description, "") AS description,
                    COALESCE(cs.client_support_urgency_level, 1) AS urgency_level,
                    COALESCE(cs.client_support_is_closed, 0) AS is_closed,
                    cs.last_message,
                    COALESCE(cs.total_message_count, 0) AS total_message_count,
                    cs.client_support_date_created AS created_at
             FROM client_support cs
             INNER JOIN client_support_prime_users cspu ON cspu.client_support_id = cs.client_support_id
             INNER JOIN prime_users pu ON pu.user_prime_id = cspu.user_prime_id
             WHERE pu.school_id = :school_id AND (cs.is_deleted = 0 OR cs.is_deleted IS NULL)
             ORDER BY cs.client_support_id DESC'
        );
        $stmt->execute([':school_id' => $schoolId]);

        $tickets = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $tickets[] = [
                'ticket_id' => (int) $r['client_support_id'],
                'school_id' => $schoolId,
                'title' => (string) $r['title'],
                'description' => (string) $r['description'],
                'urgency_level' => (int) $r['urgency_level'],
                'is_closed' => (int) $r['is_closed'] === 1,
                'last_message' => is_string($r['last_message'] ?? null) ? $r['last_message'] : null,
                'total_message_count' => (int) $r['total_message_count'],
                'created_at' => $this->formatIsoUtc(is_string($r['created_at'] ?? null) ? $r['created_at'] : null),
            ];
        }

        return [
            'school_id' => $schoolId,
            'tickets' => $tickets,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createSupportTicket(AuthenticatedSession $session, array $body): array
    {
        $role = $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';
        $urgency = $this->toPositiveInt($body['urgency_level'] ?? 2) ?? 2;

        $errors = [];
        if ($title === '' || strlen($title) > 255) {
            $errors['title'] = 'title must be 1..255 characters';
        }
        if ($description === '' || strlen($description) > 1000) {
            $errors['description'] = 'description must be 1..1000 characters';
        }
        if ($urgency < 1 || $urgency > 5) {
            $errors['urgency_level'] = 'urgency_level must be 1..5';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        $this->pdo->beginTransaction();
        try {
            $ins = $this->pdo->prepare(
                'INSERT INTO client_support
                    (client_support_title, client_support_description, client_support_room,
                     client_support_has_image, client_support_urgency_level, user_account_type,
                     client_support_is_closed, is_deleted, is_prime, last_message, total_message_count,
                     created_by_client_support_user_id, closed_by_client_support_user_id,
                     client_support_date_created, client_support_date_modified)
                 VALUES
                    (:title, :description, :room, 0, :urgency, :role,
                     0, 0, 1, :last_msg, 1, NULL, NULL, NOW(6), NOW(6))'
            );
            $ins->execute([
                ':title' => $title,
                ':description' => $description,
                ':room' => 'support-room-' . bin2hex(random_bytes(4)),
                ':urgency' => $urgency,
                ':role' => $role,
                ':last_msg' => $description,
            ]);
            $ticketId = (int) $this->pdo->lastInsertId();

            $insUser = $this->pdo->prepare(
                'INSERT INTO client_support_users
                    (client_support_id, user_id, is_prime, mute_by_user, message_read_count, is_creator, date_created, date_modified)
                 VALUES
                    (:ticket_id, :user_id, 1, 0, 1, 1, NOW(6), NOW(6))'
            );
            $insUser->execute([':ticket_id' => $ticketId, ':user_id' => $session->userId]);
            $csUserId = (int) $this->pdo->lastInsertId();

            $this->pdo->prepare(
                'UPDATE client_support SET created_by_client_support_user_id = :csu WHERE client_support_id = :id'
            )->execute([':csu' => $csUserId, ':id' => $ticketId]);

            $insPrime = $this->pdo->prepare(
                'INSERT INTO client_support_prime_users
                    (client_support_user_id, client_support_id, user_prime_id, user_account_id, user_sub_account_type)
                 VALUES
                    (:csu, :ticket_id, :prime_id, :account_id, :role)'
            );
            $insPrime->bindValue(':csu', $csUserId, PDO::PARAM_INT);
            $insPrime->bindValue(':ticket_id', $ticketId, PDO::PARAM_INT);
            $insPrime->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
            $insPrime->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insPrime->bindValue(':role', $role, PDO::PARAM_STR);
            $insPrime->execute();

            $this->pdo->prepare(
                'INSERT INTO client_support_messages (client_support_user_id, client_support_id, message_text, message_type, date_created)
                 VALUES (:csu, :ticket_id, :msg, "text", NOW(6))'
            )->execute([':csu' => $csUserId, ':ticket_id' => $ticketId, ':msg' => $description]);

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'ticket' => [
                'ticket_id' => $ticketId,
                'school_id' => $schoolId,
                'title' => $title,
                'description' => $description,
                'urgency_level' => $urgency,
                'is_closed' => false,
                'last_message' => $description,
                'total_message_count' => 1,
            ],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchRequestOrFail(int $requestId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT rp.request_principal_id, rp.school_id, rp.title, rp.description,
                    rp.is_replied, rp.is_approved, rp.is_deleted, rp.reply_title, rp.reply_description,
                    rp.created_by_user_prime_id, rp.created_by_user_sub_account_type,
                    rp.date_replied, rp.date_created,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS requester_name
             FROM request_principal rp
             LEFT JOIN prime_users pu ON pu.user_prime_id = rp.created_by_user_prime_id
             WHERE rp.request_principal_id = :id
             LIMIT 1'
        );
        $stmt->execute([':id' => $requestId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($row) || (int) ($row['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('Request not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Request belongs to another school');
        }

        return $this->mapRequestRow($row);
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapRequestRow(array $row): array
    {
        return [
            'request_principal_id' => (int) $row['request_principal_id'],
            'school_id' => (int) $row['school_id'],
            'title' => (string) ($row['title'] ?? ''),
            'description' => (string) ($row['description'] ?? ''),
            'status' => $this->resolveApprovalStatus($row['is_replied'], $row['is_approved']),
            'is_replied' => (int) ($row['is_replied'] ?? 0) === 1,
            'is_approved' => $row['is_approved'] !== null ? ((int) $row['is_approved'] === 1) : null,
            'reply_title' => is_string($row['reply_title'] ?? null) ? $row['reply_title'] : null,
            'reply_description' => is_string($row['reply_description'] ?? null) ? $row['reply_description'] : null,
            'requester_prime_id' => (int) $row['created_by_user_prime_id'],
            'requester_name' => trim((string) ($row['requester_name'] ?? '')),
            'requester_role' => (string) ($row['created_by_user_sub_account_type'] ?? ''),
            'date_replied' => $this->formatIsoUtc(is_string($row['date_replied'] ?? null) ? $row['date_replied'] : null),
            'created_at' => $this->formatIsoUtc(is_string($row['date_created'] ?? null) ? $row['date_created'] : null),
        ];
    }

    private function resolveApprovalStatus(mixed $isReplied, mixed $isApproved): string
    {
        if ((int) ($isReplied ?? 0) === 0) {
            return 'pending';
        }
        return (int) ($isApproved ?? 0) === 1 ? 'approved' : 'rejected';
    }

    private function requireAdminRole(AuthenticatedSession $session): string
    {
        $role = $session->requireRole();
        if (!in_array($role, ['principal', 'school_admin', 'main_admin'], true)) {
            throw new ForbiddenException('forbidden_role', 'This action requires principal or school_admin role');
        }
        return $role;
    }

    private function assertClassInSchool(int $schoolClassId, int $schoolId): void
    {
        $stmt = $this->pdo->prepare(
            'SELECT school_id FROM school_class WHERE school_class_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
        );
        $stmt->execute([':id' => $schoolClassId]);
        $found = $stmt->fetchColumn();
        if ($found === false) {
            throw new NotFoundException('Class not found');
        }
        if ((int) $found !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Class belongs to another school');
        }
    }

    private function isValidDate(string $date): bool
    {
        if (!preg_match('/^\d{4}-\d{2}-\d{2}$/', $date)) {
            return false;
        }
        $dt = DateTimeImmutable::createFromFormat('!Y-m-d', $date, new DateTimeZone('UTC'));
        return $dt instanceof DateTimeImmutable && $dt->format('Y-m-d') === $date;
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

    private function toNonNegativeInt(mixed $val): ?int
    {
        if (is_int($val) && $val >= 0) {
            return $val;
        }
        if (is_string($val) && ctype_digit($val)) {
            return (int) $val;
        }
        return null;
    }
}
