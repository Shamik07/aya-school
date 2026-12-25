<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Http\JsonResponse;
use Aya\Http\RequestHelper;
use Aya\Service\MastersService;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;

final class MastersController
{
    public function __construct(
        private readonly MastersService $mastersService
    ) {
    }

    public function listMasters(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $rawCategories = RequestHelper::optionalStringQuery($request, 'categories');
        $categories = [];
        if ($rawCategories !== null && $rawCategories !== '') {
            $categories = array_values(array_filter(
                array_map(static fn (string $c): string => strtolower(trim($c)), explode(',', $rawCategories)),
                static fn (string $c): bool => $c !== ''
            ));
        }
        $includeInactive = RequestHelper::optionalBoolQuery($request, 'include_inactive', false);

        $payload = $this->mastersService->listMasters($session, $categories, $includeInactive);
        $encoded = json_encode($payload, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR);
        $etag = '"' . sha1($encoded) . '"';

        $ifNoneMatch = trim($request->getHeaderLine('If-None-Match'));
        if ($ifNoneMatch !== '' && $ifNoneMatch === $etag) {
            return $response
                ->withStatus(304)
                ->withHeader('ETag', $etag)
                ->withHeader('Cache-Control', 'private, max-age=60');
        }

        $response->getBody()->write($encoded);
        return $response
            ->withStatus(200)
            ->withHeader('Content-Type', 'application/json; charset=utf-8')
            ->withHeader('ETag', $etag)
            ->withHeader('Cache-Control', 'private, max-age=60');
    }

    /**
     * @param array<string, string> $args
     */
    public function upsertMasterValue(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $category = (string) ($args['category'] ?? '');
        $body = RequestHelper::jsonBody($request);

        $payload = $this->mastersService->upsertMasterValue($session, $category, $body);
        return JsonResponse::ok($response, $payload, 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateMasterValue(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $category = (string) ($args['category'] ?? '');
        $id = RequestHelper::requirePositiveIntArg($args, 'id');
        $body = RequestHelper::jsonBody($request);

        $payload = $this->mastersService->updateMasterValue($session, $category, $id, $body);
        return JsonResponse::ok($response, $payload);
    }

    /**
     * @param array<string, string> $args
     */
    public function deleteMasterValue(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $category = (string) ($args['category'] ?? '');
        $id = RequestHelper::requirePositiveIntArg($args, 'id');

        $payload = $this->mastersService->deleteMasterValue($session, $category, $id);
        return JsonResponse::ok($response, $payload);
    }

    public function listAcademicYears(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->mastersService->listAcademicYears($session));
    }

    public function createAcademicYear(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->mastersService->createAcademicYear($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateAcademicYear(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $id = RequestHelper::requirePositiveIntArg($args, 'id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->mastersService->updateAcademicYear($session, $id, $body));
    }

    /**
     * @param array<string, string> $args
     */
    public function activateAcademicYear(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $id = RequestHelper::requirePositiveIntArg($args, 'id');
        return JsonResponse::ok($response, $this->mastersService->activateAcademicYear($session, $id));
    }

    public function listFeeHeads(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $includeInactive = RequestHelper::optionalBoolQuery($request, 'include_inactive', false);
        return JsonResponse::ok($response, $this->mastersService->listFeeHeads($session, $includeInactive));
    }

    public function createFeeHead(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->mastersService->createFeeHead($session, $body), 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function updateFeeHead(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $id = RequestHelper::requirePositiveIntArg($args, 'id');
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->mastersService->updateFeeHead($session, $id, $body));
    }
}
