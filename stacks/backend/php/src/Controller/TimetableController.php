<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Http\JsonResponse;
use Aya\Http\RequestHelper;
use Aya\Service\TimetableService;
use DateTimeImmutable;
use DateTimeZone;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;

final class TimetableController
{
    public function __construct(
        private readonly TimetableService $timetableService
    ) {
    }

    public function index(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $query = $request->getQueryParams();

        $date = is_string($query['date'] ?? null) && trim($query['date']) !== ''
            ? trim($query['date'])
            : (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format('Y-m-d');
        $schoolDivId = RequestHelper::optionalPositiveIntQuery($request, 'school_div_id');
        $studentId = RequestHelper::optionalPositiveIntQuery($request, 'student_id');

        $payload = $this->timetableService->getTimetable($session, $date, $schoolDivId, $studentId);
        return JsonResponse::ok($response, $payload);
    }

    public function storeDaily(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->timetableService->createDailyPeriod($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateDaily(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $dailyId = RequestHelper::optionalPositiveIntArg($args, 'timetable_daily_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->timetableService->updateDailyPeriod($session, $dailyId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteDaily(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $dailyId = RequestHelper::optionalPositiveIntArg($args, 'timetable_daily_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'id');
        $body = trim((string) $request->getBody()) !== '' ? RequestHelper::jsonBody($request) : [];
        return JsonResponse::ok($response, $this->timetableService->deleteDailyPeriod($session, $dailyId, $body));
    }

    public function listTemplates(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolDivId = RequestHelper::optionalPositiveIntQuery($request, 'school_div_id');
        $dayNumber = RequestHelper::optionalPositiveIntQuery($request, 'day_number');
        return JsonResponse::ok($response, $this->timetableService->listTemplates($session, $schoolDivId, $dayNumber));
    }

    public function storeTemplate(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->timetableService->createTemplate($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateTemplate(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $templateId = RequestHelper::optionalPositiveIntArg($args, 'template_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->timetableService->updateTemplate($session, $templateId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteTemplate(ServerRequestInterface $request, ResponseInterface $response, array $args = []): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $templateId = RequestHelper::optionalPositiveIntArg($args, 'template_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'id');
        $body = trim((string) $request->getBody()) !== '' ? RequestHelper::jsonBody($request) : [];
        return JsonResponse::ok($response, $this->timetableService->deleteTemplate($session, $templateId, $body));
    }

    public function substitutes(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $query = $request->getQueryParams();
        $date = is_string($query['date'] ?? null) && trim($query['date']) !== ''
            ? trim($query['date'])
            : (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format('Y-m-d');
        $periodNumber = RequestHelper::optionalPositiveIntQuery($request, 'period_number') ?? 1;
        $subjectId = RequestHelper::optionalPositiveIntQuery($request, 'subject_id');
        return JsonResponse::ok(
            $response,
            $this->timetableService->findSubstitutes($session, $date, $periodNumber, $subjectId)
        );
    }

    public function assignSubstitute(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->timetableService->assignSubstitute($session, $body));
    }
}
