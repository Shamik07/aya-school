<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class assignment
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'user.php';
        require_once 'notifications.php';
        require_once 'division.php';
        require_once 'student.php';
        require_once 'timetable.php';
        require_once 'subject.php';
        require_once 'holiday.php';
        require_once 'teacher.php';
        require_once 'subscription.php';
        require_once 'school.php';
        require_once 'guardian.php';
        require_once 'course.php';
        require_once 'classes.php';
        require_once 'session.php';
        require_once 'attendance.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createAssignment($schoolDivId, $subjectId, $schoolId, $assignmentType, $title, $description,
                                     $link, $isSessionToSession, $fromSessionId, $toSessionId, $startDate, $expiryDate, $eachAssignmentIsUnique,
                                     $hasStudentOnlineSubmission, $hasGrading, $passingGrade, $maxGrade, $checkForPlagiarism,
                                     $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO assignments (type, school_id,school_class_id, school_div_id,teacher_id,subject_id,
            title,description,link,is_session_to_session,from_session_id,to_session_id,start_date,expiry_date,each_assignment_is_unique,
            has_student_online_submission,has_grading,passing_grade,max_grade,is_deleted,start_notification_sent,
            expiring_notification_sent,created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,
            is_expired,is_closed,date_created,date_modified,check_for_plagiarism) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isExpired = 0;
            $isClosed = 0;
            $startNotificationSent = 0;
            $expiringNotificationSent = 0;
            $division = new division();
            $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);

            if($isSessionToSession > 0){
                $session = new session();
                $timetable = new timetable();
                $startDateTimetableDailyId = $session->getTimetableDailyIdFromSessionId($fromSessionId);
                $expiryDateTimetableDailyId = $session->getTimetableDailyIdFromSessionId($toSessionId);

                $startDate = $timetable->getStartTimeFromTimetableDailyId($startDateTimetableDailyId);
                $expiryDate = $timetable->getStartTimeFromTimetableDailyId($expiryDateTimetableDailyId);
            }

            $stmt->bind_param("siiiiisssiiissiiiiiiiiiisiissi", $assignmentType, $schoolId, $schoolClassId, $schoolDivId, $userAccountId, $subjectId,
                $title, $description, $link, $isSessionToSession, $fromSessionId, $toSessionId, $startDate, $expiryDate, $eachAssignmentIsUnique,
                $hasStudentOnlineSubmission, $hasGrading, $passingGrade, $maxGrade, $isDeleted, $startNotificationSent,
                $expiringNotificationSent, $userPrimeId, $userAccountId, $userSubAccountType, $isExpired, $isClosed
                , $dateCreated, $dateCreated, $checkForPlagiarism);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $assignmentId = mysqli_insert_id($this->con);
                $stmt->close();
                if (strcasecmp($assignmentType, 'division') == 0) {
                    /// Create
                    $this->generateStudentListAssignmentResult($assignmentId, $userAccountId, $schoolDivId, $subjectId);
                    $numberOfStudents = $this->getTotalNumberOfAssignmentStudents($assignmentId);
                } else {
                    $numberOfStudents = 0;
                }

                if ($checkForPlagiarism > 0) {
                    $this->notifyMainUsersOfCheckForPlagiarismAssignment($schoolId, $subjectId, $title, $schoolDivId,
                        $assignmentType, $numberOfStudents, $expiryDate);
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

    public function updateAssignment($assignmentId, $title, $description, $link, $isSessionToSession,
                                     $fromSessionId, $toSessionId, $startDate, $expiryDate, $eachAssignmentIsUnique, $hasStudentOnlineSubmission,
                                     $hasGrading, $passingGrade, $maxGrade, $checkForPlagiarism,
                                     $isDeleted)
    {
        if ($this->getAssignmentIsExpired($assignmentId) > 0) {
            return false;
        } else {
            $currentCheckForPlagiarism = $this->getCheckForPlagiarismFromAssignmentId($assignmentId);
            $currentIsDeleted = $this->getIsDeletedFromAssignmentId($assignmentId);
            try {
                $stmt = $this->con->prepare("UPDATE assignments SET title=?,description=?,link=?,is_session_to_session=?,from_session_id=?,to_session_id=?,
                start_date=?,expiry_date=?,each_assignment_is_unique=?,has_student_online_submission=?,has_grading=?,passing_grade=?,max_grade=?,is_deleted=?,
                date_modified = ?,check_for_plagiarism = ? WHERE assignments.assignment_id= ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("sssiiissiiiiiisii", $title, $description, $link, $isSessionToSession, $fromSessionId, $toSessionId, $startDate, $expiryDate,
                    $eachAssignmentIsUnique, $hasStudentOnlineSubmission, $hasGrading, $passingGrade, $maxGrade, $isDeleted, $dateModified, $checkForPlagiarism,
                    $assignmentId);
                if ($stmt->execute()) {
                    $stmt->close();
                    if ($currentIsDeleted > 0) {
                        if ($this->getIsDeletedFromAssignmentId($assignmentId) > 0) {
                            /*Do nothing */
                        } else {
                            if ($this->getAssignmentStartNotificationIsSent($assignmentId) > 0) {
                                $this->sendAssignmentAssignedNotification($assignmentId);
                            }
                        }
                    } else {
                        if ($this->getIsDeletedFromAssignmentId($assignmentId) > 0) {
                            if ($this->getAssignmentStartNotificationIsSent($assignmentId) > 0) {
                                $this->sendAssignmentDeletedNotification($assignmentId);
                            }
                        } else {
                            if ($this->getAssignmentStartNotificationIsSent($assignmentId) > 0) {
                                $this->sendAssignmentChangedNotification($assignmentId);
                            }
                        }
                    }

                    if ($currentCheckForPlagiarism == 0) {
                        if ($checkForPlagiarism > 0) {
                            $schoolId = $this->getSchoolIdFromAssignmentId($assignmentId);
                            $schoolDivId = $this->getSchoolDivIdFromAssignmentId($assignmentId);
                            $assignmentType = $this->getTypeFromAssignmentId($assignmentId);
                            $numberOfStudents = $this->getTotalNumberOfAssignmentStudents($assignmentId);
                            $subjectId = $this->getSubjectIdFromAssignmentId($assignmentId);
                            $this->notifyMainUsersOfCheckForPlagiarismAssignment($schoolId, $subjectId, $title, $schoolDivId,
                                $assignmentType, $numberOfStudents, $expiryDate);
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
    }

    public function studentCompletedAssignment($assignmentResultId, $studentSubmissionLink)
    {
        $completedByStudent = 1;
        $assignmentId = $this->getAssignmentIdFromAssignmentResultId($assignmentResultId);
        $assignmentHasOnlineSubmission = $this->getAssignmentHasStudentOnlineSubmission($assignmentId);
        $studentId = $this->getStudentIdFromAssignmentResultId($assignmentResultId);
       if ($assignmentHasOnlineSubmission > 0) {
                try {
                    $isPending = 0;
                    $stmt = $this->con->prepare("UPDATE assignment_results SET completed_by_student=?,student_submission_link=?,is_pending=?,
                    date_modified = ? WHERE assignment_results.assignment_result_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("isisi", $completedByStudent, $studentSubmissionLink, $isPending, $dateModified, $assignmentResultId);
                    if ($stmt->execute()) {
                        $stmt->close();

                        if ($assignmentHasOnlineSubmission > 0) {
                            $this->notifyTeacherThatStudentHasSubmittedAssignmentForReviewAssignment($assignmentId, $studentId);
                            $this->notifyGuardianThatStudentHasSubmittedAssignmentForReviewAssignment($assignmentId, $studentId);
                        }

                        $checkForPlagiarism = $this->getCheckForPlagiarismFromAssignmentId($assignmentId);
                        if ($checkForPlagiarism > 0) {
                            $this->checkForPlagiarism($assignmentResultId, $assignmentId, $studentId);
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
            } else {
                try {
                    $stmt = $this->con->prepare("UPDATE assignment_results SET completed_by_student=?,student_submission_link=?,
                    date_modified=? WHERE assignment_results.assignment_result_id = ?;");
                    $dateModified = getServerTimeComplete();
                    $stmt->bind_param("issi", $completedByStudent, $studentSubmissionLink, $dateModified, $assignmentResultId);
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

    }

    public function updateStudentAssignmentRank($assignmentResultId, $rank)
    {
        try {
            $stmt = $this->con->prepare("UPDATE assignment_results SET rank=?,
            date_modified=? WHERE assignment_results.assignment_result_id=?");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $rank, $dateModified, $assignmentResultId);
            if($stmt->execute()){
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addStudentToAssignment($assignmentId, $studentId)
    {
        $teacherId = $this->getTeacherIdFromAssignmentId($assignmentId);
        /* Check if student already exists */
        if ($this->studentExistsAssignmentResult($assignmentId, $studentId)) {
            /* Un deleted student */
            $isDeleted = 0;
            try {
                $stmt = $this->con->prepare("UPDATE assignment_results SET is_deleted=?,date_modified=? 
                WHERE assignment_results.assignment_id = ? AND assignment_results.student_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isii", $isDeleted, $dateModified, $assignmentId, $studentId);
                if($stmt->execute()){
                    $stmt->close();
                    if ($this->getAssignmentStartNotificationIsSent($assignmentId) > 0) {
                        $this->notifyNewAssignmentAssignedStudent($assignmentId, $studentId);
                    }
                    return true;
                }else{
                    $stmt->close();
                    return false;
                }
            } catch (Exception $e) {
                echo 'Caught exception: ', $e->getMessage(), "\n";
                return false;
            }
        } else {
            if ($this->createStudentAssignmentResult($assignmentId, $teacherId, $studentId)) {
                if ($this->getAssignmentStartNotificationIsSent($assignmentId) > 0) {
                    $this->notifyNewAssignmentAssignedStudent($assignmentId, $studentId);
                }
                return true;
            } else {
                return false;
            }
        }
    }

    public function removeStudentToAssignment($assignmentResultId, $assignmentId)
    {
        $assignment = new assignment();
        $studentId = $assignment->getStudentIdFromAssignmentResultId($assignmentResultId);
        /* Check if student already exists */
        if ($this->studentExistsAssignmentResult($assignmentId, $studentId)) {
            $isDeleted = 1;
            try {
                $stmt = $this->con->prepare("UPDATE assignment_results SET is_deleted = ?,date_modified = ? 
                WHERE assignment_results.assignment_result_id = ? AND assignment_results.assignment_id = ? 
                AND assignment_results.student_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isiii", $isDeleted, $dateModified, $assignmentResultId, $assignmentId, $studentId);
                if($stmt->execute()){
                    $stmt->close();
                    if ($this->getAssignmentStartNotificationIsSent($assignmentId) > 0) {
                        $this->notifyAssignmentCanceledToStudent($assignmentId, $studentId);
                    }
                    return true;
                }else{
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

    public function notifyAssignment($assignmentId)
    {
        /* Assignment Student List */
        $isDeleted = 0;
        $queryListOfStudentsAssignment = "select student_id from assignment_results where assignment_id = $assignmentId and is_deleted = $isDeleted;";
        $resultListOfStudentsAssignment = mysqli_query($this->con, $queryListOfStudentsAssignment);
        while ($row = mysqli_fetch_array($resultListOfStudentsAssignment)) {
            $studentId = $row['student_id'];
            $this->notifyNewAssignmentAssignedStudent($assignmentId, $studentId);
        }
        return true;
    }

    public function teacherStudentCompletedAssignment($assignmentResultId, $isResubmission, $grade, $teacherHasCommented, $teacherComment)
    {
        $completedByStudent = 0;
        $assignmentId = $this->getAssignmentIdFromAssignmentResultId($assignmentResultId);
        $assignmentHasGrading = $this->getAssignmentHasGrading($assignmentId);

        if ($isResubmission > 0) {
            $checkedByTeacher = 1;
            try {
                $stmt = $this->con->prepare("UPDATE assignment_results SET checked_by_teacher=?,teacher_has_commented=?,teacher_comment=?,
                is_pending=?,is_resubmission=?,completed_by_student=?,date_modified=? WHERE assignment_results.assignment_result_id= ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("iisiiisi", $checkedByTeacher, $teacherHasCommented, $teacherComment, $isResubmission,
                    $isResubmission, $completedByStudent, $dateModified, $assignmentResultId);
                if($stmt->execute()){
                    $stmt->close();
                    $assignmentId = $this->getAssignmentIdFromAssignmentResultId($assignmentResultId);
                    $studentId = $this->getStudentIdFromAssignmentResultId($assignmentResultId);

                    $this->notifyAssignmentResubmitStudent($assignmentId, $studentId, $teacherHasCommented, $teacherComment);
                    $this->closeAssignmentIfOver($assignmentId);

                    return true;
                }else{
                    $stmt->close();
                    return false;
                }
            } catch (Exception $e) {
                echo 'Caught exception: ', $e->getMessage(), "\n";
                return false;
            }
        } elseif ($assignmentHasGrading > 0) {
            $checkedByTeacher = 1;
            try {
                $stmt = $this->con->prepare("UPDATE assignment_results SET checked_by_teacher=?,teacher_has_commented=?,teacher_comment=?,
                is_pending=?,is_resubmission=?,grade=?,date_modified=? WHERE assignment_results.assignment_result_id= ?");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("iisiiisi", $checkedByTeacher, $teacherHasCommented, $teacherComment, $isResubmission,
                    $isResubmission, $grade, $dateModified, $assignmentResultId);
                if($stmt->execute()){
                    $stmt->close();
                    $studentId = $this->getStudentIdFromAssignmentResultId($assignmentResultId);

                    $this->notifyAssignmentCheckedStudent($assignmentId, $studentId, $assignmentHasGrading,
                        $grade, $teacherHasCommented, $teacherComment);
                    $this->closeAssignmentIfOver($assignmentId);

                    if ($this->checkIfAllGradesAreSet($assignmentId)) {
                        $this->setRanksOfAssignment($assignmentId);
                        $this->notifyAssignmentRankStudent($assignmentId);
                    }

                    return true;
                }else{
                    $stmt->close();
                    return false;
                }
            } catch (Exception $e) {
                echo 'Caught exception: ', $e->getMessage(), "\n";
                return false;
            }
        } else {
            $checkedByTeacher = 1;
            try {
                $stmt = $this->con->prepare("UPDATE assignment_results SET checked_by_teacher=?,teacher_has_commented=?,teacher_comment=?,
                is_pending=?,is_resubmission=?,date_modified=? WHERE assignment_results.assignment_result_id= ?");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("iisiisi", $checkedByTeacher, $teacherHasCommented, $teacherComment, $isResubmission,
                    $isResubmission, $dateModified, $assignmentResultId);
                if($stmt->execute()){
                    $stmt->close();
                    $studentId = $this->getStudentIdFromAssignmentResultId($assignmentResultId);
                    $this->closeAssignmentIfOver($assignmentId);

                    $this->notifyAssignmentCheckedStudent($assignmentId, $studentId, $assignmentHasGrading,
                        $grade, $teacherHasCommented, $teacherComment);

                    return true;
                }else{
                    $stmt->close();
                    return false;
                }
            } catch (Exception $e) {
                echo 'Caught exception: ', $e->getMessage(), "\n";
                return false;
            }
        }
    }


    public function studentListAssignment($assignmentId,$schoolId, $userAccountId,
                                          $userSubAccountType)
    {
        try {
            $student = new student();
            $attendance = new attendance();
            $user = new user();
            $assignment = new assignment();
            $general = new general();

            $isDeleted = 0;
            $assignmentHasOnlineSubmission = $assignment->getAssignmentHasStudentOnlineSubmission($assignmentId);
            $hasGrading = $assignment->getAssignmentHasGrading($assignmentId);
            $checkForPlagiarism = $assignment->getCheckForPlagiarismFromAssignmentId($assignmentId);
            $isExpired = $assignment->getAssignmentIsExpired($assignmentId);
            $isClosed = $assignment->getIsClosedFromAssignmentId($assignmentId);

            if ($hasGrading > 0) {
                $maxGrade = $assignment->getAssignmentMaxGrade($assignmentId);
                $passingGrade = $assignment->getAssignmentPassingGrade($assignmentId);
            } else {
                $maxGrade = 0;
                $passingGrade = 0;
            }

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            $assignmentTeacherId = $assignment->getTeacherIdFromAssignmentId($assignmentId);

            if (strcasecmp($userAccountType, 'schooladmin') == 0) {
                $canEdit = true;
            }else if (strcasecmp($userAccountType, 'teacher') == 0) {
                if($assignmentTeacherId == $userAccountId){
                    $canEdit = true;
                }else{
                    $canEdit = false;
                }
            }else{
                $canEdit = false;
            }

            if($canEdit){
                $canEdit = 1;
            }else{
                $canEdit = 0;
            }

            $responseListOfStudentsAssignment = array();

            $queryListOfStudentsAssignment = "select assignment_result_id, student_id, rank,
            grade, completed_by_student, checked_by_teacher, teacher_has_commented,
            teacher_comment, is_pending, is_resubmission, student_submission_link,
            checked_for_plagiarism, plagiarism_result_link, plagiarism_result
            from assignment_results where assignment_id = $assignmentId 
            and is_deleted = $isDeleted;";
            $resultListOfStudentsAssignment = mysqli_query($this->con, $queryListOfStudentsAssignment);
            while ($row = mysqli_fetch_array($resultListOfStudentsAssignment)) {
                $assignmentResultId = $row['assignment_result_id'];
                $studentId = $row['student_id'];
                $rank = $row['rank'];
                $grade = $row['grade'];
                $completedByStudent = $row['completed_by_student'];
                $checkedByTeacher = $row['checked_by_teacher'];
                $teacherHasCommented = $row['teacher_has_commented'];
                $teacherComment = $row['teacher_comment'];
                $isPending = $row['is_pending'];
                $isResubmission = $row['is_resubmission'];
                $studentSubmissionLink = $row['student_submission_link'];
                $checkedForPlagiarism = $row['checked_for_plagiarism'];
                $plagiarismResultLink = $row['plagiarism_result_link'];
                $plagiarismResult = $row['plagiarism_result'];

                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if($studentHasImage > 0){
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = "";
                }else{
                    $studentImageLink = "";
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                }

                $attendanceToday = $attendance->studentDailyAttendanceForToday($studentId,$schoolId);

                if($hasGrading > 0){
                    $rank = getOrdinalSuffix($rank);
                }else{
                    $rank = "";
                }

                array_push($responseListOfStudentsAssignment, array(
                    '1' => $assignmentResultId,
                    '2' => $studentRollNumber,
                    '3' => $studentName,
                    '4' => $studentAbb,
                    '5' => $studentHasImage,
                    '6' => $studentImageLink,
                    '7' => $studentUserSubAccountType,
                    '8' => $grade,
                    '9' => $rank,
                    'a' => $completedByStudent,
                    'b' => $checkedByTeacher,
                    'c' => $teacherHasCommented,
                    'd' => $teacherComment,
                    'e' => $isPending,
                    'f' => $isResubmission,
                    'g' => $studentSubmissionLink,
                    'h' => $checkedForPlagiarism,
                    'i' => $plagiarismResultLink,
                    'j' => $plagiarismResult,
                    'k' => $attendanceToday
                ));
            }

            function compare_name($a, $b)
            {
                return strnatcmp($a['2'], $b['2']);
            }

            usort($responseListOfStudentsAssignment, 'compare_name');

            if($hasGrading > 0){
                $key = '8';
                $responseListOfStudentsAssignment = $general->valSortDes($responseListOfStudentsAssignment, $key);
            }


            $json = array();

            $json['1'] = $responseListOfStudentsAssignment;
            $json['2'] = $isClosed;
            $json['3'] = $canEdit;
            $json['4'] = $assignmentHasOnlineSubmission;
            $json['5'] = $hasGrading;
            $json['6'] = $maxGrade;
            $json['7'] = $passingGrade;
            $json['8'] = $checkForPlagiarism;
            $json['9'] = $isExpired;

            if (isset($json)) {
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function individualStudentListAssignments($assignmentId)
    {
        try {
            $isDeleted = 0;

            $queryListOfIndividualStudentsAssignment = "select * from assignment_results where assignment_id = $assignmentId 
            and is_deleted =$isDeleted;";
            $resultListOfIndividualStudentsAssignment = mysqli_query($this->con, $queryListOfIndividualStudentsAssignment);
            $responseListOfIndividualStudentsAssignment = array();

            while ($row = mysqli_fetch_array($resultListOfIndividualStudentsAssignment)) {
                $student = new student();
                $studentId = $row['student_id'];
                $checkedByTeacher = $row['checked_by_teacher'];
                $isPending = $row['is_pending'];

                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                array_push($responseListOfIndividualStudentsAssignment, array(
                    'assignment_id' => $assignmentId,
                    'assignment_result_id' => $row['assignment_result_id'],
                    'assignment_student_id' => $studentId,
                    'assignment_student_user_prime_id' => $studentUserPrimeId,
                    'assignment_student_user_sub_account_type' => $studentUserSubAccountType,
                    'assignment_student_roll_number' => $studentRollNumber,
                    'assignment_student_name' => $studentName,
                    'assignment_student_abb' => $studentAbb,
                    'assignment_student_has_image' => $studentHasImage,
                    'assignment_student_image_link' => $studentImageLink,
                    'assignment_checked_by_teacher' => $checkedByTeacher,
                    'assignment_is_pending' => $isPending,
                    'date_created' => $row['date_created'],
                    'date_modified' => $row['date_modified']
                ));
            }

            if (isset($responseListOfIndividualStudentsAssignment)) {
                $json = array('list_of_individual_students_assignment' => $responseListOfIndividualStudentsAssignment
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

    public function listOfStudentAssignment($userAccountId)
    {
        try {
            $isDeleted = 0;
            $student = new student();
            $timetable = new timetable();
            $subject = new subject();
            $holiday = new holiday();
            $assignment = new assignment();

            $todayDate = getTodayDate();

            /*Upcoming - 0*/
            /*Pending - 1*/
            /*Assigned - 2*/
            /*Checked - 3*/
            /*Submitted - 4*/

            $timeRightNow = getServerTimeComplete();
            $timeRightNow = strtotime($timeRightNow);

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($userAccountId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($userAccountId);

            $responseListOfStudentsAssignment = array();

            $schoolDivId = $student->getDivIdFromStudentId($userAccountId);
            $timetableId = $timetable->getTimetableIdFromSchoolDivIdAndDate($schoolDivId, $todayDate);

            $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $studentUserPrimeId, $userAccountId, $studentUserSubAccountType);

            if ($isHoliday) {
                $isHoliday = 1;
            } else {
                $isHoliday = 0;
            }

            $responseListOfTodaysSubjectIds = array();

            if ($isHoliday > 0) {
                /* Do nothing */
            } else {
                $queryListOfTodaysLectures = "select subject_id from timetable_daily where is_deleted = $isDeleted 
                and timetable_id = $timetableId order by period_number desc;";
                $resultListOfTodaysLectures = mysqli_query($this->con, $queryListOfTodaysLectures);
                while ($row = mysqli_fetch_array($resultListOfTodaysLectures)) {
                    array_push($responseListOfTodaysSubjectIds, $row['subject_id']);
                }
            }

            $queryListOfStudentsAssignment = "select assignment_id, completed_by_student, checked_by_teacher,
            teacher_has_commented, teacher_comment, is_pending, 
            is_resubmission, student_submission_link, date_modified,
            rank, grade, assignment_result_id from assignment_results where student_id = $userAccountId and is_deleted = $isDeleted;";
            $resultListOfStudentsAssignment = mysqli_query($this->con, $queryListOfStudentsAssignment);
            while ($row = mysqli_fetch_array($resultListOfStudentsAssignment)) {
                $assignmentResultId = (int) $row['assignment_result_id'];
                $assignmentId = (int) $row['assignment_id'];
                $completedByStudent = (int) $row['completed_by_student'];
                $checkedByTeacher = (int) $row['checked_by_teacher'];
                $teacherHasCommented = (int) $row['teacher_has_commented'];
                $teacherComment = $row['teacher_comment'];
                $isPending = (int) $row['is_pending'];
                $isResubmission = (int) $row['is_resubmission'];
                $studentSubmissionLink = $row['student_submission_link'];

                $dateModified = $row['date_modified'];

                $assignmentLink = $assignment->getLinkFromAssignmentId($assignmentId);

                $subjectId = $this->getSubjectIdFromAssignmentId($assignmentId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if($subjectHasImage > 0){
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                }else{
                    $subjectImageLink = "";
                }
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $assignmentTitle = $this->getTitleFromAssignmentId($assignmentId);
                $assignmentDescription = $this->getDescriptionFromAssignmentId($assignmentId);

                $assignmentStartDate = $this->getStartDateFromAssignmentId($assignmentId);
                $assignmentStartDateTemp = new DateTime($assignmentStartDate);
                $assignmentStartDateTemp = $assignmentStartDateTemp->format('g i a, jS F l');

                $assignmentStartDateStrtTime = strtotime($assignmentStartDate);

                $assignmentExpiryDate = $this->getExpiryDateFromAssignmentId($assignmentId);
                $assignmentExpiryDateTemp = new DateTime($assignmentExpiryDate);
                $assignmentExpiryDateTemp = $assignmentExpiryDateTemp->format('g i a, jS F l');

                $assignmentHasStudentOnlineSubmission = $this->getAssignmentHasStudentOnlineSubmission($assignmentId);
                $assignmentIsExpired = $this->getAssignmentIsExpired($assignmentId);
                $assignmentIsClosed = $this->getIsClosedFromAssignmentId($assignmentId);
                $hasGrading = $this->getAssignmentHasGrading($assignmentId);
                if($hasGrading > 0){
                    $passingGrade = (int) $this->getAssignmentPassingGrade($assignmentId);
                    $maxGrade = (int) $this->getAssignmentMaxGrade($assignmentId);
                    $rank = $row['rank'];
                    $rank = getOrdinalSuffix($rank);
                    $grade = (int) $row['grade'];
                    $percentage = round($grade/$maxGrade,2);
                    if($grade >= $passingGrade){
                        /*Passed*/
                        $gradeMessage = "Assignment passed with ".$percentage." % and ".$grade." marks";
                    }else{
                        /*Failed*/
                        $gradeMessage = "Assignment failed with ".$percentage." % and ".$grade." marks";
                    }
                }else{
                    $rank = "";
                    $grade = 0;
                    $passingGrade = 0;
                    $maxGrade = 0;
                    $gradeMessage = "";
                }

                if($isPending > 0){
                    $upcomingTimeStampText = getTimeAgo($assignmentExpiryDate);
                }else{
                    $upcomingTimeStampText = getInTime($assignmentExpiryDate);
                }

                $pendingTimeStampText = getTimeAgo($assignmentExpiryDate);

                $assignedTimeStampText = getInTime($assignmentExpiryDate);

                $checkedTimeStampText = getTimeAgo($dateModified);

                if ($isHoliday > 0) {
                    /* Do nothing */
                } else {
                    /* Upcoming */

                    $convertedAssignmentExpiryDate = new DateTime($assignmentExpiryDate);
                    $convertedAssignmentExpiryDate = strtotime($convertedAssignmentExpiryDate);
                    $todayDate = new DateTime($todayDate);
                    $tomorrowDate = $todayDate;
                    $tomorrowDate->modify('+1 day');
                    $tomorrowDate = $tomorrowDate->format('Y-m-d');
                    $todayDate = $todayDate->format('Y-m-d');
                    $todayDate = strtotime($todayDate);
                    $tomorrowDate = strtotime($tomorrowDate);

                    if (in_array($subjectId, $responseListOfTodaysSubjectIds) or
                        ($todayDate <= $convertedAssignmentExpiryDate and
                            $convertedAssignmentExpiryDate < $tomorrowDate)) {
                        if($assignmentStartDateStrtTime <= $timeRightNow){
                            array_push($responseListOfStudentsAssignment, array(
                                '1' => $assignmentId,
                                '2' => $subjectHasImage,
                                '3' => $subjectImageLink,
                                '4' => $subjectAbb,
                                '5' => $subjectTitle,
                                '6' => $assignmentTitle,
                                '7' => $assignmentDescription,

                                '8' => $assignmentStartDateTemp,
                                '9' => $assignmentExpiryDateTemp,
                                'a' => $assignmentHasStudentOnlineSubmission,
                                'b' => $assignmentIsExpired,
                                'c' => $assignmentIsClosed,
                                'd' => $hasGrading,
                                'e' => $rank,
                                'f' => $grade,
                                'g' => $passingGrade,
                                'h' => $maxGrade,
                                'i' => $gradeMessage,
                                'j' => $completedByStudent,
                                'k' => $checkedByTeacher,
                                'l' => $teacherHasCommented,
                                'm' => $teacherComment,
                                'n' => $isPending,
                                'o' => $isResubmission,
                                'p' => $studentSubmissionLink,
                                'q' => $upcomingTimeStampText,
                                'r' => 0,
                                's' => $assignmentLink,
                                't' => $assignmentResultId
                            ));
                        }
                    }
                }

                /* Pending */
                if ($isPending > 0 and $assignmentIsExpired > 0) {
                    array_push($responseListOfStudentsAssignment, array(
                        '1' => $assignmentId,
                        '2' => $subjectHasImage,
                        '3' => $subjectImageLink,
                        '4' => $subjectAbb,
                        '5' => $subjectTitle,
                        '6' => $assignmentTitle,
                        '7' => $assignmentDescription,

                        '8' => $assignmentStartDateTemp,
                        '9' => $assignmentExpiryDateTemp,
                        'a' => $assignmentHasStudentOnlineSubmission,
                        'b' => $assignmentIsExpired,
                        'c' => $assignmentIsClosed,
                        'd' => $hasGrading,
                        'e' => $rank,
                        'f' => $grade,
                        'g' => $passingGrade,
                        'h' => $maxGrade,
                        'i' => $gradeMessage,
                        'j' => $completedByStudent,
                        'k' => $checkedByTeacher,
                        'l' => $teacherHasCommented,
                        'm' => $teacherComment,
                        'n' => $isPending,
                        'o' => $isResubmission,
                        'p' => $studentSubmissionLink,
                        'q' => $pendingTimeStampText,
                        'r' => 1,
                        's' => $assignmentLink,
                        't' => $assignmentResultId
                    ));
                }

                /* Assigned */
                if ($assignmentIsExpired < 1) {
                    if($assignmentStartDateStrtTime <= $timeRightNow){
                        array_push($responseListOfStudentsAssignment, array(
                            '1' => $assignmentId,
                            '2' => $subjectHasImage,
                            '3' => $subjectImageLink,
                            '4' => $subjectAbb,
                            '5' => $subjectTitle,
                            '6' => $assignmentTitle,
                            '7' => $assignmentDescription,

                            '8' => $assignmentStartDateTemp,
                            '9' => $assignmentExpiryDateTemp,
                            'a' => $assignmentHasStudentOnlineSubmission,
                            'b' => $assignmentIsExpired,
                            'c' => $assignmentIsClosed,
                            'd' => $hasGrading,
                            'e' => $rank,
                            'f' => $grade,
                            'g' => $passingGrade,
                            'h' => $maxGrade,
                            'i' => $gradeMessage,
                            'j' => $completedByStudent,
                            'k' => $checkedByTeacher,
                            'l' => $teacherHasCommented,
                            'm' => $teacherComment,
                            'n' => $isPending,
                            'o' => $isResubmission,
                            'p' => $studentSubmissionLink,
                            'q' => $assignedTimeStampText,
                            'r' => 2,
                            's' => $assignmentLink,
                            't' => $assignmentResultId
                        ));
                    }
                }

                /* Checked */
                if ($checkedByTeacher > 0) {
                    array_push($responseListOfStudentsAssignment, array(
                        '1' => $assignmentId,
                        '2' => $subjectHasImage,
                        '3' => $subjectImageLink,
                        '4' => $subjectAbb,
                        '5' => $subjectTitle,
                        '6' => $assignmentTitle,
                        '7' => $assignmentDescription,

                        '8' => $assignmentStartDateTemp,
                        '9' => $assignmentExpiryDateTemp,
                        'a' => $assignmentHasStudentOnlineSubmission,
                        'b' => $assignmentIsExpired,
                        'c' => $assignmentIsClosed,
                        'd' => $hasGrading,
                        'e' => $rank,
                        'f' => $grade,
                        'g' => $passingGrade,
                        'h' => $maxGrade,
                        'i' => $gradeMessage,
                        'j' => $completedByStudent,
                        'k' => $checkedByTeacher,
                        'l' => $teacherHasCommented,
                        'm' => $teacherComment,
                        'n' => $isPending,
                        'o' => $isResubmission,
                        'p' => $studentSubmissionLink,
                        'q' => $checkedTimeStampText,
                        'r' => 3,
                        's' => $assignmentLink,
                        't' => $assignmentResultId
                    ));
                }else{
                    /*Submitted*/
                    if($completedByStudent > 0){
                        if($assignmentStartDateStrtTime <= $timeRightNow){
                            if($isPending > 0){
                                array_push($responseListOfStudentsAssignment, array(
                                    '1' => $assignmentId,
                                    '2' => $subjectHasImage,
                                    '3' => $subjectImageLink,
                                    '4' => $subjectAbb,
                                    '5' => $subjectTitle,
                                    '6' => $assignmentTitle,
                                    '7' => $assignmentDescription,

                                    '8' => $assignmentStartDateTemp,
                                    '9' => $assignmentExpiryDateTemp,
                                    'a' => $assignmentHasStudentOnlineSubmission,
                                    'b' => $assignmentIsExpired,
                                    'c' => $assignmentIsClosed,
                                    'd' => $hasGrading,
                                    'e' => $rank,
                                    'f' => $grade,
                                    'g' => $passingGrade,
                                    'h' => $maxGrade,
                                    'i' => $gradeMessage,
                                    'j' => $completedByStudent,
                                    'k' => $checkedByTeacher,
                                    'l' => $teacherHasCommented,
                                    'm' => $teacherComment,
                                    'n' => $isPending,
                                    'o' => $isResubmission,
                                    'p' => $studentSubmissionLink,
                                    'q' => $checkedTimeStampText,
                                    'r' => 4,
                                    's' => $assignmentLink,
                                    't' => $assignmentResultId
                                ));
                            }
                        }
                    }
                }
            }

            if (isset($responseListOfStudentsAssignment)
            ) {
                return $responseListOfStudentsAssignment;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function listOfTeacherAssignment($userAccountId, $isDeleted)
    {
        try {
            $teacher = new teacher();
            $subject = new subject();
            $division = new division();
            $holiday = new holiday();

            $todayDate = getTodayDate();

            $tomorrowDate = new DateTime($todayDate);
            $tomorrowDate->modify('+1 day');
            $tomorrowDate = $tomorrowDate->format("Y-m-d H:i:s.u");

            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format("Y-m-d H:i:s.u");

            $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($userAccountId);
            $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($userAccountId);



            $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $teacherUserPrimeId, $userAccountId, $teacherUserSubAccountType);
            if ($isHoliday) {
                $isHoliday = 1;
            } else {
                $isHoliday = 0;
            }

            $responseListOfAssignments = array();
            $responseListOfTodaysSubjectIds = array();

            if ($isHoliday > 0) {
                /* Do nothing */
            } else {
                $queryListOfTodaysLectures = "select subject_id from timetable_daily where is_deleted = $isDeleted 
                and teacher_id = $userAccountId and start_time >= '$todayDate' and end_time < '$tomorrowDate' 
                order by start_time desc;";
                $resultListOfTodaysLectures = mysqli_query($this->con, $queryListOfTodaysLectures);
                while ($row = mysqli_fetch_array($resultListOfTodaysLectures)) {
                    array_push($responseListOfTodaysSubjectIds, $row['subject_id']);
                }
            }

            $queryListOfAssignments = "select assignment_id, subject_id, school_div_id, title,
            start_date, expiry_date, is_expired, is_closed from assignments 
            where teacher_id = $userAccountId and is_deleted = $isDeleted;";
            $resultListOfAssignments = mysqli_query($this->con, $queryListOfAssignments);
            while ($row = mysqli_fetch_array($resultListOfAssignments)) {
                $assignmentId = $row['assignment_id'];
                $subjectId = $row['subject_id'];
                $schoolDivId = $row['school_div_id'];
                $assignmentTitle = $row['title'];
                $assignmentStartDate = $row['start_date'];
                $assignmentExpiryDate = $row['expiry_date'];
                $assignmentIsExpired = $row['is_expired'];
                $assignmentIsClosed = $row['is_closed'];

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if($subjectHasImage > 0){
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                }else{
                    $subjectImageLink = "";
                }
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if($schoolDivHasImage > 0){
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                }else{
                    $schoolDivImageLink = "";
                }

                $assignmentHasStudentOnlineSubmission = $this->getAssignmentHasStudentOnlineSubmission($assignmentId);
                $assignmentTotalNumberOfStudents = $this->getTotalNumberOfAssignmentStudents($assignmentId);
                $assignmentCheckNumberOfStudents = $this->getTotalNumberOfAssignmentCheckedStudents($assignmentId);

                if ($isHoliday > 0) {
                    /* Do nothing */
                } else {
                    /* Upcoming */
                    $convertedAssignmentExpiryDate = new DateTime($assignmentExpiryDate);
                    $convertedAssignmentExpiryDate = strtotime($convertedAssignmentExpiryDate);
                    $todayDate = new DateTime($todayDate);
                    $tomorrowDate = $todayDate;
                    $tomorrowDate->modify('+1 day');
                    $tomorrowDate = $tomorrowDate->format('Y-m-d');
                    $todayDate = $todayDate->format('Y-m-d');
                    $todayDate = strtotime($todayDate);
                    $tomorrowDate = strtotime($tomorrowDate);

                    if ($isHoliday > 0) {
                        /*Do nothing*/
                    }else{
                        if (in_array($subjectId, $responseListOfTodaysSubjectIds) or ($todayDate <= $convertedAssignmentExpiryDate
                                and $convertedAssignmentExpiryDate < $tomorrowDate)) {
                            if ($assignmentIsExpired == 0 or $assignmentIsClosed == 0) {
                                $assignmentExpiryDate = getInTime($assignmentExpiryDate);

                                $assignmentStartDate = new DateTime($assignmentStartDate);
                                $assignmentStartDate = $assignmentStartDate->format('jS F l');

                                array_push($responseListOfAssignments, array(
                                    '1' => $assignmentId,
                                    '2' => $subjectHasImage,
                                    '3' => $subjectImageLink,
                                    '4' => $subjectAbb,
                                    '5' => $subjectTitle,
                                    '6' => $assignmentTitle,
                                    '7' => $assignmentStartDate,
                                    '8' => $assignmentExpiryDate,
                                    '9' => $assignmentHasStudentOnlineSubmission,
                                    'a' => $schoolDivName,
                                    'b' => $schoolDivAbb,
                                    'c' => $schoolDivHasImage,
                                    'd' => $schoolDivImageLink,
                                    'e' => $assignmentTotalNumberOfStudents,
                                    'f' => $assignmentCheckNumberOfStudents,
                                    'g' => 0
                                ));
                            }
                        }
                    }
                }

                /* Pending */
                if ($assignmentIsClosed == 0 and $assignmentIsExpired > 0) {
                    $assignmentExpiryDate = getTimeAgo($assignmentExpiryDate);

                    $assignmentStartDate = new DateTime($assignmentStartDate);
                    $assignmentStartDate = $assignmentStartDate->format('jS F l');

                    array_push($responseListOfAssignments, array(
                        '1' => $assignmentId,
                        '2' => $subjectHasImage,
                        '3' => $subjectImageLink,
                        '4' => $subjectAbb,
                        '5' => $subjectTitle,
                        '6' => $assignmentTitle,
                        '7' => $assignmentStartDate,
                        '8' => $assignmentExpiryDate,
                        '9' => $assignmentHasStudentOnlineSubmission,
                        'a' => $schoolDivName,
                        'b' => $schoolDivAbb,
                        'c' => $schoolDivHasImage,
                        'd' => $schoolDivImageLink,
                        'e' => $assignmentTotalNumberOfStudents,
                        'f' => $assignmentCheckNumberOfStudents,
                        'g' => 1
                    ));
                }

                /* Assigned */
                if ($assignmentIsExpired < 1) {
                    $assignmentExpiryDate = getInTime($assignmentExpiryDate);

                    $assignmentStartDate = new DateTime($assignmentStartDate);
                    $assignmentStartDate = $assignmentStartDate->format('jS F l');
                    
                    array_push($responseListOfAssignments, array(
                        '1' => $assignmentId,
                        '2' => $subjectHasImage,
                        '3' => $subjectImageLink,
                        '4' => $subjectAbb,
                        '5' => $subjectTitle,
                        '6' => $assignmentTitle,
                        '7' => $assignmentStartDate,
                        '8' => $assignmentExpiryDate,
                        '9' => $assignmentHasStudentOnlineSubmission,
                        'a' => $schoolDivName,
                        'b' => $schoolDivAbb,
                        'c' => $schoolDivHasImage,
                        'd' => $schoolDivImageLink,
                        'e' => $assignmentTotalNumberOfStudents,
                        'f' => $assignmentCheckNumberOfStudents,
                        'g' => 2
                    ));
                }

                /* Checked */
                if ($assignmentIsClosed > 0) {
                    $assignmentStartDate = new DateTime($assignmentStartDate);
                    $assignmentStartDate = $assignmentStartDate->format('jS F l');

                    $assignmentExpiryDate = new DateTime($assignmentExpiryDate);
                    $assignmentExpiryDate = $assignmentExpiryDate->format('jS F l');
                    
                    array_push($responseListOfAssignments, array(
                        '1' => $assignmentId,
                        '2' => $subjectHasImage,
                        '3' => $subjectImageLink,
                        '4' => $subjectAbb,
                        '5' => $subjectTitle,
                        '6' => $assignmentTitle,
                        '7' => $assignmentStartDate,
                        '8' => $assignmentExpiryDate,
                        '9' => $assignmentHasStudentOnlineSubmission,
                        'a' => $schoolDivName,
                        'b' => $schoolDivAbb,
                        'c' => $schoolDivHasImage,
                        'd' => $schoolDivImageLink,
                        'e' => $assignmentTotalNumberOfStudents,
                        'f' => $assignmentCheckNumberOfStudents,
                        'g' => 3
                    ));
                }
            }

            if (isset($responseListOfAssignments)
            ) {
                return $responseListOfAssignments;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public
    function listOfTeacherSubjectAssignment($userAccountId, $subjectId, $isDeleted)
    {
        try {
            $teacher = new teacher();
            $subject = new subject();
            $division = new division();
            $holiday = new holiday();
            $todayDate = getTodayDate();
            $tomorrowDate = new DateTime($todayDate);
            $tomorrowDate->modify('+1 day');

            $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($userAccountId);
            $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($userAccountId);

            $queryListOfAssignments = "select * from assignments where teacher_id = $userAccountId and is_deleted = $isDeleted
            and subject_id = $subjectId;";
            $resultListOfAssignments = mysqli_query($this->con, $queryListOfAssignments);
            $responseListOfUpcomingAssignments = array();
            $responseListOfPendingAssignments = array();
            $responseListOfAssignedAssignments = array();
            $responseListOfCheckedAssignments = array();

            $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $teacherUserPrimeId, $userAccountId, $teacherUserSubAccountType);

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($todayDate, $teacherUserPrimeId, $userAccountId, $teacherUserSubAccountType);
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

            $responseListOfTodaysSubjectIds = array();

            if ($isHoliday > 0) {
                /* Do nothing */
            } else {
                $queryListOfTodaysLectures = "select subject_id from timetable_daily where is_deleted = $isDeleted and teacher_id = $userAccountId 
                and subject_id = $subjectId and start_time >= $todayDate and end_time < $tomorrowDate order by start_time desc;";

                $resultListOfTodaysLectures = mysqli_query($this->con, $queryListOfTodaysLectures);
                while ($row = mysqli_fetch_array($resultListOfTodaysLectures)) {
                    array_push($responseListOfTodaysSubjectIds, $row['subject_id']);
                }
            }

            while ($row = mysqli_fetch_array($resultListOfAssignments)) {
                $assignmentId = $row['assignment_id'];
                $subjectId = $row['subject_id'];
                $schoolDivId = $row['school_div_id'];

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);

                $assignmentTitle = $row['title'];
                $assignmentDescription = $row['description'];
                $assignmentStartDate = $row['start_date'];
                $assignmentExpiryDate = $row['expiry_date'];

                $assignmentHasStudentOnlineSubmission = $this->getAssignmentHasStudentOnlineSubmission($assignmentId);
                $assignmentIsExpired = $row['is_expired'];
                $assignmentIsClosed = $row['is_closed'];

                $assignmentTotalNumberOfStudents = $this->getTotalNumberOfAssignmentStudents($assignmentId);
                $assignmentCheckNumberOfStudents = $this->getTotalNumberOfAssignmentCheckedStudents($assignmentId);

                if ($isHoliday > 0) {
                    /* Do nothing */
                } else {
                    /* Upcoming */

                    $convertedAssignmentExpiryDate = new DateTime($assignmentExpiryDate);
                    $convertedAssignmentExpiryDate = strtotime($convertedAssignmentExpiryDate);
                    $todayDate = new DateTime($todayDate);
                    $tomorrowDate = $todayDate;
                    $tomorrowDate->modify('+1 day');
                    $todayDate = strtotime($todayDate);
                    $tomorrowDate = strtotime($tomorrowDate);

                    if (in_array($subjectId, $responseListOfTodaysSubjectIds) or ($todayDate <= $convertedAssignmentExpiryDate and $convertedAssignmentExpiryDate < $tomorrowDate)) {

                        if ($assignmentIsExpired == 0 or $assignmentIsClosed == 0) {
                            array_push($responseListOfUpcomingAssignments, array(
                                'assignment_id' => $assignmentId,
                                'assignment_subject_has_image' => $subjectHasImage,
                                'assignment_subject_image_link' => $subjectImageLink,
                                'assignment_subject_abb' => $subjectAbb,
                                'assignment_subject_title' => $subjectTitle,

                                'assignment_title' => $assignmentTitle,
                                'assignment_description' => $assignmentDescription,

                                'assignment_start_date' => $assignmentStartDate,
                                'assignment_expiry_date' => $assignmentExpiryDate,
                                'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                                'assignment_is_expired' => $assignmentIsExpired,
                                'assignment_is_closed' => $assignmentIsClosed,

                                'assignment_school_div_name' => $schoolDivName,
                                'assignment_school_div_abb' => $schoolDivAbb,
                                'assignment_school_div_has_image' => $schoolDivHasImage,
                                'assignment_school_div_image_link' => $schoolDivImageLink,

                                'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                                'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                                'assignment_header_type' => "Upcoming"
                            ));
                        }
                    }
                }

                /* Pending */
                if ($assignmentIsClosed == 0 and $assignmentIsExpired > 0) {
                    array_push($responseListOfPendingAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Pending"
                    ));
                }

                /* Assigned */
                if ($assignmentIsExpired < 1) {
                    array_push($responseListOfAssignedAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Assigned"
                    ));
                }

                /* Checked */
                if ($assignmentIsClosed > 0) {
                    array_push($responseListOfCheckedAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Checked"
                    ));
                }
            }

            if (isset($responseListOfUpcomingAssignments) && isset($responseListOfPendingAssignments)
                && isset($responseListOfAssignedAssignments) && isset($responseListOfCheckedAssignments)
            ) {
                $json = array(
                    'list_of_upcoming_assignment' => $responseListOfUpcomingAssignments,
                    'list_of_pending_assignment' => $responseListOfPendingAssignments,
                    'list_of_assigned_assignment' => $responseListOfAssignedAssignments,
                    'list_of_checked_assignment' => $responseListOfCheckedAssignments,
                    'is_holiday' => $isHoliday,
                    'holiday_id' => $holidayId,
                    'holiday_title' => $holidayTitle,
                    'holiday_description' => $holidayDescription,
                    'holiday_has_image' => $holidayHasImage,
                    'holiday_image_link' => $holidayImageLink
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

    public
    function listOfTeacherDivisionAssignment($userAccountId, $schoolDivId, $isDeleted)
    {
        try {
            $teacher = new teacher();
            $subject = new subject();
            $division = new division();
            $timetable = new timetable();
            $holiday = new holiday();
            $todayDate = getTodayDate();
            $tomorrowDate = new DateTime($todayDate);
            $tomorrowDate->modify('+1 day');

            $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($userAccountId);
            $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($userAccountId);

            $queryListOfAssignments = "select * from assignments where teacher_id = $userAccountId and is_deleted = $isDeleted
            and school_div_id = $schoolDivId;";
            $resultListOfAssignments = mysqli_query($this->con, $queryListOfAssignments);
            $responseListOfUpcomingAssignments = array();
            $responseListOfPendingAssignments = array();
            $responseListOfAssignedAssignments = array();
            $responseListOfCheckedAssignments = array();

            $isHoliday = $holiday->getUserHasHolidayFromDate($todayDate, $teacherUserPrimeId, $userAccountId, $teacherUserSubAccountType);

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getHolidayIdFromDate($todayDate, $teacherUserPrimeId, $userAccountId, $teacherUserSubAccountType);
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

            $responseListOfTodaysSubjectIds = array();

            if ($isHoliday > 0) {
                /* Do nothing */
            } else {
                $queryListOfTodaysLectures = "select * from timetable_daily where is_deleted = $isDeleted and teacher_id = $userAccountId 
                and start_time >= $todayDate and end_time < $tomorrowDate order by start_time desc;";
                $resultListOfTodaysLectures = mysqli_query($this->con, $queryListOfTodaysLectures);

                while ($row = mysqli_fetch_array($resultListOfTodaysLectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
                    $timetableSchoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);
                    if ($timetableSchoolDivId == $schoolDivId) {
                        array_push($responseListOfTodaysSubjectIds, $row['subject_id']);
                    }
                }
            }

            while ($row = mysqli_fetch_array($resultListOfAssignments)) {
                $assignmentId = $row['assignment_id'];
                $subjectId = $row['subject_id'];
                $schoolDivId = $row['school_div_id'];

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);

                $assignmentTitle = $row['title'];
                $assignmentDescription = $row['description'];
                $assignmentStartDate = $row['start_date'];
                $assignmentExpiryDate = $row['expiry_date'];

                $assignmentHasStudentOnlineSubmission = $this->getAssignmentHasStudentOnlineSubmission($assignmentId);
                $assignmentIsExpired = $row['is_expired'];
                $assignmentIsClosed = $row['is_closed'];

                $assignmentTotalNumberOfStudents = $this->getTotalNumberOfAssignmentStudents($assignmentId);
                $assignmentCheckNumberOfStudents = $this->getTotalNumberOfAssignmentCheckedStudents($assignmentId);

                if ($isHoliday > 0) {
                    /* Do nothing */
                } else {
                    /* Upcoming */

                    $convertedAssignmentExpiryDate = new DateTime($assignmentExpiryDate);
                    $convertedAssignmentExpiryDate = strtotime($convertedAssignmentExpiryDate);
                    $todayDate = new DateTime($todayDate);
                    $tomorrowDate = $todayDate;
                    $tomorrowDate->modify('+1 day');
                    $todayDate = strtotime($todayDate);
                    $tomorrowDate = strtotime($tomorrowDate);

                    if (in_array($subjectId, $responseListOfTodaysSubjectIds) or ($todayDate <= $convertedAssignmentExpiryDate and $convertedAssignmentExpiryDate < $tomorrowDate)) {

                        if ($assignmentIsExpired == 0 or $assignmentIsClosed == 0) {
                            array_push($responseListOfUpcomingAssignments, array(
                                'assignment_id' => $assignmentId,
                                'assignment_subject_has_image' => $subjectHasImage,
                                'assignment_subject_image_link' => $subjectImageLink,
                                'assignment_subject_abb' => $subjectAbb,
                                'assignment_subject_title' => $subjectTitle,

                                'assignment_title' => $assignmentTitle,
                                'assignment_description' => $assignmentDescription,

                                'assignment_start_date' => $assignmentStartDate,
                                'assignment_expiry_date' => $assignmentExpiryDate,
                                'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                                'assignment_is_expired' => $assignmentIsExpired,
                                'assignment_is_closed' => $assignmentIsClosed,

                                'assignment_school_div_name' => $schoolDivName,
                                'assignment_school_div_abb' => $schoolDivAbb,
                                'assignment_school_div_has_image' => $schoolDivHasImage,
                                'assignment_school_div_image_link' => $schoolDivImageLink,

                                'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                                'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                                'assignment_header_type' => "Upcoming"
                            ));
                        }
                    }
                }

                /* Pending */
                if ($assignmentIsClosed == 0 and $assignmentIsExpired > 0) {
                    array_push($responseListOfPendingAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Pending"
                    ));
                }

                /* Assigned */
                if ($assignmentIsExpired < 1) {
                    array_push($responseListOfAssignedAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Assigned"
                    ));
                }

                /* Checked */
                if ($assignmentIsClosed > 0) {
                    array_push($responseListOfCheckedAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Checked"
                    ));
                }
            }

            if (isset($responseListOfUpcomingAssignments) && isset($responseListOfPendingAssignments)
                && isset($responseListOfAssignedAssignments) && isset($responseListOfCheckedAssignments)
            ) {
                header('Content-Type: application/json');
                $json = array(
                    'list_of_upcoming_assignment' => $responseListOfUpcomingAssignments,
                    'list_of_pending_assignment' => $responseListOfPendingAssignments,
                    'list_of_assigned_assignment' => $responseListOfAssignedAssignments,
                    'list_of_checked_assignment' => $responseListOfCheckedAssignments,
                    'is_holiday' => $isHoliday,
                    'holiday_id' => $holidayId,
                    'holiday_title' => $holidayTitle,
                    'holiday_description' => $holidayDescription,
                    'holiday_has_image' => $holidayHasImage,
                    'holiday_image_link' => $holidayImageLink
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

    public
    function listOfSchoolClassAssignment($schoolId, $schoolClassId, $isDeleted)
    {
        try {
            $subject = new subject();
            $division = new division();
            $timetable = new timetable();
            $holiday = new holiday();
            $todayDate = getTodayDate();
            $tomorrowDate = new DateTime($todayDate);
            $tomorrowDate->modify('+1 day');

            $queryListOfAssignments = "select * from assignments where school_id = $schoolId and is_deleted = $isDeleted
            and school_class_id = $schoolClassId;";
            $resultListOfAssignments = mysqli_query($this->con, $queryListOfAssignments);
            $responseListOfUpcomingAssignments = array();
            $responseListOfPendingAssignments = array();
            $responseListOfAssignedAssignments = array();
            $responseListOfCheckedAssignments = array();

            $isHoliday = $holiday->getSchoolHasHolidayFromDate($todayDate, $schoolId);

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolHolidayIdFromDate($todayDate, $schoolId);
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

            $responseListOfTodaysSubjectIds = array();

            if ($isHoliday > 0) {
                /* Do nothing */
            } else {
                $queryListOfTodaysLectures = "select * from timetable_daily where is_deleted = $isDeleted and school_id = $schoolId 
                and start_time >= $todayDate and end_time < $tomorrowDate order by start_time desc;";
                $resultListOfTodaysLectures = mysqli_query($this->con, $queryListOfTodaysLectures);

                while ($row = mysqli_fetch_array($resultListOfTodaysLectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
                    $timetableSchoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);
                    $timetableSchoolClassId = $division->getSchoolClassIdFromSchoolDivId($timetableSchoolDivId);
                    if ($timetableSchoolClassId == $schoolClassId) {
                        array_push($responseListOfTodaysSubjectIds, $row['subject_id']);
                    }
                }
            }

            while ($row = mysqli_fetch_array($resultListOfAssignments)) {
                $assignmentId = $row['assignment_id'];
                $subjectId = $row['subject_id'];
                $schoolDivId = $row['school_div_id'];

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);

                $assignmentTitle = $row['title'];
                $assignmentDescription = $row['description'];
                $assignmentStartDate = $row['start_date'];
                $assignmentExpiryDate = $row['expiry_date'];

                $assignmentHasStudentOnlineSubmission = $this->getAssignmentHasStudentOnlineSubmission($assignmentId);
                $assignmentIsExpired = $row['is_expired'];
                $assignmentIsClosed = $row['is_closed'];

                $assignmentTotalNumberOfStudents = $this->getTotalNumberOfAssignmentStudents($assignmentId);
                $assignmentCheckNumberOfStudents = $this->getTotalNumberOfAssignmentCheckedStudents($assignmentId);

                if ($isHoliday > 0) {
                    /* Do nothing */
                } else {
                    /* Upcoming */

                    $convertedAssignmentExpiryDate = new DateTime($assignmentExpiryDate);
                    $convertedAssignmentExpiryDate = strtotime($convertedAssignmentExpiryDate);
                    $todayDate = new DateTime($todayDate);
                    $tomorrowDate = $todayDate;
                    $tomorrowDate->modify('+1 day');
                    $todayDate = strtotime($todayDate);
                    $tomorrowDate = strtotime($tomorrowDate);

                    if (in_array($subjectId, $responseListOfTodaysSubjectIds) or ($todayDate <= $convertedAssignmentExpiryDate and $convertedAssignmentExpiryDate < $tomorrowDate)) {

                        if ($assignmentIsExpired == 0 or $assignmentIsClosed == 0) {
                            array_push($responseListOfUpcomingAssignments, array(
                                'assignment_id' => $assignmentId,
                                'assignment_subject_has_image' => $subjectHasImage,
                                'assignment_subject_image_link' => $subjectImageLink,
                                'assignment_subject_abb' => $subjectAbb,
                                'assignment_subject_title' => $subjectTitle,

                                'assignment_title' => $assignmentTitle,
                                'assignment_description' => $assignmentDescription,

                                'assignment_start_date' => $assignmentStartDate,
                                'assignment_expiry_date' => $assignmentExpiryDate,
                                'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                                'assignment_is_expired' => $assignmentIsExpired,
                                'assignment_is_closed' => $assignmentIsClosed,

                                'assignment_school_div_name' => $schoolDivName,
                                'assignment_school_div_abb' => $schoolDivAbb,
                                'assignment_school_div_has_image' => $schoolDivHasImage,
                                'assignment_school_div_image_link' => $schoolDivImageLink,

                                'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                                'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                                'assignment_header_type' => "Upcoming"
                            ));
                        }
                    }
                }

                /* Pending */
                if ($assignmentIsClosed == 0 and $assignmentIsExpired > 0) {
                    array_push($responseListOfPendingAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Pending"
                    ));
                }

                /* Assigned */
                if ($assignmentIsExpired < 1) {
                    array_push($responseListOfAssignedAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Assigned"
                    ));
                }

                /* Checked */
                if ($assignmentIsClosed > 0) {
                    array_push($responseListOfCheckedAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Checked"
                    ));
                }
            }

            if (isset($responseListOfUpcomingAssignments) && isset($responseListOfPendingAssignments)
                && isset($responseListOfAssignedAssignments) && isset($responseListOfCheckedAssignments)
            ) {
                $json = array(
                    'list_of_upcoming_assignment' => $responseListOfUpcomingAssignments,
                    'list_of_pending_assignment' => $responseListOfPendingAssignments,
                    'list_of_assigned_assignment' => $responseListOfAssignedAssignments,
                    'list_of_checked_assignment' => $responseListOfCheckedAssignments,
                    'is_holiday' => $isHoliday,
                    'holiday_id' => $holidayId,
                    'holiday_title' => $holidayTitle,
                    'holiday_description' => $holidayDescription,
                    'holiday_has_image' => $holidayHasImage,
                    'holiday_image_link' => $holidayImageLink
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

    public
    function listOfSchoolDivAssignment($schoolId, $schoolDivId, $isDeleted)
    {
        try {
            $subject = new subject();
            $division = new division();
            $timetable = new timetable();
            $holiday = new holiday();
            $todayDate = getTodayDate();
            $tomorrowDate = new DateTime($todayDate);
            $tomorrowDate->modify('+1 day');

            $queryListOfAssignments = "select * from assignments where is_deleted = $isDeleted
            and school_div_id = $schoolDivId;";
            $resultListOfAssignments = mysqli_query($this->con, $queryListOfAssignments);
            $responseListOfUpcomingAssignments = array();
            $responseListOfPendingAssignments = array();
            $responseListOfAssignedAssignments = array();
            $responseListOfCheckedAssignments = array();

            $isHoliday = $holiday->getSchoolHasHolidayFromDate($todayDate, $schoolId);

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolHolidayIdFromDate($todayDate, $schoolId);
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

            $responseListOfTodaysSubjectIds = array();

            if ($isHoliday > 0) {
                /* Do nothing */
            } else {
                $queryListOfTodaysLectures = "select * from timetable_daily where is_deleted = $isDeleted and school_id = $schoolId 
                and start_time >= $todayDate and end_time < $tomorrowDate order by start_time desc;";
                $resultListOfTodaysLectures = mysqli_query($this->con, $queryListOfTodaysLectures);

                while ($row = mysqli_fetch_array($resultListOfTodaysLectures)) {
                    $timetableDailyId = $row['timetable_daily_id'];
                    $timetableId = $timetable->getTimetableIdFromTimetableDailyId($timetableDailyId);
                    $timetableSchoolDivId = $timetable->getSchoolDivIdFromTimetableId($timetableId);
                    if ($timetableSchoolDivId == $schoolDivId) {
                        array_push($responseListOfTodaysSubjectIds, $row['subject_id']);
                    }
                }
            }

            while ($row = mysqli_fetch_array($resultListOfAssignments)) {
                $assignmentId = $row['assignment_id'];
                $subjectId = $row['subject_id'];

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);

                $assignmentTitle = $row['title'];
                $assignmentDescription = $row['description'];
                $assignmentStartDate = $row['start_date'];
                $assignmentExpiryDate = $row['expiry_date'];

                $assignmentHasStudentOnlineSubmission = $this->getAssignmentHasStudentOnlineSubmission($assignmentId);
                $assignmentIsExpired = $row['is_expired'];
                $assignmentIsClosed = $row['is_closed'];

                $assignmentTotalNumberOfStudents = $this->getTotalNumberOfAssignmentStudents($assignmentId);
                $assignmentCheckNumberOfStudents = $this->getTotalNumberOfAssignmentCheckedStudents($assignmentId);

                if ($isHoliday > 0) {
                    /* Do nothing */
                } else {
                    /* Upcoming */

                    $convertedAssignmentExpiryDate = new DateTime($assignmentExpiryDate);
                    $convertedAssignmentExpiryDate = strtotime($convertedAssignmentExpiryDate);
                    $todayDate = new DateTime($todayDate);
                    $tomorrowDate = $todayDate;
                    $tomorrowDate->modify('+1 day');
                    $todayDate = strtotime($todayDate);
                    $tomorrowDate = strtotime($tomorrowDate);

                    if (in_array($subjectId, $responseListOfTodaysSubjectIds) or ($todayDate <= $convertedAssignmentExpiryDate and $convertedAssignmentExpiryDate < $tomorrowDate)) {

                        if ($assignmentIsExpired == 0 or $assignmentIsClosed == 0) {
                            array_push($responseListOfUpcomingAssignments, array(
                                'assignment_id' => $assignmentId,
                                'assignment_subject_has_image' => $subjectHasImage,
                                'assignment_subject_image_link' => $subjectImageLink,
                                'assignment_subject_abb' => $subjectAbb,
                                'assignment_subject_title' => $subjectTitle,

                                'assignment_title' => $assignmentTitle,
                                'assignment_description' => $assignmentDescription,

                                'assignment_start_date' => $assignmentStartDate,
                                'assignment_expiry_date' => $assignmentExpiryDate,
                                'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                                'assignment_is_expired' => $assignmentIsExpired,
                                'assignment_is_closed' => $assignmentIsClosed,

                                'assignment_school_div_name' => $schoolDivName,
                                'assignment_school_div_abb' => $schoolDivAbb,
                                'assignment_school_div_has_image' => $schoolDivHasImage,
                                'assignment_school_div_image_link' => $schoolDivImageLink,

                                'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                                'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                                'assignment_header_type' => "Upcoming"
                            ));
                        }
                    }
                }

                /* Pending */
                if ($assignmentIsClosed == 0 and $assignmentIsExpired > 0) {
                    array_push($responseListOfPendingAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Pending"
                    ));
                }

                /* Assigned */
                if ($assignmentIsExpired < 1) {
                    array_push($responseListOfAssignedAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Assigned"
                    ));
                }

                /* Checked */
                if ($assignmentIsClosed > 0) {
                    array_push($responseListOfCheckedAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Checked"
                    ));
                }
            }

            if (isset($responseListOfUpcomingAssignments) && isset($responseListOfPendingAssignments)
                && isset($responseListOfAssignedAssignments) && isset($responseListOfCheckedAssignments)
            ) {
                header('Content-Type: application/json');
                $json = array(
                    'list_of_upcoming_assignment' => $responseListOfUpcomingAssignments,
                    'list_of_pending_assignment' => $responseListOfPendingAssignments,
                    'list_of_assigned_assignment' => $responseListOfAssignedAssignments,
                    'list_of_checked_assignment' => $responseListOfCheckedAssignments,
                    'is_holiday' => $isHoliday,
                    'holiday_id' => $holidayId,
                    'holiday_title' => $holidayTitle,
                    'holiday_description' => $holidayDescription,
                    'holiday_has_image' => $holidayHasImage,
                    'holiday_image_link' => $holidayImageLink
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

    public
    function listOfSubjectAssignment($subjectId, $schoolId, $isDeleted)
    {
        try {
            $subject = new subject();
            $division = new division();
            $holiday = new holiday();
            $todayDate = getTodayDate();
            $tomorrowDate = new DateTime($todayDate);
            $tomorrowDate->modify('+1 day');

            $queryListOfAssignments = "select * from assignments where is_deleted = $isDeleted
            and subject_id = $subjectId;";
            $resultListOfAssignments = mysqli_query($this->con, $queryListOfAssignments);
            $responseListOfUpcomingAssignments = array();
            $responseListOfPendingAssignments = array();
            $responseListOfAssignedAssignments = array();
            $responseListOfCheckedAssignments = array();

            $isHoliday = $holiday->getSchoolHasHolidayFromDate($todayDate, $schoolId);

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolHolidayIdFromDate($todayDate, $schoolId);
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

            $responseListOfTodaysSubjectIds = array();

            if ($isHoliday > 0) {
                /* Do nothing */
            } else {
                $queryListOfTodaysLectures = "select subject_id from timetable_daily where is_deleted = $isDeleted and school_id = $schoolId 
                and start_time >= $todayDate and end_time < $tomorrowDate order by start_time desc;";
                $resultListOfTodaysLectures = mysqli_query($this->con, $queryListOfTodaysLectures);

                while ($row = mysqli_fetch_array($resultListOfTodaysLectures)) {
                    array_push($responseListOfTodaysSubjectIds, $row['subject_id']);
                }
            }

            while ($row = mysqli_fetch_array($resultListOfAssignments)) {
                $assignmentId = $row['assignment_id'];
                $subjectId = $row['subject_id'];
                $schoolDivId = $row['school_div_id'];

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);

                $assignmentTitle = $row['title'];
                $assignmentDescription = $row['description'];
                $assignmentStartDate = $row['start_date'];
                $assignmentExpiryDate = $row['expiry_date'];

                $assignmentHasStudentOnlineSubmission = $this->getAssignmentHasStudentOnlineSubmission($assignmentId);
                $assignmentIsExpired = $row['is_expired'];
                $assignmentIsClosed = $row['is_closed'];

                $assignmentTotalNumberOfStudents = $this->getTotalNumberOfAssignmentStudents($assignmentId);
                $assignmentCheckNumberOfStudents = $this->getTotalNumberOfAssignmentCheckedStudents($assignmentId);

                if ($isHoliday > 0) {
                    /* Do nothing */
                } else {
                    /* Upcoming */
                    $convertedAssignmentExpiryDate = new DateTime($assignmentExpiryDate);
                    $convertedAssignmentExpiryDate = strtotime($convertedAssignmentExpiryDate);
                    $todayDate = new DateTime($todayDate);
                    $tomorrowDate = $todayDate;
                    $tomorrowDate->modify('+1 day');
                    $todayDate = strtotime($todayDate);
                    $tomorrowDate = strtotime($tomorrowDate);

                    if (in_array($subjectId, $responseListOfTodaysSubjectIds) or ($todayDate <= $convertedAssignmentExpiryDate and $convertedAssignmentExpiryDate < $tomorrowDate)) {

                        if ($assignmentIsExpired == 0 or $assignmentIsClosed == 0) {
                            array_push($responseListOfUpcomingAssignments, array(
                                'assignment_id' => $assignmentId,
                                'assignment_subject_has_image' => $subjectHasImage,
                                'assignment_subject_image_link' => $subjectImageLink,
                                'assignment_subject_abb' => $subjectAbb,
                                'assignment_subject_title' => $subjectTitle,

                                'assignment_title' => $assignmentTitle,
                                'assignment_description' => $assignmentDescription,

                                'assignment_start_date' => $assignmentStartDate,
                                'assignment_expiry_date' => $assignmentExpiryDate,
                                'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                                'assignment_is_expired' => $assignmentIsExpired,
                                'assignment_is_closed' => $assignmentIsClosed,

                                'assignment_school_div_name' => $schoolDivName,
                                'assignment_school_div_abb' => $schoolDivAbb,
                                'assignment_school_div_has_image' => $schoolDivHasImage,
                                'assignment_school_div_image_link' => $schoolDivImageLink,

                                'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                                'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                                'assignment_header_type' => "Upcoming"
                            ));
                        }
                    }
                }

                /* Pending */
                if ($assignmentIsClosed == 0 and $assignmentIsExpired > 0) {
                    array_push($responseListOfPendingAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Pending"
                    ));
                }

                /* Assigned */
                if ($assignmentIsExpired < 1) {
                    array_push($responseListOfAssignedAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Assigned"
                    ));
                }

                /* Checked */
                if ($assignmentIsClosed > 0) {
                    array_push($responseListOfCheckedAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Checked"
                    ));
                }
            }

            if (isset($responseListOfUpcomingAssignments) && isset($responseListOfPendingAssignments)
                && isset($responseListOfAssignedAssignments) && isset($responseListOfCheckedAssignments)
            ) {
                header('Content-Type: application/json');
                $json = array(
                    'list_of_upcoming_assignment' => $responseListOfUpcomingAssignments,
                    'list_of_pending_assignment' => $responseListOfPendingAssignments,
                    'list_of_assigned_assignment' => $responseListOfAssignedAssignments,
                    'list_of_checked_assignment' => $responseListOfCheckedAssignments,
                    'is_holiday' => $isHoliday,
                    'holiday_id' => $holidayId,
                    'holiday_title' => $holidayTitle,
                    'holiday_description' => $holidayDescription,
                    'holiday_has_image' => $holidayHasImage,
                    'holiday_image_link' => $holidayImageLink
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

    public
    function listOfSchoolAssignment($schoolId, $isDeleted)
    {
        try {
            $subject = new subject();
            $division = new division();
            $holiday = new holiday();
            $todayDate = getTodayDate();
            $tomorrowDate = new DateTime($todayDate);
            $tomorrowDate->modify('+1 day');

            $queryListOfAssignments = "select * from assignments where is_deleted = $isDeleted
            and school_id = $schoolId;";
            $resultListOfAssignments = mysqli_query($this->con, $queryListOfAssignments);
            $responseListOfUpcomingAssignments = array();
            $responseListOfPendingAssignments = array();
            $responseListOfAssignedAssignments = array();
            $responseListOfCheckedAssignments = array();

            $isHoliday = $holiday->getSchoolHasHolidayFromDate($todayDate, $schoolId);

            if ($isHoliday) {
                $isHoliday = 1;
                $holidayId = $holiday->getSchoolHolidayIdFromDate($todayDate, $schoolId);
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

            $responseListOfTodaysSubjectIds = array();

            if ($isHoliday > 0) {
                /* Do nothing */
            } else {
                $queryListOfTodaysLectures = "select subject_id from timetable_daily where is_deleted = $isDeleted and school_id = $schoolId 
                and start_time >= $todayDate and end_time < $tomorrowDate order by start_time desc;";
                $resultListOfTodaysLectures = mysqli_query($this->con, $queryListOfTodaysLectures);

                while ($row = mysqli_fetch_array($resultListOfTodaysLectures)) {
                    array_push($responseListOfTodaysSubjectIds, $row['subject_id']);
                }
            }

            while ($row = mysqli_fetch_array($resultListOfAssignments)) {
                $assignmentId = $row['assignment_id'];
                $subjectId = $row['subject_id'];
                $schoolDivId = $row['school_div_id'];

                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);

                $assignmentTitle = $row['title'];
                $assignmentDescription = $row['description'];
                $assignmentStartDate = $row['start_date'];
                $assignmentExpiryDate = $row['expiry_date'];

                $assignmentHasStudentOnlineSubmission = $this->getAssignmentHasStudentOnlineSubmission($assignmentId);
                $assignmentIsExpired = $row['is_expired'];
                $assignmentIsClosed = $row['is_closed'];

                $assignmentTotalNumberOfStudents = $this->getTotalNumberOfAssignmentStudents($assignmentId);
                $assignmentCheckNumberOfStudents = $this->getTotalNumberOfAssignmentCheckedStudents($assignmentId);

                if ($isHoliday > 0) {
                    /* Do nothing */
                } else {
                    /* Upcoming */
                    $convertedAssignmentExpiryDate = new DateTime($assignmentExpiryDate);
                    $convertedAssignmentExpiryDate = strtotime($convertedAssignmentExpiryDate);
                    $todayDate = new DateTime($todayDate);
                    $tomorrowDate = $todayDate;
                    $tomorrowDate->modify('+1 day');
                    $todayDate = strtotime($todayDate);
                    $tomorrowDate = strtotime($tomorrowDate);

                    if (in_array($subjectId, $responseListOfTodaysSubjectIds) or ($todayDate <= $convertedAssignmentExpiryDate and $convertedAssignmentExpiryDate < $tomorrowDate)) {

                        if ($assignmentIsExpired == 0 or $assignmentIsClosed == 0) {
                            array_push($responseListOfUpcomingAssignments, array(
                                'assignment_id' => $assignmentId,
                                'assignment_subject_has_image' => $subjectHasImage,
                                'assignment_subject_image_link' => $subjectImageLink,
                                'assignment_subject_abb' => $subjectAbb,
                                'assignment_subject_title' => $subjectTitle,

                                'assignment_title' => $assignmentTitle,
                                'assignment_description' => $assignmentDescription,

                                'assignment_start_date' => $assignmentStartDate,
                                'assignment_expiry_date' => $assignmentExpiryDate,
                                'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                                'assignment_is_expired' => $assignmentIsExpired,
                                'assignment_is_closed' => $assignmentIsClosed,

                                'assignment_school_div_name' => $schoolDivName,
                                'assignment_school_div_abb' => $schoolDivAbb,
                                'assignment_school_div_has_image' => $schoolDivHasImage,
                                'assignment_school_div_image_link' => $schoolDivImageLink,

                                'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                                'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                                'assignment_header_type' => "Upcoming"
                            ));
                        }
                    }
                }

                /* Pending */
                if ($assignmentIsClosed == 0 and $assignmentIsExpired > 0) {
                    array_push($responseListOfPendingAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Pending"
                    ));
                }

                /* Assigned */
                if ($assignmentIsExpired < 1) {
                    array_push($responseListOfAssignedAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Assigned"
                    ));
                }

                /* Checked */
                if ($assignmentIsClosed > 0) {
                    array_push($responseListOfCheckedAssignments, array(
                        'assignment_id' => $assignmentId,
                        'assignment_subject_has_image' => $subjectHasImage,
                        'assignment_subject_image_link' => $subjectImageLink,
                        'assignment_subject_abb' => $subjectAbb,
                        'assignment_subject_title' => $subjectTitle,

                        'assignment_title' => $assignmentTitle,
                        'assignment_description' => $assignmentDescription,

                        'assignment_start_date' => $assignmentStartDate,
                        'assignment_expiry_date' => $assignmentExpiryDate,
                        'assignment_has_student_online_submission' => $assignmentHasStudentOnlineSubmission,
                        'assignment_is_expired' => $assignmentIsExpired,
                        'assignment_is_closed' => $assignmentIsClosed,

                        'assignment_school_div_name' => $schoolDivName,
                        'assignment_school_div_abb' => $schoolDivAbb,
                        'assignment_school_div_has_image' => $schoolDivHasImage,
                        'assignment_school_div_image_link' => $schoolDivImageLink,

                        'assignment_total_number_of_students' => $assignmentTotalNumberOfStudents,
                        'assignment_check_number_of_students' => $assignmentCheckNumberOfStudents,
                        'assignment_header_type' => "Checked"
                    ));
                }
            }

            if (isset($responseListOfUpcomingAssignments) && isset($responseListOfPendingAssignments)
                && isset($responseListOfAssignedAssignments) && isset($responseListOfCheckedAssignments)
            ) {
                header('Content-Type: application/json');
                $json = array(
                    'list_of_upcoming_assignment' => $responseListOfUpcomingAssignments,
                    'list_of_pending_assignment' => $responseListOfPendingAssignments,
                    'list_of_assigned_assignment' => $responseListOfAssignedAssignments,
                    'list_of_checked_assignment' => $responseListOfCheckedAssignments,
                    'is_holiday' => $isHoliday,
                    'holiday_id' => $holidayId,
                    'holiday_title' => $holidayTitle,
                    'holiday_description' => $holidayDescription,
                    'holiday_has_image' => $holidayHasImage,
                    'holiday_image_link' => $holidayImageLink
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

    public
    function teacherStudentSubmittedAssignment($assignmentResultId)
    {
        try {
            $isPending = 1;

            $stmt = $this->con->prepare("UPDATE assignment_results SET is_pending = ?,
                date_modified = ? WHERE assignment_results.assignment_result_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isPending, $dateModified, $assignmentResultId);
            if ($stmt->execute()) {
                $stmt->close();

                $assignmentId = $this->getAssignmentIdFromAssignmentResultId($assignmentResultId);
                $studentId = $this->getStudentIdFromAssignmentResultId($assignmentResultId);

                $this->notifyStudentOfTeacherHasReceivedSubmittedAssignment($assignmentId, $studentId);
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

    private
    function getAssignmentPassingGrade($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT passing_grade FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
            if ($stmt->execute()) {
                $stmt->bind_result($maxGrade);
                $stmt->fetch();
                $stmt->close();
                return $maxGrade;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getAssignmentMaxGrade($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT max_grade FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
            if ($stmt->execute()) {
                $stmt->bind_result($maxGrade);
                $stmt->fetch();
                $stmt->close();
                return $maxGrade;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getAssignmentHasStudentOnlineSubmission($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_student_online_submission 
            FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasStudentOnlineSubmission);
                $stmt->fetch();
                $stmt->close();
                return $hasStudentOnlineSubmission;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getAssignmentHasGrading($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_grading FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasGrading);
                $stmt->fetch();
                $stmt->close();
                return $hasGrading;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getAssignmentIsExpired($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_expired FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
            if ($stmt->execute()) {
                $stmt->bind_result($isExpired);
                $stmt->fetch();
                $stmt->close();
                return $isExpired;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getAssignmentStartNotificationIsSent($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT start_notification_sent 
            FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
            if ($stmt->execute()) {
                $stmt->bind_result($startNotificationSent);
                $stmt->fetch();
                $stmt->close();
                return $startNotificationSent;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getTeacherIdFromAssignmentId($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_id FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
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

    private
    function getStudentIdFromAssignmentResultId($assignmentResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM assignment_results WHERE assignment_result_id = ?;");
            $stmt->bind_param("i", $assignmentResultId);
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

    private
    function getAssignmentIdFromAssignmentResultId($assignmentResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT assignment_id FROM assignment_results WHERE assignment_result_id = ?;");
            $stmt->bind_param("i", $assignmentResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($assignmentId);
                $stmt->fetch();
                $stmt->close();
                return $assignmentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private
    function getIsClosedFromAssignmentId($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_closed FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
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

    public
    function setIsClosedFromAssignmentId($assignmentId, $isClosed)
    {
        try {
            $stmt = $this->con->prepare("UPDATE assignments SET is_closed=?,
            date_modified=? WHERE assignments.assignment_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isClosed, $dateModified, $assignmentId);
            if($stmt->execute()){
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function closeAssignmentIfOver($assignmentId)
    {
        $checkedByTeacher = 0;
        $isDeleted = 0;
        $isClosed = 1;

        $stmt = $this->con->prepare("SELECT assignment_result_id FROM assignment_results 
        WHERE assignment_id = ? AND checked_by_teacher = ? AND is_deleted = ?;");
        $stmt->bind_param("iii", $assignmentId, $checkedByTeacher, $isDeleted);
        if($stmt->execute()){
            $stmt->store_result();
            if ($stmt->num_rows > 0) {
                /* Assignment is not over*/
                $stmt->close();
                return false;
            } else {
                /* Assignment is over*/
                if ($this->setIsClosedFromAssignmentId($assignmentId, $isClosed)) {
                    $stmt->close();
                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            }
        }else{
            $stmt->close();
            return false;
        }
    }

    private
    function setRanksOfAssignment($assignmentId)
    {
        $isDeleted = 0;
        $iterator = 0;
        $rank = 0;
        $lastScore = false;
        $queryListOfStudentsAssignment = "select assignment_result_id, grade, rank from assignment_results 
        where assignment_id = $assignmentId and is_deleted = $isDeleted order by grade desc;";
        $resultListOfStudentsAssignment = mysqli_query($this->con, $queryListOfStudentsAssignment);
        while ($row = mysqli_fetch_array($resultListOfStudentsAssignment)) {
            $iterator++;
            $assignmentResultId = $row['assignment_result_id'];
            $obtainedScore = $row['grade'];
            $currentRank = $row['rank'];

            if ($lastScore != $obtainedScore) {
                $lastScore = $obtainedScore;
                $rank = $iterator;
            }

            if ($currentRank == $rank) {
                /* Do nothing */
            } else {
                $this->updateStudentAssignmentRank($assignmentResultId, $rank);
            }
        }
    }

    private
    function getTotalNumberOfAssignmentStudents($assignmentId)
    {
        $isDeleted = 0;
        $counter = 0;
        $queryListOfStudentsAssignment = "select assignment_result_id from assignment_results 
        where assignment_id = $assignmentId and is_deleted = $isDeleted;";
        $resultListOfStudentsAssignment = mysqli_query($this->con, $queryListOfStudentsAssignment);
        while ($row = mysqli_fetch_array($resultListOfStudentsAssignment)) {
            $counter++;
        }
        return $counter;
    }

    private
    function getTotalNumberOfAssignmentPendingStudents($assignmentId)
    {
        $isDeleted = 0;
        $counter = 0;
        $isPending = 1;
        $queryListOfStudentsAssignment = "select assignment_result_id from assignment_results 
        where assignment_id = $assignmentId and is_deleted = $isDeleted and is_pending=$isPending;";
        $resultListOfStudentsAssignment = mysqli_query($this->con, $queryListOfStudentsAssignment);
        while ($row = mysqli_fetch_array($resultListOfStudentsAssignment)) {
            $counter++;
        }
        return $counter;
    }

    private
    function getTotalNumberOfAssignmentCheckedStudents($assignmentId)
    {
        $isDeleted = 0;
        $counter = 0;
        $checkedByTeacher = 1;
        $queryListOfStudentsAssignment = "select assignment_result_id from assignment_results 
        where assignment_id = $assignmentId and is_deleted = $isDeleted and checked_by_teacher = $checkedByTeacher;";
        $resultListOfStudentsAssignment = mysqli_query($this->con, $queryListOfStudentsAssignment);
        while ($row = mysqli_fetch_array($resultListOfStudentsAssignment)) {
            $counter++;
        }
        return $counter;
    }

    private
    function getHighestGradeAssignment($assignmentId)
    {
        $isDeleted = 0;
        $checkedByTeacher = 1;
        $highestGrade = 0;
        $queryListOfStudentsAssignment = "select grade from assignment_results where assignment_id = $assignmentId 
        and is_deleted = $isDeleted and checked_by_teacher = $checkedByTeacher;";
        $resultListOfStudentsAssignment = mysqli_query($this->con, $queryListOfStudentsAssignment);
        while ($row = mysqli_fetch_array($resultListOfStudentsAssignment)) {
            if ($row['grade'] > $highestGrade) {
                $highestGrade = $row['grade'];
            }
        }
        return $highestGrade;
    }

    private
    function getLowestGradeAssignment($assignmentId)
    {
        $isDeleted = 0;
        $checkedByTeacher = 1;
        $lowestGrade = $this->getAssignmentMaxGrade($assignmentId);
        $queryListOfStudentsAssignment = "select grade from assignment_results where assignment_id = $assignmentId 
        and is_deleted = $isDeleted and checked_by_teacher = $checkedByTeacher;";
        $resultListOfStudentsAssignment = mysqli_query($this->con, $queryListOfStudentsAssignment);
        while ($row = mysqli_fetch_array($resultListOfStudentsAssignment)) {
            if ($lowestGrade > $row['grade']) {
                $lowestGrade = $row['grade'];
            }
        }
        return $lowestGrade;
    }

    private
    function getAverageGradeAssignment($assignmentId)
    {
        $isDeleted = 0;
        $checkedByTeacher = 1;
        $averageGrade = 0;
        $queryListOfStudentsAssignment = "select grade from assignment_results where assignment_id = $assignmentId 
        and is_deleted = $isDeleted and checked_by_teacher = $checkedByTeacher;";
        $resultListOfStudentsAssignment = mysqli_query($this->con, $queryListOfStudentsAssignment);
        while ($row = mysqli_fetch_array($resultListOfStudentsAssignment)) {
            if ($row['grade'] > 0) {
                $averageGrade = ($row['grade'] + $averageGrade) / 2;
            }
        }
        return round($averageGrade);
    }

    private
    function checkIfAllGradesAreSet($assignmentId)
    {
        $isDeleted = 0;
        $checker = 0;
        $queryListOfStudentsAssignment = "select grade from assignment_results where assignment_id = $assignmentId and is_deleted =$isDeleted;";
        $resultListOfStudentsAssignment = mysqli_query($this->con, $queryListOfStudentsAssignment);
        while ($row = mysqli_fetch_array($resultListOfStudentsAssignment)) {
            $grade = $row['grade'];
            if ($grade == 0) {
                $checker++;
            }
        }
        if ($checker > 0) {
            return false;
        } else {
            return true;
        }
    }

    public
    function generateStudentListAssignmentResult($assignmentId, $userAccountId, $schoolDivId, $subjectId)
    {
        $subject = new subject();
        $isDeleted = 0;
        $queryListOfStudentsSchoolDivision = "select student_id from prime_students 
        where school_div_id = $schoolDivId and is_deleted = $isDeleted;";
        $resultListOfStudentsSchoolDivision = mysqli_query($this->con, $queryListOfStudentsSchoolDivision);
        while ($row = mysqli_fetch_array($resultListOfStudentsSchoolDivision)) {
            $studentId = $row['student_id'];
            if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                $this->createStudentAssignmentResult($assignmentId, $userAccountId, $studentId);
            }
        }
        return true;
    }

    private
    function createStudentAssignmentResult($assignmentId, $userAccountId, $studentId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO assignment_results (assignment_id,teacher_id,student_id,rank,
            grade,is_deleted,completed_by_student,checked_by_teacher,teacher_has_commented,teacher_comment,
            is_pending,is_resubmission,student_submission_link,checked_for_plagiarism,plagiarism_result_link,plagiarism_result,
            date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $dateCreated = getServerTimeComplete();
            $rank = 0;
            $grade = 0;
            $isDeleted = 0;
            $completedByStudent = 0;
            $checkedByTeacher = 0;
            $teacherHasCommented = 0;
            $teacherComment = "";
            $isPending = 1;
            $isResubmission = 0;
            $studentSubmissionLink = "";
            $checkedForPlagiarism = 0;
            $plagiarismResultLink = "";
            $plagiarismResult = 0;

            $stmt->bind_param("iiiiiiiiisiisisiss", $assignmentId, $userAccountId, $studentId, $rank,
                $grade, $isDeleted, $completedByStudent, $checkedByTeacher, $teacherHasCommented, $teacherComment,
                $isPending, $isResubmission, $studentSubmissionLink, $checkedForPlagiarism, $plagiarismResultLink, $plagiarismResult,
                $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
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

    private
    function studentExistsAssignmentResult($assignmentId, $studentId)
    {
        $stmt = $this->con->prepare("SELECT assignment_result_id FROM assignment_results 
        WHERE assignment_id = ? AND student_id = ?;");
        $stmt->bind_param("ii", $assignmentId, $studentId);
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

    private
    function getAssignmentResultIdFromAssignmentIdAndStudentId($assignmentId, $studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT assignment_result_id FROM assignment_results 
            WHERE assignment_id = ? AND student_id = ?;");
            $stmt->bind_param("ii", $assignmentId, $studentId);
            if ($stmt->execute()) {
                $stmt->bind_result($type);
                $stmt->fetch();
                $stmt->close();
                return $type;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getTypeFromAssignmentId($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT type FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
            if ($stmt->execute()) {
                $stmt->bind_result($type);
                $stmt->fetch();
                $stmt->close();
                return $type;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getCheckForPlagiarismFromAssignmentId($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT check_for_plagiarism FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
            if ($stmt->execute()) {
                $stmt->bind_result($checkForPlagiarism);
                $stmt->fetch();
                $stmt->close();
                return $checkForPlagiarism;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getSchoolIdFromAssignmentId($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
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

    private
    function getSchoolDivIdFromAssignmentId($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_div_id FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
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

    private
    function getSubjectIdFromAssignmentId($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_id FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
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

    public function getIndividualAssignment($assignmentId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $queryIndividualAssignment = "select assignment_id, type, teacher_id, is_deleted,
            title, description, link, is_expired, is_session_to_session,is_closed,
            start_date, expiry_date, each_assignment_is_unique, has_student_online_submission, has_grading, check_for_plagiarism,
            passing_grade,max_grade, subject_id, school_div_id, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created, date_modified,from_session_id,to_session_id
            from assignments where assignment_id = $assignmentId limit 1;";
            $responseIndividualAssignment = array();
            $user = new user();
            $teacher = new teacher();
            $subject = new subject();
            $division = new division();
            $session = new session();
            $timetable = new timetable();

            $resultIndividualAssignment = mysqli_query($this->con, $queryIndividualAssignment);
            while ($row = mysqli_fetch_array($resultIndividualAssignment)) {
                $assignmentId = $row['assignment_id'];
                $assignmentType = $row['type'];

                $teacherId = $row['teacher_id'];
                $isDeleted = $row['is_deleted'];

                $title = $row['title'];
                $description = $row['description'];
                $link = $row['link'];
                $isExpired = $row['is_expired'];
                $isSessionToSession = $row['is_session_to_session'];
                $isClosed = $row['is_closed'];
                $startDate = $row['start_date'];
                $expiryDate = $row['expiry_date'];
                $eachStudentIsUnique = $row['each_assignment_is_unique'];
                $hasStudentOnlineSubmission = $row['has_student_online_submission'];
                $hasGrading = $row['has_grading'];
                $checkForPlagiarism = $row['check_for_plagiarism'];
                $passingGrade = $row['passing_grade'];
                $maxGrade = $row['max_grade'];

                $subjectId = $row['subject_id'];
                $schoolDivId = $row['school_div_id'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                if($isSessionToSession > 0){
                    $fromSessionId = $row['from_session_id'];
                    $toSessionId = $row['to_session_id'];

                    $fromSessionTitle = $session->getSessionTitleFromSessionId($fromSessionId);
                    $fromSessionHasImage = 0;
                    $fromSessionImageLink = "";
                    $fromSessionAbb = $session->getSessionNumberFromSessionId($fromSessionId);
                    $fromSessionTimetableDailyId = $session->getTimetableDailyIdFromSessionId($fromSessionId);
                    $fromSessionTimetableId = $timetable->getTimetableIdFromTimetableDailyId($fromSessionTimetableDailyId);
                    $fromSessionTimetableDate = $timetable->getDateFromTimetableId($fromSessionTimetableId);
                    $fromSessionTimetableDailyStartTime = $timetable->getStartTimeFromTimetableDailyId($fromSessionTimetableDailyId);
                    $fromSessionTimetableDailyEndTime = $timetable->getEndTimeFromTimetableDailyId($fromSessionTimetableDailyId);

                    $fromSessionTimetableDate = new DateTime($fromSessionTimetableDate);
                    $fromSessionTimetableDate = $fromSessionTimetableDate->format('jS F l');

                    $fromSessionTimetableDailyStartTime = new DateTime($fromSessionTimetableDailyStartTime);
                    $fromSessionTimetableDailyStartTime = $fromSessionTimetableDailyStartTime->format("g i a");

                    $fromSessionTimetableDailyEndTime = new DateTime($fromSessionTimetableDailyEndTime);
                    $fromSessionTimetableDailyEndTime = $fromSessionTimetableDailyEndTime->format("g i a");
                    
                    $fromSessionDescription = $fromSessionTimetableDate."\n"."From - ".$fromSessionTimetableDailyStartTime.", To - ".$fromSessionTimetableDailyEndTime;

                    $toSessionTitle = $session->getSessionTitleFromSessionId($toSessionId);
                    $toSessionHasImage = 0;
                    $toSessionImageLink = "";
                    $toSessionAbb = $session->getSessionNumberFromSessionId($toSessionId);
                    $toSessionTimetableDailyId = $session->getTimetableDailyIdFromSessionId($toSessionId);
                    $toSessionTimetableId = $timetable->getTimetableIdFromTimetableDailyId($toSessionTimetableDailyId);
                    $toSessionTimetableDate = $timetable->getDateFromTimetableId($toSessionTimetableId);
                    $toSessionTimetableDailyStartTime = $timetable->getStartTimeFromTimetableDailyId($toSessionTimetableDailyId);
                    $toSessionTimetableDailyEndTime = $timetable->getEndTimeFromTimetableDailyId($toSessionTimetableDailyId);

                    $toSessionTimetableDate = new DateTime($toSessionTimetableDate);
                    $toSessionTimetableDate = $toSessionTimetableDate->format('jS F l');

                    $toSessionTimetableDailyStartTime = new DateTime($toSessionTimetableDailyStartTime);
                    $toSessionTimetableDailyStartTime = $toSessionTimetableDailyStartTime->format("g i a");

                    $toSessionTimetableDailyEndTime = new DateTime($toSessionTimetableDailyEndTime);
                    $toSessionTimetableDailyEndTime = $toSessionTimetableDailyEndTime->format("g i a");

                    $toSessionDescription = $toSessionTimetableDate."\n"."From - ".$toSessionTimetableDailyStartTime.", To - ".$toSessionTimetableDailyEndTime;
                }else{
                    $fromSessionId = "";
                    $fromSessionTitle = "";
                    $fromSessionHasImage = 0;
                    $fromSessionImageLink = "";
                    $fromSessionAbb = "";
                    $fromSessionDescription = "";

                    $toSessionId = "";
                    $toSessionTitle = "";
                    $toSessionHasImage = 0;
                    $toSessionImageLink = "";
                    $toSessionAbb = "";
                    $toSessionDescription = "";
                }

                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
                $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                if($teacherHasImage > 0){
                    $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                    $teacherAbb = "";
                }else{
                    $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                    $teacherImageLink = "";
                }

                $assignmentStartDate = new DateTime($startDate);
                $assignmentStartDate = $assignmentStartDate->format('d-m-Y');

                $assignmentStartTime = new DateTime($startDate);
                $assignmentStartTime = $assignmentStartTime->format('H:i');

                $assignmentExpiryDate = new DateTime($expiryDate);
                $assignmentExpiryDate = $assignmentExpiryDate->format('d-m-Y');

                $assignmentExpiryTime = new DateTime($expiryDate);
                $assignmentExpiryTime = $assignmentExpiryTime->format('H:i');

                if (strcasecmp($link, '') == 0) {
                    $assignmentPaperUploaded = 0;
                } else {
                    $assignmentPaperUploaded = 1;
                }

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                if($subjectHasImage > 0){
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = "";
                }else{
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectImageLink = "";
                }

                $divisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $divisionHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                if($divisionHasImage > 0){
                    $divisionImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $divisionAbb = "";
                }else{
                    $divisionImageLink = "";
                    $divisionAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                }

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
                    '1' => $assignmentId,
                    '2' => $assignmentType,

                    '3' => $teacherName,
                    '4' => $teacherUserSubAccountType,
                    '5' => $teacherHasImage,
                    '6' => $teacherImageLink,
                    '7' => $teacherAbb,
                    '8' => $isDeleted,

                    '9' => $title,
                    'a' => $description,
                    'b' => $link,
                    'c' => $isExpired,
                    'd' => $isSessionToSession,
                    'e' => $isClosed,

                    'f' => $eachStudentIsUnique,
                    'g' => $hasStudentOnlineSubmission,
                    'h' => $hasGrading,
                    'i' => $checkForPlagiarism,
                    'j' => $passingGrade,
                    'k' => $maxGrade,

                    'l' => $assignmentPaperUploaded,

                    'm' => $subjectId,
                    'n' => $subjectTitle,
                    'o' => $subjectHasImage,
                    'p' => $subjectImageLink,
                    'q' => $subjectAbb,

                    'r' => $assignmentStartDate,
                    's' => $assignmentStartTime,
                    't' => $assignmentExpiryDate,
                    'u' => $assignmentExpiryTime,

                    'v' => $schoolDivId,
                    'w' => $divisionName,
                    'x' => $divisionHasImage,
                    'y' => $divisionImageLink,
                    'z' => $divisionAbb,

                    'a1' => $createdByUserName,
                    'a2' => $createdByUserHasImage,
                    'a3' => $createdByUserImageLink,
                    'a4' => $createdByUserAbb,
                    'a5' => $createdByUserSubAccountType,

                    'a6' => $dateCreated,
                    'a7' => $dateModified,
                    'a8' => $isCreator,

                    'a9' => $fromSessionId,
                    'b1' => $fromSessionTitle,
                    'b2' => $fromSessionHasImage,
                    'b3' => $fromSessionImageLink,
                    'b4' => $fromSessionAbb,
                    'b5' => $fromSessionDescription,

                    'b6' => $toSessionId,
                    'b7' => $toSessionTitle,
                    'b8' => $toSessionHasImage,
                    'b9' => $toSessionImageLink,
                    'c1' => $toSessionAbb,
                    'c2' => $toSessionDescription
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

    public function selectAssignmentToAddStudents($schoolId, $selectId)
    {
        try {
            $subject = new subject();
            $users = new user();
            $assignment = new assignment();
            $schoolDivId = $assignment->getSchoolDivIdFromAssignmentId($selectId);
            $subjectId = $assignment->getSubjectIdFromAssignmentId($selectId);

            $isDeleted = 0;
            $queryListOfAssignmentStudents = "SELECT student_id,student_has_image,student_image_link, student_abb, 
            student_first_name, student_last_name, user_sub_account_type,prime_id FROM prime_students 
            where is_deleted = $isDeleted and school_div_id = $schoolDivId and school_id = $schoolId
            ORDER BY date_created DESC;";
            $responseListOfAssignmentStudents = array();

            $resultListOfAssignmentStudents = mysqli_query($this->con, $queryListOfAssignmentStudents);
            while ($row = mysqli_fetch_array($resultListOfAssignmentStudents)) {
                $studentId = $row['student_id'];
                if($subject->studentHasTheSubject($subjectId,$studentId)){
                    if($assignment->checkIfStudentExistsUnDeletedInAssignmentId($studentId,$selectId)){
                        /*Do nothing*/
                    }else{
                        $studentUserPrimeId = $row['prime_id'];
                        $studentHasImage = $row['student_has_image'];
                        $studentImageLink = $row['student_image_link'];
                        $studentAbb = $row['student_abb'];
                        $studentFirstName = $row['student_first_name'];
                        $studentLastName = $row['student_last_name'];
                        $studentUserSubAccountType = $row['user_sub_account_type'];
                        $studentName = $studentFirstName . " " . $studentLastName;
                        $studentAttendance = "NA";
                        $studentDescription = "";
                        $studentUserId = $users->getUserIdFromPrimeId($studentUserPrimeId);
                        if ($users->isUserOnline($studentUserId)) {
                            $studentUserIsOnline = 1;
                        } else {
                            $studentUserIsOnline = 0;
                        }

                        array_push($responseListOfAssignmentStudents, array(
                            '1' => $studentId,
                            '2' => $studentName,
                            '3' => $studentDescription,
                            '4' => $studentHasImage,
                            '5' => $studentImageLink,
                            '6' => $studentAbb,
                            '7' => $studentUserSubAccountType,
                            '8' => $studentUserIsOnline,
                            '9' => $studentAttendance
                        ));
                    }
                }
            }

            if (isset($responseListOfAssignmentStudents)) {
                return $responseListOfAssignmentStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getSchoolClassIdFromAssignmentId($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_class_id FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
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

    private
    function getTitleFromAssignmentId($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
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

    private
    function getDescriptionFromAssignmentId($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT description FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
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

    private
    function getLinkFromAssignmentId($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT link FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
            if ($stmt->execute()) {
                $stmt->bind_result($link);
                $stmt->fetch();
                $stmt->close();
                return $link;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getStartDateFromAssignmentId($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT start_date FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
            if ($stmt->execute()) {
                $stmt->bind_result($isExpired);
                $stmt->fetch();
                $stmt->close();
                return $isExpired;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private
    function getExpiryDateFromAssignmentId($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT expiry_date FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
            if ($stmt->execute()) {
                $stmt->bind_result($isExpired);
                $stmt->fetch();
                $stmt->close();
                return $isExpired;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function assignmentManager()
    {
        $subscription = new subscription();
        $student = new student();
        $subject = new subject();
        $teacher = new teacher();
        $school = new school();
        $user = new user();
        $guardian = new guardian();
        $division = new division();

        $isDeleted = 0;
        $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
        $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
        while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
            $schoolId = $row['school_id'];
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {

                /*Assignment assigned notification*/
                $startNotificationSent = 0;
                $timeRightNow = getServerTimeComplete();
                $queryListOfAssignmentAssigned = "select assignment_id, title, description, type, expiry_date, school_div_id, 
                has_grading, passing_grade, max_grade, has_student_online_submission, teacher_id, subject_id
                from assignments where is_deleted = $isDeleted and start_notification_sent = $startNotificationSent 
                and school_id = $schoolId and start_date <= '$timeRightNow';";
                $resultListOfAssignmentAssigned = mysqli_query($this->con, $queryListOfAssignmentAssigned);
                while ($row = mysqli_fetch_array($resultListOfAssignmentAssigned)) {
                    $assignmentId = $row['assignment_id'];

                    $title = $row['title'];
                    $description = $row['description'];
                    $type = $row['type'];

                    $expiryDate = $row['expiry_date'];
                    $expiryDate = new DateTime($expiryDate);
                    $expiryDate = $expiryDate->format('jS F l, g i A');

                    $schoolDivId = $row['school_div_id'];
                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                    $hasGrading = $row['has_grading'];
                    if ($hasGrading > 0) {
                        $passingGrade = $row['passing_grade'];
                        $maxGrade = $row['max_grade'];
                    } else {
                        $passingGrade = 0;
                        $maxGrade = 0;
                    }

                    $hasStudentOnlineSubmission = $row['has_student_online_submission'];
                    if ($hasStudentOnlineSubmission > 0) {
                        $hasStudentOnlineSubmissionText = "Yes";
                    } else {
                        $hasStudentOnlineSubmissionText = "No";
                    }


                    $teacherId = $row['teacher_id'];
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

                    $subjectId = $row['subject_id'];
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    //$subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                    $numberOfStudents = $this->getTotalNumberOfAssignmentStudents($assignmentId);

                    $startNotificationSent = 1;
                    if ($this->setStartNotificationSentFromAssignmentId($startNotificationSent, $assignmentId)) {

                        $userId = $user->getUserIdFromPrimeId($teacherUserPrimeId);
                        $notification = new notifications();
                        $isDismissible = 1;
                        $dateExpiry = getServerTimeComplete();
                        $activityTag = "";
                        $largeIconAbb = "As";
                        $sendSms = true;
                        $lines = array();

                        $contentTitle = "New assignment assigned - " . $title;
                        $smsText = "";

                        if ($hasGrading > 0) {
                            $lines[0] = $contentTitle;
                            $lines[1] = "Last date of submission - " . $expiryDate;
                            $lines[2] = "Subject - " . $subjectTitle;
                            $lines[3] = "Division - " . $schoolDivName;
                            $lines[4] = "Type - " . ucfirst($type);
                            $lines[5] = "Number of students - " . $numberOfStudents;
                            $lines[6] = "Description - " . $description;
                            $lines[7] = "Has online submission - " . $hasStudentOnlineSubmissionText;
                            $lines[8] = "Passing score - " . $passingGrade;
                            $lines[9] = "Max score - " . $maxGrade;
                        } else {
                            $lines[0] = $contentTitle;
                            $lines[1] = "Last date of submission - " . $expiryDate;
                            $lines[2] = "Subject - " . $subjectTitle;
                            $lines[3] = "Division - " . $schoolDivName;
                            $lines[4] = "Type - " . ucfirst($type);
                            $lines[5] = "Number of students - " . $numberOfStudents;
                            $lines[6] = "Description - " . $description;
                            $lines[7] = "Has online submission - " . $hasStudentOnlineSubmissionText;
                        }

                        $isPrime = true;
                        $badgeNumber = 0;
                        $launchActivity = "SplashActivity";
                        $notificationChannelId = "moderate";
                        $typeId = "new_assignment_assigned";

                        $groupTag = "assignment";
                        $notificationType = 3; // inbox-style
                        $hasLargeIcon = $subjectHasImage;
                        $largeIconImageLink = $subjectImageLink;
                        $bigText = "";
                        $imageLink = "";

                        $contentText = "Subject - " . $subjectTitle . ". Last date of submission - " . $expiryDate;

                        /* Send notification here */
                        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                            $userId, $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType,
                            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                        $queryListOfAssignmentStudents = "select student_id from assignment_results where is_deleted = $isDeleted 
                        and assignment_id = $assignmentId;";
                        $resultListOfAssignmentStudents = mysqli_query($this->con, $queryListOfAssignmentStudents);
                        while ($row = mysqli_fetch_array($resultListOfAssignmentStudents)) {
                            $studentId = $row['student_id'];
                            $studentIsDeleted = $student->getIsDeletedFromStudentId($studentId);
                            if ($studentIsDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                /* SMS NOT SENT */
                                $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                                $notification = new notifications();
                                $isDismissible = 1;
                                $dateExpiry = getServerTimeComplete();
                                $activityTag = "";
                                $largeIconAbb = "As";
                                $sendSms = false;
                                $lines = array();

                                $contentTitle = "New assignment assigned - " . $title;
                                $smsText = "";

                                if ($hasGrading > 0) {
                                    $lines[0] = $contentTitle;
                                    $lines[1] = "Last date of submission - " . $expiryDate;
                                    $lines[2] = "Subject - " . $subjectTitle;
                                    $lines[3] = "Teacher - " . $teacherName;
                                    $lines[4] = "Description - " . $description;
                                    $lines[5] = "Has online submission - " . $hasStudentOnlineSubmissionText;
                                    $lines[6] = "Passing score - " . $passingGrade;
                                    $lines[7] = "Max score - " . $maxGrade;
                                } else {
                                    $lines[0] = $contentTitle;
                                    $lines[1] = "Last date of submission - " . $expiryDate;
                                    $lines[2] = "Subject - " . $subjectTitle;
                                    $lines[3] = "Teacher - " . $teacherName;
                                    $lines[4] = "Description - " . $description;
                                    $lines[5] = "Has online submission - " . $hasStudentOnlineSubmissionText;
                                }

                                $isPrime = true;
                                $badgeNumber = 0;
                                $launchActivity = "SplashActivity";
                                $notificationChannelId = "moderate";
                                $typeId = "new_assignment_assigned";

                                $groupTag = "assignment";
                                $notificationType = 3; // inbox-style
                                $hasLargeIcon = $subjectHasImage;
                                $largeIconImageLink = $subjectImageLink;
                                $bigText = "";
                                $imageLink = "";
                                $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                                $contentText = "Subject - " . $subjectTitle . ". Last date of submission - " . $expiryDate;

                                /* Send notification here */
                                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                                    $userId, $userPrimeId, $studentId, $userSubAccountType,
                                    $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                                /* Guardian */
                                $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
                                $studentName = $student->getStudentNameFromStudentId($studentId);

                                $contentTitle = $studentName . "'s has been assigned a new assignment - " . $title;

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
                    }
                }

                /*Assignment is expiring notification*/
                $expiringNotificationSent = 0;

                $timeRightNow = getServerTimeComplete();
                $timeRightNow = new DateTime($timeRightNow);
                $timeRightNow = $timeRightNow->modify("+15 minutes");
                $timeRightNow = $timeRightNow->format('Y-m-d H:i:s.u');

                $queryListOfAssignmentAssigned = "select assignment_id, title, description, expiry_date, has_grading,
                passing_grade, max_grade, has_student_online_submission, teacher_id, subject_id
                from assignments where is_deleted = $isDeleted and expiring_notification_sent = $expiringNotificationSent 
                and school_id = $schoolId and expiry_date <= '$timeRightNow';";
                $resultListOfAssignmentAssigned = mysqli_query($this->con, $queryListOfAssignmentAssigned);
                while ($row = mysqli_fetch_array($resultListOfAssignmentAssigned)) {
                    $assignmentId = $row['assignment_id'];

                    $title = $row['title'];
                    $description = $row['description'];

                    $expiryDate = $row['expiry_date'];
                    $expiryDate = new DateTime($expiryDate);
                    $expiryDate = $expiryDate->format('jS F l, g i A');

                    $hasGrading = $row['has_grading'];
                    if ($hasGrading > 0) {
                        $passingGrade = $row['passing_grade'];
                        $maxGrade = $row['max_grade'];
                    } else {
                        $passingGrade = 0;
                        $maxGrade = 0;
                    }

                    $hasStudentOnlineSubmission = $row['has_student_online_submission'];
                    if ($hasStudentOnlineSubmission > 0) {
                        $hasStudentOnlineSubmissionText = "Yes";
                    } else {
                        $hasStudentOnlineSubmissionText = "No";
                    }


                    $teacherId = $row['teacher_id'];
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);

                    $subjectId = $row['subject_id'];
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    //$subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                    $expiringNotificationSent = 1;
                    $completedByStudent = 0;
                    if ($this->setExpiringNotificationSentFromAssignmentId($expiringNotificationSent, $assignmentId)) {
                        $queryListOfAssignmentStudents = "select student_id from assignment_results where is_deleted = $isDeleted 
                        and completed_by_student = $completedByStudent and assignment_id = $assignmentId;";
                        $resultListOfAssignmentStudents = mysqli_query($this->con, $queryListOfAssignmentStudents);
                        while ($row = mysqli_fetch_array($resultListOfAssignmentStudents)) {
                            $studentId = $row['student_id'];
                            $studentIsDeleted = $student->getIsDeletedFromStudentId($studentId);
                            if ($studentIsDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                /* SMS NOT SENT */
                                $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                                $notification = new notifications();
                                $isDismissible = 1;
                                $dateExpiry = getServerTimeComplete();
                                $activityTag = "";
                                $largeIconAbb = "As";
                                $sendSms = false;
                                $lines = array();

                                $contentTitle = "Assignment about to expire in 15 minutes - " . $title;
                                $smsText = "";

                                if ($hasGrading > 0) {
                                    $lines[0] = $contentTitle;
                                    $lines[1] = "Last date of submission - " . $expiryDate;
                                    $lines[2] = "Subject - " . $subjectTitle;
                                    $lines[3] = "Teacher - " . $teacherName;
                                    $lines[4] = "Description - " . $description;
                                    $lines[5] = "Has online submission - " . $hasStudentOnlineSubmissionText;
                                    $lines[6] = "Passing score - " . $passingGrade;
                                    $lines[7] = "Max score - " . $maxGrade;
                                } else {
                                    $lines[0] = $contentTitle;
                                    $lines[1] = "Last date of submission - " . $expiryDate;
                                    $lines[2] = "Subject - " . $subjectTitle;
                                    $lines[3] = "Teacher - " . $teacherName;
                                    $lines[4] = "Description - " . $description;
                                    $lines[5] = "Has online submission - " . $hasStudentOnlineSubmissionText;
                                }

                                $isPrime = true;
                                $badgeNumber = 0;
                                $launchActivity = "SplashActivity";
                                $notificationChannelId = "moderate";
                                $typeId = "assignment_expiring_in_15_minutes";

                                $groupTag = "assignment";
                                $notificationType = 3; // inbox-style
                                $hasLargeIcon = $subjectHasImage;
                                $largeIconImageLink = $subjectImageLink;
                                $bigText = "";
                                $imageLink = "";
                                $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                                $contentText = "Subject - " . $subjectTitle . ". If assignment has been completed, Please click the completed assignment button.";

                                /* Send notification here */
                                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                                    $userId, $userPrimeId, $studentId, $userSubAccountType,
                                    $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                                /* Guardian */
                                $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
                                $studentName = $student->getStudentNameFromStudentId($studentId);

                                $contentTitle = $studentName . "'s assignment is about to expire in 15 minutes - " . $title;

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
                    }
                }

                /*Assignment expired notification*/
                $isExpired = 0;
                $timeRightNow = getServerTimeComplete();
                $timeRightNow = new DateTime($timeRightNow);
                $timeRightNow = $timeRightNow->format('Y-m-d H:i:s.u');

                $queryListOfAssignmentAssigned = "select assignment_id, title, description, type, expiry_date,
                school_div_id, has_grading, passing_grade, max_grade, has_student_online_submission, teacher_id, subject_id 
                from assignments where is_deleted = $isDeleted and is_expired = $isExpired and school_id = $schoolId 
                and expiry_date <= '$timeRightNow';";
                $resultListOfAssignmentAssigned = mysqli_query($this->con, $queryListOfAssignmentAssigned);
                while ($row = mysqli_fetch_array($resultListOfAssignmentAssigned)) {
                    $assignmentId = $row['assignment_id'];

                    $title = $row['title'];
                    $description = $row['description'];
                    $type = $row['type'];

                    $expiryDate = $row['expiry_date'];
                    $expiryDate = new DateTime($expiryDate);
                    $expiryDate = $expiryDate->format("jS F l g i A");

                    $schoolDivId = $row['school_div_id'];
                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                    $hasGrading = $row['has_grading'];
                    if ($hasGrading > 0) {
                        $passingGrade = $row['passing_grade'];
                        $maxGrade = $row['max_grade'];
                    } else {
                        $passingGrade = 0;
                        $maxGrade = 0;
                    }

                    $hasStudentOnlineSubmission = $row['has_student_online_submission'];
                    if ($hasStudentOnlineSubmission > 0) {
                        $hasStudentOnlineSubmissionText = "Yes";
                    } else {
                        $hasStudentOnlineSubmissionText = "No";
                    }


                    $teacherId = $row['teacher_id'];
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                    $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
                    $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

                    $subjectId = $row['subject_id'];
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    //$subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                    $numberOfStudents = $this->getTotalNumberOfAssignmentStudents($assignmentId);
                    $numberOfStudentChecked = $this->getTotalNumberOfAssignmentCheckedStudents($assignmentId);
                    $numberOfStudentPending = $this->getTotalNumberOfAssignmentPendingStudents($assignmentId);


                    $isExpired = 1;
                    $completedByStudent = 0;
                    if ($this->setIsExpiredFromAssignmentId($isExpired, $assignmentId)) {
                        $userId = $user->getUserIdFromPrimeId($teacherUserPrimeId);
                        $notification = new notifications();
                        $isDismissible = 1;
                        $dateExpiry = getServerTimeComplete();
                        $activityTag = "";
                        $largeIconAbb = "As";
                        $sendSms = true;
                        $lines = array();

                        $contentTitle = "Assignment submission date is now over - " . $title;
                        $smsText = "";

                        if ($hasGrading > 0) {
                            $lines[0] = $contentTitle;
                            $lines[1] = "Subject - " . $subjectTitle;
                            $lines[2] = "Division - " . $schoolDivName;
                            $lines[3] = "Type - " . ucfirst($type);
                            $lines[4] = "Number of students - " . $numberOfStudents;
                            $lines[5] = "Number of checked - " . $numberOfStudentChecked;
                            $lines[6] = "Number of pending - " . $numberOfStudentPending;
                            $lines[7] = "Description - " . $description;
                            $lines[8] = "Has online submission - " . $hasStudentOnlineSubmissionText;
                            $lines[9] = "Passing score - " . $passingGrade;
                            $lines[10] = "Max score - " . $maxGrade;
                        } else {
                            $lines[0] = $contentTitle;
                            $lines[1] = "Subject - " . $subjectTitle;
                            $lines[2] = "Division - " . $schoolDivName;
                            $lines[3] = "Type - " . ucfirst($type);
                            $lines[5] = "Number of students - " . $numberOfStudents;
                            $lines[6] = "Number of checked - " . $numberOfStudentChecked;
                            $lines[7] = "Number of pending - " . $numberOfStudentPending;
                            $lines[8] = "Description - " . $description;
                            $lines[9] = "Has online submission - " . $hasStudentOnlineSubmissionText;
                        }

                        $isPrime = true;
                        $badgeNumber = 0;
                        $launchActivity = "SplashActivity";
                        $notificationChannelId = "moderate";
                        $typeId = "assignment_expired";

                        $groupTag = "assignment";
                        $notificationType = 3; // inbox-style
                        $hasLargeIcon = $subjectHasImage;
                        $largeIconImageLink = $subjectImageLink;
                        $bigText = "";
                        $imageLink = "";

                        $contentText = "Subject - " . $subjectTitle . ". Last date of submission - " . $expiryDate;

                        /* Send notification here */
                        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                            $userId, $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType,
                            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                        $queryListOfAssignmentStudents = "select student_id from assignment_results where is_deleted = $isDeleted 
                        and completed_by_student = $completedByStudent and assignment_id = $assignmentId;";
                        $resultListOfAssignmentStudents = mysqli_query($this->con, $queryListOfAssignmentStudents);
                        while ($row = mysqli_fetch_array($resultListOfAssignmentStudents)) {
                            $studentId = $row['student_id'];
                            $studentIsDeleted = $student->getIsDeletedFromStudentId($studentId);
                            if ($studentIsDeleted > 0) {
                                /*Do nothing*/
                            } else {
                                /* SMS NOT SENT */
                                $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                                $notification = new notifications();
                                $isDismissible = 1;
                                $dateExpiry = getServerTimeComplete();
                                $activityTag = "";
                                $largeIconAbb = "As";
                                $sendSms = false;
                                $lines = array();

                                $contentTitle = "Assignment submission date is now over. Your assignment is now pending- " . $title;
                                $smsText = "";

                                if ($hasGrading > 0) {
                                    $lines[0] = $contentTitle;
                                    $lines[1] = "Last date of submission - " . $expiryDate;
                                    $lines[2] = "Subject - " . $subjectTitle;
                                    $lines[3] = "Teacher - " . $teacherName;
                                    $lines[4] = "Description - " . $description;
                                    $lines[5] = "Has online submission - " . $hasStudentOnlineSubmissionText;
                                    $lines[6] = "Passing score - " . $passingGrade;
                                    $lines[7] = "Max score - " . $maxGrade;
                                } else {
                                    $lines[0] = $contentTitle;
                                    $lines[1] = "Last date of submission - " . $expiryDate;
                                    $lines[2] = "Subject - " . $subjectTitle;
                                    $lines[3] = "Teacher - " . $teacherName;
                                    $lines[4] = "Description - " . $description;
                                    $lines[5] = "Has online submission - " . $hasStudentOnlineSubmissionText;
                                }

                                $isPrime = true;
                                $badgeNumber = 0;
                                $launchActivity = "SplashActivity";
                                $notificationChannelId = "moderate";
                                $typeId = "assignment_expired";

                                $groupTag = "assignment";
                                $notificationType = 3; // inbox-style
                                $hasLargeIcon = $subjectHasImage;
                                $largeIconImageLink = $subjectImageLink;
                                $bigText = "";
                                $imageLink = "";
                                $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                                $contentText = "Subject - " . $subjectTitle . ". Teacher - " . $teacherName;

                                /* Send notification here */
                                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                                    $userId, $userPrimeId, $studentId, $userSubAccountType,
                                    $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                                /* Guardian */
                                $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
                                $studentName = $student->getStudentNameFromStudentId($studentId);

                                $contentTitle = $studentName . "'s assignment's submission date is over. Assignment is now pending - " . $title;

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
                    }
                }
            }
        }
    }

    private function setIsExpiredFromAssignmentId($isExpired, $assignmentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE assignments SET is_expired = ?,
            date_modified = ? WHERE assignments.assignment_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isExpired, $dateModified, $assignmentId);
            $stmt->execute();
            $stmt->close();
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setStartNotificationSentFromAssignmentId($startNotificationSent, $assignmentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE assignments SET start_notification_sent = ?,
            date_modified = ? WHERE assignments.assignment_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $startNotificationSent, $dateModified, $assignmentId);
            $stmt->execute();
            $stmt->close();
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setExpiringNotificationSentFromAssignmentId($expiringNotificationSent, $assignmentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE assignments SET expiring_notification_sent = ?,
            date_modified = ? WHERE assignments.assignment_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $expiringNotificationSent, $dateModified, $assignmentId);
            $stmt->execute();
            $stmt->close();
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyNewAssignmentAssignedStudent($assignmentId, $studentId)
    {
        $student = new student();
        $subject = new subject();
        $teacher = new teacher();
        $school = new school();
        $user = new user();
        $guardian = new guardian();

        $schoolId = $this->getSchoolIdFromAssignmentId($assignmentId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $title = $this->getTitleFromAssignmentId($assignmentId);
        $description = $this->getDescriptionFromAssignmentId($assignmentId);

        $expiryDate = $this->getExpiryDateFromAssignmentId($assignmentId);
        $expiryDate = new DateTime($expiryDate);
        $expiryDate = $expiryDate->format("jS F l g i A");

        $hasGrading = $this->getAssignmentHasGrading($assignmentId);
        if ($hasGrading > 0) {
            $passingGrade = $this->getAssignmentPassingGrade($assignmentId);
            $maxGrade = $this->getAssignmentMaxGrade($assignmentId);
        } else {
            $passingGrade = 0;
            $maxGrade = 0;
        }

        $hasStudentOnlineSubmission = $this->getAssignmentHasStudentOnlineSubmission($assignmentId);
        if ($hasStudentOnlineSubmission > 0) {
            $hasStudentOnlineSubmissionText = "Yes";
        } else {
            $hasStudentOnlineSubmissionText = "No";
        }

        $teacherId = $this->getTeacherIdFromAssignmentId($assignmentId);
        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);

        $subjectId = $this->getSubjectIdFromAssignmentId($assignmentId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
        //$subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

        /* SMS NOT SENT */
        $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $userId = $user->getUserIdFromPrimeId($userPrimeId);
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "As";
        $sendSms = false;
        $lines = array();

        $contentTitle = "New assignment assigned - " . $title;
        $smsText = "";

        if ($hasGrading > 0) {
            $lines[0] = $contentTitle;
            $lines[1] = "Last date of submission - " . $expiryDate;
            $lines[2] = "Subject - " . $subjectTitle;
            $lines[3] = "Teacher - " . $teacherName;
            $lines[4] = "Description - " . $description;
            $lines[5] = "Has online submission - " . $hasStudentOnlineSubmissionText;
            $lines[6] = "Passing score - " . $passingGrade;
            $lines[7] = "Max score - " . $maxGrade;
        } else {
            $lines[0] = $contentTitle;
            $lines[1] = "Last date of submission - " . $expiryDate;
            $lines[2] = "Subject - " . $subjectTitle;
            $lines[3] = "Teacher - " . $teacherName;
            $lines[4] = "Description - " . $description;
            $lines[5] = "Has online submission - " . $hasStudentOnlineSubmissionText;
        }

        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $typeId = "new_assignment_assigned";

        $groupTag = "assignment";
        $notificationType = 3; // inbox-style
        $hasLargeIcon = $subjectHasImage;
        $largeIconImageLink = $subjectImageLink;
        $bigText = "";
        $imageLink = "";
        $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

        $contentText = "Subject - " . $subjectTitle . ". Last date of submission - " . $expiryDate;

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
            $userId, $userPrimeId, $studentId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

        /* Guardian */
        $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
        $studentName = $student->getStudentNameFromStudentId($studentId);

        $contentTitle = $studentName . "'s has been assigned a new assignment - " . $title;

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

    private function getIsDeletedFromAssignmentId($assignmentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM assignments WHERE assignment_id = ?;");
            $stmt->bind_param("i", $assignmentId);
            if ($stmt->execute()) {
                $stmt->bind_result($isDeleted);
                $stmt->fetch();
                $stmt->close();
                return $isDeleted;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function sendAssignmentAssignedNotification($assignmentId)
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
                $queryListOfAssignmentStudents = "select student_id from assignment_results where is_deleted = $isDeleted 
                        and assignment_id = $assignmentId;";
                $resultListOfAssignmentStudents = mysqli_query($this->con, $queryListOfAssignmentStudents);
                while ($row = mysqli_fetch_array($resultListOfAssignmentStudents)) {
                    $studentId = $row['student_id'];
                    if ($student->getIsDeletedFromStudentId($studentId) > 0) {
                        /*Do nothing*/
                    } else {
                        $this->notifyNewAssignmentAssignedStudent($assignmentId, $studentId);
                    }
                }
            }
        }
    }

    private function sendAssignmentDeletedNotification($assignmentId)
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
                $queryListOfAssignmentStudents = "select student_id from assignment_results where is_deleted = $isDeleted 
                        and assignment_id = $assignmentId;";
                $resultListOfAssignmentStudents = mysqli_query($this->con, $queryListOfAssignmentStudents);
                while ($row = mysqli_fetch_array($resultListOfAssignmentStudents)) {
                    $studentId = $row['student_id'];
                    if ($student->getIsDeletedFromStudentId($studentId) > 0) {
                        /*Do nothing*/
                    } else {
                        $this->notifyAssignmentCanceledToStudent($assignmentId, $studentId);
                    }
                }
            }
        }
    }

    private
    function sendAssignmentChangedNotification($assignmentId)
    {
        $subscription = new subscription();
        $student = new student();
        $subject = new subject();
        $teacher = new teacher();
        $school = new school();
        $user = new user();
        $guardian = new guardian();
        $notification = new notifications();

        $isDeleted = 0;

        $schoolId = $this->getSchoolIdFromAssignmentId($assignmentId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $title = $this->getTitleFromAssignmentId($assignmentId);

        $teacherId = $this->getTeacherIdFromAssignmentId($assignmentId);
        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);

        $subjectId = $this->getSubjectIdFromAssignmentId($assignmentId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "As";
        $sendSms = false;
        $lines = array();

        $contentTitle = "Assignment changed - " . $title;
        $smsText = "";

        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $typeId = "assignment_changed";

        $groupTag = "assignment";
        $notificationType = 0; // normal
        $hasLargeIcon = $subjectHasImage;
        $largeIconImageLink = $subjectImageLink;
        $bigText = "";
        $imageLink = "";
        $contentText = $teacherName . " has made changes to the assignment. Subject - " . $subjectTitle;

        $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
        $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
        while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
            $schoolId = $row['school_id'];
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
                $queryListOfAssignmentStudents = "select student_id from assignment_results where is_deleted = $isDeleted 
                        and assignment_id = $assignmentId;";
                $resultListOfAssignmentStudents = mysqli_query($this->con, $queryListOfAssignmentStudents);
                while ($row = mysqli_fetch_array($resultListOfAssignmentStudents)) {
                    $studentId = $row['student_id'];
                    if ($student->getIsDeletedFromStudentId($studentId) > 0) {
                        /*Do nothing*/
                    } else {
                        /* SMS NOT SENT */
                        $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                        $userId = $user->getUserIdFromPrimeId($userPrimeId);
                        $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

                        /* Send notification here */
                        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                            $userId, $userPrimeId, $studentId, $userSubAccountType,
                            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                        /* Guardian */
                        $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
                        $studentName = $student->getStudentNameFromStudentId($studentId);

                        $contentTitle = "Some changes have been made to " . $studentName . "'s assignment - " . $title;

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
            }
        }
    }

    private function notifyAssignmentCanceledToStudent($assignmentId, $studentId)
    {
        $student = new student();
        $subject = new subject();
        $teacher = new teacher();
        $school = new school();
        $user = new user();
        $guardian = new guardian();

        $schoolId = $this->getSchoolIdFromAssignmentId($assignmentId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $title = $this->getTitleFromAssignmentId($assignmentId);

        $teacherId = $this->getTeacherIdFromAssignmentId($assignmentId);
        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);

        $subjectId = $this->getSubjectIdFromAssignmentId($assignmentId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
        //$subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

        /* SMS NOT SENT */
        $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $userId = $user->getUserIdFromPrimeId($userPrimeId);
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "As";
        $sendSms = false;
        $lines = array();

        $contentTitle = "Assignment cancelled - " . $title;
        $smsText = "";

        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $typeId = "assignment_cancelled";

        $groupTag = "assignment";
        $notificationType = 0; // normal
        $hasLargeIcon = $subjectHasImage;
        $largeIconImageLink = $subjectImageLink;
        $bigText = "";
        $imageLink = "";
        $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

        $contentText = $teacherName . " has cancelled the assignment. Subject - " . $subjectTitle;

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
            $userId, $userPrimeId, $studentId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

        /* Guardian */
        $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
        $studentName = $student->getStudentNameFromStudentId($studentId);

        $contentTitle = $studentName . "'s assignment has been cancelled - " . $title;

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

    private function checkForPlagiarism($assignmentResultId, $assignmentId, $studentId)
    {
        /* TODO */

        /*Example https://www.quetext.com/report/985ad9ae1c54cdb98d2b */

        $school = new school();
        $division = new division();
        $course = new course();
        $classes = new classes();
        $user = new user();
        $subject = new subject();
        $notification = new notifications();

        $title = $this->getTitleFromAssignmentId($assignmentId);
        $schoolId = $this->getSchoolIdFromAssignmentId($assignmentId);
        $schoolDivId = $this->getSchoolIdFromAssignmentId($assignmentId);
        $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
        $courseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);
        $courseId = $course->getCourseIdFromCourseYearId($courseYearId);
        $subjectId = $this->getSubjectIdFromAssignmentId($assignmentId);

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

        $expiryDate = $this->getExpiryDateFromAssignmentId($assignmentId);
        $expiryDate = new DateTime($expiryDate);
        $expiryDate = $expiryDate->format("jS F l g i A");

        /* NO SMS SENT */
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "As";
        $sendSms = false;
        $smsText = "";
        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $typeId = "assignment_submitted_for_plagiarism_check";
        $groupTag = "assignment";
        $lines = array();
        $contentTitle = "Assignment submitted for plagiarism check";

        $lines[0] = "Title - " . $title;
        $lines[1] = "Division - " . $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
        $lines[2] = "Subject - " . $subjectTitle;
        $lines[3] = "Class - " . $classes->getClassNameFromSchoolClassId($schoolClassId);
        $lines[4] = "Course year - " . $course->getCourseYearTitleFromCourseYearId($courseYearId);
        $lines[5] = "Course - " . $course->getCourseTitleFromCourseId($courseId);
        $lines[6] = "School - " . $schoolTitle;
        $lines[7] = "Expiry date - " . $expiryDate;

        $contentText = " Course year - " . $course->getCourseYearTitleFromCourseYearId($courseYearId);

        $notificationType = 3; // inbox-style
        $hasLargeIcon = $schoolHasImage;
        $largeIconImageLink = $schoolImageLink;
        $bigText = "";
        $imageLink = "";

        $isDeleted = 0;
        $queryListOfPrimeMainUsers = "select main_id, user_prime_id, user_sub_account_type from prime_main where is_deleted = $isDeleted;";
        $resultListOfPrimeMainUsers = mysqli_query($this->con, $queryListOfPrimeMainUsers);
        while ($row = mysqli_fetch_array($resultListOfPrimeMainUsers)) {
            $mainId = $row['main_id'];
            $schoolId = 1;
            $userPrimeId = $row['user_prime_id'];
            $userSubAccountType = $row['user_sub_account_type'];
            $userId = $user->getUserIdFromPrimeId($userPrimeId);

            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                $userId, $userPrimeId, $mainId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
        }
    }

    private function notifyMainUsersOfCheckForPlagiarismAssignment($schoolId, $subjectId, $title, $schoolDivId,
                                                                   $assignmentType, $numberOfStudents, $expiryDate)
    {
        $school = new school();
        $division = new division();
        $course = new course();
        $classes = new classes();
        $user = new user();
        $subject = new subject();
        $notification = new notifications();

        $schoolClassId = $division->getSchoolClassIdFromSchoolDivId($schoolDivId);
        $courseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);
        $courseId = $course->getCourseIdFromCourseYearId($courseYearId);

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
        $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

        $expiryDate = new DateTime($expiryDate);
        $expiryDate = $expiryDate->format("jS F l g i A");

        /* NO SMS SENT */
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "As";
        $sendSms = false;
        $smsText = "";
        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $typeId = "assignment_created_with_plagiarism_checked";
        $groupTag = "assignment";
        $lines = array();
        $contentTitle = "Assignment created with plagiarism checked - " . $title;

        $lines[0] = "Title - " . $title;
        $lines[1] = "Division - " . $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
        $lines[2] = "Subject - " . $subjectTitle;
        $lines[3] = "Class - " . $classes->getClassNameFromSchoolClassId($schoolClassId);
        $lines[4] = "Course year - " . $course->getCourseYearTitleFromCourseYearId($courseYearId);
        $lines[5] = "Course - " . $course->getCourseTitleFromCourseId($courseId);
        $lines[6] = "School - " . $schoolTitle;
        $lines[7] = "Number of Students - " . $numberOfStudents;
        $lines[8] = "Expiry date - " . $expiryDate;
        $lines[9] = "Type - " . $assignmentType;

        $contentText = "Number of Students - " . $numberOfStudents . " Course year - " . $course->getCourseYearTitleFromCourseYearId($courseYearId);

        $notificationType = 3; // inbox-style
        $hasLargeIcon = $schoolHasImage;
        $largeIconImageLink = $schoolImageLink;
        $bigText = "";
        $imageLink = "";

        $isDeleted = 0;
        $queryListOfPrimeMainUsers = "select main_id, user_prime_id, user_sub_account_type from prime_main where is_deleted = $isDeleted;";
        $resultListOfPrimeMainUsers = mysqli_query($this->con, $queryListOfPrimeMainUsers);
        while ($row = mysqli_fetch_array($resultListOfPrimeMainUsers)) {
            $mainId = $row['main_id'];
            $schoolId = 1;
            $userPrimeId = $row['user_prime_id'];
            $userSubAccountType = $row['user_sub_account_type'];
            $userId = $user->getUserIdFromPrimeId($userPrimeId);

            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                $userId, $userPrimeId, $mainId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
        }
    }

    private function notifyAssignmentRankStudent($assignmentId)
    {
        $subscription = new subscription();
        $student = new student();
        $subject = new subject();
        $teacher = new teacher();
        $school = new school();
        $user = new user();
        $guardian = new guardian();
        $notification = new notifications();

        $isDeleted = 0;

        $schoolId = $this->getSchoolIdFromAssignmentId($assignmentId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $title = $this->getTitleFromAssignmentId($assignmentId);

        $teacherId = $this->getTeacherIdFromAssignmentId($assignmentId);
        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);

        $subjectId = $this->getSubjectIdFromAssignmentId($assignmentId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "As";
        $sendSms = false;
        $lines = array();

        $smsText = "";

        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $typeId = "assignment_rank";

        $groupTag = "assignment";
        $notificationType = 0; // normal
        $hasLargeIcon = $subjectHasImage;
        $largeIconImageLink = $subjectImageLink;
        $bigText = "";
        $imageLink = "";

        $queryListOfPrimeSchools = "select school_id from prime_schools where is_deleted = $isDeleted;";
        $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
        while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
            $schoolId = $row['school_id'];
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
                $queryListOfAssignmentStudents = "select student_id, rank, grade from assignment_results 
                where is_deleted = $isDeleted and assignment_id = $assignmentId;";
                $resultListOfAssignmentStudents = mysqli_query($this->con, $queryListOfAssignmentStudents);
                while ($row = mysqli_fetch_array($resultListOfAssignmentStudents)) {
                    $studentId = $row['student_id'];
                    if ($student->getIsDeletedFromStudentId($studentId) > 0) {
                        /*Do nothing*/
                    } else {
                        /* SMS NOT SENT */
                        $rank = $row['rank'];
                        $grade = $row['grade'];
                        $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                        $userId = $user->getUserIdFromPrimeId($userPrimeId);
                        $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                        $contentTitle = "Assignment ranked ! Your rank - " . getOrdinalSuffix($rank) . ". Grade - " . $grade;
                        $contentText = $teacherName . " has ranked the assignment. Subject - " . $subjectTitle . ". Assignment title - " . $title;

                        /* Send notification here */
                        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                            $userId, $userPrimeId, $studentId, $userSubAccountType,
                            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                        /* Guardian */
                        $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
                        $studentName = $student->getStudentNameFromStudentId($studentId);

                        $contentTitle = $studentName . "'s assignment has been ranked ! Rank - " . getOrdinalSuffix($rank) . ". Grade - " . $grade;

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
            }
        }
    }

    private function notifyAssignmentCheckedStudent($assignmentId, $studentId, $assignmentHasGrading,
                                                    $grade, $teacherHasCommented, $teacherComment)
    {
        $student = new student();
        $subject = new subject();
        $teacher = new teacher();
        $school = new school();
        $user = new user();
        $guardian = new guardian();
        $notification = new notifications();

        $schoolId = $this->getSchoolIdFromAssignmentId($assignmentId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $title = $this->getTitleFromAssignmentId($assignmentId);

        $teacherId = $this->getTeacherIdFromAssignmentId($assignmentId);
        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);

        $subjectId = $this->getSubjectIdFromAssignmentId($assignmentId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "As";
        $sendSms = false;
        $lines = array();

        $smsText = "";

        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $typeId = "assignment_checked";

        $groupTag = "assignment";
        $notificationType = 0; // normal
        $hasLargeIcon = $subjectHasImage;
        $largeIconImageLink = $subjectImageLink;
        $bigText = "";
        $imageLink = "";
        if ($student->getIsDeletedFromStudentId($studentId) > 0) {
            /*Do nothing*/
        } else {
            /* SMS NOT SENT */
            $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $userId = $user->getUserIdFromPrimeId($userPrimeId);
            $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
            if ($assignmentHasGrading > 0) {
                $contentTitle = "Assignment checked ! Grade - " . $grade;
                if ($teacherHasCommented > 0) {
                    $contentText = $teacherName . " has graded the assignment. Teacher's comment - " . $teacherComment . ". Assignment title - " . $title.
                        ". Highest grade - " . $this->getHighestGradeAssignment($assignmentId).
                        ". Average grade - " . $this->getAverageGradeAssignment($assignmentId).
                        ". Lowest grade - " . $this->getLowestGradeAssignment($assignmentId);
                } else {
                    $contentText = $teacherName . " has graded the assignment. Subject - " . $subjectTitle .
                        ". Highest grade - " . $this->getHighestGradeAssignment($assignmentId).
                        ". Average grade - " . $this->getAverageGradeAssignment($assignmentId).
                        ". Lowest grade - " . $this->getLowestGradeAssignment($assignmentId);
                }
            } else {
                $contentTitle = "Assignment checked !";
                if ($teacherHasCommented > 0) {
                    $contentText = $teacherName . " has checked the assignment. Teacher's comment - " . $teacherComment . ". Assignment title - " . $title;
                } else {
                    $contentText = $teacherName . " has checked the assignment. Subject - " . $subjectTitle . ". Assignment title - " . $title;
                }
            }

            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                $userId, $userPrimeId, $studentId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            /* Guardian */
            $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
            $studentName = $student->getStudentNameFromStudentId($studentId);

            if ($assignmentHasGrading > 0) {
                $contentTitle = $studentName . "'s assignment has been checked ! Grade - " . $grade;
            } else {
                $contentTitle = $studentName . "'s assignment has been checked !";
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

    private function notifyAssignmentResubmitStudent($assignmentId, $studentId, $teacherHasCommented, $teacherComment)
    {
        $student = new student();
        $subject = new subject();
        $teacher = new teacher();
        $school = new school();
        $user = new user();
        $guardian = new guardian();
        $notification = new notifications();

        $schoolId = $this->getSchoolIdFromAssignmentId($assignmentId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $title = $this->getTitleFromAssignmentId($assignmentId);

        $teacherId = $this->getTeacherIdFromAssignmentId($assignmentId);
        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);

        $subjectId = $this->getSubjectIdFromAssignmentId($assignmentId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "As";
        $sendSms = false;
        $lines = array();

        $smsText = "";

        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $typeId = "assignment_resubmission";

        $groupTag = "assignment";
        $notificationType = 0; // normal
        $hasLargeIcon = $subjectHasImage;
        $largeIconImageLink = $subjectImageLink;
        $bigText = "";
        $imageLink = "";
        if ($student->getIsDeletedFromStudentId($studentId) > 0) {
            /*Do nothing*/
        } else {
            /* SMS NOT SENT */
            $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $userId = $user->getUserIdFromPrimeId($userPrimeId);
            $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

            $contentTitle = "Assignment resubmission requested ! Assignment title - " . $title;
            if ($teacherHasCommented > 0) {
                $contentText = $teacherName . " has requested resubmission of the assignment. Teacher's comment - " . $teacherComment . ". Subject - " . $subjectTitle;
            } else {
                $contentText = $teacherName . " has requested resubmission of the assignment. Subject - " . $subjectTitle;
            }


            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                $userId, $userPrimeId, $studentId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            /* Guardian */
            $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
            $studentName = $student->getStudentNameFromStudentId($studentId);

            $contentTitle = $studentName . "'s assignment has been requested for resubmission ! Assignment title - " . $title;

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

    private function notifyStudentOfTeacherHasReceivedSubmittedAssignment($assignmentId, $studentId)
    {
        $student = new student();
        $subject = new subject();
        $teacher = new teacher();
        $school = new school();
        $user = new user();
        $guardian = new guardian();
        $notification = new notifications();

        $schoolId = $this->getSchoolIdFromAssignmentId($assignmentId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $title = $this->getTitleFromAssignmentId($assignmentId);

        $teacherId = $this->getTeacherIdFromAssignmentId($assignmentId);
        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);

        $subjectId = $this->getSubjectIdFromAssignmentId($assignmentId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "As";
        $sendSms = false;
        $lines = array();

        $smsText = "";

        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $typeId = "assignment_received_by_teacher";

        $groupTag = "assignment";
        $notificationType = 0; // normal
        $hasLargeIcon = $subjectHasImage;
        $largeIconImageLink = $subjectImageLink;
        $bigText = "";
        $imageLink = "";
        if ($student->getIsDeletedFromStudentId($studentId) > 0) {
            /*Do nothing*/
        } else {
            /* SMS NOT SENT */
            $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $userId = $user->getUserIdFromPrimeId($userPrimeId);
            $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

            $contentTitle = "Assignment received by teacher ! Assignment title - " . $title;
            $contentText = $teacherName . " has received your assignment. Subject - " . $subjectTitle;


            /* Send notification here */
            $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
                $userId, $userPrimeId, $studentId, $userSubAccountType,
                $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
                $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
                $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            /* Guardian */
            $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
            $studentName = $student->getStudentNameFromStudentId($studentId);

            $contentTitle = "Teacher has received " . $studentName . "'s assignment! Assignment title - " . $title;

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

    private function notifyTeacherThatStudentHasSubmittedAssignmentForReviewAssignment($assignmentId, $studentId)
    {
        $student = new student();
        $subject = new subject();
        $teacher = new teacher();
        $school = new school();
        $user = new user();
        $notification = new notifications();

        $schoolId = $this->getSchoolIdFromAssignmentId($assignmentId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $title = $this->getTitleFromAssignmentId($assignmentId);

        $teacherId = $this->getTeacherIdFromAssignmentId($assignmentId);

        $userPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
        $userId = $user->getUserIdFromPrimeId($userPrimeId);
        $userSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

        $subjectId = $this->getSubjectIdFromAssignmentId($assignmentId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "As";
        $sendSms = false;
        $lines = array();

        $smsText = "";

        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $typeId = "assignment_submitted_by_student";

        $groupTag = "assignment";
        $notificationType = 0; // normal
        $hasLargeIcon = $subjectHasImage;
        $largeIconImageLink = $subjectImageLink;
        $bigText = "";
        $imageLink = "";

        /* SMS NOT SENT */

        $studentName = $student->getStudentNameFromStudentId($studentId);

        $contentTitle = "Assignment submitted by student ! Assignment title - " . $title;
        $contentText = $studentName . "'s has submitted the assignment. Subject - " . $subjectTitle;

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
            $userId, $userPrimeId, $studentId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    private function notifyGuardianThatStudentHasSubmittedAssignmentForReviewAssignment($assignmentId, $studentId)
    {
        $student = new student();
        $subject = new subject();
        $school = new school();
        $user = new user();
        $guardian = new guardian();
        $notification = new notifications();

        $schoolId = $this->getSchoolIdFromAssignmentId($assignmentId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $title = $this->getTitleFromAssignmentId($assignmentId);

        $subjectId = $this->getSubjectIdFromAssignmentId($assignmentId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
        $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "As";
        $sendSms = false;
        $lines = array();

        $smsText = "";

        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $typeId = "assignment_submitted_by_student";

        $groupTag = "assignment";
        $notificationType = 0; // normal
        $hasLargeIcon = $subjectHasImage;
        $largeIconImageLink = $subjectImageLink;
        $bigText = "";
        $imageLink = "";
        if ($student->getIsDeletedFromStudentId($studentId) > 0) {
            /*Do nothing*/
        } else {
            /* SMS NOT SENT */
            /* Guardian */
            $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
            $studentName = $student->getStudentNameFromStudentId($studentId);

            $contentTitle = "Assignment submitted by student ! Assignment title - " . $title;
            $contentText = $studentName . " has assignment for review by teacher. Subject - " . $subjectTitle;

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

    private function checkIfStudentExistsUnDeletedInAssignmentId($studentId, $selectId)
    {
        $isDeleted = 0;
        $stmt = $this->con->prepare("SELECT assignment_result_id FROM assignment_results 
        WHERE student_id = ? AND assignment_id = ? AND is_deleted = ?;");
        $stmt->bind_param("iii", $studentId, $selectId, $isDeleted);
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

    public function getIndividualStudentAssignment($assignmentResultId)
    {
        try {
            $queryIndividualMainExam = "select assignment_id, teacher_id,
            rank, grade, student_id, completed_by_student, 
            teacher_has_commented, teacher_comment, checked_by_teacher, is_resubmission,
            checked_for_plagiarism, plagiarism_result_link, plagiarism_result,
            student_submission_link from assignment_results where 
            assignment_result_id = $assignmentResultId limit 1;";
            $responseIndividualMainExam = array();

            $teacher = new teacher();
            $student = new student();
            $assignment = new assignment();

            $resultIndividualMainExam = mysqli_query($this->con, $queryIndividualMainExam);
            while ($row = mysqli_fetch_array($resultIndividualMainExam)) {
                $assignmentId = $row['assignment_id'];
                $teacherId = $row['teacher_id'];
                $studentRank = $row['rank'];
                $studentMarks = $row['grade'];
                $studentId = $row['student_id'];
                $completedByStudent = $row['completed_by_student'];
                $teacherHasCommented = $row['teacher_has_commented'];
                $teacherComment = $row['teacher_comment'];
                $isChecked = $row['checked_by_teacher'];
                $isResubmission = $row['is_resubmission'];
                $checkedForPlagiarism = $row['checked_for_plagiarism'];
                $plagiarismCheckLink = $row['plagiarism_result_link'];
                $plagiarismResult = $row['plagiarism_result'];
                $studentAnswerPaperLink = $row['student_submission_link'];

                $assignmentTitle = $assignment->getTitleFromAssignmentId($assignmentId);
                $questionPaperLink = $assignment->getLinkFromAssignmentId($assignmentId);
                $hasGrading = $assignment->getAssignmentHasGrading($assignmentId);
                $maxMarks = $assignment->getAssignmentMaxGrade($assignmentId);
                $hasOnlineSubmission = $assignment->getAssignmentHasStudentOnlineSubmission($assignmentId);
                $assignmentCheckForPlagiarism = $assignment->getCheckForPlagiarismFromAssignmentId($assignmentId);

                if (empty($str)){
                    $answerPaperLinkUploaded = 0;
                }else{
                    $answerPaperLinkUploaded = 1;
                }

                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                if($teacherHasImage > 0){
                    $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                    $teacherAbb = "";
                }else{
                    $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                    $teacherImageLink = "";
                }

                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentName = $student->getStudentNameFromStudentId($studentId);

                $responseIndividualMainExam = array(
                    '1' => $assignmentId,
                    '2' => $assignmentTitle,

                    '3' => $questionPaperLink,
                    '4' => $maxMarks,
                    '5' => $teacherHasCommented,
                    '6' => $teacherHasImage,

                    '7' => $teacherName,
                    '8' => $teacherImageLink,

                    '9' => $teacherAbb,
                    'a' => $teacherComment,
                    'b' => $studentName,
                    'c' => $studentRank,
                    'd' => $studentMarks,
                    'e' => $studentUserSubAccountType,

                    'f' => $plagiarismCheckLink,

                    'g' => $studentAnswerPaperLink,
                    'h' => $answerPaperLinkUploaded,

                    'i' => $isChecked,
                    'j' => $isResubmission,
                    'k' => $completedByStudent,
                    'l' => $hasGrading,
                    'm' => $hasOnlineSubmission,
                    'n' => $assignmentCheckForPlagiarism,
                    'o' => $checkedForPlagiarism,
                    'p' => $plagiarismResult
                );
            }

            if (isset($responseIndividualMainExam)) {
                return $responseIndividualMainExam;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

