-- Seed: 02_demo_wave_b.sql
-- Deterministic, zero-PII synthetic Wave B fixtures for local/CI/conformance verification.
-- NEVER run unconditionally in production (gated behind AYA_SEED_DEMO=true).
-- All accounts use synthetic @aya.example.test emails and +9100000000xx phones.
-- 100% idempotent on replay with FOREIGN_KEY_CHECKS = 1.

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 1;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

START TRANSACTION;

-- ---------------------------------------------------------------------------
-- 1. Parent Identity & Operations Records (prime_main, employees, prime_staff, hr)
-- ---------------------------------------------------------------------------
INSERT INTO `prime_main` (
  `main_id`, `user_prime_id`, `user_sub_account_type`, `created_by_user_prime_id`,
  `created_by_user_account_id`, `created_by_user_account_type`, `main_has_image`, `main_image_link`,
  `main_first_name`, `main_middle_name`, `main_last_name`, `main_abb`, `main_job_title`,
  `main_email_address`, `main_phone_number`, `main_local_address`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 106, 'school_admin', 106, 5001, 'school_admin', 0, '', 'Dev', '', 'Mehta', 'DVM', 'Platform Operations Admin', 'admin.dev@aya.example.test', '+910000000006', '100 Vidya Vihar Marg, Powai, Mumbai 400076', 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `main_first_name` = VALUES(`main_first_name`),
  `main_last_name` = VALUES(`main_last_name`),
  `main_email_address` = VALUES(`main_email_address`),
  `main_local_address` = VALUES(`main_local_address`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `employees` (
  `employee_id`, `employee_reg_id`, `user_prime_id`, `school_id`, `user_account_id`, `user_sub_account_type`,
  `shift_start_time`, `shift_end_time`, `number_of_working_hours`, `enable_auto_attendance`,
  `has_hourly_attendance`, `has_performance_reviews`, `is_deleted`, `date_of_birth`, `employee_sex`,
  `date_created`, `date_modified`
) VALUES
  (1, 'EMP-S1-001', 104, 1, 3001, 'teacher', '08:15:00', '15:00:00', 7, 0, 1, 1, 0, '1989-11-04', 'male', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 'EMP-S1-002', 105, 1, 4001, 'principal', '08:00:00', '16:00:00', 8, 0, 0, 1, 0, '1978-07-19', 'male', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (3, 'EMP-S2-001', 201, 2, 3002, 'teacher', '08:45:00', '15:15:00', 7, 0, 1, 1, 0, '1991-08-15', 'female', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `employee_reg_id` = VALUES(`employee_reg_id`),
  `school_id` = VALUES(`school_id`),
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
  (1, 106, 'school_admin', 1, 1, 1, 0, '', 'DVM', 'Dev', '', 'Mehta', 'admin.dev@aya.example.test', '+910000000006', '100 Vidya Vihar Marg, Powai, Mumbai 400076', 0, 1, 0, 1, 'Campus Operations Lead', 'M.Ed', 'School operations coordinator.', '2024-06-01', 1, 106, 5001, 'school_admin', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 201, 'teacher', 3, 2, 1, 0, '', 'ANR', 'Ananya', '', 'Rao', 'teacher.s2@aya.example.test', '+910000000007', '200 Vidyavihar Knowledge Park, Baner, Pune 411045', 0, 1, 0, 1, 'Academic Coordinator', 'M.Sc', 'Vidyavihar Grade 6 coordinator.', '2024-06-01', 1, 107, 5002, 'school_admin', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `staff_first_name` = VALUES(`staff_first_name`),
  `staff_last_name` = VALUES(`staff_last_name`),
  `staff_local_address` = VALUES(`staff_local_address`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `hr` (
  `hr_id`, `school_id`, `user_prime_id`, `user_account_id`, `user_sub_account_type`, `is_deleted`, `date_created`, `date_modifed`
) VALUES
  (1, 1, 106, 5001, 'school_admin', 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 2, 107, 5002, 'school_admin', 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `date_modifed` = VALUES(`date_modifed`);

-- ---------------------------------------------------------------------------
-- 2. Structure, Locations, Subjects & Chapters
-- ---------------------------------------------------------------------------
INSERT INTO `classroom_location` (
  `class_room_location_id`, `school_id`, `class_room_title`, `class_room_description`,
  `x1_lat`, `x1_lan`, `x2_lat`, `x2_lan`, `x3_lat`, `x3_lan`, `x4_lat`, `x4_lan`,
  `floor`, `class_room_lat`, `class_room_lan`, `class_room_has_image`, `class_room_image_link`,
  `class_room_abb`, `is_occupied`, `is_deleted`, `created_by_user_prime_id`,
  `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Room 101 - Math Wing', 'Grade 5-A Homeroom', 0, 0, 0, 0, 0, 0, 0, 0, '1', 0, 0, 0, '', '101', 1, 0, 106, 5001, 'school_admin', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 2, 'Room 202 - Science Lab', 'Grade 6-B Lab', 0, 0, 0, 0, 0, 0, 0, 0, '2', 0, 0, 0, '', '202', 1, 0, 107, 5002, 'school_admin', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `class_room_title` = VALUES(`class_room_title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `school_div_teachers` (
  `school_div_teacher_id`, `school_id`, `school_div_id`, `teacher_id`, `subject_id`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 3001, 1, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 2, 2, 3002, 2, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `subject_students` (
  `subject_student_id`, `subject_id`, `school_id`, `school_div_id`, `school_class_id`, `student_id`,
  `is_deleted`, `is_deleted_by_student`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1, 1, 1001, 0, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 1, 1, 1, 1, 1002, 0, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `is_deleted_by_student` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `chapters` (
  `chapter_id`, `chapter_title`, `chapter_description`, `subject_id`, `chapter_position`,
  `is_deleted`, `quiz_difficulty_gradient`, `created_by_user_prime_id`, `created_by_user_account_id`,
  `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 'Fractions & Decimals', 'Equivalent fractions, mixed numbers, and decimal place value.', 1, 1, 0, 925, 104, 3001, 'teacher', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000'),
  (2, 'Forces & Motion', 'Balanced and unbalanced forces, friction, and simple machines.', 2, 1, 0, 925, 201, 3002, 'teacher', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `chapter_title` = VALUES(`chapter_title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 3. Attendance Extended (Defaulters & Employee Attendance)
-- ---------------------------------------------------------------------------
INSERT INTO `defaulters_list` (
  `defaulters_list_id`, `school_id`, `school_class_id`, `is_subject`, `subject_id`,
  `notification_sent`, `is_final`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 0, NULL, 1, 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 2, 2, 1, 2, 0, 0, 0, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `defaulters_list_students` (
  `defaulters_list_student_id`, `defaulters_list_id`, `school_id`, `student_id`,
  `total_lectures`, `lectures_attended`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1002, 24, 15, 0, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `total_lectures` = VALUES(`total_lectures`),
  `lectures_attended` = VALUES(`lectures_attended`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `employee_attendance_daily` (
  `employee_attendance_daily_id`, `school_id`, `attendance_title`, `attendance_total`,
  `attendance_present`, `attendance_absent`, `attendance_taken`, `attendance_date`,
  `attendance_notification_sent`, `is_deleted`, `date_created`, `date_modified`,
  `attendance_taken_by_user_account_id`, `attendance_taken_by_user_sub_account_type`, `attendance_taken_by_user_prime_id`
) VALUES
  (1, 1, 'Staff Daily Roll', 2, 2, 0, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 0, '2026-01-01 00:00:00.000000', NOW(6), 5001, 'school_admin', 106),
  (2, 2, 'Vidyavihar Staff Roll', 1, 1, 0, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 0, 0, '2026-01-01 00:00:00.000000', NOW(6), 5002, 'school_admin', 107)
ON DUPLICATE KEY UPDATE
  `attendance_date` = VALUES(`attendance_date`),
  `attendance_total` = VALUES(`attendance_total`),
  `attendance_present` = VALUES(`attendance_present`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 4. Fees, Salaries & Monthly Cash Flow
-- ---------------------------------------------------------------------------
INSERT INTO `stream_schools` (
  `stream_schools_id`, `stream_id`, `guest_school_id`, `is_deleted`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 0, 106, 5001, 'school_admin', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE `is_deleted` = 0;

INSERT INTO `courses_offered_by_schools` (
  `courses_offered_id`, `stream_schools_id`, `course_id`, `course_cost`, `is_deleted`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 24000.00, 0, 106, 5001, 'school_admin', '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE `is_deleted` = 0;

INSERT INTO `prime_school_fees` (
  `prime_school_fee_id`, `courses_offered_id`, `course_year_id`, `school_id`
) VALUES
  (1, 1, 1, 1)
ON DUPLICATE KEY UPDATE `school_id` = VALUES(`school_id`);

INSERT INTO `prime_school_fee_plans` (
  `prime_school_fee_plan_id`, `school_id`, `prime_school_fee_id`, `is_public`, `plan_title`, `plan_description`,
  `has_installments`, `number_of_installments`, `number_of_days_between_installments`,
  `total_pre_tax_cost`, `tax_rate`, `tax_title`, `tax_cost`, `total_post_tax`, `is_deleted`,
  `date_created`, `date_modified`, `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_account_type`
) VALUES
  (1, 1, 1, 1, 'Annual Term Plan 2026', 'Standard tuition plan for Grade 5', 1, 2, 180, 12000.00, 0.0, 'Exempt', 0.00, 12000.00, 0, '2026-01-01 00:00:00.000000', '2026-01-01 00:00:00.000000', 106, 5001, 'school_admin')
ON DUPLICATE KEY UPDATE `is_deleted` = 0;

INSERT INTO `prime_school_fee_plan_students` (
  `prime_school_fee_plan_student_id`, `prime_school_fee_plan_id`, `school_id`, `student_id`,
  `is_paid`, `is_expired`, `is_deleted`, `created_by_user_prime_id`, `created_by_user_account_id`,
  `created_by_user_account_type`, `date_created`, `date_completed`
) VALUES
  (1, 1, 1, 1001, 0, 0, 0, 106, 5001, 'school_admin', '2026-01-01 00:00:00.000000', NULL)
ON DUPLICATE KEY UPDATE `is_deleted` = 0;

INSERT INTO `fees` (
  `fee_id`, `school_id`, `fee_type`, `title`, `description`, `has_late_fee`, `late_fee`,
  `total_pre_tax`, `tax_rate`, `tax_title`, `tax_amount`, `total_post_tax`, `is_live`,
  `is_over_due`, `is_deleted`, `is_closed`, `is_compulsory`, `date_expiry`, `date_live`,
  `one_day_notification_sent`, `one_hour_notification_sent`, `date_created`, `date_modified`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_account_type`
) VALUES
  (1, 1, 'school', 'Term 1 Tuition Fee', 'Academic Term 1 tuition and lab fee.', 1, 250.00, 6000.00, 0.0, 'Education Exempt', 0.00, 6000.00, 1, 0, 0, 0, 1, DATE_ADD(NOW(6), INTERVAL 30 DAY), '2026-01-01 00:00:00.000000', 0, 0, '2026-01-01 00:00:00.000000', NOW(6), 106, 5001, 'school_admin'),
  (2, 1, 'division', 'Grade 5-A Activity Kit', 'Mathematics manipulatives and workbook pack.', 0, 0.00, 850.00, 0.0, 'Education Exempt', 0.00, 850.00, 1, 0, 0, 0, 1, DATE_ADD(NOW(6), INTERVAL 45 DAY), '2026-01-01 00:00:00.000000', 0, 0, '2026-01-01 00:00:00.000000', NOW(6), 106, 5001, 'school_admin'),
  (3, 2, 'class', 'Vidyavihar Grade 6 Lab Fee', 'Science lab consumables for Term 1.', 0, 0.00, 1200.00, 0.0, 'Education Exempt', 0.00, 1200.00, 1, 0, 0, 0, 1, DATE_ADD(NOW(6), INTERVAL 30 DAY), '2026-01-01 00:00:00.000000', 0, 0, '2026-01-01 00:00:00.000000', NOW(6), 107, 5002, 'school_admin')
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `total_post_tax` = VALUES(`total_post_tax`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `fee_school` (`fee_school_id`, `fee_id`, `school_id`)
VALUES (1, 1, 1)
ON DUPLICATE KEY UPDATE `fee_id` = VALUES(`fee_id`);

INSERT INTO `fee_class` (`fee_class_id`, `fee_id`, `school_class_id`)
VALUES (1, 3, 2)
ON DUPLICATE KEY UPDATE `fee_id` = VALUES(`fee_id`);

INSERT INTO `fee_division` (`fee_division_id`, `fee_id`, `school_div_id`)
VALUES (1, 2, 1)
ON DUPLICATE KEY UPDATE `fee_id` = VALUES(`fee_id`);

INSERT INTO `fee_plan_fee` (`fee_plan_fee_id`, `prime_school_fee_plan_student_id`, `fee_id`)
VALUES (1, 1, 1)
ON DUPLICATE KEY UPDATE `fee_id` = VALUES(`fee_id`);

INSERT INTO `fee_students` (
  `fee_student_id`, `fee_id`, `school_id`, `student_id`, `collected_method`, `is_deleted`, `is_paid`,
  `amount_paid`, `late_fee_applied`, `collected_method_details`, `collected_by_user_account_id`,
  `collected_by_user_account_type`, `collected_by_user_prime_id`, `date_created`, `date_modified`, `date_paid`
) VALUES
  (1, 1, 1, 1001, 'upi', 0, 1, 6000.00, 0, 'UPI Receipt #ADA-1001', 5001, 'school_admin', 106, '2026-01-05 10:00:00.000000', NOW(6), '2026-01-05 10:00:00.000000'),
  (2, 1, 1, 1002, NULL, 0, 0, 0.00, 0, NULL, 5001, 'school_admin', 106, '2026-01-05 10:00:00.000000', NOW(6), NULL),
  (3, 2, 1, 1001, NULL, 0, 0, 0.00, 0, NULL, 5001, 'school_admin', 106, '2026-01-05 10:00:00.000000', NOW(6), NULL)
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `salary_month` (
  `salary_month_id`, `school_id`, `for_the_month_of`, `is_uploaded`, `is_released`,
  `created_by_user_account_id`, `created_by_user_account_type`, `date_salary_released`, `date_created`, `date_modified`
) VALUES
  (1, 1, '2026-12-01 00:00:00.000000', 1, 1, 5001, 'school_admin', '2026-12-01 09:00:00.000000', '2026-12-01 09:00:00.000000', NOW(6)),
  (2, 2, '2026-12-01 00:00:00.000000', 1, 1, 5002, 'school_admin', '2026-12-01 09:00:00.000000', '2026-12-01 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `is_released` = 1,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `salary` (
  `salary_id`, `salary_month_id`, `employee_id`, `earnings`, `deducations`, `total_salary`,
  `salary_released`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 45000.00, 2500.00, 42500.00, 1, '2026-12-01 09:00:00.000000', NOW(6)),
  (2, 1, 2, 65000.00, 4000.00, 61000.00, 1, '2026-12-01 09:00:00.000000', NOW(6)),
  (3, 2, 3, 46000.00, 2500.00, 43500.00, 1, '2026-12-01 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `total_salary` = VALUES(`total_salary`),
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `cash_flow_monthly` (
  `cash_flow_monthly_id`, `school_id`, `for_the_month_of`, `date_created`, `date_modified`
) VALUES
  (1, 1, '2026-12-01', '2026-12-01 00:00:00.000000', NOW(6)),
  (2, 2, '2026-12-01', '2026-12-01 00:00:00.000000', NOW(6)),
  (101, 1, '2026-10-01', '2026-10-01 00:00:00.000000', NOW(6)),
  (102, 1, '2026-11-01', '2026-11-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `cash_flow` (
  `cash_flow_id`, `cash_flow_monthly_id`, `school_id`, `is_income`, `title`, `type`, `amount`,
  `is_deleted`, `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`,
  `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1, 'Term 1 Tuition - Asha Patel', 'student_fee', 6000.00, 0, 106, 5001, 'school_admin', '2026-12-05 10:00:00.000000', NOW(6)),
  (2, 1, 1, 0, 'December Faculty Payroll - Kabir Sharma', 'salary', 42500.00, 0, 106, 5001, 'school_admin', '2026-12-01 09:00:00.000000', NOW(6)),
  (3, 2, 2, 0, 'December Faculty Payroll - Ananya Rao', 'salary', 43500.00, 0, 107, 5002, 'school_admin', '2026-12-01 09:00:00.000000', NOW(6)),
  (101, 1, 1, 1, 'Term 2 Tuition Batch Receipts (Grade 5-A)', 'student_fee', 96000.00, 0, 106, 5001, 'school_admin', '2026-12-06 11:30:00.000000', NOW(6)),
  (102, 1, 1, 1, 'Term 2 Kindergarten Fee Batch Receipts', 'student_fee', 44000.00, 0, 106, 5001, 'school_admin', '2026-12-07 14:15:00.000000', NOW(6)),
  (201, 101, 1, 1, 'October Tuition Batch Receipts', 'student_fee', 132000.00, 0, 106, 5001, 'school_admin', '2026-10-08 11:00:00.000000', NOW(6)),
  (202, 101, 1, 0, 'October Faculty Payroll', 'salary', 42500.00, 0, 106, 5001, 'school_admin', '2026-10-01 09:00:00.000000', NOW(6)),
  (203, 101, 1, 0, 'October Campus Operations & Maintenance', 'utilities', 22000.00, 0, 106, 5001, 'school_admin', '2026-10-14 15:00:00.000000', NOW(6)),
  (204, 102, 1, 1, 'November Tuition Batch Receipts', 'student_fee', 138500.00, 0, 106, 5001, 'school_admin', '2026-11-06 11:30:00.000000', NOW(6)),
  (205, 102, 1, 0, 'November Faculty Payroll', 'salary', 42500.00, 0, 106, 5001, 'school_admin', '2026-11-01 09:00:00.000000', NOW(6)),
  (206, 102, 1, 0, 'November Lab Supplies & Electricity', 'utilities', 18700.00, 0, 106, 5001, 'school_admin', '2026-11-12 14:30:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `amount` = VALUES(`amount`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `cash_flow_fees` (`cash_flow_fee_id`, `cash_flow_id`, `fee_student_id`)
VALUES (1, 1, 1)
ON DUPLICATE KEY UPDATE `fee_student_id` = VALUES(`fee_student_id`);

INSERT INTO `cash_flow_salaries` (`cash_flow_salary_id`, `cash_flow_id`, `salary_id`)
VALUES (1, 2, 1), (2, 3, 3)
ON DUPLICATE KEY UPDATE `salary_id` = VALUES(`salary_id`);

-- ---------------------------------------------------------------------------
-- 5. Exams, Results, Exam Coach & Public Guest Results
-- ---------------------------------------------------------------------------
INSERT INTO `exam_main` (
  `exam_main_id`, `school_div_id`, `school_id`, `max_score`, `passing_score`, `title`, `description`,
  `conducted`, `exam_start_date`, `exam_end_date`, `exam_main_abb`, `exam_main_has_image`,
  `exam_main_image_link`, `notification_sent`, `one_day_notification_sent`, `one_week_notification_sent`,
  `exam_results_uploaded`, `is_public`, `is_deleted`, `created_by_user_prime_id`, `created_by_user_account_id`,
  `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 100, 40, 'Term 1 Mid-Term Assessment', 'Grade 5 Term 1 examination cycle.', 1, '2026-11-15 09:00:00.000000', '2026-11-20 12:00:00.000000', 'T1M', 0, '', 1, 1, 1, 1, 1, 0, 105, 4001, 'principal', '2026-11-01 00:00:00.000000', NOW(6)),
  (2, 2, 2, 100, 40, 'Vidyavihar Term 1 Assessment', 'Grade 6 Term 1 examination cycle.', 1, '2026-11-15 09:00:00.000000', '2026-11-20 12:00:00.000000', 'RT1', 0, '', 1, 1, 1, 1, 1, 0, 107, 5002, 'school_admin', '2026-11-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `exam` (
  `exam_id`, `school_id`, `subject_id`, `school_div_id`, `teacher_id`, `exam_type`,
  `max_score`, `passing_score`, `exam_start_time`, `exam_end_time`, `days_left`, `exam_conducted`,
  `question_paper_link`, `solution_paper_link`, `is_exam_main`, `exam_results_uploaded`,
  `exam_has_image`, `exam_image_link`, `exam_abb`, `title`, `description`, `notification_sent`,
  `one_day_notification_sent`, `is_deleted`, `created_by_user_prime_id`, `created_by_user_account_id`,
  `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1, 3001, 'teacher', 100, 40, '2026-11-15 09:00:00.000000', '2026-11-15 11:00:00.000000', 0, 1, NULL, NULL, 1, 1, 0, '', 'MTH', 'Mathematics Unit Test 1', 'Fractions, decimals, and word problems.', 1, 1, 0, 104, 3001, 'teacher', '2026-11-01 00:00:00.000000', NOW(6)),
  (2, 2, 2, 2, 3002, 'teacher', 100, 40, '2026-11-16 09:00:00.000000', '2026-11-16 11:00:00.000000', 0, 1, NULL, NULL, 1, 1, 0, '', 'SCI', 'Science Forces Test', 'Forces, inertia, and simple machines.', 1, 1, 0, 201, 3002, 'teacher', '2026-11-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `exam_results` (
  `exam_result_id`, `exam_id`, `school_id`, `teacher_id`, `subject_id`, `student_id`, `school_div_id`,
  `rank`, `obtained_score`, `teacher_comment_title`, `teacher_comment`, `student_paper_link_attached`,
  `student_paper_link`, `teacher_comment_created_date`, `teacher_comment_modified_date`,
  `teacher_has_commented`, `notification_sent`, `result_uploaded`, `is_deleted`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`,
  `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 3001, 1, 1001, 1, 1, 92, 'Strong mastery', 'Accurate multi-step fraction solutions.', 0, NULL, '2026-11-18 12:00:00.000000', '2026-11-18 12:00:00.000000', 1, 1, 1, 0, 104, 3001, 'teacher', '2026-11-18 12:00:00.000000', NOW(6)),
  (2, 1, 1, 3001, 1, 1002, 1, 2, 78, 'Steady progress', 'Review decimal rounding before finals.', 0, NULL, '2026-11-18 12:00:00.000000', '2026-11-18 12:00:00.000000', 1, 1, 1, 0, 104, 3001, 'teacher', '2026-11-18 12:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `obtained_score` = VALUES(`obtained_score`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `exam_main_results` (
  `exam_main_result_id`, `school_id`, `student_id`, `class_teacher_id`, `school_div_id`,
  `rank`, `overall`, `exam_main_id`, `teachers_comment_description`, `teachers_comment_title`,
  `teacher_has_commented`, `notification_sent`, `results_uploaded`, `is_deleted`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`,
  `date_created`, `date_modified`
) VALUES
  (1, 1, 1001, 1, 1, 1, 92.0, 1, 'Consistent class participation.', 'Commendable Term 1', 1, 1, 1, 0, 104, 3001, 'teacher', '2026-11-22 10:00:00.000000', NOW(6)),
  (2, 1, 1002, 1, 1, 2, 78.0, 1, 'Good conceptual grasp; keep practicing timed drills.', 'Solid Effort', 1, 1, 1, 0, 104, 3001, 'teacher', '2026-11-22 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `overall` = VALUES(`overall`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `evaluate_student` (
  `evaluate_student_id`, `student_id`, `subject_id`, `auto_set`, `student_level`, `student_average`, `date_created`, `date_modified`
) VALUES
  (1, 1001, 1, 1, 5, 92, '2026-11-22 10:00:00.000000', NOW(6)),
  (2, 1002, 1, 1, 4, 78, '2026-11-22 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `student_average` = VALUES(`student_average`),
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `student_goals` (
  `student_goal_id`, `student_id`, `subject_student_id`, `target`, `predicted`, `is_deleted`, `date_goal`, `date_created`, `date_modified`
) VALUES
  (1, 1001, 1, 95, 92, 0, '2027-03-01 00:00:00.000000', '2026-11-25 10:00:00.000000', NOW(6)),
  (2, 1002, 2, 85, 78, 0, '2027-03-01 00:00:00.000000', '2026-11-25 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `target` = VALUES(`target`),
  `predicted` = VALUES(`predicted`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `guest_results` (
  `guest_result_id`, `guest_school_id`, `title`, `date_conducted`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Annual Grade 5 Showcase 2026', '2026-11-20 09:00:00.000000', '2026-11-25 10:00:00.000000', NOW(6)),
  (2, 2, 'Vidyavihar Science Olympiad 2026', '2026-11-21 09:00:00.000000', '2026-11-25 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `guest_result_overall` (
  `guest_result_overall_id`, `guest_result_id`, `overall_percentage_average`,
  `overall_percentage_first`, `overall_percentage_second`, `overall_percentage_third`,
  `student_name_average`, `student_name_first`, `student_name_second`, `student_name_third`
) VALUES
  (1, 1, 85, 96, 92, 88, 'Cohort Average', 'Cohort Top 1', 'Cohort Top 2', 'Cohort Top 3'),
  (2, 2, 82, 94, 90, 86, 'Cohort Average', 'Cohort Top 1', 'Cohort Top 2', 'Cohort Top 3')
ON DUPLICATE KEY UPDATE
  `overall_percentage_average` = VALUES(`overall_percentage_average`);

-- ---------------------------------------------------------------------------
-- 6. Learning: Sessions, Lecture Feedback & Doubts, Assignments, Library, Quizzes, Conversations, Flashcards, Lesson Plans, Achievements
-- ---------------------------------------------------------------------------
INSERT INTO `session` (
  `session_id`, `session_chat_message_count`, `session_date`, `session_number`, `title`, `description`,
  `school_id`, `school_div_id`, `subject_id`, `chapter_id`, `teacher_id`, `timetable_daily_id`,
  `last_message`, `is_closed`, `session_created`, `activate_session_chat`, `session_chat_room`,
  `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 0, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 1, 'Fractions Visual Models', 'Comparing fractions on number lines and area grids.', 1, 1, 1, 1, 3001, 1, NULL, 0, 1, 0, '', 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 0, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 1, 'Net Force Diagrams', 'Drawing free-body arrows for everyday motion.', 2, 2, 2, 2, 3002, 2, NULL, 0, 1, 0, '', 0, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `session_date` = VALUES(`session_date`),
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `attendance_period` (
  `attendance_period_id`, `teacher_id`, `school_id`, `timetable_daily_id`, `attendance_title`,
  `attendance_time_start`, `attendance_time_end`, `attendance_total`, `attendance_present`, `attendance_absent`,
  `attendance_taken`, `attendance_notification_sent`, `is_deleted`, `attendance_taken_by_user_account_id`,
  `attendance_taken_by_user_sub_account_type`, `attendance_taken_by_user_prime_id`, `date_modified`, `date_created`
) VALUES
  (1, 3001, 1, 1, 'Period 1 Math', TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '08:30:00'), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '09:15:00'), 2, 2, 0, 1, 0, 0, 3001, 'teacher', 104, NOW(6), '2026-01-01 00:00:00.000000'),
  (2, 3002, 2, 2, 'Period 1 Science', TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '09:00:00'), TIMESTAMP(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '09:45:00'), 0, 0, 0, 1, 0, 0, 3002, 'teacher', 201, NOW(6), '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `attendance_time_start` = VALUES(`attendance_time_start`),
  `attendance_time_end` = VALUES(`attendance_time_end`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `attendance_period_student_list` (
  `attendance_period_student_list_id`, `attendance_period_id`, `school_id`, `school_class_id`, `student_id`,
  `subject_id`, `school_div_id`, `period_number`, `date`, `student_is_expected`, `student_is_late`,
  `student_is_present`, `check_in_submitted`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1, 1001, 1, 1, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 1, 0, 1, 0, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 1, 1, 1, 1002, 1, 1, 1, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 1, 0, 1, 0, 0, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `date` = VALUES(`date`),
  `student_is_present` = 1,
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `feedback` (
  `feedback_id`, `attendance_period_id`, `teacher_id`, `session_id`, `subject_id`, `school_div_id`,
  `school_class_id`, `school_id`, `is_live`, `next_session_id`, `start_date`, `expiry_date`,
  `expiry_warning_sent`, `is_expired`, `is_deleted`, `feedback_date`, `date_created`, `date_modified`
) VALUES
  (1, 1, 3001, 1, 1, 1, 1, 1, 1, NULL, NOW(6), DATE_ADD(NOW(6), INTERVAL 7 DAY), 0, 0, 0, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 2, 3002, 2, 2, 2, 2, 2, 1, NULL, NOW(6), DATE_ADD(NOW(6), INTERVAL 7 DAY), 0, 0, 0, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `expiry_date` = VALUES(`expiry_date`),
  `feedback_date` = VALUES(`feedback_date`),
  `is_expired` = 0,
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `feedback_results` (
  `feedback_result_id`, `feedback_id`, `max_valid_votes`, `valid_yes`, `valid_no`, `total_votes`,
  `total_yes`, `total_no`, `date_created`, `date_modified`
) VALUES
  (1, 1, 2, 0, 0, 0, 0, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 2, 0, 0, 0, 0, 0, 0, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `feedback_student_list` (
  `feedback_student_list_id`, `attendance_period_student_list_id`, `student_id`, `feedback_id`,
  `teacher_id`, `school_class_id`, `school_div_id`, `subject_id`, `five_minute_expiry_warning_sent`,
  `vote_charac`, `is_deleted`
) VALUES
  (1, 1, 1001, 1, 3001, 1, 1, 1, 0, 'aa', 0),
  (2, 2, 1002, 1, 3001, 1, 1, 1, 0, 'aa', 0)
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0;

INSERT INTO `feedback_evaluated` (
  `feedback_evaluated_id`, `school_class_id`, `school_div_id`, `school_id`, `subject_id`, `teacher_id`, `evaluation`
) VALUES
  (1, 1, 1, 1, 1, 3001, 90),
  (2, 2, 2, 2, 2, 3002, 88)
ON DUPLICATE KEY UPDATE
  `evaluation` = VALUES(`evaluation`);

INSERT INTO `feedback_doubt_chat` (
  `feedback_doubt_chat_id`, `feedback_id`, `school_class_id`, `school_div_id`, `feedback_student_list_id`,
  `teacher_id`, `school_id`, `subject_id`, `room`, `title`, `description`, `last_message`,
  `total_message_count`, `is_closed`, `created_by_feedback_chat_user_id`, `closed_by_feedback_chat_user_id`,
  `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1, 1, 3001, 1, 1, 'fb-doubt-1', 'Clarify unlike denominators', 'How do we pick the least common denominator quickly?', 'Use the LCM of both denominators.', 2, 0, NULL, NULL, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_closed` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `feedback_chat_users` (
  `feedback_chat_user_id`, `feedback_doubt_chat_id`, `mute_by_user`, `is_creator`, `user_prime_id`,
  `user_account_id`, `user_sub_account_type`, `message_read_count`, `date_modified`, `date_created`
) VALUES
  (1, 1, 0, 1, 101, 1001, 'student', 2, NOW(6), '2026-01-01 00:00:00.000000'),
  (2, 1, 0, 0, 104, 3001, 'teacher', 2, NOW(6), '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `date_modified` = VALUES(`date_modified`);

UPDATE `feedback_doubt_chat` SET `created_by_feedback_chat_user_id` = 1 WHERE `feedback_doubt_chat_id` = 1;

INSERT INTO `feedback_chat_messages` (
  `session_chat_message_id`, `feedback_chat_user_id`, `firebase_message_id`, `message`, `message_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, NULL, 'Could we review one example with 6 and 8 as denominators?', 'text', '2026-01-01 10:00:00.000000', '2026-01-01 10:00:00.000000'),
  (2, 2, NULL, 'Use the LCM of both denominators (24) so both fractions share a common grid.', 'text', '2026-01-01 10:05:00.000000', '2026-01-01 10:05:00.000000')
ON DUPLICATE KEY UPDATE
  `message` = VALUES(`message`);

INSERT INTO `assignments` (
  `assignment_id`, `type`, `school_id`, `school_div_id`, `teacher_id`, `subject_id`, `school_class_id`,
  `title`, `description`, `link`, `is_expired`, `is_session_to_session`, `from_session_id`, `to_session_id`,
  `start_date`, `expiry_date`, `each_assignment_is_unique`, `has_student_online_submission`, `check_for_plagiarism`,
  `has_grading`, `passing_grade`, `max_grade`, `is_deleted`, `is_closed`, `start_notification_sent`,
  `expiring_notification_sent`, `created_by_user_prime_id`, `created_by_user_account_id`,
  `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 'Division', 1, 1, 3001, 1, 1, 'Fractions Practice Set 1', 'Solve exercises 1 to 10 from Chapter 1.', NULL, 0, 0, 1, NULL, '2026-01-01 00:00:00.000000', DATE_ADD(NOW(6), INTERVAL 14 DAY), 0, 1, 0, 1, 40, 100, 0, 0, 1, 0, 104, 3001, 'teacher', '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 'Division', 2, 2, 3002, 2, 2, 'Forces Worksheet 1', 'Label balanced forces in 5 everyday examples.', NULL, 0, 0, 2, NULL, '2026-01-01 00:00:00.000000', DATE_ADD(NOW(6), INTERVAL 14 DAY), 0, 1, 0, 1, 40, 100, 0, 0, 1, 0, 201, 3002, 'teacher', '2026-01-01 00:00:00.000000', NOW(6)),
  (3, 'Division', 1, 1, 3001, 1, 1, 'Decimal Word Problems Set 2', 'Complete 6 real-life shopping and distance decimal conversions.', NULL, 0, 0, 1, NULL, DATE_SUB(NOW(6), INTERVAL 1 DAY), DATE_ADD(NOW(6), INTERVAL 5 DAY), 0, 1, 0, 1, 40, 100, 0, 0, 1, 0, 104, 3001, 'teacher', DATE_SUB(NOW(6), INTERVAL 1 DAY), NOW(6)),
  (4, 'Division', 1, 1, 3011, 3, 1, 'Reading Inference Reflection', 'Write a short paragraph citing two story clues from Chapter 1.', NULL, 0, 0, 3, NULL, DATE_SUB(NOW(6), INTERVAL 2 DAY), DATE_ADD(NOW(6), INTERVAL 4 DAY), 0, 1, 0, 1, 40, 100, 0, 0, 1, 0, 111, 3011, 'teacher', DATE_SUB(NOW(6), INTERVAL 2 DAY), NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `expiry_date` = VALUES(`expiry_date`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `assignment_results` (
  `assignment_result_id`, `assignment_id`, `teacher_id`, `student_id`, `rank`, `grade`, `is_deleted`,
  `completed_by_student`, `checked_by_teacher`, `teacher_has_commented`, `teacher_comment`, `is_pending`,
  `is_resubmission`, `student_submission_link`, `checked_for_plagiarism`, `plagiarism_result_link`,
  `plagiarism_result`, `date_created`, `date_modified`
) VALUES
  (1, 1, 3001, 1001, 1, 95, '0', 1, 1, 1, 'Clean work!', 0, 0, 'https://aya.example.test/submissions/asha-fractions.pdf', 0, NULL, NULL, '2026-01-02 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `grade` = VALUES(`grade`),
  `is_deleted` = '0',
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `library_books` (
  `library_book_id`, `subject_id`, `title`, `description`, `author`, `book_link`, `book_store_id`,
  `image_link`, `is_deleted`, `click_count`, `is_public`, `school_id`, `number_of_pages`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Visual Fractions Handbook', 'Illustrated workbook for Grade 5 fraction fluency.', 'Dr. S. Kulkarni', 'https://aya.example.test/library/fractions-handbook.pdf', NULL, NULL, 0, 12, 1, 1, '64', 104, 3001, 'teacher', '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 2, 'Vidyavihar Physics Primer', 'Introductory guide to forces and energy.', 'Prof. R. Iyer', 'https://aya.example.test/library/physics-primer.pdf', NULL, NULL, 0, 7, 0, 2, '80', 201, 3002, 'teacher', '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `library_videos` (
  `library_video_id`, `subject_id`, `is_deleted`, `is_public`, `school_id`, `youtube_id`, `video_link`,
  `image_link`, `click_count`, `author`, `duration`, `title`, `description`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 0, 1, 1, NULL, 'https://aya.example.test/videos/equivalent-fractions', NULL, 9, 'Kabir Sharma', '08:45', 'Equivalent Fractions Explained', 'Visual walkthrough using fraction bars.', 104, 3001, 'teacher', '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `library_apps` (
  `library_app_id`, `subject_id`, `title`, `description`, `author`, `app_link`, `app_package_name`,
  `image_link`, `is_deleted`, `is_public`, `click_count`, `school_id`, `rating`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Fraction Sandbox', 'Interactive fraction tiles simulator.', 'Aya Learning Labs', 'https://aya.example.test/apps/fraction-sandbox', NULL, NULL, 0, 1, 4, 1, '4.8', 104, 3001, 'teacher', '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `library_games` (
  `library_game_id`, `subject_id`, `title`, `description`, `author`, `game_link`, `game_package_name`,
  `image_link`, `is_deleted`, `click_count`, `is_public`, `school_id`, `rating`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Number Line Sprint', 'Timed fraction ordering puzzle.', 'Aya Learning Labs', 'https://aya.example.test/games/number-line-sprint', NULL, NULL, 0, 6, 1, 1, '4.9', 104, 3001, 'teacher', '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `quiz_database` (
  `quiz_database_id`, `subject_id`, `chapter_id`, `question`, `question_has_text`, `question_image_link`,
  `question_has_image`, `number_of_options`, `option_a`, `option_a_is_answer`, `option_b`, `option_b_is_answer`,
  `option_c`, `option_c_is_answer`, `option_d`, `option_d_is_answer`, `used_count`, `correctly_answered_count`,
  `difficulty`, `is_deleted`, `created_by_main_id`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 'Which fraction is equivalent to 1/2?', 1, NULL, 0, 4, '2/4', 1, '2/3', 0, '3/5', 0, '1/4', 0, 10, 8, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 1, 1, 'What is 0.75 expressed as a simplified fraction?', 1, NULL, 0, 4, '1/4', 0, '3/4', 1, '2/5', 0, '4/5', 0, 8, 6, 2, 0, 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (3, 2, 2, 'Which force opposes motion between two surfaces in contact?', 1, NULL, 0, 4, 'Gravity', 0, 'Friction', 1, 'Magnetism', 0, 'Buoyancy', 0, 5, 4, 1, 0, 1, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `question` = VALUES(`question`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `quiz_overall_leaderboard` (
  `quiz_overall_leaderboard_id`, `school_class_id`, `course_year_id`, `student_id`, `points`,
  `school_rank_number_one_streak`, `app_rank_number_one_streak`, `is_deleted`, `is_expired`,
  `last_played_rank`, `date_created`, `date_expired`, `date_modified`
) VALUES
  (1, 1, 1, 1001, 140, 2, 0, 0, 0, 1, '2026-01-01 00:00:00.000000', DATE_ADD(NOW(6), INTERVAL 30 DAY), NOW(6)),
  (2, 1, 1, 1002, 110, 0, 0, 0, 0, 2, '2026-01-01 00:00:00.000000', DATE_ADD(NOW(6), INTERVAL 30 DAY), NOW(6))
ON DUPLICATE KEY UPDATE
  `points` = VALUES(`points`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `conversation_games` (
  `conversation_game_id`, `school_id`, `title`, `is_closed`, `is_deleted`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`,
  `date_created`, `date_modified`
) VALUES
  (1, 1, 'Grade 5 Math Vocabulary Duel', 0, 0, 104, 3001, 'teacher', '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 2, 'Vidyavihar Science Terms', 0, 0, 201, 3002, 'teacher', '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `conversation_questions` (
  `conversation_question_id`, `school_id`, `type`, `word`, `has_image`, `image_link`,
  `is_deleted`, `used_count`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Mathematics', 'Numerator', 0, NULL, 0, 2, '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 1, 'Mathematics', 'Denominator', 0, NULL, 0, 1, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `word` = VALUES(`word`),
  `is_deleted` = 0;

INSERT INTO `conversation_players` (
  `conversation_player_id`, `conversation_game_id`, `user_prime_id`, `user_account_id`, `user_sub_account_type`,
  `points`, `is_creator`, `is_deleted`, `date_created`
) VALUES
  (1, 1, 104, 3001, 'teacher', 10, 1, 0, '2026-01-01 00:00:00.000000'),
  (2, 1, 101, 1001, 'student', 15, 0, 0, '2026-01-01 00:00:00.000000'),
  (3, 2, 201, 3002, 'teacher', 5, 1, 0, '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `points` = VALUES(`points`),
  `is_deleted` = 0;

INSERT INTO `conversation_words` (
  `conversation_word_id`, `conversation_question_id`, `conversation_player_id`, `conversation_opponent_player_id`,
  `is_answered`, `is_pending`
) VALUES
  (1, 1, 2, 1, 1, 0),
  (2, 2, 1, 2, 0, 0)
ON DUPLICATE KEY UPDATE
  `is_answered` = VALUES(`is_answered`);

INSERT INTO `review` (
  `review_id`, `chapter_id`, `subject_id`, `question_text`, `question_has_text`, `answer_text`, `answer_has_text`,
  `question_has_image`, `question_image_link`, `answer_has_image`, `answer_image_link`, `is_deleted`, `fav_count`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 'Define an improper fraction.', 1, 'A fraction where the numerator is greater than or equal to the denominator.', 1, 0, NULL, 0, NULL, 0, 1, 104, 3001, 'teacher', '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 2, 2, 'What is Newton''s first law of motion?', 1, 'An object remains at rest or in uniform motion unless acted upon by a net external force.', 1, 0, NULL, 0, NULL, 0, 0, 201, 3002, 'teacher', '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `question_text` = VALUES(`question_text`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `review_favorites` (
  `review_favorite_id`, `review_id`, `chapter_id`, `subject_id`, `is_deleted`, `user_prime_id`,
  `user_account_id`, `user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1, 0, 101, 1001, NULL, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `lesson_plans` (
  `lesson_plan_id`, `title`, `subject_id`, `chapter_id`, `school_id`, `is_deleted`, `is_public`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 'Week 1: Equivalent Fractions & Number Lines', 1, 1, 1, 0, 1, 104, 3001, 'teacher', '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 'Week 1: Balanced & Unbalanced Forces', 2, 2, 2, 0, 0, 201, 3002, 'teacher', '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `lesson_plan_pages` (
  `lesson_plan_page_id`, `lesson_plan_id`, `has_image`, `image_link`, `has_text`, `text`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 1, 0, NULL, 1, 'Warm-up: fold paper strips into halves, quarters, and eighths to compare area.', 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 2, 0, NULL, 1, 'Activity: measure spring scale tension across smooth and rough surfaces.', 0, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `text` = VALUES(`text`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `achievements` (
  `achievement_id`, `school_id`, `school_class_id`, `school_div_id`, `type`, `title`, `description`,
  `points`, `achievement_abb`, `achievement_image_link`, `achievement_has_image`,
  `achievement_has_title_image`, `achievement_title_image_link`, `is_awarded`, `is_deleted`,
  `created_by_teacher`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1, 'Exam', 'Math Excellence Star', 'Top score in Term 1 Unit Test 1.', 50, 'MES', NULL, 0, 0, NULL, 1, 0, 1, '2026-11-20 10:00:00.000000', NOW(6)),
  (2, 2, 2, 2, 'Attendance', 'Lab Safety Steward', 'Zero lab safety infractions across Term 1.', 30, 'LSS', NULL, 0, 0, NULL, 1, 0, 1, '2026-11-20 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `achievement_students` (
  `achievement_student_id`, `achievement_id`, `student_id`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1001, 0, '2026-11-20 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 7. Campus Ops: Holidays, Requests, Leaves, Enquiries, Medical, Support
-- ---------------------------------------------------------------------------
INSERT INTO `holidays` (
  `holiday_id`, `school_id`, `holiday_title`, `holiday_description`, `holiday_from_date`, `holiday_to_date`,
  `holiday_has_image`, `holiday_image_link`, `notification_sent`, `holiday_done`, `holiday_type`,
  `number_of_days`, `is_deleted`, `created_by_user_prime_id`, `created_by_user_account_id`,
  `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Winter Break', 'Term 1 winter campus recess for students and faculty.', '2027-01-15', '2027-01-24', 0, NULL, 1, 0, 'school', 10, 0, 105, 4001, 'principal', '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 2, 'Vidyavihar Founders Day', 'Annual campus holiday for School 2.', '2026-12-28', '2026-12-28', 0, NULL, 1, 0, 'school', 1, 0, 107, 5002, 'school_admin', '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `holiday_title` = VALUES(`holiday_title`),
  `holiday_from_date` = VALUES(`holiday_from_date`),
  `holiday_to_date` = VALUES(`holiday_to_date`),
  `number_of_days` = VALUES(`number_of_days`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `holiday_school` (`holiday_school_id`, `holiday_id`)
VALUES (1, 1), (2, 2)
ON DUPLICATE KEY UPDATE `holiday_id` = VALUES(`holiday_id`);

INSERT INTO `holiday_all` (`holiday_all_id`, `holiday_id`)
VALUES (1, 1)
ON DUPLICATE KEY UPDATE `holiday_id` = VALUES(`holiday_id`);

INSERT INTO `holiday_class` (`holiday_class_id`, `holiday_id`, `school_class_id`)
VALUES (1, 1, 1)
ON DUPLICATE KEY UPDATE `holiday_id` = VALUES(`holiday_id`);

INSERT INTO `holiday_staff` (`holiday_staff_id`, `holiday_id`)
VALUES (1, 1)
ON DUPLICATE KEY UPDATE `holiday_id` = VALUES(`holiday_id`);

INSERT INTO `holiday_individual` (
  `holiday_individual_id`, `is_leave_application`, `holiday_id`, `user_prime_id`, `user_account_id`, `user_sub_account_type`
) VALUES
  (1, 1, 1, 101, 1001, 'student'),
  (2, 1, 1, 104, 3001, 'teacher')
ON DUPLICATE KEY UPDATE `holiday_id` = VALUES(`holiday_id`);

INSERT INTO `request_principal` (
  `request_principal_id`, `school_id`, `title`, `description`, `is_replied`, `is_approved`, `is_deleted`,
  `replied_by_principal_id`, `reply_title`, `reply_description`, `created_by_user_prime_id`,
  `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_replied`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Projector Calibration Request', 'Classroom 101 projector needs focus recalibration before assembly.', 0, NULL, 0, NULL, NULL, NULL, 104, 3001, 'teacher', NULL, '2026-12-10 09:00:00.000000', NOW(6)),
  (2, 2, 'Lab Equipment Order', 'Requesting 10 new spring scales for Grade 6-B.', 0, NULL, 0, NULL, NULL, NULL, 201, 3002, 'teacher', NULL, '2026-12-10 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `request_class_teacher` (
  `request_class_teacher_id`, `school_id`, `class_teacher_id`, `title`, `description`, `is_replied`, `is_approved`,
  `is_deleted`, `reply_title`, `reply_description`, `created_by_user_prime_id`, `created_by_user_account_id`,
  `created_by_user_sub_account_type`, `is_leave_application`, `start_date`, `end_date`, `date_replied`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 'Family Event Leave', 'Asha will attend a family ceremony.', 1, 1, 0, 'Approved', 'Noted by class teacher.', 103, 2001, 'guardian', 1, '2026-12-18', '2026-12-18', '2026-12-17 10:00:00.000000', '2026-12-16 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `approved_student_leave_applications` (
  `approved_leave_application_id`, `holiday_individual_id`, `request_class_teacher_id`
) VALUES
  (1, 1, 1)
ON DUPLICATE KEY UPDATE `request_class_teacher_id` = VALUES(`request_class_teacher_id`);

INSERT INTO `request_hr_leave_application` (
  `hr_request_leave_application_id`, `school_id`, `title`, `description`, `start_date`, `end_date`,
  `is_replied`, `is_approved`, `is_deleted`, `replied_by_hr_id`, `reply_title`, `reply_description`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`,
  `date_replied`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Conference Attendance Leave', 'Attending regional math pedagogy workshop.', '2026-12-22', '2026-12-22', 1, 1, 0, 1, 'Approved', 'Substitution arranged.', 104, 3001, 'teacher', '2026-12-15 11:00:00.000000', '2026-12-14 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `approved_leave_applications` (
  `approved_leave_application_id`, `holiday_individual_id`, `hr_request_leave_application_id`
) VALUES
  (1, 2, 1)
ON DUPLICATE KEY UPDATE `hr_request_leave_application_id` = VALUES(`hr_request_leave_application_id`);

INSERT INTO `enquiries` (
  `enquiry_id`, `guest_school_id`, `is_school_prime`, `enquiry_type`, `enquiry_user_account_type`,
  `enquiry_title`, `enquiry_description`, `enquiry_has_image`, `enquiry_image_link`, `enquiry_is_closed`,
  `enquiry_room`, `is_deleted`, `last_message`, `total_message_count`, `created_by_enquiry_user_id`,
  `closed_by_enquiry_user_id`, `date_created`, `date_modified`, `date_closed`
) VALUES
  (1, 1, 1, 1, 'guardian', 'School Bus Route Inquiry', 'Checking pickup schedule near North Park gate.', 0, NULL, 0, 'enq-room-1', 0, 'Route B stops at 07:50 AM.', 1, NULL, NULL, '2026-12-10 09:00:00.000000', NOW(6), NULL),
  (2, 2, 1, 1, 'teacher', 'Vidyavihar Lab Safety Kit', 'Confirming goggles inventory for Term 2.', 0, NULL, 0, 'enq-room-2', 0, 'Stock confirmed.', 1, NULL, NULL, '2026-12-10 09:00:00.000000', NOW(6), NULL)
ON DUPLICATE KEY UPDATE
  `enquiry_title` = VALUES(`enquiry_title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `enquiry_users` (
  `enquiry_user_id`, `enquiry_id`, `user_id`, `is_mute`, `is_prime`, `is_creator`, `message_read_count`, `date_created`, `date_modified`
) VALUES
  (1, 1, 103, 0, 1, 1, 1, '2026-12-10 09:00:00.000000', NOW(6)),
  (2, 2, 201, 0, 1, 1, 1, '2026-12-10 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `date_modified` = VALUES(`date_modified`);

UPDATE `enquiries` SET `created_by_enquiry_user_id` = 1 WHERE `enquiry_id` = 1;
UPDATE `enquiries` SET `created_by_enquiry_user_id` = 2 WHERE `enquiry_id` = 2;

INSERT INTO `enquiries_prime_users` (
  `enquiries_prime_user_id`, `enquiry_id`, `enquiry_user_id`, `user_prime_id`, `user_account_id`, `user_sub_account_type`
) VALUES
  (1, 1, 1, 103, 2001, 'guardian'),
  (2, 2, 2, 201, 3002, 'teacher')
ON DUPLICATE KEY UPDATE `user_prime_id` = VALUES(`user_prime_id`);

INSERT INTO `enquiry_chat_messages` (
  `enquiry_chat_message_id`, `enquiry_id`, `enquiry_user_id`, `message`, `firebase_message_id`, `message_type`, `date_created`
) VALUES
  (1, 1, 1, 'Route B stops at 07:50 AM.', NULL, 'text', '2026-12-10 09:05:00.000000')
ON DUPLICATE KEY UPDATE `message` = VALUES(`message`);

INSERT INTO `medical_emergency_students` (
  `medical_emergency_student_id`, `student_id`, `family_doctor_name`, `family_doctor_phone_number`,
  `blood_group`, `allergies`, `special_needs`, `date_created`, `date_modified`
) VALUES
  (1, 1001, 'Dr. K. Verma', '+910000000091', 'O+', 'None known', 'None', '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 1002, 'Dr. K. Verma', '+910000000091', 'B+', 'Peanuts (mild)', 'Keep backup inhaler in nurse office', '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `family_doctor_name` = VALUES(`family_doctor_name`),
  `blood_group` = VALUES(`blood_group`),
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `medical_emergency_employees` (
  `medical_emergency_employee_id`, `employee_id`, `family_doctor_name`, `family_doctor_phone_number`,
  `blood_group`, `allergies`, `special_needs`, `emergency_contact_name`, `emergency_contact_phone_number`,
  `date_created`, `date_modified`
) VALUES
  (1, 1, 'Dr. M. Rao', '+910000000092', 'A+', 'None', 'None', 'Priya Sharma', '+910000000093', '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 3, 'Dr. N. Sen', '+910000000094', 'AB+', 'None', 'None', 'Arjun Rao', '+910000000095', '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `family_doctor_name` = VALUES(`family_doctor_name`),
  `emergency_contact_name` = VALUES(`emergency_contact_name`),
  `blood_group` = VALUES(`blood_group`),
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `client_support` (
  `client_support_id`, `client_support_title`, `client_support_description`, `client_support_room`,
  `client_support_has_image`, `client_support_image_link`, `client_support_urgency_level`,
  `user_account_type`, `client_support_is_closed`, `is_deleted`, `is_prime`, `last_message`,
  `total_message_count`, `created_by_client_support_user_id`, `closed_by_client_support_user_id`,
  `client_support_date_created`, `client_support_date_modified`, `client_support_date_closed`
) VALUES
  (1, 'Bulk Timetable Import Question', 'Need guidance importing Term 2 CSV template.', 'support-room-1', 0, NULL, 2, 'school_admin', 0, 0, 1, 'Shared CSV template link.', 1, NULL, NULL, '2026-12-12 09:00:00.000000', NOW(6), NULL),
  (2, 'Vidyavihar Portal Access Setup', 'Confirming teacher onboarding checklist.', 'support-room-2', 0, NULL, 1, 'school_admin', 0, 0, 1, 'Onboarding checklist ready.', 1, NULL, NULL, '2026-12-12 09:00:00.000000', NOW(6), NULL)
ON DUPLICATE KEY UPDATE
  `client_support_title` = VALUES(`client_support_title`),
  `is_deleted` = 0,
  `client_support_date_modified` = VALUES(`client_support_date_modified`);

INSERT INTO `client_support_users` (
  `client_support_user_id`, `client_support_id`, `user_id`, `is_prime`, `mute_by_user`,
  `message_read_count`, `is_creator`, `date_created`, `date_modified`
) VALUES
  (1, 1, 106, 1, 0, 1, 1, '2026-12-12 09:00:00.000000', NOW(6)),
  (2, 2, 106, 1, 0, 1, 1, '2026-12-12 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `date_modified` = VALUES(`date_modified`);

UPDATE `client_support` SET `created_by_client_support_user_id` = 1 WHERE `client_support_id` = 1;
UPDATE `client_support` SET `created_by_client_support_user_id` = 2 WHERE `client_support_id` = 2;

INSERT INTO `client_support_prime_users` (
  `client_support_prime_user_id`, `client_support_user_id`, `client_support_id`, `user_prime_id`, `user_account_id`, `user_sub_account_type`
) VALUES
  (1, 1, 1, 106, 5001, 'school_admin'),
  (2, 2, 2, 107, 5002, 'school_admin')
ON DUPLICATE KEY UPDATE `user_prime_id` = VALUES(`user_prime_id`);

INSERT INTO `client_support_messages` (
  `client_support_message_id`, `client_support_user_id`, `client_support_id`, `message_firebase_id`, `message_text`, `message_type`, `date_created`
) VALUES
  (1, 1, 1, NULL, 'Shared CSV template link.', 'text', '2026-12-12 09:05:00.000000')
ON DUPLICATE KEY UPDATE `message_text` = VALUES(`message_text`);

-- ---------------------------------------------------------------------------
-- 8. Settings & Subscriptions
-- ---------------------------------------------------------------------------
INSERT INTO `settings_main` (
  `setting_id`, `main_id`, `title`, `type`, `type_id`, `is_on`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Daily Ops Digest', 'notifications', 'daily_ops_digest', 1, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE `is_on` = VALUES(`is_on`);

INSERT INTO `settings_students` (
  `setting_id`, `student_id`, `title`, `type`, `type_id`, `is_on`, `date_created`, `date_modified`
) VALUES
  (1, 1001, 'Attendance Alerts', 'Attendance', 'attendance_alerts', 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 1001, 'Assignment Reminders', 'Learning', 'assignment_reminders', 1, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE `is_on` = VALUES(`is_on`);

INSERT INTO `settings_teachers` (
  `setting_id`, `teacher_id`, `title`, `type`, `type_id`, `is_on`, `date_created`, `date_modified`
) VALUES
  (1, 3001, 'Feedback Doubt Alerts', 'Feedback', 'feedback_doubt_alerts', 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 3002, 'Feedback Doubt Alerts', 'Feedback', 'feedback_doubt_alerts', 1, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE `is_on` = VALUES(`is_on`);

INSERT INTO `settings_guardians` (
  `setting_id`, `guardian_id`, `title`, `type`, `type_id`, `is_on`, `date_created`, `date_modified`
) VALUES
  (1, 2001, 'Fee Due Reminders', 'Fees', 'fee_due_reminders', 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 2001, 'Daily Attendance Summary', 'Attendance', 'daily_attendance_summary', 1, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE `is_on` = VALUES(`is_on`);

INSERT INTO `settings_principals` (
  `setting_id`, `principal_id`, `title`, `type`, `type_id`, `is_on`, `date_created`, `date_modified`
) VALUES
  (1, 4001, 'Pending Request Escalations', 'Approvals', 'pending_request_escalations', 1, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE `is_on` = VALUES(`is_on`);

INSERT INTO `settings_school_admins` (
  `setting_id`, `school_admin_id`, `title`, `type`, `type_id`, `is_on`, `date_created`, `date_modified`
) VALUES
  (1, 5001, 'Cashflow Variance Alerts', 'Finance', 'cashflow_variance_alerts', 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 5002, 'Cashflow Variance Alerts', 'Finance', 'cashflow_variance_alerts', 1, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE `is_on` = VALUES(`is_on`);

INSERT INTO `subscription_plans` (
  `subscription_plan_id`, `plan_title`, `plan_abb`, `plan_has_image`, `plan_image_link`,
  `number_of_days`, `number_of_grace_days`, `charge_per_student`, `is_sms_free`, `pre_paid_number_of_sms`,
  `charge_per_sms`, `is_prepaid`, `tax_title`, `tax_rate`, `is_deleted`, `created_by_main_id`,
  `date_created`, `date_modified`
) VALUES
  (1, 'Aya Campus Standard', 'ACS', 0, NULL, 365, 14, 15.00, 1, 5000, 0.00, 1, 'GST', 18.00, 0, 1, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `plan_title` = VALUES(`plan_title`),
  `is_deleted` = 0;

INSERT INTO `subscription_clients` (
  `subscription_client_id`, `school_id`, `is_active`, `current_subscription_plan_id`, `running_subscription_bill_id`,
  `has_employee_performance_reviews`, `track_employee_location_during_working_hours`, `employee_review_show`,
  `employee_review_show_scores`, `employee_review_interval`, `has_school_bus_service`,
  `auto_confirm_employee_location_attendance`, `auto_confirm_student_location_attendance`,
  `reference_contact_name`, `reference_contact_phone_number`, `reference_contact_email`,
  `reason_for_deactivation`, `main_school_admin_id`, `handler_main_id`, `created_by_main_id`,
  `date_created`, `date_modified`, `date_activated`
) VALUES
  (1, 1, 1, 1, 1, 1, 0, 1, 1, 30, 0, 0, 0, 'Dev Mehta', '+910000000006', 'admin.dev@aya.example.test', NULL, 5001, 1, 1, '2026-01-01 00:00:00.000000', NOW(6), '2026-01-01 00:00:00.000000'),
  (2, 2, 1, 1, 2, 1, 0, 1, 1, 30, 0, 0, 0, 'Dev Mehta', '+910000000006', 'admin.dev@aya.example.test', NULL, 5002, 1, 1, '2026-01-01 00:00:00.000000', NOW(6), '2026-01-01 00:00:00.000000')
ON DUPLICATE KEY UPDATE
  `is_active` = 1,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `subscription_bills` (
  `subscription_bill_id`, `bill_title`, `billed_subscription_plan_id`, `subscription_client_id`,
  `pre_paid_number_of_students`, `charge_for_active_students`, `charge_for_sms_sent`,
  `total_bill_pre_tax`, `taxed_amount`, `total_bill_post_tax`, `number_of_plan_days_left`,
  `number_of_grace_days_left`, `is_paid`, `is_active`, `is_overdue`, `is_on_grace`, `is_bill_final`,
  `is_deleted`, `date_of_commencement`, `date_of_expiry`, `date_of_grace_expiry`, `date_created`, `date_modified`
) VALUES
  (1, 'Aya Demo Academy - Annual 2026', 1, 1, 200, 3000.00, 0.00, 3000.00, 540.00, 3540.00, 310, 14, 1, 1, 0, 0, 1, 0, '2026-01-01 00:00:00.000000', '2027-01-01 00:00:00.000000', '2027-01-15 00:00:00.000000', '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 'Aya Vidyavihar Campus - Annual 2026', 1, 2, 150, 2250.00, 0.00, 2250.00, 405.00, 2655.00, 310, 14, 1, 1, 0, 0, 1, 0, '2026-01-01 00:00:00.000000', '2027-01-01 00:00:00.000000', '2027-01-15 00:00:00.000000', '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `is_paid` = VALUES(`is_paid`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

COMMIT;
SET SQL_MODE=@OLD_SQL_MODE;
