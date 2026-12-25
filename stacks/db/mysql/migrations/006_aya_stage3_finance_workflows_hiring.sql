-- Migration: 006_aya_stage3_finance_workflows_hiring.sql
-- Target: MySQL 8.4 LTS (InnoDB, utf8mb4 / utf8mb4_0900_ai_ci, strict SQL modes)
-- Idempotent Stage 3 schema expansion for:
--   S3.1 6-Tab Fees CRUD, School UPI/GST Settings, Direct UPI Intent, 12-Digit UTR Reconciliation, DMS PDF Receipts & Payment Webhooks
--   S3.2 Monthly CashFlow Vendor/DMS Extensions & 4-Tab Staff Payroll (aya_salary_packages, salary_month, salary payslips)
--   S3.3 SaaS Subscriptions, UPI/UTR Bill Checkout & Main Super-Admin Client Notes
--   S3.4 Back-Office & Academic Staff Workflow Hub (assign_task/steps & plan/steps reconciliations)
--   S3.5 6-Tab Teacher Vacancies / Hire Tutor & 5-Tab Candidate Application Resume Portal (job_profile, vacancy_replies)
--   S3.6 Alumni Management (ex_student_class graduation_year, ex_student_application, prime_ex_students)

SET NAMES utf8mb4;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- ---------------------------------------------------------------------------
-- 1. S3.1 School UPI/GST Settings, 6-Tab Fees Extensions, UTR & Payment Webhooks
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `aya_school_finance_settings` (
  `school_id` INT NOT NULL,
  `receiver_upi_id` VARCHAR(160) NOT NULL DEFAULT 'schoolfees@upi',
  `merchant_name` VARCHAR(160) NOT NULL DEFAULT 'Aya Campus Fees',
  `gstin` VARCHAR(32) NULL DEFAULT NULL,
  `default_tax_rate` DECIMAL(5,2) NOT NULL DEFAULT 0.00,
  `default_tax_title` VARCHAR(100) NOT NULL DEFAULT 'Education Exempt',
  `late_fee_grace_days` INT NOT NULL DEFAULT 0,
  `late_fee_flat_amount` DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  `late_fee_rules_json` JSON NULL,
  `updated_by_prime_id` INT NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`school_id`),
  KEY `idx_aya_sfs_updater` (`updated_by_prime_id`),
  CONSTRAINT `fk_aya_sfs_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_sfs_updater` FOREIGN KEY (`updated_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

ALTER TABLE `prime_school_fees`
  MODIFY COLUMN `courses_offered_id` INT NULL DEFAULT NULL,
  MODIFY COLUMN `course_year_id` INT NULL DEFAULT NULL;

ALTER TABLE `prime_school_fee_plans`
  MODIFY COLUMN `prime_school_fee_id` INT NULL DEFAULT NULL;

SET @sql_psfp_cy := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'prime_school_fee_plans' AND COLUMN_NAME = 'course_year_id'),
    'DO 0',
    'ALTER TABLE `prime_school_fee_plans` ADD COLUMN `course_year_id` INT NULL DEFAULT NULL AFTER `prime_school_fee_id`, ADD COLUMN `school_class_id` INT NULL DEFAULT NULL AFTER `course_year_id`, ADD COLUMN `late_fee_amount` DECIMAL(15,2) NOT NULL DEFAULT 0.00 AFTER `total_post_tax`'
  )
);
PREPARE stmt_psfp_cy FROM @sql_psfp_cy;
EXECUTE stmt_psfp_cy;
DEALLOCATE PREPARE stmt_psfp_cy;

SET @sql_fees_stage3 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'fees' AND COLUMN_NAME = 'fee_plan_id'),
    'DO 0',
    'ALTER TABLE `fees` ADD COLUMN `fee_plan_id` INT NULL DEFAULT NULL AFTER `school_id`, ADD COLUMN `course_year_id` INT NULL DEFAULT NULL AFTER `fee_plan_id`, ADD COLUMN `school_class_id` INT NULL DEFAULT NULL AFTER `course_year_id`, ADD COLUMN `school_div_id` INT NULL DEFAULT NULL AFTER `school_class_id`, ADD COLUMN `line_items_json` JSON NULL AFTER `description`'
  )
);
PREPARE stmt_fees_stage3 FROM @sql_fees_stage3;
EXECUTE stmt_fees_stage3;
DEALLOCATE PREPARE stmt_fees_stage3;

ALTER TABLE `fee_students`
  MODIFY COLUMN `collected_by_user_prime_id` INT NULL DEFAULT NULL;

SET @sql_fs_stage3 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'fee_students' AND COLUMN_NAME = 'payment_status'),
    'DO 0',
    'ALTER TABLE `fee_students` ADD COLUMN `payment_status` ENUM(''pending'',''pending_verification'',''paid'',''rejected'') NOT NULL DEFAULT ''pending'' AFTER `is_paid`, ADD COLUMN `utr_number` VARCHAR(32) NULL DEFAULT NULL AFTER `collected_method_details`, ADD COLUMN `upi_txn_ref` VARCHAR(80) NULL DEFAULT NULL AFTER `utr_number`, ADD COLUMN `utr_submitted_at` DATETIME(6) NULL DEFAULT NULL AFTER `upi_txn_ref`, ADD COLUMN `submitted_by_prime_id` INT NULL DEFAULT NULL AFTER `utr_submitted_at`, ADD COLUMN `reconciled_by_prime_id` INT NULL DEFAULT NULL AFTER `submitted_by_prime_id`, ADD COLUMN `reconciled_at` DATETIME(6) NULL DEFAULT NULL AFTER `reconciled_by_prime_id`, ADD COLUMN `reconciliation_note` VARCHAR(500) NULL DEFAULT NULL AFTER `reconciled_at`, ADD COLUMN `receipt_document_id` BIGINT NULL DEFAULT NULL AFTER `reconciliation_note`'
  )
);
PREPARE stmt_fs_stage3 FROM @sql_fs_stage3;
EXECUTE stmt_fs_stage3;
DEALLOCATE PREPARE stmt_fs_stage3;

SET @sql_fs_utr_uq := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'fee_students' AND INDEX_NAME = 'uq_fee_students_utr_number'),
    'DO 0',
    'ALTER TABLE `fee_students` ADD UNIQUE KEY `uq_fee_students_utr_number` (`utr_number`), ADD KEY `idx_fee_students_status` (`school_id`, `payment_status`, `student_id`), ADD KEY `idx_fee_students_receipt_doc` (`receipt_document_id`)'
  )
);
PREPARE stmt_fs_utr_uq FROM @sql_fs_utr_uq;
EXECUTE stmt_fs_utr_uq;
DEALLOCATE PREPARE stmt_fs_utr_uq;

SET @sql_fs_fk_doc := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'fee_students' AND CONSTRAINT_NAME = 'fk_fee_students_receipt_doc'),
    'DO 0',
    'ALTER TABLE `fee_students` ADD CONSTRAINT `fk_fee_students_receipt_doc` FOREIGN KEY (`receipt_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_fs_fk_doc FROM @sql_fs_fk_doc;
EXECUTE stmt_fs_fk_doc;
DEALLOCATE PREPARE stmt_fs_fk_doc;

UPDATE `fee_students`
SET `payment_status` = 'paid'
WHERE `is_paid` = 1 AND `payment_status` = 'pending';

CREATE TABLE IF NOT EXISTS `aya_payment_webhook_events` (
  `webhook_event_pk` BIGINT NOT NULL AUTO_INCREMENT,
  `event_id` VARCHAR(128) NOT NULL,
  `target_type` ENUM('fee_student','subscription_bill') NOT NULL,
  `target_id` INT NOT NULL,
  `amount` DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  `utr_or_ref` VARCHAR(128) NULL DEFAULT NULL,
  `receipt_document_id` BIGINT NULL DEFAULT NULL,
  `payload_json` JSON NOT NULL,
  `processed_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`webhook_event_pk`),
  UNIQUE KEY `uq_aya_pwe_event_id` (`event_id`),
  KEY `idx_aya_pwe_target` (`target_type`, `target_id`),
  KEY `idx_aya_pwe_receipt` (`receipt_document_id`),
  CONSTRAINT `fk_aya_pwe_receipt_doc` FOREIGN KEY (`receipt_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 2. S3.2 Monthly CashFlow CRUD & 4-Tab Staff Payroll (`aya_salary_packages`, `salary_month`, `salary`)
-- ---------------------------------------------------------------------------
SET @sql_cf_stage3 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'cash_flow' AND COLUMN_NAME = 'vendor_name'),
    'DO 0',
    'ALTER TABLE `cash_flow` ADD COLUMN `vendor_name` VARCHAR(160) NULL DEFAULT NULL AFTER `type`, ADD COLUMN `document_id` BIGINT NULL DEFAULT NULL AFTER `amount`, ADD COLUMN `notes` VARCHAR(500) NULL DEFAULT NULL AFTER `document_id`, ADD KEY `idx_cash_flow_doc` (`document_id`), ADD CONSTRAINT `fk_cash_flow_dms_doc` FOREIGN KEY (`document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_cf_stage3 FROM @sql_cf_stage3;
EXECUTE stmt_cf_stage3;
DEALLOCATE PREPARE stmt_cf_stage3;

CREATE TABLE IF NOT EXISTS `aya_salary_packages` (
  `package_id` INT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `employee_id` INT NULL DEFAULT NULL,
  `title` VARCHAR(160) NOT NULL,
  `role_band` VARCHAR(64) NOT NULL DEFAULT 'teacher',
  `base_salary` DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  `earnings_json` JSON NOT NULL,
  `deductions_json` JSON NOT NULL,
  `gross_earnings` DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  `total_deductions` DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  `net_salary` DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  `is_active` TINYINT(1) NOT NULL DEFAULT 1,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_by_prime_id` INT NOT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`package_id`),
  KEY `idx_aya_sp_school` (`school_id`, `is_deleted`),
  KEY `idx_aya_sp_employee` (`employee_id`),
  KEY `idx_aya_sp_creator` (`created_by_prime_id`),
  CONSTRAINT `fk_aya_sp_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_sp_employee` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_sp_creator` FOREIGN KEY (`created_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

SET @sql_emp_pkg := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'employees' AND COLUMN_NAME = 'salary_package_id'),
    'DO 0',
    'ALTER TABLE `employees` ADD COLUMN `salary_package_id` INT NULL DEFAULT NULL AFTER `has_performance_reviews`, ADD KEY `idx_employees_salary_pkg` (`salary_package_id`), ADD CONSTRAINT `fk_employees_salary_pkg` FOREIGN KEY (`salary_package_id`) REFERENCES `aya_salary_packages` (`package_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_emp_pkg FROM @sql_emp_pkg;
EXECUTE stmt_emp_pkg;
DEALLOCATE PREPARE stmt_emp_pkg;

SET @sql_sm_stage3 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'salary_month' AND COLUMN_NAME = 'month_code'),
    'DO 0',
    'ALTER TABLE `salary_month` ADD COLUMN `month_code` CHAR(7) NULL DEFAULT NULL AFTER `school_id`, ADD COLUMN `created_by_prime_id` INT NULL DEFAULT NULL AFTER `created_by_user_account_type`, ADD KEY `idx_salary_month_code` (`school_id`, `month_code`)'
  )
);
PREPARE stmt_sm_stage3 FROM @sql_sm_stage3;
EXECUTE stmt_sm_stage3;
DEALLOCATE PREPARE stmt_sm_stage3;

UPDATE `salary_month`
SET `month_code` = DATE_FORMAT(`for_the_month_of`, '%Y-%m')
WHERE `month_code` IS NULL AND `for_the_month_of` IS NOT NULL;

SET @sql_sal_stage3 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'salary' AND COLUMN_NAME = 'package_id'),
    'DO 0',
    'ALTER TABLE `salary` ADD COLUMN `package_id` INT NULL DEFAULT NULL AFTER `employee_id`, ADD COLUMN `base_salary` DECIMAL(15,2) NOT NULL DEFAULT 0.00 AFTER `package_id`, ADD COLUMN `earnings_breakdown_json` JSON NULL AFTER `earnings`, ADD COLUMN `deductions_breakdown_json` JSON NULL AFTER `deducations`, ADD COLUMN `payment_status` ENUM(''pending'',''paid'') NOT NULL DEFAULT ''pending'' AFTER `salary_released`, ADD COLUMN `payment_mode` VARCHAR(45) NULL DEFAULT NULL AFTER `payment_status`, ADD COLUMN `utr_or_ref` VARCHAR(128) NULL DEFAULT NULL AFTER `payment_mode`, ADD COLUMN `paid_by_prime_id` INT NULL DEFAULT NULL AFTER `utr_or_ref`, ADD COLUMN `paid_at` DATETIME(6) NULL DEFAULT NULL AFTER `paid_by_prime_id`, ADD COLUMN `receipt_document_id` BIGINT NULL DEFAULT NULL AFTER `paid_at`'
  )
);
PREPARE stmt_sal_stage3 FROM @sql_sal_stage3;
EXECUTE stmt_sal_stage3;
DEALLOCATE PREPARE stmt_sal_stage3;

SET @sql_sal_uq := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'salary' AND INDEX_NAME = 'uq_salary_month_employee'),
    'DO 0',
    'ALTER TABLE `salary` ADD UNIQUE KEY `uq_salary_month_employee` (`salary_month_id`, `employee_id`), ADD KEY `idx_salary_receipt_doc` (`receipt_document_id`), ADD CONSTRAINT `fk_salary_receipt_doc` FOREIGN KEY (`receipt_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_sal_uq FROM @sql_sal_uq;
EXECUTE stmt_sal_uq;
DEALLOCATE PREPARE stmt_sal_uq;

UPDATE `salary`
SET `payment_status` = 'paid',
    `base_salary` = CASE WHEN `base_salary` = 0 THEN `earnings` ELSE `base_salary` END
WHERE `salary_released` = 1 AND `payment_status` = 'pending';

-- ---------------------------------------------------------------------------
-- 3. S3.3 SaaS Subscriptions, UPI/UTR Bill Checkout & Main Client Notes
-- ---------------------------------------------------------------------------
ALTER TABLE `subscription_plans`
  MODIFY COLUMN `plan_abb` VARCHAR(16) NULL DEFAULT NULL,
  MODIFY COLUMN `created_by_main_id` INT NULL DEFAULT NULL;

SET @sql_sb_stage3 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'subscription_bills' AND COLUMN_NAME = 'payment_status'),
    'DO 0',
    'ALTER TABLE `subscription_bills` ADD COLUMN `payment_status` ENUM(''pending'',''pending_verification'',''paid'') NOT NULL DEFAULT ''pending'' AFTER `is_paid`, ADD COLUMN `utr_number` VARCHAR(32) NULL DEFAULT NULL AFTER `payment_status`, ADD COLUMN `upi_txn_ref` VARCHAR(80) NULL DEFAULT NULL AFTER `utr_number`, ADD COLUMN `receipt_document_id` BIGINT NULL DEFAULT NULL AFTER `upi_txn_ref`, ADD UNIQUE KEY `uq_subscription_bills_utr` (`utr_number`), ADD KEY `idx_sb_receipt_doc` (`receipt_document_id`), ADD CONSTRAINT `fk_sb_receipt_doc` FOREIGN KEY (`receipt_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_sb_stage3 FROM @sql_sb_stage3;
EXECUTE stmt_sb_stage3;
DEALLOCATE PREPARE stmt_sb_stage3;

UPDATE `subscription_bills`
SET `payment_status` = 'paid'
WHERE `is_paid` = 1 AND `payment_status` = 'pending';

SET @sql_cn_stage3 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'client_notes' AND COLUMN_NAME = 'school_id'),
    'DO 0',
    'ALTER TABLE `client_notes` ADD COLUMN `school_id` INT NULL DEFAULT NULL AFTER `guest_school_id`, ADD COLUMN `follow_up_status` ENUM(''open'',''in_progress'',''completed'',''dismissed'') NOT NULL DEFAULT ''open'' AFTER `reminder_sent`, ADD KEY `idx_client_notes_school` (`school_id`), ADD CONSTRAINT `fk_client_notes_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_cn_stage3 FROM @sql_cn_stage3;
EXECUTE stmt_cn_stage3;
DEALLOCATE PREPARE stmt_cn_stage3;

-- ---------------------------------------------------------------------------
-- 4. S3.4 Staff Workflow Hub (`assign_task`, `assign_steps`, `plan`, `plan_steps`)
-- ---------------------------------------------------------------------------
ALTER TABLE `assign_steps`
  MODIFY COLUMN `completed_by_assign_task_people_id` INT NULL DEFAULT NULL;

ALTER TABLE `plan_steps`
  MODIFY COLUMN `completed_by_plan_people_id` INT NULL DEFAULT NULL;

SET @sql_at_stage3 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'assign_task' AND COLUMN_NAME = 'priority'),
    'DO 0',
    'ALTER TABLE `assign_task` ADD COLUMN `priority` ENUM(''low'',''medium'',''high'',''urgent'') NOT NULL DEFAULT ''medium'' AFTER `description`, ADD COLUMN `created_by_prime_id` INT NULL DEFAULT NULL AFTER `created_by_assign_task_people_id`'
  )
);
PREPARE stmt_at_stage3 FROM @sql_at_stage3;
EXECUTE stmt_at_stage3;
DEALLOCATE PREPARE stmt_at_stage3;

SET @sql_pl_stage3 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'plan' AND COLUMN_NAME = 'priority'),
    'DO 0',
    'ALTER TABLE `plan` ADD COLUMN `priority` ENUM(''low'',''medium'',''high'',''urgent'') NOT NULL DEFAULT ''medium'' AFTER `description`, ADD COLUMN `created_by_prime_id` INT NULL DEFAULT NULL AFTER `created_by_plan_people_id`'
  )
);
PREPARE stmt_pl_stage3 FROM @sql_pl_stage3;
EXECUTE stmt_pl_stage3;
DEALLOCATE PREPARE stmt_pl_stage3;

-- ---------------------------------------------------------------------------
-- 5. S3.5 6-Tab Teacher Vacancies / Hire Tutor & 5-Tab Candidate Resume Portal
-- ---------------------------------------------------------------------------
ALTER TABLE `vacancy`
  MODIFY COLUMN `stream_id` INT NULL DEFAULT NULL,
  MODIFY COLUMN `course_id` INT NULL DEFAULT NULL,
  MODIFY COLUMN `course_year_id` INT NULL DEFAULT NULL,
  MODIFY COLUMN `subject_id` INT NULL DEFAULT NULL;

ALTER TABLE `vacancy_prime_school`
  MODIFY COLUMN `closed_by_user_prime_id` INT NULL DEFAULT NULL;

ALTER TABLE `vacancy_guest_school`
  MODIFY COLUMN `closed_by_user_prime_id` INT NULL DEFAULT NULL;

SET @sql_vac_stage3 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'vacancy' AND COLUMN_NAME = 'school_id'),
    'DO 0',
    'ALTER TABLE `vacancy` ADD COLUMN `school_id` INT NULL DEFAULT NULL AFTER `vacancy_id`, ADD COLUMN `role_type` ENUM(''teacher'',''tutor'',''staff'') NOT NULL DEFAULT ''teacher'' AFTER `type`, ADD COLUMN `employment_type` VARCHAR(64) NOT NULL DEFAULT ''full_time'' AFTER `role_type`, ADD COLUMN `experience_years` INT NOT NULL DEFAULT 0 AFTER `exp_years_max`, ADD COLUMN `salary_range` VARCHAR(120) NULL DEFAULT NULL AFTER `salary_per_lecture_maximum`, ADD COLUMN `created_by_prime_id` INT NULL DEFAULT NULL AFTER `number_of_applicants`, ADD KEY `idx_vacancy_school` (`school_id`, `is_deleted`, `is_closed`), ADD CONSTRAINT `fk_vacancy_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_vac_stage3 FROM @sql_vac_stage3;
EXECUTE stmt_vac_stage3;
DEALLOCATE PREPARE stmt_vac_stage3;

SET @sql_vr_stage3 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'vacancy_replies' AND COLUMN_NAME = 'cover_note'),
    'DO 0',
    'ALTER TABLE `vacancy_replies` ADD COLUMN `cover_note` TEXT NULL AFTER `candidate_user_id`, ADD COLUMN `resume_document_id` BIGINT NULL DEFAULT NULL AFTER `cover_note`, ADD COLUMN `application_status` ENUM(''applied'',''shortlisted'',''interview'',''offered'',''rejected'') NOT NULL DEFAULT ''applied'' AFTER `resume_document_id`, ADD COLUMN `interview_notes` VARCHAR(500) NULL DEFAULT NULL AFTER `application_status`, ADD UNIQUE KEY `uq_vacancy_reply_candidate` (`vacancy_id`, `candidate_user_id`), ADD KEY `idx_vr_resume_doc` (`resume_document_id`), ADD CONSTRAINT `fk_vr_resume_doc` FOREIGN KEY (`resume_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_vr_stage3 FROM @sql_vr_stage3;
EXECUTE stmt_vr_stage3;
DEALLOCATE PREPARE stmt_vr_stage3;

ALTER TABLE `guest_teacher_reviews`
  MODIFY COLUMN `vacancy_shortlisted_id` INT NULL DEFAULT NULL,
  MODIFY COLUMN `guest_teacher_subject_id` INT NULL DEFAULT NULL,
  MODIFY COLUMN `vacancy_id` INT NULL DEFAULT NULL,
  MODIFY COLUMN `subject_id` INT NULL DEFAULT NULL;

SET @sql_gtr_stage3 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'guest_teacher_reviews' AND COLUMN_NAME = 'school_id'),
    'DO 0',
    'ALTER TABLE `guest_teacher_reviews` ADD COLUMN `school_id` INT NULL DEFAULT NULL AFTER `guest_teacher_review_id`, ADD KEY `idx_gtr_school` (`school_id`), ADD CONSTRAINT `fk_gtr_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_gtr_stage3 FROM @sql_gtr_stage3;
EXECUTE stmt_gtr_stage3;
DEALLOCATE PREPARE stmt_gtr_stage3;

SET @sql_jp_stage3 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'job_profile' AND COLUMN_NAME = 'resume_document_id'),
    'DO 0',
    'ALTER TABLE `job_profile` ADD COLUMN `resume_document_id` BIGINT NULL DEFAULT NULL AFTER `resume_link`, ADD COLUMN `preferred_role_type` VARCHAR(45) NOT NULL DEFAULT ''teacher'' AFTER `last_job`, ADD COLUMN `expected_salary_range` VARCHAR(120) NULL DEFAULT NULL AFTER `preferred_role_type`, ADD UNIQUE KEY `uq_job_profile_user` (`user_id`), ADD KEY `idx_jp_resume_doc` (`resume_document_id`), ADD CONSTRAINT `fk_jp_resume_doc` FOREIGN KEY (`resume_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_jp_stage3 FROM @sql_jp_stage3;
EXECUTE stmt_jp_stage3;
DEALLOCATE PREPARE stmt_jp_stage3;

-- ---------------------------------------------------------------------------
-- 6. S3.6 Alumni Management (`ex_student_class`, `ex_student_application`, `prime_ex_students`)
-- ---------------------------------------------------------------------------
SET @sql_esc_stage3 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'ex_student_class' AND COLUMN_NAME = 'graduation_year'),
    'DO 0',
    'ALTER TABLE `ex_student_class` ADD COLUMN `graduation_year` INT NULL DEFAULT NULL AFTER `school_id`, ADD COLUMN `description` VARCHAR(500) NULL DEFAULT NULL AFTER `class_name`'
  )
);
PREPARE stmt_esc_stage3 FROM @sql_esc_stage3;
EXECUTE stmt_esc_stage3;
DEALLOCATE PREPARE stmt_esc_stage3;

SET @sql_esa_stage3 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'ex_student_application' AND COLUMN_NAME = 'graduation_year'),
    'DO 0',
    'ALTER TABLE `ex_student_application` ADD COLUMN `graduation_year` INT NULL DEFAULT NULL AFTER `user_id`, ADD COLUMN `ex_student_class_id` INT NULL DEFAULT NULL AFTER `graduation_year`, ADD COLUMN `ex_student_division_id` INT NULL DEFAULT NULL AFTER `ex_student_class_id`, ADD COLUMN `proof_document_id` BIGINT NULL DEFAULT NULL AFTER `image_link`, ADD COLUMN `current_occupation` VARCHAR(255) NULL DEFAULT NULL AFTER `proof_document_id`, ADD COLUMN `decided_by_prime_id` INT NULL DEFAULT NULL AFTER `reason_rejected`, ADD COLUMN `decided_at` DATETIME(6) NULL DEFAULT NULL AFTER `decided_by_prime_id`, ADD KEY `idx_esa_class` (`ex_student_class_id`), ADD KEY `idx_esa_proof_doc` (`proof_document_id`), ADD CONSTRAINT `fk_esa_class` FOREIGN KEY (`ex_student_class_id`) REFERENCES `ex_student_class` (`ex_student_class_id`) ON DELETE SET NULL ON UPDATE NO ACTION, ADD CONSTRAINT `fk_esa_proof_doc` FOREIGN KEY (`proof_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_esa_stage3 FROM @sql_esa_stage3;
EXECUTE stmt_esa_stage3;
DEALLOCATE PREPARE stmt_esa_stage3;

ALTER TABLE `prime_ex_students`
  MODIFY COLUMN `ex_student_class_id` INT NULL DEFAULT NULL,
  MODIFY COLUMN `ex_student_division_id` INT NULL DEFAULT NULL;

SET @sql_pes_stage3 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'prime_ex_students' AND COLUMN_NAME = 'graduation_year'),
    'DO 0',
    'ALTER TABLE `prime_ex_students` ADD COLUMN `graduation_year` INT NULL DEFAULT NULL AFTER `ex_student_division_id`, ADD COLUMN `current_occupation` VARCHAR(255) NULL DEFAULT NULL AFTER `is_featured_alumnia`, ADD COLUMN `higher_education` VARCHAR(255) NULL DEFAULT NULL AFTER `current_occupation`, ADD COLUMN `linkedin_or_bio` VARCHAR(500) NULL DEFAULT NULL AFTER `higher_education`'
  )
);
PREPARE stmt_pes_stage3 FROM @sql_pes_stage3;
EXECUTE stmt_pes_stage3;
DEALLOCATE PREPARE stmt_pes_stage3;

-- Record migration
INSERT IGNORE INTO `schema_migrations` (`version`) VALUES ('006_aya_stage3_finance_workflows_hiring');

SET SQL_MODE=@OLD_SQL_MODE;
