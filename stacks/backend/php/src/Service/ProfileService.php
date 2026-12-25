<?php

declare(strict_types=1);

namespace Aya\Service;

use Aya\Exception\ForbiddenException;
use Aya\Exception\NotFoundException;
use Aya\Exception\ValidationException;
use Aya\Security\AuthContextService;
use Aya\Security\AuthenticatedSession;
use Aya\Storage\StorageAdapterInterface;
use PDO;
use Psr\Http\Message\UploadedFileInterface;
use Throwable;

final class ProfileService
{
    private const MAX_MEDIA_BYTES = 5242880; // 5 MiB

    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService,
        private readonly StorageAdapterInterface $storage
    ) {
    }

    /**
     * @return array<string, mixed>
     */
    public function getSelfProfile(AuthenticatedSession $session): array
    {
        $uStmt = $this->pdo->prepare(
            'SELECT user_id, email, phone, name, user_google_profile_pic, user_is
             FROM users
             WHERE user_id = :uid
             LIMIT 1'
        );
        $uStmt->execute([':uid' => $session->userId]);
        $user = $uStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($user)) {
            throw new NotFoundException('User not found');
        }

        $primeRow = $this->findSelfPrimeRow($session);
        $resolvedSchoolId = $session->activeSchoolId ?? ($primeRow !== null ? (int) $primeRow['school_id'] : null);
        $schoolName = $resolvedSchoolId !== null && $resolvedSchoolId > 0
            ? $this->fetchSchoolName($resolvedSchoolId)
            : null;

        $fullName = is_string($user['name'] ?? null) ? trim($user['name']) : '';
        if ($fullName === '' && $primeRow !== null) {
            $fullName = trim(implode(' ', array_filter([
                trim((string) ($primeRow['first_name'] ?? '')),
                trim((string) ($primeRow['middle_name'] ?? '')),
                trim((string) ($primeRow['last_name'] ?? '')),
            ])));
        }

        $avatarUrl = $primeRow !== null && is_string($primeRow['user_home_square_image'] ?? null)
            ? trim($primeRow['user_home_square_image'])
            : '';
        if ($avatarUrl === '' && is_string($user['user_google_profile_pic'] ?? null)) {
            $avatarUrl = trim($user['user_google_profile_pic']);
        }
        $bannerUrl = $primeRow !== null && is_string($primeRow['user_home_rectangle_image'] ?? null)
            ? trim($primeRow['user_home_rectangle_image'])
            : '';
        $bio = $primeRow !== null && is_string($primeRow['user_status'] ?? null)
            ? trim($primeRow['user_status'])
            : '';

        return [
            'profile' => [
                'user_id' => $session->userId,
                'prime_id' => $primeRow !== null ? (int) $primeRow['user_prime_id'] : $session->activePrimeId,
                'school_id' => $resolvedSchoolId,
                'school_name' => $schoolName,
                'role' => $session->activeRole ?? (is_string($user['user_is'] ?? null) ? $user['user_is'] : 'guest'),
                'sub_role' => $session->activeSubRole,
                'full_name' => $fullName !== '' ? $fullName : 'Aya Member',
                'email' => is_string($user['email'] ?? null) && trim($user['email']) !== '' ? trim($user['email']) : null,
                'phone' => is_string($user['phone'] ?? null) && trim($user['phone']) !== '' ? trim($user['phone']) : null,
                'bio' => $bio !== '' ? $bio : null,
                'avatar_url' => $avatarUrl !== '' ? $avatarUrl : null,
                'banner_url' => $bannerUrl !== '' ? $bannerUrl : null,
            ],
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateSelfProfile(AuthenticatedSession $session, array $body): array
    {
        $errors = [];

        $fullName = null;
        if (array_key_exists('full_name', $body) || array_key_exists('name', $body)) {
            $rawName = $body['full_name'] ?? $body['name'];
            if (!is_string($rawName) || trim($rawName) === '' || strlen(trim($rawName)) > 100) {
                $errors['full_name'] = 'full_name must be 1..100 characters';
            } else {
                $fullName = trim($rawName);
            }
        }

        $hasPhone = array_key_exists('phone', $body);
        $phone = null;
        if ($hasPhone && $body['phone'] !== null) {
            if (!is_string($body['phone'])) {
                $errors['phone'] = 'phone must be a string';
            } else {
                $trimmedPhone = trim($body['phone']);
                if ($trimmedPhone !== '' && preg_match('/^\+?[0-9]{7,20}$/', $trimmedPhone) !== 1) {
                    $errors['phone'] = 'Invalid phone number format';
                } else {
                    $phone = $trimmedPhone !== '' ? $trimmedPhone : null;
                }
            }
        }

        $hasBio = array_key_exists('bio', $body);
        $bio = null;
        if ($hasBio && $body['bio'] !== null) {
            if (!is_string($body['bio'])) {
                $errors['bio'] = 'bio must be a string';
            } elseif (strlen(trim($body['bio'])) > 150) {
                $errors['bio'] = 'bio must be at most 150 characters';
            } else {
                $bio = trim($body['bio']);
            }
        }

        $hasAvatar = array_key_exists('avatar_url', $body);
        $avatarUrl = null;
        if ($hasAvatar && $body['avatar_url'] !== null) {
            if (!is_string($body['avatar_url']) || strlen(trim($body['avatar_url'])) > 500) {
                $errors['avatar_url'] = 'avatar_url must be at most 500 characters';
            } else {
                $candidate = trim($body['avatar_url']);
                if ($candidate !== '' && !$this->isAllowedMediaUrl($candidate)) {
                    $errors['avatar_url'] = 'avatar_url must use /api/v1/profile/media/, https://, or http://';
                } else {
                    $avatarUrl = $candidate;
                }
            }
        }

        $hasBanner = array_key_exists('banner_url', $body);
        $bannerUrl = null;
        if ($hasBanner && $body['banner_url'] !== null) {
            if (!is_string($body['banner_url']) || strlen(trim($body['banner_url'])) > 500) {
                $errors['banner_url'] = 'banner_url must be at most 500 characters';
            } else {
                $candidate = trim($body['banner_url']);
                if ($candidate !== '' && !$this->isAllowedMediaUrl($candidate)) {
                    $errors['banner_url'] = 'banner_url must use /api/v1/profile/media/, https://, or http://';
                } else {
                    $bannerUrl = $candidate;
                }
            }
        }

        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        $primeRow = $this->findSelfPrimeRow($session);

        $this->pdo->beginTransaction();
        try {
            if ($fullName !== null || $hasPhone) {
                $sets = ['date_modified = NOW(6)'];
                $params = [':uid' => $session->userId];
                if ($fullName !== null) {
                    $sets[] = 'name = :name';
                    $params[':name'] = $fullName;
                }
                if ($hasPhone) {
                    $sets[] = 'phone = :phone';
                    $params[':phone'] = $phone;
                }
                $uUpd = $this->pdo->prepare('UPDATE users SET ' . implode(', ', $sets) . ' WHERE user_id = :uid');
                $uUpd->execute($params);
            }

            if ($primeRow !== null && ($fullName !== null || $hasBio || $hasAvatar || $hasBanner)) {
                $sets = ['date_modified = NOW(6)'];
                $params = [':pid' => (int) $primeRow['user_prime_id']];

                if ($fullName !== null) {
                    $parts = preg_split('/\s+/', $fullName) ?: [];
                    $firstName = $parts[0] ?? 'Aya';
                    $lastName = count($parts) > 1 ? implode(' ', array_slice($parts, 1)) : '';
                    $sets[] = 'first_name = :fn';
                    $sets[] = 'last_name = :ln';
                    $params[':fn'] = substr($firstName, 0, 100);
                    $params[':ln'] = substr($lastName, 0, 100);
                }
                if ($hasBio) {
                    $sets[] = 'user_status = :bio';
                    $params[':bio'] = $bio;
                }
                if ($hasAvatar) {
                    $sets[] = 'user_home_square_image = :avatar';
                    $sets[] = 'user_profile_pic_set = :avatar_set';
                    $params[':avatar'] = $avatarUrl ?? '';
                    $params[':avatar_set'] = ($avatarUrl !== null && $avatarUrl !== '') ? 1 : 0;
                }
                if ($hasBanner) {
                    $sets[] = 'user_home_rectangle_image = :banner';
                    $sets[] = 'user_home_rectangle_image_set = :banner_set';
                    $params[':banner'] = $bannerUrl ?? '';
                    $params[':banner_set'] = ($bannerUrl !== null && $bannerUrl !== '') ? 1 : 0;
                }

                $pUpd = $this->pdo->prepare(
                    'UPDATE prime_users SET ' . implode(', ', $sets) . ' WHERE user_prime_id = :pid'
                );
                $pUpd->execute($params);
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return $this->getSelfProfile($session);
    }

    /**
     * @return array{key: string, kind: string, url: string, mime_type: string, byte_size: int}
     */
    public function uploadProfileMedia(AuthenticatedSession $session, UploadedFileInterface $file, string $kind): array
    {
        $cleanKind = strtolower(trim($kind));
        if (!in_array($cleanKind, ['avatar', 'banner'], true)) {
            throw new ValidationException(['kind' => 'kind must be avatar or banner']);
        }

        $size = (int) ($file->getSize() ?? 0);
        if ($size <= 0 || $size > self::MAX_MEDIA_BYTES) {
            throw new ValidationException(['file' => 'Image file must be between 1 byte and 5 MB']);
        }

        $rawStream = $file->getStream();
        $contents = (string) $rawStream;
        $actualSize = strlen($contents);
        if ($actualSize <= 0 || $actualSize > self::MAX_MEDIA_BYTES) {
            throw new ValidationException(['file' => 'Image file must be between 1 byte and 5 MB']);
        }

        [$mime, $ext] = $this->detectImageMimeAndExt($contents);
        $fileName = sprintf('u%d-%s-%s.%s', $session->userId, $cleanKind, bin2hex(random_bytes(8)), $ext);
        $storageKey = 'profiles/' . $fileName;

        $tmpStream = fopen('php://temp', 'w+b');
        if ($tmpStream === false) {
            throw new \RuntimeException('Failed to allocate temporary image buffer');
        }
        try {
            fwrite($tmpStream, $contents);
            rewind($tmpStream);
            $this->storage->putStream($storageKey, $tmpStream, $actualSize, $mime);
        } finally {
            fclose($tmpStream);
        }

        $url = '/api/v1/profile/media/' . $fileName;
        $primeRow = $this->findSelfPrimeRow($session);
        if ($primeRow !== null) {
            $col = $cleanKind === 'avatar' ? 'user_home_square_image' : 'user_home_rectangle_image';
            $flagCol = $cleanKind === 'avatar' ? 'user_profile_pic_set' : 'user_home_rectangle_image_set';
            $this->pdo->prepare(
                "UPDATE prime_users SET {$col} = :url, {$flagCol} = 1, date_modified = NOW(6) WHERE user_prime_id = :pid"
            )->execute([
                ':url' => $url,
                ':pid' => (int) $primeRow['user_prime_id'],
            ]);
        }

        return [
            'key' => $fileName,
            'kind' => $cleanKind,
            'url' => $url,
            'mime_type' => $mime,
            'byte_size' => $actualSize,
        ];
    }

    /**
     * @return array{stream: resource, mime_type: string, filename: string}
     */
    public function openMediaStream(string $key): array
    {
        $cleanKey = trim($key);
        if (preg_match('/^[A-Za-z0-9_-]+\.(png|jpg|jpeg|webp)$/i', $cleanKey, $m) !== 1) {
            throw new NotFoundException('Profile media not found');
        }
        $ext = strtolower($m[1]);
        $mime = match ($ext) {
            'png' => 'image/png',
            'webp' => 'image/webp',
            default => 'image/jpeg',
        };
        $stream = $this->storage->getStream('profiles/' . $cleanKey);

        return [
            'stream' => $stream,
            'mime_type' => $mime,
            'filename' => $cleanKey,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getUserProfile(AuthenticatedSession $session, int $schoolId, int $targetPrimeId): array
    {
        $callerRole = $session->requireRole();
        if ($callerRole !== 'main_admin' && $session->activeSchoolId !== $schoolId) {
            throw new ForbiddenException('forbidden_school', 'Active school context does not match requested school');
        }
        $viewerPrimeId = $this->authService->assertSchoolMember($session->userId, $schoolId);

        $stmt = $this->pdo->prepare(
            'SELECT pu.user_prime_id, pu.school_id, pu.user_id, pu.primary_account_type, pu.default_account_type,
                    pu.first_name, pu.middle_name, pu.last_name,
                    pu.user_home_rectangle_image, pu.user_home_square_image, pu.user_status,
                    u.name AS user_name, u.email, u.phone, COALESCE(u.user_blocked, 0) AS user_blocked
             FROM prime_users pu
             INNER JOIN users u ON u.user_id = pu.user_id
             WHERE pu.user_prime_id = :pid
               AND pu.school_id = :sid
               AND (pu.is_deleted = 0 OR pu.is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([
            ':pid' => $targetPrimeId,
            ':sid' => $schoolId,
        ]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('User profile not found in this school');
        }

        [$normRole, $normSubRole] = $this->authService->normalizeRoleAndSubRole(
            (string) ($row['default_account_type'] ?? $row['primary_account_type'] ?? ''),
            null
        );
        $targetRole = $normRole ?? 'student';

        // Check if target holds a student record in this school (minor-student privacy boundary)
        $stStmt = $this->pdo->prepare(
            'SELECT student_id, COALESCE(is_junior, 0) AS is_junior, COALESCE(user_sub_account_type, "") AS sub_role,
                    school_class_id, school_div_id, roll_number
             FROM prime_students
             WHERE prime_id = :pid AND school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $stStmt->execute([':pid' => $targetPrimeId, ':sid' => $schoolId]);
        $studentRow = $stStmt->fetch(PDO::FETCH_ASSOC);
        $targetStudentId = is_array($studentRow) ? (int) $studentRow['student_id'] : null;
        $isMinorStudent = in_array($targetRole, ['student', 'junior_kids'], true) || is_array($studentRow);
        if (is_array($studentRow) && ((int) $studentRow['is_junior'] === 1)) {
            $targetRole = 'junior_kids';
            $normSubRole = 'junior_kids';
        }

        $isSchoolAdminOrRegistrar = in_array($callerRole, ['school_admin', 'principal', 'main_admin'], true)
            || ($callerRole === 'staff' && $session->activeSubRole === 'staff_type_a');
        $isSelf = $viewerPrimeId === $targetPrimeId;
        $isLinkedParent = false;
        if ($callerRole === 'guardian' && $targetStudentId !== null) {
            $gChk = $this->pdo->prepare(
                'SELECT guardian_id FROM prime_guardians
                 WHERE prime_id = :gpid AND student_id = :stid AND school_id = :sid
                   AND (is_deleted = 0 OR is_deleted IS NULL)
                 LIMIT 1'
            );
            $gChk->execute([
                ':gpid' => $viewerPrimeId,
                ':stid' => $targetStudentId,
                ':sid' => $schoolId,
            ]);
            $isLinkedParent = $gChk->fetchColumn() !== false;
        }

        $minorProtected = $isMinorStudent && !$isSelf && !$isSchoolAdminOrRegistrar && !$isLinkedParent;

        $fullName = trim(implode(' ', array_filter([
            trim((string) ($row['first_name'] ?? '')),
            trim((string) ($row['middle_name'] ?? '')),
            trim((string) ($row['last_name'] ?? '')),
        ])));
        if ($fullName === '') {
            $fullName = trim((string) ($row['user_name'] ?? ''));
        }
        $avatarUrl = trim((string) ($row['user_home_square_image'] ?? ''));
        $bannerUrl = trim((string) ($row['user_home_rectangle_image'] ?? ''));
        $bio = trim((string) ($row['user_status'] ?? ''));

        return [
            'profile' => [
                'prime_id' => $targetPrimeId,
                'user_id' => (int) $row['user_id'],
                'school_id' => $schoolId,
                'school_name' => $this->fetchSchoolName($schoolId),
                'role' => $targetRole,
                'sub_role' => $normSubRole,
                'full_name' => $fullName !== '' ? $fullName : ('Member #' . $targetPrimeId),
                'email' => (!$minorProtected && is_string($row['email'] ?? null) && trim($row['email']) !== '')
                    ? trim($row['email'])
                    : null,
                'phone' => (!$minorProtected && is_string($row['phone'] ?? null) && trim($row['phone']) !== '')
                    ? trim($row['phone'])
                    : null,
                'bio' => $bio !== '' ? $bio : null,
                'avatar_url' => $avatarUrl !== '' ? $avatarUrl : null,
                'banner_url' => $bannerUrl !== '' ? $bannerUrl : null,
                'user_blocked' => (int) ($row['user_blocked'] ?? 0) === 1,
                'is_minor_protected' => $minorProtected,
                'can_message' => !$minorProtected && !$isSelf,
                'can_connect' => !$minorProtected && !$isSelf,
                'can_block' => !$isSelf,
            ],
        ];
    }

    /**
     * @return array<string, mixed>|null
     */
    private function findSelfPrimeRow(AuthenticatedSession $session): ?array
    {
        if ($session->activePrimeId !== null && $session->activePrimeId > 0) {
            $stmt = $this->pdo->prepare(
                'SELECT user_prime_id, school_id, first_name, middle_name, last_name,
                        user_home_rectangle_image, user_home_square_image, user_status
                 FROM prime_users
                 WHERE user_prime_id = :pid AND user_id = :uid AND (is_deleted = 0 OR is_deleted IS NULL)
                 LIMIT 1'
            );
            $stmt->execute([':pid' => $session->activePrimeId, ':uid' => $session->userId]);
            $row = $stmt->fetch(PDO::FETCH_ASSOC);
            if (is_array($row)) {
                return $row;
            }
        }

        $stmt = $this->pdo->prepare(
            'SELECT user_prime_id, school_id, first_name, middle_name, last_name,
                    user_home_rectangle_image, user_home_square_image, user_status
             FROM prime_users
             WHERE user_id = :uid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY user_prime_id ASC
             LIMIT 1'
        );
        $stmt->execute([':uid' => $session->userId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        return is_array($row) ? $row : null;
    }

    private function fetchSchoolName(int $schoolId): string
    {
        $stmt = $this->pdo->prepare(
            'SELECT COALESCE(gs.title, CONCAT("School #", ps.school_id))
             FROM prime_schools ps
             LEFT JOIN guest_schools gs ON gs.guest_school_id = ps.guest_school_id
             WHERE ps.school_id = :sid
             LIMIT 1'
        );
        $stmt->execute([':sid' => $schoolId]);
        $name = $stmt->fetchColumn();
        return is_string($name) && $name !== '' ? $name : ("School #{$schoolId}");
    }

    private function isAllowedMediaUrl(string $url): bool
    {
        if (preg_match('/[\x00-\x1F\x7F\s]/', $url) === 1) {
            return false;
        }
        if (str_starts_with($url, '/api/v1/profile/media/')) {
            return !str_contains($url, '..');
        }
        $lower = strtolower($url);
        return str_starts_with($lower, 'https://') || str_starts_with($lower, 'http://');
    }

    /**
     * @return array{0: string, 1: string}
     */
    private function detectImageMimeAndExt(string $bytes): array
    {
        $expectedType = null;
        if (str_starts_with($bytes, "\x89PNG\r\n\x1a\n")) {
            $expectedType = IMAGETYPE_PNG;
        } elseif (str_starts_with($bytes, "\xFF\xD8\xFF")) {
            $expectedType = IMAGETYPE_JPEG;
        } elseif (strlen($bytes) >= 12 && substr($bytes, 0, 4) === 'RIFF' && substr($bytes, 8, 4) === 'WEBP') {
            $expectedType = IMAGETYPE_WEBP;
        }

        if ($expectedType === null) {
            throw new ValidationException(['file' => 'Only valid PNG, JPEG, or WebP images are supported']);
        }

        $info = @getimagesizefromstring($bytes);
        if (!is_array($info) || $info[0] <= 0 || $info[1] <= 0 || $info[2] !== $expectedType) {
            throw new ValidationException(['file' => 'Image file failed structural validation']);
        }

        return match ($expectedType) {
            IMAGETYPE_PNG => ['image/png', 'png'],
            IMAGETYPE_JPEG => ['image/jpeg', 'jpg'],
            IMAGETYPE_WEBP => ['image/webp', 'webp'],
        };
    }
}
