-- Seed: 03_demo_stage1.sql
-- Deterministic, zero-PII synthetic Stage 1 fixtures for local/CI/conformance verification:
--   1) All remaining 11-role & sub-tier demo accounts (`@aya.example.test` / `AyaDemo!2026`),
--   2) Pending 4-stage self-registration in School 1 Admin Approval Queue,
--   3) 7-level App Structure (`stream -> courses -> course_year -> course_sem -> course_unit -> subjects -> chapters`),
--   4) School Structure (`school_class`, `school_div`, `division_monitor`, `classroom_location`, `classroom_occupied`, teacher allocations),
--   5) 8-Pillar DMS 2.0 nested department folders, checklists, pending/verified docs, physical custody vault, Dak dispatch register, and Compliance Expiry Radar items (6d, 12d, 18d, 27d).
-- 100% idempotent on replay with FOREIGN_KEY_CHECKS = 1.

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 1;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

START TRANSACTION;

-- ---------------------------------------------------------------------------
-- 1. Remaining 11-Role Demo Users (`AyaDemo!2026`) & Pending Onboarding User
-- ---------------------------------------------------------------------------
INSERT INTO `users` (
  `user_id`, `profile_id`, `email`, `name`, `phone`, `country_code`,
  `password_hash`, `user_blocked`, `user_is`, `otp_verified`, `date_created`, `date_modified`
) VALUES
  (110, 'aya-demo-110', 'junior.aarav@aya.example.test', 'Aarav Verma', '+910000000010', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'junior_kids', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (111, 'aya-demo-111', 'teacher.subject@aya.example.test', 'Priya Deshmukh', '+910000000011', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'teacher', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (112, 'aya-demo-112', 'staff.registrar@aya.example.test', 'Neha Joshi', '+910000000012', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'staff', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (113, 'aya-demo-113', 'staff.hr@aya.example.test', 'Ritu Menon', '+910000000013', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'staff', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (114, 'aya-demo-114', 'staff.accounts@aya.example.test', 'Suresh Iyer', '+910000000014', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'staff', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (115, 'aya-demo-115', 'staff.transport@aya.example.test', 'Rajesh Sawant', '+910000000015', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'staff', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (116, 'aya-demo-116', 'trustee.kulkarni@aya.example.test', 'Anand Kulkarni', '+910000000016', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'trustee', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (117, 'aya-demo-117', 'alumni.sana@aya.example.test', 'Sana Shaikh', '+910000000017', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'ex_student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (118, 'aya-demo-118', 'founder.main@aya.example.test', 'Shamik Founder', '+910000000018', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'main_admin', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (119, 'aya-demo-119', 'guest.visitor@aya.example.test', 'Guest Explorer', '+910000000019', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'guest', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (120, 'aya-demo-120', 'pending.parent@aya.example.test', 'Kiran Rao', '+910000000020', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'guardian', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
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
  (110, 1, 110, 'junior_kids', 'junior_kids', 'ARV', 'Aarav', '', 'Verma', 'male', '2020-04-12', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (111, 1, 111, 'teacher', 'teacher', 'PRD', 'Priya', '', 'Deshmukh', 'female', '1993-06-18', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (112, 1, 112, 'staff', 'staff', 'NHJ', 'Neha', '', 'Joshi', 'female', '1990-02-09', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (113, 1, 113, 'staff', 'staff', 'RTM', 'Ritu', '', 'Menon', 'female', '1988-09-21', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (114, 1, 114, 'staff', 'staff', 'SRI', 'Suresh', '', 'Iyer', 'male', '1985-11-30', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (115, 1, 115, 'staff', 'staff', 'RJS', 'Rajesh', '', 'Sawant', 'male', '1983-05-14', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (116, 1, 116, 'trustee', 'trustee', 'ANK', 'Anand', '', 'Kulkarni', 'male', '1970-01-25', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (117, 1, 117, 'ex_student', 'ex_student', 'SNS', 'Sana', '', 'Shaikh', 'female', '2006-08-03', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (118, 1, 118, 'main_admin', 'main_admin', 'SMF', 'Shamik', '', 'Founder', 'male', '1992-07-07', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `school_id` = VALUES(`school_id`),
  `user_id` = VALUES(`user_id`),
  `primary_account_type` = VALUES(`primary_account_type`),
  `default_account_type` = VALUES(`default_account_type`),
  `first_name` = VALUES(`first_name`),
  `last_name` = VALUES(`last_name`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 2. 7-Level App Structure (`stream -> courses -> course_year -> course_sem -> course_unit -> subjects -> chapters`)
-- ---------------------------------------------------------------------------
INSERT INTO `course_year` (
  `course_year_id`, `course_year_title`, `course_year_abbreviation`, `course_id`,
  `has_course_sem`, `course_year_description`, `is_deleted`, `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (3, 'Kindergarten', 'KG', 1, 0, 'Early Years Visual Learning Stage', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `course_year_title` = VALUES(`course_year_title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `course_sem` (
  `course_sem_id`, `course_sem_title`, `course_sem_abbreviation`, `course_sem_description`,
  `course_year_id`, `has_course_unit`, `is_deleted`, `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (1, 'Term 1 (Apr - Sep)', 'T1', 'First academic semester for Grade 5', 1, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 'Term 2 (Oct - Mar)', 'T2', 'Second academic semester for Grade 5', 1, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `course_sem_title` = VALUES(`course_sem_title`),
  `has_course_unit` = VALUES(`has_course_unit`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

UPDATE `course_year` SET `has_course_sem` = 1, `current_course_sem_id` = 1 WHERE `course_year_id` = 1;

INSERT INTO `course_unit` (
  `course_unit_id`, `course_sem_id`, `course_unit_title`, `course_unit_abbreviation`,
  `course_unit_description`, `is_deleted`, `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Unit 1: Number Systems & Fractions', 'U1', 'Core arithmetic and rational representations', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 1, 'Unit 2: Language & Reading Fluency', 'U2', 'Reading comprehension and grammar foundations', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `course_unit_title` = VALUES(`course_unit_title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

UPDATE `course_sem` SET `current_course_unit_id` = 1 WHERE `course_sem_id` = 1;

INSERT INTO `subjects` (
  `subject_id`, `is_optional`, `subject_title`, `subject_abb`, `subject_description`,
  `course_id`, `course_year_id`, `has_course_sem`, `has_course_unit`, `is_deleted`,
  `date_created`, `date_modified`, `created_by_user_prime_id`
) VALUES
  (3, 0, 'English Literature', 'ENG', 'Core English reading and composition for Grade 5', 1, 1, 1, 1, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000', 106)
ON DUPLICATE KEY UPDATE
  `subject_title` = VALUES(`subject_title`),
  `has_course_sem` = 1,
  `has_course_unit` = 1,
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

UPDATE `subjects` SET `has_course_sem` = 1, `has_course_unit` = 1 WHERE `subject_id` = 1;

INSERT INTO `subject_course_sem` (`subject_course_sem_id`, `subject_id`, `course_sem_id`, `date_created`, `date_modified`)
VALUES
  (1, 1, 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 3, 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE `date_modified` = VALUES(`date_modified`);

INSERT INTO `subject_course_unit` (`subject_course_unit_id`, `subject_id`, `course_unit_id`, `date_created`, `date_modified`)
VALUES
  (1, 1, 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 3, 2, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE `date_modified` = VALUES(`date_modified`);

INSERT INTO `chapters` (
  `chapter_id`, `chapter_title`, `chapter_description`, `subject_id`, `chapter_position`,
  `is_deleted`, `quiz_difficulty_gradient`, `created_by_user_prime_id`, `created_by_user_account_id`,
  `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (3, 'Storytelling & Reading Comprehension', 'Narrative structure, inference, and vocabulary in context.', 3, 1, 0, 925, 111, 3011, 'teacher_type_b', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `chapter_title` = VALUES(`chapter_title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 3. School Structure (Junior KG Class/Division, Classrooms, Monitors, Allocations, Bus)
-- ---------------------------------------------------------------------------
INSERT INTO `school_class` (
  `school_class_id`, `course_year_id`, `school_id`, `class_name`, `class_description`,
  `academic_year_start`, `academic_year_end`, `student_chat_room`, `guardian_chat_room`,
  `class_abb`, `is_class_expired`, `is_deleted`, `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (3, 3, 1, 'Kindergarten', 'Aya Demo Academy Junior Kids Visual OS Class', '2026-04-01', '2027-03-31', '', '', 'KG', 0, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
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
  (3, 1, 3, 0, '', '', 'KG-A', 'Junior Kids Visual Division A', 'KGA', 0, 0, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `div_name` = VALUES(`div_name`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 4. Remaining Role Records (Junior Kids, Subject Teacher, Staff A/B/C/D, Trustee, Alumni, Main)
-- ---------------------------------------------------------------------------
INSERT INTO `prime_students` (
  `student_id`, `roll_number`, `prime_id`, `user_sub_account_type`, `school_student_reg_id`,
  `school_id`, `school_div_id`, `school_class_id`, `student_lat`, `student_lan`, `location_tracking`,
  `student_sex`, `student_abb`, `student_first_name`, `student_middle_name`, `student_last_name`,
  `is_junior`, `student_email_address`, `student_phone_number`, `student_activate_app`, `is_deleted`,
  `created_by_user_prime_id`, `date_of_birth`, `date_created`, `date_modified`
) VALUES
  (1010, 1, 110, 'junior_kids', 'AYA-S1-KG-01', 1, 3, 3, 0.0, 0.0, 0, 'male', 'ARV', 'Aarav', '', 'Verma', 1, 'junior.aarav@aya.example.test', '+910000000010', 1, 0, 106, '2020-04-12', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `user_sub_account_type` = VALUES(`user_sub_account_type`),
  `is_junior` = 1,
  `school_div_id` = VALUES(`school_div_id`),
  `school_class_id` = VALUES(`school_class_id`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `employees` (
  `employee_id`, `employee_reg_id`, `user_prime_id`, `school_id`, `user_account_id`, `user_sub_account_type`,
  `shift_start_time`, `shift_end_time`, `number_of_working_hours`, `enable_auto_attendance`,
  `has_hourly_attendance`, `has_performance_reviews`, `is_deleted`, `date_of_birth`, `employee_sex`,
  `date_created`, `date_modified`
) VALUES
  (11, 'EMP-S1-011', 111, 1, 3011, 'teacher_type_b', '08:15:00', '15:00:00', 7, 0, 1, 1, 0, '1993-06-18', 'female', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (12, 'EMP-S1-012', 112, 1, 6001, 'staff_type_a', '08:30:00', '16:30:00', 8, 0, 1, 1, 0, '1990-02-09', 'female', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (13, 'EMP-S1-013', 113, 1, 6002, 'staff_type_b', '08:30:00', '16:30:00', 8, 0, 1, 1, 0, '1988-09-21', 'female', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (14, 'EMP-S1-014', 114, 1, 6003, 'staff_type_c', '08:30:00', '16:30:00', 8, 0, 1, 1, 0, '1985-11-30', 'male', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (15, 'EMP-S1-015', 115, 1, 6004, 'staff_type_d', '07:30:00', '15:30:00', 8, 0, 1, 1, 0, '1983-05-14', 'male', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `user_sub_account_type` = VALUES(`user_sub_account_type`),
  `has_hourly_attendance` = 1,
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `prime_teachers` (
  `teacher_id`, `prime_id`, `user_sub_account_type`, `employee_id`, `school_id`, `is_class_teacher`,
  `teacher_abb`, `teacher_first_name`, `teacher_middle_name`, `teacher_last_name`,
  `teacher_email_address`, `teacher_phone_number`, `teacher_activate_app`, `is_deleted`,
  `teacher_job_title`, `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (3011, 111, 'teacher_type_b', 11, 1, 0, 'PRD', 'Priya', '', 'Deshmukh', 'teacher.subject@aya.example.test', '+910000000011', 1, 0, 'English Subject Teacher', 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `user_sub_account_type` = VALUES(`user_sub_account_type`),
  `is_class_teacher` = 0,
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `prime_staff` (
  `staff_id`, `prime_id`, `user_sub_account_type`, `employee_id`, `school_id`, `contacts_set`,
  `staff_has_image`, `staff_image_link`, `staff_abb`, `staff_first_name`, `staff_middle_name`, `staff_last_name`,
  `staff_email_address`, `staff_phone_number`, `staff_local_address`, `staff_receive_sms_notification`,
  `staff_activate_app`, `is_deleted`, `is_public`, `staff_job_title`, `staff_qualification`, `staff_bio`,
  `staff_since`, `medical_information_is_uploaded`, `created_by_user_prime_id`, `created_by_user_account_id`,
  `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (6001, 112, 'staff_type_a', 12, 1, 1, 0, '', 'NHJ', 'Neha', '', 'Joshi', 'staff.registrar@aya.example.test', '+910000000012', '100 Vidya Vihar Marg, Powai, Mumbai 400076', 0, 1, 0, 1, 'Admissions & Registrar Officer', 'B.Com', 'Manages admissions dossiers, physical TC vault, and Dak register.', '2024-06-01', 1, 106, 5001, 'school_admin', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (6002, 113, 'staff_type_b', 13, 1, 1, 0, '', 'RTM', 'Ritu', '', 'Menon', 'staff.hr@aya.example.test', '+910000000013', '100 Vidya Vihar Marg, Powai, Mumbai 400076', 0, 1, 0, 1, 'HR & Establishment Manager', 'MBA HR', 'Manages staff personnel dossiers, background checks, and leave records.', '2024-06-01', 1, 106, 5001, 'school_admin', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (6003, 114, 'staff_type_c', 14, 1, 1, 0, '', 'SRI', 'Suresh', '', 'Iyer', 'staff.accounts@aya.example.test', '+910000000014', '100 Vidya Vihar Marg, Powai, Mumbai 400076', 0, 1, 0, 1, 'Accounts & Finance Officer', 'M.Com CA-Inter', 'Manages fee concessions, vendor invoices, and cashflow vouchers.', '2024-06-01', 1, 106, 5001, 'school_admin', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (6004, 115, 'staff_type_d', 15, 1, 1, 0, '', 'RJS', 'Rajesh', '', 'Sawant', 'staff.transport@aya.example.test', '+910000000015', '100 Vidya Vihar Marg, Powai, Mumbai 400076', 0, 1, 0, 1, 'Transport & Compliance Officer', 'B.Sc', 'Manages school bus fleet compliance, fire NOCs, and estate operations.', '2024-06-01', 1, 106, 5001, 'school_admin', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `user_sub_account_type` = VALUES(`user_sub_account_type`),
  `staff_job_title` = VALUES(`staff_job_title`),
  `staff_local_address` = VALUES(`staff_local_address`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `prime_trustee` (
  `trustee_id`, `user_prime_id`, `is_deleted`, `school_id`, `user_sub_account_type`,
  `trustee_has_image`, `trustee_image_link`, `trustee_first_name`, `trustee_middle_name`, `trustee_last_name`,
  `trustee_abb`, `trustee_job_title`, `trustee_email_address`, `trustee_phone_number`, `date_of_birth`,
  `contacts_set`, `trustee_app_activate`, `trustee_receive_sms_notification`, `trustee_local_address`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_account_type`, `date_created`, `date_modified`
) VALUES
  (7001, 116, 0, 1, 'trustee', 0, '', 'Anand', '', 'Kulkarni', 'ANK', 'Managing Trustee', 'trustee.kulkarni@aya.example.test', '+910000000016', '1970-01-25', 1, 1, 0, '100 Vidya Vihar Marg, Powai, Mumbai 400076', 106, 5001, 'school_admin', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `user_sub_account_type` = VALUES(`user_sub_account_type`),
  `trustee_local_address` = VALUES(`trustee_local_address`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `ex_student_class` (
  `ex_student_class_id`, `school_id`, `class_name`, `class_abb`, `is_deleted`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Alumni Batch 2024', 'A24', 0, 106, 5001, 'school_admin', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE `class_name` = VALUES(`class_name`), `is_deleted` = 0;

INSERT INTO `ex_student_division` (
  `ex_student_division_id`, `ex_student_class_id`, `school_id`, `division_name`, `division_abb`, `is_deleted`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 'Batch 2024 - Division A', '24A', 0, 106, 5001, 'school_admin', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE `division_name` = VALUES(`division_name`), `is_deleted` = 0;

INSERT INTO `prime_ex_students` (
  `ex_student_id`, `school_id`, `ex_student_class_id`, `ex_student_division_id`, `user_prime_id`,
  `user_sub_account_type`, `contacts_set`, `is_deleted`, `ex_student_activate_app`,
  `ex_student_first_name`, `ex_student_middle_name`, `ex_student_last_name`, `ex_student_abb`,
  `ex_student_phone_number`, `ex_student_email_address`, `is_featured_alumnia`, `date_of_birth`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (8001, 1, 1, 1, 117, 'ex_student', 1, 0, 1, 'Sana', '', 'Shaikh', 'SNS', '+910000000017', 'alumni.sana@aya.example.test', 1, '2006-08-03', 106, 5001, 'school_admin', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `user_sub_account_type` = VALUES(`user_sub_account_type`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `prime_main` (
  `main_id`, `user_prime_id`, `user_sub_account_type`, `created_by_user_prime_id`,
  `created_by_user_account_id`, `created_by_user_account_type`, `main_has_image`, `main_image_link`,
  `main_first_name`, `main_middle_name`, `main_last_name`, `main_abb`, `main_job_title`,
  `main_email_address`, `main_phone_number`, `main_local_address`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (10, 118, 'main_admin', 106, 5001, 'school_admin', 0, '', 'Shamik', '', 'Founder', 'SMF', 'Founder Super-Admin', 'founder.main@aya.example.test', '+910000000018', 'Aya Platform HQ', 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `user_sub_account_type` = VALUES(`user_sub_account_type`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- Pending Self-Registration in School 1 Approval Queue
INSERT INTO `aya_registration_requests` (
  `registration_id`, `user_id`, `stage`, `school_id`, `requested_role`, `requested_sub_role`,
  `metadata_json`, `reviewer_prime_id`, `reviewer_notes`, `approved_prime_id`, `decided_at`, `created_at`, `updated_at`
) VALUES
  (1, 120, 'school_role_selected', 1, 'guardian', 'guardian_type_a', JSON_OBJECT('student_id', 1001, 'relation', 'Father', 'first_name', 'Kiran', 'last_name', 'Rao'), NULL, NULL, NULL, NULL, '2026-01-02 09:00:00.000000', '2026-01-02 09:05:00.000000')
ON DUPLICATE KEY UPDATE
  `user_id` = VALUES(`user_id`),
  `school_id` = VALUES(`school_id`),
  `requested_role` = VALUES(`requested_role`),
  `requested_sub_role` = VALUES(`requested_sub_role`);

-- ---------------------------------------------------------------------------
-- 5. School Structure Details (Classrooms, Occupancy, Monitors, Allocations, School Bus)
-- ---------------------------------------------------------------------------
INSERT INTO `classroom_location` (
  `class_room_location_id`, `school_id`, `class_room_title`, `class_room_description`,
  `x1_lat`, `x1_lan`, `x2_lat`, `x2_lan`, `x3_lat`, `x3_lan`, `x4_lat`, `x4_lan`,
  `floor`, `class_room_lat`, `class_room_lan`, `class_room_has_image`, `class_room_image_link`,
  `class_room_abb`, `is_occupied`, `is_deleted`, `created_by_user_prime_id`,
  `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (3, 1, 'Room 102 - Language Studio', 'English & Literature Classroom', 0, 0, 0, 0, 0, 0, 0, 0, '1', 0, 0, 0, '', '102', 1, 0, 106, 5001, 'school_admin', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `class_room_title` = VALUES(`class_room_title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `classroom_occupied` (`classroom_occupied_id`, `class_room_location_id`, `school_div_id`)
VALUES (1, 1, 1)
ON DUPLICATE KEY UPDATE `class_room_location_id` = VALUES(`class_room_location_id`), `school_div_id` = VALUES(`school_div_id`);

INSERT INTO `division_monitor` (
  `division_monitor_id`, `school_id`, `school_class_id`, `school_div_id`, `student_id`, `is_deleted`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1, 1001, 0, 104, 3001, 'teacher', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE `student_id` = VALUES(`student_id`), `is_deleted` = 0;

UPDATE `school_div` SET `division_monitor_selected` = 1 WHERE `school_div_id` = 1;
UPDATE `prime_students` SET `is_monitor` = 1 WHERE `student_id` = 1001;

INSERT INTO `subject_teachers` (`subject_teacher_id`, `teacher_id`, `school_id`, `subject_id`, `is_deleted`, `date_created`, `date_modified`)
VALUES
  (1, 3001, 1, 1, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 3011, 1, 3, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE `is_deleted` = 0;

INSERT INTO `school_class_teachers` (`school_class_teacher_id`, `school_id`, `school_class_id`, `teacher_id`, `is_deleted`, `date_created`, `date_modified`)
VALUES
  (1, 1, 1, 3001, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 1, 1, 3011, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE `is_deleted` = 0;

INSERT INTO `school_div_teachers` (`school_div_teacher_id`, `school_id`, `school_div_id`, `teacher_id`, `subject_id`, `is_deleted`, `date_created`, `date_modified`)
VALUES
  (3, 1, 1, 3011, 3, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE `is_deleted` = 0;

-- Realistic Mon-Fri Weekly Timetable Template for School 1 (Division 5-A & Kindergarten KG-A)
UPDATE `timetable_template` SET `class_room_location_id` = 1 WHERE `timetable_template_id` = 1;

INSERT INTO `timetable_template` (
  `timetable_template_id`, `is_break`, `period_number`, `day_number`, `start_time`, `end_time`,
  `school_id`, `school_div_id`, `teacher_id`, `class_room_location_id`, `subject_id`, `is_deleted`,
  `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (101, 0, 1, 2, '08:30:00', '09:15:00', 1, 1, 3001, 1, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (102, 0, 1, 3, '08:30:00', '09:15:00', 1, 1, 3001, 1, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (103, 0, 1, 4, '08:30:00', '09:15:00', 1, 1, 3001, 1, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (104, 0, 1, 5, '08:30:00', '09:15:00', 1, 1, 3001, 1, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (105, 0, 2, 1, '09:15:00', '10:00:00', 1, 1, 3011, 3, 3, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (106, 0, 2, 2, '09:15:00', '10:00:00', 1, 1, 3011, 3, 3, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (107, 0, 2, 3, '09:15:00', '10:00:00', 1, 1, 3011, 3, 3, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (108, 0, 2, 4, '09:15:00', '10:00:00', 1, 1, 3011, 3, 3, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (109, 0, 2, 5, '09:15:00', '10:00:00', 1, 1, 3011, 3, 3, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (110, 1, 3, 1, '10:00:00', '10:15:00', 1, 1, NULL, NULL, NULL, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (111, 1, 3, 2, '10:00:00', '10:15:00', 1, 1, NULL, NULL, NULL, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (112, 1, 3, 3, '10:00:00', '10:15:00', 1, 1, NULL, NULL, NULL, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (113, 1, 3, 4, '10:00:00', '10:15:00', 1, 1, NULL, NULL, NULL, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (114, 1, 3, 5, '10:00:00', '10:15:00', 1, 1, NULL, NULL, NULL, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (115, 0, 4, 1, '10:15:00', '11:00:00', 1, 1, 3001, 1, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (116, 0, 4, 2, '10:15:00', '11:00:00', 1, 1, 3001, 1, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (117, 0, 4, 3, '10:15:00', '11:00:00', 1, 1, 3001, 1, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (118, 0, 4, 4, '10:15:00', '11:00:00', 1, 1, 3001, 1, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (119, 0, 4, 5, '10:15:00', '11:00:00', 1, 1, 3001, 1, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (120, 0, 5, 1, '11:50:00', '12:35:00', 1, 1, 3011, 3, 3, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (121, 0, 5, 2, '11:50:00', '12:35:00', 1, 1, 3011, 3, 3, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (122, 0, 5, 3, '11:50:00', '12:35:00', 1, 1, 3011, 3, 3, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (123, 0, 5, 4, '11:50:00', '12:35:00', 1, 1, 3011, 3, 3, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (124, 0, 5, 5, '11:50:00', '12:35:00', 1, 1, 3011, 3, 3, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (130, 0, 1, 1, '09:00:00', '09:40:00', 1, 3, 3011, 3, 3, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (131, 0, 1, 2, '09:00:00', '09:40:00', 1, 3, 3011, 3, 3, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (132, 0, 1, 3, '09:00:00', '09:40:00', 1, 3, 3011, 3, 3, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (133, 0, 1, 4, '09:00:00', '09:40:00', 1, 3, 3011, 3, 3, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (134, 0, 1, 5, '09:00:00', '09:40:00', 1, 3, 3011, 3, 3, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (135, 0, 2, 1, '10:00:00', '10:40:00', 1, 3, 3001, 1, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (136, 0, 2, 2, '10:00:00', '10:40:00', 1, 3, 3001, 1, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (137, 0, 2, 3, '10:00:00', '10:40:00', 1, 3, 3001, 1, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (138, 0, 2, 4, '10:00:00', '10:40:00', 1, 3, 3001, 1, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (139, 0, 2, 5, '10:00:00', '10:40:00', 1, 3, 3001, 1, 1, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `is_break` = VALUES(`is_break`),
  `period_number` = VALUES(`period_number`),
  `day_number` = VALUES(`day_number`),
  `start_time` = VALUES(`start_time`),
  `end_time` = VALUES(`end_time`),
  `teacher_id` = VALUES(`teacher_id`),
  `class_room_location_id` = VALUES(`class_room_location_id`),
  `subject_id` = VALUES(`subject_id`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `school_bus` (
  `school_bus_id`, `school_id`, `bus_name`, `bus_abb`, `is_deleted`, `is_operational`, `has_driver`, `capacity`,
  `manufacture_name`, `model_name`, `created_by_user_prime_id`, `created_by_user_account_id`,
  `created_by_user_sub_account_type`, `date_of_manufacture`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Bus 01 - North Campus Route', 'B01', 0, 1, 1, 40, 'Tata', 'Starbus Skool', 115, 6004, 'staff_type_d', '2022-05-01', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE `bus_name` = VALUES(`bus_name`), `is_deleted` = 0;

-- ---------------------------------------------------------------------------
-- 6. 8-Pillar DMS 2.0 Department Folders, Checklists, Dossiers, Custody, Dak & Compliance Radar
-- ---------------------------------------------------------------------------
INSERT INTO `dms_folders` (
  `folder_id`, `school_id`, `parent_folder_id`, `school_class_id`, `school_div_id`,
  `name`, `category`, `visibility_scope`, `created_by_prime_id`, `is_deleted`, `created_at`, `updated_at`
) VALUES
  (10, 1, NULL, NULL, NULL, 'Admissions & Student Dossiers', 'admissions', 'admissions_office', 112, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (11, 1, 10, 1, NULL, '2026-27 Grade 5 Admissions', 'admissions', 'admissions_office', 112, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (12, 1, NULL, NULL, NULL, 'HR Personnel & Background Checks', 'hr', 'hr_confidential', 113, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (13, 1, NULL, NULL, NULL, 'Accounts & Vendor Vouchers', 'accounts', 'accounts_finance', 114, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (14, 1, NULL, NULL, NULL, 'Transport & Statutory Compliance', 'compliance', 'operations_compliance', 115, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (15, 1, NULL, NULL, NULL, 'Exam Cell Confidential Vault', 'exam_paper', 'exam_confidential', 105, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `parent_folder_id` = VALUES(`parent_folder_id`),
  `name` = VALUES(`name`),
  `visibility_scope` = VALUES(`visibility_scope`),
  `is_deleted` = 0,
  `updated_at` = VALUES(`updated_at`);

INSERT INTO `dms_requirements` (
  `requirement_id`, `school_id`, `target_role`, `school_class_id`, `department_scope`,
  `title`, `category`, `is_mandatory`, `requires_expiry`, `requires_physical_original`,
  `is_deleted`, `created_by_prime_id`, `created_at`, `updated_at`
) VALUES
  (1, 1, 'student', 1, 'admissions_office', 'Student Birth Certificate', 'identity', 1, 0, 0, 0, 112, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 1, 'student', 1, 'admissions_office', 'Original Previous School Transfer Certificate', 'transfer_certificate', 1, 0, 1, 0, 112, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (3, 1, 'staff', NULL, 'hr_confidential', 'Staff POCSO & Police Background Check', 'background_check', 1, 1, 0, 0, 113, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (4, 1, 'vendor', NULL, 'accounts_finance', 'Vendor GST Invoice & Payment Voucher', 'voucher', 1, 0, 0, 0, 114, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (5, 1, 'school_bus', NULL, 'operations_compliance', 'School Bus RTO Fitness Certificate', 'fleet_compliance', 1, 1, 1, 0, 115, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `department_scope` = VALUES(`department_scope`),
  `is_mandatory` = VALUES(`is_mandatory`),
  `is_deleted` = 0,
  `updated_at` = VALUES(`updated_at`);

INSERT INTO `dms_documents` (
  `document_id`, `school_id`, `folder_id`, `school_class_id`, `school_div_id`,
  `title`, `description`, `category`, `visibility_scope`, `requirement_id`,
  `owner_entity_type`, `owner_entity_id`, `verification_status`, `verified_by_prime_id`,
  `verified_at`, `rejection_reason`, `expires_at`, `reminder_days_before`,
  `current_version_id`, `version_count`, `created_by_user_id`, `created_by_prime_id`, `created_by_role`,
  `is_deleted`, `deleted_at`, `created_at`, `updated_at`
) VALUES
  (10, 1, 11, 1, 1, 'Asha Patel Birth Certificate', 'Verified municipal birth certificate scan.', 'identity', 'admissions_office', 1, 'student', 1001, 'verified', 112, '2026-01-03 10:00:00.000000', NULL, NULL, 30, NULL, 1, 112, 112, 'staff', 0, NULL, '2026-01-02 10:00:00.000000', '2026-01-03 10:00:00.000000'),
  (11, 1, 11, 1, 1, 'Rohan Patel Birth Certificate Scan', 'Submitted by parent, pending registrar verification.', 'identity', 'admissions_office', 1, 'student', 1002, 'pending_review', NULL, NULL, NULL, NULL, 30, NULL, 1, 103, 103, 'guardian', 0, NULL, '2026-01-04 10:00:00.000000', '2026-01-04 10:00:00.000000'),
  (12, 1, 12, NULL, NULL, 'Staff Police Check - Priya Deshmukh', 'Annual police verification & POCSO clearance.', 'background_check', 'hr_confidential', 3, 'staff', 111, 'verified', 113, '2026-01-03 11:00:00.000000', NULL, DATE_ADD(CURDATE(), INTERVAL 27 DAY), 30, NULL, 1, 113, 113, 'staff', 0, NULL, '2026-01-03 11:00:00.000000', NOW(6)),
  (13, 1, 13, NULL, NULL, 'Lab Consumables Vendor Invoice #INV-2026-88', 'Tax invoice attached to monthly cashflow ledger.', 'voucher', 'accounts_finance', 4, 'cash_flow', 1, 'verified', 114, '2026-01-05 12:00:00.000000', NULL, NULL, 30, NULL, 1, 114, 114, 'staff', 0, NULL, '2026-01-05 12:00:00.000000', '2026-01-05 12:00:00.000000'),
  (14, 1, 14, NULL, NULL, 'Bus 01 RTO Fitness Certificate', 'Annual RTO fitness certificate for Bus 01.', 'fleet_compliance', 'operations_compliance', 5, 'school_bus', 1, 'verified', 115, '2026-01-03 09:00:00.000000', NULL, DATE_ADD(CURDATE(), INTERVAL 6 DAY), 30, NULL, 1, 115, 115, 'staff', 0, NULL, '2026-01-03 09:00:00.000000', NOW(6)),
  (15, 1, 14, NULL, NULL, 'Campus Fire Safety NOC 2026', 'Municipal fire department annual safety clearance.', 'statutory_noc', 'operations_compliance', NULL, 'school', 1, 'verified', 115, '2026-01-03 09:30:00.000000', NULL, DATE_ADD(CURDATE(), INTERVAL 18 DAY), 30, NULL, 1, 115, 115, 'staff', 0, NULL, '2026-01-03 09:30:00.000000', NOW(6)),
  (16, 1, 14, NULL, NULL, 'Bus 01 Commercial Insurance Policy', 'Comprehensive school bus transit policy.', 'fleet_compliance', 'operations_compliance', NULL, 'school_bus', 1, 'verified', 115, '2026-01-03 09:45:00.000000', NULL, DATE_ADD(CURDATE(), INTERVAL 12 DAY), 30, NULL, 1, 115, 115, 'staff', 0, NULL, '2026-01-03 09:45:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `folder_id` = VALUES(`folder_id`),
  `title` = VALUES(`title`),
  `visibility_scope` = VALUES(`visibility_scope`),
  `requirement_id` = VALUES(`requirement_id`),
  `owner_entity_type` = VALUES(`owner_entity_type`),
  `owner_entity_id` = VALUES(`owner_entity_id`),
  `verification_status` = VALUES(`verification_status`),
  `expires_at` = VALUES(`expires_at`),
  `is_deleted` = 0,
  `deleted_at` = NULL,
  `updated_at` = VALUES(`updated_at`);

INSERT INTO `dms_document_versions` (
  `version_id`, `document_id`, `school_id`, `version_number`, `storage_driver`,
  `storage_key`, `original_filename`, `mime_type`, `byte_size`, `sha256_checksum`,
  `uploaded_by_user_id`, `uploaded_by_prime_id`, `created_at`
) VALUES
  (10, 10, 1, 1, 'local', 'schools/1/docs/10/v1_asha_birth_cert.pdf', 'asha-birth-certificate.pdf', 'application/pdf', 512, 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', 112, 112, '2026-01-02 10:00:00.000000'),
  (11, 11, 1, 1, 'local', 'schools/1/docs/11/v1_rohan_birth_cert.pdf', 'rohan-birth-certificate.pdf', 'application/pdf', 512, 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', 103, 103, '2026-01-04 10:00:00.000000'),
  (12, 12, 1, 1, 'local', 'schools/1/docs/12/v1_priya_police_check.pdf', 'priya-police-check.pdf', 'application/pdf', 512, 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', 113, 113, '2026-01-03 11:00:00.000000'),
  (13, 13, 1, 1, 'local', 'schools/1/docs/13/v1_vendor_inv_88.pdf', 'vendor-invoice-2026-88.pdf', 'application/pdf', 512, 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', 114, 114, '2026-01-05 12:00:00.000000'),
  (14, 14, 1, 1, 'local', 'schools/1/docs/14/v1_bus01_fitness.pdf', 'bus01-fitness-2026.pdf', 'application/pdf', 512, 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', 115, 115, '2026-01-03 09:00:00.000000'),
  (15, 15, 1, 1, 'local', 'schools/1/docs/15/v1_fire_noc_2026.pdf', 'campus-fire-noc-2026.pdf', 'application/pdf', 512, 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', 115, 115, '2026-01-03 09:30:00.000000'),
  (16, 16, 1, 1, 'local', 'schools/1/docs/16/v1_bus01_insurance.pdf', 'bus01-insurance-2026.pdf', 'application/pdf', 512, 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', 115, 115, '2026-01-03 09:45:00.000000')
ON DUPLICATE KEY UPDATE
  `storage_key` = VALUES(`storage_key`),
  `original_filename` = VALUES(`original_filename`),
  `mime_type` = VALUES(`mime_type`);

UPDATE `dms_documents` SET `current_version_id` = 10 WHERE `document_id` = 10;
UPDATE `dms_documents` SET `current_version_id` = 11 WHERE `document_id` = 11;
UPDATE `dms_documents` SET `current_version_id` = 12 WHERE `document_id` = 12;
UPDATE `dms_documents` SET `current_version_id` = 13 WHERE `document_id` = 13;
UPDATE `dms_documents` SET `current_version_id` = 14 WHERE `document_id` = 14;
UPDATE `dms_documents` SET `current_version_id` = 15 WHERE `document_id` = 15;
UPDATE `dms_documents` SET `current_version_id` = 16 WHERE `document_id` = 16;

INSERT INTO `dms_entity_links` (
  `link_id`, `school_id`, `document_id`, `entity_type`, `entity_id`, `created_by_prime_id`, `created_at`
) VALUES
  (10, 1, 10, 'student', 1001, 112, '2026-01-02 10:00:00.000000'),
  (11, 1, 11, 'student', 1002, 103, '2026-01-04 10:00:00.000000'),
  (12, 1, 12, 'staff', 111, 113, '2026-01-03 11:00:00.000000'),
  (13, 1, 13, 'cash_flow', 1, 114, '2026-01-05 12:00:00.000000'),
  (14, 1, 14, 'school_bus', 1, 115, '2026-01-03 09:00:00.000000'),
  (15, 1, 15, 'school', 1, 115, '2026-01-03 09:30:00.000000'),
  (16, 1, 16, 'school_bus', 1, 115, '2026-01-03 09:45:00.000000')
ON DUPLICATE KEY UPDATE
  `entity_type` = VALUES(`entity_type`),
  `entity_id` = VALUES(`entity_id`);

-- Physical Original Custody Vault Row (Original TC in Vault Rack ADM-R2-B4)
INSERT INTO `dms_physical_custody` (
  `custody_id`, `school_id`, `document_id`, `owner_entity_type`, `owner_entity_id`,
  `item_title`, `custody_status`, `vault_rack_code`, `received_by_prime_id`, `received_at`,
  `returned_to_name`, `returned_by_prime_id`, `returned_at`, `notes`, `created_at`, `updated_at`
) VALUES
  (1, 1, 10, 'student', 1001, 'Original Transfer Certificate', 'held_in_vault', 'ADM-R2-B4', 112, '2026-01-02 10:15:00.000000', NULL, NULL, NULL, 'Verified against previous school seal at Grade 5 admission counter.', '2026-01-02 10:15:00.000000', '2026-01-02 10:15:00.000000')
ON DUPLICATE KEY UPDATE
  `vault_rack_code` = VALUES(`vault_rack_code`),
  `item_title` = VALUES(`item_title`),
  `updated_at` = VALUES(`updated_at`);

-- Statutory Inward / Outward Dak Dispatch Register Rows
INSERT INTO `dms_dispatch_register` (
  `dispatch_id`, `school_id`, `direction`, `academic_year`, `sequence_number`, `serial_code`,
  `category`, `subject`, `counterparty_name`, `counterparty_ref`, `document_id`,
  `assigned_to_prime_id`, `due_date`, `status`, `created_by_prime_id`, `created_at`, `updated_at`
) VALUES
  (1, 1, 'inward', '2026-27', 1, 'AYA/2026-27/IN/0001', 'education_dept', 'Annual RTE Admission Compliance Circular 2026-27', 'District Education Officer', 'DEO/CIR/2026/44', 1, 105, DATE_ADD(CURDATE(), INTERVAL 14 DAY), 'action_pending', 112, '2026-01-03 09:00:00.000000', '2026-01-03 09:00:00.000000'),
  (2, 1, 'outward', '2026-27', 1, 'AYA/2026-27/OUT/0001', 'board_circular', 'Grade 5 Enrolment & Faculty Return Submission', 'State Examination Board', 'SEB/RET/2026/09', 1, NULL, NULL, 'dispatched', 112, '2026-01-04 14:00:00.000000', '2026-01-04 14:00:00.000000')
ON DUPLICATE KEY UPDATE
  `subject` = VALUES(`subject`),
  `counterparty_name` = VALUES(`counterparty_name`),
  `updated_at` = VALUES(`updated_at`);

COMMIT;
SET SQL_MODE=@OLD_SQL_MODE;
