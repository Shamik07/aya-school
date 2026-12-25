<?php

declare(strict_types=1);

namespace Aya\Exception;

use Throwable;

final class ServiceUnavailableException extends HttpException
{
    /**
     * @param array<string, mixed> $details
     */
    public function __construct(
        string $errorCode = 'service_unavailable',
        string $message = 'Service temporarily unavailable',
        array $details = [],
        ?Throwable $previous = null
    ) {
        parent::__construct(503, $errorCode, $message, $details, $previous);
    }
}
