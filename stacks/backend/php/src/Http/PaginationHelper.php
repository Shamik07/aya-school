<?php

declare(strict_types=1);

namespace Aya\Http;

use Aya\Exception\ValidationException;
use Psr\Http\Message\ServerRequestInterface;

/**
 * Additive opaque keyset pagination helper for list endpoints.
 * Keeps existing top-level response array keys intact and attaches a sibling `meta` object.
 */
final class PaginationHelper
{
    /**
     * @return array{limit: int, cursor: ?string, requested: bool}
     */
    public static function parse(
        ServerRequestInterface $request,
        int $defaultLimit = 200,
        int $maxLimit = 200
    ): array {
        $params = $request->getQueryParams();
        $rawLimit = $params['limit'] ?? null;
        $rawCursor = $params['cursor'] ?? null;
        $requested = false;

        $limit = $defaultLimit;
        if (is_string($rawLimit) && trim($rawLimit) !== '') {
            $trimmed = trim($rawLimit);
            if (!ctype_digit($trimmed)) {
                throw new ValidationException(['limit' => 'limit must be a positive integer']);
            }
            $parsed = (int) $trimmed;
            if ($parsed < 1 || $parsed > $maxLimit) {
                throw new ValidationException(['limit' => "limit must be between 1 and {$maxLimit}"]);
            }
            $limit = $parsed;
            $requested = true;
        }

        $cursor = null;
        if (is_string($rawCursor) && trim($rawCursor) !== '') {
            $cursor = self::decodeCursor(trim($rawCursor));
            $requested = true;
        }

        return [
            'limit' => $limit,
            'cursor' => $cursor,
            'requested' => $requested,
        ];
    }

    /**
     * @template T
     * @param list<T> $items Ordered items after RBAC filtering
     * @param callable(T): (int|string) $idOf
     * @return array{items: list<T>, meta: array{limit: int, has_more: bool, next_cursor: ?string, count: int}}
     */
    public static function slice(array $items, int $limit, ?string $cursor, callable $idOf): array
    {
        $startIndex = 0;
        if ($cursor !== null) {
            $found = false;
            foreach ($items as $idx => $item) {
                if ((string) $idOf($item) === $cursor) {
                    $startIndex = $idx + 1;
                    $found = true;
                    break;
                }
            }
            if (!$found) {
                $startIndex = count($items);
            }
        }

        $slice = array_slice($items, $startIndex, $limit + 1);
        $hasMore = count($slice) > $limit;
        if ($hasMore) {
            array_pop($slice);
        }

        $nextCursor = null;
        if ($hasMore && $slice !== []) {
            $last = $slice[count($slice) - 1];
            $nextCursor = self::encodeCursor((string) $idOf($last));
        }

        return [
            'items' => $slice,
            'meta' => [
                'limit' => $limit,
                'has_more' => $hasMore,
                'next_cursor' => $nextCursor,
                'count' => count($slice),
            ],
        ];
    }

    public static function encodeCursor(string $id): string
    {
        return rtrim(strtr(base64_encode('id:' . $id), '+/', '-_'), '=');
    }

    public static function decodeCursor(string $cursor): string
    {
        $padded = str_pad(strtr($cursor, '-_', '+/'), strlen($cursor) + ((4 - strlen($cursor) % 4) % 4), '=');
        $decoded = base64_decode($padded, true);
        if ($decoded === false || !str_starts_with($decoded, 'id:') || strlen($decoded) <= 3) {
            throw new ValidationException(['cursor' => 'Invalid pagination cursor']);
        }
        return substr($decoded, 3);
    }
}
