<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class session
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'user.php';
        require_once 'chapter.php';
        require_once 'subject.php';
        require_once 'teacher.php';
        require_once 'division.php';
        require_once 'timetable.php';
        require_once 'attendance.php';
        require_once 'school.php';
        require_once 'student.php';
        require_once 'notifications.php';
        require_once 'classroom.php';
        require_once 'general.php';
        require_once 'quiz.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createSession($schoolId, $sessionDate, $sessionNumber, $schoolDivId, $subjectId, $teacherId, $timetableDailyId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO session (session_date,school_id,session_number, school_div_id,
            subject_id, teacher_id, timetable_daily_id, activate_session_chat, last_message, is_closed, session_created,
            session_chat_room, is_deleted, date_created, date_modified, session_chat_message_count, title, description,
            has_pop_quiz, pop_quiz_closed) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $lastMessage = "";
            $sessionCreated = 0; /*When teacher updates the session*/
            $sessionChatRoom = "";
            $activateSessionChat = 0;
            $isClosed = 0;
            $isDeleted = 0;
            $chatMessageCount = 0;
            $title = "";
            $description = "";
            $hasPopQuiz = 0;
            $popQuizClosed = 0;

            $stmt->bind_param("siiiiiiisiisississii", $sessionDate, $schoolId, $sessionNumber, $schoolDivId, $subjectId, $teacherId, $timetableDailyId,
                $activateSessionChat, $lastMessage, $isClosed, $sessionCreated, $sessionChatRoom, $isDeleted, $dateCreated, $dateCreated,
                $chatMessageCount, $title, $description, $hasPopQuiz, $popQuizClosed); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function updateSession($sessionId, $title, $description, $chapterId, $activateSessionChat,
                                  $sessionChatRoom, $userPrimeId, $userAccountId, $userSubAccountType,
                                    $hasPopQuiz, $hasVideoLecture, $hasVideoLectureQuiz,
                                  $videoLectureQuizNumberOfQuestions)
    {
        /*CHECK IF SESSION IS CLOSED*/
        if ($this->getIsClosedFromSessionId($sessionId) > 0) {
            return false;
        } else if ($this->getSessionCreatedFromSessionId($sessionId) > 0) {
            $chapter = new chapter();
            $subject = new subject();
            $session = new session();

            $currentChapterId = $session->getChapterIdFromSessionId($sessionId);
            if($currentChapterId == $chapterId){
                $stmt = $this->con->prepare("UPDATE session SET title = ?, description = ?, 
                activate_session_chat = ?, date_modified = ?, has_pop_quiz = ?, has_video_lecture = ?,
                has_video_lecture_quiz = ?, video_lecture_quiz_number_of_questions = ? 
                WHERE session.session_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("ssisiiiii", $title, $description, $activateSessionChat,
                    $dateModified, $hasPopQuiz, $hasVideoLecture, $hasVideoLectureQuiz,
                    $videoLectureQuizNumberOfQuestions, $sessionId);
                if ($stmt->execute()) {
                    $stmt->close();
                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            }else{
                $stmt = $this->con->prepare("UPDATE session SET chapter_id = ?, title = ?, description = ?, 
                activate_session_chat = ?, last_message = ?, date_modified = ?, has_pop_quiz = ?, has_video_lecture = ?,
                has_video_lecture_quiz = ?, video_lecture_quiz_number_of_questions = ?  
                WHERE session.session_id = ?;");
                $dateModified = getServerTimeComplete();
                $chapterName = $chapter->getChapterTitleFromChapterId($chapterId);
                $subjectId = $this->getSubjectIdFromSessionId($sessionId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $lastMessage = "Subject - " . $subjectTitle . ". Chapter - " . $chapterName .
                    ". Session title - " . $title . ". Description - " . $description;
                $messageType = "text";
                $stmt->bind_param("ississiiiii", $chapterId, $title, $description, $activateSessionChat, $lastMessage,
                    $dateModified, $hasPopQuiz, $hasVideoLecture, $hasVideoLectureQuiz,
                    $videoLectureQuizNumberOfQuestions, $sessionId);
                if ($stmt->execute()) {
                    $stmt->close();
                    $sessionChatUserId = $this->getSessionChatUserIdFromUserPrimeId($sessionId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $this->createSessionChatMessage($sessionChatUserId, $lastMessage, $messageType);
                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            }
        } else {
            try {
                $stmt = $this->con->prepare("UPDATE session SET chapter_id = ?, title = ?, description = ?, 
                activate_session_chat = ?,last_message = ?,session_chat_room = ?,date_modified = ?,session_created = ?, 
                has_pop_quiz = ?, has_video_lecture = ?, has_video_lecture_quiz = ?, video_lecture_quiz_number_of_questions = ? 
                WHERE session.session_id = ?;");

                $dateModified = getServerTimeComplete();
                $chapter = new chapter();
                $subject = new subject();

                $chapterName = $chapter->getChapterTitleFromChapterId($chapterId);
                $subjectId = $this->getSubjectIdFromSessionId($sessionId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $lastMessage = "Subject - " . $subjectTitle . ". Chapter - " . $chapterName . ". Session title - " .
                    $title . ". Description - " . $description;
                $messageType = "text";

                $isCreator = 1;
                $sessionCreated = 1;

                $stmt->bind_param("ississsiiiiii", $chapterId, $title, $description, $activateSessionChat, $lastMessage, $sessionChatRoom,
                    $dateModified, $sessionCreated, $hasPopQuiz,$hasVideoLecture, $hasVideoLectureQuiz,
                    $videoLectureQuizNumberOfQuestions, $sessionId);
                if ($stmt->execute()) {
                    $stmt->close();
                    $this->createSessionChatUser($sessionId, $isCreator, $userPrimeId, $userAccountId, $userSubAccountType);
                    $sessionChatUserId = $this->getSessionChatUserIdFromUserPrimeId($sessionId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $this->createSessionChatMessage($sessionChatUserId, $lastMessage, $messageType);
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

    public function getVideoLectureStatusFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT video_lecture_status FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($videoLectureStatus);
                $stmt->fetch();
                $stmt->close();
                return $videoLectureStatus;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getVideoLectureQuizStatusFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT video_lecture_quiz_status FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($videoLectureQuizStatus);
                $stmt->fetch();
                $stmt->close();
                return $videoLectureQuizStatus;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasVideoLectureFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_video_lecture FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasVideoLecture);
                $stmt->fetch();
                $stmt->close();
                return $hasVideoLecture;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasVideoLectureQuizFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_video_lecture_quiz FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasVideoLectureQuiz);
                $stmt->fetch();
                $stmt->close();
                return $hasVideoLectureQuiz;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSessionNumberFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT session_number FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($sessionNumber);
                $stmt->fetch();
                $stmt->close();
                return $sessionNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSessionCreatedFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT session_created FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($sessionCreated);
                $stmt->fetch();
                $stmt->close();
                return $sessionCreated;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSessionTitleFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($sessionTitle);
                $stmt->fetch();
                $stmt->close();
                return $sessionTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTeacherIdFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_id FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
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

    public function getSubjectIdFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_id FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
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

    public function getIsClosedFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_closed FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($isClosed);
                $stmt->fetch();
                $stmt->close();
                return $isClosed;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function sessionStartStopVideoLecture($sessionId,$userAccountId,$schoolId){
        try {
            $timetable = new timetable();
            $subject = new subject();
            $teacher = new teacher();
            $division = new division();

            if($this->getHasVideoLectureFromSessionId($sessionId) > 0){
                // 0 = video lecture not started, 1 = video lecture started, 2 video lecture over
                $timetableDailyId = $this->getTimetableDailyIdFromSessionId($sessionId);
                $lectureIsInProcess = $timetable->getLectureIsInProcessFromTimetableDailyId($timetableDailyId);
                if($lectureIsInProcess > 0){
                    $videoLectureStatus = $this->getVideoLectureStatusFromSessionId($sessionId);
                    if($videoLectureStatus == 1){
                        /*Stop*/
                        if($this->setVideoLectureStatusFromSessionId(2,$sessionId)){
                            $subjectId = $this->getSubjectIdFromSessionId($sessionId);
                            $schoolDivId = $this->getSchoolDivIdFromSessionId($sessionId);
                            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                            $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                            if ($subjectHasImage > 0) {
                                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                            } else {
                                $subjectImageLink = "";
                            }

                            $schoolDivTitle = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                            $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                            if ($schoolDivHasImage > 0) {
                                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                            } else {
                                $schoolDivImageLink = "";
                            }

                            $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);
                            $lectureNumber = $timetable->addOrdinalNumberSuffix($periodNumber);
                            $teacherName = $teacher->getTeacherNameFromTeacherId($userAccountId);

                            $contentTitleStudent = "Video lecture over - " . $subjectTitle;
                            $contentTextStudent = $lectureNumber . " lec - " . "Teacher : " . $teacherName;

                            $contentTitleTeacher = "Video lecture over - " . $schoolDivTitle . " for " . $subjectTitle;
                            $contentTextTeacher = $lectureNumber . " lec - " . "Div : " . $schoolDivTitle;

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
                                    $this->sendStudentVideoLectureNotification($subjectHasImage, $subjectImageLink,
                                        $contentTitleStudent, $contentTextStudent, $schoolId,
                                        $studentId, $userPrimeId, $userSubAccountType);
                                }
                            }

                            /* Teacher Notification */
                            if ($teacher->getIsDeletedFromTeacherId($userAccountId) > 0) {
                                /* DO nothing */
                            } else {
                                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($userAccountId);
                                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($userAccountId);

                                $this->sendTeacherVideoLectureNotification($schoolDivHasImage, $schoolDivImageLink,
                                    $contentTitleTeacher, $contentTextTeacher, $schoolId,
                                    $userAccountId, $teacherUserPrimeId, $teacherUserSubAccountType);
                            }

                            return true;
                        }else{
                            return false;
                        }
                    }else  if($videoLectureStatus == 0){
                        /*Start*/
                        if($this->setVideoLectureStatusFromSessionId(1,$sessionId)){
                            $subjectId = $this->getSubjectIdFromSessionId($sessionId);
                            $schoolDivId = $this->getSchoolDivIdFromSessionId($sessionId);
                            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                            $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                            if ($subjectHasImage > 0) {
                                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                            } else {
                                $subjectImageLink = "";
                            }

                            $schoolDivTitle = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                            $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                            if ($schoolDivHasImage > 0) {
                                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                            } else {
                                $schoolDivImageLink = "";
                            }

                            $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);
                            $lectureNumber = $timetable->addOrdinalNumberSuffix($periodNumber);
                            $teacherName = $teacher->getTeacherNameFromTeacherId($userAccountId);

                            $contentTitleStudent = "Video lecture starts - " . $subjectTitle;
                            $contentTextStudent = $lectureNumber . " lec - " . "Teacher : " . $teacherName;

                            $contentTitleTeacher = "Video lecture starts - " . $schoolDivTitle . " for " . $subjectTitle;
                            $contentTextTeacher = $lectureNumber . " lec - " . "Div : " . $schoolDivTitle;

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
                                    $this->sendStudentVideoLectureNotification($subjectHasImage, $subjectImageLink,
                                        $contentTitleStudent, $contentTextStudent, $schoolId,
                                        $studentId, $userPrimeId, $userSubAccountType);
                                }
                            }

                            /* Teacher Notification */
                            if ($teacher->getIsDeletedFromTeacherId($userAccountId) > 0) {
                                /* DO nothing */
                            } else {
                                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($userAccountId);
                                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($userAccountId);

                                $this->sendTeacherVideoLectureNotification($schoolDivHasImage, $schoolDivImageLink,
                                    $contentTitleTeacher, $contentTextTeacher, $schoolId,
                                    $userAccountId, $teacherUserPrimeId, $teacherUserSubAccountType);
                            }

                            return true;
                        }else{
                            return false;
                        }
                    }else  if($videoLectureStatus == 2){
                        /*Restart*/
                        if($this->setVideoLectureStatusFromSessionId(1,$sessionId)){
                            $subjectId = $this->getSubjectIdFromSessionId($sessionId);
                            $schoolDivId = $this->getSchoolDivIdFromSessionId($sessionId);
                            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                            $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                            if ($subjectHasImage > 0) {
                                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                            } else {
                                $subjectImageLink = "";
                            }

                            $schoolDivTitle = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                            $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                            if ($schoolDivHasImage > 0) {
                                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                            } else {
                                $schoolDivImageLink = "";
                            }

                            $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);
                            $lectureNumber = $timetable->addOrdinalNumberSuffix($periodNumber);
                            $teacherName = $teacher->getTeacherNameFromTeacherId($userAccountId);

                            $contentTitleStudent = "Video lecture restarted - " . $subjectTitle;
                            $contentTextStudent = $lectureNumber . " lec - " . "Teacher : " . $teacherName;

                            $contentTitleTeacher = "Video lecture restarted - " . $schoolDivTitle . " for " . $subjectTitle;
                            $contentTextTeacher = $lectureNumber . " lec - " . "Div : " . $schoolDivTitle;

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
                                    $this->sendStudentVideoLectureNotification($subjectHasImage, $subjectImageLink,
                                        $contentTitleStudent, $contentTextStudent, $schoolId,
                                        $studentId, $userPrimeId, $userSubAccountType);
                                }
                            }

                            /* Teacher Notification */
                            if ($teacher->getIsDeletedFromTeacherId($userAccountId) > 0) {
                                /* DO nothing */
                            } else {
                                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($userAccountId);
                                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($userAccountId);

                                $this->sendTeacherVideoLectureNotification($schoolDivHasImage, $schoolDivImageLink,
                                    $contentTitleTeacher, $contentTextTeacher, $schoolId,
                                    $userAccountId, $teacherUserPrimeId, $teacherUserSubAccountType);
                            }

                            return true;
                        }else{
                            return false;
                        }
                    }
                }else{
                    return false;
                }
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setVideoLectureStatusFromSessionId($videoLectureStatus, $sessionId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE session SET video_lecture_status = ?,date_modified = ? WHERE session.session_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $videoLectureStatus, $dateModified, $sessionId);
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

    private function setVideoLectureQuizStatusFromSessionId($videoLectureQuizStatus, $sessionId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE session SET video_lecture_quiz_status = ?,date_modified = ? WHERE session.session_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $videoLectureQuizStatus, $dateModified, $sessionId);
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

    private function setSessionNumberFromSessionId($iterator, $sessionId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE session SET session_number = ?,date_modified = ? WHERE session.session_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $iterator, $dateModified, $sessionId);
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

    public function setIsClosedFromSessionId($isClosed, $sessionId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE session SET is_closed = ?,date_modified = ? WHERE session.session_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isClosed, $dateModified, $sessionId);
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

    private function setIsDeletedFromSessionId($isDeleted, $sessionId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE session SET is_deleted = ?,date_modified = ? WHERE session.session_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $sessionId);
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

    public function getSessionDescriptionFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT description FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($sessionDescription);
                $stmt->fetch();
                $stmt->close();
                return $sessionDescription;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getChapterIdFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT chapter_id FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($chapterId);
                $stmt->fetch();
                $stmt->close();
                return $chapterId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSessionIdFromTimetableDailyId($timetableDailyId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT session_id FROM session WHERE timetable_daily_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $timetableDailyId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($sessionId);
                $stmt->fetch();
                $stmt->close();
                return $sessionId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolDivIdFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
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

    public function getTimetableDailyIdFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT timetable_daily_id FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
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

    private function getSessionChatMessageCountFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT session_chat_message_count FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($sessionChatMessageCount);
                $stmt->fetch();
                $stmt->close();
                return $sessionChatMessageCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getActivateSessionChatFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT activate_session_chat FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($activateSessionChat);
                $stmt->fetch();
                $stmt->close();
                return $activateSessionChat;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSessionChatRoomFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT session_chat_room FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($sessionChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $sessionChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTeacherSessions($teacherId, $isDeleted)
    {
        try {
            $subject = new subject();
            $chapter = new chapter();
            $timetable = new timetable();
            $general = new general();
            $division = new division();

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $response = array();
            $responseHeaders = array();
            
            $queryListOfTeacherTodaysSessions = "select subject_id, timetable_daily_id, school_div_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id from session where is_deleted = $isDeleted 
            and teacher_id = $teacherId and session_date = '$todayDate' order by session_date asc;";
            $resultListOfTeacherTodaysSessions = mysqli_query($this->con, $queryListOfTeacherTodaysSessions);
            while ($row = mysqli_fetch_array($resultListOfTeacherTodaysSessions)) {
                $subjectId = $row['subject_id'];
                $timetableDailyId = $row['timetable_daily_id'];
                $schoolDivId = $row['school_div_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if ($subjectHasImage > 0) {
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = "";
                } else {
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectImageLink = "";
                }

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $divisionAbb = "";
                } else {
                    $divisionImageLink = "";
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                }

                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                if ($isInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($isOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                $isToday = 1;
                $attendanceState = 0;

                $sessionDate = new DateTime($todayDate);
                $sessionDate = $sessionDate->format('jS F l');

                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
            }

            $key = 'd';
            $response = $general->valSortAsc($response, $key);

            $isClosed = 0;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $queryListOfTeacherUpcomingSessions = "select subject_id, timetable_daily_id, school_div_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id, session_date from session where is_deleted = $isDeleted 
            and teacher_id = $teacherId and session_date > '$todayDate' and is_closed = $isClosed order by session_date asc;";
            $resultListOfTeacherUpcomingSessions = mysqli_query($this->con, $queryListOfTeacherUpcomingSessions);

            while ($row = mysqli_fetch_array($resultListOfTeacherUpcomingSessions)) {
                $subjectId = $row['subject_id'];
                $timetableDailyId = $row['timetable_daily_id'];
                $schoolDivId = $row['school_div_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];
                $sessionDate = $row['session_date'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if ($subjectHasImage > 0) {
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = "";
                } else {
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectImageLink = "";
                }

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $divisionAbb = "";
                } else {
                    $divisionImageLink = "";
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                }

                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                if ($isInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($isOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                $isToday = 0;
                $attendanceState = 0;

                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format('jS F l');

                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
            }

            $queryListOfTeacherUpcomingSessionsHeaders = "select distinct session_date 
            from session where is_deleted = $isDeleted 
            and teacher_id = $teacherId and session_date > '$todayDate' order by session_date asc;";
            $resultListOfTeacherUpcomingSessionsHeaders = mysqli_query($this->con, $queryListOfTeacherUpcomingSessionsHeaders);
            while ($row = mysqli_fetch_array($resultListOfTeacherUpcomingSessionsHeaders)) {
                $sessionDate = $row['session_date'];
                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format('jS F l');
                array_push($responseHeaders, array(
                    '1' => $sessionDate
                ));
            }

            if (isset($response) ||
                isset($responseHeaders)
            ) {
                $json = array('sessions' => $response,
                    'headers' => $responseHeaders);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfDivisionSessions($schoolDivId, $isDeleted)
    {
        try {
            $user = new user();
            $teacher = new teacher();
            $subject = new subject();
            $chapter = new chapter();
            $timetable = new timetable();
            $general = new general();

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $response = array();
            $responseHeaders = array();

            $queryListOfSchoolDivisionTodaysSessions = "select subject_id, timetable_daily_id, teacher_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id from session where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId and session_date = '$todayDate' order by session_date asc;";
            $resultListOfSchoolDivisionTodaysSessions = mysqli_query($this->con, $queryListOfSchoolDivisionTodaysSessions);
            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionTodaysSessions)) {
                $subjectId = $row['subject_id'];
                $timetableDailyId = $row['timetable_daily_id'];
                $teacherId = $row['teacher_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if ($subjectHasImage > 0) {
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                } else {
                    $subjectImageLink = "";
                }
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                if ($teacherHasImage > 0) {
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                } else {
                    $teacherImageLink = "";
                }

                $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                if ($isInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($isOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                $sessionDate = new DateTime($todayDate);
                $sessionDate = $sessionDate->format('jS F l');

                $attendanceState = 0;
                $isToday = 1;

                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $teacherName,
                    '3' => $teacherHasImage,
                    '4' => $teacherImageLink,
                    '5' => $teacherAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
            }

            $key = 'd';
            $response = $general->valSortAsc($response, $key);

            $isClosed = 0;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $queryListOfSchoolDivisionUpcomingSessions = "select subject_id, timetable_daily_id, teacher_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id, session_date from session where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId and session_date > '$todayDate' and is_closed = $isClosed order by session_date asc;";
            $resultListOfSchoolDivisionUpcomingSessions = mysqli_query($this->con, $queryListOfSchoolDivisionUpcomingSessions);

            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionUpcomingSessions)) {
                $subjectId = $row['subject_id'];
                $timetableDailyId = $row['timetable_daily_id'];
                $teacherId = $row['teacher_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];
                $sessionDate = $row['session_date'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                if ($isInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($isOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format('jS F l');

                $attendanceState = 0;
                $isToday = 0;

                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $teacherName,
                    '3' => $teacherHasImage,
                    '4' => $teacherImageLink,
                    '5' => $teacherAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
            }

            $queryListOfSchoolDivisionUpcomingSessionsHeaders = "select distinct session_date from session where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId and session_date > '$todayDate' and is_closed = $isClosed order by session_date asc;";
            $resultListOfSchoolDivisionUpcomingSessionsHeaders = mysqli_query($this->con, $queryListOfSchoolDivisionUpcomingSessionsHeaders);
            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionUpcomingSessionsHeaders)) {
                $sessionDate = $row['session_date'];
                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format('jS F l');
                array_push($responseHeaders, array(
                    '1' => $sessionDate
                ));
            }

            if (isset($response) ||
                isset($responseHeaders)
            ) {
                $json = array('sessions' => $response,
                    'headers' => $responseHeaders);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    public function muteChatSession($sessionId, $muteByUser,
                                    $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $isCreator = 0;
        if ($this->userExistsSessionChat($sessionId, $userPrimeId, $userAccountId, $userSubAccountType)) {
            $sessionChatUserId = $this->getSessionChatUserIdFromUserPrimeId($sessionId, $userPrimeId, $userAccountId, $userSubAccountType);
            try {
                $stmt = $this->con->prepare("UPDATE session_chat_users SET mute_by_user = ?,date_modified = ? 
                WHERE session_chat_users.session_chat_user_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $muteByUser, $dateModified, $sessionChatUserId);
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
        } else {
            if ($this->createSessionChatUser($sessionId, $isCreator, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $sessionChatUserId = $this->getSessionChatUserIdFromUserPrimeId($sessionId, $userPrimeId, $userAccountId, $userSubAccountType);
                try {
                    $stmt = $this->con->prepare("UPDATE session_chat_users SET mute_by_user = ?,date_modified = ? 
                    WHERE session_chat_users.session_chat_user_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("isi", $muteByUser, $dateModified, $sessionChatUserId);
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
            } else {
                return false;
            }
        }
    }

    public function messageChatSession($sessionId, $messageType, $message, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $isCreator = 0;
        $user = new user();
        $userId = $user->getUserIdFromPrimeId($userPrimeId);
        $this->iAmInThisSessionChat($sessionId, $userId, $userPrimeId,
            $userAccountId, $userSubAccountType);

        if ($this->userExistsSessionChat($sessionId, $userPrimeId, $userAccountId, $userSubAccountType)) {
            $sessionChatUserId = $this->getSessionChatUserIdFromUserPrimeId($sessionId, $userPrimeId, $userAccountId, $userSubAccountType);
            try {
                $stmt = $this->con->prepare("INSERT INTO session_chat_messages (session_chat_user_id,message, 
                message_type, date_created,date_modified) VALUES (?,?,?,?,?)");
                $dateCreated = getServerTimeComplete();
                $stmt->bind_param("issss", $sessionChatUserId, $message, $messageType, $dateCreated, $dateCreated);
                if ($stmt->execute()) {
                    $stmt->bind_result($result);
                    $stmt->fetch();
                    $stmt->close();
                    $user = new user();
                    $lastMessage = $user->getLastMessage($message, $messageType);
                    $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                    $lastMessage = $userName . " - " . $lastMessage;
                    $this->addChatMessageCountAndSetLastMessageFromSessionId($lastMessage, $sessionId);
                    $this->setMessageReadCountFromSessionChatUseId($sessionId, $sessionChatUserId);

                    $this->notifySessionChatUsersOfNewChatMessage($sessionId, $sessionChatUserId, $messageType, $message,
                        $lastMessage, $userPrimeId, $userAccountId, $userSubAccountType);

                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            } catch (Exception $e) {
                echo 'Caught exception: ', $e->getMessage(), "\n";
                return false;
            }
        } else {
            if ($this->createSessionChatUser($sessionId, $isCreator, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $sessionChatUserId = $this->getSessionChatUserIdFromUserPrimeId($sessionId, $userPrimeId, $userAccountId, $userSubAccountType);
                try {
                    $stmt = $this->con->prepare("INSERT INTO session_chat_messages (session_chat_user_id,message, 
                message_type, date_created,date_modified) VALUES (?,?,?,?,?)");
                    $dateCreated = getServerTimeComplete();
                    $stmt->bind_param("issss", $sessionChatUserId, $message, $messageType, $dateCreated, $dateCreated);
                    if ($stmt->execute()) {
                        $stmt->bind_result($result);
                        $stmt->fetch();
                        $stmt->close();
                        $user = new user();
                        $lastMessage = $user->getLastMessage($message, $messageType);
                        $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                        $lastMessage = $userName . " - " . $lastMessage;
                        $this->addChatMessageCountAndSetLastMessageFromSessionId($lastMessage, $sessionId);
                        $this->setMessageReadCountFromSessionChatUseId($sessionId, $sessionChatUserId);

                        $this->notifySessionChatUsersOfNewChatMessage($sessionId, $sessionChatUserId, $messageType, $message,
                            $lastMessage, $userPrimeId, $userAccountId, $userSubAccountType);
                        return true;
                    } else {
                        $stmt->close();
                        return false;
                    }
                } catch (Exception $e) {
                    echo 'Caught exception: ', $e->getMessage(), "\n";
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    public function listOfSchoolSessions($schoolId, $isDeleted)
    {
        try {
            $subject = new subject();
            $chapter = new chapter();
            $timetable = new timetable();
            $general = new general();
            $division = new division();

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $response = array();
            $responseHeaders = array();

            $queryListOfTeacherTodaysSessions = "select subject_id, timetable_daily_id, school_div_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id from session where is_deleted = $isDeleted 
            and school_id = $schoolId and session_date = '$todayDate' order by session_date asc;";
            $resultListOfTeacherTodaysSessions = mysqli_query($this->con, $queryListOfTeacherTodaysSessions);
            while ($row = mysqli_fetch_array($resultListOfTeacherTodaysSessions)) {
                $subjectId = $row['subject_id'];
                $timetableDailyId = $row['timetable_daily_id'];
                $schoolDivId = $row['school_div_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if ($subjectHasImage > 0) {
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                } else {
                    $subjectImageLink = "";
                }
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                } else {
                    $divisionImageLink = "";
                }
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                if ($isInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($isOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                $isToday = 1;
                $attendanceState = 0;

                $sessionDate = new DateTime($todayDate);
                $sessionDate = $sessionDate->format('jS F l');

                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
            }

            $key = 'd';
            $response = $general->valSortAsc($response, $key);

            $isClosed = 0;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $queryListOfTeacherUpcomingSessions = "select subject_id, timetable_daily_id, school_div_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id, session_date from session where is_deleted = $isDeleted 
            and school_id = $schoolId and session_date > '$todayDate' and is_closed = $isClosed order by session_date asc;";
            $resultListOfTeacherUpcomingSessions = mysqli_query($this->con, $queryListOfTeacherUpcomingSessions);

            while ($row = mysqli_fetch_array($resultListOfTeacherUpcomingSessions)) {
                $subjectId = $row['subject_id'];
                $timetableDailyId = $row['timetable_daily_id'];
                $schoolDivId = $row['school_div_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];
                $sessionDate = $row['session_date'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                } else {
                    $divisionImageLink = "";
                }

                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                if ($isInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($isOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                $isToday = 0;
                $attendanceState = 0;

                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format('jS F l');

                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
            }

            $queryListOfSchoolUpcomingSessionsHeaders = "select distinct session_date from session 
            where is_deleted = $isDeleted and school_id = $schoolId and session_date > '$todayDate' 
            and is_closed = $isClosed order by session_date asc;";
            $resultListOfSchoolUpcomingSessionsHeaders = mysqli_query($this->con, $queryListOfSchoolUpcomingSessionsHeaders);
            while ($row = mysqli_fetch_array($resultListOfSchoolUpcomingSessionsHeaders)) {
                $sessionDate = $row['session_date'];
                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format('jS F l');
                array_push($responseHeaders, array(
                    '1' => $sessionDate
                ));
            }

            if (isset($response) ||
                isset($responseHeaders)
            ) {
                $json = array('sessions' => $response,
                    'headers' => $responseHeaders);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfClassSessions($schoolClassId, $isDeleted)
    {
        try {
            $queryListOfSchoolDivisions = "select school_div_id from school_div where is_deleted = $isDeleted and school_class_id = $schoolClassId order by date_created desc;";
            $resultListOfSchoolDivisions = mysqli_query($this->con, $queryListOfSchoolDivisions);
            $completeResponseListOfClassTodaysSessions = array();
            $completeResponseListOfClassUpcomingSessions = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolDivisions)) {
                $schoolDivId = $row['school_div_id'];
                /*today's sessions*/
                array_push($completeResponseListOfClassTodaysSessions, $this->todaysDivisionSessions($schoolDivId, $isDeleted));
                /*upcoming*/
                array_push($completeResponseListOfClassUpcomingSessions, $this->upcomingDivisionSessions($schoolDivId, $isDeleted));
            }

            if (isset($completeResponseListOfClassTodaysSessions) &&
                isset($completeResponseListOfClassUpcomingSessions)
            ) {
                $json = array('list_of_school_class_today_sessions' => $completeResponseListOfClassTodaysSessions,
                    'list_of_school_class_upcoming_sessions' => $completeResponseListOfClassUpcomingSessions,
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

    private function createSessionChatUser($sessionId, $isCreator, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $users = new user();
        $schoolId = $users->getSchoolIdFromUserPrimeId($userPrimeId);
        try {
            $stmt = $this->con->prepare("INSERT INTO session_chat_users (school_id, session_id, mute_by_user, is_creator,user_prime_id,
            user_account_id,user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $muteByUser = 0;
            $stmt->bind_param("iiiiiisss", $schoolId, $sessionId, $muteByUser, $isCreator,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    private function createSessionChatMessage($sessionChatUserId, $lastMessage, $messageType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO session_chat_messages (session_chat_user_id, message, message_type,
            date_created,date_modified) VALUES (?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("issss", $sessionChatUserId, $lastMessage,
                $messageType, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    private function getSessionChatUserIdFromUserPrimeId($sessionId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("SELECT session_chat_user_id FROM session_chat_users 
            WHERE session_id = ? AND user_prime_id = ? 
            AND user_account_id = ? AND user_sub_account_type = ?;");
            $stmt->bind_param("iiis", $sessionId, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($stmt->execute()) {
                $stmt->bind_result($sessionChatUserId);
                $stmt->fetch();
                $stmt->close();
                return $sessionChatUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function userExistsSessionChat($sessionId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $stmt = $this->con->prepare("SELECT session_chat_user_id FROM session_chat_users 
        WHERE session_id = ? AND user_prime_id = ? 
            AND user_account_id = ? AND user_sub_account_type = ?;");
        $stmt->bind_param("iiis", $sessionId, $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function listOfDivisionPreviousSessions($schoolDivId, $isDeleted)
    {
        try {
            $user = new user();
            $teacher = new teacher();
            $subject = new subject();
            $chapter = new chapter();
            $timetable = new timetable();

            $response = array();

            $isClosed = 1;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $queryListOfSchoolDivisionUpcomingSessions = "select subject_id, timetable_daily_id, teacher_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id, session_date from session where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId and session_date < '$todayDate' and is_closed = $isClosed order by session_date desc;";
            $resultListOfSchoolDivisionUpcomingSessions = mysqli_query($this->con, $queryListOfSchoolDivisionUpcomingSessions);

            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionUpcomingSessions)) {
                $subjectId = $row['subject_id'];
                $timetableDailyId = $row['timetable_daily_id'];
                $teacherId = $row['teacher_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];
                $sessionDate = $row['session_date'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if ($subjectHasImage > 0) {
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                } else {
                    $subjectImageLink = "";
                }
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                if ($teacherHasImage > 0) {
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                } else {
                    $teacherImageLink = "";
                }

                $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $lectureState = 0;

                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format('jS F l');

                $attendanceState = 0;
                $isToday = 0;
                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $teacherName,
                    '3' => $teacherHasImage,
                    '4' => $teacherImageLink,
                    '5' => $teacherAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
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

    public function listOfTeacherPreviousSessions($userAccountId, $isDeleted)
    {
        try {
            $subject = new subject();
            $chapter = new chapter();
            $timetable = new timetable();
            $division = new division();

            $response = array();
            $isClosed = 1;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $queryListOfSchoolDivisionUpcomingSessions = "select subject_id, timetable_daily_id, school_div_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id, session_date from session where is_deleted = $isDeleted 
            and teacher_id = $userAccountId and session_date < '$todayDate' and is_closed = $isClosed order by session_date desc limit 100;";
            $resultListOfSchoolDivisionUpcomingSessions = mysqli_query($this->con, $queryListOfSchoolDivisionUpcomingSessions);

            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionUpcomingSessions)) {
                $subjectId = $row['subject_id'];
                $timetableDailyId = $row['timetable_daily_id'];
                $schoolDivId = $row['school_div_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];
                $sessionDate = $row['session_date'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if ($subjectHasImage > 0) {
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                } else {
                    $subjectImageLink = "";
                }
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                } else {
                    $divisionImageLink = "";
                }

                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                if ($isInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($isOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format('jS F l');
                $isToday = 0;
                $attendanceState = 0;
                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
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

    public function listOfSchoolPreviousSessions($schoolId, $isDeleted)
    {
        try {
            $subject = new subject();
            $chapter = new chapter();
            $timetable = new timetable();
            $division = new division();

            $response = array();
            $isClosed = 0;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $queryListOfSchoolDivisionUpcomingSessions = "select subject_id, timetable_daily_id, school_div_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id, session_date from session where is_deleted = $isDeleted 
            and school_id = $schoolId and session_date < '$todayDate' and is_closed = $isClosed order by session_date desc;";
            $resultListOfSchoolDivisionUpcomingSessions = mysqli_query($this->con, $queryListOfSchoolDivisionUpcomingSessions);

            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionUpcomingSessions)) {
                $subjectId = $row['subject_id'];
                $timetableDailyId = $row['timetable_daily_id'];
                $schoolDivId = $row['school_div_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];
                $sessionDate = $row['session_date'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if ($subjectHasImage > 0) {
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                } else {
                    $subjectImageLink = "";
                }
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                } else {
                    $divisionImageLink = "";
                }

                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                if ($isInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($isOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format('jS F l');
                $isToday = 0;
                $attendanceState = 0;
                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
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

    public function listOfClassPreviousSessions($schoolClassId, $isDeleted)
    {
        try {
            $user = new user();
            $teacher = new teacher();
            $subject = new subject();
            $chapter = new chapter();
            $timetable = new timetable();
            $general = new general();

            $response = array();

            $isClosed = 1;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $queryListOfSchoolDivisions = "select school_div_id from school_div where is_deleted = $isDeleted 
            and school_class_id = $schoolClassId order by date_created desc;";
            $resultListOfSchoolDivisions = mysqli_query($this->con, $queryListOfSchoolDivisions);

            while ($row = mysqli_fetch_array($resultListOfSchoolDivisions)) {
                $schoolDivId = $row['school_div_id'];
                /*previous*/
                $queryListOfSchoolDivisionUpcomingSessions = "select subject_id, timetable_daily_id, teacher_id, session_created, session_id,
                session_number, title, description, activate_session_chat, chapter_id, session_date from session where is_deleted = $isDeleted 
                and school_div_id = $schoolDivId and session_date < '$todayDate' and is_closed = $isClosed order by session_date desc;";
                $resultListOfSchoolDivisionUpcomingSessions = mysqli_query($this->con, $queryListOfSchoolDivisionUpcomingSessions);

                while ($row = mysqli_fetch_array($resultListOfSchoolDivisionUpcomingSessions)) {
                    $subjectId = $row['subject_id'];
                    $timetableDailyId = $row['timetable_daily_id'];
                    $teacherId = $row['teacher_id'];
                    $sessionCreated = $row['session_created'];
                    $sessionId = $row['session_id'];
                    $sessionNumber = $row['session_number'];
                    $sessionTitle = $row['title'];
                    $sessionDescription = $row['description'];
                    $activateSessionChat = $row['activate_session_chat'];
                    $sessionDate = $row['session_date'];

                    $timeTag = strtotime($sessionDate);

                    $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    if ($subjectHasImage > 0) {
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    } else {
                        $subjectImageLink = "";
                    }
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    if ($teacherHasImage > 0) {
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    } else {
                        $teacherImageLink = "";
                    }

                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                    if ($sessionCreated > 0) {
                        $chapterId = $row['chapter_id'];
                        $chapterSelected = 1;
                        $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                        $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    } else {
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                    }

                    $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    $lectureState = 0;

                    $sessionDate = new DateTime($sessionDate);
                    $sessionDate = $sessionDate->format('jS F l');

                    $attendanceState = 0;
                    $isToday = 0;
                    array_push($response, array(
                        '1' => $sessionId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $sessionNumber,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $periodNumber,
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => $activateSessionChat,
                        'j' => $sessionCreated,
                        'k' => $sessionTitle,
                        'l' => $sessionDescription,
                        'm' => $sessionDate,

                        'n' => $isToday,
                        'o' => $attendanceState,

                        'p' => $timeTag
                    ));
                }
            }

            $response = $general->valSortDes($response, 'p');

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

    public function todaysDivisionSessions($schoolDivId, $isDeleted)
    {
        try {
            $user = new user();
            $todayDate = getTodayDate();
            $teacher = new teacher();
            $subject = new subject();
            $chapter = new chapter();
            $division = new division();
            $timetable = new timetable();

            $queryListOfSchoolDivisionTodaysSessions = "select * from session where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId and session_date = $todayDate;";
            $resultListOfSchoolDivisionTodaysSessions = mysqli_query($this->con, $queryListOfSchoolDivisionTodaysSessions);
            $responseListOfSchoolDivisionTodaysSessions = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionTodaysSessions)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $sessionCreated = $row['session_created'];

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);

                array_push($responseListOfSchoolDivisionTodaysSessions, array(
                    'session_id' => $row['session_id'],
                    'session_date' => $row['session_date'],
                    'session_number' => $row['session_number'],
                    'session_title' => $row['title'],
                    'session_description' => $row['description'],
                    'school_div_id' => $row['school_div_id'],
                    'subject_id' => $row['subject_id'],
                    'teacher_id' => $row['teacher_id'],
                    'timetable_daily_id' => $row['timetable_daily_id'],
                    'start_time' => $startTime,
                    'end_time' => $endTime,
                    'lecture_is_over' => $isOver,
                    'last_message' => $row['last_message'],
                    'session_created' => $sessionCreated,
                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,
                    'activate_session_chat' => $row['activate_session_chat'],
                    'session_chat_room' => $row['session_chat_room'],
                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,
                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,
                    'teacher_name' => $teacherName,
                    'teacher_abb' => $teacherAbb,
                    'teacher_user_prime_id' => $teacherUserPrimeId,
                    'teacher_user_sub_account_type' => $teacherUserSubAccountType,
                    'teacher_has_image' => $teacherHasImage,
                    'teacher_image_link' => $teacherImageLink,
                    'date_created' => $row['date_created'],
                    'date_modified' => $row['date_modified']
                ));
            }

            if (isset($responseListOfSchoolDivisionTodaysSessions)) {
                return $responseListOfSchoolDivisionTodaysSessions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function upcomingDivisionSessions($schoolDivId, $isDeleted)
    {
        try {
            $user = new user();
            $todayDate = getTodayDate();
            $teacher = new teacher();
            $subject = new subject();
            $chapter = new chapter();
            $division = new division();
            $timetable = new timetable();

            $isClosed = 0;

            $queryListOfSchoolDivisionUpcomingSessions = "select * from session where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId and session_date > $todayDate 
            and is_closed = $isClosed order by session_date asc;";
            $resultListOfSchoolDivisionUpcomingSessions = mysqli_query($this->con, $queryListOfSchoolDivisionUpcomingSessions);
            $responseListOfSchoolDivisionUpcomingSessions = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionUpcomingSessions)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $sessionCreated = $row['session_created'];

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);

                array_push($responseListOfSchoolDivisionUpcomingSessions, array(
                    'session_id' => $row['session_id'],
                    'session_date' => $row['session_date'],
                    'session_number' => $row['session_number'],
                    'session_title' => $row['title'],
                    'session_description' => $row['description'],
                    'school_div_id' => $row['school_div_id'],
                    'subject_id' => $row['subject_id'],
                    'teacher_id' => $row['teacher_id'],
                    'timetable_daily_id' => $row['timetable_daily_id'],
                    'start_time' => $startTime,
                    'end_time' => $endTime,
                    'lecture_is_over' => $isOver,
                    'last_message' => $row['last_message'],
                    'session_created' => $sessionCreated,
                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,
                    'activate_session_chat' => $row['activate_session_chat'],
                    'session_chat_room' => $row['session_chat_room'],
                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,
                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,
                    'teacher_name' => $teacherName,
                    'teacher_abb' => $teacherAbb,
                    'teacher_user_prime_id' => $teacherUserPrimeId,
                    'teacher_user_sub_account_type' => $teacherUserSubAccountType,
                    'teacher_has_image' => $teacherHasImage,
                    'teacher_image_link' => $teacherImageLink,
                    'date_created' => $row['date_created'],
                    'date_modified' => $row['date_modified']
                ));
            }

            /*function compare_session_date($a, $b)
            {
                return strnatcmp($a['session_date'], $b['session_date']);
            }

            usort($responseListOfSchoolDivisionUpcomingSessions, 'compare_session_date');*/

            if (isset($responseListOfSchoolDivisionUpcomingSessions)) {
                return $responseListOfSchoolDivisionUpcomingSessions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function previousDivisionSessions($schoolDivId, $isDeleted)
    {
        try {
            $user = new user();
            $teacher = new teacher();
            $subject = new subject();
            $chapter = new chapter();
            $division = new division();
            $timetable = new timetable();

            $isClosed = 1;

            $queryListOfSchoolDivisionPreviousSessions = "select * from session where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId and is_closed = $isClosed
            order by session_date desc;";
            $resultListOfSchoolDivisionPreviousSessions = mysqli_query($this->con, $queryListOfSchoolDivisionPreviousSessions);
            $responseListOfSchoolDivisionPreviousSessions = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionPreviousSessions)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $sessionCreated = $row['session_created'];

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);

                array_push($responseListOfSchoolDivisionPreviousSessions, array(
                    'session_id' => $row['session_id'],
                    'session_date' => $row['session_date'],
                    'session_number' => $row['session_number'],
                    'session_title' => $row['title'],
                    'session_description' => $row['description'],
                    'school_div_id' => $row['school_div_id'],
                    'subject_id' => $row['subject_id'],
                    'teacher_id' => $row['teacher_id'],
                    'timetable_daily_id' => $row['timetable_daily_id'],
                    'start_time' => $startTime,
                    'end_time' => $endTime,
                    'lecture_is_over' => $isOver,
                    'last_message' => $row['last_message'],
                    'session_created' => $sessionCreated,
                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,
                    'activate_session_chat' => $row['activate_session_chat'],
                    'session_chat_room' => $row['session_chat_room'],
                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,
                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,
                    'teacher_name' => $teacherName,
                    'teacher_abb' => $teacherAbb,
                    'teacher_user_prime_id' => $teacherUserPrimeId,
                    'teacher_user_sub_account_type' => $teacherUserSubAccountType,
                    'teacher_has_image' => $teacherHasImage,
                    'teacher_image_link' => $teacherImageLink,
                    'date_created' => $row['date_created'],
                    'date_modified' => $row['date_modified']
                ));
            }

            /*function compare_session_date($a, $b)
            {
                return strnatcmp($a['session_date'], $b['session_date']);
            }

            usort($responseListOfSchoolDivisionPreviousSessions, 'compare_session_date');*/

            if (isset($responseListOfSchoolDivisionPreviousSessions)) {
                return $responseListOfSchoolDivisionPreviousSessions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function addChatMessageCountAndSetLastMessageFromSessionId($lastMessage, $sessionId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE session SET session_chat_message_count = 
            (session_chat_message_count + 1),date_modified = ?,last_message = ? 
            WHERE session.session_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sis", $dateModified, $sessionId, $lastMessage);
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

    public function iAmInThisSessionChat($sessionId, $userId, $userPrimeId,
                                         $userAccountId, $userSubAccountType)
    {
        $user = new user();

        $userOnline = true;
        $activityTag = "session_chat_activity";
        $activitySubTag = "session_id_" . $sessionId;
        $sessionChatUserId = $this->getSessionChatUserIdFromUserPrimeId($sessionId, $userPrimeId, $userAccountId, $userSubAccountType);
        $this->setMessageReadCountFromSessionChatUseId($sessionId, $sessionChatUserId);
        $user->setActivitySubTagFromUserId($activitySubTag, $userId);
        $user->setActivityTagFromUserId($activityTag, $userId);
        $user->setUserOnline($userId, $userOnline);
        return true;
    }

    public function updateSessionFromTimetableDailyId($timetableDailyId, $startTime,
                                                      $teacherId, $subjectId, $isBreak, $isDeleted)
    {
        $timetable = new timetable();
        $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
        $schoolId = $timetable->getSchoolIdFromTimetableId($timetableId);
        $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);

        if ($this->checkIfNonDeletedTimetableDailyIdExistsInSession($timetableDailyId)) {
            $sessionId = $this->getSessionIdFromTimetableDailyId($timetableDailyId);
            if ($isBreak > 0) {
                if ($this->deleteSession($sessionId)) {
                    $this->reAllotSessionNumbersFromSubjectIdSchoolDivIdAndSchoolId($subjectId, $schoolDivId, $schoolId);
                    return true;
                } else {
                    return false;
                }
            } else if ($isDeleted > 0) {
                if ($this->deleteSession($sessionId)) {
                    $this->reAllotSessionNumbersFromSubjectIdSchoolDivIdAndSchoolId($subjectId, $schoolDivId, $schoolId);
                    return true;
                } else {
                    return false;
                }
            } else {
                $sessionDate = $startTime;
                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format("Y-m-d");
                $sessionNumber = $timetable->getSessionNumberFromTimetableDailyIdSubjectIdAndSchoolDivId($timetableDailyId,
                    $subjectId, $schoolDivId, $schoolId);
                $stmt = $this->con->prepare("UPDATE session SET school_div_id = ?, subject_id = ?, teacher_id = ?, 
                session_date = ?,session_number = ?,date_modified = ? WHERE session.session_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("iiisisi", $schoolDivId, $subjectId, $teacherId, $sessionDate, $sessionNumber,
                    $dateModified, $sessionId);
                if ($stmt->execute()) {
                    $stmt->close();
                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            }
        } else {
            if ($isBreak > 0) {
                return false;
            } else {
                if ($isDeleted > 0) {
                    return false;
                } else {
                    $timetable = new timetable();
                    $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
                    $schoolId = $timetable->getSchoolIdFromTimetableId($timetableId);
                    $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);
                    $sessionDate = $startTime;
                    $sessionDate = new DateTime($sessionDate);
                    $sessionDate = $sessionDate->format("Y-m-d");
                    $sessionNumber = $timetable->getSessionNumberFromTimetableDailyIdSubjectIdAndSchoolDivId($timetableDailyId, $subjectId, $schoolDivId, $schoolId);
                    if ($this->createSession($schoolId, $sessionDate, $sessionNumber, $schoolDivId, $subjectId, $teacherId, $timetableDailyId)) {
                        $this->reAllotSessionNumbersFromSubjectIdSchoolDivIdAndSchoolId($subjectId, $schoolDivId, $schoolId);
                        return true;
                    } else {
                        return false;
                    }
                }
            }
        }
    }

    private function deleteSession($sessionId)
    {
        /*If session was activate .. inform teacher*/
        if ($this->getIsClosedFromSessionId($sessionId) > 0) {
            return false;
        } else {
            $isDeleted = 1;
            if ($this->setIsDeletedFromSessionId($isDeleted, $sessionId)) {
                if ($this->getSessionCreatedFromSessionId($sessionId) > 0) {
                    $this->notifyTeacherThatSessionWasDeletedFromSessionId($sessionId);
                    return true;
                } else {
                    return true;
                }
            } else {
                return false;
            }
        }
    }

    public function checkIfNonDeletedTimetableDailyIdExistsInSession($timetableDailyId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT session_id FROM session WHERE timetable_daily_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $timetableDailyId, $isDeleted);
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

    private function reAllotSessionNumbersFromSubjectIdSchoolDivIdAndSchoolId($subjectId, $schoolDivId, $schoolId)
    {
        try {
            $timetable = new timetable();
            $isDeleted = 0;
            $queryListOfSessions = "select session_id, session_number, timetable_daily_id from session 
            where is_deleted = $isDeleted and school_div_id = $schoolDivId
            and subject_id = $subjectId and school_id = $schoolId order by session_number asc;";
            $resultListOfSessions = mysqli_query($this->con, $queryListOfSessions);
            $iterator = 1;
            while ($row = mysqli_fetch_array($resultListOfSessions)) {
                $sessionId = $row['session_id'];
                $currentSessionNumber = $row['session_number'];
                $currentTimetableDailyId = $row['timetable_daily_id'];
                if ($timetable->getSessionNumberFromTimetableDailyIdSubjectIdAndSchoolDivId($currentTimetableDailyId,
                        $subjectId, $schoolDivId, $schoolId) == $currentSessionNumber) {
                    /*Do nothing*/
                } else {
                    $this->setSessionNumberFromSessionId($iterator, $sessionId);
                }
                $iterator++;
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function timetableDailyIdIsLiveCheckIfThereIsSessionChatAndDealWithIt($timetableDailyId)
    {
        if ($this->checkIfNonDeletedTimetableDailyIdExistsInSession($timetableDailyId)) {
            $sessionId = $this->getSessionIdFromTimetableDailyId($timetableDailyId);
            if ($this->getActivateSessionChatFromSessionId($sessionId) > 0) {
                $attendance = new attendance();
                $school = new school();
                $student = new student();
                $user = new user();
                $subject = new subject();
                $division = new division();
                $timetable = new timetable();
                $teacher = new teacher();

                $attendancePeriodId = $attendance->getAttendancePeriodIdFromTimetableDailyId($timetableDailyId);
                $schoolId = $attendance->getSchoolIdFromAttendancePeriodId($attendancePeriodId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

                $subjectId = $this->getSubjectIdFromSessionId($sessionId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $teacherId = $this->getTeacherIdFromSessionId($sessionId);
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);

                $schoolDivId = $this->getSchoolDivIdFromSessionId($sessionId);
                $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                $title = $this->getSessionTitleFromSessionId($sessionId);
                $description = $this->getSessionDescriptionFromSessionId($sessionId);

                $timetableDailyId = $this->getTimetableDailyIdFromSessionId($sessionId);
                $timeStart = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $timeStart = new DateTime($timeStart);

                $date = $timeStart->format('jS l F');

                $timeStart = $timeStart->format('h i A');

                $timeEnd = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $timeEnd = new DateTime($timeEnd);
                $timeEnd = $timeEnd->format('h i A');

                if ($subject->getSubjectHasImageFromSubjectId($subjectId) > 0) {
                    $hasLargeIcon = true;
                    $largeIconLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                } else {
                    $hasLargeIcon = false;
                    $largeIconLink = "";
                }

                $contentTitle = "Lecture chat is now active !";
                $contentText = $subjectTitle . "'s lecture being conducted by teacher " . $teacherName . " has an active lecture chat. 
                Please open the app and navigate to the lecture section, To follow along.";

                $lines = array();
                $lines[0] = $contentTitle;
                $lines[1] = "Subject - " . $subjectTitle;
                $lines[2] = "Teacher - " . $teacherName;
                $lines[3] = "Date - " . $date;
                $lines[4] = "Start time - " . $timeStart;
                $lines[5] = "End time - " . $timeEnd;
                $lines[6] = "Title - " . $title;
                $lines[7] = "Description - " . $description;

                /*Add students*/
                $isDeleted = 0;
                $queryListOfSessionsStudents = "select student_id from attendance_period_student_list where is_deleted = $isDeleted and 
                attendance_period_id = $attendancePeriodId order by date_created asc;";
                $resultListOfSessionsStudents = mysqli_query($this->con, $queryListOfSessionsStudents);
                while ($row = mysqli_fetch_array($resultListOfSessionsStudents)) {
                    $isCreator = 0;
                    $studentId = $row['student_id'];
                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                    $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
                    $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                    $this->createSessionChatUser($sessionId, $isCreator, $studentUserPrimeId, $studentId, $studentUserSubAccountType);

                    /*Notify Students*/
                    $this->notifyStudentsThatLectureChatIsActive($schoolId, $schoolTitle, $contentTitle, $contentText,
                        $lines, $hasLargeIcon, $largeIconLink, $studentUserId, $studentUserPrimeId, $studentId,
                        $studentUserSubAccountType);
                }

                /*Notify teacher of active lecture chat*/
                $teacherId = $this->getTeacherIdFromSessionId($sessionId);
                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

                $contentText = $subjectTitle . "'s lecture being conducted by you in division " . $schoolDivisionName . " has an active lecture chat. 
                Please open the app and navigate to the lecture section to use this feature.";

                $this->notifyStudentsThatLectureChatIsActive($schoolId, $schoolTitle, $contentTitle, $contentText,
                    $lines, $hasLargeIcon, $largeIconLink, $teacherUserId, $teacherUserPrimeId, $teacherId,
                    $teacherUserSubAccountType);

                return true;
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    private function notifyTeacherThatSessionWasDeletedFromSessionId($sessionId)
    {
        $user = new user();
        $teacher = new teacher();
        $subject = new subject();
        $division = new division();
        $timetable = new timetable();
        $school = new school();
        $typeId = "session_cancelled";
        $userIsPrime = true;
        $sendSms = false;
        $smsText = "";

        $teacherId = $this->getTeacherIdFromSessionId($sessionId);
        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
        $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);
        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

        $schoolId = $user->getSchoolIdFromUserPrimeId($teacherUserPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $subjectId = $this->getSubjectIdFromSessionId($sessionId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

        $schoolDivId = $this->getSchoolDivIdFromSessionId($sessionId);
        $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

        $title = $this->getSessionTitleFromSessionId($sessionId);
        $description = $this->getSessionDescriptionFromSessionId($sessionId);

        $timetableDailyId = $this->getTimetableDailyIdFromSessionId($sessionId);
        $timeStart = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
        $timeStart = new DateTime($timeStart);

        $date = $timeStart->format('jS l F');

        $timeStart = $timeStart->format('h i A');

        $timeEnd = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
        $timeEnd = new DateTime($timeEnd);
        $timeEnd = $timeEnd->format('h i A');

        if ($division->getDivisionHasImageFromSchoolDivisionId($schoolDivId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $contentTitle = "Session cancelled !";
        $contentText = "Session cancelled - " . $date . "'s " . $subjectTitle . " session in class " . $schoolDivisionName . " has been cancelled. Please adjust your sessions accordingly.";

        $lines = array();
        $lines[0] = $contentTitle;
        $lines[1] = "Subject - " . $subjectTitle;
        $lines[2] = "Division - " . $schoolDivisionName;
        $lines[3] = "Date - " . $date;
        $lines[4] = "Start time - " . $timeStart;
        $lines[5] = "End time - " . $timeEnd;
        $lines[6] = "Title - " . $title;
        $lines[7] = "Description - " . $description;

        $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $sendSms,
            $smsText, $contentTitle, $contentText,
            $lines, $hasLargeIcon, $largeIconLink, $teacherUserId, $userIsPrime,
            $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
    }

    private function notifyStudentsThatLectureChatIsActive($schoolId, $schoolTitle, $contentTitle, $contentText,
                                                           $lines, $hasLargeIcon, $largeIconLink, $studentUserId, $studentUserPrimeId, $studentId,
                                                           $studentUserSubAccountType)
    {
        $typeId = "lecture_chat_is_active";
        $userIsPrime = true;
        $sendSms = false;
        $smsText = "";

        $this->sendInBoxNotification($typeId, $schoolId, $schoolTitle, $sendSms,
            $smsText, $contentTitle, $contentText,
            $lines, $hasLargeIcon, $largeIconLink, $studentUserId, $userIsPrime,
            $studentUserPrimeId, $studentId, $studentUserSubAccountType);
    }


    public function sendInBoxNotification($typeId, $schoolId, $schoolTitle, $sendSms,
                                          $smsText, $contentTitle, $contentText,
                                          $lines, $hasLargeIcon, $largeIconLink, $userId, $userIsPrime,
                                          $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $notification = new notifications();
            $isDismissible = 1;
            $dateExpiry = getServerTimeComplete();
            $activityTag = "";
            $largeIconAbb = "Se";

            $badgeNumber = 0;
            $launchActivity = "SplashActivity";
            $notificationChannelId = "important";
            $groupTag = "session";
            $notificationType = 3; // inbox-style
            $imageLink = "";
            $bigText = "";
            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
                $userId, $userPrimeId, $userAccountId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setMessageReadCountFromSessionChatUseId($sessionId, $sessionChatUserId)
    {
        try {
            $totalMessageCount = $this->getSessionChatMessageCountFromSessionId($sessionId);
            $stmt = $this->con->prepare("UPDATE session_chat_users SET message_read_count = ?,date_modified = ? 
            WHERE session_chat_users.session_chat_user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $totalMessageCount, $dateModified, $sessionChatUserId);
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

    private function notifySessionChatUsersOfNewChatMessage($sessionId, $sessionChatUserId, $messageType,
                                                            $message, $lastMessage, $userPrimeId,
                                                            $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $activitySubTag = "session_id_" . $sessionId;
        $chatTitle = $this->getSessionTitleFromSessionId($sessionId);
        $contentTitle = $chatTitle . " - New message";
        $contentText = $lastMessage;
        if (strcasecmp($messageType, 'image') == 0) {
            $messageHasImage = 1;
            $messageImageLink = $message;
        } else {
            $messageHasImage = 0;
            $messageImageLink = "";
        }

        if ($user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType)) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $queryListOfChatUsers = "select mute_by_user, session_chat_user_id, user_prime_id, 
        user_account_id, user_sub_account_type from session_chat_users where session_id = $sessionId 
        order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $muteByUser = $row['mute_by_user'];
            if ($muteByUser > 0) {
                /*Do nothing*/
            } else {
                $sessionChatCurrentUserId = $row['session_chat_user_id'];
                if ($sessionChatUserId == $sessionChatCurrentUserId) {
                    /*Do nothing */
                } else {
                    $chatUserPrimeId = $row['user_prime_id'];
                    $chatUserAccountId = $row['user_account_id'];
                    $chatUserSubAccountType = $row['user_sub_account_type'];
                    $chatUserUserId = $user->getUserIdFromPrimeId($chatUserPrimeId);
                    $currentUserActivitySubTag = $user->getActivitySubTagFromUserId($chatUserUserId);
                    $currentUserIsPrime = true;

                    if ($user->isUserOnline($chatUserUserId)) {
                        if (strcasecmp($currentUserActivitySubTag, $activitySubTag) == 0) {
                            /*Do nothing*/
                        } else {
                            $this->sendNotificationNewMessage($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                                $messageHasImage, $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                                $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                        }
                    } else {
                        $this->sendNotificationNewMessage($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                            $messageHasImage, $messageImageLink, $chatUserUserId, $currentUserIsPrime,
                            $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType);
                    }
                }
            }
        }
    }

    private function sendNotificationNewMessage($contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                                                $messageHasImage, $messageImageLink, $chatUserUserId,
                                                $currentUserIsPrime, $chatUserPrimeId,
                                                $chatUserAccountId, $chatUserSubAccountType)
    {
        /* SMS NOT SENT */
        $typeId = "new_lecture_chat_message";
        $user = new user();
        $school = new school();

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Se";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $lines = array();
        $groupTag = "session";

        if ($messageHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $messageImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";
        if ($currentUserIsPrime) {
            $schoolId = $user->getSchoolIdFromUserPrimeId($chatUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        } else {
            $schoolId = 0;
            $schoolTitle = "";
        }

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $currentUserIsPrime,
            $chatUserUserId, $chatUserPrimeId, $chatUserAccountId, $chatUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    public function getCheckIfNextSessionExistsFromSessionId($sessionId)
    {
        try {
            $sessionNumber = $this->getSessionNumberFromSessionId($sessionId);
            $sessionNumber = $sessionNumber + 1;
            $schoolDivId = $this->getSchoolDivIdFromSessionId($sessionId);
            $subjectId = $this->getSubjectIdFromSessionId($sessionId);
            $isDeleted = 0;

            $stmt = $this->con->prepare("SELECT session_id FROM session WHERE school_div_id = ? AND is_deleted = ?
            AND subject_id = ? AND session_number = ?;");
            $stmt->bind_param("iiii", $schoolDivId, $isDeleted, $subjectId, $sessionNumber);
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

    public function getNextSessionIdFromSessionId($sessionId)
    {
        try {
            $sessionNumber = $this->getSessionNumberFromSessionId($sessionId);
            $sessionNumber = $sessionNumber + 1;
            $schoolDivId = $this->getSchoolDivIdFromSessionId($sessionId);
            $subjectId = $this->getSubjectIdFromSessionId($sessionId);
            $isDeleted = 0;

            $stmt = $this->con->prepare("SELECT session_id FROM session WHERE school_div_id = ? AND is_deleted = ?
            AND subject_id = ? AND session_number = ?;");
            $stmt->bind_param("iiii", $schoolDivId, $isDeleted, $subjectId, $sessionNumber);
            if ($stmt->execute()) {
                $stmt->bind_result($sessionChatUserId);
                $stmt->fetch();
                $stmt->close();
                return $sessionChatUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualSession($sessionId,$userAccountId,$userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("SELECT session_id, school_id, subject_id,
            school_div_id, teacher_id, session_number, title, description,
            is_closed, activate_session_chat, session_chat_room, session_created, timetable_daily_id, 
            chapter_id, is_deleted, has_pop_quiz, pop_quiz_closed, has_video_lecture, has_video_lecture_quiz,
            video_lecture_quiz_number_of_questions, video_lecture_status, video_lecture_quiz_status
            FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($sessionId, $schoolId, $subjectId, $schoolDivId,
                    $teacherId, $sessionNumber, $sessionTitle, $sessionDescription,
                    $isClosed, $activateSessionChat, $sessionChatRoom, $sessionCreated,
                    $timetableDailyId, $chapterId, $isDeleted, $hasPopQuiz, $popQuizClosed,
                    $hasVideoLecture, $hasVideoLectureQuiz, $numberOfQuestionsVideoLectureQuiz,
                    $videoLectureStatus, $videoQuizLectureStatus);
                $stmt->fetch();

                $school = new school();
                $division = new division();
                $classroom = new classroom();
                $subject = new subject();
                $teacher = new teacher();
                $timetable = new timetable();
                $chapter = new chapter();
                $user = new user();
                $quiz = new quiz();


                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                if ($schoolHasImage > 0) {
                    $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    $schoolAbb = "";
                } else {
                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                    $schoolImageLink = "";
                }


                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if ($subjectHasImage > 0) {
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = "";
                } else {
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectImageLink = "";
                }

                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($divisionHasImage > 0) {
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $divisionAbb = "";
                } else {
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $divisionImageLink = "";
                }


                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                if ($teacherHasImage > 0) {
                    $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                    $teacherAbb = "";
                } else {
                    $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                    $teacherImageLink = "";
                }


                $classroomId = $timetable->getClassRoomLocationIdFromTimetableDailyId($timetableDailyId);
                $classroomTitle = $classroom->getClassroomTitleFromClassroomId($classroomId);
                $classroomHasImage = $classroom->getClassroomHasImageFromClassroomId($classroomId);
                if ($classroomHasImage > 0) {
                    $classroomImageLink = $classroom->getClassroomImageLinkFromClassroomId($classroomId);
                    $classroomAbb = "";
                } else {
                    $classroomAbb = $classroom->getClassroomAbbFromClassroomId($classroomId);
                    $classroomImageLink = "";
                }

                $classroomFloor = $classroom->getFloorFromClassroomId($classroomId);

                $lectureIsInProcess = $timetable->getLectureIsInProcessFromTimetableDailyId($timetableDailyId);
                $lectureIsOver = $timetable->getLectureIsOverFromTimetableDailyId($timetableDailyId);
                $lectureStartTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);

                $startTime = strtotime($lectureStartTime);
                $timeRightNow = getServerTimeComplete();

                $sessionDate = $lectureStartTime;
                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format('g:i a, jS F l');

                if ($lectureIsOver > 0) {
                    $startTimeMilli = 0;
                    $lectureTimeStamp = getTimeAgo($lectureStartTime);
                } else {
                    if ($lectureIsInProcess > 0) {
                        $startTimeMilli = 0;
                        $lectureTimeStamp = "";
                    } else {
                        $rightNow = strtotime($timeRightNow);
                        $startTimeMilli = $startTime - $rightNow;
                        $startTimeMilli = $startTimeMilli * 1000;
                        $lectureTimeStamp = "";
                    }
                }

                if ($sessionCreated > 0) {
                    $chapterName = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterId = 0;
                    $chapterName = "";
                    $chapterPosition = 0;
                }

                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                if (strcasecmp($userAccountType, 'student') == 0) {
                    if($popQuizClosed > 0){
                        $quizActive = 0;
                    }else{
                        $quizActive = 1;
                    }

                    if($quizActive > 0){
                        if($quiz->checkStudentExistsInPopQuizNonDeletedFromSessionId($sessionId, $userAccountId)){
                            $popQuizId = $quiz->getNonDeletedPopQuizIdFromSessionId($sessionId, $userAccountId);
                            $quizTaken = $quiz->getQuizTakenFromPopQuizId($popQuizId);
                            if($quizTaken > 0){
                                $quizActive = 0;
                            }else{
                                $quizActive = 1;
                            }
                        }
                    }else{
                        $quizActive = 0;
                    }
                }else{
                    $quizActive = 0;
                }

                $returnArray["1"] = (int) $sessionId;
                $returnArray["2"] = (int) $isDeleted;

                $returnArray["3"] = (int) $schoolId;
                $returnArray["4"] = $schoolName;
                $returnArray["5"] = $schoolAbb;
                $returnArray["6"] = (int) $schoolHasImage;
                $returnArray["7"] = $schoolImageLink;

                $returnArray["8"] = $classroomTitle;
                $returnArray["9"] = (int) $classroomHasImage;
                $returnArray["a"] = $classroomImageLink;
                $returnArray["b"] = $classroomAbb;

                $returnArray["c"] = $subjectTitle;
                $returnArray["d"] = (int) $subjectHasImage;
                $returnArray["e"] = $subjectImageLink;
                $returnArray["f"] = $subjectAbb;

                $returnArray["g"] = $divisionName;
                $returnArray["h"] = (int) $divisionHasImage;
                $returnArray["i"] = $divisionImageLink;
                $returnArray["j"] = $divisionAbb;

                $returnArray["k"] = $teacherName;
                $returnArray["l"] = (int) $teacherHasImage;
                $returnArray["m"] = $teacherImageLink;
                $returnArray["n"] = $teacherAbb;
                $returnArray["o"] = $teacherUserSubAccountType;

                $returnArray["p"] = $sessionDate;
                $returnArray["q"] = $sessionNumber;
                $returnArray["r"] = $sessionTitle;
                $returnArray["s"] = $sessionDescription;

                $returnArray["t"] = (int) $isClosed;
                $returnArray["u"] = (int) $activateSessionChat;
                $returnArray["v"] = $sessionChatRoom;
                $returnArray["w"] = (int) $sessionCreated;

                $returnArray["x"] = (int) $chapterId;
                $returnArray["y"] = $chapterName;
                $returnArray["z"] = $chapterPosition;

                $returnArray["a8"] = (int) $lectureIsInProcess;
                $returnArray["a9"] = (int) $lectureIsOver;
                $returnArray["b1"] = $startTimeMilli;
                $returnArray["b2"] = $lectureTimeStamp;
                $returnArray["b3"] = $classroomFloor;
                $returnArray["b4"] = (int) $subjectId;
                $returnArray["b5"] = (int) $hasPopQuiz;
                $returnArray["b6"] = (int) $quizActive;

                $divisionHasVideoLectureQuizGroups = 0;

                $returnArray["b7"] = (int) $hasVideoLecture;
                $returnArray["b8"] = (int) $hasVideoLectureQuiz;
                $returnArray["b9"] = (int) $numberOfQuestionsVideoLectureQuiz;
                $returnArray["c1"] = (int) $divisionHasVideoLectureQuizGroups; /*TODO*/
                $returnArray["c2"] = (int) $videoLectureStatus;
                $returnArray["c3"] = (int) $videoQuizLectureStatus;

                $stmt->close();
                return $returnArray;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentSessions($userAccountId, $schoolDivId, $isDeleted)
    {
        try {
            $user = new user();
            $teacher = new teacher();
            $subject = new subject();
            $chapter = new chapter();
            $timetable = new timetable();
            $general = new general();

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $response = array();
            $responseHeaders = array();

            $queryListOfSchoolDivisionTodaysSessions = "select subject_id, timetable_daily_id, teacher_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id from session where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId and session_date = '$todayDate' order by session_date asc;";
            $resultListOfSchoolDivisionTodaysSessions = mysqli_query($this->con, $queryListOfSchoolDivisionTodaysSessions);
            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionTodaysSessions)) {
                $subjectId = $row['subject_id'];
                if ($subject->studentHasTheSubject($subjectId, $userAccountId)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $teacherId = $row['teacher_id'];
                    $sessionCreated = $row['session_created'];
                    $sessionId = $row['session_id'];
                    $sessionNumber = $row['session_number'];
                    $sessionTitle = $row['title'];
                    $sessionDescription = $row['description'];
                    $activateSessionChat = $row['activate_session_chat'];

                    $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    if ($subjectHasImage > 0) {
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    } else {
                        $subjectImageLink = "";
                    }
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    if ($teacherHasImage > 0) {
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    } else {
                        $teacherImageLink = "";
                    }

                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                    if ($sessionCreated > 0) {
                        $chapterId = $row['chapter_id'];
                        $chapterSelected = 1;
                        $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                        $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    } else {
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                    }

                    $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                    $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $sessionDate = new DateTime($todayDate);
                    $sessionDate = $sessionDate->format('jS F l');

                    $attendanceState = 0;
                    $isToday = 1;

                    array_push($response, array(
                        '1' => $sessionId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $sessionNumber,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $periodNumber,
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => $activateSessionChat,
                        'j' => $sessionCreated,
                        'k' => $sessionTitle,
                        'l' => $sessionDescription,
                        'm' => $sessionDate,

                        'n' => $isToday,
                        'o' => $attendanceState
                    ));
                }
            }

            $key = 'd';
            $response = $general->valSortAsc($response, $key);

            $isClosed = 0;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $queryListOfSchoolDivisionUpcomingSessions = "select subject_id, timetable_daily_id, teacher_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id, session_date from session where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId and session_date > '$todayDate' and is_closed = $isClosed order by session_date asc;";
            $resultListOfSchoolDivisionUpcomingSessions = mysqli_query($this->con, $queryListOfSchoolDivisionUpcomingSessions);

            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionUpcomingSessions)) {
                $subjectId = $row['subject_id'];
                if ($subject->studentHasTheSubject($subjectId, $userAccountId)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $teacherId = $row['teacher_id'];
                    $sessionCreated = $row['session_created'];
                    $sessionId = $row['session_id'];
                    $sessionNumber = $row['session_number'];
                    $sessionTitle = $row['title'];
                    $sessionDescription = $row['description'];
                    $activateSessionChat = $row['activate_session_chat'];
                    $sessionDate = $row['session_date'];

                    $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                    if ($sessionCreated > 0) {
                        $chapterId = $row['chapter_id'];
                        $chapterSelected = 1;
                        $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                        $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    } else {
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                    }

                    $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                    $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                    if ($isInProcess > 0) {
                        $lectureState = 1;
                    } else {
                        if ($isOver > 0) {
                            $lectureState = 0;
                        } else {
                            $lectureState = 2;
                        }
                    }

                    $sessionDate = new DateTime($sessionDate);
                    $sessionDate = $sessionDate->format('jS F l');

                    $attendanceState = 0;
                    $isToday = 0;

                    array_push($response, array(
                        '1' => $sessionId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $sessionNumber,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $periodNumber,
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => $activateSessionChat,
                        'j' => $sessionCreated,
                        'k' => $sessionTitle,
                        'l' => $sessionDescription,
                        'm' => $sessionDate,

                        'n' => $isToday,
                        'o' => $attendanceState
                    ));
                }
            }

            $queryListOfSchoolDivisionUpcomingSessionsHeaders = "select distinct session_date from session where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId and session_date > '$todayDate' and is_closed = $isClosed order by session_date asc;";
            $resultListOfSchoolDivisionUpcomingSessionsHeaders = mysqli_query($this->con, $queryListOfSchoolDivisionUpcomingSessionsHeaders);
            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionUpcomingSessionsHeaders)) {
                $sessionDate = $row['session_date'];
                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format('jS F l');
                array_push($responseHeaders, array(
                    '1' => $sessionDate
                ));
            }

            if (isset($response) ||
                isset($responseHeaders)
            ) {
                $json = array('sessions' => $response,
                    'headers' => $responseHeaders);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentPreviousSessions($studentId, $schoolDivId, $isDeleted)
    {
        try {
            $user = new user();
            $teacher = new teacher();
            $subject = new subject();
            $chapter = new chapter();
            $timetable = new timetable();
            $attendance = new attendance();

            $response = array();

            $isClosed = 1;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $queryListOfSchoolDivisionUpcomingSessions = "select subject_id, timetable_daily_id, teacher_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id, session_date from session where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId and session_date < '$todayDate' and is_closed = $isClosed order by session_date desc;";
            $resultListOfSchoolDivisionUpcomingSessions = mysqli_query($this->con, $queryListOfSchoolDivisionUpcomingSessions);

            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionUpcomingSessions)) {
                $subjectId = $row['subject_id'];
                if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $teacherId = $row['teacher_id'];
                    $sessionCreated = $row['session_created'];
                    $sessionId = $row['session_id'];
                    $sessionNumber = $row['session_number'];
                    $sessionTitle = $row['title'];
                    $sessionDescription = $row['description'];
                    $activateSessionChat = $row['activate_session_chat'];
                    $sessionDate = $row['session_date'];

                    $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    if ($subjectHasImage > 0) {
                        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    } else {
                        $subjectImageLink = "";
                    }
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    if ($teacherHasImage > 0) {
                        $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    } else {
                        $teacherImageLink = "";
                    }

                    $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                    $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                    if ($sessionCreated > 0) {
                        $chapterId = $row['chapter_id'];
                        $chapterSelected = 1;
                        $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                        $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    } else {
                        $chapterSelected = 0;
                        $chapterTitle = "";
                        $chapterPosition = 0;
                    }

                    $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                    $startTime = new DateTime($startTime);
                    $startTime = $startTime->format('g i a');

                    $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                    $endTime = new DateTime($endTime);
                    $endTime = $endTime->format('g i a');

                    $lectureState = 0;

                    $sessionDate = new DateTime($sessionDate);
                    $sessionDate = $sessionDate->format('jS F l');

                    $attendanceState = $attendance->getAttendanceStateFromTimetableDailyIdAndStudentId($studentId, $timetableDailyId);
                    $isToday = 0;
                    array_push($response, array(
                        '1' => $sessionId,

                        '2' => $teacherName,
                        '3' => $teacherHasImage,
                        '4' => $teacherImageLink,
                        '5' => $teacherAbb,

                        '6' => $subjectTitle,
                        '7' => $subjectHasImage,
                        '8' => $subjectImageLink,
                        '9' => $subjectAbb,

                        'a' => $sessionNumber,
                        'b' => $startTime,
                        'c' => $endTime,
                        'd' => $periodNumber,
                        'e' => $lectureState,

                        'f' => $chapterSelected,
                        'g' => $chapterTitle,
                        'h' => $chapterPosition,

                        'i' => $activateSessionChat,
                        'j' => $sessionCreated,
                        'k' => $sessionTitle,
                        'l' => $sessionDescription,
                        'm' => $sessionDate,

                        'n' => $isToday,
                        'o' => $attendanceState
                    ));
                }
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

    public function selectSchoolTeacherNextSessions($schoolId, $userAccountId,
                                                    $subjectId, $schoolDivId)
    {
        try {
            $timetable = new timetable();

            $isDeleted = 0;
            $conducted = 0;
            $queryListOfSessions = "SELECT session_id, title, session_number, timetable_daily_id, session_created
            FROM session where is_deleted = $isDeleted and is_closed = $conducted and school_id = $schoolId 
            AND teacher_id = $userAccountId AND subject_id = $subjectId AND school_div_id = $schoolDivId
            ORDER BY session_number ASC;";
            $responseListOfSessions = array();

            $resultListOfSessions = mysqli_query($this->con, $queryListOfSessions);
            while ($row = mysqli_fetch_array($resultListOfSessions)) {
                $sessionId = $row['session_id'];
                $sessionTitle = $row['title'];
                $sessionHasImage = 0;
                $sessionImageLink = "";
                $sessionAbb = $row['session_number'];
                $sessionTimetableDailyId = $row['timetable_daily_id'];
                $sessionCreated = $row['session_created'];

                if($sessionCreated > 0){
                    /*Do nothing*/
                }else{
                    $sessionTitle = "Session number ".$sessionAbb." not created";
                }

                $sessionTimetableId = $timetable->getTimetableIdFromTimetableDailyId($sessionTimetableDailyId);
                $sessionTimetableDate = $timetable->getDateFromTimetableId($sessionTimetableId);
                $sessionTimetableDailyStartTime = $timetable->getStartTimeFromTimetableDailyId($sessionTimetableDailyId);
                $sessionTimetableDailyEndTime = $timetable->getEndTimeFromTimetableDailyId($sessionTimetableDailyId);

                $sessionTimetableDate = new DateTime($sessionTimetableDate);
                $sessionTimetableDate = $sessionTimetableDate->format("jS F l");

                $sessionTimetableDailyStartTime = new DateTime($sessionTimetableDailyStartTime);
                $sessionTimetableDailyStartTime = $sessionTimetableDailyStartTime->format("g i a");

                $sessionTimetableDailyEndTime = new DateTime($sessionTimetableDailyEndTime);
                $sessionTimetableDailyEndTime = $sessionTimetableDailyEndTime->format("g i a");

                $sessionDescription = $sessionTimetableDate . "\n" . "From - " . $sessionTimetableDailyStartTime . ", To - " . $sessionTimetableDailyEndTime;

                array_push($responseListOfSessions, array(
                    '1' => $sessionId,
                    '2' => $sessionTitle,
                    '3' => $sessionDescription,
                    '4' => $sessionHasImage,
                    '5' => $sessionImageLink,
                    '6' => $sessionAbb
                ));
            }

            if (isset($responseListOfSessions)) {
                return $responseListOfSessions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectSchoolTeacherToSession($schoolId, $fromSessionId, $userAccountId)
    {
        try {
            $timetable = new timetable();
            $session = new session();

            $fromSessionIdSessionNumber = $session->getSessionNumberFromSessionId($fromSessionId);
            $subjectId = $session->getSubjectIdFromSessionId($fromSessionId);
            $schoolDivId = $session->getSchoolDivIdFromSessionId($fromSessionId);

            $isDeleted = 0;
            $conducted = 0;

            $responseListOfSessions = array();

            $queryListOfSessions = "SELECT session_id, title, session_number, timetable_daily_id, session_created
            FROM session where is_deleted = $isDeleted and is_closed = $conducted and school_id = $schoolId 
            AND teacher_id = $userAccountId AND subject_id = $subjectId AND school_div_id = $schoolDivId
            AND session_number > $fromSessionIdSessionNumber ORDER BY session_number ASC;";

            $resultListOfSessions = mysqli_query($this->con, $queryListOfSessions);
            while ($row = mysqli_fetch_array($resultListOfSessions)) {
                $sessionId = $row['session_id'];
                $sessionTitle = $row['title'];
                $sessionHasImage = 0;
                $sessionImageLink = "";
                $sessionAbb = $row['session_number'];
                $sessionTimetableDailyId = $row['timetable_daily_id'];
                $sessionCreated = $row['session_created'];

                if($sessionCreated > 0){
                    /*Do nothing*/
                }else{
                    $sessionTitle = "Session number ".$sessionAbb." not created";
                }

                $sessionTimetableId = $timetable->getTimetableIdFromTimetableDailyId($sessionTimetableDailyId);
                $sessionTimetableDate = $timetable->getDateFromTimetableId($sessionTimetableId);
                $sessionTimetableDailyStartTime = $timetable->getStartTimeFromTimetableDailyId($sessionTimetableDailyId);
                $sessionTimetableDailyEndTime = $timetable->getEndTimeFromTimetableDailyId($sessionTimetableDailyId);

                $sessionTimetableDate = new DateTime($sessionTimetableDate);
                $sessionTimetableDate = $sessionTimetableDate->format("jS F l");

                $sessionTimetableDailyStartTime = new DateTime($sessionTimetableDailyStartTime);
                $sessionTimetableDailyStartTime = $sessionTimetableDailyStartTime->format("g i a");

                $sessionTimetableDailyEndTime = new DateTime($sessionTimetableDailyEndTime);
                $sessionTimetableDailyEndTime = $sessionTimetableDailyEndTime->format("g i a");

                $sessionDescription = $sessionTimetableDate . "\n" . "From - " . $sessionTimetableDailyStartTime . ", To - " . $sessionTimetableDailyEndTime;

                array_push($responseListOfSessions, array(
                    '1' => $sessionId,
                    '2' => $sessionTitle,
                    '3' => $sessionDescription,
                    '4' => $sessionHasImage,
                    '5' => $sessionImageLink,
                    '6' => $sessionAbb
                ));
            }

            if (isset($responseListOfSessions)) {
                return $responseListOfSessions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentSessionPlanner($userAccountId, $schoolDivId, $subjectId, $teacherId)
    {
        /*Today $isToday = 1*/
        /*Upcoming $isToday = 2*/
        /*Completed $isToday = 0*/

        try {
            $isDeleted = 0;

            $user = new user();
            $teacher = new teacher();
            $subject = new subject();
            $chapter = new chapter();
            $timetable = new timetable();
            $general = new general();
            $attendance = new attendance();

            $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
            if ($subjectHasImage > 0) {
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
            } else {
                $subjectImageLink = "";
            }
            $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

            $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
            $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
            $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
            if ($teacherHasImage > 0) {
                $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
            } else {
                $teacherImageLink = "";
            }

            $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
            $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

            $response = array();

            $isClosed = 0;
            $isToday = 2;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $queryListOfSchoolDivisionUpcomingSessions = "select timetable_daily_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id, session_date from session where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId and session_date > '$todayDate' and is_closed = $isClosed 
            and subject_id = $subjectId and teacher_id = $teacherId order by session_date asc;";
            $resultListOfSchoolDivisionUpcomingSessions = mysqli_query($this->con, $queryListOfSchoolDivisionUpcomingSessions);
            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionUpcomingSessions)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];
                $sessionDate = $row['session_date'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                if ($isInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($isOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format('jS F l');

                $attendanceState = 0;
                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $teacherName,
                    '3' => $teacherHasImage,
                    '4' => $teacherImageLink,
                    '5' => $teacherAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
            }

            $isClosed = 1;
            $isToday = 0;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $queryListOfSchoolDivisionUpcomingSessions = "select timetable_daily_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id, session_date from session where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId and session_date < '$todayDate' and is_closed = $isClosed 
            and subject_id = $subjectId and teacher_id = $teacherId order by session_date desc;";
            $resultListOfSchoolDivisionUpcomingSessions = mysqli_query($this->con, $queryListOfSchoolDivisionUpcomingSessions);
            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionUpcomingSessions)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];
                $sessionDate = $row['session_date'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $lectureState = 0;

                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format('jS F l');

                $attendanceState = $attendance->getAttendanceStateFromTimetableDailyIdAndStudentId($userAccountId, $timetableDailyId);

                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $teacherName,
                    '3' => $teacherHasImage,
                    '4' => $teacherImageLink,
                    '5' => $teacherAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
            }

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $isToday = 1;
            $queryListOfSchoolDivisionTodaysSessions = "select timetable_daily_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id from session where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId and session_date = '$todayDate' and subject_id = $subjectId and teacher_id = $teacherId
            order by session_date asc;";
            $resultListOfSchoolDivisionTodaysSessions = mysqli_query($this->con, $queryListOfSchoolDivisionTodaysSessions);
            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionTodaysSessions)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                if ($isInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($isOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                $sessionDate = new DateTime($todayDate);
                $sessionDate = $sessionDate->format('jS F l');

                $attendanceState = 0;
                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $teacherName,
                    '3' => $teacherHasImage,
                    '4' => $teacherImageLink,
                    '5' => $teacherAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
            }

            $key = 'd';
            $response = $general->valSortAsc($response, $key);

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

    public function listOfTeacherSessionPlanner($teacherId, $schoolDivId, $subjectId)
    {
        /*Today $isToday = 1*/
        /*Upcoming $isToday = 2*/
        /*Completed $isToday = 0*/
        try {
            $isDeleted = 0;

            $subject = new subject();
            $chapter = new chapter();
            $timetable = new timetable();
            $general = new general();
            $division = new division();

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
            if ($subjectHasImage > 0) {
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = "";
            } else {
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectImageLink = "";
            }

            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

            $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
            if ($divisionHasImage > 0) {
                $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $divisionAbb = "";
            } else {
                $divisionImageLink = "";
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
            }

            $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

            $response = array();
            $isToday = 1;
            $queryListOfTeacherTodaysSessions = "select timetable_daily_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id from session where is_deleted = $isDeleted 
            and teacher_id = $teacherId and session_date = '$todayDate' and school_div_id = $schoolDivId and subject_id = $subjectId
            order by session_date asc;";
            $resultListOfTeacherTodaysSessions = mysqli_query($this->con, $queryListOfTeacherTodaysSessions);
            while ($row = mysqli_fetch_array($resultListOfTeacherTodaysSessions)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                if ($isInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($isOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                $attendanceState = 0;

                $sessionDate = new DateTime($todayDate);
                $sessionDate = $sessionDate->format('jS F l');

                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
            }

            $key = 'd';
            $response = $general->valSortAsc($response, $key);

            $isClosed = 0;
            $isToday = 2;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $queryListOfTeacherUpcomingSessions = "select timetable_daily_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id, session_date from session where is_deleted = $isDeleted 
            and teacher_id = $teacherId and session_date > '$todayDate' and is_closed = $isClosed and subject_id = $subjectId
            and school_div_id = $schoolDivId order by session_date asc;";
            $resultListOfTeacherUpcomingSessions = mysqli_query($this->con, $queryListOfTeacherUpcomingSessions);
            while ($row = mysqli_fetch_array($resultListOfTeacherUpcomingSessions)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];
                $sessionDate = $row['session_date'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                if ($isInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($isOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                $attendanceState = 0;

                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format('jS F l');

                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
            }

            $isClosed = 0;
            $isToday = 0;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $queryListOfSchoolDivisionUpcomingSessions = "select timetable_daily_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id, session_date from session where is_deleted = $isDeleted 
            and teacher_id = $teacherId and session_date < '$todayDate' and is_closed = $isClosed 
            and subject_id = $subjectId and school_div_id = $schoolDivId order by session_date desc;";
            $resultListOfSchoolDivisionUpcomingSessions = mysqli_query($this->con, $queryListOfSchoolDivisionUpcomingSessions);
            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionUpcomingSessions)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];
                $sessionDate = $row['session_date'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                if ($isInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($isOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format('jS F l');
                $attendanceState = 0;
                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $subjectTitle,
                    '7' => $subjectHasImage,
                    '8' => $subjectImageLink,
                    '9' => $subjectAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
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

    public function listOfSchoolSessionPlanner($teacherId, $schoolDivId, $subjectId)
    {
        /*Today $isToday = 1*/
        /*Upcoming $isToday = 2*/
        /*Completed $isToday = 0*/
        try {
            $isDeleted = 0;

            $chapter = new chapter();
            $timetable = new timetable();
            $general = new general();
            $division = new division();
            $user = new user();
            $teacher = new teacher();

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
            $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
            $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
            if ($teacherHasImage > 0) {
                $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
            } else {
                $teacherImageLink = "";
            }

            $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
            $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

            $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
            if ($divisionHasImage > 0) {
                $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $divisionAbb = "";
            } else {
                $divisionImageLink = "";
                $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
            }

            $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

            $response = array();
            $isToday = 1;
            $queryListOfTeacherTodaysSessions = "select timetable_daily_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id from session where is_deleted = $isDeleted 
            and teacher_id = $teacherId and session_date = '$todayDate' and school_div_id = $schoolDivId and subject_id = $subjectId
            order by session_date asc;";
            $resultListOfTeacherTodaysSessions = mysqli_query($this->con, $queryListOfTeacherTodaysSessions);
            while ($row = mysqli_fetch_array($resultListOfTeacherTodaysSessions)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                if ($isInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($isOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                $attendanceState = 0;

                $sessionDate = new DateTime($todayDate);
                $sessionDate = $sessionDate->format('jS F l');

                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $teacherName,
                    '7' => $teacherHasImage,
                    '8' => $teacherImageLink,
                    '9' => $teacherAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
            }

            $key = 'd';
            $response = $general->valSortAsc($response, $key);

            $isClosed = 0;
            $isToday = 2;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $queryListOfTeacherUpcomingSessions = "select timetable_daily_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id, session_date from session where is_deleted = $isDeleted 
            and teacher_id = $teacherId and session_date > '$todayDate' and is_closed = $isClosed and subject_id = $subjectId
            and school_div_id = $schoolDivId order by session_date asc;";
            $resultListOfTeacherUpcomingSessions = mysqli_query($this->con, $queryListOfTeacherUpcomingSessions);
            while ($row = mysqli_fetch_array($resultListOfTeacherUpcomingSessions)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];
                $sessionDate = $row['session_date'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                if ($isInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($isOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                $attendanceState = 0;

                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format('jS F l');

                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $teacherName,
                    '7' => $teacherHasImage,
                    '8' => $teacherImageLink,
                    '9' => $teacherAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
            }

            $isClosed = 0;
            $isToday = 0;
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $queryListOfSchoolDivisionUpcomingSessions = "select timetable_daily_id, session_created, session_id,
            session_number, title, description, activate_session_chat, chapter_id, session_date from session where is_deleted = $isDeleted 
            and teacher_id = $teacherId and session_date < '$todayDate' and is_closed = $isClosed 
            and subject_id = $subjectId and school_div_id = $schoolDivId order by session_date desc;";
            $resultListOfSchoolDivisionUpcomingSessions = mysqli_query($this->con, $queryListOfSchoolDivisionUpcomingSessions);
            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionUpcomingSessions)) {
                $timetableDailyId = $row['timetable_daily_id'];
                $sessionCreated = $row['session_created'];
                $sessionId = $row['session_id'];
                $sessionNumber = $row['session_number'];
                $sessionTitle = $row['title'];
                $sessionDescription = $row['description'];
                $activateSessionChat = $row['activate_session_chat'];
                $sessionDate = $row['session_date'];

                $periodNumber = $timetable->getPeriodNumberFromTimetableDailyId($timetableDailyId);

                if ($sessionCreated > 0) {
                    $chapterId = $row['chapter_id'];
                    $chapterSelected = 1;
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $chapterSelected = 0;
                    $chapterTitle = "";
                    $chapterPosition = 0;
                }

                $startTime = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $startTime = new DateTime($startTime);
                $startTime = $startTime->format('g i a');

                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
                $endTime = new DateTime($endTime);
                $endTime = $endTime->format('g i a');

                $isOver = $timetable->getIsOverFromTimetableDailyId($timetableDailyId);
                $isInProcess = $timetable->getIsInProcessTimetableDailyIdFromTimetableId($timetableDailyId);

                if ($isInProcess > 0) {
                    $lectureState = 1;
                } else {
                    if ($isOver > 0) {
                        $lectureState = 0;
                    } else {
                        $lectureState = 2;
                    }
                }

                $sessionDate = new DateTime($sessionDate);
                $sessionDate = $sessionDate->format('jS F l');
                $attendanceState = 0;
                array_push($response, array(
                    '1' => $sessionId,

                    '2' => $divisionName,
                    '3' => $divisionHasImage,
                    '4' => $divisionImageLink,
                    '5' => $divisionAbb,

                    '6' => $teacherName,
                    '7' => $teacherHasImage,
                    '8' => $teacherImageLink,
                    '9' => $teacherAbb,

                    'a' => $sessionNumber,
                    'b' => $startTime,
                    'c' => $endTime,
                    'd' => $periodNumber,
                    'e' => $lectureState,

                    'f' => $chapterSelected,
                    'g' => $chapterTitle,
                    'h' => $chapterPosition,

                    'i' => $activateSessionChat,
                    'j' => $sessionCreated,
                    'k' => $sessionTitle,
                    'l' => $sessionDescription,
                    'm' => $sessionDate,

                    'n' => $isToday,
                    'o' => $attendanceState
                ));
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

    public function popQuizManager()
    {
        try {
            $hasPopQuiz = 1;
            $isDeleted = 0;
            $popQuizClosed = 0;
            $isClosed = 0;

            $timetable = new timetable();
            $session = new session();
            $quiz = new quiz();

            $timeRightNow = getServerTimeComplete();
            $timeRightNowStrt = strtotime($timeRightNow);

            $queryListOfPopQuizSessions = "select session_id, school_id
            from session where has_pop_quiz = $hasPopQuiz and is_deleted = $isDeleted 
            and pop_quiz_closed = $popQuizClosed and is_closed = $isClosed order by date_modified desc;";
            $resultListOfPopQuizSessions = mysqli_query($this->con,
                $queryListOfPopQuizSessions);
            while ($row = mysqli_fetch_array($resultListOfPopQuizSessions)) {
                $sessionId = $row['session_id'];
                $schoolId = $row['school_id'];

                $timetableDailyId = $session->getTimetableDailyIdFromSessionId($sessionId);
                $endTime = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);

                $popQuizExpiryDate = new DateTime($endTime);
                $popQuizExpiryDate->modify('+1 day');
                $popQuizExpiryDate = $popQuizExpiryDate->format('Y-m-d H:i:s.u');
                $popQuizExpiryDate = strtotime($popQuizExpiryDate);

                if($timeRightNowStrt > $popQuizExpiryDate){
                    if($session->setPopQuizClosedFromSessionId(1,$sessionId)){
                        $quiz->closePopQuiz($sessionId,$schoolId);
                    }
                }
            }
            return true;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setPopQuizClosedFromSessionId($int, $sessionId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE session SET pop_quiz_closed = ?,
            date_modified = ? WHERE session.session_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $int, $dateModified, $sessionId);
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

    public function getHasPopQuizFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_pop_quiz FROM session WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasPopQuiz);
                $stmt->fetch();
                $stmt->close();
                return $hasPopQuiz;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function sendStudentVideoLectureNotification($subjectHasImage, $subjectImageLink, $contentTitleStudent,
                                                         $contentTextStudent, $schoolId, $studentId, $userPrimeId,
                                                         $userSubAccountType)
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
        $typeId = "video_lecture";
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

    private function sendTeacherVideoLectureNotification($schoolDivHasImage, $schoolDivImageLink, $contentTitleTeacher,
                                                         $contentTextTeacher, $schoolId, $userAccountId, $teacherUserPrimeId, $teacherUserSubAccountType)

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
        $typeId = "video_lecture";
        $lines = "";
        $groupTag = "timetable";
        $notificationType = 0; // normal
        $hasLargeIcon = $schoolDivHasImage;
        $largeIconImageLink = $schoolDivImageLink;
        $bigText = "";
        $imageLink = "";

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
            $userId, $teacherUserPrimeId, $userAccountId, $teacherUserSubAccountType,
            $notificationType, $contentTitleTeacher, $contentTextTeacher, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }


}

