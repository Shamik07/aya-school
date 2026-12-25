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

final class Stage3WorkflowsHiringAlumniService
{
    private const VALID_PRIORITIES = ['low', 'medium', 'high', 'urgent'];
    private const VALID_VACANCY_ROLES = ['teacher', 'tutor', 'staff'];
    private const VALID_REPLY_STATUSES = ['applied', 'shortlisted', 'interview', 'offered', 'rejected'];

    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService
    ) {
    }

    // =========================================================================
    // S3.4 — BACK-OFFICE & ACADEMIC STAFF WORKFLOW HUB (`Assign` & `Plan`)
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function listAssignments(AuthenticatedSession $session): array
    {
        $this->requireWorkflowReader($session);
        $schoolId = $session->requireSchoolId();

        $stmt = $this->pdo->prepare(
            'SELECT * FROM assign_task
             WHERE school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY assign_task_id DESC'
        );
        $stmt->execute([':sid' => $schoolId]);

        $assignments = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $assignments[] = $this->hydrateAssignmentRow($r);
        }

        return [
            'school_id' => $schoolId,
            'assignments' => $assignments,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createAssignment(AuthenticatedSession $session, array $body): array
    {
        $role = $this->requireWorkflowWriter($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) && trim($body['description']) !== ''
            ? trim($body['description'])
            : $title;
        $priority = is_string($body['priority'] ?? null) && trim($body['priority']) !== ''
            ? strtolower(trim($body['priority']))
            : 'medium';
        $dueDt = $this->parseDateTime($body['due_date'] ?? ($body['expiry_date'] ?? null))
            ?? new DateTimeImmutable('+14 days', new DateTimeZone('UTC'));
        $startDt = $this->parseDateTime($body['start_date'] ?? null)
            ?? new DateTimeImmutable('now', new DateTimeZone('UTC'));
        $assigneePrimeIds = $this->parsePrimeIdList($body['assignee_prime_ids'] ?? ($body['assignees'] ?? []));
        $stepInputs = $this->parseStepInputList($body['steps'] ?? []);

        $errors = [];
        if ($title === '' || strlen($title) > 150) {
            $errors['title'] = 'title must be 1..150 characters';
        }
        if (!in_array($priority, self::VALID_PRIORITIES, true)) {
            $errors['priority'] = 'priority must be low, medium, high, or urgent';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        $abb = strtoupper(substr(preg_replace('/[^A-Za-z0-9]/', '', $title) ?: 'TSK', 0, 3));
        $room = 'assign-room-' . $schoolId . '-' . bin2hex(random_bytes(4));

        $this->pdo->beginTransaction();
        try {
            $ins = $this->pdo->prepare(
                'INSERT INTO assign_task
                    (school_id, title, description, priority, abb, has_image, start_date, is_live, expiry_date,
                     has_steps, room, created_by_assign_task_people_id, created_by_prime_id, is_closed, is_deleted,
                     is_expired, total_message_count, date_created, date_modified)
                 VALUES
                    (:sid, :title, :desc, :prio, :abb, 0, :sdt, 1, :edt, :has_steps, :room, NULL, :pid, 0, 0, 0, 0, NOW(6), NOW(6))'
            );
            $ins->execute([
                ':sid' => $schoolId,
                ':title' => $title,
                ':desc' => $description,
                ':prio' => $priority,
                ':abb' => $abb,
                ':sdt' => $startDt->format('Y-m-d H:i:s.u'),
                ':edt' => $dueDt->format('Y-m-d H:i:s.u'),
                ':has_steps' => $stepInputs !== [] ? 1 : 0,
                ':room' => $room,
                ':pid' => $primeId,
            ]);
            $taskId = (int) $this->pdo->lastInsertId();

            $creatorEmpId = $this->ensureEmployeeForPrimeUser($schoolId, $primeId, $session->activeSubRole ?? $role);
            $insPerson = $this->pdo->prepare(
                'INSERT INTO assign_task_people
                    (assign_task_id, employee_id, mute_by_user, is_creator, is_deleted, messages_read_count, date_created, date_modified)
                 VALUES
                    (:tid, :eid, 0, :creator, 0, 0, NOW(6), NOW(6))'
            );
            $insPerson->execute([':tid' => $taskId, ':eid' => $creatorEmpId, ':creator' => 1]);
            $creatorPeopleId = (int) $this->pdo->lastInsertId();

            $this->pdo->prepare('UPDATE assign_task SET created_by_assign_task_people_id = :cpid WHERE assign_task_id = :tid')
                ->execute([':cpid' => $creatorPeopleId, ':tid' => $taskId]);

            $seenEmpIds = [$creatorEmpId => true];
            foreach ($assigneePrimeIds as $assigneePid) {
                $empId = $this->ensureEmployeeForPrimeUser($schoolId, $assigneePid, null);
                if (isset($seenEmpIds[$empId])) {
                    continue;
                }
                $seenEmpIds[$empId] = true;
                $insPerson->execute([':tid' => $taskId, ':eid' => $empId, ':creator' => 0]);
            }

            if ($stepInputs !== []) {
                $insStep = $this->pdo->prepare(
                    'INSERT INTO assign_steps
                        (assign_task_id, step_number, step_title, is_step_completed, is_deleted,
                         completed_by_assign_task_people_id, date_completed, date_created, date_modified)
                     VALUES
                        (:tid, :snum, :stitle, :done, 0, :cbid, :cdat, NOW(6), NOW(6))'
                );
                foreach ($stepInputs as $idx => $st) {
                    $done = $st['is_completed'];
                    $insStep->bindValue(':tid', $taskId, PDO::PARAM_INT);
                    $insStep->bindValue(':snum', $idx + 1, PDO::PARAM_INT);
                    $insStep->bindValue(':stitle', substr($st['title'], 0, 150), PDO::PARAM_STR);
                    $insStep->bindValue(':done', $done ? 1 : 0, PDO::PARAM_INT);
                    $insStep->bindValue(':cbid', $done ? $creatorPeopleId : null, $done ? PDO::PARAM_INT : PDO::PARAM_NULL);
                    $insStep->bindValue(':cdat', $done ? (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format('Y-m-d H:i:s.u') : null, $done ? PDO::PARAM_STR : PDO::PARAM_NULL);
                    $insStep->execute();
                }
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return ['assignment' => $this->hydrateAssignmentRow($this->fetchAssignmentRowOrFail($taskId, $schoolId))];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateAssignment(AuthenticatedSession $session, int $taskId, array $body): array
    {
        $this->requireWorkflowWriter($session);
        $schoolId = $session->requireSchoolId();
        $existing = $this->fetchAssignmentRowOrFail($taskId, $schoolId);
        $this->assertCanModifyWorkItem($session, $existing, 'task');

        $title = array_key_exists('title', $body) && is_string($body['title']) ? trim($body['title']) : (string) $existing['title'];
        if ($title === '' || strlen($title) > 150) {
            throw new ValidationException(['title' => 'title must be 1..150 characters']);
        }
        $desc = array_key_exists('description', $body) && is_string($body['description'])
            ? trim($body['description'])
            : (string) $existing['description'];
        $priority = array_key_exists('priority', $body) && is_string($body['priority'])
            ? strtolower(trim($body['priority']))
            : (string) ($existing['priority'] ?? 'medium');
        if (!in_array($priority, self::VALID_PRIORITIES, true)) {
            throw new ValidationException(['priority' => 'priority must be low, medium, high, or urgent']);
        }
        $dueSql = (string) $existing['expiry_date'];
        if (array_key_exists('due_date', $body) || array_key_exists('expiry_date', $body)) {
            $dt = $this->parseDateTime($body['due_date'] ?? ($body['expiry_date'] ?? null));
            if ($dt !== null) {
                $dueSql = $dt->format('Y-m-d H:i:s.u');
            }
        }
        $isClosed = array_key_exists('is_closed', $body) ? (!empty($body['is_closed']) ? 1 : 0) : (int) ($existing['is_closed'] ?? 0);

        $this->pdo->prepare(
            'UPDATE assign_task
             SET title = :title,
                 description = :desc,
                 priority = :prio,
                 expiry_date = :edt,
                 is_closed = :closed,
                 date_modified = NOW(6)
             WHERE assign_task_id = :id AND school_id = :sid'
        )->execute([
            ':title' => $title,
            ':desc' => $desc,
            ':prio' => $priority,
            ':edt' => $dueSql,
            ':closed' => $isClosed,
            ':id' => $taskId,
            ':sid' => $schoolId,
        ]);

        if (array_key_exists('assignee_prime_ids', $body) || array_key_exists('assignees', $body)) {
            $assigneePrimeIds = $this->parsePrimeIdList($body['assignee_prime_ids'] ?? ($body['assignees'] ?? []));
            $this->pdo->prepare('UPDATE assign_task_people SET is_deleted = 1 WHERE assign_task_id = :tid AND (is_creator = 0 OR is_creator IS NULL)')
                ->execute([':tid' => $taskId]);
            foreach ($assigneePrimeIds as $pid) {
                $empId = $this->ensureEmployeeForPrimeUser($schoolId, $pid, null);
                $chk = $this->pdo->prepare('SELECT assign_task_people_id FROM assign_task_people WHERE assign_task_id = :tid AND employee_id = :eid LIMIT 1');
                $chk->execute([':tid' => $taskId, ':eid' => $empId]);
                $foundId = $chk->fetchColumn();
                if ($foundId !== false) {
                    $this->pdo->prepare('UPDATE assign_task_people SET is_deleted = 0, date_modified = NOW(6) WHERE assign_task_people_id = :id')
                        ->execute([':id' => (int) $foundId]);
                } else {
                    $this->pdo->prepare(
                        'INSERT INTO assign_task_people (assign_task_id, employee_id, mute_by_user, is_creator, is_deleted, messages_read_count, date_created, date_modified)
                         VALUES (:tid, :eid, 0, 0, 0, 0, NOW(6), NOW(6))'
                    )->execute([':tid' => $taskId, ':eid' => $empId]);
                }
            }
        }

        return ['assignment' => $this->hydrateAssignmentRow($this->fetchAssignmentRowOrFail($taskId, $schoolId))];
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteAssignment(AuthenticatedSession $session, int $taskId): array
    {
        $this->requireWorkflowWriter($session);
        $schoolId = $session->requireSchoolId();
        $existing = $this->fetchAssignmentRowOrFail($taskId, $schoolId);
        $this->assertCanModifyWorkItem($session, $existing, 'task');

        $this->pdo->prepare('UPDATE assign_task SET is_deleted = 1, date_modified = NOW(6) WHERE assign_task_id = :id AND school_id = :sid')
            ->execute([':id' => $taskId, ':sid' => $schoolId]);

        return ['deleted' => true, 'task_id' => $taskId];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function addAssignmentStep(AuthenticatedSession $session, int $taskId, array $body): array
    {
        $this->requireWorkflowWriter($session);
        $schoolId = $session->requireSchoolId();
        $this->fetchAssignmentRowOrFail($taskId, $schoolId);

        $stepTitle = is_string($body['step_title'] ?? ($body['title'] ?? null))
            ? trim((string) ($body['step_title'] ?? $body['title']))
            : '';
        if ($stepTitle === '' || strlen($stepTitle) > 150) {
            throw new ValidationException(['step_title' => 'step_title must be 1..150 characters']);
        }

        $maxStmt = $this->pdo->prepare('SELECT COALESCE(MAX(step_number), 0) FROM assign_steps WHERE assign_task_id = :tid AND (is_deleted = 0 OR is_deleted IS NULL)');
        $maxStmt->execute([':tid' => $taskId]);
        $stepNum = $this->toPositiveInt($body['step_number'] ?? null) ?? (((int) $maxStmt->fetchColumn()) + 1);

        $ins = $this->pdo->prepare(
            'INSERT INTO assign_steps
                (assign_task_id, step_number, step_title, is_step_completed, is_deleted,
                 completed_by_assign_task_people_id, date_completed, date_created, date_modified)
             VALUES
                (:tid, :snum, :stitle, 0, 0, NULL, NULL, NOW(6), NOW(6))'
        );
        $ins->execute([':tid' => $taskId, ':snum' => $stepNum, ':stitle' => $stepTitle]);
        $stepId = (int) $this->pdo->lastInsertId();

        $this->pdo->prepare('UPDATE assign_task SET has_steps = 1, date_modified = NOW(6) WHERE assign_task_id = :tid')
            ->execute([':tid' => $taskId]);

        $assignment = $this->hydrateAssignmentRow($this->fetchAssignmentRowOrFail($taskId, $schoolId));
        return [
            'step_id' => $stepId,
            'progress_percent' => $assignment['progress_percent'],
            'assignment' => $assignment,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateAssignmentStep(AuthenticatedSession $session, int $taskId, int $stepId, array $body): array
    {
        $role = $this->requireWorkflowWriter($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $this->fetchAssignmentRowOrFail($taskId, $schoolId);

        $stepStmt = $this->pdo->prepare(
            'SELECT * FROM assign_steps WHERE assign_step_id = :sid AND assign_task_id = :tid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
        );
        $stepStmt->execute([':sid' => $stepId, ':tid' => $taskId]);
        $stepRow = $stepStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($stepRow)) {
            throw new NotFoundException('Assignment step not found');
        }

        $isCompleted = array_key_exists('is_completed', $body)
            ? (bool) $body['is_completed']
            : ((int) $stepRow['is_step_completed'] === 1);
        $stepTitle = array_key_exists('step_title', $body) && is_string($body['step_title']) && trim($body['step_title']) !== ''
            ? substr(trim($body['step_title']), 0, 150)
            : (string) $stepRow['step_title'];

        $peopleId = null;
        if ($isCompleted) {
            $empId = $this->ensureEmployeeForPrimeUser($schoolId, $primeId, $session->activeSubRole ?? $role);
            $pStmt = $this->pdo->prepare('SELECT assign_task_people_id FROM assign_task_people WHERE assign_task_id = :tid AND employee_id = :eid LIMIT 1');
            $pStmt->execute([':tid' => $taskId, ':eid' => $empId]);
            $foundPid = $pStmt->fetchColumn();
            if ($foundPid !== false) {
                $peopleId = (int) $foundPid;
            } else {
                $this->pdo->prepare(
                    'INSERT INTO assign_task_people (assign_task_id, employee_id, mute_by_user, is_creator, is_deleted, messages_read_count, date_created, date_modified)
                     VALUES (:tid, :eid, 0, 0, 0, 0, NOW(6), NOW(6))'
                )->execute([':tid' => $taskId, ':eid' => $empId]);
                $peopleId = (int) $this->pdo->lastInsertId();
            }
        }

        $upd = $this->pdo->prepare(
            'UPDATE assign_steps
             SET step_title = :stitle,
                 is_step_completed = :done,
                 completed_by_assign_task_people_id = :cbid,
                 date_completed = :cdat,
                 date_modified = NOW(6)
             WHERE assign_step_id = :sid AND assign_task_id = :tid'
        );
        $upd->bindValue(':stitle', $stepTitle, PDO::PARAM_STR);
        $upd->bindValue(':done', $isCompleted ? 1 : 0, PDO::PARAM_INT);
        $upd->bindValue(':cbid', $peopleId, $peopleId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $upd->bindValue(
            ':cdat',
            $isCompleted ? (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format('Y-m-d H:i:s.u') : null,
            $isCompleted ? PDO::PARAM_STR : PDO::PARAM_NULL
        );
        $upd->bindValue(':sid', $stepId, PDO::PARAM_INT);
        $upd->bindValue(':tid', $taskId, PDO::PARAM_INT);
        $upd->execute();

        $assignment = $this->hydrateAssignmentRow($this->fetchAssignmentRowOrFail($taskId, $schoolId));
        return [
            'step_id' => $stepId,
            'is_completed' => $isCompleted,
            'progress_percent' => $assignment['progress_percent'],
            'assignment' => $assignment,
        ];
    }

    // -------------------------------------------------------------------------
    // Multi-Step Project Plans (`/api/v1/workflows/plans*`)
    // -------------------------------------------------------------------------

    /**
     * @return array<string, mixed>
     */
    public function listPlans(AuthenticatedSession $session): array
    {
        $this->requireWorkflowReader($session);
        $schoolId = $session->requireSchoolId();

        $stmt = $this->pdo->prepare(
            'SELECT * FROM plan
             WHERE school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY plan_id DESC'
        );
        $stmt->execute([':sid' => $schoolId]);

        $plans = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $plans[] = $this->hydratePlanRow($r);
        }

        return [
            'school_id' => $schoolId,
            'plans' => $plans,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createPlan(AuthenticatedSession $session, array $body): array
    {
        $role = $this->requireWorkflowWriter($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) && trim($body['description']) !== ''
            ? trim($body['description'])
            : $title;
        $priority = is_string($body['priority'] ?? null) && trim($body['priority']) !== ''
            ? strtolower(trim($body['priority']))
            : 'medium';
        $dueDt = $this->parseDateTime($body['due_date'] ?? ($body['expiry_date'] ?? null))
            ?? new DateTimeImmutable('+30 days', new DateTimeZone('UTC'));
        $startDt = $this->parseDateTime($body['start_date'] ?? null)
            ?? new DateTimeImmutable('now', new DateTimeZone('UTC'));
        $assigneePrimeIds = $this->parsePrimeIdList($body['assignee_prime_ids'] ?? ($body['assignees'] ?? []));
        $stepInputs = $this->parseStepInputList($body['steps'] ?? []);

        $errors = [];
        if ($title === '' || strlen($title) > 255) {
            $errors['title'] = 'title must be 1..255 characters';
        }
        if (!in_array($priority, self::VALID_PRIORITIES, true)) {
            $errors['priority'] = 'priority must be low, medium, high, or urgent';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        $abb = strtoupper(substr(preg_replace('/[^A-Za-z0-9]/', '', $title) ?: 'PLN', 0, 3));
        $room = 'plan-room-' . $schoolId . '-' . bin2hex(random_bytes(4));

        $this->pdo->beginTransaction();
        try {
            $ins = $this->pdo->prepare(
                'INSERT INTO plan
                    (school_id, title, description, priority, abb, has_image, start_date, expiry_date, is_live,
                     has_steps, room, created_by_plan_people_id, created_by_prime_id, is_closed, is_deleted,
                     is_expired, total_message_count, date_created, date_modified)
                 VALUES
                    (:sid, :title, :desc, :prio, :abb, 0, :sdt, :edt, 1, :has_steps, :room, NULL, :pid, 0, 0, 0, 0, NOW(6), NOW(6))'
            );
            $ins->execute([
                ':sid' => $schoolId,
                ':title' => $title,
                ':desc' => $description,
                ':prio' => $priority,
                ':abb' => $abb,
                ':sdt' => $startDt->format('Y-m-d H:i:s.u'),
                ':edt' => $dueDt->format('Y-m-d H:i:s.u'),
                ':has_steps' => $stepInputs !== [] ? 1 : 0,
                ':room' => $room,
                ':pid' => $primeId,
            ]);
            $planId = (int) $this->pdo->lastInsertId();

            $creatorEmpId = $this->ensureEmployeeForPrimeUser($schoolId, $primeId, $session->activeSubRole ?? $role);
            $insPerson = $this->pdo->prepare(
                'INSERT INTO plan_people
                    (plan_id, employee_id, mute_by_user, is_creator, is_deleted, message_read_count, date_created, date_modified)
                 VALUES
                    (:plid, :eid, 0, :creator, 0, 0, NOW(6), NOW(6))'
            );
            $insPerson->execute([':plid' => $planId, ':eid' => $creatorEmpId, ':creator' => 1]);
            $creatorPeopleId = (int) $this->pdo->lastInsertId();

            $this->pdo->prepare('UPDATE plan SET created_by_plan_people_id = :cpid WHERE plan_id = :plid')
                ->execute([':cpid' => $creatorPeopleId, ':plid' => $planId]);

            $seenEmpIds = [$creatorEmpId => true];
            foreach ($assigneePrimeIds as $assigneePid) {
                $empId = $this->ensureEmployeeForPrimeUser($schoolId, $assigneePid, null);
                if (isset($seenEmpIds[$empId])) {
                    continue;
                }
                $seenEmpIds[$empId] = true;
                $insPerson->execute([':plid' => $planId, ':eid' => $empId, ':creator' => 0]);
            }

            if ($stepInputs !== []) {
                $insStep = $this->pdo->prepare(
                    'INSERT INTO plan_steps
                        (plan_id, step_number, step_title, is_step_completed, is_deleted,
                         completed_by_plan_people_id, date_completed, date_created, date_modified,
                         created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type)
                     VALUES
                        (:plid, :snum, :stitle, :done, 0, :cbid, :cdat, NOW(6), NOW(6), :pid, :aid, :role)'
                );
                foreach ($stepInputs as $idx => $st) {
                    $done = $st['is_completed'];
                    $insStep->bindValue(':plid', $planId, PDO::PARAM_INT);
                    $insStep->bindValue(':snum', $idx + 1, PDO::PARAM_INT);
                    $insStep->bindValue(':stitle', substr($st['title'], 0, 255), PDO::PARAM_STR);
                    $insStep->bindValue(':done', $done ? 1 : 0, PDO::PARAM_INT);
                    $insStep->bindValue(':cbid', $done ? $creatorPeopleId : null, $done ? PDO::PARAM_INT : PDO::PARAM_NULL);
                    $insStep->bindValue(':cdat', $done ? (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format('Y-m-d H:i:s.u') : null, $done ? PDO::PARAM_STR : PDO::PARAM_NULL);
                    $insStep->bindValue(':pid', $primeId, PDO::PARAM_INT);
                    $insStep->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                    $insStep->bindValue(':role', $session->activeSubRole ?? $role, PDO::PARAM_STR);
                    $insStep->execute();
                }
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return ['plan' => $this->hydratePlanRow($this->fetchPlanRowOrFail($planId, $schoolId))];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updatePlan(AuthenticatedSession $session, int $planId, array $body): array
    {
        $this->requireWorkflowWriter($session);
        $schoolId = $session->requireSchoolId();
        $existing = $this->fetchPlanRowOrFail($planId, $schoolId);
        $this->assertCanModifyWorkItem($session, $existing, 'project');

        $title = array_key_exists('title', $body) && is_string($body['title']) ? trim($body['title']) : (string) $existing['title'];
        if ($title === '' || strlen($title) > 255) {
            throw new ValidationException(['title' => 'title must be 1..255 characters']);
        }
        $desc = array_key_exists('description', $body) && is_string($body['description'])
            ? trim($body['description'])
            : (string) $existing['description'];
        $priority = array_key_exists('priority', $body) && is_string($body['priority'])
            ? strtolower(trim($body['priority']))
            : (string) ($existing['priority'] ?? 'medium');
        if (!in_array($priority, self::VALID_PRIORITIES, true)) {
            throw new ValidationException(['priority' => 'priority must be low, medium, high, or urgent']);
        }
        $dueSql = (string) $existing['expiry_date'];
        if (array_key_exists('due_date', $body) || array_key_exists('expiry_date', $body)) {
            $dt = $this->parseDateTime($body['due_date'] ?? ($body['expiry_date'] ?? null));
            if ($dt !== null) {
                $dueSql = $dt->format('Y-m-d H:i:s.u');
            }
        }
        $isClosed = array_key_exists('is_closed', $body) ? (!empty($body['is_closed']) ? 1 : 0) : (int) ($existing['is_closed'] ?? 0);

        $this->pdo->prepare(
            'UPDATE plan
             SET title = :title,
                 description = :desc,
                 priority = :prio,
                 expiry_date = :edt,
                 is_closed = :closed,
                 date_modified = NOW(6)
             WHERE plan_id = :id AND school_id = :sid'
        )->execute([
            ':title' => $title,
            ':desc' => $desc,
            ':prio' => $priority,
            ':edt' => $dueSql,
            ':closed' => $isClosed,
            ':id' => $planId,
            ':sid' => $schoolId,
        ]);

        return ['plan' => $this->hydratePlanRow($this->fetchPlanRowOrFail($planId, $schoolId))];
    }

    /**
     * @return array<string, mixed>
     */
    public function deletePlan(AuthenticatedSession $session, int $planId): array
    {
        $this->requireWorkflowWriter($session);
        $schoolId = $session->requireSchoolId();
        $existing = $this->fetchPlanRowOrFail($planId, $schoolId);
        $this->assertCanModifyWorkItem($session, $existing, 'project');

        $this->pdo->prepare('UPDATE plan SET is_deleted = 1, date_modified = NOW(6) WHERE plan_id = :id AND school_id = :sid')
            ->execute([':id' => $planId, ':sid' => $schoolId]);

        return ['deleted' => true, 'plan_id' => $planId];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function addPlanStep(AuthenticatedSession $session, int $planId, array $body): array
    {
        $role = $this->requireWorkflowWriter($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);
        $this->fetchPlanRowOrFail($planId, $schoolId);

        $stepTitle = is_string($body['step_title'] ?? ($body['title'] ?? null))
            ? trim((string) ($body['step_title'] ?? $body['title']))
            : '';
        if ($stepTitle === '' || strlen($stepTitle) > 255) {
            throw new ValidationException(['step_title' => 'step_title must be 1..255 characters']);
        }

        $maxStmt = $this->pdo->prepare('SELECT COALESCE(MAX(step_number), 0) FROM plan_steps WHERE plan_id = :plid AND (is_deleted = 0 OR is_deleted IS NULL)');
        $maxStmt->execute([':plid' => $planId]);
        $stepNum = $this->toPositiveInt($body['step_number'] ?? null) ?? (((int) $maxStmt->fetchColumn()) + 1);

        $ins = $this->pdo->prepare(
            'INSERT INTO plan_steps
                (plan_id, step_number, step_title, is_step_completed, is_deleted,
                 completed_by_plan_people_id, date_completed, date_created, date_modified,
                 created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type)
             VALUES
                (:plid, :snum, :stitle, 0, 0, NULL, NULL, NOW(6), NOW(6), :pid, :aid, :role)'
        );
        $ins->bindValue(':plid', $planId, PDO::PARAM_INT);
        $ins->bindValue(':snum', $stepNum, PDO::PARAM_INT);
        $ins->bindValue(':stitle', $stepTitle, PDO::PARAM_STR);
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':role', $session->activeSubRole ?? $role, PDO::PARAM_STR);
        $ins->execute();
        $stepId = (int) $this->pdo->lastInsertId();

        $this->pdo->prepare('UPDATE plan SET has_steps = 1, date_modified = NOW(6) WHERE plan_id = :plid')
            ->execute([':plid' => $planId]);

        $plan = $this->hydratePlanRow($this->fetchPlanRowOrFail($planId, $schoolId));
        return [
            'step_id' => $stepId,
            'progress_percent' => $plan['progress_percent'],
            'plan' => $plan,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updatePlanStep(AuthenticatedSession $session, int $planId, int $stepId, array $body): array
    {
        $role = $this->requireWorkflowWriter($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $this->fetchPlanRowOrFail($planId, $schoolId);

        $stepStmt = $this->pdo->prepare(
            'SELECT * FROM plan_steps WHERE plan_step_id = :sid AND plan_id = :plid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
        );
        $stepStmt->execute([':sid' => $stepId, ':plid' => $planId]);
        $stepRow = $stepStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($stepRow)) {
            throw new NotFoundException('Plan step not found');
        }

        $isCompleted = array_key_exists('is_completed', $body)
            ? (bool) $body['is_completed']
            : ((int) ($stepRow['is_step_completed'] ?? 0) === 1);
        $stepTitle = array_key_exists('step_title', $body) && is_string($body['step_title']) && trim($body['step_title']) !== ''
            ? substr(trim($body['step_title']), 0, 255)
            : (string) ($stepRow['step_title'] ?? '');

        $peopleId = null;
        if ($isCompleted) {
            $empId = $this->ensureEmployeeForPrimeUser($schoolId, $primeId, $session->activeSubRole ?? $role);
            $pStmt = $this->pdo->prepare('SELECT plan_people_id FROM plan_people WHERE plan_id = :plid AND employee_id = :eid LIMIT 1');
            $pStmt->execute([':plid' => $planId, ':eid' => $empId]);
            $foundPid = $pStmt->fetchColumn();
            if ($foundPid !== false) {
                $peopleId = (int) $foundPid;
            } else {
                $this->pdo->prepare(
                    'INSERT INTO plan_people (plan_id, employee_id, mute_by_user, is_creator, is_deleted, message_read_count, date_created, date_modified)
                     VALUES (:plid, :eid, 0, 0, 0, 0, NOW(6), NOW(6))'
                )->execute([':plid' => $planId, ':eid' => $empId]);
                $peopleId = (int) $this->pdo->lastInsertId();
            }
        }

        $upd = $this->pdo->prepare(
            'UPDATE plan_steps
             SET step_title = :stitle,
                 is_step_completed = :done,
                 completed_by_plan_people_id = :cbid,
                 date_completed = :cdat,
                 date_modified = NOW(6)
             WHERE plan_step_id = :sid AND plan_id = :plid'
        );
        $upd->bindValue(':stitle', $stepTitle, PDO::PARAM_STR);
        $upd->bindValue(':done', $isCompleted ? 1 : 0, PDO::PARAM_INT);
        $upd->bindValue(':cbid', $peopleId, $peopleId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $upd->bindValue(
            ':cdat',
            $isCompleted ? (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format('Y-m-d H:i:s.u') : null,
            $isCompleted ? PDO::PARAM_STR : PDO::PARAM_NULL
        );
        $upd->bindValue(':sid', $stepId, PDO::PARAM_INT);
        $upd->bindValue(':plid', $planId, PDO::PARAM_INT);
        $upd->execute();

        $plan = $this->hydratePlanRow($this->fetchPlanRowOrFail($planId, $schoolId));
        return [
            'step_id' => $stepId,
            'is_completed' => $isCompleted,
            'progress_percent' => $plan['progress_percent'],
            'plan' => $plan,
        ];
    }

    /**
     * Staff Roster & Unassigned Workload (`GET /api/v1/workflows/staff-workload`).
     *
     * @return array<string, mixed>
     */
    public function getStaffWorkload(AuthenticatedSession $session): array
    {
        $this->requireWorkflowReader($session);
        $schoolId = $session->requireSchoolId();

        // Count active non-creator assignments & plans per employee_id
        $assignCntStmt = $this->pdo->prepare(
            'SELECT atp.employee_id, COUNT(DISTINCT atp.assign_task_id) AS cnt
             FROM assign_task_people atp
             INNER JOIN assign_task at ON at.assign_task_id = atp.assign_task_id
             WHERE at.school_id = :sid
               AND (at.is_deleted = 0 OR at.is_deleted IS NULL)
               AND (at.is_closed = 0 OR at.is_closed IS NULL)
               AND (atp.is_deleted = 0 OR atp.is_deleted IS NULL)
               AND (COALESCE(atp.is_creator, 0) = 0)
             GROUP BY atp.employee_id'
        );
        $assignCntStmt->execute([':sid' => $schoolId]);
        $assignCounts = [];
        foreach ($assignCntStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $assignCounts[(int) $r['employee_id']] = (int) $r['cnt'];
        }

        $planCntStmt = $this->pdo->prepare(
            'SELECT pp.employee_id, COUNT(DISTINCT pp.plan_id) AS cnt
             FROM plan_people pp
             INNER JOIN plan p ON p.plan_id = pp.plan_id
             WHERE p.school_id = :sid
               AND (p.is_deleted = 0 OR p.is_deleted IS NULL)
               AND (p.is_closed = 0 OR p.is_closed IS NULL)
               AND (pp.is_deleted = 0 OR pp.is_deleted IS NULL)
               AND (COALESCE(pp.is_creator, 0) = 0)
             GROUP BY pp.employee_id'
        );
        $planCntStmt->execute([':sid' => $schoolId]);
        $planCounts = [];
        foreach ($planCntStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $planCounts[(int) $r['employee_id']] = (int) $r['cnt'];
        }

        // Gather active teachers & back-office staff (StaffTypeA/B/C/D)
        $rosterStmt = $this->pdo->prepare(
            'SELECT e.employee_id, e.employee_reg_id, e.user_prime_id, e.user_sub_account_type,
                    pu.default_account_type,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS full_name,
                    COALESCE(pt.teacher_job_title, ps.staff_job_title, "Faculty / Campus Staff") AS job_title
             FROM employees e
             INNER JOIN prime_users pu ON pu.user_prime_id = e.user_prime_id
             LEFT JOIN prime_teachers pt ON pt.prime_id = e.user_prime_id AND pt.school_id = e.school_id AND (pt.is_deleted = 0 OR pt.is_deleted IS NULL)
             LEFT JOIN prime_staff ps ON ps.prime_id = e.user_prime_id AND ps.school_id = e.school_id AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)
             WHERE e.school_id = :sid
               AND (e.is_deleted = 0 OR e.is_deleted IS NULL)
               AND (pu.is_deleted = 0 OR pu.is_deleted IS NULL)
             ORDER BY e.employee_id ASC'
        );
        $rosterStmt->execute([':sid' => $schoolId]);

        $staffList = [];
        $unassignedList = [];
        foreach ($rosterStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $subRole = (string) ($r['user_sub_account_type'] ?? $r['default_account_type'] ?? 'staff');
            if ($subRole === 'principal') {
                continue;
            }
            $empId = (int) $r['employee_id'];
            $aCnt = $assignCounts[$empId] ?? 0;
            $pCnt = $planCounts[$empId] ?? 0;
            $activeTasks = $aCnt + $pCnt;
            $isUnassigned = $activeTasks === 0;

            $entry = [
                'employee_id' => $empId,
                'employee_reg_id' => (string) $r['employee_reg_id'],
                'prime_id' => (int) $r['user_prime_id'],
                'name' => trim((string) ($r['full_name'] ?? '')),
                'role' => (string) ($r['default_account_type'] ?? 'staff'),
                'sub_role' => $subRole,
                'job_title' => (string) $r['job_title'],
                'active_assignments' => $aCnt,
                'active_plans' => $pCnt,
                'active_tasks' => $activeTasks,
                'is_unassigned' => $isUnassigned,
            ];
            $staffList[] = $entry;
            if ($isUnassigned) {
                $unassignedList[] = $entry;
            }
        }

        return [
            'school_id' => $schoolId,
            'summary' => [
                'total_staff' => count($staffList),
                'assigned_count' => count($staffList) - count($unassignedList),
                'unassigned_count' => count($unassignedList),
            ],
            'staff' => $staffList,
            'unassigned_staff' => $unassignedList,
        ];
    }

    // =========================================================================
    // S3.5 — 6-TAB TEACHER VACANCIES & 5-TAB CANDIDATE APPLICATION PORTAL
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function listVacancies(AuthenticatedSession $session, ?int $querySchoolId, ?string $roleType, ?bool $isOpen): array
    {
        $this->assertAdultRole($session, 'hiring listings');
        $schoolId = $querySchoolId ?? $session->activeSchoolId;

        if ($roleType !== null && $roleType !== '' && !in_array($roleType, self::VALID_VACANCY_ROLES, true)) {
            throw new ValidationException(['role_type' => 'role_type must be teacher, tutor, or staff']);
        }

        $sql = 'SELECT v.*, COALESCE(s.subject_title, "") AS subject_title,
                       COALESCE(gs.title, "") AS school_title
                FROM vacancy v
                LEFT JOIN subjects s ON s.subject_id = v.subject_id
                LEFT JOIN prime_schools ps ON ps.school_id = v.school_id
                LEFT JOIN guest_schools gs ON gs.guest_school_id = ps.guest_school_id
                WHERE (v.is_deleted = 0 OR v.is_deleted IS NULL)';
        $params = [];
        if ($schoolId !== null && $schoolId > 0) {
            $sql .= ' AND v.school_id = :sid';
            $params[':sid'] = $schoolId;
        }
        if ($roleType !== null && $roleType !== '') {
            $sql .= ' AND v.role_type = :rtype';
            $params[':rtype'] = $roleType;
        }
        if ($isOpen !== null) {
            $sql .= $isOpen ? ' AND (v.is_closed = 0 OR v.is_closed IS NULL)' : ' AND v.is_closed = 1';
        }
        $sql .= ' ORDER BY v.vacancy_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $vacancies = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $vacancies[] = $this->mapVacancyRow($r);
        }

        return [
            'school_id' => $schoolId,
            'vacancies' => $vacancies,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createVacancy(AuthenticatedSession $session, array $body): array
    {
        $roleType = is_string($body['role_type'] ?? null) ? strtolower(trim($body['role_type'])) : 'teacher';
        if (!in_array($roleType, self::VALID_VACANCY_ROLES, true)) {
            throw new ValidationException(['role_type' => 'role_type must be teacher, tutor, or staff']);
        }

        $role = $this->requireVacancyManager($session, $roleType === 'tutor');
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';
        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $employmentType = is_string($body['employment_type'] ?? null) && trim($body['employment_type']) !== ''
            ? strtolower(trim($body['employment_type']))
            : ($roleType === 'tutor' ? 'visiting_tutor' : 'full_time');
        $experienceYears = $this->toNonNegativeInt($body['experience_years'] ?? 0) ?? 0;
        $salaryRange = is_string($body['salary_range'] ?? null) && trim($body['salary_range']) !== ''
            ? trim($body['salary_range'])
            : null;
        $isOpen = array_key_exists('is_open', $body) ? !empty($body['is_open']) : true;

        $errors = [];
        if ($title === '' || strlen($title) > 255) {
            $errors['title'] = 'title must be 1..255 characters';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        [$streamId, $courseId, $courseYearId] = $this->resolveCurriculumAncestorsForSubject($subjectId);

        $this->pdo->beginTransaction();
        try {
            $ins = $this->pdo->prepare(
                'INSERT INTO vacancy
                    (school_id, type, role_type, employment_type, title, description,
                     stream_id, course_id, course_year_id, subject_id,
                     salary_range, exp_years_min, exp_years_max, experience_years,
                     is_deleted, is_closed, number_of_applicants, created_by_prime_id,
                     date_created, date_modified)
                 VALUES
                    (:sid, :vtype, :rtype, :etype, :title, :desc,
                     :stid, :cid, :cyid, :subid,
                     :srange, :expmin, :expmax, :exp,
                     0, :closed, 0, :pid,
                     NOW(6), NOW(6))'
            );
            $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $ins->bindValue(':vtype', $role === 'guardian' ? 'guardian_tutor' : 'school', PDO::PARAM_STR);
            $ins->bindValue(':rtype', $roleType, PDO::PARAM_STR);
            $ins->bindValue(':etype', substr($employmentType, 0, 64), PDO::PARAM_STR);
            $ins->bindValue(':title', $title, PDO::PARAM_STR);
            $ins->bindValue(':desc', $description, PDO::PARAM_STR);
            $ins->bindValue(':stid', $streamId, $streamId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':cid', $courseId, $courseId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':cyid', $courseYearId, $courseYearId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':subid', $subjectId, $subjectId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':srange', $salaryRange !== null ? substr($salaryRange, 0, 120) : null, $salaryRange === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $ins->bindValue(':expmin', $experienceYears, PDO::PARAM_INT);
            $ins->bindValue(':expmax', $experienceYears + 3, PDO::PARAM_INT);
            $ins->bindValue(':exp', $experienceYears, PDO::PARAM_INT);
            $ins->bindValue(':closed', $isOpen ? 0 : 1, PDO::PARAM_INT);
            $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $ins->execute();
            $vacancyId = (int) $this->pdo->lastInsertId();

            if ($role === 'guardian' && $actorEntityId !== null) {
                $this->pdo->prepare('INSERT INTO vacancy_prime_guardian (vacancy_id, created_by_guardian_id) VALUES (:vid, :gid)')
                    ->execute([':vid' => $vacancyId, ':gid' => $actorEntityId]);
            } else {
                $vps = $this->pdo->prepare(
                    'INSERT INTO vacancy_prime_school
                        (vacancy_id, prime_school_id, created_by_user_prime_id, created_by_user_account_id,
                         created_by_user_sub_account_type, closed_by_user_prime_id, date_created, date_modified)
                     VALUES
                        (:vid, :sid, :pid, :aid, :sub, NULL, NOW(6), NOW(6))'
                );
                $vps->bindValue(':vid', $vacancyId, PDO::PARAM_INT);
                $vps->bindValue(':sid', $schoolId, PDO::PARAM_INT);
                $vps->bindValue(':pid', $primeId, PDO::PARAM_INT);
                $vps->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $vps->bindValue(':sub', $session->activeSubRole ?? $role, PDO::PARAM_STR);
                $vps->execute();
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return ['vacancy' => $this->mapVacancyRow($this->fetchVacancyOrFail($vacancyId, $schoolId))];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateVacancy(AuthenticatedSession $session, int $vacancyId, array $body): array
    {
        $this->requireVacancyManager($session, true);
        $schoolId = $session->requireSchoolId();
        $existing = $this->fetchVacancyOrFail($vacancyId, $schoolId);

        $title = array_key_exists('title', $body) && is_string($body['title']) ? trim($body['title']) : (string) $existing['title'];
        if ($title === '' || strlen($title) > 255) {
            throw new ValidationException(['title' => 'title must be 1..255 characters']);
        }
        $desc = array_key_exists('description', $body) && is_string($body['description'])
            ? trim($body['description'])
            : (string) ($existing['description'] ?? '');
        $roleType = array_key_exists('role_type', $body) && is_string($body['role_type'])
            ? strtolower(trim($body['role_type']))
            : (string) ($existing['role_type'] ?? 'teacher');
        if (!in_array($roleType, self::VALID_VACANCY_ROLES, true)) {
            throw new ValidationException(['role_type' => 'role_type must be teacher, tutor, or staff']);
        }
        $empType = array_key_exists('employment_type', $body) && is_string($body['employment_type'])
            ? strtolower(trim($body['employment_type']))
            : (string) ($existing['employment_type'] ?? 'full_time');
        $expYears = array_key_exists('experience_years', $body)
            ? ($this->toNonNegativeInt($body['experience_years']) ?? 0)
            : (int) ($existing['experience_years'] ?? 0);
        $salaryRange = array_key_exists('salary_range', $body)
            ? (is_string($body['salary_range']) && trim($body['salary_range']) !== '' ? trim($body['salary_range']) : null)
            : (is_string($existing['salary_range'] ?? null) ? $existing['salary_range'] : null);
        $isOpen = array_key_exists('is_open', $body)
            ? !empty($body['is_open'])
            : ((int) ($existing['is_closed'] ?? 0) === 0);

        $upd = $this->pdo->prepare(
            'UPDATE vacancy
             SET title = :title,
                 description = :desc,
                 role_type = :rtype,
                 employment_type = :etype,
                 experience_years = :exp,
                 salary_range = :srange,
                 is_closed = :closed,
                 date_modified = NOW(6)
             WHERE vacancy_id = :id'
        );
        $upd->bindValue(':title', $title, PDO::PARAM_STR);
        $upd->bindValue(':desc', $desc, PDO::PARAM_STR);
        $upd->bindValue(':rtype', $roleType, PDO::PARAM_STR);
        $upd->bindValue(':etype', substr($empType, 0, 64), PDO::PARAM_STR);
        $upd->bindValue(':exp', $expYears, PDO::PARAM_INT);
        $upd->bindValue(':srange', $salaryRange !== null ? substr($salaryRange, 0, 120) : null, $salaryRange === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $upd->bindValue(':closed', $isOpen ? 0 : 1, PDO::PARAM_INT);
        $upd->bindValue(':id', $vacancyId, PDO::PARAM_INT);
        $upd->execute();

        return ['vacancy' => $this->mapVacancyRow($this->fetchVacancyOrFail($vacancyId, $schoolId))];
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteVacancy(AuthenticatedSession $session, int $vacancyId): array
    {
        $this->requireVacancyManager($session, true);
        $schoolId = $session->requireSchoolId();
        $this->fetchVacancyOrFail($vacancyId, $schoolId);

        $this->pdo->prepare('UPDATE vacancy SET is_deleted = 1, date_modified = NOW(6) WHERE vacancy_id = :id')
            ->execute([':id' => $vacancyId]);

        return ['deleted' => true, 'vacancy_id' => $vacancyId];
    }

    /**
     * `GET /api/v1/vacancies/replies`
     *
     * @return array<string, mixed>
     */
    public function listVacancyReplies(AuthenticatedSession $session, ?int $vacancyId, ?string $statusFilter): array
    {
        $this->requireVacancyManager($session, false, allowTrusteeRead: true);
        $schoolId = $session->requireSchoolId();

        if ($statusFilter !== null && $statusFilter !== '' && !in_array($statusFilter, self::VALID_REPLY_STATUSES, true)) {
            throw new ValidationException(['status' => 'Invalid application status filter']);
        }

        $sql = 'SELECT vr.*, v.title AS vacancy_title, v.role_type, v.school_id,
                       u.name AS candidate_name, u.email AS candidate_email, u.phone AS candidate_phone,
                       jp.highest_qualification, jp.exp AS candidate_exp, jp.bio AS candidate_bio,
                       vs.interview_date, vs.interview_time
                FROM vacancy_replies vr
                INNER JOIN vacancy v ON v.vacancy_id = vr.vacancy_id
                INNER JOIN users u ON u.user_id = vr.candidate_user_id
                LEFT JOIN job_profile jp ON jp.user_id = vr.candidate_user_id
                LEFT JOIN vacancy_shortlisted vs ON vs.vacancy_reply_id = vr.vacancy_reply_id AND (vs.is_deleted = 0 OR vs.is_deleted IS NULL)
                WHERE v.school_id = :sid
                  AND (v.is_deleted = 0 OR v.is_deleted IS NULL)
                  AND (vr.is_deleted = 0 OR vr.is_deleted IS NULL)';
        $params = [':sid' => $schoolId];
        if ($vacancyId !== null) {
            $sql .= ' AND vr.vacancy_id = :vid';
            $params[':vid'] = $vacancyId;
        }
        if ($statusFilter !== null && $statusFilter !== '') {
            $sql .= ' AND vr.application_status = :st';
            $params[':st'] = $statusFilter;
        }
        $sql .= ' ORDER BY vr.vacancy_reply_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $replies = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $replies[] = $this->mapVacancyReplyRow($r);
        }

        return [
            'school_id' => $schoolId,
            'replies' => $replies,
        ];
    }

    /**
     * `POST /api/v1/vacancies/{vacancy_id}/apply`
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function applyToVacancy(AuthenticatedSession $session, int $vacancyId, array $body): array
    {
        $role = $this->assertAdultRole($session, 'job applications');
        if (
            in_array($role, ['school_admin', 'principal', 'main_admin'], true)
            || ($role === 'staff' && $session->activeSubRole === 'staff_type_b')
        ) {
            $vacCheck = $this->fetchVacancyOrFail($vacancyId, null);
            if ($session->activeSchoolId !== null && (int) ($vacCheck['school_id'] ?? 0) === $session->activeSchoolId) {
                throw new ForbiddenException('forbidden_self_apply', 'Hiring managers and administrators cannot apply to openings in their own school');
            }
        }

        $vac = $this->fetchVacancyOrFail($vacancyId, null);
        if ((int) ($vac['is_closed'] ?? 0) === 1) {
            throw new ValidationException(['vacancy_id' => 'This vacancy is closed for new applications']);
        }

        $coverNote = is_string($body['cover_note'] ?? null) ? trim($body['cover_note']) : '';
        if ($coverNote === '') {
            throw new ValidationException(['cover_note' => 'cover_note is required']);
        }

        $resumeDocId = $this->toPositiveInt($body['resume_document_id'] ?? null);
        if ($resumeDocId === null) {
            $jpStmt = $this->pdo->prepare('SELECT resume_document_id FROM job_profile WHERE user_id = :uid LIMIT 1');
            $jpStmt->execute([':uid' => $session->userId]);
            $jpDoc = $jpStmt->fetchColumn();
            if ($jpDoc !== false && $jpDoc !== null) {
                $resumeDocId = (int) $jpDoc;
            }
        }
        if ($resumeDocId !== null) {
            $this->assertValidResumeDocument($session, $resumeDocId);
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO vacancy_replies
                (vacancy_id, candidate_user_id, cover_note, resume_document_id, application_status,
                 is_deleted, is_shortlisted, is_rejected, date_created, date_modified)
             VALUES
                (:vid, :uid, :note, :rdoc, "applied", 0, 0, 0, NOW(6), NOW(6))
             ON DUPLICATE KEY UPDATE
                cover_note = VALUES(cover_note),
                resume_document_id = COALESCE(VALUES(resume_document_id), resume_document_id),
                is_deleted = 0,
                date_modified = NOW(6)'
        );
        $ins->bindValue(':vid', $vacancyId, PDO::PARAM_INT);
        $ins->bindValue(':uid', $session->userId, PDO::PARAM_INT);
        $ins->bindValue(':note', $coverNote, PDO::PARAM_STR);
        $ins->bindValue(':rdoc', $resumeDocId, $resumeDocId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->execute();

        $cntStmt = $this->pdo->prepare('SELECT COUNT(*) FROM vacancy_replies WHERE vacancy_id = :vid AND (is_deleted = 0 OR is_deleted IS NULL)');
        $cntStmt->execute([':vid' => $vacancyId]);
        $this->pdo->prepare('UPDATE vacancy SET number_of_applicants = :cnt, date_modified = NOW(6) WHERE vacancy_id = :vid')
            ->execute([':cnt' => (int) $cntStmt->fetchColumn(), ':vid' => $vacancyId]);

        $replyStmt = $this->pdo->prepare(
            'SELECT vr.*, v.title AS vacancy_title, v.role_type, v.school_id,
                    u.name AS candidate_name, u.email AS candidate_email, u.phone AS candidate_phone,
                    jp.highest_qualification, jp.exp AS candidate_exp, jp.bio AS candidate_bio,
                    vs.interview_date, vs.interview_time
             FROM vacancy_replies vr
             INNER JOIN vacancy v ON v.vacancy_id = vr.vacancy_id
             INNER JOIN users u ON u.user_id = vr.candidate_user_id
             LEFT JOIN job_profile jp ON jp.user_id = vr.candidate_user_id
             LEFT JOIN vacancy_shortlisted vs ON vs.vacancy_reply_id = vr.vacancy_reply_id AND (vs.is_deleted = 0 OR vs.is_deleted IS NULL)
             WHERE vr.vacancy_id = :vid AND vr.candidate_user_id = :uid LIMIT 1'
        );
        $replyStmt->execute([':vid' => $vacancyId, ':uid' => $session->userId]);
        $replyRow = $replyStmt->fetch(PDO::FETCH_ASSOC);

        return ['reply' => is_array($replyRow) ? $this->mapVacancyReplyRow($replyRow) : null];
    }

    /**
     * `POST /api/v1/vacancies/replies/{reply_id}/shortlist`
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateVacancyReplyStage(AuthenticatedSession $session, int $replyId, array $body): array
    {
        $this->requireVacancyManager($session, false);
        $schoolId = $session->requireSchoolId();

        $status = is_string($body['status'] ?? null) ? strtolower(trim($body['status'])) : 'shortlisted';
        if (!in_array($status, self::VALID_REPLY_STATUSES, true)) {
            throw new ValidationException(['status' => 'status must be applied, shortlisted, interview, offered, or rejected']);
        }
        $interviewDate = is_string($body['interview_date'] ?? null) && trim($body['interview_date']) !== ''
            ? trim($body['interview_date'])
            : null;
        if ($interviewDate !== null && preg_match('/^\d{4}-\d{2}-\d{2}$/', $interviewDate) !== 1) {
            throw new ValidationException(['interview_date' => 'interview_date must be YYYY-MM-DD']);
        }
        $interviewTime = is_string($body['interview_time'] ?? null) && trim($body['interview_time']) !== ''
            ? trim($body['interview_time'])
            : '11:00:00';
        $notes = is_string($body['interview_notes'] ?? ($body['notes'] ?? null)) && trim((string) ($body['interview_notes'] ?? $body['notes'])) !== ''
            ? substr(trim((string) ($body['interview_notes'] ?? $body['notes'])), 0, 500)
            : null;

        $chk = $this->pdo->prepare(
            'SELECT vr.*, v.school_id
             FROM vacancy_replies vr
             INNER JOIN vacancy v ON v.vacancy_id = vr.vacancy_id
             WHERE vr.vacancy_reply_id = :id AND (vr.is_deleted = 0 OR vr.is_deleted IS NULL)
             LIMIT 1'
        );
        $chk->execute([':id' => $replyId]);
        $row = $chk->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Vacancy application reply not found');
        }
        if ((int) ($row['school_id'] ?? 0) !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Vacancy application belongs to another school');
        }

        $isShortlisted = in_array($status, ['shortlisted', 'interview', 'offered'], true) ? 1 : 0;
        $isRejected = $status === 'rejected' ? 1 : 0;

        $upd = $this->pdo->prepare(
            'UPDATE vacancy_replies
             SET application_status = :st,
                 is_shortlisted = :short,
                 is_rejected = :rej,
                 interview_notes = COALESCE(:notes, interview_notes),
                 date_modified = NOW(6)
             WHERE vacancy_reply_id = :id'
        );
        $upd->bindValue(':st', $status, PDO::PARAM_STR);
        $upd->bindValue(':short', $isShortlisted, PDO::PARAM_INT);
        $upd->bindValue(':rej', $isRejected, PDO::PARAM_INT);
        $upd->bindValue(':notes', $notes, $notes === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $upd->bindValue(':id', $replyId, PDO::PARAM_INT);
        $upd->execute();

        if ($isShortlisted === 1) {
            $vsChk = $this->pdo->prepare('SELECT vacancy_shortlisted_id FROM vacancy_shortlisted WHERE vacancy_reply_id = :rid LIMIT 1');
            $vsChk->execute([':rid' => $replyId]);
            $vsId = $vsChk->fetchColumn();
            $isInterview = in_array($status, ['interview', 'offered'], true) ? 1 : 0;
            $isApproved = $status === 'offered' ? 1 : 0;

            if ($vsId !== false) {
                $updVs = $this->pdo->prepare(
                    'UPDATE vacancy_shortlisted
                     SET is_interview = :is_int,
                         interview_date = COALESCE(:idate, interview_date),
                         interview_time = :itime,
                         is_approved = :appr,
                         is_deleted = 0,
                         date_modified = NOW(6)
                     WHERE vacancy_shortlisted_id = :id'
                );
                $updVs->bindValue(':is_int', $isInterview, PDO::PARAM_INT);
                $updVs->bindValue(':idate', $interviewDate, $interviewDate === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
                $updVs->bindValue(':itime', $interviewTime, PDO::PARAM_STR);
                $updVs->bindValue(':appr', $isApproved, PDO::PARAM_INT);
                $updVs->bindValue(':id', (int) $vsId, PDO::PARAM_INT);
                $updVs->execute();
            } else {
                $insVs = $this->pdo->prepare(
                    'INSERT INTO vacancy_shortlisted
                        (vacancy_reply_id, vacancy_id, is_interview, interview_date, interview_time,
                         is_decline, interview_number, is_approved, is_deleted, date_created, date_modified)
                     VALUES
                        (:rid, :vid, :is_int, :idate, :itime, 0, 1, :appr, 0, NOW(6), NOW(6))'
                );
                $insVs->bindValue(':rid', $replyId, PDO::PARAM_INT);
                $insVs->bindValue(':vid', (int) $row['vacancy_id'], PDO::PARAM_INT);
                $insVs->bindValue(':is_int', $isInterview, PDO::PARAM_INT);
                $insVs->bindValue(':idate', $interviewDate, $interviewDate === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
                $insVs->bindValue(':itime', $interviewTime, PDO::PARAM_STR);
                $insVs->bindValue(':appr', $isApproved, PDO::PARAM_INT);
                $insVs->execute();
            }
        }

        $reload = $this->listVacancyReplies($session, (int) $row['vacancy_id'], null)['replies'];
        $matched = null;
        foreach ($reload as $rep) {
            if ((int) $rep['vacancy_reply_id'] === $replyId) {
                $matched = $rep;
                break;
            }
        }

        return ['reply' => $matched];
    }

    /**
     * `GET /api/v1/vacancies/reviews`
     *
     * @return array<string, mixed>
     */
    public function listVacancyReviews(AuthenticatedSession $session, ?int $vacancyId): array
    {
        $this->assertAdultRole($session, 'hiring reviews');
        $schoolId = $session->activeSchoolId;

        $sql = 'SELECT gtr.*,
                       u_rev.name AS reviewer_name,
                       u_cand.name AS candidate_name,
                       COALESCE(s.subject_title, "") AS subject_title
                FROM guest_teacher_reviews gtr
                LEFT JOIN users u_rev ON u_rev.user_id = gtr.user_id
                LEFT JOIN users u_cand ON u_cand.user_id = gtr.teacher_user_id
                LEFT JOIN subjects s ON s.subject_id = gtr.subject_id
                WHERE (gtr.is_deleted = 0 OR gtr.is_deleted IS NULL)';
        $params = [];
        if ($schoolId !== null && $schoolId > 0) {
            $sql .= ' AND (gtr.school_id = :sid OR gtr.school_id IS NULL)';
            $params[':sid'] = $schoolId;
        }
        if ($vacancyId !== null) {
            $sql .= ' AND gtr.vacancy_id = :vid';
            $params[':vid'] = $vacancyId;
        }
        $sql .= ' ORDER BY gtr.guest_teacher_review_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $reviews = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $reviews[] = [
                'review_id' => (int) $r['guest_teacher_review_id'],
                'school_id' => $r['school_id'] !== null ? (int) $r['school_id'] : null,
                'vacancy_id' => $r['vacancy_id'] !== null ? (int) $r['vacancy_id'] : null,
                'candidate_user_id' => (int) $r['teacher_user_id'],
                'candidate_name' => (string) ($r['candidate_name'] ?? ''),
                'reviewer_user_id' => (int) $r['user_id'],
                'reviewer_name' => (string) ($r['reviewer_name'] ?? ''),
                'subject_id' => $r['subject_id'] !== null ? (int) $r['subject_id'] : null,
                'subject_title' => (string) $r['subject_title'],
                'rating' => (int) ($r['review'] ?? 5),
                'title' => (string) ($r['title'] ?? ''),
                'description' => (string) ($r['description'] ?? ''),
                'created_at' => $this->formatIsoUtc(is_string($r['date_created'] ?? null) ? $r['date_created'] : null),
            ];
        }

        return ['reviews' => $reviews];
    }

    /**
     * `POST /api/v1/vacancies/reviews`
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createVacancyReview(AuthenticatedSession $session, array $body): array
    {
        $this->requireVacancyManager($session, true);
        $schoolId = $session->requireSchoolId();

        $vacancyId = $this->toPositiveInt($body['vacancy_id'] ?? null);
        $candidateUserId = $this->toPositiveInt($body['candidate_user_id'] ?? ($body['teacher_user_id'] ?? null));
        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $rating = $this->toPositiveInt($body['rating'] ?? ($body['review'] ?? null));
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';

        $errors = [];
        if ($candidateUserId === null) {
            $errors['candidate_user_id'] = 'candidate_user_id is required';
        }
        if ($rating === null || $rating < 1 || $rating > 5) {
            $errors['rating'] = 'rating must be between 1 and 5';
        }
        if ($title === '' || strlen($title) > 150) {
            $errors['title'] = 'title must be 1..150 characters';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $candidateUserId */
        /** @var int $rating */
        $uChk = $this->pdo->prepare('SELECT user_id FROM users WHERE user_id = :uid LIMIT 1');
        $uChk->execute([':uid' => $candidateUserId]);
        if ($uChk->fetchColumn() === false) {
            throw new NotFoundException('Candidate user not found');
        }
        if ($vacancyId !== null) {
            $vac = $this->fetchVacancyOrFail($vacancyId, $schoolId);
            $subjectId ??= ($vac['subject_id'] !== null ? (int) $vac['subject_id'] : null);
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO guest_teacher_reviews
                (school_id, vacancy_shortlisted_id, guest_teacher_subject_id, vacancy_id, review,
                 subject_id, user_id, is_deleted, title, description, is_live, teacher_user_id,
                 date_live, review_left, date_created, date_modified)
             VALUES
                (:sid, NULL, NULL, :vid, :rating, :subid, :uid, 0, :title, :desc, 1, :cuid, NOW(6), 1, NOW(6), NOW(6))'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':vid', $vacancyId, $vacancyId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':rating', $rating, PDO::PARAM_INT);
        $ins->bindValue(':subid', $subjectId, $subjectId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':uid', $session->userId, PDO::PARAM_INT);
        $ins->bindValue(':title', $title, PDO::PARAM_STR);
        $ins->bindValue(':desc', substr($description, 0, 500), PDO::PARAM_STR);
        $ins->bindValue(':cuid', $candidateUserId, PDO::PARAM_INT);
        $ins->execute();
        $revId = (int) $this->pdo->lastInsertId();

        $all = $this->listVacancyReviews($session, $vacancyId)['reviews'];
        $matched = null;
        foreach ($all as $rev) {
            if ((int) $rev['review_id'] === $revId) {
                $matched = $rev;
                break;
            }
        }

        return ['review' => $matched];
    }

    /**
     * `GET /api/v1/vacancies/{vacancy_id}/messages`
     *
     * @return array<string, mixed>
     */
    public function listVacancyMessages(AuthenticatedSession $session, int $vacancyId): array
    {
        $role = $this->assertAdultRole($session, 'hiring messages');
        $vac = $this->fetchVacancyOrFail($vacancyId, null);
        $vacSchoolId = $vac['school_id'] !== null ? (int) $vac['school_id'] : null;
        $isHiringManager = $vacSchoolId !== null
            && $session->activeSchoolId === $vacSchoolId
            && (
                in_array($role, ['principal', 'school_admin', 'main_admin'], true)
                || ($role === 'staff' && $session->activeSubRole === 'staff_type_b')
            );

        if ($isHiringManager) {
            $stmt = $this->pdo->prepare(
                'SELECT vm.vacancy_message_id, vm.vacancy_message_list_id, vm.message, vm.message_type, vm.date_created,
                        vmu.user_id, vmu.is_candidate, u.name AS sender_name
                 FROM vacancy_messages vm
                 INNER JOIN vacancy_messages_list vml ON vml.vacancy_message_list_id = vm.vacancy_message_list_id
                 INNER JOIN vacancy_message_users vmu ON vmu.vacancy_message_user_id = vm.vacancy_message_user_id
                 INNER JOIN users u ON u.user_id = vmu.user_id
                 WHERE vml.vacancy_id = :vid AND (vml.is_deleted = 0 OR vml.is_deleted IS NULL)
                 ORDER BY vm.vacancy_message_id ASC'
            );
            $stmt->execute([':vid' => $vacancyId]);
        } else {
            $stmt = $this->pdo->prepare(
                'SELECT vm.vacancy_message_id, vm.vacancy_message_list_id, vm.message, vm.message_type, vm.date_created,
                        vmu.user_id, vmu.is_candidate, u.name AS sender_name
                 FROM vacancy_messages vm
                 INNER JOIN vacancy_messages_list vml ON vml.vacancy_message_list_id = vm.vacancy_message_list_id
                 INNER JOIN vacancy_replies vr ON vr.vacancy_reply_id = vml.vacancy_reply_id
                 INNER JOIN vacancy_message_users vmu ON vmu.vacancy_message_user_id = vm.vacancy_message_user_id
                 INNER JOIN users u ON u.user_id = vmu.user_id
                 WHERE vml.vacancy_id = :vid
                   AND vr.candidate_user_id = :uid
                   AND (vml.is_deleted = 0 OR vml.is_deleted IS NULL)
                 ORDER BY vm.vacancy_message_id ASC'
            );
            $stmt->execute([':vid' => $vacancyId, ':uid' => $session->userId]);
        }

        $messages = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $m) {
            $messages[] = [
                'message_id' => (int) $m['vacancy_message_id'],
                'thread_id' => (int) $m['vacancy_message_list_id'],
                'vacancy_id' => $vacancyId,
                'sender_user_id' => (int) $m['user_id'],
                'sender_name' => (string) $m['sender_name'],
                'is_candidate' => (int) ($m['is_candidate'] ?? 0) === 1,
                'message' => (string) ($m['message'] ?? ''),
                'message_type' => (string) ($m['message_type'] ?? 'text'),
                'created_at' => $this->formatIsoUtc(is_string($m['date_created'] ?? null) ? $m['date_created'] : null),
            ];
        }

        return [
            'vacancy_id' => $vacancyId,
            'vacancy_title' => (string) ($vac['title'] ?? ''),
            'messages' => $messages,
        ];
    }

    /**
     * `POST /api/v1/vacancies/{vacancy_id}/messages`
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function postVacancyMessage(AuthenticatedSession $session, int $vacancyId, array $body): array
    {
        $role = $this->assertAdultRole($session, 'hiring messages');
        $vac = $this->fetchVacancyOrFail($vacancyId, null);

        $messageText = is_string($body['message'] ?? null) ? trim($body['message']) : '';
        if ($messageText === '') {
            throw new ValidationException(['message' => 'message must not be empty']);
        }

        $vacSchoolId = $vac['school_id'] !== null ? (int) $vac['school_id'] : null;
        $isHiringManager = $vacSchoolId !== null
            && $session->activeSchoolId === $vacSchoolId
            && (
                in_array($role, ['principal', 'school_admin', 'main_admin'], true)
                || ($role === 'staff' && $session->activeSubRole === 'staff_type_b')
            );

        $replyId = $this->toPositiveInt($body['vacancy_reply_id'] ?? null);
        if ($replyId === null) {
            if ($isHiringManager) {
                throw new ValidationException(['vacancy_reply_id' => 'Select a candidate application thread before sending a message']);
            }
            $rStmt = $this->pdo->prepare(
                'SELECT vacancy_reply_id FROM vacancy_replies
                 WHERE vacancy_id = :vid AND candidate_user_id = :uid AND (is_deleted = 0 OR is_deleted IS NULL)
                 ORDER BY vacancy_reply_id DESC LIMIT 1'
            );
            $rStmt->execute([':vid' => $vacancyId, ':uid' => $session->userId]);
            $foundRid = $rStmt->fetchColumn();
            if ($foundRid === false) {
                throw new ForbiddenException('forbidden_thread_access', 'Apply to this vacancy before starting a private hiring conversation');
            }
            $replyId = (int) $foundRid;
        } else {
            $chkStmt = $this->pdo->prepare(
                'SELECT candidate_user_id FROM vacancy_replies
                 WHERE vacancy_reply_id = :rid AND vacancy_id = :vid AND (is_deleted = 0 OR is_deleted IS NULL)
                 LIMIT 1'
            );
            $chkStmt->execute([':rid' => $replyId, ':vid' => $vacancyId]);
            $ownerUid = $chkStmt->fetchColumn();
            if ($ownerUid === false) {
                throw new NotFoundException('Candidate application thread not found for this vacancy');
            }
            if (!$isHiringManager && (int) $ownerUid !== $session->userId) {
                throw new ForbiddenException('forbidden_thread_access', 'You can only post messages in your own application thread');
            }
        }

        $listStmt = $this->pdo->prepare(
            'SELECT vacancy_message_list_id FROM vacancy_messages_list WHERE vacancy_id = :vid AND vacancy_reply_id = :rid LIMIT 1'
        );
        $listStmt->execute([':vid' => $vacancyId, ':rid' => $replyId]);
        $foundListId = $listStmt->fetchColumn();
        if ($foundListId !== false) {
            $listId = (int) $foundListId;
        } else {
            $this->pdo->prepare(
                'INSERT INTO vacancy_messages_list (vacancy_id, vacancy_reply_id, room, total_message_count, last_message, is_closed, is_deleted, date_created, date_modified)
                 VALUES (:vid, :rid, :room, 0, :msg, 0, 0, NOW(6), NOW(6))'
            )->execute([
                ':vid' => $vacancyId,
                ':rid' => $replyId,
                ':room' => "vacancy-room-{$vacancyId}-{$replyId}",
                ':msg' => $messageText,
            ]);
            $listId = (int) $this->pdo->lastInsertId();
        }

        $uStmt = $this->pdo->prepare(
            'SELECT vacancy_message_user_id FROM vacancy_message_users WHERE vacancy_message_list_id = :lid AND user_id = :uid LIMIT 1'
        );
        $uStmt->execute([':lid' => $listId, ':uid' => $session->userId]);
        $foundVmuId = $uStmt->fetchColumn();
        $isSchoolStaff = ($vac['school_id'] !== null && $session->activeSchoolId === (int) $vac['school_id'] && in_array($role, ['principal', 'school_admin', 'main_admin', 'staff'], true));

        if ($foundVmuId !== false) {
            $vmuId = (int) $foundVmuId;
        } else {
            $this->pdo->prepare(
                'INSERT INTO vacancy_message_users
                    (vacancy_message_list_id, user_id, is_prime, is_deleted, mute_by_user, message_read_count, is_candidate, date_created, date_modified)
                 VALUES
                    (:lid, :uid, :isp, 0, 0, 1, :iscand, NOW(6), NOW(6))'
            )->execute([
                ':lid' => $listId,
                ':uid' => $session->userId,
                ':isp' => $isSchoolStaff ? 1 : 0,
                ':iscand' => $isSchoolStaff ? 0 : 1,
            ]);
            $vmuId = (int) $this->pdo->lastInsertId();
        }

        $this->pdo->prepare(
            'INSERT INTO vacancy_messages (vacancy_message_list_id, vacancy_message_user_id, message, message_type, date_created, date_modified)
             VALUES (:lid, :vmu, :msg, "text", NOW(6), NOW(6))'
        )->execute([':lid' => $listId, ':vmu' => $vmuId, ':msg' => $messageText]);
        $msgId = (int) $this->pdo->lastInsertId();

        $this->pdo->prepare(
            'UPDATE vacancy_messages_list SET last_message = :msg, total_message_count = COALESCE(total_message_count, 0) + 1, date_modified = NOW(6)
             WHERE vacancy_message_list_id = :lid'
        )->execute([':msg' => $messageText, ':lid' => $listId]);

        $all = $this->listVacancyMessages($session, $vacancyId)['messages'];
        $matched = null;
        foreach ($all as $m) {
            if ((int) $m['message_id'] === $msgId) {
                $matched = $m;
                break;
            }
        }

        return ['message' => $matched];
    }

    /**
     * 5-Tab Candidate Application Profile (`GET /api/v1/applications/profile`).
     *
     * @return array<string, mixed>
     */
    public function getCandidateProfile(AuthenticatedSession $session): array
    {
        $this->assertAdultRole($session, 'candidate hiring profiles');
        $userId = $session->userId;

        $jpStmt = $this->pdo->prepare('SELECT * FROM job_profile WHERE user_id = :uid LIMIT 1');
        $jpStmt->execute([':uid' => $userId]);
        $jp = $jpStmt->fetch(PDO::FETCH_ASSOC);

        $jobProfileId = is_array($jp) ? (int) $jp['job_profile_id'] : null;
        $resumeDocId = is_array($jp) && $jp['resume_document_id'] !== null ? (int) $jp['resume_document_id'] : null;

        $resumeDoc = null;
        if ($resumeDocId !== null) {
            $dStmt = $this->pdo->prepare('SELECT document_id, title, category, visibility_scope FROM dms_documents WHERE document_id = :id AND is_deleted = 0 LIMIT 1');
            $dStmt->execute([':id' => $resumeDocId]);
            $dr = $dStmt->fetch(PDO::FETCH_ASSOC);
            if (is_array($dr)) {
                $resumeDoc = [
                    'document_id' => (int) $dr['document_id'],
                    'title' => (string) $dr['title'],
                    'category' => (string) $dr['category'],
                    'preview_url' => "/api/v1/dms/documents/{$resumeDocId}/preview",
                ];
            }
        }

        $subjects = [];
        $subjectIds = [];
        if ($jobProfileId !== null) {
            $sStmt = $this->pdo->prepare(
                'SELECT gts.subject_id, gts.exp, gts.salary_per_lecture, COALESCE(s.subject_title, "") AS subject_title
                 FROM guest_teacher_subjects gts
                 INNER JOIN subjects s ON s.subject_id = gts.subject_id
                 WHERE gts.job_profile_id = :jpid AND (gts.is_deleted = 0 OR gts.is_deleted IS NULL)
                 ORDER BY gts.subject_id ASC'
            );
            $sStmt->execute([':jpid' => $jobProfileId]);
            foreach ($sStmt->fetchAll(PDO::FETCH_ASSOC) as $sr) {
                $sid = (int) $sr['subject_id'];
                $subjectIds[] = $sid;
                $subjects[] = [
                    'subject_id' => $sid,
                    'subject_title' => (string) $sr['subject_title'],
                    'experience_years' => (int) ($sr['exp'] ?? 0),
                ];
            }
        }

        $appStmt = $this->pdo->prepare(
            'SELECT vr.vacancy_reply_id, vr.vacancy_id, vr.cover_note, vr.resume_document_id, vr.application_status, vr.date_created,
                    v.title AS vacancy_title, v.role_type, v.school_id,
                    COALESCE(gs.title, "") AS school_title,
                    vs.interview_date
             FROM vacancy_replies vr
             INNER JOIN vacancy v ON v.vacancy_id = vr.vacancy_id
             LEFT JOIN prime_schools ps ON ps.school_id = v.school_id
             LEFT JOIN guest_schools gs ON gs.guest_school_id = ps.guest_school_id
             LEFT JOIN vacancy_shortlisted vs ON vs.vacancy_reply_id = vr.vacancy_reply_id AND (vs.is_deleted = 0 OR vs.is_deleted IS NULL)
             WHERE vr.candidate_user_id = :uid AND (vr.is_deleted = 0 OR vr.is_deleted IS NULL)
             ORDER BY vr.vacancy_reply_id DESC'
        );
        $appStmt->execute([':uid' => $userId]);
        $appliedPosts = [];
        foreach ($appStmt->fetchAll(PDO::FETCH_ASSOC) as $ar) {
            $appliedPosts[] = [
                'vacancy_reply_id' => (int) $ar['vacancy_reply_id'],
                'vacancy_id' => (int) $ar['vacancy_id'],
                'school_id' => $ar['school_id'] !== null ? (int) $ar['school_id'] : null,
                'school_title' => (string) $ar['school_title'],
                'vacancy_title' => (string) ($ar['vacancy_title'] ?? ''),
                'role_type' => (string) ($ar['role_type'] ?? 'teacher'),
                'status' => (string) ($ar['application_status'] ?? 'applied'),
                'cover_note' => (string) ($ar['cover_note'] ?? ''),
                'resume_document_id' => $ar['resume_document_id'] !== null ? (int) $ar['resume_document_id'] : null,
                'interview_date' => is_string($ar['interview_date'] ?? null) ? $ar['interview_date'] : null,
                'applied_at' => $this->formatIsoUtc(is_string($ar['date_created'] ?? null) ? $ar['date_created'] : null),
            ];
        }

        $revStmt = $this->pdo->prepare(
            'SELECT gtr.guest_teacher_review_id, gtr.vacancy_id, gtr.review, gtr.title, gtr.description, gtr.date_created,
                    u.name AS reviewer_name
             FROM guest_teacher_reviews gtr
             LEFT JOIN users u ON u.user_id = gtr.user_id
             WHERE gtr.teacher_user_id = :uid AND (gtr.is_deleted = 0 OR gtr.is_deleted IS NULL)
             ORDER BY gtr.guest_teacher_review_id DESC'
        );
        $revStmt->execute([':uid' => $userId]);
        $reviews = [];
        foreach ($revStmt->fetchAll(PDO::FETCH_ASSOC) as $rv) {
            $reviews[] = [
                'review_id' => (int) $rv['guest_teacher_review_id'],
                'vacancy_id' => $rv['vacancy_id'] !== null ? (int) $rv['vacancy_id'] : null,
                'rating' => (int) ($rv['review'] ?? 5),
                'title' => (string) ($rv['title'] ?? ''),
                'description' => (string) ($rv['description'] ?? ''),
                'reviewer_name' => (string) ($rv['reviewer_name'] ?? ''),
                'created_at' => $this->formatIsoUtc(is_string($rv['date_created'] ?? null) ? $rv['date_created'] : null),
            ];
        }

        return [
            'user_id' => $userId,
            'name' => $session->name,
            'email' => $session->email,
            'bio' => is_array($jp) ? (string) ($jp['bio'] ?? '') : '',
            'highest_qualification' => is_array($jp) ? (string) ($jp['highest_qualification'] ?? '') : '',
            'experience_years' => is_array($jp) ? (int) ($jp['exp'] ?? 0) : 0,
            'last_job' => is_array($jp) ? (string) ($jp['last_job'] ?? '') : '',
            'preferred_role_type' => is_array($jp) ? (string) ($jp['preferred_role_type'] ?? 'teacher') : 'teacher',
            'expected_salary_range' => is_array($jp) && is_string($jp['expected_salary_range'] ?? null) ? $jp['expected_salary_range'] : null,
            'resume_document_id' => $resumeDocId,
            'resume_document' => $resumeDoc,
            'subject_ids' => $subjectIds,
            'subjects' => $subjects,
            'applied_posts' => $appliedPosts,
            'reviews' => $reviews,
        ];
    }

    /**
     * `PUT /api/v1/applications/profile`
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function upsertCandidateProfile(AuthenticatedSession $session, array $body): array
    {
        $this->assertAdultRole($session, 'candidate hiring profiles');
        $userId = $session->userId;

        $bio = is_string($body['bio'] ?? null) ? substr(trim($body['bio']), 0, 500) : '';
        $qual = is_string($body['highest_qualification'] ?? ($body['qualifications'] ?? null))
            ? substr(trim((string) ($body['highest_qualification'] ?? $body['qualifications'])), 0, 255)
            : '';
        $exp = $this->toNonNegativeInt($body['experience_years'] ?? ($body['exp'] ?? 0)) ?? 0;
        $lastJob = is_string($body['last_job'] ?? null) ? substr(trim($body['last_job']), 0, 150) : '';
        $prefRole = is_string($body['preferred_role_type'] ?? null) && in_array(strtolower(trim($body['preferred_role_type'])), self::VALID_VACANCY_ROLES, true)
            ? strtolower(trim($body['preferred_role_type']))
            : 'teacher';
        $salaryRange = is_string($body['expected_salary_range'] ?? null) && trim($body['expected_salary_range']) !== ''
            ? substr(trim($body['expected_salary_range']), 0, 120)
            : null;
        $resumeDocId = array_key_exists('resume_document_id', $body) && $body['resume_document_id'] !== null
            ? $this->toPositiveInt($body['resume_document_id'])
            : null;

        if ($resumeDocId !== null) {
            $this->assertValidResumeDocument($session, $resumeDocId);
        }

        $resumeLink = $resumeDocId !== null ? "/api/v1/dms/documents/{$resumeDocId}/preview" : null;

        $ins = $this->pdo->prepare(
            'INSERT INTO job_profile
                (user_id, has_resume, resume_link, resume_document_id, highest_qualification, exp, last_job,
                 preferred_role_type, expected_salary_range, bio, date_created, date_modified)
             VALUES
                (:uid, :has_res, :rlink, :rdoc, :qual, :exp, :ljob, :prole, :srange, :bio, NOW(6), NOW(6))
             ON DUPLICATE KEY UPDATE
                has_resume = IF(VALUES(resume_document_id) IS NOT NULL, 1, has_resume),
                resume_link = COALESCE(VALUES(resume_link), resume_link),
                resume_document_id = IF(:keep_prev_doc = 1, resume_document_id, VALUES(resume_document_id)),
                highest_qualification = VALUES(highest_qualification),
                exp = VALUES(exp),
                last_job = VALUES(last_job),
                preferred_role_type = VALUES(preferred_role_type),
                expected_salary_range = VALUES(expected_salary_range),
                bio = VALUES(bio),
                date_modified = NOW(6)'
        );
        $keepPrevDoc = !array_key_exists('resume_document_id', $body) ? 1 : 0;
        $ins->bindValue(':uid', $userId, PDO::PARAM_INT);
        $ins->bindValue(':has_res', $resumeDocId !== null ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':rlink', $resumeLink, $resumeLink === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':rdoc', $resumeDocId, $resumeDocId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':qual', $qual, PDO::PARAM_STR);
        $ins->bindValue(':exp', $exp, PDO::PARAM_INT);
        $ins->bindValue(':ljob', $lastJob, PDO::PARAM_STR);
        $ins->bindValue(':prole', $prefRole, PDO::PARAM_STR);
        $ins->bindValue(':srange', $salaryRange, $salaryRange === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':bio', $bio, PDO::PARAM_STR);
        $ins->bindValue(':keep_prev_doc', $keepPrevDoc, PDO::PARAM_INT);
        $ins->execute();

        $jpIdStmt = $this->pdo->prepare('SELECT job_profile_id FROM job_profile WHERE user_id = :uid LIMIT 1');
        $jpIdStmt->execute([':uid' => $userId]);
        $jpId = (int) $jpIdStmt->fetchColumn();

        if (isset($body['subject_ids']) && is_array($body['subject_ids'])) {
            $this->pdo->prepare('UPDATE guest_teacher_subjects SET is_deleted = 1, date_modified = NOW(6) WHERE job_profile_id = :jpid')
                ->execute([':jpid' => $jpId]);

            foreach ($body['subject_ids'] as $rawSubId) {
                $subId = $this->toPositiveInt($rawSubId);
                if ($subId === null) {
                    continue;
                }
                $subChk = $this->pdo->prepare('SELECT subject_id FROM subjects WHERE subject_id = :id LIMIT 1');
                $subChk->execute([':id' => $subId]);
                if ($subChk->fetchColumn() === false) {
                    throw new ValidationException(['subject_ids' => "Subject #{$subId} does not exist"]);
                }

                $exSubStmt = $this->pdo->prepare(
                    'SELECT guest_teacher_subject_id FROM guest_teacher_subjects WHERE job_profile_id = :jpid AND subject_id = :sid LIMIT 1'
                );
                $exSubStmt->execute([':jpid' => $jpId, ':sid' => $subId]);
                $exSubId = $exSubStmt->fetchColumn();
                if ($exSubId !== false) {
                    $this->pdo->prepare('UPDATE guest_teacher_subjects SET is_deleted = 0, exp = :exp, date_modified = NOW(6) WHERE guest_teacher_subject_id = :id')
                        ->execute([':exp' => $exp, ':id' => (int) $exSubId]);
                } else {
                    $this->pdo->prepare(
                        'INSERT INTO guest_teacher_subjects (job_profile_id, subject_id, is_deleted, exp, date_created, date_modified)
                         VALUES (:jpid, :sid, 0, :exp, NOW(6), NOW(6))'
                    )->execute([':jpid' => $jpId, ':sid' => $subId, ':exp' => $exp]);
                }
            }
        }

        return ['profile' => $this->getCandidateProfile($session)];
    }

    // =========================================================================
    // S3.6 — ALUMNI MANAGEMENT (`/api/v1/alumni/batches`, `/applications`, `/directory`)
    // =========================================================================

    /**
     * `GET /api/v1/alumni/batches`
     *
     * @return array<string, mixed>
     */
    public function listAlumniBatches(AuthenticatedSession $session, ?int $querySchoolId = null): array
    {
        $this->assertAdultRole($session, 'alumni batches');
        $schoolId = $session->activeSchoolId ?? $querySchoolId;
        if ($schoolId === null || $schoolId <= 0) {
            throw new ValidationException(['school_id' => 'school_id is required']);
        }

        $stmt = $this->pdo->prepare(
            'SELECT esc.*,
                    (SELECT COUNT(*) FROM prime_ex_students pes
                     WHERE pes.ex_student_class_id = esc.ex_student_class_id
                       AND (pes.is_deleted = 0 OR pes.is_deleted IS NULL)) AS alumni_count
             FROM ex_student_class esc
             WHERE esc.school_id = :sid AND (esc.is_deleted = 0 OR esc.is_deleted IS NULL)
             ORDER BY COALESCE(esc.graduation_year, 0) DESC, esc.ex_student_class_id DESC'
        );
        $stmt->execute([':sid' => $schoolId]);

        $divStmt = $this->pdo->prepare(
            'SELECT ex_student_division_id, division_name, division_abb
             FROM ex_student_division
             WHERE ex_student_class_id = :cid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY ex_student_division_id ASC'
        );

        $batches = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $cid = (int) $r['ex_student_class_id'];
            $divStmt->execute([':cid' => $cid]);
            $divs = [];
            foreach ($divStmt->fetchAll(PDO::FETCH_ASSOC) as $d) {
                $divs[] = [
                    'ex_student_division_id' => (int) $d['ex_student_division_id'],
                    'division_name' => (string) ($d['division_name'] ?? ''),
                    'division_abb' => (string) ($d['division_abb'] ?? ''),
                ];
            }
            $batches[] = [
                'batch_id' => $cid,
                'ex_student_class_id' => $cid,
                'school_id' => (int) $r['school_id'],
                'graduation_year' => $r['graduation_year'] !== null ? (int) $r['graduation_year'] : null,
                'class_name' => (string) ($r['class_name'] ?? ''),
                'description' => (string) ($r['description'] ?? ''),
                'class_abb' => (string) ($r['class_abb'] ?? ''),
                'alumni_count' => (int) $r['alumni_count'],
                'divisions' => $divs,
            ];
        }

        return [
            'school_id' => $schoolId,
            'batches' => $batches,
        ];
    }

    /**
     * `POST /api/v1/alumni/batches`
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createAlumniBatch(AuthenticatedSession $session, array $body): array
    {
        $role = $this->requireAlumniAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $gradYear = $this->toPositiveInt($body['graduation_year'] ?? null);
        $className = is_string($body['class_name'] ?? ($body['title'] ?? null)) && trim((string) ($body['class_name'] ?? $body['title'])) !== ''
            ? trim((string) ($body['class_name'] ?? $body['title']))
            : ($gradYear !== null ? "Alumni Batch {$gradYear}" : '');
        $desc = is_string($body['description'] ?? null) ? substr(trim($body['description']), 0, 500) : '';
        $abb = is_string($body['class_abb'] ?? null) && trim($body['class_abb']) !== ''
            ? strtoupper(substr(trim($body['class_abb']), 0, 3))
            : ($gradYear !== null ? 'A' . substr((string) $gradYear, -2) : 'ALM');

        $errors = [];
        if ($gradYear === null || $gradYear < 1950 || $gradYear > 2100) {
            $errors['graduation_year'] = 'graduation_year must be a valid 4-digit year (1950..2100)';
        }
        if ($className === '' || strlen($className) > 150) {
            $errors['class_name'] = 'class_name must be 1..150 characters';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $gradYear */
        $ins = $this->pdo->prepare(
            'INSERT INTO ex_student_class
                (school_id, graduation_year, class_name, description, class_abb, is_deleted,
                 created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                 date_created, date_modified)
             VALUES
                (:sid, :gy, :cname, :desc, :abb, 0, :pid, :aid, :sub, NOW(6), NOW(6))'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':gy', $gradYear, PDO::PARAM_INT);
        $ins->bindValue(':cname', $className, PDO::PARAM_STR);
        $ins->bindValue(':desc', $desc, PDO::PARAM_STR);
        $ins->bindValue(':abb', $abb, PDO::PARAM_STR);
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':sub', $session->activeSubRole ?? $role, PDO::PARAM_STR);
        $ins->execute();
        $batchId = (int) $this->pdo->lastInsertId();

        $divisionsInput = is_array($body['divisions'] ?? null) && $body['divisions'] !== []
            ? $body['divisions']
            : [['division_name' => "Batch {$gradYear} - Division A", 'division_abb' => substr((string) $gradYear, -2) . 'A']];

        $insDiv = $this->pdo->prepare(
            'INSERT INTO ex_student_division
                (ex_student_class_id, school_id, division_name, division_abb, is_deleted,
                 created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                 date_created, date_modified)
             VALUES
                (:cid, :sid, :dname, :dabb, 0, :pid, :aid, :sub, NOW(6), NOW(6))'
        );
        foreach ($divisionsInput as $dEntry) {
            $dName = is_string($dEntry)
                ? trim($dEntry)
                : (is_array($dEntry) && is_string($dEntry['division_name'] ?? null) ? trim($dEntry['division_name']) : '');
            if ($dName === '') {
                continue;
            }
            $dAbb = is_array($dEntry) && is_string($dEntry['division_abb'] ?? null) && trim($dEntry['division_abb']) !== ''
                ? strtoupper(substr(trim($dEntry['division_abb']), 0, 3))
                : strtoupper(substr(preg_replace('/[^A-Za-z0-9]/', '', $dName) ?: 'DIV', 0, 3));
            $insDiv->bindValue(':cid', $batchId, PDO::PARAM_INT);
            $insDiv->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $insDiv->bindValue(':dname', substr($dName, 0, 150), PDO::PARAM_STR);
            $insDiv->bindValue(':dabb', $dAbb, PDO::PARAM_STR);
            $insDiv->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $insDiv->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insDiv->bindValue(':sub', $session->activeSubRole ?? $role, PDO::PARAM_STR);
            $insDiv->execute();
        }

        $batches = $this->listAlumniBatches($session)['batches'];
        $matched = null;
        foreach ($batches as $b) {
            if ((int) $b['batch_id'] === $batchId) {
                $matched = $b;
                break;
            }
        }

        return ['batch' => $matched];
    }

    /**
     * `PATCH /api/v1/alumni/batches/{batch_id}`
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateAlumniBatch(AuthenticatedSession $session, int $batchId, array $body): array
    {
        $this->requireAlumniAdmin($session);
        $schoolId = $session->requireSchoolId();

        $chk = $this->pdo->prepare('SELECT * FROM ex_student_class WHERE ex_student_class_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
        $chk->execute([':id' => $batchId]);
        $existing = $chk->fetch(PDO::FETCH_ASSOC);
        if (!is_array($existing)) {
            throw new NotFoundException('Alumni batch not found');
        }
        if ((int) $existing['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Alumni batch belongs to another school');
        }

        $gradYear = array_key_exists('graduation_year', $body)
            ? $this->toPositiveInt($body['graduation_year'])
            : ($existing['graduation_year'] !== null ? (int) $existing['graduation_year'] : null);
        $className = array_key_exists('class_name', $body) && is_string($body['class_name']) && trim($body['class_name']) !== ''
            ? trim($body['class_name'])
            : (string) ($existing['class_name'] ?? '');
        $desc = array_key_exists('description', $body) && is_string($body['description'])
            ? substr(trim($body['description']), 0, 500)
            : (string) ($existing['description'] ?? '');

        $upd = $this->pdo->prepare(
            'UPDATE ex_student_class
             SET graduation_year = :gy,
                 class_name = :cname,
                 description = :desc,
                 date_modified = NOW(6)
             WHERE ex_student_class_id = :id AND school_id = :sid'
        );
        $upd->bindValue(':gy', $gradYear, $gradYear === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $upd->bindValue(':cname', substr($className, 0, 150), PDO::PARAM_STR);
        $upd->bindValue(':desc', $desc, PDO::PARAM_STR);
        $upd->bindValue(':id', $batchId, PDO::PARAM_INT);
        $upd->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $upd->execute();

        $batches = $this->listAlumniBatches($session)['batches'];
        $matched = null;
        foreach ($batches as $b) {
            if ((int) $b['batch_id'] === $batchId) {
                $matched = $b;
                break;
            }
        }
        return ['batch' => $matched];
    }

    /**
     * `GET /api/v1/alumni/applications`
     *
     * @return array<string, mixed>
     */
    public function listAlumniApplications(AuthenticatedSession $session, ?string $statusFilter): array
    {
        $role = $session->requireRole();
        $isAdmin = in_array($role, ['principal', 'school_admin', 'main_admin', 'trustee'], true)
            || ($role === 'staff' && $session->activeSubRole === 'staff_type_a');

        if ($statusFilter !== null && $statusFilter !== '' && !in_array($statusFilter, ['pending', 'approved', 'rejected'], true)) {
            throw new ValidationException(['status' => 'status must be pending, approved, or rejected']);
        }

        $sql = 'SELECT esa.*, u.name AS applicant_name, u.email AS applicant_email, u.phone AS applicant_phone,
                       esc.class_name AS batch_name
                FROM ex_student_application esa
                INNER JOIN users u ON u.user_id = esa.user_id
                LEFT JOIN ex_student_class esc ON esc.ex_student_class_id = esa.ex_student_class_id
                WHERE (esa.is_deleted = 0 OR esa.is_deleted IS NULL)';
        $params = [];

        if ($isAdmin) {
            $schoolId = $session->requireSchoolId();
            $sql .= ' AND esa.school_id = :sid';
            $params[':sid'] = $schoolId;
        } else {
            $sql .= ' AND esa.user_id = :uid';
            $params[':uid'] = $session->userId;
        }

        if ($statusFilter === 'approved') {
            $sql .= ' AND esa.is_approved = 1';
        } elseif ($statusFilter === 'rejected') {
            $sql .= ' AND esa.is_rejected = 1';
        } elseif ($statusFilter === 'pending') {
            $sql .= ' AND COALESCE(esa.is_approved, 0) = 0 AND COALESCE(esa.is_rejected, 0) = 0';
        }
        $sql .= ' ORDER BY esa.ex_student_application_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $apps = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $apps[] = $this->mapAlumniApplicationRow($r);
        }

        return [
            'school_id' => $session->activeSchoolId,
            'applications' => $apps,
        ];
    }

    /**
     * `POST /api/v1/alumni/applications`
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function submitAlumniApplication(AuthenticatedSession $session, array $body): array
    {
        $this->assertAdultRole($session, 'alumni applications');
        $schoolId = $this->toPositiveInt($body['school_id'] ?? null) ?? $session->activeSchoolId;
        $gradYear = $this->toPositiveInt($body['graduation_year'] ?? null);
        $batchId = $this->toPositiveInt($body['ex_student_class_id'] ?? ($body['batch_id'] ?? null));
        $divId = $this->toPositiveInt($body['ex_student_division_id'] ?? null);
        $note = is_string($body['note'] ?? ($body['text'] ?? null))
            ? trim((string) ($body['note'] ?? $body['text']))
            : '';
        $occupation = is_string($body['current_occupation'] ?? null) && trim($body['current_occupation']) !== ''
            ? substr(trim($body['current_occupation']), 0, 255)
            : null;
        $proofDocId = $this->toPositiveInt($body['proof_document_id'] ?? null);

        $errors = [];
        if ($schoolId === null) {
            $errors['school_id'] = 'school_id is required';
        }
        if ($gradYear === null || $gradYear < 1950 || $gradYear > 2100) {
            $errors['graduation_year'] = 'graduation_year must be a valid 4-digit year';
        }
        if ($note === '') {
            $errors['note'] = 'Verification note / graduation details are required';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $schoolId */
        /** @var int $gradYear */
        $sChk = $this->pdo->prepare('SELECT school_id FROM prime_schools WHERE school_id = :id LIMIT 1');
        $sChk->execute([':id' => $schoolId]);
        if ($sChk->fetchColumn() === false) {
            throw new NotFoundException('School not found');
        }

        if ($batchId === null) {
            $bStmt = $this->pdo->prepare(
                'SELECT ex_student_class_id FROM ex_student_class WHERE school_id = :sid AND graduation_year = :gy AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
            );
            $bStmt->execute([':sid' => $schoolId, ':gy' => $gradYear]);
            $foundBid = $bStmt->fetchColumn();
            if ($foundBid !== false) {
                $batchId = (int) $foundBid;
            }
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO ex_student_application
                (school_id, user_id, graduation_year, ex_student_class_id, ex_student_division_id,
                 is_approved, is_deleted, is_rejected, has_text, has_image, text, proof_document_id,
                 current_occupation, date_created, date_modified)
             VALUES
                (:sid, :uid, :gy, :cid, :did, 0, 0, 0, 1, 0, :txt, :pdoc, :occ, NOW(6), NOW(6))'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':uid', $session->userId, PDO::PARAM_INT);
        $ins->bindValue(':gy', $gradYear, PDO::PARAM_INT);
        $ins->bindValue(':cid', $batchId, $batchId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':did', $divId, $divId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':txt', substr($note, 0, 500), PDO::PARAM_STR);
        $ins->bindValue(':pdoc', $proofDocId, $proofDocId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':occ', $occupation, $occupation === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->execute();
        $appId = (int) $this->pdo->lastInsertId();

        $appRow = $this->fetchAlumniApplicationOrFail($appId, $schoolId);
        return ['application' => $this->mapAlumniApplicationRow($appRow)];
    }

    /**
     * `POST /api/v1/alumni/applications/{application_id}/decide`
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function decideAlumniApplication(AuthenticatedSession $session, int $applicationId, array $body): array
    {
        $role = $this->requireAlumniAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $decision = is_string($body['decision'] ?? null) ? strtolower(trim($body['decision'])) : '';
        if (!in_array($decision, ['approve', 'reject'], true)) {
            throw new ValidationException(['decision' => 'decision must be approve or reject']);
        }

        $appRow = $this->fetchAlumniApplicationOrFail($applicationId, $schoolId);
        if ((int) ($appRow['user_id'] ?? 0) === $session->userId) {
            throw new ForbiddenException('forbidden_self_approval', 'You cannot approve or reject your own alumni membership request');
        }

        if ($decision === 'reject') {
            $reason = is_string($body['reason_rejected'] ?? ($body['reason'] ?? null)) && trim((string) ($body['reason_rejected'] ?? $body['reason'])) !== ''
                ? substr(trim((string) ($body['reason_rejected'] ?? $body['reason'])), 0, 150)
                : 'Graduation record could not be verified';

            $this->pdo->prepare(
                'UPDATE ex_student_application
                 SET is_approved = 0,
                     is_rejected = 1,
                     reason_rejected = :reason,
                     decided_by_prime_id = :pid,
                     decided_at = NOW(6),
                     date_modified = NOW(6)
                 WHERE ex_student_application_id = :id AND school_id = :sid'
            )->execute([
                ':reason' => $reason,
                ':pid' => $primeId,
                ':id' => $applicationId,
                ':sid' => $schoolId,
            ]);

            return [
                'decision' => 'reject',
                'ex_student_id' => null,
                'application' => $this->mapAlumniApplicationRow($this->fetchAlumniApplicationOrFail($applicationId, $schoolId)),
            ];
        }

        // Idempotent approval into prime_ex_students + ex_student_application_approved
        $applicantUserId = (int) $appRow['user_id'];
        $gradYear = $this->toPositiveInt($body['graduation_year'] ?? null)
            ?? ($appRow['graduation_year'] !== null ? (int) $appRow['graduation_year'] : 2025);
        $batchId = $this->toPositiveInt($body['ex_student_class_id'] ?? null)
            ?? ($appRow['ex_student_class_id'] !== null ? (int) $appRow['ex_student_class_id'] : null);
        $divId = $this->toPositiveInt($body['ex_student_division_id'] ?? null)
            ?? ($appRow['ex_student_division_id'] !== null ? (int) $appRow['ex_student_division_id'] : null);
        if ($batchId !== null && $divId === null) {
            $dLookup = $this->pdo->prepare(
                'SELECT ex_student_division_id FROM ex_student_division WHERE ex_student_class_id = :cid AND (is_deleted = 0 OR is_deleted IS NULL) ORDER BY ex_student_division_id ASC LIMIT 1'
            );
            $dLookup->execute([':cid' => $batchId]);
            $foundDiv = $dLookup->fetchColumn();
            if ($foundDiv !== false) {
                $divId = (int) $foundDiv;
            }
        }
        $higherEd = is_string($body['higher_education'] ?? null) && trim($body['higher_education']) !== ''
            ? substr(trim($body['higher_education']), 0, 255)
            : null;
        $isFeatured = !empty($body['is_featured_alumni']) ? 1 : 0;

        $this->pdo->beginTransaction();
        try {
            $uStmt = $this->pdo->prepare('SELECT user_id, name, email, phone, user_is FROM users WHERE user_id = :uid LIMIT 1');
            $uStmt->execute([':uid' => $applicantUserId]);
            $uRow = $uStmt->fetch(PDO::FETCH_ASSOC);
            if (!is_array($uRow)) {
                throw new NotFoundException('Applicant user not found');
            }

            $parts = preg_split('/\s+/', trim((string) ($uRow['name'] ?? 'Alumni Member'))) ?: ['Alumni'];
            $firstName = $parts[0] !== '' ? $parts[0] : 'Alumni';
            $lastName = count($parts) > 1 ? implode(' ', array_slice($parts, 1)) : '';
            $abb = strtoupper(substr(preg_replace('/[^A-Za-z]/', '', (string) ($uRow['name'] ?? 'ALM')) ?: 'ALM', 0, 3));

            $puStmt = $this->pdo->prepare(
                'SELECT user_prime_id FROM prime_users WHERE user_id = :uid AND school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
            );
            $puStmt->execute([':uid' => $applicantUserId, ':sid' => $schoolId]);
            $foundPuId = $puStmt->fetchColumn();

            if ($foundPuId !== false) {
                $applicantPrimeId = (int) $foundPuId;
            } else {
                $insPu = $this->pdo->prepare(
                    'INSERT INTO prime_users
                        (school_id, user_id, primary_account_type, default_account_type, user_abb,
                         first_name, middle_name, last_name, sex, date_of_birth, user_home_rectangle_image, user_home_square_image,
                         is_deleted, created_by_user_prime_id, date_created, date_modified)
                     VALUES
                        (:sid, :uid, "ex_student", "ex_student", :abb, :fn, "", :ln, "other", "2005-06-15", "", "", 0, :cpid, NOW(6), NOW(6))'
                );
                $insPu->execute([
                    ':sid' => $schoolId,
                    ':uid' => $applicantUserId,
                    ':abb' => $abb,
                    ':fn' => $firstName,
                    ':ln' => $lastName,
                    ':cpid' => $primeId,
                ]);
                $applicantPrimeId = (int) $this->pdo->lastInsertId();
            }

            if (strtolower((string) ($uRow['user_is'] ?? '')) === 'guest') {
                $this->pdo->prepare('UPDATE users SET user_is = "ex_student", date_modified = NOW(6) WHERE user_id = :uid')
                    ->execute([':uid' => $applicantUserId]);
            }

            $pesChk = $this->pdo->prepare(
                'SELECT ex_student_id FROM prime_ex_students WHERE school_id = :sid AND user_prime_id = :pid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
            );
            $pesChk->execute([':sid' => $schoolId, ':pid' => $applicantPrimeId]);
            $foundExId = $pesChk->fetchColumn();

            if ($foundExId !== false) {
                $exStudentId = (int) $foundExId;
                $updPes = $this->pdo->prepare(
                    'UPDATE prime_ex_students
                     SET ex_student_class_id = COALESCE(:cid, ex_student_class_id),
                         ex_student_division_id = COALESCE(:did, ex_student_division_id),
                         graduation_year = :gy,
                         current_occupation = COALESCE(:occ, current_occupation),
                         higher_education = COALESCE(:hed, higher_education),
                         date_modified = NOW(6)
                     WHERE ex_student_id = :id'
                );
                $updPes->bindValue(':cid', $batchId, $batchId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $updPes->bindValue(':did', $divId, $divId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $updPes->bindValue(':gy', $gradYear, PDO::PARAM_INT);
                $updPes->bindValue(':occ', $appRow['current_occupation'] ?? null, ($appRow['current_occupation'] ?? null) === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
                $updPes->bindValue(':hed', $higherEd, $higherEd === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
                $updPes->bindValue(':id', $exStudentId, PDO::PARAM_INT);
                $updPes->execute();
            } else {
                $insPes = $this->pdo->prepare(
                    'INSERT INTO prime_ex_students
                        (school_id, ex_student_class_id, ex_student_division_id, graduation_year, user_prime_id,
                         user_sub_account_type, contacts_set, is_deleted, ex_student_activate_app,
                         ex_student_first_name, ex_student_middle_name, ex_student_last_name, ex_student_abb,
                         ex_student_phone_number, ex_student_email_address, is_featured_alumnia,
                         current_occupation, higher_education, linkedin_or_bio,
                         created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                         date_created, date_modified)
                     VALUES
                        (:sid, :cid, :did, :gy, :upid,
                         "ex_student", 1, 0, 1,
                         :fn, "", :ln, :abb,
                         :phone, :email, :feat,
                         :occ, :hed, :bio,
                         :cpid, :caid, :crole,
                         NOW(6), NOW(6))'
                );
                $insPes->bindValue(':sid', $schoolId, PDO::PARAM_INT);
                $insPes->bindValue(':cid', $batchId, $batchId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $insPes->bindValue(':did', $divId, $divId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $insPes->bindValue(':gy', $gradYear, PDO::PARAM_INT);
                $insPes->bindValue(':upid', $applicantPrimeId, PDO::PARAM_INT);
                $insPes->bindValue(':fn', $firstName, PDO::PARAM_STR);
                $insPes->bindValue(':ln', $lastName, PDO::PARAM_STR);
                $insPes->bindValue(':abb', $abb, PDO::PARAM_STR);
                $insPes->bindValue(':phone', is_string($uRow['phone'] ?? null) ? $uRow['phone'] : null, is_string($uRow['phone'] ?? null) ? PDO::PARAM_STR : PDO::PARAM_NULL);
                $insPes->bindValue(':email', is_string($uRow['email'] ?? null) ? $uRow['email'] : null, is_string($uRow['email'] ?? null) ? PDO::PARAM_STR : PDO::PARAM_NULL);
                $insPes->bindValue(':feat', $isFeatured, PDO::PARAM_INT);
                $insPes->bindValue(':occ', is_string($appRow['current_occupation'] ?? null) ? $appRow['current_occupation'] : null, is_string($appRow['current_occupation'] ?? null) ? PDO::PARAM_STR : PDO::PARAM_NULL);
                $insPes->bindValue(':hed', $higherEd, $higherEd === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
                $insPes->bindValue(':bio', is_string($appRow['text'] ?? null) ? $appRow['text'] : null, is_string($appRow['text'] ?? null) ? PDO::PARAM_STR : PDO::PARAM_NULL);
                $insPes->bindValue(':cpid', $primeId, PDO::PARAM_INT);
                $insPes->bindValue(':caid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $insPes->bindValue(':crole', $session->activeSubRole ?? $role, PDO::PARAM_STR);
                $insPes->execute();
                $exStudentId = (int) $this->pdo->lastInsertId();
            }

            $apprChk = $this->pdo->prepare('SELECT ex_student_application_approved_id FROM ex_student_application_approved WHERE ex_student_application_id = :aid LIMIT 1');
            $apprChk->execute([':aid' => $applicationId]);
            if ($apprChk->fetchColumn() === false) {
                $insAppr = $this->pdo->prepare(
                    'INSERT INTO ex_student_application_approved
                        (ex_student_application_id, ex_student_id, created_by_user_prime_id,
                         created_by_user_account_id, created_by_user_sub_account_type, date_created, date_modified)
                     VALUES
                        (:aid, :exid, :cpid, :caid, :crole, NOW(6), NOW(6))'
                );
                $insAppr->bindValue(':aid', $applicationId, PDO::PARAM_INT);
                $insAppr->bindValue(':exid', $exStudentId, PDO::PARAM_INT);
                $insAppr->bindValue(':cpid', $primeId, PDO::PARAM_INT);
                $insAppr->bindValue(':caid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $insAppr->bindValue(':crole', $session->activeSubRole ?? $role, PDO::PARAM_STR);
                $insAppr->execute();
            }

            $this->pdo->prepare(
                'UPDATE ex_student_application
                 SET is_approved = 1,
                     is_rejected = 0,
                     reason_rejected = NULL,
                     ex_student_class_id = COALESCE(:cid, ex_student_class_id),
                     ex_student_division_id = COALESCE(:did, ex_student_division_id),
                     graduation_year = :gy,
                     decided_by_prime_id = :pid,
                     decided_at = NOW(6),
                     date_modified = NOW(6)
                 WHERE ex_student_application_id = :id'
            )->execute([
                ':cid' => $batchId,
                ':did' => $divId,
                ':gy' => $gradYear,
                ':pid' => $primeId,
                ':id' => $applicationId,
            ]);

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'decision' => 'approve',
            'ex_student_id' => $exStudentId,
            'application' => $this->mapAlumniApplicationRow($this->fetchAlumniApplicationOrFail($applicationId, $schoolId)),
        ];
    }

    /**
     * `GET /api/v1/alumni/directory?graduation_year=&q=`
     *
     * @return array<string, mixed>
     */
    public function listAlumniDirectory(AuthenticatedSession $session, ?int $graduationYear, ?string $queryText, ?int $querySchoolId = null): array
    {
        $role = $this->assertAdultRole($session, 'the alumni directory');
        $schoolId = $session->activeSchoolId;
        if ($schoolId === null || $schoolId <= 0) {
            throw new ForbiddenException('forbidden_school_context', 'An active school membership is required to view the alumni directory');
        }
        if ($querySchoolId !== null && $querySchoolId > 0 && $querySchoolId !== $schoolId) {
            throw new ForbiddenException('forbidden_cross_school', 'You can only view the alumni directory for your active school');
        }
        $canViewContactPii = in_array($role, ['principal', 'school_admin', 'main_admin'], true)
            || ($role === 'staff' && $session->activeSubRole === 'staff_type_a');

        $sql = 'SELECT pes.*,
                       COALESCE(pes.graduation_year, esc.graduation_year) AS resolved_graduation_year,
                       COALESCE(esc.class_name, "") AS batch_name,
                       COALESCE(esd.division_name, "") AS division_name
                FROM prime_ex_students pes
                LEFT JOIN ex_student_class esc ON esc.ex_student_class_id = pes.ex_student_class_id
                LEFT JOIN ex_student_division esd ON esd.ex_student_division_id = pes.ex_student_division_id
                WHERE pes.school_id = :sid AND (pes.is_deleted = 0 OR pes.is_deleted IS NULL)';
        $params = [':sid' => $schoolId];

        if ($graduationYear !== null) {
            $sql .= ' AND COALESCE(pes.graduation_year, esc.graduation_year) = :gy';
            $params[':gy'] = $graduationYear;
        }
        if ($queryText !== null && trim($queryText) !== '') {
            $escaped = str_replace(['\\', '%', '_'], ['\\\\', '\\%', '\\_'], trim($queryText));
            $like = '%' . $escaped . '%';
            $sql .= ' AND (
                CONCAT_WS(" ", pes.ex_student_first_name, pes.ex_student_last_name) LIKE :q1
                OR COALESCE(pes.current_occupation, "") LIKE :q2
                OR COALESCE(pes.higher_education, "") LIKE :q3
                OR COALESCE(esc.class_name, "") LIKE :q4
            )';
            $params[':q1'] = $like;
            $params[':q2'] = $like;
            $params[':q3'] = $like;
            $params[':q4'] = $like;
        }
        $sql .= ' ORDER BY COALESCE(pes.graduation_year, esc.graduation_year, 0) DESC, pes.ex_student_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $alumni = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $fullName = trim(implode(' ', array_filter([
                (string) ($r['ex_student_first_name'] ?? ''),
                (string) ($r['ex_student_middle_name'] ?? ''),
                (string) ($r['ex_student_last_name'] ?? ''),
            ])));
            $isSelf = $session->activePrimeId !== null && (int) $r['user_prime_id'] === $session->activePrimeId;
            $alumni[] = [
                'ex_student_id' => (int) $r['ex_student_id'],
                'school_id' => (int) $r['school_id'],
                'prime_id' => (int) $r['user_prime_id'],
                'name' => $fullName,
                'graduation_year' => $r['resolved_graduation_year'] !== null ? (int) $r['resolved_graduation_year'] : null,
                'ex_student_class_id' => $r['ex_student_class_id'] !== null ? (int) $r['ex_student_class_id'] : null,
                'batch_name' => (string) $r['batch_name'],
                'division_name' => (string) $r['division_name'],
                'email' => ($canViewContactPii || $isSelf) && is_string($r['ex_student_email_address'] ?? null) ? $r['ex_student_email_address'] : null,
                'phone' => ($canViewContactPii || $isSelf) && is_string($r['ex_student_phone_number'] ?? null) ? $r['ex_student_phone_number'] : null,
                'is_featured_alumni' => (int) ($r['is_featured_alumnia'] ?? 0) === 1,
                'current_occupation' => is_string($r['current_occupation'] ?? null) ? $r['current_occupation'] : null,
                'higher_education' => is_string($r['higher_education'] ?? null) ? $r['higher_education'] : null,
                'bio' => is_string($r['linkedin_or_bio'] ?? null) ? $r['linkedin_or_bio'] : null,
            ];
        }

        return [
            'school_id' => $schoolId,
            'alumni' => $alumni,
        ];
    }

    private function assertValidResumeDocument(AuthenticatedSession $session, int $resumeDocId): void
    {
        $stmt = $this->pdo->prepare(
            'SELECT document_id, category, visibility_scope, created_by_user_id, created_by_prime_id
             FROM dms_documents
             WHERE document_id = :id AND is_deleted = 0
             LIMIT 1'
        );
        $stmt->execute([':id' => $resumeDocId]);
        $doc = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($doc)) {
            throw new NotFoundException('Resume DMS document not found');
        }
        $cat = strtolower((string) ($doc['category'] ?? ''));
        $vis = strtolower((string) ($doc['visibility_scope'] ?? ''));
        $ownerUid = (int) ($doc['created_by_user_id'] ?? 0);
        $ownerPid = (int) ($doc['created_by_prime_id'] ?? 0);
        $isOwner = $ownerUid === $session->userId
            || ($session->activePrimeId !== null && $ownerPid === $session->activePrimeId);
        if ($cat !== 'resume' || $vis !== 'hr_confidential' || !$isOwner) {
            throw new ForbiddenException('forbidden_resume_document', 'Selected document must be your own confidential resume');
        }
    }

    // =========================================================================
    // INTERNAL HELPERS
    // =========================================================================

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function hydrateAssignmentRow(array $r): array
    {
        $taskId = (int) $r['assign_task_id'];

        $pStmt = $this->pdo->prepare(
            'SELECT atp.assign_task_people_id, atp.employee_id, atp.is_creator,
                    e.user_prime_id, e.user_sub_account_type,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS full_name
             FROM assign_task_people atp
             INNER JOIN employees e ON e.employee_id = atp.employee_id
             INNER JOIN prime_users pu ON pu.user_prime_id = e.user_prime_id
             WHERE atp.assign_task_id = :tid AND (atp.is_deleted = 0 OR atp.is_deleted IS NULL)
             ORDER BY atp.assign_task_people_id ASC'
        );
        $pStmt->execute([':tid' => $taskId]);
        $assignees = [];
        foreach ($pStmt->fetchAll(PDO::FETCH_ASSOC) as $p) {
            $assignees[] = [
                'assign_task_people_id' => (int) $p['assign_task_people_id'],
                'employee_id' => (int) $p['employee_id'],
                'prime_id' => (int) $p['user_prime_id'],
                'name' => trim((string) ($p['full_name'] ?? '')),
                'sub_role' => is_string($p['user_sub_account_type'] ?? null) ? $p['user_sub_account_type'] : null,
                'is_creator' => (int) ($p['is_creator'] ?? 0) === 1,
            ];
        }

        $sStmt = $this->pdo->prepare(
            'SELECT assign_step_id, step_number, step_title, is_step_completed, date_completed
             FROM assign_steps
             WHERE assign_task_id = :tid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY COALESCE(step_number, 0) ASC, assign_step_id ASC'
        );
        $sStmt->execute([':tid' => $taskId]);
        $steps = [];
        $doneCount = 0;
        foreach ($sStmt->fetchAll(PDO::FETCH_ASSOC) as $s) {
            $done = (int) $s['is_step_completed'] === 1;
            if ($done) {
                $doneCount++;
            }
            $steps[] = [
                'step_id' => (int) $s['assign_step_id'],
                'assign_step_id' => (int) $s['assign_step_id'],
                'step_number' => $s['step_number'] !== null ? (int) $s['step_number'] : (count($steps) + 1),
                'step_title' => (string) $s['step_title'],
                'is_completed' => $done,
                'completed_at' => $this->formatIsoUtc(is_string($s['date_completed'] ?? null) ? $s['date_completed'] : null),
            ];
        }
        $totalSteps = count($steps);
        $progress = $totalSteps > 0
            ? (int) round(($doneCount / $totalSteps) * 100)
            : ((int) ($r['is_closed'] ?? 0) === 1 ? 100 : 0);

        return [
            'task_id' => $taskId,
            'assign_task_id' => $taskId,
            'school_id' => (int) $r['school_id'],
            'title' => (string) $r['title'],
            'description' => (string) $r['description'],
            'priority' => (string) ($r['priority'] ?? 'medium'),
            'is_closed' => (int) ($r['is_closed'] ?? 0) === 1,
            'start_date' => $this->formatIsoUtc(is_string($r['start_date'] ?? null) ? $r['start_date'] : null),
            'due_date' => $this->formatIsoUtc(is_string($r['expiry_date'] ?? null) ? $r['expiry_date'] : null),
            'assignees' => $assignees,
            'steps' => $steps,
            'total_steps' => $totalSteps,
            'completed_steps' => $doneCount,
            'progress_percent' => $progress,
        ];
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function hydratePlanRow(array $r): array
    {
        $planId = (int) $r['plan_id'];

        $pStmt = $this->pdo->prepare(
            'SELECT pp.plan_people_id, pp.employee_id, pp.is_creator,
                    e.user_prime_id, e.user_sub_account_type,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS full_name
             FROM plan_people pp
             INNER JOIN employees e ON e.employee_id = pp.employee_id
             INNER JOIN prime_users pu ON pu.user_prime_id = e.user_prime_id
             WHERE pp.plan_id = :plid AND (pp.is_deleted = 0 OR pp.is_deleted IS NULL)
             ORDER BY pp.plan_people_id ASC'
        );
        $pStmt->execute([':plid' => $planId]);
        $assignees = [];
        foreach ($pStmt->fetchAll(PDO::FETCH_ASSOC) as $p) {
            $assignees[] = [
                'plan_people_id' => (int) $p['plan_people_id'],
                'employee_id' => (int) $p['employee_id'],
                'prime_id' => (int) $p['user_prime_id'],
                'name' => trim((string) ($p['full_name'] ?? '')),
                'sub_role' => is_string($p['user_sub_account_type'] ?? null) ? $p['user_sub_account_type'] : null,
                'is_creator' => (int) ($p['is_creator'] ?? 0) === 1,
            ];
        }

        $sStmt = $this->pdo->prepare(
            'SELECT plan_step_id, step_number, step_title, is_step_completed, date_completed
             FROM plan_steps
             WHERE plan_id = :plid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY COALESCE(step_number, 0) ASC, plan_step_id ASC'
        );
        $sStmt->execute([':plid' => $planId]);
        $steps = [];
        $doneCount = 0;
        foreach ($sStmt->fetchAll(PDO::FETCH_ASSOC) as $s) {
            $done = (int) ($s['is_step_completed'] ?? 0) === 1;
            if ($done) {
                $doneCount++;
            }
            $steps[] = [
                'step_id' => (int) $s['plan_step_id'],
                'plan_step_id' => (int) $s['plan_step_id'],
                'step_number' => $s['step_number'] !== null ? (int) $s['step_number'] : (count($steps) + 1),
                'step_title' => (string) ($s['step_title'] ?? ''),
                'is_completed' => $done,
                'completed_at' => $this->formatIsoUtc(is_string($s['date_completed'] ?? null) ? $s['date_completed'] : null),
            ];
        }
        $totalSteps = count($steps);
        $progress = $totalSteps > 0
            ? (int) round(($doneCount / $totalSteps) * 100)
            : ((int) ($r['is_closed'] ?? 0) === 1 ? 100 : 0);

        return [
            'plan_id' => $planId,
            'school_id' => (int) $r['school_id'],
            'title' => (string) $r['title'],
            'description' => (string) $r['description'],
            'priority' => (string) ($r['priority'] ?? 'medium'),
            'is_closed' => (int) ($r['is_closed'] ?? 0) === 1,
            'start_date' => $this->formatIsoUtc(is_string($r['start_date'] ?? null) ? $r['start_date'] : null),
            'due_date' => $this->formatIsoUtc(is_string($r['expiry_date'] ?? null) ? $r['expiry_date'] : null),
            'assignees' => $assignees,
            'steps' => $steps,
            'total_steps' => $totalSteps,
            'completed_steps' => $doneCount,
            'progress_percent' => $progress,
        ];
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function mapVacancyRow(array $r): array
    {
        return [
            'vacancy_id' => (int) $r['vacancy_id'],
            'school_id' => $r['school_id'] !== null ? (int) $r['school_id'] : null,
            'school_title' => (string) ($r['school_title'] ?? ''),
            'title' => (string) ($r['title'] ?? ''),
            'role_type' => (string) ($r['role_type'] ?? 'teacher'),
            'employment_type' => (string) ($r['employment_type'] ?? 'full_time'),
            'subject_id' => $r['subject_id'] !== null ? (int) $r['subject_id'] : null,
            'subject_title' => (string) ($r['subject_title'] ?? ''),
            'experience_years' => (int) ($r['experience_years'] ?? ($r['exp_years_min'] ?? 0)),
            'salary_range' => is_string($r['salary_range'] ?? null) ? $r['salary_range'] : null,
            'description' => (string) ($r['description'] ?? ''),
            'is_open' => (int) ($r['is_closed'] ?? 0) === 0,
            'number_of_applicants' => (int) ($r['number_of_applicants'] ?? 0),
            'created_at' => $this->formatIsoUtc(is_string($r['date_created'] ?? null) ? $r['date_created'] : null),
        ];
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function mapVacancyReplyRow(array $r): array
    {
        $resDocId = $r['resume_document_id'] !== null ? (int) $r['resume_document_id'] : null;
        return [
            'vacancy_reply_id' => (int) $r['vacancy_reply_id'],
            'vacancy_id' => (int) $r['vacancy_id'],
            'vacancy_title' => (string) ($r['vacancy_title'] ?? ''),
            'role_type' => (string) ($r['role_type'] ?? 'teacher'),
            'candidate_user_id' => (int) $r['candidate_user_id'],
            'candidate_name' => (string) ($r['candidate_name'] ?? ''),
            'candidate_email' => is_string($r['candidate_email'] ?? null) ? $r['candidate_email'] : null,
            'candidate_phone' => is_string($r['candidate_phone'] ?? null) ? $r['candidate_phone'] : null,
            'highest_qualification' => is_string($r['highest_qualification'] ?? null) ? $r['highest_qualification'] : null,
            'experience_years' => $r['candidate_exp'] !== null ? (int) $r['candidate_exp'] : 0,
            'cover_note' => (string) ($r['cover_note'] ?? ''),
            'resume_document_id' => $resDocId,
            'resume_preview_url' => $resDocId !== null ? "/api/v1/dms/documents/{$resDocId}/preview" : null,
            'status' => (string) ($r['application_status'] ?? 'applied'),
            'interview_date' => is_string($r['interview_date'] ?? null) ? $r['interview_date'] : null,
            'interview_time' => is_string($r['interview_time'] ?? null) ? $r['interview_time'] : null,
            'interview_notes' => is_string($r['interview_notes'] ?? null) ? $r['interview_notes'] : null,
            'applied_at' => $this->formatIsoUtc(is_string($r['date_created'] ?? null) ? $r['date_created'] : null),
        ];
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function mapAlumniApplicationRow(array $r): array
    {
        $status = (int) ($r['is_approved'] ?? 0) === 1
            ? 'approved'
            : ((int) ($r['is_rejected'] ?? 0) === 1 ? 'rejected' : 'pending');
        $proofId = $r['proof_document_id'] !== null ? (int) $r['proof_document_id'] : null;

        return [
            'application_id' => (int) $r['ex_student_application_id'],
            'ex_student_application_id' => (int) $r['ex_student_application_id'],
            'school_id' => (int) $r['school_id'],
            'user_id' => (int) $r['user_id'],
            'applicant_name' => (string) ($r['applicant_name'] ?? ''),
            'applicant_email' => is_string($r['applicant_email'] ?? null) ? $r['applicant_email'] : null,
            'applicant_phone' => is_string($r['applicant_phone'] ?? null) ? $r['applicant_phone'] : null,
            'graduation_year' => $r['graduation_year'] !== null ? (int) $r['graduation_year'] : null,
            'ex_student_class_id' => $r['ex_student_class_id'] !== null ? (int) $r['ex_student_class_id'] : null,
            'batch_name' => (string) ($r['batch_name'] ?? ''),
            'ex_student_division_id' => $r['ex_student_division_id'] !== null ? (int) $r['ex_student_division_id'] : null,
            'status' => $status,
            'note' => (string) ($r['text'] ?? ''),
            'current_occupation' => is_string($r['current_occupation'] ?? null) ? $r['current_occupation'] : null,
            'proof_document_id' => $proofId,
            'reason_rejected' => is_string($r['reason_rejected'] ?? null) ? $r['reason_rejected'] : null,
            'created_at' => $this->formatIsoUtc(is_string($r['date_created'] ?? null) ? $r['date_created'] : null),
        ];
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchAssignmentRowOrFail(int $taskId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare('SELECT * FROM assign_task WHERE assign_task_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
        $stmt->execute([':id' => $taskId]);
        $r = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($r)) {
            throw new NotFoundException('Workflow assignment not found');
        }
        if ((int) $r['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Assignment belongs to another school');
        }
        return $r;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchPlanRowOrFail(int $planId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare('SELECT * FROM plan WHERE plan_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
        $stmt->execute([':id' => $planId]);
        $r = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($r)) {
            throw new NotFoundException('Workflow plan not found');
        }
        if ((int) $r['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Plan belongs to another school');
        }
        return $r;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchVacancyOrFail(int $vacancyId, ?int $expectedSchoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT v.*, COALESCE(s.subject_title, "") AS subject_title,
                    COALESCE(gs.title, "") AS school_title
             FROM vacancy v
             LEFT JOIN subjects s ON s.subject_id = v.subject_id
             LEFT JOIN prime_schools ps ON ps.school_id = v.school_id
             LEFT JOIN guest_schools gs ON gs.guest_school_id = ps.guest_school_id
             WHERE v.vacancy_id = :id AND (v.is_deleted = 0 OR v.is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':id' => $vacancyId]);
        $r = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($r)) {
            throw new NotFoundException('Vacancy not found');
        }
        if ($expectedSchoolId !== null && $r['school_id'] !== null && (int) $r['school_id'] !== $expectedSchoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Vacancy belongs to another school');
        }
        return $r;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchAlumniApplicationOrFail(int $applicationId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT esa.*, u.name AS applicant_name, u.email AS applicant_email, u.phone AS applicant_phone,
                    esc.class_name AS batch_name
             FROM ex_student_application esa
             INNER JOIN users u ON u.user_id = esa.user_id
             LEFT JOIN ex_student_class esc ON esc.ex_student_class_id = esa.ex_student_class_id
             WHERE esa.ex_student_application_id = :id AND (esa.is_deleted = 0 OR esa.is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':id' => $applicationId]);
        $r = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($r)) {
            throw new NotFoundException('Alumni application not found');
        }
        if ((int) $r['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Alumni application belongs to another school');
        }
        return $r;
    }

    private function ensureEmployeeForPrimeUser(int $schoolId, int $primeId, ?string $hintSubRole): int
    {
        $puStmt = $this->pdo->prepare(
            'SELECT school_id, default_account_type FROM prime_users WHERE user_prime_id = :pid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
        );
        $puStmt->execute([':pid' => $primeId]);
        $pu = $puStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($pu) || (int) $pu['school_id'] !== $schoolId) {
            throw new ValidationException(['assignee_prime_ids' => "Prime user #{$primeId} does not belong to active school"]);
        }

        $empStmt = $this->pdo->prepare(
            'SELECT employee_id FROM employees WHERE school_id = :sid AND user_prime_id = :pid AND (is_deleted = 0 OR is_deleted IS NULL) ORDER BY employee_id ASC LIMIT 1'
        );
        $empStmt->execute([':sid' => $schoolId, ':pid' => $primeId]);
        $found = $empStmt->fetchColumn();
        if ($found !== false) {
            return (int) $found;
        }

        $subRole = $hintSubRole ?? (string) ($pu['default_account_type'] ?? 'staff');
        $regCode = sprintf('EMP-S%d-P%d', $schoolId, $primeId);
        $ins = $this->pdo->prepare(
            'INSERT INTO employees
                (employee_reg_id, user_prime_id, school_id, user_sub_account_type, number_of_working_hours,
                 is_deleted, date_created, date_modified)
             VALUES
                (:reg, :pid, :sid, :sub, 8, 0, NOW(6), NOW(6))'
        );
        $ins->execute([
            ':reg' => $regCode,
            ':pid' => $primeId,
            ':sid' => $schoolId,
            ':sub' => $subRole,
        ]);
        return (int) $this->pdo->lastInsertId();
    }

    /**
     * @return array{0: ?int, 1: ?int, 2: ?int}
     */
    private function resolveCurriculumAncestorsForSubject(?int $subjectId): array
    {
        if ($subjectId === null) {
            return [null, null, null];
        }
        $stmt = $this->pdo->prepare(
            'SELECT s.course_id, s.course_year_id, c.stream_id
             FROM subjects s
             LEFT JOIN courses c ON c.course_id = s.course_id
             WHERE s.subject_id = :id LIMIT 1'
        );
        $stmt->execute([':id' => $subjectId]);
        $r = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($r)) {
            throw new ValidationException(['subject_id' => 'subject_id not found']);
        }
        return [
            $r['stream_id'] !== null ? (int) $r['stream_id'] : null,
            $r['course_id'] !== null ? (int) $r['course_id'] : null,
            $r['course_year_id'] !== null ? (int) $r['course_year_id'] : null,
        ];
    }

    /**
     * @return list<int>
     */
    private function parsePrimeIdList(mixed $raw): array
    {
        if (!is_array($raw)) {
            return [];
        }
        $ids = [];
        foreach ($raw as $v) {
            $id = $this->toPositiveInt($v);
            if ($id !== null) {
                $ids[] = $id;
            }
        }
        return array_values(array_unique($ids));
    }

    /**
     * @return list<array{title: string, is_completed: bool}>
     */
    private function parseStepInputList(mixed $raw): array
    {
        if (!is_array($raw)) {
            return [];
        }
        $steps = [];
        foreach ($raw as $idx => $entry) {
            if (is_string($entry)) {
                $t = trim($entry);
                if ($t === '') {
                    throw new ValidationException(["steps.{$idx}" => 'Step title cannot be empty']);
                }
                $steps[] = ['title' => $t, 'is_completed' => false];
            } elseif (is_array($entry)) {
                $t = is_string($entry['step_title'] ?? ($entry['title'] ?? null))
                    ? trim((string) ($entry['step_title'] ?? $entry['title']))
                    : '';
                if ($t === '') {
                    throw new ValidationException(["steps.{$idx}" => 'Step title is required']);
                }
                $steps[] = [
                    'title' => $t,
                    'is_completed' => !empty($entry['is_completed']),
                ];
            }
        }
        return $steps;
    }

    private function assertAdultRole(AuthenticatedSession $session, string $context): string
    {
        $role = $session->requireRole();
        if (in_array($role, ['student', 'junior_kids'], true) || $session->activeSubRole === 'junior_kids') {
            throw new ForbiddenException('forbidden_minor_access', "Under-18 accounts cannot access {$context}");
        }
        return $role;
    }

    /**
     * @param array<string, mixed> $row
     */
    private function assertCanModifyWorkItem(AuthenticatedSession $session, array $row, string $label): void
    {
        $role = $session->requireRole();
        if (in_array($role, ['school_admin', 'main_admin'], true)) {
            return;
        }
        $creatorPrimeId = (int) ($row['created_by_prime_id'] ?? 0);
        if ($creatorPrimeId > 0 && $session->activePrimeId !== null && $creatorPrimeId === $session->activePrimeId) {
            return;
        }
        throw new ForbiddenException('forbidden_role', "Only the creator or a school administrator can modify or delete this {$label}");
    }

    private function requireWorkflowReader(AuthenticatedSession $session): string
    {
        $role = $session->requireRole();
        if (in_array($role, ['teacher', 'staff', 'principal', 'school_admin', 'main_admin', 'trustee'], true)) {
            return $role;
        }
        throw new ForbiddenException('forbidden_role', 'Staff workflows require teacher, staff, principal, or school_admin privileges');
    }

    private function requireWorkflowWriter(AuthenticatedSession $session): string
    {
        $role = $session->requireRole();
        if (in_array($role, ['teacher', 'staff', 'principal', 'school_admin', 'main_admin'], true)) {
            return $role;
        }
        throw new ForbiddenException('forbidden_role', 'Modifying staff workflows requires teacher, staff, principal, or school_admin privileges');
    }

    private function requireVacancyManager(AuthenticatedSession $session, bool $allowGuardianTutor, bool $allowTrusteeRead = false): string
    {
        $role = $session->requireRole();
        if (in_array($role, ['principal', 'school_admin', 'main_admin'], true)) {
            return $role;
        }
        if ($role === 'staff' && $session->activeSubRole === 'staff_type_b') {
            return $role;
        }
        if ($allowGuardianTutor && $role === 'guardian') {
            return $role;
        }
        if ($allowTrusteeRead && $role === 'trustee') {
            return $role;
        }
        throw new ForbiddenException('forbidden_role', 'Insufficient privileges to manage vacancies');
    }

    private function requireAlumniAdmin(AuthenticatedSession $session): string
    {
        $role = $session->requireRole();
        if (in_array($role, ['principal', 'school_admin', 'main_admin'], true)) {
            return $role;
        }
        if ($role === 'staff' && $session->activeSubRole === 'staff_type_a') {
            return $role;
        }
        throw new ForbiddenException('forbidden_role', 'Managing alumni batches and approvals requires Registrar (staff_type_a), principal, or school_admin');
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
}
