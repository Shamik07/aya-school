-- Self-host one-time login / device pairing tokens (short-lived, single-use).
CREATE TABLE IF NOT EXISTS `aya_pairing_tokens` (
  `pairing_id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `token_hash` CHAR(64) NOT NULL,
  `purpose` VARCHAR(32) NOT NULL DEFAULT 'self_device', -- 'self_device' | 'onboarding'
  `target_user_id` INT NOT NULL,
  `issued_by_user_id` INT NOT NULL,
  `target_school_id` INT NULL,
  `target_role` VARCHAR(45) NULL,
  `target_sub_role` VARCHAR(45) NULL,
  `target_student_id` INT NULL,
  `expires_at` DATETIME(6) NOT NULL,
  `consumed_at` DATETIME(6) NULL,
  `revoked_at` DATETIME(6) NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`pairing_id`),
  UNIQUE KEY `uq_aya_pairing_token_hash` (`token_hash`),
  KEY `idx_aya_pairing_target_user` (`target_user_id`, `expires_at`),
  KEY `idx_aya_pairing_issuer` (`issued_by_user_id`, `created_at`),
  CONSTRAINT `fk_aya_pairing_target_user` FOREIGN KEY (`target_user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_pairing_issuer_user` FOREIGN KEY (`issued_by_user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_pairing_school` FOREIGN KEY (`target_school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_pairing_student` FOREIGN KEY (`target_student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT IGNORE INTO `schema_migrations` (`version`) VALUES ('012_aya_pairing_tokens');
