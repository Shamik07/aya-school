<?php

declare(strict_types=1);

namespace Aya\Observability;

use Throwable;

/**
 * Zero-dependency Sentry Store API reporter for unhandled server exceptions.
 * Fails silently so telemetry outages never disrupt school API requests.
 */
final class SentryReporter
{
    /** @var array{scheme: string, host: string, port: ?int, public_key: string, project_id: string, prefix: string}|null */
    private readonly ?array $parsedDsn;

    /** @var (callable(string, array<int, string>, string): bool)|null */
    private $transport;

    /**
     * @param (callable(string, array<int, string>, string): bool)|null $transport
     */
    public function __construct(
        string $dsn,
        private readonly string $environment = 'production',
        private readonly string $release = '1.0.0',
        ?callable $transport = null
    ) {
        $this->parsedDsn = self::parseDsn($dsn);
        $this->transport = $transport;
    }

    public function isEnabled(): bool
    {
        return $this->parsedDsn !== null;
    }

    /**
     * @return array{scheme: string, host: string, port: ?int, public_key: string, project_id: string, prefix: string}|null
     */
    public static function parseDsn(string $dsn): ?array
    {
        $trimmed = trim($dsn);
        if ($trimmed === '') {
            return null;
        }
        $parts = parse_url($trimmed);
        if (!is_array($parts)) {
            return null;
        }
        $scheme = strtolower((string) ($parts['scheme'] ?? ''));
        $host = (string) ($parts['host'] ?? '');
        $publicKey = (string) ($parts['user'] ?? '');
        $path = trim((string) ($parts['path'] ?? ''), '/');
        if (!in_array($scheme, ['http', 'https'], true) || $host === '' || $publicKey === '' || $path === '') {
            return null;
        }

        $segments = explode('/', $path);
        $projectId = array_pop($segments);
        if ($projectId === '' || !ctype_digit($projectId)) {
            return null;
        }

        return [
            'scheme' => $scheme,
            'host' => $host,
            'port' => isset($parts['port']) ? (int) $parts['port'] : null,
            'public_key' => $publicKey,
            'project_id' => $projectId,
            'prefix' => $segments === [] ? '' : '/' . implode('/', $segments),
        ];
    }

    /**
     * @param array<string, scalar> $tags
     */
    public function captureException(Throwable $exception, array $tags = [], ?string $requestId = null): bool
    {
        if ($this->parsedDsn === null) {
            return false;
        }

        $safeTags = [];
        foreach ($tags as $key => $val) {
            if (preg_match('/password|passwd|token|secret|authorization|cookie|email|phone/i', $key) === 1) {
                continue;
            }
            $safeTags[$key] = (string) $val;
        }

        $eventId = bin2hex(random_bytes(16));
        $payload = [
            'event_id' => $eventId,
            'timestamp' => gmdate('Y-m-d\TH:i:s\Z'),
            'platform' => 'php',
            'level' => 'error',
            'environment' => $this->environment,
            'release' => $this->release,
            'tags' => $safeTags,
            'extra' => $requestId !== null && $requestId !== '' ? ['request_id' => $requestId] : (object) [],
            'exception' => [
                'values' => [
                    [
                        'type' => $exception::class,
                        'value' => $this->scrubMessage($exception->getMessage()),
                    ],
                ],
            ],
        ];

        $body = json_encode($payload, JSON_UNESCAPED_SLASHES | JSON_INVALID_UTF8_SUBSTITUTE);
        if ($body === false) {
            return false;
        }

        $dsn = $this->parsedDsn;
        $portSuffix = $dsn['port'] !== null ? ':' . $dsn['port'] : '';
        $endpoint = sprintf(
            '%s://%s%s%s/api/%s/store/',
            $dsn['scheme'],
            $dsn['host'],
            $portSuffix,
            $dsn['prefix'],
            $dsn['project_id']
        );

        $headers = [
            'Content-Type: application/json',
            sprintf(
                'X-Sentry-Auth: Sentry sentry_version=7, sentry_client=aya-php/1.0, sentry_key=%s',
                $dsn['public_key']
            ),
        ];

        try {
            if ($this->transport !== null) {
                return (bool) ($this->transport)($endpoint, $headers, $body);
            }

            if (!function_exists('curl_init')) {
                return false;
            }

            $ch = curl_init($endpoint);
            if ($ch === false) {
                return false;
            }

            curl_setopt_array($ch, [
                CURLOPT_POST => true,
                CURLOPT_POSTFIELDS => $body,
                CURLOPT_HTTPHEADER => $headers,
                CURLOPT_RETURNTRANSFER => true,
                CURLOPT_CONNECTTIMEOUT_MS => 1000,
                CURLOPT_TIMEOUT_MS => 1500,
                CURLOPT_SSL_VERIFYPEER => true,
                CURLOPT_SSL_VERIFYHOST => 2,
            ]);
            curl_exec($ch);
            $status = (int) curl_getinfo($ch, CURLINFO_HTTP_CODE);
            curl_close($ch);

            return $status >= 200 && $status < 300;
        } catch (Throwable) {
            return false;
        }
    }

    private function scrubMessage(string $message): string
    {
        $scrubbed = preg_replace('/[A-Z0-9._%+\-]+@[A-Z0-9.\-]+\.[A-Z]{2,}/i', '[redacted-email]', $message) ?? $message;
        $scrubbed = preg_replace('/\b(?:\+?\d[\d\-\s]{8,14}\d)\b/', '[redacted-phone]', $scrubbed) ?? $scrubbed;
        return substr($scrubbed, 0, 500);
    }
}
