-- Wave 1 Daily Rhythm & Classroom Moderation tables (idempotent)
-- Adds real notice read/acknowledge receipts (B1-3) and doubt/session abuse reports (Bucket 2).

CREATE TABLE IF NOT EXISTS `aya_notice_receipts` (
  `receipt_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `notify_id` INT NOT NULL,
  `school_id` INT NOT NULL,
  `user_prime_id` INT NOT NULL,
  `is_read` TINYINT(1) NOT NULL DEFAULT 1,
  `is_acknowledged` TINYINT(1) NOT NULL DEFAULT 0,
  `read_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `acknowledged_at` DATETIME(6) NULL,
  PRIMARY KEY (`receipt_id`),
  UNIQUE KEY `uniq_notice_user_receipt` (`notify_id`, `user_prime_id`),
  KEY `idx_notice_receipt_school` (`school_id`, `notify_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `aya_abuse_reports` (
  `report_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `reporter_prime_id` INT NOT NULL,
  `target_type` VARCHAR(40) NOT NULL,
  `target_id` INT NOT NULL,
  `reason` VARCHAR(500) NOT NULL,
  `status` VARCHAR(24) NOT NULL DEFAULT 'open',
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`report_id`),
  KEY `idx_abuse_school_status` (`school_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
