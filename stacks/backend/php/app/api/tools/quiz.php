<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class quiz
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'student.php';
        require_once 'classes.php';
        require_once 'chapter.php';
        require_once 'subject.php';
        require_once 'division.php';
        require_once 'school.php';
        require_once 'subscription.php';
        require_once 'user.php';
        require_once 'notifications.php';
        require_once 'guardian.php';
        require_once 'session.php';
        require_once 'teacher.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createQuiz($subjectId, $chapterId, $question, $numberOfOptions, $optionA, $optionB,
                               $optionC, $optionD, $optionAisAnswer, $optionBisAnswer,
                               $optionCisAnswer, $optionDisAnswer,
                               $questionHasText, $questionHasImage, $questionImageLink,
                               $schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO quiz_database (subject_id,chapter_id,question,
                number_of_options,option_a,option_b,option_c,option_d,
                option_a_is_answer,option_b_is_answer,option_c_is_answer,option_d_is_answer,
                used_count,correctly_answered_count,difficulty,is_deleted,
                date_created,date_modified,question_has_text,question_has_image,question_image_link,
                school_id,user_prime_id,user_account_id,user_sub_account_type) 
                VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $usedCount = 0;
            $correctlyAnsweredCount = 0;
            $difficulty = 0;
            $isDeleted = 0;
            $stmt->bind_param("iisissssiiiiiiiissiisiiis", $subjectId, $chapterId, $question,
                $numberOfOptions, $optionA, $optionB, $optionC, $optionD,
                $optionAisAnswer, $optionBisAnswer, $optionCisAnswer, $optionDisAnswer,
                $usedCount, $correctlyAnsweredCount, $difficulty, $isDeleted, $userAccountId,
                $dateCreated, $dateCreated, $questionHasText, $questionHasImage, $questionImageLink,
                $schoolId, $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function updateQuiz($quizDatabaseId, $subjectId, $chapterId, $question,
                               $numberOfOptions, $optionA, $optionB,
                               $optionC, $optionD, $optionAisAnswer, $optionBisAnswer,
                               $optionCisAnswer, $optionDisAnswer, $isDeleted,
                               $questionHasText, $questionHasImage, $questionImageLink,
                               $schoolId, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_database SET subject_id = ?,chapter_id = ?,question = ?,
                number_of_options = ?,option_a = ?,option_b = ?,option_c = ?,option_d = ?,
                option_a_is_answer = ?,option_b_is_answer = ?,option_c_is_answer = ?,option_d_is_answer = ?,is_deleted = ?,date_modified = ?, 
                question_has_text = ?, question_has_image = ?, question_image_link = ?,
                school_id = ?, user_prime_id = ?, user_account_id = ?, user_sub_account_type = ?
                WHERE quiz_database.quiz_database_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("iisissssiiiiisiisiiisi", $subjectId, $chapterId, $question, $numberOfOptions, $optionA, $optionB,
                $optionC, $optionD, $optionAisAnswer, $optionBisAnswer,
                $optionCisAnswer, $optionDisAnswer, $isDeleted,
                $dateModified, $questionHasText, $questionHasImage, $questionImageLink,
                $schoolId, $userPrimeId, $userAccountId, $userSubAccountType,
                $quizDatabaseId);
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

    public function listOfQuizCategory($userAccountId)
    {
        try {
            /* Leaderboard */
            /* Subject List */
            $student = new student();
            $classes = new classes();
            $subject = new subject();

            $schoolClassId = $student->getClassIdFromStudentId($userAccountId);
            $courseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);
            $isDeleted = 0;

            $queryListOfQuizCategorySubjectList = "select subject_id, subject_title, subject_has_image, subject_image_link, subject_abb  
            from subjects where course_year_id = $courseYearId and is_deleted = $isDeleted order by subject_title;";
            $resultListOfQuizCategorySubjectList = mysqli_query($this->con, $queryListOfQuizCategorySubjectList);
            $responseListOfQuizCategorySubjectList = array();
            while ($row = mysqli_fetch_array($resultListOfQuizCategorySubjectList)) {
                $subjectId = $row['subject_id'];
                if ($subject->studentHasTheSubject($subjectId, $userAccountId)) {
                    if ($this->checkSchoolSubjectHasRankOne($schoolClassId, $subjectId)) {
                        $quizSubjectLeaderboardId = $this->getSchoolRankOneQuizSubjectLeaderboardIdFromSchoolClassIdAndSubjectId($schoolClassId, $subjectId);
                        $studentId = $this->getStudentIdFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
                        $points = $this->getPointsFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
                        $studentName = $student->getStudentNameFromStudentId($studentId);
                        $rankOneMessage = "Rank " . getOrdinalSuffix(1) . " - " . $studentName . " with " . $points . " points.";
                    } else {
                        $rankOneMessage = "No one has played yet";
                    }

                    if ($this->userExistsQuizSubjectLeaderboard($userAccountId, $subjectId)) {
                        $quizSubjectLeaderboardId = $this->getQuizSubjectLeaderboardIdFromStudentIdAndSubjectId($userAccountId, $subjectId);
                        $points = $this->getPointsFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
                        $rank = $this->getAppSubjectRankFromSubjectIdAndQuizSubjectLeaderboardId($subjectId, $quizSubjectLeaderboardId);
                        $rankUserMessage = getOrdinalSuffix($rank) . " with " . $points . " points.";
                    } else {
                        $rankUserMessage = "- NA with 0 points";
                    }

                    array_push($responseListOfQuizCategorySubjectList, array(
                        '1' => $subjectId,
                        '2' => $row['subject_title'],
                        '3' => $row['subject_has_image'],
                        '4' => $row['subject_image_link'],
                        '5' => $row['subject_abb'],
                        '6' => $rankUserMessage,
                        '7' => $rankOneMessage
                    ));
                }
            }

            if ($this->userExistsQuizOverallLeaderboard($userAccountId)) {
                $quizOverallLeaderboardId = $this->getQuizOverallLeaderboardIdFromStudentId($userAccountId);
                $lastPlayedRank = $this->getLastPlayedFromQuizOverallLeaderboardId($quizOverallLeaderboardId);
                $points = $this->getPointsFromQuizOverallLeaderboardId($quizOverallLeaderboardId);
                $appOverallRank = $this->getAppOverallRankFromCourseYearIdAndQuizOverallLeaderboardId($courseYearId, $quizOverallLeaderboardId);

                $appOverallRank = getOrdinalSuffix($appOverallRank);
                $lastPlayedRank = getOrdinalSuffix($lastPlayedRank);
            } else {
                $lastPlayedRank = "Un-ranked";
                $appOverallRank = "Un-ranked";
                $points = "0";
            }

            if ($this->checkSchoolHasRankOne($schoolClassId)) {
                $quizOverallLeaderboardId = $this->getSchoolRankOneQuizOverallLeaderboardIdFromSchoolClassId($schoolClassId);
                $studentId = $this->getStudentIdFromQuizOverallLeaderboardId($quizOverallLeaderboardId);
                $tempPoints = $this->getPointsFromQuizOverallLeaderboardId($quizOverallLeaderboardId);
                $studentName = $student->getStudentNameFromStudentId($studentId);
                $rankOneMessage = "Rank " . getOrdinalSuffix(1) . " - " . $studentName . " with " . $tempPoints . " points.";
            } else {
                $rankOneMessage = "No one has played yet";
            }

            $responseListOfQuizCategoryLeaderboard = array(
                '1' => 1,
                '2' => "https://cdn0.iconfinder.com/data/icons/kameleon-free-pack-rounded/110/Medal-2-512.png",
                '3' => "LB",
                '4' => $lastPlayedRank,
                '5' => $appOverallRank,
                '6' => $points,
                '7' => $rankOneMessage
            );

            if (isset($responseListOfQuizCategorySubjectList) &&
                isset($responseListOfQuizCategoryLeaderboard)
            ) {
                $json = array('1' => $responseListOfQuizCategorySubjectList,
                    '2' => $responseListOfQuizCategoryLeaderboard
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

    public function listOfQuizSubjectCategory($subjectId, $userAccountId)
    {
        try {
            /* Leaderboard */
            /* Chapter List */

            $chapter = new chapter();
            $subject = new subject();
            $quiz = new quiz();
            $student = new student();

            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
            $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
            if ($subjectHasImage > 0) {
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = "";
            } else {
                $subjectImageLink = "";
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
            }

            array_push($responseListOfQuizCategoryChapterList, array(
                '1' => $subjectId,
                '2' => "Entire subject - " . $subjectTitle,
                '3' => $subjectHasImage,
                '4' => $subjectImageLink,
                '5' => $subjectAbb
            ));

            $isDeleted = 0;
            $queryListOfQuizCategoryChapterList = "select chapter_id, chapter_title, chapter_position from chapters 
            where subject_id = $subjectId and is_deleted = $isDeleted order by chapter_position;";
            $resultListOfQuizCategoryChapterList = mysqli_query($this->con, $queryListOfQuizCategoryChapterList);
            $responseListOfQuizCategoryChapterList = array();
            while ($row = mysqli_fetch_array($resultListOfQuizCategoryChapterList)) {
                $chapterId = $row['chapter_id'];
                array_push($responseListOfQuizCategoryChapterList, array(
                    '1' => $chapterId,
                    '2' => $row['chapter_title'],
                    '3' => $row['chapter_position'],
                    '4' => "",
                    '5' => $chapter->getChapterPositionFromChapterId($chapterId)
                ));
            }

            $schoolClassId = $student->getClassIdFromStudentId($userAccountId);
            if ($quiz->checkSchoolSubjectHasRankOne($schoolClassId, $subjectId)) {
                $quizSubjectLeaderboardId = $quiz->getSchoolRankOneQuizSubjectLeaderboardIdFromSchoolClassIdAndSubjectId($schoolClassId, $subjectId);
                $studentId = $quiz->getStudentIdFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
                $points = $quiz->getPointsFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
                $studentName = $student->getStudentNameFromStudentId($studentId);
                $rankOneMessage = "Rank " . getOrdinalSuffix(1) . " - " . $studentName . " with " . $points . " points.";
            } else {
                $rankOneMessage = "NA";
            }

            if ($this->userExistsQuizSubjectLeaderboard($userAccountId, $subjectId)) {
                $quizSubjectLeaderboardId = $quiz->getQuizSubjectLeaderboardIdFromStudentIdAndSubjectId($userAccountId, $subjectId);
                $points = $quiz->getPointsFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
                $studentName = $student->getStudentNameFromStudentId($userAccountId);
                $rank = $quiz->getAppSubjectRankFromSubjectIdAndQuizSubjectLeaderboardId($subjectId, $quizSubjectLeaderboardId);
                $rankUserMessage = "Rank " . getOrdinalSuffix($rank) . " - " . $studentName . " with " . $points . " points.";
            } else {
                $rankUserMessage = "You are un-ranked with 0 points";
            }

            $responseListOfQuizCategoryLeaderboard = array(
                '1' => "https://is5-ssl.mzstatic.com/image/thumb/Purple3/v4/90/15/33/901533f7-bb3d-9fe9-1ce6-4041f304764b/source/100x100bb.jpg",
                '2' => $rankUserMessage,
                '3' => $rankOneMessage
            );

            if (isset($responseListOfQuizCategoryChapterList) &&
                isset($responseListOfQuizCategoryLeaderboard)
            ) {
                $json = array('1' => $responseListOfQuizCategoryChapterList,
                    '2' => $responseListOfQuizCategoryLeaderboard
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

    public function listOfDeletedQuizzes()
    {
        try {
            $chapter = new chapter();
            $subject = new subject();
            $isDeleted = 1;

            $queryListOfQuizDeletedList = "select * from quiz_database where is_deleted = $isDeleted order by date_modified desc;";
            $resultListOfQuizDeletedList = mysqli_query($this->con, $queryListOfQuizDeletedList);
            $responseListOfQuizDeletedList = array();
            while ($row = mysqli_fetch_array($resultListOfQuizDeletedList)) {
                $quizDatabaseId = $row['quiz_database_id'];
                $chapterId = $row['chapter_id'];
                $subjectId = $row['subject_id'];
                $question = $row['question'];
                $difficulty = $row['difficulty'];
                $numberOfOptions = $row['number_of_options'];
                $optionA = $row['option_a'];
                $optionB = $row['option_b'];
                $optionC = $row['option_c'];
                $optionD = $row['option_d'];
                $optionAIsAnswer = $row['option_a_is_answer'];
                $optionBIsAnswer = $row['option_b_is_answer'];
                $optionCIsAnswer = $row['option_c_is_answer'];
                $optionDIsAnswer = $row['option_d_is_answer'];

                array_push($responseListOfQuizDeletedList, array(
                    'quiz_database_id' => $quizDatabaseId,
                    'quiz_subject_title' => $subject->getSubjectTitleFromSubjectId($subjectId),
                    'quiz_chapter_title' => $chapter->getChapterTitleFromChapterId($chapterId),
                    'quiz_chapter_position' => $chapter->getChapterPositionFromChapterId($chapterId),
                    'question' => $question,
                    'difficulty' => $difficulty,
                    'is_deleted' => $isDeleted,
                    'number_of_options' => $numberOfOptions,
                    'option_a' => $optionA,
                    'option_b' => $optionB,
                    'option_c' => $optionC,
                    'option_d' => $optionD,
                    'option_a_is_answer' => $optionAIsAnswer,
                    'option_b_is_answer' => $optionBIsAnswer,
                    'option_c_is_answer' => $optionCIsAnswer,
                    'option_d_is_answer' => $optionDIsAnswer
                ));
            }

            if (isset($responseListOfQuizDeletedList)
            ) {
                $json = array('list_of_quiz_deleted_list' => $responseListOfQuizDeletedList);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfQuizOverallLeaderboard($userAccountId)
    {
        try {

            $student = new student();
            $classes = new classes();
            $division = new division();
            $school = new school();
            $schoolClassId = $student->getClassIdFromStudentId($userAccountId);
            $courseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);
            $isDeleted = 0;
            $isExpired = 0;


            /* Class Top 50 */
            $rank = 1;
            $responseListOfQuizSchoolTop50OverallLeaderboardList = array();
            $queryListOfQuizSchoolTop50OverallLeaderboardList = "select student_id, points
            from quiz_overall_leaderboard where school_class_id = $schoolClassId 
            and is_expired = $isExpired and is_deleted = $isDeleted order by points desc limit 50;";
            $resultListOfQuizSchoolTop50OverallLeaderboardList = mysqli_query($this->con, $queryListOfQuizSchoolTop50OverallLeaderboardList);
            while ($row = mysqli_fetch_array($resultListOfQuizSchoolTop50OverallLeaderboardList)) {
                $studentId = $row['student_id'];
                $points = $row['points'];
                $schoolDivId = $student->getDivIdFromStudentId($studentId);
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = "";
                } else {
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                    $studentImageLink = "";
                }

                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);

                array_push($responseListOfQuizSchoolTop50OverallLeaderboardList, array(
                    '1' => $schoolDivName,
                    '2' => getOrdinalSuffix($rank),
                    '3' => $points,
                    '4' => $studentUserPrimeId,
                    '5' => $studentId,
                    '6' => $studentUserSubAccountType,
                    '7' => $studentName,
                    '8' => $studentHasImage,
                    '9' => $studentImageLink,
                    'a' => $studentAbb
                ));
                $rank++;
            }

            /* Aayaa Top 50 */
            $rank = 1;
            $responseListOfQuizAppTop50OverallLeaderboardList = array();
            $queryListOfQuizAppTop50OverallLeaderboardList = "select student_id, points 
            from quiz_overall_leaderboard where course_year_id = $courseYearId 
            and is_expired = $isExpired and is_deleted = $isDeleted order by points desc limit 50;";
            $resultListOfQuizAppTop50OverallLeaderboardList = mysqli_query($this->con, $queryListOfQuizAppTop50OverallLeaderboardList);
            while ($row = mysqli_fetch_array($resultListOfQuizAppTop50OverallLeaderboardList)) {
                $studentId = $row['student_id'];
                $points = $row['points'];
                $schoolId = $student->getSchoolIdFromStudentId($studentId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentUserPrimeId = 0;

                array_push($responseListOfQuizAppTop50OverallLeaderboardList, array(
                    '1' => $schoolTitle,
                    '2' => getOrdinalSuffix($rank),
                    '3' => $points,
                    '4' => $studentUserPrimeId,
                    '5' => $studentId,
                    '6' => $studentUserSubAccountType,
                    '7' => $studentName,
                    '8' => $studentHasImage,
                    '9' => $studentImageLink,
                    'a' => $studentAbb
                ));
                $rank++;
            }

            if ($this->userExistsQuizOverallLeaderboard($userAccountId)) {
                $quizOverallLeaderboardId = $this->getQuizOverallLeaderboardIdFromStudentId($userAccountId);
                $points = $this->getPointsFromQuizOverallLeaderboardId($quizOverallLeaderboardId);

                /* Your aayaa rank */
                $appOverallRank = $this->getAppOverallRankFromCourseYearIdAndQuizOverallLeaderboardId($courseYearId, $quizOverallLeaderboardId);
                $responseListOfQuizYourAppRank = array(
                    '1' => getOrdinalSuffix($appOverallRank),
                    '2' => $points
                );

                /* Your class rank */
                /*$lastPlayedRank = $this->getSchoolOverallRankFromStudentIdAndSchoolClassId($userAccountId, $schoolClassId);*/
                $lastPlayedRank = $this->getLastPlayedFromQuizOverallLeaderboardId($quizOverallLeaderboardId);
                $responseListOfQuizYourSchoolClassRank = array(
                    '1' => getOrdinalSuffix($lastPlayedRank),
                    '2' => $points
                );
            } else {
                $lastPlayedRank = "NA";
                $points = 0;
                $responseListOfQuizYourAppRank = array(
                    '1' => $lastPlayedRank,
                    '2' => $points
                );

                $responseListOfQuizYourSchoolClassRank = array(
                    '1' => $lastPlayedRank,
                    '2' => $points
                );
            }

            $json = array('1' => $responseListOfQuizYourSchoolClassRank,
                '2' => $responseListOfQuizYourAppRank,
                '3' => $responseListOfQuizSchoolTop50OverallLeaderboardList,
                '4' => $responseListOfQuizAppTop50OverallLeaderboardList
            );
            return $json;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfQuizSubjectLeaderboard($userAccountId, $subjectId)
    {
        try {
            /* Your class rank */
            /* Your aayaa rank */
            /* Class Top 50 */
            /* Aayaa Top 50 */

            $student = new student();
            $division = new division();
            $school = new school();
            $schoolClassId = $student->getClassIdFromStudentId($userAccountId);

            $isDeleted = 0;
            $isExpired = 0;


            $responseListOfQuizYourSchoolClassRank = array();
            $responseListOfQuizYourAppRank = array();

            /* Class Top 50 */
            $rank = 1;
            $responseListOfQuizSchoolTop50SubjectLeaderboardList = array();
            $queryListOfQuizSchoolTop50SubjectLeaderboardList = "select student_id, points
            from quiz_subject_leaderboard where school_class_id = $schoolClassId and subject_id = $subjectId
            and is_expired = $isExpired and is_deleted = $isDeleted order by points desc limit 50;";
            $resultListOfQuizSchoolTop50SubjectLeaderboardList = mysqli_query($this->con,
                $queryListOfQuizSchoolTop50SubjectLeaderboardList);
            while ($row = mysqli_fetch_array($resultListOfQuizSchoolTop50SubjectLeaderboardList)) {
                $studentId = $row['student_id'];
                $points = $row['points'];
                $schoolDivId = $student->getDivIdFromStudentId($studentId);
                $schoolDivName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);

                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = "";
                } else {
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                    $studentImageLink = "";
                }

                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);

                array_push($responseListOfQuizSchoolTop50SubjectLeaderboardList, array(
                    '1' => $schoolDivName,
                    '2' => getOrdinalSuffix($rank),
                    '3' => $points,
                    '4' => $studentUserPrimeId,
                    '5' => $studentId,
                    '6' => $studentUserSubAccountType,
                    '7' => $studentName,
                    '8' => $studentHasImage,
                    '9' => $studentImageLink,
                    'a' => $studentAbb
                ));
                $rank++;
            }

            /* Aayaa Top 50 */
            $rank = 1;
            $queryListOfQuizAppTop50SubjectLeaderboardList = "select student_id, points 
            from quiz_subject_leaderboard where subject_id = $subjectId 
            and is_expired = $isExpired and is_deleted = $isDeleted order by points desc limit 50;";
            $resultListOfQuizAppTop50SubjectLeaderboardList = mysqli_query($this->con,
                $queryListOfQuizAppTop50SubjectLeaderboardList);
            $responseListOfQuizAppTop50SubjectLeaderboardList = array();
            while ($row = mysqli_fetch_array($resultListOfQuizAppTop50SubjectLeaderboardList)) {
                $studentId = $row['student_id'];
                $points = $row['points'];
                $schoolId = $student->getSchoolIdFromStudentId($studentId);
                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentUserPrimeId = 0;

                array_push($responseListOfQuizAppTop50SubjectLeaderboardList, array(
                    '1' => $schoolTitle,
                    '2' => getOrdinalSuffix($rank),
                    '3' => $points,
                    '4' => $studentUserPrimeId,
                    '5' => $studentId,
                    '6' => $studentUserSubAccountType,
                    '7' => $studentName,
                    '8' => $studentHasImage,
                    '9' => $studentImageLink,
                    'a' => $studentAbb
                ));
                $rank++;
            }

            /* Your class rank */
            if ($this->userExistsQuizSubjectLeaderboard($userAccountId, $subjectId)) {
                $quizSubjectLeaderboardId = $this->getQuizSubjectLeaderboardIdFromStudentIdAndSubjectId($userAccountId, $subjectId);
                $lastPlayedRank = $this->getLastPlayedFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
                $points = $this->getPointsFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);

                array_push($responseListOfQuizYourSchoolClassRank, array(
                    '1' => getOrdinalSuffix($lastPlayedRank),
                    '2' => $points
                ));

                /* Your aayaa rank */
                $appSubjectRank = $this->getAppSubjectRankFromSubjectIdAndQuizSubjectLeaderboardId($subjectId, $quizSubjectLeaderboardId);
                array_push($responseListOfQuizYourAppRank, array(
                    '1' => getOrdinalSuffix($appSubjectRank),
                    '2' => $points
                ));
            } else {

                array_push($responseListOfQuizYourSchoolClassRank, array(
                    '1' => "NA",
                    '2' => 0
                ));

                array_push($responseListOfQuizYourAppRank, array(
                    '1' => "NA",
                    '2' => 0
                ));
            }

            $json = array('1' => $responseListOfQuizYourSchoolClassRank,
                '2' => $responseListOfQuizYourAppRank,
                '3' => $responseListOfQuizSchoolTop50SubjectLeaderboardList,
                '4' => $responseListOfQuizAppTop50SubjectLeaderboardList);
            return $json;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function submitQuestionUsed($quizDatabaseId)
    {
        if ($this->addUsedCountFromQuizDatabaseId($quizDatabaseId)) {
            $this->recalculateDifficultyAndSetIt($quizDatabaseId);
            return true;
        } else {
            return false;
        }
    }

    public function submitCorrectAnswer($quizDatabaseId)
    {
        if ($this->addCorrectlyAnsweredCountFromQuizDatabaseId($quizDatabaseId)) {
            $this->recalculateDifficultyAndSetIt($quizDatabaseId);
            return true;
        } else {
            return false;
        }
    }

    public function submitFinalScore($subjectId, $userAccountId, $finalScore)
    {
        $todayDate = getTodayDate();

        $week = new DateTime($todayDate);
        $week = (int)$week->format('W');

        $year = new DateTime($todayDate);
        $year = (int)$year->format('Y');

        if ($this->userExistsQuizSubjectLeaderboard($userAccountId, $subjectId)) {
            $quizSubjectLeaderboardId = $this->getQuizSubjectLeaderboardIdFromStudentIdAndSubjectId($userAccountId, $subjectId);
            if ($this->submitSubjectScoreToSubjectLeaderboard($quizSubjectLeaderboardId, $finalScore)) {
                if ($this->checkSubmitOverallLeaderboard($finalScore, $userAccountId)) {
                    $this->setSubjectQuizDifficultyGradient($subjectId, $finalScore);
                    $this->handleWeeklyScoreTable($subjectId, $userAccountId, $finalScore, $week, $year);
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } else {
            if ($this->createUserQuizSubjectLeaderboard($userAccountId, $subjectId)) {
                $quizSubjectLeaderboardId = $this->getQuizSubjectLeaderboardIdFromStudentIdAndSubjectId($userAccountId, $subjectId);
                if ($this->submitSubjectScoreToSubjectLeaderboard($quizSubjectLeaderboardId, $finalScore)) {
                    if ($this->checkSubmitOverallLeaderboard($finalScore, $userAccountId)) {
                        $this->setSubjectQuizDifficultyGradient($subjectId, $finalScore);
                        $this->handleWeeklyScoreTable($subjectId, $userAccountId, $finalScore, $week, $year);
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    public function handleWeeklyScoreTable($subjectId, $userAccountId, $finalScore, $week, $year)
    {
        if ($this->userExistsQuizSubjectWeeklyLeaderboard($userAccountId, $subjectId, $year, $week)) {
            $quizSubjectWeeklyLeaderboard = $this->getQuizSubjectWeeklyLeaderboardIdFromStudentIdAndSubjectId($userAccountId, $subjectId, $year, $week);
            $this->submitScoreToSubjectWeeklyLeaderboard($finalScore, $quizSubjectWeeklyLeaderboard);
        } else {
            if ($this->createUserQuizSubjectWeeklyLeaderboard($subjectId, $userAccountId, $week, $year)) {
                $quizSubjectWeeklyLeaderboard = $this->getQuizSubjectWeeklyLeaderboardIdFromStudentIdAndSubjectId($userAccountId, $subjectId, $year, $week);
                $this->submitScoreToSubjectWeeklyLeaderboard($finalScore, $quizSubjectWeeklyLeaderboard);
            }
        }

        if ($this->userExistsQuizOverallWeeklyLeaderboard($userAccountId, $year, $week)) {
            $quizOverallWeeklyLeaderboard = $this->getQuizOverallWeeklyLeaderboardIdFromStudentId($userAccountId, $year, $week);
            $this->submitScoreToOverallWeeklyLeaderboard($finalScore, $quizOverallWeeklyLeaderboard);
        } else {
            if ($this->createUserQuizOverallWeeklyLeaderboard($userAccountId, $week, $year)) {
                $quizOverallWeeklyLeaderboard = $this->getQuizOverallWeeklyLeaderboardIdFromStudentId($userAccountId, $year, $week);
                $this->submitScoreToOverallWeeklyLeaderboard($finalScore, $quizOverallWeeklyLeaderboard);
            }
        }
    }

    public function getSubjectQuiz($subjectId)
    {
        try {
            $quiz = new quiz();
            $responseListOfSubjectQuiz = array();
            for ($x = 0; $x <= 9; $x++) {

                switch ($x) {
                    case 0: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow10FromSubjectId($subjectId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        }
                    }
                        break;

                    case 1: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow20FromSubjectId($subjectId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        }
                    }
                        break;

                    case 2: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow30FromSubjectId($subjectId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        }
                    }
                        break;

                    case 3: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow40FromSubjectId($subjectId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        }
                    }
                        break;

                    case 4: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow50FromSubjectId($subjectId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        }
                    }
                        break;

                    case 5: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow60FromSubjectId($subjectId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        }
                    }
                        break;

                    case 6: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow70FromSubjectId($subjectId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        }
                    }
                        break;

                    case 7: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow80FromSubjectId($subjectId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        }
                    }
                        break;

                    case 8: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow90FromSubjectId($subjectId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        }
                    }
                        break;

                    case 9: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow100FromSubjectId($subjectId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        }
                    }
                        break;

                    default: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow10FromSubjectId($subjectId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromSubjectId($subjectId);
                        }
                    }
                        break;
                }

                $questionHasText = $this->getQuestionHasTextFromQuizDatabaseId($quizDatabaseId);
                if ($questionHasText > 0) {
                    $question = $this->getQuestionFromQuizDatabaseId($quizDatabaseId);
                } else {
                    $question = "";
                }

                $questionHasImage = $this->getQuestionHasImageFromQuizDatabaseId($quizDatabaseId);
                if ($questionHasImage > 0) {
                    $questionImageLink = $this->getQuestionImageLinkFromQuizDatabaseId($quizDatabaseId);
                } else {
                    $questionImageLink = "";
                }

                $numberOfOptions = $this->getNumberOfOptionsFromQuizDatabaseId($quizDatabaseId);
                $optionA = $this->getOptionAFromQuizDatabaseId($quizDatabaseId);
                $optionB = $this->getOptionBFromQuizDatabaseId($quizDatabaseId);
                $optionC = $this->getOptionCFromQuizDatabaseId($quizDatabaseId);
                $optionD = $this->getOptionDFromQuizDatabaseId($quizDatabaseId);
                $optionAIsAnswer = $this->getOptionAIsAnswerFromQuizDatabaseId($quizDatabaseId);
                $optionBIsAnswer = $this->getOptionBIsAnswerFromQuizDatabaseId($quizDatabaseId);
                $optionCIsAnswer = $this->getOptionCIsAnswerFromQuizDatabaseId($quizDatabaseId);
                $optionDIsAnswer = $this->getOptionDIsAnswerFromQuizDatabaseId($quizDatabaseId);

                array_push($responseListOfSubjectQuiz, array(
                    '1' => $quizDatabaseId,
                    '2' => $questionHasText,
                    '3' => $question,
                    '4' => $questionHasImage,
                    '5' => $questionImageLink,
                    '6' => $numberOfOptions,
                    '7' => $optionA,
                    '8' => $optionB,
                    '9' => $optionC,
                    'a' => $optionD,
                    'b' => $optionAIsAnswer,
                    'c' => $optionBIsAnswer,
                    'd' => $optionCIsAnswer,
                    'e' => $optionDIsAnswer
                ));
            }

            $quizDifficultyGradient = $this->getQuizDifficultyGradientFromSubjectId($subjectId);

            if (isset($responseListOfSubjectQuiz)) {
                $json = array('1' => $responseListOfSubjectQuiz,
                    '2' => $quizDifficultyGradient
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

    public function getChapterQuiz($chapterId)
    {
        $chapter = new chapter();
        $quiz = new quiz();
        $subjectId = $chapter->getSubjectIdFromChapterId($chapterId);

        try {
            $responseListOfChapterQuiz = array();
            for ($x = 0; $x <= 9; $x++) {

                switch ($x) {
                    case 0: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow10FromSubjectAndChapterId($subjectId, $chapterId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        }
                    }
                        break;

                    case 1: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow20FromSubjectAndChapterId($subjectId, $chapterId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        }
                    }
                        break;

                    case 2: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow30FromSubjectAndChapterId($subjectId, $chapterId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        }
                    }
                        break;

                    case 3: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow40FromSubjectAndChapterId($subjectId, $chapterId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        }
                    }
                        break;

                    case 4: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow50FromSubjectAndChapterId($subjectId, $chapterId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        }
                    }
                        break;

                    case 5: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow60FromSubjectAndChapterId($subjectId, $chapterId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        }
                    }
                        break;

                    case 6: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow70FromSubjectAndChapterId($subjectId, $chapterId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        }
                    }
                        break;

                    case 7: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow80FromSubjectAndChapterId($subjectId, $chapterId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        }
                    }
                        break;

                    case 8: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow90FromSubjectAndChapterId($subjectId, $chapterId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        }
                    }
                        break;

                    case 9: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow100FromSubjectAndChapterId($subjectId, $chapterId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        }
                    }
                        break;

                    default: {
                        $quizDatabaseId = $this->getQuizDatabaseIdRangeBelow10FromSubjectAndChapterId($subjectId, $chapterId);
                        if (is_null($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        } else if (is_bool($quizDatabaseId)) {
                            $quizDatabaseId = $quiz->getRandomQuizDatabaseIdFromChapterId($chapterId);
                        }
                    }
                        break;
                }

                $questionHasText = $this->getQuestionHasTextFromQuizDatabaseId($quizDatabaseId);
                if ($questionHasText > 0) {
                    $question = $this->getQuestionFromQuizDatabaseId($quizDatabaseId);
                } else {
                    $question = "";
                }

                $questionHasImage = $this->getQuestionHasImageFromQuizDatabaseId($quizDatabaseId);
                if ($questionHasImage > 0) {
                    $questionImageLink = $this->getQuestionImageLinkFromQuizDatabaseId($quizDatabaseId);
                } else {
                    $questionImageLink = "";
                }

                $numberOfOptions = $this->getNumberOfOptionsFromQuizDatabaseId($quizDatabaseId);
                $optionA = $this->getOptionAFromQuizDatabaseId($quizDatabaseId);
                $optionB = $this->getOptionBFromQuizDatabaseId($quizDatabaseId);
                $optionC = $this->getOptionCFromQuizDatabaseId($quizDatabaseId);
                $optionD = $this->getOptionDFromQuizDatabaseId($quizDatabaseId);
                $optionAIsAnswer = $this->getOptionAIsAnswerFromQuizDatabaseId($quizDatabaseId);
                $optionBIsAnswer = $this->getOptionBIsAnswerFromQuizDatabaseId($quizDatabaseId);
                $optionCIsAnswer = $this->getOptionCIsAnswerFromQuizDatabaseId($quizDatabaseId);
                $optionDIsAnswer = $this->getOptionDIsAnswerFromQuizDatabaseId($quizDatabaseId);

                array_push($responseListOfChapterQuiz, array(
                    '1' => $quizDatabaseId,
                    '2' => $questionHasText,
                    '3' => $question,
                    '4' => $questionHasImage,
                    '5' => $questionImageLink,
                    '6' => $numberOfOptions,
                    '7' => $optionA,
                    '8' => $optionB,
                    '9' => $optionC,
                    'a' => $optionD,
                    'b' => $optionAIsAnswer,
                    'c' => $optionBIsAnswer,
                    'd' => $optionCIsAnswer,
                    'e' => $optionDIsAnswer
                ));
            }

            $quizDifficultyGradient = $this->getQuizDifficultyGradientFromChapterId($subjectId);

            if (isset($responseListOfChapterQuiz)) {
                $json = array('1' => $responseListOfChapterQuiz,
                    '2' => $quizDifficultyGradient);
                return $json;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setUsedCountFromQuizDatabaseId($usedCount, $quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_database SET used_count = ?,date_modified = ? 
            WHERE quiz_database.quiz_database_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $usedCount, $dateModified, $quizDatabaseId);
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

    private function addUsedCountFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_database SET used_count = (used_count + 1),date_modified = ? 
            WHERE quiz_database.quiz_database_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $quizDatabaseId);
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

    private function addCorrectlyAnsweredCountFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_database SET correctly_answered_count = (correctly_answered_count + 1),date_modified = ? 
            WHERE quiz_database.quiz_database_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $quizDatabaseId);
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

    private function addSchoolRankNumberOneStreakFromQuizOverallLeaderboardId($quizOverallLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_overall_leaderboard SET school_rank_number_one_streak = (school_rank_number_one_streak + 1),date_modified = ? 
            WHERE quiz_overall_leaderboard.quiz_overall_leaderboard_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $quizOverallLeaderboardId);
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

    private function addAppRankNumberOneStreakFromQuizOverallLeaderboardId($quizOverallLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_overall_leaderboard SET app_rank_number_one_streak = (app_rank_number_one_streak + 1),date_modified = ? 
            WHERE quiz_overall_leaderboard.quiz_overall_leaderboard_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $quizOverallLeaderboardId);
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

    private function addSchoolRankNumberOneStreakFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_subject_leaderboard SET school_rank_number_one_streak = (school_rank_number_one_streak + 1),date_modified = ? 
            WHERE quiz_subject_leaderboard.quiz_subject_leaderboard_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $quizSubjectLeaderboardId);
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

    private function addAppRankNumberOneStreakFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_subject_leaderboard SET app_rank_number_one_streak = (app_rank_number_one_streak + 1),date_modified = ? 
            WHERE quiz_subject_leaderboard.quiz_subject_leaderboard_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("si", $dateModified, $quizSubjectLeaderboardId);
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

    public function submitChapterFinalScore($chapterId, $subjectId, $userAccountId, $finalScore)
    {
        if ($this->userExistsQuizSubjectLeaderboard($userAccountId, $subjectId)) {
            $quizSubjectLeaderboardId = $this->getQuizSubjectLeaderboardIdFromStudentIdAndSubjectId($userAccountId, $subjectId);
            if ($this->submitSubjectScoreToSubjectLeaderboard($quizSubjectLeaderboardId, $finalScore)) {
                if ($this->checkSubmitOverallLeaderboard($finalScore, $userAccountId)) {
                    $this->setChapterQuizDifficultyGradient($chapterId, $finalScore);
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } else {
            if ($this->createUserQuizSubjectLeaderboard($userAccountId, $subjectId)) {
                $quizSubjectLeaderboardId = $this->getQuizSubjectLeaderboardIdFromStudentIdAndSubjectId($userAccountId, $subjectId);
                if ($this->submitSubjectScoreToSubjectLeaderboard($quizSubjectLeaderboardId, $finalScore)) {
                    if ($this->checkSubmitOverallLeaderboard($finalScore, $userAccountId)) {
                        $this->setChapterQuizDifficultyGradient($chapterId, $finalScore);
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    private function getQuizDifficultyGradientFromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_difficulty_gradient FROM subjects WHERE subject_id= ?;");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $stmt->bind_result($quizDifficultyGradient);
                $stmt->fetch();
                $stmt->close();
                return $quizDifficultyGradient;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDifficultyGradientFromChapterId($chapterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_difficulty_gradient FROM chapters WHERE chapter_id= ?;");
            $stmt->bind_param("i", $chapterId);
            if ($stmt->execute()) {
                $stmt->bind_result($quizDifficultyGradient);
                $stmt->fetch();
                $stmt->close();
                return $quizDifficultyGradient;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuestionHasTextFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT question_has_text FROM quiz_database WHERE quiz_database_id= ?;");
            $stmt->bind_param("i", $quizDatabaseId);
            if ($stmt->execute()) {
                $stmt->bind_result($questionHasText);
                $stmt->fetch();
                $stmt->close();
                return $questionHasText;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuestionHasImageFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT question_has_image FROM quiz_database WHERE quiz_database_id= ?;");
            $stmt->bind_param("i", $quizDatabaseId);
            if ($stmt->execute()) {
                $stmt->bind_result($questionHasImage);
                $stmt->fetch();
                $stmt->close();
                return $questionHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuestionImageLinkFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT question_image_link FROM quiz_database WHERE quiz_database_id= ?;");
            $stmt->bind_param("i", $quizDatabaseId);
            if ($stmt->execute()) {
                $stmt->bind_result($questionImageLink);
                $stmt->fetch();
                $stmt->close();
                return $questionImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getUsedCountFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT used_count FROM quiz_database WHERE quiz_database_id= ?;");
            $stmt->bind_param("i", $quizDatabaseId);
            if ($stmt->execute()) {
                $stmt->bind_result($usedCount);
                $stmt->fetch();
                $stmt->close();
                return $usedCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCorrectlyAnsweredCountFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT correctly_answered_count FROM quiz_database WHERE quiz_database_id= ?;");
            $stmt->bind_param("i", $quizDatabaseId);
            if ($stmt->execute()) {
                $stmt->bind_result($correctlyAnsweredCount);
                $stmt->fetch();
                $stmt->close();
                return $correctlyAnsweredCount;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getDifficultyFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT difficulty FROM quiz_database WHERE quiz_database_id= ?;");
            $stmt->bind_param("i", $quizDatabaseId);
            if ($stmt->execute()) {
                $stmt->bind_result($difficulty);
                $stmt->fetch();
                $stmt->close();
                return $difficulty;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setDifficultyFromQuizDatabaseId($difficulty, $quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_database SET difficulty = ?, date_modified = ? 
            WHERE quiz_database.quiz_database_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $difficulty, $dateModified, $quizDatabaseId);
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

    public function manageContentListOfQuizzes($isDeleted)
    {
        try {
            $queryListOfQuizzes = "SELECT quiz_database_id, question, question_has_text, question_image_link, 
            question_has_image, number_of_options, used_count, correctly_answered_count, chapter_id, subject_id,
            date_created FROM quiz_database where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfQuizzes = array();
            $subject = new subject();
            $chapter = new chapter();

            $resultListOfQuizzes = mysqli_query($this->con, $queryListOfQuizzes);
            while ($row = mysqli_fetch_array($resultListOfQuizzes)) {

                $quizDatabaseId = $row['quiz_database_id'];
                $quizDatabaseQuestion = $row['question'];
                $quizDatabaseQuestionHasText = $row['question_has_text'];
                $quizDatabaseQuestionImageLink = $row['question_image_link'];
                $quizDatabaseQuestionHasImage = $row['question_has_image'];

                $quizDatabaseNumberOfOptions = $row['number_of_options'];

                $usedCount = $row['used_count'];
                $correctlyAnsweredCount = $row['correctly_answered_count'];

                $chapterId = $row['chapter_id'];
                $chapterName = $chapter->getChapterTitleFromChapterId($chapterId);

                $subjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');

                array_push($responseListOfQuizzes, array(
                    '1' => $quizDatabaseId,
                    '2' => $quizDatabaseQuestion,
                    '3' => $quizDatabaseQuestionHasText,
                    '4' => $quizDatabaseQuestionImageLink,
                    '5' => $quizDatabaseQuestionHasImage,

                    '6' => $quizDatabaseNumberOfOptions,

                    '7' => $usedCount,
                    '8' => $correctlyAnsweredCount,

                    '9' => $subjectName,

                    'a' => $chapterName,
                    'b' => $dateCreated
                ));
            }

            if (isset($responseListOfQuizzes)) {
                return $responseListOfQuizzes;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuestionFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT question FROM quiz_database WHERE quiz_database_id= ?;");
            $stmt->bind_param("i", $quizDatabaseId);
            if ($stmt->execute()) {
                $stmt->bind_result($question);
                $stmt->fetch();
                $stmt->close();
                return $question;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfOptionsFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_options FROM quiz_database WHERE quiz_database_id= ?;");
            $stmt->bind_param("i", $quizDatabaseId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfOptions);
                $stmt->fetch();
                $stmt->close();
                return $numberOfOptions;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getOptionAFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT option_a FROM quiz_database WHERE quiz_database_id= ?;");
            $stmt->bind_param("i", $quizDatabaseId);
            if ($stmt->execute()) {
                $stmt->bind_result($optionA);
                $stmt->fetch();
                $stmt->close();
                return $optionA;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getOptionBFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT option_b FROM quiz_database WHERE quiz_database_id= ?;");
            $stmt->bind_param("i", $quizDatabaseId);
            if ($stmt->execute()) {
                $stmt->bind_result($optionB);
                $stmt->fetch();
                $stmt->close();
                return $optionB;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getOptionCFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT option_c FROM quiz_database WHERE quiz_database_id= ?;");
            $stmt->bind_param("i", $quizDatabaseId);
            if ($stmt->execute()) {
                $stmt->bind_result($optionC);
                $stmt->fetch();
                $stmt->close();
                return $optionC;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getOptionDFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT option_d FROM quiz_database WHERE quiz_database_id= ?;");
            $stmt->bind_param("i", $quizDatabaseId);
            if ($stmt->execute()) {
                $stmt->bind_result($optionD);
                $stmt->fetch();
                $stmt->close();
                return $optionD;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getOptionAIsAnswerFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT option_a_is_answer FROM quiz_database WHERE quiz_database_id= ?;");
            $stmt->bind_param("i", $quizDatabaseId);
            if ($stmt->execute()) {
                $stmt->bind_result($optionAIsAnswer);
                $stmt->fetch();
                $stmt->close();
                return $optionAIsAnswer;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getOptionBIsAnswerFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT option_b_is_answer FROM quiz_database WHERE quiz_database_id= ?;");
            $stmt->bind_param("i", $quizDatabaseId);
            if ($stmt->execute()) {
                $stmt->bind_result($optionBIsAnswer);
                $stmt->fetch();
                $stmt->close();
                return $optionBIsAnswer;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getOptionCIsAnswerFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT option_c_is_answer FROM quiz_database WHERE quiz_database_id= ?;");
            $stmt->bind_param("i", $quizDatabaseId);
            if ($stmt->execute()) {
                $stmt->bind_result($optionCIsAnswer);
                $stmt->fetch();
                $stmt->close();
                return $optionCIsAnswer;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getOptionDIsAnswerFromQuizDatabaseId($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT option_d_is_answer FROM quiz_database WHERE quiz_database_id= ?;");
            $stmt->bind_param("i", $quizDatabaseId);
            if ($stmt->execute()) {
                $stmt->bind_result($optionDIsAnswer);
                $stmt->fetch();
                $stmt->close();
                return $optionDIsAnswer;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function recalculateDifficultyAndSetIt($quizDatabaseId)
    {
        try {
            $usedCount = $this->getUsedCountFromQuizDatabaseId($quizDatabaseId);
            if ($usedCount > 10) {
                $correctlyAnsweredCount = $this->getCorrectlyAnsweredCountFromQuizDatabaseId($quizDatabaseId);
                if ($usedCount >= $correctlyAnsweredCount) {
                    $difficulty = $this->getDifficultyFromQuizDatabaseId($quizDatabaseId);
                    $newDifficulty = round(((100 - (($correctlyAnsweredCount / $usedCount) * 100)) + $difficulty) / 2);
                    if ($this->setDifficultyFromQuizDatabaseId($newDifficulty, $quizDatabaseId)) {
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    if ($this->setUsedCountFromQuizDatabaseId($correctlyAnsweredCount, $quizDatabaseId)) {
                        return true;
                    } else {
                        return false;
                    }
                }
            } else {
                return true;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow10FromSubjectAndChapterId($subjectId, $chapterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 0 AND 10) AND is_deleted = 0 
            AND subject_id = ? AND chapter_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("ii", $subjectId, $chapterId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow20FromSubjectAndChapterId($subjectId, $chapterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 11 AND 20) AND is_deleted = 0 
            AND subject_id = ? AND chapter_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("ii", $subjectId, $chapterId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow30FromSubjectAndChapterId($subjectId, $chapterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 21 AND 30) AND is_deleted = 0 
            AND subject_id = ? AND chapter_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("ii", $subjectId, $chapterId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow40FromSubjectAndChapterId($subjectId, $chapterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 31 AND 40) AND is_deleted = 0 
            AND subject_id = ? AND chapter_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("ii", $subjectId, $chapterId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow50FromSubjectAndChapterId($subjectId, $chapterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 41 AND 50) AND is_deleted = 0 
            AND subject_id = ? AND chapter_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("ii", $subjectId, $chapterId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow60FromSubjectAndChapterId($subjectId, $chapterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 51 AND 60) AND is_deleted = 0 
            AND subject_id = ? AND chapter_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("ii", $subjectId, $chapterId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow70FromSubjectAndChapterId($subjectId, $chapterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 61 AND 70) AND is_deleted = 0 
            AND subject_id = ? AND chapter_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("ii", $subjectId, $chapterId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow80FromSubjectAndChapterId($subjectId, $chapterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 71 AND 80) AND is_deleted = 0 
            AND subject_id = ? AND chapter_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("ii", $subjectId, $chapterId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow90FromSubjectAndChapterId($subjectId, $chapterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 81 AND 90) AND is_deleted = 0 AND subject_id = ? AND chapter_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("ii", $subjectId, $chapterId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow100FromSubjectAndChapterId($subjectId, $chapterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 91 AND 100) AND is_deleted = 0 AND subject_id = ? AND chapter_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("ii", $subjectId, $chapterId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getRandomQuizDatabaseIdFromChapterId($chapterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE is_deleted = 0 AND chapter_id = ? ORDER BY RAND() LIMIT 1;");
            $stmt->bind_param("i", $chapterId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getRandomQuizDatabaseIdFromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE is_deleted = 0 AND subject_id = ? ORDER BY RAND() LIMIT 1;");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow10FromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 0 AND 10) 
            AND is_deleted = 0 AND subject_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow20FromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 11 AND 20) 
            AND is_deleted = 0 AND subject_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow30FromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 21 AND 30) 
            AND is_deleted = 0 AND subject_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow40FromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 31 AND 40) 
            AND is_deleted = 0 AND subject_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow50FromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 41 AND 50) 
            AND is_deleted = 0 AND subject_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow60FromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 51 AND 60) 
            AND is_deleted = 0 AND subject_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow70FromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 61 AND 70) 
            AND is_deleted = 0 AND subject_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow80FromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 71 AND 80) 
            AND is_deleted = 0 AND subject_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow90FromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 81 AND 90) 
            AND is_deleted = 0 AND subject_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizDatabaseIdRangeBelow100FromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_database_id FROM quiz_database WHERE (difficulty BETWEEN 91 AND 100) 
            AND is_deleted = 0 AND subject_id = ? ORDER BY used_count ASC LIMIT 1;");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $quizDatabaseId = $stmt->get_result()->fetch_object()->quiz_database_id;
                $stmt->close();
                return $quizDatabaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function userExistsQuizSubjectLeaderboard($userAccountId, $subjectId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT quiz_subject_leaderboard_id FROM quiz_subject_leaderboard WHERE subject_id = ? AND student_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $subjectId, $userAccountId, $isDeleted);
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

    private function userExistsQuizOverallLeaderboard($userAccountId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT quiz_overall_leaderboard_id FROM quiz_overall_leaderboard WHERE student_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $userAccountId, $isDeleted);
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

    private function getQuizSubjectLeaderboardIdFromStudentIdAndSubjectId($userAccountId, $subjectId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT quiz_subject_leaderboard_id FROM quiz_subject_leaderboard WHERE subject_id = ? AND student_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $subjectId, $userAccountId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($quizSubjectLeaderboardId);
                $stmt->fetch();
                $stmt->close();
                return $quizSubjectLeaderboardId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizOverallLeaderboardIdFromStudentId($userAccountId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT quiz_overall_leaderboard_id FROM quiz_overall_leaderboard WHERE student_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $userAccountId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($quizOverallLeaderboardId);
                $stmt->fetch();
                $stmt->close();
                return $quizOverallLeaderboardId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function userExistsQuizSubjectWeeklyLeaderboard($userAccountId, $subjectId, $year, $week)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT quiz_subject_weekly_leaderboard_id FROM quiz_subject_weekly_leaderboard WHERE subject_id = ? AND student_id = ? AND is_deleted = ?
            AND year = ? AND week = ?;");
            $stmt->bind_param("iiisi", $subjectId, $userAccountId, $isDeleted, $year, $week);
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

    private function userExistsQuizOverallWeeklyLeaderboard($userAccountId, $year, $week)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT quiz_overall_weekly_leaderboard_id FROM quiz_overall_weekly_leaderboard WHERE student_id = ? AND is_deleted = ?
            AND year = ? AND week = ?;");
            $stmt->bind_param("iisi", $userAccountId, $isDeleted, $year, $week);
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

    private function getQuizSubjectWeeklyLeaderboardIdFromStudentIdAndSubjectId($userAccountId, $subjectId, $year, $week)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT quiz_subject_weekly_leaderboard_id FROM quiz_subject_weekly_leaderboard WHERE subject_id = ? AND student_id = ? AND is_deleted = ?
            AND year = ? AND week = ?;");
            $stmt->bind_param("iiisi", $subjectId, $userAccountId, $isDeleted, $year, $week);
            if ($stmt->execute()) {
                $stmt->bind_result($quizSubjectWeeklyLeaderboardId);
                $stmt->fetch();
                $stmt->close();
                return $quizSubjectWeeklyLeaderboardId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getQuizOverallWeeklyLeaderboardIdFromStudentId($userAccountId, $year, $week)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT quiz_overall_weekly_leaderboard_id FROM quiz_overall_weekly_leaderboard WHERE student_id = ? AND is_deleted = ?
            AND year = ? AND week = ?;");
            $stmt->bind_param("iisi", $userAccountId, $isDeleted, $year, $week);
            if ($stmt->execute()) {
                $stmt->bind_result($quizOverallWeeklyLeaderboardId);
                $stmt->fetch();
                $stmt->close();
                return $quizOverallWeeklyLeaderboardId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLastPlayedFromQuizOverallLeaderboardId($quizOverallLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("SELECT last_played_rank FROM quiz_overall_leaderboard WHERE quiz_overall_leaderboard_id = ?;");
            $stmt->bind_param("i", $quizOverallLeaderboardId);
            if ($stmt->execute()) {
                $stmt->bind_result($lastPlayedRank);
                $stmt->fetch();
                $stmt->close();
                return $lastPlayedRank;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getLastPlayedFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("SELECT last_played_rank FROM quiz_subject_leaderboard WHERE quiz_subject_leaderboard_id = ?;");
            $stmt->bind_param("i", $quizSubjectLeaderboardId);
            if ($stmt->execute()) {
                $stmt->bind_result($lastPlayedRank);
                $stmt->fetch();
                $stmt->close();
                return $lastPlayedRank;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function submitSubjectScoreToSubjectLeaderboard($quizSubjectLeaderboardId, $finalScore)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_subject_leaderboard SET points = points + ?, date_modified = ? 
            WHERE quiz_subject_leaderboard.quiz_subject_leaderboard_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $finalScore, $dateModified, $quizSubjectLeaderboardId);
            if ($stmt->execute()) {
                $stmt->bind_result($result);
                $stmt->fetch();
                $stmt->close();
                $lastPlayedRank = $this->getLastPlayedFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
                $this->resetLastPlayedRankFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
                $newLastPlayedRank = $this->getLastPlayedFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);

                if (($newLastPlayedRank >= 10) and ($lastPlayedRank != $newLastPlayedRank)) {
                    $this->notifyTop11ButPlayerRankOfNewRankingSubject($quizSubjectLeaderboardId, $newLastPlayedRank);
                } else {
                    if ($lastPlayedRank != $newLastPlayedRank) {
                        $oneRankLower = $newLastPlayedRank + 1;
                        $oneRankHigher = $newLastPlayedRank - 1;

                        $this->notifyLowerRankPlayerOfRankClimb($oneRankLower, $quizSubjectLeaderboardId);
                        $this->notifyUpperRankPlayerOfRankCatchUp($oneRankHigher, $quizSubjectLeaderboardId);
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

    private function getStudentIdFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM quiz_subject_leaderboard WHERE quiz_subject_leaderboard_id=?;");
            $stmt->bind_param("i", $quizSubjectLeaderboardId);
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

    private function getSubjectIdFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_id FROM quiz_subject_leaderboard WHERE quiz_subject_leaderboard_id=?;");
            $stmt->bind_param("i", $quizSubjectLeaderboardId);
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

    private function getSchoolClassIdFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_class_id FROM quiz_subject_leaderboard WHERE quiz_subject_leaderboard_id = ?;");
            $stmt->bind_param("i", $quizSubjectLeaderboardId);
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

    private function setLastPlayedRankFromQuizSubjectLeaderboardId($lastPlayedRank, $quizSubjectLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_subject_leaderboard SET last_played_rank = ?, date_modified = ? 
            WHERE quiz_subject_leaderboard.quiz_subject_leaderboard_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $lastPlayedRank, $dateModified, $quizSubjectLeaderboardId);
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

    private function resetLastPlayedRankFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId)
    {
        $schoolClassId = $this->getSchoolClassIdFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
        $subjectId = $this->getSubjectIdFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
        $isDeleted = 0;
        $isExpired = 0;
        try {
            $queryListOfQuizSubjectLeaderboard = "SELECT quiz_subject_leaderboard_id, last_played_rank FROM quiz_subject_leaderboard where subject_id = $subjectId 
            and is_expired = $isExpired and school_class_id = $schoolClassId and is_deleted = $isDeleted order by points DESC;";
            $resultListOfQuizSubjectLeaderboard = mysqli_query($this->con, $queryListOfQuizSubjectLeaderboard);
            $incrementer = 1;
            while ($row = mysqli_fetch_array($resultListOfQuizSubjectLeaderboard)) {
                $quizSubjectLeaderboardId = $row['quiz_subject_leaderboard_id'];
                $lastPlayedRank = $row['last_played_rank'];
                if ($lastPlayedRank != $incrementer) {
                    $this->setLastPlayedRankFromQuizSubjectLeaderboardId($incrementer, $quizSubjectLeaderboardId);
                }
                $incrementer++;
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function createUserQuizSubjectLeaderboard($userAccountId, $subjectId)
    {
        $student = new student();
        $schoolClassId = $student->getClassIdFromStudentId($userAccountId);
        $points = 0;
        $schoolRankNumberOneStreak = 0;
        $appRankNumberOneStreak = 0;
        $isDeleted = 0;
        $isExpired = 0;
        $lastPlayedRank = 0;
        try {
            $stmt = $this->con->prepare("INSERT INTO quiz_subject_leaderboard (subject_id,student_id,school_class_id,
                points,school_rank_number_one_streak,app_rank_number_one_streak,is_deleted,is_expired,
                last_played_rank,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiiiiiiiiss", $subjectId, $userAccountId, $schoolClassId,
                $points, $schoolRankNumberOneStreak, $appRankNumberOneStreak, $isDeleted, $isExpired,
                $lastPlayedRank, $dateCreated, $dateCreated);
            if ($stmt->execute()) {
                $stmt->close();
                $quizSubjectLeaderboardId = $this->getQuizSubjectLeaderboardIdFromStudentIdAndSubjectId($userAccountId, $subjectId);
                $this->resetLastPlayedRankFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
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

    private function createQuizOverallLeaderboard($userAccountId)
    {
        $student = new student();
        $classes = new classes();
        $schoolClassId = $student->getClassIdFromStudentId($userAccountId);
        $courseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);
        $points = 0;
        $schoolRankNumberOneStreak = 0;
        $appRankNumberOneStreak = 0;
        $isDeleted = 0;
        $isExpired = 0;
        $lastPlayedRank = 0;
        try {
            $stmt = $this->con->prepare("INSERT INTO quiz_overall_leaderboard (course_year_id,student_id,school_class_id,
                points,school_rank_number_one_streak,app_rank_number_one_streak,is_deleted,is_expired,
                last_played_rank,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiiiiiiiiss", $courseYearId, $userAccountId, $schoolClassId,
                $points, $schoolRankNumberOneStreak, $appRankNumberOneStreak, $isDeleted, $isExpired,
                $lastPlayedRank, $dateCreated, $dateCreated);
            if ($stmt->execute()) {
                $stmt->close();
                $quizOverallLeaderboardId = $this->getQuizOverallLeaderboardIdFromStudentId($userAccountId);
                $this->resetLastPlayedRankFromQuizOverallLeaderboardId($quizOverallLeaderboardId);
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

    private function resetLastPlayedRankFromQuizOverallLeaderboardId($quizOverallLeaderboardId)
    {
        $student = new student();
        $classes = new classes();
        $studentId = $this->getStudentIdFromQuizOverallLeaderboardId($quizOverallLeaderboardId);
        $schoolClassId = $student->getClassIdFromStudentId($studentId);
        $courseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);
        $isDeleted = 0;
        $isExpired = 0;

        try {
            $queryListOfQuizOverallLeaderboard = "SELECT quiz_overall_leaderboard_id, last_played_rank FROM quiz_overall_leaderboard where course_year_id = $courseYearId 
            and is_expired = $isExpired and school_class_id = $schoolClassId and is_deleted = $isDeleted order by points DESC;";
            $resultListOfQuizOverallLeaderboard = mysqli_query($this->con, $queryListOfQuizOverallLeaderboard);
            $incrementer = 1;
            while ($row = mysqli_fetch_array($resultListOfQuizOverallLeaderboard)) {
                $quizOverallLeaderboardId = $row['quiz_overall_leaderboard_id'];
                $lastPlayedRank = $row['last_played_rank'];
                if ($lastPlayedRank != $incrementer) {
                    $this->setLastPlayedRankFromQuizOverallLeaderboardId($incrementer, $quizOverallLeaderboardId);
                }
                $incrementer++;
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStudentIdFromQuizOverallLeaderboardId($quizOverallLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM quiz_overall_leaderboard WHERE quiz_overall_leaderboard_id = ?;");
            $stmt->bind_param("i", $quizOverallLeaderboardId);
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

    private function setLastPlayedRankFromQuizOverallLeaderboardId($lastPlayedRank, $quizOverallLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_overall_leaderboard SET last_played_rank = ?, date_modified = ? 
            WHERE quiz_overall_leaderboard.quiz_overall_leaderboard_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $lastPlayedRank, $dateModified, $quizOverallLeaderboardId);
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

    private function checkSubmitOverallLeaderboard($finalScore, $userAccountId)
    {
        $student = new student();
        $classes = new classes();
        $subject = new subject();
        $schoolClassId = $student->getClassIdFromStudentId($userAccountId);
        $courseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);
        $numberOfSubjects = $subject->getNumberOfSubjectsFromCourseYearId($courseYearId);

        if ($this->userExistsQuizOverallLeaderboard($userAccountId)) {
            $quizOverallLeaderboardId = $this->getQuizOverallLeaderboardIdFromStudentId($userAccountId);
            $currentOverallPoints = $this->getPointsFromQuizOverallLeaderboardId($quizOverallLeaderboardId);
            $finalOverallPoints = round(($currentOverallPoints + $finalScore) / 2);
            $this->setPointsFromQuizOverallLeaderboardId($finalOverallPoints, $quizOverallLeaderboardId);
            return true;
        } else {
            if ($this->createQuizOverallLeaderboard($userAccountId)) {
                $quizOverallLeaderboardId = $this->getQuizOverallLeaderboardIdFromStudentId($userAccountId);
                $finalOverallPoints = round($finalScore / $numberOfSubjects);
                $this->setPointsFromQuizOverallLeaderboardId($finalOverallPoints, $quizOverallLeaderboardId);
                return true;
            } else {
                return false;
            }
        }
    }

    private function getPointsFromQuizOverallLeaderboardId($quizOverallLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("SELECT points FROM quiz_overall_leaderboard WHERE quiz_overall_leaderboard_id=?;");
            $stmt->bind_param("i", $quizOverallLeaderboardId);
            if ($stmt->execute()) {
                $stmt->bind_result($points);
                $stmt->fetch();
                $stmt->close();
                return $points;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setPointsFromQuizOverallLeaderboardId($points, $quizOverallLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_overall_leaderboard SET points = ?, date_modified = ? 
            WHERE quiz_overall_leaderboard.quiz_overall_leaderboard_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $points, $dateModified, $quizOverallLeaderboardId);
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

    private function getAppOverallRankFromCourseYearIdAndQuizOverallLeaderboardId($courseYearId, $quizOverallLeaderboardId)
    {
        $isDeleted = 0;
        $isExpired = 0;

        try {
            $queryListOfQuizOverallLeaderboard = "SELECT quiz_overall_leaderboard_id FROM quiz_overall_leaderboard where course_year_id = $courseYearId 
            and is_expired = $isExpired and is_deleted = $isDeleted order by points DESC;";
            $resultListOfQuizOverallLeaderboard = mysqli_query($this->con, $queryListOfQuizOverallLeaderboard);
            $incrementer = 1;
            $appOverallRank = 0;
            while ($row = mysqli_fetch_array($resultListOfQuizOverallLeaderboard)) {
                $quizTempOverallLeaderboardId = $row['quiz_overall_leaderboard_id'];

                if ($quizTempOverallLeaderboardId == $quizOverallLeaderboardId) {
                    $appOverallRank = $incrementer;
                }
                $incrementer++;
            }
            return $appOverallRank;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAppSubjectRankFromSubjectIdAndQuizSubjectLeaderboardId($subjectId, $quizSubjectLeaderboardId)
    {
        $isDeleted = 0;
        $isExpired = 0;
        try {
            $queryListOfQuizSubjectLeaderboard = "SELECT quiz_subject_leaderboard_id FROM quiz_subject_leaderboard where subject_id = $subjectId 
            and is_expired = $isExpired and is_deleted = $isDeleted order by points DESC;";
            $resultListOfQuizSubjectLeaderboard = mysqli_query($this->con, $queryListOfQuizSubjectLeaderboard);
            $incrementer = 1;
            $appSubjectRank = 0;
            while ($row = mysqli_fetch_array($resultListOfQuizSubjectLeaderboard)) {
                $quizTempSubjectLeaderboardId = $row['quiz_subject_leaderboard_id'];

                if ($quizTempSubjectLeaderboardId == $quizSubjectLeaderboardId) {
                    $appSubjectRank = $incrementer;
                }
                $incrementer++;
            }
            return $appSubjectRank;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getPointsFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("SELECT points FROM quiz_subject_leaderboard WHERE quiz_subject_leaderboard_id=?;");
            $stmt->bind_param("i", $quizSubjectLeaderboardId);
            if ($stmt->execute()) {
                $stmt->bind_result($points);
                $stmt->fetch();
                $stmt->close();
                return $points;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setChapterQuizDifficultyGradient($chapterId, $finalScore)
    {
        $quizDifficultyGradient = $this->getQuizDifficultyGradientFromChapterId($chapterId);
        $newQuizDifficultyGradient = ($quizDifficultyGradient + $finalScore) / 2;

        try {
            $stmt = $this->con->prepare("UPDATE chapters SET quiz_difficulty_gradient = ?, date_modified = ? 
            WHERE chapters.chapter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $newQuizDifficultyGradient, $dateModified, $chapterId);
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

    private function setSubjectQuizDifficultyGradient($subjectId, $finalScore)
    {
        $quizDifficultyGradient = $this->getQuizDifficultyGradientFromSubjectId($subjectId);
        $newQuizDifficultyGradient = ($quizDifficultyGradient + $finalScore) / 2;

        try {
            $stmt = $this->con->prepare("UPDATE subjects SET quiz_difficulty_gradient = ?, date_modified = ? 
            WHERE subjects.subject_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $newQuizDifficultyGradient, $dateModified, $subjectId);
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

    private function submitScoreToSubjectWeeklyLeaderboard($finalScore, $quizSubjectWeeklyLeaderboard)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_subject_weekly_leaderboard SET points = points + ?, date_modified = ? 
            WHERE quiz_subject_weekly_leaderboard.quiz_subject_weekly_leaderboard_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $finalScore, $dateModified, $quizSubjectWeeklyLeaderboard);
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

    private function createUserQuizSubjectWeeklyLeaderboard($subjectId, $userAccountId, $week, $year)
    {
        $student = new student();
        $schoolClassId = $student->getClassIdFromStudentId($userAccountId);
        $points = 0;
        $schoolRank = $this->getSchoolSubjectRankFromSubjectIdStudentIdAndSchoolClassId($subjectId, $userAccountId, $schoolClassId);
        $appRank = $this->getAppSubjectRankFromSubjectIdAndStudentId($subjectId, $userAccountId);
        $isDeleted = 0;
        try {
            $stmt = $this->con->prepare("INSERT INTO quiz_subject_weekly_leaderboard (subject_id,student_id,school_class_id,
                points,year,week,is_deleted,app_rank,school_rank,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiiisiiiiss", $subjectId, $userAccountId, $schoolClassId,
                $points, $year, $week, $isDeleted, $appRank, $schoolRank, $dateCreated, $dateCreated);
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

    private function submitScoreToOverallWeeklyLeaderboard($finalScore, $quizOverallWeeklyLeaderboard)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_overall_weekly_leaderboard SET points = points + ?, date_modified = ? 
            WHERE quiz_overall_weekly_leaderboard.quiz_overall_weekly_leaderboard_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $finalScore, $dateModified, $quizOverallWeeklyLeaderboard);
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

    private function createUserQuizOverallWeeklyLeaderboard($userAccountId, $week, $year)
    {
        $student = new student();
        $classes = new classes();
        $schoolClassId = $student->getClassIdFromStudentId($userAccountId);
        $courseYearId = $classes->getCourseYearIdFromClassId($schoolClassId);
        $points = 0;
        $schoolRank = $this->getSchoolOverallRankFromStudentIdAndSchoolClassId($userAccountId, $schoolClassId);;
        $appRank = $this->getAppOverallRankFromCourseYearIdAndStudentId($courseYearId, $userAccountId);;
        $isDeleted = 0;
        try {
            $stmt = $this->con->prepare("INSERT INTO quiz_overall_weekly_leaderboard (course_year_id,student_id,school_class_id,
                points,year,week,app_rank,school_rank,is_deleted,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiiisiiiiss", $courseYearId, $userAccountId, $schoolClassId,
                $points, $year, $week, $appRank, $schoolRank, $isDeleted, $dateCreated, $dateCreated);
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

    private function getSchoolOverallRankFromStudentIdAndSchoolClassId($userAccountId, $schoolClassId)
    {
        $rank = 0;
        $iterator = 0;
        $isDeleted = 0;
        $isExpired = 0;
        $queryListOfOverallLeaderboard = "select student_id from quiz_overall_leaderboard where is_deleted = $isDeleted and 
        school_class_id = $schoolClassId and is_expired = $isExpired order by points desc;";
        $resultListOfOverallLeaderboard = mysqli_query($this->con, $queryListOfOverallLeaderboard);
        while ($row = mysqli_fetch_array($resultListOfOverallLeaderboard)) {
            $iterator++;
            $studentId = $row['student_id'];
            if ($userAccountId == $studentId) {
                $rank = $iterator;
            }
        }
        return $rank;
    }

    private function getAppOverallRankFromCourseYearIdAndStudentId($courseYearId, $userAccountId)
    {
        $rank = 0;
        $iterator = 0;
        $isDeleted = 0;
        $isExpired = 0;
        $queryListOfOverallLeaderboard = "select student_id from quiz_overall_leaderboard where is_deleted = $isDeleted and 
        course_year_id = $courseYearId and is_expired = $isExpired order by points desc;";
        $resultListOfOverallLeaderboard = mysqli_query($this->con, $queryListOfOverallLeaderboard);
        while ($row = mysqli_fetch_array($resultListOfOverallLeaderboard)) {
            $iterator++;
            $studentId = $row['student_id'];
            if ($userAccountId == $studentId) {
                $rank = $iterator;
            }
        }
        return $rank;
    }

    private function getSchoolSubjectRankFromSubjectIdStudentIdAndSchoolClassId($subjectId, $userAccountId, $schoolClassId)
    {
        $rank = 0;
        $iterator = 0;
        $isDeleted = 0;
        $isExpired = 0;
        $queryListOfSubjectLeaderboard = "select student_id from quiz_subject_leaderboard where is_deleted = $isDeleted and 
        subject_id = $subjectId and school_class_id = $schoolClassId and is_expired = $isExpired order by points desc;";
        $resultListOfSubjectLeaderboard = mysqli_query($this->con, $queryListOfSubjectLeaderboard);
        while ($row = mysqli_fetch_array($resultListOfSubjectLeaderboard)) {
            $iterator++;
            $studentId = $row['student_id'];
            if ($userAccountId == $studentId) {
                $rank = $iterator;
            }
        }
        return $rank;
    }

    private function getAppSubjectRankFromSubjectIdAndStudentId($subjectId, $userAccountId)
    {
        $rank = 0;
        $iterator = 0;
        $isDeleted = 0;
        $isExpired = 0;
        $queryListOfSubjectLeaderboard = "select student_id from quiz_subject_leaderboard where is_deleted = $isDeleted and 
        subject_id = $subjectId and is_expired = $isExpired order by points desc;";
        $resultListOfSubjectLeaderboard = mysqli_query($this->con, $queryListOfSubjectLeaderboard);
        while ($row = mysqli_fetch_array($resultListOfSubjectLeaderboard)) {
            $iterator++;
            $studentId = $row['student_id'];
            if ($userAccountId == $studentId) {
                $rank = $iterator;
            }
        }
        return $rank;
    }

    private function setAppRankFromQuizOverallWeeklyLeaderboardId($iterator, $quizOverallWeeklyLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_overall_weekly_leaderboard SET app_rank = ?, date_modified = ? 
            WHERE quiz_overall_weekly_leaderboard.quiz_overall_weekly_leaderboard_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $iterator, $dateModified, $quizOverallWeeklyLeaderboardId);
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

    private function setSchoolRankFromQuizOverallWeeklyLeaderboardId($iterator, $quizOverallWeeklyLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_overall_weekly_leaderboard SET school_rank = ?, date_modified = ? 
            WHERE quiz_overall_weekly_leaderboard.quiz_overall_weekly_leaderboard_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $iterator, $dateModified, $quizOverallWeeklyLeaderboardId);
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

    private function setAppRankFromQuizSubjectWeeklyLeaderboardId($iterator, $quizSubjectWeeklyLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_subject_weekly_leaderboard SET app_rank = ?, date_modified = ? 
            WHERE quiz_subject_weekly_leaderboard.quiz_subject_weekly_leaderboard_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $iterator, $dateModified, $quizSubjectWeeklyLeaderboardId);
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

    private function setSchoolRankFromQuizSubjectWeeklyLeaderboardId($iterator, $quizSubjectWeeklyLeaderboardId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE quiz_subject_weekly_leaderboard SET school_rank = ?, date_modified = ? 
            WHERE quiz_subject_weekly_leaderboard.quiz_subject_weekly_leaderboard_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $iterator, $dateModified, $quizSubjectWeeklyLeaderboardId);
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

    private function checkSchoolSubjectHasRankOne($schoolClassId, $subjectId)
    {
        try {
            $isDeleted = 0;
            $isExpired = 0;
            $stmt = $this->con->prepare("SELECT quiz_subject_leaderboard_id FROM quiz_subject_leaderboard WHERE subject_id = ? AND school_class_id = ? AND is_deleted = ? 
            AND is_expired = ? AND points > 0;");
            $stmt->bind_param("iiii", $subjectId, $schoolClassId, $isDeleted, $isExpired);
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

    private function getSchoolRankOneQuizSubjectLeaderboardIdFromSchoolClassIdAndSubjectId($schoolClassId, $subjectId)
    {
        try {
            $isDeleted = 0;
            $isExpired = 0;
            $queryListOfQuizSubjectLeaderboard = "SELECT quiz_subject_leaderboard_id FROM quiz_subject_leaderboard where subject_id = $subjectId 
            and school_class_id = $schoolClassId and is_expired = $isExpired and is_deleted = $isDeleted order by points DESC;";
            $resultListOfQuizSubjectLeaderboard = mysqli_query($this->con, $queryListOfQuizSubjectLeaderboard);
            $incrementer = 0;
            $resultQuizTempSubjectLeaderboardId = 0;
            while ($row = mysqli_fetch_array($resultListOfQuizSubjectLeaderboard)) {
                $quizTempSubjectLeaderboardId = $row['quiz_subject_leaderboard_id'];
                if ($incrementer == 0) {
                    $resultQuizTempSubjectLeaderboardId = $quizTempSubjectLeaderboardId;
                }
                $incrementer++;
            }
            return $resultQuizTempSubjectLeaderboardId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkSchoolHasRankOne($schoolClassId)
    {
        try {
            $isDeleted = 0;
            $isExpired = 0;
            $stmt = $this->con->prepare("SELECT quiz_overall_leaderboard_id FROM quiz_overall_leaderboard WHERE school_class_id = ? AND is_deleted = ? 
            AND is_expired = ? AND points > 0;");
            $stmt->bind_param("iii", $schoolClassId, $isDeleted, $isExpired);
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

    private function getSchoolRankOneQuizOverallLeaderboardIdFromSchoolClassId($schoolClassId)
    {
        try {
            $isDeleted = 0;
            $isExpired = 0;
            $queryListOfQuizOverallLeaderboard = "SELECT quiz_overall_leaderboard_id FROM quiz_overall_leaderboard where school_class_id = $schoolClassId 
            and is_expired = $isExpired and is_deleted = $isDeleted order by points DESC;";
            $resultListOfQuizOverallLeaderboard = mysqli_query($this->con, $queryListOfQuizOverallLeaderboard);
            $incrementer = 0;
            $resultQuizTempOverallLeaderboardId = 0;
            while ($row = mysqli_fetch_array($resultListOfQuizOverallLeaderboard)) {
                $quizTempOverallLeaderboardId = $row['quiz_overall_leaderboard_id'];
                if ($incrementer == 0) {
                    $resultQuizTempOverallLeaderboardId = $quizTempOverallLeaderboardId;
                }
                $incrementer++;
            }
            return $resultQuizTempOverallLeaderboardId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function manageWeeklyRanking()
    {
        /*
         * Run 5 pm everyday ..
         * check if monday ..
         * if monday take week number ..
         * and finalise week number - 1 ..
         * if weeknumber = 1 ..
         * then finalse year-1,52
         * add to weekly streak
         */
        $todayDate = getTodayDate();
        $dayNumber = new DateTime($todayDate);
        $dayNumber = (int)$dayNumber->format('w');

        if ($dayNumber == 1) {
            $subscription = new subscription();
            $subject = new subject();

            $weekNumber = new DateTime($todayDate);
            $weekNumber = (int)$weekNumber->format('W');
            $weekNumber = $weekNumber - 1;

            $year = new DateTime($todayDate);
            $year = (int)$year->format('Y');

            if ($weekNumber == 0) {
                $weekNumber = 52;
                $year = $year - 1;
            }

            $isDeleted = 0;
            $isExpired = 0;
            $queryListOfCourseYear = "select course_year_id from course_year where is_deleted = $isDeleted;";
            $resultListOfCourseYear = mysqli_query($this->con, $queryListOfCourseYear);
            while ($row = mysqli_fetch_array($resultListOfCourseYear)) {
                $courseYearId = $row['course_year_id'];
                $queryListOfQuizOverallLeaderBoard = "select quiz_overall_leaderboard_id, student_id, app_rank_number_one_streak
                from quiz_overall_leaderboard where is_deleted = $isDeleted 
                and is_expired = $isExpired and course_year_id = $courseYearId order by points desc;";
                $resultListOfQuizOverallLeaderBoard = mysqli_query($this->con, $queryListOfQuizOverallLeaderBoard);
                $iterator = 0;
                while ($row = mysqli_fetch_array($resultListOfQuizOverallLeaderBoard)) {
                    $quizOverallLeaderBoardId = $row['quiz_overall_leaderboard_id'];
                    $studentId = $row['student_id'];
                    $appRankNumberOneStreak = $row['app_rank_number_one_streak'];
                    $iterator++;
                    if ($iterator == 1) {
                        $appRankNumberOneStreak = $appRankNumberOneStreak + 1;
                        $this->addAppRankNumberOneStreakFromQuizOverallLeaderboardId($quizOverallLeaderBoardId);
                        $this->notifyStudentOfOverallCourseYearQuizAppRankOneAndStreakExtension($studentId, $appRankNumberOneStreak);
                    }

                    $quizOverallWeeklyLeaderboardId = $this->getQuizOverallWeeklyLeaderboardIdFromStudentId($studentId, $year, $weekNumber);
                    $this->setAppRankFromQuizOverallWeeklyLeaderboardId($iterator, $quizOverallWeeklyLeaderboardId);
                }

                $queryListOfSchoolClassCourseYear = "select school_class_id, school_id from school_class where course_year_id = $courseYearId and 
                is_class_expired = $isExpired and is_deleted = $isDeleted;";
                $resultListOfSchoolClassCourseYear = mysqli_query($this->con, $queryListOfSchoolClassCourseYear);
                while ($row = mysqli_fetch_array($resultListOfSchoolClassCourseYear)) {
                    $schoolClassId = $row['school_class_id'];
                    $schoolId = $row['school_id'];
                    $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
                    if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
                        $queryListOfQuizOverallLeaderBoard = "select quiz_overall_leaderboard_id, student_id, school_rank_number_one_streak from quiz_overall_leaderboard where is_deleted = $isDeleted 
                        and is_expired = $isExpired and course_year_id = $courseYearId and school_class_id = $schoolClassId
                        order by points desc;";
                        $resultListOfQuizOverallLeaderBoard = mysqli_query($this->con, $queryListOfQuizOverallLeaderBoard);
                        $iterator = 0;
                        while ($row = mysqli_fetch_array($resultListOfQuizOverallLeaderBoard)) {
                            $quizOverallLeaderBoardId = $row['quiz_overall_leaderboard_id'];
                            $studentId = $row['student_id'];
                            $schoolRankNumberOneStreak = $row['school_rank_number_one_streak'];
                            $iterator++;
                            if ($iterator == 1) {
                                $schoolRankNumberOneStreak = $schoolRankNumberOneStreak + 1;
                                $this->addSchoolRankNumberOneStreakFromQuizOverallLeaderboardId($quizOverallLeaderBoardId);
                                $this->notifyStudentOfOverallSchoolClassQuizSchoolRankOneAndStreakExtension($studentId, $schoolRankNumberOneStreak);
                            }

                            $quizOverallWeeklyLeaderboardId = $this->getQuizOverallWeeklyLeaderboardIdFromStudentId($studentId, $year, $weekNumber);
                            $this->setSchoolRankFromQuizOverallWeeklyLeaderboardId($iterator, $quizOverallWeeklyLeaderboardId);
                        }
                    }
                }
            }

            $isDeleted = 0;
            $isExpired = 0;
            $queryListOfSubjects = "select subject_id from subjects where is_deleted = $isDeleted;";
            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $queryListOfQuizSubjectLeaderBoard = "select quiz_subject_leaderboard_id, student_id, app_rank_number_one_streak from quiz_subject_leaderboard where is_deleted = $isDeleted 
                and is_expired = $isExpired and subject_id = $subjectId order by points desc;";
                $resultListOfQuizSubjectLeaderBoard = mysqli_query($this->con, $queryListOfQuizSubjectLeaderBoard);
                $iterator = 0;
                while ($row = mysqli_fetch_array($resultListOfQuizSubjectLeaderBoard)) {
                    $quizSubjectLeaderBoardId = $row['quiz_subject_leaderboard_id'];
                    $studentId = $row['student_id'];
                    $appRankNumberOneStreak = $row['app_rank_number_one_streak'];
                    $iterator++;
                    if ($iterator == 1) {
                        $appRankNumberOneStreak = $appRankNumberOneStreak + 1;
                        $this->addAppRankNumberOneStreakFromQuizSubjectLeaderboardId($quizSubjectLeaderBoardId);
                        $this->notifyStudentOfSubjectCourseYearQuizAppRankOneAndStreakExtension($subjectId, $studentId, $appRankNumberOneStreak);
                    }

                    $quizSubjectWeeklyLeaderboardId = $this->getQuizSubjectWeeklyLeaderboardIdFromStudentIdAndSubjectId($studentId, $subjectId, $year, $weekNumber);
                    $this->setAppRankFromQuizSubjectWeeklyLeaderboardId($iterator, $quizSubjectWeeklyLeaderboardId);
                }

                $courseYearId = $subject->getCourseYearIdFromSubjectId($subjectId);
                $queryListOfSchoolClass = "select school_class_id, school_id from school_class where course_year_id = $courseYearId and 
                is_class_expired = $isExpired and is_deleted = $isDeleted;";
                $resultListOfSchoolClass = mysqli_query($this->con, $queryListOfSchoolClass);
                while ($row = mysqli_fetch_array($resultListOfSchoolClass)) {
                    $schoolClassId = $row['school_class_id'];
                    $schoolId = $row['school_id'];
                    $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
                    if ($subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId) > 0) {
                        $queryListOfQuizSubjectLeaderBoard = "select quiz_subject_leaderboard_id, student_id, school_rank_number_one_streak from quiz_subject_leaderboard where is_deleted = $isDeleted 
                        and is_expired = $isExpired and subject_id = $subjectId and school_class_id = $schoolClassId
                        order by points desc;";
                        $resultListOfQuizSubjectLeaderBoard = mysqli_query($this->con, $queryListOfQuizSubjectLeaderBoard);
                        $iterator = 0;
                        while ($row = mysqli_fetch_array($resultListOfQuizSubjectLeaderBoard)) {
                            $quizSubjectLeaderBoardId = $row['quiz_subject_leaderboard_id'];
                            $studentId = $row['student_id'];
                            $schoolRankNumberOneStreak = $row['school_rank_number_one_streak'];
                            $iterator++;
                            if ($iterator == 1) {
                                $schoolRankNumberOneStreak = $schoolRankNumberOneStreak + 1;
                                $this->addSchoolRankNumberOneStreakFromQuizSubjectLeaderboardId($quizSubjectLeaderBoardId);
                                $this->notifyStudentOfSubjectSchoolClassQuizSchoolRankOneAndStreakExtension($subjectId, $studentId,
                                    $schoolRankNumberOneStreak, $schoolId);
                            }

                            $quizSubjectWeeklyLeaderboardId = $this->getQuizSubjectWeeklyLeaderboardIdFromStudentIdAndSubjectId($studentId, $subjectId, $year, $weekNumber);
                            $this->setSchoolRankFromQuizSubjectWeeklyLeaderboardId($iterator, $quizSubjectWeeklyLeaderboardId);
                        }
                    }
                }
            }
        }
    }

    private function notifyUpperRankPlayerOfRankCatchUp($oneRankHigher, $quizSubjectLeaderboardId)
    {
        $student = new student();
        $subject = new subject();
        $user = new user();
        $school = new school();

        $typeId = "quiz_rank_update";
        $userIsPrime = true;

        $studentId = $this->getStudentIdFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $studentFirstName = $student->getStudentFirstNameFromStudentId($studentId);
        $studentLastName = $student->getStudentLastNameFromStudentId($studentId);

        $subjectId = $this->getSubjectIdFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

        $schoolClassId = $this->getSchoolClassIdFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);

        $schoolId = $student->getSchoolIdFromStudentId($studentId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "Its time to defend your rank ! - Quiz rank update";
        $contentText = $studentFirstName . " " . $studentLastName . " is just one rank below you in " . $subjectTitle .
            " quiz. You are currently ranked " . $user->ordinal($oneRankHigher);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($user->getPrimeUserHasImageFromPrimeUserId($studentUserPrimeId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getPrimeUserRectanglePic($studentUserPrimeId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $isExpired = 0;
        try {
            $queryListOfQuizSubjectLeaderboard = "SELECT student_id FROM quiz_subject_leaderboard where subject_id = $subjectId and school_class_id = $schoolClassId 
            and is_expired = $isExpired and is_deleted = $isDeleted and last_played_rank = $oneRankHigher;";
            $resultListOfQuizSubjectLeaderboard = mysqli_query($this->con, $queryListOfQuizSubjectLeaderboard);
            while ($row = mysqli_fetch_array($resultListOfQuizSubjectLeaderboard)) {
                $higherRankStudentId = $row['student_id'];
                $higherRankStudentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($higherRankStudentId);
                $higherRankStudentUserId = $user->getUserIdFromPrimeId($higherRankStudentUserPrimeId);
                $higherRankStudentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($higherRankStudentId);

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $higherRankStudentUserId,
                    $userIsPrime, $higherRankStudentUserPrimeId, $higherRankStudentId,
                    $higherRankStudentUserSubAccountType);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyLowerRankPlayerOfRankClimb($oneRankLower, $quizSubjectLeaderboardId)
    {
        $student = new student();
        $subject = new subject();
        $user = new user();
        $school = new school();

        $typeId = "quiz_rank_update";
        $userIsPrime = true;

        $studentId = $this->getStudentIdFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $studentFirstName = $student->getStudentFirstNameFromStudentId($studentId);
        $studentLastName = $student->getStudentLastNameFromStudentId($studentId);

        $subjectId = $this->getSubjectIdFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

        $schoolClassId = $this->getSchoolClassIdFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);

        $schoolId = $student->getSchoolIdFromStudentId($studentId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "Its time to take back your rank ! - Quiz rank update";
        $contentText = $studentFirstName . " " . $studentLastName . " has just crossed your rank in " . $subjectTitle .
            " quiz. You are currently ranked " . $user->ordinal($oneRankLower);

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($user->getPrimeUserHasImageFromPrimeUserId($studentUserPrimeId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getPrimeUserRectanglePic($studentUserPrimeId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $isExpired = 0;
        try {
            $queryListOfQuizSubjectLeaderboard = "SELECT student_id FROM quiz_subject_leaderboard where subject_id = $subjectId and school_class_id=$schoolClassId 
            and is_expired = $isExpired and is_deleted = $isDeleted and last_played_rank = $oneRankLower;";
            $resultListOfQuizSubjectLeaderboard = mysqli_query($this->con, $queryListOfQuizSubjectLeaderboard);
            while ($row = mysqli_fetch_array($resultListOfQuizSubjectLeaderboard)) {
                $lowerRankStudentId = $row['student_id'];
                $lowerRankStudentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($lowerRankStudentId);
                $lowerRankStudentUserId = $user->getUserIdFromPrimeId($lowerRankStudentUserPrimeId);
                $lowerRankStudentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($lowerRankStudentId);

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $lowerRankStudentUserId,
                    $userIsPrime, $lowerRankStudentUserPrimeId, $lowerRankStudentId,
                    $lowerRankStudentUserSubAccountType);
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyTop11ButPlayerRankOfNewRankingSubject($quizSubjectLeaderboardId, $newLastPlayedRank)
    {
        $student = new student();
        $subject = new subject();
        $user = new user();
        $school = new school();

        $typeId = "quiz_rank_update";
        $userIsPrime = true;

        $studentId = $this->getStudentIdFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
        $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $studentFirstName = $student->getStudentFirstNameFromStudentId($studentId);
        $studentLastName = $student->getStudentLastNameFromStudentId($studentId);

        $subjectId = $this->getSubjectIdFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);
        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

        $schoolClassId = $this->getSchoolClassIdFromQuizSubjectLeaderboardId($quizSubjectLeaderboardId);

        $schoolId = $student->getSchoolIdFromStudentId($studentId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = $subjectTitle . " - Quiz ladder update";
        $contentText = $studentFirstName . " " . $studentLastName . " has climbed up the ranking table and is now ranked at " . $user->ordinal($newLastPlayedRank) . " in the " . $subjectTitle .
            " quiz. You are currently ranked at ";

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($user->getPrimeUserHasImageFromPrimeUserId($studentUserPrimeId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $user->getPrimeUserRectanglePic($studentUserPrimeId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $isExpired = 0;
        try {
            $queryListOfQuizSubjectLeaderboard = "select student_id from quiz_subject_leaderboard where subject_id = $subjectId and school_class_id = $schoolClassId 
            and is_expired = $isExpired and is_deleted = $isDeleted order by points desc limit 10;";
            $resultListOfQuizSubjectLeaderboard = mysqli_query($this->con, $queryListOfQuizSubjectLeaderboard);
            $iterator = 0;
            while ($row = mysqli_fetch_array($resultListOfQuizSubjectLeaderboard)) {
                $iterator++;
                $currentStudentId = $row['student_id'];
                $currentStudentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($currentStudentId);
                $currentStudentUserId = $user->getUserIdFromPrimeId($currentStudentUserPrimeId);
                $currentStudentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($currentStudentId);

                $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                    $contentText, $hasLargeIcon, $largeIconLink,
                    $messageHasImage, $messageImageLink, $currentStudentUserId,
                    $userIsPrime, $currentStudentUserPrimeId, $currentStudentId,
                    $currentStudentUserSubAccountType);

                /* Now Notify */
                $contentText = $contentText . $user->ordinal($iterator) . ".";
            }
            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyStudentOfSubjectSchoolClassQuizSchoolRankOneAndStreakExtension($subjectId, $studentId,
                                                                                          $schoolRankNumberOneStreak, $schoolId)
    {
        try {
            $student = new student();
            $subject = new subject();
            $user = new user();
            $school = new school();

            $typeId = "quiz_rank_update";
            $userIsPrime = true;

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
            $userId = $user->getUserIdFromPrimeId($studentUserPrimeId);

            $studentFirstName = $student->getStudentFirstNameFromStudentId($studentId);

            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            if ($schoolRankNumberOneStreak > 1) {
                $weekTag = " weeks";
            } else {
                $weekTag = " week";
            }

            $contentTitle = "Rank 1 - Congratulations you are ranked number 1 in the entire school in the " . $subjectTitle . " quiz";
            $contentText = "You have been ranked 1 for a total of " . $schoolRankNumberOneStreak . $weekTag;

            $contentTitleTypeA = "Rank 1 - " . $studentFirstName . " is ranked number 1 in the entire school in the " . $subjectTitle . " quiz";
            $contentTextTypeA = $studentFirstName . " has been ranked number 1 for a total of " . $schoolRankNumberOneStreak . $weekTag;

            $messageHasImage = 0;
            $messageImageLink = "";

            if ($user->getPrimeUserHasImageFromPrimeUserId($studentUserPrimeId) > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $user->getPrimeUserRectanglePic($studentUserPrimeId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $this->sendStudentParentNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $userId,
                $userIsPrime, $studentUserPrimeId, $studentId,
                $studentUserSubAccountType, $contentTitleTypeA, $contentTextTypeA);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyStudentOfSubjectCourseYearQuizAppRankOneAndStreakExtension($subjectId, $studentId, $appRankNumberOneStreak)
    {
        try {
            $student = new student();
            $subject = new subject();
            $user = new user();
            $school = new school();

            $typeId = "quiz_rank_update";
            $userIsPrime = true;

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
            $userId = $user->getUserIdFromPrimeId($studentUserPrimeId);

            $studentFirstName = $student->getStudentFirstNameFromStudentId($studentId);

            $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
            $schoolId = $user->getSchoolIdFromUserPrimeId($studentUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            if ($appRankNumberOneStreak > 1) {
                $weekTag = " weeks";
            } else {
                $weekTag = " week";
            }

            $contentTitle = "Rank 1 - Congratulations you are ranked number 1 in the entire app in the " . $subjectTitle . " quiz";
            $contentText = "You have been ranked 1 for a total of " . $appRankNumberOneStreak . $weekTag;

            $contentTitleTypeA = "Rank 1 - " . $studentFirstName . " is ranked number 1 in the entire app in the " . $subjectTitle . " quiz";
            $contentTextTypeA = $studentFirstName . " has been ranked number 1 for a total of " . $appRankNumberOneStreak . $weekTag;

            $messageHasImage = 0;
            $messageImageLink = "";

            if ($user->getPrimeUserHasImageFromPrimeUserId($studentUserPrimeId) > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $user->getPrimeUserRectanglePic($studentUserPrimeId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $this->sendStudentParentNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $userId,
                $userIsPrime, $studentUserPrimeId, $studentId,
                $studentUserSubAccountType, $contentTitleTypeA, $contentTextTypeA);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyStudentOfOverallSchoolClassQuizSchoolRankOneAndStreakExtension($studentId, $schoolRankNumberOneStreak)
    {
        try {
            $student = new student();
            $user = new user();
            $school = new school();

            $typeId = "quiz_rank_update";
            $userIsPrime = true;

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
            $userId = $user->getUserIdFromPrimeId($studentUserPrimeId);

            $studentFirstName = $student->getStudentFirstNameFromStudentId($studentId);

            $schoolId = $user->getSchoolIdFromUserPrimeId($studentUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            if ($schoolRankNumberOneStreak > 1) {
                $weekTag = " weeks";
            } else {
                $weekTag = " week";
            }

            $contentTitle = "Rank 1 - Congratulations you are ranked number 1 in the school quiz based on your overall points";
            $contentText = "You have been ranked 1 for a total of " . $schoolRankNumberOneStreak . $weekTag;

            $contentTitleTypeA = "Rank 1 - " . $studentFirstName . " is ranked number 1 in the school quiz based on overall points";
            $contentTextTypeA = $studentFirstName . " has been ranked number 1 for a total of " . $schoolRankNumberOneStreak . $weekTag;

            $messageHasImage = 0;
            $messageImageLink = "";

            if ($user->getPrimeUserHasImageFromPrimeUserId($studentUserPrimeId) > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $user->getPrimeUserRectanglePic($studentUserPrimeId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $this->sendStudentParentNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $userId,
                $userIsPrime, $studentUserPrimeId, $studentId,
                $studentUserSubAccountType, $contentTitleTypeA, $contentTextTypeA);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyStudentOfOverallCourseYearQuizAppRankOneAndStreakExtension($studentId, $appRankNumberOneStreak)
    {
        try {
            $student = new student();
            $user = new user();
            $school = new school();

            $typeId = "quiz_rank_update";
            $userIsPrime = true;

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
            $userId = $user->getUserIdFromPrimeId($studentUserPrimeId);

            $studentFirstName = $student->getStudentFirstNameFromStudentId($studentId);

            $schoolId = $user->getSchoolIdFromUserPrimeId($studentUserPrimeId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

            if ($appRankNumberOneStreak > 1) {
                $weekTag = " weeks";
            } else {
                $weekTag = " week";
            }

            $contentTitle = "Rank 1 - Congratulations you are ranked number 1 in the entire app quiz based on your overall points";
            $contentText = "You have been ranked 1 for a total of " . $appRankNumberOneStreak . $weekTag;

            $contentTitleTypeA = "Rank 1 - " . $studentFirstName . " is ranked number 1 in the entire app quiz based on overall points";
            $contentTextTypeA = $studentFirstName . " has been ranked number 1 for a total of " . $appRankNumberOneStreak . $weekTag;

            $messageHasImage = 0;
            $messageImageLink = "";

            if ($user->getPrimeUserHasImageFromPrimeUserId($studentUserPrimeId) > 0) {
                $hasLargeIcon = true;
                $largeIconLink = $user->getPrimeUserRectanglePic($studentUserPrimeId);
            } else {
                $hasLargeIcon = false;
                $largeIconLink = "";
            }

            $this->sendStudentParentNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $userId,
                $userIsPrime, $studentUserPrimeId, $studentId,
                $studentUserSubAccountType, $contentTitleTypeA, $contentTextTypeA);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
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
        $largeIconAbb = "Qz";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "casual";
        $lines = array();
        $groupTag = "quiz";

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

    private function sendStudentParentNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                                                         $contentText, $hasLargeIcon, $largeIconLink,
                                                         $messageHasImage, $messageImageLink, $userId,
                                                         $userIsPrime, $userPrimeId, $studentId,
                                                         $userSubAccountType, $contentTitleTypeA, $contentTextTypeA)
    {
        /* SMS SENT */
        $notification = new notifications();
        $guardian = new guardian();
        $user = new user();

        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Qz";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "casual";
        $lines = array();
        $groupTag = "quiz";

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
            $userId, $userPrimeId, $studentId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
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

                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
                    $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                    $notificationType, $contentTitleTypeA, $contentTextTypeA, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
            }
                break;

            case 2: {
                $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
                    $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                    $notificationType, $contentTitleTypeA, $contentTextTypeA, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
                    $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                    $notificationType, $contentTitleTypeA, $contentTextTypeA, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
            }
                break;

            case 3: {
                $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
                    $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                    $notificationType, $contentTitleTypeA, $contentTextTypeA, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
                    $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                    $notificationType, $contentTitleTypeA, $contentTextTypeA, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

                $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
                    $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                    $notificationType, $contentTitleTypeA, $contentTextTypeA, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
            }
                break;

            case 4: {
                $guardianOneId = $guardian->getGuardianOneIdFromStudentId($studentId);
                $guardianOneUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianOneId);
                $guardianOneUserId = $user->getUserIdFromPrimeId($guardianOneUserPrimeId);
                $guardianOneUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianOneId);

                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
                    $guardianOneUserId, $guardianOneUserPrimeId, $guardianOneId, $guardianOneUserSubAccountType,
                    $notificationType, $contentTitleTypeA, $contentTextTypeA, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                $guardianTwoId = $guardian->getGuardianTwoIdFromStudentId($studentId);
                $guardianTwoUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianTwoId);
                $guardianTwoUserId = $user->getUserIdFromPrimeId($guardianTwoUserPrimeId);
                $guardianTwoUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianTwoId);

                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
                    $guardianTwoUserId, $guardianTwoUserPrimeId, $guardianTwoId, $guardianTwoUserSubAccountType,
                    $notificationType, $contentTitleTypeA, $contentTextTypeA, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                $guardianThreeId = $guardian->getGuardianThreeIdFromStudentId($studentId);
                $guardianThreeUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianThreeId);
                $guardianThreeUserId = $user->getUserIdFromPrimeId($guardianThreeUserPrimeId);
                $guardianThreeUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianThreeId);

                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
                    $guardianThreeUserId, $guardianThreeUserPrimeId, $guardianThreeId, $guardianThreeUserSubAccountType,
                    $notificationType, $contentTitleTypeA, $contentTextTypeA, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);


                $guardianFourId = $guardian->getGuardianFourIdFromStudentId($studentId);
                $guardianFourUserPrimeId = $guardian->getUserPrimeIdFromGuardianId($guardianFourId);
                $guardianFourUserId = $user->getUserIdFromPrimeId($guardianFourUserPrimeId);
                $guardianFourUserSubAccountType = $guardian->getUserSubAccountTypeFromGuardianId($guardianFourId);

                $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
                    $guardianFourUserId, $guardianFourUserPrimeId, $guardianFourId, $guardianFourUserSubAccountType,
                    $notificationType, $contentTitleTypeA, $contentTextTypeA, $launchActivity, $badgeNumber, $bigText,
                    $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
                    $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

            }
                break;

            default: {
                /* Do nothing */
            }
                break;
        }
    }

    public function getIndividualQuiz($quizDatabaseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT chapter_id, subject_id, question_has_text, question, question_has_image,
            question_image_link, number_of_options, option_a, option_a_is_answer, option_b, option_b_is_answer,
            option_c,option_c_is_answer,option_d,option_d_is_answer,used_count,correctly_answered_count,difficulty
            ,is_deleted, date_created, date_modified, school_id, user_prime_id, user_account_id, user_sub_account_type
            FROM quiz_database WHERE quiz_database_id = ?;");
            $stmt->bind_param("i", $quizDatabaseId);
            if ($stmt->execute()) {
                $stmt->bind_result($chapterId, $subjectId, $questionHasText, $questionText, $questionHasImage, $questionImageLink,
                    $numberOfOptions, $optionA, $optionAisAnswer, $optionB, $optionBisAnswer, $optionC, $optionCisAnswer, $optionD, $optionDisAnswer,
                    $usedCount, $answeredCorrectlyCount, $difficulty, $isDeleted, $dateCreated, $dateModified, $schoolId,
                    $createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $stmt->fetch();
                $user = new user();
                $chapter = new chapter();
                $subject = new subject();
                $course = new course();
                $stream = new stream();
                $school = new school();

                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);

                $chapterTitle = $chapter->getChapterTitleFromChapterId($chapterId);
                $chapterPosition = $chapter->getChapterPositionFromChapterId($chapterId);

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                if ($createdByUserHasImage > 0) {
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                } else {
                    $createdByUserImageLink = "";
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                }

                $courseId = $subject->getCourseIdFromSubjectId($subjectId);
                $courseTitle = $course->getCourseTitleFromCourseId($courseId);
                $courseAbb = $course->getCourseAbbFromCourseId($courseId);
                $courseHasImage = $course->getCourseHasImageFromCourseId($courseId);
                $courseImageLink = $course->getCourseImageLinkFromCourseId($courseId);

                $streamId = $course->getStreamIdFromCourseId($courseId);
                $streamTitle = $stream->getStreamTitleFromStreamId($streamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($streamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($streamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($streamId);

                $courseYearId = $subject->getCourseYearIdFromSubjectId($subjectId);
                $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($courseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($courseYearId);
                $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($courseYearId);

                $hasCourseSem = $subject->getHasCourseSemFromSubjectId($subjectId);
                if ($hasCourseSem > 0) {
                    $courseSemId = $subject->getCourseSemIdFromSubjectId($subjectId);
                    $courseSemTitle = $course->getCourseSemTitleFromCourseSemId($courseSemId);
                    $courseSemAbb = $course->getCourseSemAbbFromCourseSemId($courseSemId);
                    $courseSemHasImage = $course->getCourseSemHasImageFromCourseSemId($courseSemId);
                    $courseSemImageLink = $course->getCourseSemImageLinkFromCourseSemId($courseSemId);
                } else {
                    $courseSemId = 0;
                    $courseSemTitle = "";
                    $courseSemAbb = "";
                    $courseSemHasImage = 0;
                    $courseSemImageLink = "";
                }

                $hasCourseUnit = $subject->getHasCourseUnitFromSubjectId($subjectId);
                if ($hasCourseUnit > 0) {
                    $courseUnitId = $subject->getCourseUnitIdFromSubjectId($subjectId);
                    $courseUnitTitle = $course->getCourseUnitTitleFromCourseUnitId($courseUnitId);
                    $courseUnitAbb = $course->getCourseUnitAbbFromCourseUnitId($courseUnitId);
                    $courseUnitHasImage = $course->getCourseUnitHasImageFromCourseUnitId($courseUnitId);
                    $courseUnitImageLink = $course->getCourseUnitImageLinkFromCourseUnitId($courseUnitId);
                } else {
                    $courseUnitId = 0;
                    $courseUnitTitle = "";
                    $courseUnitAbb = "";
                    $courseUnitHasImage = 0;
                    $courseUnitImageLink = "";
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $returnArray["1"] = $questionHasText;
                $returnArray["2"] = $questionText;
                $returnArray["3"] = $questionHasImage;
                $returnArray["4"] = $questionImageLink;
                $returnArray["5"] = $usedCount;

                $returnArray["6"] = $chapterId;
                $returnArray["7"] = $chapterTitle;
                $returnArray["8"] = $chapterPosition;

                $returnArray["9"] = $isDeleted;

                $returnArray["a"] = $createdByUserName;
                $returnArray["b"] = $createdByUserHasImage;
                $returnArray["c"] = $createdByUserImageLink;
                $returnArray["d"] = $createdByUserAbb;
                $returnArray["e"] = $createdByUserSubAccountType;
                $returnArray["f"] = $dateCreated;
                $returnArray["g"] = $dateModified;

                $returnArray["h"] = $subjectId;
                $returnArray["i"] = $subjectTitle;
                $returnArray["j"] = $subjectAbb;
                $returnArray["k"] = $subjectHasImage;
                $returnArray["l"] = $subjectImageLink;

                $returnArray["m"] = $streamId;
                $returnArray["n"] = $streamTitle;
                $returnArray["o"] = $streamAbb;
                $returnArray["p"] = $streamHasImage;
                $returnArray["q"] = $streamImageLink;

                $returnArray["r"] = $courseId;
                $returnArray["s"] = $courseTitle;
                $returnArray["t"] = $courseAbb;
                $returnArray["u"] = $courseHasImage;
                $returnArray["v"] = $courseImageLink;

                $returnArray["w"] = $courseYearId;
                $returnArray["x"] = $courseYearTitle;
                $returnArray["y"] = $courseYearAbb;
                $returnArray["z"] = $courseYearHasImage;
                $returnArray["a1"] = $courseYearImageLink;

                $returnArray["a2"] = $hasCourseSem;
                $returnArray["a3"] = $courseSemId;
                $returnArray["a4"] = $courseSemTitle;
                $returnArray["a5"] = $courseSemAbb;
                $returnArray["a6"] = $courseSemHasImage;
                $returnArray["a7"] = $courseSemImageLink;

                $returnArray["a8"] = $hasCourseUnit;
                $returnArray["a9"] = $courseUnitId;
                $returnArray["b1"] = $courseUnitTitle;
                $returnArray["b2"] = $courseUnitAbb;
                $returnArray["b3"] = $courseUnitHasImage;
                $returnArray["b4"] = $courseUnitImageLink;

                $returnArray["b5"] = $answeredCorrectlyCount;
                $returnArray["b6"] = $numberOfOptions;
                $returnArray["b7"] = $optionA;
                $returnArray["b8"] = $optionAisAnswer;
                $returnArray["b9"] = $optionB;
                $returnArray["c1"] = $optionBisAnswer;
                $returnArray["c2"] = $optionC;
                $returnArray["c3"] = $optionCisAnswer;
                $returnArray["c4"] = $optionD;
                $returnArray["c5"] = $optionDisAnswer;
                $returnArray["c6"] = $difficulty;

                $returnArray["c7"] = $schoolId;
                $returnArray["c8"] = $schoolTitle;
                $returnArray["c9"] = $schoolHasImage;
                $returnArray["d1"] = $schoolImageLink;
                $returnArray["d2"] = $schoolAbb;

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

    public function getNumberStudentsPlayedQuizzesTodayFromSchoolId($schoolId)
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
            $queryListOfSchoolClasses = "select school_class_id from school_class where school_id = $schoolId and is_deleted = 0;";
            $resultListOfSchoolClasses = mysqli_query($this->con, $queryListOfSchoolClasses);
            while ($row = mysqli_fetch_array($resultListOfSchoolClasses)) {
                $schoolClassId = $row['school_class_id'];

                $queryListOfQuizzes = "select quiz_overall_leaderboard_id from quiz_overall_leaderboard where school_class_id = $schoolClassId and 
                is_deleted = 0 and date_modified >= '$todayDate' and date_modified < '$tomorrowDate';";
                $resultListOfQuizzes = mysqli_query($this->con, $queryListOfQuizzes);
                while ($row = mysqli_fetch_array($resultListOfQuizzes)) {
                    $iterator++;
                }
            }

            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function manageContentListOfSchoolQuizzes($isDeleted, $schoolId)
    {
        try {
            $queryListOfQuizzes = "SELECT quiz_database_id, question, question_has_text, question_image_link, 
            question_has_image, number_of_options, used_count, correctly_answered_count, chapter_id, subject_id,
            date_created FROM quiz_database where is_deleted = $isDeleted
            and school_id = $schoolId ORDER BY date_created DESC;";
            $responseListOfQuizzes = array();
            $subject = new subject();
            $chapter = new chapter();

            $resultListOfQuizzes = mysqli_query($this->con, $queryListOfQuizzes);
            while ($row = mysqli_fetch_array($resultListOfQuizzes)) {

                $quizDatabaseId = $row['quiz_database_id'];
                $quizDatabaseQuestion = $row['question'];
                $quizDatabaseQuestionHasText = $row['question_has_text'];
                $quizDatabaseQuestionImageLink = $row['question_image_link'];
                $quizDatabaseQuestionHasImage = $row['question_has_image'];

                $quizDatabaseNumberOfOptions = $row['number_of_options'];

                $usedCount = $row['used_count'];
                $correctlyAnsweredCount = $row['correctly_answered_count'];

                $chapterId = $row['chapter_id'];
                $chapterName = $chapter->getChapterTitleFromChapterId($chapterId);

                $subjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');

                array_push($responseListOfQuizzes, array(
                    '1' => $quizDatabaseId,
                    '2' => $quizDatabaseQuestion,
                    '3' => $quizDatabaseQuestionHasText,
                    '4' => $quizDatabaseQuestionImageLink,
                    '5' => $quizDatabaseQuestionHasImage,

                    '6' => $quizDatabaseNumberOfOptions,

                    '7' => $usedCount,
                    '8' => $correctlyAnsweredCount,

                    '9' => $subjectName,

                    'a' => $chapterName,
                    'b' => $dateCreated
                ));
            }

            if (isset($responseListOfQuizzes)) {
                return $responseListOfQuizzes;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function manageContentListOfSchoolTeacherQuizzes($isDeleted, $schoolId, $userPrimeId,
                                                            $userAccountId, $userSubAccountType)
    {
        try {
            $queryListOfQuizzes = "SELECT quiz_database_id, question, question_has_text, question_image_link, 
            question_has_image, number_of_options, used_count, correctly_answered_count, chapter_id, subject_id,
            date_created FROM quiz_database where is_deleted = $isDeleted
            and school_id = $schoolId and user_prime_id = $userPrimeId and user_account_id = $userAccountId 
            and user_sub_account_type = '$userSubAccountType' ORDER BY date_created DESC;";
            $responseListOfQuizzes = array();
            $subject = new subject();
            $chapter = new chapter();

            $resultListOfQuizzes = mysqli_query($this->con, $queryListOfQuizzes);
            while ($row = mysqli_fetch_array($resultListOfQuizzes)) {

                $quizDatabaseId = $row['quiz_database_id'];
                $quizDatabaseQuestion = $row['question'];
                $quizDatabaseQuestionHasText = $row['question_has_text'];
                $quizDatabaseQuestionImageLink = $row['question_image_link'];
                $quizDatabaseQuestionHasImage = $row['question_has_image'];

                $quizDatabaseNumberOfOptions = $row['number_of_options'];

                $usedCount = $row['used_count'];
                $correctlyAnsweredCount = $row['correctly_answered_count'];

                $chapterId = $row['chapter_id'];
                $chapterName = $chapter->getChapterTitleFromChapterId($chapterId);

                $subjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);

                $dateCreated = $row['date_created'];
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');

                array_push($responseListOfQuizzes, array(
                    '1' => $quizDatabaseId,
                    '2' => $quizDatabaseQuestion,
                    '3' => $quizDatabaseQuestionHasText,
                    '4' => $quizDatabaseQuestionImageLink,
                    '5' => $quizDatabaseQuestionHasImage,

                    '6' => $quizDatabaseNumberOfOptions,

                    '7' => $usedCount,
                    '8' => $correctlyAnsweredCount,

                    '9' => $subjectName,

                    'a' => $chapterName,
                    'b' => $dateCreated
                ));
            }

            if (isset($responseListOfQuizzes)) {
                return $responseListOfQuizzes;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function submitPopQuizScore($sessionId, $finalScore, $studentId, $schoolId)
    {
        try {
            $quiz = new quiz();
            if ($quiz->checkStudentExistsInPopQuizNonDeletedFromSessionId($sessionId, $studentId)) {
                $popQuizId = $quiz->getNonDeletedPopQuizIdFromSessionId($sessionId, $studentId);
                $quizTaken = $quiz->getQuizTakenFromPopQuizId($popQuizId);
                if ($quizTaken > 0) {
                    /*Do nothing*/
                } else {
                    if ($quiz->setPointsFromPopQuizId($finalScore, $popQuizId)) {
                        if ($quiz->setQuizTakenFromPopQuizId(1, $popQuizId)) {
                            if ($quiz->checkIfPopQuizIsCompleted($sessionId)) {
                                $quiz->notifyStudentAndTeacherOfPopQuizCompleted($sessionId, $schoolId);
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

    public function checkStudentExistsInPopQuizNonDeletedFromSessionId($sessionId, $studentId){
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT pop_quiz_id FROM pop_quiz 
            WHERE student_id = ? AND is_deleted = ? AND session_id = ?;");
            $stmt->bind_param("iii", $studentId, $isDeleted, $sessionId);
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

    public function getNonDeletedPopQuizIdFromSessionId($sessionId, $studentId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT pop_quiz_id FROM pop_quiz 
            WHERE student_id = ? AND is_deleted = ? AND session_id = ?;");
            $stmt->bind_param("iii", $studentId, $isDeleted, $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($popQuizId);
                $stmt->fetch();
                $stmt->close();
                return $popQuizId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkStudentExistsInPopQuizFromSessionId($sessionId, $studentId){
        try {
            $stmt = $this->con->prepare("SELECT pop_quiz_id FROM pop_quiz 
            WHERE student_id = ? AND session_id = ?;");
            $stmt->bind_param("ii", $studentId, $sessionId);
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

    public function getPopQuizIdFromSessionId($sessionId, $studentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT pop_quiz_id FROM pop_quiz 
            WHERE student_id = ? AND session_id = ?;");
            $stmt->bind_param("iii", $studentId, $sessionId);
            if ($stmt->execute()) {
                $stmt->bind_result($popQuizId);
                $stmt->fetch();
                $stmt->close();
                return $popQuizId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getQuizTakenFromPopQuizId($popQuizId)
    {
        try {
            $stmt = $this->con->prepare("SELECT quiz_taken FROM pop_quiz 
            WHERE pop_quiz_id = ?;");
            $stmt->bind_param("i", $popQuizId);
            if ($stmt->execute()) {
                $stmt->bind_result($quizTaken);
                $stmt->fetch();
                $stmt->close();
                return $quizTaken;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getPointsFromPopQuizId($popQuizId)
    {
        try {
            $stmt = $this->con->prepare("SELECT points FROM pop_quiz 
            WHERE pop_quiz_id = ?;");
            $stmt->bind_param("i", $popQuizId);
            if ($stmt->execute()) {
                $stmt->bind_result($points);
                $stmt->fetch();
                $stmt->close();
                return $points;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private function setPointsFromPopQuizId($finalScore, $popQuizId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE pop_quiz SET points = ?, date_modified = ? 
            WHERE pop_quiz.pop_quiz_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $finalScore, $dateModified, $popQuizId);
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

    private function setQuizTakenFromPopQuizId($int, $popQuizId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE pop_quiz SET quiz_taken = ?, date_modified = ? 
            WHERE pop_quiz.pop_quiz_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $int, $dateModified, $popQuizId);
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

    private function checkIfPopQuizIsCompleted($sessionId)
    {
        try {
            $isDeleted = 0;
            $iterator = 0;
            $queryListOfPopQuizStudents = "select quiz_taken from pop_quiz where is_deleted = $isDeleted and 
            session_id = $sessionId order by points desc;";
            $resultListOfPopQuizStudents = mysqli_query($this->con, $queryListOfPopQuizStudents);
            while ($row = mysqli_fetch_array($resultListOfPopQuizStudents)) {
                $quizTaken = $row['quiz_taken'];
                if ($quizTaken == 0) {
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

    private function getFirstRankStudentIdOfPopQuiz($sessionId)
    {
        try {
            $studentId = 0;
            $isDeleted = 0;
            $queryListOfPopQuizStudents = "select student_id from pop_quiz where is_deleted = $isDeleted and 
            session_id = $sessionId order by points desc limit 1;";
            $resultListOfPopQuizStudents = mysqli_query($this->con, $queryListOfPopQuizStudents);
            while ($row = mysqli_fetch_array($resultListOfPopQuizStudents)) {
                $studentId = $row['student_id'];
            }

            return $studentId;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function notifyStudentAndTeacherOfPopQuizCompleted($sessionId, $schoolId)
    {
        $session = new session();
        $teacher = new teacher();
        $student = new student();
        $quiz = new quiz();
        $user = new user();
        $school = new school();

        $typeId = "quiz_pop_completed";
        $userIsPrime = true;

        $teacherId = $session->getTeacherIdFromSessionId($sessionId);
        $sessionTitle = $session->getSessionTitleFromSessionId($sessionId);

        $firstRankStudentId = $quiz->getFirstRankStudentIdOfPopQuiz($sessionId);
        $firstRankPopQuizId = $quiz->getNonDeletedPopQuizIdFromSessionId($sessionId, $firstRankStudentId);
        $firstRankPoints = $quiz->getPointsFromPopQuizId($firstRankPopQuizId);

        $firstRankStudentFirstName = $student->getStudentFirstNameFromStudentId($firstRankStudentId);
        $firstRankStudentLastName = $student->getStudentLastNameFromStudentId($firstRankStudentId);

        $firstRankStudentHasImage = $student->getStudentHasImageFromStudentId($firstRankStudentId);
        if ($firstRankStudentHasImage > 0) {
            $firstRankStudentImageLink = $student->getStudentImageLinkFromStudentId($firstRankStudentId);
        } else {
            $firstRankStudentImageLink = "";
        }

        $teacherUserPrimeId = $teacher->getUserPrimeIdFromTeacherId($teacherId);
        $teacherUserSubAccountType = $teacher->getUserSubAccountTypeFromTeacherId($teacherId);
        $teacherUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);

        $contentTitle = "Pop quiz completed for session - " . $sessionTitle;
        $contentText = $firstRankStudentFirstName . " " . $firstRankStudentLastName . " has topped the quiz with " . $firstRankPoints .
            " points.";

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($firstRankStudentHasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $firstRankStudentImageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $quiz->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $teacherUserId,
            $userIsPrime, $teacherUserPrimeId, $teacherId,
            $teacherUserSubAccountType);

        $isDeleted = 0;
        $iterator = 1;
        $queryListOfPopQuizStudents = "select student_id, points from pop_quiz where is_deleted = $isDeleted and 
            session_id = $sessionId order by points desc;";
        $resultListOfPopQuizStudents = mysqli_query($this->con, $queryListOfPopQuizStudents);
        while ($row = mysqli_fetch_array($resultListOfPopQuizStudents)) {
            $studentId = $row['student_id'];
            $points = $row['points'];

            $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
            $studentUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
            $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);

            if ($studentId == $firstRankStudentId) {
                $contentTextTemp = "You has topped the quiz with " . $firstRankPoints .
                    " points.";
            } else {
                $rank = getOrdinalSuffix($iterator);
                $contentTextTemp = $contentText . " You have received " . $points . " with " . $rank . " rank";
            }

            $quiz->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentTextTemp, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $studentUserId,
                $userIsPrime, $studentUserPrimeId, $studentId,
                $studentUserSubAccountType);

            $iterator++;
        }
    }

    public function listOfPopQuizStudents($sessionId)
    {
        try {
            $student = new student();


            $isDeleted = 0;

            $rank = 1;
            $responseListOfPopQuizStudents = array();
            $queryListOfPopQuizStudents = "select student_id, points, quiz_taken
            from pop_quiz where session_id = $sessionId and is_deleted = $isDeleted 
            order by points desc;";
            $resultListOfPopQuizStudents = mysqli_query($this->con,
                $queryListOfPopQuizStudents);
            while ($row = mysqli_fetch_array($resultListOfPopQuizStudents)) {
                $studentId = $row['student_id'];
                $points = $row['points'];
                $quizTaken = $row['quiz_taken'];

                $studentName = $student->getStudentNameFromStudentId($studentId);
                $studentHasImage = $student->getStudentHasImageFromStudentId($studentId);
                if ($studentHasImage > 0) {
                    $studentImageLink = $student->getStudentImageLinkFromStudentId($studentId);
                    $studentAbb = "";
                } else {
                    $studentAbb = $student->getStudentAbbFromStudentId($studentId);
                    $studentImageLink = "";
                }

                $studentUserSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
                $studentUserPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);

                array_push($responseListOfPopQuizStudents, array(
                    '1' => $quizTaken,
                    '2' => getOrdinalSuffix($rank),
                    '3' => $points,
                    '4' => $studentUserPrimeId,
                    '5' => $studentId,
                    '6' => $studentUserSubAccountType,
                    '7' => $studentName,
                    '8' => $studentHasImage,
                    '9' => $studentImageLink,
                    'a' => $studentAbb
                ));
                $rank++;
            }

            if(isset($responseListOfPopQuizStudents)){
                return $responseListOfPopQuizStudents;
            }else{
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function closePopQuiz($sessionId,$schoolId)
    {
        try {
            $quiz = new quiz();

            $isDeleted = 0;
            $quizTaken = 0;
            $queryListOfPopQuizStudents = "select pop_quiz_id
            from pop_quiz where session_id = $sessionId and is_deleted = $isDeleted 
            and quiz_taken = $quizTaken order by points desc;";
            $resultListOfPopQuizStudents = mysqli_query($this->con,
                $queryListOfPopQuizStudents);
            while ($row = mysqli_fetch_array($resultListOfPopQuizStudents)) {
                $popQuizId = $row['pop_quiz_id'];
                $quiz->setQuizTakenFromPopQuizId(1,$popQuizId);
            }

            $quiz->notifyStudentAndTeacherOfPopQuizCompleted($sessionId, $schoolId);

            return true;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addStudentInPopQuiz($sessionId, $studentId)
    {
        try {
            $quiz = new quiz();
            if($quiz->checkStudentExistsInPopQuizNonDeletedFromSessionId($sessionId,$studentId)){
                return true;
            }else if($quiz->checkStudentExistsInPopQuizFromSessionId($sessionId,$studentId)){
                $popQuizId = $quiz->getPopQuizIdFromSessionId($sessionId,$studentId);
                if($quiz->setIsDeletedFromPopQuizId(0,$popQuizId)){
                    return true;
                }else{
                    return false;
                }
            }else{
                $stmt = $this->con->prepare("insert into pop_quiz (session_id, student_id, quiz_taken, is_deleted, points,
                date_created,date_modified) VALUES (?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();
                $isDeleted = 0;
                $quizTaken = 0;
                $points = 0;
                $stmt->bind_param("iiiiiss", $sessionId, $studentId, $quizTaken, $isDeleted, $points,
                    $dateCreated,$dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                if($stmt->execute()){
                    $stmt->close();
                    return true;
                }else{
                    $stmt->close();
                    return false;
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromPopQuizId($int, $popQuizId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE pop_quiz SET is_deleted = ?, date_modified = ? 
            WHERE pop_quiz.pop_quiz_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $int, $dateModified, $popQuizId);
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

    public function removeStudentInPopQuiz($sessionId, $studentId)
    {
        try {
            $quiz = new quiz();

            if($quiz->checkStudentExistsInPopQuizFromSessionId($sessionId,$studentId)) {
                $popQuizId = $quiz->getPopQuizIdFromSessionId($sessionId, $studentId);
                if ($quiz->setIsDeletedFromPopQuizId(1, $popQuizId)) {
                    return true;
                } else {
                    return false;
                }
            }else{
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


}


