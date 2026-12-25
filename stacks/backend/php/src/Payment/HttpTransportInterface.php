<?php

declare(strict_types=1);

namespace Aya\Payment;

interface HttpTransportInterface
{
    /**
     * @param array<string, string> $headers
     */
    public function request(
        string $method,
        string $url,
        array $headers = [],
        ?string $body = null,
        int $timeoutSeconds = 8
    ): HttpResponse;
}
