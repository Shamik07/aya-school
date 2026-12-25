<?php

declare(strict_types=1);

namespace Aya\Exception;

final class UnauthorizedException extends HttpException
{
    /**
     * @param array<string, mixed> $details
     */
    public function __construct(string $errorCode = 'unauthenticated', string $message = 'Authentication required', array $details = [])
    {
        parent::__construct(401, $errorCode, $message, $details);
    }
}
