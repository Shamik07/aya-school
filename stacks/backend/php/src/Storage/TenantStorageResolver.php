<?php

declare(strict_types=1);

namespace Aya\Storage;

use Aya\Config\AppConfig;
use Aya\Security\SecretBox;
use PDO;
use RuntimeException;

/**
 * Resolves per-tenant BYO storage adapters (default R2/local, Google Workspace Shared Drive, or custom S3)
 * and routes per-version reads to the exact driver that stored each version.
 */
final class TenantStorageResolver
{
    public const MIN_UPLOAD_BYTES = 1048576; // 1 MiB
    public const VALID_DRIVERS = ['default', 'google_drive', 's3_custom'];

    /** @var array<int, array<string, mixed>|null> */
    private array $configCache = [];

    public function __construct(
        private readonly PDO $pdo,
        private readonly StorageAdapterInterface $defaultAdapter,
        private readonly AppConfig $config,
        private readonly ?SecretBox $secretBox = null
    ) {
    }

    public function defaultAdapter(): StorageAdapterInterface
    {
        return $this->defaultAdapter;
    }

    public function invalidateCache(int $schoolId): void
    {
        unset($this->configCache[$schoolId]);
    }

    public function serverUploadCeilingBytes(): int
    {
        return max($this->config->dmsMaxUploadBytes, $this->config->dmsMaxUploadCeilingBytes);
    }

    public function maxUploadBytesForSchool(int $schoolId): int
    {
        $row = $this->loadTenantRow($schoolId);
        $ceiling = $this->serverUploadCeilingBytes();
        if ($row !== null && isset($row['max_upload_bytes']) && is_numeric($row['max_upload_bytes'])) {
            $override = (int) $row['max_upload_bytes'];
            if ($override >= self::MIN_UPLOAD_BYTES) {
                return min($override, $ceiling);
            }
        }
        return min($this->config->dmsMaxUploadBytes, $ceiling);
    }

    public function isByoStorageActive(int $schoolId): bool
    {
        $row = $this->loadTenantRow($schoolId);
        if ($row === null) {
            return false;
        }
        $driver = (string) ($row['storage_driver'] ?? 'default');
        return in_array($driver, ['google_drive', 's3_custom'], true);
    }

    /**
     * Adapter used for new uploads / generated PDFs for this school.
     */
    public function forSchoolWrite(int $schoolId): StorageAdapterInterface
    {
        $row = $this->loadTenantRow($schoolId);
        if ($row === null) {
            return $this->defaultAdapter;
        }

        $driver = (string) ($row['storage_driver'] ?? 'default');
        if ($driver === 'default' || $driver === '') {
            return $this->defaultAdapter;
        }

        return $this->buildAdapterFromRow($schoolId, $row);
    }

    /**
     * Adapter used for reading/deleting a specific version, preserving mixed-storage continuity
     * when a tenant migrates from Aya R2/local to Google Drive or custom S3.
     */
    public function forVersionRead(int $schoolId, string $versionStorageDriver): StorageAdapterInterface
    {
        $normalized = strtolower(trim($versionStorageDriver));
        if ($normalized === '' || $normalized === $this->defaultAdapter->driverName()) {
            return $this->defaultAdapter;
        }

        if ($normalized === 'local') {
            return new LocalDiskStorageAdapter($this->config->dmsLocalRoot);
        }

        $row = $this->loadTenantRow($schoolId);
        if ($row !== null) {
            $configuredDriver = (string) ($row['storage_driver'] ?? 'default');
            if (
                ($normalized === 'google_drive' && $configuredDriver === 'google_drive')
                || (($normalized === 's3' || $normalized === 's3_custom') && $configuredDriver === 's3_custom')
            ) {
                return $this->buildAdapterFromRow($schoolId, $row);
            }
        }

        return $this->defaultAdapter;
    }

    /**
     * Builds an adapter from raw (unencrypted) payload for live connection testing before save.
     *
     * @param array<string, mixed> $credentials
     */
    public function buildAdapterFromCredentials(int $schoolId, string $driver, array $credentials): StorageAdapterInterface
    {
        return match ($driver) {
            'google_drive' => new GoogleDriveStorageAdapter(
                pdo: $this->pdo,
                schoolId: $schoolId,
                driveId: (string) ($credentials['drive_id'] ?? ''),
                rootFolderId: (string) ($credentials['root_folder_id'] ?? ''),
                clientEmail: (string) ($credentials['client_email'] ?? ''),
                privateKeyPem: (string) ($credentials['private_key'] ?? ''),
            ),
            's3_custom' => new S3CompatibleStorageAdapter(
                endpoint: (string) ($credentials['endpoint'] ?? ''),
                bucket: (string) ($credentials['bucket'] ?? ''),
                region: (string) ($credentials['region'] ?? 'auto'),
                accessKey: (string) ($credentials['access_key'] ?? ''),
                secretKey: (string) ($credentials['secret_key'] ?? ''),
            ),
            default => $this->defaultAdapter,
        };
    }

    /**
     * @return array<string, mixed>|null
     */
    public function loadTenantRow(int $schoolId): ?array
    {
        if (array_key_exists($schoolId, $this->configCache)) {
            return $this->configCache[$schoolId];
        }

        try {
            $stmt = $this->pdo->prepare(
                'SELECT config_id, school_id, storage_driver, max_upload_bytes, quota_bytes,
                        display_label, config_json_encrypted, config_iv, config_tag,
                        connection_status, last_tested_at, last_error, updated_by_prime_id, updated_at
                 FROM dms_tenant_storage_configs
                 WHERE school_id = :school_id
                 LIMIT 1'
            );
            $stmt->execute([':school_id' => $schoolId]);
            $row = $stmt->fetch(PDO::FETCH_ASSOC);
            $this->configCache[$schoolId] = is_array($row) ? $row : null;
        } catch (\PDOException) {
            // Table may not exist yet on un-migrated test schemas; fall back cleanly.
            $this->configCache[$schoolId] = null;
        }

        return $this->configCache[$schoolId];
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    public function decryptRowCredentials(array $row): array
    {
        $cipher = $row['config_json_encrypted'] ?? null;
        $iv = $row['config_iv'] ?? null;
        $tag = $row['config_tag'] ?? null;
        if (!is_string($cipher) || $cipher === '' || !is_string($iv) || !is_string($tag)) {
            return [];
        }

        $json = $this->requireSecretBox()->decrypt($cipher, $iv, $tag);
        $decoded = json_decode($json, true);
        if (!is_array($decoded)) {
            throw new RuntimeException('Decrypted tenant storage configuration is invalid JSON');
        }
        return $decoded;
    }

    public function requireSecretBox(): SecretBox
    {
        if ($this->secretBox !== null) {
            return $this->secretBox;
        }
        return new SecretBox($this->config->requireStorageEncryptionKey());
    }

    /**
     * @param array<string, mixed> $row
     */
    private function buildAdapterFromRow(int $schoolId, array $row): StorageAdapterInterface
    {
        $driver = (string) ($row['storage_driver'] ?? 'default');
        $creds = $this->decryptRowCredentials($row);
        return $this->buildAdapterFromCredentials($schoolId, $driver, $creds);
    }
}
