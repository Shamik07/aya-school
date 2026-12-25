<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class subject
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'course.php';
        require_once 'chapter.php';
        require_once 'stream.php';
        require_once 'user.php';
        require_once 'student.php';
        require_once 'notifications.php';
        require_once 'guardian.php';
        require_once 'school.php';
        require_once 'teacher.php';
        require_once 'division.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function createSubject($subjectTitle, $subjectDescription, $subjectAbbreviation, $isOptional,
                                  $courseId, $courseYearId, $hasCourseSem, $courseSemId,
                                  $hasCourseUnit, $courseUnitId, $subjectHasImage, $subjectImageLink,
                                  $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO subjects (is_optional,subject_title,subject_description,subject_abb,subject_has_image,subject_image_link, 
            course_year_id, course_id,has_course_sem,has_course_unit,quiz_difficulty_gradient,
            aayaa_exam_average,aayaa_exam_high,aayaa_exam_low,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $quizDifficultyGradient = 925;
            $aayaaExamAverage = 75.00;
            $aayaaExamHigh = 90.00;
            $aayaaExamLow = 35.00;

            $stmt->bind_param("isssisiiiiidddiiisss", $isOptional, $subjectTitle, $subjectDescription, $subjectAbbreviation, $subjectHasImage, $subjectImageLink,
                $courseYearId, $courseId, $hasCourseSem, $hasCourseUnit, $quizDifficultyGradient, $aayaaExamAverage, $aayaaExamHigh, $aayaaExamLow,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $subjectId = mysqli_insert_id($this->con);
                $stmt->close();
                if ($hasCourseSem > 0) {
                    $this->makeSubjectCourseSemConnection($subjectId, $courseSemId);

                    if ($hasCourseUnit > 0) {
                        $this->makeSubjectCourseUnitConnection($subjectId, $courseUnitId);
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

    public function updateSubject($subjectId, $subjectTitle, $subjectDescription, $subjectAbbreviation, $isOptional,
                                  $courseId, $courseYearId, $hasCourseSem, $courseSemId,
                                  $hasCourseUnit, $courseUnitId, $subjectHasImage, $subjectImageLink, $isDeleted,
                                  $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {

            $stmt = $this->con->prepare("UPDATE subjects SET subject_title = ?, subject_description = ?, subject_abb = ?,
            is_optional = ?,course_id = ?,course_year_id = ?, has_course_sem = ?, has_course_unit = ?,
            subject_has_image = ?,subject_image_link = ?,
            is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? WHERE subjects.subject_id = ?;");
            $dateModified = getServerTimeComplete();

            $stmt->bind_param("sssiiiiiisiiissi", $subjectTitle, $subjectDescription, $subjectAbbreviation, $isOptional, $courseId,
                $courseYearId, $hasCourseSem, $hasCourseUnit, $subjectHasImage, $subjectImageLink, $isDeleted, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateModified, $subjectId);

            if ($stmt->execute()) {
                $stmt->close();
                if ($hasCourseSem > 0) {
                    $this->updateSubjectCourseSemConnection($subjectId, $courseSemId);

                    if ($hasCourseUnit > 0) {
                        $this->updateSubjectCourseUnitConnection($subjectId, $courseUnitId);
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

    public function listOfSubjects($isDeleted, $courseYearId)
    {
        $queryUnitSubjectList = "select subject_id, subject_title, subject_has_image,
        subject_image_link, subject_abb from subjects where course_year_id = $courseYearId and is_deleted = $isDeleted order by subject_title asc;";
        $resultUnitSubjectList = mysqli_query($this->con, $queryUnitSubjectList);
        $responseUnitSubjectList = array();
        $chapter = new chapter();
        $course = new course();
        while ($row = mysqli_fetch_array($resultUnitSubjectList)) {

            $subjectId = $row['subject_id'];
            $subjectTitle = $row['subject_title'];
            $subjectHasImage = $row['subject_has_image'];
            $subjectImageLink = $row['subject_image_link'];
            $subjectAbb = $row['subject_abb'];
            $numberOfChapters = $chapter->getNumberOfChaptersFromSubjectId($subjectId);
            $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);

            array_push($responseUnitSubjectList, array(
                'subject_id' => $subjectId,
                'subject_title' => $subjectTitle,
                'subject_has_image' => $subjectHasImage,
                'subject_image_link' => $subjectImageLink,
                'subject_abb' => $subjectAbb,
                'number_of_chapters' => $numberOfChapters,
                'course_year_title' => $courseYearTitle
            ));
        }

        return $responseUnitSubjectList;
    }

    public function getLibraryAllSubjectList($isDeleted)
    {
        $queryLibrarySubjectList = "select subject_id, subject_title, subject_has_image,
        subject_image_link, subject_abb from subjects where is_deleted = $isDeleted order by subject_title asc;";
        $resultLibrarySubjectList = mysqli_query($this->con, $queryLibrarySubjectList);
        $responseLibrarySubjectList = array();

        while ($row = mysqli_fetch_array($resultLibrarySubjectList)) {
            array_push($responseLibrarySubjectList, array(
                '1' => $row['subject_id'],
                '2' => $row['subject_title'],
                '3' => $row['subject_has_image'],
                '4' => $row['subject_image_link'],
                '5' => $row['subject_abb']
            ));
        }
        return $responseLibrarySubjectList;
    }

    public function getLibrarySubjectListFromStreamId($streamId, $isDeleted)
    {
        $responseLibrarySubjectList = array();

        $queryListOfCoursesOfStream = "select course_id from courses where stream_id = $streamId 
        and is_deleted = $isDeleted order by date_created asc;";
        $resultListOfCoursesOfStream = mysqli_query($this->con, $queryListOfCoursesOfStream);
        while ($row = mysqli_fetch_array($resultListOfCoursesOfStream)) {
            $coursesId = $row['course_id'];

            $queryListOfCourseYearsOfCourse = "select course_year_id from course_year where course_id = $coursesId 
            and is_deleted = $isDeleted order by date_created asc;";
            $resultListOfCourseYearsOfCourse = mysqli_query($this->con, $queryListOfCourseYearsOfCourse);
            while ($row = mysqli_fetch_array($resultListOfCourseYearsOfCourse)) {
                $courseYearId = $row['course_year_id'];

                $queryLibrarySubjectList = "select subject_id, subject_title, subject_has_image,
                subject_image_link, subject_abb from subjects where course_year_id = $courseYearId and is_deleted = 0 order by subject_title asc;";
                $resultLibrarySubjectList = mysqli_query($this->con, $queryLibrarySubjectList);

                while ($row = mysqli_fetch_array($resultLibrarySubjectList)) {
                    array_push($responseLibrarySubjectList, array(
                        '1' => $row['subject_id'],
                        '2' => $row['subject_title'],
                        '3' => $row['subject_has_image'],
                        '4' => $row['subject_image_link'],
                        '5' => $row['subject_abb']
                    ));
                }
            }
        }

        function compare_name($a, $b)
        {
            return strnatcmp($a['2'], $b['2']);
        }

        usort($responseLibrarySubjectList, 'compare_name');
        return $responseLibrarySubjectList;
    }

    public function getLibrarySubjectListFromCourseYearId($courseYearId)
    {
        $queryLibrarySubjectList = "select subject_id, subject_title, subject_has_image,
        subject_image_link, subject_abb from subjects where course_year_id = $courseYearId and is_deleted = 0 order by subject_title asc;";
        $resultLibrarySubjectList = mysqli_query($this->con, $queryLibrarySubjectList);
        $responseLibrarySubjectList = array();

        while ($row = mysqli_fetch_array($resultLibrarySubjectList)) {
            array_push($responseLibrarySubjectList, array(
                '1' => $row['subject_id'],
                '2' => $row['subject_title'],
                '3' => $row['subject_has_image'],
                '4' => $row['subject_image_link'],
                '5' => $row['subject_abb']
            ));
        }

        /*
        function compare_name($a, $b)
        {
            return strnatcmp($a['library_subject_title'], $b['library_subject_title']);
        }

        usort($responseLibrarySubjectList, 'compare_name');
        */

        return $responseLibrarySubjectList;
    }

    public function getLibraryStudentSubjectListFromCourseYearId($courseYearId, $studentId)
    {
        $subject = new subject();
        $queryLibrarySubjectList = "select subject_id, subject_title, subject_has_image,
        subject_image_link, subject_abb from subjects where course_year_id = $courseYearId and is_deleted = 0 order by subject_title asc;";
        $resultLibrarySubjectList = mysqli_query($this->con, $queryLibrarySubjectList);
        $responseLibrarySubjectList = array();

        while ($row = mysqli_fetch_array($resultLibrarySubjectList)) {
            $subjectId = $row['subject_id'];
            if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                array_push($responseLibrarySubjectList, array(
                    '1' => $subjectId,
                    '2' => $row['subject_title'],
                    '3' => $row['subject_has_image'],
                    '4' => $row['subject_image_link'],
                    '5' => $row['subject_abb']
                ));
            }
        }

        /*
        function compare_name($a, $b)
        {
            return strnatcmp($a['library_subject_title'], $b['library_subject_title']);
        }

        usort($responseLibrarySubjectList, 'compare_name');
        */

        return $responseLibrarySubjectList;
    }

    public function getLibrarySubjectListFromCourseSemId($courseSemId)
    {
        $queryLibrarySubjectList = "select subject_id from subject_course_sem where course_sem_id = $courseSemId order by date_created asc;";
        $resultLibrarySubjectList = mysqli_query($this->con, $queryLibrarySubjectList);
        $responseLibrarySubjectList = array();
        while ($row = mysqli_fetch_array($resultLibrarySubjectList)) {
            $subjectId = $row['subject_id'];
            $isDeleted = $this->getIsDeletedFromSubjectId($subjectId);
            if ($isDeleted > 0) {
                /* Do nothing */
            } else {
                $hasCourseSem = $this->getHasCourseSemFromSubjectId($subjectId);
                if ($hasCourseSem > 0) {
                    $subjectTitle = $this->getSubjectTitleFromSubjectId($subjectId);
                    $subjectHasImage = $this->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $this->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $this->getSubjectAbbFromSubjectId($subjectId);

                    array_push($responseLibrarySubjectList, array(
                        '1' => $subjectId,
                        '2' => $subjectTitle,
                        '3' => $subjectHasImage,
                        '4' => $subjectImageLink,
                        '5' => $subjectAbb
                    ));
                }
            }
        }

        function compare_name($a, $b)
        {
            return strnatcmp($a['2'], $b['2']);
        }

        usort($responseLibrarySubjectList, 'compare_name');

        return $responseLibrarySubjectList;
    }

    public function getLibraryStudentSubjectListFromCourseSemId($courseSemId, $studentId)
    {
        $subject = new subject();

        $queryLibrarySubjectList = "select subject_id from subject_course_sem where course_sem_id = $courseSemId order by date_created asc;";
        $resultLibrarySubjectList = mysqli_query($this->con, $queryLibrarySubjectList);
        $responseLibrarySubjectList = array();
        while ($row = mysqli_fetch_array($resultLibrarySubjectList)) {
            $subjectId = $row['subject_id'];
            $isDeleted = $this->getIsDeletedFromSubjectId($subjectId);
            if ($isDeleted > 0) {
                /* Do nothing */
            } else {
                $hasCourseSem = $this->getHasCourseSemFromSubjectId($subjectId);
                if ($hasCourseSem > 0) {
                    if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                        $subjectTitle = $this->getSubjectTitleFromSubjectId($subjectId);
                        $subjectHasImage = $this->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $this->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $this->getSubjectAbbFromSubjectId($subjectId);

                        array_push($responseLibrarySubjectList, array(
                            '1' => $subjectId,
                            '2' => $subjectTitle,
                            '3' => $subjectHasImage,
                            '4' => $subjectImageLink,
                            '5' => $subjectAbb
                        ));
                    }
                }
            }
        }

        function compare_name($a, $b)
        {
            return strnatcmp($a['2'], $b['2']);
        }

        usort($responseLibrarySubjectList, 'compare_name');

        return $responseLibrarySubjectList;
    }

    public function getLibrarySubjectListFromCourseUnitId($courseUnitId)
    {
        $queryLibrarySubjectList = "select subject_id from subject_course_unit where course_unit_id = $courseUnitId order by date_created asc;";
        $resultLibrarySubjectList = mysqli_query($this->con, $queryLibrarySubjectList);
        $responseLibrarySubjectList = array();
        while ($row = mysqli_fetch_array($resultLibrarySubjectList)) {
            $subjectId = $row['subject_id'];
            $isDeleted = $this->getIsDeletedFromSubjectId($subjectId);
            if ($isDeleted > 0) {
                /* Do nothing */
            } else {
                $hasCourseUnit = $this->getHasCourseUnitFromSubjectId($subjectId);
                if ($hasCourseUnit > 0) {
                    $subjectTitle = $this->getSubjectTitleFromSubjectId($subjectId);
                    $subjectHasImage = $this->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $this->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $this->getSubjectAbbFromSubjectId($subjectId);

                    array_push($responseLibrarySubjectList, array(
                        '1' => $subjectId,
                        '2' => $subjectTitle,
                        '3' => $subjectHasImage,
                        '4' => $subjectImageLink,
                        '5' => $subjectAbb
                    ));
                }
            }
        }

        function compare_name($a, $b)
        {
            return strnatcmp($a['2'], $b['2']);
        }

        usort($responseLibrarySubjectList, 'compare_name');

        return $responseLibrarySubjectList;
    }

    public function getLibraryStudentSubjectListFromCourseUnitId($courseUnitId, $studentId)
    {
        $subject = new subject();

        $queryLibrarySubjectList = "select subject_id from subject_course_unit where course_unit_id = $courseUnitId order by date_created asc;";
        $resultLibrarySubjectList = mysqli_query($this->con, $queryLibrarySubjectList);
        $responseLibrarySubjectList = array();
        while ($row = mysqli_fetch_array($resultLibrarySubjectList)) {
            $subjectId = $row['subject_id'];
            $isDeleted = $this->getIsDeletedFromSubjectId($subjectId);
            if ($isDeleted > 0) {
                /* Do nothing */
            } else {
                $hasCourseUnit = $this->getHasCourseUnitFromSubjectId($subjectId);
                if ($hasCourseUnit > 0) {
                    if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                        $subjectTitle = $this->getSubjectTitleFromSubjectId($subjectId);
                        $subjectHasImage = $this->getSubjectHasImageFromSubjectId($subjectId);
                        $subjectImageLink = $this->getSubjectImageLinkFromSubjectId($subjectId);
                        $subjectAbb = $this->getSubjectAbbFromSubjectId($subjectId);

                        array_push($responseLibrarySubjectList, array(
                            '1' => $subjectId,
                            '2' => $subjectTitle,
                            '3' => $subjectHasImage,
                            '4' => $subjectImageLink,
                            '5' => $subjectAbb
                        ));
                    }
                }
            }
        }

        function compare_name($a, $b)
        {
            return strnatcmp($a['2'], $b['2']);
        }

        usort($responseLibrarySubjectList, 'compare_name');

        return $responseLibrarySubjectList;
    }

    public function getSubjectListFromCourseYearId($courseYearId)
    {
        $queryLibrarySubjectList = "select * from subjects where course_year_id = $courseYearId and is_deleted = 0 order by subject_title asc;";
        $resultLibrarySubjectList = mysqli_query($this->con, $queryLibrarySubjectList);
        $responseLibrarySubjectList = array();
        while ($row = mysqli_fetch_array($resultLibrarySubjectList)) {
            array_push($responseLibrarySubjectList, array(
                'subject_id' => $row['subject_id'],
                'subject_title' => $row['subject_title'],
                'subject_has_image' => $row['subject_has_image'],
                'subject_image_link' => $row['subject_image_link'],
                'subject_abb' => $row['subject_abb']
            ));
        }

        return $responseLibrarySubjectList;
    }

    public function getSubjectListFromCourseSemId($courseSemId)
    {
        $queryLibrarySubjectList = "select * from subject_course_sem where course_sem_id = $courseSemId order by date_created asc;";
        $resultLibrarySubjectList = mysqli_query($this->con, $queryLibrarySubjectList);
        $responseLibrarySubjectList = array();
        while ($row = mysqli_fetch_array($resultLibrarySubjectList)) {
            $subjectId = $row['subject_id'];
            $isDeleted = $this->getIsDeletedFromSubjectId($subjectId);
            if ($isDeleted > 0) {
                /* Do nothing */
            } else {
                $hasCourseSem = $this->getHasCourseSemFromSubjectId($subjectId);
                if ($hasCourseSem > 0) {
                    $subjectTitle = $this->getSubjectTitleFromSubjectId($subjectId);
                    $subjectHasImage = $this->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $this->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $this->getSubjectAbbFromSubjectId($subjectId);

                    array_push($responseLibrarySubjectList, array(
                        'subject_id' => $subjectId,
                        'subject_title' => $subjectTitle,
                        'subject_has_image' => $subjectHasImage,
                        'subject_image_link' => $subjectImageLink,
                        'subject_abb' => $subjectAbb
                    ));
                }
            }
        }

        function compare_name($a, $b)
        {
            return strnatcmp($a['2'], $b['2']);
        }

        usort($responseLibrarySubjectList, 'compare_name');

        return $responseLibrarySubjectList;
    }

    public function getSubjectListFromCourseUnitId($courseUnitId)
    {
        $queryLibrarySubjectList = "select * from subject_course_unit where course_unit_id = $courseUnitId order by date_created asc;";
        $resultLibrarySubjectList = mysqli_query($this->con, $queryLibrarySubjectList);
        $responseLibrarySubjectList = array();
        while ($row = mysqli_fetch_array($resultLibrarySubjectList)) {
            $subjectId = $row['subject_id'];
            $isDeleted = $this->getIsDeletedFromSubjectId($subjectId);
            if ($isDeleted > 0) {
                /* Do nothing */
            } else {
                $hasCourseUnit = $this->getHasCourseUnitFromSubjectId($subjectId);
                if ($hasCourseUnit > 0) {
                    $subjectTitle = $this->getSubjectTitleFromSubjectId($subjectId);
                    $subjectHasImage = $this->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $this->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $this->getSubjectAbbFromSubjectId($subjectId);

                    array_push($responseLibrarySubjectList, array(
                        'subject_id' => $subjectId,
                        'subject_title' => $subjectTitle,
                        'subject_has_image' => $subjectHasImage,
                        'subject_image_link' => $subjectImageLink,
                        'subject_abb' => $subjectAbb
                    ));
                }
            }
        }

        function compare_name($a, $b)
        {
            return strnatcmp($a['2'], $b['2']);
        }

        usort($responseLibrarySubjectList, 'compare_name');

        return $responseLibrarySubjectList;
    }

    public function getLibraryTeacherSubjectList($accountId)
    {

        $queryLibrarySubjectList = "select subject_id from subject_teachers where teacher_id = $accountId and is_deleted = 0;";
        $resultLibrarySubjectList = mysqli_query($this->con, $queryLibrarySubjectList);
        $responseLibrarySubjectList = array();

        while ($row = mysqli_fetch_array($resultLibrarySubjectList)) {
            array_push($responseLibrarySubjectList, array(
                '1' => $row['subject_id'],
                '2' => $this->getSubjectTitleFromSubjectId($row['subject_id']),
                '3' => $this->getSubjectHasImageFromSubjectId($row['subject_id']),
                '4' => $this->getSubjectImageLinkFromSubjectId($row['subject_id']),
                '5' => $this->getSubjectAbbFromSubjectId($row['subject_id'])
            ));
        }

        function compare_name($a, $b)
        {
            return strnatcmp($a['2'], $b['2']);
        }

        usort($responseLibrarySubjectList, 'compare_name');

        return $responseLibrarySubjectList;
    }

    public function getSubjectTitleFromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_title FROM subjects WHERE subject_id = ?");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $stmt->bind_result($subjectTitle);
                $stmt->fetch();
                $stmt->close();
                return $subjectTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSubjectAbbFromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_abb FROM subjects WHERE subject_id = ?");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $stmt->bind_result($subjectAbb);
                $stmt->fetch();
                $stmt->close();
                return $subjectAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSubjectDescriptionFromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_description FROM subjects WHERE subject_id = ?;");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $stmt->bind_result($subjectDescription);
                $stmt->fetch();
                $stmt->close();
                return $subjectDescription;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseYearIdFromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT course_year_id FROM subjects WHERE subject_id = ?");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseYearId);
                $stmt->fetch();
                $stmt->close();
                return $courseYearId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSubjectHasImageFromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_has_image FROM subjects WHERE subject_id = ?");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $stmt->bind_result($subjectHasImage);
                $stmt->fetch();
                $stmt->close();
                return $subjectHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSubjectImageLinkFromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_image_link FROM subjects WHERE subject_id = ?");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $stmt->bind_result($subjectImageLink);
                $stmt->fetch();
                $stmt->close();
                return $subjectImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSubjectsFromCourseYearId($courseYearId)
    {
        $isDeleted = 0;
        try {
            $queryListOfQuizOverallLeaderboard = "SELECT * FROM subjects where course_year_id = $courseYearId and is_deleted = $isDeleted;";
            $resultListOfQuizOverallLeaderboard = mysqli_query($this->con, $queryListOfQuizOverallLeaderboard);
            $incrementer = 0;
            while ($row = mysqli_fetch_array($resultListOfQuizOverallLeaderboard)) {
                $incrementer++;
            }
            return $incrementer;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function studentHasTheSubject($subjectId, $userAccountId)
    {
        $isDeleted = 0;
        $stmt = $this->con->prepare("SELECT subject_student_id FROM subject_students WHERE student_id = ? AND subject_id = ? AND 
            is_deleted = ?;");
        $stmt->bind_param("iii", $userAccountId, $subjectId, $isDeleted);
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

    public function teacherHasTheSubject($discussSubjectId, $userAccountId)
    {
        $isDeleted = 0;
        $stmt = $this->con->prepare("SELECT subject_teacher_id FROM subject_teachers WHERE teacher_id = ? AND subject_id = ? AND 
            is_deleted = ?;");
        $stmt->bind_param("iii", $userAccountId, $discussSubjectId, $isDeleted);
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

    public function appStructureListOfSubjects($isDeleted)
    {
        try {
            $queryListOfSubjects = "SELECT subject_id, subject_title, subject_abb, subject_has_image,
            subject_image_link, course_year_id, course_id, has_course_sem, has_course_unit
            FROM subjects where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfSubjects = array();
            $chapter = new chapter();
            $course = new course();
            $subject = new subject();

            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $subjectTitle = $row['subject_title'];
                $subjectAbb = $row['subject_abb'];
                $subjectHasImage = $row['subject_has_image'];
                $subjectImageLink = $row['subject_image_link'];

                $courseYearId = $row['course_year_id'];
                $courseId = $row['course_id'];
                $courseHasSem = $row['has_course_sem'];
                $courseHasUnit = $row['has_course_unit'];

                $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                $courseTitle = $course->getCourseTitleFromCourseId($courseId);

                if ($courseHasSem > 0) {
                    $courseSemId = $subject->getCourseSemIdFromSubjectId($subjectId);
                    $courseSemTitle = $course->getCourseSemTitleFromCourseSemId($courseSemId);
                } else {
                    $courseSemTitle = "";
                }

                if ($courseHasUnit > 0) {
                    $courseUnitId = $subject->getCourseUnitIdFromSubjectId($subjectId);
                    $courseUnitTitle = $course->getCourseUnitTitleFromCourseUnitId($courseUnitId);
                } else {
                    $courseUnitTitle = "";
                }

                $numberOfChapters = $chapter->getNumberOfChaptersFromSubjectId($subjectId);

                array_push($responseListOfSubjects, array(
                    '1' => $subjectId,
                    '2' => $subjectTitle,
                    '3' => $subjectAbb,
                    '4' => $subjectHasImage,
                    '5' => $subjectImageLink,

                    '6' => $courseTitle,
                    '7' => $courseYearTitle,
                    '8' => $courseHasSem,
                    '9' => $courseSemTitle,

                    'a' => $courseHasUnit,
                    'b' => $courseUnitTitle,

                    'c' => $numberOfChapters
                ));
            }

            if (isset($responseListOfSubjects)) {
                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function makeSubjectCourseSemConnection($subjectId, $courseSemId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO subject_course_sem (subject_id, course_sem_id,
            date_created,date_modified) VALUES (?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiss", $subjectId, $courseSemId, $dateCreated, $dateCreated);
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

    private function makeSubjectCourseUnitConnection($subjectId, $courseUnitId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO subject_course_unit (subject_id, course_unit_id,
            date_created,date_modified) VALUES (?,?,?,?);");
            $dateCreated = getServerTimeComplete();

            $stmt->bind_param("iiss", $subjectId, $courseUnitId, $dateCreated, $dateCreated);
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

    public function getIsDeletedFromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM subjects WHERE subject_id = ?;");
            $stmt->bind_param("i", $subjectId);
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

    private function getIsDeletedFromSubjectStudentId($subjectStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM subject_students WHERE subject_student_id = ?;");
            $stmt->bind_param("i", $subjectStudentId);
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

    private function getStudentIdFromSubjectStudentId($subjectStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT student_id FROM subject_students WHERE subject_student_id = ?;");
            $stmt->bind_param("i", $subjectStudentId);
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

    private function getSubjectIdFromSubjectStudentId($subjectStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_id FROM subject_students WHERE subject_student_id = ?;");
            $stmt->bind_param("i", $subjectStudentId);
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

    private function getIsOptionalFromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_optional FROM subjects WHERE subject_id = ?;");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $stmt->bind_result($isOptional);
                $stmt->fetch();
                $stmt->close();
                return $isOptional;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfStudentsFromSubjectIdAndSchoolDivId($subjectId, $schoolDivId)
    {
        try {
            $isDeleted = 0;
            $queryListOfStudentsInSubjectDivision = "SELECT * FROM subject_students where is_deleted = $isDeleted and is_deleted_by_student = $isDeleted 
            and school_div_id = $schoolDivId and subject_id = $subjectId ORDER BY date_created DESC;";
            $iterator = 0;

            $resultListOfStudentsInSubjectDivision = mysqli_query($this->con, $queryListOfStudentsInSubjectDivision);
            while ($row = mysqli_fetch_array($resultListOfStudentsInSubjectDivision)) {
                $iterator++;
            }
            return $iterator;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function updateSubjectCourseSemConnection($subjectId, $courseSemId)
    {
        if ($this->connectionExistsSubjectCourseSem($subjectId, $courseSemId)) {
            /* Do nothing */
            return true;
        } else {
            if ($this->makeSubjectCourseSemConnection($subjectId, $courseSemId)) {
                return true;
            } else {
                return false;
            }
        }
    }

    private function updateSubjectCourseUnitConnection($subjectId, $courseUnitId)
    {
        if ($this->connectionExistsSubjectCourseUnit($subjectId, $courseUnitId)) {
            /* Do nothing */
            return true;
        } else {
            if ($this->makeSubjectCourseUnitConnection($subjectId, $courseUnitId)) {
                return true;
            } else {
                return false;
            }
        }
    }

    public function getHasCourseSemFromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_course_sem FROM subjects WHERE subject_id = ?");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasCourseSem);
                $stmt->fetch();
                $stmt->close();
                return $hasCourseSem;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasCourseUnitFromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_course_unit FROM subjects WHERE subject_id = ?");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasCourseUnit);
                $stmt->fetch();
                $stmt->close();
                return $hasCourseUnit;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseIdFromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT course_id FROM subjects WHERE subject_id = ?");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseId);
                $stmt->fetch();
                $stmt->close();
                return $courseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function connectionExistsSubjectCourseSem($subjectId, $courseSemId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_course_sem_id FROM subject_course_sem WHERE subject_id = ? AND course_sem_id = ?;");
            $stmt->bind_param("ii", $subjectId, $courseSemId);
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

    private function connectionExistsSubjectCourseUnit($subjectId, $courseUnitId)
    {
        try {
            $stmt = $this->con->prepare("SELECT subject_course_unit_id FROM subject_course_unit WHERE subject_id = ? AND course_unit_id = ?;");
            $stmt->bind_param("ii", $subjectId, $courseUnitId);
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

    public function getCourseSemIdFromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT course_sem_id FROM subject_course_sem WHERE subject_id = ?;");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseSemId);
                $stmt->fetch();
                $stmt->close();
                return $courseSemId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseUnitIdFromSubjectId($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT course_unit_id FROM subject_course_unit WHERE subject_id = ?;");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseUnitId);
                $stmt->fetch();
                $stmt->close();
                return $courseUnitId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualSubject($subjectId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_optional, subject_title, subject_abb, subject_has_image, 
            subject_image_link,subject_description,course_id,course_year_id,has_course_sem,has_course_unit,
            quiz_difficulty_gradient,aayaa_exam_average,aayaa_exam_high,aayaa_exam_low,
            is_deleted,created_by_user_prime_id,
            created_by_user_account_id,created_by_user_sub_account_type,date_created, date_modified 
            FROM subjects WHERE subject_id = ?;");
            $stmt->bind_param("i", $subjectId);
            if ($stmt->execute()) {
                $stmt->bind_result($isOptional, $subjectTitle, $subjectAbb, $subjectHasImage, $subjectImageLink, $subjectDescription,
                    $courseId, $courseYearId, $hasCourseSem, $hasCourseUnit, $quizDifficultyGradient, $aayaaExamAverage, $aayaaExamHigh,
                    $aayaaExamLow, $isDeleted, $createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType,
                    $dateCreated, $dateModified);
                $stmt->fetch();
                $user = new user();
                $stream = new stream();
                $course = new course();
                $subject = new subject();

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

                $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($courseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($courseYearId);
                $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($courseYearId);

                $courseTitle = $course->getCourseTitleFromCourseId($courseId);
                $courseAbb = $course->getCourseAbbFromCourseId($courseId);
                $courseHasImage = $course->getCourseHasImageFromCourseId($courseId);
                $courseImageLink = $course->getCourseImageLinkFromCourseId($courseId);

                $streamId = $course->getStreamIdFromCourseId($courseId);
                $streamTitle = $stream->getStreamTitleFromStreamId($streamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($streamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($streamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($streamId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $returnArray["1"] = $subjectId;
                $returnArray["2"] = $subjectTitle;
                $returnArray["3"] = $subjectDescription;
                $returnArray["4"] = $subjectAbb;
                $returnArray["5"] = $subjectHasImage;
                $returnArray["6"] = $subjectImageLink;
                $returnArray["7"] = $isDeleted;
                $returnArray["8"] = $isOptional;

                $returnArray["9"] = $createdByUserName;
                $returnArray["a"] = $createdByUserHasImage;
                $returnArray["b"] = $createdByUserImageLink;
                $returnArray["c"] = $createdByUserAbb;
                $returnArray["d"] = $createdByUserSubAccountType;
                $returnArray["e"] = $dateCreated;
                $returnArray["f"] = $dateModified;

                $returnArray["g"] = $streamId;
                $returnArray["h"] = $streamTitle;
                $returnArray["i"] = $streamAbb;
                $returnArray["j"] = $streamHasImage;
                $returnArray["k"] = $streamImageLink;

                $returnArray["l"] = $courseId;
                $returnArray["m"] = $courseTitle;
                $returnArray["n"] = $courseAbb;
                $returnArray["o"] = $courseHasImage;
                $returnArray["p"] = $courseImageLink;

                $returnArray["q"] = $courseYearId;
                $returnArray["r"] = $courseYearTitle;
                $returnArray["s"] = $courseYearAbb;
                $returnArray["t"] = $courseYearHasImage;
                $returnArray["u"] = $courseYearImageLink;

                $returnArray["v"] = $hasCourseSem;
                $returnArray["w"] = $courseSemId;
                $returnArray["x"] = $courseSemTitle;
                $returnArray["y"] = $courseSemAbb;
                $returnArray["z"] = $courseSemHasImage;
                $returnArray["a1"] = $courseSemImageLink;

                $returnArray["a2"] = $hasCourseUnit;
                $returnArray["a3"] = $courseUnitId;
                $returnArray["a4"] = $courseUnitTitle;
                $returnArray["a5"] = $courseUnitAbb;
                $returnArray["a6"] = $courseUnitHasImage;
                $returnArray["a7"] = $courseUnitImageLink;

                $returnArray["a8"] = $quizDifficultyGradient;
                $returnArray["a9"] = $aayaaExamAverage + 0;
                $returnArray["b1"] = $aayaaExamHigh + 0;
                $returnArray["b2"] = $aayaaExamLow + 0;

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


    public function selectAllSubjects()
    {
        try {
            $isDeleted = 0;
            $queryListOfSubjects = "SELECT subject_id,subject_title,subject_has_image,subject_image_link,subject_abb,subject_description 
            FROM subjects where is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfSubjects = array();

            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $subjectTitle = $row['subject_title'];
                $subjectHasImage = $row['subject_has_image'];
                $subjectImageLink = $row['subject_image_link'];
                $subjectAbb = $row['subject_abb'];
                $subjectDescription = $row['subject_description'];

                array_push($responseListOfSubjects, array(
                    '1' => $subjectId,
                    '2' => $subjectTitle,
                    '3' => $subjectDescription,
                    '4' => $subjectHasImage,
                    '5' => $subjectImageLink,
                    '6' => $subjectAbb
                ));
            }

            if (isset($responseListOfSubjects)) {
                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllCourseSubjects($selectId)
    {
        try {
            $isDeleted = 0;
            $queryListOfSubjects = "SELECT subject_id,subject_title,subject_has_image,subject_image_link,subject_abb,subject_description
            FROM subjects where is_deleted = $isDeleted AND course_id = $selectId ORDER BY date_created DESC;";
            $responseListOfSubjects = array();

            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $subjectTitle = $row['subject_title'];
                $subjectHasImage = $row['subject_has_image'];
                $subjectImageLink = $row['subject_image_link'];
                $subjectAbb = $row['subject_abb'];
                $subjectDescription = $row['subject_description'];

                array_push($responseListOfSubjects, array(
                    '1' => $subjectId,
                    '2' => $subjectTitle,
                    '3' => $subjectDescription,
                    '4' => $subjectHasImage,
                    '5' => $subjectImageLink,
                    '6' => $subjectAbb
                ));
            }

            if (isset($responseListOfSubjects)) {
                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllCourseYearSubjects($selectId)
    {
        try {
            $isDeleted = 0;
            $queryListOfSubjects = "SELECT subject_id,subject_title,subject_has_image,subject_image_link,subject_abb,subject_description
            FROM subjects where is_deleted = $isDeleted AND course_year_id = $selectId ORDER BY date_created DESC;";
            $responseListOfSubjects = array();

            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $subjectTitle = $row['subject_title'];
                $subjectHasImage = $row['subject_has_image'];
                $subjectImageLink = $row['subject_image_link'];
                $subjectAbb = $row['subject_abb'];
                $subjectDescription = $row['subject_description'];

                array_push($responseListOfSubjects, array(
                    '1' => $subjectId,
                    '2' => $subjectTitle,
                    '3' => $subjectDescription,
                    '4' => $subjectHasImage,
                    '5' => $subjectImageLink,
                    '6' => $subjectAbb
                ));
            }

            if (isset($responseListOfSubjects)) {
                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllCourseYearSubjectsOfDivision($selectId, $schoolDivId)
    {
        try {
            $subject = new subject();

            $isDeleted = 0;
            $queryListOfSubjects = "SELECT subject_id,subject_title,subject_has_image,subject_image_link,subject_abb
            FROM subjects where is_deleted = $isDeleted AND course_year_id = $selectId ORDER BY date_created DESC;";
            $responseListOfSubjects = array();

            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $subjectTitle = $row['subject_title'];
                $subjectHasImage = $row['subject_has_image'];
                $subjectImageLink = $row['subject_image_link'];
                $subjectAbb = $row['subject_abb'];

                if ($subject->checkIfDivisionExistsUndeletedInSubjectDivisionTeacher($subjectId, $schoolDivId)) {
                    $subjectDescription = "Taught by - " . $subject->getNamesOfTeachersWhoTeachSubjectInDivision($subjectId, $schoolDivId);
                } else {
                    $subjectDescription = "No teachers teach this subject for this division";
                }

                array_push($responseListOfSubjects, array(
                    '1' => $subjectId,
                    '2' => $subjectTitle,
                    '3' => $subjectDescription,
                    '4' => $subjectHasImage,
                    '5' => $subjectImageLink,
                    '6' => $subjectAbb
                ));
            }

            if (isset($responseListOfSubjects)) {

                function compare_name($a, $b)
                {
                    return strnatcmp($a['2'], $b['2']);
                }

                usort($responseListOfSubjects, 'compare_name');

                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllCourseSemSubjects($selectId)
    {
        try {
            $subject = new subject();
            $queryListOfSubjects = "SELECT subject_id FROM subject_course_sem where course_sem_id = $selectId 
            ORDER BY date_created DESC;";
            $responseListOfSubjects = array();

            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $isDeleted = $subject->getIsDeletedFromSubjectId($subjectId);
                if ($isDeleted == 0) {
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectDescription = $subject->getSubjectDescriptionFromSubjectId($subjectId);

                    array_push($responseListOfSubjects, array(
                        '1' => $subjectId,
                        '2' => $subjectTitle,
                        '3' => $subjectDescription,
                        '4' => $subjectHasImage,
                        '5' => $subjectImageLink,
                        '6' => $subjectAbb
                    ));
                }
            }

            if (isset($responseListOfSubjects)) {
                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllCourseUnitSubjects($selectId)
    {
        try {
            $subject = new subject();
            $queryListOfSubjects = "SELECT subject_id FROM subject_course_unit where course_unit_id = $selectId 
            ORDER BY date_created DESC;";
            $responseListOfSubjects = array();

            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $isDeleted = $subject->getIsDeletedFromSubjectId($subjectId);
                if ($isDeleted == 0) {
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectDescription = $subject->getSubjectDescriptionFromSubjectId($subjectId);

                    array_push($responseListOfSubjects, array(
                        '1' => $subjectId,
                        '2' => $subjectTitle,
                        '3' => $subjectDescription,
                        '4' => $subjectHasImage,
                        '5' => $subjectImageLink,
                        '6' => $subjectAbb
                    ));
                }
            }

            if (isset($responseListOfSubjects)) {
                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentSubjects($studentId)
    {
        try {
            $subject = new subject();
            $queryListOfSubjects = "SELECT subject_id,is_deleted,subject_student_id FROM subject_students 
            where student_id = $studentId ORDER BY date_created asc;";
            $responseListOfSubjects = array();

            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $isDeleted = $row['is_deleted'];
                $subjectStudentId = $row['subject_student_id'];
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $subjectIsOptional = $subject->getIsOptionalFromSubjectId($subjectId);

                array_push($responseListOfSubjects, array(
                    '1' => $subjectStudentId,
                    '2' => $subjectTitle,
                    '3' => $subjectIsOptional,
                    '4' => $subjectHasImage,
                    '5' => $subjectImageLink,
                    '6' => $subjectAbb,
                    '7' => $isDeleted
                ));
            }

            if (isset($responseListOfSubjects)) {
                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addRemoveStudentSubject($subjectStudentId, $schoolId)
    {
        try {
            $subject = new subject();
            $isDeleted = $subject->getIsDeletedFromSubjectStudentId($subjectStudentId);
            $studentId = $subject->getStudentIdFromSubjectStudentId($subjectStudentId);
            $subjectId = $subject->getSubjectIdFromSubjectStudentId($subjectStudentId);
            $isOptional = $subject->getIsOptionalFromSubjectId($subjectId);
            if ($isOptional > 0) {
                if ($isDeleted > 0) {
                    $newIsDeleted = 0;
                    if ($subject->setIsDeletedFromSubjectStudentId($newIsDeleted, $subjectStudentId)) {
                        $subject->notifyStudentAndGuardianOfSubjectOptIn($studentId, $subjectId, $schoolId);
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    $newIsDeleted = 1;
                    if ($subject->setIsDeletedFromSubjectStudentId($newIsDeleted, $subjectStudentId)) {
                        $subject->notifyStudentAndGuardianOfSubjectOptOut($studentId, $subjectId, $schoolId);
                        return true;
                    } else {
                        return false;
                    }
                }
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setIsDeletedFromSubjectStudentId($newIsDeleted, $subjectStudentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE subject_students SET is_deleted = ?,date_modified = ?
            WHERE subject_students.subject_student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $newIsDeleted, $dateModified, $subjectStudentId);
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

    private function notifyStudentAndGuardianOfSubjectOptIn($studentId, $subjectId, $schoolId)
    {
        /* SMS SENT */
        $user = new user();
        $school = new school();
        $student = new student();
        $guardian = new guardian();
        $notification = new notifications();
        $subject = new subject();

        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
        $userId = $user->getUserIdFromPrimeId($userPrimeId);

        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Sc";
        $sendSms = true;
        $studentName = $student->getStudentNameFromStudentId($studentId);
        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $typeId = "student_subject_changes";
        $lines = array();
        $groupTag = "school";

        $contentTitle = "You have been opted in for the subject " . $subjectTitle;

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

        $contentText = "The subject has been added to your list of subjects.";

        $smsText = $contentTitle . " " . $contentText . " - Sent by Aya app";

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
            $userId, $userPrimeId, $studentId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

        /* Guardian */
        $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
        $contentTitle = $studentName . " has opted in for the subject " . $subjectTitle;
        $contentText = "The subject has been added to the student's list of subjects.";
        $smsText = $contentTitle . " " . $contentText . " - Sent by Aya app";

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

    private function notifyStudentAndGuardianOfSubjectOptOut($studentId, $subjectId, $schoolId)
    {
        /* SMS SENT */
        $user = new user();
        $school = new school();
        $student = new student();
        $guardian = new guardian();
        $notification = new notifications();
        $subject = new subject();

        $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $userPrimeId = $student->getStudentUserPrimeIdFromStudentId($studentId);
        $userSubAccountType = $student->getUserSubAccountTypeFromStudentId($studentId);
        $userId = $user->getUserIdFromPrimeId($userPrimeId);

        $isDismissible = 1;
        $dateExpiry = getServerTimeComplete();
        $activityTag = "";
        $largeIconAbb = "Sc";
        $sendSms = true;
        $studentName = $student->getStudentNameFromStudentId($studentId);
        $isPrime = true;
        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "moderate";
        $typeId = "student_subject_changes";
        $lines = array();
        $groupTag = "school";

        $contentTitle = "You have been opted out of the subject " . $subjectTitle;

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

        $contentText = "The subject has been removed from your list of subjects.";

        $smsText = $contentTitle . " " . $contentText . " - Sent by Aya app";

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $isPrime,
            $userId, $userPrimeId, $studentId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconImageLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);

        /* Guardian */
        $numberOfGuardians = $guardian->getNumberOfGuardiansForStudentId($studentId);
        $contentTitle = $studentName . " has opted out of the subject " . $subjectTitle;
        $contentText = "The subject has been removed from student's list of subjects.";
        $smsText = $contentTitle . " " . $contentText . " - Sent by Aya app";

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

    public function selectAllSchoolSubjectsForTeacher($schoolId, $selectId)
    {
        try {
            $school = new school();
            $teacher = new teacher();
            $responseListOfSubjects = array();

            $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
            $isDeleted = 0;

            $queryListOfSchoolStreams = "SELECT stream_schools_id FROM stream_schools where is_deleted = $isDeleted 
            AND guest_school_id = $guestSchoolId ORDER BY date_created DESC;";
            $resultListOfSchoolStreams = mysqli_query($this->con, $queryListOfSchoolStreams);
            while ($row = mysqli_fetch_array($resultListOfSchoolStreams)) {
                $streamSchoolId = $row['stream_schools_id'];
                $queryListOfSchoolCourses = "SELECT course_id FROM courses_offered_by_schools where is_deleted = $isDeleted 
                AND stream_schools_id = $streamSchoolId ORDER BY date_created DESC;";
                $resultListOfSchoolCourses = mysqli_query($this->con, $queryListOfSchoolCourses);
                while ($row = mysqli_fetch_array($resultListOfSchoolCourses)) {
                    $courseId = $row['course_id'];
                    $queryListOfSubjects = "SELECT subject_id,subject_title,subject_has_image,subject_image_link,subject_abb,subject_description
                    FROM subjects where is_deleted = $isDeleted AND course_id = $courseId ORDER BY subject_title asc;";
                    $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
                    while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                        $subjectId = $row['subject_id'];
                        if ($teacher->checkIfSubjectExistsNonDeletedInTeacherSubjects($subjectId, $selectId)) {
                            /*Do nothing*/
                        } else {
                            $subjectTitle = $row['subject_title'];
                            $subjectHasImage = $row['subject_has_image'];
                            $subjectImageLink = $row['subject_image_link'];
                            $subjectAbb = $row['subject_abb'];
                            $subjectDescription = $row['subject_description'];

                            array_push($responseListOfSubjects, array(
                                '1' => $subjectId,
                                '2' => $subjectTitle,
                                '3' => $subjectDescription,
                                '4' => $subjectHasImage,
                                '5' => $subjectImageLink,
                                '6' => $subjectAbb
                            ));
                        }
                    }
                }
            }

            if (isset($responseListOfSubjects)) {
                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllSchoolSubjects($schoolId)
    {
        try {
            $school = new school();
            $responseListOfSubjects = array();

            $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
            $isDeleted = 0;

            $queryListOfSchoolStreams = "SELECT stream_schools_id FROM stream_schools where is_deleted = $isDeleted 
            AND guest_school_id = $guestSchoolId ORDER BY date_created DESC;";
            $resultListOfSchoolStreams = mysqli_query($this->con, $queryListOfSchoolStreams);
            while ($row = mysqli_fetch_array($resultListOfSchoolStreams)) {
                $streamSchoolId = $row['stream_schools_id'];
                $queryListOfSchoolCourses = "SELECT course_id FROM courses_offered_by_schools where is_deleted = $isDeleted 
                AND stream_schools_id = $streamSchoolId ORDER BY date_created DESC;";
                $resultListOfSchoolCourses = mysqli_query($this->con, $queryListOfSchoolCourses);
                while ($row = mysqli_fetch_array($resultListOfSchoolCourses)) {
                    $courseId = $row['course_id'];
                    $queryListOfSubjects = "SELECT subject_id,subject_title,subject_has_image,subject_image_link,subject_abb,subject_description
                    FROM subjects where is_deleted = $isDeleted AND course_id = $courseId ORDER BY subject_title asc;";
                    $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
                    while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                        $subjectId = $row['subject_id'];
                        $subjectTitle = $row['subject_title'];
                        $subjectHasImage = $row['subject_has_image'];
                        $subjectImageLink = $row['subject_image_link'];
                        $subjectAbb = $row['subject_abb'];
                        $subjectDescription = $row['subject_description'];

                        array_push($responseListOfSubjects, array(
                            '1' => $subjectId,
                            '2' => $subjectTitle,
                            '3' => $subjectDescription,
                            '4' => $subjectHasImage,
                            '5' => $subjectImageLink,
                            '6' => $subjectAbb
                        ));
                    }
                }
            }

            if (isset($responseListOfSubjects)) {
                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfDivisionExistsUndeletedInSubjectDivisionTeacher($subjectId, $schoolDivId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_div_teacher_id FROM school_div_teachers 
            WHERE subject_id = ? AND school_div_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $subjectId, $schoolDivId, $isDeleted);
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

    private function getNamesOfTeachersWhoTeachSubjectInDivision($subjectId, $schoolDivId)
    {
        $teacher = new teacher();
        $response = "";
        $isDeleted = 0;
        $iterator = 0;
        $queryListOfSchoolDivisionSubjectTeachers = "select teacher_id from school_div_teachers where is_deleted = $isDeleted 
        and school_div_id = $schoolDivId and subject_id = $subjectId order by date_created DESC;";

        $resultListOfSchoolDivisionSubjectTeachers = mysqli_query($this->con, $queryListOfSchoolDivisionSubjectTeachers);
        while ($row = mysqli_fetch_array($resultListOfSchoolDivisionSubjectTeachers)) {
            $teacherId = $row['teacher_id'];
            $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
            if ($iterator == 0) {
                $response = $response . " " . $teacherName;
            } else {
                $response = $response . ", " . $teacherName;
            }
            $iterator++;
        }
        $response = $response . ".";
        return $response;
    }

    public function selectTeacherSubject($selectId)
    {
        try {
            $isDeleted = 0;
            $subject = new subject();
            $course = new course();

            $queryListOfSubjects = "SELECT subject_id FROM subject_teachers where teacher_id = $selectId 
            and is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfSubjects = array();

            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $isDeleted = $subject->getIsDeletedFromSubjectId($subjectId);
                if ($isDeleted == 0) {
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $courseYearId = $subject->getCourseYearIdFromSubjectId($subjectId);
                    $courseId = $subject->getCourseIdFromSubjectId($subjectId);
                    $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                    $courseTitle = $course->getCourseTitleFromCourseId($courseId);
                    $subjectDescription = "Course - " . $courseTitle . ", Year - " . $courseYearTitle;

                    array_push($responseListOfSubjects, array(
                        '1' => $subjectId,
                        '2' => $subjectTitle,
                        '3' => $subjectDescription,
                        '4' => $subjectHasImage,
                        '5' => $subjectImageLink,
                        '6' => $subjectAbb
                    ));
                }
            }

            if (isset($responseListOfSubjects)) {
                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectTeacherSchoolDivSubject($userAccountId, $selectId)
    {
        try {
            $isDeleted = 0;
            $subject = new subject();

            $queryListOfSubjects = "SELECT subject_id FROM school_div_teachers where teacher_id = $userAccountId 
            and school_div_id = $selectId and is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfSubjects = array();

            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $isDeleted = $subject->getIsDeletedFromSubjectId($subjectId);
                if ($isDeleted == 0) {
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                    $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                    $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                    $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                    $subjectDescription = "";

                    array_push($responseListOfSubjects, array(
                        '1' => $subjectId,
                        '2' => $subjectTitle,
                        '3' => $subjectDescription,
                        '4' => $subjectHasImage,
                        '5' => $subjectImageLink,
                        '6' => $subjectAbb
                    ));
                }
            }

            if (isset($responseListOfSubjects)) {
                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectStudentAllUnAvailableSubjects($selectId)
    {
        try {
            $subject = new subject();
            $student = new student();
            $schoolDivId = $student->getSchoolDivIdFromStudentId($selectId);
            $isDeleted = 1;
            $queryListOfSubjects = "SELECT subject_student_id,subject_id,is_deleted_by_student FROM subject_students 
            where is_deleted = $isDeleted and student_id = $selectId and school_div_id = $schoolDivId
            ORDER BY date_created DESC;";
            $responseListOfSubjects = array();

            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $subjectStudentId = $row['subject_student_id'];
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $isDeletedByStudent = $row['is_deleted_by_student'];
                if ($isDeletedByStudent > 0) {
                    $subjectDescription = "This subject was removed by the student.";
                } else {
                    $subjectDescription = "";
                }

                array_push($responseListOfSubjects, array(
                    '1' => $subjectStudentId,
                    '2' => $subjectTitle,
                    '3' => $subjectDescription,
                    '4' => $subjectHasImage,
                    '5' => $subjectImageLink,
                    '6' => $subjectAbb
                ));
            }

            if (isset($responseListOfSubjects)) {
                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectStudentAllAvailableSubjects($selectId)
    {
        try {
            $subject = new subject();
            $student = new student();
            $schoolDivId = $student->getSchoolDivIdFromStudentId($selectId);
            $isDeleted = 0;
            $queryListOfSubjects = "SELECT subject_student_id,subject_id,is_deleted_by_student FROM subject_students 
            where is_deleted = $isDeleted and student_id = $selectId and school_div_id = $schoolDivId
            ORDER BY date_created DESC;";
            $responseListOfSubjects = array();

            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $subjectStudentId = $row['subject_student_id'];
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);
                $subjectHasImage = $subject->getSubjectHasImageFromSubjectId($subjectId);
                $subjectImageLink = $subject->getSubjectImageLinkFromSubjectId($subjectId);
                $subjectAbb = $subject->getSubjectAbbFromSubjectId($subjectId);
                $isDeletedByStudent = $row['is_deleted_by_student'];
                if ($isDeletedByStudent > 0) {
                    $subjectDescription = "This subject was removed by the student.";
                } else {
                    $subjectDescription = "";
                }

                array_push($responseListOfSubjects, array(
                    '1' => $subjectStudentId,
                    '2' => $subjectTitle,
                    '3' => $subjectDescription,
                    '4' => $subjectHasImage,
                    '5' => $subjectImageLink,
                    '6' => $subjectAbb
                ));
            }

            if (isset($responseListOfSubjects)) {
                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStudentSubjectsDivisions($studentId, $schoolDivId)
    {
        try {
            $subject = new subject();
            $teacher = new teacher();

            $responseListOfSubjects = array();

            $isDeleted = 0;
            $queryListOfSubjects = "SELECT teacher_id, subject_id FROM school_div_teachers where is_deleted = $isDeleted 
            and school_div_id = $schoolDivId;";
            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $teacherId = $row['teacher_id'];
                if ($subject->studentHasTheSubject($subjectId, $studentId)) {
                    $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                    $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                    array_push($responseListOfSubjects, array(
                        '1' => $subjectId,
                        '2' => $schoolDivId,
                        '3' => $teacherId,
                        '4' => $subjectTitle,
                        '6' => $teacherName
                    ));
                }
            }

            function compare_name($a, $b)
            {
                return strnatcmp($a['4'], $b['4']);
            }

            usort($responseListOfSubjects, 'compare_name');

            if (isset($responseListOfSubjects)) {
                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfTeacherSubjectsDivisions($userAccountId)
    {
        try {
            $subject = new subject();
            $division = new division();

            $responseListOfSubjects = array();

            $isDeleted = 0;
            $queryListOfSubjects = "SELECT school_div_id, subject_id FROM school_div_teachers where is_deleted = $isDeleted 
            and teacher_id = $userAccountId;";
            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $schoolDivId = $row['school_div_id'];

                $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                array_push($responseListOfSubjects, array(
                    '1' => $subjectId,
                    '2' => $schoolDivId,
                    '4' => $subjectTitle,
                    '5' => $schoolDivisionName
                ));
            }

            function compare_name($a, $b)
            {
                return strnatcmp($a['4'], $b['4']);
            }

            usort($responseListOfSubjects, 'compare_name');

            if (isset($responseListOfSubjects)) {
                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolSubjectsDivisions($schoolId)
    {
        try {
            $subject = new subject();
            $division = new division();
            $teacher = new teacher();

            $responseListOfSubjects = array();

            $isDeleted = 0;
            $queryListOfSubjects = "SELECT school_div_id, subject_id, teacher_id FROM school_div_teachers 
            where is_deleted = $isDeleted and school_id = $schoolId;";
            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $schoolDivId = $row['school_div_id'];
                $teacherId = $row['teacher_id'];

                $teacherName = $teacher->getTeacherNameFromTeacherId($teacherId);
                $schoolDivisionName = $division->getDivisionNameFromSchoolDivisionId($schoolDivId);
                $subjectTitle = $subject->getSubjectTitleFromSubjectId($subjectId);

                array_push($responseListOfSubjects, array(
                    '1' => $subjectId,
                    '2' => $schoolDivId,
                    '3' => $teacherId,
                    '4' => $subjectTitle,
                    '5' => $schoolDivisionName,
                    '6' => $teacherName
                ));
            }

            function compare_name($a, $b)
            {
                return strnatcmp($a['4'], $b['4']);
            }

            usort($responseListOfSubjects, 'compare_name');

            if (isset($responseListOfSubjects)) {
                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function downloadAllSubjectList()
    {
        try {

            $responseListOfSubjects = array();
            $queryListOfSubjects = "SELECT subject_id,subject_title,subject_has_image,subject_image_link,subject_abb,subject_description
                    FROM subjects where is_deleted = 0 ORDER BY subject_title asc;";
            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                $subjectTitle = $row['subject_title'];
                $subjectHasImage = $row['subject_has_image'];
                $subjectImageLink = $row['subject_image_link'];
                $subjectAbb = $row['subject_abb'];
                $subjectDescription = $row['subject_description'];

                array_push($responseListOfSubjects, array(
                    'Id' => $subjectId,
                    'Title' => $subjectTitle,
                    'Description' => $subjectDescription,
                    'Has image' => $subjectHasImage,
                    'Image link' => $subjectImageLink,
                    'Abb' => $subjectAbb
                ));
            }

            if (isset($responseListOfSubjects)) {
                function cleanData(&$str)
                {
                    if ($str == 't') $str = 'TRUE';
                    if ($str == 'f') $str = 'FALSE';
                    if (preg_match("/^0/", $str) || preg_match("/^\+?\d{8,}$/", $str) || preg_match("/^\d{4}.\d{1,2}.\d{1,2}/", $str)) {
                        $str = "'$str";
                    }
                    if (strstr($str, '"')) $str = '"' . str_replace('"', '""', $str) . '"';
                }

                // filename for download
                $filename = "aya__subject_list__at_" . date('d/m/Y') . ".csv";
                $filename = preg_replace('/\s+/', '_', $filename);

                header("Content-Disposition: attachment; filename=\"$filename\"");
                header("Content-Type: text/csv");

                $out = fopen("php://output", 'w');

                $flag = false;
                foreach ($responseListOfSubjects as $row) {
                    if (!$flag) {
                        // display field/column names as first row
                        fputcsv($out, array_keys($row), ',', '"');
                        $flag = true;
                    }
                    array_walk($row, __NAMESPACE__ . '\cleanData');
                    fputcsv($out, array_values($row), ',', '"');
                }

                fclose($out);

                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectTeacherAddDivisionSubject($courseYearId,$schoolDivId, $teacherId)
    {
        try {
            $subject = new subject();

            $isDeleted = 0;
            $responseListOfSubjects = array();
            $queryListOfSubjects = "SELECT subject_id,subject_title,subject_has_image,subject_image_link,subject_abb
            FROM subjects where is_deleted = $isDeleted AND course_year_id = $courseYearId ORDER BY subject_title ASC;";
            $resultListOfSubjects = mysqli_query($this->con, $queryListOfSubjects);
            while ($row = mysqli_fetch_array($resultListOfSubjects)) {
                $subjectId = $row['subject_id'];
                if($subject->teacherHasTheSubject($subjectId,$teacherId)){
                    $subjectTitle = $row['subject_title'];
                    $subjectHasImage = $row['subject_has_image'];
                    $subjectImageLink = $row['subject_image_link'];
                    $subjectAbb = $row['subject_abb'];

                    if ($subject->checkIfDivisionExistsUndeletedInSubjectDivisionTeacher($subjectId, $schoolDivId)) {
                        $subjectDescription = "Taught by - " . $subject->getNamesOfTeachersWhoTeachSubjectInDivision($subjectId, $schoolDivId);
                    } else {
                        $subjectDescription = "No teachers teach this subject for this division";
                    }

                    array_push($responseListOfSubjects, array(
                        '1' => $subjectId,
                        '2' => $subjectTitle,
                        '3' => $subjectDescription,
                        '4' => $subjectHasImage,
                        '5' => $subjectImageLink,
                        '6' => $subjectAbb
                    ));
                }
            }

            if (isset($responseListOfSubjects)) {
                return $responseListOfSubjects;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

