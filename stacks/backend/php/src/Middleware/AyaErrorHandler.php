<?php

declare(strict_types=1);

namespace Aya\Middleware;

use Aya\Config\AppConfig;
use Aya\Exception\HttpException;
use Aya\Http\JsonResponse;
use Aya\Observability\JsonLogger;
use Aya\Observability\SentryReporter;
use JsonException;
use Psr\Http\Message\ResponseFactoryInterface;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;
use Slim\Exception\HttpBadRequestException;
use Slim\Exception\HttpMethodNotAllowedException;
use Slim\Exception\HttpNotFoundException;
use Throwable;

final class AyaErrorHandler
{
    public function __construct(
        private readonly ResponseFactoryInterface $responseFactory,
        private readonly AppConfig $config,
        private readonly ?JsonLogger $logger = null,
        private readonly ?SentryReporter $sentry = null
    ) {
    }

    public function __invoke(
        ServerRequestInterface $request,
        Throwable $exception,
        bool $displayErrorDetails,
        bool $logErrors,
        bool $logErrorDetails
    ): ResponseInterface {
        $response = $this->responseFactory->createResponse();
        $rawReqId = $request->getAttribute('request_id');
        $requestId = is_string($rawReqId) && $rawReqId !== '' ? $rawReqId : null;

        if ($exception instanceof HttpException) {
            return JsonResponse::error(
                $response,
                $exception->getStatusCode(),
                $exception->getErrorCode(),
                $exception->getMessage(),
                $exception->getDetails(),
                $requestId
            );
        }

        if ($exception instanceof HttpNotFoundException) {
            return JsonResponse::error($response, 404, 'not_found', 'Endpoint not found', [], $requestId);
        }

        if ($exception instanceof HttpMethodNotAllowedException) {
            return JsonResponse::error(
                $response,
                405,
                'method_not_allowed',
                'Method not allowed',
                ['allowed_methods' => $exception->getAllowedMethods()],
                $requestId
            );
        }

        if ($exception instanceof HttpBadRequestException || $exception instanceof JsonException) {
            return JsonResponse::error($response, 400, 'bad_request', 'Malformed request payload', [], $requestId);
        }

        if ($logErrors) {
            $logger = $this->logger ?? new JsonLogger($this->config->env);
            $logger->error('http.unhandled_exception', [
                'req_id' => $requestId,
                'method' => $request->getMethod(),
                'path' => $request->getUri()->getPath(),
                'exception' => $exception::class,
                'message' => $logErrorDetails ? $exception->getMessage() : null,
            ]);
        }

        if ($this->sentry !== null && $this->sentry->isEnabled()) {
            $this->sentry->captureException(
                $exception,
                [
                    'method' => $request->getMethod(),
                    'path' => $request->getUri()->getPath(),
                ],
                $requestId
            );
        }

        $safeMessage = ($displayErrorDetails && $this->config->env === 'development')
            ? $exception->getMessage()
            : 'Internal server error';

        return JsonResponse::error($response, 500, 'internal_error', $safeMessage, [], $requestId);
    }
}
