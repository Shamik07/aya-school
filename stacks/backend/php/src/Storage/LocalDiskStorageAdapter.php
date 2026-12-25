<?php

declare(strict_types=1);

namespace Aya\Storage;

use Aya\Exception\NotFoundException;
use InvalidArgumentException;
use RuntimeException;

final class LocalDiskStorageAdapter implements StorageAdapterInterface
{
    private readonly string $rootDir;

    public function __construct(string $rootDir)
    {
        $trimmed = rtrim(trim($rootDir), '/\\');
        if ($trimmed === '' || str_contains($trimmed, "\0")) {
            throw new InvalidArgumentException('Invalid local DMS storage root');
        }
        $this->rootDir = $trimmed;
    }

    public function putStream(string $storageKey, mixed $stream, int $byteSize, string $mimeType): void
    {
        if (!is_resource($stream)) {
            throw new InvalidArgumentException('Storage putStream expects an open stream resource');
        }

        $destPath = $this->resolvePath($storageKey);
        $destDir = dirname($destPath);

        if (!is_dir($destDir) && !@mkdir($destDir, 0750, true) && !is_dir($destDir)) {
            throw new RuntimeException('Failed to create DMS storage directory');
        }

        $tmpPath = @tempnam($destDir, '.aya_tmp_');
        if ($tmpPath === false) {
            throw new RuntimeException('Failed to allocate temporary staging file');
        }

        $out = @fopen($tmpPath, 'wb');
        if (!is_resource($out)) {
            @unlink($tmpPath);
            throw new RuntimeException('Failed to open temporary staging file for write');
        }

        try {
            if (stream_get_meta_data($stream)['seekable']) {
                @rewind($stream);
            }
            $copied = stream_copy_to_stream($stream, $out);
            fflush($out);
        } finally {
            fclose($out);
        }

        if ($copied === false || $copied !== $byteSize) {
            @unlink($tmpPath);
            throw new RuntimeException('Stream write length mismatch while storing document');
        }

        @chmod($tmpPath, 0640);
        if (!@rename($tmpPath, $destPath)) {
            @unlink($tmpPath);
            throw new RuntimeException('Failed to atomically move stored document into place');
        }
    }

    public function getStream(string $storageKey): mixed
    {
        $path = $this->resolvePath($storageKey);
        if (!is_file($path) || !is_readable($path)) {
            throw new NotFoundException('Document file content not found in storage');
        }

        $stream = @fopen($path, 'rb');
        if (!is_resource($stream)) {
            throw new RuntimeException('Failed to open stored document stream');
        }

        return $stream;
    }

    public function exists(string $storageKey): bool
    {
        $path = $this->resolvePath($storageKey);
        return is_file($path);
    }

    public function delete(string $storageKey): void
    {
        $path = $this->resolvePath($storageKey);
        if (is_file($path)) {
            @unlink($path);
        }
    }

    public function driverName(): string
    {
        return 'local';
    }

    public static function validateStorageKey(string $storageKey): string
    {
        if (
            $storageKey === ''
            || strlen($storageKey) > 512
            || str_contains($storageKey, "\0")
            || str_contains($storageKey, '\\')
            || str_starts_with($storageKey, '/')
            || str_ends_with($storageKey, '/')
            || str_contains($storageKey, '//')
        ) {
            throw new InvalidArgumentException('Invalid DMS storage key');
        }

        $segments = explode('/', $storageKey);
        foreach ($segments as $segment) {
            if ($segment === '' || $segment === '.' || $segment === '..' || str_contains($segment, '..')) {
                throw new InvalidArgumentException('Path traversal is not permitted in DMS storage key');
            }
            if (preg_match('/^[A-Za-z0-9._-]+$/', $segment) !== 1) {
                throw new InvalidArgumentException('Non-canonical characters in DMS storage key');
            }
        }

        return $storageKey;
    }

    private function resolvePath(string $storageKey): string
    {
        $cleanKey = self::validateStorageKey($storageKey);
        return $this->rootDir . DIRECTORY_SEPARATOR . str_replace('/', DIRECTORY_SEPARATOR, $cleanKey);
    }
}
