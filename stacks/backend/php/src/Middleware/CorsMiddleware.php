<?php

declare(strict_types=1);

namespace Aya\Middleware;

use Aya\Config\AppConfig;
use Psr\Http\Message\ResponseFactoryInterface;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;
use Psr\Http\Server\MiddlewareInterface;
use Psr\Http\Server\RequestHandlerInterface;

final class CorsMiddleware implements MiddlewareInterface
{
    public function __construct(
        private readonly AppConfig $config,
        private readonly ResponseFactoryInterface $responseFactory
    ) {
    }

    public function process(ServerRequestInterface $request, RequestHandlerInterface $handler): ResponseInterface
    {
        $origin = trim($request->getHeaderLine('Origin'));
        $allowed = $origin !== '' && $this->config->isOriginAllowed($origin);

        if (strtoupper($request->getMethod()) === 'OPTIONS') {
            $response = $this->responseFactory->createResponse(204);
            return $this->applyCorsHeaders($response, $origin, $allowed);
        }

        $response = $handler->handle($request);
        return $this->applyCorsHeaders($response, $origin, $allowed);
    }

    private function applyCorsHeaders(ResponseInterface $response, string $origin, bool $allowed): ResponseInterface
    {
        $response = $response->withAddedHeader('Vary', 'Origin');
        if (!$allowed) {
            return $response;
        }

        return $response
            ->withHeader('Access-Control-Allow-Origin', $origin)
            ->withHeader('Access-Control-Allow-Methods', 'GET, POST, PUT, PATCH, DELETE, OPTIONS')
            ->withHeader('Access-Control-Allow-Headers', 'Authorization, Content-Type, Accept, X-Requested-With')
            ->withHeader('Access-Control-Expose-Headers', 'Content-Disposition, ETag');
    }
}
