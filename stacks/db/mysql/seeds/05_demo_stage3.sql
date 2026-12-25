-- Seed: 05_demo_stage3.sql
-- Deterministic, zero-PII synthetic Stage 3 fixtures for local/CI/conformance verification:
--   S3.1 School UPI/GST settings, Fee Plans, Pending & `pending_verification` 12-digit UTR Student Bills + DMS Receipt
--   S3.2 Monthly CashFlow Income & Vendor Invoices + 4-Tab Staff Salary Packages, Dec 2026 Payroll Run & Payslip Docs
--   S3.3 SaaS Subscription Plans, Pending Add-On Invoice (`subscription_bill_id = 3`) & Main Super-Admin Client Notes
--   S3.4 Multi-Step Staff `Assign` Back-Office Tasks & `Plan` Campus Projects (leaving `staff_type_d` Rajesh Sawant unassigned)
--   S3.5 Open Mathematics Teacher & Front-Desk Registrar Vacancies + Shortlisted Candidate Application with DMS Resume
--   S3.6 2024 & 2025 Alumni Batches, Pending Ex-Student Verification Application & Verified Alumni Directory
-- 100% idempotent on replay with FOREIGN_KEY_CHECKS = 1.

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 1;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

START TRANSACTION;

-- ---------------------------------------------------------------------------
-- 0. Synthetic Stage 3 Candidate & Alumni Users (`@aya.example.test`, `AyaDemo!2026`)
-- ---------------------------------------------------------------------------
INSERT INTO `users` (
  `user_id`, `profile_id`, `email`, `name`, `phone`, `country_code`,
  `password_hash`, `user_blocked`, `user_is`, `otp_verified`, `date_created`, `date_modified`
) VALUES
  (130, 'aya-demo-130', 'candidate.aditi@aya.example.test', 'Aditi Kulkarni', '+910000000030', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'guest', 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (131, 'aya-demo-131', 'alumni.arjun@aya.example.test', 'Arjun Deshpande', '+910000000031', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'ex_student', 1, '2026-01-01 00:00:00.000000', NOW(6)),
  (132, 'aya-demo-132', 'applicant.riya@aya.example.test', 'Riya Sawant', '+910000000032', '+91', '$2b$10$.Ls8xAewrDnf20pKP4Ld.ecrIZQgUB9OpfrIgrS.Btht2.TmygmGK', 0, 'guest', 1, '2026-01-01 00:00:00.000000', NOW(6))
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
  (131, 1, 131, 'ex_student', 'ex_student', 'ARD', 'Arjun', '', 'Deshpande', 'male', '2007-03-14', '', '', 0, 106, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `school_id` = VALUES(`school_id`),
  `user_id` = VALUES(`user_id`),
  `primary_account_type` = VALUES(`primary_account_type`),
  `default_account_type` = VALUES(`default_account_type`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 1. Stage 3 DMS Documents (IDs 30..33: Fee Receipt, Dec Payslip, Candidate Resume, Vendor Invoice)
-- ---------------------------------------------------------------------------
INSERT INTO `dms_documents` (
  `document_id`, `school_id`, `folder_id`, `school_class_id`, `school_div_id`,
  `title`, `description`, `category`, `visibility_scope`, `requirement_id`,
  `owner_entity_type`, `owner_entity_id`, `verification_status`, `verified_by_prime_id`,
  `verified_at`, `rejection_reason`, `expires_at`, `reminder_days_before`,
  `current_version_id`, `version_count`, `created_by_user_id`, `created_by_prime_id`, `created_by_role`,
  `is_deleted`, `deleted_at`, `created_at`, `updated_at`
) VALUES
  (30, 1, 13, 1, 1, 'Official Fee Receipt - Term 1 Tuition Fee (Asha Patel)', 'Verified UPI fee receipt #AYA-S1-FEEREC-2026-0001.', 'fee_receipt', 'accounts_finance', NULL, 'student', 1001, 'verified', 114, '2026-01-05 10:05:00.000000', NULL, NULL, 30, NULL, 1, 114, 114, 'staff', 0, NULL, '2026-01-05 10:05:00.000000', NOW(6)),
  (31, 1, 12, NULL, NULL, 'Official Payslip - 2026-12 - Kabir Sharma', 'December 2026 faculty salary payslip (EMP-S1-001).', 'payslip', 'hr_confidential', NULL, 'staff', 104, 'verified', 114, '2026-12-01 09:10:00.000000', NULL, NULL, 30, NULL, 1, 114, 114, 'staff', 0, NULL, '2026-12-01 09:10:00.000000', NOW(6)),
  (32, 1, 12, NULL, NULL, 'Candidate Resume - Aditi Kulkarni (M.Sc. Mathematics, B.Ed.)', 'Curriculum vitae submitted for Mathematics Faculty opening.', 'resume', 'hr_confidential', NULL, 'application', 1, 'verified', 113, '2026-12-10 11:00:00.000000', NULL, NULL, 30, NULL, 1, 130, 113, 'staff', 0, NULL, '2026-12-10 10:30:00.000000', NOW(6)),
  (33, 1, 13, NULL, NULL, 'Campus Electricity & Solar Grid Invoice - Dec 2026', 'Monthly utility bill voucher attached to December cashflow.', 'voucher', 'accounts_finance', 4, 'cash_flow', 4, 'verified', 114, '2026-12-08 15:00:00.000000', NULL, NULL, 30, NULL, 1, 114, 114, 'staff', 0, NULL, '2026-12-08 15:00:00.000000', NOW(6)),
  (50, 1, NULL, NULL, NULL, 'Grade 10 Official Marksheet (Batch 2024) - Sana Shaikh', 'Certified final examination marksheet (95.2% Distinction).', 'certificate', 'private', NULL, 'student', 8001, 'verified', 105, '2024-05-31 10:00:00.000000', NULL, NULL, 30, NULL, 1, 117, 117, 'ex_student', 0, NULL, '2024-05-31 10:00:00.000000', NOW(6)),
  (51, 1, NULL, NULL, NULL, 'School Leaving Certificate (Batch 2024) - Sana Shaikh', 'Official duplicate copy of Transfer & Leaving Certificate (AYA/LC/2024/0014).', 'transfer_certificate', 'private', NULL, 'student', 8001, 'verified', 105, '2024-05-31 10:05:00.000000', NULL, NULL, 30, NULL, 1, 117, 117, 'ex_student', 0, NULL, '2024-05-31 10:05:00.000000', NOW(6)),
  (52, 1, NULL, NULL, NULL, 'Bonafide & Alumni Verification Certificate - Sana Shaikh', 'Verified alumni affiliation letter for higher education and scholarships.', 'certificate', 'private', NULL, 'student', 8001, 'verified', 105, '2024-06-05 11:00:00.000000', NULL, NULL, 30, NULL, 1, 117, 117, 'ex_student', 0, NULL, '2024-06-05 11:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `category` = VALUES(`category`),
  `visibility_scope` = VALUES(`visibility_scope`),
  `owner_entity_type` = VALUES(`owner_entity_type`),
  `owner_entity_id` = VALUES(`owner_entity_id`),
  `is_deleted` = 0,
  `deleted_at` = NULL,
  `updated_at` = VALUES(`updated_at`);

INSERT INTO `dms_document_versions` (
  `version_id`, `document_id`, `school_id`, `version_number`, `storage_driver`,
  `storage_key`, `original_filename`, `mime_type`, `byte_size`, `sha256_checksum`,
  `uploaded_by_user_id`, `uploaded_by_prime_id`, `created_at`
) VALUES
  (30, 30, 1, 1, 'local', 'schools/1/docs/30/v1_fee_receipt_1001.pdf', 'fee-receipt-asha-term1.pdf', 'application/pdf', 1976, 'e4e6fef716bb23f8536bb3ae138896a441de7b09a20450407c8eed3c9daecc56', 114, 114, '2026-01-05 10:05:00.000000'),
  (31, 31, 1, 1, 'local', 'schools/1/docs/31/v1_payslip_2026_12_kabir.pdf', 'payslip-2026-12-kabir-sharma.pdf', 'application/pdf', 1990, '26909f09c2a60f24db9f9273b7beb8dc38beadef6e88a6ae3bd6c1cda65d08be', 114, 114, '2026-12-01 09:10:00.000000'),
  (32, 32, 1, 1, 'local', 'schools/1/docs/32/v1_resume_aditi_kulkarni.pdf', 'aditi-kulkarni-math-resume.pdf', 'application/pdf', 1972, '3e273cfc5911120524a5094dc579c1556ac526790551d073432711e460bbdb28', 130, 113, '2026-12-10 10:30:00.000000'),
  (33, 33, 1, 1, 'local', 'schools/1/docs/33/v1_utility_bill_dec2026.pdf', 'campus-electricity-dec2026.pdf', 'application/pdf', 1906, 'ff4a48ba4c156a30ccf84271e3bfdf0d3a0682f54927964c75ddf01242ba1a10', 114, 114, '2026-12-08 15:00:00.000000'),
  (50, 50, 1, 1, 'local', 'schools/1/docs/50/v1_sana_marksheet_2024.pdf', 'sana-shaikh-marksheet-2024.pdf', 'application/pdf', 2057, 'c38b49ca1d3a4fc4d83e54e591f86b508aded021c4df231f98e5b98b20fe5150', 117, 117, '2024-05-31 10:00:00.000000'),
  (51, 51, 1, 1, 'local', 'schools/1/docs/51/v1_sana_leaving_cert_2024.pdf', 'sana-shaikh-leaving-cert-2024.pdf', 'application/pdf', 2068, '49166ae535b6b5bf2d94341ee323f0b9169c7d4eb0f6337847a6cf276891de7a', 117, 117, '2024-05-31 10:05:00.000000'),
  (52, 52, 1, 1, 'local', 'schools/1/docs/52/v1_sana_bonafide_2024.pdf', 'sana-shaikh-bonafide-2024.pdf', 'application/pdf', 1988, '384c256979fa4b280f7eb7a6e840931f4de44e19ecd46c559badf7b079934794', 117, 117, '2024-06-05 11:00:00.000000')
ON DUPLICATE KEY UPDATE
  `original_filename` = VALUES(`original_filename`),
  `mime_type` = VALUES(`mime_type`),
  `byte_size` = VALUES(`byte_size`),
  `sha256_checksum` = VALUES(`sha256_checksum`);

UPDATE `dms_documents` SET `current_version_id` = 30 WHERE `document_id` = 30;
UPDATE `dms_documents` SET `current_version_id` = 31 WHERE `document_id` = 31;
UPDATE `dms_documents` SET `current_version_id` = 32 WHERE `document_id` = 32;
UPDATE `dms_documents` SET `current_version_id` = 33 WHERE `document_id` = 33;
UPDATE `dms_documents` SET `current_version_id` = 50 WHERE `document_id` = 50;
UPDATE `dms_documents` SET `current_version_id` = 51 WHERE `document_id` = 51;
UPDATE `dms_documents` SET `current_version_id` = 52 WHERE `document_id` = 52;

INSERT INTO `dms_entity_links` (
  `link_id`, `school_id`, `document_id`, `entity_type`, `entity_id`, `created_by_prime_id`, `created_at`
) VALUES
  (30, 1, 30, 'fee', 1, 114, '2026-01-05 10:05:00.000000'),
  (31, 1, 30, 'student', 1001, 114, '2026-01-05 10:05:00.000000'),
  (32, 1, 31, 'staff', 104, 114, '2026-12-01 09:10:00.000000'),
  (33, 1, 32, 'application', 1, 113, '2026-12-10 10:30:00.000000')
ON DUPLICATE KEY UPDATE
  `entity_type` = VALUES(`entity_type`),
  `entity_id` = VALUES(`entity_id`);

-- ---------------------------------------------------------------------------
-- 2. S3.1 School UPI/GST Settings, Fee Plans & Pending / UTR-Verification Student Dues
-- ---------------------------------------------------------------------------
INSERT INTO `aya_school_finance_settings` (
  `school_id`, `receiver_upi_id`, `merchant_name`, `gstin`, `default_tax_rate`, `default_tax_title`,
  `late_fee_grace_days`, `late_fee_flat_amount`, `late_fee_rules_json`, `updated_by_prime_id`
) VALUES
  (1, 'ayademoacademy@sbi', 'Aya Demo Academy Trust', '27AAATA2026B1Z9', 0.00, 'Education Exempt', 7, 250.00,
   JSON_OBJECT('mode', 'flat_after_expiry', 'grace_days', 7, 'flat_amount', 250.00, 'currency', 'INR'), 106),
  (2, 'vidyavihar@hdfcbank', 'Aya Vidyavihar Campus', '27AABCR2026C1Z4', 0.00, 'Education Exempt', 5, 200.00,
   JSON_OBJECT('mode', 'flat_after_expiry', 'grace_days', 5, 'flat_amount', 200.00, 'currency', 'INR'), 107)
ON DUPLICATE KEY UPDATE
  `receiver_upi_id` = VALUES(`receiver_upi_id`),
  `merchant_name` = VALUES(`merchant_name`),
  `gstin` = VALUES(`gstin`),
  `late_fee_grace_days` = VALUES(`late_fee_grace_days`),
  `late_fee_flat_amount` = VALUES(`late_fee_flat_amount`),
  `late_fee_rules_json` = VALUES(`late_fee_rules_json`);

UPDATE `prime_school_fee_plans`
SET `course_year_id` = 1,
    `school_class_id` = 1,
    `late_fee_amount` = 250.00
WHERE `prime_school_fee_plan_id` = 1;

INSERT INTO `prime_school_fee_plans` (
  `prime_school_fee_plan_id`, `school_id`, `prime_school_fee_id`, `course_year_id`, `school_class_id`,
  `is_public`, `plan_title`, `plan_description`, `has_installments`, `number_of_installments`,
  `number_of_days_between_installments`, `total_pre_tax_cost`, `tax_rate`, `tax_title`, `tax_cost`,
  `total_post_tax`, `late_fee_amount`, `is_deleted`, `date_created`, `date_modified`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_account_type`
) VALUES
  (2, 1, 1, 1, 1, 1, 'Quarterly Smart-Campus Plan 2026-27', '4-installment tuition + digital STEM lab plan for Grade 5.', 1, 4, 90, 26000.00, 0.0, 'Education Exempt', 0.00, 26000.00, 300.00, 0, '2026-04-01 00:00:00.000000', NOW(6), 106, 5001, 'school_admin')
ON DUPLICATE KEY UPDATE
  `plan_title` = VALUES(`plan_title`),
  `total_post_tax` = VALUES(`total_post_tax`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

UPDATE `fees`
SET `fee_plan_id` = 1,
    `course_year_id` = 1,
    `school_class_id` = 1,
    `line_items_json` = JSON_ARRAY(
      JSON_OBJECT('title', 'Tuition Fee (Term 1)', 'amount', 5000.00),
      JSON_OBJECT('title', 'Mathematics & Science Lab Consumables', 'amount', 1000.00)
    )
WHERE `fee_id` = 1;

INSERT INTO `fees` (
  `fee_id`, `school_id`, `fee_plan_id`, `course_year_id`, `school_class_id`, `school_div_id`,
  `fee_type`, `title`, `description`, `line_items_json`, `has_late_fee`, `late_fee`,
  `total_pre_tax`, `tax_rate`, `tax_title`, `tax_amount`, `total_post_tax`, `is_live`,
  `is_over_due`, `is_deleted`, `is_closed`, `is_compulsory`, `date_expiry`, `date_live`,
  `one_day_notification_sent`, `one_hour_notification_sent`, `date_created`, `date_modified`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_account_type`
) VALUES
  (4, 1, 2, 1, 1, 1, 'division', 'Term 2 Tuition & Robotics Lab Fee', 'Term 2 core tuition plus hands-on STEM kit.',
   JSON_ARRAY(
     JSON_OBJECT('title', 'Tuition Fee (Term 2)', 'amount', 5500.00),
     JSON_OBJECT('title', 'Robotics & Maker Kit', 'amount', 1000.00)
   ),
   1, 300.00, 6500.00, 0.0, 'Education Exempt', 0.00, 6500.00, 1, 0, 0, 0, 1,
   DATE_ADD(NOW(6), INTERVAL 20 DAY), '2026-12-01 00:00:00.000000', 0, 0, '2026-12-01 00:00:00.000000', NOW(6), 106, 5001, 'school_admin')
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `line_items_json` = VALUES(`line_items_json`),
  `total_post_tax` = VALUES(`total_post_tax`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

UPDATE `fee_students`
SET `payment_status` = 'paid',
    `receipt_document_id` = 30
WHERE `fee_student_id` = 1;

INSERT INTO `fee_students` (
  `fee_student_id`, `fee_id`, `school_id`, `student_id`, `collected_method`, `is_deleted`, `is_paid`,
  `payment_status`, `amount_paid`, `late_fee_applied`, `collected_method_details`, `utr_number`, `upi_txn_ref`,
  `utr_submitted_at`, `submitted_by_prime_id`, `collected_by_user_account_id`, `collected_by_user_account_type`,
  `collected_by_user_prime_id`, `date_created`, `date_modified`, `date_paid`
) VALUES
  (4, 4, 1, 1001, 'upi', 0, 0, 'pending_verification', 0.00, 0, 'UPI UTR submitted by Guardian Meera Patel', '612345678901', 'AYA-FEE-1-4-SEED', '2026-12-18 11:30:00.000000', 103, NULL, NULL, NULL, '2026-12-01 09:00:00.000000', NOW(6), NULL),
  (5, 4, 1, 1002, NULL, 0, 0, 'pending', 0.00, 0, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2026-12-01 09:00:00.000000', NOW(6), NULL)
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 3. S3.2 Monthly CashFlow Vendor Invoices & 4-Tab Staff Payroll
-- ---------------------------------------------------------------------------
UPDATE `cash_flow`
SET `document_id` = 30
WHERE `cash_flow_id` = 1;

INSERT INTO `cash_flow` (
  `cash_flow_id`, `cash_flow_monthly_id`, `school_id`, `is_income`, `title`, `type`, `vendor_name`,
  `amount`, `document_id`, `notes`, `is_deleted`, `created_by_user_prime_id`, `created_by_user_account_id`,
  `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (4, 1, 1, 0, 'December Campus Electricity & Solar Net-Metering', 'utilities', 'State Power Distribution Co.', 14850.00, 33, 'Paid via NEFT; GST invoice archived in DMS.', 0, 114, 6003, 'staff_type_c', '2026-12-08 15:10:00.000000', NOW(6)),
  (5, 1, 1, 0, 'STEM Lab Glassware & Sensor Replenishment', 'vendor_invoice', ' Bharat Scientific Instruments', 9400.00, 13, 'Term 2 lab replenishment.', 0, 114, 6003, 'staff_type_c', '2026-12-10 11:20:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `vendor_name` = VALUES(`vendor_name`),
  `amount` = VALUES(`amount`),
  `document_id` = VALUES(`document_id`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `dms_entity_links` (
  `link_id`, `school_id`, `document_id`, `entity_type`, `entity_id`, `created_by_prime_id`, `created_at`
) VALUES
  (34, 1, 33, 'cash_flow', 4, 114, '2026-12-08 15:10:00.000000')
ON DUPLICATE KEY UPDATE
  `entity_type` = VALUES(`entity_type`),
  `entity_id` = VALUES(`entity_id`);

INSERT INTO `aya_salary_packages` (
  `package_id`, `school_id`, `employee_id`, `title`, `role_band`, `base_salary`,
  `earnings_json`, `deductions_json`, `gross_earnings`, `total_deductions`, `net_salary`,
  `is_active`, `is_deleted`, `created_by_prime_id`, `created_at`, `updated_at`
) VALUES
  (1, 1, 1, 'Senior Class Teacher Grade-A Package', 'teacher', 30000.00,
   JSON_ARRAY(
     JSON_OBJECT('code', 'HRA', 'label', 'House Rent Allowance', 'amount', 9000.00),
     JSON_OBJECT('code', 'DA', 'label', 'Dearness Allowance', 'amount', 4000.00),
     JSON_OBJECT('code', 'TRANSPORT', 'label', 'Transport Allowance', 'amount', 2000.00)
   ),
   JSON_ARRAY(
     JSON_OBJECT('code', 'PF', 'label', 'Provident Fund', 'amount', 1800.00),
     JSON_OBJECT('code', 'TDS', 'label', 'Income Tax (TDS)', 'amount', 500.00),
     JSON_OBJECT('code', 'PT', 'label', 'Professional Tax', 'amount', 200.00)
   ),
   45000.00, 2500.00, 42500.00, 1, 0, 106, '2026-04-01 00:00:00.000000', NOW(6)),
  (2, 1, 2, 'Principal Leadership Package', 'principal', 45000.00,
   JSON_ARRAY(
     JSON_OBJECT('code', 'HRA', 'label', 'House Rent Allowance', 'amount', 13500.00),
     JSON_OBJECT('code', 'DA', 'label', 'Dearness Allowance', 'amount', 4500.00),
     JSON_OBJECT('code', 'TRANSPORT', 'label', 'Transport Allowance', 'amount', 2000.00)
   ),
   JSON_ARRAY(
     JSON_OBJECT('code', 'PF', 'label', 'Provident Fund', 'amount', 2400.00),
     JSON_OBJECT('code', 'TDS', 'label', 'Income Tax (TDS)', 'amount', 1400.00),
     JSON_OBJECT('code', 'PT', 'label', 'Professional Tax', 'amount', 200.00)
   ),
   65000.00, 4000.00, 61000.00, 1, 0, 106, '2026-04-01 00:00:00.000000', NOW(6)),
  (3, 1, 11, 'Subject Faculty Grade-B Package', 'teacher', 28000.00,
   JSON_ARRAY(
     JSON_OBJECT('code', 'HRA', 'label', 'House Rent Allowance', 'amount', 8400.00),
     JSON_OBJECT('code', 'DA', 'label', 'Dearness Allowance', 'amount', 3600.00),
     JSON_OBJECT('code', 'TRANSPORT', 'label', 'Transport Allowance', 'amount', 2000.00)
   ),
   JSON_ARRAY(
     JSON_OBJECT('code', 'PF', 'label', 'Provident Fund', 'amount', 1800.00),
     JSON_OBJECT('code', 'PT', 'label', 'Professional Tax', 'amount', 200.00)
   ),
   42000.00, 2000.00, 40000.00, 1, 0, 106, '2026-04-01 00:00:00.000000', NOW(6)),
  (4, 1, NULL, 'Back-Office Specialist Standard Package', 'staff', 24000.00,
   JSON_ARRAY(
     JSON_OBJECT('code', 'HRA', 'label', 'House Rent Allowance', 'amount', 7200.00),
     JSON_OBJECT('code', 'TRANSPORT', 'label', 'Transport Allowance', 'amount', 1800.00)
   ),
   JSON_ARRAY(
     JSON_OBJECT('code', 'PF', 'label', 'Provident Fund', 'amount', 1500.00),
     JSON_OBJECT('code', 'PT', 'label', 'Professional Tax', 'amount', 200.00)
   ),
   33000.00, 1700.00, 31300.00, 1, 0, 106, '2026-04-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `base_salary` = VALUES(`base_salary`),
  `gross_earnings` = VALUES(`gross_earnings`),
  `total_deductions` = VALUES(`total_deductions`),
  `net_salary` = VALUES(`net_salary`),
  `is_deleted` = 0,
  `updated_at` = VALUES(`updated_at`);

UPDATE `employees` SET `salary_package_id` = 1 WHERE `employee_id` = 1;
UPDATE `employees` SET `salary_package_id` = 2 WHERE `employee_id` = 2;
UPDATE `employees` SET `salary_package_id` = 3 WHERE `employee_id` = 11;
UPDATE `employees` SET `salary_package_id` = 4 WHERE `employee_id` IN (12, 13, 14, 15);

UPDATE `salary_month` SET `month_code` = '2026-12', `created_by_prime_id` = 106 WHERE `salary_month_id` = 1;
UPDATE `salary_month` SET `month_code` = '2026-12', `created_by_prime_id` = 107 WHERE `salary_month_id` = 2;

UPDATE `salary`
SET `package_id` = 1,
    `base_salary` = 30000.00,
    `earnings_breakdown_json` = JSON_ARRAY(
      JSON_OBJECT('code', 'HRA', 'label', 'House Rent Allowance', 'amount', 9000.00),
      JSON_OBJECT('code', 'DA', 'label', 'Dearness Allowance', 'amount', 4000.00),
      JSON_OBJECT('code', 'TRANSPORT', 'label', 'Transport Allowance', 'amount', 2000.00)
    ),
    `deductions_breakdown_json` = JSON_ARRAY(
      JSON_OBJECT('code', 'PF', 'label', 'Provident Fund', 'amount', 1800.00),
      JSON_OBJECT('code', 'TDS', 'label', 'Income Tax (TDS)', 'amount', 500.00),
      JSON_OBJECT('code', 'PT', 'label', 'Professional Tax', 'amount', 200.00)
    ),
    `payment_status` = 'paid',
    `payment_mode` = 'bank_transfer',
    `utr_or_ref` = 'NEFT-DEC26-EMP001',
    `paid_by_prime_id` = 114,
    `paid_at` = '2026-12-01 09:10:00.000000',
    `receipt_document_id` = 31
WHERE `salary_id` = 1;

UPDATE `salary`
SET `package_id` = 2,
    `base_salary` = 45000.00,
    `payment_status` = 'paid',
    `payment_mode` = 'bank_transfer',
    `utr_or_ref` = 'NEFT-DEC26-EMP002',
    `paid_by_prime_id` = 114,
    `paid_at` = '2026-12-01 09:12:00.000000'
WHERE `salary_id` = 2;

-- Pending December 2026 salary rows for Subject Teacher Priya (emp 11) & Registrar Neha (emp 12) ready for 1-click payout
INSERT INTO `salary` (
  `salary_id`, `salary_month_id`, `employee_id`, `package_id`, `base_salary`, `earnings`,
  `earnings_breakdown_json`, `deducations`, `deductions_breakdown_json`, `total_salary`,
  `salary_released`, `payment_status`, `date_created`, `date_modified`
) VALUES
  (4, 1, 11, 3, 28000.00, 42000.00,
   JSON_ARRAY(
     JSON_OBJECT('code', 'HRA', 'label', 'House Rent Allowance', 'amount', 8400.00),
     JSON_OBJECT('code', 'DA', 'label', 'Dearness Allowance', 'amount', 3600.00),
     JSON_OBJECT('code', 'TRANSPORT', 'label', 'Transport Allowance', 'amount', 2000.00)
   ),
   2000.00,
   JSON_ARRAY(
     JSON_OBJECT('code', 'PF', 'label', 'Provident Fund', 'amount', 1800.00),
     JSON_OBJECT('code', 'PT', 'label', 'Professional Tax', 'amount', 200.00)
   ),
   40000.00, 0, 'pending', '2026-12-01 09:00:00.000000', NOW(6)),
  (5, 1, 12, 4, 24000.00, 33000.00,
   JSON_ARRAY(
     JSON_OBJECT('code', 'HRA', 'label', 'House Rent Allowance', 'amount', 7200.00),
     JSON_OBJECT('code', 'TRANSPORT', 'label', 'Transport Allowance', 'amount', 1800.00)
   ),
   1700.00,
   JSON_ARRAY(
     JSON_OBJECT('code', 'PF', 'label', 'Provident Fund', 'amount', 1500.00),
     JSON_OBJECT('code', 'PT', 'label', 'Professional Tax', 'amount', 200.00)
   ),
   31300.00, 0, 'pending', '2026-12-01 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `package_id` = VALUES(`package_id`),
  `base_salary` = VALUES(`base_salary`),
  `total_salary` = VALUES(`total_salary`),
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 4. S3.3 SaaS Subscriptions, Platform UPI/GSTIN, Pending Bill & Main Client Notes
-- ---------------------------------------------------------------------------
INSERT INTO `app_variables` (
  `app_variable_id`, `app_current_version`, `app_minimum_version`, `upi_id`, `gstin`,
  `search_pending`, `next_token`, `last_modified_user_id`, `last_modified_date`
) VALUES
  (1, 133, 130, 'ayaplatform@icici', '27AABCA2026K1Z5', 0, NULL, 118, NOW(6))
ON DUPLICATE KEY UPDATE
  `upi_id` = VALUES(`upi_id`),
  `gstin` = VALUES(`gstin`),
  `last_modified_date` = VALUES(`last_modified_date`);

INSERT INTO `subscription_plans` (
  `subscription_plan_id`, `plan_title`, `plan_abb`, `plan_has_image`, `plan_image_link`,
  `number_of_days`, `number_of_grace_days`, `charge_per_student`, `is_sms_free`, `pre_paid_number_of_sms`,
  `charge_per_sms`, `is_prepaid`, `tax_title`, `tax_rate`, `is_deleted`, `created_by_main_id`,
  `date_created`, `date_modified`
) VALUES
  (2, 'Aya Campus Pro + Live Video Classrooms', 'ACP', 0, NULL, 365, 14, 25.00, 1, 15000, 0.00, 1, 'GST', 18.00, 0, 10, '2026-06-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `plan_title` = VALUES(`plan_title`),
  `charge_per_student` = VALUES(`charge_per_student`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `subscription_bills` (
  `subscription_bill_id`, `bill_title`, `billed_subscription_plan_id`, `subscription_client_id`,
  `pre_paid_number_of_students`, `charge_for_active_students`, `charge_for_sms_sent`,
  `total_bill_pre_tax`, `taxed_amount`, `total_bill_post_tax`, `number_of_plan_days_left`,
  `number_of_grace_days_left`, `is_paid`, `payment_status`, `is_active`, `is_overdue`, `is_on_grace`, `is_bill_final`,
  `is_deleted`, `date_of_commencement`, `date_of_expiry`, `date_of_grace_expiry`, `date_created`, `date_modified`
) VALUES
  (3, 'Aya Demo Academy - Q1 2027 Seat Expansion (60 Students)', 2, 1, 60, 1500.00, 0.00, 1500.00, 270.00, 1770.00, 365, 14, 0, 'pending', 1, 0, 0, 1, 0, '2027-01-01 00:00:00.000000', '2027-12-31 00:00:00.000000', '2028-01-14 00:00:00.000000', '2026-12-15 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `bill_title` = VALUES(`bill_title`),
  `total_bill_post_tax` = VALUES(`total_bill_post_tax`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `client_notes` (
  `client_note_id`, `guest_school_id`, `school_id`, `title`, `description`,
  `is_reminder`, `reminder_date`, `reminder_sent`, `follow_up_status`, `is_deleted`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`,
  `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 'Q1 2027 Live Video Seat Expansion & Bus Fleet Onboarding', 'Principal Vikram Nair confirmed 60 additional Kindergarten & Grade 6 seats starting Jan 2027.', 1, DATE_ADD(NOW(6), INTERVAL 7 DAY), 0, 'open', 0, 118, 10, 'main_admin', '2026-12-15 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `description` = VALUES(`description`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 5. S3.4 Staff Workflow Hub (`assign_task`, `assign_steps`, `plan`, `plan_steps`)
--    Note: employee_id = 15 (Rajesh Sawant, staff_type_d) intentionally left with 0 active tasks!
-- ---------------------------------------------------------------------------
INSERT INTO `assign_task` (
  `assign_task_id`, `school_id`, `title`, `description`, `priority`, `abb`, `has_image`, `image_link`,
  `start_date`, `is_live`, `expiry_date`, `has_steps`, `room`, `created_by_assign_task_people_id`,
  `created_by_prime_id`, `is_closed`, `is_deleted`, `is_expired`, `task_expiry_warning_sent`,
  `total_message_count`, `last_message`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Term 2 Admissions Dossier & TC Vault Audit', 'Verify pending Grade 5 birth certificates and reconcile physical TC rack ADM-R2-B4.', 'high', 'ADM', 0, NULL, '2026-12-15 09:00:00.000000', 1, DATE_ADD(NOW(6), INTERVAL 14 DAY), 1, 'assign-room-1', NULL, 105, 0, 0, 0, 0, 1, 'Batch 1 verified.', '2026-12-15 09:00:00.000000', NOW(6)),
  (2, 1, 'December Vendor GST & UPI Fee Ledger Close', 'Reconcile pending_verification student UTRs and archive utility vouchers.', 'urgent', 'FIN', 0, NULL, '2026-12-18 09:00:00.000000', 1, DATE_ADD(NOW(6), INTERVAL 10 DAY), 1, 'assign-room-2', NULL, 105, 0, 0, 0, 0, 0, NULL, '2026-12-18 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `priority` = VALUES(`priority`),
  `expiry_date` = VALUES(`expiry_date`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `assign_task_people` (
  `assign_task_people_id`, `assign_task_id`, `employee_id`, `mute_by_user`, `is_creator`, `is_deleted`,
  `messages_read_count`, `date_created`, `date_modified`
) VALUES
  (1, 1, 2, 0, 1, 0, 1, '2026-12-15 09:00:00.000000', NOW(6)),
  (2, 1, 12, 0, 0, 0, 1, '2026-12-15 09:00:00.000000', NOW(6)),
  (3, 1, 13, 0, 0, 0, 0, '2026-12-15 09:00:00.000000', NOW(6)),
  (4, 2, 2, 0, 1, 0, 0, '2026-12-18 09:00:00.000000', NOW(6)),
  (5, 2, 14, 0, 0, 0, 0, '2026-12-18 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

UPDATE `assign_task` SET `created_by_assign_task_people_id` = 1 WHERE `assign_task_id` = 1;
UPDATE `assign_task` SET `created_by_assign_task_people_id` = 4 WHERE `assign_task_id` = 2;

INSERT INTO `assign_steps` (
  `assign_step_id`, `assign_task_id`, `step_number`, `step_title`, `is_step_completed`, `is_deleted`,
  `completed_by_assign_task_people_id`, `date_completed`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 'Export Grade 5 pending document checklist from DMS 2.0', 1, 0, 2, '2026-12-16 11:00:00.000000', '2026-12-15 09:00:00.000000', NOW(6)),
  (2, 1, 2, 'Verify Rohan Patel birth certificate scan and log rack code', 0, 0, NULL, NULL, '2026-12-15 09:00:00.000000', NOW(6)),
  (3, 1, 3, 'Sign off Registrar physical custody register with HR', 0, 0, NULL, NULL, '2026-12-15 09:00:00.000000', NOW(6)),
  (4, 2, 1, 'Attach December electricity & lab invoices to CashFlow entries', 1, 0, 5, '2026-12-18 14:00:00.000000', '2026-12-18 09:00:00.000000', NOW(6)),
  (5, 2, 2, 'Reconcile pending 12-digit UPI UTR submissions', 0, 0, NULL, NULL, '2026-12-18 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `step_title` = VALUES(`step_title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `plan` (
  `plan_id`, `school_id`, `title`, `description`, `priority`, `abb`, `has_image`, `image_link`,
  `start_date`, `expiry_date`, `is_live`, `has_steps`, `room`, `created_by_plan_people_id`,
  `created_by_prime_id`, `is_closed`, `is_deleted`, `is_expired`, `plan_expiry_warning_sent`,
  `total_message_count`, `last_message`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Annual STEM & Literary Showcase 2027', 'Cross-department project plan for Grade 5 exhibitions, parent invites, and rubric setup.', 'high', 'STM', 0, NULL, '2026-12-10 09:00:00.000000', DATE_ADD(NOW(6), INTERVAL 30 DAY), 1, 1, 'plan-room-1', NULL, 105, 0, 0, 0, 0, 1, 'Rubrics drafted.', '2026-12-10 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `priority` = VALUES(`priority`),
  `expiry_date` = VALUES(`expiry_date`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `plan_people` (
  `plan_people_id`, `plan_id`, `employee_id`, `mute_by_user`, `is_creator`, `is_deleted`,
  `message_read_count`, `date_created`, `date_modified`
) VALUES
  (1, 1, 2, 0, 1, 0, 1, '2026-12-10 09:00:00.000000', NOW(6)),
  (2, 1, 1, 0, 0, 0, 1, '2026-12-10 09:00:00.000000', NOW(6)),
  (3, 1, 11, 0, 0, 0, 1, '2026-12-10 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

UPDATE `plan` SET `created_by_plan_people_id` = 1 WHERE `plan_id` = 1;

INSERT INTO `plan_steps` (
  `plan_step_id`, `plan_id`, `step_number`, `step_title`, `is_step_completed`, `is_deleted`,
  `completed_by_plan_people_id`, `date_completed`, `date_created`, `date_modified`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`
) VALUES
  (1, 1, 1, 'Finalize Mathematics & Reading showcase rubrics', 1, 0, 2, '2026-12-12 10:00:00.000000', '2026-12-10 09:00:00.000000', NOW(6), 105, 4001, 'principal'),
  (2, 1, 2, 'Assign student project teams in Grade 5-A', 1, 0, 3, '2026-12-14 12:00:00.000000', '2026-12-10 09:00:00.000000', NOW(6), 105, 4001, 'principal'),
  (3, 1, 3, 'Publish guardian invitation circular via Notices', 0, 0, NULL, NULL, '2026-12-10 09:00:00.000000', NOW(6), 105, 4001, 'principal'),
  (4, 1, 4, 'Set up Room 101 demonstration stations', 0, 0, NULL, NULL, '2026-12-10 09:00:00.000000', NOW(6), 105, 4001, 'principal')
ON DUPLICATE KEY UPDATE
  `step_title` = VALUES(`step_title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 6. S3.5 6-Tab Teacher Vacancies & 5-Tab Candidate Resume Portal
-- ---------------------------------------------------------------------------
INSERT INTO `vacancy` (
  `vacancy_id`, `school_id`, `type`, `role_type`, `employment_type`, `title`, `description`,
  `stream_id`, `course_id`, `course_year_id`, `subject_id`, `salary_per_lecture_minimum`,
  `salary_per_lecture_maximum`, `salary_range`, `exp_years_min`, `exp_years_max`, `experience_years`,
  `local_address`, `is_deleted`, `is_closed`, `number_of_applicants`, `created_by_prime_id`,
  `date_created`, `date_modified`
) VALUES
  (1, 1, 'school', 'teacher', 'full_time', 'Middle School Mathematics Faculty (Grades 5-7)', 'Seeking an engaging Mathematics educator experienced in visual fractions, Olympiad coaching, and digital assessments.', 1, 1, 1, 1, 600.00, 900.00, 'INR 42,000 - 52,000 / month', 2, 6, 3, '100 Vidya Vihar Marg, Powai, Mumbai 400076', 0, 0, 1, 105, '2026-12-05 09:00:00.000000', NOW(6)),
  (2, 1, 'school', 'staff', 'full_time', 'Assistant Registrar & Admissions Desk Coordinator', 'Manage parent enquiries, DMS 2.0 admission verification queue, and statutory inward/outward Dak.', 1, 1, 1, NULL, NULL, NULL, 'INR 28,000 - 34,000 / month', 1, 4, 2, '100 Vidya Vihar Marg, Powai, Mumbai 400076', 0, 0, 0, 113, '2026-12-07 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `role_type` = VALUES(`role_type`),
  `salary_range` = VALUES(`salary_range`),
  `local_address` = VALUES(`local_address`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `vacancy_prime_school` (
  `vacancy_prime_school_id`, `vacancy_id`, `prime_school_id`, `created_by_user_prime_id`,
  `created_by_user_account_id`, `created_by_user_sub_account_type`, `closed_by_user_prime_id`,
  `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 105, 4001, 'principal', NULL, '2026-12-05 09:00:00.000000', NOW(6)),
  (2, 2, 1, 113, 6002, 'staff_type_b', NULL, '2026-12-07 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `job_profile` (
  `job_profile_id`, `user_id`, `has_resume`, `resume_link`, `resume_document_id`,
  `highest_qualification`, `exp`, `last_job`, `preferred_role_type`, `expected_salary_range`,
  `date_of_birth`, `bio`, `age`, `date_created`, `date_modified`
) VALUES
  (1, 130, 1, '/api/v1/dms/documents/32/preview', 32, 'M.Sc. Mathematics, B.Ed.', 4, 'Mathematics Teacher at Horizon Public School', 'teacher', 'INR 45,000 - 50,000 / month', '1995-04-19', '4 years teaching middle-school mathematics with hands-on manipulatives and Olympiad mentoring.', 31, '2026-12-09 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `resume_document_id` = VALUES(`resume_document_id`),
  `highest_qualification` = VALUES(`highest_qualification`),
  `bio` = VALUES(`bio`),
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `guest_teacher_subjects` (
  `guest_teacher_subject_id`, `job_profile_id`, `subject_id`, `is_deleted`, `exp`, `salary_per_lecture`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 0, 4, 750.00, '2026-12-09 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `exp` = VALUES(`exp`),
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `vacancy_replies` (
  `vacancy_reply_id`, `vacancy_id`, `candidate_user_id`, `cover_note`, `resume_document_id`,
  `application_status`, `interview_notes`, `is_deleted`, `is_shortlisted`, `is_rejected`,
  `date_created`, `date_modified`
) VALUES
  (1, 1, 130, 'Excited to bring visual fraction labs and timed quiz coaching to Aya Demo Academy Grade 5-7 students.', 32, 'shortlisted', 'Demo lecture scheduled with Principal Vikram Nair.', 0, 1, 0, '2026-12-10 10:35:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `cover_note` = VALUES(`cover_note`),
  `resume_document_id` = VALUES(`resume_document_id`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `vacancy_shortlisted` (
  `vacancy_shortlisted_id`, `vacancy_reply_id`, `vacancy_id`, `is_interview`, `interview_date`, `interview_time`,
  `is_decline`, `interview_number`, `is_approved`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1, '2026-12-26', '11:00:00', 0, 1, 0, 0, '2026-12-11 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `interview_date` = VALUES(`interview_date`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `guest_teacher_reviews` (
  `guest_teacher_review_id`, `school_id`, `vacancy_shortlisted_id`, `guest_teacher_subject_id`,
  `vacancy_id`, `review`, `subject_id`, `user_id`, `is_deleted`, `title`, `description`,
  `is_live`, `teacher_user_id`, `date_live`, `review_left`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1, 1, 5, 1, 105, 0, 'Strong Demo Lesson on Equivalent Fractions', 'Clear board structure, warm student rapport, and crisp formative questioning.', 1, 130, '2026-12-12 12:00:00.000000', 1, '2026-12-12 12:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `review` = VALUES(`review`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `vacancy_messages_list` (
  `vacancy_message_list_id`, `vacancy_id`, `vacancy_reply_id`, `room`, `total_message_count`,
  `last_message`, `is_closed`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 'vacancy-room-1-1', 2, 'Looking forward to Friday 11:00 AM!', 0, 0, '2026-12-11 09:05:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `last_message` = VALUES(`last_message`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `vacancy_message_users` (
  `vacancy_message_user_id`, `vacancy_message_list_id`, `user_id`, `is_prime`, `is_deleted`,
  `mute_by_user`, `message_read_count`, `is_candidate`, `date_created`, `date_modified`
) VALUES
  (1, 1, 105, 1, 0, 0, 2, 0, '2026-12-11 09:05:00.000000', NOW(6)),
  (2, 1, 130, 0, 0, 0, 2, 1, '2026-12-11 09:05:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `vacancy_messages` (
  `vacancy_message_id`, `vacancy_message_list_id`, `vacancy_message_user_id`, `message_firebase_id`,
  `message`, `message_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, NULL, 'Hello Aditi, you are shortlisted for a 20-minute Grade 5 fractions demo lesson on Friday at 11:00 AM.', 'text', '2026-12-11 09:06:00.000000', '2026-12-11 09:06:00.000000'),
  (2, 1, 2, NULL, 'Thank you Sir! Looking forward to Friday 11:00 AM!', 'text', '2026-12-11 09:15:00.000000', '2026-12-11 09:15:00.000000')
ON DUPLICATE KEY UPDATE
  `message` = VALUES(`message`);

-- ---------------------------------------------------------------------------
-- 7. S3.6 Alumni Management (2024 & 2025 Batches, Pending Application, Verified Directory)
-- ---------------------------------------------------------------------------
UPDATE `ex_student_class`
SET `graduation_year` = 2024,
    `description` = 'Graduating Class of 2024 Alumni Cohort'
WHERE `ex_student_class_id` = 1;

INSERT INTO `ex_student_class` (
  `ex_student_class_id`, `school_id`, `graduation_year`, `class_name`, `description`, `class_abb`, `is_deleted`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (2, 1, 2025, 'Alumni Batch 2025', 'Graduating Class of 2025 Alumni Cohort', 'A25', 0, 106, 5001, 'school_admin', '2026-04-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `graduation_year` = VALUES(`graduation_year`),
  `class_name` = VALUES(`class_name`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `ex_student_division` (
  `ex_student_division_id`, `ex_student_class_id`, `school_id`, `division_name`, `division_abb`, `is_deleted`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (2, 2, 1, 'Batch 2025 - Division A', '25A', 0, 106, 5001, 'school_admin', '2026-04-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `division_name` = VALUES(`division_name`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

UPDATE `prime_ex_students`
SET `graduation_year` = 2024,
    `current_occupation` = 'B.Tech Computer Science Undergraduate',
    `higher_education` = 'IIT Bombay',
    `linkedin_or_bio` = 'School math Olympiad captain (Batch 2024); mentors Grade 5 STEM club.'
WHERE `ex_student_id` = 8001;

INSERT INTO `prime_ex_students` (
  `ex_student_id`, `school_id`, `ex_student_class_id`, `ex_student_division_id`, `graduation_year`, `user_prime_id`,
  `user_sub_account_type`, `contacts_set`, `is_deleted`, `ex_student_activate_app`,
  `ex_student_first_name`, `ex_student_middle_name`, `ex_student_last_name`, `ex_student_abb`,
  `ex_student_phone_number`, `ex_student_email_address`, `is_featured_alumnia`,
  `current_occupation`, `higher_education`, `linkedin_or_bio`, `date_of_birth`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (8002, 1, 2, 2, 2025, 131, 'ex_student', 1, 0, 1, 'Arjun', '', 'Deshpande', 'ARD', '+910000000031', 'alumni.arjun@aya.example.test', 1, 'Industrial Design Undergraduate', 'NID Ahmedabad', 'Annual arts & robotics exhibition winner (Batch 2025).', '2007-03-14', 106, 5001, 'school_admin', '2026-05-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `graduation_year` = VALUES(`graduation_year`),
  `current_occupation` = VALUES(`current_occupation`),
  `higher_education` = VALUES(`higher_education`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `ex_student_application` (
  `ex_student_application_id`, `school_id`, `user_id`, `graduation_year`, `ex_student_class_id`, `ex_student_division_id`,
  `is_approved`, `is_deleted`, `is_rejected`, `has_text`, `has_image`, `text`, `image_link`,
  `current_occupation`, `date_created`, `date_modified`
) VALUES
  (1, 1, 132, 2025, 2, 2, 0, 0, 0, 1, 0, 'Graduated in March 2025 (Roll #14, Division A). Requesting verified Alumni Directory access.', NULL, 'B.Com Honours Student, St. Xaviers College', '2026-12-16 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `graduation_year` = VALUES(`graduation_year`),
  `text` = VALUES(`text`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

COMMIT;
SET SQL_MODE=@OLD_SQL_MODE;
