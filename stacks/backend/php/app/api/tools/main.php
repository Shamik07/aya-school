<?php

/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 16-08-2016
 * Time: 15:56
 */
class main
{
    private $con;

    //Class constructor12
    function __construct()
    {
        //Getting the DbConnect.php file
        require_once(dirname(__DIR__).'/dbconnect.php');

        //Creating a DbConnect object to connect to the database
        $db = new dbconnect();

        //Initializing our connection link of this class
        //by calling the method connect of DbConnect class
        $this->con = $db->connect();
    }
    
    public function getUserSubAccountTypeFromMainId($userAccountId){
        try {
            $stmt = $this->con->prepare("select user_sub_account_type from prime_main where main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($userSubAccountType);
                $stmt->fetch();
                $stmt->close();
                return $userSubAccountType;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainHasImageFromMainId($userAccountId){
        try {
            $stmt = $this->con->prepare("select main_has_image from prime_main where main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminHasImage);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminHasImage;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainImageLinkFromMainId($userAccountId){
        try {
            $stmt = $this->con->prepare("select main_image_link from prime_main where main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminImageLink);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminImageLink;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainFirstNameFromMainId($userAccountId){
        try {
            $stmt = $this->con->prepare("select main_first_name from prime_main where main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminFirstName);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminFirstName;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainMiddleNameFromMainId($userAccountId){
        try {
            $stmt = $this->con->prepare("select main_middle_name from prime_main where main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminMiddleName);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminMiddleName;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainLastNameFromMainId($userAccountId){
        try {
            $stmt = $this->con->prepare("select main_last_name from prime_main where main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminLastName);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminLastName;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainNameFromMainId($userAccountId){
        try {
            $schoolAdminFirstName = $this->getMainFirstNameFromMainId($userAccountId);
            $schoolAdminLastName = $this->getMainLastNameFromMainId($userAccountId);
            $schoolAdminMiddleName = substr($this->getMainFirstNameFromMainId($userAccountId), 0, 1);

            return $schoolAdminFirstName." ".$schoolAdminMiddleName." ".$schoolAdminLastName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainFullNameFromMainId($userAccountId){
        try {
            $schoolAdminFirstName = $this->getMainFirstNameFromMainId($userAccountId);
            $schoolAdminLastName = $this->getMainLastNameFromMainId($userAccountId);
            $schoolAdminMiddleName = $this->getMainFirstNameFromMainId($userAccountId);

            return $schoolAdminFirstName." ".$schoolAdminMiddleName." ".$schoolAdminLastName;
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainAbbFromMainId($userAccountId){
        try {
            $stmt = $this->con->prepare("select main_abb from prime_main where main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminAbb);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminAbb;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainEmailAddressFromMainId($userAccountId){
        try {
            $stmt = $this->con->prepare("select main_email_address from prime_main where main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminEmailAddress);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminEmailAddress;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainPhoneNumberFromMainId($userAccountId){
        try {
            $stmt = $this->con->prepare("select main_phone_number from prime_main where main_id = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($schoolAdminPhoneNumber);
                $stmt->fetch();
                $stmt->close();
                return $schoolAdminPhoneNumber;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainIdFromUserPrimeId($primeId)
    {
        try {
            $stmt = $this->con->prepare("select main_id from prime_main where user_prime_id  = ?;");
            $stmt->bind_param("i", $primeId);
            if ($stmt->execute()) {
                $stmt->bind_result($userAccountId);
                $stmt->fetch();
                $stmt->close();
                return $userAccountId;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getMainProfile($userPrimeId)
    {
        try {
            $stmt = $this->con->prepare("select main_id, user_sub_account_type,
            main_first_name,main_middle_name,main_last_name,main_abb,main_has_image,main_image_link,
            main_phone_number,main_email_address, main_job_title
            from prime_main where user_prime_id = ?;");
            $stmt->bind_param("i", $userPrimeId);
            if ($stmt->execute()) {
                $stmt->bind_result($mainId,$userSubAccountType,
                    $mainFirstName,$mainMiddleName,$mainLastName,$mainAbb,$mainHasImage,
                    $mainImageLink,$mainPhoneNumber,$mainEmailAddress, $mainJobTitle);
                $stmt->fetch();
                $user = array();
                $accountType = "main";
                $user["user_prime_id"] = (int) $userPrimeId;
                $user["main_id"] = (int) $mainId;
                $user["user_sub_account_type"] = (string) $userSubAccountType;
                $user["main_first_name"] = (string) $mainFirstName;
                $user["main_middle_name"] = (string) $mainMiddleName;
                $user["main_last_name"] = (string) $mainLastName;
                $user["main_abb"] = (string) $mainAbb;
                $user["main_has_image"] = (int) $mainHasImage;
                $user["main_image_link"] = (string) $mainImageLink;
                $user["main_phone_number"] = (string) $mainPhoneNumber;
                $user["main_email_address"] = (string) $mainEmailAddress;
                $user["main_job_title"] = (string) $mainJobTitle;

                $user["account_type"] = (string) $accountType;

                $settings = new settings();
                $settings->initializeMainSettings($mainId);
                
                $stmt->close();
                return $user;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }

    public function getIsDeletedFromMainId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("select is_deleted from prime_main where main_id  = ?;");
            $stmt->bind_param("i", $userAccountId);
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

    public function getMainJobTitleFromMainId($userAccountId)
    {
        try {
            $stmt = $this->con->prepare("select main_job_title from prime_main where main_id  = ?;");
            $stmt->bind_param("i", $userAccountId);
            if ($stmt->execute()) {
                $stmt->bind_result($mainJobTitle);
                $stmt->fetch();
                $stmt->close();
                return $mainJobTitle;
            } else {
                return NULL;
            }
        } catch (Exception $e) {
            echo 'Caught exception: ', $e->getMessage(), "\n";
            return false;
        }
    }
}

