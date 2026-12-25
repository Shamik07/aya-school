-- Aya MySQL 8.4 LTS Baseline Schema (330 tables)
-- Upgraded from legacy schema for utf8mb4 / utf8mb4_0900_ai_ci / strict SQL modes.

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `achievement_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `achievement_students` (
  `achievement_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `achievement_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`achievement_student_id`),
  KEY `fk_achievement_students_achievements1_idx` (`achievement_id`),
  KEY `fk_achievement_students_prime_students1_idx` (`student_id`),
  CONSTRAINT `fk_achievement_students_achievements1` FOREIGN KEY (`achievement_id`) REFERENCES `achievements` (`achievement_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_achievement_students_prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `achievement_teachers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `achievement_teachers` (
  `achievement_teacher_id` int(20) NOT NULL AUTO_INCREMENT,
  `achievement_id` int(20) NOT NULL,
  `teacher_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`achievement_teacher_id`),
  KEY `fk_achievement_teachers_prime_teachers1_idx` (`teacher_id`),
  KEY `fk_achievement_teachers_achievements1_idx` (`achievement_id`),
  CONSTRAINT `fk_achievement_teachers_achievements1` FOREIGN KEY (`achievement_id`) REFERENCES `achievements` (`achievement_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_achievement_teachers_prime_teachers1` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `achievements`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `achievements` (
  `achievement_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `type` varchar(45) DEFAULT NULL COMMENT 'Attendance, Exam, Teacher, News',
  `title` varchar(100) DEFAULT NULL,
  `description` text,
  `points` int(20) DEFAULT NULL,
  `achievement_abb` varchar(3) DEFAULT NULL,
  `achievement_image_link` varchar(500) DEFAULT NULL,
  `achievement_has_image` tinyint(1) DEFAULT NULL,
  `achievement_has_title_image` int(2) DEFAULT NULL,
  `achievement_title_image_link` varchar(500) DEFAULT NULL,
  `is_awarded` tinyint(1) DEFAULT '0',
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_teacher` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`achievement_id`),
  KEY `fk_achivements_school_div1_idx` (`school_div_id`),
  KEY `fk_achivements_school_class1_idx` (`school_class_id`),
  KEY `fk_achivements_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_achivements_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_achivements_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_achivements_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `api_log`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `api_log` (
  `api_log_id` int(20) NOT NULL AUTO_INCREMENT,
  `user_id` int(20) NOT NULL,
  `user_account_type` varchar(15) DEFAULT 'guest',
  `api_name` varchar(255) DEFAULT NULL,
  `parent` varchar(255) DEFAULT 'def',
  `verification_successful` tinyint(1) DEFAULT NULL,
  `is_prime` tinyint(1) DEFAULT '0',
  `api_processing_time` double DEFAULT NULL,
  `api_response_size` int(10) DEFAULT NULL,
  `is_slave_call` tinyint(1) DEFAULT '0',
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`api_log_id`),
  KEY `fk_api_log_users1_idx` (`user_id`),
  CONSTRAINT `fk_api_log_users1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `api_performance_log`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `api_performance_log` (
  `api_performance_log_id` int(20) NOT NULL AUTO_INCREMENT,
  `api_name` varchar(255) DEFAULT NULL,
  `user_account_type` varchar(45) DEFAULT NULL,
  `average_response_size` int(10) DEFAULT NULL,
  `average_processing_time` double DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`api_performance_log_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `approved_leave_applications`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `approved_leave_applications` (
  `approved_leave_application_id` int(20) NOT NULL AUTO_INCREMENT,
  `holiday_individual_id` int(20) NOT NULL,
  `hr_request_leave_application_id` int(20) NOT NULL,
  PRIMARY KEY (`approved_leave_application_id`),
  KEY `fk_approved_leave_applications_holiday_individual1_idx` (`holiday_individual_id`),
  KEY `fk_approved_leave_applications_request_hr_leave_application_idx` (`hr_request_leave_application_id`),
  CONSTRAINT `fk_approved_leave_applications_holiday_individual1` FOREIGN KEY (`holiday_individual_id`) REFERENCES `holiday_individual` (`holiday_individual_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_approved_leave_applications_request_hr_leave_application1` FOREIGN KEY (`hr_request_leave_application_id`) REFERENCES `request_hr_leave_application` (`hr_request_leave_application_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `approved_student_leave_applications`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `approved_student_leave_applications` (
  `approved_leave_application_id` int(20) NOT NULL AUTO_INCREMENT,
  `holiday_individual_id` int(20) NOT NULL,
  `request_class_teacher_id` int(20) NOT NULL,
  PRIMARY KEY (`approved_leave_application_id`),
  KEY `fk_approved_leave_applications_holiday_individual1_idx` (`holiday_individual_id`),
  KEY `fk_approved_student_leave_applications_request_class_teache_idx` (`request_class_teacher_id`),
  CONSTRAINT `fk_approved_leave_applications_holiday_individual10` FOREIGN KEY (`holiday_individual_id`) REFERENCES `holiday_individual` (`holiday_individual_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_approved_student_leave_applications_request_class_teacher1` FOREIGN KEY (`request_class_teacher_id`) REFERENCES `request_class_teacher` (`request_class_teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `assign_chat_messages`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `assign_chat_messages` (
  `assign_chat_message_id` int(20) NOT NULL AUTO_INCREMENT,
  `assign_task_people_id` int(20) NOT NULL,
  `assign_task_id` int(20) NOT NULL,
  `firebase_message_id` varchar(250) DEFAULT NULL,
  `message` text,
  `message_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`assign_chat_message_id`),
  KEY `fk_assign_chat_messages_assign_task1_idx` (`assign_task_id`),
  KEY `fk_assign_chat_messages_assign_task_people1_idx` (`assign_task_people_id`),
  CONSTRAINT `fk_assign_chat_messages_assign_task1` FOREIGN KEY (`assign_task_id`) REFERENCES `assign_task` (`assign_task_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_assign_chat_messages_assign_task_people1` FOREIGN KEY (`assign_task_people_id`) REFERENCES `assign_task_people` (`assign_task_people_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `assign_steps`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `assign_steps` (
  `assign_step_id` int(20) NOT NULL AUTO_INCREMENT,
  `assign_task_id` int(20) NOT NULL,
  `step_number` int(2) DEFAULT NULL,
  `step_title` varchar(150) NOT NULL,
  `is_step_completed` tinyint(1) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `completed_by_assign_task_people_id` int(20) NOT NULL,
  `date_completed` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`assign_step_id`),
  KEY `assign_steps_assign_task` (`assign_task_id`),
  KEY `fk_assign_steps_assign_task_people1_idx` (`completed_by_assign_task_people_id`),
  CONSTRAINT `assign_steps_assign_task` FOREIGN KEY (`assign_task_id`) REFERENCES `assign_task` (`assign_task_id`),
  CONSTRAINT `fk_assign_steps_assign_task_people1` FOREIGN KEY (`completed_by_assign_task_people_id`) REFERENCES `assign_task_people` (`assign_task_people_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `assign_subordinates`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `assign_subordinates` (
  `assign_subordinate_id` int(20) NOT NULL AUTO_INCREMENT,
  `employee_id` int(20) NOT NULL,
  `sub_employee_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`assign_subordinate_id`),
  KEY `fk_assign_people_employees1_idx` (`employee_id`),
  KEY `fk_assign_people_employees2_idx` (`sub_employee_id`),
  KEY `fk_assign_subordinates_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_assign_people_employees1` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_assign_people_employees2` FOREIGN KEY (`sub_employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_assign_subordinates_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `assign_task`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `assign_task` (
  `assign_task_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `title` varchar(150) NOT NULL,
  `description` text NOT NULL,
  `abb` varchar(3) DEFAULT NULL,
  `has_image` tinyint(1) DEFAULT NULL,
  `image_link` varchar(500) DEFAULT NULL,
  `start_date` datetime(6) NOT NULL,
  `is_live` tinyint(1) DEFAULT NULL,
  `expiry_date` datetime(6) NOT NULL,
  `has_steps` tinyint(1) NOT NULL,
  `room` varchar(500) NOT NULL,
  `created_by_assign_task_people_id` int(20) DEFAULT NULL,
  `is_closed` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_expired` tinyint(1) DEFAULT NULL,
  `task_expiry_warning_sent` tinyint(1) DEFAULT NULL,
  `total_message_count` int(20) DEFAULT NULL,
  `last_message` text,
  `date_created` datetime(6) NOT NULL,
  `date_modified` datetime(6) NOT NULL,
  PRIMARY KEY (`assign_task_id`),
  KEY `assign_task_prime_schools` (`school_id`),
  KEY `fk_assign_task_assign_task_people1_idx` (`created_by_assign_task_people_id`),
  CONSTRAINT `assign_task_prime_schools` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`),
  CONSTRAINT `fk_assign_task_assign_task_people1` FOREIGN KEY (`created_by_assign_task_people_id`) REFERENCES `assign_task_people` (`assign_task_people_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `assign_task_people`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `assign_task_people` (
  `assign_task_people_id` int(20) NOT NULL AUTO_INCREMENT,
  `assign_task_id` int(20) NOT NULL,
  `employee_id` int(20) NOT NULL,
  `mute_by_user` tinyint(1) DEFAULT '0',
  `is_creator` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `messages_read_count` int(2) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`assign_task_people_id`),
  KEY `fk_assign_task_connect_assign_task1_idx` (`assign_task_id`),
  KEY `fk_assign_task_people_employees1_idx` (`employee_id`),
  CONSTRAINT `fk_assign_task_connect_assign_task1` FOREIGN KEY (`assign_task_id`) REFERENCES `assign_task` (`assign_task_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_assign_task_people_employees1` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `assignment_results`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `assignment_results` (
  `assignment_result_id` int(20) NOT NULL AUTO_INCREMENT,
  `assignment_id` int(20) NOT NULL,
  `teacher_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `rank` int(2) DEFAULT NULL,
  `grade` int(2) DEFAULT NULL,
  `is_deleted` varchar(45) DEFAULT NULL,
  `completed_by_student` tinyint(1) DEFAULT NULL,
  `checked_by_teacher` tinyint(1) DEFAULT NULL,
  `teacher_has_commented` tinyint(1) DEFAULT NULL,
  `teacher_comment` varchar(150) DEFAULT NULL,
  `is_pending` tinyint(1) DEFAULT NULL,
  `is_resubmission` tinyint(1) DEFAULT NULL,
  `student_submission_link` varchar(500) DEFAULT NULL,
  `checked_for_plagiarism` tinyint(1) DEFAULT NULL,
  `plagiarism_result_link` varchar(500) DEFAULT NULL,
  `plagiarism_result` int(2) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`assignment_result_id`),
  KEY `assignment_results_assignments` (`assignment_id`),
  KEY `assignment_results_prime_students` (`student_id`),
  KEY `assignment_results_prime_teachers` (`teacher_id`),
  CONSTRAINT `assignment_results_assignments` FOREIGN KEY (`assignment_id`) REFERENCES `assignments` (`assignment_id`),
  CONSTRAINT `assignment_results_prime_students` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`),
  CONSTRAINT `assignment_results_prime_teachers` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `assignments`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `assignments` (
  `assignment_id` int(20) NOT NULL AUTO_INCREMENT,
  `type` varchar(45) DEFAULT NULL COMMENT 'Division or Individual',
  `school_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `teacher_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `link` varchar(500) DEFAULT NULL,
  `is_expired` tinyint(1) DEFAULT NULL,
  `is_session_to_session` tinyint(1) DEFAULT NULL,
  `from_session_id` int(20) DEFAULT NULL,
  `to_session_id` int(20) DEFAULT NULL,
  `start_date` datetime(6) DEFAULT NULL,
  `expiry_date` datetime(6) DEFAULT NULL,
  `each_assignment_is_unique` tinyint(1) DEFAULT NULL,
  `has_student_online_submission` tinyint(1) DEFAULT NULL,
  `check_for_plagiarism` tinyint(1) DEFAULT NULL,
  `has_grading` tinyint(1) DEFAULT NULL,
  `passing_grade` int(2) DEFAULT NULL,
  `max_grade` int(2) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_closed` tinyint(1) DEFAULT NULL,
  `start_notification_sent` tinyint(1) DEFAULT NULL,
  `expiring_notification_sent` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`assignment_id`),
  KEY `assignments_prime_teachers` (`teacher_id`),
  KEY `assignments_subjects` (`subject_id`),
  KEY `fk_assignments_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_assignments_school_div1_idx` (`school_div_id`),
  KEY `fk_assignments_prime_schools1_idx` (`school_id`),
  KEY `fk_assignments_school_class1_idx` (`school_class_id`),
  CONSTRAINT `assignments_prime_teachers` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`),
  CONSTRAINT `assignments_subjects` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`),
  CONSTRAINT `fk_assignments_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_assignments_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_assignments_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_assignments_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `attendance_daily`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `attendance_daily` (
  `attendance_daily_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `timetable_id` int(20) NOT NULL,
  `attendance_title` varchar(255) DEFAULT NULL,
  `attendance_time_start` datetime(6) DEFAULT NULL,
  `attendance_time_end` datetime(6) DEFAULT NULL,
  `attendance_total` int(2) DEFAULT NULL,
  `attendance_present` int(2) DEFAULT NULL,
  `attendance_absent` int(2) DEFAULT NULL,
  `attendance_taken` tinyint(1) DEFAULT NULL,
  `attendance_notification_sent` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `attendance_taken_by_user_prime_id` int(20) NOT NULL,
  `attendance_taken_by_user_account_id` int(20) DEFAULT NULL,
  `attendance_taken_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`attendance_daily_id`),
  KEY `fk_attendance_daily_school_div1_idx` (`school_div_id`),
  KEY `fk_attendance_daily_timetable1_idx` (`timetable_id`),
  KEY `fk_attendance_daily_prime_users1_idx` (`attendance_taken_by_user_prime_id`),
  KEY `fk_attendance_daily_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_attendance_daily_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_attendance_daily_prime_users1` FOREIGN KEY (`attendance_taken_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_attendance_daily_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_attendance_daily_timetable1` FOREIGN KEY (`timetable_id`) REFERENCES `timetable` (`timetable_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `attendance_daily_student_list`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `attendance_daily_student_list` (
  `attendance_daily_student_list_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `attendance_daily_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `class_teacher_id` int(20) DEFAULT '0',
  `student_id` int(20) NOT NULL,
  `date` date NOT NULL,
  `is_deleted` tinyint(1) DEFAULT '0',
  `student_is_present` tinyint(1) NOT NULL DEFAULT '0',
  `student_is_late` tinyint(1) NOT NULL DEFAULT '0',
  `student_is_expected` tinyint(1) NOT NULL DEFAULT '1',
  `check_in_submitted` tinyint(1) DEFAULT NULL,
  `school_over_notification_sent` tinyint(1) DEFAULT '0',
  `date_created` datetime(6) NOT NULL,
  `date_modified` datetime(6) NOT NULL,
  PRIMARY KEY (`attendance_daily_student_list_id`),
  KEY `attendance_daily_class_teacher` (`class_teacher_id`),
  KEY `attendance_daily_prime_students` (`student_id`),
  KEY `attendance_daily_school_div` (`school_div_id`),
  KEY `fk_attendance_daily_student_list_attendance_daily1_idx` (`attendance_daily_id`),
  KEY `fk_attendance_daily_student_list_school_class1_idx` (`school_class_id`),
  KEY `fk_attendance_daily_student_list_prime_schools1_idx` (`school_id`),
  CONSTRAINT `attendance_daily_class_teacher` FOREIGN KEY (`class_teacher_id`) REFERENCES `class_teacher` (`class_teacher_id`),
  CONSTRAINT `attendance_daily_prime_students` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`),
  CONSTRAINT `attendance_daily_school_div` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`),
  CONSTRAINT `fk_attendance_daily_student_list_attendance_daily1` FOREIGN KEY (`attendance_daily_id`) REFERENCES `attendance_daily` (`attendance_daily_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_attendance_daily_student_list_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_attendance_daily_student_list_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `attendance_period`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `attendance_period` (
  `attendance_period_id` int(20) NOT NULL AUTO_INCREMENT,
  `teacher_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `timetable_daily_id` int(20) NOT NULL,
  `attendance_title` varchar(255) DEFAULT NULL,
  `attendance_time_start` datetime(6) DEFAULT NULL,
  `attendance_time_end` datetime(6) DEFAULT NULL,
  `attendance_total` int(2) DEFAULT NULL,
  `attendance_present` int(2) DEFAULT NULL,
  `attendance_absent` int(2) DEFAULT NULL,
  `attendance_taken` tinyint(1) DEFAULT NULL,
  `attendance_notification_sent` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `attendance_taken_by_user_account_id` int(20) DEFAULT NULL,
  `attendance_taken_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `attendance_taken_by_user_prime_id` int(20) NOT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`attendance_period_id`),
  KEY `fk_attendance_period_timetable_daily1_idx` (`timetable_daily_id`),
  KEY `fk_attendance_period_prime_users1_idx` (`attendance_taken_by_user_prime_id`),
  KEY `fk_attendance_period_prime_schools1_idx` (`school_id`),
  KEY `fk_attendance_period_prime_teachers1_idx` (`teacher_id`),
  CONSTRAINT `fk_attendance_period_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_attendance_period_prime_teachers1` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_attendance_period_prime_users1` FOREIGN KEY (`attendance_taken_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_attendance_period_timetable_daily1` FOREIGN KEY (`timetable_daily_id`) REFERENCES `timetable_daily` (`timetable_daily_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `attendance_period_student_list`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `attendance_period_student_list` (
  `attendance_period_student_list_id` int(20) NOT NULL AUTO_INCREMENT,
  `attendance_period_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `period_number` int(1) NOT NULL,
  `date` date NOT NULL,
  `student_is_expected` tinyint(1) NOT NULL DEFAULT '0',
  `student_is_late` tinyint(1) NOT NULL DEFAULT '0',
  `student_is_present` tinyint(1) NOT NULL DEFAULT '0',
  `check_in_submitted` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) NOT NULL,
  `date_modified` datetime(6) NOT NULL,
  PRIMARY KEY (`attendance_period_student_list_id`),
  KEY `attendance_period_prime_students` (`student_id`),
  KEY `attendance_period_school_div` (`school_div_id`),
  KEY `fk_attendance_period_student_list_attendance_period1_idx` (`attendance_period_id`),
  KEY `fk_attendance_period_student_list_subjects1_idx` (`subject_id`),
  KEY `fk_attendance_period_student_list_school_class1_idx` (`school_class_id`),
  KEY `fk_attendance_period_student_list_prime_schools1_idx` (`school_id`),
  CONSTRAINT `attendance_period_prime_students` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`),
  CONSTRAINT `attendance_period_school_div` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`),
  CONSTRAINT `fk_attendance_period_student_list_attendance_period1` FOREIGN KEY (`attendance_period_id`) REFERENCES `attendance_period` (`attendance_period_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_attendance_period_student_list_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_attendance_period_student_list_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_attendance_period_student_list_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `aya_events`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `aya_events` (
  `event_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `event_type` varchar(45) DEFAULT NULL,
  `event_start_date` datetime(6) DEFAULT NULL,
  `event_end_date` datetime(6) DEFAULT NULL,
  `event_title` varchar(150) DEFAULT NULL,
  `event_location` varchar(150) DEFAULT NULL,
  `event_short_description` varchar(250) DEFAULT NULL,
  `event_description` text,
  `event_has_image` tinyint(1) DEFAULT NULL,
  `event_image_link` varchar(500) DEFAULT NULL,
  `event_abb` varchar(3) DEFAULT NULL,
  `is_public` tinyint(1) DEFAULT NULL,
  `location_lat` double(10,6) DEFAULT NULL,
  `location_lan` double(10,6) DEFAULT NULL,
  `has_entry_fee` tinyint(1) DEFAULT NULL,
  `entry_fee` double(15,2) DEFAULT NULL,
  `is_expired` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_live` tinyint(1) DEFAULT NULL,
  `has_itinerary` tinyint(1) DEFAULT NULL,
  `event_attendees_count` int(2) DEFAULT NULL,
  `one_hour_notification_sent` tinyint(1) DEFAULT NULL,
  `one_day_notification_sent` tinyint(1) DEFAULT NULL,
  `event_start_notification_sent` tinyint(1) DEFAULT NULL,
  `event_end_notification_sent` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`event_id`),
  KEY `fk_events_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_aya_events_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_aya_events_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_events_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `chapters`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `chapters` (
  `chapter_id` int(20) NOT NULL AUTO_INCREMENT,
  `chapter_title` varchar(255) NOT NULL,
  `chapter_description` text NOT NULL,
  `subject_id` int(20) NOT NULL,
  `chapter_position` int(2) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `quiz_difficulty_gradient` int(2) DEFAULT NULL COMMENT 'Intialize to 925',
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`chapter_id`),
  KEY `chapters_subjects` (`subject_id`),
  KEY `fk_chapters_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `chapters_subjects` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`),
  CONSTRAINT `fk_chapters_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `chat`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `chat` (
  `chat_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `chat_type` varchar(45) DEFAULT NULL,
  `room` varchar(500) DEFAULT NULL,
  `title` varchar(150) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `chat_image_link` varchar(500) DEFAULT NULL,
  `last_message` text,
  `total_message_count` int(20) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`chat_id`),
  KEY `fk_chat_prime_schools1_idx` (`school_id`),
  KEY `fk_chat_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_chat_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_chat_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `chat_messages`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `chat_messages` (
  `chat_message` int(20) NOT NULL AUTO_INCREMENT,
  `chat_user_id` int(20) NOT NULL,
  `chat_id` int(20) NOT NULL,
  `message` text,
  `message_type` varchar(45) DEFAULT NULL,
  `message_firebase_id` varchar(250) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`chat_message`),
  KEY `fk_chat_messages_chat_users1_idx` (`chat_user_id`),
  KEY `fk_chat_messages_chat1_idx` (`chat_id`),
  CONSTRAINT `fk_chat_messages_chat1` FOREIGN KEY (`chat_id`) REFERENCES `chat` (`chat_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_chat_messages_chat_users1` FOREIGN KEY (`chat_user_id`) REFERENCES `chat_users` (`chat_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `chat_users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `chat_users` (
  `chat_user_id` int(20) NOT NULL AUTO_INCREMENT,
  `chat_id` int(20) NOT NULL,
  `is_creator` tinyint(1) DEFAULT NULL,
  `is_admin` tinyint(1) DEFAULT '0',
  `left_by_user` tinyint(1) DEFAULT '0',
  `blocked_by_user` tinyint(1) DEFAULT '0',
  `mute_by_user` tinyint(1) DEFAULT '0',
  `is_deleted` tinyint(1) DEFAULT NULL,
  `message_read_count` int(20) DEFAULT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_account_type` varchar(50) DEFAULT NULL,
  `user_sub_account_type` varchar(50) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`chat_user_id`),
  KEY `fk_chat_users_prime_users1_idx` (`user_prime_id`),
  KEY `fk_chat_users_chat1_idx` (`chat_id`),
  CONSTRAINT `fk_chat_users_chat1` FOREIGN KEY (`chat_id`) REFERENCES `chat` (`chat_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_chat_users_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `class_teacher`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `class_teacher` (
  `class_teacher_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_div_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `teacher_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`class_teacher_id`),
  KEY `class_teacher_prime_teachers` (`teacher_id`),
  KEY `class_teacher_school_div` (`school_div_id`),
  KEY `fk_class_teacher_prime_schools1_idx` (`school_id`),
  KEY `fk_class_teacher_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `class_teacher_prime_teachers` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`),
  CONSTRAINT `class_teacher_school_div` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`),
  CONSTRAINT `fk_class_teacher_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_class_teacher_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `classroom_location`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `classroom_location` (
  `class_room_location_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `class_room_title` varchar(150) NOT NULL,
  `class_room_description` varchar(500) DEFAULT NULL,
  `x1_lat` double(10,6) NOT NULL,
  `x1_lan` double(10,6) NOT NULL,
  `x2_lat` double(10,6) NOT NULL,
  `x2_lan` double(10,6) NOT NULL,
  `x3_lat` double(10,6) NOT NULL,
  `x3_lan` double(10,6) NOT NULL,
  `x4_lat` double(10,6) NOT NULL,
  `x4_lan` double(10,6) NOT NULL,
  `floor` varchar(10) NOT NULL,
  `class_room_lat` double(10,6) NOT NULL,
  `class_room_lan` double(10,6) NOT NULL,
  `class_room_has_image` tinyint(1) DEFAULT NULL,
  `class_room_image_link` varchar(500) DEFAULT NULL,
  `class_room_abb` varchar(3) DEFAULT NULL,
  `is_occupied` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`class_room_location_id`),
  KEY `classroom_location_prime_schools` (`school_id`),
  KEY `fk_classroom_location_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `classroom_location_prime_schools` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`),
  CONSTRAINT `fk_classroom_location_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `classroom_occupied`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `classroom_occupied` (
  `classroom_occupied_id` int(20) NOT NULL AUTO_INCREMENT,
  `class_room_location_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  PRIMARY KEY (`classroom_occupied_id`),
  KEY `fk_classroom_occupied_classroom_location1_idx` (`class_room_location_id`),
  KEY `fk_classroom_occupied_school_div1_idx` (`school_div_id`),
  CONSTRAINT `fk_classroom_occupied_classroom_location1` FOREIGN KEY (`class_room_location_id`) REFERENCES `classroom_location` (`class_room_location_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_classroom_occupied_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `client_support`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `client_support` (
  `client_support_id` int(20) NOT NULL AUTO_INCREMENT,
  `client_support_title` varchar(255) DEFAULT NULL,
  `client_support_description` varchar(1000) DEFAULT NULL,
  `client_support_room` varchar(255) DEFAULT NULL,
  `client_support_has_image` tinyint(1) DEFAULT NULL,
  `client_support_image_link` varchar(500) DEFAULT NULL,
  `client_support_urgency_level` int(2) DEFAULT NULL,
  `user_account_type` varchar(45) DEFAULT NULL,
  `client_support_is_closed` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_prime` tinyint(1) DEFAULT NULL,
  `last_message` text,
  `total_message_count` int(20) DEFAULT NULL,
  `created_by_client_support_user_id` int(20) DEFAULT NULL,
  `closed_by_client_support_user_id` int(20) DEFAULT NULL,
  `client_support_date_created` datetime(6) DEFAULT NULL,
  `client_support_date_modified` datetime(6) DEFAULT NULL,
  `client_support_date_closed` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`client_support_id`),
  KEY `fk_client_support_client_support_users1_idx` (`created_by_client_support_user_id`),
  KEY `fk_client_support_client_support_users2_idx` (`closed_by_client_support_user_id`),
  CONSTRAINT `fk_client_support_client_support_users1` FOREIGN KEY (`created_by_client_support_user_id`) REFERENCES `client_support_users` (`client_support_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_client_support_client_support_users2` FOREIGN KEY (`closed_by_client_support_user_id`) REFERENCES `client_support_users` (`client_support_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `client_support_messages`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `client_support_messages` (
  `client_support_message_id` int(20) NOT NULL AUTO_INCREMENT,
  `client_support_user_id` int(20) NOT NULL,
  `client_support_id` int(20) NOT NULL,
  `message_firebase_id` varchar(255) DEFAULT NULL,
  `message_text` text,
  `message_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`client_support_message_id`),
  KEY `fk_client_support_messages_client_support1_idx` (`client_support_id`),
  KEY `fk_client_support_messages_client_support_users1_idx` (`client_support_user_id`),
  CONSTRAINT `fk_client_support_messages_client_support1` FOREIGN KEY (`client_support_id`) REFERENCES `client_support` (`client_support_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_client_support_messages_client_support_users1` FOREIGN KEY (`client_support_user_id`) REFERENCES `client_support_users` (`client_support_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `client_support_prime_users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `client_support_prime_users` (
  `client_support_prime_user_id` int(20) NOT NULL AUTO_INCREMENT,
  `client_support_user_id` int(20) NOT NULL,
  `client_support_id` int(20) NOT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_sub_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`client_support_prime_user_id`),
  KEY `fk_client_support_prime_users_client_support_users1_idx` (`client_support_user_id`),
  KEY `fk_client_support_prime_users_prime_users1_idx` (`user_prime_id`),
  KEY `fk_client_support_prime_users_client_support1_idx` (`client_support_id`),
  CONSTRAINT `fk_client_support_prime_users_client_support1` FOREIGN KEY (`client_support_id`) REFERENCES `client_support` (`client_support_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_client_support_prime_users_client_support_users1` FOREIGN KEY (`client_support_user_id`) REFERENCES `client_support_users` (`client_support_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_client_support_prime_users_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `client_support_users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `client_support_users` (
  `client_support_user_id` int(20) NOT NULL AUTO_INCREMENT,
  `client_support_id` int(20) NOT NULL,
  `user_id` int(20) NOT NULL,
  `is_prime` tinyint(1) DEFAULT NULL,
  `mute_by_user` tinyint(1) DEFAULT NULL,
  `message_read_count` int(20) DEFAULT NULL,
  `is_creator` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`client_support_user_id`),
  KEY `fk_client_support_users_users1_idx` (`user_id`),
  KEY `fk_client_support_users_client_support1_idx` (`client_support_id`),
  CONSTRAINT `fk_client_support_users_client_support1` FOREIGN KEY (`client_support_id`) REFERENCES `client_support` (`client_support_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_client_support_users_users1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `club`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `club` (
  `club_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `has_title_image` tinyint(1) DEFAULT NULL,
  `title_image` varchar(500) DEFAULT NULL,
  `has_image` tinyint(1) DEFAULT NULL,
  `image_link` varchar(500) DEFAULT NULL,
  `club_abb` varchar(3) DEFAULT NULL,
  `description` text,
  `room` varchar(500) DEFAULT NULL,
  `last_message` text,
  `number_of_members` int(10) DEFAULT NULL,
  `total_messages_count` int(20) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`club_id`),
  KEY `club_prime_schools` (`school_id`),
  KEY `club_prime_users` (`created_by_user_prime_id`),
  CONSTRAINT `club_prime_schools` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`),
  CONSTRAINT `club_prime_users` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `club_admins`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `club_admins` (
  `club_admin_id` int(20) NOT NULL AUTO_INCREMENT,
  `club_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `club_member_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`club_admin_id`),
  KEY `club_admins_club` (`club_id`),
  KEY `club_admins_club_members` (`club_member_id`),
  CONSTRAINT `club_admins_club` FOREIGN KEY (`club_id`) REFERENCES `club` (`club_id`),
  CONSTRAINT `club_admins_club_members` FOREIGN KEY (`club_member_id`) REFERENCES `club_members` (`club_member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `club_chat_messages`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `club_chat_messages` (
  `club_chat_message_id` int(20) NOT NULL AUTO_INCREMENT,
  `club_id` int(20) NOT NULL,
  `chat_club_member_id` int(20) NOT NULL,
  `firebase_message_id` varchar(250) DEFAULT NULL,
  `message` text,
  `message_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`club_chat_message_id`),
  KEY `fk_club_discussions_club1_idx` (`club_id`),
  KEY `fk_club_discussions_club_members1_idx` (`chat_club_member_id`),
  CONSTRAINT `fk_club_discussions_club1` FOREIGN KEY (`club_id`) REFERENCES `club` (`club_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_club_discussions_club_members1` FOREIGN KEY (`chat_club_member_id`) REFERENCES `club_members` (`club_member_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `club_events`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `club_events` (
  `club_event_id` int(20) NOT NULL AUTO_INCREMENT,
  `club_id` int(20) NOT NULL,
  `event_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`club_event_id`),
  KEY `fk_school_events_events1_idx` (`event_id`),
  KEY `fk_club_events_club1_idx` (`club_id`),
  CONSTRAINT `fk_club_events_club1` FOREIGN KEY (`club_id`) REFERENCES `club` (`club_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_school_events_events10` FOREIGN KEY (`event_id`) REFERENCES `aya_events` (`event_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `club_images`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `club_images` (
  `club_image_id` int(20) NOT NULL AUTO_INCREMENT,
  `club_id` int(20) NOT NULL,
  `image_title` varchar(150) DEFAULT NULL,
  `image_link` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_club_admin_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`club_image_id`),
  KEY `fk_club_images_club_admins1_idx` (`created_by_club_admin_id`),
  KEY `fk_club_images_club1_idx` (`club_id`),
  CONSTRAINT `fk_club_images_club1` FOREIGN KEY (`club_id`) REFERENCES `club` (`club_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_club_images_club_admins1` FOREIGN KEY (`created_by_club_admin_id`) REFERENCES `club_admins` (`club_admin_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `club_members`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `club_members` (
  `club_member_id` int(20) NOT NULL AUTO_INCREMENT,
  `club_pending_member_id` int(20) NOT NULL,
  `club_id` int(20) NOT NULL,
  `approved_by_admin_id` int(20) DEFAULT NULL,
  `is_admin` tinyint(1) DEFAULT NULL,
  `is_mute` tinyint(1) DEFAULT NULL,
  `last_read_messages_count` int(2) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`club_member_id`),
  KEY `club_members_club` (`club_id`),
  KEY `club_members_club_admins` (`approved_by_admin_id`),
  KEY `club_members_prime_users` (`user_prime_id`),
  KEY `fk_club_members_club_pending_members1_idx` (`club_pending_member_id`),
  CONSTRAINT `club_members_club` FOREIGN KEY (`club_id`) REFERENCES `club` (`club_id`),
  CONSTRAINT `club_members_club_admins` FOREIGN KEY (`approved_by_admin_id`) REFERENCES `club_admins` (`club_admin_id`),
  CONSTRAINT `club_members_prime_users` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`),
  CONSTRAINT `fk_club_members_club_pending_members1` FOREIGN KEY (`club_pending_member_id`) REFERENCES `club_pending_members` (`club_pending_member_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `club_pending_members`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `club_pending_members` (
  `club_pending_member_id` int(20) NOT NULL AUTO_INCREMENT,
  `club_id` int(20) NOT NULL,
  `is_approved` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_sub_account_type` varchar(45) DEFAULT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`club_pending_member_id`),
  KEY `club_pending_members_club` (`club_id`),
  KEY `club_pending_members_prime_users` (`user_prime_id`),
  CONSTRAINT `club_pending_members_club` FOREIGN KEY (`club_id`) REFERENCES `club` (`club_id`),
  CONSTRAINT `club_pending_members_prime_users` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `connection_request`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `connection_request` (
  `connection_request_id` int(20) NOT NULL AUTO_INCREMENT,
  `request_accepted` tinyint(1) DEFAULT NULL,
  `request_pending` tinyint(1) DEFAULT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_account_type` varchar(45) DEFAULT NULL,
  `connection_user_prime_id` int(20) NOT NULL,
  `connection_user_account_id` int(20) DEFAULT NULL,
  `connection_user_account_type` varchar(45) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`connection_request_id`),
  KEY `fk_friend_request_prime_users1_idx` (`user_prime_id`),
  KEY `fk_friend_request_prime_users2_idx` (`connection_user_prime_id`),
  CONSTRAINT `fk_friend_request_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_friend_request_prime_users2` FOREIGN KEY (`connection_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `contact_chat`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `contact_chat` (
  `contact_chat_id` int(20) NOT NULL AUTO_INCREMENT,
  `contact_id` int(20) NOT NULL,
  `chat_id` int(20) NOT NULL,
  PRIMARY KEY (`contact_chat_id`),
  KEY `fk_contact_chat_contacts1_idx` (`contact_id`),
  KEY `fk_contact_chat_chat1_idx` (`chat_id`),
  CONSTRAINT `fk_contact_chat_chat1` FOREIGN KEY (`chat_id`) REFERENCES `chat` (`chat_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_contact_chat_contacts1` FOREIGN KEY (`contact_id`) REFERENCES `contacts` (`contact_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `contacts`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `contacts` (
  `contact_id` int(20) NOT NULL AUTO_INCREMENT,
  `is_contact_fixed` tinyint(1) DEFAULT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_account_type` varchar(45) DEFAULT NULL,
  `is_blocked_one` tinyint(1) DEFAULT NULL,
  `contact_user_prime_id` int(20) NOT NULL,
  `contact_user_account_id` int(20) DEFAULT NULL,
  `contact_user_account_type` varchar(45) DEFAULT NULL,
  `is_blocked_two` tinyint(1) DEFAULT NULL,
  `auto_connected` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`contact_id`),
  KEY `contacts_prime_users` (`user_prime_id`),
  KEY `fk_contacts_prime_users1_idx` (`contact_user_prime_id`),
  CONSTRAINT `contacts_prime_users` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`),
  CONSTRAINT `fk_contacts_prime_users1` FOREIGN KEY (`contact_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `contribue`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `contribue` (
  `contribue_id` int(20) NOT NULL AUTO_INCREMENT,
  `number_of_pledges` int(20) DEFAULT NULL,
  `number_of_comments` int(20) DEFAULT NULL,
  `number_of_likes` int(20) DEFAULT NULL,
  `has_image` tinyint(1) DEFAULT NULL,
  `image_link` varchar(500) DEFAULT NULL,
  `room` varchar(500) DEFAULT NULL,
  `title` varchar(150) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `lat` double DEFAULT NULL,
  `lan` double DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_closed` tinyint(1) DEFAULT NULL,
  `created_user_prime_id` int(20) NOT NULL,
  `created_user_account_id` int(20) DEFAULT NULL,
  `created_user_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`contribue_id`),
  KEY `fk_contribue_prime_users1_idx` (`created_user_prime_id`),
  CONSTRAINT `fk_contribue_prime_users1` FOREIGN KEY (`created_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `contribute_comments`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `contribute_comments` (
  `contribute_comment_id` int(20) NOT NULL AUTO_INCREMENT,
  `contribute_user_id` int(20) NOT NULL,
  `message_firebase_id` varchar(255) DEFAULT NULL,
  `message_type` varchar(45) DEFAULT NULL,
  `message` text,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`contribute_comment_id`),
  KEY `fk_contribute_comments_contribute_users1_idx` (`contribute_user_id`),
  CONSTRAINT `fk_contribute_comments_contribute_users1` FOREIGN KEY (`contribute_user_id`) REFERENCES `contribute_users` (`contribute_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `contribute_completed`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `contribute_completed` (
  `contribute_completed_id` int(20) NOT NULL AUTO_INCREMENT,
  `contribue_id` int(20) NOT NULL,
  `completed_contribute_user_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_completed` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`contribute_completed_id`),
  KEY `fk_contribute_completed_contribue1_idx` (`contribue_id`),
  KEY `fk_contribute_completed_contribute_users1_idx` (`completed_contribute_user_id`),
  CONSTRAINT `fk_contribute_completed_contribue1` FOREIGN KEY (`contribue_id`) REFERENCES `contribue` (`contribue_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_contribute_completed_contribute_users1` FOREIGN KEY (`completed_contribute_user_id`) REFERENCES `contribute_users` (`contribute_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `contribute_prime_users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `contribute_prime_users` (
  `contribute_prime_user_id` int(20) NOT NULL AUTO_INCREMENT,
  `contribute_users_contribute_user_id` int(20) NOT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`contribute_prime_user_id`),
  KEY `fk_contribute_prime_users_contribute_users1_idx` (`contribute_users_contribute_user_id`),
  KEY `fk_contribute_prime_users_prime_users1_idx` (`user_prime_id`),
  CONSTRAINT `fk_contribute_prime_users_contribute_users1` FOREIGN KEY (`contribute_users_contribute_user_id`) REFERENCES `contribute_users` (`contribute_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_contribute_prime_users_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `contribute_users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `contribute_users` (
  `contribute_user_id` int(20) NOT NULL AUTO_INCREMENT,
  `contribue_contribue_id` int(20) NOT NULL,
  `user_id` int(20) NOT NULL,
  `is_prime` tinyint(1) DEFAULT NULL,
  `has_pledged` tinyint(1) DEFAULT NULL,
  `has_completed_pledge` tinyint(1) DEFAULT NULL,
  `has_like` tinyint(1) DEFAULT NULL,
  `is_mute` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`contribute_user_id`),
  KEY `fk_contribute_users_contribue1_idx` (`contribue_contribue_id`),
  KEY `fk_contribute_users_users1_idx` (`user_id`),
  CONSTRAINT `fk_contribute_users_contribue1` FOREIGN KEY (`contribue_contribue_id`) REFERENCES `contribue` (`contribue_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_contribute_users_users1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `councilor`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `councilor` (
  `councilor_id` int(20) NOT NULL AUTO_INCREMENT,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modifed` datetime(6) DEFAULT NULL,
  `councilor_room` text,
  `prime_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  PRIMARY KEY (`councilor_id`),
  KEY `fk_councilor_prime_users1_idx` (`prime_id`),
  KEY `fk_councilor_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_councilor_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_councilor_prime_users1` FOREIGN KEY (`prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `councilor_chat`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `councilor_chat` (
  `councilor_chat_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) DEFAULT NULL,
  `description` text,
  `is_closed` tinyint(1) DEFAULT '0',
  `room` text,
  `councilor_id` int(20) NOT NULL,
  `prime_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modifed` datetime(6) DEFAULT NULL,
  `last_message` text,
  `type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`councilor_chat_id`),
  KEY `fk_councilor_chat_councilor1_idx` (`councilor_id`),
  KEY `fk_councilor_chat_prime_users1_idx` (`prime_id`),
  KEY `fk_councilor_chat_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_councilor_chat_councilor1` FOREIGN KEY (`councilor_id`) REFERENCES `councilor` (`councilor_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_councilor_chat_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_councilor_chat_prime_users1` FOREIGN KEY (`prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `councilor_chat_images`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `councilor_chat_images` (
  `councilor_chat_image_id` int(20) NOT NULL AUTO_INCREMENT,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `link` text,
  `councilor_chat_id` int(20) NOT NULL,
  `prime_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  PRIMARY KEY (`councilor_chat_image_id`),
  KEY `fk_councilor_chat_images_councilor_chat1_idx` (`councilor_chat_id`),
  KEY `fk_councilor_chat_images_prime_users1_idx` (`prime_id`),
  KEY `fk_councilor_chat_images_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_councilor_chat_images_councilor_chat1` FOREIGN KEY (`councilor_chat_id`) REFERENCES `councilor_chat` (`councilor_chat_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_councilor_chat_images_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_councilor_chat_images_prime_users1` FOREIGN KEY (`prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `councilor_chat_users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `councilor_chat_users` (
  `councilor_chat_user_id` int(20) NOT NULL AUTO_INCREMENT,
  `left_by_user` tinyint(1) DEFAULT '0',
  `mute_by_user` tinyint(1) DEFAULT '0',
  `date_modified` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `councilor_chat_id` int(20) NOT NULL,
  `prime_id` int(20) NOT NULL,
  PRIMARY KEY (`councilor_chat_user_id`),
  KEY `fk_councilor_chat_users_councilor_chat1_idx` (`councilor_chat_id`),
  KEY `fk_councilor_chat_users_prime_users1_idx` (`prime_id`),
  CONSTRAINT `fk_councilor_chat_users_councilor_chat1` FOREIGN KEY (`councilor_chat_id`) REFERENCES `councilor_chat` (`councilor_chat_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_councilor_chat_users_prime_users1` FOREIGN KEY (`prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `course_sem`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `course_sem` (
  `course_sem_id` int(20) NOT NULL AUTO_INCREMENT,
  `course_sem_title` varchar(100) NOT NULL,
  `course_sem_abbreviation` varchar(10) NOT NULL,
  `course_sem_description` varchar(500) DEFAULT NULL,
  `course_year_id` int(20) NOT NULL,
  `has_course_unit` tinyint(1) DEFAULT NULL,
  `current_course_unit_id` int(20) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `course_sem_has_image` tinyint(1) DEFAULT NULL,
  `course_sem_image_link` varchar(500) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`course_sem_id`),
  KEY `course_sem_course_year` (`course_year_id`),
  KEY `fk_course_sem_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `course_sem_course_year` FOREIGN KEY (`course_year_id`) REFERENCES `course_year` (`course_year_id`),
  CONSTRAINT `fk_course_sem_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `course_unit`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `course_unit` (
  `course_unit_id` int(20) NOT NULL AUTO_INCREMENT,
  `course_sem_id` int(20) NOT NULL,
  `course_unit_title` varchar(255) DEFAULT NULL,
  `course_unit_abbreviation` varchar(10) DEFAULT NULL,
  `course_unit_has_image` tinyint(1) DEFAULT NULL,
  `course_unit_image_link` varchar(500) DEFAULT NULL,
  `course_unit_description` varchar(500) DEFAULT NULL,
  `is_deleted` int(20) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`course_unit_id`),
  KEY `fk_course_unit_course_sem1_idx` (`course_sem_id`),
  KEY `fk_course_unit_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_course_unit_course_sem1` FOREIGN KEY (`course_sem_id`) REFERENCES `course_sem` (`course_sem_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_course_unit_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `course_year`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `course_year` (
  `course_year_id` int(20) NOT NULL AUTO_INCREMENT,
  `course_year_title` varchar(100) NOT NULL,
  `course_year_abbreviation` varchar(10) NOT NULL,
  `course_id` int(20) NOT NULL,
  `has_course_sem` tinyint(1) DEFAULT NULL,
  `current_course_sem_id` int(20) DEFAULT NULL,
  `course_year_description` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `course_year_has_image` tinyint(1) DEFAULT NULL,
  `course_year_image_link` varchar(500) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`course_year_id`),
  KEY `course_year_courses` (`course_id`),
  KEY `fk_course_year_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `course_year_courses` FOREIGN KEY (`course_id`) REFERENCES `courses` (`course_id`),
  CONSTRAINT `fk_course_year_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `courses`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `courses` (
  `course_id` int(20) NOT NULL AUTO_INCREMENT COMMENT 'SSC , HSC-Arts, HSC-Science, EXTC, MBA-Finance',
  `course_title` varchar(255) NOT NULL,
  `course_abbreviation` varchar(10) NOT NULL,
  `stream_id` int(20) NOT NULL,
  `course_has_image` tinyint(1) DEFAULT NULL,
  `course_image_link` varchar(500) DEFAULT NULL,
  `course_description` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`course_id`),
  KEY `fk_courses_stream1_idx` (`stream_id`),
  KEY `fk_courses_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_courses_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_courses_stream1` FOREIGN KEY (`stream_id`) REFERENCES `stream` (`stream_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='SSC , HSC-Arts, HSC-Science, EXTC, MBA-Finance';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `courses_offered_by_schools`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `courses_offered_by_schools` (
  `courses_offered_id` int(20) NOT NULL AUTO_INCREMENT,
  `stream_schools_id` int(20) NOT NULL,
  `course_id` int(20) NOT NULL,
  `course_cost` double(15,2) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`courses_offered_id`),
  KEY `courses_offered_by_schools_courses` (`course_id`),
  KEY `courses_offered_by_schools_stream_schools` (`stream_schools_id`),
  KEY `fk_courses_offered_by_schools_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `courses_offered_by_schools_courses` FOREIGN KEY (`course_id`) REFERENCES `courses` (`course_id`),
  CONSTRAINT `courses_offered_by_schools_stream_schools` FOREIGN KEY (`stream_schools_id`) REFERENCES `stream_schools` (`stream_schools_id`),
  CONSTRAINT `fk_courses_offered_by_schools_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `deductions_component_1`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `deductions_component_1` (
  `deductions_component_1_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `salary_deduction_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`deductions_component_1_id`),
  KEY `fk_deductions_component_1_salary_deductions1_idx` (`salary_deduction_id`),
  CONSTRAINT `fk_deductions_component_1_salary_deductions1` FOREIGN KEY (`salary_deduction_id`) REFERENCES `salary_deductions` (`salary_deduction_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `deductions_component_10`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `deductions_component_10` (
  `deductions_component_10_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `salary_deduction_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`deductions_component_10_id`),
  KEY `deductions_component_5_salary_deductions` (`salary_deduction_id`),
  CONSTRAINT `deductions_component_5_salary_deductions000` FOREIGN KEY (`salary_deduction_id`) REFERENCES `salary_deductions` (`salary_deduction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `deductions_component_2`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `deductions_component_2` (
  `deductions_component_2_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `salary_deduction_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`deductions_component_2_id`),
  KEY `deductions_component_2_salary_deductions` (`salary_deduction_id`),
  CONSTRAINT `deductions_component_2_salary_deductions` FOREIGN KEY (`salary_deduction_id`) REFERENCES `salary_deductions` (`salary_deduction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `deductions_component_3`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `deductions_component_3` (
  `deductions_component_3_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `salary_deduction_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`deductions_component_3_id`),
  KEY `deductions_component_3_salary_deductions` (`salary_deduction_id`),
  CONSTRAINT `deductions_component_3_salary_deductions` FOREIGN KEY (`salary_deduction_id`) REFERENCES `salary_deductions` (`salary_deduction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `deductions_component_4`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `deductions_component_4` (
  `deductions_component_4_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `salary_deduction_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`deductions_component_4_id`),
  KEY `deductions_component_4_salary_deductions` (`salary_deduction_id`),
  CONSTRAINT `deductions_component_4_salary_deductions` FOREIGN KEY (`salary_deduction_id`) REFERENCES `salary_deductions` (`salary_deduction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `deductions_component_5`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `deductions_component_5` (
  `deductions_component_5_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `salary_deduction_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`deductions_component_5_id`),
  KEY `deductions_component_5_salary_deductions` (`salary_deduction_id`),
  CONSTRAINT `deductions_component_5_salary_deductions` FOREIGN KEY (`salary_deduction_id`) REFERENCES `salary_deductions` (`salary_deduction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `deductions_component_6`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `deductions_component_6` (
  `deductions_component_6_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `salary_deduction_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`deductions_component_6_id`),
  KEY `deductions_component_5_salary_deductions` (`salary_deduction_id`),
  CONSTRAINT `deductions_component_5_salary_deductions0` FOREIGN KEY (`salary_deduction_id`) REFERENCES `salary_deductions` (`salary_deduction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `deductions_component_7`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `deductions_component_7` (
  `deductions_component_7_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `salary_deduction_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`deductions_component_7_id`),
  KEY `deductions_component_5_salary_deductions` (`salary_deduction_id`),
  CONSTRAINT `deductions_component_5_salary_deductions01` FOREIGN KEY (`salary_deduction_id`) REFERENCES `salary_deductions` (`salary_deduction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `deductions_component_8`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `deductions_component_8` (
  `deductions_component_8_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `salary_deduction_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`deductions_component_8_id`),
  KEY `deductions_component_5_salary_deductions` (`salary_deduction_id`),
  CONSTRAINT `deductions_component_5_salary_deductions00` FOREIGN KEY (`salary_deduction_id`) REFERENCES `salary_deductions` (`salary_deduction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `deductions_component_9`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `deductions_component_9` (
  `deductions_component_9_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `salary_deduction_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`deductions_component_9_id`),
  KEY `deductions_component_5_salary_deductions` (`salary_deduction_id`),
  CONSTRAINT `deductions_component_5_salary_deductions001` FOREIGN KEY (`salary_deduction_id`) REFERENCES `salary_deductions` (`salary_deduction_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss` (
  `discuss_id` int(20) NOT NULL AUTO_INCREMENT,
  `discuss_type` varchar(45) DEFAULT NULL,
  `has_message` tinyint(1) DEFAULT NULL,
  `message` text,
  `has_poll` tinyint(1) DEFAULT '0',
  `number_of_options` int(2) DEFAULT NULL,
  `poll_expiry_date` datetime(6) DEFAULT NULL,
  `has_poll_expired` tinyint(1) DEFAULT '0',
  `has_image` tinyint(1) DEFAULT '0',
  `image_link` varchar(500) DEFAULT NULL,
  `answer_room` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_flagged` tinyint(1) DEFAULT NULL,
  `flag_reviewed` tinyint(1) DEFAULT NULL,
  `flag_count` int(2) DEFAULT NULL,
  `like_count` int(2) DEFAULT NULL,
  `fav_count` int(2) DEFAULT NULL,
  `messages_count` int(2) DEFAULT NULL,
  `total_vote_count` int(2) DEFAULT NULL,
  `created_by_discuss_user_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_id`),
  KEY `fk_discuss_discuss_users1_idx` (`created_by_discuss_user_id`),
  CONSTRAINT `fk_discuss_discuss_users1` FOREIGN KEY (`created_by_discuss_user_id`) REFERENCES `discuss_users` (`discuss_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss_club`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss_club` (
  `discuss_club_id` int(20) NOT NULL AUTO_INCREMENT,
  `club_id` int(20) NOT NULL,
  `discuss_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_club_id`),
  KEY `fk_discuss_teacher_prime_schools1_idx` (`school_id`),
  KEY `fk_discuss_teachers_discuss1_idx` (`discuss_id`),
  KEY `fk_discuss_club_club1_idx` (`club_id`),
  CONSTRAINT `fk_discuss_club_club1` FOREIGN KEY (`club_id`) REFERENCES `club` (`club_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_teacher_prime_schools120` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_teachers_discuss100` FOREIGN KEY (`discuss_id`) REFERENCES `discuss` (`discuss_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss_employees`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss_employees` (
  `discuss_employee_id` int(20) NOT NULL AUTO_INCREMENT,
  `discuss_id` int(20) NOT NULL,
  `employee_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_employee_id`),
  KEY `fk_discuss_teacher_prime_schools1_idx` (`school_id`),
  KEY `fk_discuss_staff_employees1_idx` (`employee_id`),
  KEY `fk_discuss_employees_discuss1_idx` (`discuss_id`),
  CONSTRAINT `fk_discuss_employees_discuss1` FOREIGN KEY (`discuss_id`) REFERENCES `discuss` (`discuss_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_staff_employees1` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_teacher_prime_schools11` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss_events`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss_events` (
  `discuss_event_id` int(20) NOT NULL AUTO_INCREMENT,
  `event_id` int(20) NOT NULL,
  `discuss_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_event_id`),
  KEY `fk_discuss_teacher_prime_schools1_idx` (`school_id`),
  KEY `fk_discuss_teachers_discuss1_idx` (`discuss_id`),
  KEY `fk_discuss_events_school_events1_idx` (`event_id`),
  CONSTRAINT `fk_discuss_events_school_events1` FOREIGN KEY (`event_id`) REFERENCES `aya_events` (`event_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_teacher_prime_schools1200` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_teachers_discuss1000` FOREIGN KEY (`discuss_id`) REFERENCES `discuss` (`discuss_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss_guest_schools`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss_guest_schools` (
  `discuss_guest_school_id` int(20) NOT NULL AUTO_INCREMENT,
  `discuss_id` int(20) NOT NULL,
  `guest_school_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_guest_school_id`),
  KEY `fk_discuss_guest_schools_discuss1_idx` (`discuss_id`),
  KEY `fk_discuss_guest_schools_guest_schools1_idx` (`guest_school_id`),
  CONSTRAINT `fk_discuss_guest_schools_discuss1` FOREIGN KEY (`discuss_id`) REFERENCES `discuss` (`discuss_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_guest_schools_guest_schools1` FOREIGN KEY (`guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss_polls`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss_polls` (
  `discuss_poll_id` int(20) NOT NULL AUTO_INCREMENT,
  `discuss_id` int(20) NOT NULL,
  `title` varchar(100) DEFAULT NULL,
  `vote_count` int(2) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_poll_id`),
  KEY `fk_discuss_poll_discuss1_idx` (`discuss_id`),
  CONSTRAINT `fk_discuss_poll_discuss1` FOREIGN KEY (`discuss_id`) REFERENCES `discuss` (`discuss_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss_school_class_ex_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss_school_class_ex_students` (
  `discuss_school_class_ex_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `discuss_id` int(20) NOT NULL,
  `ex_student_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `ex_student_class_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_school_class_ex_student_id`),
  KEY `fk_discuss_teacher_prime_schools1_idx` (`school_id`),
  KEY `fk_discuss_ex_students_prime_ex_students1_idx` (`ex_student_id`),
  KEY `fk_discuss_ex_students_ex_student_class1_idx` (`ex_student_class_id`),
  KEY `fk_discuss_school_class_ex_students_discuss1_idx` (`discuss_id`),
  CONSTRAINT `fk_discuss_ex_students_ex_student_class10` FOREIGN KEY (`ex_student_class_id`) REFERENCES `ex_student_class` (`ex_student_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_ex_students_prime_ex_students10` FOREIGN KEY (`ex_student_id`) REFERENCES `prime_ex_students` (`ex_student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_school_class_ex_students_discuss1` FOREIGN KEY (`discuss_id`) REFERENCES `discuss` (`discuss_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_teacher_prime_schools1100` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss_school_class_guardians`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss_school_class_guardians` (
  `discuss_school_class_guardian_id` int(20) NOT NULL AUTO_INCREMENT,
  `discuss_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `guardian_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_school_class_guardian_id`),
  KEY `fk_discuss_teacher_prime_schools1_idx` (`school_id`),
  KEY `fk_discuss_guardians_prime_guardians1_idx` (`guardian_id`),
  KEY `fk_discuss_guardians_school_class1_idx` (`school_class_id`),
  KEY `fk_discuss_school_guardians_discuss1_idx` (`discuss_id`),
  CONSTRAINT `fk_discuss_guardians_prime_guardians10` FOREIGN KEY (`guardian_id`) REFERENCES `prime_guardians` (`guardian_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_guardians_school_class10` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_school_guardians_discuss10` FOREIGN KEY (`discuss_id`) REFERENCES `discuss` (`discuss_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_teacher_prime_schools100` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss_school_ex_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss_school_ex_students` (
  `discuss_school_ex_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `discuss_id` int(20) NOT NULL,
  `ex_student_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_school_ex_student_id`),
  KEY `fk_discuss_teacher_prime_schools1_idx` (`school_id`),
  KEY `fk_discuss_ex_students_prime_ex_students1_idx` (`ex_student_id`),
  KEY `fk_discuss_school_ex_students_discuss1_idx` (`discuss_id`),
  CONSTRAINT `fk_discuss_ex_students_prime_ex_students1` FOREIGN KEY (`ex_student_id`) REFERENCES `prime_ex_students` (`ex_student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_school_ex_students_discuss1` FOREIGN KEY (`discuss_id`) REFERENCES `discuss` (`discuss_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_teacher_prime_schools110` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss_school_guardians`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss_school_guardians` (
  `discuss_school_guardian_id` int(20) NOT NULL AUTO_INCREMENT,
  `discuss_id` int(20) NOT NULL,
  `guardian_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_school_guardian_id`),
  KEY `fk_discuss_teacher_prime_schools1_idx` (`school_id`),
  KEY `fk_discuss_guardians_prime_guardians1_idx` (`guardian_id`),
  KEY `fk_discuss_school_guardians_discuss1_idx` (`discuss_id`),
  CONSTRAINT `fk_discuss_guardians_prime_guardians1` FOREIGN KEY (`guardian_id`) REFERENCES `prime_guardians` (`guardian_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_school_guardians_discuss1` FOREIGN KEY (`discuss_id`) REFERENCES `discuss` (`discuss_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_teacher_prime_schools10` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss_staff`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss_staff` (
  `discuss_staff_id` int(20) NOT NULL AUTO_INCREMENT,
  `discuss_id` int(20) NOT NULL,
  `staff_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_staff_id`),
  KEY `fk_discuss_teacher_prime_schools1_idx` (`school_id`),
  KEY `fk_discuss_teachers_discuss1_idx` (`discuss_id`),
  KEY `fk_discuss_staff_prime_staff1_idx` (`staff_id`),
  CONSTRAINT `fk_discuss_staff_prime_staff1` FOREIGN KEY (`staff_id`) REFERENCES `prime_staff` (`staff_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_teacher_prime_schools12` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_teachers_discuss10` FOREIGN KEY (`discuss_id`) REFERENCES `discuss` (`discuss_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss_students` (
  `discuss_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `discuss_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_student_id`),
  KEY `fk_discuss_student_school_class1_idx` (`school_class_id`),
  KEY `fk_discuss_students_prime_students1_idx` (`student_id`),
  KEY `fk_discuss_students_prime_schools1_idx` (`school_id`),
  KEY `fk_discuss_students_discuss1_idx` (`discuss_id`),
  CONSTRAINT `fk_discuss_student_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_students_discuss1` FOREIGN KEY (`discuss_id`) REFERENCES `discuss` (`discuss_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_students_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_students_prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss_subjects`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss_subjects` (
  `discuss_subject_id` int(20) NOT NULL AUTO_INCREMENT,
  `discuss_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `teacher_answer_room` varchar(500) DEFAULT NULL,
  `teacher_messages_count` int(2) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_subject_id`),
  KEY `fk_discuss_student_teacher_subjects1_idx` (`subject_id`),
  KEY `fk_discuss_student_teacher_prime_schools1_idx` (`school_id`),
  KEY `fk_discuss_subjects_discuss1_idx` (`discuss_id`),
  KEY `fk_discuss_subjects_school_class1_idx` (`school_class_id`),
  CONSTRAINT `fk_discuss_student_teacher_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_student_teacher_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_subjects_discuss1` FOREIGN KEY (`discuss_id`) REFERENCES `discuss` (`discuss_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_subjects_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss_teachers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss_teachers` (
  `discuss_teacher_id` int(20) NOT NULL AUTO_INCREMENT,
  `discuss_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `teacher_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_teacher_id`),
  KEY `fk_discuss_teacher_prime_schools1_idx` (`school_id`),
  KEY `fk_discuss_teachers_prime_teachers1_idx` (`teacher_id`),
  KEY `fk_discuss_teachers_discuss1_idx` (`discuss_id`),
  CONSTRAINT `fk_discuss_teacher_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_teachers_discuss1` FOREIGN KEY (`discuss_id`) REFERENCES `discuss` (`discuss_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_teachers_prime_teachers1` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss_user_messages`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss_user_messages` (
  `discuss_user_message_id` int(20) NOT NULL AUTO_INCREMENT,
  `discuss_id` int(20) NOT NULL,
  `discuss_user_id` int(20) NOT NULL,
  `firebase_message_id` varchar(250) DEFAULT NULL,
  `message` text,
  `message_type` varchar(45) DEFAULT NULL,
  `is_teachers_answer` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_user_message_id`),
  KEY `fk_discuss_user_messages_discuss_users1_idx` (`discuss_user_id`),
  KEY `fk_discuss_user_messages_discuss1_idx` (`discuss_id`),
  CONSTRAINT `fk_discuss_user_messages_discuss1` FOREIGN KEY (`discuss_id`) REFERENCES `discuss` (`discuss_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_user_messages_discuss_users1` FOREIGN KEY (`discuss_user_id`) REFERENCES `discuss_users` (`discuss_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss_user_prime`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss_user_prime` (
  `discuss_user_prime_id` int(20) NOT NULL AUTO_INCREMENT,
  `discuss_user_id` int(20) NOT NULL,
  `discuss_id` int(20) NOT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_sub_account_type` varchar(45) DEFAULT NULL,
  `is_creator` tinyint(1) DEFAULT NULL,
  `is_fav` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_user_prime_id`),
  KEY `fk_discuss_created_by_user_prime_prime_users1_idx` (`user_prime_id`),
  KEY `fk_discuss_user_prime_discuss_users1_idx` (`discuss_user_id`),
  KEY `fk_discuss_user_prime_discuss1_idx` (`discuss_id`),
  CONSTRAINT `fk_discuss_created_by_user_prime_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_user_prime_discuss1` FOREIGN KEY (`discuss_id`) REFERENCES `discuss` (`discuss_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_user_prime_discuss_users1` FOREIGN KEY (`discuss_user_id`) REFERENCES `discuss_users` (`discuss_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss_user_votes`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss_user_votes` (
  `discuss_user_vote_id` int(20) NOT NULL AUTO_INCREMENT,
  `discuss_user_id` int(20) NOT NULL,
  `discuss_poll_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_user_vote_id`),
  KEY `fk_discuss_user_votes_discuss_users1_idx` (`discuss_user_id`),
  KEY `fk_discuss_user_votes_discuss_poll1_idx` (`discuss_poll_id`),
  CONSTRAINT `fk_discuss_user_votes_discuss_poll1` FOREIGN KEY (`discuss_poll_id`) REFERENCES `discuss_polls` (`discuss_poll_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_user_votes_discuss_users1` FOREIGN KEY (`discuss_user_id`) REFERENCES `discuss_users` (`discuss_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `discuss_users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `discuss_users` (
  `discuss_user_id` int(20) NOT NULL AUTO_INCREMENT,
  `discuss_id` int(20) NOT NULL,
  `user_id` int(20) NOT NULL,
  `has_liked` tinyint(1) DEFAULT NULL,
  `is_prime` tinyint(1) DEFAULT NULL,
  `has_flagged` tinyint(1) DEFAULT NULL,
  `has_answered_poll` tinyint(1) DEFAULT NULL,
  `is_mute` tinyint(1) DEFAULT NULL,
  `is_creator` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`discuss_user_id`),
  KEY `fk_discuss_users_users1_idx` (`user_id`),
  KEY `fk_discuss_users_discuss1_idx` (`discuss_id`),
  CONSTRAINT `fk_discuss_users_discuss1` FOREIGN KEY (`discuss_id`) REFERENCES `discuss` (`discuss_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_discuss_users_users1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `division_monitor`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `division_monitor` (
  `division_monitor_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`division_monitor_id`),
  KEY `class_monitor_prime_students` (`student_id`),
  KEY `class_monitor_school_div` (`school_div_id`),
  KEY `fk_division_monitor_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_division_monitor_school_class1_idx` (`school_class_id`),
  KEY `fk_division_monitor_prime_schools1_idx` (`school_id`),
  CONSTRAINT `class_monitor_prime_students` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`),
  CONSTRAINT `class_monitor_school_div` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`),
  CONSTRAINT `fk_division_monitor_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_division_monitor_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_division_monitor_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `earnings_component_1`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `earnings_component_1` (
  `earnings_component_1_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `salary_earning_id` int(20) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`earnings_component_1_id`),
  KEY `earnings_component_1_salary_earnings` (`salary_earning_id`),
  CONSTRAINT `earnings_component_1_salary_earnings` FOREIGN KEY (`salary_earning_id`) REFERENCES `salary_earnings` (`salary_earning_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `earnings_component_10`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `earnings_component_10` (
  `earnings_component_10_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `salary_earning_id` int(20) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`earnings_component_10_id`),
  KEY `earnings_component_5_salary_earnings` (`salary_earning_id`),
  CONSTRAINT `earnings_component_5_salary_earnings00000` FOREIGN KEY (`salary_earning_id`) REFERENCES `salary_earnings` (`salary_earning_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `earnings_component_2`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `earnings_component_2` (
  `earnings_component_2_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `salary_earning_id` int(20) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`earnings_component_2_id`),
  KEY `earnings_component_2_salary_earnings` (`salary_earning_id`),
  CONSTRAINT `earnings_component_2_salary_earnings` FOREIGN KEY (`salary_earning_id`) REFERENCES `salary_earnings` (`salary_earning_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `earnings_component_3`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `earnings_component_3` (
  `earnings_component_3_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `salary_earning_id` int(20) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`earnings_component_3_id`),
  KEY `earnings_component_3_salary_earnings` (`salary_earning_id`),
  CONSTRAINT `earnings_component_3_salary_earnings` FOREIGN KEY (`salary_earning_id`) REFERENCES `salary_earnings` (`salary_earning_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `earnings_component_4`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `earnings_component_4` (
  `earnings_component_4_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `salary_earning_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`earnings_component_4_id`),
  KEY `fk_earnings_component_4_salary_earnings1_idx` (`salary_earning_id`),
  CONSTRAINT `fk_earnings_component_4_salary_earnings1` FOREIGN KEY (`salary_earning_id`) REFERENCES `salary_earnings` (`salary_earning_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `earnings_component_5`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `earnings_component_5` (
  `earnings_component_5_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `salary_earning_id` int(20) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`earnings_component_5_id`),
  KEY `earnings_component_5_salary_earnings` (`salary_earning_id`),
  CONSTRAINT `earnings_component_5_salary_earnings` FOREIGN KEY (`salary_earning_id`) REFERENCES `salary_earnings` (`salary_earning_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `earnings_component_6`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `earnings_component_6` (
  `earnings_component_6_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `salary_earning_id` int(20) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`earnings_component_6_id`),
  KEY `earnings_component_5_salary_earnings` (`salary_earning_id`),
  CONSTRAINT `earnings_component_5_salary_earnings0` FOREIGN KEY (`salary_earning_id`) REFERENCES `salary_earnings` (`salary_earning_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `earnings_component_7`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `earnings_component_7` (
  `earnings_component_7_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `salary_earning_id` int(20) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`earnings_component_7_id`),
  KEY `earnings_component_5_salary_earnings` (`salary_earning_id`),
  CONSTRAINT `earnings_component_5_salary_earnings00` FOREIGN KEY (`salary_earning_id`) REFERENCES `salary_earnings` (`salary_earning_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `earnings_component_8`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `earnings_component_8` (
  `earnings_component_8_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `salary_earning_id` int(20) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`earnings_component_8_id`),
  KEY `earnings_component_5_salary_earnings` (`salary_earning_id`),
  CONSTRAINT `earnings_component_5_salary_earnings000` FOREIGN KEY (`salary_earning_id`) REFERENCES `salary_earnings` (`salary_earning_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `earnings_component_9`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `earnings_component_9` (
  `earnings_component_9_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `salary_earning_id` int(20) NOT NULL,
  `amount` double(15,2) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`earnings_component_9_id`),
  KEY `earnings_component_5_salary_earnings` (`salary_earning_id`),
  CONSTRAINT `earnings_component_5_salary_earnings0000` FOREIGN KEY (`salary_earning_id`) REFERENCES `salary_earnings` (`salary_earning_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `employee_attendance_daily`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `employee_attendance_daily` (
  `employee_attendance_daily_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `attendance_title` varchar(255) DEFAULT NULL,
  `attendance_total` int(2) DEFAULT NULL,
  `attendance_present` int(2) DEFAULT NULL,
  `attendance_absent` int(2) DEFAULT NULL,
  `attendance_taken` tinyint(1) DEFAULT NULL,
  `attendance_date` date DEFAULT NULL,
  `attendance_notification_sent` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `attendance_taken_by_user_account_id` int(20) DEFAULT NULL,
  `attendance_taken_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `attendance_taken_by_user_prime_id` int(20) NOT NULL,
  PRIMARY KEY (`employee_attendance_daily_id`),
  KEY `fk_attendance_daily_prime_users1_idx` (`attendance_taken_by_user_prime_id`),
  KEY `fk_attendance_daily_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_attendance_daily_prime_schools10` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_attendance_daily_prime_users10` FOREIGN KEY (`attendance_taken_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `employee_attendance_hourly`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `employee_attendance_hourly` (
  `employee_attendance_hourly_id` int(20) NOT NULL AUTO_INCREMENT,
  `employee_attendance_daily_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `attendance_title` varchar(255) DEFAULT NULL,
  `attendance_total` int(2) DEFAULT NULL,
  `attendance_present` int(2) DEFAULT NULL,
  `attendance_absent` int(2) DEFAULT NULL,
  `attendance_taken` tinyint(1) DEFAULT NULL,
  `attendance_time_start` datetime(6) DEFAULT NULL,
  `attendance_time_end` datetime(6) DEFAULT NULL,
  `attendance_notification_sent` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `attendance_taken_by_user_account_id` int(20) DEFAULT NULL,
  `attendance_taken_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `attendance_taken_by_user_prime_id` int(20) NOT NULL,
  PRIMARY KEY (`employee_attendance_hourly_id`),
  KEY `fk_attendance_daily_prime_users1_idx` (`attendance_taken_by_user_prime_id`),
  KEY `fk_attendance_daily_prime_schools1_idx` (`school_id`),
  KEY `fk_employee_attendance_hourly_employee_attendance_daily1_idx` (`employee_attendance_daily_id`),
  CONSTRAINT `fk_attendance_daily_prime_schools100` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_attendance_daily_prime_users100` FOREIGN KEY (`attendance_taken_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_employee_attendance_hourly_employee_attendance_daily1` FOREIGN KEY (`employee_attendance_daily_id`) REFERENCES `employee_attendance_daily` (`employee_attendance_daily_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `employee_list_daily_attendance`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `employee_list_daily_attendance` (
  `employee_list_daily_attendance_id` int(20) NOT NULL AUTO_INCREMENT,
  `employee_attendance_daily_id` int(20) NOT NULL,
  `employee_id` int(20) NOT NULL,
  `attendance_for_date` date DEFAULT NULL,
  `attendance_taken_at` datetime(6) DEFAULT NULL,
  `is_present` tinyint(1) DEFAULT NULL,
  `is_live` tinyint(1) DEFAULT NULL,
  `is_late` tinyint(1) DEFAULT NULL,
  `is_expected` tinyint(1) DEFAULT NULL,
  `is_pending` tinyint(1) DEFAULT NULL,
  `manually_set` tinyint(1) DEFAULT NULL,
  `check_in_submitted` tinyint(1) DEFAULT NULL,
  `notification_sent` tinyint(1) DEFAULT NULL,
  `teacher_daily_lecture_notification_sent` tinyint(1) DEFAULT NULL COMMENT 'Used only for teachers',
  `shift_over_notification_sent` tinyint(1) NOT NULL DEFAULT '0',
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`employee_list_daily_attendance_id`),
  KEY `fk_employee_daily_attendance_employees1_idx` (`employee_id`),
  KEY `fk_employee_list_daily_attendance_employee_attendance_daily_idx` (`employee_attendance_daily_id`),
  CONSTRAINT `fk_employee_daily_attendance_employees1` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_employee_list_daily_attendance_employee_attendance_daily1` FOREIGN KEY (`employee_attendance_daily_id`) REFERENCES `employee_attendance_daily` (`employee_attendance_daily_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `employee_list_hourly_attendance`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `employee_list_hourly_attendance` (
  `employee_list_hourly_attendance_id` int(20) NOT NULL AUTO_INCREMENT,
  `employee_attendance_hourly_id` int(20) NOT NULL,
  `employee_list_daily_attendance_id` int(20) NOT NULL,
  `employee_id` int(20) NOT NULL,
  `attendance_hour` int(2) DEFAULT NULL,
  `attendance_taken_at` datetime(6) DEFAULT NULL,
  `is_present` tinyint(1) DEFAULT NULL,
  `is_pending` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_live` tinyint(1) DEFAULT NULL COMMENT 'activate live after hour starts',
  `is_late` tinyint(1) DEFAULT NULL,
  `is_expected` tinyint(1) DEFAULT NULL,
  `manually_set` tinyint(1) DEFAULT NULL,
  `check_in_submitted` tinyint(1) DEFAULT NULL,
  `notification_sent` tinyint(1) DEFAULT NULL,
  `start_time` datetime(6) DEFAULT NULL,
  `ending_time` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`employee_list_hourly_attendance_id`),
  KEY `fk_employee_hourly_attendance_employees1_idx` (`employee_id`),
  KEY `fk_employee_list_hourly_attendance_employee_attendance_hour_idx` (`employee_attendance_hourly_id`),
  KEY `fk_employee_list_hourly_attendance_employee_list_daily_atte_idx` (`employee_list_daily_attendance_id`),
  CONSTRAINT `fk_employee_hourly_attendance_employees1` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_employee_list_hourly_attendance_employee_attendance_hourly1` FOREIGN KEY (`employee_attendance_hourly_id`) REFERENCES `employee_attendance_hourly` (`employee_attendance_hourly_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_employee_list_hourly_attendance_employee_list_daily_attend1` FOREIGN KEY (`employee_list_daily_attendance_id`) REFERENCES `employee_list_daily_attendance` (`employee_list_daily_attendance_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `employee_monthly_reviews`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `employee_monthly_reviews` (
  `employee_monthly_review_id` int(11) NOT NULL AUTO_INCREMENT,
  `subscription_client_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `school_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`employee_monthly_review_id`),
  KEY `fk_employee_monthly_reviews_subscription_clients1_idx` (`subscription_client_id`),
  KEY `fk_employee_monthly_reviews_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_employee_monthly_reviews_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_employee_monthly_reviews_subscription_clients1` FOREIGN KEY (`subscription_client_id`) REFERENCES `subscription_clients` (`subscription_client_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `employee_performance_review`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `employee_performance_review` (
  `employee_performance_review_id` int(20) NOT NULL AUTO_INCREMENT,
  `employee_supervisor_id` int(20) NOT NULL,
  `employee_monthly_review_id` int(11) NOT NULL,
  `supervisor_employee_id` int(20) NOT NULL,
  `employee_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `review_date` datetime(6) DEFAULT NULL,
  `is_submitted` tinyint(1) DEFAULT NULL,
  `review_title` varchar(150) DEFAULT NULL,
  `review_description` varchar(500) DEFAULT NULL,
  `attendance_and_punctuality` int(2) DEFAULT NULL,
  `communication_skill` int(2) DEFAULT NULL,
  `appearance` int(2) DEFAULT NULL,
  `productivity` int(2) DEFAULT NULL,
  `work_quantity` int(2) DEFAULT NULL,
  `work_quality` int(2) DEFAULT NULL,
  `work_consistency` int(2) DEFAULT NULL,
  `knowledge_of_job` int(2) DEFAULT NULL,
  `attitude` int(2) DEFAULT NULL,
  `judgement` int(2) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`employee_performance_review_id`),
  KEY `fk_employee_performance_review_prime_schools1_idx` (`school_id`),
  KEY `fk_employee_performance_review_employee_monthly_reviews1_idx` (`employee_monthly_review_id`),
  KEY `fk_employee_performance_review_employee_performance_reviewe_idx` (`employee_supervisor_id`),
  KEY `fk_employee_performance_review_employees2_idx` (`supervisor_employee_id`),
  KEY `fk_employee_performance_review_employees1_idx` (`employee_id`),
  CONSTRAINT `fk_employee_performance_review_employee_monthly_reviews1` FOREIGN KEY (`employee_monthly_review_id`) REFERENCES `employee_monthly_reviews` (`employee_monthly_review_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_employee_performance_review_employee_performance_reviewers1` FOREIGN KEY (`employee_supervisor_id`) REFERENCES `employee_supervisors` (`employee_supervisor_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_employee_performance_review_employees1` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_employee_performance_review_employees2` FOREIGN KEY (`supervisor_employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_employee_performance_review_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `employee_supervisors`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `employee_supervisors` (
  `employee_supervisor_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `employee_id` int(20) NOT NULL,
  `supervisor_employee_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`employee_supervisor_id`),
  KEY `fk_employee_performance_reviewers_employees1_idx` (`employee_id`),
  KEY `fk_employee_performance_reviewers_employees2_idx` (`supervisor_employee_id`),
  KEY `fk_employee_supervisors_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_employee_performance_reviewers_employees1` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_employee_performance_reviewers_employees2` FOREIGN KEY (`supervisor_employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_employee_supervisors_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `employees`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `employees` (
  `employee_id` int(20) NOT NULL AUTO_INCREMENT,
  `employee_reg_id` varchar(255) NOT NULL,
  `user_prime_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_sub_account_type` varchar(45) DEFAULT NULL,
  `shift_start_time` time DEFAULT NULL,
  `shift_end_time` time DEFAULT NULL,
  `number_of_working_hours` int(2) DEFAULT NULL,
  `enable_auto_attendance` tinyint(1) DEFAULT NULL,
  `has_hourly_attendance` tinyint(1) DEFAULT NULL,
  `has_performance_reviews` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_of_birth` date DEFAULT NULL,
  `employee_sex` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`employee_id`),
  KEY `employees_prime_schools` (`school_id`),
  KEY `employees_prime_users` (`user_prime_id`),
  CONSTRAINT `employees_prime_schools` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`),
  CONSTRAINT `employees_prime_users` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `enquiries`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `enquiries` (
  `enquiry_id` int(20) NOT NULL AUTO_INCREMENT,
  `guest_school_id` int(20) NOT NULL,
  `is_school_prime` tinyint(1) DEFAULT NULL,
  `enquiry_type` int(2) DEFAULT NULL,
  `enquiry_user_account_type` varchar(45) DEFAULT NULL,
  `enquiry_title` varchar(255) DEFAULT NULL,
  `enquiry_description` varchar(1000) DEFAULT NULL,
  `enquiry_has_image` tinyint(1) DEFAULT NULL,
  `enquiry_image_link` varchar(500) DEFAULT NULL,
  `enquiry_is_closed` tinyint(1) DEFAULT NULL,
  `enquiry_room` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `last_message` text,
  `total_message_count` int(20) DEFAULT NULL,
  `created_by_enquiry_user_id` int(20) NOT NULL,
  `closed_by_enquiry_user_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_closed` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`enquiry_id`),
  KEY `fk_enquiries_guest_schools1_idx` (`guest_school_id`),
  KEY `fk_enquiries_enquiry_users1_idx` (`created_by_enquiry_user_id`),
  KEY `fk_enquiries_enquiry_users2_idx` (`closed_by_enquiry_user_id`),
  CONSTRAINT `fk_enquiries_enquiry_users1` FOREIGN KEY (`created_by_enquiry_user_id`) REFERENCES `enquiry_users` (`enquiry_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_enquiries_enquiry_users2` FOREIGN KEY (`closed_by_enquiry_user_id`) REFERENCES `enquiry_users` (`enquiry_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_enquiries_guest_schools1` FOREIGN KEY (`guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `enquiries_prime_users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `enquiries_prime_users` (
  `enquiries_prime_user_id` int(20) NOT NULL AUTO_INCREMENT,
  `enquiry_id` int(20) NOT NULL,
  `enquiry_user_id` int(20) NOT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_sub_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`enquiries_prime_user_id`),
  KEY `fk_enquiries_prime_users_enquiry_users1_idx` (`enquiry_user_id`),
  KEY `fk_enquiries_prime_users_prime_users1_idx` (`user_prime_id`),
  KEY `fk_enquiries_prime_users_enquiries1_idx` (`enquiry_id`),
  CONSTRAINT `fk_enquiries_prime_users_enquiries1` FOREIGN KEY (`enquiry_id`) REFERENCES `enquiries` (`enquiry_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_enquiries_prime_users_enquiry_users1` FOREIGN KEY (`enquiry_user_id`) REFERENCES `enquiry_users` (`enquiry_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_enquiries_prime_users_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `enquiry_chat_messages`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `enquiry_chat_messages` (
  `enquiry_chat_message_id` int(20) NOT NULL AUTO_INCREMENT,
  `enquiry_id` int(20) NOT NULL,
  `enquiry_user_id` int(20) NOT NULL,
  `message` text,
  `firebase_message_id` varchar(255) DEFAULT NULL,
  `message_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`enquiry_chat_message_id`),
  KEY `fk_enquiry_chat_messages_enquiry_users1_idx` (`enquiry_user_id`),
  KEY `fk_enquiry_chat_messages_enquiries1_idx` (`enquiry_id`),
  CONSTRAINT `fk_enquiry_chat_messages_enquiries1` FOREIGN KEY (`enquiry_id`) REFERENCES `enquiries` (`enquiry_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_enquiry_chat_messages_enquiry_users1` FOREIGN KEY (`enquiry_user_id`) REFERENCES `enquiry_users` (`enquiry_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `enquiry_users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `enquiry_users` (
  `enquiry_user_id` int(20) NOT NULL AUTO_INCREMENT,
  `enquiry_id` int(20) NOT NULL,
  `user_id` int(20) NOT NULL,
  `is_mute` tinyint(1) DEFAULT NULL,
  `is_prime` tinyint(1) DEFAULT NULL,
  `is_creator` tinyint(1) DEFAULT NULL,
  `message_read_count` int(20) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`enquiry_user_id`),
  KEY `fk_enquiry_users_enquiries1_idx` (`enquiry_id`),
  KEY `fk_enquiry_users_users1_idx` (`user_id`),
  CONSTRAINT `fk_enquiry_users_enquiries1` FOREIGN KEY (`enquiry_id`) REFERENCES `enquiries` (`enquiry_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_enquiry_users_users1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `evaluate_student`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `evaluate_student` (
  `evaluate_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `student_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `auto_set` tinyint(1) DEFAULT NULL,
  `student_level` int(2) DEFAULT NULL,
  `student_average` int(2) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`evaluate_student_id`),
  KEY `fk_evaluate_student_prime_students1_idx` (`student_id`),
  KEY `fk_evaluate_student_subjects1_idx` (`subject_id`),
  CONSTRAINT `fk_evaluate_student_prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_evaluate_student_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `event_attendees`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `event_attendees` (
  `event_attendee_id` int(20) NOT NULL AUTO_INCREMENT,
  `event_id` int(20) NOT NULL,
  `user_id` int(20) NOT NULL,
  `is_prime` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_coordinator` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`event_attendee_id`),
  KEY `fk_event_attendees_events1_idx` (`event_id`),
  KEY `fk_event_attendees_users1_idx` (`user_id`),
  CONSTRAINT `fk_event_attendees_events1` FOREIGN KEY (`event_id`) REFERENCES `aya_events` (`event_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_event_attendees_users1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `event_coordinators`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `event_coordinators` (
  `event_coordinator_id` int(20) NOT NULL AUTO_INCREMENT,
  `event_id` int(20) NOT NULL,
  `event_attendee_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`event_coordinator_id`),
  KEY `fk_event_coordinators_events1_idx` (`event_id`),
  KEY `fk_event_coordinators_event_attendees1_idx` (`event_attendee_id`),
  CONSTRAINT `fk_event_coordinators_event_attendees1` FOREIGN KEY (`event_attendee_id`) REFERENCES `event_attendees` (`event_attendee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_event_coordinators_events1` FOREIGN KEY (`event_id`) REFERENCES `aya_events` (`event_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `event_images`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `event_images` (
  `event_image_id` int(20) NOT NULL AUTO_INCREMENT,
  `event_id` int(20) NOT NULL,
  `image_title` varchar(150) DEFAULT NULL,
  `image_link` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`event_image_id`),
  KEY `fk_event_images_events1_idx` (`event_id`),
  KEY `fk_event_images_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_event_images_events1` FOREIGN KEY (`event_id`) REFERENCES `aya_events` (`event_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_event_images_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `event_itineraries`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `event_itineraries` (
  `event_itinerary_id` int(20) NOT NULL AUTO_INCREMENT,
  `event_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `start_time` datetime(6) DEFAULT NULL,
  `end_time` datetime(6) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `has_entry_fee` tinyint(1) DEFAULT NULL,
  `entry_fee` double(15,2) DEFAULT NULL,
  `has_image` tinyint(1) DEFAULT NULL,
  `image_link` varchar(500) DEFAULT NULL,
  `five_minute_notification_sent` tinyint(1) DEFAULT NULL,
  `notification_sent` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`event_itinerary_id`),
  KEY `fk_event_itineraries_events1_idx` (`event_id`),
  KEY `fk_event_itineraries_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_event_itineraries_events1` FOREIGN KEY (`event_id`) REFERENCES `aya_events` (`event_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_event_itineraries_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `event_prime_attendees`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `event_prime_attendees` (
  `event_prime_attendee_id` int(20) NOT NULL AUTO_INCREMENT,
  `event_id` int(20) NOT NULL,
  `event_attendee_id` int(20) NOT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`event_prime_attendee_id`),
  KEY `fk_event_prime_attendees_event_attendees1_idx` (`event_attendee_id`),
  KEY `fk_event_prime_attendees_prime_users1_idx` (`user_prime_id`),
  KEY `fk_event_prime_attendees_aya_events1_idx` (`event_id`),
  CONSTRAINT `fk_event_prime_attendees_aya_events1` FOREIGN KEY (`event_id`) REFERENCES `aya_events` (`event_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_event_prime_attendees_event_attendees1` FOREIGN KEY (`event_attendee_id`) REFERENCES `event_attendees` (`event_attendee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_event_prime_attendees_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `ex_student_application`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `ex_student_application` (
  `ex_student_application_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `user_id` int(20) NOT NULL,
  `is_approved` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_rejected` tinyint(1) DEFAULT NULL,
  `has_text` tinyint(1) DEFAULT NULL,
  `has_image` tinyint(1) DEFAULT NULL,
  `text` varchar(500) DEFAULT NULL,
  `image_link` varchar(500) DEFAULT NULL,
  `reason_rejected` varchar(150) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`ex_student_application_id`),
  KEY `fk_ex_student_pending_prime_schools1_idx` (`school_id`),
  KEY `fk_ex_student_application_users1_idx` (`user_id`),
  CONSTRAINT `fk_ex_student_application_users1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_ex_student_pending_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `ex_student_application_approved`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `ex_student_application_approved` (
  `ex_student_application_approved_id` int(20) NOT NULL AUTO_INCREMENT,
  `ex_student_application_id` int(20) NOT NULL,
  `ex_student_id` int(20) NOT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`ex_student_application_approved_id`),
  KEY `fk_ex_student_application_approved_ex_student_application1_idx` (`ex_student_application_id`),
  KEY `fk_ex_student_application_approved_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_ex_student_application_approved_prime_ex_students1_idx` (`ex_student_id`),
  CONSTRAINT `fk_ex_student_application_approved_ex_student_application1` FOREIGN KEY (`ex_student_application_id`) REFERENCES `ex_student_application` (`ex_student_application_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_ex_student_application_approved_prime_ex_students1` FOREIGN KEY (`ex_student_id`) REFERENCES `prime_ex_students` (`ex_student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_ex_student_application_approved_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `ex_student_class`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `ex_student_class` (
  `ex_student_class_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `class_name` varchar(150) DEFAULT NULL,
  `class_has_image` tinyint(1) DEFAULT NULL,
  `class_image_link` varchar(500) DEFAULT NULL,
  `class_abb` varchar(3) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `has_ex_student_class_chat_room` tinyint(1) DEFAULT NULL,
  `ex_student_class_chat_room` varchar(500) DEFAULT NULL,
  `first_message_ex_student_chat_firebase_id` varchar(500) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`ex_student_class_id`),
  KEY `fk_ex_student_class_prime_schools1_idx` (`school_id`),
  KEY `fk_ex_student_class_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_ex_student_class_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_ex_student_class_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `ex_student_division`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `ex_student_division` (
  `ex_student_division_id` int(20) NOT NULL AUTO_INCREMENT,
  `ex_student_class_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `division_name` varchar(150) DEFAULT NULL,
  `division_has_image` tinyint(1) DEFAULT NULL,
  `division_image_link` varchar(500) DEFAULT NULL,
  `division_abb` varchar(3) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `has_ex_student_division_chat_room` tinyint(1) DEFAULT NULL,
  `ex_student_division_chat_room` varchar(500) DEFAULT NULL,
  `first_message_ex_student_chat_firebase_id` varchar(500) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`ex_student_division_id`),
  KEY `fk_ex_student_division_ex_student_class1_idx` (`ex_student_class_id`),
  KEY `fk_ex_student_division_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_ex_student_division_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_ex_student_division_ex_student_class1` FOREIGN KEY (`ex_student_class_id`) REFERENCES `ex_student_class` (`ex_student_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_ex_student_division_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_ex_student_division_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `exam`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `exam` (
  `exam_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `teacher_id` int(20) NOT NULL,
  `exam_type` varchar(45) DEFAULT NULL COMMENT 'school or teacher',
  `max_score` int(2) NOT NULL,
  `passing_score` int(2) NOT NULL,
  `exam_start_time` datetime(6) DEFAULT NULL,
  `exam_end_time` datetime(6) DEFAULT NULL,
  `days_left` int(2) DEFAULT NULL,
  `exam_conducted` tinyint(1) DEFAULT '0',
  `question_paper_link` varchar(500) DEFAULT NULL,
  `solution_paper_link` varchar(500) DEFAULT NULL,
  `is_exam_main` tinyint(1) DEFAULT NULL,
  `exam_results_uploaded` tinyint(1) DEFAULT NULL,
  `exam_has_image` tinyint(1) DEFAULT NULL,
  `exam_image_link` varchar(500) DEFAULT NULL,
  `exam_abb` varchar(45) DEFAULT NULL,
  `title` varchar(150) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `notification_sent` tinyint(1) DEFAULT NULL,
  `one_day_notification_sent` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`exam_id`),
  KEY `fk_exam_subjects1_idx` (`subject_id`),
  KEY `fk_exam_school_div1_idx` (`school_div_id`),
  KEY `fk_exam_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_exam_prime_schools1_idx` (`school_id`),
  KEY `fk_exam_prime_teachers1_idx` (`teacher_id`),
  CONSTRAINT `fk_exam_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_prime_teachers1` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `exam_coach_notification`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `exam_coach_notification` (
  `exam_coach_notification_id` int(20) NOT NULL AUTO_INCREMENT,
  `exam_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `notification_days_left` int(2) DEFAULT NULL,
  `notification_title` varchar(255) DEFAULT NULL,
  `notification_time` datetime(6) DEFAULT NULL,
  `notification_sent` tinyint(1) DEFAULT NULL,
  `notification_exceptional` varchar(500) DEFAULT NULL,
  `notification_high` varchar(500) DEFAULT NULL,
  `notification_above_average` varchar(500) DEFAULT NULL,
  `notification_average` varchar(500) DEFAULT NULL,
  `notification_below_average` varchar(500) DEFAULT NULL,
  `notification_low` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`exam_coach_notification_id`),
  KEY `fk_exam_coach_notification_exam1_idx` (`exam_id`),
  KEY `fk_exam_coach_notification_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_exam_coach_notification_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_exam_coach_notification_exam1` FOREIGN KEY (`exam_id`) REFERENCES `exam` (`exam_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_coach_notification_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_coach_notification_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `exam_main`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `exam_main` (
  `exam_main_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_div_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `max_score` int(2) NOT NULL,
  `passing_score` int(2) NOT NULL,
  `title` varchar(255) NOT NULL,
  `description` varchar(500) NOT NULL,
  `conducted` tinyint(1) DEFAULT '0',
  `exam_start_date` datetime(6) DEFAULT NULL,
  `exam_end_date` datetime(6) DEFAULT NULL,
  `exam_main_abb` varchar(45) DEFAULT NULL,
  `exam_main_has_image` tinyint(1) DEFAULT NULL,
  `exam_main_image_link` varchar(500) DEFAULT NULL,
  `notification_sent` tinyint(1) DEFAULT NULL,
  `one_day_notification_sent` tinyint(1) DEFAULT NULL,
  `one_week_notification_sent` tinyint(1) DEFAULT NULL,
  `exam_results_uploaded` tinyint(1) DEFAULT NULL,
  `is_public` tinyint(1) DEFAULT NULL COMMENT 'For prime schools .. get guest results from here',
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`exam_main_id`),
  KEY `fk_exam_main_school_div1_idx` (`school_div_id`),
  KEY `fk_exam_main_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_exam_main_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_exam_main_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_main_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_main_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `exam_main_exam`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `exam_main_exam` (
  `exam_main_exam_id` int(20) NOT NULL AUTO_INCREMENT,
  `exam_main_id` int(20) NOT NULL,
  `exam_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  PRIMARY KEY (`exam_main_exam_id`),
  KEY `fk_exam_main_exam_exam_main1_idx` (`exam_main_id`),
  KEY `fk_exam_main_exam_exam1_idx` (`exam_id`),
  CONSTRAINT `fk_exam_main_exam_exam1` FOREIGN KEY (`exam_id`) REFERENCES `exam` (`exam_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_main_exam_exam_main1` FOREIGN KEY (`exam_main_id`) REFERENCES `exam_main` (`exam_main_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `exam_main_results`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `exam_main_results` (
  `exam_main_result_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `class_teacher_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `rank` int(2) DEFAULT NULL,
  `overall` double DEFAULT NULL,
  `exam_main_id` int(20) NOT NULL,
  `teachers_comment_description` text,
  `teachers_comment_title` varchar(255) DEFAULT NULL,
  `teacher_has_commented` tinyint(1) DEFAULT NULL,
  `notification_sent` tinyint(1) DEFAULT NULL,
  `results_uploaded` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`exam_main_result_id`),
  KEY `fk_paper_results__prime_students1_idx` (`student_id`),
  KEY `fk_paper_results__copy1_exams1_idx` (`exam_main_id`),
  KEY `fk_exam_results_overall_class_teacher1_idx` (`class_teacher_id`),
  KEY `fk_exam_main_results_prime_schools1_idx` (`school_id`),
  KEY `fk_exam_main_results_school_div1_idx` (`school_div_id`),
  KEY `fk_exam_main_results_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_exam_main_results__class_teacher1` FOREIGN KEY (`class_teacher_id`) REFERENCES `class_teacher` (`class_teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_main_results__exam_main` FOREIGN KEY (`exam_main_id`) REFERENCES `exam_main` (`exam_main_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_main_results__prime_students10` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_main_results_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_main_results_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_main_results_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `exam_practice`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `exam_practice` (
  `exam_practice_id` int(20) NOT NULL AUTO_INCREMENT,
  `course_year_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `all_chapters` tinyint(1) DEFAULT NULL,
  `chapters_added` tinyint(1) DEFAULT NULL,
  `start_time` datetime(6) DEFAULT NULL,
  `end_time` datetime(6) DEFAULT NULL,
  `is_live` tinyint(1) DEFAULT NULL COMMENT 'current time is between start and end time',
  `is_expired` tinyint(1) DEFAULT NULL COMMENT 'exam is over',
  `max_marks` int(2) DEFAULT NULL,
  `passing_marks` int(2) DEFAULT NULL,
  `question_paper_is_set` tinyint(1) DEFAULT NULL,
  `question_paper_link` varchar(500) DEFAULT NULL,
  `solution_paper_link` varchar(500) DEFAULT NULL,
  `pre_exam_notification_sent` tinyint(1) DEFAULT NULL,
  `one_day_exam_notification_sent` tinyint(1) DEFAULT NULL,
  `results_upload_completed` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_private` tinyint(1) DEFAULT NULL,
  `highest_marks_scored` int(2) DEFAULT NULL,
  `lowest_marks_scored` int(2) DEFAULT NULL,
  `average_marks_scored` int(2) DEFAULT NULL,
  `created_by_student_id` int(20) NOT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`exam_practice_id`),
  KEY `fk_exam_practice_course_year1_idx` (`course_year_id`),
  KEY `fk_exam_practice_subjects1_idx` (`subject_id`),
  KEY `fk_exam_practice_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_exam_practice_prime_students1_idx` (`created_by_student_id`),
  CONSTRAINT `fk_exam_practice_course_year1` FOREIGN KEY (`course_year_id`) REFERENCES `course_year` (`course_year_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_practice_prime_students1` FOREIGN KEY (`created_by_student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_practice_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_practice_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `exam_practice_chapters`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `exam_practice_chapters` (
  `exam_practice_chapter_id` int(20) NOT NULL AUTO_INCREMENT,
  `exam_practice_id` int(20) NOT NULL,
  `chapter_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`exam_practice_chapter_id`),
  KEY `fk_exam_practice_chapters_exam_practice1_idx` (`exam_practice_id`),
  KEY `fk_exam_practice_chapters_chapters1_idx` (`chapter_id`),
  CONSTRAINT `fk_exam_practice_chapters_chapters1` FOREIGN KEY (`chapter_id`) REFERENCES `chapters` (`chapter_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_practice_chapters_exam_practice1` FOREIGN KEY (`exam_practice_id`) REFERENCES `exam_practice` (`exam_practice_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `exam_practice_results`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `exam_practice_results` (
  `exam_practice_result_id` int(20) NOT NULL AUTO_INCREMENT,
  `student_id` int(20) NOT NULL,
  `exam_practice_id` int(20) NOT NULL,
  `aayaa_teacher_main_id` int(20) NOT NULL,
  `rank` int(2) DEFAULT NULL,
  `marks_scored` int(2) DEFAULT NULL,
  `result_uploaded` tinyint(1) DEFAULT NULL,
  `teacher_has_commented` tinyint(1) DEFAULT NULL,
  `teacher_comment_title` varchar(150) DEFAULT NULL,
  `teacher_comment_description` varchar(500) DEFAULT NULL,
  `student_answer_uploaded` tinyint(1) DEFAULT NULL,
  `notification_sent` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`exam_practice_result_id`),
  KEY `fk_exam_practice_results_prime_students1_idx` (`student_id`),
  KEY `fk_exam_practice_results_exam_practice1_idx` (`exam_practice_id`),
  KEY `fk_exam_practice_results_prime_main1_idx` (`aayaa_teacher_main_id`),
  CONSTRAINT `fk_exam_practice_results_exam_practice1` FOREIGN KEY (`exam_practice_id`) REFERENCES `exam_practice` (`exam_practice_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_practice_results_prime_main1` FOREIGN KEY (`aayaa_teacher_main_id`) REFERENCES `prime_main` (`main_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_practice_results_prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `exam_practice_student_submission_images`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `exam_practice_student_submission_images` (
  `exam_practice_student_submission_image_id` int(20) NOT NULL AUTO_INCREMENT,
  `exam_practice_result_id` int(20) NOT NULL,
  `student_link` varchar(500) DEFAULT NULL,
  `teacher_link` varchar(500) DEFAULT NULL,
  `marks` int(2) DEFAULT NULL,
  `marks_set` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`exam_practice_student_submission_image_id`),
  KEY `fk_exam_practice_student_submission_images_exam_practice_re_idx` (`exam_practice_result_id`),
  CONSTRAINT `fk_exam_practice_student_submission_images_exam_practice_resu1` FOREIGN KEY (`exam_practice_result_id`) REFERENCES `exam_practice_results` (`exam_practice_result_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `exam_results`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `exam_results` (
  `exam_result_id` int(20) NOT NULL AUTO_INCREMENT,
  `exam_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `teacher_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `rank` int(2) DEFAULT NULL,
  `obtained_score` int(2) DEFAULT NULL,
  `teacher_comment_title` varchar(150) DEFAULT NULL,
  `teacher_comment` varchar(500) DEFAULT NULL,
  `student_paper_link_attached` tinyint(1) DEFAULT NULL,
  `student_paper_link` varchar(500) DEFAULT NULL,
  `teacher_comment_created_date` datetime(6) DEFAULT NULL,
  `teacher_comment_modified_date` datetime(6) DEFAULT NULL,
  `teacher_has_commented` tinyint(1) DEFAULT NULL,
  `notification_sent` tinyint(1) DEFAULT NULL,
  `result_uploaded` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`exam_result_id`),
  KEY `fk_paper_results__prime_teachers1_idx` (`teacher_id`),
  KEY `fk_paper_results__prime_students1_idx` (`student_id`),
  KEY `fk_exam_results_exam1_idx` (`exam_id`),
  KEY `fk_exam_results_prime_schools1_idx` (`school_id`),
  KEY `fk_exam_results_subjects1_idx` (`subject_id`),
  KEY `fk_exam_results_school_div1_idx` (`school_div_id`),
  KEY `fk_exam_results_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_exam_results__prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_results__prime_teachers1` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_results_exam1` FOREIGN KEY (`exam_id`) REFERENCES `exam` (`exam_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_results_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_results_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_results_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_exam_results_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `fee_class`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `fee_class` (
  `fee_class_id` int(20) NOT NULL AUTO_INCREMENT,
  `fee_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  PRIMARY KEY (`fee_class_id`),
  KEY `fk_fee_class_fees1_idx` (`fee_id`),
  KEY `fk_fee_class_school_class1_idx` (`school_class_id`),
  CONSTRAINT `fk_fee_class_fees1` FOREIGN KEY (`fee_id`) REFERENCES `fees` (`fee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_fee_class_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `fee_division`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `fee_division` (
  `fee_division_id` int(20) NOT NULL AUTO_INCREMENT,
  `fee_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  PRIMARY KEY (`fee_division_id`),
  KEY `fk_fee_division_fees1_idx` (`fee_id`),
  KEY `fk_fee_division_school_div1_idx` (`school_div_id`),
  CONSTRAINT `fk_fee_division_fees1` FOREIGN KEY (`fee_id`) REFERENCES `fees` (`fee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_fee_division_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `fee_plan_fee`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `fee_plan_fee` (
  `fee_plan_fee_id` int(20) NOT NULL AUTO_INCREMENT,
  `prime_school_fee_plan_student_id` int(20) NOT NULL,
  `fee_id` int(20) NOT NULL,
  PRIMARY KEY (`fee_plan_fee_id`),
  KEY `fk_fee_plan_fee_fees1_idx` (`fee_id`),
  KEY `fk_fee_plan_fee_prime_school_fee_plan_students1_idx` (`prime_school_fee_plan_student_id`),
  CONSTRAINT `fk_fee_plan_fee_fees1` FOREIGN KEY (`fee_id`) REFERENCES `fees` (`fee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_fee_plan_fee_prime_school_fee_plan_students1` FOREIGN KEY (`prime_school_fee_plan_student_id`) REFERENCES `prime_school_fee_plan_students` (`prime_school_fee_plan_student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `fee_school`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `fee_school` (
  `fee_school_id` int(20) NOT NULL AUTO_INCREMENT,
  `fee_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  PRIMARY KEY (`fee_school_id`),
  KEY `fk_fee_school_fees1_idx` (`fee_id`),
  KEY `fk_fee_school_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_fee_school_fees1` FOREIGN KEY (`fee_id`) REFERENCES `fees` (`fee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_fee_school_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `fee_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `fee_students` (
  `fee_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `fee_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `collected_method` varchar(45) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_paid` tinyint(1) DEFAULT NULL,
  `amount_paid` double(15,2) DEFAULT '0.00',
  `late_fee_applied` tinyint(1) DEFAULT NULL,
  `collected_method_details` varchar(500) DEFAULT NULL,
  `collected_by_user_account_id` int(20) DEFAULT NULL,
  `collected_by_user_account_type` varchar(45) DEFAULT NULL,
  `collected_by_user_prime_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_paid` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`fee_student_id`),
  KEY `fk_fee_students_fees1_idx` (`fee_id`),
  KEY `fk_fee_students_prime_users1_idx` (`collected_by_user_prime_id`),
  KEY `fk_fee_students_prime_students1_idx` (`student_id`),
  KEY `fk_fee_students_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_fee_students_fees1` FOREIGN KEY (`fee_id`) REFERENCES `fees` (`fee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_fee_students_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_fee_students_prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_fee_students_prime_users1` FOREIGN KEY (`collected_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `feedback`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `feedback` (
  `feedback_id` int(20) NOT NULL AUTO_INCREMENT,
  `attendance_period_id` int(20) NOT NULL,
  `teacher_id` int(20) NOT NULL,
  `session_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `is_live` tinyint(1) DEFAULT NULL COMMENT 'set this to 1 after lecture is over',
  `next_session_id` int(20) DEFAULT NULL,
  `start_date` datetime(6) DEFAULT NULL COMMENT 'same as timetable or session end time',
  `expiry_date` datetime(6) DEFAULT NULL,
  `expiry_warning_sent` tinyint(1) DEFAULT NULL,
  `is_expired` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `feedback_date` date DEFAULT NULL COMMENT 'same as session date or timetable date',
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`feedback_id`),
  KEY `feedback_session` (`session_id`),
  KEY `fk_feedback_school_class1_idx` (`school_class_id`),
  KEY `fk_feedback_school_div1_idx` (`school_div_id`),
  KEY `fk_feedback_subjects1_idx` (`subject_id`),
  KEY `fk_feedback_prime_teachers1_idx` (`teacher_id`),
  KEY `fk_feedback_prime_schools1_idx` (`school_id`),
  KEY `fk_feedback_attendance_period1_idx` (`attendance_period_id`),
  CONSTRAINT `feedback_session` FOREIGN KEY (`session_id`) REFERENCES `session` (`session_id`),
  CONSTRAINT `fk_feedback_attendance_period1` FOREIGN KEY (`attendance_period_id`) REFERENCES `attendance_period` (`attendance_period_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_prime_teachers1` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `feedback_abuse`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `feedback_abuse` (
  `feedback_abuse_id` int(20) NOT NULL AUTO_INCREMENT,
  `student_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `no_counter` int(2) DEFAULT NULL COMMENT 'Reset to 0 if Yes is encountered.. Count till 5 then sent notification and reset to 0',
  `notification_sent` tinyint(1) DEFAULT NULL,
  PRIMARY KEY (`feedback_abuse_id`),
  KEY `fk_feedback_abuse_prime_schools1_idx` (`school_id`),
  KEY `fk_feedback_abuse_subjects1_idx` (`subject_id`),
  KEY `fk_feedback_abuse_prime_students1_idx` (`student_id`),
  CONSTRAINT `fk_feedback_abuse_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_abuse_prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_abuse_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `feedback_chat_messages`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `feedback_chat_messages` (
  `session_chat_message_id` int(20) NOT NULL AUTO_INCREMENT,
  `feedback_chat_user_id` int(20) NOT NULL,
  `firebase_message_id` varchar(250) DEFAULT NULL,
  `message` text,
  `message_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`session_chat_message_id`),
  KEY `fk_session_chat_messages_copy1_feedback_chat_users1_idx` (`feedback_chat_user_id`),
  CONSTRAINT `fk_session_chat_messages_copy1_feedback_chat_users1` FOREIGN KEY (`feedback_chat_user_id`) REFERENCES `feedback_chat_users` (`feedback_chat_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `feedback_chat_users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `feedback_chat_users` (
  `feedback_chat_user_id` int(20) NOT NULL AUTO_INCREMENT,
  `feedback_doubt_chat_id` int(20) NOT NULL,
  `mute_by_user` tinyint(1) DEFAULT '0',
  `is_creator` tinyint(1) DEFAULT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_sub_account_type` varchar(45) DEFAULT NULL,
  `message_read_count` int(20) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`feedback_chat_user_id`),
  KEY `fk_feedback_chat_users_feedback_doubt_chat1_idx` (`feedback_doubt_chat_id`),
  KEY `fk_feedback_chat_users_prime_users2_idx` (`user_prime_id`),
  CONSTRAINT `fk_feedback_chat_users_feedback_doubt_chat1` FOREIGN KEY (`feedback_doubt_chat_id`) REFERENCES `feedback_doubt_chat` (`feedback_doubt_chat_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_chat_users_prime_users2` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `feedback_doubt_chat`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `feedback_doubt_chat` (
  `feedback_doubt_chat_id` int(20) NOT NULL AUTO_INCREMENT,
  `feedback_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `feedback_student_list_id` int(20) NOT NULL,
  `teacher_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `room` varchar(255) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` text,
  `last_message` text,
  `total_message_count` int(10) DEFAULT NULL,
  `is_closed` tinyint(1) DEFAULT '0',
  `created_by_feedback_chat_user_id` int(20) DEFAULT NULL,
  `closed_by_feedback_chat_user_id` int(20) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`feedback_doubt_chat_id`),
  KEY `fk_feedback_doubt_chat_feedback1_idx` (`feedback_id`),
  KEY `fk_feedback_doubt_chat_feedback_chat_users1_idx` (`created_by_feedback_chat_user_id`),
  KEY `fk_feedback_doubt_chat_feedback_chat_users2_idx` (`closed_by_feedback_chat_user_id`),
  KEY `fk_feedback_doubt_chat_school_class1_idx` (`school_class_id`),
  KEY `fk_feedback_doubt_chat_school_div1_idx` (`school_div_id`),
  KEY `fk_feedback_doubt_chat_prime_schools1_idx` (`school_id`),
  KEY `fk_feedback_doubt_chat_prime_teachers1_idx` (`teacher_id`),
  KEY `fk_feedback_doubt_chat_subjects1_idx` (`subject_id`),
  KEY `fk_feedback_doubt_chat_feedback_student_list1_idx` (`feedback_student_list_id`),
  CONSTRAINT `fk_feedback_doubt_chat_feedback1` FOREIGN KEY (`feedback_id`) REFERENCES `feedback` (`feedback_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_doubt_chat_feedback_chat_users1` FOREIGN KEY (`created_by_feedback_chat_user_id`) REFERENCES `feedback_chat_users` (`feedback_chat_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_doubt_chat_feedback_chat_users2` FOREIGN KEY (`closed_by_feedback_chat_user_id`) REFERENCES `feedback_chat_users` (`feedback_chat_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_doubt_chat_feedback_student_list1` FOREIGN KEY (`feedback_student_list_id`) REFERENCES `feedback_student_list` (`feedback_student_list_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_doubt_chat_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_doubt_chat_prime_teachers1` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_doubt_chat_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_doubt_chat_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_doubt_chat_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `feedback_evaluated`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `feedback_evaluated` (
  `feedback_evaluated_id` int(20) NOT NULL AUTO_INCREMENT COMMENT 'update after every feedback is closed',
  `school_class_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `teacher_id` int(20) NOT NULL,
  `evaluation` int(2) DEFAULT NULL COMMENT 'percentage out of 100',
  PRIMARY KEY (`feedback_evaluated_id`),
  KEY `fk_feedback_evaluated_school_class1_idx` (`school_class_id`),
  KEY `fk_feedback_evaluated_school_div1_idx` (`school_div_id`),
  KEY `fk_feedback_evaluated_subjects1_idx` (`subject_id`),
  KEY `fk_feedback_evaluated_prime_teachers1_idx` (`teacher_id`),
  KEY `fk_feedback_evaluated_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_feedback_evaluated_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_evaluated_prime_teachers1` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_evaluated_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_evaluated_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_evaluated_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `feedback_polls`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `feedback_polls` (
  `feedback_poll_id` int(20) NOT NULL AUTO_INCREMENT,
  `feedback_student_list_id` int(20) NOT NULL,
  `feedback_id` int(20) NOT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` varchar(45) DEFAULT NULL,
  `user_sub_account_type` varchar(255) DEFAULT NULL,
  `vote` int(2) DEFAULT NULL,
  PRIMARY KEY (`feedback_poll_id`),
  KEY `feedback_polls_feedback` (`feedback_id`),
  KEY `feedback_polls_prime_users` (`user_prime_id`),
  KEY `fk_feedback_polls_feedback_student_list1_idx` (`feedback_student_list_id`),
  CONSTRAINT `feedback_polls_feedback` FOREIGN KEY (`feedback_id`) REFERENCES `feedback` (`feedback_id`),
  CONSTRAINT `feedback_polls_prime_users` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`),
  CONSTRAINT `fk_feedback_polls_feedback_student_list1` FOREIGN KEY (`feedback_student_list_id`) REFERENCES `feedback_student_list` (`feedback_student_list_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `feedback_results`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `feedback_results` (
  `feedback_result_id` int(20) NOT NULL AUTO_INCREMENT,
  `feedback_id` int(20) NOT NULL,
  `max_valid_votes` int(1) NOT NULL COMMENT 'number of students present',
  `valid_yes` int(1) NOT NULL COMMENT 'yes from array check - ( update this when feedback expires )',
  `valid_no` int(1) NOT NULL COMMENT 'no from array check - ( update this when feedback expires )',
  `total_votes` int(1) NOT NULL,
  `total_yes` int(1) NOT NULL COMMENT 'use this feedback value when feedback is not expired',
  `total_no` int(1) NOT NULL COMMENT 'use this feedback value when feedback is not expired',
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`feedback_result_id`),
  KEY `feedback_results_feedback` (`feedback_id`),
  CONSTRAINT `feedback_results_feedback` FOREIGN KEY (`feedback_id`) REFERENCES `feedback` (`feedback_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `feedback_student_list`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `feedback_student_list` (
  `feedback_student_list_id` int(20) NOT NULL AUTO_INCREMENT COMMENT 'Auto created for students who were present',
  `attendance_period_student_list_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `feedback_id` int(20) NOT NULL,
  `teacher_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `five_minute_expiry_warning_sent` tinyint(1) DEFAULT NULL COMMENT 'Sent to guardian accounts too. Send only if votechar is a or aa or aaa or aaaa or aaaaa',
  `vote_charac` varchar(10) DEFAULT NULL COMMENT 'keep updating characters eg a , ac , abba etc',
  `is_deleted` tinyint(1) DEFAULT NULL,
  PRIMARY KEY (`feedback_student_list_id`),
  KEY `fk_feedback_student_list_prime_students1_idx` (`student_id`),
  KEY `fk_feedback_student_list_feedback1_idx` (`feedback_id`),
  KEY `fk_feedback_student_list_school_class1_idx` (`school_class_id`),
  KEY `fk_feedback_student_list_school_div1_idx` (`school_div_id`),
  KEY `fk_feedback_student_list_subjects1_idx` (`subject_id`),
  KEY `fk_feedback_student_list_prime_teachers1_idx` (`teacher_id`),
  KEY `fk_feedback_student_list_attendance_period_student_list1_idx` (`attendance_period_student_list_id`),
  CONSTRAINT `fk_feedback_student_list_attendance_period_student_list1` FOREIGN KEY (`attendance_period_student_list_id`) REFERENCES `attendance_period_student_list` (`attendance_period_student_list_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_student_list_feedback1` FOREIGN KEY (`feedback_id`) REFERENCES `feedback` (`feedback_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_student_list_prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_student_list_prime_teachers1` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_student_list_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_student_list_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_student_list_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `fees`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `fees` (
  `fee_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `fee_type` varchar(45) DEFAULT NULL COMMENT '1 - prime school fee plan \n2 - school (for all students)\n3 - class (for all class students)\n4 - division (for all division students)',
  `title` varchar(150) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `has_late_fee` tinyint(2) DEFAULT NULL,
  `late_fee` double(15,2) DEFAULT NULL,
  `total_pre_tax` double(15,2) DEFAULT NULL,
  `tax_rate` double DEFAULT NULL,
  `tax_title` varchar(150) DEFAULT NULL,
  `tax_amount` double(15,2) DEFAULT NULL,
  `total_post_tax` double(15,2) DEFAULT NULL,
  `is_live` tinyint(1) DEFAULT NULL,
  `is_over_due` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_closed` tinyint(1) DEFAULT NULL,
  `is_compulsory` tinyint(1) DEFAULT NULL,
  `date_expiry` datetime(6) DEFAULT NULL,
  `date_live` datetime(6) DEFAULT NULL,
  `one_day_notification_sent` tinyint(1) DEFAULT NULL,
  `one_hour_notification_sent` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`fee_id`),
  KEY `fk_fees_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_fees_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_fees_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_fees_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `fixed_chat_class`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `fixed_chat_class` (
  `fixed_chat_class_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_class_id` int(20) NOT NULL,
  `chat_id` int(20) NOT NULL,
  PRIMARY KEY (`fixed_chat_class_id`),
  KEY `fk_fixed_chat_class_school_class1_idx` (`school_class_id`),
  KEY `fk_fixed_chat_class_chat1_idx` (`chat_id`),
  CONSTRAINT `fk_fixed_chat_class_chat1` FOREIGN KEY (`chat_id`) REFERENCES `chat` (`chat_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_fixed_chat_class_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `fixed_chat_division`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `fixed_chat_division` (
  `fixed_chat_division_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_div_id` int(20) NOT NULL,
  `chat_id` int(20) NOT NULL,
  PRIMARY KEY (`fixed_chat_division_id`),
  KEY `fk_fixed_chat_division_school_div1_idx` (`school_div_id`),
  KEY `fk_fixed_chat_division_chat1_idx` (`chat_id`),
  CONSTRAINT `fk_fixed_chat_division_chat1` FOREIGN KEY (`chat_id`) REFERENCES `chat` (`chat_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_fixed_chat_division_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `fixed_chat_ex_student_class`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `fixed_chat_ex_student_class` (
  `fixed_chat_ex_student_class_id` int(20) NOT NULL AUTO_INCREMENT,
  `ex_student_class_id` int(20) NOT NULL,
  `chat_id` int(20) NOT NULL,
  PRIMARY KEY (`fixed_chat_ex_student_class_id`),
  KEY `fk_fixed_chat_ex_student_class_ex_student_class1_idx` (`ex_student_class_id`),
  KEY `fk_fixed_chat_ex_student_class_chat1_idx` (`chat_id`),
  CONSTRAINT `fk_fixed_chat_ex_student_class_chat1` FOREIGN KEY (`chat_id`) REFERENCES `chat` (`chat_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_fixed_chat_ex_student_class_ex_student_class1` FOREIGN KEY (`ex_student_class_id`) REFERENCES `ex_student_class` (`ex_student_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `fixed_chat_ex_student_division`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `fixed_chat_ex_student_division` (
  `fixed_chat_ex_student_division_id` int(20) NOT NULL AUTO_INCREMENT,
  `ex_student_division_id` int(20) NOT NULL,
  `chat_id` int(20) NOT NULL,
  PRIMARY KEY (`fixed_chat_ex_student_division_id`),
  KEY `fk_fixed_chat_ex_student_division_ex_student_division1_idx` (`ex_student_division_id`),
  KEY `fk_fixed_chat_ex_student_division_chat1_idx` (`chat_id`),
  CONSTRAINT `fk_fixed_chat_ex_student_division_chat1` FOREIGN KEY (`chat_id`) REFERENCES `chat` (`chat_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_fixed_chat_ex_student_division_ex_student_division1` FOREIGN KEY (`ex_student_division_id`) REFERENCES `ex_student_division` (`ex_student_division_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `fixed_chat_school`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `fixed_chat_school` (
  `fixed_chat_school_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `chat_id` int(20) NOT NULL,
  PRIMARY KEY (`fixed_chat_school_id`),
  KEY `fk_fixed_chat_school_prime_schools1_idx` (`school_id`),
  KEY `fk_fixed_chat_school_chat1_idx` (`chat_id`),
  CONSTRAINT `fk_fixed_chat_school_chat1` FOREIGN KEY (`chat_id`) REFERENCES `chat` (`chat_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_fixed_chat_school_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `gif_categories`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `gif_categories` (
  `gif_category_id` int(20) NOT NULL AUTO_INCREMENT,
  `gif_category_title` varchar(145) DEFAULT NULL,
  `gif_category_icon_link` varchar(500) DEFAULT NULL,
  `used_count` int(20) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`gif_category_id`),
  KEY `fk_gif_categories_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_gif_categories_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `gifs`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `gifs` (
  `gif_id` int(20) NOT NULL AUTO_INCREMENT,
  `gif_category_id` int(20) NOT NULL,
  `gif_title` varchar(145) DEFAULT NULL,
  `gif_link` varchar(500) DEFAULT NULL,
  `used_count` int(20) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`gif_id`),
  KEY `fk_gifs_gif_categories1_idx` (`gif_category_id`),
  KEY `fk_gifs_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_gifs_gif_categories1` FOREIGN KEY (`gif_category_id`) REFERENCES `gif_categories` (`gif_category_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_gifs_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_alumni`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_alumni` (
  `guest_alumni_id` int(20) NOT NULL AUTO_INCREMENT,
  `guest_school_id` int(20) NOT NULL,
  `name` varchar(150) DEFAULT NULL,
  `occupation` varchar(255) DEFAULT NULL,
  `batch` year(4) DEFAULT NULL,
  `image` varchar(500) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `priority` int(2) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_active_ex_student` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`guest_alumni_id`),
  KEY `fk_guest_alumni_guest_schools1_idx` (`guest_school_id`),
  KEY `fk_guest_alumni_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_guest_alumni_guest_schools1` FOREIGN KEY (`guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_alumni_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_alumni_ex_student`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_alumni_ex_student` (
  `guest_alumni_ex_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `guest_alumni_id` int(20) NOT NULL,
  `ex_student_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`guest_alumni_ex_student_id`),
  KEY `fk_guest_alumni_ex_student_guest_alumni1_idx` (`guest_alumni_id`),
  KEY `fk_guest_alumni_ex_student_prime_ex_students1_idx` (`ex_student_id`),
  CONSTRAINT `fk_guest_alumni_ex_student_guest_alumni1` FOREIGN KEY (`guest_alumni_id`) REFERENCES `guest_alumni` (`guest_alumni_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_alumni_ex_student_prime_ex_students1` FOREIGN KEY (`ex_student_id`) REFERENCES `prime_ex_students` (`ex_student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_contacts`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_contacts` (
  `guest_contact_id` int(20) NOT NULL AUTO_INCREMENT,
  `guest_school_id` int(20) NOT NULL,
  `type` varchar(45) DEFAULT NULL,
  `name` varchar(150) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`guest_contact_id`),
  KEY `fk_guest_contacts_guest_schools1_idx` (`guest_school_id`),
  KEY `fk_guest_contacts_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_guest_contacts_guest_schools1` FOREIGN KEY (`guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_contacts_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_founders`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_founders` (
  `guest_founder_id` int(20) NOT NULL AUTO_INCREMENT,
  `guest_school_id` int(20) NOT NULL,
  `name` varchar(150) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `founder_message` varchar(500) DEFAULT NULL,
  `image` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`guest_founder_id`),
  KEY `fk_guest_founders_guest_schools1_idx` (`guest_school_id`),
  KEY `fk_guest_founders_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_guest_founders_guest_schools1` FOREIGN KEY (`guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_founders_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_home`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_home` (
  `guest_home_id` int(20) NOT NULL AUTO_INCREMENT,
  `guest_school_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `image` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`guest_home_id`),
  KEY `fk_guest_home_guest_schools1_idx` (`guest_school_id`),
  KEY `fk_guest_home_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_guest_home_guest_schools1` FOREIGN KEY (`guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_home_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_principals`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_principals` (
  `guest_principal_id` int(20) NOT NULL AUTO_INCREMENT,
  `guest_school_id` int(20) NOT NULL,
  `name` varchar(150) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `principal_message` varchar(500) DEFAULT NULL,
  `image` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`guest_principal_id`),
  KEY `fk_guest_principals_guest_schools1_idx` (`guest_school_id`),
  KEY `fk_guest_principals_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_guest_principals_guest_schools1` FOREIGN KEY (`guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_principals_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_result_overall`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_result_overall` (
  `guest_result_overall_id` int(20) NOT NULL AUTO_INCREMENT,
  `guest_result_id` int(20) NOT NULL,
  `overall_percentage_average` int(2) DEFAULT NULL,
  `overall_percentage_first` int(2) DEFAULT NULL,
  `overall_percentage_second` int(2) DEFAULT NULL,
  `overall_percentage_third` int(2) DEFAULT NULL,
  `student_name_average` varchar(145) DEFAULT NULL,
  `student_name_first` varchar(145) DEFAULT NULL,
  `student_name_second` varchar(145) DEFAULT NULL,
  `student_name_third` varchar(145) DEFAULT NULL,
  PRIMARY KEY (`guest_result_overall_id`),
  KEY `fk_guest_result_overall_guest_results1_idx` (`guest_result_id`),
  CONSTRAINT `fk_guest_result_overall_guest_results1` FOREIGN KEY (`guest_result_id`) REFERENCES `guest_results` (`guest_result_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_results`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_results` (
  `guest_result_id` int(20) NOT NULL AUTO_INCREMENT,
  `guest_school_id` int(20) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `date_conducted` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`guest_result_id`),
  KEY `fk_guest_results_guest_schools1_idx` (`guest_school_id`),
  CONSTRAINT `fk_guest_results_guest_schools1` FOREIGN KEY (`guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_results_average`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_results_average` (
  `guest_results_average_id` int(20) NOT NULL AUTO_INCREMENT COMMENT 'Calculate Overall in php',
  `max_marks` int(2) DEFAULT NULL,
  `obtained_marks` int(2) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `guest_result_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  PRIMARY KEY (`guest_results_average_id`),
  KEY `fk_guest_results_average_guest_results1_idx` (`guest_result_id`),
  KEY `fk_guest_results_average_subjects1_idx` (`subject_id`),
  CONSTRAINT `fk_guest_results_average_guest_results1` FOREIGN KEY (`guest_result_id`) REFERENCES `guest_results` (`guest_result_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_results_average_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_results_first`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_results_first` (
  `guest_results_first_id` int(20) NOT NULL AUTO_INCREMENT COMMENT 'Calculate Overall in php',
  `student_name` varchar(255) DEFAULT NULL,
  `max_marks` int(2) DEFAULT NULL,
  `obtained_marks` int(2) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `guest_result_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  PRIMARY KEY (`guest_results_first_id`),
  KEY `fk_guest_results_first_guest_results1_idx` (`guest_result_id`),
  KEY `fk_guest_results_first_subjects1_idx` (`subject_id`),
  CONSTRAINT `fk_guest_results_first_guest_results1` FOREIGN KEY (`guest_result_id`) REFERENCES `guest_results` (`guest_result_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_results_first_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_results_second`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_results_second` (
  `guest_results_second_id` int(20) NOT NULL AUTO_INCREMENT COMMENT 'Calculate Overall in php',
  `student_name` varchar(255) DEFAULT NULL,
  `max_marks` int(2) DEFAULT NULL,
  `obtained_marks` int(2) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `guest_result_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  PRIMARY KEY (`guest_results_second_id`),
  KEY `fk_guest_results_second_guest_results1_idx` (`guest_result_id`),
  KEY `fk_guest_results_second_subjects1_idx` (`subject_id`),
  CONSTRAINT `fk_guest_results_second_guest_results1` FOREIGN KEY (`guest_result_id`) REFERENCES `guest_results` (`guest_result_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_results_second_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_results_third`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_results_third` (
  `guest_results_third_id` int(20) NOT NULL AUTO_INCREMENT COMMENT 'Calculate Overall in php',
  `student_name` varchar(255) DEFAULT NULL,
  `max_marks` int(2) DEFAULT NULL,
  `obtained_marks` int(2) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `guest_result_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  PRIMARY KEY (`guest_results_third_id`),
  KEY `fk_guest_results_third_guest_results1_idx` (`guest_result_id`),
  KEY `fk_guest_results_third_subjects1_idx` (`subject_id`),
  CONSTRAINT `fk_guest_results_third_guest_results1` FOREIGN KEY (`guest_result_id`) REFERENCES `guest_results` (`guest_result_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_results_third_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_review_user_prime`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_review_user_prime` (
  `guest_review_user_prime_id` int(20) NOT NULL AUTO_INCREMENT,
  `guest_school_id` int(20) NOT NULL,
  `guest_review_id` int(20) NOT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`guest_review_user_prime_id`),
  KEY `fk_guest_review_user_prime_guest_reviews1_idx` (`guest_review_id`),
  KEY `fk_guest_review_user_prime_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_guest_review_user_prime_guest_schools1_idx` (`guest_school_id`),
  CONSTRAINT `fk_guest_review_user_prime_guest_reviews1` FOREIGN KEY (`guest_review_id`) REFERENCES `guest_reviews` (`guest_review_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_review_user_prime_guest_schools1` FOREIGN KEY (`guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_review_user_prime_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_reviews`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_reviews` (
  `guest_review_id` int(20) NOT NULL AUTO_INCREMENT,
  `guest_school_id` int(20) NOT NULL,
  `user_id` int(20) NOT NULL,
  `is_prime` int(20) DEFAULT NULL,
  `title` varchar(150) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `stars` int(2) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`guest_review_id`),
  KEY `fk_guest_reviews_guest_schools1_idx` (`guest_school_id`),
  KEY `fk_guest_reviews_users1_idx` (`user_id`),
  CONSTRAINT `fk_guest_reviews_guest_schools1` FOREIGN KEY (`guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_reviews_users1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_school_gallery`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_school_gallery` (
  `guest_school_image_id` int(20) NOT NULL AUTO_INCREMENT,
  `guest_school_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `image` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`guest_school_image_id`),
  KEY `fk_guest_school_gallery_guest_schools1_idx` (`guest_school_id`),
  KEY `fk_guest_school_gallery_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_guest_school_gallery_guest_schools1` FOREIGN KEY (`guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_school_gallery_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_schools`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_schools` (
  `guest_school_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(150) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `abb` varchar(3) DEFAULT NULL,
  `address` varchar(500) DEFAULT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `website` varchar(255) DEFAULT NULL,
  `lat` double(10,6) DEFAULT NULL,
  `lan` double(10,6) DEFAULT NULL,
  `lat_x1` double(10,6) DEFAULT NULL,
  `lan_x1` double(10,6) DEFAULT NULL,
  `lat_x2` double(10,6) DEFAULT NULL,
  `lan_x2` double(10,6) DEFAULT NULL,
  `lat_x3` double(10,6) DEFAULT NULL,
  `lan_x3` double(10,6) DEFAULT NULL,
  `lat_x4` double(10,6) DEFAULT NULL,
  `lan_x4` double(10,6) DEFAULT NULL,
  `has_image` tinyint(1) DEFAULT NULL,
  `image` varchar(500) DEFAULT NULL,
  `principal` varchar(150) DEFAULT NULL,
  `vice_principal` varchar(150) DEFAULT NULL,
  `is_coaching` tinyint(1) DEFAULT NULL,
  `is_prime` tinyint(1) DEFAULT '0',
  `is_deleted` tinyint(1) DEFAULT '0',
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_user_account_id` int(20) DEFAULT NULL,
  `created_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`guest_school_id`),
  KEY `fk_guest_schools_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_guest_schools_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_staff`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_staff` (
  `guest_staff_id` int(20) NOT NULL AUTO_INCREMENT,
  `guest_school_id` int(20) NOT NULL,
  `name` varchar(150) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `image` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`guest_staff_id`),
  KEY `fk_guest_staff_guest_schools1_idx` (`guest_school_id`),
  KEY `fk_guest_staff_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_guest_staff_guest_schools1` FOREIGN KEY (`guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_staff_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_teacher_reviews`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_teacher_reviews` (
  `guest_teacher_review_id` int(20) NOT NULL AUTO_INCREMENT,
  `vacancy_shortlisted_id` int(20) NOT NULL,
  `guest_teacher_subject_id` int(20) NOT NULL,
  `vacancy_id` int(20) NOT NULL,
  `review` int(2) DEFAULT NULL,
  `subject_id` int(20) NOT NULL,
  `user_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `title` varchar(150) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `is_live` tinyint(1) DEFAULT NULL,
  `teacher_user_id` int(20) NOT NULL,
  `date_live` datetime(6) DEFAULT NULL,
  `review_left` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`guest_teacher_review_id`),
  KEY `fk_guest_teacher_reviews_vacancy_shortlisted1_idx` (`vacancy_shortlisted_id`),
  KEY `fk_guest_teacher_reviews_guest_teacher_subjects1_idx` (`guest_teacher_subject_id`),
  KEY `fk_guest_teacher_reviews_vacancy1_idx` (`vacancy_id`),
  KEY `fk_guest_teacher_reviews_users1_idx` (`user_id`),
  KEY `fk_guest_teacher_reviews_subjects1_idx` (`subject_id`),
  KEY `fk_guest_teacher_reviews_users2_idx` (`teacher_user_id`),
  CONSTRAINT `fk_guest_teacher_reviews_guest_teacher_subjects1` FOREIGN KEY (`guest_teacher_subject_id`) REFERENCES `guest_teacher_subjects` (`guest_teacher_subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_teacher_reviews_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_teacher_reviews_users1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_teacher_reviews_users2` FOREIGN KEY (`teacher_user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_teacher_reviews_vacancy1` FOREIGN KEY (`vacancy_id`) REFERENCES `vacancy` (`vacancy_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_teacher_reviews_vacancy_shortlisted1` FOREIGN KEY (`vacancy_shortlisted_id`) REFERENCES `vacancy_shortlisted` (`vacancy_shortlisted_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_teacher_subjects`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_teacher_subjects` (
  `guest_teacher_subject_id` int(20) NOT NULL AUTO_INCREMENT,
  `job_profile_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `exp` int(2) DEFAULT NULL,
  `salary_per_lecture` decimal(15,2) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`guest_teacher_subject_id`),
  KEY `fk_guest_teacher_subjects_subjects1_idx` (`subject_id`),
  KEY `fk_guest_teacher_subjects_job_profile1_idx` (`job_profile_id`),
  CONSTRAINT `fk_guest_teacher_subjects_job_profile1` FOREIGN KEY (`job_profile_id`) REFERENCES `job_profile` (`job_profile_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_teacher_subjects_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `guest_teachers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `guest_teachers` (
  `guest_teacher_id` int(20) NOT NULL AUTO_INCREMENT,
  `guest_school_id` int(20) NOT NULL,
  `name` varchar(255) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` text,
  `image` text,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`guest_teacher_id`),
  KEY `fk_guest_teachers_guest_schools1_idx` (`guest_school_id`),
  KEY `fk_guest_teachers_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_guest_teachers_guest_schools1` FOREIGN KEY (`guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_guest_teachers_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `head_of_department`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `head_of_department` (
  `head_of_department_id` int(11) NOT NULL AUTO_INCREMENT,
  `courses_offered_id` int(20) NOT NULL,
  `teacher_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`head_of_department_id`),
  KEY `head_of_department_courses_offered_by_schools` (`courses_offered_id`),
  KEY `head_of_department_prime_schools` (`school_id`),
  KEY `head_of_department_prime_teachers` (`teacher_id`),
  CONSTRAINT `head_of_department_courses_offered_by_schools` FOREIGN KEY (`courses_offered_id`) REFERENCES `courses_offered_by_schools` (`courses_offered_id`),
  CONSTRAINT `head_of_department_prime_schools` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`),
  CONSTRAINT `head_of_department_prime_teachers` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `holiday_all`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `holiday_all` (
  `holiday_all_id` int(20) NOT NULL AUTO_INCREMENT,
  `holiday_id` int(20) NOT NULL,
  PRIMARY KEY (`holiday_all_id`),
  KEY `fk_holiday_all_holidays1_idx` (`holiday_id`),
  CONSTRAINT `fk_holiday_all_holidays1` FOREIGN KEY (`holiday_id`) REFERENCES `holidays` (`holiday_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `holiday_class`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `holiday_class` (
  `holiday_class_id` int(20) NOT NULL AUTO_INCREMENT,
  `holiday_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  PRIMARY KEY (`holiday_class_id`),
  KEY `fk_holidays_school_holidays1_idx` (`holiday_id`),
  KEY `fk_holiday_class_school_class1_idx` (`school_class_id`),
  CONSTRAINT `fk_holiday_class_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_holidays_school_holidays1` FOREIGN KEY (`holiday_id`) REFERENCES `holidays` (`holiday_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `holiday_division`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `holiday_division` (
  `holiday_division_id` int(20) NOT NULL AUTO_INCREMENT,
  `holiday_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  PRIMARY KEY (`holiday_division_id`),
  KEY `fk_holidays_school_holidays1_idx` (`holiday_id`),
  KEY `fk_holiday_division_school_div1_idx` (`school_div_id`),
  CONSTRAINT `fk_holiday_division_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_holidays_school_holidays10` FOREIGN KEY (`holiday_id`) REFERENCES `holidays` (`holiday_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `holiday_individual`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `holiday_individual` (
  `holiday_individual_id` int(20) NOT NULL AUTO_INCREMENT,
  `is_leave_application` tinyint(1) DEFAULT NULL,
  `holiday_id` int(20) NOT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_sub_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`holiday_individual_id`),
  KEY `fk_holiday_all_holidays1_idx` (`holiday_id`),
  KEY `fk_holiday_individual_prime_users1_idx` (`user_prime_id`),
  CONSTRAINT `fk_holiday_all_holidays102` FOREIGN KEY (`holiday_id`) REFERENCES `holidays` (`holiday_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_holiday_individual_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `holiday_school`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `holiday_school` (
  `holiday_school_id` int(20) NOT NULL AUTO_INCREMENT,
  `holiday_id` int(20) NOT NULL,
  PRIMARY KEY (`holiday_school_id`),
  KEY `fk_holiday_school_holidays1_idx` (`holiday_id`),
  CONSTRAINT `fk_holiday_school_holidays1` FOREIGN KEY (`holiday_id`) REFERENCES `holidays` (`holiday_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `holiday_staff`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `holiday_staff` (
  `holiday_staff_id` int(20) NOT NULL AUTO_INCREMENT,
  `holiday_id` int(20) NOT NULL,
  PRIMARY KEY (`holiday_staff_id`),
  KEY `fk_holiday_all_holidays1_idx` (`holiday_id`),
  CONSTRAINT `fk_holiday_all_holidays101` FOREIGN KEY (`holiday_id`) REFERENCES `holidays` (`holiday_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `holiday_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `holiday_students` (
  `holiday_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `holiday_id` int(20) NOT NULL,
  PRIMARY KEY (`holiday_student_id`),
  KEY `fk_holiday_all_holidays1_idx` (`holiday_id`),
  CONSTRAINT `fk_holiday_all_holidays10` FOREIGN KEY (`holiday_id`) REFERENCES `holidays` (`holiday_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `holiday_teachers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `holiday_teachers` (
  `holiday_teacher_id` int(20) NOT NULL AUTO_INCREMENT,
  `holiday_id` int(20) NOT NULL,
  PRIMARY KEY (`holiday_teacher_id`),
  KEY `fk_holiday_all_holidays1_idx` (`holiday_id`),
  CONSTRAINT `fk_holiday_all_holidays100` FOREIGN KEY (`holiday_id`) REFERENCES `holidays` (`holiday_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `holidays`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `holidays` (
  `holiday_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `holiday_title` varchar(255) NOT NULL,
  `holiday_description` text,
  `holiday_from_date` date NOT NULL,
  `holiday_to_date` date NOT NULL,
  `holiday_has_image` tinyint(1) DEFAULT NULL,
  `holiday_image_link` text,
  `notification_sent` tinyint(1) DEFAULT NULL,
  `holiday_done` tinyint(1) DEFAULT NULL,
  `holiday_type` varchar(45) DEFAULT NULL,
  `number_of_days` int(10) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) NOT NULL,
  `date_modified` datetime(6) NOT NULL,
  PRIMARY KEY (`holiday_id`),
  KEY `school_closed_prime_schools` (`school_id`),
  KEY `fk_holidays_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_holidays_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `school_closed_prime_schools` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `hr`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `hr` (
  `hr_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_sub_account_type` varchar(45) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modifed` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`hr_id`),
  KEY `fk_hr_prime_users1_idx` (`user_prime_id`),
  KEY `fk_hr_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_hr_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_hr_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `job_profile`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `job_profile` (
  `job_profile_id` int(20) NOT NULL AUTO_INCREMENT,
  `user_id` int(20) NOT NULL,
  `has_resume` tinyint(1) DEFAULT NULL,
  `resume_link` varchar(500) DEFAULT NULL,
  `highest_qualification` varchar(255) DEFAULT NULL,
  `exp` int(2) DEFAULT NULL,
  `last_job` varchar(150) DEFAULT NULL,
  `date_of_birth` date DEFAULT NULL,
  `home_lat` double DEFAULT NULL,
  `home_lan` double DEFAULT NULL,
  `bio` varchar(500) DEFAULT NULL,
  `age` int(2) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`job_profile_id`),
  KEY `fk_job_profile_users1_idx` (`user_id`),
  CONSTRAINT `fk_job_profile_users1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `lesson_plan_pages`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `lesson_plan_pages` (
  `lesson_plan_page_id` int(20) NOT NULL AUTO_INCREMENT,
  `lesson_plan_id` int(20) NOT NULL,
  `has_image` tinyint(1) DEFAULT NULL,
  `image_link` varchar(500) DEFAULT NULL,
  `has_text` tinyint(1) DEFAULT NULL,
  `text` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`lesson_plan_page_id`),
  KEY `fk_lesson_plan_page_lesson_plans1_idx` (`lesson_plan_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `lesson_plans`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `lesson_plans` (
  `lesson_plan_id` int(20) NOT NULL AUTO_INCREMENT,
  `title` varchar(250) DEFAULT NULL,
  `subject_id` int(20) NOT NULL,
  `chapter_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_public` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`lesson_plan_id`),
  KEY `lesson_plans_chapters` (`chapter_id`),
  KEY `lesson_plans_prime_schools` (`school_id`),
  KEY `fk_lesson_plans_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_lesson_plans_subjects1_idx` (`subject_id`),
  CONSTRAINT `fk_lesson_plans_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_lesson_plans_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `lesson_plans_chapters` FOREIGN KEY (`chapter_id`) REFERENCES `chapters` (`chapter_id`),
  CONSTRAINT `lesson_plans_prime_schools` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `library_apps`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `library_apps` (
  `library_app_id` int(20) NOT NULL AUTO_INCREMENT,
  `subject_id` int(20) NOT NULL,
  `title` varchar(255) NOT NULL,
  `description` text NOT NULL,
  `author` varchar(255) NOT NULL,
  `app_link` varchar(500) DEFAULT NULL,
  `app_package_name` varchar(500) DEFAULT NULL,
  `image_link` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_public` tinyint(1) DEFAULT NULL,
  `click_count` int(20) DEFAULT NULL,
  `school_id` int(20) NOT NULL,
  `rating` varchar(45) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`library_app_id`),
  KEY `library_apps_subjects` (`subject_id`),
  KEY `fk_library_apps_prime_schools1_idx` (`school_id`),
  KEY `fk_library_apps_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_library_apps_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_library_apps_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `library_apps_subjects` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `library_books`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `library_books` (
  `library_book_id` int(20) NOT NULL AUTO_INCREMENT,
  `subject_id` int(20) NOT NULL,
  `title` varchar(255) NOT NULL,
  `description` text NOT NULL,
  `author` varchar(255) NOT NULL,
  `book_link` varchar(500) DEFAULT NULL,
  `book_store_id` varchar(500) DEFAULT NULL,
  `image_link` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `click_count` int(20) DEFAULT NULL,
  `is_public` tinyint(1) DEFAULT NULL,
  `school_id` int(20) NOT NULL,
  `number_of_pages` varchar(45) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`library_book_id`),
  KEY `library_books_subjects` (`subject_id`),
  KEY `fk_library_books_prime_schools1_idx` (`school_id`),
  KEY `fk_library_books_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_library_books_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_library_books_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `library_books_subjects` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `library_games`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `library_games` (
  `library_game_id` int(20) NOT NULL AUTO_INCREMENT,
  `subject_id` int(20) NOT NULL,
  `title` varchar(255) NOT NULL,
  `description` text NOT NULL,
  `author` varchar(255) NOT NULL,
  `game_link` varchar(500) DEFAULT NULL,
  `game_package_name` varchar(500) DEFAULT NULL,
  `image_link` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `click_count` int(20) DEFAULT NULL,
  `is_public` tinyint(1) DEFAULT NULL,
  `school_id` int(20) NOT NULL,
  `rating` varchar(45) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`library_game_id`),
  KEY `library_games_subjects` (`subject_id`),
  KEY `fk_library_games_prime_schools1_idx` (`school_id`),
  KEY `fk_library_games_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_library_games_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_library_games_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `library_games_subjects` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `library_videos`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `library_videos` (
  `library_video_id` int(20) NOT NULL AUTO_INCREMENT,
  `subject_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_public` tinyint(1) DEFAULT NULL,
  `school_id` int(20) NOT NULL,
  `youtube_id` varchar(500) DEFAULT NULL,
  `video_link` varchar(500) DEFAULT NULL,
  `image_link` varchar(500) DEFAULT NULL,
  `click_count` int(20) DEFAULT NULL,
  `author` varchar(255) DEFAULT NULL,
  `duration` varchar(45) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` text,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`library_video_id`),
  KEY `library_video_playlists_subjects` (`subject_id`),
  KEY `fk_library_videos_prime_schools1_idx` (`school_id`),
  KEY `fk_library_videos_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_library_videos_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_library_videos_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `library_video_playlists_subjects` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `location_log`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `location_log` (
  `location_log_id` int(20) NOT NULL AUTO_INCREMENT,
  `user_id` int(20) NOT NULL,
  `location_lat` double DEFAULT NULL,
  `location_lan` double DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`location_log_id`,`user_id`),
  KEY `fk_location_log_users1_idx` (`user_id`),
  CONSTRAINT `fk_location_log_users1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `medical_emergency_employees`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `medical_emergency_employees` (
  `medical_emergency_employee_id` int(20) NOT NULL AUTO_INCREMENT,
  `employee_id` int(20) NOT NULL,
  `family_doctor_name` varchar(255) DEFAULT NULL,
  `family_doctor_phone_number` varchar(50) DEFAULT NULL,
  `blood_group` varchar(4) DEFAULT NULL,
  `allergies` varchar(500) DEFAULT NULL,
  `special_needs` varchar(500) DEFAULT NULL,
  `emergency_contact_name` varchar(150) DEFAULT NULL,
  `emergency_contact_phone_number` varchar(50) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`medical_emergency_employee_id`),
  KEY `fk_medical_emergency_staff_employees1_idx` (`employee_id`),
  CONSTRAINT `fk_medical_emergency_staff_employees1` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `medical_emergency_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `medical_emergency_students` (
  `medical_emergency_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `student_id` int(20) NOT NULL,
  `family_doctor_name` varchar(150) DEFAULT NULL,
  `family_doctor_phone_number` varchar(50) DEFAULT NULL,
  `blood_group` varchar(4) DEFAULT NULL,
  `allergies` varchar(500) DEFAULT NULL,
  `special_needs` varchar(500) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`medical_emergency_student_id`),
  KEY `fk_medical_emergency_students_prime_students1_idx` (`student_id`),
  CONSTRAINT `fk_medical_emergency_students_prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `moment_messages`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `moment_messages` (
  `moment_message_id` int(20) NOT NULL AUTO_INCREMENT,
  `moment_id` int(20) NOT NULL,
  `message_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `message` text,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `message_timestamp` datetime(6) DEFAULT NULL,
  `message_created_by_user_account_id` int(20) DEFAULT NULL,
  `message_created_by_user_account_type` varchar(45) DEFAULT NULL,
  `message_created_by_user_prime_id` int(20) NOT NULL,
  PRIMARY KEY (`moment_message_id`),
  KEY `fk_moment_messages_moments1_idx` (`moment_id`),
  KEY `fk_moment_messages_prime_users1_idx` (`message_created_by_user_prime_id`),
  CONSTRAINT `fk_moment_messages_moments1` FOREIGN KEY (`moment_id`) REFERENCES `moments` (`moment_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_moment_messages_prime_users1` FOREIGN KEY (`message_created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `moments`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `moments` (
  `moment_id` int(20) NOT NULL AUTO_INCREMENT,
  `user_prime_id` int(20) NOT NULL,
  `is_saved` tinyint(1) DEFAULT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_account_type` varchar(45) DEFAULT NULL,
  `moment_title` varchar(45) DEFAULT NULL,
  `density` double DEFAULT NULL,
  `number_of_messages` int(20) DEFAULT NULL,
  `moment_cirlce_color` varchar(45) DEFAULT NULL,
  `has_expired` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`moment_id`),
  KEY `fk_moments_prime_users1_idx` (`user_prime_id`),
  CONSTRAINT `fk_moments_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `news`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `news` (
  `news_id` int(20) NOT NULL AUTO_INCREMENT,
  `student_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_published` tinyint(1) DEFAULT '0',
  `room` varchar(500) DEFAULT NULL,
  `article_headline` varchar(255) DEFAULT NULL,
  `article_headline_image_link` varchar(500) DEFAULT NULL,
  `is_reviewed` tinyint(1) DEFAULT NULL,
  `review_message` varchar(45) DEFAULT NULL,
  `review_left_by_authoriser_id` int(20) DEFAULT NULL,
  `is_submitted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`news_id`),
  KEY `news_prime_students` (`student_id`),
  KEY `fk_news_school_class1_idx` (`school_class_id`),
  KEY `fk_news_school_div1_idx` (`school_div_id`),
  KEY `fk_news_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_news_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_news_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_news_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `news_prime_students` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `news_authorisers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `news_authorisers` (
  `news_authoriser_id` int(20) NOT NULL AUTO_INCREMENT,
  `is_student` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`news_authoriser_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `news_authorisers_class_teachers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `news_authorisers_class_teachers` (
  `news_authorisers_class_teacher_id` int(20) NOT NULL AUTO_INCREMENT,
  `teacher_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `news_authoriser_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`news_authorisers_class_teacher_id`),
  KEY `fk_news_authorisers_class_teachers_prime_teachers1_idx` (`teacher_id`),
  KEY `fk_news_authorisers_class_teachers_school_div1_idx` (`school_div_id`),
  KEY `fk_news_authorisers_class_teachers_news_authorisers1_idx` (`news_authoriser_id`),
  CONSTRAINT `fk_news_authorisers_class_teachers_news_authorisers1` FOREIGN KEY (`news_authoriser_id`) REFERENCES `news_authorisers` (`news_authoriser_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_news_authorisers_class_teachers_prime_teachers1` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_news_authorisers_class_teachers_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `news_authorisers_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `news_authorisers_students` (
  `news_authorisers_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `student_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `news_authoriser_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`news_authorisers_student_id`),
  KEY `fk_news_authorisers_students_prime_students1_idx` (`student_id`),
  KEY `fk_news_authorisers_students_school_div1_idx` (`school_div_id`),
  KEY `fk_news_authorisers_students_news_authorisers1_idx` (`news_authoriser_id`),
  CONSTRAINT `fk_news_authorisers_students_news_authorisers1` FOREIGN KEY (`news_authoriser_id`) REFERENCES `news_authorisers` (`news_authoriser_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_news_authorisers_students_prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_news_authorisers_students_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `news_comment_message`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `news_comment_message` (
  `news_comment_message_id` int(20) NOT NULL AUTO_INCREMENT,
  `news_comments_user_id` int(20) NOT NULL,
  `is_news_creator` tinyint(1) DEFAULT NULL,
  `firebase_message_id` varchar(250) DEFAULT NULL,
  `message` text,
  `message_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`news_comment_message_id`),
  KEY `fk_news_comment_message_news_comments_users1_idx` (`news_comments_user_id`),
  CONSTRAINT `fk_news_comment_message_news_comments_users1` FOREIGN KEY (`news_comments_user_id`) REFERENCES `news_comments_users` (`news_comments_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `news_comments_users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `news_comments_users` (
  `news_comments_user_id` int(20) NOT NULL AUTO_INCREMENT,
  `news_published_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_sub_account_type` varchar(45) DEFAULT NULL,
  `user_prime_id` int(20) NOT NULL,
  `is_mute` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`news_comments_user_id`),
  KEY `fk_news_comments_users_prime_users1_idx` (`user_prime_id`),
  KEY `fk_news_comments_users_news_published1_idx` (`news_published_id`),
  CONSTRAINT `fk_news_comments_users_news_published1` FOREIGN KEY (`news_published_id`) REFERENCES `news_published` (`news_published_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_news_comments_users_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `news_favorites`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `news_favorites` (
  `news_favorite_id` int(20) NOT NULL AUTO_INCREMENT,
  `user_prime_id` int(20) NOT NULL,
  `news_published_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`news_favorite_id`),
  KEY `fk_news_favorites_prime_users1_idx` (`user_prime_id`),
  KEY `fk_news_favorites_news_published1_idx` (`news_published_id`),
  CONSTRAINT `fk_news_favorites_news_published1` FOREIGN KEY (`news_published_id`) REFERENCES `news_published` (`news_published_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_news_favorites_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `news_image_gallery`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `news_image_gallery` (
  `news_image_gallery_id` int(20) NOT NULL AUTO_INCREMENT,
  `news_id` int(20) NOT NULL,
  `image_title` varchar(255) DEFAULT NULL,
  `image_link` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`news_image_gallery_id`),
  UNIQUE KEY `news_image_link_id_UNIQUE` (`news_image_gallery_id`),
  UNIQUE KEY `image_ink_UNIQUE` (`image_link`),
  KEY `fk_news_image_gallery_news1_idx` (`news_id`),
  CONSTRAINT `fk_news_image_gallery_news1` FOREIGN KEY (`news_id`) REFERENCES `news` (`news_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `news_like_prime_users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `news_like_prime_users` (
  `news_like_prime_user_id` int(20) NOT NULL AUTO_INCREMENT,
  `news_published_id` int(20) NOT NULL,
  `news_like_id` int(20) NOT NULL,
  `user_prime_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`news_like_prime_user_id`),
  KEY `fk_news_like_prime_users_news_likes1_idx` (`news_like_id`),
  KEY `fk_news_like_prime_users_prime_users1_idx` (`user_prime_id`),
  KEY `fk_news_like_prime_users_news_published1_idx` (`news_published_id`),
  CONSTRAINT `fk_news_like_prime_users_news_likes1` FOREIGN KEY (`news_like_id`) REFERENCES `news_likes` (`news_like_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_news_like_prime_users_news_published1` FOREIGN KEY (`news_published_id`) REFERENCES `news_published` (`news_published_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_news_like_prime_users_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `news_likes`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `news_likes` (
  `news_like_id` int(20) NOT NULL AUTO_INCREMENT,
  `news_published_id` int(20) NOT NULL,
  `user_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_prime` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`news_like_id`),
  KEY `fk_news_likes_news_published1_idx` (`news_published_id`),
  KEY `fk_news_likes_users1_idx` (`user_id`),
  CONSTRAINT `fk_news_likes_news_published1` FOREIGN KEY (`news_published_id`) REFERENCES `news_published` (`news_published_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_news_likes_users1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `news_pages`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `news_pages` (
  `news_page_id` int(20) NOT NULL AUTO_INCREMENT,
  `news_id` int(20) NOT NULL,
  `has_image` tinyint(1) DEFAULT NULL,
  `image_link` varchar(500) DEFAULT NULL,
  `has_text` tinyint(1) DEFAULT NULL,
  `text` varchar(500) DEFAULT NULL,
  `is_flagged` tinyint(1) DEFAULT NULL,
  `flagged_reason` varchar(250) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`news_page_id`),
  KEY `fk_news_pages_news1_idx` (`news_id`),
  CONSTRAINT `fk_news_pages_news1` FOREIGN KEY (`news_id`) REFERENCES `news` (`news_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `news_prime_viewers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `news_prime_viewers` (
  `news_prime_viewer_id` int(20) NOT NULL AUTO_INCREMENT,
  `news_published_id` int(20) NOT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_id` int(20) NOT NULL,
  PRIMARY KEY (`news_prime_viewer_id`),
  KEY `fk_news_viewers_news_published1_idx` (`news_published_id`),
  KEY `fk_news_viewers_prime_users1_idx` (`user_prime_id`),
  KEY `fk_news_viewers_users1_idx` (`user_id`),
  CONSTRAINT `fk_news_viewers_news_published10` FOREIGN KEY (`news_published_id`) REFERENCES `news_published` (`news_published_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_news_viewers_prime_users10` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_news_viewers_users10` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `news_published`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `news_published` (
  `news_published_id` int(20) NOT NULL AUTO_INCREMENT,
  `news_authoriser_id` int(20) NOT NULL,
  `news_id` int(20) NOT NULL,
  `like_count` int(2) DEFAULT NULL,
  `comment_count` int(2) DEFAULT NULL,
  `fav_count` int(2) DEFAULT NULL,
  `news_lat` double(10,6) DEFAULT NULL,
  `news_lan` double(10,6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`news_published_id`),
  KEY `fk_news_published_news_authorisers1_idx` (`news_authoriser_id`),
  KEY `fk_news_published_news1_idx` (`news_id`),
  CONSTRAINT `fk_news_published_news1` FOREIGN KEY (`news_id`) REFERENCES `news` (`news_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_news_published_news_authorisers1` FOREIGN KEY (`news_authoriser_id`) REFERENCES `news_authorisers` (`news_authoriser_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `news_viewers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `news_viewers` (
  `news_viewer_id` int(20) NOT NULL AUTO_INCREMENT,
  `news_published_id` int(20) NOT NULL,
  `user_id` int(20) NOT NULL,
  PRIMARY KEY (`news_viewer_id`),
  KEY `fk_news_viewers_news_published1_idx` (`news_published_id`),
  KEY `fk_news_viewers_users1_idx` (`user_id`),
  CONSTRAINT `fk_news_viewers_news_published1` FOREIGN KEY (`news_published_id`) REFERENCES `news_published` (`news_published_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_news_viewers_users1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notification_counter`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notification_counter` (
  `notification_counter_id` int(20) NOT NULL AUTO_INCREMENT,
  `notifications_primary_id` int(20) NOT NULL,
  `notification_text` varchar(500) DEFAULT NULL,
  `user_id` int(20) NOT NULL,
  `is_prime` tinyint(1) DEFAULT NULL,
  `sent` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`notification_counter_id`),
  KEY `fk_notification_counter_users1_idx` (`user_id`),
  KEY `fk_notification_counter_notifications_primary1_idx` (`notifications_primary_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notifications_ex_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notifications_ex_students` (
  `notification_id` int(20) NOT NULL AUTO_INCREMENT,
  `notifications_primary_id` int(20) NOT NULL,
  `ex_student_id` int(20) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` text,
  `type_id` varchar(150) DEFAULT NULL,
  `type` varchar(150) DEFAULT NULL,
  `intent_1` varchar(255) DEFAULT NULL,
  `intent_2` varchar(255) DEFAULT NULL,
  `intent_3` varchar(255) DEFAULT NULL,
  `intent_4` varchar(255) DEFAULT NULL,
  `is_dismissible` tinyint(1) DEFAULT '1',
  `is_dismissed` tinyint(1) DEFAULT '0',
  `has_image` tinyint(1) DEFAULT '0',
  `icon_text` varchar(3) DEFAULT NULL,
  `icon_image` varchar(500) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_expiry` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`notification_id`),
  KEY `fk_notifications_ex_students_prime_ex_students1_idx` (`ex_student_id`),
  KEY `fk_notifications_ex_students_notifications_primary1_idx` (`notifications_primary_id`),
  CONSTRAINT `fk_notifications_ex_students_notifications_primary1` FOREIGN KEY (`notifications_primary_id`) REFERENCES `notifications_primary` (`notifications_primary_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_notifications_ex_students_prime_ex_students1` FOREIGN KEY (`ex_student_id`) REFERENCES `prime_ex_students` (`ex_student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notifications_guardians`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notifications_guardians` (
  `notification_id` int(20) NOT NULL AUTO_INCREMENT,
  `notifications_primary_id` int(20) NOT NULL,
  `guardian_id` int(20) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` text,
  `type_id` varchar(150) DEFAULT NULL,
  `type` varchar(150) DEFAULT NULL,
  `intent_1` varchar(255) DEFAULT NULL,
  `intent_2` varchar(255) DEFAULT NULL,
  `intent_3` varchar(255) DEFAULT NULL,
  `intent_4` varchar(255) DEFAULT NULL,
  `is_dismissible` tinyint(1) DEFAULT '1',
  `is_dismissed` tinyint(1) DEFAULT '0',
  `has_image` tinyint(1) DEFAULT '0',
  `icon_text` varchar(3) DEFAULT NULL,
  `icon_image` varchar(500) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_expiry` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`notification_id`),
  KEY `fk_notifications_guardians_prime_guardians1_idx` (`guardian_id`),
  KEY `fk_notifications_guardians_notifications_primary1_idx` (`notifications_primary_id`),
  CONSTRAINT `fk_notifications_guardians_notifications_primary1` FOREIGN KEY (`notifications_primary_id`) REFERENCES `notifications_primary` (`notifications_primary_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_notifications_guardians_prime_guardians1` FOREIGN KEY (`guardian_id`) REFERENCES `prime_guardians` (`guardian_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notifications_guests`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notifications_guests` (
  `notification_id` int(20) NOT NULL AUTO_INCREMENT,
  `notifications_primary_id` int(20) NOT NULL,
  `user_id` int(20) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` text,
  `type_id` varchar(150) DEFAULT NULL,
  `type` varchar(150) DEFAULT NULL,
  `intent_1` varchar(255) DEFAULT NULL,
  `intent_2` varchar(255) DEFAULT NULL,
  `intent_3` varchar(255) DEFAULT NULL,
  `intent_4` varchar(255) DEFAULT NULL,
  `is_dismissible` tinyint(1) DEFAULT '1',
  `is_dismissed` tinyint(1) DEFAULT '0',
  `has_image` tinyint(1) DEFAULT '0',
  `icon_text` varchar(3) DEFAULT NULL,
  `icon_image` varchar(500) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_expiry` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`notification_id`),
  KEY `fk_notifications_guest_users1_idx` (`user_id`),
  KEY `fk_notifications_guests_notifications_primary1_idx` (`notifications_primary_id`),
  CONSTRAINT `fk_notifications_guest_users1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_notifications_guests_notifications_primary1` FOREIGN KEY (`notifications_primary_id`) REFERENCES `notifications_primary` (`notifications_primary_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notifications_main`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notifications_main` (
  `notification_id` int(20) NOT NULL AUTO_INCREMENT,
  `notifications_primary_id` int(20) NOT NULL,
  `main_id` int(20) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` text,
  `type_id` varchar(150) DEFAULT NULL,
  `type` varchar(150) DEFAULT NULL,
  `intent_1` varchar(255) DEFAULT NULL,
  `intent_2` varchar(255) DEFAULT NULL,
  `intent_3` varchar(255) DEFAULT NULL,
  `intent_4` varchar(255) DEFAULT NULL,
  `is_dismissible` tinyint(1) DEFAULT '1',
  `is_dismissed` tinyint(1) DEFAULT '0',
  `has_image` tinyint(1) DEFAULT NULL,
  `icon_text` varchar(3) DEFAULT NULL,
  `icon_image` varchar(500) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_expiry` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`notification_id`),
  KEY `fk_notifications_main_prime_main1_idx` (`main_id`),
  KEY `fk_notifications_main_notifications_primary1_idx` (`notifications_primary_id`),
  CONSTRAINT `fk_notifications_main_notifications_primary1` FOREIGN KEY (`notifications_primary_id`) REFERENCES `notifications_primary` (`notifications_primary_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_notifications_main_prime_main1` FOREIGN KEY (`main_id`) REFERENCES `prime_main` (`main_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notifications_primary`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notifications_primary` (
  `notifications_primary_id` int(20) NOT NULL AUTO_INCREMENT,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`notifications_primary_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notifications_principals`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notifications_principals` (
  `notification_id` int(20) NOT NULL AUTO_INCREMENT,
  `notifications_primary_id` int(20) NOT NULL,
  `principal_id` int(20) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` text,
  `type_id` varchar(150) DEFAULT NULL,
  `type` varchar(150) DEFAULT NULL,
  `intent_1` varchar(255) DEFAULT NULL,
  `intent_2` varchar(255) DEFAULT NULL,
  `intent_3` varchar(255) DEFAULT NULL,
  `intent_4` varchar(255) DEFAULT NULL,
  `is_dismissible` tinyint(1) DEFAULT '1',
  `is_dismissed` tinyint(1) DEFAULT '0',
  `has_image` tinyint(1) DEFAULT NULL,
  `icon_text` varchar(3) DEFAULT NULL,
  `icon_image` varchar(500) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_expiry` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`notification_id`),
  KEY `fk_notifications_principal_prime_principals1_idx` (`principal_id`),
  KEY `fk_notifications_principal_notifications_primary1_idx` (`notifications_primary_id`),
  CONSTRAINT `fk_notifications_principal_notifications_primary1` FOREIGN KEY (`notifications_primary_id`) REFERENCES `notifications_primary` (`notifications_primary_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_notifications_principal_prime_principals1` FOREIGN KEY (`principal_id`) REFERENCES `prime_principals` (`principal_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notifications_school_admin`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notifications_school_admin` (
  `notification_id` int(20) NOT NULL AUTO_INCREMENT,
  `notifications_primary_id` int(20) NOT NULL,
  `school_admin_id` int(20) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` text,
  `type_id` varchar(150) DEFAULT NULL,
  `type` varchar(150) DEFAULT NULL,
  `intent_1` varchar(255) DEFAULT NULL,
  `intent_2` varchar(255) DEFAULT NULL,
  `intent_3` varchar(255) DEFAULT NULL,
  `intent_4` varchar(255) DEFAULT NULL,
  `is_dismissible` tinyint(1) DEFAULT '1',
  `is_dismissed` tinyint(1) DEFAULT '0',
  `has_image` tinyint(1) DEFAULT NULL,
  `icon_text` varchar(3) DEFAULT NULL,
  `icon_image` varchar(500) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_expiry` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`notification_id`),
  KEY `fk_notifications_school_admin_prime_school_admin1_idx` (`school_admin_id`),
  KEY `fk_notifications_school_admin_notifications_primary1_idx` (`notifications_primary_id`),
  CONSTRAINT `fk_notifications_school_admin_notifications_primary1` FOREIGN KEY (`notifications_primary_id`) REFERENCES `notifications_primary` (`notifications_primary_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_notifications_school_admin_prime_school_admin1` FOREIGN KEY (`school_admin_id`) REFERENCES `prime_school_admin` (`school_admin_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notifications_staff`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notifications_staff` (
  `notification_id` int(20) NOT NULL AUTO_INCREMENT,
  `notifications_primary_id` int(20) NOT NULL,
  `staff_id` int(20) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` text,
  `type_id` varchar(150) DEFAULT NULL,
  `type` varchar(150) DEFAULT NULL,
  `intent_1` varchar(255) DEFAULT NULL,
  `intent_2` varchar(255) DEFAULT NULL,
  `intent_3` varchar(255) DEFAULT NULL,
  `intent_4` varchar(255) DEFAULT NULL,
  `is_dismissible` tinyint(1) DEFAULT '1',
  `is_dismissed` tinyint(1) DEFAULT '0',
  `has_image` tinyint(1) DEFAULT '0',
  `icon_text` varchar(3) DEFAULT NULL,
  `icon_image` varchar(500) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_expiry` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`notification_id`),
  KEY `fk_notifications_staff_prime_staff1_idx` (`staff_id`),
  KEY `fk_notifications_staff_notifications_primary1_idx` (`notifications_primary_id`),
  CONSTRAINT `fk_notifications_staff_notifications_primary1` FOREIGN KEY (`notifications_primary_id`) REFERENCES `notifications_primary` (`notifications_primary_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_notifications_staff_prime_staff1` FOREIGN KEY (`staff_id`) REFERENCES `prime_staff` (`staff_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notifications_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notifications_students` (
  `notification_id` int(20) NOT NULL AUTO_INCREMENT,
  `notifications_primary_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `type_id` varchar(150) DEFAULT NULL,
  `description` text,
  `type` varchar(150) DEFAULT NULL,
  `intent_1` varchar(255) DEFAULT NULL,
  `intent_2` varchar(255) DEFAULT NULL,
  `intent_3` varchar(255) DEFAULT NULL,
  `intent_4` varchar(255) DEFAULT NULL,
  `is_dismissible` tinyint(1) DEFAULT '1',
  `is_dismissed` tinyint(1) DEFAULT '0',
  `has_image` tinyint(1) DEFAULT '0',
  `icon_text` varchar(3) DEFAULT NULL,
  `icon_image` varchar(500) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_expiry` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`notification_id`),
  KEY `fk_notifications_students_prime_students1_idx` (`student_id`),
  KEY `fk_notifications_students_notifications_primary1_idx` (`notifications_primary_id`),
  CONSTRAINT `fk_notifications_students_notifications_primary1` FOREIGN KEY (`notifications_primary_id`) REFERENCES `notifications_primary` (`notifications_primary_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_notifications_students_prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notifications_teachers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notifications_teachers` (
  `notification_id` int(20) NOT NULL AUTO_INCREMENT,
  `notifications_primary_id` int(20) NOT NULL,
  `teacher_id` int(20) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` text,
  `type_id` varchar(150) DEFAULT NULL,
  `type` varchar(150) DEFAULT NULL,
  `intent_1` varchar(255) DEFAULT NULL,
  `intent_2` varchar(255) DEFAULT NULL,
  `intent_3` varchar(255) DEFAULT NULL,
  `intent_4` varchar(255) DEFAULT NULL,
  `is_dismissible` tinyint(1) DEFAULT '1',
  `is_dismissed` tinyint(1) DEFAULT '0',
  `has_image` tinyint(1) DEFAULT '0',
  `icon_text` varchar(3) DEFAULT NULL,
  `icon_image` varchar(500) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_expiry` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`notification_id`),
  KEY `fk_notifications_teachers_prime_teachers1_idx` (`teacher_id`),
  KEY `fk_notifications_teachers_notifications_primary1_idx` (`notifications_primary_id`),
  CONSTRAINT `fk_notifications_teachers_notifications_primary1` FOREIGN KEY (`notifications_primary_id`) REFERENCES `notifications_primary` (`notifications_primary_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_notifications_teachers_prime_teachers1` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notifications_trustees`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notifications_trustees` (
  `notification_id` int(20) NOT NULL AUTO_INCREMENT,
  `notifications_primary_id` int(20) NOT NULL,
  `trustee_id` int(20) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` text,
  `type_id` varchar(150) DEFAULT NULL,
  `type` varchar(150) DEFAULT NULL,
  `intent_1` varchar(255) DEFAULT NULL,
  `intent_2` varchar(255) DEFAULT NULL,
  `intent_3` varchar(255) DEFAULT NULL,
  `intent_4` varchar(255) DEFAULT NULL,
  `is_dismissible` tinyint(1) DEFAULT '1',
  `is_dismissed` tinyint(1) DEFAULT '0',
  `has_image` tinyint(1) DEFAULT NULL,
  `icon_text` varchar(3) DEFAULT NULL,
  `icon_image` varchar(500) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_expiry` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`notification_id`),
  KEY `fk_notifications_main_notifications_primary1_idx` (`notifications_primary_id`),
  KEY `fk_notifications_trustees_prime_trustee1_idx` (`trustee_id`),
  CONSTRAINT `fk_notifications_main_notifications_primary10` FOREIGN KEY (`notifications_primary_id`) REFERENCES `notifications_primary` (`notifications_primary_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_notifications_trustees_prime_trustee1` FOREIGN KEY (`trustee_id`) REFERENCES `prime_trustee` (`trustee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notify`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notify` (
  `notify_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `notify_has_image` tinyint(1) DEFAULT NULL,
  `notify_image_link` varchar(500) DEFAULT NULL,
  `notify_sent_date` datetime(6) DEFAULT NULL,
  `notify_expiry_date` datetime(6) DEFAULT NULL,
  `notify_sent` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_expired` tinyint(1) DEFAULT NULL,
  `notify_type` varchar(45) DEFAULT NULL,
  `notify_created_by_user_prime_id` int(20) NOT NULL,
  `notify_created_by_user_account_id` int(20) DEFAULT NULL,
  `notify_created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`notify_id`),
  KEY `fk_notify_teachers_prime_schools1_idx` (`school_id`),
  KEY `fk_notify_teachers_prime_users1_idx` (`notify_created_by_user_prime_id`),
  CONSTRAINT `fk_notify_teachers_prime_schools14` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_notify_teachers_prime_users14` FOREIGN KEY (`notify_created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notify_all_class_teachers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notify_all_class_teachers` (
  `notify_all_class_teachers_id` int(20) NOT NULL AUTO_INCREMENT,
  `notify_id` int(20) NOT NULL,
  PRIMARY KEY (`notify_all_class_teachers_id`),
  KEY `fk_notify_all_class_teachers_notify1_idx` (`notify_id`),
  CONSTRAINT `fk_notify_all_class_teachers_notify1` FOREIGN KEY (`notify_id`) REFERENCES `notify` (`notify_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notify_all_subject_teachers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notify_all_subject_teachers` (
  `notify_all_subject_teachers_id` int(20) NOT NULL AUTO_INCREMENT,
  `notify_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  PRIMARY KEY (`notify_all_subject_teachers_id`),
  KEY `fk_notify_all_subject_teachers_notify1_idx` (`notify_id`),
  KEY `fk_notify_all_subject_teachers_subjects1_idx` (`subject_id`),
  CONSTRAINT `fk_notify_all_subject_teachers_notify1` FOREIGN KEY (`notify_id`) REFERENCES `notify` (`notify_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_notify_all_subject_teachers_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notify_class`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notify_class` (
  `notify_class_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_class_id` int(20) NOT NULL,
  `notify_id` int(20) NOT NULL,
  `send_to_students` tinyint(1) DEFAULT NULL,
  `send_to_guardians` tinyint(1) DEFAULT NULL,
  `send_to_teachers` tinyint(1) DEFAULT NULL,
  PRIMARY KEY (`notify_class_id`),
  KEY `fk_notify_class_school_class1_idx` (`school_class_id`),
  KEY `fk_notify_class_notify1_idx` (`notify_id`),
  CONSTRAINT `fk_notify_class_notify1` FOREIGN KEY (`notify_id`) REFERENCES `notify` (`notify_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_notify_class_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notify_class_teacher`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notify_class_teacher` (
  `notify_class_teacher_id` int(20) NOT NULL AUTO_INCREMENT,
  `notify_id` int(20) NOT NULL,
  `class_teacher_id` int(20) NOT NULL,
  `send_to_students` tinyint(1) DEFAULT NULL,
  `send_to_guardians` tinyint(1) DEFAULT NULL,
  PRIMARY KEY (`notify_class_teacher_id`),
  KEY `fk_notify_class_teacher_notify1_idx` (`notify_id`),
  KEY `fk_notify_class_teacher_class_teacher1_idx` (`class_teacher_id`),
  CONSTRAINT `fk_notify_class_teacher_class_teacher1` FOREIGN KEY (`class_teacher_id`) REFERENCES `class_teacher` (`class_teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_notify_class_teacher_notify1` FOREIGN KEY (`notify_id`) REFERENCES `notify` (`notify_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notify_div`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notify_div` (
  `notify_div_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_div_id` int(20) NOT NULL,
  `notify_id` int(20) NOT NULL,
  `send_to_students` tinyint(1) DEFAULT NULL,
  `send_to_guardians` tinyint(1) DEFAULT NULL,
  `send_to_teachers` tinyint(1) DEFAULT NULL,
  PRIMARY KEY (`notify_div_id`),
  KEY `fk_notify_div_school_div1_idx` (`school_div_id`),
  KEY `fk_notify_div_notify1_idx` (`notify_id`),
  CONSTRAINT `fk_notify_div_notify1` FOREIGN KEY (`notify_id`) REFERENCES `notify` (`notify_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_notify_div_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notify_employees`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notify_employees` (
  `notify_employee_id` int(20) NOT NULL AUTO_INCREMENT,
  `notify_id` int(20) NOT NULL,
  PRIMARY KEY (`notify_employee_id`),
  KEY `fk_notify_employees_notify1_idx` (`notify_id`),
  CONSTRAINT `fk_notify_employees_notify1` FOREIGN KEY (`notify_id`) REFERENCES `notify` (`notify_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notify_ex_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notify_ex_students` (
  `notify_ex_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `notify_id` int(20) NOT NULL,
  PRIMARY KEY (`notify_ex_student_id`),
  KEY `fk_notify_ex_students_notify1_idx` (`notify_id`),
  CONSTRAINT `fk_notify_ex_students_notify1` FOREIGN KEY (`notify_id`) REFERENCES `notify` (`notify_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notify_guardians`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notify_guardians` (
  `notify_guardian_id` int(20) NOT NULL AUTO_INCREMENT,
  `notify_id` int(20) NOT NULL,
  PRIMARY KEY (`notify_guardian_id`),
  KEY `fk_notify_guardians_notify1_idx` (`notify_id`),
  CONSTRAINT `fk_notify_guardians_notify1` FOREIGN KEY (`notify_id`) REFERENCES `notify` (`notify_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notify_individual`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notify_individual` (
  `notify_individual_id` int(20) NOT NULL AUTO_INCREMENT,
  `notify_id` int(20) NOT NULL,
  `individual_user_prime_id` int(20) NOT NULL,
  `individual_user_account_id` varchar(45) DEFAULT NULL,
  `individual_user_sub_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`notify_individual_id`),
  KEY `fk_notify_individual_notify1_idx` (`notify_id`),
  KEY `fk_notify_individual_prime_users1_idx` (`individual_user_prime_id`),
  CONSTRAINT `fk_notify_individual_notify1` FOREIGN KEY (`notify_id`) REFERENCES `notify` (`notify_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_notify_individual_prime_users1` FOREIGN KEY (`individual_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notify_school`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notify_school` (
  `notify_school_id` int(20) NOT NULL AUTO_INCREMENT,
  `notify_id` int(20) NOT NULL,
  PRIMARY KEY (`notify_school_id`),
  KEY `fk_notify_school_notify1_idx` (`notify_id`),
  CONSTRAINT `fk_notify_school_notify1` FOREIGN KEY (`notify_id`) REFERENCES `notify` (`notify_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notify_staff`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notify_staff` (
  `notify_staff_id` int(20) NOT NULL AUTO_INCREMENT,
  `notify_id` int(20) NOT NULL,
  PRIMARY KEY (`notify_staff_id`),
  KEY `fk_notify_staff_notify1_idx` (`notify_id`),
  CONSTRAINT `fk_notify_staff_notify1` FOREIGN KEY (`notify_id`) REFERENCES `notify` (`notify_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notify_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notify_students` (
  `notify_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `notify_id` int(20) NOT NULL,
  `send_to_guardians` tinyint(1) DEFAULT NULL,
  PRIMARY KEY (`notify_student_id`),
  KEY `fk_notify_students_notify1_idx` (`notify_id`),
  CONSTRAINT `fk_notify_students_notify1` FOREIGN KEY (`notify_id`) REFERENCES `notify` (`notify_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notify_subject_teacher`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notify_subject_teacher` (
  `notify_subject_teacher_id` int(20) NOT NULL AUTO_INCREMENT,
  `notify_id` int(20) NOT NULL,
  `school_div_teacher_id` int(20) NOT NULL,
  `send_to_students` tinyint(1) DEFAULT NULL,
  `send_to_guardians` tinyint(1) DEFAULT NULL,
  PRIMARY KEY (`notify_subject_teacher_id`),
  KEY `fk_notify_subject_teacher_school_div_teachers1_idx` (`school_div_teacher_id`),
  KEY `fk_notify_subject_teacher_notify1_idx` (`notify_id`),
  CONSTRAINT `fk_notify_subject_teacher_notify1` FOREIGN KEY (`notify_id`) REFERENCES `notify` (`notify_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_notify_subject_teacher_school_div_teachers1` FOREIGN KEY (`school_div_teacher_id`) REFERENCES `school_div_teachers` (`school_div_teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `notify_teachers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `notify_teachers` (
  `notify_teacher_id` int(20) NOT NULL AUTO_INCREMENT,
  `notify_id` int(20) NOT NULL,
  PRIMARY KEY (`notify_teacher_id`),
  KEY `fk_notify_teachers_notify1_idx` (`notify_id`),
  CONSTRAINT `fk_notify_teachers_notify1` FOREIGN KEY (`notify_id`) REFERENCES `notify` (`notify_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `plan`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `plan` (
  `plan_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `title` varchar(255) NOT NULL,
  `description` text NOT NULL,
  `abb` varchar(3) DEFAULT NULL,
  `has_image` tinyint(1) DEFAULT NULL,
  `image_link` varchar(500) DEFAULT NULL,
  `start_date` datetime(6) NOT NULL,
  `expiry_date` datetime(6) NOT NULL,
  `is_live` tinyint(1) DEFAULT NULL,
  `has_steps` tinyint(1) NOT NULL DEFAULT '0',
  `room` varchar(500) NOT NULL,
  `created_by_plan_people_id` int(20) DEFAULT NULL,
  `is_closed` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_expired` tinyint(1) DEFAULT NULL,
  `plan_expiry_warning_sent` tinyint(1) DEFAULT NULL,
  `total_message_count` int(2) DEFAULT NULL,
  `last_message` text,
  `date_created` datetime(6) NOT NULL,
  `date_modified` datetime(6) NOT NULL,
  PRIMARY KEY (`plan_id`),
  KEY `plan_prime_schools` (`school_id`),
  KEY `fk_plan_plan_people1_idx` (`created_by_plan_people_id`),
  CONSTRAINT `fk_plan_plan_people1` FOREIGN KEY (`created_by_plan_people_id`) REFERENCES `plan_people` (`plan_people_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `plan_prime_schools` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `plan_chat_messages`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `plan_chat_messages` (
  `plan_chat_message_id` int(20) NOT NULL AUTO_INCREMENT,
  `plan_id` int(20) NOT NULL,
  `plan_people_id` int(20) NOT NULL,
  `message` text,
  `message_type` varchar(45) DEFAULT NULL,
  `firebase_message_id` varchar(250) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`plan_chat_message_id`),
  KEY `fk_plan_chat_messages_plan1_idx` (`plan_id`),
  KEY `fk_plan_chat_messages_plan_people1_idx` (`plan_people_id`),
  CONSTRAINT `fk_plan_chat_messages_plan1` FOREIGN KEY (`plan_id`) REFERENCES `plan` (`plan_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_plan_chat_messages_plan_people1` FOREIGN KEY (`plan_people_id`) REFERENCES `plan_people` (`plan_people_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `plan_people`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `plan_people` (
  `plan_people_id` int(20) NOT NULL AUTO_INCREMENT,
  `plan_id` int(20) NOT NULL,
  `employee_id` int(20) NOT NULL,
  `mute_by_user` tinyint(1) DEFAULT NULL,
  `is_creator` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `message_read_count` int(2) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`plan_people_id`),
  KEY `plan_people_employees` (`employee_id`),
  KEY `plan_people_plan` (`plan_id`),
  CONSTRAINT `plan_people_employees` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`),
  CONSTRAINT `plan_people_plan` FOREIGN KEY (`plan_id`) REFERENCES `plan` (`plan_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `plan_steps`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `plan_steps` (
  `plan_step_id` int(20) NOT NULL AUTO_INCREMENT,
  `plan_id` int(20) NOT NULL,
  `step_number` int(2) DEFAULT NULL,
  `step_title` varchar(255) DEFAULT NULL,
  `is_step_completed` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `completed_by_plan_people_id` int(20) NOT NULL,
  `date_completed` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`plan_step_id`),
  KEY `fk_plan_steps_plan1_idx` (`plan_id`),
  KEY `fk_plan_steps_plan_people1_idx` (`completed_by_plan_people_id`),
  KEY `fk_plan_steps_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_plan_steps_plan1` FOREIGN KEY (`plan_id`) REFERENCES `plan` (`plan_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_plan_steps_plan_people1` FOREIGN KEY (`completed_by_plan_people_id`) REFERENCES `plan_people` (`plan_people_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_plan_steps_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `prime_api_log`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `prime_api_log` (
  `prime_api_log_id` int(20) NOT NULL AUTO_INCREMENT,
  `api_log_id` int(20) NOT NULL,
  `user_prime_id` int(20) NOT NULL,
  `variables` text,
  `user_account_id` int(20) DEFAULT NULL,
  `user_account_type` varchar(45) DEFAULT NULL,
  `school_id` int(20) DEFAULT NULL,
  `api_parent` varchar(45) DEFAULT 'na',
  PRIMARY KEY (`prime_api_log_id`),
  KEY `fk_prime_api_log_api_log1_idx` (`api_log_id`),
  KEY `fk_prime_api_log_prime_users1_idx` (`user_prime_id`),
  KEY `fk_prime_api_log_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_prime_api_log_api_log1` FOREIGN KEY (`api_log_id`) REFERENCES `api_log` (`api_log_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_prime_api_log_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_prime_api_log_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `prime_ex_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `prime_ex_students` (
  `ex_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `ex_student_class_id` int(20) NOT NULL,
  `ex_student_division_id` int(20) NOT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_sub_account_type` varchar(100) NOT NULL,
  `contacts_set` tinyint(1) DEFAULT '0',
  `ex_student_receive_sms_notification` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `ex_student_activate_app` tinyint(1) DEFAULT NULL,
  `ex_student_first_name` varchar(255) DEFAULT NULL,
  `ex_student_middle_name` varchar(255) DEFAULT NULL,
  `ex_student_last_name` varchar(255) DEFAULT NULL,
  `ex_student_abb` varchar(3) DEFAULT NULL,
  `ex_student_has_image` tinyint(1) DEFAULT NULL,
  `ex_student_image_link` varchar(500) DEFAULT NULL,
  `ex_student_phone_number` varchar(255) DEFAULT NULL,
  `ex_student_email_address` varchar(255) DEFAULT NULL,
  `is_featured_alumnia` tinyint(1) DEFAULT NULL,
  `date_of_birth` date DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`ex_student_id`),
  KEY `prime_ex_students_prime_schools` (`school_id`),
  KEY `prime_ex_students_prime_users` (`user_prime_id`),
  KEY `fk_prime_ex_students_ex_student_division1_idx` (`ex_student_division_id`),
  KEY `fk_prime_ex_students_ex_student_class1_idx` (`ex_student_class_id`),
  KEY `fk_prime_ex_students_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_prime_ex_students_ex_student_class1` FOREIGN KEY (`ex_student_class_id`) REFERENCES `ex_student_class` (`ex_student_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_prime_ex_students_ex_student_division1` FOREIGN KEY (`ex_student_division_id`) REFERENCES `ex_student_division` (`ex_student_division_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_prime_ex_students_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `prime_ex_students_prime_schools` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`),
  CONSTRAINT `prime_ex_students_prime_users` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `prime_guardians`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `prime_guardians` (
  `guardian_id` int(20) NOT NULL AUTO_INCREMENT,
  `prime_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `user_sub_account_type` varchar(100) NOT NULL,
  `contacts_set` tinyint(1) DEFAULT '0',
  `guardian_app_activate` tinyint(1) DEFAULT NULL,
  `guardian_receive_sms_notification` tinyint(1) DEFAULT NULL,
  `can_leave_feedback` tinyint(1) DEFAULT NULL,
  `guardian_has_image` tinyint(1) DEFAULT NULL,
  `guardian_image_link` varchar(500) DEFAULT NULL,
  `guardian_abb` varchar(3) DEFAULT NULL,
  `guardian_first_name` varchar(255) DEFAULT NULL,
  `guardian_middle_name` varchar(255) DEFAULT NULL,
  `guardian_last_name` varchar(255) DEFAULT NULL,
  `guardian_email_address` varchar(255) DEFAULT NULL,
  `guardian_phone_number` varchar(255) DEFAULT NULL,
  `guardian_local_address` varchar(500) DEFAULT NULL,
  `track_student_location` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`guardian_id`),
  KEY `prime_guardians_prime_schools` (`school_id`),
  KEY `prime_guardians_prime_users` (`prime_id`),
  KEY `prime_students_prime_guardians` (`student_id`),
  KEY `fk_prime_guardians_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_prime_guardians_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `prime_guardians_prime_schools` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`),
  CONSTRAINT `prime_guardians_prime_users` FOREIGN KEY (`prime_id`) REFERENCES `prime_users` (`user_prime_id`),
  CONSTRAINT `prime_students_prime_guardians` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `prime_main`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `prime_main` (
  `main_id` int(20) NOT NULL AUTO_INCREMENT,
  `user_prime_id` int(20) NOT NULL,
  `user_sub_account_type` varchar(100) NOT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_account_type` varchar(45) DEFAULT NULL,
  `main_has_image` tinyint(1) DEFAULT NULL,
  `main_image_link` varchar(500) DEFAULT NULL,
  `main_first_name` varchar(255) DEFAULT NULL,
  `main_middle_name` varchar(255) DEFAULT NULL,
  `main_last_name` varchar(255) DEFAULT NULL,
  `main_abb` varchar(3) DEFAULT NULL,
  `main_job_title` varchar(100) DEFAULT NULL,
  `main_email_address` varchar(255) DEFAULT NULL,
  `main_phone_number` varchar(255) DEFAULT NULL,
  `main_local_address` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT '0',
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`main_id`),
  KEY `prime_school_admin_prime_users` (`user_prime_id`),
  KEY `fk_prime_main_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_prime_main_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `prime_school_admin_prime_users0` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `prime_principals`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `prime_principals` (
  `principal_id` int(20) NOT NULL AUTO_INCREMENT,
  `prime_id` int(20) NOT NULL,
  `user_sub_account_type` varchar(100) NOT NULL,
  `employee_id` int(20) DEFAULT NULL,
  `school_id` int(20) NOT NULL,
  `contacts_set` tinyint(1) DEFAULT '0',
  `principal_has_image` tinyint(1) DEFAULT NULL,
  `principal_image_link` varchar(500) DEFAULT NULL,
  `principal_abb` varchar(3) DEFAULT NULL,
  `principal_first_name` varchar(255) DEFAULT NULL,
  `principal_middle_name` varchar(255) DEFAULT NULL,
  `principal_last_name` varchar(255) DEFAULT NULL,
  `principal_email_address` varchar(255) DEFAULT NULL,
  `principal_phone_number` varchar(255) DEFAULT NULL,
  `principal_local_address` varchar(500) DEFAULT NULL,
  `principal_receive_sms_notification` tinyint(1) DEFAULT NULL,
  `principal_activate_app` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_public` tinyint(1) DEFAULT NULL,
  `principal_job_title` varchar(255) DEFAULT NULL,
  `principal_qualification` varchar(500) DEFAULT NULL,
  `principal_bio` varchar(500) DEFAULT NULL,
  `principal_title` varchar(100) NOT NULL,
  `principal_message` text,
  `principal_description` varchar(500) DEFAULT NULL,
  `principal_since` date DEFAULT NULL,
  `medical_information_is_uploaded` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`principal_id`),
  KEY `prime_principals_employees` (`employee_id`),
  KEY `prime_principals_prime_users` (`prime_id`),
  KEY `fk_prime_principals_prime_schools1_idx` (`school_id`),
  KEY `fk_prime_principals_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_prime_principals_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_prime_principals_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `prime_principals_employees` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`),
  CONSTRAINT `prime_principals_prime_users` FOREIGN KEY (`prime_id`) REFERENCES `prime_users` (`user_prime_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `prime_school_admin`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `prime_school_admin` (
  `school_admin_id` int(20) NOT NULL AUTO_INCREMENT,
  `prime_id` int(20) NOT NULL,
  `user_sub_account_type` varchar(100) NOT NULL,
  `school_id` int(20) NOT NULL,
  `school_admin_has_image` tinyint(1) DEFAULT NULL,
  `school_admin_image_link` varchar(500) DEFAULT NULL,
  `school_admin_first_name` varchar(255) DEFAULT NULL,
  `school_admin_middle_name` varchar(255) DEFAULT NULL,
  `school_admin_last_name` varchar(255) DEFAULT NULL,
  `school_admin_abb` varchar(3) DEFAULT NULL,
  `school_admin_job_title` varchar(100) DEFAULT NULL,
  `school_admin_email_address` varchar(255) DEFAULT NULL,
  `school_admin_phone_number` varchar(255) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_of_birth` date DEFAULT NULL,
  `school_admin_activate_app` tinyint(1) DEFAULT NULL,
  `school_admin_receive_sms_notification` tinyint(1) DEFAULT NULL,
  `school_admin_local_address` varchar(500) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`school_admin_id`),
  KEY `prime_school_admin_prime_schools` (`school_id`),
  KEY `prime_school_admin_prime_users` (`prime_id`),
  KEY `fk_prime_school_admin_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_prime_school_admin_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `prime_school_admin_prime_schools` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`),
  CONSTRAINT `prime_school_admin_prime_users` FOREIGN KEY (`prime_id`) REFERENCES `prime_users` (`user_prime_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `prime_school_fee_plan_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `prime_school_fee_plan_students` (
  `prime_school_fee_plan_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `prime_school_fee_plan_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `is_paid` tinyint(1) DEFAULT NULL,
  `is_expired` tinyint(1) DEFAULT NULL COMMENT 'Is of a previous term',
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_completed` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`prime_school_fee_plan_student_id`),
  KEY `fk_prime_school_fee_plan_students_prime_students1_idx` (`student_id`),
  KEY `fk_prime_school_fee_plan_students_prime_school_fee_plans1_idx` (`prime_school_fee_plan_id`),
  KEY `fk_prime_school_fee_plan_students_prime_schools1_idx` (`school_id`),
  KEY `fk_prime_school_fee_plan_students_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_prime_school_fee_plan_students_prime_school_fee_plans1` FOREIGN KEY (`prime_school_fee_plan_id`) REFERENCES `prime_school_fee_plans` (`prime_school_fee_plan_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_prime_school_fee_plan_students_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_prime_school_fee_plan_students_prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_prime_school_fee_plan_students_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `prime_school_fee_plans`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `prime_school_fee_plans` (
  `prime_school_fee_plan_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `prime_school_fee_id` int(20) NOT NULL,
  `is_public` tinyint(2) DEFAULT NULL,
  `plan_title` varchar(150) DEFAULT NULL,
  `plan_description` varchar(500) DEFAULT NULL,
  `has_installments` tinyint(1) DEFAULT NULL,
  `number_of_installments` int(10) DEFAULT NULL,
  `number_of_days_between_installments` int(10) DEFAULT NULL,
  `total_pre_tax_cost` double(15,2) DEFAULT NULL,
  `tax_rate` double DEFAULT NULL,
  `tax_title` varchar(50) DEFAULT NULL,
  `tax_cost` double(15,2) DEFAULT NULL,
  `total_post_tax` double(15,2) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`prime_school_fee_plan_id`),
  KEY `fk_prime_school_fee_plans_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_prime_school_fee_plans_prime_school_fee1_idx` (`prime_school_fee_id`),
  KEY `fk_prime_school_fee_plans_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_prime_school_fee_plans_prime_school_fee1` FOREIGN KEY (`prime_school_fee_id`) REFERENCES `prime_school_fees` (`prime_school_fee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_prime_school_fee_plans_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_prime_school_fee_plans_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `prime_school_fees`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `prime_school_fees` (
  `prime_school_fee_id` int(20) NOT NULL AUTO_INCREMENT,
  `courses_offered_id` int(20) NOT NULL,
  `course_year_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  PRIMARY KEY (`prime_school_fee_id`),
  KEY `fk_prime_school_fee_courses_offered_by_schools1_idx` (`courses_offered_id`),
  KEY `fk_prime_school_fee_course_year1_idx` (`course_year_id`),
  KEY `fk_prime_school_fee_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_prime_school_fee_course_year1` FOREIGN KEY (`course_year_id`) REFERENCES `course_year` (`course_year_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_prime_school_fee_courses_offered_by_schools1` FOREIGN KEY (`courses_offered_id`) REFERENCES `courses_offered_by_schools` (`courses_offered_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_prime_school_fee_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `prime_schools`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `prime_schools` (
  `school_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_active` int(1) NOT NULL DEFAULT '1',
  `guest_school_id` int(20) NOT NULL,
  `working_hours_start_time` time DEFAULT NULL,
  `working_hours_end_time` time DEFAULT NULL,
  `number_of_working_hours` int(2) DEFAULT NULL,
  `school_doctor_name` varchar(150) DEFAULT NULL,
  `school_doctor_phone_number` varchar(50) DEFAULT NULL,
  `has_employee_chat_room` tinyint(1) DEFAULT NULL,
  `employee_chat_room` varchar(500) DEFAULT NULL,
  `first_message_employee_chat_firebase_id` varchar(500) DEFAULT NULL,
  `has_ex_student_chat_room` tinyint(1) DEFAULT NULL,
  `ex_student_chat_room` varchar(500) DEFAULT NULL,
  `first_message_ex_student_chat_firebase_id` varchar(500) DEFAULT NULL,
  `has_teacher_chat_room` tinyint(1) DEFAULT NULL,
  `teacher_chat_room` varchar(500) DEFAULT NULL,
  `first_message_teacher_chat_firebase_id` varchar(500) DEFAULT NULL,
  `has_staff_chat_room` tinyint(1) DEFAULT NULL,
  `staff_chat_room` varchar(500) DEFAULT NULL,
  `first_message_staff_chat_firebase_id` varchar(500) DEFAULT NULL,
  `ex_student_proof_title` varchar(150) DEFAULT NULL,
  `ex_student_proof_description` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT '0',
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`school_id`),
  KEY `fk_prime_schools_guest_schools1_idx` (`guest_school_id`),
  KEY `fk_prime_schools_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_prime_schools_guest_schools1` FOREIGN KEY (`guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_prime_schools_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `prime_staff`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `prime_staff` (
  `staff_id` int(20) NOT NULL AUTO_INCREMENT,
  `prime_id` int(20) NOT NULL,
  `user_sub_account_type` varchar(100) NOT NULL,
  `employee_id` int(20) DEFAULT NULL,
  `school_id` int(20) NOT NULL,
  `contacts_set` tinyint(1) DEFAULT '0',
  `staff_has_image` tinyint(1) DEFAULT NULL,
  `staff_image_link` varchar(500) DEFAULT NULL,
  `staff_abb` varchar(3) DEFAULT NULL,
  `staff_first_name` varchar(255) DEFAULT NULL,
  `staff_middle_name` varchar(255) DEFAULT NULL,
  `staff_last_name` varchar(255) DEFAULT NULL,
  `staff_email_address` varchar(255) DEFAULT NULL,
  `staff_phone_number` varchar(255) DEFAULT NULL,
  `staff_local_address` varchar(500) DEFAULT NULL,
  `staff_receive_sms_notification` tinyint(1) DEFAULT NULL,
  `staff_activate_app` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_public` tinyint(1) DEFAULT NULL,
  `staff_job_title` varchar(255) DEFAULT NULL,
  `staff_qualification` varchar(500) DEFAULT NULL,
  `staff_bio` varchar(500) DEFAULT NULL,
  `staff_since` date DEFAULT NULL,
  `medical_information_is_uploaded` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`staff_id`),
  KEY `prime_staff_employees` (`employee_id`),
  KEY `prime_staff_prime_schools` (`school_id`),
  KEY `prime_staff_prime_users` (`prime_id`),
  KEY `fk_prime_staff_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_prime_staff_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `prime_staff_employees` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`),
  CONSTRAINT `prime_staff_prime_schools` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`),
  CONSTRAINT `prime_staff_prime_users` FOREIGN KEY (`prime_id`) REFERENCES `prime_users` (`user_prime_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `prime_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `prime_students` (
  `student_id` int(20) NOT NULL AUTO_INCREMENT,
  `roll_number` int(2) DEFAULT NULL,
  `prime_id` int(20) NOT NULL,
  `user_sub_account_type` varchar(100) NOT NULL,
  `school_student_reg_id` varchar(255) NOT NULL,
  `scrapbook_is_open` tinyint(1) DEFAULT NULL,
  `school_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `student_lat` double(10,6) NOT NULL,
  `student_lan` double(10,6) NOT NULL,
  `location_tracking` tinyint(1) NOT NULL DEFAULT '0',
  `contacts_set` tinyint(1) DEFAULT '0',
  `student_sex` varchar(45) DEFAULT NULL,
  `student_has_image` tinyint(1) DEFAULT NULL,
  `student_image_link` varchar(500) DEFAULT NULL,
  `student_abb` varchar(3) DEFAULT NULL,
  `student_first_name` varchar(255) DEFAULT NULL,
  `student_middle_name` varchar(255) DEFAULT NULL,
  `student_last_name` varchar(255) DEFAULT NULL,
  `is_junior` tinyint(1) DEFAULT NULL,
  `student_email_address` varchar(255) DEFAULT NULL,
  `student_phone_number` varchar(255) DEFAULT NULL,
  `student_local_address` varchar(500) DEFAULT NULL,
  `student_receive_sms_notification` tinyint(1) DEFAULT NULL,
  `student_activate_app` tinyint(1) DEFAULT NULL,
  `can_leave_feedback` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_monitor` tinyint(1) DEFAULT NULL,
  `medical_information_is_uploaded` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_of_birth` date DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`student_id`),
  KEY `prime_students_prime_schools` (`school_id`),
  KEY `prime_students_prime_users` (`prime_id`),
  KEY `prime_students_school_class` (`school_class_id`),
  KEY `prime_students_school_div` (`school_div_id`),
  KEY `fk_prime_students_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_prime_students_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `prime_students_prime_schools` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`),
  CONSTRAINT `prime_students_prime_users` FOREIGN KEY (`prime_id`) REFERENCES `prime_users` (`user_prime_id`),
  CONSTRAINT `prime_students_school_class` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`),
  CONSTRAINT `prime_students_school_div` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `prime_teachers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `prime_teachers` (
  `teacher_id` int(20) NOT NULL AUTO_INCREMENT,
  `prime_id` int(20) NOT NULL,
  `user_sub_account_type` varchar(100) NOT NULL,
  `employee_id` int(20) DEFAULT NULL,
  `school_id` int(20) NOT NULL,
  `is_class_teacher` tinyint(1) DEFAULT '0',
  `contacts_set` tinyint(1) DEFAULT '0',
  `teacher_has_image` tinyint(1) DEFAULT NULL,
  `teacher_image_link` varchar(500) DEFAULT NULL,
  `teacher_abb` varchar(3) DEFAULT NULL,
  `teacher_first_name` varchar(255) DEFAULT NULL,
  `teacher_middle_name` varchar(255) DEFAULT NULL,
  `teacher_last_name` varchar(255) DEFAULT NULL,
  `teacher_email_address` varchar(255) DEFAULT NULL,
  `teacher_phone_number` varchar(255) DEFAULT NULL,
  `teacher_local_address` varchar(500) DEFAULT NULL,
  `teacher_receive_sms_notification` tinyint(1) DEFAULT NULL,
  `teacher_activate_app` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_public` tinyint(1) DEFAULT NULL,
  `teacher_job_title` varchar(255) DEFAULT NULL,
  `teacher_qualification` varchar(500) DEFAULT NULL,
  `teacher_bio` varchar(500) DEFAULT NULL,
  `teacher_since` date DEFAULT NULL,
  `medical_information_is_uploaded` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `total_points` int(20) DEFAULT NULL COMMENT 'Auto Set - Total points (Division Subject Teacher Number of Students * 100 + Class Teacher Number of Students * 250)',
  `remaining_points` int(20) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`teacher_id`),
  KEY `prime_teachers_employees` (`employee_id`),
  KEY `prime_teachers_prime_schools` (`school_id`),
  KEY `prime_teachers_prime_users` (`prime_id`),
  KEY `fk_prime_teachers_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_prime_teachers_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `prime_teachers_employees` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`),
  CONSTRAINT `prime_teachers_prime_schools` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`),
  CONSTRAINT `prime_teachers_prime_users` FOREIGN KEY (`prime_id`) REFERENCES `prime_users` (`user_prime_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `prime_trustee`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `prime_trustee` (
  `trustee_id` int(20) NOT NULL AUTO_INCREMENT,
  `user_prime_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `school_id` int(20) NOT NULL,
  `user_sub_account_type` varchar(100) NOT NULL,
  `trustee_has_image` tinyint(1) DEFAULT NULL,
  `trustee_image_link` varchar(500) DEFAULT NULL,
  `trustee_first_name` varchar(255) DEFAULT NULL,
  `trustee_middle_name` varchar(255) DEFAULT NULL,
  `trustee_last_name` varchar(255) DEFAULT NULL,
  `trustee_abb` varchar(3) DEFAULT NULL,
  `trustee_job_title` varchar(100) DEFAULT NULL,
  `trustee_email_address` varchar(255) DEFAULT NULL,
  `trustee_phone_number` varchar(255) DEFAULT NULL,
  `date_of_birth` date DEFAULT NULL,
  `contacts_set` tinyint(1) DEFAULT NULL,
  `trustee_app_activate` tinyint(1) DEFAULT NULL,
  `trustee_receive_sms_notification` tinyint(1) DEFAULT NULL,
  `trustee_local_address` varchar(500) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`trustee_id`),
  KEY `prime_school_admin_prime_users` (`user_prime_id`),
  KEY `fk_prime_main_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_prime_trustee_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_prime_main_prime_users10` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_prime_trustee_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `prime_school_admin_prime_users00` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `prime_users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `prime_users` (
  `user_prime_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `user_id` int(20) NOT NULL,
  `primary_account_type` varchar(50) NOT NULL,
  `default_account_type` varchar(50) NOT NULL,
  `user_abb` varchar(3) DEFAULT NULL,
  `first_name` varchar(100) NOT NULL,
  `middle_name` varchar(100) NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `sex` varchar(10) NOT NULL,
  `date_of_birth` date NOT NULL,
  `user_profile_pic_set` tinyint(1) DEFAULT '0',
  `user_home_rectangle_image_set` tinyint(1) DEFAULT '0',
  `user_home_rectangle_image` varchar(500) NOT NULL,
  `user_home_square_image` varchar(500) NOT NULL,
  `user_status` varchar(150) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT '0',
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`user_prime_id`),
  KEY `prime_users_prime_schools` (`school_id`),
  KEY `users_to_prime_users` (`user_id`),
  KEY `fk_prime_users_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_prime_users_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `prime_users_prime_schools` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`),
  CONSTRAINT `users_to_prime_users` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `quiz_database`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `quiz_database` (
  `quiz_database_id` int(20) NOT NULL AUTO_INCREMENT,
  `subject_id` int(20) NOT NULL,
  `chapter_id` int(20) NOT NULL,
  `question` varchar(250) DEFAULT NULL,
  `question_has_text` tinyint(1) DEFAULT NULL,
  `question_image_link` varchar(500) DEFAULT NULL,
  `question_has_image` tinyint(1) DEFAULT NULL,
  `number_of_options` int(2) DEFAULT NULL,
  `option_a` varchar(150) DEFAULT NULL,
  `option_a_is_answer` tinyint(1) DEFAULT NULL,
  `option_b` varchar(150) DEFAULT NULL,
  `option_b_is_answer` tinyint(1) DEFAULT NULL,
  `option_c` varchar(150) DEFAULT NULL,
  `option_c_is_answer` tinyint(1) DEFAULT NULL,
  `option_d` varchar(150) DEFAULT NULL,
  `option_d_is_answer` tinyint(1) DEFAULT NULL,
  `used_count` int(2) DEFAULT NULL,
  `correctly_answered_count` int(2) DEFAULT NULL,
  `difficulty` int(2) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_main_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`quiz_database_id`),
  KEY `quiz_database_chapters` (`chapter_id`),
  KEY `fk_quiz_database_subjects1_idx` (`subject_id`),
  KEY `fk_quiz_database_prime_main1_idx` (`created_by_main_id`),
  CONSTRAINT `fk_quiz_database_prime_main1` FOREIGN KEY (`created_by_main_id`) REFERENCES `prime_main` (`main_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_quiz_database_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `quiz_database_chapters` FOREIGN KEY (`chapter_id`) REFERENCES `chapters` (`chapter_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `quiz_overall_leaderboard`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `quiz_overall_leaderboard` (
  `quiz_overall_leaderboard_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_class_id` int(20) NOT NULL,
  `course_year_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `points` int(20) DEFAULT NULL,
  `school_rank_number_one_streak` int(2) DEFAULT NULL,
  `app_rank_number_one_streak` int(2) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_expired` tinyint(1) DEFAULT NULL,
  `last_played_rank` int(2) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_expired` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`quiz_overall_leaderboard_id`),
  KEY `fk_quiz_overall_leaderboard_school_class1_idx` (`school_class_id`),
  KEY `fk_quiz_overall_leaderboard_course_year1_idx` (`course_year_id`),
  KEY `fk_quiz_overall_leaderboard_prime_students1_idx` (`student_id`),
  CONSTRAINT `fk_quiz_overall_leaderboard_course_year1` FOREIGN KEY (`course_year_id`) REFERENCES `course_year` (`course_year_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_quiz_overall_leaderboard_prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_quiz_overall_leaderboard_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `quiz_overall_weekly_leaderboard`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `quiz_overall_weekly_leaderboard` (
  `quiz_overall_weekly_leaderboard_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_class_id` int(20) NOT NULL,
  `course_year_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `points` int(20) DEFAULT NULL,
  `year` year(4) DEFAULT NULL,
  `week` int(2) DEFAULT NULL,
  `app_rank` int(2) DEFAULT NULL,
  `school_rank` int(2) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`quiz_overall_weekly_leaderboard_id`),
  KEY `fk_quiz_overall_leaderboard_school_class1_idx` (`school_class_id`),
  KEY `fk_quiz_overall_leaderboard_course_year1_idx` (`course_year_id`),
  KEY `fk_quiz_overall_leaderboard_prime_students1_idx` (`student_id`),
  CONSTRAINT `fk_quiz_overall_leaderboard_course_year10` FOREIGN KEY (`course_year_id`) REFERENCES `course_year` (`course_year_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_quiz_overall_leaderboard_prime_students10` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_quiz_overall_leaderboard_school_class10` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `quiz_subject_leaderboard`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `quiz_subject_leaderboard` (
  `quiz_subject_leaderboard_id` int(20) NOT NULL AUTO_INCREMENT,
  `subject_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `points` int(20) DEFAULT NULL,
  `school_rank_number_one_streak` int(2) DEFAULT NULL,
  `app_rank_number_one_streak` int(2) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_expired` tinyint(1) DEFAULT NULL,
  `last_played_rank` int(2) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`quiz_subject_leaderboard_id`),
  KEY `fk_quiz_subject_leaderboard_subjects1_idx` (`subject_id`),
  KEY `fk_quiz_subject_leaderboard_prime_students1_idx` (`student_id`),
  KEY `fk_quiz_subject_leaderboard_school_class1_idx` (`school_class_id`),
  CONSTRAINT `fk_quiz_subject_leaderboard_prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_quiz_subject_leaderboard_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_quiz_subject_leaderboard_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `quiz_subject_weekly_leaderboard`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `quiz_subject_weekly_leaderboard` (
  `quiz_subject_weekly_leaderboard_id` int(20) NOT NULL AUTO_INCREMENT,
  `subject_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `points` int(20) DEFAULT NULL,
  `year` year(4) DEFAULT NULL,
  `week` int(2) DEFAULT NULL,
  `app_rank` int(2) DEFAULT NULL,
  `school_rank` int(2) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`quiz_subject_weekly_leaderboard_id`),
  KEY `fk_quiz_subject_leaderboard_subjects1_idx` (`subject_id`),
  KEY `fk_quiz_subject_leaderboard_prime_students1_idx` (`student_id`),
  KEY `fk_quiz_subject_leaderboard_school_class1_idx` (`school_class_id`),
  CONSTRAINT `fk_quiz_subject_leaderboard_prime_students10` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_quiz_subject_leaderboard_school_class10` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_quiz_subject_leaderboard_subjects10` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `request_class_teacher`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `request_class_teacher` (
  `request_class_teacher_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `class_teacher_id` int(20) DEFAULT NULL,
  `title` varchar(150) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `is_replied` tinyint(1) DEFAULT NULL,
  `is_approved` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `reply_title` varchar(255) DEFAULT NULL,
  `reply_description` text,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `is_leave_application` tinyint(1) DEFAULT '0',
  `start_date` date DEFAULT NULL,
  `end_date` date DEFAULT NULL,
  `date_replied` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`request_class_teacher_id`),
  KEY `fk_request_class_teacher_class_teacher1_idx` (`class_teacher_id`),
  KEY `fk_request_class_teacher_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_request_class_teacher_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_request_class_teacher_class_teacher1` FOREIGN KEY (`class_teacher_id`) REFERENCES `class_teacher` (`class_teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_request_class_teacher_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_request_class_teacher_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `request_hr`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `request_hr` (
  `hr_request_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `is_replied` tinyint(1) DEFAULT NULL,
  `is_approved` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `replied_by_hr_id` int(20) DEFAULT NULL,
  `reply_title` varchar(255) DEFAULT NULL,
  `reply_description` text,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_replied` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`hr_request_id`),
  KEY `fk_request_principal_prime_schools1_idx` (`school_id`),
  KEY `fk_request_principal_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_request_hr_hr1_idx` (`replied_by_hr_id`),
  CONSTRAINT `fk_request_hr_hr1` FOREIGN KEY (`replied_by_hr_id`) REFERENCES `hr` (`hr_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_request_principal_prime_schools10` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_request_principal_prime_users10` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `request_hr_leave_application`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `request_hr_leave_application` (
  `hr_request_leave_application_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `start_date` date DEFAULT NULL,
  `end_date` date DEFAULT NULL,
  `is_replied` tinyint(1) DEFAULT NULL,
  `is_approved` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `replied_by_hr_id` int(20) DEFAULT NULL,
  `reply_title` varchar(255) DEFAULT NULL,
  `reply_description` text,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_replied` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`hr_request_leave_application_id`),
  KEY `fk_request_principal_prime_schools1_idx` (`school_id`),
  KEY `fk_request_principal_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_request_hr_hr1_idx` (`replied_by_hr_id`),
  CONSTRAINT `fk_request_hr_hr10` FOREIGN KEY (`replied_by_hr_id`) REFERENCES `hr` (`hr_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_request_principal_prime_schools100` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_request_principal_prime_users100` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `request_principal`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `request_principal` (
  `request_principal_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `is_replied` tinyint(1) DEFAULT NULL,
  `is_approved` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `replied_by_principal_id` int(20) DEFAULT NULL,
  `reply_title` varchar(255) DEFAULT NULL,
  `reply_description` text,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_replied` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`request_principal_id`),
  KEY `fk_request_principal_prime_schools1_idx` (`school_id`),
  KEY `fk_request_principal_prime_principals1_idx` (`replied_by_principal_id`),
  KEY `fk_request_principal_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_request_principal_prime_principals1` FOREIGN KEY (`replied_by_principal_id`) REFERENCES `prime_principals` (`principal_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_request_principal_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_request_principal_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `request_supervisor`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `request_supervisor` (
  `request_supervisor_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `is_replied` tinyint(1) DEFAULT NULL,
  `is_approved` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `reply_title` varchar(255) DEFAULT NULL,
  `reply_description` text,
  `supervisor_employee_id` int(20) NOT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_replied` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`request_supervisor_id`),
  KEY `fk_request_principal_prime_schools1_idx` (`school_id`),
  KEY `fk_request_principal_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_request_supervisor_employees1_idx` (`supervisor_employee_id`),
  CONSTRAINT `fk_request_principal_prime_schools11` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_request_principal_prime_users11` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `review`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `review` (
  `review_id` int(11) NOT NULL AUTO_INCREMENT,
  `chapter_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `question_text` text,
  `question_has_text` tinyint(1) DEFAULT NULL,
  `answer_text` text,
  `answer_has_text` tinyint(1) DEFAULT NULL,
  `question_has_image` tinyint(1) DEFAULT NULL,
  `question_image_link` varchar(500) DEFAULT NULL,
  `answer_has_image` tinyint(1) DEFAULT NULL,
  `answer_image_link` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `fav_count` int(20) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`review_id`),
  KEY `review_chapters` (`chapter_id`),
  KEY `fk_review_subjects1_idx` (`subject_id`),
  KEY `fk_review_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_review_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_review_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `review_chapters` FOREIGN KEY (`chapter_id`) REFERENCES `chapters` (`chapter_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `review_favorites`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `review_favorites` (
  `review_favorite_id` int(20) NOT NULL AUTO_INCREMENT,
  `review_id` int(20) NOT NULL,
  `chapter_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_sub_account_type` int(20) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`review_favorite_id`),
  KEY `review_favorites_prime_users` (`user_prime_id`),
  KEY `review_favorites_review` (`review_id`),
  KEY `fk_review_favorites_chapters1_idx` (`chapter_id`),
  KEY `fk_review_favorites_subjects1_idx` (`subject_id`),
  CONSTRAINT `fk_review_favorites_chapters1` FOREIGN KEY (`chapter_id`) REFERENCES `chapters` (`chapter_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_review_favorites_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `review_favorites_prime_users` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`),
  CONSTRAINT `review_favorites_review` FOREIGN KEY (`review_id`) REFERENCES `review` (`review_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `salary`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `salary` (
  `salary_id` int(20) NOT NULL AUTO_INCREMENT,
  `salary_month_id` int(20) NOT NULL,
  `employee_id` int(20) NOT NULL,
  `earnings` double(15,2) NOT NULL,
  `deducations` double(15,2) NOT NULL,
  `total_salary` double(15,2) NOT NULL,
  `salary_released` tinyint(1) NOT NULL DEFAULT '1',
  `date_created` datetime(6) NOT NULL,
  `date_modified` datetime(6) NOT NULL,
  PRIMARY KEY (`salary_id`),
  KEY `salary_employees` (`employee_id`),
  KEY `fk_salary_salary_month1_idx` (`salary_month_id`),
  CONSTRAINT `fk_salary_salary_month1` FOREIGN KEY (`salary_month_id`) REFERENCES `salary_month` (`salary_month_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `salary_employees` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`employee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `salary_deductions`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `salary_deductions` (
  `salary_deduction_id` int(20) NOT NULL AUTO_INCREMENT,
  `salary_id` int(20) NOT NULL,
  `number_of_deductions_components` int(1) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`salary_deduction_id`),
  KEY `salary_deductions_salary` (`salary_id`),
  CONSTRAINT `salary_deductions_salary` FOREIGN KEY (`salary_id`) REFERENCES `salary` (`salary_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `salary_earnings`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `salary_earnings` (
  `salary_earning_id` int(20) NOT NULL AUTO_INCREMENT,
  `salary_id` int(20) NOT NULL,
  `number_of_earnings_components` int(11) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`salary_earning_id`),
  KEY `salary_earnings_salary` (`salary_id`),
  CONSTRAINT `salary_earnings_salary` FOREIGN KEY (`salary_id`) REFERENCES `salary` (`salary_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `salary_month`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `salary_month` (
  `salary_month_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `for_the_month_of` datetime(6) DEFAULT NULL,
  `is_uploaded` tinyint(1) DEFAULT NULL,
  `is_released` tinyint(1) DEFAULT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_account_type` varchar(45) DEFAULT NULL,
  `date_salary_released` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`salary_month_id`),
  KEY `fk_salary_month_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_salary_month_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `scapbook_users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `scapbook_users` (
  `scapbook_user_id` int(20) NOT NULL AUTO_INCREMENT,
  `scrapbook_id` int(20) NOT NULL,
  `has_liked` tinyint(1) DEFAULT NULL,
  `is_mute` tinyint(1) DEFAULT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`scapbook_user_id`),
  KEY `fk_scapbook_users_prime_users1_idx` (`user_prime_id`),
  KEY `fk_scapbook_users_scrapbook1_idx` (`scrapbook_id`),
  CONSTRAINT `fk_scapbook_users_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_scapbook_users_scrapbook1` FOREIGN KEY (`scrapbook_id`) REFERENCES `scrapbook` (`scrapbook_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `school_bus`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `school_bus` (
  `school_bus_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `bus_name` varchar(50) DEFAULT NULL COMMENT 'This will be given to students for reference',
  `bus_has_image` int(2) DEFAULT NULL,
  `bus_image_link` varchar(500) DEFAULT NULL,
  `bus_abb` varchar(3) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_operational` tinyint(1) DEFAULT NULL,
  `has_driver` tinyint(1) DEFAULT NULL,
  `capacity` int(2) DEFAULT NULL,
  `use_bus_driver_location` tinyint(1) DEFAULT NULL,
  `manufacture_name` varchar(50) DEFAULT NULL,
  `model_name` varchar(50) DEFAULT NULL,
  `lat` double(10,6) DEFAULT NULL,
  `lan` double(10,6) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_of_manufacture` date DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`school_bus_id`),
  KEY `fk_school_bus_prime_schools1_idx` (`school_id`),
  KEY `fk_school_bus_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_school_bus_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_school_bus_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `school_bus_drivers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `school_bus_drivers` (
  `school_bus_driver_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `school_bus_id` int(20) NOT NULL,
  `staff_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`school_bus_driver_id`),
  KEY `fk_school_bus_drivers_prime_schools1_idx` (`school_id`),
  KEY `fk_school_bus_drivers_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_school_bus_drivers_school_bus1_idx` (`school_bus_id`),
  KEY `fk_school_bus_drivers_prime_staff1_idx` (`staff_id`),
  CONSTRAINT `fk_school_bus_drivers_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_school_bus_drivers_prime_staff1` FOREIGN KEY (`staff_id`) REFERENCES `prime_staff` (`staff_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_school_bus_drivers_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_school_bus_drivers_school_bus1` FOREIGN KEY (`school_bus_id`) REFERENCES `school_bus` (`school_bus_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `school_bus_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `school_bus_students` (
  `school_bus_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_bus_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`school_bus_student_id`),
  KEY `fk_school_bus_students_prime_schools1_idx` (`school_id`),
  KEY `fk_school_bus_students_prime_students1_idx` (`student_id`),
  KEY `fk_school_bus_students_school_bus1_idx` (`school_bus_id`),
  CONSTRAINT `fk_school_bus_students_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_school_bus_students_prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_school_bus_students_school_bus1` FOREIGN KEY (`school_bus_id`) REFERENCES `school_bus` (`school_bus_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `school_class`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `school_class` (
  `school_class_id` int(20) NOT NULL AUTO_INCREMENT,
  `course_year_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `class_name` varchar(255) DEFAULT NULL,
  `class_description` varchar(500) DEFAULT NULL,
  `academic_year_start` date NOT NULL,
  `academic_year_end` date NOT NULL,
  `has_student_chat_room` tinyint(1) DEFAULT NULL,
  `student_chat_room` varchar(500) NOT NULL,
  `has_guardian_chat_room` tinyint(1) DEFAULT NULL,
  `guardian_chat_room` varchar(500) NOT NULL,
  `chat_has_time_limit` tinyint(1) DEFAULT NULL,
  `chat_time_start` time DEFAULT NULL,
  `chat_time_end` time DEFAULT NULL,
  `class_abb` varchar(3) DEFAULT NULL,
  `class_image_link` varchar(500) DEFAULT NULL,
  `class_has_image` tinyint(1) DEFAULT NULL,
  `is_class_expired` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `first_message_student_chat_firebase_id` varchar(500) DEFAULT NULL,
  `first_message_guardian_chat_firebase_id` varchar(500) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`school_class_id`),
  KEY `school_class_course_year` (`course_year_id`),
  KEY `school_class_prime_schools` (`school_id`),
  KEY `fk_school_class_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_school_class_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `school_class_course_year` FOREIGN KEY (`course_year_id`) REFERENCES `course_year` (`course_year_id`),
  CONSTRAINT `school_class_prime_schools` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `school_class_teachers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `school_class_teachers` (
  `school_class_teacher_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `teacher_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`school_class_teacher_id`),
  KEY `school_class_teachers_prime_teachers` (`teacher_id`),
  KEY `school_class_teachers_school_class` (`school_class_id`),
  KEY `fk_school_class_teachers_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_school_class_teachers_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `school_class_teachers_prime_teachers` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`),
  CONSTRAINT `school_class_teachers_school_class` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `school_div`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `school_div` (
  `school_div_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `auto_attendance` tinyint(1) NOT NULL,
  `has_student_chat_room` tinyint(1) DEFAULT NULL,
  `student_chat_room` varchar(500) NOT NULL,
  `first_message_student_chat_firebase_id` varchar(500) DEFAULT NULL,
  `has_guardian_chat_room` tinyint(1) DEFAULT NULL,
  `guardian_chat_room` varchar(500) NOT NULL,
  `first_message_guardian_chat_firebase_id` varchar(500) DEFAULT NULL,
  `div_name` varchar(255) DEFAULT NULL,
  `div_description` varchar(500) DEFAULT NULL,
  `div_abb` varchar(3) DEFAULT NULL,
  `div_image_link` varchar(500) DEFAULT NULL,
  `div_has_image` tinyint(1) DEFAULT NULL,
  `track_student_location_during_school_hours` tinyint(1) DEFAULT NULL,
  `has_lecture_attendance` tinyint(1) DEFAULT NULL,
  `class_teacher_selected` tinyint(1) DEFAULT NULL,
  `division_monitor_selected` tinyint(1) DEFAULT NULL,
  `division_monitors_can_review_news` tinyint(1) DEFAULT NULL,
  `send_daily_timetable_notification_before_hours` int(2) DEFAULT NULL,
  `roll_numbers_based_on_last_name` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`school_div_id`),
  KEY `school_div_school_class` (`school_class_id`),
  KEY `fk_school_div_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_school_div_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_school_div_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_school_div_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `school_div_school_class` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `school_div_teachers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `school_div_teachers` (
  `school_div_teacher_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `teacher_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`school_div_teacher_id`),
  KEY `school_div_teachers_prime_teachers` (`teacher_id`),
  KEY `school_div_teachers_school_div` (`school_div_id`),
  KEY `fk_school_div_teachers_subjects1_idx` (`subject_id`),
  KEY `fk_school_div_teachers_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_school_div_teachers_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_school_div_teachers_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `school_div_teachers_prime_teachers` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`),
  CONSTRAINT `school_div_teachers_school_div` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `scrap_book_created_by`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `scrap_book_created_by` (
  `scrap_book_created_by_id` int(20) NOT NULL AUTO_INCREMENT,
  `scrapbook_id` int(20) NOT NULL,
  `user_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`scrap_book_created_by_id`),
  KEY `fk_scrap_book_created_by_scrapbook1_idx` (`scrapbook_id`),
  CONSTRAINT `fk_scrap_book_created_by_scrapbook1` FOREIGN KEY (`scrapbook_id`) REFERENCES `scrapbook` (`scrapbook_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `scrapbook`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `scrapbook` (
  `scrapbook_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `has_image` varchar(45) DEFAULT NULL,
  `image_link` varchar(45) DEFAULT NULL,
  `message` varchar(45) DEFAULT NULL,
  `is_deleted` varchar(45) DEFAULT NULL,
  `is_approved` tinyint(1) DEFAULT NULL,
  `type` varchar(45) DEFAULT NULL,
  `for_year` year(4) DEFAULT NULL,
  `likes_count` int(2) DEFAULT NULL,
  `comments_count` int(2) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`scrapbook_id`),
  KEY `fk_scrapbook_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_scrapbook_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `scrapbook_comments`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `scrapbook_comments` (
  `scrapbook_comment_id` int(20) NOT NULL AUTO_INCREMENT,
  `scapbook_user_id` int(20) NOT NULL,
  `message` text,
  `message_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`scrapbook_comment_id`),
  KEY `fk_scrapbook_comments_scapbook_users1_idx` (`scapbook_user_id`),
  CONSTRAINT `fk_scrapbook_comments_scapbook_users1` FOREIGN KEY (`scapbook_user_id`) REFERENCES `scapbook_users` (`scapbook_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `scrapbook_created_by_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `scrapbook_created_by_students` (
  `scrapbook_created_by_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `scrap_book_created_by_id` int(20) NOT NULL,
  PRIMARY KEY (`scrapbook_created_by_student_id`),
  KEY `fk_scrapbook_created_by_students_scrap_book_created_by1_idx` (`scrap_book_created_by_id`),
  CONSTRAINT `fk_scrapbook_created_by_students_scrap_book_created_by1` FOREIGN KEY (`scrap_book_created_by_id`) REFERENCES `scrap_book_created_by` (`scrap_book_created_by_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `scrapbook_created_by_teachers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `scrapbook_created_by_teachers` (
  `scrapbook_created_by_teacher_id` int(20) NOT NULL AUTO_INCREMENT,
  `scrap_book_created_by_id` int(20) NOT NULL,
  PRIMARY KEY (`scrapbook_created_by_teacher_id`),
  KEY `fk_scrapbook_created_by_teachers_scrap_book_created_by1_idx` (`scrap_book_created_by_id`),
  CONSTRAINT `fk_scrapbook_created_by_teachers_scrap_book_created_by1` FOREIGN KEY (`scrap_book_created_by_id`) REFERENCES `scrap_book_created_by` (`scrap_book_created_by_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `scrapbook_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `scrapbook_students` (
  `scrapbook_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `student_id` int(20) NOT NULL,
  `scrapbook_id` int(20) NOT NULL,
  PRIMARY KEY (`scrapbook_student_id`),
  KEY `fk_scrapbook_students_prime_students1_idx` (`student_id`),
  KEY `fk_scrapbook_students_scrapbook1_idx` (`scrapbook_id`),
  CONSTRAINT `fk_scrapbook_students_prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_scrapbook_students_scrapbook1` FOREIGN KEY (`scrapbook_id`) REFERENCES `scrapbook` (`scrapbook_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `scrapbook_teachers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `scrapbook_teachers` (
  `scrapbook_teacher_id` int(20) NOT NULL AUTO_INCREMENT,
  `teacher_id` int(20) NOT NULL,
  `scrapbook_id` int(20) NOT NULL,
  PRIMARY KEY (`scrapbook_teacher_id`),
  KEY `fk_scrapbook_teachers_prime_teachers1_idx` (`teacher_id`),
  KEY `fk_scrapbook_teachers_scrapbook1_idx` (`scrapbook_id`),
  CONSTRAINT `fk_scrapbook_teachers_prime_teachers1` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_scrapbook_teachers_scrapbook1` FOREIGN KEY (`scrapbook_id`) REFERENCES `scrapbook` (`scrapbook_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `session`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `session` (
  `session_id` int(20) NOT NULL AUTO_INCREMENT,
  `session_chat_message_count` int(2) DEFAULT NULL,
  `session_date` date DEFAULT NULL COMMENT 'Auto added when session is created - Date - TODAYS SESSION',
  `session_number` int(2) NOT NULL COMMENT 'auto incremented when session was auto created',
  `title` varchar(255) DEFAULT NULL,
  `description` text,
  `school_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `chapter_id` int(20) DEFAULT NULL,
  `teacher_id` int(20) NOT NULL,
  `timetable_daily_id` int(20) NOT NULL,
  `last_message` text,
  `is_closed` tinyint(1) DEFAULT '0' COMMENT 'Auto closed when day is over\nUsers cant add chat messages when this is closed',
  `session_created` tinyint(1) DEFAULT NULL COMMENT 'Is true when teacher creates ( modifies ) session',
  `activate_session_chat` tinyint(1) DEFAULT NULL,
  `session_chat_room` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`session_id`),
  KEY `session_chapters` (`chapter_id`),
  KEY `session_prime_teachers` (`teacher_id`),
  KEY `session_subjects` (`subject_id`),
  KEY `fk_session_timetable_daily1_idx` (`timetable_daily_id`),
  KEY `fk_session_school_div1_idx` (`school_div_id`),
  KEY `fk_session_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_session_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_session_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_session_timetable_daily1` FOREIGN KEY (`timetable_daily_id`) REFERENCES `timetable_daily` (`timetable_daily_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `session_chapters` FOREIGN KEY (`chapter_id`) REFERENCES `chapters` (`chapter_id`),
  CONSTRAINT `session_prime_teachers` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`),
  CONSTRAINT `session_subjects` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `session_chat_messages`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `session_chat_messages` (
  `session_chat_message_id` int(20) NOT NULL AUTO_INCREMENT,
  `session_chat_user_id` int(20) NOT NULL,
  `firebase_message_id` varchar(250) DEFAULT NULL,
  `message` text,
  `message_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`session_chat_message_id`),
  KEY `fk_session_messages_session_chat_users1_idx` (`session_chat_user_id`),
  CONSTRAINT `fk_session_messages_session_chat_users1` FOREIGN KEY (`session_chat_user_id`) REFERENCES `session_chat_users` (`session_chat_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `session_chat_users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `session_chat_users` (
  `session_chat_user_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `session_id` int(20) NOT NULL,
  `mute_by_user` tinyint(1) DEFAULT '0',
  `is_creator` tinyint(1) DEFAULT NULL,
  `message_read_count` int(20) DEFAULT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`session_chat_user_id`),
  KEY `fk_feedback_chat_users_prime_users1_idx` (`user_prime_id`),
  KEY `fk_feedback_chat_users_prime_schools1_idx` (`school_id`),
  KEY `fk_session_chat_users_session1_idx` (`session_id`),
  CONSTRAINT `fk_feedback_chat_users_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_feedback_chat_users_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_session_chat_users_session1` FOREIGN KEY (`session_id`) REFERENCES `session` (`session_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `settings_ex_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `settings_ex_students` (
  `setting_id` int(20) NOT NULL AUTO_INCREMENT,
  `ex_student_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `type` varchar(100) DEFAULT NULL,
  `type_id` varchar(150) DEFAULT NULL,
  `is_on` tinyint(1) DEFAULT '1',
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`setting_id`),
  KEY `fk_settings_ex_students_prime_ex_students1_idx` (`ex_student_id`),
  CONSTRAINT `fk_settings_ex_students_prime_ex_students1` FOREIGN KEY (`ex_student_id`) REFERENCES `prime_ex_students` (`ex_student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `settings_guardians`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `settings_guardians` (
  `setting_id` int(20) NOT NULL AUTO_INCREMENT,
  `guardian_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `type` varchar(100) DEFAULT NULL,
  `type_id` varchar(150) DEFAULT NULL,
  `is_on` tinyint(1) DEFAULT '1',
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`setting_id`),
  KEY `fk_settings_guardians_prime_guardians1_idx` (`guardian_id`),
  CONSTRAINT `fk_settings_guardians_prime_guardians1` FOREIGN KEY (`guardian_id`) REFERENCES `prime_guardians` (`guardian_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `settings_guests`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `settings_guests` (
  `setting_id` int(20) NOT NULL AUTO_INCREMENT,
  `user_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `type` varchar(100) DEFAULT NULL,
  `type_id` varchar(150) DEFAULT NULL,
  `is_on` tinyint(1) DEFAULT '1',
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`setting_id`),
  KEY `fk_settings_guests_users1_idx` (`user_id`),
  CONSTRAINT `fk_settings_guests_users1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `settings_main`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `settings_main` (
  `setting_id` int(20) NOT NULL AUTO_INCREMENT,
  `main_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `type` varchar(100) DEFAULT NULL,
  `type_id` varchar(150) DEFAULT NULL,
  `is_on` tinyint(1) DEFAULT '1',
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`setting_id`),
  KEY `fk_settings_main_prime_main1_idx` (`main_id`),
  CONSTRAINT `fk_settings_main_prime_main1` FOREIGN KEY (`main_id`) REFERENCES `prime_main` (`main_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `settings_principals`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `settings_principals` (
  `setting_id` int(20) NOT NULL AUTO_INCREMENT,
  `principal_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `type` varchar(100) DEFAULT NULL,
  `type_id` varchar(150) DEFAULT NULL,
  `is_on` tinyint(1) DEFAULT '1',
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`setting_id`),
  KEY `fk_settings_principals_prime_principals1_idx` (`principal_id`),
  CONSTRAINT `fk_settings_principals_prime_principals1` FOREIGN KEY (`principal_id`) REFERENCES `prime_principals` (`principal_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `settings_school_admins`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `settings_school_admins` (
  `setting_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_admin_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `type` varchar(100) DEFAULT NULL,
  `type_id` varchar(150) DEFAULT NULL,
  `is_on` tinyint(1) DEFAULT '1',
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`setting_id`),
  KEY `fk_settings_school_admin_prime_school_admin1_idx` (`school_admin_id`),
  CONSTRAINT `fk_settings_school_admin_prime_school_admin1` FOREIGN KEY (`school_admin_id`) REFERENCES `prime_school_admin` (`school_admin_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `settings_staff`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `settings_staff` (
  `setting_id` int(20) NOT NULL AUTO_INCREMENT,
  `staff_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `type` varchar(100) DEFAULT NULL,
  `type_id` varchar(150) DEFAULT NULL,
  `is_on` tinyint(1) DEFAULT '1',
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`setting_id`),
  KEY `fk_settings_staff_prime_staff1_idx` (`staff_id`),
  CONSTRAINT `fk_settings_staff_prime_staff1` FOREIGN KEY (`staff_id`) REFERENCES `prime_staff` (`staff_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `settings_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `settings_students` (
  `setting_id` int(20) NOT NULL AUTO_INCREMENT,
  `student_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `type` varchar(100) DEFAULT NULL COMMENT 'Header Title - Achievements , Feedback , Library , etc',
  `type_id` varchar(150) DEFAULT NULL,
  `is_on` tinyint(1) DEFAULT '1',
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`setting_id`),
  KEY `fk_settings_students_prime_students1_idx` (`student_id`),
  CONSTRAINT `fk_settings_students_prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `settings_teachers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `settings_teachers` (
  `setting_id` int(20) NOT NULL AUTO_INCREMENT,
  `teacher_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `type` varchar(100) DEFAULT NULL,
  `type_id` varchar(150) DEFAULT NULL,
  `is_on` tinyint(1) DEFAULT '1',
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`setting_id`),
  KEY `fk_settings_teachers_prime_teachers1_idx` (`teacher_id`),
  CONSTRAINT `fk_settings_teachers_prime_teachers1` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `settings_trustees`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `settings_trustees` (
  `setting_id` int(20) NOT NULL AUTO_INCREMENT,
  `trustee_id` int(20) NOT NULL,
  `title` varchar(150) DEFAULT NULL,
  `type` varchar(100) DEFAULT NULL,
  `type_id` varchar(150) DEFAULT NULL,
  `is_on` tinyint(1) DEFAULT '1',
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`setting_id`),
  KEY `fk_settings_trustees_prime_trustee1_idx` (`trustee_id`),
  CONSTRAINT `fk_settings_trustees_prime_trustee1` FOREIGN KEY (`trustee_id`) REFERENCES `prime_trustee` (`trustee_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `sms_counter`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `sms_counter` (
  `sms_counter_id` int(11) NOT NULL AUTO_INCREMENT,
  `notifications_primary_id` int(20) NOT NULL,
  `sms_text` varchar(500) DEFAULT NULL,
  `user_id` int(20) NOT NULL,
  `is_prime` tinyint(1) DEFAULT NULL,
  `sent` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`sms_counter_id`),
  KEY `fk_sms_counter_users1_idx` (`user_id`),
  KEY `fk_sms_counter_notifications_primary1_idx` (`notifications_primary_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `stream`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `stream` (
  `stream_id` int(20) NOT NULL AUTO_INCREMENT COMMENT 'K12, Engineering, MBA etc',
  `stream_title` varchar(100) NOT NULL,
  `stream_abbreviation` varchar(10) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `stream_has_image` tinyint(1) DEFAULT NULL,
  `stream_image_link` varchar(500) DEFAULT NULL,
  `stream_description` varchar(500) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`stream_id`),
  KEY `fk_stream_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_stream_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='K12, Engineering, MBA etc';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `stream_schools`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `stream_schools` (
  `stream_schools_id` int(20) NOT NULL AUTO_INCREMENT COMMENT 'Engineering - Atharva \nMBA - Atharva',
  `stream_id` int(20) NOT NULL,
  `guest_school_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`stream_schools_id`),
  KEY `stream_schools_stream` (`stream_id`),
  KEY `fk_stream_schools_guest_schools1_idx` (`guest_school_id`),
  KEY `fk_stream_schools_prime_users1_idx` (`created_by_user_prime_id`),
  CONSTRAINT `fk_stream_schools_guest_schools1` FOREIGN KEY (`guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_stream_schools_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `stream_schools_stream` FOREIGN KEY (`stream_id`) REFERENCES `stream` (`stream_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Engineering - Atharva \nMBA - Atharva';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `subject_course_sem`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `subject_course_sem` (
  `subject_course_sem_id` int(20) NOT NULL AUTO_INCREMENT,
  `subject_id` int(20) NOT NULL,
  `course_sem_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`subject_course_sem_id`),
  KEY `fk_subject_course_sem_subjects1_idx` (`subject_id`),
  KEY `fk_subject_course_sem_course_sem1_idx` (`course_sem_id`),
  CONSTRAINT `fk_subject_course_sem_course_sem1` FOREIGN KEY (`course_sem_id`) REFERENCES `course_sem` (`course_sem_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subject_course_sem_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `subject_course_unit`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `subject_course_unit` (
  `subject_course_unit_id` int(20) NOT NULL AUTO_INCREMENT,
  `subject_id` int(20) NOT NULL,
  `course_unit_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`subject_course_unit_id`),
  KEY `fk_subject_course_unit_subjects1_idx` (`subject_id`),
  KEY `fk_subject_course_unit_course_unit1_idx` (`course_unit_id`),
  CONSTRAINT `fk_subject_course_unit_course_unit1` FOREIGN KEY (`course_unit_id`) REFERENCES `course_unit` (`course_unit_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subject_course_unit_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `subject_students`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `subject_students` (
  `subject_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `subject_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `school_class_id` int(20) NOT NULL,
  `student_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_deleted_by_student` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`subject_student_id`),
  KEY `fk_subject_students_subjects1_idx` (`subject_id`),
  KEY `fk_subject_students_prime_students1_idx` (`student_id`),
  KEY `fk_subject_students_prime_schools1_idx` (`school_id`),
  KEY `fk_subject_students_school_div1_idx` (`school_div_id`),
  KEY `fk_subject_students_school_class1_idx` (`school_class_id`),
  CONSTRAINT `fk_subject_students_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subject_students_prime_students1` FOREIGN KEY (`student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subject_students_school_class1` FOREIGN KEY (`school_class_id`) REFERENCES `school_class` (`school_class_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subject_students_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subject_students_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `subject_teachers`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `subject_teachers` (
  `subject_teacher_id` int(20) NOT NULL AUTO_INCREMENT,
  `teacher_id` int(20) NOT NULL,
  `school_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`subject_teacher_id`),
  KEY `fk_subject_teachers_prime_teachers1_idx` (`teacher_id`),
  KEY `fk_subject_teachers_subjects1_idx` (`subject_id`),
  KEY `fk_subject_teachers_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_subject_teachers_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subject_teachers_prime_teachers1` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subject_teachers_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `subjects`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `subjects` (
  `subject_id` int(20) NOT NULL AUTO_INCREMENT,
  `is_optional` tinyint(1) DEFAULT NULL,
  `subject_title` varchar(255) NOT NULL,
  `subject_abb` varchar(3) NOT NULL,
  `subject_description` text NOT NULL,
  `course_id` int(20) NOT NULL,
  `course_year_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `has_course_sem` tinyint(1) DEFAULT NULL,
  `has_course_unit` tinyint(1) DEFAULT NULL,
  `quiz_difficulty_gradient` int(2) DEFAULT NULL COMMENT 'Intialize to 925',
  `subject_has_image` tinyint(1) DEFAULT NULL,
  `subject_image_link` varchar(500) DEFAULT NULL,
  `aayaa_exam_average` double DEFAULT NULL,
  `aayaa_exam_high` double DEFAULT NULL,
  `aayaa_exam_low` double DEFAULT NULL,
  `date_created` datetime(6) NOT NULL,
  `date_modified` datetime(6) NOT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  PRIMARY KEY (`subject_id`),
  KEY `subjects_course_year` (`course_year_id`),
  KEY `fk_subjects_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_subjects_courses1_idx` (`course_id`),
  CONSTRAINT `fk_subjects_courses1` FOREIGN KEY (`course_id`) REFERENCES `courses` (`course_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subjects_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `subjects_course_year` FOREIGN KEY (`course_year_id`) REFERENCES `course_year` (`course_year_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `subscription_bill_paid`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `subscription_bill_paid` (
  `subscription_bill_paid_id` int(20) NOT NULL AUTO_INCREMENT,
  `subscription_bill_id` int(20) NOT NULL,
  `collected_by_user_prime_id` int(20) NOT NULL,
  `collected_by_user_account_id` int(20) DEFAULT NULL,
  `collected_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `collected_method` varchar(255) DEFAULT NULL,
  `collected_method_details` text,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_paid` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`subscription_bill_paid_id`),
  KEY `fk_subscription_bill_paid_subscription_bills1_idx` (`subscription_bill_id`),
  KEY `fk_subscription_bill_paid_prime_users1_idx` (`collected_by_user_prime_id`),
  CONSTRAINT `fk_subscription_bill_paid_prime_users1` FOREIGN KEY (`collected_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subscription_bill_paid_subscription_bills1` FOREIGN KEY (`subscription_bill_id`) REFERENCES `subscription_bills` (`subscription_bill_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `subscription_bills`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `subscription_bills` (
  `subscription_bill_id` int(20) NOT NULL AUTO_INCREMENT,
  `bill_title` varchar(150) DEFAULT NULL,
  `billed_subscription_plan_id` int(20) NOT NULL,
  `subscription_client_id` int(20) NOT NULL,
  `pre_paid_number_of_students` int(20) DEFAULT NULL,
  `charge_for_active_students` double(15,2) DEFAULT NULL,
  `charge_for_sms_sent` double(15,2) DEFAULT NULL,
  `total_bill_pre_tax` double(15,2) DEFAULT NULL,
  `taxed_amount` double(15,2) DEFAULT NULL,
  `total_bill_post_tax` double(15,2) DEFAULT NULL,
  `number_of_plan_days_left` int(10) DEFAULT NULL,
  `number_of_grace_days_left` int(10) DEFAULT NULL,
  `is_paid` tinyint(1) DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `is_overdue` tinyint(1) DEFAULT NULL,
  `is_on_grace` tinyint(1) DEFAULT NULL,
  `is_bill_final` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_of_commencement` datetime(6) DEFAULT NULL,
  `date_of_expiry` datetime(6) DEFAULT NULL,
  `date_of_grace_expiry` datetime(6) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`subscription_bill_id`),
  KEY `fk_subscription_bills_subscription_plans1_idx` (`billed_subscription_plan_id`),
  KEY `fk_subscription_bills_subscription_clients1_idx` (`subscription_client_id`),
  CONSTRAINT `fk_subscription_bills_subscription_clients1` FOREIGN KEY (`subscription_client_id`) REFERENCES `subscription_clients` (`subscription_client_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subscription_bills_subscription_plans1` FOREIGN KEY (`billed_subscription_plan_id`) REFERENCES `subscription_plans` (`subscription_plan_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `subscription_clients`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `subscription_clients` (
  `subscription_client_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `is_active` tinyint(1) DEFAULT NULL,
  `current_subscription_plan_id` int(20) NOT NULL,
  `running_subscription_bill_id` int(20) DEFAULT '0',
  `has_employee_performance_reviews` tinyint(1) DEFAULT NULL,
  `track_employee_location_during_working_hours` tinyint(1) DEFAULT NULL,
  `employee_review_show` tinyint(1) DEFAULT NULL,
  `employee_review_show_scores` tinyint(1) DEFAULT NULL,
  `employee_review_interval` int(2) DEFAULT NULL,
  `has_school_bus_service` tinyint(1) DEFAULT NULL,
  `auto_confirm_employee_location_attendance` tinyint(1) DEFAULT NULL,
  `auto_confirm_student_location_attendance` tinyint(1) DEFAULT NULL,
  `reference_contact_name` varchar(150) DEFAULT NULL,
  `reference_contact_phone_number` varchar(45) DEFAULT NULL,
  `reference_contact_email` varchar(45) DEFAULT NULL,
  `reason_for_deactivation` varchar(500) DEFAULT NULL,
  `main_school_admin_id` int(20) NOT NULL,
  `handler_main_id` int(20) NOT NULL,
  `created_by_main_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_activated` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`subscription_client_id`),
  KEY `fk_subscription_clients_prime_schools1_idx` (`school_id`),
  KEY `fk_subscription_clients_subscription_plans1_idx` (`current_subscription_plan_id`),
  KEY `fk_subscription_clients_prime_school_admin1_idx` (`main_school_admin_id`),
  KEY `fk_subscription_clients_prime_main1_idx` (`handler_main_id`),
  KEY `fk_subscription_clients_prime_main2_idx` (`created_by_main_id`),
  CONSTRAINT `fk_subscription_clients_prime_main1` FOREIGN KEY (`handler_main_id`) REFERENCES `prime_main` (`main_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subscription_clients_prime_main2` FOREIGN KEY (`created_by_main_id`) REFERENCES `prime_main` (`main_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subscription_clients_prime_school_admin1` FOREIGN KEY (`main_school_admin_id`) REFERENCES `prime_school_admin` (`school_admin_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subscription_clients_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subscription_clients_subscription_plans1` FOREIGN KEY (`current_subscription_plan_id`) REFERENCES `subscription_plans` (`subscription_plan_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `subscription_firebase_notification_counter`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `subscription_firebase_notification_counter` (
  `subscription_firebase_notification_counter_id` int(20) NOT NULL AUTO_INCREMENT,
  `notifications_primary_id` int(20) NOT NULL,
  `subscription_client_id` int(20) NOT NULL,
  `notification_text` varchar(500) DEFAULT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`subscription_firebase_notification_counter_id`),
  KEY `fk_subscription_firebase_notification_counter_subscription__idx` (`subscription_client_id`),
  KEY `fk_subscription_firebase_notification_counter_prime_users1_idx` (`user_prime_id`),
  KEY `fk_subscription_firebase_notification_counter_notifications_idx` (`notifications_primary_id`),
  CONSTRAINT `fk_subscription_firebase_notification_counter_notifications_p1` FOREIGN KEY (`notifications_primary_id`) REFERENCES `notifications_primary` (`notifications_primary_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subscription_firebase_notification_counter_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subscription_firebase_notification_counter_subscription_cl1` FOREIGN KEY (`subscription_client_id`) REFERENCES `subscription_clients` (`subscription_client_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `subscription_individual_user_counter`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `subscription_individual_user_counter` (
  `subscription_individual_user_counter_id` int(20) NOT NULL AUTO_INCREMENT,
  `subscription_client_id` int(20) NOT NULL,
  `subscription_users_counter_id` int(20) NOT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`subscription_individual_user_counter_id`),
  KEY `fk_subscription_individual_user_counter_subscription_client_idx` (`subscription_client_id`),
  KEY `fk_subscription_individual_user_counter_prime_users1_idx` (`user_prime_id`),
  KEY `fk_subscription_individual_user_counter_subscription_users__idx` (`subscription_users_counter_id`),
  CONSTRAINT `fk_subscription_individual_user_counter_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subscription_individual_user_counter_subscription_clients1` FOREIGN KEY (`subscription_client_id`) REFERENCES `subscription_clients` (`subscription_client_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subscription_individual_user_counter_subscription_users_co1` FOREIGN KEY (`subscription_users_counter_id`) REFERENCES `subscription_users_counter` (`subscription_users_counter_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `subscription_plans`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `subscription_plans` (
  `subscription_plan_id` int(20) NOT NULL AUTO_INCREMENT,
  `plan_title` varchar(150) DEFAULT NULL,
  `plan_abb` varchar(3) DEFAULT NULL,
  `plan_has_image` tinyint(1) DEFAULT NULL,
  `plan_image_link` varchar(500) DEFAULT NULL,
  `number_of_days` int(2) DEFAULT NULL,
  `number_of_grace_days` int(2) DEFAULT NULL,
  `charge_per_student` double(15,2) DEFAULT NULL,
  `is_sms_free` tinyint(1) DEFAULT NULL,
  `pre_paid_number_of_sms` int(20) DEFAULT NULL,
  `charge_per_sms` double(15,2) DEFAULT NULL,
  `is_prepaid` tinyint(1) DEFAULT NULL,
  `tax_title` varchar(150) DEFAULT NULL,
  `tax_rate` decimal(5,2) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `created_by_main_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`subscription_plan_id`),
  KEY `fk_subscription_plans_prime_main1_idx` (`created_by_main_id`),
  CONSTRAINT `fk_subscription_plans_prime_main1` FOREIGN KEY (`created_by_main_id`) REFERENCES `prime_main` (`main_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `subscription_sms_counter`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `subscription_sms_counter` (
  `subscription_sms_counter_id` int(20) NOT NULL AUTO_INCREMENT,
  `notifications_primary_id` int(20) NOT NULL,
  `subscription_client_id` int(20) NOT NULL,
  `sms_text` varchar(500) DEFAULT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`subscription_sms_counter_id`),
  KEY `fk_subscription_sms_counter_subscription_clients1_idx` (`subscription_client_id`),
  KEY `fk_subscription_sms_counter_prime_users1_idx` (`user_prime_id`),
  KEY `fk_subscription_sms_counter_notifications_primary1_idx` (`notifications_primary_id`),
  CONSTRAINT `fk_subscription_sms_counter_notifications_primary1` FOREIGN KEY (`notifications_primary_id`) REFERENCES `notifications_primary` (`notifications_primary_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subscription_sms_counter_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subscription_sms_counter_subscription_clients1` FOREIGN KEY (`subscription_client_id`) REFERENCES `subscription_clients` (`subscription_client_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `subscription_users_counter`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `subscription_users_counter` (
  `subscription_users_counter_id` int(20) NOT NULL AUTO_INCREMENT COMMENT 'Updated once everyday',
  `subscription_client_id` int(20) NOT NULL,
  `subscription_bill_id` int(20) NOT NULL,
  `number_of_students` int(10) DEFAULT '0',
  `number_of_ex_students` int(10) DEFAULT '0',
  `number_of_teachers` int(10) DEFAULT '0',
  `number_of_staff` int(10) DEFAULT '0',
  `number_of_principals` int(10) DEFAULT '0',
  `number_of_trustees` int(10) DEFAULT '0',
  `number_of_school_admins` int(10) DEFAULT '0',
  `number_of_guardians` int(10) DEFAULT '0',
  `number_of_active_students` int(10) DEFAULT '0',
  `number_of_active_ex_students` int(10) DEFAULT '0',
  `number_of_active_teachers` int(10) DEFAULT '0',
  `number_of_active_staff` int(10) DEFAULT '0',
  `number_of_active_principals` int(10) DEFAULT '0',
  `number_of_active_trustees` int(10) DEFAULT '0',
  `number_of_active_school_admins` int(10) DEFAULT '0',
  `number_of_active_guardians` int(10) DEFAULT '0',
  `number_of_sms_sent_students` int(10) DEFAULT '0',
  `number_of_sms_sent_ex_students` int(10) DEFAULT '0',
  `number_of_sms_sent_teachers` int(10) DEFAULT '0',
  `number_of_sms_sent_staff` int(10) DEFAULT '0',
  `number_of_sms_sent_principals` int(10) DEFAULT '0',
  `number_of_sms_sent_trustees` int(10) DEFAULT '0',
  `number_of_sms_sent_school_admins` int(10) DEFAULT '0',
  `number_of_sms_sent_guardians` int(10) DEFAULT '0',
  `number_firebase_notifications_sent_students` int(20) DEFAULT '0',
  `number_firebase_notifications_sent_ex_students` int(20) DEFAULT '0',
  `number_firebase_notifications_sent_teachers` int(20) DEFAULT '0',
  `number_firebase_notifications_sent_staff` int(20) DEFAULT '0',
  `number_firebase_notifications_sent_principals` int(20) DEFAULT '0',
  `number_firebase_notifications_sent_trustees` int(20) DEFAULT '0',
  `number_firebase_notifications_sent_school_admins` int(20) DEFAULT '0',
  `number_firebase_notifications_sent_guardians` int(20) DEFAULT '0',
  `size_of_firebase_storage_students` int(20) DEFAULT '0',
  `size_of_firebase_storage_ex_students` int(20) DEFAULT '0',
  `size_of_firebase_storage_teachers` int(20) DEFAULT '0',
  `size_of_firebase_storage_staff` int(20) DEFAULT '0',
  `size_of_firebase_storage_principals` int(20) DEFAULT '0',
  `size_of_firebase_storage_trustees` int(20) DEFAULT '0',
  `size_of_firebase_storage_school_admins` int(20) DEFAULT '0',
  `size_of_firebase_storage_guardians` int(20) DEFAULT '0',
  `size_of_api_calls_students` int(20) DEFAULT '0',
  `size_of_api_calls_ex_students` int(20) DEFAULT '0',
  `size_of_api_calls_teachers` int(20) DEFAULT '0',
  `size_of_api_calls_staff` int(20) DEFAULT '0',
  `size_of_api_calls_principals` int(20) DEFAULT '0',
  `size_of_api_calls_trustees` int(20) DEFAULT '0',
  `size_of_api_calls_school_admins` int(20) DEFAULT '0',
  `size_of_api_calls_guardians` int(20) DEFAULT '0',
  `number_of_api_calls_students` int(20) DEFAULT '0',
  `number_of_api_calls_ex_students` int(20) DEFAULT '0',
  `number_of_api_calls_teachers` int(20) DEFAULT '0',
  `number_of_api_calls_staff` int(20) DEFAULT '0',
  `number_of_api_calls_principals` int(20) DEFAULT '0',
  `number_of_api_calls_trustees` int(20) DEFAULT '0',
  `number_of_api_calls_school_admins` int(20) DEFAULT '0',
  `number_of_api_calls_guardians` int(20) DEFAULT '0',
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`subscription_users_counter_id`),
  KEY `fk_subscription_active_users_counter_subscription_clients1_idx` (`subscription_client_id`),
  KEY `fk_subscription_active_users_counter_subscription_bills1_idx` (`subscription_bill_id`),
  CONSTRAINT `fk_subscription_active_users_counter_subscription_bills1` FOREIGN KEY (`subscription_bill_id`) REFERENCES `subscription_bills` (`subscription_bill_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_subscription_active_users_counter_subscription_clients1` FOREIGN KEY (`subscription_client_id`) REFERENCES `subscription_clients` (`subscription_client_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `task_log`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `task_log` (
  `task_log_id` int(20) NOT NULL AUTO_INCREMENT,
  `task_name` varchar(45) DEFAULT NULL,
  `is_completed` tinyint(1) DEFAULT NULL,
  `task_processing_time` double DEFAULT NULL,
  `task_error` varchar(500) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_completed` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`task_log_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `text_books`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `text_books` (
  `text_book_id` int(20) NOT NULL AUTO_INCREMENT,
  `subject_id` int(20) NOT NULL COMMENT 'School or aya aquries a pdf link to the textbook .. show that link .. in webview or google drive .. 3rd part vendor can count unqiue link hits and receive reamuration .. put text book in library',
  `link` varchar(500) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `author` varchar(255) DEFAULT NULL,
  `has_image` tinyint(1) DEFAULT NULL,
  `image_link` varchar(500) DEFAULT NULL,
  `text_book_link` varchar(500) DEFAULT NULL,
  `number_of_pages` int(2) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`text_book_id`),
  KEY `text_books_subjects` (`subject_id`),
  CONSTRAINT `text_books_subjects` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `timetable`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `timetable` (
  `timetable_id` int(20) NOT NULL AUTO_INCREMENT,
  `school_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `is_set_by_user` tinyint(1) DEFAULT NULL COMMENT 'Set this if .. user makes changes to timetable_daily',
  `number_of_lectures` int(2) DEFAULT NULL,
  `timetable_date` date DEFAULT NULL,
  `start_time` datetime(6) DEFAULT NULL,
  `end_time` datetime(6) DEFAULT NULL,
  `has_started` tinyint(1) DEFAULT NULL,
  `is_holiday` tinyint(1) DEFAULT NULL,
  `daily_notification_sent` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`timetable_id`),
  KEY `fk_timetable_school_div1_idx` (`school_div_id`),
  KEY `fk_timetable_prime_schools1_idx` (`school_id`),
  CONSTRAINT `fk_timetable_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_timetable_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `timetable_daily`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `timetable_daily` (
  `timetable_daily_id` int(20) NOT NULL AUTO_INCREMENT,
  `period_number` int(2) DEFAULT NULL,
  `start_time` datetime(6) NOT NULL,
  `end_time` datetime(6) NOT NULL,
  `school_id` int(20) NOT NULL,
  `timetable_id` int(20) NOT NULL,
  `subject_id` int(20) DEFAULT NULL,
  `teacher_id` int(20) DEFAULT NULL,
  `class_room_location_id` int(20) DEFAULT NULL,
  `auto_set` tinyint(1) DEFAULT NULL,
  `is_break` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT '0',
  `is_over` tinyint(1) DEFAULT NULL,
  `is_in_process` tinyint(1) DEFAULT NULL,
  `lecture_notification_sent` tinyint(1) DEFAULT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`timetable_daily_id`),
  KEY `timetable_daily_classroom_location` (`class_room_location_id`),
  KEY `fk_timetable_daily_prime_teachers1_idx` (`teacher_id`),
  KEY `fk_timetable_daily_timetable1_idx` (`timetable_id`),
  KEY `fk_timetable_daily_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_timetable_daily_prime_schools1_idx` (`school_id`),
  KEY `fk_timetable_daily_subjects1_idx` (`subject_id`),
  CONSTRAINT `fk_timetable_daily_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_timetable_daily_prime_teachers1` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_timetable_daily_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_timetable_daily_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_timetable_daily_timetable1` FOREIGN KEY (`timetable_id`) REFERENCES `timetable` (`timetable_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `timetable_daily_classroom_location` FOREIGN KEY (`class_room_location_id`) REFERENCES `classroom_location` (`class_room_location_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `timetable_daily_template`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `timetable_daily_template` (
  `timetable_daily_template_id` int(20) NOT NULL AUTO_INCREMENT,
  `timetable_daily_id` int(20) NOT NULL,
  `timetable_template_id` int(20) NOT NULL,
  `timetable_id` int(20) NOT NULL,
  PRIMARY KEY (`timetable_daily_template_id`),
  KEY `fk_timetable_daily_template_timetable_daily1_idx` (`timetable_daily_id`),
  KEY `fk_timetable_daily_template_timetable_template1_idx` (`timetable_template_id`),
  KEY `fk_timetable_daily_template_timetable1_idx` (`timetable_id`),
  CONSTRAINT `fk_timetable_daily_template_timetable1` FOREIGN KEY (`timetable_id`) REFERENCES `timetable` (`timetable_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_timetable_daily_template_timetable_daily1` FOREIGN KEY (`timetable_daily_id`) REFERENCES `timetable_daily` (`timetable_daily_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_timetable_daily_template_timetable_template1` FOREIGN KEY (`timetable_template_id`) REFERENCES `timetable_template` (`timetable_template_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `timetable_template`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `timetable_template` (
  `timetable_template_id` int(20) NOT NULL AUTO_INCREMENT,
  `is_break` tinyint(1) DEFAULT NULL,
  `period_number` int(2) DEFAULT NULL,
  `day_number` int(2) NOT NULL,
  `start_time` time NOT NULL,
  `end_time` time NOT NULL,
  `school_id` int(20) NOT NULL,
  `school_div_id` int(20) NOT NULL,
  `teacher_id` int(20) DEFAULT NULL,
  `class_room_location_id` int(20) DEFAULT NULL,
  `subject_id` int(20) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT '0',
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`timetable_template_id`),
  KEY `fk_timetable_template_school_div1_idx` (`school_div_id`),
  KEY `fk_timetable_template_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_timetable_template_subjects1_idx` (`subject_id`),
  KEY `fk_timetable_template_prime_teachers1_idx` (`teacher_id`),
  KEY `fk_timetable_template_prime_schools1_idx` (`school_id`),
  KEY `fk_timetable_template_classroom_location1_idx` (`class_room_location_id`),
  CONSTRAINT `fk_timetable_template_classroom_location1` FOREIGN KEY (`class_room_location_id`) REFERENCES `classroom_location` (`class_room_location_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_timetable_template_prime_schools1` FOREIGN KEY (`school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_timetable_template_prime_teachers1` FOREIGN KEY (`teacher_id`) REFERENCES `prime_teachers` (`teacher_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_timetable_template_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_timetable_template_school_div1` FOREIGN KEY (`school_div_id`) REFERENCES `school_div` (`school_div_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_timetable_template_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `users` (
  `user_id` int(20) NOT NULL AUTO_INCREMENT,
  `profile_id` varchar(255) DEFAULT NULL,
  `token` varchar(255) DEFAULT NULL,
  `email` varchar(200) DEFAULT NULL,
  `name` varchar(100) DEFAULT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `country_code` varchar(10) DEFAULT NULL,
  `device_type` varchar(255) DEFAULT NULL,
  `public_api_token` text,
  `private_api_token` text,
  `user_online` tinyint(1) DEFAULT NULL,
  `user_google_profile_pic` text,
  `user_blocked` tinyint(1) DEFAULT NULL,
  `user_blocked_message` text,
  `user_last_seen` datetime(6) DEFAULT NULL,
  `user_typing` tinyint(1) DEFAULT '0',
  `user_is` varchar(100) DEFAULT '0' COMMENT 'parent or student or teacher',
  `app_version` int(10) DEFAULT NULL,
  `has_job_profile` tinyint(1) DEFAULT NULL,
  `otp_verified` tinyint(1) DEFAULT NULL,
  `otp_code` varchar(100) DEFAULT NULL,
  `activity_tag` varchar(150) DEFAULT NULL,
  `activity_sub_tag` varchar(150) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `vacancy`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `vacancy` (
  `vacancy_id` int(20) NOT NULL AUTO_INCREMENT,
  `type` varchar(45) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `description` text,
  `stream_id` int(20) NOT NULL,
  `course_id` int(20) NOT NULL,
  `course_year_id` int(20) NOT NULL,
  `subject_id` int(20) NOT NULL,
  `salary_per_lecture_minimum` decimal(15,2) DEFAULT NULL,
  `salary_per_lecture_maximum` decimal(15,2) DEFAULT NULL,
  `exp_years_min` int(2) DEFAULT NULL,
  `exp_years_max` int(2) DEFAULT NULL,
  `start_time` time DEFAULT NULL,
  `end_time` time DEFAULT NULL,
  `number_of_hours` int(2) DEFAULT NULL,
  `vacancy_has_image` tinyint(1) DEFAULT NULL,
  `vacancy_image_link` varchar(500) DEFAULT NULL,
  `vacancy_latitude` double DEFAULT NULL,
  `vacancy_longitude` double DEFAULT NULL,
  `local_address` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_closed` tinyint(1) DEFAULT NULL,
  `number_of_applicants` int(2) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `date_closed` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`vacancy_id`),
  KEY `fk_vacancy_stream1_idx` (`stream_id`),
  KEY `fk_vacancy_courses1_idx` (`course_id`),
  KEY `fk_vacancy_course_year1_idx` (`course_year_id`),
  KEY `fk_vacancy_subjects1_idx` (`subject_id`),
  CONSTRAINT `fk_vacancy_course_year1` FOREIGN KEY (`course_year_id`) REFERENCES `course_year` (`course_year_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_courses1` FOREIGN KEY (`course_id`) REFERENCES `courses` (`course_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_stream1` FOREIGN KEY (`stream_id`) REFERENCES `stream` (`stream_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_subjects1` FOREIGN KEY (`subject_id`) REFERENCES `subjects` (`subject_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `vacancy_guest_parent`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `vacancy_guest_parent` (
  `vacancy_guest_parent_id` int(20) NOT NULL AUTO_INCREMENT,
  `vacancy_id` int(20) NOT NULL,
  `created_by_user_id` int(20) NOT NULL,
  PRIMARY KEY (`vacancy_guest_parent_id`),
  KEY `fk_vacancy_guest_parent_vacancy1_idx` (`vacancy_id`),
  KEY `fk_vacancy_guest_parent_users1_idx` (`created_by_user_id`),
  CONSTRAINT `fk_vacancy_guest_parent_users1` FOREIGN KEY (`created_by_user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_guest_parent_vacancy1` FOREIGN KEY (`vacancy_id`) REFERENCES `vacancy` (`vacancy_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `vacancy_guest_school`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `vacancy_guest_school` (
  `vacancy_guest_school_id` int(20) NOT NULL AUTO_INCREMENT,
  `vacancy_id` int(20) NOT NULL,
  `guest_school_id` int(20) NOT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `closed_by_user_prime_id` int(20) NOT NULL,
  `closed_by_user_account_id` int(20) DEFAULT NULL,
  `closed_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`vacancy_guest_school_id`),
  KEY `fk_vacancy_guest_school_vacancy1_idx` (`vacancy_id`),
  KEY `fk_vacancy_guest_school_guest_schools1_idx` (`guest_school_id`),
  KEY `fk_vacancy_guest_school_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_vacancy_guest_school_prime_users2_idx` (`closed_by_user_prime_id`),
  CONSTRAINT `fk_vacancy_guest_school_guest_schools1` FOREIGN KEY (`guest_school_id`) REFERENCES `guest_schools` (`guest_school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_guest_school_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_guest_school_prime_users2` FOREIGN KEY (`closed_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_guest_school_vacancy1` FOREIGN KEY (`vacancy_id`) REFERENCES `vacancy` (`vacancy_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `vacancy_message_users`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `vacancy_message_users` (
  `vacancy_message_user_id` int(20) NOT NULL AUTO_INCREMENT,
  `vacancy_message_list_id` int(20) NOT NULL,
  `user_id` int(20) NOT NULL,
  `is_prime` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `mute_by_user` tinyint(1) DEFAULT NULL,
  `message_read_count` int(2) DEFAULT NULL,
  `is_candidate` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`vacancy_message_user_id`),
  KEY `fk_vacancy_message_users_users1_idx` (`user_id`),
  KEY `fk_vacancy_message_users_vacancy_messages_list1_idx` (`vacancy_message_list_id`),
  CONSTRAINT `fk_vacancy_message_users_users1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_message_users_vacancy_messages_list1` FOREIGN KEY (`vacancy_message_list_id`) REFERENCES `vacancy_messages_list` (`vacancy_message_list_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `vacancy_message_users_prime`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `vacancy_message_users_prime` (
  `vacancy_message_user_prime_id` int(20) NOT NULL AUTO_INCREMENT,
  `vacancy_message_user_id` int(20) NOT NULL,
  `user_prime_id` int(20) NOT NULL,
  `user_account_id` int(20) DEFAULT NULL,
  `user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`vacancy_message_user_prime_id`),
  KEY `fk_vacancy_message_users_prime_vacancy_message_users1_idx` (`vacancy_message_user_id`),
  KEY `fk_vacancy_message_users_prime_prime_users1_idx` (`user_prime_id`),
  CONSTRAINT `fk_vacancy_message_users_prime_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_message_users_prime_vacancy_message_users1` FOREIGN KEY (`vacancy_message_user_id`) REFERENCES `vacancy_message_users` (`vacancy_message_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `vacancy_messages`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `vacancy_messages` (
  `vacancy_message_id` int(20) NOT NULL AUTO_INCREMENT,
  `vacancy_message_list_id` int(20) NOT NULL,
  `vacancy_message_user_id` int(20) NOT NULL,
  `message_firebase_id` varchar(255) DEFAULT NULL,
  `message` text,
  `message_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`vacancy_message_id`),
  KEY `fk_vacancy_message_vacancy_messages_list1_idx` (`vacancy_message_list_id`),
  KEY `fk_vacancy_message_vacancy_message_users1_idx` (`vacancy_message_user_id`),
  CONSTRAINT `fk_vacancy_message_vacancy_message_users1` FOREIGN KEY (`vacancy_message_user_id`) REFERENCES `vacancy_message_users` (`vacancy_message_user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_message_vacancy_messages_list1` FOREIGN KEY (`vacancy_message_list_id`) REFERENCES `vacancy_messages_list` (`vacancy_message_list_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `vacancy_messages_list`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `vacancy_messages_list` (
  `vacancy_message_list_id` int(20) NOT NULL AUTO_INCREMENT,
  `vacancy_id` int(20) NOT NULL,
  `vacancy_reply_id` int(20) NOT NULL,
  `room` varchar(500) DEFAULT NULL,
  `total_message_count` int(2) DEFAULT NULL,
  `last_message` text,
  `is_closed` tinyint(1) DEFAULT NULL COMMENT 'Only vacany creator gets closing option',
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`vacancy_message_list_id`),
  KEY `fk_vacancy_messages_list_vacancy1_idx` (`vacancy_id`),
  KEY `fk_vacancy_messages_list_vacancy_replies1_idx` (`vacancy_reply_id`),
  CONSTRAINT `fk_vacancy_messages_list_vacancy1` FOREIGN KEY (`vacancy_id`) REFERENCES `vacancy` (`vacancy_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_messages_list_vacancy_replies1` FOREIGN KEY (`vacancy_reply_id`) REFERENCES `vacancy_replies` (`vacancy_reply_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `vacancy_prime_guardian`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `vacancy_prime_guardian` (
  `vacancy_prime_guardian_id` int(20) NOT NULL AUTO_INCREMENT,
  `vacancy_id` int(20) NOT NULL,
  `created_by_guardian_id` int(20) NOT NULL,
  PRIMARY KEY (`vacancy_prime_guardian_id`),
  KEY `fk_vacancy_prime_guardian_vacancy1_idx` (`vacancy_id`),
  KEY `fk_vacancy_prime_guardian_prime_guardians1_idx` (`created_by_guardian_id`),
  CONSTRAINT `fk_vacancy_prime_guardian_prime_guardians1` FOREIGN KEY (`created_by_guardian_id`) REFERENCES `prime_guardians` (`guardian_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_prime_guardian_vacancy1` FOREIGN KEY (`vacancy_id`) REFERENCES `vacancy` (`vacancy_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `vacancy_prime_school`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `vacancy_prime_school` (
  `vacancy_prime_school_id` int(11) NOT NULL AUTO_INCREMENT,
  `vacancy_id` int(20) NOT NULL,
  `prime_school_id` int(20) NOT NULL,
  `created_by_user_prime_id` int(20) NOT NULL,
  `created_by_user_account_id` int(20) DEFAULT NULL,
  `created_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `closed_by_user_prime_id` int(20) NOT NULL,
  `closed_by_user_account_id` int(20) DEFAULT NULL,
  `closed_by_user_sub_account_type` varchar(45) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`vacancy_prime_school_id`),
  KEY `fk_vacancy_prime_school_vacancy1_idx` (`vacancy_id`),
  KEY `fk_vacancy_prime_school_prime_schools1_idx` (`prime_school_id`),
  KEY `fk_vacancy_prime_school_prime_users1_idx` (`created_by_user_prime_id`),
  KEY `fk_vacancy_prime_school_prime_users2_idx` (`closed_by_user_prime_id`),
  CONSTRAINT `fk_vacancy_prime_school_prime_schools1` FOREIGN KEY (`prime_school_id`) REFERENCES `prime_schools` (`school_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_prime_school_prime_users1` FOREIGN KEY (`created_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_prime_school_prime_users2` FOREIGN KEY (`closed_by_user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_prime_school_vacancy1` FOREIGN KEY (`vacancy_id`) REFERENCES `vacancy` (`vacancy_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `vacancy_prime_student`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `vacancy_prime_student` (
  `vacancy_prime_student_id` int(20) NOT NULL AUTO_INCREMENT,
  `vacancy_id` int(20) NOT NULL,
  `created_by_student_id` int(20) NOT NULL,
  PRIMARY KEY (`vacancy_prime_student_id`),
  KEY `fk_vacancy_prime_student_vacancy1_idx` (`vacancy_id`),
  KEY `fk_vacancy_prime_student_prime_students1_idx` (`created_by_student_id`),
  CONSTRAINT `fk_vacancy_prime_student_prime_students1` FOREIGN KEY (`created_by_student_id`) REFERENCES `prime_students` (`student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_prime_student_vacancy1` FOREIGN KEY (`vacancy_id`) REFERENCES `vacancy` (`vacancy_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `vacancy_replies`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `vacancy_replies` (
  `vacancy_reply_id` int(20) NOT NULL AUTO_INCREMENT,
  `vacancy_id` int(20) NOT NULL,
  `candidate_user_id` int(20) NOT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `is_shortlisted` tinyint(1) DEFAULT NULL,
  `is_rejected` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`vacancy_reply_id`),
  KEY `fk_vacancy_replies_vacancy1_idx` (`vacancy_id`),
  KEY `fk_vacancy_replies_users1_idx` (`candidate_user_id`),
  CONSTRAINT `fk_vacancy_replies_users1` FOREIGN KEY (`candidate_user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_replies_vacancy1` FOREIGN KEY (`vacancy_id`) REFERENCES `vacancy` (`vacancy_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `vacancy_shortlisted`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `vacancy_shortlisted` (
  `vacancy_shortlisted_id` int(20) NOT NULL AUTO_INCREMENT,
  `vacancy_reply_id` int(20) NOT NULL,
  `vacancy_id` int(20) NOT NULL,
  `is_interview` tinyint(1) DEFAULT NULL,
  `interview_date` date DEFAULT NULL,
  `interview_time` time DEFAULT NULL,
  `interview_reminder_notification` tinyint(1) DEFAULT NULL,
  `post_interview_notification` tinyint(1) DEFAULT NULL,
  `is_decline` tinyint(1) DEFAULT NULL,
  `interview_number` int(2) DEFAULT NULL,
  `is_approved` tinyint(1) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`vacancy_shortlisted_id`),
  KEY `fk_vacancy_shortlisted_vacancy_replies1_idx` (`vacancy_reply_id`),
  KEY `fk_vacancy_shortlisted_vacancy1_idx` (`vacancy_id`),
  CONSTRAINT `fk_vacancy_shortlisted_vacancy1` FOREIGN KEY (`vacancy_id`) REFERENCES `vacancy` (`vacancy_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_vacancy_shortlisted_vacancy_replies1` FOREIGN KEY (`vacancy_reply_id`) REFERENCES `vacancy_replies` (`vacancy_reply_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `yearbook`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE IF NOT EXISTS `yearbook` (
  `yearbook_id` int(20) NOT NULL AUTO_INCREMENT,
  `ex_student_id` int(20) NOT NULL,
  `user_prime_id` int(20) NOT NULL,
  `date_created` datetime(6) DEFAULT NULL,
  `date_modified` datetime(6) DEFAULT NULL,
  `name` varchar(100) DEFAULT NULL,
  `relation` varchar(255) DEFAULT NULL,
  `description` text,
  PRIMARY KEY (`yearbook_id`),
  KEY `fk_yearbook_prime_users1_idx` (`user_prime_id`),
  KEY `fk_yearbook_prime_ex_students1_idx` (`ex_student_id`),
  CONSTRAINT `fk_yearbook_prime_ex_students1` FOREIGN KEY (`ex_student_id`) REFERENCES `prime_ex_students` (`ex_student_id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `fk_yearbook_prime_users1` FOREIGN KEY (`user_prime_id`) REFERENCES `prime_users` (`user_prime_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- End of Aya baseline schema
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

