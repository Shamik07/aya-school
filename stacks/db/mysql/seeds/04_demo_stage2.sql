-- Seed: 04_demo_stage2.sql
-- Deterministic, zero-PII synthetic Stage 2 fixtures for local/CI/conformance verification:
--   S2.1 Interactive Quiz Decks, Questions & Subject/Overall Leaderboards
--   S2.2 Video Lectures + Timestamped Pop-Quizzes & Pop-Quiz Leaderboard
--   S2.3 3D Flip-Card Flashcard Decks, Hints & Favorites
--   S2.4 Playable Conversation Games, Word Bank Prompts & Active Turn
--   S2.5 4-Tab Digital Library with Junior Kids OS (`kid_friendly`) Content Filtering
--   S2.6 LiveKit Classrooms, Session Sidecar Chat & Multi-Page Lesson Plans
--   S2.7 3-Tier Exam Center (`unit`, `term`, `practice`), Question Bank & Multi-Section Question Paper
--   S2.8 Handwritten Answer-Sheet DMS Scans & Red-Pen Annotated Submission
--   S2.9 Assignment Grading & 5-Level Smile-Rating Lecture Feedback (`feedback_id = 3`, leaving `feedback_id = 1` pristine)
--   S2.10 360-Degree 5-Dimension Student/Teacher/Staff Evaluations & Supervisor Reporting Tree
-- 100% idempotent on replay with FOREIGN_KEY_CHECKS = 1.

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 1;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

START TRANSACTION;

-- ---------------------------------------------------------------------------
-- 1. S2.1 Interactive Quiz Decks, Questions & Subject Leaderboards
-- ---------------------------------------------------------------------------
INSERT INTO `aya_quizzes` (
  `quiz_id`, `school_id`, `subject_id`, `chapter_id`, `school_div_id`,
  `title`, `description`, `time_limit_seconds`, `total_points`, `is_published`, `is_deleted`,
  `created_by_prime_id`, `created_at`, `updated_at`
) VALUES
  (1, 1, 1, 1, 1, 'Fractions & Decimals Speed Challenge', 'Timed 3-question check on equivalent fractions and decimal conversions.', 90, 30, 1, 0, 104, '2026-01-05 09:00:00.000000', NOW(6)),
  (2, 1, 3, 3, 1, 'Storytelling & Inference Sprint', 'Reading comprehension and vocabulary in context.', 60, 20, 1, 0, 111, '2026-01-05 09:30:00.000000', NOW(6)),
  (3, 2, 2, 2, 2, 'Forces & Friction Check', 'Vidyavihar Grade 6 physics quiz.', 60, 10, 1, 0, 201, '2026-01-05 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `description` = VALUES(`description`),
  `time_limit_seconds` = VALUES(`time_limit_seconds`),
  `total_points` = VALUES(`total_points`),
  `is_published` = 1,
  `is_deleted` = 0,
  `updated_at` = VALUES(`updated_at`);

UPDATE `quiz_database`
SET `quiz_id` = 1,
    `school_id` = 1,
    `time_limit_seconds` = 30,
    `points` = 10,
    `explanation` = 'Multiplying numerator and denominator of 1/2 by 2 gives 2/4.',
    `created_by_prime_id` = 104
WHERE `quiz_database_id` = 1;

UPDATE `quiz_database`
SET `quiz_id` = 1,
    `school_id` = 1,
    `time_limit_seconds` = 30,
    `points` = 10,
    `explanation` = '0.75 = 75/100; dividing top and bottom by 25 simplifies to 3/4.',
    `created_by_prime_id` = 104
WHERE `quiz_database_id` = 2;

UPDATE `quiz_database`
SET `quiz_id` = 3,
    `school_id` = 2,
    `time_limit_seconds` = 30,
    `points` = 10,
    `explanation` = 'Friction acts parallel to surfaces in contact and opposes relative motion.',
    `created_by_prime_id` = 201
WHERE `quiz_database_id` = 3;

INSERT INTO `quiz_database` (
  `quiz_database_id`, `quiz_id`, `school_id`, `subject_id`, `chapter_id`,
  `question`, `question_has_text`, `question_image_link`, `question_has_image`, `number_of_options`,
  `option_a`, `option_a_is_answer`, `option_b`, `option_b_is_answer`,
  `option_c`, `option_c_is_answer`, `option_d`, `option_d_is_answer`,
  `used_count`, `correctly_answered_count`, `difficulty`, `time_limit_seconds`, `points`, `explanation`,
  `is_deleted`, `created_by_main_id`, `created_by_prime_id`, `date_created`, `date_modified`
) VALUES
  (4, 1, 1, 1, 1, 'Which decimal is equal to 3/5?', 1, NULL, 0, 4, '0.35', 0, '0.53', 0, '0.60', 1, '0.65', 0, 6, 5, 2, 30, 10, '3/5 = 6/10 = 0.60.', 0, 1, 104, '2026-01-05 09:00:00.000000', NOW(6)),
  (5, 2, 1, 3, 3, 'What is the turning point of highest tension in a narrative called?', 1, NULL, 0, 4, 'Exposition', 0, 'Climax', 1, 'Prologue', 0, 'Glossary', 0, 4, 3, 1, 30, 10, 'The climax is the peak turning point of conflict in a story arc.', 0, 1, 111, '2026-01-05 09:30:00.000000', NOW(6)),
  (6, 2, 1, 3, 3, 'Drawing a conclusion from clues rather than direct statements is called:', 1, NULL, 0, 4, 'Inference', 1, 'Alliteration', 0, 'Dictation', 0, 'Summary', 0, 4, 4, 2, 30, 10, 'Readers infer unstated meaning by combining textual evidence and reasoning.', 0, 1, 111, '2026-01-05 09:30:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `quiz_id` = VALUES(`quiz_id`),
  `school_id` = VALUES(`school_id`),
  `question` = VALUES(`question`),
  `points` = VALUES(`points`),
  `explanation` = VALUES(`explanation`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `quiz_subject_leaderboard` (
  `quiz_subject_leaderboard_id`, `subject_id`, `student_id`, `school_class_id`, `points`,
  `school_rank_number_one_streak`, `app_rank_number_one_streak`, `is_deleted`, `is_expired`,
  `last_played_rank`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1001, 1, 90, 2, 0, 0, 0, 1, '2026-01-05 09:00:00.000000', NOW(6)),
  (2, 1, 1002, 1, 70, 0, 0, 0, 0, 2, '2026-01-05 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `points` = VALUES(`points`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 2. S2.2 Video Lectures + Timestamped Pop-Quizzes
-- ---------------------------------------------------------------------------
INSERT INTO `aya_video_lectures` (
  `video_lecture_id`, `school_id`, `subject_id`, `chapter_id`, `school_div_id`, `teacher_id`,
  `title`, `description`, `source_type`, `youtube_video_id`, `document_id`, `video_url`,
  `duration_seconds`, `is_published`, `is_deleted`, `created_by_prime_id`, `created_at`, `updated_at`
) VALUES
  (1, 1, 1, 1, 1, 3001, 'Visualizing Equivalent Fractions & Number Lines', 'Interactive lesson pausing at 45s and 150s for quick comprehension checks.', 'youtube', 'M7lc1UVf-VE', NULL, 'https://www.youtube-nocookie.com/embed/M7lc1UVf-VE', 360, 1, 0, 104, '2026-01-06 09:00:00.000000', NOW(6)),
  (2, 1, 3, 3, 1, 3011, 'Finding Story Clues & Making Inferences', 'Guided reading walkthrough with mid-video inference pop-quiz.', 'youtube', 'aqz-KE-bpKQ', NULL, 'https://www.youtube-nocookie.com/embed/aqz-KE-bpKQ', 300, 1, 0, 111, '2026-01-06 10:00:00.000000', NOW(6)),
  (3, 2, 2, 2, 2, 3002, 'Vidyavihar Lab: Measuring Friction', 'School 2 physics lecture.', 'youtube', 'M7lc1UVf-VE', NULL, 'https://www.youtube-nocookie.com/embed/M7lc1UVf-VE', 240, 1, 0, 201, '2026-01-06 11:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `youtube_video_id` = VALUES(`youtube_video_id`),
  `duration_seconds` = VALUES(`duration_seconds`),
  `is_published` = 1,
  `is_deleted` = 0,
  `updated_at` = VALUES(`updated_at`);

INSERT INTO `aya_video_pop_quizzes` (
  `pop_quiz_id`, `video_lecture_id`, `checkpoint_seconds`, `question`,
  `option_a`, `option_b`, `option_c`, `option_d`, `correct_option`, `explanation`, `points`,
  `is_deleted`, `created_at`, `updated_at`
) VALUES
  (1, 1, 45, 'If a fraction bar is split into 8 equal parts and 4 are shaded, which simpler fraction matches it?', '1/3', '1/2', '3/4', '2/5', 'b', '4 out of 8 equal parts covers exactly half (1/2) of the bar.', 10, 0, '2026-01-06 09:05:00.000000', NOW(6)),
  (2, 1, 150, 'Where does 3/4 sit on a 0-to-1 number line?', 'Halfway between 0 and 1/2', 'At 0.25', 'Halfway between 1/2 and 1', 'Past 1', 'c', '3/4 equals 0.75, directly midway between 1/2 (0.50) and 1 (1.00).', 15, 0, '2026-01-06 09:06:00.000000', NOW(6)),
  (3, 2, 90, 'When a character packs an umbrella after glancing out the window, we can infer:', 'It is midnight', 'Rain is likely', 'Summer vacation started', 'The umbrella is broken', 'b', 'Packing an umbrella after checking the sky implies expected rain.', 10, 0, '2026-01-06 10:05:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `checkpoint_seconds` = VALUES(`checkpoint_seconds`),
  `question` = VALUES(`question`),
  `correct_option` = VALUES(`correct_option`),
  `points` = VALUES(`points`),
  `is_deleted` = 0,
  `updated_at` = VALUES(`updated_at`);

INSERT INTO `aya_video_pop_quiz_attempts` (
  `attempt_id`, `video_lecture_id`, `pop_quiz_id`, `school_id`, `student_id`, `user_prime_id`,
  `selected_option`, `is_correct`, `points_awarded`, `created_at`, `updated_at`
) VALUES
  (1, 1, 1, 1, 1001, 101, 'b', 1, 10, '2026-01-06 12:00:00.000000', NOW(6)),
  (2, 1, 1, 1, 1002, 102, 'c', 0, 0, '2026-01-06 12:05:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `selected_option` = VALUES(`selected_option`),
  `is_correct` = VALUES(`is_correct`),
  `points_awarded` = VALUES(`points_awarded`),
  `updated_at` = VALUES(`updated_at`);

-- ---------------------------------------------------------------------------
-- 3. S2.3 3D Flip-Card Flashcards (`review` + `review_favorites`)
-- ---------------------------------------------------------------------------
UPDATE `review` SET `school_id` = 1, `hint` = 'Compare the top number (numerator) to the bottom number (denominator).' WHERE `review_id` = 1;
UPDATE `review` SET `school_id` = 2, `hint` = 'Think about inertia when net external force is zero.' WHERE `review_id` = 2;

INSERT INTO `review` (
  `review_id`, `school_id`, `chapter_id`, `subject_id`, `question_text`, `question_has_text`,
  `answer_text`, `answer_has_text`, `hint`, `question_has_image`, `question_image_link`,
  `answer_has_image`, `answer_image_link`, `is_deleted`, `fav_count`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_sub_account_type`,
  `date_created`, `date_modified`
) VALUES
  (3, 1, 1, 1, 'How do you convert a fraction to a percentage?', 1, 'Divide the numerator by the denominator and multiply by 100.', 1, 'Percent means per hundred.', 0, NULL, 0, NULL, 0, 0, 104, 3001, 'teacher', '2026-01-06 09:00:00.000000', NOW(6)),
  (4, 1, 3, 3, 'What is the difference between a protagonist and an antagonist?', 1, 'The protagonist is the central character driving the story; the antagonist opposes their goal.', 1, 'Focus on who drives vs resists the main goal.', 0, NULL, 0, NULL, 0, 0, 111, 3011, 'teacher_type_b', '2026-01-06 09:30:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `school_id` = VALUES(`school_id`),
  `question_text` = VALUES(`question_text`),
  `answer_text` = VALUES(`answer_text`),
  `hint` = VALUES(`hint`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 4. S2.4 Playable Conversation Games
-- ---------------------------------------------------------------------------
UPDATE `conversation_questions`
SET `subject_id` = 1, `chapter_id` = 1, `hint` = 'Use it in a sentence explaining how many parts of a pizza slice you have.'
WHERE `conversation_question_id` = 1;

UPDATE `conversation_questions`
SET `subject_id` = 1, `chapter_id` = 1, `hint` = 'Explain how many equal slices the whole cake was divided into.'
WHERE `conversation_question_id` = 2;

INSERT INTO `conversation_questions` (
  `conversation_question_id`, `school_id`, `subject_id`, `chapter_id`, `type`, `word`, `hint`,
  `has_image`, `image_link`, `is_deleted`, `used_count`, `date_created`, `date_modified`
) VALUES
  (3, 1, 1, 1, 'Mathematics', 'Equivalent', 'Describe two fractions that look different but represent the exact same amount.', 0, NULL, 0, 1, '2026-01-06 09:00:00.000000', NOW(6)),
  (4, 1, 3, 3, 'English Literature', 'Foreshadowing', 'Give an example of a subtle story clue hinting at what happens later.', 0, NULL, 0, 0, '2026-01-06 09:15:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `word` = VALUES(`word`),
  `hint` = VALUES(`hint`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

UPDATE `conversation_words`
SET `response_text` = 'In 3/4, the numerator 3 tells us three slices are shaded.',
    `points_awarded` = 15,
    `played_at` = '2026-01-06 09:20:00.000000'
WHERE `conversation_word_id` = 1;

UPDATE `conversation_words`
SET `is_pending` = 1,
    `is_answered` = 0
WHERE `conversation_word_id` = 2;

-- ---------------------------------------------------------------------------
-- 5. S2.5 4-Tab Digital Library (`kid_friendly` Junior Kids OS curation)
-- ---------------------------------------------------------------------------
UPDATE `library_books` SET `kid_friendly` = 1 WHERE `library_book_id` IN (1, 2);
UPDATE `library_videos` SET `kid_friendly` = 1 WHERE `library_video_id` = 1;
UPDATE `library_apps` SET `kid_friendly` = 1 WHERE `library_app_id` = 1;
UPDATE `library_games` SET `kid_friendly` = 1 WHERE `library_game_id` = 1;

INSERT INTO `library_books` (
  `library_book_id`, `subject_id`, `title`, `description`, `author`, `book_link`, `document_id`,
  `book_store_id`, `image_link`, `is_deleted`, `click_count`, `is_public`, `kid_friendly`,
  `school_id`, `number_of_pages`, `created_by_user_prime_id`, `created_by_user_account_id`,
  `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (3, 1, 'Upper-Middle Algebraic Proofs Reference', 'Formal deductive proof exercises for senior middle schoolers.', 'Prof. A. Deshpande', 'https://aya.example.test/library/algebraic-proofs.pdf', NULL, NULL, NULL, 0, 3, 1, 0, 1, '128', 104, 3001, 'teacher', '2026-01-06 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `kid_friendly` = VALUES(`kid_friendly`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 6. S2.6 LiveKit Classrooms, Session Chat & Multi-Page Lesson Plans
-- ---------------------------------------------------------------------------
UPDATE `session`
SET `meeting_provider` = 'livekit',
    `livekit_room_name` = 'aya-s1-div1-ses1',
    `external_meeting_url` = 'https://meet.jit.si/aya-demo-s1-div1-fractions',
    `is_live` = 1,
    `activate_session_chat` = 1,
    `session_chat_message_count` = 2
WHERE `session_id` = 1;

INSERT INTO `session` (
  `session_id`, `session_chat_message_count`, `session_date`, `session_number`, `title`, `description`,
  `school_id`, `school_div_id`, `subject_id`, `chapter_id`, `teacher_id`, `timetable_daily_id`,
  `last_message`, `is_closed`, `session_created`, `activate_session_chat`, `session_chat_room`,
  `meeting_provider`, `external_meeting_url`, `livekit_room_name`, `is_live`,
  `is_deleted`, `date_created`, `date_modified`
) VALUES
  (3, 0, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), 1, 'Storytelling & Reading Fluency Workshop', 'Live reading circle with interactive Q&A.', 1, 1, 3, 3, 3011, 1, NULL, 0, 1, 0, 'aya-s1-div1-ses3', 'livekit', 'https://meet.google.com/aya-demo-eng', 'aya-s1-div1-ses3', 0, 0, '2026-01-06 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `session_date` = VALUES(`session_date`),
  `title` = VALUES(`title`),
  `meeting_provider` = VALUES(`meeting_provider`),
  `livekit_room_name` = VALUES(`livekit_room_name`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `session_chat_users` (
  `session_chat_user_id`, `school_id`, `session_id`, `mute_by_user`, `is_creator`,
  `message_read_count`, `user_prime_id`, `user_account_id`, `user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 0, 1, 2, 104, 3001, 'teacher', '2026-01-06 08:31:00.000000', NOW(6)),
  (2, 1, 1, 0, 0, 2, 101, 1001, 'student', '2026-01-06 08:32:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `session_chat_messages` (
  `session_chat_message_id`, `session_chat_user_id`, `firebase_message_id`, `message`, `message_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, NULL, 'Welcome to Live Math! Open your fraction strip sheet to Page 1.', 'text', '2026-01-06 08:31:15.000000', '2026-01-06 08:31:15.000000'),
  (2, 2, NULL, 'Ready sir! Sharing my number line sketch.', 'text', '2026-01-06 08:32:10.000000', '2026-01-06 08:32:10.000000')
ON DUPLICATE KEY UPDATE
  `message` = VALUES(`message`);

UPDATE `lesson_plan_pages`
SET `page_number` = 1, `page_title` = 'Page 1: Concrete Paper-Strip Folding Warmup'
WHERE `lesson_plan_page_id` = 1;

UPDATE `lesson_plan_pages`
SET `page_number` = 1, `page_title` = 'Page 1: Spring Scale Friction Lab'
WHERE `lesson_plan_page_id` = 2;

INSERT INTO `lesson_plan_pages` (
  `lesson_plan_page_id`, `lesson_plan_id`, `page_number`, `page_title`, `has_image`, `image_link`, `document_id`,
  `has_text`, `text`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (3, 1, 2, 'Page 2: Number Line Placement Guided Practice', 0, NULL, NULL, 1, 'Plot 1/4, 2/4, 3/4, and 4/4 on a meter stick; highlight equivalence at 1/2 = 2/4 = 4/8.', 0, '2026-01-06 09:00:00.000000', NOW(6)),
  (4, 1, 3, 'Page 3: Exit Ticket & Common Denominator Challenge', 0, NULL, NULL, 1, 'Students complete 3 exit problems comparing 2/3 and 3/5 using a 15-cell area grid.', 0, '2026-01-06 09:05:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `page_number` = VALUES(`page_number`),
  `page_title` = VALUES(`page_title`),
  `text` = VALUES(`text`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 7. S2.7 3-Tier Exam Center (`exam_main_exam`, `exam_practice`), Question Bank & Question Paper
-- ---------------------------------------------------------------------------
INSERT INTO `exam_main_exam` (`exam_main_exam_id`, `exam_main_id`, `exam_id`, `is_deleted`)
VALUES (1, 1, 1, 0)
ON DUPLICATE KEY UPDATE `is_deleted` = 0;

INSERT INTO `exam_practice` (
  `exam_practice_id`, `school_id`, `school_div_id`, `course_year_id`, `subject_id`,
  `title`, `description`, `all_chapters`, `chapters_added`, `start_time`, `end_time`,
  `is_live`, `is_expired`, `max_marks`, `passing_marks`, `question_paper_is_set`,
  `question_paper_link`, `solution_paper_link`, `pre_exam_notification_sent`, `one_day_exam_notification_sent`,
  `results_upload_completed`, `is_deleted`, `is_private`, `highest_marks_scored`, `lowest_marks_scored`,
  `average_marks_scored`, `created_by_student_id`, `created_by_user_prime_id`, `created_by_user_account_id`,
  `created_by_user_sub_account_type`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1, 1, 'Fractions & Decimals Practice Paper 1', 'Self-paced practice assessment covering Chapter 1.', 0, 1, '2026-12-01 09:00:00.000000', DATE_ADD(NOW(6), INTERVAL 30 DAY), 1, 0, 25, 10, 1, NULL, NULL, 0, 0, 0, 0, 0, NULL, NULL, NULL, 1001, 104, 3001, 'teacher', '2026-12-01 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `school_id` = VALUES(`school_id`),
  `title` = VALUES(`title`),
  `max_marks` = VALUES(`max_marks`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `exam_practice_chapters` (
  `exam_practice_chapter_id`, `exam_practice_id`, `chapter_id`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 0, '2026-12-01 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE `is_deleted` = 0;

INSERT INTO `question_bank` (
  `question_bank_id`, `school_id`, `subject_id`, `chapter_id`, `is_public`, `used_count`,
  `difficulty`, `marks`, `time_needed`, `question_has_text`, `question_text`, `answer_has_text`, `answer_text`,
  `question_has_image`, `question_image_link`, `answer_has_image`, `answer_image_link`,
  `is_multiple_choice`, `has_choice_one`, `has_choice_two`, `has_choice_three`, `has_choice_four`,
  `choice_one_text`, `choice_two_text`, `choice_three_text`, `choice_four_text`,
  `choice_one_is_answer`, `choice_two_is_answer`, `choice_three_is_answer`, `choice_four_is_answer`,
  `is_deleted`, `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_account_type`,
  `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1, 1, 3, 1, 2, 2, 1, 'Simplify the fraction 18/24 to its lowest terms.', 1, 'Divide numerator and denominator by GCD(18, 24) = 6 to obtain 3/4.', 0, NULL, 0, NULL, 1, 1, 1, 1, 1, '2/3', '3/4', '4/5', '6/8', 0, 1, 0, 0, 0, 104, 3001, 'teacher', '2026-11-01 09:00:00.000000', NOW(6)),
  (2, 1, 1, 1, 1, 2, 2, 2, 2, 1, 'Which decimal is equivalent to 7/8?', 1, '7 divided by 8 equals 0.875.', 0, NULL, 0, NULL, 1, 1, 1, 1, 1, '0.780', '0.825', '0.875', '0.885', 0, 0, 1, 0, 0, 104, 3001, 'teacher', '2026-11-01 09:05:00.000000', NOW(6)),
  (3, 1, 1, 1, 1, 2, 2, 2, 3, 1, 'Find the sum of 2/5 and 3/10.', 1, 'Convert 2/5 to 4/10, then 4/10 + 3/10 = 7/10.', 0, NULL, 0, NULL, 1, 1, 1, 1, 1, '5/15', '7/10', '1/2', '9/10', 0, 1, 0, 0, 0, 104, 3001, 'teacher', '2026-11-01 09:10:00.000000', NOW(6)),
  (4, 1, 1, 1, 1, 1, 3, 5, 8, 1, 'A water tank is 3/5 full. After drawing 12 liters, it is 3/10 full. Calculate the total capacity of the tank showing every step.', 1, 'Let total capacity be C. (3/5 - 3/10) * C = 12 => (6/10 - 3/10) * C = 12 => (3/10) * C = 12 => C = 40 liters.', 0, NULL, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL, NULL, NULL, 0, 0, 0, 0, 0, 104, 3001, 'teacher', '2026-11-01 09:15:00.000000', NOW(6)),
  (5, 1, 1, 1, 1, 1, 3, 4, 6, 1, 'Arrange 5/6, 3/4, and 7/12 in ascending order by finding their least common denominator.', 1, 'LCD(6, 4, 12) = 12. 5/6 = 10/12, 3/4 = 9/12, 7/12 = 7/12. Ascending order: 7/12 < 3/4 < 5/6.', 0, NULL, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL, NULL, NULL, 0, 0, 0, 0, 0, 104, 3001, 'teacher', '2026-11-01 09:20:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `question_text` = VALUES(`question_text`),
  `answer_text` = VALUES(`answer_text`),
  `marks` = VALUES(`marks`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `question_paper` (
  `question_paper_id`, `school_id`, `subject_id`, `title`, `instructions`, `duration_minutes`, `total_marks`,
  `exam_id`, `exam_practice_id`, `is_practice_exam`, `use_outside_questions`,
  `question_download_link`, `solution_download_link`, `is_final`, `is_deleted`,
  `created_by_user_prime_id`, `created_by_user_account_id`, `created_by_user_account_type`,
  `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 'Grade 5-A Mathematics Unit Test 1 Paper', 'Answer all questions. Show complete working in Section B for full credit.', 45, 15, 1, NULL, 0, 0, NULL, NULL, 1, 0, 104, 3001, 'teacher', '2026-11-02 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `school_id` = VALUES(`school_id`),
  `title` = VALUES(`title`),
  `total_marks` = VALUES(`total_marks`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `question_paper_sections` (
  `question_paper_section_id`, `question_paper_id`, `min_difficulty`, `max_difficulty`, `number`,
  `title`, `instructions`, `has_multiple_choice`, `marks`, `time_needed`, `number_of_questions`,
  `error_message`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 2, 1, 'Section A — Objective Multiple Choice', 'Select the single best option (2 marks each).', 1, 6, 10, 3, NULL, 0, '2026-11-02 10:00:00.000000', NOW(6)),
  (2, 1, 2, 4, 2, 'Section B — Step-by-Step Word Problems', 'Write each step clearly on your answer sheet.', 0, 9, 25, 2, NULL, 0, '2026-11-02 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `marks` = VALUES(`marks`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `question_paper_questions` (
  `question_paper_question_id`, `question_bank_id`, `question_paper_id`, `question_paper_section_id`,
  `marks`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 1, 2, 0, '2026-11-02 10:00:00.000000', NOW(6)),
  (2, 2, 1, 1, 2, 0, '2026-11-02 10:00:00.000000', NOW(6)),
  (3, 3, 1, 1, 2, 0, '2026-11-02 10:00:00.000000', NOW(6)),
  (4, 4, 1, 2, 5, 0, '2026-11-02 10:00:00.000000', NOW(6)),
  (5, 5, 1, 2, 4, 0, '2026-11-02 10:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `marks` = VALUES(`marks`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

-- ---------------------------------------------------------------------------
-- 8. S2.8 Handwritten Answer-Sheet Submissions & Red-Pen Canvas Grader Fixtures
-- ---------------------------------------------------------------------------
INSERT INTO `dms_documents` (
  `document_id`, `school_id`, `folder_id`, `school_class_id`, `school_div_id`,
  `title`, `description`, `category`, `visibility_scope`, `requirement_id`,
  `owner_entity_type`, `owner_entity_id`, `verification_status`, `verified_by_prime_id`,
  `verified_at`, `rejection_reason`, `expires_at`, `reminder_days_before`,
  `current_version_id`, `version_count`, `created_by_user_id`, `created_by_prime_id`, `created_by_role`,
  `is_deleted`, `deleted_at`, `created_at`, `updated_at`
) VALUES
  (20, 1, NULL, 1, 1, 'Asha Patel - Math Unit Test 1 Answer Sheet', 'Handwritten 2-page answer script uploaded for grading.', 'answer_sheet', 'student', NULL, 'student', 1001, 'verified', 104, '2026-11-16 10:00:00.000000', NULL, NULL, 30, NULL, 1, 101, 101, 'student', 0, NULL, '2026-11-15 11:10:00.000000', NOW(6)),
  (21, 1, NULL, 1, 1, 'Rohan Patel - Math Unit Test 1 Answer Sheet', 'Handwritten answer script awaiting teacher Red-Pen markup.', 'answer_sheet', 'student', NULL, 'student', 1002, 'not_required', NULL, NULL, NULL, NULL, 30, NULL, 1, 102, 102, 'student', 0, NULL, '2026-11-15 11:12:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `title` = VALUES(`title`),
  `visibility_scope` = VALUES(`visibility_scope`),
  `is_deleted` = 0,
  `deleted_at` = NULL,
  `updated_at` = VALUES(`updated_at`);

INSERT INTO `dms_document_versions` (
  `version_id`, `document_id`, `school_id`, `version_number`, `storage_driver`,
  `storage_key`, `original_filename`, `mime_type`, `byte_size`, `sha256_checksum`,
  `uploaded_by_user_id`, `uploaded_by_prime_id`, `created_at`
) VALUES
  (20, 20, 1, 1, 'local', 'schools/1/docs/20/v1_asha_math_ut1.png', 'asha-math-ut1-page1.png', 'image/png', 3836, '0ecd546464bea8a5ad42613c79aa2cc49295abd043fb931ebc2b8018c6137f60', 101, 101, '2026-11-15 11:10:00.000000'),
  (21, 21, 1, 1, 'local', 'schools/1/docs/21/v1_rohan_math_ut1.png', 'rohan-math-ut1-page1.png', 'image/png', 3760, 'd1bbccf096f06d87c9aed2aa32b30b6786e057724a7331f0d96e921b8262e1ce', 102, 102, '2026-11-15 11:12:00.000000')
ON DUPLICATE KEY UPDATE
  `original_filename` = VALUES(`original_filename`),
  `mime_type` = VALUES(`mime_type`),
  `byte_size` = VALUES(`byte_size`),
  `sha256_checksum` = VALUES(`sha256_checksum`);

UPDATE `dms_documents` SET `current_version_id` = 20 WHERE `document_id` = 20;
UPDATE `dms_documents` SET `current_version_id` = 21 WHERE `document_id` = 21;

INSERT INTO `dms_entity_links` (
  `link_id`, `school_id`, `document_id`, `entity_type`, `entity_id`, `created_by_prime_id`, `created_at`
) VALUES
  (20, 1, 20, 'student', 1001, 101, '2026-11-15 11:10:00.000000'),
  (21, 1, 20, 'exam', 1, 101, '2026-11-15 11:10:00.000000'),
  (22, 1, 21, 'student', 1002, 102, '2026-11-15 11:12:00.000000'),
  (23, 1, 21, 'exam', 1, 102, '2026-11-15 11:12:00.000000')
ON DUPLICATE KEY UPDATE
  `entity_type` = VALUES(`entity_type`),
  `entity_id` = VALUES(`entity_id`);

INSERT INTO `aya_exam_submissions` (
  `submission_id`, `school_id`, `exam_id`, `student_id`, `status`,
  `sheet_document_ids_json`, `primary_document_id`, `annotated_document_id`, `annotations_json`,
  `marks_obtained`, `max_marks`, `teacher_remarks`, `submitted_by_prime_id`, `graded_by_prime_id`,
  `submitted_at`, `graded_at`, `updated_at`
) VALUES
  (1, 1, 1, 1001, 'graded', JSON_ARRAY(20), 20, NULL,
   JSON_OBJECT('strokes', JSON_ARRAY(JSON_OBJECT('tool', 'red_pen', 'color', '#D32F2F', 'width', 3, 'points', JSON_ARRAY(JSON_ARRAY(120, 180), JSON_ARRAY(145, 205), JSON_ARRAY(190, 150)))), 'stamps', JSON_ARRAY(JSON_OBJECT('text', '+5 Excellent LCD setup', 'x', 210, 'y', 160))),
   92.00, 100.00, 'Accurate multi-step fraction solutions.', 101, 104, '2026-11-15 11:10:00.000000', '2026-11-18 12:00:00.000000', NOW(6)),
  (2, 1, 1, 1002, 'submitted', JSON_ARRAY(21), 21, NULL, NULL,
   NULL, 100.00, NULL, 102, NULL, '2026-11-15 11:12:00.000000', NULL, NOW(6))
ON DUPLICATE KEY UPDATE
  `sheet_document_ids_json` = VALUES(`sheet_document_ids_json`),
  `primary_document_id` = VALUES(`primary_document_id`),
  `updated_at` = VALUES(`updated_at`);

-- ---------------------------------------------------------------------------
-- 9. S2.9 Assignment Grading Metadata & 5-Level Smile-Rating Feedback (`feedback_id = 3`)
-- ---------------------------------------------------------------------------
UPDATE `assignments` SET `question_paper_id` = 1 WHERE `assignment_id` = 1;
UPDATE `assignment_results` SET `max_marks` = 100, `grade_label` = 'A+' WHERE `assignment_result_id` = 1;

INSERT INTO `assignment_results` (
  `assignment_result_id`, `assignment_id`, `teacher_id`, `student_id`, `rank`, `grade`, `max_marks`, `grade_label`,
  `is_deleted`, `completed_by_student`, `checked_by_teacher`, `teacher_has_commented`, `teacher_comment`,
  `is_pending`, `is_resubmission`, `student_submission_link`, `submission_document_id`,
  `checked_for_plagiarism`, `plagiarism_result_link`, `plagiarism_result`, `date_created`, `date_modified`
) VALUES
  (2, 1, 3001, 1002, NULL, NULL, 100, NULL, '0', 1, 0, 0, NULL, 1, 0, 'https://aya.example.test/submissions/rohan-fractions.pdf', NULL, 0, NULL, NULL, '2026-01-03 09:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `is_deleted` = '0',
  `completed_by_student` = 1,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `feedback` (
  `feedback_id`, `attendance_period_id`, `teacher_id`, `session_id`, `subject_id`, `school_div_id`,
  `school_class_id`, `school_id`, `is_live`, `next_session_id`, `start_date`, `expiry_date`,
  `expiry_warning_sent`, `is_expired`, `is_deleted`, `feedback_date`, `date_created`, `date_modified`
) VALUES
  (3, 1, 3011, 3, 3, 1, 1, 1, 1, NULL, NOW(6), DATE_ADD(NOW(6), INTERVAL 7 DAY), 0, 0, 0, DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '+05:30')), '2026-01-06 10:45:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `expiry_date` = VALUES(`expiry_date`),
  `feedback_date` = VALUES(`feedback_date`),
  `is_expired` = 0,
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `feedback_results` (
  `feedback_result_id`, `feedback_id`, `max_valid_votes`, `valid_yes`, `valid_no`, `total_votes`,
  `total_yes`, `total_no`, `avg_smile_rating`, `date_created`, `date_modified`
) VALUES
  (3, 3, 2, 1, 0, 1, 1, 0, 5.00, '2026-01-06 10:45:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `feedback_student_list` (
  `feedback_student_list_id`, `attendance_period_student_list_id`, `student_id`, `feedback_id`,
  `teacher_id`, `school_class_id`, `school_div_id`, `subject_id`, `five_minute_expiry_warning_sent`,
  `vote_charac`, `student_smile_rating`, `guardian_smile_rating`, `is_deleted`
) VALUES
  (3, 1, 1001, 3, 3011, 1, 1, 3, 0, 'ca', 5, NULL, 0),
  (4, 2, 1002, 3, 3011, 1, 1, 3, 0, 'aa', NULL, NULL, 0)
ON DUPLICATE KEY UPDATE
  `is_deleted` = 0;

INSERT INTO `feedback_polls` (
  `feedback_poll_id`, `feedback_student_list_id`, `feedback_id`, `user_prime_id`,
  `user_account_id`, `user_sub_account_type`, `vote`, `smile_rating`
) VALUES
  (10, 3, 3, 101, '1001', 'student', 1, 5)
ON DUPLICATE KEY UPDATE
  `smile_rating` = VALUES(`smile_rating`);

-- ---------------------------------------------------------------------------
-- 10. S2.10 360-Degree 5-Dimension Evaluations & Supervisor Reporting Tree
-- ---------------------------------------------------------------------------
INSERT INTO `employee_supervisors` (
  `employee_supervisor_id`, `school_id`, `employee_id`, `supervisor_employee_id`, `is_deleted`, `date_created`, `date_modified`
) VALUES
  (1, 1, 1, 2, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (2, 1, 11, 1, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (3, 1, 13, 2, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (4, 1, 14, 2, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (5, 1, 12, 13, 0, '2026-01-01 00:00:00.000000', NOW(6)),
  (6, 1, 15, 13, 0, '2026-01-01 00:00:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `supervisor_employee_id` = VALUES(`supervisor_employee_id`),
  `is_deleted` = 0,
  `date_modified` = VALUES(`date_modified`);

INSERT INTO `aya_evaluations` (
  `evaluation_id`, `school_id`, `target_type`, `target_id`, `target_prime_id`, `subject_id`,
  `evaluation_month`, `academics_mastery`, `discipline_punctuality`, `participation_teamwork`,
  `communication`, `initiative_growth`, `overall_score`, `strengths_note`, `improvement_note`,
  `evaluator_prime_id`, `evaluator_role`, `is_deleted`, `created_at`, `updated_at`
) VALUES
  (1, 1, 'student', 1001, 101, 1, '2026-12', 5, 5, 4, 5, 5, 4.80, 'Consistently models fraction solutions and helps peers during group problem-solving.', 'Practice timed word-problem pacing for Olympiad rounds.', 104, 'teacher', 0, '2026-12-15 10:00:00.000000', NOW(6)),
  (2, 1, 'student', 1002, 102, 1, '2026-12', 4, 4, 4, 4, 4, 4.00, 'Strong improvement in number-line visual models.', 'Double-check decimal rounding steps on Section B problems.', 104, 'teacher', 0, '2026-12-15 10:05:00.000000', NOW(6)),
  (3, 1, 'teacher', 3001, 104, 1, '2026-12', 5, 5, 5, 4, 5, 4.80, 'High lecture understanding ratings and timely Red-Pen answer-sheet feedback.', 'Share visual fraction lesson templates across Grade 6 math faculty.', 105, 'principal', 0, '2026-12-16 11:00:00.000000', NOW(6)),
  (4, 1, 'teacher', 3011, 111, 3, '2026-12', 5, 4, 5, 5, 4, 4.60, 'Engaging interactive reading comprehension checkpoints and vocabulary games.', 'Expand remedial flashcard deck for emerging readers.', 105, 'principal', 0, '2026-12-16 11:10:00.000000', NOW(6)),
  (5, 1, 'staff', 6001, 112, NULL, '2026-12', 5, 5, 4, 5, 4, 4.60, 'Zero backlog on admissions verification queue and meticulous TC vault custody log.', 'Automate weekly Dak overdue digest reminders.', 113, 'staff', 0, '2026-12-17 09:30:00.000000', NOW(6))
ON DUPLICATE KEY UPDATE
  `overall_score` = VALUES(`overall_score`),
  `strengths_note` = VALUES(`strengths_note`),
  `improvement_note` = VALUES(`improvement_note`),
  `is_deleted` = 0,
  `updated_at` = VALUES(`updated_at`);

COMMIT;
SET SQL_MODE=@OLD_SQL_MODE;
