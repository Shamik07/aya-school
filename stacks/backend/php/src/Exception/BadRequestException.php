<?php

declare(strict_types=1);

namespace Aya\Exception;

final class BadRequestException extends HttpException
{
    /**
     * @param array<string, mixed> $details
     */
    public function __construct(string $message = 'Bad request', string $errorCode = 'bad_request', array $details = [])
    {
        parent::__construct(400, $errorCode, $message, $details);
    }
}
