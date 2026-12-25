<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class timetable
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'user.php';
        require_once 'session.php';
        require_once 'teacher.php';
        require_once 'subject.php';
        require_once 'feedback.php';
        require_once 'classroom.php';
        require_once 'holiday.php';
        require_once 'chapter.php';
        require_once 'division.php';
        require_once 'student.php';
        require_once 'guardian.php';
        require_once 'contacts.php';
        require_once 'subscription.php';
        require_once 'attendance.php';
        require_once 'employees.php';
        require_once 'school.php';
        require_once 'notifications.php';


        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function getLectureIsOverFromTimetableDailyId($timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_over FROM timetable_daily WHERE timetable_daily_id = ?;");
            $stmt->bind_param("i", $timetableDailyId);
            if ($stmt->execute()) {
                $stmt->bind_result($isOver);
                $stmt->fetch();
                $stmt->close();
                return $isOver;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLectureIsInProcessFromTimetableDailyId($timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_in_process FROM timetable_daily WHERE timetable_daily_id = ?;");
            $stmt->bind_param("i", $timetableDailyId);
            if ($stmt->execute()) {
                $stmt->bind_result($isInProcess);
                $stmt->fetch();
                $stmt->close();
                return $isInProcess;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDateFromTimetableId($timetableId)
    {
        try {
            $stmt = $this->con->prepare("SELECT timetable_date FROM timetable WHERE timetable_id = ?;");
            $stmt->bind_param("i", $timetableId);
            if ($stmt->execute()) {
                $stmt->bind_result($date);
                $stmt->fetch();
                $stmt->close();
                return $date;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolDivIdFromTimetableId($timetableId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM timetable WHERE timetable_id = ?;");
            $stmt->bind_param("i", $timetableId);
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

    public function getHasStartedFromTimetableId($timetableId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_started FROM timetable WHERE timetable_id = ?;");
            $stmt->bind_param("i", $timetableId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasStarted);
                $stmt->fetch();
                $stmt->close();
                return $hasStarted;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfLecturesFromTimetableId($timetableId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_lectures FROM timetable WHERE timetable_id = ?;");
            $stmt->bind_param("i", $timetableId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfLectures);
                $stmt->fetch();
                $stmt->close();
                return $numberOfLectures;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolIdFromTimetableId($timetableId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM timetable WHERE timetable_id = ?;");
            $stmt->bind_param("i", $timetableId);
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

    public function getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $date)
    {
        try {
            $stmt = $this->con->prepare("SELECT timetable_id FROM timetable WHERE school_div_id = ? AND timetable_date = '$date';");
            $stmt->bind_param("i", $schoolDivId);
            if ($stmt->execute()) {
                $stmt->bind_result($timetableId);
                $stmt->fetch();
                $stmt->close();
                return $timetableId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStartTimeFromTimetableDailyId($timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT start_time FROM timetable_daily WHERE timetable_daily_id = ?;");
            $stmt->bind_param("i", $timetableDailyId);
            if ($stmt->execute()) {
                $stmt->bind_result($startTime);
                $stmt->fetch();
                $stmt->close();
                return $startTime;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getEndTimeFromTimetableDailyId($timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT end_time FROM timetable_daily WHERE timetable_daily_id = ?;");
            $stmt->bind_param("i", $timetableDailyId);
            if ($stmt->execute()) {
                $stmt->bind_result($endTime);
                $stmt->fetch();
                $stmt->close();
                return $endTime;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsOverFromTimetableDailyId($timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_over FROM timetable_daily WHERE timetable_daily_id = ?;");
            $stmt->bind_param("i", $timetableDailyId);
            if ($stmt->execute()) {
                $stmt->bind_result($isOver);
                $stmt->fetch();
                $stmt->close();
                return $isOver;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getDayNumberFromDate($date)
    {
        $day = new DateTime($date);
        $day = $day->format('l');

        switch (strtolower($day)) {
            case "monday": {
            }
                return 0;

            case "tuesday": {
            }
                return 1;

            case "wednesday": {
            }
                return 2;

            case "thursday": {
            }
                return 3;

            case "friday": {
            }
                return 4;

            case "saturday": {
            }
                return 5;

            case "sunday": {
            }
                return 6;
        }
        return null;
    }

    public function getNonDeletedTimetableTemplateIdFromDayNumberAndClassDivId($dayNumber, $schoolDivId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT timetable_template_id FROM timetable_template 
            WHERE day_number = ? AND school_div_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $dayNumber, $schoolDivId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($timetableTemplateId);
                $stmt->fetch();
                $stmt->close();
                return $timetableTemplateId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setPeriodNumberWithTimetableDailyId($periodNumber, $timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE timetable_daily SET period_number = ?, date_modified = ? 
            WHERE timetable_daily.timetable_daily_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $periodNumber, $dateModified, $timetableDailyId);
            //Executing the statement
            if ($stmt->execute()) {
                //Closing the statement
                $stmt->close();
                return true;
            } else {
                //Closing the statement
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setHasStartedWithTimetableId($hasStarted, $timetableId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE timetable SET has_started = ?, date_modified = ? 
            WHERE timetable.timetable_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $hasStarted, $dateModified, $timetableId);
            //Executing the statement
            if ($stmt->execute()) {
                //Closing the statement
                $stmt->close();
                return true;
            } else {
                //Closing the statement
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setPeriodNumberWithTimetableTemplateId($periodNumber, $timetableTemplateId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE timetable_template SET period_number = ?, date_modified = ? 
            WHERE timetable_template.timetable_template_id = ?;");
            $dateModified = getServerTimeComplete();

            $stmt->bind_param("isi", $periodNumber, $dateModified, $timetableTemplateId);
            //Executing the statement
            if ($stmt->execute()) {
                //Closing the statement
                $stmt->close();
                return true;
            } else {
                //Closing the statement
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setStartTimeWithTimetableId($startTime, $timetableId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE timetable SET start_time = ?, date_modified = ? 
            WHERE timetable.timetable_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $startTime, $dateModified, $timetableId);
            //Executing the statement
            //Executing the statement
            if ($stmt->execute()) {
                //Closing the statement
                $stmt->close();
                return true;
            } else {
                //Closing the statement
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setEndTimeWithTimetableId($endTime, $timetableId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE timetable SET end_time = ?, date_modified = ? WHERE timetable.timetable_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $endTime, $dateModified, $timetableId);
            //Executing the statement
            if ($stmt->execute()) {
                //Closing the statement
                $stmt->close();
                return true;
            } else {
                //Closing the statement
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setNumberOfLecturesWithTimetableId($numberOfLectures, $timetableId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE timetable SET number_of_lectures = ?, date_modified = ? 
            WHERE timetable.timetable_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $numberOfLectures, $dateModified, $timetableId);
            //Executing the statement
            if ($stmt->execute()) {
                //Closing the statement
                $stmt->close();
                return true;
            } else {
                //Closing the statement
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function resetPeriodNumberFromTimetableId($timetableId)
    {
        try {
            $timetable = new timetable();

            $isDeleted = 0;

            $queryListOfTimetableDaily = "select timetable_daily_id, start_time, end_time from timetable_daily 
            where is_deleted = $isDeleted and timetable_id = $timetableId order by start_time asc;";
            $resultListOfTimetableDaily = mysqli_query($this->con, $queryListOfTimetableDaily);

            $periodNumber = 1;
            $endTime = "";
            while ($row = mysqli_fetch_array($resultListOfTimetableDaily)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $startTime = $row['start_time'];
                $endTime = $row['end_time'];

                $timetable->setPeriodNumberWithTimetableDailyId($periodNumber, $timetableDailyId);
                if ($periodNumber == 1) {
                    $timetable->setStartTimeWithTimetableId($startTime, $timetableId);
                }

                $periodNumber++;
            }

            $timetable->setEndTimeWithTimetableId($endTime, $timetableId);
            $periodNumber = $periodNumber - 1;
            $timetable->setNumberOfLecturesWithTimetableId($periodNumber, $timetableId);
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
        }
    }

    public function resetPeriodNumberTimetableTemplateFromSchoolDivIdAndDayNumber($schoolDivId, $dayNumber)
    {
        try {
            $isDeleted = 0;

            $queryListOfTimetableTemplate = "select timetable_template_id from timetable_template 
            where is_deleted = $isDeleted and school_div_id = $schoolDivId and day_number = $dayNumber 
            order by start_time asc;";
            $resultListOfTimetableTemplate = mysqli_query($this->con, $queryListOfTimetableTemplate);
            $periodNumber = 1;
            while ($row = mysqli_fetch_array($resultListOfTimetableTemplate)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $this->setPeriodNumberWithTimetableTemplateId($periodNumber, $timetableTemplateId);
                $periodNumber++;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
        }
    }

    public function createDailyTimetable($schoolId, $timetableId, $startTime,
                                         $endTime, $classRoomLocationId, $teacherId, $subjectId, $isBreak,
                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        /* create entry in timetable daily */
        try {
            $stmt = $this->con->prepare("INSERT INTO timetable_daily (start_time, end_time, class_room_location_id, teacher_id, 
            timetable_id, subject_id,school_id,auto_set,is_break,is_deleted,is_over,is_in_process,lecture_notification_sent,
            created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $isOver = 0;
            $isInProcess = 0;
            $lectureNotificationSent = 0;
            $autoSet = 0;

            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("ssiiiiiiiiiiiiisss", $startTime, $endTime, $classRoomLocationId, $teacherId,
                $timetableId, $subjectId, $schoolId, $autoSet, $isBreak, $isDeleted, $isOver, $isInProcess, $lectureNotificationSent,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                if ($isBreak > 0) {
                    /*Do nothing*/
                } else {
                    $timetableDailyId = mysqli_insert_id($this->con);
                    $schoolDivId = $this->getSchoolDivIdFromTimetableId($timetableId);
                    $session = new session();
                    $sessionDate = $startTime;
                    $sessionDate = new DateTime($sessionDate);
                    $sessionDate = $sessionDate->format("Y-m-d");
                    $sessionNumber = $this->getSessionNumberFromTimetableDailyIdSubjectIdAndSchoolDivId($timetableDailyId, $subjectId, $schoolDivId, $schoolId);
                    $session->createSession($schoolId, $sessionDate, $sessionNumber, $schoolDivId, $subjectId, $teacherId, $timetableDailyId);
                }
                $stmt->close();
                $this->resetPeriodNumberFromTimetableId($timetableId);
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

    public function createAutomatedDailyTimetable($timetableTemplateId, $schoolId, $timetableId, $startTime,
                                                  $endTime, $classRoomLocationId, $teacherId, $subjectId, $isBreak,
                                                  $userPrimeId, $userAccountId, $userSubAccountType)
    {
        /* create entry in timetable daily */
        try {
            $stmt = $this->con->prepare("INSERT INTO timetable_daily (start_time, end_time, class_room_location_id, teacher_id, 
            timetable_id, subject_id,school_id,auto_set,is_break,is_deleted,is_over,is_in_process,lecture_notification_sent,
            created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $isOver = 0;
            $isInProcess = 0;
            $lectureNotificationSent = 0;
            $autoSet = 1;
            $dateCreated = getServerTimeComplete();

            $timetable = new timetable();
            $timetableDate = $timetable->getDateFromTimetableId($timetableId);

            $startTime = $timetableDate . " " . $startTime;
            $startTime = new DateTime($startTime);
            $startTime = $startTime->format('Y-m-d H:i:s.u');

            $endTime = $timetableDate . " " . $endTime;
            $endTime = new DateTime($endTime);
            $endTime = $endTime->format('Y-m-d H:i:s.u');

            $stmt->bind_param("ssiiiiiiiiiiiiisss", $startTime, $endTime, $classRoomLocationId, $teacherId,
                $timetableId, $subjectId, $schoolId, $autoSet, $isBreak, $isDeleted, $isOver, $isInProcess, $lectureNotificationSent,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $timetableDailyId = mysqli_insert_id($this->con);
                if ($isBreak > 0) {
                    /*Do nothing*/
                } else {
                    $schoolDivId = $this->getSchoolDivIdFromTimetableId($timetableId);
                    $session = new session();
                    $sessionDate = $startTime;
                    $sessionDate = new DateTime($sessionDate);
                    $sessionDate = $sessionDate->format("Y-m-d");
                    $sessionNumber = $this->getSessionNumberFromTimetableDailyIdSubjectIdAndSchoolDivId($timetableDailyId, $subjectId, $schoolDivId, $schoolId);
                    $session->createSession($schoolId, $sessionDate, $sessionNumber, $schoolDivId, $subjectId, $teacherId, $timetableDailyId);
                }
                $stmt->close();
                $this->resetPeriodNumberFromTimetableId($timetableId);
                $stmt = $this->con->prepare("INSERT INTO timetable_daily_template (timetable_daily_id, timetable_template_id,
                timetable_id) VALUES (?,?,?);");
                $stmt->bind_param("iii", $timetableDailyId, $timetableTemplateId, $timetableId);
                $stmt->execute();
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

    public function createTeacherDailyTimetable($schoolId, $timetableId, $startTime,
                                                $endTime, $classRoomLocationId, $teacherId, $subjectId, $isBreak, $schoolDivId,
                                                $userPrimeId, $userAccountId, $userSubAccountType)
    {
        /* create entry in timetable daily */
        $oldTimetableDate = $this->getDateFromTimetableId($timetableId);
        $newTimetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $oldTimetableDate);

        try {
            $stmt = $this->con->prepare("INSERT INTO timetable_daily (start_time, end_time, class_room_location_id, teacher_id, 
            timetable_id,subject_id,school_id,auto_set,is_break,is_deleted,is_over,is_in_process,lecture_notification_sent,
            created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $isOver = 0;
            $isInProcess = 0;
            $lectureNotificationSent = 0;
            $autoSet = 0;

            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("ssiiiiiiiiiiiiisss", $startTime, $endTime, $classRoomLocationId, $teacherId,
                $newTimetableId, $subjectId, $schoolId, $autoSet, $isBreak, $isDeleted, $isOver, $isInProcess, $lectureNotificationSent,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                if ($isBreak > 0) {
                    /*Do nothing*/
                } else {
                    $timetableDailyId = mysqli_insert_id($this->con);
                    $session = new session();
                    $sessionDate = $startTime;
                    $sessionDate = new DateTime($sessionDate);
                    $sessionDate = $sessionDate->format("Y-m-d");
                    $sessionNumber = $this->getSessionNumberFromTimetableDailyIdSubjectIdAndSchoolDivId($timetableDailyId, $subjectId, $schoolDivId, $schoolId);
                    $session->createSession($schoolId, $sessionDate, $sessionNumber, $schoolDivId, $subjectId, $teacherId, $timetableDailyId);
                }
                $stmt->close();
                /* Reset both old and new */
                $this->resetPeriodNumberFromTimetableId($timetableId);
                $this->resetPeriodNumberFromTimetableId($newTimetableId);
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

    public function updateDailyTimetable($timetableDailyId, $timetableId,
                                         $startTime, $endTime, $classRoomLocationId,
                                         $teacherId, $subjectId, $isBreak, $isDeleted,
                                         $userPrimeId, $userAccountId, $userSubAccountType)
    {
        if ($this->getLectureIsOverFromTimetableDailyId($timetableDailyId) > 0) {
            return false;
        } elseif ($this->getLectureIsInProcessFromTimetableDailyId($timetableDailyId) > 0) {
            return false;
        } else {
            try {
                $timetable = new timetable();
                $timetableDate = $timetable->getDateFromTimetableId($timetableId);

                $startTime = $timetableDate . " " . $startTime;
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('Y-m-d H:i:s.u');

                $endTime = $timetableDate . " " . $endTime;
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('Y-m-d H:i:s.u');

                /* Update main holiday table */
                $stmt = $this->con->prepare("UPDATE timetable_daily SET start_time = ?, end_time = ?, 
                    class_room_location_id = ?, teacher_id = ?, subject_id = ?, is_break = ?, is_deleted = ?,
                    created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                    created_by_user_sub_account_type = ?,date_modified = ? WHERE timetable_daily.timetable_daily_id = ?;");

                $dateModified = getServerTimeComplete();

                $stmt->bind_param("ssiiiiiiissi", $startTime, $endTime, $classRoomLocationId, $teacherId, $subjectId,
                    $isBreak, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $timetableDailyId);
                //Executing the statement
                if ($stmt->execute()) {
                    //Closing the statement
                    $session = new session();
                    $timetable = new timetable();
                    $session->updateSessionFromTimetableDailyId($timetableDailyId, $startTime, $teacherId, $subjectId, $isBreak, $isDeleted);
                    $timetable->resetPeriodNumberFromTimetableId($timetableId);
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

    public function updateTeacherDailyTimetable($timetableId, $timetableDailyId,
                                                $startTime, $endTime, $classRoomLocationId,
                                                $teacherId, $subjectId, $isBreak, $isDeleted, $schoolDivId,
                                                $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $oldSchoolDivId = $this->getSchoolDivIdFromTimetableId($timetableId);
            if ($oldSchoolDivId == $schoolDivId) {
                /* Update main holiday table */
                if ($isDeleted > 0) {
                    if ($this->getLectureIsOverFromTimetableDailyId($timetableDailyId) > 0) {
                        return false;
                    } elseif ($this->getLectureIsInProcessFromTimetableDailyId($timetableDailyId) > 0) {
                        return false;
                    } else {
                        try {
                            $stmt = $this->con->prepare("UPDATE timetable_daily SET start_time = ?, end_time = ?, 
                            class_room_location_id= ?, teacher_id = ?, subject_id = ?, is_break = ?, is_deleted = ?,
                            created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                            created_by_user_sub_account_type = ?,date_modified = ? WHERE timetable_daily.timetable_daily_id = ?;");

                            $dateModified = getServerTimeComplete();

                            $stmt->bind_param("ssiiiiiiissi", $startTime, $endTime, $classRoomLocationId, $teacherId, $subjectId,
                                $isBreak, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $timetableDailyId);
                            //Executing the statement
                            if ($stmt->execute()) {
                                //Closing the statement
                                $stmt->close();
                                $session = new session();
                                $timetable = new timetable();
                                $session->updateSessionFromTimetableDailyId($timetableDailyId, $startTime, $teacherId, $subjectId, $isBreak, $isDeleted);
                                $timetable->resetPeriodNumberFromTimetableId($timetableId);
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
                } else {
                    try {
                        $stmt = $this->con->prepare("UPDATE timetable_daily SET start_time = ?, end_time = ?, 
                        class_room_location_id= ?, teacher_id = ?, subject_id = ?, is_break = ?, is_deleted = ?,
                        created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                        created_by_user_sub_account_type = ?,date_modified = ? WHERE timetable_daily.timetable_daily_id = ?;");

                        $dateModified = getServerTimeComplete();

                        $stmt->bind_param("ssiiiiiiissi", $startTime, $endTime, $classRoomLocationId, $teacherId, $subjectId,
                            $isBreak, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $timetableDailyId);
                        //Executing the statement
                        if ($stmt->execute()) {
                            //Closing the statement
                            $stmt->close();
                            $session = new session();
                            $timetable = new timetable();
                            $session->updateSessionFromTimetableDailyId($timetableDailyId, $startTime, $teacherId, $subjectId, $isBreak, $isDeleted);
                            $timetable->resetPeriodNumberFromTimetableId($timetableId);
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
            } else {
                if ($isDeleted > 0) {
                    if ($this->getLectureIsOverFromTimetableDailyId($timetableDailyId) > 0) {
                        return false;
                    } elseif ($this->getLectureIsInProcessFromTimetableDailyId($timetableDailyId) > 0) {
                        return false;
                    } else {
                        try {
                            $stmt = $this->con->prepare("UPDATE timetable_daily SET start_time = ?, end_time = ?, 
                            class_room_location_id= ?, teacher_id = ?, subject_id = ?, is_break = ?, is_deleted = ?,
                            created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                            created_by_user_sub_account_type = ?,date_modified = ? WHERE timetable_daily.timetable_daily_id = ?;");

                            $dateModified = getServerTimeComplete();

                            $stmt->bind_param("ssiiiiiiissi", $startTime, $endTime, $classRoomLocationId, $teacherId, $subjectId,
                                $isBreak, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $timetableDailyId);
                            //Executing the statement
                            if ($stmt->execute()) {
                                //Closing the statement
                                $stmt->close();
                                $session = new session();
                                $timetable = new timetable();
                                $session->updateSessionFromTimetableDailyId($timetableDailyId, $startTime, $teacherId, $subjectId, $isBreak, $isDeleted);
                                $timetable->resetPeriodNumberFromTimetableId($timetableId);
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
                } else {
                    try {
                        $oldTimetableDate = $this->getDateFromTimetableId($timetableId);
                        $newTimetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $oldTimetableDate);

                        $stmt = $this->con->prepare("INSERT INTO timetable_daily (start_time, end_time, class_room_location_id, teacher_id, 
                        timetable_id, subject_id,school_id,auto_set,is_break,is_deleted,is_over,is_in_process,lecture_notification_sent,
                        created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified) 
                        VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

                        $isDeleted = 0;
                        $isOver = 0;
                        $isInProcess = 0;
                        $lectureNotificationSent = 0;
                        $autoSet = 0;
                        $schoolId = $this->getSchoolIdFromTimetableId($newTimetableId);
                        $dateCreated = getServerTimeComplete();

                        $stmt->bind_param("ssiiiiiiiiiiiiisss", $startTime, $endTime, $classRoomLocationId, $teacherId,
                            $newTimetableId, $subjectId, $schoolId, $autoSet, $isBreak, $isDeleted, $isOver, $isInProcess, $lectureNotificationSent,
                            $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

                        //Executing the statement
                        if ($stmt->execute()) {
                            if ($isBreak > 0) {
                                /*Do nothing*/
                            } else {
                                $timetableDailyId = mysqli_insert_id($this->con);
                                $session = new session();
                                $sessionDate = $startTime;
                                $sessionDate = new DateTime($sessionDate);
                                $sessionDate = $sessionDate->format("Y-m-d");
                                $sessionNumber = $this->getSessionNumberFromTimetableDailyIdSubjectIdAndSchoolDivId($timetableDailyId, $subjectId, $schoolDivId, $schoolId);
                                $session->createSession($schoolId, $sessionDate, $sessionNumber, $schoolDivId, $subjectId, $teacherId, $timetableDailyId);
                            }
                            $stmt->close();
                            /* Reset both old and new */
                            $timetable = new timetable();
                            $timetable->resetPeriodNumberFromTimetableId($timetableId);
                            $timetable->resetPeriodNumberFromTimetableId($newTimetableId);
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
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createTemplateTimetable($schoolId, $schoolDivId, $subjectId, $teacherId, $classRoomLocationId,
                                            $dayNumber, $startTime, $endTime, $isBreak,
                                            $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO timetable_template (school_id,school_div_id,class_room_location_id,subject_id,teacher_id,is_break,
            day_number,start_time, end_time,is_deleted,created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,
            date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $isDeleted = 0;
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiiiiiissiiisss", $schoolId, $schoolDivId, $classRoomLocationId, $subjectId,
                $teacherId, $isBreak, $dayNumber, $startTime, $endTime, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType,
                $dateCreated, $dateCreated);
            if ($stmt->execute()) {
                $stmt->close();
                $this->resetPeriodNumberTimetableTemplateFromSchoolDivIdAndDayNumber($schoolDivId, $dayNumber);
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

    public function updateTemplateTimetable($timetableTemplateId, $schoolDivId, $subjectId, $teacherId,
                                            $classRoomLocationId, $dayNumber, $startTime,
                                            $endTime, $isBreak, $isDeleted,
                                            $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE timetable_template SET start_time = ?, end_time = ?, 
                        class_room_location_id= ?, teacher_id = ?, subject_id = ?, is_break = ?, is_deleted = ?,school_div_id = ?,
                        day_number = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                        created_by_user_sub_account_type = ?,date_modified = ? WHERE timetable_template.timetable_template_id = ?;");

            $dateModified = getServerTimeComplete();

            $stmt->bind_param("ssiiiiiiiiissi", $startTime, $endTime, $classRoomLocationId,
                $teacherId, $subjectId, $isBreak, $isDeleted, $schoolDivId,
                $dayNumber, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateModified, $timetableTemplateId);
            if ($stmt->execute()) {
                $stmt->close();
                $this->resetPeriodNumberTimetableTemplateFromSchoolDivIdAndDayNumber($schoolDivId, $dayNumber);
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

    public function upcomingSchoolTimetable($schoolId)
    {
        $user = new user();
        $teacher = new teacher();
        $todayDate = getTodayDate();

        $timetableDayPlus1Date = new DateTime($todayDate);
        $timetableDayPlus1Date->modify('+1 day');
        $timetableDayPlus1Date = $timetableDayPlus1Date->format('Y-m-d');

        $timetableDayPlus2Date = new DateTime($todayDate);
        $timetableDayPlus2Date->modify('+2 day');
        $timetableDayPlus2Date = $timetableDayPlus2Date->format('Y-m-d');

        $timetableDayPlus3Date = new DateTime($todayDate);
        $timetableDayPlus3Date->modify('+3 day');
        $timetableDayPlus3Date = $timetableDayPlus3Date->format('Y-m-d');

        $timetableDayPlus4Date = new DateTime($todayDate);
        $timetableDayPlus4Date->modify('+4 day');
        $timetableDayPlus4Date = $timetableDayPlus4Date->format('Y-m-d');

        $timetableDayPlus5Date = new DateTime($todayDate);
        $timetableDayPlus5Date->modify('+5 day');
        $timetableDayPlus5Date = $timetableDayPlus5Date->format('Y-m-d');

        $timetableDayPlus6Date = new DateTime($todayDate);
        $timetableDayPlus6Date->modify('+6 day');
        $timetableDayPlus6Date = $timetableDayPlus6Date->format('Y-m-d');

        $timetableDayPlus7Date = new DateTime($todayDate);
        $timetableDayPlus7Date->modify('+7 day');
        $timetableDayPlus7Date = $timetableDayPlus7Date->format('Y-m-d');

        try {
            $isDeleted = 0;
            $subject = new subject();
            $session = new session();
            $classroom = new classroom();
            $chapter = new chapter();
            $division = new division();

            $response = array();
            $responseListOfTodaysLectures = array();
            $responseListOfDayPlus1Lectures = array();
            $responseListOfDayPlus2Lectures = array();
            $responseListOfDayPlus3Lectures = array();
            $responseListOfDayPlus4Lectures = array();
            $responseListOfDayPlus5Lectures = array();
            $responseListOfDayPlus6Lectures = array();
            $responseListOfDayPlus7Lectures = array();

            /*Lecture state
            over = 0
            in_process = 1
            upcoming = 2
            */

            /*today*/
            $isHoliday = 0;
            $queryListOfTodaysTimetableIds = "select timetable_id, school_div_id from timetable 
            where is_holiday = $isHoliday and school_id = $schoolId and timetable_date = '$todayDate' 
            order by start_time asc;";
            $resultListOfTodaysTimetableIds = mysqli_query($this->con, $queryListOfTodaysTimetableIds);
            while ($row = mysqli_fetch_array($resultListOfTodaysTimetableIds)) {
                $timetableId = $row['timetable_id'];
                $schoolDivId = $row['school_div_id'];
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                $queryListOfTodaysLectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time,
                subject_id, teacher_id, class_room_location_id, period_number from timetable_daily 
                where is_deleted = $isDeleted and school_id = $schoolId and timetable_id = $timetableId order by start_time asc;";
                $resultListOfTodaysLectures = mysqli_query($this->con, $queryListOfTodaysLectures);
                while ($row = mysqli_fetch_array($resultListOfTodaysLectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectTitle = "";

                        $teacherName = "";
                        $teacherHasImage = 0;
                        $teacherImageLink = "";
                        $teacherAbb = "";

                        $sessionCreated = 0;
                        $sessionTitle = "";
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                        $sessionNumber = 0;

                        $hasVideoLecture = 0;
                        $videoLectureStatus = 0;

                    } else {
                        $subjectId = $row['subject_id'];
                        $teacherId = $row['teacher_id'];
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                        $hasVideoLecture = $session->getHasVideoLectureFromSessionId($sessionId);

                        // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started
                        if($hasVideoLecture > 0){
                            $videoLectureStatus = $session->getVideoLectureStatusFromSessionId($sessionId);
                        }else{
                            $videoLectureStatus = 0;
                            $hasVideoLectureQuiz = $session->getHasVideoLectureQuizFromSessionId($sessionId);
                            // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started, 3 over, view leaderboard
                            if($hasVideoLectureQuiz > 0){
                                $videoLectureQuizStatus = $session->getVideoLectureQuizStatusFromSessionId($sessionId);
                            }else{
                                $videoLectureQuizStatus = 0;
                                $hasLectureChat = $session->getActivateSessionChatFromSessionId($sessionId);
                                if ($hasLectureChat > 0) {
                                    $lectureChatRoom = $session->getSessionChatRoomFromSessionId($sessionId);
                                }
                            }
                        }


                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                        $classroomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classRoomTitle . " on " . $classroomFloor . " floor.";
                    } else {
                        $classRoomSelected = 0;
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfTodaysLectures, array(
                        '1' => $timetableDailyId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,

                        '7' => $isBreak,
                        '8' => $startTime,
                        '9' => $endTime,
                        'a' => $row['period_number'],
                        'b' => $lectureState,

                        'c' => $chapterSelected,
                        'd' => $chapterTitle,
                        'e' => $chapterPosition,

                        'f' => 1, // is_today

                        'g' => $sessionCreated,
                        'h' => $sessionTitle,

                        'i' => $classRoomSelected,
                        'j' => $classRoomTitle,

                        'k' => $divisionName,
                        'l' => $sessionNumber,
                        'm' => $divisionAbb,

                        'n' => $hasVideoLecture,
                        'o' => $videoLectureStatus
                    ));
                }
            }

            array_push($response, array('lectures' => $responseListOfTodaysLectures,
                'header_name' => "Today"
            ));

            /*DayPlus1 lectures*/
            $isHoliday = 0;
            $queryListOfDayPlus1TimetableIds = "select timetable_id, school_div_id from timetable where is_holiday = $isHoliday 
                    and school_id = $schoolId and timetable_date = '$timetableDayPlus1Date' order by start_time asc;";
            $resultListOfDayPlus1TimetableIds = mysqli_query($this->con, $queryListOfDayPlus1TimetableIds);
            while ($row = mysqli_fetch_array($resultListOfDayPlus1TimetableIds)) {
                $timetableId = $row['timetable_id'];
                $schoolDivId = $row['school_div_id'];
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                $queryListOfDayPlus1Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time 
                ,subject_id, teacher_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id = $timetableId order by start_time asc;";
                $resultListOfDayPlus1Lectures = mysqli_query($this->con, $queryListOfDayPlus1Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus1Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectTitle = "";

                        $teacherName = "";
                        $teacherHasImage = 0;
                        $teacherImageLink = "";
                        $teacherAbb = "";

                        $sessionCreated = 0;
                        $sessionTitle = "";
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                        $sessionNumber = 0;

                        $hasVideoLecture = 0;
                        $videoLectureStatus = 0;

                    } else {
                        $subjectId = $row['subject_id'];
                        $teacherId = $row['teacher_id'];
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                        $hasVideoLecture = $session->getHasVideoLectureFromSessionId($sessionId);

                        // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started
                        if($hasVideoLecture > 0){
                            $videoLectureStatus = $session->getVideoLectureStatusFromSessionId($sessionId);
                        }else{
                            $videoLectureStatus = 0;
                            $hasVideoLectureQuiz = $session->getHasVideoLectureQuizFromSessionId($sessionId);
                            // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started, 3 over, view leaderboard
                            if($hasVideoLectureQuiz > 0){
                                $videoLectureQuizStatus = $session->getVideoLectureQuizStatusFromSessionId($sessionId);
                            }else{
                                $videoLectureQuizStatus = 0;
                                $hasLectureChat = $session->getActivateSessionChatFromSessionId($sessionId);
                                if ($hasLectureChat > 0) {
                                    $lectureChatRoom = $session->getSessionChatRoomFromSessionId($sessionId);
                                }
                            }
                        }

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                        $classroomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classRoomTitle . " on " . $classroomFloor . " floor.";
                    } else {
                        $classRoomSelected = 0;
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfDayPlus1Lectures, array(
                        '1' => $timetableDailyId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,

                        '7' => $isBreak,
                        '8' => $startTime,
                        '9' => $endTime,
                        'a' => $row['period_number'],
                        'b' => $lectureState,

                        'c' => $chapterSelected,
                        'd' => $chapterTitle,
                        'e' => $chapterPosition,

                        'f' => 0, // is_today

                        'g' => $sessionCreated,
                        'h' => $sessionTitle,

                        'i' => $classRoomSelected,
                        'j' => $classRoomTitle,

                        'k' => $divisionName,
                        'l' => $sessionNumber,
                        'm' => $divisionAbb,

                        'n' => $hasVideoLecture,
                        'o' => $videoLectureStatus
                    ));
                }
            }

            $timetableDayPlus1Date = new DateTime($timetableDayPlus1Date);
            $timetableDayPlus1Date = $timetableDayPlus1Date->format("jS, D M");

            array_push($response, array('lectures' => $responseListOfDayPlus1Lectures,
                'header_name' => $timetableDayPlus1Date
            ));

            /*DayPlus2 lectures*/
            $isHoliday = 0;
            $queryListOfDayPlus2TimetableIds = "select timetable_id, school_div_id from timetable where is_holiday = $isHoliday 
                    and school_id = $schoolId and timetable_date = '$timetableDayPlus2Date' order by start_time asc;";
            $resultListOfDayPlus2TimetableIds = mysqli_query($this->con, $queryListOfDayPlus2TimetableIds);
            while ($row = mysqli_fetch_array($resultListOfDayPlus2TimetableIds)) {
                $timetableId = $row['timetable_id'];
                $schoolDivId = $row['school_div_id'];
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                $queryListOfDayPlus2Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, 
                end_time, subject_id, teacher_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                and school_id = $schoolId and timetable_id = $timetableId order by start_time asc;";
                $resultListOfDayPlus2Lectures = mysqli_query($this->con, $queryListOfDayPlus2Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus2Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectTitle = "";

                        $teacherName = "";
                        $teacherHasImage = 0;
                        $teacherImageLink = "";
                        $teacherAbb = "";

                        $sessionCreated = 0;
                        $sessionTitle = "";
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                        $sessionNumber = 0;

                        $hasVideoLecture = 0;
                        $videoLectureStatus = 0;

                    } else {
                        $subjectId = $row['subject_id'];
                        $teacherId = $row['teacher_id'];
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                        $hasVideoLecture = $session->getHasVideoLectureFromSessionId($sessionId);

                        // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started
                        if($hasVideoLecture > 0){
                            $videoLectureStatus = $session->getVideoLectureStatusFromSessionId($sessionId);
                        }else{
                            $videoLectureStatus = 0;
                            $hasVideoLectureQuiz = $session->getHasVideoLectureQuizFromSessionId($sessionId);
                            // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started, 3 over, view leaderboard
                            if($hasVideoLectureQuiz > 0){
                                $videoLectureQuizStatus = $session->getVideoLectureQuizStatusFromSessionId($sessionId);
                            }else{
                                $videoLectureQuizStatus = 0;
                                $hasLectureChat = $session->getActivateSessionChatFromSessionId($sessionId);
                                if ($hasLectureChat > 0) {
                                    $lectureChatRoom = $session->getSessionChatRoomFromSessionId($sessionId);
                                }
                            }
                        }

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                        $classroomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classRoomTitle . " on " . $classroomFloor . " floor.";
                    } else {
                        $classRoomSelected = 0;
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfDayPlus2Lectures, array(
                        '1' => $timetableDailyId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,

                        '7' => $isBreak,
                        '8' => $startTime,
                        '9' => $endTime,
                        'a' => $row['period_number'],
                        'b' => $lectureState,

                        'c' => $chapterSelected,
                        'd' => $chapterTitle,
                        'e' => $chapterPosition,

                        'f' => 0, // is_today

                        'g' => $sessionCreated,
                        'h' => $sessionTitle,

                        'i' => $classRoomSelected,
                        'j' => $classRoomTitle,

                        'k' => $divisionName,
                        'l' => $sessionNumber,
                        'm' => $divisionAbb,

                        'n' => $hasVideoLecture,
                        'o' => $videoLectureStatus
                    ));
                }
            }

            $timetableDayPlus2Date = new DateTime($timetableDayPlus2Date);
            $timetableDayPlus2Date = $timetableDayPlus2Date->format("jS, D M");
            array_push($response, array('lectures' => $responseListOfDayPlus2Lectures,
                'header_name' => $timetableDayPlus2Date
            ));

            /*DayPlus3 lectures*/
            $isHoliday = 0;
            $queryListOfDayPlus3TimetableIds = "select timetable_id, school_div_id from timetable where is_holiday = $isHoliday 
                    and school_id = $schoolId and timetable_date = '$timetableDayPlus3Date' order by start_time asc;";
            $resultListOfDayPlus3TimetableIds = mysqli_query($this->con, $queryListOfDayPlus3TimetableIds);
            while ($row = mysqli_fetch_array($resultListOfDayPlus3TimetableIds)) {
                $timetableId = $row['timetable_id'];
                $schoolDivId = $row['school_div_id'];
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                $queryListOfDayPlus3Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, 
                end_time, subject_id, teacher_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id = $timetableId order by start_time asc;";
                $resultListOfDayPlus3Lectures = mysqli_query($this->con, $queryListOfDayPlus3Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus3Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectTitle = "";

                        $teacherName = "";
                        $teacherHasImage = 0;
                        $teacherImageLink = "";
                        $teacherAbb = "";

                        $sessionCreated = 0;
                        $sessionTitle = "";
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                        $sessionNumber = 0;

                        $hasVideoLecture = 0;
                        $videoLectureStatus = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                        $teacherId = $row['teacher_id'];
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                        $hasVideoLecture = $session->getHasVideoLectureFromSessionId($sessionId);

                        // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started
                        if($hasVideoLecture > 0){
                            $videoLectureStatus = $session->getVideoLectureStatusFromSessionId($sessionId);
                        }else{
                            $videoLectureStatus = 0;
                            $hasVideoLectureQuiz = $session->getHasVideoLectureQuizFromSessionId($sessionId);
                            // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started, 3 over, view leaderboard
                            if($hasVideoLectureQuiz > 0){
                                $videoLectureQuizStatus = $session->getVideoLectureQuizStatusFromSessionId($sessionId);
                            }else{
                                $videoLectureQuizStatus = 0;
                                $hasLectureChat = $session->getActivateSessionChatFromSessionId($sessionId);
                                if ($hasLectureChat > 0) {
                                    $lectureChatRoom = $session->getSessionChatRoomFromSessionId($sessionId);
                                }
                            }
                        }

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                        $classroomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classRoomTitle . " on " . $classroomFloor . " floor.";
                    } else {
                        $classRoomSelected = 0;
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfDayPlus3Lectures, array(
                        '1' => $timetableDailyId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,

                        '7' => $isBreak,
                        '8' => $startTime,
                        '9' => $endTime,
                        'a' => $row['period_number'],
                        'b' => $lectureState,

                        'c' => $chapterSelected,
                        'd' => $chapterTitle,
                        'e' => $chapterPosition,

                        'f' => 0, // is_today

                        'g' => $sessionCreated,
                        'h' => $sessionTitle,

                        'i' => $classRoomSelected,
                        'j' => $classRoomTitle,

                        'k' => $divisionName,
                        'l' => $sessionNumber,
                        'm' => $divisionAbb,

                        'n' => $hasVideoLecture,
                        'o' => $videoLectureStatus
                    ));
                }
            }

            $timetableDayPlus3Date = new DateTime($timetableDayPlus3Date);
            $timetableDayPlus3Date = $timetableDayPlus3Date->format("jS, D M");
            array_push($response, array('lectures' => $responseListOfDayPlus3Lectures,
                'header_name' => $timetableDayPlus3Date
            ));

            /*DayPlus4 lectures*/
            $isHoliday = 0;
            $queryListOfDayPlus4TimetableIds = "select timetable_id, school_div_id from timetable where is_holiday = $isHoliday 
                    and school_id = $schoolId and timetable_date = '$timetableDayPlus4Date' order by start_time asc;";
            $resultListOfDayPlus4TimetableIds = mysqli_query($this->con, $queryListOfDayPlus4TimetableIds);
            while ($row = mysqli_fetch_array($resultListOfDayPlus4TimetableIds)) {
                $timetableId = $row['timetable_id'];
                $schoolDivId = $row['school_div_id'];
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                $queryListOfDayPlus4Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, 
                end_time, subject_id, teacher_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id = $timetableId order by start_time asc;";
                $resultListOfDayPlus4Lectures = mysqli_query($this->con, $queryListOfDayPlus4Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus4Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectTitle = "";

                        $teacherName = "";
                        $teacherHasImage = 0;
                        $teacherImageLink = "";
                        $teacherAbb = "";

                        $sessionCreated = 0;
                        $sessionTitle = "";
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                        $sessionNumber = 0;

                        $hasVideoLecture = 0;
                        $videoLectureStatus = 0;

                    } else {
                        $subjectId = $row['subject_id'];
                        $teacherId = $row['teacher_id'];
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                        $hasVideoLecture = $session->getHasVideoLectureFromSessionId($sessionId);

                        // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started
                        if($hasVideoLecture > 0){
                            $videoLectureStatus = $session->getVideoLectureStatusFromSessionId($sessionId);
                        }else{
                            $videoLectureStatus = 0;
                            $hasVideoLectureQuiz = $session->getHasVideoLectureQuizFromSessionId($sessionId);
                            // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started, 3 over, view leaderboard
                            if($hasVideoLectureQuiz > 0){
                                $videoLectureQuizStatus = $session->getVideoLectureQuizStatusFromSessionId($sessionId);
                            }else{
                                $videoLectureQuizStatus = 0;
                                $hasLectureChat = $session->getActivateSessionChatFromSessionId($sessionId);
                                if ($hasLectureChat > 0) {
                                    $lectureChatRoom = $session->getSessionChatRoomFromSessionId($sessionId);
                                }
                            }
                        }

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                        $classroomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classRoomTitle . " on " . $classroomFloor . " floor.";
                    } else {
                        $classRoomSelected = 0;
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfDayPlus4Lectures, array(
                        '1' => $timetableDailyId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,

                        '7' => $isBreak,
                        '8' => $startTime,
                        '9' => $endTime,
                        'a' => $row['period_number'],
                        'b' => $lectureState,

                        'c' => $chapterSelected,
                        'd' => $chapterTitle,
                        'e' => $chapterPosition,

                        'f' => 0, // is_today

                        'g' => $sessionCreated,
                        'h' => $sessionTitle,

                        'i' => $classRoomSelected,
                        'j' => $classRoomTitle,

                        'k' => $divisionName,
                        'l' => $sessionNumber,
                        'm' => $divisionAbb,

                        'n' => $hasVideoLecture,
                        'o' => $videoLectureStatus
                    ));
                }
            }

            $timetableDayPlus4Date = new DateTime($timetableDayPlus4Date);
            $timetableDayPlus4Date = $timetableDayPlus4Date->format("jS, D M");
            array_push($response, array('lectures' => $responseListOfDayPlus4Lectures,
                'header_name' => $timetableDayPlus4Date
            ));

            /*DayPlus5 lectures*/
            $isHoliday = 0;
            $queryListOfDayPlus5TimetableIds = "select timetable_id, school_div_id from timetable where is_holiday = $isHoliday 
                    and school_id = $schoolId and timetable_date = '$timetableDayPlus5Date' order by start_time asc;";
            $resultListOfDayPlus5TimetableIds = mysqli_query($this->con, $queryListOfDayPlus5TimetableIds);
            while ($row = mysqli_fetch_array($resultListOfDayPlus5TimetableIds)) {
                $timetableId = $row['timetable_id'];
                $schoolDivId = $row['school_div_id'];
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                $queryListOfDayPlus5Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, 
                end_time, subject_id, teacher_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id = $timetableId order by start_time asc;";
                $resultListOfDayPlus5Lectures = mysqli_query($this->con, $queryListOfDayPlus5Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus5Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectTitle = "";

                        $teacherName = "";
                        $teacherHasImage = 0;
                        $teacherImageLink = "";
                        $teacherAbb = "";

                        $sessionCreated = 0;
                        $sessionTitle = "";
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                        $sessionNumber = 0;

                        $hasVideoLecture = 0;
                        $videoLectureStatus = 0;

                    } else {
                        $subjectId = $row['subject_id'];
                        $teacherId = $row['teacher_id'];
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                        $hasVideoLecture = $session->getHasVideoLectureFromSessionId($sessionId);

                        // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started
                        if($hasVideoLecture > 0){
                            $videoLectureStatus = $session->getVideoLectureStatusFromSessionId($sessionId);
                        }else{
                            $videoLectureStatus = 0;
                            $hasVideoLectureQuiz = $session->getHasVideoLectureQuizFromSessionId($sessionId);
                            // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started, 3 over, view leaderboard
                            if($hasVideoLectureQuiz > 0){
                                $videoLectureQuizStatus = $session->getVideoLectureQuizStatusFromSessionId($sessionId);
                            }else{
                                $videoLectureQuizStatus = 0;
                                $hasLectureChat = $session->getActivateSessionChatFromSessionId($sessionId);
                                if ($hasLectureChat > 0) {
                                    $lectureChatRoom = $session->getSessionChatRoomFromSessionId($sessionId);
                                }
                            }
                        }

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                        $classroomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classRoomTitle . " on " . $classroomFloor . " floor.";
                    } else {
                        $classRoomSelected = 0;
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfDayPlus5Lectures, array(
                        '1' => $timetableDailyId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,

                        '7' => $isBreak,
                        '8' => $startTime,
                        '9' => $endTime,
                        'a' => $row['period_number'],
                        'b' => $lectureState,

                        'c' => $chapterSelected,
                        'd' => $chapterTitle,
                        'e' => $chapterPosition,

                        'f' => 0, // is_today

                        'g' => $sessionCreated,
                        'h' => $sessionTitle,

                        'i' => $classRoomSelected,
                        'j' => $classRoomTitle,

                        'k' => $divisionName,
                        'l' => $sessionNumber,
                        'm' => $divisionAbb,

                        'n' => $hasVideoLecture,
                        'o' => $videoLectureStatus
                    ));
                }
            }

            $timetableDayPlus5Date = new DateTime($timetableDayPlus5Date);
            $timetableDayPlus5Date = $timetableDayPlus5Date->format("jS, D M");
            array_push($response, array('lectures' => $responseListOfDayPlus5Lectures,
                'header_name' => $timetableDayPlus5Date
            ));

            /*DayPlus6 lectures*/
            $isHoliday = 0;
            $queryListOfDayPlus6TimetableIds = "select timetable_id, school_div_id from timetable where is_holiday = $isHoliday 
                    and school_id = $schoolId and timetable_date = '$timetableDayPlus6Date' order by start_time asc;";
            $resultListOfDayPlus6TimetableIds = mysqli_query($this->con, $queryListOfDayPlus6TimetableIds);
            while ($row = mysqli_fetch_array($resultListOfDayPlus6TimetableIds)) {
                $timetableId = $row['timetable_id'];
                $schoolDivId = $row['school_div_id'];
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                $queryListOfDayPlus6Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, 
                end_time, subject_id, teacher_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id = $timetableId order by start_time asc;";
                $resultListOfDayPlus6Lectures = mysqli_query($this->con, $queryListOfDayPlus6Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus6Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectTitle = "";

                        $teacherName = "";
                        $teacherHasImage = 0;
                        $teacherImageLink = "";
                        $teacherAbb = "";

                        $sessionCreated = 0;
                        $sessionTitle = "";
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                        $sessionNumber = 0;

                        $hasVideoLecture = 0;
                        $videoLectureStatus = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                        $teacherId = $row['teacher_id'];
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                        $hasVideoLecture = $session->getHasVideoLectureFromSessionId($sessionId);

                        // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started
                        if($hasVideoLecture > 0){
                            $videoLectureStatus = $session->getVideoLectureStatusFromSessionId($sessionId);
                        }else{
                            $videoLectureStatus = 0;
                            $hasVideoLectureQuiz = $session->getHasVideoLectureQuizFromSessionId($sessionId);
                            // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started, 3 over, view leaderboard
                            if($hasVideoLectureQuiz > 0){
                                $videoLectureQuizStatus = $session->getVideoLectureQuizStatusFromSessionId($sessionId);
                            }else{
                                $videoLectureQuizStatus = 0;
                                $hasLectureChat = $session->getActivateSessionChatFromSessionId($sessionId);
                                if ($hasLectureChat > 0) {
                                    $lectureChatRoom = $session->getSessionChatRoomFromSessionId($sessionId);
                                }
                            }
                        }

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                        $classroomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classRoomTitle . " on " . $classroomFloor . " floor.";
                    } else {
                        $classRoomSelected = 0;
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfDayPlus6Lectures, array(
                        '1' => $timetableDailyId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,

                        '7' => $isBreak,
                        '8' => $startTime,
                        '9' => $endTime,
                        'a' => $row['period_number'],
                        'b' => $lectureState,

                        'c' => $chapterSelected,
                        'd' => $chapterTitle,
                        'e' => $chapterPosition,

                        'f' => 0, // is_today

                        'g' => $sessionCreated,
                        'h' => $sessionTitle,

                        'i' => $classRoomSelected,
                        'j' => $classRoomTitle,

                        'k' => $divisionName,
                        'l' => $sessionNumber,
                        'm' => $divisionAbb,

                        'n' => $hasVideoLecture,
                        'o' => $videoLectureStatus
                    ));
                }
            }

            $timetableDayPlus6Date = new DateTime($timetableDayPlus6Date);
            $timetableDayPlus6Date = $timetableDayPlus6Date->format("jS, D M");
            array_push($response, array('lectures' => $responseListOfDayPlus6Lectures,
                'header_name' => $timetableDayPlus6Date
            ));

            /*DayPlus7 lectures*/
            $isHoliday = 0;
            $queryListOfDayPlus7TimetableIds = "select timetable_id, school_div_id from timetable where is_holiday = $isHoliday 
                    and school_id = $schoolId and timetable_date = '$timetableDayPlus7Date' order by start_time asc;";
            $resultListOfDayPlus7TimetableIds = mysqli_query($this->con, $queryListOfDayPlus7TimetableIds);
            while ($row = mysqli_fetch_array($resultListOfDayPlus7TimetableIds)) {
                $timetableId = $row['timetable_id'];
                $schoolDivId = $row['school_div_id'];
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                $queryListOfDayPlus7Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, 
                end_time, subject_id, teacher_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id = $timetableId order by start_time asc;";
                $resultListOfDayPlus7Lectures = mysqli_query($this->con, $queryListOfDayPlus7Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus7Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectTitle = "";

                        $teacherName = "";
                        $teacherHasImage = 0;
                        $teacherImageLink = "";
                        $teacherAbb = "";

                        $sessionCreated = 0;
                        $sessionTitle = "";
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                        $sessionNumber = 0;

                        $hasVideoLecture = 0;
                        $videoLectureStatus = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                        $teacherId = $row['teacher_id'];
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                        $hasVideoLecture = $session->getHasVideoLectureFromSessionId($sessionId);

                        // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started
                        if($hasVideoLecture > 0){
                            $videoLectureStatus = $session->getVideoLectureStatusFromSessionId($sessionId);
                        }else{
                            $videoLectureStatus = 0;
                            $hasVideoLectureQuiz = $session->getHasVideoLectureQuizFromSessionId($sessionId);
                            // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started, 3 over, view leaderboard
                            if($hasVideoLectureQuiz > 0){
                                $videoLectureQuizStatus = $session->getVideoLectureQuizStatusFromSessionId($sessionId);
                            }else{
                                $videoLectureQuizStatus = 0;
                                $hasLectureChat = $session->getActivateSessionChatFromSessionId($sessionId);
                                if ($hasLectureChat > 0) {
                                    $lectureChatRoom = $session->getSessionChatRoomFromSessionId($sessionId);
                                }
                            }
                        }

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                        $classroomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classRoomTitle . " on " . $classroomFloor . " floor.";
                    } else {
                        $classRoomSelected = 0;
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfDayPlus7Lectures, array(
                        '1' => $timetableDailyId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,

                        '7' => $isBreak,
                        '8' => $startTime,
                        '9' => $endTime,
                        'a' => $row['period_number'],
                        'b' => $lectureState,

                        'c' => $chapterSelected,
                        'd' => $chapterTitle,
                        'e' => $chapterPosition,

                        'f' => 0, // is_today

                        'g' => $sessionCreated,
                        'h' => $sessionTitle,

                        'i' => $classRoomSelected,
                        'j' => $classRoomTitle,

                        'k' => $divisionName,
                        'l' => $sessionNumber,
                        'm' => $divisionAbb,

                        'n' => $hasVideoLecture,
                        'o' => $videoLectureStatus
                    ));
                }
            }

            $timetableDayPlus7Date = new DateTime($timetableDayPlus7Date);
            $timetableDayPlus7Date = $timetableDayPlus7Date->format("jS, D M");
            array_push($response, array('lectures' => $responseListOfDayPlus7Lectures,
                'header_name' => $timetableDayPlus7Date
            ));

            return $response;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function upcomingDivisionTimetable($schoolDivId, $schoolId)
    {
        $user = new user();
        $teacher = new teacher();
        $todayDate = getTodayDate();

        $tomorrowDate = new DateTime($todayDate);
        $tomorrowDate->modify('+1 day');
        $tomorrowDate = $tomorrowDate->format('Y-m-d');

        $dayAfterTomorrowDate = new DateTime($todayDate);
        $dayAfterTomorrowDate->modify('+2 day');
        $dayAfterTomorrowDate = $dayAfterTomorrowDate->format('Y-m-d');

        $dayDayAfterTomorrowDate = new DateTime($todayDate);
        $dayDayAfterTomorrowDate->modify('+3 day');
        $dayDayAfterTomorrowDate = $dayDayAfterTomorrowDate->format('Y-m-d');

        try {
            $isDeleted = 0;
            $subject = new subject();
            $session = new session();
            $feedback = new feedback();
            $classroom = new classroom();
            $holiday = new holiday();
            $chapter = new chapter();
            $division = new division();

            /*today's lectures in process*/
            $isOver = 0;
            $isInProcess = 1;

            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);

            $queryListOfInProcessTodaysLectures = "select * from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id = $timetableId and is_in_process = $isInProcess 
                    and is_over = $isOver order by start_time desc;";
            $resultListOfInProcessTodaysLectures = mysqli_query($this->con, $queryListOfInProcessTodaysLectures);
            $responseListOfInProcessTodaysLectures = array();

            while ($row = mysqli_fetch_array($resultListOfInProcessTodaysLectures)) {
                $isHoliday = $this->getIsHolidayFromTimetableId($timetableId);
                if ($isHoliday > 0) {

                } else {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $numberOfLectures = $this->getNumberOfLecturesFromTimetableId($timetableId);
                    $schoolDivId = $this->getSchoolDivIdFromTimetableId($timetableId);
                    $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                    $isBreak = $row['is_break'];
                    if ($isBreak > 0) {
                        $feedbackId = 0;
                        $sessionId = 0;
                        $sessionTitle = "";
                        $sessionDescription = "";
                        $chapterId = 0;
                        $chapterTitle = "";
                        $chapterDescription = "";
                        $chapterPosition = 0;
                        $sessionCreated = 0;
                    } else {
                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $feedbackId = $feedback->getFeedbackIdFromSessionId($sessionId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                            $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                            $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                        } else {
                            $sessionTitle = "";
                            $sessionDescription = "";
                            $chapterId = 0;
                            $chapterTitle = "";
                            $chapterDescription = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);

                    array_push($responseListOfInProcessTodaysLectures, array(
                        'timetable_daily_id' => $timetableDailyId,
                        'number_of_lectures' => $numberOfLectures,
                        'lecture_number' => $row['period_number'],
                        'lecture_start_time' => $row['start_time'],
                        'lecture_end_time' => $row['end_time'],
                        'lecture_is_over' => $row['is_over'],
                        'lecture_is_in_process' => $row['is_in_process'],
                        'is_break' => $row['is_break'],

                        'subject_id' => $subjectId,
                        'subject_has_image' => $subjectHasImage,
                        'subject_image_link' => $subjectImageLink,
                        'subject_abb' => $subjectAbb,
                        'subject_title' => $subjectTitle,

                        'teacher_id' => $teacherId,
                        'teacher_has_image' => $teacherHasImage,
                        'teacher_image_link' => $teacherImageLink,
                        'teacher_abb' => $teacherAbb,
                        'teacher_name' => $teacherName,

                        'session_id' => $sessionId,
                        'session_created' => $sessionCreated,
                        'session_title' => $sessionTitle,
                        'session_description' => $sessionDescription,
                        'chapter_id' => $chapterId,
                        'chapter_title' => $chapterTitle,
                        'chapter_description' => $chapterDescription,
                        'chapter_position' => $chapterPosition,

                        'feedback_id' => $feedbackId,

                        'school_div_id' => $schoolDivId,
                        'school_div_has_image' => $schoolDivHasImage,
                        'school_div_image_link' => $schoolDivImageLink,
                        'school_div_abb' => $schoolDivAbb,
                        'school_div_name' => $schoolDivName,

                        'class_room_location_id' => $classRoomLocationId,
                        'classroom_has_image' => $classRoomHasImage,
                        'classroom_image_link' => $classRoomImageLink,
                        'classroom_title' => $classRoomTitle,
                        'classroom_abb' => $classRoomAbb
                    ));
                }
            }

            $isHoliday = $holiday->getSchoolDivHasHolidayFromDate($todayDate, $schoolDivId, $schoolId);

            $holidayIconHasImage = 0;
            $holidayIconImageLink = "";
            $holidayIconAbb = "HOL";

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolDivHolidayIdFromDate($todayDate, $schoolDivId, $schoolId);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
            }

            $completeResponseListOfInProcessTodaysLectures = array('list_of_lectures' => $responseListOfInProcessTodaysLectures,
                'is_holiday' => $isHoliday,
                'holiday_id' => $holidayId,
                'holiday_title' => $holidayTitle,
                'holiday_description' => $holidayDescription,
                'holiday_has_image' => $holidayHasImage,
                'holiday_image_link' => $holidayImageLink,
                'holiday_icon_has_image' => $holidayIconHasImage,
                'holiday_icon_image_link' => $holidayIconImageLink,
                'holiday_icon_abb' => $holidayIconAbb
            );

            /*today's lectures coming up*/
            $isOver = 0;
            $isInProcess = 0;

            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);

            $queryListOfComingUpTodaysLectures = "select * from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id=$timetableId and is_in_process =$isInProcess and is_over =$isOver order by start_time desc;";
            $resultListOfComingUpTodaysLectures = mysqli_query($this->con, $queryListOfComingUpTodaysLectures);
            $responseListOfComingUpTodaysLectures = array();

            while ($row = mysqli_fetch_array($resultListOfComingUpTodaysLectures)) {
                $isHoliday = $this->getIsHolidayFromTimetableId($timetableId);
                if ($isHoliday > 0) {

                } else {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $numberOfLectures = $this->getNumberOfLecturesFromTimetableId($timetableId);
                    $schoolDivId = $this->getSchoolDivIdFromTimetableId($timetableId);
                    $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                    $isBreak = $row['is_break'];
                    if ($isBreak > 0) {
                        $feedbackId = 0;
                        $sessionId = 0;
                        $sessionTitle = "";
                        $sessionDescription = "";
                        $chapterId = 0;
                        $chapterTitle = "";
                        $chapterDescription = "";
                        $chapterPosition = 0;
                        $sessionCreated = 0;
                    } else {
                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $feedbackId = $feedback->getFeedbackIdFromSessionId($sessionId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                            $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                            $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                        } else {
                            $sessionTitle = "";
                            $sessionDescription = "";
                            $chapterId = 0;
                            $chapterTitle = "";
                            $chapterDescription = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);

                    array_push($responseListOfComingUpTodaysLectures, array(
                        'timetable_daily_id' => $timetableDailyId,
                        'number_of_lectures' => $numberOfLectures,
                        'lecture_number' => $row['period_number'],
                        'lecture_start_time' => $row['start_time'],
                        'lecture_end_time' => $row['end_time'],
                        'lecture_is_over' => $row['is_over'],
                        'lecture_is_in_process' => $row['is_in_process'],
                        'is_break' => $row['is_break'],

                        'subject_id' => $subjectId,
                        'subject_has_image' => $subjectHasImage,
                        'subject_image_link' => $subjectImageLink,
                        'subject_abb' => $subjectAbb,
                        'subject_title' => $subjectTitle,

                        'teacher_id' => $teacherId,
                        'teacher_has_image' => $teacherHasImage,
                        'teacher_image_link' => $teacherImageLink,
                        'teacher_abb' => $teacherAbb,
                        'teacher_name' => $teacherName,

                        'session_id' => $sessionId,
                        'session_created' => $sessionCreated,
                        'session_title' => $sessionTitle,
                        'session_description' => $sessionDescription,
                        'chapter_id' => $chapterId,
                        'chapter_title' => $chapterTitle,
                        'chapter_description' => $chapterDescription,
                        'chapter_position' => $chapterPosition,

                        'feedback_id' => $feedbackId,

                        'school_div_id' => $schoolDivId,
                        'school_div_has_image' => $schoolDivHasImage,
                        'school_div_image_link' => $schoolDivImageLink,
                        'school_div_abb' => $schoolDivAbb,
                        'school_div_name' => $schoolDivName,

                        'class_room_location_id' => $classRoomLocationId,
                        'classroom_has_image' => $classRoomHasImage,
                        'classroom_image_link' => $classRoomImageLink,
                        'classroom_title' => $classRoomTitle,
                        'classroom_abb' => $classRoomAbb
                    ));
                }
            }

            $isHoliday = $holiday->getSchoolDivHasHolidayFromDate($todayDate, $schoolDivId, $schoolId);

            $holidayIconHasImage = 0;
            $holidayIconImageLink = "";
            $holidayIconAbb = "HOL";

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolDivHolidayIdFromDate($todayDate, $schoolDivId, $schoolId);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
            }

            $completeResponseListOfComingUpTodaysLectures = array('list_of_lectures' => $responseListOfComingUpTodaysLectures,
                'is_holiday' => $isHoliday,
                'holiday_id' => $holidayId,
                'holiday_title' => $holidayTitle,
                'holiday_description' => $holidayDescription,
                'holiday_has_image' => $holidayHasImage,
                'holiday_image_link' => $holidayImageLink,
                'holiday_icon_has_image' => $holidayIconHasImage,
                'holiday_icon_image_link' => $holidayIconImageLink,
                'holiday_icon_abb' => $holidayIconAbb
            );

            /*today's lectures over*/
            $isOver = 1;
            $isInProcess = 0;

            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);

            $queryListOfOverTodaysLectures = "select * from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id=$timetableId and is_in_process =$isInProcess and is_over =$isOver order by start_time desc;";
            $resultListOfOverTodaysLectures = mysqli_query($this->con, $queryListOfOverTodaysLectures);
            $responseListOfOverTodaysLectures = array();

            while ($row = mysqli_fetch_array($resultListOfOverTodaysLectures)) {
                $isHoliday = $this->getIsHolidayFromTimetableId($timetableId);
                if ($isHoliday > 0) {

                } else {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $numberOfLectures = $this->getNumberOfLecturesFromTimetableId($timetableId);
                    $schoolDivId = $this->getSchoolDivIdFromTimetableId($timetableId);
                    $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                    $isBreak = $row['is_break'];
                    if ($isBreak > 0) {
                        $feedbackId = 0;
                        $sessionId = 0;
                        $sessionTitle = "";
                        $sessionDescription = "";
                        $chapterId = 0;
                        $chapterTitle = "";
                        $chapterDescription = "";
                        $chapterPosition = 0;
                        $sessionCreated = 0;
                    } else {
                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $feedbackId = $feedback->getFeedbackIdFromSessionId($sessionId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                            $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                            $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                        } else {
                            $sessionTitle = "";
                            $sessionDescription = "";
                            $chapterId = 0;
                            $chapterTitle = "";
                            $chapterDescription = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);

                    array_push($responseListOfOverTodaysLectures, array(
                        'timetable_daily_id' => $timetableDailyId,
                        'number_of_lectures' => $numberOfLectures,
                        'lecture_number' => $row['period_number'],
                        'lecture_start_time' => $row['start_time'],
                        'lecture_end_time' => $row['end_time'],
                        'lecture_is_over' => $row['is_over'],
                        'lecture_is_in_process' => $row['is_in_process'],
                        'is_break' => $row['is_break'],

                        'subject_id' => $subjectId,
                        'subject_has_image' => $subjectHasImage,
                        'subject_image_link' => $subjectImageLink,
                        'subject_abb' => $subjectAbb,
                        'subject_title' => $subjectTitle,

                        'teacher_id' => $teacherId,
                        'teacher_has_image' => $teacherHasImage,
                        'teacher_image_link' => $teacherImageLink,
                        'teacher_abb' => $teacherAbb,
                        'teacher_name' => $teacherName,

                        'session_id' => $sessionId,
                        'session_created' => $sessionCreated,
                        'session_title' => $sessionTitle,
                        'session_description' => $sessionDescription,
                        'chapter_id' => $chapterId,
                        'chapter_title' => $chapterTitle,
                        'chapter_description' => $chapterDescription,
                        'chapter_position' => $chapterPosition,

                        'feedback_id' => $feedbackId,

                        'school_div_id' => $schoolDivId,
                        'school_div_has_image' => $schoolDivHasImage,
                        'school_div_image_link' => $schoolDivImageLink,
                        'school_div_abb' => $schoolDivAbb,
                        'school_div_name' => $schoolDivName,

                        'class_room_location_id' => $classRoomLocationId,
                        'classroom_has_image' => $classRoomHasImage,
                        'classroom_image_link' => $classRoomImageLink,
                        'classroom_title' => $classRoomTitle,
                        'classroom_abb' => $classRoomAbb
                    ));
                }
            }

            $isHoliday = $holiday->getSchoolDivHasHolidayFromDate($todayDate, $schoolDivId, $schoolId);

            $holidayIconHasImage = 0;
            $holidayIconImageLink = "";
            $holidayIconAbb = "HOL";

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolDivHolidayIdFromDate($todayDate, $schoolDivId, $schoolId);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
            }

            $completeResponseListOfOverTodaysLectures = array('list_of_lectures' => $responseListOfOverTodaysLectures,
                'is_holiday' => $isHoliday,
                'holiday_id' => $holidayId,
                'holiday_title' => $holidayTitle,
                'holiday_description' => $holidayDescription,
                'holiday_has_image' => $holidayHasImage,
                'holiday_image_link' => $holidayImageLink,
                'holiday_icon_has_image' => $holidayIconHasImage,
                'holiday_icon_image_link' => $holidayIconImageLink,
                'holiday_icon_abb' => $holidayIconAbb
            );

            /*tomorrow lectures*/

            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);

            $queryListOfTomorrowLectures = "select * from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id=$timetableId order by start_time desc;";
            $resultListOfTomorrowLectures = mysqli_query($this->con, $queryListOfTomorrowLectures);
            $responseListOfTomorrowLectures = array();

            while ($row = mysqli_fetch_array($resultListOfTomorrowLectures)) {
                $isHoliday = $this->getIsHolidayFromTimetableId($timetableId);
                if ($isHoliday > 0) {

                } else {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $numberOfLectures = $this->getNumberOfLecturesFromTimetableId($timetableId);
                    $schoolDivId = $this->getSchoolDivIdFromTimetableId($timetableId);
                    $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                    $isBreak = $row['is_break'];
                    if ($isBreak > 0) {
                        $feedbackId = 0;
                        $sessionId = 0;
                        $sessionTitle = "";
                        $sessionDescription = "";
                        $chapterId = 0;
                        $chapterTitle = "";
                        $chapterDescription = "";
                        $chapterPosition = 0;
                        $sessionCreated = 0;
                    } else {
                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $feedbackId = $feedback->getFeedbackIdFromSessionId($sessionId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                            $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                            $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                        } else {
                            $sessionTitle = "";
                            $sessionDescription = "";
                            $chapterId = 0;
                            $chapterTitle = "";
                            $chapterDescription = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);

                    array_push($responseListOfTomorrowLectures, array(
                        'timetable_daily_id' => $timetableDailyId,
                        'number_of_lectures' => $numberOfLectures,
                        'lecture_number' => $row['period_number'],
                        'lecture_start_time' => $row['start_time'],
                        'lecture_end_time' => $row['end_time'],
                        'lecture_is_over' => $row['is_over'],
                        'lecture_is_in_process' => $row['is_in_process'],
                        'is_break' => $row['is_break'],

                        'subject_id' => $subjectId,
                        'subject_has_image' => $subjectHasImage,
                        'subject_image_link' => $subjectImageLink,
                        'subject_abb' => $subjectAbb,
                        'subject_title' => $subjectTitle,

                        'teacher_id' => $teacherId,
                        'teacher_has_image' => $teacherHasImage,
                        'teacher_image_link' => $teacherImageLink,
                        'teacher_abb' => $teacherAbb,
                        'teacher_name' => $teacherName,

                        'session_id' => $sessionId,
                        'session_created' => $sessionCreated,
                        'session_title' => $sessionTitle,
                        'session_description' => $sessionDescription,
                        'chapter_id' => $chapterId,
                        'chapter_title' => $chapterTitle,
                        'chapter_description' => $chapterDescription,
                        'chapter_position' => $chapterPosition,

                        'feedback_id' => $feedbackId,

                        'school_div_id' => $schoolDivId,
                        'school_div_has_image' => $schoolDivHasImage,
                        'school_div_image_link' => $schoolDivImageLink,
                        'school_div_abb' => $schoolDivAbb,
                        'school_div_name' => $schoolDivName,

                        'class_room_location_id' => $classRoomLocationId,
                        'classroom_has_image' => $classRoomHasImage,
                        'classroom_image_link' => $classRoomImageLink,
                        'classroom_title' => $classRoomTitle,
                        'classroom_abb' => $classRoomAbb
                    ));
                }
            }

            $isHoliday = $holiday->getSchoolDivHasHolidayFromDate($todayDate, $schoolDivId, $schoolId);

            $holidayIconHasImage = 0;
            $holidayIconImageLink = "";
            $holidayIconAbb = "HOL";

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolDivHolidayIdFromDate($todayDate, $schoolDivId, $schoolId);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
            }

            $completeResponseListOfTomorrowLectures = array('list_of_lectures' => $responseListOfTomorrowLectures,
                'is_holiday' => $isHoliday,
                'holiday_id' => $holidayId,
                'holiday_title' => $holidayTitle,
                'holiday_description' => $holidayDescription,
                'holiday_has_image' => $holidayHasImage,
                'holiday_image_link' => $holidayImageLink,
                'holiday_icon_has_image' => $holidayIconHasImage,
                'holiday_icon_image_link' => $holidayIconImageLink,
                'holiday_icon_abb' => $holidayIconAbb
            );

            /*day after tomorrow lectures*/

            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);

            $queryListOfDayAfterTomorrowLectures = "select * from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id=$timetableId order by start_time desc;";
            $resultListOfDayAfterTomorrowLectures = mysqli_query($this->con, $queryListOfDayAfterTomorrowLectures);
            $responseListOfDayAfterTomorrowLectures = array();

            while ($row = mysqli_fetch_array($resultListOfDayAfterTomorrowLectures)) {
                $isHoliday = $this->getIsHolidayFromTimetableId($timetableId);
                if ($isHoliday > 0) {

                } else {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $numberOfLectures = $this->getNumberOfLecturesFromTimetableId($timetableId);
                    $schoolDivId = $this->getSchoolDivIdFromTimetableId($timetableId);
                    $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                    $isBreak = $row['is_break'];
                    if ($isBreak > 0) {
                        $feedbackId = 0;
                        $sessionId = 0;
                        $sessionTitle = "";
                        $sessionDescription = "";
                        $chapterId = 0;
                        $chapterTitle = "";
                        $chapterDescription = "";
                        $chapterPosition = 0;
                        $sessionCreated = 0;
                    } else {
                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $feedbackId = $feedback->getFeedbackIdFromSessionId($sessionId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                            $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                            $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                        } else {
                            $sessionTitle = "";
                            $sessionDescription = "";
                            $chapterId = 0;
                            $chapterTitle = "";
                            $chapterDescription = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);

                    array_push($responseListOfDayAfterTomorrowLectures, array(
                        'timetable_daily_id' => $timetableDailyId,
                        'number_of_lectures' => $numberOfLectures,
                        'lecture_number' => $row['period_number'],
                        'lecture_start_time' => $row['start_time'],
                        'lecture_end_time' => $row['end_time'],
                        'lecture_is_over' => $row['is_over'],
                        'lecture_is_in_process' => $row['is_in_process'],
                        'is_break' => $row['is_break'],

                        'subject_id' => $subjectId,
                        'subject_has_image' => $subjectHasImage,
                        'subject_image_link' => $subjectImageLink,
                        'subject_abb' => $subjectAbb,
                        'subject_title' => $subjectTitle,

                        'teacher_id' => $teacherId,
                        'teacher_has_image' => $teacherHasImage,
                        'teacher_image_link' => $teacherImageLink,
                        'teacher_abb' => $teacherAbb,
                        'teacher_name' => $teacherName,

                        'session_id' => $sessionId,
                        'session_created' => $sessionCreated,
                        'session_title' => $sessionTitle,
                        'session_description' => $sessionDescription,
                        'chapter_id' => $chapterId,
                        'chapter_title' => $chapterTitle,
                        'chapter_description' => $chapterDescription,
                        'chapter_position' => $chapterPosition,

                        'feedback_id' => $feedbackId,

                        'school_div_id' => $schoolDivId,
                        'school_div_has_image' => $schoolDivHasImage,
                        'school_div_image_link' => $schoolDivImageLink,
                        'school_div_abb' => $schoolDivAbb,
                        'school_div_name' => $schoolDivName,

                        'class_room_location_id' => $classRoomLocationId,
                        'classroom_has_image' => $classRoomHasImage,
                        'classroom_image_link' => $classRoomImageLink,
                        'classroom_title' => $classRoomTitle,
                        'classroom_abb' => $classRoomAbb
                    ));
                }
            }

            $isHoliday = $holiday->getSchoolDivHasHolidayFromDate($todayDate, $schoolDivId, $schoolId);

            $holidayIconHasImage = 0;
            $holidayIconImageLink = "";
            $holidayIconAbb = "HOL";

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolDivHolidayIdFromDate($todayDate, $schoolDivId, $schoolId);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
            }

            $completeResponseListOfDayAfterTomorrowLectures = array('list_of_lectures' => $responseListOfDayAfterTomorrowLectures,
                'is_holiday' => $isHoliday,
                'holiday_id' => $holidayId,
                'holiday_title' => $holidayTitle,
                'holiday_description' => $holidayDescription,
                'holiday_has_image' => $holidayHasImage,
                'holiday_image_link' => $holidayImageLink,
                'holiday_icon_has_image' => $holidayIconHasImage,
                'holiday_icon_image_link' => $holidayIconImageLink,
                'holiday_icon_abb' => $holidayIconAbb
            );

            if (isset($completeResponseListOfInProcessTodaysLectures)
                && isset($completeResponseListOfComingUpTodaysLectures)
                && isset($completeResponseListOfOverTodaysLectures)
                && isset($completeResponseListOfTomorrowLectures)
                && isset($completeResponseListOfDayAfterTomorrowLectures)
            ) {
                header('Content-Type: application/json');
                $json = array('list_of_in_process_today_lectures' => $completeResponseListOfInProcessTodaysLectures,
                    'list_of_coming_up_today_lectures' => $completeResponseListOfComingUpTodaysLectures,
                    'list_of_over_today_lectures' => $completeResponseListOfOverTodaysLectures,
                    'list_of_tomorrow_lectures' => $completeResponseListOfTomorrowLectures,
                    'list_of_day_after_tomorrow_lectures' => $completeResponseListOfDayAfterTomorrowLectures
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

    public function upcomingTeacherTimetable($teacherId, $schoolId)
    {
        $teacher = new teacher();
        $timetable = new timetable();
        $division = new division();

        $response = array();

        $todayDate = getTodayDate();
        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format('Y-m-d');

        $timetableDayPlus1Date = getTodayDate();
        $timetableDayPlus1Date = new DateTime($timetableDayPlus1Date);
        $timetableDayPlus1Date->modify('+1 day');
        $timetableDayPlus1Date = $timetableDayPlus1Date->format("Y-m-d H:i:s.u");

        $timetableDayPlus2Date = getTodayDate();
        $timetableDayPlus2Date = new DateTime($timetableDayPlus2Date);
        $timetableDayPlus2Date->modify('+2 day');
        $timetableDayPlus2Date = $timetableDayPlus2Date->format("Y-m-d H:i:s.u");

        $timetableDayPlus3Date = getTodayDate();
        $timetableDayPlus3Date = new DateTime($timetableDayPlus3Date);
        $timetableDayPlus3Date->modify('+3 day');
        $timetableDayPlus3Date = $timetableDayPlus3Date->format("Y-m-d H:i:s.u");

        $timetableDayPlus4Date = getTodayDate();
        $timetableDayPlus4Date = new DateTime($timetableDayPlus4Date);
        $timetableDayPlus4Date->modify('+4 day');
        $timetableDayPlus4Date = $timetableDayPlus4Date->format("Y-m-d H:i:s.u");

        $timetableDayPlus5Date = getTodayDate();
        $timetableDayPlus5Date = new DateTime($timetableDayPlus5Date);
        $timetableDayPlus5Date->modify('+5 day');
        $timetableDayPlus5Date = $timetableDayPlus5Date->format("Y-m-d H:i:s.u");

        $timetableDayPlus6Date = getTodayDate();
        $timetableDayPlus6Date = new DateTime($timetableDayPlus6Date);
        $timetableDayPlus6Date->modify('+6 day');
        $timetableDayPlus6Date = $timetableDayPlus6Date->format("Y-m-d H:i:s.u");

        $timetableDayPlus7Date = getTodayDate();
        $timetableDayPlus7Date = new DateTime($timetableDayPlus7Date);
        $timetableDayPlus7Date->modify('+7 day');
        $timetableDayPlus7Date = $timetableDayPlus7Date->format("Y-m-d H:i:s.u");

        $timetableDayPlus8Date = getTodayDate();
        $timetableDayPlus8Date = new DateTime($timetableDayPlus8Date);
        $timetableDayPlus8Date->modify('+8 day');
        $timetableDayPlus8Date = $timetableDayPlus8Date->format("Y-m-d H:i:s.u");

        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

        try {
            $isDeleted = 0;
            $subject = new subject();
            $session = new session();
            $classroom = new classroom();
            $holiday = new holiday();
            $chapter = new chapter();

            $responseListOfTodaysLectures = array();
            $responseListOfDayPlus1Lectures = array();
            $responseListOfDayPlus2Lectures = array();
            $responseListOfDayPlus3Lectures = array();
            $responseListOfDayPlus4Lectures = array();
            $responseListOfDayPlus5Lectures = array();
            $responseListOfDayPlus6Lectures = array();
            $responseListOfDayPlus7Lectures = array();

            /*Lecture state
            over = 0
            in_process = 1
            upcoming = 2
            */

            $todayDateComplete = getTodayDate();
            $todayDateComplete = new DateTime($todayDateComplete);
            $todayDateComplete = $todayDateComplete->format("Y-m-d H:i:s.u");

            /*today*/
            $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $teacherUserPrimeId,
                $teacherId, $teacherUserSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
                /*Do nothing*/
            } else {
                $isHoliday = 0;
                $queryListOfTodaysLectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time 
                ,subject_id, timetable_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                and school_id = $schoolId and teacher_id = $teacherId and start_time >= '$todayDateComplete' and end_time <= '$timetableDayPlus1Date'
                order by start_time asc;";
                $resultListOfTodaysLectures = mysqli_query($this->con, $queryListOfTodaysLectures);
                while ($row = mysqli_fetch_array($resultListOfTodaysLectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $timetableId = $row['timetable_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectHasImage = 0;
                        $subjectImageLink = "";
                        $subjectAbb = "";
                        $subjectTitle = "";

                        $divisionName = "";
                        $divisionHasImage = 0;
                        $divisionImageLink = "";
                        $divisionAbb = "";

                        $sessionId = 0;
                        $sessionCreated = 0;
                        $sessionTitle = "";
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);

                        $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                        $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                        $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                        $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $sessionId = 0;
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                        $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                    } else {
                        $classRoomSelected = 0;
                        $classRoomHasImage = 0;
                        $classRoomImageLink = "";
                        $classRoomAbb = "";
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfTodaysLectures, array(
                        '1' => $timetableDailyId,

                        '2' => $divisionName,
                        '3' => $divisionHasImage,
                        '4' => $divisionImageLink,
                        '5' => $divisionAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 1, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                }
            }

            if ($isHoliday > 0) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($todayDate, $teacherUserPrimeId, $teacherId,
                    $teacherUserSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayFrom = new DateTime($holidayFrom);
                $holidayFrom = $holidayFrom->format('jS F l');

                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayTo = new DateTime($holidayTo);
                $holidayTo = $holidayTo->format('jS F l');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            array_push($response, array('lectures' => $responseListOfTodaysLectures,
                'header_name' => "Today",
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayPlus1 lectures*/
            $isHoliday = $holiday->getUserHasHolidayFromDate($timetableDayPlus1Date, $teacherUserPrimeId,
                $teacherId, $teacherUserSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
                /*Do nothing*/
            } else {
                $isHoliday = 0;
                $queryListOfDayPlus1Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time 
                ,subject_id, timetable_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and teacher_id = $teacherId and start_time >= '$timetableDayPlus1Date' 
                    and end_time <= '$timetableDayPlus2Date' order by start_time asc;";
                $resultListOfDayPlus1Lectures = mysqli_query($this->con, $queryListOfDayPlus1Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus1Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $timetableId = $row['timetable_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectHasImage = 0;
                        $subjectImageLink = "";
                        $subjectAbb = "";
                        $subjectTitle = "";

                        $divisionName = "";
                        $divisionHasImage = 0;
                        $divisionImageLink = "";
                        $divisionAbb = "";

                        $sessionId = 0;
                        $sessionCreated = 0;
                        $sessionTitle = "";
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);

                        $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                        $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                        $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                        $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $sessionId = 0;
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    } else {
                        $classRoomSelected = 0;
                        $classRoomHasImage = 0;
                        $classRoomImageLink = "";
                        $classRoomAbb = "";
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfDayPlus1Lectures, array(
                        '1' => $timetableDailyId,

                        '2' => $divisionName,
                        '3' => $divisionHasImage,
                        '4' => $divisionImageLink,
                        '5' => $divisionAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                }
            }

            if ($isHoliday > 0) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($timetableDayPlus1Date, $teacherUserPrimeId,
                    $teacherId, $teacherUserSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayFrom = new DateTime($holidayFrom);
                $holidayFrom = $holidayFrom->format('jS F l');

                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayTo = new DateTime($holidayTo);
                $holidayTo = $holidayTo->format('jS F l');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            $timetableDayPlus1Date = new DateTime($timetableDayPlus1Date);
            $timetableDayPlus1Date = $timetableDayPlus1Date->format('jS F l');

            array_push($response, array('lectures' => $responseListOfDayPlus1Lectures,
                'header_name' => $timetableDayPlus1Date,
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayPlus2 lectures*/
            $isHoliday = $holiday->getUserHasHolidayFromDate($timetableDayPlus2Date, $teacherUserPrimeId,
                $teacherId, $teacherUserSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
                /*Do nothing*/
            } else {
                $isHoliday = 0;
                $queryListOfDayPlus2Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time 
                ,subject_id, timetable_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                and school_id = $schoolId and teacher_id = $teacherId and start_time >= '$timetableDayPlus2Date' 
                and end_time <= '$timetableDayPlus3Date' order by start_time asc;";
                $resultListOfDayPlus2Lectures = mysqli_query($this->con, $queryListOfDayPlus2Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus2Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $timetableId = $row['timetable_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectHasImage = 0;
                        $subjectImageLink = "";
                        $subjectAbb = "";
                        $subjectTitle = "";

                        $divisionName = "";
                        $divisionHasImage = 0;
                        $divisionImageLink = "";
                        $divisionAbb = "";

                        $sessionId = 0;
                        $sessionCreated = 0;
                        $sessionTitle = "";
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);

                        $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                        $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                        $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                        $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $sessionId = 0;
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    } else {
                        $classRoomSelected = 0;
                        $classRoomHasImage = 0;
                        $classRoomImageLink = "";
                        $classRoomAbb = "";
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfDayPlus2Lectures, array(
                        '1' => $timetableDailyId,

                        '2' => $divisionName,
                        '3' => $divisionHasImage,
                        '4' => $divisionImageLink,
                        '5' => $divisionAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                }
            }

            if ($isHoliday > 0) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($timetableDayPlus2Date, $teacherUserPrimeId,
                    $teacherId, $teacherUserSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayFrom = new DateTime($holidayFrom);
                $holidayFrom = $holidayFrom->format('jS F l');

                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayTo = new DateTime($holidayTo);
                $holidayTo = $holidayTo->format('jS F l');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            $timetableDayPlus2Date = new DateTime($timetableDayPlus2Date);
            $timetableDayPlus2Date = $timetableDayPlus2Date->format('jS F l');

            array_push($response, array('lectures' => $responseListOfDayPlus2Lectures,
                'header_name' => $timetableDayPlus2Date,
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayPlus3 lectures*/
            $isHoliday = $holiday->getUserHasHolidayFromDate($timetableDayPlus3Date, $teacherUserPrimeId,
                $teacherId, $teacherUserSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
                /*Do nothing*/
            } else {
                $isHoliday = 0;
                $queryListOfDayPlus3Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time 
                ,subject_id, timetable_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                and school_id = $schoolId and teacher_id = $teacherId and start_time >= '$timetableDayPlus3Date' 
                and end_time <= '$timetableDayPlus4Date' order by start_time asc;";
                $resultListOfDayPlus3Lectures = mysqli_query($this->con, $queryListOfDayPlus3Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus3Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $timetableId = $row['timetable_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectHasImage = 0;
                        $subjectImageLink = "";
                        $subjectAbb = "";
                        $subjectTitle = "";

                        $divisionName = "";
                        $divisionHasImage = 0;
                        $divisionImageLink = "";
                        $divisionAbb = "";

                        $sessionId = 0;
                        $sessionCreated = 0;
                        $sessionTitle = "";
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);

                        $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                        $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                        $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                        $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $sessionId = 0;
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    } else {
                        $classRoomSelected = 0;
                        $classRoomHasImage = 0;
                        $classRoomImageLink = "";
                        $classRoomAbb = "";
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfDayPlus3Lectures, array(
                        '1' => $timetableDailyId,

                        '2' => $divisionName,
                        '3' => $divisionHasImage,
                        '4' => $divisionImageLink,
                        '5' => $divisionAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                }
            }

            if ($isHoliday > 0) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($timetableDayPlus3Date, $teacherUserPrimeId,
                    $teacherId, $teacherUserSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayFrom = new DateTime($holidayFrom);
                $holidayFrom = $holidayFrom->format('jS F l');

                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayTo = new DateTime($holidayTo);
                $holidayTo = $holidayTo->format('jS F l');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            $timetableDayPlus3Date = new DateTime($timetableDayPlus3Date);
            $timetableDayPlus3Date = $timetableDayPlus3Date->format('jS F l');

            array_push($response, array('lectures' => $responseListOfDayPlus3Lectures,
                'header_name' => $timetableDayPlus3Date,
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayPlus4 lectures*/
            $isHoliday = $holiday->getUserHasHolidayFromDate($timetableDayPlus4Date, $teacherUserPrimeId,
                $teacherId, $teacherUserSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
                /*Do nothing*/
            } else {
                $isHoliday = 0;
                $queryListOfDayPlus4Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time 
                ,subject_id, timetable_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                and school_id = $schoolId and teacher_id = $teacherId and start_time >= '$timetableDayPlus4Date' 
                and end_time <= '$timetableDayPlus5Date' order by start_time asc;";
                $resultListOfDayPlus4Lectures = mysqli_query($this->con, $queryListOfDayPlus4Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus4Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $timetableId = $row['timetable_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectHasImage = 0;
                        $subjectImageLink = "";
                        $subjectAbb = "";
                        $subjectTitle = "";

                        $divisionName = "";
                        $divisionHasImage = 0;
                        $divisionImageLink = "";
                        $divisionAbb = "";

                        $sessionId = 0;
                        $sessionCreated = 0;
                        $sessionTitle = "";
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);

                        $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                        $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                        $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                        $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $sessionId = 0;
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    } else {
                        $classRoomSelected = 0;
                        $classRoomHasImage = 0;
                        $classRoomImageLink = "";
                        $classRoomAbb = "";
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfDayPlus4Lectures, array(
                        '1' => $timetableDailyId,

                        '2' => $divisionName,
                        '3' => $divisionHasImage,
                        '4' => $divisionImageLink,
                        '5' => $divisionAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                }
            }

            if ($isHoliday > 0) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($timetableDayPlus4Date, $teacherUserPrimeId,
                    $teacherId, $teacherUserSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayFrom = new DateTime($holidayFrom);
                $holidayFrom = $holidayFrom->format('jS F l');

                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayTo = new DateTime($holidayTo);
                $holidayTo = $holidayTo->format('jS F l');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            $timetableDayPlus4Date = new DateTime($timetableDayPlus4Date);
            $timetableDayPlus4Date = $timetableDayPlus4Date->format('jS F l');

            array_push($response, array('lectures' => $responseListOfDayPlus4Lectures,
                'header_name' => $timetableDayPlus4Date,
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayPlus5 lectures*/
            $isHoliday = $holiday->getUserHasHolidayFromDate($timetableDayPlus5Date, $teacherUserPrimeId,
                $teacherId, $teacherUserSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
                /*Do nothing*/
            } else {
                $isHoliday = 0;
                $queryListOfDayPlus5Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time 
                ,subject_id, timetable_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                and school_id = $schoolId and teacher_id = $teacherId and start_time >= '$timetableDayPlus5Date' 
                and end_time <= '$timetableDayPlus6Date' order by start_time asc;";
                $resultListOfDayPlus5Lectures = mysqli_query($this->con, $queryListOfDayPlus5Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus5Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $timetableId = $row['timetable_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectHasImage = 0;
                        $subjectImageLink = "";
                        $subjectAbb = "";
                        $subjectTitle = "";

                        $divisionName = "";
                        $divisionHasImage = 0;
                        $divisionImageLink = "";
                        $divisionAbb = "";

                        $sessionId = 0;
                        $sessionCreated = 0;
                        $sessionTitle = "";
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);

                        $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                        $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                        $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                        $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $sessionId = 0;
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    } else {
                        $classRoomSelected = 0;
                        $classRoomHasImage = 0;
                        $classRoomImageLink = "";
                        $classRoomAbb = "";
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfDayPlus5Lectures, array(
                        '1' => $timetableDailyId,

                        '2' => $divisionName,
                        '3' => $divisionHasImage,
                        '4' => $divisionImageLink,
                        '5' => $divisionAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                }
            }

            if ($isHoliday > 0) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($timetableDayPlus5Date, $teacherUserPrimeId,
                    $teacherId, $teacherUserSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayFrom = new DateTime($holidayFrom);
                $holidayFrom = $holidayFrom->format('jS F l');

                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayTo = new DateTime($holidayTo);
                $holidayTo = $holidayTo->format('jS F l');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            $timetableDayPlus5Date = new DateTime($timetableDayPlus5Date);
            $timetableDayPlus5Date = $timetableDayPlus5Date->format('jS F l');

            array_push($response, array('lectures' => $responseListOfDayPlus5Lectures,
                'header_name' => $timetableDayPlus5Date,
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayPlus6 lectures*/
            $isHoliday = $holiday->getUserHasHolidayFromDate($timetableDayPlus6Date, $teacherUserPrimeId,
                $teacherId, $teacherUserSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
                /*Do nothing*/
            } else {
                $isHoliday = 0;
                $queryListOfDayPlus6Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time 
                ,subject_id, timetable_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                and school_id = $schoolId and teacher_id = $teacherId and start_time >= '$timetableDayPlus6Date' 
                and end_time <= '$timetableDayPlus7Date' order by start_time asc;";
                $resultListOfDayPlus6Lectures = mysqli_query($this->con, $queryListOfDayPlus6Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus6Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $timetableId = $row['timetable_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectHasImage = 0;
                        $subjectImageLink = "";
                        $subjectAbb = "";
                        $subjectTitle = "";

                        $divisionName = "";
                        $divisionHasImage = 0;
                        $divisionImageLink = "";
                        $divisionAbb = "";

                        $sessionId = 0;
                        $sessionCreated = 0;
                        $sessionTitle = "";
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);

                        $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                        $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                        $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                        $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $sessionId = 0;
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    } else {
                        $classRoomSelected = 0;
                        $classRoomHasImage = 0;
                        $classRoomImageLink = "";
                        $classRoomAbb = "";
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfDayPlus6Lectures, array(
                        '1' => $timetableDailyId,

                        '2' => $divisionName,
                        '3' => $divisionHasImage,
                        '4' => $divisionImageLink,
                        '5' => $divisionAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                }
            }

            if ($isHoliday > 0) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($timetableDayPlus6Date, $teacherUserPrimeId,
                    $teacherId, $teacherUserSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayFrom = new DateTime($holidayFrom);
                $holidayFrom = $holidayFrom->format('jS F l');

                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayTo = new DateTime($holidayTo);
                $holidayTo = $holidayTo->format('jS F l');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            $timetableDayPlus6Date = new DateTime($timetableDayPlus6Date);
            $timetableDayPlus6Date = $timetableDayPlus6Date->format('jS F l');

            array_push($response, array('lectures' => $responseListOfDayPlus6Lectures,
                'header_name' => $timetableDayPlus6Date,
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayPlus7 lectures*/
            $isHoliday = $holiday->getUserHasHolidayFromDate($timetableDayPlus7Date, $teacherUserPrimeId,
                $teacherId, $teacherUserSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
                /*Do nothing*/
            } else {
                $isHoliday = 0;
                $queryListOfDayPlus7Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time 
                ,subject_id, timetable_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                and school_id = $schoolId and teacher_id = $teacherId and start_time >= '$timetableDayPlus7Date' 
                and end_time <= '$timetableDayPlus8Date' order by start_time asc;";
                $resultListOfDayPlus7Lectures = mysqli_query($this->con, $queryListOfDayPlus7Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus7Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $timetableId = $row['timetable_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectHasImage = 0;
                        $subjectImageLink = "";
                        $subjectAbb = "";
                        $subjectTitle = "";

                        $divisionName = "";
                        $divisionHasImage = 0;
                        $divisionImageLink = "";
                        $divisionAbb = "";

                        $sessionId = 0;
                        $sessionCreated = 0;
                        $sessionTitle = "";
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);

                        $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                        $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                        $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                        $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $sessionId = 0;
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    } else {
                        $classRoomSelected = 0;
                        $classRoomHasImage = 0;
                        $classRoomImageLink = "";
                        $classRoomAbb = "";
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfDayPlus7Lectures, array(
                        '1' => $timetableDailyId,

                        '2' => $divisionName,
                        '3' => $divisionHasImage,
                        '4' => $divisionImageLink,
                        '5' => $divisionAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                }
            }

            if ($isHoliday > 0) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($timetableDayPlus7Date, $teacherUserPrimeId,
                    $teacherId, $teacherUserSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayFrom = new DateTime($holidayFrom);
                $holidayFrom = $holidayFrom->format('jS F l');

                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayTo = new DateTime($holidayTo);
                $holidayTo = $holidayTo->format('jS F l');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            $timetableDayPlus7Date = new DateTime($timetableDayPlus7Date);
            $timetableDayPlus7Date = $timetableDayPlus7Date->format('jS F l');

            array_push($response, array('lectures' => $responseListOfDayPlus7Lectures,
                'header_name' => $timetableDayPlus7Date,
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            if (isset($response)
            ) {
                return $response;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function upcomingStudentTimetable($userAccountId, $schoolId)
    {
        $user = new user();
        $teacher = new teacher();
        $student = new student();
        $todayDate = getTodayDate();

        $response = array();

        $timetableDayPlus1Date = getTodayDate();
        $timetableDayPlus1Date = new DateTime($timetableDayPlus1Date);
        $timetableDayPlus1Date->modify('+1 day');
        $timetableDayPlus1Date = $timetableDayPlus1Date->format('Y-m-d');

        $timetableDayPlus2Date = getTodayDate();
        $timetableDayPlus2Date = new DateTime($timetableDayPlus2Date);
        $timetableDayPlus2Date->modify('+2 day');
        $timetableDayPlus2Date = $timetableDayPlus2Date->format('Y-m-d');

        $timetableDayPlus3Date = getTodayDate();
        $timetableDayPlus3Date = new DateTime($timetableDayPlus3Date);
        $timetableDayPlus3Date->modify('+3 day');
        $timetableDayPlus3Date = $timetableDayPlus3Date->format('Y-m-d');

        $timetableDayPlus4Date = getTodayDate();
        $timetableDayPlus4Date = new DateTime($timetableDayPlus4Date);
        $timetableDayPlus4Date->modify('+4 day');
        $timetableDayPlus4Date = $timetableDayPlus4Date->format('Y-m-d');

        $timetableDayPlus5Date = getTodayDate();
        $timetableDayPlus5Date = new DateTime($timetableDayPlus5Date);
        $timetableDayPlus5Date->modify('+5 day');
        $timetableDayPlus5Date = $timetableDayPlus5Date->format('Y-m-d');

        $timetableDayPlus6Date = getTodayDate();
        $timetableDayPlus6Date = new DateTime($timetableDayPlus6Date);
        $timetableDayPlus6Date->modify('+6 day');
        $timetableDayPlus6Date = $timetableDayPlus6Date->format('Y-m-d');

        $timetableDayPlus7Date = getTodayDate();
        $timetableDayPlus7Date = new DateTime($timetableDayPlus7Date);
        $timetableDayPlus7Date->modify('+7 day');
        $timetableDayPlus7Date = $timetableDayPlus7Date->format('Y-m-d');

        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($userAccountId);
        $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($userAccountId);

        try {
            $isDeleted = 0;
            $student = new student();
            $subject = new subject();
            $session = new session();
            $classroom = new classroom();
            $holiday = new holiday();
            $chapter = new chapter();

            $responseListOfTodaysLectures = array();
            $responseListOfDayPlus1Lectures = array();
            $responseListOfDayPlus2Lectures = array();
            $responseListOfDayPlus3Lectures = array();
            $responseListOfDayPlus4Lectures = array();
            $responseListOfDayPlus5Lectures = array();
            $responseListOfDayPlus6Lectures = array();
            $responseListOfDayPlus7Lectures = array();

            /*Lecture state
            over = 0
            in_process = 1
            upcoming = 2
            */

            /*today*/
            $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);
            $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $studentUserPrimeId, $userAccountId, $studentUserSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
                /*Do nothing*/
            } else {
                $isHoliday = 0;
                $queryListOfTodaysLectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time 
                ,subject_id, teacher_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                and school_id = $schoolId and timetable_id = $timetableId order by period_number asc;";
                $resultListOfTodaysLectures = mysqli_query($this->con, $queryListOfTodaysLectures);
                while ($row = mysqli_fetch_array($resultListOfTodaysLectures)) {

                    $timetableDailyId = $row['timetable_daily_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectId = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                    }

                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";

                    $sessionId = 0;
                    $sessionCreated = 0;
                    $sessionTitle = "";
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                        $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                    } else {
                        $classRoomSelected = 0;
                        $classRoomHasImage = 0;
                        $classRoomImageLink = "";
                        $classRoomAbb = "";
                        $classRoomTitle = "";
                    }

                    if ($isBreak > 0) {
                        array_push($responseListOfTodaysLectures, array(
                            '1' => $timetableDailyId,

                            '2' => $teacherName,
                            '3' => $teacherHasImage,
                            '4' => $teacherImageLink,
                            '5' => $teacherAbb,

                            '6' => $subjectTitle,
                            '7' => $subjectHasImage,
                            '8' => $subjectImageLink,
                            '9' => $subjectAbb,

                            'a' => $isBreak,
                            'b' => $startTime,
                            'c' => $endTime,
                            'd' => $row['period_number'],
                            'e' => $lectureState,

                            'f' => $chapterSelected,
                            'g' => $chapterTitle,
                            'h' => $chapterPosition,

                            'i' => 1, // is_today

                            'j' => $sessionCreated,
                            'k' => $sessionId,
                            'l' => $sessionTitle,

                            'm' => $classRoomSelected,
                            'n' => $classRoomTitle,
                            'o' => $classRoomHasImage,
                            'p' => $classRoomImageLink,
                            'q' => $classRoomAbb
                        ));
                    } else if ($subject->studentHasTheSubject($subjectId, $userAccountId)) {
                        $teacherId = $row['teacher_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $sessionId = 0;
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }

                        array_push($responseListOfTodaysLectures, array(
                            '1' => $timetableDailyId,

                            '2' => $teacherName,
                            '3' => $teacherHasImage,
                            '4' => $teacherImageLink,
                            '5' => $teacherAbb,

                            '6' => $subjectTitle,
                            '7' => $subjectHasImage,
                            '8' => $subjectImageLink,
                            '9' => $subjectAbb,

                            'a' => $isBreak,
                            'b' => $startTime,
                            'c' => $endTime,
                            'd' => $row['period_number'],
                            'e' => $lectureState,

                            'f' => $chapterSelected,
                            'g' => $chapterTitle,
                            'h' => $chapterPosition,

                            'i' => 1, // is_today

                            'j' => $sessionCreated,
                            'k' => $sessionId,
                            'l' => $sessionTitle,

                            'm' => $classRoomSelected,
                            'n' => $classRoomTitle,
                            'o' => $classRoomHasImage,
                            'p' => $classRoomImageLink,
                            'q' => $classRoomAbb
                        ));
                    }
                }
            }

            if ($isHoliday > 0) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($todayDate, $studentUserPrimeId, $userAccountId,
                    $studentUserSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayFrom = new DateTime($holidayFrom);
                $holidayFrom = $holidayFrom->format('jS F l');

                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayTo = new DateTime($holidayTo);
                $holidayTo = $holidayTo->format('jS F l');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            array_push($response, array('lectures' => $responseListOfTodaysLectures,
                'header_name' => "Today",
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayPlus1 lectures*/
            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $timetableDayPlus1Date);
            $isHoliday = $holiday->getUserHasHolidayFromDate($timetableDayPlus1Date, $studentUserPrimeId, $userAccountId, $studentUserSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
                /*Do nothing*/
            } else {
                $isHoliday = 0;
                $queryListOfDayPlus1Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time 
                ,subject_id, teacher_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id = $timetableId order by period_number asc;";
                $resultListOfDayPlus1Lectures = mysqli_query($this->con, $queryListOfDayPlus1Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus1Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectId = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                    }

                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";

                    $sessionId = 0;
                    $sessionCreated = 0;
                    $sessionTitle = "";
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    } else {
                        $classRoomSelected = 0;
                        $classRoomHasImage = 0;
                        $classRoomImageLink = "";
                        $classRoomAbb = "";
                        $classRoomTitle = "";
                    }

                    if ($isBreak > 0) {
                        array_push($responseListOfDayPlus1Lectures, array(
                            '1' => $timetableDailyId,

                            '2' => $teacherName,
                            '3' => $teacherHasImage,
                            '4' => $teacherImageLink,
                            '5' => $teacherAbb,

                            '6' => $subjectTitle,
                            '7' => $subjectHasImage,
                            '8' => $subjectImageLink,
                            '9' => $subjectAbb,

                            'a' => $isBreak,
                            'b' => $startTime,
                            'c' => $endTime,
                            'd' => $row['period_number'],
                            'e' => $lectureState,

                            'f' => $chapterSelected,
                            'g' => $chapterTitle,
                            'h' => $chapterPosition,

                            'i' => 0, // is_today

                            'j' => $sessionCreated,
                            'k' => $sessionId,
                            'l' => $sessionTitle,

                            'm' => $classRoomSelected,
                            'n' => $classRoomTitle,
                            'o' => $classRoomHasImage,
                            'p' => $classRoomImageLink,
                            'q' => $classRoomAbb
                        ));
                    } else if ($subject->studentHasTheSubject($subjectId, $userAccountId)) {
                        $teacherId = $row['teacher_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $sessionId = 0;
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }

                        array_push($responseListOfDayPlus1Lectures, array(
                            '1' => $timetableDailyId,

                            '2' => $teacherName,
                            '3' => $teacherHasImage,
                            '4' => $teacherImageLink,
                            '5' => $teacherAbb,

                            '6' => $subjectTitle,
                            '7' => $subjectHasImage,
                            '8' => $subjectImageLink,
                            '9' => $subjectAbb,

                            'a' => $isBreak,
                            'b' => $startTime,
                            'c' => $endTime,
                            'd' => $row['period_number'],
                            'e' => $lectureState,

                            'f' => $chapterSelected,
                            'g' => $chapterTitle,
                            'h' => $chapterPosition,

                            'i' => 0, // is_today

                            'j' => $sessionCreated,
                            'k' => $sessionId,
                            'l' => $sessionTitle,

                            'm' => $classRoomSelected,
                            'n' => $classRoomTitle,
                            'o' => $classRoomHasImage,
                            'p' => $classRoomImageLink,
                            'q' => $classRoomAbb
                        ));
                    }
                }
            }

            if ($isHoliday > 0) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($timetableDayPlus1Date, $studentUserPrimeId, $userAccountId, $studentUserSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayFrom = new DateTime($holidayFrom);
                $holidayFrom = $holidayFrom->format('jS F l');

                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayTo = new DateTime($holidayTo);
                $holidayTo = $holidayTo->format('jS F l');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            $timetableDayPlus1Date = new DateTime($timetableDayPlus1Date);
            $timetableDayPlus1Date = $timetableDayPlus1Date->format('jS F l');

            array_push($response, array('lectures' => $responseListOfDayPlus1Lectures,
                'header_name' => $timetableDayPlus1Date,
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayPlus2 lectures*/
            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $timetableDayPlus2Date);
            $isHoliday = $holiday->getUserHasHolidayFromDate($timetableDayPlus2Date, $studentUserPrimeId, $userAccountId, $studentUserSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
                /*Do nothing*/
            } else {
                $isHoliday = 0;
                $queryListOfDayPlus2Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time 
                ,subject_id, teacher_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id = $timetableId order by period_number asc;";
                $resultListOfDayPlus2Lectures = mysqli_query($this->con, $queryListOfDayPlus2Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus2Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectId = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                    }

                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";

                    $sessionId = 0;
                    $sessionCreated = 0;
                    $sessionTitle = "";
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    } else {
                        $classRoomSelected = 0;
                        $classRoomHasImage = 0;
                        $classRoomImageLink = "";
                        $classRoomAbb = "";
                        $classRoomTitle = "";
                    }

                    if ($isBreak > 0) {
                        array_push($responseListOfDayPlus2Lectures, array(
                            '1' => $timetableDailyId,

                            '2' => $teacherName,
                            '3' => $teacherHasImage,
                            '4' => $teacherImageLink,
                            '5' => $teacherAbb,

                            '6' => $subjectTitle,
                            '7' => $subjectHasImage,
                            '8' => $subjectImageLink,
                            '9' => $subjectAbb,

                            'a' => $isBreak,
                            'b' => $startTime,
                            'c' => $endTime,
                            'd' => $row['period_number'],
                            'e' => $lectureState,

                            'f' => $chapterSelected,
                            'g' => $chapterTitle,
                            'h' => $chapterPosition,

                            'i' => 0, // is_today

                            'j' => $sessionCreated,
                            'k' => $sessionId,
                            'l' => $sessionTitle,

                            'm' => $classRoomSelected,
                            'n' => $classRoomTitle,
                            'o' => $classRoomHasImage,
                            'p' => $classRoomImageLink,
                            'q' => $classRoomAbb
                        ));
                    } else if ($subject->studentHasTheSubject($subjectId, $userAccountId)) {
                        $teacherId = $row['teacher_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $sessionId = 0;
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }

                        array_push($responseListOfDayPlus2Lectures, array(
                            '1' => $timetableDailyId,

                            '2' => $teacherName,
                            '3' => $teacherHasImage,
                            '4' => $teacherImageLink,
                            '5' => $teacherAbb,

                            '6' => $subjectTitle,
                            '7' => $subjectHasImage,
                            '8' => $subjectImageLink,
                            '9' => $subjectAbb,

                            'a' => $isBreak,
                            'b' => $startTime,
                            'c' => $endTime,
                            'd' => $row['period_number'],
                            'e' => $lectureState,

                            'f' => $chapterSelected,
                            'g' => $chapterTitle,
                            'h' => $chapterPosition,

                            'i' => 0, // is_today

                            'j' => $sessionCreated,
                            'k' => $sessionId,
                            'l' => $sessionTitle,

                            'm' => $classRoomSelected,
                            'n' => $classRoomTitle,
                            'o' => $classRoomHasImage,
                            'p' => $classRoomImageLink,
                            'q' => $classRoomAbb
                        ));
                    }
                }
            }

            if ($isHoliday > 0) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($timetableDayPlus2Date, $studentUserPrimeId, $userAccountId, $studentUserSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayFrom = new DateTime($holidayFrom);
                $holidayFrom = $holidayFrom->format('jS F l');

                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayTo = new DateTime($holidayTo);
                $holidayTo = $holidayTo->format('jS F l');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            $timetableDayPlus2Date = new DateTime($timetableDayPlus2Date);
            $timetableDayPlus2Date = $timetableDayPlus2Date->format('jS F l');

            array_push($response, array('lectures' => $responseListOfDayPlus2Lectures,
                'header_name' => $timetableDayPlus2Date,
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayPlus3 lectures*/
            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $timetableDayPlus3Date);
            $isHoliday = $holiday->getUserHasHolidayFromDate($timetableDayPlus3Date, $studentUserPrimeId, $userAccountId, $studentUserSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
                /*Do nothing*/
            } else {
                $isHoliday = 0;
                $queryListOfDayPlus3Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time 
                ,subject_id, teacher_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id = $timetableId order by period_number asc;";
                $resultListOfDayPlus3Lectures = mysqli_query($this->con, $queryListOfDayPlus3Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus3Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectId = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                    }

                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";

                    $sessionId = 0;
                    $sessionCreated = 0;
                    $sessionTitle = "";
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    } else {
                        $classRoomSelected = 0;
                        $classRoomHasImage = 0;
                        $classRoomImageLink = "";
                        $classRoomAbb = "";
                        $classRoomTitle = "";
                    }

                    if ($isBreak > 0) {
                        array_push($responseListOfDayPlus3Lectures, array(
                            '1' => $timetableDailyId,

                            '2' => $teacherName,
                            '3' => $teacherHasImage,
                            '4' => $teacherImageLink,
                            '5' => $teacherAbb,

                            '6' => $subjectTitle,
                            '7' => $subjectHasImage,
                            '8' => $subjectImageLink,
                            '9' => $subjectAbb,

                            'a' => $isBreak,
                            'b' => $startTime,
                            'c' => $endTime,
                            'd' => $row['period_number'],
                            'e' => $lectureState,

                            'f' => $chapterSelected,
                            'g' => $chapterTitle,
                            'h' => $chapterPosition,

                            'i' => 0, // is_today

                            'j' => $sessionCreated,
                            'k' => $sessionId,
                            'l' => $sessionTitle,

                            'm' => $classRoomSelected,
                            'n' => $classRoomTitle,
                            'o' => $classRoomHasImage,
                            'p' => $classRoomImageLink,
                            'q' => $classRoomAbb
                        ));
                    } else if ($subject->studentHasTheSubject($subjectId, $userAccountId)) {
                        $teacherId = $row['teacher_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $sessionId = 0;
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }

                        array_push($responseListOfDayPlus3Lectures, array(
                            '1' => $timetableDailyId,

                            '2' => $teacherName,
                            '3' => $teacherHasImage,
                            '4' => $teacherImageLink,
                            '5' => $teacherAbb,

                            '6' => $subjectTitle,
                            '7' => $subjectHasImage,
                            '8' => $subjectImageLink,
                            '9' => $subjectAbb,

                            'a' => $isBreak,
                            'b' => $startTime,
                            'c' => $endTime,
                            'd' => $row['period_number'],
                            'e' => $lectureState,

                            'f' => $chapterSelected,
                            'g' => $chapterTitle,
                            'h' => $chapterPosition,

                            'i' => 0, // is_today

                            'j' => $sessionCreated,
                            'k' => $sessionId,
                            'l' => $sessionTitle,

                            'm' => $classRoomSelected,
                            'n' => $classRoomTitle,
                            'o' => $classRoomHasImage,
                            'p' => $classRoomImageLink,
                            'q' => $classRoomAbb
                        ));
                    }
                }
            }

            if ($isHoliday > 0) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($timetableDayPlus3Date, $studentUserPrimeId, $userAccountId, $studentUserSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayFrom = new DateTime($holidayFrom);
                $holidayFrom = $holidayFrom->format('jS F l');

                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayTo = new DateTime($holidayTo);
                $holidayTo = $holidayTo->format('jS F l');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            $timetableDayPlus3Date = new DateTime($timetableDayPlus3Date);
            $timetableDayPlus3Date = $timetableDayPlus3Date->format('jS F l');

            array_push($response, array('lectures' => $responseListOfDayPlus3Lectures,
                'header_name' => $timetableDayPlus3Date,
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayPlus4 lectures*/
            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $timetableDayPlus4Date);
            $isHoliday = $holiday->getUserHasHolidayFromDate($timetableDayPlus4Date, $studentUserPrimeId, $userAccountId, $studentUserSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
                /*Do nothing*/
            } else {
                $isHoliday = 0;
                $queryListOfDayPlus4Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time 
                ,subject_id, teacher_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id = $timetableId order by period_number asc;";
                $resultListOfDayPlus4Lectures = mysqli_query($this->con, $queryListOfDayPlus4Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus4Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectId = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                    }

                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";

                    $sessionId = 0;
                    $sessionCreated = 0;
                    $sessionTitle = "";
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    } else {
                        $classRoomSelected = 0;
                        $classRoomHasImage = 0;
                        $classRoomImageLink = "";
                        $classRoomAbb = "";
                        $classRoomTitle = "";
                    }

                    if ($isBreak > 0) {
                        array_push($responseListOfDayPlus4Lectures, array(
                            '1' => $timetableDailyId,

                            '2' => $teacherName,
                            '3' => $teacherHasImage,
                            '4' => $teacherImageLink,
                            '5' => $teacherAbb,

                            '6' => $subjectTitle,
                            '7' => $subjectHasImage,
                            '8' => $subjectImageLink,
                            '9' => $subjectAbb,

                            'a' => $isBreak,
                            'b' => $startTime,
                            'c' => $endTime,
                            'd' => $row['period_number'],
                            'e' => $lectureState,

                            'f' => $chapterSelected,
                            'g' => $chapterTitle,
                            'h' => $chapterPosition,

                            'i' => 0, // is_today

                            'j' => $sessionCreated,
                            'k' => $sessionId,
                            'l' => $sessionTitle,

                            'm' => $classRoomSelected,
                            'n' => $classRoomTitle,
                            'o' => $classRoomHasImage,
                            'p' => $classRoomImageLink,
                            'q' => $classRoomAbb
                        ));
                    } else if ($subject->studentHasTheSubject($subjectId, $userAccountId)) {
                        $teacherId = $row['teacher_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $sessionId = 0;
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }

                        array_push($responseListOfDayPlus4Lectures, array(
                            '1' => $timetableDailyId,

                            '2' => $teacherName,
                            '3' => $teacherHasImage,
                            '4' => $teacherImageLink,
                            '5' => $teacherAbb,

                            '6' => $subjectTitle,
                            '7' => $subjectHasImage,
                            '8' => $subjectImageLink,
                            '9' => $subjectAbb,

                            'a' => $isBreak,
                            'b' => $startTime,
                            'c' => $endTime,
                            'd' => $row['period_number'],
                            'e' => $lectureState,

                            'f' => $chapterSelected,
                            'g' => $chapterTitle,
                            'h' => $chapterPosition,

                            'i' => 0, // is_today

                            'j' => $sessionCreated,
                            'k' => $sessionId,
                            'l' => $sessionTitle,

                            'm' => $classRoomSelected,
                            'n' => $classRoomTitle,
                            'o' => $classRoomHasImage,
                            'p' => $classRoomImageLink,
                            'q' => $classRoomAbb
                        ));
                    }
                }
            }

            if ($isHoliday > 0) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($timetableDayPlus4Date, $studentUserPrimeId, $userAccountId, $studentUserSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayFrom = new DateTime($holidayFrom);
                $holidayFrom = $holidayFrom->format('jS F l');

                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayTo = new DateTime($holidayTo);
                $holidayTo = $holidayTo->format('jS F l');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            $timetableDayPlus4Date = new DateTime($timetableDayPlus4Date);
            $timetableDayPlus4Date = $timetableDayPlus4Date->format('jS F l');

            array_push($response, array('lectures' => $responseListOfDayPlus4Lectures,
                'header_name' => $timetableDayPlus4Date,
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayPlus5 lectures*/
            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $timetableDayPlus5Date);
            $isHoliday = $holiday->getUserHasHolidayFromDate($timetableDayPlus5Date, $studentUserPrimeId, $userAccountId, $studentUserSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
                /*Do nothing*/
            } else {
                $isHoliday = 0;
                $queryListOfDayPlus5Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time 
                ,subject_id, teacher_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id = $timetableId order by period_number asc;";
                $resultListOfDayPlus5Lectures = mysqli_query($this->con, $queryListOfDayPlus5Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus5Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectId = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                    }

                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";

                    $sessionId = 0;
                    $sessionCreated = 0;
                    $sessionTitle = "";
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    } else {
                        $classRoomSelected = 0;
                        $classRoomHasImage = 0;
                        $classRoomImageLink = "";
                        $classRoomAbb = "";
                        $classRoomTitle = "";
                    }

                    if ($isBreak > 0) {
                        array_push($responseListOfDayPlus5Lectures, array(
                            '1' => $timetableDailyId,

                            '2' => $teacherName,
                            '3' => $teacherHasImage,
                            '4' => $teacherImageLink,
                            '5' => $teacherAbb,

                            '6' => $subjectTitle,
                            '7' => $subjectHasImage,
                            '8' => $subjectImageLink,
                            '9' => $subjectAbb,

                            'a' => $isBreak,
                            'b' => $startTime,
                            'c' => $endTime,
                            'd' => $row['period_number'],
                            'e' => $lectureState,

                            'f' => $chapterSelected,
                            'g' => $chapterTitle,
                            'h' => $chapterPosition,

                            'i' => 0, // is_today

                            'j' => $sessionCreated,
                            'k' => $sessionId,
                            'l' => $sessionTitle,

                            'm' => $classRoomSelected,
                            'n' => $classRoomTitle,
                            'o' => $classRoomHasImage,
                            'p' => $classRoomImageLink,
                            'q' => $classRoomAbb
                        ));
                    } else if ($subject->studentHasTheSubject($subjectId, $userAccountId)) {
                        $teacherId = $row['teacher_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $sessionId = 0;
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }

                        array_push($responseListOfDayPlus5Lectures, array(
                            '1' => $timetableDailyId,

                            '2' => $teacherName,
                            '3' => $teacherHasImage,
                            '4' => $teacherImageLink,
                            '5' => $teacherAbb,

                            '6' => $subjectTitle,
                            '7' => $subjectHasImage,
                            '8' => $subjectImageLink,
                            '9' => $subjectAbb,

                            'a' => $isBreak,
                            'b' => $startTime,
                            'c' => $endTime,
                            'd' => $row['period_number'],
                            'e' => $lectureState,

                            'f' => $chapterSelected,
                            'g' => $chapterTitle,
                            'h' => $chapterPosition,

                            'i' => 0, // is_today

                            'j' => $sessionCreated,
                            'k' => $sessionId,
                            'l' => $sessionTitle,

                            'm' => $classRoomSelected,
                            'n' => $classRoomTitle,
                            'o' => $classRoomHasImage,
                            'p' => $classRoomImageLink,
                            'q' => $classRoomAbb
                        ));
                    }
                }
            }

            if ($isHoliday > 0) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($timetableDayPlus5Date, $studentUserPrimeId, $userAccountId, $studentUserSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayFrom = new DateTime($holidayFrom);
                $holidayFrom = $holidayFrom->format('jS F l');

                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayTo = new DateTime($holidayTo);
                $holidayTo = $holidayTo->format('jS F l');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            $timetableDayPlus5Date = new DateTime($timetableDayPlus5Date);
            $timetableDayPlus5Date = $timetableDayPlus5Date->format('jS F l');

            array_push($response, array('lectures' => $responseListOfDayPlus5Lectures,
                'header_name' => $timetableDayPlus5Date,
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayPlus6 lectures*/
            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $timetableDayPlus6Date);
            $isHoliday = $holiday->getUserHasHolidayFromDate($timetableDayPlus6Date, $studentUserPrimeId, $userAccountId, $studentUserSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
                /*Do nothing*/
            } else {
                $isHoliday = 0;
                $queryListOfDayPlus6Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time 
                ,subject_id, teacher_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id = $timetableId order by period_number asc;";
                $resultListOfDayPlus6Lectures = mysqli_query($this->con, $queryListOfDayPlus6Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus6Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectId = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                    }

                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";

                    $sessionId = 0;
                    $sessionCreated = 0;
                    $sessionTitle = "";
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    } else {
                        $classRoomSelected = 0;
                        $classRoomHasImage = 0;
                        $classRoomImageLink = "";
                        $classRoomAbb = "";
                        $classRoomTitle = "";
                    }

                    if ($isBreak > 0) {
                        array_push($responseListOfDayPlus6Lectures, array(
                            '1' => $timetableDailyId,

                            '2' => $teacherName,
                            '3' => $teacherHasImage,
                            '4' => $teacherImageLink,
                            '5' => $teacherAbb,

                            '6' => $subjectTitle,
                            '7' => $subjectHasImage,
                            '8' => $subjectImageLink,
                            '9' => $subjectAbb,

                            'a' => $isBreak,
                            'b' => $startTime,
                            'c' => $endTime,
                            'd' => $row['period_number'],
                            'e' => $lectureState,

                            'f' => $chapterSelected,
                            'g' => $chapterTitle,
                            'h' => $chapterPosition,

                            'i' => 0, // is_today

                            'j' => $sessionCreated,
                            'k' => $sessionId,
                            'l' => $sessionTitle,

                            'm' => $classRoomSelected,
                            'n' => $classRoomTitle,
                            'o' => $classRoomHasImage,
                            'p' => $classRoomImageLink,
                            'q' => $classRoomAbb
                        ));
                    } else if ($subject->studentHasTheSubject($subjectId, $userAccountId)) {
                        $teacherId = $row['teacher_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $sessionId = 0;
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }

                        array_push($responseListOfDayPlus6Lectures, array(
                            '1' => $timetableDailyId,

                            '2' => $teacherName,
                            '3' => $teacherHasImage,
                            '4' => $teacherImageLink,
                            '5' => $teacherAbb,

                            '6' => $subjectTitle,
                            '7' => $subjectHasImage,
                            '8' => $subjectImageLink,
                            '9' => $subjectAbb,

                            'a' => $isBreak,
                            'b' => $startTime,
                            'c' => $endTime,
                            'd' => $row['period_number'],
                            'e' => $lectureState,

                            'f' => $chapterSelected,
                            'g' => $chapterTitle,
                            'h' => $chapterPosition,

                            'i' => 0, // is_today

                            'j' => $sessionCreated,
                            'k' => $sessionId,
                            'l' => $sessionTitle,

                            'm' => $classRoomSelected,
                            'n' => $classRoomTitle,
                            'o' => $classRoomHasImage,
                            'p' => $classRoomImageLink,
                            'q' => $classRoomAbb
                        ));
                    }
                }
            }

            if ($isHoliday > 0) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($timetableDayPlus6Date, $studentUserPrimeId, $userAccountId, $studentUserSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayFrom = new DateTime($holidayFrom);
                $holidayFrom = $holidayFrom->format('jS F l');

                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayTo = new DateTime($holidayTo);
                $holidayTo = $holidayTo->format('jS F l');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            $timetableDayPlus6Date = new DateTime($timetableDayPlus6Date);
            $timetableDayPlus6Date = $timetableDayPlus6Date->format('jS F l');

            array_push($response, array('lectures' => $responseListOfDayPlus6Lectures,
                'header_name' => $timetableDayPlus6Date,
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayPlus7 lectures*/
            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $timetableDayPlus7Date);
            $isHoliday = $holiday->getUserHasHolidayFromDate($timetableDayPlus7Date, $studentUserPrimeId, $userAccountId, $studentUserSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
                /*Do nothing*/
            } else {
                $isHoliday = 0;
                $queryListOfDayPlus7Lectures = "select timetable_daily_id, is_break, is_in_process, is_over, start_time, end_time 
                ,subject_id, teacher_id, class_room_location_id, period_number from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id = $timetableId order by period_number asc;";
                $resultListOfDayPlus7Lectures = mysqli_query($this->con, $queryListOfDayPlus7Lectures);
                while ($row = mysqli_fetch_array($resultListOfDayPlus7Lectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $isBreak = $row['is_break'];

                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $startTime = $row['start_time'];
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $row['end_time'];
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectId = 0;
                    } else {
                        $subjectId = $row['subject_id'];
                    }

                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";

                    $sessionId = 0;
                    $sessionCreated = 0;
                    $sessionTitle = "";
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;

                    $classRoomLocationId = $row['class_room_location_id'];
                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    } else {
                        $classRoomSelected = 0;
                        $classRoomHasImage = 0;
                        $classRoomImageLink = "";
                        $classRoomAbb = "";
                        $classRoomTitle = "";
                    }

                    if ($isBreak > 0) {
                        array_push($responseListOfDayPlus7Lectures, array(
                            '1' => $timetableDailyId,

                            '2' => $teacherName,
                            '3' => $teacherHasImage,
                            '4' => $teacherImageLink,
                            '5' => $teacherAbb,

                            '6' => $subjectTitle,
                            '7' => $subjectHasImage,
                            '8' => $subjectImageLink,
                            '9' => $subjectAbb,

                            'a' => $isBreak,
                            'b' => $startTime,
                            'c' => $endTime,
                            'd' => $row['period_number'],
                            'e' => $lectureState,

                            'f' => $chapterSelected,
                            'g' => $chapterTitle,
                            'h' => $chapterPosition,

                            'i' => 0, // is_today

                            'j' => $sessionCreated,
                            'k' => $sessionId,
                            'l' => $sessionTitle,

                            'm' => $classRoomSelected,
                            'n' => $classRoomTitle,
                            'o' => $classRoomHasImage,
                            'p' => $classRoomImageLink,
                            'q' => $classRoomAbb
                        ));
                    } else if ($subject->studentHasTheSubject($subjectId, $userAccountId)) {
                        $teacherId = $row['teacher_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $sessionId = 0;
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }

                        array_push($responseListOfDayPlus7Lectures, array(
                            '1' => $timetableDailyId,

                            '2' => $teacherName,
                            '3' => $teacherHasImage,
                            '4' => $teacherImageLink,
                            '5' => $teacherAbb,

                            '6' => $subjectTitle,
                            '7' => $subjectHasImage,
                            '8' => $subjectImageLink,
                            '9' => $subjectAbb,

                            'a' => $isBreak,
                            'b' => $startTime,
                            'c' => $endTime,
                            'd' => $row['period_number'],
                            'e' => $lectureState,

                            'f' => $chapterSelected,
                            'g' => $chapterTitle,
                            'h' => $chapterPosition,

                            'i' => 0, // is_today

                            'j' => $sessionCreated,
                            'k' => $sessionId,
                            'l' => $sessionTitle,

                            'm' => $classRoomSelected,
                            'n' => $classRoomTitle,
                            'o' => $classRoomHasImage,
                            'p' => $classRoomImageLink,
                            'q' => $classRoomAbb
                        ));
                    }
                }
            }

            if ($isHoliday > 0) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($timetableDayPlus7Date, $studentUserPrimeId, $userAccountId, $studentUserSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayFrom = new DateTime($holidayFrom);
                $holidayFrom = $holidayFrom->format('jS F l');

                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayTo = new DateTime($holidayTo);
                $holidayTo = $holidayTo->format('jS F l');
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            $timetableDayPlus7Date = new DateTime($timetableDayPlus7Date);
            $timetableDayPlus7Date = $timetableDayPlus7Date->format('jS F l');

            array_push($response, array('lectures' => $responseListOfDayPlus7Lectures,
                'header_name' => $timetableDayPlus7Date,
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            if (isset($response)
            ) {
                return $response;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTemplateTimetable($studentId, $schoolDivId, $schoolId)
    {
        try {
            $isDeleted = 0;
            $user = new user();
            $subject = new subject();
            $teacher = new teacher();
            $classroom = new classroom();

            $response = array();

            $responseListOfDayNumber0Lectures = array();
            $responseListOfDayNumber1Lectures = array();
            $responseListOfDayNumber2Lectures = array();
            $responseListOfDayNumber3Lectures = array();
            $responseListOfDayNumber4Lectures = array();
            $responseListOfDayNumber5Lectures = array();
            $responseListOfDayNumber6Lectures = array();

            /*DayNumber0*/
            $dayNumber = 0;
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time, subject_id,  
            teacher_id, class_room_location_id, period_number from timetable_template where is_deleted = $isDeleted 
            and school_id = $schoolId and school_div_id = $schoolDivId and day_number = $dayNumber 
            order by period_number asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $isBreak = $row['is_break'];
                $lectureState = 2;
                $startTime = $row['start_time'];
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $row['end_time'];
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $sessionId = 0;
                $sessionCreated = 0;
                $sessionTitle = "";
                $chapterSelected = 0;
                $chapterTitle = "";
                $chapterPosition = 0;

                if ($isBreak > 0) {
                    $subjectId = 0;
                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";
                } else {
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                }

                $classRoomLocationId = $row['class_room_location_id'];
                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                } else {
                    $classRoomSelected = 0;
                    $classRoomHasImage = 0;
                    $classRoomImageLink = "";
                    $classRoomAbb = "";
                    $classRoomTitle = "";
                }

                if ($isBreak > 0) {
                    array_push($responseListOfDayNumber0Lectures, array(
                        '1' => $timetableTemplateId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                } else if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                    array_push($responseListOfDayNumber0Lectures, array(
                        '1' => $timetableTemplateId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                }
            }

            $isHoliday = 0;
            $holidayId = 0;
            $holidayTitle = "";
            $holidayDescription = "";
            $holidayHasImage = 0;
            $holidayImageLink = "";
            $holidayFrom = "";
            $holidayTo = "";

            array_push($response, array('lectures' => $responseListOfDayNumber0Lectures,
                'header_name' => "Monday",
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayNumber1*/
            $dayNumber = 1;
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time, subject_id,  
            teacher_id, class_room_location_id, period_number from timetable_template where is_deleted = $isDeleted 
            and school_id = $schoolId and school_div_id = $schoolDivId and day_number = $dayNumber 
            order by period_number asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $isBreak = $row['is_break'];
                $lectureState = 2;

                $startTime = $row['start_time'];
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $row['end_time'];
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $sessionId = 0;
                $sessionCreated = 0;
                $sessionTitle = "";
                $chapterSelected = 0;
                $chapterTitle = "";
                $chapterPosition = 0;

                if ($isBreak > 0) {
                    $subjectId = 0;
                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";
                } else {
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                }

                $classRoomLocationId = $row['class_room_location_id'];
                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                } else {
                    $classRoomSelected = 0;
                    $classRoomHasImage = 0;
                    $classRoomImageLink = "";
                    $classRoomAbb = "";
                    $classRoomTitle = "";
                }

                if ($isBreak > 0) {
                    array_push($responseListOfDayNumber1Lectures, array(
                        '1' => $timetableTemplateId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                } else if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                    array_push($responseListOfDayNumber1Lectures, array(
                        '1' => $timetableTemplateId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                }
            }

            $isHoliday = 0;
            $holidayId = 0;
            $holidayTitle = "";
            $holidayDescription = "";
            $holidayHasImage = 0;
            $holidayImageLink = "";
            $holidayFrom = "";
            $holidayTo = "";

            array_push($response, array('lectures' => $responseListOfDayNumber1Lectures,
                'header_name' => "Tuesday",
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayNumber2*/
            $dayNumber = 2;
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time, subject_id,  
            teacher_id, class_room_location_id, period_number from timetable_template where is_deleted = $isDeleted 
            and school_id = $schoolId and school_div_id = $schoolDivId and day_number = $dayNumber 
            order by period_number asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $isBreak = $row['is_break'];
                $lectureState = 2;

                $startTime = $row['start_time'];
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $row['end_time'];
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $sessionId = 0;
                $sessionCreated = 0;
                $sessionTitle = "";
                $chapterSelected = 0;
                $chapterTitle = "";
                $chapterPosition = 0;

                if ($isBreak > 0) {
                    $subjectId = 0;
                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";
                } else {
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                }

                $classRoomLocationId = $row['class_room_location_id'];
                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                } else {
                    $classRoomSelected = 0;
                    $classRoomHasImage = 0;
                    $classRoomImageLink = "";
                    $classRoomAbb = "";
                    $classRoomTitle = "";
                }

                if ($isBreak > 0) {
                    array_push($responseListOfDayNumber2Lectures, array(
                        '1' => $timetableTemplateId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                } else if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                    array_push($responseListOfDayNumber2Lectures, array(
                        '1' => $timetableTemplateId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                }
            }

            $isHoliday = 0;
            $holidayId = 0;
            $holidayTitle = "";
            $holidayDescription = "";
            $holidayHasImage = 0;
            $holidayImageLink = "";
            $holidayFrom = "";
            $holidayTo = "";

            array_push($response, array('lectures' => $responseListOfDayNumber2Lectures,
                'header_name' => "Wednesday",
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayNumber3*/
            $dayNumber = 3;
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time, subject_id,  
            teacher_id, class_room_location_id, period_number from timetable_template where is_deleted = $isDeleted 
            and school_id = $schoolId and school_div_id = $schoolDivId and day_number = $dayNumber 
            order by period_number asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $isBreak = $row['is_break'];
                $lectureState = 2;

                $startTime = $row['start_time'];
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $row['end_time'];
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $sessionId = 0;
                $sessionCreated = 0;
                $sessionTitle = "";
                $chapterSelected = 0;
                $chapterTitle = "";
                $chapterPosition = 0;

                if ($isBreak > 0) {
                    $subjectId = 0;
                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";
                } else {
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                }

                $classRoomLocationId = $row['class_room_location_id'];
                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                } else {
                    $classRoomSelected = 0;
                    $classRoomHasImage = 0;
                    $classRoomImageLink = "";
                    $classRoomAbb = "";
                    $classRoomTitle = "";
                }

                if ($isBreak > 0) {
                    array_push($responseListOfDayNumber3Lectures, array(
                        '1' => $timetableTemplateId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                } else if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                    array_push($responseListOfDayNumber3Lectures, array(
                        '1' => $timetableTemplateId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                }
            }

            $isHoliday = 0;
            $holidayId = 0;
            $holidayTitle = "";
            $holidayDescription = "";
            $holidayHasImage = 0;
            $holidayImageLink = "";
            $holidayFrom = "";
            $holidayTo = "";

            array_push($response, array('lectures' => $responseListOfDayNumber3Lectures,
                'header_name' => "Thursday",
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayNumber4*/
            $dayNumber = 4;
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time, subject_id,  
            teacher_id, class_room_location_id, period_number from timetable_template where is_deleted = $isDeleted 
            and school_id = $schoolId and school_div_id = $schoolDivId and day_number = $dayNumber 
            order by period_number asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $isBreak = $row['is_break'];
                $lectureState = 2;

                $startTime = $row['start_time'];
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $row['end_time'];
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $sessionId = 0;
                $sessionCreated = 0;
                $sessionTitle = "";
                $chapterSelected = 0;
                $chapterTitle = "";
                $chapterPosition = 0;

                if ($isBreak > 0) {
                    $subjectId = 0;
                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";
                } else {
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                }

                $classRoomLocationId = $row['class_room_location_id'];
                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                } else {
                    $classRoomSelected = 0;
                    $classRoomHasImage = 0;
                    $classRoomImageLink = "";
                    $classRoomAbb = "";
                    $classRoomTitle = "";
                }

                if ($isBreak > 0) {
                    array_push($responseListOfDayNumber4Lectures, array(
                        '1' => $timetableTemplateId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                } else if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                    array_push($responseListOfDayNumber4Lectures, array(
                        '1' => $timetableTemplateId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                }
            }

            $isHoliday = 0;
            $holidayId = 0;
            $holidayTitle = "";
            $holidayDescription = "";
            $holidayHasImage = 0;
            $holidayImageLink = "";
            $holidayFrom = "";
            $holidayTo = "";

            array_push($response, array('lectures' => $responseListOfDayNumber4Lectures,
                'header_name' => "Friday",
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayNumber5*/
            $dayNumber = 5;
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time, subject_id,  
            teacher_id, class_room_location_id, period_number from timetable_template where is_deleted = $isDeleted 
            and school_id = $schoolId and school_div_id = $schoolDivId and day_number = $dayNumber 
            order by period_number asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $isBreak = $row['is_break'];
                $lectureState = 2;

                $startTime = $row['start_time'];
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $row['end_time'];
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $sessionId = 0;
                $sessionCreated = 0;
                $sessionTitle = "";
                $chapterSelected = 0;
                $chapterTitle = "";
                $chapterPosition = 0;

                if ($isBreak > 0) {
                    $subjectId = 0;
                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";
                } else {
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                }

                $classRoomLocationId = $row['class_room_location_id'];
                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                } else {
                    $classRoomSelected = 0;
                    $classRoomHasImage = 0;
                    $classRoomImageLink = "";
                    $classRoomAbb = "";
                    $classRoomTitle = "";
                }

                if ($isBreak > 0) {
                    array_push($responseListOfDayNumber5Lectures, array(
                        '1' => $timetableTemplateId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                } else if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                    array_push($responseListOfDayNumber5Lectures, array(
                        '1' => $timetableTemplateId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                }
            }

            $isHoliday = 0;
            $holidayId = 0;
            $holidayTitle = "";
            $holidayDescription = "";
            $holidayHasImage = 0;
            $holidayImageLink = "";
            $holidayFrom = "";
            $holidayTo = "";

            array_push($response, array('lectures' => $responseListOfDayNumber5Lectures,
                'header_name' => "Saturday",
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayNumber6*/
            $dayNumber = 6;
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time, subject_id,  
            teacher_id, class_room_location_id, period_number from timetable_template where is_deleted = $isDeleted 
            and school_id = $schoolId and school_div_id = $schoolDivId and day_number = $dayNumber 
            order by period_number asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $isBreak = $row['is_break'];
                $lectureState = 2;

                $startTime = $row['start_time'];
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $row['end_time'];
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $sessionId = 0;
                $sessionCreated = 0;
                $sessionTitle = "";
                $chapterSelected = 0;
                $chapterTitle = "";
                $chapterPosition = 0;

                if ($isBreak > 0) {
                    $subjectId = 0;
                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";
                } else {
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                }

                $classRoomLocationId = $row['class_room_location_id'];
                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                } else {
                    $classRoomSelected = 0;
                    $classRoomHasImage = 0;
                    $classRoomImageLink = "";
                    $classRoomAbb = "";
                    $classRoomTitle = "";
                }

                if ($isBreak > 0) {
                    array_push($responseListOfDayNumber6Lectures, array(
                        '1' => $timetableTemplateId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                } else if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                    array_push($responseListOfDayNumber6Lectures, array(
                        '1' => $timetableTemplateId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $isBreak,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $row['period_number'],
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => 0, // is_today

                        'j' => $sessionCreated,
                        'k' => $sessionId,
                        'l' => $sessionTitle,

                        'm' => $classRoomSelected,
                        'n' => $classRoomTitle,
                        'o' => $classRoomHasImage,
                        'p' => $classRoomImageLink,
                        'q' => $classRoomAbb
                    ));
                }
            }

            $isHoliday = 0;
            $holidayId = 0;
            $holidayTitle = "";
            $holidayDescription = "";
            $holidayHasImage = 0;
            $holidayImageLink = "";
            $holidayFrom = "";
            $holidayTo = "";

            array_push($response, array('lectures' => $responseListOfDayNumber6Lectures,
                'header_name' => "Sunday",
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            if (isset($response)
            ) {
                return $response;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function dayDivisionTimetable($dayNumber, $schoolDivId, $schoolId)
    {
        try {
            $isDeleted = 0;
            $user = new user();
            $subject = new subject();
            $division = new division();
            $teacher = new teacher();
            $classroom = new classroom();
            $queryListOfTemplateLectures = "select * from timetable_template where is_deleted = $isDeleted and school_id = $schoolId 
            and school_div_id = $schoolDivId and day_number = $dayNumber order by period_number asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);
            $responseListOfTemplateLectures = array();

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $classRoomLocationId = $row['class_room_location_id'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);

                array_push($responseListOfTemplateLectures, array(
                    'timetable_template_id' => $row['timetable_template_id'],
                    'lecture_start_time' => $row['start_time'],
                    'lecture_end_time' => $row['end_time'],
                    'is_break' => $row['is_break'],
                    'period_number' => $row['period_number'],
                    'day_number' => $row['day_number'],

                    'subject_id' => $subjectId,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,
                    'subject_abb' => $subjectAbb,
                    'subject_title' => $subjectTitle,

                    'teacher_id' => $teacherId,
                    'teacher_has_image' => $teacherHasImage,
                    'teacher_image_link' => $teacherImageLink,
                    'teacher_abb' => $teacherAbb,
                    'teacher_name' => $teacherName,

                    'school_div_id' => $schoolDivId,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_name' => $schoolDivName,

                    'class_room_location_id' => $classRoomLocationId,
                    'classroom_has_image' => $classRoomHasImage,
                    'classroom_image_link' => $classRoomImageLink,
                    'classroom_title' => $classRoomTitle,
                    'classroom_abb' => $classRoomAbb,

                    'created_by_user_prime_id' => $createdByUserPrimeId,
                    'created_by_user_account_id' => $createdByUserAccountId,
                    'created_by_user_sub_account_type' => $createdByUserSubAccountType,
                    'created_by_user_name' => $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType),
                    'created_by_user_has_image' => $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType),
                    'created_by_user_image_link' => $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType),
                    'created_by_user_abb' => $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType)
                ));
            }

            if (isset($responseListOfTemplateLectures)) {
                header('Content-Type: application/json');
                $json = array('list_of_division_day_timetable' => $responseListOfTemplateLectures);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function dayTeacherTimetable($dayNumber, $userAccountId, $schoolId)
    {
        try {
            $isDeleted = 0;
            $user = new user();
            $subject = new subject();
            $division = new division();
            $teacher = new teacher();
            $classroom = new classroom();
            $queryListOfTemplateLectures = "select * from timetable_template where is_deleted = $isDeleted and school_id = $schoolId 
            and teacher_id = $userAccountId and day_number = $dayNumber order by period_number desc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);
            $responseListOfTemplateLectures = array();

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $classRoomLocationId = $row['class_room_location_id'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);

                array_push($responseListOfTemplateLectures, array(
                    'timetable_template_id' => $row['timetable_template_id'],
                    'lecture_start_time' => $row['start_time'],
                    'lecture_end_time' => $row['end_time'],
                    'is_break' => $row['is_break'],
                    'period_number' => $row['period_number'],
                    'day_number' => $row['day_number'],

                    'subject_id' => $subjectId,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,
                    'subject_abb' => $subjectAbb,
                    'subject_title' => $subjectTitle,

                    'teacher_id' => $teacherId,
                    'teacher_has_image' => $teacherHasImage,
                    'teacher_image_link' => $teacherImageLink,
                    'teacher_abb' => $teacherAbb,
                    'teacher_name' => $teacherName,

                    'school_div_id' => $schoolDivId,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_name' => $schoolDivName,

                    'class_room_location_id' => $classRoomLocationId,
                    'classroom_has_image' => $classRoomHasImage,
                    'classroom_image_link' => $classRoomImageLink,
                    'classroom_title' => $classRoomTitle,
                    'classroom_abb' => $classRoomAbb,

                    'created_by_user_prime_id' => $createdByUserPrimeId,
                    'created_by_user_account_id' => $createdByUserAccountId,
                    'created_by_user_sub_account_type' => $createdByUserSubAccountType,
                    'created_by_user_name' => $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType),
                    'created_by_user_has_image' => $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType),
                    'created_by_user_image_link' => $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType),
                    'created_by_user_abb' => $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType)
                ));
            }

            if (isset($responseListOfTemplateLectures)) {
                header('Content-Type: application/json');
                $json = array('list_of_teacher_day_timetable' => $responseListOfTemplateLectures);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsHolidayFromTimetableId($timetableId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_holiday FROM timetable WHERE timetable_id = ?;");
            $stmt->bind_param("i", $timetableId);
            if ($stmt->execute()) {
                $stmt->bind_result($isHoliday);
                $stmt->fetch();
                $stmt->close();
                return $isHoliday;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function todayTimetable($userPrimeId, $userAccountId, $userSubAccountType)
    {
        /*
         * Classroom
         * Subject
         * Teacher
         * Class
         * */

        /*Check if today is a holiday*/

        $user = new user();
        $guardian = new guardian();
        $teacher = new teacher();
        $student = new student();
        $todayDate = getTodayDate();
        $tomorrowDate = new DateTime($todayDate);
        $tomorrowDate->modify('+1 day');

        $userAccountTyp = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

        switch ($userAccountTyp) {

            case "student": {
                $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
                $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);
                try {
                    $isDeleted = 0;
                    $subject = new subject();
                    $session = new session();
                    $feedback = new feedback();
                    $classroom = new classroom();
                    $holiday = new holiday();

                    $queryListOfTodaysLectures = "select * from timetable_daily where is_deleted = $isDeleted 
                    and timetable_id = $timetableId order by period_number desc;";
                    $resultListOfTodaysLectures = mysqli_query($this->con, $queryListOfTodaysLectures);
                    $responseListOfTodaysLectures = array();

                    $periodNumber = 1;
                    while ($row = mysqli_fetch_array($resultListOfTodaysLectures)) {
                        $timetableDailyId = $row['timetable_daily_id'];
                        $subjectId = $row['subject_id'];
                        $teacherId = $row['teacher_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $feedbackId = $feedback->getFeedbackIdFromSessionId($sessionId);

                        $classRoomLocationId = $row['class_room_location_id'];
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);

                        array_push($responseListOfTodaysLectures, array(
                            'timetable_daily_id' => $timetableDailyId,
                            'lecture_number' => $periodNumber,
                            'lecture_is_over' => $row['is_over'],
                            'lecture_is_in_process' => $row['is_in_process'],
                            'is_break' => $row['is_break'],

                            'subject_id' => $subjectId,
                            'subject_has_image' => $subjectHasImage,
                            'subject_image_link' => $subjectImageLink,
                            'subject_abb' => $subjectAbb,

                            'teacher_id' => $teacherId,
                            'teacher_has_image' => $teacherHasImage,
                            'teacher_image_link' => $teacherImageLink,
                            'teacher_abb' => $teacherAbb,

                            'session_id' => $sessionId,
                            'feedback_id' => $feedbackId,

                            'class_room_location_id' => $classRoomLocationId,
                            'classroom_has_image' => $classRoomHasImage,
                            'classroom_image_link' => $classRoomImageLink,
                            'classroom_abb' => $classRoomAbb
                        ));
                        $periodNumber++;
                    }

                    $totalNumberOfLectures = $periodNumber - 1;
                    $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType);

                    $holidayIconHasImage = 0;
                    $holidayIconImageLink = "";
                    $holidayIconAbb = "HOL";

                    if ($isHoliday) {
                        $isHoliday = 1;
                        $holidayId = $holiday->getHolidayIdFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType);
                        $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                        $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                        $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                        $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                    } else {
                        $isHoliday = 0;
                        $holidayId = 0;
                        $holidayTitle = "";
                        $holidayDescription = "";
                        $holidayHasImage = 0;
                        $holidayImageLink = "";
                    }


                    if (isset($responseListOfTodaysLectures)) {
                        header('Content-Type: application/json');
                        $json = array('list_of_lectures' => $responseListOfTodaysLectures,
                            'number_of_lectures' => $totalNumberOfLectures,
                            'is_holiday' => $isHoliday,
                            'holiday_id' => $holidayId,
                            'holiday_title' => $holidayTitle,
                            'holiday_description' => $holidayDescription,
                            'holiday_has_image' => $holidayHasImage,
                            'holiday_image_link' => $holidayImageLink,
                            'holiday_icon_has_image' => $holidayIconHasImage,
                            'holiday_icon_image_link' => $holidayIconImageLink,
                            'holiday_icon_abb' => $holidayIconAbb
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
                break;

            case "teacher": {

                try {
                    $isDeleted = 0;
                    $subject = new subject();
                    $division = new division();
                    $session = new session();
                    $feedback = new feedback();
                    $attendance = new attendance();
                    $classroom = new classroom();
                    $holiday = new holiday();

                    $queryListOfTodaysLectures = "select * from timetable_daily where is_deleted = $isDeleted 
                    and teacher_id = $userAccountId and start_time >= $todayDate and end_time < $tomorrowDate order by start_time desc;";
                    $resultListOfTodaysLectures = mysqli_query($this->con, $queryListOfTodaysLectures);
                    $responseListOfTodaysLectures = array();

                    $periodNumber = 1;
                    while ($row = mysqli_fetch_array($resultListOfTodaysLectures)) {
                        $timetableDailyId = $row['timetable_daily_id'];
                        $subjectId = $row['subject_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $timetableId = $row['timetable_id'];
                        $schoolDivId = $this->getSchoolDivIdFromTimetableId($timetableId);
                        $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                        $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                        $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                        $hasLectureAttendance = $division->getHasLectureAttendanceFromSchoolDivisionId($schoolDivId);
                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $attendancePeriodId = $attendance->getAttendancePeriodIdFromTimetableDailyId($timetableDailyId);
                        $feedbackId = $feedback->getFeedbackIdFromSessionId($sessionId);

                        $classRoomLocationId = $row['class_room_location_id'];
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);

                        array_push($responseListOfTodaysLectures, array(
                            'timetable_daily_id' => $timetableDailyId,
                            'lecture_number' => $periodNumber,
                            'lecture_is_over' => $row['is_over'],
                            'lecture_is_in_process' => $row['is_in_process'],
                            'is_break' => $row['is_break'],

                            'subject_id' => $subjectId,
                            'subject_has_image' => $subjectHasImage,
                            'subject_image_link' => $subjectImageLink,
                            'subject_abb' => $subjectAbb,

                            'school_div_id' => $schoolDivId,
                            'school_div_has_image' => $schoolDivHasImage,
                            'school_div_image_link' => $schoolDivImageLink,
                            'school_div_abb' => $schoolDivAbb,

                            'session_id' => $sessionId,
                            'feedback_id' => $feedbackId,
                            'has_lecture_attendance' => $hasLectureAttendance,
                            'attendance_period_id' => $attendancePeriodId,

                            'class_room_location_id' => $classRoomLocationId,
                            'classroom_has_image' => $classRoomHasImage,
                            'classroom_image_link' => $classRoomImageLink,
                            'classroom_abb' => $classRoomAbb
                        ));
                        $periodNumber++;
                    }

                    $totalNumberOfLectures = $periodNumber - 1;
                    $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType);

                    $holidayIconHasImage = 0;
                    $holidayIconImageLink = "";
                    $holidayIconAbb = "HOL";

                    if ($isHoliday) {
                        $isHoliday = 1;
                        $holidayId = $holiday->getHolidayIdFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType);
                        $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                        $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                        $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                        $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                    } else {
                        $isHoliday = 0;
                        $holidayId = 0;
                        $holidayTitle = "";
                        $holidayDescription = "";
                        $holidayHasImage = 0;
                        $holidayImageLink = "";
                    }


                    if (isset($responseListOfTodaysLectures)) {
                        header('Content-Type: application/json');
                        $json = array('list_of_lectures' => $responseListOfTodaysLectures,
                            'number_of_lectures' => $totalNumberOfLectures,
                            'is_holiday' => $isHoliday,
                            'holiday_id' => $holidayId,
                            'holiday_title' => $holidayTitle,
                            'holiday_description' => $holidayDescription,
                            'holiday_has_image' => $holidayHasImage,
                            'holiday_image_link' => $holidayImageLink,
                            'holiday_icon_has_image' => $holidayIconHasImage,
                            'holiday_icon_image_link' => $holidayIconImageLink,
                            'holiday_icon_abb' => $holidayIconAbb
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
                break;

            case "guardian": {
                $studentId = $guardian->getStudentIdFromGuardianId($guardian);
                $schoolDivId = $student->getDivIdFromStudentId($studentId);
                $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);
                try {
                    $isDeleted = 0;
                    $subject = new subject();
                    $session = new session();
                    $feedback = new feedback();
                    $classroom = new classroom();
                    $holiday = new holiday();

                    $queryListOfTodaysLectures = "select * from timetable_daily where is_deleted = $isDeleted 
                    and timetable_id = $timetableId order by period_number desc;";
                    $resultListOfTodaysLectures = mysqli_query($this->con, $queryListOfTodaysLectures);
                    $responseListOfTodaysLectures = array();

                    $periodNumber = 1;
                    while ($row = mysqli_fetch_array($resultListOfTodaysLectures)) {
                        $timetableDailyId = $row['timetable_daily_id'];
                        $subjectId = $row['subject_id'];
                        $teacherId = $row['teacher_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $feedbackId = $feedback->getFeedbackIdFromSessionId($sessionId);

                        $classRoomLocationId = $row['class_room_location_id'];
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);

                        array_push($responseListOfTodaysLectures, array(
                            'timetable_daily_id' => $timetableDailyId,
                            'lecture_number' => $periodNumber,
                            'lecture_is_over' => $row['is_over'],
                            'lecture_is_in_process' => $row['is_in_process'],
                            'is_break' => $row['is_break'],

                            'subject_id' => $subjectId,
                            'subject_has_image' => $subjectHasImage,
                            'subject_image_link' => $subjectImageLink,
                            'subject_abb' => $subjectAbb,

                            'teacher_id' => $teacherId,
                            'teacher_has_image' => $teacherHasImage,
                            'teacher_image_link' => $teacherImageLink,
                            'teacher_abb' => $teacherAbb,

                            'session_id' => $sessionId,
                            'feedback_id' => $feedbackId,

                            'class_room_location_id' => $classRoomLocationId,
                            'classroom_has_image' => $classRoomHasImage,
                            'classroom_image_link' => $classRoomImageLink,
                            'classroom_abb' => $classRoomAbb
                        ));
                        $periodNumber++;
                    }

                    $totalNumberOfLectures = $periodNumber - 1;
                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                    $studentUserSubAccountType = $student->getStudentUserSubAccountTypeFromStudentId($studentId);
                    $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType);

                    $holidayIconHasImage = 0;
                    $holidayIconImageLink = "";
                    $holidayIconAbb = "HOL";

                    if ($isHoliday) {
                        $isHoliday = 1;
                        $holidayId = $holiday->getHolidayIdFromDate($todayDate, $studentUserPrimeId, $studentId, $studentUserSubAccountType);
                        $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                        $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                        $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                        $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                    } else {
                        $isHoliday = 0;
                        $holidayId = 0;
                        $holidayTitle = "";
                        $holidayDescription = "";
                        $holidayHasImage = 0;
                        $holidayImageLink = "";
                    }


                    if (isset($responseListOfTodaysLectures)) {
                        header('Content-Type: application/json');
                        $json = array('list_of_lectures' => $responseListOfTodaysLectures,
                            'number_of_lectures' => $totalNumberOfLectures,
                            'is_holiday' => $isHoliday,
                            'holiday_id' => $holidayId,
                            'holiday_title' => $holidayTitle,
                            'holiday_description' => $holidayDescription,
                            'holiday_has_image' => $holidayHasImage,
                            'holiday_image_link' => $holidayImageLink,
                            'holiday_icon_has_image' => $holidayIconHasImage,
                            'holiday_icon_image_link' => $holidayIconImageLink,
                            'holiday_icon_abb' => $holidayIconAbb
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
                break;

            default: {
                $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
                $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);
                try {
                    $isDeleted = 0;
                    $subject = new subject();
                    $session = new session();
                    $feedback = new feedback();
                    $classroom = new classroom();
                    $holiday = new holiday();

                    $queryListOfTodaysLectures = "select * from timetable_daily where is_deleted = $isDeleted 
                    and timetable_id = $timetableId order by period_number desc;";
                    $resultListOfTodaysLectures = mysqli_query($this->con, $queryListOfTodaysLectures);
                    $responseListOfTodaysLectures = array();

                    $periodNumber = 1;
                    while ($row = mysqli_fetch_array($resultListOfTodaysLectures)) {
                        $timetableDailyId = $row['timetable_daily_id'];
                        $subjectId = $row['subject_id'];
                        $teacherId = $row['teacher_id'];
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                        $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                        $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                        $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $feedbackId = $feedback->getFeedbackIdFromSessionId($sessionId);

                        $classRoomLocationId = $row['class_room_location_id'];
                        $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                        $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);

                        array_push($responseListOfTodaysLectures, array(
                            'timetable_daily_id' => $timetableDailyId,
                            'lecture_number' => $periodNumber,
                            'lecture_is_over' => $row['is_over'],
                            'lecture_is_in_process' => $row['is_in_process'],
                            'is_break' => $row['is_break'],

                            'subject_id' => $subjectId,
                            'subject_has_image' => $subjectHasImage,
                            'subject_image_link' => $subjectImageLink,
                            'subject_abb' => $subjectAbb,

                            'teacher_id' => $teacherId,
                            'teacher_has_image' => $teacherHasImage,
                            'teacher_image_link' => $teacherImageLink,
                            'teacher_abb' => $teacherAbb,

                            'session_id' => $sessionId,
                            'feedback_id' => $feedbackId,

                            'class_room_location_id' => $classRoomLocationId,
                            'classroom_has_image' => $classRoomHasImage,
                            'classroom_image_link' => $classRoomImageLink,
                            'classroom_abb' => $classRoomAbb
                        ));
                        $periodNumber++;
                    }

                    $totalNumberOfLectures = $periodNumber - 1;
                    $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType);

                    $holidayIconHasImage = 0;
                    $holidayIconImageLink = "";
                    $holidayIconAbb = "HOL";

                    if ($isHoliday) {
                        $isHoliday = 1;
                        $holidayId = $holiday->getHolidayIdFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType);
                        $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                        $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                        $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                        $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                    } else {
                        $isHoliday = 0;
                        $holidayId = 0;
                        $holidayTitle = "";
                        $holidayDescription = "";
                        $holidayHasImage = 0;
                        $holidayImageLink = "";
                    }


                    if (isset($responseListOfTodaysLectures)) {
                        header('Content-Type: application/json');
                        $json = array('list_of_lectures' => $responseListOfTodaysLectures,
                            'number_of_lectures' => $totalNumberOfLectures,
                            'is_holiday' => $isHoliday,
                            'holiday_id' => $holidayId,
                            'holiday_title' => $holidayTitle,
                            'holiday_description' => $holidayDescription,
                            'holiday_has_image' => $holidayHasImage,
                            'holiday_image_link' => $holidayImageLink,
                            'holiday_icon_has_image' => $holidayIconHasImage,
                            'holiday_icon_image_link' => $holidayIconImageLink,
                            'holiday_icon_abb' => $holidayIconAbb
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
                break;
        }
    }

    public function upcomingClassTimetable($schoolClassId, $schoolId)
    {
        $todayDate = getTodayDate();

        $tomorrowDate = new DateTime($todayDate);
        $tomorrowDate->modify('+1 day');
        $tomorrowDate = $tomorrowDate->format('Y-m-d');

        $dayAfterTomorrowDate = new DateTime($todayDate);
        $dayAfterTomorrowDate->modify('+2 day');
        $dayAfterTomorrowDate = $dayAfterTomorrowDate->format('Y-m-d');

        $dayDayAfterTomorrowDate = new DateTime($todayDate);
        $dayDayAfterTomorrowDate->modify('+3 day');
        $dayDayAfterTomorrowDate = $dayDayAfterTomorrowDate->format('Y-m-d');

        try {
            $isDeleted = 0;

            $queryListOfSchoolDivisions = "select school_div_id from school_div where is_deleted = $isDeleted and school_class_id = $schoolClassId order by date_created desc;";
            $resultListOfSchoolDivisions = mysqli_query($this->con, $queryListOfSchoolDivisions);
            $completeResponseListOfInProcessTodaysLectures = array();
            $completeResponseListOfComingUpTodaysLectures = array();
            $completeResponseListOfOverTodaysLectures = array();
            $completeResponseListOfTomorrowLectures = array();
            $completeResponseListOfDayAfterTomorrowLectures = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolDivisions)) {
                $schoolDivId = $row['school_div_id'];
                /*today's lectures in process*/
                array_push($completeResponseListOfInProcessTodaysLectures, $this->inProcessTodayLecturesSchoolDivision($schoolDivId, $schoolId));
                /*today's lectures coming up*/
                array_push($completeResponseListOfComingUpTodaysLectures, $this->comingUpTodayLecturesSchoolDivision($schoolDivId, $schoolId));
                /*today's lectures over*/
                array_push($completeResponseListOfOverTodaysLectures, $this->overTodayLecturesSchoolDivision($schoolDivId, $schoolId));
                /*tomorrow lectures*/
                array_push($completeResponseListOfTomorrowLectures, $this->tomorrowLecturesSchoolDivision($schoolDivId, $schoolId));
                /*day after tomorrow lectures*/
                array_push($completeResponseListOfDayAfterTomorrowLectures, $this->dayAfterTomorrowLecturesSchoolDivision($schoolDivId, $schoolId));
            }

            if (isset($completeResponseListOfInProcessTodaysLectures) && isset($completeResponseListOfComingUpTodaysLectures) && isset($completeResponseListOfOverTodaysLectures) && isset($completeResponseListOfTomorrowLectures) && isset($completeResponseListOfDayAfterTomorrowLectures)) {
                header('Content-Type: application/json');
                $json = array('list_of_in_process_today_lectures' => $completeResponseListOfInProcessTodaysLectures,
                    'list_of_coming_up_today_lectures' => $completeResponseListOfComingUpTodaysLectures,
                    'list_of_over_today_lectures' => $completeResponseListOfOverTodaysLectures,
                    'list_of_tomorrow_lectures' => $completeResponseListOfTomorrowLectures,
                    'list_of_day_after_tomorrow_lectures' => $completeResponseListOfDayAfterTomorrowLectures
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

    public function inProcessTodayLecturesSchoolDivision($schoolDivId, $schoolId)
    {
        $user = new user();
        $teacher = new teacher();
        $todayDate = getTodayDate();
        $tomorrowDate = new DateTime($todayDate);
        $tomorrowDate->modify('+1 day');
        $dayAfterTomorrowDate = new DateTime($todayDate);
        $dayAfterTomorrowDate->modify('+2 day');
        $dayDayAfterTomorrowDate = new DateTime($todayDate);
        $dayDayAfterTomorrowDate->modify('+3 day');

        try {
            $isDeleted = 0;
            $subject = new subject();
            $session = new session();
            $feedback = new feedback();
            $classroom = new classroom();
            $holiday = new holiday();
            $chapter = new chapter();
            $division = new division();

            $isOver = 0;
            $isInProcess = 1;

            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);

            $queryListOfInProcessTodaysLectures = "select * from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id=$timetableId and is_in_process =$isInProcess and is_over =$isOver order by start_time desc;";
            $resultListOfInProcessTodaysLectures = mysqli_query($this->con, $queryListOfInProcessTodaysLectures);
            $responseListOfInProcessTodaysLectures = array();

            while ($row = mysqli_fetch_array($resultListOfInProcessTodaysLectures)) {
                $isHoliday = $this->getIsHolidayFromTimetableId($timetableId);
                if ($isHoliday > 0) {

                } else {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $numberOfLectures = $this->getNumberOfLecturesFromTimetableId($timetableId);
                    $schoolDivId = $this->getSchoolDivIdFromTimetableId($timetableId);
                    $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                    $isBreak = $row['is_break'];
                    if ($isBreak > 0) {
                        $feedbackId = 0;
                        $sessionId = 0;
                        $sessionTitle = "";
                        $sessionDescription = "";
                        $chapterId = 0;
                        $chapterTitle = "";
                        $chapterDescription = "";
                        $chapterPosition = 0;
                        $sessionCreated = 0;
                    } else {
                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $feedbackId = $feedback->getFeedbackIdFromSessionId($sessionId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                            $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                            $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                        } else {
                            $sessionTitle = "";
                            $sessionDescription = "";
                            $chapterId = 0;
                            $chapterTitle = "";
                            $chapterDescription = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);

                    array_push($responseListOfInProcessTodaysLectures, array(
                        'timetable_daily_id' => $timetableDailyId,
                        'number_of_lectures' => $numberOfLectures,
                        'lecture_number' => $row['period_number'],
                        'lecture_start_time' => $row['start_time'],
                        'lecture_end_time' => $row['end_time'],
                        'lecture_is_over' => $row['is_over'],
                        'lecture_is_in_process' => $row['is_in_process'],
                        'is_break' => $row['is_break'],

                        'subject_id' => $subjectId,
                        'subject_has_image' => $subjectHasImage,
                        'subject_image_link' => $subjectImageLink,
                        'subject_abb' => $subjectAbb,
                        'subject_title' => $subjectTitle,

                        'teacher_id' => $teacherId,
                        'teacher_has_image' => $teacherHasImage,
                        'teacher_image_link' => $teacherImageLink,
                        'teacher_abb' => $teacherAbb,
                        'teacher_name' => $teacherName,

                        'session_id' => $sessionId,
                        'session_created' => $sessionCreated,
                        'session_title' => $sessionTitle,
                        'session_description' => $sessionDescription,
                        'chapter_id' => $chapterId,
                        'chapter_title' => $chapterTitle,
                        'chapter_description' => $chapterDescription,
                        'chapter_position' => $chapterPosition,

                        'feedback_id' => $feedbackId,

                        'school_div_id' => $schoolDivId,
                        'school_div_has_image' => $schoolDivHasImage,
                        'school_div_image_link' => $schoolDivImageLink,
                        'school_div_abb' => $schoolDivAbb,
                        'school_div_name' => $schoolDivName,

                        'class_room_location_id' => $classRoomLocationId,
                        'classroom_has_image' => $classRoomHasImage,
                        'classroom_image_link' => $classRoomImageLink,
                        'classroom_title' => $classRoomTitle,
                        'classroom_abb' => $classRoomAbb
                    ));
                }
            }

            $isHoliday = $holiday->getSchoolDivHasHolidayFromDate($todayDate, $schoolDivId, $schoolId);

            $holidayIconHasImage = 0;
            $holidayIconImageLink = "";
            $holidayIconAbb = "HOL";

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolDivHolidayIdFromDate($todayDate, $schoolDivId, $schoolId);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
            }

            $completeResponseListOfInProcessTodaysLectures = array('list_of_lectures' => $responseListOfInProcessTodaysLectures,
                'is_holiday' => $isHoliday,
                'holiday_id' => $holidayId,
                'holiday_title' => $holidayTitle,
                'holiday_description' => $holidayDescription,
                'holiday_has_image' => $holidayHasImage,
                'holiday_image_link' => $holidayImageLink,
                'holiday_icon_has_image' => $holidayIconHasImage,
                'holiday_icon_image_link' => $holidayIconImageLink,
                'holiday_icon_abb' => $holidayIconAbb
            );
            return $completeResponseListOfInProcessTodaysLectures;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function comingUpTodayLecturesSchoolDivision($schoolDivId, $schoolId)
    {
        $user = new user();
        $teacher = new teacher();
        $todayDate = getTodayDate();
        $tomorrowDate = new DateTime($todayDate);
        $tomorrowDate->modify('+1 day');
        $dayAfterTomorrowDate = new DateTime($todayDate);
        $dayAfterTomorrowDate->modify('+2 day');
        $dayDayAfterTomorrowDate = new DateTime($todayDate);
        $dayDayAfterTomorrowDate->modify('+3 day');

        try {
            $isDeleted = 0;
            $subject = new subject();
            $session = new session();
            $feedback = new feedback();
            $classroom = new classroom();
            $holiday = new holiday();
            $chapter = new chapter();
            $division = new division();

            $isOver = 0;
            $isInProcess = 0;

            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);

            $queryListOfComingUpTodaysLectures = "select * from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id=$timetableId and is_in_process =$isInProcess and is_over =$isOver order by start_time desc;";
            $resultListOfComingUpTodaysLectures = mysqli_query($this->con, $queryListOfComingUpTodaysLectures);
            $responseListOfComingUpTodaysLectures = array();

            while ($row = mysqli_fetch_array($resultListOfComingUpTodaysLectures)) {
                $isHoliday = $this->getIsHolidayFromTimetableId($timetableId);
                if ($isHoliday > 0) {

                } else {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $numberOfLectures = $this->getNumberOfLecturesFromTimetableId($timetableId);
                    $schoolDivId = $this->getSchoolDivIdFromTimetableId($timetableId);
                    $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                    $isBreak = $row['is_break'];
                    if ($isBreak > 0) {
                        $feedbackId = 0;
                        $sessionId = 0;
                        $sessionTitle = "";
                        $sessionDescription = "";
                        $chapterId = 0;
                        $chapterTitle = "";
                        $chapterDescription = "";
                        $chapterPosition = 0;
                        $sessionCreated = 0;
                    } else {
                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $feedbackId = $feedback->getFeedbackIdFromSessionId($sessionId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                            $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                            $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                        } else {
                            $sessionTitle = "";
                            $sessionDescription = "";
                            $chapterId = 0;
                            $chapterTitle = "";
                            $chapterDescription = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);

                    array_push($responseListOfComingUpTodaysLectures, array(
                        'timetable_daily_id' => $timetableDailyId,
                        'number_of_lectures' => $numberOfLectures,
                        'lecture_number' => $row['period_number'],
                        'lecture_start_time' => $row['start_time'],
                        'lecture_end_time' => $row['end_time'],
                        'lecture_is_over' => $row['is_over'],
                        'lecture_is_in_process' => $row['is_in_process'],
                        'is_break' => $row['is_break'],

                        'subject_id' => $subjectId,
                        'subject_has_image' => $subjectHasImage,
                        'subject_image_link' => $subjectImageLink,
                        'subject_abb' => $subjectAbb,
                        'subject_title' => $subjectTitle,

                        'teacher_id' => $teacherId,
                        'teacher_has_image' => $teacherHasImage,
                        'teacher_image_link' => $teacherImageLink,
                        'teacher_abb' => $teacherAbb,
                        'teacher_name' => $teacherName,

                        'session_id' => $sessionId,
                        'session_created' => $sessionCreated,
                        'session_title' => $sessionTitle,
                        'session_description' => $sessionDescription,
                        'chapter_id' => $chapterId,
                        'chapter_title' => $chapterTitle,
                        'chapter_description' => $chapterDescription,
                        'chapter_position' => $chapterPosition,

                        'feedback_id' => $feedbackId,

                        'school_div_id' => $schoolDivId,
                        'school_div_has_image' => $schoolDivHasImage,
                        'school_div_image_link' => $schoolDivImageLink,
                        'school_div_abb' => $schoolDivAbb,
                        'school_div_name' => $schoolDivName,

                        'class_room_location_id' => $classRoomLocationId,
                        'classroom_has_image' => $classRoomHasImage,
                        'classroom_image_link' => $classRoomImageLink,
                        'classroom_title' => $classRoomTitle,
                        'classroom_abb' => $classRoomAbb
                    ));
                }
            }

            $isHoliday = $holiday->getSchoolDivHasHolidayFromDate($todayDate, $schoolDivId, $schoolId);

            $holidayIconHasImage = 0;
            $holidayIconImageLink = "";
            $holidayIconAbb = "HOL";

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolDivHolidayIdFromDate($todayDate, $schoolDivId, $schoolId);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
            }

            $completeResponseListOfComingUpTodaysLectures = array('list_of_lectures' => $responseListOfComingUpTodaysLectures,
                'is_holiday' => $isHoliday,
                'holiday_id' => $holidayId,
                'holiday_title' => $holidayTitle,
                'holiday_description' => $holidayDescription,
                'holiday_has_image' => $holidayHasImage,
                'holiday_image_link' => $holidayImageLink,
                'holiday_icon_has_image' => $holidayIconHasImage,
                'holiday_icon_image_link' => $holidayIconImageLink,
                'holiday_icon_abb' => $holidayIconAbb
            );
            return $completeResponseListOfComingUpTodaysLectures;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function overTodayLecturesSchoolDivision($schoolDivId, $schoolId)
    {
        $user = new user();
        $teacher = new teacher();
        $todayDate = getTodayDate();
        $tomorrowDate = new DateTime($todayDate);
        $tomorrowDate->modify('+1 day');
        $dayAfterTomorrowDate = new DateTime($todayDate);
        $dayAfterTomorrowDate->modify('+2 day');
        $dayDayAfterTomorrowDate = new DateTime($todayDate);
        $dayDayAfterTomorrowDate->modify('+3 day');

        try {
            $isDeleted = 0;
            $subject = new subject();
            $session = new session();
            $feedback = new feedback();
            $classroom = new classroom();
            $holiday = new holiday();
            $chapter = new chapter();
            $division = new division();

            $isOver = 1;
            $isInProcess = 0;

            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);

            $queryListOfOverTodaysLectures = "select * from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id=$timetableId and is_in_process =$isInProcess and is_over =$isOver order by start_time desc;";
            $resultListOfOverTodaysLectures = mysqli_query($this->con, $queryListOfOverTodaysLectures);
            $responseListOfOverTodaysLectures = array();

            while ($row = mysqli_fetch_array($resultListOfOverTodaysLectures)) {
                $isHoliday = $this->getIsHolidayFromTimetableId($timetableId);
                if ($isHoliday > 0) {

                } else {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $numberOfLectures = $this->getNumberOfLecturesFromTimetableId($timetableId);
                    $schoolDivId = $this->getSchoolDivIdFromTimetableId($timetableId);
                    $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                    $isBreak = $row['is_break'];
                    if ($isBreak > 0) {
                        $feedbackId = 0;
                        $sessionId = 0;
                        $sessionTitle = "";
                        $sessionDescription = "";
                        $chapterId = 0;
                        $chapterTitle = "";
                        $chapterDescription = "";
                        $chapterPosition = 0;
                        $sessionCreated = 0;
                    } else {
                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $feedbackId = $feedback->getFeedbackIdFromSessionId($sessionId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                            $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                            $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                        } else {
                            $sessionTitle = "";
                            $sessionDescription = "";
                            $chapterId = 0;
                            $chapterTitle = "";
                            $chapterDescription = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);

                    array_push($responseListOfOverTodaysLectures, array(
                        'timetable_daily_id' => $timetableDailyId,
                        'number_of_lectures' => $numberOfLectures,
                        'lecture_number' => $row['period_number'],
                        'lecture_start_time' => $row['start_time'],
                        'lecture_end_time' => $row['end_time'],
                        'lecture_is_over' => $row['is_over'],
                        'lecture_is_in_process' => $row['is_in_process'],
                        'is_break' => $row['is_break'],

                        'subject_id' => $subjectId,
                        'subject_has_image' => $subjectHasImage,
                        'subject_image_link' => $subjectImageLink,
                        'subject_abb' => $subjectAbb,
                        'subject_title' => $subjectTitle,

                        'teacher_id' => $teacherId,
                        'teacher_has_image' => $teacherHasImage,
                        'teacher_image_link' => $teacherImageLink,
                        'teacher_abb' => $teacherAbb,
                        'teacher_name' => $teacherName,

                        'session_id' => $sessionId,
                        'session_created' => $sessionCreated,
                        'session_title' => $sessionTitle,
                        'session_description' => $sessionDescription,
                        'chapter_id' => $chapterId,
                        'chapter_title' => $chapterTitle,
                        'chapter_description' => $chapterDescription,
                        'chapter_position' => $chapterPosition,

                        'feedback_id' => $feedbackId,

                        'school_div_id' => $schoolDivId,
                        'school_div_has_image' => $schoolDivHasImage,
                        'school_div_image_link' => $schoolDivImageLink,
                        'school_div_abb' => $schoolDivAbb,
                        'school_div_name' => $schoolDivName,

                        'class_room_location_id' => $classRoomLocationId,
                        'classroom_has_image' => $classRoomHasImage,
                        'classroom_image_link' => $classRoomImageLink,
                        'classroom_title' => $classRoomTitle,
                        'classroom_abb' => $classRoomAbb
                    ));
                }
            }

            $isHoliday = $holiday->getSchoolDivHasHolidayFromDate($todayDate, $schoolDivId, $schoolId);

            $holidayIconHasImage = 0;
            $holidayIconImageLink = "";
            $holidayIconAbb = "HOL";

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolDivHolidayIdFromDate($todayDate, $schoolDivId, $schoolId);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
            }

            $completeResponseListOfOverTodaysLectures = array('list_of_lectures' => $responseListOfOverTodaysLectures,
                'is_holiday' => $isHoliday,
                'holiday_id' => $holidayId,
                'holiday_title' => $holidayTitle,
                'holiday_description' => $holidayDescription,
                'holiday_has_image' => $holidayHasImage,
                'holiday_image_link' => $holidayImageLink,
                'holiday_icon_has_image' => $holidayIconHasImage,
                'holiday_icon_image_link' => $holidayIconImageLink,
                'holiday_icon_abb' => $holidayIconAbb
            );
            return $completeResponseListOfOverTodaysLectures;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function tomorrowLecturesSchoolDivision($schoolDivId, $schoolId)
    {
        $user = new user();
        $teacher = new teacher();
        $todayDate = getTodayDate();
        $tomorrowDate = new DateTime($todayDate);
        $tomorrowDate->modify('+1 day');
        $dayAfterTomorrowDate = new DateTime($todayDate);
        $dayAfterTomorrowDate->modify('+2 day');
        $dayDayAfterTomorrowDate = new DateTime($todayDate);
        $dayDayAfterTomorrowDate->modify('+3 day');

        try {
            $isDeleted = 0;
            $subject = new subject();
            $session = new session();
            $feedback = new feedback();
            $classroom = new classroom();
            $holiday = new holiday();
            $chapter = new chapter();
            $division = new division();

            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);

            $queryListOfTomorrowLectures = "select * from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id=$timetableId order by start_time desc;";
            $resultListOfTomorrowLectures = mysqli_query($this->con, $queryListOfTomorrowLectures);
            $responseListOfTomorrowLectures = array();

            while ($row = mysqli_fetch_array($resultListOfTomorrowLectures)) {
                $isHoliday = $this->getIsHolidayFromTimetableId($timetableId);
                if ($isHoliday > 0) {

                } else {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $numberOfLectures = $this->getNumberOfLecturesFromTimetableId($timetableId);
                    $schoolDivId = $this->getSchoolDivIdFromTimetableId($timetableId);
                    $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                    $isBreak = $row['is_break'];
                    if ($isBreak > 0) {
                        $feedbackId = 0;
                        $sessionId = 0;
                        $sessionTitle = "";
                        $sessionDescription = "";
                        $chapterId = 0;
                        $chapterTitle = "";
                        $chapterDescription = "";
                        $chapterPosition = 0;
                        $sessionCreated = 0;
                    } else {
                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $feedbackId = $feedback->getFeedbackIdFromSessionId($sessionId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                            $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                            $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                        } else {
                            $sessionTitle = "";
                            $sessionDescription = "";
                            $chapterId = 0;
                            $chapterTitle = "";
                            $chapterDescription = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);

                    array_push($responseListOfTomorrowLectures, array(
                        'timetable_daily_id' => $timetableDailyId,
                        'number_of_lectures' => $numberOfLectures,
                        'lecture_number' => $row['period_number'],
                        'lecture_start_time' => $row['start_time'],
                        'lecture_end_time' => $row['end_time'],
                        'lecture_is_over' => $row['is_over'],
                        'lecture_is_in_process' => $row['is_in_process'],
                        'is_break' => $row['is_break'],

                        'subject_id' => $subjectId,
                        'subject_has_image' => $subjectHasImage,
                        'subject_image_link' => $subjectImageLink,
                        'subject_abb' => $subjectAbb,
                        'subject_title' => $subjectTitle,

                        'teacher_id' => $teacherId,
                        'teacher_has_image' => $teacherHasImage,
                        'teacher_image_link' => $teacherImageLink,
                        'teacher_abb' => $teacherAbb,
                        'teacher_name' => $teacherName,

                        'session_id' => $sessionId,
                        'session_created' => $sessionCreated,
                        'session_title' => $sessionTitle,
                        'session_description' => $sessionDescription,
                        'chapter_id' => $chapterId,
                        'chapter_title' => $chapterTitle,
                        'chapter_description' => $chapterDescription,
                        'chapter_position' => $chapterPosition,

                        'feedback_id' => $feedbackId,

                        'school_div_id' => $schoolDivId,
                        'school_div_has_image' => $schoolDivHasImage,
                        'school_div_image_link' => $schoolDivImageLink,
                        'school_div_abb' => $schoolDivAbb,
                        'school_div_name' => $schoolDivName,

                        'class_room_location_id' => $classRoomLocationId,
                        'classroom_has_image' => $classRoomHasImage,
                        'classroom_image_link' => $classRoomImageLink,
                        'classroom_title' => $classRoomTitle,
                        'classroom_abb' => $classRoomAbb
                    ));
                }
            }

            $isHoliday = $holiday->getSchoolDivHasHolidayFromDate($todayDate, $schoolDivId, $schoolId);

            $holidayIconHasImage = 0;
            $holidayIconImageLink = "";
            $holidayIconAbb = "HOL";

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolDivHolidayIdFromDate($todayDate, $schoolDivId, $schoolId);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
            }

            $completeResponseListOfTomorrowLectures = array('list_of_lectures' => $responseListOfTomorrowLectures,
                'is_holiday' => $isHoliday,
                'holiday_id' => $holidayId,
                'holiday_title' => $holidayTitle,
                'holiday_description' => $holidayDescription,
                'holiday_has_image' => $holidayHasImage,
                'holiday_image_link' => $holidayImageLink,
                'holiday_icon_has_image' => $holidayIconHasImage,
                'holiday_icon_image_link' => $holidayIconImageLink,
                'holiday_icon_abb' => $holidayIconAbb
            );
            return $completeResponseListOfTomorrowLectures;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function dayAfterTomorrowLecturesSchoolDivision($schoolDivId, $schoolId)
    {
        $user = new user();
        $teacher = new teacher();
        $todayDate = getTodayDate();
        $tomorrowDate = new DateTime($todayDate);
        $tomorrowDate->modify('+1 day');
        $dayAfterTomorrowDate = new DateTime($todayDate);
        $dayAfterTomorrowDate->modify('+2 day');
        $dayDayAfterTomorrowDate = new DateTime($todayDate);
        $dayDayAfterTomorrowDate->modify('+3 day');

        try {
            $isDeleted = 0;
            $subject = new subject();
            $session = new session();
            $feedback = new feedback();
            $classroom = new classroom();
            $holiday = new holiday();
            $chapter = new chapter();
            $division = new division();

            $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);

            $queryListOfDayAfterTomorrowLectures = "select * from timetable_daily where is_deleted = $isDeleted 
                    and school_id = $schoolId and timetable_id=$timetableId order by start_time desc;";
            $resultListOfDayAfterTomorrowLectures = mysqli_query($this->con, $queryListOfDayAfterTomorrowLectures);
            $responseListOfDayAfterTomorrowLectures = array();

            while ($row = mysqli_fetch_array($resultListOfDayAfterTomorrowLectures)) {
                $isHoliday = $this->getIsHolidayFromTimetableId($timetableId);
                if ($isHoliday > 0) {

                } else {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $numberOfLectures = $this->getNumberOfLecturesFromTimetableId($timetableId);
                    $schoolDivId = $this->getSchoolDivIdFromTimetableId($timetableId);
                    $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                    $isBreak = $row['is_break'];
                    if ($isBreak > 0) {
                        $feedbackId = 0;
                        $sessionId = 0;
                        $sessionTitle = "";
                        $sessionDescription = "";
                        $chapterId = 0;
                        $chapterTitle = "";
                        $chapterDescription = "";
                        $chapterPosition = 0;
                        $sessionCreated = 0;
                    } else {
                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $feedbackId = $feedback->getFeedbackIdFromSessionId($sessionId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                            $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                            $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                        } else {
                            $sessionTitle = "";
                            $sessionDescription = "";
                            $chapterId = 0;
                            $chapterTitle = "";
                            $chapterDescription = "";
                            $chapterPosition = 0;
                        }
                    }

                    $classRoomLocationId = $row['class_room_location_id'];
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);

                    array_push($responseListOfDayAfterTomorrowLectures, array(
                        'timetable_daily_id' => $timetableDailyId,
                        'number_of_lectures' => $numberOfLectures,
                        'lecture_number' => $row['period_number'],
                        'lecture_start_time' => $row['start_time'],
                        'lecture_end_time' => $row['end_time'],
                        'lecture_is_over' => $row['is_over'],
                        'lecture_is_in_process' => $row['is_in_process'],
                        'is_break' => $isBreak,

                        'subject_id' => $subjectId,
                        'subject_has_image' => $subjectHasImage,
                        'subject_image_link' => $subjectImageLink,
                        'subject_abb' => $subjectAbb,
                        'subject_title' => $subjectTitle,

                        'teacher_id' => $teacherId,
                        'teacher_has_image' => $teacherHasImage,
                        'teacher_image_link' => $teacherImageLink,
                        'teacher_abb' => $teacherAbb,
                        'teacher_name' => $teacherName,

                        'session_id' => $sessionId,
                        'session_created' => $sessionCreated,
                        'session_title' => $sessionTitle,
                        'session_description' => $sessionDescription,
                        'chapter_id' => $chapterId,
                        'chapter_title' => $chapterTitle,
                        'chapter_description' => $chapterDescription,
                        'chapter_position' => $chapterPosition,

                        'feedback_id' => $feedbackId,

                        'school_div_id' => $schoolDivId,
                        'school_div_has_image' => $schoolDivHasImage,
                        'school_div_image_link' => $schoolDivImageLink,
                        'school_div_abb' => $schoolDivAbb,
                        'school_div_name' => $schoolDivName,

                        'class_room_location_id' => $classRoomLocationId,
                        'classroom_has_image' => $classRoomHasImage,
                        'classroom_image_link' => $classRoomImageLink,
                        'classroom_title' => $classRoomTitle,
                        'classroom_abb' => $classRoomAbb
                    ));
                }
            }

            $isHoliday = $holiday->getSchoolDivHasHolidayFromDate($todayDate, $schoolDivId, $schoolId);

            $holidayIconHasImage = 0;
            $holidayIconImageLink = "";
            $holidayIconAbb = "HOL";

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolDivHolidayIdFromDate($todayDate, $schoolDivId, $schoolId);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
            }

            $completeResponseListOfDayAfterTomorrowLectures = array('list_of_lectures' => $responseListOfDayAfterTomorrowLectures,
                'is_holiday' => $isHoliday,
                'holiday_id' => $holidayId,
                'holiday_title' => $holidayTitle,
                'holiday_description' => $holidayDescription,
                'holiday_has_image' => $holidayHasImage,
                'holiday_image_link' => $holidayImageLink,
                'holiday_icon_has_image' => $holidayIconHasImage,
                'holiday_icon_image_link' => $holidayIconImageLink,
                'holiday_icon_abb' => $holidayIconAbb
            );
            return $completeResponseListOfDayAfterTomorrowLectures;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function dayClassTimetable($dayNumber, $schoolClassId, $schoolId)
    {
        try {
            $isDeleted = 0;

            $queryListOfSchoolDivisions = "select school_div_id from school_div where is_deleted = $isDeleted and school_class_id = $schoolClassId order by date_created desc;";
            $resultListOfSchoolDivisions = mysqli_query($this->con, $queryListOfSchoolDivisions);
            $completeResponseListOfInProcessTodaysLectures = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolDivisions)) {
                $schoolDivId = $row['school_div_id'];
                /*today's lectures in process*/
                array_push($completeResponseListOfInProcessTodaysLectures, $this->getDivisionTemplateTimetable($dayNumber, $schoolDivId, $schoolId));
            }

            if (isset($completeResponseListOfInProcessTodaysLectures)) {
                header('Content-Type: application/json');
                $json = array('list_of_class_day_timetable' => $completeResponseListOfInProcessTodaysLectures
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

    public function getDivisionTemplateTimetable($dayNumber, $schoolDivId, $schoolId)
    {
        try {
            $isDeleted = 0;
            $user = new user();
            $subject = new subject();
            $division = new division();
            $teacher = new teacher();
            $classroom = new classroom();
            $queryListOfTemplateLectures = "select * from timetable_template where is_deleted = $isDeleted and school_id = $schoolId 
            and school_div_id = $schoolDivId and day_number = $dayNumber order by period_number desc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);
            $responseListOfTemplateLectures = array();

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $classRoomLocationId = $row['class_room_location_id'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);

                array_push($responseListOfTemplateLectures, array(
                    'timetable_template_id' => $row['timetable_template_id'],
                    'lecture_start_time' => $row['start_time'],
                    'lecture_end_time' => $row['end_time'],
                    'is_break' => $row['is_break'],
                    'period_number' => $row['period_number'],
                    'day_number' => $row['day_number'],

                    'subject_id' => $subjectId,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,
                    'subject_abb' => $subjectAbb,
                    'subject_title' => $subjectTitle,

                    'teacher_id' => $teacherId,
                    'teacher_has_image' => $teacherHasImage,
                    'teacher_image_link' => $teacherImageLink,
                    'teacher_abb' => $teacherAbb,
                    'teacher_name' => $teacherName,

                    'school_div_id' => $schoolDivId,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_name' => $schoolDivName,

                    'class_room_location_id' => $classRoomLocationId,
                    'classroom_has_image' => $classRoomHasImage,
                    'classroom_image_link' => $classRoomImageLink,
                    'classroom_title' => $classRoomTitle,
                    'classroom_abb' => $classRoomAbb,

                    'created_by_user_prime_id' => $createdByUserPrimeId,
                    'created_by_user_account_id' => $createdByUserAccountId,
                    'created_by_user_sub_account_type' => $createdByUserSubAccountType,
                    'created_by_user_name' => $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType),
                    'created_by_user_has_image' => $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType),
                    'created_by_user_image_link' => $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType),
                    'created_by_user_abb' => $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType)
                ));
            }

            if (isset($responseListOfTemplateLectures)) {
                return $responseListOfTemplateLectures;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTimetableIdFromTimetableDailyId($timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT timetable_id FROM timetable_daily WHERE timetable_daily_id = ?;");
            $stmt->bind_param("i", $timetableDailyId);
            if ($stmt->execute()) {
                $stmt->bind_result($timetableId);
                $stmt->fetch();
                $stmt->close();
                return $timetableId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function todayTimetableStudent($userPrimeId, $userAccountId, $userSubAccountType)
    {
        $student = new student();
        $todayDate = getTodayDate();
        $user = new user();
        $teacher = new teacher();
        $lectureId = 0;
        $hasLectureChat = 0;
        $lectureChatRoom = "";
        $videoLectureStatus = 0;
        $videoLectureQuizStatus = 0;
        //$lectureState = 0;

        $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
        $timetableId = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);
        try {
            $isDeleted = 0;
            $subject = new subject();
            $session = new session();
            /*$feedback = new feedback();
            $classroom = new classroom();*/
            $holiday = new holiday();
            $contacts = new contacts();

            $responseListOfTodaysLectures = array();
            $result = array();

            $queryListOfTodaysLectures = "select timetable_daily_id, is_in_process, is_break, subject_id, teacher_id,
            is_over from timetable_daily where is_deleted = $isDeleted 
            and timetable_id = $timetableId order by period_number asc;";
            $resultListOfTodaysLectures = mysqli_query($this->con, $queryListOfTodaysLectures);

            $periodNumber = 1;
            while ($row = mysqli_fetch_array($resultListOfTodaysLectures)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $lectureIsInProcess = $row['is_in_process'];
                $isBreak = $row['is_break'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $lectureIsOver = $row['is_over'];

                //$feedbackId = $feedback->getFeedbackIdFromSessionId($sessionId);
                /*$classRoomLocationId = $row['class_room_location_id'];
                $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);*/
                if ($isBreak == 1) {
                    $sessionId = 0;
                    //$subjectId = 0;
                    //$teacherId = 0;
                    //$subjectHasImage = 0;
                    //$subjectImageLink = "";
                    $subjectAbb = "BRK";
                    //$teacherUserPrimeId = 0;
                    //$teacherUserSubAccountType = 0;
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";
                    $teacherContactId = 0;
                    $teacherDivisionTag = "";
                } else {
                    $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                    $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                    if ($lectureIsInProcess > 0) {
                        $lectureId = $sessionId;

                        $hasVideoLecture = $session->getHasVideoLectureFromSessionId($sessionId);
                        // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started
                        if($hasVideoLecture > 0){
                            $videoLectureStatus = $session->getVideoLectureStatusFromSessionId($sessionId);
                        }else{
                            $videoLectureStatus = 0;
                            $hasVideoLectureQuiz = $session->getHasVideoLectureQuizFromSessionId($sessionId);
                            // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started, 3 over, view leaderboard
                            if($hasVideoLectureQuiz > 0){
                                $videoLectureQuizStatus = $session->getVideoLectureQuizStatusFromSessionId($sessionId);
                            }else{
                                $videoLectureQuizStatus = 0;
                                $hasLectureChat = $session->getActivateSessionChatFromSessionId($sessionId);
                                if ($hasLectureChat > 0) {
                                    $lectureChatRoom = $session->getSessionChatRoomFromSessionId($sessionId);
                                }
                            }
                        }
                    }

                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);


                    /*$subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);*/
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherContactId = $contacts->getContactIdFromDetails($userPrimeId, $userAccountId, $userSubAccountType,
                        $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType); // getContactIdFromUserDetails

                    $teacherDivisionTag = $teacherName . "'s session number " . $sessionNumber . " of " . $subjectTitle;
                }

                if ($lectureIsInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($lectureIsOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                array_push($responseListOfTodaysLectures, array(
                    //'timetable_daily_id' => $timetableDailyId,
                    '1' => $periodNumber, // lecture_number
                    '2' => $sessionId, // lecture_session_id
                    '3' => $subjectAbb, // subject_abb
                    '4' => $lectureState, // lecture_state
                    '5' => $teacherHasImage, // teacher_has_image
                    '6' => $teacherImageLink, // teacher_image_link
                    '7' => $teacherAbb, // teacher_abb
                    '8' => $teacherContactId, // teacher_contact_id
                    '9' => $isBreak, // is_break
                    'a' => $teacherDivisionTag

                    /*'lecture_is_over' => $row['is_over'],
                    'lecture_is_in_process' => $row['is_in_process'],*/
                    /*'subject_id' => $subjectId,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,*/

                    /*'teacher_id' => $teacherId,
                    'feedback_id' => $feedbackId,*/

                    /*
                    'class_room_location_id' => $classRoomLocationId,
                    'classroom_has_image' => $classRoomHasImage,
                    'classroom_image_link' => $classRoomImageLink,
                    'classroom_abb' => $classRoomAbb*/
                ));
                $periodNumber++;
            }

            $totalNumberOfLectures = $periodNumber - 1;
            $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType);

            /*$holidayIconHasImage = 0;
            $holidayIconImageLink = "";
            $holidayIconAbb = "HOL";*/

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
            } else {
                $isHoliday = 0;
                //$holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            if (isset($responseListOfTodaysLectures)) {
                $result = array(
                    '1' => $totalNumberOfLectures, // number_of_lectures
                    '2' => $isHoliday, // is_a_holiday
                    '3' => $holidayTitle, // holiday_title
                    '4' => $holidayFrom, // holiday_from
                    '5' => $holidayTo, // holiday_to
                    '6' => $holidayDescription, // holiday_description
                    '7' => $holidayHasImage, // holiday_has_image
                    '8' => $holidayImageLink, // holiday_image_link
                    '9' => $hasLectureChat, // has_lecture_chat
                    'a' => $lectureChatRoom, // lecture_chat_room
                    'b' => $lectureId, // lecture_id
                    'c' => $responseListOfTodaysLectures,// t_and_a_timetable_lectures
                    'd' => $videoLectureStatus,
                    'e' => $videoLectureQuizStatus
                );
            }

            return $result;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStartTimeFromTimetableId($timetableId)
    {
        try {
            $stmt = $this->con->prepare("SELECT start_time FROM timetable WHERE timetable_id = ?;");
            $stmt->bind_param("i", $timetableId);
            if ($stmt->execute()) {
                $stmt->bind_result($startTime);
                $stmt->fetch();
                $stmt->close();
                return $startTime;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getEndTimeFromTimetableId($timetableId)
    {
        try {
            $stmt = $this->con->prepare("SELECT end_time FROM timetable WHERE timetable_id = ?;");
            $stmt->bind_param("i", $timetableId);
            if ($stmt->execute()) {
                $stmt->bind_result($endTime);
                $stmt->fetch();
                $stmt->close();
                return $endTime;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPeriodNumberFromTimetableDailyId($timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT period_number FROM timetable_daily WHERE timetable_daily_id = ?;");
            $stmt->bind_param("i", $timetableDailyId);
            if ($stmt->execute()) {
                $stmt->bind_result($periodNumber);
                $stmt->fetch();
                $stmt->close();
                return $periodNumber;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsBreakFromTimetableDailyId($timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_break FROM timetable_daily WHERE timetable_daily_id = ?;");
            $stmt->bind_param("i", $timetableDailyId);
            if ($stmt->execute()) {
                $stmt->bind_result($isBreak);
                $stmt->fetch();
                $stmt->close();
                return $isBreak;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function generateTimetable()
    {
        try {
            $holiday = new holiday();
            $subscription = new subscription();

            $todayDate = getTodayDate();
            $dayPlus0 = new DateTime($todayDate);
            $dayPlus0 = $dayPlus0->format("Y-m-d");

            $todayDate = getTodayDate();
            $dayPlus1 = new DateTime($todayDate);
            $dayPlus1->modify('+1 day');
            $dayPlus1 = $dayPlus1->format("Y-m-d");

            $todayDate = getTodayDate();
            $dayPlus2 = new DateTime($todayDate);
            $dayPlus2->modify('+2 day');
            $dayPlus2 = $dayPlus2->format("Y-m-d");

            $todayDate = getTodayDate();
            $dayPlus3 = new DateTime($todayDate);
            $dayPlus3->modify('+3 day');
            $dayPlus3 = $dayPlus3->format("Y-m-d");

            $todayDate = getTodayDate();
            $dayPlus4 = new DateTime($todayDate);
            $dayPlus4->modify('+4 day');
            $dayPlus4 = $dayPlus4->format("Y-m-d");

            $todayDate = getTodayDate();
            $dayPlus5 = new DateTime($todayDate);
            $dayPlus5->modify('+5 day');
            $dayPlus5 = $dayPlus5->format("Y-m-d");

            $todayDate = getTodayDate();
            $dayPlus6 = new DateTime($todayDate);
            $dayPlus6->modify('+6 day');
            $dayPlus6 = $dayPlus6->format("Y-m-d");

            $todayDate = getTodayDate();
            $dayPlus7 = new DateTime($todayDate);
            $dayPlus7->modify('+7 day');
            $dayPlus7 = $dayPlus7->format("Y-m-d");

            $todayDate = getTodayDate();
            $dayPlus8 = new DateTime($todayDate);
            $dayPlus8->modify('+8 day');
            $dayPlus8 = $dayPlus8->format("Y-m-d");

            $todayDate = getTodayDate();
            $dayPlus9 = new DateTime($todayDate);
            $dayPlus9->modify('+9 day');
            $dayPlus9 = $dayPlus9->format("Y-m-d");

            $todayDate = getTodayDate();
            $dayPlus10 = new DateTime($todayDate);
            $dayPlus10->modify('+10 day');
            $dayPlus10 = $dayPlus10->format("Y-m-d");

            $todayDate = getTodayDate();
            $dayPlus11 = new DateTime($todayDate);
            $dayPlus11->modify('+11 day');
            $dayPlus11 = $dayPlus11->format("Y-m-d");

            $todayDate = getTodayDate();
            $dayPlus12 = new DateTime($todayDate);
            $dayPlus12->modify('+12 day');
            $dayPlus12 = $dayPlus12->format("Y-m-d");

            $todayDate = getTodayDate();
            $dayPlus13 = new DateTime($todayDate);
            $dayPlus13->modify('+13 day');
            $dayPlus13 = $dayPlus13->format("Y-m-d");

            $todayDate = getTodayDate();
            $dayPlus14 = new DateTime($todayDate);
            $dayPlus14->modify('+14 day');
            $dayPlus14 = $dayPlus14->format("Y-m-d");

            $todayDate = getTodayDate();
            $dayPlus15 = new DateTime($todayDate);
            $dayPlus15->modify('+15 day');
            $dayPlus15 = $dayPlus15->format("Y-m-d");

            $isDeleted = 0;
            $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
            $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
            while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
                $schoolId = $row['school_id'];
                $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
                if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
                    $queryListOfSchoolClass = "select school_class_id, academic_year_start, academic_year_end 
                    from school_class where school_id = $schoolId and academic_year_start <= '$todayDate' 
                    and academic_year_end >= '$todayDate' and is_deleted = $isDeleted;";
                    $resultListOfSchoolClass = mysqli_query($this->con, $queryListOfSchoolClass);
                    while ($row = mysqli_fetch_array($resultListOfSchoolClass)) {
                        $schoolClassId = $row['school_class_id'];

                        $academicYearStart = $row['academic_year_start'];
                        $academicYearStart = strtotime($academicYearStart);

                        $academicYearEnd = $row['academic_year_end'];
                        $academicYearEnd = strtotime($academicYearEnd);
                        
                        $queryListOfSchoolDivisions = "select school_div_id from school_div where is_deleted = $isDeleted 
                        and school_class_id = $schoolClassId;";
                        $resultListOfSchoolDivisions = mysqli_query($this->con, $queryListOfSchoolDivisions);
                        while ($row = mysqli_fetch_array($resultListOfSchoolDivisions)) {
                            $schoolDivId = $row['school_div_id'];

                            /* $dayPlus0 */
                            $dayPlus0StartTime = new DateTime($dayPlus0);
                            $dayPlus0StartTime = $dayPlus0StartTime->format("Y-m-d H:i:s.u");
                            $dayPlus0StartTime = strtotime($dayPlus0StartTime);
                            if ($academicYearStart <= $dayPlus0StartTime and $dayPlus0StartTime <= $academicYearEnd) {
                                if ($this->checkIfTimetableIdExistsFromDateAndSchoolDivId($dayPlus0, $schoolDivId)) {
                                    $timetablePlus0Id = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dayPlus0);
                                    $currentIsHolidayPlus0 = $holiday->getSchoolHasHolidayFromDate($dayPlus0, $schoolId);
                                    $timetableIdIsHolidayPlus0 = $this->getIsHolidayFromTimetableId($timetablePlus0Id);
                                    if ($timetableIdIsHolidayPlus0 > 0) {
                                        if ($currentIsHolidayPlus0 > 0) {
                                            /* Do nothing */
                                        } else {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus0, $timetablePlus0Id);
                                        }
                                    } else {
                                        if ($currentIsHolidayPlus0 > 0) {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus0, $timetablePlus0Id);
                                        } else {
                                            /* Do nothing */
                                        }
                                    }

                                    $dayPlus0IsSetByUser = $this->getIsSetByUserFromTimetableId($timetablePlus0Id);
                                    if ($dayPlus0IsSetByUser > 0) {
                                        /* Do nothing */
                                    } else {
                                        $this->updateTimetableId($timetablePlus0Id);
                                    }
                                } else {
                                    $this->initializeTimetableIdFromDateAndSchoolDivId($dayPlus0, $schoolDivId, $schoolId);
                                }
                            }

                            /* $dayPlus1 */
                            $dayPlus1StartTime = new DateTime($dayPlus1);
                            $dayPlus1StartTime = $dayPlus1StartTime->format("Y-m-d H:i:s.u");
                            $dayPlus1StartTime = strtotime($dayPlus1StartTime);
                            if ($academicYearStart <= $dayPlus1StartTime and $dayPlus1StartTime <= $academicYearEnd) {
                                if ($this->checkIfTimetableIdExistsFromDateAndSchoolDivId($dayPlus1, $schoolDivId)) {
                                    $timetablePlus1Id = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dayPlus1);
                                    $currentIsHolidayPlus1 = $holiday->getSchoolHasHolidayFromDate($dayPlus1, $schoolId);
                                    $timetableIdIsHolidayPlus1 = $this->getIsHolidayFromTimetableId($timetablePlus1Id);
                                    if ($timetableIdIsHolidayPlus1 > 0) {
                                        if ($currentIsHolidayPlus1 > 0) {
                                            /* Do nothing */
                                        } else {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus1, $timetablePlus1Id);
                                        }
                                    } else {
                                        if ($currentIsHolidayPlus1 > 0) {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus1, $timetablePlus1Id);
                                        } else {
                                            /* Do nothing */
                                        }
                                    }

                                    $dayPlus1IsSetByUser = $this->getIsSetByUserFromTimetableId($timetablePlus1Id);
                                    if ($dayPlus1IsSetByUser > 0) {
                                        /* Do nothing */
                                    } else {
                                        $this->updateTimetableId($timetablePlus1Id);
                                    }
                                } else {
                                    $this->initializeTimetableIdFromDateAndSchoolDivId($dayPlus1, $schoolDivId, $schoolId);
                                }
                            }

                            /* $dayPlus2 */
                            $dayPlus2StartTime = new DateTime($dayPlus2);
                            $dayPlus2StartTime = $dayPlus2StartTime->format("Y-m-d H:i:s.u");
                            $dayPlus2StartTime = strtotime($dayPlus2StartTime);
                            if ($academicYearStart <= $dayPlus2StartTime and $dayPlus2StartTime <= $academicYearEnd) {
                                if ($this->checkIfTimetableIdExistsFromDateAndSchoolDivId($dayPlus2, $schoolDivId)) {
                                    $timetablePlus2Id = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dayPlus2);
                                    $currentIsHolidayPlus2 = $holiday->getSchoolHasHolidayFromDate($dayPlus2, $schoolId);
                                    $timetableIdIsHolidayPlus2 = $this->getIsHolidayFromTimetableId($timetablePlus2Id);
                                    if ($timetableIdIsHolidayPlus2 > 0) {
                                        if ($currentIsHolidayPlus2 > 0) {
                                            /* Do nothing */
                                        } else {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus2, $timetablePlus2Id);
                                        }
                                    } else {
                                        if ($currentIsHolidayPlus2 > 0) {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus2, $timetablePlus2Id);
                                        } else {
                                            /* Do nothing */
                                        }
                                    }

                                    $dayPlus2IsSetByUser = $this->getIsSetByUserFromTimetableId($timetablePlus2Id);
                                    if ($dayPlus2IsSetByUser > 0) {
                                        /* Do nothing */
                                    } else {
                                        $this->updateTimetableId($timetablePlus2Id);
                                    }
                                } else {
                                    $this->initializeTimetableIdFromDateAndSchoolDivId($dayPlus2, $schoolDivId, $schoolId);
                                }
                            }

                            /* $dayPlus3 */
                            $dayPlus3StartTime = new DateTime($dayPlus3);
                            $dayPlus3StartTime = $dayPlus3StartTime->format("Y-m-d H:i:s.u");
                            $dayPlus3StartTime = strtotime($dayPlus3StartTime);
                            if ($academicYearStart <= $dayPlus3StartTime and $dayPlus3StartTime <= $academicYearEnd) {
                                if ($this->checkIfTimetableIdExistsFromDateAndSchoolDivId($dayPlus3, $schoolDivId)) {
                                    $timetablePlus3Id = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dayPlus3);
                                    $currentIsHolidayPlus3 = $holiday->getSchoolHasHolidayFromDate($dayPlus3, $schoolId);
                                    $timetableIdIsHolidayPlus3 = $this->getIsHolidayFromTimetableId($timetablePlus3Id);
                                    if ($timetableIdIsHolidayPlus3 > 0) {
                                        if ($currentIsHolidayPlus3 > 0) {
                                            /* Do nothing */
                                        } else {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus3, $timetablePlus3Id);
                                        }
                                    } else {
                                        if ($currentIsHolidayPlus3 > 0) {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus3, $timetablePlus3Id);
                                        } else {
                                            /* Do nothing */
                                        }
                                    }

                                    $dayPlus3IsSetByUser = $this->getIsSetByUserFromTimetableId($timetablePlus3Id);
                                    if ($dayPlus3IsSetByUser > 0) {
                                        /* Do nothing */
                                    } else {
                                        $this->updateTimetableId($timetablePlus3Id);
                                    }
                                } else {
                                    $this->initializeTimetableIdFromDateAndSchoolDivId($dayPlus3, $schoolDivId, $schoolId);
                                }
                            }

                            /* $dayPlus4 */
                            $dayPlus4StartTime = new DateTime($dayPlus4);
                            $dayPlus4StartTime = $dayPlus4StartTime->format("Y-m-d H:i:s.u");
                            $dayPlus4StartTime = strtotime($dayPlus4StartTime);
                            if ($academicYearStart <= $dayPlus4StartTime and $dayPlus4StartTime <= $academicYearEnd) {
                                if ($this->checkIfTimetableIdExistsFromDateAndSchoolDivId($dayPlus4, $schoolDivId)) {
                                    $timetablePlus4Id = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dayPlus4);
                                    $currentIsHolidayPlus4 = $holiday->getSchoolHasHolidayFromDate($dayPlus4, $schoolId);
                                    $timetableIdIsHolidayPlus4 = $this->getIsHolidayFromTimetableId($timetablePlus4Id);
                                    if ($timetableIdIsHolidayPlus4 > 0) {
                                        if ($currentIsHolidayPlus4 > 0) {
                                            /* Do nothing */
                                        } else {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus4, $timetablePlus4Id);
                                        }
                                    } else {
                                        if ($currentIsHolidayPlus4 > 0) {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus4, $timetablePlus4Id);
                                        } else {
                                            /* Do nothing */
                                        }
                                    }

                                    $dayPlus4IsSetByUser = $this->getIsSetByUserFromTimetableId($timetablePlus4Id);
                                    if ($dayPlus4IsSetByUser > 0) {
                                        /* Do nothing */
                                    } else {
                                        $this->updateTimetableId($timetablePlus4Id);
                                    }
                                } else {
                                    $this->initializeTimetableIdFromDateAndSchoolDivId($dayPlus4, $schoolDivId, $schoolId);
                                }
                            }

                            /* $dayPlus5 */
                            $dayPlus5StartTime = new DateTime($dayPlus5);
                            $dayPlus5StartTime = $dayPlus5StartTime->format("Y-m-d H:i:s.u");
                            $dayPlus5StartTime = strtotime($dayPlus5StartTime);
                            if ($academicYearStart <= $dayPlus5StartTime and $dayPlus5StartTime <= $academicYearEnd) {
                                if ($this->checkIfTimetableIdExistsFromDateAndSchoolDivId($dayPlus5, $schoolDivId)) {
                                    $timetablePlus5Id = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dayPlus5);
                                    $currentIsHolidayPlus5 = $holiday->getSchoolHasHolidayFromDate($dayPlus5, $schoolId);
                                    $timetableIdIsHolidayPlus5 = $this->getIsHolidayFromTimetableId($timetablePlus5Id);
                                    if ($timetableIdIsHolidayPlus5 > 0) {
                                        if ($currentIsHolidayPlus5 > 0) {
                                            /* Do nothing */
                                        } else {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus5, $timetablePlus5Id);
                                        }
                                    } else {
                                        if ($currentIsHolidayPlus5 > 0) {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus5, $timetablePlus5Id);
                                        } else {
                                            /* Do nothing */
                                        }
                                    }

                                    $dayPlus5IsSetByUser = $this->getIsSetByUserFromTimetableId($timetablePlus5Id);
                                    if ($dayPlus5IsSetByUser > 0) {
                                        /* Do nothing */
                                    } else {
                                        $this->updateTimetableId($timetablePlus5Id);
                                    }
                                } else {
                                    $this->initializeTimetableIdFromDateAndSchoolDivId($dayPlus5, $schoolDivId, $schoolId);
                                }
                            }

                            /* $dayPlus6 */
                            $dayPlus6StartTime = new DateTime($dayPlus6);
                            $dayPlus6StartTime = $dayPlus6StartTime->format("Y-m-d H:i:s.u");
                            $dayPlus6StartTime = strtotime($dayPlus6StartTime);
                            if ($academicYearStart <= $dayPlus6StartTime and $dayPlus6StartTime <= $academicYearEnd) {
                                if ($this->checkIfTimetableIdExistsFromDateAndSchoolDivId($dayPlus6, $schoolDivId)) {
                                    $timetablePlus6Id = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dayPlus6);
                                    $currentIsHolidayPlus6 = $holiday->getSchoolHasHolidayFromDate($dayPlus6, $schoolId);
                                    $timetableIdIsHolidayPlus6 = $this->getIsHolidayFromTimetableId($timetablePlus6Id);
                                    if ($timetableIdIsHolidayPlus6 > 0) {
                                        if ($currentIsHolidayPlus6 > 0) {
                                            /* Do nothing */
                                        } else {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus6, $timetablePlus6Id);
                                        }
                                    } else {
                                        if ($currentIsHolidayPlus6 > 0) {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus6, $timetablePlus6Id);
                                        } else {
                                            /* Do nothing */
                                        }
                                    }

                                    $dayPlus6IsSetByUser = $this->getIsSetByUserFromTimetableId($timetablePlus6Id);
                                    if ($dayPlus6IsSetByUser > 0) {
                                        /* Do nothing */
                                    } else {
                                        $this->updateTimetableId($timetablePlus6Id);
                                    }
                                } else {
                                    $this->initializeTimetableIdFromDateAndSchoolDivId($dayPlus6, $schoolDivId, $schoolId);
                                }
                            }

                            /* $dayPlus7 */
                            $dayPlus7StartTime = new DateTime($dayPlus7);
                            $dayPlus7StartTime = $dayPlus7StartTime->format("Y-m-d H:i:s.u");
                            $dayPlus7StartTime = strtotime($dayPlus7StartTime);
                            if ($academicYearStart <= $dayPlus7StartTime and $dayPlus7StartTime <= $academicYearEnd) {
                                if ($this->checkIfTimetableIdExistsFromDateAndSchoolDivId($dayPlus7, $schoolDivId)) {
                                    $timetablePlus7Id = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dayPlus7);
                                    $currentIsHolidayPlus7 = $holiday->getSchoolHasHolidayFromDate($dayPlus7, $schoolId);
                                    $timetableIdIsHolidayPlus7 = $this->getIsHolidayFromTimetableId($timetablePlus7Id);
                                    if ($timetableIdIsHolidayPlus7 > 0) {
                                        if ($currentIsHolidayPlus7 > 0) {
                                            /* Do nothing */
                                        } else {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus7, $timetablePlus7Id);
                                        }
                                    } else {
                                        if ($currentIsHolidayPlus7 > 0) {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus7, $timetablePlus7Id);
                                        } else {
                                            /* Do nothing */
                                        }
                                    }

                                    $dayPlus7IsSetByUser = $this->getIsSetByUserFromTimetableId($timetablePlus7Id);
                                    if ($dayPlus7IsSetByUser > 0) {
                                        /* Do nothing */
                                    } else {
                                        $this->updateTimetableId($timetablePlus7Id);
                                    }
                                } else {
                                    $this->initializeTimetableIdFromDateAndSchoolDivId($dayPlus7, $schoolDivId, $schoolId);
                                }
                            }

                            /* $dayPlus8 */
                            $dayPlus8StartTime = new DateTime($dayPlus8);
                            $dayPlus8StartTime = $dayPlus8StartTime->format("Y-m-d H:i:s.u");
                            $dayPlus8StartTime = strtotime($dayPlus8StartTime);
                            if ($academicYearStart <= $dayPlus8StartTime and $dayPlus8StartTime <= $academicYearEnd) {
                                if ($this->checkIfTimetableIdExistsFromDateAndSchoolDivId($dayPlus8, $schoolDivId)) {
                                    $timetablePlus8Id = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dayPlus8);
                                    $currentIsHolidayPlus8 = $holiday->getSchoolHasHolidayFromDate($dayPlus8, $schoolId);
                                    $timetableIdIsHolidayPlus8 = $this->getIsHolidayFromTimetableId($timetablePlus8Id);
                                    if ($timetableIdIsHolidayPlus8 > 0) {
                                        if ($currentIsHolidayPlus8 > 0) {
                                            /* Do nothing */
                                        } else {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus8, $timetablePlus8Id);
                                        }
                                    } else {
                                        if ($currentIsHolidayPlus8 > 0) {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus8, $timetablePlus8Id);
                                        } else {
                                            /* Do nothing */
                                        }
                                    }

                                    $dayPlus8IsSetByUser = $this->getIsSetByUserFromTimetableId($timetablePlus8Id);
                                    if ($dayPlus8IsSetByUser > 0) {
                                        /* Do nothing */
                                    } else {
                                        $this->updateTimetableId($timetablePlus8Id);
                                    }
                                } else {
                                    $this->initializeTimetableIdFromDateAndSchoolDivId($dayPlus8, $schoolDivId, $schoolId);
                                }
                            }

                            /* $dayPlus9 */
                            $dayPlus9StartTime = new DateTime($dayPlus9);
                            $dayPlus9StartTime = $dayPlus9StartTime->format("Y-m-d H:i:s.u");
                            $dayPlus9StartTime = strtotime($dayPlus9StartTime);
                            if ($academicYearStart <= $dayPlus9StartTime and $dayPlus9StartTime <= $academicYearEnd) {
                                if ($this->checkIfTimetableIdExistsFromDateAndSchoolDivId($dayPlus9, $schoolDivId)) {
                                    $timetablePlus9Id = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dayPlus9);
                                    $currentIsHolidayPlus9 = $holiday->getSchoolHasHolidayFromDate($dayPlus9, $schoolId);
                                    $timetableIdIsHolidayPlus9 = $this->getIsHolidayFromTimetableId($timetablePlus9Id);
                                    if ($timetableIdIsHolidayPlus9 > 0) {
                                        if ($currentIsHolidayPlus9 > 0) {
                                            /* Do nothing */
                                        } else {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus9, $timetablePlus9Id);
                                        }
                                    } else {
                                        if ($currentIsHolidayPlus9 > 0) {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus9, $timetablePlus9Id);
                                        } else {
                                            /* Do nothing */
                                        }
                                    }

                                    $dayPlus9IsSetByUser = $this->getIsSetByUserFromTimetableId($timetablePlus9Id);
                                    if ($dayPlus9IsSetByUser > 0) {
                                        /* Do nothing */
                                    } else {
                                        $this->updateTimetableId($timetablePlus9Id);
                                    }
                                } else {
                                    $this->initializeTimetableIdFromDateAndSchoolDivId($dayPlus9, $schoolDivId, $schoolId);
                                }
                            }

                            /* $dayPlus10 */
                            $dayPlus10StartTime = new DateTime($dayPlus10);
                            $dayPlus10StartTime = $dayPlus10StartTime->format("Y-m-d H:i:s.u");
                            $dayPlus10StartTime = strtotime($dayPlus10StartTime);
                            if ($academicYearStart <= $dayPlus10StartTime and $dayPlus10StartTime <= $academicYearEnd) {
                                if ($this->checkIfTimetableIdExistsFromDateAndSchoolDivId($dayPlus10, $schoolDivId)) {
                                    $timetablePlus10Id = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dayPlus10);
                                    $currentIsHolidayPlus10 = $holiday->getSchoolHasHolidayFromDate($dayPlus10, $schoolId);
                                    $timetableIdIsHolidayPlus10 = $this->getIsHolidayFromTimetableId($timetablePlus10Id);
                                    if ($timetableIdIsHolidayPlus10 > 0) {
                                        if ($currentIsHolidayPlus10 > 0) {
                                            /* Do nothing */
                                        } else {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus10, $timetablePlus10Id);
                                        }
                                    } else {
                                        if ($currentIsHolidayPlus10 > 0) {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus10, $timetablePlus10Id);
                                        } else {
                                            /* Do nothing */
                                        }
                                    }

                                    $dayPlus10IsSetByUser = $this->getIsSetByUserFromTimetableId($timetablePlus10Id);
                                    if ($dayPlus10IsSetByUser > 0) {
                                        /* Do nothing */
                                    } else {
                                        $this->updateTimetableId($timetablePlus10Id);
                                    }
                                } else {
                                    $this->initializeTimetableIdFromDateAndSchoolDivId($dayPlus10, $schoolDivId, $schoolId);
                                }
                            }

                            /* $dayPlus11 */
                            $dayPlus11StartTime = new DateTime($dayPlus11);
                            $dayPlus11StartTime = $dayPlus11StartTime->format("Y-m-d H:i:s.u");
                            $dayPlus11StartTime = strtotime($dayPlus11StartTime);
                            if ($academicYearStart <= $dayPlus11StartTime and $dayPlus11StartTime <= $academicYearEnd) {
                                if ($this->checkIfTimetableIdExistsFromDateAndSchoolDivId($dayPlus11, $schoolDivId)) {
                                    $timetablePlus11Id = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dayPlus11);
                                    $currentIsHolidayPlus11 = $holiday->getSchoolHasHolidayFromDate($dayPlus11, $schoolId);
                                    $timetableIdIsHolidayPlus11 = $this->getIsHolidayFromTimetableId($timetablePlus11Id);
                                    if ($timetableIdIsHolidayPlus11 > 0) {
                                        if ($currentIsHolidayPlus11 > 0) {
                                            /* Do nothing */
                                        } else {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus11, $timetablePlus11Id);
                                        }
                                    } else {
                                        if ($currentIsHolidayPlus11 > 0) {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus11, $timetablePlus11Id);
                                        } else {
                                            /* Do nothing */
                                        }
                                    }

                                    $dayPlus11IsSetByUser = $this->getIsSetByUserFromTimetableId($timetablePlus11Id);
                                    if ($dayPlus11IsSetByUser > 0) {
                                        /* Do nothing */
                                    } else {
                                        $this->updateTimetableId($timetablePlus11Id);
                                    }
                                } else {
                                    $this->initializeTimetableIdFromDateAndSchoolDivId($dayPlus11, $schoolDivId, $schoolId);
                                }
                            }

                            /* $dayPlus12 */
                            $dayPlus12StartTime = new DateTime($dayPlus12);
                            $dayPlus12StartTime = $dayPlus12StartTime->format("Y-m-d H:i:s.u");
                            $dayPlus12StartTime = strtotime($dayPlus12StartTime);
                            if ($academicYearStart <= $dayPlus12StartTime and $dayPlus12StartTime <= $academicYearEnd) {
                                if ($this->checkIfTimetableIdExistsFromDateAndSchoolDivId($dayPlus12, $schoolDivId)) {
                                    $timetablePlus12Id = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dayPlus12);
                                    $currentIsHolidayPlus12 = $holiday->getSchoolHasHolidayFromDate($dayPlus12, $schoolId);
                                    $timetableIdIsHolidayPlus12 = $this->getIsHolidayFromTimetableId($timetablePlus12Id);
                                    if ($timetableIdIsHolidayPlus12 > 0) {
                                        if ($currentIsHolidayPlus12 > 0) {
                                            /* Do nothing */
                                        } else {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus12, $timetablePlus12Id);
                                        }
                                    } else {
                                        if ($currentIsHolidayPlus12 > 0) {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus12, $timetablePlus12Id);
                                        } else {
                                            /* Do nothing */
                                        }
                                    }

                                    $dayPlus12IsSetByUser = $this->getIsSetByUserFromTimetableId($timetablePlus12Id);
                                    if ($dayPlus12IsSetByUser > 0) {
                                        /* Do nothing */
                                    } else {
                                        $this->updateTimetableId($timetablePlus12Id);
                                    }
                                } else {
                                    $this->initializeTimetableIdFromDateAndSchoolDivId($dayPlus12, $schoolDivId, $schoolId);
                                }
                            }

                            /* $dayPlus13 */
                            $dayPlus13StartTime = new DateTime($dayPlus13);
                            $dayPlus13StartTime = $dayPlus13StartTime->format("Y-m-d H:i:s.u");
                            $dayPlus13StartTime = strtotime($dayPlus13StartTime);
                            if ($academicYearStart <= $dayPlus13StartTime and $dayPlus13StartTime <= $academicYearEnd) {
                                if ($this->checkIfTimetableIdExistsFromDateAndSchoolDivId($dayPlus13, $schoolDivId)) {
                                    $timetablePlus13Id = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dayPlus13);
                                    $currentIsHolidayPlus13 = $holiday->getSchoolHasHolidayFromDate($dayPlus13, $schoolId);
                                    $timetableIdIsHolidayPlus13 = $this->getIsHolidayFromTimetableId($timetablePlus13Id);
                                    if ($timetableIdIsHolidayPlus13 > 0) {
                                        if ($currentIsHolidayPlus13 > 0) {
                                            /* Do nothing */
                                        } else {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus13, $timetablePlus13Id);
                                        }
                                    } else {
                                        if ($currentIsHolidayPlus13 > 0) {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus13, $timetablePlus13Id);
                                        } else {
                                            /* Do nothing */
                                        }
                                    }

                                    $dayPlus13IsSetByUser = $this->getIsSetByUserFromTimetableId($timetablePlus13Id);
                                    if ($dayPlus13IsSetByUser > 0) {
                                        /* Do nothing */
                                    } else {
                                        $this->updateTimetableId($timetablePlus13Id);
                                    }
                                } else {
                                    $this->initializeTimetableIdFromDateAndSchoolDivId($dayPlus13, $schoolDivId, $schoolId);
                                }
                            }

                            /* $dayPlus14 */
                            $dayPlus14StartTime = new DateTime($dayPlus14);
                            $dayPlus14StartTime = $dayPlus14StartTime->format("Y-m-d H:i:s.u");
                            $dayPlus14StartTime = strtotime($dayPlus14StartTime);
                            if ($academicYearStart <= $dayPlus14StartTime and $dayPlus14StartTime <= $academicYearEnd) {
                                if ($this->checkIfTimetableIdExistsFromDateAndSchoolDivId($dayPlus14, $schoolDivId)) {
                                    $timetablePlus14Id = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dayPlus14);
                                    $currentIsHolidayPlus14 = $holiday->getSchoolHasHolidayFromDate($dayPlus14, $schoolId);
                                    $timetableIdIsHolidayPlus14 = $this->getIsHolidayFromTimetableId($timetablePlus14Id);
                                    if ($timetableIdIsHolidayPlus14 > 0) {
                                        if ($currentIsHolidayPlus14 > 0) {
                                            /* Do nothing */
                                        } else {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus14, $timetablePlus14Id);
                                        }
                                    } else {
                                        if ($currentIsHolidayPlus14 > 0) {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus14, $timetablePlus14Id);
                                        } else {
                                            /* Do nothing */
                                        }
                                    }

                                    $dayPlus14IsSetByUser = $this->getIsSetByUserFromTimetableId($timetablePlus14Id);
                                    if ($dayPlus14IsSetByUser > 0) {
                                        /* Do nothing */
                                    } else {
                                        $this->updateTimetableId($timetablePlus14Id);
                                    }
                                } else {
                                    $this->initializeTimetableIdFromDateAndSchoolDivId($dayPlus14, $schoolDivId, $schoolId);
                                }
                            }

                            /* $dayPlus15 */
                            $dayPlus15StartTime = new DateTime($dayPlus15);
                            $dayPlus15StartTime = $dayPlus15StartTime->format("Y-m-d H:i:s.u");
                            $dayPlus15StartTime = strtotime($dayPlus15StartTime);
                            if ($academicYearStart <= $dayPlus15StartTime and $dayPlus15StartTime <= $academicYearEnd) {
                                if ($this->checkIfTimetableIdExistsFromDateAndSchoolDivId($dayPlus15, $schoolDivId)) {
                                    $timetablePlus15Id = $this->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $dayPlus15);
                                    $currentIsHolidayPlus15 = $holiday->getSchoolHasHolidayFromDate($dayPlus15, $schoolId);
                                    $timetableIdIsHolidayPlus15 = $this->getIsHolidayFromTimetableId($timetablePlus15Id);
                                    if ($timetableIdIsHolidayPlus15 > 0) {
                                        if ($currentIsHolidayPlus15 > 0) {
                                            /* Do nothing */
                                        } else {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus15, $timetablePlus15Id);
                                        }
                                    } else {
                                        if ($currentIsHolidayPlus15 > 0) {
                                            $this->setIsHolidayFromTimetableId($currentIsHolidayPlus15, $timetablePlus15Id);
                                        } else {
                                            /* Do nothing */
                                        }
                                    }

                                    $dayPlus15IsSetByUser = $this->getIsSetByUserFromTimetableId($timetablePlus15Id);
                                    if ($dayPlus15IsSetByUser > 0) {
                                        /* Do nothing */
                                    } else {
                                        $this->updateTimetableId($timetablePlus15Id);
                                    }
                                } else {
                                    $this->initializeTimetableIdFromDateAndSchoolDivId($dayPlus15, $schoolDivId, $schoolId);
                                }
                            }
                        }
                    }
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfTimetableIdExistsFromDateAndSchoolDivId($date, $schoolDivId)
    {
        try {
            $stmt = $this->con->prepare("SELECT timetable_id FROM timetable WHERE school_div_id = ?
            AND timetable_date = '$date';");
            $stmt->bind_param("i", $schoolDivId);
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

    public function initializeTimetableIdFromDateAndSchoolDivId($day, $schoolDivId, $schoolId)
    {
        $holiday = new holiday();
        $dayNumber = $this->getDayNumberFromDate($day);
        if ($holiday->getSchoolDivHasHolidayFromDate($day, $schoolDivId, $schoolId)) {
            $isHoliday = 1;
        } else {
            $isHoliday = 0;
        }

        try {
            $stmt = $this->con->prepare("INSERT INTO timetable (school_id, school_div_id, is_set_by_user, number_of_lectures,
            start_time, end_time, is_holiday, daily_notification_sent, date_created, date_modified, has_started, timetable_date) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?);");

            $numberOfLectures = 0;
            $dailyNotificationSent = 0;
            $isSetByUser = 0;
            $hasStarted = 0;
            $dateCreated = getServerTimeComplete();
            $timetableDate = new DateTime($day);
            $timetableDate = $timetableDate->format("Y-m-d");

            $stmt->bind_param("iiiissiissis", $schoolId, $schoolDivId, $isSetByUser, $numberOfLectures,
                $dateCreated, $dateCreated, $isHoliday, $dailyNotificationSent, $dateCreated, $dateCreated, $hasStarted, $timetableDate);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $timetableId = mysqli_insert_id($this->con);
                if ($isHoliday > 0) {
                    /* Do nothing */
                } else {
                    $isDeleted = 0;
                    $queryListOfSchoolDivTimetableTemplate = "select timetable_template_id, school_id, class_room_location_id,
                    subject_id, teacher_id, is_break, start_time, end_time, created_by_user_prime_id, created_by_user_account_id, 
                    created_by_user_sub_account_type from timetable_template where is_deleted = $isDeleted and 
                    school_div_id = $schoolDivId and day_number = $dayNumber order by period_number asc;";
                    $resultListOfSchoolDivTimetableTemplate = mysqli_query($this->con, $queryListOfSchoolDivTimetableTemplate);
                    while ($row = mysqli_fetch_array($resultListOfSchoolDivTimetableTemplate)) {
                        $timetableTemplateId = $row['timetable_template_id'];
                        $schoolId = $row['school_id'];
                        $classRoomLocationId = $row['class_room_location_id'];
                        $subjectId = $row['subject_id'];
                        $teacherId = $row['teacher_id'];
                        $isBreak = $row['is_break'];
                        $startTime = $row['start_time'];
                        $endTime = $row['end_time'];
                        $createdByUserPrimeId = $row['created_by_user_prime_id'];
                        $createdByUserAccountId = $row['created_by_user_account_id'];
                        $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                        $this->createAutomatedDailyTimetable($timetableTemplateId, $schoolId, $timetableId, $startTime,
                            $endTime, $classRoomLocationId, $teacherId, $subjectId, $isBreak,
                            $createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    }
                }
                $stmt->close();
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function updateTimetableId($timetableId)
    {
        try {
            $timetableDate = $this->getDateFromTimetableId($timetableId);
            $dayNumber = $this->getDayNumberFromDate($timetableDate);
            $schoolDivId = $this->getSchoolDivIdFromTimetableId($timetableId);

            $queryListOfSchoolDivTimetableTemplate = "select timetable_template_id, is_deleted, school_id, class_room_location_id,
                    subject_id, teacher_id, is_break, start_time, end_time, created_by_user_prime_id, created_by_user_account_id, 
                    created_by_user_sub_account_type from timetable_template where school_div_id = $schoolDivId and 
            day_number = $dayNumber order by period_number asc;";
            $resultListOfSchoolDivTimetableTemplate = mysqli_query($this->con, $queryListOfSchoolDivTimetableTemplate);
            while ($row = mysqli_fetch_array($resultListOfSchoolDivTimetableTemplate)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $isDeleted = $row['is_deleted'];
                $schoolId = $row['school_id'];
                $classRoomLocationId = $row['class_room_location_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $isBreak = $row['is_break'];
                $startTime = $row['start_time'];
                $endTime = $row['end_time'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                if ($this->checkIfTimetableIdAndTimetableTemplateIdExistsInTimetableDailyTemplate($timetableId, $timetableTemplateId)) {
                    $timetableDailyId = $this->getTimetableDailyIdFromTimetableIdAndTimetableTemplateId($timetableId, $timetableTemplateId);
                    $this->updateDailyTimetable($timetableDailyId, $timetableId,
                        $startTime, $endTime, $classRoomLocationId,
                        $teacherId, $subjectId, $isBreak, $isDeleted,
                        $createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                } else {
                    if ($isDeleted > 0) {
                        /* Do nothing */
                    } else {
                        $this->createAutomatedDailyTimetable($timetableTemplateId, $schoolId, $timetableId, $startTime,
                            $endTime, $classRoomLocationId, $teacherId, $subjectId, $isBreak,
                            $createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    }
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfTimetableIdAndTimetableTemplateIdExistsInTimetableDailyTemplate($timetableId, $timetableTemplateId)
    {
        try {
            $stmt = $this->con->prepare("SELECT timetable_daily_template_id FROM timetable_daily_template 
            WHERE timetable_id = ? AND timetable_template_id = ?;");
            $stmt->bind_param("ii", $timetableId, $timetableTemplateId);
            $stmt->execute();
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
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTimetableDailyIdFromTimetableIdAndTimetableTemplateId($timetableId, $timetableTemplateId)
    {
        try {
            $stmt = $this->con->prepare("SELECT timetable_daily_id FROM timetable_daily_template 
            WHERE timetable_id = ? AND timetable_template_id = ?;");
            $stmt->bind_param("ii", $timetableId, $timetableTemplateId);
            if ($stmt->execute()) {
                $stmt->bind_result($periodNumber);
                $stmt->fetch();
                $stmt->close();
                return $periodNumber;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsHolidayFromTimetableId($currentIsHoliday, $timetableId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE timetable SET is_holiday = ?, date_modified = ? WHERE timetable.timetable_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $currentIsHoliday, $dateModified, $timetableId);
            //Executing the statement
            if ($stmt->execute()) {
                //Closing the statement
                $stmt->close();
                return true;
            } else {
                //Closing the statement
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsSetByUserFromTimetableId($timetableId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_set_by_user FROM timetable WHERE timetable_id = ?;");
            $stmt->bind_param("i", $timetableId);
            if ($stmt->execute()) {
                $stmt->bind_result($isSetByUser);
                $stmt->fetch();
                $stmt->close();
                return $isSetByUser;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function notificationManagerTimetable()
    {
        try {
            $subscription = new subscription();
            $division = new division();
            $attendance = new attendance();
            $employee = new employees();
            $classRoom = new classroom();
            $subject = new subject();
            $session = new session();
            $chapter = new chapter();
            $teacher = new teacher();
            $holiday = new holiday();
            $timetable = new timetable();

            $todayDate = getTodayDate();
            $dailyNotificationSent = 0;
            $isDeleted = 0;
            $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
            $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
            while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
                $schoolId = $row['school_id'];
                $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
                if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
                    /* Student Parents Notification */
                    $queryListOfTimetables = "select timetable_id, is_holiday, start_time, end_time, school_div_id, has_started,
                    daily_notification_sent from timetable where school_id = $schoolId and timetable_date = '$todayDate'
                    and daily_notification_sent = $dailyNotificationSent;";
                    $resultListOfTimetables = mysqli_query($this->con, $queryListOfTimetables);
                    while ($row = mysqli_fetch_array($resultListOfTimetables)) {
                        $timetableId = $row['timetable_id'];
                        $isHoliday = $row['is_holiday'];
                        $schoolStartTime = $row['start_time'];
                        $firstLectureStartTime = $schoolStartTime;
                        $schoolEndTime = $row['end_time'];
                        $schoolDivId = $row['school_div_id'];
                        $hasStarted = $row['has_started'];
                        $dailyNotificationSent = $row['daily_notification_sent'];
                        $isDeletedSchoolDiv = $division->getIsDeletedFromSchoolDivId($schoolDivId);

                        if ($isDeletedSchoolDiv > 0) {
                            /* Do nothing */
                        } else {
                            if ($dailyNotificationSent > 0) {
                                /* Do nothing */
                            } else {
                                $sendDailyTimetableNotificationBeforeHours = $division->getSendDailyTimetableNotificationBeforeHoursFromSchoolDivId($schoolDivId);
                                $timeRightNow = getServerTimeComplete();

                                $timeForNotification = new DateTime($schoolStartTime);
                                $timeForNotification->modify("-" . $sendDailyTimetableNotificationBeforeHours . " hours");
                                $timeForNotification = $timeForNotification->format("Y-m-d H:i:s.u");

                                $firstLectureStartTime = new DateTime($firstLectureStartTime);
                                $firstLectureStartTime = $firstLectureStartTime->format("Y-m-d H:i:s.u");

                                $schoolStartTime = new DateTime($schoolStartTime);
                                $schoolStartTime = $schoolStartTime->format("Y-m-d H:i:s.u");

                                $timeRightNowStrTime = strtotime($timeRightNow);

                                $schoolStartsIn = getInTime($schoolStartTime);

                                $schoolStartTime = new DateTime($schoolStartTime);
                                $schoolStartTime = $schoolStartTime->format("g:i a");

                                $schoolEndTime = new DateTime($schoolEndTime);
                                $schoolEndTime = $schoolEndTime->format("g:i a");

                                $timeForNotification = strtotime($timeForNotification);
                                $firstLectureStartTime = strtotime($firstLectureStartTime);

                                if ($timeRightNowStrTime >= $firstLectureStartTime) {
                                    if ($hasStarted > 0) {
                                        /*Do nothing*/
                                    } else {
                                        $newHasStarted = 1;
                                        if ($timetable->setHasStartedWithTimetableId($newHasStarted, $timetableId)) {
                                            $attendance->schoolTimetableHasStartedManageAttendance($schoolId, $timetableId, $schoolDivId);
                                        }
                                    }
                                }

                                if ($timeRightNowStrTime >= $timeForNotification) {
                                    $sendDailyNotification = 1;
                                    if ($timetable->setDailyNotificationSentFromTimetableId($sendDailyNotification, $timetableId)) {
                                        if ($isHoliday > 0) {
                                            if ($holiday->getSchoolHasHolidayFromDate($todayDate, $schoolId)) {
                                                $holidayId = $holiday->getSchoolHolidayIdFromDate($todayDate, $schoolId);
                                                if ($holiday->getNotificationSentFromHolidayId($holidayId) > 0) {
                                                    $holidayType = $holiday->getHolidayTypeFromHolidayId($holidayId);
                                                    $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                                                    $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                                                    $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                                                    $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                                                    $numberOfDays = $holiday->getNumberOfDaysFromHolidayId($holidayId);
                                                    $holidayFromDate = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                                                    $holidayToDate = $holiday->getHolidayToDateFromHolidayId($holidayId);

                                                    $holiday->sendRespectiveHolidayNotification($schoolId, $holidayId, $holidayType, $holidayTitle, $holidayDescription,
                                                        $holidayHasImage, $holidayImageLink, $numberOfDays, $holidayFromDate, $holidayToDate);
                                                } else {
                                                    /* Do nothing */
                                                    /* Wait for notification to be sent. To avoid double notifications */
                                                }
                                            }
                                        } else {
                                            $isDeleted = 0;
                                            $queryListOfStudentsSchoolDivision = "select student_id, prime_id, user_sub_account_type from prime_students 
                                            where school_div_id = $schoolDivId and is_deleted = $isDeleted;";
                                            $resultListOfStudentsSchoolDivision = mysqli_query($this->con, $queryListOfStudentsSchoolDivision);
                                            while ($row = mysqli_fetch_array($resultListOfStudentsSchoolDivision)) {
                                                $studentId = $row['student_id'];
                                                $userPrimeId = $row['prime_id'];
                                                $userSubAccountType = $row['user_sub_account_type'];
                                                $iterator = 1;
                                                $queryListOfStudentsTimetableDaily = "select is_break, start_time, end_time, subject_id, timetable_daily_id,
                                                timetable_id, teacher_id, class_room_location_id, from timetable_daily where timetable_id = $timetableId 
                                                and is_deleted = $isDeleted order by period_number asc;";
                                                $resultListOfStudentsTimetableDaily = mysqli_query($this->con, $queryListOfStudentsTimetableDaily);
                                                while ($row = mysqli_fetch_array($resultListOfStudentsTimetableDaily)) {
                                                    $isBreak = $row['is_break'];
                                                    $startTime = $row['start_time'];
                                                    $endTime = $row['end_time'];
                                                    $subjectId = $row['subject_id'];
                                                    $timetableDailyId = $row['timetable_daily_id'];
                                                    $timetableId = $row['timetable_id'];
                                                    $teacherId = $row['teacher_id'];
                                                    $classRoomLocationId = $row['class_room_location_id'];

                                                    $startTime = new DateTime($startTime);
                                                    $startTime = $startTime->format("g:i a");

                                                    $endTime = new DateTime($endTime);
                                                    $endTime = $endTime->format("g:i a");

                                                    $listOfLecturesArray = array();
                                                    if ($isBreak > 0) {
                                                        $lectureNumber = $this->addOrdinalNumberSuffix($iterator);
                                                        $listOfLecturesArray[$iterator] = $lectureNumber . " lec - " . "Lecture is a BREAK !\n" .
                                                            "From : " . $startTime . " To : " . $endTime . "\n";

                                                        $iterator++;
                                                    } else {
                                                        if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                                                            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                                                            $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                                                            $classRoomTitle = $classRoom->getClassroomTitleFromClassroomId($classRoomLocationId);
                                                            $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                                                            $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                                                            $lectureNumber = $this->addOrdinalNumberSuffix($iterator);

                                                            if ($sessionCreated > 0) {
                                                                $chapterId = $session->getChapterIdFromSessionId($sessionId);
                                                                $chapterNumber = $chapter->getChapterPositionFromChapterId($chapterId);
                                                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);

                                                                $listOfLecturesArray[$iterator] = $lectureNumber . " lec - " . "Sub : " . $subjectTitle . "\n" .
                                                                    "Teacher : " . $teacherName . "\n" .
                                                                    "From : " . $startTime . " To : " . $endTime . "\n" .
                                                                    "Sub : " . $subjectTitle . " Classroom : " . $classRoomTitle . "\n" .
                                                                    "Chapter : " . $chapterNumber . " " . $chapterTitle;
                                                            } else {
                                                                $listOfLecturesArray[$iterator] = $lectureNumber . " lec - " . "Sub : " . $subjectTitle . "\n" .
                                                                    "Teacher : " . $teacherName . "\n" .
                                                                    "From : " . $startTime . " To : " . $endTime . "\n" .
                                                                    "Sub : " . $subjectTitle . " Classroom : " . $classRoomTitle;
                                                            }
                                                            $iterator++;
                                                        }
                                                    }
                                                }

                                                if($iterator > 1) {
                                                    $listOfLecturesArray[0] = "Total lectures - " . $iterator - 1 . ". School starts in " . $schoolStartsIn;
                                                    sort($listOfLecturesArray);
                                                    $this->sendStudentParentTimetableIdNotification($schoolStartTime, $schoolEndTime, $schoolId, $listOfLecturesArray, $iterator, $studentId,
                                                        $userPrimeId, $userSubAccountType);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    /* Teachers */
                    $todayDate = getTodayDate();
                    $isDeleted = 0;
                    $queryListOfTeachers = "select employee_id, teacher_id, prime_id, user_sub_account_type from prime_teachers 
                    where school_id = $schoolId and is_deleted = $isDeleted;";
                    $resultListOfTeachers = mysqli_query($this->con, $queryListOfTeachers);
                    while ($row = mysqli_fetch_array($resultListOfTeachers)) {
                        if ($attendance->checkIfDailyAttendanceListHasBeenGenerateFromSchoolIdAndDate($schoolId, $todayDate)) {
                            $employeeId = $row['employee_id'];
                            $teacherId = $row['teacher_id'];
                            $userPrimeId = $row['prime_id'];
                            $userSubAccountType = $row['user_sub_account_type'];

                            $teacherDailyLectureNotificationSent = $attendance->getTeacherDailyLectureNotificationSentFromAttendanceDateAndEmployeeId($todayDate, $employeeId);
                            if (is_bool($teacherDailyLectureNotificationSent)) {
                                /* Do nothing */
                            } else {
                                if ($teacherDailyLectureNotificationSent > 0) {
                                    /* Do nothing */
                                } else {
                                    $employeeShiftStartTime = $employee->getShiftStartTimeFromEmployeeId($employeeId);
                                    $employeeShiftEndTime = $employee->getShiftEndTimeFromEmployeeId($employeeId);

                                    $employeeShiftStartTime = $todayDate.' '.$employeeShiftStartTime;
                                    $employeeShiftEndTime = $todayDate.' '.$employeeShiftEndTime;

                                    $shiftStart = new DateTime($employeeShiftStartTime);
                                    $shiftStart = $shiftStart->format("g:i a");
                                    
                                    $shiftEnd = new DateTime($employeeShiftEndTime);
                                    $shiftEnd = $shiftEnd->format("g:i a");

                                    $sendDailyLecturesNotificationBeforeHours = 2;

                                    $timeForNotification = new DateTime($employeeShiftStartTime);
                                    $timeForNotification->modify("-" . $sendDailyLecturesNotificationBeforeHours . " hours");
                                    $timeForNotification = $timeForNotification->format("Y-m-d H:i:s.u");
                                    $timeForNotification = strtotime($timeForNotification);

                                    $timeRightNow = getServerTimeComplete();

                                    $timeRightNowStrTime = strtotime($timeRightNow);

                                    $schoolStartsIn = getInTime($employeeShiftStartTime);

                                    if ($timeRightNowStrTime > $timeForNotification) {
                                        $isDeleted = 0;
                                        $isBreak = 0;
                                        $iterator = 1;

                                        $todayStartTime = getTodayDate();
                                        $todayStartTime = new DateTime($todayStartTime);
                                        $todayStartTime = $todayStartTime->format("Y-m-d H:i:s.u");

                                        $tomorrowStartTime = new DateTime($todayStartTime);
                                        $tomorrowStartTime->modify("+" . 1 . " days");
                                        $tomorrowStartTime = $tomorrowStartTime->format("Y-m-d H:i:s.u");

                                        $listOfLecturesArray = array();
                                        $queryListOfTimetableDailyLectures = "select timetable_daily_id, start_time, end_time,
                                            subject_id, timetable_id, class_room_location_id  from timetable_daily where school_id = $schoolId and is_deleted = $isDeleted and 
                                            is_break = $isBreak and teacher_id = $teacherId and start_time > '$todayStartTime' and end_time < '$tomorrowStartTime' order by start_time asc;";
                                        $resultListOfTimetableDailyLectures = mysqli_query($this->con, $queryListOfTimetableDailyLectures);
                                        while ($row = mysqli_fetch_array($resultListOfTimetableDailyLectures)) {
                                            $timetableDailyId = $row['timetable_daily_id'];
                                            $startTime = $row['start_time'];
                                            $endTime = $row['end_time'];

                                            $subjectId = $row['subject_id'];
                                            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                                            $timetableId = $row['timetable_id'];
                                            $schoolDivId = $this->getSchoolDivIdFromTimetableId($timetableId);
                                            $schoolDivTitle = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                                            $classRoomLocationId = $row['class_room_location_id'];
                                            $classRoomTitle = $classRoom->getClassroomTitleFromClassroomId($classRoomLocationId);

                                            $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                                            $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                                            $startTime = new DateTime($startTime);
                                            $startTime = $startTime->format("g:i a");

                                            $endTime = new DateTime($endTime);
                                            $endTime = $endTime->format("g:i a");

                                            $lectureNumber = $this->addOrdinalNumberSuffix($iterator);

                                            if ($sessionCreated > 0) {
                                                $chapterId = $session->getChapterIdFromSessionId($sessionId);
                                                $chapterNumber = $chapter->getChapterPositionFromChapterId($chapterId);
                                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);

                                                $listOfLecturesArray[$iterator] = $lectureNumber . " lec - " . "Div : " . $schoolDivTitle . "\n" .
                                                    "From : " . $startTime . " To : " . $endTime . "\n" .
                                                    "Sub : " . $subjectTitle . " Classroom : " . $classRoomTitle . "\n" .
                                                    "Chapter : " . $chapterNumber . " " . $chapterTitle;
                                            } else {
                                                $listOfLecturesArray[$iterator] = $lectureNumber . " lec - " . "Div : " . $schoolDivTitle . "\n" .
                                                    "From : " . $startTime . " To : " . $endTime . "\n" .
                                                    "Sub : " . $subjectTitle . " Classroom : " . $classRoomTitle;
                                            }

                                            $iterator++;
                                        }


                                        if($iterator > 1){
                                            $listOfLecturesArray[0] = "Total lectures - " . $iterator - 1 . ". School starts in " . $schoolStartsIn;
                                            if ($attendance->setTeacherDailyLectureNotificationSentFromAttendanceDateAndEmployeeId(1, $todayDate, $employeeId)) {
                                                $timetable->sendTeacherTimetableIdNotification($shiftStart, $shiftEnd, $schoolId, $listOfLecturesArray, $iterator, $teacherId,
                                                    $userPrimeId, $userSubAccountType);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    function addOrdinalNumberSuffix($num)
    {
        if (!in_array(($num % 100), array(11, 12, 13))) {
            switch ($num % 10) {
                // Handle 1st, 2nd, 3rd
                case 1:
                    return $num . 'st';
                case 2:
                    return $num . 'nd';
                case 3:
                    return $num . 'rd';
            }
        }
        return $num . 'th';
    }


    private function setDailyNotificationSentFromTimetableId($sendDailyNotification, $timetableId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE timetable SET daily_notification_sent = ?, date_modified = ?
            WHERE timetable.timetable_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $sendDailyNotification, $dateModified, $timetableId);
            if ($stmt->execute()) {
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

    public function timetableDailyManager()
    {
        $feedback = new feedback();
        $subscription = new subscription();
        $attendance = new attendance();
        $classroom = new classroom();
        $session = new session();
        $student = new student();

        $isDeleted = 0;
        $todayDate = getTodayDate();
        $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
        $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
        while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
            $schoolId = $row['school_id'];
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
                $isHoliday = 0;
                $queryListOfTimetables = "select timetable_id, school_div_id from timetable where school_id = $schoolId 
                and timetable_date = '$todayDate' and is_holiday = $isHoliday;";
                $resultListOfTimetables = mysqli_query($this->con, $queryListOfTimetables);
                while ($row = mysqli_fetch_array($resultListOfTimetables)) {
                    $timetableId = $row['timetable_id'];
                    $schoolDivId = $row['school_div_id'];
                    $timeRightNow = getServerTimeComplete();
                    $timeRightNow = strtotime($timeRightNow);
                    $isOver = 0;

                    $queryListOfTimetableDaily = "select timetable_daily_id, teacher_id, subject_id, is_in_process, class_room_location_id,
                    is_break, start_time, end_time from timetable_daily where school_id = $schoolId and timetable_id = $timetableId and 
                    is_deleted = $isDeleted and is_over = $isOver;";
                    $resultListOfTimetableDaily = mysqli_query($this->con, $queryListOfTimetableDaily);
                    while ($row = mysqli_fetch_array($resultListOfTimetableDaily)) {
                        $timetableDailyId = $row['timetable_daily_id'];
                        $teacherId = $row['teacher_id'];
                        $subjectId = $row['subject_id'];
                        $isInProcess = $row['is_in_process'];
                        $classRoomLocationId = $row['class_room_location_id'];
                        $isBreak = $row['is_break'];

                        $startTime = $row['start_time'];
                        $startTimeFix = $startTime;
                        $startTime = strtotime($startTime);

                        $endTime = $row['end_time'];
                        $endTimeFix = $endTime;
                        $endTime = strtotime($endTime);

                        if ($timeRightNow >= $startTime) {
                            if ($timeRightNow < $endTime) {
                                /* Lec is in process */
                                if ($isInProcess > 0) {
                                    /* Do nothing */
                                } else {
                                    if ($this->setIsInProcessFromTimetableDailyId(1, $timetableDailyId)) {
                                        if ($isBreak > 0) {
                                            /*Do nothing*/
                                        } else {
                                            $attendance->lectureHasStartedManageAttendance($schoolId, $schoolDivId, $subjectId, $teacherId, $timetableDailyId,
                                                $startTimeFix, $endTimeFix);
                                            $classroom->setClassRoomIsOccupiedFromSchoolDivIdAndClassRoomLocationId($schoolDivId, $classRoomLocationId);
                                            $session->timetableDailyIdIsLiveCheckIfThereIsSessionChatAndDealWithIt($timetableDailyId);
                                        }

                                    }
                                }
                            } else {
                                /* Lec is over*/
                                if ($isInProcess > 0) {
                                    $this->setIsInProcessFromTimetableDailyId(0, $timetableDailyId);
                                } else {
                                    /* Do nothing */
                                }

                                if ($this->setIsOverFromTimetableDailyId(1, $timetableDailyId)) {
                                    if ($isBreak > 0) {
                                        /*Do nothing*/
                                    } else {
                                        if ($session->checkIfNonDeletedTimetableDailyIdExistsInSession($timetableDailyId)) {
                                            $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                                            $isClosed = 1;
                                            $session->setIsClosedFromSessionId($isClosed, $sessionId);
                                        }

                                        $attendance->lectureIsOverManageAttendance($schoolId, $schoolDivId, $subjectId,
                                            $teacherId, $timetableDailyId,
                                            $startTimeFix, $endTimeFix);
                                        $classroom->setClassRoomIsNotOccupiedFromSchoolDivIdAndClassRoomLocationId($classRoomLocationId);
                                    }

                                    /* Check last lecture */
                                    if ($this->checkIfTimetableDailyIdIsLastLecture($timetableDailyId, $timetableId)) {
                                        $isDeleted = 0;
                                        $schoolOverNotificationSent = 0;
                                        $attendanceDailyId = $attendance->getAttendanceDailyIdFromTimetableId($timetableDailyId);

                                        $queryListOfStudentsSchoolDivision = "select student_id, school_over_notification_sent, attendance_daily_student_list_id 
                                        from attendance_daily_student_list where attendance_daily_id = $attendanceDailyId and is_deleted = $isDeleted and 
                                        school_over_notification_sent = $schoolOverNotificationSent;";
                                        $resultListOfStudentsSchoolDivision = mysqli_query($this->con, $queryListOfStudentsSchoolDivision);
                                        while ($row = mysqli_fetch_array($resultListOfStudentsSchoolDivision)) {
                                            $studentId = $row['student_id'];
                                            $attendanceDailyStudentListId = $row['attendance_daily_student_list_id'];
                                            $schoolOverNotificationSent = $row['school_over_notification_sent'];
                                            if ($schoolOverNotificationSent == 0) {
                                                if ($attendance->setSchoolOverNotificationSentFromAttendanceDailyStudentListId(1, $attendanceDailyStudentListId)) {
                                                    $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                                                    $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                                                    $this->sendStudentParentSchoolIsOverNotification($schoolId, $studentId, $userPrimeId, $userSubAccountType);
                                                    $feedback->checkAndNotifyStudentOfTodaysFeedback($schoolId, $studentId, $userPrimeId, $userSubAccountType);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            /* Do nothing */
                        }
                    }

                    /*
                     * Curating code
                     *
                     $isOver = 1;
                    $isDeleted = 0;
                    $timeRightNow = getServerTimeComplete();
                    $queryListOfTimetableDaily = "select timetable_daily_id, teacher_id, subject_id, is_in_process, class_room_location_id,
                    is_break, start_time, end_time from timetable_daily where school_id = $schoolId and timetable_id = $timetableId and 
                    is_deleted = $isDeleted and is_over = $isOver and end_time > '$timeRightNow';";
                    $resultListOfTimetableDaily = mysqli_query($this->con, $queryListOfTimetableDaily);
                    while ($row = mysqli_fetch_array($resultListOfTimetableDaily)) {
                        $timetableDailyId = $row['timetable_daily_id'];
                        $this->setIsOverFromTimetableDailyId(1, $timetableDailyId);
                    }*/
                }
            }
        }
    }

    public function timetableClearerAndMaintainerForRestarts()
    {
        //$feedback = new feedback();
        $subscription = new subscription();
        $attendance = new attendance();
        $classroom = new classroom();
        $session = new session();
        $student = new student();

        $isDeleted = 0;
        $todayDate = getTodayDate();
        $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
        $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
        while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
            $schoolId = $row['school_id'];
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
                $isHoliday = 0;
                $queryListOfTimetables = "select timetable_id, school_div_id from timetable where school_id = $schoolId 
                and timetable_date < '$todayDate' and is_holiday = $isHoliday;";
                $resultListOfTimetables = mysqli_query($this->con, $queryListOfTimetables);
                while ($row = mysqli_fetch_array($resultListOfTimetables)) {
                    $timetableId = $row['timetable_id'];
                    $schoolDivId = $row['school_div_id'];
                    $timeRightNow = getServerTimeComplete();
                    $timeRightNow = strtotime($timeRightNow);
                    $isOver = 0;

                    $queryListOfTimetableDaily = "select timetable_daily_id, teacher_id, subject_id, is_in_process, class_room_location_id,
                    is_break, start_time, end_time from timetable_daily where school_id = $schoolId and timetable_id = $timetableId and 
                    is_deleted = $isDeleted and is_over = $isOver;";
                    $resultListOfTimetableDaily = mysqli_query($this->con, $queryListOfTimetableDaily);
                    while ($row = mysqli_fetch_array($resultListOfTimetableDaily)) {
                        $timetableDailyId = $row['timetable_daily_id'];
                        $teacherId = $row['teacher_id'];
                        $subjectId = $row['subject_id'];
                        $isInProcess = $row['is_in_process'];
                        $classRoomLocationId = $row['class_room_location_id'];
                        $isBreak = $row['is_break'];

                        $startTime = $row['start_time'];
                        $startTimeFix = $startTime;
                        $startTime = strtotime($startTime);

                        $endTime = $row['end_time'];
                        $endTimeFix = $endTime;
                        $endTime = strtotime($endTime);

                        if ($timeRightNow >= $startTime) {
                            if ($timeRightNow < $endTime) {
                                /* Lec is in process */
                                if ($isInProcess > 0) {
                                    /* Do nothing */
                                } else {
                                    if ($this->setIsInProcessFromTimetableDailyId(1, $timetableDailyId)) {
                                        if ($isBreak > 0) {
                                            /*Do nothing*/
                                        } else {
                                            $attendance->lectureHasStartedManageAttendance($schoolId, $schoolDivId, $subjectId, $teacherId, $timetableDailyId,
                                                $startTimeFix, $endTimeFix);
                                            $classroom->setClassRoomIsOccupiedFromSchoolDivIdAndClassRoomLocationId($schoolDivId, $classRoomLocationId);
                                            $session->timetableDailyIdIsLiveCheckIfThereIsSessionChatAndDealWithIt($timetableDailyId);
                                        }

                                    }
                                }
                            } else {
                                /* Lec is over*/
                                if ($isInProcess > 0) {
                                    $this->setIsInProcessFromTimetableDailyId(0, $timetableDailyId);
                                } else {
                                    /* Do nothing */
                                }

                                if ($this->setIsOverFromTimetableDailyId(1, $timetableDailyId)) {
                                    if ($isBreak > 0) {
                                        /*Do nothing*/
                                    } else {
                                        if ($session->checkIfNonDeletedTimetableDailyIdExistsInSession($timetableDailyId)) {
                                            $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                                            $isClosed = 1;
                                            $session->setIsClosedFromSessionId($isClosed, $sessionId);
                                        }

                                        $attendance->lectureIsOverManageAttendance($schoolId, $schoolDivId, $subjectId,
                                            $teacherId, $timetableDailyId,
                                            $startTimeFix, $endTimeFix);
                                        $classroom->setClassRoomIsNotOccupiedFromSchoolDivIdAndClassRoomLocationId($classRoomLocationId);
                                    }

                                    /* Check last lecture */
                                    if ($this->checkIfTimetableDailyIdIsLastLecture($timetableDailyId, $timetableId)) {
                                        $isDeleted = 0;
                                        $schoolOverNotificationSent = 0;
                                        $attendanceDailyId = $attendance->getAttendanceDailyIdFromTimetableId($timetableDailyId);

                                        $queryListOfStudentsSchoolDivision = "select student_id, school_over_notification_sent, attendance_daily_student_list_id 
                                        from attendance_daily_student_list where attendance_daily_id = $attendanceDailyId and is_deleted = $isDeleted and 
                                        school_over_notification_sent = $schoolOverNotificationSent;";
                                        $resultListOfStudentsSchoolDivision = mysqli_query($this->con, $queryListOfStudentsSchoolDivision);
                                        while ($row = mysqli_fetch_array($resultListOfStudentsSchoolDivision)) {
                                            $studentId = $row['student_id'];
                                            $attendanceDailyStudentListId = $row['attendance_daily_student_list_id'];
                                            $schoolOverNotificationSent = $row['school_over_notification_sent'];
                                            if ($schoolOverNotificationSent == 0) {
                                                if ($attendance->setSchoolOverNotificationSentFromAttendanceDailyStudentListId(1, $attendanceDailyStudentListId)) {
                                                    $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                                                    $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                                                    //$this->sendStudentParentSchoolIsOverNotification($schoolId, $studentId, $userPrimeId, $userSubAccountType);
                                                    //$feedback->checkAndNotifyStudentOfTodaysFeedback($schoolId, $studentId, $userPrimeId, $userSubAccountType);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            /* Do nothing */
                        }
                    }

                    /*
                     * Curating code
                     *
                     $isOver = 1;
                    $isDeleted = 0;
                    $timeRightNow = getServerTimeComplete();
                    $queryListOfTimetableDaily = "select timetable_daily_id, teacher_id, subject_id, is_in_process, class_room_location_id,
                    is_break, start_time, end_time from timetable_daily where school_id = $schoolId and timetable_id = $timetableId and
                    is_deleted = $isDeleted and is_over = $isOver and end_time > '$timeRightNow';";
                    $resultListOfTimetableDaily = mysqli_query($this->con, $queryListOfTimetableDaily);
                    while ($row = mysqli_fetch_array($resultListOfTimetableDaily)) {
                        $timetableDailyId = $row['timetable_daily_id'];
                        $this->setIsOverFromTimetableDailyId(1, $timetableDailyId);
                    }*/
                }
            }
        }
    }

    public function notificationManagerTimetableDaily()
    {
        $teacher = new teacher();
        $subject = new subject();
        $chapter = new chapter();
        $division = new division();
        $classRoom = new classroom();
        $session = new session();
        $subscription = new subscription();
        $isDeleted = 0;
        $todayDate = getTodayDate();
        $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
        $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
        while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
            $schoolId = $row['school_id'];
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
                $isHoliday = 0;
                $queryListOfTimetables = "select timetable_id, school_div_id from timetable where school_id = $schoolId 
                and timetable_date = '$todayDate' and is_holiday = $isHoliday;";
                $resultListOfTimetables = mysqli_query($this->con, $queryListOfTimetables);
                while ($row = mysqli_fetch_array($resultListOfTimetables)) {
                    $timetableId = $row['timetable_id'];
                    $schoolDivId = $row['school_div_id'];
                    $lectureNotificationSent = 0;
                    $isOver = 0;
                    $isInProcess = 0;
                    $timeRightNow = getServerTimeComplete();
                    $timeRightNow = strtotime($timeRightNow);

                    $queryListOfTimetableDaily = "select start_time, timetable_daily_id, is_break, period_number, subject_id,
                    teacher_id, timetable_daily_id, start_time, end_time, class_room_location_id from timetable_daily where school_id = $schoolId 
                    and timetable_id = $timetableId and is_deleted = $isDeleted and lecture_notification_sent = $lectureNotificationSent 
                    and is_over = $isOver and is_in_process = $isInProcess;";
                    $resultListOfTimetableDaily = mysqli_query($this->con, $queryListOfTimetableDaily);
                    while ($row = mysqli_fetch_array($resultListOfTimetableDaily)) {
                        $startTime = $row['start_time'];
                        $startTime = strtotime($startTime);
                        if ($timeRightNow >= $startTime) {
                            $timetableDailyId = $row['timetable_daily_id'];
                            if ($this->setLectureNotificationSentFromTimetableDailyId(1, $timetableDailyId)) {
                                $isBreak = $row['is_break'];
                                $periodNumber = $row['period_number'];
                                if ($isBreak > 0) {
                                    $subjectId = 0;
                                    $subjectTitle = "";
                                    $subjectHasImage = 0;
                                    $subjectImageLink = "";
                                } else {
                                    $subjectId = $row['subject_id'];
                                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                                    if ($subjectHasImage > 0) {
                                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                                    } else {
                                        $subjectImageLink = "";
                                    }
                                }

                                $teacherId = $row['teacher_id'];
                                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);

                                $timetableDailyId = $row['timetable_daily_id'];
                                $startTime = $row['start_time'];
                                $endTime = $row['end_time'];

                                $schoolDivTitle = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                                if ($schoolDivHasImage > 0) {
                                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                                } else {
                                    $schoolDivImageLink = "";
                                }

                                $classRoomLocationId = $row['class_room_location_id'];
                                $classRoomTitle = $classRoom->getClassroomTitleFromClassroomId($classRoomLocationId);

                                $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                                $startTimeStr = strtotime($startTime);
                                $endTimeStr = strtotime($endTime);

                                $lectureDuration = ($endTimeStr - $startTimeStr) / 60;
                                $lectureDuration = $lectureDuration . " mins";

                                $startTime = new DateTime($startTime);
                                $startTime = $startTime->format("g:i a");

                                $endTime = new DateTime($endTime);
                                $endTime = $endTime->format("g:i a");

                                $lectureNumber = $this->addOrdinalNumberSuffix($periodNumber);

                                if ($sessionCreated > 0) {
                                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                                    $chapterNumber = $chapter->getChapterPositionFromChapterId($chapterId);
                                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);

                                    if ($isBreak > 0) {
                                        $contentTitleStudent = "Next lecture - BREAK !" . " Duration - " . $lectureDuration;
                                        $contentTextStudent = $lectureNumber . " lec - " . "Lecture is a BREAK !" . "\n" .
                                            "From : " . $startTime . " To : " . $endTime . "\n" .
                                            "Duration : " . $lectureDuration;

                                        $contentTitleTeacher = "";
                                        $contentTextTeacher = "";
                                    } else {
                                        $contentTitleStudent = "Next lecture - " . $subjectTitle . " Duration - " . $lectureDuration;
                                        $contentTextStudent = $lectureNumber . " lec - " . "Teacher : " . $teacherName . "\n" .
                                            "From : " . $startTime . " To : " . $endTime . "\n" .
                                            "Sub : " . $subjectTitle . " Classroom : " . $classRoomTitle . "\n" .
                                            "Chapter : " . $chapterNumber . " " . $chapterTitle . "\n" .
                                            "Duration : " . $lectureDuration;

                                        $contentTitleTeacher = "Next lecture - " . $schoolDivTitle . " for " . $subjectTitle;
                                        $contentTextTeacher = $lectureNumber . " lec - " . "Div : " . $schoolDivTitle . "\n" .
                                            "From : " . $startTime . " To : " . $endTime . "\n" .
                                            "Sub : " . $subjectTitle . " Classroom : " . $classRoomTitle . "\n" .
                                            "Chapter : " . $chapterNumber . " " . $chapterTitle . "\n" .
                                            "Duration : " . $lectureDuration;
                                    }
                                } else {
                                    if ($isBreak > 0) {
                                        $contentTitleStudent = "Next lecture - BREAK !" . " Duration - " . $lectureDuration;
                                        $contentTextStudent = $lectureNumber . " lec - " . "Lecture is a BREAK !" . "\n" .
                                            "From : " . $startTime . " To : " . $endTime . "\n" .
                                            "Duration : " . $lectureDuration;

                                        $contentTitleTeacher = "";
                                        $contentTextTeacher = "";
                                    } else {
                                        $contentTitleStudent = "Next lecture - " . $subjectTitle . " Duration - " . $lectureDuration;
                                        $contentTextStudent = $lectureNumber . " lec - " . "Teacher : " . $teacherName . "\n" .
                                            "From : " . $startTime . " To : " . $endTime . "\n" .
                                            "Sub : " . $subjectTitle . " Classroom : " . $classRoomTitle . "\n" .
                                            "Duration : " . $lectureDuration;

                                        $contentTitleTeacher = "Next lecture - " . $schoolDivTitle . " for " . $subjectTitle;
                                        $contentTextTeacher = $lectureNumber . " lec - " . "Div : " . $schoolDivTitle . "\n" .
                                            "From : " . $startTime . " To : " . $endTime . "\n" .
                                            "Sub : " . $subjectTitle . " Classroom : " . $classRoomTitle . "\n" .
                                            "Duration : " . $lectureDuration;
                                    }
                                }

                                /* Student Notification */
                                $isDeleted = 0;
                                $queryListOfStudentsSchoolDivision = "select student_id, prime_id, user_sub_account_type from prime_students 
                                where school_div_id = $schoolDivId and is_deleted = $isDeleted;";
                                $resultListOfStudentsSchoolDivision = mysqli_query($this->con, $queryListOfStudentsSchoolDivision);
                                while ($row = mysqli_fetch_array($resultListOfStudentsSchoolDivision)) {
                                    $studentId = $row['student_id'];
                                    $userPrimeId = $row['prime_id'];
                                    $userSubAccountType = $row['user_sub_account_type'];

                                    if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                                        $this->sendStudentNextLectureNotification($subjectHasImage, $subjectImageLink,
                                            $contentTitleStudent, $contentTextStudent, $schoolId,
                                            $studentId, $userPrimeId, $userSubAccountType);
                                    }
                                }

                                if ($isBreak > 0) {
                                    /* Do nothing */
                                } else {
                                    /* Teacher Notification */
                                    if ($teacher->getIsDeletedFromTeacherId($teacherId) > 0) {
                                        /* DO nothing */
                                    } else {
                                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                                        $this->sendTeacherNextLectureNotification($schoolDivHasImage, $schoolDivImageLink,
                                            $contentTitleTeacher, $contentTextTeacher, $schoolId,
                                            $teacherId, $teacherUserPrimeId, $teacherUserSubAccountType);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private function sendStudentParentTimetableIdNotification($schoolStartTime, $schoolEndTime, $schoolId,
                                                              $listOfLecturesArray, $numberOfLectures, $studentId,
                                                              $userPrimeId, $userSubAccountType)
    {
        /* SMS SENT */
        $user = new user();
        $school = new school();
        $student = new student();
        $guardian = new guardian();

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
        $isCoaching = $school->getIsCoachingFromGuestSchoolId($guestSchoolId);

        $userId = $user->getUserIdFromPrimeId($userPrimeId);
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Tm";
        $sendSms = true;
        $isPrime = true;
        $badgeNumber = $numberOfLectures - 1;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $typeId = "daily_timetable";
        $lines = $listOfLecturesArray;
        $groupTag = "timetable";
        $todayDate = getTodayDate();
        $todayDate = new DateTime($todayDate);
        $day = $todayDate->format("l");
        $dayDate = $todayDate->format("jS");
        $contentTitle = "Today's Timetable - " . $dayDate . " " . $day;
        $notificationType = 3; // inbox-style

        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconImageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconImageLink = "";
        }

        $studentName = $student->getStudentNameFromStudentId($studentId);

        $bigText = "";
        $imageLink = "";
        if ($isCoaching > 0) {
            $contentText = $badgeNumber . " lectures today. Class starts at " . $schoolStartTime . " and ends at " . $schoolEndTime;
        } else {
            $contentText = $badgeNumber . " lectures today. School starts at " . $schoolStartTime . " and ends at " . $schoolEndTime;
        }

        $smsText = implode(",\n", $listOfLecturesArray);

        $smsText = $contentTitle . "\n" .
            $smsText . "\n" .
            "Sent by - " . $schoolTitle . ".\nFrom Aya app";

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
            $userId, $userPrimeId, $studentId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

        /* Guardian */
        $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
        $contentTitle = "Today's Timetable for " . $studentName . " - " . $dayDate . " " . $day;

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

    private function sendTeacherTimetableIdNotification($shiftStart, $shiftEnd, $schoolId, $listOfLecturesArray, $numberOfLectures,
                                                        $teacherId, $userPrimeId, $userSubAccountType)
    {
        /* SMS SENT */
        $user = new user();
        $school = new school();

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $userId = $user->getUserIdFromPrimeId($userPrimeId);
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Tm";
        $sendSms = true;
        $isPrime = true;
        $badgeNumber = $numberOfLectures - 1;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $typeId = "daily_timetable";
        $lines = $listOfLecturesArray;
        $groupTag = "timetable";
        $todayDate = getTodayDate();
        $todayDate = new DateTime($todayDate);
        $day = $todayDate->format("l");
        $dayDate = $todayDate->format("jS");
        $contentTitle = "Today's Timetable - " . $dayDate . " " . $day;
        $notificationType = 3; // inbox-style
        if ($school->getPrimeSchoolHasImage($schoolId) > 0) {
            $hasLargeIcon = true;
            $largeIconImageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconImageLink = "";
        }

        $bigText = "";
        $imageLink = "";
        $contentText = $badgeNumber . " lectures today. Shift starts at " . $shiftStart . " and ends at " . $shiftEnd;

        $smsText = implode(",\n", $listOfLecturesArray);

        $smsText = $contentTitle . "\n" .
            $smsText . "\n" .
            "Today's shift starts at " . $shiftStart . " and ends at " . $shiftEnd . "\n" .
            "Sent by - " . $schoolTitle . ".\nFrom Aya app";

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
            $userId, $userPrimeId, $teacherId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function setLectureNotificationSentFromTimetableDailyId($lectureNotificationSent, $timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE timetable_daily SET lecture_notification_sent = ?, date_modified = ? WHERE timetable_daily_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $lectureNotificationSent, $dateModified, $timetableDailyId);
            //Executing the statement
            if ($stmt->execute()) {
                //Closing the statement
                $stmt->close();
                return true;
            } else {
                //Closing the statement
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function sendStudentNextLectureNotification($subjectHasImage, $subjectImageLink,
                                                        $contentTitleStudent, $contentTextStudent, $schoolId,
                                                        $studentId, $userPrimeId, $userSubAccountType)
    {
        /* NO SMS SENT */
        $user = new user();
        $school = new school();
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $userId = $user->getUserIdFromPrimeId($userPrimeId);
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Tm";
        $sendSms = false;
        $smsText = $contentTextStudent;
        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $typeId = "next_lecture";
        $lines = "";
        $groupTag = "timetable";
        $notificationType = 0; // normal
        $hasLargeIcon = $subjectHasImage;
        $largeIconImageLink = $subjectImageLink;
        $bigText = "";
        $imageLink = "";

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
            $userId, $userPrimeId, $studentId, $userSubAccountType,
            $notificationType, $contentTitleStudent, $contentTextStudent, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendTeacherNextLectureNotification($schoolDivHasImage, $schoolDivImageLink,
                                                        $contentTitleTeacher, $contentTextTeacher, $schoolId,
                                                        $teacherId, $teacherUserPrimeId, $teacherUserSubAccountType)
    {
        /* NO SMS SENT */
        $user = new user();
        $school = new school();
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $userId = $user->getUserIdFromPrimeId($teacherUserPrimeId);
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Tm";
        $sendSms = false;
        $smsText = $contentTextTeacher;
        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $typeId = "next_lecture";
        $lines = "";
        $groupTag = "timetable";
        $notificationType = 0; // normal
        $hasLargeIcon = $schoolDivHasImage;
        $largeIconImageLink = $schoolDivImageLink;
        $bigText = "";
        $imageLink = "";

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
            $userId, $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType,
            $notificationType, $contentTitleTeacher, $contentTextTeacher, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function setIsInProcessFromTimetableDailyId($isInProcess, $timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE timetable_daily SET is_in_process = ?, date_modified = ? WHERE timetable_daily_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isInProcess, $dateModified, $timetableDailyId);
            //Executing the statement
            if ($stmt->execute()) {
                //Closing the statement
                $stmt->close();
                return true;
            } else {
                //Closing the statement
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsOverFromTimetableDailyId($isOver, $timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE timetable_daily SET is_over = ?, date_modified = ? WHERE timetable_daily_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isOver, $dateModified, $timetableDailyId);
            //Executing the statement
            if ($stmt->execute()) {
                //Closing the statement
                $stmt->close();
                return true;
            } else {
                //Closing the statement
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfTimetableDailyIdIsLastLecture($timetableDailyId, $timetableId)
    {
        $isDeleted = 0;
        $lastTimetableDailyId = 0;
        $queryListOfTimetableDaily = "select timetable_daily_id from timetable_daily where timetable_id = $timetableId and is_deleted = $isDeleted
        order by end_time asc;";
        $resultListOfTimetableDaily = mysqli_query($this->con, $queryListOfTimetableDaily);
        while ($row = mysqli_fetch_array($resultListOfTimetableDaily)) {
            $lastTimetableDailyId = $row['timetable_daily_id'];
        }

        if ($lastTimetableDailyId == $timetableDailyId) {
            return true;
        } else {
            return false;
        }
    }

    private function sendStudentParentSchoolIsOverNotification($schoolId, $studentId, $userPrimeId, $userSubAccountType)
    {
        /* SMS SENT */
        $user = new user();
        $school = new school();
        $student = new student();
        $guardian = new guardian();
        $attendance = new attendance();

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
        $isCoaching = $school->getIsCoachingFromGuestSchoolId($guestSchoolId);

        $userId = $user->getUserIdFromPrimeId($userPrimeId);
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Tm";
        $sendSms = true;
        $todayDate = getTodayDate();
        $todayDate = new DateTime($todayDate);
        $day = $todayDate->format("l");
        $dayDate = $todayDate->format("jS");
        $studentName = $student->getStudentNameFromStudentId($studentId);
        if ($isCoaching > 0) {
            $smsText = "Class is over for " . $studentName . " - " . $dayDate . " " . $day;
        } else {
            $smsText = "School is over for " . $studentName . " - " . $dayDate . " " . $day;
        }

        $smsText = $smsText . "\n" .
            "Sent by - " . $schoolTitle . ".\nFrom Aya app";
        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $typeId = "school_is_over";
        $lines = array();
        $groupTag = "timetable";

        if ($isCoaching > 0) {
            $contentTitle = "Class over - " . $dayDate . " " . $day;
        } else {
            $contentTitle = "School is over - " . $dayDate . " " . $day;
        }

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
        $contentText = "";

        $lastNotificationDate = $attendance->getLastSchoolOverNotificationDate($studentId);
        if (strcasecmp($lastNotificationDate, '') == 0) {
            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                $userId, $userPrimeId, $studentId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            /* Guardian */
            $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);

            if ($isCoaching > 0) {
                $contentTitle = "Class is over for " . $studentName . " - " . $dayDate . " " . $day;
            } else {
                $contentTitle = "School is over for " . $studentName . " - " . $dayDate . " " . $day;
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
            return true;
        } else {
            $lastNotificationDate = new DateTime($lastNotificationDate);
            $lastNotificationDate = $lastNotificationDate->format('Y-m-d');
            $lastNotificationDate = strtotime($lastNotificationDate);

            $todayDate = getTodayDate();
            $todayDate = strtotime($todayDate);

            if ($lastNotificationDate == $todayDate) {
                return false;
            } else if ($lastNotificationDate > $todayDate) {
                return false;
            } else {
                /* Send notification here */
                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                    $userId, $userPrimeId, $studentId, $userSubAccountType,
                    $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                /* Guardian */
                $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
                $contentTitle = "School is over for " . $studentName . " - " . $dayDate . " " . $day;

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
                return true;
            }
        }
    }

    public function checkIfLectureIsInProcessFromTimetableId($timetableId)
    {
        try {
            $isInProcess = 1;
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT timetable_daily_id FROM timetable_daily WHERE timetable_id = ? 
            AND is_in_process = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $timetableId, $isInProcess, $isDeleted);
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

    public function getIsInProcessTimetableDailyIdFromTimetableId($timetableId)
    {
        try {
            $isInProcess = 1;
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT timetable_daily_id FROM timetable_daily WHERE timetable_id = ? 
            AND is_in_process = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $timetableId, $isInProcess, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($timetableDailyId);
                $stmt->fetch();
                $stmt->close();
                return $timetableDailyId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getClassRoomLocationIdFromTimetableDailyId($timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_room_location_id FROM timetable_daily WHERE timetable_daily_id = ?;");
            $stmt->bind_param("i", $timetableDailyId);
            if ($stmt->execute()) {
                $stmt->bind_result($classRoomLocationId);
                $stmt->fetch();
                $stmt->close();
                return $classRoomLocationId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSubjectIdFromTimetableDailyId($timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_id FROM timetable_daily WHERE timetable_daily_id = ?;");
            $stmt->bind_param("i", $timetableDailyId);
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

    public function getTeacherIdFromTimetableDailyId($timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_id FROM timetable_daily WHERE timetable_daily_id = ?;");
            $stmt->bind_param("i", $timetableDailyId);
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

    public function getSessionNumberFromTimetableDailyIdSubjectIdAndSchoolDivId($timetableDailyId, $subjectId, $schoolDivId, $schoolId)
    {
        try {
            $isDeleted = 0;
            $isBreak = 0;
            $queryListOfSessions = "select timetable_id, timetable_daily_id from timetable_daily where is_deleted = $isDeleted and is_break = $isBreak
            and subject_id = $subjectId and school_id = $schoolId order by start_time asc;";
            $resultListOfSessions = mysqli_query($this->con, $queryListOfSessions);
            $iterator = 1;
            $sessionNumber = 0;
            while ($row = mysqli_fetch_array($resultListOfSessions)) {
                $timetableId = $row['timetable_id'];
                $currentTimetableDailyId = $row['timetable_daily_id'];
                if ($this->getSchoolDivIdFromTimetableId($timetableId) == $schoolDivId) {
                    if ($currentTimetableDailyId == $timetableDailyId) {
                        $sessionNumber = $iterator;
                    }
                    $iterator++;
                }
            }
            return $sessionNumber;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfUpcomingDivisionTimetable($schoolDivId, $schoolId, $dayNumber)
    {
        try {
            $isDeleted = 0;
            $todayDate = getTodayDate();
            $subject = new subject();
            $teacher = new teacher();
            $session = new session();
            $classroom = new classroom();
            $chapter = new chapter();
            $division = new division();
            $user = new user();

            if ($dayNumber == 0) {
                $lectureDate = $todayDate;
                $isToday = true;
            } else {
                $lectureDate = new DateTime($todayDate);
                $lectureDate->modify('+' . $dayNumber . ' day');
                $lectureDate = $lectureDate->format('Y-m-d');
                $isToday = false;
            }

            $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
            $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
            $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
            $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);

            $responseListOfUpcomingLectures = array();

            $queryListSchoolDivTimetable = "select timetable_id from timetable where school_div_id = $schoolDivId
                    and school_id = $schoolId and timetable_date = '$lectureDate' order by start_time asc;";

            $resultListSchoolDivTimetable = mysqli_query($this->con, $queryListSchoolDivTimetable);
            while ($row = mysqli_fetch_array($resultListSchoolDivTimetable)) {
                $timetableId = $row['timetable_id'];

                $queryListOfUpcomingLectures = "select timetable_daily_id, is_break, is_in_process,
                is_over, start_time, end_time, subject_id, teacher_id, period_number, class_room_location_id   
                from timetable_daily where is_deleted = $isDeleted and school_id = $schoolId 
                and timetable_id = $timetableId order by start_time asc;";

                $resultListOfUpcomingLectures = mysqli_query($this->con, $queryListOfUpcomingLectures);
                while ($row = mysqli_fetch_array($resultListOfUpcomingLectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $isBreak = $row['is_break'];
                    $isInProcess = $row['is_in_process'];
                    $isOver = $row['is_over'];

                    $startTime = $row['start_time'];
                    $endTime = $row['end_time'];

                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $lectureNumber = $row['period_number'];

                    $classRoomLocationId = $row['class_room_location_id'];

                    if ($isToday) {
                        if ($isInProcess > 0) {
                            $lectureState = 1;
                        } else {
                            if ($isOver > 0) {
                                $lectureState = 0;
                            } else {
                                $lectureState = 2;
                            }
                        }
                    } else {
                        $lectureState = 3;
                    }

                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    if ($isBreak > 0) {
                        $subjectTitle = "";
                        $subjectAbb = "";
                        $teacherName = "";
                        $teacherHasImage = 0;
                        $teacherImageLink = "";
                        $teacherAbb = "";

                        $sessionCreated = 0;
                        $sessionTitle = "";
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                        $sessionNumber = 0;
                    } else {
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                            if ($chapterId != null) {
                                $chapterSelected = 1;
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            } else {
                                $chapterSelected = 0;
                                $chapterTitle = "";
                                $chapterPosition = "";
                            }
                        } else {
                            $chapterSelected = 0;
                            $sessionTitle = "";
                            $chapterTitle = "";
                            $chapterPosition = 0;
                        }
                    }

                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                        $classroomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classRoomTitle . " on " . $classroomFloor . " floor.";
                    } else {
                        $classRoomSelected = 0;
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfUpcomingLectures, array(
                        '1' => $timetableDailyId,

                        '2' => $subjectTitle,
                        '3' => $subjectAbb,

                        '4' => $teacherName,
                        '5' => $teacherAbb,
                        '6' => $teacherHasImage,
                        '7' => $teacherImageLink,

                        '8' => $isBreak,
                        '9' => $startTime,
                        'a' => $endTime,
                        'b' => $lectureNumber,
                        'c' => $lectureState,

                        'd' => $chapterSelected,
                        'e' => $chapterTitle,
                        'f' => $chapterPosition,

                        'g' => $sessionCreated,
                        'h' => $sessionTitle,
                        'i' => $sessionNumber,

                        'j' => $classRoomSelected,
                        'k' => $classRoomTitle,

                        'l' => $divisionName,
                        'm' => $divisionAbb,
                        'n' => $divisionHasImage,
                        'o' => $divisionImageLink
                    ));
                }
            }

            $holiday = new holiday();
            $isHoliday = $holiday->getSchoolDivHasHolidayFromDate($lectureDate, $schoolDivId, $schoolId);

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolDivHolidayIdFromDate($lectureDate, $schoolDivId, $schoolId);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayFromDate = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayToDate = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayNumberOfDays = $holiday->getNumberOfDaysFromHolidayId($holidayId);

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format('D, jS M');

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format('D, jS M');

                $holidayDescription = "Division has a holiday ' " . $holidayTitle . " ' from " . $holidayFromDate . " till " . $holidayToDate . ".\n A total of " . $holidayNumberOfDays . " days.\n Click the add button to go to this holiday.";
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
            }

            $responseHoliday = array(
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription
            );

            /*if (isset($responseListOfUpcomingLectures)
            ) {
                return $responseListOfUpcomingLectures;
            } else {
                return false;
            }*/

            if (isset($responseListOfUpcomingLectures) &&
                isset($responseHoliday)
            ) {
                $json = array('lectures' => $responseListOfUpcomingLectures,
                    'holiday' => $responseHoliday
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

    public function listOfUpcomingClassTimetable($schoolClassId, $schoolId, $dayNumber)
    {
        try {
            $isDeleted = 0;
            $todayDate = getTodayDate();
            $subject = new subject();
            $teacher = new teacher();
            $session = new session();
            $classroom = new classroom();
            $chapter = new chapter();
            $division = new division();
            $user = new user();

            if ($dayNumber == 0) {
                $lectureDate = $todayDate;
                $isToday = true;
            } else {
                $lectureDate = new DateTime($todayDate);
                $lectureDate->modify('+' . $dayNumber . ' day');
                $lectureDate = $lectureDate->format('Y-m-d');
                $isToday = false;
            }

            $responseListOfUpcomingLectures = array();

            $queryListSchoolDivTimetable = "select timetable_id,school_div_id from timetable where school_id = $schoolId 
            and timetable_date = '$lectureDate' order by start_time asc;";

            $resultListSchoolDivTimetable = mysqli_query($this->con, $queryListSchoolDivTimetable);
            while ($row = mysqli_fetch_array($resultListSchoolDivTimetable)) {
                $timetableId = $row['timetable_id'];
                $schoolDivId = $row['school_div_id'];
                $currentSchoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
                if ($currentSchoolClassId == $schoolClassId) {
                    $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);

                    $queryListOfUpcomingLectures = "select timetable_daily_id, is_break, is_in_process,
                    is_over, start_time, end_time, subject_id, teacher_id, period_number, class_room_location_id   
                    from timetable_daily where is_deleted = $isDeleted and school_id = $schoolId 
                    and timetable_id = $timetableId order by start_time asc;";

                    $resultListOfUpcomingLectures = mysqli_query($this->con, $queryListOfUpcomingLectures);
                    while ($row = mysqli_fetch_array($resultListOfUpcomingLectures)) {
                        $timetableDailyId = $row['timetable_daily_id'];
                        $isBreak = $row['is_break'];
                        $isInProcess = $row['is_in_process'];
                        $isOver = $row['is_over'];

                        $startTime = $row['start_time'];
                        $endTime = $row['end_time'];

                        $subjectId = $row['subject_id'];
                        $teacherId = $row['teacher_id'];
                        $lectureNumber = $row['period_number'];

                        $classRoomLocationId = $row['class_room_location_id'];

                        if ($isToday) {
                            if ($isInProcess > 0) {
                                $lectureState = 1;
                            } else {
                                if ($isOver > 0) {
                                    $lectureState = 0;
                                } else {
                                    $lectureState = 2;
                                }
                            }
                        } else {
                            $lectureState = 3;
                        }

                        $startTime = new DateTime($startTime);
                        $startTime = $startTime->format('g i a');

                        $endTime = new DateTime($endTime);
                        $endTime = $endTime->format('g i a');

                        if ($isBreak > 0) {
                            $subjectTitle = "";
                            $subjectAbb = "";
                            $teacherName = "";
                            $teacherHasImage = 0;
                            $teacherImageLink = "";
                            $teacherAbb = "";

                            $sessionCreated = 0;
                            $sessionTitle = "";
                            $chapterSelected = 0;
                            $chapterTitle = "";
                            $chapterPosition = 0;
                            $sessionNumber = 0;
                        } else {
                            $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                            $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                            $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                            $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                            $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                            $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                            $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                            $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                            $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                            $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                            if ($sessionCreated > 0) {
                                $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                                $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                                if ($chapterId != null) {
                                    $chapterSelected = 1;
                                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                                } else {
                                    $chapterSelected = 0;
                                    $chapterTitle = "";
                                    $chapterPosition = "";
                                }
                            } else {
                                $chapterSelected = 0;
                                $sessionTitle = "";
                                $chapterTitle = "";
                                $chapterPosition = 0;
                            }
                        }

                        if ($classRoomLocationId != null) {
                            $classRoomSelected = 1;
                            $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                            $classroomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                            $classRoomTitle = $classRoomTitle . " on " . $classroomFloor . " floor.";
                        } else {
                            $classRoomSelected = 0;
                            $classRoomTitle = "";
                        }

                        array_push($responseListOfUpcomingLectures, array(
                            '1' => $timetableDailyId,

                            '2' => $subjectTitle,
                            '3' => $subjectAbb,

                            '4' => $teacherName,
                            '5' => $teacherAbb,
                            '6' => $teacherHasImage,
                            '7' => $teacherImageLink,

                            '8' => $isBreak,
                            '9' => $startTime,
                            'a' => $endTime,
                            'b' => $lectureNumber,
                            'c' => $lectureState,

                            'd' => $chapterSelected,
                            'e' => $chapterTitle,
                            'f' => $chapterPosition,

                            'g' => $sessionCreated,
                            'h' => $sessionTitle,
                            'i' => $sessionNumber,

                            'j' => $classRoomSelected,
                            'k' => $classRoomTitle,

                            'l' => $divisionName,
                            'm' => $divisionAbb,
                            'n' => $divisionHasImage,
                            'o' => $divisionImageLink
                        ));
                    }
                }
            }

            $holiday = new holiday();
            $isHoliday = $holiday->getSchoolClassHasHolidayFromDate($lectureDate, $schoolClassId, $schoolId);

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolClassHolidayIdFromDate($lectureDate, $schoolClassId, $schoolId);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayFromDate = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayToDate = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayNumberOfDays = $holiday->getNumberOfDaysFromHolidayId($holidayId);

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format('D, jS M');

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format('D, jS M');

                $holidayDescription = "Class has a holiday ' " . $holidayTitle . " ' from " . $holidayFromDate . " till " . $holidayToDate . ".\n A total of " . $holidayNumberOfDays . " days.\n Click the add button to go to this holiday.";
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
            }

            $responseHoliday = array(
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription
            );

            /*if (isset($responseListOfTemplateLectures)
            ) {
                return $responseListOfTemplateLectures;
            } else {
                return false;
            }*/

            if (isset($responseListOfUpcomingLectures) &&
                isset($responseHoliday)
            ) {
                $json = array('lectures' => $responseListOfUpcomingLectures,
                    'holiday' => $responseHoliday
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

    public function listOfUpcomingTeacherTimetable($teacherId, $schoolId, $dayNumber)
    {
        try {
            $isDeleted = 0;
            $todayDate = getTodayDate();
            $timetable = new timetable();
            $subject = new subject();
            $teacher = new teacher();
            $session = new session();
            $classroom = new classroom();
            $chapter = new chapter();
            $division = new division();
            $user = new user();

            if ($dayNumber == 0) {
                $lectureDate = new DateTime($todayDate);
                $lectureDate = $lectureDate->format('Y-m-d H:i:s.u');

                $lectureTomorrowDate = new DateTime($todayDate);
                $lectureTomorrowDate->modify('+ 1 day');
                $lectureTomorrowDate = $lectureTomorrowDate->format('Y-m-d H:i:s.u');

                $isToday = true;
            } else {
                $lectureDate = new DateTime($todayDate);
                $lectureDate->modify('+' . $dayNumber . ' day');
                $lectureDate = $lectureDate->format('Y-m-d H:i:s.u');

                $lectureTomorrowDate = new DateTime($lectureDate);
                $lectureTomorrowDate->modify('+ 1 day');
                $lectureTomorrowDate = $lectureTomorrowDate->format('Y-m-d H:i:s.u');
                $isToday = false;
            }

            $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
            $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
            $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
            $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
            $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
            $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

            $responseListOfUpcomingLectures = array();

            $queryListOfUpcomingLectures = "select timetable_daily_id, is_break, is_in_process,
                is_over, start_time, end_time, subject_id, teacher_id, period_number, class_room_location_id,   
                timetable_id from timetable_daily where is_deleted = $isDeleted and school_id = $schoolId 
                and teacher_id = $teacherId and start_time >= '$lectureDate' and end_time <= '$lectureTomorrowDate' 
                order by start_time asc;";

            $resultListOfUpcomingLectures = mysqli_query($this->con, $queryListOfUpcomingLectures);
            while ($row = mysqli_fetch_array($resultListOfUpcomingLectures)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $timetableId = $row['timetable_id'];

                $isBreak = $row['is_break'];
                $isInProcess = $row['is_in_process'];
                $isOver = $row['is_over'];

                $startTime = $row['start_time'];
                $endTime = $row['end_time'];

                $subjectId = $row['subject_id'];
                $lectureNumber = $row['period_number'];
                $classRoomLocationId = $row['class_room_location_id'];

                $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);

                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);

                if ($isToday) {
                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }
                } else {
                    $lectureState = 3;
                }

                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                if ($isBreak > 0) {
                    $subjectTitle = "";
                    $subjectAbb = "";
                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";

                    $sessionCreated = 0;
                    $sessionTitle = "";
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                    $sessionNumber = 0;
                } else {
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                    $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                    $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                    if ($sessionCreated > 0) {
                        $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                        $chapterId = $session->getSessionCreatedFromSessionId($sessionId);
                        if ($chapterId != null) {
                            $chapterSelected = 1;
                            $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                            $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                        } else {
                            $chapterSelected = 0;
                            $chapterTitle = "";
                            $chapterPosition = "";
                        }
                    } else {
                        $chapterSelected = 0;
                        $sessionTitle = "";
                        $chapterTitle = "";
                        $chapterPosition = 0;
                    }
                }

                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classroomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classroomFloor . " floor.";
                } else {
                    $classRoomSelected = 0;
                    $classRoomTitle = "";
                }

                array_push($responseListOfUpcomingLectures, array(
                    '1' => $timetableDailyId,

                    '2' => $subjectTitle,
                    '3' => $subjectAbb,

                    '4' => $teacherName,
                    '5' => $teacherAbb,
                    '6' => $teacherHasImage,
                    '7' => $teacherImageLink,

                    '8' => $isBreak,
                    '9' => $startTime,
                    'a' => $endTime,
                    'b' => $lectureNumber,
                    'c' => $lectureState,

                    'd' => $chapterSelected,
                    'e' => $chapterTitle,
                    'f' => $chapterPosition,

                    'g' => $sessionCreated,
                    'h' => $sessionTitle,
                    'i' => $sessionNumber,

                    'j' => $classRoomSelected,
                    'k' => $classRoomTitle,

                    'l' => $divisionName,
                    'm' => $divisionAbb,
                    'n' => $divisionHasImage,
                    'o' => $divisionImageLink
                ));
            }

            $holiday = new holiday();
            $isHoliday = $holiday->getUserHasHolidayFromDate($lectureDate, $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($lectureDate, $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayFromDate = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayToDate = $holiday->getHolidayToDateFromHolidayId($holidayId);
                $holidayNumberOfDays = $holiday->getNumberOfDaysFromHolidayId($holidayId);

                $holidayFromDate = new DateTime($holidayFromDate);
                $holidayFromDate = $holidayFromDate->format('D, jS M');

                $holidayToDate = new DateTime($holidayToDate);
                $holidayToDate = $holidayToDate->format('D, jS M');

                $holidayDescription = "Teacher has a holiday ' " . $holidayTitle . " ' from " . $holidayFromDate . " till " . $holidayToDate . ".\n A total of " . $holidayNumberOfDays . " days.\n Click the add button to go to this holiday.";
            } else {
                $isHoliday = 0;
                $holidayId = 0;
                $holidayTitle = "";
                $holidayDescription = "";
            }

            $responseHoliday = array(
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription
            );

            /*if (isset($responseListOfUpcomingLectures)
            ) {
                return $responseListOfUpcomingLectures;
            } else {
                return false;
            }*/

            if (isset($responseListOfUpcomingLectures) &&
                isset($responseHoliday)
            ) {
                $json = array('lectures' => $responseListOfUpcomingLectures,
                    'holiday' => $responseHoliday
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

    public function listOfTemplateSchoolTimetable($schoolId, $dayNumber)
    {
        try {
            $isDeleted = 0;

            $user = new user();
            $subject = new subject();
            $teacher = new teacher();
            $classroom = new classroom();
            $division = new division();

            $responseListOfTemplateLectures = array();
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time,
            period_number, subject_id, teacher_id, class_room_location_id, school_div_id from timetable_template 
            where is_deleted = $isDeleted and school_id = $schoolId 
            and day_number = $dayNumber order by start_time asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $schoolDivId = $row['school_div_id'];
                $timetableTemplateId = $row['timetable_template_id'];
                $isBreak = $row['is_break'];
                $startTime = $row['start_time'];
                $endTime = $row['end_time'];
                $lectureNumber = $row['period_number'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $classRoomLocationId = $row['class_room_location_id'];

                $strStartTime = strtotime($startTime);
                $strEndTime = strtotime($endTime);

                $lectureDuration = $strEndTime - $strStartTime;
                $lectureDuration = $lectureDuration / 60;

                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);

                if ($isBreak > 0) {
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";
                } else {
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                }

                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                } else {
                    $classRoomSelected = 0;
                    $classRoomTitle = "";
                }

                array_push($responseListOfTemplateLectures, array(
                    '1' => $timetableTemplateId,
                    '2' => $subjectTitle,
                    '3' => $subjectAbb,

                    '4' => $teacherName,
                    '5' => $teacherAbb,
                    '6' => $teacherHasImage,
                    '7' => $teacherImageLink,

                    '8' => $divisionName,
                    '9' => $divisionAbb,
                    'a' => $divisionHasImage,
                    'b' => $divisionImageLink,

                    'c' => $isBreak,
                    'd' => $classRoomSelected,
                    'e' => $classRoomTitle,

                    'f' => $startTime,
                    'g' => $endTime,
                    'h' => $lectureNumber,
                    'i' => $lectureDuration
                ));
            }

            if (isset($responseListOfTemplateLectures)
            ) {
                return $responseListOfTemplateLectures;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTemplateDivisionTimetable($schoolDivId, $schoolId, $dayNumber)
    {
        try {
            $isDeleted = 0;

            $user = new user();
            $subject = new subject();
            $teacher = new teacher();
            $classroom = new classroom();
            $division = new division();

            $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
            $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
            $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
            $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);

            $responseListOfTemplateLectures = array();
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time,
            period_number, subject_id, teacher_id, class_room_location_id from timetable_template 
            where is_deleted = $isDeleted and school_id = $schoolId 
            and school_div_id = $schoolDivId and day_number = $dayNumber order by period_number asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $isBreak = $row['is_break'];
                $startTime = $row['start_time'];
                $endTime = $row['end_time'];
                $lectureNumber = $row['period_number'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $classRoomLocationId = $row['class_room_location_id'];

                $strStartTime = strtotime($startTime);
                $strEndTime = strtotime($endTime);

                $lectureDuration = $strEndTime - $strStartTime;
                $lectureDuration = $lectureDuration / 60;

                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                if ($isBreak > 0) {
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $teacherName = "";
                    $teacherHasImage = 0;
                    $teacherImageLink = "";
                    $teacherAbb = "";
                } else {
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                }

                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                } else {
                    $classRoomSelected = 0;
                    $classRoomTitle = "";
                }

                array_push($responseListOfTemplateLectures, array(
                    '1' => $timetableTemplateId,
                    '2' => $subjectTitle,
                    '3' => $subjectAbb,

                    '4' => $teacherName,
                    '5' => $teacherAbb,
                    '6' => $teacherHasImage,
                    '7' => $teacherImageLink,

                    '8' => $divisionName,
                    '9' => $divisionAbb,
                    'a' => $divisionHasImage,
                    'b' => $divisionImageLink,

                    'c' => $isBreak,
                    'd' => $classRoomSelected,
                    'e' => $classRoomTitle,

                    'f' => $startTime,
                    'g' => $endTime,
                    'h' => $lectureNumber,
                    'i' => $lectureDuration
                ));
            }

            if (isset($responseListOfTemplateLectures)
            ) {
                return $responseListOfTemplateLectures;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTemplateClassTimetable($schoolClassId, $schoolId, $dayNumber)
    {
        try {
            $isDeleted = 0;

            $user = new user();
            $subject = new subject();
            $teacher = new teacher();
            $classroom = new classroom();
            $division = new division();

            $responseListOfTemplateLectures = array();
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time,
            period_number, subject_id, teacher_id, class_room_location_id, school_div_id from timetable_template 
            where is_deleted = $isDeleted and school_id = $schoolId 
            and day_number = $dayNumber order by start_time asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $schoolDivId = $row['school_div_id'];
                $currentSchoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
                if ($currentSchoolClassId == $schoolClassId) {
                    $timetableTemplateId = $row['timetable_template_id'];
                    $isBreak = $row['is_break'];
                    $startTime = $row['start_time'];
                    $endTime = $row['end_time'];
                    $lectureNumber = $row['period_number'];
                    $subjectId = $row['subject_id'];
                    $teacherId = $row['teacher_id'];
                    $classRoomLocationId = $row['class_room_location_id'];

                    $strStartTime = strtotime($startTime);
                    $strEndTime = strtotime($endTime);

                    $lectureDuration = $strEndTime - $strStartTime;
                    $lectureDuration = $lectureDuration / 60;

                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);

                    if ($isBreak > 0) {
                        $subjectAbb = "";
                        $subjectTitle = "";

                        $teacherName = "";
                        $teacherHasImage = 0;
                        $teacherImageLink = "";
                        $teacherAbb = "";
                    } else {
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                        $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    }

                    if ($classRoomLocationId != null) {
                        $classRoomSelected = 1;
                        $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                        $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                        $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                    } else {
                        $classRoomSelected = 0;
                        $classRoomTitle = "";
                    }

                    array_push($responseListOfTemplateLectures, array(
                        '1' => $timetableTemplateId,
                        '2' => $subjectTitle,
                        '3' => $subjectAbb,

                        '4' => $teacherName,
                        '5' => $teacherAbb,
                        '6' => $teacherHasImage,
                        '7' => $teacherImageLink,

                        '8' => $divisionName,
                        '9' => $divisionAbb,
                        'a' => $divisionHasImage,
                        'b' => $divisionImageLink,

                        'c' => $isBreak,
                        'd' => $classRoomSelected,
                        'e' => $classRoomTitle,

                        'f' => $startTime,
                        'g' => $endTime,
                        'h' => $lectureNumber,
                        'i' => $lectureDuration
                    ));
                }
            }

            if (isset($responseListOfTemplateLectures)
            ) {
                return $responseListOfTemplateLectures;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTemplateTeacherTimetable($teacherId, $schoolId, $dayNumber)
    {
        try {
            $isDeleted = 0;

            $user = new user();
            $subject = new subject();
            $teacher = new teacher();
            $classroom = new classroom();
            $division = new division();

            $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
            $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
            $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
            $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
            $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
            $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

            $responseListOfTemplateLectures = array();
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time,
            period_number, subject_id, school_div_id, class_room_location_id from timetable_template 
            where is_deleted = $isDeleted and school_id = $schoolId 
            and teacher_id = $teacherId and day_number = $dayNumber order by period_number asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $isBreak = $row['is_break'];
                $startTime = $row['start_time'];
                $endTime = $row['end_time'];
                $lectureNumber = $row['period_number'];
                $subjectId = $row['subject_id'];
                $schoolDivId = $row['school_div_id'];
                $classRoomLocationId = $row['class_room_location_id'];

                $strStartTime = strtotime($startTime);
                $strEndTime = strtotime($endTime);

                $lectureDuration = $strEndTime - $strStartTime;
                $lectureDuration = $lectureDuration / 60;

                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);

                if ($isBreak > 0) {
                    $subjectAbb = "";
                    $subjectTitle = "";
                } else {
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                }

                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                } else {
                    $classRoomSelected = 0;
                    $classRoomTitle = "";
                }

                array_push($responseListOfTemplateLectures, array(
                    '1' => $timetableTemplateId,
                    '2' => $subjectTitle,
                    '3' => $subjectAbb,

                    '4' => $teacherName,
                    '5' => $teacherAbb,
                    '6' => $teacherHasImage,
                    '7' => $teacherImageLink,

                    '8' => $divisionName,
                    '9' => $divisionAbb,
                    'a' => $divisionHasImage,
                    'b' => $divisionImageLink,

                    'c' => $isBreak,
                    'd' => $classRoomSelected,
                    'e' => $classRoomTitle,

                    'f' => $startTime,
                    'g' => $endTime,
                    'h' => $lectureNumber,
                    'i' => $lectureDuration
                ));
            }

            if (isset($responseListOfTemplateLectures)
            ) {
                return $responseListOfTemplateLectures;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function todayTimetableTeacher($userPrimeId, $userAccountId, $userSubAccountType)
    {
        $todayDate = getTodayDate();
        $division = new division();
        $timetable = new timetable();
        $subject = new subject();
        $session = new session();
        $holiday = new holiday();
        $lectureId = 0;
        $hasLectureChat = 0;
        $lectureChatRoom = "";
        $videoLectureStatus = 0;
        $videoLectureQuizStatus = 0;

        $todayDate = new DateTime($todayDate);
        $todayDate = $todayDate->format("Y-m-d H:i:s.u");

        $tomorrow = getTodayDate();
        $tomorrow = new DateTime($tomorrow);
        $tomorrow->modify("+ 1 day");
        $tomorrow = $tomorrow->format("Y-m-d H:i:s.u");

        try {
            $isDeleted = 0;
            $queryListOfTodaysLectures = "select timetable_daily_id, is_in_process, is_break, subject_id,
            is_over from timetable_daily where is_deleted = $isDeleted and teacher_id = $userAccountId 
            and start_time >= '$todayDate' and end_time <= '$tomorrow' order by start_time asc;";
            $resultListOfTodaysLectures = mysqli_query($this->con, $queryListOfTodaysLectures);
            $responseListOfTodaysLectures = array();
            $result = array();

            $periodNumber = 1;
            while ($row = mysqli_fetch_array($resultListOfTodaysLectures)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $lectureIsInProcess = $row['is_in_process'];
                $isBreak = $row['is_break'];
                $lectureIsOver = $row['is_over'];
                $subjectId = $row['subject_id'];

                $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
                $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                } else {
                    $divisionImageLink = "";
                }

                if ($isBreak == 1) {
                    $sessionId = 0;
                    $subjectAbb = "BRK";
                    $subjectTitle = "";
                    $sessionNumber = "";
                } else {
                    $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
                    $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);


                    if ($lectureIsInProcess > 0) {
                        $lectureId = $sessionId;

                        $hasVideoLecture = $session->getHasVideoLectureFromSessionId($sessionId);
                        // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started
                        if($hasVideoLecture > 0){
                            $videoLectureStatus = $session->getVideoLectureStatusFromSessionId($sessionId);
                        }else{
                            $videoLectureStatus = 0;
                            $hasVideoLectureQuiz = $session->getHasVideoLectureQuizFromSessionId($sessionId);
                            // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started, 3 over, view leaderboard
                            if($hasVideoLectureQuiz > 0){
                                $videoLectureQuizStatus = $session->getVideoLectureQuizStatusFromSessionId($sessionId);
                            }else{
                                $videoLectureQuizStatus = 0;
                                $hasLectureChat = $session->getActivateSessionChatFromSessionId($sessionId);
                                if ($hasLectureChat > 0) {
                                    $lectureChatRoom = $session->getSessionChatRoomFromSessionId($sessionId);
                                }
                            }
                        }
                    }
                }

                if ($lectureIsInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($lectureIsOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                $teacherDivisionTag = $divisionName . "'s session number " . $sessionNumber . " of " . $subjectTitle;

                array_push($responseListOfTodaysLectures, array(
                    '1' => $periodNumber,
                    '2' => $sessionId,
                    '3' => $subjectAbb,
                    '4' => $lectureState,
                    '5' => $divisionHasImage,
                    '6' => $divisionImageLink,
                    '7' => $divisionAbb,
                    '9' => $isBreak,
                    'a' => $teacherDivisionTag
                ));
                $periodNumber++;
            }

            $totalNumberOfLectures = $periodNumber - 1;
            $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType);

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($todayDate, $userPrimeId, $userAccountId, $userSubAccountType);
                $holidayTitle = $holiday->getHolidayTitleFromHolidayId($holidayId);
                $holidayDescription = $holiday->getHolidayDescriptionFromHolidayId($holidayId);
                $holidayHasImage = $holiday->getHolidayHasImageFromHolidayId($holidayId);
                $holidayImageLink = $holiday->getHolidayImageLinkFromHolidayId($holidayId);
                $holidayFrom = $holiday->getHolidayFromDateFromHolidayId($holidayId);
                $holidayTo = $holiday->getHolidayToDateFromHolidayId($holidayId);
            } else {
                $isHoliday = 0;
                $holidayTitle = "";
                $holidayDescription = "";
                $holidayHasImage = 0;
                $holidayImageLink = "";
                $holidayFrom = "";
                $holidayTo = "";
            }

            if (isset($responseListOfTodaysLectures)) {
                $result = array(
                    '1' => $totalNumberOfLectures, // number_of_lectures
                    '2' => $isHoliday, // is_a_holiday
                    '3' => $holidayTitle, // holiday_title
                    '4' => $holidayFrom, // holiday_from
                    '5' => $holidayTo, // holiday_to
                    '6' => $holidayDescription, // holiday_description
                    '7' => $holidayHasImage, // holiday_has_image
                    '8' => $holidayImageLink, // holiday_image_link
                    '9' => $hasLectureChat, // has_lecture_chat
                    'a' => $lectureChatRoom, // lecture_chat_room
                    'b' => $lectureId, // lecture_id
                    'c' => $responseListOfTodaysLectures,// t_and_a_timetable_lectures
                    'd' => $videoLectureStatus,
                    'e' => $videoLectureQuizStatus
                );
            }

            return $result;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualTimetableTemplate($timetableTemplateId)
    {
        try {
            $user = new user();
            $division = new division();
            $classes = new classes();
            $subject = new subject();
            $teacher = new teacher();
            $classroom = new classroom();

            $response = array();
            $query = "select timetable_template_id, start_time, end_time, is_break, school_div_id,
            teacher_id, subject_id, class_room_location_id,is_deleted,
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type, date_created,
            date_modified, day_number from timetable_template where timetable_template_id = $timetableTemplateId limit 1;";

            $result = mysqli_query($this->con, $query);
            while ($row = mysqli_fetch_array($result)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $startTime = $row['start_time'];
                $endTime = $row['end_time'];
                $isBreak = $row['is_break'];
                $schoolDivId = $row['school_div_id'];
                $teacherId = $row['teacher_id'];
                $subjectId = $row['subject_id'];
                $classRoomLocationId = $row['class_room_location_id'];
                $isDeleted = $row['is_deleted'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];
                $dayNumber = $row['day_number'];

                $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
                $classAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                $classImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);
                $classHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                $className = $classes->getClassNameFromSchoolClassId($schoolClassId);

                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                } else {
                    $divisionImageLink = "";
                }

                if ($subjectId == null || $isBreak > 0) {
                    $subjectId = 0;
                    $subjectTitle = "";
                    $subjectAbb = "";
                    $subjectImageLink = "";
                    $subjectHasImage = 0;
                } else {
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    if ($subjectHasImage > 0) {
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    } else {
                        $subjectImageLink = "";
                    }
                }

                if ($teacherId == null || $isBreak > 0) {
                    $teacherId = 0;
                    $teacherName = "";
                    $teacherAbb = "";
                    $teacherImageLink = "";
                    $teacherHasImage = 0;
                } else {
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                    $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                    $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                    if ($teacherHasImage > 0) {
                        $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                    } else {
                        $teacherImageLink = "";
                    }
                }

                if ($classRoomLocationId == null) {
                    $classRoomLocationId = 0;
                    $classRoomTitle = "";
                    $classRoomAbb = "";
                    $classRoomImageLink = "";
                    $classRoomHasImage = 0;
                } else {
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    if ($classRoomHasImage > 0) {
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    } else {
                        $classRoomImageLink = "";
                    }
                }

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $startTime = new DateTime($startTime);
                $startTime = $startTime->format("H:i");

                $endTime = new DateTime($endTime);
                $endTime = $endTime->format("H:i");

                $response = array(
                    '1' => $timetableTemplateId,
                    '2' => $startTime,
                    '3' => $endTime,
                    '4' => $isBreak,

                    '5' => $schoolDivId,
                    '6' => $divisionName,
                    '7' => $divisionAbb,
                    '8' => $divisionHasImage,
                    '9' => $divisionImageLink,

                    'a' => $schoolClassId,
                    'b' => $className,
                    'c' => $classAbb,
                    'd' => $classHasImage,
                    'e' => $classImageLink,

                    'f' => $teacherId,
                    'g' => $teacherName,
                    'h' => $teacherAbb,
                    'i' => $teacherHasImage,
                    'j' => $teacherImageLink,

                    'l' => $subjectId,
                    'm' => $subjectTitle,
                    'n' => $subjectAbb,
                    'o' => $subjectHasImage,
                    'p' => $subjectImageLink,

                    'q' => $classRoomLocationId,
                    'r' => $classRoomTitle,
                    's' => $classRoomAbb,
                    't' => $classRoomHasImage,
                    'u' => $classRoomImageLink,

                    'v' => $createdByUserName,
                    'w' => $createdByUserHasImage,
                    'x' => $createdByUserImageLink,
                    'y' => $createdByUserAbb,
                    'z' => $createdByUserSubAccountType,

                    'a1' => $dateCreated,
                    'a2' => $dateModified,
                    'a3' => $isDeleted,
                    'a4' => $dayNumber
                );
            }

            if (isset($response)) {
                return $response;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualTimetableDaily($timetableDailyId)
    {
        try {
            $user = new user();
            $division = new division();
            $classes = new classes();
            $subject = new subject();
            $teacher = new teacher();
            $classroom = new classroom();
            $timetable = new timetable();

            $response = array();
            $query = "select timetable_daily_id, start_time, end_time, is_break, timetable_id,
            teacher_id, subject_id, class_room_location_id,is_deleted,
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type, date_created,
            date_modified, is_in_process, is_over from timetable_daily where timetable_daily_id = $timetableDailyId limit 1;";

            $result = mysqli_query($this->con, $query);
            while ($row = mysqli_fetch_array($result)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $startTime = $row['start_time'];
                $endTime = $row['end_time'];
                $isBreak = $row['is_break'];
                $timetableId = $row['timetable_id'];
                $teacherId = $row['teacher_id'];
                $subjectId = $row['subject_id'];
                $classRoomLocationId = $row['class_room_location_id'];
                $isDeleted = $row['is_deleted'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];
                $isInProcess = $row['is_in_process'];
                $isOver = $row['is_over'];

                $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);

                $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
                $classAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                $classImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);
                $classHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                $className = $classes->getClassNameFromSchoolClassId($schoolClassId);

                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                } else {
                    $divisionImageLink = "";
                }

                if ($subjectId == null || $isBreak > 0) {
                    $subjectId = 0;
                    $subjectTitle = "";
                    $subjectAbb = "";
                    $subjectImageLink = "";
                    $subjectHasImage = 0;
                } else {
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    if ($subjectHasImage > 0) {
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    } else {
                        $subjectImageLink = "";
                    }
                }

                if ($teacherId == null || $isBreak > 0) {
                    $teacherId = 0;
                    $teacherName = "";
                    $teacherAbb = "";
                    $teacherImageLink = "";
                    $teacherHasImage = 0;
                } else {
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                    $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                    $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                    if ($teacherHasImage > 0) {
                        $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                    } else {
                        $teacherImageLink = "";
                    }
                }

                if ($classRoomLocationId == null) {
                    $classRoomLocationId = 0;
                    $classRoomTitle = "";
                    $classRoomAbb = "";
                    $classRoomImageLink = "";
                    $classRoomHasImage = 0;
                } else {
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    if ($classRoomHasImage > 0) {
                        $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    } else {
                        $classRoomImageLink = "";
                    }
                }

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $startTime = new DateTime($startTime);
                $startTime = $startTime->format("H:i");

                $endTime = new DateTime($endTime);
                $endTime = $endTime->format("H:i");

                $response = array(
                    '1' => $timetableDailyId,
                    '2' => $startTime,
                    '3' => $endTime,
                    '4' => $isBreak,

                    '5' => $schoolDivId,
                    '6' => $divisionName,
                    '7' => $divisionAbb,
                    '8' => $divisionHasImage,
                    '9' => $divisionImageLink,

                    'a' => $schoolClassId,
                    'b' => $className,
                    'c' => $classAbb,
                    'd' => $classHasImage,
                    'e' => $classImageLink,

                    'f' => $teacherId,
                    'g' => $teacherName,
                    'h' => $teacherAbb,
                    'i' => $teacherHasImage,
                    'j' => $teacherImageLink,

                    'l' => $subjectId,
                    'm' => $subjectTitle,
                    'n' => $subjectAbb,
                    'o' => $subjectHasImage,
                    'p' => $subjectImageLink,

                    'q' => $classRoomLocationId,
                    'r' => $classRoomTitle,
                    's' => $classRoomAbb,
                    't' => $classRoomHasImage,
                    'u' => $classRoomImageLink,

                    'v' => $createdByUserName,
                    'w' => $createdByUserHasImage,
                    'x' => $createdByUserImageLink,
                    'y' => $createdByUserAbb,
                    'z' => $createdByUserSubAccountType,

                    'a1' => $dateCreated,
                    'a2' => $dateModified,
                    'a3' => $isDeleted,
                    'a4' => $isInProcess,
                    'a5' => $isOver
                );
            }

            if (isset($response)) {
                return $response;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTeacherTemplateTimetable($userAccountId, $schoolId)
    {
        try {
            $isDeleted = 0;
            $subject = new subject();
            $classroom = new classroom();
            $division = new division();

            $response = array();

            $responseListOfDayNumber0Lectures = array();
            $responseListOfDayNumber1Lectures = array();
            $responseListOfDayNumber2Lectures = array();
            $responseListOfDayNumber3Lectures = array();
            $responseListOfDayNumber4Lectures = array();
            $responseListOfDayNumber5Lectures = array();
            $responseListOfDayNumber6Lectures = array();

            /*DayNumber0*/
            $dayNumber = 0;
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time, subject_id,  
            school_div_id, class_room_location_id, period_number from timetable_template where is_deleted = $isDeleted 
            and school_id = $schoolId and teacher_id = $userAccountId and day_number = $dayNumber 
            order by period_number asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $isBreak = $row['is_break'];
                $lectureState = 2;
                $startTime = $row['start_time'];
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $row['end_time'];
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $sessionId = 0;
                $sessionCreated = 0;
                $sessionTitle = "";
                $chapterSelected = 0;
                $chapterTitle = "";
                $chapterPosition = 0;

                if ($isBreak > 0) {
                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $divisionName = "";
                    $divisionHasImage = 0;
                    $divisionImageLink = "";
                    $divisionAbb = "";
                } else {
                    $subjectId = $row['subject_id'];
                    $schoolDivId = $row['school_div_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                }

                $classRoomLocationId = $row['class_room_location_id'];
                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                } else {
                    $classRoomSelected = 0;
                    $classRoomHasImage = 0;
                    $classRoomImageLink = "";
                    $classRoomAbb = "";
                    $classRoomTitle = "";
                }

                array_push($responseListOfDayNumber0Lectures, array(
                    '1' => $timetableTemplateId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $isBreak,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $row['period_number'],
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => 0, // is_today

                    'j' => $sessionCreated,
                    'k' => $sessionId,
                    'l' => $sessionTitle,

                    'm' => $classRoomSelected,
                    'n' => $classRoomTitle,
                    'o' => $classRoomHasImage,
                    'p' => $classRoomImageLink,
                    'q' => $classRoomAbb
                ));
            }

            $isHoliday = 0;
            $holidayId = 0;
            $holidayTitle = "";
            $holidayDescription = "";
            $holidayHasImage = 0;
            $holidayImageLink = "";
            $holidayFrom = "";
            $holidayTo = "";

            array_push($response, array('lectures' => $responseListOfDayNumber0Lectures,
                'header_name' => "Monday",
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayNumber1*/
            $dayNumber = 1;
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time, subject_id,  
            school_div_id, class_room_location_id, period_number from timetable_template where is_deleted = $isDeleted 
            and school_id = $schoolId and teacher_id = $userAccountId and day_number = $dayNumber 
            order by period_number asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $isBreak = $row['is_break'];
                $lectureState = 2;

                $startTime = $row['start_time'];
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $row['end_time'];
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $sessionId = 0;
                $sessionCreated = 0;
                $sessionTitle = "";
                $chapterSelected = 0;
                $chapterTitle = "";
                $chapterPosition = 0;

                if ($isBreak > 0) {
                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $divisionName = "";
                    $divisionHasImage = 0;
                    $divisionImageLink = "";
                    $divisionAbb = "";
                } else {
                    $subjectId = $row['subject_id'];
                    $schoolDivId = $row['school_div_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                }

                $classRoomLocationId = $row['class_room_location_id'];
                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                } else {
                    $classRoomSelected = 0;
                    $classRoomHasImage = 0;
                    $classRoomImageLink = "";
                    $classRoomAbb = "";
                    $classRoomTitle = "";
                }

                array_push($responseListOfDayNumber1Lectures, array(
                    '1' => $timetableTemplateId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $isBreak,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $row['period_number'],
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => 0, // is_today

                    'j' => $sessionCreated,
                    'k' => $sessionId,
                    'l' => $sessionTitle,

                    'm' => $classRoomSelected,
                    'n' => $classRoomTitle,
                    'o' => $classRoomHasImage,
                    'p' => $classRoomImageLink,
                    'q' => $classRoomAbb
                ));
            }

            $isHoliday = 0;
            $holidayId = 0;
            $holidayTitle = "";
            $holidayDescription = "";
            $holidayHasImage = 0;
            $holidayImageLink = "";
            $holidayFrom = "";
            $holidayTo = "";

            array_push($response, array('lectures' => $responseListOfDayNumber1Lectures,
                'header_name' => "Tuesday",
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayNumber2*/
            $dayNumber = 2;
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time, subject_id,  
            school_div_id, class_room_location_id, period_number from timetable_template where is_deleted = $isDeleted 
            and school_id = $schoolId and teacher_id = $userAccountId and day_number = $dayNumber 
            order by period_number asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $isBreak = $row['is_break'];
                $lectureState = 2;

                $startTime = $row['start_time'];
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $row['end_time'];
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $sessionId = 0;
                $sessionCreated = 0;
                $sessionTitle = "";
                $chapterSelected = 0;
                $chapterTitle = "";
                $chapterPosition = 0;

                if ($isBreak > 0) {
                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $divisionName = "";
                    $divisionHasImage = 0;
                    $divisionImageLink = "";
                    $divisionAbb = "";
                } else {
                    $subjectId = $row['subject_id'];
                    $schoolDivId = $row['school_div_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                }

                $classRoomLocationId = $row['class_room_location_id'];
                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                } else {
                    $classRoomSelected = 0;
                    $classRoomHasImage = 0;
                    $classRoomImageLink = "";
                    $classRoomAbb = "";
                    $classRoomTitle = "";
                }

                array_push($responseListOfDayNumber2Lectures, array(
                    '1' => $timetableTemplateId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $isBreak,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $row['period_number'],
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => 0, // is_today

                    'j' => $sessionCreated,
                    'k' => $sessionId,
                    'l' => $sessionTitle,

                    'm' => $classRoomSelected,
                    'n' => $classRoomTitle,
                    'o' => $classRoomHasImage,
                    'p' => $classRoomImageLink,
                    'q' => $classRoomAbb
                ));
            }

            $isHoliday = 0;
            $holidayId = 0;
            $holidayTitle = "";
            $holidayDescription = "";
            $holidayHasImage = 0;
            $holidayImageLink = "";
            $holidayFrom = "";
            $holidayTo = "";

            array_push($response, array('lectures' => $responseListOfDayNumber2Lectures,
                'header_name' => "Wednesday",
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayNumber3*/
            $dayNumber = 3;
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time, subject_id,  
            school_div_id, class_room_location_id, period_number from timetable_template where is_deleted = $isDeleted 
            and school_id = $schoolId and teacher_id = $userAccountId and day_number = $dayNumber 
            order by period_number asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $isBreak = $row['is_break'];
                $lectureState = 2;

                $startTime = $row['start_time'];
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $row['end_time'];
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $sessionId = 0;
                $sessionCreated = 0;
                $sessionTitle = "";
                $chapterSelected = 0;
                $chapterTitle = "";
                $chapterPosition = 0;

                if ($isBreak > 0) {
                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $divisionName = "";
                    $divisionHasImage = 0;
                    $divisionImageLink = "";
                    $divisionAbb = "";
                } else {
                    $subjectId = $row['subject_id'];
                    $schoolDivId = $row['school_div_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                }

                $classRoomLocationId = $row['class_room_location_id'];
                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                } else {
                    $classRoomSelected = 0;
                    $classRoomHasImage = 0;
                    $classRoomImageLink = "";
                    $classRoomAbb = "";
                    $classRoomTitle = "";
                }

                array_push($responseListOfDayNumber3Lectures, array(
                    '1' => $timetableTemplateId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $isBreak,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $row['period_number'],
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => 0, // is_today

                    'j' => $sessionCreated,
                    'k' => $sessionId,
                    'l' => $sessionTitle,

                    'm' => $classRoomSelected,
                    'n' => $classRoomTitle,
                    'o' => $classRoomHasImage,
                    'p' => $classRoomImageLink,
                    'q' => $classRoomAbb
                ));
            }

            $isHoliday = 0;
            $holidayId = 0;
            $holidayTitle = "";
            $holidayDescription = "";
            $holidayHasImage = 0;
            $holidayImageLink = "";
            $holidayFrom = "";
            $holidayTo = "";

            array_push($response, array('lectures' => $responseListOfDayNumber3Lectures,
                'header_name' => "Thursday",
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayNumber4*/
            $dayNumber = 4;
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time, subject_id,  
            school_div_id, class_room_location_id, period_number from timetable_template where is_deleted = $isDeleted 
            and school_id = $schoolId and teacher_id = $userAccountId and day_number = $dayNumber 
            order by period_number asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $isBreak = $row['is_break'];
                $lectureState = 2;

                $startTime = $row['start_time'];
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $row['end_time'];
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $sessionId = 0;
                $sessionCreated = 0;
                $sessionTitle = "";
                $chapterSelected = 0;
                $chapterTitle = "";
                $chapterPosition = 0;

                if ($isBreak > 0) {
                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $divisionName = "";
                    $divisionHasImage = 0;
                    $divisionImageLink = "";
                    $divisionAbb = "";
                } else {
                    $subjectId = $row['subject_id'];
                    $schoolDivId = $row['school_div_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                }

                $classRoomLocationId = $row['class_room_location_id'];
                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                } else {
                    $classRoomSelected = 0;
                    $classRoomHasImage = 0;
                    $classRoomImageLink = "";
                    $classRoomAbb = "";
                    $classRoomTitle = "";
                }

                array_push($responseListOfDayNumber4Lectures, array(
                    '1' => $timetableTemplateId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $isBreak,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $row['period_number'],
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => 0, // is_today

                    'j' => $sessionCreated,
                    'k' => $sessionId,
                    'l' => $sessionTitle,

                    'm' => $classRoomSelected,
                    'n' => $classRoomTitle,
                    'o' => $classRoomHasImage,
                    'p' => $classRoomImageLink,
                    'q' => $classRoomAbb
                ));
            }

            $isHoliday = 0;
            $holidayId = 0;
            $holidayTitle = "";
            $holidayDescription = "";
            $holidayHasImage = 0;
            $holidayImageLink = "";
            $holidayFrom = "";
            $holidayTo = "";

            array_push($response, array('lectures' => $responseListOfDayNumber4Lectures,
                'header_name' => "Friday",
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayNumber5*/
            $dayNumber = 5;
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time, subject_id,  
            school_div_id, class_room_location_id, period_number from timetable_template where is_deleted = $isDeleted 
            and school_id = $schoolId and teacher_id = $userAccountId and day_number = $dayNumber 
            order by period_number asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $isBreak = $row['is_break'];
                $lectureState = 2;

                $startTime = $row['start_time'];
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $row['end_time'];
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $sessionId = 0;
                $sessionCreated = 0;
                $sessionTitle = "";
                $chapterSelected = 0;
                $chapterTitle = "";
                $chapterPosition = 0;

                if ($isBreak > 0) {
                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $divisionName = "";
                    $divisionHasImage = 0;
                    $divisionImageLink = "";
                    $divisionAbb = "";
                } else {
                    $subjectId = $row['subject_id'];
                    $schoolDivId = $row['school_div_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                }

                $classRoomLocationId = $row['class_room_location_id'];
                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                } else {
                    $classRoomSelected = 0;
                    $classRoomHasImage = 0;
                    $classRoomImageLink = "";
                    $classRoomAbb = "";
                    $classRoomTitle = "";
                }

                array_push($responseListOfDayNumber5Lectures, array(
                    '1' => $timetableTemplateId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $isBreak,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $row['period_number'],
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => 0, // is_today

                    'j' => $sessionCreated,
                    'k' => $sessionId,
                    'l' => $sessionTitle,

                    'm' => $classRoomSelected,
                    'n' => $classRoomTitle,
                    'o' => $classRoomHasImage,
                    'p' => $classRoomImageLink,
                    'q' => $classRoomAbb
                ));
            }

            $isHoliday = 0;
            $holidayId = 0;
            $holidayTitle = "";
            $holidayDescription = "";
            $holidayHasImage = 0;
            $holidayImageLink = "";
            $holidayFrom = "";
            $holidayTo = "";

            array_push($response, array('lectures' => $responseListOfDayNumber5Lectures,
                'header_name' => "Saturday",
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            /*DayNumber6*/
            $dayNumber = 6;
            $queryListOfTemplateLectures = "select timetable_template_id, is_break, start_time, end_time, subject_id,  
            school_div_id, class_room_location_id, period_number from timetable_template where is_deleted = $isDeleted 
            and school_id = $schoolId and teacher_id = $userAccountId and day_number = $dayNumber 
            order by period_number asc;";
            $resultListOfTemplateLectures = mysqli_query($this->con, $queryListOfTemplateLectures);

            while ($row = mysqli_fetch_array($resultListOfTemplateLectures)) {
                $timetableTemplateId = $row['timetable_template_id'];
                $isBreak = $row['is_break'];
                $lectureState = 2;

                $startTime = $row['start_time'];
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $row['end_time'];
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $sessionId = 0;
                $sessionCreated = 0;
                $sessionTitle = "";
                $chapterSelected = 0;
                $chapterTitle = "";
                $chapterPosition = 0;

                if ($isBreak > 0) {
                    $subjectHasImage = 0;
                    $subjectImageLink = "";
                    $subjectAbb = "";
                    $subjectTitle = "";

                    $divisionName = "";
                    $divisionHasImage = 0;
                    $divisionImageLink = "";
                    $divisionAbb = "";
                } else {
                    $subjectId = $row['subject_id'];
                    $schoolDivId = $row['school_div_id'];
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                }

                $classRoomLocationId = $row['class_room_location_id'];
                if ($classRoomLocationId != null) {
                    $classRoomSelected = 1;
                    $classRoomHasImage = $classroom->getClassroomHasImageFromClassroomId($classRoomLocationId);
                    $classRoomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classRoomLocationId);
                    $classRoomAbb = $classroom->getClassroomAbbFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classroom->getClassroomTitleFromClassroomId($classRoomLocationId);
                    $classRoomFloor = $classroom->getFloorFromClassroomId($classRoomLocationId);
                    $classRoomTitle = $classRoomTitle . " on " . $classRoomFloor . " floor";
                } else {
                    $classRoomSelected = 0;
                    $classRoomHasImage = 0;
                    $classRoomImageLink = "";
                    $classRoomAbb = "";
                    $classRoomTitle = "";
                }

                array_push($responseListOfDayNumber6Lectures, array(
                    '1' => $timetableTemplateId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $isBreak,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $row['period_number'],
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => 0, // is_today

                    'j' => $sessionCreated,
                    'k' => $sessionId,
                    'l' => $sessionTitle,

                    'm' => $classRoomSelected,
                    'n' => $classRoomTitle,
                    'o' => $classRoomHasImage,
                    'p' => $classRoomImageLink,
                    'q' => $classRoomAbb
                ));
            }

            $isHoliday = 0;
            $holidayId = 0;
            $holidayTitle = "";
            $holidayDescription = "";
            $holidayHasImage = 0;
            $holidayImageLink = "";
            $holidayFrom = "";
            $holidayTo = "";

            array_push($response, array('lectures' => $responseListOfDayNumber6Lectures,
                'header_name' => "Sunday",
                '1' => $isHoliday,
                '2' => $holidayId,
                '3' => $holidayTitle,
                '4' => $holidayDescription,
                '5' => $holidayHasImage,
                '6' => $holidayImageLink,
                '7' => $holidayFrom,
                '8' => $holidayTo
            ));

            if (isset($response)
            ) {
                return $response;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTotalNumberOfLecturesTodayFromSchoolId($schoolId)
    {
        try {
            $todayDate = getTodayDate();
            $tomorrowDate = $todayDate;

            $tomorrowDate = new DateTime($tomorrowDate);
            $tomorrowDate->modify('+1 day');
            $tomorrowDate = $tomorrowDate->format('Y-m-d H:i:s.u');

            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');


            $iterator = 0;
            $queryListOfTimetable = "select timetable_daily_id from timetable_daily where school_id = $schoolId and 
            is_deleted = 0 and start_time >= '$todayDate' and end_time < '$tomorrowDate' and is_break = 0;";
            $resultListOfTimetable = mysqli_query($this->con, $queryListOfTimetable);
            while ($row = mysqli_fetch_array($resultListOfTimetable)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLiveNumberOfLecturesTodayFromSchoolId($schoolId)
    {
        try {
            $todayDate = getTodayDate();
            $tomorrowDate = $todayDate;

            $tomorrowDate = new DateTime($tomorrowDate);
            $tomorrowDate->modify('+1 day');
            $tomorrowDate = $tomorrowDate->format('Y-m-d H:i:s.u');

            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $iterator = 0;
            $queryListOfTimetable = "select timetable_daily_id from timetable_daily where school_id = $schoolId and 
            is_deleted = 0 and is_in_process = 1 and is_break = 0 and start_time >= '$todayDate' and end_time < '$tomorrowDate';";
            $resultListOfTimetable = mysqli_query($this->con, $queryListOfTimetable);
            while ($row = mysqli_fetch_array($resultListOfTimetable)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPendingNumberOfLecturesTodayFromSchoolId($schoolId)
    {
        try {
            $todayDate = getTodayDate();
            $tomorrowDate = $todayDate;

            $tomorrowDate = new DateTime($tomorrowDate);
            $tomorrowDate->modify('+1 day');
            $tomorrowDate = $tomorrowDate->format('Y-m-d H:i:s.u');

            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('Y-m-d H:i:s.u');

            $iterator = 0;
            $queryListOfTimetable = "select timetable_daily_id from timetable_daily where school_id = $schoolId and 
            is_deleted = 0 and is_in_process = 0 and is_over = 0 and is_break = 0  and start_time >= '$todayDate' 
            and end_time < '$tomorrowDate';";
            $resultListOfTimetable = mysqli_query($this->con, $queryListOfTimetable);
            while ($row = mysqli_fetch_array($resultListOfTimetable)) {
                $iterator++;
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

