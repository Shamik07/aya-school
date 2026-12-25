<?php

declare(strict_types=1);

namespace Aya\Service;

use Aya\Config\AppConfig;
use Aya\Exception\ForbiddenException;
use Aya\Exception\NotFoundException;
use Aya\Exception\UnauthorizedException;
use Aya\Exception\ValidationException;
use Aya\Security\AuthContextService;
use Aya\Security\AuthenticatedSession;
use Aya\Storage\GoogleDriveStorageAdapter;
use Aya\Storage\S3CompatibleStorageAdapter;
use Aya\Storage\StorageAdapterInterface;
use Aya\Storage\TenantStorageResolver;
use DateTimeImmutable;
use DateTimeZone;
use PDO;
use PDOException;
use Psr\Http\Message\UploadedFileInterface;
use RuntimeException;
use Throwable;
use ZipArchive;

final class DmsService
{
    public const VALID_VISIBILITY_SCOPES = [
        'school',
        'staff',
        'class',
        'division',
        'student',
        'guardian',
        'private',
        'admissions_office',
        'hr_confidential',
        'accounts_finance',
        'operations_compliance',
        'exam_confidential',
    ];

    public const DEPARTMENT_SCOPES = [
        'admissions_office',
        'hr_confidential',
        'accounts_finance',
        'operations_compliance',
        'exam_confidential',
    ];

    public const VALID_ENTITY_TYPES = [
        'school',
        'class',
        'division',
        'student',
        'staff',
        'notice',
        'assignment',
        'fee',
        'exam',
        'cash_flow',
        'school_bus',
        'leave',
        'enquiry',
        'application',
        'gallery',
    ];

    public const VALID_VERIFICATION_STATUSES = [
        'not_required',
        'pending_review',
        'verified',
        'rejected',
    ];

    public const VALID_REQUIREMENT_ROLES = [
        'student',
        'guardian',
        'teacher',
        'staff',
        'candidate',
        'vendor',
        'school_bus',
    ];

    public const VALID_ORG_PROFILES = [
        'school',
        'ngo_general',
    ];

    /**
     * Official School & NGO Certificate, HR Letter, Finance Voucher & NEP 2020 HPC Templates -> required department scope & title.
     *
     * @var array<string, array{title: string, scope: string, default_entity: string, profile?: string}>
     */
    public const GENERATOR_TEMPLATES = [
        'bonafide_certificate' => ['title' => 'Bonafide Student Certificate', 'scope' => 'admissions_office', 'default_entity' => 'student', 'profile' => 'school'],
        'character_certificate' => ['title' => 'Student Character & Conduct Certificate', 'scope' => 'admissions_office', 'default_entity' => 'student', 'profile' => 'school'],
        'transfer_certificate' => ['title' => 'School Transfer / Leaving Certificate', 'scope' => 'admissions_office', 'default_entity' => 'student', 'profile' => 'school'],
        'admission_confirmation' => ['title' => 'Official Admission Confirmation Letter', 'scope' => 'admissions_office', 'default_entity' => 'student', 'profile' => 'school'],
        'nep_holistic_progress_card' => ['title' => 'NEP 2020 360° Holistic Progress Card (HPC)', 'scope' => 'admissions_office', 'default_entity' => 'student', 'profile' => 'school'],
        'fee_receipt' => ['title' => 'Official School Fee Payment Receipt', 'scope' => 'accounts_finance', 'default_entity' => 'student', 'profile' => 'school'],
        'tuition_tax_80c' => ['title' => 'Annual Tuition Fee Tax (Section 80C) Certificate', 'scope' => 'accounts_finance', 'default_entity' => 'student', 'profile' => 'school'],
        'no_dues_certificate' => ['title' => 'No-Dues & Accounts Clearance Certificate', 'scope' => 'accounts_finance', 'default_entity' => 'student', 'profile' => 'school'],
        'cashflow_voucher' => ['title' => 'Accounts Payment & Expense Cashflow Voucher', 'scope' => 'accounts_finance', 'default_entity' => 'cash_flow', 'profile' => 'both'],
        'staff_offer_letter' => ['title' => 'Staff Offer & Appointment Letter', 'scope' => 'hr_confidential', 'default_entity' => 'staff', 'profile' => 'both'],
        'staff_confirmation_letter' => ['title' => 'Staff Probation Confirmation Letter', 'scope' => 'hr_confidential', 'default_entity' => 'staff', 'profile' => 'both'],
        'staff_experience_letter' => ['title' => 'Staff Experience & Relieving Certificate', 'scope' => 'hr_confidential', 'default_entity' => 'staff', 'profile' => 'both'],
        'report_card' => ['title' => 'Official Academic Progress Report Card', 'scope' => 'admissions_office', 'default_entity' => 'student', 'profile' => 'school'],
        'hall_ticket' => ['title' => 'Examination Hall Ticket / Admit Card', 'scope' => 'admissions_office', 'default_entity' => 'student', 'profile' => 'school'],
        // NGO / Trust / Section 8 Templates
        'ngo_80g_donation_receipt' => ['title' => 'Section 80G Donation Tax Receipt', 'scope' => 'accounts_finance', 'default_entity' => 'school', 'profile' => 'ngo_general'],
        'ngo_grant_utilization_cert' => ['title' => 'Grant / CSR Fund Utilization Certificate (UC)', 'scope' => 'accounts_finance', 'default_entity' => 'school', 'profile' => 'ngo_general'],
        'ngo_beneficiary_enrollment' => ['title' => 'Beneficiary Enrollment & Aid Verification Letter', 'scope' => 'admissions_office', 'default_entity' => 'school', 'profile' => 'ngo_general'],
        'ngo_volunteer_certificate' => ['title' => 'Volunteer / Intern Service & Appreciation Certificate', 'scope' => 'hr_confidential', 'default_entity' => 'staff', 'profile' => 'ngo_general'],
        'ngo_board_resolution' => ['title' => 'Governing Body / Trustee Board Resolution', 'scope' => 'operations_compliance', 'default_entity' => 'school', 'profile' => 'ngo_general'],
        'ngo_expense_voucher' => ['title' => 'Program & Field Expense Payment Voucher', 'scope' => 'accounts_finance', 'default_entity' => 'cash_flow', 'profile' => 'ngo_general'],
    ];

    /**
     * @var array<string, string>
     */
    private const ALLOWED_MIME_EXTENSIONS = [
        'application/pdf' => 'pdf',
        'image/png' => 'png',
        'image/jpeg' => 'jpg',
        'image/webp' => 'webp',
        'text/plain' => 'txt',
        'text/csv' => 'csv',
        'application/vnd.openxmlformats-officedocument.wordprocessingml.document' => 'docx',
        'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' => 'xlsx',
    ];

    /**
     * @var list<string>
     */
    private const BLOCKED_EXTENSIONS = [
        'php', 'phtml', 'phar', 'html', 'htm', 'xhtml', 'svg', 'svgz', 'js', 'mjs', 'cjs', 'exe', 'sh', 'bash', 'bat', 'cmd',
    ];

    private readonly TenantStorageResolver $storageResolver;

    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService,
        private readonly StorageAdapterInterface $storage,
        private readonly AppConfig $config,
        ?TenantStorageResolver $storageResolver = null
    ) {
        $this->storageResolver = $storageResolver ?? new TenantStorageResolver($pdo, $storage, $config);
    }

    // =========================================================================
    // Pillar 1 — Nested Folder Tree, Folder Move/Rename & Bulk Move/Upload
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function listFolders(AuthenticatedSession $session, ?int $parentFolderId, ?string $category): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();
        $viewerScope = $this->resolveViewerScope($role, $primeId, $schoolId, $session->activeStudentId);

        $allStmt = $this->pdo->prepare(
            'SELECT folder_id, school_id, parent_folder_id, school_class_id, school_div_id,
                    name, category, visibility_scope, created_by_prime_id, created_at, updated_at
             FROM dms_folders
             WHERE school_id = :school_id AND is_deleted = 0
             ORDER BY name ASC, folder_id ASC'
        );
        $allStmt->execute([':school_id' => $schoolId]);

        $visibleById = [];
        $childrenByParent = [];
        foreach ($allStmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            if (!$this->isFolderVisible($row, $session, $viewerScope)) {
                continue;
            }
            $fid = (int) $row['folder_id'];
            $visibleById[$fid] = $row;
            $pid = $row['parent_folder_id'] !== null ? (int) $row['parent_folder_id'] : 0;
            $childrenByParent[$pid][] = $fid;
        }

        $mappedById = [];
        foreach ($visibleById as $fid => $row) {
            [$depth, $path, $breadcrumbs] = $this->computeFolderLineage($fid, $visibleById);
            $mapped = $this->mapFolder($row);
            $mapped['depth'] = $depth;
            $mapped['path'] = $path;
            $mapped['breadcrumbs'] = $breadcrumbs;
            $mapped['child_count'] = count($childrenByParent[$fid] ?? []);
            $mapped['children_count'] = count($childrenByParent[$fid] ?? []);
            $mappedById[$fid] = $mapped;
        }

        $folders = [];
        foreach ($mappedById as $fid => $mapped) {
            if ($parentFolderId !== null && $mapped['parent_folder_id'] !== $parentFolderId) {
                continue;
            }
            if ($category !== null && $mapped['category'] !== $category) {
                continue;
            }
            $folders[] = $mapped;
        }

        $buildTree = function (int $parentId) use (&$buildTree, $childrenByParent, $mappedById, $category): array {
            $nodes = [];
            foreach ($childrenByParent[$parentId] ?? [] as $childId) {
                if (!isset($mappedById[$childId])) {
                    continue;
                }
                $node = $mappedById[$childId];
                $node['children'] = $buildTree($childId);
                if ($category !== null && $node['category'] !== $category && $node['children'] === []) {
                    continue;
                }
                $nodes[] = $node;
            }
            return $nodes;
        };

        $rootParentKey = $parentFolderId ?? 0;

        return [
            'school_id' => $schoolId,
            'folders' => $folders,
            'tree' => $buildTree($rootParentKey),
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createFolder(AuthenticatedSession $session, array $body): array
    {
        $this->requireDmsWriter($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $name = is_string($body['name'] ?? null) ? trim($body['name']) : '';
        $category = is_string($body['category'] ?? null) && trim($body['category']) !== ''
            ? trim($body['category'])
            : 'general';
        $visibility = is_string($body['visibility_scope'] ?? null) && trim($body['visibility_scope']) !== ''
            ? trim($body['visibility_scope'])
            : ($session->activeRole === 'staff' && $session->departmentScope !== null ? $session->departmentScope : 'school');
        $parentFolderId = $this->toPositiveInt($body['parent_folder_id'] ?? null);
        $schoolClassId = $this->toPositiveInt($body['school_class_id'] ?? null);
        $schoolDivId = $this->toPositiveInt($body['school_div_id'] ?? null);

        $fields = [];
        if ($name === '' || strlen($name) > 160) {
            $fields['name'] = 'name must be 1..160 characters';
        }
        if (strlen($category) > 64) {
            $fields['category'] = 'category must be at most 64 characters';
        }
        if (!in_array($visibility, self::VALID_VISIBILITY_SCOPES, true)) {
            $fields['visibility_scope'] = 'Invalid visibility_scope';
        }
        if ($fields !== []) {
            throw new ValidationException($fields);
        }

        $this->assertCanUseVisibilityScope($session, $visibility);

        if ($parentFolderId !== null) {
            $parentRow = $this->assertFolderInSchool($parentFolderId, $schoolId);
            $this->assertCanUseVisibilityScope($session, (string) $parentRow['visibility_scope']);
        }
        if ($schoolDivId !== null) {
            $div = $this->authService->assertDivisionInSchool($schoolDivId, $schoolId);
            if ($schoolClassId !== null && $schoolClassId !== $div['school_class_id']) {
                throw new ValidationException(['school_div_id' => 'school_div_id does not belong to school_class_id']);
            }
            $schoolClassId ??= $div['school_class_id'];
        } elseif ($schoolClassId !== null) {
            $this->assertClassInSchool($schoolClassId, $schoolId);
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO dms_folders
                (school_id, parent_folder_id, school_class_id, school_div_id, name, category, visibility_scope, created_by_prime_id, is_deleted, created_at, updated_at)
             VALUES
                (:school_id, :parent_id, :class_id, :div_id, :name, :category, :visibility, :prime_id, 0, NOW(6), NOW(6))'
        );
        $ins->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':parent_id', $parentFolderId, $parentFolderId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':class_id', $schoolClassId, $schoolClassId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':div_id', $schoolDivId, $schoolDivId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':name', $name, PDO::PARAM_STR);
        $ins->bindValue(':category', $category, PDO::PARAM_STR);
        $ins->bindValue(':visibility', $visibility, PDO::PARAM_STR);
        $ins->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
        $ins->execute();

        $folderId = (int) $this->pdo->lastInsertId();
        $row = $this->assertFolderInSchool($folderId, $schoolId);

        return [
            'folder' => $this->mapFolderWithLineage($schoolId, $row),
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateFolder(AuthenticatedSession $session, int $folderId, array $body): array
    {
        $this->requireDmsWriter($session);
        $schoolId = $session->requireSchoolId();

        $folder = $this->assertFolderInSchool($folderId, $schoolId);
        $this->assertCanUseVisibilityScope($session, (string) $folder['visibility_scope']);

        $updates = ['updated_at = NOW(6)'];
        $params = [':id' => $folderId, ':sid' => $schoolId];

        if (array_key_exists('name', $body)) {
            $name = is_string($body['name']) ? trim($body['name']) : '';
            if ($name === '' || strlen($name) > 160) {
                throw new ValidationException(['name' => 'name must be 1..160 characters']);
            }
            $updates[] = 'name = :name';
            $params[':name'] = $name;
        }
        if (array_key_exists('category', $body)) {
            $cat = is_string($body['category']) ? trim($body['category']) : '';
            if ($cat === '' || strlen($cat) > 64) {
                throw new ValidationException(['category' => 'category must be 1..64 characters']);
            }
            $updates[] = 'category = :cat';
            $params[':cat'] = $cat;
        }
        if (array_key_exists('visibility_scope', $body)) {
            $vis = is_string($body['visibility_scope']) ? trim($body['visibility_scope']) : '';
            if (!in_array($vis, self::VALID_VISIBILITY_SCOPES, true)) {
                throw new ValidationException(['visibility_scope' => 'Invalid visibility_scope']);
            }
            $this->assertCanUseVisibilityScope($session, $vis);
            $updates[] = 'visibility_scope = :vis';
            $params[':vis'] = $vis;
        }
        if (array_key_exists('parent_folder_id', $body)) {
            if ($body['parent_folder_id'] === null) {
                $updates[] = 'parent_folder_id = NULL';
            } else {
                $newParentId = $this->toPositiveInt($body['parent_folder_id']);
                if ($newParentId === null) {
                    throw new ValidationException(['parent_folder_id' => 'parent_folder_id must be a positive integer or null']);
                }
                if ($newParentId === $folderId) {
                    throw new ValidationException(['parent_folder_id' => 'A folder cannot be moved inside itself']);
                }
                $parentRow = $this->assertFolderInSchool($newParentId, $schoolId);
                $this->assertCanUseVisibilityScope($session, (string) $parentRow['visibility_scope']);
                $this->assertNoFolderCycle($schoolId, $folderId, $newParentId);
                $updates[] = 'parent_folder_id = :pid';
                $params[':pid'] = $newParentId;
            }
        }
        if (array_key_exists('is_deleted', $body) && !empty($body['is_deleted'])) {
            $updates[] = 'is_deleted = 1';
        }

        $this->pdo->prepare('UPDATE dms_folders SET ' . implode(', ', $updates) . ' WHERE folder_id = :id AND school_id = :sid')
            ->execute($params);

        $updated = $this->pdo->prepare(
            'SELECT folder_id, school_id, parent_folder_id, school_class_id, school_div_id,
                    name, category, visibility_scope, created_by_prime_id, is_deleted, created_at, updated_at
             FROM dms_folders WHERE folder_id = :id LIMIT 1'
        );
        $updated->execute([':id' => $folderId]);
        $row = $updated->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Folder not found');
        }

        return ['folder' => $this->mapFolderWithLineage($schoolId, $row)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function batchMoveDocuments(AuthenticatedSession $session, array $body): array
    {
        $this->requireDmsWriter($session);
        $schoolId = $session->requireSchoolId();

        $rawIds = $body['document_ids'] ?? null;
        if (!is_array($rawIds) || $rawIds === []) {
            throw new ValidationException(['document_ids' => 'document_ids must be a non-empty array']);
        }
        $docIds = [];
        foreach ($rawIds as $idx => $rawId) {
            $did = $this->toPositiveInt($rawId);
            if ($did === null) {
                throw new ValidationException(["document_ids.{$idx}" => 'Each document_id must be a positive integer']);
            }
            $docIds[] = $did;
        }
        $docIds = array_values(array_unique($docIds));

        $targetFolderId = null;
        if (array_key_exists('target_folder_id', $body) && $body['target_folder_id'] !== null) {
            $targetFolderId = $this->toPositiveInt($body['target_folder_id']);
            if ($targetFolderId === null) {
                throw new ValidationException(['target_folder_id' => 'target_folder_id must be a positive integer or null']);
            }
            $targetFolder = $this->assertFolderInSchool($targetFolderId, $schoolId);
            $this->assertCanUseVisibilityScope($session, (string) $targetFolder['visibility_scope']);
        }

        $this->pdo->beginTransaction();
        try {
            $upd = $this->pdo->prepare(
                'UPDATE dms_documents SET folder_id = :fid, updated_at = NOW(6) WHERE document_id = :did AND school_id = :sid'
            );
            foreach ($docIds as $docId) {
                $row = $this->fetchDocumentRowOrFail($docId, $schoolId);
                $this->assertCanModifyDocument($row, $session);

                $upd->bindValue(':fid', $targetFolderId, $targetFolderId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
                $upd->bindValue(':did', $docId, PDO::PARAM_INT);
                $upd->bindValue(':sid', $schoolId, PDO::PARAM_INT);
                $upd->execute();

                $this->insertAuditLog(
                    $schoolId,
                    $docId,
                    $row['current_version_id'] !== null ? (int) $row['current_version_id'] : null,
                    $session,
                    'move_folder',
                    ['target_folder_id' => $targetFolderId]
                );
            }
            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'moved_count' => count($docIds),
            'target_folder_id' => $targetFolderId,
            'document_ids' => $docIds,
        ];
    }

    /**
     * @param list<UploadedFileInterface> $files
     * @param array<string, mixed> $fields
     * @return array<string, mixed>
     */
    public function batchCreateDocuments(AuthenticatedSession $session, array $files, array $fields): array
    {
        $this->requireDmsWriter($session);
        if (count($files) > 25) {
            throw new ValidationException(['files' => 'Batch upload is capped at 25 files per request']);
        }

        $titlePrefix = is_string($fields['title_prefix'] ?? null) && trim($fields['title_prefix']) !== ''
            ? trim($fields['title_prefix'])
            : (is_string($fields['title'] ?? null) && trim($fields['title']) !== '' ? trim($fields['title']) : null);

        $created = [];
        foreach ($files as $idx => $file) {
            $perFileFields = $fields;
            $orig = $this->sanitizeFilename($file->getClientFilename() ?? ('scan-' . ($idx + 1)));
            $baseTitle = pathinfo($orig, PATHINFO_FILENAME) ?: ('Document ' . ($idx + 1));
            $perFileFields['title'] = $titlePrefix !== null
                ? (count($files) === 1 ? $titlePrefix : "{$titlePrefix} #" . ($idx + 1) . " ({$baseTitle})")
                : $baseTitle;

            $res = $this->createDocument($session, $file, $perFileFields);
            $created[] = $res['document'];
        }

        return [
            'count' => count($created),
            'documents' => $created,
        ];
    }

    // =========================================================================
    // Core Document Listing, Creation, Preview, Presign & Versioning
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function listDocuments(
        AuthenticatedSession $session,
        ?int $folderId,
        ?string $category,
        ?string $entityType,
        ?int $entityId,
        ?string $queryText,
        bool $includeLegacy,
        ?string $verificationStatus = null
    ): array {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        if ($entityId !== null && $entityType === null) {
            throw new ValidationException(['entity_type' => 'entity_type is required when entity_id is provided']);
        }
        if ($entityType !== null && !in_array($entityType, self::VALID_ENTITY_TYPES, true)) {
            throw new ValidationException(['entity_type' => 'Invalid entity_type']);
        }
        if ($verificationStatus !== null && !in_array($verificationStatus, self::VALID_VERIFICATION_STATUSES, true)) {
            throw new ValidationException(['verification_status' => 'Invalid verification_status']);
        }

        $viewerScope = $this->resolveViewerScope($role, $primeId, $schoolId, $session->activeStudentId);

        if ($entityType === 'student' && $entityId !== null) {
            if (in_array($role, ['student', 'junior_kids'], true) && !in_array($entityId, $viewerScope['student_ids'], true)) {
                throw new ForbiddenException('forbidden_child_link', 'Students may only access their own documents');
            }
            if ($role === 'guardian' && !in_array($entityId, $viewerScope['all_linked_student_ids'], true)) {
                throw new ForbiddenException('forbidden_child_link', 'Guardian is not linked to the requested student');
            }
        }

        $sql = 'SELECT DISTINCT
                    d.document_id, d.school_id, d.folder_id, d.school_class_id, d.school_div_id,
                    d.title, d.description, d.category, d.visibility_scope,
                    d.requirement_id, d.owner_entity_type, d.owner_entity_id,
                    d.verification_status, d.verified_by_prime_id, d.verified_at, d.rejection_reason,
                    d.expires_at, d.reminder_days_before,
                    d.current_version_id, d.version_count, d.created_by_user_id, d.created_by_prime_id, d.created_by_role,
                    d.created_at, d.updated_at,
                    v.version_id AS cv_version_id, v.version_number AS cv_version_number,
                    v.storage_driver AS cv_storage_driver, v.original_filename AS cv_original_filename,
                    v.mime_type AS cv_mime_type, v.byte_size AS cv_byte_size,
                    v.sha256_checksum AS cv_sha256_checksum, v.created_at AS cv_created_at
                FROM dms_documents d
                LEFT JOIN dms_document_versions v ON v.version_id = d.current_version_id';
        $params = [':school_id' => $schoolId];

        if ($entityType !== null) {
            $sql .= ' INNER JOIN dms_entity_links el ON el.document_id = d.document_id AND el.school_id = d.school_id AND el.entity_type = :entity_type';
            $params[':entity_type'] = $entityType;
            if ($entityId !== null) {
                $sql .= ' AND el.entity_id = :entity_id';
                $params[':entity_id'] = $entityId;
            }
        }

        $sql .= ' WHERE d.school_id = :school_id AND d.is_deleted = 0';

        if ($folderId !== null) {
            $sql .= ' AND d.folder_id = :folder_id';
            $params[':folder_id'] = $folderId;
        }
        if ($category !== null) {
            $sql .= ' AND d.category = :category';
            $params[':category'] = $category;
        }
        if ($verificationStatus !== null) {
            $sql .= ' AND d.verification_status = :ver_status';
            $params[':ver_status'] = $verificationStatus;
        }
        if ($queryText !== null) {
            $sql .= ' AND (d.title LIKE :q1 OR COALESCE(d.description, "") LIKE :q2 OR COALESCE(v.original_filename, "") LIKE :q3)';
            $like = '%' . $this->escapeLike($queryText) . '%';
            $params[':q1'] = $like;
            $params[':q2'] = $like;
            $params[':q3'] = $like;
        }

        $sql .= ' ORDER BY d.updated_at DESC, d.document_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);
        $rows = $stmt->fetchAll(PDO::FETCH_ASSOC);

        $docIds = array_map(static fn (array $r): int => (int) $r['document_id'], $rows);
        $linksByDoc = $this->fetchLinksForDocuments($schoolId, $docIds);

        $documents = [];
        foreach ($rows as $row) {
            $docId = (int) $row['document_id'];
            $docLinks = $linksByDoc[$docId] ?? [];
            if (!$this->canViewDocument($row, $docLinks, $session, $viewerScope)) {
                continue;
            }
            $documents[] = $this->mapDocumentSummary($row, $docLinks);
        }

        if ($includeLegacy && $folderId === null && ($entityType === null || $entityType === 'student') && ($category === null || $category === 'legacy_student_document')) {
            foreach ($this->fetchLegacyDocuments($schoolId, $role, $viewerScope, $entityId, $queryText) as $legacy) {
                $documents[] = $legacy;
            }
        }

        return [
            'school_id' => $schoolId,
            'documents' => $documents,
        ];
    }

    /**
     * @param array<string, mixed> $fields
     * @return array<string, mixed>
     */
    public function createDocument(AuthenticatedSession $session, UploadedFileInterface $file, array $fields): array
    {
        $role = $session->requireRole();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $userId = $session->userId;

        $requirementId = $this->toPositiveInt($fields['requirement_id'] ?? null);
        $isSelfChecklistSubmission = in_array($role, ['student', 'junior_kids', 'guardian'], true) && $requirementId !== null;

        $title = is_string($fields['title'] ?? null) ? trim($fields['title']) : '';
        $description = is_string($fields['description'] ?? null) ? trim($fields['description']) : null;
        if ($description === '') {
            $description = null;
        }
        $category = is_string($fields['category'] ?? null) && trim($fields['category']) !== ''
            ? trim($fields['category'])
            : 'general';
        $defaultVis = $isSelfChecklistSubmission
            ? 'student'
            : ($role === 'staff' && $session->departmentScope !== null ? $session->departmentScope : 'school');
        $visibility = is_string($fields['visibility_scope'] ?? null) && trim($fields['visibility_scope']) !== ''
            ? trim($fields['visibility_scope'])
            : $defaultVis;
        $folderId = $this->toPositiveInt($fields['folder_id'] ?? null);
        $schoolClassId = $this->toPositiveInt($fields['school_class_id'] ?? null);
        $schoolDivId = $this->toPositiveInt($fields['school_div_id'] ?? null);
        $entityType = is_string($fields['entity_type'] ?? null) && trim($fields['entity_type']) !== ''
            ? trim($fields['entity_type'])
            : null;
        $entityId = $this->toPositiveInt($fields['entity_id'] ?? null);
        $isSelfResumeUpload = in_array($role, ['teacher', 'guardian', 'staff', 'principal', 'school_admin', 'main_admin'], true)
            && $session->activeSubRole !== 'junior_kids'
            && strtolower($category) === 'resume'
            && $entityType === 'application'
            && $entityId === $userId
            && $visibility === 'hr_confidential';
        if (!$isSelfChecklistSubmission && !$isSelfResumeUpload) {
            $this->requireDmsWriter($session);
        }
        $ownerEntityType = is_string($fields['owner_entity_type'] ?? null) && trim($fields['owner_entity_type']) !== ''
            ? trim($fields['owner_entity_type'])
            : $entityType;
        $ownerEntityId = $this->toPositiveInt($fields['owner_entity_id'] ?? null) ?? $entityId;
        $expiresAt = is_string($fields['expires_at'] ?? null) && trim($fields['expires_at']) !== ''
            ? trim($fields['expires_at'])
            : null;
        $reminderDays = $this->toPositiveInt($fields['reminder_days_before'] ?? null) ?? 30;
        $verificationStatus = is_string($fields['verification_status'] ?? null) && trim($fields['verification_status']) !== ''
            ? trim($fields['verification_status'])
            : ($requirementId !== null ? 'pending_review' : 'not_required');

        if ($isSelfChecklistSubmission) {
            $verificationStatus = 'pending_review';
            $visibility = in_array($visibility, ['student', 'guardian'], true) ? $visibility : 'student';
            $ownSid = in_array($role, ['student', 'junior_kids'], true)
                ? $this->authService->findOwnStudentId($primeId, $schoolId)
                : ($entityId ?? $session->activeStudentId);
            if ($ownSid === null) {
                throw new ForbiddenException('forbidden_child_link', 'No linked student profile for checklist submission');
            }
            if ($role === 'guardian') {
                $this->authService->assertGuardianChildLink($primeId, $schoolId, $ownSid);
            }
            $entityType = 'student';
            $entityId = $ownSid;
            $ownerEntityType = 'student';
            $ownerEntityId = $ownSid;
        } elseif ($isSelfResumeUpload) {
            $verificationStatus = 'not_required';
            $requirementId = null;
            $schoolClassId = null;
            $schoolDivId = null;
            $ownerEntityType = 'application';
            $ownerEntityId = $userId;
            $folderId = null;
        } else {
            $this->assertCanUseVisibilityScope($session, $visibility);
        }

        $errors = [];
        if ($title === '' || strlen($title) > 255) {
            $errors['title'] = 'title must be 1..255 characters';
        }
        if ($description !== null && strlen($description) > 1000) {
            $errors['description'] = 'description must be at most 1000 characters';
        }
        if (strlen($category) > 64) {
            $errors['category'] = 'category must be at most 64 characters';
        }
        if (!in_array($visibility, self::VALID_VISIBILITY_SCOPES, true)) {
            $errors['visibility_scope'] = 'Invalid visibility_scope';
        }
        if (!in_array($verificationStatus, self::VALID_VERIFICATION_STATUSES, true)) {
            $errors['verification_status'] = 'Invalid verification_status';
        }
        if ($expiresAt !== null && !$this->isValidDate($expiresAt)) {
            $errors['expires_at'] = 'expires_at must be YYYY-MM-DD';
        }
        if (($entityType !== null && $entityId === null) || ($entityType === null && $entityId !== null)) {
            $errors['entity_type'] = 'entity_type and entity_id must be provided together';
        }
        if ($entityType !== null && !in_array($entityType, self::VALID_ENTITY_TYPES, true)) {
            $errors['entity_type'] = 'Invalid entity_type';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        if ($requirementId !== null) {
            $this->assertRequirementInSchool($requirementId, $schoolId);
        }
        if ($folderId !== null) {
            $folder = $this->assertFolderInSchool($folderId, $schoolId);
            if (!$isSelfChecklistSubmission) {
                $this->assertCanUseVisibilityScope($session, (string) $folder['visibility_scope']);
            }
            if ($schoolClassId === null && $folder['school_class_id'] !== null) {
                $schoolClassId = (int) $folder['school_class_id'];
            }
            if ($schoolDivId === null && $folder['school_div_id'] !== null) {
                $schoolDivId = (int) $folder['school_div_id'];
            }
        }
        if ($schoolDivId !== null) {
            $div = $this->authService->assertDivisionInSchool($schoolDivId, $schoolId);
            if ($schoolClassId !== null && $schoolClassId !== $div['school_class_id']) {
                throw new ValidationException(['school_div_id' => 'school_div_id does not belong to school_class_id']);
            }
            $schoolClassId ??= $div['school_class_id'];
        } elseif ($schoolClassId !== null) {
            $this->assertClassInSchool($schoolClassId, $schoolId);
        }
        if ($entityType !== null && $entityId !== null) {
            $this->assertEntityBelongsToSchool($entityType, $entityId, $schoolId);
        }

        $staged = $this->stageAndInspectUpload($file, $schoolId);
        try {
            $this->assertStorageQuotaAvailable($schoolId, $staged['byte_size']);
        } catch (Throwable $quotaErr) {
            if (is_file($staged['tmp_path'])) {
                @unlink($staged['tmp_path']);
            }
            throw $quotaErr;
        }
        $storedKey = null;

        try {
            $this->pdo->beginTransaction();

            $insDoc = $this->pdo->prepare(
                'INSERT INTO dms_documents
                    (school_id, folder_id, school_class_id, school_div_id, title, description, category, visibility_scope,
                     requirement_id, owner_entity_type, owner_entity_id, verification_status,
                     expires_at, reminder_days_before,
                     current_version_id, version_count, created_by_user_id, created_by_prime_id, created_by_role,
                     is_deleted, deleted_at, created_at, updated_at)
                 VALUES
                    (:school_id, :folder_id, :class_id, :div_id, :title, :description, :category, :visibility,
                     :req_id, :owner_type, :owner_id, :ver_status,
                     :expires_at, :rem_days,
                     NULL, 1, :user_id, :prime_id, :role,
                     0, NULL, NOW(6), NOW(6))'
            );
            $insDoc->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
            $insDoc->bindValue(':folder_id', $folderId, $folderId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insDoc->bindValue(':class_id', $schoolClassId, $schoolClassId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insDoc->bindValue(':div_id', $schoolDivId, $schoolDivId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insDoc->bindValue(':title', $title, PDO::PARAM_STR);
            $insDoc->bindValue(':description', $description, $description === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $insDoc->bindValue(':category', $category, PDO::PARAM_STR);
            $insDoc->bindValue(':visibility', $visibility, PDO::PARAM_STR);
            $insDoc->bindValue(':req_id', $requirementId, $requirementId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insDoc->bindValue(':owner_type', $ownerEntityType, $ownerEntityType === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $insDoc->bindValue(':owner_id', $ownerEntityId, $ownerEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insDoc->bindValue(':ver_status', $verificationStatus, PDO::PARAM_STR);
            $insDoc->bindValue(':expires_at', $expiresAt, $expiresAt === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
            $insDoc->bindValue(':rem_days', $reminderDays, PDO::PARAM_INT);
            $insDoc->bindValue(':user_id', $userId, PDO::PARAM_INT);
            $insDoc->bindValue(':prime_id', $primeId, PDO::PARAM_INT);
            $insDoc->bindValue(':role', $role, PDO::PARAM_STR);
            $insDoc->execute();

            $documentId = (int) $this->pdo->lastInsertId();
            $storageKey = $this->buildStorageKey($schoolId, $documentId, 1, $staged['ext']);

            $writeStorage = $this->storageResolver->forSchoolWrite($schoolId);
            $readStream = fopen($staged['tmp_path'], 'rb');
            if (!is_resource($readStream)) {
                throw new RuntimeException('Failed to open staged upload file');
            }
            try {
                $writeStorage->putStream($storageKey, $readStream, $staged['byte_size'], $staged['mime_type']);
            } finally {
                fclose($readStream);
            }
            $storedKey = $storageKey;

            $insVer = $this->pdo->prepare(
                'INSERT INTO dms_document_versions
                    (document_id, school_id, version_number, storage_driver, storage_key, original_filename,
                     mime_type, byte_size, sha256_checksum, uploaded_by_user_id, uploaded_by_prime_id, created_at)
                 VALUES
                    (:doc_id, :school_id, 1, :driver, :storage_key, :orig_name,
                     :mime_type, :byte_size, :sha256, :user_id, :prime_id, NOW(6))'
            );
            $insVer->execute([
                ':doc_id' => $documentId,
                ':school_id' => $schoolId,
                ':driver' => $writeStorage->driverName(),
                ':storage_key' => $storageKey,
                ':orig_name' => $staged['filename'],
                ':mime_type' => $staged['mime_type'],
                ':byte_size' => $staged['byte_size'],
                ':sha256' => $staged['sha256'],
                ':user_id' => $userId,
                ':prime_id' => $primeId,
            ]);
            $versionId = (int) $this->pdo->lastInsertId();

            $this->pdo->prepare('UPDATE dms_documents SET current_version_id = :version_id WHERE document_id = :doc_id')
                ->execute([':version_id' => $versionId, ':doc_id' => $documentId]);

            if ($entityType !== null && $entityId !== null) {
                $this->pdo->prepare(
                    'INSERT INTO dms_entity_links (school_id, document_id, entity_type, entity_id, created_by_prime_id, created_at)
                     VALUES (:school_id, :doc_id, :entity_type, :entity_id, :prime_id, NOW(6))'
                )->execute([
                    ':school_id' => $schoolId,
                    ':doc_id' => $documentId,
                    ':entity_type' => $entityType,
                    ':entity_id' => $entityId,
                    ':prime_id' => $primeId,
                ]);
            }

            $this->insertAuditLog($schoolId, $documentId, $versionId, $session, 'upload', [
                'version_number' => 1,
                'mime_type' => $staged['mime_type'],
                'byte_size' => $staged['byte_size'],
                'sha256' => $staged['sha256'],
            ]);

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            if ($storedKey !== null) {
                try {
                    $this->storageResolver->forSchoolWrite($schoolId)->delete($storedKey);
                } catch (Throwable) {
                }
            }
            throw $e;
        } finally {
            @unlink($staged['tmp_path']);
        }

        return $this->getDocument($session, $documentId, false);
    }

    /**
     * @return array<string, mixed>
     */
    public function getDocument(AuthenticatedSession $session, int $documentId, bool $recordViewAudit = true): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $row = $this->fetchDocumentRowOrFail($documentId, $schoolId);
        $links = $this->fetchLinksForDocuments($schoolId, [$documentId])[$documentId] ?? [];
        $viewerScope = $this->resolveViewerScope($role, $primeId, $schoolId, $session->activeStudentId);

        $this->assertCanViewDocument($row, $links, $session, $viewerScope);

        if ($recordViewAudit) {
            $this->insertAuditLog(
                $schoolId,
                $documentId,
                $row['current_version_id'] !== null ? (int) $row['current_version_id'] : null,
                $session,
                'view',
                [
                    'title' => (string) $row['title'],
                    'visibility_scope' => (string) $row['visibility_scope'],
                    'read_audit' => $role === 'trustee',
                ]
            );
        }

        return [
            'document' => $this->buildDocumentDetail($row, $links, $schoolId, $documentId),
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateDocument(AuthenticatedSession $session, int $documentId, array $body): array
    {
        $this->requireDmsWriter($session);
        $schoolId = $session->requireSchoolId();

        $row = $this->fetchDocumentRowOrFail($documentId, $schoolId);
        $this->assertCanModifyDocument($row, $session);

        /** @var list<string> $updates */
        $updates = [];
        $params = [':doc_id' => $documentId, ':school_id' => $schoolId];
        $changed = [];
        $errors = [];

        if (array_key_exists('title', $body)) {
            $title = is_string($body['title']) ? trim($body['title']) : '';
            if ($title === '' || strlen($title) > 255) {
                $errors['title'] = 'title must be 1..255 characters';
            } else {
                $updates[] = 'title = :title';
                $params[':title'] = $title;
                $changed['title'] = $title;
            }
        }
        if (array_key_exists('description', $body)) {
            $desc = $body['description'] === null ? null : (is_string($body['description']) ? trim($body['description']) : null);
            if ($body['description'] !== null && $desc === null) {
                $errors['description'] = 'description must be a string or null';
            } elseif ($desc !== null && strlen($desc) > 1000) {
                $errors['description'] = 'description must be at most 1000 characters';
            } else {
                $updates[] = 'description = :description';
                $params[':description'] = ($desc === '') ? null : $desc;
                $changed['description'] = $params[':description'];
            }
        }
        if (array_key_exists('category', $body)) {
            $cat = is_string($body['category']) ? trim($body['category']) : '';
            if ($cat === '' || strlen($cat) > 64) {
                $errors['category'] = 'category must be 1..64 characters';
            } else {
                $updates[] = 'category = :category';
                $params[':category'] = $cat;
                $changed['category'] = $cat;
            }
        }
        if (array_key_exists('visibility_scope', $body)) {
            $vis = is_string($body['visibility_scope']) ? trim($body['visibility_scope']) : '';
            if (!in_array($vis, self::VALID_VISIBILITY_SCOPES, true)) {
                $errors['visibility_scope'] = 'Invalid visibility_scope';
            } else {
                $this->assertCanUseVisibilityScope($session, $vis);
                $updates[] = 'visibility_scope = :visibility';
                $params[':visibility'] = $vis;
                $changed['visibility_scope'] = $vis;
            }
        }
        if (array_key_exists('expires_at', $body)) {
            if ($body['expires_at'] === null || $body['expires_at'] === '') {
                $updates[] = 'expires_at = NULL';
                $changed['expires_at'] = null;
            } elseif (!is_string($body['expires_at']) || !$this->isValidDate(trim($body['expires_at']))) {
                $errors['expires_at'] = 'expires_at must be YYYY-MM-DD or null';
            } else {
                $exp = trim($body['expires_at']);
                $updates[] = 'expires_at = :expires_at';
                $params[':expires_at'] = $exp;
                $changed['expires_at'] = $exp;
            }
        }
        if (array_key_exists('reminder_days_before', $body)) {
            $rd = $this->toPositiveInt($body['reminder_days_before']);
            if ($rd === null) {
                $errors['reminder_days_before'] = 'reminder_days_before must be a positive integer';
            } else {
                $updates[] = 'reminder_days_before = :rem_days';
                $params[':rem_days'] = $rd;
                $changed['reminder_days_before'] = $rd;
            }
        }
        if (array_key_exists('folder_id', $body)) {
            if ($body['folder_id'] === null) {
                $updates[] = 'folder_id = NULL';
                $changed['folder_id'] = null;
            } else {
                $folderId = $this->toPositiveInt($body['folder_id']);
                if ($folderId === null) {
                    $errors['folder_id'] = 'folder_id must be a positive integer or null';
                } else {
                    $targetFolder = $this->assertFolderInSchool($folderId, $schoolId);
                    $this->assertCanUseVisibilityScope($session, (string) $targetFolder['visibility_scope']);
                    $updates[] = 'folder_id = :folder_id';
                    $params[':folder_id'] = $folderId;
                    $changed['folder_id'] = $folderId;
                }
            }
        }

        $hasClassField = array_key_exists('school_class_id', $body);
        $hasDivField = array_key_exists('school_div_id', $body);
        $requestedClassId = null;
        $requestedDiv = null;

        if ($hasClassField) {
            if ($body['school_class_id'] === null) {
                $updates[] = 'school_class_id = NULL';
                $changed['school_class_id'] = null;
            } else {
                $classId = $this->toPositiveInt($body['school_class_id']);
                if ($classId === null) {
                    $errors['school_class_id'] = 'school_class_id must be a positive integer or null';
                } else {
                    $this->assertClassInSchool($classId, $schoolId);
                    $requestedClassId = $classId;
                    $updates[] = 'school_class_id = :class_id';
                    $params[':class_id'] = $classId;
                    $changed['school_class_id'] = $classId;
                }
            }
        }
        if ($hasDivField) {
            if ($body['school_div_id'] === null) {
                $updates[] = 'school_div_id = NULL';
                $changed['school_div_id'] = null;
            } else {
                $divId = $this->toPositiveInt($body['school_div_id']);
                if ($divId === null) {
                    $errors['school_div_id'] = 'school_div_id must be a positive integer or null';
                } else {
                    $requestedDiv = $this->authService->assertDivisionInSchool($divId, $schoolId);
                    $updates[] = 'school_div_id = :div_id';
                    $params[':div_id'] = $divId;
                    $changed['school_div_id'] = $divId;
                    if (!$hasClassField) {
                        $updates[] = 'school_class_id = :inferred_class_id';
                        $params[':inferred_class_id'] = $requestedDiv['school_class_id'];
                    }
                }
            }
        }

        if ($requestedDiv !== null && $hasClassField) {
            if ($requestedClassId === null) {
                $errors['school_class_id'] = 'school_class_id cannot be null when school_div_id is set';
            } elseif ($requestedClassId !== $requestedDiv['school_class_id']) {
                $errors['school_div_id'] = 'school_div_id does not belong to school_class_id';
            }
        } elseif ($requestedClassId !== null && !$hasDivField && $row['school_div_id'] !== null) {
            $existingDiv = $this->authService->assertDivisionInSchool((int) $row['school_div_id'], $schoolId);
            if ($requestedClassId !== $existingDiv['school_class_id']) {
                $errors['school_div_id'] = 'Existing school_div_id does not belong to requested school_class_id';
            }
        }

        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        if ($updates !== []) {
            $sql = 'UPDATE dms_documents SET ' . implode(', ', $updates) . ', updated_at = NOW(6) WHERE document_id = :doc_id AND school_id = :school_id';
            $this->pdo->prepare($sql)->execute($params);

            $this->insertAuditLog(
                $schoolId,
                $documentId,
                $row['current_version_id'] !== null ? (int) $row['current_version_id'] : null,
                $session,
                'update_meta',
                $changed
            );
        }

        return $this->getDocument($session, $documentId, false);
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteDocument(AuthenticatedSession $session, int $documentId): array
    {
        $this->requireDmsWriter($session);
        $schoolId = $session->requireSchoolId();

        $row = $this->fetchDocumentRowOrFail($documentId, $schoolId);
        $this->assertCanModifyDocument($row, $session);

        $this->pdo->beginTransaction();
        try {
            $stmt = $this->pdo->prepare(
                'UPDATE dms_documents SET is_deleted = 1, deleted_at = NOW(6), updated_at = NOW(6)
                 WHERE document_id = :doc_id AND school_id = :school_id AND is_deleted = 0'
            );
            $stmt->execute([':doc_id' => $documentId, ':school_id' => $schoolId]);

            $this->insertAuditLog(
                $schoolId,
                $documentId,
                $row['current_version_id'] !== null ? (int) $row['current_version_id'] : null,
                $session,
                'delete',
                ['title' => (string) $row['title']]
            );
            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'deleted' => true,
            'document_id' => $documentId,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function addVersion(AuthenticatedSession $session, int $documentId, UploadedFileInterface $file): array
    {
        $this->requireDmsWriter($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $row = $this->fetchDocumentRowOrFail($documentId, $schoolId);
        $this->assertCanModifyDocument($row, $session);

        $staged = $this->stageAndInspectUpload($file, $schoolId);
        try {
            $this->assertStorageQuotaAvailable($schoolId, $staged['byte_size']);
        } catch (Throwable $quotaErr) {
            if (is_file($staged['tmp_path'])) {
                @unlink($staged['tmp_path']);
            }
            throw $quotaErr;
        }
        $storedKey = null;

        try {
            $this->pdo->beginTransaction();

            $lockStmt = $this->pdo->prepare(
                'SELECT version_count FROM dms_documents WHERE document_id = :doc_id AND school_id = :school_id AND is_deleted = 0 FOR UPDATE'
            );
            $lockStmt->execute([':doc_id' => $documentId, ':school_id' => $schoolId]);
            $currentCount = $lockStmt->fetchColumn();
            if ($currentCount === false) {
                throw new NotFoundException('Document not found');
            }

            $nextVersion = ((int) $currentCount) + 1;
            $storageKey = $this->buildStorageKey($schoolId, $documentId, $nextVersion, $staged['ext']);

            $writeStorage = $this->storageResolver->forSchoolWrite($schoolId);
            $readStream = fopen($staged['tmp_path'], 'rb');
            if (!is_resource($readStream)) {
                throw new RuntimeException('Failed to open staged upload file');
            }
            try {
                $writeStorage->putStream($storageKey, $readStream, $staged['byte_size'], $staged['mime_type']);
            } finally {
                fclose($readStream);
            }
            $storedKey = $storageKey;

            $insVer = $this->pdo->prepare(
                'INSERT INTO dms_document_versions
                    (document_id, school_id, version_number, storage_driver, storage_key, original_filename,
                     mime_type, byte_size, sha256_checksum, uploaded_by_user_id, uploaded_by_prime_id, created_at)
                 VALUES
                    (:doc_id, :school_id, :ver_num, :driver, :storage_key, :orig_name,
                     :mime_type, :byte_size, :sha256, :user_id, :prime_id, NOW(6))'
            );
            $insVer->execute([
                ':doc_id' => $documentId,
                ':school_id' => $schoolId,
                ':ver_num' => $nextVersion,
                ':driver' => $writeStorage->driverName(),
                ':storage_key' => $storageKey,
                ':orig_name' => $staged['filename'],
                ':mime_type' => $staged['mime_type'],
                ':byte_size' => $staged['byte_size'],
                ':sha256' => $staged['sha256'],
                ':user_id' => $session->userId,
                ':prime_id' => $primeId,
            ]);
            $versionId = (int) $this->pdo->lastInsertId();

            $this->pdo->prepare(
                'UPDATE dms_documents
                 SET current_version_id = :version_id, version_count = :ver_num, updated_at = NOW(6)
                 WHERE document_id = :doc_id AND school_id = :school_id'
            )->execute([
                ':version_id' => $versionId,
                ':ver_num' => $nextVersion,
                ':doc_id' => $documentId,
                ':school_id' => $schoolId,
            ]);

            $this->insertAuditLog($schoolId, $documentId, $versionId, $session, 'new_version', [
                'version_number' => $nextVersion,
                'mime_type' => $staged['mime_type'],
                'byte_size' => $staged['byte_size'],
                'sha256' => $staged['sha256'],
            ]);

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            if ($storedKey !== null) {
                try {
                    $this->storageResolver->forSchoolWrite($schoolId)->delete($storedKey);
                } catch (Throwable) {
                }
            }
            throw $e;
        } finally {
            @unlink($staged['tmp_path']);
        }

        $detailPayload = $this->getDocument($session, $documentId, false);
        $versions = $detailPayload['document']['versions'];
        $createdVersion = null;
        foreach ($versions as $ver) {
            if ((int) $ver['version_id'] === $versionId) {
                $createdVersion = $ver;
                break;
            }
        }

        return [
            'document' => $detailPayload['document'],
            'version' => $createdVersion,
        ];
    }

    /**
     * @return array{
     *   stream: resource,
     *   mime_type: string,
     *   byte_size: int,
     *   filename: string,
     *   sha256: string
     * }
     */
    public function openDownloadStream(AuthenticatedSession $session, int $documentId, ?int $versionId, string $auditAction = 'download'): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $row = $this->fetchDocumentRowOrFail($documentId, $schoolId);
        $links = $this->fetchLinksForDocuments($schoolId, [$documentId])[$documentId] ?? [];
        $viewerScope = $this->resolveViewerScope($role, $primeId, $schoolId, $session->activeStudentId);
        $this->assertCanViewDocument($row, $links, $session, $viewerScope);

        $targetVersionId = $versionId ?? ($row['current_version_id'] !== null ? (int) $row['current_version_id'] : null);
        if ($targetVersionId === null) {
            throw new NotFoundException('No version available for document');
        }

        $stmt = $this->pdo->prepare(
            'SELECT version_id, storage_driver, storage_key, original_filename, mime_type, byte_size, sha256_checksum
             FROM dms_document_versions
             WHERE version_id = :ver_id AND document_id = :doc_id AND school_id = :school_id
             LIMIT 1'
        );
        $stmt->execute([
            ':ver_id' => $targetVersionId,
            ':doc_id' => $documentId,
            ':school_id' => $schoolId,
        ]);
        $ver = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($ver)) {
            throw new NotFoundException('Document version not found');
        }

        $readStorage = $this->storageResolver->forVersionRead($schoolId, (string) ($ver['storage_driver'] ?? ''));
        $stream = $readStorage->getStream((string) $ver['storage_key']);

        $this->insertAuditLog($schoolId, $documentId, (int) $ver['version_id'], $session, $auditAction, [
            'version_id' => (int) $ver['version_id'],
            'filename' => (string) $ver['original_filename'],
            'read_audit' => $role === 'trustee',
        ]);

        return [
            'stream' => $stream,
            'mime_type' => (string) $ver['mime_type'],
            'byte_size' => (int) $ver['byte_size'],
            'filename' => $this->sanitizeFilename((string) $ver['original_filename']),
            'sha256' => (string) $ver['sha256_checksum'],
        ];
    }

    /**
     * Pillar 2 — 5-minute presigned URL for inline preview / large (>5 MB) streaming.
     *
     * @return array<string, mixed>
     */
    public function presignDocument(AuthenticatedSession $session, int $documentId, ?int $versionId): array
    {
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $row = $this->fetchDocumentRowOrFail($documentId, $schoolId);
        $links = $this->fetchLinksForDocuments($schoolId, [$documentId])[$documentId] ?? [];
        $viewerScope = $this->resolveViewerScope($role, $primeId, $schoolId, $session->activeStudentId);
        $this->assertCanViewDocument($row, $links, $session, $viewerScope);

        $targetVersionId = $versionId ?? ($row['current_version_id'] !== null ? (int) $row['current_version_id'] : null);
        if ($targetVersionId === null) {
            throw new NotFoundException('No version available for document');
        }

        $stmt = $this->pdo->prepare(
            'SELECT version_id, storage_driver, storage_key, original_filename, mime_type, byte_size
             FROM dms_document_versions
             WHERE version_id = :ver_id AND document_id = :doc_id AND school_id = :school_id
             LIMIT 1'
        );
        $stmt->execute([':ver_id' => $targetVersionId, ':doc_id' => $documentId, ':school_id' => $schoolId]);
        $ver = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($ver)) {
            throw new NotFoundException('Document version not found');
        }

        $secret = $this->config->requireAuthSecret();
        $ttl = 300;
        $exp = time() + $ttl;
        $tokenPayload = "{$schoolId}:{$documentId}:{$targetVersionId}:{$exp}";
        $sig = hash_hmac('sha256', $tokenPayload, $secret);
        $presignToken = base64_encode("{$tokenPayload}:{$sig}");
        $inlinePreviewPath = "/api/v1/dms/documents/{$documentId}/preview?presign_token=" . rawurlencode($presignToken);

        $directUrl = $inlinePreviewPath;

        $this->insertAuditLog($schoolId, $documentId, $targetVersionId, $session, 'presign', [
            'expires_in_seconds' => $ttl,
            'byte_size' => (int) $ver['byte_size'],
        ]);

        return [
            'document_id' => $documentId,
            'version_id' => $targetVersionId,
            'mime_type' => (string) $ver['mime_type'],
            'byte_size' => (int) $ver['byte_size'],
            'expires_in_seconds' => $ttl,
            'expires_at' => (new DateTimeImmutable("@{$exp}", new DateTimeZone('UTC')))->format(DateTimeImmutable::ATOM),
            'presign_token' => $presignToken,
            'preview_path' => $inlinePreviewPath,
            'url' => $directUrl,
        ];
    }

    /**
     * Opens an inline preview stream verified strictly by a 5-minute HMAC presign_token.
     *
     * @return array{stream: resource, mime_type: string, byte_size: int, filename: string, sha256: string}
     */
    public function openPresignedPreviewStream(int $documentId, string $presignToken): array
    {
        $secret = $this->config->requireAuthSecret();
        $decoded = base64_decode($presignToken, true);
        if (!is_string($decoded)) {
            throw new UnauthorizedException('invalid_presign_token', 'Invalid presign token');
        }
        $parts = explode(':', $decoded);
        if (count($parts) !== 5) {
            throw new UnauthorizedException('invalid_presign_token', 'Malformed presign token');
        }
        [$sidStr, $didStr, $vidStr, $expStr, $sig] = $parts;
        if (!ctype_digit($sidStr) || !ctype_digit($didStr) || !ctype_digit($vidStr) || !ctype_digit($expStr)) {
            throw new UnauthorizedException('invalid_presign_token', 'Malformed presign token claims');
        }
        $expected = hash_hmac('sha256', "{$sidStr}:{$didStr}:{$vidStr}:{$expStr}", $secret);
        if (!hash_equals($expected, $sig)) {
            throw new UnauthorizedException('invalid_presign_token', 'Invalid presign token signature');
        }
        if ((int) $didStr !== $documentId) {
            throw new ForbiddenException('forbidden_role', 'Presign token does not match requested document');
        }
        if ((int) $expStr < time()) {
            throw new UnauthorizedException('presign_token_expired', 'Presign token has expired');
        }

        $schoolId = (int) $sidStr;
        $versionId = (int) $vidStr;

        $this->fetchDocumentRowOrFail($documentId, $schoolId);
        $stmt = $this->pdo->prepare(
            'SELECT version_id, storage_driver, storage_key, original_filename, mime_type, byte_size, sha256_checksum
             FROM dms_document_versions
             WHERE version_id = :ver_id AND document_id = :doc_id AND school_id = :school_id
             LIMIT 1'
        );
        $stmt->execute([':ver_id' => $versionId, ':doc_id' => $documentId, ':school_id' => $schoolId]);
        $ver = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($ver)) {
            throw new NotFoundException('Document version not found');
        }

        $readStorage = $this->storageResolver->forVersionRead($schoolId, (string) ($ver['storage_driver'] ?? ''));
        return [
            'stream' => $readStorage->getStream((string) $ver['storage_key']),
            'mime_type' => (string) $ver['mime_type'],
            'byte_size' => (int) $ver['byte_size'],
            'filename' => $this->sanitizeFilename((string) $ver['original_filename']),
            'sha256' => (string) $ver['sha256_checksum'],
        ];
    }

    // =========================================================================
    // Pillar 4 — Checklists, Verification Queue, Verify/Reject & Custody Vault
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function listRequirements(AuthenticatedSession $session, ?string $targetRole, ?int $schoolClassId, ?string $departmentScope): array
    {
        $schoolId = $session->requireSchoolId();
        $session->requireRole();

        if ($targetRole !== null && !in_array($targetRole, self::VALID_REQUIREMENT_ROLES, true)) {
            throw new ValidationException(['target_role' => 'Invalid target_role']);
        }

        $sql = 'SELECT requirement_id, school_id, target_role, school_class_id, department_scope,
                       title, category, is_mandatory, requires_expiry, requires_physical_original,
                       created_by_prime_id, created_at, updated_at
                FROM dms_requirements
                WHERE school_id = :sid AND is_deleted = 0';
        $params = [':sid' => $schoolId];

        if ($targetRole !== null) {
            $sql .= ' AND target_role = :trole';
            $params[':trole'] = $targetRole;
        }
        if ($schoolClassId !== null) {
            $sql .= ' AND (school_class_id = :cid OR school_class_id IS NULL)';
            $params[':cid'] = $schoolClassId;
        }
        if ($departmentScope !== null) {
            $sql .= ' AND department_scope = :dscope';
            $params[':dscope'] = $departmentScope;
        }
        $sql .= ' ORDER BY requirement_id ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $items = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $scope = (string) $r['department_scope'];
            if ($session->activeRole === 'staff' && in_array($scope, self::DEPARTMENT_SCOPES, true) && !$this->canAccessDepartmentScope($session, $scope)) {
                continue;
            }
            $items[] = $this->mapRequirementRow($r);
        }

        return [
            'school_id' => $schoolId,
            'requirements' => $items,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createRequirement(AuthenticatedSession $session, array $body): array
    {
        $this->requireBackOfficeOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $targetRole = is_string($body['target_role'] ?? null) ? strtolower(trim($body['target_role'])) : '';
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $category = is_string($body['category'] ?? null) && trim($body['category']) !== '' ? trim($body['category']) : 'compliance';
        $deptScope = is_string($body['department_scope'] ?? null) && trim($body['department_scope']) !== ''
            ? trim($body['department_scope'])
            : ($session->activeRole === 'staff' && $session->departmentScope !== null ? $session->departmentScope : 'admissions_office');
        $classId = $this->toPositiveInt($body['school_class_id'] ?? null);
        $isMandatory = array_key_exists('is_mandatory', $body) ? (!empty($body['is_mandatory']) ? 1 : 0) : 1;
        $requiresExpiry = !empty($body['requires_expiry']) ? 1 : 0;
        $requiresOriginal = !empty($body['requires_physical_original']) ? 1 : 0;

        $errors = [];
        if (!in_array($targetRole, self::VALID_REQUIREMENT_ROLES, true)) {
            $errors['target_role'] = 'Invalid target_role';
        }
        if ($title === '' || strlen($title) > 255) {
            $errors['title'] = 'title must be 1..255 characters';
        }
        if (!in_array($deptScope, self::VALID_VISIBILITY_SCOPES, true)) {
            $errors['department_scope'] = 'Invalid department_scope';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        $this->assertCanUseVisibilityScope($session, $deptScope);
        if ($classId !== null) {
            $this->assertClassInSchool($classId, $schoolId);
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO dms_requirements
                (school_id, target_role, school_class_id, department_scope, title, category,
                 is_mandatory, requires_expiry, requires_physical_original, is_deleted, created_by_prime_id, created_at, updated_at)
             VALUES
                (:sid, :trole, :cid, :dscope, :title, :cat, :mand, :exp, :orig, 0, :pid, NOW(6), NOW(6))'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':trole', $targetRole, PDO::PARAM_STR);
        $ins->bindValue(':cid', $classId, $classId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':dscope', $deptScope, PDO::PARAM_STR);
        $ins->bindValue(':title', $title, PDO::PARAM_STR);
        $ins->bindValue(':cat', $category, PDO::PARAM_STR);
        $ins->bindValue(':mand', $isMandatory, PDO::PARAM_INT);
        $ins->bindValue(':exp', $requiresExpiry, PDO::PARAM_INT);
        $ins->bindValue(':orig', $requiresOriginal, PDO::PARAM_INT);
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->execute();

        $reqId = (int) $this->pdo->lastInsertId();
        $row = $this->assertRequirementInSchool($reqId, $schoolId);

        return ['requirement' => $this->mapRequirementRow($row)];
    }

    /**
     * @return array<string, mixed>
     */
    public function getVerificationQueue(AuthenticatedSession $session): array
    {
        $this->requireBackOfficeOrAdmin($session, true);
        $schoolId = $session->requireSchoolId();

        $pendingList = $this->listDocuments($session, null, null, null, null, null, false, 'pending_review');
        $reqsList = $this->listRequirements($session, null, null, null)['requirements'];

        $submittedStmt = $this->pdo->prepare(
            'SELECT requirement_id, owner_entity_type, owner_entity_id, verification_status
             FROM dms_documents
             WHERE school_id = :sid AND is_deleted = 0 AND requirement_id IS NOT NULL
               AND verification_status IN ("pending_review", "verified")'
        );
        $submittedStmt->execute([':sid' => $schoolId]);
        $covered = [];
        foreach ($submittedStmt->fetchAll(PDO::FETCH_ASSOC) as $s) {
            if ($s['owner_entity_type'] !== null && $s['owner_entity_id'] !== null) {
                $covered[(int) $s['requirement_id'] . ':' . $s['owner_entity_type'] . ':' . (int) $s['owner_entity_id']] = true;
            }
        }

        $studentsStmt = $this->pdo->prepare(
            'SELECT student_id, school_class_id, TRIM(CONCAT_WS(" ", student_first_name, NULLIF(student_middle_name, ""), student_last_name)) AS full_name
             FROM prime_students WHERE school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL) ORDER BY student_id ASC'
        );
        $studentsStmt->execute([':sid' => $schoolId]);
        $students = $studentsStmt->fetchAll(PDO::FETCH_ASSOC);

        $missing = [];
        foreach ($reqsList as $req) {
            if (!$req['is_mandatory']) {
                continue;
            }
            if ($req['target_role'] === 'student') {
                foreach ($students as $st) {
                    if ($req['school_class_id'] !== null && (int) $st['school_class_id'] !== (int) $req['school_class_id']) {
                        continue;
                    }
                    $sid = (int) $st['student_id'];
                    $key = $req['requirement_id'] . ':student:' . $sid;
                    if (!isset($covered[$key])) {
                        $missing[] = [
                            'requirement_id' => $req['requirement_id'],
                            'requirement_title' => $req['title'],
                            'department_scope' => $req['department_scope'],
                            'entity_type' => 'student',
                            'entity_id' => $sid,
                            'entity_name' => trim((string) $st['full_name']),
                        ];
                    }
                }
            }
        }

        return [
            'school_id' => $schoolId,
            'pending_count' => count($pendingList['documents']),
            'missing_count' => count($missing),
            'pending_documents' => $pendingList['documents'],
            'missing_requirements' => $missing,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function verifyDocument(AuthenticatedSession $session, int $documentId, array $body): array
    {
        $this->requireBackOfficeOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $row = $this->fetchDocumentRowOrFail($documentId, $schoolId);
        $this->assertCanUseVisibilityScope($session, (string) $row['visibility_scope']);

        $status = is_string($body['status'] ?? null) ? strtolower(trim($body['status'])) : '';
        $rejectionReason = is_string($body['rejection_reason'] ?? null) && trim($body['rejection_reason']) !== ''
            ? trim($body['rejection_reason'])
            : null;
        $sendReminder = !empty($body['send_reminder_notice']);

        $errors = [];
        if (!in_array($status, ['verified', 'rejected'], true)) {
            $errors['status'] = 'status must be verified or rejected';
        }
        if ($status === 'rejected' && $rejectionReason === null) {
            $errors['rejection_reason'] = 'rejection_reason is required when rejecting a document';
        }
        if ($rejectionReason !== null && strlen($rejectionReason) > 500) {
            $errors['rejection_reason'] = 'rejection_reason must be at most 500 characters';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        $reminderNoticeId = null;

        $this->pdo->beginTransaction();
        try {
            $upd = $this->pdo->prepare(
                'UPDATE dms_documents
                 SET verification_status = :st,
                     verified_by_prime_id = :pid,
                     verified_at = NOW(6),
                     rejection_reason = :reason,
                     updated_at = NOW(6)
                 WHERE document_id = :id AND school_id = :sid'
            );
            $upd->bindValue(':st', $status, PDO::PARAM_STR);
            $upd->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $upd->bindValue(':reason', $status === 'rejected' ? $rejectionReason : null, $status === 'rejected' ? PDO::PARAM_STR : PDO::PARAM_NULL);
            $upd->bindValue(':id', $documentId, PDO::PARAM_INT);
            $upd->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $upd->execute();

            if ($sendReminder) {
                $noticeTitle = $status === 'rejected'
                    ? ('Document Re-submission Needed: ' . substr((string) $row['title'], 0, 180))
                    : ('Document Verified: ' . substr((string) $row['title'], 0, 200));
                $noticeDesc = $status === 'rejected'
                    ? substr('Please upload a clear replacement document. Note: ' . ($rejectionReason ?? ''), 0, 480)
                    : substr('Your submitted document "' . (string) $row['title'] . '" has been verified by the school office.', 0, 480);

                $insN = $this->pdo->prepare(
                    'INSERT INTO notify
                        (school_id, title, description, notify_has_image, notify_sent_date, notify_expiry_date,
                         notify_sent, is_deleted, is_expired, notify_type, notify_created_by_user_prime_id,
                         notify_created_by_user_sub_account_type, date_created, date_modified)
                     VALUES
                        (:sid, :title, :desc, 0, NOW(6), DATE_ADD(NOW(6), INTERVAL 14 DAY),
                         1, 0, 0, "guardians", :pid, :role, NOW(6), NOW(6))'
                );
                $insN->execute([
                    ':sid' => $schoolId,
                    ':title' => $noticeTitle,
                    ':desc' => $noticeDesc,
                    ':pid' => $primeId,
                    ':role' => $role,
                ]);
                $reminderNoticeId = (int) $this->pdo->lastInsertId();

                $this->pdo->prepare('INSERT INTO notify_guardians (notify_id) VALUES (:nid)')
                    ->execute([':nid' => $reminderNoticeId]);
                $this->pdo->prepare(
                    'INSERT INTO notify_individual (notify_id, individual_user_prime_id, individual_user_sub_account_type)
                     VALUES (:nid, :tpid, :trole)'
                )->execute([
                    ':nid' => $reminderNoticeId,
                    ':tpid' => (int) $row['created_by_prime_id'],
                    ':trole' => (string) $row['created_by_role'],
                ]);
            }

            $this->insertAuditLog(
                $schoolId,
                $documentId,
                $row['current_version_id'] !== null ? (int) $row['current_version_id'] : null,
                $session,
                $status === 'verified' ? 'verify' : 'reject',
                [
                    'verification_status' => $status,
                    'rejection_reason' => $rejectionReason,
                    'reminder_notice_id' => $reminderNoticeId,
                ]
            );

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        $docPayload = $this->getDocument($session, $documentId, false);
        $docPayload['reminder_notice_id'] = $reminderNoticeId;
        return $docPayload;
    }

    /**
     * @return array<string, mixed>
     */
    public function listCustody(AuthenticatedSession $session, ?string $status, ?string $ownerEntityType, ?int $ownerEntityId): array
    {
        $this->requireCustodyAccess($session, true);
        $schoolId = $session->requireSchoolId();

        if ($status !== null && !in_array($status, ['held_in_vault', 'returned', 'lost_reported'], true)) {
            throw new ValidationException(['custody_status' => 'Invalid custody_status']);
        }

        $sql = 'SELECT custody_id, school_id, document_id, owner_entity_type, owner_entity_id,
                       item_title, custody_status, vault_rack_code, received_by_prime_id, received_at,
                       returned_to_name, returned_by_prime_id, returned_at, notes, created_at, updated_at
                FROM dms_physical_custody
                WHERE school_id = :sid';
        $params = [':sid' => $schoolId];

        if ($status !== null) {
            $sql .= ' AND custody_status = :st';
            $params[':st'] = $status;
        }
        if ($ownerEntityType !== null) {
            $sql .= ' AND owner_entity_type = :etype';
            $params[':etype'] = $ownerEntityType;
        }
        if ($ownerEntityId !== null) {
            $sql .= ' AND owner_entity_id = :eid';
            $params[':eid'] = $ownerEntityId;
        }
        $sql .= ' ORDER BY custody_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $items = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $items[] = $this->mapCustodyRow($r);
        }

        return [
            'school_id' => $schoolId,
            'custody_records' => $items,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createCustody(AuthenticatedSession $session, array $body): array
    {
        $this->requireCustodyAccess($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $ownerType = is_string($body['owner_entity_type'] ?? null) ? trim($body['owner_entity_type']) : '';
        $ownerId = $this->toPositiveInt($body['owner_entity_id'] ?? null);
        $docId = $this->toPositiveInt($body['document_id'] ?? null);
        $itemTitle = is_string($body['item_title'] ?? null) ? trim($body['item_title']) : '';
        $rackCode = is_string($body['vault_rack_code'] ?? null) ? trim($body['vault_rack_code']) : '';
        $notes = is_string($body['notes'] ?? null) && trim($body['notes']) !== '' ? trim($body['notes']) : null;

        $errors = [];
        if (!in_array($ownerType, self::VALID_ENTITY_TYPES, true)) {
            $errors['owner_entity_type'] = 'Invalid owner_entity_type';
        }
        if ($ownerId === null) {
            $errors['owner_entity_id'] = 'owner_entity_id must be a positive integer';
        }
        if ($itemTitle === '' || strlen($itemTitle) > 255) {
            $errors['item_title'] = 'item_title must be 1..255 characters';
        }
        if ($rackCode === '' || strlen($rackCode) > 64) {
            $errors['vault_rack_code'] = 'vault_rack_code must be 1..64 characters';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $ownerId */
        $this->assertEntityBelongsToSchool($ownerType, $ownerId, $schoolId);
        if ($docId !== null) {
            $this->fetchDocumentRowOrFail($docId, $schoolId);
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO dms_physical_custody
                (school_id, document_id, owner_entity_type, owner_entity_id, item_title, custody_status,
                 vault_rack_code, received_by_prime_id, received_at, notes, created_at, updated_at)
             VALUES
                (:sid, :did, :otype, :oid, :title, "held_in_vault", :rack, :pid, NOW(6), :notes, NOW(6), NOW(6))'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':did', $docId, $docId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':otype', $ownerType, PDO::PARAM_STR);
        $ins->bindValue(':oid', $ownerId, PDO::PARAM_INT);
        $ins->bindValue(':title', $itemTitle, PDO::PARAM_STR);
        $ins->bindValue(':rack', $rackCode, PDO::PARAM_STR);
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':notes', $notes, $notes === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->execute();

        $custodyId = (int) $this->pdo->lastInsertId();
        if ($docId !== null) {
            $this->insertAuditLog($schoolId, $docId, null, $session, 'custody_update', [
                'custody_id' => $custodyId,
                'custody_status' => 'held_in_vault',
                'vault_rack_code' => $rackCode,
            ]);
        }

        return ['custody' => $this->fetchCustodyOrFail($schoolId, $custodyId)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateCustody(AuthenticatedSession $session, int $custodyId, array $body): array
    {
        $this->requireCustodyAccess($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $existing = $this->fetchCustodyOrFail($schoolId, $custodyId);

        $status = isset($body['custody_status']) && is_string($body['custody_status'])
            ? trim($body['custody_status'])
            : (string) $existing['custody_status'];
        if (!in_array($status, ['held_in_vault', 'returned', 'lost_reported'], true)) {
            throw new ValidationException(['custody_status' => 'custody_status must be held_in_vault, returned, or lost_reported']);
        }
        $rackCode = isset($body['vault_rack_code']) && is_string($body['vault_rack_code']) && trim($body['vault_rack_code']) !== ''
            ? trim($body['vault_rack_code'])
            : (string) $existing['vault_rack_code'];
        $returnedTo = isset($body['returned_to_name']) && is_string($body['returned_to_name']) && trim($body['returned_to_name']) !== ''
            ? trim($body['returned_to_name'])
            : (is_string($existing['returned_to_name'] ?? null) ? $existing['returned_to_name'] : null);
        $notes = array_key_exists('notes', $body)
            ? (is_string($body['notes']) && trim($body['notes']) !== '' ? trim($body['notes']) : null)
            : (is_string($existing['notes'] ?? null) ? $existing['notes'] : null);

        if ($status === 'returned' && ($returnedTo === null || $returnedTo === '')) {
            throw new ValidationException(['returned_to_name' => 'returned_to_name is required when marking physical original as returned']);
        }

        $isReturningNow = ($status === 'returned');
        $upd = $this->pdo->prepare(
            'UPDATE dms_physical_custody
             SET custody_status = :st,
                 vault_rack_code = :rack,
                 returned_to_name = :rname,
                 returned_by_prime_id = :rby,
                 returned_at = CASE WHEN :is_ret = 1 THEN COALESCE(returned_at, NOW(6)) ELSE returned_at END,
                 notes = :notes,
                 updated_at = NOW(6)
             WHERE custody_id = :id AND school_id = :sid'
        );
        $upd->bindValue(':st', $status, PDO::PARAM_STR);
        $upd->bindValue(':rack', $rackCode, PDO::PARAM_STR);
        $upd->bindValue(':rname', $returnedTo, $returnedTo === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $upd->bindValue(':rby', $isReturningNow ? $primeId : null, $isReturningNow ? PDO::PARAM_INT : PDO::PARAM_NULL);
        $upd->bindValue(':is_ret', $isReturningNow ? 1 : 0, PDO::PARAM_INT);
        $upd->bindValue(':notes', $notes, $notes === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $upd->bindValue(':id', $custodyId, PDO::PARAM_INT);
        $upd->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $upd->execute();

        if ($existing['document_id'] !== null) {
            $this->insertAuditLog($schoolId, (int) $existing['document_id'], null, $session, 'custody_update', [
                'custody_id' => $custodyId,
                'custody_status' => $status,
                'returned_to_name' => $returnedTo,
            ]);
        }

        return ['custody' => $this->fetchCustodyOrFail($schoolId, $custodyId)];
    }

    // =========================================================================
    // Pillar 5 — Statutory Inward / Outward "Dak" Dispatch Register
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function listDispatch(AuthenticatedSession $session, ?string $direction, ?string $status, ?string $academicYear): array
    {
        $this->requireBackOfficeOrAdmin($session, true);
        $schoolId = $session->requireSchoolId();

        if ($direction !== null && !in_array($direction, ['inward', 'outward'], true)) {
            throw new ValidationException(['direction' => 'direction must be inward or outward']);
        }
        if ($status !== null && !in_array($status, ['logged', 'action_pending', 'completed', 'dispatched'], true)) {
            throw new ValidationException(['status' => 'Invalid dispatch status']);
        }

        $sql = 'SELECT dispatch_id, school_id, direction, academic_year, sequence_number, serial_code,
                       category, subject, counterparty_name, counterparty_ref, document_id,
                       assigned_to_prime_id, due_date, status, created_by_prime_id, created_at, updated_at
                FROM dms_dispatch_register
                WHERE school_id = :sid';
        $params = [':sid' => $schoolId];

        if ($direction !== null) {
            $sql .= ' AND direction = :dir';
            $params[':dir'] = $direction;
        }
        if ($status !== null) {
            $sql .= ' AND status = :st';
            $params[':st'] = $status;
        }
        if ($academicYear !== null) {
            $sql .= ' AND academic_year = :ay';
            $params[':ay'] = $academicYear;
        }
        $sql .= ' ORDER BY dispatch_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $entries = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $entries[] = $this->mapDispatchRow($r);
        }

        return [
            'school_id' => $schoolId,
            'dispatch_entries' => $entries,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createDispatch(AuthenticatedSession $session, array $body): array
    {
        $this->requireBackOfficeOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $direction = is_string($body['direction'] ?? null) ? strtolower(trim($body['direction'])) : '';
        $academicYear = is_string($body['academic_year'] ?? null) && trim($body['academic_year']) !== ''
            ? trim($body['academic_year'])
            : '2026-27';
        $category = is_string($body['category'] ?? null) && trim($body['category']) !== ''
            ? trim($body['category'])
            : 'general';
        $subject = is_string($body['subject'] ?? null) ? trim($body['subject']) : '';
        $counterparty = is_string($body['counterparty_name'] ?? null) ? trim($body['counterparty_name']) : '';
        $counterpartyRef = is_string($body['counterparty_ref'] ?? null) && trim($body['counterparty_ref']) !== ''
            ? trim($body['counterparty_ref'])
            : null;
        $docId = $this->toPositiveInt($body['document_id'] ?? null);
        $assignedTo = $this->toPositiveInt($body['assigned_to_prime_id'] ?? null);
        $dueDate = is_string($body['due_date'] ?? null) && trim($body['due_date']) !== '' ? trim($body['due_date']) : null;
        $status = is_string($body['status'] ?? null) && trim($body['status']) !== ''
            ? trim($body['status'])
            : ($direction === 'outward' ? 'dispatched' : 'logged');

        $errors = [];
        if (!in_array($direction, ['inward', 'outward'], true)) {
            $errors['direction'] = 'direction must be inward or outward';
        }
        if (preg_match('/^[0-9]{4}-[0-9]{2,4}$/', $academicYear) !== 1) {
            $errors['academic_year'] = 'academic_year must match YYYY-YY (e.g. 2026-27)';
        }
        if ($subject === '' || strlen($subject) > 255) {
            $errors['subject'] = 'subject must be 1..255 characters';
        }
        if ($counterparty === '' || strlen($counterparty) > 255) {
            $errors['counterparty_name'] = 'counterparty_name must be 1..255 characters';
        }
        if ($dueDate !== null && !$this->isValidDate($dueDate)) {
            $errors['due_date'] = 'due_date must be YYYY-MM-DD';
        }
        if (!in_array($status, ['logged', 'action_pending', 'completed', 'dispatched'], true)) {
            $errors['status'] = 'Invalid dispatch status';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        if ($docId !== null) {
            $this->fetchDocumentRowOrFail($docId, $schoolId);
        }
        if ($assignedTo !== null) {
            $this->assertEntityBelongsToSchool('staff', $assignedTo, $schoolId);
        }

        $this->pdo->beginTransaction();
        try {
            $dispatchId = $this->insertAtomicDispatchEntry(
                schoolId: $schoolId,
                direction: $direction,
                academicYear: $academicYear,
                category: $category,
                subject: $subject,
                counterpartyName: $counterparty,
                counterpartyRef: $counterpartyRef,
                documentId: $docId,
                assignedToPrimeId: $assignedTo,
                dueDate: $dueDate,
                status: $status,
                createdByPrimeId: $primeId
            );

            if ($docId !== null) {
                $this->insertAuditLog($schoolId, $docId, null, $session, 'dispatch_log', [
                    'dispatch_id' => $dispatchId,
                    'direction' => $direction,
                ]);
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return ['dispatch' => $this->fetchDispatchOrFail($schoolId, $dispatchId)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateDispatch(AuthenticatedSession $session, int $dispatchId, array $body): array
    {
        $this->requireBackOfficeOrAdmin($session);
        $schoolId = $session->requireSchoolId();

        $this->fetchDispatchOrFail($schoolId, $dispatchId);

        $updates = ['updated_at = NOW(6)'];
        $params = [':id' => $dispatchId, ':sid' => $schoolId];

        if (isset($body['status']) && is_string($body['status'])) {
            $st = trim($body['status']);
            if (!in_array($st, ['logged', 'action_pending', 'completed', 'dispatched'], true)) {
                throw new ValidationException(['status' => 'Invalid dispatch status']);
            }
            $updates[] = 'status = :st';
            $params[':st'] = $st;
        }
        if (isset($body['subject']) && is_string($body['subject']) && trim($body['subject']) !== '') {
            $updates[] = 'subject = :subj';
            $params[':subj'] = trim($body['subject']);
        }
        if (array_key_exists('assigned_to_prime_id', $body)) {
            $assigned = $body['assigned_to_prime_id'] === null ? null : $this->toPositiveInt($body['assigned_to_prime_id']);
            if ($assigned !== null) {
                $this->assertEntityBelongsToSchool('staff', $assigned, $schoolId);
            }
            $updates[] = 'assigned_to_prime_id = :assigned';
            $params[':assigned'] = $assigned;
        }
        if (array_key_exists('due_date', $body)) {
            if ($body['due_date'] === null || $body['due_date'] === '') {
                $updates[] = 'due_date = NULL';
            } elseif (!is_string($body['due_date']) || !$this->isValidDate(trim($body['due_date']))) {
                throw new ValidationException(['due_date' => 'due_date must be YYYY-MM-DD or null']);
            } else {
                $updates[] = 'due_date = :due';
                $params[':due'] = trim($body['due_date']);
            }
        }
        if (array_key_exists('document_id', $body)) {
            $did = $body['document_id'] === null ? null : $this->toPositiveInt($body['document_id']);
            if ($did !== null) {
                $this->fetchDocumentRowOrFail($did, $schoolId);
            }
            $updates[] = 'document_id = :did';
            $params[':did'] = $did;
        }

        $this->pdo->prepare('UPDATE dms_dispatch_register SET ' . implode(', ', $updates) . ' WHERE dispatch_id = :id AND school_id = :sid')
            ->execute($params);

        return ['dispatch' => $this->fetchDispatchOrFail($schoolId, $dispatchId)];
    }

    // =========================================================================
    // Pillar 6 — 1-Click Certificate, HR Letter & Voucher Generator + Public QR Verify
    // =========================================================================

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function generateOfficialRecord(AuthenticatedSession $session, array $body): array
    {
        $this->requireBackOfficeOrAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();

        $templateType = is_string($body['template_type'] ?? null) ? strtolower(trim($body['template_type'])) : '';
        if (!isset(self::GENERATOR_TEMPLATES[$templateType])) {
            throw new ValidationException([
                'template_type' => 'template_type must be one of: ' . implode(', ', array_keys(self::GENERATOR_TEMPLATES)),
            ]);
        }

        $tplMeta = self::GENERATOR_TEMPLATES[$templateType];
        $requiredDeptScope = $tplMeta['scope'];
        $this->assertCanUseVisibilityScope($session, $requiredDeptScope);

        $targetEntityType = is_string($body['target_entity_type'] ?? null) && trim($body['target_entity_type']) !== ''
            ? strtolower(trim($body['target_entity_type']))
            : $tplMeta['default_entity'];
        $targetEntityId = $this->toPositiveInt($body['target_entity_id'] ?? ($body['student_id'] ?? ($body['staff_prime_id'] ?? ($body['cash_flow_id'] ?? null))));
        $academicYear = is_string($body['academic_year'] ?? null) && trim($body['academic_year']) !== ''
            ? trim($body['academic_year'])
            : '2026-27';
        $folderId = $this->toPositiveInt($body['folder_id'] ?? null);
        $customNotes = is_string($body['notes'] ?? null) && trim($body['notes']) !== '' ? trim($body['notes']) : null;

        if (!in_array($targetEntityType, self::VALID_ENTITY_TYPES, true)) {
            throw new ValidationException(['target_entity_type' => 'Invalid target_entity_type']);
        }
        if ($targetEntityId === null) {
            throw new ValidationException(['target_entity_id' => 'target_entity_id is required']);
        }
        $this->assertEntityBelongsToSchool($targetEntityType, $targetEntityId, $schoolId);
        if ($folderId !== null) {
            $this->assertFolderInSchool($folderId, $schoolId);
        }

        $schoolInfo = $this->fetchSchoolHeaderInfo($schoolId);
        $entitySummary = $this->describeTargetEntity($schoolId, $targetEntityType, $targetEntityId);
        $hpcSummary = ($templateType === 'nep_holistic_progress_card' && $targetEntityType === 'student')
            ? $this->buildNepHolisticProgressCard($schoolId, $targetEntityId, $academicYear)
            : null;

        $storedKey = null;
        $this->pdo->beginTransaction();
        try {
            $lock = $this->pdo->prepare('SELECT school_id FROM prime_schools WHERE school_id = :sid FOR UPDATE');
            $lock->execute([':sid' => $schoolId]);

            $prevStmt = $this->pdo->prepare(
                'SELECT COALESCE(MAX(issuance_number), 0)
                 FROM dms_generated_records
                 WHERE school_id = :sid
                   AND template_type = :tpl
                   AND target_entity_type = :etype
                   AND target_entity_id = :eid'
            );
            $prevStmt->execute([
                ':sid' => $schoolId,
                ':tpl' => $templateType,
                ':etype' => $targetEntityType,
                ':eid' => $targetEntityId,
            ]);
            $issuanceNumber = ((int) $prevStmt->fetchColumn()) + 1;
            $isDuplicateCopy = ($templateType === 'transfer_certificate' && $issuanceNumber > 1) || !empty($body['force_duplicate']);
            $copyBadge = $isDuplicateCopy ? "DUPLICATE COPY #{$issuanceNumber}" : 'ORIGINAL';

            $globalSeqStmt = $this->pdo->prepare(
                'SELECT COUNT(*) FROM dms_generated_records WHERE school_id = :sid AND template_type = :tpl'
            );
            $globalSeqStmt->execute([':sid' => $schoolId, ':tpl' => $templateType]);
            $tplSeq = ((int) $globalSeqStmt->fetchColumn()) + 1;

            $tplCode = strtoupper(substr(preg_replace('/[^A-Za-z0-9]/', '', $templateType) ?: 'DOC', 0, 6));
            $serialCode = sprintf('AYA-S%d-%s-%s-%04d', $schoolId, $tplCode, $academicYear, $tplSeq);
            if ($isDuplicateCopy) {
                $serialCode .= "-DUP{$issuanceNumber}";
            }

            $verificationToken = bin2hex(random_bytes(16));
            $verificationUrl = $this->config->publicBaseUrl . "/api/v1/dms/verify/{$verificationToken}";
            $issuedDisplay = (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format('Y-m-d H:i:s \U\T\C');

            $bodyLines = $this->buildGeneratedBodyLines(
                templateType: $templateType,
                documentTitle: $tplMeta['title'],
                schoolName: $schoolInfo['title'],
                academicYear: $academicYear,
                copyBadge: $copyBadge,
                entitySummary: $entitySummary,
                customNotes: $customNotes,
                hpcSummary: $hpcSummary
            );

            $pdfBytes = PdfDocumentWriter::renderOfficialRecord(
                schoolName: $schoolInfo['title'],
                schoolAddress: $schoolInfo['address'],
                documentTitle: $tplMeta['title'],
                copyBadge: $copyBadge,
                serialCode: $serialCode,
                issuedAtDisplay: $issuedDisplay,
                bodyLines: $bodyLines,
                verificationUrl: $verificationUrl,
                verificationToken: $verificationToken
            );

            $byteSize = strlen($pdfBytes);
            $sha256 = hash('sha256', $pdfBytes);

            // Visibility: student-targeted certificates are visible to both Admissions/Accounts AND the linked student/guardian;
            // HR/Cashflow records keep their confidential department scope.
            $docVisibility = ($targetEntityType === 'student' && $requiredDeptScope !== 'hr_confidential')
                ? 'student'
                : $requiredDeptScope;

            $docTitle = $tplMeta['title'] . ' - ' . $entitySummary['label'] . ($isDuplicateCopy ? " ({$copyBadge})" : '');

            $insDoc = $this->pdo->prepare(
                'INSERT INTO dms_documents
                    (school_id, folder_id, school_class_id, school_div_id, title, description, category, visibility_scope,
                     owner_entity_type, owner_entity_id, verification_status, verified_by_prime_id, verified_at,
                     current_version_id, version_count, created_by_user_id, created_by_prime_id, created_by_role,
                     is_deleted, created_at, updated_at)
                 VALUES
                    (:sid, :fid, :cid, :did, :title, :desc, :cat, :vis,
                     :otype, :oid, "verified", :vby, NOW(6),
                     NULL, 1, :uid, :pid, :role,
                     0, NOW(6), NOW(6))'
            );
            $insDoc->bindValue(':sid', $schoolId, PDO::PARAM_INT);
            $insDoc->bindValue(':fid', $folderId, $folderId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insDoc->bindValue(':cid', $entitySummary['school_class_id'], $entitySummary['school_class_id'] === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insDoc->bindValue(':did', $entitySummary['school_div_id'], $entitySummary['school_div_id'] === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insDoc->bindValue(':title', substr($docTitle, 0, 255), PDO::PARAM_STR);
            $insDoc->bindValue(':desc', "Auto-generated {$copyBadge} ({$serialCode})", PDO::PARAM_STR);
            $insDoc->bindValue(':cat', $templateType, PDO::PARAM_STR);
            $insDoc->bindValue(':vis', $docVisibility, PDO::PARAM_STR);
            $insDoc->bindValue(':otype', $targetEntityType, PDO::PARAM_STR);
            $insDoc->bindValue(':oid', $targetEntityId, PDO::PARAM_INT);
            $insDoc->bindValue(':vby', $primeId, PDO::PARAM_INT);
            $insDoc->bindValue(':uid', $session->userId, PDO::PARAM_INT);
            $insDoc->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $insDoc->bindValue(':role', $role, PDO::PARAM_STR);
            $insDoc->execute();
            $documentId = (int) $this->pdo->lastInsertId();

            $writeStorage = $this->storageResolver->forSchoolWrite($schoolId);
            $storageKey = $this->buildStorageKey($schoolId, $documentId, 1, 'pdf');
            $memStream = fopen('php://temp', 'w+b');
            if (!is_resource($memStream)) {
                throw new RuntimeException('Failed to allocate temporary PDF stream');
            }
            try {
                fwrite($memStream, $pdfBytes);
                rewind($memStream);
                $writeStorage->putStream($storageKey, $memStream, $byteSize, 'application/pdf');
            } finally {
                fclose($memStream);
            }
            $storedKey = $storageKey;

            $origFilename = strtolower(str_replace('_', '-', $templateType)) . '-' . strtolower(preg_replace('/[^A-Za-z0-9-]+/', '-', $serialCode) ?: 'record') . '.pdf';
            $insVer = $this->pdo->prepare(
                'INSERT INTO dms_document_versions
                    (document_id, school_id, version_number, storage_driver, storage_key, original_filename,
                     mime_type, byte_size, sha256_checksum, uploaded_by_user_id, uploaded_by_prime_id, created_at)
                 VALUES
                    (:did, :sid, 1, :drv, :skey, :fname, "application/pdf", :bsize, :sha, :uid, :pid, NOW(6))'
            );
            $insVer->execute([
                ':did' => $documentId,
                ':sid' => $schoolId,
                ':drv' => $writeStorage->driverName(),
                ':skey' => $storageKey,
                ':fname' => $origFilename,
                ':bsize' => $byteSize,
                ':sha' => $sha256,
                ':uid' => $session->userId,
                ':pid' => $primeId,
            ]);
            $versionId = (int) $this->pdo->lastInsertId();

            $this->pdo->prepare('UPDATE dms_documents SET current_version_id = :vid WHERE document_id = :did')
                ->execute([':vid' => $versionId, ':did' => $documentId]);

            $this->pdo->prepare(
                'INSERT INTO dms_entity_links (school_id, document_id, entity_type, entity_id, created_by_prime_id, created_at)
                 VALUES (:sid, :did, :etype, :eid, :pid, NOW(6))'
            )->execute([
                ':sid' => $schoolId,
                ':did' => $documentId,
                ':etype' => $targetEntityType,
                ':eid' => $targetEntityId,
                ':pid' => $primeId,
            ]);

            $dispatchId = $this->insertAtomicDispatchEntry(
                schoolId: $schoolId,
                direction: 'outward',
                academicYear: $academicYear,
                category: 'certificate_issued',
                subject: substr("{$tplMeta['title']} ({$copyBadge}) - {$serialCode}", 0, 255),
                counterpartyName: $entitySummary['label'],
                counterpartyRef: $serialCode,
                documentId: $documentId,
                assignedToPrimeId: null,
                dueDate: null,
                status: 'dispatched',
                createdByPrimeId: $primeId
            );

            $payloadSnapshot = [
                'academic_year' => $academicYear,
                'copy_label' => $copyBadge,
                'entity_label' => $entitySummary['label'],
                'notes' => $customNotes,
            ];

            $insGen = $this->pdo->prepare(
                'INSERT INTO dms_generated_records
                    (school_id, template_type, target_entity_type, target_entity_id, issuance_number,
                     is_duplicate_copy, serial_code, verification_token, document_id, dispatch_id,
                     payload_json, generated_by_prime_id, created_at)
                 VALUES
                    (:sid, :tpl, :etype, :eid, :inum, :dup, :scode, :vtok, :did, :dispid, :pjson, :pid, NOW(6))'
            );
            $insGen->execute([
                ':sid' => $schoolId,
                ':tpl' => $templateType,
                ':etype' => $targetEntityType,
                ':eid' => $targetEntityId,
                ':inum' => $issuanceNumber,
                ':dup' => $isDuplicateCopy ? 1 : 0,
                ':scode' => $serialCode,
                ':vtok' => $verificationToken,
                ':did' => $documentId,
                ':dispid' => $dispatchId,
                ':pjson' => json_encode($payloadSnapshot, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR),
                ':pid' => $primeId,
            ]);
            $generatedId = (int) $this->pdo->lastInsertId();

            $this->insertAuditLog($schoolId, $documentId, $versionId, $session, 'generate_record', [
                'generated_id' => $generatedId,
                'template_type' => $templateType,
                'serial_code' => $serialCode,
                'issuance_number' => $issuanceNumber,
                'copy_label' => $copyBadge,
                'dispatch_id' => $dispatchId,
            ]);

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            if ($storedKey !== null) {
                try {
                    $this->storageResolver->forSchoolWrite($schoolId)->delete($storedKey);
                } catch (Throwable) {
                }
            }
            throw $e;
        }

        $docDetail = $this->getDocument($session, $documentId, false)['document'];
        $dispatchDetail = $this->fetchDispatchOrFail($schoolId, $dispatchId);

        $response = [
            'generated_record' => [
                'generated_id' => $generatedId,
                'school_id' => $schoolId,
                'template_type' => $templateType,
                'template_title' => $tplMeta['title'],
                'target_entity_type' => $targetEntityType,
                'target_entity_id' => $targetEntityId,
                'issuance_number' => $issuanceNumber,
                'is_duplicate_copy' => $isDuplicateCopy,
                'copy_label' => $copyBadge,
                'serial_code' => $serialCode,
                'verification_token' => $verificationToken,
                'verification_url' => $verificationUrl,
                'document_id' => $documentId,
                'dispatch_id' => $dispatchId,
            ],
            'document' => $docDetail,
            'dispatch' => $dispatchDetail,
        ];
        if ($hpcSummary !== null) {
            $response['hpc_summary'] = $hpcSummary;
        }
        return $response;
    }

    /**
     * Public non-PII QR verification endpoint (`GET /api/v1/dms/verify/{verification_token}`).
     *
     * @return array<string, mixed>
     */
    public function verifyGeneratedTokenPublic(string $token): array
    {
        $clean = strtolower(trim($token));
        if (preg_match('/^[a-f0-9]{32}$/', $clean) !== 1) {
            throw new NotFoundException('Verification record not found');
        }

        $stmt = $this->pdo->prepare(
            'SELECT g.generated_id, g.school_id, g.template_type, g.issuance_number, g.is_duplicate_copy,
                    g.serial_code, g.created_at, d.is_deleted AS doc_deleted,
                    COALESCE(gs.title, CONCAT("School #", g.school_id)) AS school_name
             FROM dms_generated_records g
             INNER JOIN dms_documents d ON d.document_id = g.document_id
             INNER JOIN prime_schools ps ON ps.school_id = g.school_id
             LEFT JOIN guest_schools gs ON gs.guest_school_id = ps.guest_school_id
             WHERE g.verification_token = :tok
             LIMIT 1'
        );
        $stmt->execute([':tok' => $clean]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($row)) {
            throw new NotFoundException('Verification record not found');
        }

        $isRevoked = (int) ($row['doc_deleted'] ?? 0) === 1;
        $isDup = (int) $row['is_duplicate_copy'] === 1;
        $issuanceNum = (int) $row['issuance_number'];
        $tplType = (string) $row['template_type'];

        $copyLabel = $isDup ? "DUPLICATE COPY #{$issuanceNum}" : 'ORIGINAL';
        $tplTitle = self::GENERATOR_TEMPLATES[$tplType]['title'] ?? $tplType;

        return [
            'valid' => !$isRevoked,
            'revoked' => $isRevoked,
            'school_id' => (int) $row['school_id'],
            'school_name' => (string) $row['school_name'],
            'template_type' => $tplType,
            'template_title' => $tplTitle,
            'template_label' => $tplTitle,
            'serial_code' => (string) $row['serial_code'],
            'issuance_number' => $issuanceNum,
            'is_duplicate_copy' => $isDup,
            'copy_label' => $copyLabel,
            'copy_status' => $copyLabel,
            'issued_at' => $this->formatIsoUtc(is_string($row['created_at'] ?? null) ? $row['created_at'] : null),
        ];
    }

    // =========================================================================
    // Pillar 7 — Compliance & Expiry Radar (30 / 14 / 7-day + expired buckets)
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function listExpiringDocuments(AuthenticatedSession $session, int $withinDays = 30): array
    {
        $this->requireBackOfficeOrAdmin($session, true);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $role = $session->requireRole();
        $withinDays = max(1, min(365, $withinDays));

        $viewerScope = $this->resolveViewerScope($role, $primeId, $schoolId, $session->activeStudentId);

        $stmt = $this->pdo->prepare(
            'SELECT
                d.document_id, d.school_id, d.folder_id, d.school_class_id, d.school_div_id,
                d.title, d.description, d.category, d.visibility_scope,
                d.requirement_id, d.owner_entity_type, d.owner_entity_id,
                d.verification_status, d.verified_by_prime_id, d.verified_at, d.rejection_reason,
                d.expires_at, d.reminder_days_before,
                DATEDIFF(d.expires_at, CURDATE()) AS days_until_expiry,
                d.current_version_id, d.version_count, d.created_by_user_id, d.created_by_prime_id, d.created_by_role,
                d.created_at, d.updated_at,
                v.version_id AS cv_version_id, v.version_number AS cv_version_number,
                v.storage_driver AS cv_storage_driver, v.original_filename AS cv_original_filename,
                v.mime_type AS cv_mime_type, v.byte_size AS cv_byte_size,
                v.sha256_checksum AS cv_sha256_checksum, v.created_at AS cv_created_at
             FROM dms_documents d
             LEFT JOIN dms_document_versions v ON v.version_id = d.current_version_id
             WHERE d.school_id = :sid
               AND d.is_deleted = 0
               AND d.expires_at IS NOT NULL
               AND d.expires_at <= DATE_ADD(CURDATE(), INTERVAL :within_days DAY)
             ORDER BY d.expires_at ASC, d.document_id ASC'
        );
        $stmt->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $stmt->bindValue(':within_days', $withinDays, PDO::PARAM_INT);
        $stmt->execute();
        $rows = $stmt->fetchAll(PDO::FETCH_ASSOC);

        $docIds = array_map(static fn (array $r): int => (int) $r['document_id'], $rows);
        $linksByDoc = $this->fetchLinksForDocuments($schoolId, $docIds);

        $buckets = [
            'expired' => [],
            'critical_7d' => [],
            'warning_14d' => [],
            'upcoming_30d' => [],
        ];
        $items = [];

        foreach ($rows as $row) {
            $docId = (int) $row['document_id'];
            $docLinks = $linksByDoc[$docId] ?? [];
            if (!$this->canViewDocument($row, $docLinks, $session, $viewerScope)) {
                continue;
            }

            $daysLeft = (int) $row['days_until_expiry'];
            $urgency = match (true) {
                $daysLeft < 0 => 'expired',
                $daysLeft <= 7 => 'critical_7d',
                $daysLeft <= 14 => 'warning_14d',
                default => 'upcoming_30d',
            };

            $mapped = $this->mapDocumentSummary($row, $docLinks);
            $mapped['days_until_expiry'] = $daysLeft;
            $mapped['urgency_bucket'] = $urgency;

            $buckets[$urgency][] = $mapped;
            $items[] = $mapped;
        }

        return [
            'school_id' => $schoolId,
            'within_days' => $withinDays,
            'counts' => [
                'expired' => count($buckets['expired']),
                'critical_7d' => count($buckets['critical_7d']),
                'warning_14d' => count($buckets['warning_14d']),
                'upcoming_30d' => count($buckets['upcoming_30d']),
                'total' => count($items),
            ],
            'buckets' => $buckets,
            'documents' => $items,
            'items' => $items,
        ];
    }

    // =========================================================================
    // Pillar 8 — Polymorphic Entity Links (Academic + Back-Office Entities)
    // =========================================================================

    /**
     * @param array<string, mixed> $body
     * @return array{created: bool, payload: array<string, mixed>}
     */
    public function addLink(AuthenticatedSession $session, int $documentId, array $body): array
    {
        $this->requireDmsWriter($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $row = $this->fetchDocumentRowOrFail($documentId, $schoolId);
        $this->assertCanModifyDocument($row, $session);

        $entityType = is_string($body['entity_type'] ?? null) ? trim($body['entity_type']) : '';
        $entityId = $this->toPositiveInt($body['entity_id'] ?? null);

        $errors = [];
        if (!in_array($entityType, self::VALID_ENTITY_TYPES, true)) {
            $errors['entity_type'] = 'Invalid entity_type';
        }
        if ($entityId === null) {
            $errors['entity_id'] = 'entity_id must be a positive integer';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $entityId */
        $this->assertEntityBelongsToSchool($entityType, $entityId, $schoolId);

        $existingStmt = $this->pdo->prepare(
            'SELECT link_id, school_id, document_id, entity_type, entity_id, created_by_prime_id, created_at
             FROM dms_entity_links
             WHERE school_id = :school_id AND document_id = :doc_id AND entity_type = :entity_type AND entity_id = :entity_id
             LIMIT 1'
        );
        $existingStmt->execute([
            ':school_id' => $schoolId,
            ':doc_id' => $documentId,
            ':entity_type' => $entityType,
            ':entity_id' => $entityId,
        ]);
        $existing = $existingStmt->fetch(PDO::FETCH_ASSOC);
        if (is_array($existing)) {
            return [
                'created' => false,
                'payload' => ['link' => $this->mapLink($existing)],
            ];
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO dms_entity_links (school_id, document_id, entity_type, entity_id, created_by_prime_id, created_at)
             VALUES (:school_id, :doc_id, :entity_type, :entity_id, :prime_id, NOW(6))'
        );
        try {
            $ins->execute([
                ':school_id' => $schoolId,
                ':doc_id' => $documentId,
                ':entity_type' => $entityType,
                ':entity_id' => $entityId,
                ':prime_id' => $primeId,
            ]);
        } catch (PDOException $e) {
            $sqlState = $e->getCode();
            $mysqlErr = is_array($e->errorInfo) ? ($e->errorInfo[1] ?? null) : null;
            if ($sqlState === '23000' || $mysqlErr === 1062) {
                $existingStmt->execute([
                    ':school_id' => $schoolId,
                    ':doc_id' => $documentId,
                    ':entity_type' => $entityType,
                    ':entity_id' => $entityId,
                ]);
                $concurrent = $existingStmt->fetch(PDO::FETCH_ASSOC);
                if (is_array($concurrent)) {
                    return [
                        'created' => false,
                        'payload' => ['link' => $this->mapLink($concurrent)],
                    ];
                }
            }
            throw $e;
        }

        $this->insertAuditLog(
            $schoolId,
            $documentId,
            $row['current_version_id'] !== null ? (int) $row['current_version_id'] : null,
            $session,
            'link',
            ['entity_type' => $entityType, 'entity_id' => $entityId]
        );

        $existingStmt->execute([
            ':school_id' => $schoolId,
            ':doc_id' => $documentId,
            ':entity_type' => $entityType,
            ':entity_id' => $entityId,
        ]);
        $created = $existingStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($created)) {
            throw new RuntimeException('Failed to read created entity link');
        }

        return [
            'created' => true,
            'payload' => ['link' => $this->mapLink($created)],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function removeLink(AuthenticatedSession $session, int $documentId, int $linkId): array
    {
        $this->requireDmsWriter($session);
        $schoolId = $session->requireSchoolId();

        $row = $this->fetchDocumentRowOrFail($documentId, $schoolId);
        $this->assertCanModifyDocument($row, $session);

        $find = $this->pdo->prepare(
            'SELECT link_id, school_id, document_id, entity_type, entity_id
             FROM dms_entity_links
             WHERE link_id = :link_id AND document_id = :doc_id
             LIMIT 1'
        );
        $find->execute([':link_id' => $linkId, ':doc_id' => $documentId]);
        $link = $find->fetch(PDO::FETCH_ASSOC);
        if (!is_array($link)) {
            throw new NotFoundException('Document link not found');
        }
        if ((int) $link['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Document link belongs to another school');
        }

        $del = $this->pdo->prepare(
            'DELETE FROM dms_entity_links WHERE link_id = :link_id AND document_id = :doc_id AND school_id = :school_id'
        );
        $del->execute([
            ':link_id' => $linkId,
            ':doc_id' => $documentId,
            ':school_id' => $schoolId,
        ]);

        $this->insertAuditLog(
            $schoolId,
            $documentId,
            $row['current_version_id'] !== null ? (int) $row['current_version_id'] : null,
            $session,
            'unlink',
            ['link_id' => $linkId, 'entity_type' => (string) $link['entity_type'], 'entity_id' => (int) $link['entity_id']]
        );

        return [
            'deleted' => true,
            'link_id' => $linkId,
        ];
    }

    // =========================================================================
    // Pillar 3 — Department-Scoped Back-Office RBAC & Internal Helpers
    // =========================================================================

    private function requireDmsWriter(AuthenticatedSession $session): string
    {
        $role = $session->requireRole();
        if (in_array($role, ['principal', 'school_admin', 'main_admin', 'teacher'], true)) {
            return $role;
        }
        if ($role === 'staff' && in_array($session->activeSubRole, ['staff_type_a', 'staff_type_b', 'staff_type_c', 'staff_type_d'], true)) {
            return $role;
        }
        throw new ForbiddenException('forbidden_role', 'This action requires assigned staff, teacher, or school administrator privileges');
    }

    private function requireBackOfficeOrAdmin(AuthenticatedSession $session, bool $allowTrusteeReadAudit = false): string
    {
        $role = $session->requireRole();
        if (in_array($role, ['principal', 'school_admin', 'main_admin'], true)) {
            return $role;
        }
        if ($role === 'staff' && in_array($session->activeSubRole, ['staff_type_a', 'staff_type_b', 'staff_type_c', 'staff_type_d'], true)) {
            return $role;
        }
        if ($allowTrusteeReadAudit && $role === 'trustee') {
            return $role;
        }
        throw new ForbiddenException('forbidden_role', 'This action requires assigned back-office staff or school administrator privileges');
    }

    private function requireCustodyAccess(AuthenticatedSession $session, bool $allowTrusteeReadAudit = false): string
    {
        $role = $session->requireRole();
        if (in_array($role, ['principal', 'school_admin', 'main_admin'], true)) {
            return $role;
        }
        if ($role === 'staff' && $session->activeSubRole === 'staff_type_a') {
            return $role;
        }
        if ($allowTrusteeReadAudit && $role === 'trustee') {
            return $role;
        }
        throw new ForbiddenException('forbidden_department_scope', 'Physical custody register requires Registrar staff or school administrator privileges');
    }

    private function canAccessDepartmentScope(AuthenticatedSession $session, string $visibilityScope): bool
    {
        $role = $session->activeRole ?? '';
        if (in_array($role, ['principal', 'school_admin', 'main_admin', 'trustee'], true)) {
            return true;
        }

        if ($role === 'staff') {
            $sub = $session->activeSubRole ?? '';
            $allowed = match ($sub) {
                'staff_type_a' => ['school', 'staff', 'class', 'division', 'student', 'guardian', 'admissions_office'],
                'staff_type_b' => ['school', 'staff', 'hr_confidential'],
                'staff_type_c' => ['school', 'staff', 'accounts_finance'],
                'staff_type_d' => ['school', 'staff', 'operations_compliance'],
                default => [],
            };
            return in_array($visibilityScope, $allowed, true);
        }

        if ($role === 'teacher') {
            return in_array($visibilityScope, ['school', 'staff', 'class', 'division', 'student', 'guardian'], true);
        }

        return false;
    }

    private function assertCanUseVisibilityScope(AuthenticatedSession $session, string $visibilityScope): void
    {
        $role = $session->requireRole();
        if ($role === 'trustee') {
            throw new ForbiddenException('forbidden_role', 'Trustee accounts hold read-audit privileges only');
        }
        if (in_array($role, ['principal', 'school_admin', 'main_admin'], true)) {
            return;
        }
        if ($visibilityScope === 'private') {
            return;
        }
        if (!$this->canAccessDepartmentScope($session, $visibilityScope)) {
            throw new ForbiddenException(
                'forbidden_department_scope',
                "Your active department scope does not permit access to '{$visibilityScope}' vault records"
            );
        }
    }

    /**
     * @param array<string, mixed> $folderRow
     * @param array{class_ids: list<int>, div_ids: list<int>, student_ids: list<int>, all_linked_student_ids: list<int>} $scope
     */
    private function isFolderVisible(array $folderRow, AuthenticatedSession $session, array $scope): bool
    {
        $role = $session->activeRole ?? '';
        $primeId = $session->activePrimeId ?? 0;

        if (in_array($role, ['principal', 'school_admin', 'main_admin', 'trustee'], true)) {
            return true;
        }

        $vis = (string) $folderRow['visibility_scope'];
        if ($vis === 'private') {
            return (int) $folderRow['created_by_prime_id'] === $primeId;
        }
        if (in_array($vis, self::DEPARTMENT_SCOPES, true)) {
            return $this->canAccessDepartmentScope($session, $vis);
        }
        if ($role === 'staff') {
            return $this->canAccessDepartmentScope($session, $vis);
        }
        if ($role === 'teacher') {
            return true;
        }
        if ($vis === 'staff') {
            return false;
        }
        if ($vis === 'school') {
            return true;
        }
        if ($vis === 'class' && $folderRow['school_class_id'] !== null) {
            return in_array((int) $folderRow['school_class_id'], $scope['class_ids'], true);
        }
        if ($vis === 'division' && $folderRow['school_div_id'] !== null) {
            return in_array((int) $folderRow['school_div_id'], $scope['div_ids'], true);
        }
        if ($vis === 'student' || $vis === 'guardian') {
            if ($folderRow['school_div_id'] !== null) {
                return in_array((int) $folderRow['school_div_id'], $scope['div_ids'], true);
            }
            if ($folderRow['school_class_id'] !== null) {
                return in_array((int) $folderRow['school_class_id'], $scope['class_ids'], true);
            }
            return true;
        }
        return false;
    }

    /**
     * @param array<string, mixed> $row
     * @param list<array<string, mixed>> $links
     * @param array{class_ids: list<int>, div_ids: list<int>, student_ids: list<int>, all_linked_student_ids: list<int>} $scope
     */
    private function canViewDocument(array $row, array $links, AuthenticatedSession $session, array $scope): bool
    {
        $role = $session->activeRole ?? '';
        $primeId = $session->activePrimeId ?? 0;

        if (in_array($role, ['principal', 'school_admin', 'main_admin', 'trustee'], true)) {
            return true;
        }

        $vis = (string) $row['visibility_scope'];
        $cat = (string) ($row['category'] ?? '');
        if ($vis === 'private') {
            return (int) $row['created_by_prime_id'] === $primeId;
        }
        if (in_array($vis, self::DEPARTMENT_SCOPES, true)) {
            if ($vis === 'exam_confidential' && $role === 'teacher' && (int) $row['created_by_prime_id'] === $primeId) {
                return true;
            }
            if ($vis === 'hr_confidential' && $cat === 'payslip') {
                if (($row['owner_entity_type'] ?? null) === 'staff' && (int) ($row['owner_entity_id'] ?? 0) === $primeId) {
                    return true;
                }
                if ($role === 'staff' && $session->activeSubRole === 'staff_type_c') {
                    return true;
                }
            }
            if ($vis === 'accounts_finance' && $cat === 'fee_receipt' && in_array($role, ['student', 'junior_kids', 'guardian'], true)) {
                $allowedStudents = $role === 'guardian' ? $scope['all_linked_student_ids'] : $scope['student_ids'];
                if (($row['owner_entity_type'] ?? null) === 'student' && in_array((int) ($row['owner_entity_id'] ?? 0), $allowedStudents, true)) {
                    return true;
                }
                foreach ($links as $link) {
                    if ($link['entity_type'] === 'student' && in_array((int) $link['entity_id'], $allowedStudents, true)) {
                        return true;
                    }
                }
            }
            if ($cat === 'resume' && (int) ($row['created_by_user_id'] ?? 0) === $session->userId) {
                return true;
            }
            return $this->canAccessDepartmentScope($session, $vis);
        }
        if ($role === 'staff') {
            return $this->canAccessDepartmentScope($session, $vis);
        }
        if ($role === 'teacher') {
            return true;
        }
        if ($vis === 'staff') {
            return false;
        }
        if ($vis === 'school') {
            return true;
        }

        $linkedStudentIds = [];
        $linkedClassIds = [];
        $linkedDivIds = [];
        foreach ($links as $link) {
            if ($link['entity_type'] === 'student') {
                $linkedStudentIds[] = (int) $link['entity_id'];
            } elseif ($link['entity_type'] === 'class') {
                $linkedClassIds[] = (int) $link['entity_id'];
            } elseif ($link['entity_type'] === 'division') {
                $linkedDivIds[] = (int) $link['entity_id'];
            }
        }
        if ($row['school_class_id'] !== null) {
            $linkedClassIds[] = (int) $row['school_class_id'];
        }
        if ($row['school_div_id'] !== null) {
            $linkedDivIds[] = (int) $row['school_div_id'];
        }

        $allowedStudents = $role === 'guardian' ? $scope['all_linked_student_ids'] : $scope['student_ids'];
        if ($linkedStudentIds !== [] && array_intersect($linkedStudentIds, $allowedStudents) !== []) {
            return true;
        }

        if ($vis === 'student' || $vis === 'guardian') {
            if ($linkedStudentIds !== []) {
                return false;
            }
            if ($linkedDivIds !== [] && array_intersect($linkedDivIds, $scope['div_ids']) !== []) {
                return true;
            }
            if ($linkedClassIds !== [] && array_intersect($linkedClassIds, $scope['class_ids']) !== []) {
                return true;
            }
            return false;
        }

        if ($vis === 'division') {
            return array_intersect($linkedDivIds, $scope['div_ids']) !== [];
        }
        if ($vis === 'class') {
            return array_intersect($linkedClassIds, $scope['class_ids']) !== [];
        }

        return false;
    }

    /**
     * @param array<string, mixed> $row
     * @param list<array<string, mixed>> $links
     * @param array{class_ids: list<int>, div_ids: list<int>, student_ids: list<int>, all_linked_student_ids: list<int>} $scope
     */
    private function assertCanViewDocument(array $row, array $links, AuthenticatedSession $session, array $scope): void
    {
        if ($this->canViewDocument($row, $links, $session, $scope)) {
            return;
        }

        $role = $session->activeRole ?? '';
        $vis = (string) $row['visibility_scope'];

        if (in_array($role, ['staff', 'teacher'], true) && (in_array($vis, self::DEPARTMENT_SCOPES, true) || !$this->canAccessDepartmentScope($session, $vis))) {
            throw new ForbiddenException(
                'forbidden_department_scope',
                "Your active department scope does not permit access to '{$vis}' vault records"
            );
        }

        $hasStudentLinks = false;
        foreach ($links as $link) {
            if ($link['entity_type'] === 'student') {
                $hasStudentLinks = true;
                break;
            }
        }
        if ($role === 'guardian' && ($hasStudentLinks || in_array($vis, ['student', 'guardian', 'class', 'division'], true))) {
            throw new ForbiddenException('forbidden_child_link', 'Guardian is not linked to a student permitted for this document');
        }
        if (in_array($role, ['student', 'junior_kids'], true) && ($hasStudentLinks || in_array($vis, ['student', 'guardian', 'class', 'division'], true))) {
            throw new ForbiddenException('forbidden_child_link', 'Student does not have access to this document');
        }
        throw new ForbiddenException('forbidden_role', 'Insufficient permissions to access this document');
    }

    /**
     * @param array<string, mixed> $row
     */
    private function assertCanModifyDocument(array $row, AuthenticatedSession $session): void
    {
        $role = $session->requireRole();
        $primeId = $session->requirePrimeId();

        if ($role === 'trustee') {
            throw new ForbiddenException('forbidden_role', 'Trustee accounts hold read-audit privileges and cannot modify or delete documents');
        }
        if (in_array($role, ['principal', 'school_admin', 'main_admin'], true)) {
            return;
        }

        $vis = (string) $row['visibility_scope'];
        $creatorPrimeId = (int) $row['created_by_prime_id'];

        if ($vis === 'private') {
            if ($creatorPrimeId !== $primeId) {
                throw new ForbiddenException('forbidden_role', 'Only the owner or an administrator can modify a private document');
            }
            return;
        }

        if ($role === 'staff') {
            $this->assertCanUseVisibilityScope($session, $vis);
            return;
        }

        if ($role === 'teacher') {
            if (in_array($vis, self::DEPARTMENT_SCOPES, true)) {
                if ($vis === 'exam_confidential' && $creatorPrimeId === $primeId) {
                    return;
                }
                throw new ForbiddenException('forbidden_department_scope', 'Teacher cannot modify confidential department documents');
            }
            if ($creatorPrimeId !== $primeId) {
                throw new ForbiddenException('forbidden_role', 'Teachers can only modify, version, or delete documents they created');
            }
            return;
        }

        throw new ForbiddenException('forbidden_role', 'Insufficient permissions to modify this document');
    }

    /**
     * @param array<int, array<string, mixed>> $visibleById
     * @return array{0: int, 1: string, 2: list<array{folder_id: int, name: string}>}
     */
    private function computeFolderLineage(int $folderId, array $visibleById): array
    {
        $chain = [];
        $currId = $folderId;
        $visited = [];

        while (isset($visibleById[$currId]) && !isset($visited[$currId])) {
            $visited[$currId] = true;
            $row = $visibleById[$currId];
            array_unshift($chain, [
                'folder_id' => (int) $row['folder_id'],
                'name' => (string) $row['name'],
            ]);
            if ($row['parent_folder_id'] === null) {
                break;
            }
            $currId = (int) $row['parent_folder_id'];
        }

        $depth = max(0, count($chain) - 1);
        $names = array_map(static fn (array $c): string => $c['name'], $chain);
        $path = '/' . implode('/', $names);

        return [$depth, $path, $chain];
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapFolderWithLineage(int $schoolId, array $row): array
    {
        $allStmt = $this->pdo->prepare(
            'SELECT folder_id, parent_folder_id, name FROM dms_folders WHERE school_id = :sid AND is_deleted = 0'
        );
        $allStmt->execute([':sid' => $schoolId]);
        $byId = [];
        $childCount = 0;
        $fid = (int) $row['folder_id'];
        foreach ($allStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $id = (int) $r['folder_id'];
            $byId[$id] = $r;
            if ($r['parent_folder_id'] !== null && (int) $r['parent_folder_id'] === $fid) {
                $childCount++;
            }
        }
        $byId[$fid] ??= $row;
        [$depth, $path, $breadcrumbs] = $this->computeFolderLineage($fid, $byId);

        $mapped = $this->mapFolder($row);
        $mapped['depth'] = $depth;
        $mapped['path'] = $path;
        $mapped['breadcrumbs'] = $breadcrumbs;
        $mapped['child_count'] = $childCount;
        $mapped['children_count'] = $childCount;
        return $mapped;
    }

    private function assertNoFolderCycle(int $schoolId, int $movingFolderId, int $targetParentId): void
    {
        $stmt = $this->pdo->prepare('SELECT folder_id, parent_folder_id FROM dms_folders WHERE school_id = :sid AND is_deleted = 0');
        $stmt->execute([':sid' => $schoolId]);
        $parentMap = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $parentMap[(int) $r['folder_id']] = $r['parent_folder_id'] !== null ? (int) $r['parent_folder_id'] : null;
        }

        $cursor = $targetParentId;
        $seen = [];
        while ($cursor !== null && !isset($seen[$cursor])) {
            if ($cursor === $movingFolderId) {
                throw new ValidationException(['parent_folder_id' => 'Cannot move folder into one of its own descendants']);
            }
            $seen[$cursor] = true;
            $cursor = $parentMap[$cursor] ?? null;
        }
    }

    private function insertAtomicDispatchEntry(
        int $schoolId,
        string $direction,
        string $academicYear,
        string $category,
        string $subject,
        string $counterpartyName,
        ?string $counterpartyRef,
        ?int $documentId,
        ?int $assignedToPrimeId,
        ?string $dueDate,
        string $status,
        int $createdByPrimeId
    ): int {
        $lock = $this->pdo->prepare('SELECT school_id FROM prime_schools WHERE school_id = :sid FOR UPDATE');
        $lock->execute([':sid' => $schoolId]);
        if ($lock->fetchColumn() === false) {
            throw new NotFoundException('School not found');
        }

        $seqStmt = $this->pdo->prepare(
            'SELECT COALESCE(MAX(sequence_number), 0)
             FROM dms_dispatch_register
             WHERE school_id = :sid AND academic_year = :ay AND direction = :dir'
        );
        $seqStmt->execute([':sid' => $schoolId, ':ay' => $academicYear, ':dir' => $direction]);
        $nextSeq = ((int) $seqStmt->fetchColumn()) + 1;

        $dirTag = $direction === 'inward' ? 'IN' : 'OUT';
        $serialCode = sprintf('AYA/%s/%s/%04d', $academicYear, $dirTag, $nextSeq);

        $ins = $this->pdo->prepare(
            'INSERT INTO dms_dispatch_register
                (school_id, direction, academic_year, sequence_number, serial_code, category,
                 subject, counterparty_name, counterparty_ref, document_id, assigned_to_prime_id,
                 due_date, status, created_by_prime_id, created_at, updated_at)
             VALUES
                (:sid, :dir, :ay, :seq, :serial, :cat, :subj, :cp, :cpref, :did, :assigned, :due, :st, :pid, NOW(6), NOW(6))'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':dir', $direction, PDO::PARAM_STR);
        $ins->bindValue(':ay', $academicYear, PDO::PARAM_STR);
        $ins->bindValue(':seq', $nextSeq, PDO::PARAM_INT);
        $ins->bindValue(':serial', $serialCode, PDO::PARAM_STR);
        $ins->bindValue(':cat', $category, PDO::PARAM_STR);
        $ins->bindValue(':subj', $subject, PDO::PARAM_STR);
        $ins->bindValue(':cp', $counterpartyName, PDO::PARAM_STR);
        $ins->bindValue(':cpref', $counterpartyRef, $counterpartyRef === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':did', $documentId, $documentId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':assigned', $assignedToPrimeId, $assignedToPrimeId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':due', $dueDate, $dueDate === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':st', $status, PDO::PARAM_STR);
        $ins->bindValue(':pid', $createdByPrimeId, PDO::PARAM_INT);
        $ins->execute();

        return (int) $this->pdo->lastInsertId();
    }

    /**
     * @return array{title: string, address: string}
     */
    private function fetchSchoolHeaderInfo(int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT COALESCE(gs.title, CONCAT("Aya School #", ps.school_id)) AS title,
                    COALESCE(gs.address, "Official Campus Record") AS address
             FROM prime_schools ps
             LEFT JOIN guest_schools gs ON gs.guest_school_id = ps.guest_school_id
             WHERE ps.school_id = :sid LIMIT 1'
        );
        $stmt->execute([':sid' => $schoolId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        return [
            'title' => is_array($row) ? (string) $row['title'] : "Aya School #{$schoolId}",
            'address' => is_array($row) ? (string) $row['address'] : 'Official Campus Record',
        ];
    }

    /**
     * @return array{label: string, details: list<string>, school_class_id: ?int, school_div_id: ?int}
     */
    private function describeTargetEntity(int $schoolId, string $entityType, int $entityId): array
    {
        if ($entityType === 'student') {
            $stmt = $this->pdo->prepare(
                'SELECT ps.student_id, ps.school_student_reg_id, ps.roll_number, ps.school_class_id, ps.school_div_id,
                        ps.date_of_birth, sc.class_name, sd.div_name,
                        TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS full_name
                 FROM prime_students ps
                 LEFT JOIN school_class sc ON sc.school_class_id = ps.school_class_id
                 LEFT JOIN school_div sd ON sd.school_div_id = ps.school_div_id
                 WHERE ps.student_id = :id AND ps.school_id = :sid LIMIT 1'
            );
            $stmt->execute([':id' => $entityId, ':sid' => $schoolId]);
            $r = $stmt->fetch(PDO::FETCH_ASSOC);
            if (is_array($r)) {
                $name = trim((string) $r['full_name']) ?: "Student #{$entityId}";
                return [
                    'label' => $name,
                    'details' => [
                        "Student Name: {$name}",
                        'Registration ID: ' . (string) ($r['school_student_reg_id'] ?? "S-{$entityId}"),
                        'Class & Division: ' . trim(((string) ($r['class_name'] ?? '')) . ' ' . ((string) ($r['div_name'] ?? ''))),
                        'Roll Number: ' . ($r['roll_number'] !== null ? (string) $r['roll_number'] : 'N/A'),
                    ],
                    'school_class_id' => $r['school_class_id'] !== null ? (int) $r['school_class_id'] : null,
                    'school_div_id' => $r['school_div_id'] !== null ? (int) $r['school_div_id'] : null,
                ];
            }
        }

        if ($entityType === 'staff') {
            $stmt = $this->pdo->prepare(
                'SELECT pu.user_prime_id, TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS full_name,
                        pu.default_account_type
                 FROM prime_users pu
                 WHERE pu.user_prime_id = :id AND pu.school_id = :sid LIMIT 1'
            );
            $stmt->execute([':id' => $entityId, ':sid' => $schoolId]);
            $r = $stmt->fetch(PDO::FETCH_ASSOC);
            $name = is_array($r) && trim((string) $r['full_name']) !== '' ? trim((string) $r['full_name']) : "Staff #{$entityId}";
            return [
                'label' => $name,
                'details' => [
                    "Employee Name: {$name}",
                    "Employee Prime ID: {$entityId}",
                    'Designation: ' . (is_array($r) ? ucfirst((string) $r['default_account_type']) : 'Faculty / Staff'),
                ],
                'school_class_id' => null,
                'school_div_id' => null,
            ];
        }

        if ($entityType === 'cash_flow') {
            $stmt = $this->pdo->prepare(
                'SELECT cash_flow_id, title, type, amount, is_income FROM cash_flow WHERE cash_flow_id = :id AND school_id = :sid LIMIT 1'
            );
            $stmt->execute([':id' => $entityId, ':sid' => $schoolId]);
            $r = $stmt->fetch(PDO::FETCH_ASSOC);
            $label = is_array($r) ? (string) $r['title'] : "Cashflow Entry #{$entityId}";
            $amt = is_array($r) ? number_format((float) $r['amount'], 2) : '0.00';
            return [
                'label' => $label,
                'details' => [
                    "Voucher Ledger Entry: {$label} (#{$entityId})",
                    'Category: ' . (is_array($r) ? (string) $r['type'] : 'general'),
                    "Amount (INR): Rs. {$amt}",
                ],
                'school_class_id' => null,
                'school_div_id' => null,
            ];
        }

        return [
            'label' => ucfirst($entityType) . " #{$entityId}",
            'details' => ["Reference Entity: {$entityType} #{$entityId}"],
            'school_class_id' => null,
            'school_div_id' => null,
        ];
    }

    /**
     * @param array{label: string, details: list<string>, school_class_id: ?int, school_div_id: ?int} $entitySummary
     * @param array<string, mixed>|null $hpcSummary
     * @return list<string>
     */
    private function buildGeneratedBodyLines(
        string $templateType,
        string $documentTitle,
        string $schoolName,
        string $academicYear,
        string $copyBadge,
        array $entitySummary,
        ?string $customNotes,
        ?array $hpcSummary = null
    ): array {
        if ($templateType === 'nep_holistic_progress_card' && $hpcSummary !== null) {
            /** @var array<string, mixed> $idSec */
            $idSec = is_array($hpcSummary['identity'] ?? null) ? $hpcSummary['identity'] : [];
            /** @var array<string, mixed> $attSec */
            $attSec = is_array($hpcSummary['attendance'] ?? null) ? $hpcSummary['attendance'] : [];
            /** @var array<string, mixed> $schSec */
            $schSec = is_array($hpcSummary['scholastic'] ?? null) ? $hpcSummary['scholastic'] : [];
            /** @var array<string, mixed> $evalSec */
            $evalSec = is_array($hpcSummary['holistic_evaluations'] ?? null) ? $hpcSummary['holistic_evaluations'] : [];
            /** @var array<string, mixed> $coSec */
            $coSec = is_array($hpcSummary['cocurricular'] ?? null) ? $hpcSummary['cocurricular'] : [];

            $lines = [
                "NEP 2020 360-DEGREE HOLISTIC PROGRESS CARD (HPC) | Academic Year: {$academicYear}",
                '1. IDENTITY & NATIONAL REGISTRY',
                sprintf(
                    '   Student: %s | Class: %s | Roll No: %s',
                    (string) ($idSec['student_name'] ?? $entitySummary['label']),
                    (string) ($idSec['class_division'] ?? 'N/A'),
                    (string) ($idSec['roll_number'] ?? 'N/A')
                ),
                sprintf(
                    '   APAAR ID: %s | UDISE+ PEN: %s | Reg ID: %s',
                    (string) ($idSec['apaar_id'] ?? 'Not assigned'),
                    (string) ($idSec['udise_pen'] ?? 'Not assigned'),
                    (string) ($idSec['reg_id'] ?? 'N/A')
                ),
                '',
                '2. ATTENDANCE & REGULARITY',
                sprintf(
                    '   Present Days: %d / %d (%.1f%%)',
                    (int) ($attSec['present_days'] ?? 0),
                    (int) ($attSec['total_days'] ?? 0),
                    (float) ($attSec['percentage'] ?? 0.0)
                ),
                '',
                '3. SCHOLASTIC ACHIEVEMENT',
                sprintf(
                    '   Assessments Recorded: %d | Overall Avg: %.1f%%',
                    (int) ($schSec['exam_count'] ?? 0),
                    (float) ($schSec['average_percentage'] ?? 0.0)
                ),
            ];
            $subjects = is_array($schSec['subjects'] ?? null) ? $schSec['subjects'] : [];
            foreach (array_slice($subjects, 0, 6) as $sub) {
                if (is_array($sub)) {
                    $lines[] = sprintf(
                        '   - %s: %s / %s (%.1f%%)',
                        (string) ($sub['subject_title'] ?? 'Subject'),
                        (string) ($sub['obtained_score'] ?? 0),
                        (string) ($sub['max_score'] ?? 100),
                        (float) ($sub['percentage'] ?? 0.0)
                    );
                }
            }
            $lines[] = '';
            $lines[] = '4. 360-DEGREE 5-DIMENSION EVALUATIONS (OUT OF 5)';
            $lines[] = sprintf(
                '   Mastery: %.2f | Discipline: %.2f | Teamwork: %.2f | Comm: %.2f | Growth: %.2f',
                (float) ($evalSec['academics_mastery'] ?? 0.0),
                (float) ($evalSec['discipline_punctuality'] ?? 0.0),
                (float) ($evalSec['participation_teamwork'] ?? 0.0),
                (float) ($evalSec['communication'] ?? 0.0),
                (float) ($evalSec['initiative_growth'] ?? 0.0)
            );
            $lines[] = sprintf(
                '   Overall Holistic Score: %.2f / 5.00 (%d reviews)',
                (float) ($evalSec['overall_score'] ?? 0.0),
                (int) ($evalSec['evaluation_count'] ?? 0)
            );
            $strengths = is_array($evalSec['strengths_notes'] ?? null) ? $evalSec['strengths_notes'] : [];
            if ($strengths !== []) {
                $lines[] = '   Strengths: ' . substr(implode('; ', array_map('strval', $strengths)), 0, 140);
            }
            $improvements = is_array($evalSec['improvement_notes'] ?? null) ? $evalSec['improvement_notes'] : [];
            if ($improvements !== []) {
                $lines[] = '   Growth Focus: ' . substr(implode('; ', array_map('strval', $improvements)), 0, 140);
            }
            $lines[] = '';
            $lines[] = '5. CO-CURRICULAR, CLUBS & EVENTS';
            $clubs = is_array($coSec['clubs'] ?? null) ? $coSec['clubs'] : [];
            $events = is_array($coSec['events'] ?? null) ? $coSec['events'] : [];
            $lines[] = sprintf(
                '   Active Clubs: %d (%s)',
                count($clubs),
                $clubs !== [] ? substr(implode(', ', array_map('strval', $clubs)), 0, 90) : 'None recorded'
            );
            $lines[] = sprintf(
                '   School Events Attended: %d (%s)',
                count($events),
                $events !== [] ? substr(implode(', ', array_map('strval', $events)), 0, 90) : 'None recorded'
            );
            if ($customNotes !== null) {
                $lines[] = '';
                $lines[] = 'Remarks: ' . $customNotes;
            }
            return $lines;
        }

        $lines = [
            "Issuance Status: {$copyBadge}   |   Academic Year: {$academicYear}",
            '',
        ];
        foreach ($entitySummary['details'] as $d) {
            $lines[] = $d;
        }
        $lines[] = '';

        $narrative = match ($templateType) {
            'transfer_certificate' => "This is to certify that {$entitySummary['label']} was a bonafide enrolled student of {$schoolName} during academic year {$academicYear} and has cleared all statutory academic and library obligations for school transfer ({$copyBadge}).",
            'bonafide_certificate' => "This is to certify that {$entitySummary['label']} is a bonafide enrolled student of {$schoolName} for the academic session {$academicYear}.",
            'character_certificate' => "This is to certify that {$entitySummary['label']} has demonstrated exemplary conduct, discipline, and moral character at {$schoolName} during academic year {$academicYear}.",
            'admission_confirmation' => "We are pleased to confirm the official admission of {$entitySummary['label']} to {$schoolName} for the academic session {$academicYear}.",
            'fee_receipt' => "Received tuition and campus fees with thanks for {$entitySummary['label']} at {$schoolName} under academic session {$academicYear}.",
            'ngo_80g_donation_receipt' => "Received with gratitude a charitable contribution recorded under {$schoolName} (FY {$academicYear}). Eligible donors may claim tax deduction under Section 80G of the Income Tax Act, 1961, subject to valid registration details cited in Remarks.",
            'ngo_grant_utilization_cert' => "This Utilization Certificate (UC) certifies that grant/CSR funds disbursed to {$schoolName} for FY {$academicYear} have been utilized strictly for the approved charitable objectives and audited vouchers on record.",
            'ngo_beneficiary_enrollment' => "This certifies that {$entitySummary['label']} is officially registered under {$schoolName} outreach and welfare programs for {$academicYear}.",
            'ngo_volunteer_certificate' => "This certificate acknowledges the dedicated voluntary service and community contribution of {$entitySummary['label']} with {$schoolName} during {$academicYear}.",
            'ngo_board_resolution' => "Certified true copy of the Governing Body / Board of Trustees Resolution duly passed by {$schoolName} for FY {$academicYear} and recorded in the official minute register.",
            'ngo_expense_voucher' => "Approved program and field operational expenditure voucher recorded under {$schoolName} accounts for FY {$academicYear}.",
            'tuition_tax_80c' => "Certified annual tuition fee statement issued for Income Tax Section 80C deduction purposes for {$entitySummary['label']} ({$academicYear}).",
            'no_dues_certificate' => "Certified that {$entitySummary['label']} has zero pending fee, laboratory, or library dues with {$schoolName} as of date of issue.",
            'cashflow_voucher' => "Authorized school accounts disbursement / receipt voucher recorded in {$schoolName} monthly cashflow ledger ({$academicYear}).",
            'staff_offer_letter' => "We are pleased to extend an official appointment offer to {$entitySummary['label']} at {$schoolName} subject to school service norms.",
            'staff_confirmation_letter' => "Following successful completion of probation, {$entitySummary['label']} is hereby confirmed in regular service at {$schoolName}.",
            'staff_experience_letter' => "This is to certify the service record and relieving clearance of {$entitySummary['label']} at {$schoolName}.",
            'report_card' => "Official term academic progress and scholastic evaluation summary for {$entitySummary['label']} ({$academicYear}).",
            'hall_ticket' => "Official examination admit card authorizing {$entitySummary['label']} to appear for scheduled {$academicYear} assessments at {$schoolName}.",
            default => "{$documentTitle} issued by {$schoolName} for {$entitySummary['label']} ({$academicYear}).",
        };

        $lines[] = $narrative;
        if ($customNotes !== null) {
            $lines[] = '';
            $lines[] = 'Remarks: ' . $customNotes;
        }

        return $lines;
    }

    /**
     * Collect live school-scoped NEP 2020 360° Holistic Progress Card metrics for a student.
     *
     * @return array<string, mixed>
     */
    private function buildNepHolisticProgressCard(int $schoolId, int $studentId, string $academicYear): array
    {
        $stStmt = $this->pdo->prepare(
            'SELECT ps.student_id, ps.prime_id, ps.roll_number, ps.school_student_reg_id,
                    ps.date_of_birth, ps.student_sex, ps.apaar_id, ps.udise_pen,
                    sc.class_name, sd.div_name, pu.user_id,
                    TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS full_name
             FROM prime_students ps
             LEFT JOIN school_class sc ON sc.school_class_id = ps.school_class_id
             LEFT JOIN school_div sd ON sd.school_div_id = ps.school_div_id
             LEFT JOIN prime_users pu ON pu.user_prime_id = ps.prime_id
             WHERE ps.student_id = :stid AND ps.school_id = :sid
             LIMIT 1'
        );
        $stStmt->execute([':stid' => $studentId, ':sid' => $schoolId]);
        $st = $stStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($st)) {
            throw new NotFoundException('Student not found');
        }
        $studentPrimeId = (int) ($st['prime_id'] ?? 0);
        $studentUserId = $st['user_id'] !== null ? (int) $st['user_id'] : 0;
        $studentName = trim((string) ($st['full_name'] ?? '')) ?: "Student #{$studentId}";
        $classDiv = trim(((string) ($st['class_name'] ?? '')) . ' ' . ((string) ($st['div_name'] ?? ''))) ?: 'N/A';

        // Attendance summary
        $attStmt = $this->pdo->prepare(
            'SELECT COUNT(*) AS total_days,
                    COALESCE(SUM(CASE WHEN COALESCE(adsl.student_is_present, 0) = 1 THEN 1 ELSE 0 END), 0) AS present_days
             FROM attendance_daily_student_list adsl
             INNER JOIN attendance_daily ad ON ad.attendance_daily_id = adsl.attendance_daily_id
             WHERE adsl.school_id = :sid AND adsl.student_id = :stid
               AND (adsl.is_deleted = 0 OR adsl.is_deleted IS NULL)
               AND (ad.is_deleted = 0 OR ad.is_deleted IS NULL)'
        );
        $attStmt->execute([':sid' => $schoolId, ':stid' => $studentId]);
        $att = $attStmt->fetch(PDO::FETCH_ASSOC) ?: ['total_days' => 0, 'present_days' => 0];
        $totalDays = (int) ($att['total_days'] ?? 0);
        $presentDays = (int) ($att['present_days'] ?? 0);
        $attPct = $totalDays > 0 ? round(($presentDays / $totalDays) * 100.0, 1) : 0.0;

        // Scholastic exam results
        $exStmt = $this->pdo->prepare(
            'SELECT er.exam_result_id, er.exam_id, COALESCE(e.title, "Assessment") AS exam_title,
                    COALESCE(s.subject_title, "Subject") AS subject_title,
                    COALESCE(er.obtained_score, 0) AS obtained_score,
                    COALESCE(NULLIF(e.max_score, 0), 100) AS max_score
             FROM exam_results er
             INNER JOIN exam e ON e.exam_id = er.exam_id
             LEFT JOIN subjects s ON s.subject_id = er.subject_id
             WHERE er.school_id = :sid AND er.student_id = :stid
               AND (er.is_deleted = 0 OR er.is_deleted IS NULL)
             ORDER BY er.exam_result_id DESC
             LIMIT 12'
        );
        $exStmt->execute([':sid' => $schoolId, ':stid' => $studentId]);
        $subjectRows = [];
        $pctSum = 0.0;
        foreach ($exStmt->fetchAll(PDO::FETCH_ASSOC) as $er) {
            $obt = (float) ($er['obtained_score'] ?? 0);
            $max = max(1.0, (float) ($er['max_score'] ?? 100));
            $pct = round(($obt / $max) * 100.0, 1);
            $pctSum += $pct;
            $subjectRows[] = [
                'exam_title' => (string) $er['exam_title'],
                'subject_title' => (string) $er['subject_title'],
                'obtained_score' => $obt,
                'max_score' => $max,
                'percentage' => $pct,
            ];
        }
        $examCount = count($subjectRows);
        $avgPct = $examCount > 0 ? round($pctSum / $examCount, 1) : 0.0;

        // 360° 5-dimension evaluations
        $evStmt = $this->pdo->prepare(
            'SELECT COUNT(*) AS cnt,
                    COALESCE(AVG(academics_mastery), 0) AS academics_mastery,
                    COALESCE(AVG(discipline_punctuality), 0) AS discipline_punctuality,
                    COALESCE(AVG(participation_teamwork), 0) AS participation_teamwork,
                    COALESCE(AVG(communication), 0) AS communication,
                    COALESCE(AVG(initiative_growth), 0) AS initiative_growth,
                    COALESCE(AVG(overall_score), 0) AS overall_score
             FROM aya_evaluations
             WHERE school_id = :sid AND target_type = "student" AND target_id = :stid AND is_deleted = 0'
        );
        $evStmt->execute([':sid' => $schoolId, ':stid' => $studentId]);
        $ev = $evStmt->fetch(PDO::FETCH_ASSOC) ?: [];

        $notesStmt = $this->pdo->prepare(
            'SELECT strengths_note, improvement_note
             FROM aya_evaluations
             WHERE school_id = :sid AND target_type = "student" AND target_id = :stid AND is_deleted = 0
             ORDER BY evaluation_id DESC
             LIMIT 3'
        );
        $notesStmt->execute([':sid' => $schoolId, ':stid' => $studentId]);
        $strengths = [];
        $improvements = [];
        foreach ($notesStmt->fetchAll(PDO::FETCH_ASSOC) as $nr) {
            if (is_string($nr['strengths_note'] ?? null) && trim($nr['strengths_note']) !== '') {
                $strengths[] = trim($nr['strengths_note']);
            }
            if (is_string($nr['improvement_note'] ?? null) && trim($nr['improvement_note']) !== '') {
                $improvements[] = trim($nr['improvement_note']);
            }
        }

        // Co-curricular clubs & events
        $clubNames = [];
        if ($studentPrimeId > 0) {
            $clStmt = $this->pdo->prepare(
                'SELECT c.title
                 FROM club_members cm
                 INNER JOIN club c ON c.club_id = cm.club_id
                 WHERE c.school_id = :sid AND cm.user_prime_id = :pid
                   AND (cm.is_deleted = 0 OR cm.is_deleted IS NULL)
                   AND (c.is_deleted = 0 OR c.is_deleted IS NULL)
                 ORDER BY c.title ASC
                 LIMIT 10'
            );
            $clStmt->execute([':sid' => $schoolId, ':pid' => $studentPrimeId]);
            foreach ($clStmt->fetchAll(PDO::FETCH_COLUMN) as $cn) {
                if (is_string($cn) && trim($cn) !== '') {
                    $clubNames[] = trim($cn);
                }
            }
        }

        $eventTitles = [];
        if ($studentUserId > 0) {
            $evnStmt = $this->pdo->prepare(
                'SELECT ae.event_title
                 FROM event_attendees ea
                 INNER JOIN aya_events ae ON ae.event_id = ea.event_id
                 WHERE ae.school_id = :sid AND ea.user_id = :uid
                   AND (ea.is_deleted = 0 OR ea.is_deleted IS NULL)
                   AND (ae.is_deleted = 0 OR ae.is_deleted IS NULL)
                 ORDER BY ae.event_start_date DESC
                 LIMIT 10'
            );
            $evnStmt->execute([':sid' => $schoolId, ':uid' => $studentUserId]);
            foreach ($evnStmt->fetchAll(PDO::FETCH_COLUMN) as $et) {
                if (is_string($et) && trim($et) !== '') {
                    $eventTitles[] = trim($et);
                }
            }
        }

        return [
            'academic_year' => $academicYear,
            'identity' => [
                'student_id' => $studentId,
                'student_name' => $studentName,
                'class_division' => $classDiv,
                'roll_number' => $st['roll_number'] !== null ? (int) $st['roll_number'] : null,
                'reg_id' => (string) ($st['school_student_reg_id'] ?? "S-{$studentId}"),
                'apaar_id' => is_string($st['apaar_id'] ?? null) && $st['apaar_id'] !== '' ? $st['apaar_id'] : null,
                'udise_pen' => is_string($st['udise_pen'] ?? null) && $st['udise_pen'] !== '' ? $st['udise_pen'] : null,
            ],
            'attendance' => [
                'present_days' => $presentDays,
                'total_days' => $totalDays,
                'percentage' => $attPct,
            ],
            'scholastic' => [
                'exam_count' => $examCount,
                'average_percentage' => $avgPct,
                'subjects' => $subjectRows,
            ],
            'holistic_evaluations' => [
                'evaluation_count' => (int) ($ev['cnt'] ?? 0),
                'academics_mastery' => round((float) ($ev['academics_mastery'] ?? 0.0), 2),
                'discipline_punctuality' => round((float) ($ev['discipline_punctuality'] ?? 0.0), 2),
                'participation_teamwork' => round((float) ($ev['participation_teamwork'] ?? 0.0), 2),
                'communication' => round((float) ($ev['communication'] ?? 0.0), 2),
                'initiative_growth' => round((float) ($ev['initiative_growth'] ?? 0.0), 2),
                'overall_score' => round((float) ($ev['overall_score'] ?? 0.0), 2),
                'strengths_notes' => $strengths,
                'improvement_notes' => $improvements,
            ],
            'cocurricular' => [
                'clubs' => $clubNames,
                'events' => $eventTitles,
            ],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchDocumentRowOrFail(int $documentId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT
                d.document_id, d.school_id, d.folder_id, d.school_class_id, d.school_div_id,
                d.title, d.description, d.category, d.visibility_scope,
                d.requirement_id, d.owner_entity_type, d.owner_entity_id,
                d.verification_status, d.verified_by_prime_id, d.verified_at, d.rejection_reason,
                d.expires_at, d.reminder_days_before,
                d.current_version_id, d.version_count, d.created_by_user_id, d.created_by_prime_id, d.created_by_role,
                d.is_deleted, d.created_at, d.updated_at,
                v.version_id AS cv_version_id, v.version_number AS cv_version_number,
                v.storage_driver AS cv_storage_driver, v.original_filename AS cv_original_filename,
                v.mime_type AS cv_mime_type, v.byte_size AS cv_byte_size,
                v.sha256_checksum AS cv_sha256_checksum, v.created_at AS cv_created_at
             FROM dms_documents d
             LEFT JOIN dms_document_versions v ON v.version_id = d.current_version_id
             WHERE d.document_id = :doc_id
             LIMIT 1'
        );
        $stmt->execute([':doc_id' => $documentId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!is_array($row) || (int) ($row['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('Document not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Document belongs to another school');
        }
        return $row;
    }

    /**
     * @param list<int> $docIds
     * @return array<int, list<array<string, mixed>>>
     */
    private function fetchLinksForDocuments(int $schoolId, array $docIds): array
    {
        if ($docIds === []) {
            return [];
        }
        $placeholders = implode(', ', array_fill(0, count($docIds), '?'));
        $sql = "SELECT link_id, school_id, document_id, entity_type, entity_id, created_by_prime_id, created_at
                FROM dms_entity_links
                WHERE school_id = ? AND document_id IN ({$placeholders})
                ORDER BY link_id ASC";
        $stmt = $this->pdo->prepare($sql);
        $stmt->execute(array_merge([$schoolId], $docIds));

        $grouped = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $docId = (int) $row['document_id'];
            $grouped[$docId][] = $this->mapLink($row);
        }
        return $grouped;
    }

    /**
     * @param array<string, mixed> $row
     * @param list<array<string, mixed>> $links
     * @return array<string, mixed>
     */
    private function buildDocumentDetail(array $row, array $links, int $schoolId, int $documentId): array
    {
        $summary = $this->mapDocumentSummary($row, $links);

        $verStmt = $this->pdo->prepare(
            'SELECT version_id, version_number, storage_driver, original_filename, mime_type,
                    byte_size, sha256_checksum, uploaded_by_prime_id, created_at
             FROM dms_document_versions
             WHERE document_id = :doc_id AND school_id = :school_id
             ORDER BY version_number DESC'
        );
        $verStmt->execute([':doc_id' => $documentId, ':school_id' => $schoolId]);
        $versions = [];
        foreach ($verStmt->fetchAll(PDO::FETCH_ASSOC) as $v) {
            $versions[] = [
                'version_id' => (int) $v['version_id'],
                'version_number' => (int) $v['version_number'],
                'storage_driver' => (string) $v['storage_driver'],
                'original_filename' => (string) $v['original_filename'],
                'mime_type' => (string) $v['mime_type'],
                'byte_size' => (int) $v['byte_size'],
                'sha256_checksum' => (string) $v['sha256_checksum'],
                'uploaded_by_prime_id' => (int) $v['uploaded_by_prime_id'],
                'created_at' => $this->formatIsoUtc(is_string($v['created_at'] ?? null) ? $v['created_at'] : null),
            ];
        }

        $auditStmt = $this->pdo->prepare(
            'SELECT audit_id, version_id, actor_user_id, actor_prime_id, actor_role, action, detail_json, created_at
             FROM dms_audit_logs
             WHERE document_id = :doc_id AND school_id = :school_id
             ORDER BY audit_id DESC
             LIMIT 50'
        );
        $auditStmt->execute([':doc_id' => $documentId, ':school_id' => $schoolId]);
        $auditLogs = [];
        foreach ($auditStmt->fetchAll(PDO::FETCH_ASSOC) as $a) {
            $detail = null;
            if (is_string($a['detail_json'] ?? null) && $a['detail_json'] !== '') {
                $decoded = json_decode($a['detail_json'], true);
                if (is_array($decoded)) {
                    $detail = $decoded;
                }
            }
            $auditLogs[] = [
                'audit_id' => (int) $a['audit_id'],
                'version_id' => $a['version_id'] !== null ? (int) $a['version_id'] : null,
                'actor_user_id' => (int) $a['actor_user_id'],
                'actor_prime_id' => (int) $a['actor_prime_id'],
                'actor_role' => (string) $a['actor_role'],
                'action' => (string) $a['action'],
                'detail' => $detail,
                'created_at' => $this->formatIsoUtc(is_string($a['created_at'] ?? null) ? $a['created_at'] : null),
            ];
        }

        $summary['versions'] = $versions;
        $summary['audit_logs'] = $auditLogs;
        return $summary;
    }

    /**
     * @param array{class_ids: list<int>, div_ids: list<int>, student_ids: list<int>, all_linked_student_ids: list<int>} $viewerScope
     * @return list<array<string, mixed>>
     */
    private function fetchLegacyDocuments(
        int $schoolId,
        string $role,
        array $viewerScope,
        ?int $entityId,
        ?string $queryText
    ): array {
        $sql = 'SELECT
                    sd.student_document_id,
                    sd.student_id,
                    sd.has_text,
                    sd.text,
                    sd.has_image,
                    sd.image_link,
                    sd.has_document,
                    sd.document_link,
                    sd.date_created,
                    sd.date_modified,
                    ps.school_class_id,
                    ps.school_div_id
                FROM student_documents sd
                INNER JOIN prime_students ps ON ps.student_id = sd.student_id
                WHERE ps.school_id = :school_id
                  AND sd.is_deleted = 0
                  AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)';
        $params = [':school_id' => $schoolId];

        if ($entityId !== null) {
            $sql .= ' AND sd.student_id = :entity_student_id';
            $params[':entity_student_id'] = $entityId;
        }
        if ($queryText !== null) {
            $sql .= ' AND COALESCE(sd.text, "") LIKE :q';
            $params[':q'] = '%' . $this->escapeLike($queryText) . '%';
        }
        $sql .= ' ORDER BY sd.student_document_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $items = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $sid = (int) $row['student_id'];
            if (in_array($role, ['student', 'junior_kids'], true) && !in_array($sid, $viewerScope['student_ids'], true)) {
                continue;
            }
            if ($role === 'guardian' && !in_array($sid, $viewerScope['all_linked_student_ids'], true)) {
                continue;
            }

            $externalUrl = null;
            if ((int) ($row['has_document'] ?? 0) === 1 && is_string($row['document_link'] ?? null) && trim($row['document_link']) !== '') {
                $externalUrl = trim($row['document_link']);
            } elseif ((int) ($row['has_image'] ?? 0) === 1 && is_string($row['image_link'] ?? null) && trim($row['image_link']) !== '') {
                $externalUrl = trim($row['image_link']);
            }

            $title = is_string($row['text'] ?? null) && trim($row['text']) !== ''
                ? trim($row['text'])
                : ('Legacy Student Document #' . (int) $row['student_document_id']);

            $items[] = [
                'document_id' => (int) $row['student_document_id'],
                'school_id' => $schoolId,
                'folder_id' => null,
                'school_class_id' => $row['school_class_id'] !== null ? (int) $row['school_class_id'] : null,
                'school_div_id' => $row['school_div_id'] !== null ? (int) $row['school_div_id'] : null,
                'title' => $title,
                'description' => null,
                'category' => 'legacy_student_document',
                'visibility_scope' => 'student',
                'requirement_id' => null,
                'owner_entity_type' => 'student',
                'owner_entity_id' => $sid,
                'verification_status' => 'not_required',
                'verified_by_prime_id' => null,
                'verified_at' => null,
                'rejection_reason' => null,
                'expires_at' => null,
                'reminder_days_before' => 30,
                'source' => 'legacy_student_document',
                'read_only' => true,
                'external_url' => $externalUrl,
                'version_count' => 1,
                'current_version' => null,
                'entity_links' => [
                    [
                        'link_id' => 0,
                        'entity_type' => 'student',
                        'entity_id' => $sid,
                        'created_by_prime_id' => 0,
                        'created_at' => $this->formatIsoUtc(is_string($row['date_created'] ?? null) ? $row['date_created'] : null),
                    ],
                ],
                'created_by_prime_id' => null,
                'created_by_role' => null,
                'created_at' => $this->formatIsoUtc(is_string($row['date_created'] ?? null) ? $row['date_created'] : null),
                'updated_at' => $this->formatIsoUtc(is_string($row['date_modified'] ?? null) ? $row['date_modified'] : null),
            ];
        }

        return $items;
    }

    /**
     * @return array{class_ids: list<int>, div_ids: list<int>, student_ids: list<int>, all_linked_student_ids: list<int>}
     */
    private function resolveViewerScope(string $role, int $primeId, int $schoolId, ?int $activeStudentId): array
    {
        $classIds = [];
        $divIds = [];
        $studentIds = [];
        $allLinkedStudentIds = [];

        if (in_array($role, ['student', 'junior_kids'], true)) {
            $stmt = $this->pdo->prepare(
                'SELECT student_id, school_class_id, school_div_id
                 FROM prime_students
                 WHERE prime_id = :prime_id AND school_id = :school_id AND (is_deleted = 0 OR is_deleted IS NULL)'
            );
            $stmt->execute([':prime_id' => $primeId, ':school_id' => $schoolId]);
            foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $studentIds[] = (int) $r['student_id'];
                $allLinkedStudentIds[] = (int) $r['student_id'];
                if ($r['school_class_id'] !== null) {
                    $classIds[] = (int) $r['school_class_id'];
                }
                if ($r['school_div_id'] !== null) {
                    $divIds[] = (int) $r['school_div_id'];
                }
            }
        } elseif ($role === 'guardian') {
            $stmt = $this->pdo->prepare(
                'SELECT ps.student_id, ps.school_class_id, ps.school_div_id
                 FROM prime_guardians pg
                 INNER JOIN prime_students ps ON ps.student_id = pg.student_id
                 WHERE pg.prime_id = :prime_id
                   AND pg.school_id = :school_id
                   AND (pg.is_deleted = 0 OR pg.is_deleted IS NULL)
                   AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)'
            );
            $stmt->execute([':prime_id' => $primeId, ':school_id' => $schoolId]);
            foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $sid = (int) $r['student_id'];
                $allLinkedStudentIds[] = $sid;
                if ($activeStudentId === null || $activeStudentId === $sid) {
                    $studentIds[] = $sid;
                    if ($r['school_class_id'] !== null) {
                        $classIds[] = (int) $r['school_class_id'];
                    }
                    if ($r['school_div_id'] !== null) {
                        $divIds[] = (int) $r['school_div_id'];
                    }
                }
            }
        }

        return [
            'class_ids' => array_values(array_unique($classIds)),
            'div_ids' => array_values(array_unique($divIds)),
            'student_ids' => array_values(array_unique($studentIds)),
            'all_linked_student_ids' => array_values(array_unique($allLinkedStudentIds)),
        ];
    }

    /**
     * Enforces per-school and global DMS storage caps (0 disables a cap).
     */
    private function assertStorageQuotaAvailable(int $schoolId, int $incomingBytes): void
    {
        // Tenants connected to their own BYO Google Drive or S3 bucket manage their own storage quota.
        if ($this->storageResolver->isByoStorageActive($schoolId)) {
            return;
        }

        $effectiveSchoolQuota = $schoolId === 1
            ? min($this->config->dmsSchoolQuotaBytes, $this->config->dmsDemoSchoolQuotaBytes)
            : $this->config->dmsSchoolQuotaBytes;
        if ($effectiveSchoolQuota > 0) {
            $stmt = $this->pdo->prepare(
                'SELECT COALESCE(SUM(dv.byte_size), 0)
                 FROM dms_document_versions dv
                 INNER JOIN dms_documents d ON d.document_id = dv.document_id
                 WHERE d.school_id = :school_id AND d.is_deleted = 0'
            );
            $stmt->execute([':school_id' => $schoolId]);
            $schoolUsed = (int) $stmt->fetchColumn();
            if ($schoolUsed + $incomingBytes > $effectiveSchoolQuota) {
                throw new ValidationException([
                    'file' => sprintf(
                        'School DMS storage quota exceeded (%d / %d bytes)',
                        $schoolUsed + $incomingBytes,
                        $effectiveSchoolQuota
                    ),
                ]);
            }
        }

        if ($this->config->dmsGlobalQuotaBytes > 0) {
            $stmt = $this->pdo->query(
                'SELECT COALESCE(SUM(dv.byte_size), 0)
                 FROM dms_document_versions dv
                 INNER JOIN dms_documents d ON d.document_id = dv.document_id
                 WHERE d.is_deleted = 0'
            );
            $globalUsed = $stmt !== false ? (int) $stmt->fetchColumn() : 0;
            if ($globalUsed + $incomingBytes > $this->config->dmsGlobalQuotaBytes) {
                throw new ValidationException([
                    'file' => sprintf(
                        'Global DMS storage quota exceeded (%d / %d bytes)',
                        $globalUsed + $incomingBytes,
                        $this->config->dmsGlobalQuotaBytes
                    ),
                ]);
            }
        }
    }

    /**
     * Permanently deletes blobs & rows for soft-deleted documents older than retentionDays (DPDP Right to Erasure).
     *
     * @return array{purged_documents: int, purged_bytes: int}
     */
    public function purgeExpiredDeletedDocuments(int $retentionDays = 30): array
    {
        $days = max(1, $retentionDays);
        $stmt = $this->pdo->prepare(
            'SELECT d.document_id, d.school_id, COALESCE(dv.byte_size, 0) AS byte_size, dv.storage_driver, dv.storage_key
             FROM dms_documents d
             LEFT JOIN dms_document_versions dv ON dv.document_id = d.document_id
             WHERE d.is_deleted = 1 AND COALESCE(d.deleted_at, d.updated_at) < DATE_SUB(NOW(6), INTERVAL :days DAY)'
        );
        $stmt->bindValue(':days', $days, PDO::PARAM_INT);
        $stmt->execute();

        $docBytes = [];
        /** @var array<int, array<string, array{school_id: int, driver: string, key: string}>> $docKeys */
        $docKeys = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $docId = (int) $row['document_id'];
            $docBytes[$docId] = ($docBytes[$docId] ?? 0) + (int) $row['byte_size'];
            $docKeys[$docId] ??= [];
            if (is_string($row['storage_key'] ?? null) && $row['storage_key'] !== '') {
                $k = (string) $row['storage_key'];
                $docKeys[$docId][$k] = [
                    'school_id' => (int) $row['school_id'],
                    'driver' => (string) ($row['storage_driver'] ?? ''),
                    'key' => $k,
                ];
            }
        }

        if ($docBytes === []) {
            return ['purged_documents' => 0, 'purged_bytes' => 0];
        }

        $purgeableIds = [];
        $purgedBytes = 0;
        foreach ($docKeys as $docId => $keyMap) {
            $allDeleted = true;
            foreach ($keyMap as $item) {
                try {
                    $this->storageResolver->forVersionRead($item['school_id'], $item['driver'])->delete($item['key']);
                } catch (Throwable $e) {
                    $allDeleted = false;
                    error_log(sprintf('[dms.purge] failed to delete blob for doc=%d key=%s: %s', $docId, $item['key'], $e->getMessage()));
                }
            }
            if ($allDeleted) {
                $purgeableIds[] = $docId;
                $purgedBytes += $docBytes[$docId];
            }
        }

        if ($purgeableIds === []) {
            return ['purged_documents' => 0, 'purged_bytes' => 0];
        }

        $placeholders = implode(', ', array_fill(0, count($purgeableIds), '?'));
        $this->pdo->beginTransaction();
        try {
            $delVersions = $this->pdo->prepare("DELETE FROM dms_document_versions WHERE document_id IN ({$placeholders})");
            $delVersions->execute($purgeableIds);
            $delLinks = $this->pdo->prepare("DELETE FROM dms_entity_links WHERE document_id IN ({$placeholders})");
            $delLinks->execute($purgeableIds);
            $delDocs = $this->pdo->prepare("DELETE FROM dms_documents WHERE document_id IN ({$placeholders})");
            $delDocs->execute($purgeableIds);
            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'purged_documents' => count($purgeableIds),
            'purged_bytes' => $purgedBytes,
        ];
    }

    /**
     * @return array{tmp_path: string, mime_type: string, ext: string, byte_size: int, sha256: string, filename: string}
     */
    private function stageAndInspectUpload(UploadedFileInterface $file, int $schoolId = 0): array
    {
        $maxBytes = $schoolId > 0
            ? $this->storageResolver->maxUploadBytesForSchool($schoolId)
            : $this->config->dmsMaxUploadBytes;
        $reportedSize = $file->getSize();
        if ($reportedSize !== null && $reportedSize > $maxBytes) {
            throw new ValidationException(['file' => "File exceeds maximum upload limit of {$maxBytes} bytes"]);
        }

        $origName = $this->sanitizeFilename($file->getClientFilename() ?? 'document');
        $clientExt = strtolower(pathinfo($origName, PATHINFO_EXTENSION));
        if ($clientExt !== '' && in_array($clientExt, self::BLOCKED_EXTENSIONS, true)) {
            throw new ValidationException(['file' => 'Executable, HTML, SVG, or script file extensions are not permitted']);
        }

        $tmpPath = tempnam(sys_get_temp_dir(), 'aya_dms_up_');
        if ($tmpPath === false) {
            throw new RuntimeException('Failed to create upload staging file');
        }

        $cleanup = true;
        try {
            $psrStream = $file->getStream();
            if ($psrStream->isSeekable()) {
                $psrStream->rewind();
            }

            $out = fopen($tmpPath, 'wb');
            if (!is_resource($out)) {
                throw new RuntimeException('Failed to open upload staging file');
            }

            $totalBytes = 0;
            try {
                while (!$psrStream->eof()) {
                    $chunk = $psrStream->read(65536);
                    if ($chunk === '') {
                        break;
                    }
                    $totalBytes += strlen($chunk);
                    if ($totalBytes > $maxBytes) {
                        throw new ValidationException(['file' => "File exceeds maximum upload limit of {$maxBytes} bytes"]);
                    }
                    fwrite($out, $chunk);
                }
                fflush($out);
            } finally {
                fclose($out);
            }

            if ($totalBytes <= 0) {
                throw new ValidationException(['file' => 'Uploaded file must not be empty']);
            }

            $finfo = finfo_open(FILEINFO_MIME_TYPE);
            if ($finfo === false) {
                throw new RuntimeException('Fileinfo MIME inspector unavailable');
            }
            $detectedMime = finfo_file($finfo, $tmpPath);
            finfo_close($finfo);

            $mime = is_string($detectedMime) ? strtolower(trim($detectedMime)) : '';

            if ($mime === 'application/zip' && in_array($clientExt, ['docx', 'xlsx'], true) && $this->isValidOoxmlArchive($tmpPath, $clientExt)) {
                $mime = $clientExt === 'docx'
                    ? 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
                    : 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet';
            }

            if ($mime === 'text/plain' && $clientExt === 'csv') {
                $mime = 'text/csv';
            }

            if (!isset(self::ALLOWED_MIME_EXTENSIONS[$mime])) {
                throw new ValidationException([
                    'file' => 'Unsupported or disallowed file MIME type: ' . ($mime !== '' ? $mime : 'unknown'),
                ]);
            }

            $sha256 = hash_file('sha256', $tmpPath);
            if (!is_string($sha256) || strlen($sha256) !== 64) {
                throw new RuntimeException('Failed to compute SHA-256 checksum');
            }

            $cleanup = false;
            return [
                'tmp_path' => $tmpPath,
                'mime_type' => $mime,
                'ext' => self::ALLOWED_MIME_EXTENSIONS[$mime],
                'byte_size' => $totalBytes,
                'sha256' => $sha256,
                'filename' => $origName,
            ];
        } finally {
            if ($cleanup) {
                @unlink($tmpPath);
            }
        }
    }

    private function isValidOoxmlArchive(string $tmpPath, string $ext): bool
    {
        $zip = new ZipArchive();
        if ($zip->open($tmpPath) !== true) {
            return false;
        }
        try {
            $hasContentTypes = $zip->locateName('[Content_Types].xml') !== false;
            $hasMarker = $ext === 'docx'
                ? $zip->locateName('word/document.xml') !== false
                : $zip->locateName('xl/workbook.xml') !== false;
            return $hasContentTypes && $hasMarker;
        } finally {
            $zip->close();
        }
    }

    private function buildStorageKey(int $schoolId, int $documentId, int $versionNumber, string $ext): string
    {
        return sprintf(
            'schools/%d/docs/%d/v%d_%s.%s',
            $schoolId,
            $documentId,
            $versionNumber,
            bin2hex(random_bytes(8)),
            $ext
        );
    }

    private function sanitizeFilename(string $raw): string
    {
        $base = basename(str_replace('\\', '/', $raw));
        $clean = preg_replace('/[^A-Za-z0-9._-]/', '_', $base);
        $clean = is_string($clean) ? ltrim($clean, '.') : 'document';
        if ($clean === '') {
            $clean = 'document';
        }
        return substr($clean, 0, 180);
    }

    /**
     * @param array<string, mixed> $detail
     */
    private function insertAuditLog(
        int $schoolId,
        int $documentId,
        ?int $versionId,
        AuthenticatedSession $session,
        string $action,
        array $detail
    ): void {
        $stmt = $this->pdo->prepare(
            'INSERT INTO dms_audit_logs
                (school_id, document_id, version_id, actor_user_id, actor_prime_id, actor_role, action, detail_json, created_at)
             VALUES
                (:school_id, :doc_id, :version_id, :user_id, :prime_id, :role, :action, :detail_json, NOW(6))'
        );
        $stmt->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
        $stmt->bindValue(':doc_id', $documentId, PDO::PARAM_INT);
        $stmt->bindValue(':version_id', $versionId, $versionId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $stmt->bindValue(':user_id', $session->userId, PDO::PARAM_INT);
        $stmt->bindValue(':prime_id', $session->requirePrimeId(), PDO::PARAM_INT);
        $stmt->bindValue(':role', $session->requireRole(), PDO::PARAM_STR);
        $stmt->bindValue(':action', $action, PDO::PARAM_STR);
        $stmt->bindValue(':detail_json', json_encode($detail, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR), PDO::PARAM_STR);
        $stmt->execute();
    }

    /**
     * @return array<string, mixed>
     */
    private function assertFolderInSchool(int $folderId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT folder_id, school_id, parent_folder_id, school_class_id, school_div_id,
                    name, category, visibility_scope, created_by_prime_id, created_at, updated_at
             FROM dms_folders
             WHERE folder_id = :id AND is_deleted = 0
             LIMIT 1'
        );
        $stmt->execute([':id' => $folderId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Folder not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Folder belongs to another school');
        }
        return $row;
    }

    /**
     * @return array<string, mixed>
     */
    private function assertRequirementInSchool(int $requirementId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT requirement_id, school_id, target_role, school_class_id, department_scope,
                    title, category, is_mandatory, requires_expiry, requires_physical_original,
                    created_by_prime_id, created_at, updated_at
             FROM dms_requirements
             WHERE requirement_id = :id AND is_deleted = 0
             LIMIT 1'
        );
        $stmt->execute([':id' => $requirementId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('DMS checklist requirement not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Requirement belongs to another school');
        }
        return $row;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchCustodyOrFail(int $schoolId, int $custodyId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT custody_id, school_id, document_id, owner_entity_type, owner_entity_id,
                    item_title, custody_status, vault_rack_code, received_by_prime_id, received_at,
                    returned_to_name, returned_by_prime_id, returned_at, notes, created_at, updated_at
             FROM dms_physical_custody
             WHERE custody_id = :id LIMIT 1'
        );
        $stmt->execute([':id' => $custodyId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Physical custody record not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Custody record belongs to another school');
        }
        return $this->mapCustodyRow($row);
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchDispatchOrFail(int $schoolId, int $dispatchId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT dispatch_id, school_id, direction, academic_year, sequence_number, serial_code,
                    category, subject, counterparty_name, counterparty_ref, document_id,
                    assigned_to_prime_id, due_date, status, created_by_prime_id, created_at, updated_at
             FROM dms_dispatch_register
             WHERE dispatch_id = :id LIMIT 1'
        );
        $stmt->execute([':id' => $dispatchId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Dispatch register entry not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Dispatch entry belongs to another school');
        }
        return $this->mapDispatchRow($row);
    }

    private function assertClassInSchool(int $schoolClassId, int $schoolId): void
    {
        $stmt = $this->pdo->prepare(
            'SELECT school_id FROM school_class
             WHERE school_class_id = :id AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':id' => $schoolClassId]);
        $found = $stmt->fetchColumn();
        if ($found === false) {
            throw new NotFoundException('Class not found');
        }
        if ((int) $found !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Class belongs to another school');
        }
    }

    private function assertEntityBelongsToSchool(string $entityType, int $entityId, int $schoolId): void
    {
        if ($entityType === 'school') {
            if ($entityId !== $schoolId) {
                throw new ForbiddenException('forbidden_school_access', 'Cannot link document to another school');
            }
            return;
        }
        if ($entityType === 'class') {
            $this->assertClassInSchool($entityId, $schoolId);
            return;
        }
        if ($entityType === 'division') {
            $this->authService->assertDivisionInSchool($entityId, $schoolId);
            return;
        }
        if ($entityType === 'student') {
            $this->authService->assertStudentInSchool($entityId, $schoolId);
            return;
        }

        $tableLookup = match ($entityType) {
            'notice' => ['notify', 'notify_id', 'Notice'],
            'staff' => ['prime_users', 'user_prime_id', 'Staff member'],
            'assignment' => ['assignments', 'assignment_id', 'Assignment'],
            'fee' => ['fees', 'fee_id', 'Fee'],
            'exam' => ['exam', 'exam_id', 'Exam'],
            'cash_flow' => ['cash_flow', 'cash_flow_id', 'Cashflow entry'],
            'school_bus' => ['school_bus', 'school_bus_id', 'School bus'],
            'enquiry' => ['enquiries', 'enquiry_id', 'Enquiry'],
            default => null,
        };

        if ($tableLookup !== null) {
            [$tbl, $pk, $label] = $tableLookup;
            $stmt = $this->pdo->prepare("SELECT school_id FROM {$tbl} WHERE {$pk} = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1");
            $stmt->execute([':id' => $entityId]);
            $found = $stmt->fetchColumn();
            if ($found === false) {
                throw new NotFoundException("{$label} not found");
            }
            if ((int) $found !== $schoolId) {
                throw new ForbiddenException('forbidden_school_access', "{$label} belongs to another school");
            }
            return;
        }

        if ($entityType === 'leave') {
            $stmt = $this->pdo->prepare(
                'SELECT school_id FROM request_hr_leave_application WHERE request_hr_leave_application_id = :id AND (is_deleted = 0 OR is_deleted IS NULL)
                 UNION ALL
                 SELECT school_id FROM approved_student_leave_applications WHERE approved_student_leave_application_id = :id2 AND (is_deleted = 0 OR is_deleted IS NULL)
                 LIMIT 1'
            );
            $stmt->execute([':id' => $entityId, ':id2' => $entityId]);
            $found = $stmt->fetchColumn();
            if ($found === false) {
                throw new NotFoundException('Leave application not found');
            }
            if ((int) $found !== $schoolId) {
                throw new ForbiddenException('forbidden_school_access', 'Leave application belongs to another school');
            }
            return;
        }

        if ($entityType === 'application') {
            $stmt = $this->pdo->prepare('SELECT school_id FROM aya_registration_requests WHERE registration_id = :id LIMIT 1');
            $stmt->execute([':id' => $entityId]);
            $found = $stmt->fetchColumn();
            if ($found !== false && (int) $found !== $schoolId) {
                throw new ForbiddenException('forbidden_school_access', 'Application belongs to another school');
            }
        }
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapFolder(array $row): array
    {
        return [
            'folder_id' => (int) $row['folder_id'],
            'school_id' => (int) $row['school_id'],
            'parent_folder_id' => $row['parent_folder_id'] !== null ? (int) $row['parent_folder_id'] : null,
            'school_class_id' => $row['school_class_id'] !== null ? (int) $row['school_class_id'] : null,
            'school_div_id' => $row['school_div_id'] !== null ? (int) $row['school_div_id'] : null,
            'name' => (string) $row['name'],
            'category' => (string) $row['category'],
            'visibility_scope' => (string) $row['visibility_scope'],
            'created_by_prime_id' => (int) $row['created_by_prime_id'],
            'created_at' => $this->formatIsoUtc(is_string($row['created_at'] ?? null) ? $row['created_at'] : null),
            'updated_at' => $this->formatIsoUtc(is_string($row['updated_at'] ?? null) ? $row['updated_at'] : null),
        ];
    }

    /**
     * @param array<string, mixed> $row
     * @param list<array<string, mixed>> $links
     * @return array<string, mixed>
     */
    private function mapDocumentSummary(array $row, array $links): array
    {
        $currentVersion = null;
        if ($row['cv_version_id'] !== null) {
            $currentVersion = [
                'version_id' => (int) $row['cv_version_id'],
                'version_number' => (int) $row['cv_version_number'],
                'storage_driver' => (string) $row['cv_storage_driver'],
                'original_filename' => (string) $row['cv_original_filename'],
                'mime_type' => (string) $row['cv_mime_type'],
                'byte_size' => (int) $row['cv_byte_size'],
                'sha256_checksum' => (string) $row['cv_sha256_checksum'],
                'created_at' => $this->formatIsoUtc(is_string($row['cv_created_at'] ?? null) ? $row['cv_created_at'] : null),
            ];
        }

        return [
            'document_id' => (int) $row['document_id'],
            'school_id' => (int) $row['school_id'],
            'folder_id' => $row['folder_id'] !== null ? (int) $row['folder_id'] : null,
            'school_class_id' => $row['school_class_id'] !== null ? (int) $row['school_class_id'] : null,
            'school_div_id' => $row['school_div_id'] !== null ? (int) $row['school_div_id'] : null,
            'title' => (string) $row['title'],
            'description' => is_string($row['description'] ?? null) ? $row['description'] : null,
            'category' => (string) $row['category'],
            'visibility_scope' => (string) $row['visibility_scope'],
            'requirement_id' => isset($row['requirement_id']) ? (int) $row['requirement_id'] : null,
            'owner_entity_type' => is_string($row['owner_entity_type'] ?? null) ? $row['owner_entity_type'] : null,
            'owner_entity_id' => isset($row['owner_entity_id']) ? (int) $row['owner_entity_id'] : null,
            'verification_status' => is_string($row['verification_status'] ?? null) ? $row['verification_status'] : 'not_required',
            'verified_by_prime_id' => isset($row['verified_by_prime_id']) ? (int) $row['verified_by_prime_id'] : null,
            'verified_at' => is_string($row['verified_at'] ?? null) ? $this->formatIsoUtc($row['verified_at']) : null,
            'rejection_reason' => is_string($row['rejection_reason'] ?? null) ? $row['rejection_reason'] : null,
            'expires_at' => is_string($row['expires_at'] ?? null) ? $row['expires_at'] : null,
            'reminder_days_before' => isset($row['reminder_days_before']) ? (int) $row['reminder_days_before'] : 30,
            'source' => 'dms',
            'read_only' => false,
            'external_url' => null,
            'version_count' => (int) $row['version_count'],
            'current_version' => $currentVersion,
            'entity_links' => $links,
            'created_by_prime_id' => (int) $row['created_by_prime_id'],
            'created_by_role' => (string) $row['created_by_role'],
            'created_at' => $this->formatIsoUtc(is_string($row['created_at'] ?? null) ? $row['created_at'] : null),
            'updated_at' => $this->formatIsoUtc(is_string($row['updated_at'] ?? null) ? $row['updated_at'] : null),
        ];
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapRequirementRow(array $row): array
    {
        return [
            'requirement_id' => (int) $row['requirement_id'],
            'school_id' => (int) $row['school_id'],
            'target_role' => (string) $row['target_role'],
            'school_class_id' => $row['school_class_id'] !== null ? (int) $row['school_class_id'] : null,
            'department_scope' => (string) $row['department_scope'],
            'title' => (string) $row['title'],
            'category' => (string) $row['category'],
            'is_mandatory' => (int) $row['is_mandatory'] === 1,
            'requires_expiry' => (int) $row['requires_expiry'] === 1,
            'requires_physical_original' => (int) $row['requires_physical_original'] === 1,
            'created_by_prime_id' => $row['created_by_prime_id'] !== null ? (int) $row['created_by_prime_id'] : null,
            'created_at' => $this->formatIsoUtc(is_string($row['created_at'] ?? null) ? $row['created_at'] : null),
            'updated_at' => $this->formatIsoUtc(is_string($row['updated_at'] ?? null) ? $row['updated_at'] : null),
        ];
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapCustodyRow(array $row): array
    {
        return [
            'custody_id' => (int) $row['custody_id'],
            'school_id' => (int) $row['school_id'],
            'document_id' => $row['document_id'] !== null ? (int) $row['document_id'] : null,
            'owner_entity_type' => (string) $row['owner_entity_type'],
            'owner_entity_id' => (int) $row['owner_entity_id'],
            'item_title' => (string) $row['item_title'],
            'custody_status' => (string) $row['custody_status'],
            'vault_rack_code' => (string) $row['vault_rack_code'],
            'received_by_prime_id' => (int) $row['received_by_prime_id'],
            'received_at' => $this->formatIsoUtc(is_string($row['received_at'] ?? null) ? $row['received_at'] : null),
            'returned_to_name' => is_string($row['returned_to_name'] ?? null) ? $row['returned_to_name'] : null,
            'returned_by_prime_id' => $row['returned_by_prime_id'] !== null ? (int) $row['returned_by_prime_id'] : null,
            'returned_at' => is_string($row['returned_at'] ?? null) ? $this->formatIsoUtc($row['returned_at']) : null,
            'notes' => is_string($row['notes'] ?? null) ? $row['notes'] : null,
            'created_at' => $this->formatIsoUtc(is_string($row['created_at'] ?? null) ? $row['created_at'] : null),
            'updated_at' => $this->formatIsoUtc(is_string($row['updated_at'] ?? null) ? $row['updated_at'] : null),
        ];
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapDispatchRow(array $row): array
    {
        return [
            'dispatch_id' => (int) $row['dispatch_id'],
            'school_id' => (int) $row['school_id'],
            'direction' => (string) $row['direction'],
            'academic_year' => (string) $row['academic_year'],
            'sequence_number' => (int) $row['sequence_number'],
            'serial_code' => (string) $row['serial_code'],
            'category' => (string) $row['category'],
            'subject' => (string) $row['subject'],
            'counterparty_name' => (string) $row['counterparty_name'],
            'counterparty_ref' => is_string($row['counterparty_ref'] ?? null) ? $row['counterparty_ref'] : null,
            'document_id' => $row['document_id'] !== null ? (int) $row['document_id'] : null,
            'assigned_to_prime_id' => $row['assigned_to_prime_id'] !== null ? (int) $row['assigned_to_prime_id'] : null,
            'due_date' => is_string($row['due_date'] ?? null) ? $row['due_date'] : null,
            'status' => (string) $row['status'],
            'created_by_prime_id' => (int) $row['created_by_prime_id'],
            'created_at' => $this->formatIsoUtc(is_string($row['created_at'] ?? null) ? $row['created_at'] : null),
            'updated_at' => $this->formatIsoUtc(is_string($row['updated_at'] ?? null) ? $row['updated_at'] : null),
        ];
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapLink(array $row): array
    {
        return [
            'link_id' => (int) $row['link_id'],
            'entity_type' => (string) $row['entity_type'],
            'entity_id' => (int) $row['entity_id'],
            'created_by_prime_id' => (int) $row['created_by_prime_id'],
            'created_at' => $this->formatIsoUtc(is_string($row['created_at'] ?? null) ? $row['created_at'] : null),
        ];
    }

    private function isValidDate(string $date): bool
    {
        if (preg_match('/^\d{4}-\d{2}-\d{2}$/', $date) !== 1) {
            return false;
        }
        $dt = DateTimeImmutable::createFromFormat('!Y-m-d', $date);
        return $dt instanceof DateTimeImmutable && $dt->format('Y-m-d') === $date;
    }

    private function escapeLike(string $raw): string
    {
        return str_replace(['\\', '%', '_'], ['\\\\', '\\%', '\\_'], $raw);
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

    // =========================================================================
    // BYO Storage Settings (Google Drive / Custom S3), Integrity & NGO Profile
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function getStorageConfig(AuthenticatedSession $session): array
    {
        $schoolId = $session->requireSchoolId();
        $role = $session->requireRole();
        $isAdmin = in_array($role, ['school_admin', 'principal', 'trustee'], true);

        $orgProfile = $this->loadOrgProfile($schoolId);
        $row = $this->storageResolver->loadTenantRow($schoolId);
        $driver = is_array($row) ? (string) ($row['storage_driver'] ?? 'default') : 'default';
        $effectiveMax = $this->storageResolver->maxUploadBytesForSchool($schoolId);
        $serverCeiling = $this->storageResolver->serverUploadCeilingBytes();

        $masked = [];
        if ($isAdmin && is_array($row) && in_array($driver, ['google_drive', 's3_custom'], true)) {
            try {
                $creds = $this->storageResolver->decryptRowCredentials($row);
                if ($driver === 'google_drive') {
                    $masked = [
                        'drive_id' => (string) ($creds['drive_id'] ?? ''),
                        'root_folder_id' => (string) ($creds['root_folder_id'] ?? ''),
                        'client_email' => (string) ($creds['client_email'] ?? ''),
                        'has_private_key' => trim((string) ($creds['private_key'] ?? '')) !== '',
                    ];
                } elseif ($driver === 's3_custom') {
                    $masked = [
                        'endpoint' => (string) ($creds['endpoint'] ?? ''),
                        'bucket' => (string) ($creds['bucket'] ?? ''),
                        'region' => (string) ($creds['region'] ?? 'auto'),
                        'access_key_masked' => $this->maskSecret((string) ($creds['access_key'] ?? '')),
                        'has_secret_key' => trim((string) ($creds['secret_key'] ?? '')) !== '',
                    ];
                }
            } catch (Throwable) {
                $masked = ['decrypt_error' => true];
            }
        }

        $usedStmt = $this->pdo->prepare(
            'SELECT COUNT(*) AS version_count, COALESCE(SUM(dv.byte_size), 0) AS used_bytes
             FROM dms_document_versions dv
             INNER JOIN dms_documents d ON d.document_id = dv.document_id
             WHERE d.school_id = :school_id AND d.is_deleted = 0'
        );
        $usedStmt->execute([':school_id' => $schoolId]);
        $usage = $usedStmt->fetch(PDO::FETCH_ASSOC) ?: ['version_count' => 0, 'used_bytes' => 0];

        $missingCount = 0;
        try {
            $missStmt = $this->pdo->prepare(
                "SELECT COUNT(*) FROM dms_storage_object_map WHERE school_id = :school_id AND integrity_status = 'missing_remote'"
            );
            $missStmt->execute([':school_id' => $schoolId]);
            $missingCount = (int) $missStmt->fetchColumn();
        } catch (PDOException) {
            $missingCount = 0;
        }

        return [
            'school_id' => $schoolId,
            'org_profile' => $orgProfile,
            'storage_driver' => $driver,
            'effective_driver' => $driver === 'default' ? $this->storage->driverName() : $driver,
            'is_byo_storage' => in_array($driver, ['google_drive', 's3_custom'], true),
            'display_label' => is_array($row) ? ($row['display_label'] ?? null) : null,
            'max_upload_bytes' => $effectiveMax,
            'min_upload_bytes' => TenantStorageResolver::MIN_UPLOAD_BYTES,
            'server_max_upload_ceiling_bytes' => $serverCeiling,
            'school_quota_bytes' => in_array($driver, ['google_drive', 's3_custom'], true)
                ? null
                : ($this->config->dmsSchoolQuotaBytes > 0 ? $this->config->dmsSchoolQuotaBytes : null),
            'used_bytes' => (int) $usage['used_bytes'],
            'version_count' => (int) $usage['version_count'],
            'missing_remote_count' => $missingCount,
            'connection_status' => is_array($row) ? (string) ($row['connection_status'] ?? 'unconfigured') : 'default',
            'last_tested_at' => is_array($row) ? $this->formatIsoUtc(is_string($row['last_tested_at'] ?? null) ? $row['last_tested_at'] : null) : null,
            'last_error' => is_array($row) ? ($row['last_error'] ?? null) : null,
            'provider_config' => $masked,
            'can_manage' => in_array($role, ['school_admin', 'principal'], true),
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateStorageConfig(AuthenticatedSession $session, array $body): array
    {
        $this->requireStorageAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $existingRow = $this->storageResolver->loadTenantRow($schoolId);
        $driver = is_string($body['storage_driver'] ?? null)
            ? strtolower(trim($body['storage_driver']))
            : (is_array($existingRow) ? (string) ($existingRow['storage_driver'] ?? 'default') : 'default');

        $fields = [];
        if (!in_array($driver, TenantStorageResolver::VALID_DRIVERS, true)) {
            $fields['storage_driver'] = 'storage_driver must be one of: default, google_drive, s3_custom';
        }

        $orgProfile = null;
        if (array_key_exists('org_profile', $body) && is_string($body['org_profile'])) {
            $candidateProfile = strtolower(trim($body['org_profile']));
            if (!in_array($candidateProfile, self::VALID_ORG_PROFILES, true)) {
                $fields['org_profile'] = 'org_profile must be one of: school, ngo_general';
            } else {
                $orgProfile = $candidateProfile;
            }
        }

        $maxUploadBytes = is_array($existingRow) && isset($existingRow['max_upload_bytes'])
            ? (int) $existingRow['max_upload_bytes']
            : null;
        if (array_key_exists('max_upload_bytes', $body)) {
            $rawMax = $body['max_upload_bytes'];
            if ($rawMax === null || $rawMax === '') {
                $maxUploadBytes = null;
            } elseif (is_int($rawMax) || (is_string($rawMax) && ctype_digit(trim($rawMax)))) {
                $parsed = (int) $rawMax;
                $ceiling = $this->storageResolver->serverUploadCeilingBytes();
                if ($parsed < TenantStorageResolver::MIN_UPLOAD_BYTES || $parsed > $ceiling) {
                    $fields['max_upload_bytes'] = sprintf(
                        'max_upload_bytes must be between %d and %d bytes',
                        TenantStorageResolver::MIN_UPLOAD_BYTES,
                        $ceiling
                    );
                } else {
                    $maxUploadBytes = $parsed;
                }
            } else {
                $fields['max_upload_bytes'] = 'max_upload_bytes must be a positive integer';
            }
        }

        $displayLabel = array_key_exists('display_label', $body)
            ? (is_string($body['display_label']) && trim($body['display_label']) !== '' ? substr(trim($body['display_label']), 0, 160) : null)
            : (is_array($existingRow) ? ($existingRow['display_label'] ?? null) : null);

        $existingCreds = [];
        if (is_array($existingRow) && ($existingRow['storage_driver'] ?? '') === $driver) {
            try {
                $existingCreds = $this->storageResolver->decryptRowCredentials($existingRow);
            } catch (Throwable) {
                $existingCreds = [];
            }
        }

        $encryptedEnvelope = null;
        $connectionStatus = is_array($existingRow) ? (string) ($existingRow['connection_status'] ?? 'unconfigured') : 'unconfigured';

        if ($driver === 'default') {
            $connectionStatus = 'default';
        } else {
            $incomingCreds = $this->extractProviderCredentials($driver, $body, $existingCreds, $fields);
            if ($fields === []) {
                $json = json_encode($incomingCreds, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR);
                $encryptedEnvelope = $this->storageResolver->requireSecretBox()->encrypt($json);
                if ($connectionStatus === 'default') {
                    $connectionStatus = 'unconfigured';
                }
            }
        }

        if ($fields !== []) {
            throw new ValidationException($fields);
        }

        if ($orgProfile !== null) {
            $this->pdo->prepare('UPDATE prime_schools SET org_profile = :profile WHERE school_id = :school_id')
                ->execute([':profile' => $orgProfile, ':school_id' => $schoolId]);
        }

        $stmt = $this->pdo->prepare(
            'INSERT INTO dms_tenant_storage_configs
                (school_id, storage_driver, max_upload_bytes, display_label,
                 config_json_encrypted, config_iv, config_tag, connection_status, updated_by_prime_id, created_at, updated_at)
             VALUES
                (:school_id, :driver, :max_bytes, :label, :cipher, :iv, :tag, :status, :prime_id, NOW(6), NOW(6))
             ON DUPLICATE KEY UPDATE
                storage_driver = VALUES(storage_driver),
                max_upload_bytes = VALUES(max_upload_bytes),
                display_label = VALUES(display_label),
                config_json_encrypted = VALUES(config_json_encrypted),
                config_iv = VALUES(config_iv),
                config_tag = VALUES(config_tag),
                connection_status = VALUES(connection_status),
                updated_by_prime_id = VALUES(updated_by_prime_id),
                updated_at = NOW(6)'
        );
        $stmt->execute([
            ':school_id' => $schoolId,
            ':driver' => $driver,
            ':max_bytes' => $maxUploadBytes,
            ':label' => $displayLabel,
            ':cipher' => $encryptedEnvelope['ciphertext'] ?? null,
            ':iv' => $encryptedEnvelope['iv'] ?? null,
            ':tag' => $encryptedEnvelope['tag'] ?? null,
            ':status' => $connectionStatus,
            ':prime_id' => $primeId,
        ]);

        $this->storageResolver->invalidateCache($schoolId);
        return $this->getStorageConfig($session);
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function testStorageConnection(AuthenticatedSession $session, array $body): array
    {
        $this->requireStorageAdmin($session);
        $schoolId = $session->requireSchoolId();

        $existingRow = $this->storageResolver->loadTenantRow($schoolId);
        $driver = is_string($body['storage_driver'] ?? null)
            ? strtolower(trim($body['storage_driver']))
            : (is_array($existingRow) ? (string) ($existingRow['storage_driver'] ?? 'default') : 'default');

        if ($driver === 'default') {
            return [
                'ok' => true,
                'storage_driver' => 'default',
                'effective_driver' => $this->storage->driverName(),
                'message' => 'Aya managed storage (' . $this->storage->driverName() . ') is active and ready.',
            ];
        }

        if (!in_array($driver, ['google_drive', 's3_custom'], true)) {
            throw new ValidationException(['storage_driver' => 'Invalid storage_driver']);
        }

        $existingCreds = [];
        if (is_array($existingRow) && ($existingRow['storage_driver'] ?? '') === $driver) {
            try {
                $existingCreds = $this->storageResolver->decryptRowCredentials($existingRow);
            } catch (Throwable) {
                $existingCreds = [];
            }
        }

        $fields = [];
        $creds = $this->extractProviderCredentials($driver, $body, $existingCreds, $fields);
        if ($fields !== []) {
            throw new ValidationException($fields);
        }

        try {
            $adapter = $this->storageResolver->buildAdapterFromCredentials($schoolId, $driver, $creds);
            if ($adapter instanceof GoogleDriveStorageAdapter) {
                $probe = $adapter->testConnection();
                $message = $probe['message'];
            } else {
                $probeKey = "schools/{$schoolId}/docs/0/v1_probe_" . bin2hex(random_bytes(6)) . '.txt';
                $stream = fopen('php://temp', 'r+b');
                if (!is_resource($stream)) {
                    throw new RuntimeException('Failed to open memory stream for S3 connection probe');
                }
                $content = 'aya-s3-healthcheck-ok';
                try {
                    fwrite($stream, $content);
                    rewind($stream);
                    $adapter->putStream($probeKey, $stream, strlen($content), 'text/plain');
                } finally {
                    fclose($stream);
                }
                try {
                    $readStream = $adapter->getStream($probeKey);
                    $readBack = stream_get_contents($readStream);
                    fclose($readStream);
                    if ($readBack !== $content) {
                        throw new RuntimeException('S3 probe readback mismatch');
                    }
                } finally {
                    try {
                        $adapter->delete($probeKey);
                    } catch (Throwable) {
                    }
                }
                $message = 'Connected to custom S3 bucket (read/write/delete verified).';
            }

            if (is_array($existingRow)) {
                $this->pdo->prepare(
                    "UPDATE dms_tenant_storage_configs
                     SET connection_status = 'verified', last_tested_at = NOW(6), last_error = NULL, updated_at = NOW(6)
                     WHERE school_id = :school_id"
                )->execute([':school_id' => $schoolId]);
                $this->storageResolver->invalidateCache($schoolId);
            }

            return [
                'ok' => true,
                'storage_driver' => $driver,
                'message' => $message,
                'tested_at' => (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format(DateTimeImmutable::ATOM),
            ];
        } catch (Throwable $e) {
            if (is_array($existingRow)) {
                $this->pdo->prepare(
                    "UPDATE dms_tenant_storage_configs
                     SET connection_status = 'error', last_tested_at = NOW(6), last_error = :err, updated_at = NOW(6)
                     WHERE school_id = :school_id"
                )->execute([
                    ':err' => substr($e->getMessage(), 0, 500),
                    ':school_id' => $schoolId,
                ]);
                $this->storageResolver->invalidateCache($schoolId);
            }
            return [
                'ok' => false,
                'storage_driver' => $driver,
                'message' => $e->getMessage(),
                'tested_at' => (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format(DateTimeImmutable::ATOM),
            ];
        }
    }

    /**
     * Audits active DMS document versions against their configured storage backend to detect external deletions.
     *
     * @return array<string, mixed>
     */
    public function verifyStorageIntegrity(AuthenticatedSession $session, int $limit = 50): array
    {
        $this->requireStorageAdmin($session);
        $schoolId = $session->requireSchoolId();
        $cappedLimit = max(1, min(200, $limit));

        $stmt = $this->pdo->prepare(
            'SELECT d.document_id, d.title, dv.version_id, dv.storage_driver, dv.storage_key, dv.original_filename
             FROM dms_documents d
             INNER JOIN dms_document_versions dv ON dv.version_id = d.current_version_id
             WHERE d.school_id = :school_id AND d.is_deleted = 0
             ORDER BY d.updated_at DESC
             LIMIT :lim'
        );
        $stmt->bindValue(':school_id', $schoolId, PDO::PARAM_INT);
        $stmt->bindValue(':lim', $cappedLimit, PDO::PARAM_INT);
        $stmt->execute();

        $checked = 0;
        $healthy = 0;
        $missing = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $checked++;
            $driver = (string) ($row['storage_driver'] ?? '');
            $key = (string) ($row['storage_key'] ?? '');
            try {
                $adapter = $this->storageResolver->forVersionRead($schoolId, $driver);
                if ($adapter->exists($key)) {
                    $healthy++;
                } else {
                    $missing[] = [
                        'document_id' => (int) $row['document_id'],
                        'version_id' => (int) $row['version_id'],
                        'title' => (string) $row['title'],
                        'filename' => (string) $row['original_filename'],
                        'storage_driver' => $driver,
                    ];
                }
            } catch (Throwable $e) {
                $missing[] = [
                    'document_id' => (int) $row['document_id'],
                    'version_id' => (int) $row['version_id'],
                    'title' => (string) $row['title'],
                    'filename' => (string) $row['original_filename'],
                    'storage_driver' => $driver,
                    'error' => $e->getMessage(),
                ];
            }
        }

        return [
            'school_id' => $schoolId,
            'checked_count' => $checked,
            'healthy_count' => $healthy,
            'missing_count' => count($missing),
            'missing_documents' => $missing,
            'checked_at' => (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format(DateTimeImmutable::ATOM),
        ];
    }

    /**
     * Idempotently switches org_profile to ngo_general and seeds standard Indian NGO statutory folders & checklists.
     *
     * @return array<string, mixed>
     */
    public function seedNgoStarterPack(AuthenticatedSession $session): array
    {
        $this->requireStorageAdmin($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $this->pdo->prepare("UPDATE prime_schools SET org_profile = 'ngo_general' WHERE school_id = :school_id")
            ->execute([':school_id' => $schoolId]);

        $starterFolders = [
            ['name' => '01 Statutory & Registrations (12A / 80G / FCRA / PAN)', 'category' => 'compliance', 'visibility_scope' => 'operations_compliance'],
            ['name' => '02 Grants, Donors & CSR MoUs', 'category' => 'finance', 'visibility_scope' => 'accounts_finance'],
            ['name' => '03 Programs & Beneficiary Dossiers', 'category' => 'programs', 'visibility_scope' => 'admissions_office'],
            ['name' => '04 Staff & Volunteers HR', 'category' => 'hr', 'visibility_scope' => 'hr_confidential'],
            ['name' => '05 Audit, Vouchers & Utilization Certificates', 'category' => 'finance', 'visibility_scope' => 'accounts_finance'],
        ];

        $foldersCreated = 0;
        $findFolder = $this->pdo->prepare(
            'SELECT folder_id FROM dms_folders WHERE school_id = :school_id AND parent_folder_id IS NULL AND name = :name AND is_deleted = 0 LIMIT 1'
        );
        $insFolder = $this->pdo->prepare(
            'INSERT INTO dms_folders (school_id, parent_folder_id, name, category, visibility_scope, created_by_prime_id, created_at, updated_at)
             VALUES (:school_id, NULL, :name, :cat, :vis, :prime_id, NOW(6), NOW(6))'
        );
        foreach ($starterFolders as $f) {
            $findFolder->execute([':school_id' => $schoolId, ':name' => $f['name']]);
            if ($findFolder->fetchColumn() === false) {
                $insFolder->execute([
                    ':school_id' => $schoolId,
                    ':name' => $f['name'],
                    ':cat' => $f['category'],
                    ':vis' => $f['visibility_scope'],
                    ':prime_id' => $primeId,
                ]);
                $foldersCreated++;
            }
        }

        $starterReqs = [
            ['title' => 'FCRA Registration / Renewal Certificate', 'target_role' => 'vendor', 'dept' => 'operations_compliance', 'cat' => 'statutory', 'expiry' => 1, 'orig' => 1],
            ['title' => 'Income Tax 12A Registration Certificate', 'target_role' => 'vendor', 'dept' => 'operations_compliance', 'cat' => 'statutory', 'expiry' => 1, 'orig' => 1],
            ['title' => 'Section 80G Tax Exemption Certificate', 'target_role' => 'vendor', 'dept' => 'accounts_finance', 'cat' => 'statutory', 'expiry' => 1, 'orig' => 1],
            ['title' => 'MCA Form CSR-1 Registration', 'target_role' => 'vendor', 'dept' => 'accounts_finance', 'cat' => 'statutory', 'expiry' => 0, 'orig' => 0],
            ['title' => 'Annual CA Audit Report & ITR-7 Filing', 'target_role' => 'vendor', 'dept' => 'accounts_finance', 'cat' => 'audit', 'expiry' => 1, 'orig' => 1],
            ['title' => 'Staff / Volunteer Identity & Background Check', 'target_role' => 'staff', 'dept' => 'hr_confidential', 'cat' => 'hr', 'expiry' => 0, 'orig' => 0],
        ];

        $reqsCreated = 0;
        $findReq = $this->pdo->prepare(
            'SELECT requirement_id FROM dms_requirements WHERE school_id = :school_id AND title = :title AND is_active = 1 LIMIT 1'
        );
        $insReq = $this->pdo->prepare(
            'INSERT INTO dms_requirements
                (school_id, target_role, school_class_id, department_scope, title, category,
                 is_mandatory, requires_expiry, requires_physical_original, is_active, created_by_prime_id, created_at, updated_at)
             VALUES
                (:school_id, :role, NULL, :dept, :title, :cat, 1, :expiry, :orig, 1, :prime_id, NOW(6), NOW(6))'
        );
        foreach ($starterReqs as $r) {
            $findReq->execute([':school_id' => $schoolId, ':title' => $r['title']]);
            if ($findReq->fetchColumn() === false) {
                $insReq->execute([
                    ':school_id' => $schoolId,
                    ':role' => $r['target_role'],
                    ':dept' => $r['dept'],
                    ':title' => $r['title'],
                    ':cat' => $r['cat'],
                    ':expiry' => $r['expiry'],
                    ':orig' => $r['orig'],
                    ':prime_id' => $primeId,
                ]);
                $reqsCreated++;
            }
        }

        return [
            'school_id' => $schoolId,
            'org_profile' => 'ngo_general',
            'folders_created' => $foldersCreated,
            'requirements_created' => $reqsCreated,
        ];
    }

    private function requireStorageAdmin(AuthenticatedSession $session): void
    {
        $role = $session->requireRole();
        if (!in_array($role, ['school_admin', 'principal'], true)) {
            throw new ForbiddenException('forbidden_role', 'Only organization administrators or principals can manage DMS storage configuration');
        }
    }

    private function loadOrgProfile(int $schoolId): string
    {
        try {
            $stmt = $this->pdo->prepare('SELECT org_profile FROM prime_schools WHERE school_id = :school_id LIMIT 1');
            $stmt->execute([':school_id' => $schoolId]);
            $val = $stmt->fetchColumn();
            if (is_string($val) && in_array($val, self::VALID_ORG_PROFILES, true)) {
                return $val;
            }
        } catch (PDOException) {
            // Column may not exist on un-migrated test schemas.
        }
        return 'school';
    }

    /**
     * @param array<string, mixed> $body
     * @param array<string, mixed> $existingCreds
     * @param array<string, string> $fields
     * @return array<string, string>
     */
    private function extractProviderCredentials(string $driver, array $body, array $existingCreds, array &$fields): array
    {
        if ($driver === 'google_drive') {
            $driveId = is_string($body['drive_id'] ?? null)
                ? trim($body['drive_id'])
                : (string) ($existingCreds['drive_id'] ?? '');
            $rootFolderId = is_string($body['root_folder_id'] ?? null)
                ? trim($body['root_folder_id'])
                : (string) ($existingCreds['root_folder_id'] ?? '');
            $clientEmail = is_string($body['client_email'] ?? null)
                ? trim($body['client_email'])
                : (string) ($existingCreds['client_email'] ?? '');
            $privateKey = is_string($body['private_key'] ?? null) && trim($body['private_key']) !== ''
                ? trim($body['private_key'])
                : (string) ($existingCreds['private_key'] ?? '');

            // Allow pasting the full Google Service Account JSON directly
            if (is_string($body['service_account_json'] ?? null) && trim($body['service_account_json']) !== '') {
                $parsedSa = json_decode($body['service_account_json'], true);
                if (!is_array($parsedSa)) {
                    $fields['service_account_json'] = 'service_account_json must be valid JSON from Google Cloud Console';
                } else {
                    if (is_string($parsedSa['client_email'] ?? null) && trim($parsedSa['client_email']) !== '') {
                        $clientEmail = trim($parsedSa['client_email']);
                    }
                    if (is_string($parsedSa['private_key'] ?? null) && trim($parsedSa['private_key']) !== '') {
                        $privateKey = trim($parsedSa['private_key']);
                    }
                }
            }

            if ($rootFolderId === '' && $driveId !== '') {
                $rootFolderId = $driveId;
            }
            if ($rootFolderId === '') {
                $fields['drive_id'] = 'Google Shared Drive ID or Root Folder ID is required';
            }
            if ($clientEmail === '' || !str_contains($clientEmail, '@')) {
                $fields['client_email'] = 'Valid Google Service Account client_email is required';
            }
            if ($privateKey === '' || !str_contains($privateKey, 'BEGIN')) {
                $fields['private_key'] = 'Valid Google Service Account PEM private_key is required';
            }

            return [
                'drive_id' => $driveId,
                'root_folder_id' => $rootFolderId,
                'client_email' => $clientEmail,
                'private_key' => $privateKey,
            ];
        }

        // s3_custom
        $endpoint = is_string($body['endpoint'] ?? null)
            ? rtrim(trim($body['endpoint']), '/')
            : (string) ($existingCreds['endpoint'] ?? '');
        $bucket = is_string($body['bucket'] ?? null)
            ? trim($body['bucket'])
            : (string) ($existingCreds['bucket'] ?? '');
        $region = is_string($body['region'] ?? null) && trim($body['region']) !== ''
            ? trim($body['region'])
            : ((string) ($existingCreds['region'] ?? '') !== '' ? (string) $existingCreds['region'] : 'auto');
        $accessKey = is_string($body['access_key'] ?? null) && trim($body['access_key']) !== ''
            ? trim($body['access_key'])
            : (string) ($existingCreds['access_key'] ?? '');
        $secretKey = is_string($body['secret_key'] ?? null) && trim($body['secret_key']) !== ''
            ? trim($body['secret_key'])
            : (string) ($existingCreds['secret_key'] ?? '');

        if ($endpoint === '' || !preg_match('#^https?://#i', $endpoint)) {
            $fields['endpoint'] = 'Valid S3-compatible https:// endpoint URL is required';
        }
        if ($bucket === '') {
            $fields['bucket'] = 'Bucket name is required';
        }
        if ($accessKey === '') {
            $fields['access_key'] = 'Access key ID is required';
        }
        if ($secretKey === '') {
            $fields['secret_key'] = 'Secret access key is required';
        }

        return [
            'endpoint' => $endpoint,
            'bucket' => $bucket,
            'region' => $region,
            'access_key' => $accessKey,
            'secret_key' => $secretKey,
        ];
    }

    private function maskSecret(string $val): string
    {
        $len = strlen($val);
        if ($len === 0) {
            return '';
        }
        if ($len <= 6) {
            return str_repeat('*', $len);
        }
        return substr($val, 0, 4) . str_repeat('*', max(4, $len - 6)) . substr($val, -2);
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
}
