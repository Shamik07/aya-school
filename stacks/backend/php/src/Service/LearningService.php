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

final class LearningService
{
    /** @var list<string> */
    private const VALID_YES_PATTERNS = [
        'a', 'c', 'aa', 'ac', 'bc', 'ca', 'cc', 'aaa', 'aac', 'abc', 'aca', 'acb',
        'acc', 'bac', 'bca', 'bcc', 'caa', 'cac', 'cbc', 'cca', 'ccb', 'ccc', 'aaaa', 'aaac', 'aabc',
        'aaca', 'aacb', 'aacc', 'abac', 'abbc', 'abca', 'abcc', 'bcaa', 'bcac', 'bcbc', 'bcca', 'bccb',
        'bccc', 'baac', 'baca', 'bacc', 'cbac', 'cbba', 'cbca', 'cbcb', 'cbcc', 'ccaa', 'ccab', 'ccac',
        'ccba', 'ccbb', 'ccbc', 'ccca', 'cccb', 'cccc', 'aaaaa', 'aaaac', 'aaabc', 'aaaca', 'aaacb',
        'aaacc', 'aabac', 'aabca', 'aabcc', 'abcaa', 'abcac', 'abcbc', 'abcca', 'abccb', 'abccc', 'abaac',
        'ababc', 'abaca', 'abacc', 'bcbca', 'bcbcc', 'bccaa', 'bccab', 'bccac', 'bccba', 'bccbc', 'bccca',
        'bcccb', 'bcccc', 'baaac', 'baaca', 'baacc', 'cbcaa', 'cbcab', 'cbcac', 'cbcbc', 'cbcca', 'cbccb',
        'cbccc', 'cbaac', 'cbabc', 'cbaca', 'cbacb', 'cbacc', 'ccbaa', 'ccbab', 'ccbac', 'ccbba', 'ccbbc',
        'ccbca', 'ccbcb', 'ccbcc', 'cccaa', 'cccab', 'cccac', 'cccba', 'cccbb', 'cccbc', 'cccca', 'ccccb', 'ccccc',
    ];

    /** @var list<string> */
    private const VALID_NO_PATTERNS = [
        'b', 'ab', 'ba', 'bb', 'cb', 'aab', 'aba', 'abb', 'baa', 'bab', 'bba', 'bbb',
        'bbc', 'bcb', 'cab', 'cba', 'cbb', 'aaab', 'aaba', 'aabb', 'abaa', 'abab', 'abba', 'abbb', 'abcb',
        'bcab', 'bcba', 'bcbb', 'baaa', 'baab', 'baba', 'babb', 'babc', 'bacb', 'cbaa', 'cbab', 'cbbb',
        'cbbc', 'aaaab', 'aaaba', 'aaabb', 'aabaa', 'aabab', 'aabba', 'aabbb', 'aabbc', 'aabcb', 'abcab',
        'abcba', 'abcbb', 'abaaa', 'abaab', 'ababa', 'ababb', 'abacb', 'bcbaa', 'bcbab', 'bcbac', 'bcbba',
        'bcbbb', 'bcbbc', 'bcbcb', 'bccbb', 'baaaa', 'baaab', 'baaba', 'baabb', 'baabc', 'baacb', 'babaa',
        'babab', 'babac', 'babba', 'babbb', 'babbc', 'babca', 'babcb', 'babcc', 'cbcba', 'cbcbb', 'cbaaa',
        'cbaab', 'cbaba', 'cbabb', 'ccbbb',
    ];

    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService
    ) {
    }

    /**
     * Evaluate legacy Aayaa guardian-overrides-student vote truth table.
     */
    public static function evaluateVoteCharacOutcome(string $voteCharac): int
    {
        if (in_array($voteCharac, self::VALID_YES_PATTERNS, true)) {
            return 1;
        }
        if (in_array($voteCharac, self::VALID_NO_PATTERNS, true)) {
            return 0;
        }
        return 1;
    }

    /**
     * @return array<string, mixed>
     */
    public function listFeedback(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $targetStudentId = $this->resolveOptionalStudentId($role, $primeId, $schoolId, $session->activeStudentId);
        $divFilter = null;
        if ($targetStudentId !== null) {
            $divFilter = $this->authService->assertStudentInSchool($targetStudentId, $schoolId)['school_div_id'];
        }

        $sql = 'SELECT f.feedback_id, f.school_id, f.school_class_id, f.school_div_id, f.subject_id,
                       f.session_id, f.teacher_id, COALESCE(f.is_live, 0) AS is_live,
                       COALESCE(f.is_expired, 0) AS is_expired, f.feedback_date, f.expiry_date,
                       COALESCE(s.subject_title, "") AS subject_title,
                       COALESCE(sd.div_name, "") AS div_name,
                       COALESCE(ses.title, "") AS session_title,
                       TRIM(CONCAT_WS(" ", pt.teacher_first_name, NULLIF(pt.teacher_middle_name, ""), pt.teacher_last_name)) AS teacher_name,
                       COALESCE(fr.max_valid_votes, 0) AS max_valid_votes,
                       COALESCE(fr.valid_yes, 0) AS valid_yes,
                       COALESCE(fr.valid_no, 0) AS valid_no,
                       COALESCE(fr.total_votes, 0) AS total_votes,
                       COALESCE(fr.total_yes, 0) AS total_yes,
                       COALESCE(fr.total_no, 0) AS total_no,
                       fr.avg_smile_rating
                FROM feedback f
                LEFT JOIN subjects s ON s.subject_id = f.subject_id
                LEFT JOIN school_div sd ON sd.school_div_id = f.school_div_id
                LEFT JOIN session ses ON ses.session_id = f.session_id
                LEFT JOIN prime_teachers pt ON pt.teacher_id = f.teacher_id
                LEFT JOIN feedback_results fr ON fr.feedback_id = f.feedback_id
                WHERE f.school_id = :school_id AND (f.is_deleted = 0 OR f.is_deleted IS NULL)';
        $params = [':school_id' => $schoolId];
        if ($divFilter !== null) {
            $sql .= ' AND f.school_div_id = :div_id';
            $params[':div_id'] = $divFilter;
        }
        $sql .= ' ORDER BY f.feedback_date DESC, f.feedback_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $items = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $fid = (int) $r['feedback_id'];
            $studentVoteCharac = null;
            $effectiveOutcome = null;
            $hasVoted = false;
            $mySmileRating = null;

            if ($targetStudentId !== null) {
                $fslStmt = $this->pdo->prepare(
                    'SELECT vote_charac FROM feedback_student_list
                     WHERE feedback_id = :fid AND student_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)
                     LIMIT 1'
                );
                $fslStmt->execute([':fid' => $fid, ':sid' => $targetStudentId]);
                $vc = $fslStmt->fetchColumn();
                if (is_string($vc) && $vc !== '') {
                    $studentVoteCharac = $vc;
                    if (str_contains($vc, 'b') || str_contains($vc, 'c')) {
                        $effectiveOutcome = self::evaluateVoteCharacOutcome($vc) === 1 ? 'yes' : 'no';
                    }
                }

                $pollStmt = $this->pdo->prepare(
                    'SELECT feedback_poll_id, smile_rating FROM feedback_polls
                     WHERE feedback_id = :fid AND user_prime_id = :prime_id
                     LIMIT 1'
                );
                $pollStmt->execute([':fid' => $fid, ':prime_id' => $primeId]);
                $pollRow = $pollStmt->fetch(PDO::FETCH_ASSOC);
                $hasVoted = is_array($pollRow);
                if (is_array($pollRow) && $pollRow['smile_rating'] !== null) {
                    $mySmileRating = (int) $pollRow['smile_rating'];
                }
            }

            $items[] = [
                'feedback_id' => $fid,
                'school_id' => (int) $r['school_id'],
                'school_class_id' => (int) $r['school_class_id'],
                'school_div_id' => (int) $r['school_div_id'],
                'div_name' => (string) $r['div_name'],
                'subject_id' => (int) $r['subject_id'],
                'subject_title' => (string) $r['subject_title'],
                'session_id' => (int) $r['session_id'],
                'session_title' => (string) $r['session_title'],
                'teacher_id' => (int) $r['teacher_id'],
                'teacher_name' => trim((string) ($r['teacher_name'] ?? '')),
                'is_live' => (int) $r['is_live'] === 1,
                'is_expired' => (int) $r['is_expired'] === 1,
                'feedback_date' => is_string($r['feedback_date'] ?? null) ? $r['feedback_date'] : null,
                'expiry_date' => $this->formatIsoUtc(is_string($r['expiry_date'] ?? null) ? $r['expiry_date'] : null),
                'has_voted' => $hasVoted,
                'smile_rating' => $mySmileRating,
                'vote_charac' => $studentVoteCharac,
                'effective_outcome' => $effectiveOutcome,
                'results' => [
                    'max_valid_votes' => (int) $r['max_valid_votes'],
                    'valid_yes' => (int) $r['valid_yes'],
                    'valid_no' => (int) $r['valid_no'],
                    'total_votes' => (int) $r['total_votes'],
                    'total_yes' => (int) $r['total_yes'],
                    'total_no' => (int) $r['total_no'],
                    'avg_smile_rating' => $r['avg_smile_rating'] !== null ? round((float) $r['avg_smile_rating'], 2) : null,
                ],
            ];
        }

        return [
            'school_id' => $schoolId,
            'feedback' => $items,
        ];
    }

    /**
     * Submit lecture feedback vote following legacy Aayaa truth table:
     * Guardian vote overrides student vote in `feedback_student_list.vote_charac`.
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function submitFeedback(AuthenticatedSession $session, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        if (!in_array($role, ['student', 'junior_kids', 'guardian'], true)) {
            throw new ForbiddenException('forbidden_role', 'Only students and guardians may submit lecture feedback');
        }

        $feedbackId = $this->toPositiveInt($body['feedback_id'] ?? null);
        $understood = $body['understood'] ?? null;
        $rawSmile = $body['smile_rating'] ?? null;
        $smileRating = null;
        $reqStudentId = $this->toPositiveInt($body['student_id'] ?? null);

        $errors = [];
        if ($feedbackId === null) {
            $errors['feedback_id'] = 'feedback_id must be a positive integer';
        }
        if ($rawSmile !== null) {
            $parsedSmile = $this->toPositiveInt($rawSmile);
            if ($parsedSmile === null || $parsedSmile < 1 || $parsedSmile > 5) {
                $errors['smile_rating'] = 'smile_rating must be an integer between 1 and 5';
            } else {
                $smileRating = $parsedSmile;
                if ($understood === null) {
                    $understood = $smileRating >= 3;
                }
            }
        }
        if (!is_bool($understood)) {
            $errors['understood'] = 'understood (boolean) or smile_rating (1..5) is required';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $feedbackId */
        /** @var bool $understood */
        if ($smileRating === null) {
            $smileRating = $understood ? 5 : 2;
        }
        $fb = $this->fetchFeedbackOrFail($feedbackId, $schoolId);

        if (in_array($role, ['student', 'junior_kids'], true)) {
            $ownStudentId = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($ownStudentId === null) {
                throw new ForbiddenException('forbidden_role', 'Student profile not found');
            }
            if ($reqStudentId !== null && $reqStudentId !== $ownStudentId) {
                throw new ForbiddenException('forbidden_child_link', 'Students may only submit feedback for themselves');
            }
            $studentId = $ownStudentId;
            $accountId = $ownStudentId;
            $charIndex = 0;
        } else {
            $studentId = $reqStudentId ?? $session->activeStudentId;
            if ($studentId === null) {
                $children = $this->authService->getLinkedChildren($primeId, $schoolId);
                if ($children === []) {
                    throw new ForbiddenException('forbidden_child_link', 'No linked child in active school');
                }
                $studentId = (int) $children[0]['student_id'];
            }
            $this->authService->assertGuardianChildLink($primeId, $schoolId, $studentId);
            $gStmt = $this->pdo->prepare(
                'SELECT guardian_id FROM prime_guardians
                 WHERE school_id = :school_id AND student_id = :student_id AND (is_deleted = 0 OR is_deleted IS NULL)
                 ORDER BY guardian_id ASC'
            );
            $gStmt->execute([':school_id' => $schoolId, ':student_id' => $studentId]);
            $guardianRows = $gStmt->fetchAll(PDO::FETCH_COLUMN);

            $myGuardianId = $this->authService->findRoleEntityId($primeId, $schoolId, 'guardian');
            if ($myGuardianId === null) {
                throw new ForbiddenException('forbidden_role', 'Guardian profile not found');
            }
            // Also find exact guardian_id matching this (prime_id, student_id)
            $exactGStmt = $this->pdo->prepare(
                'SELECT guardian_id FROM prime_guardians
                 WHERE prime_id = :prime_id AND school_id = :school_id AND student_id = :student_id
                   AND (is_deleted = 0 OR is_deleted IS NULL)
                 LIMIT 1'
            );
            $exactGStmt->execute([':prime_id' => $primeId, ':school_id' => $schoolId, ':student_id' => $studentId]);
            $exactGid = $exactGStmt->fetchColumn();
            $accountId = $exactGid !== false ? (int) $exactGid : $myGuardianId;

            $pos = array_search($accountId, array_map('intval', $guardianRows), true);
            $charIndex = $pos !== false ? min(4, ((int) $pos) + 1) : 1;
        }

        $studentInfo = $this->authService->assertStudentInSchool($studentId, $schoolId);
        if ($studentInfo['school_div_id'] !== (int) $fb['school_div_id']) {
            throw new ForbiddenException('forbidden_school_access', 'Student does not belong to this lecture division');
        }

        $voteInt = $understood ? 1 : 0;
        $voteChar = $understood ? 'c' : 'b';

        $this->pdo->beginTransaction();
        try {
            $dupStmt = $this->pdo->prepare(
                'SELECT feedback_poll_id FROM feedback_polls
                 WHERE feedback_id = :fid AND user_prime_id = :prime_id AND user_account_id = :account_id AND user_sub_account_type = :role
                 LIMIT 1'
            );
            $dupStmt->execute([
                ':fid' => $feedbackId,
                ':prime_id' => $primeId,
                ':account_id' => (string) $accountId,
                ':role' => $role,
            ]);
            if ($dupStmt->fetchColumn() !== false) {
                throw new ValidationException(['feedback_id' => 'Feedback vote already submitted for this account']);
            }

            $fslStmt = $this->pdo->prepare(
                'SELECT feedback_student_list_id, COALESCE(vote_charac, "aa") AS vote_charac
                 FROM feedback_student_list
                 WHERE feedback_id = :fid AND student_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)
                 LIMIT 1 FOR UPDATE'
            );
            $fslStmt->execute([':fid' => $feedbackId, ':sid' => $studentId]);
            $fslRow = $fslStmt->fetch(PDO::FETCH_ASSOC);

            if (!is_array($fslRow)) {
                throw new ValidationException(['student_id' => 'Student is not enrolled in this lecture feedback roster']);
            }

            $fslId = (int) $fslRow['feedback_student_list_id'];
            $currentCharac = (string) $fslRow['vote_charac'];
            if ($currentCharac === '') {
                $currentCharac = 'aa';
            }
            while (strlen($currentCharac) <= $charIndex) {
                $currentCharac .= 'a';
            }
            $currentCharac[$charIndex] = $voteChar;

            $smileCol = in_array($role, ['student', 'junior_kids'], true) ? 'student_smile_rating' : 'guardian_smile_rating';
            $this->pdo->prepare(
                "UPDATE feedback_student_list SET vote_charac = :vc, `{$smileCol}` = :smile WHERE feedback_student_list_id = :id"
            )->execute([':vc' => $currentCharac, ':smile' => $smileRating, ':id' => $fslId]);

            $this->pdo->prepare(
                'INSERT INTO feedback_polls (feedback_id, feedback_student_list_id, user_prime_id, user_account_id, user_sub_account_type, vote, smile_rating)
                 VALUES (:fid, :fsl_id, :prime_id, :account_id, :role, :vote, :smile)'
            )->execute([
                ':fid' => $feedbackId,
                ':fsl_id' => $fslId,
                ':prime_id' => $primeId,
                ':account_id' => (string) $accountId,
                ':role' => $role,
                ':vote' => $voteInt,
                ':smile' => $smileRating,
            ]);

            // Recompute valid_yes / valid_no / total_votes / avg_smile_rating deterministically
            $allFslStmt = $this->pdo->prepare(
                'SELECT COALESCE(vote_charac, "aa") AS vote_charac
                 FROM feedback_student_list
                 WHERE feedback_id = :fid AND (is_deleted = 0 OR is_deleted IS NULL)'
            );
            $allFslStmt->execute([':fid' => $feedbackId]);
            $allRows = $allFslStmt->fetchAll(PDO::FETCH_COLUMN);

            $maxValidVotes = count($allRows);
            $validYes = 0;
            $validNo = 0;
            foreach ($allRows as $vc) {
                $vcStr = (string) $vc;
                if (str_contains($vcStr, 'b') || str_contains($vcStr, 'c')) {
                    if (self::evaluateVoteCharacOutcome($vcStr) === 1) {
                        $validYes++;
                    } else {
                        $validNo++;
                    }
                }
            }

            $pollAggStmt = $this->pdo->prepare(
                'SELECT COUNT(*) AS total_votes,
                        COALESCE(SUM(CASE WHEN vote = 1 THEN 1 ELSE 0 END), 0) AS total_yes,
                        COALESCE(SUM(CASE WHEN vote = 0 THEN 1 ELSE 0 END), 0) AS total_no,
                        AVG(smile_rating) AS avg_smile
                 FROM feedback_polls
                 WHERE feedback_id = :fid'
            );
            $pollAggStmt->execute([':fid' => $feedbackId]);
            $pollAgg = $pollAggStmt->fetch(PDO::FETCH_ASSOC) ?: ['total_votes' => 0, 'total_yes' => 0, 'total_no' => 0, 'avg_smile' => null];
            $avgSmile = $pollAgg['avg_smile'] !== null ? round((float) $pollAgg['avg_smile'], 2) : null;

            $frCheck = $this->pdo->prepare('SELECT feedback_result_id FROM feedback_results WHERE feedback_id = :fid LIMIT 1');
            $frCheck->execute([':fid' => $feedbackId]);
            if ($frCheck->fetchColumn() === false) {
                $this->pdo->prepare(
                    'INSERT INTO feedback_results (feedback_id, max_valid_votes, valid_yes, valid_no, total_votes, total_yes, total_no, avg_smile_rating, date_created, date_modified)
                     VALUES (:fid, :mv, :vy, :vn, :tv, :ty, :tn, :avg_s, NOW(6), NOW(6))'
                )->execute([
                    ':fid' => $feedbackId,
                    ':mv' => $maxValidVotes,
                    ':vy' => $validYes,
                    ':vn' => $validNo,
                    ':tv' => (int) $pollAgg['total_votes'],
                    ':ty' => (int) $pollAgg['total_yes'],
                    ':tn' => (int) $pollAgg['total_no'],
                    ':avg_s' => $avgSmile,
                ]);
            } else {
                $this->pdo->prepare(
                    'UPDATE feedback_results
                     SET max_valid_votes = :mv, valid_yes = :vy, valid_no = :vn,
                         total_votes = :tv, total_yes = :ty, total_no = :tn, avg_smile_rating = :avg_s, date_modified = NOW(6)
                     WHERE feedback_id = :fid'
                )->execute([
                    ':mv' => $maxValidVotes,
                    ':vy' => $validYes,
                    ':vn' => $validNo,
                    ':tv' => (int) $pollAgg['total_votes'],
                    ':ty' => (int) $pollAgg['total_yes'],
                    ':tn' => (int) $pollAgg['total_no'],
                    ':avg_s' => $avgSmile,
                    ':fid' => $feedbackId,
                ]);
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'feedback_id' => $feedbackId,
            'student_id' => $studentId,
            'submitted_role' => $role,
            'smile_rating' => $smileRating,
            'understood' => $understood,
            'vote_charac' => $currentCharac,
            'effective_outcome' => self::evaluateVoteCharacOutcome($currentCharac) === 1 ? 'yes' : 'no',
            'results' => [
                'max_valid_votes' => $maxValidVotes,
                'valid_yes' => $validYes,
                'valid_no' => $validNo,
                'total_votes' => (int) $pollAgg['total_votes'],
                'total_yes' => (int) $pollAgg['total_yes'],
                'total_no' => (int) $pollAgg['total_no'],
                'avg_smile_rating' => $avgSmile,
            ],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listFeedbackDoubts(AuthenticatedSession $session, int $feedbackId): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();
        $fb = $this->fetchFeedbackOrFail($feedbackId, $schoolId);
        $this->assertTeacherOwnsFeedbackIfTeacher($role, $primeId, $schoolId, $fb);

        $stmt = $this->pdo->prepare(
            'SELECT feedback_doubt_chat_id, feedback_id, title, description, last_message,
                    COALESCE(total_message_count, 0) AS total_message_count,
                    COALESCE(is_closed, 0) AS is_closed, date_created
             FROM feedback_doubt_chat
             WHERE feedback_id = :fid AND school_id = :school_id
             ORDER BY feedback_doubt_chat_id DESC'
        );
        $stmt->execute([':fid' => $feedbackId, ':school_id' => $schoolId]);
        $chatRows = $stmt->fetchAll(PDO::FETCH_ASSOC);

        $doubts = [];
        foreach ($chatRows as $c) {
            $chatId = (int) $c['feedback_doubt_chat_id'];
            if (in_array($role, ['student', 'guardian'], true) && !$this->isUserInDoubtThread($chatId, $primeId)) {
                continue;
            }
            $msgStmt = $this->pdo->prepare(
                'SELECT fcm.session_chat_message_id, fcm.message, fcm.message_type, fcm.date_created,
                        fcu.user_prime_id, fcu.user_sub_account_type,
                        TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS sender_name
                 FROM feedback_chat_messages fcm
                 INNER JOIN feedback_chat_users fcu ON fcu.feedback_chat_user_id = fcm.feedback_chat_user_id
                 INNER JOIN prime_users pu ON pu.user_prime_id = fcu.user_prime_id
                 WHERE fcu.feedback_doubt_chat_id = :chat_id
                 ORDER BY fcm.session_chat_message_id ASC'
            );
            $msgStmt->execute([':chat_id' => $chatId]);
            $messages = [];
            foreach ($msgStmt->fetchAll(PDO::FETCH_ASSOC) as $m) {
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

            $doubts[] = [
                'feedback_doubt_chat_id' => $chatId,
                'feedback_id' => (int) $c['feedback_id'],
                'title' => (string) ($c['title'] ?? ''),
                'description' => (string) ($c['description'] ?? ''),
                'last_message' => is_string($c['last_message'] ?? null) ? $c['last_message'] : null,
                'total_message_count' => (int) $c['total_message_count'],
                'is_closed' => (int) $c['is_closed'] === 1,
                'is_resolved' => (int) $c['is_closed'] === 1,
                'created_at' => $this->formatIsoUtc(is_string($c['date_created'] ?? null) ? $c['date_created'] : null),
                'messages' => $messages,
            ];
        }

        return [
            'feedback_id' => $feedbackId,
            'doubts' => $doubts,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createFeedbackDoubt(AuthenticatedSession $session, int $feedbackId, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $fb = $this->fetchFeedbackOrFail($feedbackId, $schoolId);
        $this->assertTeacherOwnsFeedbackIfTeacher($role, $primeId, $schoolId, $fb);

        $existingChatId = $this->toPositiveInt($body['feedback_doubt_chat_id'] ?? null);
        if ($existingChatId !== null && in_array($role, ['student', 'guardian'], true) && !$this->isUserInDoubtThread($existingChatId, $primeId)) {
            throw new ForbiddenException('forbidden_role', 'You can only reply to your own doubt threads');
        }
        $message = is_string($body['message'] ?? null) ? trim($body['message']) : '';
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : $message;

        $errors = [];
        if ($existingChatId !== null) {
            if ($message === '') {
                $errors['message'] = 'message is required when replying to a doubt thread';
            }
        } else {
            if ($title === '' || strlen($title) > 255) {
                $errors['title'] = 'title must be 1..255 characters';
            }
            if ($description === '') {
                $errors['description'] = 'description or message is required';
            }
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        $this->pdo->beginTransaction();
        try {
            if ($existingChatId !== null) {
                $cStmt = $this->pdo->prepare(
                    'SELECT feedback_doubt_chat_id FROM feedback_doubt_chat
                     WHERE feedback_doubt_chat_id = :cid AND feedback_id = :fid AND school_id = :school_id LIMIT 1'
                );
                $cStmt->execute([':cid' => $existingChatId, ':fid' => $feedbackId, ':school_id' => $schoolId]);
                if ($cStmt->fetchColumn() === false) {
                    throw new NotFoundException('Doubt thread not found');
                }
                $chatId = $existingChatId;
            } else {
                $studentId = $this->resolveOptionalStudentId($role, $primeId, $schoolId, $session->activeStudentId);
                if ($studentId !== null) {
                    $fslStmt = $this->pdo->prepare(
                        'SELECT feedback_student_list_id FROM feedback_student_list
                         WHERE feedback_id = :fid AND student_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
                    );
                    $fslStmt->execute([':fid' => $feedbackId, ':sid' => $studentId]);
                } else {
                    $fslStmt = $this->pdo->prepare(
                        'SELECT feedback_student_list_id FROM feedback_student_list
                         WHERE feedback_id = :fid AND (is_deleted = 0 OR is_deleted IS NULL) ORDER BY feedback_student_list_id ASC LIMIT 1'
                    );
                    $fslStmt->execute([':fid' => $feedbackId]);
                }
                $fslId = $fslStmt->fetchColumn();
                if ($fslId === false) {
                    throw new ValidationException(['feedback_id' => 'No feedback student roster entry found for this lecture']);
                }

                $insChat = $this->pdo->prepare(
                    'INSERT INTO feedback_doubt_chat
                        (feedback_id, school_class_id, school_div_id, feedback_student_list_id, teacher_id,
                         school_id, subject_id, room, title, description, last_message, total_message_count,
                         is_closed, created_by_feedback_chat_user_id, closed_by_feedback_chat_user_id, date_created, date_modified)
                     VALUES
                        (:fid, :class_id, :div_id, :fsl_id, :teacher_id,
                         :school_id, :subject_id, :room, :title, :desc, :last_msg, 0,
                         0, NULL, NULL, NOW(6), NOW(6))'
                );
                $insChat->execute([
                    ':fid' => $feedbackId,
                    ':class_id' => (int) $fb['school_class_id'],
                    ':div_id' => (int) $fb['school_div_id'],
                    ':fsl_id' => (int) $fslId,
                    ':teacher_id' => (int) $fb['teacher_id'],
                    ':school_id' => $schoolId,
                    ':subject_id' => (int) $fb['subject_id'],
                    ':room' => 'fb-doubt-' . bin2hex(random_bytes(4)),
                    ':title' => $title,
                    ':desc' => $description,
                    ':last_msg' => $message !== '' ? $message : $description,
                ]);
                $chatId = (int) $this->pdo->lastInsertId();
            }

            $uStmt = $this->pdo->prepare(
                'SELECT feedback_chat_user_id FROM feedback_chat_users
                 WHERE feedback_doubt_chat_id = :cid AND user_prime_id = :prime_id LIMIT 1'
            );
            $uStmt->execute([':cid' => $chatId, ':prime_id' => $primeId]);
            $chatUserId = $uStmt->fetchColumn();
            if ($chatUserId === false) {
                $insU = $this->pdo->prepare(
                    'INSERT INTO feedback_chat_users
                        (feedback_doubt_chat_id, mute_by_user, is_creator, user_prime_id, user_account_id, user_sub_account_type, message_read_count, date_modified, date_created)
                     VALUES
                        (:cid, 0, :is_creator, :prime_id, :account_id, :role, 1, NOW(6), NOW(6))'
                );
                $insU->bindValue(':cid', $chatId, PDO::PARAM_INT);
                $insU->bindValue(':is_creator', $existingChatId === null ? 1 : 0, PDO::PARAM_INT);
                $insU->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
                $insU->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $insU->bindValue(':role', $role, PDO::PARAM_STR);
                $insU->execute();
                $chatUserId = (int) $this->pdo->lastInsertId();
            } else {
                $chatUserId = (int) $chatUserId;
            }

            if ($existingChatId === null) {
                $this->pdo->prepare(
                    'UPDATE feedback_doubt_chat SET created_by_feedback_chat_user_id = :fcu WHERE feedback_doubt_chat_id = :cid'
                )->execute([':fcu' => $chatUserId, ':cid' => $chatId]);
            }

            $msgText = $message !== '' ? $message : $description;
            $this->pdo->prepare(
                'INSERT INTO feedback_chat_messages (feedback_chat_user_id, message, message_type, date_created, date_modified)
                 VALUES (:fcu, :msg, "text", NOW(6), NOW(6))'
            )->execute([':fcu' => $chatUserId, ':msg' => $msgText]);

            $this->pdo->prepare(
                'UPDATE feedback_doubt_chat
                 SET last_message = :msg, total_message_count = COALESCE(total_message_count, 0) + 1, date_modified = NOW(6)
                 WHERE feedback_doubt_chat_id = :cid'
            )->execute([':msg' => $msgText, ':cid' => $chatId]);

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        $reloaded = $this->listFeedbackDoubts($session, $feedbackId);
        $targetDoubt = null;
        foreach ($reloaded['doubts'] as $d) {
            if ((int) $d['feedback_doubt_chat_id'] === $chatId) {
                $targetDoubt = $d;
                break;
            }
        }

        return ['doubt' => $targetDoubt];
    }

    /**
     * Resolve or reopen a lecture doubt thread with an optional teacher reply (`PATCH /api/v1/feedback/{id}/doubts/{doubt_id}`).
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function resolveFeedbackDoubt(AuthenticatedSession $session, int $feedbackId, int $doubtId, array $body): array
    {
        $role = $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $fb = $this->fetchFeedbackOrFail($feedbackId, $schoolId);
        $this->assertTeacherOwnsFeedbackIfTeacher($role, $primeId, $schoolId, $fb);

        $cStmt = $this->pdo->prepare(
            'SELECT feedback_doubt_chat_id, COALESCE(is_closed, 0) AS is_closed
             FROM feedback_doubt_chat
             WHERE feedback_doubt_chat_id = :did AND feedback_id = :fid AND school_id = :sid
             LIMIT 1'
        );
        $cStmt->execute([':did' => $doubtId, ':fid' => $feedbackId, ':sid' => $schoolId]);
        $chatRow = $cStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($chatRow)) {
            throw new NotFoundException('Doubt thread not found');
        }

        $isResolved = array_key_exists('is_resolved', $body)
            ? (bool) $body['is_resolved']
            : (array_key_exists('is_closed', $body) ? (bool) $body['is_closed'] : true);
        $teacherReply = is_string($body['teacher_reply'] ?? ($body['message'] ?? null))
            ? trim((string) ($body['teacher_reply'] ?? $body['message']))
            : '';

        $this->pdo->beginTransaction();
        try {
            $uStmt = $this->pdo->prepare(
                'SELECT feedback_chat_user_id FROM feedback_chat_users
                 WHERE feedback_doubt_chat_id = :cid AND user_prime_id = :pid LIMIT 1'
            );
            $uStmt->execute([':cid' => $doubtId, ':pid' => $primeId]);
            $chatUserId = $uStmt->fetchColumn();
            if ($chatUserId === false) {
                $insU = $this->pdo->prepare(
                    'INSERT INTO feedback_chat_users
                        (feedback_doubt_chat_id, mute_by_user, is_creator, user_prime_id, user_account_id, user_sub_account_type, message_read_count, date_modified, date_created)
                     VALUES (:cid, 0, 0, :pid, :aid, :role, 1, NOW(6), NOW(6))'
                );
                $insU->bindValue(':cid', $doubtId, PDO::PARAM_INT);
                $insU->bindValue(':pid', $primeId, PDO::PARAM_INT);
                $insU->bindValue(':aid', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $insU->bindValue(':role', $role, PDO::PARAM_STR);
                $insU->execute();
                $chatUserId = (int) $this->pdo->lastInsertId();
            } else {
                $chatUserId = (int) $chatUserId;
            }

            if ($teacherReply !== '') {
                $this->pdo->prepare(
                    'INSERT INTO feedback_chat_messages (feedback_chat_user_id, message, message_type, date_created, date_modified)
                     VALUES (:fcu, :msg, "text", NOW(6), NOW(6))'
                )->execute([':fcu' => $chatUserId, ':msg' => $teacherReply]);

                $this->pdo->prepare(
                    'UPDATE feedback_doubt_chat
                     SET is_closed = :closed,
                         closed_by_feedback_chat_user_id = :closed_by,
                         last_message = :msg,
                         total_message_count = COALESCE(total_message_count, 0) + 1,
                         date_modified = NOW(6)
                     WHERE feedback_doubt_chat_id = :cid'
                )->execute([
                    ':closed' => $isResolved ? 1 : 0,
                    ':closed_by' => $isResolved ? $chatUserId : null,
                    ':msg' => $teacherReply,
                    ':cid' => $doubtId,
                ]);
            } else {
                $this->pdo->prepare(
                    'UPDATE feedback_doubt_chat
                     SET is_closed = :closed,
                         closed_by_feedback_chat_user_id = :closed_by,
                         date_modified = NOW(6)
                     WHERE feedback_doubt_chat_id = :cid'
                )->execute([
                    ':closed' => $isResolved ? 1 : 0,
                    ':closed_by' => $isResolved ? $chatUserId : null,
                    ':cid' => $doubtId,
                ]);
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        $reloaded = $this->listFeedbackDoubts($session, $feedbackId);
        $targetDoubt = null;
        foreach ($reloaded['doubts'] as $d) {
            if ((int) $d['feedback_doubt_chat_id'] === $doubtId) {
                $targetDoubt = $d;
                break;
            }
        }

        return [
            'is_resolved' => $isResolved,
            'doubt' => $targetDoubt,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listAssignments(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $studentId = $this->resolveOptionalStudentId($role, $primeId, $schoolId, $session->activeStudentId);
        $divFilter = $studentId !== null
            ? $this->authService->assertStudentInSchool($studentId, $schoolId)['school_div_id']
            : null;

        $sql = 'SELECT a.assignment_id, a.school_id, a.school_class_id, a.school_div_id, a.subject_id, a.teacher_id,
                       COALESCE(a.title, "") AS title, COALESCE(a.description, "") AS description, a.link,
                       a.question_paper_id, a.document_id,
                       a.start_date, a.expiry_date, COALESCE(a.max_grade, 100) AS max_grade,
                       COALESCE(a.passing_grade, 40) AS passing_grade, COALESCE(a.is_closed, 0) AS is_closed,
                       COALESCE(s.subject_title, "") AS subject_title,
                       COALESCE(sd.div_name, "") AS div_name
                FROM assignments a
                LEFT JOIN subjects s ON s.subject_id = a.subject_id
                LEFT JOIN school_div sd ON sd.school_div_id = a.school_div_id
                WHERE a.school_id = :school_id AND (a.is_deleted = 0 OR a.is_deleted IS NULL)';
        $params = [':school_id' => $schoolId];
        if ($divFilter !== null) {
            $sql .= ' AND a.school_div_id = :div_id';
            $params[':div_id'] = $divFilter;
        }
        $sql .= ' ORDER BY a.assignment_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $assignments = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $aid = (int) $r['assignment_id'];
            $submission = null;
            if ($studentId !== null) {
                $subStmt = $this->pdo->prepare(
                    'SELECT assignment_result_id, completed_by_student, checked_by_teacher, grade, max_marks,
                            grade_label, teacher_comment, student_submission_link, submission_document_id, is_resubmission
                     FROM assignment_results
                     WHERE assignment_id = :aid AND student_id = :sid AND (is_deleted = "0" OR is_deleted IS NULL)
                     LIMIT 1'
                );
                $subStmt->execute([':aid' => $aid, ':sid' => $studentId]);
                $sub = $subStmt->fetch(PDO::FETCH_ASSOC);
                if (is_array($sub)) {
                    $submission = [
                        'assignment_result_id' => (int) $sub['assignment_result_id'],
                        'completed' => (int) ($sub['completed_by_student'] ?? 0) === 1,
                        'checked' => (int) ($sub['checked_by_teacher'] ?? 0) === 1,
                        'grade' => $sub['grade'] !== null ? (int) $sub['grade'] : null,
                        'marks_obtained' => $sub['grade'] !== null ? (int) $sub['grade'] : null,
                        'max_marks' => $sub['max_marks'] !== null ? (int) $sub['max_marks'] : (int) $r['max_grade'],
                        'grade_label' => is_string($sub['grade_label'] ?? null) ? $sub['grade_label'] : null,
                        'teacher_comment' => is_string($sub['teacher_comment'] ?? null) ? $sub['teacher_comment'] : null,
                        'submission_link' => is_string($sub['student_submission_link'] ?? null) ? $sub['student_submission_link'] : null,
                        'submission_document_id' => $sub['submission_document_id'] !== null ? (int) $sub['submission_document_id'] : null,
                        'is_resubmission' => (int) ($sub['is_resubmission'] ?? 0) === 1,
                    ];
                }
            }

            $assignments[] = [
                'assignment_id' => $aid,
                'school_id' => (int) $r['school_id'],
                'school_class_id' => (int) $r['school_class_id'],
                'school_div_id' => (int) $r['school_div_id'],
                'div_name' => (string) $r['div_name'],
                'subject_id' => (int) $r['subject_id'],
                'subject_title' => (string) $r['subject_title'],
                'title' => (string) $r['title'],
                'description' => (string) $r['description'],
                'link' => is_string($r['link'] ?? null) ? $r['link'] : null,
                'question_paper_id' => $r['question_paper_id'] !== null ? (int) $r['question_paper_id'] : null,
                'document_id' => $r['document_id'] !== null ? (int) $r['document_id'] : null,
                'max_grade' => (int) $r['max_grade'],
                'passing_grade' => (int) $r['passing_grade'],
                'is_closed' => (int) $r['is_closed'] === 1,
                'start_date' => $this->formatIsoUtc(is_string($r['start_date'] ?? null) ? $r['start_date'] : null),
                'expiry_date' => $this->formatIsoUtc(is_string($r['expiry_date'] ?? null) ? $r['expiry_date'] : null),
                'submission' => $submission,
            ];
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
        $role = $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $schoolDivId = $this->toPositiveInt($body['school_div_id'] ?? null);
        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';
        $expiryRaw = is_string($body['expiry_date'] ?? null) && trim($body['expiry_date']) !== ''
            ? trim($body['expiry_date'])
            : (new DateTimeImmutable('+7 days', new DateTimeZone('UTC')))->format(DateTimeImmutable::ATOM);
        $maxGrade = $this->toPositiveInt($body['max_grade'] ?? 100) ?? 0;
        $passingGrade = $this->toPositiveInt($body['passing_grade'] ?? 40) ?? 0;
        $questionPaperId = $this->toPositiveInt($body['question_paper_id'] ?? null);
        $documentId = $this->toPositiveInt($body['document_id'] ?? null);
        $link = is_string($body['link'] ?? null) && trim($body['link']) !== '' ? trim($body['link']) : null;

        $errors = [];
        if ($schoolDivId === null) {
            $errors['school_div_id'] = 'school_div_id must be a positive integer';
        }
        if ($subjectId === null) {
            $errors['subject_id'] = 'subject_id must be a positive integer';
        }
        if ($title === '' || strlen($title) > 150) {
            $errors['title'] = 'title must be 1..150 characters';
        }
        if ($description === '' || strlen($description) > 500) {
            $errors['description'] = 'description must be 1..500 characters';
        }
        if ($maxGrade <= 0) {
            $errors['max_grade'] = 'max_grade must be a positive integer';
        }
        if ($passingGrade <= 0) {
            $errors['passing_grade'] = 'passing_grade must be a positive integer';
        } elseif ($maxGrade > 0 && $passingGrade > $maxGrade) {
            $errors['passing_grade'] = 'passing_grade cannot exceed max_grade';
        }
        $expiryDt = $this->parseDateTime($expiryRaw);
        if ($expiryDt === null) {
            $errors['expiry_date'] = 'expiry_date must be a valid ISO-8601 date or date-time';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $schoolDivId */
        /** @var int $subjectId */
        /** @var DateTimeImmutable $expiryDt */
        $div = $this->authService->assertDivisionInSchool($schoolDivId, $schoolId);
        $this->assertSubjectExists($subjectId);
        $teacherId = $this->resolveSchoolTeacherId($schoolId, $role === 'teacher' ? $actorEntityId : null);

        if ($documentId !== null && $link === null) {
            $link = "/api/v1/dms/documents/{$documentId}/preview";
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO assignments
                (type, school_id, school_div_id, teacher_id, subject_id, school_class_id,
                 title, description, link, question_paper_id, document_id,
                 is_expired, is_session_to_session, start_date, expiry_date,
                 each_assignment_is_unique, has_student_online_submission, check_for_plagiarism,
                 has_grading, passing_grade, max_grade, is_deleted, is_closed,
                 start_notification_sent, expiring_notification_sent,
                 created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                 date_created, date_modified)
             VALUES
                ("Division", :school_id, :div_id, :teacher_id, :subject_id, :class_id,
                 :title, :desc, :link, :qpid, :docid,
                 0, 0, NOW(6), :expiry,
                 0, 1, 0, 1, :passing, :max_g, 0, 0, 1, 0,
                 :prime_id, :account_id, :role, NOW(6), NOW(6))'
        );
        $ins->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':div_id', $schoolDivId, PDO::PARAM_INT);
        $ins->bindValue(':teacher_id', $teacherId, PDO::PARAM_INT);
        $ins->bindValue(':subject_id', $subjectId, PDO::PARAM_INT);
        $ins->bindValue(':class_id', $div['school_class_id'], PDO::PARAM_INT);
        $ins->bindValue(':title', $title, PDO::PARAM_STR);
        $ins->bindValue(':desc', $description, PDO::PARAM_STR);
        $ins->bindValue(':link', $link, $link === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':qpid', $questionPaperId, $questionPaperId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':docid', $documentId, $documentId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':expiry', $expiryDt->setTimezone(new DateTimeZone('UTC'))->format('Y-m-d H:i:s.u'), PDO::PARAM_STR);
        $ins->bindValue(':passing', $passingGrade, PDO::PARAM_INT);
        $ins->bindValue(':max_g', $maxGrade, PDO::PARAM_INT);
        $ins->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':role', $role, PDO::PARAM_STR);
        $ins->execute();
        $assignmentId = (int) $this->pdo->lastInsertId();

        $list = $this->listAssignments($session);
        $created = null;
        foreach ($list['assignments'] as $a) {
            if ((int) $a['assignment_id'] === $assignmentId) {
                $created = $a;
                break;
            }
        }

        return ['assignment' => $created];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function submitAssignment(AuthenticatedSession $session, int $assignmentId, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        if (!in_array($role, ['student', 'guardian'], true)) {
            throw new ForbiddenException('forbidden_role', 'Only students or guardians may submit assignments');
        }

        $aStmt = $this->pdo->prepare(
            'SELECT assignment_id, school_id, school_div_id, teacher_id, is_deleted
             FROM assignments WHERE assignment_id = :id LIMIT 1'
        );
        $aStmt->execute([':id' => $assignmentId]);
        $assignment = $aStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($assignment) || (int) ($assignment['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('Assignment not found');
        }
        if ((int) $assignment['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Assignment belongs to another school');
        }

        $reqStudentId = $this->toPositiveInt($body['student_id'] ?? null);
        $studentId = $this->resolveScopedStudentIdForWrite($role, $primeId, $schoolId, $session->activeStudentId, $reqStudentId);
        $studentInfo = $this->authService->assertStudentInSchool($studentId, $schoolId);
        if ($studentInfo['school_div_id'] !== (int) $assignment['school_div_id']) {
            throw new ForbiddenException('forbidden_school_access', 'Student does not belong to assignment division');
        }

        $submissionDocId = $this->toPositiveInt($body['document_id'] ?? ($body['submission_document_id'] ?? null));
        $submissionLink = is_string($body['submission_link'] ?? null) ? trim($body['submission_link']) : '';
        if ($submissionLink === '' && $submissionDocId !== null) {
            $submissionLink = "/api/v1/dms/documents/{$submissionDocId}/preview";
        }
        if ($submissionLink === '' || strlen($submissionLink) > 500) {
            throw new ValidationException(['submission_link' => 'submission_link (or document_id) is required']);
        }

        $chk = $this->pdo->prepare(
            'SELECT assignment_result_id FROM assignment_results
             WHERE assignment_id = :aid AND student_id = :sid LIMIT 1'
        );
        $chk->execute([':aid' => $assignmentId, ':sid' => $studentId]);
        $existingId = $chk->fetchColumn();

        if ($existingId !== false) {
            $resultId = (int) $existingId;
            $upd = $this->pdo->prepare(
                'UPDATE assignment_results
                 SET completed_by_student = 1, student_submission_link = :link,
                     submission_document_id = :docid, is_pending = 1, is_resubmission = 0,
                     is_deleted = "0", date_modified = NOW(6)
                 WHERE assignment_result_id = :id'
            );
            $upd->bindValue(':link', $submissionLink, PDO::PARAM_STR);
            $upd->bindValue(':docid', $submissionDocId, $submissionDocId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $upd->bindValue(':id', $resultId, PDO::PARAM_INT);
            $upd->execute();
        } else {
            $ins = $this->pdo->prepare(
                'INSERT INTO assignment_results
                    (assignment_id, teacher_id, student_id, is_deleted, completed_by_student, checked_by_teacher,
                     is_pending, is_resubmission, student_submission_link, submission_document_id, date_created, date_modified)
                 VALUES
                    (:aid, :tid, :sid, "0", 1, 0, 1, 0, :link, :docid, NOW(6), NOW(6))'
            );
            $ins->bindValue(':aid', $assignmentId, PDO::PARAM_INT);
            $ins->bindValue(':tid', (int) $assignment['teacher_id'], PDO::PARAM_INT);
            $ins->bindValue(':sid', $studentId, PDO::PARAM_INT);
            $ins->bindValue(':link', $submissionLink, PDO::PARAM_STR);
            $ins->bindValue(':docid', $submissionDocId, $submissionDocId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $ins->execute();
            $resultId = (int) $this->pdo->lastInsertId();
        }

        return [
            'submission' => [
                'assignment_result_id' => $resultId,
                'assignment_id' => $assignmentId,
                'student_id' => $studentId,
                'completed' => true,
                'submission_link' => $submissionLink,
                'submission_document_id' => $submissionDocId,
            ],
        ];
    }

    /**
     * List student submissions and grading status for an assignment (`GET /api/v1/assignments/{id}/submissions`).
     *
     * @return array<string, mixed>
     */
    public function listAssignmentSubmissions(AuthenticatedSession $session, int $assignmentId): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $aStmt = $this->pdo->prepare(
            'SELECT assignment_id, school_id, school_div_id, COALESCE(title, "") AS title,
                    COALESCE(max_grade, 100) AS max_grade, COALESCE(passing_grade, 40) AS passing_grade, is_deleted
             FROM assignments WHERE assignment_id = :id LIMIT 1'
        );
        $aStmt->execute([':id' => $assignmentId]);
        $assignment = $aStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($assignment) || (int) ($assignment['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('Assignment not found');
        }
        if ((int) $assignment['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Assignment belongs to another school');
        }

        $scopedStudentId = $this->resolveOptionalStudentId($role, $primeId, $schoolId, $session->activeStudentId);

        $sql = 'SELECT ps.student_id, ps.roll_number,
                       TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name,
                       ar.assignment_result_id, ar.rank, ar.grade, ar.max_marks, ar.grade_label,
                       ar.completed_by_student, ar.checked_by_teacher, ar.teacher_comment,
                       ar.is_pending, ar.is_resubmission, ar.student_submission_link, ar.submission_document_id,
                       ar.date_modified
                FROM prime_students ps
                LEFT JOIN assignment_results ar
                  ON ar.assignment_id = :aid AND ar.student_id = ps.student_id AND (ar.is_deleted = "0" OR ar.is_deleted IS NULL)
                WHERE ps.school_id = :sid AND ps.school_div_id = :did AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)';
        $params = [
            ':aid' => $assignmentId,
            ':sid' => $schoolId,
            ':did' => (int) $assignment['school_div_id'],
        ];
        if ($scopedStudentId !== null) {
            $sql .= ' AND ps.student_id = :stuid';
            $params[':stuid'] = $scopedStudentId;
        }
        $sql .= ' ORDER BY COALESCE(ps.roll_number, 9999) ASC, ps.student_id ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $submissions = [];
        $counts = ['total_students' => 0, 'submitted' => 0, 'graded' => 0, 'pending_submission' => 0];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $counts['total_students']++;
            $completed = (int) ($r['completed_by_student'] ?? 0) === 1;
            $checked = (int) ($r['checked_by_teacher'] ?? 0) === 1;
            if ($completed) {
                $counts['submitted']++;
            } else {
                $counts['pending_submission']++;
            }
            if ($checked) {
                $counts['graded']++;
            }

            $status = $checked ? 'graded' : ($completed ? 'submitted' : 'not_submitted');
            if ((int) ($r['is_resubmission'] ?? 0) === 1 && !$checked) {
                $status = 'resubmission_requested';
            }

            $submissions[] = [
                'submission_id' => $r['assignment_result_id'] !== null ? (int) $r['assignment_result_id'] : null,
                'assignment_result_id' => $r['assignment_result_id'] !== null ? (int) $r['assignment_result_id'] : null,
                'assignment_id' => $assignmentId,
                'student_id' => (int) $r['student_id'],
                'student_name' => trim((string) ($r['student_name'] ?? '')),
                'roll_number' => $r['roll_number'] !== null ? (int) $r['roll_number'] : null,
                'status' => $status,
                'completed' => $completed,
                'checked' => $checked,
                'checked_by_teacher' => $checked,
                'grade' => $r['grade'] !== null ? (int) $r['grade'] : null,
                'marks_obtained' => $r['grade'] !== null ? (int) $r['grade'] : null,
                'max_marks' => $r['max_marks'] !== null ? (int) $r['max_marks'] : (int) $assignment['max_grade'],
                'grade_label' => is_string($r['grade_label'] ?? null) ? $r['grade_label'] : null,
                'rank' => $r['rank'] !== null ? (int) $r['rank'] : null,
                'teacher_feedback' => is_string($r['teacher_comment'] ?? null) ? $r['teacher_comment'] : null,
                'submission_link' => is_string($r['student_submission_link'] ?? null) ? $r['student_submission_link'] : null,
                'submission_document_id' => $r['submission_document_id'] !== null ? (int) $r['submission_document_id'] : null,
                'updated_at' => $this->formatIsoUtc(is_string($r['date_modified'] ?? null) ? $r['date_modified'] : null),
            ];
        }

        return [
            'assignment' => [
                'assignment_id' => $assignmentId,
                'title' => (string) $assignment['title'],
                'max_grade' => (int) $assignment['max_grade'],
                'passing_grade' => (int) $assignment['passing_grade'],
            ],
            'summary' => $counts,
            'submissions' => $submissions,
        ];
    }

    /**
     * Grade a student's assignment submission (`POST /api/v1/assignments/{id}/submissions/{submission_id}/grade`).
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function gradeAssignmentSubmission(
        AuthenticatedSession $session,
        int $assignmentId,
        int $submissionId,
        array $body
    ): array {
        $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();

        $aStmt = $this->pdo->prepare(
            'SELECT assignment_id, school_id, COALESCE(max_grade, 100) AS max_grade, is_deleted
             FROM assignments WHERE assignment_id = :id LIMIT 1'
        );
        $aStmt->execute([':id' => $assignmentId]);
        $assignment = $aStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($assignment) || (int) ($assignment['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('Assignment not found');
        }
        if ((int) $assignment['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Assignment belongs to another school');
        }

        $subStmt = $this->pdo->prepare(
            'SELECT assignment_result_id, student_id FROM assignment_results
             WHERE assignment_result_id = :sid AND assignment_id = :aid AND (is_deleted = "0" OR is_deleted IS NULL)
             LIMIT 1'
        );
        $subStmt->execute([':sid' => $submissionId, ':aid' => $assignmentId]);
        $subRow = $subStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($subRow)) {
            throw new NotFoundException('Assignment submission not found');
        }

        $maxMarks = $this->toPositiveInt($body['max_marks'] ?? null) ?? (int) $assignment['max_grade'];
        $marksRaw = $body['marks_obtained'] ?? ($body['grade'] ?? null);
        $marks = is_int($marksRaw) || (is_string($marksRaw) && ctype_digit($marksRaw)) ? (int) $marksRaw : -1;
        if ($marks < 0 || $marks > $maxMarks) {
            throw new ValidationException(['marks_obtained' => "marks_obtained must be an integer between 0 and {$maxMarks}"]);
        }

        $gradeLabel = is_string($body['grade_label'] ?? null) && trim($body['grade_label']) !== ''
            ? substr(trim($body['grade_label']), 0, 32)
            : $this->deriveGradeLabel($marks, $maxMarks);
        $feedback = is_string($body['teacher_feedback'] ?? ($body['teacher_comment'] ?? null))
            ? substr(trim((string) ($body['teacher_feedback'] ?? $body['teacher_comment'])), 0, 500)
            : null;
        $reqResub = !empty($body['request_resubmission']) ? 1 : 0;

        $this->pdo->prepare(
            'UPDATE assignment_results
             SET grade = :grade, max_marks = :max_m, grade_label = :glabel,
                 checked_by_teacher = 1, is_pending = 0, is_resubmission = :resub,
                 teacher_has_commented = :has_c, teacher_comment = :comm, date_modified = NOW(6)
             WHERE assignment_result_id = :id'
        )->execute([
            ':grade' => $marks,
            ':max_m' => $maxMarks,
            ':glabel' => $gradeLabel,
            ':resub' => $reqResub,
            ':has_c' => ($feedback !== null && $feedback !== '') ? 1 : 0,
            ':comm' => $feedback,
            ':id' => $submissionId,
        ]);

        // Recompute rank deterministically across graded submissions
        $rkStmt = $this->pdo->prepare(
            'SELECT assignment_result_id FROM assignment_results
             WHERE assignment_id = :aid AND checked_by_teacher = 1 AND (is_deleted = "0" OR is_deleted IS NULL)
             ORDER BY grade DESC, assignment_result_id ASC'
        );
        $rkStmt->execute([':aid' => $assignmentId]);
        $updRk = $this->pdo->prepare('UPDATE assignment_results SET `rank` = :rk WHERE assignment_result_id = :id');
        $rk = 1;
        foreach ($rkStmt->fetchAll(PDO::FETCH_COLUMN) as $rid) {
            $updRk->execute([':rk' => $rk++, ':id' => (int) $rid]);
        }

        $all = $this->listAssignmentSubmissions($session, $assignmentId);
        $graded = null;
        foreach ($all['submissions'] as $s) {
            if ($s['submission_id'] === $submissionId) {
                $graded = $s;
                break;
            }
        }

        return ['submission' => $graded];
    }

    private function deriveGradeLabel(int $marks, int $maxMarks): string
    {
        $pct = $maxMarks > 0 ? ($marks / $maxMarks) * 100.0 : 0.0;
        if ($pct >= 90.0) {
            return 'A+';
        }
        if ($pct >= 80.0) {
            return 'A';
        }
        if ($pct >= 70.0) {
            return 'B+';
        }
        if ($pct >= 60.0) {
            return 'B';
        }
        if ($pct >= 40.0) {
            return 'C';
        }
        return 'D';
    }

    /**
     * @return array<string, mixed>
     */
    public function listSessions(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $studentId = $this->resolveOptionalStudentId($role, $primeId, $schoolId, $session->activeStudentId);
        $divFilter = $studentId !== null
            ? $this->authService->assertStudentInSchool($studentId, $schoolId)['school_div_id']
            : null;

        $sql = 'SELECT ses.session_id, ses.school_id, ses.school_div_id, ses.subject_id, ses.chapter_id,
                       ses.teacher_id, ses.timetable_daily_id, ses.session_date, ses.session_number,
                       COALESCE(ses.title, "") AS title, COALESCE(ses.description, "") AS description,
                       COALESCE(ses.meeting_provider, "livekit") AS meeting_provider,
                       ses.external_meeting_url, ses.livekit_room_name,
                       COALESCE(ses.is_live, 0) AS is_live,
                       COALESCE(ses.activate_session_chat, 0) AS activate_session_chat,
                       COALESCE(ses.is_closed, 0) AS is_closed,
                       COALESCE(ses.session_chat_message_count, 0) AS session_chat_message_count,
                       COALESCE(s.subject_title, "") AS subject_title,
                       c.chapter_title,
                       COALESCE(sd.div_name, "") AS div_name
                FROM session ses
                LEFT JOIN subjects s ON s.subject_id = ses.subject_id
                LEFT JOIN chapters c ON c.chapter_id = ses.chapter_id
                LEFT JOIN school_div sd ON sd.school_div_id = ses.school_div_id
                WHERE ses.school_id = :school_id AND (ses.is_deleted = 0 OR ses.is_deleted IS NULL)';
        $params = [':school_id' => $schoolId];
        if ($divFilter !== null) {
            $sql .= ' AND ses.school_div_id = :div_id';
            $params[':div_id'] = $divFilter;
        }
        $sql .= ' ORDER BY ses.session_date DESC, ses.session_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $sessions = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $sessions[] = [
                'session_id' => (int) $r['session_id'],
                'school_id' => (int) $r['school_id'],
                'school_div_id' => (int) $r['school_div_id'],
                'div_name' => (string) $r['div_name'],
                'subject_id' => (int) $r['subject_id'],
                'subject_title' => (string) $r['subject_title'],
                'chapter_id' => $r['chapter_id'] !== null ? (int) $r['chapter_id'] : null,
                'chapter_title' => is_string($r['chapter_title'] ?? null) ? $r['chapter_title'] : null,
                'session_date' => is_string($r['session_date'] ?? null) ? $r['session_date'] : null,
                'session_number' => (int) $r['session_number'],
                'title' => (string) $r['title'],
                'description' => (string) $r['description'],
                'meeting_provider' => (string) $r['meeting_provider'],
                'external_meeting_url' => is_string($r['external_meeting_url'] ?? null) ? $r['external_meeting_url'] : null,
                'livekit_room_name' => is_string($r['livekit_room_name'] ?? null) ? $r['livekit_room_name'] : null,
                'is_live' => (int) $r['is_live'] === 1,
                'chat_active' => (int) $r['activate_session_chat'] === 1,
                'is_closed' => (int) $r['is_closed'] === 1,
                'message_count' => (int) $r['session_chat_message_count'],
            ];
        }

        return [
            'school_id' => $schoolId,
            'sessions' => $sessions,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createSession(AuthenticatedSession $session, array $body): array
    {
        $role = $session->requireTeacherOrAdmin();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $schoolDivId = $this->toPositiveInt($body['school_div_id'] ?? null);
        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
        $rawChapterId = $body['chapter_id'] ?? null;
        $chapterId = null;
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';
        $sessionDate = is_string($body['session_date'] ?? null) && trim($body['session_date']) !== ''
            ? trim($body['session_date'])
            : (new DateTimeImmutable('now', new DateTimeZone('Asia/Kolkata')))->format('Y-m-d');

        $errors = [];
        if ($schoolDivId === null) {
            $errors['school_div_id'] = 'school_div_id must be a positive integer';
        }
        if ($subjectId === null) {
            $errors['subject_id'] = 'subject_id must be a positive integer';
        }
        if ($rawChapterId !== null && $rawChapterId !== '') {
            $chapterId = $this->toPositiveInt($rawChapterId);
            if ($chapterId === null) {
                $errors['chapter_id'] = 'chapter_id must be a positive integer';
            }
        }
        if ($title === '' || strlen($title) > 255) {
            $errors['title'] = 'title must be 1..255 characters';
        }
        if (!preg_match('/^\d{4}-\d{2}-\d{2}$/', $sessionDate)) {
            $errors['session_date'] = 'session_date must be YYYY-MM-DD';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $schoolDivId */
        /** @var int $subjectId */
        $this->authService->assertDivisionInSchool($schoolDivId, $schoolId);
        $this->assertSubjectExists($subjectId);
        if ($chapterId !== null) {
            $this->assertChapterMatchesSchoolAndSubject($chapterId, $schoolId, $subjectId);
        }
        $teacherId = $this->resolveSchoolTeacherId($schoolId, $role === 'teacher' ? $actorEntityId : null);

        $ttDailyId = $this->resolveOrCreateTimetableDailyId($schoolId, $schoolDivId, $sessionDate, $subjectId, $teacherId, $primeId);

        $cntStmt = $this->pdo->prepare(
            'SELECT COALESCE(MAX(session_number), 0) + 1 FROM session WHERE school_id = :school_id AND school_div_id = :div_id AND subject_id = :subject_id'
        );
        $cntStmt->execute([':school_id' => $schoolId, ':div_id' => $schoolDivId, ':subject_id' => $subjectId]);
        $sessionNum = (int) $cntStmt->fetchColumn();

        $meetingProvider = is_string($body['meeting_provider'] ?? null) ? strtolower(trim($body['meeting_provider'])) : 'livekit';
        if (!in_array($meetingProvider, ['livekit', 'external_meet', 'external_zoom', 'external_jitsi'], true)) {
            throw new ValidationException(['meeting_provider' => 'meeting_provider must be livekit, external_meet, external_zoom, or external_jitsi']);
        }
        $externalUrl = is_string($body['external_meeting_url'] ?? null) && trim($body['external_meeting_url']) !== ''
            ? trim($body['external_meeting_url'])
            : null;
        $livekitRoom = is_string($body['livekit_room_name'] ?? null) && trim($body['livekit_room_name']) !== ''
            ? trim($body['livekit_room_name'])
            : "aya-s{$schoolId}-div{$schoolDivId}-" . bin2hex(random_bytes(3));
        $isLive = !empty($body['is_live']) ? 1 : 0;
        $chatActive = array_key_exists('chat_active', $body) ? ((bool) $body['chat_active'] ? 1 : 0) : 0;

        $ins = $this->pdo->prepare(
            'INSERT INTO session
                (session_chat_message_count, session_date, session_number, title, description,
                 school_id, school_div_id, subject_id, chapter_id, teacher_id, timetable_daily_id,
                 is_closed, session_created, activate_session_chat, session_chat_room,
                 meeting_provider, external_meeting_url, livekit_room_name, is_live,
                 is_deleted, date_created, date_modified)
             VALUES
                (0, :sdate, :snum, :title, :desc,
                 :school_id, :div_id, :subject_id, :chapter_id, :teacher_id, :ttd_id,
                 0, 1, :chat_active, :room,
                 :mprov, :eurl, :room2, :is_live,
                 0, NOW(6), NOW(6))'
        );
        $ins->bindValue(':sdate', $sessionDate, PDO::PARAM_STR);
        $ins->bindValue(':snum', $sessionNum, PDO::PARAM_INT);
        $ins->bindValue(':title', $title, PDO::PARAM_STR);
        $ins->bindValue(':desc', $description, PDO::PARAM_STR);
        $ins->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':div_id', $schoolDivId, PDO::PARAM_INT);
        $ins->bindValue(':subject_id', $subjectId, PDO::PARAM_INT);
        $ins->bindValue(':chapter_id', $chapterId, $chapterId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':teacher_id', $teacherId, PDO::PARAM_INT);
        $ins->bindValue(':ttd_id', $ttDailyId, PDO::PARAM_INT);
        $ins->bindValue(':chat_active', $chatActive, PDO::PARAM_INT);
        $ins->bindValue(':room', $livekitRoom, PDO::PARAM_STR);
        $ins->bindValue(':mprov', $meetingProvider, PDO::PARAM_STR);
        $ins->bindValue(':eurl', $externalUrl, $externalUrl === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':room2', $livekitRoom, PDO::PARAM_STR);
        $ins->bindValue(':is_live', $isLive, PDO::PARAM_INT);
        $ins->execute();
        $sessionId = (int) $this->pdo->lastInsertId();

        $list = $this->listSessions($session);
        $created = null;
        foreach ($list['sessions'] as $s) {
            if ((int) $s['session_id'] === $sessionId) {
                $created = $s;
                break;
            }
        }

        return ['session' => $created];
    }

    /**
     * @return array<string, mixed>
     */
    public function listLibrary(
        AuthenticatedSession $session,
        ?string $type,
        ?string $query,
        ?bool $kidFriendlyOnly = null
    ): array {
        $schoolId = $session->requireSchoolId();
        if ($session->activeRole === 'junior_kids') {
            $kidFriendlyOnly = true;
        }

        if ($type !== null && !in_array($type, ['book', 'video', 'app', 'game'], true)) {
            throw new ValidationException(['type' => 'type must be book, video, app, or game']);
        }

        $items = [];
        $like = $query !== null ? ('%' . str_replace(['\\', '%', '_'], ['\\\\', '\\%', '\\_'], $query) . '%') : null;

        $configs = [
            ['book', 'library_books', 'library_book_id', 'book_link', 'number_of_pages', ' pages'],
            ['video', 'library_videos', 'library_video_id', 'video_link', 'duration', ''],
            ['app', 'library_apps', 'library_app_id', 'app_link', 'rating', 'Rating '],
            ['game', 'library_games', 'library_game_id', 'game_link', 'rating', 'Rating '],
        ];

        foreach ($configs as [$itemType, $table, $pk, $urlCol, $metaCol, $affix]) {
            if ($type !== null && $type !== $itemType) {
                continue;
            }
            $sql = "SELECT t.`{$pk}` AS id, t.subject_id, COALESCE(t.title, '') AS title,
                           COALESCE(t.description, '') AS description, COALESCE(t.author, '') AS author,
                           t.`{$urlCol}` AS url, t.document_id, t.`{$metaCol}` AS meta,
                           COALESCE(t.kid_friendly, 1) AS kid_friendly, COALESCE(t.is_public, 1) AS is_public,
                           COALESCE(s.subject_title, '') AS subject_title
                    FROM `{$table}` t
                    LEFT JOIN subjects s ON s.subject_id = t.subject_id
                    WHERE t.school_id = :school_id AND (t.is_deleted = 0 OR t.is_deleted IS NULL)";
            $params = [':school_id' => $schoolId];
            if ($kidFriendlyOnly === true) {
                $sql .= ' AND COALESCE(t.kid_friendly, 1) = 1';
            } elseif ($kidFriendlyOnly === false) {
                $sql .= ' AND COALESCE(t.kid_friendly, 1) = 0';
            }
            if ($like !== null) {
                $sql .= ' AND (t.title LIKE :q1 OR t.description LIKE :q2)';
                $params[':q1'] = $like;
                $params[':q2'] = $like;
            }
            $st = $this->pdo->prepare($sql);
            $st->execute($params);
            foreach ($st->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $rawMeta = is_string($r['meta'] ?? null) && $r['meta'] !== '' ? $r['meta'] : null;
                $formattedMeta = $rawMeta !== null
                    ? ($itemType === 'book' ? ($rawMeta . $affix) : ($affix . $rawMeta))
                    : null;
                $items[] = [
                    'item_id' => (int) $r['id'],
                    'type' => $itemType,
                    'subject_id' => (int) $r['subject_id'],
                    'subject_title' => (string) $r['subject_title'],
                    'title' => (string) $r['title'],
                    'description' => (string) $r['description'],
                    'author' => (string) $r['author'],
                    'url' => is_string($r['url'] ?? null) ? $r['url'] : null,
                    'document_id' => $r['document_id'] !== null ? (int) $r['document_id'] : null,
                    'meta' => $formattedMeta,
                    'kid_friendly' => (int) $r['kid_friendly'] === 1,
                    'is_public' => (int) $r['is_public'] === 1,
                ];
            }
        }

        return [
            'school_id' => $schoolId,
            'items' => $items,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listQuizzes(AuthenticatedSession $session, ?int $subjectId = null, ?int $chapterId = null): array
    {
        $schoolId = $session->requireSchoolId();
        $hideAnswers = $session->isStudentLike();

        $qzSql = 'SELECT aq.quiz_id, aq.school_id, aq.subject_id, aq.chapter_id, aq.school_div_id,
                         aq.title, aq.description, aq.time_limit_seconds, aq.total_points, aq.is_published,
                         COALESCE(s.subject_title, "") AS subject_title,
                         COALESCE(c.chapter_title, "") AS chapter_title,
                         (SELECT COUNT(*) FROM quiz_database qd WHERE qd.quiz_id = aq.quiz_id AND (qd.is_deleted = 0 OR qd.is_deleted IS NULL)) AS question_count
                  FROM aya_quizzes aq
                  LEFT JOIN subjects s ON s.subject_id = aq.subject_id
                  LEFT JOIN chapters c ON c.chapter_id = aq.chapter_id
                  WHERE aq.school_id = :sid AND aq.is_deleted = 0';
        $qzParams = [':sid' => $schoolId];
        if ($hideAnswers) {
            $qzSql .= ' AND aq.is_published = 1';
        }
        if ($subjectId !== null) {
            $qzSql .= ' AND aq.subject_id = :sub';
            $qzParams[':sub'] = $subjectId;
        }
        if ($chapterId !== null) {
            $qzSql .= ' AND aq.chapter_id = :chap';
            $qzParams[':chap'] = $chapterId;
        }
        $qzSql .= ' ORDER BY aq.quiz_id DESC';
        $qzSt = $this->pdo->prepare($qzSql);
        $qzSt->execute($qzParams);

        $quizzes = [];
        foreach ($qzSt->fetchAll(PDO::FETCH_ASSOC) as $qz) {
            $quizzes[] = [
                'quiz_id' => (int) $qz['quiz_id'],
                'school_id' => (int) $qz['school_id'],
                'subject_id' => (int) $qz['subject_id'],
                'subject_title' => (string) $qz['subject_title'],
                'chapter_id' => (int) $qz['chapter_id'],
                'chapter_title' => (string) $qz['chapter_title'],
                'school_div_id' => $qz['school_div_id'] !== null ? (int) $qz['school_div_id'] : null,
                'title' => (string) $qz['title'],
                'description' => is_string($qz['description'] ?? null) ? $qz['description'] : '',
                'time_limit_seconds' => (int) $qz['time_limit_seconds'],
                'total_points' => (int) $qz['total_points'],
                'question_count' => (int) $qz['question_count'],
                'is_published' => (int) $qz['is_published'] === 1,
            ];
        }

        $qSql = 'SELECT q.quiz_database_id, q.quiz_id, q.subject_id, q.chapter_id, COALESCE(q.question, "") AS question,
                        q.option_a, q.option_b, q.option_c, q.option_d,
                        q.option_a_is_answer, q.option_b_is_answer, q.option_c_is_answer, q.option_d_is_answer,
                        q.difficulty, COALESCE(q.time_limit_seconds, 30) AS time_limit_seconds,
                        COALESCE(q.points, 10) AS points, q.explanation,
                        q.used_count, q.correctly_answered_count,
                        COALESCE(s.subject_title, "") AS subject_title,
                        COALESCE(c.chapter_title, "") AS chapter_title
                 FROM quiz_database q
                 INNER JOIN subjects s ON s.subject_id = q.subject_id
                 INNER JOIN chapters c ON c.chapter_id = q.chapter_id
                 LEFT JOIN prime_users pu ON pu.user_prime_id = c.created_by_user_prime_id
                 WHERE COALESCE(q.school_id, pu.school_id) = :school_id AND (q.is_deleted = 0 OR q.is_deleted IS NULL)';
        $qParams = [':school_id' => $schoolId];
        if ($subjectId !== null) {
            $qSql .= ' AND q.subject_id = :sub';
            $qParams[':sub'] = $subjectId;
        }
        if ($chapterId !== null) {
            $qSql .= ' AND q.chapter_id = :chap';
            $qParams[':chap'] = $chapterId;
        }
        $qSql .= ' ORDER BY q.quiz_database_id ASC';
        $qStmt = $this->pdo->prepare($qSql);
        $qStmt->execute($qParams);

        $questions = [];
        foreach ($qStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $item = [
                'quiz_database_id' => (int) $r['quiz_database_id'],
                'quiz_id' => $r['quiz_id'] !== null ? (int) $r['quiz_id'] : null,
                'subject_id' => (int) $r['subject_id'],
                'subject_title' => (string) $r['subject_title'],
                'chapter_id' => (int) $r['chapter_id'],
                'chapter_title' => (string) $r['chapter_title'],
                'question' => (string) $r['question'],
                'options' => [
                    'a' => (string) ($r['option_a'] ?? ''),
                    'b' => (string) ($r['option_b'] ?? ''),
                    'c' => (string) ($r['option_c'] ?? ''),
                    'd' => (string) ($r['option_d'] ?? ''),
                ],
                'difficulty' => (int) ($r['difficulty'] ?? 1),
                'time_limit_seconds' => (int) $r['time_limit_seconds'],
                'points' => (int) $r['points'],
                'used_count' => (int) ($r['used_count'] ?? 0),
                'correctly_answered_count' => (int) ($r['correctly_answered_count'] ?? 0),
            ];
            if (!$hideAnswers) {
                $corr = 'a';
                foreach (['a', 'b', 'c', 'd'] as $opt) {
                    if ((int) ($r['option_' . $opt . '_is_answer'] ?? 0) === 1) {
                        $corr = $opt;
                        break;
                    }
                }
                $item['correct_choice'] = $corr;
                $item['explanation'] = is_string($r['explanation'] ?? null) ? $r['explanation'] : null;
            }
            $questions[] = $item;
        }

        $lbStmt = $this->pdo->prepare(
            'SELECT qol.student_id, COALESCE(qol.points, 0) AS points,
                    TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
             FROM quiz_overall_leaderboard qol
             INNER JOIN prime_students ps ON ps.student_id = qol.student_id
             WHERE ps.school_id = :school_id AND (qol.is_deleted = 0 OR qol.is_deleted IS NULL)
             ORDER BY qol.points DESC, qol.student_id ASC'
        );
        $lbStmt->execute([':school_id' => $schoolId]);
        $leaderboard = [];
        $rank = 1;
        foreach ($lbStmt->fetchAll(PDO::FETCH_ASSOC) as $lr) {
            $leaderboard[] = [
                'rank' => $rank++,
                'student_id' => (int) $lr['student_id'],
                'student_name' => trim((string) ($lr['student_name'] ?? '')),
                'points' => (int) $lr['points'],
            ];
        }

        return [
            'school_id' => $schoolId,
            'quizzes' => $quizzes,
            'questions' => $questions,
            'leaderboard' => $leaderboard,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function attemptQuiz(AuthenticatedSession $session, int $quizId, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $selected = is_string($body['selected_option'] ?? null) ? strtolower(trim($body['selected_option'])) : '';
        if (!in_array($selected, ['a', 'b', 'c', 'd'], true)) {
            throw new ValidationException(['selected_option' => 'selected_option must be a, b, c, or d']);
        }

        $stmt = $this->pdo->prepare(
            'SELECT q.quiz_database_id, q.option_a_is_answer, q.option_b_is_answer, q.option_c_is_answer, q.option_d_is_answer,
                    q.is_deleted, pu.school_id
             FROM quiz_database q
             INNER JOIN chapters c ON c.chapter_id = q.chapter_id
             INNER JOIN prime_users pu ON pu.user_prime_id = c.created_by_user_prime_id
             WHERE q.quiz_database_id = :id LIMIT 1'
        );
        $stmt->execute([':id' => $quizId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($row) || (int) ($row['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('Quiz question not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Quiz question belongs to another school');
        }

        $correctOption = 'a';
        foreach (['a', 'b', 'c', 'd'] as $opt) {
            if ((int) ($row['option_' . $opt . '_is_answer'] ?? 0) === 1) {
                $correctOption = $opt;
                break;
            }
        }
        $isCorrect = $selected === $correctOption;
        $pointsAwarded = $isCorrect ? 10 : 0;

        $this->pdo->prepare(
            'UPDATE quiz_database
             SET used_count = COALESCE(used_count, 0) + 1,
                 correctly_answered_count = COALESCE(correctly_answered_count, 0) + :inc,
                 date_modified = NOW(6)
             WHERE quiz_database_id = :id'
        )->execute([':inc' => $isCorrect ? 1 : 0, ':id' => $quizId]);

        if ($isCorrect && $role === 'student') {
            $studentId = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($studentId !== null) {
                $this->pdo->prepare(
                    'UPDATE quiz_overall_leaderboard SET points = COALESCE(points, 0) + :pts, date_modified = NOW(6)
                     WHERE student_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)'
                )->execute([':pts' => $pointsAwarded, ':sid' => $studentId]);
            }
        }

        return [
            'quiz_database_id' => $quizId,
            'selected_option' => $selected,
            'correct_option' => $correctOption,
            'is_correct' => $isCorrect,
            'points_awarded' => $pointsAwarded,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listConversations(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();

        $gStmt = $this->pdo->prepare(
            'SELECT cg.conversation_game_id, cg.school_id, cg.title, cg.is_closed, cg.created_by_user_prime_id, cg.date_created
             FROM conversation_games cg
             WHERE cg.school_id = :school_id AND cg.is_deleted = 0
             ORDER BY cg.conversation_game_id DESC'
        );
        $gStmt->execute([':school_id' => $schoolId]);
        $games = [];
        foreach ($gStmt->fetchAll(PDO::FETCH_ASSOC) as $g) {
            $gid = (int) $g['conversation_game_id'];
            $pStmt = $this->pdo->prepare(
                'SELECT cp.conversation_player_id, cp.user_prime_id, cp.user_sub_account_type, cp.points, cp.is_creator,
                        TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS full_name
                 FROM conversation_players cp
                 INNER JOIN prime_users pu ON pu.user_prime_id = cp.user_prime_id
                 WHERE cp.conversation_game_id = :gid AND cp.is_deleted = 0
                 ORDER BY cp.points DESC, cp.conversation_player_id ASC'
            );
            $pStmt->execute([':gid' => $gid]);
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

            $games[] = [
                'conversation_game_id' => $gid,
                'school_id' => (int) $g['school_id'],
                'title' => (string) $g['title'],
                'is_closed' => (int) $g['is_closed'] === 1,
                'created_at' => $this->formatIsoUtc(is_string($g['date_created'] ?? null) ? $g['date_created'] : null),
                'players' => $players,
            ];
        }

        $qStmt = $this->pdo->prepare(
            'SELECT conversation_question_id, type, word, used_count
             FROM conversation_questions
             WHERE (school_id = :school_id OR school_id IS NULL) AND is_deleted = 0
             ORDER BY conversation_question_id ASC'
        );
        $qStmt->execute([':school_id' => $schoolId]);
        $words = [];
        foreach ($qStmt->fetchAll(PDO::FETCH_ASSOC) as $w) {
            $words[] = [
                'conversation_question_id' => (int) $w['conversation_question_id'],
                'type' => (string) $w['type'],
                'word' => (string) $w['word'],
                'used_count' => (int) $w['used_count'],
            ];
        }

        return [
            'school_id' => $schoolId,
            'games' => $games,
            'word_bank' => $words,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createConversation(AuthenticatedSession $session, array $body): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        if ($title === '' || strlen($title) > 255) {
            throw new ValidationException(['title' => 'title must be 1..255 characters']);
        }

        $this->pdo->beginTransaction();
        try {
            $insGame = $this->pdo->prepare(
                'INSERT INTO conversation_games
                    (school_id, title, is_closed, is_deleted, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type, date_created, date_modified)
                 VALUES
                    (:school_id, :title, 0, 0, :prime_id, :account_id, :role, NOW(6), NOW(6))'
            );
            $insGame->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
            $insGame->bindValue(':title', $title, PDO::PARAM_STR);
            $insGame->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
            $insGame->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insGame->bindValue(':role', $role, PDO::PARAM_STR);
            $insGame->execute();
            $gameId = (int) $this->pdo->lastInsertId();

            $insPlayer = $this->pdo->prepare(
                'INSERT INTO conversation_players
                    (conversation_game_id, user_prime_id, user_account_id, user_sub_account_type, points, is_creator, is_deleted, date_created)
                 VALUES
                    (:gid, :prime_id, :account_id, :role, 0, 1, 0, NOW(6))'
            );
            $insPlayer->bindValue(':gid', $gameId, PDO::PARAM_INT);
            $insPlayer->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
            $insPlayer->bindValue(':account_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insPlayer->bindValue(':role', $role, PDO::PARAM_STR);
            $insPlayer->execute();

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        $list = $this->listConversations($session);
        $created = null;
        foreach ($list['games'] as $g) {
            if ((int) $g['conversation_game_id'] === $gameId) {
                $created = $g;
                break;
            }
        }

        return ['game' => $created];
    }

    /**
     * @return array<string, mixed>
     */
    public function listFlashcards(
        AuthenticatedSession $session,
        ?int $subjectId = null,
        ?int $chapterId = null,
        bool $favoritesOnly = false
    ): array {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $sql = 'SELECT r.review_id, r.chapter_id, r.subject_id,
                       COALESCE(r.question_text, "") AS question_text,
                       COALESCE(r.answer_text, "") AS answer_text,
                       r.hint,
                       COALESCE(r.fav_count, 0) AS fav_count,
                       COALESCE(s.subject_title, "") AS subject_title,
                       COALESCE(c.chapter_title, "") AS chapter_title,
                       rf.review_favorite_id
                FROM review r
                INNER JOIN prime_users pu ON pu.user_prime_id = r.created_by_user_prime_id
                LEFT JOIN subjects s ON s.subject_id = r.subject_id
                LEFT JOIN chapters c ON c.chapter_id = r.chapter_id
                LEFT JOIN review_favorites rf
                  ON rf.review_id = r.review_id AND rf.user_prime_id = :prime_id AND (rf.is_deleted = 0 OR rf.is_deleted IS NULL)
                WHERE COALESCE(r.school_id, pu.school_id) = :school_id AND (r.is_deleted = 0 OR r.is_deleted IS NULL)';
        $params = [':school_id' => $schoolId, ':prime_id' => $primeId];
        if ($subjectId !== null) {
            $sql .= ' AND r.subject_id = :sub';
            $params[':sub'] = $subjectId;
        }
        if ($chapterId !== null) {
            $sql .= ' AND r.chapter_id = :chap';
            $params[':chap'] = $chapterId;
        }
        if ($favoritesOnly) {
            $sql .= ' AND rf.review_favorite_id IS NOT NULL';
        }
        $sql .= ' ORDER BY r.review_id ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $flashcards = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $flashcards[] = [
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

        return [
            'school_id' => $schoolId,
            'flashcards' => $flashcards,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listLessonPlans(AuthenticatedSession $session, ?int $subjectId = null, ?int $chapterId = null): array
    {
        $schoolId = $session->requireSchoolId();

        $sql = 'SELECT lp.lesson_plan_id, lp.title, lp.subject_id, lp.chapter_id, lp.school_id, lp.is_public,
                       COALESCE(s.subject_title, "") AS subject_title,
                       COALESCE(c.chapter_title, "") AS chapter_title
                FROM lesson_plans lp
                LEFT JOIN subjects s ON s.subject_id = lp.subject_id
                LEFT JOIN chapters c ON c.chapter_id = lp.chapter_id
                WHERE lp.school_id = :school_id AND (lp.is_deleted = 0 OR lp.is_deleted IS NULL)';
        $params = [':school_id' => $schoolId];
        if ($subjectId !== null) {
            $sql .= ' AND lp.subject_id = :sub';
            $params[':sub'] = $subjectId;
        }
        if ($chapterId !== null) {
            $sql .= ' AND lp.chapter_id = :chap';
            $params[':chap'] = $chapterId;
        }
        $sql .= ' ORDER BY lp.lesson_plan_id DESC';
        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $plans = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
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

            $plans[] = [
                'lesson_plan_id' => $pid,
                'school_id' => (int) $r['school_id'],
                'title' => (string) ($r['title'] ?? ''),
                'subject_id' => (int) $r['subject_id'],
                'subject_title' => (string) $r['subject_title'],
                'chapter_id' => (int) $r['chapter_id'],
                'chapter_title' => (string) $r['chapter_title'],
                'is_public' => (int) ($r['is_public'] ?? 0) === 1,
                'page_count' => count($pages),
                'pages' => $pages,
            ];
        }

        return [
            'school_id' => $schoolId,
            'lesson_plans' => $plans,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listAchievements(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $studentId = $this->resolveOptionalStudentId($role, $primeId, $schoolId, $session->activeStudentId);

        $sql = 'SELECT a.achievement_id, a.school_id, a.school_class_id, a.school_div_id,
                       COALESCE(a.type, "") AS type, COALESCE(a.title, "") AS title,
                       COALESCE(a.description, "") AS description, COALESCE(a.points, 0) AS points,
                       a.achievement_abb, COALESCE(a.is_awarded, 0) AS is_awarded,
                       ast.student_id,
                       TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
                FROM achievements a
                LEFT JOIN achievement_students ast
                  ON ast.achievement_id = a.achievement_id AND (ast.is_deleted = 0 OR ast.is_deleted IS NULL)
                LEFT JOIN prime_students ps ON ps.student_id = ast.student_id
                WHERE a.school_id = :school_id AND (a.is_deleted = 0 OR a.is_deleted IS NULL)';
        $params = [':school_id' => $schoolId];
        if ($studentId !== null) {
            $sql .= ' AND ast.student_id = :student_id';
            $params[':student_id'] = $studentId;
        }
        $sql .= ' ORDER BY a.achievement_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $achievements = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $achievements[] = [
                'achievement_id' => (int) $r['achievement_id'],
                'school_id' => (int) $r['school_id'],
                'school_class_id' => (int) $r['school_class_id'],
                'school_div_id' => (int) $r['school_div_id'],
                'type' => (string) $r['type'],
                'title' => (string) $r['title'],
                'description' => (string) $r['description'],
                'points' => (int) $r['points'],
                'abb' => is_string($r['achievement_abb'] ?? null) ? $r['achievement_abb'] : null,
                'is_awarded' => (int) $r['is_awarded'] === 1,
                'student_id' => $r['student_id'] !== null ? (int) $r['student_id'] : null,
                'student_name' => trim((string) ($r['student_name'] ?? '')) ?: null,
            ];
        }

        return [
            'school_id' => $schoolId,
            'achievements' => $achievements,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchFeedbackOrFail(int $feedbackId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT feedback_id, school_id, school_class_id, school_div_id, subject_id, teacher_id, is_deleted
             FROM feedback WHERE feedback_id = :id LIMIT 1'
        );
        $stmt->execute([':id' => $feedbackId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($row) || (int) ($row['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('Feedback session not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Feedback session belongs to another school');
        }
        return $row;
    }

    /**
     * @param array<string, mixed> $fb
     */
    private function assertTeacherOwnsFeedbackIfTeacher(string $role, int $primeId, int $schoolId, array $fb): void
    {
        if ($role !== 'teacher') {
            return;
        }
        $ownerTeacherId = isset($fb['teacher_id']) ? (int) $fb['teacher_id'] : null;
        if ($ownerTeacherId === null || $ownerTeacherId <= 0) {
            return;
        }
        $actorTeacherId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);
        if ($actorTeacherId === null || $actorTeacherId !== $ownerTeacherId) {
            throw new ForbiddenException('forbidden_role', 'Teachers can only access doubts for their own sessions');
        }
    }

    private function isUserInDoubtThread(int $chatId, int $primeId): bool
    {
        $stmt = $this->pdo->prepare(
            'SELECT feedback_chat_user_id FROM feedback_chat_users
             WHERE feedback_doubt_chat_id = :cid AND user_prime_id = :pid LIMIT 1'
        );
        $stmt->execute([':cid' => $chatId, ':pid' => $primeId]);
        return $stmt->fetchColumn() !== false;
    }

    private function resolveOptionalStudentId(string $role, int $primeId, int $schoolId, ?int $activeStudentId): ?int
    {
        if ($role === 'student') {
            $ownId = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($ownId === null) {
                throw new ForbiddenException('forbidden_role', 'Student profile not found for active school');
            }
            return $ownId;
        }
        if ($role === 'guardian') {
            $target = $activeStudentId;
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
        return null;
    }

    private function resolveScopedStudentIdForWrite(
        string $role,
        int $primeId,
        int $schoolId,
        ?int $activeStudentId,
        ?int $requestedStudentId
    ): int {
        if ($role === 'student') {
            $ownId = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($ownId === null) {
                throw new ForbiddenException('forbidden_role', 'Student profile not found');
            }
            if ($requestedStudentId !== null && $requestedStudentId !== $ownId) {
                throw new ForbiddenException('forbidden_child_link', 'Students may only submit for themselves');
            }
            return $ownId;
        }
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

    private function resolveOrCreateTimetableDailyId(
        int $schoolId,
        int $schoolDivId,
        string $date,
        int $subjectId,
        int $teacherId,
        int $primeId
    ): int {
        $findTt = $this->pdo->prepare(
            'SELECT timetable_id FROM timetable WHERE school_id = :school_id AND school_div_id = :div_id AND timetable_date = :tdate LIMIT 1'
        );
        $findTt->execute([':school_id' => $schoolId, ':div_id' => $schoolDivId, ':tdate' => $date]);
        $ttId = $findTt->fetchColumn();
        if ($ttId === false) {
            $this->pdo->prepare(
                'INSERT INTO timetable (school_id, school_div_id, is_set_by_user, number_of_lectures, timetable_date, start_time, end_time, has_started, is_holiday, daily_notification_sent, date_created, date_modified)
                 VALUES (:school_id, :div_id, 0, 1, :tdate, :ts, :te, 1, 0, 0, NOW(6), NOW(6))'
            )->execute([
                ':school_id' => $schoolId,
                ':div_id' => $schoolDivId,
                ':tdate' => $date,
                ':ts' => $date . ' 08:30:00.000000',
                ':te' => $date . ' 14:30:00.000000',
            ]);
            $ttId = (int) $this->pdo->lastInsertId();
        } else {
            $ttId = (int) $ttId;
        }

        $findDaily = $this->pdo->prepare(
            'SELECT timetable_daily_id FROM timetable_daily
             WHERE timetable_id = :tt_id AND school_id = :school_id AND subject_id = :subject_id AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $findDaily->execute([':tt_id' => $ttId, ':school_id' => $schoolId, ':subject_id' => $subjectId]);
        $ttdId = $findDaily->fetchColumn();
        if ($ttdId !== false) {
            return (int) $ttdId;
        }

        $this->pdo->prepare(
            'INSERT INTO timetable_daily
                (period_number, start_time, end_time, school_id, timetable_id, subject_id, teacher_id, auto_set, is_break, is_deleted, is_over, is_in_process, lecture_notification_sent, created_by_user_prime_id, date_created, date_modified)
             VALUES
                (1, :ts, :te, :school_id, :tt_id, :subject_id, :teacher_id, 1, 0, 0, 0, 1, 0, :prime_id, NOW(6), NOW(6))'
        )->execute([
            ':ts' => $date . ' 08:30:00.000000',
            ':te' => $date . ' 09:15:00.000000',
            ':school_id' => $schoolId,
            ':tt_id' => $ttId,
            ':subject_id' => $subjectId,
            ':teacher_id' => $teacherId,
            ':prime_id' => $primeId,
        ]);

        return (int) $this->pdo->lastInsertId();
    }

    private function parseDateTime(string $raw): ?DateTimeImmutable
    {
        if ($raw === '') {
            return null;
        }
        try {
            return new DateTimeImmutable($raw, new DateTimeZone('UTC'));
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
