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
use RuntimeException;

final class EvaluationService
{
    private const TARGET_TYPES = ['student', 'teacher', 'staff'];
    private const DIMENSION_KEYS = [
        'academics_mastery',
        'discipline_punctuality',
        'participation_teamwork',
        'communication',
        'initiative_growth',
    ];

    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService
    ) {
    }

    /**
     * Lists 5-dimension 360-degree evaluations scoped by tenant and caller role.
     *
     * @return array<string, mixed>
     */
    public function listEvaluations(
        AuthenticatedSession $session,
        ?string $targetType,
        ?int $targetId,
        ?string $evaluationMonth
    ): array {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $normType = $targetType !== null ? strtolower(trim($targetType)) : null;
        if ($normType === '') {
            $normType = null;
        }
        if ($normType !== null && !in_array($normType, self::TARGET_TYPES, true)) {
            throw new ValidationException(['target_type' => 'target_type must be student, teacher, or staff']);
        }
        if ($evaluationMonth !== null && !preg_match('/^\d{4}-\d{2}$/', $evaluationMonth)) {
            throw new ValidationException(['evaluation_month' => 'evaluation_month must be YYYY-MM']);
        }

        $sql = 'SELECT ev.*,
                       COALESCE(s.subject_title, "") AS subject_title,
                       TRIM(CONCAT_WS(" ", eval_u.first_name, NULLIF(eval_u.middle_name, ""), eval_u.last_name)) AS evaluator_name,
                       TRIM(CONCAT_WS(" ", tgt_u.first_name, NULLIF(tgt_u.middle_name, ""), tgt_u.last_name)) AS target_user_name,
                       TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name,
                       TRIM(CONCAT_WS(" ", pt.teacher_first_name, NULLIF(pt.teacher_middle_name, ""), pt.teacher_last_name)) AS teacher_name,
                       TRIM(CONCAT_WS(" ", pst.staff_first_name, NULLIF(pst.staff_middle_name, ""), pst.staff_last_name)) AS staff_name
                FROM aya_evaluations ev
                LEFT JOIN subjects s ON s.subject_id = ev.subject_id
                LEFT JOIN prime_users eval_u ON eval_u.user_prime_id = ev.evaluator_prime_id
                LEFT JOIN prime_users tgt_u ON tgt_u.user_prime_id = ev.target_prime_id
                LEFT JOIN prime_students ps ON ev.target_type = "student" AND ps.student_id = ev.target_id
                LEFT JOIN prime_teachers pt ON ev.target_type = "teacher" AND pt.teacher_id = ev.target_id
                LEFT JOIN prime_staff pst ON ev.target_type = "staff" AND pst.staff_id = ev.target_id
                WHERE ev.school_id = :sid AND ev.is_deleted = 0';
        $params = [':sid' => $schoolId];

        // Role-based visibility filtering
        if (in_array($role, ['student', 'junior_kids'], true)) {
            $ownStudentId = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($ownStudentId === null) {
                throw new ForbiddenException('forbidden_role', 'Student profile not found in active school');
            }
            if ($normType !== null && $normType !== 'student') {
                throw new ForbiddenException('forbidden_role', 'Students may only view their own student evaluations');
            }
            if ($targetId !== null && $targetId !== $ownStudentId) {
                throw new ForbiddenException('forbidden_child_link', 'Students may only view their own evaluations');
            }
            $sql .= ' AND ev.target_type = "student" AND ev.target_id = :own_stuid';
            $params[':own_stuid'] = $ownStudentId;
        } elseif ($role === 'guardian') {
            if ($normType !== null && $normType !== 'student') {
                throw new ForbiddenException('forbidden_role', 'Guardians may only view linked child evaluations');
            }
            $childId = $targetId ?? $session->activeStudentId;
            if ($childId === null) {
                $children = $this->authService->getLinkedChildren($primeId, $schoolId);
                if ($children === []) {
                    throw new ForbiddenException('forbidden_child_link', 'No linked child found in active school');
                }
                $childId = (int) $children[0]['student_id'];
            }
            $this->authService->assertGuardianChildLink($primeId, $schoolId, $childId);
            $sql .= ' AND ev.target_type = "student" AND ev.target_id = :child_stuid';
            $params[':child_stuid'] = $childId;
        } elseif ($role === 'teacher') {
            $subordinatePrimeIds = $this->findSubordinatePrimeIds($schoolId, $primeId);
            $allowedPrimeIds = array_values(array_unique(array_merge([$primeId], $subordinatePrimeIds)));
            $inPlaceholders = [];
            foreach ($allowedPrimeIds as $idx => $pid) {
                $ph = ":t_pid_{$idx}";
                $inPlaceholders[] = $ph;
                $params[$ph] = $pid;
            }
            $inSql = implode(', ', $inPlaceholders);
            $sql .= " AND (ev.target_type = 'student' OR ev.evaluator_prime_id = :eval_me OR ev.target_prime_id IN ({$inSql}))";
            $params[':eval_me'] = $primeId;
        } elseif ($role === 'staff' && !$this->isHrStaff($session)) {
            $subordinatePrimeIds = $this->findSubordinatePrimeIds($schoolId, $primeId);
            $allowedPrimeIds = array_values(array_unique(array_merge([$primeId], $subordinatePrimeIds)));
            $inPlaceholders = [];
            foreach ($allowedPrimeIds as $idx => $pid) {
                $ph = ":s_pid_{$idx}";
                $inPlaceholders[] = $ph;
                $params[$ph] = $pid;
            }
            $inSql = implode(', ', $inPlaceholders);
            $sql .= " AND (ev.evaluator_prime_id = :eval_me OR ev.target_prime_id IN ({$inSql}))";
            $params[':eval_me'] = $primeId;
        } elseif (!in_array($role, ['principal', 'school_admin', 'main_admin', 'trustee', 'staff'], true)) {
            throw new ForbiddenException('forbidden_role', 'Insufficient privileges to view evaluations');
        }

        if ($normType !== null) {
            $sql .= ' AND ev.target_type = :ttype';
            $params[':ttype'] = $normType;
        }
        if ($targetId !== null) {
            $sql .= ' AND ev.target_id = :tid';
            $params[':tid'] = $targetId;
        }
        if ($evaluationMonth !== null) {
            $sql .= ' AND ev.evaluation_month = :emonth';
            $params[':emonth'] = $evaluationMonth;
        }

        $sql .= ' ORDER BY ev.evaluation_month DESC, ev.evaluation_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $evaluations = [];
        $sums = [
            'academics_mastery' => 0.0,
            'discipline_punctuality' => 0.0,
            'participation_teamwork' => 0.0,
            'communication' => 0.0,
            'initiative_growth' => 0.0,
            'overall_score' => 0.0,
        ];

        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $mapped = $this->mapEvaluationRow($row);
            $evaluations[] = $mapped;
            foreach (self::DIMENSION_KEYS as $dk) {
                $sums[$dk] += (float) $mapped[$dk];
            }
            $sums['overall_score'] += (float) $mapped['overall_score'];
        }

        $count = count($evaluations);
        $averages = [
            'count' => $count,
            'academics_mastery' => $count > 0 ? round($sums['academics_mastery'] / $count, 2) : null,
            'discipline_punctuality' => $count > 0 ? round($sums['discipline_punctuality'] / $count, 2) : null,
            'participation_teamwork' => $count > 0 ? round($sums['participation_teamwork'] / $count, 2) : null,
            'communication' => $count > 0 ? round($sums['communication'] / $count, 2) : null,
            'initiative_growth' => $count > 0 ? round($sums['initiative_growth'] / $count, 2) : null,
            'overall_score' => $count > 0 ? round($sums['overall_score'] / $count, 2) : null,
        ];

        return [
            'school_id' => $schoolId,
            'evaluations' => $evaluations,
            'dimension_averages' => $averages,
        ];
    }

    /**
     * Creates or updates a 5-dimension 360-degree evaluation (`POST /api/v1/evaluations`).
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function upsertEvaluation(AuthenticatedSession $session, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        if (!in_array($role, ['teacher', 'staff', 'principal', 'school_admin', 'main_admin'], true)) {
            throw new ForbiddenException('forbidden_role', 'Only faculty, HR/supervisors, and school leadership may submit evaluations');
        }

        $targetType = is_string($body['target_type'] ?? null) ? strtolower(trim($body['target_type'])) : '';
        $targetId = $this->toPositiveInt($body['target_id'] ?? null);
        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $evaluationMonth = is_string($body['evaluation_month'] ?? null) && trim($body['evaluation_month']) !== ''
            ? trim($body['evaluation_month'])
            : (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format('Y-m');

        $dimSource = isset($body['dimensions']) && is_array($body['dimensions']) ? $body['dimensions'] : $body;
        $dims = [];
        $errors = [];

        if (!in_array($targetType, self::TARGET_TYPES, true)) {
            $errors['target_type'] = 'target_type must be student, teacher, or staff';
        }
        if ($targetId === null) {
            $errors['target_id'] = 'target_id must be a positive integer';
        }
        if (!preg_match('/^\d{4}-\d{2}$/', $evaluationMonth)) {
            $errors['evaluation_month'] = 'evaluation_month must be YYYY-MM';
        }

        foreach (self::DIMENSION_KEYS as $dk) {
            $rawVal = $dimSource[$dk] ?? ($body[$dk] ?? null);
            $intVal = $this->toPositiveInt($rawVal);
            if ($intVal === null || $intVal < 1 || $intVal > 5) {
                $errors[$dk] = "{$dk} must be an integer between 1 and 5";
            } else {
                $dims[$dk] = $intVal;
            }
        }

        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $targetId */
        if ($subjectId !== null) {
            $subSt = $this->pdo->prepare('SELECT subject_id FROM subjects WHERE subject_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
            $subSt->execute([':id' => $subjectId]);
            if ($subSt->fetchColumn() === false) {
                throw new NotFoundException('Subject not found');
            }
        }

        $targetInfo = $this->resolveTargetEntityOrFail($targetType, $targetId, $schoolId);
        $targetPrimeId = $targetInfo['prime_id'];

        // Role & supervisor authorization checks
        $isLeadership = in_array($role, ['principal', 'school_admin', 'main_admin'], true);
        $isHr = $this->isHrStaff($session);

        if (!$isLeadership && $targetPrimeId !== null && $targetPrimeId === $primeId) {
            throw new ForbiddenException('forbidden_self_evaluation', 'Users may not submit a 360-degree evaluation for themselves');
        }

        if (!$isLeadership && !$isHr) {
            if ($role === 'teacher') {
                if ($targetType !== 'student') {
                    $subordinates = $this->findSubordinatePrimeIds($schoolId, $primeId);
                    if ($targetPrimeId === null || !in_array($targetPrimeId, $subordinates, true)) {
                        throw new ForbiddenException(
                            'forbidden_supervisor_scope',
                            'Teachers may only evaluate students or direct subordinates in their reporting hierarchy'
                        );
                    }
                }
            } else {
                // Non-HR staff may only evaluate direct/transitive subordinates
                $subordinates = $this->findSubordinatePrimeIds($schoolId, $primeId);
                if ($targetPrimeId === null || !in_array($targetPrimeId, $subordinates, true)) {
                    throw new ForbiddenException(
                        'forbidden_supervisor_scope',
                        'Staff members may only evaluate direct subordinates in their reporting hierarchy'
                    );
                }
            }
        }

        $strengthsNote = is_string($body['strengths_note'] ?? null) && trim($body['strengths_note']) !== ''
            ? substr(trim($body['strengths_note']), 0, 500)
            : null;
        $improvementNote = is_string($body['improvement_note'] ?? null) && trim($body['improvement_note']) !== ''
            ? substr(trim($body['improvement_note']), 0, 500)
            : null;

        $overallScore = round(array_sum($dims) / 5.0, 2);

        $ins = $this->pdo->prepare(
            'INSERT INTO aya_evaluations
                (school_id, target_type, target_id, target_prime_id, subject_id, evaluation_month,
                 academics_mastery, discipline_punctuality, participation_teamwork, communication, initiative_growth,
                 overall_score, strengths_note, improvement_note, evaluator_prime_id, evaluator_role,
                 is_deleted, created_at, updated_at)
             VALUES
                (:sid, :ttype, :tid, :tpid, :sub, :emonth,
                 :d1, :d2, :d3, :d4, :d5,
                 :overall, :str_note, :imp_note, :epid, :erole,
                 0, NOW(6), NOW(6))
             ON DUPLICATE KEY UPDATE
                target_prime_id = VALUES(target_prime_id),
                subject_id = COALESCE(VALUES(subject_id), subject_id),
                academics_mastery = VALUES(academics_mastery),
                discipline_punctuality = VALUES(discipline_punctuality),
                participation_teamwork = VALUES(participation_teamwork),
                communication = VALUES(communication),
                initiative_growth = VALUES(initiative_growth),
                overall_score = VALUES(overall_score),
                strengths_note = VALUES(strengths_note),
                improvement_note = VALUES(improvement_note),
                evaluator_role = VALUES(evaluator_role),
                is_deleted = 0,
                updated_at = NOW(6)'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':ttype', $targetType, PDO::PARAM_STR);
        $ins->bindValue(':tid', $targetId, PDO::PARAM_INT);
        $ins->bindValue(':tpid', $targetPrimeId, $targetPrimeId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':sub', $subjectId, $subjectId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':emonth', $evaluationMonth, PDO::PARAM_STR);
        $ins->bindValue(':d1', $dims['academics_mastery'], PDO::PARAM_INT);
        $ins->bindValue(':d2', $dims['discipline_punctuality'], PDO::PARAM_INT);
        $ins->bindValue(':d3', $dims['participation_teamwork'], PDO::PARAM_INT);
        $ins->bindValue(':d4', $dims['communication'], PDO::PARAM_INT);
        $ins->bindValue(':d5', $dims['initiative_growth'], PDO::PARAM_INT);
        $ins->bindValue(':overall', $overallScore);
        $ins->bindValue(':str_note', $strengthsNote, $strengthsNote === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':imp_note', $improvementNote, $improvementNote === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':epid', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':erole', $role, PDO::PARAM_STR);
        $ins->execute();

        if ($targetType === 'student') {
            $this->syncLegacyEvaluateStudent($schoolId, $targetId, $subjectId, $overallScore);
        }

        $fetch = $this->pdo->prepare(
            'SELECT ev.*,
                    COALESCE(s.subject_title, "") AS subject_title,
                    TRIM(CONCAT_WS(" ", eval_u.first_name, NULLIF(eval_u.middle_name, ""), eval_u.last_name)) AS evaluator_name,
                    TRIM(CONCAT_WS(" ", tgt_u.first_name, NULLIF(tgt_u.middle_name, ""), tgt_u.last_name)) AS target_user_name,
                    TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name,
                    TRIM(CONCAT_WS(" ", pt.teacher_first_name, NULLIF(pt.teacher_middle_name, ""), pt.teacher_last_name)) AS teacher_name,
                    TRIM(CONCAT_WS(" ", pst.staff_first_name, NULLIF(pst.staff_middle_name, ""), pst.staff_last_name)) AS staff_name
             FROM aya_evaluations ev
             LEFT JOIN subjects s ON s.subject_id = ev.subject_id
             LEFT JOIN prime_users eval_u ON eval_u.user_prime_id = ev.evaluator_prime_id
             LEFT JOIN prime_users tgt_u ON tgt_u.user_prime_id = ev.target_prime_id
             LEFT JOIN prime_students ps ON ev.target_type = "student" AND ps.student_id = ev.target_id
             LEFT JOIN prime_teachers pt ON ev.target_type = "teacher" AND pt.teacher_id = ev.target_id
             LEFT JOIN prime_staff pst ON ev.target_type = "staff" AND pst.staff_id = ev.target_id
             WHERE ev.school_id = :sid AND ev.target_type = :ttype AND ev.target_id = :tid
               AND ev.evaluation_month = :emonth AND ev.evaluator_prime_id = :epid
             LIMIT 1'
        );
        $fetch->execute([
            ':sid' => $schoolId,
            ':ttype' => $targetType,
            ':tid' => $targetId,
            ':emonth' => $evaluationMonth,
            ':epid' => $primeId,
        ]);
        $saved = $fetch->fetch(PDO::FETCH_ASSOC);
        if (!is_array($saved)) {
            throw new RuntimeException('Failed to reload saved evaluation');
        }

        return [
            'evaluation' => $this->mapEvaluationRow($saved),
        ];
    }

    /**
     * Returns the Supervisor -> Subordinate reporting tree (`employee_supervisors`)
     * enriched with 360-degree evaluation score averages (`GET /api/v1/evaluations/hierarchy`).
     *
     * @return array<string, mixed>
     */
    public function getEvaluationHierarchy(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();
        $role = $session->requireRole();

        if (!in_array($role, ['teacher', 'staff', 'principal', 'school_admin', 'main_admin', 'trustee'], true)) {
            throw new ForbiddenException('forbidden_role', 'Only school faculty, staff, and leadership may view the reporting hierarchy');
        }

        $empStmt = $this->pdo->prepare(
            'SELECT e.employee_id, e.employee_reg_id, e.user_prime_id, e.user_account_id, e.user_sub_account_type,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS full_name,
                    COALESCE(pt.teacher_job_title, pst.staff_job_title, pp.principal_job_title, e.user_sub_account_type) AS job_title
             FROM employees e
             INNER JOIN prime_users pu ON pu.user_prime_id = e.user_prime_id
             LEFT JOIN prime_teachers pt ON pt.employee_id = e.employee_id AND (pt.is_deleted = 0 OR pt.is_deleted IS NULL)
             LEFT JOIN prime_staff pst ON pst.employee_id = e.employee_id AND (pst.is_deleted = 0 OR pst.is_deleted IS NULL)
             LEFT JOIN prime_principals pp ON pp.employee_id = e.employee_id AND (pp.is_deleted = 0 OR pp.is_deleted IS NULL)
             WHERE e.school_id = :sid AND (e.is_deleted = 0 OR e.is_deleted IS NULL)
             ORDER BY e.employee_id ASC'
        );
        $empStmt->execute([':sid' => $schoolId]);

        $avgByPrimeStmt = $this->pdo->prepare(
            'SELECT target_prime_id, COUNT(*) AS eval_count, AVG(overall_score) AS avg_score
             FROM aya_evaluations
             WHERE school_id = :sid AND is_deleted = 0 AND target_prime_id IS NOT NULL
             GROUP BY target_prime_id'
        );
        $avgByPrimeStmt->execute([':sid' => $schoolId]);
        $primeScoreMap = [];
        foreach ($avgByPrimeStmt->fetchAll(PDO::FETCH_ASSOC) as $ar) {
            $primeScoreMap[(int) $ar['target_prime_id']] = [
                'evaluation_count' => (int) $ar['eval_count'],
                'average_score' => round((float) $ar['avg_score'], 2),
            ];
        }

        /** @var array<int, array<string, mixed>> $nodes */
        $nodes = [];
        foreach ($empStmt->fetchAll(PDO::FETCH_ASSOC) as $er) {
            $empId = (int) $er['employee_id'];
            $uPrimeId = (int) $er['user_prime_id'];
            $subType = (string) $er['user_sub_account_type'];
            $targetCategory = str_starts_with($subType, 'teacher')
                ? 'teacher'
                : (str_starts_with($subType, 'staff') ? 'staff' : 'leadership');

            $stats = $primeScoreMap[$uPrimeId] ?? ['evaluation_count' => 0, 'average_score' => null];
            $nodes[$empId] = [
                'employee_id' => $empId,
                'employee_reg_id' => (string) $er['employee_reg_id'],
                'prime_id' => $uPrimeId,
                'target_type' => $targetCategory,
                'target_id' => (int) $er['user_account_id'],
                'sub_role' => $subType,
                'name' => trim((string) ($er['full_name'] ?? '')),
                'job_title' => (string) ($er['job_title'] ?? $subType),
                'evaluation_count' => $stats['evaluation_count'],
                'average_score' => $stats['average_score'],
            ];
        }

        $supStmt = $this->pdo->prepare(
            'SELECT employee_supervisor_id, employee_id, supervisor_employee_id
             FROM employee_supervisors
             WHERE school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY supervisor_employee_id ASC, employee_id ASC'
        );
        $supStmt->execute([':sid' => $schoolId]);

        /** @var array<int, list<int>> $childrenMap */
        $childrenMap = [];
        /** @var array<int, int> $parentMap */
        $parentMap = [];
        $links = [];

        foreach ($supStmt->fetchAll(PDO::FETCH_ASSOC) as $sr) {
            $empId = (int) $sr['employee_id'];
            $supId = (int) $sr['supervisor_employee_id'];
            if (!isset($nodes[$empId]) || !isset($nodes[$supId]) || $empId === $supId) {
                continue;
            }
            $childrenMap[$supId][] = $empId;
            $parentMap[$empId] = $supId;
            $links[] = [
                'employee_supervisor_id' => (int) $sr['employee_supervisor_id'],
                'supervisor_employee_id' => $supId,
                'supervisor_name' => $nodes[$supId]['name'],
                'subordinate_employee_id' => $empId,
                'subordinate_name' => $nodes[$empId]['name'],
            ];
        }

        $buildTree = function (int $empId, array $ancestors = []) use (&$buildTree, $nodes, $childrenMap): array {
            $node = $nodes[$empId];
            $ancestors[$empId] = true;
            $subordinates = [];
            foreach ($childrenMap[$empId] ?? [] as $childId) {
                if (isset($ancestors[$childId])) {
                    continue;
                }
                $subordinates[] = $buildTree($childId, $ancestors);
            }
            $node['subordinates'] = $subordinates;
            return $node;
        };

        $roots = [];
        foreach (array_keys($nodes) as $empId) {
            if (!isset($parentMap[$empId])) {
                $roots[] = $buildTree($empId);
            }
        }

        $sumStmt = $this->pdo->prepare(
            'SELECT target_type,
                    COUNT(*) AS evaluation_count,
                    COUNT(DISTINCT target_id) AS evaluated_targets,
                    AVG(academics_mastery) AS avg_academics_mastery,
                    AVG(discipline_punctuality) AS avg_discipline_punctuality,
                    AVG(participation_teamwork) AS avg_participation_teamwork,
                    AVG(communication) AS avg_communication,
                    AVG(initiative_growth) AS avg_initiative_growth,
                    AVG(overall_score) AS avg_overall_score
             FROM aya_evaluations
             WHERE school_id = :sid AND is_deleted = 0
             GROUP BY target_type'
        );
        $sumStmt->execute([':sid' => $schoolId]);

        $summaryByType = [];
        foreach (self::TARGET_TYPES as $tt) {
            $summaryByType[$tt] = [
                'target_type' => $tt,
                'evaluation_count' => 0,
                'evaluated_targets' => 0,
                'average_overall_score' => null,
                'dimension_averages' => null,
            ];
        }
        foreach ($sumStmt->fetchAll(PDO::FETCH_ASSOC) as $sr) {
            $tt = (string) $sr['target_type'];
            $summaryByType[$tt] = [
                'target_type' => $tt,
                'evaluation_count' => (int) $sr['evaluation_count'],
                'evaluated_targets' => (int) $sr['evaluated_targets'],
                'average_overall_score' => round((float) $sr['avg_overall_score'], 2),
                'dimension_averages' => [
                    'academics_mastery' => round((float) $sr['avg_academics_mastery'], 2),
                    'discipline_punctuality' => round((float) $sr['avg_discipline_punctuality'], 2),
                    'participation_teamwork' => round((float) $sr['avg_participation_teamwork'], 2),
                    'communication' => round((float) $sr['avg_communication'], 2),
                    'initiative_growth' => round((float) $sr['avg_initiative_growth'], 2),
                ],
            ];
        }

        return [
            'school_id' => $schoolId,
            'reporting_tree' => $roots,
            'supervisor_links' => $links,
            'summary_by_target_type' => $summaryByType,
        ];
    }

    /**
     * @return array{prime_id: int|null, name: string}
     */
    private function resolveTargetEntityOrFail(string $targetType, int $targetId, int $schoolId): array
    {
        if ($targetType === 'student') {
            $st = $this->pdo->prepare(
                'SELECT school_id, prime_id,
                        TRIM(CONCAT_WS(" ", student_first_name, NULLIF(student_middle_name, ""), student_last_name)) AS full_name
                 FROM prime_students
                 WHERE student_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
            );
            $st->execute([':id' => $targetId]);
            $row = $st->fetch(PDO::FETCH_ASSOC);
            if (!is_array($row)) {
                throw new NotFoundException('Target student not found');
            }
            if ((int) $row['school_id'] !== $schoolId) {
                throw new ForbiddenException('forbidden_school_access', 'Target student belongs to another school');
            }
            return [
                'prime_id' => $row['prime_id'] !== null ? (int) $row['prime_id'] : null,
                'name' => trim((string) ($row['full_name'] ?? '')),
            ];
        }

        if ($targetType === 'teacher') {
            $st = $this->pdo->prepare(
                'SELECT school_id, prime_id,
                        TRIM(CONCAT_WS(" ", teacher_first_name, NULLIF(teacher_middle_name, ""), teacher_last_name)) AS full_name
                 FROM prime_teachers
                 WHERE teacher_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
            );
            $st->execute([':id' => $targetId]);
            $row = $st->fetch(PDO::FETCH_ASSOC);
            if (!is_array($row)) {
                throw new NotFoundException('Target teacher not found');
            }
            if ((int) $row['school_id'] !== $schoolId) {
                throw new ForbiddenException('forbidden_school_access', 'Target teacher belongs to another school');
            }
            return [
                'prime_id' => $row['prime_id'] !== null ? (int) $row['prime_id'] : null,
                'name' => trim((string) ($row['full_name'] ?? '')),
            ];
        }

        $st = $this->pdo->prepare(
            'SELECT school_id, prime_id,
                    TRIM(CONCAT_WS(" ", staff_first_name, NULLIF(staff_middle_name, ""), staff_last_name)) AS full_name
             FROM prime_staff
             WHERE staff_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
        );
        $st->execute([':id' => $targetId]);
        $row = $st->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Target staff member not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Target staff member belongs to another school');
        }
        return [
            'prime_id' => $row['prime_id'] !== null ? (int) $row['prime_id'] : null,
            'name' => trim((string) ($row['full_name'] ?? '')),
        ];
    }

    /**
     * @return list<int>
     */
    private function findSubordinatePrimeIds(int $schoolId, int $supervisorPrimeId): array
    {
        $empSt = $this->pdo->prepare(
            'SELECT employee_id FROM employees
             WHERE school_id = :sid AND user_prime_id = :pid AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $empSt->execute([':sid' => $schoolId, ':pid' => $supervisorPrimeId]);
        $myEmpId = $empSt->fetchColumn();
        if ($myEmpId === false) {
            return [];
        }

        $linksSt = $this->pdo->prepare(
            'SELECT es.supervisor_employee_id, es.employee_id, e.user_prime_id
             FROM employee_supervisors es
             INNER JOIN employees e ON e.employee_id = es.employee_id
             WHERE es.school_id = :sid AND (es.is_deleted = 0 OR es.is_deleted IS NULL)
               AND (e.is_deleted = 0 OR e.is_deleted IS NULL)'
        );
        $linksSt->execute([':sid' => $schoolId]);

        $childrenBySup = [];
        $primeByEmp = [];
        foreach ($linksSt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $sup = (int) $r['supervisor_employee_id'];
            $sub = (int) $r['employee_id'];
            $childrenBySup[$sup][] = $sub;
            $primeByEmp[$sub] = (int) $r['user_prime_id'];
        }

        $visited = [(int) $myEmpId => true];
        $queue = [(int) $myEmpId];
        $resultPrimeIds = [];

        while ($queue !== []) {
            $curr = array_shift($queue);
            foreach ($childrenBySup[$curr] ?? [] as $childEmpId) {
                if (isset($visited[$childEmpId])) {
                    continue;
                }
                $visited[$childEmpId] = true;
                $queue[] = $childEmpId;
                if (isset($primeByEmp[$childEmpId])) {
                    $resultPrimeIds[] = $primeByEmp[$childEmpId];
                }
            }
        }

        return array_values(array_unique($resultPrimeIds));
    }

    private function syncLegacyEvaluateStudent(int $schoolId, int $studentId, ?int $subjectId, float $overallScore): void
    {
        $resolvedSubjectId = $subjectId;
        if ($resolvedSubjectId === null) {
            $ss = $this->pdo->prepare(
                'SELECT subject_id FROM subject_students
                 WHERE school_id = :sid AND student_id = :stuid AND (is_deleted = 0 OR is_deleted IS NULL)
                 ORDER BY subject_student_id ASC LIMIT 1'
            );
            $ss->execute([':sid' => $schoolId, ':stuid' => $studentId]);
            $found = $ss->fetchColumn();
            if ($found !== false) {
                $resolvedSubjectId = (int) $found;
            }
        }
        if ($resolvedSubjectId === null) {
            return;
        }

        $level = min(5, max(1, (int) round($overallScore)));
        $avgPct = min(100, max(20, (int) round($overallScore * 20.0)));

        $chk = $this->pdo->prepare(
            'SELECT evaluate_student_id FROM evaluate_student
             WHERE student_id = :stuid AND subject_id = :sub LIMIT 1'
        );
        $chk->execute([':stuid' => $studentId, ':sub' => $resolvedSubjectId]);
        $existingId = $chk->fetchColumn();

        if ($existingId !== false) {
            $this->pdo->prepare(
                'UPDATE evaluate_student
                 SET student_level = :lvl, student_average = :avg, auto_set = 0, date_modified = NOW(6)
                 WHERE evaluate_student_id = :id'
            )->execute([':lvl' => $level, ':avg' => $avgPct, ':id' => (int) $existingId]);
        } else {
            $this->pdo->prepare(
                'INSERT INTO evaluate_student (student_id, subject_id, auto_set, student_level, student_average, date_created, date_modified)
                 VALUES (:stuid, :sub, 0, :lvl, :avg, NOW(6), NOW(6))'
            )->execute([':stuid' => $studentId, ':sub' => $resolvedSubjectId, ':lvl' => $level, ':avg' => $avgPct]);
        }
    }

    private function isHrStaff(AuthenticatedSession $session): bool
    {
        return $session->activeRole === 'staff'
            && ($session->activeSubRole === 'staff_type_b' || in_array($session->departmentScope, ['hr', 'hr_confidential'], true));
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function mapEvaluationRow(array $r): array
    {
        $targetName = trim((string) (
            $r['student_name']
            ?: ($r['teacher_name'] ?: ($r['staff_name'] ?: ($r['target_user_name'] ?? '')))
        ));
        $overall = round((float) $r['overall_score'], 2);

        $dims = [
            'academics_mastery' => (int) $r['academics_mastery'],
            'discipline_punctuality' => (int) $r['discipline_punctuality'],
            'participation_teamwork' => (int) $r['participation_teamwork'],
            'communication' => (int) $r['communication'],
            'initiative_growth' => (int) $r['initiative_growth'],
        ];

        return [
            'evaluation_id' => (int) $r['evaluation_id'],
            'school_id' => (int) $r['school_id'],
            'target_type' => (string) $r['target_type'],
            'target_id' => (int) $r['target_id'],
            'target_prime_id' => $r['target_prime_id'] !== null ? (int) $r['target_prime_id'] : null,
            'target_name' => $targetName,
            'subject_id' => $r['subject_id'] !== null ? (int) $r['subject_id'] : null,
            'subject_title' => (string) ($r['subject_title'] ?? ''),
            'evaluation_month' => (string) $r['evaluation_month'],
            'dimensions' => $dims,
            'academics_mastery' => $dims['academics_mastery'],
            'discipline_punctuality' => $dims['discipline_punctuality'],
            'participation_teamwork' => $dims['participation_teamwork'],
            'communication' => $dims['communication'],
            'initiative_growth' => $dims['initiative_growth'],
            'overall_score' => $overall,
            'overall_percentage' => (int) round($overall * 20.0),
            'strengths_note' => is_string($r['strengths_note'] ?? null) ? $r['strengths_note'] : null,
            'improvement_note' => is_string($r['improvement_note'] ?? null) ? $r['improvement_note'] : null,
            'evaluator_prime_id' => (int) $r['evaluator_prime_id'],
            'evaluator_name' => trim((string) ($r['evaluator_name'] ?? '')),
            'evaluator_role' => (string) $r['evaluator_role'],
            'created_at' => $this->formatIsoUtc(is_string($r['created_at'] ?? null) ? $r['created_at'] : null),
            'updated_at' => $this->formatIsoUtc(is_string($r['updated_at'] ?? null) ? $r['updated_at'] : null),
        ];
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
