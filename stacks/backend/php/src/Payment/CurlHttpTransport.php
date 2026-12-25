<?php

declare(strict_types=1);

namespace Aya\Payment;

use Aya\Exception\ServiceUnavailableException;

/**
 * Minimal ext-curl HTTPS transport with strict VPS timeouts (no secrets in exceptions).
 */
final class CurlHttpTransport implements HttpTransportInterface
{
    public function request(
        string $method,
        string $url,
        array $headers = [],
        ?string $body = null,
        int $timeoutSeconds = 8
    ): HttpResponse {
        if (!function_exists('curl_init')) {
            throw new ServiceUnavailableException('curl_missing', 'PHP cURL extension is required for online payment gateways');
        }
        if (!str_starts_with(strtolower($url), 'https://')) {
            throw new ServiceUnavailableException('insecure_gateway_url', 'Payment gateway requests must use HTTPS');
        }

        $ch = curl_init($url);
        if ($ch === false) {
            throw new ServiceUnavailableException('gateway_http_init_failed', 'Unable to initialize payment gateway HTTP client');
        }

        $formattedHeaders = [];
        foreach ($headers as $k => $v) {
            $formattedHeaders[] = $k . ': ' . $v;
        }

        $responseHeaders = [];
        $timeout = max(2, min(8, $timeoutSeconds));
        $upperMethod = strtoupper($method);

        curl_setopt_array($ch, [
            CURLOPT_CUSTOMREQUEST => $upperMethod,
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_CONNECTTIMEOUT => 3,
            CURLOPT_TIMEOUT => $timeout,
            CURLOPT_FOLLOWLOCATION => false,
            CURLOPT_PROTOCOLS => CURLPROTO_HTTPS,
            CURLOPT_REDIR_PROTOCOLS => CURLPROTO_HTTPS,
            CURLOPT_SSL_VERIFYPEER => true,
            CURLOPT_SSL_VERIFYHOST => 2,
            CURLOPT_HTTPHEADER => $formattedHeaders,
            CURLOPT_HEADERFUNCTION => static function ($curl, string $headerLine) use (&$responseHeaders): int {
                $len = strlen($headerLine);
                $parts = explode(':', $headerLine, 2);
                if (count($parts) === 2) {
                    $responseHeaders[strtolower(trim($parts[0]))] = trim($parts[1]);
                }
                return $len;
            },
        ]);

        if ($body !== null) {
            curl_setopt($ch, CURLOPT_POSTFIELDS, $body);
        }

        $raw = curl_exec($ch);
        $statusCode = (int) curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
        $curlErrno = curl_errno($ch);
        curl_close($ch);

        if ($raw === false || $curlErrno !== 0) {
            throw new ServiceUnavailableException(
                'gateway_network_error',
                'Could not reach payment gateway (network timeout or TLS error)'
            );
        }

        return new HttpResponse($statusCode, is_string($raw) ? $raw : '', $responseHeaders);
    }
}
