<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Http\JsonResponse;
use Aya\Http\RequestHelper;
use Aya\Service\ProfileService;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;
use Slim\Psr7\Stream;

final class ProfileController
{
    public function __construct(
        private readonly ProfileService $profileService
    ) {
    }

    public function getSelf(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        return JsonResponse::ok($response, $this->profileService->getSelfProfile($session));
    }

    public function updateSelf(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $body = RequestHelper::jsonBody($request);
        return JsonResponse::ok($response, $this->profileService->updateSelfProfile($session, $body));
    }

    public function uploadMedia(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $files = $request->getUploadedFiles();
        $fieldName = array_key_exists('file', $files)
            ? 'file'
            : (array_key_exists('banner', $files) ? 'banner' : 'avatar');
        $upload = RequestHelper::multipartUpload($request, $fieldName);

        $kind = is_string($upload['fields']['kind'] ?? null) && trim($upload['fields']['kind']) !== ''
            ? trim($upload['fields']['kind'])
            : ($fieldName === 'banner' ? 'banner' : 'avatar');

        $result = $this->profileService->uploadProfileMedia($session, $upload['file'], $kind);
        return JsonResponse::ok($response, $result, 201);
    }

    /**
     * @param array<string, string> $args
     */
    public function streamMedia(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $key = (string) ($args['key'] ?? '');
        $payload = $this->profileService->openMediaStream($key);

        return $response
            ->withStatus(200)
            ->withHeader('Content-Type', $payload['mime_type'])
            ->withHeader('X-Content-Type-Options', 'nosniff')
            ->withHeader('Content-Disposition', 'inline; filename="' . $payload['filename'] . '"')
            ->withHeader('Cache-Control', 'public, max-age=86400')
            ->withBody(new Stream($payload['stream']));
    }

    /**
     * @param array<string, string> $args
     */
    public function getUserProfile(ServerRequestInterface $request, ResponseInterface $response, array $args): ResponseInterface
    {
        $session = RequestHelper::session($request);
        $schoolId = RequestHelper::requirePositiveIntArg($args, 'school_id');
        $primeId = RequestHelper::requirePositiveIntArg($args, 'prime_id');

        return JsonResponse::ok($response, $this->profileService->getUserProfile($session, $schoolId, $primeId));
    }
}
