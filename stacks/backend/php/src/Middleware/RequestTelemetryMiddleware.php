<?php

declare(strict_types=1);

namespace Aya\Middleware;

use Aya\Observability\JsonLogger;
use Aya\Security\AuthenticatedSession;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;
use Psr\Http\Server\MiddlewareInterface;
use Psr\Http\Server\RequestHandlerInterface;

final class RequestTelemetryMiddleware implements MiddlewareInterface
{
    public function __construct(
        private readonly JsonLogger $logger
    ) {
    }

    public function process(ServerRequestInterface $request, RequestHandlerInterface $handler): ResponseInterface
    {
        $incomingId = trim($request->getHeaderLine('X-Request-Id'));
        $requestId = preg_match('/^[A-Za-z0-9._\-]{8,64}$/', $incomingId) === 1
            ? $incomingId
            : bin2hex(random_bytes(12));

        $request = $request->withAttribute('request_id', $requestId);
        $startedNs = hrtime(true);

        $response = $handler->handle($request);

        $durationMs = round((hrtime(true) - $startedNs) / 1_000_000, 2);
        $session = $request->getAttribute('session');
        $schoolId = $session instanceof AuthenticatedSession ? $session->activeSchoolId : null;
        $role = $session instanceof AuthenticatedSession ? $session->activeRole : null;
        $cfRay = trim($request->getHeaderLine('CF-Ray'));

        $this->logger->info('http.request', [
            'req_id' => $requestId,
            'cf_ray' => $cfRay !== '' ? $cfRay : null,
            'method' => $request->getMethod(),
            'path' => $request->getUri()->getPath(),
            'status' => $response->getStatusCode(),
            'duration_ms' => $durationMs,
            'school_id' => $schoolId,
            'role' => $role,
        ]);

        return $response->withHeader('X-Request-Id', $requestId);
    }
}
