<?php

declare(strict_types=1);

namespace Aya\Payment\Crypto;

use RuntimeException;

/**
 * Shared AES-128-CBC primitives for CCAvenue (`encRequest`/`encResp`) and Paytm Checksum.
 */
final class AesCbcHelper
{
    private const CCAVENUE_IV = "\x00\x01\x02\x03\x04\x05\x06\x07\x08\x09\x0a\x0b\x0c\x0d\x0e\x0f";
    private const PAYTM_IV = '@@@@&&&&####$$$$';

    public static function ccAvenueEncrypt(string $plaintext, string $workingKey): string
    {
        $key = md5($workingKey, true);
        $raw = openssl_encrypt($plaintext, 'AES-128-CBC', $key, OPENSSL_RAW_DATA, self::CCAVENUE_IV);
        if (!is_string($raw)) {
            throw new RuntimeException('CCAvenue encryption failed');
        }
        return bin2hex($raw);
    }

    public static function ccAvenueDecrypt(string $hexCiphertext, string $workingKey): ?string
    {
        $trimmed = trim($hexCiphertext);
        if ($trimmed === '' || (strlen($trimmed) % 2) !== 0 || !ctype_xdigit($trimmed)) {
            return null;
        }
        $raw = hex2bin($trimmed);
        if (!is_string($raw)) {
            return null;
        }
        $key = md5($workingKey, true);
        $plain = openssl_decrypt($raw, 'AES-128-CBC', $key, OPENSSL_RAW_DATA, self::CCAVENUE_IV);
        return is_string($plain) ? $plain : null;
    }

    /**
     * Pure-PHP Paytm Checksum generator (AES-128-CBC + SHA-256 + 4-char random salt).
     */
    public static function paytmGenerateSignature(string $payload, string $merchantKey): string
    {
        $salt = self::randomAlnum(4);
        $hashString = hash('sha256', $payload . '|' . $salt) . $salt;
        $raw = openssl_encrypt($hashString, 'AES-128-CBC', $merchantKey, OPENSSL_RAW_DATA, self::PAYTM_IV);
        if (!is_string($raw)) {
            throw new RuntimeException('Paytm checksum generation failed');
        }
        return base64_encode($raw);
    }

    /**
     * Pure-PHP Paytm Checksum verifier using constant-time hash_equals.
     */
    public static function paytmVerifySignature(string $payload, string $merchantKey, string $checksum): bool
    {
        $raw = base64_decode(trim($checksum), true);
        if (!is_string($raw) || $raw === '') {
            return false;
        }
        $decrypted = openssl_decrypt($raw, 'AES-128-CBC', $merchantKey, OPENSSL_RAW_DATA, self::PAYTM_IV);
        if (!is_string($decrypted) || strlen($decrypted) < 68) {
            return false;
        }
        $salt = substr($decrypted, -4);
        $expected = hash('sha256', $payload . '|' . $salt) . $salt;
        return hash_equals($expected, $decrypted);
    }

    /**
     * Canonical Paytm pipe-joined parameter string (sorted by key, excluding CHECKSUMHASH).
     *
     * @param array<string, mixed> $params
     */
    public static function paytmCanonicalParams(array $params): string
    {
        $filtered = [];
        foreach ($params as $k => $v) {
            if (strtoupper($k) === 'CHECKSUMHASH') {
                continue;
            }
            $val = is_scalar($v) ? (string) $v : '';
            if (stripos($val, 'REFUND') !== false || str_contains($val, '|')) {
                continue;
            }
            $filtered[$k] = $val;
        }
        ksort($filtered, SORT_STRING);
        return implode('|', array_values($filtered));
    }

    private static function randomAlnum(int $length): string
    {
        $alphabet = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789';
        $max = strlen($alphabet) - 1;
        $out = '';
        for ($i = 0; $i < $length; $i++) {
            $out .= $alphabet[random_int(0, $max)];
        }
        return $out;
    }
}
