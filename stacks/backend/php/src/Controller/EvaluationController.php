<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Http\JsonResponse;
use Aya\Http\RequestHelper;
use Aya\Service\EvaluationService;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;

final class EvaluationController
{
    public function __construct(
        private readonly EvaluationService $evaluationService
    ) {
    }

    public function listEvaluations(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $targetType = RequestHelper::optionalStringQuery($request, 'target_type');
        $targetId = RequestHelper::optionalPositiveIntQuery($request, 'target_id');
        $evaluationMonth = RequestHelper::optionalStringQuery($request, 'evaluation_month')
            ?? RequestHelper::optionalStringQuery($request, 'month');
        $payload = $this->evaluationService->listEvaluations($session, $targetType, $targetId, $evaluationMonth);
        return JsonResponse::ok($response, $payload);
    }

    public function storeEvaluation(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        $payload = $this->evaluationService->upsertEvaluation($session, $body);
        return JsonResponse::ok($response, $payload, 201);
    }

    public function hierarchy(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $payload = $this->evaluationService->getEvaluationHierarchy($session);
        return JsonResponse::ok($response, $payload);
    }
}
