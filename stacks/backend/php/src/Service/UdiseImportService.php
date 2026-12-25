<?php

declare(strict_types=1);

namespace Aya\Service;

use Aya\Exception\ForbiddenException;
use Aya\Exception\ValidationException;
use Aya\Security\AuthContextService;
use Aya\Security\AuthenticatedSession;
use DateTimeImmutable;
use PDO;
use Psr\Http\Message\UploadedFileInterface;
use RuntimeException;
use SimpleXMLElement;
use Throwable;
use ZipArchive;

final class UdiseImportService
{
    private const MAX_UPLOAD_BYTES = 5 * 1024 * 1024;
    private const MAX_UNCOMPRESSED_XML_BYTES = 5 * 1024 * 1024;
    private const MAX_ROWS = 2000;

    /**
     * @var array<string, list<string>>
     */
    private const HEADER_ALIASES = [
        'student_name' => ['student_name', 'name', 'full_name', 'pupil_name', 'learner_name', 'name_of_student'],
        'class_name' => ['class_name', 'class', 'grade', 'std', 'standard', 'class_std'],
        'div_name' => ['div_name', 'division', 'div', 'section', 'sec'],
        'roll_number' => ['roll_number', 'roll_no', 'roll', 'sr_no', 'serial_no'],
        'date_of_birth' => ['date_of_birth', 'dob', 'birth_date', 'birthdate'],
        'sex' => ['sex', 'gender'],
        'udise_pen' => ['udise_pen', 'pen', 'student_pen', 'permanent_education_number', 'udise_student_id'],
        'apaar_id' => ['apaar_id', 'apaar', 'apaar_no', 'apaar_number', 'abc_id'],
        'guardian_name' => ['guardian_name', 'parent_name', 'father_name', 'mother_name', 'guardian'],
        'guardian_phone' => ['guardian_phone', 'parent_phone', 'mobile', 'mobile_no', 'phone', 'contact_no', 'parent_mobile'],
        'guardian_email' => ['guardian_email', 'parent_email', 'email', 'email_id'],
    ];

    /**
     * @var list<array{title: string, category: string}>
     */
    private const DEFAULT_ADMISSION_CHECKLISTS = [
        ['title' => 'Birth Certificate', 'category' => 'identity'],
        ['title' => 'APAAR / Aadhaar Copy', 'category' => 'identity'],
        ['title' => 'Previous School Transfer Certificate', 'category' => 'academic'],
    ];

    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService
    ) {
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function importUdise(
        AuthenticatedSession $session,
        int $schoolId,
        array $body,
        ?UploadedFileInterface $file = null
    ): array {
        $actorPrimeId = $this->requireUdiseImporterRole($session, $schoolId);

        $dryRun = true;
        if (array_key_exists('dry_run', $body)) {
            $rawDry = $body['dry_run'];
            if (is_bool($rawDry)) {
                $dryRun = $rawDry;
            } elseif (is_string($rawDry)) {
                $dryRun = !in_array(strtolower(trim($rawDry)), ['0', 'false', 'no', 'off'], true);
            } else {
                $dryRun = (bool) $rawDry;
            }
        }

        $filename = is_string($body['filename'] ?? null) && trim($body['filename']) !== ''
            ? basename(trim($body['filename']))
            : 'udise-import.csv';

        $matrix = $this->loadTabularRows($body, $file, $filename);
        if (count($matrix) < 2) {
            throw new ValidationException(['file' => 'UDISE+ file must contain a header row and at least one student row']);
        }

        $headerMap = $this->buildHeaderMap($matrix[0]);
        if (!isset($headerMap['student_name']) || !isset($headerMap['class_name'])) {
            throw new ValidationException([
                'file' => 'Header row must include at least student_name (or name) and class_name (or class) columns',
            ]);
        }

        $dataRows = array_slice($matrix, 1, self::MAX_ROWS);
        $validRows = [];
        $errors = [];

        foreach ($dataRows as $offset => $cols) {
            $rowNumber = $offset + 2;
            $nonEmpty = array_filter($cols, static fn ($c): bool => trim((string) $c) !== '');
            if ($nonEmpty === []) {
                continue;
            }

            $get = static function (string $key) use ($headerMap, $cols): string {
                if (!isset($headerMap[$key])) {
                    return '';
                }
                return trim((string) ($cols[$headerMap[$key]] ?? ''));
            };

            $studentName = $get('student_name');
            $className = $get('class_name');
            $divName = $get('div_name') !== '' ? $get('div_name') : 'A';
            $rawRoll = $get('roll_number');
            $rollNumber = ($rawRoll !== '' && is_numeric($rawRoll)) ? max(1, min(999, (int) $rawRoll)) : null;
            $dob = $this->normalizeDate($get('date_of_birth'));
            $sex = $this->normalizeSex($get('sex'));
            $udisePen = $get('udise_pen') !== '' ? substr($get('udise_pen'), 0, 32) : null;
            $apaarId = $get('apaar_id') !== '' ? substr($get('apaar_id'), 0, 32) : null;
            $guardianName = $get('guardian_name') !== '' ? $get('guardian_name') : null;
            $guardianPhone = $get('guardian_phone') !== '' ? $get('guardian_phone') : null;
            $guardianEmail = $get('guardian_email') !== '' ? strtolower($get('guardian_email')) : null;

            if ($studentName === '') {
                $errors[] = ['row' => $rowNumber, 'error' => 'student_name is required'];
                continue;
            }
            if ($className === '') {
                $errors[] = ['row' => $rowNumber, 'error' => 'class_name is required'];
                continue;
            }

            $validRows[] = [
                'row_number' => $rowNumber,
                'student_name' => $studentName,
                'class_name' => $className,
                'div_name' => $divName,
                'roll_number' => $rollNumber,
                'date_of_birth' => $dob,
                'sex' => $sex,
                'udise_pen' => $udisePen,
                'apaar_id' => $apaarId,
                'guardian_name' => $guardianName,
                'guardian_phone' => $guardianPhone,
                'guardian_email' => $guardianEmail,
            ];
        }

        if ($validRows === []) {
            throw new ValidationException([
                'file' => 'No valid student rows found in UDISE+ file',
            ]);
        }

        // Compute preview delta
        $existingClasses = $this->fetchExistingClasses($schoolId);
        $existingDivs = $this->fetchExistingDivisions($schoolId);
        $existingChecklistCount = $this->countExistingChecklists($schoolId);

        $classesToCreate = 0;
        $divisionsToCreate = 0;
        $seenClasses = [];
        $seenDivs = [];
        $guardiansCount = 0;

        foreach ($validRows as $r) {
            $clsKey = strtolower($r['class_name']);
            if (!isset($existingClasses[$clsKey]) && !isset($seenClasses[$clsKey])) {
                $classesToCreate++;
                $seenClasses[$clsKey] = true;
            }
            $divKey = $clsKey . '::' . strtolower($r['div_name']);
            if (!isset($existingDivs[$divKey]) && !isset($seenDivs[$divKey])) {
                $divisionsToCreate++;
                $seenDivs[$divKey] = true;
            }
            if ($r['guardian_name'] !== null || $r['guardian_phone'] !== null || $r['guardian_email'] !== null) {
                $guardiansCount++;
            }
        }

        $checklistsToSeed = $this->countMissingDefaultChecklists($schoolId);

        if ($dryRun) {
            return [
                'dry_run' => true,
                'batch_id' => null,
                'school_id' => $schoolId,
                'filename' => $filename,
                'rows_parsed' => count($validRows) + count($errors),
                'valid_rows' => count($validRows),
                'invalid_rows' => count($errors),
                'classes_to_create' => $classesToCreate,
                'divisions_to_create' => $divisionsToCreate,
                'students_to_upsert' => count($validRows),
                'guardians_to_upsert' => $guardiansCount,
                'checklists_to_seed' => $checklistsToSeed,
                'existing_checklists' => $existingChecklistCount,
                'sample_rows' => array_slice($validRows, 0, 10),
                'errors' => $errors,
            ];
        }

        $classesCreated = 0;
        $divisionsCreated = 0;
        $studentsUpserted = 0;
        $guardiansUpserted = 0;
        $checklistsCreated = 0;
        $batchId = null;

        $this->pdo->beginTransaction();
        try {
            $courseYearId = $this->ensureDefaultCourseYearId($actorPrimeId);

            foreach ($validRows as $row) {
                [$classId, $clsWasCreated] = $this->findOrCreateClass($schoolId, $courseYearId, $row['class_name'], $actorPrimeId);
                if ($clsWasCreated) {
                    $classesCreated++;
                }

                [$divId, $divWasCreated] = $this->findOrCreateDivision($schoolId, $classId, $row['div_name'], $actorPrimeId);
                if ($divWasCreated) {
                    $divisionsCreated++;
                }

                $studentId = $this->upsertStudent($schoolId, $classId, $divId, $row, $actorPrimeId);
                $studentsUpserted++;

                if ($row['guardian_name'] !== null || $row['guardian_phone'] !== null || $row['guardian_email'] !== null) {
                    $this->upsertGuardian($schoolId, $studentId, $row, $actorPrimeId);
                    $guardiansUpserted++;
                }
            }

            $checklistsCreated = $this->ensureDefaultChecklists($schoolId, $actorPrimeId);

            $insBatch = $this->pdo->prepare(
                'INSERT INTO udise_import_batches
                    (school_id, source_filename, rows_parsed, classes_created, divisions_created,
                     students_upserted, guardians_upserted, checklists_created, created_by_prime_id, date_created)
                 VALUES
                    (:sid, :fname, :parsed, :cls, :div, :stu, :grd, :chk, :pid, NOW(6))'
            );
            $insBatch->execute([
                ':sid' => $schoolId,
                ':fname' => substr($filename, 0, 255),
                ':parsed' => count($validRows) + count($errors),
                ':cls' => $classesCreated,
                ':div' => $divisionsCreated,
                ':stu' => $studentsUpserted,
                ':grd' => $guardiansUpserted,
                ':chk' => $checklistsCreated,
                ':pid' => $actorPrimeId,
            ]);
            $batchId = (int) $this->pdo->lastInsertId();

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'dry_run' => false,
            'batch_id' => $batchId,
            'school_id' => $schoolId,
            'filename' => $filename,
            'rows_parsed' => count($validRows) + count($errors),
            'valid_rows' => count($validRows),
            'invalid_rows' => count($errors),
            'classes_created' => $classesCreated,
            'divisions_created' => $divisionsCreated,
            'students_upserted' => $studentsUpserted,
            'guardians_upserted' => $guardiansUpserted,
            'checklists_created' => $checklistsCreated,
            'sample_rows' => array_slice($validRows, 0, 10),
            'errors' => $errors,
        ];
    }

    private function requireUdiseImporterRole(AuthenticatedSession $session, int $schoolId): int
    {
        $role = $session->requireRole();
        $primeId = $this->authService->assertSchoolMember($session->userId, $schoolId);
        if (in_array($role, ['school_admin', 'principal', 'main_admin'], true)) {
            return $primeId;
        }
        if ($role === 'staff' && $session->activeSubRole === 'staff_type_a') {
            return $primeId;
        }
        throw new ForbiddenException('forbidden_role', 'UDISE+ import requires school_admin, principal, main_admin, or Registrar (staff_type_a)');
    }

    /**
     * @param array<string, mixed> $body
     * @return list<list<string>>
     */
    private function loadTabularRows(array $body, ?UploadedFileInterface $file, string &$filename): array
    {
        if ($file !== null && $file->getError() === UPLOAD_ERR_OK) {
            $size = $file->getSize();
            if ($size !== null && $size > self::MAX_UPLOAD_BYTES) {
                throw new ValidationException(['file' => 'Uploaded file exceeds maximum allowed size of 5 MB']);
            }
            $clientName = $file->getClientFilename();
            if (is_string($clientName) && trim($clientName) !== '') {
                $filename = basename(trim($clientName));
            }
            $stream = $file->getStream();
            if ($stream->isSeekable()) {
                $stream->rewind();
            }
            $bytes = (string) $stream->getContents();
            if (strlen($bytes) > self::MAX_UPLOAD_BYTES) {
                throw new ValidationException(['file' => 'Uploaded file exceeds maximum allowed size of 5 MB']);
            }
            $ext = strtolower(pathinfo($filename, PATHINFO_EXTENSION));
            if ($ext === 'xlsx' || str_starts_with($bytes, "PK\x03\x04")) {
                return $this->parseXlsxBytes($bytes);
            }
            return $this->parseCsvString($bytes);
        }

        $csvText = is_string($body['csv_text'] ?? null) ? $body['csv_text'] : '';
        if (strlen($csvText) > self::MAX_UPLOAD_BYTES) {
            throw new ValidationException(['csv_text' => 'CSV text exceeds maximum allowed size of 5 MB']);
        }
        if (trim($csvText) === '') {
            throw new ValidationException(['csv_text' => 'Provide a non-empty .csv/.xlsx file or csv_text payload']);
        }
        return $this->parseCsvString($csvText);
    }

    /**
     * @return list<list<string>>
     */
    private function parseCsvString(string $csvText): array
    {
        $csvText = ltrim($csvText, "\xEF\xBB\xBF");
        $fh = fopen('php://temp', 'r+b');
        if (!is_resource($fh)) {
            throw new RuntimeException('Failed to open temporary CSV buffer');
        }
        fwrite($fh, $csvText);
        rewind($fh);

        $rows = [];
        try {
            while (($cols = fgetcsv($fh, 0, ',', '"', '')) !== false) {
                if ($cols === [null]) {
                    continue;
                }
                $rows[] = array_map(static fn ($v): string => (string) $v, $cols);
                if (count($rows) >= self::MAX_ROWS + 1) {
                    break;
                }
            }
        } finally {
            fclose($fh);
        }
        return $rows;
    }

    /**
     * Zero-dependency XLSX parser using ZipArchive + SimpleXMLElement with zip-bomb limits.
     *
     * @return list<list<string>>
     */
    private function parseXlsxBytes(string $bytes): array
    {
        $tmpPath = tempnam(sys_get_temp_dir(), 'aya_udise_');
        if ($tmpPath === false) {
            throw new RuntimeException('Unable to allocate temporary file for XLSX parsing');
        }
        file_put_contents($tmpPath, $bytes);

        $zip = new ZipArchive();
        try {
            if ($zip->open($tmpPath) !== true) {
                throw new ValidationException(['file' => 'Invalid or corrupted .xlsx archive']);
            }

            $sharedStrings = [];
            $ssStat = $zip->statName('xl/sharedStrings.xml');
            if (is_array($ssStat)) {
                if ((int) $ssStat['size'] > self::MAX_UNCOMPRESSED_XML_BYTES) {
                    throw new ValidationException(['file' => 'XLSX sharedStrings.xml exceeds uncompressed size safety limit (5 MB)']);
                }
                $ssXml = $zip->getFromName('xl/sharedStrings.xml');
                if (is_string($ssXml) && $ssXml !== '') {
                    $sx = @simplexml_load_string($ssXml, SimpleXMLElement::class, LIBXML_NONET | LIBXML_NOCDATA);
                    if ($sx instanceof SimpleXMLElement) {
                        foreach ($sx->si as $si) {
                            $text = '';
                            if (isset($si->t)) {
                                $text = (string) $si->t;
                            } elseif (isset($si->r)) {
                                foreach ($si->r as $run) {
                                    $text .= (string) $run->t;
                                }
                            }
                            $sharedStrings[] = $text;
                        }
                    }
                }
            }

            $sheetPath = 'xl/worksheets/sheet1.xml';
            $sheetStat = $zip->statName($sheetPath);
            if (!is_array($sheetStat)) {
                throw new ValidationException(['file' => 'XLSX workbook is missing xl/worksheets/sheet1.xml']);
            }
            if ((int) $sheetStat['size'] > self::MAX_UNCOMPRESSED_XML_BYTES) {
                throw new ValidationException(['file' => 'XLSX worksheet exceeds uncompressed size safety limit (5 MB)']);
            }
            $sheetXml = $zip->getFromName($sheetPath);
            if (!is_string($sheetXml) || $sheetXml === '') {
                throw new ValidationException(['file' => 'XLSX worksheet is empty']);
            }

            $doc = @simplexml_load_string($sheetXml, SimpleXMLElement::class, LIBXML_NONET | LIBXML_NOCDATA);
            if (!$doc instanceof SimpleXMLElement || !isset($doc->sheetData)) {
                throw new ValidationException(['file' => 'Unable to parse XLSX worksheet XML']);
            }

            $rows = [];
            foreach ($doc->sheetData->row as $xmlRow) {
                $rowVals = [];
                $maxCol = -1;
                foreach ($xmlRow->c as $cell) {
                    $ref = (string) ($cell['r'] ?? '');
                    $colIdx = $this->xlsxColRefToIndex($ref);
                    if ($colIdx < 0) {
                        $colIdx = $maxCol + 1;
                    }
                    $maxCol = max($maxCol, $colIdx);
                    $type = (string) ($cell['t'] ?? '');
                    $val = '';
                    if ($type === 's') {
                        $ssIdx = (int) ((string) ($cell->v ?? 0));
                        $val = $sharedStrings[$ssIdx] ?? '';
                    } elseif ($type === 'inlineStr' && isset($cell->is->t)) {
                        $val = (string) $cell->is->t;
                    } else {
                        $val = (string) ($cell->v ?? '');
                    }
                    $rowVals[$colIdx] = $val;
                }
                if ($maxCol >= 0) {
                    $dense = [];
                    for ($i = 0; $i <= $maxCol; $i++) {
                        $dense[] = $rowVals[$i] ?? '';
                    }
                    $rows[] = $dense;
                }
                if (count($rows) >= self::MAX_ROWS + 1) {
                    break;
                }
            }

            return $rows;
        } finally {
            @$zip->close();
            @unlink($tmpPath);
        }
    }

    private function xlsxColRefToIndex(string $cellRef): int
    {
        if (preg_match('/^([A-Z]+)/i', $cellRef, $m) !== 1) {
            return -1;
        }
        $letters = strtoupper($m[1]);
        $index = 0;
        $len = strlen($letters);
        for ($i = 0; $i < $len; $i++) {
            $index = $index * 26 + (ord($letters[$i]) - ord('A') + 1);
        }
        return $index - 1;
    }

    /**
     * @param list<string> $headerRow
     * @return array<string, int>
     */
    private function buildHeaderMap(array $headerRow): array
    {
        $map = [];
        foreach ($headerRow as $idx => $rawHeader) {
            $norm = trim((string) preg_replace('/[^a-z0-9]+/i', '_', strtolower(trim($rawHeader))), '_');
            if ($norm === '') {
                continue;
            }
            foreach (self::HEADER_ALIASES as $canonical => $aliases) {
                if (!isset($map[$canonical]) && in_array($norm, $aliases, true)) {
                    $map[$canonical] = $idx;
                    break;
                }
            }
        }
        return $map;
    }

    /**
     * @return array<string, int>
     */
    private function fetchExistingClasses(int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT school_class_id, class_name FROM school_class
             WHERE school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)'
        );
        $stmt->execute([':sid' => $schoolId]);
        $map = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $name = strtolower(trim((string) ($r['class_name'] ?? '')));
            if ($name !== '') {
                $map[$name] = (int) $r['school_class_id'];
            }
        }
        return $map;
    }

    /**
     * @return array<string, int>
     */
    private function fetchExistingDivisions(int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT sd.school_div_id, sd.div_name, sc.class_name
             FROM school_div sd
             INNER JOIN school_class sc ON sc.school_class_id = sd.school_class_id
             WHERE sd.school_id = :sid AND (sd.is_deleted = 0 OR sd.is_deleted IS NULL)'
        );
        $stmt->execute([':sid' => $schoolId]);
        $map = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $key = strtolower(trim((string) ($r['class_name'] ?? ''))) . '::' . strtolower(trim((string) ($r['div_name'] ?? '')));
            $map[$key] = (int) $r['school_div_id'];
        }
        return $map;
    }

    private function countExistingChecklists(int $schoolId): int
    {
        $stmt = $this->pdo->prepare(
            'SELECT COUNT(*) FROM dms_requirements WHERE school_id = :sid AND target_role = "student" AND is_deleted = 0'
        );
        $stmt->execute([':sid' => $schoolId]);
        return (int) $stmt->fetchColumn();
    }

    private function countMissingDefaultChecklists(int $schoolId): int
    {
        $missing = 0;
        $stmt = $this->pdo->prepare(
            'SELECT COUNT(*) FROM dms_requirements
             WHERE school_id = :sid AND target_role = "student" AND LOWER(title) = LOWER(:title) AND is_deleted = 0'
        );
        foreach (self::DEFAULT_ADMISSION_CHECKLISTS as $chk) {
            $stmt->execute([':sid' => $schoolId, ':title' => $chk['title']]);
            if ((int) $stmt->fetchColumn() === 0) {
                $missing++;
            }
        }
        return $missing;
    }

    private function ensureDefaultCourseYearId(int $actorPrimeId): int
    {
        $cyStmt = $this->pdo->query(
            'SELECT course_year_id FROM course_year WHERE (is_deleted = 0 OR is_deleted IS NULL) ORDER BY course_year_id ASC LIMIT 1'
        );
        $cyVal = $cyStmt !== false ? $cyStmt->fetchColumn() : false;
        if ($cyVal !== false) {
            return (int) $cyVal;
        }

        $streamStmt = $this->pdo->query(
            'SELECT stream_id FROM stream WHERE (is_deleted = 0 OR is_deleted IS NULL) ORDER BY stream_id ASC LIMIT 1'
        );
        $streamVal = $streamStmt !== false ? $streamStmt->fetchColumn() : false;
        if ($streamVal !== false) {
            $streamId = (int) $streamVal;
        } else {
            $this->pdo->prepare(
                'INSERT INTO stream (stream_title, stream_abbreviation, is_deleted, stream_description, created_by_user_prime_id, date_created, date_modified)
                 VALUES ("K-12 General", "K12", 0, "Auto-created during UDISE+ onboarding", :pid, NOW(6), NOW(6))'
            )->execute([':pid' => $actorPrimeId]);
            $streamId = (int) $this->pdo->lastInsertId();
        }

        $courseStmt = $this->pdo->query(
            'SELECT course_id FROM courses WHERE (is_deleted = 0 OR is_deleted IS NULL) ORDER BY course_id ASC LIMIT 1'
        );
        $courseVal = $courseStmt !== false ? $courseStmt->fetchColumn() : false;
        if ($courseVal !== false) {
            $courseId = (int) $courseVal;
        } else {
            $this->pdo->prepare(
                'INSERT INTO courses (course_title, course_abbreviation, stream_id, course_description, is_deleted, created_by_user_prime_id, date_created, date_modified)
                 VALUES ("School Curriculum", "GEN", :stid, "Auto-created during UDISE+ onboarding", 0, :pid, NOW(6), NOW(6))'
            )->execute([':stid' => $streamId, ':pid' => $actorPrimeId]);
            $courseId = (int) $this->pdo->lastInsertId();
        }

        $this->pdo->prepare(
            'INSERT INTO course_year (course_year_title, course_year_abbreviation, course_id, has_course_sem, course_year_description, is_deleted, created_by_user_prime_id, date_created, date_modified)
             VALUES ("Academic Year 2026-27", "AY26", :cid, 0, "Auto-created during UDISE+ onboarding", 0, :pid, NOW(6), NOW(6))'
        )->execute([':cid' => $courseId, ':pid' => $actorPrimeId]);
        return (int) $this->pdo->lastInsertId();
    }

    /**
     * @return array{0: int, 1: bool}
     */
    private function findOrCreateClass(int $schoolId, int $courseYearId, string $className, int $actorPrimeId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT school_class_id FROM school_class
             WHERE school_id = :sid AND LOWER(class_name) = LOWER(:name) AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':sid' => $schoolId, ':name' => $className]);
        $existing = $stmt->fetchColumn();
        if ($existing !== false) {
            return [(int) $existing, false];
        }

        $abb = strtoupper(substr(preg_replace('/[^A-Za-z0-9]/', '', $className) ?: 'CLS', 0, 3));
        $ins = $this->pdo->prepare(
            'INSERT INTO school_class
                (course_year_id, school_id, class_name, class_description, academic_year_start, academic_year_end,
                 has_student_chat_room, student_chat_room, has_guardian_chat_room, guardian_chat_room,
                 class_abb, is_class_expired, is_deleted, created_by_user_prime_id, date_created, date_modified)
             VALUES
                (:cyid, :sid, :name, "Imported via UDISE+", "2026-06-01", "2027-04-30",
                 0, "", 0, "", :abb, 0, 0, :pid, NOW(6), NOW(6))'
        );
        $ins->execute([
            ':cyid' => $courseYearId,
            ':sid' => $schoolId,
            ':name' => substr($className, 0, 255),
            ':abb' => $abb,
            ':pid' => $actorPrimeId,
        ]);
        return [(int) $this->pdo->lastInsertId(), true];
    }

    /**
     * @return array{0: int, 1: bool}
     */
    private function findOrCreateDivision(int $schoolId, int $classId, string $divName, int $actorPrimeId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT school_div_id FROM school_div
             WHERE school_id = :sid AND school_class_id = :cid AND LOWER(div_name) = LOWER(:name)
               AND (is_deleted = 0 OR is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':sid' => $schoolId, ':cid' => $classId, ':name' => $divName]);
        $existing = $stmt->fetchColumn();
        if ($existing !== false) {
            return [(int) $existing, false];
        }

        $abb = strtoupper(substr(preg_replace('/[^A-Za-z0-9]/', '', $divName) ?: 'A', 0, 3));
        $ins = $this->pdo->prepare(
            'INSERT INTO school_div
                (school_id, school_class_id, auto_attendance, has_student_chat_room, student_chat_room,
                 has_guardian_chat_room, guardian_chat_room, div_name, div_description, div_abb,
                 is_deleted, created_by_user_prime_id, date_created, date_modified)
             VALUES
                (:sid, :cid, 0, 0, "", 0, "", :name, "Imported via UDISE+", :abb, 0, :pid, NOW(6), NOW(6))'
        );
        $ins->execute([
            ':sid' => $schoolId,
            ':cid' => $classId,
            ':name' => substr($divName, 0, 255),
            ':abb' => $abb,
            ':pid' => $actorPrimeId,
        ]);
        return [(int) $this->pdo->lastInsertId(), true];
    }

    /**
     * @param array<string, mixed> $row
     */
    private function upsertStudent(int $schoolId, int $classId, int $divId, array $row, int $actorPrimeId): int
    {
        [$firstName, $lastName] = $this->splitName((string) $row['student_name']);
        $udisePen = $row['udise_pen'];
        $apaarId = $row['apaar_id'];
        $rollNumber = $row['roll_number'];
        $dob = (string) $row['date_of_birth'];
        $sex = (string) $row['sex'];
        $regId = is_string($udisePen) && $udisePen !== ''
            ? "UDISE-{$udisePen}"
            : sprintf('S%d-%s-%s', $schoolId, substr(preg_replace('/[^A-Z0-9]/i', '', $firstName) ?: 'STU', 0, 6), substr(md5($divId . '|' . strtolower((string) $row['student_name'])), 0, 6));

        $existingId = null;
        if (is_string($udisePen) && $udisePen !== '') {
            $stmt = $this->pdo->prepare(
                'SELECT student_id FROM prime_students
                 WHERE school_id = :sid AND udise_pen = :pen AND (is_deleted = 0 OR is_deleted IS NULL)
                 LIMIT 1'
            );
            $stmt->execute([':sid' => $schoolId, ':pen' => $udisePen]);
            $val = $stmt->fetchColumn();
            if ($val !== false) {
                $existingId = (int) $val;
            }
        }
        if ($existingId === null) {
            $stmt = $this->pdo->prepare(
                'SELECT student_id FROM prime_students
                 WHERE school_id = :sid AND school_student_reg_id = :reg AND (is_deleted = 0 OR is_deleted IS NULL)
                 LIMIT 1'
            );
            $stmt->execute([':sid' => $schoolId, ':reg' => $regId]);
            $val = $stmt->fetchColumn();
            if ($val !== false) {
                $existingId = (int) $val;
            }
        }
        if ($existingId === null) {
            $stmt = $this->pdo->prepare(
                'SELECT student_id FROM prime_students
                 WHERE school_id = :sid AND school_div_id = :did
                   AND LOWER(student_first_name) = LOWER(:fn)
                   AND LOWER(COALESCE(student_last_name, "")) = LOWER(:ln)
                   AND (is_deleted = 0 OR is_deleted IS NULL)
                 LIMIT 1'
            );
            $stmt->execute([':sid' => $schoolId, ':did' => $divId, ':fn' => $firstName, ':ln' => $lastName]);
            $val = $stmt->fetchColumn();
            if ($val !== false) {
                $existingId = (int) $val;
            }
        }

        if ($existingId !== null) {
            $this->pdo->prepare(
                'UPDATE prime_students
                 SET school_class_id = :cid,
                     school_div_id = :did,
                     roll_number = COALESCE(:roll, roll_number),
                     student_first_name = :fn,
                     student_last_name = :ln,
                     student_sex = :sex,
                     date_of_birth = :dob,
                     apaar_id = COALESCE(:apaar, apaar_id),
                     udise_pen = COALESCE(:pen, udise_pen),
                     date_modified = NOW(6)
                 WHERE student_id = :stid AND school_id = :sid'
            )->execute([
                ':cid' => $classId,
                ':did' => $divId,
                ':roll' => $rollNumber,
                ':fn' => $firstName,
                ':ln' => $lastName,
                ':sex' => $sex,
                ':dob' => $dob,
                ':apaar' => $apaarId,
                ':pen' => $udisePen,
                ':stid' => $existingId,
                ':sid' => $schoolId,
            ]);
            return $existingId;
        }

        $emailSlug = strtolower(preg_replace('/[^a-z0-9]/i', '', $regId) ?: bin2hex(random_bytes(4)));
        $syntheticEmail = "student.{$schoolId}.{$emailSlug}@udise.aya.local";
        $userId = $this->findOrCreateUser((string) $row['student_name'], $syntheticEmail, null, 'student');
        $primeId = $this->createPrimeUser($schoolId, $userId, 'student', $firstName, $lastName, $sex, $dob);

        $abb = strtoupper(substr($firstName, 0, 2) . ($lastName !== '' ? substr($lastName, 0, 1) : 'S'));
        $insStu = $this->pdo->prepare(
            'INSERT INTO prime_students
                (roll_number, prime_id, user_sub_account_type, school_student_reg_id,
                 school_id, school_div_id, school_class_id, student_lat, student_lan, location_tracking,
                 student_sex, student_abb, student_first_name, student_middle_name, student_last_name,
                 is_junior, student_email_address, is_deleted, created_by_user_prime_id,
                 date_of_birth, apaar_id, udise_pen, date_created, date_modified)
             VALUES
                (:roll, :pid, "student", :reg,
                 :sid, :did, :cid, 0.0, 0.0, 0,
                 :sex, :abb, :fn, "", :ln,
                 0, :email, 0, :cpid,
                 :dob, :apaar, :pen, NOW(6), NOW(6))'
        );
        $insStu->execute([
            ':roll' => $rollNumber,
            ':pid' => $primeId,
            ':reg' => $regId,
            ':sid' => $schoolId,
            ':did' => $divId,
            ':cid' => $classId,
            ':sex' => $sex,
            ':abb' => substr($abb, 0, 3),
            ':fn' => $firstName,
            ':ln' => $lastName,
            ':email' => $syntheticEmail,
            ':cpid' => $actorPrimeId,
            ':dob' => $dob,
            ':apaar' => $apaarId,
            ':pen' => $udisePen,
        ]);
        return (int) $this->pdo->lastInsertId();
    }

    /**
     * @param array<string, mixed> $row
     */
    private function upsertGuardian(int $schoolId, int $studentId, array $row, int $actorPrimeId): void
    {
        $rawName = is_string($row['guardian_name'] ?? null) && $row['guardian_name'] !== ''
            ? $row['guardian_name']
            : ('Guardian of ' . (string) $row['student_name']);
        $phone = is_string($row['guardian_phone'] ?? null) && $row['guardian_phone'] !== '' ? $row['guardian_phone'] : null;
        $email = is_string($row['guardian_email'] ?? null) && $row['guardian_email'] !== '' ? $row['guardian_email'] : null;
        [$firstName, $lastName] = $this->splitName($rawName);

        $chk = $this->pdo->prepare(
            'SELECT guardian_id FROM prime_guardians
             WHERE school_id = :sid AND student_id = :stid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY guardian_id ASC LIMIT 1'
        );
        $chk->execute([':sid' => $schoolId, ':stid' => $studentId]);
        $existingId = $chk->fetchColumn();
        if ($existingId !== false) {
            $this->pdo->prepare(
                'UPDATE prime_guardians
                 SET guardian_first_name = :fn,
                     guardian_last_name = :ln,
                     guardian_phone_number = COALESCE(:phone, guardian_phone_number),
                     guardian_email_address = COALESCE(:email, guardian_email_address),
                     date_modified = NOW(6)
                 WHERE guardian_id = :gid AND school_id = :sid'
            )->execute([
                ':fn' => $firstName,
                ':ln' => $lastName,
                ':phone' => $phone,
                ':email' => $email,
                ':gid' => (int) $existingId,
                ':sid' => $schoolId,
            ]);
            return;
        }

        $effectiveEmail = $email ?? sprintf('guardian.%d.%d@udise.aya.local', $schoolId, $studentId);
        $userId = $this->findOrCreateUser($rawName, $effectiveEmail, $phone, 'guardian');
        $primeId = $this->createPrimeUser($schoolId, $userId, 'guardian', $firstName, $lastName, 'U', '1990-01-01');
        $abb = strtoupper(substr($firstName, 0, 2) . ($lastName !== '' ? substr($lastName, 0, 1) : 'G'));

        $this->pdo->prepare(
            'INSERT INTO prime_guardians
                (prime_id, student_id, school_id, user_sub_account_type, guardian_abb,
                 guardian_first_name, guardian_middle_name, guardian_last_name,
                 guardian_email_address, guardian_phone_number, is_deleted,
                 created_by_user_prime_id, date_created, date_modified)
             VALUES
                (:pid, :stid, :sid, "guardian_type_a", :abb,
                 :fn, "", :ln,
                 :email, :phone, 0,
                 :cpid, NOW(6), NOW(6))'
        )->execute([
            ':pid' => $primeId,
            ':stid' => $studentId,
            ':sid' => $schoolId,
            ':abb' => substr($abb, 0, 3),
            ':fn' => $firstName,
            ':ln' => $lastName,
            ':email' => $effectiveEmail,
            ':phone' => $phone,
            ':cpid' => $actorPrimeId,
        ]);
    }

    private function ensureDefaultChecklists(int $schoolId, int $actorPrimeId): int
    {
        $created = 0;
        $chk = $this->pdo->prepare(
            'SELECT COUNT(*) FROM dms_requirements
             WHERE school_id = :sid AND target_role = "student" AND LOWER(title) = LOWER(:title) AND is_deleted = 0'
        );
        $ins = $this->pdo->prepare(
            'INSERT INTO dms_requirements
                (school_id, target_role, school_class_id, department_scope, title, category,
                 is_mandatory, requires_expiry, requires_physical_original, is_deleted,
                 created_by_prime_id, created_at, updated_at)
             VALUES
                (:sid, "student", NULL, "admissions_office", :title, :cat,
                 1, 0, 0, 0,
                 :pid, NOW(6), NOW(6))'
        );

        foreach (self::DEFAULT_ADMISSION_CHECKLISTS as $item) {
            $chk->execute([':sid' => $schoolId, ':title' => $item['title']]);
            if ((int) $chk->fetchColumn() > 0) {
                continue;
            }
            $ins->execute([
                ':sid' => $schoolId,
                ':title' => $item['title'],
                ':cat' => $item['category'],
                ':pid' => $actorPrimeId,
            ]);
            $created++;
        }
        return $created;
    }

    private function findOrCreateUser(string $fullName, ?string $email, ?string $phone, string $role): int
    {
        if ($email !== null) {
            $stmt = $this->pdo->prepare('SELECT user_id FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1');
            $stmt->execute([':email' => $email]);
            $val = $stmt->fetchColumn();
            if ($val !== false) {
                return (int) $val;
            }
        }
        if ($phone !== null) {
            $stmt = $this->pdo->prepare('SELECT user_id FROM users WHERE phone = :phone LIMIT 1');
            $stmt->execute([':phone' => $phone]);
            $val = $stmt->fetchColumn();
            if ($val !== false) {
                return (int) $val;
            }
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO users (profile_id, email, name, phone, country_code, password_hash, user_blocked, user_is, otp_verified, date_created, date_modified)
             VALUES (:pid, :email, :name, :phone, "+91", :pw, 0, :uis, 1, NOW(6), NOW(6))'
        );
        $ins->execute([
            ':pid' => 'aya-udise-' . bin2hex(random_bytes(6)),
            ':email' => $email,
            ':name' => substr($fullName, 0, 255),
            ':phone' => $phone,
            ':pw' => password_hash(bin2hex(random_bytes(12)), PASSWORD_BCRYPT),
            ':uis' => $role,
        ]);
        return (int) $this->pdo->lastInsertId();
    }

    private function createPrimeUser(
        int $schoolId,
        int $userId,
        string $role,
        string $firstName,
        string $lastName,
        string $sex,
        string $dob
    ): int {
        $chk = $this->pdo->prepare(
            'SELECT user_prime_id FROM prime_users WHERE school_id = :sid AND user_id = :uid AND default_account_type = :role LIMIT 1'
        );
        $chk->execute([':sid' => $schoolId, ':uid' => $userId, ':role' => $role]);
        $existing = $chk->fetchColumn();
        if ($existing !== false) {
            return (int) $existing;
        }

        $abb = strtoupper(substr($firstName, 0, 2) . ($lastName !== '' ? substr($lastName, 0, 1) : 'U'));
        $ins = $this->pdo->prepare(
            'INSERT INTO prime_users
                (school_id, user_id, primary_account_type, default_account_type, user_abb,
                 first_name, middle_name, last_name, sex, date_of_birth,
                 user_profile_pic_set, user_home_rectangle_image_set,
                 user_home_rectangle_image, user_home_square_image, date_created, date_modified)
             VALUES
                (:sid, :uid, :role, :role, :abb,
                 :fn, "", :ln, :sex, :dob,
                 0, 0, "", "", NOW(6), NOW(6))'
        );
        $ins->execute([
            ':sid' => $schoolId,
            ':uid' => $userId,
            ':role' => $role,
            ':abb' => substr($abb, 0, 3),
            ':fn' => substr($firstName, 0, 100),
            ':ln' => substr($lastName, 0, 100),
            ':sex' => substr($sex, 0, 10),
            ':dob' => $dob,
        ]);
        return (int) $this->pdo->lastInsertId();
    }

    /**
     * @return array{0: string, 1: string}
     */
    private function splitName(string $fullName): array
    {
        $parts = preg_split('/\s+/', trim($fullName)) ?: [];
        if ($parts === []) {
            return ['Student', ''];
        }
        $first = array_shift($parts);
        $last = implode(' ', $parts);
        return [substr($first, 0, 100), substr($last, 0, 100)];
    }

    private function normalizeDate(string $raw): string
    {
        $trimmed = trim($raw);
        if ($trimmed === '') {
            return '2015-01-01';
        }
        foreach (['Y-m-d', 'd-m-Y', 'd/m/Y', 'Y/m/d', 'm/d/Y'] as $fmt) {
            $dt = DateTimeImmutable::createFromFormat($fmt, $trimmed);
            if ($dt instanceof DateTimeImmutable) {
                return $dt->format('Y-m-d');
            }
        }
        return '2015-01-01';
    }

    private function normalizeSex(string $raw): string
    {
        $v = strtolower(trim($raw));
        if (in_array($v, ['m', 'male', 'boy'], true)) {
            return 'Male';
        }
        if (in_array($v, ['f', 'female', 'girl'], true)) {
            return 'Female';
        }
        return 'Other';
    }
}
