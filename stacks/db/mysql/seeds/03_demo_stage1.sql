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

-- Notices authored by Stage 1 staff/teacher personas (prime_users 111, 114, 115)
INSERT INTO `notify` (
  `notify_id`, `school_id`, `title`, `description`, `notify_has_image`,
  `notify_sent_date`, `notify_expiry_date`, `notify_sent`, `is_deleted`, `is_expired`,
  `notify_type`, `notify_created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (3, 1, 'Urgent: Bus 01 Route Timing Adjustment', 'Morning pickup at North Park Gate shifts 5 minutes earlier starting Monday (07:40 AM IST).', 0, DATE_SUB(NOW(6), INTERVAL 2 HOUR), DATE_ADD(NOW(6), INTERVAL 7 DAY), 1, 0, 0, 'school', 115, DATE_SUB(NOW(6), INTERVAL 2 HOUR), NOW(6)),
  (6, 1, 'Term 2 Fee Reminder & Receipt Portal', 'Families can review pending tuition statements and download verified receipts inside the Fees tab.', 0, DATE_SUB(NOW(6), INTERVAL 3 DAY), DATE_ADD(NOW(6), INTERVAL 21 DAY), 1, 0, 0, 'school', 114, DATE_SUB(NOW(6), INTERVAL 3 DAY), NOW(6)),
  (7, 1, 'Grade 5 Reading Week Book Exchange', 'Students are encouraged to bring one favourite storybook for Friday storytelling circle with Ms. Priya.', 0, DATE_SUB(NOW(6), INTERVAL 4 DAY), DATE_ADD(NOW(6), INTERVAL 14 DAY), 1, 0, 0, 'school', 111, DATE_SUB(NOW(6), INTERVAL 4 DAY), NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `description` = VALUES(`description`),
  `notify_sent_date` = VALUES(`notify_sent_date`),
  `notify_expiry_date` = VALUES(`notify_expiry_date`),
  `is_deleted` = 0,
  `is_expired` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `notify_school` (`notify_school_id`, `notify_id`)
VALUES (3, 3), (6, 6), (7, 7)
ON DUPLICATE KEY UPDATE `notify_id` = VALUES(`notify_id`);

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
UPDATE `timetable_daily` SET `subject_id` = 3, `teacher_id` = 3011 WHERE `timetable_daily_id` = 104;
UPDATE `timetable_template` SET `class_room_location_id` = 1 WHERE `timetable_template_id` = 1;

-- Assignment authored by Stage 1 subject teacher (teacher_id 3011, subject_id 3)
INSERT INTO `assignments` (
  `assignment_id`, `type`, `school_id`, `school_div_id`, `teacher_id`, `subject_id`, `school_class_id`,
  `title`, `description`, `link`, `is_expired`, `is_session_to_session`, `from_session_id`, `to_session_id`,
  `start_date`, `expiry_date`, `each_assignment_is_unique`, `has_student_online_submission`, `check_for_plagiarism`,
  `has_grading`, `passing_grade`, `max_grade`, `is_deleted`, `is_closed`, `start_notification_sent`,
  `expiring_notification_sent`, `created_by_user_prime_id`, `created_by_user_account_id`,
  `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (4, 'Division', 1, 1, 3011, 3, 1, 'Reading Inference Reflection', 'Write a short paragraph citing two story clues from Chapter 1.', NULL, 0, 0, 3, NULL, DATE_SUB(NOW(6), INTERVAL 2 DAY), DATE_ADD(NOW(6), INTERVAL 4 DAY), 0, 1, 0, 1, 40, 100, 0, 0, 1, 0, 111, 3011, 'teacher', DATE_SUB(NOW(6), INTERVAL 2 DAY), NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `expiry_date` = VALUES(`expiry_date`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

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
  (12, 1, 12, NULL, NULL, 'Staff Police Check - Priya Deshmukh', 'Annual police verification & POCSO clearance.', 'background_check', 'hr_confidential', 3, 'staff', 111, 'verified', 113, '2026-01-03 11:00:00.000000', NULL, DATE_ADD(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 27 DAY), 30, NULL, 1, 113, 113, 'staff', 0, NULL, '2026-01-03 11:00:00.000000', NOW(6)),
  (13, 1, 13, NULL, NULL, 'Lab Consumables Vendor Invoice #INV-2026-88', 'Tax invoice attached to monthly cashflow ledger.', 'voucher', 'accounts_finance', 4, 'cash_flow', 1, 'verified', 114, '2026-01-05 12:00:00.000000', NULL, NULL, 30, NULL, 1, 114, 114, 'staff', 0, NULL, '2026-01-05 12:00:00.000000', '2026-01-05 12:00:00.000000'),
  (14, 1, 14, NULL, NULL, 'Bus 01 RTO Fitness Certificate', 'Annual RTO fitness certificate for Bus 01.', 'fleet_compliance', 'operations_compliance', 5, 'school_bus', 1, 'verified', 115, '2026-01-03 09:00:00.000000', NULL, DATE_ADD(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 11 DAY), 30, NULL, 1, 115, 115, 'staff', 0, NULL, '2026-01-03 09:00:00.000000', NOW(6)),
  (15, 1, 14, NULL, NULL, 'Campus Fire Safety NOC 2026', 'Municipal fire department annual safety clearance.', 'statutory_noc', 'operations_compliance', NULL, 'school', 1, 'verified', 115, '2026-01-03 09:30:00.000000', NULL, DATE_ADD(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 18 DAY), 30, NULL, 1, 115, 115, 'staff', 0, NULL, '2026-01-03 09:30:00.000000', NOW(6)),
  (16, 1, 14, NULL, NULL, 'Bus 01 Commercial Insurance Policy', 'Comprehensive school bus transit policy.', 'fleet_compliance', 'operations_compliance', NULL, 'school_bus', 1, 'verified', 115, '2026-01-03 09:45:00.000000', NULL, DATE_ADD(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 12 DAY), 30, NULL, 1, 115, 115, 'staff', 0, NULL, '2026-01-03 09:45:00.000000', NOW(6))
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
  (10, 10, 1, 1, 'local', 'schools/1/docs/10/v1_asha_birth_cert.pdf', 'asha-birth-certificate.pdf', 'application/pdf', 2069, '0853d6a2e6bd0432ea500b175d756fafcf9812a7704f74a333a17523ca298983', 112, 112, '2026-01-02 10:00:00.000000'),
  (11, 11, 1, 1, 'local', 'schools/1/docs/11/v1_rohan_birth_cert.pdf', 'rohan-birth-certificate.pdf', 'application/pdf', 1973, '8b10c9c7951199e86e9ee4b9e7b1cdc4ce853734e3596a792ae6b88760f353de', 103, 103, '2026-01-04 10:00:00.000000'),
  (12, 12, 1, 1, 'local', 'schools/1/docs/12/v1_priya_police_check.pdf', 'priya-police-check.pdf', 'application/pdf', 1986, '4e7fdfa54ae381975a7a072654c1a0d9a46e76457bdefdc43a2381fc02f8201d', 113, 113, '2026-01-03 11:00:00.000000'),
  (13, 13, 1, 1, 'local', 'schools/1/docs/13/v1_vendor_inv_88.pdf', 'vendor-invoice-2026-88.pdf', 'application/pdf', 1987, 'fb11a93c69aee7c8c8839d16708d23bdfe6525ecfe0fbba31db5ac2a89d8501e', 114, 114, '2026-01-05 12:00:00.000000'),
  (14, 14, 1, 1, 'local', 'schools/1/docs/14/v1_bus01_fitness.pdf', 'bus01-fitness-2026.pdf', 'application/pdf', 2016, '8ba16c207af79e0e76bb15bd14b4a04fcef970280fd652666fcff293362f096d', 115, 115, '2026-01-03 09:00:00.000000'),
  (15, 15, 1, 1, 'local', 'schools/1/docs/15/v1_fire_noc_2026.pdf', 'campus-fire-noc-2026.pdf', 'application/pdf', 1940, '4babf2a75a0360d9477846262c7ad3c264de929ca18de44801fc3b00630dccab', 115, 115, '2026-01-03 09:30:00.000000'),
  (16, 16, 1, 1, 'local', 'schools/1/docs/16/v1_bus01_insurance.pdf', 'bus01-insurance-2026.pdf', 'application/pdf', 1926, 'ac9085a2903d8bc3f4be27439413eeb6827ef7d25bfec91450001d3ef143b810', 115, 115, '2026-01-03 09:45:00.000000')
ON DUPLICATE KEY UPDATE
  `storage_key` = VALUES(`storage_key`),
  `original_filename` = VALUES(`original_filename`),
  `mime_type` = VALUES(`mime_type`),
  `byte_size` = VALUES(`byte_size`),
  `sha256_checksum` = VALUES(`sha256_checksum`);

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
  (1, 1, 'inward', '2026-27', 1, 'AYA/2026-27/IN/0001', 'education_dept', 'Annual RTE Admission Compliance Circular 2026-27', 'District Education Officer', 'DEO/CIR/2026/44', 1, 105, DATE_ADD(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 14 DAY), 'action_pending', 112, '2026-01-03 09:00:00.000000', '2026-01-03 09:00:00.000000'),
  (2, 1, 'outward', '2026-27', 1, 'AYA/2026-27/OUT/0001', 'board_circular', 'Grade 5 Enrolment & Faculty Return Submission', 'State Examination Board', 'SEB/RET/2026/09', 1, NULL, NULL, 'dispatched', 112, '2026-01-04 14:00:00.000000', '2026-01-04 14:00:00.000000')
ON DUPLICATE KEY UPDATE
  `subject` = VALUES(`subject`),
  `counterparty_name` = VALUES(`counterparty_name`),
  `updated_at` = VALUES(`updated_at`);


-- ---------------------------------------------------------------------------
-- 7. Healthy School 1 Demo Roster Expansion (41 active students total)
--    Guardrail: Grade 5-A (school_div_id = 1) stays at EXACTLY 2 students
--    (1001 Asha & 1002 Rohan) for Stage3/conformance test assertions.
--    New cohorts: 5-B (14), 6-A (14), KG-A (+10 alongside 1010 Aarav = 11).
-- ---------------------------------------------------------------------------
INSERT INTO `school_class` (
  `school_class_id`, `course_year_id`, `school_id`, `class_name`, `class_description`,
  `academic_year_start`, `academic_year_end`, `student_chat_room`, `guardian_chat_room`,
  `class_abb`, `is_class_expired`, `is_deleted`, `created_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (4, 2, 1, 'Grade 6', 'Aya Demo Academy Grade 6', '2026-04-01', '2027-03-31', '', '', 'G6', 0, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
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
  (4, 1, 1, 0, '', '', '5-B', 'Grade 5 Division B', '5B', 1, 0, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (5, 1, 4, 0, '', '', '6-A', 'Grade 6 Division A', '6A', 1, 0, 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `div_name` = VALUES(`div_name`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `users` (
  `user_id`, `profile_id`, `email`, `name`, `phone`, `country_code`,
  `password_hash`, `user_blocked`, `user_is`, `otp_verified`, `date_created`, `date_modified`
) VALUES
  (1020, 'aya-demo-1020', 'student.1020@aya.example.test', 'Ananya Kulkarni', '+910000001020', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1021, 'aya-demo-1021', 'student.1021@aya.example.test', 'Vihaan Desai', '+910000001021', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1022, 'aya-demo-1022', 'student.1022@aya.example.test', 'Diya Nair', '+910000001022', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1023, 'aya-demo-1023', 'student.1023@aya.example.test', 'Arjun Mehta', '+910000001023', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1024, 'aya-demo-1024', 'student.1024@aya.example.test', 'Kavya Iyer', '+910000001024', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1025, 'aya-demo-1025', 'student.1025@aya.example.test', 'Reyansh Joshi', '+910000001025', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1026, 'aya-demo-1026', 'student.1026@aya.example.test', 'Ira Shah', '+910000001026', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1027, 'aya-demo-1027', 'student.1027@aya.example.test', 'Kabir Bhosale', '+910000001027', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1028, 'aya-demo-1028', 'student.1028@aya.example.test', 'Myra Chatterjee', '+910000001028', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1029, 'aya-demo-1029', 'student.1029@aya.example.test', 'Atharv Rao', '+910000001029', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1030, 'aya-demo-1030', 'student.1030@aya.example.test', 'Sara Khan', '+910000001030', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1031, 'aya-demo-1031', 'student.1031@aya.example.test', 'Advait Patil', '+910000001031', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1032, 'aya-demo-1032', 'student.1032@aya.example.test', 'Nisha Gupta', '+910000001032', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1033, 'aya-demo-1033', 'student.1033@aya.example.test', 'Vivaan Malhotra', '+910000001033', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1034, 'aya-demo-1034', 'student.1034@aya.example.test', 'Riya Menon', '+910000001034', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1035, 'aya-demo-1035', 'student.1035@aya.example.test', 'Aditya Sawant', '+910000001035', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1036, 'aya-demo-1036', 'student.1036@aya.example.test', 'Tara Kapoor', '+910000001036', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1037, 'aya-demo-1037', 'student.1037@aya.example.test', 'Shaurya Verma', '+910000001037', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1038, 'aya-demo-1038', 'student.1038@aya.example.test', 'Meera Subramanian', '+910000001038', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1039, 'aya-demo-1039', 'student.1039@aya.example.test', 'Ishaan Kadam', '+910000001039', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1040, 'aya-demo-1040', 'student.1040@aya.example.test', 'Pari Bansal', '+910000001040', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1041, 'aya-demo-1041', 'student.1041@aya.example.test', 'Pranav Gokhale', '+910000001041', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1042, 'aya-demo-1042', 'student.1042@aya.example.test', 'Zoya Ansari', '+910000001042', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1043, 'aya-demo-1043', 'student.1043@aya.example.test', 'Dev Pawar', '+910000001043', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1044, 'aya-demo-1044', 'student.1044@aya.example.test', 'Saanvi Reddy', '+910000001044', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1045, 'aya-demo-1045', 'student.1045@aya.example.test', 'Siddharth Banerjee', '+910000001045', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1046, 'aya-demo-1046', 'student.1046@aya.example.test', 'Aarya Jain', '+910000001046', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1047, 'aya-demo-1047', 'student.1047@aya.example.test', 'Yash Suryawanshi', '+910000001047', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'student', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1048, 'aya-demo-1048', 'student.1048@aya.example.test', 'Anvi More', '+910000001048', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'junior_kids', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1049, 'aya-demo-1049', 'student.1049@aya.example.test', 'Kian D''Souza', '+910000001049', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'junior_kids', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1050, 'aya-demo-1050', 'student.1050@aya.example.test', 'Navya Bhat', '+910000001050', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'junior_kids', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1051, 'aya-demo-1051', 'student.1051@aya.example.test', 'Ayaan Siddiqui', '+910000001051', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'junior_kids', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1052, 'aya-demo-1052', 'student.1052@aya.example.test', 'Kiara Tiwari', '+910000001052', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'junior_kids', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1053, 'aya-demo-1053', 'student.1053@aya.example.test', 'Rudra Naik', '+910000001053', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'junior_kids', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1054, 'aya-demo-1054', 'student.1054@aya.example.test', 'Pihu Agrawal', '+910000001054', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'junior_kids', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1055, 'aya-demo-1055', 'student.1055@aya.example.test', 'Dhruv Fernandes', '+910000001055', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'junior_kids', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1056, 'aya-demo-1056', 'student.1056@aya.example.test', 'Vanya Hegde', '+910000001056', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'junior_kids', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1057, 'aya-demo-1057', 'student.1057@aya.example.test', 'Samar Chauhan', '+910000001057', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'junior_kids', 1, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `email` = VALUES(`email`),
  `name` = VALUES(`name`),
  `phone` = VALUES(`phone`),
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
  (1020, 1, 1020, 'student', 'student', 'AKI', 'Ananya', '', 'Kulkarni', 'female', '2015-03-14', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1021, 1, 1021, 'student', 'student', 'VDI', 'Vihaan', '', 'Desai', 'male', '2015-07-22', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1022, 1, 1022, 'student', 'student', 'DNR', 'Diya', '', 'Nair', 'female', '2015-01-09', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1023, 1, 1023, 'student', 'student', 'AMA', 'Arjun', '', 'Mehta', 'male', '2015-11-03', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1024, 1, 1024, 'student', 'student', 'KIR', 'Kavya', '', 'Iyer', 'female', '2015-04-28', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1025, 1, 1025, 'student', 'student', 'RJI', 'Reyansh', '', 'Joshi', 'male', '2015-08-17', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1026, 1, 1026, 'student', 'student', 'ISH', 'Ira', '', 'Shah', 'female', '2015-06-05', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1027, 1, 1027, 'student', 'student', 'KBE', 'Kabir', '', 'Bhosale', 'male', '2015-10-12', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1028, 1, 1028, 'student', 'student', 'MCE', 'Myra', '', 'Chatterjee', 'female', '2015-02-19', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1029, 1, 1029, 'student', 'student', 'ARO', 'Atharv', '', 'Rao', 'male', '2015-09-25', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1030, 1, 1030, 'student', 'student', 'SKN', 'Sara', '', 'Khan', 'female', '2015-05-30', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1031, 1, 1031, 'student', 'student', 'APL', 'Advait', '', 'Patil', 'male', '2015-12-08', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1032, 1, 1032, 'student', 'student', 'NGA', 'Nisha', '', 'Gupta', 'female', '2015-03-27', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1033, 1, 1033, 'student', 'student', 'VMA', 'Vivaan', '', 'Malhotra', 'male', '2015-07-11', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1034, 1, 1034, 'student', 'student', 'RMN', 'Riya', '', 'Menon', 'female', '2014-04-16', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1035, 1, 1035, 'student', 'student', 'AST', 'Aditya', '', 'Sawant', 'male', '2014-08-21', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1036, 1, 1036, 'student', 'student', 'TKR', 'Tara', '', 'Kapoor', 'female', '2014-02-04', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1037, 1, 1037, 'student', 'student', 'SVA', 'Shaurya', '', 'Verma', 'male', '2014-10-19', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1038, 1, 1038, 'student', 'student', 'MSN', 'Meera', '', 'Subramanian', 'female', '2014-05-12', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1039, 1, 1039, 'student', 'student', 'IKM', 'Ishaan', '', 'Kadam', 'male', '2014-09-03', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1040, 1, 1040, 'student', 'student', 'PBL', 'Pari', '', 'Bansal', 'female', '2014-01-28', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1041, 1, 1041, 'student', 'student', 'PGE', 'Pranav', '', 'Gokhale', 'male', '2014-06-15', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1042, 1, 1042, 'student', 'student', 'ZAI', 'Zoya', '', 'Ansari', 'female', '2014-11-23', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1043, 1, 1043, 'student', 'student', 'DPR', 'Dev', '', 'Pawar', 'male', '2014-03-07', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1044, 1, 1044, 'student', 'student', 'SRY', 'Saanvi', '', 'Reddy', 'female', '2014-07-30', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1045, 1, 1045, 'student', 'student', 'SBE', 'Siddharth', '', 'Banerjee', 'male', '2014-12-14', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1046, 1, 1046, 'student', 'student', 'AJN', 'Aarya', '', 'Jain', 'female', '2014-04-02', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1047, 1, 1047, 'student', 'student', 'YSI', 'Yash', '', 'Suryawanshi', 'male', '2014-08-09', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1048, 1, 1048, 'junior_kids', 'junior_kids', 'AME', 'Anvi', '', 'More', 'female', '2020-02-18', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1049, 1, 1049, 'junior_kids', 'junior_kids', 'KDA', 'Kian', '', 'D''Souza', 'male', '2020-06-24', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1050, 1, 1050, 'junior_kids', 'junior_kids', 'NBT', 'Navya', '', 'Bhat', 'female', '2020-01-13', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1051, 1, 1051, 'junior_kids', 'junior_kids', 'ASI', 'Ayaan', '', 'Siddiqui', 'male', '2020-09-06', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1052, 1, 1052, 'junior_kids', 'junior_kids', 'KTI', 'Kiara', '', 'Tiwari', 'female', '2020-03-29', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1053, 1, 1053, 'junior_kids', 'junior_kids', 'RNK', 'Rudra', '', 'Naik', 'male', '2020-07-15', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1054, 1, 1054, 'junior_kids', 'junior_kids', 'PAL', 'Pihu', '', 'Agrawal', 'female', '2020-05-08', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1055, 1, 1055, 'junior_kids', 'junior_kids', 'DFS', 'Dhruv', '', 'Fernandes', 'male', '2020-11-21', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1056, 1, 1056, 'junior_kids', 'junior_kids', 'VHE', 'Vanya', '', 'Hegde', 'female', '2020-04-04', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1057, 1, 1057, 'junior_kids', 'junior_kids', 'SCN', 'Samar', '', 'Chauhan', 'male', '2020-08-27', '', '', 0, 106, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `school_id` = VALUES(`school_id`),
  `first_name` = VALUES(`first_name`),
  `last_name` = VALUES(`last_name`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `prime_students` (
  `student_id`, `roll_number`, `prime_id`, `user_sub_account_type`, `school_student_reg_id`,
  `school_id`, `school_div_id`, `school_class_id`, `student_lat`, `student_lan`, `location_tracking`,
  `student_sex`, `student_abb`, `student_first_name`, `student_middle_name`, `student_last_name`,
  `is_junior`, `student_email_address`, `student_phone_number`, `student_activate_app`, `is_deleted`,
  `created_by_user_prime_id`, `date_of_birth`, `date_created`, `date_modified`
) VALUES
  (1020, 1, 1020, 'student', 'AYA-S1-5B-01', 1, 4, 1, 0.0, 0.0, 0, 'female', 'AKI', 'Ananya', '', 'Kulkarni', 0, 'student.1020@aya.example.test', '+910000001020', 1, 0, 106, '2015-03-14', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1021, 2, 1021, 'student', 'AYA-S1-5B-02', 1, 4, 1, 0.0, 0.0, 0, 'male', 'VDI', 'Vihaan', '', 'Desai', 0, 'student.1021@aya.example.test', '+910000001021', 1, 0, 106, '2015-07-22', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1022, 3, 1022, 'student', 'AYA-S1-5B-03', 1, 4, 1, 0.0, 0.0, 0, 'female', 'DNR', 'Diya', '', 'Nair', 0, 'student.1022@aya.example.test', '+910000001022', 1, 0, 106, '2015-01-09', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1023, 4, 1023, 'student', 'AYA-S1-5B-04', 1, 4, 1, 0.0, 0.0, 0, 'male', 'AMA', 'Arjun', '', 'Mehta', 0, 'student.1023@aya.example.test', '+910000001023', 1, 0, 106, '2015-11-03', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1024, 5, 1024, 'student', 'AYA-S1-5B-05', 1, 4, 1, 0.0, 0.0, 0, 'female', 'KIR', 'Kavya', '', 'Iyer', 0, 'student.1024@aya.example.test', '+910000001024', 1, 0, 106, '2015-04-28', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1025, 6, 1025, 'student', 'AYA-S1-5B-06', 1, 4, 1, 0.0, 0.0, 0, 'male', 'RJI', 'Reyansh', '', 'Joshi', 0, 'student.1025@aya.example.test', '+910000001025', 1, 0, 106, '2015-08-17', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1026, 7, 1026, 'student', 'AYA-S1-5B-07', 1, 4, 1, 0.0, 0.0, 0, 'female', 'ISH', 'Ira', '', 'Shah', 0, 'student.1026@aya.example.test', '+910000001026', 1, 0, 106, '2015-06-05', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1027, 8, 1027, 'student', 'AYA-S1-5B-08', 1, 4, 1, 0.0, 0.0, 0, 'male', 'KBE', 'Kabir', '', 'Bhosale', 0, 'student.1027@aya.example.test', '+910000001027', 1, 0, 106, '2015-10-12', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1028, 9, 1028, 'student', 'AYA-S1-5B-09', 1, 4, 1, 0.0, 0.0, 0, 'female', 'MCE', 'Myra', '', 'Chatterjee', 0, 'student.1028@aya.example.test', '+910000001028', 1, 0, 106, '2015-02-19', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1029, 10, 1029, 'student', 'AYA-S1-5B-10', 1, 4, 1, 0.0, 0.0, 0, 'male', 'ARO', 'Atharv', '', 'Rao', 0, 'student.1029@aya.example.test', '+910000001029', 1, 0, 106, '2015-09-25', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1030, 11, 1030, 'student', 'AYA-S1-5B-11', 1, 4, 1, 0.0, 0.0, 0, 'female', 'SKN', 'Sara', '', 'Khan', 0, 'student.1030@aya.example.test', '+910000001030', 1, 0, 106, '2015-05-30', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1031, 12, 1031, 'student', 'AYA-S1-5B-12', 1, 4, 1, 0.0, 0.0, 0, 'male', 'APL', 'Advait', '', 'Patil', 0, 'student.1031@aya.example.test', '+910000001031', 1, 0, 106, '2015-12-08', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1032, 13, 1032, 'student', 'AYA-S1-5B-13', 1, 4, 1, 0.0, 0.0, 0, 'female', 'NGA', 'Nisha', '', 'Gupta', 0, 'student.1032@aya.example.test', '+910000001032', 1, 0, 106, '2015-03-27', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1033, 14, 1033, 'student', 'AYA-S1-5B-14', 1, 4, 1, 0.0, 0.0, 0, 'male', 'VMA', 'Vivaan', '', 'Malhotra', 0, 'student.1033@aya.example.test', '+910000001033', 1, 0, 106, '2015-07-11', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1034, 1, 1034, 'student', 'AYA-S1-6A-01', 1, 5, 4, 0.0, 0.0, 0, 'female', 'RMN', 'Riya', '', 'Menon', 0, 'student.1034@aya.example.test', '+910000001034', 1, 0, 106, '2014-04-16', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1035, 2, 1035, 'student', 'AYA-S1-6A-02', 1, 5, 4, 0.0, 0.0, 0, 'male', 'AST', 'Aditya', '', 'Sawant', 0, 'student.1035@aya.example.test', '+910000001035', 1, 0, 106, '2014-08-21', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1036, 3, 1036, 'student', 'AYA-S1-6A-03', 1, 5, 4, 0.0, 0.0, 0, 'female', 'TKR', 'Tara', '', 'Kapoor', 0, 'student.1036@aya.example.test', '+910000001036', 1, 0, 106, '2014-02-04', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1037, 4, 1037, 'student', 'AYA-S1-6A-04', 1, 5, 4, 0.0, 0.0, 0, 'male', 'SVA', 'Shaurya', '', 'Verma', 0, 'student.1037@aya.example.test', '+910000001037', 1, 0, 106, '2014-10-19', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1038, 5, 1038, 'student', 'AYA-S1-6A-05', 1, 5, 4, 0.0, 0.0, 0, 'female', 'MSN', 'Meera', '', 'Subramanian', 0, 'student.1038@aya.example.test', '+910000001038', 1, 0, 106, '2014-05-12', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1039, 6, 1039, 'student', 'AYA-S1-6A-06', 1, 5, 4, 0.0, 0.0, 0, 'male', 'IKM', 'Ishaan', '', 'Kadam', 0, 'student.1039@aya.example.test', '+910000001039', 1, 0, 106, '2014-09-03', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1040, 7, 1040, 'student', 'AYA-S1-6A-07', 1, 5, 4, 0.0, 0.0, 0, 'female', 'PBL', 'Pari', '', 'Bansal', 0, 'student.1040@aya.example.test', '+910000001040', 1, 0, 106, '2014-01-28', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1041, 8, 1041, 'student', 'AYA-S1-6A-08', 1, 5, 4, 0.0, 0.0, 0, 'male', 'PGE', 'Pranav', '', 'Gokhale', 0, 'student.1041@aya.example.test', '+910000001041', 1, 0, 106, '2014-06-15', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1042, 9, 1042, 'student', 'AYA-S1-6A-09', 1, 5, 4, 0.0, 0.0, 0, 'female', 'ZAI', 'Zoya', '', 'Ansari', 0, 'student.1042@aya.example.test', '+910000001042', 1, 0, 106, '2014-11-23', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1043, 10, 1043, 'student', 'AYA-S1-6A-10', 1, 5, 4, 0.0, 0.0, 0, 'male', 'DPR', 'Dev', '', 'Pawar', 0, 'student.1043@aya.example.test', '+910000001043', 1, 0, 106, '2014-03-07', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1044, 11, 1044, 'student', 'AYA-S1-6A-11', 1, 5, 4, 0.0, 0.0, 0, 'female', 'SRY', 'Saanvi', '', 'Reddy', 0, 'student.1044@aya.example.test', '+910000001044', 1, 0, 106, '2014-07-30', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1045, 12, 1045, 'student', 'AYA-S1-6A-12', 1, 5, 4, 0.0, 0.0, 0, 'male', 'SBE', 'Siddharth', '', 'Banerjee', 0, 'student.1045@aya.example.test', '+910000001045', 1, 0, 106, '2014-12-14', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1046, 13, 1046, 'student', 'AYA-S1-6A-13', 1, 5, 4, 0.0, 0.0, 0, 'female', 'AJN', 'Aarya', '', 'Jain', 0, 'student.1046@aya.example.test', '+910000001046', 1, 0, 106, '2014-04-02', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1047, 14, 1047, 'student', 'AYA-S1-6A-14', 1, 5, 4, 0.0, 0.0, 0, 'male', 'YSI', 'Yash', '', 'Suryawanshi', 0, 'student.1047@aya.example.test', '+910000001047', 1, 0, 106, '2014-08-09', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1048, 2, 1048, 'junior_kids', 'AYA-S1-KG-02', 1, 3, 3, 0.0, 0.0, 0, 'female', 'AME', 'Anvi', '', 'More', 1, 'student.1048@aya.example.test', '+910000001048', 1, 0, 106, '2020-02-18', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1049, 3, 1049, 'junior_kids', 'AYA-S1-KG-03', 1, 3, 3, 0.0, 0.0, 0, 'male', 'KDA', 'Kian', '', 'D''Souza', 1, 'student.1049@aya.example.test', '+910000001049', 1, 0, 106, '2020-06-24', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1050, 4, 1050, 'junior_kids', 'AYA-S1-KG-04', 1, 3, 3, 0.0, 0.0, 0, 'female', 'NBT', 'Navya', '', 'Bhat', 1, 'student.1050@aya.example.test', '+910000001050', 1, 0, 106, '2020-01-13', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1051, 5, 1051, 'junior_kids', 'AYA-S1-KG-05', 1, 3, 3, 0.0, 0.0, 0, 'male', 'ASI', 'Ayaan', '', 'Siddiqui', 1, 'student.1051@aya.example.test', '+910000001051', 1, 0, 106, '2020-09-06', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1052, 6, 1052, 'junior_kids', 'AYA-S1-KG-06', 1, 3, 3, 0.0, 0.0, 0, 'female', 'KTI', 'Kiara', '', 'Tiwari', 1, 'student.1052@aya.example.test', '+910000001052', 1, 0, 106, '2020-03-29', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1053, 7, 1053, 'junior_kids', 'AYA-S1-KG-07', 1, 3, 3, 0.0, 0.0, 0, 'male', 'RNK', 'Rudra', '', 'Naik', 1, 'student.1053@aya.example.test', '+910000001053', 1, 0, 106, '2020-07-15', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1054, 8, 1054, 'junior_kids', 'AYA-S1-KG-08', 1, 3, 3, 0.0, 0.0, 0, 'female', 'PAL', 'Pihu', '', 'Agrawal', 1, 'student.1054@aya.example.test', '+910000001054', 1, 0, 106, '2020-05-08', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1055, 9, 1055, 'junior_kids', 'AYA-S1-KG-09', 1, 3, 3, 0.0, 0.0, 0, 'male', 'DFS', 'Dhruv', '', 'Fernandes', 1, 'student.1055@aya.example.test', '+910000001055', 1, 0, 106, '2020-11-21', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1056, 10, 1056, 'junior_kids', 'AYA-S1-KG-10', 1, 3, 3, 0.0, 0.0, 0, 'female', 'VHE', 'Vanya', '', 'Hegde', 1, 'student.1056@aya.example.test', '+910000001056', 1, 0, 106, '2020-04-04', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (1057, 11, 1057, 'junior_kids', 'AYA-S1-KG-11', 1, 3, 3, 0.0, 0.0, 0, 'male', 'SCN', 'Samar', '', 'Chauhan', 1, 'student.1057@aya.example.test', '+910000001057', 1, 0, 106, '2020-08-27', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `school_div_id` = VALUES(`school_div_id`),
  `school_class_id` = VALUES(`school_class_id`),
  `student_first_name` = VALUES(`student_first_name`),
  `student_last_name` = VALUES(`student_last_name`),
  `is_junior` = VALUES(`is_junior`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- Today IST Timetable headers for 5-B, 6-A, KG-A (FK required by attendance_daily)
INSERT INTO `timetable` (
  `timetable_id`, `school_id`, `school_div_id`, `is_set_by_user`, `number_of_lectures`,
  `timetable_date`, `start_time`, `end_time`, `has_started`, `is_holiday`,
  `date_created`, `date_modified`
) VALUES
  (201, 1, 4, 1, 4, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '08:30:00'), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '13:30:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (202, 1, 5, 1, 4, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '08:30:00'), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '13:30:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (203, 1, 3, 1, 3, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '09:00:00'), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '12:00:00'), 1, 0, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `timetable_date` = VALUES(`timetable_date`),
  `start_time` = VALUES(`start_time`),
  `end_time` = VALUES(`end_time`),
  `is_holiday` = 0,
  `date_modified` = VALUES(`date_modified`);

-- Today IST Attendance for 5-B (13/14), 6-A (13/14), KG-A (10/11) => Total 38/41 present (92.7%)
INSERT INTO `attendance_daily` (
  `attendance_daily_id`, `school_id`, `school_div_id`, `timetable_id`,
  `attendance_title`, `attendance_time_start`, `attendance_time_end`,
  `attendance_total`, `attendance_present`, `attendance_absent`,
  `attendance_taken`, `attendance_notification_sent`, `is_deleted`,
  `attendance_taken_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (201, 1, 4, 201, 'Grade 5-B Morning Roll', TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '08:30:00'), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '08:40:00'), 14, 13, 1, 1, 0, 0, 104, '2026-01-01 00:00:00.000000', NOW(6)),
  (202, 1, 5, 202, 'Grade 6-A Morning Roll', TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '08:30:00'), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '08:40:00'), 14, 13, 1, 1, 0, 0, 111, '2026-01-01 00:00:00.000000', NOW(6)),
  (203, 1, 3, 203, 'KG-A Morning Roll', TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '09:00:00'), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '09:10:00'), 11, 10, 1, 1, 0, 0, 111, '2026-01-01 00:00:00.000000', NOW(6))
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
  (2001, 1, 201, 1, 4, 1, 1020, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2002, 1, 201, 1, 4, 1, 1021, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2003, 1, 201, 1, 4, 1, 1022, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2004, 1, 201, 1, 4, 1, 1023, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2005, 1, 201, 1, 4, 1, 1024, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2006, 1, 201, 1, 4, 1, 1025, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2007, 1, 201, 1, 4, 1, 1026, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2008, 1, 201, 1, 4, 1, 1027, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2009, 1, 201, 1, 4, 1, 1028, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2010, 1, 201, 1, 4, 1, 1029, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2011, 1, 201, 1, 4, 1, 1030, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2012, 1, 201, 1, 4, 1, 1031, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2013, 1, 201, 1, 4, 1, 1032, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2014, 1, 201, 1, 4, 1, 1033, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 0, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2015, 1, 202, 4, 5, 1, 1034, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2016, 1, 202, 4, 5, 1, 1035, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2017, 1, 202, 4, 5, 1, 1036, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2018, 1, 202, 4, 5, 1, 1037, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2019, 1, 202, 4, 5, 1, 1038, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2020, 1, 202, 4, 5, 1, 1039, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2021, 1, 202, 4, 5, 1, 1040, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2022, 1, 202, 4, 5, 1, 1041, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2023, 1, 202, 4, 5, 1, 1042, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2024, 1, 202, 4, 5, 1, 1043, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2025, 1, 202, 4, 5, 1, 1044, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2026, 1, 202, 4, 5, 1, 1045, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2027, 1, 202, 4, 5, 1, 1046, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2028, 1, 202, 4, 5, 1, 1047, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 0, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2029, 1, 203, 3, 3, 1, 1010, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2030, 1, 203, 3, 3, 1, 1048, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2031, 1, 203, 3, 3, 1, 1049, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2032, 1, 203, 3, 3, 1, 1050, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2033, 1, 203, 3, 3, 1, 1051, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2034, 1, 203, 3, 3, 1, 1052, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2035, 1, 203, 3, 3, 1, 1053, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2036, 1, 203, 3, 3, 1, 1054, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2037, 1, 203, 3, 3, 1, 1055, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2038, 1, 203, 3, 3, 1, 1056, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2039, 1, 203, 3, 3, 1, 1057, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 0, 0, 1, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `date` = VALUES(`date`),
  `is_deleted` = 0,
  `student_is_present` = VALUES(`student_is_present`),
  `student_is_late` = VALUES(`student_is_late`),
  `student_is_expected` = 1,
  `date_modified` = VALUES(`date_modified`);

COMMIT;
SET SQL_MODE=@OLD_SQL_MODE;
