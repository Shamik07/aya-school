-- Migration: 004_aya_stage1_erp_dms_v2.sql
-- Target: MySQL 8.4 LTS (InnoDB, utf8mb4 / utf8mb4_0900_ai_ci, strict SQL modes)
-- Idempotent migration adding 11-role sub-role session tracking, 4-stage self-registration
-- + OTP challenge tables, and the 8-pillar School & Back-Office DMS 2.0 schema expansion.

SET NAMES utf8mb4;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- ---------------------------------------------------------------------------
-- 1. 11-Role & Sub-Role Session / Alumni Reconciliations
-- ---------------------------------------------------------------------------
SET @sql_add_sess_sub_role := (
  SELECT IF(
    EXISTS(
      SELECT 1 FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'aya_sessions' AND COLUMN_NAME = 'active_sub_role'
    ),
    'DO 0',
    'ALTER TABLE `aya_sessions` ADD COLUMN `active_sub_role` VARCHAR(64) NULL DEFAULT NULL AFTER `active_role`'
  )
);
PREPARE stmt_sess_sub_role FROM @sql_add_sess_sub_role;
EXECUTE stmt_sess_sub_role;
DEALLOCATE PREPARE stmt_sess_sub_role;

-- Allow alumni onboarding without mandatory legacy ex_student_class/division FKs
ALTER TABLE `prime_ex_students`
  MODIFY COLUMN `ex_student_class_id` INT NULL DEFAULT NULL,
  MODIFY COLUMN `ex_student_division_id` INT NULL DEFAULT NULL;

-- ---------------------------------------------------------------------------
-- 2. 4-Stage Self-Registration, OTP & School Admin Approval Queue (S1.3)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `aya_registration_requests` (
  `registration_id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` INT NOT NULL,
  `stage` ENUM('account_created','otp_verified','school_role_selected','approved','rejected') NOT NULL DEFAULT 'account_created',
  `school_id` INT NULL DEFAULT NULL,
  `requested_role` VARCHAR(45) NULL DEFAULT NULL,
  `requested_sub_role` VARCHAR(64) NULL DEFAULT NULL,
  `metadata_json` JSON NULL,
  `reviewer_prime_id` INT NULL DEFAULT NULL,
  `reviewer_notes` VARCHAR(500) NULL DEFAULT NULL,
  `approved_prime_id` INT NULL DEFAULT NULL,
  `decided_at` DATETIME(6) NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`registration_id`),
  KEY `idx_aya_reg_school_stage` (`school_id`, `stage`, `created_at`),
  KEY `idx_aya_reg_user` (`user_id`, `created_at`),
  KEY `idx_aya_reg_reviewer` (`reviewer_prime_id`),
  KEY `idx_aya_reg_approved_prime` (`approved_prime_id`),
  CONSTRAINT `fk_aya_reg_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_reg_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_reg_reviewer` FOREIGN KEY (`reviewer_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_reg_approved_prime` FOREIGN KEY (`approved_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `aya_otp_challenges` (
  `challenge_id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` INT NOT NULL,
  `registration_id` BIGINT NULL DEFAULT NULL,
  `channel` ENUM('email','sms') NOT NULL DEFAULT 'email',
  `destination` VARCHAR(200) NOT NULL,
  `otp_hash` VARCHAR(255) NOT NULL,
  `attempt_count` INT NOT NULL DEFAULT 0,
  `max_attempts` INT NOT NULL DEFAULT 5,
  `expires_at` DATETIME(6) NOT NULL,
  `verified_at` DATETIME(6) NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`challenge_id`),
  KEY `idx_aya_otp_user` (`user_id`, `created_at`),
  KEY `idx_aya_otp_registration` (`registration_id`),
  CONSTRAINT `fk_aya_otp_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_otp_registration` FOREIGN KEY (`registration_id`) REFERENCES `aya_registration_requests` (`registration_id`) ON DELETE CASCADE ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 3. DMS 2.0 Department RBAC, Entity Links & Audit Action ENUM Expansions
-- ---------------------------------------------------------------------------
ALTER TABLE `dms_folders`
  MODIFY COLUMN `visibility_scope` ENUM(
    'school','staff','class','division','student','guardian','private',
    'admissions_office','hr_confidential','accounts_finance','operations_compliance','exam_confidential'
  ) NOT NULL DEFAULT 'school';

ALTER TABLE `dms_documents`
  MODIFY COLUMN `visibility_scope` ENUM(
    'school','staff','class','division','student','guardian','private',
    'admissions_office','hr_confidential','accounts_finance','operations_compliance','exam_confidential'
  ) NOT NULL DEFAULT 'school';

ALTER TABLE `dms_entity_links`
  MODIFY COLUMN `entity_type` ENUM(
    'school','class','division','student','staff','notice','assignment','fee','exam',
    'cash_flow','school_bus','leave','enquiry','application','gallery'
  ) NOT NULL;

ALTER TABLE `dms_audit_logs`
  MODIFY COLUMN `action` ENUM(
    'upload','download','view','update_meta','new_version','link','unlink','delete',
    'verify','reject','custody_update','dispatch_log','generate_record','move_folder','presign'
  ) NOT NULL;

-- ---------------------------------------------------------------------------
-- 4. DMS 2.0 Required-Document Checklists (dms_requirements)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `dms_requirements` (
  `requirement_id` BIGINT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `target_role` ENUM('student','guardian','teacher','staff','candidate','vendor','school_bus') NOT NULL,
  `school_class_id` INT NULL DEFAULT NULL,
  `department_scope` VARCHAR(64) NOT NULL DEFAULT 'admissions_office',
  `title` VARCHAR(255) NOT NULL,
  `category` VARCHAR(64) NOT NULL DEFAULT 'compliance',
  `is_mandatory` TINYINT(1) NOT NULL DEFAULT 1,
  `requires_expiry` TINYINT(1) NOT NULL DEFAULT 0,
  `requires_physical_original` TINYINT(1) NOT NULL DEFAULT 0,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_by_prime_id` INT NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`requirement_id`),
  KEY `idx_dms_req_school_role` (`school_id`, `target_role`, `is_deleted`),
  KEY `idx_dms_req_class` (`school_class_id`),
  KEY `idx_dms_req_creator` (`created_by_prime_id`),
  CONSTRAINT `fk_dms_req_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_req_class` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_req_creator` FOREIGN KEY (`created_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 5. DMS 2.0 Verification & Expiry Columns on dms_documents
-- ---------------------------------------------------------------------------
SET @sql_dms_req_id := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'dms_documents' AND COLUMN_NAME = 'requirement_id'),
    'DO 0',
    'ALTER TABLE `dms_documents` ADD COLUMN `requirement_id` BIGINT NULL DEFAULT NULL AFTER `visibility_scope`'
  )
);
PREPARE stmt_dms_req_id FROM @sql_dms_req_id;
EXECUTE stmt_dms_req_id;
DEALLOCATE PREPARE stmt_dms_req_id;

SET @sql_dms_owner_type := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'dms_documents' AND COLUMN_NAME = 'owner_entity_type'),
    'DO 0',
    'ALTER TABLE `dms_documents` ADD COLUMN `owner_entity_type` VARCHAR(45) NULL DEFAULT NULL AFTER `requirement_id`'
  )
);
PREPARE stmt_dms_owner_type FROM @sql_dms_owner_type;
EXECUTE stmt_dms_owner_type;
DEALLOCATE PREPARE stmt_dms_owner_type;

SET @sql_dms_owner_id := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'dms_documents' AND COLUMN_NAME = 'owner_entity_id'),
    'DO 0',
    'ALTER TABLE `dms_documents` ADD COLUMN `owner_entity_id` BIGINT NULL DEFAULT NULL AFTER `owner_entity_type`'
  )
);
PREPARE stmt_dms_owner_id FROM @sql_dms_owner_id;
EXECUTE stmt_dms_owner_id;
DEALLOCATE PREPARE stmt_dms_owner_id;

SET @sql_dms_ver_status := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'dms_documents' AND COLUMN_NAME = 'verification_status'),
    'DO 0',
    'ALTER TABLE `dms_documents` ADD COLUMN `verification_status` ENUM(''not_required'',''pending_review'',''verified'',''rejected'') NOT NULL DEFAULT ''not_required'' AFTER `owner_entity_id`'
  )
);
PREPARE stmt_dms_ver_status FROM @sql_dms_ver_status;
EXECUTE stmt_dms_ver_status;
DEALLOCATE PREPARE stmt_dms_ver_status;

SET @sql_dms_ver_by := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'dms_documents' AND COLUMN_NAME = 'verified_by_prime_id'),
    'DO 0',
    'ALTER TABLE `dms_documents` ADD COLUMN `verified_by_prime_id` INT NULL DEFAULT NULL AFTER `verification_status`'
  )
);
PREPARE stmt_dms_ver_by FROM @sql_dms_ver_by;
EXECUTE stmt_dms_ver_by;
DEALLOCATE PREPARE stmt_dms_ver_by;

SET @sql_dms_ver_at := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'dms_documents' AND COLUMN_NAME = 'verified_at'),
    'DO 0',
    'ALTER TABLE `dms_documents` ADD COLUMN `verified_at` DATETIME(6) NULL DEFAULT NULL AFTER `verified_by_prime_id`'
  )
);
PREPARE stmt_dms_ver_at FROM @sql_dms_ver_at;
EXECUTE stmt_dms_ver_at;
DEALLOCATE PREPARE stmt_dms_ver_at;

SET @sql_dms_rej_reason := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'dms_documents' AND COLUMN_NAME = 'rejection_reason'),
    'DO 0',
    'ALTER TABLE `dms_documents` ADD COLUMN `rejection_reason` VARCHAR(500) NULL DEFAULT NULL AFTER `verified_at`'
  )
);
PREPARE stmt_dms_rej_reason FROM @sql_dms_rej_reason;
EXECUTE stmt_dms_rej_reason;
DEALLOCATE PREPARE stmt_dms_rej_reason;

SET @sql_dms_exp_at := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'dms_documents' AND COLUMN_NAME = 'expires_at'),
    'DO 0',
    'ALTER TABLE `dms_documents` ADD COLUMN `expires_at` DATE NULL DEFAULT NULL AFTER `rejection_reason`'
  )
);
PREPARE stmt_dms_exp_at FROM @sql_dms_exp_at;
EXECUTE stmt_dms_exp_at;
DEALLOCATE PREPARE stmt_dms_exp_at;

SET @sql_dms_rem_days := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'dms_documents' AND COLUMN_NAME = 'reminder_days_before'),
    'DO 0',
    'ALTER TABLE `dms_documents` ADD COLUMN `reminder_days_before` INT NOT NULL DEFAULT 30 AFTER `expires_at`'
  )
);
PREPARE stmt_dms_rem_days FROM @sql_dms_rem_days;
EXECUTE stmt_dms_rem_days;
DEALLOCATE PREPARE stmt_dms_rem_days;

SET @sql_idx_dms_ver := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'dms_documents' AND INDEX_NAME = 'idx_dms_docs_verification'),
    'DO 0',
    'ALTER TABLE `dms_documents` ADD KEY `idx_dms_docs_verification` (`school_id`, `verification_status`, `is_deleted`)'
  )
);
PREPARE stmt_idx_dms_ver FROM @sql_idx_dms_ver;
EXECUTE stmt_idx_dms_ver;
DEALLOCATE PREPARE stmt_idx_dms_ver;

SET @sql_idx_dms_exp := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'dms_documents' AND INDEX_NAME = 'idx_dms_docs_expires'),
    'DO 0',
    'ALTER TABLE `dms_documents` ADD KEY `idx_dms_docs_expires` (`school_id`, `expires_at`, `is_deleted`)'
  )
);
PREPARE stmt_idx_dms_exp FROM @sql_idx_dms_exp;
EXECUTE stmt_idx_dms_exp;
DEALLOCATE PREPARE stmt_idx_dms_exp;

SET @sql_fk_dms_req := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'dms_documents' AND CONSTRAINT_NAME = 'fk_dms_docs_requirement'),
    'DO 0',
    'ALTER TABLE `dms_documents` ADD CONSTRAINT `fk_dms_docs_requirement` FOREIGN KEY (`requirement_id`) REFERENCES `dms_requirements` (`requirement_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_fk_dms_req FROM @sql_fk_dms_req;
EXECUTE stmt_fk_dms_req;
DEALLOCATE PREPARE stmt_fk_dms_req;

SET @sql_fk_dms_ver_by := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'dms_documents' AND CONSTRAINT_NAME = 'fk_dms_docs_verified_by'),
    'DO 0',
    'ALTER TABLE `dms_documents` ADD CONSTRAINT `fk_dms_docs_verified_by` FOREIGN KEY (`verified_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_fk_dms_ver_by FROM @sql_fk_dms_ver_by;
EXECUTE stmt_fk_dms_ver_by;
DEALLOCATE PREPARE stmt_fk_dms_ver_by;

-- ---------------------------------------------------------------------------
-- 6. DMS 2.0 Physical Original Custody Register (dms_physical_custody)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `dms_physical_custody` (
  `custody_id` BIGINT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `document_id` BIGINT NULL DEFAULT NULL,
  `owner_entity_type` VARCHAR(45) NOT NULL,
  `owner_entity_id` BIGINT NOT NULL,
  `item_title` VARCHAR(255) NOT NULL,
  `custody_status` ENUM('held_in_vault','returned','lost_reported') NOT NULL DEFAULT 'held_in_vault',
  `vault_rack_code` VARCHAR(64) NOT NULL,
  `received_by_prime_id` INT NOT NULL,
  `received_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `returned_to_name` VARCHAR(160) NULL DEFAULT NULL,
  `returned_by_prime_id` INT NULL DEFAULT NULL,
  `returned_at` DATETIME(6) NULL DEFAULT NULL,
  `notes` VARCHAR(500) NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`custody_id`),
  KEY `idx_dms_custody_school_status` (`school_id`, `custody_status`),
  KEY `idx_dms_custody_owner` (`school_id`, `owner_entity_type`, `owner_entity_id`),
  KEY `idx_dms_custody_doc` (`document_id`),
  KEY `idx_dms_custody_received_by` (`received_by_prime_id`),
  KEY `idx_dms_custody_returned_by` (`returned_by_prime_id`),
  CONSTRAINT `fk_dms_custody_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_custody_doc` FOREIGN KEY (`document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_custody_received_by` FOREIGN KEY (`received_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_custody_returned_by` FOREIGN KEY (`returned_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 7. DMS 2.0 Statutory Inward / Outward Dispatch Register ("Dak" Book)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `dms_dispatch_register` (
  `dispatch_id` BIGINT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `direction` ENUM('inward','outward') NOT NULL,
  `academic_year` VARCHAR(16) NOT NULL,
  `sequence_number` INT NOT NULL,
  `serial_code` VARCHAR(64) NOT NULL,
  `category` VARCHAR(64) NOT NULL DEFAULT 'general',
  `subject` VARCHAR(255) NOT NULL,
  `counterparty_name` VARCHAR(255) NOT NULL,
  `counterparty_ref` VARCHAR(128) NULL DEFAULT NULL,
  `document_id` BIGINT NULL DEFAULT NULL,
  `assigned_to_prime_id` INT NULL DEFAULT NULL,
  `due_date` DATE NULL DEFAULT NULL,
  `status` ENUM('logged','action_pending','completed','dispatched') NOT NULL DEFAULT 'logged',
  `created_by_prime_id` INT NOT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`dispatch_id`),
  UNIQUE KEY `uq_dms_dispatch_school_serial` (`school_id`, `serial_code`),
  UNIQUE KEY `uq_dms_dispatch_seq` (`school_id`, `academic_year`, `direction`, `sequence_number`),
  KEY `idx_dms_dispatch_school_dir` (`school_id`, `direction`, `created_at`),
  KEY `idx_dms_dispatch_doc` (`document_id`),
  KEY `idx_dms_dispatch_assigned` (`assigned_to_prime_id`),
  KEY `idx_dms_dispatch_creator` (`created_by_prime_id`),
  CONSTRAINT `fk_dms_dispatch_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_dispatch_doc` FOREIGN KEY (`document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_dispatch_assigned` FOREIGN KEY (`assigned_to_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_dispatch_creator` FOREIGN KEY (`created_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 8. DMS 2.0 Official Generated Records & QR Verification Ledger
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `dms_generated_records` (
  `generated_id` BIGINT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `template_type` VARCHAR(64) NOT NULL,
  `target_entity_type` VARCHAR(45) NOT NULL,
  `target_entity_id` BIGINT NOT NULL,
  `issuance_number` INT NOT NULL DEFAULT 1,
  `is_duplicate_copy` TINYINT(1) NOT NULL DEFAULT 0,
  `serial_code` VARCHAR(64) NOT NULL,
  `verification_token` CHAR(32) NOT NULL,
  `document_id` BIGINT NOT NULL,
  `dispatch_id` BIGINT NULL DEFAULT NULL,
  `payload_json` JSON NULL,
  `generated_by_prime_id` INT NOT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`generated_id`),
  UNIQUE KEY `uq_dms_generated_serial` (`serial_code`),
  UNIQUE KEY `uq_dms_generated_token` (`verification_token`),
  KEY `idx_dms_generated_target` (`school_id`, `template_type`, `target_entity_type`, `target_entity_id`),
  KEY `idx_dms_generated_doc` (`document_id`),
  KEY `idx_dms_generated_dispatch` (`dispatch_id`),
  KEY `idx_dms_generated_creator` (`generated_by_prime_id`),
  CONSTRAINT `fk_dms_generated_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_generated_doc` FOREIGN KEY (`document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_generated_dispatch` FOREIGN KEY (`dispatch_id`) REFERENCES `dms_dispatch_register` (`dispatch_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_generated_creator` FOREIGN KEY (`generated_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Record migration
INSERT IGNORE INTO `schema_migrations` (`version`) VALUES ('004_aya_stage1_erp_dms_v2');

SET SQL_MODE=@OLD_SQL_MODE;
