<?php

declare(strict_types=1);

namespace Aya\Exception;

final class NotFoundException extends HttpException
{
    /**
     * @param array<string, mixed> $details
     */
    public function __construct(string $message = 'Resource not found', string $errorCode = 'not_found', array $details = [])
    {
        parent::__construct(404, $errorCode, $message, $details);
    }
}
