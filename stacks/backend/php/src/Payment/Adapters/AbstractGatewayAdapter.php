<?php

declare(strict_types=1);

namespace Aya\Payment\Adapters;

use Aya\Exception\ValidationException;
use Aya\Payment\HttpTransportInterface;
use Aya\Payment\PaymentGatewayAdapterInterface;

abstract class AbstractGatewayAdapter implements PaymentGatewayAdapterInterface
{
    public function __construct(
        protected readonly HttpTransportInterface $http
    ) {
    }

    public function allowedFormOrigins(string $environment): array
    {
        return [];
    }

    /**
     * @param array<string, mixed> $input
     * @param list<string> $requiredKeys
     * @param list<string> $optionalKeys
     * @return array<string, string>
     */
    protected function requireFields(array $input, array $requiredKeys, array $optionalKeys = []): array
    {
        $out = [];
        $errors = [];

        foreach ($requiredKeys as $k) {
            $v = isset($input[$k]) && is_scalar($input[$k]) ? trim((string) $input[$k]) : '';
            if ($v === '') {
                $errors[$k] = "Field {$k} is required";
                continue;
            }
            if (strlen($v) > 512) {
                $errors[$k] = "Field {$k} is too long";
                continue;
            }
            $out[$k] = $v;
        }

        foreach ($optionalKeys as $k) {
            $v = isset($input[$k]) && is_scalar($input[$k]) ? trim((string) $input[$k]) : '';
            if ($v !== '') {
                if (strlen($v) > 512) {
                    $errors[$k] = "Field {$k} is too long";
                    continue;
                }
                $out[$k] = $v;
            }
        }

        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        return $out;
    }

    protected function sanitizePipeValue(string $value, int $maxLen = 120): string
    {
        $clean = preg_replace('/[\|\r\n\t\x00-\x1F\x7F]+/', ' ', trim($value)) ?? '';
        return substr(trim($clean), 0, $maxLen);
    }

    protected function rupeesToPaise(mixed $raw): int
    {
        if (is_int($raw)) {
            return max(0, $raw * 100);
        }
        if (is_float($raw) || (is_string($raw) && is_numeric(trim($raw)))) {
            return max(0, (int) round(((float) $raw) * 100));
        }
        return 0;
    }

    protected function safeString(mixed $raw, string $default = ''): string
    {
        if (is_string($raw)) {
            return trim($raw);
        }
        if (is_int($raw) || is_float($raw)) {
            return (string) $raw;
        }
        return $default;
    }
}
