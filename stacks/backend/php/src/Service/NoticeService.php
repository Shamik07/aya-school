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

final class NoticeService
{
    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService
    ) {
    }

    /**
     * @return array<string, mixed>
     */
    public function listNotices(AuthenticatedSession $session, bool $includeExpired): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $scope = $this->resolveViewerScope($role, $primeId, $schoolId, $session->activeStudentId);

        $sql = 'SELECT
                    n.notify_id,
                    n.school_id,
                    COALESCE(n.title, "") AS title,
                    COALESCE(n.description, "") AS description,
                    COALESCE(n.notify_type, "school") AS notify_type,
                    n.notify_expiry_date,
                    n.is_expired,
                    n.date_created,
                    n.notify_created_by_user_prime_id,
                    ns.notify_school_id,
                    nc.school_class_id AS nc_class_id,
                    nc.send_to_students AS nc_students,
                    nc.send_to_guardians AS nc_guardians,
                    nc.send_to_teachers AS nc_teachers,
                    nd.school_div_id AS nd_div_id,
                    nd.send_to_students AS nd_students,
                    nd.send_to_guardians AS nd_guardians,
                    nd.send_to_teachers AS nd_teachers,
                    nst.notify_student_id,
                    nst.send_to_guardians AS nst_guardians,
                    ng.notify_guardian_id,
                    nt.notify_teacher_id,
                    nact.notify_all_class_teachers_id,
                    nast.notify_all_subject_teachers_id
                FROM notify n
                LEFT JOIN notify_school ns ON ns.notify_id = n.notify_id
                LEFT JOIN notify_class nc ON nc.notify_id = n.notify_id
                LEFT JOIN notify_div nd ON nd.notify_id = n.notify_id
                LEFT JOIN notify_students nst ON nst.notify_id = n.notify_id
                LEFT JOIN notify_guardians ng ON ng.notify_id = n.notify_id
                LEFT JOIN notify_teachers nt ON nt.notify_id = n.notify_id
                LEFT JOIN notify_all_class_teachers nact ON nact.notify_id = n.notify_id
                LEFT JOIN notify_all_subject_teachers nast ON nast.notify_id = n.notify_id
                WHERE n.school_id = :school_id
                  AND (n.is_deleted = 0 OR n.is_deleted IS NULL)';

        if (!$includeExpired) {
            $sql .= ' AND (n.is_expired = 0 OR n.is_expired IS NULL)
                      AND (n.notify_expiry_date IS NULL OR n.notify_expiry_date >= NOW(6))';
        }

        $sql .= ' ORDER BY n.date_created DESC, n.notify_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute([':school_id' => $schoolId]);
        $rows = $stmt->fetchAll(PDO::FETCH_ASSOC);

        $notices = [];
        foreach ($rows as $row) {
            if (!$this->isNoticeVisibleToScope($row, $role, $primeId, $scope)) {
                continue;
            }
            $notices[] = $this->mapSummary($row);
        }

        return [
            'school_id' => $schoolId,
            'notices' => $notices,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getNotice(AuthenticatedSession $session, int $noticeId): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $stmt = $this->pdo->prepare(
            'SELECT
                n.notify_id,
                n.school_id,
                COALESCE(n.title, "") AS title,
                COALESCE(n.description, "") AS description,
                COALESCE(n.notify_type, "school") AS notify_type,
                n.notify_expiry_date,
                n.is_expired,
                n.is_deleted,
                n.date_created,
                n.notify_created_by_user_prime_id,
                ns.notify_school_id,
                nc.school_class_id AS nc_class_id,
                nc.send_to_students AS nc_students,
                nc.send_to_guardians AS nc_guardians,
                nc.send_to_teachers AS nc_teachers,
                nd.school_div_id AS nd_div_id,
                nd.send_to_students AS nd_students,
                nd.send_to_guardians AS nd_guardians,
                nd.send_to_teachers AS nd_teachers,
                nst.notify_student_id,
                nst.send_to_guardians AS nst_guardians,
                ng.notify_guardian_id,
                nt.notify_teacher_id,
                nact.notify_all_class_teachers_id,
                nast.notify_all_subject_teachers_id
             FROM notify n
             LEFT JOIN notify_school ns ON ns.notify_id = n.notify_id
             LEFT JOIN notify_class nc ON nc.notify_id = n.notify_id
             LEFT JOIN notify_div nd ON nd.notify_id = n.notify_id
             LEFT JOIN notify_students nst ON nst.notify_id = n.notify_id
             LEFT JOIN notify_guardians ng ON ng.notify_id = n.notify_id
             LEFT JOIN notify_teachers nt ON nt.notify_id = n.notify_id
             LEFT JOIN notify_all_class_teachers nact ON nact.notify_id = n.notify_id
             LEFT JOIN notify_all_subject_teachers nast ON nast.notify_id = n.notify_id
             WHERE n.notify_id = :notify_id
             LIMIT 1'
        );
        $stmt->execute([':notify_id' => $noticeId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($row) || (int) ($row['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('Notice not found');
        }

        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Notice belongs to another school');
        }

        $scope = $this->resolveViewerScope($role, $primeId, $schoolId, $session->activeStudentId);
        if (!$this->isNoticeVisibleToScope($row, $role, $primeId, $scope)) {
            throw new ForbiddenException('forbidden_role', 'Notice is not targeted to your role or class');
        }

        $detail = $this->mapSummary($row);
        $detail['created_by_prime_id'] = (int) $row['notify_created_by_user_prime_id'];

        return [
            'notice' => $detail,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createNotice(AuthenticatedSession $session, array $body): array
    {
        $role = $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $targetType = is_string($body['target_type'] ?? null) ? trim($body['target_type']) : '';
        $targetId = $this->toPositiveInt($body['target_id'] ?? null);
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';
        $expiresAtRaw = is_string($body['expires_at'] ?? null) ? trim($body['expires_at']) : '';

        $fields = [];
        if (!in_array($targetType, ['school', 'class', 'division', 'students', 'guardians', 'teachers'], true)) {
            $fields['target_type'] = 'target_type must be school, class, division, students, guardians, or teachers';
        }
        if ($title === '' || strlen($title) > 255) {
            $fields['title'] = 'title must be 1..255 characters';
        }
        if ($description === '' || strlen($description) > 500) {
            $fields['description'] = 'description must be 1..500 characters';
        }
        $expiresDt = $this->parseIsoDateTime($expiresAtRaw);
        if ($expiresDt === null) {
            $fields['expires_at'] = 'expires_at must be a valid ISO-8601 date-time';
        }
        if ($targetType === 'class' && $targetId === null) {
            $fields['target_id'] = 'target_id (school_class_id) is required for class notices';
        }
        if ($targetType === 'division' && $targetId === null) {
            $fields['target_id'] = 'target_id (school_div_id) is required for division notices';
        }
        if ($fields !== []) {
            throw new ValidationException($fields);
        }

        /** @var DateTimeImmutable $expiresDt */
        if ($targetType === 'class' && $targetId !== null) {
            $this->assertClassInSchool($targetId, $schoolId);
        } elseif ($targetType === 'division' && $targetId !== null) {
            $this->authService->assertDivisionInSchool($targetId, $schoolId);
        }

        $expirySql = $expiresDt->setTimezone(new DateTimeZone('UTC'))->format('Y-m-d H:i:s.u');

        $this->pdo->beginTransaction();
        try {
            $ins = $this->pdo->prepare(
                'INSERT INTO notify
                    (school_id, title, description, notify_has_image, notify_image_link,
                     notify_sent_date, notify_expiry_date, notify_sent, is_deleted, is_expired, notify_type,
                     notify_created_by_user_prime_id, notify_created_by_user_account_id,
                     notify_created_by_user_sub_account_type, date_created, date_modified)
                 VALUES
                    (:school_id, :title, :description, 0, NULL,
                     NOW(6), :expiry_date, 1, 0, 0, :notify_type,
                     :prime_id, :account_id, :role, NOW(6), NOW(6))'
            );
            $ins->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
            $ins->bindValue(':title', $title, PDO::PARAM_STR);
            $ins->bindValue(':description', $description, PDO::PARAM_STR);
            $ins->bindValue(':expiry_date', $expirySql, PDO::PARAM_STR);
            $ins->bindValue(':notify_type', $targetType, PDO::PARAM_STR);
            $ins->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
            $ins->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':role', $role, PDO::PARAM_STR);
            $ins->execute();

            $notifyId = (int) $this->pdo->lastInsertId();

            switch ($targetType) {
                case 'school':
                    $tStmt = $this->pdo->prepare('INSERT INTO notify_school (notify_id) VALUES (:notify_id)');
                    $tStmt->execute([':notify_id' => $notifyId]);
                    break;
                case 'class':
                    $tStmt = $this->pdo->prepare(
                        'INSERT INTO notify_class (school_class_id, notify_id, send_to_students, send_to_guardians, send_to_teachers)
                         VALUES (:target_id, :notify_id, 1, 1, 1)'
                    );
                    $tStmt->execute([':target_id' => $targetId, ':notify_id' => $notifyId]);
                    break;
                case 'division':
                    $tStmt = $this->pdo->prepare(
                        'INSERT INTO notify_div (school_div_id, notify_id, send_to_students, send_to_guardians, send_to_teachers)
                         VALUES (:target_id, :notify_id, 1, 1, 1)'
                    );
                    $tStmt->execute([':target_id' => $targetId, ':notify_id' => $notifyId]);
                    break;
                case 'students':
                    $tStmt = $this->pdo->prepare(
                        'INSERT INTO notify_students (notify_id, send_to_guardians) VALUES (:notify_id, 1)'
                    );
                    $tStmt->execute([':notify_id' => $notifyId]);
                    break;
                case 'guardians':
                    $tStmt = $this->pdo->prepare('INSERT INTO notify_guardians (notify_id) VALUES (:notify_id)');
                    $tStmt->execute([':notify_id' => $notifyId]);
                    break;
                case 'teachers':
                    $tStmt = $this->pdo->prepare('INSERT INTO notify_teachers (notify_id) VALUES (:notify_id)');
                    $tStmt->execute([':notify_id' => $notifyId]);
                    break;
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return $this->getNotice($session, $notifyId);
    }

    /**
     * @return array{class_ids: list<int>, div_ids: list<int>}
     */
    private function resolveViewerScope(string $role, int $primeId, int $schoolId, ?int $activeStudentId): array
    {
        $classIds = [];
        $divIds = [];

        if ($role === 'student') {
            $stmt = $this->pdo->prepare(
                'SELECT school_class_id, school_div_id
                 FROM prime_students
                 WHERE prime_id = :prime_id AND school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)'
            );
            $stmt->execute([':prime_id' => $primeId, ':school_id' => $schoolId]);
            foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $classIds[] = (int) $r['school_class_id'];
                $divIds[] = (int) $r['school_div_id'];
            }
        } elseif ($role === 'guardian') {
            $sql = 'SELECT ps.school_class_id, ps.school_div_id
                    FROM prime_guardians pg
                    INNER JOIN prime_students ps ON ps.student_id = pg.student_id
                    WHERE pg.prime_id = :prime_id
                      AND pg.school_id = :school_id
                      AND (pg.is_deleted = 0 OR pg.is_deleted IS NULL)
                      AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)';
            $params = [':prime_id' => $primeId, ':school_id' => $schoolId];
            if ($activeStudentId !== null) {
                $sql .= ' AND ps.student_id = :student_id';
                $params[':student_id'] = $activeStudentId;
            }
            $stmt = $this->pdo->prepare($sql);
            $stmt->execute($params);
            foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $classIds[] = (int) $r['school_class_id'];
                $divIds[] = (int) $r['school_div_id'];
            }
        }

        return [
            'class_ids' => array_values(array_unique($classIds)),
            'div_ids' => array_values(array_unique($divIds)),
        ];
    }

    /**
     * @param array<string, mixed> $row
     * @param array{class_ids: list<int>, div_ids: list<int>} $scope
     */
    private function isNoticeVisibleToScope(array $row, string $role, int $primeId, array $scope): bool
    {
        if (in_array($role, ['principal', 'school_admin'], true)) {
            return true;
        }
        if ((int) $row['notify_created_by_user_prime_id'] === $primeId) {
            return true;
        }
        if ($row['notify_school_id'] !== null) {
            return true;
        }

        if ($role === 'teacher') {
            if (
                $row['notify_teacher_id'] !== null ||
                $row['notify_all_class_teachers_id'] !== null ||
                $row['notify_all_subject_teachers_id'] !== null
            ) {
                return true;
            }
            if ($row['nc_class_id'] !== null && (int) ($row['nc_teachers'] ?? 1) === 1) {
                return true;
            }
            if ($row['nd_div_id'] !== null && (int) ($row['nd_teachers'] ?? 1) === 1) {
                return true;
            }
            return (string) $row['notify_type'] === 'school';
        }

        if ($role === 'student') {
            if ($row['notify_student_id'] !== null) {
                return true;
            }
            if ($row['nc_class_id'] !== null && (int) ($row['nc_students'] ?? 1) === 1) {
                return in_array((int) $row['nc_class_id'], $scope['class_ids'], true);
            }
            if ($row['nd_div_id'] !== null && (int) ($row['nd_students'] ?? 1) === 1) {
                return in_array((int) $row['nd_div_id'], $scope['div_ids'], true);
            }
            return (string) $row['notify_type'] === 'school';
        }

        if ($role === 'guardian') {
            if ($row['notify_guardian_id'] !== null) {
                return true;
            }
            if ($row['notify_student_id'] !== null && (int) ($row['nst_guardians'] ?? 1) === 1) {
                return true;
            }
            if ($row['nc_class_id'] !== null && (int) ($row['nc_guardians'] ?? 1) === 1) {
                return in_array((int) $row['nc_class_id'], $scope['class_ids'], true);
            }
            if ($row['nd_div_id'] !== null && (int) ($row['nd_guardians'] ?? 1) === 1) {
                return in_array((int) $row['nd_div_id'], $scope['div_ids'], true);
            }
            return (string) $row['notify_type'] === 'school';
        }

        return false;
    }

    /**
     * Mark a notice as read for the authenticated user (`B1-3`).
     *
     * @return array<string, mixed>
     */
    public function markNoticeRead(AuthenticatedSession $session, int $noticeId): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $this->getNotice($session, $noticeId);
        $this->ensureReceiptsTable();

        $existing = $this->pdo->prepare(
            'SELECT receipt_id FROM aya_notice_receipts WHERE notify_id = :nid AND user_prime_id = :pid LIMIT 1'
        );
        $existing->execute([':nid' => $noticeId, ':pid' => $primeId]);
        if ($existing->fetchColumn() === false) {
            $this->pdo->prepare(
                'INSERT INTO aya_notice_receipts (notify_id, school_id, user_prime_id, is_read, is_acknowledged)
                 VALUES (:nid, :sid, :pid, 1, 0)'
            )->execute([':nid' => $noticeId, ':sid' => $schoolId, ':pid' => $primeId]);
        } else {
            $this->pdo->prepare(
                'UPDATE aya_notice_receipts SET is_read = 1 WHERE notify_id = :nid AND user_prime_id = :pid'
            )->execute([':nid' => $noticeId, ':pid' => $primeId]);
        }

        return [
            'notify_id' => $noticeId,
            'is_read' => true,
            'seen_count' => $this->countSeenReceipts($noticeId, $schoolId),
        ];
    }

    /**
     * Acknowledge an urgent notice for the authenticated user (`B1-3`).
     *
     * @return array<string, mixed>
     */
    public function acknowledgeNotice(AuthenticatedSession $session, int $noticeId): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $this->getNotice($session, $noticeId);
        $this->ensureReceiptsTable();

        $existing = $this->pdo->prepare(
            'SELECT receipt_id FROM aya_notice_receipts WHERE notify_id = :nid AND user_prime_id = :pid LIMIT 1'
        );
        $existing->execute([':nid' => $noticeId, ':pid' => $primeId]);
        if ($existing->fetchColumn() === false) {
            $this->pdo->prepare(
                'INSERT INTO aya_notice_receipts (notify_id, school_id, user_prime_id, is_read, is_acknowledged)
                 VALUES (:nid, :sid, :pid, 1, 1)'
            )->execute([':nid' => $noticeId, ':sid' => $schoolId, ':pid' => $primeId]);
        } else {
            $this->pdo->prepare(
                'UPDATE aya_notice_receipts SET is_read = 1, is_acknowledged = 1 WHERE notify_id = :nid AND user_prime_id = :pid'
            )->execute([':nid' => $noticeId, ':pid' => $primeId]);
        }

        return [
            'notify_id' => $noticeId,
            'is_read' => true,
            'is_acknowledged' => true,
            'seen_count' => $this->countSeenReceipts($noticeId, $schoolId),
        ];
    }

    /**
     * Compute unseen recipient count and record a reminder pulse (`B1-3`).
     *
     * @return array<string, mixed>
     */
    public function remindUnseenNotice(AuthenticatedSession $session, int $noticeId): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $this->getNotice($session, $noticeId);
        $this->ensureReceiptsTable();

        $seenCount = $this->countSeenReceipts($noticeId, $schoolId);
        $totalRecipients = $this->estimateTotalRecipients($schoolId, $seenCount);
        $remindedCount = max(0, $totalRecipients - $seenCount);

        return [
            'notify_id' => $noticeId,
            'seen_count' => $seenCount,
            'total_recipients' => $totalRecipients,
            'reminded_count' => $remindedCount,
        ];
    }

    private function ensureReceiptsTable(): void
    {
        if ($this->pdo->getAttribute(PDO::ATTR_DRIVER_NAME) !== 'sqlite') {
            return;
        }
        try {
            $this->pdo->exec(
                'CREATE TABLE IF NOT EXISTS aya_notice_receipts (
                    receipt_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    notify_id INTEGER NOT NULL,
                    school_id INTEGER NOT NULL,
                    user_prime_id INTEGER NOT NULL,
                    is_read INTEGER NOT NULL DEFAULT 1,
                    is_acknowledged INTEGER NOT NULL DEFAULT 0
                )'
            );
        } catch (Throwable $e) {
            error_log('[notice.ensure_receipts] ' . $e->getMessage());
        }
    }

    private function countSeenReceipts(int $noticeId, int $schoolId): int
    {
        try {
            $stmt = $this->pdo->prepare(
                'SELECT COUNT(*) FROM aya_notice_receipts WHERE notify_id = :nid AND school_id = :sid AND is_read = 1'
            );
            $stmt->execute([':nid' => $noticeId, ':sid' => $schoolId]);
            return (int) $stmt->fetchColumn();
        } catch (Throwable $e) {
            error_log('[notice.count_seen_receipts] ' . $e->getMessage());
            return 0;
        }
    }

    private function estimateTotalRecipients(int $schoolId, int $floor): int
    {
        try {
            $stmt = $this->pdo->prepare(
                'SELECT COUNT(*) FROM prime_students WHERE school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)'
            );
            $stmt->execute([':sid' => $schoolId]);
            $count = (int) $stmt->fetchColumn();
            return max($floor, $count > 0 ? $count : 1);
        } catch (Throwable $e) {
            error_log('[notice.estimate_recipients] ' . $e->getMessage());
            return max($floor, 1);
        }
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapSummary(array $row): array
    {
        $targetType = (string) ($row['notify_type'] ?? 'school');
        $targetId = null;
        if ($row['nc_class_id'] !== null) {
            $targetType = 'class';
            $targetId = (int) $row['nc_class_id'];
        } elseif ($row['nd_div_id'] !== null) {
            $targetType = 'division';
            $targetId = (int) $row['nd_div_id'];
        } elseif ($row['notify_student_id'] !== null) {
            $targetType = 'students';
        } elseif ($row['notify_guardian_id'] !== null) {
            $targetType = 'guardians';
        } elseif ($row['notify_teacher_id'] !== null) {
            $targetType = 'teachers';
        } elseif ($row['notify_school_id'] !== null) {
            $targetType = 'school';
        }

        $expiresIso = $this->formatIsoUtc(is_string($row['notify_expiry_date'] ?? null) ? $row['notify_expiry_date'] : null);
        $createdIso = $this->formatIsoUtc(is_string($row['date_created'] ?? null) ? $row['date_created'] : null);
        $isExpired = (int) ($row['is_expired'] ?? 0) === 1;
        if (!$isExpired && $expiresIso !== null) {
            $expDt = new DateTimeImmutable($expiresIso);
            $isExpired = $expDt < new DateTimeImmutable('now', new DateTimeZone('UTC'));
        }

        return [
            'notify_id' => (int) $row['notify_id'],
            'school_id' => (int) $row['school_id'],
            'title' => (string) $row['title'],
            'description' => (string) $row['description'],
            'target_type' => $targetType,
            'target_id' => $targetId,
            'expires_at' => $expiresIso,
            'is_expired' => $isExpired,
            'created_at' => $createdIso,
        ];
    }

    private function assertClassInSchool(int $schoolClassId, int $schoolId): void
    {
        $stmt = $this->pdo->prepare(
            'SELECT school_id FROM school_class
             WHERE school_class_id = :id AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':id' => $schoolClassId]);
        $foundSchoolId = $stmt->fetchColumn();
        if ($foundSchoolId === false) {
            throw new NotFoundException('Class not found');
        }
        if ((int) $foundSchoolId !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Class belongs to another school');
        }
    }

    private function parseIsoDateTime(string $raw): ?DateTimeImmutable
    {
        if ($raw === '') {
            return null;
        }
        try {
            return new DateTimeImmutable($raw);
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
        if (is_string($val) && ctype_digit($val) && (int) $val > 0) {
            return (int) $val;
        }
        return null;
    }
}
