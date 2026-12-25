<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class schoolAdmin
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');
        require_once 'user.php';
        require_once 'school.php';
        require_once 'notifications.php';
        require_once 'settings.php';

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }

    public function getSchoolIdFromSchoolAdminId($userAccountId){
        try {
            $stmt = $this->con->prepare("select school_id from prime_school_admin where school_admin_id = ?;");
            $stmt->bind_param("i", $userAccountId);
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

    public function getUserSubAccountTypeFromSchoolAdminId($userAccountId){
        try {
            $stmt = $this->con->prepare("select user_sub_account_type from prime_school_admin where school_admin_id = ?;");
            $stmt->bind_param("i", $userAccountId);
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

    public function getSchoolAdminHasImageFromSchoolAdminId($userAccountId){
        try {
            $stmt = $this->con->prepare("select school_admin_has_image from prime_school_admin where school_admin_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminHasImage);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolAdminImageLinkFromSchoolAdminId($userAccountId){
        try {
            $stmt = $this->con->prepare("select school_admin_image_link from prime_school_admin where school_admin_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminImageLink);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolAdminFirstNameFromSchoolAdminId($userAccountId){
        try {
            $stmt = $this->con->prepare("select school_admin_first_name from prime_school_admin where school_admin_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminFirstName);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminFirstName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolAdminMiddleNameFromSchoolAdminId($userAccountId){
        try {
            $stmt = $this->con->prepare("select school_admin_middle_name from prime_school_admin where school_admin_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminMiddleName);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminMiddleName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolAdminLastNameFromSchoolAdminId($userAccountId){
        try {
            $stmt = $this->con->prepare("select school_admin_last_name from prime_school_admin where school_admin_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminLastName);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminLastName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolAdminNameFromSchoolAdminId($userAccountId){
        try {
            $schoolAdminFirstName = $this->getSchoolAdminFirstNameFromSchoolAdminId($userAccountId);
            $schoolAdminLastName = $this->getSchoolAdminLastNameFromSchoolAdminId($userAccountId);
            $schoolAdminMiddleName = substr($this->getSchoolAdminFirstNameFromSchoolAdminId($userAccountId), 0, 1);

            return $schoolAdminFirstName." ".$schoolAdminMiddleName." ".$schoolAdminLastName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolAdminFullNameFromSchoolAdminId($userAccountId){
        try {
            $schoolAdminFirstName = $this->getSchoolAdminFirstNameFromSchoolAdminId($userAccountId);
            $schoolAdminLastName = $this->getSchoolAdminLastNameFromSchoolAdminId($userAccountId);
            $schoolAdminMiddleName = $this->getSchoolAdminFirstNameFromSchoolAdminId($userAccountId);

            return $schoolAdminFirstName." ".$schoolAdminMiddleName." ".$schoolAdminLastName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolAdminAbbFromSchoolAdminId($userAccountId){
        try {
            $stmt = $this->con->prepare("select school_admin_abb from prime_school_admin where school_admin_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminAbb);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolAdminEmailAddressFromSchoolAdminId($userAccountId){
        try {
            $stmt = $this->con->prepare("select school_admin_email_address from prime_school_admin where school_admin_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminEmailAddress);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminEmailAddress;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolAdminPhoneNumberFromSchoolAdminId($userAccountId){
        try {
            $stmt = $this->con->prepare("select school_admin_phone_number from prime_school_admin where school_admin_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminPhoneNumber);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminPhoneNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolAdminLocalAddressFromSchoolAdminId($userAccountId){
        try {
            $stmt = $this->con->prepare("select school_admin_local_address from prime_school_admin where school_admin_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminLocalAddress);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminLocalAddress;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolAdminIdFromUserPrimeId($primeId)
    {
        try {
            $stmt = $this->con->prepare("select school_admin_id from prime_school_admin where prime_id  = ?;");
            $stmt->bind_param("i", $primeId);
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

    public function getSchoolAdminProfile($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("select school_admin_id, user_sub_account_type,school_id,
            school_admin_first_name,school_admin_middle_name,school_admin_last_name,school_admin_abb,school_admin_has_image,school_admin_image_link,
            school_admin_phone_number,school_admin_email_address,school_admin_receive_sms_notification, school_admin_job_title 
            from prime_school_admin where prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminId,$userSubAccountType,$schoolId,
                    $schoolAdminFirstName,$schoolAdminMiddleName,$schoolAdminLastName,$schoolAdminAbb,$schoolAdminHasImage,
                    $schoolAdminImageLink,$schoolAdminPhoneNumber,$schoolAdminEmailAddress,$schoolAdminReceiveSmsNotification,
                    $schoolAdminJobTitle);
                $stmt->fetch();
                $user = array();
                $user["user_prime_id"] = (int) $userPrimeId;
                $user["school_admin_id"] = (int) $schoolAdminId;
                $user["user_sub_account_type"] = (string)$userSubAccountType;
                $user["school_id"] = (int) $schoolId;
                $user["school_admin_first_name"] = (string)$schoolAdminFirstName;
                $user["school_admin_middle_name"] = (string)$schoolAdminMiddleName;
                $user["school_admin_last_name"] = (string)$schoolAdminLastName;
                $user["school_admin_abb"] = (string)$schoolAdminAbb;
                $user["school_admin_has_image"] = (int) $schoolAdminHasImage;
                $user["school_admin_image_link"] = (string)$schoolAdminImageLink;
                $user["school_admin_phone_number"] = (string)$schoolAdminPhoneNumber;
                $user["school_admin_email_address"] = (string)$schoolAdminEmailAddress;
                $user["school_admin_receive_sms_notification"] = (int) $schoolAdminReceiveSmsNotification;
                $user["school_admin_job_title"] = (string)$schoolAdminJobTitle;

                $settings = new settings();
                $settings->initializeSchoolAdminSettings($schoolAdminId);

                $stmt->close();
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

    public function createSchoolAdmin($schoolId,$schoolAdminHasImage,$schoolAdminImageLink,$schoolAdminFirstName,$schoolAdminMiddleName,
                                      $schoolAdminLastName,$schoolAdminAbb,$schoolAdminJobTitle,$schoolAdminEmailAddress,$schoolAdminPhoneNumber,$schoolAdminActivateApp,
                                      $schoolAdminReceiveSmsNotification,$schoolAdminLocalAddress,$dateOfBirth,$schoolAdminSex,
                                      $userPrimeId,$userAccountId,$userSubAccountType,$skypeId)
    {
        $user = new user();
        /* Check user exists from email */
        if ($user->userExistFromEmailId($schoolAdminEmailAddress)) {
            /* User exists from email */
            $userId = $user->getUserIdFromEmailId($schoolAdminEmailAddress);
            if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                /* User is prime with this school*/
                $schoolAdminUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                $isUserDeleted = $user->getIsDeletedFromUserPrimeId($schoolAdminUserPrimeId);
                if ($isUserDeleted > 0) {
                    $isUserDeleted = 0;
                    /* Un delete user if deleted in Users table*/
                    $user->setIsDeletedFromUserPrimeId($isUserDeleted, $schoolAdminUserPrimeId);
                    $isSchoolAdmin = 0;
                } else {
                    $isSchoolAdmin = $user->getNonDeletedIsSchoolAdminFromUserPrimeId($schoolAdminUserPrimeId);
                }

                if ($isSchoolAdmin > 0) {
                    /*Two staff cannot have the same email id*/
                    return false;
                }
            } else {
                /* Create prime user with this school*/
                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";
                $schoolAdminUserSubAccountType = "SchoolAdmin";

                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $schoolAdminUserSubAccountType, $schoolAdminUserSubAccountType, $schoolAdminAbb,
                    $schoolAdminFirstName, $schoolAdminMiddleName, $schoolAdminLastName, $schoolAdminSex,$schoolId,
                    $dateOfBirth, $schoolAdminHasImage, $schoolAdminImageLink,
                    $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $schoolAdminUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            }
        }else {
            $name = $schoolAdminFirstName . " " . $schoolAdminMiddleName . " " . $schoolAdminLastName;
            $countryCode = "in";
            $deviceType = "NA";
            $appUserVersion = 0;

            if ($schoolAdminHasImage) {
                $userGoogleProfilePic = $schoolAdminImageLink;
            } else {
                $userGoogleProfilePic = "";
            }

            if ($user->createNonInitializedUser($schoolAdminEmailAddress, $name, $schoolAdminPhoneNumber, $countryCode, $deviceType,
                $userGoogleProfilePic, $appUserVersion)
            ) {
                $userId = $user->getUserIdFromEmailId($schoolAdminEmailAddress);

                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";
                $schoolAdminUserSubAccountType = "SchoolAdmin";

                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $schoolAdminUserSubAccountType, $schoolAdminUserSubAccountType, $schoolAdminAbb,
                    $schoolAdminFirstName, $schoolAdminMiddleName, $schoolAdminLastName, $schoolAdminSex,$schoolId,
                    $dateOfBirth, $schoolAdminHasImage, $schoolAdminImageLink,
                    $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)) {
                    $schoolAdminUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }

        /* Create School Admin */
        try {
            $stmt = $this->con->prepare("INSERT INTO prime_school_admin (prime_id, user_sub_account_type, school_id, 
            school_admin_has_image, school_admin_image_link, school_admin_abb, school_admin_first_name, school_admin_middle_name, 
            school_admin_last_name, school_admin_email_address, school_admin_phone_number, school_admin_local_address,
            school_admin_receive_sms_notification, school_admin_activate_app, date_of_birth,school_admin_job_title,
            is_deleted, created_by_user_prime_id, created_by_user_account_id,created_by_user_sub_account_type, 
            date_created, date_modified, skype_id) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $schoolAdminUserSubAccountType = "SchoolAdmin";
            $dateOfBirth = new DateTime($dateOfBirth);
            $dateOfBirth = $dateOfBirth->format('Y-m-d');

            $stmt->bind_param("isiissssssssiissiiissss",
                $schoolAdminUserPrimeId, $schoolAdminUserSubAccountType,
                $schoolId, $schoolAdminHasImage, $schoolAdminImageLink,
                $schoolAdminAbb, $schoolAdminFirstName, $schoolAdminMiddleName, $schoolAdminLastName,$schoolAdminEmailAddress, $schoolAdminPhoneNumber,
                $schoolAdminLocalAddress, $schoolAdminReceiveSmsNotification, $schoolAdminActivateApp, $dateOfBirth, $schoolAdminJobTitle,$isDeleted, $userPrimeId,
                $userAccountId, $userSubAccountType, $dateCreated, $dateCreated, $skypeId);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $schoolAdminId = mysqli_insert_id($this->con);
                $this->notifyMainUserOfNewSchoolAdminCreation($schoolAdminId,$schoolId,$schoolAdminFirstName,$schoolAdminLastName,
                    $userPrimeId, $userAccountId, $userSubAccountType);
                $stmt->close();

                $settings = new settings();
                $settings->initializeSchoolAdminSettings($schoolAdminId);

                if ($schoolAdminActivateApp > 0) {
                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $user->sendFirstLoginInSchoolAdminWelcomeSmsAndEmail($schoolAdminId, $schoolId, $schoolAdminUserPrimeId, $schoolAdminUserSubAccountType,
                                                                  $schoolAdminFirstName, $schoolAdminLastName, $schoolTitle);
                }else{
                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    if ($schoolAdminReceiveSmsNotification > 0) {
                        $user->sendFirstLoginInSchoolAdminSmsWelcomeSms($schoolAdminId, $schoolId, $schoolAdminUserPrimeId, $schoolAdminUserSubAccountType,
                                                                  $schoolAdminFirstName, $schoolAdminLastName, $schoolTitle);
                    }
                }

                $this->notifyAllSchoolAdminsOfNewSchoolAdminAddition($schoolAdminId,$schoolId,$schoolAdminFirstName,$schoolAdminLastName,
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

    public function updateSchoolAdmin($schoolAdminId,$schoolAdminHasImage,$schoolAdminImageLink,$schoolAdminFirstName,$schoolAdminMiddleName,
                                      $schoolAdminLastName,$schoolAdminAbb,$schoolAdminJobTitle,$schoolAdminEmailAddress,$schoolAdminPhoneNumber,$schoolAdminActivateApp,
                                      $schoolAdminReceiveSmsNotification,$schoolAdminLocalAddress,$dateOfBirth,$schoolAdminSex,$isDeleted,
                                      $userPrimeId, $userAccountId, $userSubAccountType, $skypeId)
    {
        try {
            $user = new user;
            $schoolAdmin = new schoolAdmin();

            $currentSchoolAdminEmail = $this->getSchoolAdminEmailAddressFromSchoolAdminId($schoolAdminId);
            $schoolId = $this->getSchoolIdFromSchoolAdminId($schoolAdminId);
            $schoolAdminUserSubAccountType = $this->getUserSubAccountTypeFromSchoolAdminId($schoolAdminId);

            $currentSchoolAdminActivateApp = $this->getSchoolAdminActivateAppFromSchoolAdminId($schoolAdminId);
            $currentSchoolAdminReceiveSmsNotification = $this->getSchoolAdminReceiveSmsNotificationFromSchoolAdminId($schoolAdminId);

            $currentSchoolAdminIsDeleted = $this->getIsDeletedFromSchoolAdminId($schoolAdminId);
            if($currentSchoolAdminIsDeleted == 0){
                if($isDeleted > 0){
                    if($schoolAdmin->setIsDeletedFromSchoolAdminId($isDeleted,$schoolAdminId)){
                        $schoolAdminUserPrimeId = $schoolAdmin->getUserPrimeIdFromSchoolAdminId($schoolAdminId);
                        $user->checkIfUserPrimeIdExistsNonDeletedInAllAccountsIfDeleteUserPrimeId($schoolAdminUserPrimeId);
                        return true;
                    }else{
                        return false;
                    }
                }
            }

            if (strcasecmp($currentSchoolAdminEmail, $schoolAdminEmailAddress) == 0) {
                $schoolAdminUserPrimeId = $this->getSchoolAdminUserPrimeIdFromSchoolAdminId($schoolAdminId);

                $currentSchoolAdminSex = $user->getPrimeUserSex($schoolAdminUserPrimeId);
                if (strcasecmp($currentSchoolAdminSex, $schoolAdminSex) == 0) {
                    /* Do nothing */
                }else{
                    $user->setSexFromUserPrimeId($schoolAdminSex,$schoolAdminUserPrimeId);
                }

                $stmt = $this->con->prepare("UPDATE prime_school_admin SET user_sub_account_type = ?,
                school_admin_has_image = ?,school_admin_image_link = ?,school_admin_abb = ?,school_admin_first_name = ?,school_admin_middle_name = ?,
                school_admin_last_name = ?,school_admin_email_address = ?,school_admin_phone_number = ?,school_admin_local_address = ?,school_admin_receive_sms_notification = ?,
                school_admin_activate_app = ?,date_of_birth = ?,school_admin_job_title = ?,
                is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_sub_account_type = ?,date_modified = ?, skype_id = ? 
                WHERE prime_school_admin.school_admin_id = ?;");
                $dateModified = getServerTimeComplete();

                $dateOfBirth = new DateTime($dateOfBirth);
                $dateOfBirth = $dateOfBirth->format('Y-m-d');

                $stmt->bind_param("sissssssssiissiiisssi", $schoolAdminUserSubAccountType, $schoolAdminHasImage, $schoolAdminImageLink,
                    $schoolAdminAbb,$schoolAdminFirstName,$schoolAdminMiddleName,$schoolAdminLastName,$schoolAdminEmailAddress,$schoolAdminPhoneNumber,$schoolAdminLocalAddress,
                    $schoolAdminReceiveSmsNotification, $schoolAdminActivateApp,$dateOfBirth,$schoolAdminJobTitle,
                    $isDeleted, $userPrimeId, $userAccountId, $userSubAccountType, $dateModified, $skypeId, $schoolAdminId);
                if ($stmt->execute()) {
                    $stmt->close();
                    if($isDeleted > 0){
                        $this->notifySchoolAdminsOfSchoolAdminDeleted($schoolAdminId,$schoolId,$userPrimeId,
                            $userAccountId, $userSubAccountType);
                    }else{
                        $this->notifySchoolAdminOfSchoolAdminUpdated($schoolAdminId,$schoolId,$userPrimeId,
                            $userAccountId, $userSubAccountType);
                    }

                    if($currentSchoolAdminActivateApp > 0){
                        /* Do nothing */
                    }else{
                        if($schoolAdminActivateApp > 0){
                                $school = new school();
                                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                                $user->sendFirstLoginInSchoolAdminWelcomeSmsAndEmail($schoolAdminId, $schoolId, $schoolAdminUserPrimeId, $schoolAdminUserSubAccountType,
                                                                  $schoolAdminFirstName, $schoolAdminLastName, $schoolTitle);
                        }
                    }

                    if($currentSchoolAdminReceiveSmsNotification > 0){
                        /* Do nothing */
                    }else{
                        if($schoolAdminReceiveSmsNotification > 0){
                                $school = new school();
                                $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                                        $user->sendFirstLoginInSchoolAdminSmsWelcomeSms($schoolAdminId, $schoolId, $schoolAdminUserPrimeId, $schoolAdminUserSubAccountType,
                                                                  $schoolAdminFirstName, $schoolAdminLastName, $schoolTitle);
                        }
                    }

                    return true;
                }else {
                    $stmt->close();
                    return false;
                }
            }else {
                if ($user->userExistFromEmailId($schoolAdminEmailAddress)) {
                    $userId = $user->getUserIdFromEmailId($schoolAdminEmailAddress);
                    if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                        $schoolAdminUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                        $isUserDeleted = $user->getIsDeletedFromUserPrimeId($schoolAdminUserPrimeId);
                        if ($isUserDeleted > 0) {
                            $isUserDeleted = 0;
                            /* Un delete user if deleted in Users table*/
                            $user->setIsDeletedFromUserPrimeId($isUserDeleted, $schoolAdminUserPrimeId);
                            $isSchoolAdmin = 0;
                        } else {
                            $isSchoolAdmin = $user->getNonDeletedIsSchoolAdminFromUserPrimeId($schoolAdminUserPrimeId);
                        }

                        if ($isSchoolAdmin > 0) {
                            /*Two school admin cannot have the same email id*/
                            return false;
                        } else {
                            $this->setUserPrimeIdFromSchoolAdminId($schoolAdminUserPrimeId,$schoolAdminId);
                            $this->setSchoolAdminEmailAddressFromSchoolAdminId($schoolAdminEmailAddress, $schoolAdminId);

                            if($this->updateSchoolAdmin($schoolAdminId,$schoolAdminHasImage,$schoolAdminImageLink,$schoolAdminFirstName,$schoolAdminMiddleName,
                                $schoolAdminLastName,$schoolAdminAbb,$schoolAdminJobTitle,$schoolAdminEmailAddress,$schoolAdminPhoneNumber,$schoolAdminActivateApp,
                                $schoolAdminReceiveSmsNotification,$schoolAdminLocalAddress,$dateOfBirth,$schoolAdminSex,$isDeleted,
                                $userPrimeId, $userAccountId, $userSubAccountType,$skypeId)){
                                return true;
                            }else{
                                return false;
                            }
                        }
                    }else {
                        /* User is not prime just using guest id so make prime*/
                        $userHomeRectangleImageSet = 0;
                        $userHomeRectangleImageLink = "";
                        $userStatus = "";

                        /*Create Prime Account*/
                        if ($user->createNonInitializedUserPrime($userId, $schoolAdminUserSubAccountType, $schoolAdminUserSubAccountType, $schoolAdminAbb,
                            $schoolAdminFirstName, $schoolAdminMiddleName, $schoolAdminLastName, $schoolAdminSex, $schoolId, $dateOfBirth,
                            $schoolAdminHasImage, $schoolAdminImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)
                        ) {

                            $schoolAdminUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $this->setUserPrimeIdFromSchoolAdminId($schoolAdminUserPrimeId,$schoolAdminId);
                            $this->setSchoolAdminEmailAddressFromSchoolAdminId($schoolAdminEmailAddress, $schoolAdminId);

                            if($this->updateSchoolAdmin($schoolAdminId,$schoolAdminHasImage,$schoolAdminImageLink,$schoolAdminFirstName,$schoolAdminMiddleName,
                                $schoolAdminLastName,$schoolAdminAbb,$schoolAdminJobTitle,$schoolAdminEmailAddress,$schoolAdminPhoneNumber,$schoolAdminActivateApp,
                                $schoolAdminReceiveSmsNotification,$schoolAdminLocalAddress,$dateOfBirth,$schoolAdminSex,$isDeleted,
                                $userPrimeId, $userAccountId, $userSubAccountType,$skypeId)){
                                return true;
                            }else{
                                return false;
                            }
                        } else {
                            return false;
                        }
                    }
                }else {
                    $name = $schoolAdminFirstName . " " . $schoolAdminMiddleName . " " . $schoolAdminLastName;
                    $countryCode = "in";
                    $deviceType = "NA";
                    $appUserVersion = 0;

                    if ($schoolAdminHasImage) {
                        $userGoogleProfilePic = $schoolAdminImageLink;
                    } else {
                        $userGoogleProfilePic = "";
                    }

                    if ($user->createNonInitializedUser($schoolAdminEmailAddress, $name, $schoolAdminPhoneNumber, $countryCode, $deviceType,
                        $userGoogleProfilePic, $appUserVersion)) {
                        $userId = $user->getUserIdFromEmailId($schoolAdminEmailAddress);

                        $userHomeRectangleImageSet = 0;
                        $userHomeRectangleImageLink = "";
                        $userStatus = "";

                        /*Create Prime Account*/
                        if ($user->createNonInitializedUserPrime($userId, $schoolAdminUserSubAccountType, $schoolAdminUserSubAccountType, $schoolAdminAbb,
                            $schoolAdminFirstName, $schoolAdminMiddleName, $schoolAdminLastName, $schoolAdminSex, $schoolId, $dateOfBirth,
                            $schoolAdminHasImage, $schoolAdminImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)
                        ) {

                            $schoolAdminUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $this->setUserPrimeIdFromSchoolAdminId($schoolAdminUserPrimeId,$schoolAdminId);
                            $this->setSchoolAdminEmailAddressFromSchoolAdminId($schoolAdminEmailAddress, $schoolAdminId);

                            if($this->updateSchoolAdmin($schoolAdminId,$schoolAdminHasImage,$schoolAdminImageLink,$schoolAdminFirstName,$schoolAdminMiddleName,
                                $schoolAdminLastName,$schoolAdminAbb,$schoolAdminJobTitle,$schoolAdminEmailAddress,$schoolAdminPhoneNumber,$schoolAdminActivateApp,
                                $schoolAdminReceiveSmsNotification,$schoolAdminLocalAddress,$dateOfBirth,$schoolAdminSex,$isDeleted,
                                $userPrimeId, $userAccountId, $userSubAccountType,$skypeId)){
                                return true;
                            }else{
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
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfAllSchoolAdmins($isDeleted)
    {
        try {
            $user = new user();
            $school = new school();

            $responseListOfPrimeSchoolAdmins = array();
            $queryListOfPrimeSchoolAdmins = "select school_admin_id, school_id, prime_id, user_sub_account_type,
            school_admin_receive_sms_notification, school_admin_activate_app, school_admin_first_name,
            school_admin_middle_name, school_admin_last_name, school_admin_abb, school_admin_has_image,
            school_admin_image_link, school_admin_job_title, date_created 
            from prime_school_admin where is_deleted = $isDeleted order by date_created desc;";
            $resultListOfPrimeSchoolAdmins = mysqli_query($this->con, $queryListOfPrimeSchoolAdmins);
            while ($row = mysqli_fetch_array($resultListOfPrimeSchoolAdmins)) {
                $schoolAdminId = $row['school_admin_id'];
                $schoolId = $row['school_id'];
                $userPrimeId = $row['prime_id'];
                $userSubAccountType = $row['user_sub_account_type'];
                $schoolAdminReceiveSmsNotification = $row['school_admin_receive_sms_notification'];
                $schoolAdminActivateApp = $row['school_admin_activate_app'];

                $schoolAdminFirstName = $row['school_admin_first_name'];
                $schoolAdminMiddleName = $row['school_admin_middle_name'];
                $schoolAdminLastName = $row['school_admin_last_name'];
                $schoolAdminAbb = $row['school_admin_abb'];
                $schoolAdminHasImage = $row['school_admin_has_image'];
                $schoolAdminImageLink = $row['school_admin_image_link'];
                $schoolAdminJobTitle = $row['school_admin_job_title'];
                $dateCreated = $row['date_created'];

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }

                $dateCreatedTag = getTimeAgo($dateCreated);


                array_push($responseListOfPrimeSchoolAdmins, array(
                    '1' => $schoolAdminId,
                    '2' => $userSubAccountType,
                    '3' => $userIsOnline,
                    '4' => $schoolName,
                    '5' => $schoolAdminJobTitle,
                    '6' => $schoolAdminFirstName." ".$schoolAdminMiddleName." ".$schoolAdminLastName,
                    '7' => $schoolAdminAbb,
                    '8' => $schoolAdminHasImage,
                    '9' => $schoolAdminImageLink,
                    'a' => $schoolAdminReceiveSmsNotification,
                    'b' => $schoolAdminActivateApp,
                    'c' => $dateCreatedTag
                ));
            }

            if (isset($responseListOfPrimeSchoolAdmins)) {
                return $responseListOfPrimeSchoolAdmins;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolSchoolAdmins($isDeleted, $selectId)
    {
        try {
            $queryListOfPrimeSchoolAdmins = "select school_admin_id,prime_id,school_admin_abb,
            school_admin_has_image,school_admin_image_link,school_admin_phone_number,
            school_admin_email_address,school_admin_job_title
            from prime_school_admin where school_id = $selectId and
            is_deleted = $isDeleted order by date_created desc;";
            $responseListOfPrimeSchoolAdmins = array();
            $user = new user();
            $schoolAdmin = new schoolAdmin();
            
            $resultListOfPrimeSchoolAdmins = mysqli_query($this->con, $queryListOfPrimeSchoolAdmins);
            while ($row = mysqli_fetch_array($resultListOfPrimeSchoolAdmins)) {
                $schoolAdminId = $row['school_admin_id'];
                $userPrimeId = $row['prime_id'];
                $schoolAdminAbb = $row['school_admin_abb'];
                $schoolAdminHasImage = $row['school_admin_has_image'];
                $schoolAdminImageLink = $row['school_admin_image_link'];
                $schoolAdminPhoneNumber = $row['school_admin_phone_number'];
                $schoolAdminEmailAddress = $row['school_admin_email_address'];
                $schoolAdminJobTitle = $row['school_admin_job_title'];

                $schoolAdminUserName = $schoolAdmin->getSchoolAdminNameFromSchoolAdminId($schoolAdminId);

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }

                array_push($responseListOfPrimeSchoolAdmins, array(
                    '1' => $schoolAdminId,
                    '2' => $schoolAdminUserName,
                    '3' => $schoolAdminPhoneNumber,
                    '4' => $schoolAdminEmailAddress,
                    '5' => $schoolAdminAbb,
                    '6' => $schoolAdminJobTitle,
                    '7' => $schoolAdminHasImage,
                    '8' => $schoolAdminImageLink,
                    '9' => $userIsOnline
                ));
            }

            if (isset($responseListOfPrimeSchoolAdmins)) {
                return $responseListOfPrimeSchoolAdmins;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIndividualSchoolAdmin($schoolAdminId)
    {
        try {
            $user = new user();
            $school = new school();
            $schoolAdmin = new schoolAdmin();

            $responseListOfPrimeSchoolAdmins = array();

            $queryListOfPrimeSchoolAdmins = "select school_admin_id, school_id, is_deleted, user_sub_account_type,
            school_admin_receive_sms_notification, school_admin_activate_app, school_admin_first_name, school_admin_middle_name,
            school_admin_last_name, school_admin_abb, school_admin_has_image, school_admin_image_link, school_admin_phone_number,
            school_admin_email_address, school_admin_local_address, school_admin_job_title, created_by_user_prime_id,
            created_by_user_account_id, created_by_user_sub_account_type, date_created, date_modified, skype_id, date_of_birth
            from prime_school_admin where school_admin_id = $schoolAdminId limit 1;";

            $resultListOfPrimeSchoolAdmins = mysqli_query($this->con, $queryListOfPrimeSchoolAdmins);
            while ($row = mysqli_fetch_array($resultListOfPrimeSchoolAdmins)) {
                $schoolAdminId = $row['school_admin_id'];
                $schoolId = $row['school_id'];
                $isDeleted = $row['is_deleted'];
                $userSubAccountType = $row['user_sub_account_type'];
                $schoolAdminReceiveSmsNotification = $row['school_admin_receive_sms_notification'];
                $schoolAdminActivateApp = $row['school_admin_activate_app'];

                $schoolAdminFirstName = $row['school_admin_first_name'];
                $schoolAdminMiddleName = $row['school_admin_middle_name'];
                $schoolAdminLastName = $row['school_admin_last_name'];
                $schoolAdminAbb = $row['school_admin_abb'];
                $schoolAdminHasImage = $row['school_admin_has_image'];
                $schoolAdminImageLink = $row['school_admin_image_link'];
                $schoolAdminPhoneNumber = $row['school_admin_phone_number'];
                $schoolAdminEmailAddress = $row['school_admin_email_address'];
                $schoolAdminLocalAddress = $row['school_admin_local_address'];
                $schoolAdminJobTitle = $row['school_admin_job_title'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_sub_account_type'];

                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];
                $skypeId = $row['skype_id'];
                $schoolAdminDateOfBirth = $row['date_of_birth'];

                $schoolAdminUserPrimeId = $schoolAdmin->getUserPrimeIdFromSchoolAdminId($schoolAdminId);

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                $schoolImageLink = $school->getPrimeSchoolImage($schoolId);

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);
                $schoolAdminSex = $user->getPrimeUserSex($schoolAdminUserPrimeId);

                $responseListOfPrimeSchoolAdmins = array(
                    '1' => $schoolAdminId,
                    '2' => $userSubAccountType,

                    '3' => $schoolId,
                    '4' => $schoolName,
                    '5' => $schoolAbb,
                    '6' => $schoolHasImage,
                    '7' => $schoolImageLink,

                    '8' => $schoolAdminFirstName,
                    '9' => $schoolAdminMiddleName,
                    'a' => $schoolAdminLastName,
                    'b' => $schoolAdminAbb,
                    'c' => $schoolAdminHasImage,
                    'd' => $schoolAdminImageLink,
                    'e' => $schoolAdminPhoneNumber,
                    'f' => $schoolAdminEmailAddress,
                    'g' => $schoolAdminLocalAddress,
                    'h' => $schoolAdminSex,

                    'i' => $schoolAdminReceiveSmsNotification,
                    'j' => $schoolAdminActivateApp,

                    'k' => $isDeleted,

                    'l' => $createdByUserName,
                    'm' => $createdByUserHasImage,
                    'n' => $createdByUserImageLink,
                    'o' => $createdByUserAbb,
                    'p' => $createdByUserSubAccountType,
                    'q' => $dateCreated,
                    'r' => $dateModified,
                    's' => $schoolAdminJobTitle,
                    't' => $skypeId,
                    'u' => $schoolAdminDateOfBirth
                );
            }

            if (isset($responseListOfPrimeSchoolAdmins)) {
                return $responseListOfPrimeSchoolAdmins;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsDeletedFromSchoolAdminId($schoolAdminId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM prime_school_admin WHERE school_admin_id = ?;");
            $stmt->bind_param("i", $schoolAdminId);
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

    private function setIsDeletedFromSchoolAdminId($isDeleted, $schoolAdminId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_school_admin SET is_deleted = ?, date_modified = ? WHERE school_admin_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $schoolAdminId);
            if ($stmt->execute()) {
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

    private function getSchoolAdminUserPrimeIdFromSchoolAdminId($schoolAdminId)
    {
        try {
            $stmt = $this->con->prepare("SELECT prime_id FROM prime_school_admin WHERE school_admin_id = ?;");
            $stmt->bind_param("i", $schoolAdminId);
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

    public function getSchoolAdminActivateAppFromSchoolAdminId($schoolAdminId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_admin_activate_app FROM prime_school_admin WHERE school_admin_id = ?;");
            $stmt->bind_param("i", $schoolAdminId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminActivateApp);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminActivateApp;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getSchoolAdminReceiveSmsNotificationFromSchoolAdminId($schoolAdminId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_admin_receive_sms_notification 
            FROM prime_school_admin WHERE school_admin_id = ?;");
            $stmt->bind_param("i", $schoolAdminId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminReceiveSmsNotification);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminReceiveSmsNotification;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getUserPrimeIdFromSchoolAdminId($schoolAdminId)
    {
        try {
            $stmt = $this->con->prepare("SELECT prime_id FROM prime_school_admin 
            WHERE school_admin_id = ?;");
            $stmt->bind_param("i", $schoolAdminId);
            if ($stmt->execute()) {
                $stmt->bind_result($primeId);
                $stmt->fetch();
                $stmt->close();
                return $primeId;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function checkIfUserPrimeIdExistsNonDeletedInPrimeSchoolAdmin($userPrimeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT school_admin_id FROM prime_school_admin 
            WHERE prime_id = ? and is_deleted = ?;");
            $stmt->bind_param("ii", $userPrimeId,$isDeleted);
            if($stmt->execute()){
                $stmt->store_result();
                if ($stmt->num_rows > 0) {
                    $stmt->close();
                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            }else{
                $stmt->close();
                return false;
            }
        }catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setUserPrimeIdFromSchoolAdminId($schoolAdminUserPrimeId, $schoolAdminId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_school_admin SET prime_id = ?, 
            date_modified = ? WHERE school_admin_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $schoolAdminUserPrimeId, $dateModified, $schoolAdminId);
            if ($stmt->execute()) {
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

    private function notifyAllSchoolAdminsOfNewSchoolAdminAddition($schoolAdminId,$schoolId,$schoolAdminFirstName,$schoolAdminLastName,
                                                                   $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $school = new school();
        $user = new user();
        
        $typeId = "new_school_admin_addition";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $userName = $user->getOfficialUserFirstName($userPrimeId, $userAccountId, $userSubAccountType);
        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

        $contentTitle = $schoolAdminFirstName." ".$schoolAdminLastName."'s was added as a school admin for the school ' ".$schoolTitle." ' - New school admin addition";
        $contentText = $userName." added the new user. User account  - ".$userAccountType;

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($this->getSchoolAdminHasImageFromSchoolAdminId($schoolAdminId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $this->getSchoolAdminImageLinkFromSchoolAdminId($schoolAdminId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmin = "select school_admin_id, prime_id, user_sub_account_type
        from prime_school_admin where is_deleted = $isDeleted order by date_created;";
        $resultListOfSchoolAdmin = mysqli_query($this->con, $queryListOfSchoolAdmin);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmin)) {
            $schoolAdminUserAccountId = $row['school_admin_id'];
            if($schoolAdminUserAccountId == $schoolAdminId){
                /*Do nothing*/
            }else{
                $schoolAdminUserPrimeId = $row['prime_id'];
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
    }

    private function notifyMainUserOfNewSchoolAdminCreation($schoolAdminId,$schoolId,$schoolAdminFirstName,$schoolAdminLastName,
                                                            $userPrimeId, $userAccountId, $userSubAccountType)
    {
        $school = new school();
        $user = new user();

        $typeId = "new_school_admin_addition";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $userName = $user->getOfficialUserFirstName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitle = $schoolAdminFirstName." ".$schoolAdminLastName.
            "'s was added as a school admin for the school ' ".$schoolTitle." ' - New school admin addition";
        $contentText = $userName." added the new user.";

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($this->getSchoolAdminHasImageFromSchoolAdminId($schoolAdminId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $this->getSchoolAdminImageLinkFromSchoolAdminId($schoolAdminId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmin = "select main_id, user_prime_id, user_sub_account_type 
        from prime_main where is_deleted = $isDeleted order by date_created;";
        $resultListOfSchoolAdmin = mysqli_query($this->con, $queryListOfSchoolAdmin);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmin)) {
            $mainUserAccountId = $row['main_id'];
            $mainUserPrimeId = $row['user_prime_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);
            $userIsPrime = true;

            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $mainUserUserId,
                $userIsPrime, $mainUserPrimeId, $mainUserAccountId,
                $mainUserSubAccountType);
        }
    }

    private function notifySchoolAdminsOfSchoolAdminDeleted($schoolAdminId, $schoolId, $userPrimeId,
                                                            $userAccountId, $userSubAccountType){
        $school = new school();
        $user = new user();

        $typeId = "school_admin_deleted";

        $schoolAdminFirstName = $this->getSchoolAdminFirstNameFromSchoolAdminId($schoolAdminId);
        $schoolAdminLastName = $this->getSchoolAdminLastNameFromSchoolAdminId($schoolAdminId);

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $userName = $user->getOfficialUserFirstName($userPrimeId, $userAccountId, $userSubAccountType);
        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);

        $contentTitle = $schoolAdminFirstName." ".$schoolAdminLastName.
            "'s was deleted as a school admin for the school ' ".$schoolTitle." ' -  School admin addition";
        $contentText = $userName." deleted the user. User account  - ".$userAccountType;

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($this->getSchoolAdminHasImageFromSchoolAdminId($schoolAdminId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $this->getSchoolAdminImageLinkFromSchoolAdminId($schoolAdminId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $isDeleted = 0;
        $queryListOfSchoolAdmin = "select school_admin_id, prime_id, user_sub_account_type
        from prime_school_admin where is_deleted = $isDeleted order by date_created;";
        $resultListOfSchoolAdmin = mysqli_query($this->con, $queryListOfSchoolAdmin);
        while ($row = mysqli_fetch_array($resultListOfSchoolAdmin)) {
            $schoolAdminUserAccountId = $row['school_admin_id'];
            if($schoolAdminUserAccountId == $schoolAdminId){
                /*Do nothing*/
            }else{
                $schoolAdminUserPrimeId = $row['prime_id'];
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
    }

    private function notifySchoolAdminOfSchoolAdminUpdated($schoolAdminId, $schoolId, $userPrimeId,
                                                           $userAccountId, $userSubAccountType)
    {
        $school = new school();
        $user = new user();

        $typeId = "school_admin_updated";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $userName = $user->getOfficialUserFirstName($userPrimeId, $userAccountId, $userSubAccountType);

        $contentTitle = "Your account was updated - School admin addition";
        $contentText = $userName." updated your account.";

        $messageHasImage = 0;
        $messageImageLink = "";

        if ($this->getSchoolAdminHasImageFromSchoolAdminId($schoolAdminId) > 0) {
            $hasLargeIcon = true;
            $largeIconLink = $this->getSchoolAdminImageLinkFromSchoolAdminId($schoolAdminId);
        } else {
            $hasLargeIcon = false;
            $largeIconLink = "";
        }

        $schoolAdminUserPrimeId = $this->getUserPrimeIdFromSchoolAdminId($schoolAdminId);
        $schoolAdminUserSubAccountType = $this->getUserSubAccountTypeFromSchoolAdminId($schoolAdminId);
        $schoolAdminUserUserId = $user->getUserIdFromPrimeId($schoolAdminUserPrimeId);
        $userIsPrime = true;

        $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
            $contentText, $hasLargeIcon, $largeIconLink,
            $messageHasImage, $messageImageLink, $schoolAdminUserUserId,
            $userIsPrime, $schoolAdminUserPrimeId, $schoolAdminId,
            $schoolAdminUserSubAccountType);
    }

    private function sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                                            $contentText, $hasLargeIcon, $largeIconLink,
                                            $messageHasImage, $messageImageLink, $userId,
                                            $userIsPrime, $userPrimeId, $userAccountId,
                                            $userSubAccountType){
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
        $notificationChannelId = "important";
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

    private function setSchoolAdminEmailAddressFromSchoolAdminId($schoolAdminEmailAddress, $schoolAdminId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_school_admin SET school_admin_email_address = ?, 
            date_modified = ? WHERE school_admin_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $schoolAdminEmailAddress, $dateModified, $schoolAdminId);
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

