<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class results
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'user.php';
        require_once 'exam.php';
        require_once 'classTeacher.php';
        require_once 'division.php';
        require_once 'subject.php';
        require_once 'examCoach.php';
        require_once 'teacher.php';
        require_once 'results.php';
        require_once 'student.php';
        require_once 'school.php';
        require_once 'guardian.php';
        require_once 'notifications.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function editExamResult($examResultId, $obtainedScore,
                                   $teacherHasCommented, $teacherCommentTitle,
                                   $teacherComment, $studentPaperLinkAttached, $studentPaperLink,
                                   $resultUploaded, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $exam = new exam();
            $examId = $this->getExamIdFromExamResultId($examResultId);
            $schoolId = $exam->getSchoolIdFromExamId($examId);
            if ($exam->getExamConductedFromExamId($examId) > 0) {
                $currentNotificationSent = $this->getNotificationSentFromExamResultId($examResultId);

                $stmt = $this->con->prepare("UPDATE exam_results SET obtained_score = ?,student_paper_link_attached = ?,student_paper_link = ?,
                created_by_user_prime_id = ?,created_by_user_account_id = ?,created_by_user_sub_account_type = ?,
                result_uploaded = ?,date_modified = ? WHERE exam_results.exam_result_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("iisiisisi", $obtainedScore, $studentPaperLinkAttached, $studentPaperLink, $userPrimeId,
                    $userAccountId, $userSubAccountType, $resultUploaded, $dateModified, $examResultId);
                if ($stmt->execute()) {
                    if ($teacherHasCommented > 0) {
                        $this->teacherExamComment($examResultId, $teacherCommentTitle, $teacherComment);
                    }

                    if ($resultUploaded > 0) {
                        $this->generateRankAndEvaluateStudentFromExamResultId($examResultId, $examId, $obtainedScore);

                        $examResultsUploaded = $exam->getExamResultsUploadedFromExamId($examId);
                        if ($examResultsUploaded > 0) {
                            /* Do nothing */
                            if ($this->checkIfTeacherHasCommentedOnAllStudentResultsFromExamId($examId)) {
                                /* Do nothing */
                            } else {
                                $this->notifyTeacherToCommentOnExamResultsFromExamId($examId);
                            }
                        } else {
                            if ($this->checkIfAllResultsAreUploadedFromExamId($examId)) {
                                $examResultsUploaded = 1;
                                if ($exam->setExamResultsUploadedFromExamId($examResultsUploaded, $examId)) {
                                    /* -- Check this -- */
                                    $this->notifyOfExamResult($examId, $schoolId, false);
                                }

                                if ($this->checkIfTeacherHasCommentedOnAllStudentResultsFromExamId($examId)) {
                                    /* Do nothing */
                                } else {
                                    $this->notifyTeacherToCommentOnExamResultsFromExamId($examId);
                                }
                            }
                        }

                        $isExamMain = $exam->getIsExamMainFromExamId($examId);
                        if ($isExamMain > 0) {
                            $examMainId = $exam->getExamMainIdFromExamId($examId);
                            $examResultsUploaded = $exam->getExamResultsUploadedFromExamMainId($examMainId);
                            if ($examResultsUploaded > 0) {
                                /* Do nothing */
                                if ($this->checkIfTeacherHasCommentedOnAllStudentResultsFromExamMainId($examMainId)) {
                                    /* Do nothing */
                                } else {
                                    $this->notifyClassTeacherToCommentOnMainExamResultsFromExamMainId($examMainId);
                                }
                            } else {
                                if ($this->checkIfAllResultsAreUploadedFromExamMainId($examMainId)) {
                                    $examResultsUploaded = 1;
                                    if ($exam->setExamResultsUploadedFromExamMainId($examResultsUploaded, $examMainId)) {
                                        /* -- Check this -- */
                                        $this->notifyOfMainExamResult($examMainId, $schoolId, false);
                                    }

                                    if ($this->checkIfTeacherHasCommentedOnAllStudentResultsFromExamMainId($examMainId)) {
                                        /* Do nothing */
                                    } else {
                                        $this->notifyClassTeacherToCommentOnMainExamResultsFromExamMainId($examMainId);
                                    }
                                }
                            }

                            $studentId = $this->getStudentIdFromExamResultId($examResultId);
                            $examMainResultId = $this->getExamMainResultIdFromStudentIdAndExamMainId($studentId, $examMainId);
                            $this->generateOverallAndRankFromExamMainResultId($examMainResultId);
                        } else {
                            /* Do nothing */
                        }
                    }

                    if ($currentNotificationSent > 0) {
                        /* Notify student and parent of result changes */
                        $rank = $this->getRankFromExamResultId($examResultId);
                        $studentId = $this->getStudentIdFromExamResultId($examResultId);
                        $teacherId = $this->getTeacherIdFromExamResultId($examResultId);
                        $questionPaperLink = $exam->getQuestionPaperLinkFromExamId($examId);
                        $solutionPaperLink = $exam->getSolutionPaperLinkFromExamId($examId);
                        $examTitle = $exam->getTitleFromExamId($examId);
                        $examStartTime = $exam->getExamStartTimeFromExamId($examId);
                        $numberOfStudents = $this->getNumberOfStudentsFromExamId($examId);

                        $this->notifyStudentAndParentOfExamResultChanges($schoolId, $examId, $rank, $numberOfStudents, $examTitle, $examStartTime,
                            $questionPaperLink, $solutionPaperLink, $studentPaperLinkAttached,
                            $studentPaperLink, $obtainedScore, $teacherHasCommented, $teacherCommentTitle,
                            $teacherId, $studentId);
                    }

                    return true;
                } else {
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

    public function generateExamMainResultsStudentList($examMainId, $schoolDivId, $schoolId)
    {
        try {

            $classTeacher = new classTeacher();
            $exam = new exam();
            $results = new results();

            $dateCreated = getServerTimeComplete();
            $rank = 0;
            $overall = 0;
            $isDeleted = 0;
            $teacherCommentTitle = "";
            $teacherCommentDescription = "";
            $teacherHasCommented = 0;
            $notificationSent = 0;
            $resultUploaded = 0;
            $hallTicketLink = "";
            $createdByUserPrimeId = $exam->getCreatedByUserPrimeIdFromExamMainId($examMainId);
            $createdByUserAccountId = $exam->getCreatedByUserAccountIdFromExamMainId($examMainId);
            $createdByUserSubAccountType = $exam->getCreatedByUserSubAccountTypeFromExamMainId($examMainId);
            if ($classTeacher->schoolDivExitsInClassTeacher($schoolDivId)) {
                $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId);
            } else {
                $classTeacherId = 0;
            }

            $queryListOfMainExamStudents = "select student_id from prime_students where school_id = $schoolId and is_deleted = $isDeleted
            and school_div_id = $schoolDivId order by roll_number asc;";
            $resultListOfMainExamStudents = mysqli_query($this->con, $queryListOfMainExamStudents);
            while ($row = mysqli_fetch_array($resultListOfMainExamStudents)) {
                $studentId = $row['student_id'];
                if($results->checkIfStudentExistsNonDeletedInExamMainResultFromStudentIdAndExamMainId($studentId, $examMainId)){
                    /*Do nothing*/
                }else{
                    $stmt = $this->con->prepare("INSERT INTO exam_main_results (exam_main_id,school_id,class_teacher_id,student_id,
                    school_div_id,rank,overall,teachers_comment_title,teachers_comment_description,
                    teacher_has_commented,notification_sent,results_uploaded,is_deleted,
                    created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,
                    date_created,date_modified,hall_ticket_link) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                    $stmt->bind_param("iiiiiidssiiiiiissss", $examMainId, $schoolId, $classTeacherId, $studentId,
                        $schoolDivId, $rank, $overall, $teacherCommentTitle, $teacherCommentDescription,
                        $teacherHasCommented, $notificationSent, $resultUploaded, $isDeleted,
                        $createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType,
                        $dateCreated, $dateCreated,$hallTicketLink);
                    if ($stmt->execute()) {
                        $stmt->close();
                    } else {
                        $stmt->close();
                    }
                }
            }

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function generateExamResultStudentList($examId, $schoolId, $schoolDivId, $subjectId)
    {
        $isDeleted = 0;
        $exam = new exam();
        $division = new division();
        $subject = new subject();
        $teacherId = $division->getNonDeletedTeacherIdFromSubjectIdAndSchoolDivId($subjectId, $schoolDivId);
        $dateCreated = getServerTimeComplete();
        $dateModified = getServerTimeComplete();
        $teacherCommentedCreatedDate = getServerTimeComplete();
        $teacherCommentedModifiedDate = getServerTimeComplete();
        $rank = 0;
        $obtainedScore = 0;
        $teacherCommentTitle = "";
        $teacherComment = "";
        $teacherHasCommented = 0;
        $studentPaperLinkAttached = 0;
        $studentPaperLink = "";
        $hallTicketLink = "";
        $notificationSent = 0;
        $resultUploaded = 0;
        $createdByUserPrimeId = $exam->getCreatedByUserPrimeIdFromExamId($examId);
        $createdByUserAccountId = $exam->getCreatedByUserAccountIdFromExamId($examId);
        $createdByUserSubAccountType = $exam->getCreatedByUserSubAccountTypeFromExamId($examId);

        try {
            $queryListOfSchoolDivisionStudents = "SELECT student_id FROM prime_students where school_div_id = $schoolDivId 
            and is_deleted = $isDeleted order by roll_number asc;";
            $resultListOfSchoolDivisionStudents = mysqli_query($this->con, $queryListOfSchoolDivisionStudents);
            while ($row = mysqli_fetch_array($resultListOfSchoolDivisionStudents)) {
                $studentId = $row['student_id'];
                if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                    $stmt = $this->con->prepare("INSERT INTO exam_results (exam_id,school_id,teacher_id,subject_id,student_id,
                    school_div_id,rank,obtained_score,teacher_comment_title,teacher_comment,student_paper_link_attached,student_paper_link,
                    teacher_comment_created_date,teacher_comment_modified_date,teacher_has_commented,notification_sent,result_uploaded,is_deleted,
                    created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,
                    date_created,date_modified,hall_ticket_link) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
                    $stmt->bind_param("iiiiiiiississsiiiiiissss", $examId, $schoolId, $teacherId, $subjectId, $studentId,
                        $schoolDivId, $rank, $obtainedScore, $teacherCommentTitle, $teacherComment, $studentPaperLinkAttached, $studentPaperLink,
                        $teacherCommentedCreatedDate, $teacherCommentedModifiedDate, $teacherHasCommented, $notificationSent, $resultUploaded, $isDeleted,
                        $createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType,
                        $dateCreated, $dateModified,$hallTicketLink);
                    $stmt->execute();
                    $stmt->close();
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function teacherExamComment($examResultId, $teacherCommentTitle, $teacherCommentDescription)
    {
        $exam = new exam();
        $currentTeacherHasCommented = $this->getTeacherHasCommentedFromExamResultId($examResultId);
        try {
            $teacherHasCommented = 1;
            $stmt = $this->con->prepare("UPDATE exam_results SET teacher_has_commented = ?,teacher_comment_title = ?,teacher_comment = ?,
                date_modified = ? WHERE exam_results.exam_result_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isssi", $teacherHasCommented, $teacherCommentTitle, $teacherCommentDescription, $dateModified, $examResultId);
            if ($stmt->execute()) {
                $notificationSent = $this->getNotificationSentFromExamResultId($examResultId);
                $studentId = $this->getStudentIdFromExamResultId($examResultId);
                $teacherId = $this->getTeacherIdFromExamResultId($examResultId);
                $examId = $this->getExamIdFromExamResultId($examResultId);
                $examTitle = $exam->getTitleFromExamId($examId);
                $examStartTime = $exam->getExamStartTimeFromExamId($examId);

                if ($notificationSent > 0) {
                    if ($currentTeacherHasCommented > 0) {
                        $this->notifyStudentAndParentOfTeacherCommentOnExamChanges($examResultId, $examId, $examTitle,
                            $examStartTime, $teacherCommentTitle,
                            $studentId, $teacherId);
                    } else {
                        /**/
                        $this->notifyStudentAndParentOfTeacherCommentOnExam($examResultId, $examId, $examTitle,
                            $examStartTime, $teacherCommentTitle,
                            $studentId, $teacherId);
                    }
                }
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function teacherExamMainComment($examMainResultId, $teacherCommentTitle, $teacherCommentDescription)
    {
        $classTeacher = new classTeacher();
        $exam = new exam();
        $currentTeacherHasCommented = $this->getTeacherHasCommentedFromExamMainResultId($examMainResultId);
        try {
            $teacherHasCommented = 1;
            $stmt = $this->con->prepare("UPDATE exam_main_results SET teacher_has_commented = ?,teachers_comment_title = ?,teachers_comment_description = ?,
                date_modified = ? WHERE exam_main_results.exam_main_result_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isssi", $teacherHasCommented, $teacherCommentTitle, $teacherCommentDescription, $dateModified, $examMainResultId);
            if ($stmt->execute()) {
                $notificationSent = $this->getNotificationSentFromExamMainResultId($examMainResultId);
                $studentId = $this->getStudentIdFromExamMainResultId($examMainResultId);
                $classTeacherId = $this->getClassTeacherIdFromExamMainResultId($examMainResultId);
                $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                $examMainId = $this->getExamMainIdFromExamMainResultId($examMainResultId);
                $examMainTitle = $exam->getTitleFromExamMainId($examMainId);
                $examStartTime = $exam->getExamStartDateFromExamMainId($examMainId);

                if ($notificationSent > 0) {
                    if ($currentTeacherHasCommented > 0) {
                        $this->notifyStudentAndParentOfTeacherCommentOnExamMainChanges($examMainResultId, $examMainId, $examMainTitle, $examStartTime,
                            $teacherCommentTitle, $studentId, $teacherId);
                    } else {
                        /**/
                        $this->notifyStudentAndParentOfTeacherCommentOnExamMain($examMainResultId, $examMainId, $examMainTitle, $examStartTime,
                            $teacherCommentTitle, $studentId, $teacherId);
                    }
                }
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTeacherHasCommentedFromExamResultId($examResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_has_commented FROM exam_results WHERE exam_result_id = ?;");
            $stmt->bind_param("i", $examResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherHasCommented);
                $stmt->fetch();
                $stmt->close();
                return $teacherHasCommented;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNotificationSentFromExamResultId($examResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT notification_sent FROM exam_results WHERE exam_result_id = ?;");
            $stmt->bind_param("i", $examResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($notificationSent);
                $stmt->fetch();
                $stmt->close();
                return $notificationSent;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExamIdFromExamResultId($examResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT exam_id FROM exam_results WHERE exam_result_id = ?;");
            $stmt->bind_param("i", $examResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($examId);
                $stmt->fetch();
                $stmt->close();
                return $examId;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTeacherHasCommentedFromExamMainResultId($examMainResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_has_commented FROM exam_main_results WHERE exam_main_result_id = ?;");
            $stmt->bind_param("i", $examMainResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherHasCommented);
                $stmt->fetch();
                $stmt->close();
                return $teacherHasCommented;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNotificationSentFromExamMainResultId($examMainResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT notification_sent FROM exam_main_results WHERE exam_main_result_id = ?;");
            $stmt->bind_param("i", $examMainResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($notificationSent);
                $stmt->fetch();
                $stmt->close();
                return $notificationSent;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function generateRankAndEvaluateStudentFromExamResultId($examResultId, $examId, $obtainedScore)
    {
        try {
            $examCoach = new examCoach();
            $exam = new exam();

            $teacherId = $this->getTeacherIdFromExamResultId($examResultId);
            $studentId = $this->getStudentIdFromExamResultId($examResultId);
            $subjectId = $exam->getSubjectIdFromExamId($examId);

            $maxScore = $exam->getMaxScoreFromExamId($examId);
            $studentPercentage = round(($obtainedScore / 100) * $maxScore);
            $studentAverage = $examCoach->getStudentAverageFromStudentIdAndSubjectId($studentId, $subjectId);
            $evaluateStudentId = $examCoach->getEvaluateStudentIdFromStudentIdAndSubjectId($studentId, $subjectId);
            $autoSet = $examCoach->getAutoSetFromEvaluateStudentId($evaluateStudentId);
            $currentStudentLevel = $examCoach->getStudentLevelFromEvaluateStudentId($evaluateStudentId);
            if ($studentAverage == 0) {
                /*Is initial*/
                $newStudentAverage = $studentPercentage;
                if ($examCoach->setStudentAverageFromEvaluateStudentId($newStudentAverage, $evaluateStudentId)) {
                    if ($autoSet > 0) {
                        $newStudentLevel = $examCoach->calculateStudentLevelFromStudentAverage($newStudentAverage);
                        if ($currentStudentLevel == $newStudentLevel) {
                            /* Do nothing */
                        } else {
                            $examCoach->setStudentLevelFromEvaluateStudentId($newStudentLevel, $evaluateStudentId);
                        }
                    } else {
                        $newStudentLevel = $examCoach->calculateStudentLevelFromStudentAverage($newStudentAverage);
                        if ($currentStudentLevel == $newStudentLevel) {
                            /* Do nothing */
                        } else {
                            $subject = new subject();
                            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                            if ($currentStudentLevel > $newStudentLevel) {
                                $currentStudentLevel = $examCoach->getStudentLevelInWordsFromStudentLevel($currentStudentLevel);
                                $newStudentLevel = $examCoach->getStudentLevelInWordsFromStudentLevel($newStudentLevel);
                                $this->notifyTeacherOfStudentDecreaseInEvaluation($autoSet, $teacherId, $studentId, $currentStudentLevel, $newStudentLevel, $subjectTitle);
                            } else {
                                $currentStudentLevel = $examCoach->getStudentLevelInWordsFromStudentLevel($currentStudentLevel);
                                $newStudentLevel = $examCoach->getStudentLevelInWordsFromStudentLevel($newStudentLevel);
                                $this->notifyTeacherOfStudentIncreaseInEvaluation($autoSet, $teacherId, $studentId, $currentStudentLevel, $newStudentLevel, $subjectTitle);
                            }
                        }
                    }
                }
            } else {
                /*Is not initial*/
                $newStudentAverage = round(($studentAverage + $studentPercentage) / 2);
                if ($examCoach->setStudentAverageFromEvaluateStudentId($newStudentAverage, $evaluateStudentId)) {
                    if ($autoSet > 0) {
                        $newStudentLevel = $examCoach->calculateStudentLevelFromStudentAverage($newStudentAverage);
                        if ($currentStudentLevel == $newStudentLevel) {
                            /* Do nothing */
                        } else {
                            $subject = new subject();
                            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                            $examCoach->setStudentLevelFromEvaluateStudentId($newStudentLevel, $evaluateStudentId);
                            if ($currentStudentLevel > $newStudentLevel) {
                                $currentStudentLevel = $examCoach->getStudentLevelInWordsFromStudentLevel($currentStudentLevel);
                                $newStudentLevel = $examCoach->getStudentLevelInWordsFromStudentLevel($newStudentLevel);
                                $this->notifyTeacherOfStudentDecreaseInEvaluation($autoSet, $teacherId, $studentId, $currentStudentLevel, $newStudentLevel, $subjectTitle);
                            } else {
                                $currentStudentLevel = $examCoach->getStudentLevelInWordsFromStudentLevel($currentStudentLevel);
                                $newStudentLevel = $examCoach->getStudentLevelInWordsFromStudentLevel($newStudentLevel);
                                $this->notifyTeacherOfStudentIncreaseInEvaluation($autoSet, $teacherId, $studentId, $currentStudentLevel, $newStudentLevel, $subjectTitle);
                            }
                        }
                    } else {
                        $newStudentLevel = $examCoach->calculateStudentLevelFromStudentAverage($newStudentAverage);
                        if ($currentStudentLevel == $newStudentLevel) {
                            /* Do nothing */
                        } else {
                            $subject = new subject();
                            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                            if ($currentStudentLevel > $newStudentLevel) {
                                $currentStudentLevel = $examCoach->getStudentLevelInWordsFromStudentLevel($currentStudentLevel);
                                $newStudentLevel = $examCoach->getStudentLevelInWordsFromStudentLevel($newStudentLevel);
                                $this->notifyTeacherOfStudentDecreaseInEvaluation($autoSet, $teacherId, $studentId, $currentStudentLevel, $newStudentLevel, $subjectTitle);
                            } else {
                                $currentStudentLevel = $examCoach->getStudentLevelInWordsFromStudentLevel($currentStudentLevel);
                                $newStudentLevel = $examCoach->getStudentLevelInWordsFromStudentLevel($newStudentLevel);
                                $this->notifyTeacherOfStudentIncreaseInEvaluation($autoSet, $teacherId, $studentId, $currentStudentLevel, $newStudentLevel, $subjectTitle);
                            }
                        }
                    }
                }
            }

            $isDeleted = 0;
            $queryListOfExamStudents = "SELECT exam_result_id, obtained_score, rank FROM exam_results 
            where exam_id = $examId and is_deleted = $isDeleted order by obtained_score desc;";
            $resultListOfExamStudents = mysqli_query($this->con, $queryListOfExamStudents);
            $iterator = 0;
            $rank = 0;
            $lastScore = false;
            while ($row = mysqli_fetch_array($resultListOfExamStudents)) {
                $iterator++;
                $examResultId = $row['exam_result_id'];
                $obtainedScore = $row['obtained_score'];
                $currentRank = $row['rank'];

                if ($lastScore != $obtainedScore) {
                    $lastScore = $obtainedScore;
                    $rank = $iterator;
                }

                if ($currentRank == $rank) {
                    /* Do nothing */
                } else {
                    $this->setRankFromExamResultId($rank, $examResultId);
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function generateOverallAndRankFromExamMainResultId($examMainResultId)
    {
        try {
            /*First overall*/
            $exam = new exam();
            $studentId = $this->getStudentIdFromExamMainResultId($examMainResultId);
            $isDeleted = 0;
            $examMainId = $this->getExamMainIdFromExamMainResultId($examMainResultId);
            $queryListOfExamsInMainExam = "SELECT exam_id FROM exam_main_exam where exam_main_id = $examMainId 
            and is_deleted = $isDeleted;";
            $resultListOfExamsInMainExam = mysqli_query($this->con, $queryListOfExamsInMainExam);
            $iterator = 0;
            $overall = 0;
            while ($row = mysqli_fetch_array($resultListOfExamsInMainExam)) {
                $examId = $row['exam_id'];
                if ($exam->getIsDeletedFromExamId($examId) > 0) {
                    /* Do nothing */
                } else {
                    $iterator++;
                    if ($this->checkIfStudentExistsInExamResultFromStudentIdAndExamId($studentId, $examId)) {
                        $examResultId = $this->getExamResultIdFromStudentIdAndExamId($studentId, $examId);
                        $resultUploaded = $this->getResultUploadedFromExamResultId($examResultId);
                        if ($resultUploaded > 0) {
                            $obtainedScore = $this->getObtainedScoreFromExamResultId($examResultId);
                            $overall = $overall + $obtainedScore;
                        }
                    }
                }
            }
            $overall = $overall / $iterator;
            $overall = round($overall, 2);
            if ($this->setOverallFromExamMainResultId($overall, $examMainResultId)) {
                /* Setting rank */
                $isDeleted = 0;
                $resultsUploaded = 1;
                $queryListOfExamMainStudents = "SELECT exam_main_result_id, overall, rank FROM exam_main_results 
                where exam_main_id = $examMainId and results_uploaded = $resultsUploaded
                and is_deleted = $isDeleted order by overall desc;";
                $resultListOfExamMainStudents = mysqli_query($this->con, $queryListOfExamMainStudents);
                $iterator = 0;
                $rank = 0;
                $lastScore = false;
                while ($row = mysqli_fetch_array($resultListOfExamMainStudents)) {
                    $iterator++;
                    $examMainResultId = $row['exam_main_result_id'];
                    $overall = $row['overall'];
                    $currentRank = $row['rank'];

                    if ($lastScore != $overall) {
                        $lastScore = $overall;
                        $rank = $iterator;
                    }

                    if ($currentRank == $rank) {
                        /* Do nothing */
                    } else {
                        $this->setRankFromExamMainResultId($rank, $examMainResultId);
                    }
                }
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getRankFromExamResultId($examResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT rank FROM exam_results WHERE exam_result_id = ?;");
            $stmt->bind_param("i", $examResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($rank);
                $stmt->fetch();
                $stmt->close();
                return $rank;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentIdFromExamResultId($examResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM exam_results WHERE exam_result_id = ?;");
            $stmt->bind_param("i", $examResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentId);
                $stmt->fetch();
                $stmt->close();
                return $studentId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTeacherIdFromExamResultId($examResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_id FROM exam_results WHERE exam_result_id = ?;");
            $stmt->bind_param("i", $examResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherId);
                $stmt->fetch();
                $stmt->close();
                return $teacherId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStudentIdFromExamMainResultId($examMainResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM exam_main_results WHERE exam_main_result_id = ?;");
            $stmt->bind_param("i", $examMainResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentId);
                $stmt->fetch();
                $stmt->close();
                return $studentId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getClassTeacherIdFromExamMainResultId($examMainResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_teacher_id FROM exam_main_results WHERE exam_main_result_id = ?;");
            $stmt->bind_param("i", $examMainResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($classTeacherId);
                $stmt->fetch();
                $stmt->close();
                return $classTeacherId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExamMainIdFromExamMainResultId($examMainResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT exam_main_id FROM exam_main_results WHERE exam_main_result_id = ?;");
            $stmt->bind_param("i", $examMainResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($examMainId);
                $stmt->fetch();
                $stmt->close();
                return $examMainId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getExamMainResultIdFromStudentIdAndExamMainId($studentId, $examMainId)
    {
        try {
            $stmt = $this->con->prepare("SELECT exam_main_result_id FROM exam_main_results 
            WHERE student_id = ? AND exam_main_id = ?;");
            $stmt->bind_param("ii", $studentId, $examMainId);
            if ($stmt->execute()) {
                $stmt->bind_result($examMainResultId);
                $stmt->fetch();
                $stmt->close();
                return $examMainResultId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentResults($schoolId, $userAccountId, $type)
    {
        try {
            $exam = new exam();
            $teacher = new teacher();
            $subject = new subject();

            $responseListOfExamResults = array();

            $isDeleted = 0;
            if (strcasecmp($type, 'student') == 0) {
                $resultUploaded = 1;
                $queryListOfRecentExamResults = "SELECT exam_result_id, subject_id, rank, obtained_score, teacher_id,
                exam_id, teacher_comment_title, teacher_has_commented, teacher_comment, result_uploaded, date_modified 
                FROM exam_results where school_id = $schoolId and student_id = $userAccountId 
                and is_deleted = $isDeleted and result_uploaded = $resultUploaded order by date_modified asc;";
            } else {
                $queryListOfRecentExamResults = "SELECT exam_result_id, subject_id, rank, obtained_score, teacher_id,
                exam_id, teacher_comment_title, teacher_has_commented, teacher_comment, result_uploaded, date_modified 
                FROM exam_results where school_id = $schoolId and student_id = $userAccountId 
                and is_deleted = $isDeleted order by date_modified asc;";
            }

            $resultListOfRecentExamResults = mysqli_query($this->con, $queryListOfRecentExamResults);

            while ($row = mysqli_fetch_array($resultListOfRecentExamResults)) {
                $examResultId = $row['exam_result_id'];
                $subjectId = $row['subject_id'];
                $rank = $row['rank'];
                $obtainedScore = $row['obtained_score'];
                $teacherId = $row['teacher_id'];
                $examId = $row['exam_id'];
                $teacherCommentTitle = $row['teacher_comment_title'];
                $teacherHasCommented = $row['teacher_has_commented'];
                $teacherComment = $row['teacher_comment'];
                $resultUploaded = $row['result_uploaded'];
                $dateModified = $row['date_modified'];

                $resultDate = getTimeAgo($dateModified);

                $examResultsUploaded = $exam->getExamResultsUploadedFromExamId($examId);

                $examMaxScore = $exam->getMaxScoreFromExamId($examId);
                $examPassingMarks = $exam->getPassingScoreFromExamId($examId);
                $examTitle = $exam->getTitleFromExamId($examId);
                $isExamMain = $exam->getIsExamMainFromExamId($examId);
                if ($isExamMain > 0) {
                    $examMainId = $exam->getExamMainIdFromExamId($examId);
                    $examMainTitle = $exam->getTitleFromExamMainId($examMainId);
                } else {
                    $examMainTitle = "";
                }

                $examStartTime = $exam->getExamStartTimeFromExamId($examId);
                $examStartTime = new DateTime($examStartTime);
                $examConductedOn = $examStartTime->format('g:i a, jS M j, Y');

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $numberOfStudents = $exam->getNumberOfStudentsFromExamId($examId);

                if ($resultUploaded > 0) {
                    $rank = getOrdinalSuffix($rank);
                    $examAverageScore = $this->getAverageScoreFromExamId($examId);
                    $examHighestScore = $this->getHighestScoreFromExamId($examId);
                    $examLowestScore = $this->getLowestScoreFromExamId($examId);
                } else {
                    $rank = "";
                    $examAverageScore = 0;
                    $examHighestScore = 0;
                    $examLowestScore = 0;
                }

                $examMaxScore = $examMaxScore + 0;
                $examPassingMarks = $examPassingMarks + 0;
                $examAverageScore = $examAverageScore + 0;
                $examHighestScore = $examHighestScore + 0;
                $examLowestScore = $examLowestScore + 0;
                $obtainedScore = $obtainedScore + 0;

                array_push($responseListOfExamResults, array(
                    '1' => $examResultId,
                    '2' => $examTitle,
                    '3' => $isExamMain,
                    '4' => $obtainedScore,
                    '5' => $examMainTitle,
                    '6' => $rank,
                    '7' => $examPassingMarks,
                    '8' => $examMaxScore,
                    '9' => $resultUploaded,
                    'a' => $examConductedOn,
                    'b' => $resultDate,
                    'c' => $numberOfStudents,
                    'd' => $examResultsUploaded,
                    'e' => 0, /*numberOfPapers*/
                    'f' => $subjectTitle,

                    'g' => $teacherHasCommented,
                    'h' => $teacherCommentTitle,
                    'i' => $teacherName,
                    'j' => $teacherComment,

                    'k' => $examAverageScore,
                    'l' => $examHighestScore,
                    'm' => $examLowestScore
                ));
            }

            if (isset($responseListOfExamResults)
            ) {
                return $responseListOfExamResults;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTeacherResults($schoolId, $userAccountId, $type)
    {
        try {
            /*
             * Completed = 0
             * Incomplete = 1
             * Pending = 2
             * */

            $exam = new exam();
            $result = new results();
            $division = new division();
            $subject = new subject();
            $teacher = new teacher();
            $student = new student();

            $responseListOfExamResults = array();

            $isDeleted = 0;
            if (strcasecmp($type, 'student') == 0) {
                $resultUploaded = 1;
                $queryListOfExamResults = "SELECT exam_id, subject_id, title, exam_abb, exam_has_image, exam_image_link,
                max_score,passing_score,school_div_id,is_exam_main,exam_results_uploaded,exam_start_time
                FROM exam where school_id = $schoolId and is_deleted = $isDeleted and teacher_id = $userAccountId
                and exam_results_uploaded = $resultUploaded order by date_modified desc;";
            } else {
                $queryListOfExamResults = "SELECT exam_id, subject_id, title, exam_abb, exam_has_image, exam_image_link,
                max_score,passing_score,school_div_id,is_exam_main,exam_results_uploaded,exam_start_time
                FROM exam where school_id = $schoolId and is_deleted = $isDeleted and teacher_id = $userAccountId
                order by date_modified desc;";
            }

            $resultListOfExamResults = mysqli_query($this->con, $queryListOfExamResults);

            while ($row = mysqli_fetch_array($resultListOfExamResults)) {
                $examId = $row['exam_id'];
                $subjectId = $row['subject_id'];

                $examTitle = $row['title'];
                $examAbb = $row['exam_abb'];
                $examHasImage = $row['exam_has_image'];
                $examImageLink = $row['exam_image_link'];

                $examMaxMarks = $row['max_score'];
                $examPassingMarks = $row['passing_score'];

                $schoolDivId = $row['school_div_id'];
                $isExamMain = $row['is_exam_main'];

                $examResultsUploaded = $row['exam_results_uploaded'];
                $examStartTime = $row['exam_start_time'];

                $teacherId = $userAccountId;

                $numberOfStudents = $this->getNumberOfStudentsFromExamId($examId);

                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                if ($isExamMain > 0) {
                    $examMainId = $exam->getExamMainIdFromExamId($examId);
                    $examMainTitle = $exam->getTitleFromExamMainId($examMainId);
                } else {
                    $examMainTitle = "";
                }

                $examStartTime = new DateTime($examStartTime);
                $examConductedOn = $examStartTime->format('jS M j, Y');

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                if ($teacherHasImage > 0) {
                    $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                } else {
                    $teacherImageLink = "";
                }

                $numberOfChecked = $result->getNumberOfCheckedFromExamId($examId);
                $numberOfCommented = $result->getNumberOfCommentedFromExamId($examId);

                if ($examResultsUploaded > 0) {
                    /*Completed*/
                    $resultState = 0;
                } else if ($numberOfChecked > 0) {
                    $resultState = 1;
                } else {
                    $resultState = 2;
                }

                if ($resultState == 0) {
                    $firstRankerExamResultId = $result->getExamResultIdFromRankAndExamId(1, $examId);
                    $secondRankerExamResultId = $result->getExamResultIdFromRankAndExamId(2, $examId);
                    $thirdRankerExamResultId = $result->getExamResultIdFromRankAndExamId(3, $examId);

                    $firstRankerScore = $result->getObtainedScoreFromExamResultId($firstRankerExamResultId);
                    $secondRankerScore = $result->getObtainedScoreFromExamResultId($secondRankerExamResultId);
                    $thirdRankerScore = $result->getObtainedScoreFromExamResultId($thirdRankerExamResultId);

                    $firstStudentId = $result->getStudentIdFromExamResultId($firstRankerExamResultId);
                    $secondStudentId = $result->getStudentIdFromExamResultId($secondRankerExamResultId);
                    $thirdStudentId = $result->getStudentIdFromExamResultId($thirdRankerExamResultId);

                    $firstRankerFirstName = $student->getStudentFirstNameFromStudentId($firstStudentId);
                    $secondRankerFirstName = $student->getStudentFirstNameFromStudentId($secondStudentId);
                    $thirdRankerFirstName = $student->getStudentFirstNameFromStudentId($thirdStudentId);

                    $firstRankerLastName = $student->getStudentLastNameFromStudentId($firstStudentId);
                    $secondRankerLastName = $student->getStudentLastNameFromStudentId($secondStudentId);
                    $thirdRankerLastName = $student->getStudentLastNameFromStudentId($thirdStudentId);

                    $averageRankerScore = $result->getAverageScoreFromExamId($examId);

                } else {
                    $firstRankerFirstName = "";
                    $secondRankerFirstName = "";
                    $thirdRankerFirstName = "";

                    $firstRankerLastName = "";
                    $secondRankerLastName = "";
                    $thirdRankerLastName = "";

                    $firstRankerScore = 0.0;
                    $secondRankerScore = 0.0;
                    $thirdRankerScore = 0.0;
                    $averageRankerScore = 0.0;
                }

                $examMaxMarks = $examMaxMarks + 0;
                $examPassingMarks = $examPassingMarks + 0;
                $firstRankerScore = $firstRankerScore + 0;
                $secondRankerScore = $secondRankerScore + 0;
                $thirdRankerScore = $thirdRankerScore + 0;
                $averageRankerScore = $averageRankerScore + 0;

                array_push($responseListOfExamResults, array(
                    '1' => $examId,
                    '2' => $examTitle,

                    '3' => $examAbb,
                    '4' => $examHasImage,
                    '5' => $examImageLink,

                    '6' => $numberOfStudents,
                    '7' => $numberOfChecked,
                    '8' => $numberOfCommented,

                    '9' => $isExamMain,
                    'a' => $examMainTitle,

                    'b' => $subjectTitle,
                    'c' => $subjectAbb,

                    'd' => $examPassingMarks,
                    'e' => $examMaxMarks,

                    'f' => $examConductedOn,

                    'g' => $schoolDivName,
                    'h' => $schoolDivAbb,
                    'i' => $schoolDivHasImage,
                    'j' => $schoolDivImageLink,

                    'k' => $teacherName,
                    'l' => $teacherAbb,
                    'm' => $teacherHasImage,
                    'n' => $teacherImageLink,

                    'o' => $resultState,

                    'p' => $firstRankerFirstName,
                    'q' => $secondRankerFirstName,
                    'r' => $thirdRankerFirstName,

                    's' => $firstRankerLastName,
                    't' => $secondRankerLastName,
                    'u' => $thirdRankerLastName,

                    'v' => $firstRankerScore,
                    'w' => $secondRankerScore,
                    'x' => $thirdRankerScore,
                    'y' => $averageRankerScore
                ));
            }

            if (isset($responseListOfExamResults)) {
                return $responseListOfExamResults;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllSchoolResults($schoolId)
    {
        try {
            /*
             * Completed = 0
             * Incomplete = 1
             * Pending = 2
             * */

            $exam = new exam();
            $result = new results();
            $division = new division();
            $subject = new subject();
            $teacher = new teacher();
            $student = new student();

            $responseListOfExamResults = array();

            $isDeleted = 0;
            $queryListOfExamResults = "SELECT exam_id, subject_id, title, exam_abb, exam_has_image, exam_image_link,
            max_score,passing_score,school_div_id,is_exam_main,exam_results_uploaded,exam_start_time,teacher_id
            FROM exam where school_id = $schoolId and is_deleted = $isDeleted order by date_modified desc;";
            $resultListOfExamResults = mysqli_query($this->con, $queryListOfExamResults);

            while ($row = mysqli_fetch_array($resultListOfExamResults)) {
                $examId = $row['exam_id'];
                $subjectId = $row['subject_id'];

                $examTitle = $row['title'];
                $examAbb = $row['exam_abb'];
                $examHasImage = $row['exam_has_image'];
                $examImageLink = $row['exam_image_link'];

                $examMaxMarks = $row['max_score'];
                $examPassingMarks = $row['passing_score'];

                $schoolDivId = $row['school_div_id'];
                $isExamMain = $row['is_exam_main'];

                $examResultsUploaded = $row['exam_results_uploaded'];
                $examStartTime = $row['exam_start_time'];

                $teacherId = $row['teacher_id'];

                $numberOfStudents = $this->getNumberOfStudentsFromExamId($examId);

                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                if ($isExamMain > 0) {
                    $examMainId = $exam->getExamMainIdFromExamId($examId);
                    $examMainTitle = $exam->getTitleFromExamMainId($examMainId);
                } else {
                    $examMainTitle = "";
                }

                $examStartTime = new DateTime($examStartTime);
                $examConductedOn = $examStartTime->format('jS M j, Y');

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                if ($teacherHasImage > 0) {
                    $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                } else {
                    $teacherImageLink = "";
                }

                $numberOfChecked = $result->getNumberOfCheckedFromExamId($examId);
                $numberOfCommented = $result->getNumberOfCommentedFromExamId($examId);

                if ($examResultsUploaded > 0) {
                    /*Completed*/
                    $resultState = 0;
                } else if ($numberOfChecked > 0) {
                    $resultState = 1;
                } else {
                    $resultState = 2;
                }

                if ($resultState == 0) {
                    $firstRankerExamResultId = $result->getExamResultIdFromRankAndExamId(1, $examId);
                    if ($firstRankerExamResultId === NULL) {
                        $firstRankerFirstName = "";
                        $firstRankerLastName = "";
                        $firstRankerScore = 0.0;
                    } else {
                        $firstRankerScore = $result->getObtainedScoreFromExamResultId($firstRankerExamResultId);
                        $firstStudentId = $result->getStudentIdFromExamResultId($firstRankerExamResultId);
                        $firstRankerFirstName = $student->getStudentFirstNameFromStudentId($firstStudentId);
                        $firstRankerLastName = $student->getStudentLastNameFromStudentId($firstStudentId);
                    }

                    $secondRankerExamResultId = $result->getExamResultIdFromRankAndExamId(2, $examId);
                    if ($secondRankerExamResultId === NULL) {
                        $secondRankerFirstName = "";
                        $secondRankerLastName = "";
                        $secondRankerScore = 0.0;
                    } else {
                        $secondRankerScore = $result->getObtainedScoreFromExamResultId($secondRankerExamResultId);
                        $secondStudentId = $result->getStudentIdFromExamResultId($secondRankerExamResultId);
                        $secondRankerFirstName = $student->getStudentFirstNameFromStudentId($secondStudentId);
                        $secondRankerLastName = $student->getStudentLastNameFromStudentId($secondStudentId);
                    }

                    $thirdRankerExamResultId = $result->getExamResultIdFromRankAndExamId(3, $examId);
                    if ($thirdRankerExamResultId === NULL) {
                        $thirdRankerFirstName = "";
                        $thirdRankerLastName = "";
                        $thirdRankerScore = 0.0;
                    } else {
                        $thirdRankerScore = $result->getObtainedScoreFromExamResultId($thirdRankerExamResultId);
                        $thirdStudentId = $result->getStudentIdFromExamResultId($thirdRankerExamResultId);
                        $thirdRankerFirstName = $student->getStudentFirstNameFromStudentId($thirdStudentId);
                        $thirdRankerLastName = $student->getStudentLastNameFromStudentId($thirdStudentId);
                    }

                    $averageRankerScore = $result->getAverageScoreFromExamId($examId);
                } else {
                    $firstRankerFirstName = "";
                    $secondRankerFirstName = "";
                    $thirdRankerFirstName = "";

                    $firstRankerLastName = "";
                    $secondRankerLastName = "";
                    $thirdRankerLastName = "";

                    $firstRankerScore = 0.0;
                    $secondRankerScore = 0.0;
                    $thirdRankerScore = 0.0;
                    $averageRankerScore = 0.0;
                }

                $examMaxMarks = $examMaxMarks + 0;
                $examPassingMarks = $examPassingMarks + 0;
                $firstRankerScore = $firstRankerScore + 0;
                $secondRankerScore = $secondRankerScore + 0;
                $thirdRankerScore = $thirdRankerScore + 0;
                $averageRankerScore = $averageRankerScore + 0;

                array_push($responseListOfExamResults, array(
                    '1' => (int)$examId,
                    '2' => $examTitle,

                    '3' => $examAbb,
                    '4' => (int)$examHasImage,
                    '5' => $examImageLink,

                    '6' => $numberOfStudents,
                    '7' => $numberOfChecked,
                    '8' => $numberOfCommented,

                    '9' => $isExamMain,
                    'a' => $examMainTitle,

                    'b' => $subjectTitle,
                    'c' => $subjectAbb,

                    'd' => (int)$examPassingMarks,
                    'e' => (int)$examMaxMarks,

                    'f' => (int)$examConductedOn,

                    'g' => $schoolDivName,
                    'h' => $schoolDivAbb,
                    'i' => (int)$schoolDivHasImage,
                    'j' => $schoolDivImageLink,

                    'k' => $teacherName,
                    'l' => $teacherAbb,
                    'm' => (int)$teacherHasImage,
                    'n' => $teacherImageLink,

                    'o' => (int)$resultState,

                    'p' => $firstRankerFirstName,
                    'q' => $secondRankerFirstName,
                    'r' => $thirdRankerFirstName,

                    's' => $firstRankerLastName,
                    't' => $secondRankerLastName,
                    'u' => $thirdRankerLastName,

                    'v' => $firstRankerScore,
                    'w' => $secondRankerScore,
                    'x' => $thirdRankerScore,
                    'y' => $averageRankerScore
                ));
            }

            if (isset($responseListOfExamResults)) {
                return $responseListOfExamResults;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllGuestSchoolResults($guestSchoolId)
    {
        try {
            /*
             * Completed = 0
             * Incomplete = 1
             * Pending = 2
             * */

            $exam = new exam();
            $result = new results();
            $division = new division();
            $subject = new subject();
            $teacher = new teacher();
            $student = new student();
            $school = new school();
            $classTeacher = new classTeacher();

            $isDeleted = 0;
            $isPublic = 1;
            $conducted = 1;
            $examResultsUploaded = 1;

            $responseListOfExamResults = array();
            $responseListOfMainExamResults = array();

            $isPrime = $school->getIsPrimeFromGuestSchoolId($guestSchoolId);

            if ($isPrime > 0) {
                $schoolId = $school->getSchoolIdFromGuestSchoolId($guestSchoolId);

                $queryListOfExamResults = "SELECT exam_id, subject_id, title, exam_abb, exam_has_image, exam_image_link,
                max_score,passing_score,school_div_id,is_exam_main,exam_start_time,teacher_id
                FROM exam where school_id = $schoolId and is_deleted = $isDeleted and is_public = $isPublic
                and exam_conducted = $conducted and exam_results_uploaded = $examResultsUploaded order by date_modified desc;";
                $resultListOfExamResults = mysqli_query($this->con, $queryListOfExamResults);

                while ($row = mysqli_fetch_array($resultListOfExamResults)) {
                    $examId = $row['exam_id'];
                    $subjectId = $row['subject_id'];

                    $examTitle = $row['title'];
                    $examAbb = $row['exam_abb'];
                    $examHasImage = $row['exam_has_image'];
                    $examImageLink = $row['exam_image_link'];

                    $examMaxMarks = $row['max_score'];
                    $examPassingMarks = $row['passing_score'];

                    $schoolDivId = $row['school_div_id'];
                    $isExamMain = $row['is_exam_main'];

                    $examStartTime = $row['exam_start_time'];

                    $teacherId = $row['teacher_id'];

                    $numberOfStudents = $this->getNumberOfStudentsFromExamId($examId);

                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                    if ($isExamMain > 0) {
                        $examMainId = $exam->getExamMainIdFromExamId($examId);
                        $examMainTitle = $exam->getTitleFromExamMainId($examMainId);
                    } else {
                        $examMainTitle = "";
                    }

                    $examStartTime = new DateTime($examStartTime);
                    $examConductedOn = $examStartTime->format('jS M j, Y');

                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);

                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                    $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                    $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                    if ($teacherHasImage > 0) {
                        $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                    } else {
                        $teacherImageLink = "";
                    }

                    $numberOfChecked = $result->getNumberOfCheckedFromExamId($examId);
                    $numberOfCommented = $result->getNumberOfCommentedFromExamId($examId);

                    if ($examResultsUploaded > 0) {
                        /*Completed*/
                        $resultState = 0;
                    } else if ($numberOfChecked > 0) {
                        $resultState = 1;
                    } else {
                        $resultState = 2;
                    }

                    if ($resultState == 0) {
                        $firstRankerExamResultId = $result->getExamResultIdFromRankAndExamId(1, $examId);
                        if ($firstRankerExamResultId === NULL) {
                            $firstRankerFirstName = "";
                            $firstRankerLastName = "";
                            $firstRankerScore = 0.0;
                        } else {
                            $firstRankerScore = $result->getObtainedScoreFromExamResultId($firstRankerExamResultId);
                            $firstStudentId = $result->getStudentIdFromExamResultId($firstRankerExamResultId);
                            $firstRankerFirstName = $student->getStudentFirstNameFromStudentId($firstStudentId);
                            $firstRankerLastName = $student->getStudentLastNameFromStudentId($firstStudentId);
                        }

                        $secondRankerExamResultId = $result->getExamResultIdFromRankAndExamId(2, $examId);
                        if ($secondRankerExamResultId === NULL) {
                            $secondRankerFirstName = "";
                            $secondRankerLastName = "";
                            $secondRankerScore = 0.0;
                        } else {
                            $secondRankerScore = $result->getObtainedScoreFromExamResultId($secondRankerExamResultId);
                            $secondStudentId = $result->getStudentIdFromExamResultId($secondRankerExamResultId);
                            $secondRankerFirstName = $student->getStudentFirstNameFromStudentId($secondStudentId);
                            $secondRankerLastName = $student->getStudentLastNameFromStudentId($secondStudentId);
                        }

                        $thirdRankerExamResultId = $result->getExamResultIdFromRankAndExamId(3, $examId);
                        if ($thirdRankerExamResultId === NULL) {
                            $thirdRankerFirstName = "";
                            $thirdRankerLastName = "";
                            $thirdRankerScore = 0.0;
                        } else {
                            $thirdRankerScore = $result->getObtainedScoreFromExamResultId($thirdRankerExamResultId);
                            $thirdStudentId = $result->getStudentIdFromExamResultId($thirdRankerExamResultId);
                            $thirdRankerFirstName = $student->getStudentFirstNameFromStudentId($thirdStudentId);
                            $thirdRankerLastName = $student->getStudentLastNameFromStudentId($thirdStudentId);
                        }

                        $averageRankerScore = $result->getAverageScoreFromExamId($examId);
                    } else {
                        $firstRankerFirstName = "";
                        $secondRankerFirstName = "";
                        $thirdRankerFirstName = "";

                        $firstRankerLastName = "";
                        $secondRankerLastName = "";
                        $thirdRankerLastName = "";

                        $firstRankerScore = 0.0;
                        $secondRankerScore = 0.0;
                        $thirdRankerScore = 0.0;
                        $averageRankerScore = 0.0;
                    }

                    array_push($responseListOfExamResults, array(
                        '1' => (int)$examId,
                        '2' => $examTitle,

                        '3' => $examAbb,
                        '4' => (int)$examHasImage,
                        '5' => $examImageLink,

                        '6' => $numberOfStudents,
                        '7' => $numberOfChecked,
                        '8' => $numberOfCommented,

                        '9' => $isExamMain,
                        'a' => $examMainTitle,

                        'b' => $subjectTitle,
                        'c' => $subjectAbb,

                        'd' => (int)$examPassingMarks,
                        'e' => (int)$examMaxMarks,

                        'f' => (int)$examConductedOn,

                        'g' => $schoolDivName,
                        'h' => $schoolDivAbb,
                        'i' => (int)$schoolDivHasImage,
                        'j' => $schoolDivImageLink,

                        'k' => $teacherName,
                        'l' => $teacherAbb,
                        'm' => (int)$teacherHasImage,
                        'n' => $teacherImageLink,

                        'o' => (int)$resultState,

                        'p' => $firstRankerFirstName,
                        'q' => $secondRankerFirstName,
                        'r' => $thirdRankerFirstName,

                        's' => $firstRankerLastName,
                        't' => $secondRankerLastName,
                        'u' => $thirdRankerLastName,

                        'v' => $firstRankerScore,
                        'w' => $secondRankerScore,
                        'x' => $thirdRankerScore,
                        'y' => $averageRankerScore
                    ));
                }

                $queryListOfMainExamResults = "SELECT exam_main_id, title, exam_start_date, exam_main_abb, exam_main_has_image,
                exam_main_image_link, school_div_id FROM exam_main where school_id = $schoolId 
                and is_deleted = $isDeleted and conducted = $conducted and is_public = $isPublic and exam_results_uploaded = $examResultsUploaded 
                order by date_modified desc;";
                $resultListOfMainExamResults = mysqli_query($this->con, $queryListOfMainExamResults);

                while ($row = mysqli_fetch_array($resultListOfMainExamResults)) {
                    $examMainId = $row['exam_main_id'];

                    $numberOfChecked = $result->getNumberOfCheckedFromExamMainId($examMainId);
                    $numberOfPapers = $exam->getNumberOfExamsInMainExamFromExamMainId($examMainId);

                    $resultState = 0;

                    if ($resultState < 3) {
                        $examTitle = $row['title'];
                        $examStartTime = $row['exam_start_date'];
                        $examMainAbb = $row['exam_main_abb'];
                        $examMainHasImage = $row['exam_main_has_image'];
                        $examMainImageLink = $row['exam_main_image_link'];
                        $schoolDivId = $row['school_div_id'];

                        $numberOfCommented = $result->getNumberOfCommentedFromExamMainId($examMainId);
                        $numberOfStudents = $this->getNumberOfStudentsFromExamMainId($examMainId);

                        $examStartTime = new DateTime($examStartTime);
                        $examConductedOn = $examStartTime->format('g i a, jS M j, Y');

                        $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                        $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                        $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                        $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                        if ($classTeacher->schoolDivExitsInClassTeacher($schoolDivId)) {
                            $hasClassTeacher = 1;
                            $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId);
                            $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                            $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                            $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                            $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                            if ($teacherHasImage > 0) {
                                $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                            } else {
                                $teacherImageLink = "";
                            }
                        } else {
                            $hasClassTeacher = 0;
                            $teacherName = "";
                            $teacherAbb = "";
                            $teacherHasImage = 0;
                            $teacherImageLink = "";
                        }

                        if ($resultState == 0) {
                            $firstRankerExamMainResultId = $result->getExamMainResultIdFromRankAndExamMainId(1, $examMainId);
                            $secondRankerExamMainResultId = $result->getExamMainResultIdFromRankAndExamMainId(2, $examMainId);
                            $thirdRankerExamMainResultId = $result->getExamMainResultIdFromRankAndExamMainId(3, $examMainId);

                            $firstRankerScore = $result->getOverallPercentageFromExamMainResultId($firstRankerExamMainResultId);
                            $secondRankerScore = $result->getOverallPercentageFromExamMainResultId($secondRankerExamMainResultId);
                            $thirdRankerScore = $result->getOverallPercentageFromExamMainResultId($thirdRankerExamMainResultId);

                            $firstStudentId = $result->getStudentIdFromExamResultId($firstRankerExamMainResultId);
                            $secondStudentId = $result->getStudentIdFromExamResultId($secondRankerExamMainResultId);
                            $thirdStudentId = $result->getStudentIdFromExamResultId($thirdRankerExamMainResultId);

                            $firstRankerFirstName = $student->getStudentFirstNameFromStudentId($firstStudentId);
                            $secondRankerFirstName = $student->getStudentFirstNameFromStudentId($secondStudentId);
                            $thirdRankerFirstName = $student->getStudentFirstNameFromStudentId($thirdStudentId);

                            $firstRankerLastName = $student->getStudentLastNameFromStudentId($firstStudentId);
                            $secondRankerLastName = $student->getStudentLastNameFromStudentId($secondStudentId);
                            $thirdRankerLastName = $student->getStudentLastNameFromStudentId($thirdStudentId);

                            $averageRankerScore = $result->getAveragePercentageFromExamMainId($examMainId);

                        } else {
                            $firstRankerFirstName = "";
                            $secondRankerFirstName = "";
                            $thirdRankerFirstName = "";

                            $firstRankerLastName = "";
                            $secondRankerLastName = "";
                            $thirdRankerLastName = "";

                            $firstRankerScore = 0.0;
                            $secondRankerScore = 0.0;
                            $thirdRankerScore = 0.0;
                            $averageRankerScore = 0.0;
                        }

                        array_push($responseListOfMainExamResults, array(
                            '1' => $examMainId,
                            '2' => $examTitle,

                            '3' => $examMainAbb,
                            '4' => $examMainHasImage,
                            '5' => $examMainImageLink,

                            '6' => $numberOfStudents,
                            '7' => $numberOfChecked,
                            '8' => $numberOfCommented,

                            '9' => $numberOfPapers,
                            'a' => $examConductedOn,

                            'b' => $schoolDivName,
                            'c' => $schoolDivAbb,
                            'd' => $schoolDivHasImage,
                            'e' => $schoolDivImageLink,

                            'f' => $teacherName,
                            'g' => $teacherAbb,
                            'h' => $teacherHasImage,
                            'i' => $teacherImageLink,

                            'j' => $resultState,

                            'k' => $firstRankerFirstName,
                            'l' => $secondRankerFirstName,
                            'm' => $thirdRankerFirstName,

                            'n' => $firstRankerLastName,
                            'o' => $secondRankerLastName,
                            'p' => $thirdRankerLastName,

                            'q' => $firstRankerScore,
                            'r' => $secondRankerScore,
                            's' => $thirdRankerScore,
                            't' => $averageRankerScore,

                            'u' => $hasClassTeacher
                        ));
                    }
                }

                if (isset($responseListOfExamResults) ||
                    isset($responseListOfMainExamResults)
                ) {
                    $json = array(
                        '1' => $responseListOfMainExamResults,
                        '2' => $responseListOfExamResults
                    );
                    return $json;
                } else {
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

    public function listOfStudentsOfExamResult($examId, $schoolId, $userAccountId,
                                               $userSubAccountType)
    {
        try {
            $user = new user();
            $exam = new exam();
            $teacher = new teacher();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            $examTeacherId = $exam->getTeacherIdFromExamId($examId);

            if (strcasecmp($userAccountType, 'schooladmin') == 0) {
                $canEdit = true;
            } else if (strcasecmp($userAccountType, 'teacher') == 0) {
                if ($examTeacherId == $userAccountId) {
                    $canEdit = true;
                } else {
                    $canEdit = false;
                }
            } else {
                $canEdit = false;
            }

            $teacherName = $teacher->getTeacherNameFromTeacherId($examTeacherId);
            $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($examTeacherId);
            if ($teacherHasImage > 0) {
                $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($examTeacherId);
                $teacherAbb = "";
            } else {
                $teacherAbb = $teacher->getTeacherAbbFromTeacherId($examTeacherId);
                $teacherImageLink = "";
            }

            $examMaxScore = $exam->getMaxScoreFromExamId($examId);
            $examPassingScore = $exam->getPassingScoreFromExamId($examId);
            $examResultsUploaded = $exam->getExamResultsUploadedFromExamId($examId);
            $examAverageScore = $this->getAverageScoreFromExamId($examId);
            $examHighestScore = $this->getHighestScoreFromExamId($examId);
            $examLowestScore = $this->getLowestScoreFromExamId($examId);

            $solutionPaperLink = $exam->getSolutionPaperLinkFromExamId($examId);
            $questionPaperLink = $exam->getQuestionPaperLinkFromExamId($examId);

            /*$examDate = $exam->getExamStartTimeFromExamId($examId);
            $examDate = new DateTime($examDate);
            $examDate = $examDate->format('jS F l');*/

            $student = new student();
            $examCoach = new examCoach();
            $general = new general();

            $subjectId = $exam->getSubjectIdFromExamId($examId);

            $isDeleted = 0;
            $queryListOfExamResultStudents = "SELECT exam_result_id, student_id, result_uploaded, rank,
            obtained_score, teacher_has_commented, teacher_comment_title, student_paper_link_attached, student_paper_link,
            teacher_comment FROM exam_results where exam_id = $examId and school_id = $schoolId and is_deleted = $isDeleted 
            order by rank asc;";
            $resultListOfExamResultStudents = mysqli_query($this->con, $queryListOfExamResultStudents);
            $responseListOfExamResultStudents = array();
            while ($row = mysqli_fetch_array($resultListOfExamResultStudents)) {
                $examResultId = $row['exam_result_id'];
                $studentId = $row['student_id'];
                $resultUploaded = $row['result_uploaded'];
                $rank = $row['rank'];
                $obtainedScore = $row['obtained_score'];
                $teacherHasCommented = $row['teacher_has_commented'];
                $teacherCommentTitle = $row['teacher_comment_title'];
                $teacherComment = $row['teacher_comment'];
                $studentPaperLinkAttached = $row['student_paper_link_attached'];
                $studentPaperLink = $row['student_paper_link'];

                $rollNumber = $student->getStudentRollNumberFromStudentId($studentId);

                $studentFirstName = $student->getStudentFirstNameFromStudentId($studentId);
                $studentLastName = $student->getStudentLastNameFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = "";
                } else {
                    $studentImageLink = "";
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                }

                if ($resultUploaded > 0) {
                    $rank = getOrdinalSuffix($rank);
                }

                $evaluateStudentId = $examCoach->getEvaluateStudentIdFromStudentIdAndSubjectId($studentId, $subjectId);

                $studentEvaluation = $examCoach->getStudentLevelFromEvaluateStudentId($evaluateStudentId);
                $studentEvaluationWords = $examCoach->getStudentLevelInWordsFromStudentLevel($studentEvaluation);

                $studentExpectedAverage = $examCoach->getStudentAverageFromStudentIdAndSubjectId($studentId, $subjectId);

                array_push($responseListOfExamResultStudents, array(
                    '1' => $examResultId,
                    '2' => $rollNumber,
                    '3' => $resultUploaded,
                    '4' => $studentHasImage,
                    '5' => $studentImageLink,
                    '6' => $studentAbb,
                    '7' => $studentFirstName,
                    '8' => $studentUserSubAccountType,
                    '9' => $rank,
                    'a' => $obtainedScore,
                    'b' => $teacherHasCommented,
                    'c' => $teacherComment,
                    'd' => $teacherCommentTitle,
                    'e' => $studentPaperLinkAttached,
                    'f' => $studentPaperLink,

                    'g' => $studentExpectedAverage,
                    'h' => $studentEvaluationWords,
                    'i' => $studentLastName
                ));
            }

            if ($canEdit) {
                $canEdit = 1;
            } else {
                $canEdit = 0;
            }

            if ($examResultsUploaded > 0) {
                $key = 'a';
                $responseListOfExamResultStudents = $general->valSortDes($responseListOfExamResultStudents, $key);
            } else {
                $key = '2';
                $responseListOfExamResultStudents = $general->valSortAsc($responseListOfExamResultStudents, $key);
            }

            if (isset($responseListOfExamResultStudents)) {
                $json = array('0' => $responseListOfExamResultStudents,
                    '1' => $canEdit,
                    '2' => $examMaxScore,
                    '3' => $examPassingScore,
                    '4' => $examAverageScore,
                    '5' => $examResultsUploaded,

                    '6' => $examHighestScore,
                    '7' => $examLowestScore,

                    '8' => $teacherName,
                    '9' => $teacherHasImage,
                    'a' => $teacherImageLink,
                    'b' => $teacherAbb,

                    'c' => $solutionPaperLink,
                    'd' => $questionPaperLink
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

    public function listOfStudentsOfMainExamResult($examMainId, $schoolId,
                                                   $userAccountId, $userSubAccountType)
    {
        try {
            $user = new user();
            $exam = new exam();
            $teacher = new teacher();
            $classTeacher = new classTeacher();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            $examSchoolDivId = $exam->getSchoolDivIdFromExamMainId($examMainId);
            $currentClassTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($examSchoolDivId);

            if (strcasecmp($userAccountType, 'schooladmin') == 0) {
                $canEdit = true;
            } else if (strcasecmp($userAccountType, 'teacher') == 0) {
                if ($classTeacher->checkTeacherIsClassTeacher($userAccountId) > 0) {
                    $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromTeacherId($userAccountId);
                    if ($classTeacherId == $currentClassTeacherId) {
                        $canEdit = true;
                    } else {
                        $canEdit = false;
                    }
                } else {
                    $canEdit = false;
                }
            } else {
                $canEdit = false;
            }

            $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($currentClassTeacherId);
            $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
            $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
            if ($teacherHasImage > 0) {
                $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                $teacherAbb = "";
            } else {
                $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                $teacherImageLink = "";
            }

            $examPassingScore = $exam->getPassingScoreFromExamMainId($examMainId);
            $examResultsUploaded = $exam->getExamResultsUploadedFromExamMainId($examMainId);
            $examAverageScore = $this->getAveragePercentageFromExamMainId($examMainId);
            $examHighestScore = $this->getHighestScoreFromExamMainId($examMainId);
            $examLowestScore = $this->getLowestScoreFromExamMainId($examMainId);

            $student = new student();
            $examCoach = new examCoach();

            $isDeleted = 0;
            $queryListOfExamMainResultStudents = "SELECT exam_main_result_id, student_id, results_uploaded,
            rank, overall, teacher_has_commented, teachers_comment_title,teachers_comment_description
            FROM exam_main_results where exam_main_id = $examMainId and school_id = $schoolId 
            and is_deleted = $isDeleted order by date_created asc;";
            $resultListOfExamMainResultStudents = mysqli_query($this->con, $queryListOfExamMainResultStudents);
            $responseListOfExamMainResultStudents = array();
            while ($row = mysqli_fetch_array($resultListOfExamMainResultStudents)) {
                $examMainResultId = $row['exam_main_result_id'];
                $studentId = $row['student_id'];
                $resultsUploaded = $row['results_uploaded'];
                $rank = $row['rank'];
                $overall = $row['overall'];
                $teacherHasCommented = $row['teacher_has_commented'];
                $teachersCommentTitle = $row['teachers_comment_title'];
                $teachersCommentDescription = $row['teachers_comment_description'];

                $rollNumber = $student->getStudentRollNumberFromStudentId($studentId);

                $studentFirstName = $student->getStudentFirstNameFromStudentId($studentId);
                $studentLastName = $student->getStudentLastNameFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = "";
                } else {
                    $studentImageLink = "";
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                }

                $studentExpectedAverage = $examCoach->getOverallStudentLevelFromStudentId($studentId);

                $studentEvaluation = $examCoach->calculateStudentLevelFromStudentAverage($studentExpectedAverage);
                $studentEvaluationWords = $examCoach->getStudentLevelInWordsFromStudentLevel($studentEvaluation);

                if ($resultsUploaded > 0) {
                    $rank = getOrdinalSuffix($rank);
                }

                array_push($responseListOfExamMainResultStudents, array(
                    '1' => $examMainResultId,
                    '2' => $rollNumber,
                    '3' => $resultsUploaded,
                    '4' => $studentHasImage,
                    '5' => $studentImageLink,
                    '6' => $studentAbb,
                    '7' => $studentFirstName,
                    '8' => $studentUserSubAccountType,
                    '9' => $rank,
                    'a' => $overall,
                    'b' => $teacherHasCommented,
                    'c' => $teachersCommentTitle,
                    'd' => $teachersCommentDescription,

                    'e' => $studentExpectedAverage,
                    'f' => $studentEvaluationWords,
                    'g' => $studentLastName
                ));
            }

            if ($canEdit) {
                $canEdit = 1;
            } else {
                $canEdit = 0;
            }

            if (isset($responseListOfExamMainResultStudents)) {
                $json = array('0' => $responseListOfExamMainResultStudents,
                    '1' => $canEdit,
                    '2' => $examPassingScore,
                    '3' => $examAverageScore,
                    '4' => $examResultsUploaded, // $examResultsUploaded
                    '5' => $examHighestScore,
                    '6' => $examLowestScore,

                    '7' => $teacherName,
                    '8' => $teacherHasImage,
                    '9' => $teacherImageLink,
                    'a' => $teacherAbb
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

    public function schoolDownloadListOfExamResult($schoolId)
    {
        try {
            /* TODO */
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function schoolDownloadListOfMainExamResult($schoolId)
    {
        try {
            /* TODO */
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function studentDownloadListOfExamResult($id, $schoolId)
    {
        try {
            /* TODO */
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function studentDownloadListOfMainExamResult($id, $schoolId)
    {
        try {
            /* TODO */
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function uploadTemplateStudentListOfExamResult($id, $schoolId)
    {
        try {
            /* TODO */
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function uploadTemplateStudentListOfMainExamResult($id, $schoolId)
    {
        try {
            /* TODO */
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function downloadTemplateStudentListOfExamResult($id, $schoolId)
    {
        try {
            /* TODO */
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function downloadTemplateStudentListOfMainExamResult($id, $schoolId)
    {
        try {
            /* TODO */
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setRankFromExamResultId($rank, $examResultId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE exam_results SET rank = ?, date_modified = ? 
            WHERE exam_results.exam_result_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $rank, $dateModified, $examResultId);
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

    private function setOverallFromExamMainResultId($overall, $examMainResultId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE exam_main_results SET overall = ?, date_modified = ? 
            WHERE exam_main_results.exam_main_result_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("dsi", $overall, $dateModified, $examMainResultId);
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

    private function setRankFromExamMainResultId($rank, $examMainResultId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE exam_main_results SET rank = ?, date_modified = ? 
            WHERE exam_main_results.exam_main_result_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $rank, $dateModified, $examMainResultId);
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

    public function getObtainedScoreFromExamResultId($examResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT obtained_score FROM exam_results WHERE exam_result_id = ?;");
            $stmt->bind_param("i", $examResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($obtainedScore);
                $stmt->fetch();
                $stmt->close();
                return $obtainedScore;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getExamResultIdFromStudentIdAndExamId($studentId, $examId)
    {
        try {
            $stmt = $this->con->prepare("SELECT exam_result_id FROM exam_results WHERE student_id = ? AND exam_id = ?;");
            $stmt->bind_param("ii", $studentId, $examId);
            if ($stmt->execute()) {
                $stmt->bind_result($examResultId);
                $stmt->fetch();
                $stmt->close();
                return $examResultId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getResultUploadedFromExamResultId($examResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT result_uploaded FROM exam_results WHERE exam_result_id = ?;");
            $stmt->bind_param("i", $examResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($resultUploaded);
                $stmt->fetch();
                $stmt->close();
                return $resultUploaded;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfStudentExistsInExamResultFromStudentIdAndExamId($studentId, $examId)
    {
        try {
            $stmt = $this->con->prepare("SELECT exam_result_id FROM exam_results WHERE student_id = ? AND exam_id = ?;");
            $stmt->bind_param("ii", $studentId, $examId);
            if($stmt->execute()){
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
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfStudentExistsNonDeletedInExamMainResultFromStudentIdAndExamMainId($studentId, $examMainId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT exam_main_result_id FROM exam_main_results 
            WHERE student_id = ? AND exam_main_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $studentId, $examMainId, $isDeleted);
            if($stmt->execute()){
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
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfStudentsFromExamMainId($examMainId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT exam_main_id FROM exam_main_results 
            WHERE exam_main_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $examMainId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfStudents;
            } else {
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    private function getNumberOfStudentsFromExamId($examId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT exam_id FROM exam_results WHERE exam_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $examId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfStudents;
            } else {
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfCheckedFromExamId($examId)
    {
        try {
            $isDeleted = 0;
            $resultsUploaded = 1;
            $stmt = $this->con->prepare("SELECT exam_id FROM exam_results WHERE exam_id = ? AND is_deleted = ?
            AND result_uploaded = ?;");
            $stmt->bind_param("iii", $examId, $isDeleted, $resultsUploaded);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfChecked = $stmt->num_rows;
                $stmt->close();
                return $numberOfChecked;
            } else {
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfCommentedFromExamId($examId)
    {
        try {
            $isDeleted = 0;
            $teacherHasCommented = 1;
            $stmt = $this->con->prepare("SELECT exam_id FROM exam_results WHERE exam_id = ? AND is_deleted = ?
            AND teacher_has_commented = ?;");
            $stmt->bind_param("iii", $examId, $isDeleted, $teacherHasCommented);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfCommented = $stmt->num_rows;
                $stmt->close();
                return $numberOfCommented;
            } else {
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfTeacherHasCommentedOnAllStudentResultsFromExamMainId($examMainId)
    {
        try {
            $isDeleted = 0;
            $queryListOfExamMainResultStudents = "SELECT teacher_has_commented FROM exam_main_results where exam_main_id = $examMainId and
            is_deleted = $isDeleted order by date_modified asc;";
            $resultListOfExamMainResultStudents = mysqli_query($this->con, $queryListOfExamMainResultStudents);
            $iterator = 0;
            while ($row = mysqli_fetch_array($resultListOfExamMainResultStudents)) {
                $teacherHasCommented = $row['teacher_has_commented'];
                if ($teacherHasCommented > 0) {
                    /* Do nothing */
                } else {
                    $iterator++;
                }
            }

            if ($iterator > 0) {
                return false;
            } else {
                return true;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfTeacherHasCommentedOnAllStudentResultsFromExamId($examId)
    {
        try {
            $isDeleted = 0;
            $queryListOfExamResultStudents = "SELECT teacher_has_commented FROM exam_results where exam_id = $examId and
            is_deleted = $isDeleted order by date_modified asc;";
            $resultListOfExamResultStudents = mysqli_query($this->con, $queryListOfExamResultStudents);
            $iterator = 0;
            while ($row = mysqli_fetch_array($resultListOfExamResultStudents)) {
                $teacherHasCommented = $row['teacher_has_commented'];
                if ($teacherHasCommented > 0) {
                    /* Do nothing */
                } else {
                    $iterator++;
                }
            }

            if ($iterator > 0) {
                return false;
            } else {
                return true;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfAllResultsAreUploadedFromExamId($examId)
    {
        try {
            $isDeleted = 0;
            $queryListOfExamResultStudents = "SELECT result_uploaded FROM exam_results where exam_id = $examId and
            is_deleted = $isDeleted order by date_modified asc;";
            $resultListOfExamResultStudents = mysqli_query($this->con, $queryListOfExamResultStudents);
            $iterator = 0;
            while ($row = mysqli_fetch_array($resultListOfExamResultStudents)) {
                $resultUploaded = $row['result_uploaded'];
                if ($resultUploaded > 0) {
                    /* Do nothing */
                } else {
                    $iterator++;
                }
            }

            if ($iterator > 0) {
                return false;
            } else {
                return true;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfAllResultsAreUploadedFromExamMainId($examMainId)
    {
        try {
            $isDeleted = 0;
            $queryListOfExamMainResultStudents = "SELECT results_uploaded FROM exam_main_results where exam_main_id = $examMainId and
            is_deleted = $isDeleted order by date_modified asc;";
            $resultListOfExamMainResultStudents = mysqli_query($this->con, $queryListOfExamMainResultStudents);
            $iterator = 0;
            while ($row = mysqli_fetch_array($resultListOfExamMainResultStudents)) {
                $resultsUploaded = $row['results_uploaded'];
                if ($resultsUploaded > 0) {
                    /* Do nothing */
                } else {
                    $iterator++;
                }
            }

            if ($iterator > 0) {
                return false;
            } else {
                return true;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getAverageScoreFromExamId($examId)
    {
        try {
            $isDeleted = 0;
            $queryListOfExamResultStudents = "SELECT result_uploaded, obtained_score FROM exam_results where exam_id = $examId and
            is_deleted = $isDeleted order by date_modified asc;";
            $resultListOfExamResultStudents = mysqli_query($this->con, $queryListOfExamResultStudents);
            $iterator = 0;
            $total = 0;
            while ($row = mysqli_fetch_array($resultListOfExamResultStudents)) {
                $resultUploaded = $row['result_uploaded'];
                if ($resultUploaded > 0) {
                    $obtainedScore = $row['obtained_score'];
                    $total = $obtainedScore + $total;
                }
                $iterator++;
            }

            if ($iterator > 0) {
                $average = round($total / $iterator);
                return $average;
            } else {
                return true;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getAverageScoreFromExamPracticeId($examPracticeId)
    {
        try {
            $isDeleted = 0;
            $queryListOfExamResultStudents = "SELECT result_uploaded, marks_scored FROM exam_practice_results 
            where exam_practice_id = $examPracticeId and
            is_deleted = $isDeleted order by date_modified asc;";
            $resultListOfExamResultStudents = mysqli_query($this->con, $queryListOfExamResultStudents);
            $iterator = 0;
            $total = 0;
            while ($row = mysqli_fetch_array($resultListOfExamResultStudents)) {
                $resultUploaded = $row['result_uploaded'];
                if ($resultUploaded > 0) {
                    $marksScored = $row['marks_scored'];
                    $total = $marksScored + $total;
                }
                $iterator++;
            }

            if ($iterator > 0) {
                $average = round($total / $iterator);
                return $average;
            } else {
                return true;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getAveragePercentageFromExamMainId($examMainId)
    {
        try {
            $isDeleted = 0;
            $queryListOfExamResultStudents = "SELECT results_uploaded, overall FROM exam_main_results where exam_main_id = $examMainId and
            is_deleted = $isDeleted order by date_modified asc;";
            $resultListOfExamResultStudents = mysqli_query($this->con, $queryListOfExamResultStudents);
            $iterator = 0;
            $total = 0;
            while ($row = mysqli_fetch_array($resultListOfExamResultStudents)) {
                $resultsUploaded = $row['results_uploaded'];
                if ($resultsUploaded > 0) {
                    $overall = $row['overall'];
                    $total = $overall + $total;
                }
                $iterator++;
            }

            if ($iterator > 0) {
                $average = round($total / $iterator, 2);
                return $average;
            } else {
                return true;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getRankFromExamMainResultId($examMainResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT rank FROM exam_main_results WHERE exam_main_result_id = ?;");
            $stmt->bind_param("i", $examMainResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($rank);
                $stmt->fetch();
                $stmt->close();
                return $rank;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getOverallFromExamMainResultId($examMainResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT overall FROM exam_main_results WHERE exam_main_result_id = ?;");
            $stmt->bind_param("i", $examMainResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($overall);
                $stmt->fetch();
                $stmt->close();
                return $overall;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStudentPaperLinkFromExamResultId($examResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_paper_link FROM exam_results WHERE exam_result_id = ?;");
            $stmt->bind_param("i", $examResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($studentPaperLink);
                $stmt->fetch();
                $stmt->close();
                return $studentPaperLink;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function notifyOfExamResult($examId, $schoolId, $justNotify)
    {
        if ($this->checkIfAllResultsAreUploadedFromExamId($examId)) {
            try {
                $student = new student();
                $subject = new subject();
                $teacher = new teacher();
                $exam = new exam();
                $user = new user();
                $achievement = new achievement();

                $typeId = "exam_result_notification";
                $examTitle = $exam->getTitleFromExamId($examId);
                $contentTitle = "Exam result for - " . $examTitle;
                $examHasImage = $exam->getExamHasImageFromExamId($examId);
                $examImageLink = $exam->getExamImageLinkFromExamId($examId);
                $examStartTime = $exam->getExamStartTimeFromExamId($examId);
                $examStartTime = new DateTime($examStartTime);
                $examConductedOn = $examStartTime->format("g:i a, jS M j, Y");

                $examPassingScore = $exam->getPassingScoreFromExamId($examId);
                $examMaxScore = $exam->getMaxScoreFromExamId($examId);
                $examAverageScore = $this->getAverageScoreFromExamId($examId);
                $examQuestionPaperLinkAttached = $exam->getQuestionPaperLinkFromExamId($examId);
                if (strcasecmp($examQuestionPaperLinkAttached, '') == 0) {
                    $examQuestionPaperLinkAttached = "Is not attached yet";
                }

                $examSolutionPaperLinkAttached = $exam->getSolutionPaperLinkFromExamId($examId);
                if (strcasecmp($examSolutionPaperLinkAttached, '') == 0) {
                    $examSolutionPaperLinkAttached = "Is not attached yet";
                }

                $isMainExam = $exam->getIsExamMainFromExamId($examId);
                if ($isMainExam > 0) {
                    $examMainId = $exam->getExamMainIdFromExamId($examId);
                    $examMainTitle = $exam->getTitleFromExamMainId($examMainId);
                } else {
                    $examMainTitle = "";
                }
                $subjectId = $exam->getSubjectIdFromExamId($examId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $numberOfStudents = $this->getNumberOfStudentsFromExamId($examId);

                if (!$justNotify) {
                    $examAbb = $exam->getExamAbbFromExamId($examId);
                    $awardAchievements = $exam->getAwardAchievementsFromExamId($examId);
                    $firstPoints = $exam->getFirstPointsFromExamId($examId);
                    $secondPoints = $exam->getSecondPointsFromExamId($examId);
                    $thirdPoints = $exam->getThirdPointsFromExamId($examId);
                } else {
                    $examAbb = "";
                    $awardAchievements = 0;
                    $firstPoints = 0;
                    $secondPoints = 0;
                    $thirdPoints = 0;
                }

                $isDeleted = 0;
                $queryListOfExamResultStudents = "SELECT teacher_id, obtained_score, teacher_has_commented, teacher_comment_title, 
                student_id, rank ,student_paper_link_attached, student_paper_link FROM exam_results where exam_id = $examId and
                school_id = $schoolId and is_deleted = $isDeleted order by rank asc;";
                $resultListOfExamResultStudents = mysqli_query($this->con, $queryListOfExamResultStudents);
                while ($row = mysqli_fetch_array($resultListOfExamResultStudents)) {
                    $teacherId = $row['teacher_id'];
                    $obtainedScore = $row['obtained_score'];
                    $teacherHasCommented = $row['teacher_has_commented'];
                    $teachersCommentTitle = $row['teacher_comment_title'];
                    $studentId = $row['student_id'];
                    $rank = $row['rank'];
                    $studentPaperLinkAttached = $row['student_paper_link_attached'];
                    $studentPaperLink = $row['student_paper_link'];

                    if ($awardAchievements > 0) {
                        if ($rank == 1) {
                            $title = "1st rank in ".$examTitle." exam";
                            $description = "";
                            $points = $firstPoints;
                            $achievementHasImage = $examHasImage;
                            $achievementImageLink = $examImageLink;
                            $achievementAbb = $examAbb;
                            $achievementHasTitleImage = 1;

                            $achievementTitleImageLink = "https://drive.google.com/uc?id=1TduCtVN6WB1jGTNa-ShKkzt3Q1y4qDpI";
                            
                            $achievement->createAchievementAndAward($title, $description, $points, $achievementImageLink,
                                $achievementHasImage, $achievementAbb, $studentId,
                                $achievementHasTitleImage, $achievementTitleImageLink, $schoolId);
                        } else if ($rank == 2) {
                            $title = "2nd rank in ".$examTitle." exam";
                            $description = "";
                            $points = $secondPoints;
                            $achievementHasImage = $examHasImage;
                            $achievementImageLink = $examImageLink;
                            $achievementAbb = $examAbb;
                            $achievementHasTitleImage = 1;
                            
                            $achievementTitleImageLink = "https://drive.google.com/uc?id=1tv3Yc6OhPoXfDdLgkbM8uMsMyWb5C6C1";

                            $achievement->createAchievementAndAward($title, $description, $points, $achievementImageLink,
                                $achievementHasImage, $achievementAbb, $studentId,
                                $achievementHasTitleImage, $achievementTitleImageLink, $schoolId);
                        } else if ($rank == 3) {
                            $title = "3rd rank in ".$examTitle." exam";
                            $description = "";
                            $points = $thirdPoints;
                            $achievementHasImage = $examHasImage;
                            $achievementImageLink = $examImageLink;
                            $achievementAbb = $examAbb;
                            $achievementHasTitleImage = 1;
                            
                            $achievementTitleImageLink = "https://drive.google.com/uc?id=1cdoEugaWdB-QdcyFS7X9m4DVHpdRCY_i";

                            $achievement->createAchievementAndAward($title, $description, $points, $achievementImageLink,
                                $achievementHasImage, $achievementAbb, $studentId,
                                $achievementHasTitleImage, $achievementTitleImageLink, $schoolId);
                        }
                    }

                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                    $studentUserSubAccountType = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentName = $student->getStudentNameFromStudentId($studentId);
                    $rank = $user->ordinal($rank);

                    if ($teacherHasCommented > 0) {
                        /* Do nothing */
                    } else {
                        $teachersCommentTitle = $teacherName . " is yet to comment";
                    }

                    if ($studentPaperLinkAttached > 0) {
                        /* Do nothing */
                    } else {
                        $studentPaperLink = "Is not attached yet";
                    }

                    $this->sendStudentAndGuardiansExamResultNotification($typeId, $schoolId, $contentTitle, $examConductedOn, $subjectTitle,
                        $examPassingScore, $examMaxScore, $examAverageScore, $examQuestionPaperLinkAttached,
                        $examSolutionPaperLinkAttached, $isMainExam, $examMainTitle, $examHasImage, $examImageLink,
                        $studentName, $rank, $numberOfStudents, $obtainedScore, $teachersCommentTitle, $studentPaperLink,
                        $studentUserPrimeId, $studentId, $studentUserSubAccountType);
                }
                return true;
            } catch (Exception $e) {
                echo 'Caught exception: ', $e->getMessage(), "\n";
                return false;
            }
        } else {
            return false;
        }
    }

    public function notifyOfMainExamResult($examMainId, $schoolId, $justNotify)
    {
        $classTeacher = new classTeacher();
        $teacher = new teacher();
        $student = new student();
        $exam = new exam();
        $user = new user();
        $achievement = new achievement();

        $typeId = "main_exam_result_notification";

        $examMainTitle = $exam->getTitleFromExamMainId($examMainId);
        $contentTitle = "Main Exam result for - " . $examMainTitle;
        $examMainHasImage = $exam->getExamMainHasImageFromExamMainId($examMainId);
        $examMainImageLink = $exam->getExamMainImageLinkFromExamMainId($examMainId);
        $examStartTime = $exam->getExamStartDateFromExamMainId($examMainId);
        $examStartTime = new DateTime($examStartTime);
        $examConductedOn = $examStartTime->format('g:i a, jS M j, Y');

        $numberOfStudents = $this->getNumberOfStudentsFromExamMainId($examMainId);
        $averagePercentage = $this->getAveragePercentageFromExamMainId($examMainId);

        if (!$justNotify) {
            $examMainAbb = $exam->getExamMainAbbFromExamMainId($examMainId);
            $awardAchievements = $exam->getAwardAchievementsFromExamMainId($examMainId);
            $firstPoints = $exam->getFirstPointsFromExamMainId($examMainId);
            $secondPoints = $exam->getSecondPointsFromExamMainId($examMainId);
            $thirdPoints = $exam->getThirdPointsFromExamMainId($examMainId);
        } else {
            $examMainAbb = "";
            $awardAchievements = 0;
            $firstPoints = 0;
            $secondPoints = 0;
            $thirdPoints = 0;
        }

        if ($this->checkIfAllResultsAreUploadedFromExamMainId($examMainId)) {
            try {
                $isDeleted = 0;
                $queryListOfExamMainResultStudents = "SELECT student_id, class_teacher_id, rank, overall, teacher_has_commented, teachers_comment_title  
                FROM exam_main_results where exam_main_id = $examMainId and
                school_id = $schoolId and is_deleted = $isDeleted order by rank asc;";
                $resultListOfExamMainResultStudents = mysqli_query($this->con, $queryListOfExamMainResultStudents);
                while ($row = mysqli_fetch_array($resultListOfExamMainResultStudents)) {
                    $studentId = $row['student_id'];
                    $classTeacherId = $row['class_teacher_id'];
                    $rank = $row['rank'];
                    $overall = $row['overall'];
                    $teacherHasCommented = $row['teacher_has_commented'];
                    $teachersCommentTitle = $row['teachers_comment_title'];

                    if ($awardAchievements > 0) {
                        if ($rank == 1) {
                            $title = "1st rank in ".$examMainTitle." exam";
                            $description = "";
                            $points = $firstPoints;
                            $achievementHasImage = $examMainHasImage;
                            $achievementImageLink = $examMainImageLink;
                            $achievementAbb = $examMainAbb;
                            $achievementHasTitleImage = 1;

                            $achievementTitleImageLink = "https://drive.google.com/uc?id=1TduCtVN6WB1jGTNa-ShKkzt3Q1y4qDpI";

                            $achievement->createAchievementAndAward($title, $description, $points, $achievementImageLink,
                                $achievementHasImage, $achievementAbb, $studentId,
                                $achievementHasTitleImage, $achievementTitleImageLink, $schoolId);
                        } else if ($rank == 2) {
                            $title = "2nd rank in ".$examMainTitle." exam";
                            $description = "";
                            $points = $secondPoints;
                            $achievementHasImage = $examMainHasImage;
                            $achievementImageLink = $examMainImageLink;
                            $achievementAbb = $examMainAbb;
                            $achievementHasTitleImage = 1;

                            $achievementTitleImageLink = "https://drive.google.com/uc?id=1tv3Yc6OhPoXfDdLgkbM8uMsMyWb5C6C1";

                            $achievement->createAchievementAndAward($title, $description, $points, $achievementImageLink,
                                $achievementHasImage, $achievementAbb, $studentId,
                                $achievementHasTitleImage, $achievementTitleImageLink, $schoolId);
                        } else if ($rank == 3) {
                            $title = "3rd rank in ".$examMainTitle." exam";
                            $description = "";
                            $points = $thirdPoints;
                            $achievementHasImage = $examMainHasImage;
                            $achievementImageLink = $examMainImageLink;
                            $achievementAbb = $examMainAbb;
                            $achievementHasTitleImage = 1;

                            $achievementTitleImageLink = "https://drive.google.com/uc?id=1cdoEugaWdB-QdcyFS7X9m4DVHpdRCY_i";

                            $achievement->createAchievementAndAward($title, $description, $points, $achievementImageLink,
                                $achievementHasImage, $achievementAbb, $studentId,
                                $achievementHasTitleImage, $achievementTitleImageLink, $schoolId);
                        }
                    }

                    $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                    $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
                    $studentUserSubAccountType = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentName = $student->getStudentNameFromStudentId($studentId);
                    $rank = $user->ordinal($rank);

                    if ($teacherHasCommented > 0) {
                        /* Do nothing */
                    } else {
                        $teachersCommentTitle = $teacherName . " is yet to comment";
                    }

                    $this->sendStudentAndGuardiansMainExamResultNotification($typeId, $schoolId, $contentTitle, $examConductedOn,
                        $examMainHasImage, $examMainImageLink, $averagePercentage,
                        $studentName, $rank, $numberOfStudents, $overall, $teachersCommentTitle,
                        $studentUserPrimeId, $studentId, $studentUserSubAccountType);
                }
                return false;
            } catch (Exception $e) {
                echo 'Caught exception: ', $e->getMessage(), "\n";
                return false;
            }
        } else {
            return false;
        }
    }

    private function notifyTeacherOfStudentDecreaseInEvaluation($autoSet, $teacherId, $studentId,
                                                                $currentStudentLevel, $newStudentLevel, $subjectTitle)
    {
        $teacher = new teacher();
        $student = new student();
        $typeId = "student_evaluation_changes";

        $studentName = $student->getStudentNameFromStudentId($studentId);
        $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
        $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);

        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

        $contentTitle = "Evaluation decline for " . $studentName;

        if ($autoSet > 0) {
            $contentText = "Due to decline in performance in recent exam, "
                . $studentName . "'s evaluation has changed from " . $currentStudentLevel . " to "
                . $newStudentLevel . " for the subject " . $subjectTitle;
        } else {
            /* Manually set */
            $contentText = "Due to decline in performance in recent exam, We advice you change "
                . $studentName . "'s evaluation from " . $currentStudentLevel . " to "
                . $newStudentLevel . " for the subject " . $subjectTitle;
        }

        $this->sendTeacherStudentEvaluationChangeNotification($typeId, $contentTitle, $contentText, $studentHasImage, $studentImageLink,
            $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
    }

    private function notifyTeacherOfStudentIncreaseInEvaluation($autoSet, $teacherId, $studentId,
                                                                $currentStudentLevel, $newStudentLevel, $subjectTitle)
    {
        $teacher = new teacher();
        $student = new student();
        $typeId = "student_evaluation_changes";

        $studentName = $student->getStudentNameFromStudentId($studentId);
        $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
        $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);

        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

        $contentTitle = "Evaluation improvement for " . $studentName;

        if ($autoSet > 0) {
            $contentText = "Due to improvement in performance in recent exam, "
                . $studentName . "'s evaluation has changed from " . $currentStudentLevel . " to "
                . $newStudentLevel . " for the subject " . $subjectTitle;
        } else {
            /* Manually set */
            $contentText = "Due to improvement in performance in recent exam, We advice you change "
                . $studentName . "'s evaluation from " . $currentStudentLevel . " to "
                . $newStudentLevel . " for the subject " . $subjectTitle;
        }

        $this->sendTeacherStudentEvaluationChangeNotification($typeId, $contentTitle, $contentText, $studentHasImage, $studentImageLink,
            $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
    }

    private function notifyStudentAndParentOfExamResultChanges($schoolId, $examId, $rank, $numberOfStudents, $examTitle, $examStartTime,
                                                               $questionPaperLink, $solutionPaperLink, $studentPaperLinkAttached,
                                                               $studentPaperLink, $obtainedScore, $teacherHasCommented, $teacherCommentTitle,
                                                               $teacherId, $studentId)
    {
        try {
            $student = new student();
            $subject = new subject();
            $teacher = new teacher();
            $exam = new exam();
            $user = new user();
            $typeId = "exam_result_notification";
            $contentTitle = "Changes in exam result for - " . $examTitle;
            $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
            $examHasImage = $exam->getExamHasImageFromExamId($examId);
            $examImageLink = $exam->getExamImageLinkFromExamId($examId);
            $examStartTime = new DateTime($examStartTime);
            $examConductedOn = $examStartTime->format('g i a, jS M j, Y');

            $examPassingScore = $exam->getPassingScoreFromExamId($examId);
            $examMaxScore = $exam->getMaxScoreFromExamId($examId);
            $examAverageScore = $this->getAverageScoreFromExamId($examId);

            if (strcasecmp($questionPaperLink, '') == 0) {
                $questionPaperLink = "Is not attached yet";
            }

            if (strcasecmp($solutionPaperLink, '') == 0) {
                $solutionPaperLink = "Is not attached yet";
            }

            if ($teacherHasCommented > 0) {
                /* Do nothing */
            } else {
                $teacherCommentTitle = $teacherName . " is yet to comment";
            }

            if ($studentPaperLinkAttached > 0) {
                /* Do nothing */
            } else {
                $studentPaperLink = "Is not attached yet";
            }

            $isMainExam = $exam->getIsExamMainFromExamId($examId);
            if ($isMainExam > 0) {
                $examMainId = $exam->getExamMainIdFromExamId($examId);
                $examMainTitle = $exam->getTitleFromExamMainId($examMainId);
            } else {
                $examMainTitle = "";
            }
            $subjectId = $exam->getSubjectIdFromExamId($examId);
            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

            $rank = $user->ordinal($rank);
            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserSubAccountType = $student->getStudentImageLinkFromStudentId($studentId);
            $studentName = $student->getStudentNameFromStudentId($studentId);

            $this->sendStudentAndGuardiansExamResultNotification($typeId, $schoolId, $contentTitle, $examConductedOn, $subjectTitle,
                $examPassingScore, $examMaxScore, $examAverageScore, $questionPaperLink,
                $solutionPaperLink, $isMainExam, $examMainTitle,
                $examHasImage, $examImageLink,
                $studentName, $rank, $numberOfStudents, $obtainedScore, $teacherCommentTitle, $studentPaperLink,
                $studentUserPrimeId, $studentId, $studentUserSubAccountType);
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyStudentAndParentOfTeacherCommentOnExamMainChanges($examMainResultId, $examMainId, $examMainTitle, $examStartTime,
                                                                             $teachersCommentTitle, $studentId, $teacherId)
    {
        try {
            $teacher = new teacher();
            $student = new student();
            $exam = new exam();
            $user = new user();

            $typeId = "main_exam_result_notification";

            $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
            $contentTitle = "Class teacher " . $teacherName . " has made new comments on your performance for main exam - " . $examMainTitle;
            $examMainHasImage = $exam->getExamMainHasImageFromExamMainId($examMainId);
            $examMainImageLink = $exam->getExamMainImageLinkFromExamMainId($examMainId);
            $examStartTime = new DateTime($examStartTime);
            $examConductedOn = $examStartTime->format('g i a, jS M j, Y');


            $numberOfStudents = $this->getNumberOfStudentsFromExamMainId($examMainId);
            $averagePercentage = $this->getAveragePercentageFromExamMainId($examMainId);
            $rank = $this->getRankFromExamMainResultId($examMainResultId);
            $rank = $user->ordinal($rank);

            $overall = $this->getOverallFromExamMainResultId($examMainResultId);

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserSubAccountType = $student->getStudentImageLinkFromStudentId($studentId);
            $studentName = $student->getStudentNameFromStudentId($studentId);

            $schoolId = $user->getSchoolIdFromUserPrimeId($studentUserPrimeId);

            if (strcasecmp($teachersCommentTitle, '') == 0) {
                $teachersCommentTitle = $teacherName . " is yet to comment";
            }

            $this->sendStudentAndGuardiansMainExamResultNotification($typeId, $schoolId, $contentTitle, $examConductedOn,
                $examMainHasImage, $examMainImageLink, $averagePercentage,
                $studentName, $rank, $numberOfStudents, $overall, $teachersCommentTitle,
                $studentUserPrimeId, $studentId, $studentUserSubAccountType);
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyStudentAndParentOfTeacherCommentOnExamMain($examMainResultId, $examMainId, $examMainTitle, $examStartTime,
                                                                      $teachersCommentTitle, $studentId, $teacherId)
    {
        try {
            $teacher = new teacher();
            $student = new student();
            $exam = new exam();
            $user = new user();

            $typeId = "main_exam_result_notification";

            $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
            $contentTitle = "Class teacher " . $teacherName . " has commented on your performance for main exam - " . $examMainTitle;
            $examMainHasImage = $exam->getExamMainHasImageFromExamMainId($examMainId);
            $examMainImageLink = $exam->getExamMainImageLinkFromExamMainId($examMainId);
            $examStartTime = new DateTime($examStartTime);
            $examConductedOn = $examStartTime->format('g i a, jS M j, Y');

            $numberOfStudents = $this->getNumberOfStudentsFromExamMainId($examMainId);
            $averagePercentage = $this->getAveragePercentageFromExamMainId($examMainId);
            $rank = $this->getRankFromExamMainResultId($examMainResultId);
            $rank = $user->ordinal($rank);

            $overall = $this->getOverallFromExamMainResultId($examMainResultId);

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserSubAccountType = $student->getStudentImageLinkFromStudentId($studentId);
            $studentName = $student->getStudentNameFromStudentId($studentId);

            $schoolId = $user->getSchoolIdFromUserPrimeId($studentUserPrimeId);

            if (strcasecmp($teachersCommentTitle, '') == 0) {
                $teachersCommentTitle = $teacherName . " is yet to comment";
            }

            $this->sendStudentAndGuardiansMainExamResultNotification($typeId, $schoolId, $contentTitle, $examConductedOn,
                $examMainHasImage, $examMainImageLink, $averagePercentage,
                $studentName, $rank, $numberOfStudents, $overall, $teachersCommentTitle,
                $studentUserPrimeId, $studentId, $studentUserSubAccountType);
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyStudentAndParentOfTeacherCommentOnExamChanges($examResultId, $examId, $examTitle,
                                                                         $examStartTime, $teacherCommentTitle,
                                                                         $studentId, $teacherId)
    {
        try {
            $student = new student();
            $subject = new subject();
            $teacher = new teacher();
            $exam = new exam();
            $user = new user();
            $typeId = "exam_result_notification";
            $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
            $contentTitle = "Subject teacher " . $teacherName . " has made new comments on your performance for exam - " . $examTitle;
            $examHasImage = $exam->getExamHasImageFromExamId($examId);
            $examImageLink = $exam->getExamImageLinkFromExamId($examId);
            $examStartTime = new DateTime($examStartTime);
            $examConductedOn = $examStartTime->format('g i a, jS M j, Y');
            $examPassingScore = $exam->getPassingScoreFromExamId($examId);
            $examMaxScore = $exam->getMaxScoreFromExamId($examId);
            $examAverageScore = $this->getAverageScoreFromExamId($examId);
            $questionPaperLink = $exam->getQuestionPaperLinkFromExamId($examId);
            $solutionPaperLink = $exam->getSolutionPaperLinkFromExamId($examId);

            $studentPaperLink = $this->getStudentPaperLinkFromExamResultId($examResultId);
            $rank = $this->getRankFromExamResultId($examResultId);
            $numberOfStudents = $this->getNumberOfStudentsFromExamId($examId);
            $obtainedScore = $this->getObtainedScoreFromExamResultId($examResultId);

            if (strcasecmp($questionPaperLink, '') == 0) {
                $questionPaperLink = "Is not attached yet";
            }

            if (strcasecmp($solutionPaperLink, '') == 0) {
                $solutionPaperLink = "Is not attached yet";
            }

            if (strcasecmp($teacherCommentTitle, '') == 0) {
                $teacherCommentTitle = $teacherName . " is yet to comment";
            }

            if (strcasecmp($studentPaperLink, '') == 0) {
                $studentPaperLink = "Is not attached yet";
            }

            $isMainExam = $exam->getIsExamMainFromExamId($examId);
            if ($isMainExam > 0) {
                $examMainId = $exam->getExamMainIdFromExamId($examId);
                $examMainTitle = $exam->getTitleFromExamMainId($examMainId);
            } else {
                $examMainTitle = "";
            }
            $subjectId = $exam->getSubjectIdFromExamId($examId);
            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

            $rank = $user->ordinal($rank);
            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserSubAccountType = $student->getStudentImageLinkFromStudentId($studentId);
            $studentName = $student->getStudentNameFromStudentId($studentId);
            $schoolId = $user->getSchoolIdFromUserPrimeId($studentUserPrimeId);

            $this->sendStudentAndGuardiansExamResultNotification($typeId, $schoolId, $contentTitle, $examConductedOn, $subjectTitle,
                $examPassingScore, $examMaxScore, $examAverageScore, $questionPaperLink,
                $solutionPaperLink, $isMainExam, $examMainTitle,
                $examHasImage, $examImageLink,
                $studentName, $rank, $numberOfStudents, $obtainedScore, $teacherCommentTitle, $studentPaperLink,
                $studentUserPrimeId, $studentId, $studentUserSubAccountType);
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyStudentAndParentOfTeacherCommentOnExam($examResultId, $examId, $examTitle,
                                                                  $examStartTime, $teacherCommentTitle,
                                                                  $studentId, $teacherId)
    {
        try {
            $student = new student();
            $subject = new subject();
            $teacher = new teacher();
            $exam = new exam();
            $user = new user();
            $typeId = "exam_result_notification";
            $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
            $contentTitle = "Subject teacher " . $teacherName . " has commented on your performance for exam - " . $examTitle;
            $examHasImage = $exam->getExamHasImageFromExamId($examId);
            $examImageLink = $exam->getExamImageLinkFromExamId($examId);
            $examStartTime = new DateTime($examStartTime);
            $examConductedOn = $examStartTime->format('g i a, jS M j, Y');
            $examPassingScore = $exam->getPassingScoreFromExamId($examId);
            $examMaxScore = $exam->getMaxScoreFromExamId($examId);
            $examAverageScore = $this->getAverageScoreFromExamId($examId);
            $questionPaperLink = $exam->getQuestionPaperLinkFromExamId($examId);
            $solutionPaperLink = $exam->getSolutionPaperLinkFromExamId($examId);

            $studentPaperLink = $this->getStudentPaperLinkFromExamResultId($examResultId);
            $rank = $this->getRankFromExamResultId($examResultId);
            $numberOfStudents = $this->getNumberOfStudentsFromExamId($examId);
            $obtainedScore = $this->getObtainedScoreFromExamResultId($examResultId);

            if (strcasecmp($questionPaperLink, '') == 0) {
                $questionPaperLink = "Is not attached yet";
            }

            if (strcasecmp($solutionPaperLink, '') == 0) {
                $solutionPaperLink = "Is not attached yet";
            }

            if (strcasecmp($teacherCommentTitle, '') == 0) {
                $teacherCommentTitle = $teacherName . " is yet to comment";
            }

            if (strcasecmp($studentPaperLink, '') == 0) {
                $studentPaperLink = "Is not attached yet";
            }

            $isMainExam = $exam->getIsExamMainFromExamId($examId);
            if ($isMainExam > 0) {
                $examMainId = $exam->getExamMainIdFromExamId($examId);
                $examMainTitle = $exam->getTitleFromExamMainId($examMainId);
            } else {
                $examMainTitle = "";
            }
            $subjectId = $exam->getSubjectIdFromExamId($examId);
            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

            $rank = $user->ordinal($rank);
            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserSubAccountType = $student->getStudentImageLinkFromStudentId($studentId);
            $studentName = $student->getStudentNameFromStudentId($studentId);
            $schoolId = $user->getSchoolIdFromUserPrimeId($studentUserPrimeId);

            $this->sendStudentAndGuardiansExamResultNotification($typeId, $schoolId, $contentTitle, $examConductedOn, $subjectTitle,
                $examPassingScore, $examMaxScore, $examAverageScore, $questionPaperLink,
                $solutionPaperLink, $isMainExam, $examMainTitle,
                $examHasImage, $examImageLink,
                $studentName, $rank, $numberOfStudents, $obtainedScore, $teacherCommentTitle, $studentPaperLink,
                $studentUserPrimeId, $studentId, $studentUserSubAccountType);
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyTeacherToCommentOnExamResultsFromExamId($examId)
    {
        $exam = new exam();
        $teacher = new teacher();
        $typeId = "subject_teacher_exam_comment";

        $examTitle = $exam->getTitleFromExamId($examId);
        $examHasImage = $exam->getExamHasImageFromExamId($examId);
        $examImageLink = $exam->getExamImageLinkFromExamId($examId);

        $teacherId = $exam->getTeacherIdFromExamId($examId);
        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

        $contentTitle = "Results are out ! Subject teacher's comments needed";
        $contentText = "Result of " . $examTitle . " are out. You need to leave a comment on the individual performance of each student";

        $this->sendTeacherStudentEvaluationChangeNotification($typeId, $contentTitle, $contentText, $examHasImage, $examImageLink,
            $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
    }

    private function notifyClassTeacherToCommentOnMainExamResultsFromExamMainId($examMainId)
    {
        $exam = new exam();
        $classTeacher = new classTeacher();
        $teacher = new teacher();
        $typeId = "class_teacher_teacher_exam_comment";

        $examTitle = $exam->getTitleFromExamMainId($examMainId);
        $examHasImage = $exam->getExamMainHasImageFromExamMainId($examMainId);
        $examImageLink = $exam->getExamImageLinkFromExamId($examMainId);

        $schoolDivId = $exam->getSchoolDivIdFromExamMainId($examMainId);
        $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId);
        $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);

        $contentTitle = "Results are out ! Class teacher's comments needed";
        $contentText = "Result of " . $examTitle . " are out. You need to leave a comment on the individual performance of each student";

        $this->sendTeacherStudentEvaluationChangeNotification($typeId, $contentTitle, $contentText, $examHasImage, $examImageLink,
            $teacherUserPrimeId, $teacherId, $teacherUserSubAccountType);
    }

    private function sendStudentAndGuardiansExamResultNotification($typeId, $schoolId, $contentTitle, $examConductedOn, $subjectTitle,
                                                                   $examPassingScore, $examMaxScore, $examAverageScore, $examQuestionPaperLinkAttached,
                                                                   $examSolutionPaperLinkAttached, $isMainExam, $examMainTitle,
                                                                   $examHasImage, $examImageLink,
                                                                   $studentName, $rank, $numberOfStudents, $obtainedScore, $teachersCommentTitle, $studentPaperLink,
                                                                   $studentUserPrimeId, $studentId, $studentUserSubAccountType)
    {
        /* SMS SENT */
        $user = new user();
        $school = new school();
        $guardian = new guardian();
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $userId = $user->getUserIdFromPrimeId($studentUserPrimeId);
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Res";
        $sendSms = true;
        $lines = array();

        if ($isMainExam > 0) {
            $smsText = $contentTitle .
                " \n Marks Scored - " . $obtainedScore .
                " \n Out of - " . $examMaxScore .
                " \n Passing marks - " . $examPassingScore .
                " \n Average marks in class - " . $examAverageScore .
                " \n Rank - " . $rank . " out of " . $numberOfStudents .
                " \n Teacher's comment - " . $teachersCommentTitle .
                " \n Exam Conducted on - " . $examConductedOn .
                " \n Subject - " . $subjectTitle .
                " \n Is part of main exam - " . $examMainTitle .
                " \n Question paper link - " . $examQuestionPaperLinkAttached .
                " \n Solution paper link - " . $examSolutionPaperLinkAttached .
                " \n Student answer paper link - " . $studentPaperLink .
                " \n For - " . $studentName .
                " \n Sent by - " . $schoolTitle;

            $lines[0] = "Marks Scored - " . $obtainedScore;
            $lines[1] = "Out of - " . $examMaxScore;
            $lines[2] = "Passing marks - " . $examPassingScore;
            $lines[3] = "Average marks in class - " . $examAverageScore;
            $lines[4] = "Rank - " . $rank . " out of " . $numberOfStudents;
            $lines[5] = "Teacher's comment - " . $teachersCommentTitle;
            $lines[6] = "Exam Conducted on - " . $examConductedOn;
            $lines[7] = "Subject - " . $subjectTitle;
            $lines[8] = "Is part of main exam - " . $examMainTitle;
            $lines[9] = "Question paper link - " . $examQuestionPaperLinkAttached;
            $lines[10] = "Solution paper link - " . $examSolutionPaperLinkAttached;
            $lines[11] = "Student answer paper link - " . $studentPaperLink;

        } else {
            $smsText = $contentTitle .
                " \n Marks Scored - " . $obtainedScore .
                " \n Out of - " . $examMaxScore .
                " \n Passing marks - " . $examPassingScore .
                " \n Average marks in class - " . $examAverageScore .
                " \n Rank - " . $rank .
                " \n Teacher's comment - " . $teachersCommentTitle .
                " \n Exam Conducted on - " . $examConductedOn .
                " \n Subject - " . $subjectTitle .
                " \n Question paper link - " . $examQuestionPaperLinkAttached .
                " \n Solution paper link - " . $examSolutionPaperLinkAttached .
                " \n Student answer paper link - " . $studentPaperLink .
                " \n For - " . $studentName .
                " \n Sent by - " . $schoolTitle;

            $lines[0] = "Marks Scored - " . $obtainedScore;
            $lines[1] = "Out of - " . $examMaxScore;
            $lines[2] = "Passing marks - " . $examPassingScore;
            $lines[3] = "Average marks in class - " . $examAverageScore;
            $lines[4] = "Rank - " . $rank . " out of " . $numberOfStudents;
            $lines[5] = "Teacher's comment - " . $teachersCommentTitle;
            $lines[6] = "Exam Conducted on - " . $examConductedOn;
            $lines[7] = "Subject - " . $subjectTitle;
            $lines[8] = "Question paper link - " . $examQuestionPaperLinkAttached;
            $lines[9] = "Solution paper link - " . $examSolutionPaperLinkAttached;
            $lines[10] = "Student answer paper link - " . $studentPaperLink;
        }

        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "major";


        $groupTag = "result";
        $notificationType = 3; // inbox-style

        if ($examHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconImageLink = $examImageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconImageLink = "";
        }

        $bigText = "";
        $imageLink = "";
        $contentText = "Marks Scored - " . $obtainedScore . ". Out of - " . $examMaxScore . ". Rank - " . $rank;

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
            $userId, $studentUserPrimeId, $studentId, $studentUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

        /* Guardian */
        $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
        $contentTitle = $contentTitle . " For - " . $studentName;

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

    private function sendStudentAndGuardiansMainExamResultNotification($typeId, $schoolId, $contentTitle, $examConductedOn,
                                                                       $examMainHasImage, $examMainImageLink, $averagePercentage,
                                                                       $studentName, $rank, $numberOfStudents, $overall, $teachersCommentTitle,
                                                                       $studentUserPrimeId, $studentId, $studentUserSubAccountType)
    {
        /* SMS SENT */
        $user = new user();
        $school = new school();
        $guardian = new guardian();
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $userId = $user->getUserIdFromPrimeId($studentUserPrimeId);
        $notification = new notifications();
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Res";
        $sendSms = true;
        $lines = array();

        $smsText = $contentTitle .
            " \n Overall percentage - " . $overall .
            " \n Average percentage in class - " . $averagePercentage .
            " \n Rank - " . $rank .
            " \n Teacher's comment - " . $teachersCommentTitle .
            " \n Exam Conducted on - " . $examConductedOn .
            " \n For - " . $studentName .
            " \n Sent by - " . $schoolTitle;

        $lines[0] = "Overall percentage - " . $overall;
        $lines[1] = "Average percentage in class - " . $averagePercentage;
        $lines[2] = "Rank - " . $rank . " out of " . $numberOfStudents;
        $lines[3] = "Teacher's comment - " . $teachersCommentTitle;
        $lines[4] = "Exam Conducted on - " . $examConductedOn;

        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "major";

        $groupTag = "result";
        $notificationType = 3; // inbox-style

        if ($examMainHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconImageLink = $examMainImageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconImageLink = "";
        }

        $bigText = "";
        $imageLink = "";
        $contentText = "Overall percentage - " . $averagePercentage . ". Rank - " . $rank;

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
            $userId, $studentUserPrimeId, $studentId, $studentUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

        /* Guardian */
        $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
        $contentTitle = $contentTitle . " For - " . $studentName;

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

    private function sendTeacherStudentEvaluationChangeNotification($typeId, $contentTitle, $contentText, $hasLargeIcon, $largeIconLink,
                                                                    $currentUserPrimeId, $currentUserAccountId, $currentUserSubAccountType)
    {
        /* SMS NOT SENT */
        $school = new school();
        $notification = new notifications();
        $user = new user();
        $schoolId = $user->getSchoolIdFromUserPrimeId($currentUserPrimeId);
        $userId = $user->getUserIdFromPrimeId($currentUserPrimeId);
        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Evc";
        $sendSms = false;

        $smsText = $contentText;

        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "important";
        $lines = array();
        $groupTag = "exam_coach";

        $notificationType = 0; // normal
        $imageLink = "";

        $bigText = "";
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
            $userId, $currentUserPrimeId, $currentUserAccountId, $currentUserSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }

    public function getExamResultIdFromRankAndExamId($int, $examId)
    {
        try {
            $stmt = $this->con->prepare("SELECT exam_result_id FROM exam_results WHERE exam_id = ? AND rank = ?;");
            $stmt->bind_param("ii", $examId, $int);
            if ($stmt->execute()) {
                $stmt->bind_result($examResultId);
                $stmt->fetch();
                $stmt->close();
                return $examResultId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllSchoolMainResults($schoolId)
    {
        try {
            /*
             * Completed = 0
             * Incomplete = 1
             * Pending = 2
             * */

            $division = new division();
            $result = new results();
            $classTeacher = new classTeacher();
            $teacher = new teacher();
            $student = new student();
            $exam = new exam();

            $isDeleted = 0;
            $conducted = 1;

            $responseListOfMainExamResults = array();

            $queryListOfMainExamResults = "SELECT exam_main_id, title, exam_start_date, exam_main_abb, exam_main_has_image,
            exam_main_image_link, school_div_id, exam_results_uploaded FROM exam_main where school_id = $schoolId 
            and is_deleted = $isDeleted and conducted = $conducted order by date_modified desc;";
            $resultListOfMainExamResults = mysqli_query($this->con, $queryListOfMainExamResults);
            while ($row = mysqli_fetch_array($resultListOfMainExamResults)) {
                $examMainId = $row['exam_main_id'];
                $examResultsUploaded = $row['exam_results_uploaded'];

                $numberOfChecked = $result->getNumberOfCheckedFromExamMainId($examMainId);
                $numberOfPapers = $exam->getNumberOfExamsInMainExamFromExamMainId($examMainId);

                if ($examResultsUploaded > 0) {
                    /*Completed*/
                    $resultState = 0;
                } else if ($numberOfChecked > 0) {
                    $resultState = 1;
                } else {
                    if ($numberOfPapers > 0) {
                        $resultState = 2;
                    } else {
                        $resultState = 3;
                    }
                }

                if ($resultState < 3) {
                    $examTitle = $row['title'];
                    $examStartTime = $row['exam_start_date'];
                    $examMainAbb = $row['exam_main_abb'];
                    $examMainHasImage = $row['exam_main_has_image'];
                    $examMainImageLink = $row['exam_main_image_link'];
                    $schoolDivId = $row['school_div_id'];

                    $numberOfCommented = $result->getNumberOfCommentedFromExamMainId($examMainId);
                    $numberOfStudents = $this->getNumberOfStudentsFromExamMainId($examMainId);

                    $examStartTime = new DateTime($examStartTime);
                    $examConductedOn = $examStartTime->format('g i a, jS M j, Y');

                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                    $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);

                    if ($classTeacher->schoolDivExitsInClassTeacher($schoolDivId)) {
                        $hasClassTeacher = 1;
                        $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId);
                        $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                        $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                        $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                        if ($teacherHasImage > 0) {
                            $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                        } else {
                            $teacherImageLink = "";
                        }
                    } else {
                        $hasClassTeacher = 0;
                        $teacherName = "";
                        $teacherAbb = "";
                        $teacherHasImage = 0;
                        $teacherImageLink = "";
                    }

                    if ($resultState == 0) {
                        $firstRankerExamMainResultId = $result->getExamMainResultIdFromRankAndExamMainId(1, $examMainId);
                        $secondRankerExamMainResultId = $result->getExamMainResultIdFromRankAndExamMainId(2, $examMainId);
                        $thirdRankerExamMainResultId = $result->getExamMainResultIdFromRankAndExamMainId(3, $examMainId);

                        $firstRankerScore = $result->getOverallPercentageFromExamMainResultId($firstRankerExamMainResultId);
                        $secondRankerScore = $result->getOverallPercentageFromExamMainResultId($secondRankerExamMainResultId);
                        $thirdRankerScore = $result->getOverallPercentageFromExamMainResultId($thirdRankerExamMainResultId);

                        $firstStudentId = $result->getStudentIdFromExamResultId($firstRankerExamMainResultId);
                        $secondStudentId = $result->getStudentIdFromExamResultId($secondRankerExamMainResultId);
                        $thirdStudentId = $result->getStudentIdFromExamResultId($thirdRankerExamMainResultId);

                        $firstRankerFirstName = $student->getStudentFirstNameFromStudentId($firstStudentId);
                        $secondRankerFirstName = $student->getStudentFirstNameFromStudentId($secondStudentId);
                        $thirdRankerFirstName = $student->getStudentFirstNameFromStudentId($thirdStudentId);

                        $firstRankerLastName = $student->getStudentLastNameFromStudentId($firstStudentId);
                        $secondRankerLastName = $student->getStudentLastNameFromStudentId($secondStudentId);
                        $thirdRankerLastName = $student->getStudentLastNameFromStudentId($thirdStudentId);

                        $averageRankerScore = $result->getAveragePercentageFromExamMainId($examMainId);

                    } else {
                        $firstRankerFirstName = "";
                        $secondRankerFirstName = "";
                        $thirdRankerFirstName = "";

                        $firstRankerLastName = "";
                        $secondRankerLastName = "";
                        $thirdRankerLastName = "";

                        $firstRankerScore = 0.0;
                        $secondRankerScore = 0.0;
                        $thirdRankerScore = 0.0;
                        $averageRankerScore = 0.0;
                    }

                    $firstRankerScore = $firstRankerScore + 0;
                    $secondRankerScore = $secondRankerScore + 0;
                    $thirdRankerScore = $thirdRankerScore + 0;
                    $averageRankerScore = $averageRankerScore + 0;

                    array_push($responseListOfMainExamResults, array(
                        '1' => $examMainId,
                        '2' => $examTitle,

                        '3' => $examMainAbb,
                        '4' => $examMainHasImage,
                        '5' => $examMainImageLink,

                        '6' => $numberOfStudents,
                        '7' => $numberOfChecked,
                        '8' => $numberOfCommented,

                        '9' => $numberOfPapers,
                        'a' => $examConductedOn,

                        'b' => $schoolDivName,
                        'c' => $schoolDivAbb,
                        'd' => $schoolDivHasImage,
                        'e' => $schoolDivImageLink,

                        'f' => $teacherName,
                        'g' => $teacherAbb,
                        'h' => $teacherHasImage,
                        'i' => $teacherImageLink,

                        'j' => $resultState,

                        'k' => $firstRankerFirstName,
                        'l' => $secondRankerFirstName,
                        'm' => $thirdRankerFirstName,

                        'n' => $firstRankerLastName,
                        'o' => $secondRankerLastName,
                        'p' => $thirdRankerLastName,

                        'q' => $firstRankerScore,
                        'r' => $secondRankerScore,
                        's' => $thirdRankerScore,
                        't' => $averageRankerScore,

                        'u' => $hasClassTeacher
                    ));
                }
            }

            if (isset($responseListOfMainExamResults)) {
                return $responseListOfMainExamResults;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfCheckedFromExamMainId($examMainId)
    {
        try {
            $isDeleted = 0;
            $resultsUploaded = 1;
            $stmt = $this->con->prepare("SELECT exam_main_id FROM exam_main_results WHERE exam_main_id = ? AND is_deleted = ?
            AND results_uploaded = ?;");
            $stmt->bind_param("iii", $examMainId, $isDeleted, $resultsUploaded);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfChecked = $stmt->num_rows;
                $stmt->close();
                return $numberOfChecked;
            } else {
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfCommentedFromExamMainId($examMainId)
    {
        try {
            $isDeleted = 0;
            $teacherHasCommented = 1;
            $stmt = $this->con->prepare("SELECT teacher_has_commented FROM exam_main_results WHERE exam_main_id = ? AND is_deleted = ?
            AND teacher_has_commented = ?;");
            $stmt->bind_param("iii", $examMainId, $isDeleted, $teacherHasCommented);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfCommented = $stmt->num_rows;
                $stmt->close();
                return $numberOfCommented;
            } else {
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExamMainResultIdFromRankAndExamMainId($int, $examMainId)
    {
        try {
            $stmt = $this->con->prepare("SELECT exam_main_result_id FROM exam_main_results WHERE exam_main_id = ? AND rank = ?;");
            $stmt->bind_param("ii", $examMainId, $int);
            if ($stmt->execute()) {
                $stmt->bind_result($examMainResultId);
                $stmt->fetch();
                $stmt->close();
                return $examMainResultId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getOverallPercentageFromExamMainResultId($firstRankerExamMainResultId)
    {
        try {
            $stmt = $this->con->prepare("SELECT overall FROM exam_main_results WHERE exam_main_result_id = ?;");
            $stmt->bind_param("i", $firstRankerExamMainResultId);
            if ($stmt->execute()) {
                $stmt->bind_result($overall);
                $stmt->fetch();
                $stmt->close();
                return $overall;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getHighestScoreFromExamId($examId)
    {
        try {
            $isDeleted = 0;
            $resultsUploaded = 1;

            $highestScore = 0;
            $queryListOfExamResultStudents = "SELECT obtained_score FROM exam_results where exam_id = $examId and
            is_deleted = $isDeleted and result_uploaded = $resultsUploaded order by obtained_score desc limit 1;";
            $resultListOfExamResultStudents = mysqli_query($this->con, $queryListOfExamResultStudents);

            while ($row = mysqli_fetch_array($resultListOfExamResultStudents)) {
                $highestScore = $row['obtained_score'];
            }

            return $highestScore;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLowestScoreFromExamId($examId)
    {
        try {
            $isDeleted = 0;
            $resultsUploaded = 1;

            $lowestScore = 0;
            $queryListOfExamResultStudents = "SELECT obtained_score FROM exam_results where exam_id = $examId and
            is_deleted = $isDeleted and result_uploaded = $resultsUploaded order by obtained_score asc limit 1;";
            $resultListOfExamResultStudents = mysqli_query($this->con, $queryListOfExamResultStudents);

            while ($row = mysqli_fetch_array($resultListOfExamResultStudents)) {
                $lowestScore = $row['obtained_score'];
            }

            return $lowestScore;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getHighestScoreFromExamMainId($examMainId)
    {
        try {
            $isDeleted = 0;
            $resultsUploaded = 1;

            $highestScore = 0;
            $queryListOfExamResultStudents = "SELECT overall FROM exam_main_results where exam_main_id = $examMainId and
            is_deleted = $isDeleted and results_uploaded = $resultsUploaded order by overall desc limit 1;";
            $resultListOfExamResultStudents = mysqli_query($this->con, $queryListOfExamResultStudents);

            while ($row = mysqli_fetch_array($resultListOfExamResultStudents)) {
                $highestScore = $row['overall'];
            }

            return $highestScore;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLowestScoreFromExamMainId($examMainId)
    {
        try {
            $isDeleted = 0;
            $resultsUploaded = 1;

            $lowestScore = 0;
            $queryListOfExamResultStudents = "SELECT overall FROM exam_main_results where exam_main_id = $examMainId and
            is_deleted = $isDeleted and results_uploaded = $resultsUploaded order by overall asc limit 1;";
            $resultListOfExamResultStudents = mysqli_query($this->con, $queryListOfExamResultStudents);

            while ($row = mysqli_fetch_array($resultListOfExamResultStudents)) {
                $lowestScore = $row['overall'];
            }

            return $lowestScore;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getHighestScoreFromExamPracticeId($examPracticeId)
    {
        try {
            $isDeleted = 0;
            $resultsUploaded = 1;

            $highestScore = 0;
            $queryListOfExamResultStudents = "SELECT marks_scored FROM exam_practice_results where exam_practice_id = $examPracticeId and
            is_deleted = $isDeleted and result_uploaded = $resultsUploaded order by marks_scored desc limit 1;";
            $resultListOfExamResultStudents = mysqli_query($this->con, $queryListOfExamResultStudents);

            while ($row = mysqli_fetch_array($resultListOfExamResultStudents)) {
                $highestScore = $row['marks_scored'];
            }

            return $highestScore;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLowestScoreFromExamPracticeId($examPracticeId)
    {
        try {
            $isDeleted = 0;
            $resultsUploaded = 1;

            $lowestScore = 0;
            $queryListOfExamResultStudents = "SELECT marks_scored FROM exam_practice_results where exam_practice_id = $examPracticeId and
            is_deleted = $isDeleted and result_uploaded = $resultsUploaded order by marks_scored asc limit 1;";
            $resultListOfExamResultStudents = mysqli_query($this->con, $queryListOfExamResultStudents);

            while ($row = mysqli_fetch_array($resultListOfExamResultStudents)) {
                $lowestScore = $row['marks_scored'];
            }

            return $lowestScore;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualExamResult($examResultId)
    {
        try {
            $queryIndividualExamResult = "select exam_id, subject_id, teacher_id,
            rank, result_uploaded, student_id, obtained_score, 
            teacher_has_commented, teacher_comment_title, teacher_comment, student_paper_link,
            student_paper_link_attached from exam_results where exam_result_id = $examResultId limit 1;";
            $responseIndividualExamResult = array();

            $teacher = new teacher();
            $subject = new subject();
            $results = new results();
            $exam = new exam();
            $examCoach = new examCoach();
            $student = new student();

            $resultIndividualExamResult = mysqli_query($this->con, $queryIndividualExamResult);
            while ($row = mysqli_fetch_array($resultIndividualExamResult)) {
                $examId = $row['exam_id'];
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                $studentRank = $row['rank'];
                $resultUploaded = $row['result_uploaded'];
                $studentId = $row['student_id'];
                $subjectStudentMarks = $row['obtained_score'];

                $teacherHasCommented = $row['teacher_has_commented'];
                $teacherCommentTitle = $row['teacher_comment_title'];
                $teacherCommentDescription = $row['teacher_comment'];

                $subjectAnswerPaperLink = $row['student_paper_link'];
                $subjectAnswerPaperLinkUploaded = $row['student_paper_link_attached'];

                $examTitle = $exam->getTitleFromExamId($examId);
                $studentRank = getOrdinalSuffix($studentRank);

                $subjectQuestionPaperLink = $exam->getQuestionPaperLinkFromExamId($examId);
                if (strcasecmp($subjectQuestionPaperLink, '') == 0) {
                    $subjectQuestionPaperLinkUploaded = 0;
                } else {
                    $subjectQuestionPaperLinkUploaded = 1;
                }

                $subjectSolutionPaperLink = $exam->getSolutionPaperLinkFromExamId($examId);
                if (strcasecmp($subjectSolutionPaperLink, '') == 0) {
                    $subjectSolutionPaperLinkUploaded = 0;
                } else {
                    $subjectSolutionPaperLinkUploaded = 1;
                }

                $subjectHighestMarks = $results->getHighestScoreFromExamId($examId);
                $subjectLowestMarks = $results->getLowestScoreFromExamId($examId);
                $subjectPassingMarks = $exam->getPassingScoreFromExamId($examId);
                $subjectAverageMarks = $results->getAverageScoreFromExamId($examId);
                $subjectExpectedMarks = $examCoach->getStudentAverageFromStudentIdAndSubjectId($studentId, $subjectId);
                $subjectMaxMarks = $exam->getMaxScoreFromExamId($examId);

                $subjectExpectedMarks = round(($subjectExpectedMarks * $subjectMaxMarks) / 100);

                $evaluateStudentId = $examCoach->getEvaluateStudentIdFromStudentIdAndSubjectId($studentId, $subjectId);
                $studentLevel = $examCoach->getStudentLevelFromEvaluateStudentId($evaluateStudentId);
                $subjectStudentEvaluationInWords = $examCoach->getStudentLevelInWordsFromStudentLevel($studentLevel);

                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                if ($teacherHasImage > 0) {
                    $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                    $teacherAbb = "";
                } else {
                    $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                    $teacherImageLink = "";
                }

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = "";
                } else {
                    $studentImageLink = "";
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                }

                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentFirstName = $student->getStudentFirstNameFromStudentId($studentId);
                $studentLastName = $student->getStudentLastNameFromStudentId($studentId);

                $responseIndividualExamResult = array(
                    '1' => $examResultId,
                    '2' => $examTitle,

                    '3' => $teacherName,
                    '4' => (int)$teacherHasImage,
                    '5' => $teacherImageLink,
                    '6' => $teacherAbb,

                    '7' => $subjectTitle,
                    '8' => $resultUploaded,
                    '9' => (int)$teacherHasCommented,
                    'a' => $teacherCommentTitle,
                    'b' => $teacherCommentDescription,

                    'c' => (int)$subjectAnswerPaperLinkUploaded,
                    'd' => $subjectAnswerPaperLink,
                    'e' => (int)$subjectQuestionPaperLinkUploaded,
                    'f' => $subjectQuestionPaperLink,
                    'g' => (int)$subjectSolutionPaperLinkUploaded,
                    'h' => $subjectSolutionPaperLink,

                    'i' => (int)$subjectHighestMarks,
                    'j' => (int)$subjectLowestMarks,
                    'k' => (int)$subjectPassingMarks,
                    'l' => (int)$subjectExpectedMarks,
                    'm' => (int)$subjectStudentMarks,
                    'n' => (int)$subjectAverageMarks,
                    'o' => $subjectStudentEvaluationInWords,
                    'p' => (int)$subjectMaxMarks,

                    'q' => $studentRollNumber,
                    'r' => $studentImageLink,
                    's' => $studentUserSubAccountType,
                    't' => $studentAbb,
                    'u' => $studentFirstName,
                    'v' => $studentLastName,
                    'w' => (int)$studentHasImage,
                    'x' => $studentRank,
                    'y' => $examId
                );
            }

            if (isset($responseIndividualExamResult)) {
                return $responseIndividualExamResult;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualMainExamResult($examMainResultId)
    {
        try {
            $queryIndividualMainExam = "select exam_main_id, class_teacher_id,
            rank, results_uploaded, student_id, overall, 
            teacher_has_commented, teachers_comment_title, teachers_comment_description,
            from exam_main_results where exam_main_result_id = $examMainResultId limit 1;";
            $responseIndividualMainExam = array();
            $responseListOfMainExamExamResults = array();

            $teacher = new teacher();
            $results = new results();
            $exam = new exam();
            $examCoach = new examCoach();
            $student = new student();
            $classTeacher = new classTeacher();
            $subject = new subject();

            $isDeleted = 0;
            $numberOfSubjects = 0;

            $resultIndividualMainExam = mysqli_query($this->con, $queryIndividualMainExam);
            while ($row = mysqli_fetch_array($resultIndividualMainExam)) {
                $examMainId = $row['exam_main_id'];
                $classTeacherId = $row['class_teacher_id'];
                $studentRank = $row['rank'];
                $resultsUploaded = $row['results_uploaded'];
                $studentId = $row['student_id'];
                $overallPercentage = $row['overall'];

                $classTeacherHasCommented = $row['teacher_has_commented'];
                $classTeacherCommentTitle = $row['teachers_comment_title'];
                $classTeacherCommentDescription = $row['teachers_comment_description'];

                $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                if ($teacherHasImage > 0) {
                    $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                    $teacherAbb = "";
                } else {
                    $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                    $teacherImageLink = "";
                }

                $studentRollNumber = $student->getStudentRollNumberFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = "";
                } else {
                    $studentImageLink = "";
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                }

                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentFirstName = $student->getStudentFirstNameFromStudentId($studentId);
                $studentLastName = $student->getStudentLastNameFromStudentId($studentId);

                $studentExpectedAverage = $examCoach->getOverallStudentLevelFromStudentId($studentId);

                $studentEvaluation = $examCoach->calculateStudentLevelFromStudentAverage($studentExpectedAverage);
                $mainResultStudentEvaluationInWords = $examCoach->getStudentLevelInWordsFromStudentLevel($studentEvaluation);

                if ($resultsUploaded > 0) {
                    $studentRank = getOrdinalSuffix($studentRank);
                }

                $passingPercentage = $exam->getPassingScoreFromExamMainId($examMainId);
                $mainResultHighestPercentage = $results->getHighestScoreFromExamMainId($examMainId);
                $mainResultAveragePercentage = $results->getAveragePercentageFromExamMainId($examMainId);
                $mainResultLowestPercentage = $results->getLowestScoreFromExamMainId($examMainId);

                $queryMainExamExams = "SELECT exam_id FROM exam_main_exam where exam_main_id = $examMainId 
                and is_deleted = $isDeleted;";
                $resultMainExamExams = mysqli_query($this->con, $queryMainExamExams);
                while ($row = mysqli_fetch_array($resultMainExamExams)) {
                    $examId = $row['exam_id'];
                    $examSubjectId = $exam->getSubjectIdFromExamId($examId);
                    if ($subject->studentHasTheSubject($examSubjectId, $studentId)) {
                        if ($exam->checkIfStudentExistsInExamResultsFromExamId($studentId, $examId)) {
                            $examResultId = $results->getExamResultIdFromStudentIdAndExamId($studentId, $examId);
                            $responseIndividualExamResult = $results->getIndividualExamResult($examResultId);
                            array_push($responseListOfMainExamExamResults, $responseIndividualExamResult);
                            $numberOfSubjects++;
                        }
                    }
                }

                $responseIndividualMainExam = array(
                    '0' => $responseListOfMainExamExamResults,
                    '1' => $classTeacherHasCommented,
                    '2' => $resultsUploaded,

                    '3' => $teacherName,
                    '4' => $teacherHasImage,
                    '5' => $teacherImageLink,
                    '6' => $teacherAbb,

                    '7' => $classTeacherCommentTitle,
                    '8' => $classTeacherCommentDescription,

                    '9' => $overallPercentage,
                    'a' => $passingPercentage,
                    'b' => $mainResultHighestPercentage,
                    'c' => $mainResultAveragePercentage,
                    'd' => $studentExpectedAverage,
                    'e' => $mainResultLowestPercentage,

                    'f' => $mainResultStudentEvaluationInWords,

                    'g' => $studentRollNumber,
                    'h' => $studentImageLink,

                    'i' => $studentUserSubAccountType,
                    'j' => $studentAbb,
                    'k' => $studentFirstName,
                    'l' => $studentLastName,
                    'm' => $studentHasImage,
                    'n' => $numberOfSubjects,
                    'o' => $studentRank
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

    public function listOfClassTeacherMainResults($schoolId, $userAccountId, $type)
    {
        try {
            $classTeacher = new classTeacher();
            $student = new student();
            $exam = new exam();
            $division = new division();
            $result = new results();
            $teacher = new teacher();

            $isDeleted = 0;
            $conducted = 1;

            $responseListOfMainExamResults = array();
            if ($classTeacher->checkTeacherIsClassTeacher($userAccountId) > 0) {
                $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromTeacherId($userAccountId);
                $schoolDivId = $classTeacher->getSchoolDivisionIdFromClassTeacherId($classTeacherId);

                if (strcasecmp($type, 'student') == 0) {
                    $examResultsUploaded = 1;
                    $queryListOfMainExamResults = "SELECT exam_main_id, title, exam_start_date, exam_main_abb, exam_main_has_image,
                    exam_main_image_link, school_div_id, exam_results_uploaded FROM exam_main where school_id = $schoolId 
                    and is_deleted = $isDeleted and school_div_id = $schoolDivId and conducted = $conducted 
                    and exam_results_uploaded = $examResultsUploaded order by date_modified desc;";
                } else {
                    $queryListOfMainExamResults = "SELECT exam_main_id, title, exam_start_date, exam_main_abb, exam_main_has_image,
                    exam_main_image_link, school_div_id, exam_results_uploaded FROM exam_main where school_id = $schoolId 
                    and is_deleted = $isDeleted and school_div_id = $schoolDivId and conducted = $conducted 
                    order by date_modified desc;";
                }

                $resultListOfMainExamResults = mysqli_query($this->con, $queryListOfMainExamResults);
                while ($row = mysqli_fetch_array($resultListOfMainExamResults)) {
                    $examMainId = $row['exam_main_id'];
                    $examTitle = $row['title'];
                    $examStartTime = $row['exam_start_date'];
                    $examMainAbb = $row['exam_main_abb'];
                    $examMainHasImage = $row['exam_main_has_image'];
                    $examMainImageLink = $row['exam_main_image_link'];
                    $schoolDivId = $row['school_div_id'];
                    $examResultsUploaded = $row['exam_results_uploaded'];

                    $numberOfStudents = $this->getNumberOfStudentsFromExamMainId($examMainId);
                    $numberOfPapers = $exam->getNumberOfExamsInMainExamFromExamMainId($examMainId);

                    $examStartTime = new DateTime($examStartTime);
                    $examConductedOn = $examStartTime->format('g i a, jS M j, Y');

                    $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                    $schoolDivHasImage = $division->getDivisionHasImageFromSchoolDivisionId($schoolDivId);
                    if ($schoolDivHasImage > 0) {
                        $schoolDivImageLink = $division->getDivisionImageLinkFromSchoolDivisionId($schoolDivId);
                        $schoolDivAbb = "";
                    } else {
                        $schoolDivImageLink = "";
                        $schoolDivAbb = $division->getDivisionAbbFromSchoolDivisionId($schoolDivId);
                    }

                    $numberOfChecked = $result->getNumberOfCheckedFromExamMainId($examMainId);
                    $numberOfCommented = $result->getNumberOfCommentedFromExamMainId($examMainId);

                    if ($examResultsUploaded > 0) {
                        /*Completed*/
                        $resultState = 0;
                    } else if ($numberOfChecked > 0) {
                        $resultState = 1;
                    } else {
                        $resultState = 2;
                    }

                    if ($classTeacher->schoolDivExitsInClassTeacher($schoolDivId)) {
                        $hasClassTeacher = 1;
                        $classTeacherId = $classTeacher->getNonDeletedClassTeacherIdFromSchoolDivisionId($schoolDivId);
                        $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                        $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                        $teacherAbb = $teacher->getTeacherAbbFromTeacherId($teacherId);
                        $teacherHasImage = $teacher->getTeacherHasImageFromTeacherId($teacherId);
                        if ($teacherHasImage > 0) {
                            $teacherImageLink = $teacher->getTeacherImageLinkFromTeacherId($teacherId);
                        } else {
                            $teacherImageLink = "";
                        }
                    } else {
                        $hasClassTeacher = 0;
                        $teacherName = "";
                        $teacherAbb = "";
                        $teacherHasImage = 0;
                        $teacherImageLink = "";
                    }

                    if ($resultState == 0) {
                        $firstRankerExamMainResultId = $result->getExamMainResultIdFromRankAndExamMainId(1, $examMainId);
                        $secondRankerExamMainResultId = $result->getExamMainResultIdFromRankAndExamMainId(2, $examMainId);
                        $thirdRankerExamMainResultId = $result->getExamMainResultIdFromRankAndExamMainId(3, $examMainId);

                        $firstRankerScore = $result->getOverallPercentageFromExamMainResultId($firstRankerExamMainResultId);
                        $secondRankerScore = $result->getOverallPercentageFromExamMainResultId($secondRankerExamMainResultId);
                        $thirdRankerScore = $result->getOverallPercentageFromExamMainResultId($thirdRankerExamMainResultId);

                        $firstStudentId = $result->getStudentIdFromExamResultId($firstRankerExamMainResultId);
                        $secondStudentId = $result->getStudentIdFromExamResultId($secondRankerExamMainResultId);
                        $thirdStudentId = $result->getStudentIdFromExamResultId($thirdRankerExamMainResultId);

                        $firstRankerFirstName = $student->getStudentFirstNameFromStudentId($firstStudentId);
                        $secondRankerFirstName = $student->getStudentFirstNameFromStudentId($secondStudentId);
                        $thirdRankerFirstName = $student->getStudentFirstNameFromStudentId($thirdStudentId);

                        $firstRankerLastName = $student->getStudentLastNameFromStudentId($firstStudentId);
                        $secondRankerLastName = $student->getStudentLastNameFromStudentId($secondStudentId);
                        $thirdRankerLastName = $student->getStudentLastNameFromStudentId($thirdStudentId);

                        $averageRankerScore = $result->getAveragePercentageFromExamMainId($examMainId);

                    } else {
                        $firstRankerFirstName = "";
                        $secondRankerFirstName = "";
                        $thirdRankerFirstName = "";

                        $firstRankerLastName = "";
                        $secondRankerLastName = "";
                        $thirdRankerLastName = "";

                        $firstRankerScore = 0.0;
                        $secondRankerScore = 0.0;
                        $thirdRankerScore = 0.0;
                        $averageRankerScore = 0.0;
                    }

                    $firstRankerScore = $firstRankerScore + 0;
                    $secondRankerScore = $secondRankerScore + 0;
                    $thirdRankerScore = $thirdRankerScore + 0;
                    $averageRankerScore = $averageRankerScore + 0;

                    array_push($responseListOfMainExamResults, array(
                        '1' => $examMainId,
                        '2' => $examTitle,

                        '3' => $examMainAbb,
                        '4' => $examMainHasImage,
                        '5' => $examMainImageLink,

                        '6' => $numberOfStudents,
                        '7' => $numberOfChecked,
                        '8' => $numberOfCommented,

                        '9' => $numberOfPapers,
                        'a' => $examConductedOn,

                        'b' => $schoolDivName,
                        'c' => $schoolDivAbb,
                        'd' => $schoolDivHasImage,
                        'e' => $schoolDivImageLink,

                        'f' => $teacherName,
                        'g' => $teacherAbb,
                        'h' => $teacherHasImage,
                        'i' => $teacherImageLink,

                        'j' => $resultState,

                        'k' => $firstRankerFirstName,
                        'l' => $secondRankerFirstName,
                        'm' => $thirdRankerFirstName,

                        'n' => $firstRankerLastName,
                        'o' => $secondRankerLastName,
                        'p' => $thirdRankerLastName,

                        'q' => $firstRankerScore,
                        'r' => $secondRankerScore,
                        's' => $thirdRankerScore,
                        't' => $averageRankerScore,

                        'u' => $hasClassTeacher
                    ));
                }

                if (isset($responseListOfMainExamResults)) {
                    return $responseListOfMainExamResults;
                } else {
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

    public function listOfStudentMainResults($schoolId, $userAccountId, $type)
    {
        try {
            $exam = new exam();
            $classTeacher = new classTeacher();
            $teacher = new teacher();
            $result = new results();

            $responseListOfMainExamResults = array();

            /*3 Headers
            Pending = $resultUploaded = 0;
            Incomplete $resultUploaded = 1 and $examResultsUploaded = 0
            Final
            */

            $isDeleted = 0;
            if (strcasecmp($type, 'student') == 0) {
                $resultUploaded = 1;
                $queryListOfMainExamResults = "SELECT exam_main_result_id, class_teacher_id, teachers_comment_title,
                rank, overall, teacher_has_commented, teachers_comment_description, results_uploaded, exam_main_id, 
                date_modified FROM exam_main_results where school_id = $schoolId and student_id = $userAccountId 
                and is_deleted = $isDeleted and results_uploaded = $resultUploaded order by date_modified desc;";
            } else {
                $queryListOfMainExamResults = "SELECT exam_main_result_id, class_teacher_id, teachers_comment_title,
                rank, overall, teacher_has_commented, teachers_comment_description, results_uploaded, exam_main_id, 
                date_modified FROM exam_main_results where school_id = $schoolId and student_id = $userAccountId 
                and is_deleted = $isDeleted order by date_modified desc;";
            }

            $resultListOfMainExamResults = mysqli_query($this->con, $queryListOfMainExamResults);

            while ($row = mysqli_fetch_array($resultListOfMainExamResults)) {
                $examMainId = $row['exam_main_id'];
                $conducted = $exam->getConductedFromExamMainId($examMainId);
                if ($conducted > 0) {
                    $examMainResultId = $row['exam_main_result_id'];
                    $classTeacherId = $row['class_teacher_id'];
                    $rank = $row['rank'];
                    $overall = $row['overall'];
                    $teacherHasCommented = $row['teacher_has_commented'];
                    $teachersCommentTitle = $row['teachers_comment_title'];
                    $teachersCommentDescription = $row['teachers_comment_description'];
                    $resultUploaded = $row['results_uploaded'];
                    $dateModified = $row['date_modified'];

                    $resultDate = getTimeAgo($dateModified);

                    $numberOfStudents = $exam->getNumberOfStudentsFromExamMainId($examMainId);
                    $numberOfPapers = $exam->getNumberOfExamsInMainExamFromExamMainId($examMainId);

                    $examTitle = $exam->getTitleFromExamMainId($examMainId);
                    $examStartTime = $exam->getExamStartDateFromExamMainId($examMainId);
                    $examStartTime = new DateTime($examStartTime);
                    $examConductedOn = $examStartTime->format('g:i a, jS M j, Y');

                    $teacherId = $classTeacher->getTeacherIdFromClassTeacherId($classTeacherId);
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);

                    $examPassingScore = $exam->getPassingScoreFromExamMainId($examMainId);
                    $examResultsUploaded = $exam->getExamResultsUploadedFromExamMainId($examMainId);
                    $examAverageScore = $this->getAveragePercentageFromExamMainId($examMainId);
                    $examLowestScore = $this->getLowestScoreFromExamMainId($examMainId);

                    if ($resultUploaded > 0) {
                        $rank = getOrdinalSuffix($rank);
                    }

                    if ($examResultsUploaded > 0) {
                        /*Final*/
                        $resultState = 0;
                    } else if ($resultUploaded > 0) {
                        /*Incomplete*/
                        $resultState = 1;
                    } else {
                        /*Pending*/
                        $resultState = 2;
                    }

                    if ($resultState == 0) {
                        $firstRankerExamMainResultId = $result->getExamMainResultIdFromRankAndExamMainId(1, $examMainId);
                        $firstRankerScore = $result->getOverallPercentageFromExamMainResultId($firstRankerExamMainResultId);
                    } else {
                        $firstRankerScore = 0.0;
                    }

                    $overall = $overall + 0;
                    $firstRankerScore = $firstRankerScore + 0;

                    array_push($responseListOfMainExamResults, array(
                        '1' => $examMainResultId,
                        '2' => "",

                        '3' => 1,
                        '4' => $overall,
                        '5' => $examTitle,

                        '6' => $rank,
                        '7' => $examPassingScore,
                        '8' => 100,

                        '9' => $resultUploaded,
                        'a' => $examConductedOn,

                        'b' => $resultDate,
                        'c' => $numberOfStudents,
                        'd' => $examResultsUploaded,
                        'e' => $numberOfPapers,

                        'f' => "",

                        'g' => $teacherHasCommented,
                        'h' => $teachersCommentTitle,
                        'i' => $teacherName,

                        'j' => $teachersCommentDescription,

                        'k' => $examAverageScore,
                        'l' => $firstRankerScore,
                        'm' => $examLowestScore
                    ));
                }
            }

            if (isset($responseListOfMainExamResults)) {
                return $responseListOfMainExamResults;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentPracticeResults($userAccountId)
    {
        try {
            $exam = new exam();
            $subject = new subject();

            $responseListOfExamResults = array();

            $isDeleted = 0;
            $queryListOfRecentExamResults = "SELECT exam_practice_result_id, rank, marks_scored, exam_practice_id, teacher_comment_title, 
                teacher_has_commented, teacher_comment_description, result_uploaded, date_modified 
                FROM exam_practice_results where student_id = $userAccountId 
                and is_deleted = $isDeleted order by date_modified asc;";

            $resultListOfRecentExamResults = mysqli_query($this->con, $queryListOfRecentExamResults);

            while ($row = mysqli_fetch_array($resultListOfRecentExamResults)) {
                $examPracticeResultId = $row['exam_practice_result_id'];
                $rank = $row['rank'];
                $marksScored = $row['marks_scored'];
                $examPracticeId = $row['exam_practice_id'];
                $teacherCommentTitle = $row['teacher_comment_title'];
                $teacherHasCommented = $row['teacher_has_commented'];
                $teacherCommentDescription = $row['teacher_comment_description'];
                $resultUploaded = $row['result_uploaded'];
                $dateModified = $row['date_modified'];

                $subjectId = $exam->getSubjectIdFromExamPracticeId($examPracticeId);

                $resultDate = getTimeAgo($dateModified);

                $examResultsUploaded = $exam->getResultsUploadCompletedFromExamPracticeId($examPracticeId);

                $examMaxScore = $exam->getMaxMarksFromExamPracticeId($examPracticeId);
                $examPassingMarks = $exam->getPassingMarksFromExamPracticeId($examPracticeId);
                $examTitle = "";

                $isExamMain = 0;
                $examMainTitle = "";


                $examStartTime = $exam->getStartTimeFromExamPracticeId($examPracticeId);
                $examStartTime = new DateTime($examStartTime);
                $examConductedOn = $examStartTime->format('g:i a, jS M j, Y');

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $teacherName = "Aya";
                $numberOfStudents = $exam->getNumberOfStudentsFromExamPracticeId($examPracticeId);

                if ($resultUploaded > 0) {
                    $rank = getOrdinalSuffix($rank);
                    $examAverageScore = $this->getAverageScoreFromExamPracticeId($examPracticeId);
                    $examHighestScore = $this->getHighestScoreFromExamPracticeId($examPracticeId);
                    $examLowestScore = $this->getLowestScoreFromExamPracticeId($examPracticeId);
                } else {
                    $rank = "";
                    $examAverageScore = 0;
                    $examHighestScore = 0;
                    $examLowestScore = 0;
                }

                $examMaxScore = $examMaxScore + 0;
                $examPassingMarks = $examPassingMarks + 0;
                $examAverageScore = $examAverageScore + 0;
                $examHighestScore = $examHighestScore + 0;
                $examLowestScore = $examLowestScore + 0;
                $marksScored = $marksScored + 0;

                array_push($responseListOfExamResults, array(
                    '1' => $examPracticeResultId,
                    '2' => $examTitle,
                    '3' => $isExamMain,
                    '4' => $marksScored,
                    '5' => $examMainTitle,
                    '6' => $rank,
                    '7' => $examPassingMarks,
                    '8' => $examMaxScore,
                    '9' => $resultUploaded,
                    'a' => $examConductedOn,
                    'b' => $resultDate,
                    'c' => $numberOfStudents,
                    'd' => $examResultsUploaded,
                    'e' => 0, /*numberOfPapers*/
                    'f' => $subjectTitle,

                    'g' => $teacherHasCommented,
                    'h' => $teacherCommentTitle,
                    'i' => $teacherName,
                    'j' => $teacherCommentDescription,

                    'k' => $examAverageScore,
                    'l' => $examHighestScore,
                    'm' => $examLowestScore
                ));
            }

            if (isset($responseListOfExamResults)
            ) {
                return $responseListOfExamResults;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfStudentExamResultsPendingFromSchoolId($schoolId)
    {
        try {
            $exam = new exam();

            $iterator = 0;
            $queryListOfStudentResults = "select exam_id from exam_results where school_id = $schoolId and 
            is_deleted = 0 and result_uploaded = 0;";
            $resultListOfStudentResults = mysqli_query($this->con, $queryListOfStudentResults);
            while ($row = mysqli_fetch_array($resultListOfStudentResults)) {
                $examId = $row['exam_id'];
                $examConducted = $exam->getExamConductedFromExamId($examId);
                if ($examConducted > 0) {
                    $iterator++;
                }
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualPracticeExamResult($examPracticeResultId)
    {
        try {
            $responseIndividualPracticeExamResult = array();

            $queryIndividualMainExam = "select exam_practice_id,
            rank, result_uploaded, student_id, marks_scored, 
            teacher_has_commented, teacher_comment_title, teacher_comment_description,
            from exam_practice_results where exam_practice_result_id = $examPracticeResultId limit 1;";

            $subject = new subject();
            $results = new results();
            $exam = new exam();
            $student = new student();

            $resultIndividualExamResult = mysqli_query($this->con, $queryIndividualMainExam);
            while ($row = mysqli_fetch_array($resultIndividualExamResult)) {
                $examPracticeId = $row['exam_practice_id'];
                $studentRank = $row['rank'];
                $resultUploaded = $row['result_uploaded'];
                $studentId = $row['student_id'];
                $subjectStudentMarks = $row['marks_scored'];

                $teacherHasCommented = $row['teacher_has_commented'];
                $teacherCommentTitle = $row['teacher_comment_title'];
                $teacherCommentDescription = $row['teacher_comment_description'];

                $isLive = $exam->getIsLiveFromExamPracticeId($examPracticeId);
                $isExpired = $exam->getIsExpiredFromExamPracticeId($examPracticeId);

                $resultUploadCompleted = $exam->getResultsUploadCompletedFromExamPracticeId($examPracticeId);
                $subjectId = $exam->getSubjectIdFromExamPracticeId($examPracticeId);
                $studentRank = getOrdinalSuffix($studentRank);

                $subjectQuestionPaperLink = $exam->getQuestionPaperLinkFromExamPracticeId($examPracticeId);
                $subjectSolutionPaperLink = $exam->getSolutionPaperLinkFromExamPracticeId($examPracticeId);

                $subjectHighestMarks = $results->getHighestScoreFromExamPracticeId($examPracticeId);
                $subjectLowestMarks = $results->getLowestScoreFromExamPracticeId($examPracticeId);
                $subjectPassingMarks = $exam->getPassingMarksFromExamPracticeId($examPracticeId);
                $subjectAverageMarks = $results->getAverageScoreFromExamPracticeId($examPracticeId);
                $subjectMaxMarks = $exam->getMaxMarksFromExamPracticeId($examPracticeId);

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = "";
                } else {
                    $studentImageLink = "";
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                }

                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentFirstName = $student->getStudentFirstNameFromStudentId($studentId);
                $studentLastName = $student->getStudentLastNameFromStudentId($studentId);

                $responseIndividualPracticeExamResult = array(
                    '1' => $examPracticeResultId,
                    '2' => $resultUploadCompleted,

                    '3' => $subjectTitle,
                    '4' => $resultUploaded,
                    '5' => (int)$teacherHasCommented,
                    '6' => $teacherCommentTitle,
                    '7' => $teacherCommentDescription,

                    '8' => $subjectQuestionPaperLink,
                    '9' => $subjectSolutionPaperLink,

                    'a' => (int)$subjectHighestMarks,
                    'b' => (int)$subjectLowestMarks,
                    'c' => (int)$subjectPassingMarks,
                    'd' => (int)$subjectStudentMarks,
                    'e' => (int)$subjectAverageMarks,
                    'f' => (int)$subjectMaxMarks,

                    'g' => $studentImageLink,
                    'h' => $studentUserSubAccountType,
                    'i' => $studentAbb,
                    'j' => $studentFirstName,
                    'k' => $studentLastName,
                    'l' => (int)$studentHasImage,
                    'm' => $studentRank,
                    'n' => $examPracticeId,
                    'o' => $isExpired,
                    'p' => $isLive
                );
            }

            if (isset($responseIndividualPracticeExamResult)) {
                return $responseIndividualPracticeExamResult;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

