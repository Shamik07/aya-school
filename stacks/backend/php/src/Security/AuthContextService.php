<?php

declare(strict_types=1);

namespace Aya\Security;

use Aya\Config\AppConfig;
use Aya\Exception\ForbiddenException;
use Aya\Exception\HttpException;
use Aya\Exception\NotFoundException;
use Aya\Exception\UnauthorizedException;
use Aya\Exception\ValidationException;
use DateTimeImmutable;
use DateTimeZone;
use PDO;
use RuntimeException;
use Throwable;

final class AuthContextService
{
    public const VALID_ROLES = [
        'junior_kids',
        'student',
        'guardian',
        'teacher',
        'staff',
        'principal',
        'school_admin',
        'trustee',
        'ex_student',
        'guest',
        'main_admin',
    ];

    public const SELF_REGISTRABLE_ROLES = [
        'junior_kids',
        'student',
        'guardian',
        'teacher',
        'staff',
        'trustee',
        'ex_student',
    ];

    public const TEST_SYNTHETIC_OTP = '246810';

    public function __construct(
        private readonly PDO $pdo,
        private readonly AppConfig $config
    ) {
    }

    public static function resolveDepartmentScope(?string $role, ?string $subRole): ?string
    {
        if ($role === 'staff') {
            return match ($subRole) {
                'staff_type_b' => 'hr_confidential',
                'staff_type_c' => 'accounts_finance',
                'staff_type_d' => 'operations_compliance',
                default => 'admissions_office',
            };
        }

        if (in_array($role, ['principal', 'school_admin', 'main_admin', 'trustee'], true)) {
            return 'all';
        }

        return null;
    }

    /**
     * @return array<string, mixed>
     */
    public function login(string $identifier, string $password, ?string $clientIp = null): array
    {
        $identifier = trim($identifier);
        $fields = [];
        if ($identifier === '') {
            $fields['identifier'] = 'Identifier (email or phone) is required';
        }
        if ($password === '') {
            $fields['password'] = 'Password is required';
        }
        if ($fields !== []) {
            throw new ValidationException($fields);
        }

        $this->config->requireAuthSecret();

        $normalizedIdentifier = strtolower($identifier);
        if ($this->config->env === 'production' && $normalizedIdentifier === 'founder.main@aya.example.test') {
            throw new ForbiddenException('demo_admin_disabled', 'Demo super-admin account is disabled in production');
        }

        $enforceRateLimit = $this->config->env !== 'test';
        $ipBucket = ($clientIp !== null && trim($clientIp) !== '') ? 'ip:' . trim($clientIp) : null;
        $idBucket = 'id:' . $normalizedIdentifier;
        if ($enforceRateLimit) {
            if ($ipBucket !== null) {
                $this->assertWithinRateLimit($ipBucket, 10, 60);
            }
            $this->assertWithinRateLimit($idBucket, 5, 60);
        }

        $stmt = $this->pdo->prepare(
            'SELECT user_id, email, phone, name, password_hash, user_blocked, user_blocked_message, user_is, otp_verified
             FROM users
             WHERE email = :email OR phone = :phone
             LIMIT 1'
        );
        $stmt->execute([
            ':email' => $identifier,
            ':phone' => $identifier,
        ]);
        $user = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($user)) {
            if ($enforceRateLimit) {
                if ($ipBucket !== null) {
                    $this->recordRateLimitHit($ipBucket, 60);
                }
                $this->recordRateLimitHit($idBucket, 60);
            }
            throw new UnauthorizedException('invalid_credentials', 'Invalid credentials');
        }

        $userEmail = strtolower(trim(is_string($user['email'] ?? null) ? $user['email'] : ''));
        $userRole = strtolower(trim(is_string($user['user_is'] ?? null) ? $user['user_is'] : ''));
        if (
            $this->config->env === 'production'
            && $userRole === 'main_admin'
            && str_ends_with($userEmail, '@aya.example.test')
        ) {
            throw new ForbiddenException('demo_admin_disabled', 'Demo super-admin account is disabled in production');
        }

        $passwordHash = is_string($user['password_hash'] ?? null) ? $user['password_hash'] : '';
        if ($passwordHash === '' || !password_verify($password, $passwordHash)) {
            if ($enforceRateLimit) {
                if ($ipBucket !== null) {
                    $this->recordRateLimitHit($ipBucket, 60);
                }
                $this->recordRateLimitHit($idBucket, 60);
            }
            throw new UnauthorizedException('invalid_credentials', 'Invalid credentials');
        }

        if ($enforceRateLimit) {
            $this->clearRateLimitBucket($idBucket);
        }

        return $this->issueSessionForUserRow($user);
    }

    private function rateLimitFile(string $bucket): string
    {
        $dir = sys_get_temp_dir() . '/aya-login-rl';
        if (!is_dir($dir)) {
            @mkdir($dir, 0700, true);
        }
        return $dir . '/' . hash('sha256', $bucket) . '.json';
    }

    private function assertWithinRateLimit(string $bucket, int $maxHits, int $windowSeconds): void
    {
        $file = $this->rateLimitFile($bucket);
        if (!is_file($file)) {
            return;
        }
        $now = time();
        $raw = @file_get_contents($file);
        $decoded = is_string($raw) ? json_decode($raw, true) : null;
        $hits = is_array($decoded)
            ? array_values(array_filter($decoded, static fn ($ts): bool => is_int($ts) && ($now - $ts) < $windowSeconds))
            : [];
        if (count($hits) >= $maxHits) {
            throw new class () extends HttpException {
                public function __construct()
                {
                    parent::__construct(429, 'rate_limited', 'Too many login attempts. Please wait a minute and try again.');
                }
            };
        }
    }

    private function recordRateLimitHit(string $bucket, int $windowSeconds): void
    {
        $file = $this->rateLimitFile($bucket);
        $now = time();
        $fh = @fopen($file, 'c+');
        if ($fh === false) {
            return;
        }
        try {
            if (flock($fh, LOCK_EX)) {
                $raw = stream_get_contents($fh);
                $decoded = is_string($raw) && $raw !== '' ? json_decode($raw, true) : null;
                $hits = is_array($decoded)
                    ? array_values(array_filter($decoded, static fn ($ts): bool => is_int($ts) && ($now - $ts) < $windowSeconds))
                    : [];
                $hits[] = $now;
                ftruncate($fh, 0);
                rewind($fh);
                fwrite($fh, (string) json_encode($hits));
                fflush($fh);
                flock($fh, LOCK_UN);
            }
        } finally {
            fclose($fh);
        }
    }

    private function clearRateLimitBucket(string $bucket): void
    {
        $file = $this->rateLimitFile($bucket);
        if (is_file($file)) {
            @unlink($file);
        }
    }

    /**
     * Google OIDC ID-token sign-in:
     * - Fails closed in production when AYA_GOOGLE_OIDC_CLIENT_ID is unset.
     * - Validates against Google tokeninfo in production or deterministic synthetic token in test/development.
     *
     * @return array<string, mixed>
     */
    public function loginOidc(string $idToken): array
    {
        $idToken = trim($idToken);
        if ($idToken === '') {
            throw new ValidationException(['id_token' => 'id_token is required']);
        }

        $this->config->requireAuthSecret();

        if ($this->config->env === 'production' && $this->config->googleOidcClientId === '') {
            throw new class () extends HttpException {
                public function __construct()
                {
                    parent::__construct(503, 'oidc_not_configured', 'Google OIDC sign-in is not configured on this server');
                }
            };
        }

        $verifiedEmail = $this->verifyGoogleIdToken($idToken);

        $stmt = $this->pdo->prepare(
            'SELECT user_id, email, phone, name, password_hash, user_blocked, user_blocked_message, user_is, otp_verified
             FROM users
             WHERE LOWER(email) = LOWER(:email)
             LIMIT 1'
        );
        $stmt->execute([':email' => $verifiedEmail]);
        $user = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($user)) {
            throw new UnauthorizedException('oidc_account_not_found', 'No Aya account matches this Google identity');
        }

        return $this->issueSessionForUserRow($user);
    }

    /**
     * Stage 1 of 4-Stage Self-Registration: Create pending user + hashed 6-digit OTP challenge.
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function register(array $body): array
    {
        $this->config->requireAuthSecret();

        $registrationIdInput = $this->toPositiveInt($body['registration_id'] ?? null);
        $name = is_string($body['name'] ?? null) ? trim($body['name']) : '';
        $email = is_string($body['email'] ?? null) && trim($body['email']) !== '' ? strtolower(trim($body['email'])) : null;
        $phone = is_string($body['phone'] ?? null) && trim($body['phone']) !== '' ? trim($body['phone']) : null;
        $countryCode = is_string($body['country_code'] ?? null) && trim($body['country_code']) !== '' ? trim($body['country_code']) : '+91';
        $password = is_string($body['password'] ?? null) ? $body['password'] : '';
        $channel = is_string($body['channel'] ?? null) && trim($body['channel']) !== ''
            ? strtolower(trim($body['channel']))
            : ($email !== null ? 'email' : 'sms');

        $errors = [];
        if ($name === '' || strlen($name) > 100) {
            $errors['name'] = 'name must be 1..100 characters';
        }
        if ($email === null && $phone === null) {
            $errors['identifier'] = 'Either email or phone is required';
        }
        if ($email !== null && filter_var($email, FILTER_VALIDATE_EMAIL) === false) {
            $errors['email'] = 'Invalid email format';
        }
        if ($phone !== null && preg_match('/^\+?[0-9]{7,20}$/', $phone) !== 1) {
            $errors['phone'] = 'Invalid phone number format';
        }
        if (strlen($password) < 8) {
            $errors['password'] = 'password must be at least 8 characters';
        }
        if (!in_array($channel, ['email', 'sms'], true)) {
            $errors['channel'] = 'channel must be email or sms';
        }
        if ($channel === 'email' && $email === null) {
            $errors['email'] = 'email is required when channel is email';
        }
        if ($channel === 'sms' && $phone === null) {
            $errors['phone'] = 'phone is required when channel is sms';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        // Resolve optional pending unverified registration for in-place Stage 1 edit
        $pendingRegId = null;
        $pendingUserId = null;
        $contactChanged = false;
        if ($registrationIdInput !== null) {
            $regCheck = $this->pdo->prepare(
                'SELECT r.registration_id, r.user_id, r.stage, COALESCE(u.otp_verified, 0) AS otp_verified,
                        u.email, u.phone
                 FROM aya_registration_requests r
                 INNER JOIN users u ON u.user_id = r.user_id
                 WHERE r.registration_id = :rid
                 LIMIT 1'
            );
            $regCheck->execute([':rid' => $registrationIdInput]);
            $regRow = $regCheck->fetch(PDO::FETCH_ASSOC);
            if (!is_array($regRow)) {
                throw new NotFoundException('Registration request not found');
            }
            if ((string) $regRow['stage'] !== 'account_created' || (int) $regRow['otp_verified'] === 1) {
                throw new ValidationException(['registration_id' => 'Only unverified Stage 1 registrations can be edited']);
            }
            $editTokenInput = is_string($body['edit_token'] ?? null) ? trim($body['edit_token']) : '';
            $expectedEditToken = $this->issueRegistrationEditToken(
                (int) $regRow['registration_id'],
                (int) $regRow['user_id']
            );
            if ($editTokenInput === '' || !hash_equals($expectedEditToken, $editTokenInput)) {
                throw new ForbiddenException(
                    'invalid_edit_token',
                    'A valid edit_token is required to update a pending registration'
                );
            }
            $regEmailRaw = is_string($regRow['email'] ?? null) ? strtolower(trim($regRow['email'])) : '';
            $regPhoneRaw = is_string($regRow['phone'] ?? null) ? trim($regRow['phone']) : '';
            $regEmail = $regEmailRaw !== '' ? $regEmailRaw : null;
            $regPhone = $regPhoneRaw !== '' ? $regPhoneRaw : null;
            $contactChanged = ($email !== $regEmail) || ($phone !== $regPhone);
            $pendingRegId = (int) $regRow['registration_id'];
            $pendingUserId = (int) $regRow['user_id'];
        } else {
            $existingPending = $this->findPendingUnverifiedRegistration($email, $phone);
            if ($existingPending !== null) {
                $pendingRegId = $existingPending['registration_id'];
                $pendingUserId = $existingPending['user_id'];
            }
        }

        if ($pendingRegId !== null && !$contactChanged) {
            $latestStmt = $this->pdo->prepare(
                'SELECT TIMESTAMPDIFF(SECOND, created_at, NOW(6)) AS elapsed_seconds
                 FROM aya_otp_challenges
                 WHERE registration_id = :rid
                 ORDER BY challenge_id DESC
                 LIMIT 1'
            );
            $latestStmt->execute([':rid' => $pendingRegId]);
            $elapsedRaw = $latestStmt->fetchColumn();
            if ($elapsedRaw !== false) {
                $elapsed = (int) $elapsedRaw;
                if ($elapsed < 30) {
                    $retryAfter = max(1, 30 - $elapsed);
                    throw new class ($retryAfter) extends HttpException {
                        public function __construct(int $retryAfter)
                        {
                            parent::__construct(
                                429,
                                'otp_cooldown',
                                "Please wait {$retryAfter}s before requesting a new verification code",
                                ['retry_after' => $retryAfter]
                            );
                        }
                    };
                }
            }
        }

        // Reject duplicate active/verified email/phone belonging to any other user
        if ($email !== null) {
            $dup = $this->pdo->prepare('SELECT user_id FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1');
            $dup->execute([':email' => $email]);
            $foundEmailUid = $dup->fetchColumn();
            if ($foundEmailUid !== false && (int) $foundEmailUid !== $pendingUserId) {
                throw new ValidationException(['email' => 'An account with this email already exists']);
            }
        }
        if ($phone !== null) {
            $dup = $this->pdo->prepare('SELECT user_id FROM users WHERE phone = :phone LIMIT 1');
            $dup->execute([':phone' => $phone]);
            $foundPhoneUid = $dup->fetchColumn();
            if ($foundPhoneUid !== false && (int) $foundPhoneUid !== $pendingUserId) {
                throw new ValidationException(['phone' => 'An account with this phone number already exists']);
            }
        }

        $otpPlain = in_array($this->config->env, ['test', 'development'], true)
            ? self::TEST_SYNTHETIC_OTP
            : sprintf('%06d', random_int(0, 999999));
        $otpHash = password_hash($otpPlain, PASSWORD_BCRYPT);
        $passwordHash = password_hash($password, PASSWORD_BCRYPT);
        $destination = $channel === 'email' ? (string) $email : (string) $phone;

        $this->pdo->beginTransaction();
        try {
            if ($pendingUserId !== null) {
                /** @var int $pendingRegId */
                $updUser = $this->pdo->prepare(
                    'UPDATE users
                     SET email = :email,
                         name = :name,
                         phone = :phone,
                         country_code = :cc,
                         password_hash = :pw_hash,
                         date_modified = NOW(6)
                     WHERE user_id = :uid'
                );
                $updUser->bindValue(':email', $email, $email === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
                $updUser->bindValue(':name', $name, PDO::PARAM_STR);
                $updUser->bindValue(':phone', $phone, $phone === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
                $updUser->bindValue(':cc', $countryCode, PDO::PARAM_STR);
                $updUser->bindValue(':pw_hash', $passwordHash, PDO::PARAM_STR);
                $updUser->bindValue(':uid', $pendingUserId, PDO::PARAM_INT);
                $updUser->execute();

                $this->pdo->prepare(
                    'UPDATE aya_registration_requests SET updated_at = NOW(6) WHERE registration_id = :rid'
                )->execute([':rid' => $pendingRegId]);

                $this->pdo->prepare(
                    'UPDATE aya_otp_challenges SET expires_at = NOW(6) WHERE registration_id = :rid AND verified_at IS NULL'
                )->execute([':rid' => $pendingRegId]);

                $userId = $pendingUserId;
                $registrationId = $pendingRegId;
            } else {
                $insUser = $this->pdo->prepare(
                    'INSERT INTO users
                        (profile_id, email, name, phone, country_code, password_hash, user_blocked, user_is, otp_verified, date_created, date_modified)
                     VALUES
                        (:profile_id, :email, :name, :phone, :cc, :pw_hash, 0, "pending", 0, NOW(6), NOW(6))'
                );
                $insUser->bindValue(':profile_id', 'aya-reg-' . bin2hex(random_bytes(6)), PDO::PARAM_STR);
                $insUser->bindValue(':email', $email, $email === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
                $insUser->bindValue(':name', $name, PDO::PARAM_STR);
                $insUser->bindValue(':phone', $phone, $phone === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
                $insUser->bindValue(':cc', $countryCode, PDO::PARAM_STR);
                $insUser->bindValue(':pw_hash', $passwordHash, PDO::PARAM_STR);
                $insUser->execute();
                $userId = (int) $this->pdo->lastInsertId();

                $insReg = $this->pdo->prepare(
                    'INSERT INTO aya_registration_requests
                        (user_id, stage, school_id, requested_role, requested_sub_role, metadata_json, created_at, updated_at)
                     VALUES
                        (:user_id, "account_created", NULL, NULL, NULL, NULL, NOW(6), NOW(6))'
                );
                $insReg->execute([':user_id' => $userId]);
                $registrationId = (int) $this->pdo->lastInsertId();
            }

            $insOtp = $this->pdo->prepare(
                'INSERT INTO aya_otp_challenges
                    (user_id, registration_id, channel, destination, otp_hash, attempt_count, max_attempts, expires_at, verified_at, created_at)
                 VALUES
                    (:user_id, :reg_id, :channel, :dest, :otp_hash, 0, 5, DATE_ADD(NOW(6), INTERVAL 600 SECOND), NULL, NOW(6))'
            );
            $insOtp->execute([
                ':user_id' => $userId,
                ':reg_id' => $registrationId,
                ':channel' => $channel,
                ':dest' => $destination,
                ':otp_hash' => $otpHash,
            ]);
            $challengeId = (int) $this->pdo->lastInsertId();

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'registration_id' => $registrationId,
            'challenge_id' => $challengeId,
            'user_id' => $userId,
            'stage' => 'account_created',
            'channel' => $channel,
            'destination' => $destination,
            'expires_in_seconds' => 600,
            'edit_token' => $this->issueRegistrationEditToken($registrationId, $userId),
        ];
    }

    /**
     * Resend Stage 2 OTP challenge with >= 30s cooldown (`429 otp_cooldown`), superseding prior unverified codes.
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function resendOtp(array $body): array
    {
        $this->config->requireAuthSecret();
        $registrationId = $this->toPositiveInt($body['registration_id'] ?? null);
        if ($registrationId === null) {
            throw new ValidationException(['registration_id' => 'registration_id must be a positive integer']);
        }

        $otpPlain = in_array($this->config->env, ['test', 'development'], true)
            ? self::TEST_SYNTHETIC_OTP
            : sprintf('%06d', random_int(0, 999999));
        $otpHash = password_hash($otpPlain, PASSWORD_BCRYPT);

        $this->pdo->beginTransaction();
        try {
            $regStmt = $this->pdo->prepare(
                'SELECT r.registration_id, r.user_id, r.stage, COALESCE(u.otp_verified, 0) AS otp_verified,
                        u.email, u.phone
                 FROM aya_registration_requests r
                 INNER JOIN users u ON u.user_id = r.user_id
                 WHERE r.registration_id = :rid
                 LIMIT 1
                 FOR UPDATE'
            );
            $regStmt->execute([':rid' => $registrationId]);
            $reg = $regStmt->fetch(PDO::FETCH_ASSOC);

            if (!is_array($reg)) {
                throw new NotFoundException('Registration request not found');
            }
            if ((string) $reg['stage'] !== 'account_created' || (int) $reg['otp_verified'] === 1) {
                throw new ValidationException(['stage' => 'OTP is already verified for this registration']);
            }

            $userId = (int) $reg['user_id'];
            $latestStmt = $this->pdo->prepare(
                'SELECT challenge_id, channel, destination,
                        TIMESTAMPDIFF(SECOND, created_at, NOW(6)) AS elapsed_seconds
                 FROM aya_otp_challenges
                 WHERE registration_id = :rid
                 ORDER BY challenge_id DESC
                 LIMIT 1
                 FOR UPDATE'
            );
            $latestStmt->execute([':rid' => $registrationId]);
            $latest = $latestStmt->fetch(PDO::FETCH_ASSOC);

            if (is_array($latest)) {
                $elapsed = (int) ($latest['elapsed_seconds'] ?? 0);
                if ($elapsed < 30) {
                    $retryAfter = max(1, 30 - $elapsed);
                    $this->pdo->commit();
                    throw new class ($retryAfter) extends HttpException {
                        public function __construct(int $retryAfter)
                        {
                            parent::__construct(
                                429,
                                'otp_cooldown',
                                "Please wait {$retryAfter}s before requesting a new verification code",
                                ['retry_after' => $retryAfter]
                            );
                        }
                    };
                }
            }

            $channel = is_string($latest['channel'] ?? null) && $latest['channel'] !== ''
                ? (string) $latest['channel']
                : ((is_string($reg['email'] ?? null) && $reg['email'] !== '') ? 'email' : 'sms');
            $destination = is_string($latest['destination'] ?? null) && $latest['destination'] !== ''
                ? (string) $latest['destination']
                : (string) ($channel === 'email' ? ($reg['email'] ?? '') : ($reg['phone'] ?? ''));

            $this->pdo->prepare(
                'UPDATE aya_otp_challenges SET expires_at = NOW(6) WHERE registration_id = :rid AND verified_at IS NULL'
            )->execute([':rid' => $registrationId]);

            $insOtp = $this->pdo->prepare(
                'INSERT INTO aya_otp_challenges
                    (user_id, registration_id, channel, destination, otp_hash, attempt_count, max_attempts, expires_at, verified_at, created_at)
                 VALUES
                    (:user_id, :reg_id, :channel, :dest, :otp_hash, 0, 5, DATE_ADD(NOW(6), INTERVAL 600 SECOND), NULL, NOW(6))'
            );
            $insOtp->execute([
                ':user_id' => $userId,
                ':reg_id' => $registrationId,
                ':channel' => $channel,
                ':dest' => $destination,
                ':otp_hash' => $otpHash,
            ]);
            $challengeId = (int) $this->pdo->lastInsertId();

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'registration_id' => $registrationId,
            'challenge_id' => $challengeId,
            'user_id' => $userId,
            'stage' => 'account_created',
            'channel' => $channel,
            'destination' => $destination,
            'expires_in_seconds' => 600,
            'edit_token' => $this->issueRegistrationEditToken($registrationId, $userId),
        ];
    }

    private function issueRegistrationEditToken(int $registrationId, int $userId): string
    {
        $secret = $this->config->requireAuthSecret();
        return hash_hmac('sha256', "reg_edit:{$registrationId}:{$userId}", $secret);
    }

    /**
     * @return array{registration_id: int, user_id: int}|null
     */
    private function findPendingUnverifiedRegistration(?string $email, ?string $phone): ?array
    {
        if ($email !== null) {
            $stmt = $this->pdo->prepare(
                'SELECT r.registration_id, u.user_id, r.stage, COALESCE(u.otp_verified, 0) AS otp_verified
                 FROM users u
                 INNER JOIN aya_registration_requests r ON r.user_id = u.user_id
                 WHERE LOWER(u.email) = LOWER(:email)
                 ORDER BY r.registration_id DESC
                 LIMIT 1'
            );
            $stmt->execute([':email' => $email]);
            $row = $stmt->fetch(PDO::FETCH_ASSOC);
            if (is_array($row) && (int) $row['otp_verified'] === 0 && (string) $row['stage'] === 'account_created') {
                return [
                    'registration_id' => (int) $row['registration_id'],
                    'user_id' => (int) $row['user_id'],
                ];
            }
        }
        if ($phone !== null) {
            $stmt = $this->pdo->prepare(
                'SELECT r.registration_id, u.user_id, r.stage, COALESCE(u.otp_verified, 0) AS otp_verified
                 FROM users u
                 INNER JOIN aya_registration_requests r ON r.user_id = u.user_id
                 WHERE u.phone = :phone
                 ORDER BY r.registration_id DESC
                 LIMIT 1'
            );
            $stmt->execute([':phone' => $phone]);
            $row = $stmt->fetch(PDO::FETCH_ASSOC);
            if (is_array($row) && (int) $row['otp_verified'] === 0 && (string) $row['stage'] === 'account_created') {
                return [
                    'registration_id' => (int) $row['registration_id'],
                    'user_id' => (int) $row['user_id'],
                ];
            }
        }
        return null;
    }

    /**
     * Stage 2 of 4-Stage Self-Registration: Verify 6-digit OTP challenge.
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function verifyOtp(array $body): array
    {
        $secret = $this->config->requireAuthSecret();
        $registrationId = $this->toPositiveInt($body['registration_id'] ?? null);
        $otp = is_string($body['otp'] ?? null) ? trim($body['otp']) : '';

        $errors = [];
        if ($registrationId === null) {
            $errors['registration_id'] = 'registration_id must be a positive integer';
        }
        if (preg_match('/^[0-9]{6}$/', $otp) !== 1) {
            $errors['otp'] = 'otp must be a 6-digit numeric code';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $registrationId */
        $this->pdo->beginTransaction();
        try {
            $stmt = $this->pdo->prepare(
                'SELECT c.challenge_id, c.user_id, c.registration_id, c.otp_hash, c.attempt_count, c.max_attempts,
                        c.verified_at, (c.expires_at <= NOW(6)) AS is_expired, r.stage
                 FROM aya_otp_challenges c
                 INNER JOIN aya_registration_requests r ON r.registration_id = c.registration_id
                 WHERE c.registration_id = :reg_id
                 ORDER BY c.challenge_id DESC
                 LIMIT 1
                 FOR UPDATE'
            );
            $stmt->execute([':reg_id' => $registrationId]);
            $challenge = $stmt->fetch(PDO::FETCH_ASSOC);

            if (!is_array($challenge)) {
                throw new NotFoundException('Registration OTP challenge not found');
            }

            $userId = (int) $challenge['user_id'];
            $challengeId = (int) $challenge['challenge_id'];

            if ($challenge['verified_at'] !== null) {
                $this->pdo->commit();
                return [
                    'registration_id' => $registrationId,
                    'user_id' => $userId,
                    'stage' => (string) $challenge['stage'],
                    'otp_verified' => true,
                    'onboarding_token' => $this->signOnboardingToken($registrationId, $userId, $secret),
                ];
            }

            if ((int) ($challenge['is_expired'] ?? 0) === 1) {
                $this->pdo->commit();
                throw new UnauthorizedException('otp_expired', 'OTP code has expired');
            }

            $attempts = (int) $challenge['attempt_count'];
            $maxAttempts = (int) $challenge['max_attempts'];
            if ($attempts >= $maxAttempts) {
                $this->pdo->commit();
                throw new ForbiddenException('otp_max_attempts_exceeded', 'Maximum OTP verification attempts exceeded');
            }

            if (!password_verify($otp, (string) $challenge['otp_hash'])) {
                $inc = $this->pdo->prepare('UPDATE aya_otp_challenges SET attempt_count = attempt_count + 1 WHERE challenge_id = :id');
                $inc->execute([':id' => $challengeId]);
                $this->pdo->commit();
                throw new UnauthorizedException('invalid_otp', 'Invalid 6-digit OTP code');
            }

            $this->pdo->prepare('UPDATE aya_otp_challenges SET verified_at = NOW(6) WHERE challenge_id = :id')
                ->execute([':id' => $challengeId]);
            $this->pdo->prepare('UPDATE users SET otp_verified = 1, date_modified = NOW(6) WHERE user_id = :uid')
                ->execute([':uid' => $userId]);
            $this->pdo->prepare(
                'UPDATE aya_registration_requests
                 SET stage = CASE WHEN stage = "account_created" THEN "otp_verified" ELSE stage END,
                     updated_at = NOW(6)
                 WHERE registration_id = :rid'
            )->execute([':rid' => $registrationId]);

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'registration_id' => $registrationId,
            'user_id' => $userId,
            'stage' => 'otp_verified',
            'verified' => true,
            'otp_verified' => true,
            'onboarding_token' => $this->signOnboardingToken($registrationId, $userId, $secret),
        ];
    }

    /**
     * Stage 3 of 4-Stage Self-Registration: Select target school + requested role/sub-role -> enters School Admin Approval Queue.
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function completeRegistration(array $body): array
    {
        $secret = $this->config->requireAuthSecret();
        $registrationId = $this->toPositiveInt($body['registration_id'] ?? null);
        $onboardingToken = is_string($body['onboarding_token'] ?? null) ? trim($body['onboarding_token']) : '';
        $schoolId = $this->toPositiveInt($body['school_id'] ?? null);
        $rawRole = is_string($body['requested_role'] ?? ($body['role'] ?? null))
            ? trim((string) ($body['requested_role'] ?? $body['role']))
            : '';
        $rawSubRole = is_string($body['requested_sub_role'] ?? ($body['sub_role'] ?? null))
            ? trim((string) ($body['requested_sub_role'] ?? $body['sub_role']))
            : null;
        $metadata = is_array($body['metadata'] ?? null) ? $body['metadata'] : [];

        $errors = [];
        if ($registrationId === null) {
            $errors['registration_id'] = 'registration_id must be a positive integer';
        }
        if ($onboardingToken === '') {
            $errors['onboarding_token'] = 'onboarding_token is required';
        }
        if ($schoolId === null) {
            $errors['school_id'] = 'school_id must be a positive integer';
        }

        [$normRole, $inferredSubRole] = $this->normalizeRoleAndSubRole($rawRole, $rawSubRole);
        if ($normRole === null || !in_array($normRole, self::SELF_REGISTRABLE_ROLES, true)) {
            $errors['requested_role'] = 'requested_role must be one of: ' . implode(', ', self::SELF_REGISTRABLE_ROLES);
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $registrationId */
        /** @var int $schoolId */
        /** @var string $normRole */
        $regStmt = $this->pdo->prepare(
            'SELECT registration_id, user_id, stage FROM aya_registration_requests WHERE registration_id = :id LIMIT 1'
        );
        $regStmt->execute([':id' => $registrationId]);
        $reg = $regStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($reg)) {
            throw new NotFoundException('Registration request not found');
        }

        $userId = (int) $reg['user_id'];
        $this->verifyOnboardingToken($onboardingToken, $registrationId, $userId, $secret);

        if ((string) $reg['stage'] === 'account_created') {
            throw new ForbiddenException('registration_otp_pending', 'OTP must be verified before selecting school and role');
        }
        if (in_array((string) $reg['stage'], ['approved', 'rejected'], true)) {
            throw new ValidationException(['stage' => 'Registration request has already been decided']);
        }

        $this->assertActiveSchoolExists($schoolId);

        $subRole = $inferredSubRole ?? $this->defaultSubRoleForRole($normRole);
        $metaJson = $metadata !== []
            ? json_encode($metadata, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR)
            : null;

        $upd = $this->pdo->prepare(
            'UPDATE aya_registration_requests
             SET school_id = :school_id,
                 requested_role = :role,
                 requested_sub_role = :sub_role,
                 metadata_json = :meta_json,
                 stage = "school_role_selected",
                 updated_at = NOW(6)
             WHERE registration_id = :id'
        );
        $upd->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
        $upd->bindValue(':role', $normRole, PDO::PARAM_STR);
        $upd->bindValue(':sub_role', $subRole, PDO::PARAM_STR);
        $upd->bindValue(':meta_json', $metaJson, $metaJson === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $upd->bindValue(':id', $registrationId, PDO::PARAM_INT);
        $upd->execute();

        $this->pdo->prepare('UPDATE users SET user_is = :role, date_modified = NOW(6) WHERE user_id = :uid')
            ->execute([':role' => $normRole, ':uid' => $userId]);

        $summary = $this->fetchRegistrationSummary($registrationId);

        return [
            'registration_id' => $registrationId,
            'stage' => 'school_role_selected',
            'school_id' => $schoolId,
            'requested_role' => $normRole,
            'requested_sub_role' => $subRole,
            'registration' => $summary,
        ];
    }

    /**
     * Stage 4 Admin Approval Queue: List registration requests for active school.
     *
     * @return array<string, mixed>
     */
    public function listRegistrations(AuthenticatedSession $session, ?string $stage, ?int $schoolIdFilter): array
    {
        $this->requireApprovalQueueRole($session);
        $role = $session->requireRole();

        $targetSchoolId = ($role === 'main_admin' && $schoolIdFilter !== null)
            ? $schoolIdFilter
            : $session->requireSchoolId();

        $validStages = ['account_created', 'otp_verified', 'school_role_selected', 'approved', 'rejected'];
        if ($stage !== null && !in_array($stage, $validStages, true)) {
            throw new ValidationException(['stage' => 'Invalid registration stage filter']);
        }

        $sql = 'SELECT r.registration_id, r.user_id, r.stage, r.school_id, r.requested_role, r.requested_sub_role,
                       r.metadata_json, r.reviewer_prime_id, r.reviewer_notes, r.approved_prime_id,
                       r.decided_at, r.created_at, r.updated_at,
                       u.name AS user_name, u.email AS user_email, u.phone AS user_phone, u.otp_verified
                FROM aya_registration_requests r
                INNER JOIN users u ON u.user_id = r.user_id
                WHERE r.school_id = :school_id';
        $params = [':school_id' => $targetSchoolId];

        if ($stage !== null) {
            $sql .= ' AND r.stage = :stage';
            $params[':stage'] = $stage;
        }
        $sql .= ' ORDER BY r.registration_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $items = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $items[] = $this->mapRegistrationRow($row);
        }

        return [
            'school_id' => $targetSchoolId,
            'registrations' => $items,
        ];
    }

    /**
     * Stage 4 Admin Approval Queue: Approve (provisions prime_users + prime_<role>) or Reject a registration.
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function decideRegistration(AuthenticatedSession $session, int $registrationId, array $body): array
    {
        $this->requireApprovalQueueRole($session);
        $actorRole = $session->requireRole();
        $reviewerPrimeId = $session->requirePrimeId();

        $decision = is_string($body['decision'] ?? null) ? strtolower(trim($body['decision'])) : '';
        if ($decision === '' && isset($body['approved']) && is_bool($body['approved'])) {
            $decision = $body['approved'] ? 'approve' : 'reject';
        }
        $reviewerNotes = is_string($body['reviewer_notes'] ?? ($body['reason'] ?? null))
            ? trim((string) ($body['reviewer_notes'] ?? $body['reason']))
            : null;
        if ($reviewerNotes === '') {
            $reviewerNotes = null;
        }

        $errors = [];
        if (!in_array($decision, ['approve', 'reject'], true)) {
            $errors['decision'] = 'decision must be approve or reject';
        }
        if ($decision === 'reject' && $reviewerNotes === null) {
            $errors['reviewer_notes'] = 'reviewer_notes is required when rejecting a registration';
        }
        if ($reviewerNotes !== null && strlen($reviewerNotes) > 500) {
            $errors['reviewer_notes'] = 'reviewer_notes must be at most 500 characters';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        $this->pdo->beginTransaction();
        try {
            $stmt = $this->pdo->prepare(
                'SELECT r.*, u.name AS user_name, u.email AS user_email, u.phone AS user_phone, u.otp_verified
                 FROM aya_registration_requests r
                 INNER JOIN users u ON u.user_id = r.user_id
                 WHERE r.registration_id = :id
                 LIMIT 1
                 FOR UPDATE'
            );
            $stmt->execute([':id' => $registrationId]);
            $reg = $stmt->fetch(PDO::FETCH_ASSOC);

            if (!is_array($reg)) {
                throw new NotFoundException('Registration request not found');
            }

            $regSchoolId = $reg['school_id'] !== null ? (int) $reg['school_id'] : null;
            if ($regSchoolId === null) {
                throw new ValidationException(['stage' => 'Registration has not selected a target school yet']);
            }
            if ($actorRole !== 'main_admin' && $regSchoolId !== $session->requireSchoolId()) {
                throw new ForbiddenException('forbidden_school_access', 'Registration belongs to another school');
            }

            $currentStage = (string) $reg['stage'];
            if ($currentStage === 'approved' && $decision === 'approve') {
                $this->pdo->commit();
                return ['registration' => $this->fetchRegistrationSummary($registrationId)];
            }
            if ($currentStage === 'rejected' && $decision === 'reject') {
                $this->pdo->commit();
                return ['registration' => $this->fetchRegistrationSummary($registrationId)];
            }
            if ($currentStage !== 'school_role_selected') {
                throw new ValidationException(['stage' => "Registration in stage '{$currentStage}' cannot be decided"]);
            }

            if ($decision === 'reject') {
                $upd = $this->pdo->prepare(
                    'UPDATE aya_registration_requests
                     SET stage = "rejected",
                         reviewer_prime_id = :reviewer_prime_id,
                         reviewer_notes = :notes,
                         decided_at = NOW(6),
                         updated_at = NOW(6)
                     WHERE registration_id = :id'
                );
                $upd->bindValue(':reviewer_prime_id', $reviewerPrimeId, PDO::PARAM_INT);
                $upd->bindValue(':notes', $reviewerNotes, PDO::PARAM_STR);
                $upd->bindValue(':id', $registrationId, PDO::PARAM_INT);
                $upd->execute();

                $this->pdo->commit();
                return ['registration' => $this->fetchRegistrationSummary($registrationId)];
            }

            // Approve -> provision prime_users + role record
            $meta = [];
            if (is_string($reg['metadata_json'] ?? null) && $reg['metadata_json'] !== '') {
                $decoded = json_decode($reg['metadata_json'], true);
                if (is_array($decoded)) {
                    $meta = $decoded;
                }
            }
            // Allow reviewer overrides in decide body (class, division, student_id, sub_role, job_title)
            foreach (['school_class_id', 'school_div_id', 'student_id', 'roll_number', 'job_title'] as $overrideKey) {
                if (isset($body[$overrideKey])) {
                    $meta[$overrideKey] = $body[$overrideKey];
                }
            }

            $requestedRole = is_string($reg['requested_role'] ?? null) ? $reg['requested_role'] : 'student';
            $requestedSubRole = is_string($body['sub_role'] ?? null) && trim($body['sub_role']) !== ''
                ? trim($body['sub_role'])
                : (is_string($reg['requested_sub_role'] ?? null) ? $reg['requested_sub_role'] : $this->defaultSubRoleForRole($requestedRole));

            $provisioned = $this->provisionSchoolMembership(
                userId: (int) $reg['user_id'],
                schoolId: $regSchoolId,
                role: $requestedRole,
                subRole: $requestedSubRole,
                fullName: (string) ($reg['user_name'] ?? 'Aya Member'),
                email: is_string($reg['user_email'] ?? null) ? $reg['user_email'] : null,
                phone: is_string($reg['user_phone'] ?? null) ? $reg['user_phone'] : null,
                meta: $meta,
                creatorPrimeId: $reviewerPrimeId
            );

            $upd = $this->pdo->prepare(
                'UPDATE aya_registration_requests
                 SET stage = "approved",
                     requested_sub_role = :sub_role,
                     reviewer_prime_id = :reviewer_prime_id,
                     reviewer_notes = :notes,
                     approved_prime_id = :approved_prime_id,
                     decided_at = NOW(6),
                     updated_at = NOW(6)
                 WHERE registration_id = :id'
            );
            $upd->bindValue(':sub_role', $requestedSubRole, PDO::PARAM_STR);
            $upd->bindValue(':reviewer_prime_id', $reviewerPrimeId, PDO::PARAM_INT);
            $upd->bindValue(':notes', $reviewerNotes, $reviewerNotes === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $upd->bindValue(':approved_prime_id', $provisioned['prime_id'], PDO::PARAM_INT);
            $upd->bindValue(':id', $registrationId, PDO::PARAM_INT);
            $upd->execute();

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'registration' => $this->fetchRegistrationSummary($registrationId),
            'provisioned_membership' => $provisioned,
        ];
    }

    /**
     * Reusable idempotent helper for provisioning `prime_users` + `prime_<role>` (used by Registration Approval & Manage Users CRUD).
     *
     * @param array<string, mixed> $meta
     * @return array{prime_id: int, account_id: int, role: string, sub_role: string}
     */
    public function provisionSchoolMembership(
        int $userId,
        int $schoolId,
        string $role,
        string $subRole,
        string $fullName,
        ?string $email,
        ?string $phone,
        array $meta,
        int $creatorPrimeId,
        bool $allowStaffDepartmentChange = true
    ): array {
        $parts = preg_split('/\s+/', trim($fullName)) ?: [];
        $firstName = is_string($meta['first_name'] ?? null) && trim($meta['first_name']) !== ''
            ? trim($meta['first_name'])
            : ($parts[0] ?? 'Aya');
        $lastName = is_string($meta['last_name'] ?? null) && trim($meta['last_name']) !== ''
            ? trim($meta['last_name'])
            : (count($parts) > 1 ? implode(' ', array_slice($parts, 1)) : 'Member');
        $middleName = is_string($meta['middle_name'] ?? null) ? trim($meta['middle_name']) : '';
        $sex = is_string($meta['sex'] ?? null) && in_array(strtolower(trim($meta['sex'])), ['male', 'female', 'other'], true)
            ? strtolower(trim($meta['sex']))
            : 'other';
        $dob = is_string($meta['date_of_birth'] ?? null) && preg_match('/^\d{4}-\d{2}-\d{2}$/', trim($meta['date_of_birth'])) === 1
            ? trim($meta['date_of_birth'])
            : '2000-01-01';
        $abb = strtoupper(substr(preg_replace('/[^A-Za-z]/', '', $firstName . $lastName) ?: 'AYA', 0, 3));

        $findPrime = $this->pdo->prepare(
            'SELECT user_prime_id FROM prime_users WHERE user_id = :uid AND school_id = :sid LIMIT 1'
        );
        $findPrime->execute([':uid' => $userId, ':sid' => $schoolId]);
        $existingPrime = $findPrime->fetchColumn();

        if ($existingPrime !== false) {
            $primeId = (int) $existingPrime;
            $this->pdo->prepare(
                'UPDATE prime_users SET is_deleted = 0, default_account_type = :role, date_modified = NOW(6) WHERE user_prime_id = :pid'
            )->execute([':role' => $role, ':pid' => $primeId]);
        } else {
            $insPrime = $this->pdo->prepare(
                'INSERT INTO prime_users
                    (school_id, user_id, primary_account_type, default_account_type, user_abb,
                     first_name, middle_name, last_name, sex, date_of_birth,
                     user_home_rectangle_image, user_home_square_image, is_deleted, created_by_user_prime_id,
                     date_created, date_modified)
                 VALUES
                    (:sid, :uid, :role, :drole, :abb, :fn, :mn, :ln, :sex, :dob, "", "", 0, :creator, NOW(6), NOW(6))'
            );
            $insPrime->execute([
                ':sid' => $schoolId,
                ':uid' => $userId,
                ':role' => $role,
                ':drole' => $role,
                ':abb' => $abb,
                ':fn' => $firstName,
                ':mn' => $middleName,
                ':ln' => $lastName,
                ':sex' => $sex,
                ':dob' => $dob,
                ':creator' => $creatorPrimeId,
            ]);
            $primeId = (int) $this->pdo->lastInsertId();
        }

        $jobTitle = is_string($meta['job_title'] ?? null) && trim($meta['job_title']) !== ''
            ? trim($meta['job_title'])
            : ucfirst(str_replace('_', ' ', $role));

        if (in_array($role, ['student', 'junior_kids'], true)) {
            $isJunior = ($role === 'junior_kids' || $subRole === 'junior_kids') ? 1 : 0;
            $divId = $this->toPositiveInt($meta['school_div_id'] ?? null);
            $classId = $this->toPositiveInt($meta['school_class_id'] ?? null);
            if ($divId !== null) {
                $div = $this->assertDivisionInSchool($divId, $schoolId);
                $classId = $div['school_class_id'];
            } else {
                $firstDiv = $this->pdo->prepare(
                    'SELECT school_div_id, school_class_id FROM school_div
                     WHERE school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)
                     ORDER BY school_div_id ASC LIMIT 1'
                );
                $firstDiv->execute([':sid' => $schoolId]);
                $dRow = $firstDiv->fetch(PDO::FETCH_ASSOC);
                if (!is_array($dRow)) {
                    throw new ValidationException(['school_div_id' => 'School must have at least one active division to enrol a student']);
                }
                $divId = (int) $dRow['school_div_id'];
                $classId = (int) $dRow['school_class_id'];
            }
            $rollNum = $this->toPositiveInt($meta['roll_number'] ?? null) ?? 1;
            $regCode = is_string($meta['school_student_reg_id'] ?? null) && trim($meta['school_student_reg_id']) !== ''
                ? trim($meta['school_student_reg_id'])
                : "AYA-S{$schoolId}-P{$primeId}";

            $existingId = $this->findRoleEntityId($primeId, $schoolId, 'student');
            if ($existingId !== null) {
                $this->pdo->prepare(
                    'UPDATE prime_students
                     SET is_junior = :jr, user_sub_account_type = :sub, school_class_id = :cid, school_div_id = :did,
                         student_first_name = :fn, student_last_name = :ln, is_deleted = 0, date_modified = NOW(6)
                     WHERE student_id = :id'
                )->execute([
                    ':jr' => $isJunior,
                    ':sub' => $subRole,
                    ':cid' => $classId,
                    ':did' => $divId,
                    ':fn' => $firstName,
                    ':ln' => $lastName,
                    ':id' => $existingId,
                ]);
                $accountId = $existingId;
            } else {
                $ins = $this->pdo->prepare(
                    'INSERT INTO prime_students
                        (roll_number, prime_id, user_sub_account_type, school_student_reg_id, school_id, school_div_id, school_class_id,
                         student_lat, student_lan, location_tracking, student_sex, student_abb,
                         student_first_name, student_middle_name, student_last_name, is_junior,
                         student_email_address, student_phone_number, student_activate_app, is_deleted,
                         created_by_user_prime_id, date_of_birth, date_created, date_modified)
                     VALUES
                        (:roll, :pid, :sub, :reg, :sid, :did, :cid, 0.0, 0.0, 0, :sex, :abb,
                         :fn, :mn, :ln, :jr, :email, :phone, 1, 0, :creator, :dob, NOW(6), NOW(6))'
                );
                $ins->execute([
                    ':roll' => $rollNum,
                    ':pid' => $primeId,
                    ':sub' => $subRole,
                    ':reg' => $regCode,
                    ':sid' => $schoolId,
                    ':did' => $divId,
                    ':cid' => $classId,
                    ':sex' => $sex,
                    ':abb' => $abb,
                    ':fn' => $firstName,
                    ':mn' => $middleName,
                    ':ln' => $lastName,
                    ':jr' => $isJunior,
                    ':email' => $email,
                    ':phone' => $phone,
                    ':creator' => $creatorPrimeId,
                    ':dob' => $dob,
                ]);
                $accountId = (int) $this->pdo->lastInsertId();
            }
        } elseif ($role === 'guardian') {
            $studentId = $this->toPositiveInt($meta['student_id'] ?? null);
            if ($studentId !== null) {
                $this->assertStudentInSchool($studentId, $schoolId);
            } else {
                $firstSt = $this->pdo->prepare(
                    'SELECT student_id FROM prime_students WHERE school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL) ORDER BY student_id ASC LIMIT 1'
                );
                $firstSt->execute([':sid' => $schoolId]);
                $stVal = $firstSt->fetchColumn();
                if ($stVal === false) {
                    throw new ValidationException(['student_id' => 'student_id is required to provision a guardian']);
                }
                $studentId = (int) $stVal;
            }

            $chk = $this->pdo->prepare(
                'SELECT guardian_id FROM prime_guardians WHERE prime_id = :pid AND school_id = :sid AND student_id = :stid LIMIT 1'
            );
            $chk->execute([':pid' => $primeId, ':sid' => $schoolId, ':stid' => $studentId]);
            $existingG = $chk->fetchColumn();
            if ($existingG !== false) {
                $this->pdo->prepare(
                    'UPDATE prime_guardians SET user_sub_account_type = :sub, is_deleted = 0, date_modified = NOW(6) WHERE guardian_id = :id'
                )->execute([':sub' => $subRole, ':id' => (int) $existingG]);
                $accountId = (int) $existingG;
            } else {
                $ins = $this->pdo->prepare(
                    'INSERT INTO prime_guardians
                        (prime_id, student_id, school_id, user_sub_account_type, guardian_app_activate, guardian_abb,
                         guardian_first_name, guardian_middle_name, guardian_last_name, guardian_email_address,
                         guardian_phone_number, is_deleted, created_by_user_prime_id, date_created, date_modified)
                     VALUES
                        (:pid, :stid, :sid, :sub, 1, :abb, :fn, :mn, :ln, :email, :phone, 0, :creator, NOW(6), NOW(6))'
                );
                $ins->execute([
                    ':pid' => $primeId,
                    ':stid' => $studentId,
                    ':sid' => $schoolId,
                    ':sub' => $subRole,
                    ':abb' => $abb,
                    ':fn' => $firstName,
                    ':mn' => $middleName,
                    ':ln' => $lastName,
                    ':email' => $email,
                    ':phone' => $phone,
                    ':creator' => $creatorPrimeId,
                ]);
                $accountId = (int) $this->pdo->lastInsertId();
            }
        } elseif ($role === 'teacher') {
            $empId = $this->ensureEmployeeRow($primeId, $schoolId, $subRole, $sex, $dob);
            $isClassTeacher = ($subRole === 'teacher_type_a') ? 1 : 0;
            $existingT = $this->findRoleEntityId($primeId, $schoolId, 'teacher');
            if ($existingT !== null) {
                $this->pdo->prepare(
                    'UPDATE prime_teachers SET user_sub_account_type = :sub, is_class_teacher = :ct, teacher_job_title = :jt, is_deleted = 0, date_modified = NOW(6) WHERE teacher_id = :id'
                )->execute([':sub' => $subRole, ':ct' => $isClassTeacher, ':jt' => $jobTitle, ':id' => $existingT]);
                $accountId = $existingT;
            } else {
                $ins = $this->pdo->prepare(
                    'INSERT INTO prime_teachers
                        (prime_id, user_sub_account_type, employee_id, school_id, is_class_teacher, teacher_abb,
                         teacher_first_name, teacher_middle_name, teacher_last_name, teacher_email_address,
                         teacher_phone_number, teacher_activate_app, is_deleted, teacher_job_title,
                         created_by_user_prime_id, date_created, date_modified)
                     VALUES
                        (:pid, :sub, :emp, :sid, :ct, :abb, :fn, :mn, :ln, :email, :phone, 1, 0, :jt, :creator, NOW(6), NOW(6))'
                );
                $ins->execute([
                    ':pid' => $primeId,
                    ':sub' => $subRole,
                    ':emp' => $empId,
                    ':sid' => $schoolId,
                    ':ct' => $isClassTeacher,
                    ':abb' => $abb,
                    ':fn' => $firstName,
                    ':mn' => $middleName,
                    ':ln' => $lastName,
                    ':email' => $email,
                    ':phone' => $phone,
                    ':jt' => $jobTitle,
                    ':creator' => $creatorPrimeId,
                ]);
                $accountId = (int) $this->pdo->lastInsertId();
            }
        } elseif ($role === 'staff') {
            if (!in_array($subRole, ['staff_type_a', 'staff_type_b', 'staff_type_c', 'staff_type_d'], true)) {
                throw new ValidationException(['sub_role' => 'A valid staff department sub_role (staff_type_a..staff_type_d) is required']);
            }
            $empId = $this->ensureEmployeeRow($primeId, $schoolId, $subRole, $sex, $dob);
            $existingS = $this->findRoleEntityId($primeId, $schoolId, 'staff');
            if ($existingS !== null) {
                if (!$allowStaffDepartmentChange) {
                    throw new ForbiddenException('forbidden_privilege_escalation', 'Staff accounts cannot change staff department assignments');
                }
                $this->pdo->prepare(
                    'UPDATE prime_staff SET user_sub_account_type = :sub, staff_job_title = :jt, is_deleted = 0, date_modified = NOW(6) WHERE staff_id = :id'
                )->execute([':sub' => $subRole, ':jt' => $jobTitle, ':id' => $existingS]);
                $accountId = $existingS;
            } else {
                $ins = $this->pdo->prepare(
                    'INSERT INTO prime_staff
                        (prime_id, user_sub_account_type, employee_id, school_id, contacts_set, staff_abb,
                         staff_first_name, staff_middle_name, staff_last_name, staff_email_address,
                         staff_phone_number, staff_activate_app, is_deleted, is_public, staff_job_title,
                         created_by_user_prime_id, date_created, date_modified)
                     VALUES
                        (:pid, :sub, :emp, :sid, 1, :abb, :fn, :mn, :ln, :email, :phone, 1, 0, 1, :jt, :creator, NOW(6), NOW(6))'
                );
                $ins->execute([
                    ':pid' => $primeId,
                    ':sub' => $subRole,
                    ':emp' => $empId,
                    ':sid' => $schoolId,
                    ':abb' => $abb,
                    ':fn' => $firstName,
                    ':mn' => $middleName,
                    ':ln' => $lastName,
                    ':email' => $email,
                    ':phone' => $phone,
                    ':jt' => $jobTitle,
                    ':creator' => $creatorPrimeId,
                ]);
                $accountId = (int) $this->pdo->lastInsertId();
            }
        } elseif ($role === 'principal') {
            $empId = $this->ensureEmployeeRow($primeId, $schoolId, 'principal', $sex, $dob);
            $existingP = $this->findRoleEntityId($primeId, $schoolId, 'principal');
            if ($existingP !== null) {
                $accountId = $existingP;
            } else {
                $ins = $this->pdo->prepare(
                    'INSERT INTO prime_principals
                        (prime_id, user_sub_account_type, employee_id, school_id, principal_abb,
                         principal_first_name, principal_middle_name, principal_last_name,
                         principal_email_address, principal_phone_number, principal_activate_app,
                         is_deleted, principal_title, created_by_user_prime_id, date_created, date_modified)
                     VALUES
                        (:pid, "principal", :emp, :sid, :abb, :fn, :mn, :ln, :email, :phone, 1, 0, :jt, :creator, NOW(6), NOW(6))'
                );
                $ins->execute([
                    ':pid' => $primeId,
                    ':emp' => $empId,
                    ':sid' => $schoolId,
                    ':abb' => $abb,
                    ':fn' => $firstName,
                    ':mn' => $middleName,
                    ':ln' => $lastName,
                    ':email' => $email,
                    ':phone' => $phone,
                    ':jt' => $jobTitle,
                    ':creator' => $creatorPrimeId,
                ]);
                $accountId = (int) $this->pdo->lastInsertId();
            }
        } elseif ($role === 'school_admin') {
            $existingA = $this->findRoleEntityId($primeId, $schoolId, 'school_admin');
            if ($existingA !== null) {
                $accountId = $existingA;
            } else {
                $ins = $this->pdo->prepare(
                    'INSERT INTO prime_school_admin
                        (prime_id, user_sub_account_type, school_id, school_admin_first_name, school_admin_middle_name,
                         school_admin_last_name, school_admin_abb, school_admin_job_title, school_admin_email_address,
                         school_admin_phone_number, is_deleted, school_admin_activate_app, created_by_user_prime_id,
                         date_created, date_modified)
                     VALUES
                        (:pid, "school_admin", :sid, :fn, :mn, :ln, :abb, :jt, :email, :phone, 0, 1, :creator, NOW(6), NOW(6))'
                );
                $ins->execute([
                    ':pid' => $primeId,
                    ':sid' => $schoolId,
                    ':fn' => $firstName,
                    ':mn' => $middleName,
                    ':ln' => $lastName,
                    ':abb' => $abb,
                    ':jt' => $jobTitle,
                    ':email' => $email,
                    ':phone' => $phone,
                    ':creator' => $creatorPrimeId,
                ]);
                $accountId = (int) $this->pdo->lastInsertId();
            }
        } elseif ($role === 'trustee') {
            $existingTr = $this->findRoleEntityId($primeId, $schoolId, 'trustee');
            if ($existingTr !== null) {
                $accountId = $existingTr;
            } else {
                $ins = $this->pdo->prepare(
                    'INSERT INTO prime_trustee
                        (user_prime_id, is_deleted, school_id, user_sub_account_type, trustee_first_name, trustee_middle_name,
                         trustee_last_name, trustee_abb, trustee_job_title, trustee_email_address, trustee_phone_number,
                         date_of_birth, trustee_app_activate, created_by_user_prime_id, date_created, date_modified)
                     VALUES
                        (:pid, 0, :sid, "trustee", :fn, :mn, :ln, :abb, :jt, :email, :phone, :dob, 1, :creator, NOW(6), NOW(6))'
                );
                $ins->execute([
                    ':pid' => $primeId,
                    ':sid' => $schoolId,
                    ':fn' => $firstName,
                    ':mn' => $middleName,
                    ':ln' => $lastName,
                    ':abb' => $abb,
                    ':jt' => $jobTitle,
                    ':email' => $email,
                    ':phone' => $phone,
                    ':dob' => $dob,
                    ':creator' => $creatorPrimeId,
                ]);
                $accountId = (int) $this->pdo->lastInsertId();
            }
        } elseif ($role === 'ex_student') {
            $existingEx = $this->findRoleEntityId($primeId, $schoolId, 'ex_student');
            if ($existingEx !== null) {
                $accountId = $existingEx;
            } else {
                $ins = $this->pdo->prepare(
                    'INSERT INTO prime_ex_students
                        (school_id, ex_student_class_id, ex_student_division_id, user_prime_id, user_sub_account_type,
                         is_deleted, ex_student_activate_app, ex_student_first_name, ex_student_middle_name,
                         ex_student_last_name, ex_student_abb, ex_student_phone_number, ex_student_email_address,
                         date_of_birth, created_by_user_prime_id, date_created, date_modified)
                     VALUES
                        (:sid, NULL, NULL, :pid, "ex_student", 0, 1, :fn, :mn, :ln, :abb, :phone, :email, :dob, :creator, NOW(6), NOW(6))'
                );
                $ins->execute([
                    ':sid' => $schoolId,
                    ':pid' => $primeId,
                    ':fn' => $firstName,
                    ':mn' => $middleName,
                    ':ln' => $lastName,
                    ':abb' => $abb,
                    ':phone' => $phone,
                    ':email' => $email,
                    ':dob' => $dob,
                    ':creator' => $creatorPrimeId,
                ]);
                $accountId = (int) $this->pdo->lastInsertId();
            }
        } else {
            throw new ValidationException(['role' => "Unsupported school provisioning role: {$role}"]);
        }

        return [
            'prime_id' => $primeId,
            'account_id' => $accountId,
            'role' => $role,
            'sub_role' => $subRole,
        ];
    }

    public function authenticateBearerToken(string $rawToken, bool $allowBlocked = false): AuthenticatedSession
    {
        $tokenHash = hash('sha256', $rawToken);

        $stmt = $this->pdo->prepare(
            'SELECT
                s.session_id,
                s.user_id,
                s.active_school_id,
                s.active_prime_id,
                s.active_role,
                s.active_sub_role,
                s.active_student_id,
                s.expires_at,
                s.revoked_at,
                (s.expires_at <= NOW(6)) AS is_expired,
                u.email,
                u.phone,
                u.name,
                u.user_blocked,
                u.user_blocked_message
             FROM aya_sessions s
             INNER JOIN users u ON u.user_id = s.user_id
             WHERE s.token_hash = :token_hash
             LIMIT 1'
        );
        $stmt->execute([':token_hash' => $tokenHash]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($row)) {
            throw new UnauthorizedException('unauthenticated', 'Invalid authentication token');
        }

        if ($row['revoked_at'] !== null) {
            throw new UnauthorizedException('session_revoked', 'Session has been revoked');
        }

        if ((int) ($row['is_expired'] ?? 0) === 1) {
            throw new UnauthorizedException('session_expired', 'Session has expired');
        }

        $activeSchoolId = $row['active_school_id'] !== null ? (int) $row['active_school_id'] : null;
        $isBlocked = (int) ($row['user_blocked'] ?? 0) !== 0;
        $blockedMessage = is_string($row['user_blocked_message'] ?? null) && trim($row['user_blocked_message']) !== ''
            ? trim($row['user_blocked_message'])
            : ($isBlocked ? 'User account is blocked' : null);
        $schoolContact = $isBlocked ? $this->resolveSchoolContact((int) $row['user_id'], $activeSchoolId) : null;

        if ($isBlocked && !$allowBlocked) {
            $details = $schoolContact !== null ? ['school_contact' => $schoolContact] : [];
            throw new ForbiddenException('user_blocked', $blockedMessage ?? 'User account is blocked', $details);
        }

        $sessionId = (int) $row['session_id'];
        $touch = $this->pdo->prepare('UPDATE aya_sessions SET last_seen_at = NOW(6) WHERE session_id = :id');
        $touch->execute([':id' => $sessionId]);

        $activePrimeId = $row['active_prime_id'] !== null ? (int) $row['active_prime_id'] : null;
        $activeRole = is_string($row['active_role'] ?? null) ? $row['active_role'] : null;
        $activeSubRole = is_string($row['active_sub_role'] ?? null) && $row['active_sub_role'] !== ''
            ? $row['active_sub_role']
            : $this->resolveSubRoleForActiveContext($activePrimeId, $activeSchoolId, $activeRole);

        return new AuthenticatedSession(
            sessionId: $sessionId,
            userId: (int) $row['user_id'],
            email: is_string($row['email'] ?? null) ? $row['email'] : null,
            phone: is_string($row['phone'] ?? null) ? $row['phone'] : null,
            name: is_string($row['name'] ?? null) ? $row['name'] : null,
            userBlocked: $isBlocked,
            activeSchoolId: $activeSchoolId,
            activePrimeId: $activePrimeId,
            activeRole: $activeRole,
            activeStudentId: $row['active_student_id'] !== null ? (int) $row['active_student_id'] : null,
            expiresAt: $this->formatIsoUtc(is_string($row['expires_at'] ?? null) ? $row['expires_at'] : null),
            activeSubRole: $activeSubRole,
            departmentScope: self::resolveDepartmentScope($activeRole, $activeSubRole),
            userBlockedMessage: $blockedMessage,
            schoolContact: $schoolContact
        );
    }

    private function resolveSchoolContact(int $userId, ?int $activeSchoolId): ?string
    {
        if ($activeSchoolId !== null && $activeSchoolId > 0) {
            $stmt = $this->pdo->prepare(
                'SELECT NULLIF(TRIM(gs.phone), "") AS phone
                 FROM prime_schools ps
                 INNER JOIN guest_schools gs ON gs.guest_school_id = ps.guest_school_id
                 WHERE ps.school_id = :sid
                 LIMIT 1'
            );
            $stmt->execute([':sid' => $activeSchoolId]);
            $val = $stmt->fetchColumn();
            if (is_string($val) && $val !== '') {
                return $val;
            }
        }

        $stmt = $this->pdo->prepare(
            'SELECT NULLIF(TRIM(gs.phone), "") AS phone
             FROM prime_users pu
             INNER JOIN prime_schools ps ON ps.school_id = pu.school_id
             INNER JOIN guest_schools gs ON gs.guest_school_id = ps.guest_school_id
             WHERE pu.user_id = :uid AND (pu.is_deleted = 0 OR pu.is_deleted IS NULL)
             ORDER BY pu.user_prime_id ASC
             LIMIT 1'
        );
        $stmt->execute([':uid' => $userId]);
        $val = $stmt->fetchColumn();
        return is_string($val) && $val !== '' ? $val : null;
    }

    public function logout(int $sessionId): void
    {
        $stmt = $this->pdo->prepare(
            'UPDATE aya_sessions SET revoked_at = NOW(6) WHERE session_id = :id AND revoked_at IS NULL'
        );
        $stmt->execute([':id' => $sessionId]);
    }

    /**
     * @return array<string, mixed>
     */
    public function createPairingToken(AuthenticatedSession $session, string $purpose, ?int $targetPrimeId): array
    {
        if (!$this->config->pairingEnabled) {
            throw new ForbiddenException('pairing_disabled', 'Device pairing is disabled on this server');
        }

        $this->config->requireAuthSecret();

        $purpose = trim($purpose);
        if (!in_array($purpose, ['self_device', 'onboarding'], true)) {
            throw new ValidationException(['purpose' => 'purpose must be self_device or onboarding']);
        }

        if ($this->config->env !== 'test') {
            $bucket = 'pair_create:' . $session->userId;
            $this->assertWithinRateLimit($bucket, 10, 300);
            $this->recordRateLimitHit($bucket, 300);
        }

        $targetUserId = $session->userId;
        $targetSchoolId = $session->activeSchoolId;
        $targetRole = $session->activeRole;
        $targetSubRole = $session->activeSubRole;
        $targetStudentId = $session->activeStudentId;

        if ($purpose === 'onboarding') {
            $issuerRole = $session->requireRole();
            if (!in_array($issuerRole, ['school_admin', 'principal', 'main_admin'], true)) {
                throw new ForbiddenException('forbidden_role', 'Onboarding pairing requires school_admin, principal, or main_admin role');
            }

            $activeSchoolId = $session->requireSchoolId();
            if ($targetPrimeId === null || $targetPrimeId <= 0) {
                throw new ValidationException(['target_prime_id' => 'target_prime_id must be a positive integer for onboarding']);
            }

            $targetStmt = $this->pdo->prepare(
                'SELECT pu.user_prime_id, pu.user_id, pu.school_id,
                        u.email, u.user_blocked, u.user_blocked_message, u.user_is
                 FROM prime_users pu
                 INNER JOIN users u ON u.user_id = pu.user_id
                 WHERE pu.user_prime_id = :pid
                   AND pu.school_id = :sid
                   AND (pu.is_deleted = 0 OR pu.is_deleted IS NULL)
                 LIMIT 1'
            );
            $targetStmt->execute([
                ':pid' => $targetPrimeId,
                ':sid' => $activeSchoolId,
            ]);
            $targetRow = $targetStmt->fetch(PDO::FETCH_ASSOC);
            if (!is_array($targetRow)) {
                throw new NotFoundException('Target school user not found');
            }

            $targetUserId = (int) $targetRow['user_id'];
            $targetEmail = strtolower(trim(is_string($targetRow['email'] ?? null) ? $targetRow['email'] : ''));
            $targetUserIs = strtolower(trim(is_string($targetRow['user_is'] ?? null) ? $targetRow['user_is'] : ''));
            $isTargetMainAdmin = $targetUserIs === 'main_admin' || $this->findGlobalMainAdminPrimeId($targetUserId) !== null;

            if (
                $this->config->env === 'production'
                && $isTargetMainAdmin
                && str_ends_with($targetEmail, '@aya.example.test')
            ) {
                throw new ForbiddenException('demo_admin_disabled', 'Demo super-admin account is disabled in production');
            }
            if ($isTargetMainAdmin) {
                throw new ForbiddenException('forbidden_role', 'Cannot create onboarding pairing token for main_admin');
            }

            if ((int) ($targetRow['user_blocked'] ?? 0) !== 0) {
                $msg = is_string($targetRow['user_blocked_message'] ?? null) && trim($targetRow['user_blocked_message']) !== ''
                    ? trim($targetRow['user_blocked_message'])
                    : 'User account is blocked';
                throw new ForbiddenException('user_blocked', $msg);
            }

            if ($issuerRole !== 'main_admin') {
                $schoolCountStmt = $this->pdo->prepare(
                    'SELECT COUNT(DISTINCT pu.school_id)
                     FROM prime_users pu
                     INNER JOIN prime_schools ps ON ps.school_id = pu.school_id
                     WHERE pu.user_id = :uid
                       AND (pu.is_deleted = 0 OR pu.is_deleted IS NULL)
                       AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)
                       AND ps.school_active = 1'
                );
                $schoolCountStmt->execute([':uid' => $targetUserId]);
                if ((int) $schoolCountStmt->fetchColumn() > 1) {
                    throw new ForbiddenException(
                        'multi_school_onboarding_forbidden',
                        'Multi-school users cannot be onboarded by a single-school administrator'
                    );
                }
            }

            $targetRoles = $this->findRolesForPrime($targetPrimeId, $activeSchoolId);
            if ($targetRoles === []) {
                throw new ForbiddenException('forbidden_role', 'Target user holds no active roles in this school');
            }

            if ($issuerRole === 'principal') {
                $allowedForPrincipal = ['student', 'junior_kids', 'guardian', 'teacher', 'staff', 'ex_student'];
                foreach ($targetRoles as $tr) {
                    if (!in_array($tr, $allowedForPrincipal, true)) {
                        throw new ForbiddenException('forbidden_role', 'Principal cannot onboard a user with role: ' . $tr);
                    }
                }
            } elseif ($issuerRole === 'school_admin') {
                $forbiddenForSchoolAdmin = ['school_admin', 'trustee', 'main_admin'];
                foreach ($targetRoles as $tr) {
                    if (in_array($tr, $forbiddenForSchoolAdmin, true)) {
                        throw new ForbiddenException('forbidden_role', 'School admin cannot onboard a user with role: ' . $tr);
                    }
                }
            }

            $activeCountStmt = $this->pdo->prepare(
                'SELECT COUNT(*)
                 FROM aya_pairing_tokens
                 WHERE issued_by_user_id = :uid
                   AND purpose = "onboarding"
                   AND consumed_at IS NULL
                   AND revoked_at IS NULL
                   AND expires_at > NOW(6)'
            );
            $activeCountStmt->execute([':uid' => $session->userId]);
            if ((int) $activeCountStmt->fetchColumn() >= 5) {
                throw new class () extends HttpException {
                    public function __construct()
                    {
                        parent::__construct(429, 'too_many_active_tokens', 'Maximum active onboarding pairing tokens reached. Please wait or revoke an existing token.');
                    }
                };
            }

            $targetSchoolId = $activeSchoolId;
            $targetRole = null;
            $targetSubRole = null;
            $targetStudentId = null;
        }

        // Opportunistic cleanup of pairing tokens expired more than 1 day ago
        $this->pdo->exec('DELETE FROM aya_pairing_tokens WHERE expires_at < DATE_SUB(NOW(6), INTERVAL 1 DAY) LIMIT 100');

        $rawToken = bin2hex(random_bytes(32));
        $tokenHash = hash('sha256', $rawToken);
        $ttl = $this->config->pairingTtlSeconds;

        $this->pdo->beginTransaction();
        try {
            if ($purpose === 'self_device') {
                $this->pdo->prepare(
                    'UPDATE aya_pairing_tokens
                     SET revoked_at = NOW(6)
                     WHERE issued_by_user_id = :uid
                       AND purpose = "self_device"
                       AND consumed_at IS NULL
                       AND revoked_at IS NULL'
                )->execute([':uid' => $session->userId]);
            }

            $insert = $this->pdo->prepare(
                'INSERT INTO aya_pairing_tokens
                    (token_hash, purpose, target_user_id, issued_by_user_id, target_school_id,
                     target_role, target_sub_role, target_student_id, expires_at, consumed_at, revoked_at, created_at)
                 VALUES
                    (:token_hash, :purpose, :target_user_id, :issued_by_user_id, :target_school_id,
                     :target_role, :target_sub_role, :target_student_id, DATE_ADD(NOW(6), INTERVAL :ttl SECOND), NULL, NULL, NOW(6))'
            );
            $insert->bindValue(':token_hash', $tokenHash, PDO::PARAM_STR);
            $insert->bindValue(':purpose', $purpose, PDO::PARAM_STR);
            $insert->bindValue(':target_user_id', $targetUserId, PDO::PARAM_INT);
            $insert->bindValue(':issued_by_user_id', $session->userId, PDO::PARAM_INT);
            $insert->bindValue(':target_school_id', $targetSchoolId, $targetSchoolId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insert->bindValue(':target_role', $targetRole, $targetRole === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $insert->bindValue(':target_sub_role', $targetSubRole, $targetSubRole === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $insert->bindValue(':target_student_id', $targetStudentId, $targetStudentId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insert->bindValue(':ttl', $ttl, PDO::PARAM_INT);
            $insert->execute();

            $pairingId = (int) $this->pdo->lastInsertId();
            $expStmt = $this->pdo->prepare('SELECT expires_at FROM aya_pairing_tokens WHERE pairing_id = :id LIMIT 1');
            $expStmt->execute([':id' => $pairingId]);
            $expRaw = $expStmt->fetchColumn();

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'pairing_id' => $pairingId,
            'pairing_token' => $rawToken,
            'purpose' => $purpose,
            'expires_at' => $this->formatIsoUtc(is_string($expRaw) ? $expRaw : null),
            'server_url' => $this->config->publicBaseUrl,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function exchangePairingToken(string $rawToken, ?string $clientIp): array
    {
        if (!$this->config->pairingEnabled) {
            throw new ForbiddenException('pairing_disabled', 'Device pairing is disabled on this server');
        }

        $this->config->requireAuthSecret();

        if ($this->config->env !== 'test' && $clientIp !== null && trim($clientIp) !== '') {
            $bucket = 'pair_exchange_ip:' . trim($clientIp);
            $this->assertWithinRateLimit($bucket, 20, 60);
            $this->recordRateLimitHit($bucket, 60);
        }

        $trimmedToken = trim($rawToken);
        if (strlen($trimmedToken) < 32) {
            throw new UnauthorizedException('pairing_token_invalid', 'Invalid or expired pairing token');
        }

        $tokenHash = hash('sha256', $trimmedToken);

        $this->pdo->beginTransaction();
        try {
            $stmt = $this->pdo->prepare(
                'SELECT pairing_id, purpose, target_user_id, issued_by_user_id,
                        target_school_id, target_role, target_sub_role, target_student_id,
                        consumed_at, revoked_at, (expires_at <= NOW(6)) AS is_expired
                 FROM aya_pairing_tokens
                 WHERE token_hash = :hash
                 LIMIT 1
                 FOR UPDATE'
            );
            $stmt->execute([':hash' => $tokenHash]);
            $row = $stmt->fetch(PDO::FETCH_ASSOC);

            if (
                !is_array($row)
                || $row['consumed_at'] !== null
                || $row['revoked_at'] !== null
                || (int) ($row['is_expired'] ?? 0) === 1
            ) {
                $this->pdo->rollBack();
                throw new UnauthorizedException('pairing_token_invalid', 'Invalid or expired pairing token');
            }

            $this->pdo->prepare(
                'UPDATE aya_pairing_tokens SET consumed_at = NOW(6) WHERE pairing_id = :id'
            )->execute([':id' => (int) $row['pairing_id']]);

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        $targetUserId = (int) $row['target_user_id'];
        $userStmt = $this->pdo->prepare(
            'SELECT user_id, email, phone, name, password_hash, user_blocked, user_blocked_message, user_is, otp_verified
             FROM users
             WHERE user_id = :uid
             LIMIT 1'
        );
        $userStmt->execute([':uid' => $targetUserId]);
        $user = $userStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($user)) {
            throw new UnauthorizedException('pairing_token_invalid', 'Target account is no longer available');
        }

        $userEmail = strtolower(trim(is_string($user['email'] ?? null) ? $user['email'] : ''));
        $userRole = strtolower(trim(is_string($user['user_is'] ?? null) ? $user['user_is'] : ''));
        if (
            $this->config->env === 'production'
            && str_ends_with($userEmail, '@aya.example.test')
            && ($userRole === 'main_admin' || $this->findGlobalMainAdminPrimeId($targetUserId) !== null)
        ) {
            throw new ForbiddenException('demo_admin_disabled', 'Demo super-admin account is disabled in production');
        }

        $sessionResult = $this->issueSessionForUserRow($user);

        $targetSchoolId = $row['target_school_id'] !== null ? (int) $row['target_school_id'] : null;
        $targetRole = is_string($row['target_role'] ?? null) && trim($row['target_role']) !== ''
            ? trim($row['target_role'])
            : null;
        $targetSubRole = is_string($row['target_sub_role'] ?? null) && trim($row['target_sub_role']) !== ''
            ? trim($row['target_sub_role'])
            : null;
        $targetStudentId = $row['target_student_id'] !== null ? (int) $row['target_student_id'] : null;

        if ($targetSchoolId !== null || $targetRole === 'guest') {
            $newSession = $this->authenticateBearerToken((string) $sessionResult['access_token']);
            try {
                $switched = $this->switchContext($newSession, $targetSchoolId, $targetRole, $targetStudentId, $targetSubRole);
            } catch (Throwable $e) {
                $this->logout($newSession->sessionId);
                throw $e;
            }
            $sessionResult['active_context'] = $switched['active_context'];
            $sessionResult['linked_children'] = $switched['linked_children'];
        }

        return $sessionResult;
    }

    /**
     * @return array<string, mixed>
     */
    public function revokePairingToken(AuthenticatedSession $session, int $pairingId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT pairing_id, issued_by_user_id, target_user_id
             FROM aya_pairing_tokens
             WHERE pairing_id = :id
             LIMIT 1'
        );
        $stmt->execute([':id' => $pairingId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($row)) {
            throw new NotFoundException('Pairing token not found');
        }

        $issuerId = (int) $row['issued_by_user_id'];
        $targetId = (int) $row['target_user_id'];
        if ($issuerId !== $session->userId && $targetId !== $session->userId) {
            throw new ForbiddenException('forbidden_role', 'Only the issuer or target user may revoke this pairing token');
        }

        $this->pdo->prepare(
            'UPDATE aya_pairing_tokens
             SET revoked_at = NOW(6)
             WHERE pairing_id = :id
               AND consumed_at IS NULL
               AND revoked_at IS NULL'
        )->execute([':id' => $pairingId]);

        return [
            'pairing_id' => $pairingId,
            'revoked' => true,
        ];
    }

    /**
     * @return list<array<string, mixed>>
     */
    public function getMemberships(int $userId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT
                pu.user_prime_id,
                pu.school_id,
                pu.primary_account_type,
                pu.default_account_type,
                COALESCE(gs.title, CONCAT("School #", pu.school_id)) AS school_name
             FROM prime_users pu
             INNER JOIN prime_schools ps ON ps.school_id = pu.school_id
             INNER JOIN guest_schools gs ON gs.guest_school_id = ps.guest_school_id
             WHERE pu.user_id = :user_id
               AND (pu.is_deleted = 0 OR pu.is_deleted IS NULL)
               AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)
               AND ps.school_active = 1
             ORDER BY pu.user_prime_id ASC'
        );
        $stmt->execute([':user_id' => $userId]);
        $rows = $stmt->fetchAll(PDO::FETCH_ASSOC);

        $memberships = [];
        foreach ($rows as $row) {
            $primeId = (int) $row['user_prime_id'];
            $schoolId = (int) $row['school_id'];
            $roles = $this->findRolesForPrime($primeId, $schoolId);

            [$preferred] = $this->normalizeRoleAndSubRole((string) ($row['default_account_type'] ?? ''), null);
            if ($preferred === null || !in_array($preferred, $roles, true)) {
                [$preferred] = $this->normalizeRoleAndSubRole((string) ($row['primary_account_type'] ?? ''), null);
            }
            $defaultRole = ($preferred !== null && in_array($preferred, $roles, true))
                ? $preferred
                : ($roles[0] ?? null);

            $subRolesByRole = [];
            foreach ($roles as $r) {
                $subRolesByRole[$r] = $this->findSubRolesForRole($primeId, $schoolId, $r);
            }
            $defaultSubRole = $defaultRole !== null
                ? ($subRolesByRole[$defaultRole][0] ?? $this->defaultSubRoleForRole($defaultRole))
                : null;

            $memberships[] = [
                'school_id' => $schoolId,
                'prime_id' => $primeId,
                'school_name' => (string) $row['school_name'],
                'roles' => $roles,
                'sub_roles' => $subRolesByRole,
                'default_role' => $defaultRole,
                'default_sub_role' => $defaultSubRole,
                'department_scope' => self::resolveDepartmentScope($defaultRole, $defaultSubRole),
            ];
        }

        return $memberships;
    }

    /**
     * @return list<array<string, mixed>>
     */
    public function getLinkedChildren(int $primeId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT
                pg.guardian_id,
                pg.user_sub_account_type,
                ps.student_id,
                ps.school_id,
                ps.school_class_id,
                ps.school_div_id,
                ps.roll_number,
                COALESCE(ps.is_junior, 0) AS is_junior,
                TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS full_name,
                sc.class_name,
                sd.div_name
             FROM prime_guardians pg
             INNER JOIN prime_students ps ON ps.student_id = pg.student_id
             LEFT JOIN school_class sc ON sc.school_class_id = ps.school_class_id
             LEFT JOIN school_div sd ON sd.school_div_id = ps.school_div_id
             WHERE pg.prime_id = :prime_id
               AND pg.school_id = :school_id
               AND (pg.is_deleted = 0 OR pg.is_deleted IS NULL)
               AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)
             ORDER BY ps.roll_number ASC, ps.student_id ASC'
        );
        $stmt->execute([
            ':prime_id' => $primeId,
            ':school_id' => $schoolId,
        ]);

        $children = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $studentId = (int) $row['student_id'];
            [$g1Phone, $g2Phone] = $this->fetchGuardianPhonesForStudent($studentId, $schoolId);
            $children[] = [
                'student_id' => $studentId,
                'guardian_id' => (int) $row['guardian_id'],
                'guardian_sub_role' => $this->normalizeGuardianSubRole((string) ($row['user_sub_account_type'] ?? '')),
                'school_id' => (int) $row['school_id'],
                'school_class_id' => (int) $row['school_class_id'],
                'school_div_id' => (int) $row['school_div_id'],
                'class_name' => is_string($row['class_name'] ?? null) ? $row['class_name'] : null,
                'div_name' => is_string($row['div_name'] ?? null) ? $row['div_name'] : null,
                'roll_number' => $row['roll_number'] !== null ? (int) $row['roll_number'] : null,
                'is_junior' => (int) $row['is_junior'] === 1,
                'full_name' => trim((string) ($row['full_name'] ?? '')) !== ''
                    ? trim((string) $row['full_name'])
                    : ('Student #' . $studentId),
                'guardian_one_phone' => $g1Phone,
                'guardian_two_phone' => $g2Phone,
            ];
        }

        return $children;
    }

    /**
     * Returns the student's own ChildSummary enriched with up to 2 verified guardian phone numbers (for `junior_kids`).
     *
     * @return list<array<string, mixed>>
     */
    public function getStudentSelfWithGuardians(int $primeId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT
                ps.student_id,
                ps.school_id,
                ps.school_class_id,
                ps.school_div_id,
                ps.roll_number,
                COALESCE(ps.is_junior, 0) AS is_junior,
                TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS full_name,
                sc.class_name,
                sd.div_name
             FROM prime_students ps
             LEFT JOIN school_class sc ON sc.school_class_id = ps.school_class_id
             LEFT JOIN school_div sd ON sd.school_div_id = ps.school_div_id
             WHERE ps.prime_id = :prime_id
               AND ps.school_id = :school_id
               AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)
             ORDER BY ps.student_id ASC
             LIMIT 1'
        );
        $stmt->execute([
            ':prime_id' => $primeId,
            ':school_id' => $schoolId,
        ]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            return [];
        }

        $studentId = (int) $row['student_id'];
        [$g1Phone, $g2Phone] = $this->fetchGuardianPhonesForStudent($studentId, $schoolId);

        return [[
            'student_id' => $studentId,
            'guardian_id' => 0,
            'school_id' => (int) $row['school_id'],
            'school_class_id' => (int) $row['school_class_id'],
            'school_div_id' => (int) $row['school_div_id'],
            'class_name' => is_string($row['class_name'] ?? null) ? $row['class_name'] : null,
            'div_name' => is_string($row['div_name'] ?? null) ? $row['div_name'] : null,
            'roll_number' => $row['roll_number'] !== null ? (int) $row['roll_number'] : null,
            'is_junior' => (int) $row['is_junior'] === 1,
            'full_name' => trim((string) ($row['full_name'] ?? '')) !== ''
                ? trim((string) $row['full_name'])
                : ('Student #' . $studentId),
            'guardian_one_phone' => $g1Phone,
            'guardian_two_phone' => $g2Phone,
        ]];
    }

    /**
     * @return array{0: ?string, 1: ?string}
     */
    private function fetchGuardianPhonesForStudent(int $studentId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT pg.guardian_phone_number, u.phone AS user_phone
             FROM prime_guardians pg
             LEFT JOIN prime_users pu ON pu.user_prime_id = pg.prime_id
             LEFT JOIN users u ON u.user_id = pu.user_id
             WHERE pg.student_id = :student_id
               AND pg.school_id = :school_id
               AND (pg.is_deleted = 0 OR pg.is_deleted IS NULL)
             ORDER BY pg.guardian_id ASC
             LIMIT 2'
        );
        $stmt->execute([
            ':student_id' => $studentId,
            ':school_id' => $schoolId,
        ]);

        $phones = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $gRow) {
            $raw = is_string($gRow['guardian_phone_number'] ?? null) ? trim($gRow['guardian_phone_number']) : '';
            if ($raw === '' && is_string($gRow['user_phone'] ?? null)) {
                $raw = trim($gRow['user_phone']);
            }
            $phones[] = $raw !== '' ? $raw : null;
        }

        return [$phones[0] ?? null, $phones[1] ?? null];
    }

    /**
     * @return array<string, mixed>
     */
    public function switchContext(
        AuthenticatedSession $session,
        ?int $schoolId,
        ?string $role,
        ?int $studentId,
        ?string $subRole = null
    ): array {
        [$requestedRole, $requestedSubRole] = $role !== null
            ? $this->normalizeRoleAndSubRole($role, $subRole)
            : [null, $subRole !== null ? strtolower(trim($subRole)) : null];

        if ($role !== null && $requestedRole === null) {
            throw new ValidationException(['role' => 'Invalid role']);
        }

        // Guest context switch (optional school_id for public microsite browsing, no school membership required)
        if ($requestedRole === 'guest') {
            if ($schoolId !== null) {
                $this->assertActiveSchoolExists($schoolId);
            }
            $updGuest = $this->pdo->prepare(
                'UPDATE aya_sessions
                 SET active_school_id = :school_id,
                     active_prime_id = NULL,
                     active_role = "guest",
                     active_sub_role = "guest",
                     active_student_id = NULL,
                     last_seen_at = NOW(6)
                 WHERE session_id = :session_id'
            );
            $updGuest->bindValue(':school_id', $schoolId, $schoolId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $updGuest->bindValue(':session_id', $session->sessionId, PDO::PARAM_INT);
            $updGuest->execute();

            return [
                'active_context' => [
                    'school_id' => $schoolId,
                    'prime_id' => null,
                    'role' => 'guest',
                    'sub_role' => 'guest',
                    'department_scope' => null,
                    'student_id' => null,
                ],
                'linked_children' => [],
            ];
        }

        $targetSchoolId = $schoolId ?? $session->activeSchoolId;
        if ($targetSchoolId === null || $targetSchoolId <= 0) {
            throw new ValidationException(['school_id' => 'school_id is required when no school is active']);
        }

        $targetPrimeId = $this->assertSchoolMember($session->userId, $targetSchoolId);
        $rolesInSchool = $this->findRolesForPrime($targetPrimeId, $targetSchoolId);
        $globalMainPrimeId = $this->findGlobalMainAdminPrimeId($session->userId);
        if ($globalMainPrimeId !== null && !in_array('main_admin', $rolesInSchool, true)) {
            $rolesInSchool[] = 'main_admin';
        }

        if ($requestedRole !== null) {
            if ($requestedRole === 'main_admin' && $globalMainPrimeId !== null) {
                $targetRole = 'main_admin';
            } else {
                $this->assertRoleInSchool($targetPrimeId, $targetSchoolId, $requestedRole);
                $targetRole = $requestedRole;
            }
        } else {
            if ($session->activeRole !== null && in_array($session->activeRole, $rolesInSchool, true)) {
                $targetRole = $session->activeRole;
            } elseif ($rolesInSchool !== []) {
                $targetRole = $rolesInSchool[0];
            } else {
                throw new ForbiddenException('forbidden_role', 'User holds no active role in this school');
            }
        }

        $availableSubRoles = $targetRole === 'main_admin'
            ? ['main_admin']
            : $this->findSubRolesForRole($targetPrimeId, $targetSchoolId, $targetRole);

        if ($requestedSubRole !== null && $requestedSubRole !== '') {
            if (!in_array($requestedSubRole, $availableSubRoles, true)) {
                throw new ForbiddenException('forbidden_role', 'User does not hold the requested sub_role in this school');
            }
            $targetSubRole = $requestedSubRole;
        } else {
            $targetSubRole = $availableSubRoles[0] ?? $this->defaultSubRoleForRole($targetRole);
        }

        $linkedChildren = match ($targetRole) {
            'guardian' => $this->getLinkedChildren($targetPrimeId, $targetSchoolId),
            'junior_kids' => $this->getStudentSelfWithGuardians($targetPrimeId, $targetSchoolId),
            default => [],
        };

        $targetStudentId = null;
        if ($studentId !== null) {
            if ($targetRole === 'guardian') {
                $this->assertGuardianChildLink($targetPrimeId, $targetSchoolId, $studentId);
                $targetStudentId = $studentId;
            } elseif (in_array($targetRole, ['student', 'junior_kids'], true)) {
                $ownStudentId = $this->findOwnStudentId($targetPrimeId, $targetSchoolId);
                if ($ownStudentId !== $studentId) {
                    throw new ForbiddenException('forbidden_child_link', 'Student cannot switch to another student');
                }
                $targetStudentId = $ownStudentId;
            } else {
                $this->assertStudentInSchool($studentId, $targetSchoolId);
                $targetStudentId = $studentId;
            }
        } elseif ($targetRole === 'guardian') {
            if ($schoolId === null && $session->activeStudentId !== null) {
                foreach ($linkedChildren as $child) {
                    if ((int) $child['student_id'] === $session->activeStudentId) {
                        $targetStudentId = $session->activeStudentId;
                        break;
                    }
                }
            }
            if ($targetStudentId === null && $linkedChildren !== []) {
                $targetStudentId = (int) $linkedChildren[0]['student_id'];
            }
        } elseif (in_array($targetRole, ['student', 'junior_kids'], true)) {
            $targetStudentId = $this->findOwnStudentId($targetPrimeId, $targetSchoolId);
        }

        // If guardian switched active child and didn't request a specific sub_role, match child's guardian sub-role
        if ($targetRole === 'guardian' && ($requestedSubRole === null || $requestedSubRole === '') && $targetStudentId !== null) {
            foreach ($linkedChildren as $child) {
                if ((int) $child['student_id'] === $targetStudentId && is_string($child['guardian_sub_role'] ?? null)) {
                    $targetSubRole = $child['guardian_sub_role'];
                    break;
                }
            }
        }

        $upd = $this->pdo->prepare(
            'UPDATE aya_sessions
             SET active_school_id = :school_id,
                 active_prime_id = :prime_id,
                 active_role = :role,
                 active_sub_role = :sub_role,
                 active_student_id = :student_id,
                 last_seen_at = NOW(6)
             WHERE session_id = :session_id'
        );
        $upd->bindValue(':school_id', $targetSchoolId, PDO::PARAM_INT);
        $upd->bindValue(':prime_id', $targetPrimeId, PDO::PARAM_INT);
        $upd->bindValue(':role', $targetRole, PDO::PARAM_STR);
        $upd->bindValue(':sub_role', $targetSubRole, PDO::PARAM_STR);
        $upd->bindValue(':student_id', $targetStudentId, $targetStudentId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $upd->bindValue(':session_id', $session->sessionId, PDO::PARAM_INT);
        $upd->execute();

        $deptScope = self::resolveDepartmentScope($targetRole, $targetSubRole);

        return [
            'active_context' => [
                'school_id' => $targetSchoolId,
                'prime_id' => $targetPrimeId,
                'role' => $targetRole,
                'sub_role' => $targetSubRole,
                'department_scope' => $deptScope,
                'student_id' => $targetStudentId,
            ],
            'linked_children' => $linkedChildren,
        ];
    }

    public function assertSchoolMember(int $userId, int $schoolId): int
    {
        $stmt = $this->pdo->prepare(
            'SELECT pu.user_prime_id
             FROM prime_users pu
             INNER JOIN prime_schools ps ON ps.school_id = pu.school_id
             WHERE pu.user_id = :user_id
               AND pu.school_id = :school_id
               AND (pu.is_deleted = 0 OR pu.is_deleted IS NULL)
               AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)
               AND ps.school_active = 1
             LIMIT 1'
        );
        $stmt->execute([
            ':user_id' => $userId,
            ':school_id' => $schoolId,
        ]);
        $primeId = $stmt->fetchColumn();
        if ($primeId !== false) {
            return (int) $primeId;
        }

        // Global main_admin can operate across any active school
        $globalMainPrimeId = $this->findGlobalMainAdminPrimeId($userId);
        if ($globalMainPrimeId !== null && $this->schoolExistsAndActive($schoolId)) {
            return $globalMainPrimeId;
        }

        throw new ForbiddenException('forbidden_school_access', 'User is not an active member of this school');
    }

    public function assertRoleInSchool(int $primeId, int $schoolId, string $role): int
    {
        $id = $this->findRoleEntityId($primeId, $schoolId, $role);
        if ($id === null) {
            throw new ForbiddenException('forbidden_role', 'User does not hold the requested role in this school');
        }
        return $id;
    }

    public function findRoleEntityId(int $primeId, int $schoolId, string $role): ?int
    {
        if ($role === 'main_admin') {
            $stmt = $this->pdo->prepare(
                'SELECT main_id FROM prime_main
                 WHERE user_prime_id = :prime_id
                   AND LOWER(COALESCE(user_sub_account_type, "")) IN ("main_admin", "main")
                   AND (is_deleted = 0 OR is_deleted IS NULL)
                 LIMIT 1'
            );
            $stmt->execute([':prime_id' => $primeId]);
            $val = $stmt->fetchColumn();
            return $val !== false ? (int) $val : null;
        }

        $sql = match ($role) {
            'junior_kids' => 'SELECT student_id FROM prime_students WHERE prime_id = :prime_id AND school_id = :school_id AND (COALESCE(is_junior, 0) = 1 OR LOWER(REPLACE(REPLACE(REPLACE(COALESCE(user_sub_account_type, ""), "_", ""), " ", ""), "-", "")) IN ("juniorkids", "malestudentjr", "femalestudentjr")) AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1',
            'student' => 'SELECT student_id FROM prime_students WHERE prime_id = :prime_id AND school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1',
            'guardian' => 'SELECT guardian_id FROM prime_guardians WHERE prime_id = :prime_id AND school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1',
            'teacher' => 'SELECT teacher_id FROM prime_teachers WHERE prime_id = :prime_id AND school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1',
            'staff' => 'SELECT staff_id FROM prime_staff WHERE prime_id = :prime_id AND school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1',
            'principal' => 'SELECT principal_id FROM prime_principals WHERE prime_id = :prime_id AND school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1',
            'school_admin' => 'SELECT school_admin_id FROM prime_school_admin WHERE prime_id = :prime_id AND school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1',
            'trustee' => 'SELECT trustee_id FROM prime_trustee WHERE user_prime_id = :prime_id AND school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1',
            'ex_student' => 'SELECT ex_student_id FROM prime_ex_students WHERE user_prime_id = :prime_id AND school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1',
            default => null,
        };

        if ($sql === null) {
            return null;
        }

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute([
            ':prime_id' => $primeId,
            ':school_id' => $schoolId,
        ]);
        $val = $stmt->fetchColumn();
        return $val !== false ? (int) $val : null;
    }

    /**
     * @return list<string>
     */
    public function findSubRolesForRole(int $primeId, int $schoolId, string $role): array
    {
        if ($role === 'junior_kids') {
            return ['junior_kids'];
        }
        if ($role === 'student') {
            $stmt = $this->pdo->prepare(
                'SELECT COALESCE(is_junior, 0) AS is_junior, COALESCE(user_sub_account_type, "") AS sub
                 FROM prime_students
                 WHERE prime_id = :pid AND school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)
                 LIMIT 1'
            );
            $stmt->execute([':pid' => $primeId, ':sid' => $schoolId]);
            $row = $stmt->fetch(PDO::FETCH_ASSOC);
            $subCompact = is_array($row)
                ? (preg_replace('/[\s_-]+/', '', strtolower(trim((string) $row['sub']))) ?? '')
                : '';
            if (is_array($row) && ((int) $row['is_junior'] === 1 || in_array($subCompact, ['juniorkids', 'malestudentjr', 'femalestudentjr'], true))) {
                return ['junior_kids', 'student'];
            }
            return ['student'];
        }
        if ($role === 'teacher') {
            $stmt = $this->pdo->prepare(
                'SELECT COALESCE(is_class_teacher, 0) AS is_ct, COALESCE(user_sub_account_type, "") AS sub
                 FROM prime_teachers
                 WHERE prime_id = :pid AND school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)'
            );
            $stmt->execute([':pid' => $primeId, ':sid' => $schoolId]);
            $subs = [];
            foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
                [, $normSub] = $this->normalizeRoleAndSubRole((string) $r['sub'], null);
                if (in_array($normSub, ['teacher_type_a', 'teacher_type_b'], true)) {
                    $subs[] = $normSub;
                } else {
                    $subs[] = ((int) $r['is_ct'] === 1) ? 'teacher_type_a' : 'teacher_type_b';
                }
            }
            return $subs !== [] ? array_values(array_unique($subs)) : ['teacher_type_b'];
        }
        if ($role === 'guardian') {
            $stmt = $this->pdo->prepare(
                'SELECT COALESCE(user_sub_account_type, "") AS sub
                 FROM prime_guardians
                 WHERE prime_id = :pid AND school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)'
            );
            $stmt->execute([':pid' => $primeId, ':sid' => $schoolId]);
            $subs = [];
            foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $subs[] = $this->normalizeGuardianSubRole((string) $r['sub']);
            }
            return $subs !== [] ? array_values(array_unique($subs)) : ['guardian_type_a'];
        }
        if ($role === 'staff') {
            $stmt = $this->pdo->prepare(
                'SELECT COALESCE(user_sub_account_type, "") AS sub
                 FROM prime_staff
                 WHERE prime_id = :pid AND school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)'
            );
            $stmt->execute([':pid' => $primeId, ':sid' => $schoolId]);
            $subs = [];
            foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
                [, $normSub] = $this->normalizeRoleAndSubRole((string) $r['sub'], null);
                if (in_array($normSub, ['staff_type_a', 'staff_type_b', 'staff_type_c', 'staff_type_d'], true)) {
                    $subs[] = $normSub;
                }
            }
            return array_values(array_unique($subs));
        }

        return [$this->defaultSubRoleForRole($role)];
    }

    public function assertGuardianChildLink(int $primeId, int $schoolId, int $studentId): void
    {
        $stmt = $this->pdo->prepare(
            'SELECT pg.guardian_id
             FROM prime_guardians pg
             INNER JOIN prime_students ps ON ps.student_id = pg.student_id
             WHERE pg.prime_id = :prime_id
               AND pg.school_id = :school_id
               AND pg.student_id = :student_id
               AND (pg.is_deleted = 0 OR pg.is_deleted IS NULL)
               AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([
            ':prime_id' => $primeId,
            ':school_id' => $schoolId,
            ':student_id' => $studentId,
        ]);
        if ($stmt->fetchColumn() === false) {
            throw new ForbiddenException('forbidden_child_link', 'Guardian is not linked to the requested student in this school');
        }
    }

    /**
     * @return array{school_div_id: int, school_id: int, school_class_id: int, div_name: string}
     */
    public function assertDivisionInSchool(int $schoolDivId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT school_div_id, school_id, school_class_id, COALESCE(div_name, "") AS div_name
             FROM school_div
             WHERE school_div_id = :div_id AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':div_id' => $schoolDivId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($row)) {
            throw new NotFoundException('Division not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Division belongs to another school');
        }

        return [
            'school_div_id' => (int) $row['school_div_id'],
            'school_id' => (int) $row['school_id'],
            'school_class_id' => (int) $row['school_class_id'],
            'div_name' => (string) $row['div_name'],
        ];
    }

    /**
     * @return array{student_id: int, school_id: int, school_class_id: int, school_div_id: int, full_name: string, roll_number: int|null}
     */
    public function assertStudentInSchool(int $studentId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT
                student_id,
                school_id,
                school_class_id,
                school_div_id,
                roll_number,
                TRIM(CONCAT_WS(" ", student_first_name, NULLIF(student_middle_name, ""), student_last_name)) AS full_name
             FROM prime_students
             WHERE student_id = :student_id AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':student_id' => $studentId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($row)) {
            throw new NotFoundException('Student not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Student belongs to another school');
        }

        return [
            'student_id' => (int) $row['student_id'],
            'school_id' => (int) $row['school_id'],
            'school_class_id' => (int) $row['school_class_id'],
            'school_div_id' => (int) $row['school_div_id'],
            'roll_number' => $row['roll_number'] !== null ? (int) $row['roll_number'] : null,
            'full_name' => trim((string) ($row['full_name'] ?? '')) !== ''
                ? trim((string) $row['full_name'])
                : ('Student #' . (int) $row['student_id']),
        ];
    }

    public function findOwnStudentId(int $primeId, int $schoolId): ?int
    {
        return $this->findRoleEntityId($primeId, $schoolId, 'student');
    }

    /**
     * @param array<string, mixed> $user
     * @return array<string, mixed>
     */
    private function issueSessionForUserRow(array $user): array
    {
        $userId = (int) $user['user_id'];
        if ((int) ($user['user_blocked'] ?? 0) !== 0) {
            $msg = is_string($user['user_blocked_message'] ?? null) && trim($user['user_blocked_message']) !== ''
                ? trim($user['user_blocked_message'])
                : 'User account is blocked';
            $schoolContact = $this->resolveSchoolContact($userId, null);
            $details = $schoolContact !== null ? ['school_contact' => $schoolContact] : [];
            throw new ForbiddenException('user_blocked', $msg, $details);
        }
        $memberships = $this->getMemberships($userId);

        // Enforce 4-stage registration / OTP / Pending Approval gates when user has 0 school memberships
        if ($memberships === []) {
            $userIs = strtolower(trim((string) ($user['user_is'] ?? '')));
            if ((int) ($user['otp_verified'] ?? 1) === 0) {
                throw new ForbiddenException('registration_otp_pending', 'Account OTP verification is pending');
            }
            $regStmt = $this->pdo->prepare(
                'SELECT registration_id, stage, school_id, requested_role
                 FROM aya_registration_requests
                 WHERE user_id = :uid
                 ORDER BY registration_id DESC LIMIT 1'
            );
            $regStmt->execute([':uid' => $userId]);
            $regRow = $regStmt->fetch(PDO::FETCH_ASSOC);
            if (is_array($regRow) && (string) $regRow['stage'] !== 'approved') {
                $stage = (string) $regRow['stage'];
                if ($stage === 'rejected') {
                    throw new ForbiddenException('registration_rejected', 'School registration request was declined');
                }
                throw new ForbiddenException(
                    'registration_pending_approval',
                    'Your school membership request is awaiting school administrator approval',
                    [
                        'registration_id' => (int) $regRow['registration_id'],
                        'stage' => $stage,
                        'school_id' => $regRow['school_id'] !== null ? (int) $regRow['school_id'] : null,
                        'requested_role' => $regRow['requested_role'],
                    ]
                );
            }
            $isGuestUser = ($userIs === 'guest');
        } else {
            $isGuestUser = false;
        }

        $activeSchoolId = null;
        $activePrimeId = null;
        $activeRole = null;
        $activeSubRole = null;
        $activeStudentId = null;
        $linkedChildren = [];

        if (count($memberships) === 1) {
            $only = $memberships[0];
            $activeSchoolId = (int) $only['school_id'];
            $activePrimeId = (int) $only['prime_id'];
            $activeRole = is_string($only['default_role']) ? $only['default_role'] : null;
            $activeSubRole = is_string($only['default_sub_role'] ?? null) ? $only['default_sub_role'] : null;

            if ($activeRole === 'guardian') {
                $linkedChildren = $this->getLinkedChildren($activePrimeId, $activeSchoolId);
                if ($linkedChildren !== []) {
                    $activeStudentId = (int) $linkedChildren[0]['student_id'];
                }
            } elseif ($activeRole === 'junior_kids') {
                $linkedChildren = $this->getStudentSelfWithGuardians($activePrimeId, $activeSchoolId);
                $activeStudentId = $this->findOwnStudentId($activePrimeId, $activeSchoolId);
            } elseif ($activeRole === 'student') {
                $activeStudentId = $this->findOwnStudentId($activePrimeId, $activeSchoolId);
            }
        } elseif ($isGuestUser) {
            $activeRole = 'guest';
            $activeSubRole = 'guest';
        }

        $rawToken = bin2hex(random_bytes(32));
        $tokenHash = hash('sha256', $rawToken);
        $ttl = $this->config->sessionTtlSeconds;

        $insert = $this->pdo->prepare(
            'INSERT INTO aya_sessions
                (user_id, token_hash, active_school_id, active_prime_id, active_role, active_sub_role, active_student_id, expires_at, revoked_at, created_at, last_seen_at)
             VALUES
                (:user_id, :token_hash, :school_id, :prime_id, :role, :sub_role, :student_id, DATE_ADD(NOW(6), INTERVAL :ttl SECOND), NULL, NOW(6), NOW(6))'
        );
        $insert->bindValue(':user_id', $userId, PDO::PARAM_INT);
        $insert->bindValue(':token_hash', $tokenHash, PDO::PARAM_STR);
        $insert->bindValue(':school_id', $activeSchoolId, $activeSchoolId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $insert->bindValue(':prime_id', $activePrimeId, $activePrimeId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $insert->bindValue(':role', $activeRole, $activeRole === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $insert->bindValue(':sub_role', $activeSubRole, $activeSubRole === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $insert->bindValue(':student_id', $activeStudentId, $activeStudentId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $insert->bindValue(':ttl', $ttl, PDO::PARAM_INT);
        $insert->execute();

        $sessionId = (int) $this->pdo->lastInsertId();
        $expStmt = $this->pdo->prepare('SELECT expires_at FROM aya_sessions WHERE session_id = :id LIMIT 1');
        $expStmt->execute([':id' => $sessionId]);
        $expRaw = $expStmt->fetchColumn();
        $expiresIso = $this->formatIsoUtc(is_string($expRaw) ? $expRaw : null);

        $deptScope = self::resolveDepartmentScope($activeRole, $activeSubRole);

        return [
            'access_token' => $rawToken,
            'token_type' => 'Bearer',
            'expires_at' => $expiresIso,
            'user' => [
                'user_id' => $userId,
                'email' => is_string($user['email'] ?? null) ? $user['email'] : null,
                'phone' => is_string($user['phone'] ?? null) ? $user['phone'] : null,
                'name' => is_string($user['name'] ?? null) ? $user['name'] : null,
                'user_blocked' => false,
            ],
            'active_context' => [
                'school_id' => $activeSchoolId,
                'prime_id' => $activePrimeId,
                'role' => $activeRole,
                'sub_role' => $activeSubRole,
                'department_scope' => $deptScope,
                'student_id' => $activeStudentId,
            ],
            'memberships' => $memberships,
            'linked_children' => $linkedChildren,
        ];
    }

    private function verifyGoogleIdToken(string $idToken): string
    {
        if (in_array($this->config->env, ['test', 'development'], true) && str_starts_with($idToken, 'aya_test_oidc:')) {
            $rest = substr($idToken, strlen('aya_test_oidc:'));
            // Optional `aya_test_oidc:<aud>:<email>` format for client-id validation tests
            if (str_contains($rest, ':')) {
                [$aud, $email] = explode(':', $rest, 2);
                if ($this->config->googleOidcClientId !== '' && $aud !== $this->config->googleOidcClientId) {
                    throw new UnauthorizedException('invalid_oidc_token', 'OIDC client audience mismatch');
                }
            } else {
                $email = $rest;
            }
            $email = strtolower(trim($email));
            if (filter_var($email, FILTER_VALIDATE_EMAIL) === false) {
                throw new UnauthorizedException('invalid_oidc_token', 'Invalid synthetic OIDC email claim');
            }
            return $email;
        }

        if ($this->config->googleOidcClientId === '') {
            throw new UnauthorizedException('invalid_oidc_token', 'Invalid Google OIDC ID token');
        }

        $ch = curl_init('https://oauth2.googleapis.com/tokeninfo?id_token=' . rawurlencode($idToken));
        if ($ch === false) {
            throw new RuntimeException('Failed to initialize OIDC token verifier');
        }
        try {
            curl_setopt_array($ch, [
                CURLOPT_RETURNTRANSFER => true,
                CURLOPT_CONNECTTIMEOUT => 5,
                CURLOPT_TIMEOUT => 10,
            ]);
            $raw = curl_exec($ch);
            $status = (int) curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
        } finally {
            curl_close($ch);
        }

        if (!is_string($raw) || $status !== 200) {
            throw new UnauthorizedException('invalid_oidc_token', 'Google OIDC token verification failed');
        }

        $claims = json_decode($raw, true);
        if (!is_array($claims)) {
            throw new UnauthorizedException('invalid_oidc_token', 'Malformed Google OIDC claims');
        }

        $aud = is_string($claims['aud'] ?? null) ? $claims['aud'] : '';
        $iss = is_string($claims['iss'] ?? null) ? $claims['iss'] : '';
        $emailVerified = ($claims['email_verified'] ?? false) === true || ($claims['email_verified'] ?? '') === 'true';
        $exp = isset($claims['exp']) && is_numeric($claims['exp']) ? (int) $claims['exp'] : 0;
        $email = is_string($claims['email'] ?? null) ? strtolower(trim($claims['email'])) : '';

        if (
            $aud !== $this->config->googleOidcClientId
            || !in_array($iss, ['https://accounts.google.com', 'accounts.google.com'], true)
            || !$emailVerified
            || $exp <= time()
            || filter_var($email, FILTER_VALIDATE_EMAIL) === false
        ) {
            throw new UnauthorizedException('invalid_oidc_token', 'Google OIDC token claims failed verification');
        }

        return $email;
    }

    private function signOnboardingToken(int $registrationId, int $userId, string $secret): string
    {
        $exp = time() + 3600;
        $payload = "{$registrationId}:{$userId}:{$exp}";
        $sig = hash_hmac('sha256', $payload, $secret);
        return base64_encode("{$payload}:{$sig}");
    }

    private function verifyOnboardingToken(string $token, int $registrationId, int $userId, string $secret): void
    {
        $decoded = base64_decode($token, true);
        if (!is_string($decoded)) {
            throw new UnauthorizedException('invalid_onboarding_token', 'Invalid onboarding token');
        }
        $parts = explode(':', $decoded);
        if (count($parts) !== 4) {
            throw new UnauthorizedException('invalid_onboarding_token', 'Malformed onboarding token');
        }
        [$rIdStr, $uIdStr, $expStr, $sig] = $parts;
        if (!ctype_digit($rIdStr) || !ctype_digit($uIdStr) || !ctype_digit($expStr)) {
            throw new UnauthorizedException('invalid_onboarding_token', 'Malformed onboarding token claims');
        }
        $expected = hash_hmac('sha256', "{$rIdStr}:{$uIdStr}:{$expStr}", $secret);
        if (!hash_equals($expected, $sig)) {
            throw new UnauthorizedException('invalid_onboarding_token', 'Invalid onboarding token signature');
        }
        if ((int) $rIdStr !== $registrationId || (int) $uIdStr !== $userId) {
            throw new ForbiddenException('forbidden_role', 'Onboarding token does not match registration request');
        }
        if ((int) $expStr < time()) {
            throw new UnauthorizedException('onboarding_token_expired', 'Onboarding token has expired');
        }
    }

    private function requireApprovalQueueRole(AuthenticatedSession $session): void
    {
        $role = $session->requireRole();
        if (in_array($role, ['school_admin', 'principal', 'main_admin'], true)) {
            return;
        }
        if ($role === 'staff' && $session->activeSubRole === 'staff_type_a') {
            return;
        }
        throw new ForbiddenException('forbidden_role', 'Approval queue requires school_admin, principal, main_admin, or staff_type_a');
    }

    private function ensureEmployeeRow(int $primeId, int $schoolId, string $subRole, string $sex, string $dob): int
    {
        $chk = $this->pdo->prepare(
            'SELECT employee_id FROM employees WHERE user_prime_id = :pid AND school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
        );
        $chk->execute([':pid' => $primeId, ':sid' => $schoolId]);
        $found = $chk->fetchColumn();
        if ($found !== false) {
            return (int) $found;
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO employees
                (employee_reg_id, user_prime_id, school_id, user_sub_account_type, shift_start_time, shift_end_time,
                 number_of_working_hours, enable_auto_attendance, has_hourly_attendance, has_performance_reviews,
                 is_deleted, date_of_birth, employee_sex, date_created, date_modified)
             VALUES
                (:reg, :pid, :sid, :sub, "08:30:00", "16:30:00", 8, 0, 1, 1, 0, :dob, :sex, NOW(6), NOW(6))'
        );
        $ins->execute([
            ':reg' => "EMP-S{$schoolId}-P{$primeId}",
            ':pid' => $primeId,
            ':sid' => $schoolId,
            ':sub' => $subRole,
            ':dob' => $dob,
            ':sex' => $sex,
        ]);
        return (int) $this->pdo->lastInsertId();
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchRegistrationSummary(int $registrationId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT r.registration_id, r.user_id, r.stage, r.school_id, r.requested_role, r.requested_sub_role,
                    r.metadata_json, r.reviewer_prime_id, r.reviewer_notes, r.approved_prime_id,
                    r.decided_at, r.created_at, r.updated_at,
                    u.name AS user_name, u.email AS user_email, u.phone AS user_phone, u.otp_verified
             FROM aya_registration_requests r
             INNER JOIN users u ON u.user_id = r.user_id
             WHERE r.registration_id = :id LIMIT 1'
        );
        $stmt->execute([':id' => $registrationId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new RuntimeException('Failed to fetch registration summary');
        }
        return $this->mapRegistrationRow($row);
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapRegistrationRow(array $row): array
    {
        $meta = null;
        if (is_string($row['metadata_json'] ?? null) && $row['metadata_json'] !== '') {
            $decoded = json_decode($row['metadata_json'], true);
            if (is_array($decoded)) {
                $meta = $decoded;
            }
        }
        $stage = (string) $row['stage'];
        $status = match ($stage) {
            'approved' => 'approved',
            'rejected' => 'rejected',
            'school_role_selected' => 'pending_approval',
            default => 'incomplete',
        };

        return [
            'registration_id' => (int) $row['registration_id'],
            'user_id' => (int) $row['user_id'],
            'user_name' => is_string($row['user_name'] ?? null) ? $row['user_name'] : null,
            'user_email' => is_string($row['user_email'] ?? null) ? $row['user_email'] : null,
            'user_phone' => is_string($row['user_phone'] ?? null) ? $row['user_phone'] : null,
            'otp_verified' => (int) ($row['otp_verified'] ?? 0) === 1,
            'stage' => $stage,
            'status' => $status,
            'school_id' => $row['school_id'] !== null ? (int) $row['school_id'] : null,
            'requested_role' => is_string($row['requested_role'] ?? null) ? $row['requested_role'] : null,
            'requested_sub_role' => is_string($row['requested_sub_role'] ?? null) ? $row['requested_sub_role'] : null,
            'metadata' => $meta,
            'reviewer_prime_id' => $row['reviewer_prime_id'] !== null ? (int) $row['reviewer_prime_id'] : null,
            'reviewer_notes' => is_string($row['reviewer_notes'] ?? null) ? $row['reviewer_notes'] : null,
            'approved_prime_id' => $row['approved_prime_id'] !== null ? (int) $row['approved_prime_id'] : null,
            'decided_at' => is_string($row['decided_at'] ?? null) ? $this->formatIsoUtc($row['decided_at']) : null,
            'created_at' => $this->formatIsoUtc(is_string($row['created_at'] ?? null) ? $row['created_at'] : null),
            'updated_at' => $this->formatIsoUtc(is_string($row['updated_at'] ?? null) ? $row['updated_at'] : null),
        ];
    }

    private function findGlobalMainAdminPrimeId(int $userId): ?int
    {
        $stmt = $this->pdo->prepare(
            'SELECT pm.user_prime_id
             FROM prime_main pm
             INNER JOIN prime_users pu ON pu.user_prime_id = pm.user_prime_id
             WHERE pu.user_id = :uid
               AND LOWER(COALESCE(pm.user_sub_account_type, "")) IN ("main_admin", "main")
               AND (pm.is_deleted = 0 OR pm.is_deleted IS NULL)
               AND (pu.is_deleted = 0 OR pu.is_deleted IS NULL)
             ORDER BY pm.main_id ASC
             LIMIT 1'
        );
        $stmt->execute([':uid' => $userId]);
        $val = $stmt->fetchColumn();
        return $val !== false ? (int) $val : null;
    }

    private function schoolExistsAndActive(int $schoolId): bool
    {
        $stmt = $this->pdo->prepare(
            'SELECT school_id FROM prime_schools WHERE school_id = :id AND school_active = 1 AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
        );
        $stmt->execute([':id' => $schoolId]);
        return $stmt->fetchColumn() !== false;
    }

    private function assertActiveSchoolExists(int $schoolId): void
    {
        if (!$this->schoolExistsAndActive($schoolId)) {
            throw new NotFoundException('School not found');
        }
    }

    private function resolveSubRoleForActiveContext(?int $primeId, ?int $schoolId, ?string $role): ?string
    {
        if ($role === null || $role === '') {
            return null;
        }
        if ($role === 'guest') {
            return 'guest';
        }
        if ($role === 'main_admin') {
            return 'main_admin';
        }
        if ($primeId !== null && $schoolId !== null) {
            $subs = $this->findSubRolesForRole($primeId, $schoolId, $role);
            if ($subs !== []) {
                return $subs[0];
            }
        }
        return $this->defaultSubRoleForRole($role);
    }

    /**
     * @return list<string>
     */
    private function findRolesForPrime(int $primeId, int $schoolId): array
    {
        $roles = [];
        foreach (self::VALID_ROLES as $role) {
            if ($role === 'guest') {
                continue;
            }
            if ($this->findRoleEntityId($primeId, $schoolId, $role) !== null) {
                $roles[] = $role;
            }
        }
        return $roles;
    }

    /**
     * Fail-closed normalization across all 27 legacy `USER_SUB_ACCOUNT_TYPE` strings and snake_case wire values.
     *
     * @return array{0: ?string, 1: ?string}
     */
    public function normalizeRoleAndSubRole(string $rawRole, ?string $rawSubRole): array
    {
        $clean = preg_replace('/[\s_-]+/', '', strtolower(trim($rawRole))) ?? '';
        if ($clean === '') {
            return [null, null];
        }

        $explicitSub = null;
        if ($rawSubRole !== null && trim($rawSubRole) !== '') {
            $subCompact = preg_replace('/[\s_-]+/', '', strtolower(trim($rawSubRole))) ?? '';
            $explicitSub = match ($subCompact) {
                'malestudentjr', 'femalestudentjr', 'juniorkids', 'mainkids', 'kids' => 'junior_kids',
                'student', 'malestudent', 'femalestudent', 'malestudentsr', 'femalestudentsr', 'seniorstudent' => 'student',
                'guardiantypea' => 'guardian_type_a',
                'guardiantypeb' => 'guardian_type_b',
                'guardiantypec' => 'guardian_type_c',
                'teachertypea' => 'teacher_type_a',
                'teachertypeb' => 'teacher_type_b',
                'stafftypea' => 'staff_type_a',
                'stafftypeb' => 'staff_type_b',
                'stafftypec' => 'staff_type_c',
                'stafftyped' => 'staff_type_d',
                'exstudent', 'exstudentmale', 'exstudentfemale', 'alumni' => 'ex_student',
                'schooladmin' => 'school_admin',
                'main', 'mainadmin', 'superadmin' => 'main_admin',
                default => strtolower(trim($rawSubRole)),
            };
        }

        return match ($clean) {
            'malestudentjr', 'femalestudentjr', 'juniorkids', 'mainkids', 'kids' => ['junior_kids', $explicitSub ?? 'junior_kids'],
            'student', 'malestudent', 'femalestudent', 'malestudentsr', 'femalestudentsr', 'seniorstudent' => ['student', $explicitSub],
            'guardian', 'parent' => ['guardian', $explicitSub],
            'guardiantypea' => ['guardian', $explicitSub ?? 'guardian_type_a'],
            'guardiantypeb' => ['guardian', $explicitSub ?? 'guardian_type_b'],
            'guardiantypec' => ['guardian', $explicitSub ?? 'guardian_type_c'],
            'teacher' => ['teacher', $explicitSub],
            'teachertypea' => ['teacher', $explicitSub ?? 'teacher_type_a'],
            'teachertypeb' => ['teacher', $explicitSub ?? 'teacher_type_b'],
            'staff' => ['staff', $explicitSub],
            'stafftypea' => ['staff', $explicitSub ?? 'staff_type_a'],
            'stafftypeb' => ['staff', $explicitSub ?? 'staff_type_b'],
            'stafftypec' => ['staff', $explicitSub ?? 'staff_type_c'],
            'stafftyped' => ['staff', $explicitSub ?? 'staff_type_d'],
            'principal' => ['principal', $explicitSub ?? 'principal'],
            'schooladmin' => ['school_admin', $explicitSub ?? 'school_admin'],
            'trustee' => ['trustee', $explicitSub ?? 'trustee'],
            'exstudent', 'exstudentmale', 'exstudentfemale', 'alumni' => ['ex_student', $explicitSub ?? 'ex_student'],
            'guest' => ['guest', 'guest'],
            'mainadmin', 'main', 'superadmin' => ['main_admin', 'main_admin'],
            default => [null, null],
        };
    }

    private function defaultSubRoleForRole(string $role): string
    {
        return match ($role) {
            'junior_kids' => 'junior_kids',
            'student' => 'student',
            'guardian' => 'guardian_type_a',
            'teacher' => 'teacher_type_b',
            'staff' => '',
            'principal' => 'principal',
            'school_admin' => 'school_admin',
            'trustee' => 'trustee',
            'ex_student' => 'ex_student',
            'guest' => 'guest',
            'main_admin' => 'main_admin',
            default => $role,
        };
    }

    private function normalizeGuardianSubRole(string $raw): string
    {
        $clean = preg_replace('/[\s_-]+/', '', strtolower(trim($raw))) ?? '';
        return match ($clean) {
            'guardiantypea' => 'guardian_type_a',
            'guardiantypeb' => 'guardian_type_b',
            'guardiantypec' => 'guardian_type_c',
            default => 'guardian_type_a',
        };
    }

    private function toPositiveInt(mixed $val): ?int
    {
        if (is_int($val) && $val > 0) {
            return $val;
        }
        if (is_string($val) && ctype_digit(trim($val)) && (int) trim($val) > 0) {
            return (int) trim($val);
        }
        return null;
    }

    private function formatIsoUtc(?string $mysqlDatetime): string
    {
        $tz = new DateTimeZone('UTC');
        if ($mysqlDatetime !== null && $mysqlDatetime !== '') {
            $dt = DateTimeImmutable::createFromFormat('Y-m-d H:i:s.u', $mysqlDatetime, $tz)
                ?: DateTimeImmutable::createFromFormat('Y-m-d H:i:s', $mysqlDatetime, $tz);
            if ($dt instanceof DateTimeImmutable) {
                return $dt->format(DateTimeImmutable::ATOM);
            }
        }
        return (new DateTimeImmutable('now', $tz))->format(DateTimeImmutable::ATOM);
    }
}
