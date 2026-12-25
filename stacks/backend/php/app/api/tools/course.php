<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class course
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'user.php';
        require_once 'stream.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }


    public function courseYearHasSem($courseYearId){
        try {
            $stmt = $this->con->prepare("select has_course_sem from course_year where course_year_id = ?;");
            $stmt->bind_param("i", $courseYearId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseHasSem);
                $stmt->close();
                if ($courseHasSem == 1) {
                    return true;
                } else {
                    if ($courseHasSem == 0) {
                        return false;
                    }else{
                        return null;
                    }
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

    public function courseSemHasUnit($courseSemId){
        try {
            $stmt = $this->con->prepare("select has_course_unit from course_sem where course_sem_id = ?;");
            $stmt->bind_param("i", $courseSemId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseHasUnit);
                $stmt->close();
                if ($courseHasUnit == 1) {
                    return true;
                } else {
                    if ($courseHasUnit == 0) {
                        return false;
                    }else{
                        return null;
                    }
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

    public function getCurrentCourseSemId($courseYearId){
        try {
            $stmt = $this->con->prepare("select current_course_sem_id from course_year where course_year_id = ?;");
            $stmt->bind_param("i", $courseYearId);
            if ($stmt->execute()) {
                $stmt->bind_result($currentCourseSemId);
                $stmt->fetch();
                $stmt->close();
                return $currentCourseSemId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCurrentCourseSemUnitId($courseSemId){
        try {
            $stmt = $this->con->prepare("select current_course_unit_id from course_sem where course_sem_id = ?;");
            $stmt->bind_param("i", $courseSemId);
            if ($stmt->execute()) {
                $stmt->bind_result($currentCourseUnitId);
                $stmt->fetch();
                $stmt->close();
                return $currentCourseUnitId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseYearTitleFromCourseYearId($courseYearId){
        try {
            $stmt = $this->con->prepare("select course_year_title from course_year where course_year_id = ?;");
            $stmt->bind_param("i", $courseYearId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseYearTitle);
                $stmt->fetch();
                $stmt->close();
                return $courseYearTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseYearAbbFromCourseYearId($courseYearId){
        try {
            $stmt = $this->con->prepare("select course_year_abbreviation from course_year where course_year_id = ?;");
            $stmt->bind_param("i", $courseYearId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseYearAbb);
                $stmt->fetch();
                $stmt->close();
                return $courseYearAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseYearHasImageFromCourseYearId($courseYearId){
        try {
            $stmt = $this->con->prepare("select course_year_has_image from course_year where course_year_id = ?;");
            $stmt->bind_param("i", $courseYearId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseYearHasImage);
                $stmt->fetch();
                $stmt->close();
                return $courseYearHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseYearImageLinkFromCourseYearId($courseYearId){
        try {
            $stmt = $this->con->prepare("select course_year_image_link from course_year where course_year_id = ?;");
            $stmt->bind_param("i", $courseYearId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseYearImageLink);
                $stmt->fetch();
                $stmt->close();
                return $courseYearImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createCourse($courseTitle,$courseAbb,$streamId,$courseHasImage,
                                 $courseImageLink,$courseDescription,
                                 $userPrimeId,$userAccountId,$userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO courses (course_title, course_abbreviation,
            stream_id,course_has_image,course_image_link,course_description,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("ssiissiiisss", $courseTitle, $courseAbb,$streamId,$courseHasImage,
                $courseImageLink,$courseDescription,$isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function updateCourse($courseId,$isDeleted,$courseTitle,$courseAbb,
                                 $streamId,$courseHasImage,$courseImageLink,$courseDescription,
                                 $userPrimeId,$userAccountId,$userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE courses SET course_title = ?, course_abbreviation = ?, 
            stream_id = ?,course_has_image = ?,course_image_link = ?,course_description = ?,
            is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? WHERE courses.course_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssiissiiissi", $courseTitle, $courseAbb, $streamId, $courseHasImage,
                $courseImageLink,$courseDescription,$isDeleted, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateModified, $courseId);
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

    public function appStructureListOfCourses($isDeleted)
    {
        try {
            $responseListOfCourses = array();
            $user = new user();
            $stream = new stream();

            $queryListOfCourses = "SELECT course_id, course_title, course_description, course_abbreviation, course_has_image, 
            course_image_link, stream_id, created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type 
            FROM courses where is_deleted = $isDeleted ORDER BY date_created DESC;";

            $resultListOfCourses = mysqli_query($this->con, $queryListOfCourses);
            while ($row = mysqli_fetch_array($resultListOfCourses)) {
                $courseId = $row['course_id'];
                $courseTitle = $row['course_title'];
                $courseDescription = $row['course_description'];
                $courseAbb = $row['course_abbreviation'];
                $courseHasImage = $row['course_has_image'];
                $courseImageLink = $row['course_image_link'];

                $streamId = $row['stream_id'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];


                $streamTitle = $stream->getStreamTitleFromStreamId($streamId);

                $numberOfSchools = $this->getNumberOfUnDeletedCourseSchoolsFromCourseId($courseId);
                $numberOfCourseYears = $this->getCourseNumberOfYears($courseId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                array_push($responseListOfCourses, array(
                    '1' => $courseId,
                    '2' => $courseTitle,
                    '3' => $courseDescription,
                    '4' => $courseAbb,
                    '5' => $courseHasImage,
                    '6' => $courseImageLink,
                    '7' => $numberOfCourseYears,

                    'a' => $streamTitle,
                    'b' => $createdByUserName,
                    'c' => $numberOfSchools
                ));
            }

            if (isset($responseListOfCourses)) {
                return $responseListOfCourses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfUnDeletedCourseSchoolsFromCourseId($courseId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT courses_offered_id FROM courses_offered_by_schools WHERE course_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $courseId, $isDeleted);
            if($stmt->execute()){
                $stmt->store_result();
                $numRows = $stmt->num_rows;
                $stmt->close();
                return $numRows;
            }else{
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function createCourseSem($courseSemTitle,$courseSemAbb,$courseSemDescription,
                                    $courseYearId,$hasCourseUnit,$courseSemHasImage,$courseSemImageLink,
                                    $userPrimeId,$userAccountId,$userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO course_sem (course_sem_title, course_sem_abbreviation, course_sem_description,
            course_year_id,has_course_unit,course_sem_has_image,course_sem_image_link,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("sssiiisiiisss", $courseSemTitle, $courseSemAbb, $courseSemDescription,$courseYearId,$hasCourseUnit,
                $courseSemHasImage, $courseSemImageLink,$isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function updateCourseSem($courseSemId,$courseSemTitle,$courseSemAbb,$courseSemDescription,
                                    $courseYearId,$hasCourseUnit,$courseSemHasImage,$courseSemImageLink,$currentCourseUnitId,
                                    $isDeleted,$userPrimeId,$userAccountId,$userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE course_sem SET course_sem_title = ?, course_sem_abbreviation = ?,
            course_sem_description = ?,course_year_id = ?,has_course_unit = ?,course_sem_has_image = ?,course_sem_image_link = ?,
            current_course_unit_id = ?, is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? WHERE course_sem.course_sem_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sssiiisiiiissi", $courseSemTitle, $courseSemAbb, $courseSemDescription, $courseYearId, $hasCourseUnit, $courseSemHasImage,
                $courseSemImageLink,$currentCourseUnitId,$isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $courseSemId);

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

    public function appStructureListOfCourseSems($isDeleted)
    {
        try {
            $queryListOfCourseSems = "SELECT course_sem_id, course_sem_title, course_sem_description, course_sem_abbreviation, 
            course_sem_has_image, course_sem_image_link, course_year_id, has_course_unit, created_by_user_prime_id, created_by_user_account_id,
            created_by_user_sub_account_type FROM course_sem where is_deleted = $isDeleted ORDER BY date_created DESC;";

            $responseListOfCourseSems = array();
            $user = new user();

            $resultListOfCourseSems = mysqli_query($this->con, $queryListOfCourseSems);
            while ($row = mysqli_fetch_array($resultListOfCourseSems)) {

                $courseSemId = $row['course_sem_id'];
                $courseSemTitle = $row['course_sem_title'];
                $courseSemDescription = $row['course_sem_description'];
                $courseSemAbb = $row['course_sem_abbreviation'];
                $courseSemHasImage = $row['course_sem_has_image'];
                $courseSemImageLink = $row['course_sem_image_link'];

                $courseYearId = $row['course_year_id'];
                $hasCourseUnits = $row['has_course_unit'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $courseYearTitle = $this->getCourseYearTitleFromCourseYearId($courseYearId);

                $courseId = $this->getCourseIdFromCourseYearId($courseYearId);
                $courseTitle = $this->getCourseTitleFromCourseId($courseId);

                if($hasCourseUnits){
                    $numberOfUnits = $this->getCourseSemsNumberOfUnits($courseSemId);
                }else{
                    $numberOfUnits = 0;
                }

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                array_push($responseListOfCourseSems, array(
                    '1' => $courseSemId,
                    '2' => $courseSemTitle,
                    '3' => $courseSemDescription,
                    '4' => $courseSemAbb,
                    '5' => $courseSemHasImage,
                    '6' => $courseSemImageLink,
                    '7' => $isDeleted,

                    '8' => $courseYearId,
                    '9' => $courseYearTitle,

                    'a' => $courseId,
                    'b' => $courseTitle,
                    'c' => $numberOfUnits,

                    'd' => $createdByUserName
                ));
            }

            if (isset($responseListOfCourseSems)) {
                return $responseListOfCourseSems;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createCourseUnit($courseSemId,$courseUnitTitle,$courseUnitAbb,$courseUnitHasImage,
                                     $courseUnitImageLink,$courseUnitDescription,
                                     $userPrimeId,$userAccountId,$userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO course_unit (course_sem_id, course_unit_title, 
            course_unit_abbreviation,course_unit_has_image,course_unit_image_link ,course_unit_description,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("ississiiisss", $courseSemId, $courseUnitTitle, $courseUnitAbb,$courseUnitHasImage,$courseUnitImageLink,$courseUnitDescription
                ,$isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function updateCourseUnit($courseUnitId,$courseSemId,$courseUnitTitle,$courseUnitAbb,$courseUnitHasImage,
                                     $courseUnitImageLink,$courseUnitDescription,$isDeleted,
                                     $userPrimeId,$userAccountId,$userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE course_unit SET course_sem_id = ?, course_unit_title = ?, course_unit_abbreviation = ?,
            course_unit_has_image = ?,course_unit_image_link = ?,course_unit_description = ?,
            is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? WHERE course_unit.course_unit_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ississiiissi", $courseSemId, $courseUnitTitle, $courseUnitAbb, $courseUnitHasImage, $courseUnitImageLink,
                $courseUnitDescription, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $courseUnitId);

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

    public function appStructureListOfCourseUnits($isDeleted)
    {
        try {
            $queryListOfCourseUnits = "SELECT course_unit_id, course_unit_title, course_unit_description, 
            course_unit_abbreviation, course_unit_has_image, course_unit_image_link, course_sem_id, created_by_user_prime_id,
            created_by_user_account_id, created_by_user_sub_account_type, is_deleted FROM course_unit where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfCourseUnits = array();
            $user = new user();

            $resultListOfCourseUnits = mysqli_query($this->con, $queryListOfCourseUnits);
            while ($row = mysqli_fetch_array($resultListOfCourseUnits)) {
                $courseUnitId = $row['course_unit_id'];
                $courseUnitTitle = $row['course_unit_title'];
                $courseUnitDescription = $row['course_unit_description'];
                $courseUnitAbb = $row['course_unit_abbreviation'];
                $courseUnitHasImage = $row['course_unit_has_image'];
                $courseUnitImageLink = $row['course_unit_image_link'];
                
                $courseSemId = $row['course_sem_id'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $isDeleted = $row['is_deleted'];

                $courseSemTitle = $this->getCourseSemTitleFromCourseSemId($courseSemId);

                $courseYearId = $this->getCourseYearIdFromCourseSemId($courseSemId);
                $courseYearTitle = $this->getCourseYearTitleFromCourseYearId($courseYearId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                array_push($responseListOfCourseUnits, array(
                    '1' => $courseUnitId,
                    '2' => $courseUnitTitle,
                    '3' => $courseUnitDescription,
                    '4' => $courseUnitAbb,
                    '5' => $courseUnitHasImage,
                    '6' => $courseUnitImageLink,
                    '7' => $isDeleted,

                    '8' => $courseSemTitle,

                    '9' => $courseYearTitle,

                    'a' => $createdByUserName
                ));
            }

            if (isset($responseListOfCourseUnits)) {
                return $responseListOfCourseUnits;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createCourseYear($courseYearTitle,$courseYearAbb,$courseId,$hasCourseSem,
                                     $courseYearDescription,$courseYearHasImage,$courseYearImageLink,
                                     $userPrimeId,$userAccountId,$userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO course_year (course_year_title, course_year_abbreviation, course_id,
            has_course_sem, course_year_description, course_year_has_image, course_year_image_link,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("ssiisisiiisss", $courseYearTitle, $courseYearAbb, $courseId,$hasCourseSem,$courseYearDescription,$courseYearHasImage,$courseYearImageLink,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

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

    public function updateCourseYear($courseYearId,$courseYearTitle,$courseYearAbb,$courseId,
                                     $hasCourseSem, $courseYearDescription,$courseYearHasImage,$courseYearImageLink,
                                     $currentCourseSemId,$isDeleted,$userPrimeId,$userAccountId,$userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE course_year SET course_year_title = ?, course_year_abbreviation = ?, course_id = ?,
            has_course_sem = ?,course_year_description = ?,course_year_has_image = ?,course_year_image_link = ?,current_course_sem_id = ?,
            is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? WHERE course_year.course_year_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssiisisiiiissi", $courseYearTitle, $courseYearAbb, $courseId, $hasCourseSem, $courseYearDescription, $courseYearHasImage, $courseYearImageLink,
                $currentCourseSemId,$isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $courseYearId);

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

    public function appStructureListOfCourseYears($isDeleted)
    {
        try {
            $queryListOfCourseYears = "SELECT course_year_id, course_year_title, course_year_description, course_year_abbreviation, 
            course_year_has_image, course_year_image_link, is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, has_course_sem FROM course_year where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfCourseYears = array();
            $user = new user();

            $resultListOfCourseYears = mysqli_query($this->con, $queryListOfCourseYears);
            while ($row = mysqli_fetch_array($resultListOfCourseYears)) {

                $courseYearId = $row['course_year_id'];
                $courseYearTitle = $row['course_year_title'];
                $courseYearDescription = $row['course_year_description'];
                $courseYearAbb = $row['course_year_abbreviation'];
                $courseYearHasImage = $row['course_year_has_image'];
                $courseYearImageLink = $row['course_year_image_link'];
                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $hasCourseSems = $row['has_course_sem'];

                $courseId = $this->getCourseIdFromCourseYearId($courseYearId);
                $courseTitle = $this->getCourseTitleFromCourseId($courseId);

                if($hasCourseSems){
                    $courseNumberOfSems = $this->getCourseYearNumberOfSems($courseYearId);
                }else{
                    $courseNumberOfSems = 0;
                }

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                array_push($responseListOfCourseYears, array(
                    '1' => $courseYearId,
                    '2' => $courseYearTitle,
                    '3' => $courseYearDescription,
                    '4' => $courseYearAbb,
                    '5' => $courseYearHasImage,
                    '6' => $courseYearImageLink,
                    '7' => $isDeleted,

                    '8' => $courseNumberOfSems,
                    '9' => $courseTitle,
                    'a' => $createdByUserName
                ));
            }

            if (isset($responseListOfCourseYears)) {
                return $responseListOfCourseYears;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseIdFromCourseYearId($courseYearId)
    {
        try {
            $stmt = $this->con->prepare("select course_id from course_year where course_year_id = ?;");
            $stmt->bind_param("i", $courseYearId);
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

    public function getCourseTitleFromCourseId($courseId)
    {
        try {
            $stmt = $this->con->prepare("select course_title from courses where course_id = ?;");
            $stmt->bind_param("i", $courseId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseTitle);
                $stmt->fetch();
                $stmt->close();
                return $courseTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseAbbFromCourseId($courseId)
    {
        try {
            $stmt = $this->con->prepare("select course_abbreviation from courses where course_id = ?;");
            $stmt->bind_param("i", $courseId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseAbb);
                $stmt->fetch();
                $stmt->close();
                return $courseAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseHasImageFromCourseId($courseId)
    {
        try {
            $stmt = $this->con->prepare("select course_has_image from courses where course_id = ?;");
            $stmt->bind_param("i", $courseId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseHasImage);
                $stmt->fetch();
                $stmt->close();
                return $courseHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseImageLinkFromCourseId($courseId)
    {
        try {
            $stmt = $this->con->prepare("select course_image_link from courses where course_id = ?;");
            $stmt->bind_param("i", $courseId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseImageLink);
                $stmt->fetch();
                $stmt->close();
                return $courseImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseSemsNumberOfUnits($courseSemId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT course_unit_id FROM course_unit WHERE course_sem_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $courseSemId, $isDeleted);
            if($stmt->execute()){
                $stmt->store_result();
                $numberOfUnits = $stmt->num_rows;
                $stmt->close();
                return $numberOfUnits;
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseSemTitleFromCourseSemId($courseSemId)
    {
        try {
            $stmt = $this->con->prepare("select course_sem_title from course_sem where course_sem_id = ?;");
            $stmt->bind_param("i", $courseSemId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseSemTitle);
                $stmt->fetch();
                $stmt->close();
                return $courseSemTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseSemAbbFromCourseSemId($courseSemId)
    {
        try {
            $stmt = $this->con->prepare("select course_sem_abbreviation from course_sem where course_sem_id = ?;");
            $stmt->bind_param("i", $courseSemId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseSemAbb);
                $stmt->fetch();
                $stmt->close();
                return $courseSemAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseSemHasImageFromCourseSemId($courseSemId)
    {
        try {
            $stmt = $this->con->prepare("select course_sem_has_image from course_sem where course_sem_id = ?;");
            $stmt->bind_param("i", $courseSemId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseSemHasImage);
                $stmt->fetch();
                $stmt->close();
                return $courseSemHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseSemImageLinkFromCourseSemId($courseSemId)
    {
        try {
            $stmt = $this->con->prepare("select course_sem_image_link from course_sem where course_sem_id = ?;");
            $stmt->bind_param("i", $courseSemId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseSemImageLink);
                $stmt->fetch();
                $stmt->close();
                return $courseSemImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseYearIdFromCourseSemId($courseSemId)
    {
        try {
            $stmt = $this->con->prepare("select course_year_id from course_sem where course_sem_id = ?;");
            $stmt->bind_param("i", $courseSemId);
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

    public function getCourseNumberOfYears($courseId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT course_year_id FROM course_year WHERE course_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $courseId, $isDeleted);
            if($stmt->execute()){
                $stmt->store_result();
                $numberOfCourseYears = $stmt->num_rows;
                $stmt->close();
                return $numberOfCourseYears;
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseYearNumberOfSems($courseYearId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT course_sem_id FROM course_sem WHERE course_year_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $courseYearId, $isDeleted);
            if($stmt->execute()){
                $stmt->store_result();
                $numberOfSems = $stmt->num_rows;
                $stmt->close();
                return $numberOfSems;
            }else{
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseUnitTitleFromCourseUnitId($courseUnitId)
    {
        try {
            $stmt = $this->con->prepare("select course_unit_title from course_unit where course_unit_id = ?;");
            $stmt->bind_param("i", $courseUnitId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseUnitTitle);
                $stmt->fetch();
                $stmt->close();
                return $courseUnitTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseUnitAbbFromCourseUnitId($courseUnitId)
    {
        try {
            $stmt = $this->con->prepare("select course_unit_abbreviation from course_unit where course_unit_id = ?;");
            $stmt->bind_param("i", $courseUnitId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseUnitAbb);
                $stmt->fetch();
                $stmt->close();
                return $courseUnitAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseUnitHasImageFromCourseUnitId($courseUnitId)
    {
        try {
            $stmt = $this->con->prepare("select course_unit_has_image from course_unit where course_unit_id = ?;");
            $stmt->bind_param("i", $courseUnitId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseUnitHasImage);
                $stmt->fetch();
                $stmt->close();
                return $courseUnitHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseUnitImageLinkFromCourseUnitId($courseUnitId)
    {
        try {
            $stmt = $this->con->prepare("select course_unit_image_link from course_unit where course_unit_id = ?;");
            $stmt->bind_param("i", $courseUnitId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseUnitImageLink);
                $stmt->fetch();
                $stmt->close();
                return $courseUnitImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStreamIdFromCourseId($courseId)
    {
        try {
            $stmt = $this->con->prepare("select stream_id from courses where course_id = ?;");
            $stmt->bind_param("i", $courseId);
            if ($stmt->execute()) {
                $stmt->bind_result($streamId);
                $stmt->fetch();
                $stmt->close();
                return $streamId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualCourse($courseId)
    {
        try {
            $stmt = $this->con->prepare("select course_title, course_abbreviation, stream_id,course_has_image,course_image_link,course_description,
            is_deleted,created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created,date_modified 
            from courses where course_id = ?;");
            $stmt->bind_param("i", $courseId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseTitle, $courseAbb,$streamId,$courseHasImage,
                    $courseImageLink,$courseDescription,$isDeleted, $createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType,$dateCreated,$dateModified);
                $stmt->fetch();
                $user = new user();
                $stream = new stream();
                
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

                $returnArray["1"] = $courseId;
                $returnArray["2"] = $courseTitle;
                $returnArray["3"] = $courseDescription;
                $returnArray["4"] = $courseAbb;

                $returnArray["5"] = $courseHasImage;
                $returnArray["6"] = $courseImageLink;

                $returnArray["7"] = $isDeleted;

                $returnArray["8"] = $createdByUserName;
                $returnArray["9"] = $createdByUserHasImage;
                $returnArray["a"] = $createdByUserImageLink;
                $returnArray["b"] = $createdByUserAbb;
                $returnArray["c"] = $createdByUserSubAccountType;
                $returnArray["d"] = $dateCreated;
                $returnArray["e"] = $dateModified;

                $returnArray["f"] = $streamId;
                $returnArray["g"] = $streamTitle;
                $returnArray["h"] = $streamAbb;
                $returnArray["i"] = $streamHasImage;
                $returnArray["j"] = $streamImageLink;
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

    public function getIndividualCourseSem($courseSemId)
    {
        try {
            $stmt = $this->con->prepare("select course_sem_title, course_sem_abbreviation, course_sem_description, 
            course_year_id, has_course_unit,course_sem_has_image,course_sem_image_link,current_course_unit_id,
            is_deleted,created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created, 
            date_modified from course_sem where course_sem_id = ?;");
            $stmt->bind_param("i", $courseSemId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseSemTitle,$courseSemAbb,$courseSemDescription,
                    $courseYearId,$hasCourseUnit,$courseSemHasImage,$courseSemImageLink,$currentCourseUnitId,
                    $isDeleted,$createdByUserPrimeId,$createdByUserAccountId,$createdByUserSubAccountType,$dateCreated,
                    $dateModified);
                $stmt->fetch();
                $user = new user();
                $stream = new stream();
                $course = new course();

                $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($courseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($courseYearId);
                $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($courseYearId);

                $courseId = $course->getCourseIdFromCourseYearId($courseYearId);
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

                $returnArray["1"] = $courseSemId;
                $returnArray["2"] = $courseSemTitle;
                $returnArray["3"] = $courseSemDescription;
                $returnArray["4"] = $courseSemAbb;
                $returnArray["5"] = $courseSemHasImage;
                $returnArray["6"] = $courseSemImageLink;
                $returnArray["7"] = $isDeleted;

                $returnArray["8"] = $createdByUserName;
                $returnArray["9"] = $createdByUserHasImage;
                $returnArray["a"] = $createdByUserImageLink;
                $returnArray["b"] = $createdByUserAbb;
                $returnArray["c"] = $createdByUserSubAccountType;
                $returnArray["d"] = $dateCreated;
                $returnArray["e"] = $dateModified;

                $returnArray["f"] = $streamId;
                $returnArray["g"] = $streamTitle;
                $returnArray["h"] = $streamAbb;
                $returnArray["i"] = $streamHasImage;
                $returnArray["j"] = $streamImageLink;

                $returnArray["k"] = $courseId;
                $returnArray["l"] = $courseTitle;
                $returnArray["m"] = $courseAbb;
                $returnArray["n"] = $courseHasImage;
                $returnArray["o"] = $courseImageLink;

                $returnArray["p"] = $courseYearId;
                $returnArray["q"] = $courseYearTitle;
                $returnArray["r"] = $courseYearAbb;
                $returnArray["s"] = $courseYearHasImage;
                $returnArray["t"] = $courseYearImageLink;

                $returnArray["u"] = $hasCourseUnit;
                if($hasCourseUnit > 0){
                    $returnArray["v"] = $currentCourseUnitId;
                    $courseUnitTitle = $course->getCourseUnitTitleFromCourseUnitId($currentCourseUnitId);
                    $courseUnitAbb = $course->getCourseUnitAbbFromCourseUnitId($currentCourseUnitId);
                    $courseUnitHasImage = $course->getCourseUnitHasImageFromCourseUnitId($currentCourseUnitId);
                    $courseUnitImageLink = $course->getCourseUnitImageLinkFromCourseUnitId($currentCourseUnitId);

                    $returnArray["w"] = $courseUnitTitle;
                    $returnArray["x"] = $courseUnitAbb;
                    $returnArray["y"] = $courseUnitHasImage;
                    $returnArray["z"] = $courseUnitImageLink;
                }else{
                    $returnArray["v"] = 0;
                    $returnArray["w"] = "";
                    $returnArray["x"] = "";
                    $returnArray["y"] = 0;
                    $returnArray["z"] = "";
                }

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

    public function getIndividualCourseUnit($courseUnitId)
    {
        try {
            $stmt = $this->con->prepare("select course_sem_id, course_unit_title, course_unit_abbreviation, course_unit_has_image, 
            course_unit_image_link,course_unit_description,is_deleted,created_by_user_prime_id,
            created_by_user_account_id,created_by_user_sub_account_type,date_created, date_modified 
            from course_unit where course_unit_id = ?;");
            $stmt->bind_param("i", $courseUnitId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseSemId,$courseUnitTitle, $courseUnitAbb,$courseUnitHasImage,$courseUnitImageLink,$courseUnitDescription
                    ,$isDeleted, $createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType, $dateCreated, $dateModified);
                $stmt->fetch();
                $user = new user();
                $stream = new stream();
                $course = new course();
                
                $courseSemTitle = $course->getCourseSemTitleFromCourseSemId($courseSemId);
                $courseSemAbb = $course->getCourseSemAbbFromCourseSemId($courseSemId);
                $courseSemHasImage = $course->getCourseSemHasImageFromCourseSemId($courseSemId);
                $courseSemImageLink = $course->getCourseSemImageLinkFromCourseSemId($courseSemId);

                $courseYearId = $course->getCourseYearIdFromCourseSemId($courseSemId);
                $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                $courseYearAbb = $course->getCourseYearAbbFromCourseYearId($courseYearId);
                $courseYearHasImage = $course->getCourseYearHasImageFromCourseYearId($courseYearId);
                $courseYearImageLink = $course->getCourseYearImageLinkFromCourseYearId($courseYearId);

                $courseId = $course->getCourseIdFromCourseYearId($courseYearId);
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

                $returnArray["1"] = $courseUnitId;
                $returnArray["2"] = $courseUnitTitle;
                $returnArray["3"] = $courseUnitDescription;
                $returnArray["4"] = $courseUnitAbb;
                $returnArray["5"] = $courseUnitHasImage;
                $returnArray["6"] = $courseUnitImageLink;
                $returnArray["7"] = $isDeleted;

                $returnArray["8"] = $createdByUserName;
                $returnArray["9"] = $createdByUserHasImage;
                $returnArray["a"] = $createdByUserImageLink;
                $returnArray["b"] = $createdByUserAbb;
                $returnArray["c"] = $createdByUserSubAccountType;
                $returnArray["d"] = $dateCreated;
                $returnArray["e"] = $dateModified;

                $returnArray["f"] = $streamId;
                $returnArray["g"] = $streamTitle;
                $returnArray["h"] = $streamAbb;
                $returnArray["i"] = $streamHasImage;
                $returnArray["j"] = $streamImageLink;

                $returnArray["k"] = $courseId;
                $returnArray["l"] = $courseTitle;
                $returnArray["m"] = $courseAbb;
                $returnArray["n"] = $courseHasImage;
                $returnArray["o"] = $courseImageLink;

                $returnArray["p"] = $courseYearId;
                $returnArray["q"] = $courseYearTitle;
                $returnArray["r"] = $courseYearAbb;
                $returnArray["s"] = $courseYearHasImage;
                $returnArray["t"] = $courseYearImageLink;

                $returnArray["u"] = $courseSemId;
                $returnArray["v"] = $courseSemTitle;
                $returnArray["w"] = $courseSemAbb;
                $returnArray["x"] = $courseSemHasImage;
                $returnArray["y"] = $courseSemImageLink;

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

    public function getIndividualCourseYear($courseYearId)
    {
        try {
            $stmt = $this->con->prepare("select course_year_title, course_year_abbreviation, course_id, 
            has_course_sem,course_year_description,course_year_has_image,course_year_image_link,current_course_sem_id
            ,is_deleted,created_by_user_prime_id,created_by_user_account_id,created_by_user_sub_account_type,date_created, 
            date_modified from course_year where course_year_id = ?;");
            $stmt->bind_param("i", $courseYearId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseYearTitle,$courseYearAbb,$courseId,$hasCourseSem,
                    $courseYearDescription,$courseYearHasImage,$courseYearImageLink,$currentCourseSemId
                    ,$isDeleted,$createdByUserPrimeId,$createdByUserAccountId,$createdByUserSubAccountType,
                    $dateCreated,$dateModified);
                $stmt->fetch();
                $user = new user();
                $stream = new stream();
                $course = new course();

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

                $returnArray["1"] = $courseYearId;
                $returnArray["2"] = $courseYearTitle;
                $returnArray["3"] = $courseYearDescription;
                $returnArray["4"] = $courseYearAbb;
                $returnArray["5"] = $courseYearHasImage;
                $returnArray["6"] = $courseYearImageLink;
                $returnArray["7"] = $isDeleted;

                $returnArray["8"] = $createdByUserName;
                $returnArray["9"] = $createdByUserHasImage;
                $returnArray["a"] = $createdByUserImageLink;
                $returnArray["b"] = $createdByUserAbb;
                $returnArray["c"] = $createdByUserSubAccountType;
                $returnArray["d"] = $dateCreated;
                $returnArray["e"] = $dateModified;

                $returnArray["f"] = $streamId;
                $returnArray["g"] = $streamTitle;
                $returnArray["h"] = $streamAbb;
                $returnArray["i"] = $streamHasImage;
                $returnArray["j"] = $streamImageLink;

                $returnArray["k"] = $courseId;
                $returnArray["l"] = $courseTitle;
                $returnArray["m"] = $courseAbb;
                $returnArray["n"] = $courseHasImage;
                $returnArray["o"] = $courseImageLink;

                $returnArray["p"] = $hasCourseSem;
                if($hasCourseSem > 0){
                    $returnArray["q"] = $currentCourseSemId;
                    $courseSemTitle = $course->getCourseSemTitleFromCourseSemId($currentCourseSemId);
                    $courseSemAbb = $course->getCourseSemAbbFromCourseSemId($currentCourseSemId);
                    $courseSemHasImage = $course->getCourseSemHasImageFromCourseSemId($currentCourseSemId);
                    $courseSemImageLink = $course->getCourseSemImageLinkFromCourseSemId($currentCourseSemId);

                    $returnArray["r"] = $courseSemTitle;
                    $returnArray["s"] = $courseSemAbb;
                    $returnArray["t"] = $courseSemHasImage;
                    $returnArray["u"] = $courseSemImageLink;
                }else{
                    $returnArray["q"] = 0;
                    $returnArray["r"] = "";
                    $returnArray["s"] = "";
                    $returnArray["t"] = 0;
                    $returnArray["u"] = "";
                }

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

    public function setCurrentCourseSemCourseUnit($courseSemId,$courseUnitId)
    {
        if($this->setCurrentCourseUnitFromCourseSemId($courseSemId,$courseUnitId)){
            return true;
        }else{
            return false;
        }
    }

    public function setCurrentCourseYearCourseSem($courseYearId,$courseSemId)
    {
        if($this->setCurrentCourseSemFromCourseYearId($courseYearId,$courseSemId)){
            return true;
        }else{
            return false;
        }
    }

    private function setCurrentCourseUnitFromCourseSemId($courseSemId,$courseUnitId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE course_sem SET current_course_unit_id = ?,date_modified = ? WHERE course_sem_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $courseUnitId, $dateModified, $courseSemId);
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

    private function setCurrentCourseSemFromCourseYearId($courseYearId,$courseSemId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE course_year SET current_course_sem_id = ?,date_modified = ? WHERE course_year_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $courseSemId, $dateModified, $courseYearId);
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

    public function selectAllCourses()
    {
        try {
            $isDeleted = 0;
            $queryListOfCourses = "SELECT course_id, course_title, course_has_image, course_image_link, 
            course_abbreviation, course_description FROM courses where is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfCourses = array();

            $resultListOfCourses = mysqli_query($this->con, $queryListOfCourses);
            while ($row = mysqli_fetch_array($resultListOfCourses)) {
                $courseId = $row['course_id'];
                $courseTitle = $row['course_title'];
                $courseHasImage = $row['course_has_image'];
                $courseImageLink = $row['course_image_link'];
                $courseAbb = $row['course_abbreviation'];
                $courseDescription = $row['course_description'];

                array_push($responseListOfCourses, array(
                    '1' => $courseId,
                    '2' => $courseTitle,
                    '3' => $courseDescription,
                    '4' => $courseHasImage,
                    '5' => $courseImageLink,
                    '6' => $courseAbb
                ));
            }

            if (isset($responseListOfCourses)) {
                return $responseListOfCourses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllStreamCourses($selectId)
    {
        try {
            $isDeleted = 0;
            $queryListOfCourses = "SELECT course_id, course_title, course_has_image, course_image_link, 
            course_abbreviation, course_description FROM courses where is_deleted = $isDeleted
            and stream_id = $selectId ORDER BY date_created DESC;";
            $responseListOfCourses = array();

            $resultListOfCourses = mysqli_query($this->con, $queryListOfCourses);
            while ($row = mysqli_fetch_array($resultListOfCourses)) {
                $courseId = $row['course_id'];
                $courseTitle = $row['course_title'];
                $courseHasImage = $row['course_has_image'];
                $courseImageLink = $row['course_image_link'];
                $courseAbb = $row['course_abbreviation'];
                $courseDescription = $row['course_description'];

                array_push($responseListOfCourses, array(
                    '1' => $courseId,
                    '2' => $courseTitle,
                    '3' => $courseDescription,
                    '4' => $courseHasImage,
                    '5' => $courseImageLink,
                    '6' => $courseAbb
                ));
            }

            if (isset($responseListOfCourses)) {
                return $responseListOfCourses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllCourseYears()
    {
        try {
            $isDeleted = 0;
            $queryListOfCourseYears = "SELECT course_year_id, course_year_title, course_year_has_image, course_year_image_link, 
            course_year_abbreviation, course_year_description FROM course_year where is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfCourseYears = array();

            $resultListOfCourseYears = mysqli_query($this->con, $queryListOfCourseYears);
            while ($row = mysqli_fetch_array($resultListOfCourseYears)) {
                $courseYearId = $row['course_year_id'];
                $courseYearTitle = $row['course_year_title'];
                $courseYearHasImage = $row['course_year_has_image'];
                $courseYearImageLink = $row['course_year_image_link'];
                $courseYearAbb = $row['course_year_abbreviation'];
                $courseYearDescription = $row['course_year_description'];

                array_push($responseListOfCourseYears, array(
                    '1' => $courseYearId,
                    '2' => $courseYearTitle,
                    '3' => $courseYearDescription,
                    '4' => $courseYearHasImage,
                    '5' => $courseYearImageLink,
                    '6' => $courseYearAbb
                ));
            }

            if (isset($responseListOfCourseYears)) {
                return $responseListOfCourseYears;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllCourseCourseYears($selectId)
    {
        try {
            $isDeleted = 0;
            $queryListOfCourseYears = "SELECT course_year_id, course_year_title, course_year_has_image, course_year_image_link, 
            course_year_abbreviation, course_year_description FROM course_year where is_deleted = $isDeleted
            and course_id = $selectId ORDER BY date_created DESC;";
            $responseListOfCourseYears = array();

            $resultListOfCourseYears = mysqli_query($this->con, $queryListOfCourseYears);
            while ($row = mysqli_fetch_array($resultListOfCourseYears)) {
                $courseYearId = $row['course_year_id'];
                $courseYearTitle = $row['course_year_title'];
                $courseYearHasImage = $row['course_year_has_image'];
                $courseYearImageLink = $row['course_year_image_link'];
                $courseYearAbb = $row['course_year_abbreviation'];
                $courseYearDescription = $row['course_year_description'];

                array_push($responseListOfCourseYears, array(
                    '1' => $courseYearId,
                    '2' => $courseYearTitle,
                    '3' => $courseYearDescription,
                    '4' => $courseYearHasImage,
                    '5' => $courseYearImageLink,
                    '6' => $courseYearAbb
                ));
            }

            if (isset($responseListOfCourseYears)) {
                return $responseListOfCourseYears;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllCourseSems()
    {
        try {
            $isDeleted = 0;
            $responseListOfCourseSems = array();

            $queryListOfCourseSems = "SELECT course_sem_id, course_sem_title, course_sem_has_image, course_sem_image_link,
            course_sem_abbreviation, course_sem_description FROM course_sem where is_deleted = $isDeleted ORDER BY date_created DESC;";

            $resultListOfCourseSems = mysqli_query($this->con, $queryListOfCourseSems);
            while ($row = mysqli_fetch_array($resultListOfCourseSems)) {
                $courseSemId = $row['course_sem_id'];
                $courseSemTitle = $row['course_sem_title'];
                $courseSemHasImage = $row['course_sem_has_image'];
                $courseSemImageLink = $row['course_sem_image_link'];
                $courseSemAbb = $row['course_sem_abbreviation'];
                $courseSemDescription = $row['course_sem_description'];

                array_push($responseListOfCourseSems, array(
                    '1' => $courseSemId,
                    '2' => $courseSemTitle,
                    '3' => $courseSemDescription,
                    '4' => $courseSemHasImage,
                    '5' => $courseSemImageLink,
                    '6' => $courseSemAbb
                ));
            }

            if (isset($responseListOfCourseSems)) {
                return $responseListOfCourseSems;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllCourseYearCourseSems($selectId)
    {
        try {
            $isDeleted = 0;
            $responseListOfCourseSems = array();

            $queryListOfCourseSems = "SELECT course_sem_id, course_sem_title, course_sem_has_image, course_sem_image_link,
            course_sem_abbreviation, course_sem_description FROM course_sem where is_deleted = $isDeleted
            AND course_year_id = $selectId ORDER BY date_created DESC;";

            $resultListOfCourseSems = mysqli_query($this->con, $queryListOfCourseSems);
            while ($row = mysqli_fetch_array($resultListOfCourseSems)) {
                $courseSemId = $row['course_sem_id'];
                $courseSemTitle = $row['course_sem_title'];
                $courseSemHasImage = $row['course_sem_has_image'];
                $courseSemImageLink = $row['course_sem_image_link'];
                $courseSemAbb = $row['course_sem_abbreviation'];
                $courseSemDescription = $row['course_sem_description'];

                array_push($responseListOfCourseSems, array(
                    '1' => $courseSemId,
                    '2' => $courseSemTitle,
                    '3' => $courseSemDescription,
                    '4' => $courseSemHasImage,
                    '5' => $courseSemImageLink,
                    '6' => $courseSemAbb
                ));
            }

            if (isset($responseListOfCourseSems)) {
                return $responseListOfCourseSems;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllCourseUnits()
    {
        try {
            $isDeleted = 0;
            $responseListOfCourseUnits = array();

            $queryListOfCourseUnits = "SELECT course_unit_id, course_unit_title, course_unit_has_image, course_unit_image_link,
            course_unit_abbreviation, course_unit_description FROM course_unit where is_deleted = $isDeleted
            ORDER BY date_created DESC;";

            $resultListOfCourseUnits = mysqli_query($this->con, $queryListOfCourseUnits);
            while ($row = mysqli_fetch_array($resultListOfCourseUnits)) {
                $courseUnitId = $row['course_unit_id'];
                $courseUnitTitle = $row['course_unit_title'];
                $courseUnitHasImage = $row['course_unit_has_image'];
                $courseUnitImageLink = $row['course_unit_image_link'];
                $courseUnitAbb = $row['course_unit_abbreviation'];
                $courseUnitDescription = $row['course_unit_description'];

                array_push($responseListOfCourseUnits, array(
                    '1' => $courseUnitId,
                    '2' => $courseUnitTitle,
                    '3' => $courseUnitDescription,
                    '4' => $courseUnitHasImage,
                    '5' => $courseUnitImageLink,
                    '6' => $courseUnitAbb
                ));
            }

            if (isset($responseListOfCourseUnits)) {
                return $responseListOfCourseUnits;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllCourseSemCourseUnits($selectId)
    {
        try {
            $isDeleted = 0;
            $responseListOfCourseUnits = array();

            $queryListOfCourseUnits = "SELECT course_unit_id, course_unit_title, course_unit_has_image, course_unit_image_link,
            course_unit_abbreviation, course_unit_description FROM course_unit where is_deleted = $isDeleted
            and course_sem_id = $selectId ORDER BY date_created DESC;";

            $resultListOfCourseUnits = mysqli_query($this->con, $queryListOfCourseUnits);
            while ($row = mysqli_fetch_array($resultListOfCourseUnits)) {
                $courseUnitId = $row['course_unit_id'];
                $courseUnitTitle = $row['course_unit_title'];
                $courseUnitHasImage = $row['course_unit_has_image'];
                $courseUnitImageLink = $row['course_unit_image_link'];
                $courseUnitAbb = $row['course_unit_abbreviation'];
                $courseUnitDescription = $row['course_unit_description'];

                array_push($responseListOfCourseUnits, array(
                    '1' => $courseUnitId,
                    '2' => $courseUnitTitle,
                    '3' => $courseUnitDescription,
                    '4' => $courseUnitHasImage,
                    '5' => $courseUnitImageLink,
                    '6' => $courseUnitAbb
                ));
            }

            if (isset($responseListOfCourseUnits)) {
                return $responseListOfCourseUnits;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getCourseIdFromCoursesOfferedId($coursesOfferedId)
    {
        try {
            $stmt = $this->con->prepare("SELECT course_id FROM courses_offered_by_schools WHERE courses_offered_id = ?;");
            $stmt->bind_param("i", $coursesOfferedId);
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


}

