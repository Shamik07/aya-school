-- Migration: 008_aya_200pct_csv_udise_nep_hpc.sql
-- Target: MySQL 8.4 LTS (InnoDB, utf8mb4 / utf8mb4_0900_ai_ci, strict SQL modes)
-- Idempotent 200% Product Upgrades:
--   Upgrade A: Bank Statement CSV Auto-Matcher audit log (`bank_reconciliation_batches`)
--   Upgrade B: NEP 2020 360 Holistic Progress Card & APAAR / UDISE PEN columns on `prime_students`
--   Upgrade C: "Switch-in-a-Weekend" UDISE+ CSV/XLSX onboarding audit log (`udise_import_batches`)

SET NAMES utf8mb4;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- ---------------------------------------------------------------------------
-- 1. APAAR ID & UDISE PEN identifiers on prime_students (idempotent guard)
-- ---------------------------------------------------------------------------
SET @sql_ps_apaar := (
  SELECT IF(
    EXISTS(
      SELECT 1 FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'prime_students'
        AND COLUMN_NAME = 'apaar_id'
    ),
    'DO 0',
    'ALTER TABLE `prime_students` ADD COLUMN `apaar_id` VARCHAR(32) NULL DEFAULT NULL'
  )
);
PREPARE stmt_ps_apaar FROM @sql_ps_apaar;
EXECUTE stmt_ps_apaar;
DEALLOCATE PREPARE stmt_ps_apaar;

SET @sql_ps_udise_pen := (
  SELECT IF(
    EXISTS(
      SELECT 1 FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'prime_students'
        AND COLUMN_NAME = 'udise_pen'
    ),
    'DO 0',
    'ALTER TABLE `prime_students` ADD COLUMN `udise_pen` VARCHAR(32) NULL DEFAULT NULL'
  )
);
PREPARE stmt_ps_udise_pen FROM @sql_ps_udise_pen;
EXECUTE stmt_ps_udise_pen;
DEALLOCATE PREPARE stmt_ps_udise_pen;

SET @sql_ps_apaar_idx := (
  SELECT IF(
    EXISTS(
      SELECT 1 FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'prime_students'
        AND INDEX_NAME = 'idx_prime_students_school_apaar'
    ),
    'DO 0',
    'ALTER TABLE `prime_students` ADD KEY `idx_prime_students_school_apaar` (`school_id`, `apaar_id`)'
  )
);
PREPARE stmt_ps_apaar_idx FROM @sql_ps_apaar_idx;
EXECUTE stmt_ps_apaar_idx;
DEALLOCATE PREPARE stmt_ps_apaar_idx;

-- ---------------------------------------------------------------------------
-- 2. Bank Statement CSV Reconciliation Batches (Upgrade A)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `bank_reconciliation_batches` (
  `batch_id` BIGINT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `source_filename` VARCHAR(255) NOT NULL,
  `bank_format` VARCHAR(64) NOT NULL DEFAULT 'generic',
  `rows_parsed` INT NOT NULL DEFAULT 0,
  `matched_count` INT NOT NULL DEFAULT 0,
  `reconciled_count` INT NOT NULL DEFAULT 0,
  `mismatch_count` INT NOT NULL DEFAULT 0,
  `unmatched_count` INT NOT NULL DEFAULT 0,
  `tax_80c_generated_count` INT NOT NULL DEFAULT 0,
  `created_by_prime_id` INT NULL DEFAULT NULL,
  `date_created` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`batch_id`),
  KEY `idx_bank_rec_school_date` (`school_id`, `date_created`),
  KEY `idx_bank_rec_creator` (`created_by_prime_id`),
  CONSTRAINT `fk_bank_rec_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_bank_rec_creator` FOREIGN KEY (`created_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 3. UDISE+ Onboarding Import Batches (Upgrade C)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `udise_import_batches` (
  `batch_id` BIGINT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `source_filename` VARCHAR(255) NOT NULL,
  `rows_parsed` INT NOT NULL DEFAULT 0,
  `classes_created` INT NOT NULL DEFAULT 0,
  `divisions_created` INT NOT NULL DEFAULT 0,
  `students_upserted` INT NOT NULL DEFAULT 0,
  `guardians_upserted` INT NOT NULL DEFAULT 0,
  `checklists_created` INT NOT NULL DEFAULT 0,
  `created_by_prime_id` INT NULL DEFAULT NULL,
  `date_created` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`batch_id`),
  KEY `idx_udise_imp_school_date` (`school_id`, `date_created`),
  KEY `idx_udise_imp_creator` (`created_by_prime_id`),
  CONSTRAINT `fk_udise_imp_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_udise_imp_creator` FOREIGN KEY (`created_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 4. Track migration in schema_migrations
-- ---------------------------------------------------------------------------
INSERT IGNORE INTO `schema_migrations` (`version`) VALUES ('008_aya_200pct_csv_udise_nep_hpc');

SET SQL_MODE=@OLD_SQL_MODE;
