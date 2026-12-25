<?php

declare(strict_types=1);

namespace Aya\Config;

use Aya\Exception\HttpException;
use RuntimeException;

final class AppConfig
{
    /**
     * @param list<string> $allowedOrigins
     */
    public function __construct(
        public readonly string $env,
        public readonly bool $debug,
        public readonly string $authSecret,
        public readonly int $sessionTtlSeconds,
        public readonly array $allowedOrigins,
        public readonly string $appVersion = '1.0.1',
        public readonly string $dmsStorageDriver = 'local',
        public readonly string $dmsLocalRoot = '/var/lib/aya/dms',
        public readonly int $dmsMaxUploadBytes = 10485760,
        public readonly int $dmsMaxUploadCeilingBytes = 104857600,
        public readonly string $storageEncryptionKey = '',
        public readonly string $dmsS3Endpoint = '',
        public readonly string $dmsS3Bucket = '',
        public readonly string $dmsS3Region = 'auto',
        public readonly string $dmsS3AccessKey = '',
        public readonly string $dmsS3SecretKey = '',
        public readonly string $googleOidcClientId = '',
        public readonly string $publicBaseUrl = '',
        public readonly string $livekitUrl = '',
        public readonly string $livekitApiKey = '',
        public readonly string $livekitApiSecret = '',
        public readonly string $paymentWebhookSecret = '',
        public readonly int $dmsSchoolQuotaBytes = 262144000,
        public readonly int $dmsDemoSchoolQuotaBytes = 20971520,
        public readonly int $dmsGlobalQuotaBytes = 9126805504,
        public readonly string $sentryDsn = '',
        public readonly string $serverDisplayName = 'Aya School Server',
        public readonly int $pairingTtlSeconds = 300,
        public readonly bool $pairingEnabled = true,
        public readonly bool $fcmEnabled = false,
        public readonly string $buildSha = ''
    ) {
    }

    public static function fromEnv(): self
    {
        $rawEnv = self::readEnv('AYA_ENV');
        $env = in_array($rawEnv, ['development', 'test', 'production'], true)
            ? $rawEnv
            : 'production';

        $debug = self::readEnv('AYA_DEBUG') === 'true' && $env === 'development';

        $authSecret = self::readEnv('AYA_AUTH_SECRET') ?? '';
        $ttlRaw = self::readEnv('AYA_SESSION_TTL_SECONDS');
        $ttl = is_string($ttlRaw) && ctype_digit($ttlRaw) && (int) $ttlRaw > 0
            ? (int) $ttlRaw
            : 86400;

        $originsRaw = self::readEnv('AYA_ALLOWED_ORIGINS') ?? self::readEnv('AYA_ALLOWED_ORIGIN');
        if (is_string($originsRaw) && trim($originsRaw) !== '') {
            $origins = array_values(array_filter(
                array_map(static fn (string $o): string => rtrim(trim($o), '/'), explode(',', $originsRaw)),
                static fn (string $o): bool => $o !== '' && $o !== '*'
            ));
        } elseif ($env === 'production') {
            $origins = ['https://aya.shamik.app', 'https://app.aya.shamik.app'];
        } else {
            $origins = [
                'https://aya.shamik.app',
                'https://app.aya.shamik.app',
                'http://localhost:5173',
                'http://localhost:8080',
                'http://127.0.0.1:5173',
                'http://127.0.0.1:8080',
            ];
        }

        $dmsDriver = strtolower(self::readEnv('AYA_DMS_STORAGE_DRIVER') ?? 'local');
        $dmsLocalRoot = self::readEnv('AYA_DMS_LOCAL_ROOT') ?? '/var/lib/aya/dms';
        $maxUploadRaw = self::readEnv('AYA_DMS_MAX_UPLOAD_BYTES');
        $dmsMaxUploadBytes = is_string($maxUploadRaw) && ctype_digit($maxUploadRaw) && (int) $maxUploadRaw > 0
            ? (int) $maxUploadRaw
            : 10485760;

        $maxCeilingRaw = self::readEnv('AYA_DMS_MAX_UPLOAD_CEILING_BYTES');
        $dmsMaxUploadCeilingBytes = is_string($maxCeilingRaw) && ctype_digit($maxCeilingRaw) && (int) $maxCeilingRaw > 0
            ? (int) $maxCeilingRaw
            : 104857600;

        $schoolQuotaRaw = self::readEnv('AYA_DMS_SCHOOL_QUOTA_BYTES');
        $dmsSchoolQuotaBytes = is_string($schoolQuotaRaw) && ctype_digit($schoolQuotaRaw)
            ? (int) $schoolQuotaRaw
            : 262144000;

        $globalQuotaRaw = self::readEnv('AYA_DMS_GLOBAL_QUOTA_BYTES');
        $dmsGlobalQuotaBytes = is_string($globalQuotaRaw) && ctype_digit($globalQuotaRaw)
            ? (int) $globalQuotaRaw
            : 9126805504;

        $publicBaseRaw = self::readEnv('AYA_PUBLIC_BASE_URL');
        if ($publicBaseRaw !== null) {
            $publicBaseUrl = rtrim($publicBaseRaw, '/');
        } else {
            $domainRaw = self::readEnv('AYA_DOMAIN');
            $publicBaseUrl = ($domainRaw !== null && !str_starts_with($domainRaw, ':'))
                ? 'https://' . rtrim($domainRaw, '/')
                : '';
        }

        $dmsDemoQuotaRaw = self::readEnv('AYA_DMS_DEMO_SCHOOL_QUOTA_BYTES');
        $dmsDemoSchoolQuotaBytes = is_string($dmsDemoQuotaRaw) && ctype_digit($dmsDemoQuotaRaw) && (int) $dmsDemoQuotaRaw > 0
            ? (int) $dmsDemoQuotaRaw
            : 20971520;

        $serverDisplayName = self::readEnv('AYA_SERVER_NAME') ?? 'Aya School Server';

        $pairingTtlRaw = self::readEnv('AYA_PAIRING_TTL_SECONDS');
        $pairingTtlSeconds = is_string($pairingTtlRaw) && ctype_digit($pairingTtlRaw)
            ? max(60, min(900, (int) $pairingTtlRaw))
            : 300;

        $pairingEnabledRaw = self::readEnv('AYA_PAIRING_ENABLED');
        $pairingEnabled = $pairingEnabledRaw === null
            || !in_array(strtolower($pairingEnabledRaw), ['false', '0', 'no'], true);

        $fcmEnabledRaw = self::readEnv('AYA_FCM_ENABLED');
        $fcmEnabled = $fcmEnabledRaw !== null
            && in_array(strtolower($fcmEnabledRaw), ['true', '1', 'yes'], true);

        $buildSha = self::readEnv('AYA_BUILD_SHA') ?? '';

        return new self(
            env: $env,
            debug: $debug,
            authSecret: $authSecret,
            sessionTtlSeconds: $ttl,
            allowedOrigins: $origins,
            dmsStorageDriver: $dmsDriver,
            dmsLocalRoot: $dmsLocalRoot,
            dmsMaxUploadBytes: $dmsMaxUploadBytes,
            dmsMaxUploadCeilingBytes: $dmsMaxUploadCeilingBytes,
            storageEncryptionKey: self::readEnv('AYA_STORAGE_ENCRYPTION_KEY') ?? '',
            dmsS3Endpoint: self::readEnv('AYA_DMS_S3_ENDPOINT') ?? '',
            dmsS3Bucket: self::readEnv('AYA_DMS_S3_BUCKET') ?? '',
            dmsS3Region: self::readEnv('AYA_DMS_S3_REGION') ?? 'auto',
            dmsS3AccessKey: self::readEnv('AYA_DMS_S3_ACCESS_KEY') ?? '',
            dmsS3SecretKey: self::readEnv('AYA_DMS_S3_SECRET_KEY') ?? '',
            googleOidcClientId: self::readEnv('AYA_GOOGLE_OIDC_CLIENT_ID') ?? '',
            publicBaseUrl: $publicBaseUrl,
            livekitUrl: self::readEnv('AYA_LIVEKIT_URL') ?? '',
            livekitApiKey: self::readEnv('AYA_LIVEKIT_API_KEY') ?? '',
            livekitApiSecret: self::readEnv('AYA_LIVEKIT_API_SECRET') ?? '',
            paymentWebhookSecret: self::readEnv('AYA_PAYMENT_WEBHOOK_SECRET') ?? '',
            dmsSchoolQuotaBytes: $dmsSchoolQuotaBytes,
            dmsDemoSchoolQuotaBytes: $dmsDemoSchoolQuotaBytes,
            dmsGlobalQuotaBytes: $dmsGlobalQuotaBytes,
            sentryDsn: self::readEnv('AYA_SENTRY_DSN') ?? '',
            serverDisplayName: $serverDisplayName,
            pairingTtlSeconds: $pairingTtlSeconds,
            pairingEnabled: $pairingEnabled,
            fcmEnabled: $fcmEnabled,
            buildSha: $buildSha,
        );
    }

    public function requireAuthSecret(): string
    {
        if (strlen($this->authSecret) >= 32) {
            return $this->authSecret;
        }

        if ($this->env === 'development') {
            return 'aya-dev-only-secret-change-me-32bytes';
        }

        throw new RuntimeException('AYA_AUTH_SECRET must be at least 32 bytes in production/test');
    }

    public function requireStorageEncryptionKey(): string
    {
        if (strlen($this->storageEncryptionKey) >= 32) {
            return $this->storageEncryptionKey;
        }
        return $this->requireAuthSecret();
    }

    public function requirePaymentEncryptionKey(): string
    {
        if (strlen($this->storageEncryptionKey) >= 32) {
            return $this->storageEncryptionKey;
        }
        if ($this->env !== 'production') {
            return $this->requireAuthSecret();
        }
        throw new RuntimeException('AYA_STORAGE_ENCRYPTION_KEY must be at least 32 bytes in production for payment gateway credentials');
    }

    public function isOriginAllowed(string $origin): bool
    {
        $normalized = rtrim(trim($origin), '/');
        if ($normalized === '' || $normalized === '*') {
            return false;
        }

        if (in_array($normalized, $this->allowedOrigins, true)) {
            return true;
        }

        if ($this->env === 'development' && preg_match('#^http://(?:localhost|127\.0\.0\.1)(?::\d{1,5})?$#', $normalized) === 1) {
            return true;
        }

        return false;
    }

    private static function readEnv(string $name): ?string
    {
        $val = $_ENV[$name] ?? $_SERVER[$name] ?? getenv($name);
        if (!is_string($val)) {
            return null;
        }
        $trimmed = trim($val);
        return $trimmed === '' ? null : $trimmed;
    }
}
