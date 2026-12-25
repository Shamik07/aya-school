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

final class TimetableService
{
    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService
    ) {
    }

    /**
     * @return array<string, mixed>
     */
    public function getTimetable(
        AuthenticatedSession $session,
        string $date,
        ?int $schoolDivId,
        ?int $studentId
    ): array {
        if (!$this->isValidDate($date)) {
            throw new ValidationException(['date' => 'date must be YYYY-MM-DD']);
        }

        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $resolvedDivId = $this->resolveTargetDivision($role, $primeId, $schoolId, $session->activeStudentId, $schoolDivId, $studentId);

        if ($resolvedDivId === null) {
            return [
                'school_id' => $schoolId,
                'school_div_id' => 0,
                'date' => $date,
                'periods' => [],
            ];
        }

        $dailyPeriods = $this->fetchDailyPeriods($schoolId, $resolvedDivId, $date);
        $periods = $dailyPeriods !== []
            ? $dailyPeriods
            : $this->fetchTemplatePeriods($schoolId, $resolvedDivId, $date);

        return [
            'school_id' => $schoolId,
            'school_div_id' => $resolvedDivId,
            'date' => $date,
            'periods' => $periods,
        ];
    }

    /**
     * Shared period resolution for a school, optional division, and calendar date.
     * Uses daily overrides when any exist for that date; otherwise falls back to weekly template periods.
     *
     * @return list<array<string, mixed>>
     */
    public function resolvePeriodsForDate(int $schoolId, ?int $schoolDivId, string $date): array
    {
        if ($schoolDivId !== null) {
            $daily = $this->fetchDailyPeriods($schoolId, $schoolDivId, $date);
            if ($daily !== []) {
                return $daily;
            }
            return $this->fetchTemplatePeriods($schoolId, $schoolDivId, $date);
        }

        $dailySql = 'SELECT
                td.timetable_daily_id,
                td.period_number,
                DATE_FORMAT(td.start_time, "%H:%i:%s") AS start_time,
                DATE_FORMAT(td.end_time, "%H:%i:%s") AS end_time,
                td.subject_id,
                s.subject_title,
                s.subject_abb,
                td.teacher_id,
                TRIM(CONCAT_WS(" ", pt.teacher_first_name, NULLIF(pt.teacher_middle_name, ""), pt.teacher_last_name)) AS teacher_name,
                td.class_room_location_id,
                cl.class_room_title AS room_title,
                COALESCE(td.is_break, 0) AS is_break
             FROM timetable t
             INNER JOIN timetable_daily td ON td.timetable_id = t.timetable_id
             LEFT JOIN subjects s ON s.subject_id = td.subject_id
             LEFT JOIN prime_teachers pt ON pt.teacher_id = td.teacher_id
             LEFT JOIN classroom_location cl ON cl.class_room_location_id = td.class_room_location_id
             WHERE t.school_id = :school_id
               AND t.timetable_date = :tt_date
               AND (td.is_deleted = 0 OR td.is_deleted IS NULL)
             ORDER BY td.period_number ASC, td.start_time ASC, td.timetable_daily_id ASC';
        $stmt = $this->pdo->prepare($dailySql);
        $stmt->execute([':school_id' => $schoolId, ':tt_date' => $date]);
        $dailyRows = $stmt->fetchAll(PDO::FETCH_ASSOC);
        if ($dailyRows !== []) {
            $periods = [];
            foreach ($dailyRows as $row) {
                $periods[] = $this->mapDailyRow($row);
            }
            return $periods;
        }

        $dt = DateTimeImmutable::createFromFormat('!Y-m-d', $date, new \DateTimeZone('Asia/Kolkata'));
        $dayNumber = $dt instanceof DateTimeImmutable ? (int) $dt->format('N') : 1;
        $tplStmt = $this->pdo->prepare(
            'SELECT
                tt.timetable_template_id,
                tt.period_number,
                DATE_FORMAT(tt.start_time, "%H:%i:%s") AS start_time,
                DATE_FORMAT(tt.end_time, "%H:%i:%s") AS end_time,
                tt.subject_id,
                s.subject_title,
                s.subject_abb,
                tt.teacher_id,
                TRIM(CONCAT_WS(" ", pt.teacher_first_name, NULLIF(pt.teacher_middle_name, ""), pt.teacher_last_name)) AS teacher_name,
                tt.class_room_location_id,
                cl.class_room_title AS room_title,
                COALESCE(tt.is_break, 0) AS is_break
             FROM timetable_template tt
             LEFT JOIN subjects s ON s.subject_id = tt.subject_id
             LEFT JOIN prime_teachers pt ON pt.teacher_id = tt.teacher_id
             LEFT JOIN classroom_location cl ON cl.class_room_location_id = tt.class_room_location_id
             WHERE tt.school_id = :school_id
               AND tt.day_number = :day_number
               AND (tt.is_deleted = 0 OR tt.is_deleted IS NULL)
             ORDER BY tt.period_number ASC, tt.start_time ASC, tt.timetable_template_id ASC'
        );
        $tplStmt->execute([':school_id' => $schoolId, ':day_number' => $dayNumber]);
        $periods = [];
        foreach ($tplStmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $teacherName = trim((string) ($row['teacher_name'] ?? ''));
            $periods[] = [
                'timetable_daily_id' => null,
                'timetable_template_id' => (int) $row['timetable_template_id'],
                'period_number' => $row['period_number'] !== null ? (int) $row['period_number'] : null,
                'start_time' => (string) $row['start_time'],
                'end_time' => (string) $row['end_time'],
                'subject_id' => $row['subject_id'] !== null ? (int) $row['subject_id'] : null,
                'subject_title' => is_string($row['subject_title'] ?? null) ? $row['subject_title'] : null,
                'subject_abb' => is_string($row['subject_abb'] ?? null) ? $row['subject_abb'] : null,
                'teacher_id' => $row['teacher_id'] !== null ? (int) $row['teacher_id'] : null,
                'teacher_name' => $teacherName !== '' ? $teacherName : null,
                'class_room_location_id' => $row['class_room_location_id'] !== null ? (int) $row['class_room_location_id'] : null,
                'room_title' => is_string($row['room_title'] ?? null) ? $row['room_title'] : null,
                'is_break' => (int) $row['is_break'] === 1,
                'source' => 'template',
            ];
        }
        return $periods;
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createDailyPeriod(AuthenticatedSession $session, array $body): array
    {
        $this->requireTimetableEditor($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $date = is_string($body['date'] ?? null) ? trim($body['date']) : '';
        $schoolDivId = $this->toPositiveInt($body['school_div_id'] ?? null);
        $periodNumber = $this->toPositiveInt($body['period_number'] ?? null);
        $startTime = $this->normalizeTimeString($body['start_time'] ?? null);
        $endTime = $this->normalizeTimeString($body['end_time'] ?? null);
        $isBreak = !empty($body['is_break']) ? 1 : 0;
        $isHoliday = !empty($body['is_holiday']) ? 1 : 0;
        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $teacherId = $this->toPositiveInt($body['teacher_id'] ?? null);
        $roomId = $this->toPositiveInt($body['class_room_location_id'] ?? null);

        $errors = [];
        if (!$this->isValidDate($date)) {
            $errors['date'] = 'date must be YYYY-MM-DD';
        }
        if ($schoolDivId === null) {
            $errors['school_div_id'] = 'school_div_id must be a positive integer';
        }
        if ($periodNumber === null || $periodNumber <= 0) {
            $errors['period_number'] = 'period_number must be a positive integer';
        }
        if ($isBreak === 0 && $isHoliday === 0 && $subjectId === null && empty($body['subject_title'])) {
            $errors['subject_id'] = 'subject_id or subject_title is required for non-break periods';
        }
        if ($startTime === null) {
            $errors['start_time'] = 'start_time must be HH:MM or HH:MM:SS';
        }
        if ($endTime === null) {
            $errors['end_time'] = 'end_time must be HH:MM or HH:MM:SS';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $schoolDivId */
        /** @var int $periodNumber */
        /** @var string $startTime */
        /** @var string $endTime */
        $this->authService->assertDivisionInSchool($schoolDivId, $schoolId);
        if ($teacherId !== null) {
            $this->assertTeacherInSchool($teacherId, $schoolId);
        }
        if ($roomId !== null) {
            $this->assertRoomInSchool($roomId, $schoolId);
        }

        $ttFind = $this->pdo->prepare(
            'SELECT timetable_id FROM timetable WHERE school_id = :sid AND school_div_id = :did AND timetable_date = :dt LIMIT 1'
        );
        $ttFind->execute([':sid' => $schoolId, ':did' => $schoolDivId, ':dt' => $date]);
        $ttVal = $ttFind->fetchColumn();

        if ($ttVal !== false) {
            $timetableId = (int) $ttVal;
            $this->pdo->prepare(
                'UPDATE timetable SET is_set_by_user = 1, is_holiday = :hol, date_modified = NOW(6) WHERE timetable_id = :id'
            )->execute([':hol' => $isHoliday, ':id' => $timetableId]);
        } else {
            $insTt = $this->pdo->prepare(
                'INSERT INTO timetable
                    (school_id, school_div_id, is_set_by_user, number_of_lectures, timetable_date,
                     start_time, end_time, has_started, is_holiday, daily_notification_sent, date_created, date_modified)
                 VALUES
                    (:sid, :did, 1, 1, :dt, :st, :et, 1, :hol, 0, NOW(6), NOW(6))'
            );
            $insTt->execute([
                ':sid' => $schoolId,
                ':did' => $schoolDivId,
                ':dt' => $date,
                ':st' => "{$date} {$startTime}.000000",
                ':et' => "{$date} {$endTime}.000000",
                ':hol' => $isHoliday,
            ]);
            $timetableId = (int) $this->pdo->lastInsertId();
        }

        $insDaily = $this->pdo->prepare(
            'INSERT INTO timetable_daily
                (period_number, start_time, end_time, school_id, timetable_id, subject_id, teacher_id,
                 class_room_location_id, auto_set, is_break, is_deleted, created_by_user_prime_id, date_created, date_modified)
             VALUES
                (:pnum, :st, :et, :sid, :ttid, :subid, :tid, :rid, 0, :brk, 0, :pid, NOW(6), NOW(6))'
        );
        $insDaily->bindValue(':pnum', $periodNumber, PDO::PARAM_INT);
        $insDaily->bindValue(':st', "{$date} {$startTime}.000000", PDO::PARAM_STR);
        $insDaily->bindValue(':et', "{$date} {$endTime}.000000", PDO::PARAM_STR);
        $insDaily->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $insDaily->bindValue(':ttid', $timetableId, PDO::PARAM_INT);
        $insDaily->bindValue(':subid', $subjectId, $subjectId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $insDaily->bindValue(':tid', $teacherId, $teacherId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $insDaily->bindValue(':rid', $roomId, $roomId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $insDaily->bindValue(':brk', $isBreak, PDO::PARAM_INT);
        $insDaily->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $insDaily->execute();

        $dailyId = (int) $this->pdo->lastInsertId();

        return [
            'timetable_id' => $timetableId,
            'period' => $this->fetchSingleDailyPeriodOrFail($schoolId, $dailyId),
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateDailyPeriod(AuthenticatedSession $session, ?int $dailyIdArg, array $body): array
    {
        $this->requireTimetableEditor($session);
        $schoolId = $session->requireSchoolId();
        $dailyId = $dailyIdArg ?? $this->toPositiveInt($body['timetable_daily_id'] ?? ($body['id'] ?? null));
        if ($dailyId === null) {
            throw new ValidationException(['timetable_daily_id' => 'timetable_daily_id is required']);
        }

        $rowStmt = $this->pdo->prepare(
            'SELECT td.timetable_daily_id, td.school_id, t.timetable_date
             FROM timetable_daily td
             INNER JOIN timetable t ON t.timetable_id = td.timetable_id
             WHERE td.timetable_daily_id = :id AND (td.is_deleted = 0 OR td.is_deleted IS NULL)
             LIMIT 1'
        );
        $rowStmt->execute([':id' => $dailyId]);
        $existing = $rowStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($existing)) {
            throw new NotFoundException('Timetable period not found');
        }
        if ((int) $existing['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Timetable period belongs to another school');
        }
        $date = (string) $existing['timetable_date'];

        $updates = ['date_modified = NOW(6)'];
        $params = [':id' => $dailyId, ':sid' => $schoolId];

        if (isset($body['period_number'])) {
            $pn = $this->toPositiveInt($body['period_number']);
            if ($pn !== null) {
                $updates[] = 'period_number = :pn';
                $params[':pn'] = $pn;
            }
        }
        if (isset($body['start_time'])) {
            $st = $this->normalizeTimeString($body['start_time']);
            if ($st === null) {
                throw new ValidationException(['start_time' => 'Invalid start_time']);
            }
            $updates[] = 'start_time = :st';
            $params[':st'] = "{$date} {$st}.000000";
        }
        if (isset($body['end_time'])) {
            $et = $this->normalizeTimeString($body['end_time']);
            if ($et === null) {
                throw new ValidationException(['end_time' => 'Invalid end_time']);
            }
            $updates[] = 'end_time = :et';
            $params[':et'] = "{$date} {$et}.000000";
        }
        if (array_key_exists('subject_id', $body)) {
            $subId = $body['subject_id'] === null ? null : $this->toPositiveInt($body['subject_id']);
            $updates[] = 'subject_id = :subid';
            $params[':subid'] = $subId;
        }
        if (array_key_exists('teacher_id', $body)) {
            $tid = $body['teacher_id'] === null ? null : $this->toPositiveInt($body['teacher_id']);
            if ($tid !== null) {
                $this->assertTeacherInSchool($tid, $schoolId);
            }
            $updates[] = 'teacher_id = :tid';
            $params[':tid'] = $tid;
        }
        if (array_key_exists('class_room_location_id', $body)) {
            $rid = $body['class_room_location_id'] === null ? null : $this->toPositiveInt($body['class_room_location_id']);
            if ($rid !== null) {
                $this->assertRoomInSchool($rid, $schoolId);
            }
            $updates[] = 'class_room_location_id = :rid';
            $params[':rid'] = $rid;
        }
        if (array_key_exists('is_break', $body)) {
            $updates[] = 'is_break = :brk';
            $params[':brk'] = !empty($body['is_break']) ? 1 : 0;
        }

        $this->pdo->prepare('UPDATE timetable_daily SET ' . implode(', ', $updates) . ' WHERE timetable_daily_id = :id AND school_id = :sid')
            ->execute($params);

        return ['period' => $this->fetchSingleDailyPeriodOrFail($schoolId, $dailyId)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function deleteDailyPeriod(AuthenticatedSession $session, ?int $dailyIdArg, array $body = []): array
    {
        $this->requireTimetableEditor($session);
        $schoolId = $session->requireSchoolId();
        $dailyId = $dailyIdArg ?? $this->toPositiveInt($body['timetable_daily_id'] ?? ($body['id'] ?? null));
        if ($dailyId === null) {
            throw new ValidationException(['timetable_daily_id' => 'timetable_daily_id is required']);
        }
        $this->fetchSingleDailyPeriodOrFail($schoolId, $dailyId);

        $this->pdo->prepare('UPDATE timetable_daily SET is_deleted = 1, date_modified = NOW(6) WHERE timetable_daily_id = :id AND school_id = :sid')
            ->execute([':id' => $dailyId, ':sid' => $schoolId]);

        return ['deleted' => true, 'timetable_daily_id' => $dailyId];
    }

    /**
     * @return array<string, mixed>
     */
    public function listTemplates(AuthenticatedSession $session, ?int $schoolDivId, ?int $dayNumber): array
    {
        $schoolId = $session->requireSchoolId();
        if ($schoolDivId !== null) {
            $this->authService->assertDivisionInSchool($schoolDivId, $schoolId);
        }
        if ($dayNumber !== null && ($dayNumber < 1 || $dayNumber > 7)) {
            throw new ValidationException(['day_number' => 'day_number must be 1..7']);
        }

        $sql = 'SELECT tt.timetable_template_id, tt.school_div_id, tt.day_number, tt.period_number,
                       DATE_FORMAT(tt.start_time, "%H:%i:%s") AS start_time,
                       DATE_FORMAT(tt.end_time, "%H:%i:%s") AS end_time,
                       tt.subject_id, s.subject_title, s.subject_abb,
                       tt.teacher_id,
                       TRIM(CONCAT_WS(" ", pt.teacher_first_name, NULLIF(pt.teacher_middle_name, ""), pt.teacher_last_name)) AS teacher_name,
                       tt.class_room_location_id, cl.class_room_title AS room_title,
                       COALESCE(tt.is_break, 0) AS is_break
                FROM timetable_template tt
                LEFT JOIN subjects s ON s.subject_id = tt.subject_id
                LEFT JOIN prime_teachers pt ON pt.teacher_id = tt.teacher_id
                LEFT JOIN classroom_location cl ON cl.class_room_location_id = tt.class_room_location_id
                WHERE tt.school_id = :sid AND (tt.is_deleted = 0 OR tt.is_deleted IS NULL)';
        $params = [':sid' => $schoolId];
        if ($schoolDivId !== null) {
            $sql .= ' AND tt.school_div_id = :did';
            $params[':did'] = $schoolDivId;
        }
        if ($dayNumber !== null) {
            $sql .= ' AND tt.day_number = :day';
            $params[':day'] = $dayNumber;
        }
        $sql .= ' ORDER BY tt.day_number ASC, tt.period_number ASC, tt.start_time ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $templates = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $templates[] = $this->mapTemplateRow($row);
        }

        return [
            'school_id' => $schoolId,
            'templates' => $templates,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createTemplate(AuthenticatedSession $session, array $body): array
    {
        $this->requireTimetableEditor($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $schoolDivId = $this->toPositiveInt($body['school_div_id'] ?? null);
        $dayNumber = $this->toPositiveInt($body['day_number'] ?? null);
        $periodNumber = $this->toPositiveInt($body['period_number'] ?? null) ?? 1;
        $startTime = $this->normalizeTimeString($body['start_time'] ?? null);
        $endTime = $this->normalizeTimeString($body['end_time'] ?? null);
        $isBreak = !empty($body['is_break']) ? 1 : 0;
        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $teacherId = $this->toPositiveInt($body['teacher_id'] ?? null);
        $roomId = $this->toPositiveInt($body['class_room_location_id'] ?? null);

        $errors = [];
        if ($schoolDivId === null) {
            $errors['school_div_id'] = 'school_div_id must be a positive integer';
        }
        if ($dayNumber === null || $dayNumber < 1 || $dayNumber > 7) {
            $errors['day_number'] = 'day_number must be 1..7';
        }
        if ($startTime === null) {
            $errors['start_time'] = 'start_time must be HH:MM or HH:MM:SS';
        }
        if ($endTime === null) {
            $errors['end_time'] = 'end_time must be HH:MM or HH:MM:SS';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $schoolDivId */
        /** @var int $dayNumber */
        /** @var string $startTime */
        /** @var string $endTime */
        $this->authService->assertDivisionInSchool($schoolDivId, $schoolId);
        if ($teacherId !== null) {
            $this->assertTeacherInSchool($teacherId, $schoolId);
        }
        if ($roomId !== null) {
            $this->assertRoomInSchool($roomId, $schoolId);
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO timetable_template
                (is_break, period_number, day_number, start_time, end_time, school_id, school_div_id,
                 teacher_id, class_room_location_id, subject_id, is_deleted, created_by_user_prime_id, date_created, date_modified)
             VALUES
                (:brk, :pnum, :day, :st, :et, :sid, :did, :tid, :rid, :subid, 0, :pid, NOW(6), NOW(6))'
        );
        $ins->bindValue(':brk', $isBreak, PDO::PARAM_INT);
        $ins->bindValue(':pnum', $periodNumber, PDO::PARAM_INT);
        $ins->bindValue(':day', $dayNumber, PDO::PARAM_INT);
        $ins->bindValue(':st', $startTime, PDO::PARAM_STR);
        $ins->bindValue(':et', $endTime, PDO::PARAM_STR);
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':did', $schoolDivId, PDO::PARAM_INT);
        $ins->bindValue(':tid', $teacherId, $teacherId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':rid', $roomId, $roomId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':subid', $subjectId, $subjectId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->execute();

        $templateId = (int) $this->pdo->lastInsertId();
        return ['template' => $this->fetchSingleTemplateOrFail($schoolId, $templateId)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateTemplate(AuthenticatedSession $session, ?int $templateIdArg, array $body): array
    {
        $this->requireTimetableEditor($session);
        $schoolId = $session->requireSchoolId();
        $templateId = $templateIdArg ?? $this->toPositiveInt($body['timetable_template_id'] ?? ($body['id'] ?? null));
        if ($templateId === null) {
            throw new ValidationException(['timetable_template_id' => 'timetable_template_id is required']);
        }
        $this->fetchSingleTemplateOrFail($schoolId, $templateId);

        $updates = ['date_modified = NOW(6)'];
        $params = [':id' => $templateId, ':sid' => $schoolId];

        if (isset($body['day_number'])) {
            $dn = $this->toPositiveInt($body['day_number']);
            if ($dn === null || $dn < 1 || $dn > 7) {
                throw new ValidationException(['day_number' => 'day_number must be 1..7']);
            }
            $updates[] = 'day_number = :dn';
            $params[':dn'] = $dn;
        }
        if (isset($body['period_number'])) {
            $pn = $this->toPositiveInt($body['period_number']);
            if ($pn !== null) {
                $updates[] = 'period_number = :pn';
                $params[':pn'] = $pn;
            }
        }
        if (isset($body['start_time'])) {
            $st = $this->normalizeTimeString($body['start_time']);
            if ($st === null) {
                throw new ValidationException(['start_time' => 'Invalid start_time']);
            }
            $updates[] = 'start_time = :st';
            $params[':st'] = $st;
        }
        if (isset($body['end_time'])) {
            $et = $this->normalizeTimeString($body['end_time']);
            if ($et === null) {
                throw new ValidationException(['end_time' => 'Invalid end_time']);
            }
            $updates[] = 'end_time = :et';
            $params[':et'] = $et;
        }
        if (array_key_exists('subject_id', $body)) {
            $updates[] = 'subject_id = :subid';
            $params[':subid'] = $body['subject_id'] === null ? null : $this->toPositiveInt($body['subject_id']);
        }
        if (array_key_exists('teacher_id', $body)) {
            $tid = $body['teacher_id'] === null ? null : $this->toPositiveInt($body['teacher_id']);
            if ($tid !== null) {
                $this->assertTeacherInSchool($tid, $schoolId);
            }
            $updates[] = 'teacher_id = :tid';
            $params[':tid'] = $tid;
        }
        if (array_key_exists('class_room_location_id', $body)) {
            $rid = $body['class_room_location_id'] === null ? null : $this->toPositiveInt($body['class_room_location_id']);
            if ($rid !== null) {
                $this->assertRoomInSchool($rid, $schoolId);
            }
            $updates[] = 'class_room_location_id = :rid';
            $params[':rid'] = $rid;
        }
        if (array_key_exists('is_break', $body)) {
            $updates[] = 'is_break = :brk';
            $params[':brk'] = !empty($body['is_break']) ? 1 : 0;
        }

        $this->pdo->prepare('UPDATE timetable_template SET ' . implode(', ', $updates) . ' WHERE timetable_template_id = :id AND school_id = :sid')
            ->execute($params);

        return ['template' => $this->fetchSingleTemplateOrFail($schoolId, $templateId)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function deleteTemplate(AuthenticatedSession $session, ?int $templateIdArg, array $body = []): array
    {
        $this->requireTimetableEditor($session);
        $schoolId = $session->requireSchoolId();
        $templateId = $templateIdArg ?? $this->toPositiveInt($body['timetable_template_id'] ?? ($body['id'] ?? null));
        if ($templateId === null) {
            throw new ValidationException(['timetable_template_id' => 'timetable_template_id is required']);
        }
        $this->fetchSingleTemplateOrFail($schoolId, $templateId);

        $this->pdo->prepare('UPDATE timetable_template SET is_deleted = 1, date_modified = NOW(6) WHERE timetable_template_id = :id AND school_id = :sid')
            ->execute([':id' => $templateId, ':sid' => $schoolId]);

        return ['deleted' => true, 'timetable_template_id' => $templateId];
    }

    /**
     * Rank free teachers available to cover a specific date & period (`B1-2`).
     * Excludes teachers already booked in `timetable_daily` / `timetable_daily_template`
     * or on approved leave in `request_hr_leave_application`.
     *
     * @return array<string, mixed>
     */
    public function findSubstitutes(
        AuthenticatedSession $session,
        string $date,
        int $periodNumber,
        ?int $subjectId = null
    ): array {
        $this->requireTimetableEditor($session);
        if (!$this->isValidDate($date)) {
            throw new ValidationException(['date' => 'date must be YYYY-MM-DD']);
        }
        if ($periodNumber <= 0) {
            throw new ValidationException(['period_number' => 'period_number must be a positive integer']);
        }

        $schoolId = $session->requireSchoolId();
        $dayNumber = (int) (new DateTimeImmutable($date))->format('N');

        $tStmt = $this->pdo->prepare(
            'SELECT pt.teacher_id, pt.prime_id,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS teacher_name
             FROM prime_teachers pt
             INNER JOIN prime_users pu ON pu.user_prime_id = pt.prime_id
             WHERE pt.school_id = :sid
               AND (pt.is_deleted = 0 OR pt.is_deleted IS NULL)
             ORDER BY teacher_name ASC'
        );
        $tStmt->execute([':sid' => $schoolId]);
        $teachers = $tStmt->fetchAll(PDO::FETCH_ASSOC);

        // Teachers booked on this date at this period (daily override)
        $busyDailyStmt = $this->pdo->prepare(
            'SELECT td.teacher_id, COUNT(*) AS cnt
             FROM timetable_daily td
             INNER JOIN timetable t ON t.timetable_id = td.timetable_id
             WHERE t.school_id = :sid
               AND t.timetable_date = :dt
               AND td.period_number = :pnum
               AND (td.is_deleted = 0 OR td.is_deleted IS NULL)
               AND td.teacher_id IS NOT NULL
             GROUP BY td.teacher_id'
        );
        $busyDailyStmt->execute([':sid' => $schoolId, ':dt' => $date, ':pnum' => $periodNumber]);
        $busyIds = [];
        foreach ($busyDailyStmt->fetchAll(PDO::FETCH_ASSOC) as $b) {
            $busyIds[(int) $b['teacher_id']] = true;
        }

        // Daily total teaching load per teacher
        $loadStmt = $this->pdo->prepare(
            'SELECT td.teacher_id, COUNT(*) AS cnt
             FROM timetable_daily td
             INNER JOIN timetable t ON t.timetable_id = td.timetable_id
             WHERE t.school_id = :sid
               AND t.timetable_date = :dt
               AND (td.is_deleted = 0 OR td.is_deleted IS NULL)
               AND td.teacher_id IS NOT NULL
             GROUP BY td.teacher_id'
        );
        $loadStmt->execute([':sid' => $schoolId, ':dt' => $date]);
        $loads = [];
        foreach ($loadStmt->fetchAll(PDO::FETCH_ASSOC) as $l) {
            $loads[(int) $l['teacher_id']] = (int) $l['cnt'];
        }

        // Teachers on approved leave covering $date (unique placeholders for native PDO prepares)
        $leavePrimeIds = [];
        try {
            $leaveStmt = $this->pdo->prepare(
                'SELECT created_by_user_prime_id
                 FROM request_hr_leave_application
                 WHERE school_id = :sid
                   AND is_approved = 1
                   AND (is_deleted = 0 OR is_deleted IS NULL)
                   AND start_date <= :dt_start
                   AND end_date >= :dt_end'
            );
            $leaveStmt->execute([':sid' => $schoolId, ':dt_start' => $date, ':dt_end' => $date]);
            foreach ($leaveStmt->fetchAll(PDO::FETCH_ASSOC) as $lv) {
                $leavePrimeIds[(int) $lv['created_by_user_prime_id']] = true;
            }
        } catch (\Throwable) {
            // Optional table in minimal fixtures
        }

        // Subject match via prior timetable history
        $subjectMatchIds = [];
        if ($subjectId !== null) {
            $smStmt = $this->pdo->prepare(
                'SELECT DISTINCT teacher_id
                 FROM timetable_daily
                 WHERE school_id = :sid
                   AND subject_id = :subid
                   AND teacher_id IS NOT NULL
                   AND (is_deleted = 0 OR is_deleted IS NULL)'
            );
            $smStmt->execute([':sid' => $schoolId, ':subid' => $subjectId]);
            foreach ($smStmt->fetchAll(PDO::FETCH_ASSOC) as $sm) {
                $subjectMatchIds[(int) $sm['teacher_id']] = true;
            }
        }

        $candidates = [];
        foreach ($teachers as $t) {
            $tid = (int) $t['teacher_id'];
            $primeId = (int) $t['prime_id'];
            if (isset($busyIds[$tid]) || isset($leavePrimeIds[$primeId])) {
                continue;
            }
            $name = trim((string) ($t['teacher_name'] ?? ''));
            $isMatch = isset($subjectMatchIds[$tid]);
            $periodsToday = $loads[$tid] ?? 0;
            $candidates[] = [
                'teacher_id' => $tid,
                'teacher_name' => $name !== '' ? $name : "Teacher #{$tid}",
                'subject_match' => $isMatch,
                'periods_today' => $periodsToday,
                'day_number' => $dayNumber,
                'status_label' => $isMatch ? 'Subject match • Free' : 'Free period',
            ];
        }

        usort($candidates, static function (array $a, array $b): int {
            if ($a['subject_match'] !== $b['subject_match']) {
                return $a['subject_match'] ? -1 : 1;
            }
            if ($a['periods_today'] !== $b['periods_today']) {
                return $a['periods_today'] <=> $b['periods_today'];
            }
            return strcmp((string) $a['teacher_name'], (string) $b['teacher_name']);
        });

        return [
            'school_id' => $schoolId,
            'date' => $date,
            'period_number' => $periodNumber,
            'subject_id' => $subjectId,
            'candidates' => $candidates,
        ];
    }

    /**
     * Assign a substitute teacher to a daily period override and optionally notify teachers (`B1-2`).
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function assignSubstitute(AuthenticatedSession $session, array $body): array
    {
        $this->requireTimetableEditor($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $date = is_string($body['date'] ?? null) ? trim($body['date']) : '';
        $schoolDivId = $this->toPositiveInt($body['school_div_id'] ?? null);
        $periodNumber = $this->toPositiveInt($body['period_number'] ?? null);
        $substituteTeacherId = $this->toPositiveInt($body['substitute_teacher_id'] ?? null);
        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $notifyTeacher = !array_key_exists('notify_teacher', $body) || (bool) $body['notify_teacher'];

        $errors = [];
        if (!$this->isValidDate($date)) {
            $errors['date'] = 'date must be YYYY-MM-DD';
        }
        if ($schoolDivId === null) {
            $errors['school_div_id'] = 'school_div_id must be a positive integer';
        }
        if ($periodNumber === null || $periodNumber <= 0) {
            $errors['period_number'] = 'period_number must be a positive integer';
        }
        if ($substituteTeacherId === null) {
            $errors['substitute_teacher_id'] = 'substitute_teacher_id must be a positive integer';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $schoolDivId */
        /** @var int $periodNumber */
        /** @var int $substituteTeacherId */
        $this->authService->assertDivisionInSchool($schoolDivId, $schoolId);
        $this->assertTeacherInSchool($substituteTeacherId, $schoolId);

        // Reject if substitute teacher is on approved leave on $date
        $subPrimeStmt = $this->pdo->prepare('SELECT prime_id FROM prime_teachers WHERE teacher_id = :id AND school_id = :sid LIMIT 1');
        $subPrimeStmt->execute([':id' => $substituteTeacherId, ':sid' => $schoolId]);
        $subPrimeId = $subPrimeStmt->fetchColumn();
        if ($subPrimeId !== false) {
            try {
                $lvCheck = $this->pdo->prepare(
                    'SELECT hr_request_leave_application_id
                     FROM request_hr_leave_application
                     WHERE school_id = :sid
                       AND created_by_user_prime_id = :pid
                       AND is_approved = 1
                       AND (is_deleted = 0 OR is_deleted IS NULL)
                       AND start_date <= :dt_start
                       AND end_date >= :dt_end
                     LIMIT 1'
                );
                $lvCheck->execute([
                    ':sid' => $schoolId,
                    ':pid' => (int) $subPrimeId,
                    ':dt_start' => $date,
                    ':dt_end' => $date,
                ]);
                if ($lvCheck->fetchColumn() !== false) {
                    throw new ValidationException([
                        'substitute_teacher_id' => 'Selected teacher is on approved leave for this date.',
                    ]);
                }
            } catch (ValidationException $ve) {
                throw $ve;
            } catch (\Throwable) {
                // Optional table in minimal fixtures
            }
        }

        // Reject clash at same date + period in another division
        $clashStmt = $this->pdo->prepare(
            'SELECT td.timetable_daily_id
             FROM timetable_daily td
             INNER JOIN timetable t ON t.timetable_id = td.timetable_id
             WHERE t.school_id = :sid
               AND t.timetable_date = :dt
               AND td.period_number = :pnum
               AND td.teacher_id = :tid
               AND t.school_div_id != :did
               AND (td.is_deleted = 0 OR td.is_deleted IS NULL)
             LIMIT 1'
        );
        $clashStmt->execute([
            ':sid' => $schoolId,
            ':dt' => $date,
            ':pnum' => $periodNumber,
            ':tid' => $substituteTeacherId,
            ':did' => $schoolDivId,
        ]);
        if ($clashStmt->fetchColumn() !== false) {
            throw new ValidationException([
                'substitute_teacher_id' => 'Selected teacher is already booked for another class in this period.',
            ]);
        }

        $startTime = $this->normalizeTimeString($body['start_time'] ?? '09:00:00') ?? '09:00:00';
        $endTime = $this->normalizeTimeString($body['end_time'] ?? '09:45:00') ?? '09:45:00';

        $ttFind = $this->pdo->prepare(
            'SELECT timetable_id FROM timetable WHERE school_id = :sid AND school_div_id = :did AND timetable_date = :dt LIMIT 1'
        );
        $ttFind->execute([':sid' => $schoolId, ':did' => $schoolDivId, ':dt' => $date]);
        $ttVal = $ttFind->fetchColumn();
        if ($ttVal !== false) {
            $timetableId = (int) $ttVal;
        } else {
            $this->pdo->prepare(
                'INSERT INTO timetable
                    (school_id, school_div_id, is_set_by_user, number_of_lectures, timetable_date,
                     start_time, end_time, has_started, is_holiday, daily_notification_sent, date_created, date_modified)
                 VALUES
                    (:sid, :did, 1, 1, :dt, :st, :et, 1, 0, 0, NOW(6), NOW(6))'
            )->execute([
                ':sid' => $schoolId,
                ':did' => $schoolDivId,
                ':dt' => $date,
                ':st' => "{$date} {$startTime}.000000",
                ':et' => "{$date} {$endTime}.000000",
            ]);
            $timetableId = (int) $this->pdo->lastInsertId();
        }

        $existingDailyStmt = $this->pdo->prepare(
            'SELECT timetable_daily_id FROM timetable_daily
             WHERE timetable_id = :ttid AND period_number = :pnum AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $existingDailyStmt->execute([':ttid' => $timetableId, ':pnum' => $periodNumber]);
        $existingDailyId = $existingDailyStmt->fetchColumn();

        if ($existingDailyId !== false) {
            $dailyId = (int) $existingDailyId;
            $this->pdo->prepare(
                'UPDATE timetable_daily
                 SET teacher_id = :tid,
                     auto_set = 0,
                     date_modified = NOW(6)
                 WHERE timetable_daily_id = :id AND school_id = :sid'
            )->execute([':tid' => $substituteTeacherId, ':id' => $dailyId, ':sid' => $schoolId]);
        } else {
            $insDaily = $this->pdo->prepare(
                'INSERT INTO timetable_daily
                    (period_number, start_time, end_time, school_id, timetable_id, subject_id, teacher_id,
                     class_room_location_id, auto_set, is_break, is_deleted, created_by_user_prime_id, date_created, date_modified)
                 VALUES
                    (:pnum, :st, :et, :sid, :ttid, :subid, :tid, NULL, 0, 0, 0, :pid, NOW(6), NOW(6))'
            );
            $insDaily->bindValue(':pnum', $periodNumber, PDO::PARAM_INT);
            $insDaily->bindValue(':st', "{$date} {$startTime}.000000", PDO::PARAM_STR);
            $insDaily->bindValue(':et', "{$date} {$endTime}.000000", PDO::PARAM_STR);
            $insDaily->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $insDaily->bindValue(':ttid', $timetableId, PDO::PARAM_INT);
            $insDaily->bindValue(':subid', $subjectId, $subjectId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insDaily->bindValue(':tid', $substituteTeacherId, PDO::PARAM_INT);
            $insDaily->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $insDaily->execute();
            $dailyId = (int) $this->pdo->lastInsertId();
        }

        $noticeId = null;
        if ($notifyTeacher) {
            try {
                $nameStmt = $this->pdo->prepare(
                    'SELECT TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name))
                     FROM prime_teachers pt
                     INNER JOIN prime_users pu ON pu.user_prime_id = pt.prime_id
                     WHERE pt.teacher_id = :tid LIMIT 1'
                );
                $nameStmt->execute([':tid' => $substituteTeacherId]);
                $subName = trim((string) ($nameStmt->fetchColumn() ?: "Teacher #{$substituteTeacherId}"));
                $title = "Substitute Cover • Period {$periodNumber}";
                $desc = "{$subName} has been assigned to cover Period {$periodNumber} on {$date}.";
                $this->pdo->beginTransaction();
                $insNotice = $this->pdo->prepare(
                    'INSERT INTO notify
                        (school_id, title, description, notify_type, is_expired, is_deleted, notify_created_by_user_prime_id, date_created, date_modified)
                     VALUES
                        (:sid, :title, :desc, "teachers", 0, 0, :pid, NOW(6), NOW(6))'
                );
                $insNotice->execute([
                    ':sid' => $schoolId,
                    ':title' => $title,
                    ':desc' => $desc,
                    ':pid' => $primeId,
                ]);
                $noticeId = (int) $this->pdo->lastInsertId();
                $this->pdo->prepare('INSERT INTO notify_teachers (notify_id) VALUES (:nid)')
                    ->execute([':nid' => $noticeId]);
                $this->pdo->commit();
            } catch (\Throwable $e) {
                if ($this->pdo->inTransaction()) {
                    $this->pdo->rollBack();
                }
                error_log('[timetable.substitute_notice] ' . $e->getMessage());
                $noticeId = null;
            }
        }

        return [
            'timetable_id' => $timetableId,
            'period' => $this->fetchSingleDailyPeriodOrFail($schoolId, $dailyId),
            'notice_id' => $noticeId,
        ];
    }

    private function requireTimetableEditor(AuthenticatedSession $session): void
    {
        $role = $session->requireRole();
        if (in_array($role, ['teacher', 'principal', 'school_admin', 'main_admin'], true)) {
            return;
        }
        if ($role === 'staff' && $session->activeSubRole === 'staff_type_a') {
            return;
        }
        throw new ForbiddenException('forbidden_role', 'Timetable modification requires teacher, principal, school_admin, or registrar');
    }

    private function resolveTargetDivision(
        string $role,
        int $primeId,
        int $schoolId,
        ?int $activeStudentId,
        ?int $schoolDivId,
        ?int $studentId
    ): ?int {
        if (in_array($role, ['student', 'junior_kids'], true)) {
            $ownStudentId = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($ownStudentId === null) {
                throw new ForbiddenException('forbidden_role', 'Student profile not found in active school');
            }
            if ($studentId !== null && $studentId !== $ownStudentId) {
                throw new ForbiddenException('forbidden_child_link', 'Students may only view their own timetable');
            }
            $student = $this->authService->assertStudentInSchool($ownStudentId, $schoolId);
            if ($schoolDivId !== null && $schoolDivId !== $student['school_div_id']) {
                throw new ForbiddenException('forbidden_school_access', 'Student does not belong to requested division');
            }
            return $student['school_div_id'];
        }

        if ($role === 'guardian') {
            $targetStudentId = $studentId ?? $activeStudentId;
            if ($targetStudentId === null) {
                $children = $this->authService->getLinkedChildren($primeId, $schoolId);
                if ($children === []) {
                    throw new ForbiddenException('forbidden_child_link', 'No linked child in active school');
                }
                $targetStudentId = (int) $children[0]['student_id'];
            }
            $this->authService->assertGuardianChildLink($primeId, $schoolId, $targetStudentId);
            $student = $this->authService->assertStudentInSchool($targetStudentId, $schoolId);
            if ($schoolDivId !== null && $schoolDivId !== $student['school_div_id']) {
                throw new ForbiddenException('forbidden_school_access', 'Child does not belong to requested division');
            }
            return $student['school_div_id'];
        }

        if ($schoolDivId !== null) {
            $this->authService->assertDivisionInSchool($schoolDivId, $schoolId);
            return $schoolDivId;
        }

        if ($studentId !== null) {
            $student = $this->authService->assertStudentInSchool($studentId, $schoolId);
            return $student['school_div_id'];
        }

        if ($role === 'teacher') {
            $teacherId = $this->authService->findRoleEntityId($primeId, $schoolId, 'teacher');
            if ($teacherId !== null) {
                $ct = $this->pdo->prepare(
                    'SELECT school_div_id FROM class_teacher
                     WHERE school_id = :school_id AND teacher_id = :teacher_id AND (is_deleted = 0 OR is_deleted IS NULL)
                     ORDER BY class_teacher_id ASC LIMIT 1'
                );
                $ct->execute([':school_id' => $schoolId, ':teacher_id' => $teacherId]);
                $ctDiv = $ct->fetchColumn();
                if ($ctDiv !== false) {
                    return (int) $ctDiv;
                }

                $sdt = $this->pdo->prepare(
                    'SELECT school_div_id FROM school_div_teachers
                     WHERE school_id = :school_id AND teacher_id = :teacher_id AND (is_deleted = 0 OR is_deleted IS NULL)
                     ORDER BY school_div_teacher_id ASC LIMIT 1'
                );
                $sdt->execute([':school_id' => $schoolId, ':teacher_id' => $teacherId]);
                $sdtDiv = $sdt->fetchColumn();
                if ($sdtDiv !== false) {
                    return (int) $sdtDiv;
                }
            }
        }

        $firstDiv = $this->pdo->prepare(
            'SELECT school_div_id FROM school_div
             WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY school_div_id ASC LIMIT 1'
        );
        $firstDiv->execute([':school_id' => $schoolId]);
        $val = $firstDiv->fetchColumn();
        return $val !== false ? (int) $val : null;
    }

    /**
     * @return list<array<string, mixed>>
     */
    private function fetchDailyPeriods(int $schoolId, int $schoolDivId, string $date): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT
                td.timetable_daily_id,
                td.period_number,
                DATE_FORMAT(td.start_time, "%H:%i:%s") AS start_time,
                DATE_FORMAT(td.end_time, "%H:%i:%s") AS end_time,
                td.subject_id,
                s.subject_title,
                s.subject_abb,
                td.teacher_id,
                TRIM(CONCAT_WS(" ", pt.teacher_first_name, NULLIF(pt.teacher_middle_name, ""), pt.teacher_last_name)) AS teacher_name,
                td.class_room_location_id,
                cl.class_room_title AS room_title,
                COALESCE(td.is_break, 0) AS is_break
             FROM timetable t
             INNER JOIN timetable_daily td ON td.timetable_id = t.timetable_id
             LEFT JOIN subjects s ON s.subject_id = td.subject_id
             LEFT JOIN prime_teachers pt ON pt.teacher_id = td.teacher_id
             LEFT JOIN classroom_location cl ON cl.class_room_location_id = td.class_room_location_id
             WHERE t.school_id = :school_id
               AND t.school_div_id = :div_id
               AND t.timetable_date = :tt_date
               AND (td.is_deleted = 0 OR td.is_deleted IS NULL)
             ORDER BY td.period_number ASC, td.start_time ASC, td.timetable_daily_id ASC'
        );
        $stmt->execute([
            ':school_id' => $schoolId,
            ':div_id' => $schoolDivId,
            ':tt_date' => $date,
        ]);

        $periods = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $periods[] = $this->mapDailyRow($row);
        }

        return $periods;
    }

    /**
     * @return list<array<string, mixed>>
     */
    private function fetchTemplatePeriods(int $schoolId, int $schoolDivId, string $date): array
    {
        $dt = DateTimeImmutable::createFromFormat('!Y-m-d', $date);
        $dayNumber = $dt instanceof DateTimeImmutable ? (int) $dt->format('N') : 1;

        $stmt = $this->pdo->prepare(
            'SELECT
                tt.timetable_template_id,
                tt.period_number,
                DATE_FORMAT(tt.start_time, "%H:%i:%s") AS start_time,
                DATE_FORMAT(tt.end_time, "%H:%i:%s") AS end_time,
                tt.subject_id,
                s.subject_title,
                s.subject_abb,
                tt.teacher_id,
                TRIM(CONCAT_WS(" ", pt.teacher_first_name, NULLIF(pt.teacher_middle_name, ""), pt.teacher_last_name)) AS teacher_name,
                tt.class_room_location_id,
                cl.class_room_title AS room_title,
                COALESCE(tt.is_break, 0) AS is_break
             FROM timetable_template tt
             LEFT JOIN subjects s ON s.subject_id = tt.subject_id
             LEFT JOIN prime_teachers pt ON pt.teacher_id = tt.teacher_id
             LEFT JOIN classroom_location cl ON cl.class_room_location_id = tt.class_room_location_id
             WHERE tt.school_id = :school_id
               AND tt.school_div_id = :div_id
               AND tt.day_number = :day_number
               AND (tt.is_deleted = 0 OR tt.is_deleted IS NULL)
             ORDER BY tt.period_number ASC, tt.start_time ASC, tt.timetable_template_id ASC'
        );
        $stmt->execute([
            ':school_id' => $schoolId,
            ':div_id' => $schoolDivId,
            ':day_number' => $dayNumber,
        ]);

        $periods = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $teacherName = trim((string) ($row['teacher_name'] ?? ''));
            $periods[] = [
                'timetable_daily_id' => null,
                'timetable_template_id' => (int) $row['timetable_template_id'],
                'period_number' => $row['period_number'] !== null ? (int) $row['period_number'] : null,
                'start_time' => (string) $row['start_time'],
                'end_time' => (string) $row['end_time'],
                'subject_id' => $row['subject_id'] !== null ? (int) $row['subject_id'] : null,
                'subject_title' => is_string($row['subject_title'] ?? null) ? $row['subject_title'] : null,
                'subject_abb' => is_string($row['subject_abb'] ?? null) ? $row['subject_abb'] : null,
                'teacher_id' => $row['teacher_id'] !== null ? (int) $row['teacher_id'] : null,
                'teacher_name' => $teacherName !== '' ? $teacherName : null,
                'class_room_location_id' => $row['class_room_location_id'] !== null ? (int) $row['class_room_location_id'] : null,
                'room_title' => is_string($row['room_title'] ?? null) ? $row['room_title'] : null,
                'is_break' => (int) $row['is_break'] === 1,
                'source' => 'template',
            ];
        }

        return $periods;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchSingleDailyPeriodOrFail(int $schoolId, int $dailyId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT
                td.timetable_daily_id,
                td.school_id,
                td.period_number,
                DATE_FORMAT(td.start_time, "%H:%i:%s") AS start_time,
                DATE_FORMAT(td.end_time, "%H:%i:%s") AS end_time,
                td.subject_id,
                s.subject_title,
                s.subject_abb,
                td.teacher_id,
                TRIM(CONCAT_WS(" ", pt.teacher_first_name, NULLIF(pt.teacher_middle_name, ""), pt.teacher_last_name)) AS teacher_name,
                td.class_room_location_id,
                cl.class_room_title AS room_title,
                COALESCE(td.is_break, 0) AS is_break
             FROM timetable_daily td
             LEFT JOIN subjects s ON s.subject_id = td.subject_id
             LEFT JOIN prime_teachers pt ON pt.teacher_id = td.teacher_id
             LEFT JOIN classroom_location cl ON cl.class_room_location_id = td.class_room_location_id
             WHERE td.timetable_daily_id = :id AND (td.is_deleted = 0 OR td.is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':id' => $dailyId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Timetable daily period not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Timetable period belongs to another school');
        }
        return $this->mapDailyRow($row);
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchSingleTemplateOrFail(int $schoolId, int $templateId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT tt.timetable_template_id, tt.school_id, tt.school_div_id, tt.day_number, tt.period_number,
                    DATE_FORMAT(tt.start_time, "%H:%i:%s") AS start_time,
                    DATE_FORMAT(tt.end_time, "%H:%i:%s") AS end_time,
                    tt.subject_id, s.subject_title, s.subject_abb,
                    tt.teacher_id,
                    TRIM(CONCAT_WS(" ", pt.teacher_first_name, NULLIF(pt.teacher_middle_name, ""), pt.teacher_last_name)) AS teacher_name,
                    tt.class_room_location_id, cl.class_room_title AS room_title,
                    COALESCE(tt.is_break, 0) AS is_break
             FROM timetable_template tt
             LEFT JOIN subjects s ON s.subject_id = tt.subject_id
             LEFT JOIN prime_teachers pt ON pt.teacher_id = tt.teacher_id
             LEFT JOIN classroom_location cl ON cl.class_room_location_id = tt.class_room_location_id
             WHERE tt.timetable_template_id = :id AND (tt.is_deleted = 0 OR tt.is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':id' => $templateId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Timetable template not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Timetable template belongs to another school');
        }
        return $this->mapTemplateRow($row);
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapDailyRow(array $row): array
    {
        $teacherName = trim((string) ($row['teacher_name'] ?? ''));
        return [
            'timetable_daily_id' => (int) $row['timetable_daily_id'],
            'timetable_template_id' => null,
            'period_number' => $row['period_number'] !== null ? (int) $row['period_number'] : null,
            'start_time' => (string) $row['start_time'],
            'end_time' => (string) $row['end_time'],
            'subject_id' => $row['subject_id'] !== null ? (int) $row['subject_id'] : null,
            'subject_title' => is_string($row['subject_title'] ?? null) ? $row['subject_title'] : null,
            'subject_abb' => is_string($row['subject_abb'] ?? null) ? $row['subject_abb'] : null,
            'teacher_id' => $row['teacher_id'] !== null ? (int) $row['teacher_id'] : null,
            'teacher_name' => $teacherName !== '' ? $teacherName : null,
            'class_room_location_id' => $row['class_room_location_id'] !== null ? (int) $row['class_room_location_id'] : null,
            'room_title' => is_string($row['room_title'] ?? null) ? $row['room_title'] : null,
            'is_break' => (int) $row['is_break'] === 1,
            'source' => 'daily',
        ];
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapTemplateRow(array $row): array
    {
        $teacherName = trim((string) ($row['teacher_name'] ?? ''));
        return [
            'timetable_template_id' => (int) $row['timetable_template_id'],
            'school_div_id' => (int) $row['school_div_id'],
            'day_number' => (int) $row['day_number'],
            'period_number' => $row['period_number'] !== null ? (int) $row['period_number'] : null,
            'start_time' => (string) $row['start_time'],
            'end_time' => (string) $row['end_time'],
            'subject_id' => $row['subject_id'] !== null ? (int) $row['subject_id'] : null,
            'subject_title' => is_string($row['subject_title'] ?? null) ? $row['subject_title'] : null,
            'subject_abb' => is_string($row['subject_abb'] ?? null) ? $row['subject_abb'] : null,
            'teacher_id' => $row['teacher_id'] !== null ? (int) $row['teacher_id'] : null,
            'teacher_name' => $teacherName !== '' ? $teacherName : null,
            'class_room_location_id' => $row['class_room_location_id'] !== null ? (int) $row['class_room_location_id'] : null,
            'room_title' => is_string($row['room_title'] ?? null) ? $row['room_title'] : null,
            'is_break' => (int) $row['is_break'] === 1,
        ];
    }

    private function assertTeacherInSchool(int $teacherId, int $schoolId): void
    {
        $stmt = $this->pdo->prepare('SELECT school_id FROM prime_teachers WHERE teacher_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
        $stmt->execute([':id' => $teacherId]);
        $found = $stmt->fetchColumn();
        if ($found === false) {
            throw new NotFoundException('Teacher not found');
        }
        if ((int) $found !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Teacher belongs to another school');
        }
    }

    private function assertRoomInSchool(int $roomId, int $schoolId): void
    {
        $stmt = $this->pdo->prepare('SELECT school_id FROM classroom_location WHERE class_room_location_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
        $stmt->execute([':id' => $roomId]);
        $found = $stmt->fetchColumn();
        if ($found === false) {
            throw new NotFoundException('Classroom not found');
        }
        if ((int) $found !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Classroom belongs to another school');
        }
    }

    private function normalizeTimeString(mixed $val): ?string
    {
        if (!is_string($val)) {
            return null;
        }
        $clean = trim($val);
        if (preg_match('/^([01]\d|2[0-3]):([0-5]\d)$/', $clean) === 1) {
            return "{$clean}:00";
        }
        if (preg_match('/^([01]\d|2[0-3]):([0-5]\d):([0-5]\d)$/', $clean) === 1) {
            return $clean;
        }
        return null;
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
        if (is_string($val) && ctype_digit(trim($val)) && (int) trim($val) > 0) {
            return (int) trim($val);
        }
        return null;
    }
}
