<?php

declare(strict_types=1);

namespace Aya\Observability;

/**
 * Lightweight structured JSON logger emitting single-line records to stderr.
 * Strips sensitive keys (passwords, tokens, secrets, auth headers, emails, phones).
 */
final class JsonLogger
{
    /** @var callable(string): void|null */
    private $sink;

    /**
     * @param (callable(string): void)|null $sink
     */
    public function __construct(
        private readonly string $env = 'production',
        ?callable $sink = null
    ) {
        $this->sink = $sink;
    }

    /**
     * @param array<string, mixed> $context
     */
    public function info(string $event, array $context = []): void
    {
        $this->log('info', $event, $context);
    }

    /**
     * @param array<string, mixed> $context
     */
    public function warning(string $event, array $context = []): void
    {
        $this->log('warning', $event, $context);
    }

    /**
     * @param array<string, mixed> $context
     */
    public function error(string $event, array $context = []): void
    {
        $this->log('error', $event, $context);
    }

    /**
     * @param array<string, mixed> $context
     */
    public function log(string $level, string $event, array $context = []): void
    {
        // Keep test runner output quiet unless a caller explicitly injects a sink.
        if ($this->sink === null && $this->env === 'test') {
            return;
        }

        $record = array_merge(
            [
                'ts' => gmdate('Y-m-d\TH:i:s\Z'),
                'level' => $level,
                'event' => $event,
            ],
            $this->sanitize($context)
        );

        $line = json_encode($record, JSON_UNESCAPED_SLASHES | JSON_INVALID_UTF8_SUBSTITUTE);
        if ($line === false) {
            return;
        }

        if ($this->sink !== null) {
            ($this->sink)($line);
            return;
        }

        $stderr = @fopen('php://stderr', 'wb');
        if (is_resource($stderr)) {
            fwrite($stderr, $line . "\n");
            fclose($stderr);
        }
    }

    /**
     * @param array<string, mixed> $context
     * @return array<string, mixed>
     */
    private function sanitize(array $context): array
    {
        $clean = [];
        foreach ($context as $key => $value) {
            if (preg_match('/password|passwd|token|secret|authorization|cookie|email|phone/i', $key) === 1) {
                continue;
            }
            if (is_scalar($value) || $value === null) {
                $clean[$key] = $value;
            } elseif (is_array($value)) {
                /** @var array<string, mixed> $sub */
                $sub = $value;
                $clean[$key] = $this->sanitize($sub);
            } else {
                $clean[$key] = $value::class;
            }
        }
        return $clean;
    }
}
