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

final class Stage4MessagingSocialService
{
    /** @var list<string> */
    public const CONTEXT_TYPES = [
        'direct_group',
        'lecture_doubt',
        'live_session',
        'enquiry',
        'club',
        'event',
        'news',
        'discuss',
        'assign_task',
        'project_plan',
        'vacancy',
        'support_founder',
    ];

    /** @var list<string> */
    private const STAFF_ONLY_CONTEXTS = [
        'assign_task',
        'project_plan',
        'vacancy',
        'support_founder',
    ];

    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService
    ) {
    }

    // =========================================================================
    // S4.1 — Shared Self-Hosted 12-Context Thread Engine (`/api/v1/threads*`)
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function listThreads(AuthenticatedSession $session, ?string $contextType): array
    {
        $role = $this->assertNotJuniorKids($session, 'messages');
        if ($role === 'guest') {
            throw new ForbiddenException('forbidden_role', 'Guest accounts cannot access internal campus threads');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        if ($contextType !== null && !in_array($contextType, self::CONTEXT_TYPES, true)) {
            throw new ValidationException([
                'context_type' => 'context_type must be one of: ' . implode(', ', self::CONTEXT_TYPES),
            ]);
        }

        if ($contextType !== null && in_array($contextType, self::STAFF_ONLY_CONTEXTS, true) && !$this->isStaffOrFacultyRole($role)) {
            throw new ForbiddenException('forbidden_role', 'This thread context requires faculty, staff, or administrator role');
        }

        $sql = 'SELECT thread_id, school_id, context_type, context_id, title, chat_active,
                       participant_prime_ids_json, message_count, last_message_preview,
                       created_by_prime_id, created_at, updated_at
                FROM aya_context_threads
                WHERE school_id = :school_id AND is_deleted = 0';
        $params = [':school_id' => $schoolId];

        if ($contextType !== null) {
            $sql .= ' AND context_type = :ctx_type';
            $params[':ctx_type'] = $contextType;
        }
        $sql .= ' ORDER BY updated_at DESC, thread_id DESC LIMIT 200';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $threads = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $rowCtx = (string) $row['context_type'];
            if (in_array($rowCtx, self::STAFF_ONLY_CONTEXTS, true) && !$this->isStaffOrFacultyRole($role)) {
                continue;
            }
            if ($rowCtx === 'direct_group' && !$this->canViewDirectGroupRow($row, $primeId, $role)) {
                continue;
            }
            $threads[] = $this->mapThreadRow($row);
        }

        return [
            'school_id' => $schoolId,
            'threads' => $threads,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createThread(AuthenticatedSession $session, array $body): array
    {
        $role = $this->assertNotJuniorKids($session, 'messages');
        if ($role === 'guest') {
            throw new ForbiddenException('forbidden_role', 'Guest accounts cannot create campus threads');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $contextType = is_string($body['context_type'] ?? null) && trim($body['context_type']) !== ''
            ? strtolower(trim($body['context_type']))
            : 'direct_group';
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $contextId = $this->toPositiveInt($body['context_id'] ?? null);
        $chatActive = array_key_exists('chat_active', $body) ? (bool) $body['chat_active'] : true;
        $initialMessage = is_string($body['initial_message'] ?? null) ? trim($body['initial_message']) : '';

        $errors = [];
        if (!in_array($contextType, self::CONTEXT_TYPES, true)) {
            $errors['context_type'] = 'context_type must be one of: ' . implode(', ', self::CONTEXT_TYPES);
        }
        if ($title === '' || strlen($title) > 255) {
            $errors['title'] = 'title must be 1..255 characters';
        }
        if ($contextType !== 'direct_group' && $contextId === null) {
            $errors['context_id'] = 'context_id is required for contextual threads';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        if (in_array($contextType, self::STAFF_ONLY_CONTEXTS, true) && !$this->isStaffOrFacultyRole($role)) {
            throw new ForbiddenException('forbidden_role', 'This thread context requires faculty, staff, or administrator role');
        }

        $participantIds = [];
        if (isset($body['participant_prime_ids']) && is_array($body['participant_prime_ids'])) {
            foreach ($body['participant_prime_ids'] as $rawPid) {
                $pid = $this->toPositiveInt($rawPid);
                if ($pid !== null) {
                    $this->assertPrimeInSchool($pid, $schoolId);
                    $participantIds[$pid] = $pid;
                }
            }
            if ($participantIds !== []) {
                $participantIds[$primeId] = $primeId;
            }
        }
        $participantsJson = $participantIds !== []
            ? json_encode(array_values($participantIds), JSON_THROW_ON_ERROR)
            : null;

        $this->pdo->beginTransaction();
        try {
            if ($contextType === 'direct_group' && $contextId === null) {
                $insChat = $this->pdo->prepare(
                    'INSERT INTO chat
                        (school_id, chat_type, room, title, description, last_message, total_message_count,
                         is_deleted, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                         date_created, date_modified)
                     VALUES
                        (:school_id, :chat_type, :room, :title, :desc, NULL, 0,
                         0, :prime_id, :account_id, :role, NOW(6), NOW(6))'
                );
                $insChat->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
                $insChat->bindValue(':chat_type', count($participantIds) === 2 ? 'direct' : 'group', PDO::PARAM_STR);
                $insChat->bindValue(':room', 'aya-s' . $schoolId . '-chat-' . bin2hex(random_bytes(4)), PDO::PARAM_STR);
                $insChat->bindValue(':title', substr($title, 0, 150), PDO::PARAM_STR);
                $insChat->bindValue(':desc', substr($title, 0, 500), PDO::PARAM_STR);
                $insChat->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
                $insChat->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $insChat->bindValue(':role', $role, PDO::PARAM_STR);
                $insChat->execute();
                $contextId = (int) $this->pdo->lastInsertId();

                $chatMembers = $participantIds !== [] ? array_values($participantIds) : [$primeId];
                $insCu = $this->pdo->prepare(
                    'INSERT INTO chat_users
                        (chat_id, is_creator, is_admin, left_by_user, blocked_by_user, mute_by_user, is_deleted,
                         message_read_count, user_prime_id, date_created, date_modified)
                     VALUES
                        (:chat_id, :is_creator, :is_admin, 0, 0, 0, 0, 0, :pid, NOW(6), NOW(6))'
                );
                foreach ($chatMembers as $memberPid) {
                    $insCu->execute([
                        ':chat_id' => $contextId,
                        ':is_creator' => $memberPid === $primeId ? 1 : 0,
                        ':is_admin' => $memberPid === $primeId ? 1 : 0,
                        ':pid' => $memberPid,
                    ]);
                }
            } else {
                /** @var int $contextId */
                $this->assertContextEntityInSchool($contextType, $contextId, $schoolId);
            }

            $threadRow = $this->ensureThreadRow(
                schoolId: $schoolId,
                contextType: $contextType,
                contextId: $contextId,
                defaultTitle: $title,
                creatorPrimeId: $primeId,
                chatActive: $chatActive,
                participantsJson: $participantsJson,
                overrideTitle: true
            );

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        if ($initialMessage !== '') {
            $posted = $this->postThreadMessage($session, $contextType, (int) $threadRow['context_id'], [
                'body' => $initialMessage,
            ]);
            return ['thread' => $posted['thread']];
        }

        return ['thread' => $this->mapThreadRow($threadRow)];
    }

    /**
     * @return array<string, mixed>
     */
    public function listThreadMessages(
        AuthenticatedSession $session,
        string $contextType,
        int $contextId,
        int $afterId = 0,
        int $limit = 50
    ): array {
        $role = $this->assertNotJuniorKids($session, 'messages');
        if ($role === 'guest') {
            throw new ForbiddenException('forbidden_role', 'Guest accounts cannot access internal campus messages');
        }
        $contextType = $this->validateContextType($contextType);
        $limit = max(1, min(200, $limit));
        $afterId = max(0, $afterId);

        $threadRow = $this->resolveAccessibleThread($session, $contextType, $contextId);
        $threadId = (int) $threadRow['thread_id'];

        $stmt = $this->pdo->prepare(
            'SELECT message_id, thread_id, sender_user_id, sender_prime_id, sender_name, sender_role,
                    body, attachment_document_id, created_at
             FROM aya_context_messages
             WHERE thread_id = :thread_id
               AND is_deleted = 0
               AND message_id > :after_id
             ORDER BY message_id ASC
             LIMIT ' . $limit
        );
        $stmt->execute([
            ':thread_id' => $threadId,
            ':after_id' => $afterId,
        ]);

        $messages = [];
        $maxReturnedId = 0;
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $mid = (int) $row['message_id'];
            if ($mid > $maxReturnedId) {
                $maxReturnedId = $mid;
            }
            $messages[] = $this->mapMessageRow($row);
        }

        if ($maxReturnedId === 0) {
            $maxStmt = $this->pdo->prepare(
                'SELECT COALESCE(MAX(message_id), 0) FROM aya_context_messages WHERE thread_id = :tid AND is_deleted = 0'
            );
            $maxStmt->execute([':tid' => $threadId]);
            $maxReturnedId = (int) $maxStmt->fetchColumn();
        }

        return [
            'thread' => $this->mapThreadRow($threadRow),
            'messages' => $messages,
            'latest_id' => $maxReturnedId,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function postThreadMessage(
        AuthenticatedSession $session,
        string $contextType,
        int $contextId,
        array $body
    ): array {
        $contextType = $this->validateContextType($contextType);
        $role = $this->assertNotJuniorKids($session, 'messages');
        if ($role === 'guest') {
            throw new ForbiddenException('forbidden_role', 'Guest accounts cannot post messages');
        }

        $threadRow = $this->resolveAccessibleThread($session, $contextType, $contextId);
        if ((int) ($threadRow['chat_active'] ?? 1) === 0) {
            throw new ForbiddenException('thread_chat_disabled', 'Messaging is currently disabled on this thread');
        }

        $threadSchoolId = (int) $threadRow['school_id'];
        $threadId = (int) $threadRow['thread_id'];
        $primeId = $session->activePrimeId;
        $senderName = $this->resolveSenderDisplayName($session, $primeId);

        $text = is_string($body['body'] ?? ($body['message'] ?? null))
            ? trim((string) ($body['body'] ?? $body['message']))
            : '';
        $attachmentDocId = $this->toPositiveInt($body['attachment_document_id'] ?? null);

        $errors = [];
        if ($text === '' && $attachmentDocId === null) {
            $errors['body'] = 'body is required unless attachment_document_id is provided';
        }
        if (strlen($text) > 4000) {
            $errors['body'] = 'body must be at most 4000 characters';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        if ($attachmentDocId !== null) {
            $this->assertDocumentInSchool($attachmentDocId, $threadSchoolId);
        }
        if ($text === '') {
            $text = '[Shared DMS Attachment #' . $attachmentDocId . ']';
        }

        $preview = mb_substr($text, 0, 240);

        $this->pdo->beginTransaction();
        try {
            $ins = $this->pdo->prepare(
                'INSERT INTO aya_context_messages
                    (thread_id, school_id, sender_user_id, sender_prime_id, sender_name, sender_role,
                     body, attachment_document_id, is_deleted, created_at)
                 VALUES
                    (:tid, :sid, :uid, :pid, :sname, :srole, :body, :doc_id, 0, NOW(6))'
            );
            $ins->bindValue(':tid', $threadId, PDO::PARAM_INT);
            $ins->bindValue(':sid', $threadSchoolId, PDO::PARAM_INT);
            $ins->bindValue(':uid', $session->userId, PDO::PARAM_INT);
            $ins->bindValue(':pid', $primeId, $primeId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':sname', $senderName, PDO::PARAM_STR);
            $ins->bindValue(':srole', $role, PDO::PARAM_STR);
            $ins->bindValue(':body', $text, PDO::PARAM_STR);
            $ins->bindValue(':doc_id', $attachmentDocId, $attachmentDocId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->execute();
            $messageId = (int) $this->pdo->lastInsertId();

            $this->pdo->prepare(
                'UPDATE aya_context_threads
                 SET message_count = message_count + 1,
                     last_message_preview = :preview,
                     updated_at = NOW(6)
                 WHERE thread_id = :tid'
            )->execute([
                ':preview' => $preview,
                ':tid' => $threadId,
            ]);

            if ($contextType === 'support_founder') {
                $this->pdo->prepare(
                    'UPDATE client_support
                     SET last_message = :preview,
                         total_message_count = COALESCE(total_message_count, 0) + 1,
                         client_support_date_modified = NOW(6)
                     WHERE client_support_id = :cid'
                )->execute([':preview' => $preview, ':cid' => $contextId]);
            } elseif ($contextType === 'direct_group') {
                $this->pdo->prepare(
                    'UPDATE chat
                     SET last_message = :preview,
                         total_message_count = COALESCE(total_message_count, 0) + 1,
                         date_modified = NOW(6)
                     WHERE chat_id = :cid AND school_id = :sid'
                )->execute([':preview' => $preview, ':cid' => $contextId, ':sid' => $threadSchoolId]);
            } elseif ($contextType === 'club') {
                $this->pdo->prepare(
                    'UPDATE club
                     SET last_message = :preview,
                         total_messages_count = COALESCE(total_messages_count, 0) + 1,
                         date_modified = NOW(6)
                     WHERE club_id = :cid AND school_id = :sid'
                )->execute([':preview' => $preview, ':cid' => $contextId, ':sid' => $threadSchoolId]);
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        $msgStmt = $this->pdo->prepare(
            'SELECT message_id, thread_id, sender_user_id, sender_prime_id, sender_name, sender_role,
                    body, attachment_document_id, created_at
             FROM aya_context_messages
             WHERE message_id = :mid LIMIT 1'
        );
        $msgStmt->execute([':mid' => $messageId]);
        /** @var array<string, mixed> $msgRow */
        $msgRow = $msgStmt->fetch(PDO::FETCH_ASSOC);

        $updatedThread = $this->fetchThreadById($threadId);

        return [
            'thread' => $this->mapThreadRow($updatedThread),
            'message' => $this->mapMessageRow($msgRow),
            'latest_id' => $messageId,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function moderateThread(
        AuthenticatedSession $session,
        string $contextType,
        int $contextId,
        array $body
    ): array {
        $session->requireTeacherOrAdmin();
        $contextType = $this->validateContextType($contextType);

        if (!array_key_exists('chat_active', $body) || !is_bool($body['chat_active'])) {
            throw new ValidationException(['chat_active' => 'chat_active (boolean) is required']);
        }
        $chatActive = $body['chat_active'];

        $threadRow = $this->resolveAccessibleThread($session, $contextType, $contextId);
        $threadId = (int) $threadRow['thread_id'];

        $this->pdo->prepare(
            'UPDATE aya_context_threads SET chat_active = :active, updated_at = NOW(6) WHERE thread_id = :tid'
        )->execute([
            ':active' => $chatActive ? 1 : 0,
            ':tid' => $threadId,
        ]);

        if ($contextType === 'live_session') {
            $this->pdo->prepare(
                'UPDATE session SET chat_active = :active, date_modified = NOW(6) WHERE session_id = :sid AND school_id = :sch'
            )->execute([
                ':active' => $chatActive ? 1 : 0,
                ':sid' => $contextId,
                ':sch' => (int) $threadRow['school_id'],
            ]);
        }

        return [
            'thread' => $this->mapThreadRow($this->fetchThreadById($threadId)),
        ];
    }

    // =========================================================================
    // S4.2 — Clubs (5-Tab) & Events (5-Tab + Itineraries & DMS Galleries) Hubs
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function listClubs(AuthenticatedSession $session): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus clubs');
        if ($role === 'guest') {
            throw new ForbiddenException('forbidden_role', 'Guest accounts cannot browse school clubs');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $stmt = $this->pdo->prepare(
            'SELECT c.club_id, c.school_id, COALESCE(c.title, "") AS title, c.category,
                    COALESCE(c.club_abb, "") AS club_abb, COALESCE(c.description, "") AS description,
                    c.meeting_schedule, c.cover_document_id, COALESCE(c.number_of_members, 0) AS number_of_members,
                    c.created_by_user_prime_id, c.date_created, c.date_modified
             FROM club c
             WHERE c.school_id = :school_id AND (c.is_deleted = 0 OR c.is_deleted IS NULL)
             ORDER BY c.club_id ASC'
        );
        $stmt->execute([':school_id' => $schoolId]);

        $clubs = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $clubs[] = $this->mapClubSummary($row, $primeId);
        }

        return [
            'school_id' => $schoolId,
            'clubs' => $clubs,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getClub(AuthenticatedSession $session, int $clubId): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus clubs');
        if ($role === 'guest') {
            throw new ForbiddenException('forbidden_role', 'Guest accounts cannot view school club rosters');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $row = $this->fetchClubOrFail($clubId, $schoolId);

        $summary = $this->mapClubSummary($row, $primeId);

        // Tab 2: Members
        $memStmt = $this->pdo->prepare(
            'SELECT cm.club_member_id, cm.user_prime_id, COALESCE(cm.is_admin, 0) AS is_admin,
                    cm.user_sub_account_type, cm.date_created,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS full_name,
                    pu.primary_account_type
             FROM club_members cm
             INNER JOIN prime_users pu ON pu.user_prime_id = cm.user_prime_id
             WHERE cm.club_id = :cid AND (cm.is_deleted = 0 OR cm.is_deleted IS NULL)
             ORDER BY COALESCE(cm.is_admin, 0) DESC, cm.club_member_id ASC'
        );
        $memStmt->execute([':cid' => $clubId]);
        $members = [];
        foreach ($memStmt->fetchAll(PDO::FETCH_ASSOC) as $m) {
            $members[] = [
                'club_member_id' => (int) $m['club_member_id'],
                'prime_id' => (int) $m['user_prime_id'],
                'full_name' => trim((string) ($m['full_name'] ?? '')) ?: ('Member #' . (int) $m['user_prime_id']),
                'role' => (string) ($m['user_sub_account_type'] ?: $m['primary_account_type'] ?: 'student'),
                'is_admin' => (int) $m['is_admin'] === 1,
                'joined_at' => $this->formatIsoUtc(is_string($m['date_created'] ?? null) ? $m['date_created'] : null),
            ];
        }

        // Tab 3: Linked Events
        $evStmt = $this->pdo->prepare(
            'SELECT e.event_id, COALESCE(e.event_title, "") AS event_title, e.event_type,
                    e.event_location, e.event_start_date, e.event_end_date, e.event_attendees_count
             FROM club_events ce
             INNER JOIN aya_events e ON e.event_id = ce.event_id
             WHERE ce.club_id = :cid AND e.school_id = :sid AND (e.is_deleted = 0 OR e.is_deleted IS NULL)
             ORDER BY e.event_start_date ASC, e.event_id ASC'
        );
        $evStmt->execute([':cid' => $clubId, ':sid' => $schoolId]);
        $linkedEvents = [];
        foreach ($evStmt->fetchAll(PDO::FETCH_ASSOC) as $ev) {
            $linkedEvents[] = [
                'event_id' => (int) $ev['event_id'],
                'title' => (string) $ev['event_title'],
                'event_type' => is_string($ev['event_type'] ?? null) ? $ev['event_type'] : 'campus',
                'location' => is_string($ev['event_location'] ?? null) ? $ev['event_location'] : null,
                'start_date' => $this->formatIsoUtc(is_string($ev['event_start_date'] ?? null) ? $ev['event_start_date'] : null),
                'end_date' => $this->formatIsoUtc(is_string($ev['event_end_date'] ?? null) ? $ev['event_end_date'] : null),
                'attendees_count' => (int) ($ev['event_attendees_count'] ?? 0),
            ];
        }

        // Tab 4: Gallery Documents (club_images + DMS gallery links)
        $galleryDocs = $this->fetchClubGalleryDocuments($clubId, $schoolId);

        // Tab 5: Thread Summary (context_type = 'club')
        $threadRow = $this->ensureThreadRow(
            schoolId: $schoolId,
            contextType: 'club',
            contextId: $clubId,
            defaultTitle: $summary['title'] . ' Lounge',
            creatorPrimeId: (int) $row['created_by_user_prime_id']
        );
        $threadSummary = $this->mapThreadRow($threadRow);

        $clubDetail = array_merge($summary, [
            'about' => [
                'title' => $summary['title'],
                'category' => $summary['category'],
                'club_abb' => $summary['club_abb'],
                'description' => $summary['description'],
                'meeting_schedule' => $summary['meeting_schedule'],
                'cover_document_id' => $summary['cover_document_id'],
            ],
            'members' => $members,
            'linked_events' => $linkedEvents,
            'gallery_documents' => $galleryDocs,
            'thread_summary' => $threadSummary,
        ]);

        return ['club' => $clubDetail];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createClub(AuthenticatedSession $session, array $body): array
    {
        $role = $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $category = is_string($body['category'] ?? null) && trim($body['category']) !== ''
            ? strtolower(trim($body['category']))
            : 'academic';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';
        $meetingSchedule = is_string($body['meeting_schedule'] ?? null) && trim($body['meeting_schedule']) !== ''
            ? trim($body['meeting_schedule'])
            : null;
        $abb = is_string($body['club_abb'] ?? null) && trim($body['club_abb']) !== ''
            ? strtoupper(substr(trim($body['club_abb']), 0, 16))
            : strtoupper(substr(preg_replace('/[^A-Za-z0-9]/', '', $title) ?: 'CLB', 0, 3));
        $coverDocId = $this->toPositiveInt($body['cover_document_id'] ?? null);

        $errors = [];
        if ($title === '' || strlen($title) > 255) {
            $errors['title'] = 'title must be 1..255 characters';
        }
        if ($description === '') {
            $errors['description'] = 'description is required';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }
        if ($coverDocId !== null) {
            $this->assertDocumentInSchool($coverDocId, $schoolId);
        }

        $galleryDocIds = $this->extractPositiveIntList($body['gallery_document_ids'] ?? null);
        foreach ($galleryDocIds as $docId) {
            $this->assertDocumentInSchool($docId, $schoolId);
        }

        $this->pdo->beginTransaction();
        try {
            $ins = $this->pdo->prepare(
                'INSERT INTO club
                    (school_id, title, category, has_image, image_link, cover_document_id, club_abb,
                     description, meeting_schedule, room, number_of_members, total_messages_count,
                     is_deleted, created_by_user_prime_id, created_by_user_account_id,
                     created_by_user_sub_account_type, date_created, date_modified)
                 VALUES
                    (:sid, :title, :cat, :has_img, :img_link, :cover_doc, :abb,
                     :desc, :sched, :room, 1, 0,
                     0, :pid, :acc_id, :role, NOW(6), NOW(6))'
            );
            $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $ins->bindValue(':title', $title, PDO::PARAM_STR);
            $ins->bindValue(':cat', $category, PDO::PARAM_STR);
            $ins->bindValue(':has_img', $coverDocId !== null ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':img_link', $coverDocId !== null ? "/api/v1/dms/documents/{$coverDocId}/preview" : null, $coverDocId === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $ins->bindValue(':cover_doc', $coverDocId, $coverDocId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':abb', $abb, PDO::PARAM_STR);
            $ins->bindValue(':desc', $description, PDO::PARAM_STR);
            $ins->bindValue(':sched', $meetingSchedule, $meetingSchedule === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $ins->bindValue(':room', 'aya-s' . $schoolId . '-club-' . bin2hex(random_bytes(4)), PDO::PARAM_STR);
            $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $ins->bindValue(':acc_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':role', $role, PDO::PARAM_STR);
            $ins->execute();
            $clubId = (int) $this->pdo->lastInsertId();

            $insMem = $this->pdo->prepare(
                'INSERT INTO club_members
                    (club_pending_member_id, club_id, is_admin, is_mute, last_read_messages_count, is_deleted,
                     user_prime_id, user_account_id, user_sub_account_type, date_created, date_modified)
                 VALUES
                    (NULL, :cid, 1, 0, 0, 0, :pid, :acc_id, :role, NOW(6), NOW(6))'
            );
            $insMem->bindValue(':cid', $clubId, PDO::PARAM_INT);
            $insMem->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $insMem->bindValue(':acc_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insMem->bindValue(':role', $role, PDO::PARAM_STR);
            $insMem->execute();
            $memberId = (int) $this->pdo->lastInsertId();

            $this->pdo->prepare(
                'INSERT INTO club_admins (club_id, is_deleted, club_member_id, date_created, date_modified)
                 VALUES (:cid, 0, :mid, NOW(6), NOW(6))'
            )->execute([':cid' => $clubId, ':mid' => $memberId]);
            $clubAdminId = (int) $this->pdo->lastInsertId();

            foreach ($galleryDocIds as $docId) {
                $this->pdo->prepare(
                    'INSERT INTO club_images (club_id, image_title, image_link, document_id, is_deleted, created_by_club_admin_id, date_created, date_modified)
                     VALUES (:cid, :title, :link, :doc_id, 0, :admin_id, NOW(6), NOW(6))'
                )->execute([
                    ':cid' => $clubId,
                    ':title' => $title . ' Photo',
                    ':link' => "/api/v1/dms/documents/{$docId}/preview",
                    ':doc_id' => $docId,
                    ':admin_id' => $clubAdminId,
                ]);
            }

            $this->ensureThreadRow(
                schoolId: $schoolId,
                contextType: 'club',
                contextId: $clubId,
                defaultTitle: $title . ' Lounge',
                creatorPrimeId: $primeId
            );

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return $this->getClub($session, $clubId);
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateClub(AuthenticatedSession $session, int $clubId, array $body): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $existing = $this->fetchClubOrFail($clubId, $schoolId);

        $title = is_string($body['title'] ?? null) && trim($body['title']) !== ''
            ? trim($body['title'])
            : (string) $existing['title'];
        $category = is_string($body['category'] ?? null) && trim($body['category']) !== ''
            ? strtolower(trim($body['category']))
            : (string) ($existing['category'] ?? 'academic');
        $description = is_string($body['description'] ?? null)
            ? trim($body['description'])
            : (string) ($existing['description'] ?? '');
        $meetingSchedule = array_key_exists('meeting_schedule', $body)
            ? (is_string($body['meeting_schedule']) && trim($body['meeting_schedule']) !== '' ? trim($body['meeting_schedule']) : null)
            : ($existing['meeting_schedule'] ?? null);
        $abb = is_string($body['club_abb'] ?? null) && trim($body['club_abb']) !== ''
            ? strtoupper(substr(trim($body['club_abb']), 0, 16))
            : (string) ($existing['club_abb'] ?? 'CLB');
        $coverDocId = array_key_exists('cover_document_id', $body)
            ? $this->toPositiveInt($body['cover_document_id'])
            : ($existing['cover_document_id'] !== null ? (int) $existing['cover_document_id'] : null);

        if ($coverDocId !== null) {
            $this->assertDocumentInSchool($coverDocId, $schoolId);
        }

        $this->pdo->beginTransaction();
        try {
            $upd = $this->pdo->prepare(
                'UPDATE club
                 SET title = :title,
                     category = :cat,
                     club_abb = :abb,
                     description = :desc,
                     meeting_schedule = :sched,
                     cover_document_id = :cover_doc,
                     has_image = :has_img,
                     image_link = :img_link,
                     date_modified = NOW(6)
                 WHERE club_id = :cid AND school_id = :sid'
            );
            $upd->bindValue(':title', $title, PDO::PARAM_STR);
            $upd->bindValue(':cat', $category, PDO::PARAM_STR);
            $upd->bindValue(':abb', $abb, PDO::PARAM_STR);
            $upd->bindValue(':desc', $description, PDO::PARAM_STR);
            $upd->bindValue(':sched', $meetingSchedule, $meetingSchedule === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $upd->bindValue(':cover_doc', $coverDocId, $coverDocId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $upd->bindValue(':has_img', $coverDocId !== null ? 1 : 0, PDO::PARAM_INT);
            $upd->bindValue(':img_link', $coverDocId !== null ? "/api/v1/dms/documents/{$coverDocId}/preview" : null, $coverDocId === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $upd->bindValue(':cid', $clubId, PDO::PARAM_INT);
            $upd->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $upd->execute();

            if (isset($body['gallery_document_ids']) && is_array($body['gallery_document_ids'])) {
                $docIds = $this->extractPositiveIntList($body['gallery_document_ids']);
                foreach ($docIds as $docId) {
                    $this->assertDocumentInSchool($docId, $schoolId);
                }
                $this->pdo->prepare('UPDATE club_images SET is_deleted = 1, date_modified = NOW(6) WHERE club_id = :cid')->execute([':cid' => $clubId]);
                foreach ($docIds as $docId) {
                    $this->pdo->prepare(
                        'INSERT INTO club_images (club_id, image_title, image_link, document_id, is_deleted, created_by_club_admin_id, date_created, date_modified)
                         VALUES (:cid, :title, :link, :doc_id, 0, NULL, NOW(6), NOW(6))'
                    )->execute([
                        ':cid' => $clubId,
                        ':title' => $title . ' Gallery',
                        ':link' => "/api/v1/dms/documents/{$docId}/preview",
                        ':doc_id' => $docId,
                    ]);
                }
            }

            if (isset($body['linked_event_ids']) && is_array($body['linked_event_ids'])) {
                foreach ($this->extractPositiveIntList($body['linked_event_ids']) as $evId) {
                    $this->fetchEventOrFail($evId, $schoolId);
                    $this->pdo->prepare(
                        'INSERT INTO club_events (club_id, event_id, date_created, date_modified)
                         VALUES (:cid, :eid, NOW(6), NOW(6))
                         ON DUPLICATE KEY UPDATE date_modified = NOW(6)'
                    )->execute([':cid' => $clubId, ':eid' => $evId]);
                }
            }
            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return $this->getClub($session, $clubId);
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteClub(AuthenticatedSession $session, int $clubId): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $this->fetchClubOrFail($clubId, $schoolId);

        $this->pdo->prepare(
            'UPDATE club SET is_deleted = 1, date_modified = NOW(6) WHERE club_id = :cid AND school_id = :sid'
        )->execute([':cid' => $clubId, ':sid' => $schoolId]);

        return ['deleted' => true, 'club_id' => $clubId];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function joinClub(AuthenticatedSession $session, int $clubId, array $body = []): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus clubs');
        if (in_array($role, ['guest', 'ex_student'], true)) {
            throw new ForbiddenException('forbidden_role', 'This account cannot join student campus clubs');
        }
        $schoolId = $session->requireSchoolId();
        $callerPrimeId = $session->requirePrimeId();
        $this->fetchClubOrFail($clubId, $schoolId);

        $targetPrimeId = $this->toPositiveInt($body['prime_id'] ?? null) ?? $callerPrimeId;
        if ($targetPrimeId !== $callerPrimeId) {
            $session->requireTeacherOrAdmin();
        }
        $targetPrime = $this->assertPrimeInSchool($targetPrimeId, $schoolId);
        $targetRole = (string) ($targetPrime['primary_account_type'] ?: 'student');
        $targetAccountId = $this->authService->findRoleEntityId($targetPrimeId, $schoolId, $targetRole);
        $isAdmin = !empty($body['is_admin']) && in_array($role, ['teacher', 'principal', 'school_admin', 'main_admin'], true) ? 1 : 0;

        $ins = $this->pdo->prepare(
            'INSERT INTO club_members
                (club_pending_member_id, club_id, is_admin, is_mute, last_read_messages_count, is_deleted,
                 user_prime_id, user_account_id, user_sub_account_type, date_created, date_modified)
             VALUES
                (NULL, :cid, :is_admin, 0, 0, 0, :pid, :acc_id, :role, NOW(6), NOW(6))
             ON DUPLICATE KEY UPDATE
                is_deleted = 0,
                is_admin = GREATEST(COALESCE(is_admin, 0), VALUES(is_admin)),
                date_modified = NOW(6)'
        );
        $ins->bindValue(':cid', $clubId, PDO::PARAM_INT);
        $ins->bindValue(':is_admin', $isAdmin, PDO::PARAM_INT);
        $ins->bindValue(':pid', $targetPrimeId, PDO::PARAM_INT);
        $ins->bindValue(':acc_id', $targetAccountId, $targetAccountId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':role', $targetRole, PDO::PARAM_STR);
        $ins->execute();

        $count = $this->recomputeClubMemberCount($clubId);

        return [
            'club_id' => $clubId,
            'number_of_members' => $count,
            'member' => [
                'prime_id' => $targetPrimeId,
                'full_name' => $targetPrime['full_name'],
                'role' => $targetRole,
                'is_admin' => $isAdmin === 1,
            ],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function removeClubMember(AuthenticatedSession $session, int $clubId, int $memberPrimeId): array
    {
        $this->assertNotJuniorKids($session, 'campus clubs');
        $schoolId = $session->requireSchoolId();
        $callerPrimeId = $session->requirePrimeId();
        $this->fetchClubOrFail($clubId, $schoolId);

        if ($memberPrimeId !== $callerPrimeId) {
            $session->requireTeacherOrAdmin();
        }

        $this->pdo->prepare(
            'UPDATE club_members SET is_deleted = 1, date_modified = NOW(6) WHERE club_id = :cid AND user_prime_id = :pid'
        )->execute([':cid' => $clubId, ':pid' => $memberPrimeId]);

        $count = $this->recomputeClubMemberCount($clubId);

        return [
            'removed' => true,
            'club_id' => $clubId,
            'prime_id' => $memberPrimeId,
            'number_of_members' => $count,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listEvents(AuthenticatedSession $session, ?int $clubIdFilter): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus events');
        $schoolId = $session->requireSchoolId();

        $sql = 'SELECT DISTINCT e.event_id, e.school_id, COALESCE(e.event_title, "") AS event_title,
                       e.event_type, e.event_location, e.event_short_description, e.event_description,
                       e.event_start_date, e.event_end_date, e.cover_document_id, e.event_abb,
                       COALESCE(e.is_public, 0) AS is_public, e.location_lat, e.location_lan,
                       COALESCE(e.has_entry_fee, 0) AS has_entry_fee, COALESCE(e.entry_fee, 0) AS entry_fee,
                       COALESCE(e.event_attendees_count, 0) AS event_attendees_count,
                       e.created_by_user_prime_id
                FROM aya_events e';
        $params = [':school_id' => $schoolId];
        if ($clubIdFilter !== null) {
            $sql .= ' INNER JOIN club_events ce ON ce.event_id = e.event_id AND ce.club_id = :club_id';
            $params[':club_id'] = $clubIdFilter;
        }
        $sql .= ' WHERE e.school_id = :school_id AND (e.is_deleted = 0 OR e.is_deleted IS NULL)';
        if ($role === 'guest') {
            $sql .= ' AND COALESCE(e.is_public, 0) = 1';
        }
        $sql .= ' ORDER BY e.event_start_date ASC, e.event_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $events = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $events[] = $this->mapEventSummary($row, $session->userId);
        }

        return [
            'school_id' => $schoolId,
            'events' => $events,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getEvent(AuthenticatedSession $session, int $eventId): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus events');
        $schoolId = $session->requireSchoolId();
        $row = $this->fetchEventOrFail($eventId, $schoolId);
        if ($role === 'guest' && (int) ($row['is_public'] ?? 0) !== 1) {
            throw new ForbiddenException('forbidden_role', 'Guest accounts can only view public events');
        }
        $summary = $this->mapEventSummary($row, $session->userId);

        // Tab 2: Attendees (strictly omit minor PII and internal chat summaries for guests)
        $attendees = [];
        if ($role !== 'guest') {
            $attStmt = $this->pdo->prepare(
                'SELECT ea.event_attendee_id, ea.user_id, ea.rsvp_status, COALESCE(ea.is_coordinator, 0) AS is_coordinator,
                        ea.date_modified, epa.user_prime_id, epa.user_sub_account_type,
                        COALESCE(
                            NULLIF(TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)), ""),
                            u.name
                        ) AS full_name
                 FROM event_attendees ea
                 INNER JOIN users u ON u.user_id = ea.user_id
                 LEFT JOIN event_prime_attendees epa ON epa.event_attendee_id = ea.event_attendee_id
                 LEFT JOIN prime_users pu ON pu.user_prime_id = epa.user_prime_id
                 WHERE ea.event_id = :eid AND (ea.is_deleted = 0 OR ea.is_deleted IS NULL)
                 ORDER BY COALESCE(ea.is_coordinator, 0) DESC, ea.event_attendee_id ASC'
            );
            $attStmt->execute([':eid' => $eventId]);
            foreach ($attStmt->fetchAll(PDO::FETCH_ASSOC) as $a) {
                $attendees[] = [
                    'attendee_id' => (int) $a['event_attendee_id'],
                    'user_id' => (int) $a['user_id'],
                    'prime_id' => $a['user_prime_id'] !== null ? (int) $a['user_prime_id'] : null,
                    'full_name' => trim((string) ($a['full_name'] ?? '')) ?: ('User #' . (int) $a['user_id']),
                    'role' => is_string($a['user_sub_account_type'] ?? null) ? $a['user_sub_account_type'] : 'member',
                    'rsvp_status' => (string) ($a['rsvp_status'] ?? 'going'),
                    'is_coordinator' => (int) $a['is_coordinator'] === 1,
                ];
            }
        }

        // Tab 3: Itineraries
        $itStmt = $this->pdo->prepare(
            'SELECT event_itinerary_id, event_id, COALESCE(title, "") AS title,
                    COALESCE(description, "") AS description, location, sort_order,
                    start_time, end_time, COALESCE(has_entry_fee, 0) AS has_entry_fee, COALESCE(entry_fee, 0) AS entry_fee
             FROM event_itineraries
             WHERE event_id = :eid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY sort_order ASC, start_time ASC, event_itinerary_id ASC'
        );
        $itStmt->execute([':eid' => $eventId]);
        $itineraries = [];
        foreach ($itStmt->fetchAll(PDO::FETCH_ASSOC) as $it) {
            $itineraries[] = $this->mapItineraryRow($it);
        }

        // Tab 4: Gallery Documents
        $galleryDocs = $this->fetchEventGalleryDocuments($eventId, $schoolId);

        // Tab 5: Thread Summary (omit internal chat summary for guests)
        $threadSummary = null;
        if ($role !== 'guest') {
            $threadRow = $this->ensureThreadRow(
                schoolId: $schoolId,
                contextType: 'event',
                contextId: $eventId,
                defaultTitle: $summary['title'] . ' Chat',
                creatorPrimeId: (int) $row['created_by_user_prime_id']
            );
            $threadSummary = $this->mapThreadRow($threadRow);
        }

        $detail = array_merge($summary, [
            'about' => [
                'title' => $summary['title'],
                'event_type' => $summary['event_type'],
                'location' => $summary['location'],
                'short_description' => $summary['short_description'],
                'description' => $summary['description'],
                'start_date' => $summary['start_date'],
                'end_date' => $summary['end_date'],
                'is_public' => $summary['is_public'],
                'lat' => $summary['lat'],
                'lng' => $summary['lng'],
                'has_entry_fee' => $summary['has_entry_fee'],
                'entry_fee' => $summary['entry_fee'],
            ],
            'attendees' => $attendees,
            'itineraries' => $itineraries,
            'gallery_documents' => $role === 'guest' ? [] : $galleryDocs,
            'thread_summary' => $threadSummary,
        ]);

        return ['event' => $detail];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createEvent(AuthenticatedSession $session, array $body): array
    {
        $role = $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $title = is_string($body['title'] ?? ($body['event_title'] ?? null))
            ? trim((string) ($body['title'] ?? $body['event_title']))
            : '';
        $eventType = is_string($body['event_type'] ?? null) && trim($body['event_type']) !== ''
            ? trim($body['event_type'])
            : 'campus_event';
        $location = is_string($body['location'] ?? ($body['event_location'] ?? null))
            ? trim((string) ($body['location'] ?? $body['event_location']))
            : 'Main Campus';
        $shortDesc = is_string($body['short_description'] ?? null)
            ? trim($body['short_description'])
            : substr((string) ($body['description'] ?? $title), 0, 250);
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : $shortDesc;
        $startDt = $this->normalizeDateTimeInput($body['start_date'] ?? ($body['start_time'] ?? null)) ?? gmdate('Y-m-d H:i:s.000000', time() + 86400);
        $endDt = $this->normalizeDateTimeInput($body['end_date'] ?? ($body['end_time'] ?? null)) ?? gmdate('Y-m-d H:i:s.000000', time() + 97200);
        $isPublic = !empty($body['is_public']) ? 1 : 0;
        $lat = isset($body['lat']) && is_numeric($body['lat']) ? (float) $body['lat'] : null;
        $lng = isset($body['lng']) && is_numeric($body['lng']) ? (float) $body['lng'] : null;
        $entryFee = isset($body['entry_fee']) && is_numeric($body['entry_fee']) ? max(0.0, (float) $body['entry_fee']) : 0.0;
        $coverDocId = $this->toPositiveInt($body['cover_document_id'] ?? null);
        $clubId = $this->toPositiveInt($body['club_id'] ?? null);

        if ($title === '' || strlen($title) > 150) {
            throw new ValidationException(['title' => 'title must be 1..150 characters']);
        }
        if ($coverDocId !== null) {
            $this->assertDocumentInSchool($coverDocId, $schoolId);
        }
        if ($clubId !== null) {
            $this->fetchClubOrFail($clubId, $schoolId);
        }

        $galleryDocIds = $this->extractPositiveIntList($body['gallery_document_ids'] ?? null);
        foreach ($galleryDocIds as $docId) {
            $this->assertDocumentInSchool($docId, $schoolId);
        }

        $abb = strtoupper(substr(preg_replace('/[^A-Za-z0-9]/', '', $title) ?: 'EVT', 0, 3));

        $this->pdo->beginTransaction();
        try {
            $ins = $this->pdo->prepare(
                'INSERT INTO aya_events
                    (school_id, event_type, event_start_date, event_end_date, event_title, event_location,
                     event_short_description, event_description, event_has_image, event_image_link, cover_document_id,
                     event_abb, is_public, location_lat, location_lan, has_entry_fee, entry_fee,
                     is_expired, is_deleted, is_live, has_itinerary, event_attendees_count,
                     created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                     date_created, date_modified)
                 VALUES
                    (:sid, :etype, :start_dt, :end_dt, :title, :loc,
                     :sdesc, :desc, :has_img, :img_link, :cover_doc,
                     :abb, :is_pub, :lat, :lng, :has_fee, :fee,
                     0, 0, 1, 0, 1,
                     :pid, :acc_id, :role, NOW(6), NOW(6))'
            );
            $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $ins->bindValue(':etype', $eventType, PDO::PARAM_STR);
            $ins->bindValue(':start_dt', $startDt, PDO::PARAM_STR);
            $ins->bindValue(':end_dt', $endDt, PDO::PARAM_STR);
            $ins->bindValue(':title', $title, PDO::PARAM_STR);
            $ins->bindValue(':loc', substr($location, 0, 150), PDO::PARAM_STR);
            $ins->bindValue(':sdesc', substr($shortDesc, 0, 250), PDO::PARAM_STR);
            $ins->bindValue(':desc', $description, PDO::PARAM_STR);
            $ins->bindValue(':has_img', $coverDocId !== null ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':img_link', $coverDocId !== null ? "/api/v1/dms/documents/{$coverDocId}/preview" : null, $coverDocId === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $ins->bindValue(':cover_doc', $coverDocId, $coverDocId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':abb', $abb, PDO::PARAM_STR);
            $ins->bindValue(':is_pub', $isPublic, PDO::PARAM_INT);
            $ins->bindValue(':lat', $lat, $lat === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $ins->bindValue(':lng', $lng, $lng === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $ins->bindValue(':has_fee', $entryFee > 0 ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':fee', $entryFee, PDO::PARAM_STR);
            $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $ins->bindValue(':acc_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':role', $role, PDO::PARAM_STR);
            $ins->execute();
            $eventId = (int) $this->pdo->lastInsertId();

            // Creator auto-attends as coordinator
            $this->pdo->prepare(
                'INSERT INTO event_attendees (event_id, user_id, rsvp_status, is_prime, is_deleted, is_coordinator, date_created, date_modified)
                 VALUES (:eid, :uid, "going", 1, 0, 1, NOW(6), NOW(6))'
            )->execute([':eid' => $eventId, ':uid' => $session->userId]);
            $attendeeId = (int) $this->pdo->lastInsertId();

            $this->pdo->prepare(
                'INSERT INTO event_prime_attendees (event_id, event_attendee_id, user_prime_id, user_account_id, user_sub_account_type, date_created, date_modified)
                 VALUES (:eid, :aid, :pid, :acc_id, :role, NOW(6), NOW(6))'
            )->execute([
                ':eid' => $eventId,
                ':aid' => $attendeeId,
                ':pid' => $primeId,
                ':acc_id' => $actorEntityId,
                ':role' => $role,
            ]);

            if ($clubId !== null) {
                $this->pdo->prepare(
                    'INSERT INTO club_events (club_id, event_id, date_created, date_modified) VALUES (:cid, :eid, NOW(6), NOW(6))'
                )->execute([':cid' => $clubId, ':eid' => $eventId]);
            }

            foreach ($galleryDocIds as $docId) {
                $this->pdo->prepare(
                    'INSERT INTO event_images
                        (event_id, image_title, image_link, document_id, is_deleted, created_by_user_prime_id,
                         created_by_user_account_id, created_by_user_sub_account_type, date_created, date_modified)
                     VALUES (:eid, :title, :link, :doc_id, 0, :pid, :acc_id, :role, NOW(6), NOW(6))'
                )->execute([
                    ':eid' => $eventId,
                    ':title' => $title . ' Photo',
                    ':link' => "/api/v1/dms/documents/{$docId}/preview",
                    ':doc_id' => $docId,
                    ':pid' => $primeId,
                    ':acc_id' => $actorEntityId,
                    ':role' => $role,
                ]);
            }

            $this->ensureThreadRow(
                schoolId: $schoolId,
                contextType: 'event',
                contextId: $eventId,
                defaultTitle: $title . ' Chat',
                creatorPrimeId: $primeId
            );

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        if (isset($body['itineraries']) && is_array($body['itineraries'])) {
            foreach ($body['itineraries'] as $idx => $slot) {
                if (is_array($slot)) {
                    $slot['sort_order'] ??= ($idx + 1);
                    $this->createEventItinerary($session, $eventId, $slot);
                }
            }
        }

        return $this->getEvent($session, $eventId);
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateEvent(AuthenticatedSession $session, int $eventId, array $body): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $existing = $this->fetchEventOrFail($eventId, $schoolId);

        $title = is_string($body['title'] ?? ($body['event_title'] ?? null)) && trim((string) ($body['title'] ?? $body['event_title'])) !== ''
            ? trim((string) ($body['title'] ?? $body['event_title']))
            : (string) $existing['event_title'];
        $location = is_string($body['location'] ?? ($body['event_location'] ?? null))
            ? trim((string) ($body['location'] ?? $body['event_location']))
            : (string) ($existing['event_location'] ?? '');
        $description = is_string($body['description'] ?? null)
            ? trim($body['description'])
            : (string) ($existing['event_description'] ?? '');
        $startDt = array_key_exists('start_date', $body)
            ? ($this->normalizeDateTimeInput($body['start_date']) ?? (string) $existing['event_start_date'])
            : (string) $existing['event_start_date'];
        $endDt = array_key_exists('end_date', $body)
            ? ($this->normalizeDateTimeInput($body['end_date']) ?? (string) $existing['event_end_date'])
            : (string) $existing['event_end_date'];

        $this->pdo->prepare(
            'UPDATE aya_events
             SET event_title = :title,
                 event_location = :loc,
                 event_description = :desc,
                 event_start_date = :start_dt,
                 event_end_date = :end_dt,
                 date_modified = NOW(6)
             WHERE event_id = :eid AND school_id = :sid'
        )->execute([
            ':title' => substr($title, 0, 150),
            ':loc' => substr($location, 0, 150),
            ':desc' => $description,
            ':start_dt' => $startDt,
            ':end_dt' => $endDt,
            ':eid' => $eventId,
            ':sid' => $schoolId,
        ]);

        return $this->getEvent($session, $eventId);
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteEvent(AuthenticatedSession $session, int $eventId): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $this->fetchEventOrFail($eventId, $schoolId);

        $this->pdo->prepare(
            'UPDATE aya_events SET is_deleted = 1, date_modified = NOW(6) WHERE event_id = :eid AND school_id = :sid'
        )->execute([':eid' => $eventId, ':sid' => $schoolId]);

        return ['deleted' => true, 'event_id' => $eventId];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function rsvpEvent(AuthenticatedSession $session, int $eventId, array $body): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus events');
        if ($role === 'guest') {
            throw new ForbiddenException('forbidden_role', 'Guest accounts cannot RSVP to internal school events');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);
        $this->fetchEventOrFail($eventId, $schoolId);

        $status = is_string($body['status'] ?? null) ? strtolower(trim($body['status'])) : '';
        if (!in_array($status, ['going', 'interested', 'declined'], true)) {
            throw new ValidationException(['status' => 'status must be going, interested, or declined']);
        }

        $this->pdo->prepare(
            'INSERT INTO event_attendees (event_id, user_id, rsvp_status, is_prime, is_deleted, is_coordinator, date_created, date_modified)
             VALUES (:eid, :uid, :status, 1, 0, 0, NOW(6), NOW(6))
             ON DUPLICATE KEY UPDATE
                rsvp_status = VALUES(rsvp_status),
                is_deleted = 0,
                date_modified = NOW(6)'
        )->execute([
            ':eid' => $eventId,
            ':uid' => $session->userId,
            ':status' => $status,
        ]);

        $findStmt = $this->pdo->prepare('SELECT event_attendee_id FROM event_attendees WHERE event_id = :eid AND user_id = :uid LIMIT 1');
        $findStmt->execute([':eid' => $eventId, ':uid' => $session->userId]);
        $attendeeId = (int) $findStmt->fetchColumn();

        $chkPrime = $this->pdo->prepare('SELECT event_prime_attendee_id FROM event_prime_attendees WHERE event_attendee_id = :aid LIMIT 1');
        $chkPrime->execute([':aid' => $attendeeId]);
        if ($chkPrime->fetchColumn() === false) {
            $this->pdo->prepare(
                'INSERT INTO event_prime_attendees (event_id, event_attendee_id, user_prime_id, user_account_id, user_sub_account_type, date_created, date_modified)
                 VALUES (:eid, :aid, :pid, :acc_id, :role, NOW(6), NOW(6))'
            )->execute([
                ':eid' => $eventId,
                ':aid' => $attendeeId,
                ':pid' => $primeId,
                ':acc_id' => $actorEntityId,
                ':role' => $role,
            ]);
        }

        $cntStmt = $this->pdo->prepare(
            'SELECT COUNT(*) FROM event_attendees WHERE event_id = :eid AND rsvp_status = "going" AND (is_deleted = 0 OR is_deleted IS NULL)'
        );
        $cntStmt->execute([':eid' => $eventId]);
        $goingCount = (int) $cntStmt->fetchColumn();

        $this->pdo->prepare('UPDATE aya_events SET event_attendees_count = :cnt, date_modified = NOW(6) WHERE event_id = :eid')
            ->execute([':cnt' => $goingCount, ':eid' => $eventId]);

        return [
            'event_id' => $eventId,
            'rsvp_status' => $status,
            'attendees_count' => $goingCount,
            'attendee' => [
                'attendee_id' => $attendeeId,
                'prime_id' => $primeId,
                'rsvp_status' => $status,
            ],
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createEventItinerary(AuthenticatedSession $session, int $eventId, array $body): array
    {
        $role = $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);
        $event = $this->fetchEventOrFail($eventId, $schoolId);

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';
        $location = is_string($body['location'] ?? null) && trim($body['location']) !== '' ? trim($body['location']) : null;
        $sortOrder = $this->toPositiveInt($body['sort_order'] ?? null) ?? 1;
        $startTime = $this->normalizeDateTimeInput($body['start_time'] ?? null) ?? (string) ($event['event_start_date'] ?? gmdate('Y-m-d H:i:s.000000'));
        $endTime = $this->normalizeDateTimeInput($body['end_time'] ?? null) ?? (string) ($event['event_end_date'] ?? gmdate('Y-m-d H:i:s.000000', time() + 3600));
        $entryFee = isset($body['entry_fee']) && is_numeric($body['entry_fee']) ? max(0.0, (float) $body['entry_fee']) : 0.0;

        if ($title === '' || strlen($title) > 150) {
            throw new ValidationException(['title' => 'title must be 1..150 characters']);
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO event_itineraries
                (event_id, title, description, location, sort_order, start_time, end_time,
                 is_deleted, has_entry_fee, entry_fee, created_by_user_prime_id,
                 created_by_user_account_id, created_by_user_sub_account_type, date_created, date_modified)
             VALUES
                (:eid, :title, :desc, :loc, :sort_ord, :st, :et,
                 0, :has_fee, :fee, :pid, :acc_id, :role, NOW(6), NOW(6))'
        );
        $ins->bindValue(':eid', $eventId, PDO::PARAM_INT);
        $ins->bindValue(':title', $title, PDO::PARAM_STR);
        $ins->bindValue(':desc', substr($description, 0, 500), PDO::PARAM_STR);
        $ins->bindValue(':loc', $location !== null ? substr($location, 0, 150) : null, $location === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':sort_ord', $sortOrder, PDO::PARAM_INT);
        $ins->bindValue(':st', $startTime, PDO::PARAM_STR);
        $ins->bindValue(':et', $endTime, PDO::PARAM_STR);
        $ins->bindValue(':has_fee', $entryFee > 0 ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':fee', $entryFee, PDO::PARAM_STR);
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':acc_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':role', $role, PDO::PARAM_STR);
        $ins->execute();
        $itineraryId = (int) $this->pdo->lastInsertId();

        $this->pdo->prepare('UPDATE aya_events SET has_itinerary = 1, date_modified = NOW(6) WHERE event_id = :eid')
            ->execute([':eid' => $eventId]);

        return ['itinerary' => $this->fetchItineraryOrFail($eventId, $itineraryId)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateEventItinerary(AuthenticatedSession $session, int $eventId, int $itineraryId, array $body): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $this->fetchEventOrFail($eventId, $schoolId);
        $existing = $this->fetchItineraryOrFail($eventId, $itineraryId);

        $title = is_string($body['title'] ?? null) && trim($body['title']) !== ''
            ? trim($body['title'])
            : (string) $existing['title'];
        $description = is_string($body['description'] ?? null)
            ? trim($body['description'])
            : (string) $existing['description'];
        $location = array_key_exists('location', $body)
            ? (is_string($body['location']) && trim($body['location']) !== '' ? trim($body['location']) : null)
            : $existing['location'];
        $sortOrder = $this->toPositiveInt($body['sort_order'] ?? null) ?? (int) $existing['sort_order'];

        $this->pdo->prepare(
            'UPDATE event_itineraries
             SET title = :title, description = :desc, location = :loc, sort_order = :sort_ord, date_modified = NOW(6)
             WHERE event_itinerary_id = :iid AND event_id = :eid'
        )->execute([
            ':title' => substr($title, 0, 150),
            ':desc' => substr($description, 0, 500),
            ':loc' => $location !== null ? substr((string) $location, 0, 150) : null,
            ':sort_ord' => $sortOrder,
            ':iid' => $itineraryId,
            ':eid' => $eventId,
        ]);

        return ['itinerary' => $this->fetchItineraryOrFail($eventId, $itineraryId)];
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteEventItinerary(AuthenticatedSession $session, int $eventId, int $itineraryId): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $this->fetchEventOrFail($eventId, $schoolId);
        $this->fetchItineraryOrFail($eventId, $itineraryId);

        $this->pdo->prepare(
            'UPDATE event_itineraries SET is_deleted = 1, date_modified = NOW(6) WHERE event_itinerary_id = :iid AND event_id = :eid'
        )->execute([':iid' => $itineraryId, ':eid' => $eventId]);

        return ['deleted' => true, 'itinerary_id' => $itineraryId];
    }

    // =========================================================================
    // S4.3 — Discussion Forum Polls (`ReviewDiscuss`) & Flip-News Newspaper
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function listDiscussions(
        AuthenticatedSession $session,
        ?string $category,
        bool $favoritesOnly,
        bool $flaggedOnly
    ): array {
        $role = $this->assertNotJuniorKids($session, 'campus discussions');
        if ($role === 'guest') {
            throw new ForbiddenException('forbidden_role', 'Guest accounts cannot access campus discussions');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $isModerator = in_array($role, ['teacher', 'principal', 'school_admin', 'main_admin'], true);

        if ($flaggedOnly && !$isModerator) {
            throw new ForbiddenException('forbidden_role', 'ReviewDiscuss flagged queue requires teacher, principal, or school_admin role');
        }

        $sql = 'SELECT d.*
                FROM discuss d
                WHERE d.school_id = :school_id
                  AND (d.is_deleted = 0 OR d.is_deleted IS NULL)';
        $params = [':school_id' => $schoolId];

        if ($category !== null) {
            $sql .= ' AND LOWER(d.category) = LOWER(:cat)';
            $params[':cat'] = $category;
        }
        if ($flaggedOnly) {
            $sql .= ' AND (d.is_flagged = 1 OR d.moderation_status = "flagged_pending")';
        } else {
            $sql .= ' AND d.moderation_status <> "hidden_removed"';
        }
        $sql .= ' ORDER BY d.discuss_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $discussions = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $mapped = $this->mapDiscussionRow($row, $session->userId, $primeId);
            if ($favoritesOnly && !$mapped['is_favorite']) {
                continue;
            }
            $discussions[] = $mapped;
        }

        return [
            'school_id' => $schoolId,
            'discussions' => $discussions,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getDiscussion(AuthenticatedSession $session, int $discussId): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus discussions');
        if ($role === 'guest') {
            throw new ForbiddenException('forbidden_role', 'Guest accounts cannot access campus discussions');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $row = $this->fetchDiscussOrFail($discussId, $schoolId);
        if ((string) ($row['moderation_status'] ?? 'active') === 'hidden_removed'
            && !in_array($session->requireRole(), ['teacher', 'principal', 'school_admin', 'main_admin'], true)
        ) {
            throw new NotFoundException('Discussion topic not found');
        }

        return ['discuss' => $this->mapDiscussionRow($row, $session->userId, $primeId)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createDiscussion(AuthenticatedSession $session, array $body): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus discussions');
        if (in_array($role, ['guest', 'ex_student'], true)) {
            throw new ForbiddenException('forbidden_role', 'This account cannot create campus discussions');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $message = is_string($body['message'] ?? ($body['body'] ?? null))
            ? trim((string) ($body['message'] ?? $body['body']))
            : '';
        $category = is_string($body['category'] ?? null) && trim($body['category']) !== ''
            ? strtolower(trim($body['category']))
            : 'general';

        $optionLabels = [];
        if (isset($body['options']) && is_array($body['options'])) {
            foreach ($body['options'] as $idx => $opt) {
                $lbl = is_string($opt)
                    ? trim($opt)
                    : (is_array($opt) && is_string($opt['label'] ?? ($opt['title'] ?? null))
                        ? trim((string) ($opt['label'] ?? $opt['title']))
                        : '');
                if ($lbl !== '') {
                    if (strlen($lbl) > 100) {
                        throw new ValidationException(["options.{$idx}" => 'Poll option label must be at most 100 characters']);
                    }
                    $optionLabels[] = $lbl;
                }
            }
        }

        $errors = [];
        if ($title === '' && $message === '') {
            $errors['title'] = 'title or message is required';
        }
        if (strlen($title) > 255) {
            $errors['title'] = 'title must be at most 255 characters';
        }
        if ($optionLabels !== [] && count($optionLabels) < 2) {
            $errors['options'] = 'Polls require at least 2 options';
        }
        if (count($optionLabels) > 10) {
            $errors['options'] = 'Polls support at most 10 options';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        if ($title === '') {
            $title = mb_substr($message, 0, 120);
        }
        if ($message === '') {
            $message = $title;
        }
        $hasPoll = $optionLabels !== [] ? 1 : 0;

        $this->pdo->beginTransaction();
        try {
            $ins = $this->pdo->prepare(
                'INSERT INTO discuss
                    (school_id, discuss_type, title, category, has_message, message, has_poll, number_of_options,
                     answer_room, is_deleted, is_flagged, flag_reviewed, flag_count, moderation_status,
                     like_count, fav_count, messages_count, total_vote_count, created_by_discuss_user_id,
                     created_by_prime_id, date_created, date_modified)
                 VALUES
                    (:sid, :dtype, :title, :cat, 1, :msg, :has_poll, :num_opts,
                     :room, 0, 0, 0, 0, "active",
                     0, 0, 0, 0, NULL, :pid, NOW(6), NOW(6))'
            );
            $ins->execute([
                ':sid' => $schoolId,
                ':dtype' => $hasPoll === 1 ? 'poll' : 'topic',
                ':title' => $title,
                ':cat' => $category,
                ':msg' => $message,
                ':has_poll' => $hasPoll,
                ':num_opts' => count($optionLabels),
                ':room' => 'aya-s' . $schoolId . '-discuss-' . bin2hex(random_bytes(4)),
                ':pid' => $primeId,
            ]);
            $discussId = (int) $this->pdo->lastInsertId();

            $this->pdo->prepare(
                'INSERT INTO discuss_users
                    (discuss_id, user_id, has_liked, is_prime, has_flagged, has_answered_poll, is_mute, is_creator, date_created, date_modified)
                 VALUES (:did, :uid, 0, 1, 0, 0, 0, 1, NOW(6), NOW(6))'
            )->execute([':did' => $discussId, ':uid' => $session->userId]);
            $discussUserId = (int) $this->pdo->lastInsertId();

            $this->pdo->prepare('UPDATE discuss SET created_by_discuss_user_id = :duid WHERE discuss_id = :did')
                ->execute([':duid' => $discussUserId, ':did' => $discussId]);

            $insPrime = $this->pdo->prepare(
                'INSERT INTO discuss_user_prime
                    (discuss_user_id, discuss_id, user_prime_id, user_account_id, user_sub_account_type, is_creator, is_fav, date_created)
                 VALUES (:duid, :did, :pid, :acc_id, :role, 1, 0, NOW(6))'
            );
            $insPrime->bindValue(':duid', $discussUserId, PDO::PARAM_INT);
            $insPrime->bindValue(':did', $discussId, PDO::PARAM_INT);
            $insPrime->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $insPrime->bindValue(':acc_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insPrime->bindValue(':role', $role, PDO::PARAM_STR);
            $insPrime->execute();

            $insOpt = $this->pdo->prepare(
                'INSERT INTO discuss_polls (discuss_id, title, vote_count, date_created, date_modified)
                 VALUES (:did, :title, 0, NOW(6), NOW(6))'
            );
            foreach ($optionLabels as $optLabel) {
                $insOpt->execute([':did' => $discussId, ':title' => $optLabel]);
            }

            $this->ensureThreadRow(
                schoolId: $schoolId,
                contextType: 'discuss',
                contextId: $discussId,
                defaultTitle: $title,
                creatorPrimeId: $primeId
            );

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        $row = $this->fetchDiscussOrFail($discussId, $schoolId);
        return ['discuss' => $this->mapDiscussionRow($row, $session->userId, $primeId)];
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteDiscussion(AuthenticatedSession $session, int $discussId): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus discussions');
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $row = $this->fetchDiscussOrFail($discussId, $schoolId);

        $isOwner = (int) ($row['created_by_prime_id'] ?? 0) === $primeId;
        $isMod = in_array($role, ['teacher', 'principal', 'school_admin', 'main_admin'], true);
        if (!$isOwner && !$isMod) {
            throw new ForbiddenException('forbidden_role', 'Only the author or a moderator may delete a discussion');
        }

        $this->pdo->prepare('UPDATE discuss SET is_deleted = 1, date_modified = NOW(6) WHERE discuss_id = :did AND school_id = :sid')
            ->execute([':did' => $discussId, ':sid' => $schoolId]);

        return ['deleted' => true, 'discuss_id' => $discussId];
    }

    /**
     * Idempotent poll vote / re-vote recomputing per-option and total votes.
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function voteDiscussionPoll(AuthenticatedSession $session, int $discussId, array $body): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus polls');
        if (in_array($role, ['guest', 'ex_student'], true)) {
            throw new ForbiddenException('forbidden_role', 'This account cannot vote in school polls');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $row = $this->fetchDiscussOrFail($discussId, $schoolId);

        if ((int) ($row['has_poll'] ?? 0) !== 1) {
            throw new ValidationException(['discuss_id' => 'This discussion topic does not have a poll']);
        }
        $optionId = $this->toPositiveInt($body['option_id'] ?? null);
        if ($optionId === null) {
            throw new ValidationException(['option_id' => 'option_id must be a positive integer']);
        }

        $optChk = $this->pdo->prepare('SELECT discuss_poll_id FROM discuss_polls WHERE discuss_poll_id = :oid AND discuss_id = :did LIMIT 1');
        $optChk->execute([':oid' => $optionId, ':did' => $discussId]);
        if ($optChk->fetchColumn() === false) {
            throw new ValidationException(['option_id' => 'option_id does not belong to this discussion poll']);
        }

        $this->pdo->beginTransaction();
        try {
            $duId = $this->ensureDiscussUser($discussId, $session->userId, $primeId, $schoolId, $role);

            // Delete any prior vote by this user on any option of this discuss_id (enables clean idempotent re-vote)
            $this->pdo->prepare(
                'DELETE duv FROM discuss_user_votes duv
                 INNER JOIN discuss_polls dp ON dp.discuss_poll_id = duv.discuss_poll_id
                 WHERE duv.discuss_user_id = :duid AND dp.discuss_id = :did'
            )->execute([':duid' => $duId, ':did' => $discussId]);

            $this->pdo->prepare(
                'INSERT INTO discuss_user_votes (discuss_user_id, discuss_poll_id, date_created)
                 VALUES (:duid, :oid, NOW(6))'
            )->execute([':duid' => $duId, ':oid' => $optionId]);

            $this->pdo->prepare(
                'UPDATE discuss_users SET has_answered_poll = 1, date_modified = NOW(6) WHERE discuss_user_id = :duid'
            )->execute([':duid' => $duId]);

            // Recompute every option's vote_count and total_vote_count atomically
            $this->pdo->prepare(
                'UPDATE discuss_polls dp
                 SET dp.vote_count = (
                     SELECT COUNT(*) FROM discuss_user_votes duv WHERE duv.discuss_poll_id = dp.discuss_poll_id
                 ),
                 dp.date_modified = NOW(6)
                 WHERE dp.discuss_id = :did'
            )->execute([':did' => $discussId]);

            $totStmt = $this->pdo->prepare('SELECT COALESCE(SUM(vote_count), 0) FROM discuss_polls WHERE discuss_id = :did');
            $totStmt->execute([':did' => $discussId]);
            $totalVotes = (int) $totStmt->fetchColumn();

            $this->pdo->prepare('UPDATE discuss SET total_vote_count = :tot, date_modified = NOW(6) WHERE discuss_id = :did')
                ->execute([':tot' => $totalVotes, ':did' => $discussId]);

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        $updated = $this->fetchDiscussOrFail($discussId, $schoolId);
        return [
            'my_vote_option_id' => $optionId,
            'discuss' => $this->mapDiscussionRow($updated, $session->userId, $primeId),
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function toggleDiscussionFavorite(AuthenticatedSession $session, int $discussId, array $body = []): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus discussions');
        if ($role === 'guest') {
            throw new ForbiddenException('forbidden_role', 'Guest accounts cannot bookmark campus discussions');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $this->fetchDiscussOrFail($discussId, $schoolId);

        $duId = $this->ensureDiscussUser($discussId, $session->userId, $primeId, $schoolId, $role);

        $curStmt = $this->pdo->prepare(
            'SELECT COALESCE(is_fav, 0) FROM discuss_user_prime WHERE discuss_id = :did AND user_prime_id = :pid LIMIT 1'
        );
        $curStmt->execute([':did' => $discussId, ':pid' => $primeId]);
        $current = (int) $curStmt->fetchColumn() === 1;

        $targetFav = isset($body['favorite']) && is_bool($body['favorite']) ? $body['favorite'] : !$current;

        $this->pdo->prepare(
            'UPDATE discuss_user_prime SET is_fav = :fav WHERE discuss_id = :did AND user_prime_id = :pid AND discuss_user_id = :duid'
        )->execute([
            ':fav' => $targetFav ? 1 : 0,
            ':did' => $discussId,
            ':pid' => $primeId,
            ':duid' => $duId,
        ]);

        $cntStmt = $this->pdo->prepare('SELECT COUNT(*) FROM discuss_user_prime WHERE discuss_id = :did AND is_fav = 1');
        $cntStmt->execute([':did' => $discussId]);
        $favCount = (int) $cntStmt->fetchColumn();

        $this->pdo->prepare('UPDATE discuss SET fav_count = :cnt, date_modified = NOW(6) WHERE discuss_id = :did')
            ->execute([':cnt' => $favCount, ':did' => $discussId]);

        return [
            'discuss_id' => $discussId,
            'is_favorite' => $targetFav,
            'fav_count' => $favCount,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function flagDiscussion(AuthenticatedSession $session, int $discussId, array $body): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus discussions');
        if (in_array($role, ['guest', 'ex_student'], true)) {
            throw new ForbiddenException('forbidden_role', 'This account cannot flag campus discussions');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $this->fetchDiscussOrFail($discussId, $schoolId);

        $reason = is_string($body['reason'] ?? null) ? trim($body['reason']) : '';
        if ($reason === '' || strlen($reason) > 500) {
            throw new ValidationException(['reason' => 'reason must be 1..500 characters']);
        }

        $duId = $this->ensureDiscussUser($discussId, $session->userId, $primeId, $schoolId, $role);

        $this->pdo->prepare(
            'UPDATE discuss_users SET has_flagged = 1, flag_reason = :reason, date_modified = NOW(6) WHERE discuss_user_id = :duid'
        )->execute([':reason' => $reason, ':duid' => $duId]);

        $cntStmt = $this->pdo->prepare('SELECT COUNT(*) FROM discuss_users WHERE discuss_id = :did AND has_flagged = 1');
        $cntStmt->execute([':did' => $discussId]);
        $flagCount = max(1, (int) $cntStmt->fetchColumn());

        $this->pdo->prepare(
            'UPDATE discuss
             SET is_flagged = 1,
                 flag_reviewed = 0,
                 flag_count = :cnt,
                 flag_reason = :reason,
                 flagged_by_prime_id = :pid,
                 moderation_status = "flagged_pending",
                 date_modified = NOW(6)
             WHERE discuss_id = :did'
        )->execute([
            ':cnt' => $flagCount,
            ':reason' => $reason,
            ':pid' => $primeId,
            ':did' => $discussId,
        ]);

        $updated = $this->fetchDiscussOrFail($discussId, $schoolId);
        return ['discuss' => $this->mapDiscussionRow($updated, $session->userId, $primeId)];
    }

    /**
     * Teacher / Principal / Admin `ReviewDiscuss` moderation decision.
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function moderateDiscussion(AuthenticatedSession $session, int $discussId, array $body): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $this->fetchDiscussOrFail($discussId, $schoolId);

        $action = is_string($body['action'] ?? null) ? strtolower(trim($body['action'])) : '';
        $note = is_string($body['note'] ?? null) && trim($body['note']) !== '' ? trim($body['note']) : null;

        if (!in_array($action, ['approve_keep', 'hide_remove'], true)) {
            throw new ValidationException(['action' => 'action must be approve_keep or hide_remove']);
        }

        if ($action === 'approve_keep') {
            $this->pdo->prepare(
                'UPDATE discuss
                 SET is_flagged = 0,
                     flag_reviewed = 1,
                     moderation_status = "approved_kept",
                     moderated_by_prime_id = :pid,
                     moderation_note = :note,
                     moderated_at = NOW(6),
                     date_modified = NOW(6)
                 WHERE discuss_id = :did'
            )->execute([':pid' => $primeId, ':note' => $note, ':did' => $discussId]);
        } else {
            $this->pdo->prepare(
                'UPDATE discuss
                 SET is_flagged = 1,
                     flag_reviewed = 1,
                     moderation_status = "hidden_removed",
                     moderated_by_prime_id = :pid,
                     moderation_note = :note,
                     moderated_at = NOW(6),
                     date_modified = NOW(6)
                 WHERE discuss_id = :did'
            )->execute([':pid' => $primeId, ':note' => $note, ':did' => $discussId]);
        }

        $updated = $this->fetchDiscussOrFail($discussId, $schoolId);
        return ['discuss' => $this->mapDiscussionRow($updated, $session->userId, $primeId)];
    }

    /**
     * @return array<string, mixed>
     */
    public function listNews(AuthenticatedSession $session, ?string $edition, ?string $status): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus news');
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $isEditor = in_array($role, ['teacher', 'principal', 'school_admin', 'main_admin'], true);

        if ($edition !== null && !in_array($edition, ['campus_buzz', 'school_news'], true)) {
            throw new ValidationException(['edition' => 'edition must be campus_buzz or school_news']);
        }
        if ($status !== null && !in_array($status, ['draft', 'pending_review', 'published', 'rejected'], true)) {
            throw new ValidationException(['status' => 'status must be draft, pending_review, published, or rejected']);
        }

        $sql = 'SELECT n.*
                FROM news n
                WHERE n.school_id = :school_id
                  AND (n.is_deleted = 0 OR n.is_deleted IS NULL)';
        $params = [':school_id' => $schoolId];

        if ($edition !== null) {
            $sql .= ' AND n.edition = :edition';
            $params[':edition'] = $edition;
        }

        if ($isEditor) {
            if ($status !== null) {
                $sql .= ' AND n.status = :status';
                $params[':status'] = $status;
            }
        } else {
            if ($status === 'pending_review' || $status === 'rejected' || $status === 'draft') {
                $sql .= ' AND n.status = :status AND n.author_prime_id = :own_pid';
                $params[':status'] = $status;
                $params[':own_pid'] = $primeId;
            } else {
                $sql .= ' AND (n.status = "published" OR n.author_prime_id = :own_pid)';
                $params[':own_pid'] = $primeId;
            }
        }

        $sql .= ' ORDER BY n.news_id DESC';
        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $articles = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $articles[] = $this->mapNewsRow($row, $session->userId, $primeId);
        }

        return [
            'school_id' => $schoolId,
            'articles' => $articles,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getNewsArticle(AuthenticatedSession $session, int $newsId): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus news');
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $row = $this->fetchNewsOrFail($newsId, $schoolId);

        $isEditor = in_array($role, ['teacher', 'principal', 'school_admin', 'main_admin'], true);
        if ((string) $row['status'] !== 'published' && !$isEditor && (int) ($row['author_prime_id'] ?? 0) !== $primeId) {
            throw new ForbiddenException('forbidden_role', 'Unpublished articles are only visible to their author and faculty editors');
        }

        return ['article' => $this->mapNewsRow($row, $session->userId, $primeId)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createNews(AuthenticatedSession $session, array $body): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus news');
        if ($role === 'guest') {
            throw new ForbiddenException('forbidden_role', 'Guest accounts cannot author school news articles');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $isEditor = in_array($role, ['teacher', 'principal', 'school_admin', 'main_admin'], true);

        $headline = is_string($body['headline'] ?? ($body['article_headline'] ?? ($body['title'] ?? null)))
            ? trim((string) ($body['headline'] ?? $body['article_headline'] ?? $body['title']))
            : '';
        $summary = is_string($body['summary'] ?? null) && trim($body['summary']) !== '' ? trim($body['summary']) : null;
        $edition = is_string($body['edition'] ?? null) && trim($body['edition']) !== ''
            ? strtolower(trim($body['edition']))
            : 'campus_buzz';
        $coverDocId = $this->toPositiveInt($body['cover_document_id'] ?? null);

        // Student/non-editor authoring strictly defaults/forces pending_review!
        $requestedStatus = is_string($body['status'] ?? null) ? strtolower(trim($body['status'])) : null;
        if (!$isEditor) {
            $status = 'pending_review';
        } else {
            $status = in_array($requestedStatus, ['draft', 'pending_review', 'published'], true)
                ? (string) $requestedStatus
                : 'published';
        }

        $pages = $this->normalizeNewsPagesInput($body, $headline, $schoolId);

        $errors = [];
        if ($headline === '' || strlen($headline) > 255) {
            $errors['headline'] = 'headline must be 1..255 characters';
        }
        if (!in_array($edition, ['campus_buzz', 'school_news'], true)) {
            $errors['edition'] = 'edition must be campus_buzz or school_news';
        }
        if ($pages === []) {
            $errors['pages'] = 'At least one flip-reader page (or body) is required';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }
        if ($coverDocId !== null) {
            $this->assertDocumentInSchool($coverDocId, $schoolId);
        }

        $studentId = null;
        $classId = null;
        $divId = null;
        if (in_array($role, ['student', 'junior_kids'], true)) {
            $studentId = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($studentId !== null) {
                $stuInfo = $this->authService->assertStudentInSchool($studentId, $schoolId);
                $classId = $stuInfo['school_class_id'];
                $divId = $stuInfo['school_div_id'];
            }
        }

        $this->pdo->beginTransaction();
        try {
            $ins = $this->pdo->prepare(
                'INSERT INTO news
                    (student_id, school_class_id, school_div_id, school_id, edition, status,
                     is_deleted, is_published, room, article_headline, summary,
                     article_headline_image_link, cover_document_id, author_prime_id, author_role,
                     is_reviewed, is_submitted, date_created, date_modified)
                 VALUES
                    (:stu_id, :cls_id, :div_id, :sid, :edition, :status,
                     0, :is_pub, :room, :headline, :summary,
                     :img_link, :cover_doc, :pid, :role,
                     :is_rev, 1, NOW(6), NOW(6))'
            );
            $ins->bindValue(':stu_id', $studentId, $studentId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':cls_id', $classId, $classId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':div_id', $divId, $divId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $ins->bindValue(':edition', $edition, PDO::PARAM_STR);
            $ins->bindValue(':status', $status, PDO::PARAM_STR);
            $ins->bindValue(':is_pub', $status === 'published' ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':room', 'aya-s' . $schoolId . '-news-' . bin2hex(random_bytes(4)), PDO::PARAM_STR);
            $ins->bindValue(':headline', $headline, PDO::PARAM_STR);
            $ins->bindValue(':summary', $summary, $summary === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $ins->bindValue(':img_link', $coverDocId !== null ? "/api/v1/dms/documents/{$coverDocId}/preview" : null, $coverDocId === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $ins->bindValue(':cover_doc', $coverDocId, $coverDocId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $ins->bindValue(':role', $role, PDO::PARAM_STR);
            $ins->bindValue(':is_rev', $status === 'published' ? 1 : 0, PDO::PARAM_INT);
            $ins->execute();
            $newsId = (int) $this->pdo->lastInsertId();

            $this->replaceNewsPages($newsId, $pages);

            if ($status === 'published') {
                $this->ensureNewsPublishedRow($newsId);
            }

            $this->ensureThreadRow(
                schoolId: $schoolId,
                contextType: 'news',
                contextId: $newsId,
                defaultTitle: $headline,
                creatorPrimeId: $primeId
            );

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        $row = $this->fetchNewsOrFail($newsId, $schoolId);
        return ['article' => $this->mapNewsRow($row, $session->userId, $primeId)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateNews(AuthenticatedSession $session, int $newsId, array $body): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus news');
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $existing = $this->fetchNewsOrFail($newsId, $schoolId);

        $isEditor = in_array($role, ['teacher', 'principal', 'school_admin', 'main_admin'], true);
        $isAuthor = (int) ($existing['author_prime_id'] ?? 0) === $primeId;
        if (!$isEditor && !$isAuthor) {
            throw new ForbiddenException('forbidden_role', 'Only the article author or a faculty editor may edit this article');
        }
        $revertsToReview = !$isEditor && (string) ($existing['status'] ?? '') === 'published';

        $headline = is_string($body['headline'] ?? ($body['article_headline'] ?? null)) && trim((string) ($body['headline'] ?? $body['article_headline'])) !== ''
            ? trim((string) ($body['headline'] ?? $body['article_headline']))
            : (string) $existing['article_headline'];
        $summary = array_key_exists('summary', $body)
            ? (is_string($body['summary']) && trim($body['summary']) !== '' ? trim($body['summary']) : null)
            : ($existing['summary'] ?? null);
        $edition = is_string($body['edition'] ?? null) && in_array(strtolower(trim($body['edition'])), ['campus_buzz', 'school_news'], true)
            ? strtolower(trim($body['edition']))
            : (string) ($existing['edition'] ?? 'campus_buzz');

        $this->pdo->beginTransaction();
        try {
            $this->pdo->prepare(
                'UPDATE news
                 SET article_headline = :headline,
                     summary = :summary,
                     edition = :edition,' . ($revertsToReview ? '
                     status = "pending_review",
                     is_published = 0,
                     is_reviewed = 0,' : '') . '
                     date_modified = NOW(6)
                 WHERE news_id = :nid AND school_id = :sid'
            )->execute([
                ':headline' => substr($headline, 0, 255),
                ':summary' => $summary,
                ':edition' => $edition,
                ':nid' => $newsId,
                ':sid' => $schoolId,
            ]);

            if (isset($body['pages']) && is_array($body['pages'])) {
                $pages = $this->normalizeNewsPagesInput($body, $headline, $schoolId);
                if ($pages !== []) {
                    $this->replaceNewsPages($newsId, $pages);
                }
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        $row = $this->fetchNewsOrFail($newsId, $schoolId);
        return ['article' => $this->mapNewsRow($row, $session->userId, $primeId)];
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteNews(AuthenticatedSession $session, int $newsId): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus news');
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $existing = $this->fetchNewsOrFail($newsId, $schoolId);

        $isEditor = in_array($role, ['teacher', 'principal', 'school_admin', 'main_admin'], true);
        if (!$isEditor && (int) ($existing['author_prime_id'] ?? 0) !== $primeId) {
            throw new ForbiddenException('forbidden_role', 'Only the article author or a faculty editor may delete this article');
        }

        $this->pdo->prepare('UPDATE news SET is_deleted = 1, date_modified = NOW(6) WHERE news_id = :nid AND school_id = :sid')
            ->execute([':nid' => $newsId, ':sid' => $schoolId]);

        return ['deleted' => true, 'news_id' => $newsId];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function moderateNews(AuthenticatedSession $session, int $newsId, array $body): array
    {
        $this->assertNotJuniorKids($session, 'campus news moderation');
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $existing = $this->fetchNewsOrFail($newsId, $schoolId);
        if ((int) ($existing['author_prime_id'] ?? 0) === $primeId) {
            throw new ForbiddenException('forbidden_self_review', 'Authors cannot review or publish their own articles');
        }

        $decision = is_string($body['decision'] ?? null) ? strtolower(trim($body['decision'])) : '';
        $editorNote = is_string($body['editor_note'] ?? null) && trim($body['editor_note']) !== ''
            ? trim($body['editor_note'])
            : null;

        if (!in_array($decision, ['publish', 'reject'], true)) {
            throw new ValidationException(['decision' => 'decision must be publish or reject']);
        }

        $newStatus = $decision === 'publish' ? 'published' : 'rejected';

        $this->pdo->beginTransaction();
        try {
            $this->pdo->prepare(
                'UPDATE news
                 SET status = :status,
                     is_published = :is_pub,
                     is_reviewed = 1,
                     review_message = :note,
                     moderated_by_prime_id = :pid,
                     moderated_at = NOW(6),
                     date_modified = NOW(6)
                 WHERE news_id = :nid AND school_id = :sid'
            )->execute([
                ':status' => $newStatus,
                ':is_pub' => $newStatus === 'published' ? 1 : 0,
                ':note' => $editorNote !== null ? substr($editorNote, 0, 500) : null,
                ':pid' => $primeId,
                ':nid' => $newsId,
                ':sid' => $schoolId,
            ]);

            if ($newStatus === 'published') {
                $this->ensureNewsPublishedRow($newsId);
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        $row = $this->fetchNewsOrFail($newsId, $schoolId);
        return ['article' => $this->mapNewsRow($row, $session->userId, $primeId)];
    }

    /**
     * @return array<string, mixed>
     */
    public function toggleNewsLike(AuthenticatedSession $session, int $newsId): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus news');
        if ($role === 'guest') {
            throw new ForbiddenException('forbidden_role', 'Guest accounts cannot like campus articles');
        }
        $schoolId = $session->requireSchoolId();
        $row = $this->fetchNewsOrFail($newsId, $schoolId);
        if ((string) $row['status'] !== 'published') {
            throw new ValidationException(['status' => 'Only published articles can be liked']);
        }

        $pubId = $this->ensureNewsPublishedRow($newsId);

        $chk = $this->pdo->prepare(
            'SELECT news_like_id, COALESCE(is_deleted, 0) AS is_deleted
             FROM news_likes WHERE news_published_id = :pid AND user_id = :uid LIMIT 1'
        );
        $chk->execute([':pid' => $pubId, ':uid' => $session->userId]);
        $existing = $chk->fetch(PDO::FETCH_ASSOC);

        if (is_array($existing)) {
            $isLiked = (int) $existing['is_deleted'] === 1;
            $this->pdo->prepare('UPDATE news_likes SET is_deleted = :del, date_modified = NOW(6) WHERE news_like_id = :id')
                ->execute([':del' => $isLiked ? 0 : 1, ':id' => (int) $existing['news_like_id']]);
        } else {
            $isLiked = true;
            $this->pdo->prepare(
                'INSERT INTO news_likes (news_published_id, user_id, is_deleted, is_prime, date_created, date_modified)
                 VALUES (:pid, :uid, 0, 1, NOW(6), NOW(6))'
            )->execute([':pid' => $pubId, ':uid' => $session->userId]);
        }

        $cntStmt = $this->pdo->prepare('SELECT COUNT(*) FROM news_likes WHERE news_published_id = :pid AND (is_deleted = 0 OR is_deleted IS NULL)');
        $cntStmt->execute([':pid' => $pubId]);
        $likesCount = (int) $cntStmt->fetchColumn();

        $this->pdo->prepare('UPDATE news_published SET like_count = :cnt, date_modified = NOW(6) WHERE news_published_id = :pid')
            ->execute([':cnt' => $likesCount, ':pid' => $pubId]);

        return [
            'news_id' => $newsId,
            'is_liked' => $isLiked,
            'likes_count' => $likesCount,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function toggleNewsFavorite(AuthenticatedSession $session, int $newsId): array
    {
        $role = $this->assertNotJuniorKids($session, 'campus news');
        if ($role === 'guest') {
            throw new ForbiddenException('forbidden_role', 'Guest accounts cannot bookmark campus articles');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $row = $this->fetchNewsOrFail($newsId, $schoolId);
        if ((string) $row['status'] !== 'published') {
            throw new ValidationException(['status' => 'Only published articles can be favorited']);
        }

        $pubId = $this->ensureNewsPublishedRow($newsId);

        $chk = $this->pdo->prepare(
            'SELECT news_favorite_id, COALESCE(is_deleted, 0) AS is_deleted
             FROM news_favorites WHERE news_published_id = :pid AND user_prime_id = :up LIMIT 1'
        );
        $chk->execute([':pid' => $pubId, ':up' => $primeId]);
        $existing = $chk->fetch(PDO::FETCH_ASSOC);

        if (is_array($existing)) {
            $isFav = (int) $existing['is_deleted'] === 1;
            $this->pdo->prepare('UPDATE news_favorites SET is_deleted = :del, date_modified = NOW(6) WHERE news_favorite_id = :id')
                ->execute([':del' => $isFav ? 0 : 1, ':id' => (int) $existing['news_favorite_id']]);
        } else {
            $isFav = true;
            $this->pdo->prepare(
                'INSERT INTO news_favorites (user_prime_id, news_published_id, is_deleted, date_created, date_modified)
                 VALUES (:up, :pid, 0, NOW(6), NOW(6))'
            )->execute([':up' => $primeId, ':pid' => $pubId]);
        }

        $cntStmt = $this->pdo->prepare('SELECT COUNT(*) FROM news_favorites WHERE news_published_id = :pid AND (is_deleted = 0 OR is_deleted IS NULL)');
        $cntStmt->execute([':pid' => $pubId]);
        $favCount = (int) $cntStmt->fetchColumn();

        $this->pdo->prepare('UPDATE news_published SET fav_count = :cnt, date_modified = NOW(6) WHERE news_published_id = :pid')
            ->execute([':cnt' => $favCount, ':pid' => $pubId]);

        return [
            'news_id' => $newsId,
            'is_favorite' => $isFav,
            'favorites_count' => $favCount,
        ];
    }

    // =========================================================================
    // Shared Thread & Domain Helpers
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function ensureThreadRow(
        int $schoolId,
        string $contextType,
        int $contextId,
        string $defaultTitle,
        ?int $creatorPrimeId = null,
        bool $chatActive = true,
        ?string $participantsJson = null,
        bool $overrideTitle = false
    ): array {
        $stmt = $this->pdo->prepare(
            'SELECT thread_id, school_id, context_type, context_id, title, chat_active,
                    participant_prime_ids_json, message_count, last_message_preview,
                    created_by_prime_id, created_at, updated_at
             FROM aya_context_threads
             WHERE school_id = :sid AND context_type = :ctype AND context_id = :cid
             LIMIT 1'
        );
        $stmt->execute([':sid' => $schoolId, ':ctype' => $contextType, ':cid' => $contextId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if (is_array($row)) {
            if ($overrideTitle) {
                $this->pdo->prepare(
                    'UPDATE aya_context_threads
                     SET title = :title,
                         chat_active = :active,
                         participant_prime_ids_json = COALESCE(:pjson, participant_prime_ids_json),
                         is_deleted = 0,
                         updated_at = NOW(6)
                     WHERE thread_id = :tid'
                )->execute([
                    ':title' => substr($defaultTitle, 0, 255),
                    ':active' => $chatActive ? 1 : 0,
                    ':pjson' => $participantsJson,
                    ':tid' => (int) $row['thread_id'],
                ]);
                return $this->fetchThreadById((int) $row['thread_id']);
            }
            return $row;
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO aya_context_threads
                (school_id, context_type, context_id, title, chat_active, participant_prime_ids_json,
                 message_count, last_message_preview, created_by_prime_id, is_deleted, created_at, updated_at)
             VALUES
                (:sid, :ctype, :cid, :title, :active, :pjson, 0, NULL, :pid, 0, NOW(6), NOW(6))'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':ctype', $contextType, PDO::PARAM_STR);
        $ins->bindValue(':cid', $contextId, PDO::PARAM_INT);
        $ins->bindValue(':title', substr($defaultTitle, 0, 255), PDO::PARAM_STR);
        $ins->bindValue(':active', $chatActive ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':pjson', $participantsJson, $participantsJson === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':pid', $creatorPrimeId, $creatorPrimeId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->execute();

        return $this->fetchThreadById((int) $this->pdo->lastInsertId());
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    public function mapThreadRow(array $row): array
    {
        return [
            'thread_id' => (int) $row['thread_id'],
            'school_id' => (int) $row['school_id'],
            'context_type' => (string) $row['context_type'],
            'context_id' => (int) $row['context_id'],
            'title' => (string) $row['title'],
            'chat_active' => (int) ($row['chat_active'] ?? 1) === 1,
            'message_count' => (int) ($row['message_count'] ?? 0),
            'last_message_preview' => is_string($row['last_message_preview'] ?? null) ? $row['last_message_preview'] : null,
            'updated_at' => $this->formatIsoUtc(is_string($row['updated_at'] ?? null) ? $row['updated_at'] : null),
        ];
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapMessageRow(array $row): array
    {
        return [
            'message_id' => (int) $row['message_id'],
            'thread_id' => (int) $row['thread_id'],
            'sender_prime_id' => $row['sender_prime_id'] !== null ? (int) $row['sender_prime_id'] : null,
            'sender_name' => (string) $row['sender_name'],
            'sender_role' => (string) $row['sender_role'],
            'body' => (string) $row['body'],
            'attachment_document_id' => $row['attachment_document_id'] !== null ? (int) $row['attachment_document_id'] : null,
            'created_at' => $this->formatIsoUtc(is_string($row['created_at'] ?? null) ? $row['created_at'] : null),
        ];
    }

    private function validateContextType(string $contextType): string
    {
        $norm = strtolower(trim($contextType));
        if (!in_array($norm, self::CONTEXT_TYPES, true)) {
            throw new ValidationException([
                'context_type' => 'context_type must be one of: ' . implode(', ', self::CONTEXT_TYPES),
            ]);
        }
        return $norm;
    }

    /**
     * @return array<string, mixed>
     */
    private function resolveAccessibleThread(
        AuthenticatedSession $session,
        string $contextType,
        int $contextId
    ): array {
        $role = $session->requireRole();
        if (in_array($contextType, self::STAFF_ONLY_CONTEXTS, true) && !$this->isStaffOrFacultyRole($role)) {
            throw new ForbiddenException('forbidden_role', 'This thread context requires faculty, staff, or administrator role');
        }

        // Main Super-Admin can access support_founder threads across any school
        if ($role === 'main_admin' && $contextType === 'support_founder') {
            $findAny = $this->pdo->prepare(
                'SELECT thread_id, school_id, context_type, context_id, title, chat_active,
                        participant_prime_ids_json, message_count, last_message_preview,
                        created_by_prime_id, created_at, updated_at
                 FROM aya_context_threads
                 WHERE context_type = "support_founder" AND context_id = :cid AND is_deleted = 0
                 LIMIT 1'
            );
            $findAny->execute([':cid' => $contextId]);
            $found = $findAny->fetch(PDO::FETCH_ASSOC);
            if (is_array($found)) {
                return $found;
            }
        }

        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        // Check if a thread for this context_type + context_id already exists in ANY school (for strict cross-tenant 403)
        $anyStmt = $this->pdo->prepare(
            'SELECT thread_id, school_id, context_type, context_id, title, chat_active,
                    participant_prime_ids_json, message_count, last_message_preview,
                    created_by_prime_id, created_at, updated_at
             FROM aya_context_threads
             WHERE context_type = :ctype AND context_id = :cid AND is_deleted = 0
             ORDER BY (school_id = :sid) DESC
             LIMIT 1'
        );
        $anyStmt->execute([':ctype' => $contextType, ':cid' => $contextId, ':sid' => $schoolId]);
        $existing = $anyStmt->fetch(PDO::FETCH_ASSOC);

        if (is_array($existing)) {
            if ((int) $existing['school_id'] !== $schoolId) {
                throw new ForbiddenException('forbidden_school_access', 'Thread belongs to another school');
            }
            if ($contextType === 'direct_group' && !$this->canViewDirectGroupRow($existing, $primeId, $role)) {
                throw new ForbiddenException('forbidden_role', 'You are not a participant in this direct/group thread');
            }
            return $existing;
        }

        // Otherwise verify the underlying context entity exists in $schoolId and lazily initialize the thread
        $entityTitle = $this->assertContextEntityInSchool($contextType, $contextId, $schoolId);
        return $this->ensureThreadRow(
            schoolId: $schoolId,
            contextType: $contextType,
            contextId: $contextId,
            defaultTitle: $entityTitle,
            creatorPrimeId: $primeId
        );
    }

    private function assertContextEntityInSchool(string $contextType, int $contextId, int $schoolId): string
    {
        $spec = match ($contextType) {
            'direct_group' => ['SELECT school_id, COALESCE(title, "Direct Chat") AS title FROM chat WHERE chat_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'],
            'lecture_doubt' => ['SELECT school_id, COALESCE(feedback_title, "Lecture Doubt") AS title FROM feedback WHERE feedback_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'],
            'live_session' => ['SELECT school_id, COALESCE(title, "Live Session") AS title FROM session WHERE session_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'],
            'enquiry' => ['SELECT ps.school_id, COALESCE(e.enquiry_title, "Enquiry") AS title FROM enquiries e INNER JOIN prime_schools ps ON ps.guest_school_id = e.guest_school_id WHERE e.enquiry_id = :id AND (e.is_deleted = 0 OR e.is_deleted IS NULL) LIMIT 1'],
            'club' => ['SELECT school_id, COALESCE(title, "Club Lounge") AS title FROM club WHERE club_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'],
            'event' => ['SELECT school_id, COALESCE(event_title, "Event Chat") AS title FROM aya_events WHERE event_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'],
            'news' => ['SELECT school_id, COALESCE(article_headline, "News Comments") AS title FROM news WHERE news_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'],
            'discuss' => ['SELECT school_id, COALESCE(title, "Discussion") AS title FROM discuss WHERE discuss_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'],
            'assign_task' => ['SELECT school_id, COALESCE(title, "Task Thread") AS title FROM assign_task WHERE assign_task_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'],
            'project_plan' => ['SELECT school_id, COALESCE(title, "Project Plan Thread") AS title FROM plan WHERE plan_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'],
            'vacancy' => ['SELECT school_id, COALESCE(title, "Vacancy Q&A") AS title FROM vacancy WHERE vacancy_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'],
            'support_founder' => ['SELECT school_id, COALESCE(client_support_title, "Founder Support") AS title FROM client_support WHERE client_support_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'],
            default => throw new ValidationException(['context_type' => 'Unsupported context_type']),
        };

        $stmt = $this->pdo->prepare($spec[0]);
        $stmt->execute([':id' => $contextId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($row)) {
            throw new NotFoundException("Context entity {$contextType}#{$contextId} not found");
        }
        if ($row['school_id'] !== null && (int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Context entity belongs to another school');
        }

        return trim((string) ($row['title'] ?? '')) ?: ucfirst(str_replace('_', ' ', $contextType)) . " #{$contextId}";
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchThreadById(int $threadId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT thread_id, school_id, context_type, context_id, title, chat_active,
                    participant_prime_ids_json, message_count, last_message_preview,
                    created_by_prime_id, created_at, updated_at
             FROM aya_context_threads
             WHERE thread_id = :tid LIMIT 1'
        );
        $stmt->execute([':tid' => $threadId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Thread not found');
        }
        return $row;
    }

    /**
     * @param array<string, mixed> $row
     */
    private function canViewDirectGroupRow(array $row, int $primeId, string $role): bool
    {
        if (in_array($role, ['principal', 'school_admin', 'main_admin'], true)) {
            return true;
        }
        if ((int) ($row['created_by_prime_id'] ?? 0) === $primeId) {
            return true;
        }
        $raw = $row['participant_prime_ids_json'] ?? null;
        if (!is_string($raw) || trim($raw) === '') {
            return false;
        }
        $decoded = json_decode($raw, true);
        if (!is_array($decoded) || $decoded === []) {
            return false;
        }
        $ints = [];
        foreach ($decoded as $item) {
            if (!is_int($item) || $item <= 0) {
                return false;
            }
            $ints[] = $item;
        }
        return in_array($primeId, $ints, true);
    }

    private function assertNotJuniorKids(AuthenticatedSession $session, string $feature): string
    {
        $role = $session->requireRole();
        if ($role === 'junior_kids' || $session->activeSubRole === 'junior_kids') {
            throw new ForbiddenException('forbidden_minor_access', "Junior student accounts cannot access {$feature}");
        }
        return $role;
    }

    private function isStaffOrFacultyRole(string $role): bool
    {
        return in_array($role, ['teacher', 'staff', 'principal', 'school_admin', 'main_admin', 'trustee'], true);
    }

    private function resolveSenderDisplayName(AuthenticatedSession $session, ?int $primeId): string
    {
        if ($primeId !== null) {
            $stmt = $this->pdo->prepare(
                'SELECT TRIM(CONCAT_WS(" ", first_name, NULLIF(middle_name, ""), last_name)) FROM prime_users WHERE user_prime_id = :pid LIMIT 1'
            );
            $stmt->execute([':pid' => $primeId]);
            $name = $stmt->fetchColumn();
            if (is_string($name) && trim($name) !== '') {
                return trim($name);
            }
        }
        return is_string($session->name) && trim($session->name) !== ''
            ? trim($session->name)
            : ('User #' . $session->userId);
    }

    /**
     * @return array{full_name: string, primary_account_type: string}
     */
    private function assertPrimeInSchool(int $primeId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT school_id, COALESCE(primary_account_type, "student") AS primary_account_type,
                    TRIM(CONCAT_WS(" ", first_name, NULLIF(middle_name, ""), last_name)) AS full_name
             FROM prime_users
             WHERE user_prime_id = :pid AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':pid' => $primeId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('School member not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Member belongs to another school');
        }
        return [
            'full_name' => trim((string) ($row['full_name'] ?? '')) ?: ('Member #' . $primeId),
            'primary_account_type' => (string) $row['primary_account_type'],
        ];
    }

    private function assertDocumentInSchool(int $documentId, int $schoolId): void
    {
        $stmt = $this->pdo->prepare(
            'SELECT school_id FROM dms_documents WHERE document_id = :did AND is_deleted = 0 LIMIT 1'
        );
        $stmt->execute([':did' => $documentId]);
        $found = $stmt->fetchColumn();
        if ($found === false) {
            throw new NotFoundException('DMS document not found');
        }
        if ((int) $found !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'DMS document belongs to another school');
        }
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchClubOrFail(int $clubId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare('SELECT * FROM club WHERE club_id = :cid LIMIT 1');
        $stmt->execute([':cid' => $clubId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row) || (int) ($row['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('Club not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Club belongs to another school');
        }
        return $row;
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapClubSummary(array $row, int $callerPrimeId): array
    {
        $clubId = (int) $row['club_id'];
        $schoolId = (int) $row['school_id'];

        $memChk = $this->pdo->prepare(
            'SELECT COALESCE(is_admin, 0) AS is_admin
             FROM club_members
             WHERE club_id = :cid AND user_prime_id = :pid AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $memChk->execute([':cid' => $clubId, ':pid' => $callerPrimeId]);
        $mRow = $memChk->fetch(PDO::FETCH_ASSOC);

        $cntStmt = $this->pdo->prepare(
            'SELECT COUNT(*) FROM club_members WHERE club_id = :cid AND (is_deleted = 0 OR is_deleted IS NULL)'
        );
        $cntStmt->execute([':cid' => $clubId]);
        $memberCount = (int) $cntStmt->fetchColumn();

        $threadRow = $this->ensureThreadRow(
            schoolId: $schoolId,
            contextType: 'club',
            contextId: $clubId,
            defaultTitle: ((string) ($row['title'] ?? 'Club')) . ' Lounge',
            creatorPrimeId: (int) $row['created_by_user_prime_id']
        );

        return [
            'club_id' => $clubId,
            'school_id' => $schoolId,
            'title' => (string) ($row['title'] ?? ''),
            'category' => (string) ($row['category'] ?? 'academic'),
            'club_abb' => (string) ($row['club_abb'] ?? ''),
            'description' => (string) ($row['description'] ?? ''),
            'meeting_schedule' => is_string($row['meeting_schedule'] ?? null) ? $row['meeting_schedule'] : null,
            'cover_document_id' => $row['cover_document_id'] !== null ? (int) $row['cover_document_id'] : null,
            'number_of_members' => $memberCount,
            'is_member' => is_array($mRow),
            'is_admin' => is_array($mRow) && (int) $mRow['is_admin'] === 1,
            'thread_summary' => $this->mapThreadRow($threadRow),
        ];
    }

    private function recomputeClubMemberCount(int $clubId): int
    {
        $stmt = $this->pdo->prepare(
            'SELECT COUNT(*) FROM club_members WHERE club_id = :cid AND (is_deleted = 0 OR is_deleted IS NULL)'
        );
        $stmt->execute([':cid' => $clubId]);
        $count = (int) $stmt->fetchColumn();

        $this->pdo->prepare('UPDATE club SET number_of_members = :cnt, date_modified = NOW(6) WHERE club_id = :cid')
            ->execute([':cnt' => $count, ':cid' => $clubId]);
        return $count;
    }

    /**
     * @return list<array<string, mixed>>
     */
    private function fetchClubGalleryDocuments(int $clubId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT ci.club_image_id, ci.image_title, ci.image_link, ci.document_id, d.title AS doc_title
             FROM club_images ci
             LEFT JOIN dms_documents d ON d.document_id = ci.document_id AND d.school_id = :sid AND d.is_deleted = 0
             WHERE ci.club_id = :cid AND (ci.is_deleted = 0 OR ci.is_deleted IS NULL)
             ORDER BY ci.club_image_id ASC'
        );
        $stmt->execute([':cid' => $clubId, ':sid' => $schoolId]);
        $items = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $docId = $r['document_id'] !== null ? (int) $r['document_id'] : null;
            $items[] = [
                'gallery_item_id' => (int) $r['club_image_id'],
                'document_id' => $docId,
                'title' => (string) ($r['image_title'] ?: $r['doc_title'] ?: 'Club Photo'),
                'preview_url' => $docId !== null
                    ? "/api/v1/dms/documents/{$docId}/preview"
                    : (is_string($r['image_link'] ?? null) ? $r['image_link'] : null),
            ];
        }
        return $items;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchEventOrFail(int $eventId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare('SELECT * FROM aya_events WHERE event_id = :eid LIMIT 1');
        $stmt->execute([':eid' => $eventId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row) || (int) ($row['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('Event not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Event belongs to another school');
        }
        return $row;
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapEventSummary(array $row, int $callerUserId): array
    {
        $eventId = (int) $row['event_id'];
        $schoolId = (int) $row['school_id'];

        $rsvpStmt = $this->pdo->prepare(
            'SELECT rsvp_status FROM event_attendees
             WHERE event_id = :eid AND user_id = :uid AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $rsvpStmt->execute([':eid' => $eventId, ':uid' => $callerUserId]);
        $myRsvp = $rsvpStmt->fetchColumn();

        $cntStmt = $this->pdo->prepare(
            'SELECT COUNT(*) FROM event_attendees WHERE event_id = :eid AND rsvp_status = "going" AND (is_deleted = 0 OR is_deleted IS NULL)'
        );
        $cntStmt->execute([':eid' => $eventId]);
        $goingCount = (int) $cntStmt->fetchColumn();

        $threadRow = $this->ensureThreadRow(
            schoolId: $schoolId,
            contextType: 'event',
            contextId: $eventId,
            defaultTitle: ((string) ($row['event_title'] ?? 'Event')) . ' Chat',
            creatorPrimeId: (int) $row['created_by_user_prime_id']
        );

        return [
            'event_id' => $eventId,
            'school_id' => $schoolId,
            'title' => (string) ($row['event_title'] ?? ''),
            'event_type' => (string) ($row['event_type'] ?? 'campus_event'),
            'location' => is_string($row['event_location'] ?? null) ? $row['event_location'] : null,
            'short_description' => is_string($row['event_short_description'] ?? null) ? $row['event_short_description'] : '',
            'description' => is_string($row['event_description'] ?? null) ? $row['event_description'] : '',
            'start_date' => $this->formatIsoUtc(is_string($row['event_start_date'] ?? null) ? $row['event_start_date'] : null),
            'end_date' => $this->formatIsoUtc(is_string($row['event_end_date'] ?? null) ? $row['event_end_date'] : null),
            'is_public' => (int) ($row['is_public'] ?? 0) === 1,
            'lat' => $row['location_lat'] !== null ? (float) $row['location_lat'] : null,
            'lng' => $row['location_lan'] !== null ? (float) $row['location_lan'] : null,
            'has_entry_fee' => (int) ($row['has_entry_fee'] ?? 0) === 1,
            'entry_fee' => round((float) ($row['entry_fee'] ?? 0), 2),
            'cover_document_id' => $row['cover_document_id'] !== null ? (int) $row['cover_document_id'] : null,
            'attendees_count' => $goingCount,
            'my_rsvp_status' => is_string($myRsvp) ? $myRsvp : null,
            'thread_summary' => $this->mapThreadRow($threadRow),
        ];
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchItineraryOrFail(int $eventId, int $itineraryId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT event_itinerary_id, event_id, COALESCE(title, "") AS title,
                    COALESCE(description, "") AS description, location, sort_order,
                    start_time, end_time, COALESCE(has_entry_fee, 0) AS has_entry_fee, COALESCE(entry_fee, 0) AS entry_fee,
                    COALESCE(is_deleted, 0) AS is_deleted
             FROM event_itineraries
             WHERE event_itinerary_id = :iid AND event_id = :eid LIMIT 1'
        );
        $stmt->execute([':iid' => $itineraryId, ':eid' => $eventId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row) || (int) $row['is_deleted'] === 1) {
            throw new NotFoundException('Event itinerary slot not found');
        }
        return $this->mapItineraryRow($row);
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapItineraryRow(array $row): array
    {
        return [
            'itinerary_id' => (int) $row['event_itinerary_id'],
            'event_id' => (int) $row['event_id'],
            'title' => (string) $row['title'],
            'description' => (string) $row['description'],
            'location' => is_string($row['location'] ?? null) ? $row['location'] : null,
            'sort_order' => (int) ($row['sort_order'] ?? 1),
            'start_time' => $this->formatIsoUtc(is_string($row['start_time'] ?? null) ? $row['start_time'] : null),
            'end_time' => $this->formatIsoUtc(is_string($row['end_time'] ?? null) ? $row['end_time'] : null),
            'has_entry_fee' => (int) ($row['has_entry_fee'] ?? 0) === 1,
            'entry_fee' => round((float) ($row['entry_fee'] ?? 0), 2),
        ];
    }

    /**
     * @return list<array<string, mixed>>
     */
    private function fetchEventGalleryDocuments(int $eventId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT ei.event_image_id, ei.image_title, ei.image_link, ei.document_id, d.title AS doc_title
             FROM event_images ei
             LEFT JOIN dms_documents d ON d.document_id = ei.document_id AND d.school_id = :sid AND d.is_deleted = 0
             WHERE ei.event_id = :eid AND (ei.is_deleted = 0 OR ei.is_deleted IS NULL)
             ORDER BY ei.event_image_id ASC'
        );
        $stmt->execute([':eid' => $eventId, ':sid' => $schoolId]);
        $items = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $docId = $r['document_id'] !== null ? (int) $r['document_id'] : null;
            $items[] = [
                'gallery_item_id' => (int) $r['event_image_id'],
                'document_id' => $docId,
                'title' => (string) ($r['image_title'] ?: $r['doc_title'] ?: 'Event Photo'),
                'preview_url' => $docId !== null
                    ? "/api/v1/dms/documents/{$docId}/preview"
                    : (is_string($r['image_link'] ?? null) ? $r['image_link'] : null),
            ];
        }
        return $items;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchDiscussOrFail(int $discussId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare('SELECT * FROM discuss WHERE discuss_id = :did LIMIT 1');
        $stmt->execute([':did' => $discussId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row) || (int) ($row['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('Discussion topic not found');
        }
        if ($row['school_id'] !== null && (int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Discussion belongs to another school');
        }
        return $row;
    }

    private function ensureDiscussUser(int $discussId, int $userId, int $primeId, int $schoolId, string $role): int
    {
        $stmt = $this->pdo->prepare('SELECT discuss_user_id FROM discuss_users WHERE discuss_id = :did AND user_id = :uid LIMIT 1');
        $stmt->execute([':did' => $discussId, ':uid' => $userId]);
        $found = $stmt->fetchColumn();
        if ($found !== false) {
            $duId = (int) $found;
        } else {
            $this->pdo->prepare(
                'INSERT INTO discuss_users
                    (discuss_id, user_id, has_liked, is_prime, has_flagged, has_answered_poll, is_mute, is_creator, date_created, date_modified)
                 VALUES (:did, :uid, 0, 1, 0, 0, 0, 0, NOW(6), NOW(6))'
            )->execute([':did' => $discussId, ':uid' => $userId]);
            $duId = (int) $this->pdo->lastInsertId();
        }

        $pChk = $this->pdo->prepare('SELECT discuss_user_prime_id FROM discuss_user_prime WHERE discuss_id = :did AND user_prime_id = :pid LIMIT 1');
        $pChk->execute([':did' => $discussId, ':pid' => $primeId]);
        if ($pChk->fetchColumn() === false) {
            $accId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);
            $ins = $this->pdo->prepare(
                'INSERT INTO discuss_user_prime
                    (discuss_user_id, discuss_id, user_prime_id, user_account_id, user_sub_account_type, is_creator, is_fav, date_created)
                 VALUES (:duid, :did, :pid, :acc_id, :role, 0, 0, NOW(6))'
            );
            $ins->bindValue(':duid', $duId, PDO::PARAM_INT);
            $ins->bindValue(':did', $discussId, PDO::PARAM_INT);
            $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $ins->bindValue(':acc_id', $accId, $accId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':role', $role, PDO::PARAM_STR);
            $ins->execute();
        }

        return $duId;
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapDiscussionRow(array $row, int $callerUserId, int $callerPrimeId): array
    {
        $discussId = (int) $row['discuss_id'];
        $schoolId = (int) ($row['school_id'] ?? 0);
        $totalVotes = max(0, (int) ($row['total_vote_count'] ?? 0));

        $options = [];
        if ((int) ($row['has_poll'] ?? 0) === 1) {
            $optStmt = $this->pdo->prepare(
                'SELECT discuss_poll_id, COALESCE(title, "") AS title, COALESCE(vote_count, 0) AS vote_count
                 FROM discuss_polls
                 WHERE discuss_id = :did
                 ORDER BY discuss_poll_id ASC'
            );
            $optStmt->execute([':did' => $discussId]);
            $optRows = $optStmt->fetchAll(PDO::FETCH_ASSOC);
            $sum = 0;
            foreach ($optRows as $or) {
                $sum += max(0, (int) $or['vote_count']);
            }
            $totalVotes = $sum;
            foreach ($optRows as $or) {
                $vc = max(0, (int) $or['vote_count']);
                $options[] = [
                    'option_id' => (int) $or['discuss_poll_id'],
                    'label' => (string) $or['title'],
                    'vote_count' => $vc,
                    'percentage' => $totalVotes > 0 ? round(($vc / $totalVotes) * 100.0, 1) : 0.0,
                ];
            }
        }

        $myVoteStmt = $this->pdo->prepare(
            'SELECT duv.discuss_poll_id
             FROM discuss_user_votes duv
             INNER JOIN discuss_users du ON du.discuss_user_id = duv.discuss_user_id
             INNER JOIN discuss_polls dp ON dp.discuss_poll_id = duv.discuss_poll_id
             WHERE du.discuss_id = :did AND du.user_id = :uid AND dp.discuss_id = :did2
             LIMIT 1'
        );
        $myVoteStmt->execute([':did' => $discussId, ':uid' => $callerUserId, ':did2' => $discussId]);
        $myVote = $myVoteStmt->fetchColumn();

        $favStmt = $this->pdo->prepare(
            'SELECT COALESCE(is_fav, 0) FROM discuss_user_prime WHERE discuss_id = :did AND user_prime_id = :pid LIMIT 1'
        );
        $favStmt->execute([':did' => $discussId, ':pid' => $callerPrimeId]);
        $isFav = (int) $favStmt->fetchColumn() === 1;

        $authorPrimeId = $row['created_by_prime_id'] !== null ? (int) $row['created_by_prime_id'] : null;
        $authorName = 'Campus Member';
        $authorRole = 'member';
        if ($authorPrimeId !== null) {
            $aStmt = $this->pdo->prepare(
                'SELECT TRIM(CONCAT_WS(" ", first_name, NULLIF(middle_name, ""), last_name)) AS full_name,
                        COALESCE(primary_account_type, "member") AS role
                 FROM prime_users WHERE user_prime_id = :pid LIMIT 1'
            );
            $aStmt->execute([':pid' => $authorPrimeId]);
            $aRow = $aStmt->fetch(PDO::FETCH_ASSOC);
            if (is_array($aRow)) {
                $authorName = trim((string) ($aRow['full_name'] ?? '')) ?: $authorName;
                $authorRole = (string) $aRow['role'];
            }
        }

        $title = is_string($row['title'] ?? null) && trim($row['title']) !== ''
            ? trim($row['title'])
            : mb_substr((string) ($row['message'] ?? 'Discussion'), 0, 120);

        $threadRow = $this->ensureThreadRow(
            schoolId: $schoolId,
            contextType: 'discuss',
            contextId: $discussId,
            defaultTitle: $title,
            creatorPrimeId: $authorPrimeId
        );

        return [
            'discuss_id' => $discussId,
            'school_id' => $schoolId,
            'title' => $title,
            'message' => (string) ($row['message'] ?? ''),
            'category' => (string) ($row['category'] ?? 'general'),
            'has_poll' => (int) ($row['has_poll'] ?? 0) === 1,
            'total_vote_count' => $totalVotes,
            'options' => $options,
            'my_vote_option_id' => $myVote !== false ? (int) $myVote : null,
            'fav_count' => (int) ($row['fav_count'] ?? 0),
            'is_favorite' => $isFav,
            'is_flagged' => (int) ($row['is_flagged'] ?? 0) === 1,
            'flag_count' => (int) ($row['flag_count'] ?? 0),
            'flag_reason' => is_string($row['flag_reason'] ?? null) ? $row['flag_reason'] : null,
            'moderation_status' => (string) ($row['moderation_status'] ?? 'active'),
            'moderation_note' => is_string($row['moderation_note'] ?? null) ? $row['moderation_note'] : null,
            'author_prime_id' => $authorPrimeId,
            'author_name' => $authorName,
            'author_role' => $authorRole,
            'thread_summary' => $this->mapThreadRow($threadRow),
            'created_at' => $this->formatIsoUtc(is_string($row['date_created'] ?? null) ? $row['date_created'] : null),
        ];
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchNewsOrFail(int $newsId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare('SELECT * FROM news WHERE news_id = :nid LIMIT 1');
        $stmt->execute([':nid' => $newsId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row) || (int) ($row['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('News article not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'News article belongs to another school');
        }
        return $row;
    }

    /**
     * @param array<string, mixed> $body
     * @return list<array{page_number: int, headline: string, body: string, image_document_id: ?int}>
     */
    private function normalizeNewsPagesInput(array $body, string $fallbackHeadline, int $schoolId): array
    {
        $pages = [];
        if (isset($body['pages']) && is_array($body['pages'])) {
            foreach ($body['pages'] as $idx => $p) {
                if (!is_array($p)) {
                    continue;
                }
                $pageNum = $this->toPositiveInt($p['page_number'] ?? null) ?? ($idx + 1);
                $pHead = is_string($p['headline'] ?? null) && trim($p['headline']) !== ''
                    ? trim($p['headline'])
                    : "Page {$pageNum}";
                $pBody = is_string($p['body'] ?? ($p['text'] ?? null))
                    ? trim((string) ($p['body'] ?? $p['text']))
                    : '';
                $imgDocId = $this->toPositiveInt($p['image_document_id'] ?? null);
                if ($imgDocId !== null) {
                    $this->assertDocumentInSchool($imgDocId, $schoolId);
                }
                if ($pBody === '' && $imgDocId === null) {
                    continue;
                }
                $pages[] = [
                    'page_number' => $pageNum,
                    'headline' => substr($pHead, 0, 255),
                    'body' => $pBody,
                    'image_document_id' => $imgDocId,
                ];
            }
        } elseif (is_string($body['body'] ?? null) && trim($body['body']) !== '') {
            $pages[] = [
                'page_number' => 1,
                'headline' => substr($fallbackHeadline !== '' ? $fallbackHeadline : 'Page 1', 0, 255),
                'body' => trim($body['body']),
                'image_document_id' => $this->toPositiveInt($body['cover_document_id'] ?? null),
            ];
        }
        return $pages;
    }

    /**
     * @param list<array{page_number: int, headline: string, body: string, image_document_id: ?int}> $pages
     */
    private function replaceNewsPages(int $newsId, array $pages): void
    {
        $this->pdo->prepare('UPDATE news_pages SET is_deleted = 1, date_modified = NOW(6) WHERE news_id = :nid')
            ->execute([':nid' => $newsId]);

        $ins = $this->pdo->prepare(
            'INSERT INTO news_pages
                (news_id, page_number, headline, has_image, image_link, image_document_id,
                 has_text, text, is_flagged, is_deleted, date_created, date_modified)
             VALUES
                (:nid, :pnum, :headline, :has_img, :img_link, :doc_id,
                 :has_txt, :txt, 0, 0, NOW(6), NOW(6))'
        );
        foreach ($pages as $page) {
            $docId = $page['image_document_id'];
            $ins->bindValue(':nid', $newsId, PDO::PARAM_INT);
            $ins->bindValue(':pnum', $page['page_number'], PDO::PARAM_INT);
            $ins->bindValue(':headline', $page['headline'], PDO::PARAM_STR);
            $ins->bindValue(':has_img', $docId !== null ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':img_link', $docId !== null ? "/api/v1/dms/documents/{$docId}/preview" : null, $docId === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $ins->bindValue(':doc_id', $docId, $docId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':has_txt', $page['body'] !== '' ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':txt', $page['body'], PDO::PARAM_STR);
            $ins->execute();
        }
    }

    private function ensureNewsPublishedRow(int $newsId): int
    {
        $stmt = $this->pdo->prepare('SELECT news_published_id FROM news_published WHERE news_id = :nid LIMIT 1');
        $stmt->execute([':nid' => $newsId]);
        $found = $stmt->fetchColumn();
        if ($found !== false) {
            return (int) $found;
        }

        $this->pdo->prepare('INSERT INTO news_authorisers (is_student, date_created) VALUES (0, NOW(6))')->execute();
        $authId = (int) $this->pdo->lastInsertId();

        $this->pdo->prepare(
            'INSERT INTO news_published (news_authoriser_id, news_id, like_count, comment_count, fav_count, date_created, date_modified)
             VALUES (:aid, :nid, 0, 0, 0, NOW(6), NOW(6))'
        )->execute([':aid' => $authId, ':nid' => $newsId]);

        return (int) $this->pdo->lastInsertId();
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapNewsRow(array $row, int $callerUserId, int $callerPrimeId): array
    {
        $newsId = (int) $row['news_id'];
        $schoolId = (int) $row['school_id'];

        $pStmt = $this->pdo->prepare(
            'SELECT news_page_id, page_number, COALESCE(headline, "") AS headline,
                    COALESCE(text, "") AS body, image_document_id, image_link
             FROM news_pages
             WHERE news_id = :nid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY page_number ASC, news_page_id ASC'
        );
        $pStmt->execute([':nid' => $newsId]);
        $pages = [];
        foreach ($pStmt->fetchAll(PDO::FETCH_ASSOC) as $idx => $pr) {
            $docId = $pr['image_document_id'] !== null ? (int) $pr['image_document_id'] : null;
            $pages[] = [
                'page_id' => (int) $pr['news_page_id'],
                'page_number' => (int) ($pr['page_number'] ?: ($idx + 1)),
                'headline' => (string) $pr['headline'],
                'body' => (string) $pr['body'],
                'image_document_id' => $docId,
                'image_preview_url' => $docId !== null
                    ? "/api/v1/dms/documents/{$docId}/preview"
                    : (is_string($pr['image_link'] ?? null) ? $pr['image_link'] : null),
            ];
        }

        $pubStmt = $this->pdo->prepare(
            'SELECT news_published_id, COALESCE(like_count, 0) AS like_count, COALESCE(fav_count, 0) AS fav_count
             FROM news_published WHERE news_id = :nid LIMIT 1'
        );
        $pubStmt->execute([':nid' => $newsId]);
        $pubRow = $pubStmt->fetch(PDO::FETCH_ASSOC);

        $likesCount = 0;
        $favCount = 0;
        $isLiked = false;
        $isFav = false;
        if (is_array($pubRow)) {
            $pubId = (int) $pubRow['news_published_id'];
            $likesCount = (int) $pubRow['like_count'];
            $favCount = (int) $pubRow['fav_count'];

            $lkChk = $this->pdo->prepare(
                'SELECT 1 FROM news_likes WHERE news_published_id = :pid AND user_id = :uid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
            );
            $lkChk->execute([':pid' => $pubId, ':uid' => $callerUserId]);
            $isLiked = $lkChk->fetchColumn() !== false;

            $fvChk = $this->pdo->prepare(
                'SELECT 1 FROM news_favorites WHERE news_published_id = :pid AND user_prime_id = :up AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
            );
            $fvChk->execute([':pid' => $pubId, ':up' => $callerPrimeId]);
            $isFav = $fvChk->fetchColumn() !== false;
        }

        $authorPrimeId = $row['author_prime_id'] !== null ? (int) $row['author_prime_id'] : null;
        $authorName = 'Campus Reporter';
        $authorRole = is_string($row['author_role'] ?? null) ? $row['author_role'] : 'student';
        if ($authorPrimeId !== null) {
            $aStmt = $this->pdo->prepare(
                'SELECT TRIM(CONCAT_WS(" ", first_name, NULLIF(middle_name, ""), last_name)) AS full_name,
                        COALESCE(primary_account_type, "student") AS role
                 FROM prime_users WHERE user_prime_id = :pid LIMIT 1'
            );
            $aStmt->execute([':pid' => $authorPrimeId]);
            $aRow = $aStmt->fetch(PDO::FETCH_ASSOC);
            if (is_array($aRow)) {
                $authorName = trim((string) ($aRow['full_name'] ?? '')) ?: $authorName;
                if (!is_string($row['author_role'] ?? null) || $row['author_role'] === '') {
                    $authorRole = (string) $aRow['role'];
                }
            }
        }

        $headline = (string) ($row['article_headline'] ?? '');
        $threadRow = $this->ensureThreadRow(
            schoolId: $schoolId,
            contextType: 'news',
            contextId: $newsId,
            defaultTitle: $headline !== '' ? $headline : "News #{$newsId}",
            creatorPrimeId: $authorPrimeId
        );

        return [
            'news_id' => $newsId,
            'school_id' => $schoolId,
            'edition' => (string) ($row['edition'] ?? 'campus_buzz'),
            'status' => (string) ($row['status'] ?? ((int) ($row['is_published'] ?? 0) === 1 ? 'published' : 'pending_review')),
            'headline' => $headline,
            'article_headline' => $headline,
            'summary' => is_string($row['summary'] ?? null) ? $row['summary'] : null,
            'cover_document_id' => $row['cover_document_id'] !== null ? (int) $row['cover_document_id'] : null,
            'editor_note' => is_string($row['review_message'] ?? null) ? $row['review_message'] : null,
            'pages' => $pages,
            'page_count' => count($pages),
            'likes_count' => $likesCount,
            'favorites_count' => $favCount,
            'is_liked' => $isLiked,
            'is_favorite' => $isFav,
            'author_prime_id' => $authorPrimeId,
            'author_name' => $authorName,
            'author_role' => $authorRole,
            'thread_summary' => $this->mapThreadRow($threadRow),
            'created_at' => $this->formatIsoUtc(is_string($row['date_created'] ?? null) ? $row['date_created'] : null),
            'updated_at' => $this->formatIsoUtc(is_string($row['date_modified'] ?? null) ? $row['date_modified'] : null),
        ];
    }

    /**
     * @return list<int>
     */
    private function extractPositiveIntList(mixed $raw): array
    {
        if (!is_array($raw)) {
            return [];
        }
        $out = [];
        foreach ($raw as $item) {
            $id = $this->toPositiveInt($item);
            if ($id !== null) {
                $out[$id] = $id;
            }
        }
        return array_values($out);
    }

    private function normalizeDateTimeInput(mixed $raw): ?string
    {
        if (!is_string($raw) || trim($raw) === '') {
            return null;
        }
        $trimmed = trim($raw);
        if (preg_match('/^\d{4}-\d{2}-\d{2}$/', $trimmed) === 1) {
            return $trimmed . ' 09:00:00.000000';
        }
        try {
            $dt = new DateTimeImmutable($trimmed, new DateTimeZone('UTC'));
            return $dt->setTimezone(new DateTimeZone('UTC'))->format('Y-m-d H:i:s.000000');
        } catch (Throwable) {
            throw new ValidationException(['datetime' => 'Invalid ISO-8601 date/time value']);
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
