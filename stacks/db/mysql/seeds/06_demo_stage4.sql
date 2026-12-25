-- Seed: 06_demo_stage4.sql
-- Deterministic, zero-PII synthetic Stage 4 fixtures for local/CI/conformance verification:
--   S4.1 Threads & messages across ALL 12 Native Android contexts (`aya_context_threads` + `aya_context_messages`)
--   S4.2 Robotics & Eco Clubs (5-tab) + Annual Science Fair Event with 3 Itinerary Slots & DMS Galleries
--   S4.3 STEM Showcase Discussion Poll + 1 Flagged Post in `ReviewDiscuss` + 3-Page `Campus Buzz` Flip-News + 1 Pending Student Article
--   S4.4 Populated 14-Tab Public Guest School Microsite (`Aya Demo Academy` Mumbai + `Aya Vidyavihar Campus` Pune) + 2 `Google Schools` Leads
--   S4.5 2 School Buses with Heavy-License DMS Docs, Route Stops & Assigned Students (`location_tracking = 0` OFF by default on Student 1001!)
--   S4.6 Detailed Student/Staff Medical Emergency Cards, Multi-Tier Principal/HR/Class-Teacher/Supervisor Approvals & Founder Support Ticket
-- 100% idempotent on replay with FOREIGN_KEY_CHECKS = 1.

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 1;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

START TRANSACTION;

-- ---------------------------------------------------------------------------
-- 1. Stage 4 DMS Documents (IDs 40..44: Club/Event/Microsite Gallery, Bus Driver Heavy Licenses, Medical Action Plan)
-- ---------------------------------------------------------------------------
INSERT INTO `dms_folders` (
  `folder_id`, `school_id`, `parent_folder_id`, `school_class_id`, `school_div_id`,
  `name`, `category`, `visibility_scope`, `created_by_prime_id`, `is_deleted`, `created_at`, `updated_at`
) VALUES
  (16, 1, NULL, NULL, NULL, 'Campus Galleries & Flip-News Media', 'gallery', 'school', 104, 0, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`),
  `visibility_scope` = VALUES(`visibility_scope`),
  `is_deleted` = 0,
  `updated_at` = VALUES(`updated_at`);

INSERT INTO `dms_documents` (
  `document_id`, `school_id`, `folder_id`, `school_class_id`, `school_div_id`,
  `title`, `description`, `category`, `visibility_scope`, `requirement_id`,
  `owner_entity_type`, `owner_entity_id`, `verification_status`, `verified_by_prime_id`,
  `verified_at`, `rejection_reason`, `expires_at`, `reminder_days_before`,
  `current_version_id`, `version_count`, `created_by_user_id`, `created_by_prime_id`, `created_by_role`,
  `is_deleted`, `deleted_at`, `created_at`, `updated_at`
) VALUES
  (40, 1, 16, NULL, NULL, 'Robotics Club Line-Follower Bot Showcase', 'Student autonomous rover build from Grade 5 Robotics Lab.', 'gallery', 'school', NULL, 'gallery', 1, 'verified', 104, '2026-12-10 10:00:00.000000', NULL, NULL, 30, NULL, 1, 104, 104, 'teacher', 0, NULL, '2026-12-10 10:00:00.000000', NOW(6)),
  (41, 1, 16, NULL, NULL, 'Annual Science & Innovation Fair Campus Banner', 'Main atrium exhibition poster and public microsite gallery highlight.', 'gallery', 'school', NULL, 'gallery', 1, 'verified', 105, '2026-12-11 10:00:00.000000', NULL, NULL, 30, NULL, 1, 105, 105, 'principal', 0, NULL, '2026-12-11 10:00:00.000000', NOW(6)),
  (42, 1, 14, NULL, NULL, 'Heavy Motor Vehicle License - Rajesh Sawant (Bus 01)', 'Verified RTO HMV + PSV badge for Bus 01 North Campus route.', 'fleet_compliance', 'operations_compliance', NULL, 'school_bus', 1, 'verified', 115, '2026-12-01 09:00:00.000000', NULL, DATE_ADD(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 180 DAY), 30, NULL, 1, 115, 115, 'staff', 0, NULL, '2026-12-01 09:00:00.000000', NOW(6)),
  (43, 1, 14, NULL, NULL, 'Heavy Motor Vehicle License - Mahesh Kadam (Bus 02)', 'Verified RTO HMV + PSV badge for Bus 02 East Harbor route.', 'fleet_compliance', 'operations_compliance', NULL, 'school_bus', 2, 'verified', 115, '2026-12-01 09:30:00.000000', NULL, DATE_ADD(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), INTERVAL 210 DAY), 30, NULL, 1, 115, 115, 'staff', 0, NULL, '2026-12-01 09:30:00.000000', NOW(6)),
  (44, 1, 11, 1, 1, 'Pediatric Allergy & Inhaler Action Plan - Rohan Patel', 'Signed physician instructions for mild peanut allergy & emergency inhaler.', 'medical_action_plan', 'admissions_office', NULL, 'student', 1002, 'verified', 112, '2026-12-05 11:00:00.000000', NULL, NULL, 30, NULL, 1, 103, 103, 'guardian', 0, NULL, '2026-12-05 10:30:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `category` = VALUES(`category`),
  `visibility_scope` = VALUES(`visibility_scope`),
  `is_deleted` = 0,
  `deleted_at` = NULL,
  `updated_at` = VALUES(`updated_at`);

INSERT INTO `dms_document_versions` (
  `version_id`, `document_id`, `school_id`, `version_number`, `storage_driver`,
  `storage_key`, `original_filename`, `mime_type`, `byte_size`, `sha256_checksum`,
  `uploaded_by_user_id`, `uploaded_by_prime_id`, `created_at`
) VALUES
  (40, 40, 1, 1, 'local', 'schools/1/docs/40/v1_robotics_rover.png', 'robotics-rover-showcase.png', 'image/png', 56120, '5ba8fdb444b6ffdfde7931af7c5217af88922168178bd949f04f566cdfe7ccc2', 104, 104, '2026-12-10 10:00:00.000000'),
  (41, 41, 1, 1, 'local', 'schools/1/docs/41/v1_science_fair_banner.png', 'annual-science-fair-2027.png', 'image/png', 4504, '1e64813c064691e64f37f1141851c108b1089872358a4e69fbb4137bdaa8a370', 105, 105, '2026-12-11 10:00:00.000000'),
  (42, 42, 1, 1, 'local', 'schools/1/docs/42/v1_hmv_license_rajesh.pdf', 'hmv-license-bus01.pdf', 'application/pdf', 1875, '4706c12b33df0a0f575ffe9b42e29484a0830c5c38b59811a16553b2736d0b16', 115, 115, '2026-12-01 09:00:00.000000'),
  (43, 43, 1, 1, 'local', 'schools/1/docs/43/v1_hmv_license_mahesh.pdf', 'hmv-license-bus02.pdf', 'application/pdf', 1874, '411b9ef205623f9338200f9ddb9b5db55e7d8b72ed7c453a8a283eaa50a2e131', 115, 115, '2026-12-01 09:30:00.000000'),
  (44, 44, 1, 1, 'local', 'schools/1/docs/44/v1_medical_plan_rohan.pdf', 'rohan-allergy-action-plan.pdf', 'application/pdf', 1966, '3c10ec88244f070ed23f3cfbe798bede104dca29c7ea1403a1f1891926d86ec3', 103, 103, '2026-12-05 10:30:00.000000')
ON DUPLICATE KEY UPDATE
  `original_filename` = VALUES(`original_filename`),
  `mime_type` = VALUES(`mime_type`),
  `byte_size` = VALUES(`byte_size`),
  `sha256_checksum` = VALUES(`sha256_checksum`);

UPDATE `dms_documents` SET `current_version_id` = 40 WHERE `document_id` = 40;
UPDATE `dms_documents` SET `current_version_id` = 41 WHERE `document_id` = 41;
UPDATE `dms_documents` SET `current_version_id` = 42 WHERE `document_id` = 42;
UPDATE `dms_documents` SET `current_version_id` = 43 WHERE `document_id` = 43;
UPDATE `dms_documents` SET `current_version_id` = 44 WHERE `document_id` = 44;

INSERT INTO `dms_entity_links` (
  `link_id`, `school_id`, `document_id`, `entity_type`, `entity_id`, `created_by_prime_id`, `created_at`
) VALUES
  (40, 1, 40, 'gallery', 1, 104, '2026-12-10 10:00:00.000000'),
  (41, 1, 41, 'gallery', 1, 105, '2026-12-11 10:00:00.000000'),
  (42, 1, 42, 'school_bus', 1, 115, '2026-12-01 09:00:00.000000'),
  (43, 1, 43, 'school_bus', 2, 115, '2026-12-01 09:30:00.000000'),
  (44, 1, 44, 'student', 1002, 103, '2026-12-05 10:30:00.000000')
ON DUPLICATE KEY UPDATE
  `entity_type` = VALUES(`entity_type`),
  `entity_id` = VALUES(`entity_id`);

-- ---------------------------------------------------------------------------
-- 2. S4.2 Clubs (Robotics & Eco Clubs) + Events (Annual Science Fair with 3 Itinerary Slots)
-- ---------------------------------------------------------------------------
INSERT INTO `chat` (
  `chat_id`, `school_id`, `chat_type`, `room`, `title`, `description`, `last_message`,
  `total_message_count`, `is_deleted`, `created_by_user_prime_id`, `created_by_user_account_id`,
  `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'group', 'aya-s1-chat-1', 'Grade 5-A Faculty & Parent Announcements', 'Direct & group coordination room for Grade 5-A.', 'Welcome to Term 2!', 2, 0, 104, 3001, 'teacher', '2026-12-10 08:30:00.000000', NOW(6)),
  (2, 2, 'group', 'aya-s2-chat-2', 'Vidyavihar Grade 6-B Faculty Room', 'Direct & group coordination room for Vidyavihar Grade 6-B.', 'Vidyavihar School 2 internal announcement.', 1, 0, 201, 3002, 'teacher', '2026-12-10 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `club` (
  `club_id`, `school_id`, `title`, `category`, `club_abb`, `description`, `meeting_schedule`,
  `has_image`, `image_link`, `cover_document_id`, `room`, `last_message`, `number_of_members`,
  `total_messages_count`, `is_deleted`, `created_by_user_prime_id`, `created_by_user_account_id`,
  `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Robotics & Maker Club', 'stem', 'ROB', 'Hands-on Arduino sensors, line-follower rovers, and sustainable hardware builds.', 'Wednesdays & Fridays, 3:00 PM - 4:15 PM (STEM Lab)', 1, '/api/v1/dms/documents/40/preview', 40, 'aya-s1-club-1', 'Line-follower sensors calibrated for Saturday!', 3, 2, 0, 104, 3001, 'teacher', '2026-12-01 10:00:00.000000', NOW(6)),
  (2, 1, 'Eco & Green Campus Club', 'sustainability', 'ECO', 'Rainwater harvesting audits, kitchen-garden composting, and zero-plastic campus drives.', 'Thursdays, 2:45 PM - 3:45 PM (Botanical Courtyard)', 0, NULL, NULL, 'aya-s1-club-2', 'Compost pit moisture check complete.', 2, 1, 0, 111, 3011, 'teacher', '2026-12-02 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `category` = VALUES(`category`),
  `description` = VALUES(`description`),
  `meeting_schedule` = VALUES(`meeting_schedule`),
  `cover_document_id` = VALUES(`cover_document_id`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `club_members` (
  `club_member_id`, `club_pending_member_id`, `club_id`, `approved_by_admin_id`, `is_admin`, `is_mute`,
  `last_read_messages_count`, `is_deleted`, `user_prime_id`, `user_account_id`, `user_sub_account_type`,
  `date_created`, `date_modified`
) VALUES
  (1, NULL, 1, NULL, 1, 0, 2, 0, 104, 3001, 'teacher', '2026-12-01 10:00:00.000000', NOW(6)),
  (2, NULL, 1, NULL, 0, 0, 2, 0, 101, 1001, 'student', '2026-12-01 10:05:00.000000', NOW(6)),
  (3, NULL, 1, NULL, 0, 0, 1, 0, 102, 1002, 'student', '2026-12-01 10:06:00.000000', NOW(6)),
  (4, NULL, 2, NULL, 1, 0, 1, 0, 111, 3011, 'teacher', '2026-12-02 10:00:00.000000', NOW(6)),
  (5, NULL, 2, NULL, 0, 0, 1, 0, 101, 1001, 'student', '2026-12-02 10:10:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `is_admin` = VALUES(`is_admin`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `club_admins` (
  `club_admin_id`, `club_id`, `is_deleted`, `club_member_id`, `date_created`, `date_modified`
) VALUES
  (1, 1, 0, 1, '2026-12-01 10:00:00.000000', NOW(6)),
  (2, 2, 0, 4, '2026-12-02 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `club_images` (
  `club_image_id`, `club_id`, `image_title`, `image_link`, `document_id`, `is_deleted`,
  `created_by_club_admin_id`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Line-Follower Rover Trial Run', '/api/v1/dms/documents/40/preview', 40, 0, 1, '2026-12-10 10:05:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `image_title` = VALUES(`image_title`),
  `document_id` = VALUES(`document_id`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `aya_events` (
  `event_id`, `school_id`, `event_type`, `event_start_date`, `event_end_date`, `event_title`,
  `event_location`, `event_short_description`, `event_description`, `event_has_image`, `event_image_link`,
  `cover_document_id`, `event_abb`, `is_public`, `location_lat`, `location_lan`, `has_entry_fee`, `entry_fee`,
  `is_expired`, `is_deleted`, `is_live`, `has_itinerary`, `event_attendees_count`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'academic_fair', '2027-01-18 09:00:00.000000', '2027-01-18 15:30:00.000000', 'Annual Science & Innovation Fair 2027',
   'Main Campus Atrium & STEM Wing', 'Student robotics, clean-energy models, and parent interactive demos.',
   'Full-day campus exhibition featuring Grade 5-7 student prototypes, live robotics obstacle trials, and guest alumni jury.',
   1, '/api/v1/dms/documents/41/preview', 41, 'SIF', 1, 19.119700, 72.905100, 0, 0.00,
   0, 0, 1, 1, 3, 105, 4001, 'principal', '2026-12-08 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `event_title` = VALUES(`event_title`),
  `event_location` = VALUES(`event_location`),
  `cover_document_id` = VALUES(`cover_document_id`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `club_events` (`club_event_id`, `club_id`, `event_id`, `date_created`, `date_modified`)
VALUES (1, 1, 1, '2026-12-08 09:05:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE `date_modified` = VALUES(`date_modified`);

INSERT INTO `event_itineraries` (
  `event_itinerary_id`, `event_id`, `title`, `description`, `location`, `sort_order`,
  `start_time`, `end_time`, `is_deleted`, `has_entry_fee`, `entry_fee`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Inauguration & Keynote Demonstration', 'Welcome note by Principal Vikram Nair and solar telemetry launch.', 'Main Auditorium', 1, '2027-01-18 09:00:00.000000', '2027-01-18 10:00:00.000000', 0, 0, 0.00, 105, 4001, 'principal', '2026-12-08 09:10:00.000000', NOW(6)),
  (2, 1, 'Robotics Line-Follower Arena Trials', 'Grade 5 & 6 teams navigate timed obstacle tracks.', 'STEM Lab Wing', 2, '2027-01-18 10:30:00.000000', '2027-01-18 12:30:00.000000', 0, 0, 0.00, 104, 3001, 'teacher', '2026-12-08 09:15:00.000000', NOW(6)),
  (3, 1, 'Parent Open-House & Alumni Jury Awards', 'Interactive parent walkthrough and medal presentation.', 'Main Campus Atrium', 3, '2027-01-18 14:00:00.000000', '2027-01-18 15:30:00.000000', 0, 0, 0.00, 105, 4001, 'principal', '2026-12-08 09:20:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `location` = VALUES(`location`),
  `sort_order` = VALUES(`sort_order`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `event_attendees` (
  `event_attendee_id`, `event_id`, `user_id`, `rsvp_status`, `is_prime`, `is_deleted`, `is_coordinator`, `date_created`, `date_modified`
) VALUES
  (1, 1, 105, 'going', 1, 0, 1, '2026-12-08 09:00:00.000000', NOW(6)),
  (2, 1, 104, 'going', 1, 0, 1, '2026-12-08 09:05:00.000000', NOW(6)),
  (3, 1, 101, 'going', 1, 0, 0, '2026-12-08 09:10:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `rsvp_status` = VALUES(`rsvp_status`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `event_prime_attendees` (
  `event_prime_attendee_id`, `event_id`, `event_attendee_id`, `user_prime_id`, `user_account_id`, `user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 105, 4001, 'principal', '2026-12-08 09:00:00.000000', NOW(6)),
  (2, 1, 2, 104, 3001, 'teacher', '2026-12-08 09:05:00.000000', NOW(6)),
  (3, 1, 3, 101, 1001, 'student', '2026-12-08 09:10:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `event_images` (
  `event_image_id`, `event_id`, `image_title`, `image_link`, `document_id`, `is_deleted`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Annual Science Fair Main Poster', '/api/v1/dms/documents/41/preview', 41, 0, 105, 4001, 'principal', '2026-12-11 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `image_title` = VALUES(`image_title`),
  `document_id` = VALUES(`document_id`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 3. S4.3 Discussion Polls + Flagged `ReviewDiscuss` Post & Flip-News Newspaper
-- ---------------------------------------------------------------------------
INSERT INTO `discuss` (
  `discuss_id`, `school_id`, `discuss_type`, `title`, `category`, `has_message`, `message`,
  `has_poll`, `number_of_options`, `poll_expiry_date`, `has_poll_expired`, `answer_room`,
  `is_deleted`, `is_flagged`, `flag_reviewed`, `flag_count`, `flag_reason`, `flagged_by_prime_id`,
  `moderation_status`, `like_count`, `fav_count`, `messages_count`, `total_vote_count`,
  `created_by_discuss_user_id`, `created_by_prime_id`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'poll', 'Which student showcase theme should lead Science Fair 2027?', 'stem_showcase', 1,
   'Cast your vote for our opening atrium pavilion theme before Friday afternoon!',
   1, 3, DATE_ADD(NOW(6), INTERVAL 14 DAY), 0, 'aya-s1-discuss-1',
   0, 0, 0, 0, NULL, NULL, 'active', 2, 1, 1, 2, NULL, 104, '2026-12-12 09:00:00.000000', NOW(6)),
  (2, 1, 'topic', 'Unverified External Coupon Chain Post', 'general', 1,
   'Click this off-topic gaming coupon link and forward to 10 groups.',
   0, 0, NULL, 0, 'aya-s1-discuss-2',
   0, 1, 0, 1, 'Off-topic promotional chain message in school forum', 101, 'flagged_pending', 0, 0, 0, 0, NULL, 102, '2026-12-14 14:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `category` = VALUES(`category`),
  `message` = VALUES(`message`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `discuss_users` (
  `discuss_user_id`, `discuss_id`, `user_id`, `has_liked`, `is_prime`, `has_flagged`, `flag_reason`,
  `has_answered_poll`, `is_mute`, `is_creator`, `date_created`, `date_modified`
) VALUES
  (1, 1, 104, 1, 1, 0, NULL, 1, 0, 1, '2026-12-12 09:00:00.000000', NOW(6)),
  (2, 1, 101, 1, 1, 0, NULL, 1, 0, 0, '2026-12-12 09:10:00.000000', NOW(6)),
  (3, 2, 102, 0, 1, 0, NULL, 0, 0, 1, '2026-12-14 14:00:00.000000', NOW(6)),
  (4, 2, 101, 0, 1, 1, 'Off-topic promotional chain message in school forum', 0, 0, 0, '2026-12-14 14:15:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `date_modified` = VALUES(`date_modified`);

UPDATE `discuss` SET `created_by_discuss_user_id` = 1 WHERE `discuss_id` = 1;
UPDATE `discuss` SET `created_by_discuss_user_id` = 3 WHERE `discuss_id` = 2;

INSERT INTO `discuss_user_prime` (
  `discuss_user_prime_id`, `discuss_user_id`, `discuss_id`, `user_prime_id`, `user_account_id`,
  `user_sub_account_type`, `is_creator`, `is_fav`, `date_created`
) VALUES
  (1, 1, 1, 104, 3001, 'teacher', 1, 1, '2026-12-12 09:00:00.000000'),
  (2, 2, 1, 101, 1001, 'student', 0, 0, '2026-12-12 09:10:00.000000'),
  (3, 3, 2, 102, 1002, 'student', 1, 0, '2026-12-14 14:00:00.000000')
ON DUPLICATE KEY UPDATE
  `user_prime_id` = VALUES(`user_prime_id`);

INSERT INTO `discuss_polls` (
  `discuss_poll_id`, `discuss_id`, `title`, `vote_count`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Clean Solar & Micro-Grid Campus', 1, '2026-12-12 09:00:00.000000', NOW(6)),
  (2, 1, 'Autonomous Rescue Robotics', 1, '2026-12-12 09:00:00.000000', NOW(6)),
  (3, 1, 'Urban Rainwater & Hydroponics', 0, '2026-12-12 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `discuss_user_votes` (
  `discuss_user_vote_id`, `discuss_user_id`, `discuss_poll_id`, `date_created`
) VALUES
  (1, 1, 1, '2026-12-12 09:01:00.000000'),
  (2, 2, 2, '2026-12-12 09:11:00.000000')
ON DUPLICATE KEY UPDATE
  `discuss_poll_id` = VALUES(`discuss_poll_id`);

INSERT INTO `news_authorisers` (`news_authoriser_id`, `is_student`, `date_created`)
VALUES (1, 0, '2026-12-10 09:00:00.000000')
ON DUPLICATE KEY UPDATE `is_student` = VALUES(`is_student`);

INSERT INTO `news` (
  `news_id`, `student_id`, `school_class_id`, `school_div_id`, `school_id`, `edition`, `status`,
  `is_deleted`, `is_published`, `room`, `article_headline`, `summary`, `article_headline_image_link`,
  `cover_document_id`, `author_prime_id`, `author_role`, `is_reviewed`, `review_message`,
  `review_left_by_authoriser_id`, `moderated_by_prime_id`, `moderated_at`, `is_submitted`, `date_created`, `date_modified`
) VALUES
  (1, NULL, 1, 1, 1, 'campus_buzz', 'published', 0, 1, 'aya-s1-news-1',
   'Campus Buzz Issue #12: Rooftop Solar Meter, Robotics Rover Wins & Reading Week',
   'Three-page flip edition covering our December sustainability milestone and student innovation labs.',
   '/api/v1/dms/documents/41/preview', 41, 111, 'teacher', 1, 'Approved for December campus edition.',
   1, 105, '2026-12-13 10:00:00.000000', 1, '2026-12-13 09:30:00.000000', NOW(6)),
  (2, 1001, 1, 1, 1, 'school_news', 'pending_review', 0, 0, 'aya-s1-news-2',
   'How Grade 5-A Built a Truss Bridge Supporting 10 Kilograms',
   'Student reporter Asha Patel documents geometry triangles and load testing in Room 101.',
   '/api/v1/dms/documents/40/preview', 40, 101, 'student', 0, NULL,
   NULL, NULL, NULL, 1, '2026-12-16 11:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `article_headline` = VALUES(`article_headline`),
  `summary` = VALUES(`summary`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `news_pages` (
  `news_page_id`, `news_id`, `page_number`, `headline`, `has_image`, `image_link`, `image_document_id`,
  `has_text`, `text`, `is_flagged`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 'Page 1: Rooftop Solar Cuts Grid Draw by 38%', 1, '/api/v1/dms/documents/41/preview', 41, 1,
   'Aya Demo Academy generated 1,420 kWh of clean rooftop solar energy this month, powering both STEM laboratories and classroom projectors.', 0, 0, '2026-12-13 09:30:00.000000', NOW(6)),
  (2, 1, 2, 'Page 2: Robotics Club Calibrates Dual-IR Line Rover', 1, '/api/v1/dms/documents/40/preview', 40, 1,
   'Fifteen Grade 5 builders tested PID turn curves on a 12-meter track ahead of the January Science & Innovation Fair.', 0, 0, '2026-12-13 09:31:00.000000', NOW(6)),
  (3, 1, 3, 'Page 3: Storytelling Marathon & Alumni Book Drive', 0, NULL, NULL, 1,
   'Batch 2024 and 2025 alumni donated 120 illustrated science and literature titles to our Junior Kids reading corner.', 0, 0, '2026-12-13 09:32:00.000000', NOW(6)),
  (4, 2, 1, 'Page 1: Triangles Distribute Compression Cleanly', 1, '/api/v1/dms/documents/40/preview', 40, 1,
   'Using craft sticks and PVA joints, our four-student team compared Warren and Pratt truss spans.', 0, 0, '2026-12-16 11:00:00.000000', NOW(6)),
  (5, 2, 2, 'Page 2: Load Test Results & Next Week Redesign', 0, NULL, NULL, 1,
   'The 40 cm Warren span held 10.4 kg before lateral buckling, inspiring double cross-bracing for the fair.', 0, 0, '2026-12-16 11:01:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `page_number` = VALUES(`page_number`),
  `headline` = VALUES(`headline`),
  `text` = VALUES(`text`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `news_published` (
  `news_published_id`, `news_authoriser_id`, `news_id`, `like_count`, `comment_count`, `fav_count`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1, 1, 1, '2026-12-13 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `news_likes` (
  `news_like_id`, `news_published_id`, `user_id`, `is_deleted`, `is_prime`, `date_created`, `date_modified`
) VALUES
  (1, 1, 101, 0, 1, '2026-12-13 11:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE `is_deleted` = 0;

INSERT INTO `news_favorites` (
  `news_favorite_id`, `user_prime_id`, `news_published_id`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 101, 1, 0, '2026-12-13 11:01:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE `is_deleted` = 0;

-- ---------------------------------------------------------------------------
-- 4. S4.4 14-Tab Public Guest School Microsite (Mumbai & Pune Coordinates) + 2 `Google Schools` Leads
-- ---------------------------------------------------------------------------
UPDATE `guest_schools`
SET `city` = 'Mumbai',
    `board` = 'CBSE',
    `fee_band` = 'INR 22,000 - 26,000 / year',
    `address` = '100 Vidya Vihar Marg, Powai, Mumbai 400076',
    `public_email` = 'admissions.mumbai@aya.example.test',
    `office_hours` = 'Mon - Sat, 8:30 AM - 4:00 PM IST',
    `lat` = 19.119700,
    `lan` = 72.905100,
    `principal` = 'Vikram Nair',
    `vice_principal` = 'Kabir Sharma',
    `courses_fees_json` = JSON_OBJECT(
      'board', 'CBSE',
      'academic_year', '2026-27',
      'fee_band', 'INR 22,000 - 26,000 / year',
      'scholarships_available', TRUE,
      'programs', JSON_ARRAY(
        JSON_OBJECT('program', 'Early Years Visual OS (Kindergarten)', 'annual_fee_inr', 22000, 'seats', 40),
        JSON_OBJECT('program', 'Primary Foundation (Grades 1-4)', 'annual_fee_inr', 24000, 'seats', 120),
        JSON_OBJECT('program', 'Middle School STEM & Humanities (Grades 5-8)', 'annual_fee_inr', 26000, 'seats', 120)
      )
    ),
    `enquire_config_json` = JSON_OBJECT(
      'accepts_enquiries', TRUE,
      'academic_year', '2027-28',
      'supported_grades', JSON_ARRAY('Kindergarten', 'Grade 1', 'Grade 2', 'Grade 3', 'Grade 4', 'Grade 5', 'Grade 6', 'Grade 7', 'Grade 8', 'Grade 9', 'Grade 10', 'Grade 11', 'Grade 12'),
      'response_sla_hours', 24
    )
WHERE `guest_school_id` = 1;

UPDATE `guest_schools`
SET `city` = 'Pune',
    `board` = 'ICSE',
    `fee_band` = 'INR 28,000 - 32,000 / year',
    `address` = '200 Vidyavihar Knowledge Park, Baner, Pune 411045',
    `public_email` = 'admissions.pune@aya.example.test',
    `office_hours` = 'Mon - Fri, 9:00 AM - 4:30 PM IST',
    `lat` = 18.520430,
    `lan` = 73.856743,
    `principal` = 'Ananya Rao'
WHERE `guest_school_id` = 2;

INSERT INTO `guest_home` (
  `guest_home_id`, `guest_school_id`, `title`, `description`, `image`, `document_id`, `is_deleted`,
  `date_created`, `date_modified`, `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`
) VALUES
  (1, 1, 'Teach. Learn. Manage. Welcome to Aya Demo Academy', 'A modern K-12 Mumbai campus combining hands-on STEM labs, bilingual literature studios, and transparent parent partnerships.', '/api/v1/dms/documents/41/preview', 41, 0, '2026-12-01 09:00:00.000000', NOW(6), 106, 5001, 'school_admin'),
  (2, 1, '100% Solar-Powered Maker & Robotics Studios', 'Dedicated robotics, visual mathematics, and safe live interactive digital classrooms for every division.', '/api/v1/dms/documents/40/preview', 40, 0, '2026-12-01 09:05:00.000000', NOW(6), 106, 5001, 'school_admin')
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `description` = VALUES(`description`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `guest_founders` (
  `guest_founder_id`, `guest_school_id`, `name`, `title`, `description`, `founder_message`, `image`, `document_id`,
  `is_deleted`, `date_created`, `date_modified`, `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`
) VALUES
  (1, 1, 'Anand Kulkarni', 'Managing Trustee & Co-Founder', 'Three decades building accessible neighbourhood science and arts schools across Maharashtra.', 'Every child deserves joyful classrooms, curious mentors, and zero-jargon parent transparency.', NULL, NULL, 0, '2026-12-01 09:00:00.000000', NOW(6), 106, 5001, 'school_admin')
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`),
  `founder_message` = VALUES(`founder_message`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `guest_principals` (
  `guest_principal_id`, `guest_school_id`, `name`, `title`, `description`, `principal_message`, `image`, `document_id`,
  `is_deleted`, `date_created`, `date_modified`, `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`
) VALUES
  (1, 1, 'Vikram Nair', 'Principal (M.Sc. Physics, M.Ed.)', '18 years leading inquiry-driven middle and secondary schools.', 'We balance conceptual mastery with athletics, makerspaces, and strong community values.', NULL, NULL, 0, '2026-12-01 09:00:00.000000', NOW(6), 106, 5001, 'school_admin')
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`),
  `principal_message` = VALUES(`principal_message`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `guest_teachers` (
  `guest_teacher_id`, `guest_school_id`, `name`, `title`, `description`, `image`, `document_id`,
  `is_deleted`, `date_created`, `date_modified`, `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`
) VALUES
  (1, 1, 'Kabir Sharma', 'Senior Mathematics & Robotics Mentor', 'Leads visual fraction workshops, Olympiad problem circles, and the Robotics Club.', NULL, NULL, 0, '2026-12-01 09:00:00.000000', NOW(6), 106, 5001, 'school_admin'),
  (2, 1, 'Priya Deshmukh', 'English Literature & Debate Faculty', 'Guides reading fluency, Campus Buzz student journalism, and storytelling studios.', NULL, NULL, 0, '2026-12-01 09:00:00.000000', NOW(6), 106, 5001, 'school_admin')
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`),
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `guest_staff` (
  `guest_staff_id`, `guest_school_id`, `name`, `title`, `description`, `image`, `document_id`,
  `is_deleted`, `date_created`, `date_modified`, `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`
) VALUES
  (1, 1, 'Neha Joshi', 'Admissions & Student Services Desk', 'Supports visiting families with campus tours, checklists, and scholarship queries.', NULL, NULL, 0, '2026-12-01 09:00:00.000000', NOW(6), 106, 5001, 'school_admin'),
  (2, 1, 'Rajesh Sawant', 'Campus Safety & Student Transit Lead', 'Oversees GPS-verified school buses, RTO compliance, and campus safety drills.', NULL, NULL, 0, '2026-12-01 09:00:00.000000', NOW(6), 106, 5001, 'school_admin')
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`),
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `guest_alumni` (
  `guest_alumni_id`, `guest_school_id`, `name`, `occupation`, `batch`, `image`, `document_id`, `description`,
  `priority`, `is_deleted`, `is_active_ex_student`, `date_created`, `date_modified`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`
) VALUES
  (1, 1, 'Sana Shaikh', 'B.Tech Computer Science, IIT Bombay', 2024, NULL, NULL, 'National Math Olympiad finalist and weekend mentor to our Grade 5 STEM club.', 1, 0, 1, '2026-12-01 09:00:00.000000', NOW(6), 106, 5001, 'school_admin'),
  (2, 1, 'Arjun Deshpande', 'Industrial Design Undergraduate, NID Ahmedabad', 2025, NULL, NULL, 'Designed solar water-purifier showcase models during his senior year.', 2, 0, 1, '2026-12-01 09:00:00.000000', NOW(6), 106, 5001, 'school_admin')
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`),
  `occupation` = VALUES(`occupation`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `guest_school_gallery` (
  `guest_school_image_id`, `guest_school_id`, `title`, `description`, `image`, `document_id`,
  `is_deleted`, `date_created`, `date_modified`, `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`
) VALUES
  (1, 1, 'STEM & Robotics Studio', 'Grade 5 autonomous rover testing track.', '/api/v1/public/schools/1/gallery/1/image', 40, 0, '2026-12-10 10:00:00.000000', NOW(6), 106, 5001, 'school_admin'),
  (2, 1, 'Annual Science & Innovation Fair', 'Campus atrium science showcase.', '/api/v1/public/schools/1/gallery/2/image', 41, 0, '2026-12-11 10:00:00.000000', NOW(6), 106, 5001, 'school_admin')
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `image` = VALUES(`image`),
  `document_id` = VALUES(`document_id`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `guest_reviews` (
  `guest_review_id`, `guest_school_id`, `user_id`, `is_prime`, `title`, `description`, `stars`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 1, 103, 1, 'Warm Teachers & Transparent Parent App', 'Instant timetable updates, clear fee receipts, and wonderful hands-on science projects.', 5, 0, '2026-12-10 12:00:00.000000', NOW(6)),
  (2, 2, 201, 1, 'Strong Middle-School Science Labs', 'Well-equipped Pune campus with dedicated lab sessions.', 4, 0, '2026-12-10 12:30:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `stars` = VALUES(`stars`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `guest_contacts` (
  `guest_contact_id`, `guest_school_id`, `type`, `name`, `description`, `is_deleted`,
  `date_created`, `date_modified`, `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`
) VALUES
  (1, 1, 'admissions', 'Admissions Helpdesk', '+910000000100 | admissions.mumbai@aya.example.test', 0, '2026-12-01 09:00:00.000000', NOW(6), 106, 5001, 'school_admin'),
  (2, 1, 'transport', 'Transit & Bus Control Desk', '+910000000015 | Gate 2 Dispatch Office (7:00 AM - 4:30 PM)', 0, '2026-12-01 09:05:00.000000', NOW(6), 106, 5001, 'school_admin')
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`),
  `description` = VALUES(`description`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `vacancy_guest_school` (
  `vacancy_guest_school_id`, `vacancy_id`, `guest_school_id`, `created_by_user_prime_id`,
  `created_by_user_account_id`, `created_by_user_sub_account_type`, `closed_by_user_prime_id`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 105, 4001, 'principal', NULL, '2026-12-05 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `aya_google_school_leads` (
  `lead_id`, `school_name`, `city`, `address`, `lat`, `lng`, `phone`, `website`,
  `lead_status`, `notes`, `converted_guest_school_id`, `created_by_prime_id`, `is_deleted`, `created_at`, `updated_at`
) VALUES
  (1, 'Sahyadri Vidya Mandir', 'Mumbai', 'Plot 18, Hiranandani Gardens, Powai, Mumbai', 19.117600, 72.906000, '+910000000301', 'https://sahyadri.aya.example.test', 'contacted', 'Principal requested Live Video + UPI fee demo next Tuesday.', NULL, 118, 0, '2026-12-12 10:00:00.000000', NOW(6)),
  (2, 'Deccan Heritage Academy', 'Pune', '42 Prabhat Road, Deccan Gymkhana, Pune', 18.516700, 73.836200, '+910000000302', 'https://deccan.aya.example.test', 'demo_scheduled', '350-student K-10 school evaluating DMS 2.0 & Bus tracking.', NULL, 118, 0, '2026-12-14 11:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `school_name` = VALUES(`school_name`),
  `lead_status` = VALUES(`lead_status`),
  `is_deleted` = 0,
  `updated_at` = VALUES(`updated_at`);

-- ---------------------------------------------------------------------------
-- 5. S4.5 2 School Buses, Drivers, Route Stops & Assigned Students (`location_tracking = 0` OFF by default!)
-- ---------------------------------------------------------------------------
UPDATE `school_bus`
SET `registration_number` = 'MH-03-AB-1041',
    `route_title` = 'North Powai - Lakeside - Main Gate',
    `lat` = 19.082500,
    `lan` = 72.881200,
    `route_status` = 'on_route',
    `speed_kmh` = 24.50,
    `heading` = 135.00,
    `last_ping_at` = NOW(6)
WHERE `school_bus_id` = 1;

INSERT INTO `school_bus` (
  `school_bus_id`, `school_id`, `bus_name`, `bus_abb`, `registration_number`, `route_title`,
  `is_deleted`, `is_operational`, `has_driver`, `capacity`, `manufacture_name`, `model_name`,
  `lat`, `lan`, `route_status`, `speed_kmh`, `heading`, `last_ping_at`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`,
  `date_of_manufacture`, `date_created`, `date_modified`
) VALUES
  (2, 1, 'Bus 02 - East Harbor Route', 'B02', 'MH-03-AB-2088', 'Vikhroli Parksite - Ghatkopar East - Main Gate',
   0, 1, 1, 36, 'Ashok Leyland', 'Sunshine Midi', 19.071400, 72.899100, 'idle', 0.00, 0.00, NOW(6),
   115, 6004, 'staff_type_d', '2023-06-15', '2026-12-01 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `bus_name` = VALUES(`bus_name`),
  `registration_number` = VALUES(`registration_number`),
  `route_title` = VALUES(`route_title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `school_bus_drivers` (
  `school_bus_driver_id`, `school_id`, `school_bus_id`, `staff_id`, `driver_name`, `driver_phone`,
  `license_number`, `license_document_id`, `is_deleted`, `created_by_user_prime_id`,
  `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 6004, 'Rajesh Sawant', '+910000000015', 'MH03-20160098123', 42, 0, 115, 6004, 'staff_type_d', '2026-12-01 09:00:00.000000', NOW(6)),
  (2, 1, 2, NULL, 'Mahesh Kadam', '+910000000043', 'MH03-20180044190', 43, 0, 115, 6004, 'staff_type_d', '2026-12-01 09:30:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `driver_name` = VALUES(`driver_name`),
  `license_document_id` = VALUES(`license_document_id`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `aya_school_bus_stops` (
  `stop_id`, `school_id`, `school_bus_id`, `stop_order`, `stop_name`, `lat`, `lng`, `pickup_time`, `drop_time`, `is_deleted`, `created_at`, `updated_at`
) VALUES
  (1, 1, 1, 1, 'North Park Gate', 19.089200, 72.885400, '07:45', '15:10', 0, '2026-12-01 09:00:00.000000', NOW(6)),
  (2, 1, 1, 2, 'Lakeside Promenade Circle', 19.082500, 72.881200, '07:55', '15:00', 0, '2026-12-01 09:00:00.000000', NOW(6)),
  (3, 1, 1, 3, 'Aya Demo Academy Main Gate', 19.119700, 72.905100, '08:15', '14:40', 0, '2026-12-01 09:00:00.000000', NOW(6)),
  (4, 1, 2, 1, 'East Harbor Garden', 19.071400, 72.899100, '07:50', '15:05', 0, '2026-12-01 09:30:00.000000', NOW(6)),
  (5, 1, 2, 2, 'Aya Demo Academy Main Gate', 19.119700, 72.905100, '08:15', '14:40', 0, '2026-12-01 09:30:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `stop_name` = VALUES(`stop_name`),
  `lat` = VALUES(`lat`),
  `lng` = VALUES(`lng`),
  `is_deleted` = 0,
  `updated_at` = VALUES(`updated_at`);

INSERT INTO `school_bus_students` (
  `school_bus_student_id`, `school_bus_id`, `school_id`, `student_id`, `stop_id`, `is_deleted`, `date_created`
) VALUES
  (1, 1, 1, 1001, 1, 0, '2026-12-01 09:10:00.000000'),
  (2, 1, 1, 1002, 2, 0, '2026-12-01 09:11:00.000000'),
  (3, 2, 1, 1010, 4, 0, '2026-12-01 09:35:00.000000'),
  (10, 1, 1, 1020, 1, 0, '2026-12-01 09:12:00.000000'),
  (11, 1, 1, 1021, 1, 0, '2026-12-01 09:13:00.000000'),
  (12, 1, 1, 1022, 2, 0, '2026-12-01 09:14:00.000000'),
  (13, 1, 1, 1034, 1, 0, '2026-12-01 09:15:00.000000'),
  (14, 1, 1, 1035, 2, 0, '2026-12-01 09:16:00.000000'),
  (15, 1, 1, 1036, 2, 0, '2026-12-01 09:17:00.000000')
ON DUPLICATE KEY UPDATE
  `stop_id` = VALUES(`stop_id`),
  `is_deleted` = 0;

-- Privacy Critical (`ADR-P07`): Default `location_tracking = 0` OFF until verified Guardian explicitly opts in!
UPDATE `prime_students`
SET `location_tracking` = 0,
    `location_consent_by_prime_id` = NULL,
    `location_consent_updated_at` = NULL
WHERE `student_id` IN (1001, 1002, 1010);

-- ---------------------------------------------------------------------------
-- 6. S4.6 Detailed Medical Emergencies, Multi-Tier Approvals & Founder Support Ticket
-- ---------------------------------------------------------------------------
UPDATE `medical_emergency_students`
SET `chronic_conditions` = 'None',
    `medications` = 'None',
    `emergency_instructions` = 'Contact mother Meera Patel immediately; campus infirmary first-aid authorized.',
    `primary_contact_name` = 'Meera Patel (Mother)',
    `primary_contact_phone` = '+910000000003',
    `secondary_contact_name` = 'Kiran Patel (Uncle)',
    `secondary_contact_phone` = '+910000000081',
    `action_plan_document_id` = NULL,
    `date_modified` = NOW(6)
WHERE `medical_emergency_student_id` = 1;

UPDATE `medical_emergency_students`
SET `chronic_conditions` = 'Mild childhood exercise-induced asthma',
    `medications` = 'Salbutamol metered-dose inhaler (kept in nurse office)',
    `emergency_instructions` = 'Administer 2 puffs via spacer if wheezing; strictly avoid peanut snacks; call Guardian Meera Patel.',
    `primary_contact_name` = 'Meera Patel (Mother)',
    `primary_contact_phone` = '+910000000003',
    `secondary_contact_name` = 'Dr. K. Verma Clinic',
    `secondary_contact_phone` = '+910000000091',
    `action_plan_document_id` = 44,
    `date_modified` = NOW(6)
WHERE `medical_emergency_student_id` = 2;

UPDATE `medical_emergency_employees`
SET `chronic_conditions` = 'None',
    `medications` = 'None',
    `emergency_instructions` = 'Notify spouse Priya Sharma and campus administrative desk.',
    `secondary_contact_name` = 'Dev Mehta (Campus Admin)',
    `secondary_contact_phone` = '+910000000006',
    `date_modified` = NOW(6)
WHERE `medical_emergency_employee_id` = 1;

INSERT INTO `medical_emergency_employees` (
  `medical_emergency_employee_id`, `employee_id`, `family_doctor_name`, `family_doctor_phone_number`,
  `blood_group`, `allergies`, `special_needs`, `chronic_conditions`, `medications`, `emergency_instructions`,
  `emergency_contact_name`, `emergency_contact_phone_number`, `secondary_contact_name`, `secondary_contact_phone`,
  `action_plan_document_id`, `date_created`, `date_modified`
) VALUES
  (3, 15, 'Dr. S. Kulkarni', '+910000000096', 'O+', 'None', 'None', 'None', 'None',
   'Contact transport desk backup coordinator and spouse Sunita Sawant.',
   'Sunita Sawant', '+910000000097', 'Dev Mehta', '+910000000006', NULL, '2026-12-01 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `family_doctor_name` = VALUES(`family_doctor_name`),
  `emergency_contact_name` = VALUES(`emergency_contact_name`),
  `blood_group` = VALUES(`blood_group`),
  `emergency_instructions` = VALUES(`emergency_instructions`),
  `date_modified` = VALUES(`date_modified`);

-- Multi-Tier Approval Center Pending Items (Principal, Class Teacher, HR, Supervisor, Leave)
INSERT INTO `request_principal` (
  `request_principal_id`, `school_id`, `title`, `description`, `is_replied`, `is_approved`, `is_deleted`,
  `replied_by_principal_id`, `reply_title`, `reply_description`, `created_by_user_prime_id`,
  `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_replied`, `date_created`, `date_modified`
) VALUES
  (3, 1, 'Science Fair Robotics Arena Foam Mats', 'Requesting petty-cash approval for 12 interlocking arena mats in STEM Wing.', 0, NULL, 0, NULL, NULL, NULL, 104, 3001, 'teacher', NULL, '2026-12-16 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `request_class_teacher` (
  `request_class_teacher_id`, `school_id`, `class_teacher_id`, `title`, `description`, `is_replied`, `is_approved`,
  `is_deleted`, `reply_title`, `reply_description`, `created_by_user_prime_id`, `created_by_user_account_id`,
  `created_by_user_sub_account_type`, `is_leave_application`, `start_date`, `end_date`, `date_replied`, `date_created`, `date_modified`
) VALUES
  (2, 1, 1, 'Front-Row Seating Request for Board Visibility', 'Requesting front-bench seating for Rohan while new spectacles arrive.', 0, NULL, 0, NULL, NULL, 103, 2002, 'guardian', 0, NULL, NULL, NULL, '2026-12-16 09:30:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `request_hr` (
  `hr_request_id`, `school_id`, `title`, `description`, `is_replied`, `is_approved`, `is_deleted`,
  `replied_by_hr_id`, `reply_title`, `reply_description`, `created_by_user_prime_id`,
  `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_replied`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Employment Experience & Address Proof Certificate', 'Requesting HR service confirmation letter for passport renewal.', 0, NULL, 0, NULL, NULL, NULL, 111, 3011, 'teacher', NULL, '2026-12-16 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `request_supervisor` (
  `request_supervisor_id`, `school_id`, `title`, `description`, `is_replied`, `is_approved`, `is_deleted`,
  `reply_title`, `reply_description`, `supervisor_employee_id`, `created_by_user_prime_id`,
  `created_by_user_account_id`, `created_by_user_sub_account_type`, `date_replied`, `date_created`, `date_modified`
) VALUES
  (1, 1, 'Gate 2 Morning Bus Marshalling Cones', 'Requesting 8 reflective cones for Bus 01 & Bus 02 morning drop-off lane.', 0, NULL, 0, NULL, NULL, 2, 115, 6004, 'staff_type_d', NULL, '2026-12-16 10:30:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `request_hr_leave_application` (
  `hr_request_leave_application_id`, `school_id`, `title`, `description`, `start_date`, `end_date`,
  `is_replied`, `is_approved`, `is_deleted`, `replied_by_hr_id`, `reply_title`, `reply_description`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`,
  `date_replied`, `date_created`, `date_modified`
) VALUES
  (2, 1, 'Half-Day Personal Bank Visit Leave', 'Requesting afternoon leave post-lunch period.', '2027-01-14', '2027-01-14', 0, NULL, 0, NULL, NULL, NULL, 111, 3011, 'teacher', NULL, '2026-12-16 11:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- Update & seed Founder Support Desk (`client_support` wired to `support_founder` thread)
UPDATE `client_support`
SET `school_id` = 1,
    `category` = 'onboarding',
    `status` = 'open'
WHERE `client_support_id` = 1;

UPDATE `client_support`
SET `school_id` = 2,
    `category` = 'onboarding',
    `status` = 'open'
WHERE `client_support_id` = 2;

INSERT INTO `client_support` (
  `client_support_id`, `school_id`, `category`, `client_support_title`, `client_support_description`,
  `client_support_room`, `client_support_has_image`, `client_support_urgency_level`, `status`,
  `user_account_type`, `client_support_is_closed`, `is_deleted`, `is_prime`, `last_message`,
  `total_message_count`, `created_by_client_support_user_id`, `closed_by_client_support_user_id`,
  `client_support_date_created`, `client_support_date_modified`, `client_support_date_closed`
) VALUES
  (3, 1, 'founder_desk', 'Campus Priority Support: Bus 02 Route Pin & School Website Setup',
   'Confirming OpenStreetMap pin coordinates and microsite custom brochure link before admissions open.',
   'support-room-3', 0, 3, 'in_progress', 'principal', 0, 0, 1,
   'Coordinates verified on Mumbai Powai map; ready for admissions launch!', 2, NULL, NULL,
   '2026-12-17 09:00:00.000000', NOW(6), NULL)
ON DUPLICATE KEY UPDATE
  `school_id` = VALUES(`school_id`),
  `client_support_title` = VALUES(`client_support_title`),
  `status` = VALUES(`status`),
  `is_deleted` = 0,
  `client_support_date_modified` = VALUES(`client_support_date_modified`);

INSERT INTO `client_support_users` (
  `client_support_user_id`, `client_support_id`, `user_id`, `is_prime`, `mute_by_user`,
  `message_read_count`, `is_creator`, `date_created`, `date_modified`
) VALUES
  (3, 3, 105, 1, 0, 2, 1, '2026-12-17 09:00:00.000000', NOW(6)),
  (4, 3, 118, 1, 0, 2, 0, '2026-12-17 09:10:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `date_modified` = VALUES(`date_modified`);

UPDATE `client_support` SET `created_by_client_support_user_id` = 3 WHERE `client_support_id` = 3;

INSERT INTO `client_support_prime_users` (
  `client_support_prime_user_id`, `client_support_user_id`, `client_support_id`, `user_prime_id`, `user_account_id`, `user_sub_account_type`
) VALUES
  (3, 3, 3, 105, 4001, 'principal'),
  (4, 4, 3, 118, 10, 'main_admin')
ON DUPLICATE KEY UPDATE `user_prime_id` = VALUES(`user_prime_id`);

INSERT INTO `client_support_messages` (
  `client_support_message_id`, `client_support_user_id`, `client_support_id`, `message_firebase_id`, `message_text`, `message_type`, `date_created`
) VALUES
  (2, 3, 3, NULL, 'Confirming OpenStreetMap pin coordinates and microsite custom brochure link before admissions open.', 'text', '2026-12-17 09:00:00.000000'),
  (3, 4, 3, NULL, 'Coordinates verified on Mumbai Powai map; ready for admissions launch!', 'text', '2026-12-17 09:12:00.000000')
ON DUPLICATE KEY UPDATE `message_text` = VALUES(`message_text`);

-- ---------------------------------------------------------------------------
-- 7. S4.1 Unified 12-Context Threads & Messages (`aya_context_threads` + `aya_context_messages`)
--    Seeds active threads across ALL 12 contexts in School 1 + 1 isolated thread in School 2!
-- ---------------------------------------------------------------------------
INSERT INTO `aya_context_threads` (
  `thread_id`, `school_id`, `context_type`, `context_id`, `title`, `chat_active`,
  `participant_prime_ids_json`, `message_count`, `last_message_preview`, `created_by_prime_id`,
  `is_deleted`, `created_at`, `updated_at`
) VALUES
  (1, 1, 'direct_group', 1, 'Grade 5-A Faculty & Parent Announcements', 1, NULL, 2, 'Thank you Mr. Kabir! Noted for Monday.', 104, 0, '2026-12-10 08:30:00.000000', NOW(6)),
  (2, 1, 'lecture_doubt', 1, 'Fractions & Decimals Lecture Doubt Thread', 1, NULL, 1, 'Remember to multiply numerator and denominator by the same factor.', 104, 0, '2026-12-10 09:15:00.000000', NOW(6)),
  (3, 1, 'live_session', 3, 'Storytelling & Reading Fluency Live Classroom Chat', 1, NULL, 1, 'Welcome everyone! Keep your story notebooks ready.', 111, 0, '2026-12-11 10:00:00.000000', NOW(6)),
  (4, 1, 'enquiry', 1, 'School Bus Route Inquiry (#1)', 1, NULL, 1, 'Route B stops at North Park Gate at 07:45 AM.', 103, 0, '2026-12-10 09:05:00.000000', NOW(6)),
  (5, 1, 'club', 1, 'Robotics & Maker Club Lounge', 1, NULL, 2, 'Line-follower sensors calibrated for Saturday!', 104, 0, '2026-12-01 10:00:00.000000', NOW(6)),
  (6, 1, 'event', 1, 'Annual Science & Innovation Fair 2027 Chat', 1, NULL, 1, 'Stall layout map uploaded to Event Gallery.', 105, 0, '2026-12-08 09:30:00.000000', NOW(6)),
  (7, 1, 'news', 1, 'Campus Buzz Issue #12 Reader Comments', 1, NULL, 1, 'Amazing rooftop solar milestone!', 101, 0, '2026-12-13 11:05:00.000000', NOW(6)),
  (8, 1, 'discuss', 1, 'Science Fair 2027 Theme Poll Discussion', 1, NULL, 1, 'Rescue robotics obstacle track will be awesome for parents to try!', 101, 0, '2026-12-12 09:15:00.000000', NOW(6)),
  (9, 1, 'assign_task', 1, 'Term 2 Admissions Dossier & TC Vault Audit', 1, NULL, 1, 'Batch 1 Grade 5 birth certificates verified in DMS.', 112, 0, '2026-12-15 09:30:00.000000', NOW(6)),
  (10, 1, 'project_plan', 1, 'Annual STEM & Literary Showcase 2027 Plan Chat', 1, NULL, 1, 'Mathematics & Reading showcase rubrics finalized.', 105, 0, '2026-12-12 10:15:00.000000', NOW(6)),
  (11, 1, 'vacancy', 1, 'Middle School Mathematics Faculty Q&A', 1, NULL, 1, 'Demo lecture topic is Equivalent Fractions (20 mins).', 105, 0, '2026-12-11 09:06:00.000000', NOW(6)),
  (12, 1, 'support_founder', 3, 'Campus Priority Support: Bus 02 Route Pin & School Website Setup', 1, NULL, 2, 'Coordinates verified on Mumbai Powai map; ready for admissions launch!', 105, 0, '2026-12-17 09:00:00.000000', NOW(6)),
  (13, 2, 'direct_group', 2, 'Vidyavihar Grade 6-B Faculty Room', 1, NULL, 1, 'Vidyavihar School 2 internal announcement.', 201, 0, '2026-12-10 09:00:00.000000', NOW(6)),
  (14, 1, 'club', 2, 'Eco & Green Campus Club Lounge', 1, NULL, 1, 'Compost pit moisture check complete.', 111, 0, '2026-12-02 10:00:00.000000', NOW(6)),
  (15, 1, 'support_founder', 1, 'Bulk Timetable Import Question', 1, NULL, 1, 'Shared CSV template link.', 106, 0, '2026-12-12 09:05:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `is_deleted` = 0,
  `updated_at` = VALUES(`updated_at`);

INSERT INTO `aya_context_messages` (
  `message_id`, `thread_id`, `school_id`, `sender_user_id`, `sender_prime_id`,
  `sender_name`, `sender_role`, `body`, `attachment_document_id`, `is_deleted`, `created_at`
) VALUES
  (1, 1, 1, 104, 104, 'Kabir Sharma', 'teacher', 'Welcome to Term 2! Geometry protractors are needed starting Monday.', NULL, 0, '2026-12-10 08:31:00.000000'),
  (2, 1, 1, 103, 103, 'Meera Patel', 'guardian', 'Thank you Mr. Kabir! Noted for Monday.', NULL, 0, '2026-12-10 08:45:00.000000'),
  (3, 2, 1, 104, 104, 'Kabir Sharma', 'teacher', 'Remember to multiply numerator and denominator by the same factor.', NULL, 0, '2026-12-10 09:15:00.000000'),
  (4, 3, 1, 111, 111, 'Priya Deshmukh', 'teacher', 'Welcome everyone! Keep your story notebooks ready.', NULL, 0, '2026-12-11 10:00:00.000000'),
  (5, 4, 1, 115, 115, 'Rajesh Sawant', 'staff', 'Route B stops at North Park Gate at 07:45 AM.', NULL, 0, '2026-12-10 09:05:00.000000'),
  (6, 5, 1, 104, 104, 'Kabir Sharma', 'teacher', 'Uploaded our rover chassis test photo to the club gallery.', 40, 0, '2026-12-10 10:06:00.000000'),
  (7, 5, 1, 101, 101, 'Asha Patel', 'student', 'Line-follower sensors calibrated for Saturday!', NULL, 0, '2026-12-10 10:20:00.000000'),
  (8, 6, 1, 105, 105, 'Vikram Nair', 'principal', 'Stall layout map uploaded to Event Gallery.', 41, 0, '2026-12-08 09:30:00.000000'),
  (9, 7, 1, 101, 101, 'Asha Patel', 'student', 'Amazing rooftop solar milestone!', NULL, 0, '2026-12-13 11:05:00.000000'),
  (10, 8, 1, 101, 101, 'Asha Patel', 'student', 'Rescue robotics obstacle track will be awesome for parents to try!', NULL, 0, '2026-12-12 09:15:00.000000'),
  (11, 9, 1, 112, 112, 'Neha Joshi', 'staff', 'Batch 1 Grade 5 birth certificates verified in DMS.', NULL, 0, '2026-12-15 09:30:00.000000'),
  (12, 10, 1, 105, 105, 'Vikram Nair', 'principal', 'Mathematics & Reading showcase rubrics finalized.', NULL, 0, '2026-12-12 10:15:00.000000'),
  (13, 11, 1, 105, 105, 'Vikram Nair', 'principal', 'Demo lecture topic is Equivalent Fractions (20 mins).', NULL, 0, '2026-12-11 09:06:00.000000'),
  (14, 12, 1, 105, 105, 'Vikram Nair', 'principal', 'Confirming OpenStreetMap pin coordinates and microsite custom brochure link before admissions open.', NULL, 0, '2026-12-17 09:00:00.000000'),
  (15, 12, 1, 118, 118, 'Shamik Founder', 'main_admin', 'Coordinates verified on Mumbai Powai map; ready for admissions launch!', NULL, 0, '2026-12-17 09:12:00.000000'),
  (16, 13, 2, 201, 201, 'Ananya Rao', 'teacher', 'Vidyavihar School 2 internal announcement.', NULL, 0, '2026-12-10 09:00:00.000000'),
  (17, 14, 1, 111, 111, 'Priya Deshmukh', 'teacher', 'Compost pit moisture check complete.', NULL, 0, '2026-12-02 10:00:00.000000'),
  (18, 15, 1, 106, 106, 'Dev Mehta', 'school_admin', 'Shared CSV template link.', NULL, 0, '2026-12-12 09:05:00.000000')
ON DUPLICATE KEY UPDATE
  `body` = VALUES(`body`),
  `is_deleted` = 0;

COMMIT;
SET SQL_MODE=@OLD_SQL_MODE;
