<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class feedback
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'user.php';
        require_once 'teacher.php';
        require_once 'subject.php';
        require_once 'chapter.php';
        require_once 'session.php';
        require_once 'division.php';
        require_once 'classes.php';
        require_once 'student.php';
        require_once 'guardian.php';
        require_once 'attendance.php';
        require_once 'timetable.php';
        require_once 'school.php';
        require_once 'notifications.php';
        require_once 'holiday.php';
        require_once 'quiz.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function getFeedbackIdFromSessionId($sessionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT feedback_id FROM feedback WHERE session_id = ?;");
            $stmt->bind_param("i", $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($feedbackId);
                $stmt->fetch();
                $stmt->close();
                return $feedbackId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getVoteFromFeedbackPollId($feedbackPollId)
    {
        try {
            $stmt = $this->con->prepare("SELECT vote FROM feedback_polls WHERE feedback_poll_id = ?;");
            $stmt->bind_param("i", $feedbackPollId);
            if ($stmt->execute()) {
                $stmt->bind_result($vote);
                $stmt->fetch();
                $stmt->close();
                return $vote;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getSessionIdFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT session_id FROM feedback WHERE feedback_id = ?;");
            $stmt->bind_param("i", $feedbackId);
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

    private function getSchoolIdFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM feedback WHERE feedback_id = ?;");
            $stmt->bind_param("i", $feedbackId);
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

    public function getExpiryDateFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT expiry_date FROM feedback WHERE feedback_id = ?;");
            $stmt->bind_param("i", $feedbackId);
            if ($stmt->execute()) {
                $stmt->bind_result($expiryDate);
                $stmt->fetch();
                $stmt->close();
                return $expiryDate;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsExpiredFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_expired FROM feedback WHERE feedback_id = ?;");
            $stmt->bind_param("i", $feedbackId);
            if ($stmt->execute()) {
                $stmt->bind_result($isExpired);
                $stmt->fetch();
                $stmt->close();
                return $isExpired;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function getFeedbackIdFromFeedbackDoubtChatId($feedbackDoubtChatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT feedback_id FROM feedback_doubt_chat WHERE feedback_doubt_chat_id = ?;");
            $stmt->bind_param("i", $feedbackDoubtChatId);
            if ($stmt->execute()) {
                $stmt->bind_result($feedbackId);
                $stmt->fetch();
                $stmt->close();
                return $feedbackId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    public function listOfDivisionFeedback($schoolDivId, $isDeleted)
    {
        try {
            /*Today*/
            $user = new user();
            $todayDate = getTodayDate();
            $teacher = new teacher();
            $subject = new subject();
            $chapter = new chapter();
            $session = new session();
            $division = new division();
            $class = new classes();

            $isLive = 1;
            $queryListOfSchoolDivTodaysFeedback = "select * from feedback where is_deleted = $isDeleted and school_div_id = $schoolDivId
            and is_live = $isLive and feedback_date = '$todayDate' order by start_date desc;";
            $resultListOfSchoolDivTodaysFeedback = mysqli_query($this->con, $queryListOfSchoolDivTodaysFeedback);
            $responseListOfSchoolDivTodaysFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolDivTodaysFeedback)) {
                $feedbackId = $row['feedback_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $row['session_id'];
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $row['expiry_date'];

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                array_push($responseListOfSchoolDivTodaysFeedback, array(
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $row['is_expired'],
                    'is_live' => $isLive,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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

            /*Pending*/
            $isLive = 1;
            $isExpired = 0;
            $queryListOfSchoolDivPendingFeedback = "select * from feedback where is_deleted = $isDeleted and school_div_id = $schoolDivId
            and is_live = $isLive and is_expired = $isExpired and feedback_date != '$todayDate' order by start_date desc;";
            $resultListOfSchoolDivPendingFeedback = mysqli_query($this->con, $queryListOfSchoolDivPendingFeedback);
            $responseListOfSchoolDivPendingFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolDivPendingFeedback)) {
                $feedbackId = $row['feedback_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $row['session_id'];
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $row['expiry_date'];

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                array_push($responseListOfSchoolDivPendingFeedback, array(
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $row['is_expired'],
                    'is_live' => $isLive,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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

            /*Open Doubts*/
            $isClosed = 0;
            $queryListOfSchoolDivOpenDoubtsFeedback = "select * from feedback_doubt_chat where is_closed = $isClosed and school_div_id = $schoolDivId
            order by date_created desc;";
            $resultListOfSchoolDivOpenDoubtsFeedback = mysqli_query($this->con, $queryListOfSchoolDivOpenDoubtsFeedback);
            $responseListOfSchoolDivOpenDoubtsFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolDivOpenDoubtsFeedback)) {
                $feedbackDoubtChatId = $row['feedback_doubt_chat_id'];
                $feedbackId = $this->getFeedbackIdFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $this->getSessionIdFromFeedbackId($feedbackId);
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $this->getExpiryDateFromFeedbackId($feedbackId);
                $feedbackIsExpired = $this->getIsExpiredFromFeedbackId($feedbackId);
                if ($feedbackIsExpired > 0) {
                    $feedbackEndTime = getTimeAgo($feedbackEndTime);
                } else {
                    $feedbackEndTime = getInTime($feedbackEndTime);
                }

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                $createdByFeedbackChatUserId = $row['created_by_feedback_chat_user_id'];
                $createdByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserHasPic = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserPic = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                array_push($responseListOfSchoolDivOpenDoubtsFeedback, array(
                    'feedback_doubt_chat_id' => $feedbackDoubtChatId,
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $feedbackIsExpired,
                    'is_live' => $isLive,

                    'feedback_doubt_title' => $row['title'],
                    'feedback_doubt_description' => $row['description'],
                    'feedback_doubt_room' => $row['room'],
                    'feedback_doubt_last_message' => $row['last_message'],
                    'feedback_doubt_total_message_count' => $row['total_message_count'],
                    'feedback_doubt_created_by_feedback_chat_user_id' => $createdByFeedbackChatUserId,
                    'feedback_doubt_created_by_user_prime_id' => $createdByUserPrimeId,
                    'feedback_doubt_created_by_user_account_id' => $createdByUserAccountId,
                    'feedback_doubt_created_by_user_sub_account_type' => $createdByUserSubAccountType,
                    'feedback_doubt_created_by_user_has_pic' => $createdByUserHasPic,
                    'feedback_doubt_created_by_user_pic' => $createdByUserPic,
                    'feedback_doubt_created_by_user_name' => $createdByUserName,
                    'feedback_doubt_created_by_user_abb' => $createdByUserAbb,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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
            /*Closed Doubts limit - 10 newest*/
            $isClosed = 1;
            $queryListOfSchoolDivClosedDoubtsFeedback = "select * from feedback_doubt_chat where is_closed = $isClosed and school_div_id = $schoolDivId
            order by date_created desc limit 10;";
            $resultListOfSchoolDivClosedDoubtsFeedback = mysqli_query($this->con, $queryListOfSchoolDivClosedDoubtsFeedback);
            $responseListOfSchoolDivClosedDoubtsFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolDivClosedDoubtsFeedback)) {
                $feedbackDoubtChatId = $row['feedback_doubt_chat_id'];
                $feedbackId = $this->getFeedbackIdFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $this->getSessionIdFromFeedbackId($feedbackId);
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $this->getExpiryDateFromFeedbackId($feedbackId);
                $feedbackIsExpired = $this->getIsExpiredFromFeedbackId($feedbackId);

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                $createdByFeedbackChatUserId = $row['created_by_feedback_chat_user_id'];
                $createdByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserHasPic = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserPic = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                array_push($responseListOfSchoolDivClosedDoubtsFeedback, array(
                    'feedback_doubt_chat_id' => $feedbackDoubtChatId,
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $feedbackIsExpired,
                    'is_live' => $isLive,

                    'feedback_doubt_title' => $row['title'],
                    'feedback_doubt_description' => $row['description'],
                    'feedback_doubt_room' => $row['room'],
                    'feedback_doubt_last_message' => $row['last_message'],
                    'feedback_doubt_total_message_count' => $row['total_message_count'],
                    'feedback_doubt_created_by_feedback_chat_user_id' => $createdByFeedbackChatUserId,
                    'feedback_doubt_created_by_user_prime_id' => $createdByUserPrimeId,
                    'feedback_doubt_created_by_user_account_id' => $createdByUserAccountId,
                    'feedback_doubt_created_by_user_sub_account_type' => $createdByUserSubAccountType,
                    'feedback_doubt_created_by_user_has_pic' => $createdByUserHasPic,
                    'feedback_doubt_created_by_user_pic' => $createdByUserPic,
                    'feedback_doubt_created_by_user_name' => $createdByUserName,
                    'feedback_doubt_created_by_user_abb' => $createdByUserAbb,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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
            /*Expired*/
            $isLive = 1;
            $isExpired = 1;
            $queryListOfSchoolDivExpiredFeedback = "select * from feedback where is_deleted = $isDeleted and school_div_id = $schoolDivId
            and is_expired = $isExpired order by start_date desc limit 20;";
            $resultListOfSchoolDivExpiredFeedback = mysqli_query($this->con, $queryListOfSchoolDivExpiredFeedback);
            $responseListOfSchoolDivExpiredFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolDivExpiredFeedback)) {
                $feedbackId = $row['feedback_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $row['session_id'];
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $row['expiry_date'];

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                array_push($responseListOfSchoolDivExpiredFeedback, array(
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $row['is_expired'],
                    'is_live' => $isLive,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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

            if (isset($responseListOfSchoolDivTodaysFeedback) &&
                (isset($responseListOfSchoolDivPendingFeedback)) &&
                (isset($responseListOfSchoolDivOpenDoubtsFeedback)) &&
                (isset($responseListOfSchoolDivClosedDoubtsFeedback)) &&
                (isset($responseListOfSchoolDivExpiredFeedback))
            ) {
                $json = array('list_of_school_div_todays_feedback' => $responseListOfSchoolDivTodaysFeedback,
                    'list_of_school_div_pending_feedback' => $responseListOfSchoolDivPendingFeedback,
                    'list_of_school_div_open_doubts_feedback' => $responseListOfSchoolDivOpenDoubtsFeedback,
                    'list_of_school_div_closed_doubts_feedback' => $responseListOfSchoolDivClosedDoubtsFeedback,
                    'list_of_school_div_expired_feedback' => $responseListOfSchoolDivExpiredFeedback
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

    public function listOfTeacherFeedback($teacherId, $isDeleted)
    {
        try {
            /*Today*/
            $subject = new subject();
            $chapter = new chapter();
            $session = new session();
            $division = new division();

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $response = array();

            //$isLive = 1;
            $queryListOfTeacherTodaysFeedback = "select feedback_id, subject_id, session_id, school_div_id, expiry_date 
            ,is_expired, is_live from feedback where is_deleted = $isDeleted and teacher_id = $teacherId
            and feedback_date = '$todayDate' order by start_date desc;";
            $resultListOfTeacherTodaysFeedback = mysqli_query($this->con, $queryListOfTeacherTodaysFeedback);

            while ($row = mysqli_fetch_array($resultListOfTeacherTodaysFeedback)) {
                $feedbackId = $row['feedback_id'];
                $subjectId = $row['subject_id'];
                $sessionId = $row['session_id'];
                $schoolDivId = $row['school_div_id'];
                $feedbackEndTime = $row['expiry_date'];
                $isExpired = $row['is_expired'];
                $isLive = $row['is_live'];

                if ($isExpired > 0) {
                    $feedbackEndTime = getTimeAgo($feedbackEndTime);
                } else {
                    $feedbackEndTime = getInTime($feedbackEndTime);
                }

                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if ($subjectHasImage > 0) {
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                } else {
                    $subjectImageLink = "";
                }
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($schoolDivHasImage > 0) {
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                } else {
                    $schoolDivImageLink = "";
                }

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterTitle = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                if ($isExpired > 0) {
                    $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                    $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                    $validNo = $this->getValidNoFromFeedbackId($feedbackId);
                } else {
                    $maxValidVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                    $validYes = $this->getTotalYesFromFeedbackId($feedbackId);
                    $validNo = $this->getTotalNoFromFeedbackId($feedbackId);
                }

                array_push($response, array(
                    '1' => $feedbackId,
                    '2' => $feedbackEndTime,
                    '3' => $sessionCreated,
                    '4' => $sessionNumber,
                    '5' => $sessionTitle,
                    '6' => $sessionDescription,
                    '7' => $isLive,

                    '8' => $feedbackHasDoubts,
                    '9' => $numberOfDoubts,
                    'a' => $feedbackHasActiveDoubts,
                    'b' => $numberOfActiveDoubts,

                    'c' => $maxValidVotes,
                    'd' => $validYes,
                    'e' => $validNo,

                    'f' => $chapterTitle,
                    'g' => $chapterPosition,

                    'h' => $subjectTitle,
                    'i' => $subjectAbb,
                    'j' => $subjectHasImage,
                    'k' => $subjectImageLink,

                    'l' => $schoolDivName,
                    'm' => $schoolDivAbb,
                    'n' => $schoolDivHasImage,
                    'o' => $schoolDivImageLink,
                    'p' => 0
                ));
            }

            /*Pending*/
            $isLive = 1;
            $isExpired = 0;

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d");

            $queryListOfTeacherPendingFeedback = "select feedback_id, subject_id, school_div_id, session_id, expiry_date 
            from feedback where is_deleted = $isDeleted and teacher_id = $teacherId
            and is_live = $isLive and is_expired = $isExpired and feedback_date < '$todayDate' order by start_date desc;";
            $resultListOfTeacherPendingFeedback = mysqli_query($this->con, $queryListOfTeacherPendingFeedback);

            while ($row = mysqli_fetch_array($resultListOfTeacherPendingFeedback)) {
                $feedbackId = $row['feedback_id'];
                $subjectId = $row['subject_id'];
                $schoolDivId = $row['school_div_id'];
                $sessionId = $row['session_id'];
                $feedbackEndTime = $row['expiry_date'];

                $feedbackEndTime = getInTime($feedbackEndTime);

                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if ($subjectHasImage > 0) {
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                } else {
                    $subjectImageLink = "";
                }
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($schoolDivHasImage > 0) {
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                } else {
                    $schoolDivImageLink = "";
                }

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterTitle = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $maxValidVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $validYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $validNo = $this->getTotalNoFromFeedbackId($feedbackId);

                array_push($response, array(
                    '1' => $feedbackId,
                    '2' => $feedbackEndTime,
                    '3' => $sessionCreated,
                    '4' => $sessionNumber,
                    '5' => $sessionTitle,
                    '6' => $sessionDescription,
                    '7' => $isLive,

                    '8' => $feedbackHasDoubts,
                    '9' => $numberOfDoubts,
                    'a' => $feedbackHasActiveDoubts,
                    'b' => $numberOfActiveDoubts,

                    'c' => $maxValidVotes,
                    'd' => $validYes,
                    'e' => $validNo,

                    'f' => $chapterTitle,
                    'g' => $chapterPosition,

                    'h' => $subjectTitle,
                    'i' => $subjectAbb,
                    'j' => $subjectHasImage,
                    'k' => $subjectImageLink,

                    'l' => $schoolDivName,
                    'm' => $schoolDivAbb,
                    'n' => $schoolDivHasImage,
                    'o' => $schoolDivImageLink,
                    'p' => 1
                ));
            }

            /*Expired*/
            $isLive = 1;
            $isExpired = 1;
            $queryListOfTeacherExpiredFeedback = "select feedback_id, subject_id, school_div_id, session_id, expiry_date 
            from feedback where is_deleted = $isDeleted and teacher_id = $teacherId
            and is_expired = $isExpired order by start_date desc limit 20;";
            $resultListOfTeacherExpiredFeedback = mysqli_query($this->con, $queryListOfTeacherExpiredFeedback);
            while ($row = mysqli_fetch_array($resultListOfTeacherExpiredFeedback)) {
                $feedbackId = $row['feedback_id'];
                $subjectId = $row['subject_id'];
                $schoolDivId = $row['school_div_id'];
                $sessionId = $row['session_id'];
                $feedbackEndTime = $row['expiry_date'];

                $feedbackEndTime = getTimeAgo($feedbackEndTime);

                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if ($subjectHasImage > 0) {
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                } else {
                    $subjectImageLink = "";
                }
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if ($schoolDivHasImage > 0) {
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                } else {
                    $schoolDivImageLink = "";
                }

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterTitle = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                array_push($response, array(
                    '1' => $feedbackId,
                    '2' => $feedbackEndTime,
                    '3' => $sessionCreated,
                    '4' => $sessionNumber,
                    '5' => $sessionTitle,
                    '6' => $sessionDescription,
                    '7' => $isLive,

                    '8' => $feedbackHasDoubts,
                    '9' => $numberOfDoubts,
                    'a' => $feedbackHasActiveDoubts,
                    'b' => $numberOfActiveDoubts,

                    'c' => $maxValidVotes,
                    'd' => $validYes,
                    'e' => $validNo,

                    'f' => $chapterTitle,
                    'g' => $chapterPosition,

                    'h' => $subjectTitle,
                    'i' => $subjectAbb,
                    'j' => $subjectHasImage,
                    'k' => $subjectImageLink,

                    'l' => $schoolDivName,
                    'm' => $schoolDivAbb,
                    'n' => $schoolDivHasImage,
                    'o' => $schoolDivImageLink,
                    'p' => 2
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

    public function listOfTeacherFeedbackDoubts($teacherId)
    {
        try {
            $user = new user();
            $teacher = new teacher();
            $subject = new subject();
            $chapter = new chapter();
            $session = new session();
            $division = new division();
            $feedback = new feedback();
            $guardian = new guardian();
            $student = new student();

            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d H:i:s.u");

            $responseDoubts = array();

            /*Today Doubts*/
            {
                $queryListOfTeacherOpenDoubtsFeedback = "select feedback_id, title, description, feedback_doubt_chat_id, subject_id,
                school_div_id, created_by_feedback_chat_user_id, last_message, total_message_count, room,
                description,date_created, is_closed, closed_by_feedback_chat_user_id from feedback_doubt_chat where teacher_id = $teacherId
                and date_created > '$todayDate' order by date_created desc;";
                $resultListOfTeacherOpenDoubtsFeedback = mysqli_query($this->con, $queryListOfTeacherOpenDoubtsFeedback);
                while ($row = mysqli_fetch_array($resultListOfTeacherOpenDoubtsFeedback)) {
                    $feedbackDoubtChatId = $row['feedback_doubt_chat_id'];
                    $feedbackId = $row['feedback_id'];
                    $subjectId = $row['subject_id'];
                    $schoolDivId = $row['school_div_id'];
                    $totalMessageCount = $row['total_message_count'];
                    $createdByFeedbackChatUserId = $row['created_by_feedback_chat_user_id'];
                    $closedByFeedbackChatUserId = $row['closed_by_feedback_chat_user_id'];
                    $doubtTitle = $row['title'];
                    $doubtRoom = $row['room'];
                    $lastMessage = $row['last_message'];
                    $description = $row['description'];
                    $dateCreated = $row['date_created'];
                    $isClosed = $row['is_closed'];

                    $dateCreated = getTimeAgo($dateCreated);

                    $sessionId = $this->getSessionIdFromFeedbackId($feedbackId);
                    $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                    $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                    if ($sessionCreated > 0) {
                        $chapterId = $session->getChapterIdFromSessionId($sessionId);
                        $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                        //$chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                        $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                        $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    } else {
                        $chapterTitle = "";
                        $chapterPosition = 0;
                        $sessionTitle = "";
                        //$chapterDescription = "";
                    }

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

                    if ($feedback->userExistsFeedbackChat($feedbackDoubtChatId, $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType)) {
                        $feedbackChatUserId = $feedback->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $teacherUserPrimeId,
                            $teacherId, $teacherUserSubAccountType);
                        $messageReadCount = $feedback->getMessageReadCountFromFeedbackChatUserId($feedbackChatUserId);
                        $unreadMessageCount = $totalMessageCount - $messageReadCount;
                    } else {
                        $unreadMessageCount = $totalMessageCount;
                    }


                    $createdByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                    $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                    $createdByUserIsOnline = $user->isUserOnline($createdByUserId);
                    if ($createdByUserIsOnline) {
                        $createdByUserIsOnline = 1;
                    } else {
                        $createdByUserIsOnline = 0;
                    }
                    $createdByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                    $createdByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($createdByFeedbackChatUserId);
                    $createdByUserHasPic = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    if ($createdByUserHasPic > 0) {
                        $createdByUserPic = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    } else {
                        $createdByUserPic = "";
                    }

                    $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                    $createdByUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($createdByUserSubAccountType);

                    if (strcasecmp($createdByUserAccountType, 'guardian') == 0) {
                        $createdByUserStudentId = $guardian->getStudentIdFromGuardianId($createdByUserAccountId);
                        $createdByUserStudentName = $student->getStudentNameFromStudentId($createdByUserStudentId);
                        $createdByUserName = $createdByUserName . "\nParent of " . $createdByUserStudentName;
                    }

                    if ($isClosed > 0) {
                        $closedByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($closedByFeedbackChatUserId);
                        $closedByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($closedByFeedbackChatUserId);
                        $closedByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($closedByFeedbackChatUserId);

                        if ($teacherUserPrimeId == $closedByUserPrimeId) {
                            $closedByUserName = "You";
                        } else {
                            $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                        }
                    } else {
                        $closedByUserName = "";
                    }

                    array_push($responseDoubts, array(
                        '1' => $feedbackDoubtChatId,
                        '2' => $sessionCreated,
                        '3' => $sessionNumber,
                        '4' => $sessionTitle,
                        '5' => $doubtTitle,
                        '6' => $doubtRoom,
                        '7' => $lastMessage,
                        '8' => $createdByUserSubAccountType,
                        '9' => $createdByUserHasPic,
                        'a' => $createdByUserPic,
                        'b' => $createdByUserName,
                        'c' => $createdByUserAbb,

                        'd' => $chapterTitle,
                        'e' => $chapterPosition,
                        'f' => $subjectTitle,
                        'g' => $schoolDivName,

                        'h' => $unreadMessageCount,
                        'i' => $createdByUserIsOnline,
                        'j' => $description,
                        'k' => $isClosed,
                        'l' => $closedByUserName,
                        'm' => $dateCreated,
                        'n' => 1
                    ));
                }
            }

            /*Open Doubts*/
            {
                $isClosed = 0;
                $queryListOfTeacherOpenDoubtsFeedback = "select feedback_id, title, description, feedback_doubt_chat_id, subject_id,
                school_div_id, created_by_feedback_chat_user_id, last_message, total_message_count, room,
                description,date_created from feedback_doubt_chat where is_closed = $isClosed and teacher_id = $teacherId
                and date_created < '$todayDate' order by date_created desc;";
                $resultListOfTeacherOpenDoubtsFeedback = mysqli_query($this->con, $queryListOfTeacherOpenDoubtsFeedback);

                while ($row = mysqli_fetch_array($resultListOfTeacherOpenDoubtsFeedback)) {
                    $feedbackDoubtChatId = $row['feedback_doubt_chat_id'];
                    $feedbackId = $row['feedback_id'];
                    $subjectId = $row['subject_id'];
                    $schoolDivId = $row['school_div_id'];
                    $totalMessageCount = $row['total_message_count'];
                    $createdByFeedbackChatUserId = $row['created_by_feedback_chat_user_id'];
                    $doubtTitle = $row['title'];
                    $doubtRoom = $row['room'];
                    $lastMessage = $row['last_message'];
                    $description = $row['description'];
                    $dateCreated = $row['date_created'];
                    $dateCreated = getTimeAgo($dateCreated);

                    $sessionId = $this->getSessionIdFromFeedbackId($feedbackId);
                    $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                    $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                    if ($sessionCreated > 0) {
                        $chapterId = $session->getChapterIdFromSessionId($sessionId);
                        $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                        //$chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                        $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                        $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    } else {
                        $chapterTitle = "";
                        $chapterPosition = 0;
                        $sessionTitle = "";
                        //$chapterDescription = "";
                    }

                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

                    if ($feedback->userExistsFeedbackChat($feedbackDoubtChatId, $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType)) {
                        $feedbackChatUserId = $feedback->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $teacherUserPrimeId,
                            $teacherId, $teacherUserSubAccountType);
                        $messageReadCount = $feedback->getMessageReadCountFromFeedbackChatUserId($feedbackChatUserId);
                        $unreadMessageCount = $totalMessageCount - $messageReadCount;
                    } else {
                        $unreadMessageCount = $totalMessageCount;
                    }


                    $createdByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                    $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                    $createdByUserIsOnline = $user->isUserOnline($createdByUserId);
                    if ($createdByUserIsOnline) {
                        $createdByUserIsOnline = 1;
                    } else {
                        $createdByUserIsOnline = 0;
                    }
                    $createdByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                    $createdByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($createdByFeedbackChatUserId);
                    $createdByUserHasPic = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    if ($createdByUserHasPic > 0) {
                        $createdByUserPic = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    } else {
                        $createdByUserPic = "";
                    }

                    $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                    $createdByUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($createdByUserSubAccountType);

                    if (strcasecmp($createdByUserAccountType, 'guardian') == 0) {
                        $createdByUserStudentId = $guardian->getStudentIdFromGuardianId($createdByUserAccountId);
                        $createdByUserStudentName = $student->getStudentNameFromStudentId($createdByUserStudentId);
                        $createdByUserName = $createdByUserName . "\nParent of " . $createdByUserStudentName;
                    }

                    array_push($responseDoubts, array(
                        '1' => $feedbackDoubtChatId,
                        '2' => $sessionCreated,
                        '3' => $sessionNumber,
                        '4' => $sessionTitle,
                        '5' => $doubtTitle,
                        '6' => $doubtRoom,
                        '7' => $lastMessage,
                        '8' => $createdByUserSubAccountType,
                        '9' => $createdByUserHasPic,
                        'a' => $createdByUserPic,
                        'b' => $createdByUserName,
                        'c' => $createdByUserAbb,

                        'd' => $chapterTitle,
                        'e' => $chapterPosition,
                        'f' => $subjectTitle,
                        'g' => $schoolDivName,

                        'h' => $unreadMessageCount,
                        'i' => $createdByUserIsOnline,
                        'j' => $description,
                        'k' => 0,
                        'm' => $dateCreated,
                        'n' => 0
                    ));
                }
            }

            /*Closed Doubts limit - 10 newest*/
            $isClosed = 1;
            $queryListOfTeacherClosedDoubtsFeedback = "select feedback_id, title, description, feedback_doubt_chat_id, subject_id,
                school_div_id, created_by_feedback_chat_user_id, last_message, total_message_count, room,
                description,closed_by_feedback_chat_user_id,date_created from feedback_doubt_chat where is_closed = $isClosed and teacher_id = $teacherId
                and date_created < '$todayDate' order by date_created desc limit 50;";
            $resultListOfTeacherClosedDoubtsFeedback = mysqli_query($this->con, $queryListOfTeacherClosedDoubtsFeedback);
            while ($row = mysqli_fetch_array($resultListOfTeacherClosedDoubtsFeedback)) {
                $feedbackDoubtChatId = $row['feedback_doubt_chat_id'];
                $feedbackId = $row['feedback_id'];
                $subjectId = $row['subject_id'];
                $schoolDivId = $row['school_div_id'];
                $totalMessageCount = $row['total_message_count'];
                $createdByFeedbackChatUserId = $row['created_by_feedback_chat_user_id'];
                $closedByFeedbackChatUserId = $row['closed_by_feedback_chat_user_id'];
                $doubtTitle = $row['title'];
                $doubtRoom = $row['room'];
                $lastMessage = $row['last_message'];
                $description = $row['description'];
                $dateCreated = $row['date_created'];
                $dateCreated = getTimeAgo($dateCreated);

                $sessionId = $this->getSessionIdFromFeedbackId($feedbackId);
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                } else {
                    $chapterTitle = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                }

                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

                if ($feedback->userExistsFeedbackChat($feedbackDoubtChatId, $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType)) {
                    $feedbackChatUserId = $feedback->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $teacherUserPrimeId,
                        $teacherId, $teacherUserSubAccountType);
                    $messageReadCount = $feedback->getMessageReadCountFromFeedbackChatUserId($feedbackChatUserId);
                    $unreadMessageCount = $totalMessageCount - $messageReadCount;
                } else {
                    $unreadMessageCount = $totalMessageCount;
                }


                $createdByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                $createdByUserIsOnline = $user->isUserOnline($createdByUserId);
                if ($createdByUserIsOnline) {
                    $createdByUserIsOnline = 1;
                } else {
                    $createdByUserIsOnline = 0;
                }
                $createdByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserHasPic = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                if ($createdByUserHasPic > 0) {
                    $createdByUserPic = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                } else {
                    $createdByUserPic = "";
                }

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $createdByUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($createdByUserSubAccountType);

                if (strcasecmp($createdByUserAccountType, 'guardian') == 0) {
                    $createdByUserStudentId = $guardian->getStudentIdFromGuardianId($createdByUserAccountId);
                    $createdByUserStudentName = $student->getStudentNameFromStudentId($createdByUserStudentId);
                    $createdByUserName = $createdByUserName . "\nParent of " . $createdByUserStudentName;
                }

                $closedByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($closedByFeedbackChatUserId);
                $closedByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($closedByFeedbackChatUserId);
                $closedByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($closedByFeedbackChatUserId);

                if ($teacherUserPrimeId == $closedByUserPrimeId) {
                    $closedByUserName = "You";
                } else {
                    $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                }

                array_push($responseDoubts, array(
                    '1' => $feedbackDoubtChatId,
                    '2' => $sessionCreated,
                    '3' => $sessionNumber,
                    '4' => $sessionTitle,
                    '5' => $doubtTitle,
                    '6' => $doubtRoom,
                    '7' => $lastMessage,
                    '8' => $createdByUserSubAccountType,
                    '9' => $createdByUserHasPic,
                    'a' => $createdByUserPic,
                    'b' => $createdByUserName,
                    'c' => $createdByUserAbb,

                    'd' => $chapterTitle,
                    'e' => $chapterPosition,
                    'f' => $subjectTitle,
                    'g' => $schoolDivName,

                    'h' => $unreadMessageCount,
                    'i' => $createdByUserIsOnline,
                    'j' => $description,
                    'k' => 1,
                    'l' => $closedByUserName,
                    'm' => $dateCreated,
                    'n' => 0
                ));
            }

            if ((isset($responseDoubts))) {
                return $responseDoubts;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolFeedback($schoolId, $isDeleted)
    {
        try {
            /*Today*/
            $user = new user();
            $todayDate = getTodayDate();
            $teacher = new teacher();
            $subject = new subject();
            $chapter = new chapter();
            $session = new session();
            $division = new division();
            $class = new classes();

            $isLive = 1;
            $queryListOfSchoolTodaysFeedback = "select * from feedback where is_deleted = $isDeleted and school_id = $schoolId
            and is_live = $isLive and feedback_date = $todayDate order by start_date desc;";
            $resultListOfSchoolTodaysFeedback = mysqli_query($this->con, $queryListOfSchoolTodaysFeedback);
            $responseListOfSchoolTodaysFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolTodaysFeedback)) {
                $feedbackId = $row['feedback_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $row['session_id'];
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $row['expiry_date'];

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                array_push($responseListOfSchoolTodaysFeedback, array(
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $row['is_expired'],
                    'is_live' => $isLive,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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

            /*Pending*/
            $isLive = 1;
            $isExpired = 0;
            $queryListOfSchoolPendingFeedback = "select * from feedback where is_deleted = $isDeleted and school_id = $schoolId
            and is_live = $isLive and is_expired = $isExpired and feedback_date != $todayDate order by start_date desc;";
            $resultListOfSchoolPendingFeedback = mysqli_query($this->con, $queryListOfSchoolPendingFeedback);
            $responseListOfSchoolPendingFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolPendingFeedback)) {
                $feedbackId = $row['feedback_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $row['session_id'];
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $row['expiry_date'];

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                array_push($responseListOfSchoolPendingFeedback, array(
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $row['is_expired'],
                    'is_live' => $isLive,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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

            /*Open Doubts*/
            $isClosed = 0;
            $queryListOfSchoolOpenDoubtsFeedback = "select * from feedback_doubt_chat where is_closed = $isClosed and school_id = $schoolId
            order by date_created desc;";
            $resultListOfSchoolOpenDoubtsFeedback = mysqli_query($this->con, $queryListOfSchoolOpenDoubtsFeedback);
            $responseListOfSchoolOpenDoubtsFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolOpenDoubtsFeedback)) {
                $feedbackDoubtChatId = $row['feedback_doubt_chat_id'];
                $feedbackId = $this->getFeedbackIdFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $this->getSessionIdFromFeedbackId($feedbackId);
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $this->getExpiryDateFromFeedbackId($feedbackId);
                $feedbackIsExpired = $this->getIsExpiredFromFeedbackId($feedbackId);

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                $createdByFeedbackChatUserId = $row['created_by_feedback_chat_user_id'];
                $createdByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserHasPic = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserPic = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                array_push($responseListOfSchoolOpenDoubtsFeedback, array(
                    'feedback_doubt_chat_id' => $feedbackDoubtChatId,
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $feedbackIsExpired,
                    'is_live' => $isLive,

                    'feedback_doubt_title' => $row['title'],
                    'feedback_doubt_description' => $row['description'],
                    'feedback_doubt_room' => $row['room'],
                    'feedback_doubt_last_message' => $row['last_message'],
                    'feedback_doubt_total_message_count' => $row['total_message_count'],
                    'feedback_doubt_created_by_feedback_chat_user_id' => $createdByFeedbackChatUserId,
                    'feedback_doubt_created_by_user_prime_id' => $createdByUserPrimeId,
                    'feedback_doubt_created_by_user_account_id' => $createdByUserAccountId,
                    'feedback_doubt_created_by_user_sub_account_type' => $createdByUserSubAccountType,
                    'feedback_doubt_created_by_user_has_pic' => $createdByUserHasPic,
                    'feedback_doubt_created_by_user_pic' => $createdByUserPic,
                    'feedback_doubt_created_by_user_name' => $createdByUserName,
                    'feedback_doubt_created_by_user_abb' => $createdByUserAbb,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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
            /*Closed Doubts limit - 10 newest*/
            $isClosed = 1;
            $queryListOfSchoolClosedDoubtsFeedback = "select * from feedback_doubt_chat where is_closed = $isClosed and school_id = $schoolId
            order by date_created desc limit 10;";
            $resultListOfSchoolClosedDoubtsFeedback = mysqli_query($this->con, $queryListOfSchoolClosedDoubtsFeedback);
            $responseListOfSchoolClosedDoubtsFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolClosedDoubtsFeedback)) {
                $feedbackDoubtChatId = $row['feedback_doubt_chat_id'];
                $feedbackId = $this->getFeedbackIdFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $this->getSessionIdFromFeedbackId($feedbackId);
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $this->getExpiryDateFromFeedbackId($feedbackId);
                $feedbackIsExpired = $this->getIsExpiredFromFeedbackId($feedbackId);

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                $createdByFeedbackChatUserId = $row['created_by_feedback_chat_user_id'];
                $createdByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserHasPic = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserPic = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                array_push($responseListOfSchoolClosedDoubtsFeedback, array(
                    'feedback_doubt_chat_id' => $feedbackDoubtChatId,
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $feedbackIsExpired,
                    'is_live' => $isLive,

                    'feedback_doubt_title' => $row['title'],
                    'feedback_doubt_description' => $row['description'],
                    'feedback_doubt_room' => $row['room'],
                    'feedback_doubt_last_message' => $row['last_message'],
                    'feedback_doubt_total_message_count' => $row['total_message_count'],
                    'feedback_doubt_created_by_feedback_chat_user_id' => $createdByFeedbackChatUserId,
                    'feedback_doubt_created_by_user_prime_id' => $createdByUserPrimeId,
                    'feedback_doubt_created_by_user_account_id' => $createdByUserAccountId,
                    'feedback_doubt_created_by_user_sub_account_type' => $createdByUserSubAccountType,
                    'feedback_doubt_created_by_user_has_pic' => $createdByUserHasPic,
                    'feedback_doubt_created_by_user_pic' => $createdByUserPic,
                    'feedback_doubt_created_by_user_name' => $createdByUserName,
                    'feedback_doubt_created_by_user_abb' => $createdByUserAbb,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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
            /*Expired*/
            $isLive = 1;
            $isExpired = 1;
            $queryListOfSchoolExpiredFeedback = "select * from feedback where is_deleted = $isDeleted and school_id = $schoolId
            and is_expired = $isExpired order by start_date desc limit 20;";
            $resultListOfSchoolExpiredFeedback = mysqli_query($this->con, $queryListOfSchoolExpiredFeedback);
            $responseListOfSchoolExpiredFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolExpiredFeedback)) {
                $feedbackId = $row['feedback_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $row['session_id'];
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $row['expiry_date'];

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                array_push($responseListOfSchoolExpiredFeedback, array(
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $row['is_expired'],
                    'is_live' => $isLive,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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

            if (isset($responseListOfSchoolTodaysFeedback) &&
                (isset($responseListOfSchoolPendingFeedback)) &&
                (isset($responseListOfSchoolOpenDoubtsFeedback)) &&
                (isset($responseListOfSchoolClosedDoubtsFeedback)) &&
                (isset($responseListOfSchoolExpiredFeedback))
            ) {
                $json = array('list_of_school_todays_feedback' => $responseListOfSchoolTodaysFeedback,
                    'list_of_school_pending_feedback' => $responseListOfSchoolPendingFeedback,
                    'list_of_school_open_doubts_feedback' => $responseListOfSchoolOpenDoubtsFeedback,
                    'list_of_school_closed_doubts_feedback' => $responseListOfSchoolClosedDoubtsFeedback,
                    'list_of_school_expired_feedback' => $responseListOfSchoolExpiredFeedback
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

    public function listOfClassFeedback($schoolClassId, $isDeleted)
    {
        try {
            /*Today*/
            $user = new user();
            $todayDate = getTodayDate();
            $teacher = new teacher();
            $subject = new subject();
            $chapter = new chapter();
            $session = new session();
            $division = new division();
            $class = new classes();

            $isLive = 1;
            $queryListOfSchoolClassTodaysFeedback = "select * from feedback where is_deleted = $isDeleted and school_class_id = $schoolClassId
            and is_live = $isLive and feedback_date = $todayDate order by start_date desc;";
            $resultListOfSchoolClassTodaysFeedback = mysqli_query($this->con, $queryListOfSchoolClassTodaysFeedback);
            $responseListOfSchoolClassTodaysFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolClassTodaysFeedback)) {
                $feedbackId = $row['feedback_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $row['session_id'];
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $row['expiry_date'];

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                array_push($responseListOfSchoolClassTodaysFeedback, array(
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $row['is_expired'],
                    'is_live' => $isLive,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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

            /*Pending*/
            $isLive = 1;
            $isExpired = 0;
            $queryListOfSchoolClassPendingFeedback = "select * from feedback where is_deleted = $isDeleted and school_class_id = $schoolClassId
            and is_live = $isLive and is_expired = $isExpired and feedback_date != $todayDate order by start_date desc;";
            $resultListOfSchoolClassPendingFeedback = mysqli_query($this->con, $queryListOfSchoolClassPendingFeedback);
            $responseListOfSchoolClassPendingFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolClassPendingFeedback)) {
                $feedbackId = $row['feedback_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $row['session_id'];
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $row['expiry_date'];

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                array_push($responseListOfSchoolClassPendingFeedback, array(
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $row['is_expired'],
                    'is_live' => $isLive,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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

            /*Open Doubts*/
            $isClosed = 0;
            $queryListOfSchoolClassOpenDoubtsFeedback = "select * from feedback_doubt_chat where is_closed = $isClosed and school_class_id = $schoolClassId
            order by date_created desc;";
            $resultListOfSchoolClassOpenDoubtsFeedback = mysqli_query($this->con, $queryListOfSchoolClassOpenDoubtsFeedback);
            $responseListOfSchoolClassOpenDoubtsFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolClassOpenDoubtsFeedback)) {
                $feedbackDoubtChatId = $row['feedback_doubt_chat_id'];
                $feedbackId = $this->getFeedbackIdFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $this->getSessionIdFromFeedbackId($feedbackId);
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $this->getExpiryDateFromFeedbackId($feedbackId);
                $feedbackIsExpired = $this->getIsExpiredFromFeedbackId($feedbackId);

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                $createdByFeedbackChatUserId = $row['created_by_feedback_chat_user_id'];
                $createdByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserHasPic = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserPic = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                array_push($responseListOfSchoolClassOpenDoubtsFeedback, array(
                    'feedback_doubt_chat_id' => $feedbackDoubtChatId,
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $feedbackIsExpired,
                    'is_live' => $isLive,

                    'feedback_doubt_title' => $row['title'],
                    'feedback_doubt_description' => $row['description'],
                    'feedback_doubt_room' => $row['room'],
                    'feedback_doubt_last_message' => $row['last_message'],
                    'feedback_doubt_total_message_count' => $row['total_message_count'],
                    'feedback_doubt_created_by_feedback_chat_user_id' => $createdByFeedbackChatUserId,
                    'feedback_doubt_created_by_user_prime_id' => $createdByUserPrimeId,
                    'feedback_doubt_created_by_user_account_id' => $createdByUserAccountId,
                    'feedback_doubt_created_by_user_sub_account_type' => $createdByUserSubAccountType,
                    'feedback_doubt_created_by_user_has_pic' => $createdByUserHasPic,
                    'feedback_doubt_created_by_user_pic' => $createdByUserPic,
                    'feedback_doubt_created_by_user_name' => $createdByUserName,
                    'feedback_doubt_created_by_user_abb' => $createdByUserAbb,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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
            /*Closed Doubts limit - 10 newest*/
            $isClosed = 1;
            $queryListOfSchoolClassClosedDoubtsFeedback = "select * from feedback_doubt_chat where is_closed = $isClosed and school_class_id = $schoolClassId
            order by date_created desc limit 10;";
            $resultListOfSchoolClassClosedDoubtsFeedback = mysqli_query($this->con, $queryListOfSchoolClassClosedDoubtsFeedback);
            $responseListOfSchoolClassClosedDoubtsFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolClassClosedDoubtsFeedback)) {
                $feedbackDoubtChatId = $row['feedback_doubt_chat_id'];
                $feedbackId = $this->getFeedbackIdFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $this->getSessionIdFromFeedbackId($feedbackId);
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $this->getExpiryDateFromFeedbackId($feedbackId);
                $feedbackIsExpired = $this->getIsExpiredFromFeedbackId($feedbackId);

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                $createdByFeedbackChatUserId = $row['created_by_feedback_chat_user_id'];
                $createdByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserHasPic = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserPic = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                array_push($responseListOfSchoolClassClosedDoubtsFeedback, array(
                    'feedback_doubt_chat_id' => $feedbackDoubtChatId,
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $feedbackIsExpired,
                    'is_live' => $isLive,

                    'feedback_doubt_title' => $row['title'],
                    'feedback_doubt_description' => $row['description'],
                    'feedback_doubt_room' => $row['room'],
                    'feedback_doubt_last_message' => $row['last_message'],
                    'feedback_doubt_total_message_count' => $row['total_message_count'],
                    'feedback_doubt_created_by_feedback_chat_user_id' => $createdByFeedbackChatUserId,
                    'feedback_doubt_created_by_user_prime_id' => $createdByUserPrimeId,
                    'feedback_doubt_created_by_user_account_id' => $createdByUserAccountId,
                    'feedback_doubt_created_by_user_sub_account_type' => $createdByUserSubAccountType,
                    'feedback_doubt_created_by_user_has_pic' => $createdByUserHasPic,
                    'feedback_doubt_created_by_user_pic' => $createdByUserPic,
                    'feedback_doubt_created_by_user_name' => $createdByUserName,
                    'feedback_doubt_created_by_user_abb' => $createdByUserAbb,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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
            /*Expired*/
            $isLive = 1;
            $isExpired = 1;
            $queryListOfSchoolClassExpiredFeedback = "select * from feedback where is_deleted = $isDeleted and school_class_id = $schoolClassId
            and is_expired = $isExpired order by start_date desc limit 20;";
            $resultListOfSchoolClassExpiredFeedback = mysqli_query($this->con, $queryListOfSchoolClassExpiredFeedback);
            $responseListOfSchoolClassExpiredFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSchoolClassExpiredFeedback)) {
                $feedbackId = $row['feedback_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $row['session_id'];
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $row['expiry_date'];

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                array_push($responseListOfSchoolClassExpiredFeedback, array(
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $row['is_expired'],
                    'is_live' => $isLive,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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

            if (isset($responseListOfSchoolClassTodaysFeedback) &&
                (isset($responseListOfSchoolClassPendingFeedback)) &&
                (isset($responseListOfSchoolClassOpenDoubtsFeedback)) &&
                (isset($responseListOfSchoolClassClosedDoubtsFeedback)) &&
                (isset($responseListOfSchoolClassExpiredFeedback))
            ) {
                $json = array('list_of_school_class_todays_feedback' => $responseListOfSchoolClassTodaysFeedback,
                    'list_of_school_class_pending_feedback' => $responseListOfSchoolClassPendingFeedback,
                    'list_of_school_class_open_doubts_feedback' => $responseListOfSchoolClassOpenDoubtsFeedback,
                    'list_of_school_class_closed_doubts_feedback' => $responseListOfSchoolClassClosedDoubtsFeedback,
                    'list_of_school_class_expired_feedback' => $responseListOfSchoolClassExpiredFeedback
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

    public function listOfStudentFeedback($canLeaveFeedback, $studentId, $schoolDivId, $isDeleted,
                                          $userPrimeId, $userAccountId, $userSubAccountType)
    {
        /*Pending*/ /*Check if user has voted and if user has doubts*/
        /*Open Doubts*/
        /*Closed Doubts*/

        try {
            /*Today*/
            /*check if student id exists in feedback student list, if not student was absent and no feedback*/
            /*Check if user has voted and if user has doubts*/
            $user = new user();
            $todayDate = getTodayDate();
            $teacher = new teacher();
            $subject = new subject();
            $chapter = new chapter();
            $session = new session();
            $holiday = new holiday();
            $student = new student();

            $responseListTodaysFeedback = array();
            $responseListPendingFeedback = array();

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($userAccountId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($userAccountId);

            $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $studentUserPrimeId, $userAccountId, $studentUserSubAccountType);

            if ($isHoliday) {
                $isHoliday = 1;
            } else {
                $isHoliday = 0;
            }

            if ($canLeaveFeedback == 0) {
                /*Do nothing*/
            } else {
                if ($isHoliday > 0) {
                    /*Do nothing*/
                } else {
                    $isLive = 1;
                    $isExpired = 0;
                    $queryListTodaysFeedback = "select feedback_id, subject_id, teacher_id, session_id, expiry_date 
                    from feedback where is_deleted = $isDeleted and school_div_id = $schoolDivId
                    and is_live = $isLive and is_expired = $isExpired and feedback_date = '$todayDate' 
                    order by start_date desc;";
                    $resultListTodaysFeedback = mysqli_query($this->con, $queryListTodaysFeedback);
                    while ($row = mysqli_fetch_array($resultListTodaysFeedback)) {
                        $feedbackId = $row['feedback_id'];
                        if ($this->studentExistsNonDeletedInFeedbackStudentList($feedbackId, $studentId)) {
                            $subjectId = $row['subject_id'];
                            $teacherId = $row['teacher_id'];
                            $sessionId = $row['session_id'];
                            $feedbackEndTime = $row['expiry_date'];

                            $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                            $feedbackPollSubmitted = $this->userExistsFeedbackPoll($feedbackId, $userPrimeId, $userAccountId,
                                $userSubAccountType);
                            $feedbackDoubtSubmitted = $this->userExistsAsCreatorFeedbackDoubtChat($feedbackId, $userPrimeId,
                                $userAccountId, $userSubAccountType);

                            if ($feedbackPollSubmitted) {
                                $feedbackPollId = $this->getFeedbackPollIdFromUserPrimeId($feedbackId, $userPrimeId,
                                    $userAccountId, $userSubAccountType);
                                $vote = $this->getVoteFromFeedbackPollId($feedbackPollId);
                                $feedbackPollSubmitted = 1;
                            } else {
                                $vote = 0;
                                $feedbackPollSubmitted = 0;
                            }

                            if ($feedbackDoubtSubmitted > 0) {
                                $feedbackDoubtChatId = $this->getFeedbackDoubtChatIdFromFeedbackIdAndUserPrimeId($feedbackId, $userPrimeId,
                                    $userAccountId, $userSubAccountType);
                                $feedbackDoubtRoom = $this->getRoomFromFeedbackDoubtChatId($feedbackDoubtChatId);
                                $feedbackDoubtTitle = $this->getTitleFromFeedbackDoubtChatId($feedbackDoubtChatId);
                                $feedbackDoubtDescription = $this->getDescriptionFromFeedbackDoubtChatId($feedbackDoubtChatId);
                                $feedbackDoubtIsClosed = $this->getIsClosedFromFeedbackDoubtChatId($feedbackDoubtChatId);
                                $totalMessageCount = $this->getTotalMessageCountFromFeedbackDoubtChatId($feedbackDoubtChatId);
                                $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $userPrimeId,
                                    $userAccountId, $userSubAccountType);
                                $messageReadCount = $this->getMessageReadCountFromFeedbackChatUserId($feedbackChatUserId);
                                $messageUnreadCount = $totalMessageCount - $messageReadCount;
                                $feedbackDoubtSubmitted = 1;
                            } else {
                                $feedbackDoubtChatId = 0;
                                $feedbackDoubtRoom = "";
                                $feedbackDoubtTitle = "";
                                $feedbackDoubtDescription = "";
                                $feedbackDoubtIsClosed = 0;
                                $messageUnreadCount = 0;
                                $feedbackDoubtSubmitted = 0;
                            }

                            $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                            $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                            $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                            $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                            $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                            $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId,
                                $teacherUserSubAccountType);
                            $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId,
                                $teacherUserSubAccountType);
                            $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId,
                                $teacherUserSubAccountType);
                            $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId,
                                $teacherUserSubAccountType);

                            $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                            if ($sessionCreated > 0) {
                                $chapterId = $session->getChapterIdFromSessionId($sessionId);
                                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                                $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                                $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                                $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                            } else {
                                $chapterTitle = "";
                                $chapterDescription = "";
                                $chapterPosition = 0;
                                $sessionTitle = "";
                                $sessionDescription = "";
                            }

                            array_push($responseListTodaysFeedback, array(
                                '1' => $feedbackId, // feedback_id
                                '2' => getInTime($feedbackEndTime), // feedback_expiry_date
                                '3' => $sessionCreated, // session_created
                                '4' => $sessionNumber, // session_number
                                '5' => $sessionTitle, // session_title
                                '6' => $sessionDescription, // session_description

                                '7' => $chapterTitle, // chapter_title
                                '8' => $chapterDescription, // chapter_description
                                '9' => $chapterPosition, // chapter_position

                                'a' => $feedbackPollSubmitted, // feedback_poll_submitted
                                'b' => $vote, // feedback_poll_vote
                                'c' => $feedbackDoubtSubmitted, // feedback_doubt_submitted
                                'd' => $feedbackDoubtChatId, // feedback_doubt_chat_id
                                'e' => $feedbackDoubtRoom, // feedback_doubt_room
                                'f' => $feedbackDoubtTitle, // feedback_doubt_title
                                'g' => $feedbackDoubtDescription, // feedback_doubt_description
                                'h' => $feedbackDoubtIsClosed, // feedback_doubt_is_closed
                                'i' => $messageUnreadCount, // unread_messages_count

                                'j' => $subjectTitle, // subject_title
                                'k' => $subjectAbb, // subject_abb
                                'l' => $subjectHasImage, // subject_has_image
                                'm' => $subjectImageLink, // subject_image_link

                                'n' => $teacherName, // teacher_name
                                'o' => $teacherAbb, // teacher_abb
                                'p' => $teacherUserSubAccountType, // teacher_user_sub_account_type
                                'q' => $teacherHasImage, // teacher_has_image
                                'r' => $teacherImageLink // teacher_image_link
                            ));
                        }
                    }
                }

                /*Pending*/
                $isLive = 1;
                $isExpired = 0;
                $todayDate = getTodayDate();
                $todayDate = new DateTime($todayDate);
                $todayDate = $todayDate->format("Y-m-d");

                $queryListPendingFeedback = "select feedback_id, subject_id, teacher_id, session_id, expiry_date 
                from feedback where is_deleted = $isDeleted and school_div_id = $schoolDivId
                and is_live = $isLive and is_expired = $isExpired and feedback_date != '$todayDate' 
                order by start_date desc;";
                $resultListPendingFeedback = mysqli_query($this->con, $queryListPendingFeedback);
                while ($row = mysqli_fetch_array($resultListPendingFeedback)) {
                    $feedbackId = $row['feedback_id'];
                    if ($this->studentExistsNonDeletedInFeedbackStudentList($feedbackId, $studentId)) {
                        $subjectId = $row['subject_id'];
                        $teacherId = $row['teacher_id'];
                        $sessionId = $row['session_id'];
                        $feedbackEndTime = $row['expiry_date'];

                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        $feedbackPollSubmitted = $this->userExistsFeedbackPoll($feedbackId, $userPrimeId, $userAccountId, $userSubAccountType);
                        $feedbackDoubtSubmitted = $this->userExistsAsCreatorFeedbackDoubtChat($feedbackId, $userPrimeId, $userAccountId, $userSubAccountType);

                        if ($feedbackPollSubmitted) {
                            $feedbackPollId = $this->getFeedbackPollIdFromUserPrimeId($feedbackId, $userPrimeId, $userAccountId, $userSubAccountType);
                            $vote = $this->getVoteFromFeedbackPollId($feedbackPollId);
                            $feedbackPollSubmitted = 1;
                        } else {
                            $vote = 0;
                            $feedbackPollSubmitted = 0;
                        }

                        if ($feedbackDoubtSubmitted > 0) {
                            $feedbackDoubtChatId = $this->getFeedbackDoubtChatIdFromFeedbackIdAndUserPrimeId($feedbackId, $userPrimeId, $userAccountId, $userSubAccountType);
                            $feedbackDoubtRoom = $this->getRoomFromFeedbackDoubtChatId($feedbackDoubtChatId);
                            $feedbackDoubtTitle = $this->getTitleFromFeedbackDoubtChatId($feedbackDoubtChatId);
                            $feedbackDoubtDescription = $this->getDescriptionFromFeedbackDoubtChatId($feedbackDoubtChatId);
                            $feedbackDoubtIsClosed = $this->getIsClosedFromFeedbackDoubtChatId($feedbackDoubtChatId);
                            $totalMessageCount = $this->getTotalMessageCountFromFeedbackDoubtChatId($feedbackDoubtChatId);
                            $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType);
                            $messageReadCount = $this->getMessageReadCountFromFeedbackChatUserId($feedbackChatUserId);
                            $messageUnreadCount = $totalMessageCount - $messageReadCount;
                            $feedbackDoubtSubmitted = 1;
                        } else {
                            $feedbackDoubtChatId = 0;
                            $feedbackDoubtRoom = "";
                            $feedbackDoubtTitle = "";
                            $feedbackDoubtDescription = "";
                            $feedbackDoubtIsClosed = 0;
                            $messageUnreadCount = 0;
                            $feedbackDoubtSubmitted = 0;
                        }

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

                        $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                        if ($sessionCreated > 0) {
                            $chapterId = $session->getChapterIdFromSessionId($sessionId);
                            $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                            $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                            $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                            $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                        } else {
                            $chapterTitle = "";
                            $chapterDescription = "";
                            $chapterPosition = 0;
                            $sessionTitle = "";
                            $sessionDescription = "";
                        }

                        array_push($responseListPendingFeedback, array(
                            '1' => $feedbackId, // feedback_id
                            '2' => getInTime($feedbackEndTime), // feedback_expiry_date
                            '3' => $sessionCreated, // session_created
                            '4' => $sessionNumber, // session_number
                            '5' => $sessionTitle, // session_title
                            '6' => $sessionDescription, // session_description

                            '7' => $chapterTitle, // chapter_title
                            '8' => $chapterDescription, // chapter_description
                            '9' => $chapterPosition, // chapter_position

                            'a' => $feedbackPollSubmitted, // feedback_poll_submitted
                            'b' => $vote, // feedback_poll_vote
                            'c' => $feedbackDoubtSubmitted, // feedback_doubt_submitted
                            'd' => $feedbackDoubtChatId, // feedback_doubt_chat_id
                            'e' => $feedbackDoubtRoom, // feedback_doubt_room
                            'f' => $feedbackDoubtTitle, // feedback_doubt_title
                            'g' => $feedbackDoubtDescription, // feedback_doubt_description
                            'h' => $feedbackDoubtIsClosed, // feedback_doubt_is_closed
                            'i' => $messageUnreadCount, // unread_messages_count

                            'j' => $subjectTitle, // subject_title
                            'k' => $subjectAbb, // subject_abb
                            'l' => $subjectHasImage, // subject_has_image
                            'm' => $subjectImageLink, // subject_image_link

                            'n' => $teacherName, // teacher_name
                            'o' => $teacherAbb, // teacher_abb
                            'p' => $teacherUserSubAccountType, // teacher_user_sub_account_type
                            'q' => $teacherHasImage, // teacher_has_image
                            'r' => $teacherImageLink // teacher_image_link
                        ));
                    }
                }
            }

            /*Open Doubts*/
            $isCreator = 1;
            $queryListOpenDoubtsFeedback = "select feedback_doubt_chat_id, feedback_chat_user_id, 
            date_created from feedback_chat_users where is_creator = $isCreator 
            and user_prime_id = $userPrimeId and user_account_id = $userAccountId and user_sub_account_type = 
            '$userSubAccountType' order by date_created desc;";
            $resultListOpenDoubtsFeedback = mysqli_query($this->con, $queryListOpenDoubtsFeedback);
            $responseListOpenDoubtsFeedback = array();

            while ($row = mysqli_fetch_array($resultListOpenDoubtsFeedback)) {
                $feedbackDoubtChatId = $row['feedback_doubt_chat_id'];
                $dateCreated = $row['date_created'];
                $dateCreated = getTimeAgo($dateCreated);
                if ($this->getIsClosedFromFeedbackDoubtChatId($feedbackDoubtChatId) == 0) {
                    $feedbackId = $this->getFeedbackIdFromFeedbackDoubtChatId($feedbackDoubtChatId);
                    $subjectId = $this->getSubjectIdFromFeedbackId($feedbackId);
                    $teacherId = $this->getTeacherIdFromFeedbackId($feedbackId);
                    $sessionId = $this->getSessionIdFromFeedbackId($feedbackId);
                    $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                    $feedbackEndTime = $this->getExpiryDateFromFeedbackId($feedbackId);
                    $feedbackIsExpired = $this->getIsExpiredFromFeedbackId($feedbackId);
                    if ($feedbackIsExpired > 0) {
                        $feedbackEndTime = getTimeAgo($feedbackEndTime);
                    } else {
                        $feedbackEndTime = getInTime($feedbackEndTime);
                    }

                    $feedbackDoubtRoom = $this->getRoomFromFeedbackDoubtChatId($feedbackDoubtChatId);
                    $feedbackDoubtTitle = $this->getTitleFromFeedbackDoubtChatId($feedbackDoubtChatId);
                    $feedbackDoubtDescription = $this->getDescriptionFromFeedbackDoubtChatId($feedbackDoubtChatId);
                    $feedbackDoubtIsClosed = $this->getIsClosedFromFeedbackDoubtChatId($feedbackDoubtChatId);
                    $totalMessageCount = $this->getTotalMessageCountFromFeedbackDoubtChatId($feedbackDoubtChatId);
                    $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $messageReadCount = $this->getMessageReadCountFromFeedbackChatUserId($feedbackChatUserId);
                    $messageUnreadCount = $totalMessageCount - $messageReadCount;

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

                    $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                    if ($sessionCreated > 0) {
                        $chapterId = $session->getChapterIdFromSessionId($sessionId);
                        $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                        $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                        $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                        $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                        $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                    } else {
                        $chapterTitle = "";
                        $chapterPosition = 0;
                        $sessionTitle = "";
                        $sessionDescription = "";
                        $chapterDescription = "";
                    }

                    $lastMessage = $this->getLastMessageFromFeedbackDoubtChatId($feedbackDoubtChatId);
                    $closedByUserName = 0;

                    array_push($responseListOpenDoubtsFeedback, array(
                        '1' => $feedbackDoubtChatId, // feedback_doubt_chat_id
                        '2' => $feedbackEndTime, // feedback_expiry_date
                        '3' => $sessionCreated, // session_created
                        '4' => $sessionNumber, // session_number
                        '5' => $sessionTitle, // session_title
                        '6' => $sessionDescription, // session_description

                        '7' => $feedbackDoubtRoom, // feedback_doubt_room
                        '8' => $feedbackDoubtTitle, // feedback_doubt_title
                        '9' => $feedbackDoubtDescription, // feedback_doubt_description
                        'a' => $feedbackDoubtIsClosed, // feedback_doubt_is_closed
                        'b' => $messageUnreadCount, // messages_unread_count

                        'c' => $lastMessage, // feedback_doubt_last_message

                        'd' => $closedByUserName, // feedback_doubt_closed_by_user_name

                        'e' => $chapterTitle, // chapter_title
                        'f' => $chapterPosition, // chapter_position

                        'g' => $subjectTitle, // subject_title
                        'h' => $subjectAbb, // subject_abb
                        'i' => $subjectHasImage, // subject_has_image
                        'j' => $subjectImageLink, // subject_image_link

                        'k' => $teacherName, // teacher_name
                        'l' => $teacherAbb, // teacher_abb
                        'm' => $teacherHasImage, // teacher_has_image
                        'n' => $teacherImageLink, // teacher_image_link
                        'o' => $dateCreated,
                        'p' => $chapterDescription
                    ));
                }
            }

            /*Closed Doubts*/
            $isCreator = 1;
            $queryListClosedDoubtsFeedback = "select feedback_doubt_chat_id, feedback_chat_user_id, 
            date_created from feedback_chat_users where is_creator = $isCreator  and user_prime_id = $userPrimeId 
            and user_account_id = $userAccountId and user_sub_account_type = '$userSubAccountType' 
            order by date_created desc;";
            $resultListClosedDoubtsFeedback = mysqli_query($this->con, $queryListClosedDoubtsFeedback);
            $responseListClosedDoubtsFeedback = array();

            while ($row = mysqli_fetch_array($resultListClosedDoubtsFeedback)) {
                $feedbackDoubtChatId = $row['feedback_doubt_chat_id'];
                $dateCreated = $row['date_created'];
                $dateCreated = getInTime($dateCreated);
                if ($this->getIsClosedFromFeedbackDoubtChatId($feedbackDoubtChatId) > 0) {
                    $feedbackId = $this->getFeedbackIdFromFeedbackDoubtChatId($feedbackDoubtChatId);
                    $subjectId = $this->getSubjectIdFromFeedbackId($feedbackId);
                    $teacherId = $this->getTeacherIdFromFeedbackId($feedbackId);
                    $sessionId = $this->getSessionIdFromFeedbackId($feedbackId);
                    $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                    $feedbackEndTime = $this->getExpiryDateFromFeedbackId($feedbackId);
                    $feedbackIsExpired = $this->getIsExpiredFromFeedbackId($feedbackId);
                    if ($feedbackIsExpired > 0) {
                        $feedbackEndTime = getTimeAgo($feedbackEndTime);
                    } else {
                        $feedbackEndTime = getInTime($feedbackEndTime);
                    }

                    $feedbackDoubtRoom = $this->getRoomFromFeedbackDoubtChatId($feedbackDoubtChatId);
                    $feedbackDoubtTitle = $this->getTitleFromFeedbackDoubtChatId($feedbackDoubtChatId);
                    $feedbackDoubtDescription = $this->getDescriptionFromFeedbackDoubtChatId($feedbackDoubtChatId);
                    $feedbackDoubtIsClosed = $this->getIsClosedFromFeedbackDoubtChatId($feedbackDoubtChatId);
                    $totalMessageCount = $this->getTotalMessageCountFromFeedbackDoubtChatId($feedbackDoubtChatId);
                    $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType);
                    $messageReadCount = $this->getMessageReadCountFromFeedbackChatUserId($feedbackChatUserId);
                    $messageUnreadCount = $totalMessageCount - $messageReadCount;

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

                    $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                    if ($sessionCreated > 0) {
                        $chapterId = $session->getChapterIdFromSessionId($sessionId);
                        $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                        $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                        $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                        $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                        $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    } else {
                        $chapterTitle = "";
                        $chapterPosition = 0;
                        $sessionTitle = "";
                        $sessionDescription = "";
                        $chapterDescription = "";
                    }

                    $lastMessage = $this->getLastMessageFromFeedbackDoubtChatId($feedbackDoubtChatId);

                    $closedByFeedbackChatUserId = $this->getClosedByFeedbackChatUserIdFromFeedbackDoubtChatId($feedbackDoubtChatId);
                    $closedByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($closedByFeedbackChatUserId);
                    $closedByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($closedByFeedbackChatUserId);
                    $closedByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($closedByFeedbackChatUserId);
                    $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);

                    array_push($responseListClosedDoubtsFeedback, array(
                        '1' => $feedbackDoubtChatId, // feedback_doubt_chat_id
                        '2' => $feedbackEndTime, // feedback_expiry_date
                        '3' => $sessionCreated, // session_created
                        '4' => $sessionNumber, // session_number
                        '5' => $sessionTitle, // session_title
                        '6' => $sessionDescription, // session_description

                        '7' => $feedbackDoubtRoom, // feedback_doubt_room
                        '8' => $feedbackDoubtTitle, // feedback_doubt_title
                        '9' => $feedbackDoubtDescription, // feedback_doubt_description
                        'a' => $feedbackDoubtIsClosed, // feedback_doubt_is_closed
                        'b' => $messageUnreadCount, // messages_unread_count

                        'c' => $lastMessage, // feedback_doubt_last_message

                        'd' => $closedByUserName, // feedback_doubt_closed_by_user_name

                        'e' => $chapterTitle, // chapter_title
                        'f' => $chapterPosition, // chapter_position

                        'g' => $subjectTitle, // subject_title
                        'h' => $subjectAbb, // subject_abb
                        'i' => $subjectHasImage, // subject_has_image
                        'j' => $subjectImageLink, // subject_image_link

                        'k' => $teacherName, // teacher_name
                        'l' => $teacherAbb, // teacher_abb
                        'm' => $teacherHasImage, // teacher_has_image
                        'n' => $teacherImageLink, // teacher_image_link
                        'o' => $dateCreated,
                        'p' => $chapterDescription
                    ));
                }
            }

            if ((isset($responseListOpenDoubtsFeedback)) ||
                (isset($responseListClosedDoubtsFeedback))
            ) {
                $json = array('1' => $canLeaveFeedback,
                    '2' => $responseListTodaysFeedback,
                    '3' => $responseListPendingFeedback,
                    '4' => $responseListOpenDoubtsFeedback,
                    '5' => $responseListClosedDoubtsFeedback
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

    public function listOfSubjectFeedback($subjectId, $schoolId, $isDeleted)
    {
        try {
            /*Today*/
            $user = new user();
            $todayDate = getTodayDate();
            $teacher = new teacher();
            $subject = new subject();
            $chapter = new chapter();
            $session = new session();
            $division = new division();
            $class = new classes();

            $isLive = 1;
            $queryListOfSubjectTodaysFeedback = "select * from feedback where is_deleted = $isDeleted and school_id = $schoolId and subject_id = $subjectId
            and is_live = $isLive and feedback_date = $todayDate order by start_date desc;";
            $resultListOfSubjectTodaysFeedback = mysqli_query($this->con, $queryListOfSubjectTodaysFeedback);
            $responseListOfSubjectTodaysFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSubjectTodaysFeedback)) {
                $feedbackId = $row['feedback_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $row['session_id'];
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $row['expiry_date'];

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                array_push($responseListOfSubjectTodaysFeedback, array(
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $row['is_expired'],
                    'is_live' => $isLive,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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

            /*Pending*/
            $isLive = 1;
            $isExpired = 0;
            $queryListOfSubjectPendingFeedback = "select * from feedback where is_deleted = $isDeleted and school_id = $schoolId and subject_id = $subjectId
            and is_live = $isLive and is_expired = $isExpired and feedback_date != $todayDate order by start_date desc;";
            $resultListOfSubjectPendingFeedback = mysqli_query($this->con, $queryListOfSubjectPendingFeedback);
            $responseListOfSubjectPendingFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSubjectPendingFeedback)) {
                $feedbackId = $row['feedback_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $row['session_id'];
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $row['expiry_date'];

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                array_push($responseListOfSubjectPendingFeedback, array(
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $row['is_expired'],
                    'is_live' => $isLive,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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

            /*Open Doubts*/
            $isClosed = 0;
            $queryListOfSubjectOpenDoubtsFeedback = "select * from feedback_doubt_chat where is_closed = $isClosed and school_id = $schoolId and subject_id = $subjectId
            order by date_created desc;";
            $resultListOfSubjectOpenDoubtsFeedback = mysqli_query($this->con, $queryListOfSubjectOpenDoubtsFeedback);
            $responseListOfSubjectOpenDoubtsFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSubjectOpenDoubtsFeedback)) {
                $feedbackDoubtChatId = $row['feedback_doubt_chat_id'];
                $feedbackId = $this->getFeedbackIdFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $this->getSessionIdFromFeedbackId($feedbackId);
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $this->getExpiryDateFromFeedbackId($feedbackId);
                $feedbackIsExpired = $this->getIsExpiredFromFeedbackId($feedbackId);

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                $createdByFeedbackChatUserId = $row['created_by_feedback_chat_user_id'];
                $createdByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserHasPic = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserPic = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                array_push($responseListOfSubjectOpenDoubtsFeedback, array(
                    'feedback_doubt_chat_id' => $feedbackDoubtChatId,
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $feedbackIsExpired,
                    'is_live' => $isLive,

                    'feedback_doubt_title' => $row['title'],
                    'feedback_doubt_description' => $row['description'],
                    'feedback_doubt_room' => $row['room'],
                    'feedback_doubt_last_message' => $row['last_message'],
                    'feedback_doubt_total_message_count' => $row['total_message_count'],
                    'feedback_doubt_created_by_feedback_chat_user_id' => $createdByFeedbackChatUserId,
                    'feedback_doubt_created_by_user_prime_id' => $createdByUserPrimeId,
                    'feedback_doubt_created_by_user_account_id' => $createdByUserAccountId,
                    'feedback_doubt_created_by_user_sub_account_type' => $createdByUserSubAccountType,
                    'feedback_doubt_created_by_user_has_pic' => $createdByUserHasPic,
                    'feedback_doubt_created_by_user_pic' => $createdByUserPic,
                    'feedback_doubt_created_by_user_name' => $createdByUserName,
                    'feedback_doubt_created_by_user_abb' => $createdByUserAbb,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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
            /*Closed Doubts limit - 10 newest*/
            $isClosed = 1;
            $queryListOfSubjectClosedDoubtsFeedback = "select * from feedback_doubt_chat where is_closed = $isClosed and school_id = $schoolId and subject_id = $subjectId
            order by date_created desc limit 10;";
            $resultListOfSubjectClosedDoubtsFeedback = mysqli_query($this->con, $queryListOfSubjectClosedDoubtsFeedback);
            $responseListOfSubjectClosedDoubtsFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSubjectClosedDoubtsFeedback)) {
                $feedbackDoubtChatId = $row['feedback_doubt_chat_id'];
                $feedbackId = $this->getFeedbackIdFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $this->getSessionIdFromFeedbackId($feedbackId);
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $this->getExpiryDateFromFeedbackId($feedbackId);
                $feedbackIsExpired = $this->getIsExpiredFromFeedbackId($feedbackId);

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                $createdByFeedbackChatUserId = $row['created_by_feedback_chat_user_id'];
                $createdByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserHasPic = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserPic = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                array_push($responseListOfSubjectClosedDoubtsFeedback, array(
                    'feedback_doubt_chat_id' => $feedbackDoubtChatId,
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $feedbackIsExpired,
                    'is_live' => $isLive,

                    'feedback_doubt_title' => $row['title'],
                    'feedback_doubt_description' => $row['description'],
                    'feedback_doubt_room' => $row['room'],
                    'feedback_doubt_last_message' => $row['last_message'],
                    'feedback_doubt_total_message_count' => $row['total_message_count'],
                    'feedback_doubt_created_by_feedback_chat_user_id' => $createdByFeedbackChatUserId,
                    'feedback_doubt_created_by_user_prime_id' => $createdByUserPrimeId,
                    'feedback_doubt_created_by_user_account_id' => $createdByUserAccountId,
                    'feedback_doubt_created_by_user_sub_account_type' => $createdByUserSubAccountType,
                    'feedback_doubt_created_by_user_has_pic' => $createdByUserHasPic,
                    'feedback_doubt_created_by_user_pic' => $createdByUserPic,
                    'feedback_doubt_created_by_user_name' => $createdByUserName,
                    'feedback_doubt_created_by_user_abb' => $createdByUserAbb,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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
            /*Expired*/
            $isLive = 1;
            $isExpired = 1;
            $queryListOfSubjectExpiredFeedback = "select * from feedback where is_deleted = $isDeleted and school_id = $schoolId and subject_id = $subjectId
            and is_expired = $isExpired order by start_date desc limit 20;";
            $resultListOfSubjectExpiredFeedback = mysqli_query($this->con, $queryListOfSubjectExpiredFeedback);
            $responseListOfSubjectExpiredFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfSubjectExpiredFeedback)) {
                $feedbackId = $row['feedback_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $schoolDivId = $row['school_div_id'];
                $schoolClassId = $row['school_class_id'];
                $sessionId = $row['session_id'];
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                $feedbackEndTime = $row['expiry_date'];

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

                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);

                $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasDoubts) {
                    $feedbackHasDoubts = 1;
                    $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasDoubts = 0;
                    $numberOfDoubts = 0;
                }

                $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
                if ($feedbackHasActiveDoubts) {
                    $feedbackHasActiveDoubts = 1;
                    $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
                } else {
                    $feedbackHasActiveDoubts = 0;
                    $numberOfActiveDoubts = 0;
                }

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                } else {
                    $chapterId = 0;
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                    $sessionDescription = "";
                }

                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYes = $this->getTotalYesFromFeedbackId($feedbackId);
                $totalNo = $this->getTotalNoFromFeedbackId($feedbackId);

                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                $validNo = $this->getValidNoFromFeedbackId($feedbackId);

                array_push($responseListOfSubjectExpiredFeedback, array(
                    'feedback_id' => $feedbackId,
                    'feedback_expiry_date' => $feedbackEndTime,
                    'session_created' => $sessionCreated,
                    'session_number' => $sessionNumber,
                    'session_title' => $sessionTitle,
                    'session_description' => $sessionDescription,
                    'school_class_id' => $schoolClassId,
                    'school_div_id' => $schoolDivId,
                    'subject_id' => $subjectId,
                    'teacher_id' => $teacherId,
                    'is_expired' => $row['is_expired'],
                    'is_live' => $isLive,

                    'feedback_has_doubts' => $feedbackHasDoubts,
                    'number_of_doubts' => $numberOfDoubts,
                    'feedback_has_active_doubts' => $feedbackHasActiveDoubts,
                    'number_of_active_doubts' => $numberOfActiveDoubts,

                    'total_votes' => $totalVotes,
                    'total_yes' => $totalYes,
                    'total_no' => $totalNo,

                    'max_valid_votes' => $maxValidVotes,
                    'valid_yes' => $validYes,
                    'valid_no' => $validNo,

                    'chapter_id' => $chapterId,
                    'chapter_title' => $chapterTitle,
                    'chapter_description' => $chapterDescription,
                    'chapter_position' => $chapterPosition,

                    'subject_title' => $subjectTitle,
                    'subject_abb' => $subjectAbb,
                    'subject_has_image' => $subjectHasImage,
                    'subject_image_link' => $subjectImageLink,

                    'school_div_name' => $schoolDivName,
                    'school_div_abb' => $schoolDivAbb,
                    'school_div_has_image' => $schoolDivHasImage,
                    'school_div_image_link' => $schoolDivImageLink,

                    'school_class_name' => $schoolClassName,
                    'school_class_abb' => $schoolClassAbb,
                    'school_class_has_image' => $schoolClassHasImage,
                    'school_class_image_link' => $schoolClassImageLink,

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

            if (isset($responseListOfSubjectTodaysFeedback) &&
                (isset($responseListOfSubjectPendingFeedback)) &&
                (isset($responseListOfSubjectOpenDoubtsFeedback)) &&
                (isset($responseListOfSubjectClosedDoubtsFeedback)) &&
                (isset($responseListOfSubjectExpiredFeedback))
            ) {
                $json = array('list_of_subject_todays_feedback' => $responseListOfSubjectTodaysFeedback,
                    'list_of_subject_pending_feedback' => $responseListOfSubjectPendingFeedback,
                    'list_of_subject_open_doubts_feedback' => $responseListOfSubjectOpenDoubtsFeedback,
                    'list_of_subject_closed_doubts_feedback' => $responseListOfSubjectClosedDoubtsFeedback,
                    'list_of_subject_expired_feedback' => $responseListOfSubjectExpiredFeedback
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

    public function giveFeedback($feedbackId, $answerFeedback, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        /*Check poll user exist*/
        if ($this->userExistsFeedbackPoll($feedbackId, $userPrimeId, $userAccountId, $userSubAccountType)) {
            return false;
        } else {
            $user = new user();
            $feedback = new feedback();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            switch (strtolower($userAccountType)) {
                case "student": {
                    $student = new student();
                    if ($student->getCanLeaveFeedbackFromStudentId($userAccountId) > 0) {
                        /* check student exists in feedback student list */
                        if ($feedback->studentExistsNonDeletedInFeedbackStudentList($feedbackId, $userAccountId)) {
                            $feedbackStudentListId = $this->getFeedbackStudentListIdFromStudentId($feedbackId, $userAccountId);
                            $feedback->createFeedbackPollUser($answerFeedback, $feedbackId, $feedbackStudentListId, $userPrimeId, $userAccountId, $userSubAccountType);
                            $feedback->addTotalVotesCountToFeedbackResult($feedbackId);
                            if ($answerFeedback > 0) {
                                /*Yes vote*/
                                $voteCharacterToAdd = "c";
                                $feedback->addTotalYesCountToFeedbackResult($feedbackId);
                            } else {
                                /*No vote*/
                                $voteCharacterToAdd = "b";
                                $feedback->addTotalNoCountToFeedbackResult($feedbackId);
                            }

                            $currentVoteCharacter = $this->getVoteCharacterFromFeedbackStudentListId($feedbackStudentListId);

                            $currentVoteCharacter[0] = $voteCharacterToAdd;
                            $newVoteCharacter = $currentVoteCharacter;
                            $feedback->updateVoteCharacterFromFeedbackStudentListId($newVoteCharacter, $feedbackStudentListId);
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        return false;
                    }
                }
                    break;
                case "guardian": {
                    $guardian = new guardian();
                    $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);
                    if ($guardian->getCanLeaveFeedbackFromGuardianId($userAccountId) > 0) {
                        /* check student exists in feedback student list - attendance check */
                        if ($feedback->studentExistsNonDeletedInFeedbackStudentList($feedbackId, $studentId)) {
                            $feedbackStudentListId = $this->getFeedbackStudentListIdFromStudentId($feedbackId, $studentId);
                            $feedback->createFeedbackPollUser($answerFeedback, $feedbackId, $feedbackStudentListId, $userPrimeId, $userAccountId, $userSubAccountType);
                            $feedback->addTotalVotesCountToFeedbackResult($feedbackId);
                            if ($answerFeedback > 0) {
                                /*Yes vote*/
                                $voteCharacterToAdd = "c";
                                $feedback->addTotalYesCountToFeedbackResult($feedbackId);
                            } else {
                                /*No vote*/
                                $voteCharacterToAdd = "b";
                                $feedback->addTotalNoCountToFeedbackResult($feedbackId);
                            }

                            $currentVoteCharacter = $feedback->getVoteCharacterFromFeedbackStudentListId($feedbackStudentListId);
                            $guardianNumber = $guardian->getGuardiansNumberForStudentId($studentId, $userAccountId);
                            switch ($guardianNumber) {
                                case 0: {
                                    // do nothing
                                }
                                    break;
                                case 1: {
                                    $currentVoteCharacter[1] = $voteCharacterToAdd;
                                    $newVoteCharacter = $currentVoteCharacter;
                                    $feedback->updateVoteCharacterFromFeedbackStudentListId($newVoteCharacter, $feedbackStudentListId);
                                }
                                    break;
                                case 2: {
                                    $currentVoteCharacter[2] = $voteCharacterToAdd;
                                    $newVoteCharacter = $currentVoteCharacter;
                                    $feedback->updateVoteCharacterFromFeedbackStudentListId($newVoteCharacter, $feedbackStudentListId);
                                }
                                    break;
                                case 3: {
                                    $currentVoteCharacter[3] = $voteCharacterToAdd;
                                    $newVoteCharacter = $currentVoteCharacter;
                                    $feedback->updateVoteCharacterFromFeedbackStudentListId($newVoteCharacter, $feedbackStudentListId);
                                }
                                    break;
                                case 4: {
                                    $currentVoteCharacter[4] = $voteCharacterToAdd;
                                    $newVoteCharacter = $currentVoteCharacter;
                                    $feedback->updateVoteCharacterFromFeedbackStudentListId($newVoteCharacter, $feedbackStudentListId);
                                }
                                    break;
                                default: {
                                    //
                                }
                                    break;
                            }
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        return false;
                    }
                }
                    break;

                default: {
                    /* Do nothing */

                }
                    return false;
            }
        }
    }

    public function giveFeedbackForm($feedbackId, $title, $description, $feedbackRoom,
                                     $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $student = new student();

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
        switch (strtolower($userAccountType)) {
            case "student": {
                /* check student exists in feedback student list */
                if ($this->studentExistsNonDeletedInFeedbackStudentList($feedbackId, $userAccountId)) {
                    try {
                        $feedbackStudentListId = $this->getFeedbackStudentListIdFromStudentId($feedbackId, $userAccountId);
                        /* Create entry in feedback doubt */
                        $schoolClassId = $student->getClassIdFromStudentId($userAccountId);
                        $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
                        $schoolId = $student->getSchoolIdFromStudentId($userAccountId);
                        $teacherId = $this->getTeacherIdFromFeedbackId($feedbackId);
                        $subjectId = $this->getSubjectIdFromFeedbackId($feedbackId);
                        $lastMessage = "";
                        $totalMessageCount = 0;
                        $isClosed = 0;
                        $isCreator = 1;

                        $stmt = $this->con->prepare("INSERT INTO feedback_doubt_chat(feedback_id, school_class_id, school_div_id,
                        feedback_student_list_id,teacher_id,school_id,subject_id,room,title,description,last_message,total_message_count,
                        is_closed,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
                        $dateCreated = getServerTimeComplete();

                        $stmt->bind_param("iiiiiiissssiiss", $feedbackId, $schoolClassId, $schoolDivId,
                            $feedbackStudentListId, $teacherId, $schoolId, $subjectId, $feedbackRoom,
                            $title, $description, $lastMessage, $totalMessageCount,
                            $isClosed, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                        if ($stmt->execute()) {
                            $feedbackDoubtChatId = mysqli_insert_id($this->con);
                            $stmt->close();

                            $this->createFeedbackChatUser($feedbackDoubtChatId, $isCreator, $userPrimeId, $userAccountId, $userSubAccountType);

                            $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType);

                            $stmt = $this->con->prepare("UPDATE feedback_doubt_chat SET created_by_feedback_chat_user_id = ?,date_modified = ? 
                            WHERE feedback_doubt_chat.feedback_doubt_chat_id = ?;");
                            $dateModified = getServerTimeComplete();
                            $stmt->bind_param("isi", $feedbackChatUserId, $dateModified, $feedbackDoubtChatId);
                            $stmt->execute();
                            $stmt->close();

                            $message = "Title - " . $title . " Description - " . $description;
                            $messageType = "text";

                            $this->createFeedbackChatMessage($feedbackDoubtChatId, $feedbackChatUserId, $message, $messageType);

                            return true;
                        } else {
                            echo $stmt->error;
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
                break;

            case "guardian": {
                $guardian = new guardian();
                $studentId = $guardian->getStudentIdFromGuardianId($userAccountId);

                /* check student exists in feedback student list - attendance check */
                if ($this->studentExistsNonDeletedInFeedbackStudentList($feedbackId, $studentId)) {
                    try {
                        $feedbackStudentListId = $this->getFeedbackStudentListIdFromStudentId($feedbackId, $studentId);
                        /* Create entry in feedback doubt */
                        $schoolClassId = $student->getClassIdFromStudentId($studentId);
                        $schoolDivId = $student->getDivIdFromStudentId($studentId);
                        $schoolId = $student->getSchoolIdFromStudentId($studentId);
                        $teacherId = $this->getTeacherIdFromFeedbackId($feedbackId);
                        $subjectId = $this->getSubjectIdFromFeedbackId($feedbackId);
                        $lastMessage = "";
                        $totalMessageCount = 0;
                        $isClosed = 0;
                        $isCreator = 1;

                        $stmt = $this->con->prepare("INSERT INTO feedback_doubt_chat(feedback_id, school_class_id, school_div_id,
                        feedback_student_list_id,teacher_id,school_id,subject_id,room,title,description,last_message,total_message_count,
                        is_closed,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");
                        $dateCreated = getServerTimeComplete();

                        $stmt->bind_param("iiiiiiissssiiss", $feedbackId, $schoolClassId, $schoolDivId,
                            $feedbackStudentListId, $teacherId, $schoolId, $subjectId, $feedbackRoom, $title, $description, $lastMessage, $totalMessageCount,
                            $isClosed, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                        if ($stmt->execute()) {
                            $feedbackDoubtChatId = mysqli_insert_id($this->con);
                            $stmt->close();

                            $this->createFeedbackChatUser($feedbackDoubtChatId, $isCreator, $userPrimeId, $userAccountId, $userSubAccountType);

                            $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType);

                            $stmt = $this->con->prepare("UPDATE feedback_doubt_chat SET created_by_feedback_chat_user_id = ?,date_modified = ? 
                        WHERE feedback_doubt_chat.feedback_doubt_chat_id = ?;");
                            $dateModified = getServerTimeComplete();
                            $stmt->bind_param("isi", $feedbackChatUserId, $dateModified, $feedbackDoubtChatId);
                            $stmt->execute();
                            $stmt->close();

                            $message = "Title - " . $title . " Description - " . $description;
                            $messageType = "text";

                            $this->createFeedbackChatMessage($feedbackDoubtChatId, $feedbackChatUserId, $message, $messageType);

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
                break;

            default: {
                /* Do nothing */
            }
                return false;
        }
    }

    public function receiveDoubtsFeedback($feedbackId, $userPrimeId,
                                          $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $feedback = new feedback();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            $feedbackIsExpired = $feedback->getIsExpiredFromFeedbackId($feedbackId);
            $feedbackExpiryDate = $feedback->getExpiryDateFromFeedbackId($feedbackId);
            $feedbackHasDoubts = $this->feedbackHasDoubtsFromFeedbackId($feedbackId);
            if ($feedbackHasDoubts) {
                $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
            } else {
                $numberOfDoubts = 0;
            }

            $feedbackHasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
            if ($feedbackHasActiveDoubts) {
                $numberOfActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
            } else {
                $numberOfActiveDoubts = 0;
            }

            $isCreator = 0;
            $isMute = 0;
            $feedbackChatUserId = 0;

            /* Setting progress bar header */
            if ($feedbackIsExpired > 0) {
                $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                $validYesVotes = $this->getValidYesFromFeedbackId($feedbackId);

                if ($maxValidVotes > 0 && $validYesVotes > 0) {
                    $evaluation = ($validYesVotes / $maxValidVotes) * 100;
                    $evaluation = round($evaluation);
                } else {
                    $evaluation = 0;
                }

                $startTimeMilli = 0;
                $feedbackExpiryDateTag = getTimeAgo($feedbackExpiryDate);
            } else {
                $totalVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                $totalYesVotes = $this->getTotalYesFromFeedbackId($feedbackId);

                if ($totalVotes > 0 && $totalYesVotes > 0) {
                    $evaluation = ($totalYesVotes / $totalVotes) * 100;
                    $evaluation = round($evaluation);
                } else {
                    $evaluation = 0;
                }

                $timeRightNow = getServerTimeComplete();
                $rightNow = strtotime($timeRightNow);
                $startTime = strtotime($feedbackExpiryDate);

                $startTimeMilli = $startTime - $rightNow;
                $startTimeMilli = $startTimeMilli * 1000;

                $feedbackExpiryDateTag = getInTime($feedbackExpiryDate);
            }

            $queryListOfTeacherDoubtsFeedback = "select feedback_doubt_chat_id, created_by_feedback_chat_user_id,
            date_created, title, description, room, last_message, is_closed,closed_by_feedback_chat_user_id 
            from feedback_doubt_chat where teacher_id = $userAccountId 
            and feedback_id = $feedbackId order by date_created desc;";
            $resultListOfTeacherDoubtsFeedback = mysqli_query($this->con, $queryListOfTeacherDoubtsFeedback);
            $responseListOfTeacherDoubtsFeedback = array();

            while ($row = mysqli_fetch_array($resultListOfTeacherDoubtsFeedback)) {
                $feedbackDoubtChatId = $row['feedback_doubt_chat_id'];
                $createdByFeedbackChatUserId = $row['created_by_feedback_chat_user_id'];
                $closedByFeedbackChatUserId = $row['closed_by_feedback_chat_user_id'];

                $dateCreated = $row['date_created'];
                $title = $row['title'];
                $description = $row['description'];
                $room = $row['room'];
                $lastMessage = $row['last_message'];
                $isClosed = $row['is_closed'];

                if ($isClosed > 0) {
                    $closedByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($closedByFeedbackChatUserId);
                    $closedByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($closedByFeedbackChatUserId);
                    $closedByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($closedByFeedbackChatUserId);
                    $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId,
                        $closedByUserSubAccountType);
                } else {
                    $closedByUserName = "";
                }

                if (strcasecmp($userAccountType, 'teacher') == 0) {
                    /* created feedback chat user */
                    if ($this->userExistsFeedbackChat($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType)) {
                        $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $userPrimeId,
                            $userAccountId, $userSubAccountType);
                        $isMute = $feedback->getMuteByUserFromFeedbackChatUserId($feedbackChatUserId);
                    } else {
                        $this->createFeedbackChatUser($feedbackDoubtChatId, $isCreator, $userPrimeId, $userAccountId, $userSubAccountType);
                        $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $userPrimeId,
                            $userAccountId, $userSubAccountType);

                    }

                    $messageReadCount = $this->getMessageReadCountFromFeedbackChatUserId($feedbackChatUserId);
                } else {
                    /* dont created feedback chat user */
                    $messageReadCount = 0;
                }

                $totalMessageCount = $this->getTotalMessageCountFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $unreadMessageCount = $totalMessageCount - $messageReadCount;
                if ($unreadMessageCount < 0) {
                    $unreadMessageCount = 0;
                }

                $createdByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserHasPic = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                if ($createdByUserHasPic > 0) {
                    $createdByUserPic = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                } else {
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $createdByUserPic = "";
                }
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                $createdByUserOnline = $user->getUserOnlineFromUserId($createdByUserId);
                if ($createdByUserOnline > 0) {
                    $createdByUserLastSeen = "Online";
                } else {
                    $createdByUserLastSeen = $user->getUserLastSeen($createdByUserId);
                }

                $dateCreated = getTimeAgo($dateCreated);

                array_push($responseListOfTeacherDoubtsFeedback, array(
                    '1' => $feedbackDoubtChatId,
                    '2' => $title,
                    '3' => $description,
                    '4' => $room,
                    '5' => $lastMessage,
                    '6' => $isClosed,
                    '7' => $closedByUserName,
                    '8' => $isMute,
                    '9' => $unreadMessageCount,
                    'a' => $feedbackChatUserId,
                    'b' => $createdByUserPrimeId,
                    'c' => $createdByUserAccountId,
                    'd' => $createdByUserSubAccountType,
                    'e' => $createdByUserHasPic,
                    'f' => $createdByUserPic,
                    'g' => $createdByUserName,
                    'h' => $createdByUserAbb,
                    'i' => $createdByUserLastSeen,
                    'j' => $createdByUserOnline,
                    'k' => $dateCreated
                ));
            }

            $response = array('1' => $responseListOfTeacherDoubtsFeedback,
                '2' => $evaluation,
                '3' => $numberOfDoubts,
                '4' => $numberOfActiveDoubts,
                '5' => $feedbackIsExpired,
                '6' => $feedbackExpiryDateTag,
                '7' => $startTimeMilli
            );

            return $response;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }

    }

    public function evaluateTeacherFeedback($userAccountId,$schoolId)
    {
        try {
            $class = new classes();
            $subject = new subject();
            $division = new division();
            $feedback = new feedback();

            $responseListOfTeacherEvaluations = array();

            /* Overall */
            $evaluation = 0;
            $queryListOfTeacherOverall = "select evaluation from feedback_evaluated where teacher_id = $userAccountId;";
            $resultListOfTeacherOverall = mysqli_query($this->con, $queryListOfTeacherOverall);

            while ($row = mysqli_fetch_array($resultListOfTeacherOverall)) {
                $evaluation = ($evaluation + $row['evaluation']) / 2;
            }

            $totalNumberOfLectures = $feedback->getTotalNumberOfLecturesFromTeacherId($userAccountId);
            $totalYesLectures = $feedback->getTotalNumberOfYesLecturesFromTeacherId($userAccountId);

            $totalNumberOfActiveDoubts = $feedback->getTotalNumberOfActiveDoubtsFromTeacherId($userAccountId);
            $totalNumberOfDoubts = $feedback->getTotalNumberOfDoubtsFromTeacherId($userAccountId);

            $schoolAverage = $feedback->getAverageSchoolFeedbackFromSchoolId($schoolId);
            $schoolHighest = $feedback->getHighestSchoolFeedbackFromSchoolId($schoolId);
            $schoolLowest = $feedback->getLowestSchoolFeedbackFromSchoolId($schoolId);

            array_push($responseListOfTeacherEvaluations, array(
                '1' => round($evaluation),
                '2' => $totalNumberOfLectures,
                '3' => $totalYesLectures,
                '4' => $totalNumberOfActiveDoubts,
                '5' => $totalNumberOfDoubts,
                '6' => "overall",

                'c' => $schoolAverage,
                'd' => $schoolHighest,
                'e' => $schoolLowest
            ));

            /*Subjects*/
            $isDeleted = 0;
            $queryListOfTeacherSubjects = "select subject_id from subject_teachers 
            where teacher_id = $userAccountId and is_deleted = $isDeleted;";
            $resultListOfTeacherSubjects = mysqli_query($this->con, $queryListOfTeacherSubjects);
            while ($row = mysqli_fetch_array($resultListOfTeacherSubjects)) {
                $subjectId = $row['subject_id'];
                $subjectEvaluation = $feedback->getTotalSubjectEvaluationFromSubjectIdAndTeacherId($subjectId, $userAccountId);

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if($subjectHasImage > 0){
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = "";
                }else{
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectImageLink = "";
                }

                $totalNumberOfLectures = $feedback->getTotalNumberOfLecturesFromTeacherIdAndSubjectId($userAccountId,$subjectId);
                $totalYesLectures = $feedback->getTotalNumberOfYesLecturesFromTeacherIdAndSubjectId($userAccountId,$subjectId);

                $totalNumberOfActiveDoubts = $feedback->getTotalNumberOfActiveDoubtsFromTeacherIdAndSubjectId($userAccountId,$subjectId);
                $totalNumberOfDoubts = $feedback->getTotalNumberOfDoubtsFromTeacherIdAndSubjectId($userAccountId,$subjectId);

                $schoolSubjectAverage = $feedback->getAverageSchoolFeedbackFromSchoolIdAndSubjectId($schoolId,$subjectId);
                $schoolSubjectHighest = $feedback->getHighestSchoolFeedbackFromSchoolIdAndSubjectId($schoolId,$subjectId);
                $schoolSubjectLowest = $feedback->getLowestSchoolFeedbackFromSchoolIdAndSubjectId($schoolId,$subjectId);

                array_push($responseListOfTeacherEvaluations, array(
                    '1' => round($subjectEvaluation),
                    '2' => $totalNumberOfLectures,
                    '3' => $totalYesLectures,
                    '4' => $totalNumberOfActiveDoubts,
                    '5' => $totalNumberOfDoubts,
                    '6' => "subjects",
                    '7' => $subjectTitle,
                    '8' => $subjectHasImage,
                    '9' => $subjectImageLink,
                    'a' => $subjectAbb,

                    'c' => $schoolSubjectAverage,
                    'd' => $schoolSubjectHighest,
                    'e' => $schoolSubjectLowest
                    ));
            }

            /*Class*/
            $isDeleted = 0;
            $queryListOfTeacherSchoolClass = "select school_class_id from school_class_teachers 
            where teacher_id = $userAccountId and is_deleted = $isDeleted;";
            $resultListOfTeacherSchoolClass = mysqli_query($this->con, $queryListOfTeacherSchoolClass);
            while ($row = mysqli_fetch_array($resultListOfTeacherSchoolClass)) {
                $schoolClassId = $row['school_class_id'];
                $schoolClassEvaluation = $feedback->getTotalSchoolClassEvaluationFromSchoolClassIdAndTeacherId($schoolClassId, $userAccountId);

                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);
                $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
                if($schoolClassHasImage > 0){
                    $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);
                    $schoolClassAbb = "";
                }else{
                    $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
                    $schoolClassImageLink = "";
                }

                $totalNumberOfLectures = $feedback->getTotalNumberOfLecturesFromTeacherIdAndSchoolClassId($userAccountId,$schoolClassId);
                $totalYesLectures = $feedback->getTotalNumberOfYesLecturesFromTeacherIdAndSchoolClassId($userAccountId,$schoolClassId);

                $totalNumberOfActiveDoubts = $feedback->getTotalNumberOfActiveDoubtsFromTeacherIdAndSchoolClassId($userAccountId,$schoolClassId);
                $totalNumberOfDoubts = $feedback->getTotalNumberOfDoubtsFromTeacherIdAndSchoolClassId($userAccountId,$schoolClassId);

                $schoolClassAverage = $feedback->getAverageSchoolFeedbackFromSchoolIdAndSchoolClassId($schoolId,$schoolClassId);
                $schoolClassHighest = $feedback->getHighestSchoolFeedbackFromSchoolIdAndSchoolClassId($schoolId,$schoolClassId);
                $schoolClassLowest = $feedback->getLowestSchoolFeedbackFromSchoolIdAndSchoolClassId($schoolId,$schoolClassId);

                array_push($responseListOfTeacherEvaluations, array(
                    '1' => round($schoolClassEvaluation),
                    '2' => $totalNumberOfLectures,
                    '3' => $totalYesLectures,
                    '4' => $totalNumberOfActiveDoubts,
                    '5' => $totalNumberOfDoubts,
                    '6' => "class",
                    '7' => $schoolClassName,
                    '8' => $schoolClassHasImage,
                    '9' => $schoolClassImageLink,
                    'a' => $schoolClassAbb,

                    'c' => $schoolClassAverage,
                    'd' => $schoolClassHighest,
                    'e' => $schoolClassLowest
                ));
            }

            /* Division */
            $isDeleted = 0;
            $queryListOfTeacherSchoolDiv = "select school_div_id, subject_id from school_div_teachers where teacher_id = $userAccountId 
            and is_deleted = $isDeleted;";
            $resultListOfTeacherSchoolDiv = mysqli_query($this->con, $queryListOfTeacherSchoolDiv);
            while ($row = mysqli_fetch_array($resultListOfTeacherSchoolDiv)) {
                $schoolDivId = $row['school_div_id'];
                $subjectId = $row['subject_id'];

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivEvaluation = $feedback->getTotalSchoolDivEvaluationFromSchoolDivIdAndTeacherId($schoolDivId, $userAccountId);

                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if($schoolDivHasImage > 0){
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $schoolDivAbb = "";
                }else{
                    $schoolDivImageLink = "";
                    $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                }

                $totalNumberOfLectures = $feedback->getTotalNumberOfLecturesFromTeacherIdAndSchoolDivId($userAccountId,$schoolDivId);
                $totalYesLectures = $feedback->getTotalNumberOfYesLecturesFromTeacherIdAndSchoolDivId($userAccountId,$schoolDivId);

                $totalNumberOfActiveDoubts = $feedback->getTotalNumberOfActiveDoubtsFromTeacherIdAndSchoolDivId($userAccountId,$schoolDivId);
                $totalNumberOfDoubts = $feedback->getTotalNumberOfDoubtsFromTeacherIdAndSchoolDivId($userAccountId,$schoolDivId);

                $schoolDivisionAverage = $feedback->getAverageSchoolFeedbackFromSchoolIdAndSchoolDivId($schoolId,$schoolDivId);
                $schoolDivisionHighest = $feedback->getHighestSchoolFeedbackFromSchoolIdAndSchoolDivId($schoolId,$schoolDivId);
                $schoolDivisionLowest = $feedback->getLowestSchoolFeedbackFromSchoolIdAndSchoolDivId($schoolId,$schoolDivId);

                array_push($responseListOfTeacherEvaluations, array(
                    '1' => round($schoolDivEvaluation),
                    '2' => $totalNumberOfLectures,
                    '3' => $totalYesLectures,
                    '4' => $totalNumberOfActiveDoubts,
                    '5' => $totalNumberOfDoubts,
                    '6' => "division",
                    '7' => $schoolDivName,
                    '8' => $schoolDivHasImage,
                    '9' => $schoolDivImageLink,
                    'a' => $schoolDivAbb,
                    'b' => $subjectTitle,

                    'c' => $schoolDivisionAverage,
                    'd' => $schoolDivisionHighest,
                    'e' => $schoolDivisionLowest
                ));
            }

            if (isset($responseListOfTeacherEvaluations)
            ) {
                return $responseListOfTeacherEvaluations;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function evaluateSubjectFeedback($subjectId, $schoolId)
    {
        try {
            $teacher = new teacher();
            $class = new classes();
            $subject = new subject();
            $chapter = new chapter();
            $session = new session();
            $division = new division();

            $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
            $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
            $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

            /* Overall */
            $queryListOfSubjectOverall = "select * from feedback_evaluated where subject_id = $subjectId and school_id = $schoolId;";
            $resultListOfSubjectOverall = mysqli_query($this->con, $queryListOfSubjectOverall);
            $responseListOfSubjectOverall = array();
            $evaluation = 0;
            while ($row = mysqli_fetch_array($resultListOfSubjectOverall)) {
                $evaluation = ($evaluation + $row['evaluation']) / 2;
            }

            array_push($responseListOfSubjectOverall, array(
                'feedback_evaluate_overall_id' => 1,
                'feedback_evaluate_overall_title' => $subjectTitle,
                'feedback_evaluate_overall_max' => 100,
                'feedback_evaluate_overall_number' => round($evaluation),
                'feedback_evaluate_overall_has_image' => $subjectHasImage,
                'feedback_evaluate_overall_image_link' => $subjectImageLink,
                'feedback_evaluate_overall_abb' => $subjectAbb,
                'feedback_evaluate_header_type' => "Overall"));

            /* Teacher */
            $queryListOfSubjectTeachers = "select * from feedback_evaluated where subject_id = $subjectId and school_id = $schoolId;";
            $resultListOfSubjectTeachers = mysqli_query($this->con, $queryListOfSubjectTeachers);
            $responseListOfSubjectTeachers = array();
            while ($row = mysqli_fetch_array($resultListOfSubjectTeachers)) {
                $teacherId = $row['teacher_id'];
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                $evaluation = $row['evaluation'];

                array_push($responseListOfSubjectTeacher, array(
                    'feedback_evaluate_teacher_id' => $teacherUserPrimeId,
                    'feedback_evaluate_teacher_title' => $teacherName,
                    'feedback_evaluate_teacher_max' => 100,
                    'feedback_evaluate_teacher_number' => round($evaluation),
                    'feedback_evaluate_teacher_has_image' => $teacherHasImage,
                    'feedback_evaluate_teacher_image_link' => $teacherImageLink,
                    'feedback_evaluate_teacher_abb' => $teacherAbb,
                    'feedback_evaluate_teacher_type' => "Teacher"));
            }

            /* Class */
            $courseYearId = $subject->getCourseYearIdFromSubjectId($subjectId);
            $schoolClassId = $class->getSchoolClassIdFromCourseYearId($courseYearId);
            $queryListOfSubjectSchoolClass = "select * from feedback_evaluated where subject_id = $subjectId and school_id = $schoolId and school_class_id= $schoolClassId;";
            $resultListOfSubjectSchoolClass = mysqli_query($this->con, $queryListOfSubjectSchoolClass);
            $responseListOfSubjectSchoolClass = array();
            $evaluation = 0;
            while ($row = mysqli_fetch_array($resultListOfSubjectSchoolClass)) {
                $evaluation = ($evaluation + $row['evaluation']) / 2;
            }

            $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
            $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);
            $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
            $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);

            array_push($responseListOfSubjectSchoolClass, array(
                'feedback_evaluate_school_class_id' => $schoolClassId,
                'feedback_evaluate_school_class_title' => $schoolClassName,
                'feedback_evaluate_school_class_max' => 100,
                'feedback_evaluate_school_class_number' => round($evaluation),
                'feedback_evaluate_school_class_has_image' => $schoolClassHasImage,
                'feedback_evaluate_school_class_image_link' => $schoolClassImageLink,
                'feedback_evaluate_school_class_abb' => $schoolClassAbb,
                'feedback_evaluate_header_type' => "Class"));

            /* Division */
            $isDeleted = 0;
            $queryListOfSubjectSchoolDiv = "select * from school_div_teachers where subject_id = $subjectId and is_deleted= $isDeleted;";
            $resultListOfSubjectSchoolDiv = mysqli_query($this->con, $queryListOfSubjectSchoolDiv);
            $responseListOfSubjectSchoolDiv = array();
            while ($row = mysqli_fetch_array($resultListOfSubjectSchoolDiv)) {
                $schoolDivId = $row['school_div_id'];
                $teacherId = $row['teacher_id'];
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $schoolDivEvaluation = $this->getTotalSchoolDivEvaluationFromSchoolDivIdAndTeacherId($schoolDivId, $teacherId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);

                array_push($responseListOfSubjectSchoolDiv, array(
                    'feedback_evaluate_school_div_id' => $schoolDivId,
                    'feedback_evaluate_school_div_title' => $schoolDivName,
                    'feedback_evaluate_feedback_sub_title' => $teacherName,
                    'feedback_evaluate_school_div_max' => 100,
                    'feedback_evaluate_school_div_number' => round($schoolDivEvaluation),
                    'feedback_evaluate_school_div_has_image' => $schoolDivHasImage,
                    'feedback_evaluate_school_div_image_link' => $schoolDivImageLink,
                    'feedback_evaluate_school_div_abb' => $schoolDivAbb,
                    'feedback_evaluate_header_type' => "Division"
                ));
            }

            /* Pending */
            $isDeleted = 0;
            $isLive = 1;
            $isExpired = 0;
            $queryListOfSubjectPending = "select * from feedback where subject_id = $subjectId and is_deleted= $isDeleted and school_id= $schoolId
            and is_live= $isLive and is_expired= $isExpired order by start_date desc;";
            $resultListOfSubjectPending = mysqli_query($this->con, $queryListOfSubjectPending);
            $responseListOfSubjectPending = array();
            while ($row = mysqli_fetch_array($resultListOfSubjectPending)) {
                $feedbackId = $row['feedback_id'];
                $teacherId = $row['teacher_id'];
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $sessionId = $row['session_id'];
                $chapterId = $session->getChapterIdFromSessionId($sessionId);
                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                $schoolClassId = $row['school_class_id'];
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);
                $schoolDivId = $row['school_div_id'];
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $expiringIn = getTimeAgo($row['expiry_date']);

                array_push($responseListOfSubjectPending, array(
                    'feedback_evaluate_feedback_id' => $feedbackId,
                    'feedback_evaluate_feedback_title' => $teacherName . " : " . $chapterPosition . " - " . $chapterTitle, /*Teacher name + chapter position + chapter name*/
                    'feedback_evaluate_feedback_sub_title' => $schoolDivName . " " . $schoolClassName, /*Division name + class name*/
                    'feedback_evaluate_feedback_max' => $this->getTotalVotesFromFeedbackId($feedbackId),
                    'feedback_evaluate_feedback_number' => $this->getTotalYesFromFeedbackId($feedbackId),
                    'feedback_evaluate_feedback_has_image' => $schoolDivHasImage,
                    'feedback_evaluate_feedback_image_link' => $schoolDivImageLink,
                    'feedback_evaluate_feedback_abb' => $schoolDivAbb,
                    'feedback_evaluate_feedback_expiring_in' => $expiringIn,
                    'feedback_evaluate_header_type' => "Pending"
                ));
            }

            /* Received */
            $isDeleted = 0;
            $isExpired = 1;
            $queryListOfSubjectReceived = "select * from feedback where subject_id = $subjectId and is_deleted= $isDeleted and school_id = $schoolId
            and is_expired= $isExpired order by expiry_date desc limit 50;";
            $resultListOfSubjectReceived = mysqli_query($this->con, $queryListOfSubjectReceived);
            $responseListOfSubjectReceived = array();
            while ($row = mysqli_fetch_array($resultListOfSubjectReceived)) {
                $feedbackId = $row['feedback_id'];
                $teacherId = $row['teacher_id'];
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $sessionId = $row['session_id'];
                $chapterId = $session->getChapterIdFromSessionId($sessionId);
                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                $schoolClassId = $row['school_class_id'];
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);
                $schoolDivId = $row['school_div_id'];
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $expiringSince = getTimeAgo($row['expiry_date']);

                array_push($responseListOfSubjectReceived, array(
                    'feedback_evaluate_feedback_id' => $feedbackId,
                    'feedback_evaluate_feedback_title' => $teacherName . " : " . $chapterPosition . " - " . $chapterTitle, /*Teacher name + chapter position + chapter name*/
                    'feedback_evaluate_feedback_sub_title' => $schoolDivName . " " . $schoolClassName, /*Division name + class name*/
                    'feedback_evaluate_feedback_max' => $this->getTotalVotesFromFeedbackId($feedbackId),
                    'feedback_evaluate_feedback_number' => $this->getTotalYesFromFeedbackId($feedbackId),
                    'feedback_evaluate_feedback_has_image' => $schoolDivHasImage,
                    'feedback_evaluate_feedback_image_link' => $schoolDivImageLink,
                    'feedback_evaluate_feedback_abb' => $schoolDivAbb,
                    'feedback_evaluate_feedback_expired_since' => $expiringSince,
                    'feedback_evaluate_header_type' => "Received"
                ));
            }

            if (isset($responseListOfSubjectOverall) &&
                isset($responseListOfSubjectTeachers) &&
                isset($responseListOfSubjectSchoolClass) &&
                isset($responseListOfSubjectSchoolDiv) &&
                isset($responseListOfSubjectPending) &&
                isset($responseListOfSubjectReceived)
            ) {
                $json = array('evaluate_feedback_subject_overall' => $responseListOfSubjectOverall,
                    'evaluate_feedback_subject_teachers' => $responseListOfSubjectTeachers,
                    'evaluate_feedback_subject_school_class' => $responseListOfSubjectSchoolClass,
                    'evaluate_feedback_subject_school_division' => $responseListOfSubjectSchoolDiv,
                    'evaluate_feedback_subject_pending' => $responseListOfSubjectPending,
                    'evaluate_feedback_subject_received' => $responseListOfSubjectReceived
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

    public function evaluateSchoolClassFeedback($schoolClassId)
    {
        try {
            $session = new session();
            $chapter = new chapter();
            $teacher = new teacher();
            $class = new classes();
            $subject = new subject();
            $division = new division();

            $schoolClassAbb = $class->getClassAbbFromSchoolClassId($schoolClassId);
            $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);
            $schoolClassHasImage = $class->getClassHasImageFromSchoolClassId($schoolClassId);
            $schoolClassImageLink = $class->getClassImageLinkFromSchoolClassId($schoolClassId);

            /* Overall */
            $queryListOfSchoolClassOverall = "select evaluation from feedback_evaluated where school_class_id = $schoolClassId;";
            $resultListOfSchoolClassOverall = mysqli_query($this->con, $queryListOfSchoolClassOverall);
            $responseListOfSchoolClassOverall = array();
            $evaluation = 0;
            while ($row = mysqli_fetch_array($resultListOfSchoolClassOverall)) {
                $evaluation = ($evaluation + $row['evaluation']) / 2;
            }

            array_push($responseListOfSchoolClassOverall, array(
                'feedback_evaluate_overall_id' => 1,
                'feedback_evaluate_overall_title' => $schoolClassName,
                'feedback_evaluate_overall_max' => 100,
                'feedback_evaluate_overall_number' => round($evaluation),
                'feedback_evaluate_overall_has_image' => $schoolClassHasImage,
                'feedback_evaluate_overall_image_link' => $schoolClassImageLink,
                'feedback_evaluate_overall_abb' => $schoolClassAbb,
                'feedback_evaluate_header_type' => "Overall"));

            /* Subjects */
            $isDeleted = 0;
            $courseYearId = $class->getCourseYearIdFromClassId($schoolClassId);
            $queryListOfSchoolClassSubjects = "select * from subjects where course_year_id = $courseYearId and is_deleted =$isDeleted;";
            $resultListOfSchoolClassSubjects = mysqli_query($this->con, $queryListOfSchoolClassSubjects);
            $responseListOfSchoolClassSubjects = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolClassSubjects)) {
                $subjectId = $row['subject_id'];
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $evaluation = 0;
                $queryListOfSubjectEvaluations = "select * from feedback_evaluated where subject_id = $subjectId and school_class_id = $schoolClassId;";
                $resultListOfSubjectEvaluations = mysqli_query($this->con, $queryListOfSubjectEvaluations);
                while ($row = mysqli_fetch_array($resultListOfSubjectEvaluations)) {
                    $evaluation = ($evaluation + $row['evaluation']) / 2;
                }

                array_push($responseListOfSchoolClassSubjects, array(
                    'feedback_evaluate_subject_id' => $subjectId,
                    'feedback_evaluate_subject_title' => $subjectTitle,
                    'feedback_evaluate_subject_max' => 100,
                    'feedback_evaluate_subject_number' => $evaluation,
                    'feedback_evaluate_subject_has_image' => $subjectHasImage,
                    'feedback_evaluate_subject_image_link' => $subjectImageLink,
                    'feedback_evaluate_subject_abb' => $subjectAbb,
                    'feedback_evaluate_header_type' => "Subjects"));
            }

            /* Teachers */
            $isDeleted = 0;
            $queryListOfSchoolClassTeachers = "select * from school_class_teachers where school_class_id = $schoolClassId and is_deleted =$isDeleted;";
            $resultListOfSchoolClassTeachers = mysqli_query($this->con, $queryListOfSchoolClassTeachers);
            $responseListOfSchoolClassTeachers = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolClassTeachers)) {
                $teacherId = $row['teacher_id'];
                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                $evaluation = 0;
                $queryListOfTeacherEvaluations = "select * from feedback_evaluated where teacher_id = $teacherId and school_class_id = $schoolClassId;";
                $resultListOfTeacherEvaluations = mysqli_query($this->con, $queryListOfTeacherEvaluations);
                while ($row = mysqli_fetch_array($resultListOfTeacherEvaluations)) {
                    $evaluation = ($evaluation + $row['evaluation']) / 2;
                }

                array_push($responseListOfSchoolClassTeachers, array(
                    'feedback_evaluate_teacher_id' => $teacherId,
                    'feedback_evaluate_teacher_user_prime_id' => $teacherUserPrimeId,
                    'feedback_evaluate_teacher_user_sub_account_type' => $teacherUserSubAccountType,
                    'feedback_evaluate_teacher_title' => $teacherName,
                    'feedback_evaluate_teacher_max' => 100,
                    'feedback_evaluate_teacher_number' => $evaluation,
                    'feedback_evaluate_teacher_has_image' => $teacherHasImage,
                    'feedback_evaluate_teacher_image_link' => $teacherImageLink,
                    'feedback_evaluate_teacher_abb' => $teacherAbb,
                    'feedback_evaluate_header_type' => "Teachers"));
            }

            /* School Division */
            $isDeleted = 0;
            $queryListOfSchoolClassSchoolDivision = "select * from school_div where school_class_id = $schoolClassId and is_deleted =$isDeleted;";
            $resultListOfSchoolClassSchoolDivision = mysqli_query($this->con, $queryListOfSchoolClassSchoolDivision);
            $responseListOfSchoolClassSchoolDivision = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolClassSchoolDivision)) {
                $schoolDivId = $row['school_div_id'];
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $evaluation = 0;
                $queryListOfSchoolDivisionEvaluations = "select * from feedback_evaluated where school_div_id = $schoolDivId and school_class_id = $schoolClassId;";
                $resultListOfSchoolDivisionEvaluations = mysqli_query($this->con, $queryListOfSchoolDivisionEvaluations);
                while ($row = mysqli_fetch_array($resultListOfSchoolDivisionEvaluations)) {
                    $evaluation = ($evaluation + $row['evaluation']) / 2;
                }

                array_push($responseListOfSchoolClassSchoolDivision, array(
                    'feedback_evaluate_school_div_id' => $schoolDivId,
                    'feedback_evaluate_school_div_name' => $schoolDivName,
                    'feedback_evaluate_school_div_max' => 100,
                    'feedback_evaluate_school_div_number' => $evaluation,
                    'feedback_evaluate_school_div_has_image' => $schoolDivHasImage,
                    'feedback_evaluate_school_div_image_link' => $schoolDivImageLink,
                    'feedback_evaluate_school_div_abb' => $schoolDivAbb,
                    'feedback_evaluate_header_type' => "SchoolDivision"));
            }

            /* Pending */
            $isDeleted = 0;
            $isLive = 1;
            $isExpired = 0;
            $queryListOfSchoolClassPending = "select * from feedback where school_class_id = $schoolClassId and is_deleted= $isDeleted
            and is_live= $isLive and is_expired= $isExpired order by start_date desc;";
            $resultListOfSchoolClassPending = mysqli_query($this->con, $queryListOfSchoolClassPending);
            $responseListOfSchoolClassPending = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolClassPending)) {
                $feedbackId = $row['feedback_id'];
                $teacherId = $row['teacher_id'];
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $sessionId = $row['session_id'];
                $chapterId = $session->getChapterIdFromSessionId($sessionId);
                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                $schoolClassId = $row['school_class_id'];
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);
                $schoolDivId = $row['school_div_id'];
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $expiringIn = getTimeAgo($row['expiry_date']);

                array_push($responseListOfSchoolClassPending, array(
                    'feedback_evaluate_feedback_id' => $feedbackId,
                    'feedback_evaluate_feedback_title' => $teacherName . " : " . $chapterPosition . " - " . $chapterTitle, /*Teacher name + chapter position + chapter name*/
                    'feedback_evaluate_feedback_sub_title' => $schoolDivName . " " . $schoolClassName, /*Division name + class name*/
                    'feedback_evaluate_feedback_max' => $this->getTotalVotesFromFeedbackId($feedbackId),
                    'feedback_evaluate_feedback_number' => $this->getTotalYesFromFeedbackId($feedbackId),
                    'feedback_evaluate_feedback_has_image' => $schoolDivHasImage,
                    'feedback_evaluate_feedback_image_link' => $schoolDivImageLink,
                    'feedback_evaluate_feedback_abb' => $schoolDivAbb,
                    'feedback_evaluate_feedback_expiring_in' => $expiringIn,
                    'feedback_evaluate_header_type' => "Pending"
                ));
            }

            /* Received */
            $isDeleted = 0;
            $isExpired = 1;
            $queryListOfSchoolClassReceived = "select * from feedback where school_class_id = $schoolClassId and is_deleted= $isDeleted
            and is_expired= $isExpired order by expiry_date desc limit 50;";
            $resultListOfSchoolClassReceived = mysqli_query($this->con, $queryListOfSchoolClassReceived);
            $responseListOfSchoolClassReceived = array();
            while ($row = mysqli_fetch_array($resultListOfSchoolClassReceived)) {
                $feedbackId = $row['feedback_id'];
                $teacherId = $row['teacher_id'];
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $sessionId = $row['session_id'];
                $chapterId = $session->getChapterIdFromSessionId($sessionId);
                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                $schoolClassId = $row['school_class_id'];
                $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);
                $schoolDivId = $row['school_div_id'];
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $expiringSince = getTimeAgo($row['expiry_date']);

                array_push($responseListOfSchoolClassReceived, array(
                    'feedback_evaluate_feedback_id' => $feedbackId,
                    'feedback_evaluate_feedback_title' => $teacherName . " : " . $chapterPosition . " - " . $chapterTitle, /*Teacher name + chapter position + chapter name*/
                    'feedback_evaluate_feedback_sub_title' => $schoolDivName . " " . $schoolClassName, /*Division name + class name*/
                    'feedback_evaluate_feedback_max' => $this->getTotalVotesFromFeedbackId($feedbackId),
                    'feedback_evaluate_feedback_number' => $this->getTotalYesFromFeedbackId($feedbackId),
                    'feedback_evaluate_feedback_has_image' => $schoolDivHasImage,
                    'feedback_evaluate_feedback_image_link' => $schoolDivImageLink,
                    'feedback_evaluate_feedback_abb' => $schoolDivAbb,
                    'feedback_evaluate_feedback_expired_since' => $expiringSince,
                    'feedback_evaluate_header_type' => "Received"
                ));
            }

            if (isset($responseListOfSchoolClassOverall) &&
                isset($responseListOfSchoolClassTeachers) &&
                isset($responseListOfSchoolClassSubjects) &&
                isset($responseListOfSchoolClassSchoolDivision) &&
                isset($responseListOfSchoolClassPending) &&
                isset($responseListOfSchoolClassReceived)
            ) {
                $json = array('evaluate_feedback_school_class_overall' => $responseListOfSchoolClassOverall,
                    'evaluate_feedback_school_class_teachers' => $responseListOfSchoolClassTeachers,
                    'evaluate_feedback_school_class_subjects' => $responseListOfSchoolClassSubjects,
                    'evaluate_feedback_school_class_school_division' => $responseListOfSchoolClassSchoolDivision,
                    'evaluate_feedback_school_class_pending' => $responseListOfSchoolClassPending,
                    'evaluate_feedback_school_class_received' => $responseListOfSchoolClassReceived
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

    public function evaluateSchoolDivFeedback($schoolDivId)
    {
        try {
            $session = new session();
            $chapter = new chapter();
            $teacher = new teacher();
            $class = new classes();
            $subject = new subject();
            $division = new division();

            $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
            $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
            $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
            $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);

            /* Overall */
            {
                $queryListOfSchoolDivOverall = "select * from feedback_evaluated where school_div_id = $schoolDivId;";
                $resultListOfSchoolDivOverall = mysqli_query($this->con, $queryListOfSchoolDivOverall);
                $responseListOfSchoolDivOverall = array();
                $evaluation = 0;
                while ($row = mysqli_fetch_array($resultListOfSchoolDivOverall)) {
                    $evaluation = ($evaluation + $row['evaluation']) / 2;
                }

                array_push($responseListOfSchoolDivOverall, array(
                    'feedback_evaluate_overall_id' => 1,
                    'feedback_evaluate_overall_title' => $schoolDivName,
                    'feedback_evaluate_overall_max' => 100,
                    'feedback_evaluate_overall_number' => round($evaluation),
                    'feedback_evaluate_overall_has_image' => $schoolDivHasImage,
                    'feedback_evaluate_overall_image_link' => $schoolDivImageLink,
                    'feedback_evaluate_overall_abb' => $schoolDivAbb,
                    'feedback_evaluate_header_type' => "Overall"));
            }

            /* Subjects */
            {
                $isDeleted = 0;
                $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
                $courseYearId = $class->getCourseYearIdFromClassId($schoolClassId);
                $queryListOfSchoolDivSubjects = "select * from subjects where course_year_id = $courseYearId and is_deleted =$isDeleted;";
                $resultListOfSchoolDivSubjects = mysqli_query($this->con, $queryListOfSchoolDivSubjects);
                $responseListOfSchoolDivSubjects = array();
                while ($row = mysqli_fetch_array($resultListOfSchoolDivSubjects)) {
                    $subjectId = $row['subject_id'];
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $evaluation = 0;
                    $queryListOfSubjectEvaluations = "select * from feedback_evaluated where subject_id = $subjectId and school_div_id = $schoolDivId;";
                    $resultListOfSubjectEvaluations = mysqli_query($this->con, $queryListOfSubjectEvaluations);
                    while ($row = mysqli_fetch_array($resultListOfSubjectEvaluations)) {
                        $evaluation = ($evaluation + $row['evaluation']) / 2;
                    }

                    array_push($responseListOfSchoolDivSubjects, array(
                        'feedback_evaluate_subject_id' => $subjectId,
                        'feedback_evaluate_subject_title' => $subjectTitle,
                        'feedback_evaluate_subject_max' => 100,
                        'feedback_evaluate_subject_number' => $evaluation,
                        'feedback_evaluate_subject_has_image' => $subjectHasImage,
                        'feedback_evaluate_subject_image_link' => $subjectImageLink,
                        'feedback_evaluate_subject_abb' => $subjectAbb,
                        'feedback_evaluate_header_type' => "Subjects"));
                }
            }

            /* Teachers */
            {
                $isDeleted = 0;
                $queryListOfSchoolDivTeachers = "select * from school_div_teachers where school_div_id = $schoolDivId and is_deleted =$isDeleted;";
                $resultListOfSchoolDivTeachers = mysqli_query($this->con, $queryListOfSchoolDivTeachers);
                $responseListOfSchoolDivTeachers = array();
                while ($row = mysqli_fetch_array($resultListOfSchoolDivTeachers)) {
                    $teacherId = $row['teacher_id'];
                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                    $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                    $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                    $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                    $evaluation = 0;
                    $queryListOfTeacherEvaluations = "select * from feedback_evaluated where teacher_id = $teacherId and school_div_id =$schoolDivId;";
                    $resultListOfTeacherEvaluations = mysqli_query($this->con, $queryListOfTeacherEvaluations);
                    while ($row = mysqli_fetch_array($resultListOfTeacherEvaluations)) {
                        $evaluation = ($evaluation + $row['evaluation']) / 2;
                    }

                    array_push($responseListOfSchoolDivTeachers, array(
                        'feedback_evaluate_teacher_id' => $teacherId,
                        'feedback_evaluate_teacher_user_prime_id' => $teacherUserPrimeId,
                        'feedback_evaluate_teacher_user_sub_account_type' => $teacherUserSubAccountType,
                        'feedback_evaluate_teacher_title' => $teacherName,
                        'feedback_evaluate_teacher_max' => 100,
                        'feedback_evaluate_teacher_number' => $evaluation,
                        'feedback_evaluate_teacher_has_image' => $teacherHasImage,
                        'feedback_evaluate_teacher_image_link' => $teacherImageLink,
                        'feedback_evaluate_teacher_abb' => $teacherAbb,
                        'feedback_evaluate_header_type' => "Teachers"));
                }
            }

            /* Pending */
            {
                $isDeleted = 0;
                $isLive = 1;
                $isExpired = 0;
                $queryListOfSchoolDivPending = "select * from feedback where school_div_id= $schoolDivId and is_deleted= $isDeleted
                and is_live= $isLive and is_expired= $isExpired order by start_date desc;";
                $resultListOfSchoolDivPending = mysqli_query($this->con, $queryListOfSchoolDivPending);
                $responseListOfSchoolDivPending = array();
                while ($row = mysqli_fetch_array($resultListOfSchoolDivPending)) {
                    $feedbackId = $row['feedback_id'];
                    $teacherId = $row['teacher_id'];
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                    $sessionId = $row['session_id'];
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $schoolClassId = $row['school_class_id'];
                    $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);
                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $expiringIn = getTimeAgo($row['expiry_date']);

                    array_push($responseListOfSchoolDivPending, array(
                        'feedback_evaluate_feedback_id' => $feedbackId,
                        'feedback_evaluate_feedback_title' => $teacherName . " : " . $chapterPosition . " - " . $chapterTitle, /*Teacher name + chapter position + chapter name*/
                        'feedback_evaluate_feedback_sub_title' => $schoolDivName . " " . $schoolClassName, /*Division name + class name*/
                        'feedback_evaluate_feedback_max' => $this->getTotalVotesFromFeedbackId($feedbackId),
                        'feedback_evaluate_feedback_number' => $this->getTotalYesFromFeedbackId($feedbackId),
                        'feedback_evaluate_feedback_has_image' => $schoolDivHasImage,
                        'feedback_evaluate_feedback_image_link' => $schoolDivImageLink,
                        'feedback_evaluate_feedback_abb' => $schoolDivAbb,
                        'feedback_evaluate_feedback_expiring_in' => $expiringIn,
                        'feedback_evaluate_header_type' => "Pending"
                    ));
                }
            }

            /* Received */
            {
                $isDeleted = 0;
                $isExpired = 1;
                $queryListOfSchoolDivReceived = "select * from feedback where school_div_id = $schoolDivId and is_deleted= $isDeleted
                and is_expired= $isExpired order by expiry_date desc limit 50;";
                $resultListOfSchoolDivReceived = mysqli_query($this->con, $queryListOfSchoolDivReceived);
                $responseListOfSchoolDivReceived = array();
                while ($row = mysqli_fetch_array($resultListOfSchoolDivReceived)) {
                    $feedbackId = $row['feedback_id'];
                    $teacherId = $row['teacher_id'];
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                    $sessionId = $row['session_id'];
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $schoolClassId = $row['school_class_id'];
                    $schoolClassName = $class->getClassNameFromSchoolClassId($schoolClassId);
                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $expiringSince = getTimeAgo($row['expiry_date']);

                    array_push($responseListOfSchoolDivReceived, array(
                        'feedback_evaluate_feedback_id' => $feedbackId,
                        'feedback_evaluate_feedback_title' => $teacherName . " : " . $chapterPosition . " - " . $chapterTitle, /*Teacher name + chapter position + chapter name*/
                        'feedback_evaluate_feedback_sub_title' => $schoolDivName . " " . $schoolClassName, /*Division name + class name*/
                        'feedback_evaluate_feedback_max' => $this->getTotalVotesFromFeedbackId($feedbackId),
                        'feedback_evaluate_feedback_number' => $this->getTotalYesFromFeedbackId($feedbackId),
                        'feedback_evaluate_feedback_has_image' => $schoolDivHasImage,
                        'feedback_evaluate_feedback_image_link' => $schoolDivImageLink,
                        'feedback_evaluate_feedback_abb' => $schoolDivAbb,
                        'feedback_evaluate_feedback_expired_since' => $expiringSince,
                        'feedback_evaluate_header_type' => "Received"
                    ));
                }
            }

            if (isset($responseListOfSchoolDivOverall) &&
                isset($responseListOfSchoolDivTeachers) &&
                isset($responseListOfSchoolDivSubjects) &&
                isset($responseListOfSchoolDivPending) &&
                isset($responseListOfSchoolDivReceived)
            ) {
                $json = array('evaluate_feedback_school_div_overall' => $responseListOfSchoolDivOverall,
                    'evaluate_feedback_school_div_teachers' => $responseListOfSchoolDivTeachers,
                    'evaluate_feedback_school_div_subjects' => $responseListOfSchoolDivSubjects,
                    'evaluate_feedback_school_div_pending' => $responseListOfSchoolDivPending,
                    'evaluate_feedback_school_div_received' => $responseListOfSchoolDivReceived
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

    public function evaluateStudentFeedback($studentId)
    {
        try {
            $todayDate = getTodayDate();
            $teacher = new teacher();
            $subject = new subject();
            $chapter = new chapter();
            $session = new session();
            $student = new student();
            $feedback = new feedback();

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

            $schoolDivId = $student->getDivIdFromStudentId($studentId);

            $responseListOfStudentOverall = array();
            $responseListOfStudentSubjectTeacher = array();
            $responseListStudentTodaysFeedback = array();
            $responseListStudentPreviousFeedback = array();

            /* Overall */
            {
                $isDeleted = 0;
                $queryListOfStudentOverall = "select vote_charac, feedback_id from feedback_student_list 
                where student_id = $studentId and is_deleted = $isDeleted";
                $resultListOfStudentOverall = mysqli_query($this->con, $queryListOfStudentOverall);
                $total = 0;
                $totalYes = 0;
                $totalFeedbackResult = 0;
                $totalNumberOfDivisionDoubtsAsked = 0;
                $totalNumberOfStudentDoubtsAsked = 0;

                while ($row = mysqli_fetch_array($resultListOfStudentOverall)) {
                    $voteCharac = $row['vote_charac'];
                    $feedbackId = $row['feedback_id'];

                    $maxValid = $feedback->getMaxValidVotesFromFeedbackId($feedbackId);
                    if($maxValid > 0){
                        $voteCharacOutcome = $feedback->getVoteCharacOutcomeFromVoteCharac($voteCharac);
                        $totalYes = $totalYes + $voteCharacOutcome;

                        $validYes = $feedback->getValidYesFromFeedbackId($feedbackId);
                        if($validYes > 0){
                            $feedbackResult = ($validYes/$maxValid)*100;
                            $feedbackResult = round($feedbackResult);
                        }else{
                            $feedbackResult = 0;
                        }

                        $numberOfDivisionDoubtsAsked = $feedback->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                        $totalNumberOfDivisionDoubtsAsked = $totalNumberOfDivisionDoubtsAsked + $numberOfDivisionDoubtsAsked;

                        if ($feedback->userExistsAsCreatorFeedbackDoubtChat($feedbackId, $studentUserPrimeId, $studentId, $studentUserSubAccountType)) {
                            $totalNumberOfStudentDoubtsAsked++;
                        }

                        $totalFeedbackResult = $feedbackResult + $totalFeedbackResult;
                        $total++;
                    }
                }

                if($total > 0){
                    if($totalFeedbackResult > 0){
                        $divisionFeedbackResultAveragePercentage = round($totalFeedbackResult/$total);
                    }else{
                        $divisionFeedbackResultAveragePercentage = 0;
                    }

                    if($totalYes > 0){
                        $studentFeedbackResultPercentage = ($totalYes/$total)*100;
                        $studentFeedbackResultPercentage = round($studentFeedbackResultPercentage);
                    }else{
                        $studentFeedbackResultPercentage = 0;
                    }
                }else{
                    $divisionFeedbackResultAveragePercentage = 0;
                    $studentFeedbackResultPercentage = 0;
                }

                array_push($responseListOfStudentOverall, array(
                    '1' => $total,
                    '2' => $totalYes,
                    '3' => $divisionFeedbackResultAveragePercentage,
                    '4' => $studentFeedbackResultPercentage,
                    '5' => "overall",
                    'e' => $totalNumberOfStudentDoubtsAsked,
                    'f' => $totalNumberOfDivisionDoubtsAsked
                ));
            }

            /* Subject + Teachers */
            {
                $isDeleted = 0;
                $queryListOfStudentSubjectTeacher = "select teacher_id, subject_id from school_div_teachers 
                where school_div_id = $schoolDivId and is_deleted = $isDeleted;";
                $resultListOfStudentSubjectTeacher = mysqli_query($this->con, $queryListOfStudentSubjectTeacher);

                while ($row = mysqli_fetch_array($resultListOfStudentSubjectTeacher)) {
                    $teacherId = $row['teacher_id'];
                    $subjectId = $row['subject_id'];
                    if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                        if ($teacherHasImage > 0) {
                            $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                            $teacherAbb = "";
                        } else {
                            $teacherImageLink = "";
                            $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                        }

                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                        $queryCalculateVoteCharacStudentSubjectTeacher = "select vote_charac, feedback_id from feedback_student_list where 
                        student_id = $studentId and teacher_id = $teacherId and subject_id = $subjectId
                        and is_deleted = $isDeleted";
                        $resultCalculateVoteCharacStudentSubjectTeacher = mysqli_query($this->con, $queryCalculateVoteCharacStudentSubjectTeacher);
                        $total = 0;
                        $totalYes = 0;
                        $totalFeedbackResult = 0;

                        $totalNumberOfDivisionDoubtsAsked = 0;
                        $totalNumberOfStudentDoubtsAsked = 0;

                        while ($row = mysqli_fetch_array($resultCalculateVoteCharacStudentSubjectTeacher)) {
                            $voteCharac = $row['vote_charac'];
                            $feedbackId = $row['feedback_id'];

                            $maxValid = $feedback->getMaxValidVotesFromFeedbackId($feedbackId);
                            if($maxValid > 0){
                                $voteCharacOutcome = $feedback->getVoteCharacOutcomeFromVoteCharac($voteCharac);
                                $totalYes = $totalYes + $voteCharacOutcome;

                                $validYes = $feedback->getValidYesFromFeedbackId($feedbackId);
                                if($validYes > 0){
                                    $feedbackResult = ($validYes/$maxValid)*100;
                                    $feedbackResult = round($feedbackResult);
                                }else{
                                    $feedbackResult = 0;
                                }

                                $numberOfDivisionDoubtsAsked = $feedback->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);
                                $totalNumberOfDivisionDoubtsAsked = $totalNumberOfDivisionDoubtsAsked + $numberOfDivisionDoubtsAsked;

                                if ($feedback->userExistsAsCreatorFeedbackDoubtChat($feedbackId, $studentUserPrimeId, $studentId, $studentUserSubAccountType)) {
                                    $totalNumberOfStudentDoubtsAsked++;
                                }

                                $totalFeedbackResult = $feedbackResult + $totalFeedbackResult;
                                $total++;
                            }
                        }

                        if($total > 0){
                            if($totalFeedbackResult > 0){
                                $divisionFeedbackResultAveragePercentage = round($totalFeedbackResult/$total);
                            }else{
                                $divisionFeedbackResultAveragePercentage = 0;
                            }

                            if($totalYes > 0){
                                $studentFeedbackResultPercentage = ($totalYes/$total)*100;
                                $studentFeedbackResultPercentage = round($studentFeedbackResultPercentage);
                            }else{
                                $studentFeedbackResultPercentage = 0;
                            }
                        }else{
                            $divisionFeedbackResultAveragePercentage = 0;
                            $studentFeedbackResultPercentage = 0;
                        }

                        array_push($responseListOfStudentSubjectTeacher, array(
                            '1' => $total,
                            '2' => $totalYes,
                            '3' => $divisionFeedbackResultAveragePercentage,
                            '4' => $studentFeedbackResultPercentage,
                            '5' => "subject",

                            '6' => $subjectTitle,
                            '7' => $teacherName,
                            '8' => $teacherHasImage,
                            '9' => $teacherAbb,
                            'a' => $teacherImageLink,
                            'b' => $teacherId,
                            'c' => $teacherUserPrimeId,
                            'd' => $teacherUserSubAccountType,

                            'e' => $totalNumberOfStudentDoubtsAsked,
                            'f' => $totalNumberOfDivisionDoubtsAsked
                        ));
                    }
                }
            }

            /*Today*/
            {
                $queryListStudentTodaysFeedback = "select feedback_id, subject_id, session_id, teacher_id, expiry_date 
                ,is_expired from feedback where is_deleted = $isDeleted and school_div_id = $schoolDivId
                and feedback_date = '$todayDate' order by start_date desc;";
                $resultListStudentTodaysFeedback = mysqli_query($this->con, $queryListStudentTodaysFeedback);

                while ($row = mysqli_fetch_array($resultListStudentTodaysFeedback)) {
                    $feedbackId = $row['feedback_id'];
                    if ($this->studentExistsNonDeletedInFeedbackStudentList($feedbackId, $studentId)) {
                        $subjectId = $row['subject_id'];
                        $sessionId = $row['session_id'];
                        $teacherId = $row['teacher_id'];
                        $feedbackEndTime = $row['expiry_date'];
                        $isExpired = $row['is_expired'];

                        if ($isExpired > 0) {
                            $feedbackEndTime = getTimeAgo($feedbackEndTime);
                        } else {
                            $feedbackEndTime = getInTime($feedbackEndTime);
                        }

                        $feedbackPollSubmitted = $this->userExistsFeedbackPoll($feedbackId, $studentUserPrimeId, $studentId, $studentUserSubAccountType);
                        if ($feedbackPollSubmitted) {
                            $feedbackPollSubmitted = 1;
                            $feedbackStudentListId = $this->getFeedbackStudentListIdFromStudentId($feedbackId, $studentId);
                            $voteCharac = $this->getVoteCharacterFromFeedbackStudentListId($feedbackStudentListId);
                            $voteCharacOutcome = $this->getVoteCharacOutcomeFromVoteCharac($voteCharac);
                        } else {
                            $voteCharacOutcome = 0;
                            $feedbackPollSubmitted = 0;
                        }

                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        if ($subjectHasImage > 0) {
                            $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                            $subjectAbb = "";
                        } else {
                            $subjectImageLink = "";
                            $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        }

                        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                        if ($teacherHasImage > 0) {
                            $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                            $teacherAbb = "";
                        } else {
                            $teacherImageLink = "";
                            $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                        }

                        $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        if ($sessionCreated > 0) {
                            $chapterId = $session->getChapterIdFromSessionId($sessionId);
                            $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                            $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                        } else {
                            $chapterTitle = "";
                            $chapterPosition = 0;
                            $sessionTitle = "";
                        }

                        if ($isExpired > 0) {
                            $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                            $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                        } else {
                            $maxValidVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                            $validYes = $this->getTotalYesFromFeedbackId($feedbackId);
                        }

                        if($maxValidVotes > 0){
                            if($validYes > 0){
                                $feedbackResult = ($validYes/$maxValidVotes)*100;
                                $feedbackResult = round($feedbackResult);
                            }else{
                                $feedbackResult = 0;
                            }
                        }else{
                            $feedbackResult = 0;
                        }

                        array_push($responseListStudentTodaysFeedback, array(
                            '1' => $isExpired,
                            '2' => $feedbackEndTime,
                            '3' => $feedbackPollSubmitted,
                            '4' => $voteCharacOutcome,

                            '5' => $subjectTitle,
                            '6' => $subjectHasImage,
                            '7' => $subjectImageLink,
                            '8' => $subjectAbb,

                            '9' => $teacherName,
                            'a' => $teacherHasImage,
                            'b' => $teacherAbb,
                            'c' => $teacherImageLink,
                            'd' => $teacherId,
                            'e' => $teacherUserPrimeId,
                            'f' => $teacherUserSubAccountType,

                            'g' => $sessionNumber,
                            'h' => $sessionCreated,
                            'i' => $chapterTitle,
                            'j' => $chapterPosition,
                            'k' => $sessionTitle,

                            'l' => $feedbackResult,
                            'm' => $sessionId
                        ));
                    }
                }
            }

            /*Previous*/
            {
                $queryListStudentPreviousFeedback = "select feedback_id, subject_id, session_id, teacher_id, expiry_date 
                ,is_expired from feedback where is_deleted = $isDeleted and school_div_id = $schoolDivId
                and feedback_date < '$todayDate' order by start_date desc;";
                $resultListStudentPreviousFeedback = mysqli_query($this->con, $queryListStudentPreviousFeedback);

                while ($row = mysqli_fetch_array($resultListStudentPreviousFeedback)) {
                    $feedbackId = $row['feedback_id'];
                    if ($this->studentExistsNonDeletedInFeedbackStudentList($feedbackId, $studentId)) {
                        $subjectId = $row['subject_id'];
                        $sessionId = $row['session_id'];
                        $teacherId = $row['teacher_id'];
                        $feedbackEndTime = $row['expiry_date'];
                        $isExpired = $row['is_expired'];

                        if ($isExpired > 0) {
                            $feedbackEndTime = getTimeAgo($feedbackEndTime);
                        } else {
                            $feedbackEndTime = getInTime($feedbackEndTime);
                        }

                        $feedbackPollSubmitted = $this->userExistsFeedbackPoll($feedbackId, $studentUserPrimeId, $studentId, $studentUserSubAccountType);
                        if ($feedbackPollSubmitted) {
                            $feedbackPollSubmitted = 1;
                            $feedbackStudentListId = $this->getFeedbackStudentListIdFromStudentId($feedbackId, $studentId);
                            $voteCharac = $this->getVoteCharacterFromFeedbackStudentListId($feedbackStudentListId);
                            $voteCharacOutcome = $this->getVoteCharacOutcomeFromVoteCharac($voteCharac);
                        } else {
                            $voteCharacOutcome = 0;
                            $feedbackPollSubmitted = 0;
                        }

                        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                        if ($subjectHasImage > 0) {
                            $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                            $subjectAbb = "";
                        } else {
                            $subjectImageLink = "";
                            $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                        }

                        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                        $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                        if ($teacherHasImage > 0) {
                            $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                            $teacherAbb = "";
                        } else {
                            $teacherImageLink = "";
                            $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                        }

                        $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);
                        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                        if ($sessionCreated > 0) {
                            $chapterId = $session->getChapterIdFromSessionId($sessionId);
                            $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                            $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                        } else {
                            $chapterTitle = "";
                            $chapterPosition = 0;
                            $sessionTitle = "";
                        }

                        if ($isExpired > 0) {
                            $maxValidVotes = $this->getMaxValidVotesFromFeedbackId($feedbackId);
                            $validYes = $this->getValidYesFromFeedbackId($feedbackId);
                        } else {
                            $maxValidVotes = $this->getTotalVotesFromFeedbackId($feedbackId);
                            $validYes = $this->getTotalYesFromFeedbackId($feedbackId);
                        }

                        if($maxValidVotes > 0){
                            if($validYes > 0){
                                $feedbackResult = ($validYes/$maxValidVotes)*100;
                                $feedbackResult = round($feedbackResult);
                            }else{
                                $feedbackResult = 0;
                            }
                        }else{
                            $feedbackResult = 0;
                        }

                        array_push($responseListStudentPreviousFeedback, array(
                            '1' => $isExpired,
                            '2' => $feedbackEndTime,
                            '3' => $feedbackPollSubmitted,
                            '4' => $voteCharacOutcome,

                            '5' => $subjectTitle,
                            '6' => $subjectHasImage,
                            '7' => $subjectImageLink,
                            '8' => $subjectAbb,

                            '9' => $teacherName,
                            'a' => $teacherHasImage,
                            'b' => $teacherAbb,
                            'c' => $teacherImageLink,
                            'd' => $teacherId,
                            'e' => $teacherUserPrimeId,
                            'f' => $teacherUserSubAccountType,

                            'g' => $sessionNumber,
                            'h' => $sessionCreated,
                            'i' => $chapterTitle,
                            'j' => $chapterPosition,
                            'k' => $sessionTitle,

                            'l' => $feedbackResult,
                            'm' => $sessionId
                        ));
                    }
                }
            }

            if (isset($responseListOfStudentOverall) ||
                (isset($responseListOfStudentSubjectTeacher)) ||
                (isset($responseListStudentTodaysFeedback)) ||
                (isset($responseListStudentPreviousFeedback))
            ) {
                $json = array('1' => $responseListOfStudentOverall,
                    '2' => $responseListOfStudentSubjectTeacher,
                    '3' => $responseListStudentTodaysFeedback,
                    '4' => $responseListStudentPreviousFeedback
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

    public function getTotalSubjectEvaluationFromSubjectIdAndTeacherId($subjectId, $teacherId)
    {
        try {
            $queryListOfTeacherSubject = "select evaluation from feedback_evaluated where teacher_id = $teacherId and subject_id = $subjectId;";
            $resultListOfTeacherSubject = mysqli_query($this->con, $queryListOfTeacherSubject);
            $evaluation = 0;
            while ($row = mysqli_fetch_array($resultListOfTeacherSubject)) {
                $evaluation = ($evaluation + $row['evaluation']) / 2;
            }
            return $evaluation;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTotalSchoolClassEvaluationFromSchoolClassIdAndTeacherId($schoolClassId, $teacherId)
    {
        try {
            $queryListOfTeacherSchoolClass = "select evaluation from feedback_evaluated where teacher_id = $teacherId and school_class_id = $schoolClassId;";
            $resultListOfTeacherSchoolClass = mysqli_query($this->con, $queryListOfTeacherSchoolClass);
            $evaluation = 0;
            while ($row = mysqli_fetch_array($resultListOfTeacherSchoolClass)) {
                $evaluation = ($evaluation + $row['evaluation']) / 2;
            }
            return $evaluation;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTotalSchoolDivEvaluationFromSchoolDivIdAndTeacherId($schoolDivId, $teacherId)
    {
        try {
            $queryListOfTeacherSchoolDiv = "select evaluation from feedback_evaluated where teacher_id = $teacherId and school_div_id = $schoolDivId;";
            $resultListOfTeacherSchoolDiv = mysqli_query($this->con, $queryListOfTeacherSchoolDiv);
            $evaluation = 0;
            while ($row = mysqli_fetch_array($resultListOfTeacherSchoolDiv)) {
                $evaluation = ($evaluation + $row['evaluation']) / 2;
            }
            return $evaluation;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function messageChatFeedback($feedbackDoubtChatId, $messageType, $message, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $isCreator = 0;
        $user = new user();
        $userId = $user->getUserIdFromPrimeId($userPrimeId);
        $this->iAmInThisFeedbackChat($feedbackDoubtChatId, $userId);
        if ($this->userExistsFeedbackChat($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType)) {
            $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($this->createFeedbackChatMessage($feedbackDoubtChatId, $feedbackChatUserId, $message, $messageType)) {
                return true;
            } else {
                return false;
            }
        } else {
            if ($this->createFeedbackChatUser($feedbackDoubtChatId, $isCreator, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType);
                if ($this->createFeedbackChatMessage($feedbackDoubtChatId, $feedbackChatUserId, $message, $messageType)) {
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    public function muteChatFeedback($feedbackDoubtChatId, $isMute, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $isCreator = 0;
        if ($this->userExistsFeedbackChat($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType)) {
            $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType);
            $this->setMessageReadCountFeedbackChatUser($feedbackChatUserId);
            try {
                $stmt = $this->con->prepare("UPDATE feedback_chat_users SET mute_by_user = ?,date_modified = ? WHERE feedback_chat_users.feedback_chat_user_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isi", $isMute, $dateModified, $feedbackChatUserId);
                if ($stmt->execute()) {
                    $stmt->bind_result($result);
                    $stmt->fetch();
                    $stmt->close();
                    return true;
                } else {
                    return false;
                }
            } catch (Exception $e) {
                echo 'Caught exception: ', $e->getMessage(), "\n";
                return false;
            }
        } else {
            if ($this->createFeedbackChatUser($feedbackDoubtChatId, $isCreator, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType);
                $this->setMessageReadCountFeedbackChatUser($feedbackChatUserId);
                try {
                    $stmt = $this->con->prepare("UPDATE feedback_chat_users SET mute_by_user = ?,date_modified = ? WHERE feedback_chat_users.feedback_chat_user_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("isi", $isMute, $dateModified, $feedbackChatUserId);
                    if ($stmt->execute()) {
                        $stmt->bind_result($result);
                        $stmt->fetch();
                        $stmt->close();
                        return true;
                    } else {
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

    public function closeChatFeedback($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $isClosed = 1;
        $isCreator = 0;
        if ($this->userExistsFeedbackChat($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType)) {
            $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType);
            $this->setMessageReadCountFeedbackChatUser($feedbackChatUserId);
            try {
                $stmt = $this->con->prepare("UPDATE feedback_doubt_chat SET is_closed = ?,closed_by_feedback_chat_user_id = ?,date_modified = ? 
                WHERE feedback_doubt_chat.feedback_doubt_chat_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("iisi", $isClosed, $feedbackChatUserId, $dateModified, $feedbackChatUserId);
                if ($stmt->execute()) {
                    $stmt->bind_result($result);
                    $stmt->fetch();
                    $stmt->close();

                    $this->notifyFeedbackChatUserOfBeingClosedByUser($feedbackDoubtChatId, $feedbackChatUserId,
                        $userPrimeId, $userAccountId, $userSubAccountType);
                    return true;
                } else {
                    return NULL;
                }
            } catch (Exception $e) {
                echo 'Caught exception: ', $e->getMessage(), "\n";
                return false;
            }
        } else {
            if ($this->createFeedbackChatUser($feedbackDoubtChatId, $isCreator, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType);
                $this->setMessageReadCountFeedbackChatUser($feedbackChatUserId);
                try {
                    $stmt = $this->con->prepare("UPDATE feedback_doubt_chat SET is_closed = ?,closed_by_feedback_chat_user_id = ?,date_modified = ? 
                    WHERE feedback_doubt_chat.feedback_doubt_chat_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("iisi", $isClosed, $feedbackChatUserId, $dateModified, $feedbackChatUserId);
                    if ($stmt->execute()) {
                        $stmt->bind_result($result);
                        $stmt->fetch();
                        $stmt->close();

                        $this->notifyFeedbackChatUserOfBeingClosedByUser($feedbackDoubtChatId, $feedbackChatUserId,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                        return true;
                    } else {
                        return NULL;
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

    private function createFeedbackChatUser($feedbackDoubtChatId, $isCreator, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO feedback_chat_users (feedback_doubt_chat_id, mute_by_user, is_creator,user_prime_id,
            user_account_id,message_read_count,user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $muteByUser = 0;
            $messageReadCount = 0;

            $stmt->bind_param("iiiiiisss", $feedbackDoubtChatId, $muteByUser, $isCreator,
                $userPrimeId, $userAccountId, $messageReadCount, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    private function createFeedbackChatMessage($feedbackDoubtChatId, $feedbackChatUserId, $message, $messageType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO feedback_chat_messages (feedback_chat_user_id, message, message_type,
            date_created,date_modified) VALUES (?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("issss", $feedbackChatUserId, $message, $messageType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $stmt->close();

                $user = new user();
                $lastMessage = $user->getLastMessage($message, $messageType);
                $userPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($feedbackChatUserId);
                $userAccountId = $this->getUserAccountIdFromFeedbackChatUserId($feedbackChatUserId);
                $userSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($feedbackChatUserId);
                $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
                $lastMessage = $userName . " - " . $lastMessage;
                $this->addTotalMessageCountFeedbackDoubtChat($feedbackDoubtChatId, $lastMessage);
                $this->setMessageReadCountFeedbackChatUser($feedbackChatUserId);
                $this->notifyFeedbackChatUsersNewChatMessage($feedbackDoubtChatId, $feedbackChatUserId, $messageType, $message,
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
    }

    private function getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("SELECT feedback_chat_user_id FROM feedback_chat_users WHERE feedback_doubt_chat_id = ? AND user_prime_id = ? 
            AND user_account_id = ? AND user_sub_account_type = ?;");
            $stmt->bind_param("iiis", $feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType);
            if ($stmt->execute()) {
                $stmt->bind_result($feedbackChatUserId);
                $stmt->fetch();
                $stmt->close();
                return $feedbackChatUserId;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getFeedbackDoubtChatIdFromFeedbackChatUserId($feedbackChatUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT feedback_doubt_chat_id FROM feedback_chat_users WHERE feedback_chat_user_id = ?;");
            $stmt->bind_param("i", $feedbackChatUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($feedbackDoubtChatId);
                $stmt->fetch();
                $stmt->close();
                return $feedbackDoubtChatId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function userExistsFeedbackChat($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $stmt = $this->con->prepare("SELECT feedback_chat_user_id FROM feedback_chat_users WHERE feedback_doubt_chat_id = ? AND user_prime_id = ? 
            AND user_account_id = ? AND user_sub_account_type = ?;");
        $stmt->bind_param("iiis", $feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function userExistsFeedbackPoll($feedbackId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $stmt = $this->con->prepare("SELECT feedback_poll_id FROM feedback_polls WHERE feedback_id = ? AND user_prime_id = ? 
            AND user_account_id = ? AND user_sub_account_type = ?;");
        $stmt->bind_param("iiis", $feedbackId, $userPrimeId, $userAccountId, $userSubAccountType);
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

    private function createFeedbackPollUser($vote, $feedbackId, $feedbackStudentListId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO feedback_polls (feedback_id, feedback_student_list_id,user_prime_id,
            user_account_id,user_sub_account_type,vote) VALUES (?,?,?,?,?,?)");
            $stmt->bind_param("iiiisi", $feedbackId, $feedbackStudentListId, $userPrimeId,
                $userAccountId, $userSubAccountType, $vote); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function getFeedbackPollIdFromUserPrimeId($feedbackId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $stmt = $this->con->prepare("SELECT feedback_poll_id FROM feedback_polls WHERE feedback_id = ? AND user_prime_id = ? 
            AND user_account_id = ? AND user_sub_account_type = ?;");
        $stmt->bind_param("iiis", $feedbackId, $userPrimeId, $userAccountId, $userSubAccountType);
        if ($stmt->execute()) {
            $stmt->bind_result($feedbackPollId);
            $stmt->fetch();
            $stmt->close();
            return $feedbackPollId;
        } else {
            $stmt->close();
            return false;
        }
    }

    public function setMessageReadCountChatFeedback($feedbackDoubtChatId, $userId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $isCreator = 0;
        $this->iAmInThisFeedbackChat($feedbackDoubtChatId, $userId);

        if ($this->userExistsFeedbackChat($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType)) {
            $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType);
            try {
                $this->setMessageReadCountFeedbackChatUser($feedbackChatUserId);
                return true;
            } catch (Exception $e) {
                echo 'Caught exception: ', $e->getMessage(), "\n";
                return false;
            }
        } else {
            if ($this->createFeedbackChatUser($feedbackDoubtChatId, $isCreator, $userPrimeId, $userAccountId, $userSubAccountType)) {
                $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $userPrimeId, $userAccountId, $userSubAccountType);
                try {
                    $this->setMessageReadCountFeedbackChatUser($feedbackChatUserId);
                    return true;
                } catch (Exception $e) {
                    echo 'Caught exception: ', $e->getMessage(), "\n";
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    public function iAmInThisFeedbackChat($feedbackDoubtChatId, $userId)
    {
        $user = new user();

        $userOnline = true;
        $activityTag = "feedback_doubt_chat_activity";
        $activitySubTag = "feedback_doubt_chat_id_" . $feedbackDoubtChatId;
        $user->setActivitySubTagFromUserId($activitySubTag, $userId);
        $user->setActivityTagFromUserId($activityTag, $userId);
        $user->setUserOnline($userId, $userOnline);
        return true;
    }

    private function setExpiryWarningSentFromFeedbackId($expiryWarningSent, $feedbackId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE feedback SET expiry_warning_sent = ?,date_modified = ? WHERE feedback.feedback_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $expiryWarningSent, $dateModified, $feedbackId);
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

    private function setIsExpiredFromFeedbackId($isExpired, $feedbackId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE feedback SET is_expired = ?,date_modified = ? WHERE feedback.feedback_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isExpired, $dateModified, $feedbackId);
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

    private function setIsDeletedFromFeedbackStudentListId($isDeleted, $feedbackStudentListId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE feedback_student_list SET is_deleted = ? WHERE feedback_student_list.feedback_student_list_id = ?;");
            $stmt->bind_param("ii", $isDeleted, $feedbackStudentListId);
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

    private function setIsLiveFromFeedbackId($isLive, $feedbackId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE feedback SET is_live = ?,date_modified = ? WHERE feedback.feedback_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isLive, $dateModified, $feedbackId);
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

    private function getVoteCharacterFromFeedbackStudentListId($feedbackStudentListId)
    {
        try {
            $stmt = $this->con->prepare("SELECT vote_charac FROM feedback_student_list WHERE feedback_student_list_id= ?;");
            $stmt->bind_param("i", $feedbackStudentListId);
            if ($stmt->execute()) {
                $stmt->bind_result($voteCharacter);
                $stmt->fetch();
                $stmt->close();
                return $voteCharacter;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function updateVoteCharacterFromFeedbackStudentListId($voteCharacter, $feedbackStudentListId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE feedback_student_list SET vote_charac = ? WHERE feedback_student_list_id= ?;");
            $stmt->bind_param("si", $voteCharacter, $feedbackStudentListId);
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

    private function getFeedbackStudentListIdFromStudentId($feedbackId, $studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT feedback_student_list_id FROM feedback_student_list WHERE feedback_id= ? AND student_id= ?;");
            $stmt->bind_param("ii", $feedbackId, $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($feedbackStudentListId);
                $stmt->fetch();
                $stmt->close();
                return $feedbackStudentListId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getFeedbackResultIdFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT feedback_result_id FROM feedback_results WHERE feedback_id = ?;");
            $stmt->bind_param("i", $feedbackId);
            if ($stmt->execute()) {
                $stmt->bind_result($feedbackResultId);
                $stmt->fetch();
                $stmt->close();
                return $feedbackResultId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAttendancePeriodIdFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT attendance_period_id FROM feedback WHERE feedback_id = ?;");
            $stmt->bind_param("i", $feedbackId);
            if ($stmt->execute()) {
                $stmt->bind_result($attendancePeriodId);
                $stmt->fetch();
                $stmt->close();
                return $attendancePeriodId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function studentExistsNonDeletedInFeedbackStudentList($feedbackId, $studentId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT feedback_student_list_id FROM feedback_student_list 
            WHERE feedback_id = ? AND student_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $feedbackId, $studentId, $isDeleted);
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

    private function addTotalMessageCountFeedbackDoubtChat($feedbackDoubtChatId, $lastMessage)
    {
        try {
            $stmt = $this->con->prepare("UPDATE feedback_doubt_chat SET total_message_count = (total_message_count + 1),last_message = ?,date_modified = ? 
            WHERE feedback_doubt_chat.feedback_doubt_chat_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $lastMessage, $dateModified, $feedbackDoubtChatId);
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

    private function setMessageReadCountFeedbackChatUser($feedbackChatUserId)
    {
        try {
            $feedbackDoubtChatId = $this->getFeedbackDoubtChatIdFromFeedbackChatUserId($feedbackChatUserId);
            $totalMessageCount = $this->getTotalMessageCountFromFeedbackDoubtChatId($feedbackDoubtChatId);

            $stmt = $this->con->prepare("UPDATE feedback_chat_users SET message_read_count = ?,date_modified = ? 
            WHERE feedback_chat_users.feedback_chat_user_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $totalMessageCount, $dateModified, $feedbackChatUserId);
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

    private function addTotalYesCountToFeedbackResult($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE feedback_results SET total_yes = (total_yes + 1),date_modified = ? WHERE feedback_results.feedback_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $feedbackId);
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

    private function addTotalNoCountToFeedbackResult($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE feedback_results SET total_no = (total_no + 1),date_modified = ? 
            WHERE feedback_results.feedback_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $feedbackId);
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

    private function addTotalVotesCountToFeedbackResult($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE feedback_results SET total_votes = (total_votes + 1), date_modified = ? 
            WHERE feedback_results.feedback_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $feedbackId);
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

    public function setMaxValidVotesToFeedbackResult($feedbackResultId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE feedback_results SET max_valid_votes = (max_valid_votes + 1),date_modified = ? 
            WHERE feedback_results.feedback_result_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $feedbackResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($result);
                $stmt->fetch();
                $stmt->close();
                return true;
            } else {
                echo $stmt->error;
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setValidYesFromFeedbackResultId($feedbackResultId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE feedback_results SET valid_yes = (valid_yes + 1),date_modified = ? 
            WHERE feedback_results.feedback_result_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $feedbackResultId);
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

    private function setValidNoFromFeedbackResultId($feedbackResultId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE feedback_results SET valid_no = (valid_no + 1),date_modified = ? 
            WHERE feedback_results.feedback_result_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $feedbackResultId);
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

    private function feedbackHasDoubtsFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT feedback_doubt_chat_id FROM feedback_doubt_chat WHERE feedback_id = ?;");
            $stmt->bind_param("i", $feedbackId);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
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

    private function getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT feedback_doubt_chat_id FROM feedback_doubt_chat WHERE feedback_id= ?;");
            $stmt->bind_param("i", $feedbackId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfDoubts = $stmt->num_rows;
                $stmt->close();
                return $numberOfDoubts;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function feedbackHasActiveDoubtsFromFeedbackId($feedbackId)
    {
        $isClosed = 0;
        try {
            $stmt = $this->con->prepare("SELECT feedback_doubt_chat_id FROM feedback_doubt_chat WHERE feedback_id= ? AND is_closed = ?;");
            $stmt->bind_param("ii", $feedbackId, $isClosed);
            if ($stmt->execute()) {
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    $stmt->close();
                    return true;
                } else {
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

    private function getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId)
    {
        $isClosed = 0;
        try {
            $stmt = $this->con->prepare("SELECT feedback_doubt_chat_id FROM feedback_doubt_chat WHERE feedback_id= ? AND is_closed = ?;");
            $stmt->bind_param("ii", $feedbackId, $isClosed);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfDoubts = $stmt->num_rows;
                $stmt->close();
                return $numberOfDoubts;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalYesFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_yes FROM feedback_results WHERE feedback_id= ?;");
            $stmt->bind_param("i", $feedbackId);
            if ($stmt->execute()) {
                $stmt->bind_result($totalYes);
                $stmt->fetch();
                $stmt->close();
                return $totalYes;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNoFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_no FROM feedback_results WHERE feedback_id= ?;");
            $stmt->bind_param("i", $feedbackId);
            if ($stmt->execute()) {
                $stmt->bind_result($totalNo);
                $stmt->fetch();
                $stmt->close();
                return $totalNo;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalVotesFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_votes FROM feedback_results WHERE feedback_id= ?;");
            $stmt->bind_param("i", $feedbackId);
            if ($stmt->execute()) {
                $stmt->bind_result($totalVotes);
                $stmt->fetch();
                $stmt->close();
                return $totalVotes;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getValidYesFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT valid_yes FROM feedback_results WHERE feedback_id= ?;");
            $stmt->bind_param("i", $feedbackId);
            if ($stmt->execute()) {
                $stmt->bind_result($validYes);
                $stmt->fetch();
                $stmt->close();
                return $validYes;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getValidNoFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT valid_no FROM feedback_results WHERE feedback_id= ?;");
            $stmt->bind_param("i", $feedbackId);
            if ($stmt->execute()) {
                $stmt->bind_result($validNo);
                $stmt->fetch();
                $stmt->close();
                return $validNo;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getMaxValidVotesFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT max_valid_votes FROM feedback_results WHERE feedback_id= ?;");
            $stmt->bind_param("i", $feedbackId);
            if ($stmt->execute()) {
                $stmt->bind_result($maxValidVotes);
                $stmt->fetch();
                $stmt->close();
                return $maxValidVotes;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getUserPrimeIdFromFeedbackChatUserId($feedbackChatUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM feedback_chat_users WHERE feedback_chat_user_id = ?;");
            $stmt->bind_param("i", $feedbackChatUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($userPrimeId);
                $stmt->fetch();
                $stmt->close();
                return $userPrimeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getUserAccountIdFromFeedbackChatUserId($feedbackChatUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_account_id FROM feedback_chat_users WHERE feedback_chat_user_id= ?;");
            $stmt->bind_param("i", $feedbackChatUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($userAccountId);
                $stmt->fetch();
                $stmt->close();
                return $userAccountId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getUserSubAccountTypeFromFeedbackChatUserId($feedbackChatUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM feedback_chat_users WHERE feedback_chat_user_id= ?;");
            $stmt->bind_param("i", $feedbackChatUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($userSubAccountType);
                $stmt->fetch();
                $stmt->close();
                return $userSubAccountType;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLastMessageFromFeedbackDoubtChatId($feedbackDoubtChatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT last_message FROM feedback_doubt_chat WHERE feedback_doubt_chat_id = ?;");
            $stmt->bind_param("i", $feedbackDoubtChatId);
            if ($stmt->execute()) {
                $stmt->bind_result($lastMessage);
                $stmt->fetch();
                $stmt->close();
                return $lastMessage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getClosedByFeedbackChatUserIdFromFeedbackDoubtChatId($feedbackDoubtChatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT closed_by_feedback_chat_user_id FROM feedback_doubt_chat WHERE feedback_doubt_chat_id = ?;");
            $stmt->bind_param("i", $feedbackDoubtChatId);
            if ($stmt->execute()) {
                $stmt->bind_result($closedByFeedbackChatUserId);
                $stmt->fetch();
                $stmt->close();
                return $closedByFeedbackChatUserId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalMessageCountFromFeedbackDoubtChatId($feedbackDoubtChatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT total_message_count FROM feedback_doubt_chat WHERE feedback_doubt_chat_id = ?;");
            $stmt->bind_param("i", $feedbackDoubtChatId);
            if ($stmt->execute()) {
                $stmt->bind_result($totalMessageCount);
                $stmt->fetch();
                $stmt->close();
                return $totalMessageCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getRoomFromFeedbackDoubtChatId($feedbackDoubtChatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT room FROM feedback_doubt_chat WHERE feedback_doubt_chat_id = ?;");
            $stmt->bind_param("i", $feedbackDoubtChatId);
            if ($stmt->execute()) {
                $stmt->bind_result($room);
                $stmt->fetch();
                $stmt->close();
                return $room;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTitleFromFeedbackDoubtChatId($feedbackDoubtChatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM feedback_doubt_chat WHERE feedback_doubt_chat_id = ?;");
            $stmt->bind_param("i", $feedbackDoubtChatId);
            if ($stmt->execute()) {
                $stmt->bind_result($title);
                $stmt->fetch();
                $stmt->close();
                return $title;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDescriptionFromFeedbackDoubtChatId($feedbackDoubtChatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT description FROM feedback_doubt_chat WHERE feedback_doubt_chat_id = ?;");
            $stmt->bind_param("i", $feedbackDoubtChatId);
            if ($stmt->execute()) {
                $stmt->bind_result($description);
                $stmt->fetch();
                $stmt->close();
                return $description;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private function getIsClosedFromFeedbackDoubtChatId($feedbackDoubtChatId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_closed FROM feedback_doubt_chat WHERE feedback_doubt_chat_id = ?;");
            $stmt->bind_param("i", $feedbackDoubtChatId);
            if ($stmt->execute()) {
                $stmt->bind_result($isClosed);
                $stmt->fetch();
                $stmt->close();
                return $isClosed;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function getMessageReadCountFromFeedbackChatUserId($feedbackChatUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT message_read_count FROM feedback_chat_users WHERE feedback_chat_user_id = ?;");
            $stmt->bind_param("i", $feedbackChatUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($messageReadCount);
                $stmt->fetch();
                $stmt->close();
                return $messageReadCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function userExistsAsCreatorFeedbackDoubtChat($feedbackId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        /*select all feedback doubt chat id */
        $queryListOfFeedbackDoubtChat = "select created_by_feedback_chat_user_id from feedback_doubt_chat where feedback_id = $feedbackId ;";
        $resultListOfFeedbackDoubtChat = mysqli_query($this->con, $queryListOfFeedbackDoubtChat);
        $isCreator = 1;
        $userDetector = 0;

        while ($row = mysqli_fetch_array($resultListOfFeedbackDoubtChat)) {
            $createdByFeedbackChatUserId = $row['created_by_feedback_chat_user_id'];
            $stmt = $this->con->prepare("SELECT feedback_chat_user_id FROM feedback_chat_users WHERE feedback_chat_user_id = ? AND user_prime_id = ? 
            AND user_account_id = ? AND user_sub_account_type = ? AND is_creator = ?;");
            $stmt->bind_param("iiisi", $createdByFeedbackChatUserId, $userPrimeId, $userAccountId, $userSubAccountType, $isCreator);
            $stmt->execute();
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                $userDetector++;
            }
        }
        if ($userDetector > 0) {
            return true;
        } else {
            return false;
        }
    }

    private function getFeedbackDoubtChatIdFromFeedbackIdAndUserPrimeId($feedbackId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        /*select all feedback doubt chat id */
        $queryListOfFeedbackDoubtChat = "select feedback_doubt_chat_id, created_by_feedback_chat_user_id from feedback_doubt_chat where feedback_id = $feedbackId ;";
        $resultListOfFeedbackDoubtChat = mysqli_query($this->con, $queryListOfFeedbackDoubtChat);
        $isCreator = 1;
        $userDetector = 0;
        $returnFeedbackDoubtChatId = 0;

        while ($row = mysqli_fetch_array($resultListOfFeedbackDoubtChat)) {
            $feedbackDoubtChatId = $row['feedback_doubt_chat_id'];
            $createdByFeedbackChatUserId = $row['created_by_feedback_chat_user_id'];

            $stmt = $this->con->prepare("SELECT feedback_chat_user_id FROM feedback_chat_users WHERE feedback_chat_user_id = ? AND user_prime_id = ? 
            AND user_account_id = ? AND user_sub_account_type = ? AND is_creator = ?;");
            $stmt->bind_param("iiisi", $createdByFeedbackChatUserId, $userPrimeId, $userAccountId, $userSubAccountType, $isCreator);
            $stmt->execute();
            $stmt->store_result();

            if ($stmt->num_rows > 0) {
                // user existed
                $stmt->close();
                $userDetector++;
                $returnFeedbackDoubtChatId = $feedbackDoubtChatId;
            }
        }
        if ($userDetector > 0) {
            return $returnFeedbackDoubtChatId;
        } else {
            return false;
        }
    }

    private function getSubjectIdFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_id FROM feedback WHERE feedback_id = ?;");
            $stmt->bind_param("i", $feedbackId);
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

    private function getTeacherIdFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_id FROM feedback WHERE feedback_id = ?;");
            $stmt->bind_param("i", $feedbackId);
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

    private function getSchoolDivIdFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM feedback WHERE feedback_id = ?;");
            $stmt->bind_param("i", $feedbackId);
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

    private function getSchoolClassIdFromFeedbackId($feedbackId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_class_id FROM feedback WHERE feedback_id = ?;");
            $stmt->bind_param("i", $feedbackId);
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

    private function getVoteCharacOutcomeFromVoteCharac($voteCharacter)
    {
        $arrayValidYes = array("a", "c", "aa", "ac", "bc", "ca", "cc", "aaa", "aac", "abc", "aca", "acb",
            "acc", "bac", "bca", "bcc", "caa", "cac", "cbc", "cca", "ccb", "ccc", "aaaa", "aaac", "aabc",
            "aaca", "aacb", "aacc", "abac", "abbc", "abca", "abcc", "bcaa", "bcac", "bcbc", "bcca", "bccb",
            "bccc", "baac", "baca", "bacc", "cbac", "cbba", "cbca", "cbcb", "cbcc", "ccaa", "ccab", "ccac",
            "ccba", "ccbb", "ccbc", "ccca", "cccb", "cccc", "aaaaa", "aaaac", "aaabc", "aaaca", "aaacb",
            "aaacc", "aabac", "aabca", "aabcc", "abcaa", "abcac", "abcbc", "abcca", "abccb", "abccc", "abaac",
            "ababc", "abaca", "abacc", "bcbca", "bcbcc", "bccaa", "bccab", "bccac", "bccba", "bccbc", "bccca",
            "bcccb", "bcccc", "baaac", "baaca", "baacc", "cbcaa", "cbcab", "cbcac", "cbcbc", "cbcca", "cbccb",
            "cbccc", "cbaac", "cbabc", "cbaca", "cbacb", "cbacc", "ccbaa", "ccbab", "ccbac", "ccbba", "ccbbc",
            "ccbca", "ccbcb", "ccbcc", "cccaa", "cccab", "cccac", "cccba", "cccbb", "cccbc", "cccca", "ccccb", "ccccc");

        $arrayValidNo = array("b", "ab", "ba", "bb", "cb", "aab", "aba", "abb", "baa", "bab", "bba", "bbb",
            "bbc", "bcb", "cab", "cba", "cbb", "aaab", "aaba", "aabb", "abaa", "abab", "abba", "abbb", "abcb",
            "bcab", "bcba", "bcbb", "baaa", "baab", "baba", "babb", "babc", "bacb", "cbaa", "cbab", "cbbb",
            "cbbc", "aaaab", "aaaba", "aaabb", "aabaa", "aabab", "aabba", "aabbb", "aabbc", "aabcb", "abcab",
            "abcba", "abcbb", "abaaa", "abaab", "ababa", "ababb", "abacb", "bcbaa", "bcbab", "bcbac", "bcbba",
            "bcbbb", "bcbbc", "bcbcb", "bccbb", "baaaa", "baaab", "baaba", "baabb", "baabc", "baacb", "babaa",
            "babab", "babac", "babba", "babbb", "babbc", "babca", "babcb", "babcc", "cbcba", "cbcbb", "cbaaa",
            "cbaab", "cbaba", "cbabb", "ccbbb");

        if (in_array($voteCharacter, $arrayValidYes)) {
            return 1;
        } elseif (in_array($voteCharacter, $arrayValidNo)) {
            return 0;
        } else {
            return 1;
        }
    }

    public function createStudentFeedbackStudentListId($feedbackId, $attendancePeriodStudentListId, $studentId)
    {
        $guardian = new guardian();
        $student = new student();
        $studentCanLeaveFeedback = $student->getCanLeaveFeedbackFromStudentId($studentId);
        $teacherId = $this->getTeacherIdFromFeedbackId($feedbackId);
        $schoolClassId = $this->getSchoolClassIdFromFeedbackId($feedbackId);
        $schoolDivId = $this->getSchoolDivIdFromFeedbackId($feedbackId);
        $subjectId = $this->getSubjectIdFromFeedbackId($feedbackId);
        $fiveMinuteExpiryWarning = 0;
        $numberOfGuardians = $guardian->getNumberOfGuardiansThatCanLeaveFeedbackForStudentId($studentId);
        switch ($numberOfGuardians) {
            case 0: {
                if ($studentCanLeaveFeedback > 0) {
                    $createStudentEntry = true;
                    $voteCharacter = "a";
                } else {
                    $createStudentEntry = false;
                    $voteCharacter = "";
                }
            }
                break;

            case 1: {
                if ($studentCanLeaveFeedback > 0) {
                    $createStudentEntry = true;
                    $voteCharacter = "aa";
                } else {
                    $createStudentEntry = true;
                    $voteCharacter = "a";
                }
            }
                break;

            case 2: {
                if ($studentCanLeaveFeedback > 0) {
                    $createStudentEntry = true;
                    $voteCharacter = "aaa";
                } else {
                    $createStudentEntry = true;
                    $voteCharacter = "aa";
                }
            }
                break;

            case 3: {
                if ($studentCanLeaveFeedback > 0) {
                    $createStudentEntry = true;
                    $voteCharacter = "aaaa";
                } else {
                    $createStudentEntry = true;
                    $voteCharacter = "aaa";
                }
            }
                break;

            case 4: {
                if ($studentCanLeaveFeedback > 0) {
                    $createStudentEntry = true;
                    $voteCharacter = "aaaaa";
                } else {
                    $createStudentEntry = true;
                    $voteCharacter = "aaaa";
                }
            }
                break;

            default: {
                if ($studentCanLeaveFeedback > 0) {
                    $createStudentEntry = true;
                    $voteCharacter = "a";
                } else {
                    $createStudentEntry = false;
                    $voteCharacter = "";
                }
            }
                break;
        }

        try {
            if ($createStudentEntry) {
                $stmt = $this->con->prepare("INSERT INTO feedback_student_list (attendance_period_student_list_id,student_id,feedback_id,
                teacher_id,school_class_id,school_div_id,subject_id,vote_charac,five_minute_expiry_warning_sent,is_deleted) VALUES (?,?,?,?,?,?,?,?,?,?);");
                $isDeleted = 0;
                $stmt->bind_param("iiiiiiisii", $attendancePeriodStudentListId, $studentId, $feedbackId, $teacherId,
                    $schoolClassId, $schoolDivId, $subjectId, $voteCharacter, $fiveMinuteExpiryWarning, $isDeleted); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                if ($stmt->execute()) {
                    $stmt->close();
                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNonDeletedFeedbackIdFromAttendancePeriodId($attendancePeriodId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT feedback_id FROM feedback WHERE attendance_period_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $attendancePeriodId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($feedbackId);
                $stmt->fetch();
                $stmt->close();
                return $feedbackId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function generateFeedbackListFromAttendanceDailyId($attendanceDailyId)
    {
        $attendance = new attendance();
        $timetableId = $attendance->getTimetableIdFromAttendanceDailyId($attendanceDailyId);

        $isDeleted = 0;
        $isBreak = 0;
        $queryListOfAttendanceDailyAttendancePeriodList = "select timetable_daily_id from timetable_daily where timetable_id = $timetableId 
            and is_deleted = $isDeleted and is_break = $isBreak;";
        $resultListOfAttendanceDailyAttendancePeriodList = mysqli_query($this->con, $queryListOfAttendanceDailyAttendancePeriodList);
        while ($row = mysqli_fetch_array($resultListOfAttendanceDailyAttendancePeriodList)) {
            $timetableDailyId = $row['timetable_daily_id'];
            $attendancePeriodId = $attendance->getAttendancePeriodIdFromTimetableDailyId($timetableDailyId);
            $this->generateFeedbackListFromAttendancePeriodId($attendancePeriodId);
        }
    }

    public function generateFeedbackListFromAttendancePeriodId($attendancePeriodId)
    {
        $attendance = new attendance();
        $timetable = new timetable();
        $session = new session();
        $division = new division();
        $feedback = new feedback();
        $quiz = new quiz();

        $teacherId = $attendance->getTeacherIdFromAttendancePeriodId($attendancePeriodId);
        $timetableDailyId = $attendance->getTimetableDailyIdFromAttendancePeriodId($attendancePeriodId);
        $subjectId = $timetable->getSubjectIdFromTimetableDailyId($timetableDailyId);
        $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
        $hasPopQuiz = $session->getHasPopQuizFromSessionId($sessionId);

        $startDate = $timetable->getEndTimeFromTimetableDailyId($timetableDailyId);
        $startDate = new DateTime($startDate);

        $feedbackDate = $startDate->format('Y-m-d');
        $startDate = $startDate->format('Y-m-d H:i:s.u');
        $schoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);
        $schoolId = $timetable->getSchoolIdFromTimetableId($timetableId);
        $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);

        if ($session->getCheckIfNextSessionExistsFromSessionId($sessionId)) {
            $nextSessionId = $session->getNextSessionIdFromSessionId($sessionId);
            $nextTimetableDailyId = $session->getTimetableDailyIdFromSessionId($nextSessionId);
            $expiryDate = $timetable->getStartTimeFromTimetableDailyId($nextTimetableDailyId);

            $expiryDate = new DateTime($expiryDate);
            $expiryDate->modify('- 2 hours');
            $expiryDate = $expiryDate->format('Y-m-d H:i:s.u');
        } else {
            $nextSessionId = $sessionId;

            $expiryDate = new DateTime($startDate);
            $expiryDate->modify('+ 2 days');
            $expiryDate = $expiryDate->format('Y-m-d H:i:s.u');
        }


        if ($feedback->createFeedback($attendancePeriodId, $teacherId, $sessionId, $schoolClassId,
            $schoolDivId, $subjectId, $schoolId, $nextSessionId,
            $startDate, $expiryDate, $feedbackDate)
        ) {
            $studentIsPresent = 1;
            $isDeleted = 0;
            $iterator = 0;
            $feedbackId = $feedback->getNonDeletedFeedbackIdFromAttendancePeriodId($attendancePeriodId);
            $feedbackResultId = $feedback->getFeedbackResultIdFromFeedbackId($feedbackId);

            $queryListOfAttendancePeriodStudentList = "select attendance_period_student_list_id, student_id from attendance_period_student_list 
            where student_is_present = $studentIsPresent 
            and is_deleted = $isDeleted and attendance_period_id = $attendancePeriodId;";
            $resultListOfAttendancePeriodStudentList = mysqli_query($this->con, $queryListOfAttendancePeriodStudentList);
            while ($row = mysqli_fetch_array($resultListOfAttendancePeriodStudentList)) {
                $attendancePeriodStudentListId = $row['attendance_period_student_list_id'];
                $studentId = $row['student_id'];
                if ($feedback->createStudentFeedbackStudentListId($feedbackId, $attendancePeriodStudentListId, $studentId)) {
                    $iterator++;
                }
                $feedback->setMaxValidVotesFromFeedbackResultId($iterator, $feedbackResultId);

                if($hasPopQuiz > 0){
                    $quiz->addStudentInPopQuiz($sessionId,$studentId);
                }
            }

        }
    }

    private function createFeedback($attendancePeriodId, $teacherId, $sessionId, $schoolClassId,
                                    $schoolDivId, $subjectId, $schoolId, $nextSessionId,
                                    $startDate, $expiryDate, $feedbackDate)
    {
        try {
            $isDeleted = 0;
            $isExpired = 0;
            $stmt = $this->con->prepare("INSERT INTO feedback (attendance_period_id,teacher_id,session_id,
            school_class_id,school_div_id,subject_id,school_id,is_live,next_session_id,start_date,expiry_date,is_expired,
            is_deleted,expiry_warning_sent,feedback_date,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)");

            $dateCreated = getServerTimeComplete();
            $isLive = 1;
            $expiryWarningSent = 0;

            $stmt->bind_param("iiiiiiiiissiiisss", $attendancePeriodId, $teacherId, $sessionId,
                $schoolClassId, $schoolDivId, $subjectId, $schoolId, $isLive, $nextSessionId, $startDate, $expiryDate, $isExpired,
                $isDeleted, $expiryWarningSent, $feedbackDate, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $feedbackId = mysqli_insert_id($this->con);
                $stmt->close();

                $stmt = $this->con->prepare("INSERT INTO feedback_results (feedback_id,max_valid_votes,valid_yes,valid_no,total_votes,
                total_yes,total_no,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?);");
                $maxValidVotes = 0;
                $stmt->bind_param("iiiiiiiss", $feedbackId, $maxValidVotes, $maxValidVotes, $maxValidVotes, $maxValidVotes,
                    $maxValidVotes, $maxValidVotes, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    public function checkFeedbackListFromAttendanceDailyId($attendanceDailyId)
    {
        $attendance = new attendance();
        $timetableId = $attendance->getTimetableIdFromAttendanceDailyId($attendanceDailyId);

        $isDeleted = 0;
        $isBreak = 0;
        $queryListOfAttendanceDailyAttendancePeriodList = "select timetable_daily_id from timetable_daily where timetable_id = $timetableId 
            and is_deleted = $isDeleted and is_break = $isBreak;";
        $resultListOfAttendanceDailyAttendancePeriodList = mysqli_query($this->con, $queryListOfAttendanceDailyAttendancePeriodList);
        while ($row = mysqli_fetch_array($resultListOfAttendanceDailyAttendancePeriodList)) {
            $timetableDailyId = $row['timetable_daily_id'];
            $attendancePeriodId = $attendance->getAttendancePeriodIdFromTimetableDailyId($timetableDailyId);
            $this->checkFeedbackListFromAttendancePeriodId($attendancePeriodId);
        }
    }

    public function checkFeedbackListFromAttendancePeriodId($attendancePeriodId)
    {
        $feedback = new feedback();
        $quiz = new quiz();
        $session = new session();
        $attendance = new attendance();

        $timetableDailyId = $attendance->getTimetableDailyIdFromAttendancePeriodId($attendancePeriodId);
        $sessionId = $session->getSessionIdFromTimetableDailyId($timetableDailyId);
        $hasPopQuiz = $session->getHasPopQuizFromSessionId($sessionId);

        if ($feedback->checkIfNonDeletedAttendancePeriodIdExistsInFeedback($attendancePeriodId)) {
            $feedbackId = $feedback->getNonDeletedFeedbackIdFromAttendancePeriodId($attendancePeriodId);
            $isDeleted = 0;
            $iterator = 0;
            $queryListOfAttendancePeriodStudentList = "select attendance_period_student_list_id, student_id, student_is_present
            from attendance_period_student_list where attendance_period_id = $attendancePeriodId
            and is_deleted = $isDeleted;";
            $resultListOfAttendancePeriodStudentList = mysqli_query($this->con, $queryListOfAttendancePeriodStudentList);
            while ($row = mysqli_fetch_array($resultListOfAttendancePeriodStudentList)) {
                $attendancePeriodStudentListId = $row['attendance_period_student_list_id'];
                $studentId = $row['student_id'];
                $studentIsPresent = $row['student_is_present'];
                if ($studentIsPresent > 0) {
                    if ($feedback->checkIfStudentExistsInFeedbackFromFeedbackIdAndStudentId($feedbackId, $studentId)) {
                        $feedbackStudentListId = $feedback->getFeedbackStudentListIdFromStudentId($feedbackId, $studentId);
                        $isDeleted = 0;
                        if ($feedback->setIsDeletedFromFeedbackStudentListId($isDeleted, $feedbackStudentListId)) {
                            $iterator++;
                        }
                    } else {
                        if ($feedback->createStudentFeedbackStudentListId($feedbackId, $attendancePeriodStudentListId, $studentId)) {
                            $iterator++;
                        }
                    }

                    if($hasPopQuiz > 0){
                        if($quiz->checkStudentExistsInPopQuizNonDeletedFromSessionId($sessionId,$studentId)){
                            /*Do nothing*/
                        }else{
                            $quiz->addStudentInPopQuiz($sessionId,$studentId);
                        }
                    }
                } else {
                    if ($feedback->checkIfStudentExistsInFeedbackFromFeedbackIdAndStudentId($feedbackId, $studentId)) {
                        $feedbackStudentListId = $feedback->getFeedbackStudentListIdFromStudentId($feedbackId, $studentId);
                        $isDeleted = 1;
                        $feedback->setIsDeletedFromFeedbackStudentListId($isDeleted, $feedbackStudentListId);
                    } else {
                        /*Do nothing*/
                    }

                    if($hasPopQuiz > 0){
                        if($quiz->checkStudentExistsInPopQuizNonDeletedFromSessionId($sessionId,$studentId)){
                            $quiz->removeStudentInPopQuiz($sessionId,$studentId);
                        }else{
                            /*Do nothing*/
                        }
                    }
                }
            }
            $feedbackResultId = $feedback->getFeedbackResultIdFromFeedbackId($feedbackId);
            $feedback->setMaxValidVotesFromFeedbackResultId($iterator, $feedbackResultId);
        } else {
            $feedback->generateFeedbackListFromAttendancePeriodId($attendancePeriodId);
        }
    }

    public function checkFeedbackExpiry()
    {
        $feedback = new feedback();

        /*Remove isLive is useless same as is expired*/

        $fiveMinutesToTimeRightNow = getServerTimeComplete();
        $fiveMinutesToTimeRightNow = new DateTime($fiveMinutesToTimeRightNow);
        $fiveMinutesToTimeRightNow->modify('- 10 minutes');
        $fiveMinutesToTimeRightNow = $fiveMinutesToTimeRightNow->format("Y-m-d H:i:s.u");

        $expiryWarningSent = 0;
        $isDeleted = 0;
        $isExpired = 0;
        $queryListOfExpiringFeedback = "select feedback_id from feedback where is_deleted = $isDeleted 
        and is_expired = $isExpired and expiry_warning_sent = $expiryWarningSent
        and expiry_date >= '$fiveMinutesToTimeRightNow';";
        $resultListOfExpiringFeedback = mysqli_query($this->con, $queryListOfExpiringFeedback);
        while ($row = mysqli_fetch_array($resultListOfExpiringFeedback)) {
            $feedbackId = $row['feedback_id'];
            if ($feedback->setExpiryWarningSentFromFeedbackId(1, $feedbackId)) {
                $feedback->notifyStudentsWhoHaveNotSubmittedFeedbackOfExpiringIn10Minutes($feedbackId);
            }
        }

        $timeRightNow = getServerTimeComplete();
        $isExpired = 0;
        $isDeleted = 0;
        $queryListOfExpiredFeedback = "select feedback_id, expiry_warning_sent from feedback
        where is_deleted = $isDeleted and is_expired = $isExpired and expiry_date <= '$timeRightNow';";
        $resultListOfExpiredFeedback = mysqli_query($this->con, $queryListOfExpiredFeedback);
        while ($row = mysqli_fetch_array($resultListOfExpiredFeedback)) {
            $feedbackId = $row['feedback_id'];
            $expiryWarningSent = $row['expiry_warning_sent'];
            $isExpired = 1;
            if ($feedback->setIsExpiredFromFeedbackId($isExpired, $feedbackId)) {
                $isLive = 0;
                $feedback->setIsLiveFromFeedbackId($isLive, $feedbackId);
                $feedback->feedbackExpired($feedbackId);
            }

            if ($expiryWarningSent > 0) {
                /*Do nothing*/
            } else {
                $feedback->setExpiryWarningSentFromFeedbackId(1, $feedbackId);
            }
        }
    }

    private function feedbackExpired($feedbackId)
    {
        $feedback = new feedback();

        $feedbackResultId = $feedback->getFeedbackResultIdFromFeedbackId($feedbackId);
        $isDeleted = 0;
        $queryListOfStudentsFeedback = "select vote_charac from feedback_student_list 
        where feedback_id = $feedbackId and is_deleted = $isDeleted;";
        $resultListOfStudentsFeedback = mysqli_query($this->con, $queryListOfStudentsFeedback);
        while ($row = mysqli_fetch_array($resultListOfStudentsFeedback)) {
            $voteCharacter = $row['vote_charac'];
            $feedback->setMaxValidVotesToFeedbackResult($feedbackResultId);
            if ($feedback->getVoteCharacOutcomeFromVoteCharac($voteCharacter) > 0) {
                $feedback->setValidYesFromFeedbackResultId($feedbackResultId);
            } else {
                $feedback->setValidNoFromFeedbackResultId($feedbackResultId);
            }
        }
        $feedback->notifyTeacherOfFeedbackResult($feedbackId);
    }

    private function notifyStudentsWhoHaveNotSubmittedFeedbackOfExpiringIn10Minutes($feedbackId)
    {
        $student = new student();
        $guardian = new guardian();
        $user = new user();
        $subject = new subject();
        $timetable = new timetable();
        $session = new session();
        $teacher = new teacher();
        $school = new school();
        $attendance = new attendance();
        $chapter = new chapter();

        $isDeleted = 0;
        $userIsPrime = true;
        $typeId = "feedback_expiring";

        $teacherId = $this->getTeacherIdFromFeedbackId($feedbackId);
        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);

        $schoolId = $this->getSchoolIdFromFeedbackId($feedbackId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $sessionId = $this->getSessionIdFromFeedbackId($feedbackId);

        $subjectId = $this->getSubjectIdFromFeedbackId($feedbackId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

        $attendancePeriodId = $this->getAttendancePeriodIdFromFeedbackId($feedbackId);
        $timetableDailyId = $attendance->getTimetableDailyIdFromAttendancePeriodId($attendancePeriodId);

        $timeStart = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
        $timeStart = new DateTime($timeStart);
        $lectureDate = $timeStart->format('l, F j Y');
        $lectureTime = $timeStart->format('g i A');

        $contentTitle = "Feedback for the lecture of " . $subjectTitle . " is expiring in 10 minutes - Feedback expiring";
        $contentText = "Feedback for your " . $subjectTitle . " lecture conducted by " . $teacherName .
            " is expiring. Please leave a feedback as soon as possible.";

        $messageImageLink = "";

        if ($subject->getSubjectHasImageFromSubjectId($subjectId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $lines = array();


        $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
        if ($sessionCreated > 0) {
            $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
            $chapterId = $session->getChapterIdFromSessionId($sessionId);
            $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);

            $lines[0] = "Session title - " . $sessionTitle;
            $lines[1] = "Subject - " . $subjectTitle;
            $lines[2] = "Teacher - " . $teacherName;
            $lines[3] = "Chapter - " . $chapterTitle;
            $lines[4] = "Date - " . $lectureDate;
            $lines[5] = "Start time - " . $lectureTime;
        } else {
            $lines[0] = "Subject - " . $subjectTitle;
            $lines[1] = "Teacher - " . $teacherName;
            $lines[2] = "Date - " . $lectureDate;
            $lines[3] = "Start time - " . $lectureTime;
        }

        $queryListOfStudentsFeedback = "select student_id from feedback_student_list where feedback_id = $feedbackId and is_deleted = $isDeleted;";
        $resultListOfStudentsFeedback = mysqli_query($this->con, $queryListOfStudentsFeedback);
        while ($row = mysqli_fetch_array($resultListOfStudentsFeedback)) {
            $studentId = $row['student_id'];
            /*Check Student*/
            if ($student->getCanLeaveFeedbackFromStudentId($studentId) > 0) {
                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                if ($this->userExistsFeedbackPoll($feedbackId, $studentUserPrimeId, $studentId, $studentUserSubAccountType)) {
                    /*Do nothing*/
                } else {
                    $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
                    $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                        $contentText, $hasLargeIcon, $largeIconLink,
                        $messageImageLink, $lines, $studentUserId,
                        $userIsPrime, $studentUserPrimeId, $studentId,
                        $studentUserSubAccountType);
                }
            }
            /*Check Guardians*/
            $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
            $studentName = $student->getStudentNameFromStudentId($studentId);

            $contentText = "Feedback for " . $studentName . "'s' " . $subjectTitle . " lecture conducted by " .
                $teacherName . " is expiring. Please leave a feedback as soon as possible.";

            switch ($numberOfGuardians) {
                case 0: {
                    /* Do nothing */
                }
                    break;

                case 1: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                    if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianOneId) > 0) {
                        $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                        $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                        if ($this->userExistsFeedbackPoll($feedbackId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            /*Do nothing*/
                        } else {
                            $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                            $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                $contentText, $hasLargeIcon, $largeIconLink,
                                $messageImageLink, $lines, $guardianOneUserId,
                                $userIsPrime, $guardianOneUserPrimeId, $guardianOneId,
                                $guardianOneUserSubAccountType);
                        }
                    }
                }
                    break;

                case 2: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                    if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianOneId) > 0) {
                        $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                        $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                        if ($this->userExistsFeedbackPoll($feedbackId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            /*Do nothing*/
                        } else {
                            $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                            $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                $contentText, $hasLargeIcon, $largeIconLink,
                                $messageImageLink, $lines, $guardianOneUserId,
                                $userIsPrime, $guardianOneUserPrimeId, $guardianOneId,
                                $guardianOneUserSubAccountType);
                        }
                    }

                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                    if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianTwoId) > 0) {
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        if ($this->userExistsFeedbackPoll($feedbackId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                            /*Do nothing*/
                        } else {
                            $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                            $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                $contentText, $hasLargeIcon, $largeIconLink,
                                $messageImageLink, $lines, $guardianTwoUserId,
                                $userIsPrime, $guardianTwoUserPrimeId, $guardianTwoId,
                                $guardianTwoUserSubAccountType);
                        }
                    }
                }
                    break;

                case 3: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                    if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianOneId) > 0) {
                        $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                        $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                        if ($this->userExistsFeedbackPoll($feedbackId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            /*Do nothing*/
                        } else {
                            $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                            $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                $contentText, $hasLargeIcon, $largeIconLink,
                                $messageImageLink, $lines, $guardianOneUserId,
                                $userIsPrime, $guardianOneUserPrimeId, $guardianOneId,
                                $guardianOneUserSubAccountType);
                        }
                    }

                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                    if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianTwoId) > 0) {
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        if ($this->userExistsFeedbackPoll($feedbackId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                            /*Do nothing*/
                        } else {
                            $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                            $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                $contentText, $hasLargeIcon, $largeIconLink,
                                $messageImageLink, $lines, $guardianTwoUserId,
                                $userIsPrime, $guardianTwoUserPrimeId, $guardianTwoId,
                                $guardianTwoUserSubAccountType);
                        }
                    }

                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                    if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianThreeId) > 0) {
                        $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                        $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                        if ($this->userExistsFeedbackPoll($feedbackId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType)) {
                            /*Do nothing*/
                        } else {
                            $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                            $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                $contentText, $hasLargeIcon, $largeIconLink,
                                $messageImageLink, $lines, $guardianThreeUserId,
                                $userIsPrime, $guardianThreeUserPrimeId, $guardianThreeId,
                                $guardianThreeUserSubAccountType);
                        }
                    }
                }
                    break;

                case 4: {
                    $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                    if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianOneId) > 0) {
                        $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                        $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                        if ($this->userExistsFeedbackPoll($feedbackId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                            /*Do nothing*/
                        } else {
                            $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                            $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                $contentText, $hasLargeIcon, $largeIconLink,
                                $messageImageLink, $lines, $guardianOneUserId,
                                $userIsPrime, $guardianOneUserPrimeId, $guardianOneId,
                                $guardianOneUserSubAccountType);
                        }
                    }

                    $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                    if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianTwoId) > 0) {
                        $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                        $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                        if ($this->userExistsFeedbackPoll($feedbackId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                            /*Do nothing*/
                        } else {
                            $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                            $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                $contentText, $hasLargeIcon, $largeIconLink,
                                $messageImageLink, $lines, $guardianTwoUserId,
                                $userIsPrime, $guardianTwoUserPrimeId, $guardianTwoId,
                                $guardianTwoUserSubAccountType);
                        }
                    }

                    $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                    if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianThreeId) > 0) {
                        $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                        $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                        if ($this->userExistsFeedbackPoll($feedbackId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType)) {
                            /*Do nothing*/
                        } else {
                            $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                            $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                $contentText, $hasLargeIcon, $largeIconLink,
                                $messageImageLink, $lines, $guardianThreeUserId,
                                $userIsPrime, $guardianThreeUserPrimeId, $guardianThreeId,
                                $guardianThreeUserSubAccountType);
                        }
                    }

                    $guardianFourId = $guardian->getGuardianFourIdFromStudentId($studentId);
                    if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianFourId) > 0) {
                        $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                        $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                        if ($this->userExistsFeedbackPoll($feedbackId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType)) {
                            /*Do nothing*/
                        } else {
                            $guardianFourUserId = $user->getUserIdFromPrimeId($guardianFourUserPrimeId);
                            $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                $contentText, $hasLargeIcon, $largeIconLink,
                                $messageImageLink, $lines, $guardianFourUserId,
                                $userIsPrime, $guardianFourUserPrimeId, $guardianFourId,
                                $guardianFourUserSubAccountType);
                        }
                    }
                }
                    break;

                default: {
                    /* Do nothing */
                }
                    break;
            }
        }
    }

    public function checkAndNotifyStudentOfTodaysFeedback($schoolId, $studentId, $studentUserPrimeId, $studentUserSubAccountType)
    {
        $isLive = 1;
        $isDeleted = 0;
        $todayDate = getTodayDate();
        $student = new student();
        $session = new session();
        $subject = new subject();
        $teacher = new teacher();
        $user = new user();
        $attendance = new attendance();
        $timetable = new timetable();
        $school = new school();
        $chapter = new chapter();
        $guardian = new guardian();
        $userIsPrime = true;

        $typeId = "today_feedback";

        $schoolDivId = $student->getSchoolDivIdFromStudentId($studentId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $queryListStudentTodaysFeedback = "select feedback_id, subject_id, teacher_id, session_id from feedback 
                where is_deleted = $isDeleted and school_div_id = $schoolDivId
                and school_id = $schoolId and is_live = $isLive and feedback_date = '$todayDate' order by start_date desc;";

        $resultListStudentTodaysFeedback = mysqli_query($this->con, $queryListStudentTodaysFeedback);

        while ($row = mysqli_fetch_array($resultListStudentTodaysFeedback)) {
            $feedbackId = $row['feedback_id'];
            if ($this->studentExistsNonDeletedInFeedbackStudentList($feedbackId, $studentId)) {
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $sessionId = $row['session_id'];

                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $attendancePeriodId = $this->getAttendancePeriodIdFromFeedbackId($feedbackId);
                $timetableDailyId = $attendance->getTimetableDailyIdFromAttendancePeriodId($attendancePeriodId);

                $timeStart = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
                $timeStart = new DateTime($timeStart);
                $lectureDate = $timeStart->format('l, F j Y');
                $lectureTime = $timeStart->format('g i A');

                $contentTitle = "Feedback for today's lecture of " . $subjectTitle . " is now active - Today's feedback";
                $contentText = "Feedback for your " . $subjectTitle . " lecture conducted by " . $teacherName . " is active. 
                Please leave a feedback as soon as possible.";

                $messageImageLink = "";

                if ($subject->getSubjectHasImageFromSubjectId($subjectId) > 0) {
                    $hasLargeIcon = true;
                    $largeIconLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                } else {
                    $hasLargeIcon = false;
                    $largeIconLink = "";
                }

                $lines = array();

                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);
                if ($sessionCreated > 0) {
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);

                    $lines[0] = "Session title - " . $sessionTitle;
                    $lines[1] = "Subject - " . $subjectTitle;
                    $lines[2] = "Teacher - " . $teacherName;
                    $lines[3] = "Chapter - " . $chapterTitle;
                    $lines[4] = "Date - " . $lectureDate;
                    $lines[5] = "Start time - " . $lectureTime;
                } else {
                    $lines[0] = "Subject - " . $subjectTitle;
                    $lines[1] = "Teacher - " . $teacherName;
                    $lines[2] = "Date - " . $lectureDate;
                    $lines[3] = "Start time - " . $lectureTime;
                }

                /*Check Student*/
                if ($student->getCanLeaveFeedbackFromStudentId($studentId) > 0) {
                    if ($this->userExistsFeedbackPoll($feedbackId, $studentUserPrimeId, $studentId, $studentUserSubAccountType)) {
                        /*Do nothing*/
                    } else {
                        $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
                        $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                            $contentText, $hasLargeIcon, $largeIconLink,
                            $messageImageLink, $lines, $studentUserId,
                            $userIsPrime, $studentUserPrimeId, $studentId,
                            $studentUserSubAccountType);
                    }
                }
                /*Check Guardians*/
                $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
                $studentName = $student->getStudentNameFromStudentId($studentId);

                $contentText = "Feedback for " . $studentName . "'s " . $subjectTitle . " lecture conducted by " . $teacherName . " is active. 
                Please leave a feedback as soon as possible.";

                switch ($numberOfGuardians) {
                    case 0: {
                        /* Do nothing */
                    }
                        break;

                    case 1: {
                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianOneId) > 0) {
                            $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                            $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                            if ($this->userExistsFeedbackPoll($feedbackId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                                /*Do nothing*/
                            } else {
                                $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                    $contentText, $hasLargeIcon, $largeIconLink,
                                    $messageImageLink, $lines, $guardianOneUserId,
                                    $userIsPrime, $guardianOneUserPrimeId, $guardianOneId,
                                    $guardianOneUserSubAccountType);
                            }
                        }
                    }
                        break;

                    case 2: {
                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianOneId) > 0) {
                            $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                            $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                            if ($this->userExistsFeedbackPoll($feedbackId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                                /*Do nothing*/
                            } else {
                                $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                    $contentText, $hasLargeIcon, $largeIconLink,
                                    $messageImageLink, $lines, $guardianOneUserId,
                                    $userIsPrime, $guardianOneUserPrimeId, $guardianOneId,
                                    $guardianOneUserSubAccountType);
                            }
                        }

                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianTwoId) > 0) {
                            $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                            $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                            if ($this->userExistsFeedbackPoll($feedbackId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                                /*Do nothing*/
                            } else {
                                $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                    $contentText, $hasLargeIcon, $largeIconLink,
                                    $messageImageLink, $lines, $guardianTwoUserId,
                                    $userIsPrime, $guardianTwoUserPrimeId, $guardianTwoId,
                                    $guardianTwoUserSubAccountType);
                            }
                        }
                    }
                        break;

                    case 3: {
                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianOneId) > 0) {
                            $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                            $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                            if ($this->userExistsFeedbackPoll($feedbackId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                                /*Do nothing*/
                            } else {
                                $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                    $contentText, $hasLargeIcon, $largeIconLink,
                                    $messageImageLink, $lines, $guardianOneUserId,
                                    $userIsPrime, $guardianOneUserPrimeId, $guardianOneId,
                                    $guardianOneUserSubAccountType);
                            }
                        }

                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianTwoId) > 0) {
                            $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                            $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                            if ($this->userExistsFeedbackPoll($feedbackId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                                /*Do nothing*/
                            } else {
                                $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                    $contentText, $hasLargeIcon, $largeIconLink,
                                    $messageImageLink, $lines, $guardianTwoUserId,
                                    $userIsPrime, $guardianTwoUserPrimeId, $guardianTwoId,
                                    $guardianTwoUserSubAccountType);
                            }
                        }

                        $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                        if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianThreeId) > 0) {
                            $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                            $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                            if ($this->userExistsFeedbackPoll($feedbackId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType)) {
                                /*Do nothing*/
                            } else {
                                $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                    $contentText, $hasLargeIcon, $largeIconLink,
                                    $messageImageLink, $lines, $guardianThreeUserId,
                                    $userIsPrime, $guardianThreeUserPrimeId, $guardianThreeId,
                                    $guardianThreeUserSubAccountType);
                            }
                        }
                    }
                        break;

                    case 4: {
                        $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                        if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianOneId) > 0) {
                            $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                            $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                            if ($this->userExistsFeedbackPoll($feedbackId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType)) {
                                /*Do nothing*/
                            } else {
                                $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                    $contentText, $hasLargeIcon, $largeIconLink,
                                    $messageImageLink, $lines, $guardianOneUserId,
                                    $userIsPrime, $guardianOneUserPrimeId, $guardianOneId,
                                    $guardianOneUserSubAccountType);
                            }
                        }

                        $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                        if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianTwoId) > 0) {
                            $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                            $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                            if ($this->userExistsFeedbackPoll($feedbackId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType)) {
                                /*Do nothing*/
                            } else {
                                $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                    $contentText, $hasLargeIcon, $largeIconLink,
                                    $messageImageLink, $lines, $guardianTwoUserId,
                                    $userIsPrime, $guardianTwoUserPrimeId, $guardianTwoId,
                                    $guardianTwoUserSubAccountType);
                            }
                        }

                        $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                        if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianThreeId) > 0) {
                            $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                            $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                            if ($this->userExistsFeedbackPoll($feedbackId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType)) {
                                /*Do nothing*/
                            } else {
                                $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                    $contentText, $hasLargeIcon, $largeIconLink,
                                    $messageImageLink, $lines, $guardianThreeUserId,
                                    $userIsPrime, $guardianThreeUserPrimeId, $guardianThreeId,
                                    $guardianThreeUserSubAccountType);
                            }
                        }

                        $guardianFourId = $guardian->getGuardianFourIdFromStudentId($studentId);
                        if ($guardian->getCanLeaveFeedbackFromGuardianId($guardianFourId) > 0) {
                            $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                            $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                            if ($this->userExistsFeedbackPoll($feedbackId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType)) {
                                /*Do nothing*/
                            } else {
                                $guardianFourUserId = $user->getUserIdFromPrimeId($guardianFourUserPrimeId);
                                $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                    $contentText, $hasLargeIcon, $largeIconLink,
                                    $messageImageLink, $lines, $guardianFourUserId,
                                    $userIsPrime, $guardianFourUserPrimeId, $guardianFourId,
                                    $guardianFourUserSubAccountType);
                            }
                        }
                    }
                        break;

                    default: {
                        /* Do nothing */
                    }
                        break;
                }
            }
        }
    }

    private function notifyFeedbackChatUsersNewChatMessage($feedbackDoubtChatId, $feedbackChatUserId, $messageType, $message,
                                                           $lastMessage, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $activitySubTag = "feedback_doubt_chat_id_" . $feedbackDoubtChatId;
        $chatTitle = $this->getTitleFromFeedbackDoubtChatId($feedbackDoubtChatId);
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

        $queryListOfChatUsers = "select mute_by_user, feedback_chat_user_id, user_prime_id, user_account_id, user_sub_account_type 
        from feedback_chat_users where feedback_doubt_chat_id = $feedbackDoubtChatId order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $muteByUser = $row['mute_by_user'];
            if ($muteByUser > 0) {
                /*Do nothing*/
            } else {
                $currentFeedbackChatUserId = $row['feedback_chat_user_id'];
                if ($feedbackChatUserId == $currentFeedbackChatUserId) {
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


    private function notifyFeedbackChatUserOfBeingClosedByUser($feedbackDoubtChatId, $feedbackChatUserId,
                                                               $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();

        $typeId = "feedback_closed";

        $schoolId = $user->getSchoolIdFromUserPrimeId($userPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $chatTitle = $this->getTitleFromFeedbackDoubtChatId($feedbackDoubtChatId);
        $closedByUserName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitle = "Feedback doubt is closed - " . $chatTitle;
        $contentText = $closedByUserName . " has closed the feedback doubt titled ' " . $chatTitle . " '.";

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType)) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $queryListOfChatUsers = "select mute_by_user, feedback_chat_user_id, user_prime_id, user_account_id, user_sub_account_type 
        from feedback_chat_users where feedback_doubt_chat_id = $feedbackDoubtChatId order by date_created;";
        $resultListOfChatUsers = mysqli_query($this->con, $queryListOfChatUsers);
        while ($row = mysqli_fetch_array($resultListOfChatUsers)) {
            $muteByUser = $row['mute_by_user'];
            if ($muteByUser > 0) {
                /*Do nothing*/
            } else {
                $currentFeedbackChatUserId = $row['feedback_chat_user_id'];
                if ($feedbackChatUserId == $currentFeedbackChatUserId) {
                    /*Do nothing */
                } else {
                    $chatUserPrimeId = $row['user_prime_id'];
                    $chatUserAccountId = $row['user_account_id'];
                    $chatUserSubAccountType = $row['user_sub_account_type'];
                    $chatUserUserId = $user->getUserIdFromPrimeId($chatUserPrimeId);
                    $currentUserIsPrime = true;

                    $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                        $contentText, $hasLargeIcon, $largeIconLink,
                        $messageHasImage, $messageImageLink, $chatUserUserId,
                        $currentUserIsPrime, $chatUserPrimeId, $chatUserAccountId,
                        $chatUserSubAccountType);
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
        $typeId = "new_feedback_doubt_chat_message";
        $user = new user();
        $school = new school();

        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Fd";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $lines = array();
        $groupTag = "feedback";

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


    private function notifyTeacherOfFeedbackResult($feedbackId)
    {
        $teacher = new teacher();
        $user = new user();
        $school = new school();
        $division = new division();
        $subject = new subject();
        $attendance = new attendance();
        $timetable = new timetable();
        $session = new session();

        $typeId = "feedback_result";
        $userIsPrime = true;

        $teacherId = $this->getTeacherIdFromFeedbackId($feedbackId);
        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
        $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);
        $schoolId = $user->getSchoolIdFromUserPrimeId($teacherUserPrimeId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $schoolDivId = $this->getSchoolDivIdFromFeedbackId($feedbackId);
        $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

        $sessionId = $this->getSessionIdFromFeedbackId($feedbackId);
        $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);

        $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
        if ($schoolDivHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $subjectId = $this->getSubjectIdFromFeedbackId($feedbackId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

        $maxValidVote = $this->getMaxValidVotesFromFeedbackId($feedbackId);
        $validYes = $this->getValidYesFromFeedbackId($feedbackId);

        if ($validYes > 0 && $maxValidVote > 0) {
            $percentage = ($validYes / $maxValidVote) * 100;
            $percentage = round($percentage);
        } else {
            $percentage = 0;
        }

        $numberOfDoubts = $this->getNumberOfFeedbackDoubtsFromFeedbackId($feedbackId);

        $hasActiveDoubts = $this->feedbackHasActiveDoubtsFromFeedbackId($feedbackId);
        if ($hasActiveDoubts) {
            $numberOfFeedbackActiveDoubts = $this->getNumberOfFeedbackActiveDoubtsFromFeedbackId($feedbackId);
        } else {
            $numberOfFeedbackActiveDoubts = 0;
        }

        $attendancePeriodId = $this->getAttendancePeriodIdFromFeedbackId($feedbackId);
        $timetableDailyId = $attendance->getTimetableDailyIdFromAttendancePeriodId($attendancePeriodId);

        $timeStart = $timetable->getStartTimeFromTimetableDailyId($timetableDailyId);
        $timeStart = new DateTime($timeStart);
        $lectureDate = $timeStart->format('l, F j Y');
        $lectureTime = $timeStart->format('g i A');

        $contentTitle = $percentage . " % of the class understood your lecture - Feedback Result";
        $contentText = "Your " . $subjectTitle . " lecture in division " . $schoolDivName . " had a feedback result of " . $percentage . "%";

        $messageImageLink = "";

        $lines = array();
        $lines[0] = $contentTitle;
        $lines[1] = "Result - " . $percentage;
        $lines[2] = "Number of doubts - " . $numberOfDoubts;
        $lines[3] = "Number of active doubts - " . $numberOfFeedbackActiveDoubts;
        $lines[4] = "Session title - " . $sessionTitle;
        $lines[5] = "Subject - " . $subjectTitle;
        $lines[6] = "Division - " . $schoolDivName;
        $lines[7] = "Date - " . $lectureDate;
        $lines[8] = "Start time - " . $lectureTime;

        $this->sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageImageLink, $lines, $teacherUserId,
            $userIsPrime, $teacherUserPrimeId, $teacherId,
            $teacherUserSubAccountType);
    }

    private function sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                                            $contentText, $hasLargeIcon, $largeIconLink,
                                            $messageHasImage, $messageImageLink, $userId,
                                            $userIsPrime, $userPrimeId, $userAccountId,
                                            $userSubAccountType)
    {
        /* SMS NOT SENT */
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Fd";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $lines = array();
        $groupTag = "feedback";

        if ($messageHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $messageImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = "";

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
            $userId, $userPrimeId, $userAccountId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function sendNotificationInBoxStyle($typeId, $schoolId, $schoolTitle, $contentTitle,
                                                $contentText, $hasLargeIcon, $largeIconLink,
                                                $messageImageLink, $lines, $userId,
                                                $userIsPrime, $userPrimeId, $userAccountId,
                                                $userSubAccountType)
    {
        /* SMS NOT SENT */
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Fd";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $groupTag = "feedback";

        $notificationType = 3; // inbox-style
        $imageLink = $messageImageLink;

        $bigText = "";

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
            $userId, $userPrimeId, $userAccountId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function checkIfNonDeletedAttendancePeriodIdExistsInFeedback($attendancePeriodId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT feedback_id FROM feedback WHERE attendance_period_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $attendancePeriodId, $isDeleted);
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

    private function checkIfStudentExistsInFeedbackFromFeedbackIdAndStudentId($feedbackId, $studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT feedback_id FROM feedback_student_list WHERE feedback_id = ? AND student_id = ?;");
            $stmt->bind_param("ii", $feedbackId, $studentId);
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

    private function getMuteByUserFromFeedbackChatUserId($feedbackChatUserId)
    {
        try {
            $stmt = $this->con->prepare("SELECT mute_by_user FROM feedback_chat_users 
            WHERE feedback_chat_user_id = ?;");
            $stmt->bind_param("i", $feedbackChatUserId);
            if ($stmt->execute()) {
                $stmt->bind_result($muteByUser);
                $stmt->fetch();
                $stmt->close();
                return $muteByUser;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualFeedbackChat($feedbackDoubtId, $userPrimeId,
                                              $userAccountId, $userSubAccountType)
    {
        try {
            $queryIndividualFeedbackChat = "select title, description, feedback_id, room, is_closed,
            created_by_feedback_chat_user_id, subject_id,
            closed_by_feedback_chat_user_id, date_created, date_modified 
            from feedback_doubt_chat where feedback_doubt_chat_id = $feedbackDoubtId;";
            $responseIndividualFeedbackChat = array();

            $teacher = new teacher();
            $feedback = new feedback();
            $session = new session();
            $subject = new subject();
            $chapter = new chapter();
            $user = new user();

            $resultIndividualFeedbackChat = mysqli_query($this->con, $queryIndividualFeedbackChat);
            while ($row = mysqli_fetch_array($resultIndividualFeedbackChat)) {
                $feedbackId = $row['feedback_id'];
                $doubtTitle = $row['title'];
                $doubtDescription = $row['description'];
                $subjectId = $row['subject_id'];
                $isClosed = $row['is_closed'];
                $feedbackDoubtRoom = $row['room'];

                $createdByFeedbackChatUserId = $row['created_by_feedback_chat_user_id'];
                $closedByFeedbackChatUserId = $row['closed_by_feedback_chat_user_id'];

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                $sessionId = $feedback->getSessionIdFromFeedbackId($feedbackId);
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                $createdByUserAccountId = $feedback->getUserAccountIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserPrimeId = $feedback->getUserPrimeIdFromFeedbackChatUserId($createdByFeedbackChatUserId);
                $createdByUserSubAccountType = $feedback->getUserSubAccountTypeFromFeedbackChatUserId($createdByFeedbackChatUserId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId,
                    $createdByUserSubAccountType);
                if ($createdByUserHasImage > 0) {
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                } else {
                    $createdByUserImageLink = "";
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId,
                        $createdByUserSubAccountType);
                }

                if ($isClosed > 0) {
                    $closedByUserAccountId = $feedback->getUserAccountIdFromFeedbackChatUserId($closedByFeedbackChatUserId);
                    $closedByUserPrimeId = $feedback->getUserPrimeIdFromFeedbackChatUserId($closedByFeedbackChatUserId);
                    $closedByUserSubAccountType = $feedback->getUserSubAccountTypeFromFeedbackChatUserId($closedByFeedbackChatUserId);

                    $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId,
                        $closedByUserSubAccountType);
                    $closedByUserHasImage = $user->getOfficialUserHasPic($closedByUserPrimeId, $closedByUserAccountId,
                        $closedByUserSubAccountType);
                    if ($closedByUserHasImage > 0) {
                        $closedByUserImageLink = $user->getOfficialUserPic($closedByUserPrimeId, $closedByUserAccountId,
                            $closedByUserSubAccountType);
                        $closedByUserAbb = "";
                    } else {
                        $closedByUserImageLink = "";
                        $closedByUserAbb = $user->getOfficialUserAbb($closedByUserPrimeId, $closedByUserAccountId,
                            $closedByUserSubAccountType);
                    }
                } else {
                    $closedByUserName = "";
                    $closedByUserHasImage = 0;
                    $closedByUserImageLink = "";
                    $closedByUserAbb = "";
                    $closedByUserSubAccountType = "";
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

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                    $sessionDescription = $session->getSessionDescriptionFromSessionId($sessionId);
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterDescription = $chapter->getChapterDescriptionFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                } else {
                    $sessionTitle = "";
                    $sessionDescription = "";
                    $chapterTitle = "";
                    $chapterDescription = "";
                    $chapterPosition = "";
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                if ($feedback->userExistsFeedbackChat($feedbackDoubtId, $userPrimeId,
                    $userAccountId, $userSubAccountType)
                ) {
                    $feedbackChatUserId = $feedback->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtId, $userPrimeId,
                        $userAccountId, $userSubAccountType);
                    $isMute = $feedback->getMuteByUserFromFeedbackChatUserId($feedbackChatUserId);
                } else {
                    $isMute = 0;
                }

                $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
                switch ($userAccountType) {
                    case "student":
                    case "guardian": {
                        $teacherId = $feedback->getTeacherIdFromFeedbackId($feedbackId);
                        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                        $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                        if ($teacherHasImage > 0) {
                            $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                            $teacherAbb = "";
                        } else {
                            $teacherImageLink = "";
                            $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                        }

                        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                        $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);
                        $teacherUserOnline = $user->getUserOnlineFromUserId($teacherUserId);
                        if ($teacherUserOnline > 0) {
                            $teacherUserLastSeen = "Online";
                        } else {
                            $teacherUserLastSeen = $user->getUserLastSeen($teacherUserId);
                        }

                        if ($feedback->userExistsFeedbackPoll($feedbackId, $userPrimeId,
                            $userAccountId, $userSubAccountType)
                        ) {
                            $pollSubmitted = 1;
                            $feedbackPollId = $feedback->getFeedbackPollIdFromUserPrimeId($feedbackId, $userPrimeId,
                                $userAccountId, $userSubAccountType);
                            $vote = $feedback->getVoteFromFeedbackPollId($feedbackPollId);
                        } else {
                            $pollSubmitted = 0;
                            $vote = 0;
                        }

                        $feedbackOppositeUserName = $teacherName;
                        $feedbackOppositeUserAbb = $teacherAbb;
                        $feedbackOppositeUserHasImage = $teacherHasImage;
                        $feedbackOppositeUserImageLink = $teacherImageLink;
                        $feedbackOppositeUserSubAccountType = "Teacher";
                        $feedbackOppositeUserOnline = $teacherUserOnline;
                        $feedbackOppositeUserLastSeen = $teacherUserLastSeen;

                        $responseIndividualFeedbackChat = array(
                            '1' => $feedbackDoubtId,
                            '2' => $feedbackId,
                            '3' => $doubtTitle,
                            '4' => $doubtDescription,
                            '5' => $isClosed,
                            '6' => $feedbackDoubtRoom,
                            '7' => $sessionCreated,

                            '8' => $createdByUserName,
                            '9' => $createdByUserSubAccountType,
                            'a' => $createdByUserHasImage,
                            'b' => $createdByUserImageLink,
                            'c' => $createdByUserAbb,

                            'd' => $closedByUserName,
                            'e' => $closedByUserSubAccountType,
                            'f' => $closedByUserHasImage,
                            'g' => $closedByUserImageLink,
                            'h' => $closedByUserAbb,

                            'i' => $subjectTitle,
                            'j' => $subjectHasImage,
                            'k' => $subjectImageLink,
                            'l' => $subjectAbb,

                            'm' => $sessionTitle,
                            'n' => $sessionDescription,
                            'o' => $chapterTitle,
                            'p' => $chapterDescription,
                            'q' => $chapterPosition,

                            'r' => $pollSubmitted,
                            's' => $vote,
                            't' => $feedbackOppositeUserName,
                            'u' => $feedbackOppositeUserAbb,
                            'v' => $feedbackOppositeUserHasImage,
                            'w' => $feedbackOppositeUserImageLink,
                            'x' => $feedbackOppositeUserSubAccountType,
                            'y' => $feedbackOppositeUserOnline,
                            'z' => $feedbackOppositeUserLastSeen,

                            'a1' => $dateCreated,
                            'a2' => $dateModified,
                            'a3' => $isMute,
                            'a4' => $sessionNumber
                        );
                    }
                        break;

                    case "teacher": {
                        $createdByUserId = $user->getUserIdFromPrimeId($createdByUserPrimeId);
                        $createdByUserOnline = $user->getUserOnlineFromUserId($createdByUserId);
                        if ($createdByUserOnline > 0) {
                            $createdByUserLastSeen = "Online";
                        } else {
                            $createdByUserLastSeen = $user->getUserLastSeen($createdByUserId);
                        }


                        if ($feedback->userExistsFeedbackPoll($feedbackId, $createdByUserPrimeId,
                            $createdByUserAccountId, $createdByUserSubAccountType)
                        ) {
                            $pollSubmitted = 1;
                            $feedbackPollId = $feedback->getFeedbackPollIdFromUserPrimeId($feedbackId, $createdByUserPrimeId,
                                $createdByUserAccountId, $createdByUserSubAccountType);
                            $vote = $feedback->getVoteFromFeedbackPollId($feedbackPollId);
                        } else {
                            $pollSubmitted = 0;
                            $vote = 0;
                        }

                        $feedbackOppositeUserName = $createdByUserName;
                        $feedbackOppositeUserAbb = $createdByUserAbb;
                        $feedbackOppositeUserHasImage = $createdByUserHasImage;
                        $feedbackOppositeUserImageLink = $createdByUserImageLink;
                        $feedbackOppositeUserSubAccountType = $createdByUserSubAccountType;
                        $feedbackOppositeUserOnline = $createdByUserOnline;
                        $feedbackOppositeUserLastSeen = $createdByUserLastSeen;

                        $responseIndividualFeedbackChat = array(
                            '1' => $feedbackDoubtId,
                            '2' => $feedbackId,
                            '3' => $doubtTitle,
                            '4' => $doubtDescription,
                            '5' => $isClosed,
                            '6' => $feedbackDoubtRoom,
                            '7' => $sessionCreated,

                            '8' => $createdByUserName,
                            '9' => $createdByUserSubAccountType,
                            'a' => $createdByUserHasImage,
                            'b' => $createdByUserImageLink,
                            'c' => $createdByUserAbb,

                            'd' => $closedByUserName,
                            'e' => $closedByUserSubAccountType,
                            'f' => $closedByUserHasImage,
                            'g' => $closedByUserImageLink,
                            'h' => $closedByUserAbb,

                            'i' => $subjectTitle,
                            'j' => $subjectHasImage,
                            'k' => $subjectImageLink,
                            'l' => $subjectAbb,

                            'm' => $sessionTitle,
                            'n' => $sessionDescription,
                            'o' => $chapterTitle,
                            'p' => $chapterDescription,
                            'q' => $chapterPosition,

                            'r' => $pollSubmitted,
                            's' => $vote,
                            't' => $feedbackOppositeUserName,
                            'u' => $feedbackOppositeUserAbb,
                            'v' => $feedbackOppositeUserHasImage,
                            'w' => $feedbackOppositeUserImageLink,
                            'x' => $feedbackOppositeUserSubAccountType,
                            'y' => $feedbackOppositeUserOnline,
                            'z' => $feedbackOppositeUserLastSeen,

                            'a1' => $dateCreated,
                            'a2' => $dateModified,
                            'a3' => $isMute,
                            'a4' => $sessionNumber
                        );
                    }
                        break;
                }
            }

            if (isset($responseIndividualFeedbackChat)) {
                return $responseIndividualFeedbackChat;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setMaxValidVotesFromFeedbackResultId($iterator, $feedbackResultId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE feedback_results SET max_valid_votes = ?,
            date_modified = ? WHERE feedback_results.feedback_result_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $iterator, $dateModified, $feedbackResultId);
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

    public function listOfStudentFeedbackDoubts($userAccountId)
    {
        try {
            $user = new user();
            $todayDate = getTodayDate();
            $teacher = new teacher();
            $subject = new subject();
            $chapter = new chapter();
            $session = new session();
            $student = new student();
            $feedback = new feedback();
            $division = new division();

            $responseDoubts = array();

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($userAccountId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($userAccountId);
            $schoolDivId = $student->getSchoolDivIdFromStudentId($userAccountId);
            $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

            /*Today doubts*/
            $isCreator = 1;
            $isToday = 1;
            $queryListTodayDoubtsFeedback = "select feedback_doubt_chat_id, feedback_chat_user_id, 
            date_created from feedback_chat_users where is_creator = $isCreator 
            and user_prime_id = $studentUserPrimeId and user_account_id = $userAccountId and user_sub_account_type = 
            '$studentUserSubAccountType' and date_created > '$todayDate' order by date_created desc;";
            $resultListTodayDoubtsFeedback = mysqli_query($this->con, $queryListTodayDoubtsFeedback);
            while ($row = mysqli_fetch_array($resultListTodayDoubtsFeedback)) {
                $feedbackDoubtChatId = $row['feedback_doubt_chat_id'];
                $dateCreated = $row['date_created'];
                $dateCreated = getTimeAgo($dateCreated);
                $feedbackDoubtIsClosed = $this->getIsClosedFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $feedbackId = $this->getFeedbackIdFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $subjectId = $this->getSubjectIdFromFeedbackId($feedbackId);
                $teacherId = $this->getTeacherIdFromFeedbackId($feedbackId);
                $sessionId = $this->getSessionIdFromFeedbackId($feedbackId);
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                $feedbackDoubtRoom = $this->getRoomFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $feedbackDoubtTitle = $this->getTitleFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $feedbackDoubtDescription = $this->getDescriptionFromFeedbackDoubtChatId($feedbackDoubtChatId);

                $totalMessageCount = $this->getTotalMessageCountFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $studentUserPrimeId,
                    $userAccountId, $studentUserSubAccountType);
                $messageReadCount = $this->getMessageReadCountFromFeedbackChatUserId($feedbackChatUserId);
                $messageUnreadCount = $totalMessageCount - $messageReadCount;


                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);
                $teacherIsOnline = $user->isUserOnline($teacherUserId);
                if ($teacherIsOnline) {
                    $teacherIsOnline = 1;
                } else {
                    $teacherIsOnline = 0;
                }

                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                } else {
                    $chapterTitle = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                }

                $lastMessage = $this->getLastMessageFromFeedbackDoubtChatId($feedbackDoubtChatId);

                if ($feedbackDoubtIsClosed > 0) {
                    $closedByFeedbackChatUserId = $feedback->getClosedByFeedbackChatUserIdFromFeedbackDoubtChatId($feedbackDoubtChatId);
                    $closedByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($closedByFeedbackChatUserId);
                    $closedByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($closedByFeedbackChatUserId);
                    $closedByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($closedByFeedbackChatUserId);

                    if ($studentUserPrimeId == $closedByUserPrimeId) {
                        $closedByUserName = "Student";
                    } else {
                        $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                    }
                } else {
                    $closedByUserName = "";
                }

                array_push($responseDoubts, array(
                    '1' => $feedbackDoubtChatId,
                    '2' => $sessionCreated,
                    '3' => $sessionNumber,
                    '4' => $sessionTitle,
                    '5' => $feedbackDoubtTitle,
                    '6' => $feedbackDoubtRoom,
                    '7' => $lastMessage,
                    '8' => $teacherUserSubAccountType,
                    '9' => $teacherHasImage,
                    'a' => $teacherImageLink,
                    'b' => $teacherName,
                    'c' => $teacherAbb,

                    'd' => $chapterTitle,
                    'e' => $chapterPosition,
                    'f' => $subjectTitle,
                    'g' => $schoolDivName,

                    'h' => $messageUnreadCount,
                    'i' => $teacherIsOnline,
                    'j' => $feedbackDoubtDescription,
                    'k' => $feedbackDoubtIsClosed,
                    'l' => $closedByUserName,
                    'm' => $dateCreated,
                    'n' => $isToday
                ));
            }

            /*Open / closed Doubts*/
            $isCreator = 1;
            $isToday = 0;
            $queryListOpenDoubtsFeedback = "select feedback_doubt_chat_id, feedback_chat_user_id, 
            date_created from feedback_chat_users where is_creator = $isCreator 
            and user_prime_id = $studentUserPrimeId and user_account_id = $userAccountId and user_sub_account_type = 
            '$studentUserSubAccountType' and date_created < '$todayDate' order by date_created desc;";
            $resultListOpenDoubtsFeedback = mysqli_query($this->con, $queryListOpenDoubtsFeedback);
            while ($row = mysqli_fetch_array($resultListOpenDoubtsFeedback)) {
                $feedbackDoubtChatId = $row['feedback_doubt_chat_id'];
                $dateCreated = $row['date_created'];
                $dateCreated = getTimeAgo($dateCreated);
                $feedbackDoubtIsClosed = $this->getIsClosedFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $feedbackId = $this->getFeedbackIdFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $subjectId = $this->getSubjectIdFromFeedbackId($feedbackId);
                $teacherId = $this->getTeacherIdFromFeedbackId($feedbackId);
                $sessionId = $this->getSessionIdFromFeedbackId($feedbackId);
                $sessionCreated = $session->getSessionCreatedFromSessionId($sessionId);

                $feedbackDoubtRoom = $this->getRoomFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $feedbackDoubtTitle = $this->getTitleFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $feedbackDoubtDescription = $this->getDescriptionFromFeedbackDoubtChatId($feedbackDoubtChatId);

                $totalMessageCount = $this->getTotalMessageCountFromFeedbackDoubtChatId($feedbackDoubtChatId);
                $feedbackChatUserId = $this->getFeedbackChatUserIdFromUserPrimeId($feedbackDoubtChatId, $studentUserPrimeId,
                    $userAccountId, $studentUserSubAccountType);
                $messageReadCount = $this->getMessageReadCountFromFeedbackChatUserId($feedbackChatUserId);
                $messageUnreadCount = $totalMessageCount - $messageReadCount;


                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);
                $teacherIsOnline = $user->isUserOnline($teacherUserId);
                if ($teacherIsOnline) {
                    $teacherIsOnline = 1;
                } else {
                    $teacherIsOnline = 0;
                }

                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherHasImage = $user->getOfficialUserHasPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherImageLink = $user->getOfficialUserPic($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherAbb = $user->getOfficialUserAbb($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
                $teacherName = $user->getOfficialUserName($teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);

                $sessionNumber = $session->getSessionNumberFromSessionId($sessionId);

                if ($sessionCreated > 0) {
                    $chapterId = $session->getChapterIdFromSessionId($sessionId);
                    $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                    $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);
                    $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);
                } else {
                    $chapterTitle = "";
                    $chapterPosition = 0;
                    $sessionTitle = "";
                }

                $lastMessage = $this->getLastMessageFromFeedbackDoubtChatId($feedbackDoubtChatId);

                if ($feedbackDoubtIsClosed > 0) {
                    $closedByFeedbackChatUserId = $feedback->getClosedByFeedbackChatUserIdFromFeedbackDoubtChatId($feedbackDoubtChatId);
                    $closedByUserPrimeId = $this->getUserPrimeIdFromFeedbackChatUserId($closedByFeedbackChatUserId);
                    $closedByUserAccountId = $this->getUserAccountIdFromFeedbackChatUserId($closedByFeedbackChatUserId);
                    $closedByUserSubAccountType = $this->getUserSubAccountTypeFromFeedbackChatUserId($closedByFeedbackChatUserId);

                    if ($studentUserPrimeId == $closedByUserPrimeId) {
                        $closedByUserName = "Student";
                    } else {
                        $closedByUserName = $user->getOfficialUserName($closedByUserPrimeId, $closedByUserAccountId, $closedByUserSubAccountType);
                    }
                } else {
                    $closedByUserName = "";
                }

                array_push($responseDoubts, array(
                    '1' => $feedbackDoubtChatId,
                    '2' => $sessionCreated,
                    '3' => $sessionNumber,
                    '4' => $sessionTitle,
                    '5' => $feedbackDoubtTitle,
                    '6' => $feedbackDoubtRoom,
                    '7' => $lastMessage,
                    '8' => $teacherUserSubAccountType,
                    '9' => $teacherHasImage,
                    'a' => $teacherImageLink,
                    'b' => $teacherName,
                    'c' => $teacherAbb,

                    'd' => $chapterTitle,
                    'e' => $chapterPosition,
                    'f' => $subjectTitle,
                    'g' => $schoolDivName,

                    'h' => $messageUnreadCount,
                    'i' => $teacherIsOnline,
                    'j' => $feedbackDoubtDescription,
                    'k' => $feedbackDoubtIsClosed,
                    'l' => $closedByUserName,
                    'm' => $dateCreated,
                    'n' => $isToday
                ));
            }

            if ((isset($responseDoubts))) {
                return $responseDoubts;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGuardianFeedbackDoubts($userAccountId)
    {

    }

    public function listOfTeacherSubjectFeedbackDoubts($teacherId, $selectId)
    {

    }

    public function listOfSchoolFeedbackDoubts($schoolId)
    {

    }

    public function listOfClassFeedbackDoubts($schoolId, $selectId)
    {

    }

    public function listOfDivisionFeedbackDoubts($schoolId, $selectId)
    {

    }

    public function listOfStudentSubjectFeedbackDoubts($selectId, $subjectId)
    {

    }

    public function listOfSubjectFeedbackDoubts($schoolId, $selectId)
    {

    }

    public function listOfTeacherDivisionFeedbackDoubts($teacherId, $selectId)
    {

    }

    private function getTotalNumberOfLecturesFromTeacherId($userAccountId)
    {
        try {
            $feedback = new feedback();

            $isDeleted = 0;
            $totalVotes = 0;

            $queryListOfFeedback = "select feedback_id from feedback 
            where teacher_id = $userAccountId and is_deleted = $isDeleted;";
            $resultListOfFeedback = mysqli_query($this->con, $queryListOfFeedback);
            while ($row = mysqli_fetch_array($resultListOfFeedback)) {
                $feedbackId = $row['feedback_id'];
                $currentValidVotes = $feedback->getMaxValidVotesFromFeedbackId($feedbackId);
                $totalVotes = $totalVotes + $currentValidVotes;
            }
            return $totalVotes;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfYesLecturesFromTeacherId($userAccountId)
    {
        try {
            $feedback = new feedback();

            $isDeleted = 0;
            $totalVotes = 0;

            $queryListOfFeedback = "select feedback_id from feedback 
            where teacher_id = $userAccountId and is_deleted = $isDeleted;";
            $resultListOfFeedback = mysqli_query($this->con, $queryListOfFeedback);
            while ($row = mysqli_fetch_array($resultListOfFeedback)) {
                $feedbackId = $row['feedback_id'];
                $currentValidVotes = $feedback->getValidYesFromFeedbackId($feedbackId);
                $totalVotes = $totalVotes + $currentValidVotes;
            }
            return $totalVotes;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfActiveDoubtsFromTeacherId($userAccountId)
    {
        try {
            $isClosed = 0;
            $iterator = 0;

            $queryListOfFeedback = "select feedback_id from feedback_doubt_chat 
            where teacher_id = $userAccountId and is_closed = $isClosed;";
            $resultListOfFeedback = mysqli_query($this->con, $queryListOfFeedback);
            while ($row = mysqli_fetch_array($resultListOfFeedback)) {
                $iterator++;
            }
            return $iterator;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfDoubtsFromTeacherId($userAccountId)
    {
        try {
            $iterator = 0;

            $queryListOfFeedback = "select feedback_id from feedback_doubt_chat 
            where teacher_id = $userAccountId;";
            $resultListOfFeedback = mysqli_query($this->con, $queryListOfFeedback);
            while ($row = mysqli_fetch_array($resultListOfFeedback)) {
                $iterator++;
            }
            return $iterator;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfLecturesFromTeacherIdAndSubjectId($userAccountId, $subjectId)
    {
        try {
            $feedback = new feedback();

            $isDeleted = 0;
            $totalVotes = 0;

            $queryListOfFeedback = "select feedback_id from feedback 
            where teacher_id = $userAccountId and is_deleted = $isDeleted and subject_id = $subjectId;";
            $resultListOfFeedback = mysqli_query($this->con, $queryListOfFeedback);
            while ($row = mysqli_fetch_array($resultListOfFeedback)) {
                $feedbackId = $row['feedback_id'];
                $currentValidVotes = $feedback->getMaxValidVotesFromFeedbackId($feedbackId);
                $totalVotes = $totalVotes + $currentValidVotes;
            }
            return $totalVotes;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfYesLecturesFromTeacherIdAndSubjectId($userAccountId, $subjectId)
    {
        try {
            $feedback = new feedback();

            $isDeleted = 0;
            $totalVotes = 0;

            $queryListOfFeedback = "select feedback_id from feedback 
            where teacher_id = $userAccountId and is_deleted = $isDeleted and subject_id = $subjectId;";
            $resultListOfFeedback = mysqli_query($this->con, $queryListOfFeedback);
            while ($row = mysqli_fetch_array($resultListOfFeedback)) {
                $feedbackId = $row['feedback_id'];
                $currentValidVotes = $feedback->getValidYesFromFeedbackId($feedbackId);
                $totalVotes = $totalVotes + $currentValidVotes;
            }
            return $totalVotes;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfActiveDoubtsFromTeacherIdAndSubjectId($userAccountId, $subjectId)
    {
        try {
            $isClosed = 0;
            $iterator = 0;

            $queryListOfFeedback = "select feedback_id from feedback_doubt_chat
            where teacher_id = $userAccountId and is_closed = $isClosed and subject_id = $subjectId;";
            $resultListOfFeedback = mysqli_query($this->con, $queryListOfFeedback);
            while ($row = mysqli_fetch_array($resultListOfFeedback)) {
                $iterator++;
            }
            return $iterator;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfDoubtsFromTeacherIdAndSubjectId($userAccountId, $subjectId)
    {
        try {
            $iterator = 0;

            $queryListOfFeedback = "select feedback_id from feedback_doubt_chat 
            where teacher_id = $userAccountId and subject_id = $subjectId;";
            $resultListOfFeedback = mysqli_query($this->con, $queryListOfFeedback);
            while ($row = mysqli_fetch_array($resultListOfFeedback)) {
                $iterator++;
            }
            return $iterator;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfLecturesFromTeacherIdAndSchoolClassId($userAccountId, $schoolClassId)
    {
        try {
            $feedback = new feedback();

            $isDeleted = 0;
            $totalVotes = 0;

            $queryListOfFeedback = "select feedback_id from feedback 
            where teacher_id = $userAccountId and is_deleted = $isDeleted and school_class_id = $schoolClassId;";
            $resultListOfFeedback = mysqli_query($this->con, $queryListOfFeedback);
            while ($row = mysqli_fetch_array($resultListOfFeedback)) {
                $feedbackId = $row['feedback_id'];
                $currentValidVotes = $feedback->getMaxValidVotesFromFeedbackId($feedbackId);
                $totalVotes = $totalVotes + $currentValidVotes;
            }
            return $totalVotes;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfYesLecturesFromTeacherIdAndSchoolClassId($userAccountId, $schoolClassId)
    {
        try {
            $feedback = new feedback();

            $isDeleted = 0;
            $totalVotes = 0;

            $queryListOfFeedback = "select feedback_id from feedback 
            where teacher_id = $userAccountId and is_deleted = $isDeleted and school_class_id = $schoolClassId;";
            $resultListOfFeedback = mysqli_query($this->con, $queryListOfFeedback);
            while ($row = mysqli_fetch_array($resultListOfFeedback)) {
                $feedbackId = $row['feedback_id'];
                $currentValidVotes = $feedback->getValidYesFromFeedbackId($feedbackId);
                $totalVotes = $totalVotes + $currentValidVotes;
            }
            return $totalVotes;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfActiveDoubtsFromTeacherIdAndSchoolClassId($userAccountId, $schoolClassId)
    {
        try {
            $isClosed = 0;
            $iterator = 0;

            $queryListOfFeedback = "select feedback_id from feedback_doubt_chat
            where teacher_id = $userAccountId and is_closed = $isClosed and school_class_id = $schoolClassId;";
            $resultListOfFeedback = mysqli_query($this->con, $queryListOfFeedback);
            while ($row = mysqli_fetch_array($resultListOfFeedback)) {
                $iterator++;
            }
            return $iterator;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfDoubtsFromTeacherIdAndSchoolClassId($userAccountId, $schoolClassId)
    {
        try {
            $iterator = 0;

            $queryListOfFeedback = "select feedback_id from feedback_doubt_chat 
            where teacher_id = $userAccountId and school_class_id = $schoolClassId;";
            $resultListOfFeedback = mysqli_query($this->con, $queryListOfFeedback);
            while ($row = mysqli_fetch_array($resultListOfFeedback)) {
                $iterator++;
            }
            return $iterator;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfLecturesFromTeacherIdAndSchoolDivId($userAccountId, $schoolDivId)
    {
        try {
            $feedback = new feedback();

            $isDeleted = 0;
            $totalVotes = 0;

            $queryListOfFeedback = "select feedback_id from feedback 
            where teacher_id = $userAccountId and is_deleted = $isDeleted and school_div_id = $schoolDivId;";
            $resultListOfFeedback = mysqli_query($this->con, $queryListOfFeedback);
            while ($row = mysqli_fetch_array($resultListOfFeedback)) {
                $feedbackId = $row['feedback_id'];
                $currentValidVotes = $feedback->getMaxValidVotesFromFeedbackId($feedbackId);
                $totalVotes = $totalVotes + $currentValidVotes;
            }
            return $totalVotes;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfYesLecturesFromTeacherIdAndSchoolDivId($userAccountId, $schoolDivId)
    {
        try {
            $feedback = new feedback();

            $isDeleted = 0;
            $totalVotes = 0;

            $queryListOfFeedback = "select feedback_id from feedback 
            where teacher_id = $userAccountId and is_deleted = $isDeleted and school_div_id = $schoolDivId;";
            $resultListOfFeedback = mysqli_query($this->con, $queryListOfFeedback);
            while ($row = mysqli_fetch_array($resultListOfFeedback)) {
                $feedbackId = $row['feedback_id'];
                $currentValidVotes = $feedback->getValidYesFromFeedbackId($feedbackId);
                $totalVotes = $totalVotes + $currentValidVotes;
            }
            return $totalVotes;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfActiveDoubtsFromTeacherIdAndSchoolDivId($userAccountId, $schoolDivId)
    {
        try {
            $isClosed = 0;
            $iterator = 0;

            $queryListOfFeedback = "select feedback_id from feedback_doubt_chat
            where teacher_id = $userAccountId and is_closed = $isClosed and school_div_id = $schoolDivId;";
            $resultListOfFeedback = mysqli_query($this->con, $queryListOfFeedback);
            while ($row = mysqli_fetch_array($resultListOfFeedback)) {
                $iterator++;
            }
            return $iterator;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTotalNumberOfDoubtsFromTeacherIdAndSchoolDivId($userAccountId, $schoolDivId)
    {
        try {
            $iterator = 0;

            $queryListOfFeedback = "select feedback_id from feedback_doubt_chat 
            where teacher_id = $userAccountId and school_div_id = $schoolDivId;";
            $resultListOfFeedback = mysqli_query($this->con, $queryListOfFeedback);
            while ($row = mysqli_fetch_array($resultListOfFeedback)) {
                $iterator++;
            }
            return $iterator;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAverageSchoolFeedbackFromSchoolId($schoolId)
    {
        try {
            $iterator = 0;
            $total = 0;

            $queryListOfSchoolFeedback = "select evaluation from feedback_evaluated where school_id = $schoolId;";
            $resultListOfSchoolFeedback = mysqli_query($this->con, $queryListOfSchoolFeedback);

            while ($row = mysqli_fetch_array($resultListOfSchoolFeedback)) {
                $evaluation = $row['evaluation'];
                $total = $evaluation + $total;
                $iterator++;
            }

            if($iterator > 0){
                $average = $total/$iterator;
            }else{
                $average = 0;
            }

            return $average;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getHighestSchoolFeedbackFromSchoolId($schoolId)
    {
        try {
            $evaluation = 0;

            $queryListOfSchoolFeedback = "select evaluation from feedback_evaluated 
            where school_id = $schoolId order by evaluation desc limit 1;";
            $resultListOfSchoolFeedback = mysqli_query($this->con, $queryListOfSchoolFeedback);

            while ($row = mysqli_fetch_array($resultListOfSchoolFeedback)) {
                $evaluation = $row['evaluation'];
            }

            return $evaluation;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLowestSchoolFeedbackFromSchoolId($schoolId)
    {
        try {
            $evaluation = 0;

            $queryListOfSchoolFeedback = "select evaluation from feedback_evaluated 
            where school_id = $schoolId order by evaluation asc limit 1;";
            $resultListOfSchoolFeedback = mysqli_query($this->con, $queryListOfSchoolFeedback);

            while ($row = mysqli_fetch_array($resultListOfSchoolFeedback)) {
                $evaluation = $row['evaluation'];
            }

            return $evaluation;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAverageSchoolFeedbackFromSchoolIdAndSubjectId($schoolId, $subjectId)
    {
        try {
            $iterator = 0;
            $total = 0;

            $queryListOfSchoolFeedback = "select evaluation from feedback_evaluated where school_id = $schoolId
            and subject_id = $subjectId;";
            $resultListOfSchoolFeedback = mysqli_query($this->con, $queryListOfSchoolFeedback);

            while ($row = mysqli_fetch_array($resultListOfSchoolFeedback)) {
                $evaluation = $row['evaluation'];
                $total = $evaluation + $total;
                $iterator++;
            }


            if($iterator > 0){
                $average = $total/$iterator;
            }else{
                $average = 0;
            }

            return $average;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getHighestSchoolFeedbackFromSchoolIdAndSubjectId($schoolId, $subjectId)
    {
        try {
            $evaluation = 0;

            $queryListOfSchoolFeedback = "select evaluation from feedback_evaluated 
            where school_id = $schoolId and subject_id = $subjectId order by evaluation desc limit 1;";
            $resultListOfSchoolFeedback = mysqli_query($this->con, $queryListOfSchoolFeedback);

            while ($row = mysqli_fetch_array($resultListOfSchoolFeedback)) {
                $evaluation = $row['evaluation'];
            }

            return $evaluation;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLowestSchoolFeedbackFromSchoolIdAndSubjectId($schoolId, $subjectId)
    {
        try {
            $evaluation = 0;

            $queryListOfSchoolFeedback = "select evaluation from feedback_evaluated 
            where school_id = $schoolId and subject_id = $subjectId order by evaluation asc limit 1;";
            $resultListOfSchoolFeedback = mysqli_query($this->con, $queryListOfSchoolFeedback);

            while ($row = mysqli_fetch_array($resultListOfSchoolFeedback)) {
                $evaluation = $row['evaluation'];
            }

            return $evaluation;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAverageSchoolFeedbackFromSchoolIdAndSchoolClassId($schoolId, $schoolClassId)
    {
        try {
            $iterator = 0;
            $total = 0;

            $queryListOfSchoolFeedback = "select evaluation from feedback_evaluated where school_id = $schoolId
            and school_class_id = $schoolClassId;";
            $resultListOfSchoolFeedback = mysqli_query($this->con, $queryListOfSchoolFeedback);

            while ($row = mysqli_fetch_array($resultListOfSchoolFeedback)) {
                $evaluation = $row['evaluation'];
                $total = $evaluation + $total;
                $iterator++;
            }

            if($iterator > 0){
                $average = $total/$iterator;
            }else{
                $average = 0;
            }

            return $average;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getHighestSchoolFeedbackFromSchoolIdAndSchoolClassId($schoolId, $schoolClassId)
    {
        try {
            $evaluation = 0;

            $queryListOfSchoolFeedback = "select evaluation from feedback_evaluated 
            where school_id = $schoolId and school_class_id = $schoolClassId order by evaluation desc limit 1;";
            $resultListOfSchoolFeedback = mysqli_query($this->con, $queryListOfSchoolFeedback);

            while ($row = mysqli_fetch_array($resultListOfSchoolFeedback)) {
                $evaluation = $row['evaluation'];
            }

            return $evaluation;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLowestSchoolFeedbackFromSchoolIdAndSchoolClassId($schoolId, $schoolClassId)
    {
        try {
            $evaluation = 0;

            $queryListOfSchoolFeedback = "select evaluation from feedback_evaluated 
            where school_id = $schoolId and school_class_id = $schoolClassId order by evaluation asc limit 1;";
            $resultListOfSchoolFeedback = mysqli_query($this->con, $queryListOfSchoolFeedback);

            while ($row = mysqli_fetch_array($resultListOfSchoolFeedback)) {
                $evaluation = $row['evaluation'];
            }

            return $evaluation;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAverageSchoolFeedbackFromSchoolIdAndSchoolDivId($schoolId, $schoolDivId)
    {
        try {
            $iterator = 0;
            $total = 0;

            $queryListOfSchoolFeedback = "select evaluation from feedback_evaluated where school_id = $schoolId
            and school_div_id = $schoolDivId;";
            $resultListOfSchoolFeedback = mysqli_query($this->con, $queryListOfSchoolFeedback);

            while ($row = mysqli_fetch_array($resultListOfSchoolFeedback)) {
                $evaluation = $row['evaluation'];
                $total = $evaluation + $total;
                $iterator++;
            }

            if($iterator > 0){
                $average = $total/$iterator;
            }else{
                $average = 0;
            }

            return $average;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getHighestSchoolFeedbackFromSchoolIdAndSchoolDivId($schoolId, $schoolDivId)
    {
        try {
            $evaluation = 0;

            $queryListOfSchoolFeedback = "select evaluation from feedback_evaluated 
            where school_id = $schoolId and school_div_id = $schoolDivId order by evaluation desc limit 1;";
            $resultListOfSchoolFeedback = mysqli_query($this->con, $queryListOfSchoolFeedback);

            while ($row = mysqli_fetch_array($resultListOfSchoolFeedback)) {
                $evaluation = $row['evaluation'];
            }

            return $evaluation;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLowestSchoolFeedbackFromSchoolIdAndSchoolDivId($schoolId, $schoolDivId)
    {
        try {
            $evaluation = 0;

            $queryListOfSchoolFeedback = "select evaluation from feedback_evaluated 
            where school_id = $schoolId and school_div_id = $schoolDivId order by evaluation asc limit 1;";
            $resultListOfSchoolFeedback = mysqli_query($this->con, $queryListOfSchoolFeedback);

            while ($row = mysqli_fetch_array($resultListOfSchoolFeedback)) {
                $evaluation = $row['evaluation'];
            }

            return $evaluation;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


}


