-- Migration: 007_aya_stage4_messaging_social_microsites_maps.sql
-- Target: MySQL 8.4 LTS (InnoDB, utf8mb4 / utf8mb4_0900_ai_ci, strict SQL modes)
-- Idempotent Stage 4 schema expansion for:
--   S4.1 Unified Self-Hosted 12-Context Thread Engine (`aya_context_threads`, `aya_context_messages`)
--   S4.2 5-Tab Clubs & 5-Tab Events Hubs (itineraries, RSVP statuses, DMS galleries)
--   S4.3 Discussion Polls + `ReviewDiscuss` Flagged Moderation & Multi-Page Flip-News Newspaper
--   S4.4 14-Tab Public Guest School Microsite, 10 CMS Section Editors & `Google Schools` Lead Pipeline
--   S4.5 $0 Maps Discovery, School Bus Fleet/Drivers/Stops/Students CRUD & Guardian-Opt-In `Locate My Child` (24h retention)
--   S4.6 Detailed Medical Emergency Profiles, Multi-Tier Approval Center & Founder Support Desk

SET NAMES utf8mb4;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- ---------------------------------------------------------------------------
-- 1. S4.1 Shared Self-Hosted 12-Context Thread Engine (`ADR-P04`)
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `aya_context_threads` (
  `thread_id` BIGINT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `context_type` ENUM(
    'direct_group',
    'lecture_doubt',
    'live_session',
    'enquiry',
    'club',
    'event',
    'news',
    'discuss',
    'assign_task',
    'project_plan',
    'vacancy',
    'support_founder'
  ) NOT NULL,
  `context_id` BIGINT NOT NULL,
  `title` VARCHAR(255) NOT NULL,
  `chat_active` TINYINT(1) NOT NULL DEFAULT 1,
  `participant_prime_ids_json` JSON NULL,
  `message_count` INT NOT NULL DEFAULT 0,
  `last_message_preview` VARCHAR(500) NULL DEFAULT NULL,
  `created_by_prime_id` INT NULL DEFAULT NULL,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`thread_id`),
  UNIQUE KEY `uq_aya_ctx_thread` (`school_id`, `context_type`, `context_id`),
  KEY `idx_aya_ctx_thread_type` (`school_id`, `context_type`, `is_deleted`, `updated_at`),
  KEY `idx_aya_ctx_thread_creator` (`created_by_prime_id`),
  CONSTRAINT `fk_aya_ctx_thread_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_ctx_thread_creator` FOREIGN KEY (`created_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `aya_context_messages` (
  `message_id` BIGINT NOT NULL AUTO_INCREMENT,
  `thread_id` BIGINT NOT NULL,
  `school_id` INT NOT NULL,
  `sender_user_id` INT NULL DEFAULT NULL,
  `sender_prime_id` INT NULL DEFAULT NULL,
  `sender_name` VARCHAR(160) NOT NULL,
  `sender_role` VARCHAR(64) NOT NULL,
  `body` TEXT NOT NULL,
  `attachment_document_id` BIGINT NULL DEFAULT NULL,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`message_id`),
  KEY `idx_aya_ctx_msg_delta` (`thread_id`, `is_deleted`, `message_id`),
  KEY `idx_aya_ctx_msg_school` (`school_id`, `created_at`),
  KEY `idx_aya_ctx_msg_sender_user` (`sender_user_id`),
  KEY `idx_aya_ctx_msg_sender_prime` (`sender_prime_id`),
  KEY `idx_aya_ctx_msg_doc` (`attachment_document_id`),
  CONSTRAINT `fk_aya_ctx_msg_thread` FOREIGN KEY (`thread_id`) REFERENCES `aya_context_threads` (`thread_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_ctx_msg_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_ctx_msg_user` FOREIGN KEY (`sender_user_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_ctx_msg_prime` FOREIGN KEY (`sender_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_ctx_msg_doc` FOREIGN KEY (`attachment_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 2. S4.2 Clubs (5-Tab) & Events (5-Tab + Itineraries & DMS Galleries)
-- ---------------------------------------------------------------------------
ALTER TABLE `club`
  MODIFY COLUMN `club_abb` VARCHAR(16) NULL DEFAULT NULL;

SET @sql_club_s4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'club' AND COLUMN_NAME = 'category'),
    'DO 0',
    'ALTER TABLE `club` ADD COLUMN `category` VARCHAR(64) NOT NULL DEFAULT ''academic'' AFTER `title`, ADD COLUMN `meeting_schedule` VARCHAR(255) NULL DEFAULT NULL AFTER `description`, ADD COLUMN `cover_document_id` BIGINT NULL DEFAULT NULL AFTER `image_link`, ADD KEY `idx_club_cover_doc` (`cover_document_id`), ADD CONSTRAINT `fk_club_cover_doc` FOREIGN KEY (`cover_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_club_s4 FROM @sql_club_s4;
EXECUTE stmt_club_s4;
DEALLOCATE PREPARE stmt_club_s4;

ALTER TABLE `club_members`
  MODIFY COLUMN `club_pending_member_id` INT NULL DEFAULT NULL;

SET @sql_cm_uq := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'club_members' AND INDEX_NAME = 'uq_club_members_prime'),
    'DO 0',
    'ALTER TABLE `club_members` ADD UNIQUE KEY `uq_club_members_prime` (`club_id`, `user_prime_id`)'
  )
);
PREPARE stmt_cm_uq FROM @sql_cm_uq;
EXECUTE stmt_cm_uq;
DEALLOCATE PREPARE stmt_cm_uq;

ALTER TABLE `club_images`
  MODIFY COLUMN `created_by_club_admin_id` INT NULL DEFAULT NULL;

SET @sql_ci_doc := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'club_images' AND COLUMN_NAME = 'document_id'),
    'DO 0',
    'ALTER TABLE `club_images` ADD COLUMN `document_id` BIGINT NULL DEFAULT NULL AFTER `image_link`, ADD KEY `idx_club_images_doc` (`document_id`), ADD CONSTRAINT `fk_club_images_doc` FOREIGN KEY (`document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_ci_doc FROM @sql_ci_doc;
EXECUTE stmt_ci_doc;
DEALLOCATE PREPARE stmt_ci_doc;

SET @sql_ce_uq := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'club_events' AND INDEX_NAME = 'uq_club_events_pair'),
    'DO 0',
    'ALTER TABLE `club_events` ADD UNIQUE KEY `uq_club_events_pair` (`club_id`, `event_id`)'
  )
);
PREPARE stmt_ce_uq FROM @sql_ce_uq;
EXECUTE stmt_ce_uq;
DEALLOCATE PREPARE stmt_ce_uq;

ALTER TABLE `aya_events`
  MODIFY COLUMN `event_abb` VARCHAR(16) NULL DEFAULT NULL,
  MODIFY COLUMN `event_attendees_count` INT NOT NULL DEFAULT 0;

SET @sql_ev_s4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'aya_events' AND COLUMN_NAME = 'cover_document_id'),
    'DO 0',
    'ALTER TABLE `aya_events` ADD COLUMN `cover_document_id` BIGINT NULL DEFAULT NULL AFTER `event_image_link`, ADD KEY `idx_aya_events_cover_doc` (`cover_document_id`), ADD CONSTRAINT `fk_aya_events_cover_doc` FOREIGN KEY (`cover_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_ev_s4 FROM @sql_ev_s4;
EXECUTE stmt_ev_s4;
DEALLOCATE PREPARE stmt_ev_s4;

SET @sql_ea_s4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'event_attendees' AND COLUMN_NAME = 'rsvp_status'),
    'DO 0',
    'ALTER TABLE `event_attendees` ADD COLUMN `rsvp_status` ENUM(''going'',''interested'',''declined'') NOT NULL DEFAULT ''going'' AFTER `user_id`, ADD UNIQUE KEY `uq_event_attendees_user` (`event_id`, `user_id`)'
  )
);
PREPARE stmt_ea_s4 FROM @sql_ea_s4;
EXECUTE stmt_ea_s4;
DEALLOCATE PREPARE stmt_ea_s4;

SET @sql_ei_s4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'event_itineraries' AND COLUMN_NAME = 'location'),
    'DO 0',
    'ALTER TABLE `event_itineraries` ADD COLUMN `location` VARCHAR(150) NULL DEFAULT NULL AFTER `description`, ADD COLUMN `sort_order` INT NOT NULL DEFAULT 1 AFTER `location`'
  )
);
PREPARE stmt_ei_s4 FROM @sql_ei_s4;
EXECUTE stmt_ei_s4;
DEALLOCATE PREPARE stmt_ei_s4;

SET @sql_eimg_doc := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'event_images' AND COLUMN_NAME = 'document_id'),
    'DO 0',
    'ALTER TABLE `event_images` ADD COLUMN `document_id` BIGINT NULL DEFAULT NULL AFTER `image_link`, ADD KEY `idx_event_images_doc` (`document_id`), ADD CONSTRAINT `fk_event_images_doc` FOREIGN KEY (`document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_eimg_doc FROM @sql_eimg_doc;
EXECUTE stmt_eimg_doc;
DEALLOCATE PREPARE stmt_eimg_doc;

-- ---------------------------------------------------------------------------
-- 3. S4.3 Discussion Polls (`ReviewDiscuss`) & Flip-News Campus Newspaper
-- ---------------------------------------------------------------------------
ALTER TABLE `discuss`
  MODIFY COLUMN `created_by_discuss_user_id` INT NULL DEFAULT NULL,
  MODIFY COLUMN `number_of_options` INT NOT NULL DEFAULT 0,
  MODIFY COLUMN `flag_count` INT NOT NULL DEFAULT 0,
  MODIFY COLUMN `like_count` INT NOT NULL DEFAULT 0,
  MODIFY COLUMN `fav_count` INT NOT NULL DEFAULT 0,
  MODIFY COLUMN `messages_count` INT NOT NULL DEFAULT 0,
  MODIFY COLUMN `total_vote_count` INT NOT NULL DEFAULT 0;

SET @sql_disc_s4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'discuss' AND COLUMN_NAME = 'school_id'),
    'DO 0',
    'ALTER TABLE `discuss` ADD COLUMN `school_id` INT NULL DEFAULT NULL AFTER `discuss_id`, ADD COLUMN `title` VARCHAR(255) NULL DEFAULT NULL AFTER `discuss_type`, ADD COLUMN `category` VARCHAR(64) NOT NULL DEFAULT ''general'' AFTER `title`, ADD COLUMN `created_by_prime_id` INT NULL DEFAULT NULL AFTER `created_by_discuss_user_id`, ADD COLUMN `flag_reason` VARCHAR(500) NULL DEFAULT NULL AFTER `flag_count`, ADD COLUMN `flagged_by_prime_id` INT NULL DEFAULT NULL AFTER `flag_reason`, ADD COLUMN `moderation_status` ENUM(''active'',''flagged_pending'',''approved_kept'',''hidden_removed'') NOT NULL DEFAULT ''active'' AFTER `flagged_by_prime_id`, ADD COLUMN `moderated_by_prime_id` INT NULL DEFAULT NULL AFTER `moderation_status`, ADD COLUMN `moderation_note` VARCHAR(500) NULL DEFAULT NULL AFTER `moderated_by_prime_id`, ADD COLUMN `moderated_at` DATETIME(6) NULL DEFAULT NULL AFTER `moderation_note`, ADD KEY `idx_discuss_school_cat` (`school_id`, `category`, `moderation_status`), ADD CONSTRAINT `fk_discuss_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION'
  )
);
PREPARE stmt_disc_s4 FROM @sql_disc_s4;
EXECUTE stmt_disc_s4;
DEALLOCATE PREPARE stmt_disc_s4;

ALTER TABLE `discuss_polls`
  MODIFY COLUMN `vote_count` INT NOT NULL DEFAULT 0;

SET @sql_du_s4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'discuss_users' AND COLUMN_NAME = 'flag_reason'),
    'DO 0',
    'ALTER TABLE `discuss_users` ADD COLUMN `flag_reason` VARCHAR(500) NULL DEFAULT NULL AFTER `has_flagged`, ADD UNIQUE KEY `uq_discuss_users_pair` (`discuss_id`, `user_id`)'
  )
);
PREPARE stmt_du_s4 FROM @sql_du_s4;
EXECUTE stmt_du_s4;
DEALLOCATE PREPARE stmt_du_s4;

SET @sql_dup_uq := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'discuss_user_prime' AND INDEX_NAME = 'uq_discuss_user_prime_pair'),
    'DO 0',
    'ALTER TABLE `discuss_user_prime` ADD UNIQUE KEY `uq_discuss_user_prime_pair` (`discuss_id`, `user_prime_id`)'
  )
);
PREPARE stmt_dup_uq FROM @sql_dup_uq;
EXECUTE stmt_dup_uq;
DEALLOCATE PREPARE stmt_dup_uq;

ALTER TABLE `news`
  MODIFY COLUMN `student_id` INT NULL DEFAULT NULL,
  MODIFY COLUMN `school_class_id` INT NULL DEFAULT NULL,
  MODIFY COLUMN `school_div_id` INT NULL DEFAULT NULL,
  MODIFY COLUMN `review_message` VARCHAR(500) NULL DEFAULT NULL;

SET @sql_news_s4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'news' AND COLUMN_NAME = 'edition'),
    'DO 0',
    'ALTER TABLE `news` ADD COLUMN `edition` ENUM(''campus_buzz'',''school_news'') NOT NULL DEFAULT ''campus_buzz'' AFTER `school_id`, ADD COLUMN `status` ENUM(''draft'',''pending_review'',''published'',''rejected'') NOT NULL DEFAULT ''pending_review'' AFTER `edition`, ADD COLUMN `summary` VARCHAR(500) NULL DEFAULT NULL AFTER `article_headline`, ADD COLUMN `cover_document_id` BIGINT NULL DEFAULT NULL AFTER `article_headline_image_link`, ADD COLUMN `author_prime_id` INT NULL DEFAULT NULL AFTER `cover_document_id`, ADD COLUMN `author_role` VARCHAR(64) NULL DEFAULT NULL AFTER `author_prime_id`, ADD COLUMN `moderated_by_prime_id` INT NULL DEFAULT NULL AFTER `review_left_by_authoriser_id`, ADD COLUMN `moderated_at` DATETIME(6) NULL DEFAULT NULL AFTER `moderated_by_prime_id`, ADD KEY `idx_news_school_edition_status` (`school_id`, `edition`, `status`), ADD KEY `idx_news_cover_doc` (`cover_document_id`), ADD CONSTRAINT `fk_news_cover_doc` FOREIGN KEY (`cover_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_news_s4 FROM @sql_news_s4;
EXECUTE stmt_news_s4;
DEALLOCATE PREPARE stmt_news_s4;

ALTER TABLE `news_pages`
  MODIFY COLUMN `text` TEXT NULL;

SET @sql_np_s4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'news_pages' AND COLUMN_NAME = 'page_number'),
    'DO 0',
    'ALTER TABLE `news_pages` ADD COLUMN `page_number` INT NOT NULL DEFAULT 1 AFTER `news_id`, ADD COLUMN `headline` VARCHAR(255) NULL DEFAULT NULL AFTER `page_number`, ADD COLUMN `image_document_id` BIGINT NULL DEFAULT NULL AFTER `image_link`, ADD KEY `idx_news_pages_doc` (`image_document_id`), ADD CONSTRAINT `fk_news_pages_doc` FOREIGN KEY (`image_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_np_s4 FROM @sql_np_s4;
EXECUTE stmt_np_s4;
DEALLOCATE PREPARE stmt_np_s4;

ALTER TABLE `news_published`
  MODIFY COLUMN `news_authoriser_id` INT NULL DEFAULT NULL,
  MODIFY COLUMN `like_count` INT NOT NULL DEFAULT 0,
  MODIFY COLUMN `comment_count` INT NOT NULL DEFAULT 0,
  MODIFY COLUMN `fav_count` INT NOT NULL DEFAULT 0;

SET @sql_npub_uq := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'news_published' AND INDEX_NAME = 'uq_news_published_news'),
    'DO 0',
    'ALTER TABLE `news_published` ADD UNIQUE KEY `uq_news_published_news` (`news_id`)'
  )
);
PREPARE stmt_npub_uq FROM @sql_npub_uq;
EXECUTE stmt_npub_uq;
DEALLOCATE PREPARE stmt_npub_uq;

SET @sql_nl_uq := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'news_likes' AND INDEX_NAME = 'uq_news_likes_user'),
    'DO 0',
    'ALTER TABLE `news_likes` ADD UNIQUE KEY `uq_news_likes_user` (`news_published_id`, `user_id`)'
  )
);
PREPARE stmt_nl_uq FROM @sql_nl_uq;
EXECUTE stmt_nl_uq;
DEALLOCATE PREPARE stmt_nl_uq;

SET @sql_nf_uq := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'news_favorites' AND INDEX_NAME = 'uq_news_favorites_prime'),
    'DO 0',
    'ALTER TABLE `news_favorites` ADD UNIQUE KEY `uq_news_favorites_prime` (`news_published_id`, `user_prime_id`)'
  )
);
PREPARE stmt_nf_uq FROM @sql_nf_uq;
EXECUTE stmt_nf_uq;
DEALLOCATE PREPARE stmt_nf_uq;

-- ---------------------------------------------------------------------------
-- 4. S4.4 14-Tab Guest School Microsite, 10 CMS Editors & `Google Schools` Leads
-- ---------------------------------------------------------------------------
ALTER TABLE `guest_schools`
  MODIFY COLUMN `abb` VARCHAR(16) NULL DEFAULT NULL;

SET @sql_gs_s4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'guest_schools' AND COLUMN_NAME = 'city'),
    'DO 0',
    'ALTER TABLE `guest_schools` ADD COLUMN `city` VARCHAR(120) NULL DEFAULT NULL AFTER `abb`, ADD COLUMN `board` VARCHAR(64) NULL DEFAULT NULL AFTER `city`, ADD COLUMN `fee_band` VARCHAR(64) NULL DEFAULT NULL AFTER `board`, ADD COLUMN `public_email` VARCHAR(255) NULL DEFAULT NULL AFTER `phone`, ADD COLUMN `office_hours` VARCHAR(160) NULL DEFAULT NULL AFTER `website`, ADD COLUMN `courses_fees_json` JSON NULL AFTER `is_coaching`, ADD COLUMN `enquire_config_json` JSON NULL AFTER `courses_fees_json`, ADD KEY `idx_guest_schools_city` (`city`, `is_deleted`)'
  )
);
PREPARE stmt_gs_s4 FROM @sql_gs_s4;
EXECUTE stmt_gs_s4;
DEALLOCATE PREPARE stmt_gs_s4;

SET @sql_gh_doc := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'guest_home' AND COLUMN_NAME = 'document_id'),
    'DO 0',
    'ALTER TABLE `guest_home` ADD COLUMN `document_id` BIGINT NULL DEFAULT NULL AFTER `image`'
  )
);
PREPARE stmt_gh_doc FROM @sql_gh_doc;
EXECUTE stmt_gh_doc;
DEALLOCATE PREPARE stmt_gh_doc;

SET @sql_gf_doc := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'guest_founders' AND COLUMN_NAME = 'document_id'),
    'DO 0',
    'ALTER TABLE `guest_founders` ADD COLUMN `document_id` BIGINT NULL DEFAULT NULL AFTER `image`'
  )
);
PREPARE stmt_gf_doc FROM @sql_gf_doc;
EXECUTE stmt_gf_doc;
DEALLOCATE PREPARE stmt_gf_doc;

SET @sql_gp_doc := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'guest_principals' AND COLUMN_NAME = 'document_id'),
    'DO 0',
    'ALTER TABLE `guest_principals` ADD COLUMN `document_id` BIGINT NULL DEFAULT NULL AFTER `image`'
  )
);
PREPARE stmt_gp_doc FROM @sql_gp_doc;
EXECUTE stmt_gp_doc;
DEALLOCATE PREPARE stmt_gp_doc;

SET @sql_gt_doc := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'guest_teachers' AND COLUMN_NAME = 'document_id'),
    'DO 0',
    'ALTER TABLE `guest_teachers` ADD COLUMN `document_id` BIGINT NULL DEFAULT NULL AFTER `image`'
  )
);
PREPARE stmt_gt_doc FROM @sql_gt_doc;
EXECUTE stmt_gt_doc;
DEALLOCATE PREPARE stmt_gt_doc;

SET @sql_gst_doc := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'guest_staff' AND COLUMN_NAME = 'document_id'),
    'DO 0',
    'ALTER TABLE `guest_staff` ADD COLUMN `document_id` BIGINT NULL DEFAULT NULL AFTER `image`'
  )
);
PREPARE stmt_gst_doc FROM @sql_gst_doc;
EXECUTE stmt_gst_doc;
DEALLOCATE PREPARE stmt_gst_doc;

SET @sql_ga_doc := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'guest_alumni' AND COLUMN_NAME = 'document_id'),
    'DO 0',
    'ALTER TABLE `guest_alumni` ADD COLUMN `document_id` BIGINT NULL DEFAULT NULL AFTER `image`'
  )
);
PREPARE stmt_ga_doc FROM @sql_ga_doc;
EXECUTE stmt_ga_doc;
DEALLOCATE PREPARE stmt_ga_doc;

SET @sql_gsg_doc := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'guest_school_gallery' AND COLUMN_NAME = 'document_id'),
    'DO 0',
    'ALTER TABLE `guest_school_gallery` ADD COLUMN `document_id` BIGINT NULL DEFAULT NULL AFTER `image`, ADD KEY `idx_gsg_doc` (`document_id`), ADD CONSTRAINT `fk_gsg_doc` FOREIGN KEY (`document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_gsg_doc FROM @sql_gsg_doc;
EXECUTE stmt_gsg_doc;
DEALLOCATE PREPARE stmt_gsg_doc;

SET @sql_enq_s4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'enquiries' AND COLUMN_NAME = 'inquirer_name'),
    'DO 0',
    'ALTER TABLE `enquiries` ADD COLUMN `inquirer_name` VARCHAR(150) NULL DEFAULT NULL AFTER `enquiry_user_account_type`, ADD COLUMN `inquirer_email` VARCHAR(255) NULL DEFAULT NULL AFTER `inquirer_name`, ADD COLUMN `inquirer_phone` VARCHAR(64) NULL DEFAULT NULL AFTER `inquirer_email`, ADD COLUMN `target_grade` VARCHAR(64) NULL DEFAULT NULL AFTER `inquirer_phone`'
  )
);
PREPARE stmt_enq_s4 FROM @sql_enq_s4;
EXECUTE stmt_enq_s4;
DEALLOCATE PREPARE stmt_enq_s4;

CREATE TABLE IF NOT EXISTS `aya_google_school_leads` (
  `lead_id` INT NOT NULL AUTO_INCREMENT,
  `school_name` VARCHAR(200) NOT NULL,
  `city` VARCHAR(120) NOT NULL,
  `address` VARCHAR(500) NULL DEFAULT NULL,
  `lat` DOUBLE(10,6) NULL DEFAULT NULL,
  `lng` DOUBLE(10,6) NULL DEFAULT NULL,
  `phone` VARCHAR(64) NULL DEFAULT NULL,
  `website` VARCHAR(255) NULL DEFAULT NULL,
  `lead_status` ENUM('discovered','contacted','demo_scheduled','onboarded') NOT NULL DEFAULT 'discovered',
  `notes` VARCHAR(500) NULL DEFAULT NULL,
  `converted_guest_school_id` INT NULL DEFAULT NULL,
  `created_by_prime_id` INT NULL DEFAULT NULL,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`lead_id`),
  KEY `idx_aya_gsl_status_city` (`lead_status`, `city`, `is_deleted`),
  KEY `idx_aya_gsl_converted` (`converted_guest_school_id`),
  KEY `idx_aya_gsl_creator` (`created_by_prime_id`),
  CONSTRAINT `fk_aya_gsl_guest_school` FOREIGN KEY (`converted_guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE SET NULL ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_gsl_creator` FOREIGN KEY (`created_by_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE SET NULL ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ---------------------------------------------------------------------------
-- 5. S4.5 $0 Maps, School Bus Fleet CRUD & Opt-In `Locate My Child` (`ADR-P07`)
-- ---------------------------------------------------------------------------
ALTER TABLE `school_bus`
  MODIFY COLUMN `bus_name` VARCHAR(160) NULL DEFAULT NULL,
  MODIFY COLUMN `bus_abb` VARCHAR(16) NULL DEFAULT NULL,
  MODIFY COLUMN `capacity` INT NULL DEFAULT NULL;

SET @sql_sb_s4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'school_bus' AND COLUMN_NAME = 'registration_number'),
    'DO 0',
    'ALTER TABLE `school_bus` ADD COLUMN `registration_number` VARCHAR(45) NULL DEFAULT NULL AFTER `bus_abb`, ADD COLUMN `route_title` VARCHAR(160) NULL DEFAULT NULL AFTER `registration_number`, ADD COLUMN `route_status` VARCHAR(45) NOT NULL DEFAULT ''idle'' AFTER `lan`, ADD COLUMN `speed_kmh` DECIMAL(6,2) NULL DEFAULT NULL AFTER `route_status`, ADD COLUMN `heading` DECIMAL(6,2) NULL DEFAULT NULL AFTER `speed_kmh`, ADD COLUMN `last_ping_at` DATETIME(6) NULL DEFAULT NULL AFTER `heading`'
  )
);
PREPARE stmt_sb_s4 FROM @sql_sb_s4;
EXECUTE stmt_sb_s4;
DEALLOCATE PREPARE stmt_sb_s4;

ALTER TABLE `school_bus_drivers`
  MODIFY COLUMN `staff_id` INT NULL DEFAULT NULL;

SET @sql_sbd_s4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'school_bus_drivers' AND COLUMN_NAME = 'driver_name'),
    'DO 0',
    'ALTER TABLE `school_bus_drivers` ADD COLUMN `driver_name` VARCHAR(150) NULL DEFAULT NULL AFTER `staff_id`, ADD COLUMN `driver_phone` VARCHAR(50) NULL DEFAULT NULL AFTER `driver_name`, ADD COLUMN `license_number` VARCHAR(64) NULL DEFAULT NULL AFTER `driver_phone`, ADD COLUMN `license_document_id` BIGINT NULL DEFAULT NULL AFTER `license_number`, ADD KEY `idx_sbd_license_doc` (`license_document_id`), ADD CONSTRAINT `fk_sbd_license_doc` FOREIGN KEY (`license_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_sbd_s4 FROM @sql_sbd_s4;
EXECUTE stmt_sbd_s4;
DEALLOCATE PREPARE stmt_sbd_s4;

CREATE TABLE IF NOT EXISTS `aya_school_bus_stops` (
  `stop_id` INT NOT NULL AUTO_INCREMENT,
  `school_id` INT NOT NULL,
  `school_bus_id` INT NOT NULL,
  `stop_order` INT NOT NULL DEFAULT 1,
  `stop_name` VARCHAR(160) NOT NULL,
  `lat` DOUBLE(10,6) NOT NULL,
  `lng` DOUBLE(10,6) NOT NULL,
  `pickup_time` VARCHAR(16) NULL DEFAULT NULL,
  `drop_time` VARCHAR(16) NULL DEFAULT NULL,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`stop_id`),
  KEY `idx_aya_sbs_bus_order` (`school_bus_id`, `is_deleted`, `stop_order`),
  KEY `idx_aya_sbs_school` (`school_id`),
  CONSTRAINT `fk_aya_sbs_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE CASCADE ON UPDATE NO ACTION,
  CONSTRAINT `fk_aya_sbs_bus` FOREIGN KEY (`school_bus_id`) REFERENCES `school_bus` (`school_bus_id`) ON DELETE CASCADE ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

SET @sql_sbstu_s4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'school_bus_students' AND COLUMN_NAME = 'stop_id'),
    'DO 0',
    'ALTER TABLE `school_bus_students` ADD COLUMN `stop_id` INT NULL DEFAULT NULL AFTER `student_id`, ADD UNIQUE KEY `uq_school_bus_student` (`school_bus_id`, `student_id`), ADD KEY `idx_sbstu_stop` (`stop_id`), ADD CONSTRAINT `fk_sbstu_stop` FOREIGN KEY (`stop_id`) REFERENCES `aya_school_bus_stops` (`stop_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_sbstu_s4 FROM @sql_sbstu_s4;
EXECUTE stmt_sbstu_s4;
DEALLOCATE PREPARE stmt_sbstu_s4;

ALTER TABLE `prime_students`
  MODIFY COLUMN `location_tracking` TINYINT(1) NOT NULL DEFAULT 0;

SET @sql_pstu_consent := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'prime_students' AND COLUMN_NAME = 'location_consent_by_prime_id'),
    'DO 0',
    'ALTER TABLE `prime_students` ADD COLUMN `location_consent_by_prime_id` INT NULL DEFAULT NULL AFTER `location_tracking`, ADD COLUMN `location_consent_updated_at` DATETIME(6) NULL DEFAULT NULL AFTER `location_consent_by_prime_id`'
  )
);
PREPARE stmt_pstu_consent FROM @sql_pstu_consent;
EXECUTE stmt_pstu_consent;
DEALLOCATE PREPARE stmt_pstu_consent;

SET @sql_loc_s4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'location_log' AND COLUMN_NAME = 'target_type'),
    'DO 0',
    'ALTER TABLE `location_log` ADD COLUMN `school_id` INT NULL DEFAULT NULL AFTER `user_id`, ADD COLUMN `target_type` ENUM(''student'',''bus'') NULL DEFAULT NULL AFTER `school_id`, ADD COLUMN `student_id` INT NULL DEFAULT NULL AFTER `target_type`, ADD COLUMN `school_bus_id` INT NULL DEFAULT NULL AFTER `student_id`, ADD COLUMN `speed_kmh` DECIMAL(6,2) NULL DEFAULT NULL AFTER `location_lan`, ADD COLUMN `heading` DECIMAL(6,2) NULL DEFAULT NULL AFTER `speed_kmh`, ADD COLUMN `route_status` VARCHAR(45) NULL DEFAULT NULL AFTER `heading`, ADD KEY `idx_location_log_created` (`date_created`), ADD KEY `idx_location_log_student` (`student_id`, `date_created`), ADD KEY `idx_location_log_bus` (`school_bus_id`, `date_created`)'
  )
);
PREPARE stmt_loc_s4 FROM @sql_loc_s4;
EXECUTE stmt_loc_s4;
DEALLOCATE PREPARE stmt_loc_s4;

-- ---------------------------------------------------------------------------
-- 6. S4.6 Detailed Medical Emergencies, Multi-Tier Approvals & Support Desk
-- ---------------------------------------------------------------------------
ALTER TABLE `medical_emergency_students`
  MODIFY COLUMN `blood_group` VARCHAR(16) NULL DEFAULT NULL;

SET @sql_mes_s4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'medical_emergency_students' AND COLUMN_NAME = 'chronic_conditions'),
    'DO 0',
    'ALTER TABLE `medical_emergency_students` ADD COLUMN `chronic_conditions` VARCHAR(500) NULL DEFAULT NULL AFTER `special_needs`, ADD COLUMN `medications` VARCHAR(500) NULL DEFAULT NULL AFTER `chronic_conditions`, ADD COLUMN `emergency_instructions` TEXT NULL AFTER `medications`, ADD COLUMN `primary_contact_name` VARCHAR(150) NULL DEFAULT NULL AFTER `emergency_instructions`, ADD COLUMN `primary_contact_phone` VARCHAR(50) NULL DEFAULT NULL AFTER `primary_contact_name`, ADD COLUMN `secondary_contact_name` VARCHAR(150) NULL DEFAULT NULL AFTER `primary_contact_phone`, ADD COLUMN `secondary_contact_phone` VARCHAR(50) NULL DEFAULT NULL AFTER `secondary_contact_name`, ADD COLUMN `action_plan_document_id` BIGINT NULL DEFAULT NULL AFTER `secondary_contact_phone`, ADD UNIQUE KEY `uq_med_emerg_student` (`student_id`), ADD KEY `idx_mes_action_doc` (`action_plan_document_id`), ADD CONSTRAINT `fk_mes_action_doc` FOREIGN KEY (`action_plan_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_mes_s4 FROM @sql_mes_s4;
EXECUTE stmt_mes_s4;
DEALLOCATE PREPARE stmt_mes_s4;

ALTER TABLE `medical_emergency_employees`
  MODIFY COLUMN `blood_group` VARCHAR(16) NULL DEFAULT NULL;

SET @sql_mee_s4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'medical_emergency_employees' AND COLUMN_NAME = 'chronic_conditions'),
    'DO 0',
    'ALTER TABLE `medical_emergency_employees` ADD COLUMN `chronic_conditions` VARCHAR(500) NULL DEFAULT NULL AFTER `special_needs`, ADD COLUMN `medications` VARCHAR(500) NULL DEFAULT NULL AFTER `chronic_conditions`, ADD COLUMN `emergency_instructions` TEXT NULL AFTER `medications`, ADD COLUMN `secondary_contact_name` VARCHAR(150) NULL DEFAULT NULL AFTER `emergency_contact_phone_number`, ADD COLUMN `secondary_contact_phone` VARCHAR(50) NULL DEFAULT NULL AFTER `secondary_contact_name`, ADD COLUMN `action_plan_document_id` BIGINT NULL DEFAULT NULL AFTER `secondary_contact_phone`, ADD UNIQUE KEY `uq_med_emerg_employee` (`employee_id`), ADD KEY `idx_mee_action_doc` (`action_plan_document_id`), ADD CONSTRAINT `fk_mee_action_doc` FOREIGN KEY (`action_plan_document_id`) REFERENCES `dms_documents` (`document_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_mee_s4 FROM @sql_mee_s4;
EXECUTE stmt_mee_s4;
DEALLOCATE PREPARE stmt_mee_s4;

SET @sql_cs_s4 := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'client_support' AND COLUMN_NAME = 'school_id'),
    'DO 0',
    'ALTER TABLE `client_support` ADD COLUMN `school_id` INT NULL DEFAULT NULL AFTER `client_support_id`, ADD COLUMN `category` VARCHAR(64) NOT NULL DEFAULT ''general'' AFTER `school_id`, ADD COLUMN `status` ENUM(''open'',''in_progress'',''resolved'',''closed'') NOT NULL DEFAULT ''open'' AFTER `client_support_urgency_level`, ADD KEY `idx_client_support_school` (`school_id`, `status`), ADD CONSTRAINT `fk_client_support_school` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE SET NULL ON UPDATE NO ACTION'
  )
);
PREPARE stmt_cs_s4 FROM @sql_cs_s4;
EXECUTE stmt_cs_s4;
DEALLOCATE PREPARE stmt_cs_s4;

UPDATE `client_support` cs
INNER JOIN `client_support_prime_users` cspu ON cspu.`client_support_id` = cs.`client_support_id`
INNER JOIN `prime_users` pu ON pu.`user_prime_id` = cspu.`user_prime_id`
SET cs.`school_id` = pu.`school_id`
WHERE cs.`school_id` IS NULL;

-- Record migration
INSERT IGNORE INTO `schema_migrations` (`version`) VALUES ('007_aya_stage4_messaging_social_microsites_maps');

SET SQL_MODE=@OLD_SQL_MODE;
