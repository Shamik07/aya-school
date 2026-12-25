<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Http\JsonResponse;
use Aya\Http\RequestHelper;
use Aya\Service\CampusErpService;
use Aya\Service\UdiseImportService;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;
use Psr\Http\Message\UploadedFileInterface;

final class CampusErpController
{
    public function __construct(
        private readonly CampusErpService $erpService,
        private readonly ?UdiseImportService $udiseImportService = null
    ) {
    }

    public function curriculumTree(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->erpService->getCurriculumTree($session));
    }

    /**
     * @param array<string, string> $args
     */
    public function listCurriculum(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $level = $args['level'] ?? '';
        return JsonResponse::ok($response, $this->erpService->listCurriculumLevel($session, $level, $request->getQueryParams()));
    }

    /**
     * @param array<string, string> $args
     */
    public function createCurriculum(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $level = $args['level'] ?? '';
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->erpService->createCurriculumItem($session, $level, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateCurriculum(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $level = $args['level'] ?? '';
        $itemId = RequestHelper::optionalPositiveIntArg($args, 'item_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->erpService->updateCurriculumItem($session, $level, $itemId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteCurriculum(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $level = $args['level'] ?? '';
        $itemId = RequestHelper::optionalPositiveIntArg($args, 'item_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'id');
        $body = trim((string) $request->getBody()) !== '' ? RequestHelper::jsonBody($request) : [];
        return JsonResponse::ok($response, $this->erpService->deleteCurriculumItem($session, $level, $itemId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function createSchoolClass(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        return JsonResponse::ok($response, $this->erpService->createSchoolClass($session, $schoolId, RequestHelper::jsonBody($request)), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateSchoolClass(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $classId = RequestHelper::optionalPositiveIntArg($args, 'class_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'id');
        return JsonResponse::ok($response, $this->erpService->updateSchoolClass($session, $schoolId, $classId, RequestHelper::jsonBody($request)));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteSchoolClass(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $classId = RequestHelper::optionalPositiveIntArg($args, 'class_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'id');
        $body = trim((string) $request->getBody()) !== '' ? RequestHelper::jsonBody($request) : [];
        return JsonResponse::ok($response, $this->erpService->deleteSchoolClass($session, $schoolId, $classId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function createDivision(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        return JsonResponse::ok($response, $this->erpService->createSchoolDivision($session, $schoolId, RequestHelper::jsonBody($request)), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateDivision(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $divId = RequestHelper::optionalPositiveIntArg($args, 'division_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'id');
        return JsonResponse::ok($response, $this->erpService->updateSchoolDivision($session, $schoolId, $divId, RequestHelper::jsonBody($request)));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteDivision(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $divId = RequestHelper::optionalPositiveIntArg($args, 'division_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'id');
        $body = trim((string) $request->getBody()) !== '' ? RequestHelper::jsonBody($request) : [];
        return JsonResponse::ok($response, $this->erpService->deleteSchoolDivision($session, $schoolId, $divId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function listMonitors(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $divId = RequestHelper::optionalPositiveIntQuery($request, 'school_div_id');
        return JsonResponse::ok($response, $this->erpService->listMonitors($session, $schoolId, $divId));
    }

    /**
     * @param array<string, string> $args
     */
    public function createMonitor(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        return JsonResponse::ok($response, $this->erpService->createMonitor($session, $schoolId, RequestHelper::jsonBody($request)), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateMonitor(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $monitorId = RequestHelper::optionalPositiveIntArg($args, 'monitor_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'id');
        return JsonResponse::ok($response, $this->erpService->updateMonitor($session, $schoolId, $monitorId, RequestHelper::jsonBody($request)));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteMonitor(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $monitorId = RequestHelper::optionalPositiveIntArg($args, 'monitor_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'id');
        $body = trim((string) $request->getBody()) !== '' ? RequestHelper::jsonBody($request) : [];
        return JsonResponse::ok($response, $this->erpService->deleteMonitor($session, $schoolId, $monitorId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function createClassroom(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        return JsonResponse::ok($response, $this->erpService->createClassroom($session, $schoolId, RequestHelper::jsonBody($request)), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateClassroom(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $roomId = RequestHelper::optionalPositiveIntArg($args, 'classroom_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'id');
        return JsonResponse::ok($response, $this->erpService->updateClassroom($session, $schoolId, $roomId, RequestHelper::jsonBody($request)));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteClassroom(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $roomId = RequestHelper::optionalPositiveIntArg($args, 'classroom_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'id');
        $body = trim((string) $request->getBody()) !== '' ? RequestHelper::jsonBody($request) : [];
        return JsonResponse::ok($response, $this->erpService->deleteClassroom($session, $schoolId, $roomId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function listAllocations(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        return JsonResponse::ok($response, $this->erpService->listAllocations($session, $schoolId));
    }

    /**
     * @param array<string, string> $args
     */
    public function createAllocation(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        return JsonResponse::ok($response, $this->erpService->createAllocation($session, $schoolId, RequestHelper::jsonBody($request)), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateAllocation(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $allocId = RequestHelper::optionalPositiveIntArg($args, 'allocation_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'id');
        return JsonResponse::ok($response, $this->erpService->updateAllocation($session, $schoolId, $allocId, RequestHelper::jsonBody($request)));
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteAllocation(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $allocId = RequestHelper::optionalPositiveIntArg($args, 'allocation_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'id');
        $body = trim((string) $request->getBody()) !== '' ? RequestHelper::jsonBody($request) : [];
        return JsonResponse::ok($response, $this->erpService->deleteAllocation($session, $schoolId, $allocId, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function createSchoolUser(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        return JsonResponse::ok($response, $this->erpService->createSchoolUser($session, $schoolId, RequestHelper::jsonBody($request)), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateSchoolUser(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $primeId = RequestHelper::optionalPositiveIntArg($args, 'prime_id')
            ?? RequestHelper::optionalPositiveIntQuery($request, 'prime_id');
        return JsonResponse::ok($response, $this->erpService->updateSchoolUser($session, $schoolId, $primeId, RequestHelper::jsonBody($request)));
    }

    /**
     * @param array<string, string> $args
     */
    public function linkGuardian(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $result = $this->erpService->linkGuardianToStudent($session, $schoolId, RequestHelper::jsonBody($request));
        return JsonResponse::ok($response, $result['payload'], $result['created'] ? 201 : 200);
    }

    public function adminSchools(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->erpService->listAdminSchools($session));
    }

    /**
     * @param array<string, string> $args
     */
    public function exportApaarCsv(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        return JsonResponse::ok($response, $this->erpService->exportApaarCsv($session, $schoolId));
    }

    /**
     * @param array<string, string> $args
     */
    public function importUdise(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        if ($this->udiseImportService === null) {
            throw new \RuntimeException('UdiseImportService is not configured');
        }
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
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
            $body = trim((string) $request->getBody()) !== '' ? RequestHelper::jsonBody($request) : [];
        }
        return JsonResponse::ok($response, $this->udiseImportService->importUdise($session, $schoolId, $body, $file));
    }
}
