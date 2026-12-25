<?php

declare(strict_types=1);

namespace Aya\Storage;

use Aya\Config\AppConfig;
use RuntimeException;

final class StorageFactory
{
    public static function create(AppConfig $config): StorageAdapterInterface
    {
        return match ($config->dmsStorageDriver) {
            'local' => new LocalDiskStorageAdapter($config->dmsLocalRoot),
            's3' => new S3CompatibleStorageAdapter(
                endpoint: $config->dmsS3Endpoint,
                bucket: $config->dmsS3Bucket,
                region: $config->dmsS3Region,
                accessKey: $config->dmsS3AccessKey,
                secretKey: $config->dmsS3SecretKey,
            ),
            default => throw new RuntimeException("Unsupported DMS storage driver: {$config->dmsStorageDriver}"),
        };
    }
}
