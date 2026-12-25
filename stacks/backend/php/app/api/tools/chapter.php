<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class chapter
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'course.php';
        require_once 'subject.php';
        require_once 'user.php';
        require_once 'exam.php';
        require_once 'stream.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function getChapterDescriptionFromChapterId($chapterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT chapter_description FROM chapters WHERE chapter_id = ?;");
            $stmt->bind_param("i", $chapterId);
            if ($stmt->execute()) {
                $stmt->bind_result($chapterDescription);
                $stmt->fetch();
                $stmt->close();
                return $chapterDescription;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getChapterTitleFromChapterId($chapterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT chapter_title FROM chapters WHERE chapter_id = ?;");
            $stmt->bind_param("i", $chapterId);
            if ($stmt->execute()) {
                $stmt->bind_result($chapterTitle);
                $stmt->fetch();
                $stmt->close();
                return $chapterTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getChapterPositionFromChapterId($chapterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT chapter_position FROM chapters WHERE chapter_id = ?;");
            $stmt->bind_param("i", $chapterId);
            if ($stmt->execute()) {
                $stmt->bind_result($chapterPosition);
                $stmt->fetch();
                $stmt->close();
                return $chapterPosition;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSubjectIdFromChapterId($chapterId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_id FROM chapters WHERE chapter_id = ?;");
            $stmt->bind_param("i", $chapterId);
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

    public function createChapter($subjectId, $chapterTitle, $chapterDescription, $chapterPosition,
                                  $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO chapters (subject_id, chapter_title, chapter_description,
 	        chapter_position,quiz_difficulty_gradient, is_deleted, created_by_user_prime_id, 
 	        created_by_user_account_id,created_by_user_sub_account_type,date_created,
            date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $quizDifficultyGradient = 925;
            $isDeleted = 0;
            $stmt->bind_param("issiiiiisss", $subjectId, $chapterTitle, $chapterDescription, $chapterPosition,
                $quizDifficultyGradient, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType,
                $dateCreated, $dateCreated);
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

    public function updateChapter($chapterId, $subjectId, $chapterTitle,
                                  $chapterDescription, $chapterPosition, $isDeleted,
                                  $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            if ($isDeleted > 0) {
                if ($this->setIsDeletedFromChapterId($chapterId, $isDeleted)) {
                    return true;
                } else {
                    return false;
                }
            } else {
                $stmt = $this->con->prepare("UPDATE chapters SET subject_id = ?, chapter_title = ?, chapter_description = ?, chapter_position = ?,
                is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_sub_account_type = ?,date_modified = ? WHERE chapters.chapter_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("issiiiissi", $subjectId, $chapterTitle, $chapterDescription,$chapterPosition,$isDeleted, $userPrimeId,
                    $userAccountId, $userSubAccountType, $dateModified, $chapterId);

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

    public function listOfChapters($isDeleted, $subjectId)
    {
        try {
            $responseListOfChapters = array();

            $queryListOfChapters = "SELECT chapter_id, chapter_title, chapter_position,
            chapter_description FROM chapters where is_deleted = $isDeleted
            and subject_id = $subjectId ORDER BY chapter_position ASC;";

            $resultListOfChapters = mysqli_query($this->con, $queryListOfChapters);
            while ($row = mysqli_fetch_array($resultListOfChapters)) {
                $chapterId = $row['chapter_id'];
                $chapterTitle = $row['chapter_title'];
                $chapterPosition = $row['chapter_position'];
                $chapterDescription = $row['chapter_description'];

                array_push($responseListOfChapters, array(
                    '1' => $chapterId,
                    '2' => $chapterTitle,
                    '3' => $chapterPosition,
                    '4' => $chapterDescription
                ));
            }

            if (isset($responseListOfChapters)) {
                return $responseListOfChapters;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    public function appStructureListOfChapters($isDeleted)
    {
        try {
            $subject = new subject();
            $course = new course();

            $responseListOfChapters = array();

            $queryListOfChapters = "SELECT chapter_id, chapter_title, chapter_position
            ,subject_id FROM chapters where is_deleted = $isDeleted ORDER BY date_created DESC;";

            $resultListOfChapters = mysqli_query($this->con, $queryListOfChapters);
            while ($row = mysqli_fetch_array($resultListOfChapters)) {
                $chapterId = $row['chapter_id'];
                $chapterTitle = $row['chapter_title'];
                $chapterPosition = $row['chapter_position'];

                $subjectId = $row['subject_id'];
                $subjectName = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

                $courseYearId = $subject->getCourseYearIdFromSubjectId($subjectId);
                $courseYearName = $course->getCourseYearTitleFromCourseYearId($courseYearId);

                $courseId = $course->getCourseIdFromCourseYearId($courseYearId);
                $courseTitle = $course->getCourseTitleFromCourseId($courseId);

                array_push($responseListOfChapters, array(
                    '1' => $chapterId,
                    '2' => $chapterTitle,
                    '3' => $chapterPosition,

                    '4' => $subjectName,
                    '5' => $subjectAbb,
                    '6' => $subjectHasImage,
                    '7' => $subjectImageLink,

                    '8' => $courseYearName,
                    '9' => $courseTitle
                ));
            }

            if (isset($responseListOfChapters)) {
                return $responseListOfChapters;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfChaptersFromSubjectId($subjectId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT chapter_id FROM chapters WHERE subject_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $subjectId, $isDeleted);
            if($stmt->execute()){
                $stmt->store_result();
                $numberOfChapters = $stmt->num_rows;
                $stmt->close();
                return $numberOfChapters;
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsDeletedFromChapterId($chapterId, $isDeleted)
    {
        try {
            $stmt = $this->con->prepare("UPDATE chapters SET is_deleted = ?,date_modified = ? WHERE chapter_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $chapterId);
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

    public function getIndividualChapter($chapterId)
    {
        try {
            $stmt = $this->con->prepare("select chapter_title, chapter_position, subject_id,quiz_difficulty_gradient,chapter_description,
            is_deleted,created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified 
            from chapters where chapter_id = ?;");
            $stmt->bind_param("i", $chapterId);
            if ($stmt->execute()) {
                $stmt->bind_result($chapterTitle, $chapterPosition,$subjectId,$quizDifficultyGradient,
                    $chapterDescription,$isDeleted, $createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType,$dateCreated,$dateModified);
                $stmt->fetch();
                $user = new user();
                $subject = new subject();
                $course = new course();
                $stream = new stream();

                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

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
                if($hasCourseSem > 0){
                    $courseSemId = $subject->getCourseSemIdFromSubjectId($subjectId);
                    $courseSemTitle = $course->getCourseSemTitleFromCourseSemId($courseSemId);
                    $courseSemAbb = $course->getCourseSemAbbFromCourseSemId($courseSemId);
                    $courseSemHasImage = $course->getCourseSemHasImageFromCourseSemId($courseSemId);
                    $courseSemImageLink = $course->getCourseSemImageLinkFromCourseSemId($courseSemId);
                }else{
                    $courseSemId = 0;
                    $courseSemTitle = "";
                    $courseSemAbb = "";
                    $courseSemHasImage = 0;
                    $courseSemImageLink = "";
                }

                $hasCourseUnit = $subject->getHasCourseUnitFromSubjectId($subjectId);
                if($hasCourseUnit > 0){
                    $courseUnitId = $subject->getCourseUnitIdFromSubjectId($subjectId);
                    $courseUnitTitle = $course->getCourseUnitTitleFromCourseUnitId($courseUnitId);
                    $courseUnitAbb = $course->getCourseUnitAbbFromCourseUnitId($courseUnitId);
                    $courseUnitHasImage = $course->getCourseUnitHasImageFromCourseUnitId($courseUnitId);
                    $courseUnitImageLink = $course->getCourseUnitImageLinkFromCourseUnitId($courseUnitId);
                }else{
                    $courseUnitId = 0;
                    $courseUnitTitle = "";
                    $courseUnitAbb = "";
                    $courseUnitHasImage = 0;
                    $courseUnitImageLink = "";
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $returnArray["1"] = $chapterId;
                $returnArray["2"] = $chapterTitle;
                $returnArray["3"] = $chapterDescription;
                $returnArray["4"] = $chapterPosition;

                $returnArray["5"] = $quizDifficultyGradient;

                $returnArray["6"] = $isDeleted;

                $returnArray["7"] = $createdByUserName;
                $returnArray["8"] = $createdByUserHasImage;
                $returnArray["9"] = $createdByUserImageLink;
                $returnArray["a"] = $createdByUserAbb;
                $returnArray["b"] = $createdByUserSubAccountType;
                $returnArray["c"] = $dateCreated;
                $returnArray["d"] = $dateModified;

                $returnArray["e"] = $subjectId;
                $returnArray["f"] = $subjectTitle;
                $returnArray["g"] = $subjectAbb;
                $returnArray["h"] = $subjectHasImage;
                $returnArray["i"] = $subjectImageLink;

                $returnArray["j"] = $streamId;
                $returnArray["k"] = $streamTitle;
                $returnArray["l"] = $streamAbb;
                $returnArray["m"] = $streamHasImage;
                $returnArray["n"] = $streamImageLink;

                $returnArray["o"] = $courseId;
                $returnArray["p"] = $courseTitle;
                $returnArray["q"] = $courseAbb;
                $returnArray["r"] = $courseHasImage;
                $returnArray["s"] = $courseImageLink;

                $returnArray["t"] = $courseYearId;
                $returnArray["u"] = $courseYearTitle;
                $returnArray["v"] = $courseYearAbb;
                $returnArray["w"] = $courseYearHasImage;
                $returnArray["x"] = $courseYearImageLink;

                $returnArray["y"] = $hasCourseSem;
                $returnArray["z"] = $courseSemId;
                $returnArray["a1"] = $courseSemTitle;
                $returnArray["a2"] = $courseSemAbb;
                $returnArray["a3"] = $courseSemHasImage;
                $returnArray["a4"] = $courseSemImageLink;

                $returnArray["a5"] = $hasCourseUnit;
                $returnArray["a6"] = $courseUnitId;
                $returnArray["a7"] = $courseUnitTitle;
                $returnArray["a8"] = $courseUnitAbb;
                $returnArray["a9"] = $courseUnitHasImage;
                $returnArray["b1"] = $courseUnitImageLink;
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

    public function selectAllChapters()
    {
        try {
            $isDeleted = 0;
            $queryListOfChapters = "SELECT chapter_id, chapter_title, chapter_position, chapter_description FROM chapters where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfChapters = array();

            $resultListOfChapters = mysqli_query($this->con, $queryListOfChapters);
            while ($row = mysqli_fetch_array($resultListOfChapters)) {
                $chapterId = $row['chapter_id'];
                $chapterTitle = $row['chapter_title'];
                $chapterHasImage = 0;
                $chapterImageLink = "";
                $chapterPosition = $row['chapter_position'];
                $chapterDescription = $row['chapter_description'];

                array_push($responseListOfChapters, array(
                    '1' => $chapterId,
                    '2' => $chapterTitle,
                    '3' => $chapterDescription,
                    '4' => $chapterHasImage,
                    '5' => $chapterImageLink,
                    '6' => $chapterPosition
                ));
            }

            if (isset($responseListOfChapters)) {
                return $responseListOfChapters;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllSubjectChapters($selectId)
    {
        try {
            $isDeleted = 0;
            $queryListOfChapters = "SELECT chapter_id, chapter_title, chapter_position,
            chapter_description FROM chapters where is_deleted = $isDeleted
            and subject_id = $selectId ORDER BY date_created DESC;";
            $responseListOfChapters = array();

            $resultListOfChapters = mysqli_query($this->con, $queryListOfChapters);
            while ($row = mysqli_fetch_array($resultListOfChapters)) {
                $chapterId = $row['chapter_id'];
                $chapterTitle = $row['chapter_title'];
                $chapterHasImage = 0;
                $chapterImageLink = "";
                $chapterPosition = $row['chapter_position'];
                $chapterDescription = $row['chapter_description'];

                array_push($responseListOfChapters, array(
                    '1' => $chapterId,
                    '2' => $chapterTitle,
                    '3' => $chapterDescription,
                    '4' => $chapterHasImage,
                    '5' => $chapterImageLink,
                    '6' => $chapterPosition
                ));
            }

            if (isset($responseListOfChapters)) {
                return $responseListOfChapters;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllExamPracticeChapters($selectId)
    {
        try {
            $exam = new exam();
            $subjectId = $exam->getSubjectIdFromExamPracticeId($selectId);

            $isDeleted = 0;
            $queryListOfChapters = "SELECT chapter_id, chapter_title, chapter_position,
            chapter_description FROM chapters where is_deleted = $isDeleted
            and subject_id = $subjectId ORDER BY date_created DESC;";
            $responseListOfChapters = array();

            $resultListOfChapters = mysqli_query($this->con, $queryListOfChapters);
            while ($row = mysqli_fetch_array($resultListOfChapters)) {
                $chapterId = $row['chapter_id'];
                if($exam->checkIfChapterExistsNonDeletedInPracticeExamFromChapterIdAndExamPracticeId($chapterId,$selectId)){
                    /*Do nothing*/
                }else{
                    $chapterTitle = $row['chapter_title'];
                    $chapterHasImage = 0;
                    $chapterImageLink = "";
                    $chapterPosition = $row['chapter_position'];
                    $chapterDescription = $row['chapter_description'];

                    array_push($responseListOfChapters, array(
                        '1' => $chapterId,
                        '2' => $chapterTitle,
                        '3' => $chapterDescription,
                        '4' => $chapterHasImage,
                        '5' => $chapterImageLink,
                        '6' => $chapterPosition
                    ));
                }
            }

            if (isset($responseListOfChapters)) {
                return $responseListOfChapters;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

}

