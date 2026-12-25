<?php

declare(strict_types=1);

namespace Aya\Payment\Crypto;

use Aya\Exception\UnauthorizedException;

/**
 * Compact JWS HS256 helper (hardcodes alg === HS256 to block alg:none and algorithm confusion).
 */
final class JoseHs256
{
    /**
     * @param array<string, mixed> $header
     * @param array<string, mixed> $payload
     */
    public static function sign(array $header, array $payload, string $secret): string
    {
        $header['alg'] = 'HS256';
        $headerJson = json_encode($header, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR);
        $payloadJson = json_encode($payload, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR);

        $b64Header = self::base64UrlEncode($headerJson);
        $b64Payload = self::base64UrlEncode($payloadJson);
        $signingInput = $b64Header . '.' . $b64Payload;
        $sig = hash_hmac('sha256', $signingInput, $secret, true);

        return $signingInput . '.' . self::base64UrlEncode($sig);
    }

    /**
     * @return array{header: array<string, mixed>, payload: array<string, mixed>}
     */
    public static function verifyAndDecode(string $compactJws, string $secret): array
    {
        $parts = explode('.', trim($compactJws));
        if (count($parts) !== 3) {
            throw new UnauthorizedException('invalid_jws', 'Invalid compact JWS signature format');
        }

        [$b64Header, $b64Payload, $b64Sig] = $parts;
        $headerRaw = self::base64UrlDecode($b64Header);
        $payloadRaw = self::base64UrlDecode($b64Payload);
        $providedSig = self::base64UrlDecode($b64Sig);

        if ($headerRaw === null || $payloadRaw === null || $providedSig === null) {
            throw new UnauthorizedException('invalid_jws', 'Malformed JWS encoding');
        }

        $header = json_decode($headerRaw, true);
        $payload = json_decode($payloadRaw, true);
        if (!is_array($header) || !is_array($payload)) {
            throw new UnauthorizedException('invalid_jws', 'Malformed JWS JSON segments');
        }

        // Hardcode HS256 to block alg:none or RS256 confusion attacks.
        if (($header['alg'] ?? null) !== 'HS256') {
            throw new UnauthorizedException('invalid_jws_alg', 'Unsupported JWS signing algorithm');
        }

        $expectedSig = hash_hmac('sha256', $b64Header . '.' . $b64Payload, $secret, true);
        if (!hash_equals($expectedSig, $providedSig)) {
            throw new UnauthorizedException('invalid_jws_signature', 'JWS HMAC-SHA256 verification failed');
        }

        return ['header' => $header, 'payload' => $payload];
    }

    public static function base64UrlEncode(string $data): string
    {
        return rtrim(strtr(base64_encode($data), '+/', '-_'), '=');
    }

    public static function base64UrlDecode(string $data): ?string
    {
        $pad = strlen($data) % 4;
        if ($pad > 0) {
            $data .= str_repeat('=', 4 - $pad);
        }
        $decoded = base64_decode(strtr($data, '-_', '+/'), true);
        return is_string($decoded) ? $decoded : null;
    }
}
