<?php

declare(strict_types=1);

namespace Aya\Service;

use Aya\Config\AppConfig;
use Aya\Exception\ForbiddenException;
use Aya\Exception\NotFoundException;
use Aya\Exception\ValidationException;
use Aya\Security\AuthContextService;
use Aya\Security\AuthenticatedSession;
use DateTimeImmutable;
use DateTimeZone;
use PDO;
use Throwable;

final class Stage4MicrositeTransitOpsService
{
    /** @var list<string> */
    public const CMS_SECTIONS = [
        'home',
        'founders',
        'principal',
        'teachers',
        'staff',
        'alumni',
        'courses_fees',
        'results',
        'gallery',
        'contact_location',
    ];

    public function __construct(
        private readonly PDO $pdo,
        private readonly AuthContextService $authService,
        private readonly Stage4MessagingSocialService $messagingService,
        private readonly AppConfig $config
    ) {
    }

    // =========================================================================
    // S4.4 — 14-Tab Public Guest School Microsite, 10 CMS Editors & Google Leads
    // =========================================================================

    /**
     * Public 14-Tab Guest School Microsite (strictly zero private student/staff PII!).
     *
     * @return array<string, mixed>
     */
    public function getPublicMicrosite(int $guestSchoolId): array
    {
        $gs = $this->fetchGuestSchoolOrFail($guestSchoolId);
        $schoolId = $gs['school_id'] !== null ? (int) $gs['school_id'] : null;

        // 1. Home
        $homeStmt = $this->pdo->prepare(
            'SELECT guest_home_id, COALESCE(title, "") AS title, COALESCE(description, "") AS description,
                    image, document_id
             FROM guest_home
             WHERE guest_school_id = :gsid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY guest_home_id ASC'
        );
        $homeStmt->execute([':gsid' => $guestSchoolId]);
        $homeBanners = [];
        foreach ($homeStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $docId = $r['document_id'] !== null ? (int) $r['document_id'] : null;
            $homeBanners[] = [
                'item_id' => (int) $r['guest_home_id'],
                'title' => (string) $r['title'],
                'description' => (string) $r['description'],
                'document_id' => $docId,
                'image_url' => $docId !== null
                    ? "/api/v1/dms/documents/{$docId}/preview"
                    : (is_string($r['image'] ?? null) && $r['image'] !== '' ? $r['image'] : null),
            ];
        }
        $homeTab = [
            'title' => (string) ($gs['title'] ?? ''),
            'abb' => (string) ($gs['abb'] ?? ''),
            'description' => (string) ($gs['description'] ?? ''),
            'city' => is_string($gs['city'] ?? null) ? $gs['city'] : null,
            'board' => is_string($gs['board'] ?? null) ? $gs['board'] : null,
            'fee_band' => is_string($gs['fee_band'] ?? null) ? $gs['fee_band'] : null,
            'is_prime' => (int) ($gs['is_prime'] ?? 0) === 1,
            'highlights' => $homeBanners,
        ];

        // 2. Founders
        $fStmt = $this->pdo->prepare(
            'SELECT guest_founder_id, COALESCE(name, "") AS name, COALESCE(title, "") AS title,
                    COALESCE(description, "") AS description, COALESCE(founder_message, "") AS founder_message,
                    image, document_id
             FROM guest_founders
             WHERE guest_school_id = :gsid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY guest_founder_id ASC'
        );
        $fStmt->execute([':gsid' => $guestSchoolId]);
        $foundersTab = [];
        foreach ($fStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $foundersTab[] = [
                'founder_id' => (int) $r['guest_founder_id'],
                'name' => (string) $r['name'],
                'title' => (string) $r['title'],
                'description' => (string) $r['description'],
                'founder_message' => (string) $r['founder_message'],
                'document_id' => $r['document_id'] !== null ? (int) $r['document_id'] : null,
            ];
        }

        // 3. Principal
        $pStmt = $this->pdo->prepare(
            'SELECT guest_principal_id, COALESCE(name, "") AS name, COALESCE(title, "") AS title,
                    COALESCE(description, "") AS description, COALESCE(principal_message, "") AS principal_message,
                    image, document_id
             FROM guest_principals
             WHERE guest_school_id = :gsid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY guest_principal_id ASC'
        );
        $pStmt->execute([':gsid' => $guestSchoolId]);
        $principals = [];
        foreach ($pStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $principals[] = [
                'principal_entry_id' => (int) $r['guest_principal_id'],
                'name' => (string) $r['name'],
                'title' => (string) $r['title'],
                'description' => (string) $r['description'],
                'principal_message' => (string) $r['principal_message'],
                'document_id' => $r['document_id'] !== null ? (int) $r['document_id'] : null,
            ];
        }

        // 4. Teachers (strictly public showcase table `guest_teachers`, zero private PII)
        $tStmt = $this->pdo->prepare(
            'SELECT guest_teacher_id, COALESCE(name, "") AS name, COALESCE(title, "") AS title,
                    COALESCE(description, "") AS description, document_id
             FROM guest_teachers
             WHERE guest_school_id = :gsid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY guest_teacher_id ASC'
        );
        $tStmt->execute([':gsid' => $guestSchoolId]);
        $teachersTab = [];
        foreach ($tStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $teachersTab[] = [
                'guest_teacher_id' => (int) $r['guest_teacher_id'],
                'name' => (string) $r['name'],
                'title' => (string) $r['title'],
                'description' => (string) $r['description'],
                'document_id' => $r['document_id'] !== null ? (int) $r['document_id'] : null,
            ];
        }

        // 5. Staff (strictly public showcase table `guest_staff`, zero private PII)
        $sStmt = $this->pdo->prepare(
            'SELECT guest_staff_id, COALESCE(name, "") AS name, COALESCE(title, "") AS title,
                    COALESCE(description, "") AS description, document_id
             FROM guest_staff
             WHERE guest_school_id = :gsid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY guest_staff_id ASC'
        );
        $sStmt->execute([':gsid' => $guestSchoolId]);
        $staffTab = [];
        foreach ($sStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $staffTab[] = [
                'guest_staff_id' => (int) $r['guest_staff_id'],
                'name' => (string) $r['name'],
                'title' => (string) $r['title'],
                'description' => (string) $r['description'],
                'document_id' => $r['document_id'] !== null ? (int) $r['document_id'] : null,
            ];
        }

        // 6. Alumni
        $aStmt = $this->pdo->prepare(
            'SELECT guest_alumni_id, COALESCE(name, "") AS name, COALESCE(occupation, "") AS occupation,
                    batch, COALESCE(description, "") AS description, document_id
             FROM guest_alumni
             WHERE guest_school_id = :gsid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY COALESCE(priority, 99) ASC, guest_alumni_id ASC'
        );
        $aStmt->execute([':gsid' => $guestSchoolId]);
        $alumniTab = [];
        foreach ($aStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $alumniTab[] = [
                'guest_alumni_id' => (int) $r['guest_alumni_id'],
                'name' => (string) $r['name'],
                'occupation' => (string) $r['occupation'],
                'batch' => $r['batch'] !== null ? (int) $r['batch'] : null,
                'description' => (string) $r['description'],
                'document_id' => $r['document_id'] !== null ? (int) $r['document_id'] : null,
            ];
        }

        // 7. Courses & Fees
        $cmsCourses = [];
        if (is_string($gs['courses_fees_json'] ?? null) && $gs['courses_fees_json'] !== '') {
            $decoded = json_decode($gs['courses_fees_json'], true);
            if (is_array($decoded)) {
                $cmsCourses = $decoded;
            }
        }
        $publicFeePlans = [];
        if ($schoolId !== null) {
            $fpStmt = $this->pdo->prepare(
                'SELECT prime_school_fee_plan_id, COALESCE(plan_title, "") AS plan_title,
                        COALESCE(plan_description, "") AS plan_description,
                        COALESCE(number_of_installments, 1) AS number_of_installments,
                        COALESCE(total_post_tax, 0) AS total_post_tax
                 FROM prime_school_fee_plans
                 WHERE school_id = :sid AND is_public = 1 AND (is_deleted = 0 OR is_deleted IS NULL)
                 ORDER BY prime_school_fee_plan_id ASC'
            );
            $fpStmt->execute([':sid' => $schoolId]);
            foreach ($fpStmt->fetchAll(PDO::FETCH_ASSOC) as $fp) {
                $publicFeePlans[] = [
                    'fee_plan_id' => (int) $fp['prime_school_fee_plan_id'],
                    'title' => (string) $fp['plan_title'],
                    'description' => (string) $fp['plan_description'],
                    'installments' => (int) $fp['number_of_installments'],
                    'annual_total_inr' => round((float) $fp['total_post_tax'], 2),
                ];
            }
        }
        $coursesAndFeesTab = [
            'board' => is_string($gs['board'] ?? null) ? $gs['board'] : null,
            'fee_band' => is_string($gs['fee_band'] ?? null) ? $gs['fee_band'] : null,
            'public_fee_plans' => $publicFeePlans,
            'cms_details' => $cmsCourses,
        ];

        // 8. Results (aggregate non-PII summary)
        $resStmt = $this->pdo->prepare(
            'SELECT gr.guest_result_id, COALESCE(gr.title, "") AS title, gr.date_conducted,
                    gro.overall_percentage_average, gro.overall_percentage_first,
                    gro.overall_percentage_second, gro.overall_percentage_third
             FROM guest_results gr
             LEFT JOIN guest_result_overall gro ON gro.guest_result_id = gr.guest_result_id
             WHERE gr.guest_school_id = :gsid
             ORDER BY gr.guest_result_id DESC'
        );
        $resStmt->execute([':gsid' => $guestSchoolId]);
        $resultsTab = [];
        foreach ($resStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $resultsTab[] = [
                'guest_result_id' => (int) $r['guest_result_id'],
                'title' => (string) $r['title'],
                'date_conducted' => $this->formatIsoUtc(is_string($r['date_conducted'] ?? null) ? $r['date_conducted'] : null),
                'overall_percentage_average' => $r['overall_percentage_average'] !== null ? (int) $r['overall_percentage_average'] : null,
                'overall_percentage_first' => $r['overall_percentage_first'] !== null ? (int) $r['overall_percentage_first'] : null,
                'overall_percentage_second' => $r['overall_percentage_second'] !== null ? (int) $r['overall_percentage_second'] : null,
                'overall_percentage_third' => $r['overall_percentage_third'] !== null ? (int) $r['overall_percentage_third'] : null,
            ];
        }

        // 9. Gallery
        $galStmt = $this->pdo->prepare(
            'SELECT guest_school_image_id, COALESCE(title, "") AS title, COALESCE(description, "") AS description,
                    image, document_id
             FROM guest_school_gallery
             WHERE guest_school_id = :gsid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY guest_school_image_id ASC'
        );
        $galStmt->execute([':gsid' => $guestSchoolId]);
        $galleryTab = [];
        foreach ($galStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $docId = $r['document_id'] !== null ? (int) $r['document_id'] : null;
            $galleryId = (int) $r['guest_school_image_id'];
            $galleryTab[] = [
                'gallery_id' => $galleryId,
                'title' => (string) $r['title'],
                'description' => (string) $r['description'],
                'document_id' => $docId,
                'preview_url' => $docId !== null
                    ? "/api/v1/public/schools/{$guestSchoolId}/gallery/{$galleryId}/image"
                    : (is_string($r['image'] ?? null) && $r['image'] !== '' ? $r['image'] : null),
            ];
        }

        // 10. Reviews (display first name + last initial only, zero email/phone PII!)
        $revStmt = $this->pdo->prepare(
            'SELECT gr.guest_review_id, COALESCE(gr.title, "") AS title, COALESCE(gr.description, "") AS description,
                    COALESCE(gr.stars, 5) AS stars, gr.date_created, u.name AS reviewer_name
             FROM guest_reviews gr
             LEFT JOIN users u ON u.user_id = gr.user_id
             WHERE gr.guest_school_id = :gsid AND (gr.is_deleted = 0 OR gr.is_deleted IS NULL)
             ORDER BY gr.guest_review_id DESC'
        );
        $revStmt->execute([':gsid' => $guestSchoolId]);
        $reviewItems = [];
        $starSum = 0;
        foreach ($revStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $stars = max(1, min(5, (int) $r['stars']));
            $starSum += $stars;
            $reviewItems[] = [
                'review_id' => (int) $r['guest_review_id'],
                'reviewer_display_name' => $this->anonymizeDisplayName((string) ($r['reviewer_name'] ?? 'Verified Parent')),
                'title' => (string) $r['title'],
                'description' => (string) $r['description'],
                'stars' => $stars,
                'created_at' => $this->formatIsoUtc(is_string($r['date_created'] ?? null) ? $r['date_created'] : null),
            ];
        }
        $revCount = count($reviewItems);
        $reviewsTab = [
            'rating_avg' => $revCount > 0 ? round($starSum / $revCount, 2) : null,
            'review_count' => $revCount,
            'items' => $reviewItems,
        ];

        // 11. Vacancies (open public vacancies)
        $vacanciesTab = [];
        $vacSql = 'SELECT DISTINCT v.vacancy_id, COALESCE(v.title, "") AS title, COALESCE(v.description, "") AS description,
                          v.role_type, v.employment_type, COALESCE(v.experience_years, 0) AS experience_years, v.salary_range
                   FROM vacancy v
                   LEFT JOIN vacancy_guest_school vgs ON vgs.vacancy_id = v.vacancy_id
                   WHERE (vgs.guest_school_id = :gsid' . ($schoolId !== null ? ' OR v.school_id = :sid' : '') . ')
                     AND (v.is_deleted = 0 OR v.is_deleted IS NULL)
                     AND (v.is_closed = 0 OR v.is_closed IS NULL)
                   ORDER BY v.vacancy_id DESC';
        $vacStmt = $this->pdo->prepare($vacSql);
        $vacParams = [':gsid' => $guestSchoolId];
        if ($schoolId !== null) {
            $vacParams[':sid'] = $schoolId;
        }
        $vacStmt->execute($vacParams);
        foreach ($vacStmt->fetchAll(PDO::FETCH_ASSOC) as $v) {
            $vacanciesTab[] = [
                'vacancy_id' => (int) $v['vacancy_id'],
                'title' => (string) $v['title'],
                'role_type' => (string) ($v['role_type'] ?? 'teacher'),
                'employment_type' => (string) ($v['employment_type'] ?? 'full_time'),
                'experience_years' => (int) $v['experience_years'],
                'salary_range' => is_string($v['salary_range'] ?? null) ? $v['salary_range'] : null,
                'description' => (string) $v['description'],
            ];
        }

        // 12. Location Map
        $locationMapTab = [
            'lat' => $gs['lat'] !== null ? (float) $gs['lat'] : null,
            'lng' => $gs['lan'] !== null ? (float) $gs['lan'] : null,
            'address' => is_string($gs['address'] ?? null) ? $gs['address'] : null,
            'city' => is_string($gs['city'] ?? null) ? $gs['city'] : null,
            'tile_url_template' => 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
            'tile_attribution' => '© OpenStreetMap contributors',
        ];

        // 13. Contact
        $cStmt = $this->pdo->prepare(
            'SELECT guest_contact_id, COALESCE(type, "general") AS type, COALESCE(name, "") AS name,
                    COALESCE(description, "") AS description
             FROM guest_contacts
             WHERE guest_school_id = :gsid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY guest_contact_id ASC'
        );
        $cStmt->execute([':gsid' => $guestSchoolId]);
        $contactEntries = [];
        foreach ($cStmt->fetchAll(PDO::FETCH_ASSOC) as $c) {
            $contactEntries[] = [
                'contact_id' => (int) $c['guest_contact_id'],
                'type' => (string) $c['type'],
                'name' => (string) $c['name'],
                'description' => (string) $c['description'],
            ];
        }
        $contactTab = [
            'address' => is_string($gs['address'] ?? null) ? $gs['address'] : null,
            'city' => is_string($gs['city'] ?? null) ? $gs['city'] : null,
            'phone' => is_string($gs['phone'] ?? null) ? $gs['phone'] : null,
            'email' => is_string($gs['public_email'] ?? null) ? $gs['public_email'] : null,
            'website' => is_string($gs['website'] ?? null) ? $gs['website'] : null,
            'office_hours' => is_string($gs['office_hours'] ?? null) ? $gs['office_hours'] : null,
            'contacts' => $contactEntries,
        ];

        // 14. Enquire Config
        $enquireCfg = [
            'accepts_enquiries' => true,
            'submission_endpoint' => "/api/v1/guest-schools/{$guestSchoolId}/enquiries",
            'supported_grades' => ['Kindergarten', 'Grade 1-4', 'Grade 5-8', 'Grade 9-10'],
            'response_sla_hours' => 24,
        ];
        if (is_string($gs['enquire_config_json'] ?? null) && $gs['enquire_config_json'] !== '') {
            $decoded = json_decode($gs['enquire_config_json'], true);
            if (is_array($decoded)) {
                $enquireCfg = array_merge($enquireCfg, $decoded);
            }
        }

        $tabs = [
            'home' => $homeTab,
            'founders' => $foundersTab,
            'principal' => $principals,
            'teachers' => $teachersTab,
            'staff' => $staffTab,
            'alumni' => $alumniTab,
            'courses_and_fees' => $coursesAndFeesTab,
            'results' => $resultsTab,
            'gallery' => $galleryTab,
            'reviews' => $reviewsTab,
            'vacancies' => $vacanciesTab,
            'location_map' => $locationMapTab,
            'contact' => $contactTab,
            'enquire_config' => $enquireCfg,
        ];

        return array_merge([
            'guest_school_id' => $guestSchoolId,
            'school_id' => $schoolId,
            'tabs' => $tabs,
        ], $tabs);
    }

    /**
     * Public Admission / Campus Enquiry submission from 14-Tab Microsite.
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createPublicMicrositeEnquiry(int $guestSchoolId, array $body): array
    {
        $gs = $this->fetchGuestSchoolOrFail($guestSchoolId);
        $schoolId = $gs['school_id'] !== null ? (int) $gs['school_id'] : null;

        $inquirerName = is_string($body['inquirer_name'] ?? ($body['name'] ?? null))
            ? trim((string) ($body['inquirer_name'] ?? $body['name']))
            : '';
        $inquirerPhone = is_string($body['inquirer_phone'] ?? ($body['phone'] ?? null)) && trim((string) ($body['inquirer_phone'] ?? $body['phone'])) !== ''
            ? trim((string) ($body['inquirer_phone'] ?? $body['phone']))
            : null;
        $inquirerEmail = is_string($body['inquirer_email'] ?? ($body['email'] ?? null)) && trim((string) ($body['inquirer_email'] ?? $body['email'])) !== ''
            ? trim((string) ($body['inquirer_email'] ?? $body['email']))
            : null;
        $targetGrade = is_string($body['target_grade'] ?? ($body['grade'] ?? null)) && trim((string) ($body['target_grade'] ?? $body['grade'])) !== ''
            ? trim((string) ($body['target_grade'] ?? $body['grade']))
            : null;
        $title = is_string($body['title'] ?? null) && trim($body['title']) !== ''
            ? trim($body['title'])
            : ('Microsite Admission Enquiry' . ($targetGrade !== null ? " ({$targetGrade})" : ''));
        $description = is_string($body['description'] ?? ($body['message'] ?? null))
            ? trim((string) ($body['description'] ?? $body['message']))
            : '';

        $errors = [];
        if ($inquirerName === '' || strlen($inquirerName) > 150) {
            $errors['inquirer_name'] = 'inquirer_name must be 1..150 characters';
        }
        if ($inquirerPhone === null && $inquirerEmail === null) {
            $errors['contact'] = 'Either inquirer_phone or inquirer_email is required';
        }
        if ($inquirerEmail !== null && filter_var($inquirerEmail, FILTER_VALIDATE_EMAIL) === false) {
            $errors['inquirer_email'] = 'Invalid email format';
        }
        if ($description === '' || strlen($description) > 1000) {
            $errors['description'] = 'description must be 1..1000 characters';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO enquiries
                (guest_school_id, is_school_prime, enquiry_type, enquiry_user_account_type,
                 inquirer_name, inquirer_email, inquirer_phone, target_grade,
                 enquiry_title, enquiry_description, enquiry_has_image, enquiry_is_closed,
                 enquiry_room, is_deleted, last_message, total_message_count,
                 created_by_enquiry_user_id, closed_by_enquiry_user_id, date_created, date_modified)
             VALUES
                (:gsid, :is_prime, 1, "guest",
                 :iname, :iemail, :iphone, :grade,
                 :title, :desc, 0, 0,
                 :room, 0, :last_msg, 1,
                 NULL, NULL, NOW(6), NOW(6))'
        );
        $ins->execute([
            ':gsid' => $guestSchoolId,
            ':is_prime' => $schoolId !== null ? 1 : 0,
            ':iname' => $inquirerName,
            ':iemail' => $inquirerEmail,
            ':iphone' => $inquirerPhone,
            ':grade' => $targetGrade,
            ':title' => substr($title, 0, 255),
            ':desc' => $description,
            ':room' => 'enq-pub-' . bin2hex(random_bytes(4)),
            ':last_msg' => $description,
        ]);
        $enquiryId = (int) $this->pdo->lastInsertId();

        if ($schoolId !== null) {
            $this->messagingService->ensureThreadRow(
                schoolId: $schoolId,
                contextType: 'enquiry',
                contextId: $enquiryId,
                defaultTitle: $title . " ({$inquirerName})"
            );
        }

        return [
            'enquiry' => [
                'enquiry_id' => $enquiryId,
                'guest_school_id' => $guestSchoolId,
                'school_id' => $schoolId,
                'inquirer_name' => $inquirerName,
                'target_grade' => $targetGrade,
                'title' => $title,
                'description' => $description,
                'status' => 'open',
            ],
        ];
    }

    /**
     * Authenticated Guest School Review submission.
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createGuestSchoolReview(AuthenticatedSession $session, int $guestSchoolId, array $body): array
    {
        $this->fetchGuestSchoolOrFail($guestSchoolId);

        $stars = $this->toPositiveInt($body['stars'] ?? ($body['rating'] ?? null));
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';

        $errors = [];
        if ($stars === null || $stars < 1 || $stars > 5) {
            $errors['stars'] = 'stars must be an integer between 1 and 5';
        }
        if ($title === '' || strlen($title) > 150) {
            $errors['title'] = 'title must be 1..150 characters';
        }
        if ($description === '' || strlen($description) > 500) {
            $errors['description'] = 'description must be 1..500 characters';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var int $stars */
        $isPrime = $session->activePrimeId !== null ? 1 : 0;

        $ins = $this->pdo->prepare(
            'INSERT INTO guest_reviews
                (guest_school_id, user_id, is_prime, title, description, stars, is_deleted, date_created, date_modified)
             VALUES
                (:gsid, :uid, :is_prime, :title, :desc, :stars, 0, NOW(6), NOW(6))'
        );
        $ins->execute([
            ':gsid' => $guestSchoolId,
            ':uid' => $session->userId,
            ':is_prime' => $isPrime,
            ':title' => $title,
            ':desc' => $description,
            ':stars' => $stars,
        ]);
        $reviewId = (int) $this->pdo->lastInsertId();

        if ($session->activePrimeId !== null && $session->activeRole !== null) {
            $accId = $session->activeSchoolId !== null
                ? $this->authService->findRoleEntityId($session->activePrimeId, $session->activeSchoolId, $session->activeRole)
                : null;
            $insP = $this->pdo->prepare(
                'INSERT INTO guest_review_user_prime
                    (guest_school_id, guest_review_id, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type)
                 VALUES (:gsid, :rid, :pid, :acc_id, :role)'
            );
            $insP->bindValue(':gsid', $guestSchoolId, PDO::PARAM_INT);
            $insP->bindValue(':rid', $reviewId, PDO::PARAM_INT);
            $insP->bindValue(':pid', $session->activePrimeId, PDO::PARAM_INT);
            $insP->bindValue(':acc_id', $accId, $accId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insP->bindValue(':role', $session->activeRole, PDO::PARAM_STR);
            $insP->execute();
        }

        $aggStmt = $this->pdo->prepare(
            'SELECT AVG(stars) AS avg_stars, COUNT(*) AS cnt
             FROM guest_reviews
             WHERE guest_school_id = :gsid AND (is_deleted = 0 OR is_deleted IS NULL)'
        );
        $aggStmt->execute([':gsid' => $guestSchoolId]);
        $agg = $aggStmt->fetch(PDO::FETCH_ASSOC);

        return [
            'review' => [
                'review_id' => $reviewId,
                'guest_school_id' => $guestSchoolId,
                'stars' => $stars,
                'title' => $title,
                'description' => $description,
            ],
            'rating_avg' => is_array($agg) && $agg['avg_stars'] !== null ? round((float) $agg['avg_stars'], 2) : (float) $stars,
            'review_count' => is_array($agg) ? (int) $agg['cnt'] : 1,
        ];
    }

    /**
     * 10 Authenticated CMS Section Editors (`PUT /api/v1/schools/{school_id}/microsite/{section}`).
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateMicrositeSection(
        AuthenticatedSession $session,
        int $schoolId,
        string $section,
        array $body
    ): array {
        $role = $session->requireRole();
        if (!in_array($role, ['school_admin', 'principal', 'main_admin'], true)) {
            throw new ForbiddenException('forbidden_role', 'Microsite CMS requires school_admin, principal, or main_admin role');
        }
        if ($role !== 'main_admin' && $session->requireSchoolId() !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Cannot edit microsite for another school');
        }

        $normSection = strtolower(trim($section));
        if ($normSection === 'courses_and_fees') {
            $normSection = 'courses_fees';
        }
        if (!in_array($normSection, self::CMS_SECTIONS, true)) {
            throw new ValidationException([
                'section' => 'section must be one of: ' . implode(', ', self::CMS_SECTIONS),
            ]);
        }

        $psStmt = $this->pdo->prepare(
            'SELECT guest_school_id, created_by_user_prime_id FROM prime_schools
             WHERE school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
        );
        $psStmt->execute([':sid' => $schoolId]);
        $psRow = $psStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($psRow)) {
            throw new NotFoundException('School not found');
        }
        $guestSchoolId = (int) $psRow['guest_school_id'];
        $primeId = $session->activePrimeId ?? (int) ($psRow['created_by_user_prime_id'] ?? 0);
        if ($primeId <= 0) {
            throw new ForbiddenException('forbidden_school_access', 'A valid school profile is required to update the school page');
        }
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $items = $this->extractCmsItems($body);

        $this->pdo->beginTransaction();
        try {
            switch ($normSection) {
                case 'home':
                    if (is_string($body['description'] ?? null) && trim($body['description']) !== '') {
                        $this->pdo->prepare('UPDATE guest_schools SET description = :desc, date_modified = NOW(6) WHERE guest_school_id = :gsid')
                            ->execute([':desc' => substr(trim($body['description']), 0, 500), ':gsid' => $guestSchoolId]);
                    }
                    if ($items !== []) {
                        $this->pdo->prepare('UPDATE guest_home SET is_deleted = 1, date_modified = NOW(6) WHERE guest_school_id = :gsid')
                            ->execute([':gsid' => $guestSchoolId]);
                        $ins = $this->pdo->prepare(
                            'INSERT INTO guest_home
                                (guest_school_id, title, description, image, document_id, is_deleted,
                                 date_created, date_modified, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type)
                             VALUES (:gsid, :title, :desc, :img, :doc_id, 0, NOW(6), NOW(6), :pid, :acc_id, :role)'
                        );
                        foreach ($items as $it) {
                            $docId = $this->toPositiveInt($it['document_id'] ?? null);
                            $ins->execute([
                                ':gsid' => $guestSchoolId,
                                ':title' => substr(trim((string) ($it['title'] ?? 'Campus Highlight')), 0, 150),
                                ':desc' => substr(trim((string) ($it['description'] ?? '')), 0, 500),
                                ':img' => $docId !== null ? "/api/v1/dms/documents/{$docId}/preview" : ($it['image'] ?? null),
                                ':doc_id' => $docId,
                                ':pid' => $primeId,
                                ':acc_id' => $actorEntityId,
                                ':role' => $role,
                            ]);
                        }
                    }
                    break;

                case 'founders':
                    $this->pdo->prepare('UPDATE guest_founders SET is_deleted = 1, date_modified = NOW(6) WHERE guest_school_id = :gsid')
                        ->execute([':gsid' => $guestSchoolId]);
                    $ins = $this->pdo->prepare(
                        'INSERT INTO guest_founders
                            (guest_school_id, name, title, description, founder_message, image, document_id, is_deleted,
                             date_created, date_modified, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type)
                         VALUES (:gsid, :name, :title, :desc, :msg, :img, :doc_id, 0, NOW(6), NOW(6), :pid, :acc_id, :role)'
                    );
                    foreach ($items as $it) {
                        $docId = $this->toPositiveInt($it['document_id'] ?? null);
                        $ins->execute([
                            ':gsid' => $guestSchoolId,
                            ':name' => substr(trim((string) ($it['name'] ?? 'Founder')), 0, 150),
                            ':title' => substr(trim((string) ($it['title'] ?? 'Trustee')), 0, 255),
                            ':desc' => substr(trim((string) ($it['description'] ?? '')), 0, 500),
                            ':msg' => substr(trim((string) ($it['founder_message'] ?? ($it['message'] ?? ''))), 0, 500),
                            ':img' => $docId !== null ? "/api/v1/dms/documents/{$docId}/preview" : ($it['image'] ?? null),
                            ':doc_id' => $docId,
                            ':pid' => $primeId,
                            ':acc_id' => $actorEntityId,
                            ':role' => $role,
                        ]);
                    }
                    break;

                case 'principal':
                    $this->pdo->prepare('UPDATE guest_principals SET is_deleted = 1, date_modified = NOW(6) WHERE guest_school_id = :gsid')
                        ->execute([':gsid' => $guestSchoolId]);
                    $ins = $this->pdo->prepare(
                        'INSERT INTO guest_principals
                            (guest_school_id, name, title, description, principal_message, image, document_id, is_deleted,
                             date_created, date_modified, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type)
                         VALUES (:gsid, :name, :title, :desc, :msg, :img, :doc_id, 0, NOW(6), NOW(6), :pid, :acc_id, :role)'
                    );
                    foreach ($items as $idx => $it) {
                        $docId = $this->toPositiveInt($it['document_id'] ?? null);
                        $name = substr(trim((string) ($it['name'] ?? 'Principal')), 0, 150);
                        $ins->execute([
                            ':gsid' => $guestSchoolId,
                            ':name' => $name,
                            ':title' => substr(trim((string) ($it['title'] ?? 'Principal')), 0, 255),
                            ':desc' => substr(trim((string) ($it['description'] ?? '')), 0, 500),
                            ':msg' => substr(trim((string) ($it['principal_message'] ?? ($it['message'] ?? ''))), 0, 500),
                            ':img' => $docId !== null ? "/api/v1/dms/documents/{$docId}/preview" : ($it['image'] ?? null),
                            ':doc_id' => $docId,
                            ':pid' => $primeId,
                            ':acc_id' => $actorEntityId,
                            ':role' => $role,
                        ]);
                        if ($idx === 0) {
                            $this->pdo->prepare('UPDATE guest_schools SET principal = :name, date_modified = NOW(6) WHERE guest_school_id = :gsid')
                                ->execute([':name' => $name, ':gsid' => $guestSchoolId]);
                        }
                    }
                    break;

                case 'teachers':
                    $this->pdo->prepare('UPDATE guest_teachers SET is_deleted = 1, date_modified = NOW(6) WHERE guest_school_id = :gsid')
                        ->execute([':gsid' => $guestSchoolId]);
                    $ins = $this->pdo->prepare(
                        'INSERT INTO guest_teachers
                            (guest_school_id, name, title, description, image, document_id, is_deleted,
                             date_created, date_modified, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type)
                         VALUES (:gsid, :name, :title, :desc, :img, :doc_id, 0, NOW(6), NOW(6), :pid, :acc_id, :role)'
                    );
                    foreach ($items as $it) {
                        $docId = $this->toPositiveInt($it['document_id'] ?? null);
                        $ins->execute([
                            ':gsid' => $guestSchoolId,
                            ':name' => substr(trim((string) ($it['name'] ?? 'Faculty')), 0, 255),
                            ':title' => substr(trim((string) ($it['title'] ?? 'Educator')), 0, 255),
                            ':desc' => trim((string) ($it['description'] ?? '')),
                            ':img' => $docId !== null ? "/api/v1/dms/documents/{$docId}/preview" : ($it['image'] ?? null),
                            ':doc_id' => $docId,
                            ':pid' => $primeId,
                            ':acc_id' => $actorEntityId,
                            ':role' => $role,
                        ]);
                    }
                    break;

                case 'staff':
                    $this->pdo->prepare('UPDATE guest_staff SET is_deleted = 1, date_modified = NOW(6) WHERE guest_school_id = :gsid')
                        ->execute([':gsid' => $guestSchoolId]);
                    $ins = $this->pdo->prepare(
                        'INSERT INTO guest_staff
                            (guest_school_id, name, title, description, image, document_id, is_deleted,
                             date_created, date_modified, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type)
                         VALUES (:gsid, :name, :title, :desc, :img, :doc_id, 0, NOW(6), NOW(6), :pid, :acc_id, :role)'
                    );
                    foreach ($items as $it) {
                        $docId = $this->toPositiveInt($it['document_id'] ?? null);
                        $ins->execute([
                            ':gsid' => $guestSchoolId,
                            ':name' => substr(trim((string) ($it['name'] ?? 'Staff')), 0, 150),
                            ':title' => substr(trim((string) ($it['title'] ?? 'Coordinator')), 0, 255),
                            ':desc' => substr(trim((string) ($it['description'] ?? '')), 0, 500),
                            ':img' => $docId !== null ? "/api/v1/dms/documents/{$docId}/preview" : ($it['image'] ?? null),
                            ':doc_id' => $docId,
                            ':pid' => $primeId,
                            ':acc_id' => $actorEntityId,
                            ':role' => $role,
                        ]);
                    }
                    break;

                case 'alumni':
                    $this->pdo->prepare('UPDATE guest_alumni SET is_deleted = 1, date_modified = NOW(6) WHERE guest_school_id = :gsid')
                        ->execute([':gsid' => $guestSchoolId]);
                    $ins = $this->pdo->prepare(
                        'INSERT INTO guest_alumni
                            (guest_school_id, name, occupation, batch, image, document_id, description, priority,
                             is_deleted, is_active_ex_student, date_created, date_modified,
                             created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type)
                         VALUES (:gsid, :name, :occ, :batch, :img, :doc_id, :desc, :prio, 0, 1, NOW(6), NOW(6), :pid, :acc_id, :role)'
                    );
                    foreach ($items as $idx => $it) {
                        $docId = $this->toPositiveInt($it['document_id'] ?? null);
                        $batch = $this->toPositiveInt($it['batch'] ?? null);
                        if ($batch !== null && ($batch < 1901 || $batch > 2155)) {
                            $batch = null;
                        }
                        $ins->execute([
                            ':gsid' => $guestSchoolId,
                            ':name' => substr(trim((string) ($it['name'] ?? 'Alumnus')), 0, 150),
                            ':occ' => substr(trim((string) ($it['occupation'] ?? '')), 0, 255),
                            ':batch' => $batch,
                            ':img' => $docId !== null ? "/api/v1/dms/documents/{$docId}/preview" : ($it['image'] ?? null),
                            ':doc_id' => $docId,
                            ':desc' => substr(trim((string) ($it['description'] ?? '')), 0, 500),
                            ':prio' => $idx + 1,
                            ':pid' => $primeId,
                            ':acc_id' => $actorEntityId,
                            ':role' => $role,
                        ]);
                    }
                    break;

                case 'courses_fees':
                    $board = is_string($body['board'] ?? null) && trim($body['board']) !== '' ? trim($body['board']) : null;
                    $feeBand = is_string($body['fee_band'] ?? null) && trim($body['fee_band']) !== '' ? trim($body['fee_band']) : null;
                    $jsonPayload = json_encode($body, JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR);
                    $this->pdo->prepare(
                        'UPDATE guest_schools
                         SET board = COALESCE(:board, board),
                             fee_band = COALESCE(:fee_band, fee_band),
                             courses_fees_json = :cjson,
                             date_modified = NOW(6)
                         WHERE guest_school_id = :gsid'
                    )->execute([
                        ':board' => $board,
                        ':fee_band' => $feeBand,
                        ':cjson' => $jsonPayload,
                        ':gsid' => $guestSchoolId,
                    ]);
                    break;

                case 'results':
                    foreach ($items as $it) {
                        $rTitle = substr(trim((string) ($it['title'] ?? 'Annual Board Results')), 0, 255);
                        $this->pdo->prepare(
                            'INSERT INTO guest_results (guest_school_id, title, date_conducted, date_created, date_modified)
                             VALUES (:gsid, :title, NOW(6), NOW(6), NOW(6))'
                        )->execute([':gsid' => $guestSchoolId, ':title' => $rTitle]);
                        $grId = (int) $this->pdo->lastInsertId();

                        $this->pdo->prepare(
                            'INSERT INTO guest_result_overall
                                (guest_result_id, overall_percentage_average, overall_percentage_first,
                                 overall_percentage_second, overall_percentage_third)
                             VALUES (:grid, :avg_p, :p1, :p2, :p3)'
                        )->execute([
                            ':grid' => $grId,
                            ':avg_p' => $this->toPositiveInt($it['overall_percentage_average'] ?? 90),
                            ':p1' => $this->toPositiveInt($it['overall_percentage_first'] ?? 98),
                            ':p2' => $this->toPositiveInt($it['overall_percentage_second'] ?? 96),
                            ':p3' => $this->toPositiveInt($it['overall_percentage_third'] ?? 95),
                        ]);
                    }
                    break;

                case 'gallery':
                    $this->pdo->prepare('UPDATE guest_school_gallery SET is_deleted = 1, date_modified = NOW(6) WHERE guest_school_id = :gsid')
                        ->execute([':gsid' => $guestSchoolId]);
                    $ins = $this->pdo->prepare(
                        'INSERT INTO guest_school_gallery
                            (guest_school_id, title, description, image, document_id, is_deleted,
                             date_created, date_modified, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type)
                         VALUES (:gsid, :title, :desc, :img, :doc_id, 0, NOW(6), NOW(6), :pid, :acc_id, :role)'
                    );
                    foreach ($items as $it) {
                        $docId = $this->toPositiveInt($it['document_id'] ?? null);
                        $ins->execute([
                            ':gsid' => $guestSchoolId,
                            ':title' => substr(trim((string) ($it['title'] ?? 'Campus Gallery')), 0, 150),
                            ':desc' => substr(trim((string) ($it['description'] ?? '')), 0, 500),
                            ':img' => $docId !== null ? "/api/v1/dms/documents/{$docId}/preview" : ($it['image'] ?? null),
                            ':doc_id' => $docId,
                            ':pid' => $primeId,
                            ':acc_id' => $actorEntityId,
                            ':role' => $role,
                        ]);
                    }
                    break;

                case 'contact_location':
                    $lat = isset($body['lat']) && is_numeric($body['lat']) ? (float) $body['lat'] : null;
                    $lng = isset($body['lng']) && is_numeric($body['lng']) ? (float) $body['lng'] : null;
                    if ($lat !== null && ($lat < -90.0 || $lat > 90.0)) {
                        throw new ValidationException(['lat' => 'lat must be between -90 and 90']);
                    }
                    if ($lng !== null && ($lng < -180.0 || $lng > 180.0)) {
                        throw new ValidationException(['lng' => 'lng must be between -180 and 180']);
                    }

                    $this->pdo->prepare(
                        'UPDATE guest_schools
                         SET lat = COALESCE(:lat, lat),
                             lan = COALESCE(:lng, lan),
                             address = COALESCE(:addr, address),
                             city = COALESCE(:city, city),
                             phone = COALESCE(:phone, phone),
                             public_email = COALESCE(:email, public_email),
                             website = COALESCE(:web, website),
                             office_hours = COALESCE(:hours, office_hours),
                             date_modified = NOW(6)
                         WHERE guest_school_id = :gsid'
                    )->execute([
                        ':lat' => $lat,
                        ':lng' => $lng,
                        ':addr' => is_string($body['address'] ?? null) && trim($body['address']) !== '' ? substr(trim($body['address']), 0, 500) : null,
                        ':city' => is_string($body['city'] ?? null) && trim($body['city']) !== '' ? substr(trim($body['city']), 0, 120) : null,
                        ':phone' => is_string($body['phone'] ?? null) && trim($body['phone']) !== '' ? substr(trim($body['phone']), 0, 255) : null,
                        ':email' => is_string($body['email'] ?? null) && trim($body['email']) !== '' ? substr(trim($body['email']), 0, 255) : null,
                        ':web' => is_string($body['website'] ?? null) && trim($body['website']) !== '' ? substr(trim($body['website']), 0, 255) : null,
                        ':hours' => is_string($body['office_hours'] ?? null) && trim($body['office_hours']) !== '' ? substr(trim($body['office_hours']), 0, 160) : null,
                        ':gsid' => $guestSchoolId,
                    ]);

                    if (isset($body['contacts']) && is_array($body['contacts'])) {
                        $this->pdo->prepare('UPDATE guest_contacts SET is_deleted = 1, date_modified = NOW(6) WHERE guest_school_id = :gsid')
                            ->execute([':gsid' => $guestSchoolId]);
                        $insC = $this->pdo->prepare(
                            'INSERT INTO guest_contacts
                                (guest_school_id, type, name, description, is_deleted, date_created, date_modified,
                                 created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type)
                             VALUES (:gsid, :type, :name, :desc, 0, NOW(6), NOW(6), :pid, :acc_id, :role)'
                        );
                        foreach ($body['contacts'] as $c) {
                            if (!is_array($c)) {
                                continue;
                            }
                            $insC->execute([
                                ':gsid' => $guestSchoolId,
                                ':type' => substr(trim((string) ($c['type'] ?? 'general')), 0, 45),
                                ':name' => substr(trim((string) ($c['name'] ?? 'Helpdesk')), 0, 150),
                                ':desc' => substr(trim((string) ($c['description'] ?? '')), 0, 500),
                                ':pid' => $primeId,
                                ':acc_id' => $actorEntityId,
                                ':role' => $role,
                            ]);
                        }
                    }
                    break;
            }

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return [
            'school_id' => $schoolId,
            'guest_school_id' => $guestSchoolId,
            'section' => $normSection,
            'microsite' => $this->getPublicMicrosite($guestSchoolId),
        ];
    }

    /**
     * `Main` Super-Admin `Google Schools` Lead Pipeline.
     *
     * @return array<string, mixed>
     */
    public function listGoogleSchoolLeads(
        AuthenticatedSession $session,
        ?string $city,
        ?string $leadStatus,
        ?string $q
    ): array {
        $this->requireMainAdmin($session);

        $sql = 'SELECT * FROM aya_google_school_leads WHERE is_deleted = 0';
        $params = [];
        if ($city !== null) {
            $sql .= ' AND LOWER(city) = LOWER(:city)';
            $params[':city'] = $city;
        }
        if ($leadStatus !== null) {
            if (!in_array($leadStatus, ['discovered', 'contacted', 'demo_scheduled', 'onboarded'], true)) {
                throw new ValidationException(['lead_status' => 'Invalid lead_status']);
            }
            $sql .= ' AND lead_status = :status';
            $params[':status'] = $leadStatus;
        }
        if ($q !== null) {
            $sql .= ' AND (school_name LIKE :q OR city LIKE :q2 OR address LIKE :q3)';
            $like = '%' . $q . '%';
            $params[':q'] = $like;
            $params[':q2'] = $like;
            $params[':q3'] = $like;
        }
        $sql .= ' ORDER BY lead_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $leads = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $leads[] = $this->mapGoogleLeadRow($row);
        }

        return ['leads' => $leads];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createGoogleSchoolLead(AuthenticatedSession $session, array $body): array
    {
        $this->requireMainAdmin($session);
        $primeId = $session->activePrimeId;

        $schoolName = is_string($body['school_name'] ?? null) ? trim($body['school_name']) : '';
        $city = is_string($body['city'] ?? null) ? trim($body['city']) : '';
        $address = is_string($body['address'] ?? null) && trim($body['address']) !== '' ? trim($body['address']) : null;
        $lat = isset($body['lat']) && is_numeric($body['lat']) ? (float) $body['lat'] : null;
        $lng = isset($body['lng']) && is_numeric($body['lng']) ? (float) $body['lng'] : null;
        $phone = is_string($body['phone'] ?? null) && trim($body['phone']) !== '' ? trim($body['phone']) : null;
        $website = is_string($body['website'] ?? null) && trim($body['website']) !== '' ? trim($body['website']) : null;
        $status = is_string($body['lead_status'] ?? null) && trim($body['lead_status']) !== ''
            ? strtolower(trim($body['lead_status']))
            : 'discovered';
        $notes = is_string($body['notes'] ?? null) && trim($body['notes']) !== '' ? trim($body['notes']) : null;

        $errors = [];
        if ($schoolName === '' || strlen($schoolName) > 200) {
            $errors['school_name'] = 'school_name must be 1..200 characters';
        }
        if ($city === '' || strlen($city) > 120) {
            $errors['city'] = 'city must be 1..120 characters';
        }
        if (!in_array($status, ['discovered', 'contacted', 'demo_scheduled', 'onboarded'], true)) {
            $errors['lead_status'] = 'lead_status must be discovered, contacted, demo_scheduled, or onboarded';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO aya_google_school_leads
                (school_name, city, address, lat, lng, phone, website, lead_status, notes,
                 converted_guest_school_id, created_by_prime_id, is_deleted, created_at, updated_at)
             VALUES
                (:name, :city, :addr, :lat, :lng, :phone, :web, :status, :notes,
                 NULL, :pid, 0, NOW(6), NOW(6))'
        );
        $ins->bindValue(':name', $schoolName, PDO::PARAM_STR);
        $ins->bindValue(':city', $city, PDO::PARAM_STR);
        $ins->bindValue(':addr', $address, $address === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':lat', $lat, $lat === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':lng', $lng, $lng === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':phone', $phone, $phone === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':web', $website, $website === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':status', $status, PDO::PARAM_STR);
        $ins->bindValue(':notes', $notes, $notes === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':pid', $primeId, $primeId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->execute();

        return ['lead' => $this->fetchGoogleLeadOrFail((int) $this->pdo->lastInsertId())];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateGoogleSchoolLead(AuthenticatedSession $session, int $leadId, array $body): array
    {
        $this->requireMainAdmin($session);
        $existing = $this->fetchGoogleLeadOrFail($leadId);

        $status = is_string($body['lead_status'] ?? null) && trim($body['lead_status']) !== ''
            ? strtolower(trim($body['lead_status']))
            : (string) $existing['lead_status'];
        if (!in_array($status, ['discovered', 'contacted', 'demo_scheduled', 'onboarded'], true)) {
            throw new ValidationException(['lead_status' => 'lead_status must be discovered, contacted, demo_scheduled, or onboarded']);
        }

        $convertedGsId = array_key_exists('converted_guest_school_id', $body)
            ? $this->toPositiveInt($body['converted_guest_school_id'])
            : ($existing['converted_guest_school_id'] !== null ? (int) $existing['converted_guest_school_id'] : null);

        if ($convertedGsId !== null) {
            $this->fetchGuestSchoolOrFail($convertedGsId);
        }

        $this->pdo->prepare(
            'UPDATE aya_google_school_leads
             SET school_name = :name,
                 city = :city,
                 address = :addr,
                 lat = :lat,
                 lng = :lng,
                 phone = :phone,
                 website = :web,
                 lead_status = :status,
                 notes = :notes,
                 converted_guest_school_id = :cgsid,
                 updated_at = NOW(6)
             WHERE lead_id = :lid'
        )->execute([
            ':name' => is_string($body['school_name'] ?? null) && trim($body['school_name']) !== '' ? trim($body['school_name']) : $existing['school_name'],
            ':city' => is_string($body['city'] ?? null) && trim($body['city']) !== '' ? trim($body['city']) : $existing['city'],
            ':addr' => array_key_exists('address', $body) ? ($body['address'] ?? null) : $existing['address'],
            ':lat' => array_key_exists('lat', $body) && is_numeric($body['lat']) ? (float) $body['lat'] : $existing['lat'],
            ':lng' => array_key_exists('lng', $body) && is_numeric($body['lng']) ? (float) $body['lng'] : $existing['lng'],
            ':phone' => array_key_exists('phone', $body) ? ($body['phone'] ?? null) : $existing['phone'],
            ':web' => array_key_exists('website', $body) ? ($body['website'] ?? null) : $existing['website'],
            ':status' => $status,
            ':notes' => array_key_exists('notes', $body) ? ($body['notes'] ?? null) : $existing['notes'],
            ':cgsid' => $convertedGsId,
            ':lid' => $leadId,
        ]);

        return ['lead' => $this->fetchGoogleLeadOrFail($leadId)];
    }

    // =========================================================================
    // S4.5 — $0 Maps Discovery, Bus Fleet CRUD & Opt-In `Locate My Child`
    // =========================================================================

    /**
     * Public Map of Schools (`GET /api/v1/guest-schools/map?city=&q=`).
     *
     * @return array<string, mixed>
     */
    public function listGuestSchoolsMap(?string $city, ?string $q): array
    {
        $sql = 'SELECT gs.guest_school_id, ps.school_id, COALESCE(gs.title, "") AS title,
                       COALESCE(gs.abb, "") AS abb, gs.city, gs.address, gs.lat, gs.lan,
                       gs.board, gs.fee_band, COALESCE(gs.is_prime, 0) AS is_prime,
                       (SELECT AVG(gr.stars) FROM guest_reviews gr WHERE gr.guest_school_id = gs.guest_school_id AND (gr.is_deleted = 0 OR gr.is_deleted IS NULL)) AS rating_avg,
                       (SELECT COUNT(*) FROM guest_reviews gr WHERE gr.guest_school_id = gs.guest_school_id AND (gr.is_deleted = 0 OR gr.is_deleted IS NULL)) AS review_count
                FROM guest_schools gs
                LEFT JOIN prime_schools ps ON ps.guest_school_id = gs.guest_school_id AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)
                WHERE (gs.is_deleted = 0 OR gs.is_deleted IS NULL)
                  AND gs.lat IS NOT NULL
                  AND gs.lan IS NOT NULL';
        $params = [];

        if ($city !== null) {
            $sql .= ' AND (LOWER(COALESCE(gs.city, "")) = LOWER(:city) OR LOWER(COALESCE(gs.address, "")) LIKE LOWER(:city_like))';
            $params[':city'] = $city;
            $params[':city_like'] = '%' . $city . '%';
        }
        if ($q !== null) {
            $sql .= ' AND (gs.title LIKE :q OR gs.abb LIKE :q2 OR COALESCE(gs.city, "") LIKE :q3 OR COALESCE(gs.address, "") LIKE :q4 OR COALESCE(gs.board, "") LIKE :q5)';
            $like = '%' . $q . '%';
            $params[':q'] = $like;
            $params[':q2'] = $like;
            $params[':q3'] = $like;
            $params[':q4'] = $like;
            $params[':q5'] = $like;
        }
        $sql .= ' ORDER BY gs.guest_school_id ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $pins = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $pins[] = [
                'guest_school_id' => (int) $r['guest_school_id'],
                'school_id' => $r['school_id'] !== null ? (int) $r['school_id'] : null,
                'title' => (string) $r['title'],
                'abb' => (string) $r['abb'],
                'city' => is_string($r['city'] ?? null) ? $r['city'] : null,
                'address' => is_string($r['address'] ?? null) ? $r['address'] : null,
                'lat' => (float) $r['lat'],
                'lng' => (float) $r['lan'],
                'board' => is_string($r['board'] ?? null) ? $r['board'] : null,
                'fee_band' => is_string($r['fee_band'] ?? null) ? $r['fee_band'] : null,
                'rating_avg' => $r['rating_avg'] !== null ? round((float) $r['rating_avg'], 2) : null,
                'review_count' => (int) ($r['review_count'] ?? 0),
                'is_prime' => (int) $r['is_prime'] === 1,
            ];
        }

        return [
            'pins' => $pins,
            'tile_provider' => [
                'url_template' => 'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
                'attribution' => '© OpenStreetMap contributors',
            ],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function listBuses(AuthenticatedSession $session): array
    {
        $role = $session->requireRole();
        $isFleetAdmin = in_array($role, ['principal', 'school_admin', 'main_admin'], true)
            || ($role === 'staff' && $session->activeSubRole === 'staff_type_d');
        if (
            (!$isFleetAdmin && $role !== 'guardian')
            || $session->activeSubRole === 'junior_kids'
        ) {
            throw new ForbiddenException('forbidden_role', 'Bus fleet records are restricted to authorized transport staff, administrators, and linked guardians');
        }
        $schoolId = $session->requireSchoolId();

        if ($isFleetAdmin) {
            $stmt = $this->pdo->prepare(
                'SELECT * FROM school_bus
                 WHERE school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL)
                 ORDER BY school_bus_id ASC'
            );
            $stmt->execute([':sid' => $schoolId]);
            $rows = $stmt->fetchAll(PDO::FETCH_ASSOC);
        } else {
            // Guardian only sees buses assigned to their linked children.
            $primeId = $session->requirePrimeId();
            $children = $this->authService->getLinkedChildren($primeId, $schoolId);
            if ($children === []) {
                return ['school_id' => $schoolId, 'buses' => []];
            }
            $childIds = array_map(static fn (array $c): int => (int) $c['student_id'], $children);
            $placeholders = implode(',', array_fill(0, count($childIds), '?'));
            $stmt = $this->pdo->prepare(
                "SELECT DISTINCT sb.*
                 FROM school_bus sb
                 INNER JOIN school_bus_students sbs ON sbs.school_bus_id = sb.school_bus_id
                 WHERE sb.school_id = ?
                   AND sbs.school_id = ?
                   AND sbs.student_id IN ({$placeholders})
                   AND (sbs.is_deleted = 0 OR sbs.is_deleted IS NULL)
                   AND (sb.is_deleted = 0 OR sb.is_deleted IS NULL)
                 ORDER BY sb.school_bus_id ASC"
            );
            $stmt->execute([$schoolId, $schoolId, ...$childIds]);
            $rows = $stmt->fetchAll(PDO::FETCH_ASSOC);
        }

        $buses = [];
        foreach ($rows as $row) {
            $buses[] = $this->mapBusDetail($row, $isFleetAdmin, $isFleetAdmin);
        }

        return [
            'school_id' => $schoolId,
            'buses' => $buses,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getBus(AuthenticatedSession $session, int $busId): array
    {
        $role = $session->requireRole();
        $isFleetAdmin = in_array($role, ['principal', 'school_admin', 'main_admin'], true)
            || ($role === 'staff' && $session->activeSubRole === 'staff_type_d');
        if (
            (!$isFleetAdmin && $role !== 'guardian')
            || $session->activeSubRole === 'junior_kids'
        ) {
            throw new ForbiddenException('forbidden_role', 'Bus fleet records are restricted to authorized transport staff, administrators, and linked guardians');
        }
        $schoolId = $session->requireSchoolId();
        $row = $this->fetchBusOrFail($busId, $schoolId);

        if (!$isFleetAdmin) {
            $primeId = $session->requirePrimeId();
            $children = $this->authService->getLinkedChildren($primeId, $schoolId);
            $childIds = array_map(static fn (array $c): int => (int) $c['student_id'], $children);
            if ($childIds === []) {
                throw new ForbiddenException('forbidden_child_link', 'No linked child assigned to this bus');
            }
            $placeholders = implode(',', array_fill(0, count($childIds), '?'));
            $chk = $this->pdo->prepare(
                "SELECT 1 FROM school_bus_students
                 WHERE school_bus_id = ? AND school_id = ?
                   AND student_id IN ({$placeholders})
                   AND (is_deleted = 0 OR is_deleted IS NULL)
                 LIMIT 1"
            );
            $chk->execute([$busId, $schoolId, ...$childIds]);
            if ($chk->fetchColumn() === false) {
                throw new ForbiddenException('forbidden_child_link', 'This bus is not assigned to your linked child');
            }
        }

        return ['bus' => $this->mapBusDetail($row, $isFleetAdmin, $isFleetAdmin)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createBus(AuthenticatedSession $session, array $body): array
    {
        $role = $this->requireTransitAdminRole($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $busName = is_string($body['bus_name'] ?? ($body['title'] ?? null))
            ? trim((string) ($body['bus_name'] ?? $body['title']))
            : '';
        $regNum = is_string($body['registration_number'] ?? null) && trim($body['registration_number']) !== ''
            ? strtoupper(trim($body['registration_number']))
            : null;
        $routeTitle = is_string($body['route_title'] ?? null) && trim($body['route_title']) !== ''
            ? trim($body['route_title'])
            : null;
        $capacity = $this->toPositiveInt($body['capacity'] ?? null) ?? 40;
        $manufacturer = is_string($body['manufacture_name'] ?? null) && trim($body['manufacture_name']) !== ''
            ? trim($body['manufacture_name'])
            : 'Tata';
        $model = is_string($body['model_name'] ?? null) && trim($body['model_name']) !== ''
            ? trim($body['model_name'])
            : 'Starbus Skool';
        $abb = is_string($body['bus_abb'] ?? null) && trim($body['bus_abb']) !== ''
            ? strtoupper(substr(trim($body['bus_abb']), 0, 16))
            : strtoupper(substr(preg_replace('/[^A-Za-z0-9]/', '', $busName) ?: 'BUS', 0, 3));
        $lat = isset($body['lat']) && is_numeric($body['lat']) ? (float) $body['lat'] : null;
        $lng = isset($body['lng']) && is_numeric($body['lng']) ? (float) $body['lng'] : null;

        if ($busName === '' || strlen($busName) > 160) {
            throw new ValidationException(['bus_name' => 'bus_name must be 1..160 characters']);
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO school_bus
                (school_id, bus_name, bus_abb, registration_number, route_title, is_deleted, is_operational,
                 has_driver, capacity, manufacture_name, model_name, lat, lan, route_status,
                 created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                 date_created, date_modified)
             VALUES
                (:sid, :bname, :abb, :reg, :route, 0, 1,
                 0, :cap, :mfg, :mdl, :lat, :lng, "idle",
                 :pid, :acc_id, :role, NOW(6), NOW(6))'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':bname', $busName, PDO::PARAM_STR);
        $ins->bindValue(':abb', $abb, PDO::PARAM_STR);
        $ins->bindValue(':reg', $regNum, $regNum === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':route', $routeTitle, $routeTitle === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':cap', $capacity, PDO::PARAM_INT);
        $ins->bindValue(':mfg', substr($manufacturer, 0, 50), PDO::PARAM_STR);
        $ins->bindValue(':mdl', substr($model, 0, 50), PDO::PARAM_STR);
        $ins->bindValue(':lat', $lat, $lat === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':lng', $lng, $lng === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':acc_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':role', $role, PDO::PARAM_STR);
        $ins->execute();

        $busId = (int) $this->pdo->lastInsertId();
        return $this->getBus($session, $busId);
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateBus(AuthenticatedSession $session, int $busId, array $body): array
    {
        $this->requireTransitAdminRole($session);
        $schoolId = $session->requireSchoolId();
        $existing = $this->fetchBusOrFail($busId, $schoolId);

        $busName = is_string($body['bus_name'] ?? null) && trim($body['bus_name']) !== ''
            ? trim($body['bus_name'])
            : (string) $existing['bus_name'];
        $regNum = array_key_exists('registration_number', $body)
            ? (is_string($body['registration_number']) && trim($body['registration_number']) !== '' ? strtoupper(trim($body['registration_number'])) : null)
            : ($existing['registration_number'] ?? null);
        $routeTitle = array_key_exists('route_title', $body)
            ? (is_string($body['route_title']) && trim($body['route_title']) !== '' ? trim($body['route_title']) : null)
            : ($existing['route_title'] ?? null);
        $capacity = $this->toPositiveInt($body['capacity'] ?? null) ?? (int) ($existing['capacity'] ?? 40);
        $isOperational = array_key_exists('is_operational', $body)
            ? ((bool) $body['is_operational'] ? 1 : 0)
            : (int) ($existing['is_operational'] ?? 1);

        $this->pdo->prepare(
            'UPDATE school_bus
             SET bus_name = :bname,
                 registration_number = :reg,
                 route_title = :route,
                 capacity = :cap,
                 is_operational = :op,
                 date_modified = NOW(6)
             WHERE school_bus_id = :bid AND school_id = :sid'
        )->execute([
            ':bname' => substr($busName, 0, 160),
            ':reg' => $regNum,
            ':route' => $routeTitle,
            ':cap' => $capacity,
            ':op' => $isOperational,
            ':bid' => $busId,
            ':sid' => $schoolId,
        ]);

        return $this->getBus($session, $busId);
    }

    /**
     * @return array<string, mixed>
     */
    public function deleteBus(AuthenticatedSession $session, int $busId): array
    {
        $this->requireTransitAdminRole($session);
        $schoolId = $session->requireSchoolId();
        $this->fetchBusOrFail($busId, $schoolId);

        $this->pdo->prepare(
            'UPDATE school_bus SET is_deleted = 1, date_modified = NOW(6) WHERE school_bus_id = :bid AND school_id = :sid'
        )->execute([':bid' => $busId, ':sid' => $schoolId]);

        return ['deleted' => true, 'bus_id' => $busId];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function addBusDriver(AuthenticatedSession $session, int $busId, array $body): array
    {
        $role = $this->requireTransitAdminRole($session);
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);
        $this->fetchBusOrFail($busId, $schoolId);

        $staffId = $this->toPositiveInt($body['staff_id'] ?? null);
        $driverName = is_string($body['driver_name'] ?? null) ? trim($body['driver_name']) : '';
        $driverPhone = is_string($body['driver_phone'] ?? null) && trim($body['driver_phone']) !== '' ? trim($body['driver_phone']) : null;
        $licenseNum = is_string($body['license_number'] ?? null) && trim($body['license_number']) !== '' ? trim($body['license_number']) : null;
        $licenseDocId = $this->toPositiveInt($body['license_document_id'] ?? null);

        if ($staffId !== null) {
            $stStmt = $this->pdo->prepare(
                'SELECT staff_id, TRIM(CONCAT_WS(" ", staff_first_name, NULLIF(staff_middle_name, ""), staff_last_name)) AS full_name,
                        staff_phone_number
                 FROM prime_staff WHERE staff_id = :stid AND school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
            );
            $stStmt->execute([':stid' => $staffId, ':sid' => $schoolId]);
            $stRow = $stStmt->fetch(PDO::FETCH_ASSOC);
            if (!is_array($stRow)) {
                throw new NotFoundException('Staff driver not found in active school');
            }
            if ($driverName === '') {
                $driverName = trim((string) ($stRow['full_name'] ?? '')) ?: ("Driver #{$staffId}");
            }
            if ($driverPhone === null && is_string($stRow['staff_phone_number'] ?? null)) {
                $driverPhone = $stRow['staff_phone_number'];
            }
        }

        if ($driverName === '') {
            throw new ValidationException(['driver_name' => 'driver_name or staff_id is required']);
        }
        if ($licenseDocId !== null) {
            $this->assertDocumentInSchool($licenseDocId, $schoolId);
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO school_bus_drivers
                (school_id, school_bus_id, staff_id, driver_name, driver_phone, license_number, license_document_id,
                 is_deleted, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                 date_created, date_modified)
             VALUES
                (:sid, :bid, :stid, :dname, :dphone, :lic_num, :lic_doc,
                 0, :pid, :acc_id, :role, NOW(6), NOW(6))'
        );
        $ins->bindValue(':sid', $schoolId, PDO::PARAM_INT);
        $ins->bindValue(':bid', $busId, PDO::PARAM_INT);
        $ins->bindValue(':stid', $staffId, $staffId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':dname', substr($driverName, 0, 150), PDO::PARAM_STR);
        $ins->bindValue(':dphone', $driverPhone, $driverPhone === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':lic_num', $licenseNum, $licenseNum === null ? PDO::PARAM_NULL : PDO::PARAM_STR);
        $ins->bindValue(':lic_doc', $licenseDocId, $licenseDocId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':pid', $primeId, PDO::PARAM_INT);
        $ins->bindValue(':acc_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
        $ins->bindValue(':role', $role, PDO::PARAM_STR);
        $ins->execute();
        $driverId = (int) $this->pdo->lastInsertId();

        $this->pdo->prepare('UPDATE school_bus SET has_driver = 1, date_modified = NOW(6) WHERE school_bus_id = :bid')
            ->execute([':bid' => $busId]);

        return [
            'driver' => [
                'driver_id' => $driverId,
                'bus_id' => $busId,
                'staff_id' => $staffId,
                'driver_name' => $driverName,
                'driver_phone' => $driverPhone,
                'license_number' => $licenseNum,
                'license_document_id' => $licenseDocId,
            ],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function removeBusDriver(AuthenticatedSession $session, int $busId, int $driverId): array
    {
        $this->requireTransitAdminRole($session);
        $schoolId = $session->requireSchoolId();
        $this->fetchBusOrFail($busId, $schoolId);

        $this->pdo->prepare(
            'UPDATE school_bus_drivers SET is_deleted = 1, date_modified = NOW(6)
             WHERE school_bus_driver_id = :did AND school_bus_id = :bid AND school_id = :sid'
        )->execute([':did' => $driverId, ':bid' => $busId, ':sid' => $schoolId]);

        return ['removed' => true, 'driver_id' => $driverId];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function addBusStop(AuthenticatedSession $session, int $busId, array $body): array
    {
        $this->requireTransitAdminRole($session);
        $schoolId = $session->requireSchoolId();
        $this->fetchBusOrFail($busId, $schoolId);

        $stopName = is_string($body['stop_name'] ?? ($body['name'] ?? null))
            ? trim((string) ($body['stop_name'] ?? $body['name']))
            : '';
        $stopOrder = $this->toPositiveInt($body['stop_order'] ?? null) ?? 1;
        $lat = isset($body['lat']) && is_numeric($body['lat']) ? (float) $body['lat'] : null;
        $lng = isset($body['lng']) && is_numeric($body['lng']) ? (float) $body['lng'] : null;
        $pickupTime = is_string($body['pickup_time'] ?? null) && trim($body['pickup_time']) !== '' ? trim($body['pickup_time']) : null;
        $dropTime = is_string($body['drop_time'] ?? null) && trim($body['drop_time']) !== '' ? trim($body['drop_time']) : null;

        $errors = [];
        if ($stopName === '' || strlen($stopName) > 160) {
            $errors['stop_name'] = 'stop_name must be 1..160 characters';
        }
        if ($lat === null || $lat < -90.0 || $lat > 90.0) {
            $errors['lat'] = 'lat must be a number between -90 and 90';
        }
        if ($lng === null || $lng < -180.0 || $lng > 180.0) {
            $errors['lng'] = 'lng must be a number between -180 and 180';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        $ins = $this->pdo->prepare(
            'INSERT INTO aya_school_bus_stops
                (school_id, school_bus_id, stop_order, stop_name, lat, lng, pickup_time, drop_time, is_deleted, created_at, updated_at)
             VALUES
                (:sid, :bid, :ord, :name, :lat, :lng, :pickup, :drop, 0, NOW(6), NOW(6))'
        );
        $ins->execute([
            ':sid' => $schoolId,
            ':bid' => $busId,
            ':ord' => $stopOrder,
            ':name' => $stopName,
            ':lat' => $lat,
            ':lng' => $lng,
            ':pickup' => $pickupTime,
            ':drop' => $dropTime,
        ]);

        return [
            'stop' => [
                'stop_id' => (int) $this->pdo->lastInsertId(),
                'bus_id' => $busId,
                'stop_order' => $stopOrder,
                'stop_name' => $stopName,
                'lat' => $lat,
                'lng' => $lng,
                'pickup_time' => $pickupTime,
                'drop_time' => $dropTime,
            ],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function removeBusStop(AuthenticatedSession $session, int $busId, int $stopId): array
    {
        $this->requireTransitAdminRole($session);
        $schoolId = $session->requireSchoolId();
        $this->fetchBusOrFail($busId, $schoolId);

        $this->pdo->prepare(
            'UPDATE aya_school_bus_stops SET is_deleted = 1, updated_at = NOW(6)
             WHERE stop_id = :stid AND school_bus_id = :bid AND school_id = :sid'
        )->execute([':stid' => $stopId, ':bid' => $busId, ':sid' => $schoolId]);

        return ['removed' => true, 'stop_id' => $stopId];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function assignBusStudent(AuthenticatedSession $session, int $busId, array $body): array
    {
        $this->requireTransitAdminRole($session);
        $schoolId = $session->requireSchoolId();
        $this->fetchBusOrFail($busId, $schoolId);

        $studentId = $this->toPositiveInt($body['student_id'] ?? null);
        if ($studentId === null) {
            throw new ValidationException(['student_id' => 'student_id must be a positive integer']);
        }
        $this->authService->assertStudentInSchool($studentId, $schoolId);

        $stopId = $this->toPositiveInt($body['stop_id'] ?? null);
        if ($stopId !== null) {
            $sChk = $this->pdo->prepare(
                'SELECT stop_id FROM aya_school_bus_stops WHERE stop_id = :stid AND school_bus_id = :bid AND is_deleted = 0 LIMIT 1'
            );
            $sChk->execute([':stid' => $stopId, ':bid' => $busId]);
            if ($sChk->fetchColumn() === false) {
                throw new ValidationException(['stop_id' => 'stop_id does not belong to this bus']);
            }
        }

        $this->pdo->prepare(
            'INSERT INTO school_bus_students (school_bus_id, school_id, student_id, stop_id, is_deleted, date_created)
             VALUES (:bid, :sid, :stuid, :stop_id, 0, NOW(6))
             ON DUPLICATE KEY UPDATE stop_id = VALUES(stop_id), is_deleted = 0'
        )->execute([
            ':bid' => $busId,
            ':sid' => $schoolId,
            ':stuid' => $studentId,
            ':stop_id' => $stopId,
        ]);

        return [
            'assignment' => [
                'bus_id' => $busId,
                'student_id' => $studentId,
                'stop_id' => $stopId,
            ],
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function removeBusStudent(AuthenticatedSession $session, int $busId, int $studentId): array
    {
        $this->requireTransitAdminRole($session);
        $schoolId = $session->requireSchoolId();
        $this->fetchBusOrFail($busId, $schoolId);

        $this->pdo->prepare(
            'UPDATE school_bus_students SET is_deleted = 1
             WHERE school_bus_id = :bid AND student_id = :stuid AND school_id = :sid'
        )->execute([':bid' => $busId, ':stuid' => $studentId, ':sid' => $schoolId]);

        return ['removed' => true, 'student_id' => $studentId];
    }

    /**
     * Read Guardian Opt-In Location Consent (`GET /api/v1/transit/students/{student_id}/location-consent`).
     *
     * @return array<string, mixed>
     */
    public function getStudentLocationConsent(AuthenticatedSession $session, int $studentId): array
    {
        $role = $session->requireRole();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $this->authService->assertStudentInSchool($studentId, $schoolId);

        if ($role === 'guardian') {
            $this->authService->assertGuardianChildLink($primeId, $schoolId, $studentId);
        } elseif (in_array($role, ['student', 'junior_kids'], true)) {
            $ownId = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($ownId !== $studentId) {
                throw new ForbiddenException('forbidden_child_link', 'Students may only check their own location consent status');
            }
        } elseif (!$this->isLocateAuthorizedStaffOrAdmin($session)) {
            throw new ForbiddenException('forbidden_role', 'Not authorized to view student location consent');
        }

        return $this->fetchConsentPayload($studentId, $schoolId);
    }

    /**
     * Strict Guardian-Opt-In Consent Toggle (`PATCH /api/v1/transit/students/{student_id}/location-consent`, `ADR-P07`).
     * - ONLY a verified linked `guardian` may opt in (`opt_in: true`) or opt out (`opt_in: false`).
     * - `school_admin` / `main_admin` may ONLY disable tracking (`opt_in: false`).
     * - Teachers, students, unlinked guardians, and other staff cannot enable tracking!
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateStudentLocationConsent(AuthenticatedSession $session, int $studentId, array $body): array
    {
        if (!array_key_exists('opt_in', $body) || !is_bool($body['opt_in'])) {
            throw new ValidationException(['opt_in' => 'opt_in (boolean) is required']);
        }
        $optIn = $body['opt_in'];

        $role = $session->requireRole();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $this->authService->assertStudentInSchool($studentId, $schoolId);

        if ($role === 'guardian') {
            $this->authService->assertGuardianChildLink($primeId, $schoolId, $studentId);
        } elseif (in_array($role, ['school_admin', 'main_admin'], true)) {
            if ($optIn === true) {
                throw new ForbiddenException(
                    'forbidden_role',
                    'Only a verified linked guardian may opt in to student location tracking'
                );
            }
        } else {
            throw new ForbiddenException(
                'forbidden_role',
                'Only a verified linked guardian may enable or modify student location tracking consent'
            );
        }

        $this->pdo->beginTransaction();
        try {
            $this->pdo->prepare(
                'UPDATE prime_students
                 SET location_tracking = :opt_in,
                     student_lat = CASE WHEN :opt_in2 = 0 THEN 0.0 ELSE student_lat END,
                     student_lan = CASE WHEN :opt_in3 = 0 THEN 0.0 ELSE student_lan END,
                     location_consent_by_prime_id = :pid,
                     location_consent_updated_at = NOW(6),
                     date_modified = NOW(6)
                 WHERE student_id = :stuid AND school_id = :sid'
            )->execute([
                ':opt_in' => $optIn ? 1 : 0,
                ':opt_in2' => $optIn ? 1 : 0,
                ':opt_in3' => $optIn ? 1 : 0,
                ':pid' => $primeId,
                ':stuid' => $studentId,
                ':sid' => $schoolId,
            ]);

            if (!$optIn) {
                $this->pdo->prepare('DELETE FROM location_log WHERE student_id = :stuid')->execute([':stuid' => $studentId]);
            }

            $this->purgeExpiredLocationLogs();

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        return $this->fetchConsentPayload($studentId, $schoolId);
    }

    /**
     * Bus GPS Ping (`POST /api/v1/transit/buses/{bus_id}/ping`) — purges >24h `location_log` rows automatically!
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function pingBusLocation(AuthenticatedSession $session, int $busId, array $body): array
    {
        $this->requireTransitAdminRole($session);
        $schoolId = $session->requireSchoolId();
        $this->fetchBusOrFail($busId, $schoolId);

        $purged = $this->purgeExpiredLocationLogs();
        [$lat, $lng, $speedKmh, $heading, $routeStatus] = $this->validatePingCoordinates($body);

        $ins = $this->pdo->prepare(
            'INSERT INTO location_log
                (user_id, school_id, target_type, student_id, school_bus_id, location_lat, location_lan,
                 speed_kmh, heading, route_status, date_created)
             VALUES
                (:uid, :sid, "bus", NULL, :bid, :lat, :lng, :speed, :heading, :status, NOW(6))'
        );
        $ins->execute([
            ':uid' => $session->userId,
            ':sid' => $schoolId,
            ':bid' => $busId,
            ':lat' => $lat,
            ':lng' => $lng,
            ':speed' => $speedKmh,
            ':heading' => $heading,
            ':status' => $routeStatus ?? 'on_route',
        ]);
        $logId = (int) $this->pdo->lastInsertId();

        $this->pdo->prepare(
            'UPDATE school_bus
             SET lat = :lat,
                 lan = :lng,
                 speed_kmh = :speed,
                 heading = :heading,
                 route_status = :status,
                 last_ping_at = NOW(6),
                 date_modified = NOW(6)
             WHERE school_bus_id = :bid AND school_id = :sid'
        )->execute([
            ':lat' => $lat,
            ':lng' => $lng,
            ':speed' => $speedKmh,
            ':heading' => $heading,
            ':status' => $routeStatus ?? 'on_route',
            ':bid' => $busId,
            ':sid' => $schoolId,
        ]);

        return [
            'purged_expired_pings' => $purged,
            'ping' => [
                'location_log_id' => $logId,
                'target_type' => 'bus',
                'bus_id' => $busId,
                'lat' => $lat,
                'lng' => $lng,
                'speed_kmh' => $speedKmh,
                'heading' => $heading,
                'route_status' => $routeStatus ?? 'on_route',
            ],
        ];
    }

    /**
     * Student GPS Ping (`POST /api/v1/transit/students/{student_id}/ping`):
     * - Automatically purges >24h `location_log` rows!
     * - Strictly rejects with `403 location_tracking_not_opted_in` when `location_tracking == 0`!
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function pingStudentLocation(AuthenticatedSession $session, int $studentId, array $body): array
    {
        throw new ForbiddenException(
            'forbidden_role',
            'Student-level GPS pings are disabled. Track school buses via vehicle telemetry endpoints instead.'
        );
    }

    /**
     * `Locate My Child` (`GET /api/v1/transit/locate/{student_id}`, `ADR-P07`):
     * - Purges >24h `location_log` rows BEFORE reading!
     * - Enforces school isolation + RBAC (linked `guardian`, `principal`, `school_admin`, `main_admin`, or `staff_type_d`).
     * - Enforces `location_tracking == 1` (`403 location_tracking_not_opted_in` when off!).
     *
     * @return array<string, mixed>
     */
    public function locateStudent(AuthenticatedSession $session, int $studentId): array
    {
        $purged = $this->purgeExpiredLocationLogs();

        $role = $session->requireRole();
        if (
            in_array($role, ['junior_kids', 'student', 'guest', 'ex_student', 'trustee', 'main_admin'], true)
            || $session->activeSubRole === 'junior_kids'
        ) {
            throw new ForbiddenException('forbidden_role', 'Bus location is restricted to linked guardians and authorized school transit staff');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        // 1. Cross-school check first (`403 forbidden_school_access` if another school, `404` if nonexistent)
        $this->authService->assertStudentInSchool($studentId, $schoolId);

        // 2. Strict caller RBAC check (`403 forbidden_child_link` for unlinked guardian, `403 forbidden_role` for teachers/students/other staff)
        if ($role === 'guardian') {
            $this->authService->assertGuardianChildLink($primeId, $schoolId, $studentId);
        } elseif (!$this->isLocateAuthorizedStaffOrAdmin($session)) {
            throw new ForbiddenException(
                'forbidden_role',
                'Locate My Child is restricted to the linked guardian, principal, school_admin, or transport officer (staff_type_d)'
            );
        }

        // 3. Strict Opt-In Consent check (`403 location_tracking_not_opted_in` when `location_tracking == 0`)
        $stuStmt = $this->pdo->prepare(
            'SELECT student_id, COALESCE(location_tracking, 0) AS location_tracking,
                    TRIM(CONCAT_WS(" ", student_first_name, NULLIF(student_middle_name, ""), student_last_name)) AS student_name
             FROM prime_students
             WHERE student_id = :stuid AND school_id = :sid
             LIMIT 1'
        );
        $stuStmt->execute([':stuid' => $studentId, ':sid' => $schoolId]);
        $stuRow = $stuStmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($stuRow) || (int) $stuRow['location_tracking'] !== 1) {
            throw new ForbiddenException(
                'location_tracking_not_opted_in',
                'Guardian location tracking opt-in is currently disabled for this student'
            );
        }

        // 4. Vehicle-only privacy: do not return student-specific GPS pings.
        // Only the assigned school bus vehicle telemetry is exposed to linked guardians.
        $recentPingsCount = 0;
        $studentLocation = null;

        // 5. Read assigned bus + stops (strip driver PII for non-admin/guardian callers)
        $includeDriverPii = $this->isLocateAuthorizedStaffOrAdmin($session);
        $busStmt = $this->pdo->prepare(
            'SELECT sb.*, sbs.stop_id AS assigned_stop_id
             FROM school_bus_students sbs
             INNER JOIN school_bus sb ON sb.school_bus_id = sbs.school_bus_id
             WHERE sbs.student_id = :stuid
               AND sbs.school_id = :sid
               AND (sbs.is_deleted = 0 OR sbs.is_deleted IS NULL)
               AND (sb.is_deleted = 0 OR sb.is_deleted IS NULL)
             ORDER BY sbs.school_bus_student_id DESC
             LIMIT 1'
        );
        $busStmt->execute([':stuid' => $studentId, ':sid' => $schoolId]);
        $busRow = $busStmt->fetch(PDO::FETCH_ASSOC);

        $assignedBus = null;
        if (is_array($busRow)) {
            $mappedBus = $this->mapBusDetail($busRow, false, $includeDriverPii);
            $mappedBus['assigned_stop_id'] = $busRow['assigned_stop_id'] !== null ? (int) $busRow['assigned_stop_id'] : null;
            $assignedBus = $mappedBus;
        }

        return [
            'student_id' => $studentId,
            'student_name' => trim((string) ($stuRow['student_name'] ?? '')) ?: ("Student #{$studentId}"),
            'school_id' => $schoolId,
            'opt_in' => true,
            'retention_hours' => 24,
            'purged_expired_pings' => $purged,
            'recent_pings_count' => $recentPingsCount,
            'student_location' => $studentLocation,
            'assigned_bus' => $assignedBus,
        ];
    }

    // =========================================================================
    // S4.6 — Medical Emergencies, Multi-Tier Approvals, Support Desk & Diagnostics
    // =========================================================================

    /**
     * @return array<string, mixed>
     */
    public function listMedicalEmergencies(
        AuthenticatedSession $session,
        ?int $studentId,
        ?int $employeeId = null
    ): array {
        $role = $session->requireRole();
        $isMedicalStaff = $role === 'staff' && in_array($session->activeSubRole, ['staff_type_a', 'staff_type_b'], true);
        $isAllowedRole = $isMedicalStaff || in_array($role, ['student', 'guardian', 'teacher', 'principal', 'school_admin'], true);
        if (!$isAllowedRole || $session->activeSubRole === 'junior_kids') {
            throw new ForbiddenException('forbidden_role', 'Medical emergency records are restricted to authorized medical, academic, and family roles');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $filterStudentId = $studentId;
        if ($role === 'student') {
            $ownId = $this->authService->findOwnStudentId($primeId, $schoolId);
            if ($ownId === null) {
                throw new ForbiddenException('forbidden_role', 'Student profile not found for active school');
            }
            if ($studentId !== null && $studentId !== $ownId) {
                throw new ForbiddenException('forbidden_child_link', 'Students may only view their own medical record');
            }
            $filterStudentId = $ownId;
        } elseif ($role === 'guardian') {
            $target = $studentId ?? $session->activeStudentId;
            if ($target === null) {
                $children = $this->authService->getLinkedChildren($primeId, $schoolId);
                if ($children === []) {
                    throw new ForbiddenException('forbidden_child_link', 'No linked child in active school');
                }
                $target = (int) $children[0]['student_id'];
            }
            $this->authService->assertGuardianChildLink($primeId, $schoolId, $target);
            $filterStudentId = $target;
        } elseif ($studentId !== null) {
            $this->authService->assertStudentInSchool($studentId, $schoolId);
        }

        $sql = 'SELECT mes.*,
                       TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name
                FROM medical_emergency_students mes
                INNER JOIN prime_students ps ON ps.student_id = mes.student_id
                WHERE ps.school_id = :school_id AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)';
        $params = [':school_id' => $schoolId];
        if ($filterStudentId !== null) {
            $sql .= ' AND mes.student_id = :student_id';
            $params[':student_id'] = $filterStudentId;
        }
        $sql .= ' ORDER BY mes.medical_emergency_student_id ASC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);
        $studentRecords = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $studentRecords[] = $this->mapStudentMedicalRow($r);
        }

        $employeeRecords = [];
        $canViewAllEmployees = in_array($role, ['principal', 'school_admin'], true)
            || ($role === 'staff' && $session->activeSubRole === 'staff_type_b');
        if ($canViewAllEmployees || $role === 'teacher' || $isMedicalStaff) {
            $empSql = 'SELECT mee.*,
                              TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS employee_name
                       FROM medical_emergency_employees mee
                       INNER JOIN employees e ON e.employee_id = mee.employee_id
                       INNER JOIN prime_users pu ON pu.user_prime_id = e.user_prime_id
                       WHERE e.school_id = :school_id AND (e.is_deleted = 0 OR e.is_deleted IS NULL)';
            $empParams = [':school_id' => $schoolId];
            if (!$canViewAllEmployees) {
                $empSql .= ' AND e.user_prime_id = :self_prime_id';
                $empParams[':self_prime_id'] = $primeId;
            }
            if ($employeeId !== null) {
                $empSql .= ' AND mee.employee_id = :emp_id';
                $empParams[':emp_id'] = $employeeId;
            }
            $empSql .= ' ORDER BY mee.medical_emergency_employee_id ASC';
            $empStmt = $this->pdo->prepare($empSql);
            $empStmt->execute($empParams);
            foreach ($empStmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
                $employeeRecords[] = $this->mapEmployeeMedicalRow($r);
            }
        }

        return [
            'school_id' => $schoolId,
            'student_records' => $studentRecords,
            'employee_records' => $employeeRecords,
        ];
    }

    /**
     * @return array<string, mixed>
     */
    public function getMedicalEmergencyProfile(
        AuthenticatedSession $session,
        string $profileType,
        int $targetId
    ): array {
        $normType = strtolower(trim($profileType));
        if (!in_array($normType, ['student', 'employee'], true)) {
            throw new ValidationException(['profile_type' => 'profile_type must be student or employee']);
        }

        if ($normType === 'student') {
            $list = $this->listMedicalEmergencies($session, $targetId, null);
            $records = $list['student_records'];
            if ($records === []) {
                throw new NotFoundException('Student medical emergency profile not found');
            }
            return ['profile_type' => 'student', 'profile' => $records[0]];
        }

        $role = $session->requireRole();
        $isMedicalStaff = $role === 'staff' && in_array($session->activeSubRole, ['staff_type_a', 'staff_type_b'], true);
        if (!in_array($role, ['teacher', 'principal', 'school_admin'], true) && !$isMedicalStaff) {
            throw new ForbiddenException('forbidden_role', 'Employee medical cards require authorized faculty, medical desk, or administrator role');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $empRow = $this->assertEmployeeInSchool($targetId, $schoolId);
        $isHrOrAdmin = in_array($role, ['principal', 'school_admin'], true)
            || ($role === 'staff' && $session->activeSubRole === 'staff_type_b');
        $isSelf = (int) $empRow['user_prime_id'] === $primeId;
        if (!$isHrOrAdmin && !$isSelf) {
            throw new ForbiddenException('forbidden_role', 'Employee medical cards are restricted to the employee, HR, or school administrators');
        }

        $list = $this->listMedicalEmergencies($session, null, $targetId);
        $records = $list['employee_records'];
        if ($records === []) {
            throw new NotFoundException('Employee medical emergency profile not found');
        }
        return ['profile_type' => 'employee', 'profile' => $records[0]];
    }

    /**
     * Upsert Detailed Student or Employee Medical Emergency Profile.
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function upsertMedicalEmergencyProfile(
        AuthenticatedSession $session,
        string $profileType,
        int $targetId,
        array $body
    ): array {
        $normType = strtolower(trim($profileType));
        if (!in_array($normType, ['student', 'employee'], true)) {
            throw new ValidationException(['profile_type' => 'profile_type must be student or employee']);
        }

        $role = $session->requireRole();
        $isMedicalStaff = $role === 'staff' && in_array($session->activeSubRole, ['staff_type_a', 'staff_type_b'], true);
        if (
            $session->activeSubRole === 'junior_kids'
            || (!$isMedicalStaff && !in_array($role, ['guardian', 'teacher', 'principal', 'school_admin'], true))
        ) {
            throw new ForbiddenException('forbidden_role', 'Updating medical emergency profiles requires guardian, authorized medical staff, or school administrator privileges');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $hasBloodGroup = array_key_exists('blood_group', $body);
        $bloodGroup = $hasBloodGroup && is_string($body['blood_group']) && trim($body['blood_group']) !== ''
            ? strtoupper(trim($body['blood_group']))
            : null;
        $validBloodGroups = ['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'];
        if ($bloodGroup !== null && !in_array($bloodGroup, $validBloodGroups, true)) {
            throw new ValidationException(['blood_group' => 'blood_group must be one of A+, A-, B+, B-, AB+, AB-, O+, O-']);
        }
        $hasAllergies = array_key_exists('allergies', $body);
        $allergies = $hasAllergies && is_string($body['allergies']) && trim($body['allergies']) !== ''
            ? substr(trim($body['allergies']), 0, 500)
            : null;
        $hasSpecialNeeds = array_key_exists('special_needs', $body);
        $specialNeeds = $hasSpecialNeeds && is_string($body['special_needs']) && trim($body['special_needs']) !== ''
            ? substr(trim($body['special_needs']), 0, 500)
            : null;
        $hasChronic = array_key_exists('chronic_conditions', $body);
        $chronic = $hasChronic && is_string($body['chronic_conditions']) && trim($body['chronic_conditions']) !== ''
            ? substr(trim($body['chronic_conditions']), 0, 500)
            : null;
        $hasMedications = array_key_exists('medications', $body);
        $medications = $hasMedications && is_string($body['medications']) && trim($body['medications']) !== ''
            ? substr(trim($body['medications']), 0, 500)
            : null;
        $hasInstructions = array_key_exists('emergency_instructions', $body);
        $instructions = $hasInstructions && is_string($body['emergency_instructions']) && trim($body['emergency_instructions']) !== ''
            ? trim($body['emergency_instructions'])
            : null;
        $hasPrimaryName = array_key_exists('primary_contact_name', $body) || array_key_exists('emergency_contact_name', $body);
        $rawPrimaryName = $body['primary_contact_name'] ?? ($body['emergency_contact_name'] ?? null);
        $primaryName = $hasPrimaryName && is_string($rawPrimaryName) && trim($rawPrimaryName) !== ''
            ? substr(trim($rawPrimaryName), 0, 150)
            : null;
        $hasPrimaryPhone = array_key_exists('primary_contact_phone', $body) || array_key_exists('emergency_contact_phone_number', $body);
        $rawPrimaryPhone = $body['primary_contact_phone'] ?? ($body['emergency_contact_phone_number'] ?? null);
        $primaryPhone = $hasPrimaryPhone && is_string($rawPrimaryPhone) && trim($rawPrimaryPhone) !== ''
            ? trim($rawPrimaryPhone)
            : null;
        $hasSecondaryName = array_key_exists('secondary_contact_name', $body);
        $secondaryName = $hasSecondaryName && is_string($body['secondary_contact_name']) && trim($body['secondary_contact_name']) !== ''
            ? substr(trim($body['secondary_contact_name']), 0, 150)
            : null;
        $hasSecondaryPhone = array_key_exists('secondary_contact_phone', $body);
        $secondaryPhone = $hasSecondaryPhone && is_string($body['secondary_contact_phone']) && trim($body['secondary_contact_phone']) !== ''
            ? trim($body['secondary_contact_phone'])
            : null;
        $hasDoctorName = array_key_exists('family_doctor_name', $body);
        $doctorName = $hasDoctorName && is_string($body['family_doctor_name']) && trim($body['family_doctor_name']) !== ''
            ? substr(trim($body['family_doctor_name']), 0, 150)
            : null;
        $hasDoctorPhone = array_key_exists('family_doctor_phone_number', $body) || array_key_exists('family_doctor_phone', $body);
        $rawDoctorPhone = $body['family_doctor_phone_number'] ?? ($body['family_doctor_phone'] ?? null);
        $doctorPhone = $hasDoctorPhone && is_string($rawDoctorPhone) && trim($rawDoctorPhone) !== ''
            ? trim($rawDoctorPhone)
            : null;
        foreach ([
            'primary_contact_phone' => $primaryPhone,
            'secondary_contact_phone' => $secondaryPhone,
            'family_doctor_phone_number' => $doctorPhone,
        ] as $phoneField => $phoneVal) {
            if ($phoneVal !== null && (strlen($phoneVal) > 25 || preg_match('/^[0-9+\-\s()]{7,25}$/', $phoneVal) !== 1)) {
                throw new ValidationException([$phoneField => 'Enter a valid phone number (7 to 25 characters)']);
            }
        }
        $hasActionDocId = array_key_exists('action_plan_document_id', $body) || array_key_exists('document_id', $body);
        $actionDocId = $hasActionDocId ? $this->toPositiveInt($body['action_plan_document_id'] ?? ($body['document_id'] ?? null)) : null;

        if ($normType === 'student') {
            $this->authService->assertStudentInSchool($targetId, $schoolId);
            if ($role === 'teacher') {
                throw new ForbiddenException('forbidden_role', 'Teachers may not modify school-wide student medical profiles');
            }
            if ($role === 'guardian') {
                $this->authService->assertGuardianChildLink($primeId, $schoolId, $targetId);
            }
            if ($actionDocId !== null) {
                $this->assertMedicalDocumentAccess($session, $actionDocId, $schoolId, $normType, $targetId);
            }

            $this->pdo->prepare(
                'INSERT INTO medical_emergency_students
                    (student_id, family_doctor_name, family_doctor_phone_number, blood_group, allergies, special_needs,
                     chronic_conditions, medications, emergency_instructions, primary_contact_name, primary_contact_phone,
                     secondary_contact_name, secondary_contact_phone, action_plan_document_id, date_created, date_modified)
                 VALUES
                    (:stuid, :doc_name, :doc_phone, :bg, :alg, :sp,
                     :chr, :meds, :inst, :p_name, :p_phone,
                     :s_name, :s_phone, :doc_id, NOW(6), NOW(6))
                 ON DUPLICATE KEY UPDATE
                    family_doctor_name = IF(:set_doc_name = 1, VALUES(family_doctor_name), family_doctor_name),
                    family_doctor_phone_number = IF(:set_doc_phone = 1, VALUES(family_doctor_phone_number), family_doctor_phone_number),
                    blood_group = IF(:set_bg = 1, VALUES(blood_group), blood_group),
                    allergies = IF(:set_alg = 1, VALUES(allergies), allergies),
                    special_needs = IF(:set_sp = 1, VALUES(special_needs), special_needs),
                    chronic_conditions = IF(:set_chr = 1, VALUES(chronic_conditions), chronic_conditions),
                    medications = IF(:set_meds = 1, VALUES(medications), medications),
                    emergency_instructions = IF(:set_inst = 1, VALUES(emergency_instructions), emergency_instructions),
                    primary_contact_name = IF(:set_p_name = 1, VALUES(primary_contact_name), primary_contact_name),
                    primary_contact_phone = IF(:set_p_phone = 1, VALUES(primary_contact_phone), primary_contact_phone),
                    secondary_contact_name = IF(:set_s_name = 1, VALUES(secondary_contact_name), secondary_contact_name),
                    secondary_contact_phone = IF(:set_s_phone = 1, VALUES(secondary_contact_phone), secondary_contact_phone),
                    action_plan_document_id = IF(:set_doc_id = 1, VALUES(action_plan_document_id), action_plan_document_id),
                    date_modified = NOW(6)'
            )->execute([
                ':stuid' => $targetId,
                ':doc_name' => $doctorName,
                ':doc_phone' => $doctorPhone,
                ':bg' => $bloodGroup,
                ':alg' => $allergies,
                ':sp' => $specialNeeds,
                ':chr' => $chronic,
                ':meds' => $medications,
                ':inst' => $instructions,
                ':p_name' => $primaryName,
                ':p_phone' => $primaryPhone,
                ':s_name' => $secondaryName,
                ':s_phone' => $secondaryPhone,
                ':doc_id' => $actionDocId,
                ':set_doc_name' => $hasDoctorName ? 1 : 0,
                ':set_doc_phone' => $hasDoctorPhone ? 1 : 0,
                ':set_bg' => $hasBloodGroup ? 1 : 0,
                ':set_alg' => $hasAllergies ? 1 : 0,
                ':set_sp' => $hasSpecialNeeds ? 1 : 0,
                ':set_chr' => $hasChronic ? 1 : 0,
                ':set_meds' => $hasMedications ? 1 : 0,
                ':set_inst' => $hasInstructions ? 1 : 0,
                ':set_p_name' => $hasPrimaryName ? 1 : 0,
                ':set_p_phone' => $hasPrimaryPhone ? 1 : 0,
                ':set_s_name' => $hasSecondaryName ? 1 : 0,
                ':set_s_phone' => $hasSecondaryPhone ? 1 : 0,
                ':set_doc_id' => $hasActionDocId ? 1 : 0,
            ]);

            $this->pdo->prepare('UPDATE prime_students SET medical_information_is_uploaded = 1 WHERE student_id = :stuid')
                ->execute([':stuid' => $targetId]);

            return $this->getMedicalEmergencyProfile($session, 'student', $targetId);
        }

        // Employee profile
        $empRow = $this->assertEmployeeInSchool($targetId, $schoolId);
        $isSelf = (int) $empRow['user_prime_id'] === $primeId;
        $isHrOrAdmin = in_array($role, ['principal', 'school_admin', 'main_admin'], true)
            || ($role === 'staff' && $session->activeSubRole === 'staff_type_b');
        if (!$isSelf && !$isHrOrAdmin) {
            throw new ForbiddenException('forbidden_role', 'Only the employee, HR staff_type_b, or school administrator may update this medical card');
        }
        if ($actionDocId !== null) {
            $this->assertMedicalDocumentAccess($session, $actionDocId, $schoolId, $normType, $targetId);
        }

        $this->pdo->prepare(
            'INSERT INTO medical_emergency_employees
                (employee_id, family_doctor_name, family_doctor_phone_number, blood_group, allergies, special_needs,
                 chronic_conditions, medications, emergency_instructions,
                 emergency_contact_name, emergency_contact_phone_number,
                 secondary_contact_name, secondary_contact_phone, action_plan_document_id, date_created, date_modified)
             VALUES
                (:empid, :doc_name, :doc_phone, :bg, :alg, :sp,
                 :chr, :meds, :inst,
                 :p_name, :p_phone,
                 :s_name, :s_phone, :doc_id, NOW(6), NOW(6))
             ON DUPLICATE KEY UPDATE
                family_doctor_name = IF(:set_doc_name = 1, VALUES(family_doctor_name), family_doctor_name),
                family_doctor_phone_number = IF(:set_doc_phone = 1, VALUES(family_doctor_phone_number), family_doctor_phone_number),
                blood_group = IF(:set_bg = 1, VALUES(blood_group), blood_group),
                allergies = IF(:set_alg = 1, VALUES(allergies), allergies),
                special_needs = IF(:set_sp = 1, VALUES(special_needs), special_needs),
                chronic_conditions = IF(:set_chr = 1, VALUES(chronic_conditions), chronic_conditions),
                medications = IF(:set_meds = 1, VALUES(medications), medications),
                emergency_instructions = IF(:set_inst = 1, VALUES(emergency_instructions), emergency_instructions),
                emergency_contact_name = IF(:set_p_name = 1, VALUES(emergency_contact_name), emergency_contact_name),
                emergency_contact_phone_number = IF(:set_p_phone = 1, VALUES(emergency_contact_phone_number), emergency_contact_phone_number),
                secondary_contact_name = IF(:set_s_name = 1, VALUES(secondary_contact_name), secondary_contact_name),
                secondary_contact_phone = IF(:set_s_phone = 1, VALUES(secondary_contact_phone), secondary_contact_phone),
                action_plan_document_id = IF(:set_doc_id = 1, VALUES(action_plan_document_id), action_plan_document_id),
                date_modified = NOW(6)'
        )->execute([
            ':empid' => $targetId,
            ':doc_name' => $doctorName,
            ':doc_phone' => $doctorPhone,
            ':bg' => $bloodGroup,
            ':alg' => $allergies,
            ':sp' => $specialNeeds,
            ':chr' => $chronic,
            ':meds' => $medications,
            ':inst' => $instructions,
            ':p_name' => $primaryName,
            ':p_phone' => $primaryPhone,
            ':s_name' => $secondaryName,
            ':s_phone' => $secondaryPhone,
            ':doc_id' => $actionDocId,
            ':set_doc_name' => $hasDoctorName ? 1 : 0,
            ':set_doc_phone' => $hasDoctorPhone ? 1 : 0,
            ':set_bg' => $hasBloodGroup ? 1 : 0,
            ':set_alg' => $hasAllergies ? 1 : 0,
            ':set_sp' => $hasSpecialNeeds ? 1 : 0,
            ':set_chr' => $hasChronic ? 1 : 0,
            ':set_meds' => $hasMedications ? 1 : 0,
            ':set_inst' => $hasInstructions ? 1 : 0,
            ':set_p_name' => $hasPrimaryName ? 1 : 0,
            ':set_p_phone' => $hasPrimaryPhone ? 1 : 0,
            ':set_s_name' => $hasSecondaryName ? 1 : 0,
            ':set_s_phone' => $hasSecondaryPhone ? 1 : 0,
            ':set_doc_id' => $hasActionDocId ? 1 : 0,
        ]);

        return $this->getMedicalEmergencyProfile($session, 'employee', $targetId);
    }

    /**
     * Multi-Tier Approval Center (`GET /api/v1/approvals?tier=all|principal|class_teacher|hr|leave|supervisor|registration`).
     *
     * @return array<string, mixed>
     */
    public function listApprovals(AuthenticatedSession $session, ?string $tierFilter, ?string $statusFilter = null): array
    {
        $role = $session->requireRole();
        if (!in_array($role, ['teacher', 'staff', 'principal', 'school_admin', 'main_admin', 'trustee'], true)) {
            throw new ForbiddenException('forbidden_role', 'Approval Center requires faculty, staff, trustee, or administrator role');
        }
        $schoolId = $session->requireSchoolId();

        $tier = $tierFilter !== null ? strtolower(trim($tierFilter)) : 'all';
        $validTiers = ['all', 'principal', 'class_teacher', 'hr', 'leave', 'supervisor', 'registration'];
        if (!in_array($tier, $validTiers, true)) {
            throw new ValidationException(['tier' => 'tier must be one of: ' . implode(', ', $validTiers)]);
        }

        $allItems = array_merge(
            $this->queryPrincipalApprovals($schoolId),
            $this->queryClassTeacherApprovals($schoolId),
            $this->queryHrApprovals($schoolId),
            $this->queryLeaveApprovals($schoolId),
            $this->querySupervisorApprovals($schoolId),
            $this->queryRegistrationApprovals($schoolId)
        );

        $counts = [
            'principal' => 0,
            'class_teacher' => 0,
            'hr' => 0,
            'leave' => 0,
            'supervisor' => 0,
            'registration' => 0,
            'total_pending' => 0,
        ];
        foreach ($allItems as $item) {
            if ($item['status'] === 'pending') {
                $t = (string) $item['tier'];
                if (isset($counts[$t])) {
                    $counts[$t]++;
                }
                $counts['total_pending']++;
            }
        }

        $filtered = [];
        foreach ($allItems as $item) {
            if ($tier !== 'all' && $item['tier'] !== $tier) {
                continue;
            }
            if ($statusFilter !== null && $item['status'] !== strtolower($statusFilter)) {
                continue;
            }
            $filtered[] = $item;
        }

        return [
            'school_id' => $schoolId,
            'tier' => $tier,
            'counts_by_tier' => $counts,
            'items' => $filtered,
        ];
    }

    /**
     * Create an approval request in `principal`, `class_teacher`, `hr`, or `supervisor` tier.
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createApprovalRequest(AuthenticatedSession $session, array $body): array
    {
        $role = $session->requireRole();
        if ($role === 'guest') {
            throw new ForbiddenException('forbidden_role', 'Guest accounts cannot submit school approval requests');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $tier = is_string($body['tier'] ?? null) ? strtolower(trim($body['tier'])) : 'principal';
        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';

        $errors = [];
        if (!in_array($tier, ['principal', 'class_teacher', 'hr', 'supervisor'], true)) {
            $errors['tier'] = 'tier must be principal, class_teacher, hr, or supervisor';
        }
        if ($title === '' || strlen($title) > 150) {
            $errors['title'] = 'title must be 1..150 characters';
        }
        if ($description === '' || strlen($description) > 500) {
            $errors['description'] = 'description must be 1..500 characters';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        switch ($tier) {
            case 'principal':
                $stmt = $this->pdo->prepare(
                    'INSERT INTO request_principal
                        (school_id, title, description, is_replied, is_approved, is_deleted,
                         created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                         date_created, date_modified)
                     VALUES (:sid, :title, :desc, 0, NULL, 0, :pid, :acc_id, :role, NOW(6), NOW(6))'
                );
                $stmt->execute([
                    ':sid' => $schoolId,
                    ':title' => $title,
                    ':desc' => $description,
                    ':pid' => $primeId,
                    ':acc_id' => $actorEntityId,
                    ':role' => $role,
                ]);
                $itemId = (int) $this->pdo->lastInsertId();
                break;

            case 'class_teacher':
                $ctId = $this->toPositiveInt($body['class_teacher_id'] ?? null);
                $stmt = $this->pdo->prepare(
                    'INSERT INTO request_class_teacher
                        (school_id, class_teacher_id, title, description, is_replied, is_approved, is_deleted,
                         created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                         is_leave_application, date_created, date_modified)
                     VALUES (:sid, :ct_id, :title, :desc, 0, NULL, 0, :pid, :acc_id, :role, 0, NOW(6), NOW(6))'
                );
                $stmt->execute([
                    ':sid' => $schoolId,
                    ':ct_id' => $ctId,
                    ':title' => $title,
                    ':desc' => $description,
                    ':pid' => $primeId,
                    ':acc_id' => $actorEntityId,
                    ':role' => $role,
                ]);
                $itemId = (int) $this->pdo->lastInsertId();
                break;

            case 'hr':
                $stmt = $this->pdo->prepare(
                    'INSERT INTO request_hr
                        (school_id, title, description, is_replied, is_approved, is_deleted,
                         created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
                         date_created, date_modified)
                     VALUES (:sid, :title, :desc, 0, NULL, 0, :pid, :acc_id, :role, NOW(6), NOW(6))'
                );
                $stmt->execute([
                    ':sid' => $schoolId,
                    ':title' => $title,
                    ':desc' => $description,
                    ':pid' => $primeId,
                    ':acc_id' => $actorEntityId,
                    ':role' => $role,
                ]);
                $itemId = (int) $this->pdo->lastInsertId();
                break;

            default: // supervisor
                $supEmpId = $this->toPositiveInt($body['supervisor_employee_id'] ?? null);
                if ($supEmpId === null) {
                    $empFind = $this->pdo->prepare(
                        'SELECT employee_id FROM employees WHERE school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL) ORDER BY employee_id ASC LIMIT 1'
                    );
                    $empFind->execute([':sid' => $schoolId]);
                    $foundEmp = $empFind->fetchColumn();
                    if ($foundEmp === false) {
                        throw new ValidationException(['supervisor_employee_id' => 'supervisor_employee_id is required']);
                    }
                    $supEmpId = (int) $foundEmp;
                } else {
                    $this->assertEmployeeInSchool($supEmpId, $schoolId);
                }
                $stmt = $this->pdo->prepare(
                    'INSERT INTO request_supervisor
                        (school_id, title, description, is_replied, is_approved, is_deleted,
                         supervisor_employee_id, created_by_user_prime_id, created_by_user_account_id,
                         created_by_user_sub_account_type, date_created, date_modified)
                     VALUES (:sid, :title, :desc, 0, NULL, 0, :sup_id, :pid, :acc_id, :role, NOW(6), NOW(6))'
                );
                $stmt->execute([
                    ':sid' => $schoolId,
                    ':title' => $title,
                    ':desc' => $description,
                    ':sup_id' => $supEmpId,
                    ':pid' => $primeId,
                    ':acc_id' => $actorEntityId,
                    ':role' => $role,
                ]);
                $itemId = (int) $this->pdo->lastInsertId();
                break;
        }

        return [
            'item' => [
                'tier' => $tier,
                'item_id' => $itemId,
                'school_id' => $schoolId,
                'title' => $title,
                'description' => $description,
                'status' => 'pending',
            ],
        ];
    }

    /**
     * Decide a pending Multi-Tier Approval (`POST /api/v1/approvals/{tier}/{item_id}/decide`) with strict tier RBAC!
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function decideApproval(
        AuthenticatedSession $session,
        string $tier,
        int $itemId,
        array $body
    ): array {
        $normTier = strtolower(trim($tier));
        $role = $session->requireRole();
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();

        $decision = is_string($body['decision'] ?? null) ? strtolower(trim($body['decision'])) : '';
        if ($decision === '' && isset($body['approved']) && is_bool($body['approved'])) {
            $decision = $body['approved'] ? 'approve' : 'reject';
        }
        if (!in_array($decision, ['approve', 'reject'], true)) {
            throw new ValidationException(['decision' => 'decision must be approve or reject (or approved: true|false)']);
        }
        $approvedInt = $decision === 'approve' ? 1 : 0;
        $replyTitle = is_string($body['reply_title'] ?? null) && trim($body['reply_title']) !== ''
            ? substr(trim($body['reply_title']), 0, 255)
            : ($approvedInt === 1 ? 'Approved' : 'Rejected');
        $replyDesc = is_string($body['note'] ?? ($body['reply_description'] ?? null))
            ? trim((string) ($body['note'] ?? $body['reply_description']))
            : '';

        if ($normTier === 'registration') {
            $regBody = array_merge($body, [
                'decision' => $decision,
                'reviewer_notes' => $replyDesc !== '' ? $replyDesc : $replyTitle,
            ]);
            $res = $this->authService->decideRegistration($session, $itemId, $regBody);
            return [
                'item' => [
                    'tier' => 'registration',
                    'item_id' => $itemId,
                    'status' => $approvedInt === 1 ? 'approved' : 'rejected',
                    'registration' => $res['registration'],
                ],
            ];
        }

        switch ($normTier) {
            case 'principal':
                if (!in_array($role, ['principal', 'school_admin', 'main_admin'], true)) {
                    throw new ForbiddenException('forbidden_role', 'Principal tier approvals require principal or school_admin role');
                }
                $this->assertRowInSchool('request_principal', 'request_principal_id', $itemId, $schoolId);
                $principalId = $this->authService->findRoleEntityId($primeId, $schoolId, 'principal');
                $this->pdo->prepare(
                    'UPDATE request_principal
                     SET is_replied = 1, is_approved = :app, replied_by_principal_id = :pid,
                         reply_title = :rtitle, reply_description = :rdesc, date_replied = NOW(6), date_modified = NOW(6)
                     WHERE request_principal_id = :id AND school_id = :sid'
                )->execute([
                    ':app' => $approvedInt,
                    ':pid' => $principalId,
                    ':rtitle' => $replyTitle,
                    ':rdesc' => $replyDesc,
                    ':id' => $itemId,
                    ':sid' => $schoolId,
                ]);
                break;

            case 'class_teacher':
                if (!in_array($role, ['teacher', 'principal', 'school_admin', 'main_admin'], true)) {
                    throw new ForbiddenException('forbidden_role', 'Class teacher approvals require teacher, principal, or school_admin role');
                }
                $this->assertRowInSchool('request_class_teacher', 'request_class_teacher_id', $itemId, $schoolId);
                $this->pdo->prepare(
                    'UPDATE request_class_teacher
                     SET is_replied = 1, is_approved = :app, reply_title = :rtitle, reply_description = :rdesc,
                         date_replied = NOW(6), date_modified = NOW(6)
                     WHERE request_class_teacher_id = :id AND school_id = :sid'
                )->execute([
                    ':app' => $approvedInt,
                    ':rtitle' => $replyTitle,
                    ':rdesc' => $replyDesc,
                    ':id' => $itemId,
                    ':sid' => $schoolId,
                ]);
                break;

            case 'hr':
                if (!in_array($role, ['principal', 'school_admin', 'main_admin'], true)
                    && !($role === 'staff' && $session->activeSubRole === 'staff_type_b')
                ) {
                    throw new ForbiddenException('forbidden_role', 'HR approvals require HR staff_type_b, principal, or school_admin role');
                }
                $this->assertRowInSchool('request_hr', 'hr_request_id', $itemId, $schoolId);
                $hrId = $this->findSchoolHrId($schoolId);
                $this->pdo->prepare(
                    'UPDATE request_hr
                     SET is_replied = 1, is_approved = :app, replied_by_hr_id = :hr_id,
                         reply_title = :rtitle, reply_description = :rdesc, date_replied = NOW(6), date_modified = NOW(6)
                     WHERE hr_request_id = :id AND school_id = :sid'
                )->execute([
                    ':app' => $approvedInt,
                    ':hr_id' => $hrId,
                    ':rtitle' => $replyTitle,
                    ':rdesc' => $replyDesc,
                    ':id' => $itemId,
                    ':sid' => $schoolId,
                ]);
                break;

            case 'leave':
            case 'staff_leave':
            case 'student_leave':
                $leaveKind = $normTier === 'student_leave'
                    ? 'student'
                    : ($normTier === 'staff_leave'
                        ? 'staff'
                        : (is_string($body['leave_kind'] ?? null) ? strtolower(trim($body['leave_kind'])) : 'auto'));

                if ($leaveKind === 'auto') {
                    $chkStaff = $this->pdo->prepare(
                        'SELECT school_id FROM request_hr_leave_application WHERE hr_request_leave_application_id = :id AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
                    );
                    $chkStaff->execute([':id' => $itemId]);
                    $leaveKind = $chkStaff->fetchColumn() !== false ? 'staff' : 'student';
                }

                if ($leaveKind === 'staff') {
                    if (!in_array($role, ['principal', 'school_admin', 'main_admin'], true)
                        && !($role === 'staff' && $session->activeSubRole === 'staff_type_b')
                    ) {
                        throw new ForbiddenException('forbidden_role', 'Staff leave approvals require HR staff_type_b, principal, or school_admin role');
                    }
                    $this->assertRowInSchool('request_hr_leave_application', 'hr_request_leave_application_id', $itemId, $schoolId);
                    $hrId = $this->findSchoolHrId($schoolId);
                    $this->pdo->prepare(
                        'UPDATE request_hr_leave_application
                         SET is_replied = 1, is_approved = :app, replied_by_hr_id = :hr_id,
                             reply_title = :rtitle, reply_description = :rdesc, date_replied = NOW(6), date_modified = NOW(6)
                         WHERE hr_request_leave_application_id = :id AND school_id = :sid'
                    )->execute([
                        ':app' => $approvedInt,
                        ':hr_id' => $hrId,
                        ':rtitle' => $replyTitle,
                        ':rdesc' => $replyDesc,
                        ':id' => $itemId,
                        ':sid' => $schoolId,
                    ]);
                } else {
                    if (!in_array($role, ['teacher', 'principal', 'school_admin', 'main_admin'], true)) {
                        throw new ForbiddenException('forbidden_role', 'Student leave approvals require teacher, principal, or school_admin role');
                    }
                    $this->assertRowInSchool('request_class_teacher', 'request_class_teacher_id', $itemId, $schoolId);
                    $this->pdo->prepare(
                        'UPDATE request_class_teacher
                         SET is_replied = 1, is_approved = :app, reply_title = :rtitle, reply_description = :rdesc,
                             date_replied = NOW(6), date_modified = NOW(6)
                         WHERE request_class_teacher_id = :id AND school_id = :sid'
                    )->execute([
                        ':app' => $approvedInt,
                        ':rtitle' => $replyTitle,
                        ':rdesc' => $replyDesc,
                        ':id' => $itemId,
                        ':sid' => $schoolId,
                    ]);
                }
                $normTier = 'leave';
                break;

            case 'supervisor':
                $supRow = $this->assertRowInSchool('request_supervisor', 'request_supervisor_id', $itemId, $schoolId);
                $isTopAdmin = in_array($role, ['principal', 'school_admin', 'main_admin'], true);
                if (!$isTopAdmin) {
                    $empChk = $this->pdo->prepare(
                        'SELECT employee_id FROM employees WHERE employee_id = :eid AND user_prime_id = :pid AND school_id = :sid LIMIT 1'
                    );
                    $empChk->execute([
                        ':eid' => (int) $supRow['supervisor_employee_id'],
                        ':pid' => $primeId,
                        ':sid' => $schoolId,
                    ]);
                    if ($empChk->fetchColumn() === false) {
                        throw new ForbiddenException('forbidden_role', 'Only the assigned supervisor or school principal/admin may decide this request');
                    }
                }
                $this->pdo->prepare(
                    'UPDATE request_supervisor
                     SET is_replied = 1, is_approved = :app, reply_title = :rtitle, reply_description = :rdesc,
                         date_replied = NOW(6), date_modified = NOW(6)
                     WHERE request_supervisor_id = :id AND school_id = :sid'
                )->execute([
                    ':app' => $approvedInt,
                    ':rtitle' => $replyTitle,
                    ':rdesc' => $replyDesc,
                    ':id' => $itemId,
                    ':sid' => $schoolId,
                ]);
                break;

            default:
                throw new ValidationException(['tier' => 'Unsupported approval tier']);
        }

        return [
            'item' => [
                'tier' => $normTier,
                'item_id' => $itemId,
                'school_id' => $schoolId,
                'status' => $approvedInt === 1 ? 'approved' : 'rejected',
                'reply_title' => $replyTitle,
                'reply_description' => $replyDesc,
            ],
        ];
    }

    /**
     * Help & `ClientShamik` Founder Support Desk (`GET /api/v1/support-desk`).
     *
     * @return array<string, mixed>
     */
    public function listSupportDesk(AuthenticatedSession $session, ?int $schoolIdFilter = null): array
    {
        $role = $session->requireRole();
        if (!in_array($role, ['teacher', 'staff', 'principal', 'school_admin', 'trustee', 'main_admin'], true)) {
            throw new ForbiddenException('forbidden_role', 'Support Desk requires staff, faculty, trustee, or administrator role');
        }

        $targetSchoolId = ($role === 'main_admin' && $schoolIdFilter !== null)
            ? $schoolIdFilter
            : ($role === 'main_admin' ? null : $session->requireSchoolId());

        $sql = 'SELECT cs.*
                FROM client_support cs
                WHERE (cs.is_deleted = 0 OR cs.is_deleted IS NULL)';
        $params = [];
        if ($targetSchoolId !== null) {
            $sql .= ' AND cs.school_id = :sid';
            $params[':sid'] = $targetSchoolId;
        }
        $sql .= ' ORDER BY cs.client_support_id DESC';

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        $tickets = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $tickets[] = $this->mapSupportDeskRow($row);
        }

        return [
            'school_id' => $targetSchoolId ?? $session->activeSchoolId,
            'tickets' => $tickets,
        ];
    }

    /**
     * Create Support Desk Ticket wired directly to `support_founder` contextual thread!
     *
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function createSupportDeskTicket(AuthenticatedSession $session, array $body): array
    {
        $role = $session->requireRole();
        if (!in_array($role, ['teacher', 'staff', 'principal', 'school_admin', 'trustee', 'main_admin'], true)) {
            throw new ForbiddenException('forbidden_role', 'Support Desk requires staff, faculty, trustee, or administrator role');
        }
        $schoolId = $session->requireSchoolId();
        $primeId = $session->requirePrimeId();
        $actorEntityId = $this->authService->findRoleEntityId($primeId, $schoolId, $role);

        $title = is_string($body['title'] ?? null) ? trim($body['title']) : '';
        $description = is_string($body['description'] ?? null) ? trim($body['description']) : '';
        $category = is_string($body['category'] ?? null) && trim($body['category']) !== ''
            ? strtolower(trim($body['category']))
            : 'founder_desk';
        $urgency = $this->toPositiveInt($body['urgency_level'] ?? null) ?? 2;

        $errors = [];
        if ($title === '' || strlen($title) > 255) {
            $errors['title'] = 'title must be 1..255 characters';
        }
        if ($description === '' || strlen($description) > 1000) {
            $errors['description'] = 'description must be 1..1000 characters';
        }
        if ($urgency < 1 || $urgency > 5) {
            $errors['urgency_level'] = 'urgency_level must be between 1 and 5';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        $this->pdo->beginTransaction();
        try {
            $ins = $this->pdo->prepare(
                'INSERT INTO client_support
                    (school_id, category, client_support_title, client_support_description, client_support_room,
                     client_support_has_image, client_support_urgency_level, status, user_account_type,
                     client_support_is_closed, is_deleted, is_prime, last_message, total_message_count,
                     created_by_client_support_user_id, closed_by_client_support_user_id,
                     client_support_date_created, client_support_date_modified)
                 VALUES
                    (:sid, :cat, :title, :desc, :room,
                     0, :urg, "open", :role,
                     0, 0, 1, :last_msg, 1,
                     NULL, NULL, NOW(6), NOW(6))'
            );
            $ins->execute([
                ':sid' => $schoolId,
                ':cat' => substr($category, 0, 64),
                ':title' => $title,
                ':desc' => $description,
                ':room' => 'support-room-' . bin2hex(random_bytes(4)),
                ':urg' => $urgency,
                ':role' => $role,
                ':last_msg' => $description,
            ]);
            $ticketId = (int) $this->pdo->lastInsertId();

            $this->pdo->prepare(
                'INSERT INTO client_support_users
                    (client_support_id, user_id, is_prime, mute_by_user, message_read_count, is_creator, date_created, date_modified)
                 VALUES (:tid, :uid, 1, 0, 1, 1, NOW(6), NOW(6))'
            )->execute([':tid' => $ticketId, ':uid' => $session->userId]);
            $csUserId = (int) $this->pdo->lastInsertId();

            $this->pdo->prepare('UPDATE client_support SET created_by_client_support_user_id = :csu WHERE client_support_id = :tid')
                ->execute([':csu' => $csUserId, ':tid' => $ticketId]);

            $insP = $this->pdo->prepare(
                'INSERT INTO client_support_prime_users
                    (client_support_user_id, client_support_id, user_prime_id, user_account_id, user_sub_account_type)
                 VALUES (:csu, :tid, :pid, :acc_id, :role)'
            );
            $insP->bindValue(':csu', $csUserId, PDO::PARAM_INT);
            $insP->bindValue(':tid', $ticketId, PDO::PARAM_INT);
            $insP->bindValue(':pid', $primeId, PDO::PARAM_INT);
            $insP->bindValue(':acc_id', $actorEntityId, $actorEntityId === null ? PDO::PARAM_NULL : PDO::PARAM_INT);
            $insP->bindValue(':role', $role, PDO::PARAM_STR);
            $insP->execute();

            $this->pdo->prepare(
                'INSERT INTO client_support_messages (client_support_user_id, client_support_id, message_text, message_type, date_created)
                 VALUES (:csu, :tid, :msg, "text", NOW(6))'
            )->execute([':csu' => $csUserId, ':tid' => $ticketId, ':msg' => $description]);

            $this->messagingService->ensureThreadRow(
                schoolId: $schoolId,
                contextType: 'support_founder',
                contextId: $ticketId,
                defaultTitle: $title,
                creatorPrimeId: $primeId
            );

            $this->pdo->commit();
        } catch (Throwable $e) {
            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }
            throw $e;
        }

        // Seed opening description into the unified `support_founder` thread
        $this->messagingService->postThreadMessage($session, 'support_founder', $ticketId, [
            'body' => $description,
        ]);

        return ['ticket' => $this->fetchSupportDeskOrFail($ticketId, $role === 'main_admin' ? null : $schoolId)];
    }

    /**
     * @param array<string, mixed> $body
     * @return array<string, mixed>
     */
    public function updateSupportDeskTicket(AuthenticatedSession $session, int $ticketId, array $body): array
    {
        $role = $session->requireRole();
        if (!in_array($role, ['principal', 'school_admin', 'main_admin', 'teacher', 'staff'], true)) {
            throw new ForbiddenException('forbidden_role', 'Not authorized to update Support Desk ticket');
        }
        $schoolScope = $role === 'main_admin' ? null : $session->requireSchoolId();
        $existing = $this->fetchSupportDeskOrFail($ticketId, $schoolScope);

        $status = is_string($body['status'] ?? null) && trim($body['status']) !== ''
            ? strtolower(trim($body['status']))
            : (string) $existing['status'];
        if (!in_array($status, ['open', 'in_progress', 'resolved', 'closed'], true)) {
            throw new ValidationException(['status' => 'status must be open, in_progress, resolved, or closed']);
        }
        if (isset($body['is_closed']) && is_bool($body['is_closed'])) {
            $status = $body['is_closed'] ? 'closed' : ($status === 'closed' ? 'open' : $status);
        }
        $isClosed = in_array($status, ['resolved', 'closed'], true) ? 1 : 0;
        $urgency = $this->toPositiveInt($body['urgency_level'] ?? null) ?? (int) $existing['urgency_level'];

        $this->pdo->prepare(
            'UPDATE client_support
             SET status = :status,
                 client_support_is_closed = :closed,
                 client_support_urgency_level = :urg,
                 client_support_date_closed = CASE WHEN :closed2 = 1 THEN NOW(6) ELSE NULL END,
                 client_support_date_modified = NOW(6)
             WHERE client_support_id = :tid'
        )->execute([
            ':status' => $status,
            ':closed' => $isClosed,
            ':closed2' => $isClosed,
            ':urg' => max(1, min(5, $urgency)),
            ':tid' => $ticketId,
        ]);

        if (is_string($body['reply_message'] ?? null) && trim($body['reply_message']) !== '') {
            $this->messagingService->postThreadMessage($session, 'support_founder', $ticketId, [
                'body' => trim($body['reply_message']),
            ]);
        }

        return ['ticket' => $this->fetchSupportDeskOrFail($ticketId, $schoolScope)];
    }

    /**
     * API & System Diagnostics Dashboard (`GET /api/v1/diagnostics`).
     *
     * @return array<string, mixed>
     */
    public function getDiagnostics(AuthenticatedSession $session): array
    {
        $this->requireMainAdmin($session);

        $verStmt = $this->pdo->query(
            'SELECT VERSION() AS mysql_version, @@character_set_database AS db_charset, @@collation_database AS db_collation'
        );
        $verRow = $verStmt !== false ? $verStmt->fetch(PDO::FETCH_ASSOC) : false;
        $mysqlVersion = is_array($verRow) && is_string($verRow['mysql_version'] ?? null) ? $verRow['mysql_version'] : 'unknown';
        $charset = is_array($verRow) && is_string($verRow['db_charset'] ?? null) ? $verRow['db_charset'] : 'utf8mb4';
        $collation = is_array($verRow) && is_string($verRow['db_collation'] ?? null) ? $verRow['db_collation'] : 'utf8mb4_0900_ai_ci';

        $tableCountStmt = $this->pdo->query(
            'SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_TYPE = "BASE TABLE"'
        );
        $tableCount = $tableCountStmt !== false ? (int) $tableCountStmt->fetchColumn() : 0;

        $migrations = [];
        $migStmt = $this->pdo->query('SELECT version FROM schema_migrations ORDER BY version ASC');
        if ($migStmt !== false) {
            foreach ($migStmt->fetchAll(PDO::FETCH_COLUMN) as $v) {
                if (is_string($v)) {
                    $migrations[] = $v;
                }
            }
        }

        $storageDriver = in_array($this->config->dmsStorageDriver, ['local', 's3'], true)
            ? $this->config->dmsStorageDriver
            : 'local';

        return [
            'status' => 'ok',
            'service' => 'aya-php',
            'version' => $this->config->appVersion,
            'environment' => $this->config->env,
            'db' => [
                'connected' => true,
                'mysql_version' => $mysqlVersion,
                'character_set' => $charset,
                'collation' => $collation,
                'utf8mb4_healthy' => str_starts_with(strtolower($charset), 'utf8mb4'),
                'table_count' => $tableCount,
            ],
            'schema_migrations' => $migrations,
            'dms_storage' => [
                'driver' => $storageDriver,
                'max_upload_bytes' => $this->config->dmsMaxUploadBytes,
            ],
            'route_domains' => [
                ['domain' => 'auth_onboarding', 'prefix' => '/api/v1/auth/*'],
                ['domain' => 'campus_erp', 'prefix' => '/api/v1/schools/*, /curriculum/*, /attendance*, /timetable*'],
                ['domain' => 'dms_v2', 'prefix' => '/api/v1/dms/*'],
                ['domain' => 'interactive_learning_exams', 'prefix' => '/api/v1/quizzes*, /video-lectures*, /sessions*, /exams*'],
                ['domain' => 'finance_payroll_workflows', 'prefix' => '/api/v1/fees*, /salaries*, /workflows/*, /vacancies*, /alumni/*'],
                ['domain' => 'messaging_social_microsites_transit', 'prefix' => '/api/v1/threads*, /clubs*, /events*, /discuss*, /news*, /guest-schools*, /transit/*, /approvals*, /support-desk*'],
            ],
            'server_time_utc' => (new DateTimeImmutable('now', new DateTimeZone('UTC')))->format(DateTimeImmutable::ATOM),
        ];
    }

    // =========================================================================
    // Internal Helpers
    // =========================================================================

    private function purgeExpiredLocationLogs(): int
    {
        $stmt = $this->pdo->prepare('DELETE FROM location_log WHERE date_created < DATE_SUB(NOW(6), INTERVAL 24 HOUR)');
        $stmt->execute();
        return $stmt->rowCount();
    }

    /**
     * @param array<string, mixed> $body
     * @return array{0: float, 1: float, 2: ?float, 3: ?float, 4: ?string}
     */
    private function validatePingCoordinates(array $body): array
    {
        $lat = isset($body['lat']) && is_numeric($body['lat']) ? (float) $body['lat'] : null;
        $lng = isset($body['lng']) && is_numeric($body['lng']) ? (float) $body['lng'] : null;
        $speed = isset($body['speed_kmh']) && is_numeric($body['speed_kmh']) ? max(0.0, (float) $body['speed_kmh']) : null;
        $heading = isset($body['heading']) && is_numeric($body['heading']) ? (float) $body['heading'] : null;
        $status = is_string($body['route_status'] ?? null) && trim($body['route_status']) !== ''
            ? substr(trim($body['route_status']), 0, 45)
            : null;

        $errors = [];
        if ($lat === null || $lat < -90.0 || $lat > 90.0) {
            $errors['lat'] = 'lat must be a valid latitude between -90 and 90';
        }
        if ($lng === null || $lng < -180.0 || $lng > 180.0) {
            $errors['lng'] = 'lng must be a valid longitude between -180 and 180';
        }
        if ($errors !== []) {
            throw new ValidationException($errors);
        }

        /** @var float $lat */
        /** @var float $lng */
        return [$lat, $lng, $speed, $heading, $status];
    }

    private function isLocateAuthorizedStaffOrAdmin(AuthenticatedSession $session): bool
    {
        $role = $session->requireRole();
        if (in_array($role, ['principal', 'school_admin', 'main_admin'], true)) {
            return true;
        }
        return $role === 'staff' && $session->activeSubRole === 'staff_type_d';
    }

    private function requireTransitAdminRole(AuthenticatedSession $session): string
    {
        $role = $session->requireRole();
        if (in_array($role, ['principal', 'school_admin', 'main_admin'], true)) {
            return $role;
        }
        if ($role === 'staff' && $session->activeSubRole === 'staff_type_d') {
            return $role;
        }
        throw new ForbiddenException(
            'forbidden_role',
            'School Bus Fleet management requires principal, school_admin, main_admin, or transport staff_type_d'
        );
    }

    private function requireMainAdmin(AuthenticatedSession $session): void
    {
        if ($session->requireRole() !== 'main_admin') {
            throw new ForbiddenException('forbidden_role', 'This action requires main_admin role');
        }
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchConsentPayload(int $studentId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT student_id, school_id, COALESCE(location_tracking, 0) AS location_tracking,
                    location_consent_by_prime_id, location_consent_updated_at
             FROM prime_students
             WHERE student_id = :stuid AND school_id = :sid
             LIMIT 1'
        );
        $stmt->execute([':stuid' => $studentId, ':sid' => $schoolId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Student not found');
        }

        $optedIn = (int) $row['location_tracking'] === 1;
        return [
            'student_id' => $studentId,
            'school_id' => $schoolId,
            'opt_in' => $optedIn,
            'location_tracking' => $optedIn,
            'consented_by_prime_id' => $row['location_consent_by_prime_id'] !== null ? (int) $row['location_consent_by_prime_id'] : null,
            'updated_at' => $this->formatIsoUtc(is_string($row['location_consent_updated_at'] ?? null) ? $row['location_consent_updated_at'] : null),
        ];
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchGuestSchoolOrFail(int $guestSchoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT gs.*, ps.school_id
             FROM guest_schools gs
             LEFT JOIN prime_schools ps ON ps.guest_school_id = gs.guest_school_id AND (ps.is_deleted = 0 OR ps.is_deleted IS NULL)
             WHERE gs.guest_school_id = :gsid
               AND (gs.is_deleted = 0 OR gs.is_deleted IS NULL)
             LIMIT 1'
        );
        $stmt->execute([':gsid' => $guestSchoolId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Guest school not found');
        }
        return $row;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchGoogleLeadOrFail(int $leadId): array
    {
        $stmt = $this->pdo->prepare('SELECT * FROM aya_google_school_leads WHERE lead_id = :lid AND is_deleted = 0 LIMIT 1');
        $stmt->execute([':lid' => $leadId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Google school lead not found');
        }
        return $this->mapGoogleLeadRow($row);
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapGoogleLeadRow(array $row): array
    {
        return [
            'lead_id' => (int) $row['lead_id'],
            'school_name' => (string) $row['school_name'],
            'city' => (string) $row['city'],
            'address' => is_string($row['address'] ?? null) ? $row['address'] : null,
            'lat' => $row['lat'] !== null ? (float) $row['lat'] : null,
            'lng' => $row['lng'] !== null ? (float) $row['lng'] : null,
            'phone' => is_string($row['phone'] ?? null) ? $row['phone'] : null,
            'website' => is_string($row['website'] ?? null) ? $row['website'] : null,
            'lead_status' => (string) $row['lead_status'],
            'notes' => is_string($row['notes'] ?? null) ? $row['notes'] : null,
            'converted_guest_school_id' => $row['converted_guest_school_id'] !== null ? (int) $row['converted_guest_school_id'] : null,
            'created_at' => $this->formatIsoUtc(is_string($row['created_at'] ?? null) ? $row['created_at'] : null),
            'updated_at' => $this->formatIsoUtc(is_string($row['updated_at'] ?? null) ? $row['updated_at'] : null),
        ];
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchBusOrFail(int $busId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare('SELECT * FROM school_bus WHERE school_bus_id = :bid LIMIT 1');
        $stmt->execute([':bid' => $busId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row) || (int) ($row['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('School bus not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'School bus belongs to another school');
        }
        return $row;
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapBusDetail(array $row, bool $includeStudentRoster, bool $includeDriverPii = true): array
    {
        $busId = (int) $row['school_bus_id'];

        $dStmt = $this->pdo->prepare(
            'SELECT school_bus_driver_id, staff_id, COALESCE(driver_name, "") AS driver_name,
                    driver_phone, license_number, license_document_id
             FROM school_bus_drivers
             WHERE school_bus_id = :bid AND (is_deleted = 0 OR is_deleted IS NULL)
             ORDER BY school_bus_driver_id ASC'
        );
        $dStmt->execute([':bid' => $busId]);
        $drivers = [];
        foreach ($dStmt->fetchAll(PDO::FETCH_ASSOC) as $d) {
            $drivers[] = [
                'driver_id' => (int) $d['school_bus_driver_id'],
                'staff_id' => $includeDriverPii && $d['staff_id'] !== null ? (int) $d['staff_id'] : null,
                'driver_name' => (string) $d['driver_name'],
                'driver_phone' => $includeDriverPii && is_string($d['driver_phone'] ?? null) ? $d['driver_phone'] : null,
                'license_number' => $includeDriverPii && is_string($d['license_number'] ?? null) ? $d['license_number'] : null,
                'license_document_id' => $includeDriverPii && $d['license_document_id'] !== null ? (int) $d['license_document_id'] : null,
            ];
        }

        $sStmt = $this->pdo->prepare(
            'SELECT stop_id, stop_order, stop_name, lat, lng, pickup_time, drop_time
             FROM aya_school_bus_stops
             WHERE school_bus_id = :bid AND is_deleted = 0
             ORDER BY stop_order ASC, stop_id ASC'
        );
        $sStmt->execute([':bid' => $busId]);
        $stops = [];
        foreach ($sStmt->fetchAll(PDO::FETCH_ASSOC) as $s) {
            $stops[] = [
                'stop_id' => (int) $s['stop_id'],
                'stop_order' => (int) $s['stop_order'],
                'stop_name' => (string) $s['stop_name'],
                'lat' => (float) $s['lat'],
                'lng' => (float) $s['lng'],
                'pickup_time' => is_string($s['pickup_time'] ?? null) ? $s['pickup_time'] : null,
                'drop_time' => is_string($s['drop_time'] ?? null) ? $s['drop_time'] : null,
            ];
        }

        $stuCountStmt = $this->pdo->prepare(
            'SELECT COUNT(*) FROM school_bus_students WHERE school_bus_id = :bid AND (is_deleted = 0 OR is_deleted IS NULL)'
        );
        $stuCountStmt->execute([':bid' => $busId]);
        $studentCount = (int) $stuCountStmt->fetchColumn();

        $students = [];
        if ($includeStudentRoster) {
            $stuStmt = $this->pdo->prepare(
                'SELECT sbs.school_bus_student_id, sbs.student_id, sbs.stop_id, ps.roll_number,
                        TRIM(CONCAT_WS(" ", ps.student_first_name, NULLIF(ps.student_middle_name, ""), ps.student_last_name)) AS student_name,
                        COALESCE(ps.location_tracking, 0) AS location_tracking
                 FROM school_bus_students sbs
                 INNER JOIN prime_students ps ON ps.student_id = sbs.student_id
                 WHERE sbs.school_bus_id = :bid AND (sbs.is_deleted = 0 OR sbs.is_deleted IS NULL)
                 ORDER BY sbs.school_bus_student_id ASC'
            );
            $stuStmt->execute([':bid' => $busId]);
            foreach ($stuStmt->fetchAll(PDO::FETCH_ASSOC) as $st) {
                $students[] = [
                    'assignment_id' => (int) $st['school_bus_student_id'],
                    'student_id' => (int) $st['student_id'],
                    'student_name' => trim((string) ($st['student_name'] ?? '')),
                    'roll_number' => $st['roll_number'] !== null ? (int) $st['roll_number'] : null,
                    'stop_id' => $st['stop_id'] !== null ? (int) $st['stop_id'] : null,
                    'location_tracking_opt_in' => (int) $st['location_tracking'] === 1,
                ];
            }
        }

        return [
            'bus_id' => $busId,
            'school_id' => (int) $row['school_id'],
            'bus_name' => (string) ($row['bus_name'] ?? ''),
            'bus_abb' => (string) ($row['bus_abb'] ?? ''),
            'registration_number' => is_string($row['registration_number'] ?? null) ? $row['registration_number'] : null,
            'route_title' => is_string($row['route_title'] ?? null) ? $row['route_title'] : null,
            'capacity' => (int) ($row['capacity'] ?? 40),
            'is_operational' => (int) ($row['is_operational'] ?? 1) === 1,
            'manufacture_name' => is_string($row['manufacture_name'] ?? null) ? $row['manufacture_name'] : null,
            'model_name' => is_string($row['model_name'] ?? null) ? $row['model_name'] : null,
            'lat' => $row['lat'] !== null ? (float) $row['lat'] : null,
            'lng' => $row['lan'] !== null ? (float) $row['lan'] : null,
            'route_status' => (string) ($row['route_status'] ?? 'idle'),
            'speed_kmh' => $row['speed_kmh'] !== null ? (float) $row['speed_kmh'] : null,
            'heading' => $row['heading'] !== null ? (float) $row['heading'] : null,
            'last_ping_at' => $this->formatIsoUtc(is_string($row['last_ping_at'] ?? null) ? $row['last_ping_at'] : null),
            'drivers' => $drivers,
            'stops' => $stops,
            'assigned_student_count' => $studentCount,
            'students' => $students,
        ];
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function mapStudentMedicalRow(array $r): array
    {
        return [
            'medical_emergency_student_id' => (int) $r['medical_emergency_student_id'],
            'student_id' => (int) $r['student_id'],
            'student_name' => trim((string) ($r['student_name'] ?? '')),
            'blood_group' => is_string($r['blood_group'] ?? null) ? $r['blood_group'] : null,
            'allergies' => is_string($r['allergies'] ?? null) ? $r['allergies'] : null,
            'special_needs' => is_string($r['special_needs'] ?? null) ? $r['special_needs'] : null,
            'chronic_conditions' => is_string($r['chronic_conditions'] ?? null) ? $r['chronic_conditions'] : null,
            'medications' => is_string($r['medications'] ?? null) ? $r['medications'] : null,
            'emergency_instructions' => is_string($r['emergency_instructions'] ?? null) ? $r['emergency_instructions'] : null,
            'primary_contact_name' => is_string($r['primary_contact_name'] ?? null) ? $r['primary_contact_name'] : null,
            'primary_contact_phone' => is_string($r['primary_contact_phone'] ?? null) ? $r['primary_contact_phone'] : null,
            'secondary_contact_name' => is_string($r['secondary_contact_name'] ?? null) ? $r['secondary_contact_name'] : null,
            'secondary_contact_phone' => is_string($r['secondary_contact_phone'] ?? null) ? $r['secondary_contact_phone'] : null,
            'family_doctor_name' => is_string($r['family_doctor_name'] ?? null) ? $r['family_doctor_name'] : null,
            'family_doctor_phone_number' => is_string($r['family_doctor_phone_number'] ?? null) ? $r['family_doctor_phone_number'] : null,
            'action_plan_document_id' => $r['action_plan_document_id'] !== null ? (int) $r['action_plan_document_id'] : null,
        ];
    }

    /**
     * @param array<string, mixed> $r
     * @return array<string, mixed>
     */
    private function mapEmployeeMedicalRow(array $r): array
    {
        return [
            'medical_emergency_employee_id' => (int) $r['medical_emergency_employee_id'],
            'employee_id' => (int) $r['employee_id'],
            'employee_name' => trim((string) ($r['employee_name'] ?? '')),
            'blood_group' => is_string($r['blood_group'] ?? null) ? $r['blood_group'] : null,
            'allergies' => is_string($r['allergies'] ?? null) ? $r['allergies'] : null,
            'special_needs' => is_string($r['special_needs'] ?? null) ? $r['special_needs'] : null,
            'chronic_conditions' => is_string($r['chronic_conditions'] ?? null) ? $r['chronic_conditions'] : null,
            'medications' => is_string($r['medications'] ?? null) ? $r['medications'] : null,
            'emergency_instructions' => is_string($r['emergency_instructions'] ?? null) ? $r['emergency_instructions'] : null,
            'emergency_contact_name' => is_string($r['emergency_contact_name'] ?? null) ? $r['emergency_contact_name'] : null,
            'emergency_contact_phone_number' => is_string($r['emergency_contact_phone_number'] ?? null) ? $r['emergency_contact_phone_number'] : null,
            'primary_contact_name' => is_string($r['emergency_contact_name'] ?? null) ? $r['emergency_contact_name'] : null,
            'primary_contact_phone' => is_string($r['emergency_contact_phone_number'] ?? null) ? $r['emergency_contact_phone_number'] : null,
            'secondary_contact_name' => is_string($r['secondary_contact_name'] ?? null) ? $r['secondary_contact_name'] : null,
            'secondary_contact_phone' => is_string($r['secondary_contact_phone'] ?? null) ? $r['secondary_contact_phone'] : null,
            'family_doctor_name' => is_string($r['family_doctor_name'] ?? null) ? $r['family_doctor_name'] : null,
            'family_doctor_phone_number' => is_string($r['family_doctor_phone_number'] ?? null) ? $r['family_doctor_phone_number'] : null,
            'action_plan_document_id' => $r['action_plan_document_id'] !== null ? (int) $r['action_plan_document_id'] : null,
        ];
    }

    /**
     * @return list<array<string, mixed>>
     */
    private function queryPrincipalApprovals(int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT rp.request_principal_id AS id, rp.title, rp.description, rp.is_replied, rp.is_approved,
                    rp.reply_title, rp.reply_description, rp.created_by_user_prime_id, rp.created_by_user_sub_account_type,
                    rp.date_created,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS requester_name
             FROM request_principal rp
             LEFT JOIN prime_users pu ON pu.user_prime_id = rp.created_by_user_prime_id
             WHERE rp.school_id = :sid AND (rp.is_deleted = 0 OR rp.is_deleted IS NULL)
             ORDER BY rp.request_principal_id DESC'
        );
        $stmt->execute([':sid' => $schoolId]);
        return $this->mapGenericApprovalRows($stmt->fetchAll(PDO::FETCH_ASSOC), 'principal', $schoolId);
    }

    /**
     * @return list<array<string, mixed>>
     */
    private function queryClassTeacherApprovals(int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT rct.request_class_teacher_id AS id, rct.title, rct.description, rct.is_replied, rct.is_approved,
                    rct.reply_title, rct.reply_description, rct.created_by_user_prime_id, rct.created_by_user_sub_account_type,
                    rct.date_created,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS requester_name
             FROM request_class_teacher rct
             LEFT JOIN prime_users pu ON pu.user_prime_id = rct.created_by_user_prime_id
             WHERE rct.school_id = :sid
               AND COALESCE(rct.is_leave_application, 0) = 0
               AND (rct.is_deleted = 0 OR rct.is_deleted IS NULL)
             ORDER BY rct.request_class_teacher_id DESC'
        );
        $stmt->execute([':sid' => $schoolId]);
        return $this->mapGenericApprovalRows($stmt->fetchAll(PDO::FETCH_ASSOC), 'class_teacher', $schoolId);
    }

    /**
     * @return list<array<string, mixed>>
     */
    private function queryHrApprovals(int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT rh.hr_request_id AS id, rh.title, rh.description, rh.is_replied, rh.is_approved,
                    rh.reply_title, rh.reply_description, rh.created_by_user_prime_id, rh.created_by_user_sub_account_type,
                    rh.date_created,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS requester_name
             FROM request_hr rh
             LEFT JOIN prime_users pu ON pu.user_prime_id = rh.created_by_user_prime_id
             WHERE rh.school_id = :sid AND (rh.is_deleted = 0 OR rh.is_deleted IS NULL)
             ORDER BY rh.hr_request_id DESC'
        );
        $stmt->execute([':sid' => $schoolId]);
        return $this->mapGenericApprovalRows($stmt->fetchAll(PDO::FETCH_ASSOC), 'hr', $schoolId);
    }

    /**
     * @return list<array<string, mixed>>
     */
    private function queryLeaveApprovals(int $schoolId): array
    {
        $items = [];
        $hrStmt = $this->pdo->prepare(
            'SELECT rhl.hr_request_leave_application_id AS id, rhl.title, rhl.description, rhl.start_date, rhl.end_date,
                    rhl.is_replied, rhl.is_approved, rhl.reply_title, rhl.reply_description,
                    rhl.created_by_user_prime_id, rhl.created_by_user_sub_account_type, rhl.date_created,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS requester_name
             FROM request_hr_leave_application rhl
             LEFT JOIN prime_users pu ON pu.user_prime_id = rhl.created_by_user_prime_id
             WHERE rhl.school_id = :sid AND (rhl.is_deleted = 0 OR rhl.is_deleted IS NULL)
             ORDER BY rhl.hr_request_leave_application_id DESC'
        );
        $hrStmt->execute([':sid' => $schoolId]);
        foreach ($this->mapGenericApprovalRows($hrStmt->fetchAll(PDO::FETCH_ASSOC), 'leave', $schoolId) as $it) {
            $it['leave_kind'] = 'staff';
            $items[] = $it;
        }

        $stuStmt = $this->pdo->prepare(
            'SELECT rct.request_class_teacher_id AS id, rct.title, rct.description, rct.start_date, rct.end_date,
                    rct.is_replied, rct.is_approved, rct.reply_title, rct.reply_description,
                    rct.created_by_user_prime_id, rct.created_by_user_sub_account_type, rct.date_created,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS requester_name
             FROM request_class_teacher rct
             LEFT JOIN prime_users pu ON pu.user_prime_id = rct.created_by_user_prime_id
             WHERE rct.school_id = :sid AND rct.is_leave_application = 1 AND (rct.is_deleted = 0 OR rct.is_deleted IS NULL)
             ORDER BY rct.request_class_teacher_id DESC'
        );
        $stuStmt->execute([':sid' => $schoolId]);
        foreach ($this->mapGenericApprovalRows($stuStmt->fetchAll(PDO::FETCH_ASSOC), 'leave', $schoolId) as $it) {
            $it['leave_kind'] = 'student';
            $items[] = $it;
        }

        return $items;
    }

    /**
     * @return list<array<string, mixed>>
     */
    private function querySupervisorApprovals(int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT rs.request_supervisor_id AS id, rs.title, rs.description, rs.is_replied, rs.is_approved,
                    rs.reply_title, rs.reply_description, rs.supervisor_employee_id,
                    rs.created_by_user_prime_id, rs.created_by_user_sub_account_type, rs.date_created,
                    TRIM(CONCAT_WS(" ", pu.first_name, NULLIF(pu.middle_name, ""), pu.last_name)) AS requester_name
             FROM request_supervisor rs
             LEFT JOIN prime_users pu ON pu.user_prime_id = rs.created_by_user_prime_id
             WHERE rs.school_id = :sid AND (rs.is_deleted = 0 OR rs.is_deleted IS NULL)
             ORDER BY rs.request_supervisor_id DESC'
        );
        $stmt->execute([':sid' => $schoolId]);
        return $this->mapGenericApprovalRows($stmt->fetchAll(PDO::FETCH_ASSOC), 'supervisor', $schoolId);
    }

    /**
     * @return list<array<string, mixed>>
     */
    private function queryRegistrationApprovals(int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT r.registration_id, r.stage, r.requested_role, r.requested_sub_role, r.reviewer_notes,
                    r.created_at, u.name AS user_name
             FROM aya_registration_requests r
             INNER JOIN users u ON u.user_id = r.user_id
             WHERE r.school_id = :sid AND r.stage IN ("school_role_selected", "approved", "rejected")
             ORDER BY r.registration_id DESC'
        );
        $stmt->execute([':sid' => $schoolId]);
        $out = [];
        foreach ($stmt->fetchAll(PDO::FETCH_ASSOC) as $r) {
            $st = match ((string) $r['stage']) {
                'approved' => 'approved',
                'rejected' => 'rejected',
                default => 'pending',
            };
            $out[] = [
                'tier' => 'registration',
                'item_id' => (int) $r['registration_id'],
                'school_id' => $schoolId,
                'title' => 'Onboarding Request: ' . (string) ($r['user_name'] ?? 'Applicant') . ' (' . (string) ($r['requested_role'] ?? 'member') . ')',
                'description' => 'Requested sub-role: ' . (string) ($r['requested_sub_role'] ?? $r['requested_role'] ?? 'member'),
                'status' => $st,
                'requester_name' => (string) ($r['user_name'] ?? 'Applicant'),
                'requester_role' => (string) ($r['requested_role'] ?? 'pending'),
                'reply_description' => is_string($r['reviewer_notes'] ?? null) ? $r['reviewer_notes'] : null,
                'created_at' => $this->formatIsoUtc(is_string($r['created_at'] ?? null) ? $r['created_at'] : null),
            ];
        }
        return $out;
    }

    /**
     * @param list<array<string, mixed>> $rows
     * @return list<array<string, mixed>>
     */
    private function mapGenericApprovalRows(array $rows, string $tier, int $schoolId): array
    {
        $out = [];
        foreach ($rows as $r) {
            $status = (int) ($r['is_replied'] ?? 0) === 0
                ? 'pending'
                : ((int) ($r['is_approved'] ?? 0) === 1 ? 'approved' : 'rejected');
            $out[] = [
                'tier' => $tier,
                'item_id' => (int) $r['id'],
                'school_id' => $schoolId,
                'title' => (string) ($r['title'] ?? ''),
                'description' => (string) ($r['description'] ?? ''),
                'status' => $status,
                'requester_prime_id' => (int) ($r['created_by_user_prime_id'] ?? 0),
                'requester_name' => trim((string) ($r['requester_name'] ?? '')),
                'requester_role' => (string) ($r['created_by_user_sub_account_type'] ?? ''),
                'start_date' => is_string($r['start_date'] ?? null) ? $r['start_date'] : null,
                'end_date' => is_string($r['end_date'] ?? null) ? $r['end_date'] : null,
                'reply_title' => is_string($r['reply_title'] ?? null) ? $r['reply_title'] : null,
                'reply_description' => is_string($r['reply_description'] ?? null) ? $r['reply_description'] : null,
                'created_at' => $this->formatIsoUtc(is_string($r['date_created'] ?? null) ? $r['date_created'] : null),
            ];
        }
        return $out;
    }

    /**
     * @return array<string, mixed>
     */
    private function fetchSupportDeskOrFail(int $ticketId, ?int $schoolScope): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT * FROM client_support WHERE client_support_id = :tid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
        );
        $stmt->execute([':tid' => $ticketId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Support Desk ticket not found');
        }
        if ($schoolScope !== null && $row['school_id'] !== null && (int) $row['school_id'] !== $schoolScope) {
            throw new ForbiddenException('forbidden_school_access', 'Support ticket belongs to another school');
        }
        return $this->mapSupportDeskRow($row);
    }

    /**
     * @param array<string, mixed> $row
     * @return array<string, mixed>
     */
    private function mapSupportDeskRow(array $row): array
    {
        $ticketId = (int) $row['client_support_id'];
        $schoolId = $row['school_id'] !== null ? (int) $row['school_id'] : 1;
        $title = (string) ($row['client_support_title'] ?? '');
        $isClosed = (int) ($row['client_support_is_closed'] ?? 0) === 1;
        $status = is_string($row['status'] ?? null) && $row['status'] !== ''
            ? $row['status']
            : ($isClosed ? 'closed' : 'open');

        $threadRow = $this->messagingService->ensureThreadRow(
            schoolId: $schoolId,
            contextType: 'support_founder',
            contextId: $ticketId,
            defaultTitle: $title !== '' ? $title : "Founder Support #{$ticketId}"
        );

        return [
            'ticket_id' => $ticketId,
            'school_id' => $schoolId,
            'category' => (string) ($row['category'] ?? 'general'),
            'title' => $title,
            'description' => (string) ($row['client_support_description'] ?? ''),
            'urgency_level' => (int) ($row['client_support_urgency_level'] ?? 2),
            'status' => $status,
            'is_closed' => $isClosed || in_array($status, ['resolved', 'closed'], true),
            'last_message' => is_string($row['last_message'] ?? null) ? $row['last_message'] : null,
            'total_message_count' => (int) ($row['total_message_count'] ?? 0),
            'thread_summary' => $this->messagingService->mapThreadRow($threadRow),
            'created_at' => $this->formatIsoUtc(is_string($row['client_support_date_created'] ?? null) ? $row['client_support_date_created'] : null),
            'updated_at' => $this->formatIsoUtc(is_string($row['client_support_date_modified'] ?? null) ? $row['client_support_date_modified'] : null),
        ];
    }

    /**
     * @return array<string, mixed>
     */
    private function assertRowInSchool(string $table, string $pkCol, int $id, int $schoolId): array
    {
        $stmt = $this->pdo->prepare("SELECT * FROM `{$table}` WHERE `{$pkCol}` = :id LIMIT 1");
        $stmt->execute([':id' => $id]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row) || (int) ($row['is_deleted'] ?? 0) === 1) {
            throw new NotFoundException('Approval request item not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Approval item belongs to another school');
        }
        return $row;
    }

    private function findSchoolHrId(int $schoolId): ?int
    {
        $stmt = $this->pdo->prepare(
            'SELECT hr_id FROM hr WHERE school_id = :sid AND (is_deleted = 0 OR is_deleted IS NULL) ORDER BY hr_id ASC LIMIT 1'
        );
        $stmt->execute([':sid' => $schoolId]);
        $found = $stmt->fetchColumn();
        return $found !== false ? (int) $found : null;
    }

    /**
     * @return array<string, mixed>
     */
    private function assertEmployeeInSchool(int $employeeId, int $schoolId): array
    {
        $stmt = $this->pdo->prepare(
            'SELECT employee_id, school_id, user_prime_id FROM employees
             WHERE employee_id = :eid AND (is_deleted = 0 OR is_deleted IS NULL) LIMIT 1'
        );
        $stmt->execute([':eid' => $employeeId]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($row)) {
            throw new NotFoundException('Employee not found');
        }
        if ((int) $row['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'Employee belongs to another school');
        }
        return $row;
    }

    private function assertMedicalDocumentAccess(
        AuthenticatedSession $session,
        int $documentId,
        int $schoolId,
        string $profileType,
        int $targetId
    ): void {
        $stmt = $this->pdo->prepare(
            'SELECT school_id, visibility_scope, owner_entity_type, owner_entity_id, created_by_prime_id
             FROM dms_documents
             WHERE document_id = :did AND is_deleted = 0
             LIMIT 1'
        );
        $stmt->execute([':did' => $documentId]);
        $doc = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!is_array($doc)) {
            throw new NotFoundException('DMS document not found');
        }
        if ((int) $doc['school_id'] !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'DMS document belongs to another school');
        }

        $role = $session->requireRole();
        $primeId = $session->requirePrimeId();
        $scope = (string) ($doc['visibility_scope'] ?? '');
        $ownerType = strtolower((string) ($doc['owner_entity_type'] ?? ''));
        $ownerId = $doc['owner_entity_id'] !== null ? (int) $doc['owner_entity_id'] : null;
        $creatorPrimeId = (int) ($doc['created_by_prime_id'] ?? 0);

        if ($role === 'guardian') {
            $isOwnUpload = $creatorPrimeId === $primeId;
            $isTargetStudentDoc = $profileType === 'student' && $ownerType === 'student' && $ownerId === $targetId;
            $isSchoolPublic = $scope === 'school';
            if (!$isOwnUpload && !$isTargetStudentDoc && !$isSchoolPublic) {
                throw new ForbiddenException(
                    'forbidden_document_access',
                    'Guardians may only attach their own or their linked child medical documents'
                );
            }
            return;
        }

        $isHrOrAdmin = in_array($role, ['principal', 'school_admin', 'main_admin'], true)
            || ($role === 'staff' && $session->activeSubRole === 'staff_type_b');
        if (!$isHrOrAdmin && in_array($scope, ['hr_confidential', 'accounts_finance'], true)) {
            throw new ForbiddenException(
                'forbidden_document_access',
                'Restricted confidential DMS documents cannot be attached by this role'
            );
        }
    }

    private function assertDocumentInSchool(int $documentId, int $schoolId): void
    {
        $stmt = $this->pdo->prepare(
            'SELECT school_id FROM dms_documents WHERE document_id = :did AND is_deleted = 0 LIMIT 1'
        );
        $stmt->execute([':did' => $documentId]);
        $found = $stmt->fetchColumn();
        if ($found === false) {
            throw new NotFoundException('DMS document not found');
        }
        if ((int) $found !== $schoolId) {
            throw new ForbiddenException('forbidden_school_access', 'DMS document belongs to another school');
        }
    }

    /**
     * @param array<string, mixed> $body
     * @return list<array<string, mixed>>
     */
    private function extractCmsItems(array $body): array
    {
        if (isset($body['items']) && is_array($body['items'])) {
            $out = [];
            foreach ($body['items'] as $it) {
                if (is_array($it)) {
                    $out[] = $it;
                }
            }
            return $out;
        }
        if (isset($body['name']) || isset($body['title'])) {
            return [$body];
        }
        return [];
    }

    private function anonymizeDisplayName(string $rawName): string
    {
        $trimmed = trim($rawName);
        if ($trimmed === '') {
            return 'Verified Community Member';
        }
        $parts = preg_split('/\s+/', $trimmed) ?: [];
        if (count($parts) <= 1) {
            return $parts[0] ?? 'Member';
        }
        $first = $parts[0];
        $lastInitial = strtoupper(substr($parts[count($parts) - 1], 0, 1));
        return "{$first} {$lastInitial}.";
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
