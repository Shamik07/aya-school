<?php

declare(strict_types=1);

namespace Aya\Security;

use Aya\Exception\ForbiddenException;

final class AuthenticatedSession
{
    public function __construct(
        public readonly int $sessionId,
        public readonly int $userId,
        public readonly ?string $email,
        public readonly ?string $phone,
        public readonly ?string $name,
        public readonly bool $userBlocked,
        public readonly ?int $activeSchoolId,
        public readonly ?int $activePrimeId,
        public readonly ?string $activeRole,
        public readonly ?int $activeStudentId,
        public readonly string $expiresAt,
        public readonly ?string $activeSubRole = null,
        public readonly ?string $departmentScope = null,
        public readonly ?string $userBlockedMessage = null,
        public readonly ?string $schoolContact = null
    ) {
    }

    public function requireSchoolId(): int
    {
        if ($this->activeSchoolId === null || $this->activeSchoolId <= 0) {
            throw new ForbiddenException('forbidden_school_access', 'No active school selected in session');
        }
        return $this->activeSchoolId;
    }

    public function requirePrimeId(): int
    {
        if ($this->activePrimeId === null || $this->activePrimeId <= 0) {
            throw new ForbiddenException('forbidden_school_access', 'No active school membership in session');
        }
        return $this->activePrimeId;
    }

    public function requireRole(): string
    {
        if ($this->activeRole === null || $this->activeRole === '') {
            throw new ForbiddenException('forbidden_role', 'No active role selected in session');
        }
        return $this->activeRole;
    }

    public function isStudentLike(): bool
    {
        return in_array($this->activeRole, ['student', 'junior_kids'], true);
    }

    public function isAdminOrPrincipal(): bool
    {
        return in_array($this->activeRole, ['principal', 'school_admin', 'main_admin'], true);
    }

    public function requireTeacherOrAdmin(): string
    {
        $role = $this->requireRole();
        if (!in_array($role, ['teacher', 'principal', 'school_admin', 'main_admin'], true)) {
            throw new ForbiddenException('forbidden_role', 'This action requires teacher, principal, or school_admin role');
        }
        return $role;
    }

    /**
     * @return array<string, mixed>
     */
    public function toUserSummary(): array
    {
        return [
            'user_id' => $this->userId,
            'email' => $this->email,
            'phone' => $this->phone,
            'name' => $this->name,
            'user_blocked' => $this->userBlocked,
            'user_blocked_message' => $this->userBlockedMessage,
            'school_contact' => $this->schoolContact,
        ];
    }

    /**
     * @return array<string, int|string|null>
     */
    public function toActiveContext(): array
    {
        return [
            'school_id' => $this->activeSchoolId,
            'prime_id' => $this->activePrimeId,
            'role' => $this->activeRole,
            'sub_role' => $this->activeSubRole,
            'department_scope' => $this->departmentScope,
            'student_id' => $this->activeStudentId,
        ];
    }
}
