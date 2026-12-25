<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Http\JsonResponse;
use Aya\Http\PaginationHelper;
use Aya\Http\RequestHelper;
use Aya\Service\OpsService;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;

final class OpsController
{
    public function __construct(
        private readonly OpsService $opsService
    ) {
    }

    public function guestSchools(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $payload = $this->opsService->listGuestSchools();
        return JsonResponse::ok($response, $payload);
    }

    public function defaulters(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolClassId = RequestHelper::optionalPositiveIntQuery($request, 'school_class_id');
        $studentId = RequestHelper::optionalPositiveIntQuery($request, 'student_id');
        $payload = $this->opsService->listAttendanceDefaulters($session, $schoolClassId, $studentId);
        return JsonResponse::ok($response, $payload);
    }

    public function listEmployeeAttendance(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $date = RequestHelper::optionalStringQuery($request, 'date');
        $mode = RequestHelper::optionalStringQuery($request, 'mode') ?? 'daily';
        $payload = $this->opsService->listEmployeeAttendance($session, $date, $mode);
        return JsonResponse::ok($response, $payload);
    }

    public function storeEmployeeAttendance(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $result = $this->opsService->recordEmployeeAttendance($session, $body);
        return JsonResponse::ok($response, $result['payload'], $result['created'] ? 201 : 200);
    }

    /**
     * @param array<string, string> $args
     */
    public function schoolStructure(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $payload = $this->opsService->getSchoolStructure($session, $schoolId);
        return JsonResponse::ok($response, $payload);
    }

    /**
     * @param array<string, string> $args
     */
    public function schoolUsers(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $roleFilter = RequestHelper::optionalStringQuery($request, 'role');
        $payload = $this->opsService->getSchoolUsers($session, $schoolId, $roleFilter);
        return JsonResponse::ok($response, $payload);
    }

    public function listHolidays(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $payload = $this->opsService->listHolidays($session);
        return JsonResponse::ok($response, $payload);
    }

    public function storeHoliday(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $payload = $this->opsService->createHoliday($session, $body);
        return JsonResponse::ok($response, $payload, 201);
    }

    public function listRequests(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $payload = $this->opsService->listRequests($session);
        return JsonResponse::ok($response, $payload);
    }

    public function storeRequest(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $payload = $this->opsService->createRequest($session, $body);
        return JsonResponse::ok($response, $payload, 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function decideRequest(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $requestId = RequestHelper::requirePositiveIntArg($args, 'id');
        $body = RequestHelper::jsonBody($request);
        $payload = $this->opsService->decideRequest($session, $requestId, $body);
        return JsonResponse::ok($response, $payload);
    }

    public function listLeaves(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $payload = $this->opsService->listLeaves($session);
        return JsonResponse::ok($response, $payload);
    }

    public function storeLeave(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $payload = $this->opsService->createLeave($session, $body);
        return JsonResponse::ok($response, $payload, 201);
    }

    public function listEnquiries(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $payload = $this->opsService->listEnquiries($session);
        $page = PaginationHelper::parse($request);
        /** @var list<array<string, mixed>> $enquiries */
        $enquiries = $payload['enquiries'];
        $sliced = PaginationHelper::slice(
            $enquiries,
            $page['limit'],
            $page['cursor'],
            static fn (array $item): int => (int) ($item['enquiry_id'] ?? 0)
        );
        $payload['enquiries'] = $sliced['items'];
        $payload['meta'] = $sliced['meta'];
        return JsonResponse::ok($response, $payload);
    }

    public function storeEnquiry(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $payload = $this->opsService->createEnquiry($session, $body);
        return JsonResponse::ok($response, $payload, 201);
    }

    public function listMedicalEmergencies(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $studentId = RequestHelper::optionalPositiveIntQuery($request, 'student_id');
        $payload = $this->opsService->listMedicalEmergencies($session, $studentId);
        return JsonResponse::ok($response, $payload);
    }

    public function listSupportTickets(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $payload = $this->opsService->listSupportTickets($session);
        return JsonResponse::ok($response, $payload);
    }

    public function storeSupportTicket(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $payload = $this->opsService->createSupportTicket($session, $body);
        return JsonResponse::ok($response, $payload, 201);
    }
}
