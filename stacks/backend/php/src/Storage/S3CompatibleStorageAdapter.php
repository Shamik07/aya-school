<?php

declare(strict_types=1);

namespace Aya\Storage;

use Aya\Exception\NotFoundException;
use DateTimeImmutable;
use DateTimeZone;
use InvalidArgumentException;
use RuntimeException;

final class S3CompatibleStorageAdapter implements StorageAdapterInterface
{
    private readonly string $endpoint;
    private readonly string $bucket;
    private readonly string $region;
    private readonly string $accessKey;
    private readonly string $secretKey;

    public function __construct(
        string $endpoint,
        string $bucket,
        string $region,
        string $accessKey,
        string $secretKey
    ) {
        $this->endpoint = rtrim(trim($endpoint), '/');
        $this->bucket = trim($bucket);
        $this->region = trim($region) !== '' ? trim($region) : 'auto';
        $this->accessKey = trim($accessKey);
        $this->secretKey = trim($secretKey);

        if (
            $this->endpoint === ''
            || $this->bucket === ''
            || $this->accessKey === ''
            || $this->secretKey === ''
        ) {
            throw new RuntimeException(
                'S3 storage driver selected but AYA_DMS_S3_ENDPOINT, AYA_DMS_S3_BUCKET, AYA_DMS_S3_ACCESS_KEY, or AYA_DMS_S3_SECRET_KEY is missing'
            );
        }

        $parsed = parse_url($this->endpoint);
        if (!is_array($parsed) || empty($parsed['scheme']) || empty($parsed['host'])) {
            throw new RuntimeException('Invalid AYA_DMS_S3_ENDPOINT URL');
        }
    }

    public function putStream(string $storageKey, mixed $stream, int $byteSize, string $mimeType): void
    {
        if (!is_resource($stream)) {
            throw new InvalidArgumentException('Storage putStream expects an open stream resource');
        }

        $cleanKey = LocalDiskStorageAdapter::validateStorageKey($storageKey);
        $payloadHash = 'UNSIGNED-PAYLOAD';
        if (stream_get_meta_data($stream)['seekable']) {
            @rewind($stream);
            $ctx = hash_init('sha256');
            hash_update_stream($ctx, $stream);
            $payloadHash = hash_final($ctx);
            @rewind($stream);
        }

        $extraHeaders = [
            'content-type' => $mimeType,
            'content-length' => (string) $byteSize,
        ];

        $signed = $this->buildSignedRequest('PUT', $cleanKey, $payloadHash, $extraHeaders);
        $ch = curl_init($signed['url']);
        if ($ch === false) {
            throw new RuntimeException('Failed to initialize cURL for S3 upload');
        }

        try {
            curl_setopt_array($ch, [
                CURLOPT_UPLOAD => true,
                CURLOPT_CUSTOMREQUEST => 'PUT',
                CURLOPT_INFILE => $stream,
                CURLOPT_INFILESIZE => $byteSize,
                CURLOPT_HTTPHEADER => $signed['headerLines'],
                CURLOPT_RETURNTRANSFER => true,
                CURLOPT_CONNECTTIMEOUT => 10,
                CURLOPT_TIMEOUT => 120,
            ]);
            curl_exec($ch);
            $status = (int) curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
            $err = curl_error($ch);
            if ($err !== '' || $status < 200 || $status >= 300) {
                throw new RuntimeException("S3 putStream failed (HTTP {$status})");
            }
        } finally {
            curl_close($ch);
        }
    }

    public function getStream(string $storageKey): mixed
    {
        $cleanKey = LocalDiskStorageAdapter::validateStorageKey($storageKey);
        $signed = $this->buildSignedRequest('GET', $cleanKey, 'UNSIGNED-PAYLOAD');

        $out = fopen('php://temp/maxmemory:2097152', 'w+b');
        if (!is_resource($out)) {
            throw new RuntimeException('Failed to open temporary stream for S3 download');
        }

        $ch = curl_init($signed['url']);
        if ($ch === false) {
            fclose($out);
            throw new RuntimeException('Failed to initialize cURL for S3 download');
        }

        try {
            curl_setopt_array($ch, [
                CURLOPT_HTTPGET => true,
                CURLOPT_HTTPHEADER => $signed['headerLines'],
                CURLOPT_FILE => $out,
                CURLOPT_CONNECTTIMEOUT => 10,
                CURLOPT_TIMEOUT => 120,
            ]);
            curl_exec($ch);
            $status = (int) curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
            $err = curl_error($ch);
            if ($status === 404) {
                fclose($out);
                throw new NotFoundException('Document file content not found in S3 storage');
            }
            if ($err !== '' || $status < 200 || $status >= 300) {
                fclose($out);
                throw new RuntimeException("S3 getStream failed (HTTP {$status})");
            }
        } finally {
            curl_close($ch);
        }

        rewind($out);
        return $out;
    }

    public function exists(string $storageKey): bool
    {
        $cleanKey = LocalDiskStorageAdapter::validateStorageKey($storageKey);
        $signed = $this->buildSignedRequest('HEAD', $cleanKey, 'UNSIGNED-PAYLOAD');

        $ch = curl_init($signed['url']);
        if ($ch === false) {
            throw new RuntimeException('Failed to initialize cURL for S3 HEAD');
        }

        try {
            curl_setopt_array($ch, [
                CURLOPT_NOBODY => true,
                CURLOPT_CUSTOMREQUEST => 'HEAD',
                CURLOPT_HTTPHEADER => $signed['headerLines'],
                CURLOPT_RETURNTRANSFER => true,
                CURLOPT_CONNECTTIMEOUT => 10,
                CURLOPT_TIMEOUT => 30,
            ]);
            curl_exec($ch);
            $status = (int) curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
            if ($status === 404) {
                return false;
            }
            if ($status >= 200 && $status < 300) {
                return true;
            }
            throw new RuntimeException("S3 exists check failed (HTTP {$status})");
        } finally {
            curl_close($ch);
        }
    }

    public function delete(string $storageKey): void
    {
        $cleanKey = LocalDiskStorageAdapter::validateStorageKey($storageKey);
        $signed = $this->buildSignedRequest('DELETE', $cleanKey, 'UNSIGNED-PAYLOAD');

        $ch = curl_init($signed['url']);
        if ($ch === false) {
            throw new RuntimeException('Failed to initialize cURL for S3 DELETE');
        }

        try {
            curl_setopt_array($ch, [
                CURLOPT_CUSTOMREQUEST => 'DELETE',
                CURLOPT_HTTPHEADER => $signed['headerLines'],
                CURLOPT_RETURNTRANSFER => true,
                CURLOPT_CONNECTTIMEOUT => 10,
                CURLOPT_TIMEOUT => 30,
            ]);
            curl_exec($ch);
            $status = (int) curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
            if ($status !== 404 && ($status < 200 || $status >= 300)) {
                throw new RuntimeException("S3 delete failed (HTTP {$status})");
            }
        } finally {
            curl_close($ch);
        }
    }

    public function driverName(): string
    {
        return 's3';
    }

    /**
     * @param array<string, string> $extraHeaders
     * @return array{url: string, headers: array<string, string>, headerLines: list<string>}
     */
    public function buildSignedRequest(
        string $method,
        string $storageKey,
        string $payloadHash,
        array $extraHeaders = [],
        ?DateTimeImmutable $now = null
    ): array {
        $cleanKey = LocalDiskStorageAdapter::validateStorageKey($storageKey);
        $parsed = parse_url($this->endpoint);
        $scheme = is_array($parsed) && isset($parsed['scheme']) ? (string) $parsed['scheme'] : 'https';
        $host = is_array($parsed) && isset($parsed['host']) ? (string) $parsed['host'] : '';
        $port = is_array($parsed) && isset($parsed['port']) ? (int) $parsed['port'] : null;
        $basePath = is_array($parsed) && isset($parsed['path']) ? rtrim((string) $parsed['path'], '/') : '';

        $hostHeader = $port !== null ? "{$host}:{$port}" : $host;
        $encodedKey = implode('/', array_map('rawurlencode', explode('/', $cleanKey)));
        $canonicalUri = $basePath . '/' . rawurlencode($this->bucket) . '/' . $encodedKey;
        $url = "{$scheme}://{$hostHeader}{$canonicalUri}";

        $dt = ($now ?? new DateTimeImmutable('now', new DateTimeZone('UTC')))->setTimezone(new DateTimeZone('UTC'));
        $amzDate = $dt->format('Ymd\THis\Z');
        $dateStamp = $dt->format('Ymd');

        $headers = [
            'host' => $hostHeader,
            'x-amz-content-sha256' => $payloadHash,
            'x-amz-date' => $amzDate,
        ];
        foreach ($extraHeaders as $k => $v) {
            $headers[strtolower(trim($k))] = trim($v);
        }
        ksort($headers);

        $canonicalHeaders = '';
        $signedHeadersList = [];
        foreach ($headers as $k => $v) {
            $canonicalHeaders .= "{$k}:{$v}\n";
            $signedHeadersList[] = $k;
        }
        $signedHeaders = implode(';', $signedHeadersList);

        $canonicalRequest = implode("\n", [
            strtoupper($method),
            $canonicalUri,
            '',
            $canonicalHeaders,
            $signedHeaders,
            $payloadHash,
        ]);

        $scope = "{$dateStamp}/{$this->region}/s3/aws4_request";
        $stringToSign = implode("\n", [
            'AWS4-HMAC-SHA256',
            $amzDate,
            $scope,
            hash('sha256', $canonicalRequest),
        ]);

        $kDate = hash_hmac('sha256', $dateStamp, 'AWS4' . $this->secretKey, true);
        $kRegion = hash_hmac('sha256', $this->region, $kDate, true);
        $kService = hash_hmac('sha256', 's3', $kRegion, true);
        $kSigning = hash_hmac('sha256', 'aws4_request', $kService, true);
        $signature = hash_hmac('sha256', $stringToSign, $kSigning);

        $headers['authorization'] = sprintf(
            'AWS4-HMAC-SHA256 Credential=%s/%s, SignedHeaders=%s, Signature=%s',
            $this->accessKey,
            $scope,
            $signedHeaders,
            $signature
        );

        $headerLines = [];
        foreach ($headers as $k => $v) {
            if ($k === 'host') {
                continue;
            }
            $headerLines[] = "{$k}: {$v}";
        }

        return [
            'url' => $url,
            'headers' => $headers,
            'headerLines' => $headerLines,
        ];
    }

    public function buildPresignedGetUrl(
        string $storageKey,
        int $expiresInSeconds = 300,
        ?DateTimeImmutable $now = null
    ): string {
        $cleanKey = LocalDiskStorageAdapter::validateStorageKey($storageKey);
        $ttl = max(60, min(3600, $expiresInSeconds));

        $parsed = parse_url($this->endpoint);
        $scheme = is_array($parsed) && isset($parsed['scheme']) ? (string) $parsed['scheme'] : 'https';
        $host = is_array($parsed) && isset($parsed['host']) ? (string) $parsed['host'] : '';
        $port = is_array($parsed) && isset($parsed['port']) ? (int) $parsed['port'] : null;
        $basePath = is_array($parsed) && isset($parsed['path']) ? rtrim((string) $parsed['path'], '/') : '';

        $hostHeader = $port !== null ? "{$host}:{$port}" : $host;
        $encodedKey = implode('/', array_map('rawurlencode', explode('/', $cleanKey)));
        $canonicalUri = $basePath . '/' . rawurlencode($this->bucket) . '/' . $encodedKey;

        $dt = ($now ?? new DateTimeImmutable('now', new DateTimeZone('UTC')))->setTimezone(new DateTimeZone('UTC'));
        $amzDate = $dt->format('Ymd\THis\Z');
        $dateStamp = $dt->format('Ymd');
        $scope = "{$dateStamp}/{$this->region}/s3/aws4_request";

        $queryParams = [
            'X-Amz-Algorithm' => 'AWS4-HMAC-SHA256',
            'X-Amz-Credential' => "{$this->accessKey}/{$scope}",
            'X-Amz-Date' => $amzDate,
            'X-Amz-Expires' => (string) $ttl,
            'X-Amz-SignedHeaders' => 'host',
        ];
        ksort($queryParams);

        $canonicalQueryParts = [];
        foreach ($queryParams as $qk => $qv) {
            $canonicalQueryParts[] = rawurlencode($qk) . '=' . rawurlencode($qv);
        }
        $canonicalQuery = implode('&', $canonicalQueryParts);

        $canonicalRequest = implode("\n", [
            'GET',
            $canonicalUri,
            $canonicalQuery,
            "host:{$hostHeader}\n",
            'host',
            'UNSIGNED-PAYLOAD',
        ]);

        $stringToSign = implode("\n", [
            'AWS4-HMAC-SHA256',
            $amzDate,
            $scope,
            hash('sha256', $canonicalRequest),
        ]);

        $kDate = hash_hmac('sha256', $dateStamp, 'AWS4' . $this->secretKey, true);
        $kRegion = hash_hmac('sha256', $this->region, $kDate, true);
        $kService = hash_hmac('sha256', 's3', $kRegion, true);
        $kSigning = hash_hmac('sha256', 'aws4_request', $kService, true);
        $signature = hash_hmac('sha256', $stringToSign, $kSigning);

        return "{$scheme}://{$hostHeader}{$canonicalUri}?{$canonicalQuery}&X-Amz-Signature={$signature}";
    }
}
