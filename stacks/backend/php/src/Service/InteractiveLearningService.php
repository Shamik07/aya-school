<?php

declare(strict_types=1);

namespace Aya\Service;

use Aya\Config\AppConfig;
use Aya\Exception\ForbiddenException;
use Aya\Exception\NotFoundException;
use Aya\Exception\ServiceUnavailableException;
use Aya\Exception\ValidationException;
use Aya\Security\AuthContextService;
use Aya\Security\AuthenticatedSession;
use DateTimeImmutable;
use DateTimeZone;
use PDO;
use Throwable;

final class InteractiveLearningService
{
    private const MEETING_PROVIDERS = ['livekit', 'external_meet', 'external_zoom', 'external_jitsi'];
    private const LIBRARY_TYPES = ['book', 'video', 'app', 'game'];

    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService,
        private readonly AppConfig $config
    ) {
    }

    // =========================================================================
    // S2.1 INTERACTIVE QUIZ ENGINE (Decks, Multi-Question Attempts & Leaderboard)
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function getQuiz(AuthenticatedSession $session, int $quizId): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $hideAnswers = $session->isStudentLike();

        $quizRow = $this->fetchQuizOrFail($quizId, $schoolId);
        $questions = $this->loadQuizQuestions((int) $quizRow['quiz_id'], $hideAnswers);

        $attStmt = $this->pdo->prepare(
            'SELECT attempt_id, score_points, max_points, correct_count, total_questions, duration_seconds, created_at
             FROM aya_quiz_attempts
             WHERE quiz_id = :qid AND user_prime_id = :pid
             ORDER BY attempt_id DESC LIMIT 5'
        );
        $attStmt->execute([':qid' => $quizId, ':pid' => $primeId]);
        $attempts = [];
        foreach ($attStmt->fetchAll(PDO::FETCH_ASSOC) as $a) {
            $maxPts = max(1, (int) $a['max_points']);
            $attempts[] = [
                'attempt_id' => (int) $a['attempt_id'],
                'score_points' => (int) $a['score_points'],
                'max_points' => (int) $a['max_points'],
                'correct_count' => (int) $a['correct_count'],
                'total_questions' => (int) $a['total_questions'],
                'percentage' => (int) round(((int) $a['score_points'] / $maxPts) * 100),
                'duration_seconds' => (int) $a['duration_seconds'],
                'created_at' => $this->formatIsoUtc(is_string($a['created_at'] ?? null) ? $a['created_at'] : null),
            ];
        }

        return [
            'quiz' => [
                'quiz_id' => (int) $quizRow['quiz_id'],
                'school_id' => (int) $quizRow['school_id'],
                'subject_id' => (int) $quizRow['subject_id'],
                'subject_title' => (string) ($quizRow['subject_title'] ?? ''),
                'chapter_id' => (int) $quizRow['chapter_id'],
                'chapter_title' => (string) ($quizRow['chapter_title'] ?? ''),
                'school_div_id' => $quizRow['school_div_id'] !== null ? (int) $quizRow['school_div_id'] : null,
                'title' => (string) $quizRow['title'],
                'description' => is_string($quizRow['description'] ?? null) ? $quizRow['description'] : '',
                'time_limit_seconds' => (int) $quizRow['time_limit_seconds'],
                'total_points' => (int) $quizRow['total_points'],
                'question_count' => count($questions),
                'is_published' => (int) $quizRow['is_published'] === 1,
                'questions' => $questions,
                'recent_attempts' => $attempts,
            ],
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createQuiz(AuthenticatedSession $session, array $body): array
    {
        $this->requireContentWriter($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $chapterId = $this->toPositiveInt($body['chapter_id'] ?? null);
        $schoolDivId = $this->toPositiveInt($body['school_div_id'] ?? null);
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : null;
        $timeLimit = $this->toPositiveInt($body['time_limit_seconds'] ?? 120) ?? 120;
        $isPublished = array_key_exists('is_published', $body) ? (bool) $body['is_published'] : true;

        $rawQuestions = $body['questions'] ?? null;
        if (!is_array($rawQuestions) && isset($body['question'])) {
            $rawQuestions = [$body];
            if ($title === '') {
                $title = substr(trim((string) $body['question']), 0, 120);
            }
        }

        $errors = [];
        if ($subjectId === null) {
            $errors['subject_id'] = 'subject_id must be a positive integer';
        }
        if ($chapterId === null) {
            $errors['chapter_id'] = 'chapter_id must be a positive integer';
        }
        if ($title === '' || strlen($title) > 255) {
            $errors['title'] = 'title must be 1..255 characters';
        }
        if (!is_array($rawQuestions) || $rawQuestions === []) {
            $errors['questions'] = 'questions must be a non-empty array';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $subjectId */
        /** @var int $chapterId */
        /** @var list<mixed> $rawQuestions */
        $this->assertSubjectExists($subjectId);
        $this->assertChapterMatchesSchoolAndSubject($chapterId, $schoolId, $subjectId);
        if ($schoolDivId !== null) {
            $this->authService->assertDivisionInSchool($schoolDivId, $schoolId);
        }

        $validatedQuestions = $this->validateQuizQuestionsInput($rawQuestions);
        $totalPoints = array_sum(array_column($validatedQuestions, 'points'));

        $this->pdo->beginTransaction();
        try {
            $insQuiz = $this->pdo->prepare(
                'INSERT INTO aya_quizzes
                    (school_id, subject_id, chapter_id, school_div_id, title, description,
                     time_limit_seconds, total_points, is_published, is_deleted, created_by_prime_id, created_at, updated_at)
                 VALUES
                    (:sid, :sub, :chap, :div, :title, :desc, :tlim, :tpts, :pub, 0, :pid, NOW(6), NOW(6))'
            );
            $insQuiz->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $insQuiz->bindValue(':sub', $subjectId, PDO::PARAM_INT);
            $insQuiz->bindValue(':chap', $chapterId, PDO::PARAM_INT);
            $insQuiz->bindValue(':div', $schoolDivId, $schoolDivId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insQuiz->bindValue(':title', $title, PDO::PARAM_STR);
            $insQuiz->bindValue(':desc', $description, $description === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $insQuiz->bindValue(':tlim', $timeLimit, PDO::PARAM_INT);
            $insQuiz->bindValue(':tpts', $totalPoints, PDO::PARAM_INT);
            $insQuiz->bindValue(':pub', $isPublished ? 1 : 0, PDO::PARAM_INT);
            $insQuiz->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $insQuiz->execute();
            $quizId = (int) $this->pdo->lastInsertId();

            $this->insertQuizQuestions($quizId, $schoolId, $subjectId, $chapterId, $primeId, $validatedQuestions);
            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return $this->getQuiz($session, $quizId);
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateQuiz(AuthenticatedSession $session, int $quizId, array $body): array
    {
        $this->requireContentWriter($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $existing = $this->fetchQuizOrFail($quizId, $schoolId);

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : (string) $existing['title'];
        if ($title === '' || strlen($title) > 255) {
            throw new ValidationException(['title' => 'title must be 1..255 characters']);
        }
        $description = array_key_exists('description', $body)
            ? (is_string($body['description']) ? trim($body['description']) : null)
            : $existing['description'];
        $timeLimit = $this->toPositiveInt($body['time_limit_seconds'] ?? null) ?? (int) $existing['time_limit_seconds'];
        $isPublished = array_key_exists('is_published', $body)
            ? ((bool) $body['is_published'] ? 1 : 0)
            : (int) $existing['is_published'];

        $validatedQuestions = null;
        $totalPoints = (int) $existing['total_points'];
        if (isset($body['questions']) && is_array($body['questions'])) {
            if ($body['questions'] === []) {
                throw new ValidationException(['questions' => 'questions must not be empty']);
            }
            $validatedQuestions = $this->validateQuizQuestionsInput($body['questions']);
            $totalPoints = array_sum(array_column($validatedQuestions, 'points'));
        }

        $this->pdo->beginTransaction();
        try {
            $upd = $this->pdo->prepare(
                'UPDATE aya_quizzes
                 SET title = :title, description = :desc, time_limit_seconds = :tlim,
                     total_points = :tpts, is_published = :pub, updated_at = NOW(6)
                 WHERE quiz_id = :id AND school_id = :sid'
            );
            $upd->bindValue(':title', $title, PDO::PARAM_STR);
            $upd->bindValue(':desc', $description, $description === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $upd->bindValue(':tlim', $timeLimit, PDO::PARAM_INT);
            $upd->bindValue(':tpts', $totalPoints, PDO::PARAM_INT);
            $upd->bindValue(':pub', $isPublished, PDO::PARAM_INT);
            $upd->bindValue(':id', $quizId, PDO::PARAM_INT);
            $upd->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $upd->execute();

            if ($validatedQuestions !== null) {
                $this->pdo->prepare('UPDATE quiz_database SET is_deleted = 1, date_modified = NOW(6) WHERE quiz_id = :qid')
                    ->execute([':qid' => $quizId]);
                $this->insertQuizQuestions(
                    $quizId,
                    $schoolId,
                    (int) $existing['subject_id'],
                    (int) $existing['chapter_id'],
                    $primeId,
                    $validatedQuestions
                );
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return $this->getQuiz($session, $quizId);
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteQuiz(AuthenticatedSession $session, int $quizId): array
    {
        $this->requireContentWriter($session);
        $schoolId = $session->requireSchoolId();
        $this->fetchQuizOrFail($quizId, $schoolId);

        $this->pdo->prepare('UPDATE aya_quizzes SET is_deleted = 1, updated_at = NOW(6) WHERE quiz_id = :id AND school_id = :sid')
            ->execute([':id' => $quizId, ':sid' => $schoolId]);
        $this->pdo->prepare('UPDATE quiz_database SET is_deleted = 1, date_modified = NOW(6) WHERE quiz_id = :id')
            ->execute([':id' => $quizId]);

        return ['deleted' => true, 'quiz_id' => $quizId];
    }

    /**
     * Evaluates either a multi-question quiz deck attempt (`answers` array) OR a single-question attempt (`selected_option`).
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function submitQuizAttempt(AuthenticatedSession $session, int $id, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();
        if (
            $role === 'junior_kids'
            || $session->activeSubRole === 'junior_kids'
            || in_array($role, ['guest', 'staff', 'trustee', 'ex_student'], true)
        ) {
            throw new ForbiddenException('forbidden_role', 'Timed quizzes are not enabled for this role');
        }
        $durationSeconds = max(0, (int) ($body['duration_seconds'] ?? 0));

        // Mode 1: Single-question attempt compatibility (e.g. {"selected_option": "a"})
        if (!isset($body['answers'])) {
            $rawOpt = $body['selected_option'] ?? ($body['selected_choice'] ?? null);
            $selected = is_string($rawOpt) ? strtolower(trim($rawOpt)) : '';
            if (!in_array($selected, ['a', 'b', 'c', 'd'], true)) {
                throw new ValidationException(['selected_option' => 'selected_option must be a, b, c, or d (or provide answers[])']);
            }

            $stmt = $this->pdo->prepare(
                'SELECT q.quiz_database_id, q.quiz_id, q.subject_id, q.chapter_id, q.question,
                        q.option_a_is_answer, q.option_b_is_answer, q.option_c_is_answer, q.option_d_is_answer,
                        COALESCE(q.points, 10) AS points, q.explanation, q.is_deleted,
                        COALESCE(q.school_id, pu.school_id) AS owner_school_id
                 FROM quiz_database q
                 INNER JOIN chapters c ON c.chapter_id = q.chapter_id
                 LEFT JOIN prime_users pu ON pu.user_prime_id = c.created_by_user_prime_id
                 WHERE q.quiz_database_id = :id LIMIT 1'
            );
            $stmt->execute([':id' => $id]);
            $row = $stmt->fetch(PDO::FETCH_ASSOC);

            if (!is_array($row) || (int) ($row['is_deleted'] ?? 0) === 1) {
                throw new NotFoundException('Quiz question not found');
            }
            if ((int) $row['owner_school_id'] !== $schoolId) {
                throw new ForbiddenException('forbidden_school_access', 'Quiz question belongs to another school');
            }

            $correctOption = $this->resolveCorrectChoiceFromRow($row);
            $isCorrect = $selected === $correctOption;
            $maxPts = max(1, (int) $row['points']);
            $pointsAwarded = $isCorrect ? $maxPts : 0;

            $this->pdo->prepare(
                'UPDATE quiz_database
                 SET used_count = COALESCE(used_count, 0) + 1,
                     correctly_answered_count = COALESCE(correctly_answered_count, 0) + :inc,
                     date_modified = NOW(6)
                 WHERE quiz_database_id = :id'
            )->execute([':inc' => $isCorrect ? 1 : 0, ':id' => $id]);

            $studentId = $session->isStudentLike() ? $this->authService->findOwnStudentId($primeId, $schoolId) : null;
            $quizRefId = $row['quiz_id'] !== null ? (int) $row['quiz_id'] : null;

            $breakdown = [[
                'question_id' => $id,
                'question' => (string) ($row['question'] ?? ''),
                'selected_choice' => $selected,
                'correct_choice' => $correctOption,
                'is_correct' => $isCorrect,
                'points_awarded' => $pointsAwarded,
                'max_points' => $maxPts,
                'explanation' => is_string($row['explanation'] ?? null) ? $row['explanation'] : null,
            ]];

            $this->insertQuizAttemptRow(
                quizId: $quizRefId,
                schoolId: $schoolId,
                studentId: $studentId,
                primeId: $primeId,
                scorePoints: $pointsAwarded,
                maxPoints: $maxPts,
                correctCount: $isCorrect ? 1 : 0,
                totalQuestions: 1,
                durationSeconds: $durationSeconds,
                breakdown: $breakdown
            );

            $leaderboardPoints = null;
            if ($studentId !== null && $pointsAwarded > 0) {
                $leaderboardPoints = $this->awardStudentQuizLeaderboardPoints($studentId, $schoolId, (int) $row['subject_id'], $pointsAwarded);
            }

            return [
                'quiz_database_id' => $id,
                'quiz_id' => $quizRefId,
                'selected_option' => $selected,
                'selected_choice' => $selected,
                'correct_option' => $correctOption,
                'correct_choice' => $correctOption,
                'is_correct' => $isCorrect,
                'points_awarded' => $pointsAwarded,
                'explanation' => is_string($row['explanation'] ?? null) ? $row['explanation'] : null,
                'leaderboard_points' => $leaderboardPoints,
                'breakdown' => $breakdown,
            ];
        }

        // Mode 2: Full Multi-Question Quiz Deck Gameplay Attempt
        $quizRow = $this->fetchQuizOrFail($id, $schoolId);
        if (!is_array($body['answers'])) {
            throw new ValidationException(['answers' => 'answers must be an array']);
        }

        /** @var array<int, string> $submittedMap */
        $submittedMap = [];
        if (array_is_list($body['answers'])) {
            foreach ($body['answers'] as $idx => $ans) {
                if (!is_array($ans)) {
                    throw new ValidationException(["answers.{$idx}" => 'Each answer must be an object']);
                }
                $qid = $this->toPositiveInt($ans['question_id'] ?? ($ans['quiz_database_id'] ?? null));
                $optRaw = $ans['selected_choice'] ?? ($ans['selected_option'] ?? null);
                $opt = is_string($optRaw) ? strtolower(trim($optRaw)) : '';
                if ($qid === null || !in_array($opt, ['a', 'b', 'c', 'd'], true)) {
                    throw new ValidationException(["answers.{$idx}" => 'Requires valid question_id and selected_choice (a..d)']);
                }
                $submittedMap[$qid] = $opt;
            }
        } else {
            foreach ($body['answers'] as $k => $v) {
                $qid = $this->toPositiveInt($k);
                $opt = is_string($v) ? strtolower(trim($v)) : '';
                if ($qid !== null && in_array($opt, ['a', 'b', 'c', 'd'], true)) {
                    $submittedMap[$qid] = $opt;
                }
            }
        }

        $qStmt = $this->pdo->prepare(
            'SELECT quiz_database_id, question, option_a_is_answer, option_b_is_answer, option_c_is_answer, option_d_is_answer,
                    COALESCE(points, 10) AS points, explanation
             FROM quiz_database
             WHERE quiz_id = :qid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY quiz_database_id ASC'
        );
        $qStmt->execute([':qid' => $id]);
        $qRows = $qStmt->fetchAll(PDO::FETCH_ASSOC);
        if ($qRows === []) {
            throw new ValidationException(['quiz_id' => 'Quiz contains no active questions']);
        }

        $scorePoints = 0;
        $maxPoints = 0;
        $correctCount = 0;
        $breakdown = [];

        $this->pdo->beginTransaction();
        try {
            $updQ = $this->pdo->prepare(
                'UPDATE quiz_database
                 SET used_count = COALESCE(used_count, 0) + 1,
                     correctly_answered_count = COALESCE(correctly_answered_count, 0) + :inc,
                     date_modified = NOW(6)
                 WHERE quiz_database_id = :id'
            );

            foreach ($qRows as $qr) {
                $qdbId = (int) $qr['quiz_database_id'];
                $qPts = max(1, (int) $qr['points']);
                $maxPoints += $qPts;
                $correctChoice = $this->resolveCorrectChoiceFromRow($qr);
                $sel = $submittedMap[$qdbId] ?? null;
                $isCor = ($sel !== null && $sel === $correctChoice);
                $awarded = $isCor ? $qPts : 0;
                if ($isCor) {
                    $correctCount++;
                    $scorePoints += $awarded;
                }
                if ($sel !== null) {
                    $updQ->execute([':inc' => $isCor ? 1 : 0, ':id' => $qdbId]);
                }

                $breakdown[] = [
                    'question_id' => $qdbId,
                    'question' => (string) ($qr['question'] ?? ''),
                    'selected_choice' => $sel,
                    'correct_choice' => $correctChoice,
                    'is_correct' => $isCor,
                    'points_awarded' => $awarded,
                    'max_points' => $qPts,
                    'explanation' => is_string($qr['explanation'] ?? null) ? $qr['explanation'] : null,
                ];
            }

            $studentId = $session->isStudentLike() ? $this->authService->findOwnStudentId($primeId, $schoolId) : null;
            $attemptId = $this->insertQuizAttemptRow(
                quizId: $id,
                schoolId: $schoolId,
                studentId: $studentId,
                primeId: $primeId,
                scorePoints: $scorePoints,
                maxPoints: $maxPoints,
                correctCount: $correctCount,
                totalQuestions: count($qRows),
                durationSeconds: $durationSeconds,
                breakdown: $breakdown
            );

            $leaderboardPoints = null;
            if ($studentId !== null && $scorePoints > 0) {
                $leaderboardPoints = $this->awardStudentQuizLeaderboardPoints(
                    $studentId,
                    $schoolId,
                    (int) $quizRow['subject_id'],
                    $scorePoints
                );
            } elseif ($studentId !== null) {
                $leaderboardPoints = $this->getStudentOverallQuizPoints($studentId);
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'attempt_id' => $attemptId,
            'quiz_id' => $id,
            'submitted_role' => $role,
            'score_points' => $scorePoints,
            'max_points' => $maxPoints,
            'correct_count' => $correctCount,
            'total_questions' => count($qRows),
            'percentage' => (int) round(($scorePoints / $maxPoints) * 100),
            'duration_seconds' => $durationSeconds,
            'leaderboard_points' => $leaderboardPoints,
            'breakdown' => $breakdown,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getQuizLeaderboard(
        AuthenticatedSession $session,
        ?int $subjectId,
        ?int $chapterId,
        ?int $schoolDivId
    ): array {
        $schoolId = $session->requireSchoolId();

        if ($chapterId !== null) {
            $sql = 'SELECT ps.student_id, ps.prime_id, ps.school_div_id, COALESCE(sd.div_name, "") AS div_name,
                           TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name,
                           COALESCE(SUM(qa.score_points), 0) AS points,
                           COUNT(qa.attempt_id) AS attempts_count
                    FROM aya_quiz_attempts qa
                    INNER JOIN aya_quizzes aq ON aq.quiz_id = qa.quiz_id
                    INNER JOIN prime_students ps ON ps.student_id = qa.student_id
                    LEFT JOIN school_div sd ON sd.school_div_id = ps.school_div_id
                    WHERE qa.school_id = :sid AND aq.chapter_id = :cid AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)';
            $params = [':sid' => $schoolId, ':cid' => $chapterId];
            if ($schoolDivId !== null) {
                $sql .= ' AND ps.school_div_id = :did';
                $params[':did'] = $schoolDivId;
            }
            $sql .= ' GROUP BY ps.student_id, ps.prime_id, ps.school_div_id, sd.div_name, ps.student_first_name, ps.student_middle_name, ps.student_last_name
                      ORDER BY points DESC, ps.student_id ASC';
        } elseif ($subjectId !== null) {
            $sql = 'SELECT ps.student_id, ps.prime_id, ps.school_div_id, COALESCE(sd.div_name, "") AS div_name,
                           TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name,
                           COALESCE(qsl.points, 0) AS points
                    FROM quiz_subject_leaderboard qsl
                    INNER JOIN prime_students ps ON ps.student_id = qsl.student_id
                    LEFT JOIN school_div sd ON sd.school_div_id = ps.school_div_id
                    WHERE ps.school_id = :sid AND qsl.subject_id = :subid
                      AND (qsl.is_deleted = 0 OR qsl.is_deleted IS NULL)
                      AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)';
            $params = [':sid' => $schoolId, ':subid' => $subjectId];
            if ($schoolDivId !== null) {
                $sql .= ' AND ps.school_div_id = :did';
                $params[':did'] = $schoolDivId;
            }
            $sql .= ' ORDER BY qsl.points DESC, ps.student_id ASC';
        } else {
            $sql = 'SELECT ps.student_id, ps.prime_id, ps.school_div_id, COALESCE(sd.div_name, "") AS div_name,
                           TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name,
                           COALESCE(qol.points, 0) AS points
                    FROM quiz_overall_leaderboard qol
                    INNER JOIN prime_students ps ON ps.student_id = qol.student_id
                    LEFT JOIN school_div sd ON sd.school_div_id = ps.school_div_id
                    WHERE ps.school_id = :sid
                      AND (qol.is_deleted = 0 OR qol.is_deleted IS NULL)
                      AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)';
            $params = [':sid' => $schoolId];
            if ($schoolDivId !== null) {
                $sql .= ' AND ps.school_div_id = :did';
                $params[':did'] = $schoolDivId;
            }
            $sql .= ' ORDER BY qol.points DESC, ps.student_id ASC';
        }

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $entries = [];
        $rank = 1;
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $entries[] = [
                'rank' => $rank++,
                'student_id' => (int) $r['student_id'],
                'prime_id' => $r['prime_id'] !== null ? (int) $r['prime_id'] : null,
                'student_name' => trim((string) ($r['student_name'] ?? '')),
                'school_div_id' => (int) $r['school_div_id'],
                'div_name' => (string) ($r['div_name'] ?? ''),
                'points' => (int) $r['points'],
            ];
        }

        return [
            'school_id' => $schoolId,
            'filters' => [
                'subject_id' => $subjectId,
                'chapter_id' => $chapterId,
                'school_div_id' => $schoolDivId,
            ],
            'leaderboard' => $entries,
        ];
    }

    // =========================================================================
    // S2.2 VIDEO LECTURES + TIMESTAMPED POP-QUIZZES
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function listVideoLectures(
        AuthenticatedSession $session,
        ?int $subjectId,
        ?int $chapterId,
        ?int $teacherId,
        bool $mineOnly
    ): array {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();
        $hideAnswers = $session->isStudentLike();

        if ($mineOnly && $role === 'teacher') {
            $teacherId = $this->authService->findRoleEntityId($primeId, $schoolId, 'teacher') ?? $teacherId;
        }

        $sql = 'SELECT vl.*, COALESCE(s.subject_title, "") AS subject_title,
                       COALESCE(c.chapter_title, "") AS chapter_title,
                       TRIM(CONCAT_WS(" ", pt.teacher_first_name, NULLIF(pt.teacher_middle_name, ""), pt.teacher_last_name)) AS teacher_name
                FROM aya_video_lectures vl
                LEFT JOIN subjects s ON s.subject_id = vl.subject_id
                LEFT JOIN chapters c ON c.chapter_id = vl.chapter_id
                LEFT JOIN prime_teachers pt ON pt.teacher_id = vl.teacher_id
                WHERE vl.school_id = :sid AND vl.is_deleted = 0';
        $params = [':sid' => $schoolId];
        if ($hideAnswers) {
            $sql .= ' AND vl.is_published = 1';
        }
        if ($subjectId !== null) {
            $sql .= ' AND vl.subject_id = :sub';
            $params[':sub'] = $subjectId;
        }
        if ($chapterId !== null) {
            $sql .= ' AND vl.chapter_id = :chap';
            $params[':chap'] = $chapterId;
        }
        if ($teacherId !== null) {
            $sql .= ' AND vl.teacher_id = :tid';
            $params[':tid'] = $teacherId;
        }
        $sql .= ' ORDER BY vl.video_lecture_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $lectures = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $lectures[] = $this->mapVideoLectureRow($r, $primeId, $hideAnswers);
        }

        return [
            'school_id' => $schoolId,
            'video_lectures' => $lectures,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getVideoLecture(AuthenticatedSession $session, int $lectureId): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $row = $this->fetchVideoLectureOrFail($lectureId, $schoolId);

        return [
            'video_lecture' => $this->mapVideoLectureRow($row, $primeId, $session->isStudentLike()),
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createVideoLecture(AuthenticatedSession $session, array $body): array
    {
        $role = $this->requireContentWriter($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorTeacherId = $role === 'teacher' ? $this->authService->findRoleEntityId($primeId, $schoolId, 'teacher') : null;

        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $chapterId = $this->toPositiveInt($body['chapter_id'] ?? null);
        $schoolDivId = $this->toPositiveInt($body['school_div_id'] ?? null);
        $teacherId = $this->toPositiveInt($body['teacher_id'] ?? null) ?? $this->resolveSchoolTeacherId($schoolId, $actorTeacherId);
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : null;
        $youtubeId = is_string($body['youtube_video_id'] ?? null) && trim($body['youtube_video_id']) !== ''
            ? trim($body['youtube_video_id'])
            : null;
        $documentId = $this->toPositiveInt($body['document_id'] ?? null);
        $videoUrl = is_string($body['video_url'] ?? null) && trim($body['video_url']) !== ''
            ? trim($body['video_url'])
            : null;
        $durationSeconds = $this->toPositiveInt($body['duration_seconds'] ?? 300) ?? 300;
        $isPublished = array_key_exists('is_published', $body) ? (bool) $body['is_published'] : true;

        $errors = [];
        if ($subjectId === null) {
            $errors['subject_id'] = 'subject_id must be a positive integer';
        }
        if ($chapterId === null) {
            $errors['chapter_id'] = 'chapter_id must be a positive integer';
        }
        if ($title === '' || strlen($title) > 255) {
            $errors['title'] = 'title must be 1..255 characters';
        }
        if ($youtubeId === null && $documentId === null && $videoUrl === null) {
            $errors['youtube_video_id'] = 'Provide youtube_video_id, document_id, or video_url';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $subjectId */
        /** @var int $chapterId */
        $this->assertSubjectExists($subjectId);
        $this->assertChapterMatchesSchoolAndSubject($chapterId, $schoolId, $subjectId);
        if ($schoolDivId !== null) {
            $this->authService->assertDivisionInSchool($schoolDivId, $schoolId);
        }
        if ($documentId !== null) {
            $this->assertDmsDocumentInSchool($documentId, $schoolId);
        }

        $sourceType = $documentId !== null ? 'dms' : 'youtube';
        if ($videoUrl === null) {
            $videoUrl = $documentId !== null
                ? "/api/v1/dms/documents/{$documentId}/preview"
                : "https://www.youtube-nocookie.com/embed/{$youtubeId}";
        }

        $rawCps = $body['checkpoints'] ?? ($body['pop_quizzes'] ?? null);
        $checkpoints = is_array($rawCps)
            ? $this->validatePopQuizCheckpoints($rawCps, $durationSeconds)
            : [];

        $this->pdo->beginTransaction();
        try {
            $ins = $this->pdo->prepare(
                'INSERT INTO aya_video_lectures
                    (school_id, subject_id, chapter_id, school_div_id, teacher_id, title, description,
                     source_type, youtube_video_id, document_id, video_url, duration_seconds,
                     is_published, is_deleted, created_by_prime_id, created_at, updated_at)
                 VALUES
                    (:sid, :sub, :chap, :div, :tid, :title, :desc, :stype, :yt, :doc, :vurl, :dur, :pub, 0, :pid, NOW(6), NOW(6))'
            );
            $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $ins->bindValue(':sub', $subjectId, PDO::PARAM_INT);
            $ins->bindValue(':chap', $chapterId, PDO::PARAM_INT);
            $ins->bindValue(':div', $schoolDivId, $schoolDivId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':tid', $teacherId, PDO::PARAM_INT);
            $ins->bindValue(':title', $title, PDO::PARAM_STR);
            $ins->bindValue(':desc', $description, $description === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $ins->bindValue(':stype', $sourceType, PDO::PARAM_STR);
            $ins->bindValue(':yt', $youtubeId, $youtubeId === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $ins->bindValue(':doc', $documentId, $documentId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':vurl', $videoUrl, PDO::PARAM_STR);
            $ins->bindValue(':dur', $durationSeconds, PDO::PARAM_INT);
            $ins->bindValue(':pub', $isPublished ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $ins->execute();
            $lectureId = (int) $this->pdo->lastInsertId();

            $this->insertPopQuizCheckpoints($lectureId, $checkpoints);
            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return $this->getVideoLecture($session, $lectureId);
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateVideoLecture(AuthenticatedSession $session, int $lectureId, array $body): array
    {
        $this->requireContentWriter($session);
        $schoolId = $session->requireSchoolId();
        $existing = $this->fetchVideoLectureOrFail($lectureId, $schoolId);

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : (string) $existing['title'];
        if ($title === '' || strlen($title) > 255) {
            throw new ValidationException(['title' => 'title must be 1..255 characters']);
        }
        $description = array_key_exists('description', $body)
            ? (is_string($body['description']) ? trim($body['description']) : null)
            : $existing['description'];
        $durationSeconds = $this->toPositiveInt($body['duration_seconds'] ?? null) ?? (int) $existing['duration_seconds'];
        $youtubeId = array_key_exists('youtube_video_id', $body)
            ? (is_string($body['youtube_video_id']) && trim($body['youtube_video_id']) !== '' ? trim($body['youtube_video_id']) : null)
            : $existing['youtube_video_id'];
        $documentId = array_key_exists('document_id', $body)
            ? $this->toPositiveInt($body['document_id'])
            : ($existing['document_id'] !== null ? (int) $existing['document_id'] : null);
        if ($documentId !== null) {
            $this->assertDmsDocumentInSchool($documentId, $schoolId);
        }
        $sourceType = $documentId !== null ? 'dms' : 'youtube';
        $videoUrl = array_key_exists('video_url', $body) && is_string($body['video_url']) && trim($body['video_url']) !== ''
            ? trim($body['video_url'])
            : ($documentId !== null
                ? "/api/v1/dms/documents/{$documentId}/preview"
                : ($youtubeId !== null ? "https://www.youtube-nocookie.com/embed/{$youtubeId}" : $existing['video_url']));
        $isPublished = array_key_exists('is_published', $body)
            ? ((bool) $body['is_published'] ? 1 : 0)
            : (int) $existing['is_published'];

        $checkpoints = null;
        $rawUpdCps = $body['checkpoints'] ?? ($body['pop_quizzes'] ?? null);
        if (is_array($rawUpdCps)) {
            $checkpoints = $this->validatePopQuizCheckpoints($rawUpdCps, $durationSeconds);
        }

        $this->pdo->beginTransaction();
        try {
            $upd = $this->pdo->prepare(
                'UPDATE aya_video_lectures
                 SET title = :title, description = :desc, source_type = :stype,
                     youtube_video_id = :yt, document_id = :doc, video_url = :vurl,
                     duration_seconds = :dur, is_published = :pub, updated_at = NOW(6)
                 WHERE video_lecture_id = :id AND school_id = :sid'
            );
            $upd->bindValue(':title', $title, PDO::PARAM_STR);
            $upd->bindValue(':desc', $description, $description === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $upd->bindValue(':stype', $sourceType, PDO::PARAM_STR);
            $upd->bindValue(':yt', $youtubeId, $youtubeId === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $upd->bindValue(':doc', $documentId, $documentId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $upd->bindValue(':vurl', $videoUrl, $videoUrl === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $upd->bindValue(':dur', $durationSeconds, PDO::PARAM_INT);
            $upd->bindValue(':pub', $isPublished, PDO::PARAM_INT);
            $upd->bindValue(':id', $lectureId, PDO::PARAM_INT);
            $upd->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $upd->execute();

            if ($checkpoints !== null) {
                $this->pdo->prepare('UPDATE aya_video_pop_quizzes SET is_deleted = 1, updated_at = NOW(6) WHERE video_lecture_id = :lid')
                    ->execute([':lid' => $lectureId]);
                $this->insertPopQuizCheckpoints($lectureId, $checkpoints);
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return $this->getVideoLecture($session, $lectureId);
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteVideoLecture(AuthenticatedSession $session, int $lectureId): array
    {
        $this->requireContentWriter($session);
        $schoolId = $session->requireSchoolId();
        $this->fetchVideoLectureOrFail($lectureId, $schoolId);

        $this->pdo->prepare('UPDATE aya_video_lectures SET is_deleted = 1, updated_at = NOW(6) WHERE video_lecture_id = :id AND school_id = :sid')
            ->execute([':id' => $lectureId, ':sid' => $schoolId]);

        return ['deleted' => true, 'video_lecture_id' => $lectureId];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function attemptPopQuiz(AuthenticatedSession $session, int $lectureId, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $this->fetchVideoLectureOrFail($lectureId, $schoolId);

        $popQuizId = $this->toPositiveInt($body['pop_quiz_id'] ?? null);
        $rawOpt = $body['selected_option'] ?? ($body['selected_choice'] ?? null);
        $selected = is_string($rawOpt) ? strtolower(trim($rawOpt)) : '';

        $errors = [];
        if ($popQuizId === null) {
            $errors['pop_quiz_id'] = 'pop_quiz_id must be a positive integer';
        }
        if (!in_array($selected, ['a', 'b', 'c', 'd'], true)) {
            $errors['selected_option'] = 'selected_option must be a, b, c, or d';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $popQuizId */
        $pqStmt = $this->pdo->prepare(
            'SELECT pop_quiz_id, video_lecture_id, checkpoint_seconds, question, correct_option, explanation, points
             FROM aya_video_pop_quizzes
             WHERE pop_quiz_id = :pqid AND video_lecture_id = :lid AND is_deleted = 0
             LIMIT 1'
        );
        $pqStmt->execute([':pqid' => $popQuizId, ':lid' => $lectureId]);
        $pq = $pqStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($pq)) {
            throw new NotFoundException('Pop-quiz checkpoint not found for this video lecture');
        }

        $correctOpt = strtolower((string) $pq['correct_option']);
        $isCorrect = $selected === $correctOpt;
        $pointsAwarded = $isCorrect ? (int) $pq['points'] : 0;
        $studentId = $session->isStudentLike() ? $this->authService->findOwnStudentId($primeId, $schoolId) : null;

        $ins = $this->pdo->prepare(
            'INSERT INTO aya_video_pop_quiz_attempts
                (video_lecture_id, pop_quiz_id, school_id, student_id, user_prime_id,
                 selected_option, is_correct, points_awarded, created_at, updated_at)
             VALUES
                (:lid, :pqid, :sid, :stuid, :pid, :sel, :cor, :pts, NOW(6), NOW(6))
             ON DUPLICATE KEY UPDATE
                selected_option = VALUES(selected_option),
                is_correct = VALUES(is_correct),
                points_awarded = GREATEST(points_awarded, VALUES(points_awarded)),
                updated_at = NOW(6)'
        );
        $ins->bindValue(':lid', $lectureId, PDO::PARAM_INT);
        $ins->bindValue(':pqid', $popQuizId, PDO::PARAM_INT);
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':stuid', $studentId, $studentId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':sel', $selected, PDO::PARAM_STR);
        $ins->bindValue(':cor', $isCorrect ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':pts', $pointsAwarded, PDO::PARAM_INT);
        $ins->execute();

        $totStmt = $this->pdo->prepare(
            'SELECT COALESCE(SUM(points_awarded), 0)
             FROM aya_video_pop_quiz_attempts
             WHERE video_lecture_id = :lid AND user_prime_id = :pid'
        );
        $totStmt->execute([':lid' => $lectureId, ':pid' => $primeId]);
        $lecturePoints = (int) $totStmt->fetchColumn();

        return [
            'video_lecture_id' => $lectureId,
            'pop_quiz_id' => $popQuizId,
            'checkpoint_seconds' => (int) $pq['checkpoint_seconds'],
            'selected_option' => $selected,
            'correct_option' => $correctOpt,
            'is_correct' => $isCorrect,
            'points_awarded' => $pointsAwarded,
            'explanation' => is_string($pq['explanation'] ?? null) ? $pq['explanation'] : null,
            'lecture_points_earned' => $lecturePoints,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getVideoLectureLeaderboard(
        AuthenticatedSession $session,
        ?int $lectureId,
        ?int $subjectId
    ): array {
        $schoolId = $session->requireSchoolId();

        $sql = 'SELECT a.user_prime_id, a.student_id,
                       TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS full_name,
                       COALESCE(SUM(a.points_awarded), 0) AS points,
                       COUNT(a.attempt_id) AS checkpoints_answered,
                       COALESCE(SUM(a.is_correct), 0) AS correct_count
                FROM aya_video_pop_quiz_attempts a
                INNER JOIN aya_video_lectures vl ON vl.video_lecture_id = a.video_lecture_id
                INNER JOIN prime_users pu ON pu.user_prime_id = a.user_prime_id
                WHERE a.school_id = :sid AND vl.is_deleted = 0';
        $params = [':sid' => $schoolId];
        if ($lectureId !== null) {
            $sql .= ' AND a.video_lecture_id = :lid';
            $params[':lid'] = $lectureId;
        }
        if ($subjectId !== null) {
            $sql .= ' AND vl.subject_id = :sub';
            $params[':sub'] = $subjectId;
        }
        $sql .= ' GROUP BY a.user_prime_id, a.student_id, pu.first_name, pu.middle_name, pu.last_name
                  ORDER BY points DESC, correct_count DESC, a.user_prime_id ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $leaderboard = [];
        $rank = 1;
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $leaderboard[] = [
                'rank' => $rank++,
                'prime_id' => (int) $r['user_prime_id'],
                'student_id' => $r['student_id'] !== null ? (int) $r['student_id'] : null,
                'student_name' => trim((string) ($r['full_name'] ?? '')),
                'points' => (int) $r['points'],
                'checkpoints_answered' => (int) $r['checkpoints_answered'],
                'correct_count' => (int) $r['correct_count'],
            ];
        }

        return [
            'school_id' => $schoolId,
            'filters' => [
                'video_lecture_id' => $lectureId,
                'subject_id' => $subjectId,
            ],
            'leaderboard' => $leaderboard,
        ];
    }

    // =========================================================================
    // S2.3 3D FLIP-CARD FLASHCARDS CRUD & FAVORITES
    // =========================================================================

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createFlashcard(AuthenticatedSession $session, array $body): array
    {
        $role = $this->requireContentWriter($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $chapterId = $this->toPositiveInt($body['chapter_id'] ?? null);
        $frontText = is_string($body['front_text'] ?? ($body['question_text'] ?? null))
            ? trim((string) ($body['front_text'] ?? $body['question_text']))
            : '';
        $backText = is_string($body['back_text'] ?? ($body['answer_text'] ?? null))
            ? trim((string) ($body['back_text'] ?? $body['answer_text']))
            : '';
        $hint = is_string($body['hint'] ?? null) && trim($body['hint']) !== '' ? trim($body['hint']) : null;

        $errors = [];
        if ($subjectId === null) {
            $errors['subject_id'] = 'subject_id must be a positive integer';
        }
        if ($chapterId === null) {
            $errors['chapter_id'] = 'chapter_id must be a positive integer';
        }
        if ($frontText === '') {
            $errors['front_text'] = 'front_text is required';
        }
        if ($backText === '') {
            $errors['back_text'] = 'back_text is required';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $subjectId */
        /** @var int $chapterId */
        $this->assertSubjectExists($subjectId);
        $this->assertChapterMatchesSchoolAndSubject($chapterId, $schoolId, $subjectId);

        $ins = $this->pdo->prepare(
            'INSERT INTO review
                (school_id, chapter_id, subject_id, question_text, question_has_text,
                 answer_text, answer_has_text, hint, is_deleted, fav_count,
                 created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                 date_created, date_modified)
             VALUES
                (:sid, :chap, :sub, :front, 1, :back, 1, :hint, 0, 0, :pid, :aid, :role, NOW(6), NOW(6))'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':chap', $chapterId, PDO::PARAM_INT);
        $ins->bindValue(':sub', $subjectId, PDO::PARAM_INT);
        $ins->bindValue(':front', $frontText, PDO::PARAM_STR);
        $ins->bindValue(':back', $backText, PDO::PARAM_STR);
        $ins->bindValue(':hint', $hint, $hint === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':role', $role, PDO::PARAM_STR);
        $ins->execute();
        $reviewId = (int) $this->pdo->lastInsertId();

        return ['flashcard' => $this->fetchFlashcardSummary($reviewId, $schoolId, $primeId)];
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteFlashcard(AuthenticatedSession $session, int $reviewId): array
    {
        $this->requireContentWriter($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $this->fetchFlashcardSummary($reviewId, $schoolId, $primeId);

        $this->pdo->prepare('UPDATE review SET is_deleted = 1, date_modified = NOW(6) WHERE review_id = :id')
            ->execute([':id' => $reviewId]);

        return ['deleted' => true, 'review_id' => $reviewId];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function toggleFlashcardFavorite(AuthenticatedSession $session, int $reviewId, array $body = []): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $card = $this->fetchFlashcardSummary($reviewId, $schoolId, $primeId);

        $chk = $this->pdo->prepare(
            'SELECT review_favorite_id, COALESCE(is_deleted, 0) AS is_deleted
             FROM review_favorites
             WHERE review_id = :rid AND user_prime_id = :pid
             ORDER BY review_favorite_id DESC LIMIT 1'
        );
        $chk->execute([':rid' => $reviewId, ':pid' => $primeId]);
        $existing = $chk->fetch(PDO::FETCH_ASSOC);

        $currentlyFav = is_array($existing) && (int) $existing['is_deleted'] === 0;
        $desiredFav = array_key_exists('is_favorite', $body) && is_bool($body['is_favorite'])
            ? $body['is_favorite']
            : !$currentlyFav;

        if (is_array($existing)) {
            $this->pdo->prepare(
                'UPDATE review_favorites SET is_deleted = :del, date_modified = NOW(6) WHERE review_favorite_id = :fid'
            )->execute([
                ':del' => $desiredFav ? 0 : 1,
                ':fid' => (int) $existing['review_favorite_id'],
            ]);
        } elseif ($desiredFav) {
            $ins = $this->pdo->prepare(
                'INSERT INTO review_favorites
                    (review_id, chapter_id, subject_id, is_deleted, user_prime_id, user_account_id, user_sub_account_type, date_created, date_modified)
                 VALUES
                    (:rid, :chap, :sub, 0, :pid, :aid, :role, NOW(6), NOW(6))'
            );
            $ins->bindValue(':rid', $reviewId, PDO::PARAM_INT);
            $ins->bindValue(':chap', (int) $card['chapter_id'], PDO::PARAM_INT);
            $ins->bindValue(':sub', (int) $card['subject_id'], PDO::PARAM_INT);
            $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $ins->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':role', $role, PDO::PARAM_STR);
            $ins->execute();
        }

        $cntStmt = $this->pdo->prepare(
            'SELECT COUNT(*) FROM review_favorites WHERE review_id = :rid AND (is_deleted = 0 OR is_deleted IS NULL)'
        );
        $cntStmt->execute([':rid' => $reviewId]);
        $favCount = (int) $cntStmt->fetchColumn();

        $this->pdo->prepare('UPDATE review SET fav_count = :cnt, date_modified = NOW(6) WHERE review_id = :rid')
            ->execute([':cnt' => $favCount, ':rid' => $reviewId]);

        return [
            'review_id' => $reviewId,
            'is_favorite' => $desiredFav,
            'fav_count' => $favCount,
        ];
    }

    // =========================================================================
    // S2.4 PLAYABLE CONVERSATION GAMES
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function getConversationGame(AuthenticatedSession $session, int $gameId): array
    {
        $schoolId = $session->requireSchoolId();
        $game = $this->fetchConversationGameOrFail($gameId, $schoolId);
        $players = $this->loadConversationPlayers($gameId);

        // Ensure an active pending word turn exists if game is open and has >= 1 player & >= 1 question
        $activeTurn = $this->loadPendingConversationTurn($gameId);
        if ($activeTurn === null && (int) $game['is_closed'] === 0 && $players !== []) {
            $this->spawnNextConversationTurn($gameId, $schoolId, $players);
            $activeTurn = $this->loadPendingConversationTurn($gameId);
        }

        $histStmt = $this->pdo->prepare(
            'SELECT cw.conversation_word_id, cw.conversation_question_id, cw.conversation_player_id,
                    cw.response_text, cw.points_awarded, cw.played_at,
                    cq.type, cq.word, cq.hint,
                    cp.user_prime_id,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS player_name
             FROM conversation_words cw
             INNER JOIN conversation_players cp ON cp.conversation_player_id = cw.conversation_player_id
             INNER JOIN conversation_questions cq ON cq.conversation_question_id = cw.conversation_question_id
             INNER JOIN prime_users pu ON pu.user_prime_id = cp.user_prime_id
             WHERE cp.conversation_game_id = :gid AND cw.is_answered = 1
             ORDER BY cw.conversation_word_id DESC LIMIT 25'
        );
        $histStmt->execute([':gid' => $gameId]);
        $history = [];
        foreach ($histStmt->fetchAll(PDO::FETCH_ASSOC) as $h) {
            $history[] = [
                'conversation_word_id' => (int) $h['conversation_word_id'],
                'conversation_question_id' => (int) $h['conversation_question_id'],
                'type' => (string) $h['type'],
                'word' => (string) $h['word'],
                'hint' => is_string($h['hint'] ?? null) ? $h['hint'] : null,
                'player_id' => (int) $h['conversation_player_id'],
                'player_prime_id' => (int) $h['user_prime_id'],
                'player_name' => trim((string) ($h['player_name'] ?? '')),
                'response_text' => is_string($h['response_text'] ?? null) ? $h['response_text'] : '',
                'points_awarded' => (int) $h['points_awarded'],
                'played_at' => $this->formatIsoUtc(is_string($h['played_at'] ?? null) ? $h['played_at'] : null),
            ];
        }

        return [
            'game' => [
                'conversation_game_id' => (int) $game['conversation_game_id'],
                'school_id' => (int) $game['school_id'],
                'title' => (string) $game['title'],
                'is_closed' => (int) $game['is_closed'] === 1,
                'created_at' => $this->formatIsoUtc(is_string($game['date_created'] ?? null) ? $game['date_created'] : null),
                'players' => $players,
                'active_turn' => $activeTurn,
                'turn_history' => $history,
            ],
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createConversationQuestion(AuthenticatedSession $session, array $body): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();

        $type = is_string($body['type'] ?? null) && trim($body['type']) !== '' ? trim($body['type']) : 'Vocabulary';
        $word = is_string($body['word'] ?? null) ? trim($body['word']) : '';
        $hint = is_string($body['hint'] ?? null) && trim($body['hint']) !== '' ? trim($body['hint']) : null;
        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $chapterId = $this->toPositiveInt($body['chapter_id'] ?? null);

        if ($word === '' || strlen($word) > 255) {
            throw new ValidationException(['word' => 'word must be 1..255 characters']);
        }
        if ($subjectId !== null) {
            $this->assertSubjectExists($subjectId);
        }
        if ($chapterId !== null && $subjectId !== null) {
            $this->assertChapterMatchesSchoolAndSubject($chapterId, $schoolId, $subjectId);
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO conversation_questions
                (school_id, subject_id, chapter_id, type, word, hint, has_image, image_link, is_deleted, used_count, date_created, date_modified)
             VALUES
                (:sid, :sub, :chap, :type, :word, :hint, 0, NULL, 0, 0, NOW(6), NOW(6))'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':sub', $subjectId, $subjectId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':chap', $chapterId, $chapterId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':type', substr($type, 0, 100), PDO::PARAM_STR);
        $ins->bindValue(':word', $word, PDO::PARAM_STR);
        $ins->bindValue(':hint', $hint, $hint === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->execute();
        $qid = (int) $this->pdo->lastInsertId();

        return [
            'question' => [
                'conversation_question_id' => $qid,
                'school_id' => $schoolId,
                'subject_id' => $subjectId,
                'chapter_id' => $chapterId,
                'type' => $type,
                'word' => $word,
                'hint' => $hint,
                'used_count' => 0,
            ],
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function playConversationTurn(AuthenticatedSession $session, int $gameId, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $game = $this->fetchConversationGameOrFail($gameId, $schoolId);
        if ((int) $game['is_closed'] === 1) {
            throw new ValidationException(['game_id' => 'Conversation game is already closed']);
        }

        $responseText = is_string($body['response_text'] ?? ($body['answer'] ?? null))
            ? trim((string) ($body['response_text'] ?? $body['answer']))
            : '';
        if ($responseText === '' || strlen($responseText) > 500) {
            throw new ValidationException(['response_text' => 'response_text must be 1..500 characters']);
        }

        $this->pdo->beginTransaction();
        try {
            // Auto-enroll player in game if not already present
            $pStmt = $this->pdo->prepare(
                'SELECT conversation_player_id FROM conversation_players
                 WHERE conversation_game_id = :gid AND user_prime_id = :pid AND is_deleted = 0
                 LIMIT 1'
            );
            $pStmt->execute([':gid' => $gameId, ':pid' => $primeId]);
            $myPlayerId = $pStmt->fetchColumn();
            if ($myPlayerId === false) {
                $insP = $this->pdo->prepare(
                    'INSERT INTO conversation_players
                        (conversation_game_id, user_prime_id, user_account_id, user_sub_account_type, points, is_creator, is_deleted, date_created)
                     VALUES (:gid, :pid, :aid, :role, 0, 0, 0, NOW(6))'
                );
                $insP->bindValue(':gid', $gameId, PDO::PARAM_INT);
                $insP->bindValue(':pid', $primeId, PDO::PARAM_INT);
                $insP->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $insP->bindValue(':role', $role, PDO::PARAM_STR);
                $insP->execute();
                $myPlayerId = (int) $this->pdo->lastInsertId();
            } else {
                $myPlayerId = (int) $myPlayerId;
            }

            $players = $this->loadConversationPlayers($gameId);
            $activeTurn = $this->loadPendingConversationTurn($gameId);
            if ($activeTurn === null) {
                $this->spawnNextConversationTurn($gameId, $schoolId, $players, $myPlayerId);
                $activeTurn = $this->loadPendingConversationTurn($gameId);
            }
            if ($activeTurn === null) {
                throw new ValidationException(['word_bank' => 'No conversation word prompts exist in word bank']);
            }

            $wordId = (int) $activeTurn['conversation_word_id'];
            $questionId = (int) $activeTurn['conversation_question_id'];
            $targetWord = (string) $activeTurn['word'];
            $usedTargetWord = stripos($responseText, $targetWord) !== false;
            $pointsAwarded = $usedTargetWord ? 15 : 10;

            $this->pdo->prepare(
                'UPDATE conversation_words
                 SET conversation_player_id = :pid, is_answered = 1, is_pending = 0,
                     response_text = :resp, points_awarded = :pts, played_at = NOW(6)
                 WHERE conversation_word_id = :wid'
            )->execute([
                ':pid' => $myPlayerId,
                ':resp' => $responseText,
                ':pts' => $pointsAwarded,
                ':wid' => $wordId,
            ]);

            $this->pdo->prepare(
                'UPDATE conversation_players SET points = COALESCE(points, 0) + :pts WHERE conversation_player_id = :pid'
            )->execute([':pts' => $pointsAwarded, ':pid' => $myPlayerId]);

            $this->pdo->prepare(
                'UPDATE conversation_questions SET used_count = COALESCE(used_count, 0) + 1, date_modified = NOW(6)
                 WHERE conversation_question_id = :qid'
            )->execute([':qid' => $questionId]);

            // Advance turn to opponent (or next prompt)
            $refreshedPlayers = $this->loadConversationPlayers($gameId);
            $nextPlayerId = $myPlayerId;
            foreach ($refreshedPlayers as $pl) {
                if ((int) $pl['conversation_player_id'] !== $myPlayerId) {
                    $nextPlayerId = (int) $pl['conversation_player_id'];
                    break;
                }
            }
            $this->spawnNextConversationTurn($gameId, $schoolId, $refreshedPlayers, $nextPlayerId, $questionId);

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        $state = $this->getConversationGame($session, $gameId);
        return [
            'turn_result' => [
                'conversation_word_id' => $wordId,
                'word' => $targetWord,
                'response_text' => $responseText,
                'used_target_word' => $usedTargetWord,
                'points_awarded' => $pointsAwarded,
            ],
            'game' => $state['game'],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getConversationLeaderboard(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();

        $stmt = $this->pdo->prepare(
            'SELECT cp.user_prime_id, COALESCE(MAX(cp.user_sub_account_type), "") AS role,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS full_name,
                    COALESCE(SUM(cp.points), 0) AS total_points,
                    COUNT(DISTINCT cp.conversation_game_id) AS games_played
             FROM conversation_players cp
             INNER JOIN conversation_games cg ON cg.conversation_game_id = cp.conversation_game_id
             INNER JOIN prime_users pu ON pu.user_prime_id = cp.user_prime_id
             WHERE cg.school_id = :sid AND cg.is_deleted = 0 AND cp.is_deleted = 0
             GROUP BY cp.user_prime_id, pu.first_name, pu.middle_name, pu.last_name
             ORDER BY total_points DESC, cp.user_prime_id ASC'
        );
        $stmt->execute([':sid' => $schoolId]);

        $leaderboard = [];
        $rank = 1;
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $leaderboard[] = [
                'rank' => $rank++,
                'prime_id' => (int) $r['user_prime_id'],
                'full_name' => trim((string) ($r['full_name'] ?? '')),
                'role' => (string) $r['role'],
                'total_points' => (int) $r['total_points'],
                'games_played' => (int) $r['games_played'],
            ];
        }

        return [
            'school_id' => $schoolId,
            'leaderboard' => $leaderboard,
        ];
    }

    // =========================================================================
    // S2.5 4-TAB DIGITAL LIBRARY CONTENT CMS
    // =========================================================================

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createLibraryItem(AuthenticatedSession $session, array $body): array
    {
        $role = $this->requireContentWriter($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $type = is_string($body['type'] ?? null) ? strtolower(trim($body['type'])) : '';
        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) && trim($body['description']) !== ''
            ? trim($body['description'])
            : $title;
        $author = is_string($body['author'] ?? null) && trim($body['author']) !== '' ? trim($body['author']) : 'Aya Faculty';
        $url = is_string($body['url'] ?? null) && trim($body['url']) !== '' ? trim($body['url']) : null;
        $documentId = $this->toPositiveInt($body['document_id'] ?? null);
        $meta = is_string($body['meta'] ?? ($body['publisher'] ?? null)) && trim((string) ($body['meta'] ?? $body['publisher'])) !== ''
            ? trim((string) ($body['meta'] ?? $body['publisher']))
            : null;
        $kidFriendly = array_key_exists('kid_friendly', $body) ? ((bool) $body['kid_friendly'] ? 1 : 0) : 0;
        $isPublic = array_key_exists('is_public', $body) ? ((bool) $body['is_public'] ? 1 : 0) : 0;
        if ($isPublic === 1 && $role !== 'main_admin') {
            throw new ForbiddenException('forbidden_privilege_escalation', 'Only platform administrators can publish content globally across all schools');
        }
        $this->assertSafeContentUrl($url);

        $errors = [];
        if (!in_array($type, self::LIBRARY_TYPES, true)) {
            $errors['type'] = 'type must be book, video, app, or game';
        }
        if ($title === '' || strlen($title) > 255) {
            $errors['title'] = 'title must be 1..255 characters';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        if ($subjectId === null) {
            $subDefault = $this->pdo->prepare(
                'SELECT s.subject_id
                 FROM subjects s
                 LEFT JOIN prime_users pu ON pu.user_prime_id = s.created_by_user_prime_id
                 WHERE (s.is_deleted = 0 OR s.is_deleted IS NULL)
                 ORDER BY (pu.school_id = :sid) DESC, s.subject_id ASC
                 LIMIT 1'
            );
            $subDefault->execute([':sid' => $schoolId]);
            $foundSub = $subDefault->fetchColumn();
            if ($foundSub === false) {
                throw new ValidationException(['subject_id' => 'subject_id is required when no subjects exist']);
            }
            $subjectId = (int) $foundSub;
        } else {
            $this->assertSubjectExists($subjectId);
        }
        if ($documentId !== null) {
            $this->assertDmsDocumentInSchool($documentId, $schoolId);
            if ($url === null) {
                $url = "/api/v1/dms/documents/{$documentId}/preview";
            }
        }

        [$table, , $urlCol, $metaCol] = $this->libraryTableConfig($type);
        $ins = $this->pdo->prepare(
            "INSERT INTO `{$table}`
                (subject_id, school_id, title, description, author, `{$urlCol}`, document_id, `{$metaCol}`,
                 is_public, kid_friendly, click_count, is_deleted,
                 created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                 date_created, date_modified)
             VALUES
                (:sub, :sid, :title, :desc, :author, :url, :doc, :meta, :pub, :kf, 0, 0, :pid, :aid, :role, NOW(6), NOW(6))"
        );
        $ins->bindValue(':sub', $subjectId, PDO::PARAM_INT);
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':title', $title, PDO::PARAM_STR);
        $ins->bindValue(':desc', $description, PDO::PARAM_STR);
        $ins->bindValue(':author', $author, PDO::PARAM_STR);
        $ins->bindValue(':url', $url, $url === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':doc', $documentId, $documentId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':meta', $meta !== null ? substr($meta, 0, 45) : null, $meta === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':pub', $isPublic, PDO::PARAM_INT);
        $ins->bindValue(':kf', $kidFriendly, PDO::PARAM_INT);
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':role', $role, PDO::PARAM_STR);
        $ins->execute();
        $itemId = (int) $this->pdo->lastInsertId();

        return ['item' => $this->fetchLibraryItemOrFail($type, $itemId, $schoolId)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateLibraryItem(AuthenticatedSession $session, int $itemId, array $body, ?string $queryType): array
    {
        $this->requireContentWriter($session);
        $schoolId = $session->requireSchoolId();

        $type = is_string($body['type'] ?? $queryType) ? strtolower(trim((string) ($body['type'] ?? $queryType))) : 'book';
        if (!in_array($type, self::LIBRARY_TYPES, true)) {
            throw new ValidationException(['type' => 'type must be book, video, app, or game']);
        }

        $existing = $this->fetchLibraryItemOrFail($type, $itemId, $schoolId);
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : (string) $existing['title'];
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : (string) $existing['description'];
        $author = is_string($body['author'] ?? null) ? trim($body['author']) : (string) $existing['author'];
        $url = array_key_exists('url', $body)
            ? (is_string($body['url']) && trim($body['url']) !== '' ? trim($body['url']) : null)
            : $existing['url'];
        $kidFriendly = array_key_exists('kid_friendly', $body)
            ? ((bool) $body['kid_friendly'] ? 1 : 0)
            : ($existing['kid_friendly'] ? 1 : 0);
        $this->assertSafeContentUrl($url);

        if ($title === '' || strlen($title) > 255) {
            throw new ValidationException(['title' => 'title must be 1..255 characters']);
        }

        [$table, $pkCol, $urlCol] = $this->libraryTableConfig($type);
        $upd = $this->pdo->prepare(
            "UPDATE `{$table}`
             SET title = :title, description = :desc, author = :author, `{$urlCol}` = :url,
                 kid_friendly = :kf, date_modified = NOW(6)
             WHERE `{$pkCol}` = :id AND school_id = :sid"
        );
        $upd->bindValue(':title', $title, PDO::PARAM_STR);
        $upd->bindValue(':desc', $description, PDO::PARAM_STR);
        $upd->bindValue(':author', $author, PDO::PARAM_STR);
        $upd->bindValue(':url', $url, $url === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $upd->bindValue(':kf', $kidFriendly, PDO::PARAM_INT);
        $upd->bindValue(':id', $itemId, PDO::PARAM_INT);
        $upd->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $upd->execute();

        return ['item' => $this->fetchLibraryItemOrFail($type, $itemId, $schoolId)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function deleteLibraryItem(AuthenticatedSession $session, int $itemId, ?string $queryType, array $body = []): array
    {
        $this->requireContentWriter($session);
        $schoolId = $session->requireSchoolId();

        $type = is_string($queryType ?? ($body['type'] ?? null))
            ? strtolower(trim((string) ($queryType ?? $body['type'])))
            : 'book';
        if (!in_array($type, self::LIBRARY_TYPES, true)) {
            throw new ValidationException(['type' => 'type must be book, video, app, or game']);
        }

        $this->fetchLibraryItemOrFail($type, $itemId, $schoolId);
        [$table, $pkCol] = $this->libraryTableConfig($type);
        $this->pdo->prepare("UPDATE `{$table}` SET is_deleted = 1, date_modified = NOW(6) WHERE `{$pkCol}` = :id AND school_id = :sid")
            ->execute([':id' => $itemId, ':sid' => $schoolId]);

        return ['deleted' => true, 'type' => $type, 'item_id' => $itemId];
    }

    // =========================================================================
    // S2.6 LIVEKIT CLASSROOMS, SESSION CHAT & MULTI-PAGE LESSON PLANNER
    // =========================================================================

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateSession(AuthenticatedSession $session, int $sessionId, array $body): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $row = $this->fetchSessionOrFail($sessionId, $schoolId);

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : (string) $row['title'];
        if ($title === '' || strlen($title) > 255) {
            throw new ValidationException(['title' => 'title must be 1..255 characters']);
        }
        $description = array_key_exists('description', $body)
            ? (is_string($body['description']) ? trim($body['description']) : '')
            : (string) ($row['description'] ?? '');
        $provider = is_string($body['meeting_provider'] ?? null)
            ? strtolower(trim($body['meeting_provider']))
            : (string) ($row['meeting_provider'] ?? 'livekit');
        if (!in_array($provider, self::MEETING_PROVIDERS, true)) {
            throw new ValidationException(['meeting_provider' => 'meeting_provider must be livekit, external_meet, external_zoom, or external_jitsi']);
        }
        $extUrl = array_key_exists('external_meeting_url', $body)
            ? (is_string($body['external_meeting_url']) && trim($body['external_meeting_url']) !== '' ? trim($body['external_meeting_url']) : null)
            : $row['external_meeting_url'];
        $roomName = array_key_exists('livekit_room_name', $body) && is_string($body['livekit_room_name']) && trim($body['livekit_room_name']) !== ''
            ? trim($body['livekit_room_name'])
            : ($row['livekit_room_name'] ?: "aya-s{$schoolId}-ses{$sessionId}");
        $isLive = array_key_exists('is_live', $body) ? ((bool) $body['is_live'] ? 1 : 0) : (int) ($row['is_live'] ?? 0);
        $chatActive = array_key_exists('chat_active', $body)
            ? ((bool) $body['chat_active'] ? 1 : 0)
            : (int) ($row['activate_session_chat'] ?? 0);
        $isClosed = array_key_exists('is_closed', $body) ? ((bool) $body['is_closed'] ? 1 : 0) : (int) ($row['is_closed'] ?? 0);

        $upd = $this->pdo->prepare(
            'UPDATE session
             SET title = :title, description = :desc, meeting_provider = :prov,
                 external_meeting_url = :eurl, livekit_room_name = :room,
                 is_live = :live, activate_session_chat = :chat, is_closed = :closed,
                 date_modified = NOW(6)
             WHERE session_id = :id AND school_id = :sid'
        );
        $upd->bindValue(':title', $title, PDO::PARAM_STR);
        $upd->bindValue(':desc', $description, PDO::PARAM_STR);
        $upd->bindValue(':prov', $provider, PDO::PARAM_STR);
        $upd->bindValue(':eurl', $extUrl, $extUrl === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $upd->bindValue(':room', $roomName, PDO::PARAM_STR);
        $upd->bindValue(':live', $isLive, PDO::PARAM_INT);
        $upd->bindValue(':chat', $chatActive, PDO::PARAM_INT);
        $upd->bindValue(':closed', $isClosed, PDO::PARAM_INT);
        $upd->bindValue(':id', $sessionId, PDO::PARAM_INT);
        $upd->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $upd->execute();

        return ['session' => $this->mapSessionRow($this->fetchSessionOrFail($sessionId, $schoolId))];
    }

    /**
     * Mints a standards-compliant HS256 LiveKit Access Token JWT for embedded classroom video.
     *
     * @return array<string, mixed>
     */
    public function mintLivekitToken(AuthenticatedSession $session, int $sessionId): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $row = $this->fetchSessionOrFail($sessionId, $schoolId);
        $this->assertCanAccessSessionDivision($session, (int) $row['school_div_id']);

        $meetingProvider = (string) ($row['meeting_provider'] ?? 'livekit');
        $externalUrl = is_string($row['external_meeting_url'] ?? null) && $row['external_meeting_url'] !== ''
            ? $row['external_meeting_url']
            : null;
        $roomName = is_string($row['livekit_room_name'] ?? null) && trim($row['livekit_room_name']) !== ''
            ? trim($row['livekit_room_name'])
            : "aya-s{$schoolId}-div{$row['school_div_id']}-ses{$sessionId}";

        $livekitUrl = $this->config->livekitUrl;
        $apiKey = $this->config->livekitApiKey;
        $apiSecret = $this->config->livekitApiSecret;
        $sandboxMode = false;

        if ($livekitUrl === '' || $apiKey === '' || $apiSecret === '') {
            if ($this->config->env === 'production') {
                throw new ServiceUnavailableException(
                    'livekit_not_configured',
                    'LiveKit room server credentials are not configured; launch external_meeting_url fallback',
                    [
                        'session_id' => $sessionId,
                        'meeting_provider' => $meetingProvider,
                        'external_meeting_url' => $externalUrl,
                    ]
                );
            }
            $sandboxMode = true;
            $livekitUrl = 'wss://sandbox.livekit.aya.example.test';
            $apiKey = 'devkey_aya_sandbox';
            $apiSecret = 'devsecret_aya_sandbox_hs256_signing_key_32b';
        }

        $isRoomAdmin = in_array($role, ['teacher', 'principal', 'school_admin', 'main_admin'], true);
        $participantName = is_string($session->name) && trim($session->name) !== ''
            ? trim($session->name)
            : "User #{$primeId}";
        $identity = "prime_{$primeId}";

        $now = time();
        $exp = $now + 7200;

        $claims = [
            'iss' => $apiKey,
            'sub' => $identity,
            'name' => $participantName,
            'nbf' => $now,
            'iat' => $now,
            'exp' => $exp,
            'jti' => "{$identity}_ses_{$sessionId}_" . bin2hex(random_bytes(6)),
            'metadata' => json_encode([
                'school_id' => $schoolId,
                'session_id' => $sessionId,
                'role' => $role,
            ], JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR),
            'video' => [
                'roomJoin' => true,
                'room' => $roomName,
                'canPublish' => true,
                'canSubscribe' => true,
                'canPublishData' => true,
                'roomAdmin' => $isRoomAdmin,
            ],
        ];

        $jwt = self::encodeHs256Jwt($claims, $apiSecret);

        return [
            'session_id' => $sessionId,
            'room_name' => $roomName,
            'livekit_url' => $livekitUrl,
            'token' => $jwt,
            'expires_at' => (new DateTimeImmutable("@{$exp}", new DateTimeZone('UTC')))->format(DateTimeImmutable::ATOM),
            'sandbox_mode' => $sandboxMode,
            'meeting_provider' => $meetingProvider,
            'external_meeting_url' => $externalUrl,
            'participant_identity' => $identity,
            'participant_name' => $participantName,
            'grants' => $claims['video'],
            'participant' => [
                'identity' => $identity,
                'name' => $participantName,
                'role' => $role,
                'room_admin' => $isRoomAdmin,
            ],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listSessionMessages(AuthenticatedSession $session, int $sessionId, ?int $afterId): array
    {
        $schoolId = $session->requireSchoolId();
        $row = $this->fetchSessionOrFail($sessionId, $schoolId);
        $this->assertCanAccessSessionDivision($session, (int) $row['school_div_id']);

        $sql = 'SELECT scm.session_chat_message_id, scm.message, scm.message_type, scm.date_created,
                       scu.user_prime_id, scu.user_sub_account_type,
                       TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS sender_name
                FROM session_chat_messages scm
                INNER JOIN session_chat_users scu ON scu.session_chat_user_id = scm.session_chat_user_id
                INNER JOIN prime_users pu ON pu.user_prime_id = scu.user_prime_id
                WHERE scu.session_id = :sid AND scu.school_id = :school_id';
        $params = [':sid' => $sessionId, ':school_id' => $schoolId];
        if ($afterId !== null) {
            $sql .= ' AND scm.session_chat_message_id > :after_id';
            $params[':after_id'] = $afterId;
        }
        $sql .= ' ORDER BY scm.session_chat_message_id ASC LIMIT 200';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $messages = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $m) {
            $messages[] = [
                'message_id' => (int) $m['session_chat_message_id'],
                'message' => (string) ($m['message'] ?? ''),
                'message_type' => (string) ($m['message_type'] ?? 'text'),
                'sender_prime_id' => (int) $m['user_prime_id'],
                'sender_role' => (string) ($m['user_sub_account_type'] ?? ''),
                'sender_name' => trim((string) ($m['sender_name'] ?? '')),
                'created_at' => $this->formatIsoUtc(is_string($m['date_created'] ?? null) ? $m['date_created'] : null),
            ];
        }

        return [
            'session_id' => $sessionId,
            'chat_active' => (int) ($row['activate_session_chat'] ?? 0) === 1 && (int) ($row['is_closed'] ?? 0) === 0,
            'is_closed' => (int) ($row['is_closed'] ?? 0) === 1,
            'messages' => $messages,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function postSessionMessage(AuthenticatedSession $session, int $sessionId, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $row = $this->fetchSessionOrFail($sessionId, $schoolId);
        $this->assertCanAccessSessionDivision($session, (int) $row['school_div_id']);

        if ((int) ($row['is_closed'] ?? 0) === 1 || (int) ($row['activate_session_chat'] ?? 0) !== 1) {
            throw new ForbiddenException(
                'session_chat_disabled',
                'Live classroom chat is currently disabled by the teacher (child-safety control)'
            );
        }

        $message = is_string($body['message'] ?? null) ? trim($body['message']) : '';
        if ($message === '' || strlen($message) > 1000) {
            throw new ValidationException(['message' => 'message must be 1..1000 characters']);
        }

        $this->pdo->beginTransaction();
        try {
            $uStmt = $this->pdo->prepare(
                'SELECT session_chat_user_id FROM session_chat_users
                 WHERE session_id = :sid AND school_id = :school_id AND user_prime_id = :pid LIMIT 1'
            );
            $uStmt->execute([':sid' => $sessionId, ':school_id' => $schoolId, ':pid' => $primeId]);
            $chatUserId = $uStmt->fetchColumn();
            if ($chatUserId === false) {
                $insU = $this->pdo->prepare(
                    'INSERT INTO session_chat_users
                        (school_id, session_id, mute_by_user, is_creator, message_read_count,
                         user_prime_id, user_account_id, user_sub_account_type, date_created, date_modified)
                     VALUES
                        (:school_id, :sid, 0, :creator, 1, :pid, :aid, :role, NOW(6), NOW(6))'
                );
                $insU->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
                $insU->bindValue(':sid', $sessionId, PDO::PARAM_INT);
                $insU->bindValue(':creator', in_array($role, ['teacher', 'principal', 'school_admin'], true) ? 1 : 0, PDO::PARAM_INT);
                $insU->bindValue(':pid', $primeId, PDO::PARAM_INT);
                $insU->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $insU->bindValue(':role', $role, PDO::PARAM_STR);
                $insU->execute();
                $chatUserId = (int) $this->pdo->lastInsertId();
            } else {
                $chatUserId = (int) $chatUserId;
            }

            $this->pdo->prepare(
                'INSERT INTO session_chat_messages (session_chat_user_id, message, message_type, date_created, date_modified)
                 VALUES (:uid, :msg, "text", NOW(6), NOW(6))'
            )->execute([':uid' => $chatUserId, ':msg' => $message]);
            $msgId = (int) $this->pdo->lastInsertId();

            $this->pdo->prepare(
                'UPDATE session
                 SET last_message = :msg,
                     session_chat_message_count = COALESCE(session_chat_message_count, 0) + 1,
                     date_modified = NOW(6)
                 WHERE session_id = :sid'
            )->execute([':msg' => $message, ':sid' => $sessionId]);

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'message' => [
                'message_id' => $msgId,
                'session_id' => $sessionId,
                'message' => $message,
                'message_type' => 'text',
                'sender_prime_id' => $primeId,
                'sender_role' => $role,
                'sender_name' => (string) ($session->name ?? ''),
                'created_at' => (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format(DateTimeImmutable::ATOM),
            ],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getLessonPlan(AuthenticatedSession $session, int $planId): array
    {
        $schoolId = $session->requireSchoolId();
        $row = $this->fetchLessonPlanOrFail($planId, $schoolId);

        return ['lesson_plan' => $this->mapLessonPlanRow($row)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createLessonPlan(AuthenticatedSession $session, array $body): array
    {
        $role = $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $chapterId = $this->toPositiveInt($body['chapter_id'] ?? null);
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $isPublic = array_key_exists('is_public', $body) ? ((bool) $body['is_public'] ? 1 : 0) : 0;
        if ($isPublic === 1 && $role !== 'main_admin') {
            throw new ForbiddenException('forbidden_privilege_escalation', 'Only platform administrators can publish lesson plans globally');
        }

        $errors = [];
        if ($subjectId === null) {
            $errors['subject_id'] = 'subject_id must be a positive integer';
        }
        if ($chapterId === null) {
            $errors['chapter_id'] = 'chapter_id must be a positive integer';
        }
        if ($title === '' || strlen($title) > 250) {
            $errors['title'] = 'title must be 1..250 characters';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $subjectId */
        /** @var int $chapterId */
        $this->assertSubjectExists($subjectId);
        $this->assertChapterMatchesSchoolAndSubject($chapterId, $schoolId, $subjectId);

        $this->pdo->beginTransaction();
        try {
            $ins = $this->pdo->prepare(
                'INSERT INTO lesson_plans
                    (title, subject_id, chapter_id, school_id, is_deleted, is_public,
                     created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                     date_created, date_modified)
                 VALUES
                    (:title, :sub, :chap, :sid, 0, :pub, :pid, :aid, :role, NOW(6), NOW(6))'
            );
            $ins->bindValue(':title', $title, PDO::PARAM_STR);
            $ins->bindValue(':sub', $subjectId, PDO::PARAM_INT);
            $ins->bindValue(':chap', $chapterId, PDO::PARAM_INT);
            $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $ins->bindValue(':pub', $isPublic, PDO::PARAM_INT);
            $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $ins->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->bindValue(':role', $role, PDO::PARAM_STR);
            $ins->execute();
            $planId = (int) $this->pdo->lastInsertId();

            if (isset($body['pages']) && is_array($body['pages'])) {
                $num = 1;
                foreach ($body['pages'] as $p) {
                    if (!is_array($p)) {
                        continue;
                    }
                    $pText = is_string($p['text'] ?? null) ? trim($p['text']) : '';
                    $pTitle = is_string($p['page_title'] ?? null) && trim($p['page_title']) !== '' ? trim($p['page_title']) : null;
                    $pImg = is_string($p['image_link'] ?? null) && trim($p['image_link']) !== '' ? trim($p['image_link']) : null;
                    $pDoc = $this->toPositiveInt($p['document_id'] ?? null);
                    $pNum = $this->toPositiveInt($p['page_number'] ?? null) ?? $num;
                    $this->insertLessonPlanPageRow($planId, $pNum, $pTitle, $pText, $pImg, $pDoc);
                    $num = max($num + 1, $pNum + 1);
                }
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return $this->getLessonPlan($session, $planId);
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateLessonPlan(AuthenticatedSession $session, int $planId, array $body): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $row = $this->fetchLessonPlanOrFail($planId, $schoolId);

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : (string) $row['title'];
        if ($title === '' || strlen($title) > 250) {
            throw new ValidationException(['title' => 'title must be 1..250 characters']);
        }
        $isPublic = array_key_exists('is_public', $body) ? ((bool) $body['is_public'] ? 1 : 0) : (int) $row['is_public'];
        if (array_key_exists('is_public', $body) && $isPublic === 1 && $session->activeRole !== 'main_admin') {
            throw new ForbiddenException('forbidden_privilege_escalation', 'Only platform administrators can publish lesson plans globally');
        }

        $this->pdo->prepare(
            'UPDATE lesson_plans SET title = :title, is_public = :pub, date_modified = NOW(6)
             WHERE lesson_plan_id = :id AND school_id = :sid'
        )->execute([':title' => $title, ':pub' => $isPublic, ':id' => $planId, ':sid' => $schoolId]);

        return $this->getLessonPlan($session, $planId);
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteLessonPlan(AuthenticatedSession $session, int $planId): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $this->fetchLessonPlanOrFail($planId, $schoolId);

        $this->pdo->prepare('UPDATE lesson_plans SET is_deleted = 1, date_modified = NOW(6) WHERE lesson_plan_id = :id AND school_id = :sid')
            ->execute([':id' => $planId, ':sid' => $schoolId]);

        return ['deleted' => true, 'lesson_plan_id' => $planId];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function addLessonPlanPage(AuthenticatedSession $session, int $planId, array $body): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $this->fetchLessonPlanOrFail($planId, $schoolId);

        $text = is_string($body['text'] ?? null) ? trim($body['text']) : '';
        $pageTitle = is_string($body['page_title'] ?? null) && trim($body['page_title']) !== '' ? trim($body['page_title']) : null;
        $imageLink = is_string($body['image_link'] ?? null) && trim($body['image_link']) !== '' ? trim($body['image_link']) : null;
        $documentId = $this->toPositiveInt($body['document_id'] ?? null);

        if ($text === '' && $imageLink === null && $documentId === null) {
            throw new ValidationException(['text' => 'Page requires text, image_link, or document_id']);
        }
        if ($documentId !== null) {
            $this->assertDmsDocumentInSchool($documentId, $schoolId);
        }

        $maxStmt = $this->pdo->prepare(
            'SELECT COALESCE(MAX(page_number), 0) + 1 FROM lesson_plan_pages
             WHERE lesson_plan_id = :pid AND (is_deleted = 0 OR is_deleted IS NULL)'
        );
        $maxStmt->execute([':pid' => $planId]);
        $pageNumber = $this->toPositiveInt($body['page_number'] ?? null) ?? (int) $maxStmt->fetchColumn();

        $this->insertLessonPlanPageRow($planId, $pageNumber, $pageTitle, $text, $imageLink, $documentId);

        return $this->getLessonPlan($session, $planId);
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateLessonPlanPage(AuthenticatedSession $session, int $planId, int $pageId, array $body): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $this->fetchLessonPlanOrFail($planId, $schoolId);

        $pStmt = $this->pdo->prepare(
            'SELECT * FROM lesson_plan_pages
             WHERE lesson_plan_page_id = :pgid AND lesson_plan_id = :pid AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $pStmt->execute([':pgid' => $pageId, ':pid' => $planId]);
        $existing = $pStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($existing)) {
            throw new NotFoundException('Lesson plan page not found');
        }

        $pageNumber = $this->toPositiveInt($body['page_number'] ?? null) ?? (int) ($existing['page_number'] ?? 1);
        $pageTitle = array_key_exists('page_title', $body)
            ? (is_string($body['page_title']) && trim($body['page_title']) !== '' ? trim($body['page_title']) : null)
            : $existing['page_title'];
        $text = array_key_exists('text', $body)
            ? (is_string($body['text']) ? trim($body['text']) : '')
            : (string) ($existing['text'] ?? '');
        $imageLink = array_key_exists('image_link', $body)
            ? (is_string($body['image_link']) && trim($body['image_link']) !== '' ? trim($body['image_link']) : null)
            : $existing['image_link'];

        $upd = $this->pdo->prepare(
            'UPDATE lesson_plan_pages
             SET page_number = :pnum, page_title = :ptitle, text = :txt, has_text = :htxt,
                 image_link = :img, has_image = :himg, date_modified = NOW(6)
             WHERE lesson_plan_page_id = :pgid AND lesson_plan_id = :pid'
        );
        $upd->bindValue(':pnum', $pageNumber, PDO::PARAM_INT);
        $upd->bindValue(':ptitle', $pageTitle, $pageTitle === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $upd->bindValue(':txt', $text, PDO::PARAM_STR);
        $upd->bindValue(':htxt', $text !== '' ? 1 : 0, PDO::PARAM_INT);
        $upd->bindValue(':img', $imageLink, $imageLink === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $upd->bindValue(':himg', $imageLink !== null ? 1 : 0, PDO::PARAM_INT);
        $upd->bindValue(':pgid', $pageId, PDO::PARAM_INT);
        $upd->bindValue(':pid', $planId, PDO::PARAM_INT);
        $upd->execute();

        return $this->getLessonPlan($session, $planId);
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteLessonPlanPage(AuthenticatedSession $session, int $planId, int $pageId): array
    {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $this->fetchLessonPlanOrFail($planId, $schoolId);

        $upd = $this->pdo->prepare(
            'UPDATE lesson_plan_pages SET is_deleted = 1, date_modified = NOW(6)
             WHERE lesson_plan_page_id = :pgid AND lesson_plan_id = :pid AND (is_deleted = 0 OR is_deleted IS NULL)'
        );
        $upd->execute([':pgid' => $pageId, ':pid' => $planId]);
        if ($upd->rowCount() === 0) {
            throw new NotFoundException('Lesson plan page not found');
        }

        return $this->getLessonPlan($session, $planId);
    }

    /**
     * @param array<string, mixed> $claims
     */
    public static function encodeHs256Jwt(array $claims, string $secret): string
    {
        $header = self::base64UrlEncode(json_encode(['alg' => 'HS256', 'typ' => 'JWT'], JSON_THROW_ON_ERROR));
        $payload = self::base64UrlEncode(json_encode($claims, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR));
        $sig = self::base64UrlEncode(hash_hmac('sha256', "{$header}.{$payload}", $secret, true));
        return "{$header}.{$payload}.{$sig}";
    }

    private static function base64UrlEncode(string $raw): string
    {
        return rtrim(strtr(base64_encode($raw), '+/', '-_'), '=');
    }

    // =========================================================================
    // INTERNAL HELPERS
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    private function fetchQuizOrFail(int $quizId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT aq.*, COALESCE(s.subject_title, "") AS subject_title,
                    COALESCE(c.chapter_title, "") AS chapter_title
             FROM aya_quizzes aq
             LEFT JOIN subjects s ON s.subject_id = aq.subject_id
             LEFT JOIN chapters c ON c.chapter_id = aq.chapter_id
             WHERE aq.quiz_id = :id AND aq.is_deleted = 0 LIMIT 1'
        );
        $stmt->execute([':id' => $quizId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Quiz not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Quiz belongs to another school');
        }
        return $row;
    }

    /**
     * @return list<array<string, mixed>>
     */
    public function loadQuizQuestions(int $quizId, bool $hideAnswers): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT quiz_database_id, quiz_id, subject_id, chapter_id, COALESCE(question, "") AS question,
                    option_a, option_b, option_c, option_d,
                    option_a_is_answer, option_b_is_answer, option_c_is_answer, option_d_is_answer,
                    COALESCE(difficulty, 1) AS difficulty,
                    COALESCE(time_limit_seconds, 30) AS time_limit_seconds,
                    COALESCE(points, 10) AS points,
                    explanation, COALESCE(used_count, 0) AS used_count,
                    COALESCE(correctly_answered_count, 0) AS correctly_answered_count
             FROM quiz_database
             WHERE quiz_id = :qid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY quiz_database_id ASC'
        );
        $stmt->execute([':qid' => $quizId]);

        $items = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $item = [
                'question_id' => (int) $r['quiz_database_id'],
                'quiz_question_id' => (int) $r['quiz_database_id'],
                'quiz_database_id' => (int) $r['quiz_database_id'],
                'quiz_id' => $r['quiz_id'] !== null ? (int) $r['quiz_id'] : null,
                'subject_id' => (int) $r['subject_id'],
                'chapter_id' => (int) $r['chapter_id'],
                'question' => (string) $r['question'],
                'options' => [
                    'a' => (string) ($r['option_a'] ?? ''),
                    'b' => (string) ($r['option_b'] ?? ''),
                    'c' => (string) ($r['option_c'] ?? ''),
                    'd' => (string) ($r['option_d'] ?? ''),
                ],
                'difficulty' => (int) $r['difficulty'],
                'time_limit_seconds' => (int) $r['time_limit_seconds'],
                'points' => (int) $r['points'],
                'used_count' => (int) $r['used_count'],
                'correctly_answered_count' => (int) $r['correctly_answered_count'],
            ];
            if (!$hideAnswers) {
                $item['correct_choice'] = $this->resolveCorrectChoiceFromRow($r);
                $item['explanation'] = is_string($r['explanation'] ?? null) ? $r['explanation'] : null;
            }
            $items[] = $item;
        }
        return $items;
    }

    /**
     * @param list<mixed> $rawQuestions
     * @return list<array{question: string, a: string, b: string, c: string, d: string, correct: string, points: int, time_limit_seconds: int, difficulty: int, explanation: ?string}>
     */
    private function validateQuizQuestionsInput(array $rawQuestions): array
    {
        $out = [];
        foreach ($rawQuestions as $idx => $q) {
            if (!is_array($q)) {
                throw new ValidationException(["questions.{$idx}" => 'Question must be an object']);
            }
            $qText = is_string($q['question'] ?? null) ? trim($q['question']) : '';
            $opts = is_array($q['options'] ?? null) ? $q['options'] : [];
            $optA = is_string($opts['a'] ?? ($q['option_a'] ?? null)) ? trim((string) ($opts['a'] ?? $q['option_a'])) : '';
            $optB = is_string($opts['b'] ?? ($q['option_b'] ?? null)) ? trim((string) ($opts['b'] ?? $q['option_b'])) : '';
            $optC = is_string($opts['c'] ?? ($q['option_c'] ?? null)) ? trim((string) ($opts['c'] ?? $q['option_c'])) : '';
            $optD = is_string($opts['d'] ?? ($q['option_d'] ?? null)) ? trim((string) ($opts['d'] ?? $q['option_d'])) : '';
            $corrRaw = $q['correct_choice'] ?? ($q['correct_option'] ?? null);
            $corr = is_string($corrRaw) ? strtolower(trim($corrRaw)) : '';
            if ($qText === '' || strlen($qText) > 500) {
                throw new ValidationException(["questions.{$idx}.question" => 'question must be 1..500 characters']);
            }
            if ($optA === '' || $optB === '' || $optC === '' || $optD === '') {
                throw new ValidationException(["questions.{$idx}.options" => 'All 4 options (a, b, c, d) are required']);
            }
            if (!in_array($corr, ['a', 'b', 'c', 'd'], true)) {
                throw new ValidationException(["questions.{$idx}.correct_choice" => 'correct_choice must be a, b, c, or d']);
            }
            $out[] = [
                'question' => $qText,
                'a' => substr($optA, 0, 150),
                'b' => substr($optB, 0, 150),
                'c' => substr($optC, 0, 150),
                'd' => substr($optD, 0, 150),
                'correct' => $corr,
                'points' => max(1, $this->toPositiveInt($q['points'] ?? 10) ?? 10),
                'time_limit_seconds' => max(5, $this->toPositiveInt($q['time_limit_seconds'] ?? 30) ?? 30),
                'difficulty' => min(10, max(1, $this->toPositiveInt($q['difficulty'] ?? 1) ?? 1)),
                'explanation' => is_string($q['explanation'] ?? null) && trim($q['explanation']) !== ''
                    ? substr(trim($q['explanation']), 0, 500)
                    : null,
            ];
        }
        return $out;
    }

    /**
     * @param list<array{question: string, a: string, b: string, c: string, d: string, correct: string, points: int, time_limit_seconds: int, difficulty: int, explanation: ?string}> $questions
     */
    private function insertQuizQuestions(
        int $quizId,
        int $schoolId,
        int $subjectId,
        int $chapterId,
        int $primeId,
        array $questions
    ): void {
        $ins = $this->pdo->prepare(
            'INSERT INTO quiz_database
                (quiz_id, school_id, subject_id, chapter_id, question, question_has_text, question_has_image,
                 number_of_options, option_a, option_a_is_answer, option_b, option_b_is_answer,
                 option_c, option_c_is_answer, option_d, option_d_is_answer,
                 used_count, correctly_answered_count, difficulty, time_limit_seconds, points, explanation,
                 is_deleted, created_by_main_id, created_by_prime_id, date_created, date_modified)
             VALUES
                (:qid, :sid, :sub, :chap, :q, 1, 0, 4, :a, :ia, :b, :ib, :c, :ic, :d, :id,
                 0, 0, :diff, :tlim, :pts, :exp, 0, NULL, :pid, NOW(6), NOW(6))'
        );
        foreach ($questions as $q) {
            $ins->bindValue(':qid', $quizId, PDO::PARAM_INT);
            $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $ins->bindValue(':sub', $subjectId, PDO::PARAM_INT);
            $ins->bindValue(':chap', $chapterId, PDO::PARAM_INT);
            $ins->bindValue(':q', $q['question'], PDO::PARAM_STR);
            $ins->bindValue(':a', $q['a'], PDO::PARAM_STR);
            $ins->bindValue(':ia', $q['correct'] === 'a' ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':b', $q['b'], PDO::PARAM_STR);
            $ins->bindValue(':ib', $q['correct'] === 'b' ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':c', $q['c'], PDO::PARAM_STR);
            $ins->bindValue(':ic', $q['correct'] === 'c' ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':d', $q['d'], PDO::PARAM_STR);
            $ins->bindValue(':id', $q['correct'] === 'd' ? 1 : 0, PDO::PARAM_INT);
            $ins->bindValue(':diff', $q['difficulty'], PDO::PARAM_INT);
            $ins->bindValue(':tlim', $q['time_limit_seconds'], PDO::PARAM_INT);
            $ins->bindValue(':pts', $q['points'], PDO::PARAM_INT);
            $ins->bindValue(':exp', $q['explanation'], $q['explanation'] === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $ins->execute();
        }
    }

    /**
     * @param array<string, mixed> $row
     */
    private function resolveCorrectChoiceFromRow(array $row): string
    {
        foreach (['a', 'b', 'c', 'd'] as $opt) {
            if ((int) ($row['option_' . $opt . '_is_answer'] ?? 0) === 1) {
                return $opt;
            }
        }
        return 'a';
    }

    /**
     * @param list<array<string, mixed>> $breakdown
     */
    private function insertQuizAttemptRow(
        ?int $quizId,
        int $schoolId,
        ?int $studentId,
        int $primeId,
        int $scorePoints,
        int $maxPoints,
        int $correctCount,
        int $totalQuestions,
        int $durationSeconds,
        array $breakdown
    ): int {
        $ins = $this->pdo->prepare(
            'INSERT INTO aya_quiz_attempts
                (quiz_id, school_id, student_id, user_prime_id, score_points, max_points,
                 correct_count, total_questions, duration_seconds, answers_json, created_at)
             VALUES
                (:qid, :sid, :stuid, :pid, :score, :maxp, :cor, :tot, :dur, :json, NOW(6))'
        );
        $ins->bindValue(':qid', $quizId, $quizId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':stuid', $studentId, $studentId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':score', $scorePoints, PDO::PARAM_INT);
        $ins->bindValue(':maxp', $maxPoints, PDO::PARAM_INT);
        $ins->bindValue(':cor', $correctCount, PDO::PARAM_INT);
        $ins->bindValue(':tot', $totalQuestions, PDO::PARAM_INT);
        $ins->bindValue(':dur', $durationSeconds, PDO::PARAM_INT);
        $ins->bindValue(':json', json_encode($breakdown, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR), PDO::PARAM_STR);
        $ins->execute();
        return (int) $this->pdo->lastInsertId();
    }

    private function awardStudentQuizLeaderboardPoints(int $studentId, int $schoolId, int $subjectId, int $points): int
    {
        $stuStmt = $this->pdo->prepare(
            'SELECT ps.school_class_id, sc.course_year_id
             FROM prime_students ps
             INNER JOIN school_class sc ON sc.school_class_id = ps.school_class_id
             WHERE ps.student_id = :sid AND ps.school_id = :school_id LIMIT 1'
        );
        $stuStmt->execute([':sid' => $studentId, ':school_id' => $schoolId]);
        $stu = $stuStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($stu)) {
            return $points;
        }
        $classId = (int) $stu['school_class_id'];
        $courseYearId = (int) $stu['course_year_id'];

        $olChk = $this->pdo->prepare(
            'SELECT quiz_overall_leaderboard_id FROM quiz_overall_leaderboard
             WHERE student_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
        );
        $olChk->execute([':sid' => $studentId]);
        $olId = $olChk->fetchColumn();
        if ($olId !== false) {
            $this->pdo->prepare(
                'UPDATE quiz_overall_leaderboard SET points = COALESCE(points, 0) + :pts, date_modified = NOW(6)
                 WHERE quiz_overall_leaderboard_id = :id'
            )->execute([':pts' => $points, ':id' => (int) $olId]);
        } else {
            $this->pdo->prepare(
                'INSERT INTO quiz_overall_leaderboard
                    (school_class_id, course_year_id, student_id, points, is_deleted, is_expired, date_created, date_modified)
                 VALUES (:cid, :cyid, :sid, :pts, 0, 0, NOW(6), NOW(6))'
            )->execute([':cid' => $classId, ':cyid' => $courseYearId, ':sid' => $studentId, ':pts' => $points]);
        }

        $slChk = $this->pdo->prepare(
            'SELECT quiz_subject_leaderboard_id FROM quiz_subject_leaderboard
             WHERE student_id = :sid AND subject_id = :sub AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
        );
        $slChk->execute([':sid' => $studentId, ':sub' => $subjectId]);
        $slId = $slChk->fetchColumn();
        if ($slId !== false) {
            $this->pdo->prepare(
                'UPDATE quiz_subject_leaderboard SET points = COALESCE(points, 0) + :pts, date_modified = NOW(6)
                 WHERE quiz_subject_leaderboard_id = :id'
            )->execute([':pts' => $points, ':id' => (int) $slId]);
        } else {
            $this->pdo->prepare(
                'INSERT INTO quiz_subject_leaderboard
                    (subject_id, student_id, school_class_id, points, is_deleted, is_expired, date_created, date_modified)
                 VALUES (:sub, :sid, :cid, :pts, 0, 0, NOW(6), NOW(6))'
            )->execute([':sub' => $subjectId, ':sid' => $studentId, ':cid' => $classId, ':pts' => $points]);
        }

        return $this->getStudentOverallQuizPoints($studentId);
    }

    private function getStudentOverallQuizPoints(int $studentId): int
    {
        $st = $this->pdo->prepare(
            'SELECT COALESCE(points, 0) FROM quiz_overall_leaderboard
             WHERE student_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
        );
        $st->execute([':sid' => $studentId]);
        return (int) $st->fetchColumn();
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchVideoLectureOrFail(int $lectureId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT vl.*, COALESCE(s.subject_title, "") AS subject_title,
                    COALESCE(c.chapter_title, "") AS chapter_title,
                    TRIM(CONCAT_WS(" ", pt.teacher_first_name, NULLIF(pt.teacher_middle_name, ""), pt.teacher_last_name)) AS teacher_name
             FROM aya_video_lectures vl
             LEFT JOIN subjects s ON s.subject_id = vl.subject_id
             LEFT JOIN chapters c ON c.chapter_id = vl.chapter_id
             LEFT JOIN prime_teachers pt ON pt.teacher_id = vl.teacher_id
             WHERE vl.video_lecture_id = :id AND vl.is_deleted = 0 LIMIT 1'
        );
        $stmt->execute([':id' => $lectureId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Video lecture not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Video lecture belongs to another school');
        }
        return $row;
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function mapVideoLectureRow(array $r, int $primeId, bool $hideUnansweredAnswers): array
    {
        $lid = (int) $r['video_lecture_id'];
        $cpStmt = $this->pdo->prepare(
            'SELECT pq.*, att.selected_option AS user_selected_option, att.is_correct AS user_is_correct,
                    att.points_awarded AS user_points_awarded
             FROM aya_video_pop_quizzes pq
             LEFT JOIN aya_video_pop_quiz_attempts att
               ON att.pop_quiz_id = pq.pop_quiz_id AND att.user_prime_id = :pid
             WHERE pq.video_lecture_id = :lid AND pq.is_deleted = 0
             ORDER BY pq.checkpoint_seconds ASC, pq.pop_quiz_id ASC'
        );
        $cpStmt->execute([':lid' => $lid, ':pid' => $primeId]);

        $checkpoints = [];
        foreach ($cpStmt->fetchAll(PDO::FETCH_ASSOC) as $cp) {
            $hasAttempted = $cp['user_selected_option'] !== null;
            $item = [
                'pop_quiz_id' => (int) $cp['pop_quiz_id'],
                'checkpoint_seconds' => (int) $cp['checkpoint_seconds'],
                'question' => (string) $cp['question'],
                'options' => [
                    'a' => (string) $cp['option_a'],
                    'b' => (string) $cp['option_b'],
                    'c' => (string) $cp['option_c'],
                    'd' => (string) $cp['option_d'],
                ],
                'points' => (int) $cp['points'],
                'answered' => $hasAttempted,
                'selected_option' => is_string($cp['user_selected_option'] ?? null) ? $cp['user_selected_option'] : null,
                'is_correct' => $hasAttempted ? ((int) $cp['user_is_correct'] === 1) : null,
                'points_awarded' => $hasAttempted ? (int) $cp['user_points_awarded'] : 0,
            ];
            if (!$hideUnansweredAnswers || $hasAttempted) {
                $item['correct_option'] = (string) $cp['correct_option'];
                $item['explanation'] = is_string($cp['explanation'] ?? null) ? $cp['explanation'] : null;
            }
            $checkpoints[] = $item;
        }

        return [
            'video_lecture_id' => $lid,
            'school_id' => (int) $r['school_id'],
            'subject_id' => (int) $r['subject_id'],
            'subject_title' => (string) ($r['subject_title'] ?? ''),
            'chapter_id' => (int) $r['chapter_id'],
            'chapter_title' => (string) ($r['chapter_title'] ?? ''),
            'school_div_id' => $r['school_div_id'] !== null ? (int) $r['school_div_id'] : null,
            'teacher_id' => (int) $r['teacher_id'],
            'teacher_name' => trim((string) ($r['teacher_name'] ?? '')),
            'title' => (string) $r['title'],
            'description' => is_string($r['description'] ?? null) ? $r['description'] : '',
            'source_type' => (string) $r['source_type'],
            'youtube_video_id' => is_string($r['youtube_video_id'] ?? null) ? $r['youtube_video_id'] : null,
            'document_id' => $r['document_id'] !== null ? (int) $r['document_id'] : null,
            'video_url' => is_string($r['video_url'] ?? null) ? $r['video_url'] : null,
            'duration_seconds' => (int) $r['duration_seconds'],
            'is_published' => (int) $r['is_published'] === 1,
            'checkpoints' => $checkpoints,
            'pop_quizzes' => $checkpoints,
            'created_at' => $this->formatIsoUtc(is_string($r['created_at'] ?? null) ? $r['created_at'] : null),
        ];
    }

    /**
     * @param list<mixed> $rawCheckpoints
     * @return list<array{checkpoint_seconds: int, question: string, a: string, b: string, c: string, d: string, correct: string, explanation: ?string, points: int}>
     */
    private function validatePopQuizCheckpoints(array $rawCheckpoints, int $durationSeconds): array
    {
        $out = [];
        foreach ($rawCheckpoints as $idx => $cp) {
            if (!is_array($cp)) {
                throw new ValidationException(["checkpoints.{$idx}" => 'Checkpoint must be an object']);
            }
            $secRaw = $cp['checkpoint_seconds'] ?? null;
            $sec = is_int($secRaw) || (is_string($secRaw) && ctype_digit($secRaw)) ? (int) $secRaw : -1;
            $qText = is_string($cp['question'] ?? null) ? trim($cp['question']) : '';
            $opts = is_array($cp['options'] ?? null) ? $cp['options'] : [];
            $optA = is_string($opts['a'] ?? ($cp['option_a'] ?? null)) ? trim((string) ($opts['a'] ?? $cp['option_a'])) : '';
            $optB = is_string($opts['b'] ?? ($cp['option_b'] ?? null)) ? trim((string) ($opts['b'] ?? $cp['option_b'])) : '';
            $optC = is_string($opts['c'] ?? ($cp['option_c'] ?? null)) ? trim((string) ($opts['c'] ?? $cp['option_c'])) : '';
            $optD = is_string($opts['d'] ?? ($cp['option_d'] ?? null)) ? trim((string) ($opts['d'] ?? $cp['option_d'])) : '';
            $corrRaw = $cp['correct_option'] ?? ($cp['correct_choice'] ?? null);
            $corr = is_string($corrRaw) ? strtolower(trim($corrRaw)) : '';

            if ($sec < 1 || $sec > max(86400, $durationSeconds)) {
                throw new ValidationException(["checkpoints.{$idx}.checkpoint_seconds" => 'checkpoint_seconds must be within video duration']);
            }
            if ($qText === '' || strlen($qText) > 500) {
                throw new ValidationException(["checkpoints.{$idx}.question" => 'question must be 1..500 characters']);
            }
            if ($optA === '' || $optB === '' || $optC === '' || $optD === '') {
                throw new ValidationException(["checkpoints.{$idx}.options" => 'All 4 options (a..d) are required']);
            }
            if (!in_array($corr, ['a', 'b', 'c', 'd'], true)) {
                throw new ValidationException(["checkpoints.{$idx}.correct_option" => 'correct_option must be a, b, c, or d']);
            }
            $out[] = [
                'checkpoint_seconds' => $sec,
                'question' => $qText,
                'a' => substr($optA, 0, 255),
                'b' => substr($optB, 0, 255),
                'c' => substr($optC, 0, 255),
                'd' => substr($optD, 0, 255),
                'correct' => $corr,
                'explanation' => is_string($cp['explanation'] ?? null) && trim($cp['explanation']) !== ''
                    ? substr(trim($cp['explanation']), 0, 500)
                    : null,
                'points' => max(1, $this->toPositiveInt($cp['points'] ?? 10) ?? 10),
            ];
        }
        return $out;
    }

    /**
     * @param list<array{checkpoint_seconds: int, question: string, a: string, b: string, c: string, d: string, correct: string, explanation: ?string, points: int}> $checkpoints
     */
    private function insertPopQuizCheckpoints(int $lectureId, array $checkpoints): void
    {
        $ins = $this->pdo->prepare(
            'INSERT INTO aya_video_pop_quizzes
                (video_lecture_id, checkpoint_seconds, question, option_a, option_b, option_c, option_d,
                 correct_option, explanation, points, is_deleted, created_at, updated_at)
             VALUES
                (:lid, :sec, :q, :a, :b, :c, :d, :cor, :exp, :pts, 0, NOW(6), NOW(6))'
        );
        foreach ($checkpoints as $cp) {
            $ins->bindValue(':lid', $lectureId, PDO::PARAM_INT);
            $ins->bindValue(':sec', $cp['checkpoint_seconds'], PDO::PARAM_INT);
            $ins->bindValue(':q', $cp['question'], PDO::PARAM_STR);
            $ins->bindValue(':a', $cp['a'], PDO::PARAM_STR);
            $ins->bindValue(':b', $cp['b'], PDO::PARAM_STR);
            $ins->bindValue(':c', $cp['c'], PDO::PARAM_STR);
            $ins->bindValue(':d', $cp['d'], PDO::PARAM_STR);
            $ins->bindValue(':cor', $cp['correct'], PDO::PARAM_STR);
            $ins->bindValue(':exp', $cp['explanation'], $cp['explanation'] === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $ins->bindValue(':pts', $cp['points'], PDO::PARAM_INT);
            $ins->execute();
        }
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchFlashcardSummary(int $reviewId, int $schoolId, int $primeId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT r.review_id, COALESCE(r.school_id, pu.school_id) AS owner_school_id,
                    r.chapter_id, r.subject_id,
                    COALESCE(r.question_text, "") AS question_text,
                    COALESCE(r.answer_text, "") AS answer_text,
                    r.hint, COALESCE(r.fav_count, 0) AS fav_count, r.is_deleted,
                    COALESCE(s.subject_title, "") AS subject_title,
                    COALESCE(c.chapter_title, "") AS chapter_title,
                    rf.review_favorite_id
             FROM review r
             INNER JOIN prime_users pu ON pu.user_prime_id = r.created_by_user_prime_id
             LEFT JOIN subjects s ON s.subject_id = r.subject_id
             LEFT JOIN chapters c ON c.chapter_id = r.chapter_id
             LEFT JOIN review_favorites rf
               ON rf.review_id = r.review_id AND rf.user_prime_id = :pid AND (rf.is_deleted = 0 OR rf.is_deleted IS NULL)
             WHERE r.review_id = :id LIMIT 1'
        );
        $stmt->execute([':id' => $reviewId, ':pid' => $primeId]);
        $r = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($r) || (int) ($r['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('Flashcard not found');
        }
        if ((int) $r['owner_school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Flashcard belongs to another school');
        }

        return [
            'review_id' => (int) $r['review_id'],
            'subject_id' => (int) $r['subject_id'],
            'subject_title' => (string) $r['subject_title'],
            'chapter_id' => (int) $r['chapter_id'],
            'chapter_title' => (string) $r['chapter_title'],
            'front_text' => (string) $r['question_text'],
            'back_text' => (string) $r['answer_text'],
            'question_text' => (string) $r['question_text'],
            'answer_text' => (string) $r['answer_text'],
            'hint' => is_string($r['hint'] ?? null) ? $r['hint'] : null,
            'fav_count' => (int) $r['fav_count'],
            'is_favorite' => $r['review_favorite_id'] !== null,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchConversationGameOrFail(int $gameId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT * FROM conversation_games WHERE conversation_game_id = :id AND is_deleted = 0 LIMIT 1'
        );
        $stmt->execute([':id' => $gameId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Conversation game not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Conversation game belongs to another school');
        }
        return $row;
    }

    /**
     * @return list<array<string, mixed>>
     */
    private function loadConversationPlayers(int $gameId): array
    {
        $pStmt = $this->pdo->prepare(
            'SELECT cp.conversation_player_id, cp.user_prime_id, cp.user_sub_account_type, cp.points, cp.is_creator,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS full_name
             FROM conversation_players cp
             INNER JOIN prime_users pu ON pu.user_prime_id = cp.user_prime_id
             WHERE cp.conversation_game_id = :gid AND cp.is_deleted = 0
             ORDER BY cp.points DESC, cp.conversation_player_id ASC'
        );
        $pStmt->execute([':gid' => $gameId]);
        $players = [];
        foreach ($pStmt->fetchAll(PDO::FETCH_ASSOC) as $p) {
            $players[] = [
                'conversation_player_id' => (int) $p['conversation_player_id'],
                'prime_id' => (int) $p['user_prime_id'],
                'role' => (string) ($p['user_sub_account_type'] ?? ''),
                'full_name' => trim((string) ($p['full_name'] ?? '')),
                'points' => (int) $p['points'],
                'is_creator' => (int) $p['is_creator'] === 1,
            ];
        }
        return $players;
    }

    /**
     * @return array<string, mixed>|null
     */
    private function loadPendingConversationTurn(int $gameId): ?array
    {
        $stmt = $this->pdo->prepare(
            'SELECT cw.conversation_word_id, cw.conversation_question_id, cw.conversation_player_id,
                    cw.conversation_opponent_player_id,
                    cq.type, cq.word, cq.hint,
                    cp.user_prime_id,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS active_player_name
             FROM conversation_words cw
             INNER JOIN conversation_players cp ON cp.conversation_player_id = cw.conversation_player_id
             INNER JOIN conversation_questions cq ON cq.conversation_question_id = cw.conversation_question_id
             INNER JOIN prime_users pu ON pu.user_prime_id = cp.user_prime_id
             WHERE cp.conversation_game_id = :gid AND cw.is_answered = 0
             ORDER BY cw.conversation_word_id ASC LIMIT 1'
        );
        $stmt->execute([':gid' => $gameId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            return null;
        }
        return [
            'conversation_word_id' => (int) $row['conversation_word_id'],
            'conversation_question_id' => (int) $row['conversation_question_id'],
            'type' => (string) $row['type'],
            'word' => (string) $row['word'],
            'hint' => is_string($row['hint'] ?? null) ? $row['hint'] : null,
            'active_player_id' => (int) $row['conversation_player_id'],
            'active_prime_id' => (int) $row['user_prime_id'],
            'active_player_name' => trim((string) ($row['active_player_name'] ?? '')),
            'opponent_player_id' => (int) $row['conversation_opponent_player_id'],
        ];
    }

    /**
     * @param list<array<string, mixed>> $players
     */
    private function spawnNextConversationTurn(
        int $gameId,
        int $schoolId,
        array $players,
        ?int $preferredPlayerId = null,
        ?int $excludeQuestionId = null
    ): void {
        if ($players === []) {
            return;
        }
        $activePid = $preferredPlayerId ?? (int) $players[0]['conversation_player_id'];
        $opponentPid = $activePid;
        foreach ($players as $pl) {
            if ((int) $pl['conversation_player_id'] !== $activePid) {
                $opponentPid = (int) $pl['conversation_player_id'];
                break;
            }
        }

        $qSql = 'SELECT conversation_question_id FROM conversation_questions
                 WHERE (school_id = :sid OR school_id IS NULL) AND is_deleted = 0';
        $qParams = [':sid' => $schoolId];
        if ($excludeQuestionId !== null) {
            $qSql .= ' AND conversation_question_id != :ex';
            $qParams[':ex'] = $excludeQuestionId;
        }
        $qSql .= ' ORDER BY used_count ASC, conversation_question_id ASC LIMIT 1';
        $qSt = $this->pdo->prepare($qSql);
        $qSt->execute($qParams);
        $nextQid = $qSt->fetchColumn();
        if ($nextQid === false && $excludeQuestionId !== null) {
            $nextQid = $excludeQuestionId;
        }
        if ($nextQid === false) {
            return;
        }

        $this->pdo->prepare(
            'INSERT INTO conversation_words
                (conversation_question_id, conversation_player_id, conversation_opponent_player_id, is_answered, is_pending)
             VALUES (:qid, :pid, :opid, 0, 1)'
        )->execute([':qid' => (int) $nextQid, ':pid' => $activePid, ':opid' => $opponentPid]);
    }

    /**
     * @return array{0: string, 1: string, 2: string, 3: string}
     */
    private function libraryTableConfig(string $type): array
    {
        return match ($type) {
            'book' => ['library_books', 'library_book_id', 'book_link', 'number_of_pages'],
            'video' => ['library_videos', 'library_video_id', 'video_link', 'duration'],
            'app' => ['library_apps', 'library_app_id', 'app_link', 'rating'],
            'game' => ['library_games', 'library_game_id', 'game_link', 'rating'],
            default => throw new ValidationException(['type' => 'Invalid library item type']),
        };
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchLibraryItemOrFail(string $type, int $itemId, int $schoolId): array
    {
        [$table, $pkCol, $urlCol, $metaCol] = $this->libraryTableConfig($type);
        $stmt = $this->pdo->prepare(
            "SELECT t.`{$pkCol}` AS id, t.school_id, t.subject_id, COALESCE(t.title, '') AS title,
                    COALESCE(t.description, '') AS description, COALESCE(t.author, '') AS author,
                    t.`{$urlCol}` AS url, t.document_id, t.`{$metaCol}` AS meta,
                    COALESCE(t.kid_friendly, 1) AS kid_friendly, COALESCE(t.is_public, 1) AS is_public,
                    t.is_deleted, COALESCE(s.subject_title, '') AS subject_title
             FROM `{$table}` t
             LEFT JOIN subjects s ON s.subject_id = t.subject_id
             WHERE t.`{$pkCol}` = :id LIMIT 1"
        );
        $stmt->execute([':id' => $itemId]);
        $r = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($r) || (int) ($r['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('Library item not found');
        }
        if ((int) $r['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Library item belongs to another school');
        }

        return [
            'item_id' => (int) $r['id'],
            'type' => $type,
            'subject_id' => (int) $r['subject_id'],
            'subject_title' => (string) $r['subject_title'],
            'title' => (string) $r['title'],
            'description' => (string) $r['description'],
            'author' => (string) $r['author'],
            'url' => is_string($r['url'] ?? null) ? $r['url'] : null,
            'document_id' => $r['document_id'] !== null ? (int) $r['document_id'] : null,
            'meta' => is_string($r['meta'] ?? null) ? $r['meta'] : null,
            'kid_friendly' => (int) $r['kid_friendly'] === 1,
            'is_public' => (int) $r['is_public'] === 1,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchSessionOrFail(int $sessionId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT ses.*, COALESCE(s.subject_title, "") AS subject_title,
                    c.chapter_title, COALESCE(sd.div_name, "") AS div_name
             FROM session ses
             LEFT JOIN subjects s ON s.subject_id = ses.subject_id
             LEFT JOIN chapters c ON c.chapter_id = ses.chapter_id
             LEFT JOIN school_div sd ON sd.school_div_id = ses.school_div_id
             WHERE ses.session_id = :id AND (ses.is_deleted = 0 OR ses.is_deleted IS NULL) LIMIT 1'
        );
        $stmt->execute([':id' => $sessionId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Session not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Session belongs to another school');
        }
        return $row;
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    public function mapSessionRow(array $r): array
    {
        return [
            'session_id' => (int) $r['session_id'],
            'school_id' => (int) $r['school_id'],
            'school_div_id' => (int) $r['school_div_id'],
            'div_name' => (string) ($r['div_name'] ?? ''),
            'subject_id' => (int) $r['subject_id'],
            'subject_title' => (string) ($r['subject_title'] ?? ''),
            'chapter_id' => $r['chapter_id'] !== null ? (int) $r['chapter_id'] : null,
            'chapter_title' => is_string($r['chapter_title'] ?? null) ? $r['chapter_title'] : null,
            'session_date' => is_string($r['session_date'] ?? null) ? $r['session_date'] : null,
            'session_number' => (int) $r['session_number'],
            'title' => (string) ($r['title'] ?? ''),
            'description' => (string) ($r['description'] ?? ''),
            'meeting_provider' => (string) ($r['meeting_provider'] ?? 'livekit'),
            'external_meeting_url' => is_string($r['external_meeting_url'] ?? null) ? $r['external_meeting_url'] : null,
            'livekit_room_name' => is_string($r['livekit_room_name'] ?? null) ? $r['livekit_room_name'] : null,
            'is_live' => (int) ($r['is_live'] ?? 0) === 1,
            'chat_active' => (int) ($r['activate_session_chat'] ?? 0) === 1,
            'is_closed' => (int) ($r['is_closed'] ?? 0) === 1,
            'message_count' => (int) ($r['session_chat_message_count'] ?? 0),
        ];
    }

    private function assertCanAccessSessionDivision(AuthenticatedSession $session, int $sessionDivId): void
    {
        $role = $session->requireRole();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        if (in_array($role, ['student', 'junior_kids'], true)) {
            $stuId = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($stuId === null || $this->authService->assertStudentInSchool($stuId, $schoolId)['school_div_id'] !== $sessionDivId) {
                throw new ForbiddenException('forbidden_school_access', 'Student does not belong to this session division');
            }
        } elseif ($role === 'guardian') {
            $children = $this->authService->getLinkedChildren($primeId, $schoolId);
            $matched = false;
            foreach ($children as $ch) {
                $info = $this->authService->assertStudentInSchool((int) $ch['student_id'], $schoolId);
                if ($info['school_div_id'] === $sessionDivId) {
                    $matched = true;
                    break;
                }
            }
            if (!$matched) {
                throw new ForbiddenException('forbidden_school_access', 'No linked child in this session division');
            }
        }
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchLessonPlanOrFail(int $planId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT lp.*, COALESCE(s.subject_title, "") AS subject_title,
                    COALESCE(c.chapter_title, "") AS chapter_title
             FROM lesson_plans lp
             LEFT JOIN subjects s ON s.subject_id = lp.subject_id
             LEFT JOIN chapters c ON c.chapter_id = lp.chapter_id
             WHERE lp.lesson_plan_id = :id AND (lp.is_deleted = 0 OR lp.is_deleted IS NULL) LIMIT 1'
        );
        $stmt->execute([':id' => $planId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Lesson plan not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Lesson plan belongs to another school');
        }
        return $row;
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    public function mapLessonPlanRow(array $r): array
    {
        $pid = (int) $r['lesson_plan_id'];
        $pStmt = $this->pdo->prepare(
            'SELECT lesson_plan_page_id, COALESCE(page_number, 1) AS page_number, page_title,
                    COALESCE(text, "") AS text, image_link, document_id
             FROM lesson_plan_pages
             WHERE lesson_plan_id = :pid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY COALESCE(page_number, 1) ASC, lesson_plan_page_id ASC'
        );
        $pStmt->execute([':pid' => $pid]);
        $pages = [];
        foreach ($pStmt->fetchAll(PDO::FETCH_ASSOC) as $p) {
            $pages[] = [
                'lesson_plan_page_id' => (int) $p['lesson_plan_page_id'],
                'page_number' => (int) $p['page_number'],
                'page_title' => is_string($p['page_title'] ?? null) ? $p['page_title'] : null,
                'text' => (string) $p['text'],
                'image_link' => is_string($p['image_link'] ?? null) ? $p['image_link'] : null,
                'document_id' => $p['document_id'] !== null ? (int) $p['document_id'] : null,
            ];
        }

        return [
            'lesson_plan_id' => $pid,
            'school_id' => (int) $r['school_id'],
            'title' => (string) ($r['title'] ?? ''),
            'subject_id' => (int) $r['subject_id'],
            'subject_title' => (string) ($r['subject_title'] ?? ''),
            'chapter_id' => (int) $r['chapter_id'],
            'chapter_title' => (string) ($r['chapter_title'] ?? ''),
            'is_public' => (int) ($r['is_public'] ?? 0) === 1,
            'page_count' => count($pages),
            'pages' => $pages,
        ];
    }

    private function insertLessonPlanPageRow(
        int $planId,
        int $pageNumber,
        ?string $pageTitle,
        string $text,
        ?string $imageLink,
        ?int $documentId
    ): int {
        $ins = $this->pdo->prepare(
            'INSERT INTO lesson_plan_pages
                (lesson_plan_id, page_number, page_title, has_image, image_link, document_id,
                 has_text, text, is_deleted, date_created, date_modified)
             VALUES
                (:pid, :pnum, :ptitle, :himg, :img, :doc, :htxt, :txt, 0, NOW(6), NOW(6))'
        );
        $ins->bindValue(':pid', $planId, PDO::PARAM_INT);
        $ins->bindValue(':pnum', $pageNumber, PDO::PARAM_INT);
        $ins->bindValue(':ptitle', $pageTitle, $pageTitle === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':himg', $imageLink !== null ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':img', $imageLink, $imageLink === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':doc', $documentId, $documentId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':htxt', $text !== '' ? 1 : 0, PDO::PARAM_INT);
        $ins->bindValue(':txt', $text, PDO::PARAM_STR);
        $ins->execute();
        return (int) $this->pdo->lastInsertId();
    }

    private function assertDmsDocumentInSchool(int $documentId, int $schoolId): void
    {
        $st = $this->pdo->prepare('SELECT school_id FROM dms_documents WHERE document_id = :id AND is_deleted = 0 LIMIT 1');
        $st->execute([':id' => $documentId]);
        $ownerSchool = $st->fetchColumn();
        if ($ownerSchool === false) {
            throw new NotFoundException('DMS document not found');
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
        if ($preferredTeacherId !== null) {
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

    private function requireContentWriter(AuthenticatedSession $session): string
    {
        $role = $session->requireRole();
        if (in_array($role, ['teacher', 'school_admin', 'main_admin'], true)) {
            return $role;
        }
        throw new ForbiddenException('forbidden_role', 'Content editing requires teacher or school administrator privileges');
    }

    private function assertSafeContentUrl(?string $url): void
    {
        if ($url === null || $url === '') {
            return;
        }
        if (str_starts_with($url, '/api/v1/dms/')) {
            return;
        }
        $scheme = strtolower((string) parse_url($url, PHP_URL_SCHEME));
        $host = strtolower((string) parse_url($url, PHP_URL_HOST));
        if ($scheme === 'https' && $host !== '') {
            return;
        }
        if ($scheme === 'http' && in_array($host, ['127.0.0.1', 'localhost'], true)) {
            return;
        }
        throw new ValidationException(['url' => 'Content URL must use https:// or a valid DMS path']);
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
