<?php

declare(strict_types=1);

namespace Aya\Service;

use Aya\Exception\ForbiddenException;
use Aya\Exception\NotFoundException;
use Aya\Exception\ValidationException;
use Aya\Security\AuthenticatedSession;
use PDO;
use Throwable;

final class MastersService
{
    public function __construct(
        private readonly PDO $pdo
    ) {
    }

    /**
     * Returns merged global defaults (school_id IS NULL) + active school overrides keyed by code.
     *
     * @param list<string> $categories
     * @return array<string, mixed>
     */
    public function listMasters(AuthenticatedSession $session, array $categories, bool $includeInactive): array
    {
        $schoolId = $session->requireSchoolId();

        $params = [':school_id' => $schoolId];
        $where = ['(school_id IS NULL OR school_id = :school_id)'];
        if ($categories !== []) {
            $placeholders = [];
            foreach ($categories as $idx => $cat) {
                $key = ':cat_' . $idx;
                $placeholders[] = $key;
                $params[$key] = $cat;
            }
            $where[] = 'category IN (' . implode(', ', $placeholders) . ')';
        }

        $sql = 'SELECT master_value_id, school_id, category, code, label, metadata_json, sort_order, is_system, is_active
                FROM master_values
                WHERE ' . implode(' AND ', $where) . '
                ORDER BY category ASC, school_id IS NOT NULL ASC, sort_order ASC, code ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        /** @var array<string, array<string, array<string, mixed>>> $merged */
        $merged = [];
        foreach ($categories as $cat) {
            $merged[$cat] = [];
        }

        /** @var array<string, array<string, bool>> $hasGlobal */
        $hasGlobal = [];

        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $cat = (string) $row['category'];
            $code = (string) $row['code'];
            $isSchoolRow = $row['school_id'] !== null;
            if (!$isSchoolRow) {
                $hasGlobal[$cat][$code] = true;
            }

            $meta = null;
            if (is_string($row['metadata_json'] ?? null) && $row['metadata_json'] !== '') {
                $decoded = json_decode($row['metadata_json'], true);
                $meta = is_array($decoded) ? $decoded : null;
            }

            $merged[$cat][$code] = [
                'id' => (int) $row['master_value_id'],
                'category' => $cat,
                'code' => $code,
                'label' => (string) $row['label'],
                'metadata' => $meta,
                'sort_order' => (int) $row['sort_order'],
                'is_system' => ((int) $row['is_system']) === 1,
                'is_active' => ((int) $row['is_active']) === 1,
                'is_school_override' => $isSchoolRow && (($hasGlobal[$cat][$code] ?? false) === true),
                'scope' => $isSchoolRow ? 'school' : 'global',
            ];
        }

        /** @var array<string, list<array<string, mixed>>> $out */
        $out = [];
        foreach ($merged as $cat => $byCode) {
            $items = array_values(array_filter(
                $byCode,
                static fn (array $item): bool => $includeInactive || $item['is_active'] === true
            ));
            usort(
                $items,
                static fn (array $a, array $b): int => ($a['sort_order'] <=> $b['sort_order']) ?: strcmp((string) $a['code'], (string) $b['code'])
            );
            $out[$cat] = $items;
        }
        ksort($out);

        return [
            'school_id' => $schoolId,
            'categories' => $out,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function upsertMasterValue(AuthenticatedSession $session, string $category, array $body): array
    {
        $this->requireAdminOrPrincipal($session);
        $schoolId = $session->requireSchoolId();
        $cat = $this->normalizeSlug($category, 'category');
        $code = $this->normalizeSlug(is_string($body['code'] ?? null) ? $body['code'] : '', 'code');
        $label = is_string($body['label'] ?? null) ? trim($body['label']) : '';
        if ($label === '' || mb_strlen($label) > 160) {
            throw new ValidationException(['label' => 'label is required (max 160 chars)']);
        }

        $sortOrder = isset($body['sort_order']) && is_numeric($body['sort_order']) ? (int) $body['sort_order'] : 0;
        $isActive = array_key_exists('is_active', $body) ? ($body['is_active'] ? 1 : 0) : 1;
        $metaJson = null;
        if (array_key_exists('metadata', $body) && is_array($body['metadata'])) {
            $metaJson = json_encode($body['metadata'], JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR);
        }

        $stmt = $this->pdo->prepare(
            'INSERT INTO master_values (school_id, category, code, label, metadata_json, sort_order, is_system, is_active)
             VALUES (:school_id, :category, :code, :label, :meta, :sort_order, 0, :is_active)
             ON DUPLICATE KEY UPDATE
               label = VALUES(label),
               metadata_json = VALUES(metadata_json),
               sort_order = VALUES(sort_order),
               is_active = VALUES(is_active)'
        );
        $stmt->execute([
            ':school_id' => $schoolId,
            ':category' => $cat,
            ':code' => $code,
            ':label' => $label,
            ':meta' => $metaJson,
            ':sort_order' => $sortOrder,
            ':is_active' => $isActive,
        ]);

        return $this->fetchSchoolMasterByCode($schoolId, $cat, $code);
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateMasterValue(AuthenticatedSession $session, string $category, int $id, array $body): array
    {
        $this->requireAdminOrPrincipal($session);
        $schoolId = $session->requireSchoolId();
        $cat = $this->normalizeSlug($category, 'category');

        $row = $this->fetchMasterRow($id, $cat);
        if ($row['school_id'] === null) {
            throw new ForbiddenException('global_master_immutable', 'Global default cannot be edited directly; POST an override for this school instead');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new NotFoundException('Master value not found');
        }

        $label = is_string($body['label'] ?? null) ? trim($body['label']) : (string) $row['label'];
        if ($label === '' || mb_strlen($label) > 160) {
            throw new ValidationException(['label' => 'label is required (max 160 chars)']);
        }
        $sortOrder = array_key_exists('sort_order', $body) && is_numeric($body['sort_order'])
            ? (int) $body['sort_order']
            : (int) $row['sort_order'];
        $isActive = array_key_exists('is_active', $body) ? ($body['is_active'] ? 1 : 0) : (int) $row['is_active'];
        $metaJson = is_string($row['metadata_json'] ?? null) ? $row['metadata_json'] : null;
        if (array_key_exists('metadata', $body)) {
            $metaJson = is_array($body['metadata'])
                ? json_encode($body['metadata'], JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR)
                : null;
        }

        $upd = $this->pdo->prepare(
            'UPDATE master_values
             SET label = :label, metadata_json = :meta, sort_order = :sort_order, is_active = :is_active
             WHERE master_value_id = :id AND school_id = :school_id'
        );
        $upd->execute([
            ':label' => $label,
            ':meta' => $metaJson,
            ':sort_order' => $sortOrder,
            ':is_active' => $isActive,
            ':id' => $id,
            ':school_id' => $schoolId,
        ]);

        return $this->fetchSchoolMasterByCode($schoolId, $cat, (string) $row['code']);
    }

    /**
     * Deletes a school override of a global code (reverting to default), or soft-deactivates a custom school value.
     *
     * @return array<string, mixed>
     */
    public function deleteMasterValue(AuthenticatedSession $session, string $category, int $id): array
    {
        $this->requireAdminOrPrincipal($session);
        $schoolId = $session->requireSchoolId();
        $cat = $this->normalizeSlug($category, 'category');

        $row = $this->fetchMasterRow($id, $cat);
        if ($row['school_id'] === null) {
            throw new ForbiddenException('global_master_immutable', 'Global default cannot be deleted directly');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new NotFoundException('Master value not found');
        }

        $globalCheck = $this->pdo->prepare(
            'SELECT COUNT(*) FROM master_values WHERE school_id IS NULL AND category = :cat AND code = :code'
        );
        $globalCheck->execute([':cat' => $cat, ':code' => (string) $row['code']]);
        $hasGlobal = ((int) $globalCheck->fetchColumn()) > 0;

        if ($hasGlobal) {
            $del = $this->pdo->prepare('DELETE FROM master_values WHERE master_value_id = :id AND school_id = :school_id');
            $del->execute([':id' => $id, ':school_id' => $schoolId]);
            return ['action' => 'reverted_to_global', 'id' => $id, 'category' => $cat, 'code' => (string) $row['code']];
        }

        $upd = $this->pdo->prepare('UPDATE master_values SET is_active = 0 WHERE master_value_id = :id AND school_id = :school_id');
        $upd->execute([':id' => $id, ':school_id' => $schoolId]);
        return ['action' => 'deactivated', 'id' => $id, 'category' => $cat, 'code' => (string) $row['code']];
    }

    // =========================================================================
    // Academic Years
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function listAcademicYears(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();
        $stmt = $this->pdo->prepare(
            'SELECT academic_year_id, school_id, code, label, start_date, end_date, status, is_current, created_at, updated_at
             FROM academic_years
             WHERE school_id = :school_id
             ORDER BY is_current DESC, start_date DESC, academic_year_id DESC'
        );
        $stmt->execute([':school_id' => $schoolId]);
        return [
            'school_id' => $schoolId,
            'academic_years' => array_map([$this, 'mapAcademicYear'], $stmt->fetchAll(PDO::FETCH_ASSOC)),
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createAcademicYear(AuthenticatedSession $session, array $body): array
    {
        $this->requireAdminOrPrincipal($session);
        $schoolId = $session->requireSchoolId();
        $code = is_string($body['code'] ?? null) ? trim($body['code']) : '';
        $label = is_string($body['label'] ?? null) ? trim($body['label']) : '';
        $startDate = is_string($body['start_date'] ?? null) ? trim($body['start_date']) : '';
        $endDate = is_string($body['end_date'] ?? null) ? trim($body['end_date']) : '';
        $status = is_string($body['status'] ?? null) ? trim($body['status']) : 'planned';

        if ($code === '' || strlen($code) > 32) {
            throw new ValidationException(['code' => 'code is required (max 32 chars)']);
        }
        if ($label === '' || mb_strlen($label) > 100) {
            throw new ValidationException(['label' => 'label is required (max 100 chars)']);
        }
        if (!$this->isIsoDate($startDate) || !$this->isIsoDate($endDate) || $endDate <= $startDate) {
            throw new ValidationException(['dates' => 'start_date and end_date must be YYYY-MM-DD with end_date > start_date']);
        }
        if (!in_array($status, ['planned', 'active', 'closed'], true)) {
            throw new ValidationException(['status' => 'status must be planned, active, or closed']);
        }

        $stmt = $this->pdo->prepare(
            'INSERT INTO academic_years (school_id, code, label, start_date, end_date, status, is_current)
             VALUES (:school_id, :code, :label, :start_date, :end_date, :status, 0)'
        );
        $stmt->execute([
            ':school_id' => $schoolId,
            ':code' => $code,
            ':label' => $label,
            ':start_date' => $startDate,
            ':end_date' => $endDate,
            ':status' => $status,
        ]);

        return ['academic_year' => $this->fetchAcademicYear((int) $this->pdo->lastInsertId(), $schoolId)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateAcademicYear(AuthenticatedSession $session, int $id, array $body): array
    {
        $this->requireAdminOrPrincipal($session);
        $schoolId = $session->requireSchoolId();
        $existing = $this->fetchAcademicYear($id, $schoolId);

        $label = is_string($body['label'] ?? null) ? trim($body['label']) : (string) $existing['label'];
        $startDate = is_string($body['start_date'] ?? null) ? trim($body['start_date']) : (string) $existing['start_date'];
        $endDate = is_string($body['end_date'] ?? null) ? trim($body['end_date']) : (string) $existing['end_date'];
        $status = is_string($body['status'] ?? null) ? trim($body['status']) : (string) $existing['status'];

        if (!$this->isIsoDate($startDate) || !$this->isIsoDate($endDate) || $endDate <= $startDate) {
            throw new ValidationException(['dates' => 'start_date and end_date must be YYYY-MM-DD with end_date > start_date']);
        }
        if (!in_array($status, ['planned', 'active', 'closed'], true)) {
            throw new ValidationException(['status' => 'status must be planned, active, or closed']);
        }

        $upd = $this->pdo->prepare(
            'UPDATE academic_years SET label = :label, start_date = :start_date, end_date = :end_date, status = :status
             WHERE academic_year_id = :id AND school_id = :school_id'
        );
        $upd->execute([
            ':label' => $label,
            ':start_date' => $startDate,
            ':end_date' => $endDate,
            ':status' => $status,
            ':id' => $id,
            ':school_id' => $schoolId,
        ]);

        return ['academic_year' => $this->fetchAcademicYear($id, $schoolId)];
    }

    /**
     * @return array<string, mixed>
     */
    public function activateAcademicYear(AuthenticatedSession $session, int $id): array
    {
        $this->requireAdminOrPrincipal($session);
        $schoolId = $session->requireSchoolId();
        $this->fetchAcademicYear($id, $schoolId);

        $this->pdo->beginTransaction();
        try {
            $clear = $this->pdo->prepare('UPDATE academic_years SET is_current = 0 WHERE school_id = :school_id');
            $clear->execute([':school_id' => $schoolId]);

            $set = $this->pdo->prepare(
                "UPDATE academic_years SET is_current = 1, status = 'active' WHERE academic_year_id = :id AND school_id = :school_id"
            );
            $set->execute([':id' => $id, ':school_id' => $schoolId]);
            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return ['academic_year' => $this->fetchAcademicYear($id, $schoolId)];
    }

    // =========================================================================
    // Fee Heads
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function listFeeHeads(AuthenticatedSession $session, bool $includeInactive): array
    {
        $schoolId = $session->requireSchoolId();
        $sql = 'SELECT fee_head_id, school_id, code, name, default_amount, tax_rate, tax_title, frequency, is_optional, is_active
                FROM fee_heads
                WHERE school_id = :school_id'
            . ($includeInactive ? '' : ' AND is_active = 1')
            . ' ORDER BY name ASC, fee_head_id ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute([':school_id' => $schoolId]);
        return [
            'school_id' => $schoolId,
            'fee_heads' => array_map([$this, 'mapFeeHead'], $stmt->fetchAll(PDO::FETCH_ASSOC)),
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createFeeHead(AuthenticatedSession $session, array $body): array
    {
        $this->requireFinanceWriter($session);
        $schoolId = $session->requireSchoolId();
        $code = $this->normalizeSlug(is_string($body['code'] ?? null) ? $body['code'] : '', 'code');
        $name = is_string($body['name'] ?? null) ? trim($body['name']) : '';
        if ($name === '' || mb_strlen($name) > 160) {
            throw new ValidationException(['name' => 'name is required (max 160 chars)']);
        }
        $amount = is_numeric($body['default_amount'] ?? null) ? (float) $body['default_amount'] : 0.0;
        if ($amount < 0) {
            throw new ValidationException(['default_amount' => 'default_amount must be >= 0']);
        }
        $taxRate = is_numeric($body['tax_rate'] ?? null) ? (float) $body['tax_rate'] : 0.0;
        $taxTitle = is_string($body['tax_title'] ?? null) && trim($body['tax_title']) !== '' ? trim($body['tax_title']) : null;
        $frequency = is_string($body['frequency'] ?? null) ? trim($body['frequency']) : 'term';
        if (!in_array($frequency, ['one_time', 'monthly', 'quarterly', 'term', 'annual'], true)) {
            throw new ValidationException(['frequency' => 'Invalid fee frequency']);
        }
        $isOptional = !empty($body['is_optional']) ? 1 : 0;

        $stmt = $this->pdo->prepare(
            'INSERT INTO fee_heads (school_id, code, name, default_amount, tax_rate, tax_title, frequency, is_optional, is_active)
             VALUES (:school_id, :code, :name, :amount, :tax_rate, :tax_title, :frequency, :is_optional, 1)'
        );
        $stmt->execute([
            ':school_id' => $schoolId,
            ':code' => $code,
            ':name' => $name,
            ':amount' => number_format($amount, 2, '.', ''),
            ':tax_rate' => number_format($taxRate, 2, '.', ''),
            ':tax_title' => $taxTitle,
            ':frequency' => $frequency,
            ':is_optional' => $isOptional,
        ]);

        return ['fee_head' => $this->fetchFeeHead((int) $this->pdo->lastInsertId(), $schoolId)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateFeeHead(AuthenticatedSession $session, int $id, array $body): array
    {
        $this->requireFinanceWriter($session);
        $schoolId = $session->requireSchoolId();
        $existing = $this->fetchFeeHead($id, $schoolId);

        $name = is_string($body['name'] ?? null) ? trim($body['name']) : (string) $existing['name'];
        $amount = array_key_exists('default_amount', $body) && is_numeric($body['default_amount'])
            ? (float) $body['default_amount']
            : (float) $existing['default_amount'];
        $taxRate = array_key_exists('tax_rate', $body) && is_numeric($body['tax_rate'])
            ? (float) $body['tax_rate']
            : (float) $existing['tax_rate'];
        $taxTitle = array_key_exists('tax_title', $body)
            ? (is_string($body['tax_title']) && trim($body['tax_title']) !== '' ? trim($body['tax_title']) : null)
            : (is_string($existing['tax_title']) ? $existing['tax_title'] : null);
        $frequency = is_string($body['frequency'] ?? null) ? trim($body['frequency']) : (string) $existing['frequency'];
        $isOptional = array_key_exists('is_optional', $body) ? ($body['is_optional'] ? 1 : 0) : ($existing['is_optional'] ? 1 : 0);
        $isActive = array_key_exists('is_active', $body) ? ($body['is_active'] ? 1 : 0) : ($existing['is_active'] ? 1 : 0);

        if ($name === '' || $amount < 0 || !in_array($frequency, ['one_time', 'monthly', 'quarterly', 'term', 'annual'], true)) {
            throw new ValidationException(['fee_head' => 'Invalid fee head update payload']);
        }

        $upd = $this->pdo->prepare(
            'UPDATE fee_heads
             SET name = :name, default_amount = :amount, tax_rate = :tax_rate, tax_title = :tax_title,
                 frequency = :frequency, is_optional = :is_optional, is_active = :is_active
             WHERE fee_head_id = :id AND school_id = :school_id'
        );
        $upd->execute([
            ':name' => $name,
            ':amount' => number_format($amount, 2, '.', ''),
            ':tax_rate' => number_format($taxRate, 2, '.', ''),
            ':tax_title' => $taxTitle,
            ':frequency' => $frequency,
            ':is_optional' => $isOptional,
            ':is_active' => $isActive,
            ':id' => $id,
            ':school_id' => $schoolId,
        ]);

        return ['fee_head' => $this->fetchFeeHead($id, $schoolId)];
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    private function requireAdminOrPrincipal(AuthenticatedSession $session): void
    {
        if (!in_array($session->requireRole(), ['school_admin', 'principal'], true)) {
            throw new ForbiddenException('forbidden_role', 'Only school admins or principals may modify school masters');
        }
    }

    private function requireFinanceWriter(AuthenticatedSession $session): void
    {
        $role = $session->requireRole();
        $isAccounts = $role === 'staff' && $session->departmentScope === 'accounts_finance';
        if (!in_array($role, ['school_admin', 'principal'], true) && !$isAccounts) {
            throw new ForbiddenException('forbidden_role', 'Only school admins, principals, or accounts staff may modify fee heads');
        }
    }

    private function normalizeSlug(string $raw, string $field): string
    {
        $slug = strtolower(trim($raw));
        if (preg_match('/^[a-z0-9][a-z0-9_\-]{0,63}$/', $slug) !== 1) {
            throw new ValidationException([$field => "{$field} must match [a-z0-9][a-z0-9_-]* (max 64 chars)"]);
        }
        return $slug;
    }

    private function isIsoDate(string $value): bool
    {
        return preg_match('/^\d{4}-\d{2}-\d{2}$/', $value) === 1;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchMasterRow(int $id, string $category): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT master_value_id, school_id, category, code, label, metadata_json, sort_order, is_system, is_active
             FROM master_values WHERE master_value_id = :id AND category = :cat LIMIT 1'
        );
        $stmt->execute([':id' => $id, ':cat' => $category]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Master value not found');
        }
        return $row;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchSchoolMasterByCode(int $schoolId, string $category, string $code): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT master_value_id, school_id, category, code, label, metadata_json, sort_order, is_system, is_active
             FROM master_values WHERE school_id = :school_id AND category = :cat AND code = :code LIMIT 1'
        );
        $stmt->execute([':school_id' => $schoolId, ':cat' => $category, ':code' => $code]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Master value not found');
        }

        $meta = null;
        if (is_string($row['metadata_json'] ?? null) && $row['metadata_json'] !== '') {
            $decoded = json_decode($row['metadata_json'], true);
            $meta = is_array($decoded) ? $decoded : null;
        }

        return [
            'master_value' => [
                'id' => (int) $row['master_value_id'],
                'category' => (string) $row['category'],
                'code' => (string) $row['code'],
                'label' => (string) $row['label'],
                'metadata' => $meta,
                'sort_order' => (int) $row['sort_order'],
                'is_system' => ((int) $row['is_system']) === 1,
                'is_active' => ((int) $row['is_active']) === 1,
                'scope' => 'school',
            ],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchAcademicYear(int $id, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT academic_year_id, school_id, code, label, start_date, end_date, status, is_current, created_at, updated_at
             FROM academic_years WHERE academic_year_id = :id AND school_id = :school_id LIMIT 1'
        );
        $stmt->execute([':id' => $id, ':school_id' => $schoolId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Academic year not found');
        }
        return $this->mapAcademicYear($row);
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapAcademicYear(array $row): array
    {
        return [
            'academic_year_id' => (int) $row['academic_year_id'],
            'school_id' => (int) $row['school_id'],
            'code' => (string) $row['code'],
            'label' => (string) $row['label'],
            'start_date' => (string) $row['start_date'],
            'end_date' => (string) $row['end_date'],
            'status' => (string) $row['status'],
            'is_current' => ((int) $row['is_current']) === 1,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchFeeHead(int $id, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT fee_head_id, school_id, code, name, default_amount, tax_rate, tax_title, frequency, is_optional, is_active
             FROM fee_heads WHERE fee_head_id = :id AND school_id = :school_id LIMIT 1'
        );
        $stmt->execute([':id' => $id, ':school_id' => $schoolId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Fee head not found');
        }
        return $this->mapFeeHead($row);
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapFeeHead(array $row): array
    {
        return [
            'fee_head_id' => (int) $row['fee_head_id'],
            'school_id' => (int) $row['school_id'],
            'code' => (string) $row['code'],
            'name' => (string) $row['name'],
            'default_amount' => (float) $row['default_amount'],
            'tax_rate' => (float) $row['tax_rate'],
            'tax_title' => is_string($row['tax_title'] ?? null) ? $row['tax_title'] : null,
            'frequency' => (string) $row['frequency'],
            'is_optional' => ((int) $row['is_optional']) === 1,
            'is_active' => ((int) $row['is_active']) === 1,
        ];
    }
}
