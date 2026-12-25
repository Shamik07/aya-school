<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Exception\ValidationException;
use Aya\Http\JsonResponse;
use Aya\Http\RequestHelper;
use Aya\Service\ExamPaperGradingService;
use Aya\Service\FinanceExamService;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;
use RuntimeException;

final class FinanceExamController
{
    public function __construct(
        private readonly FinanceExamService $financeExamService,
        private readonly ?ExamPaperGradingService $examPaperGradingService = null
    ) {
    }

    /**
     * @param array<string, string> $args
     */
    public function guestSchoolResults(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $guestSchoolId = RequestHelper::requirePositiveIntArg($args, 'guest_school_id');
        $payload = $this->financeExamService->getGuestSchoolResults($guestSchoolId);
        return JsonResponse::ok($response, $payload);
    }

    public function listFees(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $payload = $this->financeExamService->listFees($session);
        return JsonResponse::ok($response, $payload);
    }

    public function listStudentFees(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $studentId = RequestHelper::optionalPositiveIntQuery($request, 'student_id');
        $payload = $this->financeExamService->listStudentFees($session, $studentId);
        return JsonResponse::ok($response, $payload);
    }

    public function collectFee(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $payload = $this->financeExamService->collectFee($session, $body);
        return JsonResponse::ok($response, $payload);
    }

    public function cashflow(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $month = RequestHelper::optionalStringQuery($request, 'month');
        $payload = $this->financeExamService->getCashflow($session, $month);
        return JsonResponse::ok($response, $payload);
    }

    public function salaries(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $payload = $this->financeExamService->listSalaries($session);
        return JsonResponse::ok($response, $payload);
    }

    // -------------------------------------------------------------------------
    // S2.7 3-Tier Exam Center (`unit` | `term` | `practice`)
    // -------------------------------------------------------------------------

    public function listExams(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $tier = RequestHelper::optionalStringQuery($request, 'tier');
        $payload = $this->financeExamService->listExams($session, $tier);
        return JsonResponse::ok($response, $payload);
    }

    public function createExam(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $queryTier = RequestHelper::optionalStringQuery($request, 'tier');
        if ($queryTier !== null && !isset($body['tier'])) {
            $body['tier'] = $queryTier;
        }
        $payload = $this->grading()->createExam($session, $body);
        return JsonResponse::ok($response, $payload, 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateExam(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $examId = RequestHelper::optionalPositiveIntArg($args, 'exam_id')
            ?? $this->requireBodyId($body, ['exam_id', 'exam_main_id', 'exam_practice_id']);
        $queryTier = RequestHelper::optionalStringQuery($request, 'tier');
        $payload = $this->grading()->updateExam($session, $examId, $body, $queryTier);
        return JsonResponse::ok($response, $payload);
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteExam(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $examId = RequestHelper::optionalPositiveIntArg($args, 'exam_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'exam_id')
            ?? $this->requireBodyId($body, ['exam_id', 'exam_main_id', 'exam_practice_id']);
        $queryTier = RequestHelper::optionalStringQuery($request, 'tier');
        $payload = $this->grading()->deleteExam($session, $examId, $queryTier, $body);
        return JsonResponse::ok($response, $payload);
    }

    /**
     * @param array<string, string> $args
     */
    public function examResults(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $examId = RequestHelper::requirePositiveIntArg($args, 'exam_id');
        $payload = $this->financeExamService->getExamResults($session, $examId);
        return JsonResponse::ok($response, $payload);
    }

    // -------------------------------------------------------------------------
    // S2.7 Question Bank CRUD
    // -------------------------------------------------------------------------

    public function listQuestionBank(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $subjectId = RequestHelper::optionalPositiveIntQuery($request, 'subject_id');
        $chapterId = RequestHelper::optionalPositiveIntQuery($request, 'chapter_id');
        $difficulty = RequestHelper::optionalPositiveIntQuery($request, 'difficulty');
        $queryParams = $request->getQueryParams();
        $isMcq = array_key_exists('is_multiple_choice', $queryParams)
            ? RequestHelper::optionalBoolQuery($request, 'is_multiple_choice')
            : null;
        $payload = $this->grading()->listQuestionBank($session, $subjectId, $chapterId, $difficulty, $isMcq);
        return JsonResponse::ok($response, $payload);
    }

    public function createQuestionBank(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $payload = $this->grading()->createQuestionBankItem($session, $body);
        return JsonResponse::ok($response, $payload, 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateQuestionBank(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $questionId = RequestHelper::optionalPositiveIntArg($args, 'question_id')
            ?? $this->requireBodyId($body, ['question_bank_id', 'question_id']);
        $payload = $this->grading()->updateQuestionBankItem($session, $questionId, $body);
        return JsonResponse::ok($response, $payload);
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteQuestionBank(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $questionId = RequestHelper::optionalPositiveIntArg($args, 'question_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'question_bank_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'question_id')
            ?? $this->requireBodyId($body, ['question_bank_id', 'question_id']);
        $payload = $this->grading()->deleteQuestionBankItem($session, $questionId);
        return JsonResponse::ok($response, $payload);
    }

    // -------------------------------------------------------------------------
    // S2.7 Multi-Section Question Paper Builder & `%PDF-1.4` Export
    // -------------------------------------------------------------------------

    public function listQuestionPapers(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $examId = RequestHelper::optionalPositiveIntQuery($request, 'exam_id');
        $subjectId = RequestHelper::optionalPositiveIntQuery($request, 'subject_id');
        $payload = $this->grading()->listQuestionPapers($session, $examId, $subjectId);
        return JsonResponse::ok($response, $payload);
    }

    public function createQuestionPaper(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $payload = $this->grading()->createQuestionPaper($session, $body);
        return JsonResponse::ok($response, $payload, 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function getQuestionPaper(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $paperId = RequestHelper::requirePositiveIntArg($args, 'paper_id');
        $payload = $this->grading()->getQuestionPaper($session, $paperId);
        return JsonResponse::ok($response, $payload);
    }

    /**
     * @param array<string, string> $args
     */
    public function exportQuestionPaperPdf(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $paperId = RequestHelper::requirePositiveIntArg($args, 'paper_id');
        $body = $this->optionalJsonBody($request);
        $payload = $this->grading()->exportQuestionPaperPdf($session, $paperId, $body);
        return JsonResponse::ok($response, $payload, 201);
    }

    // -------------------------------------------------------------------------
    // S2.8 Handwritten Answer-Sheet Submissions & Red-Pen Canvas Grader
    // -------------------------------------------------------------------------

    /**
     * @param array<string, string> $args
     */
    public function listExamSubmissions(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $examId = RequestHelper::requirePositiveIntArg($args, 'exam_id');
        $payload = $this->grading()->listExamSubmissions($session, $examId);
        return JsonResponse::ok($response, $payload);
    }

    /**
     * @param array<string, string> $args
     */
    public function createExamSubmission(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $examId = RequestHelper::requirePositiveIntArg($args, 'exam_id');
        $body = RequestHelper::jsonBody($request);
        $payload = $this->grading()->createExamSubmission($session, $examId, $body);
        return JsonResponse::ok($response, $payload, 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function gradeExamSubmission(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $examId = RequestHelper::requirePositiveIntArg($args, 'exam_id');
        $submissionId = RequestHelper::requirePositiveIntArg($args, 'submission_id');
        $body = RequestHelper::jsonBody($request);
        $payload = $this->grading()->gradeExamSubmission($session, $examId, $submissionId, $body);
        return JsonResponse::ok($response, $payload);
    }

    // -------------------------------------------------------------------------
    // Exam Coach Student Goals CRUD (S2.8)
    // -------------------------------------------------------------------------

    public function listExamCoachGoals(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $studentId = RequestHelper::optionalPositiveIntQuery($request, 'student_id');
        $payload = $this->financeExamService->listExamCoachGoals($session, $studentId);
        return JsonResponse::ok($response, $payload);
    }

    public function storeExamCoachGoal(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $payload = $this->financeExamService->upsertExamCoachGoal($session, $body);
        return JsonResponse::ok($response, $payload, 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateExamCoachGoal(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $goalId = RequestHelper::requirePositiveIntArg($args, 'goal_id');
        $body = RequestHelper::jsonBody($request);
        $payload = $this->grading()->updateExamCoachGoal($session, $goalId, $body);
        return JsonResponse::ok($response, $payload);
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteExamCoachGoal(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $goalId = RequestHelper::requirePositiveIntArg($args, 'goal_id');
        $payload = $this->grading()->deleteExamCoachGoal($session, $goalId);
        return JsonResponse::ok($response, $payload);
    }

    private function grading(): ExamPaperGradingService
    {
        if (!$this->examPaperGradingService instanceof ExamPaperGradingService) {
            throw new RuntimeException('ExamPaperGradingService is not wired into FinanceExamController');
        }
        return $this->examPaperGradingService;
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
     * @param list<string> $fields
     */
    private function requireBodyId(array $body, array $fields): int
    {
        foreach ($fields as $field) {
            $val = $body[$field] ?? null;
            if (is_int($val) && $val > 0) {
                return $val;
            }
            if (is_string($val) && ctype_digit($val) && (int) $val > 0) {
                return (int) $val;
            }
        }
        $primary = $fields[0] ?? 'id';
        throw new ValidationException([$primary => "{$primary} must be a positive integer"]);
    }
}
