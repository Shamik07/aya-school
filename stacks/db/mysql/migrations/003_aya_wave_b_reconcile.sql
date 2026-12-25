-- Migration: 003_aya_wave_b_reconcile.sql
-- Target: MySQL 8.4 LTS (utf8mb4 / utf8mb4_0900_ai_ci, strict SQL modes)
-- Idempotent migration creating the 8 missing Wave B tables referenced by
-- app/api/tools/cashFlow.php and app/api/tools/conversations.php.

SET NAMES utf8mb4;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- ---------------------------------------------------------------------------
-- 0. Resolve circular FK on enquiries <-> enquiry_users (like 001 bootstrap)
-- ---------------------------------------------------------------------------
ALTER TABLE `enquiries`
  MODIFY COLUMN `created_by_enquiry_user_id` INT NULL DEFAULT NULL,
  MODIFY COLUMN `closed_by_enquiry_user_id` INT NULL DEFAULT NULL;

-- ---------------------------------------------------------------------------
-- 1. Cash Flow Tables (app/api/tools/cashFlow.php)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `cash_flow_monthly` (
  `cash_flow_monthly_id` INT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `for_the_month_of` DATE NOT NULL,
  `date_created` DATETIME(6) NULL DEFAULT CURRENT_TIMESTAMP(6),
  `date_modified` DATETIME(6) NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`cash_flow_monthly_id`),
  UNIQUE KEY `uq_cash_flow_monthly_school_month` (`school_id`, `for_the_month_of`),
  KEY `idx_cash_flow_monthly_school` (`school_id`),
  CONSTRAINT `fk_cash_flow_monthly_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `cash_flow` (
  `cash_flow_id` INT NOT NULL AUTO_INCREMENT,
  `cash_flow_monthly_id` INT NOT NULL,
  `school_id` INT NULL DEFAULT NULL,
  `is_income` TINYINT(1) NOT NULL DEFAULT 0,
  `title` VARCHAR(255) NOT NULL,
  `type` VARCHAR(100) NOT NULL DEFAULT 'general',
  `amount` DOUBLE(15,2) NOT NULL DEFAULT 0.00,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_by_user_prime_id` INT NOT NULL,
  `created_by_user_account_id` INT NULL DEFAULT NULL,
  `created_by_user_sub_account_type` VARCHAR(45) NULL DEFAULT NULL,
  `date_created` DATETIME(6) NULL DEFAULT CURRENT_TIMESTAMP(6),
  `date_modified` DATETIME(6) NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`cash_flow_id`),
  KEY `idx_cash_flow_monthly` (`cash_flow_monthly_id`),
  KEY `idx_cash_flow_school` (`school_id`),
  KEY `idx_cash_flow_prime_user` (`created_by_user_prime_id`),
  CONSTRAINT `fk_cash_flow_monthly` FOREIGN KEY (`cash_flow_monthly_id`) REFERENCES `cash_flow_monthly` (`cash_flow_monthly_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_cash_flow_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_cash_flow_prime_user` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `cash_flow_fees` (
  `cash_flow_fee_id` INT NOT NULL AUTO_INCREMENT,
  `cash_flow_id` INT NOT NULL,
  `fee_student_id` INT NOT NULL,
  PRIMARY KEY (`cash_flow_fee_id`),
  KEY `idx_cash_flow_fees_cf` (`cash_flow_id`),
  KEY `idx_cash_flow_fees_fs` (`fee_student_id`),
  CONSTRAINT `fk_cash_flow_fees_cf` FOREIGN KEY (`cash_flow_id`) REFERENCES `cash_flow` (`cash_flow_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_cash_flow_fees_fs` FOREIGN KEY (`fee_student_id`) REFERENCES `fee_students` (`fee_student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `cash_flow_salaries` (
  `cash_flow_salary_id` INT NOT NULL AUTO_INCREMENT,
  `cash_flow_id` INT NOT NULL,
  `salary_id` INT NOT NULL,
  PRIMARY KEY (`cash_flow_salary_id`),
  KEY `idx_cash_flow_salaries_cf` (`cash_flow_id`),
  KEY `idx_cash_flow_salaries_sal` (`salary_id`),
  CONSTRAINT `fk_cash_flow_salaries_cf` FOREIGN KEY (`cash_flow_id`) REFERENCES `cash_flow` (`cash_flow_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_cash_flow_salaries_sal` FOREIGN KEY (`salary_id`) REFERENCES `salary` (`salary_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 2. Conversation Game Tables (app/api/tools/conversations.php)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `conversation_games` (
  `conversation_game_id` INT NOT NULL AUTO_INCREMENT,
  `school_id` INT NULL DEFAULT NULL,
  `title` VARCHAR(255) NOT NULL,
  `is_closed` TINYINT(1) NOT NULL DEFAULT 0,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_by_user_prime_id` INT NOT NULL,
  `created_by_user_account_id` INT NULL DEFAULT NULL,
  `created_by_user_sub_account_type` VARCHAR(45) NULL DEFAULT NULL,
  `date_created` DATETIME(6) NULL DEFAULT CURRENT_TIMESTAMP(6),
  `date_modified` DATETIME(6) NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`conversation_game_id`),
  KEY `idx_conversation_games_school` (`school_id`),
  KEY `idx_conversation_games_prime_user` (`created_by_user_prime_id`),
  CONSTRAINT `fk_conversation_games_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_conversation_games_prime_user` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `conversation_questions` (
  `conversation_question_id` INT NOT NULL AUTO_INCREMENT,
  `school_id` INT NULL DEFAULT NULL,
  `type` VARCHAR(100) NOT NULL,
  `word` VARCHAR(255) NOT NULL,
  `has_image` TINYINT(1) NOT NULL DEFAULT 0,
  `image_link` VARCHAR(500) NULL DEFAULT NULL,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `used_count` INT NOT NULL DEFAULT 0,
  `date_created` DATETIME(6) NULL DEFAULT CURRENT_TIMESTAMP(6),
  `date_modified` DATETIME(6) NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`conversation_question_id`),
  KEY `idx_conversation_questions_type` (`type`, `is_deleted`),
  KEY `idx_conversation_questions_school` (`school_id`),
  CONSTRAINT `fk_conversation_questions_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `conversation_players` (
  `conversation_player_id` INT NOT NULL AUTO_INCREMENT,
  `conversation_game_id` INT NOT NULL,
  `user_prime_id` INT NOT NULL,
  `user_account_id` INT NULL DEFAULT NULL,
  `user_sub_account_type` VARCHAR(45) NULL DEFAULT NULL,
  `points` INT NOT NULL DEFAULT 0,
  `is_creator` TINYINT(1) NOT NULL DEFAULT 0,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `date_created` DATETIME(6) NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`conversation_player_id`),
  KEY `idx_conversation_players_game` (`conversation_game_id`),
  KEY `idx_conversation_players_prime_user` (`user_prime_id`),
  CONSTRAINT `fk_conversation_players_game` FOREIGN KEY (`conversation_game_id`) REFERENCES `conversation_games` (`conversation_game_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_conversation_players_prime_user` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `conversation_words` (
  `conversation_word_id` INT NOT NULL AUTO_INCREMENT,
  `conversation_question_id` INT NOT NULL,
  `conversation_player_id` INT NOT NULL,
  `conversation_opponent_player_id` INT NOT NULL,
  `is_answered` TINYINT(1) NOT NULL DEFAULT 0,
  `is_pending` TINYINT(1) NOT NULL DEFAULT 0,
  PRIMARY KEY (`conversation_word_id`),
  KEY `idx_conversation_words_question` (`conversation_question_id`),
  KEY `idx_conversation_words_player` (`conversation_player_id`),
  KEY `idx_conversation_words_opponent` (`conversation_opponent_player_id`),
  CONSTRAINT `fk_conversation_words_question` FOREIGN KEY (`conversation_question_id`) REFERENCES `conversation_questions` (`conversation_question_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_conversation_words_player` FOREIGN KEY (`conversation_player_id`) REFERENCES `conversation_players` (`conversation_player_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_conversation_words_opponent` FOREIGN KEY (`conversation_opponent_player_id`) REFERENCES `conversation_players` (`conversation_player_id`) ON DELETE CASCADE ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Record migration
INSERT IGNORE INTO `schema_migrations` (`version`) VALUES ('003_aya_wave_b_reconcile');

SET SQL_MODE=@OLD_SQL_MODE;
