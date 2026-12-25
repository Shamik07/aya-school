<?php

declare(strict_types=1);

namespace Aya\Service;

use Aya\Exception\ForbiddenException;
use Aya\Exception\NotFoundException;
use Aya\Exception\ValidationException;
use Aya\Security\AuthContextService;
use Aya\Security\AuthenticatedSession;
use DateTimeImmutable;
use DateTimeZone;
use PDO;

final class SettingsService
{
    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService
    ) {
    }

    /**
     * @return array<string, mixed>
     */
    public function getSettings(AuthenticatedSession $session): array
    {
        $role = $session->requireRole();
        $schoolId = $session->activeSchoolId;

        [$table, $fkCol, $entityId] = $this->resolveRoleSettingsTarget($session, $role);

        $stmt = $this->pdo->prepare(
            "SELECT setting_id, COALESCE(title, '') AS title, COALESCE(type, '') AS type,
                    COALESCE(type_id, '') AS type_id, COALESCE(is_on, 1) AS is_on
             FROM {$table}
             WHERE {$fkCol} = :entity_id
             ORDER BY setting_id ASC"
        );
        $stmt->execute([':entity_id' => $entityId]);

        $settings = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $settings[] = [
                'setting_id' => (int) $r['setting_id'],
                'title' => (string) $r['title'],
                'type' => (string) $r['type'],
                'type_id' => (string) $r['type_id'],
                'is_on' => (int) $r['is_on'] === 1,
            ];
        }

        return [
            'school_id' => $schoolId,
            'role' => $role,
            'settings' => $settings,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateSettings(AuthenticatedSession $session, array $body): array
    {
        $role = $session->requireRole();

        [$table, $fkCol, $entityId] = $this->resolveRoleSettingsTarget($session, $role);

        $settingId = $this->toPositiveInt($body['setting_id'] ?? null);
        $typeId = is_string($body['type_id'] ?? null) ? trim($body['type_id']) : null;
        if ($typeId === '') {
            $typeId = null;
        }
        $isOn = $body['is_on'] ?? null;

        $errors = [];
        if ($settingId === null && $typeId === null) {
            $errors['setting_id'] = 'setting_id or type_id is required';
        }
        if (!is_bool($isOn)) {
            $errors['is_on'] = 'is_on (boolean) is required';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var bool $isOn */
        if ($settingId !== null) {
            $chk = $this->pdo->prepare("SELECT {$fkCol} FROM {$table} WHERE setting_id = :sid LIMIT 1");
            $chk->execute([':sid' => $settingId]);
            $owner = $chk->fetchColumn();
            if ($owner === false) {
                throw new NotFoundException('Setting not found');
            }
            if ((int) $owner !== $entityId) {
                throw new ForbiddenException('forbidden_role', 'Setting does not belong to active user');
            }

            $this->pdo->prepare(
                "UPDATE {$table} SET is_on = :is_on, date_modified = NOW(6) WHERE setting_id = :sid AND {$fkCol} = :eid"
            )->execute([':is_on' => $isOn ? 1 : 0, ':sid' => $settingId, ':eid' => $entityId]);
        } else {
            /** @var non-empty-string $typeId */
            $chk = $this->pdo->prepare("SELECT setting_id FROM {$table} WHERE {$fkCol} = :eid AND type_id = :tid LIMIT 1");
            $chk->execute([':eid' => $entityId, ':tid' => $typeId]);
            $foundId = $chk->fetchColumn();
            if ($foundId === false) {
                $this->pdo->prepare(
                    "INSERT INTO {$table} ({$fkCol}, title, type, type_id, is_on, date_created, date_modified)
                     VALUES (:eid, :title, 'Preferences', :tid, :is_on, NOW(6), NOW(6))"
                )->execute([
                    ':eid' => $entityId,
                    ':title' => ucwords(str_replace('_', ' ', $typeId)),
                    ':tid' => $typeId,
                    ':is_on' => $isOn ? 1 : 0,
                ]);
            } else {
                $this->pdo->prepare(
                    "UPDATE {$table} SET is_on = :is_on, date_modified = NOW(6) WHERE setting_id = :sid"
                )->execute([':is_on' => $isOn ? 1 : 0, ':sid' => (int) $foundId]);
            }
        }

        return $this->getSettings($session);
    }

    /**
     * @return array<string, mixed>
     */
    public function getSubscription(AuthenticatedSession $session): array
    {
        $role = $session->requireRole();
        if (!in_array($role, ['principal', 'school_admin'], true)) {
            throw new ForbiddenException('forbidden_role', 'Only principal or school_admin may view school subscription');
        }
        $schoolId = $session->requireSchoolId();

        $stmt = $this->pdo->prepare(
            'SELECT sc.subscription_client_id, sc.school_id, sc.is_active, sc.current_subscription_plan_id,
                    sc.running_subscription_bill_id, sc.reference_contact_name, sc.date_activated,
                    sp.plan_title, sp.plan_abb, sp.number_of_days, sp.charge_per_student, sp.tax_title, sp.tax_rate
             FROM subscription_clients sc
             INNER JOIN subscription_plans sp ON sp.subscription_plan_id = sc.current_subscription_plan_id
             WHERE sc.school_id = :school_id
             LIMIT 1'
        );
        $stmt->execute([':school_id' => $schoolId]);
        $client = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($client)) {
            throw new NotFoundException('Subscription not configured for this school');
        }

        $clientId = (int) $client['subscription_client_id'];
        $bStmt = $this->pdo->prepare(
            'SELECT subscription_bill_id, bill_title, pre_paid_number_of_students, charge_for_active_students,
                    total_bill_pre_tax, taxed_amount, total_bill_post_tax, number_of_plan_days_left,
                    is_paid, is_active, is_overdue, date_of_commencement, date_of_expiry
             FROM subscription_bills
             WHERE subscription_client_id = :cid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY subscription_bill_id DESC'
        );
        $bStmt->execute([':cid' => $clientId]);
        $bills = [];
        foreach ($bStmt->fetchAll(PDO::FETCH_ASSOC) as $b) {
            $bills[] = [
                'subscription_bill_id' => (int) $b['subscription_bill_id'],
                'bill_title' => (string) ($b['bill_title'] ?? ''),
                'pre_paid_number_of_students' => (int) ($b['pre_paid_number_of_students'] ?? 0),
                'total_bill_pre_tax' => round((float) ($b['total_bill_pre_tax'] ?? 0), 2),
                'taxed_amount' => round((float) ($b['taxed_amount'] ?? 0), 2),
                'total_bill_post_tax' => round((float) ($b['total_bill_post_tax'] ?? 0), 2),
                'number_of_plan_days_left' => (int) ($b['number_of_plan_days_left'] ?? 0),
                'is_paid' => (int) ($b['is_paid'] ?? 0) === 1,
                'is_active' => (int) ($b['is_active'] ?? 0) === 1,
                'is_overdue' => (int) ($b['is_overdue'] ?? 0) === 1,
                'date_of_commencement' => $this->formatIsoUtc(is_string($b['date_of_commencement'] ?? null) ? $b['date_of_commencement'] : null),
                'date_of_expiry' => $this->formatIsoUtc(is_string($b['date_of_expiry'] ?? null) ? $b['date_of_expiry'] : null),
            ];
        }

        return [
            'school_id' => $schoolId,
            'subscription' => [
                'subscription_client_id' => $clientId,
                'is_active' => (int) ($client['is_active'] ?? 0) === 1,
                'plan_id' => (int) $client['current_subscription_plan_id'],
                'plan_title' => (string) ($client['plan_title'] ?? ''),
                'plan_abb' => (string) ($client['plan_abb'] ?? ''),
                'number_of_days' => (int) ($client['number_of_days'] ?? 365),
                'charge_per_student' => round((float) ($client['charge_per_student'] ?? 0), 2),
                'tax_title' => (string) ($client['tax_title'] ?? ''),
                'tax_rate' => round((float) ($client['tax_rate'] ?? 0), 2),
                'date_activated' => $this->formatIsoUtc(is_string($client['date_activated'] ?? null) ? $client['date_activated'] : null),
            ],
            'bills' => $bills,
        ];
    }

    /**
     * @return array{0: string, 1: string, 2: int}
     */
    private function resolveRoleSettingsTarget(AuthenticatedSession $session, string $role): array
    {
        if ($role === 'guest') {
            return ['settings_guests', 'user_id', $session->userId];
        }

        if ($role === 'main_admin') {
            $stmt = $this->pdo->prepare(
                'SELECT pm.main_id
                 FROM prime_main pm
                 INNER JOIN prime_users pu ON pu.user_prime_id = pm.user_prime_id
                 WHERE pu.user_id = :uid
                   AND (pm.is_deleted = 0 OR pm.is_deleted IS NULL)
                   AND (pu.is_deleted = 0 OR pu.is_deleted IS NULL)
                 ORDER BY pm.main_id ASC
                 LIMIT 1'
            );
            $stmt->execute([':uid' => $session->userId]);
            $mainId = $stmt->fetchColumn();
            if ($mainId === false) {
                throw new ForbiddenException('forbidden_role', 'Main admin profile not found');
            }
            return ['settings_main', 'main_id', (int) $mainId];
        }

        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $entityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);
        if ($entityId === null) {
            throw new ForbiddenException('forbidden_role', 'Role profile not found for active school');
        }

        return match ($role) {
            'junior_kids', 'student' => ['settings_students', 'student_id', $entityId],
            'guardian' => ['settings_guardians', 'guardian_id', $entityId],
            'teacher' => ['settings_teachers', 'teacher_id', $entityId],
            'staff' => ['settings_staff', 'staff_id', $entityId],
            'principal' => ['settings_principals', 'principal_id', $entityId],
            'school_admin' => ['settings_school_admins', 'school_admin_id', $entityId],
            'trustee' => ['settings_trustees', 'trustee_id', $entityId],
            'ex_student' => ['settings_ex_students', 'ex_student_id', $entityId],
            default => throw new ForbiddenException('forbidden_role', 'Unsupported role for settings'),
        };
    }

    private function formatIsoUtc(?string $mysqlDatetime): ?string
    {
        if ($mysqlDatetime === null || $mysqlDatetime === '') {
            return null;
        }
        $tz = new DateTimeZone('UTC');
        $dt = DateTimeImmutable::createFromFormat('Y-m-d H:i:s.u', $mysqlDatetime, $tz)
            ?: DateTimeImmutable::createFromFormat('Y-m-d H:i:s', $mysqlDatetime, $tz);
        return $dt instanceof DateTimeImmutable ? $dt->format(DateTimeImmutable::ATOM) : null;
    }

    private function toPositiveInt(mixed $val): ?int
    {
        if (is_int($val) && $val > 0) {
            return $val;
        }
        if (is_string($val) && ctype_digit($val) && (int) $val > 0) {
            return (int) $val;
        }
        return null;
    }
}
