<?php

declare(strict_types=1);

namespace Aya\Exception;

use Throwable;

final class DatabaseUnavailableException extends HttpException
{
    public function __construct(?Throwable $previous = null)
    {
        parent::__construct(503, 'db_unavailable', 'Database service unavailable', [], $previous);
    }
}
