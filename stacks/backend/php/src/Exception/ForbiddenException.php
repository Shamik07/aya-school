<?php

declare(strict_types=1);

namespace Aya\Exception;

final class ForbiddenException extends HttpException
{
    /**
     * @param array<string, mixed> $details
     */
    public function __construct(string $errorCode = 'forbidden_role', string $message = 'Forbidden', array $details = [])
    {
        parent::__construct(403, $errorCode, $message, $details);
    }
}
