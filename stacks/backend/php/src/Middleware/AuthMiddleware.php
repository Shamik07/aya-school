<?php

declare(strict_types=1);

namespace Aya\Middleware;

use Aya\Exception\UnauthorizedException;
use Aya\Security\AuthContextService;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;
use Psr\Http\Server\MiddlewareInterface;
use Psr\Http\Server\RequestHandlerInterface;

final class AuthMiddleware implements MiddlewareInterface
{
    public const ATTR_SESSION = 'aya_session';

    public function __construct(
        private readonly AuthContextService $authService
    ) {
    }

    public function process(ServerRequestInterface $request, RequestHandlerInterface $handler): ResponseInterface
    {
        $authHeader = trim($request->getHeaderLine('Authorization'));
        if ($authHeader === '' || stripos($authHeader, 'Bearer ') !== 0) {
            throw new UnauthorizedException('unauthenticated', 'Missing or invalid Authorization Bearer token');
        }

        $rawToken = trim(substr($authHeader, 7));
        if ($rawToken === '') {
            throw new UnauthorizedException('unauthenticated', 'Missing Bearer token');
        }

        $method = strtoupper($request->getMethod());
        $path = rtrim($request->getUri()->getPath(), '/');
        $allowBlocked = ($method === 'POST' && $path === '/api/v1/auth/logout')
            || ($method === 'GET' && $path === '/api/v1/auth/me');

        $session = $this->authService->authenticateBearerToken($rawToken, $allowBlocked);
        return $handler->handle($request->withAttribute(self::ATTR_SESSION, $session));
    }
}
