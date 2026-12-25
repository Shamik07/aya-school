-- Migration: 013_aya_byo_storage_and_org_profiles.sql
-- Target: MySQL 8.4 LTS (utf8mb4 / utf8mb4_0900_ai_ci, strict SQL modes)
-- Adds per-tenant BYO storage configs (Google Workspace Shared Drive + custom S3),
-- external storage object mapping for Drive file IDs & integrity tracking,
-- widened dms_document_versions.storage_driver, and org_profile ('school' | 'ngo_general').

SET NAMES utf8mb4;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- ---------------------------------------------------------------------------
-- 1. Widen dms_document_versions.storage_driver ENUM -> VARCHAR(32)
-- ---------------------------------------------------------------------------
SET @sql_widen_driver := (
  SELECT IF(
    EXISTS(
      SELECT 1 FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'dms_document_versions'
        AND COLUMN_NAME = 'storage_driver'
        AND DATA_TYPE = 'varchar'
    ),
    'DO 0',
    'ALTER TABLE `dms_document_versions` MODIFY COLUMN `storage_driver` VARCHAR(32) NOT NULL DEFAULT ''local'''
  )
);
PREPARE stmt_widen_driver FROM @sql_widen_driver;
EXECUTE stmt_widen_driver;
DEALLOCATE PREPARE stmt_widen_driver;

-- ---------------------------------------------------------------------------
-- 2. Add org_profile to prime_schools ('school' | 'ngo_general')
-- ---------------------------------------------------------------------------
SET @sql_add_org_profile := (
  SELECT IF(
    EXISTS(
      SELECT 1 FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'prime_schools'
        AND COLUMN_NAME = 'org_profile'
    ),
    'DO 0',
    'ALTER TABLE `prime_schools` ADD COLUMN `org_profile` VARCHAR(32) NOT NULL DEFAULT ''school'''
  )
);
PREPARE stmt_add_org_profile FROM @sql_add_org_profile;
EXECUTE stmt_add_org_profile;
DEALLOCATE PREPARE stmt_add_org_profile;

-- ---------------------------------------------------------------------------
-- 3. Per-tenant BYO storage configuration (AES-256-GCM encrypted credentials)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `dms_tenant_storage_configs` (
  `config_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `storage_driver` VARCHAR(32) NOT NULL DEFAULT 'default',
  `max_upload_bytes` BIGINT NULL DEFAULT NULL,
  `quota_bytes` BIGINT NULL DEFAULT NULL,
  `display_label` VARCHAR(160) NULL DEFAULT NULL,
  `config_json_encrypted` MEDIUMTEXT NULL DEFAULT NULL,
  `config_iv` CHAR(24) NULL DEFAULT NULL,
  `config_tag` CHAR(32) NULL DEFAULT NULL,
  `connection_status` VARCHAR(32) NOT NULL DEFAULT 'unconfigured',
  `last_tested_at` DATETIME(6) NULL DEFAULT NULL,
  `last_error` VARCHAR(500) NULL DEFAULT NULL,
  `updated_by_prime_id` INT NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`config_id`),
  UNIQUE KEY `uq_dms_tenant_storage_school` (`school_id`),
  KEY `idx_dms_tenant_storage_driver` (`storage_driver`),
  CONSTRAINT `fk_dms_tenant_storage_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_tenant_storage_updater` FOREIGN KEY (`updated_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 4. External storage object ID map & integrity status (Google Drive file IDs)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `dms_storage_object_map` (
  `map_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `storage_driver` VARCHAR(32) NOT NULL,
  `storage_key` VARCHAR(512) NOT NULL,
  `external_file_id` VARCHAR(255) NOT NULL,
  `external_parent_id` VARCHAR(255) NULL DEFAULT NULL,
  `integrity_status` VARCHAR(32) NOT NULL DEFAULT 'ok',
  `last_verified_at` DATETIME(6) NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`map_id`),
  UNIQUE KEY `uq_dms_object_map_school_key` (`school_id`, `storage_key`(255)),
  KEY `idx_dms_object_map_external` (`school_id`, `storage_driver`, `external_file_id`(128)),
  KEY `idx_dms_object_map_integrity` (`school_id`, `integrity_status`),
  CONSTRAINT `fk_dms_object_map_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT IGNORE INTO `schema_migrations` (`version`) VALUES ('013_aya_byo_storage_and_org_profiles');

SET SQL_MODE=@OLD_SQL_MODE;
