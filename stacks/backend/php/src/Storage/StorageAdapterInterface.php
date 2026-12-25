<?php

declare(strict_types=1);

namespace Aya\Storage;

interface StorageAdapterInterface
{
    /**
     * @param resource $stream
     */
    public function putStream(string $storageKey, mixed $stream, int $byteSize, string $mimeType): void;

    /**
     * @return resource
     */
    public function getStream(string $storageKey): mixed;

    public function exists(string $storageKey): bool;

    public function delete(string $storageKey): void;

    public function driverName(): string;
}
