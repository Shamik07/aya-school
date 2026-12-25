-- Seed: 02_demo_dms.sql
-- Deterministic, zero-PII synthetic DMS fixtures for local/CI/conformance verification.
-- NEVER run unconditionally in production (gated behind AYA_SEED_DEMO=true).
-- 100% idempotent on replay with FOREIGN_KEY_CHECKS = 1.

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 1;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

START TRANSACTION;

-- ---------------------------------------------------------------------------
-- 1. Folders
-- ---------------------------------------------------------------------------
INSERT INTO `dms_folders` (
  `folder_id`, `school_id`, `parent_folder_id`, `school_class_id`, `school_div_id`,
  `name`, `category`, `visibility_scope`, `created_by_prime_id`, `is_deleted`,
  `created_at`, `updated_at`
) VALUES
  (1, 1, NULL, NULL, NULL, 'Academic Circulars', 'circular', 'school', 105, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 1, NULL, 1, 1, 'Grade 5-A Resources', 'syllabus', 'division', 104, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (3, 1, NULL, NULL, NULL, 'Staff Policies', 'policy', 'staff', 106, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (4, 2, NULL, 2, 2, 'Vidyavihar Grade 6-B', 'syllabus', 'division', 201, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`),
  `category` = VALUES(`category`),
  `visibility_scope` = VALUES(`visibility_scope`),
  `is_deleted` = 0,
  `updated_at` = VALUES(`updated_at`);

-- ---------------------------------------------------------------------------
-- 2. Documents (insert with current_version_id = NULL, then update after versions)
-- ---------------------------------------------------------------------------
INSERT INTO `dms_documents` (
  `document_id`, `school_id`, `folder_id`, `school_class_id`, `school_div_id`,
  `title`, `description`, `category`, `visibility_scope`, `current_version_id`,
  `version_count`, `created_by_user_id`, `created_by_prime_id`, `created_by_role`,
  `is_deleted`, `deleted_at`, `created_at`, `updated_at`
) VALUES
  (1, 1, 1, NULL, NULL, '2026 Academic Calendar', 'School-wide term schedule and holiday dates.', 'circular', 'school', NULL, 1, 105, 105, 'principal', 0, NULL, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 1, 2, 1, 1, 'Grade 5-A Mathematics Syllabus', 'Term 1 and Term 2 mathematics learning plan.', 'syllabus', 'division', NULL, 1, 104, 104, 'teacher', 0, NULL, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (3, 1, 3, NULL, NULL, 'Faculty Leave Policy', 'Internal staff leave and substitution procedures.', 'policy', 'staff', NULL, 1, 106, 106, 'school_admin', 0, NULL, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (4, 2, 4, 2, 2, 'Vidyavihar Grade 6 Lab Guide', 'Science lab safety rules for School 2.', 'syllabus', 'division', NULL, 1, 201, 201, 'teacher', 0, NULL, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `description` = VALUES(`description`),
  `category` = VALUES(`category`),
  `visibility_scope` = VALUES(`visibility_scope`),
  `version_count` = VALUES(`version_count`),
  `is_deleted` = 0,
  `deleted_at` = NULL,
  `updated_at` = VALUES(`updated_at`);

-- ---------------------------------------------------------------------------
-- 3. Document Versions (metadata seeded; local/s3 files created at runtime on upload)
-- ---------------------------------------------------------------------------
INSERT INTO `dms_document_versions` (
  `version_id`, `document_id`, `school_id`, `version_number`, `storage_driver`,
  `storage_key`, `original_filename`, `mime_type`, `byte_size`, `sha256_checksum`,
  `uploaded_by_user_id`, `uploaded_by_prime_id`, `created_at`
) VALUES
  (1, 1, 1, 1, 'local', 'schools/1/docs/1/v1_demo_calendar.txt', 'academic-calendar-2026.txt', 'text/plain', 179, '09923a94bd6545424f927fa4530bf7187dec275a71d336cfbe017fbdcd98f2bd', 105, 105, '2026-01-01 00:00:00.000000'),
  (2, 2, 1, 1, 'local', 'schools/1/docs/2/v1_demo_syllabus.txt', 'grade5a-math-syllabus.txt', 'text/plain', 170, '953a70bc753cd3e99d189b9710e5a5acb4d627329a57caf75753e2a271a60696', 104, 104, '2026-01-01 00:00:00.000000'),
  (3, 3, 1, 1, 'local', 'schools/1/docs/3/v1_demo_staff_policy.txt', 'faculty-leave-policy.txt', 'text/plain', 166, 'e77939013090efbae03eb701b370dda2c7c7e71f72e877cfa441d360bd2878cc', 106, 106, '2026-01-01 00:00:00.000000'),
  (4, 4, 2, 1, 'local', 'schools/2/docs/4/v1_demo_lab_guide.txt', 'grade6-lab-guide.txt', 'text/plain', 191, 'ecf9c593ee9a3fee1ad347ddc15f62b36c924b55f2287c586a3fabbcbf90cf62', 201, 201, '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `storage_key` = VALUES(`storage_key`),
  `original_filename` = VALUES(`original_filename`),
  `mime_type` = VALUES(`mime_type`),
  `byte_size` = VALUES(`byte_size`),
  `sha256_checksum` = VALUES(`sha256_checksum`);

UPDATE `dms_documents` SET `current_version_id` = 1 WHERE `document_id` = 1;
UPDATE `dms_documents` SET `current_version_id` = 2 WHERE `document_id` = 2;
UPDATE `dms_documents` SET `current_version_id` = 3 WHERE `document_id` = 3;
UPDATE `dms_documents` SET `current_version_id` = 4 WHERE `document_id` = 4;

-- ---------------------------------------------------------------------------
-- 4. Entity Links
-- ---------------------------------------------------------------------------
INSERT INTO `dms_entity_links` (
  `link_id`, `school_id`, `document_id`, `entity_type`, `entity_id`, `created_by_prime_id`, `created_at`
) VALUES
  (1, 1, 1, 'school', 1, 105, '2026-01-01 00:00:00.000000'),
  (2, 1, 2, 'division', 1, 104, '2026-01-01 00:00:00.000000'),
  (3, 2, 4, 'division', 2, 201, '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `entity_type` = VALUES(`entity_type`),
  `entity_id` = VALUES(`entity_id`);

-- ---------------------------------------------------------------------------
-- 5. Audit Logs (idempotent keyed inserts)
-- ---------------------------------------------------------------------------
INSERT INTO `dms_audit_logs` (
  `audit_id`, `school_id`, `document_id`, `version_id`, `actor_user_id`, `actor_prime_id`,
  `actor_role`, `action`, `detail_json`, `created_at`
) VALUES
  (1, 1, 1, 1, 105, 105, 'principal', 'upload', JSON_OBJECT('seeded', true, 'version', 1), '2026-01-01 00:00:00.000000'),
  (2, 1, 2, 2, 104, 104, 'teacher', 'upload', JSON_OBJECT('seeded', true, 'version', 1), '2026-01-01 00:00:00.000000'),
  (3, 1, 3, 3, 106, 106, 'school_admin', 'upload', JSON_OBJECT('seeded', true, 'version', 1), '2026-01-01 00:00:00.000000'),
  (4, 2, 4, 4, 201, 201, 'teacher', 'upload', JSON_OBJECT('seeded', true, 'version', 1), '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `action` = VALUES(`action`),
  `detail_json` = VALUES(`detail_json`);

-- ---------------------------------------------------------------------------
-- 6. Legacy student_documents compatibility fixture (Asha Patel, student_id=1001)
-- ---------------------------------------------------------------------------
INSERT INTO `student_documents` (
  `student_document_id`, `student_id`, `has_text`, `text`, `has_image`, `image_link`,
  `has_document`, `document_link`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 1001, 1, 'Legacy Transfer Certificate', 0, NULL, 1, 'https://aya.example.test/legacy/asha-tc.pdf', 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `text` = VALUES(`text`),
  `document_link` = VALUES(`document_link`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

COMMIT;
SET SQL_MODE=@OLD_SQL_MODE;
