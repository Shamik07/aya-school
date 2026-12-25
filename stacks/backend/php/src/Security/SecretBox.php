<?php

declare(strict_types=1);

namespace Aya\Security;

use RuntimeException;

/**
 * Authenticated AES-256-GCM encryption helper for per-tenant storage credentials at rest.
 */
final class SecretBox
{
    private const CIPHER = 'aes-256-gcm';
    private const IV_LENGTH = 12;
    private const TAG_LENGTH = 16;

    private readonly string $keyBytes;

    public function __construct(
        string $rawSecret,
        string $hkdfInfo = 'aya-tenant-storage-credentials-v1'
    ) {
        $trimmed = trim($rawSecret);
        if (strlen($trimmed) < 16) {
            throw new RuntimeException('Storage encryption secret must be at least 16 bytes');
        }
        $this->keyBytes = hash_hkdf('sha256', $trimmed, 32, $hkdfInfo);
    }

    /**
     * @return array{ciphertext: string, iv: string, tag: string}
     */
    public function encrypt(string $plaintext, string $aad = ''): array
    {
        $iv = random_bytes(self::IV_LENGTH);
        $tag = '';
        $rawCipher = openssl_encrypt(
            $plaintext,
            self::CIPHER,
            $this->keyBytes,
            OPENSSL_RAW_DATA,
            $iv,
            $tag,
            $aad,
            self::TAG_LENGTH
        );
        if (!is_string($rawCipher) || strlen($tag) !== self::TAG_LENGTH) {
            throw new RuntimeException('Failed to encrypt credentials');
        }

        return [
            'ciphertext' => base64_encode($rawCipher),
            'iv' => bin2hex($iv),
            'tag' => bin2hex($tag),
        ];
    }

    public function decrypt(string $ciphertextB64, string $ivHex, string $tagHex, string $aad = ''): string
    {
        $rawCipher = base64_decode($ciphertextB64, true);
        $iv = hex2bin($ivHex);
        $tag = hex2bin($tagHex);

        if (
            !is_string($rawCipher)
            || !is_string($iv)
            || !is_string($tag)
            || strlen($iv) !== self::IV_LENGTH
            || strlen($tag) !== self::TAG_LENGTH
        ) {
            throw new RuntimeException('Corrupted encrypted credential envelope');
        }

        $plaintext = openssl_decrypt(
            $rawCipher,
            self::CIPHER,
            $this->keyBytes,
            OPENSSL_RAW_DATA,
            $iv,
            $tag,
            $aad
        );
        if (!is_string($plaintext)) {
            throw new RuntimeException('Failed to decrypt credentials (authentication tag mismatch)');
        }

        return $plaintext;
    }
}
