<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class examCoach
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'user.php';
        require_once 'student.php';
        require_once 'classes.php';
        require_once 'exam.php';
        require_once 'subscription.php';
        require_once 'exam.php';
        require_once 'subject.php';
        require_once 'guardian.php';
        require_once 'notifications.php';
        require_once 'teacher.php';
        require_once 'general.php';
        require_once 'division.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createNotificationExamCoach($examId, $schoolId, $title, $notificationDate, $notificationTime,
                                                $notificationExceptional, $notificationHigh, $notificationAboveAverage,
                                                $notificationAverage, $notificationBelowAverage, $notificationLow,
                                                $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO exam_coach_notification (exam_id, school_id, notification_days_left,notification_title,notification_time,
                            notification_sent,notification_exceptional,notification_high,notification_above_average,notification_average,
                            notification_below_average,notification_low,is_deleted,
                            created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,
                            date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $notificationDateTime = new DateTime($notificationDate. ' ' . $notificationTime);
            $notificationDateTime = $notificationDateTime->format("Y-m-d H:i:s.u");

            $dateCreated = getServerTimeComplete();
            $date1 = new DateTime($dateCreated);
            $date2 = new DateTime($notificationDateTime);
            $notificationDaysLeft = $date2->diff($date1)->format('%a');


            $notificationSent = 0;
            $isDeleted = 0;

            $stmt->bind_param("iiississssssiiisss", $examId, $schoolId, $notificationDaysLeft, $title, $notificationDateTime,
                $notificationSent, $notificationExceptional, $notificationHigh, $notificationAboveAverage, $notificationAverage,
                $notificationBelowAverage, $notificationLow, $isDeleted,
                $userPrimeId, $userAccountId, $userSubAccountType,
                $dateCreated, $dateCreated);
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

    public function updateNotificationExamCoach($examCoachNotificationId, $isDeleted, $title, $notificationDate,
                                                $notificationTime, $notificationExceptional, $notificationHigh,
                                                $notificationAboveAverage, $notificationAverage,
                                                $notificationBelowAverage, $notificationLow,
                                                $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->getNotificationSentFromExamCoachNotificationId($examCoachNotificationId) > 0) {
                return false;
            } else {
                $stmt = $this->con->prepare("UPDATE exam_coach_notification SET is_deleted = ?,notification_title = ?,notification_time = ?,notification_exceptional = ?,
                    notification_high = ?,notification_above_average = ?,notification_average = ?,
                    notification_below_average = ?,notification_low = ?,created_by_user_prime_id = ?,
                    created_by_user_account_id = ?,created_by_user_sub_account_type = ?, date_modified = ?, notification_days_left = ?  
                    WHERE exam_coach_notification.exam_coach_notification_id = ?;");

                $notificationDateFormatted = new DateTime($notificationDate);
                $notificationTimeFormatted = new DateTime($notificationTime);

                $notificationDateTime = new DateTime($notificationDateFormatted->format('Y-m-d') . ' ' . $notificationTimeFormatted->format('H:i:s'));
                $dateCreated = getServerTimeComplete();
                $date1 = new DateTime($dateCreated);
                $date2 = new DateTime($notificationDateTime);
                $notificationDaysLeft = $date2->diff($date1)->format('%a');
                $notificationDateTime = $notificationDateTime->format("Y-m-d H:i:s.u");

                $stmt->bind_param("issssssssiissii", $isDeleted, $title, $notificationDateTime, $notificationExceptional, $notificationHigh,
                    $notificationAboveAverage, $notificationAverage, $notificationBelowAverage, $notificationLow,
                    $userPrimeId, $userAccountId, $userSubAccountType, $notificationDaysLeft, $examCoachNotificationId);
                if ($stmt->execute()) {
                    $stmt->close();
                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfNotificationsExamCoach($examId, $isDeleted)
    {
        try {
            $queryListOfExamCoachNotifications = "select * from exam_coach_notification where is_deleted = $isDeleted and 
            exam_id = $examId;";
            $resultListOfExamCoachNotifications = mysqli_query($this->con, $queryListOfExamCoachNotifications);
            $responseListOfExamCoachNotifications = array();
            while ($row = mysqli_fetch_array($resultListOfExamCoachNotifications)) {
                $notificationTitle = $row['notification_title'];
                $notificationDaysLeft = $row['notification_days_left'];
                $notificationTime = $row['notification_time'];
                $notificationSent = $row['notification_sent'];
                $notificationExceptional = $row['notification_exceptional'];
                $notificationHigh = $row['notification_high'];
                $notificationAboveAverage = $row['notification_above_average'];
                $notificationAverage = $row['notification_average'];
                $notificationBelowAverage = $row['notification_below_average'];
                $notificationLow = $row['notification_low'];

                array_push($responseListOfExamCoachNotifications, array(
                    'notification_title' => $notificationTitle,
                    'notification_days_left' => $notificationDaysLeft,
                    'notification_time' => $notificationTime,
                    'notification_sent' => $notificationSent,
                    'notification_exceptional' => $notificationExceptional,
                    'notification_high' => $notificationHigh,
                    'notification_above_average' => $notificationAboveAverage,
                    'notification_average' => $notificationAverage,
                    'notification_below_average' => $notificationBelowAverage,
                    'notification_low' => $notificationLow
                ));
            }
            return $responseListOfExamCoachNotifications;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentListExamCoach($examId)
    {
        try {
            $student = new student();
            $exam = new exam();
            $examCoach = new examCoach();

            $subjectId = $exam->getSubjectIdFromExamId($examId);

            $isDeleted = 0;
            $queryListOfStudentListExamCoach = "select student_id from exam_results where 
            exam_id = $examId and is_deleted = $isDeleted;";
            $resultListOfStudentListExamCoach = mysqli_query($this->con, $queryListOfStudentListExamCoach);
            $responseListOfStudentListExamCoach = array();
            while ($row = mysqli_fetch_array($resultListOfStudentListExamCoach)) {
                $studentId = $row['student_id'];
                $studentIsDeleted = $student->getIsDeletedFromStudentId($studentId);
                if ($studentIsDeleted > 0) {
                    /* Do nothing */
                } else {
                    $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($subjectId);
                    $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                    $studentUserName = $student->getStudentNameFromStudentId($studentId);
                    $studentUserHasImage = $student->getStudentHasImageFromStudentId($studentId);
                    if ($studentUserHasImage > 0) {
                        $studentUserImageLink = $student->getStudentHasImageFromStudentId($studentId);
                        $studentUserAbb = "";
                    } else {
                        $studentUserAbb = $student->getStudentAbbFromStudentId($studentId);
                        $studentUserImageLink = "";
                    }

                    $studentLevel = $this->getStudentLevelFromStudentIdAndSubjectId($studentId, $subjectId);
                    $studentAverage = $this->getStudentAverageFromStudentIdAndSubjectId($studentId, $subjectId);

                    $evaluateStudentId = $examCoach->getEvaluateStudentIdFromStudentIdAndSubjectId($studentId, $subjectId);
                    $autoSet = $examCoach->getAutoSetFromEvaluateStudentId($evaluateStudentId);

                    array_push($responseListOfStudentListExamCoach, array(
                        '1' => $evaluateStudentId,
                        '2' => $studentRollNumber,
                        '3' => $studentUserSubAccountType,
                        '4' => $studentUserName,
                        '5' => $studentUserAbb,
                        '6' => $studentUserHasImage,
                        '7' => $studentUserImageLink,
                        '8' => $studentLevel,
                        '9' => $studentAverage,
                        'a' => $autoSet
                    ));
                }
            }
            return $responseListOfStudentListExamCoach;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function evaluateStudentExamCoach($evaluateStudentId, $studentLevel)
    {
        try {
            $autoSet = 0;
            $stmt = $this->con->prepare("UPDATE evaluate_student SET student_level = ?, date_modified = ?, auto_set = ?  
                    WHERE evaluate_student.evaluate_student_id = ?;");
            $dateCreated = getServerTimeComplete();
            $stmt->bind_param("isii", $studentLevel, $dateCreated, $autoSet, $evaluateStudentId);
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

    public function initializeStudentSubjectEvaluation($setDaysLeft)
    {
        $subscription = new subscription();
        $student = new student();
        $isDeleted = 0;
        $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
        $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
        while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
            $schoolId = $row['school_id'];
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
                $queryListOfStudentSubjects = "select subject_id, student_id from subject_students where is_deleted = $isDeleted and 
                school_id = $schoolId;";
                $resultListOfStudentSubjects = mysqli_query($this->con, $queryListOfStudentSubjects);
                while ($row = mysqli_fetch_array($resultListOfStudentSubjects)) {
                    $subjectId = $row['subject_id'];
                    $studentId = $row['student_id'];
                    $studentIsDeleted = $student->getIsDeletedFromStudentId($studentId);
                    if ($studentIsDeleted > 0) {
                        /* Do nothing */
                    } else {
                        if ($this->checkIfStudentSubjectExistsInEvaluateStudent($studentId, $subjectId)) {
                            /* Do nothing */
                        } else {
                            $this->createEvaluateStudentEntry($studentId, $subjectId);
                        }
                    }
                }

                if ($setDaysLeft) {
                    $notificationSent = 0;
                    $daysLeft = 0;
                    $queryListOfExamCoachNotifications = "select notification_days_left, exam_coach_notification_id from exam_coach_notification
                    where is_deleted = $isDeleted and school_id = $schoolId and notification_sent = $notificationSent and notification_days_left > $daysLeft;";
                    $resultListOfExamCoachNotifications = mysqli_query($this->con, $queryListOfExamCoachNotifications);
                    while ($row = mysqli_fetch_array($resultListOfExamCoachNotifications)) {
                        $notificationDaysLeft = $row['notification_days_left'];
                        $examCoachNotificationId = $row['exam_coach_notification_id'];
                        $notificationDaysLeft = $notificationDaysLeft - 1;
                        $this->setNotificationDaysLeftFromExamCoachNotificationId($notificationDaysLeft, $examCoachNotificationId);
                    }
                }
            }
        }
    }

    public function notificationManagerExamCoach()
    {
        $user = new user();
        $subscription = new subscription();
        $exam = new exam();
        $subject = new subject();
        $student = new student();
        $timeRightNow = getServerTimeComplete();
        $isDeleted = 0;
        $notificationSent = 0;
        $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
        $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
        while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
            $schoolId = $row['school_id'];
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
                $queryListOfExamCoachNotifications = "select exam_coach_notification_id, notification_title, exam_id,
                created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type from exam_coach_notification 
                where is_deleted = $isDeleted and school_id = $schoolId and notification_sent = $notificationSent 
                and notification_time <= '$timeRightNow';";
                $resultListOfExamCoachNotifications = mysqli_query($this->con, $queryListOfExamCoachNotifications);
                while ($row = mysqli_fetch_array($resultListOfExamCoachNotifications)) {
                    $examCoachNotificationId = $row['exam_coach_notification_id'];
                    $notificationTitle = $row['notification_title'];
                    $examId = $row['exam_id'];

                    $createdByUserPrimeId = $row['created_by_user_prime_id'];
                    $createdByUserAccountId = $row['created_by_user_account_id'];
                    $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                    $examTitle = $exam->getTitleFromExamId($examId);
                    $subjectId = $exam->getSubjectIdFromExamId($examId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $examDaysLeft = $exam->getDaysLeftFromExamId($examId);

                    $senderName = $user->getOfficialUserFirstName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType) . " " . $user->getOfficialUserLastName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $senderHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    if ($senderHasImage > 0) {
                        $senderImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    } else {
                        $senderImageLink = "";
                    }

                    if ($exam->getIsDeletedFromExamId($examId) > 0) {
                        /* Do nothing */
                    } else {
                        $notificationSent = 1;
                        if ($this->setNotificationSentFromExamCoachNotificationId($notificationSent, $examCoachNotificationId)) {
                            $queryListOfExamStudents = "select student_id from exam_results where is_deleted = $isDeleted and 
                            school_id = $schoolId and exam_id = $examId;";
                            $resultListOfExamStudents = mysqli_query($this->con, $queryListOfExamStudents);
                            while ($row = mysqli_fetch_array($resultListOfExamStudents)) {
                                $studentId = $row['student_id'];
                                if ($student->getIsDeletedFromStudentId($studentId) > 0) {
                                    /* Do nothing */
                                } else {
                                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                                    $studentUserSubAccountType = $student->getStudentUserSubAccountTypeFromStudentId($studentId);

                                    $studentLevel = $this->getStudentLevelFromStudentIdAndSubjectId($studentId, $subjectId);
                                    $examCoachMessage = $this->getNotificationMessageFromStudentLevelAndExamCoachNotificationId($studentLevel, $examCoachNotificationId);

                                    $this->sendStudentAndGuardiansExamCoachNotification($schoolId, $examTitle, $examDaysLeft, $subjectTitle, $examCoachMessage,
                                        $notificationTitle, $senderName, $senderHasImage, $senderImageLink,
                                        $studentUserPrimeId, $studentId, $studentUserSubAccountType);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private function createEvaluateStudentEntry($studentId, $subjectId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO evaluate_student (student_id,subject_id,auto_set,
                            student_level,student_average,date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $studentLevel = 2;
            $autoSet = 1;
            $studentAverage = 0;
            $stmt->bind_param("iiiiiss", $studentId, $subjectId, $autoSet,
                $studentLevel, $studentAverage, $dateCreated, $dateCreated);
            if ($stmt->execute()) {
                $stmt->close();
            } else {
                $stmt->close();
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNotificationSentFromExamCoachNotificationId($examCoachNotificationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT notification_sent FROM exam_coach_notification WHERE exam_coach_notification_id = ?;");
            $stmt->bind_param("i", $examCoachNotificationId);
            if ($stmt->execute()) {
                $stmt->bind_result($notificationSent);
                $stmt->fetch();
                $stmt->close();
                return $notificationSent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfStudentSubjectExistsInEvaluateStudent($studentId, $subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT evaluate_student_id FROM evaluate_student 
            WHERE student_id = ? AND subject_id = ?;");
            $stmt->bind_param("ii", $studentId, $subjectId);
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

    private function setNotificationSentFromExamCoachNotificationId($notificationSent, $examCoachNotificationId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE exam_coach_notification SET notification_sent = ?, date_modified = ? 
            WHERE exam_coach_notification.exam_coach_notification_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $notificationSent, $dateModified, $examCoachNotificationId);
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

    private function getStudentLevelFromStudentIdAndSubjectId($studentId, $subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_level FROM evaluate_student WHERE student_id = ? AND subject_id = ?;");
            $stmt->bind_param("ii", $studentId, $subjectId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentLevel);
                $stmt->fetch();
                $stmt->close();
                return $studentLevel;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNotificationMessageFromStudentLevelAndExamCoachNotificationId($studentLevel, $examCoachNotificationId)
    {
        $notificationMessage = "";
        switch ($studentLevel) {
            case 0: {
                $notificationMessage = $this->getNotificationLowFromExamCoachNotificationId($examCoachNotificationId);
            }
                return $notificationMessage;

            case 1: {
                $notificationMessage = $this->getNotificationBelowAverageFromExamCoachNotificationId($examCoachNotificationId);
            }
                return $notificationMessage;

            case 2: {
                $notificationMessage = $this->getNotificationAverageFromExamCoachNotificationId($examCoachNotificationId);
            }
                return $notificationMessage;

            case 3: {
                $notificationMessage = $this->getNotificationAboveAverageFromExamCoachNotificationId($examCoachNotificationId);
            }
                return $notificationMessage;

            case 4: {
                $notificationMessage = $this->getNotificationHighFromExamCoachNotificationId($examCoachNotificationId);
            }
                return $notificationMessage;

            case 5: {
                $notificationMessage = $this->getNotificationExceptionalFromExamCoachNotificationId($examCoachNotificationId);
            }
                return $notificationMessage;

            default: {

            }
                return $notificationMessage;
        }
    }

    public function getStudentAverageFromStudentIdAndSubjectId($studentId, $subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_average FROM evaluate_student WHERE student_id = ? AND subject_id = ?;");
            $stmt->bind_param("ii", $studentId, $subjectId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentAverage);
                $stmt->fetch();
                $stmt->close();
                return $studentAverage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setNotificationDaysLeftFromExamCoachNotificationId($notificationDaysLeft, $examCoachNotificationId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE exam_coach_notification SET notification_days_left = ?, date_modified = ? 
            WHERE exam_coach_notification.exam_coach_notification_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $notificationDaysLeft, $dateModified, $examCoachNotificationId);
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

    private function getNotificationLowFromExamCoachNotificationId($examCoachNotificationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT notification_low FROM exam_coach_notification WHERE exam_coach_notification_id = ?;");
            $stmt->bind_param("i", $examCoachNotificationId);
            if ($stmt->execute()) {
                $stmt->bind_result($notificationLow);
                $stmt->fetch();
                $stmt->close();
                return $notificationLow;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNotificationBelowAverageFromExamCoachNotificationId($examCoachNotificationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT notification_below_average FROM exam_coach_notification WHERE exam_coach_notification_id = ?;");
            $stmt->bind_param("i", $examCoachNotificationId);
            if ($stmt->execute()) {
                $stmt->bind_result($notificationBelowAverage);
                $stmt->fetch();
                $stmt->close();
                return $notificationBelowAverage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNotificationAverageFromExamCoachNotificationId($examCoachNotificationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT notification_average FROM exam_coach_notification WHERE exam_coach_notification_id = ?;");
            $stmt->bind_param("i", $examCoachNotificationId);
            if ($stmt->execute()) {
                $stmt->bind_result($notificationAverage);
                $stmt->fetch();
                $stmt->close();
                return $notificationAverage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNotificationAboveAverageFromExamCoachNotificationId($examCoachNotificationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT notification_above_average FROM exam_coach_notification WHERE exam_coach_notification_id = ?;");
            $stmt->bind_param("i", $examCoachNotificationId);
            if ($stmt->execute()) {
                $stmt->bind_result($notificationAboveAverage);
                $stmt->fetch();
                $stmt->close();
                return $notificationAboveAverage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNotificationHighFromExamCoachNotificationId($examCoachNotificationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT notification_high FROM exam_coach_notification WHERE exam_coach_notification_id = ?;");
            $stmt->bind_param("i", $examCoachNotificationId);
            if ($stmt->execute()) {
                $stmt->bind_result($notificationHigh);
                $stmt->fetch();
                $stmt->close();
                return $notificationHigh;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNotificationExceptionalFromExamCoachNotificationId($examCoachNotificationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT notification_exceptional FROM exam_coach_notification WHERE exam_coach_notification_id = ?;");
            $stmt->bind_param("i", $examCoachNotificationId);
            if ($stmt->execute()) {
                $stmt->bind_result($notificationExceptional);
                $stmt->fetch();
                $stmt->close();
                return $notificationExceptional;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function sendStudentAndGuardiansExamCoachNotification($schoolId, $examTitle, $examDaysLeft, $subjectTitle, $examCoachMessage,
                                                                  $notificationTitle, $senderName, $senderHasImage, $senderImageLink,
                                                                  $studentUserPrimeId, $studentId, $studentUserSubAccountType)
    {
        /* SMS SENT */
        $user = new user();
        $school = new school();
        $student = new student();
        $guardian = new guardian();
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $userId = $user->getUserIdFromPrimeId($studentUserPrimeId);
        $studentName = $student->getStudentNameFromStudentId($studentId);
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Exc";
        $sendSms = true;
        $contentTitle = "Exam coach notification - " . $examTitle;
        $smsText = $contentTitle . " \n" . "Days left - " . $examDaysLeft .
            " \n" . "Title - " . $notificationTitle .
            " \n" . "Subject - " . $subjectTitle .
            " \n" . "Advice - " . $examCoachMessage .
            " \n" . "For - " . $studentName .
            " \n" . "Sent by - " . $senderName;
        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $typeId = "exam_coach_notification";
        $lines = array();

        $lines[0] = $contentTitle;
        $lines[1] = "Title - " . $notificationTitle;
        $lines[2] = "Subject - " . $subjectTitle;
        $lines[3] = "Advice - " . $examCoachMessage;
        $lines[4] = "Sent by - " . $senderName;

        $groupTag = "exam_coach";
        $notificationType = 3; // inbox-style

        if ($senderHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconImageLink = $senderImageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconImageLink = "";
        }


        $bigText = "";
        $imageLink = "";
        $contentText = $contentTitle . " Advice - " . $examCoachMessage;

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
            $userId, $studentUserPrimeId, $studentId, $studentUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

        /* Guardian */
        $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
        $contentTitle = "Exam coach notification - " . $examTitle . " For - " . $studentName;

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

    public function getEvaluateStudentIdFromStudentIdAndSubjectId($studentId, $subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT evaluate_student_id FROM evaluate_student WHERE student_id = ? AND subject_id = ?;");
            $stmt->bind_param("ii", $studentId, $subjectId);
            if ($stmt->execute()) {
                $stmt->bind_result($evaluateStudentId);
                $stmt->fetch();
                $stmt->close();
                return $evaluateStudentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setStudentAverageFromEvaluateStudentId($newStudentAverage, $evaluateStudentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE evaluate_student SET student_average = ?, date_modified = ? 
            WHERE evaluate_student.evaluate_student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $newStudentAverage, $dateModified, $evaluateStudentId);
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


    public function calculateStudentLevelFromStudentAverage($newStudentAverage)
    {
        if ($newStudentAverage > 95) {
            return 5;
        } else if ($newStudentAverage > 85) {
            return 4;
        } else if ($newStudentAverage > 70) {
            return 3;
        } else if ($newStudentAverage > 50) {
            return 2;
        } else if ($newStudentAverage > 40) {
            return 1;
        } else {
            return 0;
        }
    }

    public function getStudentLevelInWordsFromStudentLevel($currentStudentLevel)
    {
        switch ($currentStudentLevel) {
            case 0: {
            }
                return "Low";

            case 1: {
            }
                return "Below Average";

            case 2: {
            }
                return "Average";

            case 3: {
            }
                return "Above Average";

            case 4: {
            }
                return "High";

            case 5: {
            }
                return "Exceptional";

            default: {
            }
                return "Average";
        }
    }

    public function getAutoSetFromEvaluateStudentId($evaluateStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT auto_set FROM evaluate_student WHERE evaluate_student_id = ?;");
            $stmt->bind_param("i", $evaluateStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($autoSet);
                $stmt->fetch();
                $stmt->close();
                return $autoSet;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentLevelFromEvaluateStudentId($evaluateStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_level FROM evaluate_student WHERE evaluate_student_id = ?;");
            $stmt->bind_param("i", $evaluateStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentLevel);
                $stmt->fetch();
                $stmt->close();
                return $studentLevel;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setStudentLevelFromEvaluateStudentId($newStudentLevel, $evaluateStudentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE evaluate_student SET student_level = ?, date_modified = ? 
            WHERE evaluate_student.evaluate_student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $newStudentLevel, $dateModified, $evaluateStudentId);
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

    public function listOfStudentReceivedExamCoachNotifications($studentId)
    {
        /*
         Today
         Previous
        */

        $exam = new exam();
        $subject = new subject();
        $division = new division();
        $teacher = new teacher();
        $student = new student();
        $general = new general();
        $examCoach = new examCoach();

        $todayDate = getTodayDate();

        $isDeleted = 0;
        $examConducted = 0;
        $notificationSent = 1;

        $schoolDivId = $student->getSchoolDivIdFromStudentId($studentId);

        try {
            $queryListOfExams = "select exam_id, subject_id from exam where is_deleted = $isDeleted and 
            exam_conducted = $examConducted and school_div_id = $schoolDivId order by exam_start_time asc;";
            $resultListOfExams = mysqli_query($this->con, $queryListOfExams);
            while ($row = mysqli_fetch_array($resultListOfExams)) {
                $examId = $row['exam_id'];
                $subjectId = $row['subject_id'];

                if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                    $queryListOfExamCoachNotifications = "select exam_coach_notification_id, notification_title,
                    notification_time from exam_coach_notification where is_deleted = $isDeleted and 
                    exam_id = $examId and notification_sent = $notificationSent order by notification_time desc;";
                    $resultListOfExamCoachNotifications = mysqli_query($this->con, $queryListOfExamCoachNotifications);
                    $responseListOfExamCoachNotifications = array();
                    while ($row = mysqli_fetch_array($resultListOfExamCoachNotifications)) {
                        $examCoachNotificationId = $row['exam_coach_notification_id'];
                        $notificationTitle = $row['notification_title'];
                        $notificationTime = $row['notification_time'];

                        $notificationStartTime = strtotime($notificationTime);

                        $examTitle = $exam->getTitleFromExamId($examId);
                        $examAbb = $exam->getExamAbbFromExamId($examId);
                        $examHasImage = $exam->getExamHasImageFromExamId($examId);
                        if ($examHasImage > 0) {
                            $examImageLink = $exam->getExamImageLinkFromExamId($examId);
                        } else {
                            $examImageLink = "";
                        }

                        $subjectId = $exam->getSubjectIdFromExamId($examId);
                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $schoolDivId = $exam->getSchoolDivIdFromExamId($examId);
                        $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                        $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                        $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                        if ($divisionHasImage > 0) {
                            $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                        } else {
                            $divisionImageLink = "";
                        }

                        $teacherId = $exam->getTeacherIdFromExamId($examId);
                        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                        $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                        $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                        if ($teacherHasImage > 0) {
                            $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                        } else {
                            $teacherImageLink = "";
                        }

                        $examStartTime = $exam->getExamStartTimeFromExamId($examId);

                        $d1 = new DateTime($examStartTime);
                        $d2 = new DateTime($notificationTime);

                        $diff = $d2->diff($d1);
                        $daysBeforeExam = $diff->days;

                        $notificationDate = new DateTime($notificationTime);
                        $notificationDate = $notificationDate->format('D, jS M');

                        $notificationTime = new DateTime($notificationTime);
                        $notificationTime = $notificationTime->format('g i a');


                        $d1 = new DateTime($todayDate);
                        $d2 = new DateTime($notificationDate);

                        $diff = $d2->diff($d1);
                        $diff = $diff->days;

                        if ($diff == 0) {
                            $notificationState = 1;
                        } else {
                            if ($notificationSent > 0) {
                                $notificationState = 2;
                            } else {
                                $notificationState = 0;
                            }
                        }

                        $studentLevel = $examCoach->getStudentLevelFromStudentIdAndSubjectId($studentId, $subjectId);
                        $notificationMessage = $examCoach->getNotificationMessageFromStudentLevelAndExamCoachNotificationId($studentLevel, $examCoachNotificationId);
                        $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                        array_push($responseListOfExamCoachNotifications, array(
                            '1' => $examCoachNotificationId,
                            '2' => $notificationTitle,
                            '3' => $examTitle,
                            '4' => $examAbb,
                            '5' => $examHasImage,
                            '6' => $examImageLink,
                            '7' => $subjectTitle,
                            '8' => $divisionName,
                            '9' => $divisionAbb,
                            'a' => $divisionHasImage,
                            'b' => $divisionImageLink,
                            'c' => $teacherName,
                            'd' => $teacherAbb,
                            'e' => $teacherHasImage,
                            'f' => $teacherImageLink,
                            'g' => $daysBeforeExam,
                            'h' => $notificationDate,
                            'i' => $notificationTime,
                            'j' => $notificationState,
                            'k' => $notificationStartTime,
                            'l' => $notificationMessage,
                            'm' => $subjectAbb
                        ));
                    }
                }
            }

            if (isset($responseListOfExamCoachNotifications)) {
                $responseListOfExamCoachNotifications = $general->valSortDes($responseListOfExamCoachNotifications, 'k');
                return $responseListOfExamCoachNotifications;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfReceivedExamCoachNotificationsOfExam($examId, $studentId)
    {
        /*
         Today
         Previous
        */

        $exam = new exam();
        $subject = new subject();
        $division = new division();
        $teacher = new teacher();
        $examCoach = new examCoach();
        $general = new general();

        $todayDate = getTodayDate();

        $isDeleted = 0;
        $notificationSent = 1;

        try {
            $queryListOfExamCoachNotifications = "select exam_coach_notification_id, notification_title,
            notification_time from exam_coach_notification where is_deleted = $isDeleted and 
            exam_id = $examId and notification_sent = $notificationSent order by notification_time desc;";
            $resultListOfExamCoachNotifications = mysqli_query($this->con, $queryListOfExamCoachNotifications);
            $responseListOfExamCoachNotifications = array();
            while ($row = mysqli_fetch_array($resultListOfExamCoachNotifications)) {
                $examCoachNotificationId = $row['exam_coach_notification_id'];
                $notificationTitle = $row['notification_title'];
                $notificationTime = $row['notification_time'];

                $notificationStartTime = strtotime($notificationTime);

                $examTitle = $exam->getTitleFromExamId($examId);
                $examAbb = $exam->getExamAbbFromExamId($examId);
                $examHasImage = $exam->getExamHasImageFromExamId($examId);
                if ($examHasImage > 0) {
                    $examImageLink = $exam->getExamImageLinkFromExamId($examId);
                } else {
                    $examImageLink = "";
                }

                $subjectId = $exam->getSubjectIdFromExamId($examId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivId = $exam->getSchoolDivIdFromExamId($examId);
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                } else {
                    $divisionImageLink = "";
                }

                $teacherId = $exam->getTeacherIdFromExamId($examId);
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                if ($teacherHasImage > 0) {
                    $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                } else {
                    $teacherImageLink = "";
                }

                $examStartTime = $exam->getExamStartTimeFromExamId($examId);

                $d1 = new DateTime($examStartTime);
                $d2 = new DateTime($notificationTime);

                $diff = $d2->diff($d1);
                $daysBeforeExam = $diff->days;

                $notificationDate = new DateTime($notificationTime);
                $notificationDate = $notificationDate->format('D, jS M');

                $notificationTime = new DateTime($notificationTime);
                $notificationTime = $notificationTime->format('g i a');


                $d1 = new DateTime($todayDate);
                $d2 = new DateTime($notificationDate);

                $diff = $d2->diff($d1);
                $diff = $diff->days;

                if ($diff == 0) {
                    $notificationState = 1;
                } else {
                    if ($notificationSent > 0) {
                        $notificationState = 2;
                    } else {
                        $notificationState = 0;
                    }
                }

                $studentLevel = $examCoach->getStudentLevelFromStudentIdAndSubjectId($studentId, $subjectId);
                $notificationMessage = $examCoach->getNotificationMessageFromStudentLevelAndExamCoachNotificationId($studentLevel, $examCoachNotificationId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                array_push($responseListOfExamCoachNotifications, array(
                    '1' => $examCoachNotificationId,
                    '2' => $notificationTitle,
                    '3' => $examTitle,
                    '4' => $examAbb,
                    '5' => $examHasImage,
                    '6' => $examImageLink,
                    '7' => $subjectTitle,
                    '8' => $divisionName,
                    '9' => $divisionAbb,
                    'a' => $divisionHasImage,
                    'b' => $divisionImageLink,
                    'c' => $teacherName,
                    'd' => $teacherAbb,
                    'e' => $teacherHasImage,
                    'f' => $teacherImageLink,
                    'g' => $daysBeforeExam,
                    'h' => $notificationDate,
                    'i' => $notificationTime,
                    'j' => $notificationState,
                    'k' => $notificationStartTime,
                    'l' => $notificationMessage,
                    'm' => $subjectAbb
                ));
            }

            if (isset($responseListOfExamCoachNotifications)) {
                $responseListOfExamCoachNotifications = $general->valSortDes($responseListOfExamCoachNotifications, 'k');
                return $responseListOfExamCoachNotifications;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTeacherExamCoachNotifications($userAccountId)
    {
        /*
         Today
         Upcoming
         Previous
        */

        $exam = new exam();
        $subject = new subject();
        $division = new division();
        $teacher = new teacher();
        $todayDate = getTodayDate();

        $isDeleted = 0;
        try {
            $queryListOfExamCoachNotifications = "select exam_coach_notification_id ,exam_id, notification_title,
            notification_time, notification_sent from exam_coach_notification where is_deleted = $isDeleted and 
            created_by_user_account_id = $userAccountId order by notification_time desc;";
            $resultListOfExamCoachNotifications = mysqli_query($this->con, $queryListOfExamCoachNotifications);
            $responseListOfExamCoachNotifications = array();
            while ($row = mysqli_fetch_array($resultListOfExamCoachNotifications)) {
                $examId = $row['exam_id'];
                $examCoachNotificationId = $row['exam_coach_notification_id'];
                $notificationTitle = $row['notification_title'];
                $notificationTime = $row['notification_time'];
                $notificationSent = $row['notification_sent'];

                $examTitle = $exam->getTitleFromExamId($examId);
                $examAbb = $exam->getExamAbbFromExamId($examId);
                $examHasImage = $exam->getExamHasImageFromExamId($examId);
                if ($examHasImage > 0) {
                    $examImageLink = $exam->getExamImageLinkFromExamId($examId);
                } else {
                    $examImageLink = "";
                }

                $subjectId = $exam->getSubjectIdFromExamId($examId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivId = $exam->getSchoolDivIdFromExamId($examId);
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                } else {
                    $divisionImageLink = "";
                }

                $teacherId = $exam->getTeacherIdFromExamId($examId);
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                if ($teacherHasImage > 0) {
                    $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                } else {
                    $teacherImageLink = "";
                }

                $examStartTime = $exam->getExamStartTimeFromExamId($examId);

                $d1 = new DateTime($examStartTime);
                $d2 = new DateTime($notificationTime);

                $diff = $d2->diff($d1);
                $daysBeforeExam = $diff->days;

                $notificationDate = new DateTime($notificationTime);
                $notificationDate = $notificationDate->format('D, jS M');

                $notificationTime = new DateTime($notificationTime);
                $notificationTime = $notificationTime->format('g i a');


                $d1 = new DateTime($todayDate);
                $d2 = new DateTime($notificationDate);

                $diff = $d2->diff($d1);
                $diff = $diff->days;

                if ($diff == 0) {
                    $notificationState = 1;
                } else {
                    if ($notificationSent > 0) {
                        $notificationState = 2;
                    } else {
                        $notificationState = 0;
                    }
                }

                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                array_push($responseListOfExamCoachNotifications, array(
                    '1' => $examCoachNotificationId,
                    '2' => $notificationTitle,
                    '3' => $examTitle,
                    '4' => $examAbb,
                    '5' => $examHasImage,
                    '6' => $examImageLink,
                    '7' => $subjectTitle,
                    '8' => $divisionName,
                    '9' => $divisionAbb,
                    'a' => $divisionHasImage,
                    'b' => $divisionImageLink,
                    'c' => $teacherName,
                    'd' => $teacherAbb,
                    'e' => $teacherHasImage,
                    'f' => $teacherImageLink,
                    'g' => $daysBeforeExam,
                    'h' => $notificationDate,
                    'i' => $notificationTime,
                    'j' => $notificationState,
                    'l' => "",
                    'm' => $subjectAbb
                ));
            }

            if (isset($responseListOfExamCoachNotifications)) {
                return $responseListOfExamCoachNotifications;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfExamCoachNotificationsOfExam($examId)
    {
        /*
         Today
         Upcoming
         Previous
        */

        $exam = new exam();
        $subject = new subject();
        $division = new division();
        $teacher = new teacher();
        $todayDate = getTodayDate();

        $isDeleted = 0;
        try {
            $queryListOfExamCoachNotifications = "select exam_coach_notification_id, notification_title,
            notification_time, notification_sent from exam_coach_notification where is_deleted = $isDeleted and 
            exam_id = $examId order by notification_time desc;";
            $resultListOfExamCoachNotifications = mysqli_query($this->con, $queryListOfExamCoachNotifications);
            $responseListOfExamCoachNotifications = array();
            while ($row = mysqli_fetch_array($resultListOfExamCoachNotifications)) {
                $examCoachNotificationId = $row['exam_coach_notification_id'];
                $notificationTitle = $row['notification_title'];
                $notificationTime = $row['notification_time'];
                $notificationSent = $row['notification_sent'];

                $examTitle = $exam->getTitleFromExamId($examId);
                $examAbb = $exam->getExamAbbFromExamId($examId);
                $examHasImage = $exam->getExamHasImageFromExamId($examId);
                if ($examHasImage > 0) {
                    $examImageLink = $exam->getExamImageLinkFromExamId($examId);
                } else {
                    $examImageLink = "";
                }

                $subjectId = $exam->getSubjectIdFromExamId($examId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivId = $exam->getSchoolDivIdFromExamId($examId);
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                } else {
                    $divisionImageLink = "";
                }

                $teacherId = $exam->getTeacherIdFromExamId($examId);
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                if ($teacherHasImage > 0) {
                    $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                } else {
                    $teacherImageLink = "";
                }

                $examStartTime = $exam->getExamStartTimeFromExamId($examId);

                $d1 = new DateTime($examStartTime);
                $d2 = new DateTime($notificationTime);

                $diff = $d2->diff($d1);
                $daysBeforeExam = $diff->days;

                $notificationDate = new DateTime($notificationTime);
                $notificationDate = $notificationDate->format('D, jS M');

                $notificationTime = new DateTime($notificationTime);
                $notificationTime = $notificationTime->format('g i a');


                $d1 = new DateTime($todayDate);
                $d2 = new DateTime($notificationDate);

                $diff = $d2->diff($d1);
                $diff = $diff->days;

                if ($diff == 0) {
                    $notificationState = 1;
                } else {
                    if ($notificationSent > 0) {
                        $notificationState = 2;
                    } else {
                        $notificationState = 0;
                    }
                }

                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                array_push($responseListOfExamCoachNotifications, array(
                    '1' => $examCoachNotificationId,
                    '2' => $notificationTitle,
                    '3' => $examTitle,
                    '4' => $examAbb,
                    '5' => $examHasImage,
                    '6' => $examImageLink,
                    '7' => $subjectTitle,
                    '8' => $divisionName,
                    '9' => $divisionAbb,
                    'a' => $divisionHasImage,
                    'b' => $divisionImageLink,
                    'c' => $teacherName,
                    'd' => $teacherAbb,
                    'e' => $teacherHasImage,
                    'f' => $teacherImageLink,
                    'g' => $daysBeforeExam,
                    'h' => $notificationDate,
                    'i' => $notificationTime,
                    'j' => $notificationState,
                    'l' => "",
                    'm' => $subjectAbb
                ));
            }

            if (isset($responseListOfExamCoachNotifications)) {
                return $responseListOfExamCoachNotifications;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllSchoolExamCoachNotifications($schoolId)
    {
        /*
         0 - Upcoming
         1 - Today
         2 - Previous
        */

        $exam = new exam();
        $subject = new subject();
        $division = new division();
        $teacher = new teacher();
        $todayDate = getTodayDate();

        $isDeleted = 0;
        try {
            $queryListOfExamCoachNotifications = "select exam_coach_notification_id,exam_id,notification_title,
            notification_time,notification_sent from exam_coach_notification where is_deleted = $isDeleted and 
            school_id = $schoolId order by notification_time desc;";
            $resultListOfExamCoachNotifications = mysqli_query($this->con, $queryListOfExamCoachNotifications);
            $responseListOfExamCoachNotifications = array();
            while ($row = mysqli_fetch_array($resultListOfExamCoachNotifications)) {
                $examId = $row['exam_id'];
                $examCoachNotificationId = $row['exam_coach_notification_id'];
                $notificationTitle = $row['notification_title'];
                $notificationTime = $row['notification_time'];
                $notificationSent = $row['notification_sent'];

                $examTitle = $exam->getTitleFromExamId($examId);
                $examAbb = $exam->getExamAbbFromExamId($examId);
                $examHasImage = $exam->getExamHasImageFromExamId($examId);
                if ($examHasImage > 0) {
                    $examImageLink = $exam->getExamImageLinkFromExamId($examId);
                } else {
                    $examImageLink = "";
                }

                $subjectId = $exam->getSubjectIdFromExamId($examId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivId = $exam->getSchoolDivIdFromExamId($examId);
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                } else {
                    $divisionImageLink = "";
                }

                $teacherId = $exam->getTeacherIdFromExamId($examId);
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                if ($teacherHasImage > 0) {
                    $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                } else {
                    $teacherImageLink = "";
                }

                $examStartTime = $exam->getExamStartTimeFromExamId($examId);

                $d1 = new DateTime($examStartTime);
                $d2 = new DateTime($notificationTime);

                $diff = $d2->diff($d1);
                $daysBeforeExam = $diff->days;

                $notificationDate = new DateTime($notificationTime);
                $notificationDate = $notificationDate->format('D, jS M');

                $notificationTime = new DateTime($notificationTime);
                $notificationTime = $notificationTime->format('g i a');


                $d1 = new DateTime($todayDate);
                $d2 = new DateTime($notificationDate);

                $diff = $d2->diff($d1);
                $diff = $diff->days;

                if ($diff == 0) {
                    $notificationState = 1;
                } else {
                    if ($notificationSent > 0) {
                        $notificationState = 2;
                    } else {
                        $notificationState = 0;
                    }
                }

                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                array_push($responseListOfExamCoachNotifications, array(
                    '1' => $examCoachNotificationId,
                    '2' => $notificationTitle,
                    '3' => $examTitle,
                    '4' => $examAbb,
                    '5' => $examHasImage,
                    '6' => $examImageLink,
                    '7' => $subjectTitle,
                    '8' => $divisionName,
                    '9' => $divisionAbb,
                    'a' => $divisionHasImage,
                    'b' => $divisionImageLink,
                    'c' => $teacherName,
                    'd' => $teacherAbb,
                    'e' => $teacherHasImage,
                    'f' => $teacherImageLink,
                    'g' => $daysBeforeExam,
                    'h' => $notificationDate,
                    'i' => $notificationTime,
                    'j' => $notificationState,
                    'l' => "",
                    'm' => $subjectAbb
                ));
            }

            if (isset($responseListOfExamCoachNotifications)) {
                return $responseListOfExamCoachNotifications;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getOverallStudentLevelFromStudentId($studentId)
    {
        try {
            $subject = new subject();

            $average = 0;
            $iterator = 0;

            $queryListOfExamResultStudents = "SELECT subject_id,student_average FROM evaluate_student where student_id = $studentId order by date_created;";
            $resultListOfExamResultStudents = mysqli_query($this->con, $queryListOfExamResultStudents);

            while ($row = mysqli_fetch_array($resultListOfExamResultStudents)) {
                $subjectId = $row['subject_id'];
                $studentAverage = $row['student_average'];
                if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                    $average = $studentAverage + $average;
                    $iterator++;
                }
            }

            $average = round($average / $iterator);
            return $average;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function individualExamCoachNotification($examCoachNotificationId, $userPrimeId,
                                                    $userAccountId, $userSubAccountType)
    {
        try {
            $queryIndividualAssignment = "select exam_id, notification_title,
            notification_time, notification_sent, notification_exceptional, notification_high, notification_above_average,
            notification_average, notification_below_average, notification_low,is_deleted,
            created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created, date_modified
            from exam_coach_notification where exam_coach_notification_id = $examCoachNotificationId limit 1;";
            $responseIndividualAssignment = array();
            $user = new user();
            $exam = new exam();

            $resultIndividualAssignment = mysqli_query($this->con, $queryIndividualAssignment);
            while ($row = mysqli_fetch_array($resultIndividualAssignment)) {
                $examId = $row['exam_id'];
                $notificationTitle = $row['notification_title'];
                $notificationTime = $row['notification_time'];
                $notificationSent = $row['notification_sent'];

                $notificationExceptional = $row['notification_exceptional'];
                $notificationHigh = $row['notification_high'];
                $notificationAboveAverage = $row['notification_above_average'];
                $notificationAverage = $row['notification_average'];
                $notificationBelowAverage = $row['notification_below_average'];
                $notificationLow = $row['notification_low'];
                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                $examTitle = $exam->getTitleFromExamId($examId);
                $examAbb = $exam->getExamAbbFromExamId($examId);
                $examHasImage = $exam->getExamHasImageFromExamId($examId);
                if ($examHasImage > 0) {
                    $examImageLink = $exam->getExamImageLinkFromExamId($examId);
                } else {
                    $examImageLink = "";
                }

                $examStartTime = $exam->getExamStartTimeFromExamId($examId);

                $d1 = new DateTime($examStartTime);
                $d2 = new DateTime($notificationTime);

                $diff = $d2->diff($d1);
                $daysBeforeExam = $diff->days;

                $notificationDate = new DateTime($notificationTime);
                $notificationDate = $notificationDate->format('D, jS M');

                $notificationTime = new DateTime($notificationTime);
                $notificationTime = $notificationTime->format('g i a');

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $isCreator = 0;

                if ($createdByUserPrimeId == $userPrimeId) {
                    if ($createdByUserAccountId == $userAccountId) {
                        if ($createdByUserSubAccountType == $userSubAccountType) {
                            $isCreator = 1;
                        }
                    }
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $responseIndividualAssignment = array(
                    '1' => $examId,
                    '2' => $notificationTitle,
                    '3' => $notificationSent,

                    '4' => $notificationExceptional,
                    '5' => $notificationHigh,
                    '6' => $notificationAboveAverage,
                    '7' => $notificationAverage,
                    '8' => $notificationBelowAverage,
                    '9' => $notificationLow,

                    'a' => $isDeleted,

                    'b' => $examTitle,
                    'c' => $examAbb,
                    'd' => $examHasImage,
                    'e' => $examImageLink,
                    'f' => $daysBeforeExam,

                    'g' => $notificationDate,
                    'h' => $notificationTime,

                    'i' => $createdByUserName,
                    'j' => $createdByUserHasImage,
                    'k' => $createdByUserImageLink,
                    'l' => $createdByUserAbb,
                    'm' => $createdByUserSubAccountType,

                    'n' => $dateCreated,
                    'o' => $dateModified,
                    'p' => $isCreator
                );
            }

            if (isset($responseIndividualAssignment)) {
                return $responseIndividualAssignment;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentListExamCoachSchoolDivTeacher($schoolDivTeacherId)
    {
        try {
            $teacher = new teacher();
            $examCoach = new examCoach();

            $subjectId = $teacher->getSubjectIdFromSchoolDivTeacherId($schoolDivTeacherId);
            $schoolDivId = $teacher->getSchoolDivIdFromSchoolDivTeacherId($schoolDivTeacherId);

            $isDeleted = 0;
            $queryListOfStudentListExamCoach = "select student_id,roll_number,user_sub_account_type,
            student_first_name,student_last_name,student_abb,student_has_image,student_image_link 
            from prime_students where school_div_id = $schoolDivId and is_deleted = $isDeleted;";

            $resultListOfStudentListExamCoach = mysqli_query($this->con, $queryListOfStudentListExamCoach);
            $responseListOfStudentListExamCoach = array();
            while ($row = mysqli_fetch_array($resultListOfStudentListExamCoach)) {
                $studentId = $row['student_id'];
                $studentUserSubAccountType = $row['user_sub_account_type'];
                $studentRollNumber = $row['roll_number'];
                $studentUserName = $row['student_first_name'] . " " . $row['student_last_name'];
                $studentUserHasImage = $row['student_has_image'];
                if ($studentUserHasImage > 0) {
                    $studentUserImageLink = $row['student_image_link'];
                    $studentUserAbb = "";
                } else {
                    $studentUserAbb = $row['student_abb'];
                    $studentUserImageLink = "";
                }

                $studentLevel = $this->getStudentLevelFromStudentIdAndSubjectId($studentId, $subjectId);
                $studentAverage = $this->getStudentAverageFromStudentIdAndSubjectId($studentId, $subjectId);

                $evaluateStudentId = $examCoach->getEvaluateStudentIdFromStudentIdAndSubjectId($studentId, $subjectId);
                $autoSet = $examCoach->getAutoSetFromEvaluateStudentId($evaluateStudentId);

                array_push($responseListOfStudentListExamCoach, array(
                    '1' => $evaluateStudentId,
                    '2' => $studentRollNumber,
                    '3' => $studentUserSubAccountType,
                    '4' => $studentUserName,
                    '5' => $studentUserAbb,
                    '6' => $studentUserHasImage,
                    '7' => $studentUserImageLink,
                    '8' => $studentLevel,
                    '9' => $studentAverage,
                    'a' => $autoSet
                ));
            }

            if (isset($responseListOfStudentListExamCoach)) {
                return $responseListOfStudentListExamCoach;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentSubjectEvaluations($studentId)
    {
        try {
            $subject = new subject();
            $student = new student();
            $classes = new classes();
            $examCoach = new examCoach();

            $studentFirstName = $student->getStudentFirstNameFromStudentId($studentId);
            $schoolClassId = $student->getClassIdFromStudentId($studentId);
            $courseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);

            $schoolDivId = $student->getSchoolDivIdFromStudentId($studentId);

            $responseStudentSubjectList = array();

            $isDeleted = 0;
            $queryStudentSubjectList = "select subject_id, subject_title
            from subjects where course_year_id = $courseYearId 
            and is_deleted = $isDeleted order by subject_title asc;";
            $resultStudentSubjectList = mysqli_query($this->con, $queryStudentSubjectList);
            while ($row = mysqli_fetch_array($resultStudentSubjectList)) {
                $subjectId = $row['subject_id'];
                if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                    $subjectTitle = $row['subject_title'];

                    $studentSubjectId = $subject->getSubjectStudentIdFromSubjectIdAndStudentId($subjectId,$studentId);

                    $studentLevel = $examCoach->getStudentLevelFromStudentIdAndSubjectId($studentId, $subjectId);
                    $studentAverage = $examCoach->getStudentAverageFromStudentIdAndSubjectId($studentId, $subjectId);

                    if($subject->checkIfStudentGoalIdExistsNonDeletedInStudentGoalsFromStudentSubjectId($studentSubjectId)){
                        $studentGoalId = $subject->getStudentGoalIdFromStudentSubjectId($studentSubjectId);
                        $predicted = $subject->getPredictedFromStudentGoalId($studentGoalId);
                        $target =  $subject->getTargetFromStudentGoalId($studentGoalId);

                        if($target > 0){
                            $goalsSet = 1;
                        }else{
                            $goalsSet = 0;
                        }
                    }else{
                        $goalsSet = 0;
                        $studentGoalId = 0;
                        $predicted = 0;
                        $target = 0;
                    }

                    /*Class*/
                    $numberOfStudentsInSubjectClass = 0;
                    $numberOfStudentsInSubjectClassExceptional = 0;
                    $numberOfStudentsInSubjectClassHigh = 0;
                    $numberOfStudentsInSubjectClassAboveAverage = 0;
                    $numberOfStudentsInSubjectClassAverage = 0;
                    $numberOfStudentsInSubjectClassBelowAverage = 0;
                    $numberOfStudentsInSubjectClassLow = 0;

                    $queryClassStudents = "select student_id from prime_students where school_class_id = $schoolClassId 
                    and is_deleted = $isDeleted;";
                    $resultClassStudents = mysqli_query($this->con, $queryClassStudents);
                    while ($row = mysqli_fetch_array($resultClassStudents)) {
                        $tempStudentId = $row['student_id'];
                        if ($subject->studentHasTheSubject($subjectId, $tempStudentId)) {
                            $numberOfStudentsInSubjectClass++;
                            $tempStudentLevel = $examCoach->getStudentLevelFromStudentIdAndSubjectId($tempStudentId, $subjectId);
                            switch ($tempStudentLevel) {
                                case 0: {
                                    $numberOfStudentsInSubjectClassLow++;
                                }break;

                                case 1: {
                                    $numberOfStudentsInSubjectClassBelowAverage++;
                                }break;

                                case 2: {
                                    $numberOfStudentsInSubjectClassAverage++;
                                }break;

                                case 3: {
                                    $numberOfStudentsInSubjectClassAboveAverage++;
                                }break;

                                case 4: {
                                    $numberOfStudentsInSubjectClassHigh++;
                                }break;

                                case 5: {
                                    $numberOfStudentsInSubjectClassExceptional++;
                                }break;
                            }
                        }
                    }

                    if($numberOfStudentsInSubjectClassExceptional > 0 &&
                        $numberOfStudentsInSubjectClass > 0){
                        $classExceptionalPercentage = round($numberOfStudentsInSubjectClassExceptional/$numberOfStudentsInSubjectClass)*100;
                    }else{
                        $classExceptionalPercentage = 0;
                    }

                    if($numberOfStudentsInSubjectClassHigh > 0 &&
                        $numberOfStudentsInSubjectClass > 0){
                        $classHighPercentage = round($numberOfStudentsInSubjectClassHigh/$numberOfStudentsInSubjectClass)*100;
                    }else{
                        $classHighPercentage = 0;
                    }
                    
                    if($numberOfStudentsInSubjectClassAboveAverage > 0 &&
                        $numberOfStudentsInSubjectClass > 0){
                        $classAboveAveragePercentage = round($numberOfStudentsInSubjectClassAboveAverage/$numberOfStudentsInSubjectClass)*100;
                    }else{
                        $classAboveAveragePercentage = 0;
                    }
                    
                    if($numberOfStudentsInSubjectClassAverage > 0 &&
                        $numberOfStudentsInSubjectClass > 0){
                        $classAveragePercentage = round($numberOfStudentsInSubjectClassAverage/$numberOfStudentsInSubjectClass)*100;
                    }else{
                        $classAveragePercentage = 0;
                    }
                    
                    if($numberOfStudentsInSubjectClassBelowAverage > 0 &&
                        $numberOfStudentsInSubjectClass > 0){
                        $classBelowAveragePercentage = round($numberOfStudentsInSubjectClassBelowAverage/$numberOfStudentsInSubjectClass)*100;
                    }else{
                        $classBelowAveragePercentage = 0;
                    }
                    
                    if($numberOfStudentsInSubjectClassLow > 0 &&
                        $numberOfStudentsInSubjectClass > 0){
                        $classLowPercentage = round($numberOfStudentsInSubjectClassLow/$numberOfStudentsInSubjectClass)*100;
                    }else{
                        $classLowPercentage = 0;
                    }
                    
                    /*Division*/
                    $numberOfStudentsInSubjectDivision = 0;
                    $numberOfStudentsInSubjectDivisionExceptional = 0;
                    $numberOfStudentsInSubjectDivisionHigh = 0;
                    $numberOfStudentsInSubjectDivisionAboveAverage = 0;
                    $numberOfStudentsInSubjectDivisionAverage = 0;
                    $numberOfStudentsInSubjectDivisionBelowAverage = 0;
                    $numberOfStudentsInSubjectDivisionLow = 0;

                    $queryDivisionStudents = "select student_id from prime_students where school_div_id = $schoolDivId 
                    and is_deleted = $isDeleted;";
                    $resultDivisionStudents = mysqli_query($this->con, $queryDivisionStudents);
                    while ($row = mysqli_fetch_array($resultDivisionStudents)) {
                        $tempStudentId = $row['student_id'];
                        if ($subject->studentHasTheSubject($subjectId, $tempStudentId)) {
                            $numberOfStudentsInSubjectDivision++;
                            $tempStudentLevel = $examCoach->getStudentLevelFromStudentIdAndSubjectId($tempStudentId, $subjectId);
                            switch ($tempStudentLevel) {
                                case 0: {
                                    $numberOfStudentsInSubjectDivisionLow++;
                                }break;

                                case 1: {
                                    $numberOfStudentsInSubjectDivisionBelowAverage++;
                                }break;

                                case 2: {
                                    $numberOfStudentsInSubjectDivisionAverage++;
                                }break;

                                case 3: {
                                    $numberOfStudentsInSubjectDivisionAboveAverage++;
                                }break;

                                case 4: {
                                    $numberOfStudentsInSubjectDivisionHigh++;
                                }break;

                                case 5: {
                                    $numberOfStudentsInSubjectDivisionExceptional++;
                                }break;
                            }
                        }
                    }
                    
                    if($numberOfStudentsInSubjectDivisionExceptional > 0 &&
                        $numberOfStudentsInSubjectDivision > 0){
                        $divisionExceptionalPercentage = round($numberOfStudentsInSubjectDivisionExceptional/$numberOfStudentsInSubjectDivision)*100;
                    }else{
                        $divisionExceptionalPercentage = 0;
                    }

                    if($numberOfStudentsInSubjectDivisionHigh > 0 &&
                        $numberOfStudentsInSubjectDivision > 0){
                        $divisionHighPercentage = round($numberOfStudentsInSubjectDivisionHigh/$numberOfStudentsInSubjectDivision)*100;
                    }else{
                        $divisionHighPercentage = 0;
                    }

                    if($numberOfStudentsInSubjectDivisionAboveAverage > 0 &&
                        $numberOfStudentsInSubjectDivision > 0){
                        $divisionAboveAveragePercentage = round($numberOfStudentsInSubjectDivisionAboveAverage/$numberOfStudentsInSubjectDivision)*100;
                    }else{
                        $divisionAboveAveragePercentage = 0;
                    }

                    if($numberOfStudentsInSubjectDivisionAverage > 0 &&
                        $numberOfStudentsInSubjectDivision > 0){
                        $divisionAveragePercentage = round($numberOfStudentsInSubjectDivisionAverage/$numberOfStudentsInSubjectDivision)*100;
                    }else{
                        $divisionAveragePercentage = 0;
                    }

                    if($numberOfStudentsInSubjectDivisionBelowAverage > 0 &&
                        $numberOfStudentsInSubjectDivision > 0){
                        $divisionBelowAveragePercentage = round($numberOfStudentsInSubjectDivisionBelowAverage/$numberOfStudentsInSubjectDivision)*100;
                    }else{
                        $divisionBelowAveragePercentage = 0;
                    }

                    if($numberOfStudentsInSubjectDivisionLow > 0 &&
                        $numberOfStudentsInSubjectDivision > 0){
                        $divisionLowPercentage = round($numberOfStudentsInSubjectDivisionLow/$numberOfStudentsInSubjectDivision)*100;
                    }else{
                        $divisionLowPercentage = 0;
                    }

                    /*Aya*/
                    $numberOfStudentsInSubjectAya = 0;
                    $numberOfStudentsInSubjectAyaExceptional = 0;
                    $numberOfStudentsInSubjectAyaHigh = 0;
                    $numberOfStudentsInSubjectAyaAboveAverage = 0;
                    $numberOfStudentsInSubjectAyaAverage = 0;
                    $numberOfStudentsInSubjectAyaBelowAverage = 0;
                    $numberOfStudentsInSubjectAyaLow = 0;

                    $queryAyaStudents = "SELECT student_level FROM evaluate_student WHERE subject_id = $subjectId
                    order by date_modified desc limit 1000;";
                    $resultAyaStudents = mysqli_query($this->con, $queryAyaStudents);
                    while ($row = mysqli_fetch_array($resultAyaStudents)) {
                        $tempStudentLevel = $row['student_level'];
                        $numberOfStudentsInSubjectAya++;
                        switch ($tempStudentLevel) {
                            case 0: {
                                $numberOfStudentsInSubjectAyaLow++;
                            }break;

                            case 1: {
                                $numberOfStudentsInSubjectAyaBelowAverage++;
                            }break;

                            case 2: {
                                $numberOfStudentsInSubjectAyaAverage++;
                            }break;

                            case 3: {
                                $numberOfStudentsInSubjectAyaAboveAverage++;
                            }break;

                            case 4: {
                                $numberOfStudentsInSubjectAyaHigh++;
                            }break;

                            case 5: {
                                $numberOfStudentsInSubjectAyaExceptional++;
                            }break;
                        }
                    }

                    if($numberOfStudentsInSubjectAyaExceptional > 0 &&
                        $numberOfStudentsInSubjectAya > 0){
                        $ayaExceptionalPercentage = round($numberOfStudentsInSubjectAyaExceptional/$numberOfStudentsInSubjectAya)*100;
                    }else{
                        $ayaExceptionalPercentage = 0;
                    }

                    if($numberOfStudentsInSubjectAyaHigh > 0 &&
                        $numberOfStudentsInSubjectAya > 0){
                        $ayaHighPercentage = round($numberOfStudentsInSubjectAyaHigh/$numberOfStudentsInSubjectAya)*100;
                    }else{
                        $ayaHighPercentage = 0;
                    }

                    if($numberOfStudentsInSubjectAyaAboveAverage > 0 &&
                        $numberOfStudentsInSubjectAya > 0){
                        $ayaAboveAveragePercentage = round($numberOfStudentsInSubjectAyaAboveAverage/$numberOfStudentsInSubjectAya)*100;
                    }else{
                        $ayaAboveAveragePercentage = 0;
                    }

                    if($numberOfStudentsInSubjectAyaAverage > 0 &&
                        $numberOfStudentsInSubjectAya > 0){
                        $ayaAveragePercentage = round($numberOfStudentsInSubjectAyaAverage/$numberOfStudentsInSubjectAya)*100;
                    }else{
                        $ayaAveragePercentage = 0;
                    }

                    if($numberOfStudentsInSubjectAyaBelowAverage > 0 &&
                        $numberOfStudentsInSubjectAya > 0){
                        $ayaBelowAveragePercentage = round($numberOfStudentsInSubjectAyaBelowAverage/$numberOfStudentsInSubjectAya)*100;
                    }else{
                        $ayaBelowAveragePercentage = 0;
                    }

                    if($numberOfStudentsInSubjectAyaLow > 0 &&
                        $numberOfStudentsInSubjectAya > 0){
                        $ayaLowPercentage = round($numberOfStudentsInSubjectAyaLow/$numberOfStudentsInSubjectAya)*100;
                    }else{
                        $ayaLowPercentage = 0;
                    }

                    /*Student is part of 65% of the division, Who are all average*/
                    array_push($responseStudentSubjectList, array(
                        '0' => $studentFirstName,
                        '1' => $subjectTitle,
                        '2' => $studentLevel,
                        '3' => $studentAverage,
                        '4' => $classExceptionalPercentage,
                        '5' => $classHighPercentage,
                        '6' => $classAboveAveragePercentage,
                        '7' => $classAveragePercentage,
                        '8' => $classBelowAveragePercentage,
                        '9' => $classLowPercentage,
                        'a' => $divisionExceptionalPercentage,
                        'b' => $divisionHighPercentage,
                        'c' => $divisionAboveAveragePercentage,
                        'd' => $divisionAveragePercentage,
                        'e' => $divisionBelowAveragePercentage,
                        'f' => $divisionLowPercentage,
                        'g' => $ayaExceptionalPercentage,
                        'h' => $ayaHighPercentage,
                        'i' => $ayaAboveAveragePercentage,
                        'j' => $ayaAveragePercentage,
                        'k' => $ayaBelowAveragePercentage,
                        'l' => $ayaLowPercentage,

                        'm' => $goalsSet,
                        'n' => $predicted,
                        'o' => $target,
                        'p' => $studentGoalId
                    ));
                }
            }

            if (isset($responseStudentSubjectList)) {
                return $responseStudentSubjectList;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTeacherSubjectEvaluations($userAccountId)
    {
        try {
            $subject = new subject();
            $division = new division();
            $classes = new classes();
            $examCoach = new examCoach();
            $teacher = new teacher();

            $responseTeacherSubjectList = array();

            $teacherFirstName = $teacher->getTeacherNameFromTeacherId($userAccountId);

            $isDeleted = 0;
            $queryTeacherSubjectList = "select subject_id, school_div_id from school_div_teachers 
            where is_deleted = $isDeleted and teacher_id = $userAccountId order by date_created asc;";
            $resultTeacherSubjectList = mysqli_query($this->con, $queryTeacherSubjectList);
            while ($row = mysqli_fetch_array($resultTeacherSubjectList)) {
                $subjectId = $row['subject_id'];
                $schoolDivId = $row['school_div_id'];

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $className = $classes->getClassNameFromSchoolClassId($schoolClassId);

                /*Class*/
                $numberOfStudentsInSubjectClass = 0;
                $numberOfStudentsInSubjectClassExceptional = 0;
                $numberOfStudentsInSubjectClassHigh = 0;
                $numberOfStudentsInSubjectClassAboveAverage = 0;
                $numberOfStudentsInSubjectClassAverage = 0;
                $numberOfStudentsInSubjectClassBelowAverage = 0;
                $numberOfStudentsInSubjectClassLow = 0;

                $queryClassStudents = "select student_id, school_div_id from prime_students 
                where school_class_id = $schoolClassId and is_deleted = $isDeleted;";
                $resultClassStudents = mysqli_query($this->con, $queryClassStudents);
                while ($row = mysqli_fetch_array($resultClassStudents)) {
                    $tempStudentId = $row['student_id'];
                    $tempSchoolDivId = $row['school_div_id'];

                    if($schoolDivId == $tempSchoolDivId){
                        /*Do nothing*/
                    }else{
                        if ($subject->studentHasTheSubject($subjectId, $tempStudentId)) {
                            $numberOfStudentsInSubjectClass++;
                            $tempStudentLevel = $examCoach->getStudentLevelFromStudentIdAndSubjectId($tempStudentId, $subjectId);
                            switch ($tempStudentLevel) {
                                case 0: {
                                    $numberOfStudentsInSubjectClassLow++;
                                }
                                    break;

                                case 1: {
                                    $numberOfStudentsInSubjectClassBelowAverage++;
                                }
                                    break;

                                case 2: {
                                    $numberOfStudentsInSubjectClassAverage++;
                                }
                                    break;

                                case 3: {
                                    $numberOfStudentsInSubjectClassAboveAverage++;
                                }
                                    break;

                                case 4: {
                                    $numberOfStudentsInSubjectClassHigh++;
                                }
                                    break;

                                case 5: {
                                    $numberOfStudentsInSubjectClassExceptional++;
                                }
                                    break;
                            }
                        }
                    }
                }

                if($numberOfStudentsInSubjectClass > 0 && $numberOfStudentsInSubjectClassExceptional > 0){
                    $classExceptionalPercentage = round($numberOfStudentsInSubjectClassExceptional / $numberOfStudentsInSubjectClass);
                }else{
                    $classExceptionalPercentage = 0;
                }

                if($numberOfStudentsInSubjectClass > 0 && $numberOfStudentsInSubjectClassHigh > 0){
                    $classHighPercentage = round($numberOfStudentsInSubjectClassHigh / $numberOfStudentsInSubjectClass);
                }else{
                    $classHighPercentage = 0;
                }

                if($numberOfStudentsInSubjectClass > 0 && $numberOfStudentsInSubjectClassAboveAverage > 0){
                    $classAboveAveragePercentage = round($numberOfStudentsInSubjectClassAboveAverage / $numberOfStudentsInSubjectClass);
                }else{
                    $classAboveAveragePercentage = 0;
                }

                if($numberOfStudentsInSubjectClass > 0 && $numberOfStudentsInSubjectClassAverage > 0){
                    $classAveragePercentage = round($numberOfStudentsInSubjectClassAverage / $numberOfStudentsInSubjectClass);
                }else{
                    $classAveragePercentage = 0;
                }

                if($numberOfStudentsInSubjectClass > 0 && $numberOfStudentsInSubjectClassBelowAverage > 0){
                    $classBelowAveragePercentage = round($numberOfStudentsInSubjectClassBelowAverage / $numberOfStudentsInSubjectClass);
                }else{
                    $classBelowAveragePercentage = 0;
                }

                if($numberOfStudentsInSubjectClass > 0 && $numberOfStudentsInSubjectClassLow > 0){
                    $classLowPercentage = round($numberOfStudentsInSubjectClassLow / $numberOfStudentsInSubjectClass);
                }else{
                    $classLowPercentage = 0;
                }


                /*Division*/
                $numberOfStudentsInSubjectDivision = 0;
                $numberOfStudentsInSubjectDivisionExceptional = 0;
                $numberOfStudentsInSubjectDivisionHigh = 0;
                $numberOfStudentsInSubjectDivisionAboveAverage = 0;
                $numberOfStudentsInSubjectDivisionAverage = 0;
                $numberOfStudentsInSubjectDivisionBelowAverage = 0;
                $numberOfStudentsInSubjectDivisionLow = 0;

                $queryDivisionStudents = "select student_id from prime_students where school_div_id = $schoolDivId 
                and is_deleted = $isDeleted;";
                $resultDivisionStudents = mysqli_query($this->con, $queryDivisionStudents);
                while ($row = mysqli_fetch_array($resultDivisionStudents)) {
                    $tempStudentId = $row['student_id'];
                    if ($subject->studentHasTheSubject($subjectId, $tempStudentId)) {
                        $numberOfStudentsInSubjectDivision++;
                        $tempStudentLevel = $examCoach->getStudentLevelFromStudentIdAndSubjectId($tempStudentId, $subjectId);
                        switch ($tempStudentLevel) {
                            case 0: {
                                $numberOfStudentsInSubjectDivisionLow++;
                            }
                                break;

                            case 1: {
                                $numberOfStudentsInSubjectDivisionBelowAverage++;
                            }
                                break;

                            case 2: {
                                $numberOfStudentsInSubjectDivisionAverage++;
                            }
                                break;

                            case 3: {
                                $numberOfStudentsInSubjectDivisionAboveAverage++;
                            }
                                break;

                            case 4: {
                                $numberOfStudentsInSubjectDivisionHigh++;
                            }
                                break;

                            case 5: {
                                $numberOfStudentsInSubjectDivisionExceptional++;
                            }
                                break;
                        }
                    }
                }

                if($numberOfStudentsInSubjectDivision > 0 && $numberOfStudentsInSubjectDivisionExceptional > 0){
                    $divisionExceptionalPercentage = round($numberOfStudentsInSubjectDivisionExceptional / $numberOfStudentsInSubjectDivision);
                }else{
                    $divisionExceptionalPercentage = 0;
                }

                if($numberOfStudentsInSubjectDivision > 0 && $numberOfStudentsInSubjectDivisionHigh > 0){
                    $divisionHighPercentage = round($numberOfStudentsInSubjectDivisionHigh / $numberOfStudentsInSubjectDivision);
                }else{
                    $divisionHighPercentage = 0;
                }

                if($numberOfStudentsInSubjectDivision > 0 && $numberOfStudentsInSubjectDivisionAboveAverage > 0){
                    $divisionAboveAveragePercentage = round($numberOfStudentsInSubjectDivisionAboveAverage / $numberOfStudentsInSubjectDivision);
                }else{
                    $divisionAboveAveragePercentage = 0;
                }

                if($numberOfStudentsInSubjectDivision > 0 && $numberOfStudentsInSubjectDivisionAverage > 0){
                    $divisionAveragePercentage = round($numberOfStudentsInSubjectDivisionAverage / $numberOfStudentsInSubjectDivision);
                }else{
                    $divisionAveragePercentage = 0;
                }

                if($numberOfStudentsInSubjectDivision > 0 && $numberOfStudentsInSubjectDivisionBelowAverage > 0){
                    $divisionBelowAveragePercentage = round($numberOfStudentsInSubjectDivisionBelowAverage / $numberOfStudentsInSubjectDivision);
                }else{
                    $divisionBelowAveragePercentage = 0;
                }

                if($numberOfStudentsInSubjectDivision > 0 && $numberOfStudentsInSubjectDivisionLow > 0){
                    $divisionLowPercentage = round($numberOfStudentsInSubjectDivisionLow / $numberOfStudentsInSubjectDivision);
                }else{
                    $divisionLowPercentage = 0;
                }

                /*Aya*/
                $numberOfStudentsInSubjectAya = 0;
                $numberOfStudentsInSubjectAyaExceptional = 0;
                $numberOfStudentsInSubjectAyaHigh = 0;
                $numberOfStudentsInSubjectAyaAboveAverage = 0;
                $numberOfStudentsInSubjectAyaAverage = 0;
                $numberOfStudentsInSubjectAyaBelowAverage = 0;
                $numberOfStudentsInSubjectAyaLow = 0;

                $queryAyaStudents = "SELECT student_level FROM evaluate_student WHERE subject_id = $subjectId
                order by date_modified desc limit 1000;";
                $resultAyaStudents = mysqli_query($this->con, $queryAyaStudents);
                while ($row = mysqli_fetch_array($resultAyaStudents)) {
                    $tempStudentLevel = $row['student_level'];
                    $numberOfStudentsInSubjectAya++;
                    switch ($tempStudentLevel) {
                        case 0: {
                            $numberOfStudentsInSubjectAyaLow++;
                        }
                            break;

                        case 1: {
                            $numberOfStudentsInSubjectAyaBelowAverage++;
                        }
                            break;

                        case 2: {
                            $numberOfStudentsInSubjectAyaAverage++;
                        }
                            break;

                        case 3: {
                            $numberOfStudentsInSubjectAyaAboveAverage++;
                        }
                            break;

                        case 4: {
                            $numberOfStudentsInSubjectAyaHigh++;
                        }
                            break;

                        case 5: {
                            $numberOfStudentsInSubjectAyaExceptional++;
                        }
                            break;
                    }
                }

                if($numberOfStudentsInSubjectAya > 0 && $numberOfStudentsInSubjectAyaExceptional > 0){
                    $ayaExceptionalPercentage = round($numberOfStudentsInSubjectAyaExceptional / $numberOfStudentsInSubjectAya);
                }else{
                    $ayaExceptionalPercentage = 0;
                }

                if($numberOfStudentsInSubjectAya > 0 && $numberOfStudentsInSubjectAyaHigh > 0){
                    $ayaHighPercentage = round($numberOfStudentsInSubjectAyaHigh / $numberOfStudentsInSubjectAya);
                }else{
                    $ayaHighPercentage = 0;
                }

                if($numberOfStudentsInSubjectAya > 0 && $numberOfStudentsInSubjectAyaAboveAverage > 0){
                    $ayaAboveAveragePercentage = round($numberOfStudentsInSubjectAyaAboveAverage / $numberOfStudentsInSubjectAya);
                }else{
                    $ayaAboveAveragePercentage = 0;
                }

                if($numberOfStudentsInSubjectAya > 0 && $numberOfStudentsInSubjectAyaAverage > 0){
                    $ayaAveragePercentage = round($numberOfStudentsInSubjectAyaAverage / $numberOfStudentsInSubjectAya);
                }else{
                    $ayaAveragePercentage = 0;
                }

                if($numberOfStudentsInSubjectAya > 0 && $numberOfStudentsInSubjectAyaBelowAverage > 0){
                    $ayaBelowAveragePercentage = round($numberOfStudentsInSubjectAyaBelowAverage / $numberOfStudentsInSubjectAya);
                }else{
                    $ayaBelowAveragePercentage = 0;
                }

                if($numberOfStudentsInSubjectAya > 0 && $numberOfStudentsInSubjectAyaLow > 0){
                    $ayaLowPercentage = round($numberOfStudentsInSubjectAyaLow / $numberOfStudentsInSubjectAya);
                }else{
                    $ayaLowPercentage = 0;
                }

                /*Student is part of 65% of the division, Who are all average*/
                array_push($responseTeacherSubjectList, array(
                    '0' => $teacherFirstName,
                    '1' => $subjectTitle,
                    '2' => $divisionName,
                    '3' => $className,
                    '4' => $classExceptionalPercentage,
                    '5' => $classHighPercentage,
                    '6' => $classAboveAveragePercentage,
                    '7' => $classAveragePercentage,
                    '8' => $classBelowAveragePercentage,
                    '9' => $classLowPercentage,
                    'a' => $divisionExceptionalPercentage,
                    'b' => $divisionHighPercentage,
                    'c' => $divisionAboveAveragePercentage,
                    'd' => $divisionAveragePercentage,
                    'e' => $divisionBelowAveragePercentage,
                    'f' => $divisionLowPercentage,
                    'g' => $ayaExceptionalPercentage,
                    'h' => $ayaHighPercentage,
                    'i' => $ayaAboveAveragePercentage,
                    'j' => $ayaAveragePercentage,
                    'k' => $ayaBelowAveragePercentage,
                    'l' => $ayaLowPercentage
                ));
            }

            if (isset($responseTeacherSubjectList)) {
                return $responseTeacherSubjectList;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTeacherStudentsAndTheirEvaluations($userAccountId)
    {
        try {
            $responseListOfPrimeStudents = array();
            $responseListOfPrimeStudentsHeaders = array();

            $division = new division();
            $general = new general();
            $student = new student();
            $subject = new subject();
            $examCoach = new examCoach();

            $isDeleted = 0;
            $queryListOfPrimeStudentsHeaders = "SELECT school_div_id, subject_id FROM school_div_teachers
            where is_deleted = $isDeleted and teacher_id = $userAccountId;";
            $resultListOfPrimeStudentsHeaders = mysqli_query($this->con, $queryListOfPrimeStudentsHeaders);
            while ($row = mysqli_fetch_array($resultListOfPrimeStudentsHeaders)) {
                $schoolDivId = $row['school_div_id'];
                $subjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                array_push($responseListOfPrimeStudentsHeaders, array(
                    '1' => $subjectName."\n".$divisionName
                ));

                $queryListOfPrimeStudents = "SELECT student_id, roll_number, 
                user_sub_account_type, student_abb, student_has_image, student_image_link 
                FROM prime_students where is_deleted = $isDeleted and school_div_id = $schoolDivId 
                ORDER BY roll_number ASC;";
                $resultListOfPrimeStudents = mysqli_query($this->con, $queryListOfPrimeStudents);
                while ($row = mysqli_fetch_array($resultListOfPrimeStudents)) {
                    $studentId = $row['student_id'];
                    if($subject->studentHasTheSubject($subjectId,$studentId)){
                        $rollNumber = $row['roll_number'];
                        $userSubAccountType = $row['user_sub_account_type'];
                        $studentAbb = $row['student_abb'];
                        $studentHasImage = $row['student_has_image'];
                        $studentImageLink = $row['student_image_link'];

                        $studentName = $student->getStudentNameFromStudentId($studentId);
                        $studentHeaderType = $subjectName."\n".$divisionName;

                        $studentLevel = $this->getStudentLevelFromStudentIdAndSubjectId($studentId, $subjectId);
                        $studentAverage = $this->getStudentAverageFromStudentIdAndSubjectId($studentId, $subjectId);

                        $evaluateStudentId = $examCoach->getEvaluateStudentIdFromStudentIdAndSubjectId($studentId,$subjectId);
                        $autoSet = $examCoach->getAutoSetFromEvaluateStudentId($evaluateStudentId);

                        array_push($responseListOfPrimeStudents, array(
                            '1' => $evaluateStudentId,
                            '2' => $studentHeaderType,
                            '3' => $studentName,
                            '4' => $studentHasImage,
                            '5' => $studentImageLink,
                            '6' => $studentAbb,
                            '7' => $rollNumber,
                            '8' => $userSubAccountType,
                            '9' => "",
                            'a' => "",
                            'b' => "",
                            'c' => "",
                            'd' => $studentLevel,
                            'e' => $studentAverage,
                            'f' => $autoSet
                        ));
                    }
                }
            }

            $key = '1';
            $responseListOfPrimeStudentsHeaders = $general->valSortAsc($responseListOfPrimeStudentsHeaders, $key);

            if (isset($responseListOfPrimeStudents) &&
                (isset($responseListOfPrimeStudentsHeaders))
            ) {
                $json = array('students' => $responseListOfPrimeStudents,
                    'headers' => $responseListOfPrimeStudentsHeaders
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

    public function listOfSchoolStudentsAndTheirEvaluations($schoolId)
    {
        try {
            $responseListOfPrimeStudents = array();
            $responseListOfPrimeStudentsHeaders = array();

            $division = new division();
            $general = new general();
            $student = new student();
            $subject = new subject();
            $examCoach = new examCoach();
            $teacher = new teacher();

            $isDeleted = 0;
            $queryListOfPrimeStudentsHeaders = "SELECT school_div_id, subject_id, teacher_id FROM school_div_teachers
            where is_deleted = $isDeleted and school_id = $schoolId;";
            $resultListOfPrimeStudentsHeaders = mysqli_query($this->con, $queryListOfPrimeStudentsHeaders);
            while ($row = mysqli_fetch_array($resultListOfPrimeStudentsHeaders)) {
                $schoolDivId = $row['school_div_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                //$teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                array_push($responseListOfPrimeStudentsHeaders, array(
                    '1' => $subjectName."\n".$divisionName
                ));

                $queryListOfPrimeStudents = "SELECT student_id, roll_number, 
                user_sub_account_type, student_abb, student_has_image, student_image_link 
                FROM prime_students where is_deleted = $isDeleted and school_div_id = $schoolDivId 
                ORDER BY roll_number ASC;";
                $resultListOfPrimeStudents = mysqli_query($this->con, $queryListOfPrimeStudents);
                while ($row = mysqli_fetch_array($resultListOfPrimeStudents)) {
                    $studentId = $row['student_id'];
                    if($subject->studentHasTheSubject($subjectId,$studentId)){
                        $rollNumber = $row['roll_number'];
                        $userSubAccountType = $row['user_sub_account_type'];
                        $studentAbb = $row['student_abb'];
                        $studentHasImage = $row['student_has_image'];
                        $studentImageLink = $row['student_image_link'];

                        $studentName = $student->getStudentNameFromStudentId($studentId);
                        $studentHeaderType = $subjectName."\n".$divisionName;

                        $studentLevel = $this->getStudentLevelFromStudentIdAndSubjectId($studentId, $subjectId);
                        $studentAverage = $this->getStudentAverageFromStudentIdAndSubjectId($studentId, $subjectId);

                        $evaluateStudentId = $examCoach->getEvaluateStudentIdFromStudentIdAndSubjectId($studentId,$subjectId);
                        $autoSet = $examCoach->getAutoSetFromEvaluateStudentId($evaluateStudentId);

                        array_push($responseListOfPrimeStudents, array(
                            '1' => $evaluateStudentId,
                            '2' => $studentHeaderType,
                            '3' => $studentName,
                            '4' => $studentHasImage,
                            '5' => $studentImageLink,
                            '6' => $studentAbb,
                            '7' => $rollNumber,
                            '8' => $userSubAccountType,
                            '9' => "",
                            'a' => "",
                            'b' => "",
                            'c' => "",
                            'd' => $studentLevel,
                            'e' => $studentAverage,
                            'f' => $autoSet
                        ));
                    }
                }
            }

            $key = '1';
            $responseListOfPrimeStudentsHeaders = $general->valSortAsc($responseListOfPrimeStudentsHeaders, $key);

            if (isset($responseListOfPrimeStudents) && (isset($responseListOfPrimeStudentsHeaders))
            ) {
                $json = array('students' => $responseListOfPrimeStudents,
                    'headers' => $responseListOfPrimeStudentsHeaders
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
}

