-- Seed: 01_demo_school.sql
-- Deterministic, zero-PII synthetic fixtures for local/CI/conformance verification.
-- NEVER run unconditionally in production (gated behind AYA_SEED_DEMO=true).
-- All accounts use synthetic @aya.example.test emails, +9100000000xx phones,
-- and dev/test password `AyaDemo!2026` (bcrypt hash).
-- 100% idempotent on replay with FOREIGN_KEY_CHECKS = 1.

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 1;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

START TRANSACTION;

-- ---------------------------------------------------------------------------
-- 1. Circular Bootstrap Entities (guest_schools -> prime_schools -> users -> prime_users)
--    Insert with created_by_user_prime_id = NULL, then UPDATE within transaction.
-- ---------------------------------------------------------------------------
INSERT INTO `guest_schools` (
  `guest_school_id`, `title`, `description`, `abb`, `address`, `phone`, `website`,
  `is_prime`, `is_deleted`, `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (1, 'Aya Demo Academy', 'CBSE K-12 Smart Campus • Powai, Mumbai • STEM, Arts & Sports', 'ADA', '100 Vidya Vihar Marg, Powai, Mumbai 400076', '+910000000100', 'https://aya.example.test/school-1', 1, 0, NULL, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 'Aya Vidyavihar Campus', 'ICSE K-10 Science & Humanities Campus • Baner, Pune', 'AVC', '200 Vidyavihar Knowledge Park, Baner, Pune 411045', '+910000000200', 'https://aya.example.test/school-2', 1, 0, NULL, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `description` = VALUES(`description`),
  `abb` = VALUES(`abb`),
  `address` = VALUES(`address`),
  `is_prime` = VALUES(`is_prime`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `prime_schools` (
  `school_id`, `school_active`, `guest_school_id`, `working_hours_start_time`, `working_hours_end_time`,
  `number_of_working_hours`, `is_deleted`, `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, '08:30:00', '14:30:00', 6, 0, NULL, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 1, 2, '09:00:00', '15:00:00', 6, 0, NULL, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `school_active` = VALUES(`school_active`),
  `guest_school_id` = VALUES(`guest_school_id`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- Password for all synthetic demo users: AyaDemo!2026
INSERT INTO `users` (
  `user_id`, `profile_id`, `email`, `name`, `phone`, `country_code`,
  `password_hash`, `user_blocked`, `user_is`, `otp_verified`, `date_created`, `date_modified`
) VALUES
  (101, 'aya-demo-101', 'student.asha@aya.example.test', 'Asha Patel', '+910000000001', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (102, 'aya-demo-102', 'student.rohan@aya.example.test', 'Rohan Patel', '+910000000002', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (103, 'aya-demo-103', 'guardian.meera@aya.example.test', 'Meera Patel', '+910000000003', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'guardian', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (104, 'aya-demo-104', 'teacher.kabir@aya.example.test', 'Kabir Sharma', '+910000000004', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'teacher', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (105, 'aya-demo-105', 'principal.nair@aya.example.test', 'Vikram Nair', '+910000000005', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'principal', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (106, 'aya-demo-106', 'admin.dev@aya.example.test', 'Dev Mehta', '+910000000006', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'school_admin', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (201, 'aya-demo-201', 'teacher.s2@aya.example.test', 'Ananya Rao', '+910000000007', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'teacher', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `email` = VALUES(`email`),
  `name` = VALUES(`name`),
  `phone` = VALUES(`phone`),
  `password_hash` = VALUES(`password_hash`),
  `user_blocked` = 0,
  `user_is` = VALUES(`user_is`),
  `otp_verified` = 1,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `prime_users` (
  `user_prime_id`, `school_id`, `user_id`, `primary_account_type`, `default_account_type`,
  `user_abb`, `first_name`, `middle_name`, `last_name`, `sex`, `date_of_birth`,
  `user_home_rectangle_image`, `user_home_square_image`, `is_deleted`, `created_by_user_prime_id`,
  `date_created`, `date_modified`
) VALUES
  (101, 1, 101, 'student', 'student', 'ASP', 'Asha', '', 'Patel', 'female', '2015-05-10', '', '', 0, NULL, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (102, 1, 102, 'student', 'student', 'RHP', 'Rohan', '', 'Patel', 'male', '2015-09-14', '', '', 0, NULL, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (103, 1, 103, 'guardian', 'guardian', 'MRP', 'Meera', '', 'Patel', 'female', '1986-03-22', '', '', 0, NULL, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (104, 1, 104, 'teacher', 'teacher', 'KBS', 'Kabir', '', 'Sharma', 'male', '1989-11-04', '', '', 0, NULL, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (105, 1, 105, 'principal', 'principal', 'VKN', 'Vikram', '', 'Nair', 'male', '1978-07-19', '', '', 0, NULL, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (106, 1, 106, 'school_admin', 'school_admin', 'DVM', 'Dev', '', 'Mehta', 'male', '1984-02-11', '', '', 0, NULL, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (107, 2, 106, 'school_admin', 'school_admin', 'DVM', 'Dev', '', 'Mehta', 'male', '1984-02-11', '', '', 0, NULL, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (201, 2, 201, 'teacher', 'teacher', 'ANR', 'Ananya', '', 'Rao', 'female', '1991-08-15', '', '', 0, NULL, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `school_id` = VALUES(`school_id`),
  `user_id` = VALUES(`user_id`),
  `primary_account_type` = VALUES(`primary_account_type`),
  `default_account_type` = VALUES(`default_account_type`),
  `first_name` = VALUES(`first_name`),
  `last_name` = VALUES(`last_name`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- Close the 3-way bootstrap creator links cleanly (zero NULLs remaining)
UPDATE `guest_schools` SET `created_by_user_prime_id` = 106 WHERE `guest_school_id` = 1;
UPDATE `guest_schools` SET `created_by_user_prime_id` = 107 WHERE `guest_school_id` = 2;

UPDATE `prime_schools` SET `created_by_user_prime_id` = 106 WHERE `school_id` = 1;
UPDATE `prime_schools` SET `created_by_user_prime_id` = 107 WHERE `school_id` = 2;

UPDATE `prime_users` SET `created_by_user_prime_id` = 106 WHERE `user_prime_id` IN (101, 102, 103, 104, 105, 106);
UPDATE `prime_users` SET `created_by_user_prime_id` = 107 WHERE `user_prime_id` IN (107, 201);

-- ---------------------------------------------------------------------------
-- 2. Academic Taxonomy, Classes, Divisions & Subjects
-- ---------------------------------------------------------------------------
INSERT INTO `stream` (
  `stream_id`, `stream_title`, `stream_abbreviation`, `is_deleted`,
  `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (1, 'K-12 General', 'K12', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `stream_title` = VALUES(`stream_title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `courses` (
  `course_id`, `course_title`, `course_abbreviation`, `stream_id`, `is_deleted`,
  `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (1, 'Middle School Curriculum', 'MSC', 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `course_title` = VALUES(`course_title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `course_year` (
  `course_year_id`, `course_year_title`, `course_year_abbreviation`, `course_id`, `is_deleted`,
  `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (1, 'Grade 5', 'G5', 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 'Grade 6', 'G6', 1, 0, 107, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `course_year_title` = VALUES(`course_year_title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `school_class` (
  `school_class_id`, `course_year_id`, `school_id`, `class_name`, `class_description`,
  `academic_year_start`, `academic_year_end`, `student_chat_room`, `guardian_chat_room`,
  `class_abb`, `is_class_expired`, `is_deleted`, `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 'Grade 5', 'Aya Demo Academy Grade 5', '2026-04-01', '2027-03-31', '', '', 'G5', 0, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 2, 2, 'Grade 6', 'Aya Vidyavihar Campus Grade 6', '2026-04-01', '2027-03-31', '', '', 'G6', 0, 0, 107, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `class_name` = VALUES(`class_name`),
  `is_class_expired` = 0,
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `school_div` (
  `school_div_id`, `school_id`, `school_class_id`, `auto_attendance`, `student_chat_room`, `guardian_chat_room`,
  `div_name`, `div_description`, `div_abb`, `has_lecture_attendance`, `class_teacher_selected`, `is_deleted`,
  `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 0, '', '', '5-A', 'Grade 5 Division A', '5A', 1, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 2, 2, 0, '', '', '6-B', 'Grade 6 Division B', '6B', 1, 1, 0, 107, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `div_name` = VALUES(`div_name`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `subjects` (
  `subject_id`, `is_optional`, `subject_title`, `subject_abb`, `subject_description`,
  `course_id`, `course_year_id`, `is_deleted`, `date_created`, `date_modified`, `created_by_user_prime_id`
) VALUES
  (1, 0, 'Mathematics', 'MTH', 'Core Mathematics for Grade 5', 1, 1, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000', 106),
  (2, 0, 'Science', 'SCI', 'Core Science for Grade 6', 1, 2, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000', 107)
ON DUPLICATE KEY UPDATE
  `subject_title` = VALUES(`subject_title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 3. Role Records & Guardian-Child Links
-- ---------------------------------------------------------------------------
INSERT INTO `prime_students` (
  `student_id`, `roll_number`, `prime_id`, `user_sub_account_type`, `school_student_reg_id`,
  `school_id`, `school_div_id`, `school_class_id`, `student_lat`, `student_lan`, `location_tracking`,
  `student_sex`, `student_abb`, `student_first_name`, `student_middle_name`, `student_last_name`,
  `student_email_address`, `student_phone_number`, `student_activate_app`, `is_deleted`,
  `created_by_user_prime_id`, `date_of_birth`, `date_created`, `date_modified`
) VALUES
  (1001, 1, 101, 'student', 'AYA-S1-1001', 1, 1, 1, 0.0, 0.0, 0, 'female', 'ASP', 'Asha', '', 'Patel', 'student.asha@aya.example.test', '+910000000001', 1, 0, 106, '2015-05-10', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1002, 2, 102, 'student', 'AYA-S1-1002', 1, 1, 1, 0.0, 0.0, 0, 'male', 'RHP', 'Rohan', '', 'Patel', 'student.rohan@aya.example.test', '+910000000002', 1, 0, 106, '2015-09-14', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `school_id` = VALUES(`school_id`),
  `school_div_id` = VALUES(`school_div_id`),
  `school_class_id` = VALUES(`school_class_id`),
  `student_first_name` = VALUES(`student_first_name`),
  `student_last_name` = VALUES(`student_last_name`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `prime_guardians` (
  `guardian_id`, `prime_id`, `student_id`, `school_id`, `user_sub_account_type`,
  `guardian_app_activate`, `guardian_abb`, `guardian_first_name`, `guardian_middle_name`, `guardian_last_name`,
  `guardian_email_address`, `guardian_phone_number`, `is_deleted`, `created_by_user_prime_id`,
  `date_created`, `date_modified`
) VALUES
  (2001, 103, 1001, 1, 'guardian', 1, 'MRP', 'Meera', '', 'Patel', 'guardian.meera@aya.example.test', '+910000000003', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2002, 103, 1002, 1, 'guardian', 1, 'MRP', 'Meera', '', 'Patel', 'guardian.meera@aya.example.test', '+910000000003', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `prime_id` = VALUES(`prime_id`),
  `student_id` = VALUES(`student_id`),
  `school_id` = VALUES(`school_id`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `prime_teachers` (
  `teacher_id`, `prime_id`, `user_sub_account_type`, `school_id`, `is_class_teacher`,
  `teacher_abb`, `teacher_first_name`, `teacher_middle_name`, `teacher_last_name`,
  `teacher_email_address`, `teacher_phone_number`, `teacher_activate_app`, `is_deleted`,
  `teacher_job_title`, `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (3001, 104, 'teacher', 1, 1, 'KBS', 'Kabir', '', 'Sharma', 'teacher.kabir@aya.example.test', '+910000000004', 1, 0, 'Mathematics Teacher', 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (3002, 201, 'teacher', 2, 1, 'ANR', 'Ananya', '', 'Rao', 'teacher.s2@aya.example.test', '+910000000007', 1, 0, 'Science Teacher', 107, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `prime_id` = VALUES(`prime_id`),
  `school_id` = VALUES(`school_id`),
  `is_class_teacher` = VALUES(`is_class_teacher`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `prime_principals` (
  `principal_id`, `prime_id`, `user_sub_account_type`, `school_id`,
  `principal_abb`, `principal_first_name`, `principal_middle_name`, `principal_last_name`,
  `principal_email_address`, `principal_phone_number`, `principal_activate_app`, `is_deleted`,
  `principal_title`, `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (4001, 105, 'principal', 1, 'VKN', 'Vikram', '', 'Nair', 'principal.nair@aya.example.test', '+910000000005', 1, 0, 'Principal', 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `prime_id` = VALUES(`prime_id`),
  `school_id` = VALUES(`school_id`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `prime_school_admin` (
  `school_admin_id`, `prime_id`, `user_sub_account_type`, `school_id`,
  `school_admin_first_name`, `school_admin_middle_name`, `school_admin_last_name`, `school_admin_abb`,
  `school_admin_job_title`, `school_admin_email_address`, `school_admin_phone_number`,
  `is_deleted`, `school_admin_activate_app`, `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (5001, 106, 'school_admin', 1, 'Dev', '', 'Mehta', 'DVM', 'School Administrator', 'admin.dev@aya.example.test', '+910000000006', 0, 1, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (5002, 107, 'school_admin', 2, 'Dev', '', 'Mehta', 'DVM', 'School Administrator', 'admin.dev@aya.example.test', '+910000000006', 0, 1, 107, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `prime_id` = VALUES(`prime_id`),
  `school_id` = VALUES(`school_id`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `class_teacher` (
  `class_teacher_id`, `school_div_id`, `school_id`, `teacher_id`, `is_deleted`,
  `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 3001, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 2, 2, 3002, 0, 107, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `school_div_id` = VALUES(`school_div_id`),
  `teacher_id` = VALUES(`teacher_id`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 4. Timetable (Daily + Template Baseline)
-- ---------------------------------------------------------------------------
INSERT INTO `timetable` (
  `timetable_id`, `school_id`, `school_div_id`, `is_set_by_user`, `number_of_lectures`,
  `timetable_date`, `start_time`, `end_time`, `has_started`, `is_holiday`,
  `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1, 5, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '08:30:00'), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '12:45:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 2, 2, 1, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '09:00:00'), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '14:00:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (101, 1, 1, 1, 2, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 1 DAY), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 1 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 1 DAY), '13:30:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (102, 1, 1, 1, 2, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 2 DAY), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 2 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 2 DAY), '13:30:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (103, 1, 1, 1, 2, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 3 DAY), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 3 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 3 DAY), '13:30:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (104, 1, 1, 1, 2, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 4 DAY), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 4 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 4 DAY), '13:30:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (105, 1, 1, 1, 2, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 5 DAY), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 5 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 5 DAY), '13:30:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (106, 1, 1, 1, 2, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 6 DAY), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 6 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 6 DAY), '13:30:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (107, 1, 1, 1, 2, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 7 DAY), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 7 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 7 DAY), '13:30:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (108, 1, 1, 1, 2, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 8 DAY), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 8 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 8 DAY), '13:30:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (109, 1, 1, 1, 2, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 9 DAY), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 9 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 9 DAY), '13:30:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (110, 1, 1, 1, 2, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 10 DAY), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 10 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 10 DAY), '13:30:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (111, 1, 1, 1, 2, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 14 DAY), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 14 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 14 DAY), '13:30:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (112, 1, 1, 1, 2, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 18 DAY), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 18 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 18 DAY), '13:30:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (113, 1, 1, 1, 2, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 21 DAY), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 21 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 21 DAY), '13:30:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (114, 1, 1, 1, 2, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 25 DAY), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 25 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 25 DAY), '13:30:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (115, 1, 1, 1, 2, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 28 DAY), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 28 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 28 DAY), '13:30:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `timetable_date` = VALUES(`timetable_date`),
  `start_time` = VALUES(`start_time`),
  `end_time` = VALUES(`end_time`),
  `is_holiday` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `timetable_daily` (
  `timetable_daily_id`, `period_number`, `start_time`, `end_time`, `school_id`, `timetable_id`,
  `subject_id`, `teacher_id`, `auto_set`, `is_break`, `is_deleted`, `created_by_user_prime_id`,
  `date_created`, `date_modified`
) VALUES
  (1, 1, TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '08:30:00'), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '09:15:00'), 1, 1, 1, 3001, 0, 0, 0, 106, '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 1, TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '09:00:00'), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '09:45:00'), 2, 2, 2, 3002, 0, 0, 0, 107, '2026-01-01 00:00:00.000000', NOW(6)),
  (102, 2, TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '09:15:00'), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '10:00:00'), 1, 1, 2, 3001, 0, 0, 0, 106, '2026-01-01 00:00:00.000000', NOW(6)),
  (103, 3, TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '10:00:00'), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '10:15:00'), 1, 1, NULL, NULL, 0, 1, 0, 106, '2026-01-01 00:00:00.000000', NOW(6)),
  (104, 4, TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '10:15:00'), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '11:00:00'), 1, 1, 1, 3001, 0, 0, 0, 106, '2026-01-01 00:00:00.000000', NOW(6)),
  (105, 5, TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '12:00:00'), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '12:45:00'), 1, 1, 2, 3001, 0, 0, 0, 106, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `period_number` = VALUES(`period_number`),
  `start_time` = VALUES(`start_time`),
  `end_time` = VALUES(`end_time`),
  `subject_id` = VALUES(`subject_id`),
  `teacher_id` = VALUES(`teacher_id`),
  `is_break` = VALUES(`is_break`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `timetable_template` (
  `timetable_template_id`, `is_break`, `period_number`, `day_number`, `start_time`, `end_time`,
  `school_id`, `school_div_id`, `teacher_id`, `subject_id`, `is_deleted`,
  `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (1, 0, 1, 1, '08:30:00', '09:15:00', 1, 1, 3001, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 0, 1, 1, '09:00:00', '09:45:00', 2, 2, 3002, 2, 0, 107, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `teacher_id` = VALUES(`teacher_id`),
  `subject_id` = VALUES(`subject_id`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 5. Active Notices (1 per school)
-- ---------------------------------------------------------------------------
INSERT INTO `notify` (
  `notify_id`, `school_id`, `title`, `description`, `notify_has_image`,
  `notify_sent_date`, `notify_expiry_date`, `notify_sent`, `is_deleted`, `is_expired`,
  `notify_type`, `notify_created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Welcome to Aya Demo Academy', 'Term 1 timetable and attendance tracking are active for Grade 5.', 0, NOW(6), DATE_ADD(NOW(6), INTERVAL 30 DAY), 1, 0, 0, 'school', 105, '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 2, 'Vidyavihar Science Fair Prep', 'Grade 6 lab groups meet Thursday afternoon.', 0, NOW(6), DATE_ADD(NOW(6), INTERVAL 30 DAY), 1, 0, 0, 'school', 107, '2026-01-01 00:00:00.000000', NOW(6)),
  (3, 1, 'Urgent: Bus 01 Route Timing Adjustment', 'Morning pickup at North Park Gate shifts 5 minutes earlier starting Monday (07:40 AM IST).', 0, DATE_SUB(NOW(6), INTERVAL 2 HOUR), DATE_ADD(NOW(6), INTERVAL 7 DAY), 1, 0, 0, 'school', 115, DATE_SUB(NOW(6), INTERVAL 2 HOUR), NOW(6)),
  (4, 1, 'Annual Science & Innovation Fair 2027', 'Parent open-house and robotics arena trials are scheduled for Mon, 18 Jan 2027 in the Main Atrium.', 0, DATE_SUB(NOW(6), INTERVAL 1 DAY), DATE_ADD(NOW(6), INTERVAL 30 DAY), 1, 0, 0, 'school', 105, DATE_SUB(NOW(6), INTERVAL 1 DAY), NOW(6)),
  (5, 1, 'Winter Break Schedule (15–24 Jan 2027)', 'Campus remains closed for students and faculty from Fri, 15 Jan to Sun, 24 Jan 2027.', 0, DATE_SUB(NOW(6), INTERVAL 2 DAY), DATE_ADD(NOW(6), INTERVAL 35 DAY), 1, 0, 0, 'school', 105, DATE_SUB(NOW(6), INTERVAL 2 DAY), NOW(6)),
  (6, 1, 'Term 2 Fee Reminder & Receipt Portal', 'Families can review pending tuition statements and download verified receipts inside the Fees tab.', 0, DATE_SUB(NOW(6), INTERVAL 3 DAY), DATE_ADD(NOW(6), INTERVAL 21 DAY), 1, 0, 0, 'school', 114, DATE_SUB(NOW(6), INTERVAL 3 DAY), NOW(6)),
  (7, 1, 'Grade 5 Reading Week Book Exchange', 'Students are encouraged to bring one favourite storybook for Friday storytelling circle with Ms. Priya.', 0, DATE_SUB(NOW(6), INTERVAL 4 DAY), DATE_ADD(NOW(6), INTERVAL 14 DAY), 1, 0, 0, 'school', 111, DATE_SUB(NOW(6), INTERVAL 4 DAY), NOW(6)),
  (8, 1, 'PTM & Portfolio Review Sign-Up', 'One-on-one parent-teacher slots for Grade 5-A open Saturday, 09:00 AM–12:30 PM IST in Room 101.', 0, DATE_SUB(NOW(6), INTERVAL 5 DAY), DATE_ADD(NOW(6), INTERVAL 18 DAY), 1, 0, 0, 'school', 104, DATE_SUB(NOW(6), INTERVAL 5 DAY), NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `description` = VALUES(`description`),
  `notify_sent_date` = VALUES(`notify_sent_date`),
  `notify_expiry_date` = VALUES(`notify_expiry_date`),
  `is_deleted` = 0,
  `is_expired` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `notify_school` (`notify_school_id`, `notify_id`)
VALUES (1, 1), (2, 2), (3, 3), (4, 4), (5, 5), (6, 6), (7, 7), (8, 8)
ON DUPLICATE KEY UPDATE `notify_id` = VALUES(`notify_id`);

-- ---------------------------------------------------------------------------
-- 6. Initial Attendance Baseline (School 1, Div 5-A)
-- ---------------------------------------------------------------------------
INSERT INTO `attendance_daily` (
  `attendance_daily_id`, `school_id`, `school_div_id`, `timetable_id`,
  `attendance_title`, `attendance_time_start`, `attendance_time_end`,
  `attendance_total`, `attendance_present`, `attendance_absent`,
  `attendance_taken`, `attendance_notification_sent`, `is_deleted`,
  `attendance_taken_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1, 'Grade 5-A Morning Roll', TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '08:30:00'), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '08:40:00'), 2, 2, 0, 1, 0, 0, 104, '2026-01-01 00:00:00.000000', NOW(6)),
  (101, 1, 1, 101, 'Grade 5-A Morning Roll', TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 1 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 1 DAY), '08:40:00'), 2, 2, 0, 1, 0, 0, 104, '2026-01-01 00:00:00.000000', NOW(6)),
  (102, 1, 1, 102, 'Grade 5-A Morning Roll', TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 2 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 2 DAY), '08:40:00'), 2, 2, 0, 1, 0, 0, 104, '2026-01-01 00:00:00.000000', NOW(6)),
  (103, 1, 1, 103, 'Grade 5-A Morning Roll', TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 3 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 3 DAY), '08:40:00'), 2, 1, 1, 1, 0, 0, 104, '2026-01-01 00:00:00.000000', NOW(6)),
  (104, 1, 1, 104, 'Grade 5-A Morning Roll', TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 4 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 4 DAY), '08:40:00'), 2, 2, 0, 1, 0, 0, 104, '2026-01-01 00:00:00.000000', NOW(6)),
  (105, 1, 1, 105, 'Grade 5-A Morning Roll', TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 5 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 5 DAY), '08:40:00'), 2, 2, 0, 1, 0, 0, 104, '2026-01-01 00:00:00.000000', NOW(6)),
  (106, 1, 1, 106, 'Grade 5-A Morning Roll', TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 6 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 6 DAY), '08:40:00'), 2, 2, 0, 1, 0, 0, 104, '2026-01-01 00:00:00.000000', NOW(6)),
  (107, 1, 1, 107, 'Grade 5-A Morning Roll', TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 7 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 7 DAY), '08:40:00'), 2, 1, 1, 1, 0, 0, 104, '2026-01-01 00:00:00.000000', NOW(6)),
  (108, 1, 1, 108, 'Grade 5-A Morning Roll', TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 8 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 8 DAY), '08:40:00'), 2, 2, 0, 1, 0, 0, 104, '2026-01-01 00:00:00.000000', NOW(6)),
  (109, 1, 1, 109, 'Grade 5-A Morning Roll', TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 9 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 9 DAY), '08:40:00'), 2, 2, 0, 1, 0, 0, 104, '2026-01-01 00:00:00.000000', NOW(6)),
  (110, 1, 1, 110, 'Grade 5-A Morning Roll', TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 10 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 10 DAY), '08:40:00'), 2, 2, 0, 1, 0, 0, 104, '2026-01-01 00:00:00.000000', NOW(6)),
  (111, 1, 1, 111, 'Grade 5-A Morning Roll', TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 14 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 14 DAY), '08:40:00'), 2, 2, 0, 1, 0, 0, 104, '2026-01-01 00:00:00.000000', NOW(6)),
  (112, 1, 1, 112, 'Grade 5-A Morning Roll', TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 18 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 18 DAY), '08:40:00'), 2, 1, 1, 1, 0, 0, 104, '2026-01-01 00:00:00.000000', NOW(6)),
  (113, 1, 1, 113, 'Grade 5-A Morning Roll', TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 21 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 21 DAY), '08:40:00'), 2, 2, 0, 1, 0, 0, 104, '2026-01-01 00:00:00.000000', NOW(6)),
  (114, 1, 1, 114, 'Grade 5-A Morning Roll', TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 25 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 25 DAY), '08:40:00'), 2, 2, 0, 1, 0, 0, 104, '2026-01-01 00:00:00.000000', NOW(6)),
  (115, 1, 1, 115, 'Grade 5-A Morning Roll', TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 28 DAY), '08:30:00'), TIMESTAMP(DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 28 DAY), '08:40:00'), 2, 2, 0, 1, 0, 0, 104, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `attendance_time_start` = VALUES(`attendance_time_start`),
  `attendance_time_end` = VALUES(`attendance_time_end`),
  `attendance_total` = VALUES(`attendance_total`),
  `attendance_present` = VALUES(`attendance_present`),
  `attendance_absent` = VALUES(`attendance_absent`),
  `attendance_taken` = 1,
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `attendance_daily_student_list` (
  `attendance_daily_student_list_id`, `school_id`, `attendance_daily_id`,
  `school_class_id`, `school_div_id`, `class_teacher_id`, `student_id`,
  `date`, `is_deleted`, `student_is_present`, `student_is_late`, `student_is_expected`,
  `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1, 1, 1, 1001, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 1, 1, 1, 1, 1, 1002, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (101, 1, 101, 1, 1, 1, 1001, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 1 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (102, 1, 101, 1, 1, 1, 1002, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 1 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (103, 1, 102, 1, 1, 1, 1001, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 2 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (104, 1, 102, 1, 1, 1, 1002, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 2 DAY), 0, 1, 1, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (105, 1, 103, 1, 1, 1, 1001, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 3 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (106, 1, 103, 1, 1, 1, 1002, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 3 DAY), 0, 0, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (107, 1, 104, 1, 1, 1, 1001, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 4 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (108, 1, 104, 1, 1, 1, 1002, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 4 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (109, 1, 105, 1, 1, 1, 1001, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 5 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (110, 1, 105, 1, 1, 1, 1002, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 5 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (111, 1, 106, 1, 1, 1, 1001, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 6 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (112, 1, 106, 1, 1, 1, 1002, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 6 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (113, 1, 107, 1, 1, 1, 1001, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 7 DAY), 0, 0, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (114, 1, 107, 1, 1, 1, 1002, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 7 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (115, 1, 108, 1, 1, 1, 1001, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 8 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (116, 1, 108, 1, 1, 1, 1002, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 8 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (117, 1, 109, 1, 1, 1, 1001, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 9 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (118, 1, 109, 1, 1, 1, 1002, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 9 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (119, 1, 110, 1, 1, 1, 1001, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 10 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (120, 1, 110, 1, 1, 1, 1002, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 10 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (121, 1, 111, 1, 1, 1, 1001, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 14 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (122, 1, 111, 1, 1, 1, 1002, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 14 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (123, 1, 112, 1, 1, 1, 1001, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 18 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (124, 1, 112, 1, 1, 1, 1002, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 18 DAY), 0, 0, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (125, 1, 113, 1, 1, 1, 1001, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 21 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (126, 1, 113, 1, 1, 1, 1002, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 21 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (127, 1, 114, 1, 1, 1, 1001, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 25 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (128, 1, 114, 1, 1, 1, 1002, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 25 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (129, 1, 115, 1, 1, 1, 1001, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 28 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (130, 1, 115, 1, 1, 1, 1002, DATE_SUB(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 28 DAY), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `class_teacher_id` = VALUES(`class_teacher_id`),
  `date` = VALUES(`date`),
  `is_deleted` = 0,
  `student_is_present` = VALUES(`student_is_present`),
  `student_is_late` = VALUES(`student_is_late`),
  `student_is_expected` = 1,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 7. App Variables Baseline Row
-- ---------------------------------------------------------------------------
INSERT INTO `app_variables` (
  `app_variable_id`, `app_current_version`, `app_minimum_version`, `search_pending`, `last_modified_date`
) VALUES
  (1, 100, 100, 0, NOW(6))
ON DUPLICATE KEY UPDATE
  `app_current_version` = VALUES(`app_current_version`),
  `app_minimum_version` = VALUES(`app_minimum_version`),
  `last_modified_date` = VALUES(`last_modified_date`);

COMMIT;
SET SQL_MODE=@OLD_SQL_MODE;
