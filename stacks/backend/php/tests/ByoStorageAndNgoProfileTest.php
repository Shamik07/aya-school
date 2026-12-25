<?php

declare(strict_types=1);

namespace Aya\Tests;

use Aya\Config\AppConfig;
use Aya\Exception\NotFoundException;
use Aya\Security\SecretBox;
use Aya\Storage\GoogleDriveStorageAdapter;
use PHPUnit\Framework\TestCase;
use RuntimeException;

final class ByoStorageAndNgoProfileTest extends TestCase
{
    private string $testPrivateKeyPem = '';

    protected function setUp(): void
    {
        $res = openssl_pkey_new([
            'private_key_bits' => 2048,
            'private_key_type' => OPENSSL_KEYTYPE_RSA,
        ]);
        self::assertNotFalse($res);
        $pem = '';
        self::assertTrue(openssl_pkey_export($res, $pem));
        $this->testPrivateKeyPem = $pem;
    }

    public function testSecretBoxEncryptDecryptAndTamperDetection(): void
    {
        $box = new SecretBox('test-secret-key-at-least-32-bytes-long');
        $payload = json_encode(['drive_id' => '0ABcDef', 'private_key' => 'SECRET_KEY'], JSON_THROW_ON_ERROR);

        $enc = $box->encrypt($payload);
        self::assertNotSame($payload, $enc['ciphertext']);
        self::assertSame(24, strlen($enc['iv']));
        self::assertSame(32, strlen($enc['tag']));

        $dec = $box->decrypt($enc['ciphertext'], $enc['iv'], $enc['tag']);
        self::assertSame($payload, $dec);

        // Tampering with auth tag must fail closed
        $tamperedTag = substr($enc['tag'], 0, 30) . ($enc['tag'][31] === 'a' ? 'bb' : 'aa');
        $this->expectException(RuntimeException::class);
        $box->decrypt($enc['ciphertext'], $enc['iv'], $tamperedTag);
    }

    public function testGoogleDriveAdapterPutGetExistsDeleteAndRetry(): void
    {
        $calls = [];
        $storedBody = '';
        $tokenAttempts = 0;

        $transport = static function (
            string $method,
            string $url,
            array $headers,
            string $body,
            bool $streamResponse
        ) use (&$calls, &$storedBody, &$tokenAttempts): array {
            $calls[] = [$method, $url];

            if (str_contains($url, 'oauth2.googleapis.com/token')) {
                $tokenAttempts++;
                if ($tokenAttempts === 1) {
                    // Simulate transient 429 rate-limit on first call
                    return ['status' => 429, 'headers' => [], 'body' => 'rate limited'];
                }
                return [
                    'status' => 200,
                    'headers' => [],
                    'body' => json_encode(['access_token' => 'ya29.test-token', 'expires_in' => 3600], JSON_THROW_ON_ERROR),
                ];
            }

            if ($method === 'POST' && str_contains($url, 'uploadType=resumable')) {
                return [
                    'status' => 200,
                    'headers' => ['location' => 'https://upload.example.test/session-1'],
                    'body' => '',
                ];
            }

            if ($method === 'PUT' && $url === 'https://upload.example.test/session-1') {
                $storedBody .= $body;
                return [
                    'status' => 200,
                    'headers' => [],
                    'body' => json_encode(['id' => 'drive-file-999', 'name' => 'v1_test.pdf'], JSON_THROW_ON_ERROR),
                ];
            }

            if ($method === 'GET' && str_contains($url, '/files/drive-file-999?alt=media')) {
                $stream = fopen('php://temp', 'w+b');
                self::assertIsResource($stream);
                fwrite($stream, $storedBody);
                rewind($stream);
                return ['status' => 200, 'headers' => [], 'body' => '', 'stream' => $stream];
            }

            if ($method === 'GET' && str_contains($url, '/files/drive-file-999?fields=id,trashed')) {
                return [
                    'status' => 200,
                    'headers' => [],
                    'body' => json_encode(['id' => 'drive-file-999', 'trashed' => false], JSON_THROW_ON_ERROR),
                ];
            }

            if ($method === 'DELETE' && str_contains($url, '/files/drive-file-999')) {
                $storedBody = '';
                return ['status' => 204, 'headers' => [], 'body' => ''];
            }

            return ['status' => 404, 'headers' => [], 'body' => 'not found'];
        };

        $adapter = new GoogleDriveStorageAdapter(
            pdo: null,
            schoolId: 7,
            driveId: '0ADrive123',
            rootFolderId: '0ADrive123',
            clientEmail: 'aya-dms@ngo-project.iam.gserviceaccount.com',
            privateKeyPem: $this->testPrivateKeyPem,
            httpTransport: $transport,
            retryBaseMs: 0
        );

        self::assertSame('google_drive', $adapter->driverName());

        // Verify RS256 JWT has 3 base64url segments
        $jwt = $adapter->buildSignedJwtAssertion(1700000000);
        self::assertCount(3, explode('.', $jwt));

        // Upload stream
        $in = fopen('php://temp', 'r+b');
        self::assertIsResource($in);
        $content = '%PDF-1.4 NGO-80G-TEST-DOCUMENT';
        fwrite($in, $content);
        rewind($in);
        $adapter->putStream('schools/7/docs/10/v1_test.pdf', $in, strlen($content), 'application/pdf');
        fclose($in);

        self::assertSame(2, $tokenAttempts, 'Should retry transient 429 and cache access token');
        self::assertTrue($adapter->exists('schools/7/docs/10/v1_test.pdf'));

        // Download stream
        $out = $adapter->getStream('schools/7/docs/10/v1_test.pdf');
        self::assertSame($content, stream_get_contents($out));
        fclose($out);

        // Delete
        $adapter->delete('schools/7/docs/10/v1_test.pdf');
        self::assertSame('', $storedBody);
    }

    public function testGoogleDriveMissingRemoteFileThrowsNotFound(): void
    {
        $transport = static function (string $method, string $url): array {
            if (str_contains($url, 'oauth2.googleapis.com/token')) {
                return [
                    'status' => 200,
                    'headers' => [],
                    'body' => json_encode(['access_token' => 'ya29.tok', 'expires_in' => 3600], JSON_THROW_ON_ERROR),
                ];
            }
            if (str_contains($url, '/files?')) {
                return ['status' => 200, 'headers' => [], 'body' => json_encode(['files' => []], JSON_THROW_ON_ERROR)];
            }
            return ['status' => 404, 'headers' => [], 'body' => 'not found'];
        };

        $adapter = new GoogleDriveStorageAdapter(
            pdo: null,
            schoolId: 7,
            driveId: '0ADrive123',
            rootFolderId: '0ADrive123',
            clientEmail: 'aya-dms@ngo-project.iam.gserviceaccount.com',
            privateKeyPem: $this->testPrivateKeyPem,
            httpTransport: $transport,
            retryBaseMs: 0
        );

        $this->expectException(NotFoundException::class);
        $adapter->getStream('schools/7/docs/99/v1_deleted.pdf');
    }

    public function testAppConfigUploadCeilingAndEncryptionKeyFallback(): void
    {
        $testSecret = str_repeat('a', 32);
        $cfg = new AppConfig(
            env: 'test',
            debug: false,
            authSecret: $testSecret,
            sessionTtlSeconds: 3600,
            allowedOrigins: ['https://aya.shamik.app'],
            dmsMaxUploadBytes: 10485760,
            dmsMaxUploadCeilingBytes: 104857600,
            storageEncryptionKey: '',
        );

        self::assertSame(104857600, $cfg->dmsMaxUploadCeilingBytes);
        self::assertSame($testSecret, $cfg->requireStorageEncryptionKey());
    }
}
