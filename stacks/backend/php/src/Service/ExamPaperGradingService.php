<?php

declare(strict_types=1);

namespace Aya\Service;

use Aya\Exception\ForbiddenException;
use Aya\Exception\NotFoundException;
use Aya\Exception\ValidationException;
use Aya\Security\AuthContextService;
use Aya\Security\AuthenticatedSession;
use Aya\Storage\StorageAdapterInterface;
use DateTimeImmutable;
use DateTimeZone;
use PDO;
use RuntimeException;
use Throwable;

final class ExamPaperGradingService
{
    private const EXAM_TIERS = ['unit', 'term', 'practice'];

    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService,
        private readonly StorageAdapterInterface $storage
    ) {
    }

    // =========================================================================
    // S2.7 3-TIER EXAM CENTER CRUD (`unit` -> exam, `term` -> exam_main, `practice` -> exam_practice)
    // =========================================================================

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createExam(AuthenticatedSession $session, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();
        $tier = is_string($body['tier'] ?? null) ? strtolower(trim($body['tier'])) : 'unit';

        if (!in_array($tier, self::EXAM_TIERS, true)) {
            throw new ValidationException(['tier' => 'tier must be unit, term, or practice']);
        }

        if ($tier !== 'practice') {
            $session->requireTeacherOrAdmin();
        } elseif (!in_array($role, ['teacher', 'principal', 'school_admin', 'main_admin', 'student'], true)) {
            throw new ForbiddenException('forbidden_role', 'Insufficient privileges to create a practice exam');
        }

        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        if ($tier === 'term') {
            $divId = $this->toPositiveInt($body['school_div_id'] ?? null);
            $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
            $description = is_string($body['description'] ?? null) && trim($body['description']) !== ''
                ? trim($body['description'])
                : $title;
            $maxScore = $this->toPositiveInt($body['max_score'] ?? 100) ?? 100;
            $passingScore = $this->toPositiveInt($body['passing_score'] ?? 40) ?? 40;
            $isPublic = !empty($body['is_public']) ? 1 : 0;
            $startDt = $this->parseDateTime($body['exam_start_date'] ?? ($body['exam_start_time'] ?? null))
                ?? new DateTimeImmutable('+7 days', new DateTimeZone('UTC'));
            $endDt = $this->parseDateTime($body['exam_end_date'] ?? ($body['exam_end_time'] ?? null))
                ?? $startDt->modify('+5 days');

            $errors = [];
            if ($divId === null) {
                $errors['school_div_id'] = 'school_div_id must be a positive integer';
            }
            if ($title === '' || strlen($title) > 255) {
                $errors['title'] = 'title must be 1..255 characters';
            }
            if ($passingScore > $maxScore) {
                $errors['passing_score'] = 'passing_score cannot exceed max_score';
            }
            if ($errors !== []) {
                throw new ValidationException($errors);
            }

            /** @var int $divId */
            $this->authService->assertDivisionInSchool($divId, $schoolId);

            $ins = $this->pdo->prepare(
                'INSERT INTO exam_main
                    (school_div_id, school_id, max_score, passing_score, title, description, conducted,
                     exam_start_date, exam_end_date, exam_main_abb, exam_results_uploaded, is_public, is_deleted,
                     created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                     date_created, date_modified)
                 VALUES
                    (:div, :sid, :maxs, :pass, :title, :desc, 0, :sdt, :edt, :abb, 0, :pub, 0,
                     :pid, :aid, :role, NOW(6), NOW(6))'
            );
            $ins->bindValue(':div', $divId, PDO::PARAM_INT);
            $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $ins->bindValue(':maxs', $maxScore, PDO::PARAM_INT);
            $ins->bindValue(':pass', $passingScore, PDO::PARAM_INT);
            $ins->bindValue(':title', $title, PDO::PARAM_STR);
            $ins->bindValue(':desc', substr($description, 0, 500), PDO::PARAM_STR);
            $ins->bindValue(':sdt', $startDt->format('Y-m-d H:i:s.u'), PDO::PARAM_STR);
            $ins->bindValue(':edt', $endDt->format('Y-m-d H:i:s.u'), PDO::PARAM_STR);
            $ins->bindValue(':abb', strtoupper(substr(preg_replace('/[^A-Za-z0-9]/', '', $title) ?: 'TRM', 0, 6)), PDO::PARAM_STR);
            $ins->bindValue(':pub', $isPublic, PDO::PARAM_INT);
            $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $ins->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':role', $role, PDO::PARAM_STR);
            $ins->execute();
            $mainId = (int) $this->pdo->lastInsertId();

            if (isset($body['linked_exam_ids']) && is_array($body['linked_exam_ids'])) {
                $linkStmt = $this->pdo->prepare(
                    'INSERT INTO exam_main_exam (exam_main_id, exam_id, is_deleted) VALUES (:mid, :eid, 0)'
                );
                foreach ($body['linked_exam_ids'] as $rawEid) {
                    $eid = $this->toPositiveInt($rawEid);
                    if ($eid !== null) {
                        $this->fetchUnitExamOrFail($eid, $schoolId);
                        $linkStmt->execute([':mid' => $mainId, ':eid' => $eid]);
                    }
                }
            }

            return [
                'tier' => 'term',
                'exam_main' => [
                    'exam_main_id' => $mainId,
                    'tier' => 'term',
                    'school_id' => $schoolId,
                    'school_div_id' => $divId,
                    'title' => $title,
                    'description' => $description,
                    'max_score' => $maxScore,
                    'passing_score' => $passingScore,
                    'conducted' => false,
                    'results_uploaded' => false,
                    'exam_start_date' => $startDt->format(DateTimeImmutable::ATOM),
                    'exam_end_date' => $endDt->format(DateTimeImmutable::ATOM),
                ],
            ];
        }

        if ($tier === 'practice') {
            $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
            $divId = $this->toPositiveInt($body['school_div_id'] ?? null);
            $courseYearId = $this->toPositiveInt($body['course_year_id'] ?? null);
            $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
            $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';
            $maxMarks = $this->toPositiveInt($body['max_marks'] ?? ($body['max_score'] ?? 50)) ?? 50;
            $passingMarks = $this->toPositiveInt($body['passing_marks'] ?? ($body['passing_score'] ?? 20)) ?? 20;

            if ($subjectId === null) {
                throw new ValidationException(['subject_id' => 'subject_id must be a positive integer']);
            }
            if ($title === '' || strlen($title) > 255) {
                throw new ValidationException(['title' => 'title must be 1..255 characters']);
            }
            $this->assertSubjectExists($subjectId);

            if ($divId !== null) {
                $div = $this->authService->assertDivisionInSchool($divId, $schoolId);
                if ($courseYearId === null) {
                    $cySt = $this->pdo->prepare('SELECT course_year_id FROM school_class WHERE school_class_id = :cid LIMIT 1');
                    $cySt->execute([':cid' => $div['school_class_id']]);
                    $courseYearId = (int) $cySt->fetchColumn();
                }
            }
            if ($courseYearId === null || $courseYearId <= 0) {
                $cySt = $this->pdo->prepare('SELECT course_year_id FROM subjects WHERE subject_id = :sid LIMIT 1');
                $cySt->execute([':sid' => $subjectId]);
                $courseYearId = (int) ($cySt->fetchColumn() ?: 1);
            }

            $studentCreatorId = $role === 'student' ? $this->authService->findOwnStudentId($primeId, $schoolId) : null;
            $chapterIds = [];
            if (isset($body['chapter_ids']) && is_array($body['chapter_ids'])) {
                foreach ($body['chapter_ids'] as $cidRaw) {
                    $cid = $this->toPositiveInt($cidRaw);
                    if ($cid !== null) {
                        $chapterIds[] = $cid;
                    }
                }
            }

            $ins = $this->pdo->prepare(
                'INSERT INTO exam_practice
                    (school_id, school_div_id, course_year_id, subject_id, title, description,
                     all_chapters, chapters_added, start_time, end_time, is_live, is_expired,
                     max_marks, passing_marks, question_paper_is_set, is_deleted, is_private,
                     created_by_student_id, created_by_user_prime_id, created_by_user_account_id,
                     created_by_user_sub_account_type, date_created, date_modified)
                 VALUES
                    (:sid, :div, :cyid, :sub, :title, :desc, :allc, :cadd, NOW(6), DATE_ADD(NOW(6), INTERVAL 30 DAY),
                     1, 0, :maxm, :passm, 0, 0, :priv, :stuid, :pid, :aid, :role, NOW(6), NOW(6))'
            );
            $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $ins->bindValue(':div', $divId, $divId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':cyid', $courseYearId, PDO::PARAM_INT);
            $ins->bindValue(':sub', $subjectId, PDO::PARAM_INT);
            $ins->bindValue(':title', $title, PDO::PARAM_STR);
            $ins->bindValue(':desc', substr($description, 0, 500), PDO::PARAM_STR);
            $ins->bindValue(':allc', $chapterIds === [] ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':cadd', $chapterIds !== [] ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':maxm', $maxMarks, PDO::PARAM_INT);
            $ins->bindValue(':passm', $passingMarks, PDO::PARAM_INT);
            $ins->bindValue(':priv', $role === 'student' ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':stuid', $studentCreatorId, $studentCreatorId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $ins->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':role', $role, PDO::PARAM_STR);
            $ins->execute();
            $practiceId = (int) $this->pdo->lastInsertId();

            if ($chapterIds !== []) {
                $cIns = $this->pdo->prepare(
                    'INSERT INTO exam_practice_chapters (exam_practice_id, chapter_id, is_deleted, date_created, date_modified)
                     VALUES (:epid, :cid, 0, NOW(6), NOW(6))'
                );
                foreach ($chapterIds as $cid) {
                    $cIns->execute([':epid' => $practiceId, ':cid' => $cid]);
                }
            }

            return [
                'tier' => 'practice',
                'exam_practice' => [
                    'exam_practice_id' => $practiceId,
                    'tier' => 'practice',
                    'school_id' => $schoolId,
                    'school_div_id' => $divId,
                    'course_year_id' => $courseYearId,
                    'subject_id' => $subjectId,
                    'title' => $title,
                    'description' => $description,
                    'max_marks' => $maxMarks,
                    'passing_marks' => $passingMarks,
                    'is_live' => true,
                    'chapter_ids' => $chapterIds,
                ],
            ];
        }

        // Default: tier === 'unit' (`exam`)
        $divId = $this->toPositiveInt($body['school_div_id'] ?? null);
        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';
        $maxScore = $this->toPositiveInt($body['max_score'] ?? 100) ?? 100;
        $passingScore = $this->toPositiveInt($body['passing_score'] ?? 40) ?? 40;
        $examType = is_string($body['exam_type'] ?? null) && in_array($body['exam_type'], ['school', 'teacher'], true)
            ? $body['exam_type']
            : 'teacher';
        $examMainId = $this->toPositiveInt($body['exam_main_id'] ?? null);
        $startDt = $this->parseDateTime($body['exam_start_time'] ?? null)
            ?? new DateTimeImmutable('+3 days 09:00:00', new DateTimeZone('UTC'));
        $endDt = $this->parseDateTime($body['exam_end_time'] ?? null)
            ?? $startDt->modify('+2 hours');

        $errors = [];
        if ($divId === null) {
            $errors['school_div_id'] = 'school_div_id must be a positive integer';
        }
        if ($subjectId === null) {
            $errors['subject_id'] = 'subject_id must be a positive integer';
        }
        if ($title === '' || strlen($title) > 150) {
            $errors['title'] = 'title must be 1..150 characters';
        }
        if ($passingScore > $maxScore) {
            $errors['passing_score'] = 'passing_score cannot exceed max_score';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $divId */
        /** @var int $subjectId */
        $this->authService->assertDivisionInSchool($divId, $schoolId);
        $this->assertSubjectExists($subjectId);
        $teacherId = $this->resolveSchoolTeacherId($schoolId, $role === 'teacher' ? $actorEntityId : null);

        $ins = $this->pdo->prepare(
            'INSERT INTO exam
                (school_id, subject_id, school_div_id, teacher_id, exam_type, max_score, passing_score,
                 exam_start_time, exam_end_time, exam_conducted, is_exam_main, exam_results_uploaded,
                 exam_abb, title, description, is_deleted,
                 created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                 date_created, date_modified)
             VALUES
                (:sid, :sub, :div, :tid, :etype, :maxs, :pass, :sdt, :edt, 0, :ismain, 0,
                 :abb, :title, :desc, 0, :pid, :aid, :role, NOW(6), NOW(6))'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':sub', $subjectId, PDO::PARAM_INT);
        $ins->bindValue(':div', $divId, PDO::PARAM_INT);
        $ins->bindValue(':tid', $teacherId, PDO::PARAM_INT);
        $ins->bindValue(':etype', $examType, PDO::PARAM_STR);
        $ins->bindValue(':maxs', $maxScore, PDO::PARAM_INT);
        $ins->bindValue(':pass', $passingScore, PDO::PARAM_INT);
        $ins->bindValue(':sdt', $startDt->format('Y-m-d H:i:s.u'), PDO::PARAM_STR);
        $ins->bindValue(':edt', $endDt->format('Y-m-d H:i:s.u'), PDO::PARAM_STR);
        $ins->bindValue(':ismain', $examMainId !== null ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':abb', strtoupper(substr(preg_replace('/[^A-Za-z0-9]/', '', $title) ?: 'EXM', 0, 6)), PDO::PARAM_STR);
        $ins->bindValue(':title', $title, PDO::PARAM_STR);
        $ins->bindValue(':desc', substr($description, 0, 500), PDO::PARAM_STR);
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':role', $role, PDO::PARAM_STR);
        $ins->execute();
        $examId = (int) $this->pdo->lastInsertId();

        if ($examMainId !== null) {
            $this->fetchTermExamOrFail($examMainId, $schoolId);
            $this->pdo->prepare('INSERT INTO exam_main_exam (exam_main_id, exam_id, is_deleted) VALUES (:mid, :eid, 0)')
                ->execute([':mid' => $examMainId, ':eid' => $examId]);
        }

        return [
            'tier' => 'unit',
            'exam' => $this->mapUnitExamRow($this->fetchUnitExamOrFail($examId, $schoolId)),
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateExam(AuthenticatedSession $session, int $examId, array $body, ?string $queryTier): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $tier = is_string($body['tier'] ?? $queryTier) ? strtolower(trim((string) ($body['tier'] ?? $queryTier))) : 'unit';
        if (!in_array($tier, self::EXAM_TIERS, true)) {
            throw new ValidationException(['tier' => 'tier must be unit, term, or practice']);
        }

        if ($tier === 'term') {
            $existing = $this->fetchTermExamOrFail($examId, $schoolId);
            $title = is_string($body['title'] ?? null) ? trim($body['title']) : (string) $existing['title'];
            $desc = is_string($body['description'] ?? null) ? trim($body['description']) : (string) $existing['description'];
            $maxScore = $this->toPositiveInt($body['max_score'] ?? null) ?? (int) $existing['max_score'];
            $passScore = $this->toPositiveInt($body['passing_score'] ?? null) ?? (int) $existing['passing_score'];
            $conducted = array_key_exists('conducted', $body) ? ((bool) $body['conducted'] ? 1 : 0) : (int) ($existing['conducted'] ?? 0);

            $this->pdo->prepare(
                'UPDATE exam_main
                 SET title = :title, description = :desc, max_score = :maxs, passing_score = :pass,
                     conducted = :cond, date_modified = NOW(6)
                 WHERE exam_main_id = :id AND school_id = :sid'
            )->execute([
                ':title' => $title,
                ':desc' => substr($desc, 0, 500),
                ':maxs' => $maxScore,
                ':pass' => $passScore,
                ':cond' => $conducted,
                ':id' => $examId,
                ':sid' => $schoolId,
            ]);

            return [
                'tier' => 'term',
                'exam_main' => [
                    'exam_main_id' => $examId,
                    'tier' => 'term',
                    'school_id' => $schoolId,
                    'school_div_id' => (int) $existing['school_div_id'],
                    'title' => $title,
                    'description' => $desc,
                    'max_score' => $maxScore,
                    'passing_score' => $passScore,
                    'conducted' => $conducted === 1,
                ],
            ];
        }

        if ($tier === 'practice') {
            $existing = $this->fetchPracticeExamOrFail($examId, $schoolId);
            $title = is_string($body['title'] ?? null) ? trim($body['title']) : (string) ($existing['title'] ?? '');
            $desc = is_string($body['description'] ?? null) ? trim($body['description']) : (string) ($existing['description'] ?? '');
            $maxMarks = $this->toPositiveInt($body['max_marks'] ?? ($body['max_score'] ?? null)) ?? (int) ($existing['max_marks'] ?? 50);
            $passMarks = $this->toPositiveInt($body['passing_marks'] ?? ($body['passing_score'] ?? null)) ?? (int) ($existing['passing_marks'] ?? 20);
            $isLive = array_key_exists('is_live', $body) ? ((bool) $body['is_live'] ? 1 : 0) : (int) ($existing['is_live'] ?? 1);

            $this->pdo->prepare(
                'UPDATE exam_practice
                 SET title = :title, description = :desc, max_marks = :maxm, passing_marks = :passm,
                     is_live = :live, date_modified = NOW(6)
                 WHERE exam_practice_id = :id'
            )->execute([
                ':title' => $title,
                ':desc' => substr($desc, 0, 500),
                ':maxm' => $maxMarks,
                ':passm' => $passMarks,
                ':live' => $isLive,
                ':id' => $examId,
            ]);

            return [
                'tier' => 'practice',
                'exam_practice' => [
                    'exam_practice_id' => $examId,
                    'tier' => 'practice',
                    'school_id' => $schoolId,
                    'subject_id' => (int) $existing['subject_id'],
                    'title' => $title,
                    'description' => $desc,
                    'max_marks' => $maxMarks,
                    'passing_marks' => $passMarks,
                    'is_live' => $isLive === 1,
                ],
            ];
        }

        $existing = $this->fetchUnitExamOrFail($examId, $schoolId);
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : (string) $existing['title'];
        if ($title === '' || strlen($title) > 150) {
            throw new ValidationException(['title' => 'title must be 1..150 characters']);
        }
        $desc = array_key_exists('description', $body)
            ? (is_string($body['description']) ? trim($body['description']) : '')
            : (string) ($existing['description'] ?? '');
        $maxScore = $this->toPositiveInt($body['max_score'] ?? null) ?? (int) $existing['max_score'];
        $passScore = $this->toPositiveInt($body['passing_score'] ?? null) ?? (int) $existing['passing_score'];
        $conducted = array_key_exists('exam_conducted', $body)
            ? ((bool) $body['exam_conducted'] ? 1 : 0)
            : (int) ($existing['exam_conducted'] ?? 0);

        $this->pdo->prepare(
            'UPDATE exam
             SET title = :title, description = :desc, max_score = :maxs, passing_score = :pass,
                 exam_conducted = :cond, date_modified = NOW(6)
             WHERE exam_id = :id AND school_id = :sid'
        )->execute([
            ':title' => $title,
            ':desc' => substr($desc, 0, 500),
            ':maxs' => $maxScore,
            ':pass' => $passScore,
            ':cond' => $conducted,
            ':id' => $examId,
            ':sid' => $schoolId,
        ]);

        return [
            'tier' => 'unit',
            'exam' => $this->mapUnitExamRow($this->fetchUnitExamOrFail($examId, $schoolId)),
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function deleteExam(AuthenticatedSession $session, int $examId, ?string $queryTier, array $body = []): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $tier = is_string($queryTier ?? ($body['tier'] ?? null))
            ? strtolower(trim((string) ($queryTier ?? $body['tier'])))
            : 'unit';
        if (!in_array($tier, self::EXAM_TIERS, true)) {
            throw new ValidationException(['tier' => 'tier must be unit, term, or practice']);
        }

        if ($tier === 'term') {
            $this->fetchTermExamOrFail($examId, $schoolId);
            $this->pdo->prepare('UPDATE exam_main SET is_deleted = 1, date_modified = NOW(6) WHERE exam_main_id = :id AND school_id = :sid')
                ->execute([':id' => $examId, ':sid' => $schoolId]);
        } elseif ($tier === 'practice') {
            $this->fetchPracticeExamOrFail($examId, $schoolId);
            $this->pdo->prepare('UPDATE exam_practice SET is_deleted = 1, date_modified = NOW(6) WHERE exam_practice_id = :id')
                ->execute([':id' => $examId]);
        } else {
            $this->fetchUnitExamOrFail($examId, $schoolId);
            $this->pdo->prepare('UPDATE exam SET is_deleted = 1, date_modified = NOW(6) WHERE exam_id = :id AND school_id = :sid')
                ->execute([':id' => $examId, ':sid' => $schoolId]);
        }

        return ['deleted' => true, 'tier' => $tier, 'exam_id' => $examId];
    }

    // =========================================================================
    // S2.7 QUESTION BANK CRUD
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function listQuestionBank(
        AuthenticatedSession $session,
        ?int $subjectId,
        ?int $chapterId,
        ?int $difficulty,
        ?bool $isMultipleChoice
    ): array {
        $role = $session->requireRole();
        if (!in_array($role, ['teacher', 'principal', 'school_admin', 'main_admin'], true)) {
            throw new ForbiddenException('Question bank access is restricted to academic staff.');
        }
        $schoolId = $session->requireSchoolId();
        $hideAnswers = false;

        $sql = 'SELECT qb.*, COALESCE(s.subject_title, "") AS subject_title,
                       COALESCE(c.chapter_title, "") AS chapter_title
                FROM question_bank qb
                LEFT JOIN subjects s ON s.subject_id = qb.subject_id
                LEFT JOIN chapters c ON c.chapter_id = qb.chapter_id
                WHERE qb.school_id = :sid AND (qb.is_deleted = 0 OR qb.is_deleted IS NULL)';
        $params = [':sid' => $schoolId];
        if ($subjectId !== null) {
            $sql .= ' AND qb.subject_id = :sub';
            $params[':sub'] = $subjectId;
        }
        if ($chapterId !== null) {
            $sql .= ' AND qb.chapter_id = :chap';
            $params[':chap'] = $chapterId;
        }
        if ($difficulty !== null) {
            $sql .= ' AND qb.difficulty = :diff';
            $params[':diff'] = $difficulty;
        }
        if ($isMultipleChoice !== null) {
            $sql .= ' AND qb.is_multiple_choice = :mcq';
            $params[':mcq'] = $isMultipleChoice ? 1 : 0;
        }
        $sql .= ' ORDER BY qb.question_bank_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $questions = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $questions[] = $this->mapQuestionBankRow($r, $hideAnswers);
        }

        return [
            'school_id' => $schoolId,
            'questions' => $questions,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createQuestionBankItem(AuthenticatedSession $session, array $body): array
    {
        $role = $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $chapterId = $this->toPositiveInt($body['chapter_id'] ?? null);
        $questionText = is_string($body['question_text'] ?? ($body['question'] ?? null))
            ? trim((string) ($body['question_text'] ?? $body['question']))
            : '';
        $answerText = is_string($body['answer_text'] ?? ($body['solution'] ?? null))
            ? trim((string) ($body['answer_text'] ?? $body['solution']))
            : '';
        $difficulty = min(10, max(1, $this->toPositiveInt($body['difficulty'] ?? 1) ?? 1));
        $marks = min(100, max(1, $this->toPositiveInt($body['marks'] ?? 2) ?? 2));
        $timeNeeded = max(1, $this->toPositiveInt($body['time_needed'] ?? 3) ?? 3);
        $isPublic = !empty($body['is_public']) ? 1 : 0;
        $isMcq = !empty($body['is_multiple_choice']);

        $errors = [];
        if ($subjectId === null) {
            $errors['subject_id'] = 'subject_id must be a positive integer';
        }
        if ($chapterId === null) {
            $errors['chapter_id'] = 'chapter_id must be a positive integer';
        }
        if ($questionText === '') {
            $errors['question_text'] = 'question_text is required';
        }

        $opts = is_array($body['options'] ?? ($body['choices'] ?? null)) ? ($body['options'] ?? $body['choices']) : [];
        $c1 = is_string($opts['a'] ?? ($body['choice_one_text'] ?? null)) ? trim((string) ($opts['a'] ?? $body['choice_one_text'])) : null;
        $c2 = is_string($opts['b'] ?? ($body['choice_two_text'] ?? null)) ? trim((string) ($opts['b'] ?? $body['choice_two_text'])) : null;
        $c3 = is_string($opts['c'] ?? ($body['choice_three_text'] ?? null)) ? trim((string) ($opts['c'] ?? $body['choice_three_text'])) : null;
        $c4 = is_string($opts['d'] ?? ($body['choice_four_text'] ?? null)) ? trim((string) ($opts['d'] ?? $body['choice_four_text'])) : null;
        $corrRaw = $body['correct_choice'] ?? ($body['correct_option'] ?? null);
        $corr = is_string($corrRaw) ? strtolower(trim($corrRaw)) : '';

        if ($isMcq) {
            if (($c1 ?? '') === '' || ($c2 ?? '') === '' || ($c3 ?? '') === '' || ($c4 ?? '') === '') {
                $errors['options'] = 'MCQ requires 4 choices (a, b, c, d)';
            }
            if (!in_array($corr, ['a', 'b', 'c', 'd'], true)) {
                $errors['correct_choice'] = 'correct_choice must be a, b, c, or d for MCQ';
            }
        } elseif ($answerText === '') {
            $errors['answer_text'] = 'answer_text (model solution) is required for descriptive questions';
        }

        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $subjectId */
        /** @var int $chapterId */
        $this->assertSubjectExists($subjectId);
        $this->assertChapterMatchesSchoolAndSubject($chapterId, $schoolId, $subjectId);

        $ins = $this->pdo->prepare(
            'INSERT INTO question_bank
                (school_id, subject_id, chapter_id, is_public, used_count, difficulty, marks, time_needed,
                 question_has_text, question_text, answer_has_text, answer_text,
                 is_multiple_choice, has_choice_one, has_choice_two, has_choice_three, has_choice_four,
                 choice_one_text, choice_two_text, choice_three_text, choice_four_text,
                 choice_one_is_answer, choice_two_is_answer, choice_three_is_answer, choice_four_is_answer,
                 is_deleted, created_by_user_prime_id, created_by_user_account_id, created_by_user_account_type,
                 date_created, date_modified)
             VALUES
                (:sid, :sub, :chap, :pub, 0, :diff, :marks, :tneed,
                 1, :qtxt, :has_ans, :atxt,
                 :ismcq, :hc1, :hc2, :hc3, :hc4,
                 :c1, :c2, :c3, :c4,
                 :ic1, :ic2, :ic3, :ic4,
                 0, :pid, :aid, :role, NOW(6), NOW(6))'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':sub', $subjectId, PDO::PARAM_INT);
        $ins->bindValue(':chap', $chapterId, PDO::PARAM_INT);
        $ins->bindValue(':pub', $isPublic, PDO::PARAM_INT);
        $ins->bindValue(':diff', $difficulty, PDO::PARAM_INT);
        $ins->bindValue(':marks', $marks, PDO::PARAM_INT);
        $ins->bindValue(':tneed', $timeNeeded, PDO::PARAM_INT);
        $ins->bindValue(':qtxt', $questionText, PDO::PARAM_STR);
        $ins->bindValue(':has_ans', $answerText !== '' ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':atxt', $answerText !== '' ? $answerText : null, $answerText !== '' ? PDO::PARAM_STR : PDO::PARAM_NULL);
        $ins->bindValue(':ismcq', $isMcq ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':hc1', $isMcq ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':hc2', $isMcq ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':hc3', $isMcq ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':hc4', $isMcq ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':c1', $isMcq ? $c1 : null, $isMcq ? PDO::PARAM_STR : PDO::PARAM_NULL);
        $ins->bindValue(':c2', $isMcq ? $c2 : null, $isMcq ? PDO::PARAM_STR : PDO::PARAM_NULL);
        $ins->bindValue(':c3', $isMcq ? $c3 : null, $isMcq ? PDO::PARAM_STR : PDO::PARAM_NULL);
        $ins->bindValue(':c4', $isMcq ? $c4 : null, $isMcq ? PDO::PARAM_STR : PDO::PARAM_NULL);
        $ins->bindValue(':ic1', ($isMcq && $corr === 'a') ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':ic2', ($isMcq && $corr === 'b') ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':ic3', ($isMcq && $corr === 'c') ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':ic4', ($isMcq && $corr === 'd') ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':role', $role, PDO::PARAM_STR);
        $ins->execute();
        $qid = (int) $this->pdo->lastInsertId();

        return ['question' => $this->mapQuestionBankRow($this->fetchQuestionBankOrFail($qid, $schoolId), false)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateQuestionBankItem(AuthenticatedSession $session, int $questionId, array $body): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $existing = $this->fetchQuestionBankOrFail($questionId, $schoolId);

        $qText = is_string($body['question_text'] ?? null) ? trim($body['question_text']) : (string) ($existing['question_text'] ?? '');
        $aText = array_key_exists('answer_text', $body)
            ? (is_string($body['answer_text']) ? trim($body['answer_text']) : '')
            : (string) ($existing['answer_text'] ?? '');
        $difficulty = $this->toPositiveInt($body['difficulty'] ?? null) ?? (int) $existing['difficulty'];
        $marks = $this->toPositiveInt($body['marks'] ?? null) ?? (int) ($existing['marks'] ?? 2);

        if ($qText === '') {
            throw new ValidationException(['question_text' => 'question_text cannot be empty']);
        }

        $this->pdo->prepare(
            'UPDATE question_bank
             SET question_text = :qtxt, answer_text = :atxt, answer_has_text = :hans,
                 difficulty = :diff, marks = :marks, date_modified = NOW(6)
             WHERE question_bank_id = :id AND school_id = :sid'
        )->execute([
            ':qtxt' => $qText,
            ':atxt' => $aText !== '' ? $aText : null,
            ':hans' => $aText !== '' ? 1 : 0,
            ':diff' => min(10, max(1, $difficulty)),
            ':marks' => min(100, max(1, $marks)),
            ':id' => $questionId,
            ':sid' => $schoolId,
        ]);

        return ['question' => $this->mapQuestionBankRow($this->fetchQuestionBankOrFail($questionId, $schoolId), false)];
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteQuestionBankItem(AuthenticatedSession $session, int $questionId): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $this->fetchQuestionBankOrFail($questionId, $schoolId);

        $this->pdo->prepare('UPDATE question_bank SET is_deleted = 1, date_modified = NOW(6) WHERE question_bank_id = :id AND school_id = :sid')
            ->execute([':id' => $questionId, ':sid' => $schoolId]);

        return ['deleted' => true, 'question_bank_id' => $questionId];
    }

    // =========================================================================
    // S2.7 MULTI-SECTION QUESTION PAPER & `%PDF-1.4` GENERATOR INTO DMS
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function listQuestionPapers(AuthenticatedSession $session, ?int $examId, ?int $subjectId): array
    {
        $schoolId = $session->requireSchoolId();
        $canViewSolutions = in_array($session->requireRole(), ['teacher', 'principal', 'school_admin', 'main_admin'], true);
        $hideSolutions = !$canViewSolutions;

        $sql = 'SELECT qp.*, COALESCE(s.subject_title, "") AS subject_title,
                       e.title AS exam_title
                FROM question_paper qp
                LEFT JOIN exam e ON e.exam_id = qp.exam_id
                LEFT JOIN subjects s ON s.subject_id = COALESCE(qp.subject_id, e.subject_id)
                WHERE COALESCE(qp.school_id, e.school_id) = :sid AND (qp.is_deleted = 0 OR qp.is_deleted IS NULL)';
        $params = [':sid' => $schoolId];
        if ($examId !== null) {
            $sql .= ' AND qp.exam_id = :eid';
            $params[':eid'] = $examId;
        }
        if ($subjectId !== null) {
            $sql .= ' AND COALESCE(qp.subject_id, e.subject_id) = :sub';
            $params[':sub'] = $subjectId;
        }
        $sql .= ' ORDER BY qp.question_paper_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $papers = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $item = [
                'question_paper_id' => (int) $r['question_paper_id'],
                'school_id' => $schoolId,
                'subject_id' => $r['subject_id'] !== null ? (int) $r['subject_id'] : null,
                'subject_title' => (string) ($r['subject_title'] ?? ''),
                'exam_id' => $r['exam_id'] !== null ? (int) $r['exam_id'] : null,
                'exam_practice_id' => $r['exam_practice_id'] !== null ? (int) $r['exam_practice_id'] : null,
                'exam_title' => is_string($r['exam_title'] ?? null) ? $r['exam_title'] : null,
                'title' => (string) ($r['title'] ?? 'Question Paper #' . $r['question_paper_id']),
                'instructions' => is_string($r['instructions'] ?? null) ? $r['instructions'] : '',
                'duration_minutes' => (int) ($r['duration_minutes'] ?? 60),
                'total_marks' => (int) ($r['total_marks'] ?? 0),
                'is_final' => (int) ($r['is_final'] ?? 0) === 1,
                'question_pdf_document_id' => $r['question_pdf_document_id'] !== null ? (int) $r['question_pdf_document_id'] : null,
                'question_download_link' => is_string($r['question_download_link'] ?? null) ? $r['question_download_link'] : null,
            ];
            if (!$hideSolutions) {
                $item['solution_pdf_document_id'] = $r['solution_pdf_document_id'] !== null ? (int) $r['solution_pdf_document_id'] : null;
                $item['solution_download_link'] = is_string($r['solution_download_link'] ?? null) ? $r['solution_download_link'] : null;
            }
            $papers[] = $item;
        }

        return [
            'school_id' => $schoolId,
            'question_papers' => $papers,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getQuestionPaper(AuthenticatedSession $session, int $paperId): array
    {
        $schoolId = $session->requireSchoolId();
        $canViewSolutions = in_array($session->requireRole(), ['teacher', 'principal', 'school_admin', 'main_admin'], true);
        $hideSolutions = !$canViewSolutions;
        $paper = $this->fetchQuestionPaperOrFail($paperId, $schoolId);

        $sections = $this->loadPaperSectionsWithQuestions($paperId, $hideSolutions);

        $out = [
            'question_paper_id' => (int) $paper['question_paper_id'],
            'school_id' => $schoolId,
            'subject_id' => $paper['effective_subject_id'] !== null ? (int) $paper['effective_subject_id'] : null,
            'subject_title' => (string) ($paper['subject_title'] ?? ''),
            'exam_id' => $paper['exam_id'] !== null ? (int) $paper['exam_id'] : null,
            'exam_practice_id' => $paper['exam_practice_id'] !== null ? (int) $paper['exam_practice_id'] : null,
            'title' => (string) ($paper['title'] ?: ('Question Paper #' . $paperId)),
            'instructions' => is_string($paper['instructions'] ?? null) ? $paper['instructions'] : '',
            'duration_minutes' => (int) ($paper['duration_minutes'] ?? 60),
            'total_marks' => (int) ($paper['total_marks'] ?? 0),
            'is_final' => (int) ($paper['is_final'] ?? 0) === 1,
            'question_pdf_document_id' => $paper['question_pdf_document_id'] !== null ? (int) $paper['question_pdf_document_id'] : null,
            'question_download_link' => is_string($paper['question_download_link'] ?? null) ? $paper['question_download_link'] : null,
            'sections' => $sections,
        ];
        if (!$hideSolutions) {
            $out['solution_pdf_document_id'] = $paper['solution_pdf_document_id'] !== null ? (int) $paper['solution_pdf_document_id'] : null;
            $out['solution_download_link'] = is_string($paper['solution_download_link'] ?? null) ? $paper['solution_download_link'] : null;
        }

        return ['question_paper' => $out];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createQuestionPaper(AuthenticatedSession $session, array $body): array
    {
        $role = $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $examId = $this->toPositiveInt($body['exam_id'] ?? null);
        $examPracticeId = $this->toPositiveInt($body['exam_practice_id'] ?? null);
        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $instructions = is_string($body['instructions'] ?? null) ? trim($body['instructions']) : 'Answer all questions clearly.';
        $durationMinutes = max(5, $this->toPositiveInt($body['duration_minutes'] ?? 60) ?? 60);
        $isFinal = array_key_exists('is_final', $body) ? ((bool) $body['is_final'] ? 1 : 0) : 1;

        if ($examId !== null) {
            $exam = $this->fetchUnitExamOrFail($examId, $schoolId);
            $subjectId ??= (int) $exam['subject_id'];
            if ($title === '') {
                $title = (string) $exam['title'] . ' — Question Paper';
            }
        } elseif ($examPracticeId !== null) {
            $practice = $this->fetchPracticeExamOrFail($examPracticeId, $schoolId);
            $subjectId ??= (int) $practice['subject_id'];
            if ($title === '') {
                $title = (string) ($practice['title'] ?? 'Practice Paper');
            }
        }

        if ($subjectId === null) {
            throw new ValidationException(['subject_id' => 'subject_id (or exam_id) is required']);
        }
        $this->assertSubjectExists($subjectId);
        if ($title === '' || strlen($title) > 255) {
            throw new ValidationException(['title' => 'title must be 1..255 characters']);
        }
        if (!isset($body['sections']) || !is_array($body['sections']) || $body['sections'] === []) {
            throw new ValidationException(['sections' => 'sections must be a non-empty array']);
        }

        $this->pdo->beginTransaction();
        try {
            $insPaper = $this->pdo->prepare(
                'INSERT INTO question_paper
                    (school_id, subject_id, title, instructions, duration_minutes, total_marks,
                     exam_id, exam_practice_id, is_practice_exam, use_outside_questions,
                     is_final, is_deleted, created_by_user_prime_id, created_by_user_account_id,
                     created_by_user_account_type, date_created, date_modified)
                 VALUES
                    (:sid, :sub, :title, :inst, :dur, 0, :eid, :epid, :isp, 0, :fin, 0,
                     :pid, :aid, :role, NOW(6), NOW(6))'
            );
            $insPaper->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $insPaper->bindValue(':sub', $subjectId, PDO::PARAM_INT);
            $insPaper->bindValue(':title', $title, PDO::PARAM_STR);
            $insPaper->bindValue(':inst', $instructions, PDO::PARAM_STR);
            $insPaper->bindValue(':dur', $durationMinutes, PDO::PARAM_INT);
            $insPaper->bindValue(':eid', $examId, $examId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insPaper->bindValue(':epid', $examPracticeId, $examPracticeId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insPaper->bindValue(':isp', $examPracticeId !== null ? 1 : 0, PDO::PARAM_INT);
            $insPaper->bindValue(':fin', $isFinal, PDO::PARAM_INT);
            $insPaper->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $insPaper->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insPaper->bindValue(':role', $role, PDO::PARAM_STR);
            $insPaper->execute();
            $paperId = (int) $this->pdo->lastInsertId();

            $insSec = $this->pdo->prepare(
                'INSERT INTO question_paper_sections
                    (question_paper_id, min_difficulty, max_difficulty, number, title, instructions,
                     has_multiple_choice, marks, time_needed, number_of_questions, is_deleted, date_created, date_modified)
                 VALUES
                    (:qpid, :mind, :maxd, :num, :title, :inst, :mcq, :marks, :tneed, :qcnt, 0, NOW(6), NOW(6))'
            );
            $insQpq = $this->pdo->prepare(
                'INSERT INTO question_paper_questions
                    (question_bank_id, question_paper_id, question_paper_section_id, marks, is_deleted, date_created, date_modified)
                 VALUES (:qbid, :qpid, :secid, :marks, 0, NOW(6), NOW(6))'
            );
            $bumpUsed = $this->pdo->prepare(
                'UPDATE question_bank SET used_count = COALESCE(used_count, 0) + 1, date_modified = NOW(6)
                 WHERE question_bank_id = :qbid'
            );

            $paperTotalMarks = 0;
            $secNum = 1;
            foreach ($body['sections'] as $idx => $sec) {
                if (!is_array($sec)) {
                    throw new ValidationException(["sections.{$idx}" => 'Section must be an object']);
                }
                $num = $this->toPositiveInt($sec['number'] ?? null) ?? $secNum++;
                $secTitle = is_string($sec['title'] ?? null) && trim($sec['title']) !== ''
                    ? trim($sec['title'])
                    : "Section {$num}";
                $secInst = is_string($sec['instructions'] ?? null) && trim($sec['instructions']) !== ''
                    ? substr(trim($sec['instructions']), 0, 500)
                    : null;
                $hasMcq = !empty($sec['has_multiple_choice']) ? 1 : 0;

                /** @var list<array{qbid: int, marks: int}> $secQuestions */
                $secQuestions = [];
                if (isset($sec['questions']) && is_array($sec['questions'])) {
                    foreach ($sec['questions'] as $qIdx => $qEntry) {
                        if (is_int($qEntry) || (is_string($qEntry) && ctype_digit($qEntry))) {
                            $qbid = (int) $qEntry;
                            $qbRow = $this->fetchQuestionBankOrFail($qbid, $schoolId);
                            $secQuestions[] = ['qbid' => $qbid, 'marks' => max(1, (int) ($qbRow['marks'] ?? 2))];
                        } elseif (is_array($qEntry)) {
                            $qbid = $this->toPositiveInt($qEntry['question_bank_id'] ?? ($qEntry['id'] ?? null));
                            if ($qbid === null) {
                                throw new ValidationException(["sections.{$idx}.questions.{$qIdx}" => 'question_bank_id is required']);
                            }
                            $qbRow = $this->fetchQuestionBankOrFail($qbid, $schoolId);
                            $qMarks = $this->toPositiveInt($qEntry['marks'] ?? null) ?? max(1, (int) ($qbRow['marks'] ?? 2));
                            $secQuestions[] = ['qbid' => $qbid, 'marks' => $qMarks];
                        }
                    }
                } elseif (isset($sec['question_ids']) && is_array($sec['question_ids'])) {
                    foreach ($sec['question_ids'] as $rawQid) {
                        $qbid = $this->toPositiveInt($rawQid);
                        if ($qbid !== null) {
                            $qbRow = $this->fetchQuestionBankOrFail($qbid, $schoolId);
                            $secQuestions[] = ['qbid' => $qbid, 'marks' => max(1, (int) ($qbRow['marks'] ?? 2))];
                        }
                    }
                }

                if ($secQuestions === []) {
                    throw new ValidationException(["sections.{$idx}.questions" => 'Each section must contain at least 1 question']);
                }

                $secMarks = array_sum(array_column($secQuestions, 'marks'));
                $paperTotalMarks += $secMarks;

                $insSec->bindValue(':qpid', $paperId, PDO::PARAM_INT);
                $insSec->bindValue(':mind', $this->toPositiveInt($sec['min_difficulty'] ?? 1) ?? 1, PDO::PARAM_INT);
                $insSec->bindValue(':maxd', $this->toPositiveInt($sec['max_difficulty'] ?? 10) ?? 10, PDO::PARAM_INT);
                $insSec->bindValue(':num', $num, PDO::PARAM_INT);
                $insSec->bindValue(':title', $secTitle, PDO::PARAM_STR);
                $insSec->bindValue(':inst', $secInst, $secInst === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
                $insSec->bindValue(':mcq', $hasMcq, PDO::PARAM_INT);
                $insSec->bindValue(':marks', $secMarks, PDO::PARAM_INT);
                $insSec->bindValue(':tneed', $this->toPositiveInt($sec['time_needed'] ?? 15) ?? 15, PDO::PARAM_INT);
                $insSec->bindValue(':qcnt', count($secQuestions), PDO::PARAM_INT);
                $insSec->execute();
                $secId = (int) $this->pdo->lastInsertId();

                foreach ($secQuestions as $sq) {
                    $insQpq->execute([
                        ':qbid' => $sq['qbid'],
                        ':qpid' => $paperId,
                        ':secid' => $secId,
                        ':marks' => $sq['marks'],
                    ]);
                    $bumpUsed->execute([':qbid' => $sq['qbid']]);
                }
            }

            $this->pdo->prepare('UPDATE question_paper SET total_marks = :tot WHERE question_paper_id = :id')
                ->execute([':tot' => $paperTotalMarks, ':id' => $paperId]);

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return $this->getQuestionPaper($session, $paperId);
    }

    /**
     * Generates BOTH Printable Question Paper `%PDF-1.4` (`class` or `exam_confidential` visibility)
     * and Teacher Solution Key `%PDF-1.4` (`exam_confidential` visibility) and files them into Unified DMS 2.0.
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function exportQuestionPaperPdf(AuthenticatedSession $session, int $paperId, array $body = []): array
    {
        $role = $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $paper = $this->fetchQuestionPaperOrFail($paperId, $schoolId);
        $sections = $this->loadPaperSectionsWithQuestions($paperId, false);
        if ($sections === []) {
            throw new ValidationException(['question_paper_id' => 'Question paper has no sections to export']);
        }

        $schoolName = $this->fetchSchoolTitle($schoolId);
        $paperTitle = (string) ($paper['title'] ?: ('Question Paper #' . $paperId));
        $subjectLabel = (string) ($paper['subject_title'] ?: 'Academic Assessment');
        $durationMinutes = (int) ($paper['duration_minutes'] ?? 60);
        $totalMarks = (int) ($paper['total_marks'] ?? 0);
        if ($totalMarks <= 0) {
            foreach ($sections as $sec) {
                $totalMarks += (int) $sec['marks'];
            }
        }

        $examId = $paper['exam_id'] !== null ? (int) $paper['exam_id'] : null;
        $schoolClassId = null;
        $schoolDivId = null;
        if ($examId !== null) {
            $exRow = $this->fetchUnitExamOrFail($examId, $schoolId);
            $schoolDivId = (int) $exRow['school_div_id'];
            $divInfo = $this->authService->assertDivisionInSchool($schoolDivId, $schoolId);
            $schoolClassId = $divInfo['school_class_id'];
        }

        $requestedQVis = is_string($body['question_paper_visibility'] ?? null)
            ? strtolower(trim($body['question_paper_visibility']))
            : null;
        $questionVisibility = in_array($requestedQVis, ['class', 'division', 'school', 'exam_confidential'], true)
            ? $requestedQVis
            : ($schoolClassId !== null ? 'class' : 'school');

        // Look up Exam Cell Confidential Vault folder if present
        $vaultFolderStmt = $this->pdo->prepare(
            'SELECT folder_id FROM dms_folders
             WHERE school_id = :sid AND visibility_scope = "exam_confidential" AND is_deleted = 0
             ORDER BY folder_id ASC LIMIT 1'
        );
        $vaultFolderStmt->execute([':sid' => $schoolId]);
        $examVaultFolderId = $vaultFolderStmt->fetchColumn();
        $examVaultFolderId = $examVaultFolderId !== false ? (int) $examVaultFolderId : null;

        $qLines = [];
        $sLines = [];
        $inst = trim((string) ($paper['instructions'] ?? ''));
        if ($inst !== '') {
            $qLines[] = 'Instructions: ' . $inst;
            $qLines[] = '';
            $sLines[] = 'Instructions: ' . $inst;
            $sLines[] = '';
        }

        $globalQNum = 1;
        foreach ($sections as $sec) {
            $secHeader = sprintf('SECTION %d: %s (%d Marks)', (int) $sec['number'], (string) $sec['title'], (int) $sec['marks']);
            $qLines[] = $secHeader;
            $sLines[] = $secHeader;
            if (!empty($sec['instructions'])) {
                $qLines[] = 'Note: ' . (string) $sec['instructions'];
                $sLines[] = 'Note: ' . (string) $sec['instructions'];
            }
            $qLines[] = '';
            $sLines[] = '';

            foreach ($sec['questions'] as $q) {
                $qHeader = sprintf('Q%d. %s  [%d Marks]', $globalQNum, (string) $q['question_text'], (int) $q['marks']);
                $qLines[] = $qHeader;
                $sLines[] = $qHeader;

                if (!empty($q['is_multiple_choice']) && is_array($q['options'] ?? null)) {
                    $opts = $q['options'];
                    $optLine1 = sprintf('   (A) %s     (B) %s', (string) ($opts['a'] ?? ''), (string) ($opts['b'] ?? ''));
                    $optLine2 = sprintf('   (C) %s     (D) %s', (string) ($opts['c'] ?? ''), (string) ($opts['d'] ?? ''));
                    $qLines[] = $optLine1;
                    $qLines[] = $optLine2;
                    $sLines[] = $optLine1;
                    $sLines[] = $optLine2;

                    $corrKey = strtolower((string) ($q['correct_choice'] ?? 'a'));
                    $corrLabel = strtoupper($corrKey) . ') ' . (string) ($opts[$corrKey] ?? '');
                    $sLines[] = '   [ANSWER KEY]: Option (' . $corrLabel;
                }

                if (!empty($q['answer_text'])) {
                    $sLines[] = '   [SOLUTION]: ' . (string) $q['answer_text'];
                }
                $qLines[] = '';
                $sLines[] = '';
                $globalQNum++;
            }
        }

        $issuedDisplay = (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format('Y-m-d H:i \U\T\C');

        $questionPdfBytes = PdfDocumentWriter::renderExamPaper(
            schoolName: $schoolName,
            paperTitle: $paperTitle,
            subjectLabel: $subjectLabel,
            badgeLabel: 'QUESTION PAPER',
            durationMinutes: $durationMinutes,
            totalMarks: $totalMarks,
            issuedAtDisplay: $issuedDisplay,
            bodyLines: $qLines
        );

        $solutionPdfBytes = PdfDocumentWriter::renderExamPaper(
            schoolName: $schoolName,
            paperTitle: $paperTitle . ' — Solution Key',
            subjectLabel: $subjectLabel,
            badgeLabel: 'CONFIDENTIAL KEY',
            durationMinutes: $durationMinutes,
            totalMarks: $totalMarks,
            issuedAtDisplay: $issuedDisplay,
            bodyLines: $sLines
        );

        $storedKeys = [];
        $this->pdo->beginTransaction();
        try {
            $qDoc = $this->storeBytesAsDmsDocument(
                session: $session,
                schoolId: $schoolId,
                folderId: $questionVisibility === 'exam_confidential' ? $examVaultFolderId : null,
                schoolClassId: $schoolClassId,
                schoolDivId: $schoolDivId,
                title: $paperTitle . ' (Printable Question Paper)',
                description: "Printable Question Paper PDF ({$totalMarks} Marks, {$durationMinutes} mins)",
                category: 'question_paper',
                visibilityScope: $questionVisibility,
                ownerEntityType: $examId !== null ? 'exam' : 'school',
                ownerEntityId: $examId ?? $schoolId,
                originalFilename: "question-paper-{$paperId}.pdf",
                mimeType: 'application/pdf',
                bytes: $questionPdfBytes,
                storedKeys: $storedKeys
            );

            $sDoc = $this->storeBytesAsDmsDocument(
                session: $session,
                schoolId: $schoolId,
                folderId: $examVaultFolderId,
                schoolClassId: $schoolClassId,
                schoolDivId: $schoolDivId,
                title: $paperTitle . ' (Teacher Solution Key)',
                description: "Confidential Solution Key & Marking Scheme PDF ({$totalMarks} Marks)",
                category: 'solution_paper',
                visibilityScope: 'exam_confidential',
                ownerEntityType: $examId !== null ? 'exam' : 'school',
                ownerEntityId: $examId ?? $schoolId,
                originalFilename: "solution-paper-{$paperId}.pdf",
                mimeType: 'application/pdf',
                bytes: $solutionPdfBytes,
                storedKeys: $storedKeys
            );

            if ($examId !== null) {
                $this->ensureDmsEntityLink($schoolId, $qDoc['document_id'], 'exam', $examId, $primeId);
                $this->ensureDmsEntityLink($schoolId, $sDoc['document_id'], 'exam', $examId, $primeId);
            }
            if ($schoolClassId !== null && $questionVisibility === 'class') {
                $this->ensureDmsEntityLink($schoolId, $qDoc['document_id'], 'class', $schoolClassId, $primeId);
            }

            $qPreviewUrl = "/api/v1/dms/documents/{$qDoc['document_id']}/preview";
            $sPreviewUrl = "/api/v1/dms/documents/{$sDoc['document_id']}/preview";

            $this->pdo->prepare(
                'UPDATE question_paper
                 SET question_pdf_document_id = :qdoc, solution_pdf_document_id = :sdoc,
                     question_download_link = :qurl, solution_download_link = :surl,
                     total_marks = :tot, is_final = 1, date_modified = NOW(6)
                 WHERE question_paper_id = :id'
            )->execute([
                ':qdoc' => $qDoc['document_id'],
                ':sdoc' => $sDoc['document_id'],
                ':qurl' => $qPreviewUrl,
                ':surl' => $sPreviewUrl,
                ':tot' => $totalMarks,
                ':id' => $paperId,
            ]);

            if ($examId !== null) {
                $this->pdo->prepare(
                    'UPDATE exam SET question_paper_link = :qurl, solution_paper_link = :surl, date_modified = NOW(6)
                     WHERE exam_id = :eid AND school_id = :sid'
                )->execute([':qurl' => $qPreviewUrl, ':surl' => $sPreviewUrl, ':eid' => $examId, ':sid' => $schoolId]);
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            foreach ($storedKeys as $k) {
                try {
                    $this->storage->delete($k);
                } catch (Throwable) {
                }
            }
            throw $e;
        }

        return [
            'question_paper_id' => $paperId,
            'exam_id' => $examId,
            'total_marks' => $totalMarks,
            'exported_by_role' => $role,
            'question_paper_document' => $qDoc,
            'solution_paper_document' => $sDoc,
        ];
    }

    // =========================================================================
    // S2.8 HANDWRITTEN ANSWER-SHEET SUBMISSION & RED-PEN CANVAS GRADER
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function listExamSubmissions(AuthenticatedSession $session, int $examId): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $exam = $this->fetchUnitExamOrFail($examId, $schoolId);
        $scopedStudentId = $this->resolveScopedStudentId($role, $primeId, $schoolId, $session->activeStudentId, null);

        $sql = 'SELECT sub.*, ps.roll_number,
                       TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
                FROM aya_exam_submissions sub
                INNER JOIN prime_students ps ON ps.student_id = sub.student_id
                WHERE sub.exam_id = :eid AND sub.school_id = :sid';
        $params = [':eid' => $examId, ':sid' => $schoolId];
        if ($scopedStudentId !== null) {
            $sql .= ' AND sub.student_id = :stuid';
            $params[':stuid'] = $scopedStudentId;
        }
        $sql .= ' ORDER BY COALESCE(ps.roll_number, 9999) ASC, sub.submission_id ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $items = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $items[] = $this->mapExamSubmissionRow($r);
        }

        return [
            'exam' => $this->mapUnitExamRow($exam),
            'submissions' => $items,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createExamSubmission(AuthenticatedSession $session, int $examId, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $exam = $this->fetchUnitExamOrFail($examId, $schoolId);
        $reqStudentId = $this->toPositiveInt($body['student_id'] ?? null);
        $studentId = $this->resolveScopedStudentId($role, $primeId, $schoolId, $session->activeStudentId, $reqStudentId);
        if ($studentId === null) {
            throw new ValidationException(['student_id' => 'student_id is required when submitting as teacher or admin']);
        }
        $stuInfo = $this->authService->assertStudentInSchool($studentId, $schoolId);
        if ($stuInfo['school_div_id'] !== (int) $exam['school_div_id']) {
            throw new ForbiddenException('forbidden_school_access', 'Student does not belong to this exam division');
        }

        /** @var list<int> $docIds */
        $docIds = [];
        if (isset($body['document_ids']) && is_array($body['document_ids'])) {
            foreach ($body['document_ids'] as $rawId) {
                $did = $this->toPositiveInt($rawId);
                if ($did !== null) {
                    $docIds[] = $did;
                }
            }
        } elseif (($singleDoc = $this->toPositiveInt($body['document_id'] ?? null)) !== null) {
            $docIds[] = $singleDoc;
        }
        $docIds = array_values(array_unique($docIds));
        if ($docIds === []) {
            throw new ValidationException(['document_ids' => 'Provide document_id or non-empty document_ids[] of DMS answer-sheet scans']);
        }

        foreach ($docIds as $did) {
            $this->assertDmsDocumentInSchool($did, $schoolId);
        }

        $primaryDocId = $docIds[0];
        $maxMarks = (float) $exam['max_score'];

        $this->pdo->beginTransaction();
        try {
            foreach ($docIds as $did) {
                $this->ensureDmsEntityLink($schoolId, $did, 'exam', $examId, $primeId);
                $this->ensureDmsEntityLink($schoolId, $did, 'student', $studentId, $primeId);
            }

            $ins = $this->pdo->prepare(
                'INSERT INTO aya_exam_submissions
                    (school_id, exam_id, student_id, status, sheet_document_ids_json, primary_document_id,
                     max_marks, submitted_by_prime_id, submitted_at, updated_at)
                 VALUES
                    (:sid, :eid, :stuid, "submitted", :djson, :pdoc, :maxm, :pid, NOW(6), NOW(6))
                 ON DUPLICATE KEY UPDATE
                    sheet_document_ids_json = VALUES(sheet_document_ids_json),
                    primary_document_id = VALUES(primary_document_id),
                    submitted_by_prime_id = VALUES(submitted_by_prime_id),
                    updated_at = NOW(6)'
            );
            $ins->execute([
                ':sid' => $schoolId,
                ':eid' => $examId,
                ':stuid' => $studentId,
                ':djson' => json_encode($docIds, JSON_THROW_ON_ERROR),
                ':pdoc' => $primaryDocId,
                ':maxm' => $maxMarks,
                ':pid' => $primeId,
            ]);

            $subSt = $this->pdo->prepare(
                'SELECT sub.*, ps.roll_number,
                        TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
                 FROM aya_exam_submissions sub
                 INNER JOIN prime_students ps ON ps.student_id = sub.student_id
                 WHERE sub.exam_id = :eid AND sub.student_id = :stuid LIMIT 1'
            );
            $subSt->execute([':eid' => $examId, ':stuid' => $studentId]);
            $savedRow = $subSt->fetch(PDO::FETCH_ASSOC);

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        if (!is_array($savedRow)) {
            throw new RuntimeException('Failed to reload saved exam submission');
        }

        return ['submission' => $this->mapExamSubmissionRow($savedRow)];
    }

    /**
     * Teacher Red-Pen Canvas Grader (`POST /api/v1/exams/{exam_id}/submissions/{submission_id}/grade`).
     * Stores vector stroke/stamp annotations, optional flattened `annotated_png_base64` into Unified DMS,
     * and atomically updates `exam_results` + division rankings + `evaluate_student`.
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function gradeExamSubmission(
        AuthenticatedSession $session,
        int $examId,
        int $submissionId,
        array $body
    ): array {
        $role = $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $exam = $this->fetchUnitExamOrFail($examId, $schoolId);
        $subStmt = $this->pdo->prepare(
            'SELECT sub.*, ps.school_class_id, ps.school_div_id, ps.roll_number,
                    TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
             FROM aya_exam_submissions sub
             INNER JOIN prime_students ps ON ps.student_id = sub.student_id
             WHERE sub.submission_id = :subid AND sub.exam_id = :eid AND sub.school_id = :sid
             LIMIT 1'
        );
        $subStmt->execute([':subid' => $submissionId, ':eid' => $examId, ':sid' => $schoolId]);
        $subRow = $subStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($subRow)) {
            throw new NotFoundException('Exam submission not found');
        }

        $maxMarks = (float) $exam['max_score'];
        $marksRaw = $body['marks_obtained'] ?? null;
        if (!is_int($marksRaw) && !is_float($marksRaw) && !(is_string($marksRaw) && is_numeric($marksRaw))) {
            throw new ValidationException(['marks_obtained' => 'marks_obtained is required']);
        }
        $marksObtained = round((float) $marksRaw, 2);
        if ($marksObtained < 0.0 || $marksObtained > $maxMarks) {
            throw new ValidationException(['marks_obtained' => "marks_obtained must be between 0 and {$maxMarks}"]);
        }

        $remarks = is_string($body['teacher_remarks'] ?? null) && trim($body['teacher_remarks']) !== ''
            ? substr(trim($body['teacher_remarks']), 0, 500)
            : 'Graded with Red-Pen Canvas annotations.';
        $annotations = isset($body['annotations_json']) && is_array($body['annotations_json'])
            ? $body['annotations_json']
            : (isset($body['annotations']) && is_array($body['annotations']) ? $body['annotations'] : null);

        $pngBytes = null;
        if (isset($body['annotated_png_base64']) && is_string($body['annotated_png_base64']) && trim($body['annotated_png_base64']) !== '') {
            $b64 = trim($body['annotated_png_base64']);
            if (str_starts_with($b64, 'data:image/png;base64,')) {
                $b64 = substr($b64, strlen('data:image/png;base64,'));
            }
            $decoded = base64_decode($b64, true);
            if (!is_string($decoded) || strlen($decoded) < 16 || !str_starts_with($decoded, "\x89PNG\r\n\x1a\n")) {
                throw new ValidationException(['annotated_png_base64' => 'annotated_png_base64 must be a valid base64-encoded PNG image']);
            }
            $pngBytes = $decoded;
        }

        $studentId = (int) $subRow['student_id'];
        $studentName = trim((string) ($subRow['student_name'] ?? "Student #{$studentId}"));
        $annotatedDocId = $subRow['annotated_document_id'] !== null ? (int) $subRow['annotated_document_id'] : null;

        $storedKeys = [];
        $this->pdo->beginTransaction();
        try {
            if ($pngBytes !== null) {
                $annDoc = $this->storeBytesAsDmsDocument(
                    session: $session,
                    schoolId: $schoolId,
                    folderId: null,
                    schoolClassId: (int) $subRow['school_class_id'],
                    schoolDivId: (int) $subRow['school_div_id'],
                    title: "{$exam['title']} - Graded Answer Sheet ({$studentName})",
                    description: "Red-Pen annotated answer sheet ({$marksObtained}/{$maxMarks}): {$remarks}",
                    category: 'annotated_answer_sheet',
                    visibilityScope: 'student',
                    ownerEntityType: 'student',
                    ownerEntityId: $studentId,
                    originalFilename: "graded-exam-{$examId}-student-{$studentId}.png",
                    mimeType: 'image/png',
                    bytes: $pngBytes,
                    storedKeys: $storedKeys
                );
                $annotatedDocId = $annDoc['document_id'];
                $this->ensureDmsEntityLink($schoolId, $annotatedDocId, 'student', $studentId, $primeId);
                $this->ensureDmsEntityLink($schoolId, $annotatedDocId, 'exam', $examId, $primeId);
            }

            $updSub = $this->pdo->prepare(
                'UPDATE aya_exam_submissions
                 SET status = "graded",
                     marks_obtained = :marks,
                     max_marks = :maxm,
                     teacher_remarks = :rem,
                     annotations_json = :ann,
                     annotated_document_id = :adoc,
                     graded_by_prime_id = :gby,
                     graded_at = NOW(6),
                     updated_at = NOW(6)
                 WHERE submission_id = :subid'
            );
            $updSub->bindValue(':marks', $marksObtained);
            $updSub->bindValue(':maxm', $maxMarks);
            $updSub->bindValue(':rem', $remarks, PDO::PARAM_STR);
            $updSub->bindValue(
                ':ann',
                $annotations !== null ? json_encode($annotations, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR) : $subRow['annotations_json'],
                ($annotations !== null || $subRow['annotations_json'] !== null) ? PDO::PARAM_STR : PDO::PARAM_NULL
            );
            $updSub->bindValue(':adoc', $annotatedDocId, $annotatedDocId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $updSub->bindValue(':gby', $primeId, PDO::PARAM_INT);
            $updSub->bindValue(':subid', $submissionId, PDO::PARAM_INT);
            $updSub->execute();

            $paperDocForLink = $annotatedDocId ?? ($subRow['primary_document_id'] !== null ? (int) $subRow['primary_document_id'] : null);
            $paperLink = $paperDocForLink !== null ? "/api/v1/dms/documents/{$paperDocForLink}/preview" : null;
            $obtainedInt = (int) round($marksObtained);
            $teacherId = $this->resolveSchoolTeacherId($schoolId, $role === 'teacher' ? $actorEntityId : (int) $exam['teacher_id']);

            $erChk = $this->pdo->prepare(
                'SELECT exam_result_id FROM exam_results
                 WHERE exam_id = :eid AND student_id = :stuid AND school_id = :sid LIMIT 1'
            );
            $erChk->execute([':eid' => $examId, ':stuid' => $studentId, ':sid' => $schoolId]);
            $existingErId = $erChk->fetchColumn();

            if ($existingErId !== false) {
                $examResultId = (int) $existingErId;
                $updEr = $this->pdo->prepare(
                    'UPDATE exam_results
                     SET obtained_score = :score,
                         teacher_comment_title = "Red-Pen Graded",
                         teacher_comment = :rem,
                         teacher_has_commented = 1,
                         teacher_comment_modified_date = NOW(6),
                         student_paper_link_attached = :has_link,
                         student_paper_link = :plink,
                         result_uploaded = 1,
                         is_deleted = 0,
                         date_modified = NOW(6)
                     WHERE exam_result_id = :erid'
                );
                $updEr->bindValue(':score', $obtainedInt, PDO::PARAM_INT);
                $updEr->bindValue(':rem', $remarks, PDO::PARAM_STR);
                $updEr->bindValue(':has_link', $paperLink !== null ? 1 : 0, PDO::PARAM_INT);
                $updEr->bindValue(':plink', $paperLink, $paperLink === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
                $updEr->bindValue(':erid', $examResultId, PDO::PARAM_INT);
                $updEr->execute();
            } else {
                $insEr = $this->pdo->prepare(
                    'INSERT INTO exam_results
                        (exam_id, school_id, teacher_id, subject_id, student_id, school_div_id,
                         obtained_score, teacher_comment_title, teacher_comment,
                         student_paper_link_attached, student_paper_link,
                         teacher_comment_created_date, teacher_comment_modified_date,
                         teacher_has_commented, notification_sent, result_uploaded, is_deleted,
                         created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                         date_created, date_modified)
                     VALUES
                        (:eid, :sid, :tid, :sub, :stuid, :div,
                         :score, "Red-Pen Graded", :rem,
                         :has_link, :plink, NOW(6), NOW(6),
                         1, 1, 1, 0, :pid, :aid, :role, NOW(6), NOW(6))'
                );
                $insEr->bindValue(':eid', $examId, PDO::PARAM_INT);
                $insEr->bindValue(':sid', $schoolId, PDO::PARAM_INT);
                $insEr->bindValue(':tid', $teacherId, PDO::PARAM_INT);
                $insEr->bindValue(':sub', (int) $exam['subject_id'], PDO::PARAM_INT);
                $insEr->bindValue(':stuid', $studentId, PDO::PARAM_INT);
                $insEr->bindValue(':div', (int) $exam['school_div_id'], PDO::PARAM_INT);
                $insEr->bindValue(':score', $obtainedInt, PDO::PARAM_INT);
                $insEr->bindValue(':rem', $remarks, PDO::PARAM_STR);
                $insEr->bindValue(':has_link', $paperLink !== null ? 1 : 0, PDO::PARAM_INT);
                $insEr->bindValue(':plink', $paperLink, $paperLink === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
                $insEr->bindValue(':pid', $primeId, PDO::PARAM_INT);
                $insEr->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $insEr->bindValue(':role', $role, PDO::PARAM_STR);
                $insEr->execute();
                $examResultId = (int) $this->pdo->lastInsertId();
            }

            // Recompute exam_results rankings across division
            $rkStmt = $this->pdo->prepare(
                'SELECT exam_result_id FROM exam_results
                 WHERE exam_id = :eid AND school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)
                 ORDER BY obtained_score DESC, student_id ASC'
            );
            $rkStmt->execute([':eid' => $examId, ':sid' => $schoolId]);
            $updRk = $this->pdo->prepare('UPDATE exam_results SET `rank` = :rk WHERE exam_result_id = :erid');
            $rankNum = 1;
            $assignedRank = 1;
            foreach ($rkStmt->fetchAll(PDO::FETCH_COLUMN) as $rid) {
                $ridInt = (int) $rid;
                if ($ridInt === $examResultId) {
                    $assignedRank = $rankNum;
                }
                $updRk->execute([':rk' => $rankNum++, ':erid' => $ridInt]);
            }

            $this->pdo->prepare(
                'UPDATE exam SET exam_conducted = 1, exam_results_uploaded = 1, date_modified = NOW(6)
                 WHERE exam_id = :eid AND school_id = :sid'
            )->execute([':eid' => $examId, ':sid' => $schoolId]);

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            foreach ($storedKeys as $k) {
                try {
                    $this->storage->delete($k);
                } catch (Throwable) {
                }
            }
            throw $e;
        }

        $reloadStmt = $this->pdo->prepare(
            'SELECT sub.*, ps.roll_number,
                    TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
             FROM aya_exam_submissions sub
             INNER JOIN prime_students ps ON ps.student_id = sub.student_id
             WHERE sub.submission_id = :subid LIMIT 1'
        );
        $reloadStmt->execute([':subid' => $submissionId]);
        $reloadedSub = $reloadStmt->fetch(PDO::FETCH_ASSOC);

        return [
            'submission' => is_array($reloadedSub) ? $this->mapExamSubmissionRow($reloadedSub) : null,
            'exam_result' => [
                'exam_result_id' => $examResultId,
                'exam_id' => $examId,
                'student_id' => $studentId,
                'student_name' => $studentName,
                'obtained_score' => $obtainedInt,
                'max_score' => (int) $exam['max_score'],
                'rank' => $assignedRank,
                'teacher_comment' => $remarks,
                'student_paper_link' => $paperLink,
            ],
        ];
    }

    // =========================================================================
    // S2.8 EXAM COACH GOALS PATCH & DELETE
    // =========================================================================

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateExamCoachGoal(AuthenticatedSession $session, int $goalId, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $goal = $this->fetchGoalOrFail($goalId, $schoolId);
        $this->assertCanManageStudentGoal($role, $primeId, $schoolId, (int) $goal['student_id']);

        $target = array_key_exists('target', $body) ? $this->toPositiveInt($body['target']) : (int) $goal['target'];
        if ($target === null || $target < 1 || $target > 100) {
            throw new ValidationException(['target' => 'target must be between 1 and 100']);
        }
        $dateGoalSql = (string) $goal['date_goal'];
        if (isset($body['date_goal']) && is_string($body['date_goal'])) {
            $dg = trim($body['date_goal']);
            if (!preg_match('/^\d{4}-\d{2}-\d{2}$/', $dg)) {
                throw new ValidationException(['date_goal' => 'date_goal must be YYYY-MM-DD']);
            }
            $dateGoalSql = $dg . ' 00:00:00.000000';
        }

        $this->pdo->prepare(
            'UPDATE student_goals SET target = :target, date_goal = :dgoal, date_modified = NOW(6)
             WHERE student_goal_id = :id'
        )->execute([
            ':target' => $target,
            ':dgoal' => $dateGoalSql,
            ':id' => $goalId,
        ]);

        $updated = $this->fetchGoalOrFail($goalId, $schoolId);
        return [
            'goal' => [
                'student_goal_id' => (int) $updated['student_goal_id'],
                'student_id' => (int) $updated['student_id'],
                'student_name' => trim((string) ($updated['student_name'] ?? '')),
                'subject_id' => (int) $updated['subject_id'],
                'subject_title' => (string) ($updated['subject_title'] ?? ''),
                'target' => (int) $updated['target'],
                'predicted' => (int) $updated['predicted'],
                'date_goal' => $this->formatIsoUtc(is_string($updated['date_goal'] ?? null) ? $updated['date_goal'] : null),
            ],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteExamCoachGoal(AuthenticatedSession $session, int $goalId): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $goal = $this->fetchGoalOrFail($goalId, $schoolId);
        $this->assertCanManageStudentGoal($role, $primeId, $schoolId, (int) $goal['student_id']);

        $this->pdo->prepare('UPDATE student_goals SET is_deleted = 1, date_modified = NOW(6) WHERE student_goal_id = :id')
            ->execute([':id' => $goalId]);

        return ['deleted' => true, 'student_goal_id' => $goalId];
    }

    // =========================================================================
    // INTERNAL HELPERS
    // =========================================================================

    /**
     * @param list<string> $storedKeys
     * @return array<string, mixed>
     */
    private function storeBytesAsDmsDocument(
        AuthenticatedSession $session,
        int $schoolId,
        ?int $folderId,
        ?int $schoolClassId,
        ?int $schoolDivId,
        string $title,
        string $description,
        string $category,
        string $visibilityScope,
        string $ownerEntityType,
        int $ownerEntityId,
        string $originalFilename,
        string $mimeType,
        string $bytes,
        array &$storedKeys
    ): array {
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();
        $byteSize = strlen($bytes);
        $sha256 = hash('sha256', $bytes);

        $insDoc = $this->pdo->prepare(
            'INSERT INTO dms_documents
                (school_id, folder_id, school_class_id, school_div_id, title, description, category, visibility_scope,
                 owner_entity_type, owner_entity_id, verification_status, verified_by_prime_id, verified_at,
                 current_version_id, version_count, created_by_user_id, created_by_prime_id, created_by_role,
                 is_deleted, created_at, updated_at)
             VALUES
                (:sid, :fid, :cid, :did, :title, :desc, :cat, :vis,
                 :otype, :oid, "verified", :vby, NOW(6),
                 NULL, 1, :uid, :pid, :role, 0, NOW(6), NOW(6))'
        );
        $insDoc->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $insDoc->bindValue(':fid', $folderId, $folderId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $insDoc->bindValue(':cid', $schoolClassId, $schoolClassId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $insDoc->bindValue(':did', $schoolDivId, $schoolDivId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $insDoc->bindValue(':title', substr($title, 0, 255), PDO::PARAM_STR);
        $insDoc->bindValue(':desc', substr($description, 0, 1000), PDO::PARAM_STR);
        $insDoc->bindValue(':cat', $category, PDO::PARAM_STR);
        $insDoc->bindValue(':vis', $visibilityScope, PDO::PARAM_STR);
        $insDoc->bindValue(':otype', $ownerEntityType, PDO::PARAM_STR);
        $insDoc->bindValue(':oid', $ownerEntityId, PDO::PARAM_INT);
        $insDoc->bindValue(':vby', $primeId, PDO::PARAM_INT);
        $insDoc->bindValue(':uid', $session->userId, PDO::PARAM_INT);
        $insDoc->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $insDoc->bindValue(':role', $role, PDO::PARAM_STR);
        $insDoc->execute();
        $documentId = (int) $this->pdo->lastInsertId();

        $ext = pathinfo($originalFilename, PATHINFO_EXTENSION) ?: 'bin';
        $storageKey = sprintf('schools/%d/docs/%d/v1_%s.%s', $schoolId, $documentId, bin2hex(random_bytes(8)), $ext);

        $mem = fopen('php://temp', 'w+b');
        if (!is_resource($mem)) {
            throw new RuntimeException('Failed to allocate temporary stream for DMS storage');
        }
        try {
            fwrite($mem, $bytes);
            rewind($mem);
            $this->storage->putStream($storageKey, $mem, $byteSize, $mimeType);
        } finally {
            fclose($mem);
        }
        $storedKeys[] = $storageKey;

        $insVer = $this->pdo->prepare(
            'INSERT INTO dms_document_versions
                (document_id, school_id, version_number, storage_driver, storage_key, original_filename,
                 mime_type, byte_size, sha256_checksum, uploaded_by_user_id, uploaded_by_prime_id, created_at)
             VALUES
                (:did, :sid, 1, :drv, :skey, :fname, :mime, :bsize, :sha, :uid, :pid, NOW(6))'
        );
        $insVer->execute([
            ':did' => $documentId,
            ':sid' => $schoolId,
            ':drv' => $this->storage->driverName(),
            ':skey' => $storageKey,
            ':fname' => $originalFilename,
            ':mime' => $mimeType,
            ':bsize' => $byteSize,
            ':sha' => $sha256,
            ':uid' => $session->userId,
            ':pid' => $primeId,
        ]);
        $versionId = (int) $this->pdo->lastInsertId();

        $this->pdo->prepare('UPDATE dms_documents SET current_version_id = :vid WHERE document_id = :did')
            ->execute([':vid' => $versionId, ':did' => $documentId]);

        $this->pdo->prepare(
            'INSERT INTO dms_audit_logs
                (school_id, document_id, version_id, actor_user_id, actor_prime_id, actor_role, action, detail_json, created_at)
             VALUES (:sid, :did, :vid, :uid, :pid, :role, "upload", :json, NOW(6))'
        )->execute([
            ':sid' => $schoolId,
            ':did' => $documentId,
            ':vid' => $versionId,
            ':uid' => $session->userId,
            ':pid' => $primeId,
            ':role' => $role,
            ':json' => json_encode(['category' => $category, 'visibility_scope' => $visibilityScope], JSON_THROW_ON_ERROR),
        ]);

        return [
            'document_id' => $documentId,
            'version_id' => $versionId,
            'title' => substr($title, 0, 255),
            'category' => $category,
            'visibility_scope' => $visibilityScope,
            'mime_type' => $mimeType,
            'byte_size' => $byteSize,
            'sha256_checksum' => $sha256,
            'preview_url' => "/api/v1/dms/documents/{$documentId}/preview",
            'download_url' => "/api/v1/dms/documents/{$documentId}/download",
        ];
    }

    private function ensureDmsEntityLink(int $schoolId, int $documentId, string $entityType, int $entityId, int $primeId): void
    {
        $this->pdo->prepare(
            'INSERT IGNORE INTO dms_entity_links (school_id, document_id, entity_type, entity_id, created_by_prime_id, created_at)
             VALUES (:sid, :did, :etype, :eid, :pid, NOW(6))'
        )->execute([
            ':sid' => $schoolId,
            ':did' => $documentId,
            ':etype' => $entityType,
            ':eid' => $entityId,
            ':pid' => $primeId,
        ]);
    }

    /**
     * @return list<array<string, mixed>>
     */
    private function loadPaperSectionsWithQuestions(int $paperId, bool $hideSolutions): array
    {
        $secStmt = $this->pdo->prepare(
            'SELECT * FROM question_paper_sections
             WHERE question_paper_id = :qpid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY number ASC, question_paper_section_id ASC'
        );
        $secStmt->execute([':qpid' => $paperId]);

        $qStmt = $this->pdo->prepare(
            'SELECT qpq.question_paper_question_id, qpq.marks AS paper_marks,
                    qb.*, COALESCE(s.subject_title, "") AS subject_title,
                    COALESCE(c.chapter_title, "") AS chapter_title
             FROM question_paper_questions qpq
             INNER JOIN question_bank qb ON qb.question_bank_id = qpq.question_bank_id
             LEFT JOIN subjects s ON s.subject_id = qb.subject_id
             LEFT JOIN chapters c ON c.chapter_id = qb.chapter_id
             WHERE qpq.question_paper_section_id = :secid AND (qpq.is_deleted = 0 OR qpq.is_deleted IS NULL)
             ORDER BY qpq.question_paper_question_id ASC'
        );

        $sections = [];
        foreach ($secStmt->fetchAll(PDO::FETCH_ASSOC) as $s) {
            $secId = (int) $s['question_paper_section_id'];
            $qStmt->execute([':secid' => $secId]);
            $questions = [];
            foreach ($qStmt->fetchAll(PDO::FETCH_ASSOC) as $qr) {
                $mapped = $this->mapQuestionBankRow($qr, $hideSolutions);
                $mapped['question_paper_question_id'] = (int) $qr['question_paper_question_id'];
                $mapped['marks'] = (int) $qr['paper_marks'];
                $questions[] = $mapped;
            }

            $sections[] = [
                'question_paper_section_id' => $secId,
                'number' => (int) $s['number'],
                'title' => is_string($s['title'] ?? null) && $s['title'] !== '' ? $s['title'] : ('Section ' . $s['number']),
                'instructions' => is_string($s['instructions'] ?? null) ? $s['instructions'] : null,
                'has_multiple_choice' => (int) ($s['has_multiple_choice'] ?? 0) === 1,
                'marks' => (int) ($s['marks'] ?? 0),
                'time_needed' => (int) ($s['time_needed'] ?? 0),
                'number_of_questions' => count($questions),
                'questions' => $questions,
            ];
        }
        return $sections;
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function mapQuestionBankRow(array $r, bool $hideAnswer): array
    {
        $isMcq = (int) ($r['is_multiple_choice'] ?? 0) === 1;
        $item = [
            'question_bank_id' => (int) $r['question_bank_id'],
            'school_id' => (int) $r['school_id'],
            'subject_id' => (int) $r['subject_id'],
            'subject_title' => (string) ($r['subject_title'] ?? ''),
            'chapter_id' => (int) $r['chapter_id'],
            'chapter_title' => (string) ($r['chapter_title'] ?? ''),
            'difficulty' => (int) ($r['difficulty'] ?? 1),
            'marks' => (int) ($r['marks'] ?? 2),
            'time_needed' => (int) ($r['time_needed'] ?? 0),
            'used_count' => (int) ($r['used_count'] ?? 0),
            'is_public' => (int) ($r['is_public'] ?? 0) === 1,
            'is_multiple_choice' => $isMcq,
            'question_text' => (string) ($r['question_text'] ?? ''),
            'options' => $isMcq ? [
                'a' => (string) ($r['choice_one_text'] ?? ''),
                'b' => (string) ($r['choice_two_text'] ?? ''),
                'c' => (string) ($r['choice_three_text'] ?? ''),
                'd' => (string) ($r['choice_four_text'] ?? ''),
            ] : null,
        ];

        if (!$hideAnswer) {
            $corr = null;
            if ($isMcq) {
                if ((int) ($r['choice_one_is_answer'] ?? 0) === 1) {
                    $corr = 'a';
                } elseif ((int) ($r['choice_two_is_answer'] ?? 0) === 1) {
                    $corr = 'b';
                } elseif ((int) ($r['choice_three_is_answer'] ?? 0) === 1) {
                    $corr = 'c';
                } elseif ((int) ($r['choice_four_is_answer'] ?? 0) === 1) {
                    $corr = 'd';
                }
            }
            $item['correct_choice'] = $corr;
            $item['answer_text'] = is_string($r['answer_text'] ?? null) ? $r['answer_text'] : null;
        }

        return $item;
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function mapExamSubmissionRow(array $r): array
    {
        $docIds = [];
        if (is_string($r['sheet_document_ids_json'] ?? null)) {
            $decoded = json_decode($r['sheet_document_ids_json'], true);
            if (is_array($decoded)) {
                $docIds = array_values(array_map('intval', $decoded));
            }
        }
        $annotations = null;
        if (is_string($r['annotations_json'] ?? null) && $r['annotations_json'] !== '') {
            $decodedAnn = json_decode($r['annotations_json'], true);
            if (is_array($decodedAnn)) {
                $annotations = $decodedAnn;
            }
        }

        $pDoc = $r['primary_document_id'] !== null ? (int) $r['primary_document_id'] : null;
        $aDoc = $r['annotated_document_id'] !== null ? (int) $r['annotated_document_id'] : null;

        return [
            'submission_id' => (int) $r['submission_id'],
            'school_id' => (int) $r['school_id'],
            'exam_id' => (int) $r['exam_id'],
            'student_id' => (int) $r['student_id'],
            'student_name' => trim((string) ($r['student_name'] ?? '')),
            'roll_number' => $r['roll_number'] !== null ? (int) $r['roll_number'] : null,
            'status' => (string) $r['status'],
            'document_ids' => $docIds,
            'primary_document_id' => $pDoc,
            'primary_preview_url' => $pDoc !== null ? "/api/v1/dms/documents/{$pDoc}/preview" : null,
            'annotated_document_id' => $aDoc,
            'annotated_preview_url' => $aDoc !== null ? "/api/v1/dms/documents/{$aDoc}/preview" : null,
            'annotations_json' => $annotations,
            'marks_obtained' => $r['marks_obtained'] !== null ? round((float) $r['marks_obtained'], 2) : null,
            'max_marks' => round((float) $r['max_marks'], 2),
            'teacher_remarks' => is_string($r['teacher_remarks'] ?? null) ? $r['teacher_remarks'] : null,
            'submitted_at' => $this->formatIsoUtc(is_string($r['submitted_at'] ?? null) ? $r['submitted_at'] : null),
            'graded_at' => $this->formatIsoUtc(is_string($r['graded_at'] ?? null) ? $r['graded_at'] : null),
        ];
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function mapUnitExamRow(array $r): array
    {
        return [
            'exam_id' => (int) $r['exam_id'],
            'tier' => 'unit',
            'school_id' => (int) $r['school_id'],
            'subject_id' => (int) $r['subject_id'],
            'subject_title' => (string) ($r['subject_title'] ?? ''),
            'school_div_id' => (int) $r['school_div_id'],
            'div_name' => (string) ($r['div_name'] ?? ''),
            'exam_type' => (string) ($r['exam_type'] ?? 'teacher'),
            'title' => (string) ($r['title'] ?? ''),
            'description' => (string) ($r['description'] ?? ''),
            'max_score' => (int) $r['max_score'],
            'passing_score' => (int) $r['passing_score'],
            'exam_conducted' => (int) ($r['exam_conducted'] ?? 0) === 1,
            'results_uploaded' => (int) ($r['exam_results_uploaded'] ?? 0) === 1,
            'question_paper_link' => is_string($r['question_paper_link'] ?? null) ? $r['question_paper_link'] : null,
            'exam_start_time' => $this->formatIsoUtc(is_string($r['exam_start_time'] ?? null) ? $r['exam_start_time'] : null),
            'exam_end_time' => $this->formatIsoUtc(is_string($r['exam_end_time'] ?? null) ? $r['exam_end_time'] : null),
        ];
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchUnitExamOrFail(int $examId, int $schoolId): array
    {
        $st = $this->pdo->prepare(
            'SELECT e.*, COALESCE(s.subject_title, "") AS subject_title, COALESCE(sd.div_name, "") AS div_name
             FROM exam e
             LEFT JOIN subjects s ON s.subject_id = e.subject_id
             LEFT JOIN school_div sd ON sd.school_div_id = e.school_div_id
             WHERE e.exam_id = :id AND (e.is_deleted = 0 OR e.is_deleted IS NULL) LIMIT 1'
        );
        $st->execute([':id' => $examId]);
        $row = $st->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Exam not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Exam belongs to another school');
        }
        return $row;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchTermExamOrFail(int $examMainId, int $schoolId): array
    {
        $st = $this->pdo->prepare(
            'SELECT * FROM exam_main WHERE exam_main_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
        );
        $st->execute([':id' => $examMainId]);
        $row = $st->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Term exam not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Term exam belongs to another school');
        }
        return $row;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchPracticeExamOrFail(int $practiceId, int $schoolId): array
    {
        $st = $this->pdo->prepare(
            'SELECT ep.*, pu.school_id AS creator_school_id
             FROM exam_practice ep
             LEFT JOIN prime_users pu ON pu.user_prime_id = ep.created_by_user_prime_id
             WHERE ep.exam_practice_id = :id AND (ep.is_deleted = 0 OR ep.is_deleted IS NULL) LIMIT 1'
        );
        $st->execute([':id' => $practiceId]);
        $row = $st->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Practice exam not found');
        }
        $ownerSchool = (int) ($row['school_id'] ?? $row['creator_school_id'] ?? 0);
        if ($ownerSchool !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Practice exam belongs to another school');
        }
        return $row;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchQuestionBankOrFail(int $questionId, int $schoolId): array
    {
        $st = $this->pdo->prepare(
            'SELECT qb.*, COALESCE(s.subject_title, "") AS subject_title,
                    COALESCE(c.chapter_title, "") AS chapter_title
             FROM question_bank qb
             LEFT JOIN subjects s ON s.subject_id = qb.subject_id
             LEFT JOIN chapters c ON c.chapter_id = qb.chapter_id
             WHERE qb.question_bank_id = :id AND (qb.is_deleted = 0 OR qb.is_deleted IS NULL) LIMIT 1'
        );
        $st->execute([':id' => $questionId]);
        $row = $st->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Question bank item not found');
        }
        if ((int) $row['school_id'] !== $schoolId && (int) ($row['is_public'] ?? 0) !== 1) {
            throw new ForbiddenException('forbidden_school_access', 'Question bank item belongs to another school');
        }
        return $row;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchQuestionPaperOrFail(int $paperId, int $schoolId): array
    {
        $st = $this->pdo->prepare(
            'SELECT qp.*, COALESCE(qp.school_id, e.school_id, pu.school_id) AS owner_school_id,
                    COALESCE(qp.subject_id, e.subject_id) AS effective_subject_id,
                    COALESCE(s.subject_title, "") AS subject_title
             FROM question_paper qp
             LEFT JOIN exam e ON e.exam_id = qp.exam_id
             LEFT JOIN prime_users pu ON pu.user_prime_id = qp.created_by_user_prime_id
             LEFT JOIN subjects s ON s.subject_id = COALESCE(qp.subject_id, e.subject_id)
             WHERE qp.question_paper_id = :id AND (qp.is_deleted = 0 OR qp.is_deleted IS NULL) LIMIT 1'
        );
        $st->execute([':id' => $paperId]);
        $row = $st->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Question paper not found');
        }
        if ((int) $row['owner_school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Question paper belongs to another school');
        }
        return $row;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchGoalOrFail(int $goalId, int $schoolId): array
    {
        $st = $this->pdo->prepare(
            'SELECT sg.*, ps.school_id, ss.subject_id, COALESCE(s.subject_title, "") AS subject_title,
                    TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
             FROM student_goals sg
             INNER JOIN prime_students ps ON ps.student_id = sg.student_id
             INNER JOIN subject_students ss ON ss.subject_student_id = sg.subject_student_id
             LEFT JOIN subjects s ON s.subject_id = ss.subject_id
             WHERE sg.student_goal_id = :id AND (sg.is_deleted = 0 OR sg.is_deleted IS NULL) LIMIT 1'
        );
        $st->execute([':id' => $goalId]);
        $row = $st->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Exam Coach goal not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Goal belongs to another school');
        }
        return $row;
    }

    private function assertCanManageStudentGoal(string $role, int $primeId, int $schoolId, int $goalStudentId): void
    {
        if (in_array($role, ['student', 'junior_kids'], true)) {
            $ownId = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($ownId !== $goalStudentId) {
                throw new ForbiddenException('forbidden_child_link', 'Students may only modify their own goals');
            }
            return;
        }
        if ($role === 'guardian') {
            $this->authService->assertGuardianChildLink($primeId, $schoolId, $goalStudentId);
            return;
        }
        if (!in_array($role, ['teacher', 'principal', 'school_admin', 'main_admin'], true)) {
            throw new ForbiddenException('forbidden_role', 'Insufficient privileges to modify Exam Coach goals');
        }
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
                throw new ForbiddenException('forbidden_role', 'Student profile not found');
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
        return $requestedStudentId;
    }

    private function fetchSchoolTitle(int $schoolId): string
    {
        $st = $this->pdo->prepare(
            'SELECT COALESCE(gs.title, "Aya School Campus")
             FROM prime_schools ps
             LEFT JOIN guest_schools gs ON gs.guest_school_id = ps.guest_school_id
             WHERE ps.school_id = :sid LIMIT 1'
        );
        $st->execute([':sid' => $schoolId]);
        $title = $st->fetchColumn();
        return is_string($title) && trim($title) !== '' ? trim($title) : 'Aya School Campus';
    }

    private function assertDmsDocumentInSchool(int $documentId, int $schoolId): void
    {
        $st = $this->pdo->prepare('SELECT school_id FROM dms_documents WHERE document_id = :id AND is_deleted = 0 LIMIT 1');
        $st->execute([':id' => $documentId]);
        $ownerSchool = $st->fetchColumn();
        if ($ownerSchool === false) {
            throw new NotFoundException("DMS document #{$documentId} not found");
        }
        if ((int) $ownerSchool !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'DMS document belongs to another school');
        }
    }

    private function assertSubjectExists(int $subjectId): void
    {
        $st = $this->pdo->prepare('SELECT subject_id FROM subjects WHERE subject_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
        $st->execute([':id' => $subjectId]);
        if ($st->fetchColumn() === false) {
            throw new NotFoundException('Subject not found');
        }
    }

    private function assertChapterMatchesSchoolAndSubject(int $chapterId, int $schoolId, int $subjectId): void
    {
        $st = $this->pdo->prepare(
            'SELECT c.subject_id, pu.school_id
             FROM chapters c
             INNER JOIN prime_users pu ON pu.user_prime_id = c.created_by_user_prime_id
             WHERE c.chapter_id = :id AND (c.is_deleted = 0 OR c.is_deleted IS NULL)
             LIMIT 1'
        );
        $st->execute([':id' => $chapterId]);
        $row = $st->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Chapter not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Chapter belongs to another school');
        }
        if ((int) $row['subject_id'] !== $subjectId) {
            throw new ValidationException(['chapter_id' => 'chapter_id does not belong to the specified subject_id']);
        }
    }

    private function resolveSchoolTeacherId(int $schoolId, ?int $preferredTeacherId): int
    {
        if ($preferredTeacherId !== null && $preferredTeacherId > 0) {
            return $preferredTeacherId;
        }
        $st = $this->pdo->prepare(
            'SELECT teacher_id FROM prime_teachers WHERE school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL) ORDER BY teacher_id ASC LIMIT 1'
        );
        $st->execute([':school_id' => $schoolId]);
        $tid = $st->fetchColumn();
        if ($tid === false) {
            throw new NotFoundException('No active teacher found in school');
        }
        return (int) $tid;
    }

    private function parseDateTime(mixed $raw): ?DateTimeImmutable
    {
        if (!is_string($raw) || trim($raw) === '') {
            return null;
        }
        try {
            return new DateTimeImmutable(trim($raw), new DateTimeZone('UTC'));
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
