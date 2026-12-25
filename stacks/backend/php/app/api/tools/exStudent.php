<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class exStudent
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
        require_once 'contacts.php';
        require_once 'user.php';
        require_once 'school.php';
        require_once 'chat.php';
        require_once 'general.php';
        require_once 'notifications.php';
        require_once 'subscription.php';
        require_once 'settings.php';
        require_once 'classes.php';
        require_once 'student.php';
        require_once 'division.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function getExStudentClassIdFromExStudentId($exStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_class_id FROM prime_ex_students WHERE ex_student_id = ?;");
            $stmt->bind_param("i", $exStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentClassId);
                $stmt->fetch();
                $stmt->close();
                return $exStudentClassId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExStudentDivisionIdFromExStudentId($exStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_division_id FROM prime_ex_students WHERE ex_student_id = ?;");
            $stmt->bind_param("i", $exStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentDivisionId);
                $stmt->fetch();
                $stmt->close();
                return $exStudentDivisionId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExStudentClassNameFromExStudentClassId($exStudentClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_name FROM ex_student_class WHERE ex_student_class_id = ?;");
            $stmt->bind_param("i", $exStudentClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($className);
                $stmt->fetch();
                $stmt->close();
                return $className;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExStudentClassAbbFromExStudentClassId($exStudentClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_abb FROM ex_student_class WHERE ex_student_class_id = ?;");
            $stmt->bind_param("i", $exStudentClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($classAbb);
                $stmt->fetch();
                $stmt->close();
                return $classAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExStudentClassHasImageFromExStudentClassId($exStudentClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_has_image FROM ex_student_class WHERE ex_student_class_id = ?;");
            $stmt->bind_param("i", $exStudentClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($classHasImage);
                $stmt->fetch();
                $stmt->close();
                return $classHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExStudentClassImageLinkFromExStudentClassId($exStudentClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT class_image_link FROM ex_student_class WHERE ex_student_class_id = ?;");
            $stmt->bind_param("i", $exStudentClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($classImageLink);
                $stmt->fetch();
                $stmt->close();
                return $classImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExStudentDivisionNameFromExStudentDivisionId($exStudentDivisionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT division_name FROM ex_student_division WHERE ex_student_division_id = ?;");
            $stmt->bind_param("i", $exStudentDivisionId);
            if ($stmt->execute()) {
                $stmt->bind_result($divisionName);
                $stmt->fetch();
                $stmt->close();
                return $divisionName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExStudentDivisionAbbFromExStudentDivisionId($exStudentDivisionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT division_abb FROM ex_student_division WHERE ex_student_division_id = ?;");
            $stmt->bind_param("i", $exStudentDivisionId);
            if ($stmt->execute()) {
                $stmt->bind_result($divisionAbb);
                $stmt->fetch();
                $stmt->close();
                return $divisionAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExStudentDivisionHasImageFromExStudentDivisionId($exStudentDivisionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT division_has_image FROM ex_student_division WHERE ex_student_division_id = ?;");
            $stmt->bind_param("i", $exStudentDivisionId);
            if ($stmt->execute()) {
                $stmt->bind_result($divisionHasImage);
                $stmt->fetch();
                $stmt->close();
                return $divisionHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExStudentDivisionImageLinkFromExStudentDivisionId($exStudentDivisionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT division_image_link FROM ex_student_division WHERE ex_student_division_id = ?;");
            $stmt->bind_param("i", $exStudentDivisionId);
            if ($stmt->execute()) {
                $stmt->bind_result($divisionImageLink);
                $stmt->fetch();
                $stmt->close();
                return $divisionImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExStudentProfile($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_id, user_sub_account_type, ex_student_class_id,ex_student_division_id,school_id,
            ex_student_first_name,ex_student_middle_name,ex_student_last_name,ex_student_abb,ex_student_has_image,ex_student_image_link,
            ex_student_phone_number,ex_student_email_address,ex_student_receive_sms_notification
            ,contacts_set FROM prime_ex_students WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentId, $userSubAccountType, $exStudentClassId, $exStudentDivisionId, $schoolId,
                    $exStudentFirstName, $exStudentMiddleName, $exStudentLastName, $exStudentAbb, $exStudentHasImage,
                    $exStudentImageLink, $exStudentPhoneNumber, $exStudentEmailAddress, $exStudentReceiveSmsNotification,
                    $contactsSet);
                $stmt->fetch();
                $stmt->close();
                $user = array();
                $user["user_prime_id"] = (int) $userPrimeId;
                $user["ex_student_id"] = (int) $exStudentId;
                $user["user_sub_account_type"] = (string) $userSubAccountType;
                $user["school_id"] = (int) $schoolId;
                $user["ex_student_class_id"] = (int) $exStudentClassId;
                $user["ex_student_class_name"] = (string) $this->getExStudentClassNameFromExStudentClassId($exStudentClassId);
                $user["ex_student_division_id"] = (int) $exStudentDivisionId;
                $user["ex_student_division_name"] = (string) $this->getExStudentDivisionNameFromExStudentDivisionId($exStudentDivisionId);
                $user["ex_student_first_name"] = (string) $exStudentFirstName;
                $user["ex_student_middle_name"] = (string) $exStudentMiddleName;
                $user["ex_student_last_name"] = (string) $exStudentLastName;
                $user["ex_student_abb"] = (string) $exStudentAbb;
                $user["ex_student_has_image"] = (int) $exStudentHasImage;
                $user["ex_student_image_link"] = (string) $exStudentImageLink;
                $user["ex_student_phone_number"] = (string) $exStudentPhoneNumber;
                $user["ex_student_email_address"] = (string) $exStudentEmailAddress;
                $user["ex_student_receive_sms_notification"] = (int) $exStudentReceiveSmsNotification;

                $user["contacts_set"] = (int) $contactsSet;

                $initial = new contacts();
                $initial->makeExStudentContacts($exStudentId, $userPrimeId, $userSubAccountType);

                $settings = new settings();
                $settings->initializeExStudentSettings($exStudentId);


                return $user;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExStudentIdFromUserPrimeId($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_id FROM prime_ex_students WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $primeId);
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

    public function getUserSubAccountTypeFromExStudentId($exStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM prime_ex_students WHERE ex_student_id = ?;");
            $stmt->bind_param("i", $exStudentId);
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

    public function getUserPrimeIdFromExStudentId($exStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM prime_ex_students WHERE ex_student_id = ?;");
            $stmt->bind_param("i", $exStudentId);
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

    public function listOfAllExStudents($isDeleted)
    {
        try {
            $user = new user();
            $school = new school();
            $responseListOfPrimeExStudents = array();
            $queryListOfPrimeExStudents = "SELECT ex_student_id, school_id, ex_student_class_id, ex_student_division_id,
            user_prime_id, user_sub_account_type, ex_student_receive_sms_notification, ex_student_activate_app,
            ex_student_first_name, ex_student_middle_name, ex_student_last_name, ex_student_abb, ex_student_has_image, 
            ex_student_image_link FROM prime_ex_students where is_deleted = $isDeleted ORDER BY date_created DESC;";
            $resultListOfPrimeExStudents = mysqli_query($this->con, $queryListOfPrimeExStudents);
            while ($row = mysqli_fetch_array($resultListOfPrimeExStudents)) {
                $exStudentId = $row['ex_student_id'];
                $schoolId = $row['school_id'];
                $exStudentClassId = $row['ex_student_class_id'];
                $exStudentDivisionId = $row['ex_student_division_id'];
                $userPrimeId = $row['user_prime_id'];
                $userSubAccountType = $row['user_sub_account_type'];
                $exStudentReceiveSmsNotification = $row['ex_student_receive_sms_notification'];
                $exStudentActivateApp = $row['ex_student_activate_app'];

                $exStudentFirstName = $row['ex_student_first_name'];
                $exStudentMiddleName = $row['ex_student_middle_name'];
                $exStudentLastName = $row['ex_student_last_name'];
                $exStudentAbb = $row['ex_student_abb'];
                $exStudentHasImage = $row['ex_student_has_image'];
                $exStudentImageLink = $row['ex_student_image_link'];

                $exStudentClassName = $this->getExStudentClassNameFromExStudentClassId($exStudentClassId);
                $exStudentDivisionName = $this->getExStudentDivisionNameFromExStudentDivisionId($exStudentDivisionId);

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }

                $dateCreated = $row['date_created'];
                $dateCreatedTag = getTimeAgo($dateCreated);

                array_push($responseListOfPrimeExStudents, array(
                    '1' => $exStudentId,
                    '2' => $userSubAccountType,
                    '3' => $userIsOnline,
                    '4' => $schoolName,
                    '5' => $exStudentClassName . " " . $exStudentDivisionName,
                    '6' => $exStudentFirstName . " " . $exStudentMiddleName . " " . $exStudentLastName,
                    '7' => $exStudentAbb,
                    '8' => $exStudentHasImage,
                    '9' => $exStudentImageLink,
                    'a' => $exStudentReceiveSmsNotification,
                    'b' => $exStudentActivateApp,
                    'c' => $dateCreatedTag
                ));
            }

            if (isset($responseListOfPrimeExStudents)) {
                return $responseListOfPrimeExStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolExStudents($isDeleted, $selectId)
    {
        try {
            $exStudent = new exStudent();
            $general = new general();

            $responseListOfPrimeExStudents = array();
            $responseListOfPrimeExStudentsHeaders = array();

            /*Header is class name*/
            $queryListOfPrimeExStudentsHeaders = "SELECT DISTINCT ex_student_class_id FROM prime_ex_students where is_deleted = $isDeleted 
                and school_id = $selectId;";
            $resultListOfPrimeExStudentsHeaders = mysqli_query($this->con, $queryListOfPrimeExStudentsHeaders);
            while ($row = mysqli_fetch_array($resultListOfPrimeExStudentsHeaders)) {
                $exSchoolClassId = $row['ex_student_class_id'];
                $exSchoolClassName = $exStudent->getExStudentClassNameFromExStudentClassId($exSchoolClassId);
                array_push($responseListOfPrimeExStudentsHeaders, array(
                    '1' => $exSchoolClassName
                ));
            }

            $queryListOfPrimeExStudents = "SELECT ex_student_id, ex_student_class_id, ex_student_division_id, user_sub_account_type,
            ex_student_abb, ex_student_has_image, ex_student_image_link, ex_student_phone_number
            FROM prime_ex_students where school_id = $selectId and is_deleted = $isDeleted 
            ORDER BY ex_student_first_name ASC;";
            $resultListOfPrimeExStudents = mysqli_query($this->con, $queryListOfPrimeExStudents);
            while ($row = mysqli_fetch_array($resultListOfPrimeExStudents)) {
                $exStudentId = $row['ex_student_id'];
                $exStudentClassId = $row['ex_student_class_id'];
                $exStudentDivisionId = $row['ex_student_division_id'];

                $userSubAccountType = $row['user_sub_account_type'];

                $exStudentAbb = $row['ex_student_abb'];
                $exStudentHasImage = $row['ex_student_has_image'];
                $exStudentImageLink = $row['ex_student_image_link'];
                $exStudentPhoneNumber = $row['ex_student_phone_number'];

                $exStudentName = $exStudent->getExStudentNameFromExStudentId($exStudentId);
                $exStudentClassName = $this->getExStudentClassNameFromExStudentClassId($exStudentClassId);
                $exStudentHeaderType = $exStudentClassName;

                $exStudentDivisionName = $this->getExStudentDivisionNameFromExStudentDivisionId($exStudentDivisionId);
                $exStudentDivisionAbb = $this->getExStudentDivisionAbbFromExStudentDivisionId($exStudentDivisionId);

                array_push($responseListOfPrimeExStudents, array(
                    '1' => $exStudentId,
                    '2' => $exStudentHeaderType,
                    '3' => $exStudentName,
                    '4' => $exStudentHasImage,
                    '5' => $exStudentImageLink,
                    '6' => $exStudentAbb,
                    '7' => $userSubAccountType,
                    '8' => $exStudentPhoneNumber,
                    '9' => $exStudentClassName,
                    'a' => $exStudentDivisionName,
                    'b' => $exStudentDivisionAbb
                ));
            }

            $key = '1';
            $responseListOfPrimeExStudentsHeaders = $general->valSortAsc($responseListOfPrimeExStudentsHeaders, $key);

            if (isset($responseListOfPrimeExStudents) && (isset($responseListOfPrimeExStudentsHeaders))
            ) {
                $json = array('ex_students' => $responseListOfPrimeExStudents,
                    'headers' => $responseListOfPrimeExStudentsHeaders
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

    public function getIndividualExStudent($exStudentId)
    {
        try {
            $queryListOfPrimeExStudents = "select school_id, date_of_birth, user_prime_id, ex_student_receive_sms_notification, ex_student_activate_app
            ,ex_student_first_name, ex_student_middle_name, ex_student_last_name, ex_student_abb, ex_student_has_image, ex_student_image_link,
            ex_student_phone_number, ex_student_email_address, ex_student_class_id, ex_student_division_id, is_featured_alumnia, is_deleted,
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type, date_created, date_modified, skype_id 
            from prime_ex_students where ex_student_id = $exStudentId limit 1;";
            $responseListOfPrimeExStudents = array();
            $user = new user();
            $school = new school();

            $resultListOfPrimeExStudents = mysqli_query($this->con, $queryListOfPrimeExStudents);
            while ($row = mysqli_fetch_array($resultListOfPrimeExStudents)) {
                $schoolId = $row['school_id'];
                $exStudentDateOfBirth = $row['date_of_birth'];

                $userPrimeId = $row['user_prime_id'];
                $exStudentReceiveSmsNotification = $row['ex_student_receive_sms_notification'];
                $exStudentActivateApp = $row['ex_student_activate_app'];

                $exStudentFirstName = $row['ex_student_first_name'];
                $exStudentMiddleName = $row['ex_student_middle_name'];
                $exStudentLastName = $row['ex_student_last_name'];
                $exStudentAbb = $row['ex_student_abb'];
                $exStudentHasImage = $row['ex_student_has_image'];
                $exStudentImageLink = $row['ex_student_image_link'];
                $exStudentPhoneNumber = $row['ex_student_phone_number'];
                $exStudentEmailAddress = $row['ex_student_email_address'];

                $exStudentClassId = $row['ex_student_class_id'];
                $exStudentDivisionId = $row['ex_student_division_id'];

                $isFeaturedAlumnia = $row['is_featured_alumnia'];
                $isDeleted = $row['is_deleted'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];
                $skypeId = $row['skype_id'];

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                $exStudentSex = $user->getPrimeUserSex($userPrimeId);

                $exStudentClassName = $this->getExStudentClassNameFromExStudentClassId($exStudentClassId);
                $exStudentClassAbb = $this->getExStudentClassAbbFromExStudentClassId($exStudentClassId);
                $exStudentClassHasImage = $this->getExStudentClassHasImageFromExStudentClassId($exStudentClassId);
                $exStudentClassImageLink = $this->getExStudentClassImageLinkFromExStudentClassId($exStudentClassId);


                $exStudentDivisionName = $this->getExStudentDivisionNameFromExStudentDivisionId($exStudentDivisionId);
                $exStudentDivisionAbb = $this->getExStudentDivisionAbbFromExStudentDivisionId($exStudentDivisionId);
                $exStudentDivisionHasImage = $this->getExStudentDivisionHasImageFromExStudentDivisionId($exStudentDivisionId);
                $exStudentDivisionImageLink = $this->getExStudentDivisionImageLinkFromExStudentDivisionId($exStudentDivisionId);


                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $responseListOfPrimeExStudents = array(
                    '1' => $exStudentClassId,
                    '2' => $exStudentClassName,
                    '3' => $exStudentClassAbb,
                    '4' => $exStudentClassHasImage,
                    '5' => $exStudentClassImageLink,

                    '6' => $exStudentDivisionId,
                    '7' => $exStudentDivisionName,
                    '8' => $exStudentDivisionAbb,
                    '9' => $exStudentDivisionHasImage,
                    'a' => $exStudentDivisionImageLink,

                    'b' => $schoolId,
                    'c' => $schoolName,
                    'd' => $schoolAbb,
                    'e' => $schoolHasImage,
                    'f' => $schoolImageLink,

                    'g' => $exStudentFirstName,
                    'h' => $exStudentMiddleName,
                    'i' => $exStudentLastName,
                    'j' => $exStudentAbb,
                    'k' => $exStudentHasImage,
                    'l' => $exStudentImageLink,
                    'm' => $exStudentDateOfBirth,
                    'n' => $exStudentSex,
                    'o' => $exStudentPhoneNumber,
                    'p' => $exStudentEmailAddress,

                    'q' => $exStudentReceiveSmsNotification,
                    'r' => $exStudentActivateApp,

                    's' => $isDeleted,

                    't' => $createdByUserName,
                    'u' => $createdByUserHasImage,
                    'v' => $createdByUserImageLink,
                    'w' => $createdByUserAbb,
                    'x' => $createdByUserSubAccountType,
                    'y' => $dateCreated,
                    'z' => $dateModified,

                    'a1' => $isFeaturedAlumnia,
                    'a2' => $skypeId
                );
            }

            if (isset($responseListOfPrimeExStudents)) {
                return $responseListOfPrimeExStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfExStudentApplications($schoolId)
    {
        try {
            $user = new user();
            $exStudent = new exStudent();

            $isDeleted = 0;
            $responseListOfExStudentApplications = array();

            $queryListOfExStudentApplications = "select ex_student_application_id, has_text, has_image,
            text, image_link, user_id, date_created, date_modified, is_approved, is_rejected, ex_student_class_id,
            ex_student_division_id from ex_student_application where school_id = $schoolId
            and is_deleted = $isDeleted ORDER BY date_created DESC;";

            $resultListOfExStudentApplications = mysqli_query($this->con, $queryListOfExStudentApplications);
            while ($row = mysqli_fetch_array($resultListOfExStudentApplications)) {
                $exStudentApplicationId = $row['ex_student_application_id'];
                $hasText = $row['has_text'];
                $hasImage = $row['has_image'];
                $text = $row['text'];
                $imageLink = $row['image_link'];
                $userId = $row['user_id'];
                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];
                $isApproved = $row['is_approved'];
                $isRejected = $row['is_rejected'];

                $exStudentClassId = $row['ex_student_class_id'];
                $exStudentDivisionId = $row['ex_student_division_id'];

                $exStudentClassName = $exStudent->getExStudentClassNameFromExStudentClassId($exStudentClassId);
                $exStudentBatchName = $exStudent->getExStudentDivisionNameFromExStudentDivisionId($exStudentDivisionId);

                $userName = $user->getUserNameFromUserId($userId);
                $userEmail = $user->getEmailIdFromUserId($userId);
                if ($user->getOtpVerifiedFromUserId($userId)) {
                    $userPhoneNumber = $user->getPhoneFromUserId($userId);
                } else {
                    $userPhoneNumber = "";
                }

                $userAbb = "NA";
                $userHasImage = 1;
                $userImageLink = $user->getGoogleProfilePicFromUserId($userId);

                $userIsOnline = $user->getUserOnlineFromUserId($userId);

                if ($isApproved > 0 || $isRejected > 0) {
                    $isReplied = 1;
                } else {
                    $isReplied = 0;
                }

                $dateCreated = getTimeAgo($dateCreated);
                $dateModified = getTimeAgo($dateModified);

                array_push($responseListOfExStudentApplications, array(
                    '1' => $exStudentApplicationId,
                    '2' => $hasText,
                    '3' => $hasImage,
                    '4' => $text,
                    '5' => $imageLink,
                    '6' => $userName,
                    '7' => $userAbb,
                    '8' => $userHasImage,
                    '9' => $userImageLink,
                    'a' => $userEmail,
                    'b' => $userPhoneNumber,
                    'c' => $isApproved,
                    'd' => $isReplied,
                    'e' => $dateModified,
                    'f' => $dateCreated,
                    'g' => $userIsOnline,
                    'h' => $exStudentClassName . " , Batch - " . $exStudentBatchName
                ));
            }

            if (isset($responseListOfExStudentApplications)) {
                return $responseListOfExStudentApplications;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function approveRejectExStudentApplication($exStudentApplicationId, $isApproved, $reasonRejected, $schoolId,
                                                      $userPrimeId, $userAccountId, $userSubAccountType)
    {
        try {
            $exStudent = new exStudent();

            $exStudentClassId = $exStudent->getExStudentClassIdFromExStudentApplicationId($exStudentApplicationId);
            $exStudentDivisionId = $exStudent->getExStudentDivisionIdFromExStudentApplicationId($exStudentApplicationId);

            $exStudentApplicationIsDeleted = $exStudent->getIsDeletedFromExStudentApplicationId($exStudentApplicationId);
            if ($exStudentApplicationIsDeleted > 0) {
                return false;
            } else {
                $currentIsApproved = $exStudent->getIsApprovedFromExStudentApplicationId($exStudentApplicationId);
                if ($currentIsApproved > 0) {
                    return true;
                } else {
                    $currentIsRejected = $exStudent->getIsRejectedFromExStudentApplicationId($exStudentApplicationId);
                    if ($currentIsRejected > 0) {
                        return false;
                    } else {
                        if ($isApproved > 0) {
                            if ($exStudent->setIsApprovedFromExStudentApplicationId($isApproved, $exStudentApplicationId)) {
                                $userId = $exStudent->getUserIdFromFromExStudentApplicationId($exStudentApplicationId);
                                $exStudent->createExStudentByApproval($userId, $schoolId, $exStudentClassId, $exStudentDivisionId,
                                    $userPrimeId, $userAccountId, $userSubAccountType);
                                $exStudent->notifyUserOfExStudentApplicationApproval($schoolId, $userId);
                                return true;
                            } else {
                                return false;
                            }
                        } else {
                            if ($exStudent->setIsApprovedFromExStudentApplicationId($isApproved, $exStudentApplicationId)) {
                                $isRejected = 1;
                                $exStudent->setIsRejectedFromExStudentApplicationId($isRejected, $exStudentApplicationId);
                                $exStudent->setReasonRejectedFromExStudentApplicationId($reasonRejected, $exStudentApplicationId);
                                $userId = $exStudent->getUserIdFromFromExStudentApplicationId($exStudentApplicationId);
                                $exStudent->notifyUserOfExStudentApplicationRejected($schoolId, $userId, $reasonRejected);
                                return true;
                            } else {
                                return false;
                            }
                        }
                    }
                }
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function statusOfExStudentApplication($guestSchoolId, $userId)
    {
        $school = new school();
        $subscription = new subscription();
        $user = new user();

        try {
            $schoolIsPrime = $school->getIsPrimeFromGuestSchoolId($guestSchoolId);
            if ($schoolIsPrime > 0) {
                $schoolId = $school->getSchoolIdFromGuestSchoolId($guestSchoolId);
                $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
                $hasAlumniManagement = $subscription->getHasAlumniManagementFromSubscriptionClientId($subscriptionClientId);

                if ($hasAlumniManagement > 0) {
                    $userIsPrime = $user->getIsPrimeFromUserId($userId);
                    if ($userIsPrime) {
                        /* Check if attached to current school */
                        if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                            $userPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $isExStudent = $user->getIsExStudentFromUserPrimeId($userPrimeId);
                            if ($isExStudent > 0) {
                                return 0; // Don't show fab
                            } else {
                                return 1; // show fab
                            }
                        } else {
                            /* Not attached */
                            if ($this->userExistsExStudentApplicationFromUserId($userId, $schoolId)) {
                                $exStudentApplicationId = $this->getExStudentApplicationIdFromUserId($userId, $schoolId);
                                $isApproved = $this->getIsApprovedFromExStudentApplicationId($exStudentApplicationId);
                                if ($isApproved > 0) {
                                    return 0; // Don't show fab
                                } else {
                                    $isRejected = $this->getIsRejectedFromExStudentApplicationId($exStudentApplicationId);
                                    if ($isRejected > 0) {
                                        return 1; // show fab
                                    } else {
                                        $isDeleted = $this->getIsDeletedFromExStudentApplicationId($exStudentApplicationId);
                                        if ($isDeleted > 0) {
                                            return 0; // Don't show fab - user is banned from applying
                                        } else {
                                            return 2; // Show fab application pending
                                        }
                                    }
                                }
                            } else {
                                return 1; // show fab
                            }
                        }
                    } else {
                        /* Not attached */
                        if ($this->userExistsExStudentApplicationFromUserId($userId, $schoolId)) {
                            $exStudentApplicationId = $this->getExStudentApplicationIdFromUserId($userId, $schoolId);
                            $isApproved = $this->getIsApprovedFromExStudentApplicationId($exStudentApplicationId);
                            if ($isApproved > 0) {
                                return 0; // Don't show fab
                            } else {
                                $isRejected = $this->getIsRejectedFromExStudentApplicationId($exStudentApplicationId);
                                if ($isRejected > 0) {
                                    return 1; // show fab
                                } else {
                                    $isDeleted = $this->getIsDeletedFromExStudentApplicationId($exStudentApplicationId);
                                    if ($isDeleted > 0) {
                                        return 0; // Don't show fab - user is banned from applying
                                    } else {
                                        return 2; // Show fab application pending
                                    }
                                }
                            }
                        } else {
                            return 1; // show fab
                        }
                    }
                } else {
                    return 0;
                }
            } else {
                return 0;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return 0;
        }
    }

    public function createExStudentDivision($schoolId, $exStudentClassId, $exStudentDivisionName, $exStudentDivisionHasImage,
                                            $exStudentDivisionImageLink, $exStudentDivisionAbb, $exStudentDivisionChatRoom,
                                            $userPrimeId, $userAccountId, $userSubAccountType, $hasExStudentDivisionChatRoom,
                                            $isPromoted)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO ex_student_division (school_id, ex_student_class_id, division_name, division_has_image, division_image_link,
            division_abb, ex_student_division_chat_room, is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created, date_modified, has_ex_student_division_chat_room) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");

            $chat = new chat();

            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $stmt->bind_param("iisisssiiisssi", $schoolId, $exStudentClassId, $exStudentDivisionName, $exStudentDivisionHasImage,
                $exStudentDivisionImageLink, $exStudentDivisionAbb, $exStudentDivisionChatRoom, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $hasExStudentDivisionChatRoom);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $exStudentSchoolDivisionId = mysqli_insert_id($this->con);
                $stmt->close();

                if ($isPromoted > 0) {
                    /*Do nothing*/
                } else {
                    if ($hasExStudentDivisionChatRoom > 0) {
                        $chatTitle = "Ex Students of " . $exStudentDivisionName;
                        $chatType = "fixed_ex_student_division";
                        $chatDescription = "";
                        $chatImageLink = $exStudentDivisionImageLink;
                        $addUsers = false;
                        $chat->createFixedSchoolDivisionExStudentsChat($schoolId, $exStudentSchoolDivisionId, $exStudentDivisionChatRoom, $chatTitle,
                            $chatType, $chatDescription, $chatImageLink, $addUsers,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                }

                return $exStudentSchoolDivisionId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function updateExStudentDivision($schoolId, $exStudentDivisionId, $exStudentClassId, $exStudentDivisionName,
                                            $exStudentDivisionHasImage, $exStudentDivisionImageLink, $exStudentDivisionAbb, $isDeleted,
                                            $userPrimeId, $userAccountId, $userSubAccountType, $hasExStudentDivisionChatRoom)
    {
        try {
            $stmt = $this->con->prepare("UPDATE ex_student_division SET ex_student_class_id = ?, division_name = ?, division_has_image = ?,
            division_image_link = ?,division_abb = ?, is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ? , has_ex_student_division_chat_room = ?
            WHERE ex_student_division.ex_student_division_id = ?;");
            $chat = new chat();
            $currentHasExStudentDivisionChatRoom = $this->getHasExStudentChatRoomFromExStudentDivisionId($exStudentDivisionId);
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sissiiissii", $exStudentClassId, $exStudentDivisionName, $exStudentDivisionHasImage, $exStudentDivisionImageLink,
                $exStudentDivisionAbb, $isDeleted, $userPrimeId, $userAccountId,
                $userSubAccountType, $dateModified, $hasExStudentDivisionChatRoom, $exStudentDivisionId);

            if ($stmt->execute()) {
                $stmt->close();

                if ($currentHasExStudentDivisionChatRoom > 0) {
                    if ($hasExStudentDivisionChatRoom > 0) {
                        /* Do nothing */
                    } else {
                        /* Turn off chat */
                        $chatType = "fixed_ex_student_division";
                        if ($chat->checkIfExStudentSchoolDivisionChatExistsFromExStudentSchoolDivisionIdAndChatType($exStudentDivisionId, $chatType)) {
                            $chatId = $chat->getChatIdOfFixedChatFromExStudentSchoolDivisionIdAndChatType($exStudentDivisionId, $chatType);
                            $isDeleted = 1;
                            if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                $chat->notifyChatUsersOfChatDeletedFromChatId($chatId, $schoolId);
                            }
                        }
                    }
                } else {
                    if ($hasExStudentDivisionChatRoom > 0) {
                        $chatType = "fixed_ex_student_division";
                        if ($chat->checkIfExStudentSchoolDivisionChatExistsFromExStudentSchoolDivisionIdAndChatType($exStudentDivisionId, $chatType)) {
                            $chatId = $chat->getChatIdOfFixedChatFromExStudentSchoolDivisionIdAndChatType($exStudentDivisionId, $chatType);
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
                            $chatTitle = "Ex Students of " . $exStudentDivisionName;
                            $chatType = "fixed_ex_student_division";
                            $chatDescription = "";
                            $chatImageLink = $exStudentDivisionImageLink;
                            $addUsers = true;
                            $exStudentDivisionChatRoom = $this->getExStudentDivisionChatRoomFromExStudentSchoolDivisionId($exStudentDivisionId);
                            $chat->createFixedSchoolDivisionExStudentsChat($schoolId, $exStudentDivisionId, $exStudentDivisionChatRoom, $chatTitle,
                                $chatType, $chatDescription, $chatImageLink, $addUsers,
                                $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function listOfAllExStudentDivision($isDeleted)
    {
        try {
            $queryListOfExStudentsDivisions = "SELECT * FROM ex_student_division where is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfExStudentsDivisions = array();
            $resultListOfExStudentsDivisions = mysqli_query($this->con, $queryListOfExStudentsDivisions);
            $school = new school();
            $user = new user();

            while ($row = mysqli_fetch_array($resultListOfExStudentsDivisions)) {
                $schoolId = $row['school_id'];
                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                $exStudentDivisionId = $row['ex_student_division_id'];
                $exStudentDivisionName = $row['division_name'];
                $exStudentDivisionAbb = $row['division_abb'];
                $exStudentDivisionHasImage = $row['division_has_image'];
                $exStudentDivisionImageLink = $row['division_image_link'];

                $numberOfExStudents = $this->getNumberOfNonDeletedExStudentsInDivisionFromDivisionId($exStudentDivisionId);

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];

                array_push($responseListOfExStudentsDivisions, array(
                    'school_id' => $schoolId,
                    'school_name' => $schoolName,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,

                    'number_of_ex_students' => $numberOfExStudents,

                    'ex_student_division_id' => $exStudentDivisionId,
                    'ex_student_division_name' => $exStudentDivisionName,
                    'ex_student_division_abb' => $exStudentDivisionAbb,
                    'ex_student_division_has_image' => $exStudentDivisionHasImage,
                    'ex_student_division_image_link' => $exStudentDivisionImageLink,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfExStudentsDivisions)) {
                return $responseListOfExStudentsDivisions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolExStudentDivision($isDeleted, $schoolId)
    {
        try {
            $exStudent = new exStudent();

            $responseListOfDivisions = array();
            $responseListOfDivisionHeaders = array();

            $queryListOfDivisionHeaders = "SELECT DISTINCT ex_student_class_id FROM ex_student_division 
            where is_deleted = $isDeleted and school_id = $schoolId;";

            $resultListOfDivisionHeaders = mysqli_query($this->con, $queryListOfDivisionHeaders);
            while ($row = mysqli_fetch_array($resultListOfDivisionHeaders)) {
                $schoolClassId = $row['ex_student_class_id'];
                $schoolClassName = $exStudent->getExStudentClassNameFromExStudentClassId($schoolClassId);
                array_push($responseListOfDivisionHeaders, array(
                    '1' => $schoolClassName
                ));
            }

            $queryListOfExStudentsDivisions = "SELECT ex_student_division_id, division_name, division_abb,
            division_has_image, division_image_link, ex_student_class_id, has_ex_student_division_chat_room, 
            ex_student_division_chat_room FROM ex_student_division where school_id = $schoolId 
            and is_deleted = $isDeleted ORDER BY date_created DESC;";

            $resultListOfExStudentsDivisions = mysqli_query($this->con, $queryListOfExStudentsDivisions);
            while ($row = mysqli_fetch_array($resultListOfExStudentsDivisions)) {
                $exStudentDivisionId = $row['ex_student_division_id'];
                $exStudentDivisionName = $row['division_name'];
                $exStudentDivisionAbb = $row['division_abb'];
                $exStudentDivisionHasImage = $row['division_has_image'];
                $exStudentDivisionImageLink = $row['division_image_link'];

                $schoolClassId = $row['ex_student_class_id'];
                $schoolClassName = $exStudent->getExStudentClassNameFromExStudentClassId($schoolClassId);

                $numberOfExStudents = $this->getNumberOfNonDeletedExStudentsInDivisionFromDivisionId($exStudentDivisionId);

                $hasExStudentDivisionChatRoom = $row['has_ex_student_division_chat_room'];
                $exStudentDivisionChatRoom = $row['ex_student_division_chat_room'];

                array_push($responseListOfDivisions, array(
                    '1' => $exStudentDivisionId,
                    '2' => $exStudentDivisionName,
                    '3' => $exStudentDivisionAbb,
                    '4' => $exStudentDivisionHasImage,
                    '5' => $exStudentDivisionImageLink,
                    '6' => $numberOfExStudents,
                    '7' => $schoolClassName,
                    '8' => $hasExStudentDivisionChatRoom,
                    '9' => $exStudentDivisionChatRoom
                ));
            }

            if (isset($responseListOfDivisions) && (isset($responseListOfDivisionHeaders))
            ) {
                $json = array('batches' => $responseListOfDivisions,
                    'headers' => $responseListOfDivisionHeaders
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

    public function listOfExStudentClassExStudentDivision($isDeleted, $exStudentClassId)
    {
        try {
            $queryListOfExStudentsDivisions = "SELECT * FROM ex_student_division where ex_student_class_id = $exStudentClassId and is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfExStudentsDivisions = array();
            $resultListOfExStudentsDivisions = mysqli_query($this->con, $queryListOfExStudentsDivisions);
            $school = new school();
            $user = new user();

            while ($row = mysqli_fetch_array($resultListOfExStudentsDivisions)) {

                $schoolId = $row['school_id'];
                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                $exStudentDivisionId = $row['ex_student_division_id'];
                $numberOfExStudents = $this->getNumberOfNonDeletedExStudentsInDivisionFromDivisionId($exStudentDivisionId);
                $exStudentDivisionName = $row['division_name'];
                $exStudentDivisionAbb = $row['division_abb'];
                $exStudentDivisionHasImage = $row['division_has_image'];
                $exStudentDivisionImageLink = $row['division_image_link'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = $row['date_created'];

                array_push($responseListOfExStudentsDivisions, array(
                    'number_of_ex_students' => $numberOfExStudents,

                    'school_id' => $schoolId,
                    'school_name' => $schoolName,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,

                    'ex_student_division_id' => $exStudentDivisionId,
                    'ex_student_division_name' => $exStudentDivisionName,
                    'ex_student_division_abb' => $exStudentDivisionAbb,
                    'ex_student_division_has_image' => $exStudentDivisionHasImage,
                    'ex_student_division_image_link' => $exStudentDivisionImageLink,

                    'created_by_user_name' => $createdByUserName,
                    'created_by_user_has_image' => $createdByUserHasImage,
                    'created_by_user_sub_account_type' => $createdByUserAbb,
                    'created_by_user_image_link' => $createdByUserImageLink,
                    'created_by_user_abb' => $createdByUserAbb,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfExStudentsDivisions)) {
                return $responseListOfExStudentsDivisions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfExStudentDivisionStudents($exStudentDivisionId)
    {
        try {
            $isDeleted = 0;
            $queryListOfPrimeExStudents = "SELECT * FROM prime_ex_students where ex_student_division_id = $exStudentDivisionId and is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfPrimeExStudents = array();
            $user = new user();
            $resultListOfPrimeExStudents = mysqli_query($this->con, $queryListOfPrimeExStudents);
            while ($row = mysqli_fetch_array($resultListOfPrimeExStudents)) {

                $exStudentId = $row['ex_student_id'];

                $exStudentClassId = $row['ex_student_class_id'];
                $exStudentClassName = $this->getExStudentClassNameFromExStudentClassId($exStudentClassId);
                $exStudentClassAbb = $this->getExStudentClassAbbFromExStudentClassId($exStudentClassId);
                $exStudentClassHasImage = $this->getExStudentClassHasImageFromExStudentClassId($exStudentClassId);
                $exStudentClassImageLink = $this->getExStudentClassImageLinkFromExStudentClassId($exStudentClassId);

                $exStudentDivisionName = $this->getExStudentDivisionNameFromExStudentDivisionId($exStudentDivisionId);
                $exStudentDivisionAbb = $this->getExStudentDivisionAbbFromExStudentDivisionId($exStudentDivisionId);
                $exStudentDivisionHasImage = $this->getExStudentDivisionHasImageFromExStudentDivisionId($exStudentDivisionId);
                $exStudentDivisionImageLink = $this->getExStudentDivisionImageLinkFromExStudentDivisionId($exStudentDivisionId);

                $userPrimeId = $row['user_prime_id'];
                $userSubAccountType = $row['user_sub_account_type'];
                $exStudentReceiveSmsNotification = $row['ex_student_receive_sms_notification'];
                $exStudentActivateApp = $row['ex_student_activate_app'];

                $exStudentFirstName = $row['ex_student_first_name'];
                $exStudentMiddleName = $row['ex_student_middle_name'];
                $exStudentLastName = $row['ex_student_last_name'];
                $exStudentAbb = $row['ex_student_abb'];
                $exStudentHasImage = $row['ex_student_has_image'];
                $exStudentImageLink = $row['ex_student_image_link'];
                $exStudentPhoneNumber = $row['ex_student_phone_number'];
                $exStudentEmailAddress = $row['ex_student_email_address'];

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }
                $userLastSeen = $user->getUserLastSeen($userId);

                $dateCreated = $row['date_created'];
                $isFeaturedAlumnia = $row['is_featured_alumnia'];

                array_push($responseListOfPrimeExStudents, array(
                    'ex_student_id' => $exStudentId,
                    'ex_student_class_id' => $exStudentClassId,
                    'ex_student_class_name' => $exStudentClassName,
                    'ex_student_class_abb' => $exStudentClassAbb,
                    'ex_student_class_has_image' => $exStudentClassHasImage,
                    'ex_student_class_image_link' => $exStudentClassImageLink,
                    'ex_student_division_id' => $exStudentDivisionId,
                    'ex_student_division_name' => $exStudentDivisionName,
                    'ex_student_division_abb' => $exStudentDivisionAbb,
                    'ex_student_division_has_image' => $exStudentDivisionHasImage,
                    'ex_student_division_image_link' => $exStudentDivisionImageLink,
                    'user_prime_id' => $userPrimeId,
                    'user_sub_account_type' => $userSubAccountType,
                    'ex_student_receive_sms_notification' => $exStudentReceiveSmsNotification,
                    'ex_student_activate_app' => $exStudentActivateApp,
                    'user_is_online' => $userIsOnline,
                    'user_last_seen' => $userLastSeen,
                    'ex_student_first_name' => $exStudentFirstName,
                    'ex_student_middle_name' => $exStudentMiddleName,
                    'ex_student_last_name' => $exStudentLastName,
                    'ex_student_abb' => $exStudentAbb,
                    'ex_student_has_image' => $exStudentHasImage,
                    'ex_student_image_link' => $exStudentImageLink,
                    'ex_student_phone_number' => $exStudentPhoneNumber,
                    'ex_student_email_address' => $exStudentEmailAddress,
                    'is_featured_alumnia' => $isFeaturedAlumnia,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfPrimeExStudents)) {
                return $responseListOfPrimeExStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllExStudentClass($isDeleted)
    {
        try {
            $queryListOfExStudentsClasses = "SELECT * FROM ex_student_class where is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfExStudentsClasses = array();
            $school = new school();
            $resultListOfExStudentsClasses = mysqli_query($this->con, $queryListOfExStudentsClasses);
            while ($row = mysqli_fetch_array($resultListOfExStudentsClasses)) {

                $schoolId = $row['school_id'];
                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                $exStudentClassId = $row['ex_student_class_id'];
                $exStudentClassName = $row['class_name'];
                $exStudentClassAbb = $row['class_abb'];
                $exStudentClassHasImage = $row['class_has_image'];
                $exStudentClassImageLink = $row['class_image_link'];

                $numberOfExStudents = $this->getNumberOfNonDeletedExStudentsInClassFromClassId($exStudentClassId);

                $dateCreated = $row['date_created'];

                array_push($responseListOfExStudentsClasses, array(
                    'number_ex_students' => $numberOfExStudents,
                    'ex_student_class_id' => $exStudentClassId,
                    'ex_student_class_name' => $exStudentClassName,
                    'ex_student_class_abb' => $exStudentClassAbb,
                    'ex_student_class_has_image' => $exStudentClassHasImage,
                    'ex_student_class_image_link' => $exStudentClassImageLink,
                    'school_id' => $schoolId,
                    'school_name' => $schoolName,
                    'school_abb' => $schoolAbb,
                    'school_has_image' => $schoolHasImage,
                    'school_image_link' => $schoolImageLink,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfExStudentsClasses)) {
                return $responseListOfExStudentsClasses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolExStudentClass($isDeleted, $schoolId)
    {
        try {
            $exStudent = new exStudent();

            $responseListOfExStudentsClasses = array();

            $queryListOfExStudentsClasses = "SELECT ex_student_class_id, class_name, class_abb, class_has_image, 
            class_image_link, has_ex_student_class_chat_room, ex_student_class_chat_room FROM ex_student_class 
            where is_deleted = $isDeleted and school_id = $schoolId
            ORDER BY date_created DESC;";
            $resultListOfExStudentsClasses = mysqli_query($this->con, $queryListOfExStudentsClasses);
            while ($row = mysqli_fetch_array($resultListOfExStudentsClasses)) {
                $exStudentClassId = $row['ex_student_class_id'];
                $exStudentClassName = $row['class_name'];
                $exStudentClassAbb = $row['class_abb'];
                $exStudentClassHasImage = $row['class_has_image'];
                $exStudentClassImageLink = $row['class_image_link'];

                $hasExStudentClassChatRoom = $row['has_ex_student_class_chat_room'];
                $exStudentClassChatRoom = $row['ex_student_class_chat_room'];

                $numberOfExStudents = $exStudent->getNumberOfNonDeletedExStudentsInClassFromClassId($exStudentClassId);
                $numberOfExStudentDivisions = $exStudent->getNumberOfNonDeletedExStudentDivisionsFromExStudentClassId($exStudentClassId);

                array_push($responseListOfExStudentsClasses, array(
                    '1' => (int) $exStudentClassId,
                    '2' => (String) $exStudentClassName,
                    '3' => $exStudentClassAbb,
                    '4' => $exStudentClassHasImage,
                    '5' => $exStudentClassImageLink,
                    '6' => $numberOfExStudents,
                    '7' => $numberOfExStudentDivisions,

                    '8' => $hasExStudentClassChatRoom,
                    '9' => $exStudentClassChatRoom
                ));
            }

            if (isset($responseListOfExStudentsClasses)) {
                return $responseListOfExStudentsClasses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfExStudentClassStudents($exStudentClassId)
    {
        try {
            $isDeleted = 0;
            $queryListOfPrimeExStudents = "SELECT * FROM prime_ex_students where ex_student_class_id = $exStudentClassId and is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfPrimeExStudents = array();
            $user = new user();
            $resultListOfPrimeExStudents = mysqli_query($this->con, $queryListOfPrimeExStudents);
            while ($row = mysqli_fetch_array($resultListOfPrimeExStudents)) {

                $exStudentId = $row['ex_student_id'];

                $exStudentClassName = $this->getExStudentClassNameFromExStudentClassId($exStudentClassId);
                $exStudentClassAbb = $this->getExStudentClassAbbFromExStudentClassId($exStudentClassId);
                $exStudentClassHasImage = $this->getExStudentClassHasImageFromExStudentClassId($exStudentClassId);
                $exStudentClassImageLink = $this->getExStudentClassImageLinkFromExStudentClassId($exStudentClassId);

                $exStudentDivisionId = $row['ex_student_division_id'];
                $exStudentDivisionName = $this->getExStudentDivisionNameFromExStudentDivisionId($exStudentDivisionId);
                $exStudentDivisionAbb = $this->getExStudentDivisionAbbFromExStudentDivisionId($exStudentDivisionId);
                $exStudentDivisionHasImage = $this->getExStudentDivisionHasImageFromExStudentDivisionId($exStudentDivisionId);
                $exStudentDivisionImageLink = $this->getExStudentDivisionImageLinkFromExStudentDivisionId($exStudentDivisionId);

                $userPrimeId = $row['user_prime_id'];
                $userSubAccountType = $row['user_sub_account_type'];
                $exStudentReceiveSmsNotification = $row['ex_student_receive_sms_notification'];
                $exStudentActivateApp = $row['ex_student_activate_app'];

                $exStudentFirstName = $row['ex_student_first_name'];
                $exStudentMiddleName = $row['ex_student_middle_name'];
                $exStudentLastName = $row['ex_student_last_name'];
                $exStudentAbb = $row['ex_student_abb'];
                $exStudentHasImage = $row['ex_student_has_image'];
                $exStudentImageLink = $row['ex_student_image_link'];
                $exStudentPhoneNumber = $row['ex_student_phone_number'];
                $exStudentEmailAddress = $row['ex_student_email_address'];

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }
                $userLastSeen = $user->getUserLastSeen($userId);

                $dateCreated = $row['date_created'];
                $isFeaturedAlumnia = $row['is_featured_alumnia'];

                array_push($responseListOfPrimeExStudents, array(
                    'ex_student_id' => $exStudentId,
                    'ex_student_class_id' => $exStudentClassId,
                    'ex_student_class_name' => $exStudentClassName,
                    'ex_student_class_abb' => $exStudentClassAbb,
                    'ex_student_class_has_image' => $exStudentClassHasImage,
                    'ex_student_class_image_link' => $exStudentClassImageLink,
                    'ex_student_division_id' => $exStudentDivisionId,
                    'ex_student_division_name' => $exStudentDivisionName,
                    'ex_student_division_abb' => $exStudentDivisionAbb,
                    'ex_student_division_has_image' => $exStudentDivisionHasImage,
                    'ex_student_division_image_link' => $exStudentDivisionImageLink,
                    'user_prime_id' => $userPrimeId,
                    'user_sub_account_type' => $userSubAccountType,
                    'ex_student_receive_sms_notification' => $exStudentReceiveSmsNotification,
                    'ex_student_activate_app' => $exStudentActivateApp,
                    'user_is_online' => $userIsOnline,
                    'user_last_seen' => $userLastSeen,
                    'ex_student_first_name' => $exStudentFirstName,
                    'ex_student_middle_name' => $exStudentMiddleName,
                    'ex_student_last_name' => $exStudentLastName,
                    'ex_student_abb' => $exStudentAbb,
                    'ex_student_has_image' => $exStudentHasImage,
                    'ex_student_image_link' => $exStudentImageLink,
                    'ex_student_phone_number' => $exStudentPhoneNumber,
                    'ex_student_email_address' => $exStudentEmailAddress,
                    'is_featured_alumnia' => $isFeaturedAlumnia,
                    'date_created' => $dateCreated
                ));
            }

            if (isset($responseListOfPrimeExStudents)) {
                return $responseListOfPrimeExStudents;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualExStudentClass($exStudentClassId)
    {
        try {
            $user = new user();
            $exStudent = new exStudent();
            $classes = new classes();

            $responseListOfExStudentsClass = array();

            $queryListOfExStudentsClass = "SELECT is_deleted, class_name, class_abb, class_has_image,
            class_image_link, date_created, date_modified, is_promoted, has_ex_student_class_chat_room,
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
            ex_student_class_chat_room FROM ex_student_class where ex_student_class_id = $exStudentClassId limit 1;";
            $resultListOfExStudentsClass = mysqli_query($this->con, $queryListOfExStudentsClass);
            while ($row = mysqli_fetch_array($resultListOfExStudentsClass)) {
                $isDeleted = $row['is_deleted'];
                $exStudentClassName = $row['class_name'];
                $exStudentClassAbb = $row['class_abb'];
                $exStudentClassHasImage = $row['class_has_image'];
                $exStudentClassImageLink = $row['class_image_link'];
                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];
                $isPromoted = $row['is_promoted'];
                $hasExStudentClassChatRoom = $row['has_ex_student_class_chat_room'];
                $exStudentClassChatRoom = $row['ex_student_class_chat_room'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $numberOfExStudents = $this->getNumberOfNonDeletedExStudentsInClassFromClassId($exStudentClassId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType);
                if ($createdByUserHasImage > 0) {
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId,
                        $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                } else {
                    $createdByUserImageLink = "";
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId,
                        $createdByUserAccountId, $createdByUserSubAccountType);
                }

                if ($isPromoted > 0) {
                    $schoolClassId = $exStudent->getSchoolClassIdFromExStudentClassId($exStudentClassId);
                    $className = $classes->getClassNameFromSchoolClassId($schoolClassId);
                    $classHasImage = $classes->getClassHasImageFromSchoolClassId($schoolClassId);
                    if ($classHasImage > 0) {
                        $classImageLink = $classes->getClassImageLinkFromSchoolClassId($schoolClassId);
                        $classAbb = "";
                    } else {
                        $classAbb = $classes->getClassAbbFromSchoolClassId($schoolClassId);
                        $classImageLink = "";
                    }
                } else {
                    $schoolClassId = 0;
                    $className = "";
                    $classHasImage = 0;
                    $classImageLink = "";
                    $classAbb = "";
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $responseListOfExStudentsClass = array(
                    '1' => $exStudentClassId,
                    '2' => $exStudentClassName,
                    '3' => $exStudentClassAbb,
                    '4' => $exStudentClassHasImage,
                    '5' => $exStudentClassImageLink,

                    '6' => $isPromoted,
                    '7' => $hasExStudentClassChatRoom,
                    '8' => $isDeleted,
                    '9' => $numberOfExStudents,

                    'a' => $createdByUserName,
                    'b' => $createdByUserHasImage,
                    'c' => $createdByUserAbb,
                    'd' => $createdByUserImageLink,
                    'e' => $createdByUserSubAccountType,

                    'f' => $dateCreated,
                    'g' => $dateModified,

                    'h' => $exStudentClassChatRoom,
                    'i' => $schoolClassId,
                    'j' => $className,
                    'k' => $classHasImage,
                    'l' => $classImageLink,
                    'm' => $classAbb
                );
            }

            if (isset($responseListOfExStudentsClass)) {
                return $responseListOfExStudentsClass;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualExStudentDivision($exStudentDivisionId)
    {
        try {
            $user = new user();
            $responseListOfExStudentsDivisions = array();

            $queryListOfExStudentsDivisions = "SELECT is_deleted, division_name, division_abb,
            division_has_image, division_image_link, ex_student_class_id, has_ex_student_division_chat_room,
            created_by_user_prime_id, created_by_user_account_id, created_by_user_sub_account_type,
            date_created, date_modified, ex_student_division_chat_room
            FROM ex_student_division where ex_student_division_id = $exStudentDivisionId limit 1;";
            $resultListOfExStudentsDivisions = mysqli_query($this->con, $queryListOfExStudentsDivisions);
            while ($row = mysqli_fetch_array($resultListOfExStudentsDivisions)) {
                $isDeleted = $row['is_deleted'];
                $exStudentDivisionName = $row['division_name'];
                $exStudentDivisionAbb = $row['division_abb'];
                $exStudentDivisionHasImage = $row['division_has_image'];
                $exStudentDivisionImageLink = $row['division_image_link'];
                $exStudentClassId = $row['ex_student_class_id'];
                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];
                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];
                $hasExStudentDivisionChatRoom = $row['has_ex_student_division_chat_room'];
                $exStudentDivisionChatRoom = $row['ex_student_division_chat_room'];

                $numberOfExStudents = $this->getNumberOfNonDeletedExStudentsInDivisionFromDivisionId($exStudentDivisionId);

                $exStudentClassName = $this->getExStudentClassNameFromExStudentClassId($exStudentClassId);
                $exStudentClassHasImage = $this->getExStudentClassHasImageFromExStudentClassId($exStudentClassId);
                if ($exStudentClassHasImage > 0) {
                    $exStudentClassImageLink = $this->getExStudentClassImageLinkFromExStudentClassId($exStudentClassId);
                    $exStudentClassAbb = "";
                } else {
                    $exStudentClassImageLink = "";
                    $exStudentClassAbb = $this->getExStudentClassAbbFromExStudentClassId($exStudentClassId);
                }

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId,
                    $createdByUserAccountId, $createdByUserSubAccountType);
                if ($createdByUserHasImage > 0) {
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId,
                        $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                } else {
                    $createdByUserImageLink = "";
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId,
                        $createdByUserAccountId, $createdByUserSubAccountType);
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);

                $responseListOfExStudentsDivisions = array(
                    '1' => $exStudentDivisionId,
                    '2' => $exStudentDivisionName,
                    '3' => $exStudentDivisionAbb,
                    '4' => $exStudentDivisionHasImage,
                    '5' => $exStudentDivisionImageLink,

                    '6' => $isDeleted,
                    '7' => $numberOfExStudents,
                    '8' => $hasExStudentDivisionChatRoom,
                    '9' => $exStudentDivisionChatRoom,

                    'a' => $exStudentClassId,
                    'b' => $exStudentClassName,
                    'c' => $exStudentClassAbb,
                    'd' => $exStudentClassHasImage,
                    'e' => $exStudentClassImageLink,

                    'f' => $createdByUserName,
                    'g' => $createdByUserHasImage,
                    'h' => $createdByUserSubAccountType,
                    'i' => $createdByUserImageLink,
                    'j' => $createdByUserAbb,

                    'k' => $dateCreated,
                    'l' => $dateModified
                );
            }

            if (isset($responseListOfExStudentsDivisions)) {
                return $responseListOfExStudentsDivisions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createExStudent($schoolId, $exStudentHasImage, $exStudentImageLink, $exStudentFirstName,
                                    $exStudentMiddleName, $exStudentLastName, $exStudentAbb, $exStudentEmailAddress,
                                    $exStudentPhoneNumber, $exStudentActivateApp, $exStudentReceiveSmsNotification,
                                    $dateOfBirth, $exStudentSex, $exStudentClassId, $exStudentDivisionId,
                                    $userPrimeId, $userAccountId, $userSubAccountType,$skypeId)
    {
        $user = new user();
        /* Check user exists from email */
        if ($user->userExistFromEmailId($exStudentEmailAddress)) {
            /* User exists from email */
            $userId = $user->getUserIdFromEmailId($exStudentEmailAddress);
            if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                /* User is prime with this school*/
                $exStudentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                $isUserDeleted = $user->getIsDeletedFromUserPrimeId($exStudentUserPrimeId);
                if ($isUserDeleted > 0) {
                    $isUserDeleted = 0;
                    /* Un delete user if deleted in Users table*/
                    $user->setIsDeletedFromUserPrimeId($isUserDeleted, $exStudentUserPrimeId);
                    $isExStudent = 0;
                } else {
                    $isExStudent = $user->getNonDeletedIsExStudentFromUserPrimeId($exStudentUserPrimeId);
                }

                if ($isExStudent > 0) {
                    /*Two ex-student cannot have the same email id*/
                    return false;
                }
            } else {
                /* Create prime user with this school*/
                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";
                if (strcasecmp($exStudentSex, 'male') == 0) {
                    $exStudentUserSubAccountType = "ExStudentMale";
                } else {
                    $exStudentUserSubAccountType = "ExStudentFemale";
                }

                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $exStudentUserSubAccountType, $exStudentUserSubAccountType, $exStudentAbb,
                    $exStudentFirstName, $exStudentMiddleName, $exStudentLastName, $exStudentSex, $schoolId,
                    $dateOfBirth, $exStudentHasImage, $exStudentImageLink,
                    $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $exStudentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            }
        } else {
            $name = $exStudentFirstName . " " . $exStudentMiddleName . " " . $exStudentLastName;
            $countryCode = "in";
            $deviceType = "NA";
            $appUserVersion = 0;

            if ($exStudentHasImage > 0) {
                $userGoogleProfilePic = $exStudentImageLink;
            } else {
                $userGoogleProfilePic = "";
            }

            if ($user->createNonInitializedUser($exStudentEmailAddress, $name, $exStudentPhoneNumber, $countryCode, $deviceType,
                $userGoogleProfilePic, $appUserVersion)) {
                $userId = $user->getUserIdFromEmailId($exStudentEmailAddress);

                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";
                if (strcasecmp($exStudentSex, 'male') == 0) {
                    $exStudentUserSubAccountType = "ExStudentMale";
                } else {
                    $exStudentUserSubAccountType = "ExStudentFemale";
                }

                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $exStudentUserSubAccountType, $exStudentUserSubAccountType, $exStudentAbb,
                    $exStudentFirstName, $exStudentMiddleName, $exStudentLastName, $exStudentSex, $schoolId,
                    $dateOfBirth, $exStudentHasImage, $exStudentImageLink,
                    $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $exStudentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }

        if (strcasecmp($exStudentSex, 'male') == 0) {
            $exStudentUserSubAccountType = "ExStudentMale";
        } else {
            $exStudentUserSubAccountType = "ExStudentFemale";
        }

        /* Create ex student */
        try {
            $stmt = $this->con->prepare("INSERT INTO prime_ex_students (user_prime_id, user_sub_account_type, school_id, 
            ex_student_has_image, ex_student_image_link, ex_student_abb, ex_student_first_name, ex_student_middle_name, 
            ex_student_last_name, ex_student_email_address, ex_student_phone_number,
            ex_student_receive_sms_notification, ex_student_activate_app, date_of_birth,ex_student_class_id,ex_student_division_id,
            contacts_set,is_featured_alumnia,is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created, date_modified, skype_id) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $contactsSet = 0;
            $isFeaturedAlumni = 0;

            $dateOfBirth = new DateTime($dateOfBirth);
            $dateOfBirth = $dateOfBirth->format('Y-m-d');

            $stmt->bind_param("isiisssssssiisiiiiiiissss",
                $exStudentUserPrimeId, $exStudentUserSubAccountType,
                $schoolId, $exStudentHasImage, $exStudentImageLink,
                $exStudentAbb, $exStudentFirstName, $exStudentMiddleName, $exStudentLastName, $exStudentEmailAddress, $exStudentPhoneNumber,
                $exStudentReceiveSmsNotification, $exStudentActivateApp, $dateOfBirth, $exStudentClassId, $exStudentDivisionId,
                $contactsSet, $isFeaturedAlumni, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated, $dateCreated,$skypeId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $exStudentId = mysqli_insert_id($this->con);
                $stmt->close();

                $settings = new settings();
                $settings->initializeExStudentSettings($exStudentId);

                if ($exStudentActivateApp > 0) {
                    $chat = new chat();
                    $chat->addFixedChatsExStudent($exStudentId, $schoolId);

                    $contacts = new contacts();
                    $contacts->makeExStudentContacts($exStudentId, $exStudentUserPrimeId, $exStudentUserSubAccountType);

                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $user->sendFirstLoginInExStudentWelcomeSmsAndEmail($exStudentId, $schoolId,
                        $exStudentUserPrimeId, $exStudentUserSubAccountType,
                        $exStudentFirstName, $exStudentLastName, $schoolTitle);
                } else {
                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    if ($exStudentReceiveSmsNotification > 0) {
                        $user->sendFirstLoginInExStudentSmsWelcomeSms($exStudentId, $schoolId, $exStudentUserPrimeId, $exStudentUserSubAccountType,
                            $exStudentFirstName, $exStudentLastName, $schoolTitle);
                    }
                }

                $this->notifyAllExStudentDivisionStudentsOfNewExStudentAddition($exStudentId, $schoolId,
                    $exStudentFirstName, $exStudentLastName, $exStudentDivisionId);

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

    public function updateExStudent($exStudentId, $exStudentHasImage, $exStudentImageLink, $exStudentFirstName, $exStudentMiddleName,
                                    $exStudentLastName, $exStudentAbb, $exStudentEmailAddress, $exStudentPhoneNumber, $exStudentActivateApp,
                                    $exStudentReceiveSmsNotification, $dateOfBirth, $exStudentSex, $exStudentClassId, $exStudentDivisionId,
                                    $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $skypeId)
    {
        try {
            $user = new user;
            $exStudent = new exStudent();

            $currentExStudentEmail = $this->getExStudentEmailAddressFromExStudentId($exStudentId);
            $schoolId = $this->getSchoolIdFromExStudentId($exStudentId);
            $exStudentUserSubAccountType = $this->getUserSubAccountTypeFromExStudentId($exStudentId);

            $currentExStudentActivateApp = $this->getExStudentActivateAppFromExStudentId($exStudentId);
            $currentExStudentReceiveSmsNotification = $this->getExStudentReceiveSmsNotificationFromExStudentId($exStudentId);

            $currentExStudentIsDeleted = $this->getIsDeletedFromExStudentId($exStudentId);
            if ($currentExStudentIsDeleted == 0) {
                if ($isDeleted > 0) {
                    if ($exStudent->setIsDeletedFromExStudentId($isDeleted, $exStudentId)) {
                        $exStudentUserPrimeId = $exStudent->getExStudentUserPrimeIdFromExStudentId($exStudentId);
                        $user->checkIfUserPrimeIdExistsNonDeletedInAllAccountsIfDeleteUserPrimeId($exStudentUserPrimeId);
                        return true;
                    } else {
                        return false;
                    }
                }
            }

            //if ($currentExStudentEmail == $exStudentEmailAddress) {
            if (strcasecmp($currentExStudentEmail, $exStudentEmailAddress) == 0) {
                $exStudentUserPrimeId = $this->getExStudentUserPrimeIdFromExStudentId($exStudentId);

                $currentExStudentSex = $user->getPrimeUserSex($exStudentUserPrimeId);
                if (strcasecmp($currentExStudentSex, $exStudentSex) == 0) {
                    /* Do nothing */
                } else {
                    $user->setSexFromUserPrimeId($exStudentSex, $exStudentUserPrimeId);
                }

                $chat = new chat();
                $currentExStudentSchoolClassId = $this->getExStudentClassIdFromExStudentId($exStudentId);
                if ($currentExStudentSchoolClassId == $exStudentClassId) {
                    /* Do nothing */
                } else {
                    if ($this->setExStudentClassIdFromExStudentId($exStudentClassId, $exStudentId)) {

                        /* Remove old school class fixed chats */
                        $chat->removeClassFixedChatsExStudent($exStudentId, $currentExStudentSchoolClassId);

                        /* Make new school class fixed chats */
                        $chat->addFixedClassChatsExStudent($exStudentId, $exStudentClassId);
                    }
                }

                $currentExStudentSchoolDivId = $this->getExStudentDivisionIdFromExStudentId($exStudentId);
                $exStudentUserPrimeId = $this->getUserPrimeIdFromExStudentId($exStudentId);
                if ($currentExStudentSchoolDivId == $exStudentDivisionId) {
                    /* Do nothing */
                } else {
                    if ($this->setExStudentDivIdFromExStudentId($exStudentDivisionId, $exStudentId)) {

                        $contacts = new contacts();
                        $contacts->removeOldContacts($exStudentId, $exStudentUserPrimeId, $exStudentUserSubAccountType);

                        $contacts->makeExStudentContacts($exStudentId, $exStudentUserPrimeId, $exStudentUserSubAccountType);

                        /* Remove old school div fixed chats */
                        $chat->removeDivFixedChatsExStudent($exStudentId, $currentExStudentSchoolDivId);

                        /* Make new school div fixed chats */
                        $chat->addDivFixedChatsExStudent($exStudentId, $exStudentDivisionId);
                    }
                }

                $stmt = $this->con->prepare("UPDATE prime_ex_students SET user_sub_account_type = ?,
                ex_student_has_image = ?,ex_student_image_link = ?,ex_student_abb = ?,ex_student_first_name = ?,ex_student_middle_name = ?,
                ex_student_last_name = ?,ex_student_email_address = ?,ex_student_phone_number = ?,ex_student_class_id = ?,ex_student_receive_sms_notification = ?,
                ex_student_activate_app = ?,date_of_birth = ?,ex_student_division_id = ?,
                is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_sub_account_type = ?,date_modified = ?, skype_id = ? 
                WHERE prime_ex_students.ex_student_id = ?;");
                $dateModified = getServerTimeComplete();

                $dateOfBirth = new DateTime($dateOfBirth);
                $dateOfBirth = $dateOfBirth->format('Y-m-d');

                $stmt->bind_param("sisssssssiiisiiiisssi", $exStudentUserSubAccountType, $exStudentHasImage, $exStudentImageLink,
                    $exStudentAbb, $exStudentFirstName, $exStudentMiddleName, $exStudentLastName, $exStudentEmailAddress,
                    $exStudentPhoneNumber, $exStudentClassId, $exStudentReceiveSmsNotification, $exStudentActivateApp, $dateOfBirth,
                    $exStudentDivisionId, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $skypeId, $exStudentId);
                if ($stmt->execute()) {
                    $stmt->close();

                    if ($currentExStudentActivateApp > 0) {
                        /* Do nothing */
                        if ($exStudentActivateApp == 0) {
                            $contacts = new contacts();
                            $contacts->removeOldContacts($exStudentId, $exStudentUserPrimeId, $exStudentUserSubAccountType);
                        }
                    } else {
                        if ($exStudentActivateApp > 0) {
                            $chat = new chat();
                            $chat->addFixedChatsExStudent($exStudentId, $schoolId);

                            $contacts = new contacts();
                            $contacts->makeExStudentContacts($exStudentId, $exStudentUserPrimeId, $exStudentUserSubAccountType);


                            $school = new school();
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $user->sendFirstLoginInExStudentWelcomeSmsAndEmail($exStudentId, $schoolId, $exStudentUserPrimeId, $exStudentUserSubAccountType,
                                $exStudentFirstName, $exStudentLastName, $schoolTitle);
                            $this->notifyAllExStudentDivisionStudentsOfNewExStudentAddition($exStudentId, $schoolId, $exStudentFirstName, $exStudentLastName, $exStudentDivisionId);
                        }
                    }

                    if ($currentExStudentReceiveSmsNotification > 0) {
                        /* Do nothing */
                    } else {
                        if ($exStudentReceiveSmsNotification > 0) {
                            $school = new school();
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $user->sendFirstLoginInExStudentSmsWelcomeSms($exStudentId, $schoolId, $exStudentUserPrimeId, $exStudentUserSubAccountType,
                                $exStudentFirstName, $exStudentLastName, $schoolTitle);
                        }
                    }

                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            } else {
                if ($user->userExistFromEmailId($exStudentEmailAddress)) {
                    $userId = $user->getUserIdFromEmailId($exStudentEmailAddress);
                    if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                        $exStudentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                        $isUserDeleted = $user->getIsDeletedFromUserPrimeId($exStudentUserPrimeId);
                        if ($isUserDeleted > 0) {
                            $isUserDeleted = 0;
                            /* Un delete user if deleted in Users table*/
                            $user->setIsDeletedFromUserPrimeId($isUserDeleted, $exStudentUserPrimeId);
                            $isExStudent = 0;
                        } else {
                            $isExStudent = $user->getNonDeletedIsExStudentFromUserPrimeId($exStudentUserPrimeId);
                        }

                        if ($isExStudent > 0) {
                            /*Two ex-student cannot have the same email id*/
                            return false;
                        } else {
                            $this->setUserPrimeIdFromExStudentId($exStudentUserPrimeId, $exStudentId);
                            $this->setExStudentEmailAddressFromExStudentId($exStudentEmailAddress, $exStudentId);

                            if ($this->updateExStudent($exStudentId, $exStudentHasImage, $exStudentImageLink, $exStudentFirstName, $exStudentMiddleName,
                                $exStudentLastName, $exStudentAbb, $exStudentEmailAddress, $exStudentPhoneNumber,
                                $exStudentActivateApp, $exStudentReceiveSmsNotification, $dateOfBirth, $exStudentSex,
                                $exStudentClassId, $exStudentDivisionId, $isDeleted, $userPrimeId, $userAccountId,
                                $userSubAccountType, $skypeId)
                            ) {
                                return true;
                            } else {
                                return false;
                            }
                        }
                    } else {
                        /* User is not prime just using guest id so make prime*/
                        $userHomeRectangleImageSet = 0;
                        $userHomeRectangleImageLink = "";
                        $userStatus = "";

                        /*Create Prime Account*/
                        if ($user->createNonInitializedUserPrime($userId, $exStudentUserSubAccountType, $exStudentUserSubAccountType, $exStudentAbb,
                            $exStudentFirstName, $exStudentMiddleName, $exStudentLastName, $exStudentSex, $schoolId, $dateOfBirth,
                            $exStudentHasImage, $exStudentImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)) {
                            $exStudentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $this->setUserPrimeIdFromExStudentId($exStudentUserPrimeId, $exStudentId);
                            $this->setExStudentEmailAddressFromExStudentId($exStudentEmailAddress, $exStudentId);

                            if ($this->updateExStudent($exStudentId, $exStudentHasImage, $exStudentImageLink, $exStudentFirstName, $exStudentMiddleName,
                                $exStudentLastName, $exStudentAbb, $exStudentEmailAddress, $exStudentPhoneNumber,
                                $exStudentActivateApp, $exStudentReceiveSmsNotification, $dateOfBirth, $exStudentSex,
                                $exStudentClassId, $exStudentDivisionId, $isDeleted, $userPrimeId, $userAccountId,
                                $userSubAccountType, $skypeId)
                            ) {
                                return true;
                            } else {
                                return false;
                            }
                        } else {
                            return false;
                        }
                    }
                } else {
                    $name = $exStudentFirstName . " " . $exStudentMiddleName . " " . $exStudentLastName;
                    $countryCode = "in";
                    $deviceType = "NA";
                    $appUserVersion = 0;

                    if ($exStudentHasImage > 0) {
                        $userGoogleProfilePic = $exStudentImageLink;
                    } else {
                        $userGoogleProfilePic = "";
                    }

                    if ($user->createNonInitializedUser($exStudentEmailAddress, $name, $exStudentPhoneNumber, $countryCode, $deviceType,
                        $userGoogleProfilePic, $appUserVersion)) {
                        $userId = $user->getUserIdFromEmailId($exStudentEmailAddress);

                        $userHomeRectangleImageSet = 0;
                        $userHomeRectangleImageLink = "";
                        $userStatus = "";

                        /*Create Prime Account*/
                        if ($user->createNonInitializedUserPrime($userId, $exStudentUserSubAccountType, $exStudentUserSubAccountType, $exStudentAbb,
                            $exStudentFirstName, $exStudentMiddleName, $exStudentLastName, $exStudentSex, $schoolId, $dateOfBirth,
                            $exStudentHasImage, $exStudentImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)) {
                            $exStudentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $this->setUserPrimeIdFromExStudentId($exStudentUserPrimeId, $exStudentId);
                            $this->setExStudentEmailAddressFromExStudentId($exStudentEmailAddress, $exStudentId);

                            if ($this->updateExStudent($exStudentId, $exStudentHasImage, $exStudentImageLink, $exStudentFirstName, $exStudentMiddleName,
                                $exStudentLastName, $exStudentAbb, $exStudentEmailAddress, $exStudentPhoneNumber,
                                $exStudentActivateApp, $exStudentReceiveSmsNotification, $dateOfBirth, $exStudentSex,
                                $exStudentClassId, $exStudentDivisionId, $isDeleted, $userPrimeId, $userAccountId,
                                $userSubAccountType, $skypeId)
                            ) {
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
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function createExStudentByApproval($userId, $schoolId, $exStudentClassId, $exStudentDivisionId,
                                              $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $user = new user();
        $exStudentHasImage = 1;
        $exStudentImageLink = $user->getGoogleProfilePicFromUserId($userId);
        $exStudentFirstName = "";
        $exStudentMiddleName = "";
        $exStudentLastName = "";
        $exStudentAbb = "";
        $exStudentEmailAddress = $user->getEmailIdFromUserId($userId);
        $exStudentPhoneNumber = "";
        $exStudentActivateApp = 1;
        $exStudentReceiveSmsNotification = 0;
        $dateOfBirth = "";
        $exStudentSex = "Male";
        $skypeId = "";


        /* User already exists*/
        if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
            /* User is prime with this school*/
            $exStudentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
            $isUserDeleted = $user->getIsDeletedFromUserPrimeId($exStudentUserPrimeId);
            if ($isUserDeleted > 0) {
                $isUserDeleted = 0;
                /* Un delete user if deleted in Users table*/
                $user->setIsDeletedFromUserPrimeId($isUserDeleted, $exStudentUserPrimeId);
                $isExStudent = 0;
            } else {
                $isExStudent = $user->getNonDeletedIsExStudentFromUserPrimeId($exStudentUserPrimeId);
            }

            if ($isExStudent > 0) {
                /*Two ex-student cannot have the same email id*/
                return false;
            }
        } else {
            /* Create prime user with this school*/
            $userHomeRectangleImageSet = 0;
            $userHomeRectangleImageLink = "";
            $userStatus = "";
            if (strcasecmp($exStudentSex, 'male') == 0) {
                $exStudentUserSubAccountType = "ExStudentMale";
            } else {
                $exStudentUserSubAccountType = "ExStudentFemale";
            }


            /*Create Prime Account*/
            if ($user->createNonInitializedUserPrime($userId, $exStudentUserSubAccountType, $exStudentUserSubAccountType, $exStudentAbb,
                $exStudentFirstName, $exStudentMiddleName, $exStudentLastName, $exStudentSex, $schoolId,
                $dateOfBirth, $exStudentHasImage, $exStudentImageLink,
                $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                $userPrimeId, $userAccountId, $userSubAccountType)) {
                $exStudentUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
            } else {
                return false;
            }
        }


        /* Create Ex Student */
        try {
            $stmt = $this->con->prepare("INSERT INTO prime_ex_students (user_prime_id, user_sub_account_type, school_id, 
            ex_student_has_image, ex_student_image_link, ex_student_abb, ex_student_first_name, ex_student_middle_name, 
            ex_student_last_name, ex_student_email_address, ex_student_phone_number,
            ex_student_receive_sms_notification, ex_student_activate_app, date_of_birth,ex_student_class_id,ex_student_division_id,
            contacts_set,is_featured_alumnia,is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_sub_account_type, date_created, date_modified, skype_id) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $contactsSet = 0;
            $isFeaturedAlumni = 0;

            $dateOfBirth = new DateTime($dateOfBirth);
            $dateOfBirth = $dateOfBirth->format('Y-m-d');

            $stmt->bind_param("isiisssssssiisiiiiiiissss",
                $exStudentUserPrimeId, $exStudentUserSubAccountType,
                $schoolId, $exStudentHasImage, $exStudentImageLink,
                $exStudentAbb, $exStudentFirstName, $exStudentMiddleName, $exStudentLastName, $exStudentEmailAddress, $exStudentPhoneNumber,
                $exStudentReceiveSmsNotification, $exStudentActivateApp, $dateOfBirth, $exStudentClassId, $exStudentDivisionId,
                $contactsSet, $isFeaturedAlumni, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateCreated,
                $dateCreated, $skypeId); // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $exStudentId = mysqli_insert_id($this->con);
                $stmt->close();

                $settings = new settings();
                $settings->initializeExStudentSettings($exStudentId);

                if ($exStudentActivateApp > 0) {
                    $chat = new chat();
                    $chat->addFixedChatsExStudent($exStudentId, $schoolId);

                    $contacts = new contacts();
                    $contacts->makeExStudentContacts($exStudentId, $exStudentUserPrimeId, $exStudentUserSubAccountType);

                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $user->sendFirstLoginInExStudentWelcomeSmsAndEmail($exStudentId, $schoolId, $exStudentUserPrimeId, $exStudentUserSubAccountType,
                        $exStudentFirstName, $exStudentLastName, $schoolTitle);
                } else {
                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    if ($exStudentReceiveSmsNotification > 0) {
                        $user->sendFirstLoginInExStudentSmsWelcomeSms($exStudentId, $schoolId, $exStudentUserPrimeId, $exStudentUserSubAccountType,
                            $exStudentFirstName, $exStudentLastName, $schoolTitle);
                    }
                }

                $this->notifyAllExStudentDivisionStudentsOfNewExStudentAddition($exStudentId, $schoolId, $exStudentFirstName, $exStudentLastName, $exStudentDivisionId);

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

    private function getExStudentEmailAddressFromExStudentId($exStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_email_address FROM prime_ex_students WHERE ex_student_id = ?;");
            $stmt->bind_param("i", $exStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentEmailAddress);
                $stmt->fetch();
                $stmt->close();
                return $exStudentEmailAddress;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getSchoolIdFromExStudentId($exStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM prime_ex_students WHERE ex_student_id = ?;");
            $stmt->bind_param("i", $exStudentId);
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

    public function getExStudentActivateAppFromExStudentId($exStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_activate_app FROM prime_ex_students WHERE ex_student_id = ?;");
            $stmt->bind_param("i", $exStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentActivateApp);
                $stmt->fetch();
                $stmt->close();
                return $exStudentActivateApp;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getExStudentReceiveSmsNotificationFromExStudentId($exStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_receive_sms_notification FROM prime_ex_students WHERE ex_student_id = ?;");
            $stmt->bind_param("i", $exStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentReceiveSmsNotification);
                $stmt->fetch();
                $stmt->close();
                return $exStudentReceiveSmsNotification;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsDeletedFromExStudentId($exStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM prime_ex_students WHERE ex_student_id = ?;");
            $stmt->bind_param("i", $exStudentId);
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

    private function setIsDeletedFromExStudentId($isDeleted, $exStudentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_ex_students SET is_deleted = ?,
            date_modified = ? WHERE prime_ex_students.ex_student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $exStudentId);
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

    public function getExStudentPhoneNumberFromExStudentId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_phone_number FROM prime_ex_students WHERE ex_student_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentPhoneNumber);
                $stmt->fetch();
                $stmt->close();
                return $exStudentPhoneNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getExStudentUserPrimeIdFromExStudentId($exStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM prime_ex_students WHERE ex_student_id = ?;");
            $stmt->bind_param("i", $exStudentId);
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

    public function getFirstNameFromExStudentId($exStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_first_name FROM prime_ex_students WHERE ex_student_id = ?;");
            $stmt->bind_param("i", $exStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($firstName);
                $stmt->fetch();
                $stmt->close();
                return $firstName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMiddleNameFromExStudentId($exStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_middle_name FROM prime_ex_students WHERE ex_student_id = ?;");
            $stmt->bind_param("i", $exStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($middleName);
                $stmt->fetch();
                $stmt->close();
                return $middleName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getLastNameFromExStudentId($exStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_last_name FROM prime_ex_students WHERE ex_student_id = ?;");
            $stmt->bind_param("i", $exStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($lastName);
                $stmt->fetch();
                $stmt->close();
                return $lastName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setUserPrimeIdFromExStudentId($exStudentUserPrimeId, $exStudentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_ex_students SET user_prime_id = ?,date_modified = ? 
            WHERE prime_ex_students.ex_student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $exStudentUserPrimeId, $dateModified, $exStudentId);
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

    public function createExStudentClass($schoolId, $exStudentClassName, $exStudentClassHasImage, $exStudentClassImageLink,
                                         $exStudentClassAbb, $exStudentClassChatRoom,
                                         $userPrimeId, $userAccountId, $userSubAccountType, $hasExStudentClassChatRoom,
                                         $isPromoted, $schoolClassId)
    {
        try {
            $stmt = $this->con->prepare("INSERT INTO ex_student_class (school_id, class_name, class_has_image, 
            class_image_link, class_abb, ex_student_class_chat_room, is_deleted, created_by_user_prime_id, 
            created_by_user_account_id, created_by_user_sub_account_type, date_created, date_modified, 
            has_ex_student_class_chat_room, is_promoted) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $chat = new chat();
            $user = new user();
            $classes = new classes();
            $exStudent = new exStudent();

            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            if ($isPromoted > 0) {
                $exStudentClassChatRoom = $classes->getStudentChatRoomFromSchoolClassId($schoolClassId);
            }

            $stmt->bind_param("isisssiiisssii", $schoolId, $exStudentClassName, $exStudentClassHasImage,
                $exStudentClassImageLink, $exStudentClassAbb, $exStudentClassChatRoom, $isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $hasExStudentClassChatRoom,
                $isPromoted);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $exStudentSchoolClassId = mysqli_insert_id($this->con);
                $stmt->close();

                if ($isPromoted > 0) {
                    /*Do nothing*/
                } else {
                    if ($hasExStudentClassChatRoom > 0) {
                        $chatTitle = "Ex Students of " . $exStudentClassName;
                        $chatType = "fixed_ex_student_class";
                        $chatDescription = "";
                        $chatImageLink = $exStudentClassImageLink;
                        $addUsers = false;
                        $chat->createFixedSchoolClassExStudentsChat($schoolId, $exStudentSchoolClassId,
                            $exStudentClassChatRoom, $chatTitle,
                            $chatType, $chatDescription, $chatImageLink, $addUsers,
                            $userPrimeId, $userAccountId, $userSubAccountType);
                    }
                }

                if ($isPromoted > 0) {
                    $stmt = $this->con->prepare("INSERT INTO ex_student_year_school_class (ex_student_class_id, 
                    school_class_id) VALUES (?,?);");
                    $stmt->bind_param("ii", $exStudentSchoolClassId, $schoolClassId);
                    $stmt->execute();
                    $stmt->close();

                    $classes->setIsPromotedToExStudentFromSchoolClassId(1, $schoolClassId);

                    $student = new student();
                    $division = new division();

                    $queryListOfClassTeachers = "select school_class_teacher_id
                    from school_class_teachers where is_deleted = $isDeleted and school_class_id = $schoolClassId 
                    order by date_created;";
                    $resultListOfClassTeachers = mysqli_query($this->con, $queryListOfClassTeachers);
                    while ($row = mysqli_fetch_array($resultListOfClassTeachers)) {
                        $schoolClassTeacherId = $row['school_class_teacher_id'];
                        $classes->setIsDeletedFromSchoolClassTeacherId(1, $schoolClassTeacherId);
                    }

                    $queryListOfClassDivisions = "select school_div_id,div_name,div_has_image,div_image_link,div_abb,student_chat_room
                    from school_div where is_deleted = $isDeleted and school_class_id = $schoolClassId 
                    order by date_created;";
                    $resultListOfClassDivisions = mysqli_query($this->con, $queryListOfClassDivisions);
                    while ($row = mysqli_fetch_array($resultListOfClassDivisions)) {
                        $schoolDivId = $row['school_div_id'];
                        $exStudentDivisionName = $row['div_name'];
                        $exStudentDivisionHasImage = $row['div_has_image'];
                        $exStudentDivisionImageLink = $row['div_image_link'];
                        $exStudentDivisionAbb = $row['div_abb'];
                        $exStudentDivisionChatRoom = $row['student_chat_room'];
                        $hasExStudentDivisionChatRoom = $hasExStudentClassChatRoom;

                        if ($division->promoteDivisionToExStudentBatch($schoolDivId)) {
                            $exStudentDivisionId = $exStudent->createExStudentDivision($schoolId, $exStudentSchoolClassId, $exStudentDivisionName, $exStudentDivisionHasImage,
                                $exStudentDivisionImageLink, $exStudentDivisionAbb, $exStudentDivisionChatRoom,
                                $userPrimeId, $userAccountId, $userSubAccountType, $hasExStudentDivisionChatRoom,
                                $isPromoted);

                            if (is_bool($exStudentDivisionId)) {
                                /*Do nothing*/
                            } else {
                                $division->setIsPromotedToExStudentFromSchoolDivId(1, $schoolDivId);

                                $queryListOfDivisionStudents = "select prime_id, student_id, user_sub_account_type,
                                student_has_image,student_image_link,student_first_name,student_middle_name,
                                student_last_name,student_abb, student_email_address, student_phone_number,
                                student_activate_app, student_receive_sms_notification,date_of_birth,student_sex, skype_id
                                from prime_students where is_deleted = $isDeleted and school_div_id = $schoolDivId 
                                order by date_created;";
                                $resultListOfDivisionStudents = mysqli_query($this->con, $queryListOfDivisionStudents);
                                while ($row = mysqli_fetch_array($resultListOfDivisionStudents)) {
                                    $studentUserPrimeId = $row['prime_id'];
                                    $studentUserAccountId = $row['student_id'];
                                    $studentUserSubAccountType = $row['user_sub_account_type'];
                                    $studentUserUserId = $user->getUserIdFromPrimeId($studentUserPrimeId);
                                    $userIsPrime = true;

                                    $exStudentHasImage = $row['student_has_image'];
                                    $exStudentImageLink = $row['student_image_link'];
                                    $exStudentFirstName = $row['student_first_name'];
                                    $exStudentMiddleName = $row['student_middle_name'];
                                    $exStudentLastName = $row['student_last_name'];
                                    $exStudentAbb = $row['student_abb'];
                                    $exStudentEmailAddress = $row['student_email_address'];
                                    $exStudentPhoneNumber = $row['student_phone_number'];
                                    $exStudentActivateApp = $row['student_activate_app'];
                                    $exStudentReceiveSmsNotification = $row['student_receive_sms_notification'];
                                    $dateOfBirth = $row['date_of_birth'];
                                    $exStudentSex = $row['student_sex'];
                                    $skypeId  = $row['skype_id'];

                                    $student->promoteStudentToExStudent($studentUserPrimeId, $studentUserAccountId, $studentUserSubAccountType,
                                        $studentUserUserId, $userIsPrime);

                                    $exStudent->createExStudent($schoolId, $exStudentHasImage, $exStudentImageLink, $exStudentFirstName,
                                        $exStudentMiddleName, $exStudentLastName, $exStudentAbb, $exStudentEmailAddress,
                                        $exStudentPhoneNumber, $exStudentActivateApp, $exStudentReceiveSmsNotification,
                                        $dateOfBirth, $exStudentSex, $exStudentSchoolClassId, $exStudentDivisionId,
                                        $userPrimeId, $userAccountId, $userSubAccountType, $skypeId);
                                }
                            }
                        }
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

    public function updateExStudentClass($schoolId, $exStudentClassId, $exStudentClassName,
                                         $exStudentClassHasImage, $exStudentClassImageLink, $exStudentClassAbb,
                                         $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType,
                                         $hasExStudentClassChatRoom)
    {
        try {
            $stmt = $this->con->prepare("UPDATE ex_student_class SET class_name = ?, class_has_image = ?,
            class_image_link = ?,class_abb = ?, is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
            created_by_user_sub_account_type = ?,date_modified = ?,has_ex_student_class_chat_room = ? WHERE ex_student_class.ex_student_class_id = ?;");
            $chat = new chat();
            $currentHasExStudentClassChatRoom = $this->getHasExStudentChatRoomFromExStudentClassId($exStudentClassId);
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("sissiiissii", $exStudentClassName, $exStudentClassHasImage, $exStudentClassImageLink,
                $exStudentClassAbb, $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified,
                $hasExStudentClassChatRoom, $exStudentClassId);


            if ($stmt->execute()) {
                $stmt->close();

                if ($currentHasExStudentClassChatRoom > 0) {
                    if ($hasExStudentClassChatRoom > 0) {
                        /* Do nothing */
                    } else {
                        /* Turn off chat */
                        $chatType = "fixed_ex_student_class";
                        if ($chat->checkIfExStudentSchoolClassChatExistsFromExStudentSchoolClassIdAndChatType($exStudentClassId, $chatType)) {
                            $chatId = $chat->getChatIdOfFixedChatFromExStudentSchoolClassIdAndChatType($exStudentClassId, $chatType);
                            $isDeleted = 1;
                            if ($chat->setIsDeletedFromChatId($isDeleted, $chatId)) {
                                $chat->notifyChatUsersOfChatDeletedFromChatId($chatId, $schoolId);
                            }
                        }
                    }
                } else {
                    if ($hasExStudentClassChatRoom > 0) {
                        $chatType = "fixed_ex_student_class";
                        if ($chat->checkIfExStudentSchoolClassChatExistsFromExStudentSchoolClassIdAndChatType($exStudentClassId, $chatType)) {
                            $chatId = $chat->getChatIdOfFixedChatFromExStudentSchoolClassIdAndChatType($exStudentClassId, $chatType);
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
                            $chatTitle = "Ex Students of " . $exStudentClassName;
                            $chatType = "fixed_ex_student_class";
                            $chatDescription = "";
                            $chatImageLink = $exStudentClassImageLink;
                            $addUsers = true;
                            $exStudentClassChatRoom = $this->getExStudentClassChatRoomFromExStudentSchoolClassId($exStudentClassId);
                            $chat->createFixedSchoolClassExStudentsChat($schoolId, $exStudentClassId, $exStudentClassChatRoom, $chatTitle,
                                $chatType, $chatDescription, $chatImageLink, $addUsers,
                                $userPrimeId, $userAccountId, $userSubAccountType);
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

    public function createExStudentApplication($guestSchoolId, $userId, $exStudentApplicationHasImage,
                                               $exStudentApplicationImageLink, $exStudentApplicationHasText,
                                               $exStudentApplicationText, $exStudentClassId, $exStudentDivisionId)
    {
        $exStudent = new exStudent();
        $school = new school();
        $schoolId = $school->getSchoolIdFromGuestSchoolId($guestSchoolId);
        try {
            $stmt = $this->con->prepare("INSERT INTO ex_student_application (school_id, user_id, is_approved, is_rejected, has_text,
            has_image, text, image_link, reason_rejected, is_deleted, date_created, date_modified, ex_student_class_id ,ex_student_division_id) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;
            $isApproved = 0;
            $isRejected = 0;
            $reasonRejected = "";

            $exStudentClassName = $exStudent->getExStudentClassNameFromExStudentClassId($exStudentClassId);
            $exStudentBatchName = $exStudent->getExStudentDivisionNameFromExStudentDivisionId($exStudentDivisionId);

            $stmt->bind_param("iiiiiisssissii", $schoolId, $userId, $isApproved, $isRejected, $exStudentApplicationHasText,
                $exStudentApplicationHasImage, $exStudentApplicationText, $exStudentApplicationImageLink, $reasonRejected, $isDeleted,
                $dateCreated, $dateCreated, $exStudentClassId, $exStudentDivisionId);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $stmt->close();
                $this->notifySchoolAdminOfExStudentApplicationRequest($userId, $schoolId, $exStudentClassName, $exStudentBatchName);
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

    private function getIsDeletedFromExStudentApplicationId($exStudentApplicationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM ex_student_application WHERE ex_student_application_id = ?;");
            $stmt->bind_param("i", $exStudentApplicationId);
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

    private function getIsApprovedFromExStudentApplicationId($exStudentApplicationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_approved FROM ex_student_application WHERE ex_student_application_id = ?;");
            $stmt->bind_param("i", $exStudentApplicationId);
            if ($stmt->execute()) {
                $stmt->bind_result($isApproved);
                $stmt->fetch();
                $stmt->close();
                return $isApproved;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getIsRejectedFromExStudentApplicationId($exStudentApplicationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_rejected FROM ex_student_application WHERE ex_student_application_id = ?;");
            $stmt->bind_param("i", $exStudentApplicationId);
            if ($stmt->execute()) {
                $stmt->bind_result($isRejected);
                $stmt->fetch();
                $stmt->close();
                return $isRejected;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsApprovedFromExStudentApplicationId($isApproved, $exStudentApplicationId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE ex_student_application SET is_approved = ?,date_modified = ? 
            WHERE ex_student_application.ex_student_application_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isApproved, $dateModified, $exStudentApplicationId);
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

    private function getUserIdFromFromExStudentApplicationId($exStudentApplicationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_id FROM ex_student_application WHERE ex_student_application_id = ?;");
            $stmt->bind_param("i", $exStudentApplicationId);
            if ($stmt->execute()) {
                $stmt->bind_result($userId);
                $stmt->fetch();
                $stmt->close();
                return $userId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setIsRejectedFromExStudentApplicationId($isRejected, $exStudentApplicationId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE ex_student_application SET is_rejected = ?,date_modified = ? 
            WHERE ex_student_application.ex_student_application_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isRejected, $dateModified, $exStudentApplicationId);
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

    private function setReasonRejectedFromExStudentApplicationId($reasonRejected, $exStudentApplicationId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE ex_student_application SET reason_rejected = ?,date_modified = ? 
            WHERE ex_student_application.ex_student_application_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $reasonRejected, $dateModified, $exStudentApplicationId);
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

    private function getNumberOfNonDeletedExStudentsInDivisionFromDivisionId($exStudentDivisionId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT ex_student_division_id FROM prime_ex_students WHERE ex_student_division_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $exStudentDivisionId, $isDeleted);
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

    private function getNumberOfNonDeletedExStudentDivisionsFromExStudentClassId($exStudentClassId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT ex_student_class_id FROM ex_student_division 
            WHERE ex_student_class_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $exStudentClassId, $isDeleted);
            if ($stmt->execute()) {
                $stmt->store_result();
                $numberOfDivisions = $stmt->num_rows;
                $stmt->close();
                return $numberOfDivisions;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getNumberOfNonDeletedExStudentsInClassFromClassId($exStudentClassId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT ex_student_id FROM prime_ex_students 
            WHERE ex_student_class_id = ? AND is_deleted = ?;");
            $stmt->bind_param("ii", $exStudentClassId, $isDeleted);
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

    private function userExistsExStudentApplicationFromUserId($userId, $schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_application_id FROM ex_student_application WHERE user_id = ? AND school_id = ?;");
            $stmt->bind_param("ii", $userId, $schoolId);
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

    private function getExStudentApplicationIdFromUserId($userId, $schoolId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_application_id FROM ex_student_application WHERE user_id = ? AND school_id = ?;");
            $stmt->bind_param("ii", $userId, $schoolId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentApplicationId);
                $stmt->fetch();
                $stmt->close();
                return $exStudentApplicationId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getHasExStudentChatRoomFromExStudentClassId($exStudentClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_ex_student_class_chat_room FROM ex_student_class WHERE ex_student_class_id = ?;");
            $stmt->bind_param("i", $exStudentClassId);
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

    public function getHasExStudentChatRoomFromExStudentDivisionId($exStudentDivisionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT has_ex_student_division_chat_room FROM ex_student_division WHERE ex_student_division_id = ?;");
            $stmt->bind_param("i", $exStudentDivisionId);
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

    private function getExStudentClassChatRoomFromExStudentSchoolClassId($exStudentClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_class_chat_room FROM ex_student_class WHERE ex_student_class_id = ?;");
            $stmt->bind_param("i", $exStudentClassId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentClassChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $exStudentClassChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getExStudentDivisionChatRoomFromExStudentSchoolDivisionId($exStudentDivisionId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_division_chat_room FROM ex_student_division WHERE ex_student_division_id = ?;");
            $stmt->bind_param("i", $exStudentDivisionId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentDivisionChatRoom);
                $stmt->fetch();
                $stmt->close();
                return $exStudentDivisionChatRoom;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getExStudentHasImageFromExStudentId($exStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_has_image FROM prime_ex_students WHERE ex_student_id = ?;");
            $stmt->bind_param("i", $exStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentHasImage);
                $stmt->fetch();
                $stmt->close();
                return $exStudentHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getExStudentImageFromExStudentId($exStudentId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_image_link FROM prime_ex_students WHERE ex_student_id = ?;");
            $stmt->bind_param("i", $exStudentId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentImageLink);
                $stmt->fetch();
                $stmt->close();
                return $exStudentImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfUserPrimeIdExistsNonDeletedInPrimeExStudents($userPrimeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT ex_student_id FROM prime_ex_students WHERE user_prime_id = ? 
            AND is_deleted = ?;");
            $stmt->bind_param("ii", $userPrimeId, $isDeleted);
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

    public function setContactsSetFromExStudentId($contactsSet, $exStudentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_ex_students SET contacts_set = ?, 
            date_modified = ? WHERE ex_student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $contactsSet, $dateModified, $exStudentId);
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

    private function setExStudentClassIdFromExStudentId($exStudentClassId, $exStudentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_ex_students SET ex_student_class_id = ?, 
            date_modified = ? WHERE ex_student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $exStudentClassId, $dateModified, $exStudentId);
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

    private function setExStudentDivIdFromExStudentId($exStudentDivisionId, $exStudentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_ex_students SET ex_student_division_id = ?, 
            date_modified = ? WHERE ex_student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $exStudentDivisionId, $dateModified, $exStudentId);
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

    private function notifyAllExStudentDivisionStudentsOfNewExStudentAddition($exStudentId, $schoolId,
                                                                              $exStudentFirstName, $exStudentLastName,
                                                                              $exStudentDivisionId)
    {
        $user = new user();
        $school = new school();
        $typeId = "new_ex_student_addition";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $hasImage = $this->getExStudentHasImageFromExStudentId($exStudentId);

        if ($hasImage > 0) {
            $imageLink = $this->getExStudentImageFromExStudentId($exStudentId);
        } else {
            $imageLink = "";
        }

        $exStudentDivisionName = $this->getExStudentDivisionNameFromExStudentDivisionId($exStudentDivisionId);

        $contentTitle = $exStudentFirstName . " " . $exStudentLastName . " has just joined " . $schoolTitle . " as an alumina - New alumina addition";
        $contentText = "Division - " . $exStudentDivisionName;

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
        $queryListOfSchoolExStudent = "select user_prime_id, ex_student_id, user_sub_account_type 
        from prime_ex_students where is_deleted = $isDeleted 
        and ex_student_division_id = $exStudentDivisionId order by date_created;";
        $resultListOfSchoolExStudent = mysqli_query($this->con, $queryListOfSchoolExStudent);
        while ($row = mysqli_fetch_array($resultListOfSchoolExStudent)) {
            $exStudentUserPrimeId = $row['user_prime_id'];
            $exStudentUserAccountId = $row['ex_student_id'];
            $exStudentUserSubAccountType = $row['user_sub_account_type'];
            $exStudentUserUserId = $user->getUserIdFromPrimeId($exStudentUserPrimeId);
            $userIsPrime = true;

            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $exStudentUserUserId,
                $userIsPrime, $exStudentUserPrimeId, $exStudentUserAccountId,
                $exStudentUserSubAccountType);
        }
    }

    private function notifyUserOfExStudentApplicationRejected($schoolId, $userId, $reasonRejected)
    {
        $school = new school();
        $typeId = "alumina_application_request";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = "You application to become an alumina of the school " . $schoolTitle .
            ". has been rejected.\nPlease review the reasons given - Alumina application request";
        $contentText = "Reason - " . $reasonRejected;

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $imageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $guestUserPrimeId = 0;
        $guestUserAccountId = 0;
        $guestUserSubAccountType = "Guest";
        $guestUserUserId = $userId;
        $userIsPrime = false;

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $guestUserUserId,
            $userIsPrime, $guestUserPrimeId, $guestUserAccountId,
            $guestUserSubAccountType);
    }

    private function notifyUserOfExStudentApplicationApproval($schoolId, $userId)
    {
        $school = new school();
        $typeId = "alumina_application_request";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $hasImage = $school->getPrimeSchoolHasImage($schoolId);

        if ($hasImage > 0) {
            $imageLink = $school->getPrimeSchoolImage($schoolId);
        } else {
            $imageLink = "";
        }

        $contentTitle = "You application to become an alumina of the school " . $schoolTitle . ". has been approved - Alumina application request";
        $contentText = "Your alumina account has been created. Please logout and login in with the same google email id and you should be able to login to the ex-student section. 
        \nIf you face any difficulty please contact us immediately.";

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($hasImage > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $imageLink;
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $guestUserPrimeId = 0;
        $guestUserAccountId = 0;
        $guestUserSubAccountType = "Guest";
        $guestUserUserId = $userId;
        $userIsPrime = false;

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $guestUserUserId,
            $userIsPrime, $guestUserPrimeId, $guestUserAccountId,
            $guestUserSubAccountType);
    }

    private function notifySchoolAdminOfExStudentApplicationRequest($userId, $schoolId, $exStudentClassName,
                                                                    $exStudentBatchName)
    {
        $user = new user();
        $school = new school();
        $typeId = "alumina_application_request";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $hasImage = 1;

        if ($hasImage > 0) {
            $imageLink = $user->getGoogleProfilePicFromUserId($userId);
        } else {
            $imageLink = "";
        }

        $userName = $user->getUserNameFromUserId($userId);

        $contentTitle = $userName . " has applied to become an alumina of the school for the year " . $exStudentClassName . " and batch of " . $exStudentBatchName .
            ". Please review the application - Alumina application request";
        $contentText = "";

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
        $queryListOfSchoolStaff = "select prime_id, school_admin_id, user_sub_account_type 
        from prime_school_admin where is_deleted = $isDeleted and school_id = $schoolId order by date_created;";
        $resultListOfSchoolStaff = mysqli_query($this->con, $queryListOfSchoolStaff);
        while ($row = mysqli_fetch_array($resultListOfSchoolStaff)) {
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
        $largeIconAbb = "Ex";
        $sendSms = false;

        $smsText = $contentText;

        $badgeNumber = 0;
        $launchActivity = "SplashActivity";
        $notificationChannelId = "casual";
        $lines = array();
        $groupTag = "ex_student";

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

    private function getExStudentNameFromExStudentId($exStudentId)
    {
        try {
            $exStudent = new exStudent();
            $exStudentFirstName = $exStudent->getFirstNameFromExStudentId($exStudentId);
            $exStudentLastName = $exStudent->getLastNameFromExStudentId($exStudentId);
            $exStudentMiddleName = substr($exStudent->getMiddleNameFromExStudentId($exStudentId), 0, 1);
            return $exStudentFirstName . " " . $exStudentLastName . " " . $exStudentMiddleName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getExStudentClassIdFromExStudentApplicationId($exStudentApplicationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_class_id FROM ex_student_application 
            WHERE ex_student_application_id = ?;");
            $stmt->bind_param("i", $exStudentApplicationId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentClassId);
                $stmt->fetch();
                $stmt->close();
                return $exStudentClassId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getExStudentDivisionIdFromExStudentApplicationId($exStudentApplicationId)
    {
        try {
            $stmt = $this->con->prepare("SELECT ex_student_division_id FROM ex_student_application 
            WHERE ex_student_application_id = ?;");
            $stmt->bind_param("i", $exStudentApplicationId);
            if ($stmt->execute()) {
                $stmt->bind_result($exStudentDivisionId);
                $stmt->fetch();
                $stmt->close();
                return $exStudentDivisionId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function exStudentApplicationRequirements($guestSchoolId)
    {
        try {
            $school = new school();
            $subscription = new subscription();

            $schoolIsPrime = $school->getIsPrimeFromGuestSchoolId($guestSchoolId);
            if ($schoolIsPrime > 0) {
                $schoolId = $school->getSchoolIdFromGuestSchoolId($guestSchoolId);

                $subscriptionClientId = $subscription->getSubscriptionClientIdFromSchoolId($schoolId);
                $hasAlumniManagement = $subscription->getHasAlumniManagementFromSubscriptionClientId($subscriptionClientId);

                if ($hasAlumniManagement > 0) {
                    $exStudentProofTitle = $school->getExStudentProofTitleFromSchoolId($schoolId);
                    $exStudentProofDescription = $school->getExStudentProofDescriptionFromSchoolId($schoolId);

                    $responseOverview = array(
                        '1' => $exStudentProofTitle,
                        '2' => $exStudentProofDescription
                    );
                }

                if (isset($responseOverview)) {
                    return $responseOverview;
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

    private function getSchoolClassIdFromExStudentClassId($exStudentClassId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_class_id FROM ex_student_year_school_class 
            WHERE ex_student_class_id = ?;");
            $stmt->bind_param("i", $exStudentClassId);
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

    public function selectSchoolExStudentClasses($selectId)
    {
        try {
            $isDeleted = 0;
            $responseListOfExStudentClasses = array();

            $queryListOfExStudentClasses = "SELECT ex_student_class_id, class_name, class_has_image, class_image_link, 
            class_abb FROM ex_student_class where is_deleted = $isDeleted 
            and school_id = $selectId ORDER BY class_name ASC ;";

            $resultListOfExStudentClasses = mysqli_query($this->con, $queryListOfExStudentClasses);
            while ($row = mysqli_fetch_array($resultListOfExStudentClasses)) {
                $exStudentSchoolClassId = $row['ex_student_class_id'];
                $exStudentSchoolClassTitle = $row['class_name'];
                $exStudentSchoolClassHasImage = $row['class_has_image'];
                $exStudentSchoolClassImageLink = $row['class_image_link'];
                $exStudentSchoolClassAbb = $row['class_abb'];
                $exStudentSchoolClassDescription = "";

                array_push($responseListOfExStudentClasses, array(
                    '1' => $exStudentSchoolClassId,
                    '2' => $exStudentSchoolClassTitle,
                    '3' => $exStudentSchoolClassDescription,
                    '4' => $exStudentSchoolClassHasImage,
                    '5' => $exStudentSchoolClassImageLink,
                    '6' => $exStudentSchoolClassAbb
                ));
            }

            if (isset($responseListOfExStudentClasses)) {
                return $responseListOfExStudentClasses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllExStudentClasses()
    {
        try {
            $isDeleted = 0;
            $responseListOfExStudentClasses = array();

            $queryListOfExStudentClasses = "SELECT ex_student_class_id, class_name, class_has_image, class_image_link, 
            class_abb FROM ex_student_class where is_deleted = $isDeleted 
            ORDER BY class_name ASC ;";

            $resultListOfExStudentClasses = mysqli_query($this->con, $queryListOfExStudentClasses);
            while ($row = mysqli_fetch_array($resultListOfExStudentClasses)) {
                $exStudentSchoolClassId = $row['ex_student_class_id'];
                $exStudentSchoolClassTitle = $row['class_name'];
                $exStudentSchoolClassHasImage = $row['class_has_image'];
                $exStudentSchoolClassImageLink = $row['class_image_link'];
                $exStudentSchoolClassAbb = $row['class_abb'];
                $exStudentSchoolClassDescription = "";

                array_push($responseListOfExStudentClasses, array(
                    '1' => $exStudentSchoolClassId,
                    '2' => $exStudentSchoolClassTitle,
                    '3' => $exStudentSchoolClassDescription,
                    '4' => $exStudentSchoolClassHasImage,
                    '5' => $exStudentSchoolClassImageLink,
                    '6' => $exStudentSchoolClassAbb
                ));
            }

            if (isset($responseListOfExStudentClasses)) {
                return $responseListOfExStudentClasses;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectSchoolExStudentDivisions($selectId)
    {
        try {
            $isDeleted = 0;
            $responseListOfDivisions = array();

            $queryListOfDivisions = "SELECT ex_student_division_id, division_name, division_has_image, 
            division_image_link, division_abb FROM ex_student_division where is_deleted = $isDeleted 
            and school_id = $selectId ORDER BY date_created DESC;";
            $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
            while ($row = mysqli_fetch_array($resultListOfDivisions)) {
                $schoolDivId = $row['ex_student_division_id'];
                $divisionName = $row['division_name'];
                $divisionHasImage = $row['division_has_image'];
                $divisionImageLink = $row['division_image_link'];
                $divisionAbb = $row['division_abb'];
                $divisionDescription = "";

                array_push($responseListOfDivisions, array(
                    '1' => $schoolDivId,
                    '2' => $divisionName,
                    '3' => $divisionDescription,
                    '4' => $divisionHasImage,
                    '5' => $divisionImageLink,
                    '6' => $divisionAbb
                ));
            }

            if (isset($responseListOfDivisions)) {
                return $responseListOfDivisions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectExStudentClassExStudentDivisions($selectId)
    {
        try {
            $isDeleted = 0;
            $responseListOfDivisions = array();

            $queryListOfDivisions = "SELECT ex_student_division_id, division_name, division_has_image, 
            division_image_link, division_abb FROM ex_student_division where is_deleted = $isDeleted 
            and ex_student_class_id = $selectId ORDER BY date_created DESC;";
            $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
            while ($row = mysqli_fetch_array($resultListOfDivisions)) {
                $schoolDivId = $row['ex_student_division_id'];
                $divisionName = $row['division_name'];
                $divisionHasImage = $row['division_has_image'];
                $divisionImageLink = $row['division_image_link'];
                $divisionAbb = $row['division_abb'];
                $divisionDescription = "";

                array_push($responseListOfDivisions, array(
                    '1' => $schoolDivId,
                    '2' => $divisionName,
                    '3' => $divisionDescription,
                    '4' => $divisionHasImage,
                    '5' => $divisionImageLink,
                    '6' => $divisionAbb
                ));
            }

            if (isset($responseListOfDivisions)) {
                return $responseListOfDivisions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function selectAllExStudentDivisions()
    {
        try {
            $isDeleted = 0;
            $queryListOfDivisions = "SELECT ex_student_division_id, division_name, division_has_image, 
            division_image_link, division_abb FROM ex_student_division where is_deleted = $isDeleted 
            ORDER BY date_created DESC;";
            $responseListOfDivisions = array();

            $resultListOfDivisions = mysqli_query($this->con, $queryListOfDivisions);
            while ($row = mysqli_fetch_array($resultListOfDivisions)) {
                $schoolDivId = $row['ex_student_division_id'];
                $divisionName = $row['division_name'];
                $divisionHasImage = $row['division_has_image'];
                $divisionImageLink = $row['division_image_link'];
                $divisionAbb = $row['division_abb'];
                $divisionDescription = "";

                array_push($responseListOfDivisions, array(
                    '1' => $schoolDivId,
                    '2' => $divisionName,
                    '3' => $divisionDescription,
                    '4' => $divisionHasImage,
                    '5' => $divisionImageLink,
                    '6' => $divisionAbb
                ));
            }

            if (isset($responseListOfDivisions)) {
                return $responseListOfDivisions;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setExStudentEmailAddressFromExStudentId($exStudentEmailAddress, $exStudentId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_ex_students SET ex_student_email_address = ?, 
            date_modified = ? WHERE ex_student_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $exStudentEmailAddress, $dateModified, $exStudentId);
            if ($stmt->execute()) {
                $stmt->close();
                return true;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

