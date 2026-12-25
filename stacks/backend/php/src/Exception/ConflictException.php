<?php

declare(strict_types=1);

namespace Aya\Exception;

final class ConflictException extends HttpException
{
    /**
     * @param array<string, mixed> $details
     */
    public function __construct(string $errorCode = 'conflict', string $message = 'Resource conflict', array $details = [])
    {
        parent::__construct(409, $errorCode, $message, $details);
    }
}
