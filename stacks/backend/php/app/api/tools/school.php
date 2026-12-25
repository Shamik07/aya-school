<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class school
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        // require_once $_SERVER['DOCUMENT_ROOT'] . '/Aa/app/api/tools/school.php';
        //Creating a DbConnect object to connect to the database
        require_once 'user.php';
        require_once 'stream.php';
        require_once 'chat.php';
        require_once 'course.php';
        require_once 'exStudent.php';
        require_once 'notifications.php';
        require_once 'main.php';
        require_once 'subscription.php';
        require_once 'general.php';

        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }


    public function getPrimeSchoolProfile($schoolId)
    {
        $guestSchoolId = $this->getGuestSchoolIdFromSchoolId($schoolId);
        $schoolTitle = $this->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
        $schoolImage = $this->getGuestSchoolImage($guestSchoolId);
        $school = array();
        $school["school_id"] = $schoolId;
        $school["school_title"] = $schoolTitle;
        $school["school_image"] = $schoolImage;
        return $school;
    }

    public function getPrimeSchoolTitle($schoolId)
    {
        $guestSchoolId = $this->getGuestSchoolIdFromSchoolId($schoolId);
        $schoolTitle = $this->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
        return $schoolTitle;
    }

    public function getPrimeSchoolHasImage($schoolId)
    {
        $guestSchoolId = $this->getGuestSchoolIdFromSchoolId($schoolId);
        $schoolHasImage = $this->getGuestSchoolHasImage($guestSchoolId);
        return $schoolHasImage;
    }

    public function getPrimeSchoolImage($schoolId)
    {
        $guestSchoolId = $this->getGuestSchoolIdFromSchoolId($schoolId);
        $schoolImage = $this->getGuestSchoolImage($guestSchoolId);
        return $schoolImage;
    }

    public function getPrimeSchoolAbb($schoolId)
    {
        $guestSchoolId = $this->getGuestSchoolIdFromSchoolId($schoolId);
        $schoolAbb = $this->getGuestSchoolAbb($guestSchoolId);
        return $schoolAbb;
    }

    public function getGuestSchoolAbb($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT abb FROM guest_schools WHERE guest_school_id= ?");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($abb);
                $stmt->fetch();
                $stmt->close();
                return $abb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuestSchoolHasImage($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_image FROM guest_schools WHERE guest_school_id= ?");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasImage);
                $stmt->fetch();
                $stmt->close();
                return $hasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuestSchoolImage($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT image FROM guest_schools WHERE guest_school_id= ?");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($image);
                $stmt->fetch();
                $stmt->close();
                return $image;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getPrimeSchoolLatFromSchoolId($schoolId)
    {
        $guestSchoolId = $this->getGuestSchoolIdFromSchoolId($schoolId);
        $schoolLat = $this->getSchoolLatFromGuestSchoolId($guestSchoolId);
        return $schoolLat;
    }

    public function getPrimeSchoolLanFromSchoolId($schoolId)
    {
        $guestSchoolId = $this->getGuestSchoolIdFromSchoolId($schoolId);
        $schoolLan = $this->getSchoolLanFromGuestSchoolId($guestSchoolId);
        return $schoolLan;
    }

    public function getExStudentIdFromGuestAlumniId($guestAlumniId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_id FROM guest_alumni_ex_student WHERE guest_alumni_id = ?;");
            $stmt->bind_param("i", $guestAlumniId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentId);
                $stmt->fetch();
                $stmt->close();
                return $exStudentId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuestSchoolLatFromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lat FROM guest_schools WHERE guest_school_id = ?;");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolLat);
                $stmt->fetch();
                $stmt->close();
                return $schoolLat;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuestSchoolLanFromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lan FROM guest_schools WHERE guest_school_id= ?");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolLan);
                $stmt->fetch();
                $stmt->close();
                return $schoolLan;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getGuestSchoolTitleFromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM guest_schools WHERE guest_school_id= ?");
            $stmt->bind_param("i", $guestSchoolId);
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

    public function getGuestSchoolIdFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guest_school_id FROM prime_schools WHERE school_id= ?");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($guestSchoolId);
                $stmt->fetch();
                $stmt->close();
                return $guestSchoolId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolIdFromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM prime_schools WHERE guest_school_id = ?");
            $stmt->bind_param("i", $guestSchoolId);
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

    public function getStudentSchoolDoctorNameFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_doctor_name FROM prime_schools WHERE school_id= ?");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolDoctorName);
                $stmt->fetch();
                $stmt->close();
                return $schoolDoctorName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getStudentSchoolDoctorPhoneNumberFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_doctor_phone_number FROM prime_schools WHERE school_id= ?");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolDoctorPhoneNumber);
                $stmt->fetch();
                $stmt->close();
                return $schoolDoctorPhoneNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolActiveFromPrimeSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_active FROM prime_schools WHERE school_id= ?");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolActive);
                $stmt->fetch();
                $stmt->close();
                return $schoolActive;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function manageSchoolsListOfGuestSchools($isDeleted)
    {
        try {
            $queryListOfGuestSchools = "SELECT guest_school_id, is_prime, is_coaching,
            title, abb, has_image, image, address FROM guest_schools where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfGuestSchools = array();
            $stream = new stream();
            $resultListOfGuestSchools = mysqli_query($this->con, $queryListOfGuestSchools);
            while ($row = mysqli_fetch_array($resultListOfGuestSchools)) {
                $guestSchoolId = $row['guest_school_id'];
                $isPrime = $row['is_prime'];
                $isCoaching = $row['is_coaching'];
                $schoolTitle = $row['title'];
                $schoolAbb = $row['abb'];
                $schoolHasImage = $row['has_image'];
                $schoolImageLink = $row['image'];
                $schoolLocalAddress = $row['address'];

                $streamId = $this->getStreamIdFromGuestSchoolId($guestSchoolId);
                $streamName = $stream->getStreamTitleFromStreamId($streamId);

                array_push($responseListOfGuestSchools, array(
                    '1' => $guestSchoolId,
                    '2' => $isPrime,
                    '3' => $isCoaching,
                    '4' => $schoolAbb,
                    '5' => $schoolHasImage,
                    '6' => $schoolImageLink,
                    '7' => $schoolLocalAddress,
                    '8' => $schoolTitle,
                    '9' => $streamName
                ));
            }

            if (isset($responseListOfGuestSchools)) {
                return $responseListOfGuestSchools;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function manageSchoolsListOfPrimeSchools($isDeleted)
    {
        try {
            $queryListOfPrimeSchools = "SELECT school_id, guest_school_id, date_created FROM prime_schools 
            where is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfPrimeSchools = array();
            $stream = new stream();
            $subscription = new subscription();

            $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
            while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
                $schoolId = $row['school_id'];
                $guestSchoolId = $row['guest_school_id'];
                $isCoaching = $this->getIsCoachingFromGuestSchoolId($guestSchoolId);
                $schoolTitle = $this->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $schoolAbb = $this->getGuestSchoolAbb($guestSchoolId);
                $schoolHasImage = $this->getGuestSchoolHasImage($guestSchoolId);
                $schoolImageLink = $this->getGuestSchoolImage($guestSchoolId);

                $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);

                $referenceContactName = $subscription->getReferenceContactNameFromSubscriptionClientId($subscriptionClientId);
                $referenceContactPhoneNumber = $subscription->getReferenceContactPhoneNumberFromSubscriptionClientId($subscriptionClientId);

                $isActive = $subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId);
                if ($isActive > 0) {
                    $reasonForDeactivation = "";
                    $dateCreated = getTimeAgo($row['date_created']);
                } else {
                    $reasonForDeactivation = $subscription->getReasonForDeactivationFromSubscriptionClientId($subscriptionClientId);
                    $dateCreated = $subscription->getDateActivatedFromSubscriptionClientId($subscriptionClientId);
                }

                $schoolLocalAddress = $this->getAddressFromGuestSchoolId($guestSchoolId);

                $streamId = $this->getStreamIdFromGuestSchoolId($guestSchoolId);
                $streamName = $stream->getStreamTitleFromStreamId($streamId);

                array_push($responseListOfPrimeSchools, array(
                    '1' => $schoolId,
                    '2' => $isCoaching,
                    '3' => $schoolAbb,
                    '4' => $schoolHasImage,
                    '5' => $schoolImageLink,
                    '6' => $schoolLocalAddress,
                    '7' => $schoolTitle,
                    '8' => $streamName,

                    '9' => $isActive,

                    'a' => $reasonForDeactivation,
                    'b' => $referenceContactName,
                    'c' => $referenceContactPhoneNumber,
                    'd' => $dateCreated
                ));
            }

            if (isset($responseListOfPrimeSchools)) {
                return $responseListOfPrimeSchools;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualGuestSchoolCourse($courseOfferedId)
    {
        try {
            $stmt = $this->con->prepare("SELECT course_cost, course_id ,is_deleted,created_by_user_prime_id,
            created_by_user_account_id,created_by_user_sub_account_type,date_created, 
            date_modified FROM courses_offered_by_schools WHERE courses_offered_id = ?;");
            $stmt->bind_param("i", $courseOfferedId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseCost, $courseId, $isDeleted, $createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType,
                    $dateCreated, $dateModified);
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
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $returnArray["1"] = $courseOfferedId;
                $returnArray["2"] = $courseCost;
                $returnArray["3"] = $isDeleted;

                $returnArray["4"] = $createdByUserName;
                $returnArray["5"] = $createdByUserHasImage;
                $returnArray["6"] = $createdByUserImageLink;
                $returnArray["7"] = $createdByUserAbb;
                $returnArray["8"] = $createdByUserSubAccountType;
                $returnArray["9"] = $dateCreated;
                $returnArray["a"] = $dateModified;

                $returnArray["b"] = $streamId;
                $returnArray["c"] = $streamTitle;
                $returnArray["d"] = $streamAbb;
                $returnArray["e"] = $streamHasImage;
                $returnArray["f"] = $streamImageLink;

                $returnArray["g"] = $courseId;
                $returnArray["h"] = $courseTitle;
                $returnArray["i"] = $courseAbb;
                $returnArray["j"] = $courseHasImage;
                $returnArray["k"] = $courseImageLink;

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

    public function getIndividualGuestSchoolFounder($guestFounderId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guest_school_id, title, description,
            image, is_deleted, name, founder_message, created_by_user_prime_id, created_by_user_account_id,
            created_by_user_sub_account_type, date_created, 
            date_modified FROM guest_founders WHERE guest_founder_id = ?;");
            $stmt->bind_param("i", $guestFounderId);
            if ($stmt->execute()) {
                $stmt->bind_result($guestSchoolId, $title, $description,
                    $image, $isDeleted, $name, $foundersMessage, $createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType,
                    $dateCreated, $dateModified);
                $stmt->fetch();
                $user = new user();
                $school = new school();

                $guestSchoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $returnArray["1"] = $title;
                $returnArray["2"] = $description;
                $returnArray["3"] = $image;
                $returnArray["4"] = $isDeleted;

                $returnArray["5"] = $guestSchoolId;
                $returnArray["6"] = $guestSchoolTitle;
                $returnArray["7"] = $guestSchoolAbb;
                $returnArray["8"] = $guestSchoolHasImage;
                $returnArray["9"] = $guestSchoolImageLink;

                $returnArray["a"] = $createdByUserName;
                $returnArray["b"] = $createdByUserHasImage;
                $returnArray["c"] = $createdByUserImageLink;
                $returnArray["d"] = $createdByUserAbb;
                $returnArray["e"] = $createdByUserSubAccountType;
                $returnArray["f"] = $dateCreated;
                $returnArray["g"] = $dateModified;
                $returnArray["h"] = $name;
                $returnArray["i"] = $foundersMessage;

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

    public function getIndividualGuestSchoolHome($guestHomeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guest_school_id, title, description,
            image,is_deleted,created_by_user_prime_id,
            created_by_user_account_id,created_by_user_sub_account_type,date_created, 
            date_modified FROM guest_home WHERE guest_home_id = ?;");
            $stmt->bind_param("i", $guestHomeId);
            if ($stmt->execute()) {
                $stmt->bind_result($guestSchoolId, $title, $description,
                    $image, $isDeleted, $createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType,
                    $dateCreated, $dateModified);
                $stmt->fetch();
                $user = new user();
                $school = new school();

                $guestSchoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $returnArray["1"] = $title;
                $returnArray["2"] = $description;
                $returnArray["3"] = $image;
                $returnArray["4"] = $isDeleted;

                $returnArray["5"] = $guestSchoolId;
                $returnArray["6"] = $guestSchoolTitle;
                $returnArray["7"] = $guestSchoolAbb;
                $returnArray["8"] = $guestSchoolHasImage;
                $returnArray["9"] = $guestSchoolImageLink;

                $returnArray["a"] = $createdByUserName;
                $returnArray["b"] = $createdByUserHasImage;
                $returnArray["c"] = $createdByUserImageLink;
                $returnArray["d"] = $createdByUserAbb;
                $returnArray["e"] = $createdByUserSubAccountType;
                $returnArray["f"] = $dateCreated;
                $returnArray["g"] = $dateModified;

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

    public function getIndividualGuestSchoolGallery($guestSchoolImageId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guest_school_id, title, description,
            image,is_deleted,created_by_user_prime_id,
            created_by_user_account_id,created_by_user_sub_account_type,date_created, 
            date_modified FROM guest_school_gallery WHERE guest_school_image_id = ?;");
            $stmt->bind_param("i", $guestSchoolImageId);
            if ($stmt->execute()) {
                $stmt->bind_result($guestSchoolId, $title, $description,
                    $image, $isDeleted, $createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType,
                    $dateCreated, $dateModified);
                $stmt->fetch();
                $user = new user();
                $school = new school();

                $guestSchoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $returnArray["1"] = $title;
                $returnArray["2"] = $description;
                $returnArray["3"] = $image;
                $returnArray["4"] = $isDeleted;

                $returnArray["5"] = $guestSchoolId;
                $returnArray["6"] = $guestSchoolTitle;
                $returnArray["7"] = $guestSchoolAbb;
                $returnArray["8"] = $guestSchoolHasImage;
                $returnArray["9"] = $guestSchoolImageLink;

                $returnArray["a"] = $createdByUserName;
                $returnArray["b"] = $createdByUserHasImage;
                $returnArray["c"] = $createdByUserImageLink;
                $returnArray["d"] = $createdByUserAbb;
                $returnArray["e"] = $createdByUserSubAccountType;
                $returnArray["f"] = $dateCreated;
                $returnArray["g"] = $dateModified;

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

    public function getIndividualGuestAlumni($guestAlumniId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guest_school_id, name, occupation,
            batch,priority,is_active_ex_student,description,
            image,is_deleted,created_by_user_prime_id,
            created_by_user_account_id,created_by_user_sub_account_type,date_created, 
            date_modified FROM guest_alumni WHERE guest_alumni_id = ?;");
            $stmt->bind_param("i", $guestAlumniId);
            if ($stmt->execute()) {
                $stmt->bind_result($guestSchoolId, $name, $occupation, $batch, $priority, $isActiveExStudent, $description,
                    $image, $isDeleted, $createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType,
                    $dateCreated, $dateModified);
                $stmt->fetch();
                $user = new user();
                $school = new school();

                $guestSchoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                if ($isActiveExStudent > 0) {
                    $exStudentId = $school->getExStudentIdFromGuestAlumniId($guestAlumniId);
                } else {
                    $exStudentId = 0;
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $returnArray["1"] = $name;
                $returnArray["2"] = $occupation;
                $returnArray["3"] = $batch;
                $returnArray["4"] = $priority;
                $returnArray["5"] = $isActiveExStudent;
                $returnArray["6"] = $description;
                $returnArray["7"] = $image;
                $returnArray["8"] = $isDeleted;

                $returnArray["9"] = $guestSchoolId;
                $returnArray["a"] = $guestSchoolTitle;
                $returnArray["b"] = $guestSchoolAbb;
                $returnArray["c"] = $guestSchoolHasImage;
                $returnArray["d"] = $guestSchoolImageLink;

                $returnArray["e"] = $createdByUserName;
                $returnArray["f"] = $createdByUserHasImage;
                $returnArray["g"] = $createdByUserImageLink;
                $returnArray["h"] = $createdByUserAbb;
                $returnArray["i"] = $createdByUserSubAccountType;
                $returnArray["j"] = $dateCreated;
                $returnArray["k"] = $dateModified;
                $returnArray["l"] = $exStudentId;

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

    public function getIndividualGuestContact($guestContactId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guest_school_id, name, type, description,
            is_deleted,created_by_user_prime_id,
            created_by_user_account_id,created_by_user_sub_account_type,date_created, 
            date_modified FROM guest_contacts WHERE guest_contact_id = ?;");
            $stmt->bind_param("i", $guestContactId);
            if ($stmt->execute()) {
                $stmt->bind_result($guestSchoolId, $name, $type, $description,
                    $isDeleted, $createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType,
                    $dateCreated, $dateModified);
                $stmt->fetch();
                $user = new user();
                $school = new school();

                $guestSchoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $returnArray["1"] = $name;
                $returnArray["2"] = $type;
                $returnArray["3"] = $description;
                $returnArray["4"] = $isDeleted;

                $returnArray["5"] = $guestSchoolId;
                $returnArray["6"] = $guestSchoolTitle;
                $returnArray["7"] = $guestSchoolAbb;
                $returnArray["8"] = $guestSchoolHasImage;
                $returnArray["9"] = $guestSchoolImageLink;

                $returnArray["a"] = $createdByUserName;
                $returnArray["b"] = $createdByUserHasImage;
                $returnArray["c"] = $createdByUserImageLink;
                $returnArray["d"] = $createdByUserAbb;
                $returnArray["e"] = $createdByUserSubAccountType;
                $returnArray["f"] = $dateCreated;
                $returnArray["g"] = $dateModified;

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

    public function selectAllNonPrimeGuestSchools()
    {
        try {
            $school = new school();

            $isDeleted = 0;
            $responseListOfGuestSchools = array();

            $queryListOfGuestSchools = "select guest_school_id, title, has_image,
            image, abb, address from guest_schools where is_deleted = $isDeleted order by title asc;";
            $resultListOfGuestSchools = mysqli_query($this->con, $queryListOfGuestSchools);
            while ($row = mysqli_fetch_array($resultListOfGuestSchools)) {
                $guestSchoolId = $row['guest_school_id'];
                if($school->checkIfGuestSchoolExistsNonDeletedInPrimeSchool($guestSchoolId)){
                    /*Do nothing*/
                }else{
                    $guestSchoolTitle = $row['title'];
                    $guestSchoolHasImage = $row['has_image'];
                    $guestSchoolImageLink = $row['image'];
                    $guestSchoolAbb = $row['abb'];
                    $guestSchoolDescription = $row['address'];

                    array_push($responseListOfGuestSchools, array(
                        '1' => $guestSchoolId,
                        '2' => $guestSchoolTitle,
                        '3' => $guestSchoolDescription,
                        '4' => $guestSchoolHasImage,
                        '5' => $guestSchoolImageLink,
                        '6' => $guestSchoolAbb
                    ));
                }
            }

            if (isset($responseListOfGuestSchools)) {
                return $responseListOfGuestSchools;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllGuestSchools()
    {
        try {
            $isDeleted = 0;
            $queryListOfGuestSchools = "SELECT guest_school_id, title, has_image,
            image, abb, address FROM guest_schools where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfGuestSchools = array();

            $resultListOfGuestSchools = mysqli_query($this->con, $queryListOfGuestSchools);
            while ($row = mysqli_fetch_array($resultListOfGuestSchools)) {
                $guestSchoolId = $row['guest_school_id'];
                $guestSchoolTitle = $row['title'];
                $guestSchoolHasImage = $row['has_image'];
                $guestSchoolImageLink = $row['image'];
                $guestSchoolAbb = $row['abb'];
                $guestSchoolDescription = $row['address'];

                array_push($responseListOfGuestSchools, array(
                    '1' => $guestSchoolId,
                    '2' => $guestSchoolTitle,
                    '3' => $guestSchoolDescription,
                    '4' => $guestSchoolHasImage,
                    '5' => $guestSchoolImageLink,
                    '6' => $guestSchoolAbb
                ));
            }

            if (isset($responseListOfGuestSchools)) {
                return $responseListOfGuestSchools;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllPrimeSchools()
    {
        try {
            $isDeleted = 0;
            $queryListOfPrimeSchools = "SELECT guest_school_id FROM prime_schools 
            where is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfPrimeSchools = array();
            $school = new school();

            $resultListOfPrimeSchools = mysqli_query($this->con, $queryListOfPrimeSchools);
            while ($row = mysqli_fetch_array($resultListOfPrimeSchools)) {
                $guestSchoolId = $row['guest_school_id'];
                $guestSchoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);
                $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                $guestSchoolDescription = $this->getAddressFromGuestSchoolId($guestSchoolId);

                array_push($responseListOfPrimeSchools, array(
                    '1' => $guestSchoolId,
                    '2' => $guestSchoolTitle,
                    '3' => $guestSchoolDescription,
                    '4' => $guestSchoolHasImage,
                    '5' => $guestSchoolImageLink,
                    '6' => $guestSchoolAbb
                ));
            }

            if (isset($responseListOfPrimeSchools)) {
                return $responseListOfPrimeSchools;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectPrimeSchoolOfferedCourses($selectId)
    {
        try {
            $school = new school();
            $course = new course();
            $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($selectId);
            $isDeleted = 0;
            $queryListOfSchoolStreams = "SELECT stream_schools_id FROM stream_schools where guest_school_id = $guestSchoolId and 
            is_deleted = $isDeleted ORDER BY date_created DESC;";
            $resultListOfSchoolStreams = mysqli_query($this->con, $queryListOfSchoolStreams);
            while ($row = mysqli_fetch_array($resultListOfSchoolStreams)) {
                $streamSchoolsId = $row['stream_schools_id'];
                $queryListOfPrimeSchoolOfferedCourses = "SELECT course_id FROM courses_offered_by_schools where stream_schools_id = $streamSchoolsId 
                and is_deleted = $isDeleted ORDER BY date_created DESC;";
                $responseListOfPrimeSchoolOfferedCourses = array();
                $courseDescription = "";
                $resultListOfPrimeSchoolOfferedCourses = mysqli_query($this->con, $queryListOfPrimeSchoolOfferedCourses);
                while ($row = mysqli_fetch_array($resultListOfPrimeSchoolOfferedCourses)) {
                    $courseId = $row['course_id'];
                    $courseTitle = $course->getCourseTitleFromCourseId($courseId);
                    $courseHasImage = $course->getCourseHasImageFromCourseId($courseId);
                    $courseImageLink = $course->getCourseImageLinkFromCourseId($courseId);
                    $courseAbb = $course->getCourseAbbFromCourseId($courseId);
                    array_push($responseListOfPrimeSchoolOfferedCourses, array(
                        '1' => $courseId,
                        '2' => $courseTitle,
                        '3' => $courseDescription,
                        '4' => $courseHasImage,
                        '5' => $courseImageLink,
                        '6' => $courseAbb
                    ));
                }
            }

            if (isset($responseListOfPrimeSchoolOfferedCourses)) {
                return $responseListOfPrimeSchoolOfferedCourses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfSchoolOffersMultipleCoursesFromSchoolId($schoolId)
    {
        $school = new school();
        $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
        $streamId = $school->getStreamIdFromGuestSchoolId($guestSchoolId);
        $streamSchoolId = $school->getStreamSchoolIdFromGuestSchoolId($guestSchoolId, $streamId);
        $isDeleted = 0;
        $stmt = $this->con->prepare("SELECT course_id FROM courses_offered_by_schools WHERE stream_schools_id = ? AND is_deleted = ?;");
        $stmt->bind_param("ii", $streamSchoolId, $isDeleted);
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
    }

    public function getCourseOfferedIdFromCourseIdAndSchoolId($courseId, $schoolId)
    {
        try {
            $course = new course();
            $school = new school();

            $streamId = $course->getStreamIdFromCourseId($courseId);
            $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);
            $streamSchoolId = $school->getStreamSchoolIdFromGuestSchoolId($guestSchoolId, $streamId);

            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT courses_offered_id FROM courses_offered_by_schools WHERE course_id = ? 
            AND stream_schools_id = ? AND is_deleted = ?;");
            $stmt->bind_param("iii", $courseId, $streamSchoolId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($courseOfferedId);
                $stmt->fetch();
                $stmt->close();
                return $courseOfferedId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualGuestSchoolReview($guestReviewId)
    {
        try {
            $school = new school();
            $user = new user();
            $queryListOfGuestSchoolReview = "select guest_review_id, is_deleted, stars, is_prime, guest_school_id,user_id, 
            date_created, date_modified, title, description from guest_reviews where guest_review_id = $guestReviewId 
            order by date_modified desc;";
            $resultListOfGuestSchoolReview = mysqli_query($this->con, $queryListOfGuestSchoolReview);
            $responseListOfGuestSchoolReview = array();
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolReview)) {
                $guestReviewId = $row['guest_review_id'];
                $isDeleted = intval($row['is_deleted']);
                $isPrime = intval($row['is_prime']);
                $review = $row['stars'];
                $guestSchoolId = intval($row['guest_school_id']);
                $dateCreated = $row['date_created'];
                $dateModified = getTimeAgo($row['date_modified']);
                $userId = $row['user_id'];
                $guestSchoolReviewTitle = $row['title'];
                $guestSchoolReviewDescription = $row['description'];

                $guestSchoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                if($guestSchoolHasImage > 0){
                    $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);
                    $guestSchoolAbb = "";
                }else{
                    $guestSchoolImageLink = "";
                    $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                }
               
                
                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                
                if($isPrime > 0){
                    $guestReviewUserPrimeId = $school->getGuestReviewUserPrimeIdFromGuestReviewId($guestReviewId);
                    $reviewUserPrimeId = $school->getCreatedByUserPrimeIdFromGuestReviewUserPrimeId($guestReviewUserPrimeId);
                    $reviewUserAccountId = $school->getCreatedByUserAccountIdFromGuestReviewUserPrimeId($guestReviewUserPrimeId);
                    $reviewUserSubAccountType = $school->getCreatedByUserSubAccountTypeFromGuestReviewUserPrimeId($guestReviewUserPrimeId);
                    $reviewUserAccountType = $school->getCreatedByUserSubAccountTypeFromGuestReviewUserPrimeId($reviewUserSubAccountType);

                    $guestSchoolReviewLeftByUserName = $user->getOfficialUserName($reviewUserPrimeId, $reviewUserAccountId, $reviewUserSubAccountType);
                    $guestSchoolReviewLeftByUserHasImage = $user->getOfficialUserHasPic($reviewUserPrimeId, $reviewUserAccountId, $reviewUserSubAccountType);
                    if($guestSchoolReviewLeftByUserHasImage > 0){
                        $guestSchoolReviewUserImageLink = $user->getOfficialUserPic($reviewUserPrimeId, $reviewUserAccountId, $reviewUserSubAccountType);
                        $guestSchoolReviewUserAbb = "";
                    }else{
                        $guestSchoolReviewUserImageLink ="";
                        $guestSchoolReviewUserAbb = $user->getOfficialUserAbb($reviewUserPrimeId, $reviewUserAccountId, $reviewUserSubAccountType);
                    }
                    
                   
                }else{
                    $guestSchoolReviewLeftByUserName = $user->getUserNameFromUserId($userId);
                    $guestSchoolReviewLeftByUserHasImage = 1;
                    $guestSchoolReviewUserImageLink = $user->getGoogleProfilePicFromUserId($userId);
                    $guestSchoolReviewUserAbb = "";
                    $reviewUserAccountType = "Guest";
                }
                
                $responseListOfGuestSchoolReview = array(
                    '1' => $guestReviewId,
                    '2' => $guestSchoolReviewTitle,
                    '3' => $guestSchoolReviewDescription,

                    '4' => $guestSchoolTitle,
                    '5' => $guestSchoolAbb,
                    '6' => $guestSchoolHasImage,
                    '7' => $guestSchoolImageLink,

                    '8' => $review,
                    '9' => $isDeleted,

                    'a' => $guestSchoolReviewLeftByUserName,
                    'b' => $guestSchoolReviewLeftByUserHasImage,
                    'c' => $guestSchoolReviewUserImageLink,
                    'd' => $guestSchoolReviewUserAbb,
                    'e' => $reviewUserAccountType,
                    'f' => $dateCreated,
                    'g' => $dateModified
                );
            }

            if (isset($responseListOfGuestSchoolReview)) {
                return $responseListOfGuestSchoolReview;
            } else {
                return false;
            }
        } catch
        (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfGoogleNearestSchools($userLat, $userLan)
    {
        try {
            $isDeleted = 0;
            $general = new general();

            $queryAllSchools = "SELECT
            *, (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( lat ) )
            * cos( radians( lng ) - radians($userLan) )
            + sin ( radians($userLat) )
            * sin( radians( lat ) )
            )
            ) AS distance
            FROM google_school
            HAVING distance < 50 AND is_deleted = $isDeleted
            ORDER BY distance asc
            LIMIT 0 , 500;";

            $responseAllSchools = array();
            $resultAllSchools = mysqli_query($this->con, $queryAllSchools);
            while ($row = mysqli_fetch_array($resultAllSchools)) {
                $googleSchoolId = $row['google_school_id'];
                $isDeleted = $row['is_deleted'];
                if ($isDeleted > 0) {
                    /*Do nothing*/
                } else {
                    $schoolLat = $row['lat'];
                    $schoolLan = $row['lng'];
                    $imageLink = $row['image_link'];
                    $isNew = $row['is_new'];
                    $visited =  $row['visited'];
                    $isAdded =  $row['is_added'];
                    $address =  $row['address'];
                    $name =  $row['name'];

                    if (strcasecmp($imageLink, '') == 0 ||
                        $imageLink == null) {
                        $hasImage = 0;
                        $abb = "Z";
                    }else{
                        $hasImage = 1;
                        $abb = "";
                    }


                    $distanceTag = $general->distanceBetweenTwoPoints($schoolLat, $schoolLan, $userLat, $userLan);

                    array_push($responseAllSchools, array(
                        '1' => $googleSchoolId,
                        '2' => $hasImage,
                        '3' => $imageLink,
                        '4' => $abb,
                        '5' => $visited,
                        '6' => $isAdded,
                        '7' => $address,
                        '8' => $isNew,
                        '9' => $name,
                        'a' => $distanceTag,
                        'b' => "",

                        'c' => $schoolLat,
                        'd' => $schoolLan
                    ));
                }
            }

            if (isset($responseAllSchools)) {
                return $responseAllSchools;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSpecificSchoolCoursesOffered($guestSchoolId, $isDeleted)
    {
        try {
            $course = new course();

            $responseCoursesAndFees = array();
            $responseCoursesAndFeesHeader = array();

            $queryListOfGuestSchoolStreams = "SELECT stream_schools_id FROM stream_schools where is_deleted = $isDeleted
                AND guest_school_id = $guestSchoolId ORDER BY date_created DESC;";
            $resultListOfGuestSchoolStreams = mysqli_query($this->con, $queryListOfGuestSchoolStreams);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolStreams)) {
                $streamSchoolsId = $row['stream_schools_id'];
                $queryListOfGuestSchoolCourses = "SELECT courses_offered_id, course_id, course_cost, date_modified 
                    FROM courses_offered_by_schools where is_deleted = $isDeleted
                    AND stream_schools_id = $streamSchoolsId ORDER BY date_created DESC;";
                $resultListOfGuestSchoolCourses = mysqli_query($this->con, $queryListOfGuestSchoolCourses);
                while ($row = mysqli_fetch_array($resultListOfGuestSchoolCourses)) {
                    $coursesOfferedId = $row['courses_offered_id'];
                    $courseId = $row['course_id'];
                    $courseCost = $row['course_cost'];
                    $courseCost = $courseCost + 0;
                    $dateModified = $row['date_modified'];
                    $lastUpdated = getTimeAgo($dateModified);
                    $courseTitle = $course->getCourseTitleFromCourseId($courseId);

                    setlocale(LC_MONETARY, 'en_IN');
                    $courseCost = money_format('%!i', $courseCost);

                    $courseCost = preg_replace('~\.0+$~','',$courseCost);

                    array_push($responseCoursesAndFees, array(
                        '1' => $coursesOfferedId,
                        '2' => $courseTitle,
                        '3' => $courseCost . " ₹",
                        '4' => 0,
                        '5' => $lastUpdated
                    ));

                    array_push($responseCoursesAndFeesHeader, array(
                        '1' => $courseTitle,
                        '4' => 0
                    ));
                }
            }

            if (isset($responseCoursesAndFees)) {
                $json = array(
                    '1' => $responseCoursesAndFeesHeader,
                    '2' => $responseCoursesAndFees
                );
                return $json;
            } else {
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getAdmissionEmailFromGuestSchoolId($schoolId)
    {
        try {
            $type = "EmailAdmission";
            $stmt = $this->con->prepare("SELECT description FROM guest_contacts WHERE guest_school_id = ? 
            AND type = ? LIMIT 1;");
            $stmt->bind_param("is", $schoolId, $type);
            if ($stmt->execute()) {
                $stmt->bind_result($email);
                $stmt->fetch();
                $stmt->close();
                return $email;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getGeneralEmailFromGuestSchoolId($schoolId)
    {
        try {
            $type = "EmailGeneral";
            $stmt = $this->con->prepare("SELECT description FROM guest_contacts WHERE guest_school_id = ? 
            AND type = ? LIMIT 1;");
            $stmt->bind_param("is", $schoolId, $type);
            if ($stmt->execute()) {
                $stmt->bind_result($email);
                $stmt->fetch();
                $stmt->close();
                return $email;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEnquiriesEmailFromGuestSchoolId($schoolId)
    {
        try {
            $type = "EmailEnquiries";
            $stmt = $this->con->prepare("SELECT description FROM guest_contacts WHERE guest_school_id = ? 
            AND type = ? LIMIT 1;");
            $stmt->bind_param("is", $schoolId, $type);
            if ($stmt->execute()) {
                $stmt->bind_result($email);
                $stmt->fetch();
                $stmt->close();
                return $email;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getFacebookPageLinkFromGuestSchoolId($schoolId)
    {
        try {
            $type = "Facebook";
            $stmt = $this->con->prepare("SELECT description FROM guest_contacts WHERE guest_school_id = ? 
            AND type = ? LIMIT 1;");
            $stmt->bind_param("is", $schoolId, $type);
            if ($stmt->execute()) {
                $stmt->bind_result($email);
                $stmt->fetch();
                $stmt->close();
                return $email;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTwitterLinkFromGuestSchoolId($schoolId)
    {
        try {
            $type = "Twitter";
            $stmt = $this->con->prepare("SELECT description FROM guest_contacts WHERE guest_school_id = ? 
            AND type = ? LIMIT 1;");
            $stmt->bind_param("is", $schoolId, $type);
            if ($stmt->execute()) {
                $stmt->bind_result($email);
                $stmt->fetch();
                $stmt->close();
                return $email;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getWebsiteLinkFromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT website FROM guest_schools WHERE guest_school_id = ?;");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($website);
                $stmt->fetch();
                $stmt->close();
                return $website;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsCoachingFromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_coaching FROM guest_schools WHERE guest_school_id = ?");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($isCoaching);
                $stmt->fetch();
                $stmt->close();
                return $isCoaching;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolDescriptionFromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT description FROM guest_schools WHERE guest_school_id = ?");
            $stmt->bind_param("i", $guestSchoolId);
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

    public function getAddressFromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT address FROM guest_schools WHERE guest_school_id = ?");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($address);
                $stmt->fetch();
                $stmt->close();
                return $address;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStreamIdFromGuestSchoolId($guestSchoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT stream_id FROM stream_schools WHERE guest_school_id = ? 
            AND is_deleted = ?;");
            $stmt->bind_param("ii", $guestSchoolId, $isDeleted);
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

    private function getSchoolPrincipalFromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT principal FROM guest_schools WHERE guest_school_id = ?");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($principal);
                $stmt->fetch();
                $stmt->close();
                return $principal;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolVicePrincipalFromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT vice_principal FROM guest_schools WHERE guest_school_id = ?;");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($vicePrincipal);
                $stmt->fetch();
                $stmt->close();
                return $vicePrincipal;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolLatFromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lat FROM guest_schools WHERE guest_school_id = ?;");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($lat);
                $stmt->fetch();
                $stmt->close();
                return $lat;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolLanFromGuestSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lan FROM guest_schools WHERE guest_school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($lan);
                $stmt->fetch();
                $stmt->close();
                return $lan;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolX1LatFromGuestSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lat_x1 FROM guest_schools WHERE guest_school_id = ?");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($latX1);
                $stmt->fetch();
                $stmt->close();
                return $latX1;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolX1LanFromGuestSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lan_x1 FROM guest_schools WHERE guest_school_id = ?");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($lanX1);
                $stmt->fetch();
                $stmt->close();
                return $lanX1;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolX2LatFromGuestSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lat_x2 FROM guest_schools WHERE guest_school_id = ?");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($lanX2);
                $stmt->fetch();
                $stmt->close();
                return $lanX2;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolX2LanFromGuestSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lan_x2 FROM guest_schools WHERE guest_school_id = ?");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($lanX2);
                $stmt->fetch();
                $stmt->close();
                return $lanX2;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolX3LatFromGuestSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lat_x3 FROM guest_schools WHERE guest_school_id = ?");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($lanX3);
                $stmt->fetch();
                $stmt->close();
                return $lanX3;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolX3LanFromGuestSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lan_x3 FROM guest_schools WHERE guest_school_id = ?");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($lanX3);
                $stmt->fetch();
                $stmt->close();
                return $lanX3;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolX4LatFromGuestSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lat_x4 FROM guest_schools WHERE guest_school_id = ?");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($lanX4);
                $stmt->fetch();
                $stmt->close();
                return $lanX4;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolX4LanFromGuestSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lan_x4 FROM guest_schools WHERE guest_school_id = ?");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($lanX4);
                $stmt->fetch();
                $stmt->close();
                return $lanX4;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTitleFromGuestReviewId($guestReviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT title FROM guest_reviews WHERE guest_review_id = ?;");
            $stmt->bind_param("i", $guestReviewId);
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

    private function getDescriptionFromGuestReviewId($guestReviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT description FROM guest_reviews WHERE guest_review_id = ?;");
            $stmt->bind_param("i", $guestReviewId);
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

    private function getStarsFromGuestReviewId($guestReviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT stars FROM guest_reviews WHERE guest_review_id = ?;");
            $stmt->bind_param("i", $guestReviewId);
            if ($stmt->execute()) {
                $stmt->bind_result($stars);
                $stmt->fetch();
                $stmt->close();
                return $stars;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createGuestSchool($title, $description, $abb, $address, $phone, $website, $lat, $lan,
                                      $latX1, $latX2, $latX3, $latX4, $lanX1, $lanX2, $lanX3, $lanX4,
                                      $hasImage, $imageLink, $isCoaching, $schoolIsPrime, $streamId, $principle, $vicePrinciple,
                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO guest_schools (title, description, abb,address,phone,website,lat,lan,
            lat_x1,lat_x2,lat_x3,lat_x4,lan_x1,lan_x2,lan_x3,lan_x4,has_image,image,is_coaching,is_prime,principal,vice_principal,
            is_deleted, created_by_user_prime_id, created_user_account_id,
            created_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("ssssssddddddddddisiissiiisss", $title, $description, $abb, $address, $phone, $website, $lat, $lan,
                $latX1, $latX2, $latX3, $latX4, $lanX1, $lanX2, $lanX3, $lanX4, $hasImage, $imageLink, $isCoaching, $schoolIsPrime,
                $principle, $vicePrinciple, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $guestSchoolId = mysqli_insert_id($this->con);
                $stmt->close();
                $isDeleted = 0;
                $this->addGuestSchoolToStreamSchool($isDeleted, $streamId, $guestSchoolId, $userPrimeId,
                    $userAccountId, $userSubAccountType);
                return true;
            } else {
                /*echo "Error: %s.\n".$stmt->error;*/
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function addGuestSchoolToStreamSchool($isDeleted, $streamId, $guestSchoolId, $userPrimeId,
                                                 $userAccountId, $userSubAccountType)
    {
        $school = new school();
        if ($school->checkGuestSchoolExistsInStreamSchoolFromStreamIdAndGuestSchoolId($guestSchoolId, $streamId)) {
            $streamSchoolId = $school->getStreamSchoolIdFromGuestSchoolId($guestSchoolId, $streamId);
            $currentIsDeleted = $school->getIsDeletedFromStreamSchoolId($streamSchoolId);
            $currentStreamId = $school->getStreamIdFromStreamSchoolId($streamSchoolId);
            if ($currentStreamId == $streamId) {
                if ($currentIsDeleted == $isDeleted) {
                    /* Do nothing*/
                    return true;
                } else {
                    if ($school->setIsDeletedFromStreamSchoolId($isDeleted, $streamSchoolId)) {
                        return true;
                    } else {
                        return false;
                    }
                }
            } else {
                if ($currentIsDeleted == $isDeleted) {
                    if ($school->setStreamIdFromStreamSchoolId($streamId, $streamSchoolId)) {
                        return true;
                    } else {
                        return false;
                    }
                } else {
                    if ($school->setStreamIdFromStreamSchoolId($streamId, $streamSchoolId)) {
                        if ($school->setIsDeletedFromStreamSchoolId($isDeleted, $streamSchoolId)) {
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        return false;
                    }
                }
            }
        } else {
            try {
                $stmt = $this->con->prepare("INSERT INTO stream_schools (guest_school_id, stream_id,
                is_deleted, created_by_user_prime_id, created_by_user_account_id, 
                created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?);");
                $dateCreated = getServerTimeComplete();

                $stmt->bind_param("iiiiisss", $guestSchoolId, $streamId, $isDeleted, $userPrimeId,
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
    }

    public function updateGuestSchool($isDeleted, $guestSchoolId, $title, $description, $abb, $address, $phone,
                                      $website, $lat, $lan, $latX1, $latX2, $latX3, $latX4, $lanX1, $lanX2, $lanX3,
                                      $lanX4, $hasImage, $imageLink, $isCoaching, $schoolIsPrime, $streamId, $principle, $vicePrinciple,
                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $school = new school();
            $stmt = $this->con->prepare("UPDATE guest_schools SET title = ?, description = ?, abb = ?,
            address = ?,phone = ?,website = ?,lat = ?,lan = ?,lat_x1 = ?,lat_x2 = ?,lat_x3 = ?,lat_x4 = ?,
            lan_x1 = ?,lan_x2 = ?,lan_x3 = ?,lan_x4 = ?,has_image = ?,image = ?,is_coaching = ?,is_prime = ?,principal = ?, vice_principal = ?,
            is_deleted = ?, created_by_user_prime_id = ?, created_user_account_id = ?, 
            created_user_sub_account_type = ?,date_modified = ? WHERE guest_schools.guest_school_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssssssddddddddddisiissiiissi", $title, $description, $abb, $address, $phone, $website, $lat, $lan,
                $latX1, $latX2, $latX3, $latX4, $lanX1, $lanX2, $lanX3, $lanX4, $hasImage, $imageLink, $isCoaching, $schoolIsPrime,
                $principle, $vicePrinciple, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $guestSchoolId);

            $currentGuestSchoolStreamId = $school->getStreamIdFromGuestSchoolId($guestSchoolId);

            if ($stmt->execute()) {
                $stmt->close();
                if ($streamId == $currentGuestSchoolStreamId) {
                    /*Do nothing*/
                } else {
                    $tempIsDeleted = 1;
                    $currentStreamSchoolId = $school->getStreamSchoolIdFromGuestSchoolId($guestSchoolId, $currentGuestSchoolStreamId);
                    $school->setIsDeletedFromStreamSchoolId($tempIsDeleted, $currentStreamSchoolId);
                }

                $school->addGuestSchoolToStreamSchool($isDeleted, $streamId, $guestSchoolId,
                    $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function getFirstMessageEmployeeFirebaseIdFromPrimeSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT first_message_employee_chat_firebase_id FROM prime_schools WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($firstMessageEmployeeFirebaseId);
                $stmt->fetch();
                $stmt->close();
                return $firstMessageEmployeeFirebaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getFirstMessageExStudentFirebaseIdFromPrimeSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT first_message_ex_student_chat_firebase_id FROM prime_schools WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($firstMessageExStudentFirebaseId);
                $stmt->fetch();
                $stmt->close();
                return $firstMessageExStudentFirebaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getFirstMessageTeacherFirebaseIdFromPrimeSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT first_message_teacher_chat_firebase_id FROM prime_schools WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($firstMessageTeacherFirebaseId);
                $stmt->fetch();
                $stmt->close();
                return $firstMessageTeacherFirebaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getFirstMessageStaffFirebaseIdFromPrimeSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT first_message_staff_chat_firebase_id FROM prime_schools WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($firstMessageStaffFirebaseId);
                $stmt->fetch();
                $stmt->close();
                return $firstMessageStaffFirebaseId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createPrimeSchool($guestSchoolId, $schoolDoctorName, $schoolDoctorPhoneNumber,
                                      $employeeChatRoom, $teacherChatRoom, $exStudentChatRoom, $exStudentProofTitle, $exStudentProofDescription,
                                      $workingHoursStartTime, $workingHoursEndTime, $numberOfWorkingHours,
                                      $userPrimeId, $userAccountId, $userSubAccountType,
                                      $hasEmployeeChatRoom, $hasExStudentChatRoom, $hasStaffChatRoom, $staffChatRoom, $hasTeacherChatRoom,
                                      $firebaseFirstMessageEmployeeChatId, $firebaseFirstMessageExStudentChatId, $firebaseFirstMessageStaffChatId,
                                      $firebaseFirstMessageTeacherChatId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO prime_schools (guest_school_id, school_doctor_name, school_doctor_phone_number,
            employee_chat_room,teacher_chat_room,ex_student_chat_room,ex_student_proof_title,ex_student_proof_description,
            working_hours_start_time,working_hours_end_time,number_of_working_hours,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified,
            has_employee_chat_room,has_ex_student_chat_room,has_staff_chat_room,staff_chat_room,has_teacher_chat_room,
            first_message_employee_chat_firebase_id,first_message_ex_student_chat_firebase_id,
            first_message_teacher_chat_firebase_id,first_message_staff_chat_firebase_id) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("isssssssssiiiisssiiisissss", $guestSchoolId, $schoolDoctorName, $schoolDoctorPhoneNumber, $employeeChatRoom,
                $teacherChatRoom, $exStudentChatRoom, $exStudentProofTitle, $exStudentProofDescription, $workingHoursStartTime, $workingHoursEndTime, $numberOfWorkingHours,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated,
                $hasEmployeeChatRoom, $hasExStudentChatRoom, $hasStaffChatRoom, $staffChatRoom, $hasTeacherChatRoom,
                $firebaseFirstMessageEmployeeChatId, $firebaseFirstMessageExStudentChatId,
                $firebaseFirstMessageTeacherChatId, $firebaseFirstMessageStaffChatId);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $schoolId = mysqli_insert_id($this->con);
                $stmt->close();

                $chat = new chat();
                $schoolName = $this->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                if ($this->getGuestSchoolHasImage($guestSchoolId) > 0) {
                    $schoolImageLink = $this->getGuestSchoolHasImage($guestSchoolId);
                } else {
                    $schoolImageLink = "";
                }

                if ($hasEmployeeChatRoom > 0) {
                    $chatTitle = "Employees of " . $schoolName;
                    $chatType = "fixed_employees";
                    $chatDescription = "";
                    $chatImageLink = $schoolImageLink;
                    $addUsers = false;
                    $chat->createFixedSchoolEmployeesChat($schoolId, $employeeChatRoom, $chatTitle,
                        $chatType, $chatDescription, $chatImageLink, $addUsers,
                        $userPrimeId, $userAccountId, $userSubAccountType, $firebaseFirstMessageEmployeeChatId);
                }

                if ($hasTeacherChatRoom > 0) {
                    $chatTitle = "Teachers of " . $schoolName;
                    $chatType = "fixed_teachers";
                    $chatDescription = "";
                    $chatImageLink = $schoolImageLink;
                    $addUsers = false;
                    $chat->createFixedSchoolTeachersChat($schoolId, $teacherChatRoom, $chatTitle,
                        $chatType, $chatDescription, $chatImageLink, $addUsers,
                        $userPrimeId, $userAccountId, $userSubAccountType, $firebaseFirstMessageTeacherChatId);
                }

                if ($hasStaffChatRoom > 0) {
                    $chatTitle = "Staff of " . $schoolName;
                    $chatType = "fixed_staff";
                    $chatDescription = "";
                    $chatImageLink = $schoolImageLink;
                    $addUsers = false;
                    $chat->createFixedSchoolStaffChat($schoolId, $staffChatRoom, $chatTitle,
                        $chatType, $chatDescription, $chatImageLink, $addUsers,
                        $userPrimeId, $userAccountId, $userSubAccountType, $firebaseFirstMessageStaffChatId);
                }

                if ($hasExStudentChatRoom > 0) {
                    $chatTitle = "Ex-Students of " . $schoolName;
                    $chatType = "fixed_ex_student_school";
                    $chatDescription = "";
                    $chatImageLink = $schoolImageLink;
                    $addUsers = false;
                    $chat->createFixedSchoolExStudentsChat($schoolId, $exStudentChatRoom, $chatTitle,
                        $chatType, $chatDescription, $chatImageLink, $addUsers,
                        $userPrimeId, $userAccountId, $userSubAccountType, $firebaseFirstMessageExStudentChatId);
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

    public function updatePrimeSchool($isDeleted, $guestSchoolId, $schoolId, $schoolDoctorName, $schoolDoctorPhoneNumber,
                                      $exStudentProofTitle, $exStudentProofDescription,
                                      $workingHoursStartTime, $workingHoursEndTime, $numberOfWorkingHours,
                                      $userPrimeId, $userAccountId, $userSubAccountType,
                                      $hasEmployeeChatRoom, $hasExStudentChatRoom, $hasStaffChatRoom, $hasTeacherChatRoom)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_schools SET guest_school_id = ?, school_doctor_name = ?, 
            school_doctor_phone_number = ?,ex_student_proof_title = ?,ex_student_proof_description = ?,
            working_hours_start_time = ?,working_hours_end_time = ?,number_of_working_hours = ?,
            is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ?, has_employee_chat_room = ?,
            has_ex_student_chat_room = ?,has_staff_chat_room = ?,has_teacher_chat_room = ? 
            WHERE prime_schools.school_id = ?;");

            $dateModified = getServerTimeComplete();

            $school = new school();
            $currentHasEmployeeChatRoom = $school->getHasEmployeeChatRoomFromSchoolId($schoolId);
            $currentHasExStudentChatRoom = $school->getHasExStudentChatRoomFromSchoolId($schoolId);
            $currentHasTeacherChatRoom = $school->getHasTeacherChatRoomFromSchoolId($schoolId);
            $currentHasStaffChatRoom = $school->getHasStaffChatRoomFromSchoolId($schoolId);

            $stmt->bind_param("issssssiiiissiiiii", $guestSchoolId, $schoolDoctorName, $schoolDoctorPhoneNumber, $exStudentProofTitle,
                $exStudentProofDescription, $workingHoursStartTime, $workingHoursEndTime, $numberOfWorkingHours,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified,
                $hasEmployeeChatRoom, $hasExStudentChatRoom, $hasStaffChatRoom, $hasTeacherChatRoom, $schoolId);

            if ($stmt->execute()) {
                $stmt->close();

                $chat = new chat();
                $school = new school();
                $schoolName = $this->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                if ($this->getGuestSchoolHasImage($guestSchoolId) > 0) {
                    $schoolImageLink = $this->getGuestSchoolImage($guestSchoolId);
                } else {
                    $schoolImageLink = "";
                }

                if ($currentHasEmployeeChatRoom > 0) {
                    if ($hasEmployeeChatRoom > 0) {
                        /* Do nothing */
                    } else {
                        /* Turn off chat */
                        $chatType = "fixed_employees";
                        if ($chat->checkIfSchoolFixedChatExistsFromSchoolIdAndChatType($schoolId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                            $isDeleted = 1;
                            if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                $chat->notifyChatUsersOfChatDeletedFromChatId($chatId, $schoolId);
                            }
                        }
                    }
                } else {
                    if ($hasEmployeeChatRoom > 0) {
                        $chatType = "fixed_employees";
                        if ($chat->checkIfSchoolFixedChatExistsFromSchoolIdAndChatType($schoolId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                            $isDeleted = $chat->getIsDeletedFromChatId($chatId);
                            if ($isDeleted > 0) {
                                $isDeleted = 0;
                                if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                    $chat->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
                                }
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $chatTitle = "Employees of " . $schoolName;
                            $chatType = "fixed_employees";
                            $chatDescription = "";
                            $chatImageLink = $schoolImageLink;
                            $addUsers = true;
                            $firstMessageEmployeeFirebaseId = $school->getFirstMessageEmployeeFirebaseIdFromPrimeSchoolId($schoolId);
                            $employeeChatRoom = $this->getEmployeeChatRoomFromSchoolId($schoolId);
                            $chat->createFixedSchoolEmployeesChat($schoolId, $employeeChatRoom, $chatTitle,
                                $chatType, $chatDescription, $chatImageLink, $addUsers,
                                $userPrimeId, $userAccountId, $userSubAccountType,
                                $firstMessageEmployeeFirebaseId);
                        }
                    } else {
                        /* Do nothing */
                    }
                }

                if ($currentHasExStudentChatRoom > 0) {
                    if ($hasExStudentChatRoom > 0) {
                        /* Do nothing */
                    } else {
                        /* Turn off chat */
                        $chatType = "fixed_ex_student_school";
                        if ($chat->checkIfSchoolFixedChatExistsFromSchoolIdAndChatType($schoolId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                            $isDeleted = 1;
                            if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                $chat->notifyChatUsersOfChatDeletedFromChatId($chatId, $schoolId);
                            }
                        }
                    }
                } else {
                    if ($hasExStudentChatRoom > 0) {
                        $chatType = "fixed_ex_student_school";
                        if ($chat->checkIfSchoolFixedChatExistsFromSchoolIdAndChatType($schoolId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                            $isDeleted = $chat->getIsDeletedFromChatId($chatId);
                            if ($isDeleted > 0) {
                                $isDeleted = 0;
                                if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                    $chat->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
                                }
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $chatTitle = "ExStudents of " . $schoolName;
                            $chatType = "fixed_ex_student_school";
                            $chatDescription = "";
                            $chatImageLink = $schoolImageLink;
                            $addUsers = true;
                            $firstMessageExStudentFirebaseId = $school->getFirstMessageExStudentFirebaseIdFromPrimeSchoolId($schoolId);
                            $employeeChatRoom = $this->getExStudentChatRoomFromSchoolId($schoolId);
                            $chat->createFixedSchoolExStudentsChat($schoolId, $employeeChatRoom, $chatTitle,
                                $chatType, $chatDescription, $chatImageLink, $addUsers,
                                $userPrimeId, $userAccountId, $userSubAccountType,
                                $firstMessageExStudentFirebaseId);
                        }
                    } else {
                        /* Do nothing */
                    }
                }

                if ($currentHasTeacherChatRoom > 0) {
                    if ($hasTeacherChatRoom > 0) {
                        /* Do nothing */
                    } else {
                        /* Turn off chat */
                        $chatType = "fixed_teachers";
                        if ($chat->checkIfSchoolFixedChatExistsFromSchoolIdAndChatType($schoolId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                            $isDeleted = 1;
                            if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                $chat->notifyChatUsersOfChatDeletedFromChatId($chatId, $schoolId);
                            }
                        }
                    }
                } else {
                    if ($hasTeacherChatRoom > 0) {
                        $chatType = "fixed_teachers";
                        if ($chat->checkIfSchoolFixedChatExistsFromSchoolIdAndChatType($schoolId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                            $isDeleted = $chat->getIsDeletedFromChatId($chatId);
                            if ($isDeleted > 0) {
                                $isDeleted = 0;
                                if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                    $chat->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
                                }
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $chatTitle = "Teachers of " . $schoolName;
                            $chatType = "fixed_teachers";
                            $chatDescription = "";
                            $chatImageLink = $schoolImageLink;
                            $addUsers = true;
                            $firstMessageTeacherFirebaseId = $school->getFirstMessageTeacherFirebaseIdFromPrimeSchoolId($schoolId);
                            $employeeChatRoom = $this->getTeacherChatRoomFromSchoolId($schoolId);
                            $chat->createFixedSchoolTeachersChat($schoolId, $employeeChatRoom, $chatTitle,
                                $chatType, $chatDescription, $chatImageLink, $addUsers,
                                $userPrimeId, $userAccountId, $userSubAccountType,
                                $firstMessageTeacherFirebaseId);
                        }
                    } else {
                        /* Do nothing */
                    }
                }

                if ($currentHasStaffChatRoom > 0) {
                    if ($hasStaffChatRoom > 0) {
                        /* Do nothing */
                    } else {
                        /* Turn off chat */
                        $chatType = "fixed_staff";
                        if ($chat->checkIfSchoolFixedChatExistsFromSchoolIdAndChatType($schoolId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                            $isDeleted = 1;
                            if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                $chat->notifyChatUsersOfChatDeletedFromChatId($chatId, $schoolId);
                            }
                        }
                    }
                } else {
                    if ($hasStaffChatRoom > 0) {
                        $chatType = "fixed_staff";
                        if ($chat->checkIfSchoolFixedChatExistsFromSchoolIdAndChatType($schoolId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                            $isDeleted = $chat->getIsDeletedFromChatId($chatId);
                            if ($isDeleted > 0) {
                                $isDeleted = 0;
                                if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                    $chat->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
                                }
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $chatTitle = "Staff of " . $schoolName;
                            $chatType = "fixed_staff";
                            $chatDescription = "";
                            $chatImageLink = $schoolImageLink;
                            $addUsers = true;
                            $firstMessageStaffFirebaseId = $school->getFirstMessageStaffFirebaseIdFromPrimeSchoolId($schoolId);
                            $employeeChatRoom = $this->getStaffChatRoomFromSchoolId($schoolId);
                            $chat->createFixedSchoolStaffChat($schoolId, $employeeChatRoom, $chatTitle,
                                $chatType, $chatDescription, $chatImageLink, $addUsers,
                                $userPrimeId, $userAccountId, $userSubAccountType,
                                $firstMessageStaffFirebaseId);
                        }
                    } else {
                        /* Do nothing */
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

    public function updateSchool($schoolId, $schoolDoctorName, $schoolDoctorPhoneNumber,
                                 $exStudentProofTitle, $exStudentProofDescription,
                                 $workingHoursStartTime, $workingHoursEndTime, $numberOfWorkingHours,
                                 $userPrimeId, $userAccountId, $userSubAccountType,
                                 $hasEmployeeChatRoom, $hasExStudentChatRoom, $hasStaffChatRoom, $hasTeacherChatRoom,
                                 $hasAlumniManagement, $employeeReviewShow, $employeeReviewShowScores,
                                 $employeeReviewInterval, $hasSchoolBusService, $autoConfirmEmployeeLocationAttendance,
                                 $autoConfirmStudentLocationAttendance, $referenceContactName, $referenceContactPhoneNumber,
                                 $referenceContactEmail, $trackEmployeeLocationDuringWorkingHours, $address,
                                 $website, $phone, $principle, $vicePrinciple, $hasEmployeePerformanceReviews)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_schools SET school_doctor_name = ?, 
            school_doctor_phone_number = ?,ex_student_proof_title = ?,ex_student_proof_description = ?,
            working_hours_start_time = ?,working_hours_end_time = ?,number_of_working_hours = ?,
            created_by_user_prime_id = ?, created_by_user_account_id = ?, created_by_user_sub_account_type = ?,
            date_modified = ?, has_employee_chat_room = ?,has_ex_student_chat_room = ?,has_staff_chat_room = ?,
            has_teacher_chat_room = ? WHERE prime_schools.school_id = ?;");

            $dateModified = getServerTimeComplete();

            $school = new school();
            $currentHasEmployeeChatRoom = $school->getHasEmployeeChatRoomFromSchoolId($schoolId);
            $currentHasExStudentChatRoom = $school->getHasExStudentChatRoomFromSchoolId($schoolId);
            $currentHasTeacherChatRoom = $school->getHasTeacherChatRoomFromSchoolId($schoolId);
            $currentHasStaffChatRoom = $school->getHasStaffChatRoomFromSchoolId($schoolId);
            $guestSchoolId = $school->getGuestSchoolIdFromSchoolId($schoolId);

            $stmt->bind_param("ssssssiiissiiiii", $schoolDoctorName, $schoolDoctorPhoneNumber, $exStudentProofTitle,
                $exStudentProofDescription, $workingHoursStartTime, $workingHoursEndTime, $numberOfWorkingHours,
                $userPrimeId, $userAccountId, $userSubAccountType, $dateModified,
                $hasEmployeeChatRoom, $hasExStudentChatRoom, $hasStaffChatRoom, $hasTeacherChatRoom, $schoolId);

            if ($stmt->execute()) {
                $stmt->close();

                $chat = new chat();
                $school = new school();
                $schoolName = $this->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                if ($this->getGuestSchoolHasImage($guestSchoolId) > 0) {
                    $schoolImageLink = $this->getGuestSchoolImage($guestSchoolId);
                } else {
                    $schoolImageLink = "";
                }

                if ($currentHasEmployeeChatRoom > 0) {
                    if ($hasEmployeeChatRoom > 0) {
                        /* Do nothing */
                    } else {
                        /* Turn off chat */
                        $chatType = "fixed_employees";
                        if ($chat->checkIfSchoolFixedChatExistsFromSchoolIdAndChatType($schoolId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                            $isDeleted = 1;
                            if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                $chat->notifyChatUsersOfChatDeletedFromChatId($chatId, $schoolId);
                            }
                        }
                    }
                } else {
                    if ($hasEmployeeChatRoom > 0) {
                        $chatType = "fixed_employees";
                        if ($chat->checkIfSchoolFixedChatExistsFromSchoolIdAndChatType($schoolId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                            $isDeleted = $chat->getIsDeletedFromChatId($chatId);
                            if ($isDeleted > 0) {
                                $isDeleted = 0;
                                if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                    $chat->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
                                }
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $chatTitle = "Employees of " . $schoolName;
                            $chatType = "fixed_employees";
                            $chatDescription = "";
                            $chatImageLink = $schoolImageLink;
                            $addUsers = true;
                            $firstMessageEmployeeFirebaseId = $school->getFirstMessageEmployeeFirebaseIdFromPrimeSchoolId($schoolId);
                            $employeeChatRoom = $this->getEmployeeChatRoomFromSchoolId($schoolId);
                            $chat->createFixedSchoolEmployeesChat($schoolId, $employeeChatRoom, $chatTitle,
                                $chatType, $chatDescription, $chatImageLink, $addUsers,
                                $userPrimeId, $userAccountId, $userSubAccountType,
                                $firstMessageEmployeeFirebaseId);
                        }
                    } else {
                        /* Do nothing */
                    }
                }

                if ($currentHasExStudentChatRoom > 0) {
                    if ($hasExStudentChatRoom > 0) {
                        /* Do nothing */
                    } else {
                        /* Turn off chat */
                        $chatType = "fixed_ex_student_school";
                        if ($chat->checkIfSchoolFixedChatExistsFromSchoolIdAndChatType($schoolId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                            $isDeleted = 1;
                            if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                $chat->notifyChatUsersOfChatDeletedFromChatId($chatId, $schoolId);
                            }
                        }
                    }
                } else {
                    if ($hasExStudentChatRoom > 0) {
                        $chatType = "fixed_ex_student_school";
                        if ($chat->checkIfSchoolFixedChatExistsFromSchoolIdAndChatType($schoolId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                            $isDeleted = $chat->getIsDeletedFromChatId($chatId);
                            if ($isDeleted > 0) {
                                $isDeleted = 0;
                                if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                    $chat->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
                                }
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $chatTitle = "ExStudents of " . $schoolName;
                            $chatType = "fixed_ex_student_school";
                            $chatDescription = "";
                            $chatImageLink = $schoolImageLink;
                            $addUsers = true;
                            $firstMessageExStudentFirebaseId = $school->getFirstMessageExStudentFirebaseIdFromPrimeSchoolId($schoolId);
                            $employeeChatRoom = $this->getExStudentChatRoomFromSchoolId($schoolId);
                            $chat->createFixedSchoolExStudentsChat($schoolId, $employeeChatRoom, $chatTitle,
                                $chatType, $chatDescription, $chatImageLink, $addUsers,
                                $userPrimeId, $userAccountId, $userSubAccountType,
                                $firstMessageExStudentFirebaseId);
                        }
                    } else {
                        /* Do nothing */
                    }
                }

                if ($currentHasTeacherChatRoom > 0) {
                    if ($hasTeacherChatRoom > 0) {
                        /* Do nothing */
                    } else {
                        /* Turn off chat */
                        $chatType = "fixed_teachers";
                        if ($chat->checkIfSchoolFixedChatExistsFromSchoolIdAndChatType($schoolId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                            $isDeleted = 1;
                            if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                $chat->notifyChatUsersOfChatDeletedFromChatId($chatId, $schoolId);
                            }
                        }
                    }
                } else {
                    if ($hasTeacherChatRoom > 0) {
                        $chatType = "fixed_teachers";
                        if ($chat->checkIfSchoolFixedChatExistsFromSchoolIdAndChatType($schoolId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                            $isDeleted = $chat->getIsDeletedFromChatId($chatId);
                            if ($isDeleted > 0) {
                                $isDeleted = 0;
                                if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                    $chat->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
                                }
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $chatTitle = "Teachers of " . $schoolName;
                            $chatType = "fixed_teachers";
                            $chatDescription = "";
                            $chatImageLink = $schoolImageLink;
                            $addUsers = true;
                            $firstMessageTeacherFirebaseId = $school->getFirstMessageTeacherFirebaseIdFromPrimeSchoolId($schoolId);
                            $employeeChatRoom = $this->getTeacherChatRoomFromSchoolId($schoolId);
                            $chat->createFixedSchoolTeachersChat($schoolId, $employeeChatRoom, $chatTitle,
                                $chatType, $chatDescription, $chatImageLink, $addUsers,
                                $userPrimeId, $userAccountId, $userSubAccountType,
                                $firstMessageTeacherFirebaseId);
                        }
                    } else {
                        /* Do nothing */
                    }
                }

                if ($currentHasStaffChatRoom > 0) {
                    if ($hasStaffChatRoom > 0) {
                        /* Do nothing */
                    } else {
                        /* Turn off chat */
                        $chatType = "fixed_staff";
                        if ($chat->checkIfSchoolFixedChatExistsFromSchoolIdAndChatType($schoolId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                            $isDeleted = 1;
                            if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                $chat->notifyChatUsersOfChatDeletedFromChatId($chatId, $schoolId);
                            }
                        }
                    }
                } else {
                    if ($hasStaffChatRoom > 0) {
                        $chatType = "fixed_staff";
                        if ($chat->checkIfSchoolFixedChatExistsFromSchoolIdAndChatType($schoolId, $chatType)) {
                            $chatId = $chat->getChatIdOfSchoolFixedChatFromSchoolIdAndChatType($schoolId, $chatType);
                            $isDeleted = $chat->getIsDeletedFromChatId($chatId);
                            if ($isDeleted > 0) {
                                $isDeleted = 0;
                                if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                    $chat->notifyChatUsersOfFixedChatCreationFromChatId($chatId, $schoolId);
                                }
                            } else {
                                /*Do nothing*/
                            }
                        } else {
                            $chatTitle = "Staff of " . $schoolName;
                            $chatType = "fixed_staff";
                            $chatDescription = "";
                            $chatImageLink = $schoolImageLink;
                            $addUsers = true;
                            $firstMessageStaffFirebaseId = $school->getFirstMessageStaffFirebaseIdFromPrimeSchoolId($schoolId);
                            $employeeChatRoom = $this->getStaffChatRoomFromSchoolId($schoolId);
                            $chat->createFixedSchoolStaffChat($schoolId, $employeeChatRoom, $chatTitle,
                                $chatType, $chatDescription, $chatImageLink, $addUsers,
                                $userPrimeId, $userAccountId, $userSubAccountType,
                                $firstMessageStaffFirebaseId);
                        }
                    } else {
                        /* Do nothing */
                    }
                }

                $subscription = new subscription();
                $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);

                $subscription->updateSchoolSubscriptionClient($subscriptionClientId, $hasAlumniManagement, $employeeReviewShow,
                    $employeeReviewShowScores, $employeeReviewInterval, $hasSchoolBusService, $autoConfirmEmployeeLocationAttendance,
                    $autoConfirmStudentLocationAttendance, $referenceContactName, $referenceContactPhoneNumber,
                    $referenceContactEmail, $trackEmployeeLocationDuringWorkingHours, $hasEmployeePerformanceReviews);

                $school->updateGuestSchoolDetails($guestSchoolId, $address,
                    $website, $phone, $principle, $vicePrinciple,
                    $userPrimeId, $userAccountId, $userSubAccountType);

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

    public function listOfAllSchools($isDeleted)
    {
        try {
            $queryAllSchools = "SELECT * FROM guest_schools where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseAllSchools = array();
            $stream = new stream();

            $resultAllSchools = mysqli_query($this->con, $queryAllSchools);
            while ($row = mysqli_fetch_array($resultAllSchools)) {

                $guestSchoolId = $row['guest_school_id'];
                $isPrime = $row['is_prime'];
                $isCoaching = $row['is_coaching'];
                $schoolTitle = $row['title'];
                $schoolDescription = $row['description'];
                $schoolAbb = $row['abb'];
                $schoolHasImage = $row['has_image'];
                $schoolImageLink = $row['image'];

                $streamId = $this->getStreamIdFromGuestSchoolId($guestSchoolId);
                $streamName = $stream->getStreamTitleFromStreamId($streamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($streamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($streamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($streamId);

                $schoolLat = $row['lat'];
                $schoolLan = $row['lan'];

                $isDeleted = $row['is_deleted'];
                $dateCreated = $row['date_created'];

                array_push($responseAllSchools, array(
                    'school_id' => $guestSchoolId,
                    'school_is_prime' => $isPrime,
                    'school_description' => $schoolDescription,
                    'school_is_coaching' => $isCoaching,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,

                    'school_title' => $schoolTitle,
                    'school_lat' => $schoolLat,
                    'school_lan' => $schoolLan,

                    'school_stream_id' => $streamId,
                    'school_stream_name' => $streamName,
                    'school_stream_abb' => $streamAbb,
                    'school_stream_has_image' => $streamHasImage,
                    'school_stream_image_link' => $streamImageLink,

                    'is_deleted' => $isDeleted,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseAllSchools)) {
                return $responseAllSchools;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStreamSchools($streamId)
    {
        try {
            $isDeleted = 0;
            $queryAllSchools = "SELECT * FROM stream_schools where is_deleted = $isDeleted and stream_id = $streamId
            ORDER BY date_created DESC;";
            $responseAllSchools = array();
            $stream = new stream();

            $resultAllSchools = mysqli_query($this->con, $queryAllSchools);
            while ($row = mysqli_fetch_array($resultAllSchools)) {

                $guestSchoolId = $row['guest_school_id'];
                $isPrime = $this->getIsPrimeFromGuestSchoolId($guestSchoolId);
                $isCoaching = $this->getIsCoachingFromGuestSchoolId($guestSchoolId);
                $schoolTitle = $this->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $schoolDescription = $this->getSchoolDescriptionFromGuestSchoolId($guestSchoolId);
                $schoolAbb = $this->getGuestSchoolAbb($guestSchoolId);
                $schoolHasImage = $this->getGuestSchoolHasImage($guestSchoolId);
                $schoolImageLink = $this->getGuestSchoolImage($guestSchoolId);

                $streamId = $this->getStreamIdFromGuestSchoolId($guestSchoolId);
                $streamName = $stream->getStreamTitleFromStreamId($streamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($streamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($streamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($streamId);

                $schoolLat = $this->getSchoolLatFromGuestSchoolId($guestSchoolId);
                $schoolLan = $this->getSchoolLanFromGuestSchoolId($guestSchoolId);

                $isDeleted = $this->getIsDeletedFromGuestSchoolId($guestSchoolId);
                $dateCreated = $this->getDateCreatedFromGuestSchoolId($guestSchoolId);

                array_push($responseAllSchools, array(
                    'school_id' => $guestSchoolId,
                    'school_is_prime' => $isPrime,
                    'school_description' => $schoolDescription,
                    'school_is_coaching' => $isCoaching,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,

                    'school_title' => $schoolTitle,
                    'school_lat' => $schoolLat,
                    'school_lan' => $schoolLan,

                    'school_stream_id' => $streamId,
                    'school_stream_name' => $streamName,
                    'school_stream_abb' => $streamAbb,
                    'school_stream_has_image' => $streamHasImage,
                    'school_stream_image_link' => $streamImageLink,

                    'is_deleted' => $isDeleted,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseAllSchools)) {
                return $responseAllSchools;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfCourseSchools($courseId)
    {
        try {
            $isDeleted = 0;
            $queryAllSchools = "SELECT * FROM courses_offered_by_schools where is_deleted = $isDeleted and course_id = $courseId
            ORDER BY date_created DESC;";
            $responseAllSchools = array();
            $stream = new stream();

            $resultAllSchools = mysqli_query($this->con, $queryAllSchools);
            while ($row = mysqli_fetch_array($resultAllSchools)) {

                $guestSchoolId = $row['guest_school_id'];
                $isPrime = $this->getIsPrimeFromGuestSchoolId($guestSchoolId);
                $isCoaching = $this->getIsCoachingFromGuestSchoolId($guestSchoolId);
                $schoolTitle = $this->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $schoolDescription = $this->getSchoolDescriptionFromGuestSchoolId($guestSchoolId);
                $schoolAbb = $this->getGuestSchoolAbb($guestSchoolId);
                $schoolHasImage = $this->getGuestSchoolHasImage($guestSchoolId);
                $schoolImageLink = $this->getGuestSchoolImage($guestSchoolId);

                $streamId = $this->getStreamIdFromGuestSchoolId($guestSchoolId);
                $streamName = $stream->getStreamTitleFromStreamId($streamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($streamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($streamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($streamId);

                $schoolLat = $this->getSchoolLatFromGuestSchoolId($guestSchoolId);
                $schoolLan = $this->getSchoolLanFromGuestSchoolId($guestSchoolId);

                $isDeleted = $this->getIsDeletedFromGuestSchoolId($guestSchoolId);
                $dateCreated = $this->getDateCreatedFromGuestSchoolId($guestSchoolId);

                array_push($responseAllSchools, array(
                    'school_id' => $guestSchoolId,
                    'school_is_prime' => $isPrime,
                    'school_description' => $schoolDescription,
                    'school_is_coaching' => $isCoaching,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,

                    'school_title' => $schoolTitle,
                    'school_lat' => $schoolLat,
                    'school_lan' => $schoolLan,

                    'school_stream_id' => $streamId,
                    'school_stream_name' => $streamName,
                    'school_stream_abb' => $streamAbb,
                    'school_stream_has_image' => $streamHasImage,
                    'school_stream_image_link' => $streamImageLink,

                    'is_deleted' => $isDeleted,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseAllSchools)) {
                return $responseAllSchools;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllNearestSchools($userLat, $userLan)
    {
        try {
            $isDeleted = 0;
            $general = new general();
            $school = new school();
            $stream = new stream();

            $queryAllSchools = "SELECT
            *, (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( lat ) )
            * cos( radians( lan ) - radians($userLan) )
            + sin ( radians($userLat) )
            * sin( radians( lat ) )
            )
            ) AS distance
            FROM guest_schools
            HAVING distance < 50 AND is_deleted = $isDeleted
            ORDER BY distance asc
            LIMIT 0 , 500;";

            $responseAllSchools = array();
            $resultAllSchools = mysqli_query($this->con, $queryAllSchools);
            while ($row = mysqli_fetch_array($resultAllSchools)) {
                $guestSchoolId = $row['guest_school_id'];
                $isDeleted = $row['is_deleted'];
                if ($isDeleted > 0) {
                    /*Do nothing*/
                } else {
                    $isDeleted = 0;
                    $queryListOfStreamSchools = "select stream_id from stream_schools where is_deleted = $isDeleted 
                    and guest_school_id = $guestSchoolId order by date_modified desc;";
                    $iterator = 0;
                    $resultListOfStreamSchools = mysqli_query($this->con, $queryListOfStreamSchools);
                    while ($row = mysqli_fetch_array($resultListOfStreamSchools)) {
                        $streamId = $row['stream_id'];
                        $iterator++;
                        $isPrime = $school->getIsPrimeFromGuestSchoolId($guestSchoolId);
                        $isCoaching = $school->getIsCoachingFromGuestSchoolId($guestSchoolId);
                        $schoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                        $address = $school->getAddressFromGuestSchoolId($guestSchoolId);
                        $streamTitle = $stream->getStreamTitleFromStreamId($streamId);
                        if ($iterator > 1) {
                            $schoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
                            $schoolLan = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);
                            /* Prevents overlap of markers */
                            $randAddLat = mt_rand(10, 100) / 1000000;
                            $randAddLan = mt_rand(10, 100) / 1000000;
                            $schoolLat = $schoolLat + $randAddLat;
                            $schoolLan = $schoolLan + $randAddLan;
                        } else {
                            $schoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
                            $schoolLan = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);
                        }

                        $distanceTag = $general->distanceBetweenTwoPoints($schoolLat, $schoolLan, $userLat, $userLan);

                        $schoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                        $schoolImage = $school->getGuestSchoolImage($guestSchoolId);
                        $schoolAbb = $school->getGuestSchoolAbb($guestSchoolId);

                        array_push($responseAllSchools, array(
                            '1' => $guestSchoolId,
                            '2' => $schoolHasImage,
                            '3' => $schoolImage,
                            '4' => $schoolAbb,
                            '5' => $streamId,
                            '6' => $isPrime,
                            '7' => $address,
                            '8' => $isCoaching,
                            '9' => $schoolTitle,
                            'a' => $distanceTag,
                            'b' => $streamTitle
                        ));
                    }
                }
            }

            if (isset($responseAllSchools)) {
                return $responseAllSchools;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfStreamNearestSchools($userLat, $userLan, $streamId)
    {
        try {
            $isDeleted = 0;
            $general = new general();
            $course = new course();
            $school = new school();

            $queryAllSchools = "SELECT
            *, (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( lat ) )
            * cos( radians( lan ) - radians($userLan) )
            + sin ( radians($userLat) )
            * sin( radians( lat ) )
            )
            ) AS distance
            FROM guest_schools
            HAVING distance < 50 AND is_deleted = $isDeleted
            ORDER BY distance asc
            LIMIT 0 , 500;";

            $responseAllSchools = array();
            $resultAllSchools = mysqli_query($this->con, $queryAllSchools);
            while ($row = mysqli_fetch_array($resultAllSchools)) {
                $guestSchoolId = $row['guest_school_id'];
                $isDeleted = $row['is_deleted'];
                if ($isDeleted > 0) {
                    /*Do nothing*/
                } else {
                    $isDeleted = 0;
                    $queryListOfStreamSchools = "select stream_schools_id, stream_id from stream_schools 
                    where is_deleted = $isDeleted and guest_school_id = $guestSchoolId order by date_modified desc;";
                    $resultListOfStreamSchools = mysqli_query($this->con, $queryListOfStreamSchools);
                    while ($row = mysqli_fetch_array($resultListOfStreamSchools)) {
                        $schoolStreamId = $row['stream_schools_id'];
                        $currentStreamId = $row['stream_id'];
                        if ($streamId == $currentStreamId) {
                            $queryListOfCoursesOffered = "select course_id from courses_offered_by_schools where is_deleted = $isDeleted 
                            and stream_schools_id = $schoolStreamId order by date_modified desc;";
                            $resultListOfCoursesOffered = mysqli_query($this->con, $queryListOfCoursesOffered);
                            $iterator = 0;
                            while ($row = mysqli_fetch_array($resultListOfCoursesOffered)) {
                                $iterator++;
                                $courseId = $row['course_id'];
                                $courseTitle = $course->getCourseTitleFromCourseId($courseId);
                                $isPrime = $school->getIsPrimeFromGuestSchoolId($guestSchoolId);
                                $isCoaching = $school->getIsCoachingFromGuestSchoolId($guestSchoolId);
                                $schoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                                $address = $school->getAddressFromGuestSchoolId($guestSchoolId);
                                if ($iterator > 1) {
                                    $schoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
                                    $schoolLan = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);
                                    /* Prevents overlap of markers */
                                    $randAddLat = mt_rand(10, 100) / 1000000;
                                    $randAddLan = mt_rand(10, 100) / 1000000;
                                    $schoolLat = $schoolLat + $randAddLat;
                                    $schoolLan = $schoolLan + $randAddLan;
                                } else {
                                    $schoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
                                    $schoolLan = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);
                                }

                                $distanceTag = $general->distanceBetweenTwoPoints($schoolLat, $schoolLan, $userLat, $userLan);

                                $schoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                                $schoolImage = $school->getGuestSchoolImage($guestSchoolId);
                                $schoolAbb = $school->getGuestSchoolAbb($guestSchoolId);

                                array_push($responseAllSchools, array(
                                    '1' => $guestSchoolId,
                                    '2' => $schoolHasImage,
                                    '3' => $schoolImage,
                                    '4' => $schoolAbb,
                                    '5' => $courseId,
                                    '6' => $isPrime,
                                    '7' => $address,
                                    '8' => $isCoaching,
                                    '9' => $schoolTitle,
                                    'a' => $distanceTag,
                                    'b' => $courseTitle
                                ));
                            }
                        }
                    }
                }
            }

            if (isset($responseAllSchools)) {
                return $responseAllSchools;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfCourseNearestSchools($userLat, $userLan, $courseId)
    {
        try {
            $course = new course();
            $general = new general();
            $school = new school();
            $streamId = $course->getStreamIdFromCourseId($courseId);

            $isDeleted = 0;
            $queryAllSchools = "SELECT
            *, (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( lat ) )
            * cos( radians( lan ) - radians($userLan) )
            + sin ( radians($userLat) )
            * sin( radians( lat ) )
            )
            ) AS distance
            FROM guest_schools
            HAVING distance < 50 AND is_deleted = $isDeleted
            ORDER BY distance asc
            LIMIT 0 , 500;";

            $responseAllSchools = array();
            $resultAllSchools = mysqli_query($this->con, $queryAllSchools);
            while ($row = mysqli_fetch_array($resultAllSchools)) {
                $guestSchoolId = $row['guest_school_id'];
                $isDeleted = 0;
                $queryListOfStreamSchools = "select stream_schools_id, stream_id from stream_schools 
                where is_deleted = $isDeleted and guest_school_id = $guestSchoolId order by date_modified desc;";
                $resultListOfStreamSchools = mysqli_query($this->con, $queryListOfStreamSchools);
                while ($row = mysqli_fetch_array($resultListOfStreamSchools)) {
                    $schoolStreamId = $row['stream_schools_id'];
                    $currentStreamId = $row['stream_id'];
                    if ($streamId == $currentStreamId) {
                        $queryListOfCoursesOffered = "select course_id from courses_offered_by_schools where is_deleted = $isDeleted 
                            and stream_schools_id = $schoolStreamId order by date_modified desc;";
                        $resultListOfCoursesOffered = mysqli_query($this->con, $queryListOfCoursesOffered);
                        $iterator = 0;
                        while ($row = mysqli_fetch_array($resultListOfCoursesOffered)) {
                            $currentCourseId = $row['course_id'];
                            if ($currentCourseId == $courseId) {
                                $iterator++;
                                $courseTitle = $course->getCourseTitleFromCourseId($courseId);
                                $isPrime = $school->getIsPrimeFromGuestSchoolId($guestSchoolId);
                                $isCoaching = $school->getIsCoachingFromGuestSchoolId($guestSchoolId);
                                $schoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                                $address = $school->getAddressFromGuestSchoolId($guestSchoolId);
                                if ($iterator > 1) {
                                    $schoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
                                    $schoolLan = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);
                                    /* Prevents overlap of markers */
                                    $randAddLat = mt_rand(10, 100) / 1000000;
                                    $randAddLan = mt_rand(10, 100) / 1000000;
                                    $schoolLat = $schoolLat + $randAddLat;
                                    $schoolLan = $schoolLan + $randAddLan;
                                } else {
                                    $schoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
                                    $schoolLan = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);
                                }

                                $distanceTag = $general->distanceBetweenTwoPoints($schoolLat, $schoolLan, $userLat, $userLan);

                                $schoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                                $schoolImage = $school->getGuestSchoolImage($guestSchoolId);
                                $schoolAbb = $school->getGuestSchoolAbb($guestSchoolId);

                                array_push($responseAllSchools, array(
                                    '1' => $guestSchoolId,
                                    '2' => $schoolHasImage,
                                    '3' => $schoolImage,
                                    '4' => $schoolAbb,
                                    '5' => $courseId,
                                    '6' => $isPrime,
                                    '7' => $address,
                                    '8' => $isCoaching,
                                    '9' => $schoolTitle,
                                    'a' => $distanceTag,
                                    'b' => $courseTitle
                                ));
                            }
                        }
                    }
                }
            }

            if (isset($responseAllSchools)) {
                return $responseAllSchools;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMapCourseNearestSchools($userLat, $userLan, $courseId)
    {
        try {
            $course = new course();
            $school = new school();
            $streamId = $course->getStreamIdFromCourseId($courseId);
            $isDeleted = 0;
            $queryAllSchools = "SELECT
            *, (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( lat ) )
            * cos( radians( lan ) - radians($userLan) )
            + sin ( radians($userLat) )
            * sin( radians( lat ) )
            )
            ) AS distance
            FROM guest_schools
            HAVING distance < 50 AND is_deleted = $isDeleted
            ORDER BY distance asc
            LIMIT 0 , 500;";

            $responseAllSchools = array();

            $resultAllSchools = mysqli_query($this->con, $queryAllSchools);
            while ($row = mysqli_fetch_array($resultAllSchools)) {
                $guestSchoolId = $row['guest_school_id'];
                $isDeleted = 0;
                $queryListOfStreamSchools = "select stream_schools_id, stream_id from stream_schools where is_deleted = $isDeleted 
                    and guest_school_id = $guestSchoolId order by date_modified desc;";
                $resultListOfStreamSchools = mysqli_query($this->con, $queryListOfStreamSchools);
                while ($row = mysqli_fetch_array($resultListOfStreamSchools)) {
                    $schoolStreamId = $row['stream_schools_id'];
                    $currentStreamId = $row['stream_id'];
                    if ($streamId == $currentStreamId) {
                        $queryListOfCoursesOffered = "select course_id from courses_offered_by_schools where is_deleted = $isDeleted 
                            and stream_schools_id = $schoolStreamId order by date_modified desc;";
                        $resultListOfCoursesOffered = mysqli_query($this->con, $queryListOfCoursesOffered);
                        $iterator = 0;
                        while ($row = mysqli_fetch_array($resultListOfCoursesOffered)) {
                            $currentCourseId = $row['course_id'];
                            if ($currentCourseId == $courseId) {
                                $iterator++;
                                $isPrime = $school->getIsPrimeFromGuestSchoolId($guestSchoolId);
                                $isCoaching = $school->getIsCoachingFromGuestSchoolId($guestSchoolId);
                                $schoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                                $address = $school->getAddressFromGuestSchoolId($guestSchoolId);
                                $courseImageLink = $course->getCourseImageLinkFromCourseId($courseId);
                                if ($iterator > 1) {
                                    $schoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
                                    $schoolLan = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);
                                    /* Prevents overlap of markers */
                                    $randAddLat = mt_rand(10, 100) / 1000000;
                                    $randAddLan = mt_rand(10, 100) / 1000000;
                                    $schoolLat = $schoolLat + $randAddLat;
                                    $schoolLan = $schoolLan + $randAddLan;
                                } else {
                                    $schoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
                                    $schoolLan = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);
                                }

                                array_push($responseAllSchools, array(
                                    '1' => $guestSchoolId,
                                    '2' => $courseId,
                                    '3' => $isPrime,
                                    '4' => $address,
                                    '5' => $isCoaching,
                                    '6' => $schoolTitle,
                                    '7' => $schoolLat,
                                    '8' => $schoolLan,
                                    '9' => $courseImageLink
                                ));
                            }
                        }
                    }
                }
            }

            if (isset($responseAllSchools)) {
                return $responseAllSchools;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMapAllNearestSchools($userLat, $userLan)
    {
        try {
            $isDeleted = 0;
            $queryAllSchools = "SELECT
            *, (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( lat ) )
            * cos( radians( lan ) - radians($userLan) )
            + sin ( radians($userLat) )
            * sin( radians( lat ) )
            )
            ) AS distance
            FROM guest_schools
            HAVING distance < 50 AND is_deleted = $isDeleted
            ORDER BY distance asc
            LIMIT 0 , 500;";

            $responseAllSchools = array();
            $school = new school();
            /*$course = new course();*/
            $stream = new stream();

            $resultAllSchools = mysqli_query($this->con, $queryAllSchools);
            while ($row = mysqli_fetch_array($resultAllSchools)) {
                $guestSchoolId = $row['guest_school_id'];
                $isDeleted = $row['is_deleted'];
                if ($isDeleted > 0) {
                    /*Do nothing*/
                } else {
                    $isDeleted = 0;
                    $queryListOfStreamSchools = "select stream_id from stream_schools where is_deleted = $isDeleted 
                    and guest_school_id = $guestSchoolId order by date_modified desc;";
                    $iterator = 0;
                    $resultListOfStreamSchools = mysqli_query($this->con, $queryListOfStreamSchools);
                    while ($row = mysqli_fetch_array($resultListOfStreamSchools)) {
                        /*$schoolStreamId = $row['stream_schools_id'];*/
                        $streamId = $row['stream_id'];
                        $iterator++;
                        $isPrime = $school->getIsPrimeFromGuestSchoolId($guestSchoolId);
                        $isCoaching = $school->getIsCoachingFromGuestSchoolId($guestSchoolId);
                        $schoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                        $address = $school->getAddressFromGuestSchoolId($guestSchoolId);
                        $streamImageLink = $stream->getStreamImageLinkFromStreamId($streamId);
                        if ($iterator > 1) {
                            $schoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
                            $schoolLan = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);
                            /* Prevents overlap of markers */
                            $randAddLat = mt_rand(10, 100) / 1000000;
                            $randAddLan = mt_rand(10, 100) / 1000000;
                            $schoolLat = $schoolLat + $randAddLat;
                            $schoolLan = $schoolLan + $randAddLan;
                        } else {
                            $schoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
                            $schoolLan = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);
                        }

                        array_push($responseAllSchools, array(
                            '1' => $guestSchoolId,
                            '2' => $streamId,
                            '3' => $isPrime,
                            '4' => $address,
                            '5' => $isCoaching,
                            '6' => $schoolTitle,
                            '7' => $schoolLat,
                            '8' => $schoolLan,
                            '9' => $streamImageLink
                        ));

                        /*$queryListOfCoursesOffered = "select * from courses_offered_by_schools where is_deleted = $isDeleted
                        and stream_schools_id = $schoolStreamId order by date_modified desc;";
                        $resultListOfCoursesOffered = mysqli_query($this->con, $queryListOfCoursesOffered);
                        $iterator = 0;
                        while ($row = mysqli_fetch_array($resultListOfCoursesOffered)) {
                            $iterator++;
                            $courseId = $row['course_id'];
                            $isPrime = $school->getIsPrimeFromGuestSchoolId($guestSchoolId);
                            $isCoaching = $school->getIsCoachingFromGuestSchoolId($guestSchoolId);
                            $schoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                            $address = $school->getAddressFromGuestSchoolId($guestSchoolId);
                            $courseImageLink = $course->getCourseImageLinkFromCourseId($courseId);
                            if ($iterator > 1) {
                                $schoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
                                $schoolLan = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);

                                $randAddLat = mt_rand(10, 100) / 1000000;
                                $randAddLan = mt_rand(10, 100) / 1000000;
                                $schoolLat = $schoolLat + $randAddLat;
                                $schoolLan = $schoolLan + $randAddLan;
                            } else {
                                $schoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
                                $schoolLan = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);
                            }

                            array_push($responseAllSchools, array(
                                '1' => $guestSchoolId,
                                '2' => $courseId,
                                '3' => $isPrime,
                                '4' => $address,
                                '5' => $isCoaching,
                                '6' => $schoolTitle,
                                '7' => $schoolLat,
                                '8' => $schoolLan,
                                '9' => $courseImageLink
                            ));
                        }*/
                    }
                }
            }

            if (isset($responseAllSchools)) {
                return $responseAllSchools;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfMapStreamNearestSchools($userLat, $userLan, $streamId)
    {
        try {
            $school = new school();
            $course = new course();

            $isDeleted = 0;
            $queryAllSchools = "SELECT
            *, (
            6371 * acos (
            cos ( radians($userLat) )
            * cos( radians( lat ) )
            * cos( radians( lan ) - radians($userLan) )
            + sin ( radians($userLat) )
            * sin( radians( lat ) )
            )
            ) AS distance
            FROM guest_schools
            HAVING distance < 50 AND is_deleted=$isDeleted
            ORDER BY date_created desc
            LIMIT 0 , 500;";

            $responseAllSchools = array();

            $resultAllSchools = mysqli_query($this->con, $queryAllSchools);
            while ($row = mysqli_fetch_array($resultAllSchools)) {
                $guestSchoolId = $row['guest_school_id'];
                $isDeleted = $row['is_deleted'];
                if ($isDeleted > 0) {
                    /*Do nothing*/
                } else {
                    $isDeleted = 0;
                    $queryListOfStreamSchools = "select stream_schools_id, stream_id from stream_schools where is_deleted = $isDeleted 
                    and guest_school_id = $guestSchoolId order by date_modified desc;";
                    $resultListOfStreamSchools = mysqli_query($this->con, $queryListOfStreamSchools);
                    while ($row = mysqli_fetch_array($resultListOfStreamSchools)) {
                        $schoolStreamId = $row['stream_schools_id'];
                        $currentStreamId = $row['stream_id'];
                        if ($streamId == $currentStreamId) {
                            $queryListOfCoursesOffered = "select course_id from courses_offered_by_schools where is_deleted = $isDeleted 
                            and stream_schools_id = $schoolStreamId order by date_modified desc;";
                            $resultListOfCoursesOffered = mysqli_query($this->con, $queryListOfCoursesOffered);
                            $iterator = 0;
                            while ($row = mysqli_fetch_array($resultListOfCoursesOffered)) {
                                $iterator++;
                                $courseId = $row['course_id'];
                                $isPrime = $school->getIsPrimeFromGuestSchoolId($guestSchoolId);
                                $isCoaching = $school->getIsCoachingFromGuestSchoolId($guestSchoolId);
                                $schoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                                $address = $school->getAddressFromGuestSchoolId($guestSchoolId);
                                $courseImageLink = $course->getCourseImageLinkFromCourseId($courseId);
                                if ($iterator > 1) {
                                    $schoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
                                    $schoolLan = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);
                                    /* Prevents overlap of markers */
                                    $randAddLat = mt_rand(10, 100) / 1000000;
                                    $randAddLan = mt_rand(10, 100) / 1000000;
                                    $schoolLat = $schoolLat + $randAddLat;
                                    $schoolLan = $schoolLan + $randAddLan;
                                } else {
                                    $schoolLat = $school->getSchoolLatFromGuestSchoolId($guestSchoolId);
                                    $schoolLan = $school->getSchoolLanFromGuestSchoolId($guestSchoolId);
                                }

                                array_push($responseAllSchools, array(
                                    '1' => $guestSchoolId,
                                    '2' => $courseId,
                                    '3' => $isPrime,
                                    '4' => $address,
                                    '5' => $isCoaching,
                                    '6' => $schoolTitle,
                                    '7' => $schoolLat,
                                    '8' => $schoolLan,
                                    '9' => $courseImageLink
                                ));
                            }
                        }
                    }
                }
            }

            if (isset($responseAllSchools)) {
                return $responseAllSchools;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualGuestSchool($guestSchoolId)
    {
        try {
            $queryAllSchools = "SELECT guest_school_id, is_prime, is_coaching, title,
            description, abb, has_image, image, address, phone, website, principal,
            vice_principal, created_by_user_prime_id, created_user_account_id,
            created_user_sub_account_type, lat, lat_x1, lat_x2, lat_x3, lat_x4,
            lan, lan_x1, lan_x2, lan_x3, lan_x4, is_deleted, date_created, date_modified
            FROM guest_schools where guest_school_id = $guestSchoolId limit 1;";
            $responseAllSchools = array();
            $stream = new stream();
            $user = new user();

            $resultAllSchools = mysqli_query($this->con, $queryAllSchools);
            while ($row = mysqli_fetch_array($resultAllSchools)) {

                $guestSchoolId = $row['guest_school_id'];
                $isPrime = $row['is_prime'];
                $isCoaching = $row['is_coaching'];
                $schoolTitle = $row['title'];
                $schoolDescription = $row['description'];
                $schoolAbb = $row['abb'];
                $schoolHasImage = $row['has_image'];
                $schoolImageLink = $row['image'];

                $schoolAddress = $row['address'];
                $schoolPhone = $row['phone'];
                $schoolWebsite = $row['website'];

                $principal = $row['principal'];
                $vicePrincipal = $row['vice_principal'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_user_account_id'];
                $createdByUserSubAccountType = $row['created_user_sub_account_type'];

                $schoolLat = $row['lat'];
                $schoolLatX1 = $row['lat_x1'];
                $schoolLatX2 = $row['lat_x2'];
                $schoolLatX3 = $row['lat_x3'];
                $schoolLatX4 = $row['lat_x4'];

                $schoolLan = $row['lan'];
                $schoolLanX1 = $row['lan_x1'];
                $schoolLanX2 = $row['lan_x2'];
                $schoolLanX3 = $row['lan_x3'];
                $schoolLanX4 = $row['lan_x4'];

                $isDeleted = $row['is_deleted'];

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];

                $streamId = $this->getStreamIdFromGuestSchoolId($guestSchoolId);
                $streamName = $stream->getStreamTitleFromStreamId($streamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($streamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($streamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($streamId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $responseAllSchools = array(
                    '1' => $guestSchoolId,
                    '2' => $schoolTitle,
                    '3' => $schoolDescription,
                    '4' => $schoolAbb,
                    '5' => $schoolHasImage,
                    '6' => $schoolImageLink,

                    '7' => $isPrime,
                    '8' => $isCoaching,
                    '9' => $schoolAddress,
                    'a' => $schoolPhone,
                    'b' => $schoolWebsite,
                    'c' => $principal,
                    'd' => $vicePrincipal,

                    'e' => $schoolLat,
                    'f' => $schoolLan,

                    'g' => $schoolLatX1,
                    'h' => $schoolLatX2,
                    'i' => $schoolLatX3,
                    'j' => $schoolLatX4,

                    'k' => $schoolLanX1,
                    'l' => $schoolLanX2,
                    'm' => $schoolLanX3,
                    'n' => $schoolLanX4,

                    'o' => $isDeleted,
                    'p' => $createdByUserName,
                    'q' => $createdByUserHasImage,
                    'r' => $createdByUserImageLink,
                    's' => $createdByUserAbb,
                    't' => $createdByUserSubAccountType,
                    'u' => $dateCreated,
                    'v' => $dateModified,

                    'w' => $streamId,
                    'x' => $streamName,
                    'y' => $streamAbb,
                    'z' => $streamHasImage,
                    'a1' => $streamImageLink
                );
            }

            if (isset($responseAllSchools)) {
                return $responseAllSchools;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualPrimeSchool($schoolId)
    {
        try {
            $stream = new stream();
            $school = new school();
            $subscription = new subscription();
            $main = new main();
            
            $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
            $currentNotificationHandBreak = $subscription->getNotificationHandBreakFromSubscriptionClientId($subscriptionClientId);
            $handlerMainId = $subscription->getHandlerMainIdFromSubscriptionClientId($subscriptionClientId);
            $hasAlumniManagement = $subscription->getHasAlumniManagementFromSubscriptionClientId($subscriptionClientId);

            $handlerName = $main->getMainNameFromMainId($handlerMainId);
            $handlerHasImage = $main->getMainHasImageFromMainId($handlerMainId);
            if ($handlerHasImage > 0) {
                $handlerImageLink = $main->getMainImageLinkFromMainId($handlerMainId);
                $handlerAbb = "";
            } else {
                $handlerImageLink = "";
                $handlerAbb = $main->getMainAbbFromMainId($handlerMainId);
            }

            $handlerPhoneNumber = $main->getMainPhoneNumberFromMainId($handlerMainId);
            $handlerEmail = $main->getMainEmailAddressFromMainId($handlerMainId);
            $handlerJobTitle = $main->getMainJobTitleFromMainId($handlerMainId);

            $hasEmployeePerformanceReviews = $subscription->getHasEmployeePerformanceReviewsFromSubscriptionClientId($subscriptionClientId);
            $employeeReviewShow = $subscription->getEmployeeReviewShowFromSubscriptionId($subscriptionClientId);
            $employeeReviewShowScores = $subscription->getEmployeePerformanceReviewShowScoresFromSubscriptionClientId($subscriptionClientId);
            $employeeReviewInterval = $subscription->getEmployeeReviewIntervalFromSubscriptionClientId($subscriptionClientId);

            $hasSchoolBusService = $subscription->getHasSchoolBusServiceFromSubscriptionClientId($subscriptionClientId);
            $autoConfirmEmployeeLocationAttendance = $subscription->getAutoConfirmEmployeeLocationAttendanceFromSubscriptionClientId($subscriptionClientId);
            $autoConfirmStudentLocationAttendance = $subscription->getAutoConfirmStudentLocationAttendanceFromSubscriptionClientId($subscriptionClientId);

            $referenceContactName = $subscription->getReferenceContactNameFromSubscriptionClientId($subscriptionClientId);
            $referenceContactPhoneNumber = $subscription->getReferenceContactPhoneNumberFromSubscriptionClientId($subscriptionClientId);
            $referenceContactEmail = $subscription->getReferenceContactEmailFromSubscriptionClientId($subscriptionClientId);
            $trackEmployeeLocationDuringWorkingHours = $subscription->getTrackEmployeeLocationDuringWorkingHoursFromSubscriptionClientId($subscriptionClientId);
            $schoolIsActive = $subscription->getIsActiveFromSubscriptionClientId($subscriptionClientId);

            $workingHoursStartTime = $school->getWorkingHoursStartTimeFromPrimeSchoolId($schoolId);
            $workingHoursEndTime = $school->getWorkingHoursEndTimeFromPrimeSchoolId($schoolId);
            $numberOfWorkingHours = $school->getNumberOfWorkingHoursFromPrimeSchoolId($schoolId);

            $responseIndividualPrimeSchool = array();
            $queryIndividualPrimeSchool = "SELECT guest_school_id, school_active, school_doctor_name,
            school_doctor_phone_number, ex_student_proof_title, ex_student_proof_description, has_employee_chat_room, 
            has_ex_student_chat_room, has_teacher_chat_room, has_staff_chat_room
            FROM prime_schools where school_id = $schoolId limit 1;";
            $resultIndividualPrimeSchool = mysqli_query($this->con, $queryIndividualPrimeSchool);
            while ($row = mysqli_fetch_array($resultIndividualPrimeSchool)) {
                $guestSchoolId = $row['guest_school_id'];

                $schoolDoctorName = $row['school_doctor_name'];
                $schoolDoctorPhoneNumber = $row['school_doctor_phone_number'];
                $exStudentProofTitle = $row['ex_student_proof_title'];
                $exStudentProofDescription = $row['ex_student_proof_description'];

                $hasEmployeeChatRoom = $row['has_employee_chat_room'];
                $hasExStudentChatRoom = $row['has_ex_student_chat_room'];
                $hasTeacherChatRoom = $row['has_teacher_chat_room'];
                $hasStaffChatRoom = $row['has_staff_chat_room'];

                $isCoaching = $this->getIsCoachingFromGuestSchoolId($guestSchoolId);
                $schoolTitle = $this->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $schoolDescription = $this->getSchoolDescriptionFromGuestSchoolId($guestSchoolId);
                $schoolAbb = $this->getGuestSchoolAbb($guestSchoolId);
                $schoolHasImage = $this->getGuestSchoolHasImage($guestSchoolId);
                $schoolImageLink = $this->getGuestSchoolImage($guestSchoolId);

                $streamId = $this->getStreamIdFromGuestSchoolId($guestSchoolId);
                $streamName = $stream->getStreamTitleFromStreamId($streamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($streamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($streamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($streamId);

                $address = $school->getAddressFromGuestSchoolId($guestSchoolId);
                $website = $school->getWebsiteLinkFromGuestSchoolId($guestSchoolId);
                $phone = $school->getPhoneFromGuestSchoolId($guestSchoolId);
                $principle = $school->getSchoolPrincipalFromGuestSchoolId($guestSchoolId);
                $vicePrinciple = $school->getSchoolVicePrincipalFromGuestSchoolId($guestSchoolId);

                $responseIndividualPrimeSchool = array(
                    '1' => $schoolId,

                    '2' => $isCoaching,
                    '3' => $schoolTitle,
                    '4' => $schoolDescription,
                    '5' => $schoolAbb,
                    '6' => $schoolHasImage,
                    '7' => $schoolImageLink,

                    '8' => $schoolDoctorName,
                    '9' => $schoolDoctorPhoneNumber,

                    'a' => $exStudentProofTitle,
                    'b' => $exStudentProofDescription,

                    'c' => $currentNotificationHandBreak,
                    'd' => $handlerMainId,
                    'e' => $handlerName,
                    'f' => $handlerHasImage,
                    'g' => $handlerImageLink,
                    'h' => $handlerAbb,

                    'i' => $handlerPhoneNumber,
                    'j' => $handlerEmail,

                    'k' => $hasAlumniManagement,

                    'l' => $employeeReviewShow,
                    'm' => $employeeReviewShowScores,
                    'n' => $employeeReviewInterval,
                    'o' => $hasSchoolBusService,
                    'p' => $autoConfirmEmployeeLocationAttendance,
                    'q' => $autoConfirmStudentLocationAttendance,

                    'r' => $referenceContactName,
                    's' => $referenceContactPhoneNumber,
                    't' => $referenceContactEmail,
                    'u' => $trackEmployeeLocationDuringWorkingHours,

                    'v' => $schoolIsActive,
                    'w' => $hasEmployeeChatRoom,
                    'x' => $hasExStudentChatRoom,
                    'y' => $hasTeacherChatRoom,
                    'z' => $hasStaffChatRoom,

                    'a1' => $address,
                    'a2' => $website,
                    'a3' => $phone,
                    'a4' => $principle,
                    'a5' => $vicePrinciple,

                    'a6' => $streamName,
                    'a7' => $streamAbb,
                    'a8' => $streamHasImage,
                    'a9' => $streamImageLink,

                    'b1' => $handlerJobTitle,
                    'b2' => $workingHoursStartTime,
                    'b3' => $workingHoursEndTime,
                    'b4' => $numberOfWorkingHours,
                    'b5' => $hasEmployeePerformanceReviews
                );
            }

            if (isset($responseIndividualPrimeSchool)) {
                return $responseIndividualPrimeSchool;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createGuestSchoolFounder($guestSchoolId, $name, $title, $description, $founderMessage,
                                             $image, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO guest_founders (guest_school_id, name, title,description,founder_message,
            image,is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("isssssiiisss", $guestSchoolId, $name, $title, $description, $founderMessage, $image,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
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

    public function updateGuestSchoolFounder($isDeleted, $guestFounderId, $name, $title, $description, $founderMessage,
                                             $image, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE guest_founders SET name = ?, title = ?, description = ?,
            founder_message = ?,image = ?,is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? WHERE guest_founders.guest_founder_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sssssiiissi", $name, $title, $description, $founderMessage, $image,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $guestFounderId);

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

    public function listOfAllGuestSchoolFounders($isDeleted)
    {
        try {
            $queryListOfGuestSchoolFounders = "SELECT * 
            FROM guest_founders where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfGuestSchoolFounders = array();
            $user = new user();
            $school = new school();
            $stream = new stream();

            $resultListOfGuestSchoolFounders = mysqli_query($this->con, $queryListOfGuestSchoolFounders);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolFounders)) {

                $guestFounderId = $row['guest_founder_id'];
                $name = $row['name'];
                $title = $row['title'];
                $description = $row['description'];

                $founderMessage = $row['founder_message'];
                $image = $row['image'];

                $guestSchoolId = $row['guest_school_id'];
                $guestSchoolName = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);

                $isDeleted = $row['is_deleted'];

                $streamId = $this->getStreamIdFromGuestSchoolId($guestSchoolId);
                $streamName = $stream->getStreamTitleFromStreamId($streamId);
                $streamAbb = $stream->getStreamAbbFromStreamId($streamId);
                $streamHasImage = $stream->getStreamHasImageFromStreamId($streamId);
                $streamImageLink = $stream->getStreamImageLinkFromStreamId($streamId);

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];


                array_push($responseListOfGuestSchoolFounders, array(
                    'guest_founder_id' => $guestFounderId,
                    'guest_founder_name' => $name,
                    'guest_founder_title' => $title,
                    'guest_founder_description' => $description,

                    'guest_founder_message' => $founderMessage,

                    'guest_school_id' => $guestSchoolId,
                    'guest_school_name' => $guestSchoolName,
                    'guest_school_abb' => $guestSchoolAbb,
                    'guest_school_has_image' => $guestSchoolHasImage,
                    'guest_school_image_link' => $guestSchoolImageLink,

                    'guest_founder_image' => $image,
                    'is_deleted' => $isDeleted,

                    'school_stream_id' => $streamId,
                    'school_stream_name' => $streamName,
                    'school_stream_abb' => $streamAbb,
                    'school_stream_has_image' => $streamHasImage,
                    'school_stream_image_link' => $streamImageLink,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfGuestSchoolFounders)) {
                return $responseListOfGuestSchoolFounders;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolGuestSchoolFounders($guestSchoolId, $isDeleted)
    {
        try {
            $queryListOfGuestSchoolFounders = "SELECT guest_founder_id, name, title, 
            description, founder_message, image FROM guest_founders 
            where guest_school_id = $guestSchoolId and is_deleted = $isDeleted
            ORDER BY date_created DESC;";

            $responseListOfGuestSchoolFounders = array();

            $resultListOfGuestSchoolFounders = mysqli_query($this->con, $queryListOfGuestSchoolFounders);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolFounders)) {
                $guestFounderId = $row['guest_founder_id'];
                $name = $row['name'];
                $title = $row['title'];
                $description = $row['description'];
                $founderMessage = $row['founder_message'];
                $image = $row['image'];
                array_push($responseListOfGuestSchoolFounders, array(
                    '1' => $guestFounderId,
                    '2' => $name,
                    '3' => $title,
                    '4' => $description,
                    '5' => $founderMessage,
                    '6' => $image
                ));
            }

            if (isset($responseListOfGuestSchoolFounders)) {
                return $responseListOfGuestSchoolFounders;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createGuestSchoolPrincipal($guestSchoolId,
                                               $name, $title, $description, $principalMessage, $image,
                                               $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO guest_principals (guest_school_id, name, title,description,principal_message,
            image,is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("isssssiiisss", $guestSchoolId, $name, $title, $description, $principalMessage, $image,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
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

    public function updateGuestSchoolPrincipal($isDeleted, $guestPrincipalId, $name, $title, $description,
                                               $principalMessage, $image, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE guest_principals SET name = ?, title = ?, description = ?,
            principal_message = ?,image = ?,is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? WHERE guest_principals.guest_principal_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sssssiiissi", $name, $title, $description, $principalMessage, $image,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $guestPrincipalId);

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

    public function listOfAllGuestSchoolPrincipals($isDeleted)
    {
        try {
            $queryListOfGuestSchoolPrincipal = "SELECT * FROM guest_principals where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfGuestSchoolPrincipal = array();
            $user = new user();
            $school = new school();

            $resultListOfGuestSchoolPrincipal = mysqli_query($this->con, $queryListOfGuestSchoolPrincipal);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolPrincipal)) {

                $guestPrincipalId = $row['guest_principal_id'];
                $name = $row['name'];
                $title = $row['title'];
                $description = $row['description'];

                $principalMessage = $row['principal_message'];
                $image = $row['image'];

                $guestSchoolId = $row['guest_school_id'];
                $guestSchoolName = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];


                array_push($responseListOfGuestSchoolPrincipal, array(
                    'guest_principal_id' => $guestPrincipalId,
                    'guest_principal_name' => $name,
                    'guest_principal_title' => $title,
                    'guest_principal_description' => $description,

                    'guest_principal_message' => $principalMessage,

                    'guest_school_id' => $guestSchoolId,
                    'guest_school_name' => $guestSchoolName,
                    'guest_school_abb' => $guestSchoolAbb,
                    'guest_school_has_image' => $guestSchoolHasImage,
                    'guest_school_image_link' => $guestSchoolImageLink,

                    'guest_principal_image' => $image,
                    'is_deleted' => $isDeleted,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfGuestSchoolPrincipal)) {
                return $responseListOfGuestSchoolPrincipal;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolGuestSchoolPrincipals($guestSchoolId, $isDeleted)
    {
        try {
            $school = new school();

            $isPublic = 1;
            $isSchoolPrime = $school->getIsPrimeFromGuestSchoolId($guestSchoolId);

            if ($isSchoolPrime > 0) {
                $schoolId = $school->getSchoolIdFromGuestSchoolId($guestSchoolId);

                $queryListOfGuestSchoolPrincipal = "SELECT principal_id, principal_first_name, principal_last_name,
                principal_title, principal_description, principal_message, principal_image_link
                FROM prime_principals where is_deleted = $isDeleted and is_public = $isPublic
                and school_id = $schoolId ORDER BY date_created DESC;";
                $responseListOfGuestSchoolPrincipal = array();
            } else {
                $queryListOfGuestSchoolPrincipal = "SELECT guest_principal_id, name, title, 
                description, principal_message, image
                FROM guest_principals where is_deleted = $isDeleted 
                and guest_school_id = $guestSchoolId ORDER BY date_created DESC;";
                $responseListOfGuestSchoolPrincipal = array();
            }

            $resultListOfGuestSchoolPrincipal = mysqli_query($this->con, $queryListOfGuestSchoolPrincipal);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolPrincipal)) {
                if ($isSchoolPrime > 0) {
                    $principalId = $row['principal_id'];
                    $name = $row['principal_first_name'] . " " . $row['principal_last_name'];
                    $title = $row['principal_title'];
                    $description = $row['principal_description'];
                    $principalMessage = $row['principal_message'];
                    $image = $row['principal_image_link'];
                } else {
                    $principalId = $row['guest_principal_id'];
                    $name = $row['name'];
                    $title = $row['title'];
                    $description = $row['description'];
                    $principalMessage = $row['principal_message'];
                    $image = $row['image'];
                }

                array_push($responseListOfGuestSchoolPrincipal, array(
                    '1' => $principalId,
                    '2' => $name,
                    '3' => $title,
                    '4' => $description,
                    '5' => $principalMessage,
                    '6' => $image
                ));
            }

            if (isset($responseListOfGuestSchoolPrincipal)) {
                return $responseListOfGuestSchoolPrincipal;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createGuestSchoolTeacher($guestSchoolId, $name, $title, $description, $image,
                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO guest_teachers (guest_school_id, name, title,description,
            image,is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("issssiiisss", $guestSchoolId, $name, $title, $description, $image,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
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

    public function updateGuestSchoolTeacher($isDeleted, $guestTeacherId, $name, $title, $description, $image,
                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE guest_teachers SET name = ?, title = ?, description = ?,
            image = ?,is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? WHERE guest_teachers.guest_teacher_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssssiiissi", $name, $title, $description, $image,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $guestTeacherId);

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

    public function listOfAllGuestSchoolTeachers($isDeleted)
    {
        try {
            $queryListOfGuestSchoolTeacher = "SELECT * FROM guest_teachers where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfGuestSchoolTeacher = array();
            $user = new user();
            $school = new school();

            $resultListOfGuestSchoolTeacher = mysqli_query($this->con, $queryListOfGuestSchoolTeacher);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolTeacher)) {

                $guestTeacherId = $row['guest_teacher_id'];
                $name = $row['name'];
                $title = $row['title'];
                $description = $row['description'];

                $image = $row['image'];

                $guestSchoolId = $row['guest_school_id'];
                $guestSchoolName = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];


                array_push($responseListOfGuestSchoolTeacher, array(
                    'guest_teacher_id' => $guestTeacherId,
                    'guest_teacher_name' => $name,
                    'guest_teacher_title' => $title,
                    'guest_teacher_description' => $description,

                    'guest_school_id' => $guestSchoolId,
                    'guest_school_name' => $guestSchoolName,
                    'guest_school_abb' => $guestSchoolAbb,
                    'guest_school_has_image' => $guestSchoolHasImage,
                    'guest_school_image_link' => $guestSchoolImageLink,

                    'guest_teacher_image' => $image,
                    'is_deleted' => $isDeleted,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfGuestSchoolTeacher)) {
                return $responseListOfGuestSchoolTeacher;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolGuestSchoolTeachers($guestSchoolId, $isDeleted)
    {
        try {
            $school = new school();

            $isPublic = 1;
            $isSchoolPrime = $school->getIsPrimeFromGuestSchoolId($guestSchoolId);

            if ($isSchoolPrime > 0) {
                $schoolId = $school->getSchoolIdFromGuestSchoolId($guestSchoolId);
                $queryListOfGuestSchoolTeacher = "SELECT teacher_id, teacher_first_name, teacher_last_name,
                teacher_job_title, teacher_bio, teacher_image_link
                FROM prime_teachers where is_deleted = $isDeleted and is_public = $isPublic 
                and school_id = $schoolId ORDER BY date_created DESC;";
                $responseListOfGuestSchoolTeacher = array();
            } else {
                $queryListOfGuestSchoolTeacher = "SELECT guest_teacher_id, name, title, description, image
                FROM guest_teachers where is_deleted = $isDeleted and guest_school_id = $guestSchoolId
                ORDER BY date_created DESC;";
                $responseListOfGuestSchoolTeacher = array();
            }

            $resultListOfGuestSchoolTeacher = mysqli_query($this->con, $queryListOfGuestSchoolTeacher);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolTeacher)) {
                if ($isSchoolPrime > 0) {
                    $teacherId = $row['teacher_id'];
                    $name = $row['teacher_first_name'] . " " . $row['teacher_last_name'];
                    $title = $row['teacher_job_title'];
                    $description = $row['teacher_bio'];
                    $image = $row['teacher_image_link'];
                } else {
                    $teacherId = $row['guest_teacher_id'];
                    $name = $row['name'];
                    $title = $row['title'];
                    $description = $row['description'];
                    $image = $row['image'];
                }

                array_push($responseListOfGuestSchoolTeacher, array(
                    '1' => $teacherId,
                    '2' => $name,
                    '3' => $title,
                    '4' => $description,
                    '5' => $image
                ));
            }

            if (isset($responseListOfGuestSchoolTeacher)) {
                return $responseListOfGuestSchoolTeacher;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createGuestSchoolStaff($guestSchoolId, $name, $title, $description, $image,
                                           $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO guest_staff (guest_school_id, name, title,description,
            image,is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("issssiiisss", $guestSchoolId, $name, $title, $description, $image,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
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

    public function updateGuestSchoolStaff($isDeleted, $guestStaffId, $name, $title, $description, $image,
                                           $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE guest_staff SET name = ?, title = ?, description = ?,
            image = ?,is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? WHERE guest_staff.guest_staff_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssssiiissi", $name, $title, $description, $image,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $guestStaffId);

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

    public function listOfAllGuestSchoolStaff($isDeleted)
    {
        try {
            $queryListOfGuestSchoolStaff = "SELECT * FROM guest_staff where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfGuestSchoolStaff = array();
            $user = new user();
            $school = new school();

            $resultListOfGuestSchoolStaff = mysqli_query($this->con, $queryListOfGuestSchoolStaff);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolStaff)) {

                $guestStaffId = $row['guest_staff_id'];
                $name = $row['name'];
                $title = $row['title'];
                $description = $row['description'];

                $image = $row['image'];

                $guestSchoolId = $row['guest_school_id'];
                $guestSchoolName = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];


                array_push($responseListOfGuestSchoolStaff, array(
                    'guest_staff_id' => $guestStaffId,
                    'guest_staff_name' => $name,
                    'guest_staff_title' => $title,
                    'guest_staff_description' => $description,

                    'guest_school_id' => $guestSchoolId,
                    'guest_school_name' => $guestSchoolName,
                    'guest_school_abb' => $guestSchoolAbb,
                    'guest_school_has_image' => $guestSchoolHasImage,
                    'guest_school_image_link' => $guestSchoolImageLink,

                    'guest_staff_image' => $image,
                    'is_deleted' => $isDeleted,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfGuestSchoolStaff)) {
                return $responseListOfGuestSchoolStaff;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolGuestSchoolStaff($guestSchoolId, $isDeleted)
    {
        try {
            $school = new school();
            $isPublic = 1;
            $isSchoolPrime = $school->getIsPrimeFromGuestSchoolId($guestSchoolId);

            $responseListOfGuestSchoolStaff = array();

            if ($isSchoolPrime > 0) {
                $schoolId = $school->getSchoolIdFromGuestSchoolId($guestSchoolId);
                $queryListOfGuestSchoolStaff = "SELECT staff_id, staff_first_name, staff_last_name,
                staff_job_title, staff_bio, staff_image_link FROM prime_staff 
                where is_deleted = $isDeleted and school_id = $schoolId and is_public = $isPublic
                ORDER BY date_created DESC;";
            } else {
                $queryListOfGuestSchoolStaff = "SELECT guest_staff_id, name, title, description, image   
                FROM guest_staff where is_deleted = $isDeleted and guest_school_id = $guestSchoolId
                ORDER BY date_created DESC;";
            }

            $resultListOfGuestSchoolStaff = mysqli_query($this->con, $queryListOfGuestSchoolStaff);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolStaff)) {
                if ($isSchoolPrime > 0) {
                    $staffId = $row['staff_id'];
                    $name = $row['staff_first_name'] . " " . $row['staff_last_name'];
                    $title = $row['staff_job_title'];
                    $description = $row['staff_bio'];
                    $image = $row['staff_image_link'];
                } else {
                    $staffId = $row['guest_staff_id'];
                    $name = $row['name'];
                    $title = $row['title'];
                    $description = $row['description'];
                    $image = $row['image'];
                }

                array_push($responseListOfGuestSchoolStaff, array(
                    '1' => $staffId,
                    '2' => $name,
                    '3' => $title,
                    '4' => $description,
                    '5' => $image
                ));
            }

            if (isset($responseListOfGuestSchoolStaff)) {
                return $responseListOfGuestSchoolStaff;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createGuestSchoolAlumni($guestSchoolId, $name, $occupation, $batch, $description, $priority, $isActiveExStudent,
                                            $exStudentId, $image, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO guest_alumni (guest_school_id, name, occupation,batch,image,
            description,priority,is_active_ex_student,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("isssssiiiiisss", $guestSchoolId, $name, $occupation, $batch, $image, $description, $priority,
                $isActiveExStudent, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $guestSchoolAlumniId = mysqli_insert_id($this->con);
                $stmt->close();
                if ($isActiveExStudent > 0) {
                    $stmt = $this->con->prepare("INSERT INTO guest_alumni_ex_student (guest_alumni_id, ex_student_id, date_created,date_modified) VALUES (?,?,?,?);");
                    $dateCreated = getServerTimeComplete();
                    $stmt->bind_param("iiss", $guestSchoolAlumniId, $exStudentId, $dateCreated, $dateCreated); // Doing this way is faster compared to direct post, Prevents SQL injection attacks
                    $stmt->execute();
                    $stmt->close();
                    $this->notifyExStudentOfAluminaFeature($guestSchoolId, $exStudentId);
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

    public function updateGuestSchoolAlumni($isDeleted, $guestAlumniId, $name, $occupation, $batch, $description, $priority, $isActiveExStudent,
                                            $exStudentId, $image, $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE guest_alumni SET name = ?, occupation = ?, batch = ?,
            image = ?,description = ?,priority = ?,is_active_ex_student = ?,
            is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? WHERE guest_alumni.guest_alumni_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sssssiiiiissi", $name, $occupation, $batch, $image, $description, $priority, $isActiveExStudent,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $guestAlumniId);

            if ($stmt->execute()) {
                $stmt->close();
                if ($isActiveExStudent) {
                    $this->setExStudentFromGuestAlumniId($exStudentId, $guestAlumniId);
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

    public function listOfAllGuestSchoolAlumni($isDeleted)
    {
        try {
            $queryListOfGuestSchoolAlumni = "SELECT * FROM guest_alumni where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfGuestSchoolAlumni = array();
            $user = new user();
            $school = new school();

            $resultListOfGuestSchoolAlumni = mysqli_query($this->con, $queryListOfGuestSchoolAlumni);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolAlumni)) {

                $guestAlumniId = $row['guest_alumni_id'];
                $name = $row['name'];
                $occupation = $row['occupation'];
                $batch = $row['batch'];

                $image = $row['image'];
                $description = $row['description'];
                $priority = $row['priority'];
                $isActiveExStudent = $row['is_active_ex_student'];

                $guestSchoolId = $row['guest_school_id'];
                $guestSchoolName = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];


                array_push($responseListOfGuestSchoolAlumni, array(
                    'guest_alumni_id' => $guestAlumniId,
                    'guest_alumni_name' => $name,
                    'guest_alumni_occupation' => $occupation,
                    'guest_alumni_image' => $image,
                    'guest_alumni_batch' => $batch,
                    'guest_alumni_description' => $description,
                    'guest_alumni_priority' => $priority,
                    'is_active_ex_student' => $isActiveExStudent,

                    'guest_school_id' => $guestSchoolId,
                    'guest_school_name' => $guestSchoolName,
                    'guest_school_abb' => $guestSchoolAbb,
                    'guest_school_has_image' => $guestSchoolHasImage,
                    'guest_school_image_link' => $guestSchoolImageLink,

                    'is_deleted' => $isDeleted,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfGuestSchoolAlumni)) {
                return $responseListOfGuestSchoolAlumni;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolGuestSchoolAlumni($guestSchoolId, $isDeleted)
    {
        try {
            $school = new school();

            $queryListOfGuestSchoolAlumni = "SELECT guest_alumni_id, name, occupation,
            batch, image, description, is_active_ex_student
            FROM guest_alumni where is_deleted = $isDeleted and guest_school_id = $guestSchoolId
            ORDER BY priority DESC;";
            $responseListOfGuestSchoolAlumni = array();
            $resultListOfGuestSchoolAlumni = mysqli_query($this->con, $queryListOfGuestSchoolAlumni);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolAlumni)) {
                $guestAlumniId = $row['guest_alumni_id'];
                $name = $row['name'];
                $occupation = $row['occupation'];
                $batch = $row['batch'];
                $image = $row['image'];
                $description = $row['description'];
                $isActiveExStudent = $row['is_active_ex_student'];
                if ($isActiveExStudent > 0) {
                    $guestAlumniId = $school->getExStudentIdFromGuestAlumniId($guestAlumniId);
                }

                array_push($responseListOfGuestSchoolAlumni, array(
                    '1' => $guestAlumniId,
                    '2' => $name,
                    '3' => $occupation,
                    '4' => $image,
                    '5' => $batch,
                    '6' => $description,
                    '7' => $isActiveExStudent
                ));
            }

            if (isset($responseListOfGuestSchoolAlumni)) {
                return $responseListOfGuestSchoolAlumni;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createGuestSchoolContact($guestSchoolId, $name, $description, $contactType,
                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO guest_contacts (guest_school_id, name, type,description,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("isssiiisss", $guestSchoolId, $name, $contactType, $description,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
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

    public function updateGuestSchoolContact($isDeleted, $guestContactId, $name, $description, $contactType,
                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE guest_contacts SET name = ?, description = ?,
            type = ?,is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? WHERE guest_contacts.guest_contact_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sssiiissi", $name, $description, $contactType,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $guestContactId);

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

    public function createGuestSchoolCourse($guestSchoolId, $courseId, $courseCost,
                                            $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $course = new course();
        $streamId = $course->getStreamIdFromCourseId($courseId);
        if ($this->checkGuestSchoolExistsInStreamSchoolFromStreamIdAndGuestSchoolId($guestSchoolId, $streamId)) {
            $streamSchoolId = $this->getStreamSchoolIdFromGuestSchoolId($guestSchoolId, $streamId);
            if ($this->checkCourseIdExistsInCoursesOfferedBySchoolsFromCourseIdAndStreamSchoolId($streamSchoolId, $courseId)) {
                $courseOfferedId = $this->getCourseOfferedIdFromCourseIdAndStreamSchoolId($streamSchoolId, $courseId);
                $isDeleted = 0;
                if ($this->updateGuestSchoolCourse($isDeleted, $courseOfferedId, $courseCost,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    return true;
                } else {
                    return false;
                }
            } else {
                try {
                    $stmt = $this->con->prepare("INSERT INTO courses_offered_by_schools (stream_schools_id, course_cost,
                    is_deleted, created_by_user_prime_id, created_by_user_account_id, 
                    created_by_user_sub_account_type,date_created,date_modified,course_id) VALUES (?,?,?,?,?,?,?,?,?);");
                    $dateCreated = getServerTimeComplete();
                    $isDeleted = 0;
                    $stmt->bind_param("idiiisssi", $streamSchoolId, $courseCost, $isDeleted,
                        $userPrimeId, $userAccountId,
                        $userSubAccountType, $dateCreated, $dateCreated, $courseId);
                    if ($stmt->execute()) {
                        $stmt->close();
                        return true;
                    } else {
                        /*echo "Course id ".$courseId;
                        echo "\n Error: %s.\n".$stmt->error;*/
                        $stmt->close();
                        return false;
                    }
                } catch (Exception $e) {
                    echo 'Caught exception: ', $e->getMessage(), "\n";
                    return "c";
                }
            }
        } else {
            return false;
        }
    }

    public function updateGuestSchoolCourse($isDeleted, $courseOfferedId, $courseCost,
                                            $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE courses_offered_by_schools SET course_cost = ?, is_deleted = ?, 
            created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? WHERE courses_offered_by_schools.courses_offered_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("diiissi", $courseCost, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateModified, $courseOfferedId);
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

    public function createGuestSchoolReview($guestSchoolId, $stars, $title, $description,
                                            $userId, $isPrime, $userPrimeId,
                                            $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO guest_reviews (is_prime, user_id,
                    is_deleted, guest_school_id, title, description,
                    stars,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $stmt->bind_param("iiiississ", $isPrime, $userId,
                $isDeleted, $guestSchoolId, $title, $description,
                $stars, $dateCreated, $dateCreated);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks
            if ($stmt->execute()) {
                $guestReviewId = mysqli_insert_id($this->con);
                if ($isPrime > 0) {
                    $this->createPrimeUserReview($guestReviewId, $guestSchoolId, $userPrimeId,
                        $userAccountId, $userSubAccountType);
                }
                $school = new school();
                if ($school->getIsPrimeFromGuestSchoolId($guestSchoolId) > 0) {
                    $this->notifySchoolAdminsOfNewGuestReview($guestSchoolId, $stars, $title, $description,
                        $userId, $isPrime, $userPrimeId,
                        $userAccountId, $userSubAccountType);
                }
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

    public function createPrimeUserReview($guestReviewId, $guestSchoolId, $userPrimeId,
                                          $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO guest_review_user_prime (guest_review_id, guest_school_id,
                        created_by_user_prime_id, created_by_user_account_id, 
                        created_by_user_sub_account_type) VALUES (?,?,?,?,?);");
            $stmt->bind_param("iiiis", $guestReviewId, $guestSchoolId,
                $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function updateGuestSchoolReview($guestReviewId, $stars, $title, $description,
                                            $userId, $isPrime, $userPrimeId,
                                            $userAccountId, $userSubAccountType)
    {
        try {
            if ($this->checkIfUserExistsInGuestReviewFromUserDetailsAndGuestReviewId($userId, $isPrime, $userPrimeId,
                $userAccountId, $userSubAccountType, $guestReviewId)
            ) {
                $stmt = $this->con->prepare("UPDATE guest_reviews SET stars = ?, title = ?, 
                description = ?,date_modified = ? WHERE guest_reviews.guest_review_id = ?;");
                $dateModified = getServerTimeComplete();
                $stmt->bind_param("isssi", $stars, $title, $description, $dateModified, $guestReviewId);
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

    public function deleteGuestSchoolReview($guestReviewId, $userId, $isPrime, $userPrimeId,
                                            $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
        if (strcasecmp($userAccountType, 'main') == 0) {
            $isDeleted = 1;
            if ($this->setIsDeletedFromGuestReviewId($isDeleted, $guestReviewId)) {
                return true;
            } else {
                return false;
            }
        } else {
            if ($this->checkIfUserExistsInGuestReviewFromUserDetailsAndGuestReviewId($userId, $isPrime, $userPrimeId,
                $userAccountId, $userSubAccountType, $guestReviewId)
            ) {
                $isDeleted = 1;
                if ($this->setIsDeletedFromGuestReviewId($isDeleted, $guestReviewId)) {
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    public function canLeaveGuestSchoolReview($guestSchoolId, $userId, $isPrime,
                                              $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $result = array();
        try {
            if ($this->checkIfUserExistsInGuestReviewFromUserDetailsAndGuestSchoolId($userId, $isPrime, $userPrimeId,
                $userAccountId, $userSubAccountType, $guestSchoolId)
            ) {
                $guestReviewId = $this->getGuestReviewIdFromUserDetailsAndGuestSchoolId($userId, $isPrime, $userPrimeId,
                    $userAccountId, $userSubAccountType, $guestSchoolId);
                $result["1"] = false;
                $result["2"] = $guestReviewId;
                $result["3"] = $this->getTitleFromGuestReviewId($guestReviewId);
                $result["4"] = $this->getDescriptionFromGuestReviewId($guestReviewId);
                $result["5"] = $this->getStarsFromGuestReviewId($guestReviewId);
            } else {
                $result["1"] = true;
            }
            return $result;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllSchoolCoursesAndFees($isDeleted)
    {
        try {
            $queryListOfGuestSchoolCourses = "SELECT courses_offered_id, stream_schools_id,  course_id, course_cost
            FROM courses_offered_by_schools where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfGuestSchoolCourses = array();
            $course = new course();
            $stream = new stream();

            $resultListOfGuestSchoolCourses = mysqli_query($this->con, $queryListOfGuestSchoolCourses);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolCourses)) {
                $coursesOfferedId = $row['courses_offered_id'];
                $streamSchoolsId = $row['stream_schools_id'];
                $courseId = $row['course_id'];
                $streamId = $course->getStreamIdFromCourseId($courseId);
                $guestSchoolId = $stream->getGuestSchoolIdFromStreamSchoolIdAndStreamId($streamSchoolsId, $streamId);
                $courseCost = $row['course_cost'];
                $courseTitle = $course->getCourseTitleFromCourseId($courseId);
                $guestSchoolTitle = $this->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $streamTitle = $stream->getStreamTitleFromStreamId($streamId);

                $courseCost = $courseCost + 0;

                setlocale(LC_MONETARY, 'en_IN');
                $courseCost = money_format('%!i', $courseCost);

                array_push($responseListOfGuestSchoolCourses, array(
                    'courses_offered_id' => $coursesOfferedId,
                    'stream_title' => $streamTitle,
                    'course_title' => $courseTitle,
                    'course_cost' => $courseCost . " ₹",
                    'school_title' => $guestSchoolTitle
                ));
            }

            if (isset($responseListOfGuestSchoolCourses)) {
                return $responseListOfGuestSchoolCourses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSpecificSchoolCoursesAndFees($guestSchoolId, $isDeleted)
    {
        try {
            $school = new school();
            $course = new course();

            $responseCoursesAndFees = array();
            $responseCoursesAndFeesHeader = array();

            $schoolIsPrime = $school->getIsPrimeFromGuestSchoolId($guestSchoolId);
            if ($schoolIsPrime > 0) {
                $isPublic = 1;
                $schoolId = $school->getSchoolIdFromGuestSchoolId($guestSchoolId);

                $queryListOfGuestSchoolStreams = "SELECT stream_schools_id FROM stream_schools where is_deleted = $isDeleted
                AND guest_school_id = $guestSchoolId ORDER BY date_created DESC;";
                $resultListOfGuestSchoolStreams = mysqli_query($this->con, $queryListOfGuestSchoolStreams);
                while ($row = mysqli_fetch_array($resultListOfGuestSchoolStreams)) {
                    $streamSchoolsId = $row['stream_schools_id'];
                    $queryListOfGuestSchoolCourses = "SELECT courses_offered_id, course_id, course_cost, date_modified 
                    FROM courses_offered_by_schools where is_deleted = $isDeleted
                    AND stream_schools_id = $streamSchoolsId ORDER BY date_created DESC;";
                    $resultListOfGuestSchoolCourses = mysqli_query($this->con, $queryListOfGuestSchoolCourses);
                    while ($row = mysqli_fetch_array($resultListOfGuestSchoolCourses)) {
                        $coursesOfferedId = $row['courses_offered_id'];
                        $courseId = $row['course_id'];
                        $courseCost = $row['course_cost'];
                        $dateModified = $row['date_modified'];
                        $lastUpdated = getTimeAgo($dateModified);
                        $courseTitle = $course->getCourseTitleFromCourseId($courseId);

                        $courseCost = $courseCost + 0;

                        setlocale(LC_MONETARY, 'en_IN');
                        $courseCost = money_format('%!i', $courseCost);

                        $courseCost = preg_replace('~\.0+$~','',$courseCost);

                        array_push($responseCoursesAndFeesHeader, array(
                            '1' => $courseTitle,
                            '2' => $courseCost . " ₹",
                            '3' => $lastUpdated,
                            '4' => $schoolIsPrime
                        ));

                        $queryListOfCourseYears = "SELECT course_year_id FROM course_year where course_id = $courseId
                        AND is_deleted = $isDeleted ORDER BY course_year_title ASC ;";
                        $resultListOfCourseYears = mysqli_query($this->con, $queryListOfCourseYears);
                        while ($row = mysqli_fetch_array($resultListOfCourseYears)) {
                            $courseYearId = $row['course_year_id'];
                            $courseYearTitle = $course->getCourseYearTitleFromCourseYearId($courseYearId);
                            $queryListOfGuestSchoolFees = "SELECT prime_school_fee_id FROM prime_school_fees where courses_offered_id = $coursesOfferedId
                            AND school_id = $schoolId AND course_year_id = $courseYearId;";
                            $resultListOfGuestSchoolFees = mysqli_query($this->con, $queryListOfGuestSchoolFees);
                            while ($row = mysqli_fetch_array($resultListOfGuestSchoolFees)) {
                                $primeSchoolFeeId = $row['prime_school_fee_id'];
                                $queryListOfGuestSchoolFeePlans = "SELECT prime_school_fee_plan_id, plan_title, plan_description,
                                has_installments, number_of_installments, number_of_days_between_installments,
                                total_pre_tax_cost, tax_rate, tax_title, tax_cost, total_post_tax, date_modified
                                FROM prime_school_fee_plans where is_deleted = $isDeleted
                                AND school_id = $schoolId AND is_public = $isPublic AND prime_school_fee_id = $primeSchoolFeeId
                                ORDER BY date_created DESC;";
                                $resultListOfGuestSchoolFeePlans = mysqli_query($this->con, $queryListOfGuestSchoolFeePlans);
                                while ($row = mysqli_fetch_array($resultListOfGuestSchoolFeePlans)) {
                                    $primeSchoolFeePlanId = $row['prime_school_fee_plan_id'];
                                    $planTitle = $row['plan_title'];
                                    $planDescription = $row['plan_description'];
                                    $hasInstallments = $row['has_installments'];
                                    $numberOfInstallments = $row['number_of_installments'];
                                    $numberOfDaysBetweenInstallments = $row['number_of_days_between_installments'];
                                    $totalPreTaxCost = $row['total_pre_tax_cost'];
                                    $taxRate = $row['tax_rate'];
                                    $taxTitle = $row['tax_title'];
                                    $taxCost = $row['tax_cost'];
                                    $totalPostTax = $row['total_post_tax'];

                                    $dateModified = $row['date_modified'];
                                    $lastUpdated = getTimeAgo($dateModified);

                                    $totalPreTaxCost = $totalPreTaxCost + 0;
                                    $taxCost = $taxCost + 0;
                                    $totalPostTax = $totalPostTax + 0;

                                    setlocale(LC_MONETARY, 'en_IN');

                                    $totalPreTaxCost = money_format('%!i', $totalPreTaxCost);
                                    $taxCost = money_format('%!i', $taxCost);
                                    $totalPostTax = money_format('%!i', $totalPostTax);

                                    $totalPreTaxCost = preg_replace('~\.0+$~','',$totalPreTaxCost);
                                    $taxCost = preg_replace('~\.0+$~','',$taxCost);
                                    $totalPostTax = preg_replace('~\.0+$~','',$totalPostTax);

                                    array_push($responseCoursesAndFees, array(
                                        '1' => $primeSchoolFeePlanId,
                                        '2' => $courseTitle,
                                        '3' => $totalPostTax . " ₹",
                                        '4' => 1,
                                        '5' => $lastUpdated,

                                        '6' => $planTitle,
                                        '7' => $planDescription,
                                        '8' => $hasInstallments,
                                        '9' => $numberOfInstallments,
                                        'a' => $numberOfDaysBetweenInstallments,
                                        'b' => $totalPreTaxCost . " ₹",
                                        'c' => $taxRate,
                                        'd' => $taxTitle,
                                        'e' => $taxCost . " ₹",
                                        'f' => $courseYearTitle
                                    ));
                                }
                            }
                        }
                    }
                }
            } else {
                $queryListOfGuestSchoolStreams = "SELECT stream_schools_id FROM stream_schools where is_deleted = $isDeleted
                AND guest_school_id = $guestSchoolId ORDER BY date_created DESC;";
                $resultListOfGuestSchoolStreams = mysqli_query($this->con, $queryListOfGuestSchoolStreams);
                while ($row = mysqli_fetch_array($resultListOfGuestSchoolStreams)) {
                    $streamSchoolsId = $row['stream_schools_id'];
                    $queryListOfGuestSchoolCourses = "SELECT courses_offered_id, course_id, course_cost, date_modified 
                    FROM courses_offered_by_schools where is_deleted = $isDeleted
                    AND stream_schools_id = $streamSchoolsId ORDER BY date_created DESC;";
                    $resultListOfGuestSchoolCourses = mysqli_query($this->con, $queryListOfGuestSchoolCourses);
                    while ($row = mysqli_fetch_array($resultListOfGuestSchoolCourses)) {
                        $coursesOfferedId = $row['courses_offered_id'];
                        $courseId = $row['course_id'];
                        $courseCost = $row['course_cost'];
                        $courseCost = $courseCost + 0;
                        $dateModified = $row['date_modified'];
                        $lastUpdated = getTimeAgo($dateModified);
                        $courseTitle = $course->getCourseTitleFromCourseId($courseId);

                        setlocale(LC_MONETARY, 'en_IN');
                        $courseCost = money_format('%!i', $courseCost);

                        $courseCost = preg_replace('~\.0+$~','',$courseCost);

                        array_push($responseCoursesAndFees, array(
                            '1' => $coursesOfferedId,
                            '2' => $courseTitle,
                            '3' => $courseCost . " ₹",
                            '4' => 0,
                            '5' => $lastUpdated
                        ));

                        array_push($responseCoursesAndFeesHeader, array(
                            '1' => $courseTitle,
                            '4' => $schoolIsPrime
                        ));
                    }
                }
            }

            if (isset($responseCoursesAndFees)) {
                $json = array(
                    '1' => $responseCoursesAndFeesHeader,
                    '2' => $responseCoursesAndFees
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

    public function listOfAllGuestSchoolContacts($isDeleted)
    {
        try {
            $queryListOfGuestSchoolContact = "SELECT * FROM guest_contacts where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfGuestSchoolContact = array();
            $user = new user();
            $school = new school();

            $resultListOfGuestSchoolContact = mysqli_query($this->con, $queryListOfGuestSchoolContact);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolContact)) {

                $guestContactId = $row['guest_contact_id'];
                $name = $row['name'];
                $type = $row['type'];
                $description = $row['description'];

                $guestSchoolId = $row['guest_school_id'];
                $guestSchoolName = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];

                array_push($responseListOfGuestSchoolContact, array(
                    'guest_contact_id' => $guestContactId,
                    'guest_contact_name' => $name,
                    'guest_contact_type' => $type,
                    'guest_contact_description' => $description,

                    'guest_school_id' => $guestSchoolId,
                    'guest_school_name' => $guestSchoolName,
                    'guest_school_abb' => $guestSchoolAbb,
                    'guest_school_has_image' => $guestSchoolHasImage,
                    'guest_school_image_link' => $guestSchoolImageLink,

                    'is_deleted' => $isDeleted,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfGuestSchoolContact)) {
                return $responseListOfGuestSchoolContact;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolGuestSchoolContacts($guestSchoolId, $isDeleted)
    {
        try {
            $queryListOfGuestSchoolContact = "SELECT guest_contact_id, name, type, description 
            FROM guest_contacts where is_deleted = $isDeleted and guest_school_id = $guestSchoolId
            ORDER BY date_created DESC;";
            $responseListOfGuestSchoolContact = array();

            $resultListOfGuestSchoolContact = mysqli_query($this->con, $queryListOfGuestSchoolContact);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolContact)) {
                $guestContactId = $row['guest_contact_id'];
                $name = $row['name'];
                $type = $row['type'];
                $description = $row['description'];
                array_push($responseListOfGuestSchoolContact, array(
                    '1' => $guestContactId,
                    '2' => $name,
                    '3' => $type,
                    '4' => $description
                ));
            }

            if (isset($responseListOfGuestSchoolContact)) {
                return $responseListOfGuestSchoolContact;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllGuestSchoolReviews($isDeleted)
    {
        try {
            $queryListOfGuestSchoolReview = "SELECT * FROM guest_reviews where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfGuestSchoolReview = array();
            $user = new user();
            $school = new school();

            $resultListOfGuestSchoolReview = mysqli_query($this->con, $queryListOfGuestSchoolReview);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolReview)) {

                $guestReviewId = $row['guest_review_id'];
                $title = $row['title'];
                $description = $row['description'];
                $stars = $row['stars'];

                $userId = $row['user_id'];
                $isPrime = $row['is_prime'];

                if ($isPrime > 0) {
                    $guestReviewUserPrimeId = $this->getGuestReviewUserPrimeIdFromGuestReviewId($guestReviewId);
                    $reviewUserPrimeId = $this->getCreatedByUserPrimeIdFromGuestReviewUserPrimeId($guestReviewUserPrimeId);
                    $reviewUserAccountId = $this->getCreatedByUserAccountIdFromGuestReviewUserPrimeId($guestReviewUserPrimeId);
                    $reviewUserSubAccountType = $this->getCreatedByUserSubAccountTypeFromGuestReviewUserPrimeId($guestReviewUserPrimeId);

                    $reviewUserName = $user->getOfficialUserName($reviewUserPrimeId, $reviewUserAccountId, $reviewUserSubAccountType);
                    $reviewUserHasImage = $user->getOfficialUserHasPic($reviewUserPrimeId, $reviewUserAccountId, $reviewUserSubAccountType);
                    $reviewUserImageLink = $user->getOfficialUserPic($reviewUserPrimeId, $reviewUserAccountId, $reviewUserSubAccountType);
                    $reviewUserAbb = $user->getOfficialUserAbb($reviewUserPrimeId, $reviewUserAccountId, $reviewUserSubAccountType);
                } else {
                    $reviewUserName = $user->getUserNameFromUserId($userId);
                    $reviewUserAbb = "";
                    $reviewUserHasImage = 1;
                    $reviewUserImageLink = $user->getGoogleProfilePicFromUserId($userId);
                    $reviewUserSubAccountType = "Guest";
                }

                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }

                $userLastSeen = $user->getUserLastSeen($userId);

                $guestSchoolId = $row['guest_school_id'];
                $guestSchoolName = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];

                array_push($responseListOfGuestSchoolReview, array(
                    'guest_review_id' => $guestReviewId,
                    'guest_review_title' => $title,
                    'guest_review_description' => $description,
                    'guest_review_stars' => $stars,

                    'guest_review_user_name' => $reviewUserName,
                    'guest_review_user_has_image' => $reviewUserHasImage,
                    'guest_review_user_image_link' => $reviewUserImageLink,
                    'guest_review_user_abb' => $reviewUserAbb,
                    'guest_review_user_sub_account_type' => $reviewUserSubAccountType,
                    'guest_review_user_is_online' => $userIsOnline,
                    'guest_review_user_last_seen' => $userLastSeen,

                    'guest_school_id' => $guestSchoolId,
                    'guest_school_name' => $guestSchoolName,
                    'guest_school_abb' => $guestSchoolAbb,
                    'guest_school_has_image' => $guestSchoolHasImage,
                    'guest_school_image_link' => $guestSchoolImageLink,

                    'is_deleted' => $isDeleted,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfGuestSchoolReview)) {
                return $responseListOfGuestSchoolReview;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolGuestSchoolReviews($guestSchoolId, $isDeleted, $schoolId, $isPrime,
                                                   $userId, $userPrimeId, $userAccountId,
                                                   $userSubAccountType)
    {
        try {
            $queryListOfGuestSchoolReview = "SELECT guest_review_id, title, description, 
            stars, user_id, is_prime FROM guest_reviews where is_deleted = $isDeleted 
            and guest_school_id = $guestSchoolId ORDER BY date_created DESC;";
            $responseListOfGuestSchoolReview = array();
            $user = new user();
            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

            $resultListOfGuestSchoolReview = mysqli_query($this->con, $queryListOfGuestSchoolReview);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolReview)) {
                $guestReviewId = $row['guest_review_id'];
                $title = $row['title'];
                $description = $row['description'];
                $stars = $row['stars'];

                $reviewUserId = $row['user_id'];
                $reviewUserIsPrime = $row['is_prime'];
                $isCreator = 0;
                $canGoToContacts = 0;

                if ($reviewUserIsPrime > 0) {
                    $guestReviewUserPrimeId = $this->getGuestReviewUserPrimeIdFromGuestReviewId($guestReviewId);
                    $reviewUserPrimeId = $this->getCreatedByUserPrimeIdFromGuestReviewUserPrimeId($guestReviewUserPrimeId);
                    $reviewUserAccountId = $this->getCreatedByUserAccountIdFromGuestReviewUserPrimeId($guestReviewUserPrimeId);
                    $reviewUserSubAccountType = $this->getCreatedByUserSubAccountTypeFromGuestReviewUserPrimeId($guestReviewUserPrimeId);
                    $reviewUserAccountType = $user->getUserAccountTypeFromUserSubAccountType($reviewUserSubAccountType);

                    $reviewUserName = $user->getOfficialUserName($reviewUserPrimeId, $reviewUserAccountId, $reviewUserSubAccountType);
                    $reviewUserHasImage = $user->getOfficialUserHasPic($reviewUserPrimeId, $reviewUserAccountId, $reviewUserSubAccountType);
                    $reviewUserImageLink = $user->getOfficialUserPic($reviewUserPrimeId, $reviewUserAccountId, $reviewUserSubAccountType);
                    $reviewUserAbb = $user->getOfficialUserAbb($reviewUserPrimeId, $reviewUserAccountId, $reviewUserSubAccountType);

                    if ($userPrimeId == $reviewUserPrimeId) {
                        if ($userAccountId == $reviewUserAccountId) {
                            if ($userAccountType == $reviewUserAccountType) {
                                $isCreator = 1;
                            }
                        }
                    }

                    $reviewSchoolId = $user->getSchoolIdFromUserPrimeId($reviewUserPrimeId);

                    if ($reviewSchoolId == $schoolId) {
                        $canGoToContacts = 1;
                    }
                } else {
                    $reviewUserName = $user->getUserNameFromUserId($reviewUserId);
                    $reviewUserAbb = "";
                    $reviewUserHasImage = 1;
                    $reviewUserImageLink = $user->getGoogleProfilePicFromUserId($reviewUserId);
                    $reviewUserSubAccountType = "Guest";

                    if ($reviewUserId == $userId) {
                        if ($reviewUserIsPrime == $isPrime) {
                            $isCreator = 1;
                        }
                    }

                    $reviewUserPrimeId = 0;
                    $reviewUserAccountId = 0;

                }

                $dateCreated = $row['date_created'];
                $dateCreated = getTimeAgo($dateCreated);

                if ($canGoToContacts > 0) {
                    array_push($responseListOfGuestSchoolReview, array(
                        '1' => $guestReviewId,
                        '2' => $title,
                        '3' => $description,
                        '4' => $stars,

                        '5' => $reviewUserName,
                        '6' => $reviewUserHasImage,
                        '7' => $reviewUserImageLink,
                        '8' => $reviewUserAbb,
                        '9' => $reviewUserSubAccountType,
                        'a' => $isCreator,
                        'b' => $canGoToContacts,
                        'c' => $dateCreated,
                        'd' => $reviewUserPrimeId,
                        'e' => $reviewUserAccountId
                    ));
                } else {
                    array_push($responseListOfGuestSchoolReview, array(
                        '1' => $guestReviewId,
                        '2' => $title,
                        '3' => $description,
                        '4' => $stars,

                        '5' => $reviewUserName,
                        '6' => $reviewUserHasImage,
                        '7' => $reviewUserImageLink,
                        '8' => $reviewUserAbb,
                        '9' => $reviewUserSubAccountType,
                        'a' => $isCreator,
                        'b' => $canGoToContacts,
                        'c' => $dateCreated
                    ));
                }
            }

            if (isset($responseListOfGuestSchoolReview)) {
                return $responseListOfGuestSchoolReview;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createGuestSchoolGallery($guestSchoolId, $title, $description, $image,
                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO guest_school_gallery (guest_school_id, title,description,
            image,is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("isssiiisss", $guestSchoolId, $title, $description, $image,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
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

    public function updateGuestSchoolGallery($isDeleted, $guestSchoolGalleryId, $title, $description, $image,
                                             $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE guest_school_gallery SET title = ?, description = ?,
            image = ?,is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? WHERE guest_school_gallery.guest_school_image_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sssiiissi", $title, $description, $image,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $guestSchoolGalleryId);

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

    public function listOfAllGuestSchoolGallery($isDeleted)
    {
        try {
            $queryListOfGuestSchoolGallery = "SELECT * FROM guest_school_gallery where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfGuestSchoolGallery = array();
            $user = new user();
            $school = new school();

            $resultListOfGuestSchoolGallery = mysqli_query($this->con, $queryListOfGuestSchoolGallery);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolGallery)) {

                $guestGalleryId = $row['guest_school_image_id'];
                $title = $row['title'];
                $description = $row['description'];
                $image = $row['image'];

                $guestSchoolId = $row['guest_school_id'];
                $guestSchoolName = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];


                array_push($responseListOfGuestSchoolGallery, array(
                    'guest_gallery_id' => $guestGalleryId,
                    'guest_gallery_title' => $title,
                    'guest_gallery_description' => $description,
                    'guest_gallery_image' => $image,

                    'guest_school_id' => $guestSchoolId,
                    'guest_school_name' => $guestSchoolName,
                    'guest_school_abb' => $guestSchoolAbb,
                    'guest_school_has_image' => $guestSchoolHasImage,
                    'guest_school_image_link' => $guestSchoolImageLink,


                    'is_deleted' => $isDeleted,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfGuestSchoolGallery)) {
                return $responseListOfGuestSchoolGallery;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolGuestSchoolGallery($guestSchoolId, $isDeleted)
    {
        try {
            $queryListOfGuestSchoolGallery = "SELECT guest_school_image_id, title,
            description, image FROM guest_school_gallery where is_deleted = $isDeleted 
            and guest_school_id = $guestSchoolId ORDER BY date_created DESC;";
            $responseListOfGuestSchoolGallery = array();

            $resultListOfGuestSchoolGallery = mysqli_query($this->con, $queryListOfGuestSchoolGallery);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolGallery)) {
                $guestGalleryId = $row['guest_school_image_id'];
                $title = $row['title'];
                $description = $row['description'];
                $image = $row['image'];

                array_push($responseListOfGuestSchoolGallery, array(
                    '1' => $guestGalleryId,
                    '2' => $title,
                    '3' => $description,
                    '4' => $image
                ));
            }

            if (isset($responseListOfGuestSchoolGallery)) {
                return $responseListOfGuestSchoolGallery;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createGuestSchoolHome($guestSchoolId, $title, $description, $image,
                                          $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO guest_home (guest_school_id, title,description,
            image,is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type,date_created,date_modified) VALUES (?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("isssiiisss", $guestSchoolId, $title, $description, $image,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated);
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

    public function updateGuestSchoolHome($isDeleted, $guestHomeId, $title, $description, $image,
                                          $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE guest_home SET title = ?, description = ?,
            image = ?,is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? WHERE guest_home.guest_home_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sssiiissi", $title, $description, $image,
                $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $guestHomeId);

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

    public function listOfAllGuestSchoolHome($isDeleted)
    {
        try {
            $queryListOfGuestSchoolHome = "SELECT * FROM guest_home where is_deleted = $isDeleted
            ORDER BY date_created DESC;";
            $responseListOfGuestSchoolHome = array();
            $user = new user();
            $school = new school();

            $resultListOfGuestSchoolHome = mysqli_query($this->con, $queryListOfGuestSchoolHome);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolHome)) {

                $guestHomeId = $row['guest_home_id'];
                $title = $row['title'];
                $description = $row['description'];
                $image = $row['image'];

                $guestSchoolId = $row['guest_school_id'];
                $guestSchoolName = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
                $guestSchoolAbb = $school->getGuestSchoolAbb($guestSchoolId);
                $guestSchoolHasImage = $school->getGuestSchoolHasImage($guestSchoolId);
                $guestSchoolImageLink = $school->getGuestSchoolImage($guestSchoolId);

                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];


                array_push($responseListOfGuestSchoolHome, array(
                    'guest_home_id' => $guestHomeId,
                    'guest_home_title' => $title,
                    'guest_home_description' => $description,
                    'guest_home_image' => $image,

                    'guest_school_id' => $guestSchoolId,
                    'guest_school_name' => $guestSchoolName,
                    'guest_school_abb' => $guestSchoolAbb,
                    'guest_school_has_image' => $guestSchoolHasImage,
                    'guest_school_image_link' => $guestSchoolImageLink,


                    'is_deleted' => $isDeleted,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfGuestSchoolHome)) {
                return $responseListOfGuestSchoolHome;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolGuestSchoolHome($guestSchoolId, $isDeleted)
    {
        try {
            $queryListOfGuestSchoolHome = "SELECT guest_home_id,title,description,image 
            FROM guest_home where is_deleted = $isDeleted AND guest_school_id = $guestSchoolId
            ORDER BY date_created DESC;";
            $responseListOfGuestSchoolHome = array();
            $resultListOfGuestSchoolHome = mysqli_query($this->con, $queryListOfGuestSchoolHome);
            while ($row = mysqli_fetch_array($resultListOfGuestSchoolHome)) {
                $guestHomeId = $row['guest_home_id'];
                $title = $row['title'];
                $description = $row['description'];
                $image = $row['image'];

                array_push($responseListOfGuestSchoolHome, array(
                    '1' => $guestHomeId,
                    '2' => $title,
                    '3' => $description,
                    '4' => $image
                ));
            }

            if (isset($responseListOfGuestSchoolHome)) {
                return $responseListOfGuestSchoolHome;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkGuestSchoolExistsInStreamSchoolFromStreamIdAndGuestSchoolId($guestSchoolId, $streamId)
    {
        $stmt = $this->con->prepare("SELECT stream_schools_id FROM stream_schools WHERE guest_school_id = ? AND stream_id = ?;");
        $stmt->bind_param("ii", $guestSchoolId, $streamId);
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
    }

    private function getStreamSchoolIdFromGuestSchoolId($guestSchoolId, $streamId)
    {
        try {
            $stmt = $this->con->prepare("SELECT stream_schools_id FROM stream_schools WHERE guest_school_id = ? AND stream_id = ?;");
            $stmt->bind_param("ii", $guestSchoolId, $streamId);
            if ($stmt->execute()) {
                $stmt->bind_result($streamSchoolId);
                $stmt->fetch();
                $stmt->close();
                return $streamSchoolId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNonDeletedStreamSchoolIdFromGuestSchoolId($guestSchoolId, $streamId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT stream_schools_id FROM stream_schools WHERE guest_school_id = ? AND stream_id = ?
            AND is_deleted = ?;");
            $stmt->bind_param("iii", $guestSchoolId, $streamId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->bind_result($streamSchoolId);
                $stmt->fetch();
                $stmt->close();
                return $streamSchoolId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsDeletedFromCourseOfferedId($courseOfferedId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM courses_offered_by_schools WHERE courses_offered_id = ?;");
            $stmt->bind_param("i", $courseOfferedId);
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

    private function getIsDeletedFromStreamSchoolId($streamSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM stream_schools WHERE stream_schools_id = ?;");
            $stmt->bind_param("i", $streamSchoolId);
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

    private function checkCourseIdExistsInCoursesOfferedBySchoolsFromCourseIdAndStreamSchoolId($streamSchoolId, $courseId)
    {
        $stmt = $this->con->prepare("SELECT courses_offered_id FROM courses_offered_by_schools WHERE stream_schools_id = ? AND course_id = ?;");
        $stmt->bind_param("ii", $streamSchoolId, $courseId);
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
    }

    private function getCourseOfferedIdFromCourseIdAndStreamSchoolId($streamSchoolId, $courseId)
    {
        try {
            $stmt = $this->con->prepare("SELECT courses_offered_id FROM courses_offered_by_schools WHERE stream_schools_id = ? AND course_id = ?;");
            $stmt->bind_param("ii", $streamSchoolId, $courseId);
            if ($stmt->execute()) {
                $stmt->bind_result($courseOfferedId);
                $stmt->fetch();
                $stmt->close();
                return $courseOfferedId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStreamIdFromStreamSchoolId($streamSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT stream_id FROM stream_schools WHERE stream_schools_id = ?;");
            $stmt->bind_param("i", $streamSchoolId);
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

    private function setIsDeletedFromStreamSchoolId($isDeleted, $streamSchoolId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE stream_schools SET is_deleted = ?,date_modified = ? WHERE stream_schools.stream_schools_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $streamSchoolId);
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

    private function setStreamIdFromStreamSchoolId($streamId, $streamSchoolId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE stream_schools SET stream_id = ?,date_modified = ? WHERE stream_schools.stream_schools_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $streamId, $dateModified, $streamSchoolId);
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

    public function getIsPrimeFromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_prime FROM guest_schools WHERE guest_school_id = ?;");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($isPrime);
                $stmt->fetch();
                $stmt->close();
                return $isPrime;
            } else {
                $stmt->close();
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function setIsPrimeFromGuestSchoolId($isPrime, $guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE guest_schools SET is_prime = ?,date_modified = ? 
            WHERE guest_schools.guest_school_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isPrime, $dateModified, $guestSchoolId);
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

    private function getIsDeletedFromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM guest_schools WHERE guest_school_id = ?;");
            $stmt->bind_param("i", $guestSchoolId);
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

    private function getDateCreatedFromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT date_created FROM guest_schools WHERE guest_school_id = ?;");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($dateCreated);
                $stmt->fetch();
                $stmt->close();
                return $dateCreated;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfActiveStudentsFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $studentActivateApp = 1;
            $stmt = $this->con->prepare("SELECT student_id FROM prime_students WHERE student_activate_app = ? 
            AND is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("iii", $studentActivateApp, $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfActiveGuardiansFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $guardianActivateApp = 1;
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians WHERE guardian_app_activate = ? 
            AND is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("iii", $guardianActivateApp, $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfGuardians = $stmt->num_rows;
                $stmt->close();
                return $numberOfGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfActiveTeachersFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $teacherActivateApp = 1;
            $stmt = $this->con->prepare("SELECT teacher_id FROM prime_teachers WHERE teacher_activate_app = ? 
            AND is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("iii", $teacherActivateApp, $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTeachers = $stmt->num_rows;
                $stmt->close();
                return $numberOfTeachers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfActiveExStudentsFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $exStudentActivateApp = 1;
            $stmt = $this->con->prepare("SELECT ex_student_id FROM prime_ex_students WHERE ex_student_activate_app = ? 
            AND is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("iii", $exStudentActivateApp, $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfExStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfExStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfActiveStaffFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $staffActivateApp = 1;
            $stmt = $this->con->prepare("SELECT staff_id FROM prime_staff WHERE staff_activate_app = ? 
            AND is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("iii", $staffActivateApp, $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStaff = $stmt->num_rows;
                $stmt->close();
                return $numberOfStaff;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfActivePrincipalsFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $principalActivateApp = 1;
            $stmt = $this->con->prepare("SELECT principal_id FROM prime_principals WHERE principal_activate_app = ? 
            AND is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("iii", $principalActivateApp, $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfPrincipals = $stmt->num_rows;
                $stmt->close();
                return $numberOfPrincipals;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfActiveSchoolAdminsFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $schoolAdminActivateApp = 1;
            $stmt = $this->con->prepare("SELECT school_admin_id FROM prime_school_admin WHERE school_admin_activate_app = ? 
            AND is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("iii", $schoolAdminActivateApp, $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfSchoolAdmins = $stmt->num_rows;
                $stmt->close();
                return $numberOfSchoolAdmins;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfActiveTrusteesFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $trusteeActivateApp = 1;
            $stmt = $this->con->prepare("SELECT trustee_id FROM prime_trustee WHERE trustee_app_activate = ? 
            AND is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("iii", $trusteeActivateApp, $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTrustees = $stmt->num_rows;
                $stmt->close();
                return $numberOfTrustees;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfStudentsFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT student_id FROM prime_students WHERE is_deleted = ? 
            AND school_id = ?;");
            $stmt->bind_param("ii", $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfGuardiansFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians WHERE is_deleted = ? 
            AND school_id = ?;");
            $stmt->bind_param("ii", $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfGuardians = $stmt->num_rows;
                $stmt->close();
                return $numberOfGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfTeachersFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT teacher_id FROM prime_teachers WHERE is_deleted = ? 
            AND school_id = ?;");
            $stmt->bind_param("ii", $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTeachers = $stmt->num_rows;
                $stmt->close();
                return $numberOfTeachers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfExStudentsFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT ex_student_id FROM prime_ex_students WHERE is_deleted = ? 
            AND school_id = ?;");
            $stmt->bind_param("ii", $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfExStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfExStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfStaffFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT staff_id FROM prime_staff WHERE is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("ii", $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStaff = $stmt->num_rows;
                $stmt->close();
                return $numberOfStaff;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfPrincipalsFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT principal_id FROM prime_principals WHERE is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("ii", $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfPrincipals = $stmt->num_rows;
                $stmt->close();
                return $numberOfPrincipals;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSchoolAdminsFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_admin_id FROM prime_school_admin WHERE is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("iii", $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfSchoolAdmins = $stmt->num_rows;
                $stmt->close();
                return $numberOfSchoolAdmins;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfTrusteesFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT trustee_id FROM prime_trustee WHERE is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("ii", $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTrustees = $stmt->num_rows;
                $stmt->close();
                return $numberOfTrustees;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSmsActiveStudentsFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $studentReceiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT student_id FROM prime_students WHERE student_receive_sms_notification = ? AND is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("iii", $studentReceiveSmsNotification, $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSmsActiveGuardiansFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $guardianReceiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians WHERE guardian_receive_sms_notification = ? AND is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("iii", $guardianReceiveSmsNotification, $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfGuardians = $stmt->num_rows;
                $stmt->close();
                return $numberOfGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSmsActiveTeachersFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $teacherReceiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT teacher_id FROM prime_teachers WHERE teacher_receive_sms_notification = ? AND is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("iii", $teacherReceiveSmsNotification, $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTeachers = $stmt->num_rows;
                $stmt->close();
                return $numberOfTeachers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSmsActiveExStudentsFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $exStudentReceiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT ex_student_id FROM prime_ex_students WHERE ex_student_receive_sms_notification = ? AND is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("iii", $exStudentReceiveSmsNotification, $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfExStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfExStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSmsActiveStaffFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $staffReceiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT staff_id FROM prime_staff WHERE staff_receive_sms_notification = ? AND is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("iii", $staffReceiveSmsNotification, $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStaff = $stmt->num_rows;
                $stmt->close();
                return $numberOfStaff;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSmsActivePrincipalsFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $principalReceiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT principal_id FROM prime_principals WHERE principal_receive_sms_notification = ? AND is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("iii", $principalReceiveSmsNotification, $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfPrincipals = $stmt->num_rows;
                $stmt->close();
                return $numberOfPrincipals;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSmsActiveSchoolAdminsFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $schoolAdminReceiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT school_admin_id FROM prime_school_admin WHERE school_admin_receive_sms_notification = ? AND is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("iii", $schoolAdminReceiveSmsNotification, $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfSchoolAdmins = $stmt->num_rows;
                $stmt->close();
                return $numberOfSchoolAdmins;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSmsActiveTrusteesFromSchoolId($schoolId)
    {
        try {
            $isDeleted = 0;
            $trusteeReceiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT trustee_id FROM prime_trustee WHERE trustee_receive_sms_notification = ? AND is_deleted = ? AND school_id = ?;");
            $stmt->bind_param("iii", $trusteeReceiveSmsNotification, $isDeleted, $schoolId);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTrustees = $stmt->num_rows;
                $stmt->close();
                return $numberOfTrustees;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getGuestReviewUserPrimeIdFromGuestReviewId($guestReviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guest_review_user_prime_id FROM guest_review_user_prime WHERE guest_review_id = ?;");
            $stmt->bind_param("i", $guestReviewId);
            if ($stmt->execute()) {
                $stmt->bind_result($guestReviewUserPrimeId);
                $stmt->fetch();
                $stmt->close();
                return $guestReviewUserPrimeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getCreatedByUserPrimeIdFromGuestReviewUserPrimeId($guestReviewUserPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_prime_id FROM guest_review_user_prime WHERE guest_review_user_prime_id = ?;");
            $stmt->bind_param("i", $guestReviewUserPrimeId);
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

    private function getCreatedByUserAccountIdFromGuestReviewUserPrimeId($guestReviewUserPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_account_id FROM guest_review_user_prime WHERE guest_review_user_prime_id = ?;");
            $stmt->bind_param("i", $guestReviewUserPrimeId);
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

    private function getCreatedByUserSubAccountTypeFromGuestReviewUserPrimeId($guestReviewUserPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT created_by_user_sub_account_type FROM guest_review_user_prime WHERE guest_review_user_prime_id = ?;");
            $stmt->bind_param("i", $guestReviewUserPrimeId);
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

    public function getNumberOfActiveStudents()
    {
        try {
            $isDeleted = 0;
            $studentActivateApp = 1;
            $stmt = $this->con->prepare("SELECT student_id FROM prime_students WHERE student_activate_app = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $studentActivateApp, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfActiveGuardians()
    {
        try {
            $isDeleted = 0;
            $guardianActivateApp = 1;
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians WHERE guardian_app_activate = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $guardianActivateApp, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfGuardians = $stmt->num_rows;
                $stmt->close();
                return $numberOfGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfActiveTeachers()
    {
        try {
            $isDeleted = 0;
            $teacherActivateApp = 1;
            $stmt = $this->con->prepare("SELECT teacher_id FROM prime_teachers WHERE teacher_activate_app = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $teacherActivateApp, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTeachers = $stmt->num_rows;
                $stmt->close();
                return $numberOfTeachers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfActiveExStudents()
    {
        try {
            $isDeleted = 0;
            $exStudentActivateApp = 1;
            $stmt = $this->con->prepare("SELECT ex_student_id FROM prime_ex_students WHERE ex_student_activate_app = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $exStudentActivateApp, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfExStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfExStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfActiveStaff()
    {
        try {
            $isDeleted = 0;
            $staffActivateApp = 1;
            $stmt = $this->con->prepare("SELECT staff_id FROM prime_staff WHERE staff_activate_app = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $staffActivateApp, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStaff = $stmt->num_rows;
                $stmt->close();
                return $numberOfStaff;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfActivePrincipals()
    {
        try {
            $isDeleted = 0;
            $principalActivateApp = 1;
            $stmt = $this->con->prepare("SELECT principal_id FROM prime_principals WHERE principal_activate_app = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $principalActivateApp, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfPrincipals = $stmt->num_rows;
                $stmt->close();
                return $numberOfPrincipals;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfActiveSchoolAdmins()
    {
        try {
            $isDeleted = 0;
            $schoolAdminActivateApp = 1;
            $stmt = $this->con->prepare("SELECT school_admin_id FROM prime_school_admin WHERE school_admin_activate_app = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $schoolAdminActivateApp, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfSchoolAdmins = $stmt->num_rows;
                $stmt->close();
                return $numberOfSchoolAdmins;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfActiveTrustees()
    {
        try {
            $isDeleted = 0;
            $trusteeActivateApp = 1;
            $stmt = $this->con->prepare("SELECT trustee_id FROM prime_trustee WHERE trustee_app_activate = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $trusteeActivateApp, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTrustees = $stmt->num_rows;
                $stmt->close();
                return $numberOfTrustees;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfStudents()
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT student_id FROM prime_students WHERE is_deleted = ?;");
            $stmt->bind_param("i", $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfGuardians()
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians WHERE is_deleted = ?;");
            $stmt->bind_param("i", $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfGuardians = $stmt->num_rows;
                $stmt->close();
                return $numberOfGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfTeachers()
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT teacher_id FROM prime_teachers WHERE is_deleted = ?;");
            $stmt->bind_param("i", $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTeachers = $stmt->num_rows;
                $stmt->close();
                return $numberOfTeachers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfExStudents()
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT ex_student_id FROM prime_ex_students WHERE is_deleted = ?;");
            $stmt->bind_param("i", $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfExStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfExStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfStaff()
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT staff_id FROM prime_staff WHERE is_deleted = ?;");
            $stmt->bind_param("i", $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStaff = $stmt->num_rows;
                $stmt->close();
                return $numberOfStaff;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfPrincipals()
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT principal_id FROM prime_principals WHERE is_deleted = ?;");
            $stmt->bind_param("i", $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfPrincipals = $stmt->num_rows;
                $stmt->close();
                return $numberOfPrincipals;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSchoolAdmins()
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_admin_id FROM prime_school_admin WHERE is_deleted = ?;");
            $stmt->bind_param("i", $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfSchoolAdmins = $stmt->num_rows;
                $stmt->close();
                return $numberOfSchoolAdmins;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfTrustees()
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT trustee_id FROM prime_trustee WHERE is_deleted = ?;");
            $stmt->bind_param("i", $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTrustees = $stmt->num_rows;
                $stmt->close();
                return $numberOfTrustees;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSmsActiveStudents()
    {
        try {
            $isDeleted = 0;
            $studentReceiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT student_id FROM prime_students WHERE student_receive_sms_notification = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $studentReceiveSmsNotification, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSmsActiveGuardians()
    {
        try {
            $isDeleted = 0;
            $guardianReceiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT guardian_id FROM prime_guardians WHERE guardian_receive_sms_notification = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $guardianReceiveSmsNotification, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfGuardians = $stmt->num_rows;
                $stmt->close();
                return $numberOfGuardians;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSmsActiveTeachers()
    {
        try {
            $isDeleted = 0;
            $teacherReceiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT teacher_id FROM prime_teachers WHERE teacher_receive_sms_notification = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $teacherReceiveSmsNotification, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTeachers = $stmt->num_rows;
                $stmt->close();
                return $numberOfTeachers;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSmsActiveExStudents()
    {
        try {
            $isDeleted = 0;
            $exStudentReceiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT ex_student_id FROM prime_ex_students WHERE ex_student_receive_sms_notification = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $exStudentReceiveSmsNotification, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfExStudents = $stmt->num_rows;
                $stmt->close();
                return $numberOfExStudents;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSmsActiveStaff()
    {
        try {
            $isDeleted = 0;
            $staffReceiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT staff_id FROM prime_staff WHERE staff_receive_sms_notification = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $staffReceiveSmsNotification, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfStaff = $stmt->num_rows;
                $stmt->close();
                return $numberOfStaff;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSmsActivePrincipals()
    {
        try {
            $isDeleted = 0;
            $principalReceiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT principal_id FROM prime_principals WHERE principal_receive_sms_notification = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $principalReceiveSmsNotification, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfPrincipals = $stmt->num_rows;
                $stmt->close();
                return $numberOfPrincipals;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSmsActiveSchoolAdmins()
    {
        try {
            $isDeleted = 0;
            $schoolAdminReceiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT school_admin_id FROM prime_school_admin WHERE school_admin_receive_sms_notification = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $schoolAdminReceiveSmsNotification, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfSchoolAdmins = $stmt->num_rows;
                $stmt->close();
                return $numberOfSchoolAdmins;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfSmsActiveTrustees()
    {
        try {
            $isDeleted = 0;
            $trusteeReceiveSmsNotification = 1;
            $stmt = $this->con->prepare("SELECT trustee_id FROM prime_trustee WHERE trustee_receive_sms_notification = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $trusteeReceiveSmsNotification, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfTrustees = $stmt->num_rows;
                $stmt->close();
                return $numberOfTrustees;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setExStudentFromGuestAlumniId($exStudentId, $guestAlumniId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE guest_alumni_ex_student SET ex_student_id = ?,date_modified = ? 
            WHERE guest_alumni_ex_student.guest_alumni_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $exStudentId, $dateModified, $guestAlumniId);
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

    public function getWorkingHoursStartTimeFromPrimeSchoolId($primeSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT working_hours_start_time FROM prime_schools WHERE school_id = ?;");
            $stmt->bind_param("i", $primeSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($workingHoursStartTime);
                $stmt->fetch();
                $stmt->close();
                return $workingHoursStartTime;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getWorkingHoursEndTimeFromPrimeSchoolId($primeSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT working_hours_end_time FROM prime_schools WHERE school_id = ?;");
            $stmt->bind_param("i", $primeSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($workingHoursEndTime);
                $stmt->fetch();
                $stmt->close();
                return $workingHoursEndTime;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getNumberOfWorkingHoursFromPrimeSchoolId($primeSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT number_of_working_hours FROM prime_schools WHERE school_id = ?;");
            $stmt->bind_param("i", $primeSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($numberOfWorkingHours);
                $stmt->fetch();
                $stmt->close();
                return $numberOfWorkingHours;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function setIsDeletedFromPrimeSchoolId($isDeleted, $schoolId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_schools SET is_deleted = ?,date_modified = ? 
            WHERE prime_schools.school_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $schoolId);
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

    public function getHasChatFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_chat FROM subscription_clients WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $hasChat = $stmt->get_result()->fetch_object()->has_chat;
                $stmt->close();
                return $hasChat;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasContactsFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_contacts FROM subscription_clients WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $hasContacts = $stmt->get_result()->fetch_object()->has_contacts;
                $stmt->close();
                return $hasContacts;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasNewsFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_news FROM subscription_clients WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $hasNews = $stmt->get_result()->fetch_object()->has_news;
                $stmt->close();
                return $hasNews;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasSchoolBusServiceFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_school_bus_service FROM subscription_clients WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $hasSchoolBusService = $stmt->get_result()->fetch_object()->has_school_bus_service;
                $stmt->close();
                return $hasSchoolBusService;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasEmployeeChatRoomFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_employee_chat_room FROM prime_schools WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasEmployeeChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $hasEmployeeChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasExStudentChatRoomFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_ex_student_chat_room FROM prime_schools WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasExStudentChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $hasExStudentChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasTeacherChatRoomFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_teacher_chat_room FROM prime_schools WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasTeacherChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $hasTeacherChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasStaffChatRoomFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_staff_chat_room FROM prime_schools WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($hasStaffChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $hasStaffChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getEmployeeChatRoomFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT employee_chat_room FROM prime_schools WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($employeeChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $employeeChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getExStudentChatRoomFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_chat_room FROM prime_schools WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $exStudentChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getTeacherChatRoomFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT teacher_chat_room FROM prime_schools WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($teacherChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $teacherChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getStaffChatRoomFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT staff_chat_room FROM prime_schools WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($staffChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $staffChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExStudentProofTitleFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_proof_title FROM prime_schools WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentProofTitle);
                $stmt->fetch();
                $stmt->close();
                return $exStudentProofTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExStudentProofDescriptionFromSchoolId($schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_proof_description FROM prime_schools WHERE school_id = ?;");
            $stmt->bind_param("i", $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentProofDescription);
                $stmt->fetch();
                $stmt->close();
                return $exStudentProofDescription;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLatX1FromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lat_x1 FROM guest_schools WHERE guest_school_id = ?;");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($latX1);
                $stmt->fetch();
                $stmt->close();
                return $latX1;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLatX2FromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lat_x2 FROM guest_schools WHERE guest_school_id = ?;");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($latX2);
                $stmt->fetch();
                $stmt->close();
                return $latX2;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLatX3FromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lat_x3 FROM guest_schools WHERE guest_school_id = ?;");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($latX3);
                $stmt->fetch();
                $stmt->close();
                return $latX3;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLatX4FromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lat_x4 FROM guest_schools WHERE guest_school_id = ?;");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($latX4);
                $stmt->fetch();
                $stmt->close();
                return $latX4;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLanX1FromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lan_x1 FROM guest_schools WHERE guest_school_id = ?;");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($latX1);
                $stmt->fetch();
                $stmt->close();
                return $latX1;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLanX2FromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lan_x2 FROM guest_schools WHERE guest_school_id = ?;");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($latX2);
                $stmt->fetch();
                $stmt->close();
                return $latX2;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLanX3FromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lan_x3 FROM guest_schools WHERE guest_school_id = ?;");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($latX3);
                $stmt->fetch();
                $stmt->close();
                return $latX3;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLanX4FromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT lan_x4 FROM guest_schools WHERE guest_school_id = ?;");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($latX4);
                $stmt->fetch();
                $stmt->close();
                return $latX4;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }


    private function setIsDeletedFromGuestReviewId($isDeleted, $guestReviewId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE guest_reviews SET is_deleted = ?,date_modified = ? WHERE guest_reviews.guest_review_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $guestReviewId);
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

    private function checkIfUserExistsInGuestReviewFromUserDetailsAndGuestReviewId($userId, $isPrime, $userPrimeId,
                                                                                   $userAccountId, $userSubAccountType, $guestReviewId)
    {
        if ($isPrime > 0) {
            if ($this->checkIfPrimeUserExistsInGuestReviewFromUserDetailsAndGuestReviewId($userPrimeId, $userAccountId,
                $userSubAccountType, $guestReviewId)
            ) {
                return true;
            } else {
                return false;
            }
        } else {
            $stmt = $this->con->prepare("SELECT guest_review_id FROM guest_reviews WHERE user_id = ? AND guest_review_id = ?;");
            $stmt->bind_param("ii", $userId, $guestReviewId);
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
        }
    }

    private function checkIfPrimeUserExistsInGuestReviewFromUserDetailsAndGuestReviewId($userPrimeId, $userAccountId,
                                                                                        $userSubAccountType, $guestReviewId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guest_review_id FROM guest_review_user_prime WHERE created_by_user_prime_id = ? 
            AND created_by_user_account_id = ? AND created_by_user_sub_account_type = ? AND guest_review_id = ?;");
            $stmt->bind_param("iisi", $userPrimeId, $userAccountId, $userSubAccountType, $guestReviewId);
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

    private function checkIfUserExistsInGuestReviewFromUserDetailsAndGuestSchoolId($userId, $isPrime, $userPrimeId,
                                                                                   $userAccountId, $userSubAccountType, $guestSchoolId)
    {
        if ($isPrime > 0) {
            if ($this->checkIfPrimeUserExistsInGuestReviewFromUserDetailsAndGuestSchoolId($userPrimeId, $userAccountId,
                $userSubAccountType, $guestSchoolId)
            ) {
                return true;
            } else {
                return false;
            }
        } else {
            $stmt = $this->con->prepare("SELECT guest_review_id FROM guest_reviews WHERE user_id = ? AND guest_school_id = ?;");
            $stmt->bind_param("ii", $userId, $guestSchoolId);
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
        }
    }

    private function checkIfPrimeUserExistsInGuestReviewFromUserDetailsAndGuestSchoolId($userPrimeId, $userAccountId,
                                                                                        $userSubAccountType, $guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guest_review_id FROM guest_review_user_prime WHERE created_by_user_prime_id = ? 
            AND created_by_user_account_id = ? AND created_by_user_sub_account_type = ? AND guest_school_id = ?;");
            $stmt->bind_param("iisi", $userPrimeId, $userAccountId, $userSubAccountType, $guestSchoolId);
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

    private function getPrimeUserGuestReviewIdFromUserDetailsAndGuestSchoolId($userPrimeId, $userAccountId,
                                                                              $userSubAccountType, $guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT guest_review_id FROM guest_review_user_prime WHERE created_by_user_prime_id = ? 
            AND created_by_user_account_id = ? AND created_by_user_sub_account_type = ? AND guest_school_id = ?;");
            $stmt->bind_param("iisi", $userPrimeId, $userAccountId, $userSubAccountType, $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($guestReviewId);
                $stmt->fetch();
                $stmt->close();
                return $guestReviewId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getGuestReviewIdFromUserDetailsAndGuestSchoolId($userId, $isPrime, $userPrimeId, $userAccountId, $userSubAccountType, $guestSchoolId)
    {
        if ($isPrime > 0) {
            $guestReviewId = $this->getPrimeUserGuestReviewIdFromUserDetailsAndGuestSchoolId($userPrimeId, $userAccountId,
                $userSubAccountType, $guestSchoolId);
            return $guestReviewId;
        } else {
            $stmt = $this->con->prepare("SELECT guest_review_id FROM guest_reviews WHERE user_id = ? AND guest_school_id = ?;");
            $stmt->bind_param("ii", $userId, $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($guestReviewId);
                $stmt->fetch();
                $stmt->close();
                return $guestReviewId;
            } else {
                $stmt->close();
                return false;
            }
        }
    }

    private function notifyExStudentOfAluminaFeature($guestSchoolId, $exStudentId)
    {
        $exStudent = new exStudent();
        $school = new school();
        $user = new user();
        $typeId = "alumina_feature";

        $exStudentUserPrimeId = $exStudent->getUserPrimeIdFromExStudentId($exStudentId);
        $exStudentUserSubAccountType = $exStudent->getUserSubAccountTypeFromExStudentId($exStudentId);
        $exStudentUserId = $user->getUserIdFromPrimeId($exStudentUserPrimeId);


        $schoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
        $schoolId = $school->getSchoolIdFromGuestSchoolId($guestSchoolId);

        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $contentTitle = "Congratulations! Your school " . $schoolTitle . " has featured you in their alumina section - Alumina feature";
        $contentText = "You can check out your entry in the alumina tab of your school in the app";

        $userIsPrime = true;

        $messageHasImage = 0;
        $messageImageLink = "";

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $exStudentUserId,
            $userIsPrime, $exStudentUserPrimeId, $exStudentId,
            $exStudentUserSubAccountType);
    }

    private function notifySchoolAdminsOfNewGuestReview($guestSchoolId, $stars, $title, $description,
                                                        $userId, $isPrime, $userPrimeId,
                                                        $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $school = new school();
        $typeId = "new_school_review";

        $schoolTitle = $school->getGuestSchoolTitleFromGuestSchoolId($guestSchoolId);
        $schoolId = $school->getSchoolIdFromGuestSchoolId($guestSchoolId);

        if ($isPrime > 0) {
            $hasImage = $user->getOfficialUserHasPic($userPrimeId, $userAccountId, $userSubAccountType);
            $userName = $user->getOfficialUserName($userPrimeId, $userAccountId, $userSubAccountType);
            $imageLink = $user->getOfficialUserPic($userPrimeId, $userAccountId, $userSubAccountType);
        } else {
            $hasImage = 1;
            $userName = $user->getUserNameFromUserId($userId);
            $imageLink = $user->getGoogleProfilePicFromUserId($userId);
        }

        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

        $contentTitle = $title . " - New school review";
        $contentText = $userName . " has left a review. Review user type - " . strtolower($userAccountType) . ". Stars - " . $stars . "/5 . Description - " . $description;

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $imageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }
        $isDeleted = 0;
        $queryListOfSchoolEnquiryMain = "select prime_id, school_admin_id, user_sub_account_type 
        from prime_school_admin where is_deleted = $isDeleted order by date_created;";
        $resultListOfSchoolEnquiryMain = mysqli_query($this->con, $queryListOfSchoolEnquiryMain);
        while ($row = mysqli_fetch_array($resultListOfSchoolEnquiryMain)) {
            $schoolAdminUserPrimeId = $row['prime_id'];
            $schoolAdminUserAccountId = $row['school_admin_id'];
            $schoolAdminUserSubAccountType = $row['user_sub_account_type'];
            $schoolAdminUserUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);
            $userIsPrime = true;

            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $schoolAdminUserUserId,
                $userIsPrime, $schoolAdminUserPrimeId, $schoolAdminUserAccountId,
                $schoolAdminUserSubAccountType);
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
        $largeIconAbb = "Sc";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "casual";
        $lines = array();
        $groupTag = "school";

        if ($messageHasImage > 0) {
            $notificationType = 1; // image
            $imageLink = $messageImageLink;
        } else {
            $notificationType = 0; // normal
            $imageLink = "";
        }

        $bigText = ""; // 0 normal .. 1 image .. 2 big text .. 3 InboxStyle

        /* Send notification here */
        $notification->sendNotification($typeId, $sendSms, $smsText, $schoolId, $schoolTitle, $userIsPrime,
            $userId, $userPrimeId, $userAccountId, $userSubAccountType,
            $notificationType, $contentTitle, $contentText, $launchActivity, $badgeNumber, $bigText,
            $activityTag, $imageLink, $largeIconAbb, $hasLargeIcon, $largeIconLink, $lines,
            $notificationChannelId, $groupTag, $isDismissible, $dateExpiry);
    }


    public function bulkUploadGuestSchoolList($csvFile, $userPrimeId, $userAccountId, $userSubAccountType, $schoolId)
    {
        //skip first line
        fgetcsv($csvFile);
        $response = array();
        $iteratorSuccess = 0;
        $iteratorFailed = 0;

        $iteratorCreateSuccess = 0;
        $iteratorCreateFailed = 0;

        $iteratorUpdateSuccess = 0;
        $iteratorUpdateFailed = 0;

        //parse data from csv file line by line
        while (($line = fgetcsv($csvFile)) !== FALSE) {
            /*Arrange variables*/
            $guestSchoolId = $line[0];
            $streamId = $line[1];
            $isCoaching = $line[2];
            $schoolIsPrime = $line[3];

            $title = $line[4];
            $description = $line[5];
            $abb = $line[6];
            $hasImage = $line[7];
            $imageLink = $line[8];

            $address = $line[9];
            $phone = $line[10];
            $website = $line[11];

            $lat = $line[12];
            $lan = $line[13];

            $latX1 = $line[14];
            $latX2 = $line[15];
            $latX3 = $line[16];
            $latX4 = $line[17];

            $lanX1 = $line[18];
            $lanX2 = $line[19];
            $lanX3 = $line[20];
            $lanX4 = $line[21];

            $principle = $line[22];
            $vicePrinciple = $line[23];

            $isDeleted = $line[24];


            if ($guestSchoolId == 0) {
                /*Create*/
                if ($this->createGuestSchool($title, $description, $abb, $address, $phone, $website, $lat, $lan,
                    $latX1, $latX2, $latX3, $latX4, $lanX1, $lanX2, $lanX3, $lanX4,
                    $hasImage, $imageLink, $isCoaching, $schoolIsPrime, $streamId, $principle, $vicePrinciple,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    $iteratorSuccess++;
                    $iteratorCreateSuccess++;
                } else {
                    $iteratorFailed++;
                    $iteratorCreateFailed++;
                }
            } else {
                /*Update*/
                if ($this->updateGuestSchool($isDeleted, $guestSchoolId, $title, $description, $abb, $address, $phone,
                    $website, $lat, $lan, $latX1, $latX2, $latX3, $latX4, $lanX1, $lanX2, $lanX3,
                    $lanX4, $hasImage, $imageLink, $isCoaching, $schoolIsPrime, $streamId, $principle, $vicePrinciple,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    $iteratorSuccess++;
                    $iteratorUpdateSuccess++;
                } else {
                    $iteratorFailed++;
                    $iteratorUpdateFailed++;
                }
            }
        }

        $response['result'] = true;
        $response['success'] = $iteratorSuccess;
        $response['failed'] = $iteratorFailed;
        $response['create_success'] = $iteratorCreateSuccess;
        $response['create_failed'] = $iteratorCreateFailed;
        $response['update_success'] = $iteratorUpdateSuccess;
        $response['update_failed'] = $iteratorUpdateFailed;
        return $response;
    }

    private function getPhoneFromGuestSchoolId($guestSchoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT phone FROM guest_schools WHERE guest_school_id = ?;");
            $stmt->bind_param("i", $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($phone);
                $stmt->fetch();
                $stmt->close();
                return $phone;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function updateGuestSchoolDetails($guestSchoolId, $address, $website,
                                              $phone, $principle, $vicePrinciple,
                                              $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $stmt = $this->con->prepare("UPDATE guest_schools SET address = ?, website = ?,phone = ?,
            principal = ?,vice_principal = ?,created_by_user_prime_id = ?, created_user_account_id = ?, 
            created_user_sub_account_type = ?,date_modified = ? WHERE guest_schools.guest_school_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sssssiissi", $address, $website, $phone,
                $principle, $vicePrinciple, $userPrimeId, $userAccountId, $userSubAccountType,
                $dateModified, $guestSchoolId);
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            }else{
                $stmt->close();
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function resetNewGoogleSchools()
    {
        try {
            $school = new school();
            $subscription = new subscription();
            $isDeleted = 0;
            $isNew = 1;
            $queryListOfGoogleSchools = "SELECT google_school_id
            FROM google_school where is_deleted = $isDeleted and is_new = $isNew
            ORDER BY date_created DESC;";
            $resultListOfGoogleSchools = mysqli_query($this->con, $queryListOfGoogleSchools);
            while ($row = mysqli_fetch_array($resultListOfGoogleSchools)) {
                $googleSchoolId = $row['google_school_id'];
                $school->setIsNewFromGoogleSchoolId(0,$googleSchoolId);
            }

            $subscription->setSearchPending(0);
            return false;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkForPotentialClients()
    {
        try {
            $todayDate = getTodayDate();
            $todayDate = new DateTime($todayDate);
            $todayDate = $todayDate->format('N');
            if ($todayDate == 7) {
                $school = new school();
                $school->scanForPotentialClients();
            }

            return true;
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function scanForPotentialClients()
    {
        try {
            /*Limited to 60 searches by google*/
            $school = new school();
            $subscription = new subscription();
            $general = new general();
            $key = getenv('AYA_GOOGLE_MAPS_API_KEY') ?: '';
            $apiCallCount = 0;

            $searchPending = $subscription->getSearchPending();
            if($searchPending > 0){
                $nextPageToken = $subscription->getNextToken();
                if (!strcasecmp($nextPageToken, 'na') == 0) {
                    $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?pagetoken='.$nextPageToken.'&key='.$key;
                    $response = $general->getResponseFromLink($url);
                    $response = json_decode($response);

                    $status = $response->status;
                    $nextPageToken = $response->next_page_token;
                    $results = $response->results;

                    if (strcasecmp($status, 'OK') == 0) {
                        if ($nextPageToken == null || strcasecmp($nextPageToken, '') == 0) {
                            $subscription->setSearchPending(0);
                            if($school->addOrUpdateGoogleSchool($results,$apiCallCount)){
                                return true;
                            }else{
                                return false;
                            }
                        }else{
                            $school->addOrUpdateGoogleSchool($results,$apiCallCount);
                            $school->performNextPageTokenClientSearch($nextPageToken,$apiCallCount);
                        }
                    }else{
                        if($subscription->setSearchPending(0)){
                            return true;
                        }else{
                            return false;
                        }
                    }
                }else{
                    if($subscription->setSearchPending(0)){
                        return true;
                    }else{
                        return false;
                    }
                }
            }else{
                for ($x = 0; $x <= 34; $x++) {
                    if($x == 0){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&rankby=distance&key='.$key;
                    }else if($x == 1){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=classes&rankby=distance&key='.$key;
                    }else if($x == 2){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=coaching&rankby=distance&key='.$key;
                    }else if($x == 3){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=academy&rankby=distance&key='.$key;
                    }else if($x == 4){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=tutor&rankby=distance&key='.$key;
                    }else if($x == 5){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&radius=25000&key='.$key;
                    }else if($x == 6){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=classes&radius=25000&key='.$key;
                    }else if($x == 7){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=coaching&radius=25000&key='.$key;
                    }else if($x == 8){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=academy&radius=25000&key='.$key;
                    }else if($x == 9){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=tuition&radius=25000&key='.$key;
                    }else if($x == 10){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=tutor&radius=25000&key='.$key;
                    }else if($x == 11){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&radius=15000&key='.$key;
                    }else if($x == 12){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=classes&radius=15000&key='.$key;
                    }else if($x == 13){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=coaching&radius=15000&key='.$key;
                    }else if($x == 14){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=academy&radius=15000&key='.$key;
                    }else if($x == 15){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=tuition&radius=15000&key='.$key;
                    }else if($x == 16){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=tutor&radius=15000&key='.$key;
                    }else if($x == 17){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&radius=20000&key='.$key;
                    }else if($x == 18){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=classes&radius=20000&key='.$key;
                    }else if($x == 19){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=coaching&radius=20000&key='.$key;
                    }else if($x == 20){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=academy&radius=20000&key='.$key;
                    }else if($x == 21){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=tuition&radius=20000&key='.$key;
                    }else if($x == 22){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=tutor&radius=20000&key='.$key;
                    }else if($x == 23){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&radius=10000&key='.$key;
                    }else if($x == 24){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=classes&radius=10000&key='.$key;
                    }else if($x == 25){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=coaching&radius=10000&key='.$key;
                    }else if($x == 26){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=academy&radius=10000&key='.$key;
                    }else if($x == 27){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=tuition&radius=10000&key='.$key;
                    }else if($x == 28){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=tutor&radius=10000&key='.$key;
                    }else if($x == 29){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&radius=30000&key='.$key;
                    }else if($x == 30){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=classes&radius=30000&key='.$key;
                    }else if($x == 31){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=coaching&radius=30000&key='.$key;
                    }else if($x == 32){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=academy&radius=30000&key='.$key;
                    }else if($x == 33){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=tuition&radius=30000&key='.$key;
                    }else if($x == 34){
                        $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?location=19.390489,72.825514&type=school&keyword=tutor&radius=30000&key='.$key;
                    }

                    //echo "\nLink is ".$x." url is - ".$url;

                    if($x > 0){
                        $apiCallCount = $apiCallCount + 1;
                    }

                    $response = $general->getResponseFromLink($url);
                    $response = json_decode($response);

                    $status = $response->status;
                    $nextPageToken = $response->next_page_token;
                    $results = $response->results;

                    if (strcasecmp($status, 'OK') == 0) {
                        if($nextPageToken == null || strcasecmp($nextPageToken, '') == 0){
                            $goToNextPage = false;
                        }else{
                            $goToNextPage = true;
                        }

                        $school->addOrUpdateGoogleSchool($results,$apiCallCount);

                        if($goToNextPage){
                            $school->performNextPageTokenClientSearch($nextPageToken,$apiCallCount);
                        }
                    }else{
                        echo 'Status not okay';
                    }
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsNewFromGoogleSchoolId($int, $googleSchoolId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE google_school SET is_new = ?,date_modified = ? 
            WHERE google_school.google_school_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $int, $dateModified, $googleSchoolId);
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

    private function addOrUpdateGoogleSchool($results,$apiCallCount)
    {
        try {
            $general = new general();
            $school = new school();
            $user = new user();

            $key = getenv('AYA_GOOGLE_MAPS_API_KEY') ?: '';
            $iterator = 0;

            foreach($results as $schoolResult) {
                if($apiCallCount < 1000){
                    $placeId = $schoolResult->place_id;
                    $name = $schoolResult->name;
                    $rating = $schoolResult->rating;
                    $userRatingsTotal = $schoolResult->user_ratings_total;
                    $vicinity = $schoolResult->vicinity;

                    $photos = $schoolResult->photos;
                    $photoReference = $photos[0]->photo_reference;

                    $geometry = $schoolResult->geometry;
                    $location = $geometry->location;
                    $lat = $location->lat;
                    $lng = $location->lng;

                    if ($photoReference == null || strcasecmp($photoReference, '') == 0) {
                        $photoUrl = "";
                    }else{
                        $photoUrl = "https://maps.googleapis.com/maps/api/place/photo?maxwidth=400&photoreference=".$photoReference."&key=".$key;
                        $photoUrl = $general->getRedirected($photoUrl);
                    }

                    if($school->checkIfPlaceIdExistsInGoogleSchools($placeId)){
                        $school->updateGoogleSchool($placeId,$name,$rating,$userRatingsTotal,
                            $vicinity,$lat,$lng,$photoUrl);
                    }else{
                        if($school->addGoogleSchool($placeId,$name,$rating,$userRatingsTotal,
                            $vicinity,$lat,$lng,$photoUrl)){
                            $iterator++;
                        }
                    }
                    $apiCallCount++;
                }
            }

            if($iterator > 0){
                $user->notifyMainUserOfPotentialClients($iterator);
                return true;
            }else{
                return true;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfPlaceIdExistsInGoogleSchools($placeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT google_school_id FROM google_school 
            WHERE place_id = ?;");
            $stmt->bind_param("s", $placeId);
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
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function checkIfGuestSchoolExistsNonDeletedInPrimeSchool($guestSchoolId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_id FROM prime_schools 
            WHERE guest_school_id = ? and is_deleted = ?;");
            $stmt->bind_param("ii", $guestSchoolId, $isDeleted);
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
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function updateGoogleSchool($placeId, $name, $rating, $userRatingsTotal,
                                        $vicinity, $lat, $lng, $photoUrl)
    {
        try {
            $stmt = $this->con->prepare("UPDATE google_school SET name = ?, rating = ?, total_ratings = ?,
            address = ?,lat = ?,lng = ?, image_link = ?,date_modified = ? WHERE google_school.place_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sdisddsss", $name, $rating, $userRatingsTotal, $vicinity, $lat,
                $lng, $photoUrl, $dateModified, $placeId);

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

    private function addGoogleSchool($placeId, $name, $rating, $userRatingsTotal,
                                     $vicinity, $lat, $lng, $photoUrl)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO google_school (is_added, place_id, lat,lng,
            name,address, rating, total_ratings, image_link, is_deleted, is_new, visited, 
            date_created, date_modified) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isAdded = 0;
            $isNew = 1;
            $visited = 0;

            $stmt->bind_param("isddssdisiiiss", $isAdded, $placeId, $lat, $lng, $name, $vicinity,
                $rating, $userRatingsTotal, $photoUrl, $isDeleted, $isNew, $visited, $dateCreated, $dateCreated);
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

    private function performNextPageTokenClientSearch($nextPageToken,$apiCallCount)
    {
        try{
            $school = new school();
            $subscription = new subscription();
            $general = new general();
            $key = getenv('AYA_GOOGLE_MAPS_API_KEY') ?: '';

            $url = 'https://maps.googleapis.com/maps/api/place/nearbysearch/json?pagetoken='.$nextPageToken.'&key='.$key;
            if($apiCallCount < 1000){
                $response = $general->getResponseFromLink($url);
                $response = json_decode($response);

                $status = $response->status;
                $nextPageToken = $response->next_page_token;
                $results = $response->results;
                $apiCallCount++;

                if (strcasecmp($status, 'OK') == 0) {
                    if ($nextPageToken == null || strcasecmp($nextPageToken, '') == 0) {
                        $subscription->setSearchPending(0);
                        if($school->addOrUpdateGoogleSchool($results,$apiCallCount)){
                            return true;
                        }else{
                            return false;
                        }
                    }else{
                        $school->addOrUpdateGoogleSchool($results,$apiCallCount);
                        $school->performNextPageTokenClientSearch($nextPageToken,$apiCallCount);
                    }
                }else{
                    if($subscription->setSearchPending(0)){
                        return true;
                    }else{
                        return false;
                    }
                }
            }else{
                if($subscription->setNextPageToken($nextPageToken)){
                    if($subscription->setSearchPending(1)){
                        return true;
                    }else{
                        return false;
                    }
                }else{
                    return false;
                }
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

