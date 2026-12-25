-- Migration: 001_aya_v1_reconcile.sql
-- Target: MySQL 8.4 LTS (utf8mb4 / utf8mb4_0900_ai_ci, strict SQL modes)
-- Idempotent migration reconciling circular bootstrap FKs, 11 missing PHP tools tables,
-- authentication/session storage (users.password_hash + aya_sessions), and attendance uniqueness.

SET NAMES utf8mb4;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- ---------------------------------------------------------------------------
-- 0. Migration ledger
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `schema_migrations` (
  `version` VARCHAR(100) NOT NULL,
  `applied_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`version`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 1. Resolve 3-way circular bootstrap FKs (keep all FK constraints intact)
-- ---------------------------------------------------------------------------
ALTER TABLE `guest_schools`
  MODIFY COLUMN `created_by_user_prime_id` INT NULL DEFAULT NULL;

ALTER TABLE `prime_schools`
  MODIFY COLUMN `created_by_user_prime_id` INT NULL DEFAULT NULL;

ALTER TABLE `prime_users`
  MODIFY COLUMN `created_by_user_prime_id` INT NULL DEFAULT NULL;

-- ---------------------------------------------------------------------------
-- 2. Reconcile 11 missing tables referenced by stacks/backend/php/app/api/tools/
-- ---------------------------------------------------------------------------

-- 2.1 defaulters_list (tools/classes.php, tools/attendance.php)
CREATE TABLE IF NOT EXISTS `defaulters_list` (
  `defaulters_list_id` INT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `school_class_id` INT NOT NULL,
  `is_subject` TINYINT(1) NOT NULL DEFAULT 0,
  `subject_id` INT NULL DEFAULT NULL,
  `notification_sent` TINYINT(1) NOT NULL DEFAULT 0,
  `is_final` TINYINT(1) NOT NULL DEFAULT 0,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `date_created` DATETIME(6) NULL DEFAULT NULL,
  `date_modified` DATETIME(6) NULL DEFAULT NULL,
  PRIMARY KEY (`defaulters_list_id`),
  KEY `idx_defaulters_list_school` (`school_id`),
  KEY `idx_defaulters_list_class` (`school_class_id`),
  KEY `idx_defaulters_list_subject` (`subject_id`),
  CONSTRAINT `fk_defaulters_list_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_defaulters_list_class` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_defaulters_list_subject` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 2.2 defaulters_list_students (tools/classes.php, tools/attendance.php)
CREATE TABLE IF NOT EXISTS `defaulters_list_students` (
  `defaulters_list_student_id` INT NOT NULL AUTO_INCREMENT,
  `defaulters_list_id` INT NOT NULL,
  `school_id` INT NOT NULL,
  `student_id` INT NOT NULL,
  `total_lectures` INT NOT NULL DEFAULT 0,
  `lectures_attended` INT NOT NULL DEFAULT 0,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `date_created` DATETIME(6) NULL DEFAULT NULL,
  `date_modified` DATETIME(6) NULL DEFAULT NULL,
  PRIMARY KEY (`defaulters_list_student_id`),
  KEY `idx_defaulters_list_students_list` (`defaulters_list_id`),
  KEY `idx_defaulters_list_students_school` (`school_id`),
  KEY `idx_defaulters_list_students_student` (`student_id`),
  CONSTRAINT `fk_defaulters_list_students_list` FOREIGN KEY (`defaulters_list_id`) REFERENCES `defaulters_list` (`defaulters_list_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_defaulters_list_students_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_defaulters_list_students_student` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 2.3 client_notes (tools/user.php, tools/subscription.php)
CREATE TABLE IF NOT EXISTS `client_notes` (
  `client_note_id` INT NOT NULL AUTO_INCREMENT,
  `guest_school_id` INT NOT NULL,
  `title` VARCHAR(255) NULL DEFAULT NULL,
  `description` TEXT NULL,
  `is_reminder` TINYINT(1) NOT NULL DEFAULT 0,
  `reminder_date` DATETIME(6) NULL DEFAULT NULL,
  `reminder_sent` TINYINT(1) NOT NULL DEFAULT 0,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_by_user_prime_id` INT NULL DEFAULT NULL,
  `created_by_user_account_id` INT NULL DEFAULT NULL,
  `created_by_user_sub_account_type` VARCHAR(45) NULL DEFAULT NULL,
  `date_created` DATETIME(6) NULL DEFAULT NULL,
  `date_modified` DATETIME(6) NULL DEFAULT NULL,
  PRIMARY KEY (`client_note_id`),
  KEY `idx_client_notes_guest_school` (`guest_school_id`),
  KEY `idx_client_notes_prime_user` (`created_by_user_prime_id`),
  CONSTRAINT `fk_client_notes_guest_school` FOREIGN KEY (`guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_client_notes_prime_user` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 2.4 school_div_images (tools/division.php)
CREATE TABLE IF NOT EXISTS `school_div_images` (
  `school_div_image_id` INT NOT NULL AUTO_INCREMENT,
  `school_div_id` INT NOT NULL,
  `title` VARCHAR(255) NULL DEFAULT NULL,
  `image_link` VARCHAR(500) NULL DEFAULT NULL,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_by_user_prime_id` INT NULL DEFAULT NULL,
  `created_by_user_account_id` INT NULL DEFAULT NULL,
  `created_by_user_sub_account_type` VARCHAR(45) NULL DEFAULT NULL,
  `date_created` DATETIME(6) NULL DEFAULT NULL,
  `date_modified` DATETIME(6) NULL DEFAULT NULL,
  PRIMARY KEY (`school_div_image_id`),
  KEY `idx_school_div_images_div` (`school_div_id`),
  KEY `idx_school_div_images_prime_user` (`created_by_user_prime_id`),
  CONSTRAINT `fk_school_div_images_div` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_school_div_images_prime_user` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 2.5 student_goals (tools/student.php)
CREATE TABLE IF NOT EXISTS `student_goals` (
  `student_goal_id` INT NOT NULL AUTO_INCREMENT,
  `student_id` INT NOT NULL,
  `subject_student_id` INT NOT NULL,
  `target` INT NOT NULL DEFAULT 0,
  `predicted` INT NOT NULL DEFAULT 0,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `date_goal` DATETIME(6) NULL DEFAULT NULL,
  `date_created` DATETIME(6) NULL DEFAULT NULL,
  `date_modified` DATETIME(6) NULL DEFAULT NULL,
  PRIMARY KEY (`student_goal_id`),
  KEY `idx_student_goals_student` (`student_id`),
  KEY `idx_student_goals_subject_student` (`subject_student_id`),
  CONSTRAINT `fk_student_goals_student` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_student_goals_subject_student` FOREIGN KEY (`subject_student_id`) REFERENCES `subject_students` (`subject_student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 2.6 student_documents (tools/student.php)
CREATE TABLE IF NOT EXISTS `student_documents` (
  `student_document_id` INT NOT NULL AUTO_INCREMENT,
  `student_id` INT NOT NULL,
  `has_text` TINYINT(1) NOT NULL DEFAULT 0,
  `text` TEXT NULL,
  `has_image` TINYINT(1) NOT NULL DEFAULT 0,
  `image_link` VARCHAR(500) NULL DEFAULT NULL,
  `has_document` TINYINT(1) NOT NULL DEFAULT 0,
  `document_link` VARCHAR(500) NULL DEFAULT NULL,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `date_created` DATETIME(6) NULL DEFAULT NULL,
  `date_modified` DATETIME(6) NULL DEFAULT NULL,
  PRIMARY KEY (`student_document_id`),
  KEY `idx_student_documents_student` (`student_id`),
  CONSTRAINT `fk_student_documents_student` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 2.7 app_variables (tools/subscription.php)
CREATE TABLE IF NOT EXISTS `app_variables` (
  `app_variable_id` INT NOT NULL AUTO_INCREMENT,
  `app_current_version` INT NULL DEFAULT NULL,
  `app_minimum_version` INT NULL DEFAULT NULL,
  `upi_id` VARCHAR(255) NULL DEFAULT NULL,
  `gstin` VARCHAR(100) NULL DEFAULT NULL,
  `search_pending` TINYINT(1) NOT NULL DEFAULT 0,
  `next_token` VARCHAR(500) NULL DEFAULT NULL,
  `last_modified_user_id` INT NULL DEFAULT NULL,
  `last_modified_date` DATETIME(6) NULL DEFAULT NULL,
  PRIMARY KEY (`app_variable_id`),
  KEY `idx_app_variables_last_mod_user` (`last_modified_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 2.8 question_bank (tools/exam.php)
CREATE TABLE IF NOT EXISTS `question_bank` (
  `question_bank_id` INT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `subject_id` INT NOT NULL,
  `chapter_id` INT NOT NULL,
  `is_public` TINYINT(1) NOT NULL DEFAULT 0,
  `used_count` INT NOT NULL DEFAULT 0,
  `difficulty` INT NOT NULL DEFAULT 1,
  `time_needed` INT NOT NULL DEFAULT 0,
  `question_has_text` TINYINT(1) NOT NULL DEFAULT 0,
  `question_text` TEXT NULL,
  `answer_has_text` TINYINT(1) NOT NULL DEFAULT 0,
  `answer_text` TEXT NULL,
  `question_has_image` TINYINT(1) NOT NULL DEFAULT 0,
  `question_image_link` VARCHAR(500) NULL DEFAULT NULL,
  `answer_has_image` TINYINT(1) NOT NULL DEFAULT 0,
  `answer_image_link` VARCHAR(500) NULL DEFAULT NULL,
  `is_multiple_choice` TINYINT(1) NOT NULL DEFAULT 0,
  `has_choice_one` TINYINT(1) NOT NULL DEFAULT 0,
  `has_choice_two` TINYINT(1) NOT NULL DEFAULT 0,
  `has_choice_three` TINYINT(1) NOT NULL DEFAULT 0,
  `has_choice_four` TINYINT(1) NOT NULL DEFAULT 0,
  `choice_one_text` TEXT NULL,
  `choice_two_text` TEXT NULL,
  `choice_three_text` TEXT NULL,
  `choice_four_text` TEXT NULL,
  `choice_one_is_answer` TINYINT(1) NOT NULL DEFAULT 0,
  `choice_two_is_answer` TINYINT(1) NOT NULL DEFAULT 0,
  `choice_three_is_answer` TINYINT(1) NOT NULL DEFAULT 0,
  `choice_four_is_answer` TINYINT(1) NOT NULL DEFAULT 0,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_by_user_prime_id` INT NULL DEFAULT NULL,
  `created_by_user_account_id` INT NULL DEFAULT NULL,
  `created_by_user_account_type` VARCHAR(45) NULL DEFAULT NULL,
  `date_created` DATETIME(6) NULL DEFAULT NULL,
  `date_modified` DATETIME(6) NULL DEFAULT NULL,
  PRIMARY KEY (`question_bank_id`),
  KEY `idx_question_bank_school` (`school_id`),
  KEY `idx_question_bank_subject` (`subject_id`),
  KEY `idx_question_bank_chapter` (`chapter_id`),
  KEY `idx_question_bank_prime_user` (`created_by_user_prime_id`),
  CONSTRAINT `fk_question_bank_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_question_bank_subject` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_question_bank_chapter` FOREIGN KEY (`chapter_id`) REFERENCES `chapters` (`chapter_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_question_bank_prime_user` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 2.9 question_paper (tools/exam.php)
CREATE TABLE IF NOT EXISTS `question_paper` (
  `question_paper_id` INT NOT NULL AUTO_INCREMENT,
  `exam_id` INT NULL DEFAULT NULL,
  `exam_practice_id` INT NULL DEFAULT NULL,
  `is_practice_exam` TINYINT(1) NOT NULL DEFAULT 0,
  `use_outside_questions` TINYINT(1) NOT NULL DEFAULT 0,
  `question_download_link` VARCHAR(500) NULL DEFAULT NULL,
  `solution_download_link` VARCHAR(500) NULL DEFAULT NULL,
  `is_final` TINYINT(1) NOT NULL DEFAULT 0,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_by_user_prime_id` INT NULL DEFAULT NULL,
  `created_by_user_account_id` INT NULL DEFAULT NULL,
  `created_by_user_account_type` VARCHAR(45) NULL DEFAULT NULL,
  `date_created` DATETIME(6) NULL DEFAULT NULL,
  `date_modified` DATETIME(6) NULL DEFAULT NULL,
  PRIMARY KEY (`question_paper_id`),
  KEY `idx_question_paper_exam` (`exam_id`),
  KEY `idx_question_paper_exam_practice` (`exam_practice_id`),
  KEY `idx_question_paper_prime_user` (`created_by_user_prime_id`),
  CONSTRAINT `fk_question_paper_exam` FOREIGN KEY (`exam_id`) REFERENCES `exam` (`exam_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_question_paper_exam_practice` FOREIGN KEY (`exam_practice_id`) REFERENCES `exam_practice` (`exam_practice_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_question_paper_prime_user` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 2.10 question_paper_sections (tools/exam.php)
CREATE TABLE IF NOT EXISTS `question_paper_sections` (
  `question_paper_section_id` INT NOT NULL AUTO_INCREMENT,
  `question_paper_id` INT NOT NULL,
  `min_difficulty` INT NOT NULL DEFAULT 1,
  `max_difficulty` INT NOT NULL DEFAULT 10,
  `number` INT NOT NULL DEFAULT 1,
  `has_multiple_choice` TINYINT(1) NOT NULL DEFAULT 0,
  `marks` INT NOT NULL DEFAULT 0,
  `time_needed` INT NOT NULL DEFAULT 0,
  `number_of_questions` INT NOT NULL DEFAULT 0,
  `error_message` VARCHAR(500) NULL DEFAULT NULL,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `date_created` DATETIME(6) NULL DEFAULT NULL,
  `date_modified` DATETIME(6) NULL DEFAULT NULL,
  PRIMARY KEY (`question_paper_section_id`),
  KEY `idx_qp_sections_paper` (`question_paper_id`),
  CONSTRAINT `fk_qp_sections_paper` FOREIGN KEY (`question_paper_id`) REFERENCES `question_paper` (`question_paper_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 2.11 question_paper_questions (tools/exam.php)
CREATE TABLE IF NOT EXISTS `question_paper_questions` (
  `question_paper_question_id` INT NOT NULL AUTO_INCREMENT,
  `question_bank_id` INT NOT NULL,
  `question_paper_id` INT NOT NULL,
  `question_paper_section_id` INT NOT NULL,
  `marks` INT NOT NULL DEFAULT 0,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `date_created` DATETIME(6) NULL DEFAULT NULL,
  `date_modified` DATETIME(6) NULL DEFAULT NULL,
  PRIMARY KEY (`question_paper_question_id`),
  KEY `idx_qp_questions_bank` (`question_bank_id`),
  KEY `idx_qp_questions_paper` (`question_paper_id`),
  KEY `idx_qp_questions_section` (`question_paper_section_id`),
  CONSTRAINT `fk_qp_questions_bank` FOREIGN KEY (`question_bank_id`) REFERENCES `question_bank` (`question_bank_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_qp_questions_paper` FOREIGN KEY (`question_paper_id`) REFERENCES `question_paper` (`question_paper_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_qp_questions_section` FOREIGN KEY (`question_paper_section_id`) REFERENCES `question_paper_sections` (`question_paper_section_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 3. Auth & Session Hardening (SPEC.md §3.5)
-- ---------------------------------------------------------------------------
SET @sql_add_pw := (
  SELECT IF(
    EXISTS(
      SELECT 1 FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'users' AND COLUMN_NAME = 'password_hash'
    ),
    'DO 0',
    'ALTER TABLE `users` ADD COLUMN `password_hash` VARCHAR(255) NULL DEFAULT NULL AFTER `private_api_token`'
  )
);
PREPARE stmt_pw FROM @sql_add_pw;
EXECUTE stmt_pw;
DEALLOCATE PREPARE stmt_pw;

CREATE TABLE IF NOT EXISTS `aya_sessions` (
  `session_id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` INT NOT NULL,
  `token_hash` CHAR(64) NOT NULL,
  `active_school_id` INT NULL DEFAULT NULL,
  `active_prime_id` INT NULL DEFAULT NULL,
  `active_role` VARCHAR(45) NULL DEFAULT NULL,
  `active_student_id` INT NULL DEFAULT NULL,
  `expires_at` DATETIME(6) NOT NULL,
  `revoked_at` DATETIME(6) NULL DEFAULT NULL,
  `created_at` DATETIME(6) NOT NULL,
  `last_seen_at` DATETIME(6) NOT NULL,
  PRIMARY KEY (`session_id`),
  UNIQUE KEY `uq_aya_sessions_token_hash` (`token_hash`),
  KEY `idx_aya_sessions_user_id` (`user_id`),
  KEY `idx_aya_sessions_expires_at` (`expires_at`),
  CONSTRAINT `fk_aya_sessions_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_sessions_school` FOREIGN KEY (`active_school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_sessions_prime_user` FOREIGN KEY (`active_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_sessions_student` FOREIGN KEY (`active_student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 4. Attendance Schema Hardening & Idempotent Upsert Keys (SPEC.md §3.6(8))
-- ---------------------------------------------------------------------------
ALTER TABLE `attendance_daily_student_list`
  MODIFY COLUMN `class_teacher_id` INT NULL DEFAULT NULL;

SET @sql_uq1 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'attendance_daily' AND INDEX_NAME = 'uq_att_daily_school_div_tt'),
    'DO 0',
    'ALTER TABLE `attendance_daily` ADD UNIQUE KEY `uq_att_daily_school_div_tt` (`school_id`, `school_div_id`, `timetable_id`)'
  )
);
PREPARE stmt_uq1 FROM @sql_uq1;
EXECUTE stmt_uq1;
DEALLOCATE PREPARE stmt_uq1;

SET @sql_uq2 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'attendance_daily_student_list' AND INDEX_NAME = 'uq_att_daily_student'),
    'DO 0',
    'ALTER TABLE `attendance_daily_student_list` ADD UNIQUE KEY `uq_att_daily_student` (`attendance_daily_id`, `student_id`)'
  )
);
PREPARE stmt_uq2 FROM @sql_uq2;
EXECUTE stmt_uq2;
DEALLOCATE PREPARE stmt_uq2;

SET @sql_uq3 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'attendance_period' AND INDEX_NAME = 'uq_att_period_school_tt'),
    'DO 0',
    'ALTER TABLE `attendance_period` ADD UNIQUE KEY `uq_att_period_school_tt` (`school_id`, `timetable_daily_id`)'
  )
);
PREPARE stmt_uq3 FROM @sql_uq3;
EXECUTE stmt_uq3;
DEALLOCATE PREPARE stmt_uq3;

SET @sql_uq4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'attendance_period_student_list' AND INDEX_NAME = 'uq_att_period_student'),
    'DO 0',
    'ALTER TABLE `attendance_period_student_list` ADD UNIQUE KEY `uq_att_period_student` (`attendance_period_id`, `student_id`)'
  )
);
PREPARE stmt_uq4 FROM @sql_uq4;
EXECUTE stmt_uq4;
DEALLOCATE PREPARE stmt_uq4;

-- Record migration
INSERT IGNORE INTO `schema_migrations` (`version`) VALUES ('001_aya_v1_reconcile');

SET SQL_MODE=@OLD_SQL_MODE;
