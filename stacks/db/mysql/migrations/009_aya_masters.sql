-- Migration: 009_aya_masters.sql
-- Target: MySQL 8.4 LTS (utf8mb4 / utf8mb4_0900_ai_ci, strict SQL modes)
-- Adds configurable ERP Masters: shared master_values (global defaults + per-school overrides),
-- dedicated academic_years, dedicated fee_heads, and nullable additive FKs on school_class & fees.
-- 100% idempotent (safe under double replay).

SET NAMES utf8mb4;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- ---------------------------------------------------------------------------
-- 1. Shared lookup master table (school_id NULL = global system default)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `master_values` (
  `master_value_id` BIGINT NOT NULL AUTO_INCREMENT,
  `school_id` INT NULL DEFAULT NULL,
  `school_id_norm` INT GENERATED ALWAYS AS (IFNULL(`school_id`, 0)) STORED,
  `category` VARCHAR(64) NOT NULL,
  `code` VARCHAR(64) NOT NULL,
  `label` VARCHAR(160) NOT NULL,
  `metadata_json` JSON NULL DEFAULT NULL,
  `sort_order` INT NOT NULL DEFAULT 0,
  `is_system` TINYINT(1) NOT NULL DEFAULT 0,
  `is_active` TINYINT(1) NOT NULL DEFAULT 1,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`master_value_id`),
  UNIQUE KEY `uq_master_values_scope_cat_code` (`school_id_norm`, `category`, `code`),
  KEY `idx_master_values_cat_school` (`category`, `school_id_norm`, `is_active`, `sort_order`),
  KEY `idx_master_values_school` (`school_id`),
  CONSTRAINT `fk_master_values_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 2. Dedicated Academic Years master
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `academic_years` (
  `academic_year_id` INT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `code` VARCHAR(32) NOT NULL,
  `label` VARCHAR(100) NOT NULL,
  `start_date` DATE NOT NULL,
  `end_date` DATE NOT NULL,
  `status` ENUM('planned','active','closed') NOT NULL DEFAULT 'planned',
  `is_current` TINYINT(1) NOT NULL DEFAULT 0,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`academic_year_id`),
  UNIQUE KEY `uq_academic_years_school_code` (`school_id`, `code`),
  KEY `idx_academic_years_school_current` (`school_id`, `is_current`),
  CONSTRAINT `fk_academic_years_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 3. Dedicated Fee Heads master
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `fee_heads` (
  `fee_head_id` INT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `code` VARCHAR(64) NOT NULL,
  `name` VARCHAR(160) NOT NULL,
  `default_amount` DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  `tax_rate` DECIMAL(5,2) NOT NULL DEFAULT 0.00,
  `tax_title` VARCHAR(64) NULL DEFAULT NULL,
  `frequency` ENUM('one_time','monthly','quarterly','term','annual') NOT NULL DEFAULT 'term',
  `is_optional` TINYINT(1) NOT NULL DEFAULT 0,
  `is_active` TINYINT(1) NOT NULL DEFAULT 1,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`fee_head_id`),
  UNIQUE KEY `uq_fee_heads_school_code` (`school_id`, `code`),
  KEY `idx_fee_heads_school_active` (`school_id`, `is_active`),
  CONSTRAINT `fk_fee_heads_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 4. Additive nullable columns on school_class & fees (idempotent)
-- ---------------------------------------------------------------------------
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'school_class' AND column_name = 'academic_year_id'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `school_class` ADD COLUMN `academic_year_id` INT NULL DEFAULT NULL, ADD KEY `idx_school_class_academic_year` (`academic_year_id`), ADD CONSTRAINT `fk_school_class_academic_year` FOREIGN KEY (`academic_year_id`) REFERENCES `academic_years` (`academic_year_id`) ON DELETE NO ACTION ON UPDATE NO ACTION',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'fees' AND column_name = 'fee_head_id'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `fees` ADD COLUMN `fee_head_id` INT NULL DEFAULT NULL, ADD KEY `idx_fees_fee_head` (`fee_head_id`), ADD CONSTRAINT `fk_fees_fee_head` FOREIGN KEY (`fee_head_id`) REFERENCES `fee_heads` (`fee_head_id`) ON DELETE NO ACTION ON UPDATE NO ACTION',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------------------------------------------------------------------------
-- 5. Global default lookup values (school_id = NULL, is_system = 1)
-- ---------------------------------------------------------------------------
INSERT IGNORE INTO `master_values` (`school_id`, `category`, `code`, `label`, `sort_order`, `is_system`, `is_active`) VALUES
  -- leave_type
  (NULL, 'leave_type', 'sick', 'Sick Leave', 10, 1, 1),
  (NULL, 'leave_type', 'casual', 'Casual Leave', 20, 1, 1),
  (NULL, 'leave_type', 'earned', 'Earned Leave', 30, 1, 1),
  (NULL, 'leave_type', 'family', 'Family Emergency', 40, 1, 1),
  (NULL, 'leave_type', 'official', 'Official Duty', 50, 1, 1),
  -- enquiry_source
  (NULL, 'enquiry_source', 'walk_in', 'Walk-in', 10, 1, 1),
  (NULL, 'enquiry_source', 'website', 'Website', 20, 1, 1),
  (NULL, 'enquiry_source', 'referral', 'Parent Referral', 30, 1, 1),
  (NULL, 'enquiry_source', 'phone', 'Phone Call', 40, 1, 1),
  (NULL, 'enquiry_source', 'social', 'Social Media', 50, 1, 1),
  -- enquiry_stage
  (NULL, 'enquiry_stage', 'new', 'New', 10, 1, 1),
  (NULL, 'enquiry_stage', 'contacted', 'Contacted', 20, 1, 1),
  (NULL, 'enquiry_stage', 'tour_scheduled', 'Tour Scheduled', 30, 1, 1),
  (NULL, 'enquiry_stage', 'applied', 'Application Submitted', 40, 1, 1),
  (NULL, 'enquiry_stage', 'admitted', 'Admitted', 50, 1, 1),
  (NULL, 'enquiry_stage', 'closed', 'Closed', 60, 1, 1),
  -- cashflow_category
  (NULL, 'cashflow_category', 'tuition_income', 'Tuition & Fees', 10, 1, 1),
  (NULL, 'cashflow_category', 'transport_income', 'Transport Fees', 20, 1, 1),
  (NULL, 'cashflow_category', 'salary_expense', 'Staff Salaries', 30, 1, 1),
  (NULL, 'cashflow_category', 'utilities', 'Utilities & Internet', 40, 1, 1),
  (NULL, 'cashflow_category', 'maintenance', 'Maintenance & Supplies', 50, 1, 1),
  (NULL, 'cashflow_category', 'misc', 'Miscellaneous', 60, 1, 1),
  -- dms_category
  (NULL, 'dms_category', 'identity', 'Identity & Admission', 10, 1, 1),
  (NULL, 'dms_category', 'academic', 'Academic Records', 20, 1, 1),
  (NULL, 'dms_category', 'certificate', 'Certificates & TCs', 30, 1, 1),
  (NULL, 'dms_category', 'finance', 'Fees & Accounts', 40, 1, 1),
  (NULL, 'dms_category', 'hr', 'Staff & HR', 50, 1, 1),
  (NULL, 'dms_category', 'compliance', 'Compliance & Fleet', 60, 1, 1),
  -- payment_mode
  (NULL, 'payment_mode', 'upi', 'UPI / QR', 10, 1, 1),
  (NULL, 'payment_mode', 'bank_transfer', 'Bank Transfer (NEFT/RTGS)', 20, 1, 1),
  (NULL, 'payment_mode', 'cash', 'Cash', 30, 1, 1),
  (NULL, 'payment_mode', 'cheque', 'Cheque / DD', 40, 1, 1),
  (NULL, 'payment_mode', 'card', 'Card', 50, 1, 1),
  -- exam_type
  (NULL, 'exam_type', 'unit_test', 'Unit Test', 10, 1, 1),
  (NULL, 'exam_type', 'mid_term', 'Mid-Term', 20, 1, 1),
  (NULL, 'exam_type', 'final', 'Final Exam', 30, 1, 1),
  (NULL, 'exam_type', 'practical', 'Practical / Lab', 40, 1, 1),
  (NULL, 'exam_type', 'assignment', 'Assignment', 50, 1, 1),
  -- holiday_type
  (NULL, 'holiday_type', 'national', 'National Holiday', 10, 1, 1),
  (NULL, 'holiday_type', 'festival', 'Festival', 20, 1, 1),
  (NULL, 'holiday_type', 'vacation', 'Term Break / Vacation', 30, 1, 1),
  (NULL, 'holiday_type', 'emergency', 'Weather / Emergency', 40, 1, 1),
  -- staff_designation
  (NULL, 'staff_designation', 'principal', 'Principal', 10, 1, 1),
  (NULL, 'staff_designation', 'hod', 'Head of Department', 20, 1, 1),
  (NULL, 'staff_designation', 'teacher', 'Teacher', 30, 1, 1),
  (NULL, 'staff_designation', 'accountant', 'Accountant', 40, 1, 1),
  (NULL, 'staff_designation', 'registrar', 'Registrar / Clerk', 50, 1, 1),
  (NULL, 'staff_designation', 'librarian', 'Librarian', 60, 1, 1),
  (NULL, 'staff_designation', 'driver', 'Bus Driver', 70, 1, 1),
  -- guardian_relation
  (NULL, 'guardian_relation', 'mother', 'Mother', 10, 1, 1),
  (NULL, 'guardian_relation', 'father', 'Father', 20, 1, 1),
  (NULL, 'guardian_relation', 'grandparent', 'Grandparent', 30, 1, 1),
  (NULL, 'guardian_relation', 'legal_guardian', 'Legal Guardian', 40, 1, 1),
  -- blood_group
  (NULL, 'blood_group', 'a_pos', 'A+', 10, 1, 1),
  (NULL, 'blood_group', 'a_neg', 'A-', 20, 1, 1),
  (NULL, 'blood_group', 'b_pos', 'B+', 30, 1, 1),
  (NULL, 'blood_group', 'b_neg', 'B-', 40, 1, 1),
  (NULL, 'blood_group', 'ab_pos', 'AB+', 50, 1, 1),
  (NULL, 'blood_group', 'ab_neg', 'AB-', 60, 1, 1),
  (NULL, 'blood_group', 'o_pos', 'O+', 70, 1, 1),
  (NULL, 'blood_group', 'o_neg', 'O-', 80, 1, 1);

SET SQL_MODE=@OLD_SQL_MODE;

INSERT IGNORE INTO `schema_migrations` (`version`) VALUES ('009_aya_masters');
