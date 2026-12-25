-- Migration: 002_aya_dms.sql
-- Target: MySQL 8.4 LTS (utf8mb4 / utf8mb4_0900_ai_ci, strict SQL modes)
-- Idempotent migration creating Unified DMS tables while preserving student_documents intact.

SET NAMES utf8mb4;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- ---------------------------------------------------------------------------
-- 1. dms_folders
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `dms_folders` (
  `folder_id` BIGINT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `parent_folder_id` BIGINT NULL DEFAULT NULL,
  `school_class_id` INT NULL DEFAULT NULL,
  `school_div_id` INT NULL DEFAULT NULL,
  `name` VARCHAR(160) NOT NULL,
  `category` VARCHAR(64) NOT NULL DEFAULT 'general',
  `visibility_scope` ENUM('school','staff','class','division','student','guardian','private') NOT NULL DEFAULT 'school',
  `created_by_prime_id` INT NOT NULL,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`folder_id`),
  KEY `idx_dms_folders_school` (`school_id`, `is_deleted`),
  KEY `idx_dms_folders_parent` (`parent_folder_id`),
  KEY `idx_dms_folders_class` (`school_class_id`),
  KEY `idx_dms_folders_div` (`school_div_id`),
  KEY `idx_dms_folders_creator` (`created_by_prime_id`),
  CONSTRAINT `fk_dms_folders_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_folders_parent` FOREIGN KEY (`parent_folder_id`) REFERENCES `dms_folders` (`folder_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_folders_class` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_folders_div` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_folders_creator` FOREIGN KEY (`created_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 2. dms_documents (current_version_id FK added after dms_document_versions)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `dms_documents` (
  `document_id` BIGINT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `folder_id` BIGINT NULL DEFAULT NULL,
  `school_class_id` INT NULL DEFAULT NULL,
  `school_div_id` INT NULL DEFAULT NULL,
  `title` VARCHAR(255) NOT NULL,
  `description` VARCHAR(1000) NULL DEFAULT NULL,
  `category` VARCHAR(64) NOT NULL DEFAULT 'general',
  `visibility_scope` ENUM('school','staff','class','division','student','guardian','private') NOT NULL DEFAULT 'school',
  `current_version_id` BIGINT NULL DEFAULT NULL,
  `version_count` INT NOT NULL DEFAULT 0,
  `created_by_user_id` INT NOT NULL,
  `created_by_prime_id` INT NOT NULL,
  `created_by_role` VARCHAR(45) NOT NULL,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `deleted_at` DATETIME(6) NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`document_id`),
  KEY `idx_dms_docs_school` (`school_id`, `is_deleted`, `created_at`),
  KEY `idx_dms_docs_folder` (`folder_id`),
  KEY `idx_dms_docs_class` (`school_class_id`),
  KEY `idx_dms_docs_div` (`school_div_id`),
  KEY `idx_dms_docs_category` (`school_id`, `category`),
  KEY `idx_dms_docs_current_version` (`current_version_id`),
  KEY `idx_dms_docs_user` (`created_by_user_id`),
  KEY `idx_dms_docs_prime` (`created_by_prime_id`),
  CONSTRAINT `fk_dms_docs_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_docs_folder` FOREIGN KEY (`folder_id`) REFERENCES `dms_folders` (`folder_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_docs_class` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_docs_div` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_docs_user` FOREIGN KEY (`created_by_user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_docs_prime` FOREIGN KEY (`created_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 3. dms_document_versions
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `dms_document_versions` (
  `version_id` BIGINT NOT NULL AUTO_INCREMENT,
  `document_id` BIGINT NOT NULL,
  `school_id` INT NOT NULL,
  `version_number` INT NOT NULL,
  `storage_driver` ENUM('local','s3') NOT NULL DEFAULT 'local',
  `storage_key` VARCHAR(512) NOT NULL,
  `original_filename` VARCHAR(255) NOT NULL,
  `mime_type` VARCHAR(128) NOT NULL,
  `byte_size` BIGINT NOT NULL,
  `sha256_checksum` CHAR(64) NOT NULL,
  `uploaded_by_user_id` INT NOT NULL,
  `uploaded_by_prime_id` INT NOT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`version_id`),
  UNIQUE KEY `uq_dms_doc_version` (`document_id`, `version_number`),
  KEY `idx_dms_versions_school` (`school_id`),
  KEY `idx_dms_versions_sha256` (`sha256_checksum`),
  KEY `idx_dms_versions_user` (`uploaded_by_user_id`),
  KEY `idx_dms_versions_prime` (`uploaded_by_prime_id`),
  CONSTRAINT `fk_dms_versions_doc` FOREIGN KEY (`document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_versions_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_versions_user` FOREIGN KEY (`uploaded_by_user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_versions_prime` FOREIGN KEY (`uploaded_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

SET @sql_add_curr_ver_fk := (
  SELECT IF(
    EXISTS(
      SELECT 1 FROM information_schema.TABLE_CONSTRAINTS
      WHERE CONSTRAINT_SCHEMA = DATABASE()
        AND TABLE_NAME = 'dms_documents'
        AND CONSTRAINT_NAME = 'fk_dms_docs_current_version'
    ),
    'DO 0',
    'ALTER TABLE `dms_documents` ADD CONSTRAINT `fk_dms_docs_current_version` FOREIGN KEY (`current_version_id`) REFERENCES `dms_document_versions` (`version_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_curr_ver_fk FROM @sql_add_curr_ver_fk;
EXECUTE stmt_curr_ver_fk;
DEALLOCATE PREPARE stmt_curr_ver_fk;

-- ---------------------------------------------------------------------------
-- 4. dms_entity_links
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `dms_entity_links` (
  `link_id` BIGINT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `document_id` BIGINT NOT NULL,
  `entity_type` ENUM('school','class','division','student','staff','notice','assignment','fee','exam') NOT NULL,
  `entity_id` BIGINT NOT NULL,
  `created_by_prime_id` INT NOT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`link_id`),
  UNIQUE KEY `uq_dms_entity_link` (`school_id`, `document_id`, `entity_type`, `entity_id`),
  KEY `idx_dms_links_entity` (`school_id`, `entity_type`, `entity_id`),
  KEY `idx_dms_links_doc` (`document_id`),
  KEY `idx_dms_links_creator` (`created_by_prime_id`),
  CONSTRAINT `fk_dms_links_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_links_doc` FOREIGN KEY (`document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_links_creator` FOREIGN KEY (`created_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 5. dms_audit_logs
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `dms_audit_logs` (
  `audit_id` BIGINT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `document_id` BIGINT NOT NULL,
  `version_id` BIGINT NULL DEFAULT NULL,
  `actor_user_id` INT NOT NULL,
  `actor_prime_id` INT NOT NULL,
  `actor_role` VARCHAR(45) NOT NULL,
  `action` ENUM('upload','download','view','update_meta','new_version','link','unlink','delete') NOT NULL,
  `detail_json` JSON NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`audit_id`),
  KEY `idx_dms_audit_doc` (`document_id`, `created_at`),
  KEY `idx_dms_audit_school` (`school_id`, `created_at`),
  KEY `idx_dms_audit_version` (`version_id`),
  KEY `idx_dms_audit_actor_user` (`actor_user_id`),
  KEY `idx_dms_audit_actor_prime` (`actor_prime_id`),
  CONSTRAINT `fk_dms_audit_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_audit_doc` FOREIGN KEY (`document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_audit_version` FOREIGN KEY (`version_id`) REFERENCES `dms_document_versions` (`version_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_audit_actor_user` FOREIGN KEY (`actor_user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_dms_audit_actor_prime` FOREIGN KEY (`actor_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Record migration
INSERT IGNORE INTO `schema_migrations` (`version`) VALUES ('002_aya_dms');

SET SQL_MODE=@OLD_SQL_MODE;
