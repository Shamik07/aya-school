<?php

declare(strict_types=1);

namespace Aya\Service;

use Aya\Exception\ForbiddenException;
use Aya\Exception\NotFoundException;
use Aya\Exception\ValidationException;
use Aya\Security\AuthContextService;
use Aya\Security\AuthenticatedSession;
use PDO;
use RuntimeException;
use Throwable;

final class CampusErpService
{
    public const CURRICULUM_LEVELS = [
        'streams',
        'courses',
        'years',
        'sems',
        'units',
        'subjects',
        'chapters',
    ];

    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService
    ) {
    }

    // =========================================================================
    // S1.4 — 7-Level App Structure Master Curriculum CRUD
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function getCurriculumTree(AuthenticatedSession $session): array
    {
        $session->requireRole();

        $streams = $this->fetchRows('SELECT stream_id, stream_title, stream_abbreviation, stream_description FROM stream WHERE (is_deleted = 0 OR is_deleted IS NULL) ORDER BY stream_id ASC');
        $courses = $this->fetchRows('SELECT course_id, stream_id, course_title, course_abbreviation, course_description FROM courses WHERE (is_deleted = 0 OR is_deleted IS NULL) ORDER BY course_id ASC');
        $years = $this->fetchRows('SELECT course_year_id, course_id, course_year_title, course_year_abbreviation, course_year_description, COALESCE(has_course_sem, 0) AS has_course_sem FROM course_year WHERE (is_deleted = 0 OR is_deleted IS NULL) ORDER BY course_year_id ASC');
        $sems = $this->fetchRows('SELECT course_sem_id, course_year_id, course_sem_title, course_sem_abbreviation, course_sem_description, COALESCE(has_course_unit, 0) AS has_course_unit FROM course_sem WHERE (is_deleted = 0 OR is_deleted IS NULL) ORDER BY course_sem_id ASC');
        $units = $this->fetchRows('SELECT course_unit_id, course_sem_id, course_unit_title, course_unit_abbreviation, course_unit_description FROM course_unit WHERE (is_deleted = 0 OR is_deleted IS NULL) ORDER BY course_unit_id ASC');
        $subjects = $this->fetchRows('SELECT subject_id, course_id, course_year_id, subject_title, subject_abb, subject_description, COALESCE(is_optional, 0) AS is_optional FROM subjects WHERE (is_deleted = 0 OR is_deleted IS NULL) ORDER BY subject_id ASC');
        $chapters = $this->fetchRows('SELECT chapter_id, subject_id, chapter_title, chapter_description, chapter_position FROM chapters WHERE (is_deleted = 0 OR is_deleted IS NULL) ORDER BY COALESCE(chapter_position, 999) ASC, chapter_id ASC');
        $subSemLinks = $this->fetchRows('SELECT subject_id, course_sem_id FROM subject_course_sem');
        $subUnitLinks = $this->fetchRows('SELECT subject_id, course_unit_id FROM subject_course_unit');

        $chaptersBySubject = [];
        foreach ($chapters as $ch) {
            $sid = (int) $ch['subject_id'];
            $chaptersBySubject[$sid][] = [
                'chapter_id' => (int) $ch['chapter_id'],
                'subject_id' => $sid,
                'title' => (string) $ch['chapter_title'],
                'description' => (string) $ch['chapter_description'],
                'position' => $ch['chapter_position'] !== null ? (int) $ch['chapter_position'] : 1,
            ];
        }

        $subjectsById = [];
        $subjectsByYear = [];
        foreach ($subjects as $sub) {
            $sid = (int) $sub['subject_id'];
            $yid = (int) $sub['course_year_id'];
            $node = [
                'subject_id' => $sid,
                'course_id' => (int) $sub['course_id'],
                'course_year_id' => $yid,
                'title' => (string) $sub['subject_title'],
                'abbreviation' => (string) $sub['subject_abb'],
                'description' => (string) $sub['subject_description'],
                'is_optional' => (int) $sub['is_optional'] === 1,
                'chapters' => $chaptersBySubject[$sid] ?? [],
            ];
            $subjectsById[$sid] = $node;
            $subjectsByYear[$yid][] = $node;
        }

        $subjectsByUnit = [];
        foreach ($subUnitLinks as $link) {
            $sid = (int) $link['subject_id'];
            $uid = (int) $link['course_unit_id'];
            if (isset($subjectsById[$sid])) {
                $subjectsByUnit[$uid][] = $subjectsById[$sid];
            }
        }

        $subjectsBySem = [];
        foreach ($subSemLinks as $link) {
            $sid = (int) $link['subject_id'];
            $semId = (int) $link['course_sem_id'];
            if (isset($subjectsById[$sid])) {
                $subjectsBySem[$semId][] = $subjectsById[$sid];
            }
        }

        $unitsBySem = [];
        foreach ($units as $u) {
            $uid = (int) $u['course_unit_id'];
            $semId = (int) $u['course_sem_id'];
            $unitsBySem[$semId][] = [
                'course_unit_id' => $uid,
                'course_sem_id' => $semId,
                'title' => (string) ($u['course_unit_title'] ?? ''),
                'abbreviation' => (string) ($u['course_unit_abbreviation'] ?? ''),
                'description' => is_string($u['course_unit_description'] ?? null) ? $u['course_unit_description'] : null,
                'subjects' => $subjectsByUnit[$uid] ?? [],
            ];
        }

        $semsByYear = [];
        foreach ($sems as $s) {
            $semId = (int) $s['course_sem_id'];
            $yid = (int) $s['course_year_id'];
            $semsByYear[$yid][] = [
                'course_sem_id' => $semId,
                'course_year_id' => $yid,
                'title' => (string) $s['course_sem_title'],
                'abbreviation' => (string) $s['course_sem_abbreviation'],
                'description' => is_string($s['course_sem_description'] ?? null) ? $s['course_sem_description'] : null,
                'units' => $unitsBySem[$semId] ?? [],
                'subjects' => $subjectsBySem[$semId] ?? [],
            ];
        }

        $yearsByCourse = [];
        foreach ($years as $y) {
            $yid = (int) $y['course_year_id'];
            $cid = (int) $y['course_id'];
            $yearsByCourse[$cid][] = [
                'course_year_id' => $yid,
                'course_id' => $cid,
                'title' => (string) $y['course_year_title'],
                'abbreviation' => (string) $y['course_year_abbreviation'],
                'description' => is_string($y['course_year_description'] ?? null) ? $y['course_year_description'] : null,
                'sems' => $semsByYear[$yid] ?? [],
                'subjects' => $subjectsByYear[$yid] ?? [],
            ];
        }

        $coursesByStream = [];
        foreach ($courses as $c) {
            $cid = (int) $c['course_id'];
            $stid = (int) $c['stream_id'];
            $coursesByStream[$stid][] = [
                'course_id' => $cid,
                'stream_id' => $stid,
                'title' => (string) $c['course_title'],
                'abbreviation' => (string) $c['course_abbreviation'],
                'description' => is_string($c['course_description'] ?? null) ? $c['course_description'] : null,
                'years' => $yearsByCourse[$cid] ?? [],
            ];
        }

        $tree = [];
        foreach ($streams as $st) {
            $stid = (int) $st['stream_id'];
            $tree[] = [
                'stream_id' => $stid,
                'title' => (string) $st['stream_title'],
                'abbreviation' => (string) $st['stream_abbreviation'],
                'description' => is_string($st['stream_description'] ?? null) ? $st['stream_description'] : null,
                'courses' => $coursesByStream[$stid] ?? [],
            ];
        }

        return [
            'levels' => self::CURRICULUM_LEVELS,
            'streams' => $tree,
        ];
    }

    /**
     * @param array<string, mixed> $filters
     * @return array<string, mixed>
     */
    public function listCurriculumLevel(AuthenticatedSession $session, string $level, array $filters): array
    {
        $session->requireRole();
        $level = $this->assertValidCurriculumLevel($level);

        $params = [];
        $sql = match ($level) {
            'streams' => 'SELECT stream_id AS id, stream_id, stream_title AS title, stream_abbreviation AS abbreviation, stream_description AS description FROM stream WHERE (is_deleted = 0 OR is_deleted IS NULL)',
            'courses' => 'SELECT course_id AS id, course_id, stream_id, course_title AS title, course_abbreviation AS abbreviation, course_description AS description FROM courses WHERE (is_deleted = 0 OR is_deleted IS NULL)',
            'years' => 'SELECT course_year_id AS id, course_year_id, course_id, course_year_title AS title, course_year_abbreviation AS abbreviation, course_year_description AS description, COALESCE(has_course_sem, 0) AS has_course_sem FROM course_year WHERE (is_deleted = 0 OR is_deleted IS NULL)',
            'sems' => 'SELECT course_sem_id AS id, course_sem_id, course_year_id, course_sem_title AS title, course_sem_abbreviation AS abbreviation, course_sem_description AS description, COALESCE(has_course_unit, 0) AS has_course_unit FROM course_sem WHERE (is_deleted = 0 OR is_deleted IS NULL)',
            'units' => 'SELECT course_unit_id AS id, course_unit_id, course_sem_id, COALESCE(course_unit_title, "") AS title, COALESCE(course_unit_abbreviation, "") AS abbreviation, course_unit_description AS description FROM course_unit WHERE (is_deleted = 0 OR is_deleted IS NULL)',
            'subjects' => 'SELECT s.subject_id AS id, s.subject_id, s.course_id, s.course_year_id, s.subject_title AS title, s.subject_abb AS abbreviation, s.subject_description AS description, COALESCE(s.is_optional, 0) AS is_optional FROM subjects s WHERE (s.is_deleted = 0 OR s.is_deleted IS NULL)',
            'chapters' => 'SELECT chapter_id AS id, chapter_id, subject_id, chapter_title AS title, chapter_description AS description, chapter_position AS position FROM chapters WHERE (is_deleted = 0 OR is_deleted IS NULL)',
        };

        if ($level === 'courses' && ($sid = $this->toPositiveInt($filters['stream_id'] ?? null)) !== null) {
            $sql .= ' AND stream_id = :stream_id';
            $params[':stream_id'] = $sid;
        }
        if ($level === 'years' && ($cid = $this->toPositiveInt($filters['course_id'] ?? null)) !== null) {
            $sql .= ' AND course_id = :course_id';
            $params[':course_id'] = $cid;
        }
        if ($level === 'sems' && ($yid = $this->toPositiveInt($filters['course_year_id'] ?? null)) !== null) {
            $sql .= ' AND course_year_id = :course_year_id';
            $params[':course_year_id'] = $yid;
        }
        if ($level === 'units' && ($semId = $this->toPositiveInt($filters['course_sem_id'] ?? null)) !== null) {
            $sql .= ' AND course_sem_id = :course_sem_id';
            $params[':course_sem_id'] = $semId;
        }
        if ($level === 'subjects') {
            if (($yid = $this->toPositiveInt($filters['course_year_id'] ?? null)) !== null) {
                $sql .= ' AND s.course_year_id = :course_year_id';
                $params[':course_year_id'] = $yid;
            }
            if (($semId = $this->toPositiveInt($filters['course_sem_id'] ?? null)) !== null) {
                $sql .= ' AND EXISTS (SELECT 1 FROM subject_course_sem scs WHERE scs.subject_id = s.subject_id AND scs.course_sem_id = :course_sem_id)';
                $params[':course_sem_id'] = $semId;
            }
            if (($uid = $this->toPositiveInt($filters['course_unit_id'] ?? null)) !== null) {
                $sql .= ' AND EXISTS (SELECT 1 FROM subject_course_unit scu WHERE scu.subject_id = s.subject_id AND scu.course_unit_id = :course_unit_id)';
                $params[':course_unit_id'] = $uid;
            }
        }
        if ($level === 'chapters' && ($subId = $this->toPositiveInt($filters['subject_id'] ?? null)) !== null) {
            $sql .= ' AND subject_id = :subject_id';
            $params[':subject_id'] = $subId;
        }

        $sql .= ' ORDER BY id ASC';
        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $items = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $items[] = $this->normalizeCurriculumRow($level, $row);
        }

        return [
            'level' => $level,
            'items' => $items,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createCurriculumItem(AuthenticatedSession $session, string $level, array $body): array
    {
        $level = $this->assertValidCurriculumLevel($level);
        $this->requireCurriculumEditor($session, $level);
        $primeId = $session->requirePrimeId();

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $abbRaw = is_string($body['abbreviation'] ?? ($body['abb'] ?? null))
            ? trim((string) ($body['abbreviation'] ?? $body['abb']))
            : strtoupper(substr(preg_replace('/[^A-Za-z0-9]/', '', $title) ?: 'CUR', 0, 3));
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';

        if ($title === '' || strlen($title) > 255) {
            throw new ValidationException(['title' => 'title must be 1..255 characters']);
        }

        $id = 0;
        switch ($level) {
            case 'streams':
                $abb = substr($abbRaw !== '' ? $abbRaw : 'STR', 0, 10);
                $stmt = $this->pdo->prepare(
                    'INSERT INTO stream (stream_title, stream_abbreviation, stream_description, is_deleted, created_by_user_prime_id, date_created, date_modified)
                     VALUES (:title, :abb, :desc, 0, :pid, NOW(6), NOW(6))'
                );
                $stmt->execute([':title' => $title, ':abb' => $abb, ':desc' => $description !== '' ? $description : null, ':pid' => $primeId]);
                $id = (int) $this->pdo->lastInsertId();
                break;

            case 'courses':
                $streamId = $this->toPositiveInt($body['stream_id'] ?? null);
                if ($streamId === null || !$this->rowExists('stream', 'stream_id', $streamId)) {
                    throw new ValidationException(['stream_id' => 'Valid stream_id is required']);
                }
                $abb = substr($abbRaw !== '' ? $abbRaw : 'CRS', 0, 10);
                $stmt = $this->pdo->prepare(
                    'INSERT INTO courses (course_title, course_abbreviation, stream_id, course_description, is_deleted, created_by_user_prime_id, date_created, date_modified)
                     VALUES (:title, :abb, :stream_id, :desc, 0, :pid, NOW(6), NOW(6))'
                );
                $stmt->execute([':title' => $title, ':abb' => $abb, ':stream_id' => $streamId, ':desc' => $description !== '' ? $description : null, ':pid' => $primeId]);
                $id = (int) $this->pdo->lastInsertId();
                break;

            case 'years':
                $courseId = $this->toPositiveInt($body['course_id'] ?? null);
                if ($courseId === null || !$this->rowExists('courses', 'course_id', $courseId)) {
                    throw new ValidationException(['course_id' => 'Valid course_id is required']);
                }
                $abb = substr($abbRaw !== '' ? $abbRaw : 'YR', 0, 10);
                $stmt = $this->pdo->prepare(
                    'INSERT INTO course_year (course_year_title, course_year_abbreviation, course_id, has_course_sem, course_year_description, is_deleted, created_by_user_prime_id, date_created, date_modified)
                     VALUES (:title, :abb, :course_id, 1, :desc, 0, :pid, NOW(6), NOW(6))'
                );
                $stmt->execute([':title' => $title, ':abb' => $abb, ':course_id' => $courseId, ':desc' => $description !== '' ? $description : null, ':pid' => $primeId]);
                $id = (int) $this->pdo->lastInsertId();
                break;

            case 'sems':
                $yearId = $this->toPositiveInt($body['course_year_id'] ?? null);
                if ($yearId === null || !$this->rowExists('course_year', 'course_year_id', $yearId)) {
                    throw new ValidationException(['course_year_id' => 'Valid course_year_id is required']);
                }
                $abb = substr($abbRaw !== '' ? $abbRaw : 'SEM', 0, 10);
                $stmt = $this->pdo->prepare(
                    'INSERT INTO course_sem (course_sem_title, course_sem_abbreviation, course_sem_description, course_year_id, has_course_unit, is_deleted, created_by_user_prime_id, date_created, date_modified)
                     VALUES (:title, :abb, :desc, :year_id, 1, 0, :pid, NOW(6), NOW(6))'
                );
                $stmt->execute([':title' => $title, ':abb' => $abb, ':desc' => $description !== '' ? $description : null, ':year_id' => $yearId, ':pid' => $primeId]);
                $id = (int) $this->pdo->lastInsertId();
                break;

            case 'units':
                $semId = $this->toPositiveInt($body['course_sem_id'] ?? null);
                if ($semId === null || !$this->rowExists('course_sem', 'course_sem_id', $semId)) {
                    throw new ValidationException(['course_sem_id' => 'Valid course_sem_id is required']);
                }
                $abb = substr($abbRaw !== '' ? $abbRaw : 'UNT', 0, 10);
                $stmt = $this->pdo->prepare(
                    'INSERT INTO course_unit (course_sem_id, course_unit_title, course_unit_abbreviation, course_unit_description, is_deleted, created_by_user_prime_id, date_created, date_modified)
                     VALUES (:sem_id, :title, :abb, :desc, 0, :pid, NOW(6), NOW(6))'
                );
                $stmt->execute([':sem_id' => $semId, ':title' => $title, ':abb' => $abb, ':desc' => $description !== '' ? $description : null, ':pid' => $primeId]);
                $id = (int) $this->pdo->lastInsertId();
                break;

            case 'subjects':
                $yearId = $this->toPositiveInt($body['course_year_id'] ?? null);
                if ($yearId === null) {
                    throw new ValidationException(['course_year_id' => 'Valid course_year_id is required']);
                }
                $yrStmt = $this->pdo->prepare('SELECT course_id FROM course_year WHERE course_year_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
                $yrStmt->execute([':id' => $yearId]);
                $inferredCourseId = $yrStmt->fetchColumn();
                if ($inferredCourseId === false) {
                    throw new ValidationException(['course_year_id' => 'course_year_id not found']);
                }
                $courseId = $this->toPositiveInt($body['course_id'] ?? null) ?? (int) $inferredCourseId;
                $semId = $this->toPositiveInt($body['course_sem_id'] ?? null);
                $unitId = $this->toPositiveInt($body['course_unit_id'] ?? null);
                $isOptional = !empty($body['is_optional']) ? 1 : 0;
                $providedAbb = is_string($body['abbreviation'] ?? ($body['abb'] ?? null))
                    ? trim((string) ($body['abbreviation'] ?? $body['abb']))
                    : '';
                if ($providedAbb !== '' && mb_strlen($providedAbb) > 3) {
                    throw new ValidationException(['abbreviation' => 'Subject abbreviation must be 3 characters or fewer']);
                }
                $abb = mb_substr($abbRaw !== '' ? $abbRaw : 'SUB', 0, 3);

                $stmt = $this->pdo->prepare(
                    'INSERT INTO subjects (is_optional, subject_title, subject_abb, subject_description, course_id, course_year_id, is_deleted, has_course_sem, has_course_unit, quiz_difficulty_gradient, date_created, date_modified, created_by_user_prime_id)
                     VALUES (:opt, :title, :abb, :desc, :cid, :yid, 0, :hsem, :hunit, 925, NOW(6), NOW(6), :pid)'
                );
                $stmt->execute([
                    ':opt' => $isOptional,
                    ':title' => $title,
                    ':abb' => $abb,
                    ':desc' => $description !== '' ? $description : $title,
                    ':cid' => $courseId,
                    ':yid' => $yearId,
                    ':hsem' => $semId !== null ? 1 : 0,
                    ':hunit' => $unitId !== null ? 1 : 0,
                    ':pid' => $primeId,
                ]);
                $id = (int) $this->pdo->lastInsertId();

                if ($semId !== null && $this->rowExists('course_sem', 'course_sem_id', $semId)) {
                    $this->pdo->prepare('INSERT INTO subject_course_sem (subject_id, course_sem_id, date_created, date_modified) VALUES (:sid, :sem, NOW(6), NOW(6))')
                        ->execute([':sid' => $id, ':sem' => $semId]);
                }
                if ($unitId !== null && $this->rowExists('course_unit', 'course_unit_id', $unitId)) {
                    $this->pdo->prepare('INSERT INTO subject_course_unit (subject_id, course_unit_id, date_created, date_modified) VALUES (:sid, :unit, NOW(6), NOW(6))')
                        ->execute([':sid' => $id, ':unit' => $unitId]);
                }
                break;

            case 'chapters':
                $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);
                if ($subjectId === null || !$this->rowExists('subjects', 'subject_id', $subjectId)) {
                    throw new ValidationException(['subject_id' => 'Valid subject_id is required']);
                }
                $position = $this->toPositiveInt($body['position'] ?? null) ?? 1;
                $stmt = $this->pdo->prepare(
                    'INSERT INTO chapters (chapter_title, chapter_description, subject_id, chapter_position, is_deleted, quiz_difficulty_gradient, created_by_user_prime_id, date_created, date_modified)
                     VALUES (:title, :desc, :sid, :pos, 0, 925, :pid, NOW(6), NOW(6))'
                );
                $stmt->execute([
                    ':title' => $title,
                    ':desc' => $description !== '' ? $description : $title,
                    ':sid' => $subjectId,
                    ':pos' => $position,
                    ':pid' => $primeId,
                ]);
                $id = (int) $this->pdo->lastInsertId();
                break;
        }

        return [
            'level' => $level,
            'item' => $this->fetchCurriculumItemOrFail($level, $id),
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateCurriculumItem(AuthenticatedSession $session, string $level, ?int $itemId, array $body): array
    {
        $level = $this->assertValidCurriculumLevel($level);
        $this->requireCurriculumEditor($session, $level);
        $id = $itemId ?? $this->resolveIdFromBody($body, $level);
        $this->fetchCurriculumItemOrFail($level, $id);

        [$table, $pk, $titleCol, $abbCol, $descCol, $abbMax] = $this->curriculumTableMeta($level);

        $updates = ['date_modified = NOW(6)'];
        $params = [':id' => $id];

        if (isset($body['title']) && is_string($body['title'])) {
            $t = trim($body['title']);
            if ($t === '' || strlen($t) > 255) {
                throw new ValidationException(['title' => 'title must be 1..255 characters']);
            }
            $updates[] = "{$titleCol} = :title";
            $params[':title'] = $t;
        }
        $rawAbb = $body['abbreviation'] ?? ($body['abb'] ?? null);
        if ($abbCol !== null && is_string($rawAbb) && trim($rawAbb) !== '') {
            $trimmedAbb = trim($rawAbb);
            if ($level === 'subjects' && mb_strlen($trimmedAbb) > $abbMax) {
                throw new ValidationException(['abbreviation' => "Subject abbreviation must be {$abbMax} characters or fewer"]);
            }
            $updates[] = "{$abbCol} = :abb";
            $params[':abb'] = mb_substr($trimmedAbb, 0, $abbMax);
        }
        if (array_key_exists('description', $body) && (is_string($body['description']) || $body['description'] === null)) {
            $desc = is_string($body['description']) ? trim($body['description']) : '';
            $updates[] = "{$descCol} = :desc";
            $params[':desc'] = ($desc === '' && !in_array($level, ['subjects', 'chapters'], true)) ? null : $desc;
        }
        if ($level === 'chapters' && isset($body['position'])) {
            $pos = $this->toPositiveInt($body['position']);
            if ($pos !== null) {
                $updates[] = 'chapter_position = :pos';
                $params[':pos'] = $pos;
            }
        }

        $sql = "UPDATE {$table} SET " . implode(', ', $updates) . " WHERE {$pk} = :id";
        $this->pdo->prepare($sql)->execute($params);

        return [
            'level' => $level,
            'item' => $this->fetchCurriculumItemOrFail($level, $id),
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function deleteCurriculumItem(AuthenticatedSession $session, string $level, ?int $itemId, array $body = []): array
    {
        $level = $this->assertValidCurriculumLevel($level);
        $this->requireCurriculumEditor($session, $level);
        $id = $itemId ?? $this->resolveIdFromBody($body, $level);
        $this->fetchCurriculumItemOrFail($level, $id);

        [$table, $pk] = $this->curriculumTableMeta($level);
        $this->pdo->prepare("UPDATE {$table} SET is_deleted = 1, date_modified = NOW(6) WHERE {$pk} = :id")
            ->execute([':id' => $id]);

        return [
            'deleted' => true,
            'level' => $level,
            'id' => $id,
        ];
    }

    // =========================================================================
    // S1.5 — School Structure CRUD (Classes, Divisions, Monitors, Classrooms, Allocations)
    // =========================================================================

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createSchoolClass(AuthenticatedSession $session, int $schoolId, array $body): array
    {
        $primeId = $this->requireSchoolStructureEditor($session, $schoolId);

        $className = is_string($body['class_name'] ?? ($body['title'] ?? null))
            ? trim((string) ($body['class_name'] ?? $body['title']))
            : '';
        $courseYearId = $this->toPositiveInt($body['course_year_id'] ?? null);
        $classAbb = is_string($body['class_abb'] ?? null) && trim($body['class_abb']) !== ''
            ? substr(trim($body['class_abb']), 0, 3)
            : strtoupper(substr(preg_replace('/[^A-Za-z0-9]/', '', $className) ?: 'CLS', 0, 3));
        $description = is_string($body['class_description'] ?? ($body['description'] ?? null))
            ? trim((string) ($body['class_description'] ?? $body['description']))
            : null;
        $startDate = is_string($body['academic_year_start'] ?? null) && preg_match('/^\d{4}-\d{2}-\d{2}$/', trim($body['academic_year_start'])) === 1
            ? trim($body['academic_year_start'])
            : '2026-04-01';
        $endDate = is_string($body['academic_year_end'] ?? null) && preg_match('/^\d{4}-\d{2}-\d{2}$/', trim($body['academic_year_end'])) === 1
            ? trim($body['academic_year_end'])
            : '2027-03-31';

        if ($className === '') {
            throw new ValidationException(['class_name' => 'class_name is required']);
        }
        if ($courseYearId === null) {
            $firstYear = $this->pdo->query('SELECT course_year_id FROM course_year WHERE (is_deleted = 0 OR is_deleted IS NULL) ORDER BY course_year_id ASC LIMIT 1');
            $val = $firstYear !== false ? $firstYear->fetchColumn() : false;
            if ($val === false) {
                throw new ValidationException(['course_year_id' => 'Valid course_year_id is required']);
            }
            $courseYearId = (int) $val;
        } elseif (!$this->rowExists('course_year', 'course_year_id', $courseYearId)) {
            throw new ValidationException(['course_year_id' => 'course_year_id not found']);
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO school_class
                (course_year_id, school_id, class_name, class_description, academic_year_start, academic_year_end,
                 student_chat_room, guardian_chat_room, class_abb, is_class_expired, is_deleted,
                 created_by_user_prime_id, date_created, date_modified)
             VALUES
                (:cyid, :sid, :name, :desc, :ystart, :yend, "", "", :abb, 0, 0, :pid, NOW(6), NOW(6))'
        );
        $ins->execute([
            ':cyid' => $courseYearId,
            ':sid' => $schoolId,
            ':name' => $className,
            ':desc' => $description,
            ':ystart' => $startDate,
            ':yend' => $endDate,
            ':abb' => $classAbb,
            ':pid' => $primeId,
        ]);
        $classId = (int) $this->pdo->lastInsertId();

        $cls = $this->fetchSchoolClassOrFail($schoolId, $classId);
        return ['class' => $cls, 'school_class' => $cls];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateSchoolClass(AuthenticatedSession $session, int $schoolId, ?int $classId, array $body): array
    {
        $this->requireSchoolStructureEditor($session, $schoolId);
        $id = $classId ?? $this->toPositiveInt($body['school_class_id'] ?? ($body['id'] ?? null));
        if ($id === null) {
            throw new ValidationException(['school_class_id' => 'school_class_id is required']);
        }
        $this->fetchSchoolClassOrFail($schoolId, $id);

        $updates = ['date_modified = NOW(6)'];
        $params = [':id' => $id, ':sid' => $schoolId];

        if (isset($body['class_name']) && is_string($body['class_name']) && trim($body['class_name']) !== '') {
            $updates[] = 'class_name = :name';
            $params[':name'] = trim($body['class_name']);
        }
        if (isset($body['class_abb']) && is_string($body['class_abb']) && trim($body['class_abb']) !== '') {
            $updates[] = 'class_abb = :abb';
            $params[':abb'] = substr(trim($body['class_abb']), 0, 3);
        }
        if (array_key_exists('class_description', $body)) {
            $updates[] = 'class_description = :desc';
            $params[':desc'] = is_string($body['class_description']) ? trim($body['class_description']) : null;
        }

        $this->pdo->prepare('UPDATE school_class SET ' . implode(', ', $updates) . ' WHERE school_class_id = :id AND school_id = :sid')
            ->execute($params);

        $cls = $this->fetchSchoolClassOrFail($schoolId, $id);
        return ['class' => $cls, 'school_class' => $cls];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function deleteSchoolClass(AuthenticatedSession $session, int $schoolId, ?int $classId, array $body = []): array
    {
        $this->requireSchoolStructureEditor($session, $schoolId);
        $id = $classId ?? $this->toPositiveInt($body['school_class_id'] ?? ($body['id'] ?? null));
        if ($id === null) {
            throw new ValidationException(['school_class_id' => 'school_class_id is required']);
        }
        $this->fetchSchoolClassOrFail($schoolId, $id);

        $this->pdo->prepare('UPDATE school_class SET is_deleted = 1, date_modified = NOW(6) WHERE school_class_id = :id AND school_id = :sid')
            ->execute([':id' => $id, ':sid' => $schoolId]);

        return ['deleted' => true, 'school_class_id' => $id];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createSchoolDivision(AuthenticatedSession $session, int $schoolId, array $body): array
    {
        $primeId = $this->requireSchoolStructureEditor($session, $schoolId);

        $classId = $this->toPositiveInt($body['school_class_id'] ?? null);
        $divName = is_string($body['div_name'] ?? ($body['title'] ?? ($body['name'] ?? null)))
            ? trim((string) ($body['div_name'] ?? ($body['title'] ?? $body['name'])))
            : '';
        if ($classId === null) {
            throw new ValidationException(['school_class_id' => 'school_class_id is required']);
        }
        if ($divName === '') {
            throw new ValidationException(['div_name' => 'div_name (or title) is required']);
        }
        $this->fetchSchoolClassOrFail($schoolId, $classId);

        $rawAbb = $body['div_abb'] ?? ($body['abbreviation'] ?? ($body['abb'] ?? null));
        $divAbb = is_string($rawAbb) && trim($rawAbb) !== ''
            ? substr(trim($rawAbb), 0, 3)
            : strtoupper(substr(preg_replace('/[^A-Za-z0-9]/', '', $divName) ?: 'DIV', 0, 3));
        $desc = is_string($body['div_description'] ?? null) ? trim($body['div_description']) : null;
        $imgLink = is_string($body['div_image_link'] ?? null) && trim($body['div_image_link']) !== '' ? trim($body['div_image_link']) : null;
        $hasLecture = !empty($body['has_lecture_attendance']) ? 1 : 0;

        $ins = $this->pdo->prepare(
            'INSERT INTO school_div
                (school_id, school_class_id, auto_attendance, student_chat_room, guardian_chat_room,
                 div_name, div_description, div_abb, div_image_link, div_has_image, has_lecture_attendance,
                 class_teacher_selected, is_deleted, created_by_user_prime_id, date_created, date_modified)
             VALUES
                (:sid, :cid, 0, "", "", :name, :desc, :abb, :img, :has_img, :has_lec, 0, 0, :pid, NOW(6), NOW(6))'
        );
        $ins->execute([
            ':sid' => $schoolId,
            ':cid' => $classId,
            ':name' => $divName,
            ':desc' => $desc,
            ':abb' => $divAbb,
            ':img' => $imgLink,
            ':has_img' => $imgLink !== null ? 1 : 0,
            ':has_lec' => $hasLecture,
            ':pid' => $primeId,
        ]);
        $divId = (int) $this->pdo->lastInsertId();

        if ($imgLink !== null) {
            $this->pdo->prepare(
                'INSERT INTO school_div_images (school_div_id, title, image_link, is_deleted, created_by_user_prime_id, date_created, date_modified)
                 VALUES (:did, :title, :img, 0, :pid, NOW(6), NOW(6))'
            )->execute([':did' => $divId, ':title' => $divName, ':img' => $imgLink, ':pid' => $primeId]);
        }

        return ['division' => $this->fetchDivisionDetailOrFail($schoolId, $divId)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateSchoolDivision(AuthenticatedSession $session, int $schoolId, ?int $divId, array $body): array
    {
        $primeId = $this->requireSchoolStructureEditor($session, $schoolId);
        $id = $divId ?? $this->toPositiveInt($body['school_div_id'] ?? ($body['id'] ?? null));
        if ($id === null) {
            throw new ValidationException(['school_div_id' => 'school_div_id is required']);
        }
        $this->authService->assertDivisionInSchool($id, $schoolId);

        $updates = ['date_modified = NOW(6)'];
        $params = [':id' => $id, ':sid' => $schoolId];

        $rawName = $body['div_name'] ?? ($body['title'] ?? ($body['name'] ?? null));
        if (is_string($rawName) && trim($rawName) !== '') {
            $updates[] = 'div_name = :name';
            $params[':name'] = trim($rawName);
        }
        $rawUpdAbb = $body['div_abb'] ?? ($body['abbreviation'] ?? ($body['abb'] ?? null));
        if (is_string($rawUpdAbb) && trim($rawUpdAbb) !== '') {
            $updates[] = 'div_abb = :abb';
            $params[':abb'] = substr(trim($rawUpdAbb), 0, 3);
        }
        if (array_key_exists('div_description', $body)) {
            $updates[] = 'div_description = :desc';
            $params[':desc'] = is_string($body['div_description']) ? trim($body['div_description']) : null;
        }
        if (array_key_exists('div_image_link', $body)) {
            $img = is_string($body['div_image_link']) && trim($body['div_image_link']) !== '' ? trim($body['div_image_link']) : null;
            $updates[] = 'div_image_link = :img';
            $updates[] = 'div_has_image = :has_img';
            $params[':img'] = $img;
            $params[':has_img'] = $img !== null ? 1 : 0;
            if ($img !== null) {
                $this->pdo->prepare(
                    'INSERT INTO school_div_images (school_div_id, title, image_link, is_deleted, created_by_user_prime_id, date_created, date_modified)
                     VALUES (:did, "Division Image", :img, 0, :pid, NOW(6), NOW(6))'
                )->execute([':did' => $id, ':img' => $img, ':pid' => $primeId]);
            }
        }

        $this->pdo->prepare('UPDATE school_div SET ' . implode(', ', $updates) . ' WHERE school_div_id = :id AND school_id = :sid')
            ->execute($params);

        return ['division' => $this->fetchDivisionDetailOrFail($schoolId, $id)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function deleteSchoolDivision(AuthenticatedSession $session, int $schoolId, ?int $divId, array $body = []): array
    {
        $this->requireSchoolStructureEditor($session, $schoolId);
        $id = $divId ?? $this->toPositiveInt($body['school_div_id'] ?? ($body['id'] ?? null));
        if ($id === null) {
            throw new ValidationException(['school_div_id' => 'school_div_id is required']);
        }
        $this->authService->assertDivisionInSchool($id, $schoolId);

        $this->pdo->prepare('UPDATE school_div SET is_deleted = 1, date_modified = NOW(6) WHERE school_div_id = :id AND school_id = :sid')
            ->execute([':id' => $id, ':sid' => $schoolId]);

        return ['deleted' => true, 'school_div_id' => $id];
    }

    /**
     * @return array<string, mixed>
     */
    public function listMonitors(AuthenticatedSession $session, int $schoolId, ?int $divId): array
    {
        $this->authService->assertSchoolMember($session->userId, $schoolId);
        $sql = 'SELECT dm.division_monitor_id, dm.school_id, dm.school_class_id, dm.school_div_id, dm.student_id,
                       TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name,
                       sd.div_name
                FROM division_monitor dm
                INNER JOIN prime_students ps ON ps.student_id = dm.student_id
                LEFT JOIN school_div sd ON sd.school_div_id = dm.school_div_id
                WHERE dm.school_id = :sid AND (dm.is_deleted = 0 OR dm.is_deleted IS NULL)';
        $params = [':sid' => $schoolId];
        if ($divId !== null) {
            $sql .= ' AND dm.school_div_id = :did';
            $params[':did'] = $divId;
        }
        $sql .= ' ORDER BY dm.division_monitor_id ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);
        $monitors = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $monitors[] = [
                'division_monitor_id' => (int) $r['division_monitor_id'],
                'school_id' => (int) $r['school_id'],
                'school_class_id' => (int) $r['school_class_id'],
                'school_div_id' => (int) $r['school_div_id'],
                'div_name' => is_string($r['div_name'] ?? null) ? $r['div_name'] : null,
                'student_id' => (int) $r['student_id'],
                'student_name' => trim((string) ($r['student_name'] ?? '')),
            ];
        }
        return ['school_id' => $schoolId, 'monitors' => $monitors];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createMonitor(AuthenticatedSession $session, int $schoolId, array $body): array
    {
        $primeId = $this->requireSchoolStructureEditor($session, $schoolId, true);
        $divId = $this->toPositiveInt($body['school_div_id'] ?? null);
        $studentId = $this->toPositiveInt($body['student_id'] ?? null);
        if ($divId === null || $studentId === null) {
            throw new ValidationException(['school_div_id' => 'school_div_id and student_id are required']);
        }
        $div = $this->authService->assertDivisionInSchool($divId, $schoolId);
        $student = $this->authService->assertStudentInSchool($studentId, $schoolId);

        $ins = $this->pdo->prepare(
            'INSERT INTO division_monitor (school_id, school_class_id, school_div_id, student_id, is_deleted, created_by_user_prime_id, date_created, date_modified)
             VALUES (:sid, :cid, :did, :stid, 0, :pid, NOW(6), NOW(6))'
        );
        $ins->execute([
            ':sid' => $schoolId,
            ':cid' => $div['school_class_id'],
            ':did' => $divId,
            ':stid' => $studentId,
            ':pid' => $primeId,
        ]);
        $monitorId = (int) $this->pdo->lastInsertId();

        $this->pdo->prepare('UPDATE prime_students SET is_monitor = 1 WHERE student_id = :stid')->execute([':stid' => $studentId]);
        $this->pdo->prepare('UPDATE school_div SET division_monitor_selected = 1 WHERE school_div_id = :did')->execute([':did' => $divId]);

        return [
            'monitor' => [
                'division_monitor_id' => $monitorId,
                'school_id' => $schoolId,
                'school_class_id' => $div['school_class_id'],
                'school_div_id' => $divId,
                'student_id' => $studentId,
                'student_name' => $student['full_name'],
            ],
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateMonitor(AuthenticatedSession $session, int $schoolId, ?int $monitorId, array $body): array
    {
        $this->requireSchoolStructureEditor($session, $schoolId, true);
        $id = $monitorId ?? $this->toPositiveInt($body['division_monitor_id'] ?? ($body['id'] ?? null));
        $studentId = $this->toPositiveInt($body['student_id'] ?? null);
        if ($id === null || $studentId === null) {
            throw new ValidationException(['division_monitor_id' => 'division_monitor_id and student_id are required']);
        }
        $student = $this->authService->assertStudentInSchool($studentId, $schoolId);

        $chk = $this->pdo->prepare('SELECT school_class_id, school_div_id FROM division_monitor WHERE division_monitor_id = :id AND school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
        $chk->execute([':id' => $id, ':sid' => $schoolId]);
        $row = $chk->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Division monitor not found');
        }

        $this->pdo->prepare('UPDATE division_monitor SET student_id = :stid, date_modified = NOW(6) WHERE division_monitor_id = :id AND school_id = :sid')
            ->execute([':stid' => $studentId, ':id' => $id, ':sid' => $schoolId]);
        $this->pdo->prepare('UPDATE prime_students SET is_monitor = 1 WHERE student_id = :stid')->execute([':stid' => $studentId]);

        return [
            'monitor' => [
                'division_monitor_id' => $id,
                'school_id' => $schoolId,
                'school_class_id' => (int) $row['school_class_id'],
                'school_div_id' => (int) $row['school_div_id'],
                'student_id' => $studentId,
                'student_name' => $student['full_name'],
            ],
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function deleteMonitor(AuthenticatedSession $session, int $schoolId, ?int $monitorId, array $body = []): array
    {
        $this->requireSchoolStructureEditor($session, $schoolId, true);
        $id = $monitorId ?? $this->toPositiveInt($body['division_monitor_id'] ?? ($body['id'] ?? null));
        if ($id === null) {
            throw new ValidationException(['division_monitor_id' => 'division_monitor_id is required']);
        }
        $chk = $this->pdo->prepare('SELECT division_monitor_id FROM division_monitor WHERE division_monitor_id = :id AND school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
        $chk->execute([':id' => $id, ':sid' => $schoolId]);
        if ($chk->fetchColumn() === false) {
            throw new NotFoundException('Division monitor not found');
        }

        $this->pdo->prepare('UPDATE division_monitor SET is_deleted = 1, date_modified = NOW(6) WHERE division_monitor_id = :id AND school_id = :sid')
            ->execute([':id' => $id, ':sid' => $schoolId]);

        return ['deleted' => true, 'division_monitor_id' => $id];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createClassroom(AuthenticatedSession $session, int $schoolId, array $body): array
    {
        $primeId = $this->requireSchoolStructureEditor($session, $schoolId);
        $title = is_string($body['title'] ?? ($body['class_room_title'] ?? null))
            ? trim((string) ($body['title'] ?? $body['class_room_title']))
            : '';
        if ($title === '') {
            throw new ValidationException(['title' => 'title is required']);
        }
        $desc = is_string($body['description'] ?? null) ? trim($body['description']) : null;
        $floor = is_string($body['floor'] ?? null) && trim($body['floor']) !== '' ? substr(trim($body['floor']), 0, 10) : '1';
        $abb = is_string($body['abb'] ?? null) && trim($body['abb']) !== ''
            ? substr(trim($body['abb']), 0, 3)
            : strtoupper(substr(preg_replace('/[^A-Za-z0-9]/', '', $title) ?: 'RM', 0, 3));
        $divId = $this->toPositiveInt($body['school_div_id'] ?? null);
        if ($divId !== null) {
            $this->authService->assertDivisionInSchool($divId, $schoolId);
        }
        $isOccupied = ($divId !== null || !empty($body['is_occupied'])) ? 1 : 0;

        $ins = $this->pdo->prepare(
            'INSERT INTO classroom_location
                (school_id, class_room_title, class_room_description, x1_lat, x1_lan, x2_lat, x2_lan, x3_lat, x3_lan, x4_lat, x4_lan,
                 floor, class_room_lat, class_room_lan, class_room_abb, is_occupied, is_deleted, created_by_user_prime_id, date_created, date_modified)
             VALUES
                (:sid, :title, :desc, 0, 0, 0, 0, 0, 0, 0, 0, :floor, 0, 0, :abb, :occ, 0, :pid, NOW(6), NOW(6))'
        );
        $ins->execute([
            ':sid' => $schoolId,
            ':title' => $title,
            ':desc' => $desc,
            ':floor' => $floor,
            ':abb' => $abb,
            ':occ' => $isOccupied,
            ':pid' => $primeId,
        ]);
        $roomId = (int) $this->pdo->lastInsertId();

        if ($divId !== null) {
            $this->pdo->prepare('INSERT INTO classroom_occupied (class_room_location_id, school_div_id) VALUES (:rid, :did)')
                ->execute([':rid' => $roomId, ':did' => $divId]);
        }

        return [
            'classroom' => [
                'class_room_location_id' => $roomId,
                'school_id' => $schoolId,
                'title' => $title,
                'description' => $desc,
                'floor' => $floor,
                'abb' => $abb,
                'is_occupied' => $isOccupied === 1,
                'school_div_id' => $divId,
            ],
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateClassroom(AuthenticatedSession $session, int $schoolId, ?int $roomId, array $body): array
    {
        $this->requireSchoolStructureEditor($session, $schoolId);
        $id = $roomId ?? $this->toPositiveInt($body['class_room_location_id'] ?? ($body['id'] ?? null));
        if ($id === null) {
            throw new ValidationException(['class_room_location_id' => 'class_room_location_id is required']);
        }
        $chk = $this->pdo->prepare('SELECT class_room_location_id, class_room_title, class_room_description, floor, class_room_abb, is_occupied FROM classroom_location WHERE class_room_location_id = :id AND school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
        $chk->execute([':id' => $id, ':sid' => $schoolId]);
        $existing = $chk->fetch(PDO::FETCH_ASSOC);
        if (!is_array($existing)) {
            throw new NotFoundException('Classroom not found');
        }

        $title = isset($body['title']) && is_string($body['title']) && trim($body['title']) !== '' ? trim($body['title']) : (string) $existing['class_room_title'];
        $desc = array_key_exists('description', $body)
            ? (is_string($body['description']) ? trim($body['description']) : null)
            : (is_string($existing['class_room_description'] ?? null) ? $existing['class_room_description'] : null);
        $floor = isset($body['floor']) && is_string($body['floor']) && trim($body['floor']) !== '' ? substr(trim($body['floor']), 0, 10) : (string) $existing['floor'];
        $abb = isset($body['abb']) && is_string($body['abb']) && trim($body['abb']) !== '' ? substr(trim($body['abb']), 0, 3) : (string) ($existing['class_room_abb'] ?? '');
        $occ = array_key_exists('is_occupied', $body) ? (!empty($body['is_occupied']) ? 1 : 0) : (int) ($existing['is_occupied'] ?? 0);

        $this->pdo->prepare(
            'UPDATE classroom_location
             SET class_room_title = :title, class_room_description = :desc, floor = :floor, class_room_abb = :abb, is_occupied = :occ, date_modified = NOW(6)
             WHERE class_room_location_id = :id AND school_id = :sid'
        )->execute([
            ':title' => $title,
            ':desc' => $desc,
            ':floor' => $floor,
            ':abb' => $abb,
            ':occ' => $occ,
            ':id' => $id,
            ':sid' => $schoolId,
        ]);

        return [
            'classroom' => [
                'class_room_location_id' => $id,
                'school_id' => $schoolId,
                'title' => $title,
                'description' => $desc,
                'floor' => $floor,
                'abb' => $abb !== '' ? $abb : null,
                'is_occupied' => $occ === 1,
            ],
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function deleteClassroom(AuthenticatedSession $session, int $schoolId, ?int $roomId, array $body = []): array
    {
        $this->requireSchoolStructureEditor($session, $schoolId);
        $id = $roomId ?? $this->toPositiveInt($body['class_room_location_id'] ?? ($body['id'] ?? null));
        if ($id === null) {
            throw new ValidationException(['class_room_location_id' => 'class_room_location_id is required']);
        }
        $chk = $this->pdo->prepare('SELECT class_room_location_id FROM classroom_location WHERE class_room_location_id = :id AND school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
        $chk->execute([':id' => $id, ':sid' => $schoolId]);
        if ($chk->fetchColumn() === false) {
            throw new NotFoundException('Classroom not found');
        }

        $this->pdo->prepare('UPDATE classroom_location SET is_deleted = 1, date_modified = NOW(6) WHERE class_room_location_id = :id AND school_id = :sid')
            ->execute([':id' => $id, ':sid' => $schoolId]);

        return ['deleted' => true, 'class_room_location_id' => $id];
    }

    /**
     * @return array<string, mixed>
     */
    public function listAllocations(AuthenticatedSession $session, int $schoolId): array
    {
        $this->authService->assertSchoolMember($session->userId, $schoolId);

        $ctStmt = $this->pdo->prepare(
            'SELECT ct.class_teacher_id, ct.school_div_id, ct.teacher_id, sd.school_class_id, sd.div_name,
                    TRIM(CONCAT_WS(" ", pt.teacher_first_name, NULLIF(pt.teacher_middle_name, ""), pt.teacher_last_name)) AS teacher_name
             FROM class_teacher ct
             INNER JOIN school_div sd ON sd.school_div_id = ct.school_div_id
             INNER JOIN prime_teachers pt ON pt.teacher_id = ct.teacher_id
             WHERE ct.school_id = :sid AND (ct.is_deleted = 0 OR ct.is_deleted IS NULL)
             ORDER BY ct.class_teacher_id ASC'
        );
        $ctStmt->execute([':sid' => $schoolId]);

        $sdtStmt = $this->pdo->prepare(
            'SELECT sdt.school_div_teacher_id, sdt.school_div_id, sdt.teacher_id, sdt.subject_id,
                    sd.school_class_id, sd.div_name, s.subject_title,
                    TRIM(CONCAT_WS(" ", pt.teacher_first_name, NULLIF(pt.teacher_middle_name, ""), pt.teacher_last_name)) AS teacher_name
             FROM school_div_teachers sdt
             INNER JOIN school_div sd ON sd.school_div_id = sdt.school_div_id
             INNER JOIN subjects s ON s.subject_id = sdt.subject_id
             INNER JOIN prime_teachers pt ON pt.teacher_id = sdt.teacher_id
             WHERE sdt.school_id = :sid AND (sdt.is_deleted = 0 OR sdt.is_deleted IS NULL)
             ORDER BY sdt.school_div_teacher_id ASC'
        );
        $sdtStmt->execute([':sid' => $schoolId]);

        $allocations = [];
        foreach ($ctStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $allocations[] = [
                'allocation_id' => (int) $r['class_teacher_id'],
                'allocation_type' => 'class_teacher',
                'school_class_id' => (int) $r['school_class_id'],
                'school_div_id' => (int) $r['school_div_id'],
                'div_name' => (string) $r['div_name'],
                'teacher_id' => (int) $r['teacher_id'],
                'teacher_name' => trim((string) $r['teacher_name']),
                'subject_id' => null,
                'subject_title' => null,
            ];
        }
        foreach ($sdtStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $allocations[] = [
                'allocation_id' => (int) $r['school_div_teacher_id'],
                'allocation_type' => 'subject_teacher',
                'school_class_id' => (int) $r['school_class_id'],
                'school_div_id' => (int) $r['school_div_id'],
                'div_name' => (string) $r['div_name'],
                'teacher_id' => (int) $r['teacher_id'],
                'teacher_name' => trim((string) $r['teacher_name']),
                'subject_id' => (int) $r['subject_id'],
                'subject_title' => (string) $r['subject_title'],
            ];
        }

        return ['school_id' => $schoolId, 'allocations' => $allocations];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createAllocation(AuthenticatedSession $session, int $schoolId, array $body): array
    {
        $primeId = $this->requireSchoolStructureEditor($session, $schoolId);
        $rawType = is_string($body['allocation_type'] ?? null) ? strtolower(trim($body['allocation_type'])) : 'subject_teacher';
        $type = match ($rawType) {
            'class', 'class_teacher' => 'class_teacher',
            'subject', 'division', 'subject_teacher' => 'subject_teacher',
            default => '',
        };
        $divId = $this->toPositiveInt($body['school_div_id'] ?? null);
        $teacherId = $this->toPositiveInt($body['teacher_id'] ?? null);
        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);

        if ($type === '') {
            throw new ValidationException(['allocation_type' => 'allocation_type must be class_teacher or subject_teacher']);
        }
        if ($divId === null || $teacherId === null) {
            throw new ValidationException(['school_div_id' => 'school_div_id and teacher_id are required']);
        }
        $div = $this->authService->assertDivisionInSchool($divId, $schoolId);
        $this->assertTeacherInSchool($teacherId, $schoolId);

        if ($type === 'class_teacher') {
            $ins = $this->pdo->prepare(
                'INSERT INTO class_teacher (school_div_id, school_id, teacher_id, is_deleted, created_by_user_prime_id, date_created, date_modified)
                 VALUES (:did, :sid, :tid, 0, :pid, NOW(6), NOW(6))'
            );
            $ins->execute([':did' => $divId, ':sid' => $schoolId, ':tid' => $teacherId, ':pid' => $primeId]);
            $allocId = (int) $this->pdo->lastInsertId();
            $this->pdo->prepare('UPDATE prime_teachers SET is_class_teacher = 1 WHERE teacher_id = :tid')->execute([':tid' => $teacherId]);
            $this->pdo->prepare('UPDATE school_div SET class_teacher_selected = 1 WHERE school_div_id = :did')->execute([':did' => $divId]);
        } else {
            if ($subjectId === null || !$this->rowExists('subjects', 'subject_id', $subjectId)) {
                throw new ValidationException(['subject_id' => 'Valid subject_id is required for subject_teacher allocation']);
            }
            $ins = $this->pdo->prepare(
                'INSERT INTO school_div_teachers (school_id, school_div_id, teacher_id, subject_id, is_deleted, date_created, date_modified)
                 VALUES (:sid, :did, :tid, :subid, 0, NOW(6), NOW(6))'
            );
            $ins->execute([':sid' => $schoolId, ':did' => $divId, ':tid' => $teacherId, ':subid' => $subjectId]);
            $allocId = (int) $this->pdo->lastInsertId();

            $stChk = $this->pdo->prepare('SELECT subject_teacher_id FROM subject_teachers WHERE teacher_id = :tid AND school_id = :sid AND subject_id = :subid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
            $stChk->execute([':tid' => $teacherId, ':sid' => $schoolId, ':subid' => $subjectId]);
            if ($stChk->fetchColumn() === false) {
                $this->pdo->prepare(
                    'INSERT INTO subject_teachers (teacher_id, school_id, subject_id, is_deleted, date_created, date_modified)
                     VALUES (:tid, :sid, :subid, 0, NOW(6), NOW(6))'
                )->execute([':tid' => $teacherId, ':sid' => $schoolId, ':subid' => $subjectId]);
            }

            $sctChk = $this->pdo->prepare('SELECT school_class_teacher_id FROM school_class_teachers WHERE school_id = :sid AND school_class_id = :cid AND teacher_id = :tid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
            $sctChk->execute([':sid' => $schoolId, ':cid' => $div['school_class_id'], ':tid' => $teacherId]);
            if ($sctChk->fetchColumn() === false) {
                $this->pdo->prepare(
                    'INSERT INTO school_class_teachers (school_id, school_class_id, teacher_id, is_deleted, date_created, date_modified)
                     VALUES (:sid, :cid, :tid, 0, NOW(6), NOW(6))'
                )->execute([':sid' => $schoolId, ':cid' => $div['school_class_id'], ':tid' => $teacherId]);
            }
        }

        return [
            'allocation' => [
                'allocation_id' => $allocId,
                'allocation_type' => $type,
                'school_id' => $schoolId,
                'school_class_id' => $div['school_class_id'],
                'school_div_id' => $divId,
                'teacher_id' => $teacherId,
                'subject_id' => $type === 'subject_teacher' ? $subjectId : null,
            ],
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateAllocation(AuthenticatedSession $session, int $schoolId, ?int $allocationId, array $body): array
    {
        $this->requireSchoolStructureEditor($session, $schoolId);
        $id = $allocationId ?? $this->toPositiveInt($body['allocation_id'] ?? ($body['id'] ?? null));
        $rawType = is_string($body['allocation_type'] ?? null) ? strtolower(trim($body['allocation_type'])) : 'subject_teacher';
        $type = in_array($rawType, ['class', 'class_teacher'], true) ? 'class_teacher' : 'subject_teacher';
        $teacherId = $this->toPositiveInt($body['teacher_id'] ?? null);
        $subjectId = $this->toPositiveInt($body['subject_id'] ?? null);

        if ($id === null || $teacherId === null) {
            throw new ValidationException(['allocation_id' => 'allocation_id and teacher_id are required']);
        }
        $this->assertTeacherInSchool($teacherId, $schoolId);

        if ($type === 'class_teacher') {
            $stmt = $this->pdo->prepare('UPDATE class_teacher SET teacher_id = :tid, date_modified = NOW(6) WHERE class_teacher_id = :id AND school_id = :sid');
            $stmt->execute([':tid' => $teacherId, ':id' => $id, ':sid' => $schoolId]);
            if ($stmt->rowCount() === 0) {
                throw new NotFoundException('Class teacher allocation not found');
            }
        } else {
            $sql = 'UPDATE school_div_teachers SET teacher_id = :tid, date_modified = NOW(6)';
            $params = [':tid' => $teacherId, ':id' => $id, ':sid' => $schoolId];
            if ($subjectId !== null) {
                if (!$this->rowExists('subjects', 'subject_id', $subjectId)) {
                    throw new ValidationException(['subject_id' => 'Invalid subject_id']);
                }
                $sql .= ', subject_id = :subid';
                $params[':subid'] = $subjectId;
            }
            $sql .= ' WHERE school_div_teacher_id = :id AND school_id = :sid';
            $this->pdo->prepare($sql)->execute($params);
        }

        return [
            'allocation' => [
                'allocation_id' => $id,
                'allocation_type' => $type,
                'school_id' => $schoolId,
                'teacher_id' => $teacherId,
                'subject_id' => $subjectId,
            ],
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function deleteAllocation(AuthenticatedSession $session, int $schoolId, ?int $allocationId, array $body = []): array
    {
        $this->requireSchoolStructureEditor($session, $schoolId);
        $id = $allocationId ?? $this->toPositiveInt($body['allocation_id'] ?? ($body['id'] ?? null));
        $rawType = is_string($body['allocation_type'] ?? null) ? strtolower(trim($body['allocation_type'])) : 'subject_teacher';
        $type = in_array($rawType, ['class', 'class_teacher'], true) ? 'class_teacher' : 'subject_teacher';
        if ($id === null) {
            throw new ValidationException(['allocation_id' => 'allocation_id is required']);
        }

        if ($type === 'class_teacher') {
            $this->pdo->prepare('UPDATE class_teacher SET is_deleted = 1, date_modified = NOW(6) WHERE class_teacher_id = :id AND school_id = :sid')
                ->execute([':id' => $id, ':sid' => $schoolId]);
        } else {
            $this->pdo->prepare('UPDATE school_div_teachers SET is_deleted = 1, date_modified = NOW(6) WHERE school_div_teacher_id = :id AND school_id = :sid')
                ->execute([':id' => $id, ':sid' => $schoolId]);
        }

        return ['deleted' => true, 'allocation_id' => $id, 'allocation_type' => $type];
    }

    // =========================================================================
    // S1.6 — 11-Role School Users CRUD, Parent-Student Linking & Main Admin Overview
    // =========================================================================

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createSchoolUser(AuthenticatedSession $session, int $schoolId, array $body): array
    {
        $creatorPrimeId = $this->requireSchoolUserManager($session, $schoolId);

        $role = is_string($body['role'] ?? null) ? strtolower(trim($body['role'])) : '';
        $subRole = is_string($body['sub_role'] ?? null) && trim($body['sub_role']) !== ''
            ? strtolower(trim($body['sub_role']))
            : $role;
        $allowedRoles = ['junior_kids', 'student', 'guardian', 'teacher', 'staff', 'principal', 'school_admin', 'trustee', 'ex_student'];
        if (!in_array($role, $allowedRoles, true)) {
            throw new ValidationException(['role' => 'Invalid school user role']);
        }

        $this->assertCanManageTargetRole($session, $role);

        $name = is_string($body['name'] ?? null) ? trim($body['name']) : '';
        if ($name === '') {
            $fn = is_string($body['first_name'] ?? null) ? trim($body['first_name']) : '';
            $ln = is_string($body['last_name'] ?? null) ? trim($body['last_name']) : '';
            $name = trim("{$fn} {$ln}");
        }
        $email = is_string($body['email'] ?? null) && trim($body['email']) !== '' ? strtolower(trim($body['email'])) : null;
        $phone = is_string($body['phone'] ?? null) && trim($body['phone']) !== '' ? trim($body['phone']) : null;
        $password = is_string($body['password'] ?? null) && strlen($body['password']) >= 8
            ? $body['password']
            : bin2hex(random_bytes(12));

        if ($name === '') {
            throw new ValidationException(['name' => 'name (or first_name + last_name) is required']);
        }
        if ($email === null && $phone === null) {
            throw new ValidationException(['email' => 'Either email or phone is required']);
        }

        $this->pdo->beginTransaction();
        try {
            $userId = null;
            if ($email !== null) {
                $find = $this->pdo->prepare('SELECT user_id FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1');
                $find->execute([':email' => $email]);
                $val = $find->fetchColumn();
                if ($val !== false) {
                    $userId = (int) $val;
                }
            }
            if ($userId === null && $phone !== null) {
                $find = $this->pdo->prepare('SELECT user_id FROM users WHERE phone = :phone LIMIT 1');
                $find->execute([':phone' => $phone]);
                $val = $find->fetchColumn();
                if ($val !== false) {
                    $userId = (int) $val;
                }
            }

            if ($userId === null) {
                $insU = $this->pdo->prepare(
                    'INSERT INTO users (profile_id, email, name, phone, country_code, password_hash, user_blocked, user_is, otp_verified, date_created, date_modified)
                     VALUES (:pid, :email, :name, :phone, "+91", :pw, 0, :uis, 1, NOW(6), NOW(6))'
                );
                $insU->execute([
                    ':pid' => 'aya-usr-' . bin2hex(random_bytes(6)),
                    ':email' => $email,
                    ':name' => $name,
                    ':phone' => $phone,
                    ':pw' => password_hash($password, PASSWORD_BCRYPT),
                    ':uis' => $role,
                ]);
                $userId = (int) $this->pdo->lastInsertId();
            }

            $normalizedSubRole = match ($role) {
                'junior_kids' => 'junior_kids',
                'student' => $subRole === 'junior_kids' ? 'junior_kids' : 'student',
                'guardian' => in_array($subRole, ['guardian_type_a', 'guardian_type_b', 'guardian_type_c'], true) ? $subRole : 'guardian_type_a',
                'teacher' => in_array($subRole, ['teacher_type_a', 'teacher_type_b'], true) ? $subRole : 'teacher_type_b',
                'staff' => in_array($subRole, ['staff_type_a', 'staff_type_b', 'staff_type_c', 'staff_type_d'], true)
                    ? $subRole
                    : throw new ValidationException(['sub_role' => 'A valid staff department sub_role (staff_type_a..staff_type_d) is required']),
                default => $role,
            };
            if ($role === 'staff' && $session->activeRole === 'staff') {
                throw new ForbiddenException('forbidden_privilege_escalation', 'Staff accounts cannot assign or change staff department roles');
            }

            $provisioned = $this->authService->provisionSchoolMembership(
                userId: $userId,
                schoolId: $schoolId,
                role: $role,
                subRole: $normalizedSubRole,
                fullName: $name,
                email: $email,
                phone: $phone,
                meta: $body,
                creatorPrimeId: $creatorPrimeId,
                allowStaffDepartmentChange: $session->activeRole !== 'staff'
            );

            $apaarId = null;
            $udisePen = null;
            if (in_array($role, ['student', 'junior_kids'], true)) {
                $apaarId = is_string($body['apaar_id'] ?? null) && trim($body['apaar_id']) !== '' ? substr(trim($body['apaar_id']), 0, 32) : null;
                $udisePen = is_string($body['udise_pen'] ?? null) && trim($body['udise_pen']) !== '' ? substr(trim($body['udise_pen']), 0, 32) : null;
                if ($apaarId !== null || $udisePen !== null) {
                    $this->pdo->prepare(
                        'UPDATE prime_students
                         SET apaar_id = COALESCE(:apaar, apaar_id),
                             udise_pen = COALESCE(:pen, udise_pen),
                             date_modified = NOW(6)
                         WHERE prime_id = :pid AND school_id = :sid'
                    )->execute([
                        ':apaar' => $apaarId,
                        ':pen' => $udisePen,
                        ':pid' => $provisioned['prime_id'],
                        ':sid' => $schoolId,
                    ]);
                }
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'user' => [
                'user_id' => $userId,
                'prime_id' => $provisioned['prime_id'],
                'account_id' => $provisioned['account_id'],
                'role_record_id' => $provisioned['account_id'],
                'school_id' => $schoolId,
                'role' => $provisioned['role'],
                'sub_role' => $provisioned['sub_role'],
                'department_scope' => AuthContextService::resolveDepartmentScope($provisioned['role'], $provisioned['sub_role']),
                'full_name' => $name,
                'email' => $email,
                'phone' => $phone,
                'apaar_id' => $apaarId,
                'udise_pen' => $udisePen,
                'user_blocked' => false,
            ],
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateSchoolUser(AuthenticatedSession $session, int $schoolId, ?int $primeIdArg, array $body): array
    {
        $this->requireSchoolUserManager($session, $schoolId);
        $primeId = $primeIdArg ?? $this->toPositiveInt($body['prime_id'] ?? ($body['id'] ?? null));
        if ($primeId === null) {
            throw new ValidationException(['prime_id' => 'prime_id is required']);
        }

        $stmt = $this->pdo->prepare(
            'SELECT pu.user_prime_id, pu.user_id, pu.school_id, pu.first_name, pu.last_name, pu.default_account_type,
                    u.email, u.phone, u.name, COALESCE(u.user_blocked, 0) AS user_blocked
             FROM prime_users pu
             INNER JOIN users u ON u.user_id = pu.user_id
             WHERE pu.user_prime_id = :pid LIMIT 1'
        );
        $stmt->execute([':pid' => $primeId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('School user not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'User belongs to another school');
        }
        $targetRole = strtolower(trim((string) ($row['default_account_type'] ?? '')));
        $this->assertCanManageTargetRole($session, $targetRole);

        $userId = (int) $row['user_id'];
        $firstName = isset($body['first_name']) && is_string($body['first_name']) && trim($body['first_name']) !== ''
            ? trim($body['first_name'])
            : (string) $row['first_name'];
        $lastName = isset($body['last_name']) && is_string($body['last_name']) && trim($body['last_name']) !== ''
            ? trim($body['last_name'])
            : (string) $row['last_name'];
        $fullName = isset($body['name']) && is_string($body['name']) && trim($body['name']) !== ''
            ? trim($body['name'])
            : trim("{$firstName} {$lastName}");

        $this->pdo->beginTransaction();
        try {
            $this->pdo->prepare(
                'UPDATE prime_users SET first_name = :fn, last_name = :ln, date_modified = NOW(6) WHERE user_prime_id = :pid AND school_id = :sid'
            )->execute([':fn' => $firstName, ':ln' => $lastName, ':pid' => $primeId, ':sid' => $schoolId]);

            $userBlocked = (int) $row['user_blocked'] === 1;
            if (array_key_exists('user_blocked', $body)) {
                if (!is_bool($body['user_blocked'])) {
                    throw new ValidationException(['user_blocked' => 'user_blocked must be a boolean']);
                }
                $requestedBlocked = $body['user_blocked'];
                if ($requestedBlocked && $userId === $session->userId) {
                    throw new ForbiddenException('forbidden_self_block', 'You cannot block your own account');
                }
                if ($session->activeRole !== 'main_admin') {
                    $schoolCountStmt = $this->pdo->prepare(
                        'SELECT COUNT(DISTINCT school_id) FROM prime_users WHERE user_id = :uid AND (is_deleted = 0 OR is_deleted IS NULL)'
                    );
                    $schoolCountStmt->execute([':uid' => $userId]);
                    if ((int) $schoolCountStmt->fetchColumn() > 1) {
                        throw new ForbiddenException(
                            'forbidden_cross_school_block',
                            'This user belongs to multiple schools; contact a platform administrator to suspend the global account'
                        );
                    }
                }
                $userBlocked = $requestedBlocked;
                $blockMsg = is_string($body['user_blocked_message'] ?? null) ? trim($body['user_blocked_message']) : null;
                $this->pdo->prepare(
                    'UPDATE users SET name = :name, user_blocked = :blk, user_blocked_message = :msg, date_modified = NOW(6) WHERE user_id = :uid'
                )->execute([
                    ':name' => $fullName,
                    ':blk' => $userBlocked ? 1 : 0,
                    ':msg' => $userBlocked ? ($blockMsg ?: 'Blocked by school administrator') : null,
                    ':uid' => $userId,
                ]);
                if ($userBlocked) {
                    $this->pdo->prepare('UPDATE aya_sessions SET revoked_at = NOW(6) WHERE user_id = :uid AND revoked_at IS NULL')
                        ->execute([':uid' => $userId]);
                }
            } else {
                $this->pdo->prepare('UPDATE users SET name = :name, date_modified = NOW(6) WHERE user_id = :uid')
                    ->execute([':name' => $fullName, ':uid' => $userId]);
            }

            if (isset($body['sub_role']) && is_string($body['sub_role'])) {
                $sub = strtolower(trim($body['sub_role']));
                if (in_array($sub, ['staff_type_a', 'staff_type_b', 'staff_type_c', 'staff_type_d'], true)) {
                    if ($session->activeRole === 'staff') {
                        throw new ForbiddenException('forbidden_privilege_escalation', 'Staff accounts cannot change staff department assignments');
                    }
                    $this->pdo->prepare('UPDATE prime_staff SET user_sub_account_type = :sub, date_modified = NOW(6) WHERE prime_id = :pid AND school_id = :sid')
                        ->execute([':sub' => $sub, ':pid' => $primeId, ':sid' => $schoolId]);
                } elseif (in_array($sub, ['teacher_type_a', 'teacher_type_b'], true)) {
                    $this->pdo->prepare('UPDATE prime_teachers SET user_sub_account_type = :sub, is_class_teacher = :ct, date_modified = NOW(6) WHERE prime_id = :pid AND school_id = :sid')
                        ->execute([':sub' => $sub, ':ct' => $sub === 'teacher_type_a' ? 1 : 0, ':pid' => $primeId, ':sid' => $schoolId]);
                } elseif (in_array($sub, ['guardian_type_a', 'guardian_type_b', 'guardian_type_c'], true)) {
                    $this->pdo->prepare('UPDATE prime_guardians SET user_sub_account_type = :sub, date_modified = NOW(6) WHERE prime_id = :pid AND school_id = :sid')
                        ->execute([':sub' => $sub, ':pid' => $primeId, ':sid' => $schoolId]);
                } elseif ($sub === 'junior_kids') {
                    $this->pdo->prepare('UPDATE prime_students SET user_sub_account_type = "junior_kids", is_junior = 1, date_modified = NOW(6) WHERE prime_id = :pid AND school_id = :sid')
                        ->execute([':pid' => $primeId, ':sid' => $schoolId]);
                }
            }

            if (isset($body['job_title']) && is_string($body['job_title'])) {
                $jt = trim($body['job_title']);
                $this->pdo->prepare('UPDATE prime_staff SET staff_job_title = :jt WHERE prime_id = :pid AND school_id = :sid')->execute([':jt' => $jt, ':pid' => $primeId, ':sid' => $schoolId]);
                $this->pdo->prepare('UPDATE prime_teachers SET teacher_job_title = :jt WHERE prime_id = :pid AND school_id = :sid')->execute([':jt' => $jt, ':pid' => $primeId, ':sid' => $schoolId]);
            }

            if (array_key_exists('apaar_id', $body) || array_key_exists('udise_pen', $body)) {
                $sets = [];
                $params = [':pid' => $primeId, ':sid' => $schoolId];
                if (array_key_exists('apaar_id', $body)) {
                    $val = is_string($body['apaar_id']) && trim($body['apaar_id']) !== '' ? substr(trim($body['apaar_id']), 0, 32) : null;
                    $sets[] = 'apaar_id = :apaar';
                    $params[':apaar'] = $val;
                }
                if (array_key_exists('udise_pen', $body)) {
                    $val = is_string($body['udise_pen']) && trim($body['udise_pen']) !== '' ? substr(trim($body['udise_pen']), 0, 32) : null;
                    $sets[] = 'udise_pen = :pen';
                    $params[':pen'] = $val;
                }
                if ($sets !== []) {
                    $this->pdo->prepare('UPDATE prime_students SET ' . implode(', ', $sets) . ', date_modified = NOW(6) WHERE prime_id = :pid AND school_id = :sid')
                        ->execute($params);
                }
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        $stuIdsStmt = $this->pdo->prepare('SELECT apaar_id, udise_pen FROM prime_students WHERE prime_id = :pid AND school_id = :sid LIMIT 1');
        $stuIdsStmt->execute([':pid' => $primeId, ':sid' => $schoolId]);
        $stuIds = $stuIdsStmt->fetch(PDO::FETCH_ASSOC);

        return [
            'user' => [
                'user_id' => $userId,
                'prime_id' => $primeId,
                'school_id' => $schoolId,
                'role' => (string) $row['default_account_type'],
                'full_name' => $fullName,
                'email' => is_string($row['email'] ?? null) ? $row['email'] : null,
                'phone' => is_string($row['phone'] ?? null) ? $row['phone'] : null,
                'apaar_id' => is_array($stuIds) && is_string($stuIds['apaar_id'] ?? null) ? $stuIds['apaar_id'] : null,
                'udise_pen' => is_array($stuIds) && is_string($stuIds['udise_pen'] ?? null) ? $stuIds['udise_pen'] : null,
                'user_blocked' => $userBlocked,
            ],
        ];
    }

    /**
     * Export UDISE+ / APAAR registry CSV for a school (`GET /api/v1/schools/{school_id}/apaar-export`).
     *
     * @return array<string, mixed>
     */
    public function exportApaarCsv(AuthenticatedSession $session, int $schoolId): array
    {
        $this->requireSchoolStructureEditor($session, $schoolId);

        $stmt = $this->pdo->prepare(
            'SELECT ps.student_id, ps.roll_number,
                    TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name,
                    COALESCE(sc.class_name, "") AS class_name,
                    COALESCE(sd.div_name, "") AS div_name,
                    ps.date_of_birth,
                    COALESCE(ps.student_sex, "") AS sex,
                    ps.apaar_id,
                    ps.udise_pen,
                    (SELECT TRIM(CONCAT_WS(" ", pg.guardian_first_name, NULLIF(pg.guardian_middle_name, ""), pg.guardian_last_name))
                     FROM prime_guardians pg
                     WHERE pg.school_id = ps.school_id AND pg.student_id = ps.student_id AND (pg.is_deleted = 0 OR pg.is_deleted IS NULL)
                     ORDER BY pg.guardian_id ASC LIMIT 1) AS guardian_name,
                    (SELECT pg.guardian_phone_number
                     FROM prime_guardians pg
                     WHERE pg.school_id = ps.school_id AND pg.student_id = ps.student_id AND (pg.is_deleted = 0 OR pg.is_deleted IS NULL)
                     ORDER BY pg.guardian_id ASC LIMIT 1) AS guardian_phone
             FROM prime_students ps
             LEFT JOIN school_class sc ON sc.school_class_id = ps.school_class_id
             LEFT JOIN school_div sd ON sd.school_div_id = ps.school_div_id
             WHERE ps.school_id = :sid AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)
             ORDER BY sc.class_name ASC, sd.div_name ASC, ps.roll_number ASC, ps.student_id ASC'
        );
        $stmt->execute([':sid' => $schoolId]);

        $headers = [
            'student_id',
            'roll_number',
            'student_name',
            'class_name',
            'div_name',
            'date_of_birth',
            'sex',
            'apaar_id',
            'udise_pen',
            'guardian_name',
            'guardian_phone',
        ];

        $rows = [];
        $apaarPopulated = 0;
        $fh = fopen('php://temp', 'r+b');
        if (!is_resource($fh)) {
            throw new RuntimeException('Failed to open temporary CSV buffer');
        }
        try {
            fputcsv($fh, $headers, ',', '"', '');
            foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $apaar = is_string($r['apaar_id'] ?? null) && trim($r['apaar_id']) !== '' ? trim($r['apaar_id']) : null;
                $pen = is_string($r['udise_pen'] ?? null) && trim($r['udise_pen']) !== '' ? trim($r['udise_pen']) : null;
                if ($apaar !== null) {
                    $apaarPopulated++;
                }
                $rowObj = [
                    'student_id' => (int) $r['student_id'],
                    'roll_number' => $r['roll_number'] !== null ? (int) $r['roll_number'] : null,
                    'student_name' => trim((string) ($r['student_name'] ?? '')),
                    'class_name' => (string) ($r['class_name'] ?? ''),
                    'div_name' => (string) ($r['div_name'] ?? ''),
                    'date_of_birth' => is_string($r['date_of_birth'] ?? null) ? $r['date_of_birth'] : null,
                    'sex' => (string) ($r['sex'] ?? ''),
                    'apaar_id' => $apaar,
                    'udise_pen' => $pen,
                    'guardian_name' => is_string($r['guardian_name'] ?? null) && trim($r['guardian_name']) !== '' ? trim($r['guardian_name']) : null,
                    'guardian_phone' => is_string($r['guardian_phone'] ?? null) && trim($r['guardian_phone']) !== '' ? trim($r['guardian_phone']) : null,
                ];
                $rows[] = $rowObj;
                fputcsv($fh, [
                    $rowObj['student_id'],
                    $rowObj['roll_number'] ?? '',
                    $rowObj['student_name'],
                    $rowObj['class_name'],
                    $rowObj['div_name'],
                    $rowObj['date_of_birth'] ?? '',
                    $rowObj['sex'],
                    $rowObj['apaar_id'] ?? '',
                    $rowObj['udise_pen'] ?? '',
                    $rowObj['guardian_name'] ?? '',
                    $rowObj['guardian_phone'] ?? '',
                ], ',', '"', '');
            }
            rewind($fh);
            $csv = (string) stream_get_contents($fh);
        } finally {
            fclose($fh);
        }

        return [
            'school_id' => $schoolId,
            'filename' => sprintf('aya-school-%d-apaar-udise-export.csv', $schoolId),
            'student_count' => count($rows),
            'apaar_populated_count' => $apaarPopulated,
            'csv' => $csv,
            'rows' => $rows,
        ];
    }

    /**
     * @param array<string, mixed> $body
     * @return array{created: bool, payload: array<string, mixed>}
     */
    public function linkGuardianToStudent(AuthenticatedSession $session, int $schoolId, array $body): array
    {
        $creatorPrimeId = $this->requireSchoolStructureEditor($session, $schoolId);

        $guardianPrimeId = $this->toPositiveInt($body['guardian_prime_id'] ?? ($body['prime_id'] ?? null));
        if ($guardianPrimeId === null && ($legacyGid = $this->toPositiveInt($body['guardian_id'] ?? null)) !== null) {
            $gLookup = $this->pdo->prepare('SELECT prime_id FROM prime_guardians WHERE guardian_id = :gid AND school_id = :sid LIMIT 1');
            $gLookup->execute([':gid' => $legacyGid, ':sid' => $schoolId]);
            $gpVal = $gLookup->fetchColumn();
            if ($gpVal !== false) {
                $guardianPrimeId = (int) $gpVal;
            }
        }
        $studentId = $this->toPositiveInt($body['student_id'] ?? null);
        $subRole = is_string($body['sub_role'] ?? null) && in_array(strtolower(trim($body['sub_role'])), ['guardian_type_a', 'guardian_type_b', 'guardian_type_c'], true)
            ? strtolower(trim($body['sub_role']))
            : 'guardian_type_a';

        if ($guardianPrimeId === null || $studentId === null) {
            throw new ValidationException(['guardian_prime_id' => 'guardian_prime_id and student_id are required']);
        }

        $student = $this->authService->assertStudentInSchool($studentId, $schoolId);

        $pStmt = $this->pdo->prepare(
            'SELECT pu.user_prime_id, pu.first_name, pu.middle_name, pu.last_name, pu.user_abb, u.email, u.phone
             FROM prime_users pu
             INNER JOIN users u ON u.user_id = pu.user_id
             WHERE pu.user_prime_id = :pid AND pu.school_id = :sid AND (pu.is_deleted = 0 OR pu.is_deleted IS NULL)
             LIMIT 1'
        );
        $pStmt->execute([':pid' => $guardianPrimeId, ':sid' => $schoolId]);
        $gPrime = $pStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($gPrime)) {
            throw new NotFoundException('Guardian prime user not found in this school');
        }

        $chk = $this->pdo->prepare(
            'SELECT guardian_id FROM prime_guardians WHERE prime_id = :pid AND school_id = :sid AND student_id = :stid LIMIT 1'
        );
        $chk->execute([':pid' => $guardianPrimeId, ':sid' => $schoolId, ':stid' => $studentId]);
        $existingId = $chk->fetchColumn();

        if ($existingId !== false) {
            $guardianId = (int) $existingId;
            $this->pdo->prepare('UPDATE prime_guardians SET user_sub_account_type = :sub, is_deleted = 0, date_modified = NOW(6) WHERE guardian_id = :id')
                ->execute([':sub' => $subRole, ':id' => $guardianId]);
            $created = false;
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
                ':pid' => $guardianPrimeId,
                ':stid' => $studentId,
                ':sid' => $schoolId,
                ':sub' => $subRole,
                ':abb' => is_string($gPrime['user_abb'] ?? null) ? $gPrime['user_abb'] : 'GRD',
                ':fn' => (string) $gPrime['first_name'],
                ':mn' => (string) $gPrime['middle_name'],
                ':ln' => (string) $gPrime['last_name'],
                ':email' => is_string($gPrime['email'] ?? null) ? $gPrime['email'] : null,
                ':phone' => is_string($gPrime['phone'] ?? null) ? $gPrime['phone'] : null,
                ':creator' => $creatorPrimeId,
            ]);
            $guardianId = (int) $this->pdo->lastInsertId();
            $created = true;
        }

        return [
            'created' => $created,
            'payload' => [
                'guardian_link' => [
                    'guardian_id' => $guardianId,
                    'guardian_prime_id' => $guardianPrimeId,
                    'student_id' => $studentId,
                    'student_name' => $student['full_name'],
                    'school_id' => $schoolId,
                    'sub_role' => $subRole,
                ],
            ],
        ];
    }

    /**
     * Platform-wide Super-Admin (`main_admin`) Schools Console.
     *
     * @return array<string, mixed>
     */
    public function listAdminSchools(AuthenticatedSession $session): array
    {
        if ($session->requireRole() !== 'main_admin') {
            throw new ForbiddenException('forbidden_role', 'This endpoint requires main_admin Super-Admin privileges');
        }

        $stmt = $this->pdo->query(
            'SELECT
                ps.school_id,
                ps.guest_school_id,
                ps.school_active,
                COALESCE(gs.title, CONCAT("School #", ps.school_id)) AS title,
                COALESCE(gs.abb, "") AS abb,
                gs.address,
                gs.phone,
                gs.website,
                (SELECT COUNT(*) FROM prime_students pst WHERE pst.school_id = ps.school_id AND (pst.is_deleted = 0 OR pst.is_deleted IS NULL)) AS student_count,
                (SELECT COUNT(*) FROM prime_teachers ptr WHERE ptr.school_id = ps.school_id AND (ptr.is_deleted = 0 OR ptr.is_deleted IS NULL)) AS teacher_count,
                (SELECT COUNT(*) FROM prime_staff psf WHERE psf.school_id = ps.school_id AND (psf.is_deleted = 0 OR psf.is_deleted IS NULL)) AS staff_count,
                (SELECT COUNT(*) FROM dms_documents dd WHERE dd.school_id = ps.school_id AND dd.is_deleted = 0) AS document_count,
                (SELECT COUNT(*) FROM aya_registration_requests rr WHERE rr.school_id = ps.school_id AND rr.stage = "school_role_selected") AS pending_registrations
             FROM prime_schools ps
             INNER JOIN guest_schools gs ON gs.guest_school_id = ps.guest_school_id
             WHERE (ps.is_deleted = 0 OR ps.is_deleted IS NULL)
             ORDER BY ps.school_id ASC'
        );

        $schools = [];
        $totals = ['schools' => 0, 'students' => 0, 'teachers' => 0, 'staff' => 0, 'documents' => 0, 'pending_registrations' => 0];

        if ($stmt !== false) {
            foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $sc = (int) $r['student_count'];
                $tc = (int) $r['teacher_count'];
                $stc = (int) $r['staff_count'];
                $dc = (int) $r['document_count'];
                $prc = (int) $r['pending_registrations'];

                $schools[] = [
                    'school_id' => (int) $r['school_id'],
                    'guest_school_id' => (int) $r['guest_school_id'],
                    'title' => (string) $r['title'],
                    'abb' => (string) $r['abb'],
                    'school_active' => (int) $r['school_active'] === 1,
                    'address' => is_string($r['address'] ?? null) ? $r['address'] : null,
                    'phone' => is_string($r['phone'] ?? null) ? $r['phone'] : null,
                    'website' => is_string($r['website'] ?? null) ? $r['website'] : null,
                    'student_count' => $sc,
                    'teacher_count' => $tc,
                    'staff_count' => $stc,
                    'document_count' => $dc,
                    'pending_registrations' => $prc,
                ];

                $totals['schools']++;
                $totals['students'] += $sc;
                $totals['teachers'] += $tc;
                $totals['staff'] += $stc;
                $totals['documents'] += $dc;
                $totals['pending_registrations'] += $prc;
            }
        }

        return [
            'totals' => $totals,
            'schools' => $schools,
        ];
    }

    // =========================================================================
    // Internal Helpers
    // =========================================================================

    /**
     * @return 'streams'|'courses'|'years'|'sems'|'units'|'subjects'|'chapters'
     */
    private function assertValidCurriculumLevel(string $raw): string
    {
        $clean = strtolower(trim($raw));
        return match ($clean) {
            'streams', 'courses', 'years', 'sems', 'units', 'subjects', 'chapters' => $clean,
            default => throw new NotFoundException("Unknown curriculum level '{$raw}'"),
        };
    }

    private function requireCurriculumEditor(AuthenticatedSession $session, string $level): void
    {
        $role = $session->requireRole();
        if (in_array($role, ['principal', 'school_admin', 'main_admin'], true)) {
            return;
        }
        if ($role === 'teacher' && in_array($level, ['subjects', 'chapters'], true)) {
            return;
        }
        throw new ForbiddenException('forbidden_role', 'Insufficient privileges to modify master curriculum');
    }

    private function requireSchoolStructureEditor(AuthenticatedSession $session, int $schoolId, bool $allowTeacher = false): int
    {
        $role = $session->requireRole();
        $primeId = $this->authService->assertSchoolMember($session->userId, $schoolId);

        if (in_array($role, ['principal', 'school_admin', 'main_admin'], true)) {
            return $primeId;
        }
        if ($role === 'staff' && $session->activeSubRole === 'staff_type_a') {
            return $primeId;
        }
        if ($allowTeacher && $role === 'teacher') {
            return $primeId;
        }
        throw new ForbiddenException('forbidden_role', 'Insufficient privileges to modify school structure');
    }

    private function requireSchoolUserManager(AuthenticatedSession $session, int $schoolId): int
    {
        $role = $session->requireRole();
        $primeId = $this->authService->assertSchoolMember($session->userId, $schoolId);

        if (in_array($role, ['principal', 'school_admin', 'main_admin'], true)) {
            return $primeId;
        }
        if ($role === 'staff' && in_array($session->activeSubRole, ['staff_type_a', 'staff_type_b'], true)) {
            return $primeId;
        }
        throw new ForbiddenException('forbidden_role', 'Insufficient privileges to manage school users');
    }

    private function assertCanManageTargetRole(AuthenticatedSession $session, string $targetRole): void
    {
        $normalized = strtolower(trim($targetRole));
        $allowedTargetRoles = ['junior_kids', 'student', 'guardian', 'teacher', 'staff', 'principal', 'school_admin', 'main_admin', 'trustee', 'ex_student'];
        if (!in_array($normalized, $allowedTargetRoles, true)) {
            throw new ForbiddenException('forbidden_role', 'Target user role is missing or unsupported');
        }
        $actorRole = $session->requireRole();
        if ($actorRole === 'main_admin') {
            return;
        }
        if (in_array($actorRole, ['school_admin', 'principal'], true)) {
            if ($normalized === 'main_admin') {
                throw new ForbiddenException('forbidden_privilege_escalation', 'School admins and principals cannot manage main admin accounts');
            }
            return;
        }
        if ($actorRole === 'staff') {
            if ($session->activeSubRole === 'staff_type_a' && in_array($normalized, ['student', 'junior_kids', 'guardian', 'ex_student'], true)) {
                return;
            }
            if ($session->activeSubRole === 'staff_type_b' && in_array($normalized, ['teacher', 'staff'], true)) {
                return;
            }
            throw new ForbiddenException('forbidden_department_scope', 'Your department does not have permission to manage this user role');
        }
        throw new ForbiddenException('forbidden_role', 'Insufficient privileges to manage school users');
    }

    /**
     * @param 'streams'|'courses'|'years'|'sems'|'units'|'subjects'|'chapters' $level
     * @return array{0: string, 1: string, 2: string, 3: ?string, 4: string, 5: int}
     */
    private function curriculumTableMeta(string $level): array
    {
        return match ($level) {
            'streams' => ['stream', 'stream_id', 'stream_title', 'stream_abbreviation', 'stream_description', 10],
            'courses' => ['courses', 'course_id', 'course_title', 'course_abbreviation', 'course_description', 10],
            'years' => ['course_year', 'course_year_id', 'course_year_title', 'course_year_abbreviation', 'course_year_description', 10],
            'sems' => ['course_sem', 'course_sem_id', 'course_sem_title', 'course_sem_abbreviation', 'course_sem_description', 10],
            'units' => ['course_unit', 'course_unit_id', 'course_unit_title', 'course_unit_abbreviation', 'course_unit_description', 10],
            'subjects' => ['subjects', 'subject_id', 'subject_title', 'subject_abb', 'subject_description', 3],
            'chapters' => ['chapters', 'chapter_id', 'chapter_title', null, 'chapter_description', 0],
        };
    }

    /**
     * @param array<string, mixed> $body
     * @param 'streams'|'courses'|'years'|'sems'|'units'|'subjects'|'chapters' $level
     */
    private function resolveIdFromBody(array $body, string $level): int
    {
        [, $pk] = $this->curriculumTableMeta($level);
        $id = $this->toPositiveInt($body[$pk] ?? ($body['id'] ?? null));
        if ($id === null) {
            throw new ValidationException(['id' => "{$pk} (or id) is required"]);
        }
        return $id;
    }

    /**
     * @param 'streams'|'courses'|'years'|'sems'|'units'|'subjects'|'chapters' $level
     * @return array<string, mixed>
     */
    private function fetchCurriculumItemOrFail(string $level, int $id): array
    {
        $sql = match ($level) {
            'streams' => 'SELECT stream_id AS id, stream_id, stream_title AS title, stream_abbreviation AS abbreviation, stream_description AS description FROM stream WHERE stream_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1',
            'courses' => 'SELECT course_id AS id, course_id, stream_id, course_title AS title, course_abbreviation AS abbreviation, course_description AS description FROM courses WHERE course_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1',
            'years' => 'SELECT course_year_id AS id, course_year_id, course_id, course_year_title AS title, course_year_abbreviation AS abbreviation, course_year_description AS description, COALESCE(has_course_sem, 0) AS has_course_sem FROM course_year WHERE course_year_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1',
            'sems' => 'SELECT course_sem_id AS id, course_sem_id, course_year_id, course_sem_title AS title, course_sem_abbreviation AS abbreviation, course_sem_description AS description, COALESCE(has_course_unit, 0) AS has_course_unit FROM course_sem WHERE course_sem_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1',
            'units' => 'SELECT course_unit_id AS id, course_unit_id, course_sem_id, COALESCE(course_unit_title, "") AS title, COALESCE(course_unit_abbreviation, "") AS abbreviation, course_unit_description AS description FROM course_unit WHERE course_unit_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1',
            'subjects' => 'SELECT subject_id AS id, subject_id, course_id, course_year_id, subject_title AS title, subject_abb AS abbreviation, subject_description AS description, COALESCE(is_optional, 0) AS is_optional FROM subjects WHERE subject_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1',
            'chapters' => 'SELECT chapter_id AS id, chapter_id, subject_id, chapter_title AS title, chapter_description AS description, chapter_position AS position FROM chapters WHERE chapter_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1',
        };

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute([':id' => $id]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException("Curriculum {$level} item not found");
        }
        return $this->normalizeCurriculumRow($level, $row);
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function normalizeCurriculumRow(string $level, array $row): array
    {
        $out = [
            'id' => (int) $row['id'],
            'title' => (string) $row['title'],
            'description' => is_string($row['description'] ?? null) ? $row['description'] : null,
        ];
        if (isset($row['abbreviation'])) {
            $out['abbreviation'] = (string) $row['abbreviation'];
        }
        foreach (['stream_id', 'course_id', 'course_year_id', 'course_sem_id', 'course_unit_id', 'subject_id', 'chapter_id', 'position'] as $intCol) {
            if (array_key_exists($intCol, $row) && $row[$intCol] !== null) {
                $out[$intCol] = (int) $row[$intCol];
            }
        }
        if ($level === 'subjects') {
            $out['is_optional'] = (int) ($row['is_optional'] ?? 0) === 1;
        }
        return $out;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchSchoolClassOrFail(int $schoolId, int $classId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT school_class_id, school_id, course_year_id, COALESCE(class_name, "") AS class_name,
                    class_abb, class_description, academic_year_start, academic_year_end
             FROM school_class
             WHERE school_class_id = :id AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':id' => $classId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('School class not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Class belongs to another school');
        }
        return [
            'school_class_id' => (int) $row['school_class_id'],
            'school_id' => (int) $row['school_id'],
            'course_year_id' => (int) $row['course_year_id'],
            'class_name' => (string) $row['class_name'],
            'class_abb' => is_string($row['class_abb'] ?? null) ? $row['class_abb'] : null,
            'class_description' => is_string($row['class_description'] ?? null) ? $row['class_description'] : null,
            'academic_year_start' => (string) $row['academic_year_start'],
            'academic_year_end' => (string) $row['academic_year_end'],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchDivisionDetailOrFail(int $schoolId, int $divId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT school_div_id, school_id, school_class_id, COALESCE(div_name, "") AS div_name,
                    div_abb, div_description, div_image_link, COALESCE(has_lecture_attendance, 0) AS has_lecture_attendance
             FROM school_div
             WHERE school_div_id = :id AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':id' => $divId]);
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
            'div_abb' => is_string($row['div_abb'] ?? null) ? $row['div_abb'] : null,
            'div_description' => is_string($row['div_description'] ?? null) ? $row['div_description'] : null,
            'div_image_link' => is_string($row['div_image_link'] ?? null) ? $row['div_image_link'] : null,
            'has_lecture_attendance' => (int) $row['has_lecture_attendance'] === 1,
        ];
    }

    private function assertTeacherInSchool(int $teacherId, int $schoolId): void
    {
        $stmt = $this->pdo->prepare('SELECT school_id FROM prime_teachers WHERE teacher_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1');
        $stmt->execute([':id' => $teacherId]);
        $found = $stmt->fetchColumn();
        if ($found === false) {
            throw new NotFoundException('Teacher not found');
        }
        if ((int) $found !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Teacher belongs to another school');
        }
    }

    private function rowExists(string $table, string $pk, int $id): bool
    {
        $stmt = $this->pdo->prepare("SELECT {$pk} FROM {$table} WHERE {$pk} = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1");
        $stmt->execute([':id' => $id]);
        return $stmt->fetchColumn() !== false;
    }

    /**
     * @return list<array<string, mixed>>
     */
    private function fetchRows(string $sql): array
    {
        $stmt = $this->pdo->query($sql);
        if ($stmt === false) {
            throw new RuntimeException('Failed reading curriculum query');
        }
        return $stmt->fetchAll(PDO::FETCH_ASSOC);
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
