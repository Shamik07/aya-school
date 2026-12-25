<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Http\JsonResponse;
use Aya\Http\RequestHelper;
use Aya\Service\ClassesService;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;

final class ClassesController
{
    public function __construct(
        private readonly ClassesService $classesService
    ) {
    }

    /**
     * @param array<string, string> $args
     */
    public function listBySchool(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');

        $payload = $this->classesService->listBySchool($session, $schoolId);
        return JsonResponse::ok($response, $payload);
    }
}
