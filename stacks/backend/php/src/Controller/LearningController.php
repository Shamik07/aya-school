<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Exception\ValidationException;
use Aya\Http\JsonResponse;
use Aya\Http\RequestHelper;
use Aya\Service\InteractiveLearningService;
use Aya\Service\LearningService;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;

final class LearningController
{
    public function __construct(
        private readonly LearningService $learningService,
        private readonly InteractiveLearningService $interactiveService
    ) {
    }

    // -------------------------------------------------------------------------
    // Feedback & Doubts (S2.9)
    // -------------------------------------------------------------------------

    public function listFeedback(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->learningService->listFeedback($session));
    }

    public function submitFeedback(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->learningService->submitFeedback($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function listFeedbackDoubts(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $feedbackId = RequestHelper::requirePositiveIntArg($args, 'id');
        return JsonResponse::ok($response, $this->learningService->listFeedbackDoubts($session, $feedbackId));
    }

    /**
     * @param array<string, string> $args
     */
    public function createFeedbackDoubt(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $feedbackId = RequestHelper::requirePositiveIntArg($args, 'id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->learningService->createFeedbackDoubt($session, $feedbackId, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function resolveFeedbackDoubt(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $feedbackId = RequestHelper::requirePositiveIntArg($args, 'id');
        $doubtId = RequestHelper::requirePositiveIntArg($args, 'doubt_id');
        $body = $this->optionalJsonBody($request);
        return JsonResponse::ok($response, $this->learningService->resolveFeedbackDoubt($session, $feedbackId, $doubtId, $body));
    }

    // -------------------------------------------------------------------------
    // Assignments & Per-Student Grading (S2.9)
    // -------------------------------------------------------------------------

    public function listAssignments(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->learningService->listAssignments($session));
    }

    public function createAssignment(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->learningService->createAssignment($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function submitAssignment(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $assignmentId = RequestHelper::requirePositiveIntArg($args, 'id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->learningService->submitAssignment($session, $assignmentId, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function listAssignmentSubmissions(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $assignmentId = RequestHelper::requirePositiveIntArg($args, 'id');
        return JsonResponse::ok($response, $this->learningService->listAssignmentSubmissions($session, $assignmentId));
    }

    /**
     * @param array<string, string> $args
     */
    public function gradeAssignmentSubmission(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $assignmentId = RequestHelper::requirePositiveIntArg($args, 'id');
        $submissionId = RequestHelper::requirePositiveIntArg($args, 'submission_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->learningService->gradeAssignmentSubmission($session, $assignmentId, $submissionId, $body));
    }

    // -------------------------------------------------------------------------
    // Live Classrooms (`LiveKit` + External Links) & Session Chat (S2.6)
    // -------------------------------------------------------------------------

    public function listSessions(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->learningService->listSessions($session));
    }

    public function createSession(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->learningService->createSession($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateSession(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $sessionId = RequestHelper::requirePositiveIntArg($args, 'id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->interactiveService->updateSession($session, $sessionId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function mintLivekitToken(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $sessionId = RequestHelper::requirePositiveIntArg($args, 'id');
        return JsonResponse::ok($response, $this->interactiveService->mintLivekitToken($session, $sessionId));
    }

    /**
     * @param array<string, string> $args
     */
    public function listSessionMessages(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $sessionId = RequestHelper::requirePositiveIntArg($args, 'id');
        $afterId = RequestHelper::optionalPositiveIntQuery($request, 'after_id');
        return JsonResponse::ok($response, $this->interactiveService->listSessionMessages($session, $sessionId, $afterId));
    }

    /**
     * @param array<string, string> $args
     */
    public function postSessionMessage(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $sessionId = RequestHelper::requirePositiveIntArg($args, 'id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->interactiveService->postSessionMessage($session, $sessionId, $body), 201);
    }

    // -------------------------------------------------------------------------
    // 4-Tab Digital Library & Content CMS (S2.5)
    // -------------------------------------------------------------------------

    public function listLibrary(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $type = RequestHelper::optionalStringQuery($request, 'type');
        $query = RequestHelper::optionalStringQuery($request, 'q');
        $queryParams = $request->getQueryParams();
        $kidFriendly = array_key_exists('kid_friendly', $queryParams)
            ? RequestHelper::optionalBoolQuery($request, 'kid_friendly')
            : null;
        return JsonResponse::ok($response, $this->learningService->listLibrary($session, $type, $query, $kidFriendly));
    }

    public function createLibraryItem(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->interactiveService->createLibraryItem($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateLibraryItem(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $itemId = RequestHelper::optionalPositiveIntArg($args, 'item_id')
            ?? $this->requireBodyId($body, 'item_id');
        $queryType = RequestHelper::optionalStringQuery($request, 'type');
        return JsonResponse::ok($response, $this->interactiveService->updateLibraryItem($session, $itemId, $body, $queryType));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteLibraryItem(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $itemId = RequestHelper::optionalPositiveIntArg($args, 'item_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'item_id')
            ?? $this->requireBodyId($body, 'item_id');
        $queryType = RequestHelper::optionalStringQuery($request, 'type');
        return JsonResponse::ok($response, $this->interactiveService->deleteLibraryItem($session, $itemId, $queryType, $body));
    }

    // -------------------------------------------------------------------------
    // Interactive Quiz Engine & Leaderboard (S2.1)
    // -------------------------------------------------------------------------

    public function listQuizzes(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $subjectId = RequestHelper::optionalPositiveIntQuery($request, 'subject_id');
        $chapterId = RequestHelper::optionalPositiveIntQuery($request, 'chapter_id');
        return JsonResponse::ok($response, $this->learningService->listQuizzes($session, $subjectId, $chapterId));
    }

    public function createQuiz(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->interactiveService->createQuiz($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function getQuiz(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $quizId = RequestHelper::requirePositiveIntArg($args, 'id');
        return JsonResponse::ok($response, $this->interactiveService->getQuiz($session, $quizId));
    }

    /**
     * @param array<string, string> $args
     */
    public function updateQuiz(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $quizId = RequestHelper::requirePositiveIntArg($args, 'id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->interactiveService->updateQuiz($session, $quizId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteQuiz(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $quizId = RequestHelper::requirePositiveIntArg($args, 'id');
        return JsonResponse::ok($response, $this->interactiveService->deleteQuiz($session, $quizId));
    }

    /**
     * @param array<string, string> $args
     */
    public function attemptQuiz(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $quizId = RequestHelper::requirePositiveIntArg($args, 'id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->interactiveService->submitQuizAttempt($session, $quizId, $body));
    }

    public function quizLeaderboard(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $subjectId = RequestHelper::optionalPositiveIntQuery($request, 'subject_id');
        $chapterId = RequestHelper::optionalPositiveIntQuery($request, 'chapter_id');
        $divId = RequestHelper::optionalPositiveIntQuery($request, 'school_div_id');
        return JsonResponse::ok($response, $this->interactiveService->getQuizLeaderboard($session, $subjectId, $chapterId, $divId));
    }

    // -------------------------------------------------------------------------
    // Video Lectures + Timestamped Pop-Quizzes (S2.2)
    // -------------------------------------------------------------------------

    public function listVideoLectures(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $subjectId = RequestHelper::optionalPositiveIntQuery($request, 'subject_id');
        $chapterId = RequestHelper::optionalPositiveIntQuery($request, 'chapter_id');
        $teacherId = RequestHelper::optionalPositiveIntQuery($request, 'teacher_id');
        $mineOnly = RequestHelper::optionalBoolQuery($request, 'mine_only', false);
        return JsonResponse::ok($response, $this->interactiveService->listVideoLectures($session, $subjectId, $chapterId, $teacherId, $mineOnly));
    }

    /**
     * @param array<string, string> $args
     */
    public function getVideoLecture(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $lectureId = RequestHelper::requirePositiveIntArg($args, 'id');
        return JsonResponse::ok($response, $this->interactiveService->getVideoLecture($session, $lectureId));
    }

    public function createVideoLecture(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->interactiveService->createVideoLecture($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateVideoLecture(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $lectureId = RequestHelper::optionalPositiveIntArg($args, 'id')
            ?? $this->requireBodyId($body, 'video_lecture_id');
        return JsonResponse::ok($response, $this->interactiveService->updateVideoLecture($session, $lectureId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteVideoLecture(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $lectureId = RequestHelper::optionalPositiveIntArg($args, 'id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'video_lecture_id')
            ?? $this->requireBodyId($body, 'video_lecture_id');
        return JsonResponse::ok($response, $this->interactiveService->deleteVideoLecture($session, $lectureId));
    }

    /**
     * @param array<string, string> $args
     */
    public function attemptPopQuiz(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $lectureId = RequestHelper::requirePositiveIntArg($args, 'id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->interactiveService->attemptPopQuiz($session, $lectureId, $body));
    }

    public function videoLectureLeaderboard(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $lectureId = RequestHelper::optionalPositiveIntQuery($request, 'video_lecture_id');
        $subjectId = RequestHelper::optionalPositiveIntQuery($request, 'subject_id');
        return JsonResponse::ok($response, $this->interactiveService->getVideoLectureLeaderboard($session, $lectureId, $subjectId));
    }

    // -------------------------------------------------------------------------
    // Playable Conversation Games (S2.4)
    // -------------------------------------------------------------------------

    public function listConversations(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->learningService->listConversations($session));
    }

    public function createConversation(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->learningService->createConversation($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function getConversationGame(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $gameId = RequestHelper::requirePositiveIntArg($args, 'game_id');
        return JsonResponse::ok($response, $this->interactiveService->getConversationGame($session, $gameId));
    }

    public function createConversationQuestion(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->interactiveService->createConversationQuestion($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function playConversationTurn(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $gameId = RequestHelper::requirePositiveIntArg($args, 'game_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->interactiveService->playConversationTurn($session, $gameId, $body));
    }

    public function conversationLeaderboard(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->interactiveService->getConversationLeaderboard($session));
    }

    // -------------------------------------------------------------------------
    // 3D Flip-Card Flashcards & Favorites (S2.3)
    // -------------------------------------------------------------------------

    public function listFlashcards(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $subjectId = RequestHelper::optionalPositiveIntQuery($request, 'subject_id');
        $chapterId = RequestHelper::optionalPositiveIntQuery($request, 'chapter_id');
        $favOnly = RequestHelper::optionalBoolQuery($request, 'favorites_only', false);
        return JsonResponse::ok($response, $this->learningService->listFlashcards($session, $subjectId, $chapterId, $favOnly));
    }

    public function createFlashcard(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->interactiveService->createFlashcard($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteFlashcard(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $reviewId = RequestHelper::optionalPositiveIntArg($args, 'id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'review_id')
            ?? $this->requireBodyId($body, 'review_id');
        return JsonResponse::ok($response, $this->interactiveService->deleteFlashcard($session, $reviewId));
    }

    /**
     * @param array<string, string> $args
     */
    public function toggleFlashcardFavorite(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $reviewId = RequestHelper::requirePositiveIntArg($args, 'id');
        $body = $this->optionalJsonBody($request);
        return JsonResponse::ok($response, $this->interactiveService->toggleFlashcardFavorite($session, $reviewId, $body));
    }

    // -------------------------------------------------------------------------
    // Multi-Page Lesson Planner (S2.6)
    // -------------------------------------------------------------------------

    public function listLessonPlans(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $subjectId = RequestHelper::optionalPositiveIntQuery($request, 'subject_id');
        $chapterId = RequestHelper::optionalPositiveIntQuery($request, 'chapter_id');
        return JsonResponse::ok($response, $this->learningService->listLessonPlans($session, $subjectId, $chapterId));
    }

    /**
     * @param array<string, string> $args
     */
    public function getLessonPlan(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $planId = RequestHelper::requirePositiveIntArg($args, 'id');
        return JsonResponse::ok($response, $this->interactiveService->getLessonPlan($session, $planId));
    }

    public function createLessonPlan(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->interactiveService->createLessonPlan($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateLessonPlan(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $planId = RequestHelper::optionalPositiveIntArg($args, 'id')
            ?? $this->requireBodyId($body, 'lesson_plan_id');
        return JsonResponse::ok($response, $this->interactiveService->updateLessonPlan($session, $planId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteLessonPlan(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $planId = RequestHelper::optionalPositiveIntArg($args, 'id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'lesson_plan_id')
            ?? $this->requireBodyId($body, 'lesson_plan_id');
        return JsonResponse::ok($response, $this->interactiveService->deleteLessonPlan($session, $planId));
    }

    /**
     * @param array<string, string> $args
     */
    public function addLessonPlanPage(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $planId = RequestHelper::requirePositiveIntArg($args, 'id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->interactiveService->addLessonPlanPage($session, $planId, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateLessonPlanPage(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $planId = RequestHelper::requirePositiveIntArg($args, 'id');
        $body = RequestHelper::jsonBody($request);
        $pageId = RequestHelper::optionalPositiveIntArg($args, 'page_id')
            ?? $this->requireBodyId($body, 'lesson_plan_page_id');
        return JsonResponse::ok($response, $this->interactiveService->updateLessonPlanPage($session, $planId, $pageId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteLessonPlanPage(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $planId = RequestHelper::requirePositiveIntArg($args, 'id');
        $body = $this->optionalJsonBody($request);
        $pageId = RequestHelper::optionalPositiveIntArg($args, 'page_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'lesson_plan_page_id')
            ?? $this->requireBodyId($body, 'lesson_plan_page_id');
        return JsonResponse::ok($response, $this->interactiveService->deleteLessonPlanPage($session, $planId, $pageId));
    }

    public function listAchievements(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->learningService->listAchievements($session));
    }

    /**
     * @return array<string, mixed>
     */
    private function optionalJsonBody(ServerRequestInterface $request): array
    {
        $raw = trim((string) $request->getBody());
        $parsed = $request->getParsedBody();
        if (is_array($parsed) && (!array_is_list($parsed) || $parsed === [])) {
            /** @var array<string, mixed> $parsed */
            return $parsed;
        }
        if ($raw === '') {
            return [];
        }
        return RequestHelper::jsonBody($request);
    }

    /**
     * @param array<string, mixed> $body
     */
    private function requireBodyId(array $body, string $field): int
    {
        $val = $body[$field] ?? null;
        if (is_int($val) && $val > 0) {
            return $val;
        }
        if (is_string($val) && ctype_digit($val) && (int) $val > 0) {
            return (int) $val;
        }
        throw new ValidationException([$field => "{$field} must be a positive integer"]);
    }
}
