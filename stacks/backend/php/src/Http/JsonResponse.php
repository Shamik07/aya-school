<?php

declare(strict_types=1);

namespace Aya\Http;

use Psr\Http\Message\ResponseInterface;

final class JsonResponse
{
    /**
     * @param array<string, mixed> $payload
     */
    public static function ok(ResponseInterface $response, array $payload, int $status = 200): ResponseInterface
    {
        $encoded = json_encode($payload, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR);
        $response->getBody()->write($encoded);

        return $response
            ->withStatus($status)
            ->withHeader('Content-Type', 'application/json; charset=utf-8');
    }

    /**
     * @param array<string, mixed> $details
     */
    public static function error(
        ResponseInterface $response,
        int $status,
        string $code,
        string $message,
        array $details = [],
        ?string $requestId = null
    ): ResponseInterface {
        $errorPayload = [
            'code' => $code,
            'message' => $message,
            'details' => (object) $details,
        ];
        if ($requestId !== null && $requestId !== '') {
            $errorPayload['request_id'] = $requestId;
        }

        $encoded = json_encode(
            [
                'error' => $errorPayload,
            ],
            JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR
        );
        $response->getBody()->write($encoded);

        $res = $response
            ->withStatus($status)
            ->withHeader('Content-Type', 'application/json; charset=utf-8');
        if ($requestId !== null && $requestId !== '') {
            $res = $res->withHeader('X-Request-Id', $requestId);
        }
        return $res;
    }
}
