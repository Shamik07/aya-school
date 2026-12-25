-- Migration: 005_aya_stage2_learning_exams_evals.sql
-- Target: MySQL 8.4 LTS (InnoDB, utf8mb4 / utf8mb4_0900_ai_ci, strict SQL modes)
-- Idempotent Stage 2 schema expansion for Interactive Quiz Decks & Attempts (S2.1),
-- Video Lectures + Timestamped Pop-Quizzes (S2.2), Flashcards & Favorites (S2.3),
-- Playable Conversation Games (S2.4), 4-Tab Digital Library Kids OS Flags (S2.5),
-- LiveKit Classrooms + Multi-Page Lesson Planner (S2.6), 3-Tier Exam Center +
-- Question Bank & Question/Solution Paper PDF Builder (S2.7), Handwritten Answer-Sheet
-- Red-Pen Canvas Grader (S2.8), Assignment Grading + 5-Level Smile-Rating Feedback (S2.9),
-- and 360-Degree 5-Dimension Evaluations (S2.10).

SET NAMES utf8mb4;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- ---------------------------------------------------------------------------
-- 1. S2.1 Interactive Quiz Engine (aya_quizzes, quiz_database extensions, aya_quiz_attempts)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `aya_quizzes` (
  `quiz_id` INT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `subject_id` INT NOT NULL,
  `chapter_id` INT NOT NULL,
  `school_div_id` INT NULL DEFAULT NULL,
  `title` VARCHAR(255) NOT NULL,
  `description` VARCHAR(500) NULL DEFAULT NULL,
  `time_limit_seconds` INT NOT NULL DEFAULT 120,
  `total_points` INT NOT NULL DEFAULT 0,
  `is_published` TINYINT(1) NOT NULL DEFAULT 1,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_by_prime_id` INT NOT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`quiz_id`),
  KEY `idx_aya_quizzes_school_subj` (`school_id`, `subject_id`, `chapter_id`, `is_deleted`),
  KEY `idx_aya_quizzes_subject` (`subject_id`),
  KEY `idx_aya_quizzes_chapter` (`chapter_id`),
  KEY `idx_aya_quizzes_div` (`school_div_id`),
  KEY `idx_aya_quizzes_creator` (`created_by_prime_id`),
  CONSTRAINT `fk_aya_quizzes_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_quizzes_subject` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_quizzes_chapter` FOREIGN KEY (`chapter_id`) REFERENCES `chapters` (`chapter_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_quizzes_div` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_quizzes_creator` FOREIGN KEY (`created_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

ALTER TABLE `quiz_database`
  MODIFY COLUMN `question` VARCHAR(500) NULL DEFAULT NULL,
  MODIFY COLUMN `created_by_main_id` INT NULL DEFAULT NULL;

SET @sql_qd_quiz_id := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'quiz_database' AND COLUMN_NAME = 'quiz_id'),
    'DO 0',
    'ALTER TABLE `quiz_database` ADD COLUMN `quiz_id` INT NULL DEFAULT NULL AFTER `quiz_database_id`'
  )
);
PREPARE stmt_qd_quiz_id FROM @sql_qd_quiz_id;
EXECUTE stmt_qd_quiz_id;
DEALLOCATE PREPARE stmt_qd_quiz_id;

SET @sql_qd_school_id := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'quiz_database' AND COLUMN_NAME = 'school_id'),
    'DO 0',
    'ALTER TABLE `quiz_database` ADD COLUMN `school_id` INT NULL DEFAULT NULL AFTER `quiz_id`'
  )
);
PREPARE stmt_qd_school_id FROM @sql_qd_school_id;
EXECUTE stmt_qd_school_id;
DEALLOCATE PREPARE stmt_qd_school_id;

SET @sql_qd_time_limit := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'quiz_database' AND COLUMN_NAME = 'time_limit_seconds'),
    'DO 0',
    'ALTER TABLE `quiz_database` ADD COLUMN `time_limit_seconds` INT NOT NULL DEFAULT 30 AFTER `difficulty`'
  )
);
PREPARE stmt_qd_time_limit FROM @sql_qd_time_limit;
EXECUTE stmt_qd_time_limit;
DEALLOCATE PREPARE stmt_qd_time_limit;

SET @sql_qd_points := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'quiz_database' AND COLUMN_NAME = 'points'),
    'DO 0',
    'ALTER TABLE `quiz_database` ADD COLUMN `points` INT NOT NULL DEFAULT 10 AFTER `time_limit_seconds`'
  )
);
PREPARE stmt_qd_points FROM @sql_qd_points;
EXECUTE stmt_qd_points;
DEALLOCATE PREPARE stmt_qd_points;

SET @sql_qd_explanation := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'quiz_database' AND COLUMN_NAME = 'explanation'),
    'DO 0',
    'ALTER TABLE `quiz_database` ADD COLUMN `explanation` VARCHAR(500) NULL DEFAULT NULL AFTER `points`'
  )
);
PREPARE stmt_qd_explanation FROM @sql_qd_explanation;
EXECUTE stmt_qd_explanation;
DEALLOCATE PREPARE stmt_qd_explanation;

SET @sql_qd_prime := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'quiz_database' AND COLUMN_NAME = 'created_by_prime_id'),
    'DO 0',
    'ALTER TABLE `quiz_database` ADD COLUMN `created_by_prime_id` INT NULL DEFAULT NULL AFTER `created_by_main_id`'
  )
);
PREPARE stmt_qd_prime FROM @sql_qd_prime;
EXECUTE stmt_qd_prime;
DEALLOCATE PREPARE stmt_qd_prime;

SET @sql_fk_qd_quiz := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA = DATABASE() AND TABLE_NAME = 'quiz_database' AND CONSTRAINT_NAME = 'fk_quiz_database_aya_quiz'),
    'DO 0',
    'ALTER TABLE `quiz_database` ADD KEY `idx_qd_quiz_id` (`quiz_id`), ADD CONSTRAINT `fk_quiz_database_aya_quiz` FOREIGN KEY (`quiz_id`) REFERENCES `aya_quizzes` (`quiz_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_fk_qd_quiz FROM @sql_fk_qd_quiz;
EXECUTE stmt_fk_qd_quiz;
DEALLOCATE PREPARE stmt_fk_qd_quiz;

CREATE TABLE IF NOT EXISTS `aya_quiz_attempts` (
  `attempt_id` BIGINT NOT NULL AUTO_INCREMENT,
  `quiz_id` INT NULL DEFAULT NULL,
  `school_id` INT NOT NULL,
  `student_id` INT NULL DEFAULT NULL,
  `user_prime_id` INT NOT NULL,
  `score_points` INT NOT NULL DEFAULT 0,
  `max_points` INT NOT NULL DEFAULT 0,
  `correct_count` INT NOT NULL DEFAULT 0,
  `total_questions` INT NOT NULL DEFAULT 0,
  `duration_seconds` INT NOT NULL DEFAULT 0,
  `answers_json` JSON NOT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`attempt_id`),
  KEY `idx_aya_qa_quiz_user` (`quiz_id`, `user_prime_id`, `created_at`),
  KEY `idx_aya_qa_school_student` (`school_id`, `student_id`, `created_at`),
  KEY `idx_aya_qa_student` (`student_id`),
  KEY `idx_aya_qa_prime` (`user_prime_id`),
  CONSTRAINT `fk_aya_qa_quiz` FOREIGN KEY (`quiz_id`) REFERENCES `aya_quizzes` (`quiz_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_qa_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_qa_student` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_qa_prime` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE CASCADE ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 2. S2.2 Video Lectures + Timestamped Pop-Quizzes
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `aya_video_lectures` (
  `video_lecture_id` INT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `subject_id` INT NOT NULL,
  `chapter_id` INT NOT NULL,
  `school_div_id` INT NULL DEFAULT NULL,
  `teacher_id` INT NOT NULL,
  `title` VARCHAR(255) NOT NULL,
  `description` TEXT NULL,
  `source_type` ENUM('youtube','dms') NOT NULL DEFAULT 'youtube',
  `youtube_video_id` VARCHAR(64) NULL DEFAULT NULL,
  `document_id` BIGINT NULL DEFAULT NULL,
  `video_url` VARCHAR(500) NULL DEFAULT NULL,
  `duration_seconds` INT NOT NULL DEFAULT 300,
  `is_published` TINYINT(1) NOT NULL DEFAULT 1,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_by_prime_id` INT NOT NULL,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`video_lecture_id`),
  KEY `idx_aya_vl_school_subj` (`school_id`, `subject_id`, `chapter_id`, `is_deleted`),
  KEY `idx_aya_vl_subject` (`subject_id`),
  KEY `idx_aya_vl_chapter` (`chapter_id`),
  KEY `idx_aya_vl_div` (`school_div_id`),
  KEY `idx_aya_vl_teacher` (`teacher_id`),
  KEY `idx_aya_vl_doc` (`document_id`),
  KEY `idx_aya_vl_creator` (`created_by_prime_id`),
  CONSTRAINT `fk_aya_vl_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_vl_subject` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_vl_chapter` FOREIGN KEY (`chapter_id`) REFERENCES `chapters` (`chapter_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_vl_div` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_vl_teacher` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_vl_doc` FOREIGN KEY (`document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_vl_creator` FOREIGN KEY (`created_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `aya_video_pop_quizzes` (
  `pop_quiz_id` INT NOT NULL AUTO_INCREMENT,
  `video_lecture_id` INT NOT NULL,
  `checkpoint_seconds` INT NOT NULL,
  `question` VARCHAR(500) NOT NULL,
  `option_a` VARCHAR(255) NOT NULL,
  `option_b` VARCHAR(255) NOT NULL,
  `option_c` VARCHAR(255) NOT NULL,
  `option_d` VARCHAR(255) NOT NULL,
  `correct_option` ENUM('a','b','c','d') NOT NULL,
  `explanation` VARCHAR(500) NULL DEFAULT NULL,
  `points` INT NOT NULL DEFAULT 10,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`pop_quiz_id`),
  KEY `idx_aya_vpq_lecture_time` (`video_lecture_id`, `checkpoint_seconds`, `is_deleted`),
  CONSTRAINT `fk_aya_vpq_lecture` FOREIGN KEY (`video_lecture_id`) REFERENCES `aya_video_lectures` (`video_lecture_id`) ON DELETE CASCADE ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `aya_video_pop_quiz_attempts` (
  `attempt_id` BIGINT NOT NULL AUTO_INCREMENT,
  `video_lecture_id` INT NOT NULL,
  `pop_quiz_id` INT NOT NULL,
  `school_id` INT NOT NULL,
  `student_id` INT NULL DEFAULT NULL,
  `user_prime_id` INT NOT NULL,
  `selected_option` ENUM('a','b','c','d') NOT NULL,
  `is_correct` TINYINT(1) NOT NULL DEFAULT 0,
  `points_awarded` INT NOT NULL DEFAULT 0,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`attempt_id`),
  UNIQUE KEY `uq_aya_vpqa_quiz_user` (`pop_quiz_id`, `user_prime_id`),
  KEY `idx_aya_vpqa_lecture` (`video_lecture_id`),
  KEY `idx_aya_vpqa_school_points` (`school_id`, `points_awarded`),
  KEY `idx_aya_vpqa_student` (`student_id`),
  KEY `idx_aya_vpqa_prime` (`user_prime_id`),
  CONSTRAINT `fk_aya_vpqa_lecture` FOREIGN KEY (`video_lecture_id`) REFERENCES `aya_video_lectures` (`video_lecture_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_vpqa_quiz` FOREIGN KEY (`pop_quiz_id`) REFERENCES `aya_video_pop_quizzes` (`pop_quiz_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_vpqa_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_vpqa_student` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_vpqa_prime` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE CASCADE ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 3. S2.3 3D Flip-Card Flashcards & Favorites (review + review_favorites)
-- ---------------------------------------------------------------------------
SET @sql_rev_school := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'review' AND COLUMN_NAME = 'school_id'),
    'DO 0',
    'ALTER TABLE `review` ADD COLUMN `school_id` INT NULL DEFAULT NULL AFTER `review_id`'
  )
);
PREPARE stmt_rev_school FROM @sql_rev_school;
EXECUTE stmt_rev_school;
DEALLOCATE PREPARE stmt_rev_school;

SET @sql_rev_hint := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'review' AND COLUMN_NAME = 'hint'),
    'DO 0',
    'ALTER TABLE `review` ADD COLUMN `hint` VARCHAR(500) NULL DEFAULT NULL AFTER `answer_text`'
  )
);
PREPARE stmt_rev_hint FROM @sql_rev_hint;
EXECUTE stmt_rev_hint;
DEALLOCATE PREPARE stmt_rev_hint;

ALTER TABLE `review_favorites`
  MODIFY COLUMN `user_sub_account_type` VARCHAR(45) NULL DEFAULT NULL;

-- ---------------------------------------------------------------------------
-- 4. S2.4 Playable Conversation Games (conversation_questions, conversation_words)
-- ---------------------------------------------------------------------------
SET @sql_cq_hint := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'conversation_questions' AND COLUMN_NAME = 'hint'),
    'DO 0',
    'ALTER TABLE `conversation_questions` ADD COLUMN `hint` VARCHAR(255) NULL DEFAULT NULL AFTER `word`'
  )
);
PREPARE stmt_cq_hint FROM @sql_cq_hint;
EXECUTE stmt_cq_hint;
DEALLOCATE PREPARE stmt_cq_hint;

SET @sql_cq_subj := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'conversation_questions' AND COLUMN_NAME = 'subject_id'),
    'DO 0',
    'ALTER TABLE `conversation_questions` ADD COLUMN `subject_id` INT NULL DEFAULT NULL AFTER `school_id`'
  )
);
PREPARE stmt_cq_subj FROM @sql_cq_subj;
EXECUTE stmt_cq_subj;
DEALLOCATE PREPARE stmt_cq_subj;

SET @sql_cq_chap := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'conversation_questions' AND COLUMN_NAME = 'chapter_id'),
    'DO 0',
    'ALTER TABLE `conversation_questions` ADD COLUMN `chapter_id` INT NULL DEFAULT NULL AFTER `subject_id`'
  )
);
PREPARE stmt_cq_chap FROM @sql_cq_chap;
EXECUTE stmt_cq_chap;
DEALLOCATE PREPARE stmt_cq_chap;

SET @sql_cw_resp := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'conversation_words' AND COLUMN_NAME = 'response_text'),
    'DO 0',
    'ALTER TABLE `conversation_words` ADD COLUMN `response_text` VARCHAR(500) NULL DEFAULT NULL AFTER `is_pending`'
  )
);
PREPARE stmt_cw_resp FROM @sql_cw_resp;
EXECUTE stmt_cw_resp;
DEALLOCATE PREPARE stmt_cw_resp;

SET @sql_cw_pts := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'conversation_words' AND COLUMN_NAME = 'points_awarded'),
    'DO 0',
    'ALTER TABLE `conversation_words` ADD COLUMN `points_awarded` INT NOT NULL DEFAULT 0 AFTER `response_text`'
  )
);
PREPARE stmt_cw_pts FROM @sql_cw_pts;
EXECUTE stmt_cw_pts;
DEALLOCATE PREPARE stmt_cw_pts;

SET @sql_cw_played := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'conversation_words' AND COLUMN_NAME = 'played_at'),
    'DO 0',
    'ALTER TABLE `conversation_words` ADD COLUMN `played_at` DATETIME(6) NULL DEFAULT NULL AFTER `points_awarded`'
  )
);
PREPARE stmt_cw_played FROM @sql_cw_played;
EXECUTE stmt_cw_played;
DEALLOCATE PREPARE stmt_cw_played;

-- ---------------------------------------------------------------------------
-- 5. S2.5 4-Tab Digital Library & Junior Kids OS Flags
-- ---------------------------------------------------------------------------
SET @sql_lb_kf := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'library_books' AND COLUMN_NAME = 'kid_friendly'),
    'DO 0',
    'ALTER TABLE `library_books` ADD COLUMN `kid_friendly` TINYINT(1) NOT NULL DEFAULT 1 AFTER `is_public`, ADD COLUMN `document_id` BIGINT NULL DEFAULT NULL AFTER `book_link`'
  )
);
PREPARE stmt_lb_kf FROM @sql_lb_kf;
EXECUTE stmt_lb_kf;
DEALLOCATE PREPARE stmt_lb_kf;

SET @sql_lv_kf := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'library_videos' AND COLUMN_NAME = 'kid_friendly'),
    'DO 0',
    'ALTER TABLE `library_videos` ADD COLUMN `kid_friendly` TINYINT(1) NOT NULL DEFAULT 1 AFTER `is_public`, ADD COLUMN `document_id` BIGINT NULL DEFAULT NULL AFTER `video_link`'
  )
);
PREPARE stmt_lv_kf FROM @sql_lv_kf;
EXECUTE stmt_lv_kf;
DEALLOCATE PREPARE stmt_lv_kf;

SET @sql_la_kf := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'library_apps' AND COLUMN_NAME = 'kid_friendly'),
    'DO 0',
    'ALTER TABLE `library_apps` ADD COLUMN `kid_friendly` TINYINT(1) NOT NULL DEFAULT 1 AFTER `is_public`, ADD COLUMN `document_id` BIGINT NULL DEFAULT NULL AFTER `app_link`'
  )
);
PREPARE stmt_la_kf FROM @sql_la_kf;
EXECUTE stmt_la_kf;
DEALLOCATE PREPARE stmt_la_kf;

SET @sql_lg_kf := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'library_games' AND COLUMN_NAME = 'kid_friendly'),
    'DO 0',
    'ALTER TABLE `library_games` ADD COLUMN `kid_friendly` TINYINT(1) NOT NULL DEFAULT 1 AFTER `is_public`, ADD COLUMN `document_id` BIGINT NULL DEFAULT NULL AFTER `game_link`'
  )
);
PREPARE stmt_lg_kf FROM @sql_lg_kf;
EXECUTE stmt_lg_kf;
DEALLOCATE PREPARE stmt_lg_kf;

-- ---------------------------------------------------------------------------
-- 6. S2.6 LiveKit Classrooms & Multi-Page Lesson Planner
-- ---------------------------------------------------------------------------
SET @sql_ses_mp := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'session' AND COLUMN_NAME = 'meeting_provider'),
    'DO 0',
    'ALTER TABLE `session` ADD COLUMN `meeting_provider` ENUM(''livekit'',''external_meet'',''external_zoom'',''external_jitsi'') NOT NULL DEFAULT ''livekit'' AFTER `session_chat_room`, ADD COLUMN `external_meeting_url` VARCHAR(500) NULL DEFAULT NULL AFTER `meeting_provider`, ADD COLUMN `livekit_room_name` VARCHAR(160) NULL DEFAULT NULL AFTER `external_meeting_url`, ADD COLUMN `is_live` TINYINT(1) NOT NULL DEFAULT 0 AFTER `livekit_room_name`'
  )
);
PREPARE stmt_ses_mp FROM @sql_ses_mp;
EXECUTE stmt_ses_mp;
DEALLOCATE PREPARE stmt_ses_mp;

ALTER TABLE `lesson_plan_pages`
  MODIFY COLUMN `text` TEXT NULL;

SET @sql_lpp_num := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'lesson_plan_pages' AND COLUMN_NAME = 'page_number'),
    'DO 0',
    'ALTER TABLE `lesson_plan_pages` ADD COLUMN `page_number` INT NOT NULL DEFAULT 1 AFTER `lesson_plan_id`, ADD COLUMN `page_title` VARCHAR(255) NULL DEFAULT NULL AFTER `page_number`, ADD COLUMN `document_id` BIGINT NULL DEFAULT NULL AFTER `image_link`'
  )
);
PREPARE stmt_lpp_num FROM @sql_lpp_num;
EXECUTE stmt_lpp_num;
DEALLOCATE PREPARE stmt_lpp_num;

-- ---------------------------------------------------------------------------
-- 7. S2.7 3-Tier Exam Center, Question Bank & Question/Solution Paper Builder
-- ---------------------------------------------------------------------------
ALTER TABLE `exam_practice`
  MODIFY COLUMN `created_by_student_id` INT NULL DEFAULT NULL;

SET @sql_ep_school := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'exam_practice' AND COLUMN_NAME = 'school_id'),
    'DO 0',
    'ALTER TABLE `exam_practice` ADD COLUMN `school_id` INT NULL DEFAULT NULL AFTER `exam_practice_id`, ADD COLUMN `school_div_id` INT NULL DEFAULT NULL AFTER `school_id`, ADD COLUMN `title` VARCHAR(255) NULL DEFAULT NULL AFTER `subject_id`, ADD COLUMN `description` VARCHAR(500) NULL DEFAULT NULL AFTER `title`'
  )
);
PREPARE stmt_ep_school FROM @sql_ep_school;
EXECUTE stmt_ep_school;
DEALLOCATE PREPARE stmt_ep_school;

SET @sql_qb_marks := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'question_bank' AND COLUMN_NAME = 'marks'),
    'DO 0',
    'ALTER TABLE `question_bank` ADD COLUMN `marks` INT NOT NULL DEFAULT 2 AFTER `difficulty`'
  )
);
PREPARE stmt_qb_marks FROM @sql_qb_marks;
EXECUTE stmt_qb_marks;
DEALLOCATE PREPARE stmt_qb_marks;

SET @sql_qp_meta := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'question_paper' AND COLUMN_NAME = 'school_id'),
    'DO 0',
    'ALTER TABLE `question_paper` ADD COLUMN `school_id` INT NULL DEFAULT NULL AFTER `question_paper_id`, ADD COLUMN `subject_id` INT NULL DEFAULT NULL AFTER `school_id`, ADD COLUMN `title` VARCHAR(255) NULL DEFAULT NULL AFTER `subject_id`, ADD COLUMN `instructions` TEXT NULL AFTER `title`, ADD COLUMN `duration_minutes` INT NOT NULL DEFAULT 60 AFTER `instructions`, ADD COLUMN `total_marks` INT NOT NULL DEFAULT 0 AFTER `duration_minutes`, ADD COLUMN `question_pdf_document_id` BIGINT NULL DEFAULT NULL AFTER `question_download_link`, ADD COLUMN `solution_pdf_document_id` BIGINT NULL DEFAULT NULL AFTER `solution_download_link`'
  )
);
PREPARE stmt_qp_meta FROM @sql_qp_meta;
EXECUTE stmt_qp_meta;
DEALLOCATE PREPARE stmt_qp_meta;

SET @sql_qps_title := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'question_paper_sections' AND COLUMN_NAME = 'title'),
    'DO 0',
    'ALTER TABLE `question_paper_sections` ADD COLUMN `title` VARCHAR(255) NULL DEFAULT NULL AFTER `number`, ADD COLUMN `instructions` VARCHAR(500) NULL DEFAULT NULL AFTER `title`'
  )
);
PREPARE stmt_qps_title FROM @sql_qps_title;
EXECUTE stmt_qps_title;
DEALLOCATE PREPARE stmt_qps_title;

-- ---------------------------------------------------------------------------
-- 8. S2.8 Handwritten Answer-Sheet Submission & Red-Pen Canvas Grader
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `aya_exam_submissions` (
  `submission_id` BIGINT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `exam_id` INT NOT NULL,
  `student_id` INT NOT NULL,
  `status` ENUM('submitted','graded','returned') NOT NULL DEFAULT 'submitted',
  `sheet_document_ids_json` JSON NOT NULL,
  `primary_document_id` BIGINT NULL DEFAULT NULL,
  `annotated_document_id` BIGINT NULL DEFAULT NULL,
  `annotations_json` JSON NULL,
  `marks_obtained` DECIMAL(6,2) NULL DEFAULT NULL,
  `max_marks` DECIMAL(6,2) NOT NULL DEFAULT 100.00,
  `teacher_remarks` VARCHAR(500) NULL DEFAULT NULL,
  `submitted_by_prime_id` INT NOT NULL,
  `graded_by_prime_id` INT NULL DEFAULT NULL,
  `submitted_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `graded_at` DATETIME(6) NULL DEFAULT NULL,
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`submission_id`),
  UNIQUE KEY `uq_aya_exam_sub_exam_student` (`exam_id`, `student_id`),
  KEY `idx_aya_exam_sub_school` (`school_id`, `exam_id`, `status`),
  KEY `idx_aya_exam_sub_student` (`student_id`),
  KEY `idx_aya_exam_sub_pdoc` (`primary_document_id`),
  KEY `idx_aya_exam_sub_adoc` (`annotated_document_id`),
  KEY `idx_aya_exam_sub_sby` (`submitted_by_prime_id`),
  KEY `idx_aya_exam_sub_gby` (`graded_by_prime_id`),
  CONSTRAINT `fk_aya_exam_sub_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_exam_sub_exam` FOREIGN KEY (`exam_id`) REFERENCES `exam` (`exam_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_exam_sub_student` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_exam_sub_pdoc` FOREIGN KEY (`primary_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_exam_sub_adoc` FOREIGN KEY (`annotated_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_exam_sub_sby` FOREIGN KEY (`submitted_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_exam_sub_gby` FOREIGN KEY (`graded_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 9. S2.9 Assignment Grading & 5-Level Smile-Rating Feedback
-- ---------------------------------------------------------------------------
SET @sql_asg_qp := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'assignments' AND COLUMN_NAME = 'question_paper_id'),
    'DO 0',
    'ALTER TABLE `assignments` ADD COLUMN `question_paper_id` INT NULL DEFAULT NULL AFTER `link`, ADD COLUMN `document_id` BIGINT NULL DEFAULT NULL AFTER `question_paper_id`'
  )
);
PREPARE stmt_asg_qp FROM @sql_asg_qp;
EXECUTE stmt_asg_qp;
DEALLOCATE PREPARE stmt_asg_qp;

ALTER TABLE `assignment_results`
  MODIFY COLUMN `teacher_comment` VARCHAR(500) NULL DEFAULT NULL;

SET @sql_asgr_doc := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'assignment_results' AND COLUMN_NAME = 'submission_document_id'),
    'DO 0',
    'ALTER TABLE `assignment_results` ADD COLUMN `submission_document_id` BIGINT NULL DEFAULT NULL AFTER `student_submission_link`, ADD COLUMN `max_marks` INT NULL DEFAULT NULL AFTER `grade`, ADD COLUMN `grade_label` VARCHAR(32) NULL DEFAULT NULL AFTER `max_marks`'
  )
);
PREPARE stmt_asgr_doc FROM @sql_asgr_doc;
EXECUTE stmt_asgr_doc;
DEALLOCATE PREPARE stmt_asgr_doc;

SET @sql_fp_smile := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'feedback_polls' AND COLUMN_NAME = 'smile_rating'),
    'DO 0',
    'ALTER TABLE `feedback_polls` ADD COLUMN `smile_rating` TINYINT NULL DEFAULT NULL AFTER `vote`'
  )
);
PREPARE stmt_fp_smile FROM @sql_fp_smile;
EXECUTE stmt_fp_smile;
DEALLOCATE PREPARE stmt_fp_smile;

SET @sql_fsl_smile := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'feedback_student_list' AND COLUMN_NAME = 'student_smile_rating'),
    'DO 0',
    'ALTER TABLE `feedback_student_list` ADD COLUMN `student_smile_rating` TINYINT NULL DEFAULT NULL AFTER `vote_charac`, ADD COLUMN `guardian_smile_rating` TINYINT NULL DEFAULT NULL AFTER `student_smile_rating`'
  )
);
PREPARE stmt_fsl_smile FROM @sql_fsl_smile;
EXECUTE stmt_fsl_smile;
DEALLOCATE PREPARE stmt_fsl_smile;

SET @sql_fr_smile := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'feedback_results' AND COLUMN_NAME = 'avg_smile_rating'),
    'DO 0',
    'ALTER TABLE `feedback_results` ADD COLUMN `avg_smile_rating` DECIMAL(3,2) NULL DEFAULT NULL AFTER `total_no`'
  )
);
PREPARE stmt_fr_smile FROM @sql_fr_smile;
EXECUTE stmt_fr_smile;
DEALLOCATE PREPARE stmt_fr_smile;

-- ---------------------------------------------------------------------------
-- 10. S2.10 360-Degree 5-Dimension Evaluations (aya_evaluations)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `aya_evaluations` (
  `evaluation_id` BIGINT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `target_type` ENUM('student','teacher','staff') NOT NULL,
  `target_id` INT NOT NULL,
  `target_prime_id` INT NULL DEFAULT NULL,
  `subject_id` INT NULL DEFAULT NULL,
  `evaluation_month` CHAR(7) NOT NULL,
  `academics_mastery` TINYINT NOT NULL,
  `discipline_punctuality` TINYINT NOT NULL,
  `participation_teamwork` TINYINT NOT NULL,
  `communication` TINYINT NOT NULL,
  `initiative_growth` TINYINT NOT NULL,
  `overall_score` DECIMAL(4,2) NOT NULL,
  `strengths_note` VARCHAR(500) NULL DEFAULT NULL,
  `improvement_note` VARCHAR(500) NULL DEFAULT NULL,
  `evaluator_prime_id` INT NOT NULL,
  `evaluator_role` VARCHAR(45) NOT NULL,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`evaluation_id`),
  UNIQUE KEY `uq_aya_eval_target_month_eval` (`school_id`, `target_type`, `target_id`, `evaluation_month`, `evaluator_prime_id`),
  KEY `idx_aya_eval_school_type` (`school_id`, `target_type`, `evaluation_month`, `is_deleted`),
  KEY `idx_aya_eval_target_prime` (`target_prime_id`),
  KEY `idx_aya_eval_subject` (`subject_id`),
  KEY `idx_aya_eval_evaluator` (`evaluator_prime_id`),
  CONSTRAINT `fk_aya_eval_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_eval_target_prime` FOREIGN KEY (`target_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_eval_subject` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_eval_evaluator` FOREIGN KEY (`evaluator_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Record migration
INSERT IGNORE INTO `schema_migrations` (`version`) VALUES ('005_aya_stage2_learning_exams_evals');

SET SQL_MODE=@OLD_SQL_MODE;
