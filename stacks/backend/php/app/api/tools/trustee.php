<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class trustee
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__) . '/dbconnect.php');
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

    public function getSchoolIdFromTrusteeId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT school_id FROM prime_trustee WHERE trustee_id = ?;");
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

    public function getUserSubAccountTypeFromTrusteeId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_sub_account_type FROM prime_trustee WHERE trustee_id = ?;");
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

    public function getTrusteeJobTitleFromTrusteeId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT trustee_job_title FROM prime_trustee WHERE trustee_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($trusteeJobTitle);
                $stmt->fetch();
                $stmt->close();
                return $trusteeJobTitle;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTrusteeHasImageFromTrusteeId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT trustee_has_image FROM prime_trustee WHERE trustee_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($trusteeHasImage);
                $stmt->fetch();
                $stmt->close();
                return $trusteeHasImage;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTrusteeImageLinkFromTrusteeId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT trustee_image_link FROM prime_trustee WHERE trustee_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($trusteeImageLink);
                $stmt->fetch();
                $stmt->close();
                return $trusteeImageLink;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTrusteeFirstNameFromTrusteeId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT trustee_first_name FROM prime_trustee WHERE trustee_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($trusteeFirstName);
                $stmt->fetch();
                $stmt->close();
                return $trusteeFirstName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTrusteeMiddleNameFromTrusteeId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT trustee_middle_name FROM prime_trustee WHERE trustee_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($trusteeMiddleName);
                $stmt->fetch();
                $stmt->close();
                return $trusteeMiddleName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTrusteeLastNameFromTrusteeId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT trustee_last_name FROM prime_trustee WHERE trustee_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($trusteeLastName);
                $stmt->fetch();
                $stmt->close();
                return $trusteeLastName;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTrusteeNameFromTrusteeId($userAccountId)
    {
        try {
            $trusteeFirstName = $this->getTrusteeFirstNameFromTrusteeId($userAccountId);
            $trusteeLastName = $this->getTrusteeLastNameFromTrusteeId($userAccountId);
            $trusteeMiddleName = substr($this->getTrusteeFirstNameFromTrusteeId($userAccountId), 0, 1);

            return $trusteeFirstName . " " . $trusteeMiddleName . " " . $trusteeLastName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTrusteeFullNameFromTrusteeId($userAccountId)
    {
        try {
            $trusteeFirstName = $this->getTrusteeFirstNameFromTrusteeId($userAccountId);
            $trusteeLastName = $this->getTrusteeLastNameFromTrusteeId($userAccountId);
            $trusteeMiddleName = $this->getTrusteeFirstNameFromTrusteeId($userAccountId);

            return $trusteeFirstName . " " . $trusteeMiddleName . " " . $trusteeLastName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTrusteeAbbFromTrusteeId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT trustee_abb FROM prime_trustee WHERE trustee_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($trusteeAbb);
                $stmt->fetch();
                $stmt->close();
                return $trusteeAbb;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTrusteeEmailAddressFromTrusteeId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT trustee_email_address FROM prime_trustee WHERE trustee_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($trusteeEmailAddress);
                $stmt->fetch();
                $stmt->close();
                return $trusteeEmailAddress;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTrusteePhoneNumberFromTrusteeId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("SELECT trustee_phone_number FROM prime_trustee WHERE trustee_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($trusteePhoneNumber);
                $stmt->fetch();
                $stmt->close();
                return $trusteePhoneNumber;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTrusteeIdFromUserPrimeId($primeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT trustee_id FROM prime_trustee WHERE user_prime_id  = ?;");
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

    public function getTrusteeProfile($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT trustee_id, user_sub_account_type,school_id,
            trustee_first_name,trustee_middle_name,trustee_last_name,trustee_abb,trustee_has_image,trustee_image_link,
            trustee_phone_number,trustee_email_address,trustee_receive_sms_notification, trustee_job_title
            ,contacts_set FROM prime_trustee WHERE user_prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            if ($stmt->execute()) {
                $stmt->bind_result($trusteeId, $userSubAccountType, $schoolId,
                    $trusteeFirstName, $trusteeMiddleName, $trusteeLastName, $trusteeAbb, $trusteeHasImage,
                    $trusteeImageLink, $trusteePhoneNumber, $trusteeEmailAddress, $trusteeReceiveSmsNotification,
                    $trusteeJobTitle, $contactsSet);
                $stmt->fetch();
                $user = array();
                $user["user_prime_id"] = (int) $userPrimeId;
                $user["trustee_id"] = (int) $trusteeId;
                $user["user_sub_account_type"] = (string) $userSubAccountType;
                $user["school_id"] = (int) $schoolId;
                $user["trustee_first_name"] = (string) $trusteeFirstName;
                $user["trustee_middle_name"] = (string) $trusteeMiddleName;
                $user["trustee_last_name"] = (string) $trusteeLastName;
                $user["trustee_abb"] = (string) $trusteeAbb;
                $user["trustee_has_image"] = (int) $trusteeHasImage;
                $user["trustee_image_link"] = (string) $trusteeImageLink;
                $user["trustee_phone_number"] = (string) $trusteePhoneNumber;
                $user["trustee_email_address"] = (string) $trusteeEmailAddress;
                $user["trustee_receive_sms_notification"] = (int) $trusteeReceiveSmsNotification;
                $user["trustee_job_title"] = (string) $trusteeJobTitle;

                $user["contacts_set"] = (int) $contactsSet;

                $settings = new settings();
                $settings->initializeTrusteeSettings($trusteeId);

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

    public function createTrustee($schoolId, $trusteeHasImage, $trusteeImageLink, $trusteeFirstName, $trusteeMiddleName,
                                  $trusteeLastName, $trusteeAbb, $trusteeJobTitle, $trusteeEmailAddress, $trusteePhoneNumber, $trusteeActivateApp,
                                  $trusteeReceiveSmsNotification, $trusteeLocalAddress, $dateOfBirth, $trusteeSex,
                                  $userPrimeId, $userAccountId, $userSubAccountType, $skypeId)
    {
        $user = new user();
        $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
        /* Check user exists from email */
        if ($user->userExistFromEmailId($trusteeEmailAddress)) {
            /* User exists from email */
            $userId = $user->getUserIdFromEmailId($trusteeEmailAddress);
            if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                /* User is prime with this school*/
                $trusteeUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                $isUserDeleted = $user->getIsDeletedFromUserPrimeId($trusteeUserPrimeId);
                if ($isUserDeleted > 0) {
                    $isUserDeleted = 0;
                    /* Un delete user if deleted in Users table*/
                    $user->setIsDeletedFromUserPrimeId($isUserDeleted, $trusteeUserPrimeId);
                    $isTrustee = 0;
                } else {
                    $isTrustee = $user->getNonDeletedIsTrusteeFromUserPrimeId($trusteeUserPrimeId);
                }


                if ($isTrustee > 0) {
                    /*Two Trustees cannot have the same email id*/
                    return false;
                }
            } else {
                /* Create prime user with this school*/
                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";
                $trusteeUserSubAccountType = "Trustee";

                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $trusteeUserSubAccountType, $trusteeUserSubAccountType, $trusteeAbb,
                    $trusteeFirstName, $trusteeMiddleName, $trusteeLastName, $trusteeSex, $schoolId,
                    $dateOfBirth, $trusteeHasImage, $trusteeImageLink,
                    $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    $trusteeUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            }
        } else {
            $name = $trusteeFirstName . " " . $trusteeMiddleName . " " . $trusteeLastName;
            $countryCode = "in";
            $deviceType = "NA";
            $appUserVersion = 0;

            if ($trusteeHasImage > 0) {
                $userGoogleProfilePic = $trusteeImageLink;
            } else {
                $userGoogleProfilePic = "";
            }

            if ($user->createNonInitializedUser($trusteeEmailAddress, $name, $trusteePhoneNumber, $countryCode, $deviceType,
                $userGoogleProfilePic, $appUserVersion)
            ) {
                $userId = $user->getUserIdFromEmailId($trusteeEmailAddress);

                $userHomeRectangleImageSet = 0;
                $userHomeRectangleImageLink = "";
                $userStatus = "";
                $trusteeUserSubAccountType = "Trustee";

                /*Create Prime Account*/
                if ($user->createNonInitializedUserPrime($userId, $trusteeUserSubAccountType, $trusteeUserSubAccountType, $trusteeAbb,
                    $trusteeFirstName, $trusteeMiddleName, $trusteeLastName, $trusteeSex, $schoolId,
                    $dateOfBirth, $trusteeHasImage, $trusteeImageLink,
                    $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                    $userPrimeId, $userAccountId, $userSubAccountType)
                ) {
                    $trusteeUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }

        $user->setSexFromUserPrimeId($trusteeSex, $trusteeUserPrimeId);
        $trusteeUserSubAccountType = "Trustee";

        /* Create School Admin */
        try {
            $stmt = $this->con->prepare("INSERT INTO prime_trustee (user_prime_id, user_sub_account_type, school_id, 
            trustee_has_image, trustee_image_link, trustee_abb, trustee_first_name, trustee_middle_name, 
            trustee_last_name, trustee_email_address, trustee_phone_number, trustee_local_address,
            trustee_receive_sms_notification, trustee_app_activate, date_of_birth,trustee_job_title,
            is_deleted, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_account_type, date_created, date_modified, skype_id) 
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);");
            $dateCreated = getServerTimeComplete();
            $isDeleted = 0;

            $dateOfBirth = new DateTime($dateOfBirth);
            $dateOfBirth = $dateOfBirth->format('Y-m-d');

            $stmt->bind_param("isiissssssssiissiiissss",
                $trusteeUserPrimeId, $trusteeUserSubAccountType,
                $schoolId, $trusteeHasImage, $trusteeImageLink,
                $trusteeAbb, $trusteeFirstName, $trusteeMiddleName, $trusteeLastName, $trusteeEmailAddress, $trusteePhoneNumber,
                $trusteeLocalAddress, $trusteeReceiveSmsNotification, $trusteeActivateApp, $dateOfBirth, $trusteeJobTitle, $isDeleted, $userPrimeId,
                $userAccountId, $userAccountType, $dateCreated, $dateCreated, $skypeId);
            // Doing this way is faster compared to direct post, Prevents SQL injection attacks

            if ($stmt->execute()) {
                $trusteeId = mysqli_insert_id($this->con);
                $stmt->close();

                $settings = new settings();
                $settings->initializeTrusteeSettings($trusteeId);

                if ($trusteeActivateApp > 0) {
                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    $user->sendFirstLoginInTrusteeWelcomeSmsAndEmail($trusteeId, $schoolId, $trusteeUserPrimeId, $trusteeUserSubAccountType,
                        $trusteeFirstName, $trusteeLastName, $schoolTitle);
                } else {
                    $school = new school();
                    $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                    if ($trusteeReceiveSmsNotification > 0) {
                        $user->sendFirstLoginInTrusteeSmsWelcomeSms($trusteeId, $schoolId, $trusteeUserPrimeId, $trusteeUserSubAccountType,
                            $trusteeFirstName, $trusteeLastName, $schoolTitle);
                    }
                }

                $this->notifyAllEmployeesOfNewTrusteeAddition($trusteeId, $schoolId, $trusteeFirstName, $trusteeLastName);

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

    public function updateTrustee($trusteeId, $trusteeHasImage, $trusteeImageLink, $trusteeFirstName, $trusteeMiddleName,
                                  $trusteeLastName, $trusteeAbb, $trusteeJobTitle, $trusteeEmailAddress, $trusteePhoneNumber, $trusteeActivateApp,
                                  $trusteeReceiveSmsNotification, $trusteeLocalAddress, $dateOfBirth, $trusteeSex, $isDeleted,
                                  $userPrimeId, $userAccountId, $userSubAccountType, $skypeId)
    {
        try {
            $user = new user;
            $trustee = new trustee();

            $userAccountType = $user->getUserAccountTypeFromUserSubAccountType($userSubAccountType);
            $currentTrusteeEmail = $this->getTrusteeEmailAddressFromTrusteeId($trusteeId);
            $schoolId = $this->getSchoolIdFromTrusteeId($trusteeId);
            $trusteeUserSubAccountType = $this->getUserSubAccountTypeFromTrusteeId($trusteeId);
            $trusteeUserPrimeId = $this->getTrusteeUserPrimeIdFromTrusteeId($trusteeId);

            $currentTrusteeActivateApp = $this->getTrusteeActivateAppFromTrusteeId($trusteeId);
            $currentTrusteeReceiveSmsNotification = $this->getTrusteeReceiveSmsNotificationFromTrusteeId($trusteeId);

            $currentTrusteeIsDeleted = $this->getIsDeletedFromTrusteeId($trusteeId);
            if ($currentTrusteeIsDeleted == 0) {
                if ($isDeleted > 0) {
                    if ($trustee->setIsDeletedFromTrusteeId($isDeleted, $trusteeId)) {
                        $user->checkIfUserPrimeIdExistsNonDeletedInAllAccountsIfDeleteUserPrimeId($trusteeUserPrimeId);

                        $contactsSet = $this->getContactsSetFromTrusteeId($trusteeId);
                        if ($contactsSet > 0) {
                            $newContactsSet = 0;
                            $this->setContactsSetFromTrusteeId($newContactsSet, $trusteeId);
                        }
                        return true;
                    } else {
                        return false;
                    }
                }
            }


            if (strcasecmp($currentTrusteeEmail, $trusteeEmailAddress) == 0) {

                $currentTrusteeSex = $user->getPrimeUserSex($trusteeUserPrimeId);
                if (strcasecmp($currentTrusteeSex, $trusteeSex) == 0) {
                    /* Do nothing */
                } else {
                    $user->setSexFromUserPrimeId($trusteeSex, $trusteeUserPrimeId);
                }

                $stmt = $this->con->prepare("UPDATE prime_trustee SET user_sub_account_type = ?,
                trustee_has_image = ?,trustee_image_link = ?,trustee_abb = ?,trustee_first_name = ?,trustee_middle_name = ?,
                trustee_last_name = ?,trustee_email_address = ?,trustee_phone_number = ?,trustee_local_address = ?,trustee_receive_sms_notification = ?,
                trustee_app_activate = ?,date_of_birth = ?,trustee_job_title = ?,
                is_deleted = ?, created_by_user_prime_id = ?, created_by_user_account_id = ?, 
                created_by_user_account_type = ?, date_modified = ?, skype_id = ? 
                WHERE prime_trustee.trustee_id = ?;");
                $dateModified = getServerTimeComplete();

                $dateOfBirth = new DateTime($dateOfBirth);
                $dateOfBirth = $dateOfBirth->format('Y-m-d');

                $stmt->bind_param("sissssssssiissiiisssi", $trusteeUserSubAccountType, $trusteeHasImage, $trusteeImageLink,
                    $trusteeAbb, $trusteeFirstName, $trusteeMiddleName, $trusteeLastName, $trusteeEmailAddress, $trusteePhoneNumber, $trusteeLocalAddress,
                    $trusteeReceiveSmsNotification, $trusteeActivateApp, $dateOfBirth, $trusteeJobTitle,
                    $isDeleted, $userPrimeId, $userAccountId, $userAccountType, $dateModified, $skypeId, $trusteeId);
                if ($stmt->execute()) {
                    $stmt->close();

                    if ($currentTrusteeActivateApp > 0) {
                        /* Do nothing */
                    } else {
                        if ($trusteeActivateApp > 0) {
                            $school = new school();
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $user->sendFirstLoginInTrusteeWelcomeSmsAndEmail($trusteeId, $schoolId, $trusteeUserPrimeId, $trusteeUserSubAccountType,
                                $trusteeFirstName, $trusteeLastName, $schoolTitle);
                        }
                    }

                    if ($currentTrusteeReceiveSmsNotification > 0) {
                        /* Do nothing */
                    } else {
                        if ($trusteeReceiveSmsNotification > 0) {
                            $school = new school();
                            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
                            $user->sendFirstLoginInTrusteeSmsWelcomeSms($trusteeId, $schoolId, $trusteeUserPrimeId, $trusteeUserSubAccountType,
                                $trusteeFirstName, $trusteeLastName, $schoolTitle);
                        }
                    }

                    return true;
                } else {
                    $stmt->close();
                    return false;
                }
            } else {
                if ($user->userExistFromEmailId($trusteeEmailAddress)) {
                    $userId = $user->getUserIdFromEmailId($trusteeEmailAddress);

                    if ($user->userExistPrimeIdFromSchoolIdAndUserId($userId, $schoolId)) {
                        $trusteeUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                        $isUserDeleted = $user->getIsDeletedFromUserPrimeId($trusteeUserPrimeId);
                        if ($isUserDeleted > 0) {
                            $isUserDeleted = 0;
                            /* Un delete user if deleted in Users table*/
                            $user->setIsDeletedFromUserPrimeId($isUserDeleted, $trusteeUserPrimeId);
                            $isTrustee = 0;
                        } else {
                            $isTrustee = $user->getNonDeletedIsTrusteeFromUserPrimeId($trusteeUserPrimeId);
                        }


                        if ($isTrustee > 0) {
                            /*Two trustee cannot have the same email id*/
                            return false;
                        } else {
                            $this->setUserPrimeIdFromTrusteeId($trusteeUserPrimeId, $trusteeId);
                            $this->setTrusteeEmailAddressFromTrusteeId($trusteeEmailAddress, $trusteeId);

                            /* Already Id exists so update and return*/
                            if ($this->updateTrustee($trusteeId, $trusteeHasImage, $trusteeImageLink, $trusteeFirstName, $trusteeMiddleName,
                                $trusteeLastName, $trusteeAbb, $trusteeJobTitle, $trusteeEmailAddress, $trusteePhoneNumber, $trusteeActivateApp,
                                $trusteeReceiveSmsNotification, $trusteeLocalAddress, $dateOfBirth, $trusteeSex, $isDeleted,
                                $userPrimeId, $userAccountId, $userSubAccountType)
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
                        if ($user->createNonInitializedUserPrime($userId, $trusteeUserSubAccountType, $trusteeUserSubAccountType, $trusteeAbb,
                            $trusteeFirstName, $trusteeMiddleName, $trusteeLastName, $trusteeSex, $schoolId, $dateOfBirth,
                            $trusteeHasImage, $trusteeImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)) {

                            $trusteeUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $this->setUserPrimeIdFromTrusteeId($trusteeUserPrimeId, $trusteeId);
                            $this->setTrusteeEmailAddressFromTrusteeId($trusteeEmailAddress, $trusteeId);

                            if ($this->updateTrustee($trusteeId, $trusteeHasImage, $trusteeImageLink, $trusteeFirstName, $trusteeMiddleName,
                                $trusteeLastName, $trusteeAbb, $trusteeJobTitle, $trusteeEmailAddress, $trusteePhoneNumber, $trusteeActivateApp,
                                $trusteeReceiveSmsNotification, $trusteeLocalAddress, $dateOfBirth, $trusteeSex, $isDeleted,
                                $userPrimeId, $userAccountId, $userSubAccountType)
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
                    $name = $trusteeFirstName . " " . $trusteeMiddleName . " " . $trusteeLastName;
                    $countryCode = "in";
                    $deviceType = "NA";
                    $appUserVersion = 0;

                    if ($trusteeHasImage > 0) {
                        $userGoogleProfilePic = $trusteeImageLink;
                    } else {
                        $userGoogleProfilePic = "";
                    }

                    if ($user->createNonInitializedUser($trusteeEmailAddress, $name, $trusteePhoneNumber, $countryCode, $deviceType,
                        $userGoogleProfilePic, $appUserVersion)
                    ) {
                        $userId = $user->getUserIdFromEmailId($trusteeEmailAddress);

                        $userHomeRectangleImageSet = 0;
                        $userHomeRectangleImageLink = "";
                        $userStatus = "";

                        /*Create Prime Account*/
                        if ($user->createNonInitializedUserPrime($userId, $trusteeUserSubAccountType, $trusteeUserSubAccountType, $trusteeAbb,
                            $trusteeFirstName, $trusteeMiddleName, $trusteeLastName, $trusteeSex, $schoolId, $dateOfBirth,
                            $trusteeHasImage, $trusteeImageLink, $userHomeRectangleImageSet, $userHomeRectangleImageLink, $userStatus,
                            $userPrimeId, $userAccountId, $userSubAccountType)) {

                            $trusteeUserPrimeId = $user->getUserPrimeIdFromSchoolIdAndUserId($userId, $schoolId);
                            $this->setUserPrimeIdFromTrusteeId($trusteeUserPrimeId, $trusteeId);
                            $this->setTrusteeEmailAddressFromTrusteeId($trusteeEmailAddress, $trusteeId);

                            if ($this->updateTrustee($trusteeId, $trusteeHasImage, $trusteeImageLink, $trusteeFirstName, $trusteeMiddleName,
                                $trusteeLastName, $trusteeAbb, $trusteeJobTitle, $trusteeEmailAddress, $trusteePhoneNumber, $trusteeActivateApp,
                                $trusteeReceiveSmsNotification, $trusteeLocalAddress, $dateOfBirth, $trusteeSex, $isDeleted,
                                $userPrimeId, $userAccountId, $userSubAccountType)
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

    public function listOfAllTrustees($isDeleted)
    {
        try {
            $user = new user();
            $school = new school();
            $responseListOfPrimeTrustees = array();

            $queryListOfPrimeTrustees = "SELECT trustee_id, school_id, user_prime_id, user_sub_account_type,
            trustee_receive_sms_notification, trustee_app_activate, trustee_first_name,
            trustee_middle_name, trustee_last_name, trustee_abb, trustee_has_image,
            trustee_image_link, trustee_job_title, date_created
            FROM prime_trustee where is_deleted = $isDeleted ORDER BY date_created DESC;";

            $resultListOfPrimeTrustees = mysqli_query($this->con, $queryListOfPrimeTrustees);
            while ($row = mysqli_fetch_array($resultListOfPrimeTrustees)) {
                $trusteeId = $row['trustee_id'];
                $schoolId = $row['school_id'];
                $userPrimeId = $row['prime_id'];
                $userSubAccountType = $row['user_sub_account_type'];
                $trusteeReceiveSmsNotification = $row['trustee_receive_sms_notification'];
                $trusteeActivateApp = $row['trustee_activate_app'];

                $trusteeFirstName = $row['trustee_first_name'];
                $trusteeMiddleName = $row['trustee_middle_name'];
                $trusteeLastName = $row['trustee_last_name'];
                $trusteeAbb = $row['trustee_abb'];
                $trusteeHasImage = $row['trustee_has_image'];
                $trusteeImageLink = $row['trustee_image_link'];
                $trusteeJobTitle = $row['trustee_job_title'];
                $dateCreated = $row['date_created'];

                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }

                $dateCreatedTag = getTimeAgo($dateCreated);

                array_push($responseListOfPrimeTrustees, array(
                    '1' => $trusteeId,
                    '2' => $userSubAccountType,
                    '3' => $userIsOnline,
                    '4' => $schoolName,
                    '5' => $trusteeJobTitle,
                    '6' => $trusteeFirstName . " " . $trusteeMiddleName . " " . $trusteeLastName,
                    '7' => $trusteeAbb,
                    '8' => $trusteeHasImage,
                    '9' => $trusteeImageLink,
                    'a' => $trusteeReceiveSmsNotification,
                    'b' => $trusteeActivateApp,
                    'c' => $dateCreatedTag
                ));
            }

            if (isset($responseListOfPrimeTrustees)) {
                return $responseListOfPrimeTrustees;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function listOfSchoolTrustees($isDeleted, $schoolId)
    {
        try {
            $queryListOfPrimeTrustees = "SELECT trustee_id, user_prime_id, trustee_job_title,
            trustee_abb, trustee_has_image, trustee_image_link, trustee_phone_number, trustee_email_address
            FROM prime_trustee where school_id = $schoolId 
            and is_deleted = $isDeleted ORDER BY date_created DESC;";
            $responseListOfPrimeTrustees = array();
            $user = new user();
            $trustee = new trustee();

            $resultListOfPrimeTrustees = mysqli_query($this->con, $queryListOfPrimeTrustees);
            while ($row = mysqli_fetch_array($resultListOfPrimeTrustees)) {
                $trusteeId = $row['trustee_id'];
                $trusteeName = $trustee->getTrusteeNameFromTrusteeId($trusteeId);
                $userPrimeId = $row['user_prime_id'];
                $trusteeJobTitle = $row['trustee_job_title'];
                $trusteeAbb = $row['trustee_abb'];
                $trusteeHasImage = $row['trustee_has_image'];
                $trusteeImageLink = $row['trustee_image_link'];
                $trusteePhoneNumber = $row['trustee_phone_number'];
                $trusteeEmailAddress = $row['trustee_email_address'];

                $userId = $user->getUserIdFromPrimeId($userPrimeId);
                if ($user->isUserOnline($userId)) {
                    $userIsOnline = 1;
                } else {
                    $userIsOnline = 0;
                }
                array_push($responseListOfPrimeTrustees, array(
                    '1' => $trusteeId,
                    '2' => $trusteeName,
                    '3' => $trusteePhoneNumber,
                    '4' => $trusteeEmailAddress,
                    '5' => $trusteeAbb,
                    '6' => $trusteeJobTitle,
                    '7' => $trusteeHasImage,
                    '8' => $trusteeImageLink,
                    '9' => $userIsOnline
                ));
            }

            if (isset($responseListOfPrimeTrustees)) {
                return $responseListOfPrimeTrustees;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTrusteeActivateAppFromTrusteeId($trusteeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT trustee_app_activate FROM prime_trustee WHERE trustee_id = ?;");
            $stmt->bind_param("i", $trusteeId);
            if ($stmt->execute()) {
                $stmt->bind_result($trusteeActivateApp);
                $stmt->fetch();
                $stmt->close();
                return $trusteeActivateApp;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getTrusteeReceiveSmsNotificationFromTrusteeId($trusteeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT trustee_receive_sms_notification FROM prime_trustee WHERE trustee_id = ?;");
            $stmt->bind_param("i", $trusteeId);
            if ($stmt->execute()) {
                $stmt->bind_result($trusteeReceiveSmsNotification);
                $stmt->fetch();
                $stmt->close();
                return $trusteeReceiveSmsNotification;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsDeletedFromTrusteeId($trusteeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT is_deleted FROM prime_trustee WHERE trustee_id = ?;");
            $stmt->bind_param("i", $trusteeId);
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

    private function setIsDeletedFromTrusteeId($isDeleted, $trusteeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_trustee SET is_deleted = ?, date_modified = ? WHERE trustee_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $isDeleted, $dateModified, $trusteeId);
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

    private function getTrusteeUserPrimeIdFromTrusteeId($trusteeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT user_prime_id FROM prime_trustee WHERE trustee_id = ?;");
            $stmt->bind_param("i", $trusteeId);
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

    private function setUserPrimeIdFromTrusteeId($trusteeUserPrimeId, $trusteeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_trustee SET user_prime_id = ?, date_modified = ? WHERE trustee_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $trusteeUserPrimeId, $dateModified, $trusteeId);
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

    public function getIndividualTrustee($trusteeId)
    {
        try {
            $user = new user();
            $school = new school();
            $trustee = new trustee();

            $responseListOfPrimeTrustees = array();

            $queryListOfPrimeTrustees = "select school_id, is_deleted, user_sub_account_type,
            trustee_receive_sms_notification, trustee_app_activate, trustee_first_name,
            trustee_middle_name, trustee_last_name, trustee_abb, trustee_has_image,
            trustee_image_link, trustee_phone_number, trustee_email_address,
            trustee_local_address, trustee_job_title, created_by_user_prime_id, created_by_user_account_id, 
            created_by_user_account_type, date_created, date_modified, skype_id
            from prime_trustee where trustee_id = $trusteeId limit 1;";
            $resultListOfPrimeTrustees = mysqli_query($this->con, $queryListOfPrimeTrustees);
            while ($row = mysqli_fetch_array($resultListOfPrimeTrustees)) {
                $schoolId = $row['school_id'];
                $isDeleted = $row['is_deleted'];
                $userSubAccountType = $row['user_sub_account_type'];
                $trusteeReceiveSmsNotification = $row['trustee_receive_sms_notification'];
                $trusteeActivateApp = $row['trustee_app_activate'];

                $trusteeFirstName = $row['trustee_first_name'];
                $trusteeMiddleName = $row['trustee_middle_name'];
                $trusteeLastName = $row['trustee_last_name'];
                $trusteeAbb = $row['trustee_abb'];
                $trusteeHasImage = $row['trustee_has_image'];
                $trusteeImageLink = $row['trustee_image_link'];
                $trusteePhoneNumber = $row['trustee_phone_number'];
                $trusteeEmailAddress = $row['trustee_email_address'];
                $trusteeLocalAddress = $row['trustee_local_address'];

                $trusteeJobTitle = $row['trustee_job_title'];

                $createdByUserPrimeId = $row['created_by_user_prime_id'];
                $createdByUserAccountId = $row['created_by_user_account_id'];
                $createdByUserSubAccountType = $row['created_by_user_account_type'];
                $dateCreated = $row['date_created'];
                $dateModified = $row['date_modified'];
                $skypeId = $row['skype_id'];

                $trusteeUserPrimeId = $trustee->getTrusteeUserPrimeIdFromTrusteeId($trusteeId);
                $schoolName = $school->getPrimeSchoolTitle($schoolId);
                $schoolHasImage = $school->getPrimeSchoolHasImage($schoolId);
                if ($schoolHasImage > 0) {
                    $schoolImageLink = $school->getPrimeSchoolImage($schoolId);
                    $schoolAbb = "";
                } else {
                    $schoolImageLink = "";
                    $schoolAbb = $school->getPrimeSchoolAbb($schoolId);
                }

                $createdByUserName = $user->getOfficialUserName($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                $createdByUserHasImage = $user->getOfficialUserHasPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                if ($createdByUserHasImage > 0) {
                    $createdByUserImageLink = $user->getOfficialUserPic($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                    $createdByUserAbb = "";
                } else {
                    $createdByUserImageLink = "";
                    $createdByUserAbb = $user->getOfficialUserAbb($createdByUserPrimeId, $createdByUserAccountId, $createdByUserSubAccountType);
                }

                $dateCreated = new DateTime($dateCreated);
                $dateCreated = $dateCreated->format('g:i a, jS F l');
                $dateModified = getTimeAgo($dateModified);
                $trusteeSex = $user->getPrimeUserSex($trusteeUserPrimeId);

                $responseListOfPrimeTrustees = array(
                    '1' => $trusteeId,
                    '2' => $userSubAccountType,

                    '3' => $schoolId,
                    '4' => $schoolName,
                    '5' => $schoolAbb,
                    '6' => $schoolHasImage,
                    '7' => $schoolImageLink,

                    '8' => $trusteeFirstName,
                    '9' => $trusteeMiddleName,
                    'a' => $trusteeLastName,
                    'b' => $trusteeAbb,
                    'c' => $trusteeHasImage,
                    'd' => $trusteeImageLink,
                    'e' => $trusteePhoneNumber,
                    'f' => $trusteeEmailAddress,
                    'g' => $trusteeLocalAddress,
                    'h' => $trusteeSex,

                    'i' => $trusteeReceiveSmsNotification,
                    'j' => $trusteeActivateApp,

                    'k' => $isDeleted,

                    'l' => $createdByUserName,
                    'm' => $createdByUserHasImage,
                    'n' => $createdByUserImageLink,
                    'o' => $createdByUserAbb,
                    'p' => $createdByUserSubAccountType,
                    'q' => $dateCreated,
                    'r' => $dateModified,
                    's' => $trusteeJobTitle,
                    't' => $skypeId
                );
            }

            if (isset($responseListOfPrimeTrustees)) {
                return $responseListOfPrimeTrustees;
            } else {
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function getContactsSetFromTrusteeId($trusteeId)
    {
        try {
            $stmt = $this->con->prepare("SELECT contacts_set FROM prime_trustee WHERE trustee_id = ?;");
            $stmt->bind_param("i", $trusteeId);
            if ($stmt->execute()) {
                $stmt->bind_result($contactsSet);
                $stmt->fetch();
                $stmt->close();
                return $contactsSet;
            } else {
                $stmt->close();
                return false;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    private function setContactsSetFromTrusteeId($contactsSet, $trusteeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_trustee SET contacts_set = ?, 
            date_modified = ? WHERE trustee_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("isi", $contactsSet, $dateModified, $trusteeId);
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

    public function checkIfUserPrimeIdExistsNonDeletedInPrimeTrustee($userPrimeId)
    {
        try {
            $isDeleted = 0;
            $stmt = $this->con->prepare("SELECT trustee_id FROM prime_trustee WHERE user_prime_id = ? 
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


    private function notifyAllEmployeesOfNewTrusteeAddition($trusteeId, $schoolId,
                                                            $trusteeFirstName, $trusteeLastName)
    {
        $user = new user();
        $school = new school();
        $typeId = "new_trustee_addition";

        $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
        $hasImage = $this->getTrusteeHasImageFromTrusteeId($trusteeId);
        $jobTitle = $this->getTrusteeJobTitleFromTrusteeId($trusteeId);

        if ($hasImage > 0) {
            $imageLink = $this->getTrusteeImageLinkFromTrusteeId($trusteeId);
        } else {
            $imageLink = "";
        }

        $contentTitle = $trusteeFirstName . " " . $trusteeLastName . " has just joined " . $schoolTitle . " as a trustee - New trustee addition";
        $contentText = "Job title - " . $jobTitle;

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
        $queryListOfSchoolStaff = "select prime_id, staff_id, user_sub_account_type   
        from prime_staff where is_deleted = $isDeleted order by date_created;";
        $resultListOfSchoolStaff = mysqli_query($this->con, $queryListOfSchoolStaff);
        while ($row = mysqli_fetch_array($resultListOfSchoolStaff)) {
            $staffUserPrimeId = $row['prime_id'];
            $staffUserAccountId = $row['staff_id'];
            $staffUserSubAccountType = $row['user_sub_account_type'];
            $staffUserUserId = $user->getUserIdFromPrimeId($staffUserPrimeId);
            $userIsPrime = true;

            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $staffUserUserId,
                $userIsPrime, $staffUserPrimeId, $staffUserAccountId,
                $staffUserSubAccountType);
        }

        $isDeleted = 0;
        $queryListOfSchoolTeachers = "select prime_id, teacher_id, user_sub_account_type 
        from prime_teachers where is_deleted = $isDeleted order by date_created;";
        $resultListOfSchoolTeachers = mysqli_query($this->con, $queryListOfSchoolTeachers);
        while ($row = mysqli_fetch_array($resultListOfSchoolTeachers)) {
            $teacherUserPrimeId = $row['prime_id'];
            $teacherUserAccountId = $row['teacher_id'];
            $teacherUserSubAccountType = $row['user_sub_account_type'];
            $teacherUserUserId = $user->getUserIdFromPrimeId($teacherUserPrimeId);
            $userIsPrime = true;

            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $teacherUserUserId,
                $userIsPrime, $teacherUserPrimeId, $teacherUserAccountId,
                $teacherUserSubAccountType);
        }

        $isDeleted = 0;
        $queryListOfSchoolPrincipals = "select prime_id, principal_id, user_sub_account_type 
        from prime_principals where is_deleted = $isDeleted order by date_created;";
        $resultListOfSchoolPrincipals = mysqli_query($this->con, $queryListOfSchoolPrincipals);
        while ($row = mysqli_fetch_array($resultListOfSchoolPrincipals)) {
            $principalUserPrimeId = $row['prime_id'];
            $principalUserAccountId = $row['principal_id'];
            $principalUserSubAccountType = $row['user_sub_account_type'];
            $principalUserUserId = $user->getUserIdFromPrimeId($principalUserPrimeId);
            $userIsPrime = true;

            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $principalUserUserId,
                $userIsPrime, $principalUserPrimeId, $principalUserAccountId,
                $principalUserSubAccountType);
        }

        $isDeleted = 0;
        $queryListOfSchoolTrustees = "select user_prime_id, trustee_id, user_sub_account_type
        from prime_trustee where is_deleted = $isDeleted order by date_created;";
        $resultListOfSchoolTrustees = mysqli_query($this->con, $queryListOfSchoolTrustees);
        while ($row = mysqli_fetch_array($resultListOfSchoolTrustees)) {
            $trusteeUserPrimeId = $row['user_prime_id'];
            $trusteeUserAccountId = $row['trustee_id'];
            $trusteeUserSubAccountType = $row['user_sub_account_type'];
            $trusteeUserUserId = $user->getUserIdFromPrimeId($trusteeUserPrimeId);
            $userIsPrime = true;

            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $trusteeUserUserId,
                $userIsPrime, $trusteeUserPrimeId, $trusteeUserAccountId,
                $trusteeUserSubAccountType);
        }

        $isDeleted = 0;
        $queryListOfSchoolSchoolAdmins = "select prime_id, school_admin_id, user_sub_account_type 
        from prime_school_admin where is_deleted = $isDeleted order by date_created;";
        $resultListOfSchoolSchoolAdmins = mysqli_query($this->con, $queryListOfSchoolSchoolAdmins);
        while ($row = mysqli_fetch_array($resultListOfSchoolSchoolAdmins)) {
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

        $isDeleted = 0;
        $queryListOfSchoolStaff = "select user_prime_id, main_id, user_sub_account_type 
        from prime_main where is_deleted = $isDeleted order by date_created;";
        $resultListOfSchoolStaff = mysqli_query($this->con, $queryListOfSchoolStaff);
        while ($row = mysqli_fetch_array($resultListOfSchoolStaff)) {
            $mainUserPrimeId = $row['user_prime_id'];
            $mainUserAccountId = $row['main_id'];
            $mainUserSubAccountType = $row['user_sub_account_type'];
            $mainUserUserId = $user->getUserIdFromPrimeId($mainUserPrimeId);
            $schoolId = $user->getSchoolIdFromUserPrimeId($schoolId);
            $schoolTitle = $school->getPrimeSchoolTitle($schoolId);
            $userIsPrime = true;

            $this->sendNotificationSimple($typeId, $schoolId, $schoolTitle, $contentTitle,
                $contentText, $hasLargeIcon, $largeIconLink,
                $messageHasImage, $messageImageLink, $mainUserUserId,
                $userIsPrime, $mainUserPrimeId, $mainUserAccountId,
                $mainUserSubAccountType);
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

    private function setTrusteeEmailAddressFromTrusteeId($trusteeEmailAddress, $trusteeId)
    {
        try {
            $stmt = $this->con->prepare("UPDATE prime_trustee SET trustee_email_address = ?, 
            date_modified = ? WHERE trustee_id = ?;");
            $dateModified = getServerTimeComplete();
            $stmt->bind_param("ssi", $trusteeEmailAddress, $dateModified, $trusteeId);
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

