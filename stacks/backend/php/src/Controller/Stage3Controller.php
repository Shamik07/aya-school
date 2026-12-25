<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Exception\ValidationException;
use Aya\Http\JsonResponse;
use Aya\Http\RequestHelper;
use Aya\Service\Stage3FinancePayrollService;
use Aya\Service\Stage3WorkflowsHiringAlumniService;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;
use Psr\Http\Message\UploadedFileInterface;

final class Stage3Controller
{
    public function __construct(
        private readonly Stage3FinancePayrollService $financeService,
        private readonly Stage3WorkflowsHiringAlumniService $workflowHiringService
    ) {
    }

    // -------------------------------------------------------------------------
    // S3.1 — 6-Tab Fees CRUD, School UPI/GST Settings, UPI Intent, UTR & Webhook
    // -------------------------------------------------------------------------

    public function getFeeSettings(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->financeService->getFeeSettings($session));
    }

    public function updateFeeSettings(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->financeService->updateFeeSettings($session, $body));
    }

    public function listFeePlans(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->financeService->listFeePlans($session));
    }

    public function createFeePlan(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->financeService->createFeePlan($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateFeePlan(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $planId = RequestHelper::optionalPositiveIntArg($args, 'plan_id')
            ?? $this->requireBodyId($body, ['fee_plan_id', 'prime_school_fee_plan_id', 'plan_id']);
        return JsonResponse::ok($response, $this->financeService->updateFeePlan($session, $planId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteFeePlan(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $planId = RequestHelper::optionalPositiveIntArg($args, 'plan_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'fee_plan_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'plan_id')
            ?? $this->requireBodyId($body, ['fee_plan_id', 'prime_school_fee_plan_id', 'plan_id']);
        return JsonResponse::ok($response, $this->financeService->deleteFeePlan($session, $planId));
    }

    public function listFees(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->financeService->listFees($session));
    }

    public function createFee(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->financeService->createFee($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateFee(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $feeId = RequestHelper::optionalPositiveIntArg($args, 'fee_id')
            ?? $this->requireBodyId($body, ['fee_id']);
        return JsonResponse::ok($response, $this->financeService->updateFee($session, $feeId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteFee(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $feeId = RequestHelper::optionalPositiveIntArg($args, 'fee_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'fee_id')
            ?? $this->requireBodyId($body, ['fee_id']);
        return JsonResponse::ok($response, $this->financeService->deleteFee($session, $feeId));
    }

    public function listStudentFees(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $studentId = RequestHelper::optionalPositiveIntQuery($request, 'student_id');
        $status = RequestHelper::optionalStringQuery($request, 'status');
        return JsonResponse::ok($response, $this->financeService->listStudentFees($session, $studentId, $status));
    }

    /**
     * @param array<string, string> $args
     */
    public function createFeeUpiIntent(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $feeStudentId = RequestHelper::requirePositiveIntArg($args, 'fee_student_id');
        return JsonResponse::ok($response, $this->financeService->createFeeUpiIntent($session, $feeStudentId));
    }

    /**
     * @param array<string, string> $args
     */
    public function submitFeeUtr(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $feeStudentId = RequestHelper::requirePositiveIntArg($args, 'fee_student_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->financeService->submitFeeUtr($session, $feeStudentId, $body));
    }

    public function collectFee(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->financeService->collectFee($session, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function reconcileFeeUtr(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $feeStudentId = RequestHelper::requirePositiveIntArg($args, 'fee_student_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->financeService->reconcileFeeUtr($session, $feeStudentId, $body));
    }

    public function reconcileBankStatementCsv(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $uploaded = $request->getUploadedFiles();
        $file = null;
        if (isset($uploaded['file']) && $uploaded['file'] instanceof UploadedFileInterface) {
            $file = $uploaded['file'];
        } elseif (isset($uploaded['csv']) && $uploaded['csv'] instanceof UploadedFileInterface) {
            $file = $uploaded['csv'];
        }
        $parsed = $request->getParsedBody();
        if (is_array($parsed) && (!array_is_list($parsed) || $parsed === [])) {
            /** @var array<string, mixed> $body */
            $body = $parsed;
        } else {
            $body = $this->optionalJsonBody($request);
        }
        return JsonResponse::ok($response, $this->financeService->reconcileBankStatementCsv($session, $body, $file));
    }

    public function paymentWebhook(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $stream = $request->getBody();
        if ($stream->isSeekable()) {
            $stream->rewind();
        }
        $rawBody = (string) $stream;
        $signature = $request->getHeaderLine('X-Aya-Webhook-Signature');
        return JsonResponse::ok($response, $this->financeService->handlePaymentWebhook($rawBody, $signature));
    }

    // -------------------------------------------------------------------------
    // S3.2 — Monthly CashFlow CRUD & 4-Tab Staff Payroll CRUD
    // -------------------------------------------------------------------------

    public function listCashflow(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $month = RequestHelper::optionalStringQuery($request, 'month');
        return JsonResponse::ok($response, $this->financeService->getCashflow($session, $month));
    }

    public function createCashflow(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->financeService->createCashflowEntry($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateCashflow(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $cfId = RequestHelper::optionalPositiveIntArg($args, 'cash_flow_id')
            ?? $this->requireBodyId($body, ['cash_flow_id']);
        return JsonResponse::ok($response, $this->financeService->updateCashflowEntry($session, $cfId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteCashflow(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $cfId = RequestHelper::optionalPositiveIntArg($args, 'cash_flow_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'cash_flow_id')
            ?? $this->requireBodyId($body, ['cash_flow_id']);
        return JsonResponse::ok($response, $this->financeService->deleteCashflowEntry($session, $cfId));
    }

    public function listSalaryPackages(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->financeService->listSalaryPackages($session));
    }

    public function createSalaryPackage(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->financeService->createSalaryPackage($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateSalaryPackage(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $pkgId = RequestHelper::optionalPositiveIntArg($args, 'package_id')
            ?? $this->requireBodyId($body, ['package_id']);
        return JsonResponse::ok($response, $this->financeService->updateSalaryPackage($session, $pkgId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteSalaryPackage(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $pkgId = RequestHelper::optionalPositiveIntArg($args, 'package_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'package_id')
            ?? $this->requireBodyId($body, ['package_id']);
        return JsonResponse::ok($response, $this->financeService->deleteSalaryPackage($session, $pkgId));
    }

    public function listPayrollRuns(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->financeService->listPayrollRuns($session));
    }

    public function createPayrollRun(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->financeService->createPayrollRun($session, $body), 201);
    }

    public function listEmployeeSalaries(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $month = RequestHelper::optionalStringQuery($request, 'month');
        $status = RequestHelper::optionalStringQuery($request, 'payment_status')
            ?? RequestHelper::optionalStringQuery($request, 'status');
        return JsonResponse::ok($response, $this->financeService->listEmployeeSalaries($session, $month, $status));
    }

    /**
     * @param array<string, string> $args
     */
    public function payEmployeeSalary(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $salaryId = RequestHelper::requirePositiveIntArg($args, 'employee_salary_id');
        $body = $this->optionalJsonBody($request);
        return JsonResponse::ok($response, $this->financeService->payEmployeeSalary($session, $salaryId, $body));
    }

    public function listMyPayslips(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->financeService->listMyPayslips($session));
    }

    // -------------------------------------------------------------------------
    // S3.3 — SaaS Subscriptions, UPI/UTR Bill Checkout & Main Admin Console
    // -------------------------------------------------------------------------

    public function getSubscription(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->financeService->getSubscription($session));
    }

    /**
     * @param array<string, string> $args
     */
    public function createSubscriptionBillUpiIntent(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $billId = RequestHelper::requirePositiveIntArg($args, 'bill_id');
        return JsonResponse::ok($response, $this->financeService->createSubscriptionBillUpiIntent($session, $billId));
    }

    /**
     * @param array<string, string> $args
     */
    public function paySubscriptionBill(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $billId = RequestHelper::requirePositiveIntArg($args, 'bill_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->financeService->paySubscriptionBill($session, $billId, $body));
    }

    public function listAdminSubscriptionPlans(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->financeService->listAdminSubscriptionPlans($session));
    }

    public function createAdminSubscriptionPlan(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->financeService->createAdminSubscriptionPlan($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateAdminSubscriptionPlan(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $planId = RequestHelper::optionalPositiveIntArg($args, 'plan_id')
            ?? $this->requireBodyId($body, ['subscription_plan_id', 'plan_id']);
        return JsonResponse::ok($response, $this->financeService->updateAdminSubscriptionPlan($session, $planId, $body));
    }

    public function listClientNotes(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::optionalPositiveIntQuery($request, 'school_id');
        $guestSchoolId = RequestHelper::optionalPositiveIntQuery($request, 'guest_school_id');
        $status = RequestHelper::optionalStringQuery($request, 'follow_up_status');
        return JsonResponse::ok($response, $this->financeService->listClientNotes($session, $schoolId, $guestSchoolId, $status));
    }

    public function createClientNote(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->financeService->createClientNote($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateClientNote(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $noteId = RequestHelper::optionalPositiveIntArg($args, 'note_id')
            ?? $this->requireBodyId($body, ['client_note_id', 'note_id']);
        return JsonResponse::ok($response, $this->financeService->updateClientNote($session, $noteId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteClientNote(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $noteId = RequestHelper::optionalPositiveIntArg($args, 'note_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'client_note_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'note_id')
            ?? $this->requireBodyId($body, ['client_note_id', 'note_id']);
        return JsonResponse::ok($response, $this->financeService->deleteClientNote($session, $noteId));
    }

    // -------------------------------------------------------------------------
    // S3.4 — Staff Workflow Hub (`Assign`, `Plan`, `Staff Workload`)
    // -------------------------------------------------------------------------

    public function listWorkflowAssignments(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->workflowHiringService->listAssignments($session));
    }

    public function createWorkflowAssignment(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->workflowHiringService->createAssignment($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateWorkflowAssignment(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $taskId = RequestHelper::optionalPositiveIntArg($args, 'task_id')
            ?? $this->requireBodyId($body, ['task_id', 'assign_task_id']);
        return JsonResponse::ok($response, $this->workflowHiringService->updateAssignment($session, $taskId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteWorkflowAssignment(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $taskId = RequestHelper::optionalPositiveIntArg($args, 'task_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'task_id')
            ?? $this->requireBodyId($body, ['task_id', 'assign_task_id']);
        return JsonResponse::ok($response, $this->workflowHiringService->deleteAssignment($session, $taskId));
    }

    /**
     * @param array<string, string> $args
     */
    public function addWorkflowAssignmentStep(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $taskId = RequestHelper::requirePositiveIntArg($args, 'task_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->workflowHiringService->addAssignmentStep($session, $taskId, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateWorkflowAssignmentStep(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $taskId = RequestHelper::requirePositiveIntArg($args, 'task_id');
        $stepId = RequestHelper::requirePositiveIntArg($args, 'step_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->workflowHiringService->updateAssignmentStep($session, $taskId, $stepId, $body));
    }

    public function listWorkflowPlans(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->workflowHiringService->listPlans($session));
    }

    public function createWorkflowPlan(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->workflowHiringService->createPlan($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateWorkflowPlan(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $planId = RequestHelper::optionalPositiveIntArg($args, 'plan_id')
            ?? $this->requireBodyId($body, ['plan_id']);
        return JsonResponse::ok($response, $this->workflowHiringService->updatePlan($session, $planId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteWorkflowPlan(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $planId = RequestHelper::optionalPositiveIntArg($args, 'plan_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'plan_id')
            ?? $this->requireBodyId($body, ['plan_id']);
        return JsonResponse::ok($response, $this->workflowHiringService->deletePlan($session, $planId));
    }

    /**
     * @param array<string, string> $args
     */
    public function addWorkflowPlanStep(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $planId = RequestHelper::requirePositiveIntArg($args, 'plan_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->workflowHiringService->addPlanStep($session, $planId, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateWorkflowPlanStep(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $planId = RequestHelper::requirePositiveIntArg($args, 'plan_id');
        $stepId = RequestHelper::requirePositiveIntArg($args, 'step_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->workflowHiringService->updatePlanStep($session, $planId, $stepId, $body));
    }

    public function getStaffWorkload(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->workflowHiringService->getStaffWorkload($session));
    }

    // -------------------------------------------------------------------------
    // S3.5 — 6-Tab Teacher Vacancies & 5-Tab Candidate Application Portal
    // -------------------------------------------------------------------------

    public function listVacancies(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::optionalPositiveIntQuery($request, 'school_id');
        $roleType = RequestHelper::optionalStringQuery($request, 'role_type');
        $qp = $request->getQueryParams();
        $isOpen = array_key_exists('is_open', $qp) ? RequestHelper::optionalBoolQuery($request, 'is_open') : null;
        return JsonResponse::ok($response, $this->workflowHiringService->listVacancies($session, $schoolId, $roleType, $isOpen));
    }

    public function createVacancy(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->workflowHiringService->createVacancy($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateVacancy(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $vacancyId = RequestHelper::optionalPositiveIntArg($args, 'vacancy_id')
            ?? $this->requireBodyId($body, ['vacancy_id']);
        return JsonResponse::ok($response, $this->workflowHiringService->updateVacancy($session, $vacancyId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteVacancy(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = $this->optionalJsonBody($request);
        $vacancyId = RequestHelper::optionalPositiveIntArg($args, 'vacancy_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'vacancy_id')
            ?? $this->requireBodyId($body, ['vacancy_id']);
        return JsonResponse::ok($response, $this->workflowHiringService->deleteVacancy($session, $vacancyId));
    }

    public function listVacancyReplies(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $vacancyId = RequestHelper::optionalPositiveIntQuery($request, 'vacancy_id');
        $status = RequestHelper::optionalStringQuery($request, 'status');
        return JsonResponse::ok($response, $this->workflowHiringService->listVacancyReplies($session, $vacancyId, $status));
    }

    /**
     * @param array<string, string> $args
     */
    public function applyToVacancy(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $vacancyId = RequestHelper::requirePositiveIntArg($args, 'vacancy_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->workflowHiringService->applyToVacancy($session, $vacancyId, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function shortlistVacancyReply(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $replyId = RequestHelper::requirePositiveIntArg($args, 'reply_id');
        $body = $this->optionalJsonBody($request);
        return JsonResponse::ok($response, $this->workflowHiringService->updateVacancyReplyStage($session, $replyId, $body));
    }

    public function listVacancyReviews(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $vacancyId = RequestHelper::optionalPositiveIntQuery($request, 'vacancy_id');
        return JsonResponse::ok($response, $this->workflowHiringService->listVacancyReviews($session, $vacancyId));
    }

    public function createVacancyReview(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->workflowHiringService->createVacancyReview($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function listVacancyMessages(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $vacancyId = RequestHelper::requirePositiveIntArg($args, 'vacancy_id');
        return JsonResponse::ok($response, $this->workflowHiringService->listVacancyMessages($session, $vacancyId));
    }

    /**
     * @param array<string, string> $args
     */
    public function postVacancyMessage(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $vacancyId = RequestHelper::requirePositiveIntArg($args, 'vacancy_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->workflowHiringService->postVacancyMessage($session, $vacancyId, $body), 201);
    }

    public function getCandidateProfile(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->workflowHiringService->getCandidateProfile($session));
    }

    public function upsertCandidateProfile(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->workflowHiringService->upsertCandidateProfile($session, $body));
    }

    // -------------------------------------------------------------------------
    // S3.6 — Alumni Management (`/api/v1/alumni/*`)
    // -------------------------------------------------------------------------

    public function listAlumniBatches(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::optionalPositiveIntQuery($request, 'school_id');
        return JsonResponse::ok($response, $this->workflowHiringService->listAlumniBatches($session, $schoolId));
    }

    public function createAlumniBatch(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->workflowHiringService->createAlumniBatch($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateAlumniBatch(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $batchId = RequestHelper::optionalPositiveIntArg($args, 'batch_id')
            ?? $this->requireBodyId($body, ['batch_id', 'ex_student_class_id']);
        return JsonResponse::ok($response, $this->workflowHiringService->updateAlumniBatch($session, $batchId, $body));
    }

    public function listAlumniApplications(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $status = RequestHelper::optionalStringQuery($request, 'status');
        return JsonResponse::ok($response, $this->workflowHiringService->listAlumniApplications($session, $status));
    }

    public function submitAlumniApplication(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->workflowHiringService->submitAlumniApplication($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function decideAlumniApplication(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $appId = RequestHelper::requirePositiveIntArg($args, 'application_id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->workflowHiringService->decideAlumniApplication($session, $appId, $body));
    }

    public function listAlumniDirectory(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $gradYear = RequestHelper::optionalPositiveIntQuery($request, 'graduation_year');
        $q = RequestHelper::optionalStringQuery($request, 'q');
        $schoolId = RequestHelper::optionalPositiveIntQuery($request, 'school_id');
        return JsonResponse::ok($response, $this->workflowHiringService->listAlumniDirectory($session, $gradYear, $q, $schoolId));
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
            if (is_string($val) && ctype_digit(trim($val)) && (int) trim($val) > 0) {
                return (int) trim($val);
            }
        }
        $primary = $fields[0] ?? 'id';
        throw new ValidationException([$primary => "{$primary} must be a positive integer"]);
    }
}
