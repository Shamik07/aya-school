-- Migration: 014_aya_byo_payment_gateways.sql
-- Target: MySQL 8.4 LTS (InnoDB, utf8mb4 / utf8mb4_0900_ai_ci, strict SQL modes)
-- Adds:
--   1. Per-school BYO Bharatiya Payment Gateway configs (`aya_school_payment_gateways`)
--      with AES-256-GCM encrypted credentials and multi-profile draining support.
--   2. Gateway checkout orders (`aya_payment_gateway_orders`) with integer paise quotes,
--      single-use CSPRNG redirect tokens, S2S status cooldown tracking, duplicate-payment
--      guards, and T+1/T+2 lump-sum settlement reconciliation columns.
--   3. Signed zero-login `/p/{token}` parent payment links (`aya_fee_payment_links`).
--   4. Tenant + provider scoping on `aya_payment_webhook_events`.

SET NAMES utf8mb4;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- ---------------------------------------------------------------------------
-- 1. Per-school BYO Payment Gateway Configuration (multi-profile + draining)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `aya_school_payment_gateways` (
  `gateway_config_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `provider` VARCHAR(32) NOT NULL,
  `environment` ENUM('sandbox','production') NOT NULL DEFAULT 'sandbox',
  `is_active` TINYINT(1) NOT NULL DEFAULT 0,
  `display_label` VARCHAR(160) NULL DEFAULT NULL,
  `credentials_encrypted` MEDIUMTEXT NULL DEFAULT NULL,
  `credentials_iv` CHAR(24) NULL DEFAULT NULL,
  `credentials_tag` CHAR(32) NULL DEFAULT NULL,
  `connection_status` VARCHAR(32) NOT NULL DEFAULT 'unconfigured',
  `last_tested_at` DATETIME(6) NULL DEFAULT NULL,
  `last_error` VARCHAR(255) NULL DEFAULT NULL,
  `updated_by_prime_id` INT NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`gateway_config_id`),
  KEY `idx_aspg_school_active` (`school_id`, `is_active`),
  KEY `idx_aspg_school_provider_env` (`school_id`, `provider`, `environment`, `is_active`),
  KEY `idx_aspg_updater` (`updated_by_prime_id`),
  CONSTRAINT `fk_aspg_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aspg_updater` FOREIGN KEY (`updated_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 2. Payment Gateway Orders (locked paise quotes, redirect bridge, settlements)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `aya_payment_gateway_orders` (
  `order_pk` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `gateway_config_id` BIGINT UNSIGNED NOT NULL,
  `provider` VARCHAR(32) NOT NULL,
  `environment` ENUM('sandbox','production') NOT NULL,
  `target_type` ENUM('fee_student','subscription_bill') NOT NULL,
  `target_id` INT NOT NULL,
  `aya_order_ref` VARCHAR(32) NOT NULL,
  `redirect_token` CHAR(32) NULL DEFAULT NULL,
  `provider_order_id` VARCHAR(160) NULL DEFAULT NULL,
  `provider_payment_id` VARCHAR(160) NULL DEFAULT NULL,
  `checkout_url` VARCHAR(1024) NULL DEFAULT NULL,
  `checkout_method` ENUM('redirect','form_post') NOT NULL DEFAULT 'redirect',
  `checkout_form_action` VARCHAR(1024) NULL DEFAULT NULL,
  `checkout_form_fields_json` JSON NULL DEFAULT NULL,
  `amount_paise` BIGINT UNSIGNED NOT NULL,
  `quoted_late_fee_paise` BIGINT UNSIGNED NOT NULL DEFAULT 0,
  `convenience_fee_paise` BIGINT UNSIGNED NOT NULL DEFAULT 0,
  `provider_fee_inr` DECIMAL(15,2) NULL DEFAULT NULL,
  `provider_tax_inr` DECIMAL(15,2) NULL DEFAULT NULL,
  `settlement_utr` VARCHAR(64) NULL DEFAULT NULL,
  `settled_at` DATETIME(6) NULL DEFAULT NULL,
  `currency` CHAR(3) NOT NULL DEFAULT 'INR',
  `status` ENUM('created','pending','paid','failed','expired','needs_manual_review','duplicate_paid_needs_refund') NOT NULL DEFAULT 'created',
  `receipt_document_id` BIGINT NULL DEFAULT NULL,
  `expires_at` DATETIME(6) NOT NULL,
  `last_status_check_at` DATETIME(6) NULL DEFAULT NULL,
  `paid_at` DATETIME(6) NULL DEFAULT NULL,
  `created_by_prime_id` INT NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`order_pk`),
  UNIQUE KEY `uq_apgo_aya_order_ref` (`aya_order_ref`),
  UNIQUE KEY `uq_apgo_redirect_token` (`redirect_token`),
  KEY `idx_apgo_school_target_status` (`school_id`, `target_type`, `target_id`, `status`),
  KEY `idx_apgo_provider_order` (`school_id`, `provider`, `provider_order_id`),
  KEY `idx_apgo_expires` (`status`, `expires_at`),
  KEY `idx_apgo_settlement` (`school_id`, `settlement_utr`, `settled_at`),
  KEY `idx_apgo_gateway_cfg` (`gateway_config_id`),
  KEY `idx_apgo_receipt_doc` (`receipt_document_id`),
  CONSTRAINT `fk_apgo_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_apgo_gateway_cfg` FOREIGN KEY (`gateway_config_id`) REFERENCES `aya_school_payment_gateways` (`gateway_config_id`) ON DELETE RESTRICT ON UPDATE NO ACTION,
  CONSTRAINT `fk_apgo_receipt_doc` FOREIGN KEY (`receipt_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 3. Signed Zero-Login /p/{token} WhatsApp Parent Checkout Links
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `aya_fee_payment_links` (
  `link_pk` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `fee_student_id` INT NOT NULL,
  `token_hash` CHAR(64) NOT NULL,
  `expires_at` DATETIME(6) NOT NULL,
  `revoked_at` DATETIME(6) NULL DEFAULT NULL,
  `created_by_prime_id` INT NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`link_pk`),
  UNIQUE KEY `uq_afpl_token_hash` (`token_hash`),
  KEY `idx_afpl_school_fee` (`school_id`, `fee_student_id`, `expires_at`),
  CONSTRAINT `fk_afpl_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_afpl_fee_student` FOREIGN KEY (`fee_student_id`) REFERENCES `fee_students` (`fee_student_id`) ON DELETE CASCADE ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 4. Scope aya_payment_webhook_events by (school_id, provider, event_id)
-- ---------------------------------------------------------------------------
SET @sql_pwe_cols := (
  SELECT IF(
    EXISTS(
      SELECT 1 FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'aya_payment_webhook_events'
        AND COLUMN_NAME = 'school_id'
    ),
    'DO 0',
    'ALTER TABLE `aya_payment_webhook_events` ADD COLUMN `school_id` INT NOT NULL DEFAULT 0 AFTER `webhook_event_pk`, ADD COLUMN `provider` VARCHAR(32) NOT NULL DEFAULT ''generic'' AFTER `school_id`'
  )
);
PREPARE stmt_pwe_cols FROM @sql_pwe_cols;
EXECUTE stmt_pwe_cols;
DEALLOCATE PREPARE stmt_pwe_cols;

SET @sql_pwe_drop_old_uq := (
  SELECT IF(
    EXISTS(
      SELECT 1 FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'aya_payment_webhook_events'
        AND INDEX_NAME = 'uq_aya_pwe_event_id'
    ),
    'ALTER TABLE `aya_payment_webhook_events` DROP INDEX `uq_aya_pwe_event_id`',
    'DO 0'
  )
);
PREPARE stmt_pwe_drop_old_uq FROM @sql_pwe_drop_old_uq;
EXECUTE stmt_pwe_drop_old_uq;
DEALLOCATE PREPARE stmt_pwe_drop_old_uq;

SET @sql_pwe_add_new_uq := (
  SELECT IF(
    EXISTS(
      SELECT 1 FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'aya_payment_webhook_events'
        AND INDEX_NAME = 'uq_aya_pwe_school_provider_event'
    ),
    'DO 0',
    'ALTER TABLE `aya_payment_webhook_events` ADD UNIQUE KEY `uq_aya_pwe_school_provider_event` (`school_id`, `provider`, `event_id`)'
  )
);
PREPARE stmt_pwe_add_new_uq FROM @sql_pwe_add_new_uq;
EXECUTE stmt_pwe_add_new_uq;
DEALLOCATE PREPARE stmt_pwe_add_new_uq;

INSERT IGNORE INTO `schema_migrations` (`version`) VALUES ('014_aya_byo_payment_gateways');

SET SQL_MODE=@OLD_SQL_MODE;
