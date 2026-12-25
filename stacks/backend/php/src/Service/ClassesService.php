<?php

declare(strict_types=1);

namespace Aya\Service;

use Aya\Security\AuthContextService;
use Aya\Security\AuthenticatedSession;
use PDO;

final class ClassesService
{
    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService
    ) {
    }

    /**
     * @return array<string, mixed>
     */
    public function listBySchool(AuthenticatedSession $session, int $schoolId): array
    {
        $this->authService->assertSchoolMember($session->userId, $schoolId);

        $classStmt = $this->pdo->prepare(
            'SELECT school_class_id, school_id, COALESCE(class_name, "") AS class_name, class_abb
             FROM school_class
             WHERE school_id = :school_id
               AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY school_class_id ASC'
        );
        $classStmt->execute([':school_id' => $schoolId]);
        $classRows = $classStmt->fetchAll(PDO::FETCH_ASSOC);

        $divStmt = $this->pdo->prepare(
            'SELECT school_div_id, school_class_id, COALESCE(div_name, "") AS div_name, div_abb
             FROM school_div
             WHERE school_id = :school_id
               AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY school_div_id ASC'
        );
        $divStmt->execute([':school_id' => $schoolId]);
        $divRows = $divStmt->fetchAll(PDO::FETCH_ASSOC);

        /** @var array<int, list<array<string, int|string|null>>> $divsByClass */
        $divsByClass = [];
        foreach ($divRows as $div) {
            $cid = (int) $div['school_class_id'];
            $divsByClass[$cid][] = [
                'school_div_id' => (int) $div['school_div_id'],
                'div_name' => (string) $div['div_name'],
                'div_abb' => is_string($div['div_abb'] ?? null) ? $div['div_abb'] : null,
            ];
        }

        $classes = [];
        foreach ($classRows as $cls) {
            $cid = (int) $cls['school_class_id'];
            $classes[] = [
                'school_class_id' => $cid,
                'school_id' => (int) $cls['school_id'],
                'class_name' => (string) $cls['class_name'],
                'class_abb' => is_string($cls['class_abb'] ?? null) ? $cls['class_abb'] : null,
                'divisions' => $divsByClass[$cid] ?? [],
            ];
        }

        return [
            'school_id' => $schoolId,
            'classes' => $classes,
        ];
    }
}
