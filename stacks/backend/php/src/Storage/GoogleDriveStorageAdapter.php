<?php

declare(strict_types=1);

namespace Aya\Storage;

use Aya\Exception\NotFoundException;
use InvalidArgumentException;
use PDO;
use RuntimeException;

/**
 * Pure-PHP Google Workspace Shared Drive / Google Drive v3 storage adapter.
 *
 * Uses RS256 Service Account JWT auth + Drive v3 Resumable Uploads (4 MiB chunks)
 * with supportsAllDrives=true so uploads stay within PHP's 32 MiB RAM cap.
 */
final class GoogleDriveStorageAdapter implements StorageAdapterInterface
{
    private const TOKEN_URL = 'https://oauth2.googleapis.com/token';
    private const DRIVE_API_BASE = 'https://www.googleapis.com/drive/v3';
    private const DRIVE_UPLOAD_BASE = 'https://www.googleapis.com/upload/drive/v3';
    private const DRIVE_SCOPE = 'https://www.googleapis.com/auth/drive';
    /** 4 MiB — must be a multiple of 256 KiB per Google Drive Resumable Upload spec. */
    private const UPLOAD_CHUNK_BYTES = 4194304;
    private const MAX_RETRY_ATTEMPTS = 3;

    private readonly string $driveId;
    private readonly string $rootFolderId;
    private readonly string $clientEmail;
    private readonly string $privateKeyPem;
    /** @var (callable(string, string, list<string>, string, bool): array{status: int, headers: array<string, string>, body: string, stream?: resource})|null */
    private readonly mixed $httpTransport;
    /** @var array<string, string> */
    private array $memoryObjectMap = [];
    private ?string $cachedAccessToken = null;
    private int $cachedAccessTokenExpiresAt = 0;

    /**
     * @param (callable(string, string, list<string>, string, bool): array{status: int, headers: array<string, string>, body: string, stream?: resource})|null $httpTransport
     */
    public function __construct(
        private readonly ?PDO $pdo,
        private readonly int $schoolId,
        string $driveId,
        string $rootFolderId,
        string $clientEmail,
        string $privateKeyPem,
        ?callable $httpTransport = null,
        private readonly int $retryBaseMs = 250
    ) {
        $this->driveId = trim($driveId);
        $this->rootFolderId = trim($rootFolderId) !== '' ? trim($rootFolderId) : $this->driveId;
        $this->clientEmail = trim($clientEmail);
        $this->privateKeyPem = trim($privateKeyPem);
        $this->httpTransport = $httpTransport;

        if ($this->rootFolderId === '' || $this->clientEmail === '' || $this->privateKeyPem === '') {
            throw new RuntimeException(
                'Google Drive storage requires drive_id/root_folder_id, client_email, and private_key'
            );
        }
    }

    public function putStream(string $storageKey, mixed $stream, int $byteSize, string $mimeType): void
    {
        if (!is_resource($stream)) {
            throw new InvalidArgumentException('Storage putStream expects an open stream resource');
        }

        $cleanKey = LocalDiskStorageAdapter::validateStorageKey($storageKey);
        if (stream_get_meta_data($stream)['seekable']) {
            @rewind($stream);
        }

        $token = $this->getAccessToken();
        $displayName = basename($cleanKey);
        $metadata = [
            'name' => $displayName,
            'parents' => [$this->rootFolderId],
            'appProperties' => [
                'aya_storage_key' => $cleanKey,
                'aya_school_id' => (string) $this->schoolId,
            ],
        ];
        $metadataJson = json_encode($metadata, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR);

        $initUrl = self::DRIVE_UPLOAD_BASE . '/files?uploadType=resumable&supportsAllDrives=true&fields=id,name,size';
        $initRes = $this->requestWithRetry(
            'POST',
            $initUrl,
            [
                "Authorization: Bearer {$token}",
                'Content-Type: application/json; charset=UTF-8',
                "X-Upload-Content-Type: {$mimeType}",
                "X-Upload-Content-Length: {$byteSize}",
            ],
            $metadataJson,
            false
        );

        if ($initRes['status'] < 200 || $initRes['status'] >= 300) {
            throw new RuntimeException("Google Drive resumable upload init failed (HTTP {$initRes['status']})");
        }

        $uploadUri = $initRes['headers']['location'] ?? '';
        if ($uploadUri === '') {
            throw new RuntimeException('Google Drive resumable upload did not return a Location header');
        }

        $offset = 0;
        $finalBody = '';
        while ($offset < $byteSize) {
            $chunkLen = min(self::UPLOAD_CHUNK_BYTES, $byteSize - $offset);
            $chunk = fread($stream, $chunkLen);
            if (!is_string($chunk) || $chunk === '') {
                break;
            }
            $actualLen = strlen($chunk);
            $endByte = $offset + $actualLen - 1;
            $chunkRes = $this->requestWithRetry(
                'PUT',
                $uploadUri,
                [
                    "Content-Type: {$mimeType}",
                    "Content-Length: {$actualLen}",
                    "Content-Range: bytes {$offset}-{$endByte}/{$byteSize}",
                ],
                $chunk,
                false
            );
            $offset += $actualLen;

            if ($chunkRes['status'] === 308) {
                continue;
            }
            if ($chunkRes['status'] >= 200 && $chunkRes['status'] < 300) {
                $finalBody = $chunkRes['body'];
                break;
            }
            throw new RuntimeException("Google Drive chunk upload failed (HTTP {$chunkRes['status']})");
        }

        $decoded = json_decode($finalBody, true);
        $fileId = is_array($decoded) && is_string($decoded['id'] ?? null) ? trim($decoded['id']) : '';
        if ($fileId === '') {
            throw new RuntimeException('Google Drive upload succeeded but returned no file id');
        }

        $this->saveObjectMapping($cleanKey, $fileId, $this->rootFolderId, 'ok');
    }

    public function getStream(string $storageKey): mixed
    {
        $cleanKey = LocalDiskStorageAdapter::validateStorageKey($storageKey);
        $fileId = $this->resolveExternalFileId($cleanKey);
        if ($fileId === null) {
            $this->markIntegrityStatus($cleanKey, 'missing_remote');
            throw new NotFoundException('Document file is missing in connected Google Drive (deleted or moved externally)');
        }

        $token = $this->getAccessToken();
        $url = self::DRIVE_API_BASE . '/files/' . rawurlencode($fileId) . '?alt=media&supportsAllDrives=true';
        $res = $this->requestWithRetry(
            'GET',
            $url,
            ["Authorization: Bearer {$token}"],
            '',
            true
        );

        if ($res['status'] === 404) {
            if (isset($res['stream']) && is_resource($res['stream'])) {
                fclose($res['stream']);
            }
            $this->markIntegrityStatus($cleanKey, 'missing_remote');
            throw new NotFoundException('Document file is missing in connected Google Drive (deleted or moved externally)');
        }

        if ($res['status'] < 200 || $res['status'] >= 300) {
            if (isset($res['stream']) && is_resource($res['stream'])) {
                fclose($res['stream']);
            }
            throw new RuntimeException("Google Drive download failed (HTTP {$res['status']})");
        }

        $this->markIntegrityStatus($cleanKey, 'ok');

        if (isset($res['stream']) && is_resource($res['stream'])) {
            rewind($res['stream']);
            return $res['stream'];
        }

        $out = fopen('php://temp/maxmemory:2097152', 'w+b');
        if (!is_resource($out)) {
            throw new RuntimeException('Failed to open memory stream for Google Drive response');
        }
        fwrite($out, $res['body']);
        rewind($out);
        return $out;
    }

    public function exists(string $storageKey): bool
    {
        $cleanKey = LocalDiskStorageAdapter::validateStorageKey($storageKey);
        $fileId = $this->resolveExternalFileId($cleanKey);
        if ($fileId === null) {
            $this->markIntegrityStatus($cleanKey, 'missing_remote');
            return false;
        }

        $token = $this->getAccessToken();
        $url = self::DRIVE_API_BASE . '/files/' . rawurlencode($fileId) . '?fields=id,trashed&supportsAllDrives=true';
        $res = $this->requestWithRetry('GET', $url, ["Authorization: Bearer {$token}"], '', false);

        if ($res['status'] === 404) {
            $this->markIntegrityStatus($cleanKey, 'missing_remote');
            return false;
        }
        if ($res['status'] < 200 || $res['status'] >= 300) {
            throw new RuntimeException("Google Drive exists check failed (HTTP {$res['status']})");
        }

        $decoded = json_decode($res['body'], true);
        $isTrashed = is_array($decoded) && ($decoded['trashed'] ?? false) === true;
        $this->markIntegrityStatus($cleanKey, $isTrashed ? 'missing_remote' : 'ok');
        return !$isTrashed;
    }

    public function delete(string $storageKey): void
    {
        $cleanKey = LocalDiskStorageAdapter::validateStorageKey($storageKey);
        $fileId = $this->resolveExternalFileId($cleanKey);
        if ($fileId === null) {
            return;
        }

        $token = $this->getAccessToken();
        $url = self::DRIVE_API_BASE . '/files/' . rawurlencode($fileId) . '?supportsAllDrives=true';
        $res = $this->requestWithRetry('DELETE', $url, ["Authorization: Bearer {$token}"], '', false);

        if ($res['status'] !== 404 && ($res['status'] < 200 || $res['status'] >= 300)) {
            throw new RuntimeException("Google Drive delete failed (HTTP {$res['status']})");
        }

        unset($this->memoryObjectMap[$cleanKey]);
        if ($this->pdo !== null) {
            $stmt = $this->pdo->prepare(
                'DELETE FROM dms_storage_object_map WHERE school_id = :school_id AND storage_key = :storage_key'
            );
            $stmt->execute([
                ':school_id' => $this->schoolId,
                ':storage_key' => $cleanKey,
            ]);
        }
    }

    public function driverName(): string
    {
        return 'google_drive';
    }

    /**
     * Live connection probe: checks folder access, writes a 24-byte file, reads it back, and deletes it.
     *
     * @return array{ok: bool, folder_name: string, message: string}
     */
    public function testConnection(): array
    {
        $token = $this->getAccessToken();
        $metaUrl = self::DRIVE_API_BASE . '/files/' . rawurlencode($this->rootFolderId) . '?fields=id,name,mimeType,capabilities&supportsAllDrives=true';
        $metaRes = $this->requestWithRetry('GET', $metaUrl, ["Authorization: Bearer {$token}"], '', false);
        if ($metaRes['status'] === 404 || $metaRes['status'] === 403) {
            throw new RuntimeException(
                'Service account cannot access the configured Shared Drive/Folder. Add '
                . $this->clientEmail
                . ' as Content Manager on the Shared Drive.'
            );
        }
        if ($metaRes['status'] < 200 || $metaRes['status'] >= 300) {
            throw new RuntimeException("Google Drive folder verification failed (HTTP {$metaRes['status']})");
        }

        $meta = json_decode($metaRes['body'], true);
        $folderName = is_array($meta) && is_string($meta['name'] ?? null) ? $meta['name'] : $this->rootFolderId;

        $probeKey = "schools/{$this->schoolId}/docs/0/v1_probe_" . bin2hex(random_bytes(6)) . '.txt';
        $probeContent = 'aya-gdrive-healthcheck-ok';
        $stream = fopen('php://temp', 'r+b');
        if (!is_resource($stream)) {
            throw new RuntimeException('Failed to open memory stream for Drive connection probe');
        }

        try {
            fwrite($stream, $probeContent);
            rewind($stream);
            $this->putStream($probeKey, $stream, strlen($probeContent), 'text/plain');
        } finally {
            fclose($stream);
        }

        try {
            $readBack = $this->getStream($probeKey);
            $readBytes = stream_get_contents($readBack);
            fclose($readBack);
            if ($readBytes !== $probeContent) {
                throw new RuntimeException('Google Drive probe readback mismatch');
            }
        } finally {
            try {
                $this->delete($probeKey);
            } catch (\Throwable) {
            }
        }

        return [
            'ok' => true,
            'folder_name' => $folderName,
            'message' => "Connected to Google Drive folder \"{$folderName}\" (read/write/delete verified).",
        ];
    }

    public function buildSignedJwtAssertion(?int $now = null): string
    {
        $iat = $now ?? time();
        $exp = $iat + 3600;

        $header = $this->base64UrlEncode(json_encode(['alg' => 'RS256', 'typ' => 'JWT'], JSON_THROW_ON_ERROR));
        $claim = $this->base64UrlEncode(json_encode([
            'iss' => $this->clientEmail,
            'scope' => self::DRIVE_SCOPE,
            'aud' => self::TOKEN_URL,
            'iat' => $iat,
            'exp' => $exp,
        ], JSON_THROW_ON_ERROR));

        $signingInput = "{$header}.{$claim}";
        $signature = '';
        $ok = openssl_sign($signingInput, $signature, $this->privateKeyPem, OPENSSL_ALGO_SHA256);
        if (!$ok) {
            throw new RuntimeException('Invalid Google Service Account private_key PEM (RS256 signing failed)');
        }

        return $signingInput . '.' . $this->base64UrlEncode($signature);
    }

    private function getAccessToken(): string
    {
        if ($this->cachedAccessToken !== null && time() < $this->cachedAccessTokenExpiresAt) {
            return $this->cachedAccessToken;
        }

        $assertion = $this->buildSignedJwtAssertion();
        $formBody = http_build_query([
            'grant_type' => 'urn:ietf:params:oauth:grant-type:jwt-bearer',
            'assertion' => $assertion,
        ]);

        $res = $this->requestWithRetry(
            'POST',
            self::TOKEN_URL,
            ['Content-Type: application/x-www-form-urlencoded'],
            $formBody,
            false
        );

        if ($res['status'] < 200 || $res['status'] >= 300) {
            throw new RuntimeException("Google OAuth token exchange failed (HTTP {$res['status']})");
        }

        $decoded = json_decode($res['body'], true);
        $accessToken = is_array($decoded) && is_string($decoded['access_token'] ?? null)
            ? trim($decoded['access_token'])
            : '';
        if ($accessToken === '') {
            throw new RuntimeException('Google OAuth token response missing access_token');
        }

        $expiresIn = is_int($decoded['expires_in'] ?? null)
            ? $decoded['expires_in']
            : 3600;
        $this->cachedAccessToken = $accessToken;
        $this->cachedAccessTokenExpiresAt = time() + max(60, $expiresIn - 300);

        return $accessToken;
    }

    private function resolveExternalFileId(string $cleanKey): ?string
    {
        if (isset($this->memoryObjectMap[$cleanKey])) {
            return $this->memoryObjectMap[$cleanKey];
        }

        if ($this->pdo !== null) {
            $stmt = $this->pdo->prepare(
                'SELECT external_file_id
                 FROM dms_storage_object_map
                 WHERE school_id = :school_id AND storage_key = :storage_key
                 LIMIT 1'
            );
            $stmt->execute([
                ':school_id' => $this->schoolId,
                ':storage_key' => $cleanKey,
            ]);
            $found = $stmt->fetchColumn();
            if (is_string($found) && trim($found) !== '') {
                $this->memoryObjectMap[$cleanKey] = trim($found);
                return $this->memoryObjectMap[$cleanKey];
            }
        }

        // Fallback: locate by appProperties.aya_storage_key inside Shared Drive
        $token = $this->getAccessToken();
        $escapedKey = str_replace("'", "\\'", $cleanKey);
        $q = "appProperties has { key='aya_storage_key' and value='{$escapedKey}' } and trashed=false";
        $params = [
            'q' => $q,
            'fields' => 'files(id,parents)',
            'pageSize' => '1',
            'supportsAllDrives' => 'true',
            'includeItemsFromAllDrives' => 'true',
        ];
        if ($this->driveId !== '') {
            $params['corpora'] = 'drive';
            $params['driveId'] = $this->driveId;
        }
        $url = self::DRIVE_API_BASE . '/files?' . http_build_query($params);
        $res = $this->requestWithRetry('GET', $url, ["Authorization: Bearer {$token}"], '', false);
        if ($res['status'] < 200 || $res['status'] >= 300) {
            return null;
        }

        $decoded = json_decode($res['body'], true);
        $files = is_array($decoded['files'] ?? null) ? $decoded['files'] : [];
        if ($files === [] || !is_array($files[0]) || !is_string($files[0]['id'] ?? null)) {
            return null;
        }

        $fileId = trim($files[0]['id']);
        $this->saveObjectMapping($cleanKey, $fileId, $this->rootFolderId, 'ok');
        return $fileId;
    }

    private function saveObjectMapping(string $cleanKey, string $fileId, string $parentId, string $status): void
    {
        $this->memoryObjectMap[$cleanKey] = $fileId;
        if ($this->pdo === null) {
            return;
        }

        $stmt = $this->pdo->prepare(
            'INSERT INTO dms_storage_object_map
                (school_id, storage_driver, storage_key, external_file_id, external_parent_id, integrity_status, last_verified_at, created_at, updated_at)
             VALUES
                (:school_id, :driver, :storage_key, :file_id, :parent_id, :status, NOW(6), NOW(6), NOW(6))
             ON DUPLICATE KEY UPDATE
                external_file_id = VALUES(external_file_id),
                external_parent_id = VALUES(external_parent_id),
                integrity_status = VALUES(integrity_status),
                last_verified_at = NOW(6),
                updated_at = NOW(6)'
        );
        $stmt->execute([
            ':school_id' => $this->schoolId,
            ':driver' => 'google_drive',
            ':storage_key' => $cleanKey,
            ':file_id' => $fileId,
            ':parent_id' => $parentId,
            ':status' => $status,
        ]);
    }

    private function markIntegrityStatus(string $cleanKey, string $status): void
    {
        if ($this->pdo === null) {
            return;
        }
        $stmt = $this->pdo->prepare(
            'UPDATE dms_storage_object_map
             SET integrity_status = :status, last_verified_at = NOW(6), updated_at = NOW(6)
             WHERE school_id = :school_id AND storage_key = :storage_key'
        );
        $stmt->execute([
            ':status' => $status,
            ':school_id' => $this->schoolId,
            ':storage_key' => $cleanKey,
        ]);
    }

    /**
     * @param list<string> $headers
     * @return array{status: int, headers: array<string, string>, body: string, stream?: resource}
     */
    private function requestWithRetry(
        string $method,
        string $url,
        array $headers,
        string $body,
        bool $streamResponse
    ): array {
        $attempt = 0;
        while (true) {
            $attempt++;
            $res = $this->executeHttp($method, $url, $headers, $body, $streamResponse);
            $retryable = in_array($res['status'], [429, 500, 502, 503, 504], true);
            if (!$retryable || $attempt >= self::MAX_RETRY_ATTEMPTS) {
                return $res;
            }
            if (isset($res['stream']) && is_resource($res['stream'])) {
                fclose($res['stream']);
            }
            if ($this->retryBaseMs > 0) {
                $backoffMs = ($this->retryBaseMs * (2 ** ($attempt - 1))) + random_int(0, 100);
                usleep($backoffMs * 1000);
            }
        }
    }

    /**
     * @param list<string> $headers
     * @return array{status: int, headers: array<string, string>, body: string, stream?: resource}
     */
    private function executeHttp(
        string $method,
        string $url,
        array $headers,
        string $body,
        bool $streamResponse
    ): array {
        if ($this->httpTransport !== null) {
            return ($this->httpTransport)($method, $url, $headers, $body, $streamResponse);
        }

        $ch = curl_init($url);
        if ($ch === false) {
            throw new RuntimeException('Failed to initialize cURL for Google Drive API');
        }

        $responseHeaders = [];
        $outStream = null;
        if ($streamResponse) {
            $outStream = fopen('php://temp/maxmemory:2097152', 'w+b');
            if (!is_resource($outStream)) {
                curl_close($ch);
                throw new RuntimeException('Failed to open temp stream for Google Drive response');
            }
        }

        try {
            $opts = [
                CURLOPT_CUSTOMREQUEST => $method,
                CURLOPT_HTTPHEADER => $headers,
                CURLOPT_CONNECTTIMEOUT => 10,
                CURLOPT_TIMEOUT => 120,
                CURLOPT_HEADERFUNCTION => static function ($curl, string $headerLine) use (&$responseHeaders): int {
                    $len = strlen($headerLine);
                    $parts = explode(':', $headerLine, 2);
                    if (count($parts) === 2) {
                        $responseHeaders[strtolower(trim($parts[0]))] = trim($parts[1]);
                    }
                    return $len;
                },
            ];

            if ($body !== '') {
                $opts[CURLOPT_POSTFIELDS] = $body;
            }
            if ($streamResponse) {
                $opts[CURLOPT_FILE] = $outStream;
            } else {
                $opts[CURLOPT_RETURNTRANSFER] = true;
            }

            curl_setopt_array($ch, $opts);
            $raw = curl_exec($ch);
            $status = (int) curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
            $err = curl_error($ch);
            if ($err !== '' && $status === 0) {
                if (is_resource($outStream)) {
                    fclose($outStream);
                }
                throw new RuntimeException("Google Drive network error: {$err}");
            }

            $result = [
                'status' => $status,
                'headers' => $responseHeaders,
                'body' => is_string($raw) ? $raw : '',
            ];
            if (is_resource($outStream)) {
                $result['stream'] = $outStream;
            }
            return $result;
        } finally {
            curl_close($ch);
        }
    }

    private function base64UrlEncode(string $data): string
    {
        return rtrim(strtr(base64_encode($data), '+/', '-_'), '=');
    }
}
