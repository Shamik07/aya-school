<?php

declare(strict_types=1);

namespace Aya\Service;

use Aya\Exception\ForbiddenException;
use Aya\Exception\NotFoundException;
use Aya\Exception\ValidationException;
use Aya\Security\AuthContextService;
use Aya\Security\AuthenticatedSession;
use DateTimeImmutable;
use PDO;
use Throwable;

final class AttendanceService
{
    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService
    ) {
    }

    /**
     * @return array<string, mixed>
     */
    public function getAttendance(
        AuthenticatedSession $session,
        string $mode,
        string $date,
        ?int $schoolDivId,
        ?int $studentId
    ): array {
        $this->assertValidMode($mode);
        $this->assertValidDate($date);

        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $filterStudentId = null;
        $filterDivId = $schoolDivId;

        if (in_array($role, ['student', 'junior_kids'], true)) {
            $ownStudentId = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($ownStudentId === null) {
                throw new ForbiddenException('forbidden_role', 'Student profile not found for active school');
            }
            if ($studentId !== null && $studentId !== $ownStudentId) {
                throw new ForbiddenException('forbidden_child_link', 'Students may only read their own attendance');
            }
            $studentInfo = $this->authService->assertStudentInSchool($ownStudentId, $schoolId);
            if ($schoolDivId !== null && $schoolDivId !== $studentInfo['school_div_id']) {
                throw new ForbiddenException('forbidden_school_access', 'Student does not belong to requested division');
            }
            $filterStudentId = $ownStudentId;
        } elseif ($role === 'guardian') {
            $targetStudentId = $studentId ?? $session->activeStudentId;
            if ($targetStudentId === null) {
                $children = $this->authService->getLinkedChildren($primeId, $schoolId);
                if ($children === []) {
                    throw new ForbiddenException('forbidden_child_link', 'No linked child in active school');
                }
                $targetStudentId = (int) $children[0]['student_id'];
            }
            $this->authService->assertGuardianChildLink($primeId, $schoolId, $targetStudentId);
            $studentInfo = $this->authService->assertStudentInSchool($targetStudentId, $schoolId);
            if ($schoolDivId !== null && $schoolDivId !== $studentInfo['school_div_id']) {
                throw new ForbiddenException('forbidden_school_access', 'Student does not belong to requested division');
            }
            $filterStudentId = $targetStudentId;
        } else {
            if ($schoolDivId !== null) {
                $this->authService->assertDivisionInSchool($schoolDivId, $schoolId);
            }
            if ($studentId !== null) {
                $this->authService->assertStudentInSchool($studentId, $schoolId);
                $filterStudentId = $studentId;
            }
        }

        if ($mode === 'daily') {
            $records = $this->fetchDailyRecords($schoolId, $date, $filterDivId, $filterStudentId);
        } elseif ($mode === 'period') {
            $records = $this->fetchPeriodRecords($schoolId, $date, $filterDivId, $filterStudentId);
        } elseif ($mode === 'absentees') {
            $daily = $this->fetchDailyRecords($schoolId, $date, $filterDivId, $filterStudentId);
            $records = array_values(array_filter(
                $daily,
                static fn (array $r): bool => $r['status'] !== 'present'
            ));
        } else {
            $records = $this->fetchDefaulterRecords($schoolId, $filterDivId, $filterStudentId);
        }

        $total = count($records);
        $absent = count(array_filter(
            $records,
            static fn (array $r): bool => ($r['status'] ?? '') === 'absent'
        ));
        if ($total === 0) {
            $attendanceState = 'not_marked';
        } elseif ($absent === 0) {
            $attendanceState = 'all_present';
        } else {
            $attendanceState = 'marked';
        }

        return [
            'school_id' => $schoolId,
            'date' => $date,
            'mode' => $mode,
            'attendance_state' => $attendanceState,
            'records' => $records,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array{created: bool, payload: array<string, mixed>}
     */
    public function recordAttendance(AuthenticatedSession $session, array $body): array
    {
        $role = $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $rawMode = is_string($body['mode'] ?? null) ? trim($body['mode']) : 'daily';
        $isQuickFillMode = ($rawMode === 'quick_fill');
        $mode = $isQuickFillMode
            ? (is_string($body['target_mode'] ?? null) && in_array(trim($body['target_mode']), ['daily', 'period'], true) ? trim($body['target_mode']) : 'daily')
            : $rawMode;
        $rawQuickFill = $body['quick_fill_status'] ?? ($body['quick_fill'] ?? null);
        $quickFillStatus = null;
        if (is_string($rawQuickFill) && trim($rawQuickFill) !== '') {
            $quickFillStatus = match (strtolower(trim($rawQuickFill))) {
                'all_present', 'mark_all_present', 'present' => 'present',
                'all_absent', 'mark_all_absent', 'absent' => 'absent',
                'late', 'all_late' => 'late',
                default => strtolower(trim($rawQuickFill)),
            };
        } elseif ($rawQuickFill === true || $isQuickFillMode) {
            $quickFillStatus = 'present';
        }
        $date = is_string($body['date'] ?? null) ? trim($body['date']) : '';
        $schoolDivId = $this->toPositiveInt($body['school_div_id'] ?? null);
        $timetableIdInput = $this->toPositiveInt($body['timetable_id'] ?? null);
        $timetableDailyIdInput = $this->toPositiveInt($body['timetable_daily_id'] ?? null);
        $entries = $body['entries'] ?? null;

        $fields = [];
        if (!in_array($rawMode, ['daily', 'period', 'quick_fill'], true)) {
            $fields['mode'] = 'mode must be daily, period, or quick_fill';
        }
        if ($quickFillStatus !== null && !in_array($quickFillStatus, ['present', 'absent', 'late'], true)) {
            $fields['quick_fill_status'] = 'quick_fill_status must be present, absent, or late';
        }
        if (!$this->isValidDate($date)) {
            $fields['date'] = 'date must be YYYY-MM-DD';
        }
        if ($schoolDivId === null) {
            $fields['school_div_id'] = 'school_div_id must be a positive integer';
        }
        if ($quickFillStatus === null && (!is_array($entries) || $entries === [])) {
            $fields['entries'] = 'entries must be a non-empty array (unless quick_fill is used)';
        }
        if ($fields !== []) {
            throw new ValidationException($fields);
        }

        /** @var int $schoolDivId */
        $division = $this->authService->assertDivisionInSchool($schoolDivId, $schoolId);
        $schoolClassId = $division['school_class_id'];

        $validatedEntries = [];
        if ($quickFillStatus !== null) {
            $divStudents = $this->pdo->prepare(
                'SELECT student_id FROM prime_students
                 WHERE school_id = :sid AND school_div_id = :did AND (is_deleted = 0 OR is_deleted IS NULL)
                 ORDER BY roll_number ASC, student_id ASC'
            );
            $divStudents->execute([':sid' => $schoolId, ':did' => $schoolDivId]);
            foreach ($divStudents->fetchAll(PDO::FETCH_ASSOC) as $stRow) {
                $validatedEntries[(int) $stRow['student_id']] = $quickFillStatus;
            }
            if ($validatedEntries === []) {
                throw new ValidationException(['school_div_id' => 'Division has no active students for quick_fill']);
            }
            if (isset($body['exception_student_ids']) && is_array($body['exception_student_ids'])) {
                $flipped = $quickFillStatus === 'absent' ? 'present' : 'absent';
                foreach ($body['exception_student_ids'] as $exRaw) {
                    $exId = $this->toPositiveInt($exRaw);
                    if ($exId !== null && isset($validatedEntries[$exId])) {
                        $validatedEntries[$exId] = $flipped;
                    }
                }
            }
        }

        if (is_array($entries)) {
            foreach ($entries as $idx => $entry) {
                if (!is_array($entry)) {
                    throw new ValidationException(["entries.{$idx}" => 'Each entry must be an object']);
                }
                $sid = $this->toPositiveInt($entry['student_id'] ?? null);
                $status = is_string($entry['status'] ?? null) ? trim($entry['status']) : '';
                if ($sid === null) {
                    throw new ValidationException(["entries.{$idx}.student_id" => 'student_id must be a positive integer']);
                }
                if (!in_array($status, ['present', 'absent', 'late'], true)) {
                    throw new ValidationException(["entries.{$idx}.status" => 'status must be present, absent, or late']);
                }
                $this->authService->assertStudentInSchool($sid, $schoolId);
                $validatedEntries[$sid] = $status;
            }
        }

        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $this->pdo->beginTransaction();
        try {
            if ($mode === 'daily') {
                $result = $this->upsertDailyAttendance(
                    $schoolId,
                    $schoolClassId,
                    $schoolDivId,
                    $date,
                    $timetableIdInput,
                    $primeId,
                    $actorEntityId,
                    $role,
                    $validatedEntries
                );
            } else {
                $result = $this->upsertPeriodAttendance(
                    $schoolId,
                    $schoolClassId,
                    $schoolDivId,
                    $date,
                    $timetableIdInput,
                    $timetableDailyIdInput,
                    $primeId,
                    $actorEntityId,
                    $role,
                    $validatedEntries
                );
            }

            $this->pdo->commit();
            return $result;
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }
    }

    /**
     * @param array<int, string> $entriesByStudentId
     * @return array{created: bool, payload: array<string, mixed>}
     */
    private function upsertDailyAttendance(
        int $schoolId,
        int $schoolClassId,
        int $schoolDivId,
        string $date,
        ?int $timetableIdInput,
        int $primeId,
        ?int $actorEntityId,
        string $role,
        array $entriesByStudentId
    ): array {
        $timetableId = $this->resolveOrCreateTimetableId($schoolId, $schoolDivId, $date, $timetableIdInput);
        $classTeacherId = $this->findActiveClassTeacherId($schoolId, $schoolDivId);

        $existingStmt = $this->pdo->prepare(
            'SELECT attendance_daily_id FROM attendance_daily
             WHERE school_id = :school_id AND school_div_id = :div_id AND timetable_id = :tt_id
             LIMIT 1'
        );
        $existingStmt->execute([
            ':school_id' => $schoolId,
            ':div_id' => $schoolDivId,
            ':tt_id' => $timetableId,
        ]);
        $existingId = $existingStmt->fetchColumn();
        $isCreated = ($existingId === false);

        $upsertHeader = $this->pdo->prepare(
            'INSERT INTO attendance_daily
                (school_id, school_div_id, timetable_id, attendance_title, attendance_time_start, attendance_time_end,
                 attendance_total, attendance_present, attendance_absent, attendance_taken, attendance_notification_sent,
                 is_deleted, attendance_taken_by_user_prime_id, attendance_taken_by_user_account_id,
                 attendance_taken_by_user_sub_account_type, date_created, date_modified)
             VALUES
                (:school_id, :div_id, :tt_id, :title, :t_start, :t_end,
                 0, 0, 0, 1, 0,
                 0, :prime_id, :account_id, :role, NOW(6), NOW(6))
             ON DUPLICATE KEY UPDATE
                attendance_taken = 1,
                is_deleted = 0,
                attendance_taken_by_user_prime_id = VALUES(attendance_taken_by_user_prime_id),
                attendance_taken_by_user_account_id = VALUES(attendance_taken_by_user_account_id),
                attendance_taken_by_user_sub_account_type = VALUES(attendance_taken_by_user_sub_account_type),
                date_modified = NOW(6)'
        );
        $upsertHeader->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
        $upsertHeader->bindValue(':div_id', $schoolDivId, PDO::PARAM_INT);
        $upsertHeader->bindValue(':tt_id', $timetableId, PDO::PARAM_INT);
        $upsertHeader->bindValue(':title', 'Daily Attendance ' . $date, PDO::PARAM_STR);
        $upsertHeader->bindValue(':t_start', $date . ' 08:00:00.000000', PDO::PARAM_STR);
        $upsertHeader->bindValue(':t_end', $date . ' 09:00:00.000000', PDO::PARAM_STR);
        $upsertHeader->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
        $upsertHeader->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $upsertHeader->bindValue(':role', $role, PDO::PARAM_STR);
        $upsertHeader->execute();

        $existingStmt->execute([
            ':school_id' => $schoolId,
            ':div_id' => $schoolDivId,
            ':tt_id' => $timetableId,
        ]);
        $attendanceDailyId = (int) $existingStmt->fetchColumn();

        $upsertRow = $this->pdo->prepare(
            'INSERT INTO attendance_daily_student_list
                (school_id, attendance_daily_id, school_class_id, school_div_id, class_teacher_id, student_id,
                 date, is_deleted, student_is_present, student_is_late, student_is_expected,
                 check_in_submitted, school_over_notification_sent, date_created, date_modified)
             VALUES
                (:school_id, :att_id, :class_id, :div_id, :ct_id, :student_id,
                 :att_date, 0, :is_present, :is_late, 1,
                 0, 0, NOW(6), NOW(6))
             ON DUPLICATE KEY UPDATE
                class_teacher_id = VALUES(class_teacher_id),
                school_class_id = VALUES(school_class_id),
                school_div_id = VALUES(school_div_id),
                date = VALUES(date),
                is_deleted = 0,
                student_is_present = VALUES(student_is_present),
                student_is_late = VALUES(student_is_late),
                student_is_expected = 1,
                date_modified = NOW(6)'
        );

        foreach ($entriesByStudentId as $studentId => $status) {
            [$isPresent, $isLate] = $this->mapStatusFlags($status);
            $upsertRow->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
            $upsertRow->bindValue(':att_id', $attendanceDailyId, PDO::PARAM_INT);
            $upsertRow->bindValue(':class_id', $schoolClassId, PDO::PARAM_INT);
            $upsertRow->bindValue(':div_id', $schoolDivId, PDO::PARAM_INT);
            $upsertRow->bindValue(':ct_id', $classTeacherId, $classTeacherId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $upsertRow->bindValue(':student_id', $studentId, PDO::PARAM_INT);
            $upsertRow->bindValue(':att_date', $date, PDO::PARAM_STR);
            $upsertRow->bindValue(':is_present', $isPresent, PDO::PARAM_INT);
            $upsertRow->bindValue(':is_late', $isLate, PDO::PARAM_INT);
            $upsertRow->execute();
        }

        $countsStmt = $this->pdo->prepare(
            'SELECT
                COUNT(*) AS total,
                COALESCE(SUM(CASE WHEN student_is_present = 1 THEN 1 ELSE 0 END), 0) AS present_count,
                COALESCE(SUM(CASE WHEN student_is_present = 0 THEN 1 ELSE 0 END), 0) AS absent_count
             FROM attendance_daily_student_list
             WHERE attendance_daily_id = :att_id
               AND (is_deleted = 0 OR is_deleted IS NULL)'
        );
        $countsStmt->execute([':att_id' => $attendanceDailyId]);
        $counts = $countsStmt->fetch(PDO::FETCH_ASSOC);

        $total = (int) ($counts['total'] ?? 0);
        $present = (int) ($counts['present_count'] ?? 0);
        $absent = (int) ($counts['absent_count'] ?? 0);

        $updCounts = $this->pdo->prepare(
            'UPDATE attendance_daily
             SET attendance_total = :total,
                 attendance_present = :present,
                 attendance_absent = :absent,
                 date_modified = NOW(6)
             WHERE attendance_daily_id = :att_id'
        );
        $updCounts->execute([
            ':total' => $total,
            ':present' => $present,
            ':absent' => $absent,
            ':att_id' => $attendanceDailyId,
        ]);

        $records = $this->fetchDailyRecords($schoolId, $date, $schoolDivId, null);

        return [
            'created' => $isCreated,
            'payload' => [
                'attendance_id' => $attendanceDailyId,
                'school_id' => $schoolId,
                'school_div_id' => $schoolDivId,
                'date' => $date,
                'total' => $total,
                'present' => $present,
                'absent' => $absent,
                'records' => $records,
            ],
        ];
    }

    /**
     * @param array<int, string> $entriesByStudentId
     * @return array{created: bool, payload: array<string, mixed>}
     */
    private function upsertPeriodAttendance(
        int $schoolId,
        int $schoolClassId,
        int $schoolDivId,
        string $date,
        ?int $timetableIdInput,
        ?int $timetableDailyIdInput,
        int $primeId,
        ?int $actorEntityId,
        string $role,
        array $entriesByStudentId
    ): array {
        $ttDaily = $this->resolveOrCreateTimetableDaily(
            $schoolId,
            $schoolDivId,
            $date,
            $timetableIdInput,
            $timetableDailyIdInput,
            $primeId,
            $role === 'teacher' ? $actorEntityId : null
        );
        $timetableDailyId = $ttDaily['timetable_daily_id'];
        $subjectId = $ttDaily['subject_id'];
        $periodNumber = $ttDaily['period_number'];
        $teacherId = $ttDaily['teacher_id'];

        $existingStmt = $this->pdo->prepare(
            'SELECT attendance_period_id FROM attendance_period
             WHERE school_id = :school_id AND timetable_daily_id = :ttd_id
             LIMIT 1'
        );
        $existingStmt->execute([
            ':school_id' => $schoolId,
            ':ttd_id' => $timetableDailyId,
        ]);
        $isCreated = ($existingStmt->fetchColumn() === false);

        $upsertHeader = $this->pdo->prepare(
            'INSERT INTO attendance_period
                (teacher_id, school_id, timetable_daily_id, attendance_title, attendance_time_start, attendance_time_end,
                 attendance_total, attendance_present, attendance_absent, attendance_taken, attendance_notification_sent,
                 is_deleted, attendance_taken_by_user_account_id, attendance_taken_by_user_sub_account_type,
                 attendance_taken_by_user_prime_id, date_created, date_modified)
             VALUES
                (:teacher_id, :school_id, :ttd_id, :title, :t_start, :t_end,
                 0, 0, 0, 1, 0,
                 0, :account_id, :role, :prime_id, NOW(6), NOW(6))
             ON DUPLICATE KEY UPDATE
                attendance_taken = 1,
                is_deleted = 0,
                attendance_taken_by_user_prime_id = VALUES(attendance_taken_by_user_prime_id),
                attendance_taken_by_user_account_id = VALUES(attendance_taken_by_user_account_id),
                attendance_taken_by_user_sub_account_type = VALUES(attendance_taken_by_user_sub_account_type),
                date_modified = NOW(6)'
        );
        $upsertHeader->bindValue(':teacher_id', $teacherId, PDO::PARAM_INT);
        $upsertHeader->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
        $upsertHeader->bindValue(':ttd_id', $timetableDailyId, PDO::PARAM_INT);
        $upsertHeader->bindValue(':title', 'Period Attendance ' . $date, PDO::PARAM_STR);
        $upsertHeader->bindValue(':t_start', $date . ' 09:00:00.000000', PDO::PARAM_STR);
        $upsertHeader->bindValue(':t_end', $date . ' 10:00:00.000000', PDO::PARAM_STR);
        $upsertHeader->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $upsertHeader->bindValue(':role', $role, PDO::PARAM_STR);
        $upsertHeader->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
        $upsertHeader->execute();

        $existingStmt->execute([
            ':school_id' => $schoolId,
            ':ttd_id' => $timetableDailyId,
        ]);
        $attendancePeriodId = (int) $existingStmt->fetchColumn();

        $upsertRow = $this->pdo->prepare(
            'INSERT INTO attendance_period_student_list
                (attendance_period_id, school_id, school_class_id, student_id, subject_id, school_div_id,
                 period_number, date, student_is_expected, student_is_late, student_is_present,
                 check_in_submitted, is_deleted, date_created, date_modified)
             VALUES
                (:att_id, :school_id, :class_id, :student_id, :subject_id, :div_id,
                 :period_number, :att_date, 1, :is_late, :is_present,
                 0, 0, NOW(6), NOW(6))
             ON DUPLICATE KEY UPDATE
                school_class_id = VALUES(school_class_id),
                subject_id = VALUES(subject_id),
                school_div_id = VALUES(school_div_id),
                period_number = VALUES(period_number),
                date = VALUES(date),
                student_is_expected = 1,
                student_is_late = VALUES(student_is_late),
                student_is_present = VALUES(student_is_present),
                is_deleted = 0,
                date_modified = NOW(6)'
        );

        foreach ($entriesByStudentId as $studentId => $status) {
            [$isPresent, $isLate] = $this->mapStatusFlags($status);
            $upsertRow->execute([
                ':att_id' => $attendancePeriodId,
                ':school_id' => $schoolId,
                ':class_id' => $schoolClassId,
                ':student_id' => $studentId,
                ':subject_id' => $subjectId,
                ':div_id' => $schoolDivId,
                ':period_number' => $periodNumber,
                ':att_date' => $date,
                ':is_late' => $isLate,
                ':is_present' => $isPresent,
            ]);
        }

        $countsStmt = $this->pdo->prepare(
            'SELECT
                COUNT(*) AS total,
                COALESCE(SUM(CASE WHEN student_is_present = 1 THEN 1 ELSE 0 END), 0) AS present_count,
                COALESCE(SUM(CASE WHEN student_is_present = 0 THEN 1 ELSE 0 END), 0) AS absent_count
             FROM attendance_period_student_list
             WHERE attendance_period_id = :att_id
               AND (is_deleted = 0 OR is_deleted IS NULL)'
        );
        $countsStmt->execute([':att_id' => $attendancePeriodId]);
        $counts = $countsStmt->fetch(PDO::FETCH_ASSOC);

        $total = (int) ($counts['total'] ?? 0);
        $present = (int) ($counts['present_count'] ?? 0);
        $absent = (int) ($counts['absent_count'] ?? 0);

        $updCounts = $this->pdo->prepare(
            'UPDATE attendance_period
             SET attendance_total = :total,
                 attendance_present = :present,
                 attendance_absent = :absent,
                 date_modified = NOW(6)
             WHERE attendance_period_id = :att_id'
        );
        $updCounts->execute([
            ':total' => $total,
            ':present' => $present,
            ':absent' => $absent,
            ':att_id' => $attendancePeriodId,
        ]);

        $records = $this->fetchPeriodRecords($schoolId, $date, $schoolDivId, null);

        return [
            'created' => $isCreated,
            'payload' => [
                'attendance_id' => $attendancePeriodId,
                'school_id' => $schoolId,
                'school_div_id' => $schoolDivId,
                'date' => $date,
                'total' => $total,
                'present' => $present,
                'absent' => $absent,
                'records' => $records,
            ],
        ];
    }

    /**
     * @return list<array<string, mixed>>
     */
    private function fetchDailyRecords(int $schoolId, string $date, ?int $schoolDivId, ?int $studentId): array
    {
        $sql = 'SELECT
                    adsl.student_id,
                    adsl.school_div_id,
                    adsl.student_is_present,
                    adsl.student_is_late,
                    adsl.student_is_expected,
                    adsl.date,
                    ad.timetable_id,
                    ps.roll_number,
                    TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
                FROM attendance_daily_student_list adsl
                INNER JOIN attendance_daily ad ON ad.attendance_daily_id = adsl.attendance_daily_id
                INNER JOIN prime_students ps ON ps.student_id = adsl.student_id
                WHERE adsl.school_id = :school_id
                  AND adsl.date = :att_date
                  AND (adsl.is_deleted = 0 OR adsl.is_deleted IS NULL)
                  AND (ad.is_deleted = 0 OR ad.is_deleted IS NULL)';

        $params = [
            ':school_id' => $schoolId,
            ':att_date' => $date,
        ];
        if ($schoolDivId !== null) {
            $sql .= ' AND adsl.school_div_id = :div_id';
            $params[':div_id'] = $schoolDivId;
        }
        if ($studentId !== null) {
            $sql .= ' AND adsl.student_id = :student_id';
            $params[':student_id'] = $studentId;
        }
        $sql .= ' ORDER BY ps.roll_number ASC, adsl.student_id ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $records = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $isPresent = (int) $row['student_is_present'] === 1;
            $isLate = (int) $row['student_is_late'] === 1;
            $records[] = [
                'student_id' => (int) $row['student_id'],
                'student_name' => trim((string) ($row['student_name'] ?? '')) !== ''
                    ? trim((string) $row['student_name'])
                    : ('Student #' . (int) $row['student_id']),
                'roll_number' => $row['roll_number'] !== null ? (int) $row['roll_number'] : null,
                'school_div_id' => (int) $row['school_div_id'],
                'status' => $isPresent ? ($isLate ? 'late' : 'present') : 'absent',
                'student_is_present' => $isPresent,
                'student_is_late' => $isLate,
                'student_is_expected' => (int) $row['student_is_expected'] === 1,
                'date' => (string) $row['date'],
                'timetable_id' => $row['timetable_id'] !== null ? (int) $row['timetable_id'] : null,
                'timetable_daily_id' => null,
                'period_number' => null,
            ];
        }

        return $records;
    }

    /**
     * @return list<array<string, mixed>>
     */
    private function fetchPeriodRecords(int $schoolId, string $date, ?int $schoolDivId, ?int $studentId): array
    {
        $sql = 'SELECT
                    apsl.student_id,
                    apsl.school_div_id,
                    apsl.student_is_present,
                    apsl.student_is_late,
                    apsl.student_is_expected,
                    apsl.date,
                    apsl.period_number,
                    ap.timetable_daily_id,
                    td.timetable_id,
                    ps.roll_number,
                    TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
                FROM attendance_period_student_list apsl
                INNER JOIN attendance_period ap ON ap.attendance_period_id = apsl.attendance_period_id
                INNER JOIN timetable_daily td ON td.timetable_daily_id = ap.timetable_daily_id
                INNER JOIN prime_students ps ON ps.student_id = apsl.student_id
                WHERE apsl.school_id = :school_id
                  AND apsl.date = :att_date
                  AND (apsl.is_deleted = 0 OR apsl.is_deleted IS NULL)
                  AND (ap.is_deleted = 0 OR ap.is_deleted IS NULL)';

        $params = [
            ':school_id' => $schoolId,
            ':att_date' => $date,
        ];
        if ($schoolDivId !== null) {
            $sql .= ' AND apsl.school_div_id = :div_id';
            $params[':div_id'] = $schoolDivId;
        }
        if ($studentId !== null) {
            $sql .= ' AND apsl.student_id = :student_id';
            $params[':student_id'] = $studentId;
        }
        $sql .= ' ORDER BY apsl.period_number ASC, ps.roll_number ASC, apsl.student_id ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $records = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $isPresent = (int) $row['student_is_present'] === 1;
            $isLate = (int) $row['student_is_late'] === 1;
            $records[] = [
                'student_id' => (int) $row['student_id'],
                'student_name' => trim((string) ($row['student_name'] ?? '')) !== ''
                    ? trim((string) $row['student_name'])
                    : ('Student #' . (int) $row['student_id']),
                'roll_number' => $row['roll_number'] !== null ? (int) $row['roll_number'] : null,
                'school_div_id' => (int) $row['school_div_id'],
                'status' => $isPresent ? ($isLate ? 'late' : 'present') : 'absent',
                'student_is_present' => $isPresent,
                'student_is_late' => $isLate,
                'student_is_expected' => (int) $row['student_is_expected'] === 1,
                'date' => (string) $row['date'],
                'timetable_id' => $row['timetable_id'] !== null ? (int) $row['timetable_id'] : null,
                'timetable_daily_id' => (int) $row['timetable_daily_id'],
                'period_number' => (int) $row['period_number'],
            ];
        }

        return $records;
    }

    private function resolveOrCreateTimetableId(int $schoolId, int $schoolDivId, string $date, ?int $timetableIdInput): int
    {
        if ($timetableIdInput !== null) {
            $stmt = $this->pdo->prepare(
                'SELECT timetable_id, school_id, school_div_id FROM timetable WHERE timetable_id = :id LIMIT 1'
            );
            $stmt->execute([':id' => $timetableIdInput]);
            $row = $stmt->fetch(PDO::FETCH_ASSOC);
            if (is_array($row)) {
                if ((int) $row['school_id'] !== $schoolId) {
                    throw new ForbiddenException('forbidden_school_access', 'Timetable belongs to another school');
                }
                if ((int) $row['school_div_id'] !== $schoolDivId) {
                    throw new ValidationException(['timetable_id' => 'timetable_id does not match school_div_id']);
                }
                return (int) $row['timetable_id'];
            }
        }

        $find = $this->pdo->prepare(
            'SELECT timetable_id FROM timetable
             WHERE school_id = :school_id AND school_div_id = :div_id AND timetable_date = :tt_date
             LIMIT 1'
        );
        $find->execute([
            ':school_id' => $schoolId,
            ':div_id' => $schoolDivId,
            ':tt_date' => $date,
        ]);
        $existing = $find->fetchColumn();
        if ($existing !== false) {
            return (int) $existing;
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO timetable
                (school_id, school_div_id, is_set_by_user, number_of_lectures, timetable_date,
                 start_time, end_time, has_started, is_holiday, daily_notification_sent, date_created, date_modified)
             VALUES
                (:school_id, :div_id, 0, 1, :tt_date, :t_start, :t_end, 1, 0, 0, NOW(6), NOW(6))'
        );
        $ins->execute([
            ':school_id' => $schoolId,
            ':div_id' => $schoolDivId,
            ':tt_date' => $date,
            ':t_start' => $date . ' 08:00:00.000000',
            ':t_end' => $date . ' 15:00:00.000000',
        ]);

        return (int) $this->pdo->lastInsertId();
    }

    /**
     * @return array{timetable_daily_id: int, subject_id: int, period_number: int, teacher_id: int}
     */
    private function resolveOrCreateTimetableDaily(
        int $schoolId,
        int $schoolDivId,
        string $date,
        ?int $timetableIdInput,
        ?int $timetableDailyIdInput,
        int $primeId,
        ?int $actorTeacherId
    ): array {
        if ($timetableDailyIdInput !== null) {
            $stmt = $this->pdo->prepare(
                'SELECT td.timetable_daily_id, td.school_id, td.subject_id, td.period_number, td.teacher_id, t.school_div_id
                 FROM timetable_daily td
                 INNER JOIN timetable t ON t.timetable_id = td.timetable_id
                 WHERE td.timetable_daily_id = :id AND (td.is_deleted = 0 OR td.is_deleted IS NULL)
                 LIMIT 1'
            );
            $stmt->execute([':id' => $timetableDailyIdInput]);
            $row = $stmt->fetch(PDO::FETCH_ASSOC);
            if (!is_array($row)) {
                throw new NotFoundException('Timetable period not found');
            }
            if ((int) $row['school_id'] !== $schoolId) {
                throw new ForbiddenException('forbidden_school_access', 'Timetable period belongs to another school');
            }
            if ((int) $row['school_div_id'] !== $schoolDivId) {
                throw new ValidationException(['timetable_daily_id' => 'timetable_daily_id does not match school_div_id']);
            }
            $teacherId = $row['teacher_id'] !== null
                ? (int) $row['teacher_id']
                : ($actorTeacherId ?? $this->findAnySchoolTeacherId($schoolId));
            $subjectId = $row['subject_id'] !== null
                ? (int) $row['subject_id']
                : $this->findAnySubjectId();
            return [
                'timetable_daily_id' => (int) $row['timetable_daily_id'],
                'subject_id' => $subjectId,
                'period_number' => $row['period_number'] !== null ? (int) $row['period_number'] : 1,
                'teacher_id' => $teacherId,
            ];
        }

        $timetableId = $this->resolveOrCreateTimetableId($schoolId, $schoolDivId, $date, $timetableIdInput);
        $findDaily = $this->pdo->prepare(
            'SELECT timetable_daily_id, subject_id, period_number, teacher_id
             FROM timetable_daily
             WHERE timetable_id = :tt_id AND school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY period_number ASC, timetable_daily_id ASC
             LIMIT 1'
        );
        $findDaily->execute([
            ':tt_id' => $timetableId,
            ':school_id' => $schoolId,
        ]);
        $existing = $findDaily->fetch(PDO::FETCH_ASSOC);
        if (is_array($existing)) {
            return [
                'timetable_daily_id' => (int) $existing['timetable_daily_id'],
                'subject_id' => $existing['subject_id'] !== null ? (int) $existing['subject_id'] : $this->findAnySubjectId(),
                'period_number' => $existing['period_number'] !== null ? (int) $existing['period_number'] : 1,
                'teacher_id' => $existing['teacher_id'] !== null
                    ? (int) $existing['teacher_id']
                    : ($actorTeacherId ?? $this->findAnySchoolTeacherId($schoolId)),
            ];
        }

        $teacherId = $actorTeacherId ?? $this->findAnySchoolTeacherId($schoolId);
        $subjectId = $this->findAnySubjectId();
        $ins = $this->pdo->prepare(
            'INSERT INTO timetable_daily
                (period_number, start_time, end_time, school_id, timetable_id, subject_id, teacher_id,
                 auto_set, is_break, is_deleted, is_over, is_in_process, lecture_notification_sent,
                 created_by_user_prime_id, date_created, date_modified)
             VALUES
                (1, :t_start, :t_end, :school_id, :tt_id, :subject_id, :teacher_id,
                 1, 0, 0, 0, 1, 0, :prime_id, NOW(6), NOW(6))'
        );
        $ins->execute([
            ':t_start' => $date . ' 09:00:00.000000',
            ':t_end' => $date . ' 09:45:00.000000',
            ':school_id' => $schoolId,
            ':tt_id' => $timetableId,
            ':subject_id' => $subjectId,
            ':teacher_id' => $teacherId,
            ':prime_id' => $primeId,
        ]);

        return [
            'timetable_daily_id' => (int) $this->pdo->lastInsertId(),
            'subject_id' => $subjectId,
            'period_number' => 1,
            'teacher_id' => $teacherId,
        ];
    }

    private function findActiveClassTeacherId(int $schoolId, int $schoolDivId): ?int
    {
        $stmt = $this->pdo->prepare(
            'SELECT class_teacher_id
             FROM class_teacher
             WHERE school_id = :school_id
               AND school_div_id = :div_id
               AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY class_teacher_id ASC
             LIMIT 1'
        );
        $stmt->execute([
            ':school_id' => $schoolId,
            ':div_id' => $schoolDivId,
        ]);
        $val = $stmt->fetchColumn();
        return $val !== false ? (int) $val : null;
    }

    private function findAnySchoolTeacherId(int $schoolId): int
    {
        $stmt = $this->pdo->prepare(
            'SELECT teacher_id FROM prime_teachers
             WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY teacher_id ASC LIMIT 1'
        );
        $stmt->execute([':school_id' => $schoolId]);
        $val = $stmt->fetchColumn();
        if ($val === false) {
            throw new ValidationException(['school_div_id' => 'No active teacher found in school for period attendance']);
        }
        return (int) $val;
    }

    private function findAnySubjectId(): int
    {
        $stmt = $this->pdo->query(
            'SELECT subject_id FROM subjects WHERE (is_deleted = 0 OR is_deleted IS NULL) ORDER BY subject_id ASC LIMIT 1'
        );
        $val = $stmt !== false ? $stmt->fetchColumn() : false;
        if ($val === false) {
            throw new ValidationException(['mode' => 'No subject configured for period attendance']);
        }
        return (int) $val;
    }

    /**
     * @return array{0: int, 1: int}
     */
    private function mapStatusFlags(string $status): array
    {
        return match ($status) {
            'present' => [1, 0],
            'late' => [1, 1],
            default => [0, 0],
        };
    }

    /**
     * @return list<array<string, mixed>>
     */
    private function fetchDefaulterRecords(int $schoolId, ?int $schoolDivId, ?int $studentId): array
    {
        $sql = 'SELECT dls.student_id, ps.school_div_id, ps.roll_number,
                       dls.total_lectures, dls.lectures_attended,
                       TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
                FROM defaulters_list_students dls
                INNER JOIN defaulters_list dl ON dl.defaulters_list_id = dls.defaulters_list_id
                INNER JOIN prime_students ps ON ps.student_id = dls.student_id
                WHERE dls.school_id = :sid
                  AND (dls.is_deleted = 0 OR dls.is_deleted IS NULL)
                  AND (dl.is_deleted = 0 OR dl.is_deleted IS NULL)';
        $params = [':sid' => $schoolId];
        if ($schoolDivId !== null) {
            $sql .= ' AND ps.school_div_id = :did';
            $params[':did'] = $schoolDivId;
        }
        if ($studentId !== null) {
            $sql .= ' AND dls.student_id = :stid';
            $params[':stid'] = $studentId;
        }
        $sql .= ' ORDER BY ps.roll_number ASC, dls.student_id ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);
        $out = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $tot = max(0, (int) $r['total_lectures']);
            $att = max(0, (int) $r['lectures_attended']);
            $out[] = [
                'student_id' => (int) $r['student_id'],
                'student_name' => trim((string) ($r['student_name'] ?? '')),
                'roll_number' => $r['roll_number'] !== null ? (int) $r['roll_number'] : null,
                'school_div_id' => (int) $r['school_div_id'],
                'status' => 'defaulter',
                'total_lectures' => $tot,
                'lectures_attended' => $att,
                'attendance_percentage' => $tot > 0 ? round(($att / $tot) * 100.0, 1) : 0.0,
            ];
        }
        return $out;
    }

    private function assertValidMode(string $mode): void
    {
        if (!in_array($mode, ['daily', 'period', 'absentees', 'defaulters'], true)) {
            throw new ValidationException(['mode' => 'mode must be daily, period, absentees, or defaulters']);
        }
    }

    private function assertValidDate(string $date): void
    {
        if (!$this->isValidDate($date)) {
            throw new ValidationException(['date' => 'date must be YYYY-MM-DD']);
        }
    }

    private function isValidDate(string $date): bool
    {
        if (preg_match('/^\d{4}-\d{2}-\d{2}$/', $date) !== 1) {
            return false;
        }
        $dt = DateTimeImmutable::createFromFormat('!Y-m-d', $date);
        return $dt instanceof DateTimeImmutable && $dt->format('Y-m-d') === $date;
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
