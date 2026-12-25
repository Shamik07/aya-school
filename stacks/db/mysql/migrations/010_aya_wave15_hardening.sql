-- Migration: 010_aya_wave15_hardening.sql
-- Target: MySQL 8.4 LTS (utf8mb4 / utf8mb4_0900_ai_ci, strict SQL modes)
-- 1) Converts all 44 legacy financial DOUBLE / DOUBLE(15,2) columns to fixed-point DECIMAL(15,2) / DECIMAL(6,4)
-- 2) Normalizes blank users.email / users.phone to NULL and adds UNIQUE(email) + KEY(phone)
-- 3) Adds targeted composite (school_id, ...) indexes on hot legacy multi-tenant tables
-- 100% idempotent (safe under double replay).

SET NAMES utf8mb4;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- ---------------------------------------------------------------------------
-- 1. Convert all 44 financial DOUBLE columns to DECIMAL(15,2) / DECIMAL(6,4)
-- ---------------------------------------------------------------------------
ALTER TABLE `aya_events`
  MODIFY COLUMN `entry_fee` DECIMAL(15,2) NULL DEFAULT NULL;

ALTER TABLE `courses_offered_by_schools`
  MODIFY COLUMN `course_cost` DECIMAL(15,2) NULL DEFAULT NULL;

ALTER TABLE `deductions_component_1` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `deductions_component_2` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `deductions_component_3` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `deductions_component_4` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `deductions_component_5` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `deductions_component_6` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `deductions_component_7` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `deductions_component_8` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `deductions_component_9` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `deductions_component_10` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;

ALTER TABLE `earnings_component_1` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `earnings_component_2` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `earnings_component_3` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `earnings_component_4` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `earnings_component_5` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `earnings_component_6` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `earnings_component_7` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `earnings_component_8` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `earnings_component_9` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;
ALTER TABLE `earnings_component_10` MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL;

ALTER TABLE `event_itineraries`
  MODIFY COLUMN `entry_fee` DECIMAL(15,2) NULL DEFAULT NULL;

ALTER TABLE `fee_students`
  MODIFY COLUMN `amount_paid` DECIMAL(15,2) NULL DEFAULT 0.00;

ALTER TABLE `fees`
  MODIFY COLUMN `late_fee` DECIMAL(15,2) NULL DEFAULT NULL,
  MODIFY COLUMN `total_pre_tax` DECIMAL(15,2) NULL DEFAULT NULL,
  MODIFY COLUMN `tax_rate` DECIMAL(6,4) NULL DEFAULT NULL,
  MODIFY COLUMN `tax_amount` DECIMAL(15,2) NULL DEFAULT NULL,
  MODIFY COLUMN `total_post_tax` DECIMAL(15,2) NULL DEFAULT NULL;

ALTER TABLE `prime_school_fee_plans`
  MODIFY COLUMN `total_pre_tax_cost` DECIMAL(15,2) NULL DEFAULT NULL,
  MODIFY COLUMN `tax_rate` DECIMAL(6,4) NULL DEFAULT NULL,
  MODIFY COLUMN `tax_cost` DECIMAL(15,2) NULL DEFAULT NULL,
  MODIFY COLUMN `total_post_tax` DECIMAL(15,2) NULL DEFAULT NULL;

ALTER TABLE `salary`
  MODIFY COLUMN `earnings` DECIMAL(15,2) NOT NULL,
  MODIFY COLUMN `deducations` DECIMAL(15,2) NOT NULL,
  MODIFY COLUMN `total_salary` DECIMAL(15,2) NOT NULL;

ALTER TABLE `subscription_bills`
  MODIFY COLUMN `charge_for_active_students` DECIMAL(15,2) NULL DEFAULT NULL,
  MODIFY COLUMN `charge_for_sms_sent` DECIMAL(15,2) NULL DEFAULT NULL,
  MODIFY COLUMN `total_bill_pre_tax` DECIMAL(15,2) NULL DEFAULT NULL,
  MODIFY COLUMN `taxed_amount` DECIMAL(15,2) NULL DEFAULT NULL,
  MODIFY COLUMN `total_bill_post_tax` DECIMAL(15,2) NULL DEFAULT NULL;

ALTER TABLE `subscription_plans`
  MODIFY COLUMN `charge_per_student` DECIMAL(15,2) NULL DEFAULT NULL,
  MODIFY COLUMN `charge_per_sms` DECIMAL(15,2) NULL DEFAULT NULL;

ALTER TABLE `cash_flow`
  MODIFY COLUMN `amount` DECIMAL(15,2) NOT NULL DEFAULT 0.00;

-- ---------------------------------------------------------------------------
-- 2. Normalize blank email/phone strings & add users login indexes (idempotent)
-- ---------------------------------------------------------------------------
UPDATE `users` SET `email` = NULL WHERE `email` = '';
UPDATE `users` SET `phone` = NULL WHERE `phone` = '';

SET @email_idx_exists := (
  SELECT COUNT(*) FROM information_schema.statistics
  WHERE table_schema = DATABASE() AND table_name = 'users' AND index_name IN ('uq_users_email', 'idx_users_email')
);
SET @email_dups := (
  SELECT COUNT(*) FROM (
    SELECT `email` FROM `users` WHERE `email` IS NOT NULL GROUP BY `email` HAVING COUNT(*) > 1
  ) AS dup
);
SET @sql := IF(@email_idx_exists = 0,
  IF(@email_dups = 0,
    'ALTER TABLE `users` ADD UNIQUE KEY `uq_users_email` (`email`)',
    'ALTER TABLE `users` ADD KEY `idx_users_email` (`email`)'
  ),
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @phone_idx_exists := (
  SELECT COUNT(*) FROM information_schema.statistics
  WHERE table_schema = DATABASE() AND table_name = 'users' AND index_name = 'idx_users_phone'
);
SET @sql := IF(@phone_idx_exists = 0,
  'ALTER TABLE `users` ADD KEY `idx_users_phone` (`phone`)',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------------------------------------------------------------------------
-- 3. Composite (school_id, ...) indexes on hot legacy tenant tables (idempotent)
-- ---------------------------------------------------------------------------
SET @idx := (SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'notify' AND index_name = 'idx_notify_school_del_created');
SET @sql := IF(@idx = 0, 'ALTER TABLE `notify` ADD KEY `idx_notify_school_del_created` (`school_id`, `is_deleted`, `date_created`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx := (SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'fees' AND index_name = 'idx_fees_school_del_created');
SET @sql := IF(@idx = 0, 'ALTER TABLE `fees` ADD KEY `idx_fees_school_del_created` (`school_id`, `is_deleted`, `date_created`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx := (SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'fee_students' AND index_name = 'idx_fee_students_school_student_del');
SET @sql := IF(@idx = 0, 'ALTER TABLE `fee_students` ADD KEY `idx_fee_students_school_student_del` (`school_id`, `student_id`, `is_deleted`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx := (SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'exam' AND index_name = 'idx_exam_school_div_del');
SET @sql := IF(@idx = 0, 'ALTER TABLE `exam` ADD KEY `idx_exam_school_div_del` (`school_id`, `school_div_id`, `is_deleted`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx := (SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'assignments' AND index_name = 'idx_assignments_school_div_del');
SET @sql := IF(@idx = 0, 'ALTER TABLE `assignments` ADD KEY `idx_assignments_school_div_del` (`school_id`, `school_div_id`, `is_deleted`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx := (SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'prime_users' AND index_name = 'idx_prime_users_school_user');
SET @sql := IF(@idx = 0, 'ALTER TABLE `prime_users` ADD KEY `idx_prime_users_school_user` (`school_id`, `user_id`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx := (SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'prime_students' AND index_name = 'idx_prime_students_school_class_div');
SET @sql := IF(@idx = 0, 'ALTER TABLE `prime_students` ADD KEY `idx_prime_students_school_class_div` (`school_id`, `school_class_id`, `school_div_id`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET SQL_MODE=@OLD_SQL_MODE;

INSERT IGNORE INTO `schema_migrations` (`version`) VALUES ('010_aya_wave15_hardening');
