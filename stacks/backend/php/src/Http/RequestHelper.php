<?php

declare(strict_types=1);

namespace Aya\Http;

use Aya\Exception\BadRequestException;
use Aya\Exception\UnauthorizedException;
use Aya\Exception\ValidationException;
use Aya\Middleware\AuthMiddleware;
use Aya\Security\AuthenticatedSession;
use JsonException;
use Psr\Http\Message\ServerRequestInterface;
use Psr\Http\Message\UploadedFileInterface;

final class RequestHelper
{
    /**
     * @return array<string, mixed>
     */
    public static function jsonBody(ServerRequestInterface $request): array
    {
        $raw = trim((string) $request->getBody());
        $parsed = $request->getParsedBody();
        if (is_array($parsed)) {
            if (array_is_list($parsed) && (count($parsed) > 0 || str_starts_with($raw, '['))) {
                throw new BadRequestException('JSON body must be an object');
            }
            /** @var array<string, mixed> $parsed */
            return $parsed;
        }

        if ($raw === '') {
            throw new BadRequestException('Request body is required');
        }

        try {
            $decoded = json_decode($raw, true, 512, JSON_THROW_ON_ERROR);
        } catch (JsonException) {
            throw new BadRequestException('Malformed JSON request body');
        }

        if (!is_array($decoded) || (array_is_list($decoded) && (count($decoded) > 0 || str_starts_with($raw, '[')))) {
            throw new BadRequestException('JSON body must be an object');
        }

        /** @var array<string, mixed> $decoded */
        return $decoded;
    }

    public static function session(ServerRequestInterface $request): AuthenticatedSession
    {
        $session = $request->getAttribute(AuthMiddleware::ATTR_SESSION);
        if (!$session instanceof AuthenticatedSession) {
            throw new UnauthorizedException('unauthenticated', 'Authentication required');
        }
        return $session;
    }

    public static function optionalPositiveIntQuery(ServerRequestInterface $request, string $name): ?int
    {
        $query = $request->getQueryParams();
        if (!array_key_exists($name, $query)) {
            return null;
        }
        $raw = $query[$name];
        if (!is_string($raw) && !is_int($raw)) {
            throw new ValidationException([$name => "{$name} must be a positive integer"]);
        }
        $str = trim((string) $raw);
        if ($str === '') {
            return null;
        }
        if (!ctype_digit($str) || (int) $str <= 0) {
            throw new ValidationException([$name => "{$name} must be a positive integer"]);
        }
        return (int) $str;
    }

    public static function requirePositiveIntArg(array $args, string $name): int
    {
        $raw = $args[$name] ?? null;
        if (!is_string($raw) && !is_int($raw)) {
            throw new ValidationException([$name => "{$name} must be a positive integer"]);
        }
        $str = trim((string) $raw);
        if (!ctype_digit($str) || (int) $str <= 0) {
            throw new ValidationException([$name => "{$name} must be a positive integer"]);
        }
        return (int) $str;
    }

    public static function optionalBoolQuery(ServerRequestInterface $request, string $name, bool $default = false): bool
    {
        $query = $request->getQueryParams();
        if (!array_key_exists($name, $query)) {
            return $default;
        }
        $raw = $query[$name];
        if (is_bool($raw)) {
            return $raw;
        }
        if (!is_string($raw) && !is_int($raw)) {
            throw new ValidationException([$name => "{$name} must be a boolean"]);
        }
        $norm = strtolower(trim((string) $raw));
        if ($norm === '') {
            return $default;
        }
        if (in_array($norm, ['true', '1', 'yes'], true)) {
            return true;
        }
        if (in_array($norm, ['false', '0', 'no'], true)) {
            return false;
        }
        throw new ValidationException([$name => "{$name} must be a boolean"]);
    }

    public static function optionalStringQuery(ServerRequestInterface $request, string $name): ?string
    {
        $query = $request->getQueryParams();
        if (!array_key_exists($name, $query)) {
            return null;
        }
        $raw = $query[$name];
        if (!is_string($raw)) {
            throw new ValidationException([$name => "{$name} must be a string"]);
        }
        $trimmed = trim($raw);
        return $trimmed === '' ? null : $trimmed;
    }

    /**
     * @return array{file: UploadedFileInterface, fields: array<string, mixed>}
     */
    public static function multipartUpload(ServerRequestInterface $request, string $fieldName = 'file'): array
    {
        $uploadedFiles = $request->getUploadedFiles();
        $file = $uploadedFiles[$fieldName] ?? null;

        if (!$file instanceof UploadedFileInterface) {
            throw new ValidationException([$fieldName => "{$fieldName} upload is required"]);
        }

        $err = $file->getError();
        if ($err === UPLOAD_ERR_NO_FILE) {
            throw new ValidationException([$fieldName => "{$fieldName} upload is required"]);
        }
        if ($err === UPLOAD_ERR_INI_SIZE || $err === UPLOAD_ERR_FORM_SIZE) {
            throw new ValidationException([$fieldName => 'Uploaded file exceeds maximum allowed size']);
        }
        if ($err !== UPLOAD_ERR_OK) {
            throw new BadRequestException('File upload failed');
        }

        $parsedBody = $request->getParsedBody();
        /** @var array<string, mixed> $fields */
        $fields = is_array($parsedBody) ? $parsedBody : [];

        return [
            'file' => $file,
            'fields' => $fields,
        ];
    }

    /**
     * @return array{files: list<UploadedFileInterface>, fields: array<string, mixed>}
     */
    public static function multipartBatchUpload(ServerRequestInterface $request, string $fieldName = 'files'): array
    {
        $uploadedFiles = $request->getUploadedFiles();
        $rawFiles = $uploadedFiles[$fieldName] ?? ($uploadedFiles['file'] ?? null);

        /** @var list<UploadedFileInterface> $files */
        $files = [];
        if ($rawFiles instanceof UploadedFileInterface) {
            $files[] = $rawFiles;
        } elseif (is_array($rawFiles)) {
            foreach ($rawFiles as $item) {
                if ($item instanceof UploadedFileInterface) {
                    $files[] = $item;
                }
            }
        }

        if ($files === []) {
            throw new ValidationException([$fieldName => "{$fieldName}[] upload is required"]);
        }

        foreach ($files as $idx => $file) {
            $err = $file->getError();
            if ($err === UPLOAD_ERR_NO_FILE) {
                throw new ValidationException(["{$fieldName}.{$idx}" => 'File upload is required']);
            }
            if ($err === UPLOAD_ERR_INI_SIZE || $err === UPLOAD_ERR_FORM_SIZE) {
                throw new ValidationException(["{$fieldName}.{$idx}" => 'Uploaded file exceeds maximum allowed size']);
            }
            if ($err !== UPLOAD_ERR_OK) {
                throw new BadRequestException('Batch file upload failed');
            }
        }

        $parsedBody = $request->getParsedBody();
        /** @var array<string, mixed> $fields */
        $fields = is_array($parsedBody) ? $parsedBody : [];

        return [
            'files' => $files,
            'fields' => $fields,
        ];
    }

    /**
     * @param array<string, string> $args
     */
    public static function optionalPositiveIntArg(array $args, string $name): ?int
    {
        if (!array_key_exists($name, $args) || $args[$name] === '') {
            return null;
        }
        return self::requirePositiveIntArg($args, $name);
    }
}
