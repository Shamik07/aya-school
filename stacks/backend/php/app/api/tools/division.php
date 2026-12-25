<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class division
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'user.php';
        require_once 'chat.php';
        require_once 'classes.php';
        require_once 'school.php';
        require_once 'student.php';
        require_once 'guardian.php';
        require_once 'notifications.php';
        require_once 'teacher.php';
        require_once 'timetable.php';
        require_once 'subject.php';
        require_once 'classTeacher.php';
        require_once 'news.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function getTrackStudentLocationDuringSchoolHoursFromSchoolDivId($schoolDivisionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT track_student_location_during_school_hours FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivisionId);
            if ($stmt->execute()) {
                $stmt->bind_result($trackStudentLocationDuringSchoolHours);
                $stmt->fetch();
                $stmt->close();
                return $trackStudentLocationDuringSchoolHours;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolIdFromSchoolDivId($schoolDivisionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivisionId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolId);
                $stmt->fetch();
                $stmt->close();
                return $schoolId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolClassIdFromSchoolDivId($schoolDivisionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_class_id FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivisionId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolClassId);
                $stmt->fetch();
                $stmt->close();
                return $schoolClassId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDivisionNameFromSchoolDivisionId($schoolDivisionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT div_name FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivisionId);
            if ($stmt->execute()) {
                $stmt->bind_result($divName);
                $stmt->fetch();
                $stmt->close();
                return $divName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getRollNumbersBasedOnLastNameFromSchoolDivisionId($schoolDivisionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT roll_numbers_based_on_last_name 
            FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivisionId);
            if ($stmt->execute()) {
                $stmt->bind_result($rollNumbersBasedOnLastName);
                $stmt->fetch();
                $stmt->close();
                return $rollNumbersBasedOnLastName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasLectureAttendanceFromSchoolDivisionId($schoolDivisionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_lecture_attendance 
            FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivisionId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasLectureAttendance);
                $stmt->fetch();
                $stmt->close();
                return $hasLectureAttendance;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDivisionAbbFromSchoolDivisionId($schoolDivisionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT div_abb FROM school_div 
            WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivisionId);
            if ($stmt->execute()) {
                $stmt->bind_result($divAbb);
                $stmt->fetch();
                $stmt->close();
                return $divAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDivisionHasImageFromSchoolDivisionId($schoolDivisionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT div_has_image FROM school_div 
            WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivisionId);
            if ($stmt->execute()) {
                $stmt->bind_result($divHasImage);
                $stmt->fetch();
                $stmt->close();
                return $divHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDivisionImageLinkFromSchoolDivisionId($schoolDivisionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT div_image_link FROM school_div 
            WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivisionId);
            if ($stmt->execute()) {
                $stmt->bind_result($divImageLink);
                $stmt->fetch();
                $stmt->close();
                return $divImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSubjectIdFromSchoolDivTeacherId($schoolDivTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_id FROM school_div_teachers 
            WHERE school_div_teacher_id = ?;");
            $stmt->bind_param("i", $schoolDivTeacherId);
            if ($stmt->execute()) {
                $stmt->bind_result($subjectId);
                $stmt->fetch();
                $stmt->close();
                return $subjectId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDivisionIdFromSchoolDivTeacherId($schoolDivTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM school_div_teachers 
            WHERE school_div_teacher_id = ?;");
            $stmt->bind_param("i", $schoolDivTeacherId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolDivId);
                $stmt->fetch();
                $stmt->close();
                return $schoolDivId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTeacherIdFromSchoolDivTeacherId($schoolDivTeacherId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_id FROM school_div_teachers 
            WHERE school_div_teacher_id = ?;");
            $stmt->bind_param("i", $schoolDivTeacherId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherId);
                $stmt->fetch();
                $stmt->close();
                return $teacherId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNonDeletedTeacherIdFromSubjectIdAndSchoolDivId($subjectId, $schoolDivId)
    {
        $isDeleted = 0;
        try {
            $stmt = $this->con->prepare("SELECT teacher_id FROM school_div_teachers 
            WHERE school_div_id = ? AND subject_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $schoolDivId, $subjectId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherId);
                $stmt->fetch();
                $stmt->close();
                return $teacherId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setClassTeacherSelectedFromSchoolDivId($classTeacherSelected, $schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE school_div SET class_teacher_selected = ?,
            date_modified = ? WHERE school_div.school_div_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $classTeacherSelected, $dateModified, $schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($result);
                $stmt->fetch();
                $stmt->close();
                return true;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getFirstMessageStudentFirebaseIdFromSchoolDivId($schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("SELECT first_message_student_chat_firebase_id 
            FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($firstMessageStudentFirebaseId);
                $stmt->fetch();
                $stmt->close();
                return $firstMessageStudentFirebaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getFirstMessageGuardianFirebaseIdFromSchoolDivId($schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("SELECT first_message_guardian_chat_firebase_id 
            FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($firstMessageGuardianFirebaseId);
                $stmt->fetch();
                $stmt->close();
                return $firstMessageGuardianFirebaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createDivision($schoolId, $schoolClassId, $autoAttendance, $studentChatRoom, $guardianChatRoom,
                                   $divAbb, $divImageLink, $divHasImage, $divName, $hasLectureAttendance,
                                   $divisionMonitorsCanReviewNews, $sendDailyTimetableNotificationBeforeHours,
                                   $rollNumbersBasedOnLastName, $trackStudentLocationDuringSchoolHours, $userPrimeId,
                                   $userAccountId, $userSubAccountType, $hasStudentChatRoom, $hasGuardianChatRoom,
                                   $divDescription, $firstMessageStudentFirebaseId, $firstMessageGuardianFirebaseId,
                                   $defaultAttendancePresent)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO school_div (school_id, school_class_id, auto_attendance,student_chat_room,guardian_chat_room,
            div_abb,div_image_link,div_has_image,div_name,has_lecture_attendance,division_monitors_can_review_news,send_daily_timetable_notification_before_hours,
            roll_numbers_based_on_last_name,class_teacher_selected,division_monitor_selected,track_student_location_during_school_hours,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,date_created,
            date_modified,has_student_chat_room,has_guardian_chat_room,div_description, first_message_student_chat_firebase_id,
            first_message_guardian_chat_firebase_id, default_attendance_present) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $chat = new chat();
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $classTeacherSelected = 0;
            $divisionMonitorSelected = 0;

            $stmt->bind_param("iiissssisiiiiiiiiiisssiisssi", $schoolId, $schoolClassId, $autoAttendance, $studentChatRoom, $guardianChatRoom, $divAbb,
                $divImageLink, $divHasImage, $divName, $hasLectureAttendance, $divisionMonitorsCanReviewNews, $sendDailyTimetableNotificationBeforeHours,
                $rollNumbersBasedOnLastName, $classTeacherSelected, $divisionMonitorSelected, $trackStudentLocationDuringSchoolHours, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $hasStudentChatRoom, $hasGuardianChatRoom, $divDescription,
                $firstMessageStudentFirebaseId, $firstMessageGuardianFirebaseId, $defaultAttendancePresent);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $schoolDivId = mysqli_insert_id($this->con);
                $stmt->close();
                if ($hasStudentChatRoom > 0) {
                    $chatTitle = "Students of " . $divName;
                    $chatType = "fixed_student_division";
                    $chatDescription = "";
                    $chatImageLink = $divImageLink;
                    $addUsers = false;
                    $chat->createFixedSchoolDivisionChat($schoolId, $schoolDivId, $studentChatRoom, $chatTitle,
                        $chatType, $chatDescription, $chatImageLink, $addUsers,
                        $userPrimeId, $userAccountId, $userSubAccountType, $firstMessageStudentFirebaseId);
                }

                if ($hasGuardianChatRoom > 0) {
                    $chatTitle = "Parents of " . $divName;
                    $chatType = "fixed_guardians_division";
                    $chatDescription = "";
                    $chatImageLink = $divImageLink;
                    $addUsers = false;
                    $chat->createFixedSchoolDivisionChat($schoolId, $schoolDivId, $guardianChatRoom, $chatTitle,
                        $chatType, $chatDescription, $chatImageLink, $addUsers,
                        $userPrimeId, $userAccountId, $userSubAccountType, $firstMessageGuardianFirebaseId);
                }

                return true;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function updateDivision($schoolId, $schoolDivId, $schoolClassId, $autoAttendance, $divAbb, $divImageLink, $divHasImage,
                                   $divName, $hasLectureAttendance, $divisionMonitorsCanReviewNews, $sendDailyTimetableNotificationBeforeHours,
                                   $rollNumbersBasedOnLastName, $trackStudentLocationDuringSchoolHours, $isDeleted, $userPrimeId, $userAccountId,
                                   $userSubAccountType, $hasStudentChatRoom, $hasGuardianChatRoom, $divDescription, $defaultAttendancePresent)
    {
        try {
            $stmt = $this->con->prepare("UPDATE school_div SET school_class_id = ?, auto_attendance = ?, div_abb = ?,
            div_image_link = ?,div_has_image = ?,div_name = ?,has_lecture_attendance = ?,division_monitors_can_review_news = ?,
            send_daily_timetable_notification_before_hours = ?,track_student_location_during_school_hours = ?,roll_numbers_based_on_last_name = ?, 
            is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, created_by_user_sub_account_type = ?,date_modified = ?,
            has_student_chat_room = ?,has_guardian_chat_room = ?,div_description = ?, default_attendance_present = ? 
            WHERE school_div.school_div_id = ?;");
            $dateModified = getServerTimeComplete();
            $chat = new chat();
            $division = new division();
            $currentHasStudentChatRoom = $this->getHasStudentChatRoomFromSchoolDivId($schoolDivId);
            $currentHasGuardianChatRoom = $this->getHasGuardianChatRoomFromSchoolDivId($schoolDivId);

            $stmt->bind_param("iissisiiiiiiiissiisii", $schoolClassId, $autoAttendance, $divAbb, $divImageLink, $divHasImage, $divName,
                $hasLectureAttendance, $divisionMonitorsCanReviewNews, $sendDailyTimetableNotificationBeforeHours, $trackStudentLocationDuringSchoolHours,
                $rollNumbersBasedOnLastName, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified,
                $hasStudentChatRoom, $hasGuardianChatRoom, $divDescription, $defaultAttendancePresent, $schoolDivId);

            if ($stmt->execute()) {
                $stmt->close();

                if ($currentHasStudentChatRoom > 0) {
                    if ($hasStudentChatRoom > 0) {
                        /* Do nothing */
                    } else {
                        /* Turn off chat */
                        $chatType = "fixed_student_division";
                        if ($chat->checkIfSchoolDivisionChatExistsFromSchoolDivIdAndChatType($schoolDivId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolDivisionChatFromSchoolDivIdAndChatType($schoolDivId, $chatType);
                            $isDeleted = 1;
                            if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                $chat->notifyChatUsersOfChatDeletedFromChatId($chatId, $schoolId);
                            }
                        }
                    }
                } else {
                    if ($hasStudentChatRoom > 0) {
                        $chatType = "fixed_student_division";
                        if ($chat->checkIfSchoolDivisionChatExistsFromSchoolDivIdAndChatType($schoolDivId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolDivisionChatFromSchoolDivIdAndChatType($schoolDivId, $chatType);
                            $isDeleted = $chat->getIsDeletedFromChatId($chatId);
                            if ($isDeleted > 0) {
                                $isDeleted = 0;
                                if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                    $chat->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
                                }
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $chatTitle = "Students of " . $divName;
                            $chatType = "fixed_student_division";
                            $chatDescription = "";
                            $chatImageLink = $divImageLink;
                            $addUsers = true;
                            $firstMessageStudentFirebaseId = $division->getFirstMessageStudentFirebaseIdFromSchoolDivId($schoolDivId);
                            $studentChatRoom = $this->getStudentChatRoomFromSchoolDivId($schoolDivId);
                            $chat->createFixedSchoolDivisionChat($schoolId, $schoolDivId, $studentChatRoom, $chatTitle,
                                $chatType, $chatDescription, $chatImageLink, $addUsers,
                                $userPrimeId, $userAccountId, $userSubAccountType, $firstMessageStudentFirebaseId);
                        }
                    } else {
                        /* Do nothing */
                    }
                }

                if ($currentHasGuardianChatRoom > 0) {
                    if ($hasGuardianChatRoom > 0) {
                        /* Do nothing */
                    } else {
                        /* Turn off chat */
                        $chatType = "fixed_guardian_division";
                        if ($chat->checkIfSchoolDivisionChatExistsFromSchoolDivIdAndChatType($schoolDivId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolDivisionChatFromSchoolDivIdAndChatType($schoolDivId, $chatType);
                            $isDeleted = 1;
                            if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                $chat->notifyChatUsersOfChatDeletedFromChatId($chatId, $schoolId);
                            }
                        }
                    }
                } else {
                    if ($hasGuardianChatRoom > 0) {
                        $chatType = "fixed_guardian_division";
                        if ($chat->checkIfSchoolDivisionChatExistsFromSchoolDivIdAndChatType($schoolDivId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolDivisionChatFromSchoolDivIdAndChatType($schoolDivId, $chatType);
                            $isDeleted = $chat->getIsDeletedFromChatId($chatId);
                            if ($isDeleted > 0) {
                                $isDeleted = 0;
                                if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                    $chat->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
                                }
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $chatTitle = "Parents of " . $divName;
                            $chatType = "fixed_guardian_division";
                            $chatDescription = "";
                            $chatImageLink = $divImageLink;
                            $guardianChatRoom = $this->getGuardianChatRoomFromSchoolDivId($schoolDivId);
                            $addUsers = true;
                            $firstMessageGuardianFirebaseId = $division->getFirstMessageGuardianFirebaseIdFromSchoolDivId($schoolDivId);
                            $chat->createFixedSchoolDivisionChat($schoolId, $schoolDivId, $guardianChatRoom, $chatTitle,
                                $chatType, $chatDescription, $chatImageLink, $addUsers,
                                $userPrimeId, $userAccountId, $userSubAccountType, $firstMessageGuardianFirebaseId);
                        }
                    } else {
                        /* Do nothing */
                    }
                }

                return true;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllDivisions($isDeleted)
    {
        try {
            $queryListOfDivisions = "SELECT * FROM school_div where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfDivisions = array();
            $user = new user();
            $classes = new classes();
            $school = new school();

            $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
            while ($row = mysqli_fetch_array($resultListOfDivisions)) {

                $schoolDivId = $row['school_div_id'];
                $schoolId = $row['school_id'];
                $schoolClassId = $row['school_class_id'];
                $autoAttendance = $row['auto_attendance'];

                $divAbb = $row['div_abb'];
                $divImageLink = $row['div_image_link'];
                $divHasImage = $row['div_has_image'];
                $divName = $row['div_name'];
                $hasLectureAttendance = $row['has_lecture_attendance'];
                $classTeacherSelected = $row['class_teacher_selected'];
                $divisionMonitorSelected = $row['division_monitor_selected'];
                $divisionMonitorsCanReviewNews = $row['division_monitors_can_review_news'];
                $sendDailyTimetableNotificationBeforeHours = $row['send_daily_timetable_notification_before_hours'];
                $setRollNumbersManually = $row['set_roll_numbers_manually'];
                $rollNumbersBasedOnLastName = $row['roll_numbers_based_on_last_name'];

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];

                array_push($responseListOfDivisions, array(
                    'school_div_id' => $schoolDivId,
                    'auto_attendance' => $autoAttendance,
                    'school_div_abb' => $divAbb,
                    'school_div_image_link' => $divImageLink,
                    'school_div_has_image' => $divHasImage,
                    'school_div_name' => $divName,
                    'has_lecture_attendance' => $hasLectureAttendance,
                    'class_teacher_selected' => $classTeacherSelected,
                    'division_monitor_selected' => $divisionMonitorSelected,
                    'division_monitors_can_review_news' => $divisionMonitorsCanReviewNews,
                    'send_daily_timetable_notification_before_hours' => $sendDailyTimetableNotificationBeforeHours,
                    'set_roll_numbers_manually' => $setRollNumbersManually,
                    'roll_numbers_based_on_last_name' => $rollNumbersBasedOnLastName,

                    'school_id' => $schoolId,
                    'school_title' => $schoolTitle,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,

                    'school_class_id' => $schoolClassId,
                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

                    'is_deleted' => $isDeleted,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfDivisions)) {
                return $responseListOfDivisions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfClassDivisions($isDeleted, $schoolClassId)
    {
        try {
            $queryListOfDivisions = "SELECT * FROM school_div where is_deleted = $isDeleted and 
            school_class_id = $schoolClassId ORDER BY date_created DESC;";
            $responseListOfDivisions = array();
            $user = new user();
            $classes = new classes();
            $school = new school();

            $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
            while ($row = mysqli_fetch_array($resultListOfDivisions)) {

                $schoolDivId = $row['school_div_id'];
                $schoolId = $row['school_id'];
                $schoolClassId = $row['school_class_id'];
                $autoAttendance = $row['auto_attendance'];

                $divAbb = $row['div_abb'];
                $divImageLink = $row['div_image_link'];
                $divHasImage = $row['div_has_image'];
                $divName = $row['div_name'];
                $hasLectureAttendance = $row['has_lecture_attendance'];
                $classTeacherSelected = $row['class_teacher_selected'];
                $divisionMonitorSelected = $row['division_monitor_selected'];
                $divisionMonitorsCanReviewNews = $row['division_monitors_can_review_news'];
                $sendDailyTimetableNotificationBeforeHours = $row['send_daily_timetable_notification_before_hours'];
                $setRollNumbersManually = $row['set_roll_numbers_manually'];
                $rollNumbersBasedOnLastName = $row['roll_numbers_based_on_last_name'];

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];

                array_push($responseListOfDivisions, array(
                    'school_div_id' => $schoolDivId,
                    'auto_attendance' => $autoAttendance,
                    'school_div_abb' => $divAbb,
                    'school_div_image_link' => $divImageLink,
                    'school_div_has_image' => $divHasImage,
                    'school_div_name' => $divName,
                    'has_lecture_attendance' => $hasLectureAttendance,
                    'class_teacher_selected' => $classTeacherSelected,
                    'division_monitor_selected' => $divisionMonitorSelected,
                    'division_monitors_can_review_news' => $divisionMonitorsCanReviewNews,
                    'send_daily_timetable_notification_before_hours' => $sendDailyTimetableNotificationBeforeHours,
                    'set_roll_numbers_manually' => $setRollNumbersManually,
                    'roll_numbers_based_on_last_name' => $rollNumbersBasedOnLastName,

                    'school_id' => $schoolId,
                    'school_title' => $schoolTitle,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,

                    'school_class_id' => $schoolClassId,
                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

                    'is_deleted' => $isDeleted,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfDivisions)) {
                return $responseListOfDivisions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolDivisions($isDeleted, $schoolId)
    {
        try {
            $responseListOfDivisions = array();
            $responseListOfDivisionHeaders = array();

            $classes = new classes();
            $division = new division();
            $timetable = new timetable();
            $subject = new subject();
            $teacher = new teacher();
            $classTeacher = new classTeacher();

            $queryListOfDivisionHeaders = "SELECT DISTINCT school_class_id FROM school_div 
            where is_deleted = $isDeleted and school_id = $schoolId;";

            $resultListOfDivisionHeaders = mysqli_query($this->con, $queryListOfDivisionHeaders);
            while ($row = mysqli_fetch_array($resultListOfDivisionHeaders)) {
                $schoolClassId = $row['school_class_id'];
                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                array_push($responseListOfDivisionHeaders, array(
                    '1' => $schoolClassName
                ));
            }

            $queryListOfDivisions = "SELECT school_div_id, school_class_id, div_abb, div_image_link, div_has_image, div_name,
            class_teacher_selected, division_monitor_selected, has_student_chat_room, has_guardian_chat_room FROM school_div 
            where is_deleted = $isDeleted and school_id = $schoolId ORDER BY date_created DESC;";

            $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
            while ($row = mysqli_fetch_array($resultListOfDivisions)) {
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];

                $divAbb = $row['div_abb'];
                $divImageLink = $row['div_image_link'];
                $divHasImage = $row['div_has_image'];
                $divName = $row['div_name'];
                $classTeacherSelected = $row['class_teacher_selected'];
                $divisionMonitorSelected = $row['division_monitor_selected'];

                $hasStudentChatRoom = $row['has_student_chat_room'];
                $hasGuardianChatRoom = $row['has_guardian_chat_room'];

                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);

                $numberOfStudents = $division->getNumberOfStudentsFromSchoolDivId($schoolDivId);
                $numberOfTeachers = $division->getNumberOfTeachersFromSchoolDivId($schoolDivId);

                $date = getTodayDate();
                $timetableId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $date);
                if ($timetable->checkIfLectureIsInProcessFromTimetableId($timetableId)) {
                    $timetableDailyId = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableId);
                    $subjectId = $timetable->getSubjectIdFromTimetableDailyId($timetableDailyId);
                    $teacherId = $timetable->getTeacherIdFromTimetableDailyId($timetableDailyId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                    $currentLectureTitle = $subjectTitle . " - " . $teacherName;
                    $hasCurrentLecture = 1;
                } else {
                    $currentLectureTitle = "";
                    $hasCurrentLecture = 0;
                }

                if ($classTeacherSelected > 0) {
                    $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId);
                    $classTeacherTeacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                    $classTeacherTeacherName = $teacher->getTeacherNameFromTeacherId($classTeacherTeacherId);
                } else {
                    $classTeacherTeacherName = "";
                }

                if ($divisionMonitorSelected > 0) {
                    $divisionMonitorNames = $division->getDivisionMonitorNamesFromSchoolDivId($schoolDivId);
                } else {
                    $divisionMonitorNames = "";
                }

                array_push($responseListOfDivisions, array(
                    '1' => $schoolDivId,
                    '2' => $schoolClassName,
                    '3' => $divName,
                    '4' => $divHasImage,
                    '5' => $divImageLink,
                    '6' => $divAbb,

                    '7' => $numberOfStudents,
                    '8' => $numberOfTeachers,

                    '9' => $hasStudentChatRoom,
                    'a' => $hasGuardianChatRoom,

                    'b' => $hasCurrentLecture,
                    'c' => $currentLectureTitle,

                    'd' => $classTeacherSelected,
                    'e' => $classTeacherTeacherName,

                    'f' => $divisionMonitorSelected,
                    'g' => $divisionMonitorNames
                ));
            }

            if (isset($responseListOfDivisions) && (isset($responseListOfDivisionHeaders))
            ) {
                $json = array('divisions' => $responseListOfDivisions,
                    'headers' => $responseListOfDivisionHeaders
                );
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualDivision($schoolDivisionId)
    {
        try {
            $user = new user();
            $school = new school();
            $classes = new classes();
            $classTeacher = new classTeacher();
            $teacher = new teacher;

            $queryDivision = "select school_id, school_class_id, auto_attendance, div_abb, div_image_link, div_has_image, div_name,
            has_lecture_attendance, division_monitors_can_review_news, send_daily_timetable_notification_before_hours,
            roll_numbers_based_on_last_name, division_monitor_selected, is_deleted,
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type, date_created,
            date_modified, track_student_location_during_school_hours, has_student_chat_room, has_guardian_chat_room,
            div_description, default_attendance_present from school_div where school_div_id = $schoolDivisionId limit 1;";
            $responseDivision = array();
            $resultDivision = mysqli_query($this->con, $queryDivision);
            while ($row = mysqli_fetch_array($resultDivision)) {
                $schoolId = $row['school_id'];
                $schoolClassId = $row['school_class_id'];
                $autoAttendance = $row['auto_attendance'];
                $divAbb = $row['div_abb'];
                $divImageLink = $row['div_image_link'];
                $divHasImage = $row['div_has_image'];
                $divName = $row['div_name'];
                $hasLectureAttendance = $row['has_lecture_attendance'];
                $divisionMonitorsCanReviewNews = $row['division_monitors_can_review_news'];
                $sendDailyTimetableNotificationBeforeHours = $row['send_daily_timetable_notification_before_hours'];
                $rollNumbersBasedOnLastName = $row['roll_numbers_based_on_last_name'];

                $divisionMonitorSelected = $row['division_monitor_selected'];
                $isDeleted = $row['is_deleted'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];
                $trackStudentLocationDuringSchoolHours = $row['track_student_location_during_school_hours'];
                $hasStudentChatRoom = $row['has_student_chat_room'];
                $hasGuardianChatRoom = $row['has_guardian_chat_room'];
                $divDescription = $row['div_description'];
                $defaultAttendancePresent = $row['default_attendance_present'];

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                $classAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                $classImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);
                $classHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                $className = $classes->getClassNameFromSchoolClassId($schoolClassId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                if ($classTeacher->schoolDivExitsInClassTeacher($schoolDivisionId)) {
                    $classTeacherSelected = 1;
                    $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivisionId);
                    $classTeacherTeacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                    $classTeacherTeacherName = $teacher->getTeacherNameFromTeacherId($classTeacherTeacherId);
                    $classTeacherTeacherAbb = $teacher->getTeacherAbbFromTeacherId($classTeacherTeacherId);
                    $classTeacherTeacherHasImage = $teacher->getTeacherHasImageFromTeacherId($classTeacherTeacherId);
                    if ($classTeacherTeacherHasImage > 0) {
                        $classTeacherTeacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($classTeacherTeacherId);
                    } else {
                        $classTeacherTeacherImageLink = "";
                    }
                } else {
                    $classTeacherSelected = 0;
                    $classTeacherTeacherId = 0;
                    $classTeacherTeacherName = "";
                    $classTeacherTeacherAbb = "";
                    $classTeacherTeacherHasImage = 0;
                    $classTeacherTeacherImageLink = "";
                }

                $responseDivision = array(
                    '1' => $divName,
                    '2' => $divAbb,
                    '3' => $divHasImage,
                    '4' => $divImageLink,

                    '5' => $schoolClassId,
                    '6' => $className,
                    '7' => $classAbb,
                    '8' => $classHasImage,
                    '9' => $classImageLink,

                    'a' => $schoolId,
                    'b' => $schoolName,
                    'c' => $schoolAbb,
                    'd' => $schoolHasImage,
                    'e' => $schoolImageLink,

                    'f' => $divisionMonitorSelected,

                    'g' => $hasStudentChatRoom,
                    'h' => $hasGuardianChatRoom,
                    'i' => $autoAttendance,
                    'j' => $trackStudentLocationDuringSchoolHours,
                    'k' => $hasLectureAttendance,
                    'l' => $sendDailyTimetableNotificationBeforeHours,
                    'm' => $classTeacherSelected,
                    'n' => $divisionMonitorsCanReviewNews,
                    'o' => $rollNumbersBasedOnLastName,

                    'p' => $isDeleted,

                    'q' => $createdByUserName,
                    'r' => $createdByUserHasImage,
                    's' => $createdByUserAbb,
                    't' => $createdByUserImageLink,
                    'u' => $createdByUserSubAccountType,
                    'v' => $dateCreated,
                    'w' => $dateModified,
                    'x' => $divDescription,

                    'y' => $classTeacherTeacherId,
                    'z' => $classTeacherTeacherName,
                    'a1' => $classTeacherTeacherAbb,
                    'a2' => $classTeacherTeacherHasImage,
                    'a3' => $classTeacherTeacherImageLink,
                    'a4' => $defaultAttendancePresent
                );
            }

            if (isset($responseDivision)) {
                return $responseDivision;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addRemoveDivisionMonitor($divisionMonitorId, $schoolDivisionId, $studentId,
                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $division = new division();
        $news = new news();
        if ($divisionMonitorId != 0) {
            $isDeleted = $this->getIsDeletedFromDivisionMonitorId($divisionMonitorId);
            if ($isDeleted > 0) {
                $newIsDeleted = 0;
                if ($division->setIsDeletedFromDivisionMonitorId($newIsDeleted, $divisionMonitorId)) {
                    $division->notifyStudentAndGuardianOfDivisionMonitorAppointmentFromStudentId($studentId, $schoolDivisionId);
                    $division->notifyStudentsAndGuardiansOfDivisionMonitorAppointmentFromStudentId($studentId, $schoolDivisionId);

                    $news->makeStudentNewsAuthoriser($studentId, $schoolDivisionId);

                    $classTeacher = new classTeacher();
                    if ($classTeacher->schoolDivExitsInClassTeacher($schoolDivisionId)) {
                        $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivisionId);
                        $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                        $division->notifyClassTeacherOfDivisionMonitorAppointment($studentId, $teacherId, $schoolDivisionId);
                    }
                    return true;
                } else {
                    return false;
                }
            } else {
                $newIsDeleted = 1;
                if ($this->setIsDeletedFromDivisionMonitorId($newIsDeleted, $divisionMonitorId)) {

                    $news->removeStudentAsNewsAuthoriser($studentId, $schoolDivisionId);

                    $this->notifyStudentAndGuardianOfDivisionMonitorRemovalFromStudentId($studentId, $schoolDivisionId);
                    $classTeacher = new classTeacher();
                    if ($classTeacher->schoolDivExitsInClassTeacher($schoolDivisionId)) {
                        $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivisionId);
                        $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                        $division->notifyClassTeacherOfDivisionMonitorRemoval($studentId, $teacherId, $schoolDivisionId);
                    }
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            $isDeleted = 0;
            $schoolId = $this->getSchoolIdFromSchoolDivId($schoolDivisionId);
            $schoolClassId = $this->getSchoolClassIdFromSchoolDivId($schoolDivisionId);
            $stmt = $this->con->prepare("INSERT INTO division_monitor (student_id,school_div_id,school_id,school_class_id,
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type, is_deleted, 
            date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiiiiisiss", $studentId, $schoolDivisionId, $schoolId, $schoolClassId, $userPrimeId,
                $userAccountId, $userSubAccountType, $isDeleted, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $stmt->close();
                $division->notifyStudentAndGuardianOfDivisionMonitorAppointmentFromStudentId($studentId, $schoolDivisionId);
                $division->notifyStudentsAndGuardiansOfDivisionMonitorAppointmentFromStudentId($studentId, $schoolDivisionId);

                $news->makeStudentNewsAuthoriser($studentId, $schoolDivisionId);

                $classTeacher = new classTeacher();
                if ($classTeacher->schoolDivExitsInClassTeacher($schoolDivisionId)) {
                    $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivisionId);
                    $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                    $division->notifyClassTeacherOfDivisionMonitorAppointment($studentId, $teacherId, $schoolDivisionId);
                }
                return true;
            } else {
                echo $stmt->error;
                $stmt->close();
                return false;
            }
        }
    }

    public function listOfAllDivisionMonitors($isDeleted)
    {
        try {
            $queryListOfDivisions = "SELECT * FROM division_monitor where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfDivisions = array();
            $user = new user();
            $classes = new classes();
            $school = new school();
            $student = new student();

            $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
            while ($row = mysqli_fetch_array($resultListOfDivisions)) {
                $divisionMonitorId = $row['division_monitor_id'];

                $schoolDivisionId = $row['school_div_id'];
                $schoolId = $row['school_id'];
                $schoolClassId = $row['school_class_id'];
                $studentId = $row['student_id'];

                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);

                $schoolDivisionName = $this->getDivisionNameFromSchoolDivisionId($schoolDivisionId);
                $schoolDivisionAbb = $this->getDivisionAbbFromSchoolDivisionId($schoolDivisionId);
                $schoolDivisionHasImage = $this->getDivisionHasImageFromSchoolDivisionId($schoolDivisionId);
                $schoolDivisionImageLink = $this->getDivisionImageLinkFromSchoolDivisionId($schoolDivisionId);

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];

                array_push($responseListOfDivisions, array(
                    'division_monitor_id' => $divisionMonitorId,

                    'school_division_id' => $schoolDivisionId,
                    'school_division_name' => $schoolDivisionName,
                    'school_division_abb' => $schoolDivisionAbb,
                    'school_division_has_image' => $schoolDivisionHasImage,
                    'school_division_image_link' => $schoolDivisionImageLink,

                    'school_id' => $schoolId,
                    'school_title' => $schoolTitle,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,

                    'student_id' => $studentId,
                    'student_name' => $studentName,
                    'student_abb' => $studentAbb,
                    'student_has_image' => $studentHasImage,
                    'student_image_link' => $studentImageLink,

                    'school_class_id' => $schoolClassId,
                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

                    'is_deleted' => $isDeleted,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfDivisions)) {
                return $responseListOfDivisions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfClassDivisionMonitors($isDeleted, $schoolClassId)
    {
        try {
            $queryListOfDivisions = "SELECT * FROM division_monitor where is_deleted = $isDeleted and school_class_id = $schoolClassId
            ORDER BY date_created DESC;";
            $responseListOfDivisions = array();
            $user = new user();
            $classes = new classes();
            $school = new school();
            $student = new student();

            $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
            while ($row = mysqli_fetch_array($resultListOfDivisions)) {
                $divisionMonitorId = $row['division_monitor_id'];
                $schoolDivisionId = $row['school_div_id'];
                $schoolId = $row['school_id'];
                $schoolClassId = $row['school_class_id'];
                $studentId = $row['student_id'];

                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);

                $schoolDivisionName = $this->getDivisionNameFromSchoolDivisionId($schoolDivisionId);
                $schoolDivisionAbb = $this->getDivisionAbbFromSchoolDivisionId($schoolDivisionId);
                $schoolDivisionHasImage = $this->getDivisionHasImageFromSchoolDivisionId($schoolDivisionId);
                $schoolDivisionImageLink = $this->getDivisionImageLinkFromSchoolDivisionId($schoolDivisionId);

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];

                array_push($responseListOfDivisions, array(
                    'division_monitor_id' => $divisionMonitorId,

                    'school_division_id' => $schoolDivisionId,
                    'school_division_name' => $schoolDivisionName,
                    'school_division_abb' => $schoolDivisionAbb,
                    'school_division_has_image' => $schoolDivisionHasImage,
                    'school_division_image_link' => $schoolDivisionImageLink,

                    'school_id' => $schoolId,
                    'school_title' => $schoolTitle,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,

                    'student_id' => $studentId,
                    'student_name' => $studentName,
                    'student_abb' => $studentAbb,
                    'student_has_image' => $studentHasImage,
                    'student_image_link' => $studentImageLink,

                    'school_class_id' => $schoolClassId,
                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

                    'is_deleted' => $isDeleted,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfDivisions)) {
                return $responseListOfDivisions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolDivisionMonitors($isDeleted, $schoolId)
    {
        try {
            $queryListOfDivisions = "SELECT * FROM division_monitor where is_deleted = $isDeleted and school_id = $schoolId
            ORDER BY date_created DESC;";
            $responseListOfDivisions = array();
            $user = new user();
            $classes = new classes();
            $school = new school();
            $student = new student();

            $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
            while ($row = mysqli_fetch_array($resultListOfDivisions)) {
                $divisionMonitorId = $row['division_monitor_id'];

                $schoolDivisionId = $row['school_div_id'];
                $schoolId = $row['school_id'];
                $schoolClassId = $row['school_class_id'];
                $studentId = $row['student_id'];

                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                $schoolClassName = $classes->getClassNameFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);

                $schoolDivisionName = $this->getDivisionNameFromSchoolDivisionId($schoolDivisionId);
                $schoolDivisionAbb = $this->getDivisionAbbFromSchoolDivisionId($schoolDivisionId);
                $schoolDivisionHasImage = $this->getDivisionHasImageFromSchoolDivisionId($schoolDivisionId);
                $schoolDivisionImageLink = $this->getDivisionImageLinkFromSchoolDivisionId($schoolDivisionId);

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];

                array_push($responseListOfDivisions, array(
                    'division_monitor_id' => $divisionMonitorId,

                    'school_division_id' => $schoolDivisionId,
                    'school_division_name' => $schoolDivisionName,
                    'school_division_abb' => $schoolDivisionAbb,
                    'school_division_has_image' => $schoolDivisionHasImage,
                    'school_division_image_link' => $schoolDivisionImageLink,

                    'school_id' => $schoolId,
                    'school_title' => $schoolTitle,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,

                    'student_id' => $studentId,
                    'student_name' => $studentName,
                    'student_abb' => $studentAbb,
                    'student_has_image' => $studentHasImage,
                    'student_image_link' => $studentImageLink,

                    'school_class_id' => $schoolClassId,
                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

                    'is_deleted' => $isDeleted,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfDivisions)) {
                return $responseListOfDivisions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfDivisionMonitors($isDeleted, $schoolDivisionId)
    {
        try {
            $queryListOfDivisionMonitors = "SELECT division_monitor_id,student_id FROM division_monitor 
            where is_deleted = $isDeleted and school_div_id = $schoolDivisionId ORDER BY date_created DESC;";
            $responseListOfDivisionMonitors = array();
            $student = new student();
            $user = new user();

            $resultListOfDivisionMonitors = mysqli_query($this->con, $queryListOfDivisionMonitors);
            while ($row = mysqli_fetch_array($resultListOfDivisionMonitors)) {
                $divisionMonitorId = $row['division_monitor_id'];
                $studentId = $row['student_id'];

                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = "";
                } else {
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                    $studentImageLink = "";
                }

                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);

                $studentUserOnline = $user->getUserOnlineFromUserId($studentUserId);
                if ($studentUserOnline > 0) {
                    $studentUserLastSeen = "Online";
                } else {
                    $studentUserLastSeen = $user->getUserLastSeen($studentUserId);
                    $studentUserLastSeen = getTimeAgo($studentUserLastSeen);
                }

                array_push($responseListOfDivisionMonitors, array(
                    '1' => $divisionMonitorId,
                    '2' => $studentName,
                    '3' => $studentAbb,
                    '4' => $studentHasImage,
                    '5' => $studentImageLink,
                    '6' => $studentUserSubAccountType,
                    '7' => $studentRollNumber,
                    '8' => $studentUserOnline,
                    '9' => $studentUserLastSeen
                ));
            }

            if (isset($responseListOfDivisionMonitors)) {
                return $responseListOfDivisionMonitors;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectSchoolTeacherDivisions($userAccountId)
    {
        try {
            $division = new division();
            $isDeleted = 0;
            $queryListOfDivisions = "SELECT DISTINCT school_div_id FROM school_div_teachers where is_deleted = $isDeleted 
            and teacher_id = $userAccountId;";
            $responseListOfDivisions = array();

            $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
            while ($row = mysqli_fetch_array($resultListOfDivisions)) {
                $schoolDivId = $row['school_div_id'];
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                } else {
                    $divisionImageLink = "";
                }

                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $divisionDescription = "";

                array_push($responseListOfDivisions, array(
                    '1' => $schoolDivId,
                    '2' => $divisionName,
                    '3' => $divisionDescription,
                    '4' => $divisionHasImage,
                    '5' => $divisionImageLink,
                    '6' => $divisionAbb
                ));
            }

            if (isset($responseListOfDivisions)) {
                return $responseListOfDivisions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectTeacherClassDivisions($userAccountId, $schoolClassId)
    {
        try {
            $division = new division();

            $isDeleted = 0;
            $queryListOfDivisions = "SELECT DISTINCT school_div_id FROM school_div_teachers where is_deleted = $isDeleted 
            and teacher_id = $userAccountId;";
            $responseListOfDivisions = array();

            $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
            while ($row = mysqli_fetch_array($resultListOfDivisions)) {
                $schoolDivId = $row['school_div_id'];
                $currentSchoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
                if ($currentSchoolClassId == $schoolClassId) {
                    $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    if ($divisionHasImage > 0) {
                        $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    } else {
                        $divisionImageLink = "";
                    }

                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $divisionDescription = "";

                    array_push($responseListOfDivisions, array(
                        '1' => $schoolDivId,
                        '2' => $divisionName,
                        '3' => $divisionDescription,
                        '4' => $divisionHasImage,
                        '5' => $divisionImageLink,
                        '6' => $divisionAbb
                    ));
                }
            }

            if (isset($responseListOfDivisions)) {
                return $responseListOfDivisions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function promoteDivisionToExStudentBatch($schoolDivId)
    {
        try {

            /*Remove teachers*/
            $isDeleted = 0;
            $division = new division();
            $queryListOfDivTeachers = "select school_div_teacher_id
                    from school_div_teachers where is_deleted = $isDeleted and school_div_id = $schoolDivId 
                    order by date_created;";
            $resultListOfDivTeachers = mysqli_query($this->con, $queryListOfDivTeachers);
            while ($row = mysqli_fetch_array($resultListOfDivTeachers)) {
                $schoolDivTeacherId = $row['school_div_teacher_id'];
                $division->setIsDeletedFromSchoolDivTeacherId(1, $schoolDivTeacherId);
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectSchoolSubjectTeacherDivisions($userAccountId)
    {
        try {
            $division = new division();
            $subject = new subject();

            $responseListOfDivisions = array();

            $isDeleted = 0;
            $queryListOfDivisions = "SELECT school_div_id, subject_id FROM school_div_teachers where is_deleted = $isDeleted 
            and teacher_id = $userAccountId;";
            $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
            while ($row = mysqli_fetch_array($resultListOfDivisions)) {
                $schoolDivId = $row['school_div_id'];
                $subjectId = $row['subject_id'];
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                } else {
                    $divisionImageLink = "";
                }

                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $divisionDescription = $subject->getSubjectTitleFromSubjectId($subjectId);

                array_push($responseListOfDivisions, array(
                    '1' => $schoolDivId,
                    '2' => $divisionName,
                    '3' => $divisionDescription,
                    '4' => $divisionHasImage,
                    '5' => $divisionImageLink,
                    '6' => $divisionAbb
                ));
            }

            if (isset($responseListOfDivisions)) {
                return $responseListOfDivisions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setIsPromotedToExStudentFromSchoolDivId($isPromotedToExStudent, $schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE school_div SET is_promoted_to_ex_student = ?, date_modified = ? 
            WHERE school_div.school_div_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isPromotedToExStudent, $dateModified, $schoolDivId);
            if ($stmt->execute()) {
                $stmt->fetch();
                $stmt->close();
                return true;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createDivisionImage($schoolDivId, $title, $imageLink,
                                        $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("insert into school_div_images (school_div_id, title, image_link, is_deleted, 
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,date_created,
            date_modified) VALUES (?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("issiiisss", $schoolDivId, $title, $imageLink, $isDeleted, $userPrimeId,
                $userAccountId,$userSubAccountType,$dateCreated,$dateCreated);
            if($stmt->execute()){
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function updateDivisionImage($schoolDivImageId, $title, $imageLink, $isDeleted,
                                        $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("update school_div_images set title = ?, image_link = ?, 
            is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? where school_div_images.school_div_image_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssiiissi", $title, $imageLink, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateModified, $schoolDivImageId);
            if($stmt->execute()){
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfDivisionImages($isDeleted, $schoolDivId)
    {
        try {
            $responseListOfDivisionImages = array();
            $queryListOfDivisionImages = "select school_div_image_id, title, image_link 
            from school_div_images where is_deleted = $isDeleted and school_div_id = $schoolDivId 
            order by date_modified desc;";
            $resultListOfDivisionImages = mysqli_query($this->con, $queryListOfDivisionImages);
            while ($row = mysqli_fetch_array($resultListOfDivisionImages)) {
                array_push($responseListOfDivisionImages, array(
                    '1' => $row['school_div_image_id'],
                    '2' => $row['title'],
                    '3' => $row['image_link']
                ));
            }

            if (isset($responseListOfDivisionImages)) {
                return $responseListOfDivisionImages;
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private function studentExistsInSchoolDivisionMonitor($schoolDivisionId, $studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT division_monitor_id FROM division_monitor 
            WHERE school_div_id = ? AND student_id = ?;");
            $stmt->bind_param("ii", $schoolDivisionId, $studentId);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    // user existed
                    $stmt->close();
                    return true;
                } else {
                    // user not existed
                    $stmt->close();
                    return false;
                }
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromDivisionMonitorId($newIsDeleted, $divisionMonitorId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE division_monitor SET is_deleted = ?,date_modified = ? 
            WHERE division_monitor.division_monitor_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $newIsDeleted, $dateModified, $divisionMonitorId);
            if ($stmt->execute()) {
                $stmt->bind_result($result);
                $stmt->fetch();
                $stmt->close();
                return true;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDivisionMonitorIdFromSchoolDivisionIdAndStudentId($schoolDivisionId, $studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT division_monitor_id FROM division_monitor 
            WHERE school_div_id = ? AND student_id;");
            $stmt->bind_param("ii", $schoolDivisionId, $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($divisionMonitorId);
                $stmt->fetch();
                $stmt->close();
                return $divisionMonitorId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromDivisionMonitorId($divisionMonitorId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM division_monitor WHERE division_monitor_id = ?;");
            $stmt->bind_param("i", $divisionMonitorId);
            if ($stmt->execute()) {
                $stmt->bind_result($isDeleted);
                $stmt->fetch();
                $stmt->close();
                return $isDeleted;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentIdFromDivisionMonitorId($divisionMonitorId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM division_monitor WHERE division_monitor_id = ?;");
            $stmt->bind_param("i", $divisionMonitorId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentId);
                $stmt->fetch();
                $stmt->close();
                return $studentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolDivIdFromDivisionMonitorId($divisionMonitorId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM division_monitor WHERE division_monitor_id = ?;");
            $stmt->bind_param("i", $divisionMonitorId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolDivId);
                $stmt->fetch();
                $stmt->close();
                return $schoolDivId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private function notifyStudentAndGuardianOfDivisionMonitorAppointmentFromStudentId($studentId, $schoolDivisionId)
    {
        $classes = new classes();
        $student = new student();
        $schoolClassId = $this->getSchoolClassIdFromSchoolDivId($schoolDivisionId);
        $startTime = $classes->getAcademicYearStartFromSchoolClassId($schoolClassId);
        $endTime = $classes->getAcademicYearEndFromSchoolClassId($schoolClassId);

        $schoolId = $student->getSchoolIdFromStudentId($studentId);
        $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

        $divisionName = $this->getDivisionNameFromSchoolDivisionId($schoolDivisionId);
        $divisionMonitorsCanReviewNews = $this->getDivisionMonitorsCanReviewNewsFromSchoolDivisionId($schoolDivisionId);

        $startTime = new DateTime($startTime);
        $startTime = strtotime($startTime);

        $endTime = new DateTime($endTime);
        $endTime = strtotime($endTime);

        $timeRightNow = getServerTimeComplete();
        $timeRightNow = new DateTime($timeRightNow);
        $timeRightNow = strtotime($timeRightNow);

        if ($startTime <= $timeRightNow and $timeRightNow <= $endTime) {
            /* SMS NOT SENT */
            $user = new user();
            $school = new school();
            $student = new student();
            $guardian = new guardian();
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $userId = $user->getUserIdFromPrimeId($userPrimeId);
            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "Sc";
            $sendSms = false;
            $studentName = $student->getStudentNameFromStudentId($studentId);
            $smsText = "";
            $isPrime = true;
            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "moderate";
            $typeId = "division_monitor_appointment";
            $lines = array();
            $groupTag = "school";

            $contentTitle = "Congratulations ! You have been appointed as Class Monitor of " . $divisionName;
            $notificationType = 0; // normal
            if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
                $hasLargeIcon = true;
                $largeIconImageLink = $school->getPrimeSchoolImage($schoolId);
            } else {
                $hasLargeIcon = false;
                $largeIconImageLink = "";
            }

            $bigText = "";
            $imageLink = "";

            if ($divisionMonitorsCanReviewNews > 0) {
                $contentText = "You can now review unpublished news articles submitted by your classmates and choose to publish it or not.";
            } else {
                $contentText = "";
            }

            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                $userId, $userPrimeId, $studentId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            /* Guardian */
            $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
            $contentTitle = "Congratulations !" . $studentName . " has been appointed as class monitor of " . $divisionName;
            if ($divisionMonitorsCanReviewNews > 0) {
                $contentText = $studentName . " can now review unpublished news articles submitted by classmates and choose to publish it or not.";
            } else {
                $contentText = "";
            }

            switch ($numberOfGuardians) {
                case 0: {
                    /* Do nothing */
                }
                    break;

                case 1: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }
                    break;

                case 2: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }
                    break;

                case 3: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                    $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                    $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                    $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }
                    break;

                case 4: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                    $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                    $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                    $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianFourId = $guardian->getGuardianFourIdFromStudentId($studentId);
                    $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                    $guardianFourUserId = $user->getUserIdFromPrimeId($guardianFourUserPrimeId);
                    $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianFourUserId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                }
                    break;

                default: {
                    /* Do nothing */
                }
                    break;
            }
        }
    }

    private function notifyStudentsAndGuardiansOfDivisionMonitorAppointmentFromStudentId($divisionMonitorStudentId, $schoolDivisionId)
    {
        /* Student Notification */
        $isDeleted = 0;
        $queryListOfStudentsSchoolDivision = "select student_id, prime_id, user_sub_account_type from prime_students 
        where school_div_id = $schoolDivisionId and is_deleted = $isDeleted;";
        $resultListOfStudentsSchoolDivision = mysqli_query($this->con, $queryListOfStudentsSchoolDivision);
        while ($row = mysqli_fetch_array($resultListOfStudentsSchoolDivision)) {
            $studentId = $row['student_id'];
            if ($divisionMonitorStudentId == $studentId) {
                /* Do nothing */
            } else {
                $userPrimeId = $row['prime_id'];
                $userSubAccountType = $row['user_sub_account_type'];
                $this->sendNotificationToStudentAndGuardiansOfDivisionMonitorAppointmentFromStudentId($studentId, $schoolDivisionId,
                    $userPrimeId, $userSubAccountType);
            }

        }
    }

    private function notifyStudentAndGuardianOfDivisionMonitorRemovalFromStudentId($studentId, $schoolDivisionId)
    {
        $classes = new classes();
        $student = new student();
        $schoolClassId = $this->getSchoolClassIdFromSchoolDivId($schoolDivisionId);
        $startTime = $classes->getAcademicYearStartFromSchoolClassId($schoolClassId);
        $endTime = $classes->getAcademicYearEndFromSchoolClassId($schoolClassId);

        $schoolId = $student->getSchoolIdFromStudentId($studentId);
        $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

        $divisionName = $this->getDivisionNameFromSchoolDivisionId($schoolDivisionId);
        $divisionMonitorsCanReviewNews = $this->getDivisionMonitorsCanReviewNewsFromSchoolDivisionId($schoolDivisionId);

        $startTime = new DateTime($startTime);
        $startTime = strtotime($startTime);

        $endTime = new DateTime($endTime);
        $endTime = strtotime($endTime);

        $timeRightNow = getServerTimeComplete();
        $timeRightNow = new DateTime($timeRightNow);
        $timeRightNow = strtotime($timeRightNow);

        if ($startTime <= $timeRightNow and $timeRightNow <= $endTime) {
            /* SMS NOT SENT */
            $user = new user();
            $school = new school();
            $student = new student();
            $guardian = new guardian();
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $userId = $user->getUserIdFromPrimeId($userPrimeId);
            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "Sc";
            $sendSms = false;
            $studentName = $student->getStudentNameFromStudentId($studentId);
            $smsText = "";
            $isPrime = true;
            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "moderate";
            $typeId = "division_monitor_appointment";
            $lines = array();
            $groupTag = "school";

            $contentTitle = "You are no longer the class monitor of " . $divisionName;
            $notificationType = 0; // normal
            if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
                $hasLargeIcon = true;
                $largeIconImageLink = $school->getPrimeSchoolImage($schoolId);
            } else {
                $hasLargeIcon = false;
                $largeIconImageLink = "";
            }

            $bigText = "";
            $imageLink = "";

            if ($divisionMonitorsCanReviewNews > 0) {
                $contentText = "You will no longer be able to review unpublished news articles.";
            } else {
                $contentText = "";
            }

            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                $userId, $userPrimeId, $studentId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            /* Guardian */
            $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
            $contentTitle = $studentName . " is no longer the class monitor of " . $divisionName;
            if ($divisionMonitorsCanReviewNews > 0) {
                $contentText = "";
            } else {
                $contentText = "";
            }

            switch ($numberOfGuardians) {
                case 0: {
                    /* Do nothing */
                }
                    break;

                case 1: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }
                    break;

                case 2: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }
                    break;

                case 3: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                    $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                    $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                    $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }
                    break;

                case 4: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                    $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                    $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                    $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianFourId = $guardian->getGuardianFourIdFromStudentId($studentId);
                    $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                    $guardianFourUserId = $user->getUserIdFromPrimeId($guardianFourUserPrimeId);
                    $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianFourUserId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                }
                    break;

                default: {
                    /* Do nothing */
                }
                    break;
            }
        }
    }

    private function sendNotificationToStudentAndGuardiansOfDivisionMonitorAppointmentFromStudentId($studentId, $schoolDivisionId, $userPrimeId, $userSubAccountType)
    {
        $classes = new classes();
        $student = new student();
        $schoolClassId = $this->getSchoolClassIdFromSchoolDivId($schoolDivisionId);
        $startTime = $classes->getAcademicYearStartFromSchoolClassId($schoolClassId);
        $endTime = $classes->getAcademicYearEndFromSchoolClassId($schoolClassId);

        $schoolId = $student->getSchoolIdFromStudentId($studentId);

        $divisionName = $this->getDivisionNameFromSchoolDivisionId($schoolDivisionId);
        $divisionMonitorsCanReviewNews = $this->getDivisionMonitorsCanReviewNewsFromSchoolDivisionId($schoolDivisionId);

        $startTime = new DateTime($startTime);
        $startTime = strtotime($startTime);

        $endTime = new DateTime($endTime);
        $endTime = strtotime($endTime);

        $timeRightNow = getServerTimeComplete();
        $timeRightNow = new DateTime($timeRightNow);
        $timeRightNow = strtotime($timeRightNow);

        if ($startTime <= $timeRightNow and $timeRightNow <= $endTime) {
            /* SMS NOT SENT */
            $user = new user();
            $school = new school();
            $student = new student();
            $guardian = new guardian();
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $userId = $user->getUserIdFromPrimeId($userPrimeId);
            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "Sc";
            $sendSms = false;
            $studentName = $student->getStudentNameFromStudentId($studentId);
            $smsText = "";
            $isPrime = true;
            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "moderate";
            $typeId = "division_monitor_appointment";
            $lines = array();
            $groupTag = "school";

            $contentTitle = $studentName . " has been appointed as monitor of division " . $divisionName;

            if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
                $hasLargeIcon = true;
                $largeIconImageLink = $school->getPrimeSchoolImage($schoolId);
            } else {
                $hasLargeIcon = false;
                $largeIconImageLink = "";
            }

            if ($student->getStudentHasImageFromStudentId($studentId) > 0) {
                $notificationType = 1; // image
                $imageLink = $student->getStudentImageLinkFromStudentId($studentId);
            } else {
                $notificationType = 0; // normal
                $imageLink = "";
            }

            $bigText = "";

            if ($divisionMonitorsCanReviewNews > 0) {
                $contentText = $studentName . " can now review unpublished news articles submitted by classmates and choose to publish them or not.";
            } else {
                $contentText = "";
            }

            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                $userId, $userPrimeId, $studentId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            /* Guardian */
            $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);

            switch ($numberOfGuardians) {
                case 0: {
                    /* Do nothing */
                }
                    break;

                case 1: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }
                    break;

                case 2: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }
                    break;

                case 3: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                    $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                    $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                    $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
                }
                    break;

                case 4: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                    $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                    $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                    $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                    $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                    $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                    $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                    $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                    $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                    $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                    $guardianFourId = $guardian->getGuardianFourIdFromStudentId($studentId);
                    $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                    $guardianFourUserId = $user->getUserIdFromPrimeId($guardianFourUserPrimeId);
                    $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                    $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                        $guardianFourUserId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType,
                        $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                        $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                        $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                }
                    break;

                default: {
                    /* Do nothing */
                }
                    break;
            }
        }
    }

    public function getNumberOfStudentsFromSchoolDivId($schoolDivId)
    {
        try {
            $isDeleted = 0;
            $queryListOfStudentsInDivision = "SELECT student_id FROM prime_students where is_deleted = $isDeleted and school_div_id = $schoolDivId
            ORDER BY date_created DESC;";
            $iterator = 0;

            $resultListOfStudentsInDivision = mysqli_query($this->con, $queryListOfStudentsInDivision);
            while ($row = mysqli_fetch_array($resultListOfStudentsInDivision)) {
                $iterator++;
            }
            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfTeachersFromSchoolDivId($schoolDivId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT DISTINCT teacher_id FROM school_div_teachers WHERE school_div_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $schoolDivId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTeachers = $stmt->num_rows;
                $stmt->close();
                return $numberOfTeachers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSendDailyTimetableNotificationBeforeHoursFromSchoolDivId($schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("SELECT send_daily_timetable_notification_before_hours FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($sendDailyTimetableNotificationBeforeHours);
                $stmt->fetch();
                $stmt->close();
                return $sendDailyTimetableNotificationBeforeHours;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsDeletedFromSchoolDivId($schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($isDeleted);
                $stmt->fetch();
                $stmt->close();
                return $isDeleted;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDivisionMonitorsCanReviewNewsFromSchoolDivisionId($schoolDivisionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT division_monitors_can_review_news FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivisionId);
            if ($stmt->execute()) {
                $stmt->bind_result($divisionMonitorsCanReviewNews);
                $stmt->fetch();
                $stmt->close();
                return $divisionMonitorsCanReviewNews;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDefaultAttendancePresentFromSchoolDivId($schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("SELECT default_attendance_present 
            FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($defaultAttendancePresent);
                $stmt->fetch();
                $stmt->close();
                return $defaultAttendancePresent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasStudentChatRoomFromSchoolDivId($schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_student_chat_room FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasStudentChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $hasStudentChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasGuardianChatRoomFromSchoolDivId($schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_guardian_chat_room FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasGuardianChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $hasGuardianChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentChatRoomFromSchoolDivId($schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_chat_room FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $studentChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuardianChatRoomFromSchoolDivId($schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guardian_chat_room FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($guardianChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $guardianChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDivisionMonitorSelectedFromSchoolDivId($schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("SELECT division_monitor_selected FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($divisionMonitorSelected);
                $stmt->fetch();
                $stmt->close();
                return $divisionMonitorSelected;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getClassTeacherSelectedFromSchoolDivId($schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_teacher_selected FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($classTeacherSelected);
                $stmt->fetch();
                $stmt->close();
                return $classTeacherSelected;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDivisionMonitorCanReviewNewsFromSchoolDivId($schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("SELECT division_monitors_can_review_news FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($divisionMonitorCanReviewNews);
                $stmt->fetch();
                $stmt->close();
                return $divisionMonitorCanReviewNews;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getAutoAttendanceFromSchoolDivId($schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("SELECT auto_attendance FROM school_div WHERE school_div_id = ?;");
            $stmt->bind_param("i", $schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($autoAttendance);
                $stmt->fetch();
                $stmt->close();
                return $autoAttendance;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectClassDivisions($selectId)
    {
        try {
            $isDeleted = 0;
            $queryListOfDivisions = "SELECT school_div_id, div_name, div_has_image, div_image_link, div_abb, div_description 
            FROM school_div where is_deleted = $isDeleted and school_class_id = $selectId ORDER BY date_created DESC;";
            $responseListOfDivisions = array();

            $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
            while ($row = mysqli_fetch_array($resultListOfDivisions)) {
                $schoolDivId = $row['school_div_id'];
                $divisionName = $row['div_name'];
                $divisionHasImage = $row['div_has_image'];
                $divisionImageLink = $row['div_image_link'];
                $divisionAbb = $row['div_abb'];
                $divisionDescription = $row['div_description'];

                array_push($responseListOfDivisions, array(
                    '1' => $schoolDivId,
                    '2' => $divisionName,
                    '3' => $divisionDescription,
                    '4' => $divisionHasImage,
                    '5' => $divisionImageLink,
                    '6' => $divisionAbb
                ));
            }

            if (isset($responseListOfDivisions)) {
                return $responseListOfDivisions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectSchoolDivisions($selectId)
    {
        try {
            $isDeleted = 0;
            $queryListOfDivisions = "SELECT school_div_id, div_name, div_has_image, div_image_link, div_abb, div_description
            FROM school_div where is_deleted = $isDeleted and school_id = $selectId ORDER BY date_created DESC;";
            $responseListOfDivisions = array();

            $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
            while ($row = mysqli_fetch_array($resultListOfDivisions)) {
                $schoolDivId = $row['school_div_id'];
                $divisionName = $row['div_name'];
                $divisionHasImage = $row['div_has_image'];
                $divisionImageLink = $row['div_image_link'];
                $divisionAbb = $row['div_abb'];
                $divisionDescription = $row['div_description'];

                array_push($responseListOfDivisions, array(
                    '1' => $schoolDivId,
                    '2' => $divisionName,
                    '3' => $divisionDescription,
                    '4' => $divisionHasImage,
                    '5' => $divisionImageLink,
                    '6' => $divisionAbb
                ));
            }

            if (isset($responseListOfDivisions)) {
                return $responseListOfDivisions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllDivisions()
    {
        try {
            $isDeleted = 0;
            $queryListOfDivisions = "SELECT school_div_id, div_name, div_has_image, div_image_link, div_abb, div_description
            FROM school_div where is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfDivisions = array();

            $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
            while ($row = mysqli_fetch_array($resultListOfDivisions)) {
                $schoolDivId = $row['school_div_id'];
                $divisionName = $row['div_name'];
                $divisionHasImage = $row['div_has_image'];
                $divisionImageLink = $row['div_image_link'];
                $divisionAbb = $row['div_abb'];
                $divisionDescription = $row['div_description'];

                array_push($responseListOfDivisions, array(
                    '1' => $schoolDivId,
                    '2' => $divisionName,
                    '3' => $divisionDescription,
                    '4' => $divisionHasImage,
                    '5' => $divisionImageLink,
                    '6' => $divisionAbb
                ));
            }

            if (isset($responseListOfDivisions)) {
                return $responseListOfDivisions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDivisionMonitorNamesFromSchoolDivId($schoolDivId)
    {
        try {
            $student = new student();
            $isDeleted = 0;
            $queryListOfDivisionMonitorsOfDivision = "SELECT student_id FROM division_monitor where is_deleted = $isDeleted and school_div_id = $schoolDivId
            ORDER BY date_created DESC;";
            $nameOfDivisionMonitors = "";
            $iterator = 0;
            $resultListOfDivisionMonitorsOfDivision = mysqli_query($this->con, $queryListOfDivisionMonitorsOfDivision);
            while ($row = mysqli_fetch_array($resultListOfDivisionMonitorsOfDivision)) {
                $studentId = $row['student_id'];
                $studentName = $student->getStudentNameFromStudentId($studentId);
                $nameOfDivisionMonitors = $nameOfDivisionMonitors . ", " . $studentName;
                $iterator++;
            }
            $nameOfDivisionMonitors = "(" . $iterator . ") " . $nameOfDivisionMonitors;
            return $nameOfDivisionMonitors;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfTeacherHasSchoolDivId($noticeSchoolDivId, $userAccountId)
    {
        $isDeleted = 0;
        $stmt = $this->con->prepare("SELECT school_div_teacher_id FROM school_div_teachers WHERE school_div_id = ? AND teacher_id = ? AND is_deleted = ?;");
        $stmt->bind_param("iii", $noticeSchoolDivId, $userAccountId, $isDeleted);
        if ($stmt->execute()) {
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return true;
            } else {
                // user not existed
                $stmt->close();
                return false;
            }
        } else {
            $stmt->close();
            return false;
        }
    }

    public function checkIfStudentIsDivisionMonitorFromStudentId($schoolDivId, $studentId)
    {
        $isDeleted = 0;
        $stmt = $this->con->prepare("SELECT division_monitor_id FROM division_monitor WHERE school_div_id = ? 
        AND student_id = ? AND is_deleted = ?;");
        $stmt->bind_param("iii", $schoolDivId, $studentId, $isDeleted);
        if ($stmt->execute()) {
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                return true;
            } else {
                // user not existed
                $stmt->close();
                return false;
            }
        } else {
            $stmt->close();
            return false;
        }
    }

    private function notifyClassTeacherOfDivisionMonitorAppointment($studentId, $teacherId, $schoolDivId)
    {
        $teacher = new teacher();
        $division = new division();
        $user = new user();
        $school = new school();
        $classTeacher = new classTeacher();
        $classes = new classes();
        $student = new student();

        $schoolClassId = $this->getSchoolClassIdFromSchoolDivId($schoolDivId);
        $startTime = $classes->getAcademicYearStartFromSchoolClassId($schoolClassId);
        $endTime = $classes->getAcademicYearEndFromSchoolClassId($schoolClassId);

        $startTime = new DateTime($startTime);
        $startTime = strtotime($startTime);

        $endTime = new DateTime($endTime);
        $endTime = strtotime($endTime);

        $timeRightNow = getServerTimeComplete();
        $timeRightNow = new DateTime($timeRightNow);
        $timeRightNow = strtotime($timeRightNow);

        if ($startTime <= $timeRightNow and $timeRightNow <= $endTime) {
            $typeId = "division_monitor_appointment";

            $divisionName = $this->getDivisionNameFromSchoolDivisionId($schoolDivId);
            $divisionMonitorsCanReviewNews = $this->getDivisionMonitorsCanReviewNewsFromSchoolDivisionId($schoolDivId);

            $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
            $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
            $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);

            $studentName = $student->getStudentNameFromStudentId($studentId);

            $contentTitle = $studentName . " has been appointed as monitor of division " . $divisionName;
            if ($divisionMonitorsCanReviewNews > 0) {
                $contentText = $studentName . " can now review unpublished news articles submitted by classmates and choose to publish them or not.";
            } else {
                $contentText = "";
            }

            if ($student->getStudentHasImageFromStudentId($studentId) > 0) {
                $messageHasImage = 1; // image
                $messageImageLink = $student->getStudentImageLinkFromStudentId($studentId);
            } else {
                $messageHasImage = 0; // normal
                $messageImageLink = "";
            }

            $userIsPrime = true;
            if ($division->getDivisionHasImageFromSchoolDivisionId($schoolDivId) > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $schoolId = $user->getSchoolIdFromUserPrimeId($teacherUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $classTeacher->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $teacherUserId,
                $userIsPrime, $teacherUserPrimeId, $teacherId,
                $teacherUserSubAccountType);
        }
    }

    private function notifyClassTeacherOfDivisionMonitorRemoval($studentId, $teacherId, $schoolDivId)
    {
        $teacher = new teacher();
        $division = new division();
        $user = new user();
        $school = new school();
        $classTeacher = new classTeacher();
        $classes = new classes();
        $student = new student();

        $schoolClassId = $this->getSchoolClassIdFromSchoolDivId($schoolDivId);
        $startTime = $classes->getAcademicYearStartFromSchoolClassId($schoolClassId);
        $endTime = $classes->getAcademicYearEndFromSchoolClassId($schoolClassId);

        $startTime = new DateTime($startTime);
        $startTime = strtotime($startTime);

        $endTime = new DateTime($endTime);
        $endTime = strtotime($endTime);

        $timeRightNow = getServerTimeComplete();
        $timeRightNow = new DateTime($timeRightNow);
        $timeRightNow = strtotime($timeRightNow);

        if ($startTime <= $timeRightNow and $timeRightNow <= $endTime) {
            $typeId = "division_monitor_appointment";

            $divisionName = $this->getDivisionNameFromSchoolDivisionId($schoolDivId);

            $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
            $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
            $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);

            $studentName = $student->getStudentNameFromStudentId($studentId);

            $contentTitle = $studentName . " has been removed as monitor of division " . $divisionName;
            $contentText = "";

            if ($student->getStudentHasImageFromStudentId($studentId) > 0) {
                $messageHasImage = 1; // image
                $messageImageLink = $student->getStudentImageLinkFromStudentId($studentId);
            } else {
                $messageHasImage = 0; // normal
                $messageImageLink = "";
            }

            $userIsPrime = true;
            if ($division->getDivisionHasImageFromSchoolDivisionId($schoolDivId) > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $schoolId = $user->getSchoolIdFromUserPrimeId($teacherUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            $classTeacher->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $teacherUserId,
                $userIsPrime, $teacherUserPrimeId, $teacherId,
                $teacherUserSubAccountType);
        }
    }

    private function setIsDeletedFromSchoolDivTeacherId($isDeleted, $schoolDivTeacherId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE school_div_teachers SET is_deleted = ?, date_modified = ? 
            WHERE school_div_teachers.school_div_teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $schoolDivTeacherId);
            if ($stmt->execute()) {
                $stmt->fetch();
                $stmt->close();
                return true;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

