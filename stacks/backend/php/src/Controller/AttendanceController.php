<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Http\JsonResponse;
use Aya\Http\RequestHelper;
use Aya\Service\AttendanceService;
use DateTimeImmutable;
use DateTimeZone;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;

final class AttendanceController
{
    public function __construct(
        private readonly AttendanceService $attendanceService
    ) {
    }

    public function index(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $query = $request->getQueryParams();

        $mode = is_string($query['mode'] ?? null) && trim($query['mode']) !== ''
            ? trim($query['mode'])
            : 'daily';
        $date = is_string($query['date'] ?? null) && trim($query['date']) !== ''
            ? trim($query['date'])
            : (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format('Y-m-d');
        $schoolDivId = RequestHelper::optionalPositiveIntQuery($request, 'school_div_id');
        $studentId = RequestHelper::optionalPositiveIntQuery($request, 'student_id');

        $payload = $this->attendanceService->getAttendance($session, $mode, $date, $schoolDivId, $studentId);
        return JsonResponse::ok($response, $payload);
    }

    public function store(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);

        $result = $this->attendanceService->recordAttendance($session, $body);
        $status = $result['created'] ? 201 : 200;
        return JsonResponse::ok($response, $result['payload'], $status);
    }
}
