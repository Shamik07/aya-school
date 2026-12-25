<?php

declare(strict_types=1);

namespace Aya\Controller;

use Aya\Config\AppConfig;
use Aya\Database\ConnectionProvider;
use Aya\Exception\DatabaseUnavailableException;
use Aya\Http\JsonResponse;
use Psr\Http\Message\ResponseInterface;
use Psr\Http\Message\ServerRequestInterface;
use Throwable;

final class HealthController
{
    public function __construct(
        private readonly AppConfig $config,
        private readonly ConnectionProvider $dbProvider
    ) {
    }

    public function check(ServerRequestInterface $request, ResponseInterface $response): ResponseInterface
    {
        $maintenanceRaw = $_ENV['AYA_MAINTENANCE'] ?? $_SERVER['AYA_MAINTENANCE'] ?? getenv('AYA_MAINTENANCE');
        $isMaintenance = is_string($maintenanceRaw) && in_array(strtolower(trim($maintenanceRaw)), ['1', 'true', 'yes'], true);
        if ($isMaintenance) {
            $retryAfter = 300;
            $retryRaw = $_ENV['AYA_MAINTENANCE_RETRY_AFTER'] ?? $_SERVER['AYA_MAINTENANCE_RETRY_AFTER'] ?? getenv('AYA_MAINTENANCE_RETRY_AFTER');
            if (is_string($retryRaw) && ctype_digit(trim($retryRaw)) && (int) trim($retryRaw) > 0) {
                $retryAfter = (int) trim($retryRaw);
            }
            $errResponse = JsonResponse::error(
                $response,
                503,
                'system_maintenance',
                'Aya is undergoing brief scheduled maintenance. Please retry shortly.',
                [
                    'maintenance' => true,
                    'retry_after' => $retryAfter,
                ]
            );
            return $errResponse
                ->withHeader('X-Aya-Maintenance', 'true')
                ->withHeader('Retry-After', (string) $retryAfter);
        }

        $minAppVersion = null;
        $currentAppVersion = null;
        $schoolDisplayName = null;
        try {
            $pdo = $this->dbProvider->pdo();
            $stmt = $pdo->query('SELECT 1');
            if ($stmt === false) {
                throw new DatabaseUnavailableException();
            }
            $stmt->fetchColumn();

            try {
                $verStmt = $pdo->query(
                    'SELECT app_minimum_version, app_current_version
                     FROM app_variables
                     ORDER BY app_variable_id ASC
                     LIMIT 1'
                );
                if ($verStmt !== false) {
                    $verRow = $verStmt->fetch(\PDO::FETCH_ASSOC);
                    if (is_array($verRow)) {
                        $minAppVersion = $verRow['app_minimum_version'] !== null ? (int) $verRow['app_minimum_version'] : null;
                        $currentAppVersion = $verRow['app_current_version'] !== null ? (int) $verRow['app_current_version'] : null;
                    }
                }
            } catch (Throwable) {
                // app_variables optional if minimal schema
            }

            try {
                $schoolStmt = $pdo->query(
                    'SELECT gs.title
                     FROM prime_schools ps
                     INNER JOIN guest_schools gs ON gs.guest_school_id = ps.guest_school_id
                     WHERE (ps.is_deleted = 0 OR ps.is_deleted IS NULL)
                       AND ps.school_active = 1
                     ORDER BY ps.school_id ASC
                     LIMIT 2'
                );
                if ($schoolStmt !== false) {
                    $schoolRows = $schoolStmt->fetchAll(\PDO::FETCH_ASSOC);
                    if (count($schoolRows) === 1 && is_string($schoolRows[0]['title'] ?? null)) {
                        $trimmedTitle = trim($schoolRows[0]['title']);
                        $schoolDisplayName = $trimmedTitle !== '' ? $trimmedTitle : null;
                    }
                }
            } catch (Throwable) {
                // school tables optional if minimal schema
            }
        } catch (DatabaseUnavailableException $e) {
            throw $e;
        } catch (Throwable $e) {
            throw new DatabaseUnavailableException($e);
        }

        return JsonResponse::ok($response, [
            'status' => 'ok',
            'service' => 'aya-php',
            'db' => 'ok',
            'version' => $this->config->appVersion,
            'commit' => $this->config->buildSha !== '' ? substr($this->config->buildSha, 0, 12) : null,
            'maintenance' => false,
            'min_app_version' => $minAppVersion,
            'current_app_version' => $currentAppVersion,
            'api_protocol_version' => 1,
            'server_name' => $this->config->serverDisplayName,
            'school_display_name' => $schoolDisplayName,
            'pairing_enabled' => $this->config->pairingEnabled,
            'oidc_enabled' => $this->config->googleOidcClientId !== '',
            'push_enabled' => $this->config->fcmEnabled,
        ]);
    }
}
